package io.github.alexlacy.darktorch;

import io.github.alexlacy.darktorch.block.DarkLiquidBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Dark water and dark lava: a bucket of either and a darkness matter. A still pool drinks light round it
 * (dark water a little, dark lava as much as lava gives); dark water is inky and blinding to swim in,
 * dark lava burns like lava but gives no light at all.
 */
public final class DarkFluids {
    private DarkFluids() {}

    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, DarkTorchMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, DarkTorchMod.MODID);

    public static final DeferredHolder<FluidType, FluidType> DARK_WATER_TYPE = TYPES.register("dark_water", () -> new DarkFluidType(FluidType.Properties.create()
            .descriptionId("block.darktorch.dark_water").canSwim(true).canDrown(true).canExtinguish(true).canHydrate(true).supportsBoating(true)
            .canConvertToSource(true).fallDistanceModifier(0f).motionScale(0.014)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY), false));
    public static final DeferredHolder<FluidType, FluidType> DARK_LAVA_TYPE = TYPES.register("dark_lava", () -> new DarkFluidType(FluidType.Properties.create()
            .descriptionId("block.darktorch.dark_lava").canSwim(true).canDrown(false).canExtinguish(false).canHydrate(false).supportsBoating(false)
            .canPushEntity(true).density(3000).viscosity(6000).temperature(1300).motionScale(0.0023333333333333335)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA), true));

    /** Brightwater: holy water, the light-giving opposite of dark water. Heals the living, burns the undead. */
    public static final DeferredHolder<FluidType, FluidType> BRIGHTWATER_TYPE = TYPES.register("brightwater", () -> new DarkFluidType(FluidType.Properties.create()
            .descriptionId("block.darktorch.brightwater").canSwim(true).canDrown(true).canExtinguish(true).canHydrate(true).supportsBoating(true)
            .canConvertToSource(false).fallDistanceModifier(0f).motionScale(0.014).lightLevel(15)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY), false));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> DARK_WATER = FLUIDS.register("dark_water", () -> new BaseFlowingFluid.Source(waterProps()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_DARK_WATER = FLUIDS.register("flowing_dark_water", () -> new BaseFlowingFluid.Flowing(waterProps()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> DARK_LAVA = FLUIDS.register("dark_lava", () -> new BaseFlowingFluid.Source(lavaProps()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_DARK_LAVA = FLUIDS.register("flowing_dark_lava", () -> new BaseFlowingFluid.Flowing(lavaProps()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> BRIGHTWATER = FLUIDS.register("brightwater", () -> new BaseFlowingFluid.Source(brightProps()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_BRIGHTWATER = FLUIDS.register("flowing_brightwater", () -> new BaseFlowingFluid.Flowing(brightProps()));
    public static final DeferredBlock<io.github.alexlacy.darktorch.endgame.BrightwaterBlock> BRIGHTWATER_BLOCK = ModBlocks.BLOCKS.register("brightwater",
            key -> new io.github.alexlacy.darktorch.endgame.BrightwaterBlock(BRIGHTWATER.get(), BlockBehaviour.Properties.ofFullCopy(vanilla("water"))
                    .setId(ResourceKey.create(Registries.BLOCK, key)).lightLevel(s -> 15).mapColor(MapColor.GOLD)));

    public static final DeferredBlock<DarkLiquidBlock> DARK_WATER_BLOCK = ModBlocks.BLOCKS.register("dark_water",
            key -> new DarkLiquidBlock(DARK_WATER.get(), vanilla("water"), 6, false, liquid(key, "water")));
    public static final DeferredBlock<DarkLiquidBlock> DARK_LAVA_BLOCK = ModBlocks.BLOCKS.register("dark_lava",
            key -> new DarkLiquidBlock(DARK_LAVA.get(), vanilla("lava"), 15, true, liquid(key, "lava")));

    public static final DeferredItem<BucketItem> DARK_WATER_BUCKET = bucket("dark_water_bucket", DARK_WATER);
    public static final DeferredItem<BucketItem> DARK_LAVA_BUCKET = bucket("dark_lava_bucket", DARK_LAVA);
    public static final DeferredItem<BucketItem> BRIGHTWATER_BUCKET = bucket("brightwater_bucket", BRIGHTWATER);

    private static BaseFlowingFluid.Properties brightProps() {
        // It doesn't make new sources: every pool of it was carried there.
        return new BaseFlowingFluid.Properties(BRIGHTWATER_TYPE, BRIGHTWATER, FLOWING_BRIGHTWATER).bucket(BRIGHTWATER_BUCKET).block(BRIGHTWATER_BLOCK)
                .tickRate(4).slopeFindDistance(5).levelDecreasePerBlock(1);
    }

    // A touch more flowing than water: a little quicker, and they look a block further for a drop to run
    // down to. They still lose a level a block, so on flat ground they stop where water does.
    private static BaseFlowingFluid.Properties waterProps() {
        return new BaseFlowingFluid.Properties(DARK_WATER_TYPE, DARK_WATER, FLOWING_DARK_WATER).bucket(DARK_WATER_BUCKET).block(DARK_WATER_BLOCK)
                .tickRate(4).slopeFindDistance(5).levelDecreasePerBlock(1);
    }

    private static BaseFlowingFluid.Properties lavaProps() {
        // Lava's pace in the overworld: slow, and it spreads only a few blocks.
        return new BaseFlowingFluid.Properties(DARK_LAVA_TYPE, DARK_LAVA, FLOWING_DARK_LAVA).bucket(DARK_LAVA_BUCKET).block(DARK_LAVA_BLOCK)
                .tickRate(30).slopeFindDistance(2).levelDecreasePerBlock(2).explosionResistance(100f);
    }

    /**
     * Dark water and dark lava meeting make blackstone, whichever runs into which. Either one meeting the
     * other's vanilla twin makes plain cobblestone. The lava side always becomes the stone, as with vanilla.
     */
    public static void interactions() {
        var stone = net.minecraft.world.level.block.Blocks.BLACKSTONE.defaultBlockState();
        var cobble = net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState();
        net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(DARK_LAVA_TYPE.get(),
                new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(DARK_WATER_TYPE.get(), stone));
        net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(DARK_LAVA_TYPE.get(),
                new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(net.minecraft.world.level.material.Fluids.WATER.getFluidType(), cobble));
        net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(net.minecraft.world.level.material.Fluids.LAVA.getFluidType(),
                new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(DARK_WATER_TYPE.get(), cobble));
    }

    private static Block vanilla(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(id));
    }

    private static BlockBehaviour.Properties liquid(Identifier key, String twin) {
        return BlockBehaviour.Properties.ofFullCopy(vanilla(twin)).setId(ResourceKey.create(Registries.BLOCK, key)).lightLevel(s -> 0).mapColor(MapColor.COLOR_BLACK);
    }

    private static DeferredItem<BucketItem> bucket(String id, DeferredHolder<Fluid, ? extends FlowingFluid> fluid) {
        DeferredItem<BucketItem> i = ModBlocks.ITEMS.registerItem(id, p -> new BucketItem(fluid.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1));
        ModBlocks.addToTab(i);
        return i;
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        FLUIDS.register(modBus);
    }
}
