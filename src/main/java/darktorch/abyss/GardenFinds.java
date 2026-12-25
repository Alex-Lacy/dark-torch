package darktorch.abyss;

import static darktorch.abyss.FindSites.whole;

/** What stands about in Paradise. All of it is gentle, none of it is a trap, and none of it has any dust on it. */
final class GardenFinds {
    private GardenFinds() {}

    private static final String WOOD = "olive_planks", LOG = "olive_log", STONE = "palace_marble", CUT = "polished_palace_marble";

    static void all() {
        whole("paradise_ladder", k -> {
            tree(k, 0, 0, 5);
            for (int y = 1; y <= 5; y++) k.set(0, y, 1, "ladder[facing=south]");
            k.show(1.6, 1.05, 1.8, "apple", 20, 90, 0, 0.5).show(2.2, 1.05, 1.2, "apple", 80, 90, 0, 0.5);
        });
        whole("paradise_half_basket", k -> {
            k.set(0, 1, 0, "composter[level=4]");
            for (int n = 0; n < 5; n++) k.show(0.35 * Math.cos(n * 1.3), 1.72, 0.35 * Math.sin(n * 1.3), "apple", n * 70, 70, 0, 0.45);
            k.show(1.3, 1.05, 0.5, "apple", 30, 90, 0, 0.45);
        });
        whole("paradise_pruning_hook", k -> k.col(0, 0, 1, 3, LOG).set(0, 3, 1, "tripwire_hook[facing=south]").show(0, 2.6, 0.75, "iron_hoe", 0, 0, 200, 0.9).set(1, 1, 0, "short_grass|"));
        whole("paradise_sandals", k -> k.box(-1, 1, -1, 1, 1, 0, "olive_slab").show(-0.2, 1.1, 1.2, "leather_boots", 10, 90, 0, 0.55).show(0.7, 1.55, -0.4, "white_dye", 40, 90, 0, 0.35));
        // It's always full.
        whole("paradise_full_cup", k -> k.set(0, 1, 0, "palace_marble_pillar").set(0, 2, 0, "water_cauldron[level=3]").show(1.4, 1.05, 0.4, "bowl", 30, 90, 0, 0.5));
        whole("paradise_second_chair", k -> k.box(-1, 1, 0, 1, 1, 0, "olive_slab[type=top]").set(0, 1, 2, "olive_stairs[facing=south]").set(0, 1, -2, "olive_stairs[facing=north]").set(0, 2, 0, "potted_oxeye_daisy").show(0.9, 2.03, 0, "bread", 20, 90, 0, 0.5).show(-0.9, 2.03, 0, "bread", 70, 90, 0, 0.5));
        whole("paradise_carved_name", k -> {
            tree(k, 0, 0, 5);
            k.sign(0, 2, 1, "oak_wall_sign[facing=south]", "carved_name", 2);
        });
        whole("paradise_swing", k -> {
            tree(k, -3, 0, 7);
            k.box(-2, 6, 0, 3, 6, 0, LOG + "[axis=x]").col(0, 0, 3, 5, "iron_chain").col(2, 0, 3, 5, "iron_chain").box(0, 2, 0, 2, 2, 0, "olive_slab[type=top]");
        });
        // It's always noon.
        whole("paradise_true_sundial", k -> k.disc(0, 0, 2.6, 0, CUT).ring(0, 0, 2.7, 3.5, 0, STONE).set(0, 1, 0, "end_rod[facing=up]").loose(0, 1.04, -0.9, "gold_block", 0, 0, 0, 0.12, 0.06, 1.2).set(3, 1, 0, "stone_button[face=floor]").set(-3, 1, 0, "stone_button[face=floor]").set(0, 1, 3, "stone_button[face=floor]").set(0, 1, -3, "stone_button[face=floor]"));
        whole("paradise_unlit_lamp", k -> k.col(0, 0, 1, 3, "olive_fence").set(0, 4, 0, "redstone_lamp[lit=false]").set(1, 1, 0, "lily_of_the_valley").set(-1, 1, 1, "lily_of_the_valley"));
        whole("paradise_strung_harp", k -> {
            k.box(-1, 1, 0, 2, 1, 0, WOOD).col(-1, 0, 2, 5, LOG).bar(-1, 6, 0, 2, 4, 0, 0.5, LOG + "[axis=x]");
            for (int n = 0; n < 6; n++) k.loose(-0.3 + n * 0.42, 3.1 + 0.6 - n * 0.14, 0, "gold_block", 0, 0, 0, 0.035, 3.4 - n * 0.36, 0.035);
            k.set(0, 1, 2, "olive_stairs[facing=south]");
        });
        whole("paradise_little_bell", k -> k.col(-1, 0, 1, 3, "olive_fence").col(1, 0, 1, 3, "olive_fence").box(-1, 4, 0, 1, 4, 0, LOG + "[axis=x]").set(0, 3, 0, "bell[attachment=ceiling]"));
        whole("paradise_hive", k -> {
            tree(k, 0, 0, 5);
            k.set(0, 2, 1, "garden_hive[facing=south]").strew(5, 0.35, "dandelion|poppy|cornflower|oxeye_daisy|allium");
        });
        whole("paradise_bird_bath", k -> k.set(0, 0, 0, CUT).set(0, 1, 0, "palace_marble_pillar").box(-1, 2, -1, 1, 2, 1, "palace_marble_slab[type=top]").set(0, 2, 0, "water_cauldron[level=3]").show(1.2, 3.05, 0.6, "feather", 40, 90, 0, 0.4));
        // The one from Keter, mended.
        whole("paradise_mended_wheel", k -> {
            k.set(0, 0, 0, CUT);
            for (int n = 0; n < 8; n++) k.loose(Math.cos(n * Math.PI / 4) * 0.62, 1.8 + Math.sin(n * Math.PI / 4) * 0.62, 0, n == 3 ? "gold_block" : WOOD, 0, 0, n * 45 + 90, 0.54, 0.12, 0.12);
            for (int n = 0; n < 2; n++) k.loose(0, 1.8, 0, WOOD, 0, 0, n * 90, 1.2, 0.07, 0.07);
            k.loose(0.45, 1.4, 0.5, "olive_log", 0, 30, 20, 0.07, 1.1, 0.07);
        });
        whole("paradise_open_book", k -> {
            k.box(-1, 1, -1, 1, 1, 0, "olive_stairs[facing=north]").set(0, 1, 2, "lectern[facing=south]");
            k.show(0, 2.2, 2, "writable_book", 0, 60, 0, 0.7);
        });
        whole("paradise_sheaf", k -> k.set(0, 1, 0, "hay_block[axis=y]").set(0, 2, 0, "hay_block[axis=y]").set(1, 1, 0, "hay_block[axis=x]").show(1.2, 2.05, 0.1, "iron_hoe", 60, 90, 0, 0.8).strew(4, 0.3, "wheat[age=7]|wheat[age=6]|"));
        // They're yours, from the first time.
        whole("paradise_own_footprints", k -> {
            for (int n = 0; n < 7; n++) k.loose((n % 2 == 0 ? 0.22 : -0.22) + 0.4 * Math.sin(n * 0.5), 1.012, 4 - n * 1.2, "garden_loam", 8, 0, 0, 0.26, 0.02, 0.5);
        });
        whole("paradise_fishing_rod", k -> k.set(0, 1, 0, "olive_stairs[facing=north]").set(1, 1, 0, "olive_fence").show(1, 2.3, 0.1, "fishing_rod", 90, 0, -20, 1).set(-1, 1, 0, "water_cauldron[level=2]"));
        whole("paradise_flower_crown", k -> {
            k.set(0, 1, 0, "palace_marble_pillar").set(0, 2, 0, "palace_marble_slab[type=bottom]");
            String[] f = {"poppy", "dandelion", "cornflower", "oxeye_daisy", "allium", "pink_tulip", "white_tulip", "blue_orchid"};
            for (int n = 0; n < 8; n++) k.show(0.28 * Math.cos(n * Math.PI / 4), 2.56, 0.28 * Math.sin(n * Math.PI / 4), f[n], n * 45, 90, 0, 0.3);
        });

        // ---- Built ----

        // Whoever looks too long wakes up at the door.
        whole("paradise_bright_place", k -> {
            k.disc(0, 0, 11, 0, CUT + "|" + STONE).ring(0, 0, 5.6, 6.6, 0, "clean_marble_trim").disc(0, 0, 5.6, -3, "clean_marble").ring(0, 0, 5.6, 6.6, -1, "clean_marble").ring(0, 0, 5.6, 6.6, -2, "clean_marble");
            for (int y = -2; y <= 0; y++) k.disc(0, 0, 5.6, y, "brightwater");
            k.disc(0, 0, 11, 1, "air");
            for (int n = 0; n < 8; n++) {
                int x = (int) Math.round(9.4 * Math.cos((n + 0.5) * Math.PI / 4)), z = (int) Math.round(9.4 * Math.sin((n + 0.5) * Math.PI / 4));
                k.col(x, z, 1, 6, "palace_marble_pillar").set(x, 7, z, "chiseled_palace_marble");
            }
        });
        whole("paradise_garden_wall", k -> {
            for (int x = -13; x <= 13; x++) if (Math.abs(x) > 1) k.box(x, 0, 0, x, 2, 0, STONE).set(x, 3, 0, x % 4 == 0 ? "chiseled_palace_marble" : "palace_marble_slab").set(x, 1, 1, "vine[north=true]|vine[north=true]||").set(x, 2, 1, "vine[north=true]||").set(x, 1, -1, "vine[south=true]||rose_bush[half=lower]||");
            // A gate that's never shut.
            for (int s = -1; s <= 1; s += 2) k.col(s * 2, 0, 1, 4, CUT).set(s * 2, 5, 0, "clean_marble_trim").set(s, 1, 0, "oak_fence_gate[facing=" + (s < 0 ? "west" : "east") + ",open=true]");
            k.box(-1, 0, -3, 1, 0, 3, CUT + "|garden_turf").box(-1, 1, -3, 1, 2, -1, "air").box(-1, 1, 1, 1, 2, 3, "air");
        });
        whole("paradise_threshing_floor", k -> {
            k.disc(0, 0, 7, 0, CUT).ring(0, 0, 7, 7.9, 0, STONE).disc(0, 0, 8, 1, "air").patch(-2, 1, 1.8, 1, "wheat[age=7]|");
            k.set(4, 1, -3, "hay_block").set(5, 1, -3, "hay_block").set(4, 2, -3, "hay_block").set(4, 1, -4, "hay_block[axis=x]").show(1.5, 1.05, 2, "iron_hoe", 30, 90, 0, 1).col(6, 4, 1, 2, "olive_fence").show(5.6, 1.6, 4, "wheat", 0, 20, 0, 0.9);
        });
        // Netzach's again, and nobody has ever trodden anything in this one.
        whole("paradise_clean_press", k -> {
            k.box(-5, 0, -4, 5, 0, 4, CUT).box(-4, 1, -3, 1, 1, 3, STONE).box(-3, 1, -2, 0, 1, 2, "air").box(-3, 0, -2, 0, 0, 2, "clean_marble").set(1, 1, 0, "palace_marble_slab").box(2, 1, -1, 4, 1, 1, STONE).set(3, 1, 0, "cauldron");
            for (int[] at : new int[][] {{-5, -4}, {5, -4}, {-5, 4}, {5, 4}}) k.col(at[0], at[1], 1, 4, LOG);
            k.box(-5, 5, -4, 5, 5, -4, LOG + "[axis=x]").box(-5, 5, 4, 5, 5, 4, LOG + "[axis=x]");
            for (int x = -4; x <= 4; x += 2) k.box(x, 5, -3, x, 5, 3, LOG + "[axis=z]");
            k.box(-5, 6, -4, 5, 6, 4, "oak_leaves[persistent=true]|azalea_leaves[persistent=true]||");
        });
        whole("paradise_dovecote", k -> {
            for (int y = 0; y <= 7; y++) k.ring(0, 0, 2.5, 3.6, y, y == 0 || y == 5 ? CUT : STONE);
            k.disc(0, 0, 2.5, 0, CUT).box(0, 1, 3, 0, 2, 3, "air").disc(0, 0, 4.4, 8, "olive_slab").disc(0, 0, 3.2, 9, WOOD).disc(0, 0, 2, 10, WOOD).set(0, 11, 0, "olive_fence").set(0, 12, 0, "lightning_rod");
            for (int n = 0; n < 8; n++) for (int y = 4; y <= 6; y += 2) k.set((int) Math.round(3 * Math.cos(n * Math.PI / 4)), y, (int) Math.round(3 * Math.sin(n * Math.PI / 4)), "air");
            k.show(1, 1.05, 1, "feather", 20, 90, 0, 0.4);
        });
        // "Every man under his vine and under his fig tree."
        whole("paradise_fig_bench", k -> {
            k.box(0, 0, -1, 1, 6, 0, "dark_oak_log").ball(0.5, 8, -0.5, 5.4, 2.8, 5, "dark_oak_leaves[persistent=true]").box(0, 1, -1, 1, 7, 0, "dark_oak_log[axis=y]");
            for (int n = 0; n < 9; n++) k.set((int) Math.round(3.4 * Math.cos(n * 0.7)), 5, (int) Math.round(3.2 * Math.sin(n * 0.7)), "garden_fruit[sort=2]|");
            k.box(-1, 1, 2, 2, 1, 2, "olive_stairs[facing=north]").set(-2, 1, 2, "olive_slab").set(3, 1, 2, "olive_slab").show(3, 1.55, 2, "bread", 30, 90, 0, 0.5);
        });
    }

    private static void tree(Kit k, int x, int z, int high) {
        k.ball(x, high + 1, z, 3.4, 2.4, 3.4, "oak_leaves[persistent=true]|oak_leaves[persistent=true]|flowering_azalea_leaves[persistent=true]").col(x, z, 0, high + 1, "oak_log");
    }
}
