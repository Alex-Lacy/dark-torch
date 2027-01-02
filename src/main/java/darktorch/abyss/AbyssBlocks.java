package darktorch.abyss;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The ground, wood and growths of the Abyss's floors. Models and loot tables are written by tools/abyss_assets.py. */
public final class AbyssBlocks {
    private AbyssBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DarkTorchMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DarkTorchMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DarkTorchMod.MODID);

    /** Everything in the Abyss creative tab, in order. */
    private static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();

    // ---- Keter ----

    public static final DeferredItem<Item> ASH = item("ash", UnaryOperator.identity());
    public static final DeferredBlock<PaleAshBlock> PALE_ASH = block("pale_ash", PaleAshBlock::new, p -> p.mapColor(MapColor.SNOW).strength(0.1f).sound(SoundType.POWDER_SNOW)
            .randomTicks().pushReaction(PushReaction.POPPED).isViewBlocking((s, l, q, near) -> s.getValue(PaleAshBlock.LAYERS) == 8));
    public static final DeferredBlock<Block> PACKED_ASH = stone("packed_ash", MapColor.QUARTZ, 0.8f, SoundType.TUFF), PACKED_ASH_BRICKS = stone("packed_ash_bricks", MapColor.QUARTZ, 1.2f, SoundType.TUFF_BRICKS);
    static { family("packed_ash_brick", PACKED_ASH_BRICKS, true); }
    public static final DeferredBlock<TransparentBlock> ASHGLASS = glass("ashglass");
    public static final DeferredBlock<Block> CROWNSTONE = stone("crownstone", MapColor.SAND, 1.5f, SoundType.CALCITE), POLISHED_CROWNSTONE = stone("polished_crownstone", MapColor.SAND, 1.5f, SoundType.CALCITE),
            CROWNSTONE_BRICKS = stone("crownstone_bricks", MapColor.SAND, 1.5f, SoundType.CALCITE);
    static {
        family("crownstone", CROWNSTONE, true);
        family("crownstone_brick", CROWNSTONE_BRICKS, true);
    }
    public static final DeferredBlock<Block> CHISELED_CROWNSTONE = stone("chiseled_crownstone", MapColor.SAND, 1.5f, SoundType.CALCITE);
    public static final DeferredBlock<RotatedPillarBlock> CROWNSTONE_PILLAR = pillar("crownstone_pillar", MapColor.SAND, 1.5f, SoundType.CALCITE);
    public static final DeferredBlock<RotatedPillarBlock> CROWNWOOD_LOG = log("crownwood_log", MapColor.SAND);
    public static final DeferredBlock<Block> CROWNWOOD_PLANKS = planks("crownwood", MapColor.SAND);
    public static final DeferredBlock<ThornBlock> CROWNWOOD_THORN = block("crownwood_thorn", ThornBlock::new, p -> p.mapColor(MapColor.SAND).strength(0.4f).noOcclusion().noCollision().sound(SoundType.BONE_BLOCK).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> HALO_STONE = stone("halo_stone", MapColor.GOLD, 2.5f, SoundType.COPPER), INSCRIBED_HALO_STONE = stone("inscribed_halo_stone", MapColor.GOLD, 2.5f, SoundType.COPPER);
    static { family("halo_stone", HALO_STONE, false); }
    /** What the trumpet is made of, and Chokmah's instruments. As good as gold to look at, and worth nothing. */
    public static final DeferredBlock<Block> HERALDS_BRASS = stone("heralds_brass", MapColor.GOLD, 2.5f, SoundType.COPPER), CHASED_HERALDS_BRASS = stone("chased_heralds_brass", MapColor.GOLD, 2.5f, SoundType.COPPER);
    /** What the bell was cast from. Worth nothing, and good for nothing but the look of it. */
    public static final DeferredBlock<Block> BELLMETAL = stone("bellmetal", MapColor.TERRACOTTA_GRAY, 2.5f, SoundType.HEAVY_CORE), BANDED_BELLMETAL = stone("banded_bellmetal", MapColor.TERRACOTTA_GRAY, 2.5f, SoundType.HEAVY_CORE);
    static { family("bellmetal", BELLMETAL, false); }
    public static final DeferredBlock<PinionBlock> PINION = block("pinion", PinionBlock::new, p -> plant(p, MapColor.SNOW).sound(SoundType.WOOL).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<GhostGrassBlock> GHOST_GRASS = block("ghost_grass", GhostGrassBlock::new, p -> plant(p, MapColor.SNOW).replaceable().sound(SoundType.HANGING_ROOTS).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<net.minecraft.world.level.block.GlowLichenBlock> ASH_LICHEN = block("ash_lichen", net.minecraft.world.level.block.GlowLichenBlock::new, p -> plant(p, MapColor.SNOW).replaceable().sound(SoundType.GLOW_LICHEN));
    /** A figure of hardened ash, like the casts of Pompeii: collapses when broken, and sometimes there's something inside. */
    public static final DeferredBlock<AshCastBlock> ASH_CAST = block("ash_cast", AshCastBlock::new, p -> p.mapColor(MapColor.SNOW).strength(0.3f).noOcclusion().sound(SoundType.POWDER_SNOW).pushReaction(PushReaction.POPPED));

    // ---- Chokmah ----

    public static final DeferredBlock<Block> SAGESTONE = stone("sagestone", MapColor.STONE, 1.5f, SoundType.DEEPSLATE), POLISHED_SAGESTONE = stone("polished_sagestone", MapColor.STONE, 1.5f, SoundType.DEEPSLATE),
            SAGESTONE_BRICKS = stone("sagestone_bricks", MapColor.STONE, 1.5f, SoundType.DEEPSLATE_BRICKS);
    static {
        family("sagestone", SAGESTONE, true);
        family("sagestone_brick", SAGESTONE_BRICKS, true);
    }
    public static final DeferredBlock<Block> CHISELED_SAGESTONE = stone("chiseled_sagestone", MapColor.STONE, 1.5f, SoundType.DEEPSLATE);
    public static final DeferredBlock<RotatedPillarBlock> SAGESTONE_PILLAR = pillar("sagestone_pillar", MapColor.STONE, 1.5f, SoundType.DEEPSLATE);
    public static final DeferredItem<Item> STAR_SPECK = item("star_speck", UnaryOperator.identity());
    public static final DeferredBlock<Block> STARRY_SAGESTONE = stone("starry_sagestone", MapColor.STONE, 1.5f, SoundType.DEEPSLATE), SCORCHED_SAGESTONE = stone("scorched_sagestone", MapColor.COLOR_BLACK, 1.5f, SoundType.BASALT);
    public static final DeferredBlock<Block> STAR_DUST = block("star_dust", Block::new, p -> p.mapColor(MapColor.STONE).strength(0.5f).sound(SoundType.GRAVEL));
    /** What they are for a while where a giant star has been over them. */
    public static final DeferredBlock<BurntBlock> BURNT_SAGESTONE = bare("burnt_sagestone", p -> new BurntBlock(p, SAGESTONE), p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.5f, 6f).requiresCorrectToolForDrops().sound(SoundType.BASALT)),
            BURNT_STAR_DUST = bare("burnt_star_dust", p -> new BurntBlock(p, STAR_DUST), p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<TransparentBlock> STAR_GLASS = glass("star_glass");
    public static final DeferredBlock<EmberSeedBlock> EMBER_SEED = block("ember_seed", EmberSeedBlock::new, p -> p.mapColor(MapColor.STONE).strength(0.5f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<RotatedPillarBlock> STARWOOD_LOG = log("starwood_log", MapColor.STONE), STRIPPED_STARWOOD_LOG = log("stripped_starwood_log", MapColor.STONE);
    public static final DeferredBlock<Block> STARWOOD_PLANKS = planks("starwood", MapColor.STONE);
    public static final DeferredBlock<Block> WHEELWORK = block("wheelwork", Block::new, p -> p.mapColor(MapColor.METAL).strength(25f, 1200f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));
    static { family("wheelwork", WHEELWORK, false); }
    public static final DeferredBlock<WheelEyeBlock> WHEEL_EYE = block("wheel_eye", WheelEyeBlock::new, p -> p.mapColor(MapColor.METAL).strength(25f, 1200f).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<Block> SAGE_SHELF = block("sage_shelf", Block::new, p -> p.mapColor(MapColor.STONE).strength(1.5f).sound(SoundType.CHISELED_BOOKSHELF));
    public static final DeferredBlock<RotatedPillarBlock> ARMILLARY_RING = block("armillary_ring", RotatedPillarBlock::new, p -> p.mapColor(MapColor.COLOR_ORANGE).strength(2f).requiresCorrectToolForDrops().sound(SoundType.COPPER));
    public static final DeferredBlock<AbyssPlantBlock> STARGRASS = block("stargrass", AbyssPlantBlock::new, p -> plant(p, MapColor.STONE).replaceable().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<CometThistleBlock> COMET_THISTLE = block("comet_thistle", CometThistleBlock::new, p -> plant(p, MapColor.STONE).sound(SoundType.AZALEA).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<AbyssPlantBlock> CINDER_BLOOM = block("cinder_bloom", AbyssPlantBlock::new, p -> plant(p, MapColor.COLOR_BLACK).sound(SoundType.GLASS));

    // ---- Binah ----

    public static final DeferredBlock<Block> NIGHTSTONE = stone("nightstone", MapColor.COLOR_BLACK, 1.8f, SoundType.DEEPSLATE), POLISHED_NIGHTSTONE = stone("polished_nightstone", MapColor.COLOR_BLACK, 1.8f, SoundType.DEEPSLATE),
            NIGHTSTONE_BRICKS = stone("nightstone_bricks", MapColor.COLOR_BLACK, 1.8f, SoundType.DEEPSLATE_BRICKS), CRACKED_NIGHTSTONE_BRICKS = stone("cracked_nightstone_bricks", MapColor.COLOR_BLACK, 1.8f, SoundType.DEEPSLATE_BRICKS);
    static {
        family("nightstone", NIGHTSTONE, true);
        family("nightstone_brick", NIGHTSTONE_BRICKS, true);
    }
    public static final DeferredBlock<Block> CHISELED_NIGHTSTONE = stone("chiseled_nightstone", MapColor.COLOR_BLACK, 1.8f, SoundType.DEEPSLATE);
    public static final DeferredBlock<RotatedPillarBlock> NIGHTSTONE_PILLAR = block("nightstone_pillar", RotatedPillarBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<ColoredFallingBlock> BLACK_SAND = block("black_sand", p -> new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xFF17181C), p), p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.SAND));
    public static final DeferredBlock<TransparentBlock> DARK_GLASS = glass("dark_glass");
    public static final DeferredBlock<Block> GRAVESOIL = block("gravesoil", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_BLACK).strength(0.2f).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<BuriedBonesBlock> BURIED_BONES = block("buried_bones", BuriedBonesBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_BLACK).strength(0.7f).sound(SoundType.BONE_BLOCK));
    public static final DeferredBlock<HeadstoneBlock> HEADSTONE = block("headstone", HeadstoneBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).noOcclusion());
    public static final DeferredItem<Item> PALE_FISH = item("pale_fish", p -> p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(0.2f).build()));
    /** One of them in a bucket of water, to let out somewhere else. */
    public static final DeferredItem<net.minecraft.world.item.MobBucketItem> PALE_FISH_BUCKET = ITEMS.registerItem("pale_fish_bucket",
            p -> new net.minecraft.world.item.MobBucketItem(darktorch.abyss.kin.QuietBeasts.PALE_FISH.get(), net.minecraft.world.level.material.Fluids.WATER, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_FISH, p),
            p -> p.stacksTo(1).craftRemainder(net.minecraft.world.item.Items.BUCKET));

    static { addToTab(PALE_FISH_BUCKET); }
    public static final DeferredItem<Item> OBOL = item("obol", p -> p.fireResistant());
    public static final DeferredBlock<Block> MARAHSTONE = stone("marahstone", MapColor.WARPED_NYLIUM, 1.5f, SoundType.STONE), MARAHSTONE_BRICKS = stone("marahstone_bricks", MapColor.WARPED_NYLIUM, 1.5f, SoundType.STONE),
            DARK_MARAHSTONE = stone("dark_marahstone", MapColor.WARPED_NYLIUM, 1.5f, SoundType.STONE);
    static { family("marahstone", MARAHSTONE, true); }
    /** It glows, and like everything that glows here it lights nothing. */
    public static final DeferredBlock<Block> MARAH_LAMP = block("marah_lamp", Block::new, p -> p.mapColor(MapColor.WARPED_NYLIUM).strength(0.4f).sound(SoundType.GLASS));
    public static final DeferredBlock<net.minecraft.world.level.block.IronBarsBlock> MOURNING_IRON_FENCE = block("mourning_iron_fence", net.minecraft.world.level.block.IronBarsBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(5f, 6f).requiresCorrectToolForDrops().sound(SoundType.IRON).noOcclusion());
    public static final DeferredBlock<RotatedPillarBlock> EBONWOOD_LOG = log("ebonwood_log", MapColor.COLOR_BLACK), STRIPPED_EBONWOOD_LOG = log("stripped_ebonwood_log", MapColor.COLOR_BLACK);
    public static final DeferredBlock<Block> EBONWOOD_PLANKS = planks("ebonwood", MapColor.COLOR_BLACK);
    public static final DeferredBlock<StrandsBlock> WEEPING_STRANDS = block("weeping_strands", StrandsBlock::new, p -> plant(p, MapColor.COLOR_BLACK).sound(SoundType.WEEPING_VINES));
    /** The flower of the underworld's meadows. It grows only on graves. */
    public static final DeferredBlock<AbyssPlantBlock> ASPHODEL = block("asphodel", AbyssPlantBlock::new, p -> plant(p, MapColor.SNOW).sound(SoundType.GRASS));
    /** She never moves but to turn her head. Nothing hurts her. */
    public static final DeferredBlock<MournerBlock> MOURNER = block("mourner", MournerBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.WOOL));
    /** The floor of the Great Sea, which nothing goes through. */
    public static final DeferredBlock<CoveredBlock> COVERED = bare("covered", CoveredBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 0.8f).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.WOOL).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoveredBlock.Under>> COVERED_ENTITY = BLOCK_ENTITIES.register("covered", () -> new BlockEntityType<>(CoveredBlock.Under::new, COVERED.get()));
    public static final DeferredBlock<Block> SEABED = bare("seabed", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().sound(SoundType.SAND));
    static { HeavyWater.init(); }

    // ---- Da'at ----

    /** The floor of Da'at: black, still, and as solid as anything is. */
    public static final DeferredBlock<Block> DEEP = bare("deep", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().sound(SoundType.GLASS));
    public static final DeferredBlock<HollowBlock> HOLLOW = bare("hollow", HollowBlock::new, p -> p.mapColor(MapColor.SNOW).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredBlock<DoubtBlock> DOUBT_STONE = doubt("stone"), DOUBT_EARTH = doubt("earth"), DOUBT_LOG = doubt("log"), DOUBT_LEAVES = doubt("leaves"), DOUBT_PLANKS = doubt("planks"),
            DOUBT_BUSH = doubt("bush"), DOUBT_LANTERN = doubt("lantern"), DOUBT_PALE = doubt("pale"), DOUBT_DARK = doubt("dark"), DOUBT_BRICKS = doubt("bricks"), DOUBT_CARPET = doubt("carpet"), DOUBT_CANDLE = doubt("candle"),
            DOUBT_DARK_FRUIT = doubt("dark_fruit"), DOUBT_STALK = doubt("stalk"), DOUBT_BARK = doubt("bark"), DOUBT_CROWN = doubt("crown"), DOUBT_DARK_BARK = doubt("dark_bark");
    public static final DeferredBlock<DoubtBlock.Sure> SURE_STONE = sure("stone", SoundType.STONE), SURE_EARTH = sure("earth", SoundType.GRAVEL), SURE_LOG = sure("log", SoundType.WOOD), SURE_LEAVES = sure("leaves", SoundType.GRASS);
    /** What a Tree of Life's light comes from, and what passes for it. */
    private static final int FRUIT_LIGHT = 10;
    public static final DeferredBlock<DoubtBlock> DOUBT_PALE_FRUIT = bare("doubt_pale_fruit", DoubtBlock::new, p -> unreal(p).lightLevel(s -> FRUIT_LIGHT));
    public static final DeferredBlock<DoubtBlock> DOUBT_GLOW = bare("doubt_glow", DoubtBlock::new, p -> unreal(p).lightLevel(s -> 5));
    public static final DeferredBlock<Doubts.Stairs> DOUBT_BRICK_STAIRS = bare("doubt_brick_stairs", Doubts.Stairs::new, AbyssBlocks::unreal);
    public static final DeferredBlock<Doubts.Slab> DOUBT_BRICK_SLAB = bare("doubt_brick_slab", Doubts.Slab::new, AbyssBlocks::unreal);
    public static final DeferredBlock<Doubts.Fence> DOUBT_FENCE = bare("doubt_fence", Doubts.Fence::new, AbyssBlocks::unreal);
    public static final DeferredBlock<Doubts.Door> DOUBT_DOOR = bare("doubt_door", Doubts.Door::new, AbyssBlocks::unreal);
    /** The two Trees that are there, except to whoever has eaten of the other. They look just as the false ones do. */
    public static final DeferredBlock<Eden.Wood> KNOWLEDGE_WOOD = tree("knowledge_wood", Eden.Tree.KNOWLEDGE, 0), KNOWLEDGE_DARK_WOOD = tree("knowledge_dark_wood", Eden.Tree.KNOWLEDGE, 0), KNOWLEDGE_LEAVES = tree("knowledge_leaves", Eden.Tree.KNOWLEDGE, 0), LIFE_WOOD = tree("life_wood", Eden.Tree.LIFE, 0), LIFE_LEAVES = tree("life_leaves", Eden.Tree.LIFE, 5);
    public static final DeferredBlock<Eden.Fruit> KNOWLEDGE_FRUIT = bare("knowledge_fruit", p -> new Eden.Fruit(p, Eden.Tree.KNOWLEDGE), AbyssBlocks::standing), LIFE_FRUIT = bare("life_fruit", p -> new Eden.Fruit(p, Eden.Tree.LIFE), p -> standing(p).lightLevel(s -> FRUIT_LIGHT));
    /** What a fruit hangs by. It's left when the fruit is gone. */
    public static final DeferredBlock<Eden.Stalk> KNOWLEDGE_STALK = bare("knowledge_stalk", p -> new Eden.Stalk(p, Eden.Tree.KNOWLEDGE), AbyssBlocks::standing), LIFE_STALK = bare("life_stalk", p -> new Eden.Stalk(p, Eden.Tree.LIFE), AbyssBlocks::standing);
    public static final DeferredItem<Eden.FruitItem> FRUIT_OF_KNOWLEDGE = fruit("fruit_of_knowledge", Eden.Tree.KNOWLEDGE), FRUIT_OF_LIFE = fruit("fruit_of_life", Eden.Tree.LIFE);

    private static DeferredBlock<Eden.Wood> tree(String id, Eden.Tree tree, int light) {
        return bare(id, p -> new Eden.Wood(p, tree), p -> standing(p).lightLevel(s -> light));
    }

    private static DeferredItem<Eden.FruitItem> fruit(String id, Eden.Tree tree) {
        return ITEMS.registerItem(id, p -> new Eden.FruitItem(p, tree), p -> p.stacksTo(1).fireResistant().food(new net.minecraft.world.food.FoodProperties(4, 1.2f, true)));
    }

    /** What nobody can break, and which isn't the same shape to everyone. */
    private static BlockBehaviour.Properties standing(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.WOOD).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOD).noOcclusion().dynamicShape().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false);
    }

    private static BlockBehaviour.Properties unreal(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.STONE).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().replaceable().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false);
    }
    public static final DeferredBlock<DoubtBlock.Chest> DOUBT_CHEST = bare("doubt_chest", DoubtBlock.Chest::new, p -> p.mapColor(MapColor.WOOD).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().replaceable());

    private static DeferredBlock<DoubtBlock.Sure> sure(String of, SoundType sound) {
        return bare("sure_" + of, DoubtBlock.Sure::new, p -> p.mapColor(MapColor.STONE).strength(-1f, 3600000f).noLootTable().noOcclusion().sound(sound).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    }

    private static DeferredBlock<DoubtBlock> doubt(String of) {
        return bare("doubt_" + of, DoubtBlock::new, AbyssBlocks::unreal);
    }

    // ---- Chesed ----

    public static final DeferredBlock<Block> MERCYSTONE = stone("mercystone", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE), POLISHED_MERCYSTONE = stone("polished_mercystone", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE),
            MERCYSTONE_BRICKS = stone("mercystone_bricks", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE), MOSSY_MERCYSTONE_BRICKS = stone("mossy_mercystone_bricks", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE);
    static {
        family("mercystone", MERCYSTONE, true);
        family("mercystone_brick", MERCYSTONE_BRICKS, true);
    }
    public static final DeferredBlock<Block> CHISELED_MERCYSTONE = stone("chiseled_mercystone", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE);
    public static final DeferredBlock<RotatedPillarBlock> MERCYSTONE_PILLAR = pillar("mercystone_pillar", MapColor.COLOR_LIGHT_GRAY, 1.8f, SoundType.STONE);
    public static final DeferredBlock<Block> DARK_LOAM = block("dark_loam", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_BLUE).strength(0.5f).sound(SoundType.MUD));
    public static final DeferredBlock<Block> DEW_MOSS = block("dew_moss", Block::new, p -> p.mapColor(MapColor.COLOR_CYAN).strength(0.1f).sound(SoundType.MOSS));
    public static final DeferredBlock<net.minecraft.world.level.block.CarpetBlock> DEW_MOSS_CARPET = block("dew_moss_carpet", net.minecraft.world.level.block.CarpetBlock::new, p -> p.mapColor(MapColor.COLOR_CYAN).strength(0.1f).sound(SoundType.MOSS_CARPET).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<Block> PALACE_MARBLE = stone("palace_marble", MapColor.QUARTZ, 1.8f, SoundType.CALCITE), POLISHED_PALACE_MARBLE = stone("polished_palace_marble", MapColor.QUARTZ, 1.8f, SoundType.CALCITE),
            CHISELED_PALACE_MARBLE = stone("chiseled_palace_marble", MapColor.QUARTZ, 1.8f, SoundType.CALCITE);
    static { family("palace_marble", PALACE_MARBLE, false); }
    public static final DeferredBlock<PalaceLampBlock> PALACE_LAMP = block("palace_lamp", PalaceLampBlock::new, p -> p.mapColor(MapColor.QUARTZ).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.CALCITE).lightLevel(s -> 13));
    public static final DeferredBlock<RotatedPillarBlock> PALACE_MARBLE_PILLAR = block("palace_marble_pillar", RotatedPillarBlock::new, p -> p.mapColor(MapColor.QUARTZ).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.CALCITE));
    public static final DeferredBlock<PalaceColumnBlock> PALACE_COLUMN = block("palace_column", PalaceColumnBlock::new, p -> p.mapColor(MapColor.QUARTZ).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.CALCITE).noOcclusion());
    public static final DeferredBlock<PalaceColumnBlock> SLENDER_PALACE_COLUMN = block("slender_palace_column", PalaceColumnBlock::new, p -> p.mapColor(MapColor.QUARTZ).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.CALCITE).noOcclusion());
    public static final DeferredBlock<Block> CANDLE_CAGE = block("candle_cage", PalaceLights.Cage::new, p -> p.mapColor(MapColor.QUARTZ).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.CALCITE).lightLevel(s -> 14).noOcclusion());
    public static final DeferredBlock<PalaceLights.Drop> RAINDROP_LAMP = block("raindrop_lamp", PalaceLights.Drop::new, p -> p.mapColor(MapColor.ICE).strength(0.4f).sound(SoundType.GLASS).lightLevel(s -> 13).noOcclusion());
    public static final DeferredBlock<Block> FULGURITE = block("fulgurite", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_CYAN).strength(0.4f).sound(SoundType.GLASS));
    /** Lightning you can hold, and the crystal it comes from. */
    public static final DeferredItem<ChashmalShardItem> CHASHMAL_SHARD = ITEMS.registerItem("chashmal_shard", ChashmalShardItem::new);
    static { TAB_ORDER.add(CHASHMAL_SHARD); }
    public static final DeferredItem<BoltArrowItem> BOLT_ARROW = ITEMS.registerItem("bolt_arrow", BoltArrowItem::new);
    static { TAB_ORDER.add(BOLT_ARROW); }
    public static final DeferredBlock<AbyssPlantBlock> CHASHMAL_CLUSTER = block("chashmal_cluster", AbyssPlantBlock::new, p -> p.mapColor(MapColor.GOLD).strength(0.6f).noCollision().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).pushReaction(PushReaction.POPPED));
    /** Chesed's traps, and what a frog leaves. See each one's own class. */
    public static final DeferredBlock<ChashmalNodeBlock> CHASHMAL_NODE = block("chashmal_node", ChashmalNodeBlock::new, p -> p.mapColor(MapColor.GOLD).strength(0.8f).noOcclusion().sound(SoundType.AMETHYST_CLUSTER).lightLevel(s -> s.getValue(ChashmalNodeBlock.AWAKE) ? 10 : 0).pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<LiveOreBlock> LIVE_ORE = block("live_ore", LiveOreBlock::new, p -> p.mapColor(MapColor.DEEPSLATE).strength(4.5f, 3).requiresCorrectToolForDrops().noLootTable().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<LotusHeartBlock> LOTUS_HEART = block("lotus_heart", LotusHeartBlock::new, p -> p.mapColor(MapColor.COLOR_BLUE).strength(0.6f).sound(SoundType.ROOTS));
    public static final DeferredBlock<StormlightBlock> STORMLIGHT = block("stormlight", StormlightBlock::new, p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.3f).noCollision().noOcclusion().sound(SoundType.FROGLIGHT).pushReaction(PushReaction.POPPED));
    public static final DeferredItem<ChesedOil.FlaskItem> ANOINTING_OIL = ITEMS.registerItem("anointing_oil", ChesedOil.FlaskItem::new, p -> p.stacksTo(16));
    static { TAB_ORDER.add(ANOINTING_OIL); }
    public static final DeferredBlock<RotatedPillarBlock> MERCYWOOD_LOG = log("mercywood_log", MapColor.COLOR_LIGHT_BLUE), STRIPPED_MERCYWOOD_LOG = log("stripped_mercywood_log", MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<Block> MERCYWOOD_PLANKS = planks("mercywood", MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<BlossomBlock> MERCY_BLOSSOM = block("mercy_blossom", BlossomBlock::new, p -> plant(p, MapColor.COLOR_LIGHT_BLUE).sound(SoundType.CHERRY_LEAVES));
    public static final DeferredBlock<net.minecraft.world.level.block.LilyPadBlock> BLUE_LOTUS = block("blue_lotus", net.minecraft.world.level.block.LilyPadBlock::new, p -> p.mapColor(MapColor.COLOR_BLUE).instabreak().sound(SoundType.LILY_PAD).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final DeferredBlock<AbyssPlantBlock> RAIN_REEDS = block("rain_reeds", AbyssPlantBlock::new, p -> plant(p, MapColor.COLOR_CYAN).sound(SoundType.WET_GRASS).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<AbyssPlantBlock> FROST_FERN = block("frost_fern", AbyssPlantBlock::new, p -> plant(p, MapColor.ICE).sound(SoundType.GLASS).offsetType(BlockBehaviour.OffsetType.XZ));
    /** Left by the cure for the eyes: while it is carried, none open (AbyssEyes). */
    public static final DeferredItem<Item> SEWN_LID = item("sewn_lid", p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    /** The bread from heaven: medicine for a curse already taken (AL, 23 December and 2 January). It feeds a little and can always be eaten; see AbyssEyes.ateManna. */
    public static final DeferredItem<Item> MANNA = item("manna", p -> p.stacksTo(16).food(new net.minecraft.world.food.FoodProperties(6, 3.6f, true)));
    public static final DeferredBlock<MannaBlock> MANNA_BLOCK = bare("manna", MannaBlock::new, p -> plant(p, MapColor.SNOW).sound(SoundType.POWDER_SNOW).noLootTable());

    // ---- Gevurah ----

    public static final DeferredBlock<Block> WRATHSTONE = stone("wrathstone", MapColor.COLOR_RED, 1.8f, SoundType.NETHER_BRICKS), POLISHED_WRATHSTONE = stone("polished_wrathstone", MapColor.COLOR_RED, 1.8f, SoundType.NETHER_BRICKS),
            WRATHSTONE_BRICKS = stone("wrathstone_bricks", MapColor.COLOR_RED, 1.8f, SoundType.NETHER_BRICKS);
    static {
        family("wrathstone", WRATHSTONE, true);
        family("wrathstone_brick", WRATHSTONE_BRICKS, true);
    }
    public static final DeferredBlock<Block> CHISELED_WRATHSTONE = stone("chiseled_wrathstone", MapColor.COLOR_RED, 1.8f, SoundType.NETHER_BRICKS);
    public static final DeferredBlock<RotatedPillarBlock> WRATHSTONE_PILLAR = pillar("wrathstone_pillar", MapColor.COLOR_RED, 1.8f, SoundType.NETHER_BRICKS);
    /** Wrathstone split by heat, and what it wears down to. */
    public static final DeferredBlock<Block> CRACKED_WRATHSTONE = stone("cracked_wrathstone", MapColor.COLOR_RED, 1.6f, SoundType.NETHER_BRICKS);
    public static final DeferredBlock<Block> WRATH_GRIT = block("wrath_grit", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_RED).strength(0.5f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> CINDERS = block("cinders", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.GRAVEL));
    /** The crust round lava. You can run across it; stand, and it burns. */
    public static final DeferredBlock<BrimstoneBlock> BRIMSTONE = block("brimstone", BrimstoneBlock::new, p -> p.mapColor(MapColor.CRIMSON_NYLIUM).strength(1.2f).requiresCorrectToolForDrops().sound(SoundType.BASALT));
    /** What a forge leaves. It digs fast and falls like gravel. */
    public static final DeferredBlock<ColoredFallingBlock> SLAG = block("slag", p -> new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xFF1B1817), p), p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.4f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<BladeBlock> BLADE = block("blade", p -> new BladeBlock(p, true), p -> p.mapColor(MapColor.METAL).strength(2f, 6f).requiresCorrectToolForDrops().sound(SoundType.IRON)),
            BLADE_GUARD = block("blade_guard", p -> new BladeBlock(p, false), p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).strength(2f, 6f).requiresCorrectToolForDrops().sound(SoundType.COPPER)),
            BLADE_GRIP = block("blade_grip", p -> new BladeBlock(p, false), p -> p.mapColor(MapColor.COLOR_BROWN).strength(1f, 3f).sound(SoundType.WOOD)),
            QUARTZ_BLADE = block("quartz_blade", p -> new BladeBlock(p, true), p -> p.mapColor(MapColor.METAL).strength(2.4f, 6f).requiresCorrectToolForDrops().sound(SoundType.IRON));
    /** A giant's sword where it stands. It's drawn whole from the one block that holds it, and these are what you touch. */
    public static final DeferredBlock<GreatSwordBlock> GREAT_BLADE = bare("great_blade", p -> new GreatSwordBlock(p, true), p -> greatSword(p).sound(SoundType.IRON)), GREAT_HILT = bare("great_hilt", p -> new GreatSwordBlock(p, false), p -> greatSword(p).sound(SoundType.COPPER));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreatSwordBlock.Root>> GREAT_SWORD = BLOCK_ENTITIES.register("great_sword", () -> new BlockEntityType<>(GreatSwordBlock.Root::new, GREAT_BLADE.get(), GREAT_HILT.get()));
    /** The swords of ordinary soldiers, thick as grass. */
    public static final DeferredBlock<SwordgrassBlock> SWORDGRASS = block("swordgrass", SwordgrassBlock::new, p -> p.mapColor(MapColor.METAL).instabreak().noCollision().noOcclusion().sound(SoundType.CHAIN).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));

    private static BlockBehaviour.Properties greatSword(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.METAL).strength(2f, 6f).requiresCorrectToolForDrops().noLootTable().noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false).pushReaction(PushReaction.IMMOVEABLE);
    }

    public static final DeferredBlock<RotatedPillarBlock> EMBERWOOD_LOG = log("emberwood_log", MapColor.COLOR_BLACK), STRIPPED_EMBERWOOD_LOG = log("stripped_emberwood_log", MapColor.COLOR_RED);
    public static final DeferredBlock<Block> EMBERWOOD_PLANKS = planks("emberwood", MapColor.COLOR_RED);
    /** No lid and no key: a spike. Never broken, only paid. */
    public static final DeferredBlock<BloodChestBlock> BLOOD_CHEST = block("blood_chest", BloodChestBlock::new, p -> p.mapColor(MapColor.COLOR_RED).strength(-1f, 3600000f).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.IRON));
    /** A keg with a match in it. See PetardBlock. */
    public static final DeferredBlock<PetardBlock> PETARD = block("petard", PetardBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(2f, 0f).noOcclusion().sound(SoundType.WOOD).pushReaction(PushReaction.IMMOVEABLE));
    /** The stone that springs the Maiden, and the two rows of holes her walls come up through. */
    public static final DeferredBlock<MaidenBlock> MAIDEN = block("maiden", MaidenBlock::new, p -> trap(p).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<Block> MAIDEN_HOLES = block("maiden_holes", Block::new, AbyssBlocks::trap);
    public static final DeferredBlock<CrucibleBlock> CRUCIBLE = block("crucible", CrucibleBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(5f, 12f).requiresCorrectToolForDrops().noLootTable().noOcclusion().sound(SoundType.ANVIL).pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredBlock<CrucibleBlock.Plate> CRUCIBLE_PLATE = block("crucible_plate", CrucibleBlock.Plate::new, AbyssBlocks::trap);
    public static final DeferredBlock<PouredLavaBlock> POURED_LAVA = bare("poured_lava", PouredLavaBlock::new, p -> p.mapColor(MapColor.COLOR_RED).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().replaceable().sound(SoundType.HONEY_BLOCK).pushReaction(PushReaction.POPPED));
    /** Empty, all of them. */
    public static final DeferredBlock<PilloryBlock> PILLORY = block("pillory", p -> new PilloryBlock(p, 16, 6, 0, 24), p -> p.mapColor(MapColor.COLOR_RED).strength(2f, 3f).noOcclusion().sound(SoundType.WOOD));
    public static final DeferredBlock<PilloryBlock> GIBBET_CAGE = block("gibbet_cage", p -> new PilloryBlock(p, 14, 14, 0, 24), p -> p.mapColor(MapColor.METAL).strength(4f, 6f).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.IRON));

    private static BlockBehaviour.Properties trap(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_RED).strength(1.8f, 7.2f).requiresCorrectToolForDrops().noLootTable().sound(SoundType.NETHER_BRICKS);
    }

    // ---- Tiferet ----

    public static final DeferredBlock<Block> GILT_MARBLE = stone("gilt_marble", MapColor.QUARTZ, 1.8f, SoundType.CALCITE);
    static { family("gilt_marble", GILT_MARBLE, false); }
    /** Two veins that look alike. Only one of them is worth having. */
    public static final DeferredBlock<Block> GILT_MARBLE_GOLD_ORE = stone("gilt_marble_gold_ore", MapColor.GOLD, 3f, SoundType.CALCITE), FOOLS_GOLD_ORE = stone("fools_gold_ore", MapColor.GOLD, 3f, SoundType.CALCITE);
    public static final DeferredItem<Item> FOOLS_GOLD = item("fools_gold", p -> p);
    /** Never in anyone's hands for longer than a duel, so it isn't in the creative tab. */
    public static final DeferredItem<PluckedBranch> PLUCKED_BRANCH = ITEMS.registerItem("plucked_branch", PluckedBranch::new, p -> p.stacksTo(1));
    /** The Doorkeeper's. It opens the door in one crypt, once. */
    public static final DeferredItem<Item> CRYPT_KEY = item("crypt_key", p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)
            .component(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(net.minecraft.network.chat.Component.translatable("item.darktorch.crypt_key.lore")))));
    public static final DeferredBlock<Block> SUN_MOSS = block("sun_moss", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).strength(0.4f).sound(SoundType.MOSS));
    /** What the cities are built of, named for the stone Jacob slept on. */
    public static final DeferredBlock<Block> BETHEL_STONE = stone("bethel_stone", MapColor.SAND, 1.8f, SoundType.STONE), POLISHED_BETHEL_STONE = stone("polished_bethel_stone", MapColor.SAND, 1.8f, SoundType.STONE),
            BETHEL_BRICKS = stone("bethel_bricks", MapColor.SAND, 1.8f, SoundType.STONE), CHISELED_BETHEL_STONE = stone("chiseled_bethel_stone", MapColor.SAND, 1.8f, SoundType.STONE),
            GILDED_TILES = stone("gilded_tiles", MapColor.TERRACOTTA_ORANGE, 1.6f, SoundType.COPPER);
    static {
        family("polished_bethel_stone", POLISHED_BETHEL_STONE, false);
        family("bethel_brick", BETHEL_BRICKS, true);
        family("gilded_tile", GILDED_TILES, false);
    }
    public static final DeferredBlock<RotatedPillarBlock> BETHEL_PILLAR = block("bethel_pillar", RotatedPillarBlock::new, p -> p.mapColor(MapColor.SAND).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<TransparentBlock> AMBER_GLASS = glass("amber_glass");
    /** The city's own treasures. What a player sets down again isn't the city's any more. */
    public static final DeferredBlock<CityBlock> GOLD_MOSAIC = block("gold_mosaic", CityBlock::new, p -> p.mapColor(MapColor.GOLD).strength(1.5f, 6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_TILES)),
            STREET_LAMP = block("street_lamp", CityBlock::new, p -> p.mapColor(MapColor.GOLD).strength(1.5f).lightLevel(s -> 15).sound(SoundType.LANTERN));
    public static final DeferredBlock<Block> DEAD_STREET_LAMP = block("dead_street_lamp", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.5f).sound(SoundType.LANTERN));
    public static final DeferredBlock<RotatedPillarBlock> HEARTWOOD_LOG = log("heartwood_log", MapColor.COLOR_BROWN), STRIPPED_HEARTWOOD_LOG = log("stripped_heartwood_log", MapColor.GOLD), DEAD_HEARTWOOD_LOG = log("dead_heartwood_log", MapColor.COLOR_BLACK);
    public static final DeferredBlock<Block> HEARTWOOD_PLANKS = planks("heartwood", MapColor.GOLD);
    public static final DeferredBlock<Block> HEARTWOOD_LEAVES = block("heartwood_leaves", Block::new, p -> p.mapColor(MapColor.GOLD).strength(0.2f).sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    /** The King of the Wood's tree, and what's under it when it's bare. */
    public static final DeferredBlock<GroveLeaves> GOLD_LEAVES = block("gold_leaves", GroveLeaves::new, p -> p.mapColor(MapColor.GOLD).strength(0.2f).sound(SoundType.AZALEA_LEAVES).noOcclusion().noLootTable().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredBlock<FallenLeaves> FALLEN_GOLD_LEAVES = block("fallen_gold_leaves", FallenLeaves::new, p -> p.mapColor(MapColor.GOLD).instabreak().sound(SoundType.LEAF_LITTER).noOcclusion().noLootTable().replaceable().pushReaction(PushReaction.POPPED));
    /** A real door, which matters in a country whose keeper comes in by them. */
    public static final DeferredBlock<net.minecraft.world.level.block.DoorBlock> HEARTWOOD_DOOR = block("heartwood_door", p -> new net.minecraft.world.level.block.DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType.OAK, p), p -> p.mapColor(MapColor.GOLD).strength(3f).noOcclusion().sound(SoundType.WOOD).pushReaction(PushReaction.POPPED));
    /** What runs in a living Heart, and what's left in a dead one. */
    public static final DeferredBlock<Block> HEART_GOLD = block("heart_gold", Block::new, p -> p.mapColor(MapColor.GOLD).strength(2f).sound(SoundType.SHROOMLIGHT)), DEAD_HEART_GOLD = block("dead_heart_gold", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(2f).sound(SoundType.SHROOMLIGHT));
    /** The way down runs inside these, and nobody cuts a way in. */
    public static final DeferredBlock<RotatedPillarBlock> SEALED_HEARTWOOD = bare("sealed_heartwood", RotatedPillarBlock::new, p -> p.mapColor(MapColor.COLOR_BROWN).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOD)),
            SEALED_DEAD_HEARTWOOD = bare("sealed_dead_heartwood", RotatedPillarBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOD));
    public static final DeferredBlock<Block> TEMPLE_VEIL = bare("temple_veil", Block::new, p -> p.mapColor(MapColor.SNOW).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOL)),
            CRYPT_DOOR = bare("crypt_door", CryptDoorBlock::new, p -> p.mapColor(MapColor.GOLD).strength(-1f, 3600000f).noLootTable().sound(SoundType.COPPER));
    public static final DeferredBlock<CryptDoorBlock.Lamp> TRIAL_LAMP = bare("trial_lamp", CryptDoorBlock.Lamp::new, p -> p.mapColor(MapColor.SAND).strength(-1f, 3600000f).noLootTable().lightLevel(s -> s.getValue(CryptDoorBlock.Lamp.LIT) ? 6 : 0).sound(SoundType.STONE));
    /** Light it, and the angels of its court step down to wrestle with you. */
    public static final DeferredBlock<BrazenBowlBlock> BRAZEN_BOWL = bare("brazen_bowl", BrazenBowlBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).strength(-1f, 3600000f).noLootTable().noOcclusion().lightLevel(s -> s.getValue(BrazenBowlBlock.LIT) ? 15 : 0).sound(SoundType.COPPER));
    /** "I will not let thee go": the wall round a court while its bowl burns. */
    public static final DeferredBlock<TransparentBlock> WRESTLING_LIGHT = bare("wrestling_light", TransparentBlock::new, p -> p.mapColor(MapColor.NONE).strength(-1f, 3600000f).noLootTable().noOcclusion().lightLevel(s -> 7)
            .isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false).sound(SoundType.AMETHYST));
    /** What the Younger puts across the hall, and what shuts the stair behind you. */
    public static final DeferredBlock<JudgmentLight> JUDGMENT_LIGHT = bare("judgment_light", JudgmentLight::new, p -> p.mapColor(MapColor.NONE).strength(-1f, 3600000f).noLootTable().noOcclusion().lightLevel(s -> 12)
            .isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false).sound(SoundType.AMETHYST));

    // ---- Netzach ----

    public static final DeferredBlock<Block> TRAVERTINE = stone("travertine", MapColor.GLOW_LICHEN, 1.6f, SoundType.STONE), POLISHED_TRAVERTINE = stone("polished_travertine", MapColor.GLOW_LICHEN, 1.6f, SoundType.STONE),
            TRAVERTINE_BRICKS = stone("travertine_bricks", MapColor.GLOW_LICHEN, 1.6f, SoundType.STONE), CHISELED_TRAVERTINE = stone("chiseled_travertine", MapColor.GLOW_LICHEN, 1.6f, SoundType.STONE);
    static {
        family("travertine", TRAVERTINE, true);
        family("polished_travertine", POLISHED_TRAVERTINE, false);
        family("travertine_brick", TRAVERTINE_BRICKS, true);
    }
    public static final DeferredBlock<RotatedPillarBlock> TRAVERTINE_PILLAR = pillar("travertine_pillar", MapColor.GLOW_LICHEN, 1.6f, SoundType.STONE);
    public static final DeferredBlock<Block> TRAVERTINE_COPPER_ORE = stone("travertine_copper_ore", MapColor.GLOW_LICHEN, 3f, SoundType.STONE), TRAVERTINE_EMERALD_ORE = stone("travertine_emerald_ore", MapColor.GLOW_LICHEN, 3f, SoundType.STONE);
    public static final DeferredBlock<Block> DRY_MOSS = block("dry_moss", Block::new, p -> p.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.3f).sound(SoundType.MOSS)),
            WITHERED_SOIL = block("withered_soil", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_GRAY).strength(0.5f).sound(SoundType.ROOTED_DIRT));
    /** A clipped hedge a very long time after anyone clipped it. */
    public static final DeferredBlock<Block> BRAMBLE_HEDGE = block("bramble_hedge", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(0.8f).sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, q) -> false));
    /** Hangs off everything here, and holds anyone who takes hold of it. */
    public static final DeferredBlock<DeadVineBlock> DEAD_VINE = block("dead_vine", DeadVineBlock::new, p -> plant(p, MapColor.TERRACOTTA_GREEN).sound(SoundType.VINE));
    public static final DeferredBlock<AbyssPlantBlock> BRIAR = block("briar", AbyssPlantBlock::new, p -> plant(p, MapColor.TERRACOTTA_GREEN).sound(SoundType.SWEET_BERRY_BUSH).offsetType(BlockBehaviour.OffsetType.XZ)),
            DEAD_ROSE = block("dead_rose", AbyssPlantBlock::new, p -> plant(p, MapColor.TERRACOTTA_GREEN).sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<RotatedPillarBlock> LAURELWOOD_LOG = log("laurelwood_log", MapColor.TERRACOTTA_GREEN), STRIPPED_LAURELWOOD_LOG = log("stripped_laurelwood_log", MapColor.GLOW_LICHEN);
    public static final DeferredBlock<Block> LAURELWOOD_PLANKS = planks("laurelwood", MapColor.GLOW_LICHEN);
    /** The Hydra's Mire: the mud, which takes your ankles and no more, and what the trunk is made of. */
    public static final DeferredBlock<HydraFleshBlock> HYDRA_FLESH = block("hydra_flesh", HydraFleshBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(-1, 3600000).noOcclusion().noLootTable().sound(SoundType.HONEY_BLOCK).isValidSpawn((s, l, q, t) -> false).isSuffocating((s, l, q) -> false));
    public static final DeferredBlock<net.minecraft.world.level.block.MudBlock> MIRE_MUD = block("mire_mud", net.minecraft.world.level.block.MudBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_BLACK).strength(0.6f).sound(SoundType.MUD).isValidSpawn((s, l, q, t) -> true).isSuffocating((s, l, q) -> true));
    public static final DeferredBlock<RotatedPillarBlock> THORNWOOD = log("thornwood", MapColor.TERRACOTTA_BROWN);
    public static final DeferredBlock<HydrasHeadBlock> HYDRAS_HEAD = block("hydras_head", HydrasHeadBlock::new, p -> p.mapColor(MapColor.WARPED_NYLIUM).strength(1.5f, 6f).noOcclusion().sound(SoundType.COPPER));
    /** "And it came to pass, that if a serpent had bitten any man, when he beheld the serpent of brass, he lived." */
    public static final DeferredBlock<BronzeSerpentBlock> BRONZE_SERPENT = block("bronze_serpent", BronzeSerpentBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_ORANGE).strength(2f, 6f).requiresCorrectToolForDrops().noOcclusion().sound(SoundType.COPPER));
    /** The Queen's fruit, on her one tree. She gives it; nobody picks it. */
    public static final DeferredBlock<Block> HANGING_POMEGRANATE = bare("hanging_pomegranate", Block::new, p -> p.mapColor(MapColor.COLOR_RED).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().sound(SoundType.AZALEA_LEAVES));
    public static final DeferredItem<PomegranateItem> POMEGRANATE = ITEMS.registerItem("pomegranate", PomegranateItem::new, p -> p.stacksTo(16).food(new net.minecraft.world.food.FoodProperties(20, 12, true)));
    static { TAB_ORDER.add(POMEGRANATE); }
    /** Comes up where a body was finished, and doesn't last. */
    public static final DeferredBlock<Vintage.Green> BRIEF_GREEN = bare("brief_green", Vintage.Green::new, p -> p.mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().noLootTable().sound(SoundType.GRASS));
    /** Between the islands of Netzach. */
    public static final DeferredBlock<StrungWebBlock> STRUNG_WEB = block("strung_web", StrungWebBlock::new, p -> p.mapColor(MapColor.NONE).strength(0.4f).noCollision().noOcclusion().noLootTable().sound(SoundType.COBWEB).lightLevel(s -> s.getValue(StrungWebBlock.FIRE) > 0 ? 10 : 0).isSuffocating((s, l, q) -> false));
    public static final DeferredBlock<Vintage.Mat> VINE_MAT = block("vine_mat", Vintage.Mat::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(0.5f).sound(SoundType.VINE).noOcclusion().isSuffocating((s, l, q) -> false));
    public static final DeferredBlock<Vintage.Press> WINE_PRESS = block("wine_press", Vintage.Press::new, p -> p.mapColor(MapColor.GLOW_LICHEN).strength(2f, 3f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<Vintage.Vat> WINE_VAT = block("wine_vat", Vintage.Vat::new, p -> p.mapColor(MapColor.GLOW_LICHEN).strength(2f, 3f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<Item> GRAPES = ITEMS.registerItem("grapes", Item::new, p -> p.food(new net.minecraft.world.food.FoodProperties(3, 1.2f, false)));
    public static final DeferredItem<Item> MUST = ITEMS.registerItem("must", Item::new, p -> p.stacksTo(16).craftRemainder(net.minecraft.world.item.Items.GLASS_BOTTLE).food(new net.minecraft.world.food.FoodProperties(4, 1.6f, false), net.minecraft.world.item.component.Consumables.DEFAULT_DRINK).usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE));
    public static final DeferredItem<Vintage.Wine> WINE = ITEMS.registerItem("wine", Vintage.Wine::new, p -> p.stacksTo(16).craftRemainder(net.minecraft.world.item.Items.GLASS_BOTTLE).component(net.minecraft.core.component.DataComponents.CONSUMABLE, net.minecraft.world.item.component.Consumables.DEFAULT_DRINK).usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE));
    static { TAB_ORDER.addAll(java.util.List.of(GRAPES, MUST, WINE)); }
    public static final DeferredItem<ScratchedPinion> SCRATCHED_PINION = ITEMS.registerItem("scratched_pinion", ScratchedPinion::new, p -> p.stacksTo(1));
    static { TAB_ORDER.add(SCRATCHED_PINION); }

    // ---- Yesod ----

    public static final DeferredBlock<Block> VIOLET_ROCK = stone("violet_rock", MapColor.COLOR_PURPLE, 1.8f, SoundType.DEEPSLATE), POLISHED_VIOLET_ROCK = stone("polished_violet_rock", MapColor.COLOR_PURPLE, 1.8f, SoundType.DEEPSLATE),
            VIOLET_BRICKS = stone("violet_bricks", MapColor.COLOR_PURPLE, 1.8f, SoundType.DEEPSLATE_BRICKS), CRESCENT_VIOLET_ROCK = block("crescent_violet_rock", MoonMarkBlock::new, p -> p.mapColor(MapColor.COLOR_PURPLE).strength(1.8f, 7.2f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    static {
        family("violet_rock", VIOLET_ROCK, true);
        family("polished_violet_rock", POLISHED_VIOLET_ROCK, false);
        family("violet_brick", VIOLET_BRICKS, true);
    }
    /** The bottom of the lowland, which nobody digs through: the ways down are the Wells. */
    public static final DeferredBlock<Block> SEALED_VIOLET_ROCK = bare("sealed_violet_rock", Block::new, p -> p.mapColor(MapColor.COLOR_PURPLE).strength(-1f, 3600000f).noLootTable().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> VIOLET_SILT = block("violet_silt", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_PURPLE).strength(0.5f).sound(SoundType.MUD)),
            MOON_SALT = block("moon_salt", Block::new, p -> p.mapColor(MapColor.SNOW).strength(0.6f).sound(SoundType.CALCITE));
    /** The Moon's two stones. See MoonBlock. */
    public static final DeferredBlock<MoonBlock.Bright> MOONSTONE = block("moonstone", MoonBlock.Bright::new, p -> p.mapColor(MapColor.SNOW).strength(2f, 6f).requiresCorrectToolForDrops().sound(SoundType.CALCITE));
    public static final DeferredBlock<MoonBlock.Dark> SHADOWSTONE = block("shadowstone", MoonBlock.Dark::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(2f, 6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_TILES));
    public static final DeferredBlock<Block> MOONSTONE_LAPIS_ORE = stone("moonstone_lapis_ore", MapColor.SNOW, 3f, SoundType.CALCITE), MOONSTONE_DIAMOND_ORE = stone("moonstone_diamond_ore", MapColor.SNOW, 3f, SoundType.CALCITE);
    public static final DeferredBlock<Block> WHITEWASH = stone("whitewash", MapColor.SNOW, 1.2f, SoundType.TUFF);
    static { family("whitewash", WHITEWASH, false); }
    /** What the two gates of dreams are made of. */
    public static final DeferredBlock<RotatedPillarBlock> HORN = log("horn", MapColor.TERRACOTTA_BROWN), IVORY = log("ivory", MapColor.QUARTZ);
    public static final DeferredBlock<AbyssPlantBlock> MOON_WHEAT = block("moon_wheat", AbyssPlantBlock::new, p -> plant(p, MapColor.SNOW).sound(SoundType.CROP).offsetType(BlockBehaviour.OffsetType.XZ));
    /** Every camp has one. It shows the Moon as it is, and which way it's going. */
    public static final DeferredBlock<MoonDialBlock> MOON_DIAL = block("moon_dial", MoonDialBlock::new, p -> p.mapColor(MapColor.COLOR_PURPLE).strength(1.8f, 6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).noOcclusion());
    public static final DeferredBlock<DreamCotBlock> DREAM_COT = block("dream_cot", DreamCotBlock::new, p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.8f).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredBlock<HermitShellBlock> HERMIT_CRAB_SHELL = block("hermit_crab_shell", HermitShellBlock::new, p -> p.mapColor(MapColor.COLOR_PURPLE).strength(1.8f, 6f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<DewLanternBlock> DEW_LANTERN = block("dew_lantern", DewLanternBlock::new, p -> p.mapColor(MapColor.METAL).strength(1f).sound(SoundType.LANTERN).noOcclusion().lightLevel(s -> s.getValue(DewLanternBlock.LIT) ? 14 : 0));
    /** Scraped off moonstone with a bottle, while the Moon is full or near it. */
    public static final DeferredItem<Item> MOONDEW = item("moondew", p -> p.stacksTo(16));
    /** What the girl in the wheat gives against six obols, and what she gives at the end. */
    public static final DeferredItem<Lashes.Apron> APRON = ITEMS.registerItem("country_apron", Lashes.Apron::new, p -> p.stacksTo(1));
    public static final DeferredItem<Item> DULCINEAS_FAVOUR = item("dulcineas_favour", p -> p.stacksTo(1).fireResistant());
    static { addToTab(APRON); }

    // ---- Hod ----

    public static final DeferredBlock<Block> HALLWOOD_PLANKS = planks("hallwood", MapColor.TERRACOTTA_BROWN);
    public static final DeferredBlock<RotatedPillarBlock> HALLWOOD_POST = log("hallwood_post", MapColor.TERRACOTTA_BROWN);
    public static final DeferredBlock<Block> HALL_PLASTER = stone("hall_plaster", MapColor.SAND, 1.5f, SoundType.CALCITE), HALL_WAINSCOT = fitting("hall_wainscot", MapColor.TERRACOTTA_BROWN), HALL_CEILING = fitting("hall_ceiling", MapColor.TERRACOTTA_BROWN),
            HALL_PARQUET = fitting("hall_parquet", MapColor.TERRACOTTA_ORANGE), HALL_FLAGSTONE = stone("hall_flagstone", MapColor.TERRACOTTA_RED, 1.5f, SoundType.PACKED_MUD);
    /** What the archive is kept in. */
    public static final DeferredBlock<Block> ARCHIVE_SHELF = fitting("archive_shelf", MapColor.TERRACOTTA_BROWN), ARCHIVE_SHELF_WORN = fitting("archive_shelf_worn", MapColor.TERRACOTTA_BROWN), ARCHIVE_SHELF_EMPTY = fitting("archive_shelf_empty", MapColor.TERRACOTTA_BROWN),
            CARD_DRAWERS = fitting("card_drawers", MapColor.TERRACOTTA_YELLOW), PIGEONHOLES = fitting("pigeonholes", MapColor.TERRACOTTA_BROWN), SCROLL_NICHES = stone("scroll_niches", MapColor.TERRACOTTA_ORANGE, 1.5f, SoundType.PACKED_MUD),
            CHARRED_HALLWOOD = fitting("charred_hallwood", MapColor.COLOR_BLACK), CHARRED_SHELF = fitting("charred_shelf", MapColor.COLOR_BLACK);
    /** These shine to look at. What light a room has is the room's own: see AbyssLight. */
    public static final DeferredBlock<Block> HALL_LAMP = stone("hall_lamp", MapColor.GOLD, 0.6f, SoundType.COPPER_BULB), DULL_HALL_LAMP = stone("dull_hall_lamp", MapColor.TERRACOTTA_YELLOW, 0.6f, SoundType.COPPER_BULB);
    public static final DeferredBlock<ReadingLampBlock> READING_LAMP = block("reading_lamp", ReadingLampBlock::new, p -> p.mapColor(MapColor.GOLD).strength(0.4f).noOcclusion().sound(SoundType.LANTERN));
    public static final DeferredBlock<RotatedPillarBlock> HALL_BRASS = block("hall_brass", BrassTubeBlock::new, p -> p.mapColor(MapColor.GOLD).strength(1.5f, 6f).noOcclusion().requiresCorrectToolForDrops().sound(SoundType.COPPER));
    public static final DeferredBlock<FenceBlock> HALL_BRASS_RAIL = block("hall_brass_rail", FenceBlock::new, p -> p.mapColor(MapColor.GOLD).strength(1.5f, 6f).noOcclusion().requiresCorrectToolForDrops().sound(SoundType.COPPER));
    public static final DeferredBlock<Block> LEAD_SHEET = stone("lead_sheet", MapColor.COLOR_GRAY, 3f, SoundType.NETHERITE_BLOCK), LEAD_DOOR_LEAF = stone("lead_door_leaf", MapColor.COLOR_GRAY, 3f, SoundType.NETHERITE_BLOCK);
    /** A vault: walls that take minutes to dig, and a door that a slip opens. */
    public static final DeferredBlock<VaultDoorBlock.Lead> VAULT_LEAD = block("vault_lead", VaultDoorBlock.Lead::new, AbyssBlocks::vault);
    public static final DeferredBlock<VaultDoorBlock> VAULT_DOOR = block("vault_door", VaultDoorBlock::new, AbyssBlocks::vault);
    public static final DeferredItem<Item> VAULT_SLIP = item("vault_slip", p -> p.stacksTo(16).component(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(List.of(net.minecraft.network.chat.Component.translatable("item.darktorch.vault_slip.lore")))));

    private static BlockBehaviour.Properties vault(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(50f, 1200f).requiresCorrectToolForDrops().noLootTable().sound(SoundType.NETHERITE_BLOCK).pushReaction(PushReaction.IMMOVEABLE);
    }

    public static final DeferredBlock<YourBook> YOUR_BOOK = block("your_book", YourBook::new, p -> p.mapColor(MapColor.WOOD).strength(-1f, 3600000f).noLootTable().noOcclusion().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.WOOD));
    public static final DeferredBlock<ShelfmarkBlock> SHELFMARK = block("shelfmark", ShelfmarkBlock::new, p -> p.mapColor(MapColor.GOLD).instabreak().noCollision().noOcclusion().sound(SoundType.COPPER));
    public static final DeferredBlock<net.minecraft.world.level.block.CarpetBlock> LOOSE_PAPER = block("loose_paper", net.minecraft.world.level.block.CarpetBlock::new, p -> p.mapColor(MapColor.SNOW).instabreak().noCollision().noOcclusion().replaceable().sound(SoundType.LEAF_LITTER));

    /** What Hod's skeletons open letters with. */
    public static final DeferredItem<Item> LETTER_KNIFE = ITEMS.registerItem("letter_knife", Item::new, p -> p.sword(net.minecraft.world.item.ToolMaterial.COPPER, 2, -1.8f));
    static { addToTab(LETTER_KNIFE); }

    // ---- Malkuth ----

    public static final DeferredBlock<Block> KINGDOMSTONE = stone("kingdomstone", MapColor.TERRACOTTA_BROWN, 2f, SoundType.DEEPSLATE), POLISHED_KINGDOMSTONE = stone("polished_kingdomstone", MapColor.TERRACOTTA_BROWN, 2f, SoundType.POLISHED_DEEPSLATE),
            KINGDOMSTONE_BRICKS = stone("kingdomstone_bricks", MapColor.TERRACOTTA_BROWN, 2f, SoundType.DEEPSLATE_BRICKS), CRACKED_KINGDOMSTONE_BRICKS = stone("cracked_kingdomstone_bricks", MapColor.TERRACOTTA_BROWN, 2f, SoundType.DEEPSLATE_BRICKS),
            CHISELED_KINGDOMSTONE = stone("chiseled_kingdomstone", MapColor.TERRACOTTA_BROWN, 2f, SoundType.DEEPSLATE);
    static {
        family("kingdomstone", KINGDOMSTONE, true);
        family("polished_kingdomstone", POLISHED_KINGDOMSTONE, false);
        family("kingdomstone_brick", KINGDOMSTONE_BRICKS, true);
    }
    /** The bottom of everything. */
    public static final DeferredBlock<Block> SEALED_KINGDOMSTONE = bare("sealed_kingdomstone", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_BROWN).strength(-1f, 3600000f).noLootTable().sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> KINGDOMSTONE_IRON_ORE = stone("kingdomstone_iron_ore", MapColor.TERRACOTTA_BROWN, 3f, SoundType.DEEPSLATE), KINGDOMSTONE_GOLD_ORE = stone("kingdomstone_gold_ore", MapColor.TERRACOTTA_BROWN, 3f, SoundType.DEEPSLATE),
            KINGDOMSTONE_DIAMOND_ORE = stone("kingdomstone_diamond_ore", MapColor.TERRACOTTA_BROWN, 3f, SoundType.DEEPSLATE);
    /** The ground of the four quarters. */
    public static final DeferredBlock<Block> BLACK_EARTH = block("black_earth", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.6f).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<ColoredFallingBlock> RUSSET_SAND = block("russet_sand", p -> new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xFF8A4527), p), p -> p.mapColor(MapColor.COLOR_ORANGE).strength(0.5f).sound(SoundType.SAND));
    public static final DeferredBlock<Block> RUSSET_ROCK = stone("russet_rock", MapColor.COLOR_ORANGE, 1.2f, SoundType.NETHER_BRICKS), CITRINE_ROCK = stone("citrine_rock", MapColor.COLOR_YELLOW, 1.5f, SoundType.CALCITE);
    public static final DeferredBlock<Block> FEN_MUD = block("fen_mud", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(0.5f).sound(SoundType.MUD)), FEN_MOSS = block("fen_moss", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(0.5f).sound(SoundType.MOSS)),
            CITRINE_TURF = block("citrine_turf", Block::new, p -> p.mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(SoundType.GRASS));
    public static final DeferredBlock<PitchBlock> PITCH = block("pitch", p -> new PitchBlock(false, p), p -> p.mapColor(MapColor.COLOR_BLACK).strength(100f).noLootTable().sound(SoundType.HONEY_BLOCK)),
            BURNING_PITCH = block("burning_pitch", p -> new PitchBlock(true, p), p -> p.mapColor(MapColor.FIRE).strength(100f).noLootTable().sound(SoundType.HONEY_BLOCK).lightLevel(s -> 11));
    public static final DeferredBlock<RotatedPillarBlock> OLIVE_LOG = log("olive_log", MapColor.TERRACOTTA_GREEN);
    public static final DeferredBlock<Block> OLIVE_PLANKS = planks("olive", MapColor.TERRACOTTA_GREEN);
    public static final DeferredBlock<Block> OLIVE_LEAVES = block("olive_leaves", Block::new, p -> p.mapColor(MapColor.TERRACOTTA_GREEN).strength(0.2f).sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredBlock<AbyssPlantBlock> EDOM_THORN = weed("edom_thorn", MapColor.TERRACOTTA_BROWN), EDOM_NETTLE = weed("edom_nettle", MapColor.TERRACOTTA_GREEN), FEN_REEDS = weed("fen_reeds", MapColor.TERRACOTTA_GREEN),
            CITRINE_GRASS = weed("citrine_grass", MapColor.COLOR_YELLOW), RUSSET_BONE_GRASS = weed("russet_bone_grass", MapColor.COLOR_ORANGE);
    /** The camps are fire temples. Their fire is the one thing here that the dark can't touch. */
    public static final DeferredBlock<Block> FIRE_TEMPLE_BRICK = stone("fire_temple_brick", MapColor.TERRACOTTA_ORANGE, 2f, SoundType.MUD_BRICKS), FIRE_TEMPLE_PLASTER = stone("fire_temple_plaster", MapColor.TERRACOTTA_WHITE, 2f, SoundType.TUFF),
            FIRE_TEMPLE_PLASTER_SOOTY = stone("fire_temple_plaster_sooty", MapColor.TERRACOTTA_BROWN, 2f, SoundType.TUFF);
    static { family("fire_temple_brick", FIRE_TEMPLE_BRICK, true); }
    public static final DeferredBlock<Block> FIRE_BOWL = block("fire_bowl", Block::new, p -> p.mapColor(MapColor.FIRE).strength(-1f, 3600000f).noLootTable().noOcclusion().sound(SoundType.DEEPSLATE).lightLevel(s -> 15));
    /** An altar, with the empty throne on one side of it and the shut door on the other. None of it can be broken. */
    public static final DeferredBlock<Block> OFFERING_STONE = lasting("offering_stone", MapColor.TERRACOTTA_BROWN), CLEAN_MARBLE = lasting("clean_marble", MapColor.SNOW), CLEAN_MARBLE_TRIM = lasting("clean_marble_trim", MapColor.SNOW),
            SHUT_DOOR_FRAME = lasting("shut_door_frame", MapColor.COLOR_BLACK);
    public static final DeferredBlock<ShutDoorBlock> SHUT_DOOR_LEAF = block("shut_door_leaf", ShutDoorBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().noOcclusion().dynamicShape().sound(SoundType.DEEPSLATE));
    /** What a torch is when the dark has put it out. */
    public static final DeferredBlock<AbyssPlantBlock> SPENT_TORCH = bare("spent_torch", AbyssPlantBlock::new, p -> plant(p, MapColor.COLOR_BLACK).sound(SoundType.WOOD));
    /** Any light that's out for a few seconds. */
    public static final DeferredBlock<SnuffedBlock> SNUFFED = bare("snuffed", SnuffedBlock::new, p -> p.mapColor(MapColor.NONE).strength(0.3f).noLootTable().noOcclusion().dynamicShape().pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.WOOD).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SnuffedBlock.Out>> SNUFFED_ENTITY = BLOCK_ENTITIES.register("snuffed", () -> new BlockEntityType<>(SnuffedBlock.Out::new, SNUFFED.get()));
    public static final DeferredBlock<CarriedLightBlock> CARRIED_LIGHT = bare("carried_light", CarriedLightBlock::new, p -> p.mapColor(MapColor.NONE).strength(-1f, 0f).noLootTable().noCollision().noOcclusion().replaceable().air().pushReaction(PushReaction.POPPED).lightLevel(s -> s.getValue(CarriedLightBlock.FAINT) ? 3 : 14));

    /** A light that won't be there long, and what a Pitch creeper leaves on the ground. */
    public static final DeferredBlock<darktorch.abyss.kin.PassingLightBlock> PASSING_LIGHT = bare("passing_light", darktorch.abyss.kin.PassingLightBlock::new, p -> p.mapColor(MapColor.NONE).strength(-1f, 0f).noLootTable().noCollision().noOcclusion().replaceable().air().pushReaction(PushReaction.POPPED).lightLevel(s -> 11));
    public static final DeferredBlock<darktorch.abyss.kin.SpiltPitchBlock> SPILT_PITCH = bare("spilt_pitch", darktorch.abyss.kin.SpiltPitchBlock::new, p -> p.mapColor(MapColor.FIRE).instabreak().noLootTable().noCollision().noOcclusion().replaceable().pushReaction(PushReaction.POPPED).sound(SoundType.HONEY_BLOCK).lightLevel(s -> 12));

    // ---- Paradise ----

    public static final DeferredBlock<Paradise.SoilBlock> GARDEN_LOAM = block("garden_loam", Paradise.SoilBlock::new, p -> p.mapColor(MapColor.DIRT).strength(0.5f).sound(SoundType.ROOTED_DIRT).randomTicks()),
            GARDEN_TURF = block("garden_turf", Paradise.SoilBlock::new, p -> p.mapColor(MapColor.GRASS).strength(0.6f).sound(SoundType.GRASS).randomTicks());
    public static final DeferredBlock<Block> GOLD_SAND = block("gold_sand", Block::new, p -> p.mapColor(MapColor.GOLD).strength(0.5f).sound(SoundType.SAND));
    public static final DeferredBlock<Paradise.ClearMarbleBlock> CLEAR_MARBLE = block("clear_marble", Paradise.ClearMarbleBlock::new, p -> p.mapColor(MapColor.WATER).strength(1.8f, 7.2f).friction(0.92f).noOcclusion().requiresCorrectToolForDrops().sound(SoundType.CALCITE));
    public static final DeferredBlock<Paradise.ShootBlock> FIRST_SHOOT = block("first_shoot", Paradise.ShootBlock::new, p -> plant(p, MapColor.PLANT).sound(SoundType.CHERRY_SAPLING));
    public static final DeferredBlock<Paradise.FruitBlock> GARDEN_FRUIT = bare("garden_fruit", Paradise.FruitBlock::new, p -> p.mapColor(MapColor.COLOR_RED).instabreak().noCollision().noOcclusion().noLootTable().pushReaction(PushReaction.POPPED).sound(SoundType.CAVE_VINES));
    public static final DeferredBlock<Paradise.HoneyBlock> GARDEN_HIVE = block("garden_hive", Paradise.HoneyBlock::new, p -> p.mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(SoundType.WOOD));
    /** What wells up at the bottom of the spring, and what fills the door from inside. */
    public static final DeferredBlock<Block> SPRING_EYE = lit("spring_eye");
    public static final DeferredBlock<Paradise.LightBlock> GARDEN_LIGHT = bare("garden_light", Paradise.LightBlock::new, p -> p.mapColor(MapColor.SNOW).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().sound(SoundType.AMETHYST).lightLevel(s -> 15));

    private static DeferredBlock<Block> lit(String name) {
        return block(name, Block::new, p -> p.mapColor(MapColor.SNOW).strength(-1f, 3600000f).noLootTable().sound(SoundType.AMETHYST).lightLevel(s -> 15));
    }

    // ---- The veil, and camps ----

    /** Bark that can be climbed, where a trunk passes through a veil. Never mined, by anyone. */
    public static final DeferredBlock<RotatedPillarBlock> VEILBARK = block("veilbark", RotatedPillarBlock::new, p -> p.mapColor(MapColor.TERRACOTTA_WHITE).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOD));
    // What the Tree is on each floor (tools/draw_tree.py). Every other floor's bark is the log of its own wood, further up.
    public static final DeferredBlock<RotatedPillarBlock> CARVED_HEARTWOOD = log("carved_heartwood", MapColor.WOOD), OVERGROWN_LAURELWOOD = log("overgrown_laurelwood", MapColor.PLANT), HALLWOOD_BARK = log("hallwood_bark", MapColor.TERRACOTTA_BROWN),
            TIDEWOOD = log("tidewood", MapColor.TERRACOTTA_LIGHT_BLUE), LINED_TIDEWOOD = log("lined_tidewood", MapColor.TERRACOTTA_LIGHT_BLUE), BARNACLED_TIDEWOOD = log("barnacled_tidewood", MapColor.TERRACOTTA_LIGHT_BLUE);
    public static final DeferredBlock<PitchRootBlock> PITCH_ROOT = block("pitch_root", PitchRootBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().sound(SoundType.WOOD));
    public static final DeferredBlock<TwigBlock> SPLINTERED_CROWNWOOD = twig("splintered_crownwood", MapColor.TERRACOTTA_WHITE, 0), STAR_TWIG = twig("star_twig", MapColor.METAL, 6), EMBER_TWIG = twig("ember_twig", MapColor.COLOR_ORANGE, 7),
            CORAL_TWIG = twig("coral_twig", MapColor.SNOW, 0);
    /** What Yesod's wells have for a floor: nobody can break it, and it can't be seen to be there. */
    public static final DeferredBlock<Block> WELL_DARK = block("well_dark", Block::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1, 3600000).noLootTable().sound(SoundType.WOOL));
    public static final DeferredBlock<HangingBlock> WELL_ROPE = block("well_rope", HangingBlock::new, p -> plant(p, MapColor.WOOD).sound(SoundType.WOOL));
    public static final DeferredBlock<HangingBlock> GRAVE_CLOTH = block("grave_cloth", HangingBlock::new, p -> plant(p, MapColor.WOOL).sound(SoundType.WOOL)), ROOT_HAIR = block("root_hair", HangingBlock::new, p -> plant(p, MapColor.COLOR_BROWN).sound(SoundType.HANGING_ROOTS));
    public static final DeferredBlock<StrandsBlock> MISTLETOE = block("mistletoe", Mistletoe::new, p -> plant(p, MapColor.PLANT).sound(SoundType.AZALEA_LEAVES));
    public static final DeferredBlock<Block> MERCY_LEAVES = leaves("mercy_leaves"), LAUREL_LEAVES = leaves("laurel_leaves");
    public static final DeferredBlock<BoughNestBlock> BOUGH_NEST = block("bough_nest", BoughNestBlock::new, p -> p.mapColor(MapColor.COLOR_YELLOW).strength(0.6f).randomTicks().noOcclusion().sound(SoundType.CORAL_BLOCK));
    public static final DeferredBlock<LampFungusBlock> LAMP_FUNGUS = block("lamp_fungus", LampFungusBlock::new, p -> plant(p, MapColor.TERRACOTTA_BROWN).lightLevel(s -> 11).sound(SoundType.FUNGUS));
    /** Fruit under a bough of Netzach: picked, eaten, or hung up again. */
    public static final DeferredBlock<StrandsBlock> BOUGH_FRUIT = bare("bough_fruit", Mistletoe::new, p -> plant(p, MapColor.COLOR_MAGENTA).sound(SoundType.SWEET_BERRY_BUSH));
    static { TAB_ORDER.add(ITEMS.registerItem("bough_fruit", p -> new BlockItem(BOUGH_FRUIT.get(), p), () -> new Item.Properties().useBlockDescriptionPrefix().food(new net.minecraft.world.food.FoodProperties(5, 6f, false)))); }

    /** The one lamp in the Abyss that truly shines, and keeps monsters from appearing near it. Never broken or moved. */
    public static final DeferredBlock<VigilLampBlock> VIGIL_LAMP = block("vigil_lamp", VigilLampBlock::new, p -> p.mapColor(MapColor.GOLD).strength(-1f, 3600000f).noLootTable().noOcclusion().lightLevel(s -> 15)
            .pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.LANTERN));

    // ---- The way in ----

    /** An Angel Core set in the middle of a ring, and what the ring opens on. Neither is an item. */
    public static final DeferredBlock<GateBlock.SetCore> SET_CORE = bare("set_angel_core", GateBlock.SetCore::new, p -> p.mapColor(MapColor.GOLD).strength(0.5f).noOcclusion().lightLevel(s -> 9).pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.AMETHYST));
    public static final DeferredBlock<GateBlock> GATE = bare("abyss_gate", GateBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().noCollision().noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GateBlock.Opening>> GATE_ENTITY = BLOCK_ENTITIES.register("abyss_gate", () -> new BlockEntityType<>(GateBlock.Opening::new, GATE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MournerBlock.Watcher>> MOURNER_ENTITY = BLOCK_ENTITIES.register("mourner", () -> new BlockEntityType<>(MournerBlock.Watcher::new, MOURNER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WheelEyeBlock.Eye>> WHEEL_EYE_ENTITY = BLOCK_ENTITIES.register("wheel_eye",
            () -> new BlockEntityType<>(WheelEyeBlock.Eye::new, WHEEL_EYE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChashmalNodeBlock.Node>> CHASHMAL_NODE_ENTITY = BLOCK_ENTITIES.register("chashmal_node", () -> new BlockEntityType<>(ChashmalNodeBlock.Node::new, CHASHMAL_NODE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LotusHeartBlock.Heart>> LOTUS_HEART_ENTITY = BLOCK_ENTITIES.register("lotus_heart", () -> new BlockEntityType<>(LotusHeartBlock.Heart::new, LOTUS_HEART.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PetardBlock.Keg>> PETARD_ENTITY = BLOCK_ENTITIES.register("petard", () -> new BlockEntityType<>(PetardBlock.Keg::new, PETARD.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MaidenBlock.Jaws>> MAIDEN_ENTITY = BLOCK_ENTITIES.register("maiden", () -> new BlockEntityType<>(MaidenBlock.Jaws::new, MAIDEN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlock.Pot>> CRUCIBLE_ENTITY = BLOCK_ENTITIES.register("crucible", () -> new BlockEntityType<>(CrucibleBlock.Pot::new, CRUCIBLE.get()));
    /** Each floor's chest, by its number, in the wood that grows there. The last one is for the Kingdom and whatever is under it. */
    private static final List<DeferredBlock<FloorChestBlock>> FLOOR_CHESTS = List.of(chest("crownwood", MapColor.SAND), chest("starwood", MapColor.STONE), chest("ebonwood", MapColor.COLOR_BLACK), chest("plain", MapColor.COLOR_GRAY),
            chest("mercywood", MapColor.COLOR_LIGHT_BLUE), chest("emberwood", MapColor.COLOR_RED), chest("heartwood", MapColor.GOLD), chest("laurelwood", MapColor.TERRACOTTA_GREEN), chest("hallwood", MapColor.COLOR_BROWN),
            chest("tidewood", MapColor.COLOR_LIGHT_GRAY), chest("olive", MapColor.WOOD));
    /** Da'at's chest that isn't there is one of these too, so that nothing tells it from the ones that are. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloorChestBlock.Entity>> FLOOR_CHEST_ENTITY = BLOCK_ENTITIES.register("floor_chest", () -> new BlockEntityType<>(FloorChestBlock.Entity::new,
            java.util.stream.Stream.concat(java.util.stream.Stream.of(DOUBT_CHEST), FLOOR_CHESTS.stream()).map(DeferredBlock::get).toArray(Block[]::new)));

    /** The chest that belongs on a floor. */
    public static BlockState chest(int slab) {
        return FLOOR_CHESTS.get(Math.min(slab, FLOOR_CHESTS.size() - 1)).get().defaultBlockState();
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BloodChestBlock.Chest>> BLOOD_CHEST_ENTITY = BLOCK_ENTITIES.register("blood_chest", () -> new BlockEntityType<>(BloodChestBlock.Chest::new, BLOOD_CHEST.get()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("abyss", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.darktorch.abyss")).icon(() -> new ItemStack(INSCRIBED_HALO_STONE.get()))
            .withTabsBefore(ResourceKey.create(Registries.CREATIVE_MODE_TAB, DarkTorchMod.id("darktorch")))
            .displayItems((params, out) -> TAB_ORDER.forEach(i -> out.accept(i.get()))).build());

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        TABS.register(modBus);
    }

    /** Adds an item from elsewhere (relics, spawn eggs) to the Abyss tab. */
    public static void addToTab(DeferredItem<? extends Item> item) {
        TAB_ORDER.add(item);
    }

    // ---- Shorthand ----

    static DeferredBlock<HeavyWater.Pool> heavyWater(Function<BlockBehaviour.Properties, HeavyWater.Pool> make) {
        return BLOCKS.register("heavy_water", key -> make.apply(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.WATER).setId(ResourceKey.create(Registries.BLOCK, key)).lightLevel(s -> 0).mapColor(MapColor.COLOR_BLACK)));
    }

    public static <B extends Block> DeferredBlock<B> bare(String id, Function<BlockBehaviour.Properties, B> make, UnaryOperator<BlockBehaviour.Properties> with) {
        return BLOCKS.register(id, key -> make.apply(with.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)))));
    }

    public static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> make, UnaryOperator<BlockBehaviour.Properties> with) {
        DeferredBlock<B> b = BLOCKS.register(id, key -> make.apply(with.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)))));
        TAB_ORDER.add(ITEMS.registerItem(id, p -> new BlockItem(b.get(), p), () -> new Item.Properties().useBlockDescriptionPrefix()));
        return b;
    }

    private static DeferredItem<Item> item(String id, UnaryOperator<Item.Properties> with) {
        DeferredItem<Item> i = ITEMS.registerItem(id, Item::new, with);
        TAB_ORDER.add(i);
        return i;
    }

    private static DeferredBlock<Block> stone(String id, MapColor colour, float hardness, SoundType sound) {
        return block(id, Block::new, p -> p.mapColor(colour).strength(hardness, hardness * 4).requiresCorrectToolForDrops().sound(sound));
    }

    /** Something made of wood that belongs indoors. */
    private static DeferredBlock<Block> fitting(String id, MapColor colour) {
        return block(id, Block::new, p -> p.mapColor(colour).strength(1.5f, 3f).sound(SoundType.CHISELED_BOOKSHELF));
    }

    private static DeferredBlock<RotatedPillarBlock> pillar(String id, MapColor colour, float hardness, SoundType sound) {
        return block(id, RotatedPillarBlock::new, p -> p.mapColor(colour).strength(hardness, hardness * 4).requiresCorrectToolForDrops().sound(sound));
    }

    private static DeferredBlock<Block> lasting(String id, MapColor colour) {
        return block(id, Block::new, p -> p.mapColor(colour).strength(-1f, 3600000f).noLootTable().sound(SoundType.DEEPSLATE));
    }

    private static DeferredBlock<AbyssPlantBlock> weed(String id, MapColor colour) {
        return block(id, AbyssPlantBlock::new, p -> plant(p, colour).replaceable().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ));
    }

    private static DeferredBlock<TransparentBlock> glass(String id) {
        return block(id, TransparentBlock::new, p -> p.mapColor(MapColor.NONE).strength(0.3f).sound(SoundType.GLASS).noOcclusion()
                .isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    }

    private static DeferredBlock<FloorChestBlock> chest(String wood, MapColor colour) {
        return block(wood + "_chest", FloorChestBlock::new, p -> p.mapColor(colour).strength(2.5f).sound(SoundType.WOOD));
    }

    private static DeferredBlock<RotatedPillarBlock> log(String id, MapColor colour) {
        return block(id, RotatedPillarBlock::new, p -> p.mapColor(colour).strength(2f).sound(SoundType.WOOD));
    }

    private static DeferredBlock<TwigBlock> twig(String id, MapColor colour, int light) {
        return block(id, TwigBlock::new, p -> plant(p, colour).lightLevel(s -> light).sound(SoundType.CHERRY_WOOD));
    }

    private static DeferredBlock<Block> leaves(String id) {
        return block(id, Block::new, p -> p.mapColor(MapColor.PLANT).strength(0.2f).sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q, near) -> false));
    }

    private static DeferredBlock<Block> planks(String wood, MapColor colour) {
        DeferredBlock<Block> b = block(wood + "_planks", Block::new, p -> p.mapColor(colour).strength(2f, 3f).sound(SoundType.WOOD));
        family(wood, b, false);
        block(wood + "_fence", FenceBlock::new, p -> p.mapColor(colour).strength(2f, 3f).sound(SoundType.WOOD));
        block(wood + "_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p), p -> p.mapColor(colour).strength(2f, 3f).sound(SoundType.WOOD));
        return b;
    }

    private static void family(String id, DeferredBlock<Block> of, boolean wall) {
        block(id + "_stairs", p -> new StairBlock(of.get().defaultBlockState(), p), p -> like(p, of));
        block(id + "_slab", SlabBlock::new, p -> like(p, of));
        if (wall) block(id + "_wall", WallBlock::new, p -> like(p, of));
    }

    /** The same toughness, sound and map colour as another block. */
    private static BlockBehaviour.Properties like(BlockBehaviour.Properties p, DeferredBlock<Block> of) {
        var s = of.get().defaultBlockState();
        p.mapColor(of.get().defaultMapColor()).strength(s.getDestroySpeed(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO), of.get().getExplosionResistance()).sound(s.getSoundType());
        return s.requiresCorrectToolForDrops() ? p.requiresCorrectToolForDrops() : p;
    }

    private static BlockBehaviour.Properties plant(BlockBehaviour.Properties p, MapColor colour) {
        return p.mapColor(colour).noCollision().instabreak().noOcclusion().pushReaction(PushReaction.POPPED);
    }

    /** A piece of a whole palace column, counted up from its foot at 0 to its head at the given height. Its drums are three blocks long. */
    public static BlockState column(int up, int head) {
        return column(PALACE_COLUMN.get(), up, head);
    }

    static BlockState column(PalaceColumnBlock of, int up, int head) {
        return of.defaultBlockState().setValue(PalaceColumnBlock.PIECE, up == 0 ? PalaceColumnBlock.Piece.BASE : up == head ? PalaceColumnBlock.Piece.CAPITAL : up % 3 == 1 ? PalaceColumnBlock.Piece.SHAFT : PalaceColumnBlock.Piece.DRUM);
    }

    /** A piece that stood in the flood, which came up to the middle of the second block. */
    static BlockState soaked(BlockState piece, int up) {
        PalaceColumnBlock.Piece p = piece.getValue(PalaceColumnBlock.PIECE);
        return up == 0 && p == PalaceColumnBlock.Piece.BASE ? piece.setValue(PalaceColumnBlock.PIECE, PalaceColumnBlock.Piece.SOAKED_BASE) : up == 1 && (p == PalaceColumnBlock.Piece.SHAFT || p == PalaceColumnBlock.Piece.DRUM) ? piece.setValue(PalaceColumnBlock.PIECE, PalaceColumnBlock.Piece.TIDE) : piece;
    }

    /** A fallen piece of one, lying along this way. */
    public static BlockState fallenColumn(net.minecraft.core.Direction.Axis along) {
        return PALACE_COLUMN.get().lying(along);
    }

    /** The same for a column that broke off at the given height. */
    public static BlockState brokenColumn(int up, int end) {
        return up > 0 && up == end ? PALACE_COLUMN.get().defaultBlockState().setValue(PalaceColumnBlock.PIECE, PalaceColumnBlock.Piece.BROKEN) : column(up, -1);
    }
}
