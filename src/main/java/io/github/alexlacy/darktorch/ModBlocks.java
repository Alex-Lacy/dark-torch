package io.github.alexlacy.darktorch;

import io.github.alexlacy.darktorch.block.DarkBlock;
import io.github.alexlacy.darktorch.block.DarkCampfireBlock;
import io.github.alexlacy.darktorch.block.DarkFireBlock;
import io.github.alexlacy.darktorch.block.SingularityBlock;
import io.github.alexlacy.darktorch.item.DarkStrikerItem;
import io.github.alexlacy.darktorch.block.DarkCandleBlock;
import io.github.alexlacy.darktorch.block.DarkEndRodBlock;
import io.github.alexlacy.darktorch.block.DarkLampBlock;
import io.github.alexlacy.darktorch.block.DarkLanternBlock;
import io.github.alexlacy.darktorch.block.DarkPillarBlock;
import io.github.alexlacy.darktorch.block.DarkPumpkinBlock;
import io.github.alexlacy.darktorch.block.DarkRedstoneTorchBlock;
import io.github.alexlacy.darktorch.block.DarkRedstoneWallTorchBlock;
import io.github.alexlacy.darktorch.block.DarkTorchBlock;
import io.github.alexlacy.darktorch.block.DarkWallTorchBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Every dark twin. Each copies its vanilla twin's properties (hardness, sound, shape, redstone
 * behaviour) but gives no light; {@link io.github.alexlacy.darktorch.block.Absorption} says how much it drinks.
 * Models and textures are derived from the twin's at build time (see tools/DarkAssets.java).
 */
