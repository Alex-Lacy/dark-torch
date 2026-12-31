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
    private static final EntityDataAccessor<Integer> WON = SynchedEntityData.defineId(Pennant.class, EntityDataSerializers.INT);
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

    void shows() {
        if (owner != null && level() instanceof ServerLevel level) entityData.set(WON, FieldDays.of(level.getServer()).sheet(owner).won());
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
        FieldDay.begins(p, this, null, false);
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
