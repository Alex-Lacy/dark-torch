package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Yesod's small finds: a knight's leavings, the tide's, and the false ones. */
final class YesodFinds {
    private YesodFinds() {}

    private static final String BRICK = "violet_bricks", STONE = "polished_violet_rock", WALL = "whitewash", LOG = "birch_log", WOOD = "birch_planks", WET = "gravel|violet_silt|gravel", IVORY = "ivory";

    static void all() {
        // ---- The High ----
        whole("yesod_scarecrow_knight", k -> k.patch(0, 0, 4, 0, "coarse_dirt").loose(0, 2.4, 0, LOG, 0, 0, 4, 0.18, 2.8, 0.18).loose(-0.05, 3, 0, LOG, 0, 0, 4, 2.4, 0.14, 0.14).loose(-0.03, 2.7, 0, "hay_block", 0, 0, 4, 0.8, 1.1, 0.5).loose(-0.03, 2.8, 0.06, "gray_wool", 0, 0, 4, 0.9, 0.7, 0.5).show(-0.12, 3.8, 0, "iron_helmet", 0, 0, 0, 1.1).loose(1.15, 2.5, 0.1, WOOD, 0, 0, -12, 0.08, 3.6, 0.08).strew(5, 0.4, "moon_wheat"));
        whole("yesod_barbers_basin", k -> k.disc(0, 0, 1.6, 0, STONE).col(0, 0, 1, 2, "birch_fence").loose(0, 3.1, 0, "gold_block", 0, 0, 0, 0.8, 0.08, 0.8).loose(0, 3.22, 0.44, "gold_block", 0, 30, 0, 0.9, 0.3, 0.08).loose(0, 3.22, -0.44, "gold_block", 0, -30, 0, 0.9, 0.3, 0.08).loose(0.44, 3.22, 0, "gold_block", 90, 30, 0, 0.6, 0.3, 0.08).loose(-0.44, 3.22, 0, "gold_block", -90, 30, 0, 0.9, 0.3, 0.08));
        whole("yesod_lance_sail", k -> {
            // One sail of a mill, and what went into it.
            for (int j = 0; j < 11; j++) k.loose(-5 + j, 1.5 + j * 0.32, 0, LOG, 0, 0, -72, 0.22, 1.1, 0.22).loose(-5 + j, 1.5 + j * 0.32, 0.1, "white_wool", 0, 0, -72, j < 2 ? 0.05 : 1.9, 0.9, 0.05);
            k.loose(1.6, 3.4, 1, WOOD, 20, 60, 0, 0.14, 4.2, 0.14).loose(0.9, 2, 2.8, "red_wool", 20, 60, 0, 0.26, 0.5, 0.26).loose(3, 1.1, 2.6, WOOD, 70, 90, 0, 0.14, 1.4, 0.14).disc(0, 0, 2, 0, "violet_rock|gravel").show(3.4, 1.06, 0.8, "iron_boots", 40, 90, 0, 0.7);
        });
        whole("yesod_hares_form", k -> k.disc(0, 0, 6, 0, "grass_block").disc(0, 0, 6, 1, "moon_wheat").disc(0, 0, 1.4, 1, "air").set(0, 0, 0, "podzol").box(2, 1, 0, 6, 1, 0, "air").mob(0, 1, 0, "darktorch:moon_hare"));
        whole("yesod_poppy_ring", k -> {
            k.disc(0, 0, 6, 0, "grass_block|moon_salt|grass_block").ring(0, 0, 4, 5.4, 1, "white_tulip|lily_of_the_valley|white_tulip").set(0, 1, 0, "white_bed[part=foot,facing=north]").set(0, 1, -1, "white_bed[part=head,facing=north]");
        });
        whole("yesod_black_sheep", k -> k.ring(0, 0, 5, 6, 1, "cobblestone_wall").box(0, 1, 5, 0, 1, 6, "air").set(0, 1, 5, "birch_fence_gate[facing=south,open=true]").disc(0, 0, 5, 0, "grass_block").set(-3, 1, -2, "hay_block").set(3, 1, 2, "water_cauldron[level=2]").mob(-1, 1, 0, "minecraft:sheep").mob(2, 1, -1, "minecraft:sheep"));
        whole("yesod_moon_trough", k -> k.box(-3, 0, -1, 3, 0, 1, STONE).box(-3, 1, -1, 3, 1, 1, BRICK).box(-2, 1, 0, 2, 1, 0, "light_blue_stained_glass").box(-2, 0, 0, 2, 0, 0, "sea_lantern").strew(5, 0.3, "moon_wheat|short_grass"));
        whole("yesod_stuck_crook", k -> k.loose(0, 2.6, 0, WOOD, 10, 0, -7, 0.13, 3.4, 0.13).loose(0.42, 4.4, 0, WOOD, 10, 0, 60, 0.12, 0.7, 0.12).loose(0.8, 4.4, 0, WOOD, 10, 0, -50, 0.12, 0.5, 0.12).loose(0.9, 4.1, 0, WOOD, 10, 0, 10, 0.11, 0.36, 0.11).strew(5, 0.4, "short_grass|white_tulip"));
        add("yesod_threshing_floor", k -> k.disc(0, 0, 6.4, 0, "smooth_stone|violet_rock|smooth_stone").ring(0, 0, 6.4, 7.3, 1, "cobblestone_slab|cobblestone_slab|").patch(-2, 1, 3, 1, "hay_block|").set(3, 1, -2, "hay_block").set(4, 1, -2, "hay_block").show(1, 1.06, 1, "wooden_hoe", 30, 90, 0, 1.2).show(2, 1.06, 2, "wheat", 80, 90, 0, 0.8).barrel(4, 1, 1));
        whole("yesod_burned_library", k -> {
            k.patch(0, 0, 3.6, 0, "coarse_dirt|coal_block|coarse_dirt").set(0, 1, 0, "campfire[lit=true]");
            String[] c = {"black_wool", "brown_wool", "red_wool", "black_wool", "blue_wool"};
            for (int j = 0; j < 26; j++) k.loose(Math.cos(j * 2.4) * (0.7 + j % 5 * 0.36), 1.1 + (4 - j % 5) * 0.14, Math.sin(j * 2.4) * (0.7 + j % 5 * 0.36), c[j % 5], j * 53, 0, j * 17 % 30 - 15, 0.6, 0.14, 0.44);
            k.show(2.6, 1.06, 0.4, "writable_book", 30, 90, 0, 0.7).show(-2.6, 1.06, 1, "paper", 80, 90, 0, 0.6);
        });
        whole("yesod_inn_sign", k -> k.disc(0, 0, 1.6, 0, BRICK).col(0, 0, 1, 5, LOG + "[axis=y]").box(1, 5, 0, 2, 5, 0, "birch_fence").sign(2, 4, 0, "birch_hanging_sign[rotation=0,attached=false]", "inn", 3).set(1, 6, 0, "").set(0, 6, 0, "birch_slab").box(-3, 1, 2, -1, 1, 2, "birch_slab").set(0, 1, 1, "lantern"));
        whole("yesod_moon_milestone", k -> {
            k.set(0, 1, 0, STONE).set(0, 2, 0, STONE).set(0, 3, 0, "violet_brick_slab").disc(0, 0, 1.4, 0, BRICK);
            for (int j = 0; j < 5; j++) k.loose(-0.3 + j * 0.15, 2.5, 0.52, "bone_block", 0, 0, 0, 0.1, 0.02 + (2 - Math.abs(j - 2)) * 0.05 + 0.02, 0.03).loose(-0.3 + j * 0.15, 1.9, 0.52, j < 3 ? "bone_block" : "black_concrete", 0, 0, 0, 0.1, 0.1, 0.03);
        });

        // ---- The Low ----
        whole("yesod_lone_anchor", k -> k.patch(0, 0, 4, 0, WET).loose(0, 3, 0, "iron_block", 10, 0, 22, 0.36, 4, 0.36).loose(-0.7, 4.6, 0, "iron_block", 10, 0, 22, 2, 0.26, 0.26).loose(1.1, 1.4, 0, "iron_block", 10, 0, 72, 0.36, 1.7, 0.36).loose(0.2, 1.1, 0, "iron_block", 10, 0, -30, 0.36, 1.6, 0.36).loose(-1, 5.2, 0, "iron_chain", 0, 40, 0, 2, 1.4, 2).show(-2, 1.05, 1, "iron_chain", 20, 90, 0, 1));
        whole("yesod_drying_net", k -> {
            k.patch(0, 0, 5, 0, WET).col(-4, 0, 1, 4, "birch_fence").col(0, 0, 1, 4, "birch_fence").col(4, 0, 1, 4, "birch_fence");
            for (int j = 0; j < 14; j++) k.loose(-3.6 + j * 0.55, 3, 0, "brown_wool", 0, 0, 25, 0.04, 2.6, 0.04).loose(-3.6 + j * 0.55, 3, 0, "brown_wool", 0, 0, -25, 0.04, 2.6, 0.04);
            k.loose(1.6, 2.7, 0.1, "iron_block", 30, 0, 40, 0.16, 0.5, 0.1).loose(0, 4.3, 0, "brown_wool", 0, 0, 90, 0.06, 8, 0.06);
        });
        whole("yesod_shells_in_order", k -> {
            k.box(-4, 0, -1, 4, 0, 1, WET);
            for (int j = 0; j < 7; j++) k.show(-3.6 + j * 1.15, 1.1 + j * 0.07, 0, "nautilus_shell", 0, 60, 0, 0.3 + j * 0.13);
        });
        whole("yesod_drowned_bell", k -> {
            for (int y = 0; y < 6; y++) k.ring(-1 + y * 0.4, 0, y == 0 ? 2.6 : 2.2 - y * 0.25, 3.5 - y * 0.35, y, "waxed_oxidized_copper|waxed_oxidized_copper|waxed_oxidized_cut_copper");
            k.set(1, 6, 0, "waxed_oxidized_copper").patch(0, 0, 5, 0, WET).set(3, 1, 2, "violet_silt").strew(5, 0.2, "sea_pickle[pickles=2,waterlogged=false]|dead_tube_coral_fan[waterlogged=false]");
        });
        whole("yesod_tide_gauge", k -> {
            k.patch(0, 0, 3, 0, WET).col(0, 0, -2, 8, "stripped_birch_log[axis=y]");
            for (int j = 0; j < 14; j++) k.loose(0, 1.4 + j * 0.5, 0.52, j == 9 ? "gold_block" : "black_concrete", 0, 0, 0, j % 4 == 0 ? 0.8 : 0.45, 0.07, 0.04);
        });
        whole("yesod_boat_in_air", k -> {
            // It's waiting for the tide.
            k.patch(0, 0, 3, 0, WET).col(0, 0, 1, 7, "birch_fence");
            for (int x = 2; x <= 8; x++) {
                int w = x == 2 || x == 8 ? 0 : 1;
                k.box(x, 6, -w, x, 6, w, WOOD).set(x, 7, -w - (w == 1 ? 1 : 0), "birch_slab").set(x, 7, w + (w == 1 ? 1 : 0), "birch_slab");
            }
            k.loose(1, 7.4, 0, "brown_wool", 0, 0, 74, 0.08, 2, 0.08).chest(6, 7, 0, Direction.WEST);
        });
        add("yesod_ballast", k -> k.ball(0, 0, 0, 3.4, 2.8, 2.6, "cobblestone|andesite|stone|gravel").ball(3, 0, 2, 1.8, 1.6, 1.6, "cobblestone|andesite").patch(0, 0, 5, 0, WET).show(-2.6, 1.06, 2, "emerald", 20, 90, 0, 0.4));
        whole("yesod_figurehead", k -> {
            k.bar(-5, 1, 0, 0, 3, 0, 1, "dark_oak_planks").bar(0, 3, 0, 2, 5, 0, 0.8, "dark_oak_planks").patch(0, 0, 5, 0, WET);
            k.loose(2.7, 6.2, 0, "white_wool", 90, 24, 0, 0.8, 1.5, 0.7).loose(3.15, 7.3, 0, "white_terracotta", 90, 10, 0, 0.5, 0.56, 0.5).loose(2.85, 7.2, 0, "yellow_wool", 90, 20, 0, 0.6, 0.9, 0.3).loose(3.2, 6.6, 0.4, "white_terracotta", 90, -70, 10, 0.18, 1, 0.2).loose(3.2, 6.6, -0.4, "white_terracotta", 90, -70, -10, 0.18, 1, 0.2);
        });
        whole("yesod_mist_lantern", k -> k.patch(0, 0, 3, 0, WET).col(0, 0, 1, 4, "birch_fence").set(1, 4, 0, "birch_fence").set(1, 3, 0, "soul_lantern[hanging=true]").set(0, 5, 0, "birch_slab"));
        whole("yesod_vertebra", k -> k.patch(0, 0, 4, 0, WET).disc(0, 0, 0.9, 1, "bone_block[axis=y]").loose(0, 1.5, 0, "bone_block", 45, 0, 0, 1.5, 0.96, 1.5).loose(1.5, 1.5, 0, "bone_block", 0, 0, 14, 1.4, 0.3, 0.6).loose(-1.5, 1.5, 0, "bone_block", 0, 0, -14, 1.4, 0.3, 0.6).loose(0, 1.8, -1.3, "bone_block", 0, -40, 0, 0.4, 1.6, 0.4).set(2, 1, 2, "campfire[lit=false]"));
        whole("yesod_eel_slick", k -> {
            for (int j = -22; j <= 22; j++) k.loose(j * 0.4, 1.02, Math.sin(j * 0.32) * 2.2, "light_blue_stained_glass", 0, 0, 0, 0.6, 0.03, 1.1);
            k.patch(0, 0, 7, 0, WET).show(5.4, 1.06, 1.6, "slime_ball", 0, 90, 0, 0.5);
        });
        whole("yesod_single_boot", k -> k.patch(0, 0, 4, 0, WET).loose(0, 1.14, 0, "brown_wool", 20, 0, 0, 0.3, 0.24, 0.72).loose(-0.07, 1.5, -0.22, "brown_wool", 20, 0, 0, 0.3, 0.6, 0.28).loose(-0.07, 1.84, -0.22, "green_wool", 20, 0, 0, 0.12, 0.2, 0.12));

        // ---- The Ivory Country ----
        whole("yesod_empty_mirror", k -> {
            // The island's in it. You aren't.
            k.box(-2, 0, -1, 2, 0, 1, IVORY).box(-2, 1, 0, 2, 5, 0, IVORY).box(-1, 1, 0, 1, 4, 0, "air").box(-1, 1, 0, 1, 4, 0, "light_gray_stained_glass_pane").box(-1, 1, -1, 1, 4, -1, "white_concrete").loose(0, 1.7, -0.3, "bone_block", 0, 0, 0, 3, 1.4, 0.05).loose(-0.5, 2.6, -0.32, "gray_wool", 0, 0, 0, 0.9, 0.4, 0.05).loose(0.8, 3.9, -0.32, "yellow_concrete", 0, 0, 0, 0.4, 0.4, 0.05);
        });
        whole("yesod_ivory_hare", k -> k.disc(0, 0, 1.6, 0, IVORY).set(0, 1, 0, IVORY).loose(0, 2.4, 0, IVORY, 20, 0, 0, 0.6, 0.7, 0.9).loose(0.16, 2.95, 0.45, IVORY, 65, 0, 0, 0.42, 0.42, 0.5).loose(0.03, 3.45, 0.42, IVORY, 65, -12, 0, 0.1, 0.7, 0.14).loose(0.22, 3.45, 0.3, IVORY, 65, -12, 0, 0.1, 0.7, 0.14).loose(0.32, 3, 0.62, "black_concrete", 65, 0, 0, 0.45, 0.07, 0.07));
        whole("yesod_ivory_door", k -> k.box(-1, 0, -2, 1, 0, 2, IVORY).set(0, 1, 0, "birch_door[half=lower,facing=north]").set(0, 2, 0, "birch_door[half=upper,facing=north]").col(-1, 0, 1, 3, "horn").col(1, 0, 1, 3, IVORY).set(0, 3, 0, IVORY));
        whole("yesod_wet_well", k -> {
            // It has water in it, and no well here does.
            k.ring(0, 0, 1.5, 2.5, 1, IVORY).ring(0, 0, 1.5, 2.5, 0, IVORY).disc(0, 0, 1.45, 0, "water").disc(0, 0, 1.45, -1, "water").disc(0, 0, 1.45, -2, IVORY).col(-2, 0, 2, 4, "birch_fence").col(2, 0, 2, 4, "birch_fence").box(-3, 5, -1, 3, 5, 1, "birch_slab").box(-2, 5, 0, 2, 5, 0, WOOD).loose(0, 4, 0, "white_wool", 0, 0, 0, 0.1, 2, 0.1);
        });
        whole("yesod_two_shadows", k -> k.disc(0, 0, 4.4, 0, IVORY).loose(0, 2.2, 0, "horn", 0, 0, 0, 0.3, 2.6, 0.3).loose(0, 3.6, 0, "gold_block", 0, 0, 0, 0.36, 0.16, 0.36).loose(1.3, 1.012, 0.7, "black_concrete", 118, 0, 0, 0.3, 0.02, 2.8).loose(-1.2, 1.014, 0.9, "gray_concrete", -127, 0, 0, 0.3, 0.02, 2.8));
        whole("yesod_open_bed", k -> k.box(-2, 0, -2, 2, 0, 2, "white_concrete|ivory|ivory").set(0, 1, 0, "white_bed[part=foot,facing=north]").set(0, 1, -1, "white_bed[part=head,facing=north]").set(1, 1, -1, "birch_fence").set(1, 2, -1, "white_candle[candles=1,lit=true]").set(-1, 1, 1, "white_carpet").set(0, 1, 1, "white_carpet"));
        whole("yesod_ivory_table", k -> k.disc(0, 0, 3, 0, IVORY).set(0, 1, 0, "birch_fence").loose(0, 2.06, 0, IVORY, 0, 0, 0, 1.8, 0.12, 1.4).show(0, 2.16, 0.3, "bowl", 0, 90, 0, 0.6).show(0.5, 2.16, 0.3, "gold_nugget", 20, 90, 0, 0.4).show(-0.5, 2.16, 0.2, "bread", 60, 90, 0, 0.6).set(0, 1, 2, "birch_stairs[facing=south]").set(0, 2, -1, "|"));
        whole("yesod_tusk_gate", k -> {
            for (int side = -1; side <= 1; side += 2) for (int j = 0; j < 14; j++) {
                double a = j * 0.11;
                k.ball(side * (4.4 * Math.cos(a) + 0.2), 1 + 8 * Math.sin(a), 0, 1.5 - j * 0.08, 1, 1.5 - j * 0.08, side < 0 ? IVORY : IVORY + "|white_concrete");
            }
            k.box(-3, 0, -1, 3, 0, 1, IVORY);
        });
        whole("yesod_prints_that_stop", k -> {
            k.box(-1, 0, -6, 1, 0, 6, "white_concrete_powder|moon_salt");
            for (int j = 0; j < 10; j++) k.loose(j % 2 * 0.5 - 0.25, 1.01, 5.6 - j * 0.75, "gray_concrete", 0, 0, 0, 0.24, 0.02, 0.5);
        });
        whole("yesod_ivory_garden", k -> {
            // Nothing in it moves.
            k.disc(0, 0, 6, 0, IVORY + "|white_concrete");
            for (int j = 0; j < 16; j++) {
                double a = j * 2.4, r = 1.2 + j * 0.28, x = Math.cos(a) * r, z = Math.sin(a) * r, h = 0.8 + j % 4 * 0.35;
                k.loose(x, 1 + h / 2, z, IVORY, a * 40, 0, 4, 0.06, h, 0.06).loose(x, 1 + h, z, IVORY, a * 40, 0, 4, 0.3, 0.12, 0.3).loose(x, 1 + h + 0.08, z, IVORY, a * 40 + 45, 0, 4, 0.22, 0.12, 0.22);
            }
            k.loose(0, 2.2, 0, IVORY, 0, 0, 0, 0.3, 2.4, 0.3).loose(0, 3.8, 0, IVORY, 20, 0, 0, 1.6, 1, 1.6).loose(0.3, 4.5, 0.2, IVORY, 50, 0, 0, 1, 0.8, 1);
        });
        whole("yesod_nobodys_farm", k -> k.box(-3, 0, -3, 3, 0, 3, IVORY).box(-3, 1, -3, 3, 3, 3, "white_concrete").box(-2, 1, -2, 2, 3, 2, "air").box(-3, 4, -3, 3, 4, 3, "birch_slab").box(-2, 4, -2, 2, 4, 2, IVORY).box(0, 1, 3, 0, 2, 3, "air").set(-2, 2, 3, "glass_pane").set(2, 2, 3, "glass_pane").set(-2, 1, -2, "white_bed[part=head,facing=north]").set(-2, 1, -1, "white_bed[part=foot,facing=north]").set(2, 1, -2, "birch_fence").set(2, 2, -2, "white_candle[candles=1,lit=true]").set(1, 1, -2, "birch_stairs[facing=west]").set(2, 1, 1, "flower_pot").chest(0, 1, -2, Direction.SOUTH));

        // ---- Anywhere ----
        whole("yesod_arch", k -> k.arch(BRICK, "whitewash", "violet_brick_stairs").set(0, 14, 0, "moon_dial"));
        whole("yesod_waymark", k -> k.waymark(STONE, "violet_brick_wall", "moon_dial", WOOD));
        add("yesod_rest", k -> k.rest(LOG, "white_wool"));
        whole("yesod_fallen_pillar", k -> k.fallen("quartz_pillar", STONE));
    }
}
