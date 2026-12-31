package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.joml.Vector3f;

/**
 * What's hit when a small find is broken: a box over some of its pieces, with nothing to see. It never moves, nothing aims at it, and
 * what's thrown goes through it. It knows its find, the find's whole bounds, and the block its lowest piece rests on, and if that goes the
 * find goes with it ({@link FindBreaks}). A mark (a footprint, a shadow) can't be hit at all, and only goes with its ground.
 */
public final class FindPart extends Entity {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<FindPart>> TYPE = TYPES.register("find_part", key -> EntityType.Builder.<FindPart>of(FindPart::new, MobCategory.MISC)
            .noLootTable().sized(0.5f, 0.5f).fireImmune().noSummon().clientTrackingRange(8).updateInterval(200).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    private static final EntityDataAccessor<org.joml.Vector3fc> SIZE = SynchedEntityData.defineId(FindPart.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Boolean> MARK = SynchedEntityData.defineId(FindPart.class, EntityDataSerializers.BOOLEAN);
    /** How often it looks at what it rests on, in ticks. */
    private static final int LOOKS = 10;

    String find = "";
    long id;
    /** The whole find's bounds, from this part's own place. */
    private double[] bounds = new double[6];
    /** 0 until it has looked, 1 for nothing to rest on, 2 for resting on {@link #footing}. */
    private int footed;
    private BlockPos footing = BlockPos.ZERO;
    /** Only for the pilgrim in the ice: how long since it began to thaw, or 0, whether it has given what it gives, and how it's moving, which isn't saved ({@link IcePilgrim}). */
    int thaw;
    boolean gave;
    @org.jspecify.annotations.Nullable IcePilgrim dance;

    public FindPart(EntityType<? extends FindPart> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** For the tests: one by itself, over whatever is there. */
    public static FindPart alone(ServerLevel level, Vec3 at, Vector3f size, String find, long id) {
        FindPart f = TYPE.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        f.find = find;
        f.id = id;
        f.entityData.set(SIZE, size);
        f.bounds = new double[] {-size.x / 2, 0, -size.z / 2, size.x / 2, size.y, size.z / 2};
        f.setPos(at);
        f.addTag(FindBreaks.tag(id));
        level.addFreshEntity(f);
        return f;
    }

    // ---- What it is ----

    public Vector3f size() {
        return new Vector3f(entityData.get(SIZE));
    }

    public boolean mark() {
        return entityData.get(MARK);
    }

    public String find() {
        return find;
    }

    public long id() {
        return id;
    }

    /** The whole find's bounds, where it is now. */
    public AABB bounds() {
        return new AABB(getX() + bounds[0], getY() + bounds[1], getZ() + bounds[2], getX() + bounds[3], getY() + bounds[4], getZ() + bounds[5]);
    }

    /** The block it rests on, or null if it hasn't looked yet or rests on nothing. */
    public BlockPos footing() {
        return footed == 2 ? footing : null;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        Vector3f s = entityData == null ? new Vector3f(0.5f) : size();
        return new AABB(at.x - s.x / 2, at.y, at.z - s.z / 2, at.x + s.x / 2, at.y + s.y, at.z + s.z / 2);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) setBoundingBox(makeBoundingBox(position()));
    }

    // ---- Every so often ----

    @Override
    public void tick() {
        if (!(level() instanceof ServerLevel level)) return;
        if (thaw > 0) {
            IcePilgrim.tick(level, this);
            if (isRemoved()) return;
        }
        if ((tickCount + getId()) % LOOKS != 0) return;
        if (IcePilgrim.is(this) && !IcePilgrim.thawing(this)) IcePilgrim.waits(level, this);
        if (footed == 0) look(level);
        else if (footed == 2 && level.isLoaded(footing) && level.getBlockState(footing).getCollisionShape(level, footing).isEmpty()) FindBreaks.fell(level, this);
    }

    /** The solid block its lowest piece rests on, half a block below at the most, and failing that one beside it. Only once the land round it is there. */
    private void look(ServerLevel level) {
        AABB box = getBoundingBox();
        AABB below = new AABB(box.minX, box.minY - 0.5, box.minZ, box.maxX, box.minY + 0.05, box.maxZ), beside = box.inflate(0.5, 0, 0.5);
        if (!level.hasChunksAt(BlockPos.containing(beside.minX, below.minY, beside.minZ), BlockPos.containing(beside.maxX, beside.maxY, beside.maxZ))) return;
        Vec3 foot = new Vec3(box.getCenter().x, box.minY, box.getCenter().z);
        BlockPos best = nearest(level, below, foot);
        if (best == null) best = nearest(level, beside, foot);
        footed = best == null ? 1 : 2;
        if (best != null) footing = best.immutable();
    }

    private static BlockPos nearest(ServerLevel level, AABB in, Vec3 to) {
        BlockPos best = null;
        double d = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(in.minX, in.minY, in.minZ), BlockPos.containing(in.maxX - 1e-4, in.maxY - 1e-4, in.maxZ - 1e-4))) {
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (shape.isEmpty() || !shape.bounds().move(p).intersects(in)) continue;
            double e = Vec3.atCenterOf(p).distanceToSqr(to);
            if (e < d) {
                d = e;
                best = p.immutable();
            }
        }
        return best;
    }

    // ---- Being touched ----

    @Override
    public boolean isPickable() {
        return !mark() && isAlive();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    public boolean ignoreExplosion(net.minecraft.world.level.Explosion explosion) {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return !mark();
    }

    /** A right click goes on to whatever block is behind it, once, as if it weren't there. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!(player instanceof ServerPlayer p) || !(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (IcePilgrim.is(this) && IcePilgrim.touched(level, this, p, hand)) return InteractionResult.SUCCESS_SERVER;
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getViewVector(1).scale(p.blockInteractionRange()));
        BlockHitResult hit = level.clip(new ClipContext(eye, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK) p.gameMode.useItemOn(p, level, p.getItemInHand(hand), hand, hit);
        return InteractionResult.SUCCESS_SERVER;
    }

    // ---- Kept ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, new Vector3f(0.5f));
        builder.define(MARK, false);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        find = in.getStringOr("Find", "");
        id = in.getLongOr("Id", 0);
        in.read("Size", Vec3.CODEC).ifPresent(v -> entityData.set(SIZE, new Vector3f((float) v.x, (float) v.y, (float) v.z)));
        entityData.set(MARK, in.getBooleanOr("Mark", false));
        in.read("Bounds", com.mojang.serialization.Codec.DOUBLE.listOf()).filter(l -> l.size() == 6).ifPresent(l -> {
            for (int k = 0; k < 6; k++) bounds[k] = l.get(k);
        });
        thaw = in.getIntOr("Thaw", 0);
        gave = in.getBooleanOr("Gave", false);
        footed = in.getIntOr("Footed", 0);
        footing = BlockPos.of(in.getLongOr("Footing", 0));
        setBoundingBox(makeBoundingBox(position()));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.putString("Find", find);
        out.putLong("Id", id);
        Vector3f s = size();
        out.store("Size", Vec3.CODEC, new Vec3(s.x, s.y, s.z));
        out.putBoolean("Mark", mark());
        out.store("Bounds", com.mojang.serialization.Codec.DOUBLE.listOf(), java.util.Arrays.stream(bounds).boxed().toList());
        if (thaw > 0) out.putInt("Thaw", thaw);
        if (gave) out.putBoolean("Gave", true);
        out.putInt("Footed", footed);
        out.putLong("Footing", footing.asLong());
    }
}
