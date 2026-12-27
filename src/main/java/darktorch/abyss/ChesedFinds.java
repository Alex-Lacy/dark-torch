package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Chesed's small finds: kindnesses in the Meadow, what the Ice kept, and what the King had counted. */
final class ChesedFinds {
    private ChesedFinds() {}

    private static final String BRICK = "mercystone_bricks", MARBLE = "polished_palace_marble", LOG = "mercywood_log", WOOD = "mercywood_planks", LEAF = "oak_leaves[persistent=true]", ICE = "packed_ice", SNOW = "snow_block";

    static void tree(Kit k, int x, int z, int h, double r, String log, String leaf) {
        k.bar(x, 0, z, x, h, z, h > 6 ? 0.9 : 0, log + "[axis=y]").ball(x, h + 1, z, r, r * 0.7, r, leaf).ball(x + r * 0.5, h, z - r * 0.3, r * 0.6, r * 0.5, r * 0.6, leaf);
    }

    /** A blunt person: feet at the ground, arms by the sides. */
    private static void figure(Kit k, double x, double y, double z, double size, String body, String head) {
        k.loose(x, y + 0.7 * size, z, body, 0, 0, 0, 0.7 * size, 1.4 * size, 0.45 * size).loose(x, y + 1.68 * size, z, head, 0, 0, 0, 0.5 * size, 0.5 * size, 0.5 * size).loose(x - 0.46 * size, y + 0.95 * size, z, body, 0, 0, -8, 0.2 * size, 0.9 * size, 0.24 * size).loose(x + 0.46 * size, y + 0.95 * size, z, body, 0, 0, 8, 0.2 * size, 0.9 * size, 0.24 * size);
    }

