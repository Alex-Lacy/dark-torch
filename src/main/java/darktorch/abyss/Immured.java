package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.relic.HidingPlace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Who is inside two stacked stones. AL, 29 December: "a rare small find that is two stones (similar to those around) stacked on top of each other, that
 * when mined have a skeleton inside or drop out and that drops this relic". It stands there dead until either stone is gone, however it went; then
 * the other goes too, and it falls out on its face. It has the Hiding Place if nobody has that yet, and is only bones otherwise.
 */
public final class Immured extends Entity {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<Immured>> TYPE = TYPES.register("immured", key -> EntityType.Builder.<Immured>of(Immured::new, MobCategory.MISC)
            .noLootTable().sized(0.6f, 1.9f).fireImmune().clientTrackingRange(6).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** How long it stands in the light before it goes, how long it takes to fall, and how long it lies there, in ticks. */
    public static final int STANDS = 14, FALLS = 13, LIES = 12;

    private static final EntityDataAccessor<Boolean> OPEN = SynchedEntityData.defineId(Immured.class, EntityDataSerializers.BOOLEAN);
    private BlockState stone = Blocks.AIR.defaultBlockState();
    private int since;

    public Immured(EntityType<? extends Immured> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** For tests: which stone it's walled up in. */
    public void in(BlockState stone) {
        this.stone = stone;
    }

    /** How far over it has gone: 0 standing, 1 on its face. */
    public float fallen(float partial) {
        float t = Mth.clamp((since + partial - STANDS) / FALLS, 0, 1);
        return entityData.get(OPEN) ? t * t : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (entityData.get(OPEN)) since++;
        if (!(level() instanceof ServerLevel level)) return;
        BlockPos low = blockPosition(), high = low.above();
        if (!entityData.get(OPEN)) {
            if (level.getBlockState(low).is(stone.getBlock()) && level.getBlockState(high).is(stone.getBlock())) return;
            for (BlockPos p : new BlockPos[] {low, high}) if (!stone.isAir() && level.getBlockState(p).is(stone.getBlock())) level.destroyBlock(p, true);
            Player by = level.getNearestPlayer(this, 8);
            // Whoever let it out is who it falls towards.
            if (by != null) setYRot((float) Math.toDegrees(Math.atan2(getX() - by.getX(), by.getZ() - getZ())));
            entityData.set(OPEN, true);
            playSound(SoundEvents.SKELETON_AMBIENT, 0.8f, 0.6f);
            return;
        }
        if (since == STANDS + FALLS) playSound(SoundEvents.SKELETON_HURT, 1, 0.6f);
        if (since < STANDS + FALLS + LIES) return;
        Vec3 at = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.6)).add(0, 0.15, 0);
        if (!level.getBlockState(BlockPos.containing(at)).getCollisionShape(level, BlockPos.containing(at)).isEmpty()) at = position().add(0, 0.15, 0);
        ItemStack kept = HidingPlace.gift(level);
        ItemEntity out = new ItemEntity(level, at.x, at.y, at.z, kept.isEmpty() ? new ItemStack(Items.BONE, 2 + random.nextInt(3)) : kept);
        out.setDefaultPickUpDelay();
        out.setDeltaMovement(Vec3.ZERO);
        // In Da'at there's nothing under it to lie on.
        if (level.getBlockState(low.below()).getCollisionShape(level, low.below()).isEmpty()) out.setNoGravity(true);
        level.addFreshEntity(out);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, 24, 0.45, 0.1, 0.45, 0);
        playSound(SoundEvents.SKELETON_DEATH, 0.8f, 0.7f);
        discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OPEN, false);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        stone = in.read("stone", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        since = in.getIntOr("since", 0);
        entityData.set(OPEN, in.getBooleanOr("open", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.store("stone", BlockState.CODEC, stone);
        out.putInt("since", since);
        out.putBoolean("open", entityData.get(OPEN));
    }
}
