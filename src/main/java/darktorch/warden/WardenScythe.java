package darktorch.warden;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Grave Warden's scythe in the air: spinning out 12 blocks (or to the first wall) and back to its hand. It cuts
 * each thing it passes once a throw, and grounds a flying player it hits.
 */
public class WardenScythe extends Entity {
    public static final double RANGE = 12, SPEED = 0.8;
    public static final int GROUNDED_TICKS = 100;
    /** Clients see it a little late: it waits in the hand this long, so that they see it arrive. */
    private static final int SETTLE_TICKS = 2;

    private GraveWarden owner;
    private Vec3 heading = Vec3.ZERO;
    private double flown;
    private boolean back;
    /** Ticks it has been in the hand. */
    private int home;
    private final Set<UUID> struck = new HashSet<>();

    public WardenScythe(EntityType<? extends WardenScythe> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /**
     * Throws it at a point. With a side (1 or -1) it is the wide arc: thrown side-arm, it curves out to that side, comes
     * across the point from the side, and returns along the other.
     */
    void launch(GraveWarden owner, Vec3 at, int side) {
        this.owner = owner;
        setPos(owner.hand());
        setYRot(owner.getYRot());
        Vec3 to = at.subtract(position());
        heading = to.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, owner.getYRot()) : to.normalize();
        if (side != 0) {
            start = position();
            reach = Math.clamp(to.length(), 6, RANGE);
            this.side = new Vec3(-heading.z, 0, heading.x).normalize().scale(side * WIDE);
        }
    }

    /** How far the wide arc swings out to the side. */
    public static final double WIDE = 4;
    private Vec3 start, side;
    private double reach, turn;

    public boolean wide() { return side != null; }

    /** The wide arc's point at a turn of 0 to 2 pi: out to one side, across the far point, back along the other. */
    Vec3 arc(double t) {
        return start.add(heading.scale(reach / 2 * (1 - Math.cos(t)))).add(side.scale(Math.sin(t)));
    }

    public double flown() { return flown; }
    public boolean comingBack() { return back; }

    @Override
    protected InterpolationHandler createInterpolationHandler() { return LinearInterpolationHandler.create(this); }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (owner == null || !owner.isAlive() || owner.isRemoved() || owner.armed()) {
            discard();
            return;
        }
        Vec3 from = position(), to;
        if (!back && side != null) {
            // Along the loop at its usual speed; homes to the hand for the last of it.
            double rate = Math.hypot(reach / 2 * Math.sin(turn), side.length() * Math.cos(turn));
            turn += SPEED / Math.max(0.3, rate);
            to = arc(Math.min(turn, Math.PI * 2));
            HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            flown += SPEED;
            if (wall.getType() != HitResult.Type.MISS) {
                to = from;
                back = true;
                level.playSound(null, getX(), getY(), getZ(), WardenSounds.CLANG.get(), SoundSource.HOSTILE, 0.8f, 1.6f);
            } else if (turn >= Math.PI * 1.75) back = true;
        } else if (!back) {
            double step = Math.min(SPEED, RANGE - flown);
            to = from.add(heading.scale(step));
            HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            flown += step;
            if (wall.getType() != HitResult.Type.MISS) {
                to = from;
                back = true;
                level.playSound(null, getX(), getY(), getZ(), WardenSounds.CLANG.get(), SoundSource.HOSTILE, 0.8f, 1.6f);
            } else if (flown >= RANGE) back = true;
        } else {
            Vec3 left = owner.hand().subtract(from);
            if (home > 0 || left.length() <= SPEED) {
                setPos(owner.hand());
                // Goes on the next tick, once clients know the hand holds it again: otherwise neither would be drawn for a moment.
                if (++home > SETTLE_TICKS) owner.catchScythe();
                return;
            }
            to = from.add(left.normalize().scale(SPEED));
        }
        setPos(to);
        if (tickCount % 4 == 0) level.playSound(null, getX(), getY(), getZ(), WardenSounds.SWEEP.get(), SoundSource.HOSTILE, 1.2f, 0.7f);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.25, getZ(), 1, 0.5, 0.1, 0.5, 0);
        for (LivingEntity e : owner.victims(level, getBoundingBox().inflate(0.3))) {
            if (!struck.add(e.getUUID())) continue;
            boolean flying = e instanceof ServerPlayer p && Grounding.flying(p);
            boolean hurt = e.hurtServer(level, damageSources().mobProjectile(this, owner), GraveWarden.scytheDamage());
            if (hurt) owner.landed();
            if (hurt && flying) Grounding.ground((ServerPlayer) e, GROUNDED_TICKS);
        }
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
}
