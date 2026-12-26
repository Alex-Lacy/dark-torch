package darktorch.fight;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Whoever killed the Watcher last, in ash, still sitting in its throne. It's there for everybody to see, says whose it is to whoever looks at it,
 * and comes to nothing when somebody else sits down.
 */
public final class SeatedCast extends Entity {
    private static final EntityDataAccessor<ResolvableProfile> WHO = SynchedEntityData.defineId(SeatedCast.class, EntityDataSerializers.RESOLVABLE_PROFILE);

    public SeatedCast(EntityType<? extends SeatedCast> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static void put(ServerLevel level, Vec3 seat, ServerPlayer of) {
        for (SeatedCast c : level.getEntitiesOfClass(SeatedCast.class, new net.minecraft.world.phys.AABB(seat, seat).inflate(2))) c.discard();
        SeatedCast c = new SeatedCast(FightMobs.SEATED_CAST.get(), level);
        c.entityData.set(WHO, ResolvableProfile.createResolved(of.getGameProfile()));
        c.setCustomName(of.getName().copy());
        c.snapTo(seat.x, seat.y, seat.z, 0, 0);
        level.addFreshEntity(c);
    }

    public ResolvableProfile profile() {
        return entityData.get(WHO);
    }

    void puffs(ServerLevel level) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, darktorch.abyss.AbyssBlocks.PACKED_ASH.get().defaultBlockState()), getX(), getY() + 0.7, getZ(), 60, 0.3, 0.4, 0.3, 0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_FALL, SoundSource.BLOCKS, 1, 0.7f);
        discard();
    }

    /** Whoever would sit where it's sitting clicks on it, and not on the throne. */
    @Override
    public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (p instanceof ServerPlayer s) for (Watcher w : s.level().getEntitiesOfClass(Watcher.class, getBoundingBox().inflate(40))) w.touched(s.level(), s, blockPosition());
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WHO, ResolvableProfile.Static.EMPTY);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.store("Who", ResolvableProfile.CODEC, profile());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        in.read("Who", ResolvableProfile.CODEC).ifPresent(w -> entityData.set(WHO, w));
    }
}
