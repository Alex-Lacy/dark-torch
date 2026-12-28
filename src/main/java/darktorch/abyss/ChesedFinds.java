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
        whole("chesed_rain_barrel", k -> k.disc(0, 0, 2, 0, BRICK).set(0, 1, 0, "water_cauldron[level=1]").set(1, 1, 0, "barrel[facing=up]").col(-1, -1, 1, 3, "mercywood_fence").set(-1, 4, -1, "mercywood_slab").set(0, 4, -1, "mercywood_slab").set(0, 4, 0, "mercywood_slab").set(-1, 4, 0, "mercywood_slab"));
        whole("chesed_keel_mark", k -> {
            // Something long and heavy came to rest up here once, and floated off again. One time in sixteen it hasn't.
            for (int z = -9; z <= 5; z++) {
                double x = Math.sin(z * 0.22) * 0.8;
                int m = (int) Math.round(x);
                k.set(m, 0, z, "mud|dark_loam").set(m, 1, z, "air").set(m - 2, 1, z, z % 4 == 0 ? "" : "dark_loam|dew_moss|").set(m + 2, 1, z, z % 5 == 0 ? "" : "dark_loam||dew_moss").set(m - 1, 0, z, "dark_loam|mud|dew_moss").set(m + 1, 0, z, "dark_loam|mud|dew_moss");
            }
            k.box(-1, 1, 3, 1, 3, 5, "air").loose(2.6, 1.1, -3, WOOD, 24, 0, 4, 0.3, 0.1, 2.2).loose(-2.7, 1.1, 1.4, WOOD, -38, 0, 0, 0.26, 0.1, 1.5).loose(-2.2, 1.3, -6, "brown_wool", 50, 0, 0, 1.1, 0.14, 0.14).ark(0, 1.05, 4, 180, 11);
        });
        whole("chesed_umbrella", k -> {
            k.box(-1, 1, 0, 1, 1, 0, "mercywood_stairs[facing=south]").box(-2, 0, 0, 2, 0, 2, BRICK).loose(1, 2.6, 0, LOG, 0, 0, 10, 0.08, 2, 0.08);
            for (int j = 0; j < 8; j++) k.loose(1 - 0.17 + Math.cos(j * 0.785) * 0.55, 3.5, Math.sin(j * 0.785) * 0.55, j % 2 == 0 ? "blue_wool" : "white_wool", 45 * j, 0, 0, 1, 0.08, 0.5).loose(1 - 0.17 + Math.cos(j * 0.785) * 1.05, 3.3, Math.sin(j * 0.785) * 1.05, j % 2 == 0 ? "blue_wool" : "white_wool", 45 * j, 0, 0, 0.1, 0.36, 0.86);
        });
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
        whole("chesed_filled_boots", k -> {
            // Somebody has been along the row.
            k.box(-3, 0, 0, 3, 0, 1, BRICK).box(-3, 1, -1, 3, 1, -1, "mercywood_slab");
            for (int j = 0; j < 5; j++) for (int side = 0; side < 2; side++) k.loose(-2.4 + j * 1.2 + side * 0.3, 1.1, 0.2, j % 2 == 0 ? "brown_wool" : "black_wool", 0, 0, 0, 0.22, 0.18, 0.5 - j % 3 * 0.08).loose(-2.4 + j * 1.2 + side * 0.3, 1.3, 0.04, j % 2 == 0 ? "brown_wool" : "black_wool", 0, 0, 0, 0.22, 0.3, 0.2);
            k.show(-2.3, 1.6, 0, "sweet_berries", 0, 0, 0, 0.35).show(0.1, 1.6, 0, "cookie", 0, 0, 0, 0.35).show(1.3, 1.6, 0, "gold_nugget", 0, 0, 0, 0.35).show(2.5, 1.6, 0, "apple", 0, 0, 0, 0.35);
        });
        whole("chesed_shepherds_pipe", k -> k.ball(0, 0, 0, 2.6, 2.4, 2, "mercystone|mossy_cobblestone").loose(0, 2.6, 0, "bamboo_planks", 40, 0, 90, 0.1, 0.8, 0.1).loose(0.1, 2.6, 0.12, "bamboo_planks", 40, 0, 90, 0.1, 0.62, 0.1).loose(0.2, 2.6, 0.24, "bamboo_planks", 40, 0, 90, 0.1, 0.46, 0.1).strew(6, 0.3, "short_grass|white_tulip"));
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
        whole("chesed_ice_pilgrim", k -> {
            k.box(-1, 1, -1, 1, 4, 1, "ice").box(0, 1, 0, 0, 3, 0, "air").set(-1, 4, 1, "air").set(1, 4, -1, "air").patch(0, 0, 4, 0, SNOW);
            figure(k, 0, 1, 0, 1.05, "brown_wool", "white_terracotta");
            k.loose(0.5, 2, 0.3, LOG, 0, 0, 4, 0.08, 2.3, 0.08);
        });
        add("chesed_burning_tree", k -> k.bar(0, 0, 0, 0, 5, 0, 1, "stripped_dark_oak_log[axis=y]").bar(0, 5, 0, 3, 11, 1, 0, "stripped_dark_oak_log[axis=y]").bar(0, 5, 0, -3, 9, -1, 0, "stripped_dark_oak_log[axis=y]").set(3, 12, 1, "campfire[lit=true]").set(0, 6, 0, "magma_block").set(-3, 10, -1, "campfire[lit=true]").patch(0, 0, 3.4, 0, "fulgurite|coarse_dirt").patch(0, 0, 5, 0, "|coarse_dirt"));
        whole("chesed_fulgurite_stair", k -> {
            for (int j = 0; j < 22; j++) k.bar(Math.cos(j * 0.55) * 3, j * 0.75, Math.sin(j * 0.55) * 3, Math.cos(j * 0.55 + 0.5) * 3, j * 0.75 + 0.4, Math.sin(j * 0.55 + 0.5) * 3, 0.5, "fulgurite").set((int) Math.round(Math.cos(j * 0.55) * 2), (int) (j * 0.75), (int) Math.round(Math.sin(j * 0.55) * 2), "fulgurite");
            k.patch(0, 0, 4, 0, "fulgurite|glass|");
        });
        whole("chesed_frozen_fire", k -> {
            k.set(0, 1, 0, "campfire[lit=false]").set(-3, 1, 0, LOG + "[axis=z]").set(-3, 1, 1, LOG + "[axis=z]").set(0, 1, 3, LOG + "[axis=x]").patch(0, 0, 5, 0, SNOW);
            for (int j = 0; j < 7; j++) k.loose(Math.cos(j * 2.4) * 0.16 * (j % 3), 1.7 + j * 0.13, Math.sin(j * 2.4) * 0.16 * (j % 3), "blue_ice", 40 * j, 10 * (j % 3), 45, 0.4 - j * 0.03, 0.4 - j * 0.03, 0.12);
        });
        whole("chesed_sled", k -> k.patch(0, 0, 5, 0, SNOW).loose(-0.6, 1.2, 0, LOG, 0, 0, 0, 0.12, 0.12, 3.4).loose(0.6, 1.2, 0, LOG, 0, 0, 0, 0.12, 0.12, 3.4).loose(0, 1.45, 0, WOOD, 0, 0, 0, 1.5, 0.1, 2.8).loose(0, 1.95, -0.6, "brown_wool", 4, 0, 0, 1.2, 0.9, 1).loose(0.1, 1.85, 0.5, "hay_block", -6, 0, 0, 1, 0.7, 0.8).loose(-0.1, 2.5, -0.6, "white_wool", 15, 0, 0, 0.9, 0.2, 0.7).loose(-0.4, 1.25, 2.6, "brown_wool", 12, 0, 0, 0.05, 0.05, 2).loose(0.4, 1.25, 2.6, "brown_wool", -9, 0, 0, 0.05, 0.05, 2).barrel(2, 1, -1));
        whole("chesed_fishing_hole", k -> k.disc(0, 0, 5, 0, "ice").disc(0, 0, 5, -1, "ice").disc(0, 0, 1.2, 0, "water").disc(0, 0, 1.2, -1, "water").disc(0, 0, 1.2, -2, "ice").set(2, 1, 0, "mercywood_stairs[facing=east]").loose(0.9, 1.9, 0, LOG, 0, 0, 50, 0.07, 2, 0.07).loose(0.15, 1.8, 0, "white_wool", 0, 0, 0, 0.02, 1.5, 0.02).show(1.6, 1.05, 1, "cod", 30, 90, 0, 0.6).barrel(3, 1, 1));
        whole("chesed_snow_figure", k -> k.patch(0, 0, 5, 0, SNOW).ball(0, 1.6, 0, 1.3, 1.2, 1.3, SNOW).loose(0, 3.5, 0, SNOW, 12, 0, 0, 1.4, 1.2, 1.4).loose(0, 4.6, 0, SNOW, 12, 0, 0, 0.9, 0.9, 0.9).loose(0, 4.12, 0, "red_wool", 12, 0, 0, 1, 0.26, 1).loose(0.25, 3.6, 0.76, "red_wool", 12, 0, 6, 0.26, 1, 0.08).loose(0.1, 4.6, 0.6, "orange_terracotta", 12, 90, 0, 0.14, 0.6, 0.14).loose(-0.1, 4.8, 0.45, "coal_block", 12, 0, 0, 0.1, 0.1, 0.1).loose(0.3, 4.8, 0.36, "coal_block", 12, 0, 0, 0.1, 0.1, 0.1).loose(1.2, 3.8, 0, LOG, 12, 0, -50, 0.08, 1.4, 0.08).loose(-1.2, 3.7, 0, LOG, 12, 0, 60, 0.08, 1.4, 0.08));
        whole("chesed_iced_bell", k -> k.col(-2, 0, 0, 5, BRICK).col(2, 0, 0, 5, BRICK).box(-2, 6, 0, 2, 6, 0, BRICK).box(-1, 2, -1, 1, 5, 1, "ice").set(0, 5, 0, "bell[attachment=ceiling,facing=east]").set(0, 4, 0, "ice").set(-1, 2, 1, "air").set(1, 2, -1, "air").patch(0, 0, 4, 0, SNOW));
        whole("chesed_berry_trail", k -> {
            k.patch(0, 0, 6, 0, SNOW).disc(0, 0, 1.4, 1, "sweet_berry_bush[age=3]");
            for (int x = 2; x < 26 && k.ground(x, 0) > -50; x++) {
                int z = (int) Math.round(Math.sin(x * 0.4) * 2), y = k.ground(x, z);
                if (y > -50) k.set(x, y, z, "snow_block").show(x, y + 1.06, z, "sweet_berries", 50 * x, 90, 0, 0.3);
            }
        });
        whole("chesed_coat_cairn", k -> k.patch(0, 0, 5, 0, SNOW).ball(0, 1.2, 0, 2, 1.8, 2, "cobblestone|mercystone|stone").set(0, 3, 0, "mercystone").col(0, 0, 4, 4, "mercystone_brick_wall").loose(0, 4.5, 0, "blue_wool", 8, 0, 0, 1.1, 1.3, 0.6).loose(-0.65, 4.3, 0, "blue_wool", 8, 0, -12, 0.3, 1.2, 0.35).loose(0.65, 4.3, 0, "blue_wool", 8, 0, 12, 0.3, 1.2, 0.35).loose(0, 5.2, 0, "white_wool", 8, 0, 0, 0.7, 0.2, 0.66));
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
        whole("chesed_tax_table", k -> k.box(-2, 0, -1, 2, 0, 2, MARBLE).set(-1, 1, 0, "mercywood_fence").set(1, 1, 0, "mercywood_fence").box(-1, 2, 0, 1, 2, 0, "mercywood_slab").box(-1, 3, 0, 1, 3, 0, "").show(0.2, 2.56, 0.1, "writable_book", 10, 90, 0, 0.8).show(-0.9, 2.56, -0.1, "gold_nugget", 0, 90, 0, 0.4).show(-0.7, 2.56, 0.1, "gold_nugget", 70, 90, 0, 0.4).show(1, 2.56, 0, "feather", 60, 90, 0, 0.5).set(0, 1, -1, "mercywood_stairs[facing=north]").sign(2, 1, 1, "birch_sign[rotation=15]", "tax", 3).chest(-2, 1, -1, Direction.SOUTH));
        whole("chesed_hand_stone", k -> {
            k.box(-1, 0, 0, 1, 4, 1, "mercystone").box(-1, 5, 0, 1, 5, 1, "mercystone_slab").loose(0, 2.4, 1.52, MARBLE, 0, 0, 0, 0.9, 0.9, 0.08);
            for (int j = 0; j < 4; j++) k.loose(-0.34 + j * 0.23, 3.2 + (j == 1 || j == 2 ? 0.12 : 0), 1.52, MARBLE, 0, 0, 6 - j * 4, 0.17, 0.8, 0.08);
            k.loose(0.6, 2.6, 1.52, MARBLE, 0, 0, -40, 0.2, 0.6, 0.08);
        });
        whole("chesed_alms_bowls", k -> {
            // All of them empty. Yours would be the last.
            k.box(-4, 0, 0, 4, 0, 1, MARBLE).box(-4, 1, 0, 4, 1, 0, "palace_marble_slab");
            for (int j = 0; j < 8; j++) k.show(-3.5 + j, 1.56, 0, "bowl", 13 * j, 90, 0, 0.6);
        });
        whole("chesed_worn_king", k -> k.box(-2, 0, -2, 2, 1, 2, BRICK).box(-1, 2, -1, 1, 6, 1, "palace_marble|polished_palace_marble").box(-2, 5, 0, 2, 7, 0, "polished_palace_marble").box(-1, 8, -1, 1, 10, 1, "polished_palace_marble").box(-1, 11, -1, 1, 11, 1, "gold_block").box(0, 11, 0, 0, 11, 0, "air").box(0, 8, 1, 0, 9, 1, "palace_marble_slab[type=top]").col(2, 1, 2, 5, "polished_palace_marble"));
        whole("chesed_loaf_scale", k -> k.disc(0, 0, 2.6, 0, MARBLE).col(0, 0, 1, 4, "mercystone_brick_wall").loose(0, 5.1, 0, "gold_block", 0, 0, -7, 4.2, 0.14, 0.14).loose(-2, 4.5, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(2, 4, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(-2, 3.7, 0, "gold_block", 0, 0, 0, 1.2, 0.1, 1.2).loose(2, 3.2, 0, "gold_block", 0, 0, 0, 1.2, 0.1, 1.2).show(2, 3.3, 0, "bread", 30, 90, 0, 0.9));
        whole("chesed_poor_box", k -> k.disc(0, 0, 1.6, 0, MARBLE).col(0, 0, 1, 1, BRICK).set(0, 2, 0, "iron_block").loose(0, 3.02, 0, "black_concrete", 0, 0, 0, 0.5, 0.04, 0.1).loose(0, 2.5, 0.54, "gold_block", 0, 0, 0, 0.3, 0.34, 0.12).loose(0, 2.75, 0.54, "iron_block", 0, 0, 0, 0.2, 0.2, 0.06).sign(1, 1, 0, "birch_sign[rotation=0]", "poor_box", 2));
        whole("chesed_debtors_stocks", k -> k.box(-2, 0, -1, 2, 0, 2, MARBLE).set(-1, 1, 0, LOG + "[axis=y]").set(1, 1, 0, LOG + "[axis=y]").loose(0, 1.6, 0, WOOD, 0, 0, 0, 3, 0.5, 0.2).loose(0, 2.12, 0, WOOD, 0, 0, 0, 3, 0.5, 0.2).loose(-0.4, 1.86, 0.02, "black_concrete", 0, 0, 0, 0.26, 0.24, 0.24).loose(0.4, 1.86, 0.02, "black_concrete", 0, 0, 0, 0.26, 0.24, 0.24).set(0, 1, -1, "mercywood_slab").show(0.9, 1.06, 1.2, "leather_boots", 40, 90, 0, 0.6));
        whole("chesed_proclamation", k -> k.box(-2, 0, 0, 2, 0, 1, MARBLE).col(-2, 0, 1, 4, LOG + "[axis=y]").col(2, 0, 1, 4, LOG + "[axis=y]").box(-1, 2, 0, 1, 4, 0, WOOD).box(-2, 5, 0, 2, 5, 0, "mercywood_slab").sign(0, 3, 1, "birch_wall_sign[facing=south]", "proclaimed", 4).loose(-0.9, 2.7, 0.53, "white_wool", 0, 0, 5, 0.5, 0.7, 0.03).loose(0.95, 4, 0.53, "white_wool", 0, 0, -7, 0.5, 0.6, 0.03).loose(0.95, 2.6, 0.54, "yellow_wool", 0, 0, 3, 0.4, 0.5, 0.03));
        whole("chesed_sleeping_deer", k -> k.patch(0, 0, 4, 1, "|moss_carpet|short_grass").loose(0, 1.45, 0, "brown_wool", 20, 0, 0, 0.8, 0.8, 1.7).loose(0.4, 1.7, 1, "brown_wool", 60, 0, 0, 0.34, 0.8, 0.34).loose(0.55, 1.62, 1.3, "gold_block", 60, 0, 0, 0.42, 0.14, 0.42).loose(0.75, 1.95, 1.3, "brown_wool", 80, 0, 0, 0.4, 0.4, 0.7).loose(0.7, 2.6, 1.1, "mercywood_planks", 80, 0, 30, 0.07, 1, 0.07).loose(0.7, 2.6, 1.5, "mercywood_planks", 80, 0, -30, 0.07, 1, 0.07).loose(0.6, 1.14, -0.4, "brown_wool", 40, 0, 0, 0.22, 0.24, 0.9));
        add("chesed_red_fountain", k -> k.disc(0, 0, 4.4, 0, MARBLE).ring(0, 0, 3.5, 4.4, 1, "palace_marble_slab|palace_marble_slab").disc(0, 0, 3.4, 0, "red_stained_glass").disc(0, 0, 3.4, -1, "sea_lantern|palace_marble|palace_marble").disc(0, 0, 3.4, 1, "water").ring(0, 0, 3.5, 4.4, 1, MARBLE).col(0, 0, 0, 3, "palace_marble_pillar[axis=y]").disc(0, 0, 1.5, 4, "palace_marble_slab").set(0, 4, 0, MARBLE));
        whole("chesed_broken_topiary", k -> k.disc(0, 0, 3.4, 0, MARBLE).ring(0, 0, 1.6, 3, 1, LEAF).ring(0, 0, 1.6, 3, 2, LEAF).ring(0, 0, 1.6, 3, 3, LEAF + "|").col(3, 0, 3, 5, LEAF).col(-3, 0, 3, 5, LEAF).col(0, 3, 3, 3, LEAF).col(0, -3, 3, 5, LEAF).col(2, 2, 3, 4, "|" + LEAF).strew(5, 0.08, "leaf_litter").show(4, 1.06, 2, "shears", 40, 90, 0, 0.8));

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
