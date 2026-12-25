package darktorch.abyss.mob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A head of the {@link Hydra} that has been cut off. It lies where it fell for a moment, and then it goes home to plant itself. */
public class SeveredHead extends Entity {
    /** How long it lies there, and how fast it goes after that. */
    public static final int LIES = 60;
    private static final double CRAWLS = 0.085;

    public enum Act { FALL, LIE, CRAWL, PINNED, ASH }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(SeveredHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GREEN = SynchedEntityData.defineId(SeveredHead.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> CHARRED = SynchedEntityData.defineId(SeveredHead.class, EntityDataSerializers.FLOAT);

    @Nullable Hydra of;
    /** Where it's going, or -1. */
    int socket = -1;
    private int since, blocked;
    private double fall;
    private float pitch = 1;
    final Hydra.Burn burn = new Hydra.Burn();

    // ---- Client only ----
    public float gone, goneWas;

    public SeveredHead(EntityType<? extends SeveredHead> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void falls(Hydra of, HydraHead from, Vec3 at, Vec3 out) {
        this.of = of;
        pitch = from.pitch();
        entityData.set(GREEN, from.green());
        if (from.green()) socket = from.socket;
        float yaw = (float) Math.toDegrees(Math.atan2(-out.x, out.z));
        snapTo(at.x, at.y, at.z, yaw, 0);
        fall = 0.15;
        setDeltaMovement(out.scale(0.16));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ACT, 0);
        builder.define(GREEN, false);
        builder.define(CHARRED, 0f);
    }

    public Act act() {
        return Act.values()[Math.floorMod(entityData.get(ACT), Act.values().length)];
    }

    private void act(Act to) {
        entityData.set(ACT, to.ordinal());
        since = 0;
    }

    public boolean green() {
        return entityData.get(GREEN);
    }

    public float charred() {
        return entityData.get(CHARRED);
    }

    /** As good as finished, for as long as it stays that way. */
    boolean finished() {
        return act() == Act.PINNED || act() == Act.ASH;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) {
            step(level);
            return;
        }
        goneWas = gone;
        gone += act() == Act.CRAWL ? 0.16f : 0;
    }

    private void step(ServerLevel level) {
        if (of == null || of.isRemoved()) {
            discard();
            return;
        }
        since++;
        BlockState over = level.getBlockState(blockPosition());
        boolean under = over.isCollisionShapeFullBlock(level, blockPosition()) && getY() >= of.getY() - 0.1;
        if (act() != Act.FALL && act() != Act.ASH && under != (act() == Act.PINNED)) {
            act(under ? Act.PINNED : Act.LIE);
            if (under) level.playSound(null, blockPosition(), Voices.HYDRA_BURIED.get(), getSoundSource(), 1.2f, pitch);
            // It doesn't wait as long the second time.
            else since = LIES - 24;
        }
        switch (act()) {
            case FALL -> {
                fall -= 0.06;
                Vec3 to = position().add(getDeltaMovement()).add(0, fall, 0), out = to.subtract(of.position()).multiply(1, 0, 1);
                if (out.length() > darktorch.abyss.Mire.WIDE - 1.6) to = new Vec3(getX(), to.y, getZ());
                if (to.y > of.getY()) {
                    setPos(to);
                    return;
                }
                setPos(to.x, of.getY(), to.z);
                setDeltaMovement(Vec3.ZERO);
                act(Act.LIE);
                level.playSound(null, getX(), getY(), getZ(), Voices.HYDRA_FALLS.get(), getSoundSource(), 1.4f, 0.8f);
                level.sendParticles(HydraHead.mud(), getX(), getY() + 0.1, getZ(), 30, 0.5, 0.1, 0.5, 0.1);
                of.landed(level, this);
            }
            case LIE -> {
                if (burns(level)) return;
                if (since >= LIES && !burn.lit(level) && of.attended()) {
                    if (!green()) socket = of.empty(position());
                    if (socket >= 0) act(Act.CRAWL);
                    else since = LIES - 20;
                }
            }
            case CRAWL -> {
                if (burns(level)) return;
                if (!burn.lit(level) && of.attended()) crawl(level);
            }
            case PINNED -> {
                if (since % 110 == 30) level.playSound(null, blockPosition(), Voices.HYDRA_KNOCK.get(), getSoundSource(), 0.9f, pitch);
            }
            case ASH -> {
                if (since > 16) discard();
            }
        }
    }

    /** Whether that was the end of it. */
    private boolean burns(ServerLevel level) {
        burn.tick(level);
        if (charred() != burn.done()) entityData.set(CHARRED, burn.done());
        if (!burn.over()) return false;
        act(Act.ASH);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3, getZ(), 24, 0.4, 0.2, 0.4, 0.02);
        level.playSound(null, blockPosition(), Voices.HYDRA_SEALED.get(), getSoundSource(), 1.2f, 1.1f);
        return true;
    }

    private void crawl(ServerLevel level) {
        if (!green() && !of.isEmpty(socket, this)) {
            act(Act.LIE);
            since = LIES - 1;
            return;
        }
        Vec3 home = of.position().add(of.socket(socket)), way = home.subtract(position()).multiply(1, 0, 1);
        if (way.length() < 0.5) {
            of.planted(level, this);
            discard();
            return;
        }
        way = way.normalize();
        // Round the trunk, not through it.
        Vec3 out = position().subtract(of.position()).multiply(1, 0, 1);
        if (out.length() < 2.6 && out.dot(way) < 0) way = way.add(out.normalize().scale(1.2 * (2.6 - out.length()) + 0.4)).normalize();
        float yaw = Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), 9);
        setYRot(yaw);
        // In pulls, like something without legs.
        double pull = CRAWLS * (0.55 + 0.9 * Math.max(0, Math.sin(since * 0.42)));
        Vec3 to = position().add(way.scale(pull));
        BlockPos ahead = BlockPos.containing(to.add(way.scale(0.35)).add(0, 0.2, 0));
        if (!ahead.equals(blockPosition()) && level.getBlockState(ahead).isCollisionShapeFullBlock(level, ahead)) {
            // Along whatever's in the way, if it can.
            Vec3 along = new Vec3(-way.z, 0, way.x).scale(blocked / 30 % 2 == 0 ? pull : -pull);
            blocked++;
            to = position().add(along);
            BlockPos beside = BlockPos.containing(to.add(along.normalize().scale(0.35)).add(0, 0.2, 0));
            if (!beside.equals(blockPosition()) && level.getBlockState(beside).isCollisionShapeFullBlock(level, beside)) return;
        }
        setPos(to);
        if (since % 15 == 0) level.playSound(null, getX(), getY(), getZ(), Voices.HYDRA_CRAWLS.get(), getSoundSource(), 0.9f, 0.9f + random.nextFloat() * 0.2f);
        if (since % 4 == 0) level.sendParticles(HydraHead.mud(), getX(), getY() + 0.1, getZ(), 3, 0.25, 0.05, 0.25, 0.02);
    }

    @Override public boolean isPickable() { return act() != Act.PINNED && act() != Act.ASH; }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public net.minecraft.world.level.material.PushReaction getPistonPushReaction() { return net.minecraft.world.level.material.PushReaction.IGNORE_ENTITY; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
