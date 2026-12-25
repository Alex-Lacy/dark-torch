package darktorch.abyss.mob;

import darktorch.abyss.Netzach;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the {@link Hydra} spits at a flame. It comes down where the flame was. */
public class HydraGlob extends Entity {
    private static final int FLIES = 18;
    private static final double FALLS = 0.06, HEARTS = 2;
    private @Nullable Hydra of;
    private @Nullable HydraHead by;

    public HydraGlob(EntityType<? extends HydraGlob> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static void spat(ServerLevel level, Hydra of, HydraHead by, Vec3 from, Vec3 to) {
        HydraGlob g = new HydraGlob(NetzachMobs.HYDRA_GLOB.get(), level);
        g.of = of;
        g.by = by;
        g.setPos(from);
        Vec3 off = to.add(0, 0.2, 0).subtract(from);
        g.setDeltaMovement(off.x / FLIES, off.y / FLIES + FALLS * (FLIES - 1) / 2, off.z / FLIES);
        level.addFreshEntity(g);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position(), to = from.add(getDeltaMovement());
        setDeltaMovement(getDeltaMovement().add(0, -FALLS, 0));
        if (level() instanceof ServerLevel level) {
            if (of == null || by == null || tickCount > 80) {
                discard();
                return;
            }
            var hit = level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            boolean lands = hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS || to.y <= of.getY();
            for (ServerPlayer p : of.players()) lands |= p.getBoundingBox().inflate(0.35).clip(from, to).isPresent();
            if (lands) {
                bursts(level, hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS ? hit.getLocation() : to, hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS ? hit.getBlockPos() : null);
                return;
            }
        }
        setPos(to);
        if (level().isClientSide()) level().addParticle(ParticleTypes.SPIT, from.x, from.y, from.z, 0, 0, 0);
    }

    private void bursts(ServerLevel level, Vec3 at, @Nullable BlockPos on) {
        level.playSound(null, at.x, at.y, at.z, Voices.HYDRA_SPLASH.get(), getSoundSource(), 1.6f, 0.8f);
        level.sendParticles(ParticleTypes.SPIT, at.x, at.y + 0.3, at.z, 30, 0.6, 0.3, 0.6, 0.05);
        level.sendParticles(ParticleTypes.ITEM_SLIME, at.x, at.y + 0.3, at.z, 24, 0.6, 0.3, 0.6, 0.05);
        for (ServerPlayer p : of.players()) if (p.position().add(0, 0.6, 0).distanceTo(at) < 1.7) {
            Blows.hit(level, by, p, HEARTS);
            p.addEffect(new MobEffectInstance(Netzach.SAPPED, 40));
        }
        // It puts out one fire, and comes for it again if it's lit again.
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(at).offset(-1, -1, -1), BlockPos.containing(at).offset(1, 1, 1))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof BaseFireBlock) level.removeBlock(p, false);
            else if (CampfireBlock.isLitCampfire(s)) level.setBlock(p, s.setValue(CampfireBlock.LIT, false), 3);
            else continue;
            level.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, getSoundSource(), 1, 0.8f);
        }
        if (on != null) of.spatOn(level, on);
        discard();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
