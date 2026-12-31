package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Dark Room (the garden of team "dim"): everything it registers. Spec: the Dark Room spec, sections 3 and 15. */
@Mod(DarkTorchMod.MODID)
public final class DimGarden {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Dim>> DIM = TYPES.register("garden_dim_dim",
            key -> EntityType.Builder.<Dim>of(Dim::new, MobCategory.MISC).sized(0.6f, 0.8f).clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** Dusk Glass: clear to look through, but light and darkness both stop at it, as at tinted glass (spec section 3). */
    public static final DeferredBlock<DuskGlassBlock> DUSK_GLASS = BLOCKS.registerBlock("garden_dim_dusk_glass", DuskGlassBlock::new,
            p -> p.mapColor(MapColor.NONE).strength(0.3f).sound(SoundType.GLASS).noOcclusion().isValidSpawn((s, l, q, type) -> false)
                    .isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredItem<BlockItem> DUSK_GLASS_ITEM = ITEMS.registerItem("garden_dim_dusk_glass",
            p -> new DuskGlassBlock.Pane(DUSK_GLASS.get(), p), p -> p.useBlockDescriptionPrefix());

    /** What lies in a cell when one of the Abyss's light-things is set there. It has no item, and its models are the things' own. */
    public static final DeferredBlock<FloorThingBlock> FLOOR_THING = BLOCKS.registerBlock("garden_dim_floor_thing", FloorThingBlock::new,
            p -> p.mapColor(MapColor.NONE).strength(0.2f).sound(SoundType.WOOL).noOcclusion().noLootTable().noCollision());

    public DimGarden(IEventBus modBus) {
        TYPES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(DimNet::payloads);
        DimSounds.register(modBus);
        DimTests.register(modBus);
    }
}
