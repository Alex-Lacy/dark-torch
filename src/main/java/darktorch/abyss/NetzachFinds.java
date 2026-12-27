package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Netzach's small finds: everything somebody put down, and what has grown through it. */
final class NetzachFinds {
    private NetzachFinds() {}

    private static final String BRICK = "travertine_bricks", STONE = "polished_travertine", MOSS = "dry_moss|withered_soil|dry_moss", LOG = "laurelwood_log", WOOD = "laurelwood_planks", LEAF = "bramble_hedge", HEDGE = "bramble_hedge", GREEN = "dead_rose|briar|", BRONZE = "waxed_weathered_copper";

    private static void vine(Kit k, int x, int z, int y0, int y1) {
        k.col(x, z, y0, y1, "dead_vine|dead_vine|");
    }

    static void all() {
        // ---- The Garden ----
        add("netzach_ivy_sundial", k -> k.disc(0, 0, 3.4, 0, STONE).ring(0, 0, 2.4, 3.4, 0, MOSS).col(0, 0, 1, 1, "travertine_brick_wall").loose(0, 2.05, 0, "polished_travertine", 0, 0, 0, 1.4, 0.12, 1.4).loose(0, 2.4, 0.1, BRONZE, 0, 40, 0, 0.06, 0.9, 0.4).loose(0.2, 2, 0.3, "bramble_hedge", 0, 0, 0, 1, 0.5, 1).loose(-0.4, 1.4, 0, "bramble_hedge", 20, 0, 0, 0.8, 1, 0.7).strew(4, 0.4, GREEN));
        whole("netzach_nest_hands", k -> k.disc(0, 0, 2.4, 0, BRICK).set(0, 1, 0, "chiseled_travertine").loose(0, 2.9, 0, "calcite", 0, 0, 0, 0.7, 1.8, 0.45).loose(0, 4.1, 0, "calcite", 0, 14, 0, 0.5, 0.55, 0.5).loose(-0.35, 3, 0.45, "calcite", 0, -72, 8, 0.2, 1, 0.22).loose(0.35, 3, 0.45, "calcite", 0, -72, -8, 0.2, 1, 0.22).loose(0, 3.22, 0.95, "hay_block", 20, 0, 0, 0.66, 0.24, 0.66).strew(5, 0.3, GREEN));
        add("netzach_split_bench", k -> k.box(-3, 0, -1, 3, 0, 1, BRICK).set(-2, 1, 0, "travertine_brick_stairs[facing=south]").set(-1, 1, 0, "travertine_brick_stairs[facing=south]").set(1, 1, 0, "travertine_brick_stairs[facing=south]").set(3, 1, 0, "travertine_brick_stairs[facing=south]").bar(0, 0, -5, 0, 2, 0, 0.6, "laurelwood_log").bar(0, 2, 0, 1, 0, 4, 0, "laurelwood_log").set(2, 1, 0, "travertine_brick_slab").strew(5, 0.3, GREEN));
        whole("netzach_no_wall_gate", k -> k.col(-2, 0, 0, 5, BRICK).col(2, 0, 0, 5, BRICK).set(-2, 6, 0, "chiseled_travertine").set(2, 6, 0, "chiseled_travertine").box(-1, 1, 0, 1, 4, 0, "iron_bars").box(0, 1, 0, 0, 3, 0, "air").box(-1, 5, 0, 1, 5, 0, "iron_bars").box(-1, 0, -5, 1, 0, 5, "gravel|dry_moss|travertine").set(-2, 4, 1, LEAF).set(-2, 3, 1, LEAF).set(2, 5, -1, LEAF).set(3, 5, 0, LEAF));
        whole("netzach_grown_barrow", k -> k.loose(0, 1.7, 0, WOOD, 0, 0, 0, 1.1, 0.1, 1.4).loose(-0.55, 1.95, 0, WOOD, 0, 0, 14, 0.08, 0.6, 1.4).loose(0.55, 1.95, 0, WOOD, 0, 0, -14, 0.08, 0.6, 1.4).loose(0, 1.95, 0.7, WOOD, 0, 20, 0, 1.2, 0.6, 0.08).loose(0, 1.35, 1, "iron_block", 0, 0, 0, 0.12, 0.7, 0.7).loose(0, 1.35, 1, "iron_block", 0, 45, 0, 0.12, 0.7, 0.7).loose(-0.4, 1.7, -1.1, WOOD, 0, 90, 0, 0.09, 1.7, 0.09).loose(0.4, 1.7, -1.1, WOOD, 0, 90, 0, 0.09, 1.7, 0.09).col(0, 0, 1, 1, LOG + "[axis=y]").col(0, 0, 2, 5, LOG + "[axis=y]").ball(0, 6, 0, 2, 1.5, 2, "bramble_hedge|").strew(5, 0.4, GREEN));
        whole("netzach_potted_helmet", k -> k.set(0, 1, 0, "chiseled_travertine").loose(0, 2.4, 0, "iron_block", 0, 0, 0, 0.8, 0.7, 0.86).loose(0, 2.8, -0.02, "iron_block", 0, 0, 0, 0.56, 0.2, 0.6).loose(0, 3.2, 0, "dead_bush", 20, 0, 0, 0.7, 0.8, 0.7).strew(4, 0.3, GREEN));
        whole("netzach_skull_rose", k -> k.disc(0, 0, 1.6, 0, "dry_moss").set(0, 1, 0, "skeleton_skull[rotation=1]").loose(0.05, 1.7, 0, "green_wool", 0, 0, 12, 0.06, 0.8, 0.06).loose(-0.05, 2.15, 0, "red_wool", 20, 0, 12, 0.34, 0.26, 0.34).loose(-0.05, 2.25, 0, "red_wool", 60, 0, 12, 0.24, 0.24, 0.24).loose(0.2, 1.75, 0.05, "green_wool", 0, 0, -50, 0.05, 0.3, 0.16).strew(4, 0.35, "dead_rose|short_grass"));
        add("netzach_birdbath", k -> k.disc(0, 0, 2, 0, STONE).col(0, 0, 1, 1, "travertine_pillar[axis=y]").set(0, 2, 0, "travertine_brick_wall").loose(0, 3.1, 0, "polished_travertine", 0, 0, 0, 1.7, 0.16, 1.7).loose(0, 3.25, 0.8, "polished_travertine", 0, 0, 0, 1.7, 0.16, 0.12).loose(0, 3.25, -0.8, "polished_travertine", 0, 0, 0, 1.7, 0.16, 0.12).loose(0.8, 3.25, 0, "polished_travertine", 0, 0, 0, 0.12, 0.16, 1.7).loose(-0.8, 3.25, 0, "polished_travertine", 0, 0, 0, 0.12, 0.16, 1.7).loose(0, 3.5, 0, "dead_bush", 0, 0, 0, 0.7, 0.7, 0.7).strew(4, 0.4, GREEN));
        add("netzach_shaggy_topiary", k -> {
            // It was a horse. It's becoming something else.
            k.ball(0, 5, 0, 4, 2, 1.7, LEAF).bar(3, 6, 0, 5, 10, 0, 1.2, LEAF).bar(5, 10, 0, 7, 9, 0, 1, LEAF).col(-3, -1, 1, 4, LEAF).col(-3, 1, 1, 4, LEAF).col(2, -1, 1, 4, LEAF).col(2, 1, 1, 4, LEAF).bar(-4, 6, 0, -6, 2, 0, 0, LEAF);
            for (int j = 0; j < 14; j++) k.set((int) (k.roll(20 + j) * 11) - 5, 4 + (int) (k.roll(40 + j) * 6), (int) (k.roll(60 + j) * 5) - 2, LEAF);
            k.disc(0, 0, 4, 0, "gravel|dry_moss").strew(6, 0.3, GREEN);
        });
        whole("netzach_laid_tools", k -> k.box(-3, 0, 0, 3, 0, 1, STONE).show(-2.4, 1.06, 0.3, "iron_hoe", 0, 90, 0, 1).show(-1.3, 1.06, 0.3, "iron_shovel", 0, 90, 0, 1).show(-0.2, 1.06, 0.3, "shears", 0, 90, 0, 0.8).show(0.9, 1.06, 0.3, "bucket", 0, 90, 0, 0.7).show(2, 1.06, 0.3, "wheat_seeds", 0, 90, 0, 0.6).set(0, 1, -2, "composter[level=6]").barrel(1, 1, -2).strew(5, 0.3, GREEN));

        // ---- The Vintage ----
        add("netzach_split_cask", k -> {
            for (int x = -2; x <= 2; x++) for (int y = 1; y < 6; y++) for (int z = -2; z <= 2; z++) {
                double d = Math.hypot(y - 3, z);
                if (d < (Math.abs(x) == 2 ? 2.1 : 2.6) && !(d < 1.4 && Math.abs(x) < 2)) k.set(x, y, z, Math.abs(x) == 1 ? "iron_block" : "dark_oak_planks");
            }
            k.box(0, 4, -1, 0, 5, 1, "air").bar(0, 1, 0, 0, 7, 1, 0, "laurelwood_log").ball(0, 8, 1, 2, 1, 2, LEAF).patch(0, 3, 2.6, 0, "purple_terracotta|podzol");
        });
        whole("netzach_broken_cart", k -> {
            k.loose(0, 1.9, 0, WOOD, 0, 0, -9, 1.7, 0.14, 3).loose(-0.85, 2.3, 0, WOOD, 0, 0, -9, 0.1, 0.7, 3).loose(0.85, 2, 0, WOOD, 0, 0, -9, 0.1, 0.7, 3);
            for (int j = 0; j < 4; j++) k.loose(-1.1, 1.7, 0.4, LOG, 0, 45 * j, -9, 0.16, 1.6, 0.16);
            for (int j = 0; j < 4; j++) k.loose(2.2, 1.12, 1, LOG, 45 * j, 90, 0, 0.16, 1.6, 0.16);
            k.loose(0.2, 2.5, 0.7, "hay_block", 10, 0, -9, 0.8, 0.8, 0.8).loose(-0.3, 2.6, -0.5, "hay_block", 40, 0, -9, 0.8, 0.8, 0.8).loose(0.2, 2.95, 0.7, "purple_wool", 10, 0, -9, 0.6, 0.2, 0.6).loose(-0.3, 3.05, -0.5, "purple_wool", 40, 0, -9, 0.6, 0.2, 0.6).loose(0, 1.6, 2.6, LOG, 0, 78, 0, 0.12, 2.4, 0.12).barrel(-3, 1, 0).patch(0, 0, 4, 0, "coarse_dirt|podzol");
        });
        whole("netzach_cup_wall", k -> {
            k.box(-4, 1, 0, 4, 1, 0, BRICK).box(-4, 2, 0, 4, 2, 0, "travertine_brick_slab");
            for (int j = 0; j < 8; j++) k.loose(-3.5 + j, 2.66, 0, "waxed_copper_block", 0, j == 5 ? 90 : 0, 0, 0.22, 0.3, 0.22);
            k.set(-4, 1, 1, "dead_vine").patch(0, 1, 3, 0, "podzol|coarse_dirt").strew(5, 0.25, GREEN);
        });
        whole("netzach_crowned_scarecrow", k -> k.patch(0, 0, 5, 0, "farmland|coarse_dirt").loose(0, 2.4, 0, LOG, 0, 0, 0, 0.18, 2.8, 0.18).loose(0, 3, 0, LOG, 0, 0, 0, 2.4, 0.16, 0.16).loose(0, 2.8, 0, "purple_wool", 0, 0, 0, 1, 1.3, 0.5).loose(-0.8, 2.95, 0, "purple_wool", 0, 0, 6, 0.9, 0.4, 0.4).loose(0.8, 2.95, 0, "purple_wool", 0, 0, -6, 0.9, 0.4, 0.4).loose(0, 3.85, 0, "hay_block", 0, 8, 5, 0.66, 0.66, 0.66).loose(0, 4.2, 0, "bramble_hedge", 0, 8, 5, 0.9, 0.22, 0.9).loose(0.36, 4.1, 0.36, "purple_wool", 0, 0, 0, 0.18, 0.24, 0.18));
        whole("netzach_spilled_amphora", k -> {
            double[] w = {0.5, 0.9, 1.15, 1.2, 1, 0.7, 0.4, 0.4, 0.6};
            for (int j = 0; j < w.length; j++) k.loose(-1.4 + j * 0.32, 1.6 - Math.max(0, j - 4) * 0.03, 0, j == 3 ? "black_terracotta" : "orange_terracotta", 0, 0, -3, 0.33, w[j], w[j]);
            k.patch(4, 0, 2.6, 0, "purple_terracotta|podzol|purple_terracotta").strew(2, 0, "air").set(4, 1, 0, "poppy");
        });
        whole("netzach_one_place", k -> {
            for (int x = -4; x <= 4; x += 4) k.set(x, 1, 0, "laurelwood_fence");
            k.box(-5, 2, 0, 5, 2, 0, "laurelwood_slab[type=bottom]").show(0, 2.56, 0, "bowl", 0, 90, 0, 0.6).loose(0.5, 2.7, -0.1, "waxed_copper_block", 0, 0, 0, 0.22, 0.34, 0.22).show(-0.5, 2.56, 0, "bread", 80, 90, 0, 0.6).set(0, 1, 1, "laurelwood_stairs[facing=south]").set(3, 2, 0, "laurelwood_slab").strew(6, 0.25, GREEN);
        });
        whole("netzach_treaders_boots", k -> {
            k.disc(0, 0, 2.4, 0, STONE).ring(0, 0, 1.6, 2.4, 1, "laurelwood_slab|laurelwood_slab").disc(0, 0, 1.5, 0, "purple_terracotta");
            for (int s = 0; s < 2; s++) k.loose(3.4 + s * 0.4, 1.1, 0.2, "brown_wool", 12, 0, 0, 0.24, 0.18, 0.56).loose(3.4 + s * 0.4, 1.36, 0, "purple_wool", 12, 0, 0, 0.24, 0.44, 0.22);
        });
        whole("netzach_dance_ring", k -> k.disc(0, 0, 9, 0, "dry_moss|withered_soil").ring(0, 0, 6, 7.6, 0, "coarse_dirt|podzol|rooted_dirt").col(0, 0, 1, 6, LOG + "[axis=y]").ball(0, 7, 0, 1.4, 1, 1.4, LEAF).loose(0.9, 5, 0, "purple_wool", 0, 0, 20, 0.12, 3.6, 0.03).loose(-0.9, 5, 0.3, "yellow_wool", 0, 0, -24, 0.12, 3.6, 0.03).loose(0.2, 5, 0.9, "red_wool", 90, 0, 22, 0.12, 3.6, 0.03));
        whole("netzach_pan_pipes", k -> {
            k.ball(0, 0, 0, 2.6, 2.4, 2, "travertine|moss_block");
            for (int j = 0; j < 6; j++) k.loose(-0.35 + j * 0.14, 2.56, 0.1 - j * 0.05, "bamboo_planks", 0, 90, 0, 0.12, 0.9 - j * 0.11, 0.12);
            k.loose(0, 2.6, -0.2, "brown_wool", 0, 0, 0, 0.9, 0.05, 0.12).strew(5, 0.3, GREEN);
        });
        whole("netzach_stone_reveller", k -> k.disc(0, 0, 2.6, 0, MOSS).loose(0, 1.3, 0, "calcite", 20, 0, 0, 0.7, 0.45, 1.7).loose(0.38, 1.5, 1, "calcite", 40, 0, 0, 0.5, 0.5, 0.5).loose(0.5, 1.8, 1.1, "bramble_hedge", 40, 0, 0, 0.66, 0.16, 0.66).loose(-0.5, 1.2, 0.5, "calcite", 70, 90, 0, 0.2, 0.9, 0.2).loose(-1, 1.16, 0.8, "waxed_copper_block", 0, 90, 30, 0.24, 0.34, 0.24).loose(-0.4, 1.2, -1.2, "calcite", 25, 90, 0, 0.24, 1.1, 0.26).loose(0.1, 1.2, -1.2, "calcite", 5, 90, 0, 0.24, 1.1, 0.26).patch(-1, 1, 1.2, 0, "purple_terracotta").strew(5, 0.3, GREEN));
        whole("netzach_last_bunch", k -> k.patch(0, 0, 4, 0, "coarse_dirt|podzol").loose(0, 2.2, 0, LOG, 0, 0, 3, 0.16, 2.6, 0.16).loose(0.1, 3.1, 0.1, "bramble_hedge", 10, 0, 0, 1.1, 0.5, 0.9).loose(0.3, 2.7, 0.35, "purple_wool", 0, 0, 0, 0.3, 0.24, 0.3).loose(0.3, 2.5, 0.35, "purple_wool", 30, 0, 0, 0.24, 0.24, 0.24).loose(0.3, 2.3, 0.35, "purple_wool", 0, 0, 0, 0.13, 0.2, 0.13));

        // ---- The Field of Victory ----
        whole("netzach_spear_helmet", k -> k.disc(0, 0, 2, 0, "coarse_dirt|dry_moss").loose(0, 2.5, 0, WOOD, 0, 0, 5, 0.1, 3.2, 0.1).show(-0.15, 4.2, 0, "golden_helmet", 0, 0, 0, 1).loose(-0.4, 3.6, 0, "red_wool", 10, 0, 0, 0.5, 0.9, 0.03).strew(5, 0.3, "tall_dry_grass|short_dry_grass"));
        whole("netzach_shield_tree", k -> {
            k.bar(0, 0, 0, 0, 6, 0, 0, "olive_log[axis=y]").bar(0, 5, 0, 2, 7, 1, 0, "olive_log[axis=y]").bar(0, 6, 0, -2, 9, -1, 0, "olive_log[axis=y]");
            for (int j = 0; j < 8; j++) k.loose(Math.cos(j * 0.785) * 0.8, 2.6 + Math.sin(j * 0.785) * 0.8, 0.1, j % 2 == 0 ? BRONZE : "waxed_copper_block", 0, 0, 45 * j, 0.7, 0.7, 0.14);
        });
        whole("netzach_chariot_wheel", k -> {
            for (int j = 0; j < 12; j++) k.loose(Math.cos(j * 0.5236) * 1.3, 2.2 + Math.sin(j * 0.5236) * 1.3, 0.25 * Math.sin(j * 0.5236), BRONZE, 0, -11, 30 * j, 0.18, 0.74, 0.2);
            for (int j = 0; j < 3; j++) k.loose(0, 2.2, 0, WOOD, 0, -11, 60 * j, 0.12, 2.5, 0.12);
            k.loose(0, 2.2, 0, BRONZE, 0, -11, 0, 0.4, 0.4, 0.5).disc(0, 0, 2.6, 0, "coarse_dirt|dry_moss").set(1, 1, 0, "travertine_slab").strew(5, 0.3, "tall_dry_grass|short_dry_grass");
        });
        whole("netzach_boot_row", k -> {
            k.box(-6, 0, 0, 6, 0, 0, STONE);
            for (int j = 0; j < 9; j++) for (int s = 0; s < 2; s++) if (j != 5 || s == 0) k.loose(-5.4 + j * 1.3 + s * 0.32, 1.1, 0.1, "brown_wool", 0, 0, 0, 0.24, 0.18, 0.54).loose(-5.4 + j * 1.3 + s * 0.32, 1.38, -0.08, "brown_wool", 0, j == 3 ? 20 : 0, 0, 0.24, 0.46, 0.2);
            k.strew(6, 0.2, "short_dry_grass");
        });
        whole("netzach_bare_standard", k -> k.disc(0, 0, 1.6, 0, STONE).loose(0, 4.2, 0, BRONZE, 0, 0, 4, 0.14, 6.6, 0.14).loose(-0.25, 7, 0, BRONZE, 0, 0, 4, 2, 0.12, 0.12).loose(-0.25, 7.8, 0, "gold_block", 0, 0, 4, 0.7, 0.5, 0.14).loose(-0.9, 6.4, 0, "red_wool", 0, 0, 4, 0.12, 1.2, 0.03).loose(0.5, 6.7, 0, "red_wool", 0, 0, 4, 0.18, 0.6, 0.03).strew(5, 0.3, "tall_dry_grass|short_dry_grass"));
        whole("netzach_wreath_pile", k -> {
            k.disc(0, 0, 2.6, 0, STONE);
            for (int n = 0; n < 9; n++) {
                double x = Math.cos(n * 2.4) * (1.3 - n * 0.12), z = Math.sin(n * 2.4) * (1.3 - n * 0.12), y = 1.08 + n * 0.12;
                for (int j = 0; j < 6; j++) k.loose(x + Math.cos(j * 1.047) * 0.38, y, z + Math.sin(j * 1.047) * 0.38, n % 3 == 0 ? "brown_wool" : "bramble_hedge", -60 * j, 0, n * 5 % 14, 0.16, 0.12, 0.4);
            }
        });
        whole("netzach_sword_cross", k -> k.ball(0, 0, 0, 2.4, 1.8, 2, "travertine|dry_moss|coarse_dirt").loose(0, 2.8, 0, "iron_block", 0, 0, 3, 0.3, 1.8, 0.07).loose(-0.05, 3.72, 0, BRONZE, 0, 0, 3, 1.1, 0.16, 0.16).loose(-0.07, 4.1, 0, "brown_wool", 0, 0, 3, 0.14, 0.6, 0.14).loose(-0.05, 3.72, 0.1, "bramble_hedge", 0, 0, 10, 0.7, 0.5, 0.1).strew(4, 0.3, "short_dry_grass|dead_rose"));
        whole("netzach_bone_horse", k -> {
            String b = "bone_block";
            k.loose(0, 2.9, 0, b, 0, 90, 0, 0.24, 2.4, 0.24);
            for (int j = 0; j < 5; j++) k.loose(0.36, 2.5, -0.5 + j * 0.34, b, 0, 0, 14, 0.09, 0.9, 0.14).loose(-0.36, 2.5, -0.5 + j * 0.34, b, 0, 0, -14, 0.09, 0.9, 0.14);
            for (int x = -1; x <= 1; x += 2) k.loose(x * 0.3, 1.8, 1, b, 0, 4, 0, 0.16, 1.7, 0.16).loose(x * 0.3, 1.8, -1, b, 0, -4, 0, 0.16, 1.7, 0.16);
            k.loose(0, 3.4, 1.45, b, 0, 35, 0, 0.2, 1.3, 0.22).loose(0, 3.9, 2, b, 0, 20, 0, 0.34, 0.4, 0.95).loose(0, 3.85, 2.2, "brown_wool", 0, 20, 0, 0.4, 0.5, 0.08).loose(0, 2.75, 0.7, "brown_wool", 0, 0, 0, 0.9, 1, 0.12).loose(0.5, 2.2, -1.2, "brown_wool", 0, 80, 0, 0.06, 3, 0.06).loose(-0.5, 2.2, -1.2, "brown_wool", 0, 80, 0, 0.06, 3, 0.06).disc(0, 0, 3, 0, "coarse_dirt|dry_moss").strew(5, 0.3, "tall_dry_grass|short_dry_grass");
        });
        whole("netzach_drum", k -> k.disc(0, 0, 2, 0, STONE).disc(0, 0, 0.9, 1, "yellow_wool").loose(0, 1.5, 0, "yellow_wool", 45, 0, 0, 1.2, 0.98, 1.2).loose(0, 2.04, 0, "white_wool", 45, 0, 0, 1.24, 0.1, 1.24).loose(0, 2.04, 0, "white_wool", 0, 0, 0, 1.24, 0.1, 1.24).loose(0.8, 1.06, 0.9, WOOD, 40, 90, 0, 0.1, 0.9, 0.1).strew(4, 0.3, "short_dry_grass"));
        add("netzach_victory_column", k -> {
            k.box(-9, 0, -2, -5, 0, 2, BRICK).box(-8, 1, -1, -6, 3, 1, "travertine_pillar[axis=y]").set(-6, 3, 1, "air");
            k.box(-3, 1, -1, 1, 3, 1, "travertine_pillar[axis=x]").box(3, 1, 0, 7, 3, 2, "travertine_pillar[axis=x]").box(8, 1, -1, 8, 3, 3, "chiseled_travertine").bar(9, 1, 1, 11, 2, 2, 0.8, "gold_block").bar(11, 2, 2, 11, 1, 5, 0, "gold_block").bar(11, 2, 2, 12, 1, 0, 0, "gold_block").strew(9, 0.2, "tall_dry_grass|short_dry_grass");
        });
        whole("netzach_tent_pegs", k -> {
            k.disc(0, 0, 4.4, 0, "coarse_dirt|dry_moss|coarse_dirt").set(0, 1, 0, "campfire[lit=false]");
            for (int j = 0; j < 9; j++) k.loose(Math.cos(j * 0.698) * 4.4, 1.2, Math.sin(j * 0.698) * 4.4, WOOD, -40 * j, 0, 24, 0.12, 0.7, 0.12).loose(Math.cos(j * 0.698) * 4.1, 1.12, Math.sin(j * 0.698) * 4.1, "white_wool", -40 * j, 0, 60, 0.04, 0.7, 0.04);
        });
        add("netzach_one_leaf", k -> k.bar(0, 0, 0, 1, 4, 0, 1.1, "olive_log[axis=y]").bar(1, 4, 0, 4, 8, 2, 0, "olive_log[axis=y]").bar(1, 4, 0, -2, 8, -1, 0, "olive_log[axis=y]").bar(1, 4, 0, 1, 9, -3, 0, "olive_log[axis=y]").bar(4, 8, 2, 6, 9, 1, 0, "olive_log[axis=x]").loose(-2.4, 8.7, -0.6, "olive_leaves", 20, 0, 30, 0.5, 0.4, 0.5).ring(0, 0, 4, 5, 1, "|travertine_slab|"));

        // ---- Anywhere ----
        whole("netzach_arch", k -> {
            k.arch(BRICK, "chiseled_travertine", "travertine_brick_stairs");
            k.box(-6, 3, -1, -6, 6, 1, LEAF + "|" + LEAF + "|").box(-6, 9, -1, -4, 12, 1, LEAF + "|").box(5, 2, 2, 5, 5, 2, LEAF).box(-2, 13, -1, 1, 13, 1, LEAF + "|").strew(7, 0.4, GREEN);
            vine(k, -1, 0, 5, 10);
            vine(k, 1, 0, 8, 10);
        });
        whole("netzach_waymark", k -> k.waymark(STONE, "travertine_brick_wall", LEAF, "laurelwood_planks").set(0, 3, 1, LEAF).set(1, 2, 0, LEAF).strew(4, 0.4, GREEN));
        add("netzach_rest", k -> k.rest(LOG, "green_wool").strew(5, 0.3, GREEN));
        whole("netzach_fallen_pillar", k -> k.fallen("travertine_pillar", "chiseled_travertine").strew(9, 0.3, GREEN));
    }
}
