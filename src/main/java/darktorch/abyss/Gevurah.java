package darktorch.abyss;

import darktorch.DarkFluids;
import darktorch.DarkTorchMod;
import darktorch.ModParticles;
import darktorch.abyss.mob.GevurahMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gevurah's rules: wounds that don't close by themselves, air that carries you, ground that spits, and what killing does to you. */
public final class Gevurah {
    private Gevurah() {}

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);
    /** Shown wherever a full stomach heals nothing. */
    public static final DeferredHolder<MobEffect, MobEffect> OPEN_WOUNDS = EFFECTS.register("open_wounds", () -> new Plain(MobEffectCategory.HARMFUL, 0x8C1C1C));
    /** What a run of kills gives you, a level to a kill. */
    public static final DeferredHolder<MobEffect, MobEffect> WRATH = EFFECTS.register("wrath", () -> new Plain(MobEffectCategory.NEUTRAL, 0xE0451C));

    /** Caught in the Maiden: no walking and no jumping until she lets go. */
    public static final DeferredHolder<MobEffect, MobEffect> HELD = EFFECTS.register("held", () -> new Plain(MobEffectCategory.HARMFUL, 0x6A6A72)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, DarkTorchMod.id("held"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, DarkTorchMod.id("held"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    private static final class Plain extends MobEffect {
        Plain(MobEffectCategory category, int colour) {
            super(category, colour);
        }
    }

    /** How near a camp's lamp wounds close again. */
    public static final double MENDS = 14;
    /** How fast hot air carries things up, in blocks a tick. */
    public static final double RISE = 0.4;
    /** The most Wrath there is, how long a point lasts, and what each adds to a blow. */
    public static final int MOST = 5, FADES = 600;
    public static final float EACH = 0.04f;
    static final int BURNER_IN = 30;
    private static final String KILLS = "darktorch_wrath", UNTIL = "darktorch_wrath_until", BURNER = "darktorch_golachab";

    /** In Gevurah, or in one of its trial arenas, where its rules hold too. */
    private static boolean here(Entity e) {
        return e.level().dimension() == Abyss.LEVEL && AbyssRules.slab(e) == AbyssMap.GEVURAH || darktorch.court.trial.Trial.arena(e.level());
    }

    /** Whether someone's wounds stay open: in Gevurah, out of a camp's light. */
    public static boolean open(Player p) {
        if (darktorch.court.trial.Trial.arena(p.level()) || darktorch.court.trial.Trial.of(p) != null) return true;
        if (!here(p)) return false;
        Vec3 v = Slabs.virtual(p.position());
        return AbyssLight.lamp(AbyssLight.map(p.level()), AbyssMap.GEVURAH, v.x, v.y, v.z, MENDS) == null;
    }

    // ---- Every tick ----

    /** What the floor does to one player. */
    static void around(ServerLevel level, AbyssMap map, ServerPlayer p) {
        long now = level.getGameTime();
        if ((now + p.getId()) % 20 == 0) {
            if (open(p)) p.addEffect(new MobEffectInstance(OPEN_WOUNDS, 260, 0, true, false, true));
            else p.removeEffect(OPEN_WOUNDS);
            boil(level, p);
        }
        if ((now + p.getId()) % 5 == 0 && p.pick(4.5, 1, false) instanceof BlockHitResult hit && level.getBlockState(hit.getBlockPos()).is(AbyssBlocks.BLOOD_CHEST.get()) && BloodChestBlock.wants(level, hit.getBlockPos(), p))
            p.sendSystemMessage(Component.translatable("message.darktorch.blood.look"), true);
        Vec3 v = Slabs.virtual(p.position());
        double dx = p.getX() - v.x, dz = p.getZ() - v.z;
        for (AbyssMap.Thermal t : map.thermals(AbyssMap.GEVURAH, v.x, v.y, v.z, 48)) {
            if (!t.vent()) continue;
            sound(level, now, t.heat(now), t.heat(now - 1), t.x() + dx, t.y(), t.z() + dz, 2);
        }
        if (now % 2 == 0) for (AbyssMap.Fumarole f : near(map, v, 14)) {
            sound(level, now, f.heat(now), f.heat(now - 2), f.x() + 0.5 + dx, f.y() + 1, f.z() + 0.5 + dz, 0.5f);
            if (f.heat(now) == AbyssMap.Heat.JET && f.heat(now - 2) != AbyssMap.Heat.JET) uncap(level, BlockPos.containing(f.x() + dx, f.y() + 1, f.z() + dz));
        }
        fade(p, now);
    }

    private static void sound(ServerLevel level, long now, AbyssMap.Heat is, AbyssMap.Heat was, double x, double y, double z, float loud) {
        if (is == AbyssMap.Heat.WARN && now % 6 == 0) level.playSound(null, x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, loud, 0.5f);
        if (is == AbyssMap.Heat.WARN && was != is && loud > 1) level.playSound(null, x, y, z, SoundEvents.WARDEN_AGITATED, SoundSource.BLOCKS, 1.4f, 0.5f);
        if (is == AbyssMap.Heat.JET && was != is) level.playSound(null, x, y, z, loud > 1 ? SoundEvents.BLAZE_SHOOT : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, loud * 1.4f, 0.55f);
    }

    /** Fumaroles near a virtual position. */
    static List<AbyssMap.Fumarole> near(AbyssMap map, Vec3 v, double within) {
        List<AbyssMap.Fumarole> out = new ArrayList<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.GEVURAH, v.x - within, v.z - within, v.x + within, v.z + within, v.y - within, v.y + within))
            for (AbyssMap.Fumarole f : AbyssMap.fumaroles(i)) if (Math.abs(f.x() - v.x) < within && Math.abs(f.y() - v.y) < within && Math.abs(f.z() - v.z) < within) out.add(f);
        return out;
    }

    /** A fumarole throws off whatever was put over it. */
    private static void uncap(ServerLevel level, BlockPos over) {
        if (AbyssRules.ready(level, over) && level.getBlockState(over.below()).is(DarkFluids.DARK_LAVA_BLOCK.get()) && !level.getBlockState(over).isAir() && level.getBlockState(over).getDestroySpeed(level, over) >= 0) level.destroyBlock(over, true);
    }

    /** What the floor does to anything in it: hot air lifts it, and jets burn it. Players lift themselves (client.abyss.GevurahSky), since they move themselves. */
    static void touch(ServerLevel level, AbyssMap map, Entity e) {
        if (e.isSpectator() || e instanceof FallingBlockEntity) return;
        long now = level.getGameTime();
        Vec3 v = Slabs.virtual(e.position());
        for (AbyssMap.Thermal t : map.thermals(AbyssMap.GEVURAH, v.x, v.y, v.z, 1)) {
            if (t.lifts(v.x, v.y, v.z)) {
                if (!(e instanceof Player)) lift(e);
                e.resetFallDistance();
                if (now % 60 == e.getId() % 60 && e instanceof LivingEntity && AbyssRules.canHurt(e) && !(e instanceof Enemy)) e.igniteForSeconds(2);
            }
            if (t.heat(now) == AbyssMap.Heat.JET && v.y < t.y() + AbyssMap.JET && v.y + e.getBbHeight() > t.y() - 1 && Math.hypot(v.x - t.x(), v.z - t.z()) < AbyssMap.JET_R + e.getBbWidth() / 2) scald(level, e, 1.1);
        }
        if (!(e instanceof LivingEntity) || e instanceof Enemy) return;
        for (AbyssMap.Fumarole f : near(map, v, 6))
            if (f.heat(now) == AbyssMap.Heat.JET && v.y < f.y() + 1 + AbyssMap.SPIT && v.y + e.getBbHeight() > f.y() + 0.5 && Math.abs(v.x - f.x() - 0.5) < 0.5 + e.getBbWidth() / 2 && Math.abs(v.z - f.z() - 0.5) < 0.5 + e.getBbWidth() / 2) scald(level, e, 0.75);
    }

    /** How hard the air pulls something to its own speed each tick. */
    private static final double GRIP = 0.22;

    /** Eases something's fall or climb toward the speed the air is rising at, making up for its weight and drag. */
    public static void lift(Entity e) {
        Vec3 d = e.getDeltaMovement();
        double lost = 0.02 * RISE + 0.98 * e.getGravity();
        e.setDeltaMovement(d.x, d.y + (RISE + lost * (1 - GRIP) / GRIP - d.y) * GRIP, d.z);
    }

    private static void scald(ServerLevel level, Entity e, double up) {
        if (!AbyssRules.canHurt(e) || e.fireImmune() || e instanceof ItemEntity) return;
        e.igniteForSeconds(5);
        if (e.hurtServer(level, level.damageSources().lava(), 4)) {
            e.setDeltaMovement(e.getDeltaMovement().x, up, e.getDeltaMovement().z);
            e.needsSync = true;
            if (e instanceof ServerPlayer p) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
        }
    }

    /** Healing water doesn't last here: a bucket of it is found empty. */
    private static void boil(ServerLevel level, ServerPlayer p) {
        for (int slot = 0; slot < p.getInventory().getContainerSize(); slot++) {
            if (!p.getInventory().getItem(slot).is(DarkFluids.BRIGHTWATER_BUCKET.get())) continue;
            p.getInventory().setItem(slot, new ItemStack(Items.BUCKET));
            level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
            level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1, p.getZ(), 14, 0.3, 0.4, 0.3, 0.03);
            p.sendSystemMessage(Component.translatable("message.darktorch.gevurah.boils"), true);
        }
    }

    // ---- Wrath ----

    public static int wrath(Player p) {
        return p.getPersistentData().getIntOr(KILLS, 0);
    }

    public static void setWrath(ServerPlayer p, int points) {
        CompoundTag data = p.getPersistentData();
        data.putInt(KILLS, points);
        data.putLong(UNTIL, p.level().getGameTime() + FADES);
        p.removeEffect(WRATH);
        if (points > 0) p.addEffect(new MobEffectInstance(WRATH, FADES + 5, points - 1, true, false, true));
    }

    /** A trial arena's share of the floor's rules, each second: open wounds, and Wrath that fades. */
    public static void arena(ServerPlayer p) {
        p.addEffect(new MobEffectInstance(OPEN_WOUNDS, 260, 0, true, false, true));
        fade(p, p.level().getGameTime());
    }

    private static void fade(ServerPlayer p, long now) {
        int points = wrath(p);
        if (points > 0 && now >= p.getPersistentData().getLongOr(UNTIL, 0)) setWrath(p, points - 1);
    }

    /** Leaving the floor takes both of its marks off you. */
    static void left(ServerPlayer p) {
        if (p.hasEffect(OPEN_WOUNDS)) p.removeEffect(OPEN_WOUNDS);
        if (wrath(p) > 0) setWrath(p, 0);
    }

    static void hit(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer p && wrath(p) > 0) event.setAmount(event.getAmount() * (1 + EACH * wrath(p)));
    }

    /** A burner's hits set you alight. */
    static void burnt(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof Mob m && burner(m) && event.getInflictedDamage() > 0) event.getEntity().igniteForSeconds(5);
    }

    public static boolean burner(Entity e) {
        return e.getPersistentData().getBooleanOr(BURNER, false);
    }

    static void died(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer p && event.getEntity() instanceof Mob m && m instanceof Enemy && here(m)) killed(p, m);
    }

    /** Someone has killed something. The kill after the fifth doesn't stay down. */
    public static void killed(ServerPlayer p, Mob m) {
        // A Golachab, and the Executioner, give no Wrath; he never rises.
        if (burner(m) || m instanceof darktorch.court.Executioner) return;
        if (wrath(p) < MOST) {
            setWrath(p, wrath(p) + 1);
            return;
        }
        // No boss rises as a Golachab: the Seraph, the Bailiff, the Accuser or any other (darktorch:bosses).
        if (m instanceof darktorch.court.Seraph || darktorch.relic.ClarentItem.great(m)) return;
        setWrath(p, 0);
        RISING.add(new Rising(p.level(), m.getType(), m.position(), m.getYRot(), p.level().getGameTime() + 30));
        p.sendSystemMessage(Component.translatable("message.darktorch.gevurah.golachab"), true);
    }

    static void drops(LivingDropsEvent event) {
        if (!burner(event.getEntity())) return;
        event.setCanceled(true);
        // The Burner: 1 Golachab in 30 put down by a player gives it, while none is held (relics/build-entries/06-gevurah.md).
        if (event.getSource().getEntity() instanceof ServerPlayer && event.getEntity().level() instanceof ServerLevel level && level.getRandom().nextInt(BURNER_IN) == 0
                && darktorch.relic.RelicRegister.of(level).claim(darktorch.relic.Relics.BURNER.get()))
            event.getEntity().spawnAtLocation(level, darktorch.relic.RelicRegister.of(level).again(darktorch.relic.Relics.BURNER.get()));
    }

    static void experience(LivingExperienceDropEvent event) {
        if (burner(event.getEntity())) event.setCanceled(true);
    }

    private record Rising(ServerLevel level, EntityType<?> type, Vec3 at, float yaw, long when) {}

    private record Blast(ServerLevel level, Vec3 at, long when) {}

    private static final List<Rising> RISING = new ArrayList<>();
    private static final List<Blast> BLASTS = new ArrayList<>();

    /** A War Creeper's blast goes on without it: three more, smaller, on toward where you were. */
    static void exploded(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getExplosion().getDirectSourceEntity() instanceof GevurahMobs.WarCreeper c)) return;
        Vec3 way = c.aim().subtract(c.position());
        way = way.horizontalDistanceSqr() < 0.01 ? Vec3.directionFromRotation(0, c.getYRot()) : way.normalize();
        for (int k = 1; k <= 3; k++) BLASTS.add(new Blast(level, c.position().add(way.scale(3.2 * k)).add(0, 0.3, 0), level.getGameTime() + 7L * k));
    }

    public static void tick(ServerLevel level) {
        long now = level.getGameTime();
        for (Blast b : List.copyOf(BLASTS)) if (b.level == level && now >= b.when) {
            BLASTS.remove(b);
            level.explode(null, b.at.x, b.at.y, b.at.z, 1.7f, Level.ExplosionInteraction.MOB);
        }
        for (Rising r : List.copyOf(RISING)) {
            if (r.level != level) continue;
            if (now < r.when) {
                level.sendParticles(ModParticles.DARK_FLAME.get(), r.at.x, r.at.y + 0.2, r.at.z, 8, 0.5, 0.1, 0.5, 0.05);
                if (now % 8 == 0) level.playSound(null, BlockPos.containing(r.at), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 1.2f, 0.6f);
                continue;
            }
            RISING.remove(r);
            rise(level, r.type, r.at, r.yaw);
        }
    }

    /** Raises a Golachab: the same creature again, wrapped in dark fire. */
    public static Mob rise(ServerLevel level, EntityType<?> type, Vec3 at, float yaw) {
        if (!(type.create(level, EntitySpawnReason.TRIGGERED) instanceof Mob m)) return null;
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), EntitySpawnReason.TRIGGERED, null);
        m.getPersistentData().putBoolean(BURNER, true);
        m.setCustomName(Component.translatable("entity.darktorch.golachab"));
        if (m instanceof darktorch.abyss.mob.GevurahMobs.Gremlin p) p.getUp();
        m.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
        level.addFreshEntity(m);
        level.playSound(null, m.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.4f, 0.5f);
        level.sendParticles(ModParticles.DARK_FLAME.get(), at.x, at.y + 1, at.z, 50, 0.4, 0.8, 0.4, 0.08);
        return m;
    }

    /** The fire on a burner. */
    static void wreathe(ServerLevel level, Mob m) {
        if (!burner(m)) return;
        // Fire can't hurt it (see rise), so it can wear it.
        m.setRemainingFireTicks(40);
        level.sendParticles(ModParticles.DARK_FLAME.get(), m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(), 7, m.getBbWidth() * 0.45, m.getBbHeight() * 0.3, m.getBbWidth() * 0.45, 0.02);
        level.sendParticles(ParticleTypes.FLAME, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 2, m.getBbWidth() * 0.4, m.getBbHeight() * 0.28, m.getBbWidth() * 0.4, 0.01);
        if (m.tickCount % 3 == 0) level.sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + m.getBbHeight() * 0.8, m.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
    }
}
