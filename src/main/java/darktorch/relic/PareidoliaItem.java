package darktorch.relic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import org.jspecify.annotations.Nullable;

/**
 * Pareidolia (abyss-relics.md 27.5): Atziluth, unique, no slot. Picked up, it is gone from the hand and has a host. For
 * the host's first 3 hours it counts what they do (killing, gathering, hoarding, fleeing, exploring); the greatest
 * becomes their desire, re-read every 10 hours. It pays for the desire with a boon that grows over hours of hosting, and
 * itches at straying. It leaves only by death: to the killer, or the nearest player within 64 blocks, or it lies where
 * its host fell.
 *
 * <p>Not built yet: the faces (client decals placed by seed, waiting on art), the spring in Pardes, and the flaw other
 * players see on the host's skin. Hoarding's boon (bigger stacks and a row of pack, see {@link Hoard}) and its cost (a
 * heart for each item dropped) are built.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance (Balance needs these most): 3 and 10 hours, 5 hours to the
 * cap, the counting weights, +40% harm, 1 in 4 doubles, +50% mining, +30% speed, 20% less harm on new ground, 10% more
 * on known ground, 5 minutes, a minute's fighting, 10 seconds on one enemy, 64 blocks.
 */
public final class PareidoliaItem extends RelicItem {
    public static final int LEARN = 216_000, REREAD = 720_000, GROW = 360_000, HUNGRY = 6000, FIGHT = 1200, STAND = 200, PASS = 64;
    static final Identifier BOON = darktorch.DarkTorchMod.id("pareidolia");
    static final String KEY = "darktorch_pareidolia";

    /** The five desires, in the order they're counted. */
    public enum Desire { KILLING, GATHERING, HOARDING, FLEEING, EXPLORING }

    /** Chunks each host has walked, while they're online. */
    private static final Map<UUID, Set<Long>> WALKED = new HashMap<>();

    PareidoliaItem(Properties properties) {
        super(properties, Grade.ATZILUTH, true);
    }

    /** Picked up, it takes the one who holds it, and is gone from the hand. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (!(holder instanceof ServerPlayer p)) return;
        if (host(p) != null) return;
        stack.setCount(0);
        take(p);
    }

    /** Makes someone its host, starting from nothing. */
    public static void take(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        t.putInt("desire", -1);
        p.getPersistentData().put(KEY, t);
        WALKED.remove(p.getUUID());
    }

    @Nullable
    public static CompoundTag host(Player p) {
        return p.getPersistentData().getCompound(KEY).orElse(null);
    }

    @Nullable
    public static Desire desire(Player p) {
        CompoundTag t = host(p);
        if (t == null) return null;
        int d = t.getIntOr("desire", -1);
        return d < 0 ? null : Desire.values()[d];
    }

    /** How far its boon has grown, 0 to 1. */
    public static double boon(Player p) {
        CompoundTag t = host(p);
        return t == null ? 0 : Math.min(1, t.getIntOr("grown", 0) / (double) GROW);
    }

    static void count(Player p, Desire d, double amount) {
        CompoundTag t = host(p);
        if (t != null) t.putDouble("n" + d.ordinal(), t.getDoubleOr("n" + d.ordinal(), 0) + amount);
    }

