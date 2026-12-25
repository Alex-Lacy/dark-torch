package darktorch.abyss.mob;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The part of a pan that can be stood on and hit. {@link GreatScales} says where it is, on both sides, and draws it. */
public class ScalePan extends Entity {
    private static final EntityDataAccessor<Integer> OF = SynchedEntityData.defineId(ScalePan.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LEFT = SynchedEntityData.defineId(ScalePan.class, EntityDataSerializers.BOOLEAN);

    public ScalePan(EntityType<? extends ScalePan> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void under(GreatScales of, boolean left) {
        entityData.set(OF, of.getId());
        entityData.set(LEFT, left);
        setPos(of.position().add(of.pan(left, 0)).add(0, -0.3, 0));
    }

    private @Nullable GreatScales scales() {
        return level().getEntity(entityData.get(OF)) instanceof GreatScales s ? s : null;
    }

    @Override
    public void tick() {
        super.tick();
        GreatScales s = scales();
        if (s == null) {
            if (!level().isClientSide()) discard();
            return;
        }
        Vec3 to = s.position().add(s.pan(entityData.get(LEFT), 0)).add(0, -0.3, 0), by = to.subtract(position());
        // Whoever's in it goes with it. A player is moved by their own game.
        if (by.lengthSqr() > 1e-6 && by.lengthSqr() < 4) for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0, 0.7, 0), p -> p.getY() > getBoundingBox().maxY - 0.6))
            if (p.isLocalPlayer()) p.setPos(p.getX() + by.x, Math.max(p.getY() + by.y, to.y + getBbHeight()), p.getZ() + by.z);
        setPos(to);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        GreatScales s = scales();
        if (s == null || !s.fighting() || source.getEntity() == null) return false;
        Entity by = source.getDirectEntity() != null ? source.getDirectEntity() : source.getEntity();
        Vec3 way = by == source.getEntity() ? by.getLookAngle() : by.getDeltaMovement();
        s.struck(level, entityData.get(LEFT), way.horizontalDistanceSqr() < 1e-4 ? new Vec3(0, 0, 1) : way);
        return true;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OF, -1);
        builder.define(LEFT, true);
    }

    @Override public boolean isPickable() { return true; }
    @Override public boolean canBeCollidedWith(@Nullable Entity other) { return other instanceof Player; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
