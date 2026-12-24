package darktorch.king;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Malki-Tzedek, the King of Tithes (abyss-chesed-spec.md section 10, and chesed-boss-king-of-tithes.md for his fight):
 * his palaces' throne halls, the Tithe Coffer, the King's Due, his Favour, his tribute and his hoard.
 */
public final class King {
    private King() {}

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, DarkTorchMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);

    private static BlockBehaviour.Properties stone(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.QUARTZ).sound(SoundType.CALCITE);
    }

    public static final DeferredBlock<TitheCofferBlock> COFFER = ModBlocks.BLOCKS.register("tithe_coffer", key -> new TitheCofferBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).mapColor(MapColor.GOLD).strength(6f, 1200f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** The great empty throne. Break any block of it and he comes at once. */
    public static final DeferredBlock<Block> THRONE = ModBlocks.BLOCKS.register("throne_marble", key -> new Block(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(4f, 1200f).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK)));
    /** A window in the wall round the throne: lit while the storm in his hall still has that charge. */
    public static final DeferredBlock<HallWindowBlock> WINDOW = ModBlocks.BLOCKS.register("hall_window", key -> new HallWindowBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(-1f, 3600000f).noLootTable().pushReaction(PushReaction.BLOCK)
                    .lightLevel(s -> s.getValue(HallWindowBlock.LIT) ? 12 : 0)));
    /** The rack of lightning rods beside the gate: use it to take one. */
    public static final DeferredBlock<RodRackBlock> RACK = ModBlocks.BLOCKS.register("rod_rack", key -> new RodRackBlock(
            stone(ResourceKey.create(Registries.BLOCK, key)).strength(-1f, 3600000f).noLootTable().noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final DeferredItem<BlockItem> COFFER_ITEM = item("tithe_coffer", COFFER);
    public static final DeferredItem<BlockItem> THRONE_ITEM = item("throne_marble", THRONE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitheCofferBlock.Coffer>> COFFER_ENTITY =
            BLOCK_ENTITIES.register("tithe_coffer", () -> new BlockEntityType<>(TitheCofferBlock.Coffer::new, COFFER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RodRackBlock.Rack>> RACK_ENTITY =
            BLOCK_ENTITIES.register("rod_rack", () -> new BlockEntityType<>(RodRackBlock.Rack::new, RACK.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<CofferMenu>> COFFER_MENU = MENUS.register("tithe_coffer", () -> IMenuTypeExtension.create((id, inv, buf) -> new CofferMenu(id, inv)));

    private static DeferredItem<BlockItem> item(String id, DeferredBlock<? extends Block> block) {
        DeferredItem<BlockItem> item = ModBlocks.ITEMS.registerItem(id, p -> new BlockItem(block.get(), p), p -> p.useBlockDescriptionPrefix());
        darktorch.abyss.AbyssBlocks.addToTab(item);
        return item;
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        MENUS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        gameBus.addListener(KingsDue::tick);
        gameBus.addListener(ThroneHall::broken);
        gameBus.addListener(Tithes::commands);
    }
}