public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DarkTorchMod.MODID);

    public static final DeferredItem<Item> DARKNESS_MATTER = ITEMS.registerItem("darkness_matter", Item::new, p -> p.rarity(Rarity.UNCOMMON));

    /** Items in creative-tab order. */
    private static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>(List.of(DARKNESS_MATTER));

    // Torches: a standing and a wall block sharing one item, like vanilla.
    public static final DeferredBlock<DarkTorchBlock> DARK_TORCH = block("dark_torch", Blocks.TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> DARK_WALL_TORCH = block("dark_wall_torch", Blocks.WALL_TORCH, Blocks.TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkTorchBlock> DARK_SOUL_TORCH = block("dark_soul_torch", Blocks.SOUL_TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> DARK_SOUL_WALL_TORCH = block("dark_soul_wall_torch", Blocks.SOUL_WALL_TORCH, Blocks.SOUL_TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkTorchBlock> DARK_COPPER_TORCH = block("dark_copper_torch", Blocks.COPPER_TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> DARK_COPPER_WALL_TORCH = block("dark_copper_wall_torch", Blocks.COPPER_WALL_TORCH, Blocks.COPPER_TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkRedstoneTorchBlock> DARK_REDSTONE_TORCH = block("dark_redstone_torch", Blocks.REDSTONE_TORCH, DarkRedstoneTorchBlock::new);
    public static final DeferredBlock<DarkRedstoneWallTorchBlock> DARK_REDSTONE_WALL_TORCH = block("dark_redstone_wall_torch", Blocks.REDSTONE_WALL_TORCH, Blocks.REDSTONE_TORCH, DarkRedstoneWallTorchBlock::new);

    static {
        torchItem("dark_torch", DARK_TORCH, DARK_WALL_TORCH);
        torchItem("dark_soul_torch", DARK_SOUL_TORCH, DARK_SOUL_WALL_TORCH);
        torchItem("dark_copper_torch", DARK_COPPER_TORCH, DARK_COPPER_WALL_TORCH);
        torchItem("dark_redstone_torch", DARK_REDSTONE_TORCH, DARK_REDSTONE_WALL_TORCH);
    }

    public static final DeferredBlock<DarkLanternBlock> DARK_LANTERN = withItem("dark_lantern", Blocks.LANTERN, DarkLanternBlock::new);
    public static final DeferredBlock<DarkLanternBlock> DARK_SOUL_LANTERN = withItem("dark_soul_lantern", Blocks.SOUL_LANTERN, DarkLanternBlock::new);
    public static final DeferredBlock<DarkLanternBlock> DARK_COPPER_LANTERN = withItem("dark_copper_lantern", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("copper_lantern")), DarkLanternBlock::new);
    public static final DeferredBlock<DarkCampfireBlock> DARK_CAMPFIRE = withItem("dark_campfire", Blocks.CAMPFIRE, (t, p) -> new DarkCampfireBlock(t, 1, p));
    public static final DeferredBlock<DarkCampfireBlock> DARK_SOUL_CAMPFIRE = withItem("dark_soul_campfire", Blocks.SOUL_CAMPFIRE, (t, p) -> new DarkCampfireBlock(t, 2, p));
    public static final DeferredBlock<DarkCandleBlock> DARK_CANDLE = withItem("dark_candle", Blocks.CANDLE, DarkCandleBlock::new);
    public static final DeferredBlock<DarkEndRodBlock> DARK_END_ROD = withItem("dark_end_rod", Blocks.END_ROD, DarkEndRodBlock::new);
    public static final DeferredBlock<DarkBlock> DARK_GLOWSTONE = withItem("dark_glowstone", Blocks.GLOWSTONE, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> DARK_SEA_LANTERN = withItem("dark_sea_lantern", Blocks.SEA_LANTERN, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> DARK_SHROOMLIGHT = withItem("dark_shroomlight", Blocks.SHROOMLIGHT, DarkBlock::new);
    public static final DeferredBlock<DarkPumpkinBlock> DARK_JACK_O_LANTERN = withItem("dark_jack_o_lantern", Blocks.JACK_O_LANTERN, DarkPumpkinBlock::new);
    public static final DeferredBlock<DarkPillarBlock> DARK_OCHRE_FROGLIGHT = withItem("dark_ochre_froglight", Blocks.OCHRE_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkPillarBlock> DARK_VERDANT_FROGLIGHT = withItem("dark_verdant_froglight", Blocks.VERDANT_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkPillarBlock> DARK_PEARLESCENT_FROGLIGHT = withItem("dark_pearlescent_froglight", Blocks.PEARLESCENT_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkLampBlock> DARK_REDSTONE_LAMP = withItem("dark_redstone_lamp", Blocks.REDSTONE_LAMP, DarkLampBlock::new);
    public static final DeferredBlock<DarkBlock> DARK_CRYING_OBSIDIAN = withItem("dark_crying_obsidian", Blocks.CRYING_OBSIDIAN, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> DARK_MAGMA_BLOCK = withItem("dark_magma_block", Blocks.MAGMA_BLOCK, DarkBlock::new);

    // The abyssal tier: a deeper twin of every dark block. Drinks a full 15 and blacks out everything near
    // its core, however bright (see Absorption and client.Abyss). Crafted from the dark one plus darkness matter.
    public static final DeferredBlock<DarkTorchBlock> ABYSSAL_TORCH = block("abyssal_torch", Blocks.TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> ABYSSAL_WALL_TORCH = block("abyssal_wall_torch", Blocks.WALL_TORCH, Blocks.TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkTorchBlock> ABYSSAL_SOUL_TORCH = block("abyssal_soul_torch", Blocks.SOUL_TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> ABYSSAL_SOUL_WALL_TORCH = block("abyssal_soul_wall_torch", Blocks.SOUL_WALL_TORCH, Blocks.SOUL_TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkTorchBlock> ABYSSAL_COPPER_TORCH = block("abyssal_copper_torch", Blocks.COPPER_TORCH, DarkTorchBlock::new);
    public static final DeferredBlock<DarkWallTorchBlock> ABYSSAL_COPPER_WALL_TORCH = block("abyssal_copper_wall_torch", Blocks.COPPER_WALL_TORCH, Blocks.COPPER_TORCH, DarkWallTorchBlock::new);
    public static final DeferredBlock<DarkRedstoneTorchBlock> ABYSSAL_REDSTONE_TORCH = block("abyssal_redstone_torch", Blocks.REDSTONE_TORCH, DarkRedstoneTorchBlock::new);
    public static final DeferredBlock<DarkRedstoneWallTorchBlock> ABYSSAL_REDSTONE_WALL_TORCH = block("abyssal_redstone_wall_torch", Blocks.REDSTONE_WALL_TORCH, Blocks.REDSTONE_TORCH, DarkRedstoneWallTorchBlock::new);

    static {
        torchItem("abyssal_torch", ABYSSAL_TORCH, ABYSSAL_WALL_TORCH);
        torchItem("abyssal_soul_torch", ABYSSAL_SOUL_TORCH, ABYSSAL_SOUL_WALL_TORCH);
        torchItem("abyssal_copper_torch", ABYSSAL_COPPER_TORCH, ABYSSAL_COPPER_WALL_TORCH);
        torchItem("abyssal_redstone_torch", ABYSSAL_REDSTONE_TORCH, ABYSSAL_REDSTONE_WALL_TORCH);
    }

    public static final DeferredBlock<DarkLanternBlock> ABYSSAL_LANTERN = withItem("abyssal_lantern", Blocks.LANTERN, DarkLanternBlock::new);
    public static final DeferredBlock<DarkLanternBlock> ABYSSAL_SOUL_LANTERN = withItem("abyssal_soul_lantern", Blocks.SOUL_LANTERN, DarkLanternBlock::new);
    public static final DeferredBlock<DarkLanternBlock> ABYSSAL_COPPER_LANTERN = withItem("abyssal_copper_lantern", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("copper_lantern")), DarkLanternBlock::new);
    public static final DeferredBlock<DarkCampfireBlock> ABYSSAL_CAMPFIRE = withItem("abyssal_campfire", Blocks.CAMPFIRE, (t, p) -> new DarkCampfireBlock(t, 1, p));
    public static final DeferredBlock<DarkCampfireBlock> ABYSSAL_SOUL_CAMPFIRE = withItem("abyssal_soul_campfire", Blocks.SOUL_CAMPFIRE, (t, p) -> new DarkCampfireBlock(t, 2, p));
    public static final DeferredBlock<DarkCandleBlock> ABYSSAL_CANDLE = withItem("abyssal_candle", Blocks.CANDLE, DarkCandleBlock::new);
    public static final DeferredBlock<DarkEndRodBlock> ABYSSAL_END_ROD = withItem("abyssal_end_rod", Blocks.END_ROD, DarkEndRodBlock::new);
    public static final DeferredBlock<DarkBlock> ABYSSAL_GLOWSTONE = withItem("abyssal_glowstone", Blocks.GLOWSTONE, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> ABYSSAL_SEA_LANTERN = withItem("abyssal_sea_lantern", Blocks.SEA_LANTERN, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> ABYSSAL_SHROOMLIGHT = withItem("abyssal_shroomlight", Blocks.SHROOMLIGHT, DarkBlock::new);
    public static final DeferredBlock<DarkPumpkinBlock> ABYSSAL_JACK_O_LANTERN = withItem("abyssal_jack_o_lantern", Blocks.JACK_O_LANTERN, DarkPumpkinBlock::new);
    public static final DeferredBlock<DarkPillarBlock> ABYSSAL_OCHRE_FROGLIGHT = withItem("abyssal_ochre_froglight", Blocks.OCHRE_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkPillarBlock> ABYSSAL_VERDANT_FROGLIGHT = withItem("abyssal_verdant_froglight", Blocks.VERDANT_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkPillarBlock> ABYSSAL_PEARLESCENT_FROGLIGHT = withItem("abyssal_pearlescent_froglight", Blocks.PEARLESCENT_FROGLIGHT, DarkPillarBlock::new);
    public static final DeferredBlock<DarkLampBlock> ABYSSAL_REDSTONE_LAMP = withItem("abyssal_redstone_lamp", Blocks.REDSTONE_LAMP, DarkLampBlock::new);
    public static final DeferredBlock<DarkBlock> ABYSSAL_CRYING_OBSIDIAN = withItem("abyssal_crying_obsidian", Blocks.CRYING_OBSIDIAN, DarkBlock::new);
    public static final DeferredBlock<DarkBlock> ABYSSAL_MAGMA_BLOCK = withItem("abyssal_magma_block", Blocks.MAGMA_BLOCK, DarkBlock::new);


    // Fire, and the strikers that light it.
    public static final DeferredBlock<DarkFireBlock> DARK_FIRE = block("dark_fire", Blocks.FIRE, DarkFireBlock::new);
    public static final DeferredBlock<DarkFireBlock> ABYSSAL_FIRE = block("abyssal_fire", Blocks.FIRE, DarkFireBlock::new);

    // Cores: dropped by dark creepers (dark) and abyssal creepers (abyssal); nine of one make one of the next.
    public static final DeferredItem<Item> DARK_CORE = item("dark_core", p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> ABYSSAL_CORE = item("abyssal_core", p -> p.rarity(Rarity.RARE));
    public static final DeferredItem<Item> SINGULARITY_CORE = item("singularity_core", p -> p.rarity(Rarity.EPIC));
    public static final DeferredItem<DarkStrikerItem> DARK_STRIKER = striker("dark_striker", DARK_FIRE);
    public static final DeferredItem<DarkStrikerItem> ABYSSAL_STRIKER = striker("abyssal_striker", ABYSSAL_FIRE);

    /** Core radius of a Darkness Singularity: 24 blocks, so it blacks out about a 3x3-chunk area, dark out to 39. */
    public static final int SINGULARITY_CORE_RADIUS = 24;
    public static final DeferredBlock<SingularityBlock> DARKNESS_SINGULARITY = singularity("darkness_singularity", false, Rarity.EPIC);
    public static final DeferredBlock<SingularityBlock> CORRUPTED_SINGULARITY = singularity("corrupted_singularity", true, Rarity.EPIC);
    /** A singularity and a nether star: floods the same 24-block zone with light and sets whatever touches it alight. */
    public static final DeferredBlock<io.github.alexlacy.darktorch.block.MicroSunBlock> MICRO_SUN = microSun();

    // Wool shorn from dark and abyssal sheep: the cloth for dark and abyssal armor.
    public static final DeferredBlock<Block> DARK_WOOL = wool("dark_wool");
    public static final DeferredBlock<Block> ABYSSAL_WOOL = wool("abyssal_wool");

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("darktorch", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.darktorch"))
            .icon(() -> new ItemStack(DARK_TORCH.get()))
            .displayItems((params, out) -> {
                TAB_ORDER.forEach(i -> out.accept(i.get()));
                // The weapons, and darkened armor (which is any armor with the darkened mark, so it has no item of its own).
                out.accept(io.github.alexlacy.darktorch.endgame.Endgame.SOLAR_BLADE.get());
                out.accept(io.github.alexlacy.darktorch.endgame.Endgame.ABYSSAL_BLADE.get());
                out.acceptAll(io.github.alexlacy.darktorch.armor.DarkArmor.examples());
            })
            .build());

    static {
        // The fluids' blocks and buckets live in DarkFluids; load it while these registers are still open.
        DarkFluids.TYPES.getNamespace();
        io.github.alexlacy.darktorch.endgame.Endgame.init();
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        // The dark and abyssal campfires cook on vanilla's campfire block entity (so its renderer shows the food too).
        modBus.addListener(net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent.class, e -> e.modify(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, net.minecraft.resources.Identifier.withDefaultNamespace("campfire")),
                DARK_CAMPFIRE.get(), DARK_SOUL_CAMPFIRE.get(), ABYSSAL_CAMPFIRE.get(), ABYSSAL_SOUL_CAMPFIRE.get()));
    }

    /** Abyssal blocks render at full brightness (giving no light) so their violet rim burns in the black core. */
    private static BlockBehaviour.Properties glowing(BlockBehaviour.Properties p) {
        return p.emissiveRendering(state -> true);
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Block twin, BiFunction<Block, BlockBehaviour.Properties, B> factory) {
        return block(id, twin, twin, factory);
    }

    /** copyFrom: whose properties to copy (wall torches copy the standing torch, which has no loot or name overrides). */
    private static <B extends Block> DeferredBlock<B> block(String id, Block twin, Block copyFrom, BiFunction<Block, BlockBehaviour.Properties, B> factory) {
        return BLOCKS.register(id, key -> {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.ofFullCopy(copyFrom).setId(ResourceKey.create(Registries.BLOCK, key)).lightLevel(s -> 0)
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK);
            return factory.apply(twin, id.startsWith("abyssal_") ? glowing(p) : p);
        });
    }

    private static <B extends Block> DeferredBlock<B> withItem(String id, Block twin, BiFunction<Block, BlockBehaviour.Properties, B> factory) {
        DeferredBlock<B> b = block(id, twin, factory);
        TAB_ORDER.add(ITEMS.registerItem(id, p -> new BlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix()));
        return b;
    }

    private static DeferredItem<Item> item(String id, java.util.function.UnaryOperator<Item.Properties> props) {
        DeferredItem<Item> i = ITEMS.registerItem(id, Item::new, props);
        TAB_ORDER.add(i);
        return i;
    }

    private static DeferredItem<DarkStrikerItem> striker(String id, DeferredBlock<? extends Block> fire) {
        DeferredItem<DarkStrikerItem> i = ITEMS.registerItem(id, p -> new DarkStrikerItem(fire, p), p -> p.durability(64));
        TAB_ORDER.add(i);
        return i;
    }

    private static DeferredBlock<SingularityBlock> singularity(String id, boolean piercing, Rarity rarity) {
        DeferredBlock<SingularityBlock> b = BLOCKS.register(id, key -> new SingularityBlock(Blocks.GLOWSTONE, SINGULARITY_CORE_RADIUS, piercing,
                BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK)
                        .strength(1.5f).noOcclusion().sound(net.minecraft.world.level.block.SoundType.AMETHYST).emissiveRendering(s -> true)));
        // The corrupted one's name is scrambled past reading wherever it shows.
        TAB_ORDER.add(ITEMS.registerItem(id, p -> piercing ? new BlockItem(b.get(), p) {
            @Override
            public Component getName(ItemStack stack) {
                return super.getName(stack).copy().withStyle(net.minecraft.ChatFormatting.OBFUSCATED);
            }
        } : new BlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix().rarity(rarity)));
        return b;
    }

    private static DeferredBlock<Block> wool(String id) {
        DeferredBlock<Block> b = BLOCKS.register(id, key -> new Block(BlockBehaviour.Properties.ofFullCopy(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("black_wool"))).setId(ResourceKey.create(Registries.BLOCK, key))));
        TAB_ORDER.add(ITEMS.registerItem(id, p -> new BlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix()));
        return b;
    }

    /** Spawn eggs go at the end of the tab, after everything else. */
    public static void addToTab(DeferredItem<? extends Item> item) {
        TAB_ORDER.add(item);
    }

    private static DeferredBlock<io.github.alexlacy.darktorch.block.MicroSunBlock> microSun() {
        DeferredBlock<io.github.alexlacy.darktorch.block.MicroSunBlock> b = BLOCKS.register("micro_sun", key -> new io.github.alexlacy.darktorch.block.MicroSunBlock(Blocks.GLOWSTONE, SINGULARITY_CORE_RADIUS,
                BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).mapColor(net.minecraft.world.level.material.MapColor.GOLD)
                        .strength(1.5f).noOcclusion().lightLevel(s -> 15).sound(net.minecraft.world.level.block.SoundType.AMETHYST).emissiveRendering(s -> true)));
        TAB_ORDER.add(ITEMS.registerItem("micro_sun", p -> new BlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant()));
        return b;
    }

    private static void torchItem(String id, DeferredBlock<? extends Block> standing, DeferredBlock<? extends Block> wall) {
        TAB_ORDER.add(ITEMS.registerItem(id, p -> new StandingAndWallBlockItem(standing.get(), wall.get(), Direction.DOWN, p), p -> p.useBlockDescriptionPrefix()));
    }
}
