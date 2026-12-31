package darktorch.garden.makeshift.life;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.StackRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** What each crew's totem looks like, for the page: feet, belly and head of each of them, the bottom one first. */
public final class Totems {
    private Totems() {}

    /** The first crew that is on a floor of the Abyss, and which floors those are. */
    private static final int FIRST_BELOW = 4;
    private static final int[] FLOORS = {AbyssMap.GEVURAH, AbyssMap.NETZACH, 12};

    /** A name by itself is one of the mod's own blocks, and a colour is wool. */
    private static final String[][] WEARS = {
            {"minecraft:oak_planks", "minecraft:hay_block", "minecraft:hay_block", "minecraft:hay_block", "minecraft:hay_block", "minecraft:pumpkin", "#yellow", "#yellow", "minecraft:hay_block"},
            {"minecraft:red_sandstone", "minecraft:raw_gold_block", "minecraft:terracotta", "minecraft:terracotta", "minecraft:red_sand", "minecraft:red_sand", "minecraft:red_sand", "minecraft:red_sand", "minecraft:red_sand",
                    "minecraft:red_sand", "minecraft:red_sand", "minecraft:terracotta"},
            {"minecraft:iron_block", "minecraft:iron_block", "#white", "minecraft:snow_block", "minecraft:iron_block", "#light_blue", "#white", "minecraft:iron_block", "#white",
                    "minecraft:snow_block", "minecraft:snow_block", "#light_blue", "minecraft:snow_block", "#white", "#white", "#white", "#light_blue", "#white"},
            {"wrathstone", "polished_wrathstone", "chiseled_wrathstone", "wrathstone_bricks", "wrathstone", "#red", "cracked_wrathstone", "cinders", "#red", "wrathstone", "#red", "#black",
                    "wrathstone_bricks", "#orange", "#red", "cracked_wrathstone", "#red", "#black", "wrathstone", "#black", "#red", "polished_wrathstone", "#red", "#white"},
            {"travertine", "withered_soil", "laurelwood_log", "travertine_bricks", "overgrown_laurelwood", "dry_moss", "laurelwood_log", "laurelwood_planks", "dry_moss", "laurel_leaves", "dry_moss", "#purple",
                    "laurelwood_planks", "dry_moss", "#magenta", "dry_moss", "#purple", "#white", "dry_moss", "#white", "#purple", "dry_moss", "#magenta", "#white", "dry_moss", "#purple", "#white", "dry_moss", "#white", "#magenta"},
            {"kingdomstone", "chiseled_kingdomstone", "olive_planks", "russet_sand", "kingdomstone_bricks", "#yellow", "black_earth", "kingdomstone", "#brown", "fen_moss", "polished_kingdomstone", "#brown",
                    "citrine_turf", "cracked_kingdomstone_bricks", "#green", "russet_sand", "fen_moss", "#brown", "citrine_turf", "fen_moss", "#yellow", "fen_moss", "#green", "#yellow",
                    "citrine_turf", "#yellow", "#brown", "fen_moss", "#brown", "#green", "citrine_turf", "#green", "#yellow", "fen_moss", "#yellow", "#green"}};

    /** The floor a crew is on, by its {@code AbyssMap} number, or -1 for one of the overworld's. */
    public static int floor(int which) {
        return which < FIRST_BELOW || which - FIRST_BELOW >= FLOORS.length ? -1 : FLOORS[which - FIRST_BELOW];
    }

    /** Each block from the ground up. As the crew is really built, block for block or at least kind for kind. */
    public static List<Block> of(int which) {
        List<Family> built = new ArrayList<>();
        for (StackRules.Built b : Crew.built(which)) built.addAll(List.of(b.feet(), b.belly(), b.head()));
        List<Block> wears = which > WEARS.length ? List.of() : java.util.Arrays.stream(WEARS[which - 1]).map(Totems::block).toList();
        if (wears.stream().map(b -> Family.of(b.defaultBlockState())).toList().equals(built)) return wears;
        return built.stream().map(Totems::sample).toList();
    }

    private static Block block(String name) {
        if (name.startsWith("#")) return wool(name.substring(1));
        return name(name.contains(":") ? name : "darktorch:" + name);
    }

    private static Block wool(String colour) {
        return name("minecraft:" + colour + "_wool");
    }

    private static Block name(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(id));
    }

    /** One block to stand for a family. */
    public static Block sample(Family f) {
        return switch (f) {
            case DARK -> darktorch.ModBlocks.DARK_WOOL.get();
            case WOOL -> Blocks.WOOL.white();
            case HAY -> Blocks.HAY_BLOCK;
            case METAL -> Blocks.COPPER_BLOCK.weathering().unaffected();
            case ICE -> Blocks.PACKED_ICE;
            case WOOD -> Blocks.OAK_PLANKS;
            case SLIME -> Blocks.SLIME_BLOCK;
            case GLASS -> Blocks.GLASS;
            case LOOSE -> Blocks.SAND;
            case STONE -> Blocks.STONE;
            case GILT -> AbyssBlocks.GILT_MARBLE.get();
            case ASH -> name("darktorch:packed_ash");
            case STAR -> AbyssBlocks.STARRY_SAGESTONE.get();
            case NIGHT -> AbyssBlocks.NIGHTSTONE.get();
            case MERCY -> AbyssBlocks.MERCYSTONE.get();
            case WRATH -> AbyssBlocks.WRATHSTONE.get();
            case LAUREL -> name("darktorch:laurelwood_log");
            case PAPER -> name("darktorch:archive_shelf");
            case DREAM -> AbyssBlocks.VIOLET_ROCK.get();
            case KINGDOM -> name("darktorch:kingdomstone");
        };
    }
}
