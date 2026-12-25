package darktorch.relic;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.NetzachMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Gevurah's relics, second batch (relics/build-entries/06-gevurah.md): the Canary and the Alukah. Provisional, for AL's review. */
public final class GevurahRelics {
    private GevurahRelics() {}

    // ---- The Canary ----

    /** What it stops singing for, besides gas and mimics. */
    public static final TagKey<Block> CANARY_WARNS = TagKey.create(Registries.BLOCK, DarkTorchMod.id("relic/canary_warns"));
    public static final int CANARY_HEARS = 8, LOUD_WITHIN = 16, HUSHED_FOR = 20 * 20;
    private static final String HUSHED_UNTIL = "darktorch_canary_hushed";

    /** Every second: it sings, or it stops, and its pose follows. */
    public static void canary(ServerPlayer p) {
        List<ItemStack> places = Relics.places(p);
        int at = -1;
        for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.CANARY.get())) at = i;
        if (at < 0 && !Relics.isWorn(p, Relics.CANARY.get())) return;
        boolean sings = !hushed(p) && !danger(p);
        if (at >= 0) {
            ItemStack bird = places.get(at);
            boolean was = !bird.getOrDefault(Relics.HUSHED.get(), false);
            if (was != sings) {
                ItemStack now = bird.copy();
                now.set(Relics.HUSHED.get(), !sings);
                Relics.put(p, at, now);
                if (!sings) p.sendOverlayMessage(Component.translatable("relic.darktorch.canary.stopped"));
            }
        }
        if (sings && p.getRandom().nextInt(4) == 0)
            p.level().playSound(null, p.blockPosition(), SoundEvents.PARROT_AMBIENT, SoundSource.PLAYERS, 0.35f, 1.6f + p.getRandom().nextFloat() * 0.3f);
    }

    static boolean hushed(Player p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(HUSHED_UNTIL, Long.MIN_VALUE / 2);
    }

    /** Gas, a mimic or a trap within 8 blocks. In a claim that isn't yours it doesn't hear traps. */
    public static boolean danger(ServerPlayer p) {
        ServerLevel level = p.level();
        if (HodRelics.inGas(p)) return true;
        var near = p.getBoundingBox().inflate(CANARY_HEARS);
        if (!level.getEntitiesOfClass(AreaEffectCloud.class, near, c -> c.distanceToSqr(p) <= CANARY_HEARS * CANARY_HEARS).isEmpty()) return true;
        if (!level.getEntitiesOfClass(NetzachMobs.Mimic.class, near, m -> m.isAlive() && m.distanceToSqr(p) <= CANARY_HEARS * CANARY_HEARS).isEmpty()) return true;
        BlockPos c = p.blockPosition();
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-CANARY_HEARS, -CANARY_HEARS, -CANARY_HEARS), c.offset(CANARY_HEARS, CANARY_HEARS, CANARY_HEARS))) {
            if (b.distSqr(c) > CANARY_HEARS * CANARY_HEARS) continue;
            BlockState s = level.getBlockState(b);
            if (s.is(CANARY_WARNS) && level.mayInteract(p, b)) return true;
        }
        return false;
    }

    /** A blast, a gunshot or a Choir: every canary within 16 blocks goes quiet for 20 seconds. */
    public static void loud(ServerLevel level, Vec3 at) {
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(at) <= LOUD_WITHIN * LOUD_WITHIN && Relics.isWorn(p, Relics.CANARY.get())) p.getPersistentData().putLong(HUSHED_UNTIL, level.getGameTime() + HUSHED_FOR);
    }

    static void blast(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) loud(level, event.getExplosion().center());
    }

    public static void unhush(Player p) {
        p.getPersistentData().remove(HUSHED_UNTIL);
    }

    // ---- The Alukah ----

    public static final int BLOOD_USES = 64, IDLE_ENDS = 20 * 30, DEBT_LASTS = 20 * 60 * 3;
    public static final double LEAST_HEALTH = 6;
    private static final Identifier BLED = DarkTorchMod.id("alukah");
    private static final String USES = "darktorch_alukah_uses", USED = "darktorch_alukah_used", DEBTS = "darktorch_alukah_debts";
    /** The shapes it takes, each as good as a plain diamond one. */
    private static final List<Item> SHAPES = List.of(Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_AXE, Items.SHEARS);

    static boolean bare(Player p) {
        return p.getMainHandItem().isEmpty() && Relics.isWorn(p, Relics.ALUKAH.get());
    }

    /** The tool its blood would take for this block, or empty if none does better than a hand. */
    public static ItemStack shapeFor(BlockState state) {
        ItemStack best = ItemStack.EMPTY;
        float fastest = 1;
        for (Item i : SHAPES) {
            ItemStack s = new ItemStack(i);
            float f = s.getDestroySpeed(state);
            if (f > fastest) {
                fastest = f;
                best = s;
            }
        }
        return best;
    }

    /** Whether the blood is formed now; forms it if it isn't, at a heart, unless that would leave you under 3. */
    public static boolean formed(ServerPlayer p) {
        long now = p.level().getGameTime();
        var data = p.getPersistentData();
        if (data.getIntOr(USES, 0) > 0 && now - data.getLongOr(USED, Long.MIN_VALUE / 2) < IDLE_ENDS) return true;
        List<Long> debts = debts(p);
        var health = p.getAttribute(Attributes.MAX_HEALTH);
        double without = health == null ? 20 : health.getValue() + 2.0 * debts.size();
        if (without - 2.0 * (debts.size() + 1) < LEAST_HEALTH) return false;
        debts.add(now + DEBT_LASTS);
        store(p, debts);
        data.putInt(USES, BLOOD_USES);
        data.putLong(USED, now);
        p.level().playSound(null, p.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.8f, 0.6f);
        return true;
    }

    /** One use of the formed tool. */
    static void spend(ServerPlayer p) {
        var data = p.getPersistentData();
        data.putInt(USES, Math.max(0, data.getIntOr(USES, 0) - 1));
        data.putLong(USED, p.level().getGameTime());
    }

    public static int usesLeft(Player p) {
        return p.getPersistentData().getIntOr(USES, 0);
    }

    static List<Long> debts(Player p) {
        List<Long> out = new ArrayList<>();
        for (Tag t : p.getPersistentData().getListOrEmpty(DEBTS)) if (t instanceof LongTag l) out.add(l.longValue());
        return out;
    }

    private static void store(ServerPlayer p, List<Long> debts) {
        var list = new net.minecraft.nbt.ListTag();
        for (long d : debts) list.add(LongTag.valueOf(d));
        p.getPersistentData().put(DEBTS, list);
        Rings.set(p, Attributes.MAX_HEALTH, BLED, -2.0 * debts.size(), AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    /** Every 10 ticks: old debts are paid, and the tool ends with the ring off. */
    static void alukah(ServerPlayer p) {
        List<Long> debts = debts(p);
        if (!debts.isEmpty()) {
            long now = p.level().getGameTime();
            if (debts.removeIf(d -> d <= now)) store(p, debts);
        }
        if (!Relics.isWorn(p, Relics.ALUKAH.get()) && usesLeft(p) > 0) p.getPersistentData().remove(USES);
    }

    /** Mining bare-handed: as fast as the diamond tool it would form. */
    static void digs(PlayerEvent.BreakSpeed event) {
        Player p = event.getEntity();
        if (!bare(p)) return;
        ItemStack shape = shapeFor(event.getState());
        if (shape.isEmpty()) return;
        if (p instanceof ServerPlayer sp && !formed(sp)) return;
        event.setNewSpeed(Math.max(event.getNewSpeed(), event.getNewSpeed() * shape.getDestroySpeed(event.getState())));
    }

    static void harvests(PlayerEvent.HarvestCheck event) {
        Player p = event.getEntity();
        if (event.canHarvest() || !bare(p)) return;
        ItemStack shape = shapeFor(event.getTargetBlock());
        if (!shape.isEmpty() && shape.isCorrectToolForDrops(event.getTargetBlock())) event.setCanHarvest(true);
    }

    static void broke(BreakBlockEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && bare(p) && !shapeFor(event.getState()).isEmpty() && usesLeft(p) > 0) spend(p);
    }

    /** A bare-handed blow: a diamond sword's. */
    static void strikes(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || p != event.getSource().getDirectEntity() || !bare(p)) return;
        if (!event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) || !formed(p)) return;
        // A hand does 1; a diamond sword 7.
        event.setAmount(event.getAmount() + 6);
        spend(p);
    }
}