    static void all() {
        // ---- The Meadow ----
        whole("chesed_rain_barrel", ChesedSights::rainBarrel);
        whole("chesed_keel_mark", k -> {
            // Something long and heavy came to rest up here once, and floated off again. One time in sixteen it hasn't.
            for (int z = -9; z <= 5; z++) {
                double x = Math.sin(z * 0.22) * 0.8;
                int m = (int) Math.round(x);
                k.set(m, 0, z, "mud|dark_loam").set(m, 1, z, "air").set(m - 2, 1, z, z % 4 == 0 ? "" : "dark_loam|dew_moss|").set(m + 2, 1, z, z % 5 == 0 ? "" : "dark_loam||dew_moss").set(m - 1, 0, z, "dark_loam|mud|dew_moss").set(m + 1, 0, z, "dark_loam|mud|dew_moss");
            }
            k.box(-1, 1, 3, 1, 3, 5, "air").loose(2.6, 1.1, -3, WOOD, 24, 0, 4, 0.3, 0.1, 2.2).loose(-2.7, 1.1, 1.4, WOOD, -38, 0, 0, 0.26, 0.1, 1.5).loose(-2.2, 1.3, -6, "brown_wool", 50, 0, 0, 1.1, 0.14, 0.14).ark(0, 1.05, 4, 180, 11);
        });
        whole("chesed_umbrella", ChesedSights::umbrella);
        add("chesed_bread_shelter", k -> k.box(-3, 0, -2, 3, 0, 2, BRICK).col(-3, -2, 1, 3, LOG + "[axis=y]").col(3, -2, 1, 3, LOG + "[axis=y]").col(-3, 2, 1, 3, LOG + "[axis=y]").col(3, 2, 1, 3, LOG + "[axis=y]").box(-4, 4, -3, 4, 4, 3, "mercywood_slab").box(-3, 4, -1, 3, 4, 1, WOOD).box(-3, 5, 0, 3, 5, 0, "mercywood_slab").set(-1, 1, 0, "mercywood_fence").set(1, 1, 0, "mercywood_fence").box(-1, 2, 0, 1, 2, 0, "mercywood_slab").show(-0.6, 2.56, 0, "bread", 30, 90, 0, 0.7).show(0.6, 2.56, 0.1, "bowl", 0, 90, 0, 0.6).barrel(2, 1, -1).set(0, 3, 0, "lantern[hanging=true]"));
        whole("chesed_lamb", k -> k.ring(0, 0, 3.6, 4.4, 1, "mercywood_fence|mercywood_fence|").patch(0, 0, 3.4, 0, "grass_block|moss_block").set(1, 1, 1, "hay_block").mob(0, 1, 0, "minecraft:sheep"));
        add("chesed_stone_hand", k -> {
            // Cupped, and full of rain.
            k.disc(0, 0, 3.8, 1, BRICK).disc(0, 0, 4.4, 0, BRICK).ring(0, 0, 3, 4.4, 2, BRICK).disc(0, 0, 2.9, 2, "water").disc(0, 0, 3, 1, BRICK);
            for (int j = 0; j < 4; j++) k.bar(-3 + j * 2, 2, -4, -3 + j * 2, 6 + (j == 1 || j == 2 ? 2 : 0) - (j == 3 ? 1 : 0), -3, 0.6, "mercystone").set(-3 + j * 2, 7 + (j == 1 || j == 2 ? 2 : 0) - (j == 3 ? 1 : 0), -2, "mercystone_slab");
            k.bar(4, 2, 1, 6, 5, -1, 0.9, "mercystone");
        });
        add("chesed_bee_hollow", k -> k.ring(0, 0, 4.4, 6, 1, "moss_block|grass_block|mossy_cobblestone").ring(0, 0, 5, 6, 2, "moss_block|").set(0, 1, 0, "bee_nest[honey_level=5,facing=south]").col(-2, -1, 1, 1, "mercywood_fence").set(-2, 2, -1, "beehive[honey_level=3,facing=south]").col(2, 1, 1, 1, "mercywood_fence").set(2, 2, 1, "beehive[facing=west]").strew(4.4, 0.4, "blue_orchid|cornflower|oxeye_daisy").mob(1, 3, 1, "minecraft:bee").mob(-1, 3, 0, "minecraft:bee"));
        add("chesed_oak_swing", k -> {
            tree(k, 0, 0, 9, 4.6, "oak_log", "oak_leaves[persistent=true]");
            k.bar(0, 7, 0, 6, 7, 0, 0, "oak_log[axis=x]").loose(4.4, 4.4, 0, "brown_wool", 0, 0, 0, 0.06, 4.8, 0.06).loose(5.4, 4.4, 0, "brown_wool", 0, 0, 0, 0.06, 4.8, 0.06).loose(4.9, 2, 0, "oak_planks", 0, 0, 0, 1.3, 0.1, 0.5).patch(5, 0, 1.4, 0, "coarse_dirt");
        });
        whole("chesed_picnic", k -> {
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) k.set(x, 1, z, (x + z & 1) == 0 ? "red_carpet" : "white_carpet");
            k.show(-0.8, 1.12, 0.4, "cake", 20, 90, 0, 0.8).show(0.8, 1.12, -0.6, "bread", 70, 90, 0, 0.8).show(0.6, 1.12, 0.9, "apple", 0, 90, 0, 0.5).show(0.95, 1.13, 1.1, "apple", 50, 90, 0, 0.5).show(-1.1, 1.12, -1, "honey_bottle", 120, 90, 0, 0.6).barrel(3, 1, 0);
        });
        add("chesed_caught_kite", k -> {
            tree(k, 0, 0, 8, 4, LOG, LEAF);
            k.loose(2.6, 12, 3.3, "red_wool", 20, 20, 45, 1.3, 1.3, 0.06).loose(2.6, 12, 3.36, "yellow_wool", 20, 20, 45, 0.64, 0.64, 0.06);
            for (int j = 0; j < 7; j++) k.loose(2.9 + Math.sin(j) * 0.2, 10.8 - j * 0.6, 4 + j * 0.08, j % 2 == 0 ? "yellow_wool" : "white_wool", 20, 0, j % 2 * 60 - 30, 0.34, 0.12, 0.05);
        });
        whole("chesed_filled_boots", ChesedSights::filledBoots);
        whole("chesed_shepherds_pipe", ChesedSights::shepherdsPipe);
        add("chesed_rainbows_end", k -> {
            // It has the one end here, and goes up out of the world.
            String[] c = {"red_stained_glass", "orange_stained_glass", "yellow_stained_glass", "lime_stained_glass", "light_blue_stained_glass", "purple_stained_glass"};
            for (int j = 0; j < c.length; j++) for (double a = 0; a < 1.15; a += 0.025) {
                double r = 30 - j;
                k.set((int) Math.round(30 - Math.cos(a) * r), (int) Math.round(Math.sin(a) * r), 0, c[j]);
            }
            k.patch(2, 0, 4, 0, "moss_block").chest(3, 1, 3, Direction.SOUTH).strew(6, 0.4, "blue_orchid|allium|dandelion|poppy");
        });

