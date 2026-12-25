package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
        if (event.getPearlEntity().getPersistentData().getBooleanOr(SLUNG, false)) event.setAttackDamage(0);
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
        level.playSound(null, by.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.2f, 0.5f);
    }

    /** Every tick, the clouds drift yellow; every second they burn whatever breathes in them. */
    static void gas(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || CLOUDS.isEmpty()) return;
        long now = level.getGameTime();
        CLOUDS.removeIf(c -> c.level == level.dimension() && now >= c.until);
        for (Cloud c : List.copyOf(CLOUDS)) {
            if (c.level != level.dimension()) continue;
            level.sendParticles(new DustParticleOptions(0xD8D040, 3f), c.at.x, c.at.y + 1, c.at.z, 12, GAS_REACH / 2, 1.5, GAS_REACH / 2, 0);
            if (now % 20 == 0) breathe(level, c);
        }
    }

    public static void breathe(ServerLevel level, Cloud c) {
        Player by = level.getPlayerByUUID(c.by);
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c.at, c.at).inflate(GAS_REACH), e -> e.isAlive() && e.distanceToSqr(c.at) <= GAS_REACH * GAS_REACH)) {
            if (e instanceof Player pl && (pl.isCreative() || pl.isSpectator())) continue;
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
    public static Cloud cloudAt(ServerLevel level, Player by) {
        return new Cloud(level.dimension(), by.position(), level.getGameTime() + GAS_LASTS, by.getUUID());
    }

}
