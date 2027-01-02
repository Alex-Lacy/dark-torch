package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Devourer (relics/build-entries/05-chesed.md): a second mouth at your waist. Its key at a mob within 4 blocks, no bigger than
 * you and under a third of its health, swallows it. Kept down 20 seconds it gives 5 hearts of absorption for 2 minutes, never more;
 * or press again first to spit it out, alive and angry, up to 24 blocks. The mouth rests 40 seconds after either. It works only
 * while fed: a relic put into it, as into a bundle, gives swallows by grade (10, 30, 50, 120). It refuses Husks and anything
 * bound to its owner. A unique counts as held until its last swallow, then goes back to its pool.
 */
public final class Devourer extends RelicItem implements RelicItem.Power {
    Devourer(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    public static final double REACH = 4, SPITS = 24;
    public static final int DOWN = 20 * 20, HEARTS = 10, FULL = 2 * 60 * 20, REST = 40 * 20;
    private static final Identifier FED = DarkTorchMod.id("devourer");
    private static final String RESTS = "darktorch_devourer_rest", FULL_UNTIL = "darktorch_devourer_full", EATEN = "Eaten", LEFT = "Swallows";

    public static int swallowsFor(Grade g) {
        return switch (g) {
            case HUSK -> 0;
            case ASSIAH -> 10;
            case YETZIRAH -> 30;
            case BRIAH -> 50;
            case ATZILUTH -> 120;
        };
    }

    static CompoundTag data(ItemStack s) {
        var d = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        return d == null ? new CompoundTag() : d.copyTag();
    }

    public static int swallows(ItemStack s) {
        return data(s).getIntOr(LEFT, 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        out.accept(Component.translatable("item.darktorch.devourer.swallows", swallows(stack)).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    // ---- Feeding ----

    /** Whether it would eat this. */
    public static boolean eats(ItemStack food) {
        Grade g = Grade.of(food);
        if (g == null || g == Grade.HUSK || food.getItem() instanceof Devourer) return false;
        if (food.has(Relics.BOND.get()) || food.has(Relics.REIGN.get())) return false;
        // None of the Whole Armour: one eaten piece would end the set for the whole world (the Relics thread's default, 2 January).
        if (WholeArmour.piece(food)) return false;
        return !food.isDamageableItem() || food.getDamageValue() == 0;
    }

    /** A relic put in, as into a bundle: what it closes on can't be taken back. */
    public static boolean feed(ItemStack mouth, ItemStack food) {
        if (!eats(food)) return false;
        CompoundTag t = data(mouth);
        t.putInt(LEFT, t.getIntOr(LEFT, 0) + swallowsFor(Grade.of(food)));
        if (food.getItem() instanceof RelicItem r && r.unique) {
            var eaten = new ArrayList<>(t.getListOrEmpty(EATEN).stream().map(x -> x.asString().orElse("")).toList());
            eaten.add(BuiltInRegistries.ITEM.getKey(food.getItem()).toString());
            var list = new net.minecraft.nbt.ListTag();
            for (String e : eaten) list.add(net.minecraft.nbt.StringTag.valueOf(e));
            t.put(EATEN, list);
        }
        mouth.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(t));
        food.shrink(1);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || other.isEmpty() || self.getCount() != 1) return false;
        if (!feed(self, other)) return false;
        player.playSound(SoundEvents.GENERIC_EAT.value(), 1, 0.5f);
        return true;
    }

    /** One swallow spent; the last of a unique sends it home. */
    static void spend(ServerLevel level, ItemStack mouth) {
        CompoundTag t = data(mouth);
        int n = Math.max(0, t.getIntOr(LEFT, 0) - 1);
        t.putInt(LEFT, n);
        if (n == 0) {
            for (var e : t.getListOrEmpty(EATEN)) e.asString().flatMap(id -> BuiltInRegistries.ITEM.getOptional(Identifier.parse(id))).ifPresent(i -> RelicRegister.of(level).lost(i));
            t.remove(EATEN);
        }
        mouth.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(t));
    }

    // ---- Swallowing ----

    public record Inside(CompoundTag mob, EntityType<?> type, long since) {}

    private static final Map<UUID, Inside> INSIDE = new HashMap<>();

    public static boolean full(Player p) {
        return INSIDE.containsKey(p.getUUID());
    }

    /** Small enough, weak enough, and nothing the other rules keep. */
    public static boolean swallowable(Mob m, ServerPlayer p) {
        if (!m.isAlive() || m.distanceTo(p) > REACH || m.getHealth() >= m.getMaxHealth() / 3) return false;
        if (m.getBbWidth() > p.getBbWidth() + 0.4 || m.getBbHeight() > p.getBbHeight() + 0.2) return false;
        return LittleArk.mayCapture(m, p) && !(m instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerReference() != null);
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack mouth) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        Inside in = INSIDE.get(p.getUUID());
        if (in != null) return spit(level, p, in) != null;
        if (now < p.getPersistentData().getLongOr(RESTS, 0)) return false;
        if (swallows(mouth) <= 0) {
            p.sendOverlayMessage(Component.translatable("item.darktorch.devourer.empty"));
            return false;
        }
        Mob best = null;
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        double bestDot = 0.8;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(REACH), m -> swallowable(m, p))) {
            double dot = m.getBoundingBox().getCenter().subtract(eye).normalize().dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = m;
            }
        }
        if (best == null) return false;
        swallow(level, p, best);
        spend(level, mouth);
        return true;
    }

    public static void swallow(ServerLevel level, ServerPlayer p, Mob m) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        m.saveWithoutId(out);
        INSIDE.put(p.getUUID(), new Inside(out.buildResult(), m.getType(), level.getGameTime()));
        // Its bite, its chewing and the gulp are heard where the jaws are drawn (client/relic/RelicShows).
        RelicShow.at(level, RelicShow.Kind.GULP, m.getBoundingBox().getCenter(), p.getEyePosition().add(0, -0.15, 0), 26, (int) (Math.max(m.getBbHeight(), m.getBbWidth()) * 100));
        m.discard();
    }

    /** Out again, alive and angry, thrown where you look. */
    public static @Nullable Mob spit(ServerLevel level, ServerPlayer p, Inside in) {
        INSIDE.remove(p.getUUID());
        p.getPersistentData().putLong(RESTS, level.getGameTime() + REST);
        if (!(in.type.create(level, EntitySpawnReason.TRIGGERED) instanceof Mob m)) return null;
        m.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), in.mob));
        Vec3 look = p.getViewVector(1);
        m.snapTo(p.getX() + look.x, p.getEyeY() - 0.4, p.getZ() + look.z, p.getYRot(), 0);
        // About 24 blocks, flat out.
        m.setDeltaMovement(look.scale(1.6).add(0, 0.35, 0));
        m.needsSync = true;
        level.addFreshEntity(m);
        if (!p.isCreative()) m.setTarget(p);
        m.setLastHurtByPlayer(p, 100);
        level.playSound(null, p.blockPosition(), SoundEvents.LLAMA_SPIT, SoundSource.PLAYERS, 1.4f, 0.5f);
        RelicShow.at(level, RelicShow.Kind.SPIT, p.getEyePosition().add(0, -0.15, 0), look, 12);
        return m;
    }

    /** Every 10 ticks: kept down 20 seconds, it's eaten; full, the hearts go after 2 minutes. */
    static void tick(ServerPlayer p) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        Inside in = INSIDE.get(p.getUUID());
        if (in != null && now - in.since >= DOWN) digest(p);
        long until = p.getPersistentData().getLongOr(FULL_UNTIL, 0);
        if (until != 0 && now >= until) {
            p.getPersistentData().remove(FULL_UNTIL);
            Rings.set(p, Attributes.MAX_ABSORPTION, FED, 0, AttributeModifier.Operation.ADD_VALUE);
        }
    }

    public static void digest(ServerPlayer p) {
        if (INSIDE.remove(p.getUUID()) == null) return;
        ServerLevel level = p.level();
        p.getPersistentData().putLong(RESTS, level.getGameTime() + REST);
        p.getPersistentData().putLong(FULL_UNTIL, level.getGameTime() + FULL);
        Rings.set(p, Attributes.MAX_ABSORPTION, FED, HEARTS, AttributeModifier.Operation.ADD_VALUE);
        p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), HEARTS));
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1, 0.4f);
    }

    /** Gone with it inside: it counts as eaten, and nothing is kept. */
    static void leaves(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        INSIDE.remove(event.getEntity().getUUID());
    }

    public static @Nullable Inside inside(Player p) {
        return INSIDE.get(p.getUUID());
    }
}
