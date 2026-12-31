package darktorch.garden.yard;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A pennant on its pole, which calls the next school to a {@link FieldDay} when it's planted, and again whenever it's used. The pennant of every school that's been beaten flies from it. */
public final class Pennant extends Entity {
    private static final EntityDataAccessor<Integer> WON = SynchedEntityData.defineId(Pennant.class, EntityDataSerializers.INT), OWN = SynchedEntityData.defineId(Pennant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RING = SynchedEntityData.defineId(Pennant.class, EntityDataSerializers.BOOLEAN);
    /** Blocks: half as thick as the pole is, the top edge of the first cloth and down to the next, and how large one is. They hang to either side of it, the first won at the top. */
    public static final float THICK = 1 / 16f, FIRST = 2.4f, DOWN = 0.52f, WIDE = 13 / 16f * 0.75f, HIGH = 11 / 16f * 0.75f;
    /** Nearer the middle than this it's the pole that's meant. */
    private static final double POLE = 0.13;
    private @Nullable UUID owner;

    public Pennant(EntityType<? extends Pennant> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Pennant put(ServerLevel level, ServerPlayer by, Vec3 at) {
        Pennant p = new Pennant(YardToys.PENNANT.get(), level);
        p.owner = by.getUUID();
        p.snapTo(at.x, at.y, at.z, Math.round(by.getYRot() / 90) * 90, 0);
        p.shows();
        level.addFreshEntity(p);
        return p;
    }

    /** How many schools' fly from it. */
    public int won() {
        return entityData.get(WON);
    }

    /** Degrees each cloth's turned from the first, going round, and how far down from it: two by two down the pole, or all eight in a ring once Founders' Day's been won. */
    public static float round(int cloth, boolean ring) {
        return ring ? 45 * cloth : 180 * (cloth % 2);
    }

    public static float down(int cloth, boolean ring) {
        return ring ? 0 : DOWN * (cloth / 2);
    }

    /** The school whose cloth somebody's pointing at, or null for the pole or the yard's own. The way there is worked out flat against each of them: what's been hit is only the box round them. */
    @Nullable School aimed(Vec3 eye, Vec3 hit) {
        Vec3 from = eye.subtract(position()), way = hit.subtract(eye).normalize();
        int best = -1;
        double near = Double.MAX_VALUE;
        for (int n = 0; n < cloths(); n++) {
            double yaw = Math.toRadians(getYRot() - round(n, ring()));
            Vec3 out = new Vec3(Math.cos(yaw), 0, Math.sin(yaw)), through = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
            double goes = way.dot(through);
            // Seen along its edge there's nothing of it to see.
            if (Math.abs(goes) < 0.02) continue;
            double far = -from.dot(through) / goes;
            Vec3 at = from.add(way.scale(far));
            double x = at.dot(out), under = FIRST - down(n, ring()) - at.y;
            if (far <= 0 || far >= near || x < POLE || x > THICK + WIDE + 0.05 || under < 0 || under > HIGH) continue;
            near = far;
            best = n;
        }
        return best < won() ? School.of(best) : null;
    }

    /** As wide as its cloths, once it has any, and no thicker than the pole. */
    @Override
    protected net.minecraft.world.phys.AABB makeBoundingBox(Vec3 at) {
        net.minecraft.world.phys.AABB box = super.makeBoundingBox(at);
        // It's asked for before there's anything to ask.
        if (entityData == null || won() == 0) return box;
        boolean across = Math.abs(Math.cos(Math.toRadians(getYRot()))) > 0.5;
        double wide = THICK + WIDE - getBbWidth() / 2;
        return box.inflate(across || ring() ? wide : 0, 0, across && !ring() ? 0 : wide);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> what) {
        super.onSyncedDataUpdated(what);
        if (WON.equals(what) || RING.equals(what)) setBoundingBox(makeBoundingBox());
    }

    @Override
    public void setYRot(float to) {
        super.setYRot(to);
        if (entityData != null) setBoundingBox(makeBoundingBox());
    }

    /** One more than the {@link Raising.Mark#which} of whoever signed first, on the yard's own, which is next once every school's been beaten; or 0 while there's none. */
    public int own() {
        return entityData.get(OWN);
    }

    /** They've won their own day, and all eight fly round it. */
    public boolean ring() {
        return entityData.get(RING);
    }

    /** How many hang from it. */
    public int cloths() {
        return Math.min(School.values().length, won()) + (own() > 0 ? 1 : 0);
    }

    boolean of(UUID whose) {
        return whose.equals(owner);
    }

    void shows() {
        if (owner == null || !(level() instanceof ServerLevel level)) return;
        FieldDays.Sheet s = FieldDays.of(level.getServer()).sheet(owner);
        entityData.set(WON, s.won());
        Life first = Founders.next(s) ? Founders.first(level.getServer(), owner) : null;
        Raising.Mark mark = first == null ? null : first.raised.mark();
        entityData.set(OWN, !Founders.next(s) ? 0 : mark == null ? 1 : 1 + mark.which());
        entityData.set(RING, s.founding().won());
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level && tickCount % 20 == 1) {
            shows();
            if (level.getBlockState(blockPosition().below()).getCollisionShape(level, blockPosition().below()).isEmpty()) falls(level, true);
        }
    }

    private void falls(ServerLevel level, boolean drops) {
        FieldDay d = owner == null ? null : FieldDay.of(owner);
        if (d != null && d.pennant == this) d.off();
        if (drops) spawnAtLocation(level, YardToys.PENNANT_ITEM.get());
        discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 where) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        if (!p.getUUID().equals(owner)) return Gifts.says(p, "not_yours");
        // One that's been won brings them back, and anything else brings whoever's next.
        FieldDay.begins(p, this, aimed(p.getEyePosition(), position().add(where)), false);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** Only whoever planted it can pull it up. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || !p.getUUID().equals(owner)) return false;
        falls(level, !p.hasInfiniteMaterials());
        return true;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WON, 0);
        builder.define(OWN, 0);
        builder.define(RING, false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.storeNullable("owner", UUIDUtil.CODEC, owner);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        Optional<UUID> of = in.read("owner", UUIDUtil.CODEC);
        owner = of.orElse(null);
    }

    /** The plain one, for planting. */
    static final class Plain extends Item {
        Plain(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult useOn(UseOnContext on) {
            Vec3 at = Vec3.atBottomCenterOf(on.getClickedPos().relative(on.getClickedFace()));
            if (!(on.getLevel() instanceof ServerLevel level) || !(on.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            Life.Spot yard = Lives.of(level.getServer()).yard(p.getUUID());
            if (yard == null || !Lives.inYard(yard, level, net.minecraft.core.BlockPos.containing(at))) return Gifts.says(p, "pennant_yard");
            if (!Hops.stands(level, at) || !darktorch.compat.Claims.mayTake(level, net.minecraft.core.BlockPos.containing(at), p.getUUID())) return Gifts.says(p, "pennant_room");
            Pennant planted = put(level, p, at);
            on.getItemInHand().consume(1, p);
            FieldDay.begins(p, planted, null, false);
            return InteractionResult.SUCCESS_SERVER;
        }
    }
}
