package darktorch.abyss.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The serpent at the foot of a tree of knowledge. It winds round the trunk and back down, says nothing, can't be hurt and never leaves.
 * It takes the nearest trunk one block thick for its own; with none, it lies in a ring on the ground.
 */
public class TreeSerpent extends Quiet {
    private static final EntityDataAccessor<Boolean> WINDS = SynchedEntityData.defineId(TreeSerpent.class, EntityDataSerializers.BOOLEAN);
    /** On the client: how far its head has come away from the tree toward somebody, 0 to 1, now and a tick ago. */
    public float minds, minded;

    public TreeSerpent(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WINDS, false);
    }

    @Override
    public int dies() {
        return 20;
    }

    /** Has it a tree? */
    public boolean winds() {
        return entityData.get(WINDS);
    }

    @Override
    protected void step(ServerLevel level) {
        if (at % 40 != 1) return;
        BlockPos trunk = trunk(level);
        entityData.set(WINDS, trunk != null);
        if (trunk != null) snapTo(Vec3.atBottomCenterOf(trunk), 0, 0);
    }

    private @Nullable BlockPos trunk(ServerLevel level) {
        BlockPos here = blockPosition(), best = null;
        for (BlockPos p : BlockPos.betweenClosed(here.offset(-2, 0, -2), here.offset(2, 0, 2)))
            if (stem(level, p) && (best == null || p.distSqr(here) < best.distSqr(here))) best = p.immutable();
        // Down to where it comes out of the ground, wherever it was let go.
        while (best != null && level.getBlockState(best.below()).is(level.getBlockState(best).getBlock())) best = best.below();
        return best;
    }

    /** Four high, one thick, and clear of its roots by its second block. */
    private static boolean stem(ServerLevel level, BlockPos p) {
        for (int y = 0; y < 4; y++) if (!level.getBlockState(p.above(y)).isCollisionShapeFullBlock(level, p.above(y))) return false;
        for (var way : net.minecraft.core.Direction.Plane.HORIZONTAL) if (level.getBlockState(p.above(2).relative(way)).isCollisionShapeFullBlock(level, p.above(2).relative(way))) return false;
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (!level().isClientSide()) return;
        minded = minds;
        minds += ((level().getNearestPlayer(this, 9) == null ? 0 : 1) - minds) * 0.03f;
    }

    /** From beside the trunk, not inside it. */
    @Override
    public Vec3 getLightProbePosition(float partial) {
        return super.getLightProbePosition(partial).add(1, 0, 0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {}

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected net.minecraft.sounds.@Nullable SoundEvent getAmbientSound() {
        return null;
    }
}
