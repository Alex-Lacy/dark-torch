package darktorch.abyss;

import darktorch.DarkFluids;
import darktorch.endgame.Endgame;
import darktorch.endgame.Worn;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Binah's black water. It can't be swum in: whatever enters it sinks to the bottom and walks there as on land, only
 * slower, holding its breath. Divine Wings lift you through it at a quarter of their strength.
 */
public final class HeavyWater extends FluidType {
    /** How fast things sink, in blocks a tick, and how fast wings bring them up. */
    private static final double SINK = 0.2, LIFT = 0.12;

    public static final DeferredHolder<FluidType, HeavyWater> TYPE = DarkFluids.TYPES.register("heavy_water", () -> new HeavyWater(Properties.create()
            .descriptionId("block.darktorch.heavy_water").canSwim(false).canDrown(true).canExtinguish(true).canHydrate(false).supportsBoating(false).canPushEntity(false)
            .canConvertToSource(false).fallDistanceModifier(0f).density(4000).viscosity(4000)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, BaseFlowingFluid.Source> SOURCE = DarkFluids.FLUIDS.register("heavy_water", () -> new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, BaseFlowingFluid.Flowing> FLOWING = DarkFluids.FLUIDS.register("flowing_heavy_water", () -> new BaseFlowingFluid.Flowing(properties()));
    public static final DeferredBlock<Pool> BLOCK = AbyssBlocks.heavyWater(Pool::new);

    private HeavyWater(Properties properties) {
        super(properties);
    }

    /** Loads the class, so what it registers is registered. */
    static void init() {}

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).tickRate(12).slopeFindDistance(3).levelDecreasePerBlock(2);
    }

    @Override
    public boolean move(LivingEntity e, Vec3 input, double gravity) {
        Vec3 v = e.getDeltaMovement();
        boolean wings = e.isJumping() && Worn.has(e, Endgame.DIVINE_WINGS.get(), EquipmentSlot.CHEST);
        double up = v.y;
        if (wings) up = Math.min(LIFT, up + 0.03);
        else if (e.onGround() && e.isJumping()) up = 0.42;
        // Holding jump in any liquid adds a little lift each tick; here it does nothing.
        else if (e.isJumping()) up -= 0.04;
        e.setDeltaMovement(v.x, up, v.z);
        // On the bottom, a walk at about two thirds of its pace on land. Off it, barely any say in where you go.
        e.moveRelative(e.onGround() ? e.getSpeed() * 0.67f : 0.012f, input);
        boolean ground = e.onGround();
        e.move(MoverType.SELF, e.getDeltaMovement());
        v = e.getDeltaMovement();
        double drag = ground ? 0.546 : 0.9;
        double fall = wings ? v.y : Math.max(-SINK, (v.y - (e.isNoGravity() ? 0 : 0.05)) * 0.94);
        e.setDeltaMovement(v.x * drag, fall, v.z * drag);
        return true;
    }

    /** Too heavy to lift out in a bucket. */
    public static class Pool extends LiquidBlock {
        Pool(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
            super(SOURCE.get(), properties);
        }

        @Override
        public ItemStack pickupBlock(net.minecraft.world.entity.LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }
    }
}
