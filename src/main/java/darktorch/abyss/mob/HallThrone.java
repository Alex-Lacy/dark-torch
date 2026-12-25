package darktorch.abyss.mob;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One of the eight. It's something to stand behind, until the Elder wants it. */
public class HallThrone extends Entity {
    private static final EntityDataAccessor<Integer> HELD = SynchedEntityData.defineId(HallThrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLIES = SynchedEntityData.defineId(HallThrone.class, EntityDataSerializers.BOOLEAN);
    private static final double DIRECT = 3, NEAR = 1.5, REACH = 3, FALL = 0.05;
    private @Nullable GreatScales of;

    public HallThrone(EntityType<? extends HallThrone> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void stand(GreatScales of, Vec3 at, float yaw) {
        this.of = of;
        snapTo(at.x, at.y, at.z, yaw, 0);
    }

    public boolean flies() {
        return entityData.get(FLIES);
    }

    /** Whoever has it over his head. */
    public @Nullable Entity held() {
        int id = entityData.get(HELD);
        return id < 0 ? null : level().getEntity(id);
    }

    boolean stands() {
        return !flies() && entityData.get(HELD) < 0;
    }

    void lifted(Disputer by) {
        entityData.set(HELD, by.getId());
    }

    /** So that it comes down on a place. */
    void thrown(Vec3 from, Vec3 to) {
        entityData.set(HELD, -1);
        entityData.set(FLIES, true);
        setPos(from);
        Vec3 way = to.subtract(from);
        double t = Math.max(6, way.horizontalDistance() / 1.15);
        setDeltaMovement(way.x / t, way.y / t + FALL * t / 2, way.z / t);
    }

    @Override
    public void tick() {
        super.tick();
        if (held() instanceof Disputer d) {
            setPos(d.position().add(0, d.lift(0) * 3.1, 0).add(Vec3.directionFromRotation(0, d.getYRot()).scale(1.4 - d.lift(0))));
            return;
        }
        if (!flies()) return;
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        setDeltaMovement(v.x, v.y - FALL, v.z);
        setXRot(getXRot() + 24);
        if (!(level() instanceof ServerLevel level)) return;
        boolean hits = of != null && of.players().stream().anyMatch(p -> p.getBoundingBox().intersects(getBoundingBox().inflate(0.2)));
        if (hits || of == null || getY() <= of.getY() || !of.holds(position(), 0.5) || tickCount > 12000 || level.getBlockState(blockPosition()).is(darktorch.abyss.AbyssBlocks.JUDGMENT_LIGHT.get())) breaks(level);
    }

    private void breaks(ServerLevel level) {
        Vec3 at = position();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GILDED_BLACKSTONE.defaultBlockState()), at.x, at.y + 0.8, at.z, 90, 0.7, 0.7, 0.7, 0.2);
        if (of != null) {
            of.sound(Voices.ELDER_THRONE_LANDS.get(), at, 3.5f, 0.7f);
            Blows.ripple(level, new Vec3(at.x, of.getY(), at.z), 4, 0.45);
            of.clear(level, at, 3.5);
            if (of.elder() != null) for (ServerPlayer p : of.players()) {
                double d = p.position().add(0, 0.9, 0).distanceTo(at.add(0, 0.9, 0));
                if (d < REACH && Blows.hit(level, of.elder(), p, (d < 1.6 ? DIRECT : NEAR) * of.harder())) Blows.push(p, p.position().subtract(at), 0.7, 0.35);
            }
        }
        discard();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HELD, -1);
        builder.define(FLIES, false);
    }

    @Override public boolean isPickable() { return stands(); }
    @Override public boolean canBeCollidedWith(@Nullable Entity other) { return stands() && !(other instanceof Disputer); }
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
