package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Where someone sits on the Small Throne: nothing to see, and gone as soon as nobody is on it or the throne isn't there. Sneaking gets you
 * off, as from anything you ride. Not fight/Seat, which is a boss's hold and doesn't let go.
 */
public final class KeepsakeSeat extends Entity {
    public static final DeferredHolder<EntityType<?>, EntityType<KeepsakeSeat>> TYPE = FindPart.TYPES.register("keepsake_seat", key -> EntityType.Builder.<KeepsakeSeat>of(KeepsakeSeat::new, MobCategory.MISC)
            .noLootTable().sized(0.01f, 0.01f).fireImmune().noSummon().clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    private BlockPos throne = BlockPos.ZERO;

    public KeepsakeSeat(EntityType<? extends KeepsakeSeat> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setInvisible(true);
    }

    /** Sits somebody on the throne whose foot is here. False if someone is already on it. */
    public static boolean sits(Level level, BlockPos foot, Player player) {
        BlockState state = level.getBlockState(foot);
        if (!(state.getBlock() instanceof Keepsakes.SmallThrone throne)) return false;
        if (!level.getEntitiesOfClass(KeepsakeSeat.class, new net.minecraft.world.phys.AABB(foot).inflate(0.5), s -> s.throne.equals(foot) && s.isVehicle()).isEmpty()) return false;
        KeepsakeSeat seat = new KeepsakeSeat(TYPE.get(), level);
        Vec3 at = throne.seat(state, foot);
        seat.throne = foot.immutable();
        float yaw = state.getValue(Keepsakes.FACING).toYRot();
        seat.snapTo(at.x, at.y, at.z, yaw, 0);
        level.addFreshEntity(seat);
        if (!player.startRiding(seat)) {
            seat.discard();
            return false;
        }
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        return true;
    }

    public BlockPos throne() {
        return throne;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel && (!isVehicle() || !(level().getBlockState(throne).getBlock() instanceof Keepsakes.SmallThrone))) {
            ejectPassengers();
            discard();
        }
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity entity) {
        return position();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        super.positionRider(passenger, move);
        if (passenger instanceof LivingEntity l) l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // Off the front, where you sat down from.
        Vec3 front = Vec3.directionFromRotation(0, getYRot()).scale(0.8);
        return new Vec3(throne.getX() + 0.5 + front.x, throne.getY(), throne.getZ() + 0.5 + front.z);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        throne = in.read("Throne", BlockPos.CODEC).orElse(blockPosition());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.store("Throne", BlockPos.CODEC, throne);
    }
}
