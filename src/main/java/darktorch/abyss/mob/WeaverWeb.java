package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import darktorch.abyss.Netzach;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A web across a gap. You can hardly see it from more than a dozen blocks off. It holds whoever flies into it, once. */
public class WeaverWeb extends Entity {
    private static final EntityDataAccessor<Float> WIDE = SynchedEntityData.defineId(WeaverWeb.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> ALONG_X = SynchedEntityData.defineId(WeaverWeb.class, EntityDataSerializers.BOOLEAN);
    private static final int LEAST = 4, MOST = 13;
    private @Nullable UUID weaver;
    private int torn = -1;

    public WeaverWeb(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Strings one through a point if there's something either side to hang it from. */
    public static boolean string(ServerLevel level, NetzachMobs.Weaver by, BlockPos through, Direction.Axis axis) {
        Direction one = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE), two = one.getOpposite();
        int a = reach(level, through, one), b = reach(level, through, two);
        if (a < 0 || b < 0 || a + b + 1 < LEAST || a + b + 1 > MOST) return false;
        float wide = a + b + 1;
        WeaverWeb web = NetzachMobs.WEB.get().create(level, EntitySpawnReason.NATURAL);
        if (web == null) return false;
        Vec3 mid = Vec3.atCenterOf(through).relative(one, (a - b) / 2.0);
        web.setPos(mid.x, mid.y - wide * 0.4, mid.z);
        web.size(wide, axis == Direction.Axis.X);
        if (!level.noCollision(web.getBoundingBox().deflate(1))) return false;
        web.weaver = by.getUUID();
        if (!level.addFreshEntity(web)) return false;
        by.hang(web);
        return true;
    }

    /** How many open blocks there are that way before something solid, or -1 if there's nothing. */
    private static int reach(ServerLevel level, BlockPos from, Direction way) {
        for (int k = 0; k < MOST; k++) if (!level.getBlockState(from.relative(way, k)).getCollisionShape(level, from.relative(way, k)).isEmpty()) return k - 1;
        return -1;
    }

    void size(float wide, boolean alongX) {
        entityData.set(WIDE, wide);
        entityData.set(ALONG_X, alongX);
        setBoundingBox(makeBoundingBox(position()));
    }

    public float wide() {
        return entityData.get(WIDE);
    }

    public boolean alongX() {
        return entityData.get(ALONG_X);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WIDE, 6f);
        builder.define(ALONG_X, true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (data == WIDE || data == ALONG_X) setBoundingBox(makeBoundingBox(position()));
    }

    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        double w = entityData == null ? 0.5 : wide() / 2, h = entityData == null ? 1 : wide() * 0.8, x = entityData == null || alongX() ? w : 0.15, z = entityData == null || alongX() ? 0.15 : w;
        return new AABB(at.x - x, at.y, at.z - z, at.x + x, at.y + h, at.z + z);
    }

    @Override
    public void tick() {
        if (!(level() instanceof ServerLevel level)) return;
        if (torn > 0 && --torn == 0) {
            discard();
            return;
        }
        if (torn >= 0) return;
        for (Player p : level.players()) {
            if (!AbyssRules.canHurt(p) || p.distanceToSqr(this) > 900) continue;
            // Fast enough to be on the far side by the next tick, so it's the way they came that's looked at.
            Vec3 was = new Vec3(p.xo, p.yo + 0.9, p.zo), now = p.position().add(0, 0.9, 0);
            AABB box = getBoundingBox().inflate(0.25);
            if (!box.intersects(p.getBoundingBox()) && box.clip(was, now.add(now.subtract(was))).isEmpty()) continue;
            if (p.onGround()) {
                torn = 1;
                playSound(SoundEvents.COBWEB_BREAK, 1, 1);
                return;
            }
            torn = Netzach.CAUGHT;
            darktorch.endgame.WingGauge.set(p, 0);
            p.addEffect(new MobEffectInstance(Netzach.WEBBED, Netzach.CAUGHT, 0, false, false, true));
            Vec3 at = getBoundingBox().getCenter();
            p.teleportTo(alongX() ? p.getX() : at.x, Math.clamp(p.getY(), getY(), getBoundingBox().maxY - 1.8), alongX() ? at.z : p.getZ());
            playSound(SoundEvents.COBWEB_PLACE, 1.6f, 0.6f);
            if (weaver != null && level.getEntity(weaver) instanceof NetzachMobs.Weaver w) w.feel(p, alongX());
            return;
        }
        // It lasts as long as somebody's looking after it, or there's nobody to see that nobody is.
        if (tickCount % 200 == 0 && (weaver == null || level.getEntity(weaver) == null) && level.getNearestPlayer(this, 64) == null) discard();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** One blow cuts it. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (isRemoved()) return false;
        playSound(SoundEvents.COBWEB_BREAK, 1, 0.8f);
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(1))) p.removeEffect(Netzach.WEBBED);
        discard();
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        size(input.getFloatOr("wide", 6), input.getBooleanOr("along_x", true));
        weaver = input.read("weaver", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putFloat("wide", wide());
        output.putBoolean("along_x", alongX());
        output.storeNullable("weaver", UUIDUtil.CODEC, weaver);
    }
}