        // ---- The Ice ----
        whole("chesed_ice_pilgrim", ChesedSights::icePilgrim);
        add("chesed_burning_tree", k -> k.bar(0, 0, 0, 0, 5, 0, 1, "stripped_dark_oak_log[axis=y]").bar(0, 5, 0, 3, 11, 1, 0, "stripped_dark_oak_log[axis=y]").bar(0, 5, 0, -3, 9, -1, 0, "stripped_dark_oak_log[axis=y]").set(3, 12, 1, "campfire[lit=true]").set(0, 6, 0, "magma_block").set(-3, 10, -1, "campfire[lit=true]").patch(0, 0, 3.4, 0, "fulgurite|coarse_dirt").patch(0, 0, 5, 0, "|coarse_dirt"));
        whole("chesed_fulgurite_stair", k -> {
            for (int j = 0; j < 22; j++) k.bar(Math.cos(j * 0.55) * 3, j * 0.75, Math.sin(j * 0.55) * 3, Math.cos(j * 0.55 + 0.5) * 3, j * 0.75 + 0.4, Math.sin(j * 0.55 + 0.5) * 3, 0.5, "fulgurite").set((int) Math.round(Math.cos(j * 0.55) * 2), (int) (j * 0.75), (int) Math.round(Math.sin(j * 0.55) * 2), "fulgurite");
            k.patch(0, 0, 4, 0, "fulgurite|glass|");
        });
        whole("chesed_frozen_fire", ChesedSights::frozenFire);
        whole("chesed_sled", ChesedSights::sled);
        whole("chesed_fishing_hole", k -> k.disc(0, 0, 5, 0, "ice").disc(0, 0, 5, -1, "ice").disc(0, 0, 1.2, 0, "water").disc(0, 0, 1.2, -1, "water").disc(0, 0, 1.2, -2, "ice").set(2, 1, 0, "mercywood_stairs[facing=east]").loose(0.9, 1.9, 0, LOG, 0, 0, 50, 0.07, 2, 0.07).loose(0.15, 1.8, 0, "white_wool", 0, 0, 0, 0.02, 1.5, 0.02).show(1.6, 1.05, 1, "cod", 30, 90, 0, 0.6).barrel(3, 1, 1));
        whole("chesed_snow_figure", ChesedSights::snowFigure);
        whole("chesed_iced_bell", ChesedSights::icedBell);
        whole("chesed_berry_trail", k -> {
            k.patch(0, 0, 6, 0, SNOW).disc(0, 0, 1.4, 1, "sweet_berry_bush[age=3]");
            for (int x = 2; x < 26 && k.ground(x, 0) > -50; x++) {
                int z = (int) Math.round(Math.sin(x * 0.4) * 2), y = k.ground(x, z);
                if (y > -50) k.set(x, y, z, "snow_block").show(x, y + 1.06, z, "sweet_berries", 50 * x, 90, 0, 0.3);
            }
        });
        whole("chesed_coat_cairn", ChesedSights::coatCairn);
        whole("chesed_ice_window", k -> {
            // There is a room in there, with a lamp on, and no door.
            k.ball(0, 2, 0, 6, 5, 6, "snow_block|packed_ice|snow_block").box(-3, 1, -3, 3, 3, 3, "air").box(-3, 0, -3, 3, 0, 3, WOOD).box(-1, 2, 4, 1, 3, 6, "air").box(-1, 2, 4, 1, 3, 4, "ice").set(-3, 1, -3, "white_bed[part=head,facing=west]").set(-2, 1, -3, "white_bed[part=foot,facing=west]").set(2, 1, -3, "sage_shelf").set(3, 1, -3, "sage_shelf").set(2, 2, -3, "lantern").set(0, 1, -1, "red_carpet").set(-1, 1, -1, "red_carpet").chest(3, 1, 0, Direction.WEST).set(0, 1, 1, "mercywood_stairs[facing=south]");
        });
        whole("chesed_frozen_fall", k -> {
            k.ball(0, 3, -4, 6, 9, 3.4, "stone|mercystone|snow_block").box(-3, 1, -1, 3, 9, 0, "blue_ice|packed_ice|ice").box(-4, 0, 0, 4, 0, 5, "ice").box(-1, 3, -1, 1, 5, -1, "ice").box(-1, 3, -2, 1, 6, -2, "air").box(-1, 3, 0, 1, 5, 0, "ice");
            k.loose(0, 4.5, -1.8, "gold_block", 0, 0, 20, 0.2, 1.8, 0.2).loose(0.3, 5.3, -1.8, "gold_block", 0, 0, 20, 0.9, 0.16, 0.16).loose(0.1, 4.8, -1.8, "white_wool", 0, 0, 20, 0.6, 0.9, 0.1);
        });

