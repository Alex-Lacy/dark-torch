package darktorch.abyss.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One of the Younger's three. It goes straight at somebody on the ground, and round after somebody who isn't. */
public class RebukeBolt extends Entity {
    private static final double SPEED = 0.85;
    private @Nullable GreatScales of;
    private @Nullable Disputer by;
    private @Nullable ServerPlayer at;
    private double hearts;

    public RebukeBolt(EntityType<? extends RebukeBolt> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static void loose(ServerLevel level, GreatScales of, Disputer by, ServerPlayer at, Vec3 from, double hearts, double aside) {
        RebukeBolt b = new RebukeBolt(TiferetMobs.REBUKE_BOLT.get(), level);
        b.of = of;
        b.by = by;
        b.at = at;
        b.hearts = hearts;
        b.setPos(from);
        b.setDeltaMovement(at.position().add(0, 0.9, 0).subtract(from).normalize().yRot((float) aside).scale(SPEED));
        level.addFreshEntity(b);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position(), to = from.add(getDeltaMovement());
        if (level() instanceof ServerLevel level) {
            if (of == null || by == null || tickCount > 80 || !of.holds(to, 0.5)) {
                goes(level, from);
                return;
            }
            // A throne stops it, and so does the wall he raised himself.
            boolean stone = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS
                    || of.thrones().stream().anyMatch(t -> t.stands() && t.getBoundingBox().clip(from, to).isPresent());
            if (stone) {
                goes(level, from);
                return;
            }
            for (ServerPlayer p : of.players()) if (p.getBoundingBox().inflate(0.3).clip(from, to).isPresent()) {
                if (Blows.hit(level, by, p, hearts)) Blows.push(p, getDeltaMovement(), 0.25, 0.1);
                goes(level, from);
                return;
            }
            boolean flier = at != null && at.isAlive() && !at.onGround() && at.getY() > of.getY() + 1.8;
            if (flier) {
                Vec3 want = at.position().add(0, 0.9, 0).subtract(from).normalize(), v = getDeltaMovement().normalize();
                setDeltaMovement(v.add(want.subtract(v).scale(0.16)).normalize().scale(SPEED));
                needsSync = true;
            }
        }
        setPos(to);
        if (level().isClientSide()) level().addParticle(ParticleTypes.END_ROD, from.x, from.y, from.z, 0, 0, 0);
    }

    private void goes(ServerLevel level, Vec3 where) {
        level.sendParticles(ParticleTypes.END_ROD, where.x, where.y, where.z, 10, 0.1, 0.1, 0.1, 0.12);
        discard();
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
