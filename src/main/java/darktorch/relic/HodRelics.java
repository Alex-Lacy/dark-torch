package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Four of Hod's relics (relics/build-entries/09-hod.md): the Helmet of Salvation, the Void Sling, the Iron Road and the Poison
 * Cylinder. Each is small, so they share a file.
 */
public final class HodRelics {
    private HodRelics() {}

    // ---- The Helmet of Salvation ----

    /** Nothing gets into a wearer's head: no nausea, blindness or darkness takes hold. Its dark sight is on the client (DarkTorchClient). */
    static void headStaysClear(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player p) || !Relics.isWorn(p, Relics.HELMET_OF_SALVATION.get())) return;
        var effect = event.getEffectInstance().getEffect();
        if (effect.is(MobEffects.NAUSEA) || effect.is(MobEffects.BLINDNESS) || effect.is(MobEffects.DARKNESS))
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // ---- The Void Sling ----

    /** Once every 3 seconds, two and a half times as far as a throw. */
    public static final int SLING_EVERY = 60;
    public static final float SLING_SPEED = 1.5f * 2.5f;
    private static final String SLUNG = "darktorch_void_sling", SLING_READY = "darktorch_void_sling_ready";

    public static final class VoidSling extends RelicItem implements RelicItem.Power {
        public VoidSling(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            return sling(p);
        }
    }

    /** Fires a pearl that costs nothing and harms nobody when it lands. */
    public static boolean sling(ServerPlayer p) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(SLING_READY, 0)) return false;
        p.getPersistentData().putLong(SLING_READY, now + SLING_EVERY);
        ThrownEnderpearl pearl = new ThrownEnderpearl(level, p, new ItemStack(Items.ENDER_PEARL));
        pearl.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, SLING_SPEED, 1);
        pearl.getPersistentData().putBoolean(SLUNG, true);
        level.addFreshEntity(pearl);
        level.playSound(null, p.blockPosition(), SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 0.6f, 0.6f);
        return true;
    }

    static void landed(net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl event) {
        if (!event.getPearlEntity().getPersistentData().getBooleanOr(SLUNG, false)) return;
        event.setAttackDamage(0);
        if (event.getPearlEntity().level() instanceof ServerLevel level) RelicShow.at(level, RelicShow.Kind.SLING, event.getPrev().add(0, 1, 0), event.getTarget().add(0, 1, 0), 16);
    }

    // ---- The Iron Road ----

    /** With an empty hand, a wearer lays a rail for free on the block they use. Rails laid so drop nothing. Not yet: laying ahead while walking. */
    static void layRail(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !p.getMainHandItem().isEmpty() || !Relics.isWorn(p, Relics.IRON_ROAD.get())) return;
        if (lay(p.level(), p, event.getPos().above())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    public static boolean lay(Level level, Player p, BlockPos at) {
        BlockState rail = Relics.IRON_ROAD_RAIL.get().defaultBlockState();
        if (!level.getBlockState(at).canBeReplaced() || !rail.canSurvive(level, at) || !level.mayInteract(p, at) || !p.mayBuild()) return false;
        if (level.isClientSide()) return true;
        level.setBlock(at, rail, 3);
        level.playSound(null, at, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8f, 1f);
        return true;
    }

    // ---- The Poison Cylinder ----

    public static final int GAS_LASTS = 20 * 15, GAS_MOST = 24;
    public static final double GAS_REACH = 12;
    /** A second's harm in the cloud: 3 hearts to a mob, a quarter of that to a boss, a heart to a player. */
    public static final float GAS_MOB = 6, GAS_BOSS = 1.5f, GAS_PLAYER = 2;
    private static final String GASSED = "darktorch_gassed";

    record Cloud(ResourceKey<Level> level, Vec3 at, long until, java.util.UUID by) {}

    private static final List<Cloud> CLOUDS = new ArrayList<>();

    public static final class PoisonCylinder extends RelicItem {
        public PoisonCylinder(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            open(server, player);
            // One charge: opened, it's spent, and back in the pool for someone else to find.
            stack.shrink(1);
            RelicRegister.of(server).lost(this);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    public static void open(ServerLevel level, Player by) {
        CLOUDS.add(new Cloud(level.dimension(), by.position(), level.getGameTime() + GAS_LASTS, by.getUUID()));
        RelicShow.at(level, RelicShow.Kind.GAS, by.position(), GAS_LASTS);
        level.playSound(null, by.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.2f, 0.5f);
    }

    /** Every second the clouds burn whatever breathes in them. */
    static void gas(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || CLOUDS.isEmpty()) return;
        long now = level.getGameTime();
        CLOUDS.removeIf(c -> c.level == level.dimension() && now >= c.until);
        for (Cloud c : List.copyOf(CLOUDS)) {
            if (c.level != level.dimension()) continue;
            if (now % 20 == 0) breathe(level, c);
        }
    }

    public static void breathe(ServerLevel level, Cloud c) {
        Player by = level.getPlayerByUUID(c.by);
        int n = 0;
        // The nearest breathe it first, so the most it can harm are the ones in the thick of it.
        var near = new java.util.ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, new AABB(c.at, c.at).inflate(GAS_REACH), e -> e.isAlive() && e.distanceToSqr(c.at) <= GAS_REACH * GAS_REACH));
        near.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(c.at)));
        for (LivingEntity e : near) {
            if (e instanceof Player pl && (pl.isCreative() || pl.isSpectator() || Beak.breathesFreely(pl))) continue;
            if (!(e instanceof Player) && n++ >= GAS_MOST) continue;
            float harm = e instanceof Player ? GAS_PLAYER : ClarentItem.great(e) ? GAS_BOSS : GAS_MOB;
            e.getPersistentData().putBoolean(GASSED, true);
            e.hurtServer(level, by == null ? level.damageSources().magic() : level.damageSources().indirectMagic(by, by), harm);
        }
    }

    /** Whatever the gas kills gives no experience. */
    static void noExperience(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().getBooleanOr(GASSED, false) && event.getEntity().getLastDamageSource() != null
                && (event.getEntity().getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC) || event.getEntity().getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC))) event.setCanceled(true);
    }

    /** For tests: a cloud opened here now. */
    /** Whether someone stands in a Poison Cylinder's gas. */
    static boolean inGas(LivingEntity e) {
        for (Cloud c : CLOUDS) if (c.level == e.level().dimension() && e.distanceToSqr(c.at) <= GAS_REACH * GAS_REACH) return true;
        return false;
    }

    public static Cloud cloudAt(ServerLevel level, Player by) {
        return new Cloud(level.dimension(), by.position(), level.getGameTime() + GAS_LASTS, by.getUUID());
    }


    // ---- The Hand of Glory ----

    /** A lit finger burns for a minute. Five fingers: the hand's durability. */
    public static final int GLORY_LASTS = 20 * 60;
    private static final String GLORY = "darktorch_glory_until";

    public static final class HandOfGlory extends RelicItem {
        public HandOfGlory(Properties properties) {
            super(properties, Grade.ASSIAH, false);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (glory(player)) return InteractionResult.FAIL;
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            light(p);
            player.getItemInHand(hand).hurtAndBreak(1, p, hand);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    public static void light(ServerPlayer p) {
        p.getPersistentData().putLong(GLORY, p.level().getGameTime() + GLORY_LASTS);
        RelicShow.on(p, RelicShow.Kind.GLORY, GLORY_LASTS);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.6f, 0.7f);
    }

    /** Whether a finger is burning for someone. Its flame gives no light. */
    public static boolean glory(Player p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(GLORY, 0);
    }

    /** Nothing that hasn't noticed a lit hand's bearer will start to now. */
    static void unnoticed(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player p && glory(p) && !(event.getEntity() instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p)) event.setCanceled(true);
    }

    /** Striking anything puts the finger out. */
    static void struckPutsOut(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player p && glory(p)) {
            p.getPersistentData().remove(GLORY);
            // Tell the clients too, or its flame burns on where they can see it.
            RelicShow.on(p, RelicShow.Kind.GLORY, 0);
        }
    }

    // ---- Red Tape ----

    /** Tied for 6 seconds, and not again for 10. Eight lengths: the roll's durability. */
    public static final int TIED = 20 * 6, RETIE = 20 * 10;
    private static final String TIED_UNTIL = "darktorch_red_tape";

    public static final class RedTape extends Item {
        public RedTape(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
            if (!(target instanceof net.minecraft.world.entity.Mob mob) || !(player.level() instanceof ServerLevel)) return InteractionResult.PASS;
            if (!tie(mob)) return InteractionResult.FAIL;
            stack.hurtAndBreak(1, player, hand);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** Ties up a mob below a miniboss: it can neither move nor hurt anything. Not yet: sealing doors, chests and corridors. */
    public static boolean tie(net.minecraft.world.entity.Mob mob) {
        long now = mob.level().getGameTime();
        if (ClarentItem.huge(mob) || now < mob.getPersistentData().getLongOr(TIED_UNTIL, Long.MIN_VALUE / 2) + RETIE - TIED) return false;
        mob.getPersistentData().putLong(TIED_UNTIL, now + TIED);
        RelicShow.on(mob, RelicShow.Kind.TAPE, TIED);
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SLOWNESS, TIED, 9, false, true));
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.WEAKNESS, TIED, 9, false, true));
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1f, 1.3f);
        return true;
    }

    public static boolean tied(LivingEntity e) {
        return e.level().getGameTime() < e.getPersistentData().getLongOr(TIED_UNTIL, 0);
    }

    /** Someone tied up strikes nothing. */
    static void tiedCantStrike(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity by && by == event.getSource().getDirectEntity() && tied(by)) event.setCanceled(true);
    }

    // ---- The Passing Bell ----

    public static final int TOLLS = 9, BELL_EVERY = 20 * 120, STUN = 20 * 3;
    public static final double BELL_CALLS = 48, BELL_BURSTS = 8;
    private static final String BELL_READY = "darktorch_bell_ready";

    record Bell(ResourceKey<Level> level, Vec3 at, long rung, java.util.UUID by) {}

    private static final List<Bell> BELLS = new ArrayList<>();

    public static final class PassingBell extends RelicItem {
        public PassingBell(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            if (server.getGameTime() < p.getPersistentData().getLongOr(BELL_READY, 0)) return InteractionResult.FAIL;
            p.getPersistentData().putLong(BELL_READY, server.getGameTime() + BELL_EVERY);
            ring(server, p);
            // It hangs where you stood until its ninth toll.
            player.getItemInHand(hand).shrink(1);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    public static void ring(ServerLevel level, Player by) {
        BELLS.add(new Bell(level.dimension(), by.position().add(0, 1.6, 0), level.getGameTime(), by.getUUID()));
        RelicShow.at(level, RelicShow.Kind.BELL, by.position().add(0, 1.6, 0), (TOLLS - 1) * 20);
    }

    static void tolls(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || BELLS.isEmpty()) return;
        long now = level.getGameTime();
        for (Bell b : List.copyOf(BELLS)) {
            if (b.level != level.dimension()) continue;
            long since = now - b.rung;
            if (since % 20 != 0) continue;
            int toll = (int) (since / 20) + 1;
            toll(level, b, toll);
            if (toll >= TOLLS) BELLS.remove(b);
        }
    }

    /** One toll: every mob within 48 goes to the bell and forgets whoever rang it; the ninth stuns what's near, and the bell comes back. */
    public static void toll(ServerLevel level, Bell b, int toll) {
        level.playSound(null, BlockPos.containing(b.at), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 3f, toll == TOLLS ? 0.5f : 0.8f);
        for (net.minecraft.world.entity.Mob m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(b.at, b.at).inflate(BELL_CALLS), m -> m.isAlive() && m.distanceToSqr(b.at) <= BELL_CALLS * BELL_CALLS)) {
            if (m.getTarget() instanceof Player) m.setTarget(null);
            m.getNavigation().moveTo(b.at.x, b.at.y, b.at.z, 1.1);
        }
        if (toll < TOLLS) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(b.at, b.at).inflate(BELL_BURSTS), e -> e.isAlive() && e.distanceToSqr(b.at) <= BELL_BURSTS * BELL_BURSTS)) {
            if (e instanceof Player pl && (pl.getUUID().equals(b.by) || !pl.canHarmPlayer(level.getPlayerByUUID(b.by) == null ? pl : level.getPlayerByUUID(b.by)))) continue;
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SLOWNESS, STUN, 9, false, true));
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.WEAKNESS, STUN, 9, false, true));
            if (e instanceof net.minecraft.world.entity.Mob m) m.getNavigation().stop();
        }
        Player by = level.getPlayerByUUID(b.by);
        ItemStack bell = RelicRegister.of(level).again(Relics.PASSING_BELL.get());
        if (by != null && by.level() == level && by.distanceToSqr(b.at) <= BELL_CALLS * BELL_CALLS && by.getInventory().add(bell)) return;
        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, b.at.x, b.at.y, b.at.z, bell));
    }

    /** Whether someone's gas or bell is still about. */
    public static boolean about(Player by) {
        return CLOUDS.stream().anyMatch(c -> c.by.equals(by.getUUID())) || BELLS.stream().anyMatch(b -> b.by.equals(by.getUUID()));
    }

    /** For tests: a bell rung here now. */
    public static Bell bellAt(ServerLevel level, Player by) {
        return new Bell(level.dimension(), by.position(), level.getGameTime(), by.getUUID());
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        CLOUDS.clear();
        BELLS.clear();
    }
}