    /** Reads the greatest desire from what's been counted, and halves the counts so it can change, slowly. */
    public static Desire read(ServerPlayer p) {
        CompoundTag t = host(p);
        Desire best = Desire.KILLING;
        double most = -1;
        for (Desire d : Desire.values()) {
            double n = t.getDoubleOr("n" + d.ordinal(), 0);
            if (n > most) {
                most = n;
                best = d;
            }
            t.putDouble("n" + d.ordinal(), n / 2);
        }
        if (t.getIntOr("desire", -1) != best.ordinal()) t.putInt("grown", 0);
        t.putInt("desire", best.ordinal());
        p.sendSystemMessage(Component.translatable("message.darktorch.pareidolia." + best.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.4f, 0.5f);
        return best;
    }

    // ---- Each tick ----

    static void tick(ServerPlayer p) {
        CompoundTag t = host(p);
        if (t == null) {
            clear(p);
            return;
        }
        int hosted = t.getIntOr("hosted", 0) + 1;
        t.putInt("hosted", hosted);
        if (hosted == LEARN || hosted > LEARN && (hosted - LEARN) % REREAD == 0) read(p);
        // What it counts: hoarding by how full the pack is, fleeing by distance, exploring by new ground.
        if (p.tickCount % 100 == 0) {
            int full = 0;
            for (ItemStack s : p.getInventory()) if (!s.isEmpty()) full++;
            count(p, Desire.HOARDING, full / 36.0 * 0.5);
        }
        double moved = Math.hypot(p.getX() - p.xo, p.getZ() - p.zo);
        if (moved > 0.15) count(p, Desire.FLEEING, moved / 60);
        long chunk = ((long) (p.getBlockX() >> 4) << 32) | ((p.getBlockZ() >> 4) & 0xFFFFFFFFL);
        Set<Long> walked = WALKED.computeIfAbsent(p.getUUID(), u -> new HashSet<>());
        if (walked.add(chunk)) {
            count(p, Desire.EXPLORING, 1);
            t.putLong("fresh", p.level().getGameTime() + 600);
        }
        Desire d = desire(p);
        if (d == null) return;
        t.putInt("grown", Math.min(GROW, t.getIntOr("grown", 0) + 1));
        if (p.tickCount % 20 == 0) apply(p, t, d);
    }

    /** The boon and the itch, set once a second. */
    static void apply(ServerPlayer p, CompoundTag t, Desire d) {
        double b = boon(p);
        long now = p.level().getGameTime();
        modifier(p.getAttribute(Attributes.MOVEMENT_SPEED), d == Desire.FLEEING ? 0.3 * b : 0);
        modifier(p.getAttribute(Attributes.BLOCK_BREAK_SPEED), d == Desire.GATHERING ? 0.5 * b : 0);
        // A hoarder's stacks grow with the boon, and at half of it they gain a row of pack.
        Hoard.set(p, d == Desire.HOARDING ? Math.max(1, (int) Math.round(b * 100)) : 0);
        switch (d) {
            case KILLING -> {
                if (now - t.getLongOr("killed", now) > HUNGRY) {
                    t.putInt("grown", 0);
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, false, false, true));
                }
            }
            case GATHERING -> {
                if (now - t.getLongOr("fightFrom", now) > FIGHT && now - t.getLongOr("fought", 0L) < 60)
                    p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 600, 0, false, false, true));
            }
            case FLEEING -> {
                p.removeEffect(MobEffects.SLOWNESS);
                if (now - t.getLongOr("standFrom", now) > STAND && now - t.getLongOr("struck", 0L) < 40) {
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 9, false, false, true));
                    t.putLong("standFrom", now);
                }
            }
            case EXPLORING -> {
                for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16), e -> e != p && e.isInvisible()))
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false), p);
            }
            default -> {}
        }
    }

    static void modifier(@Nullable AttributeInstance a, double amount) {
        if (a == null) return;
        if (amount <= 0) a.removeModifier(BOON);
        else a.addOrUpdateTransientModifier(new AttributeModifier(BOON, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    static void clear(ServerPlayer p) {
        clear(p, false);
    }

    static void clear(ServerPlayer p, boolean now) {
        if (!now && p.tickCount % 100 != 0) return;
        modifier(p.getAttribute(Attributes.MOVEMENT_SPEED), 0);
        modifier(p.getAttribute(Attributes.BLOCK_BREAK_SPEED), 0);
        Hoard.set(p, 0);
    }

    // ---- Events ----

    /** Kills are counted; killing feeds the killer's boon. */
    static void killed(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || host(p) == null) return;
        count(p, Desire.KILLING, event.getEntity() instanceof Player ? 5 : 1);
        host(p).putLong("killed", p.level().getGameTime());
    }

    /** Blocks broken are counted; gathering doubles some. */
    static void mined(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || host(p) == null) return;
        count(p, Desire.GATHERING, 0.2);
        if (desire(p) == Desire.GATHERING && p.getRandom().nextDouble() < 0.25 * boon(p)) {
            // Only an ore's own gifts: never a block that drops itself or a container's contents.
            NaturalDrops.doubleUp(event);
        }
    }

    /** Killing's boon in the blow; fighting's and standing's itches are reckoned here; exploring's ground. */
    static void hurt(LivingDamageEvent.Pre event) {
        long now = event.getEntity().level().getGameTime();
        if (event.getSource().getEntity() instanceof ServerPlayer p && host(p) != null) {
            CompoundTag t = host(p);
            fought(t, now);
            if (desire(p) == Desire.KILLING) event.setNewDamage((float) (event.getNewDamage() * (1 + 0.4 * boon(p))));
            UUID foe = event.getEntity().getUUID();
            if (!foe.toString().equals(t.getStringOr("foe", ""))) {
                t.putString("foe", foe.toString());
                t.putLong("standFrom", now);
            }
            t.putLong("struck", now);
        }
        if (event.getEntity() instanceof ServerPlayer p && host(p) != null) {
            fought(host(p), now);
            if (desire(p) == Desire.EXPLORING)
                event.setNewDamage((float) (event.getNewDamage() * (host(p).getLongOr("fresh", 0L) > now ? 1 - 0.2 * boon(p) : 1.1)));
        }
    }

    static void fought(CompoundTag t, long now) {
        if (now - t.getLongOr("fought", 0L) > 100) t.putLong("fightFrom", now);
        t.putLong("fought", now);
    }

    /** A hoarder pays a heart for each thing given up. */
    static void tossed(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && desire(p) == Desire.HOARDING) p.hurtServer(p.level(), p.damageSources().magic(), 2);
    }

    /** It leaves only by death: to the killer, or the nearest player within 64 blocks, or it lies where its host fell. */
    static void died(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer dead) || host(dead) == null) return;
        dead.getPersistentData().remove(KEY);
        WALKED.remove(dead.getUUID());
        ServerPlayer next = event.getSource().getEntity() instanceof ServerPlayer k && k != dead ? k : null;
        if (next == null) {
            double best = PASS * PASS;
            for (ServerPlayer o : dead.level().players()) {
                double d = o.distanceToSqr(dead);
                if (o != dead && o.isAlive() && host(o) == null && d <= best) {
                    best = d;
                    next = o;
                }
            }
        }
        if (next != null && host(next) == null) take(next);
        else {
            ItemEntity stone = new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5, dead.getZ(), dead.level() instanceof net.minecraft.server.level.ServerLevel sl ? RelicRegister.of(sl).again(Relics.PAREIDOLIA.get()) : new ItemStack(Relics.PAREIDOLIA.get()));
            stone.setDefaultPickUpDelay();
            event.getDrops().add(stone);
        }
    }

    /** Its host's data lives in their persistent data, which survives death only if copied; this leaves it behind on purpose. */
    static void cloned(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        if (!event.isWasDeath() && host(event.getOriginal()) instanceof CompoundTag t) event.getEntity().getPersistentData().put(KEY, t.copy());
    }

    /** For tests: what's been counted toward a desire. */
    public static double counted(Player p, Desire d) {
        CompoundTag t = host(p);
        return t == null ? 0 : t.getDoubleOr("n" + d.ordinal(), 0);
    }

    /** For tests: sets the desire outright. */
    public static void testDesire(Player p, Desire d) {
        CompoundTag t = host(p);
        if (t != null) t.putInt("desire", d.ordinal());
    }

    /** For tests: sets the boon and the itch as the next second would. */
    public static void applyNow(ServerPlayer p) {
        CompoundTag t = host(p);
        if (t == null) clear(p, true);
        else if (desire(p) != null) apply(p, t, desire(p));
    }

    public static void grow(Player p, int ticks) {
        CompoundTag t = host(p);
        if (t != null) t.putInt("grown", ticks);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        WALKED.clear();
    }
}