        // ---- The King's Land ----
        add("chesed_tithe_cairn", k -> k.disc(0, 0, 2.4, 0, MARBLE).ball(0, 1, 0, 1.8, 1.6, 1.8, "hay_block|barrel|sandstone").set(0, 3, 0, "gold_block").set(2, 1, 1, "hay_block").set(-2, 1, 0, "mercywood_slab").barrel(1, 1, 2));
        whole("chesed_tax_table", ChesedSights::taxTable);
        whole("chesed_hand_stone", ChesedSights::handStone);
        whole("chesed_alms_bowls", ChesedSights::almsBowls);
        whole("chesed_worn_king", ChesedSights::wornKing);
        whole("chesed_loaf_scale", ChesedSights::loafScale);
        whole("chesed_poor_box", ChesedSights::poorBox);
        whole("chesed_debtors_stocks", ChesedSights::debtorsStocks);
        whole("chesed_proclamation", ChesedSights::proclamation);
        whole("chesed_sleeping_deer", ChesedSights::sleepingDeer);
        add("chesed_red_fountain", k -> k.disc(0, 0, 4.4, 0, MARBLE).ring(0, 0, 3.5, 4.4, 1, "palace_marble_slab|palace_marble_slab").disc(0, 0, 3.4, 0, "red_stained_glass").disc(0, 0, 3.4, -1, "sea_lantern|palace_marble|palace_marble").disc(0, 0, 3.4, 1, "water").ring(0, 0, 3.5, 4.4, 1, MARBLE).col(0, 0, 0, 3, "palace_marble_pillar[axis=y]").disc(0, 0, 1.5, 4, "palace_marble_slab").set(0, 4, 0, MARBLE));
        whole("chesed_broken_topiary", ChesedSights::brokenTopiary);

        // ---- Anywhere ----
        whole("chesed_cloud_rope", k -> {
            // It rings somewhere.
            k.ball(0, 21, 0, 6, 1.6, 4, "white_wool").ball(3, 22, 1, 4, 1.8, 3, "white_wool").ball(-4, 21, -1, 3, 1.2, 3, "white_wool").loose(0, 11.5, 0, "brown_wool", 0, 0, 0, 0.1, 17, 0.1).loose(0, 3, 0, "red_wool", 0, 0, 0, 0.24, 0.9, 0.24).disc(0, 0, 1.6, 0, BRICK).set(0, 20, 0, "bell[attachment=ceiling,facing=north]");
        });
        whole("chesed_low_cloud", k -> k.ball(0, 6, 0, 6, 1.4, 4, "powder_snow|white_wool|white_wool").ball(2, 7, 1, 3.4, 1.6, 2.6, "white_wool").ball(-3, 6, -1, 3.4, 1.2, 3, "white_wool").patch(0, 0, 5, 0, "moss_block|mud").chest(-1, 8, 0, Direction.SOUTH).strew(5, 0.3, "blue_orchid"));
        whole("chesed_wishing_well", k -> {
            k.ring(0, 0, 1.5, 2.5, 1, BRICK).ring(0, 0, 1.5, 2.5, 0, BRICK).disc(0, 0, 1.45, 0, "water").disc(0, 0, 1.45, -1, "water").disc(0, 0, 1.45, -2, "gold_block|mercystone_bricks|mercystone_bricks").col(-2, 0, 2, 4, "mercywood_fence").col(2, 0, 2, 4, "mercywood_fence").box(-3, 5, -1, 3, 5, 1, "mercywood_slab").box(-2, 5, 0, 2, 5, 0, WOOD).col(0, 0, 3, 4, "iron_chain[axis=y]");
        });
        whole("chesed_arch", k -> k.arch(BRICK, "chiseled_mercystone", "mercystone_brick_stairs").box(-5, 3, 2, -4, 6, 2, LEAF + "|" + LEAF + "|").box(-5, 11, -1, -3, 12, 1, LEAF + "|").box(-6, 8, 0, -6, 9, 1, LEAF + "|").set(0, 10, 0, "raindrop_lamp"));
        whole("chesed_waymark", k -> k.waymark("polished_mercystone", "mercystone_brick_wall", "raindrop_lamp", "mercywood_planks"));
        add("chesed_rest", k -> k.rest(LOG, "light_blue_wool"));
        whole("chesed_fallen_pillar", k -> k.fallen("mercystone_pillar", "chiseled_mercystone"));
    }
}
