package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;


/** Netzach's small finds: everything somebody put down, and what has grown through it. */
final class NetzachFinds {
    private NetzachFinds() {}

    private static final String BRICK = "travertine_bricks", STONE = "polished_travertine", LOG = "laurelwood_log", WOOD = "laurelwood_planks", LEAF = "bramble_hedge", GREEN = "dead_rose|briar|", BRONZE = "waxed_weathered_copper";

    static void all() {
        // ---- The Garden ----
        whole("netzach_no_wall_gate", k -> k.col(-2, 0, 0, 5, BRICK).col(2, 0, 0, 5, BRICK).set(-2, 6, 0, "chiseled_travertine").set(2, 6, 0, "chiseled_travertine").box(-1, 1, 0, 1, 4, 0, "iron_bars").box(0, 1, 0, 0, 3, 0, "air").box(-1, 5, 0, 1, 5, 0, "iron_bars").box(-1, 0, -5, 1, 0, 5, "gravel|dry_moss|travertine").set(-2, 4, 1, LEAF).set(-2, 3, 1, LEAF).set(2, 5, -1, LEAF).set(3, 5, 0, LEAF));
        add("netzach_shaggy_topiary", k -> {
            // It was a horse. It's becoming something else.
            k.ball(0, 5, 0, 4, 2, 1.7, LEAF).bar(3, 6, 0, 5, 10, 0, 1.2, LEAF).bar(5, 10, 0, 7, 9, 0, 1, LEAF).col(-3, -1, 1, 4, LEAF).col(-3, 1, 1, 4, LEAF).col(2, -1, 1, 4, LEAF).col(2, 1, 1, 4, LEAF).bar(-4, 6, 0, -6, 2, 0, 0, LEAF);
            for (int j = 0; j < 14; j++) k.set((int) (k.roll(20 + j) * 11) - 5, 4 + (int) (k.roll(40 + j) * 6), (int) (k.roll(60 + j) * 5) - 2, LEAF);
            k.disc(0, 0, 4, 0, "gravel|dry_moss").strew(6, 0.3, GREEN);
        });

        // ---- The Vintage ----
        add("netzach_split_cask", k -> {
            for (int x = -2; x <= 2; x++) for (int y = 1; y < 6; y++) for (int z = -2; z <= 2; z++) {
                double d = Math.hypot(y - 3, z);
                if (d < (Math.abs(x) == 2 ? 2.1 : 2.6) && !(d < 1.4 && Math.abs(x) < 2)) k.set(x, y, z, Math.abs(x) == 1 ? "iron_block" : "dark_oak_planks");
            }
            k.box(0, 4, -1, 0, 5, 1, "air").bar(0, 1, 0, 0, 7, 1, 0, "laurelwood_log").ball(0, 8, 1, 2, 1, 2, LEAF).patch(0, 3, 2.6, 0, "purple_terracotta|podzol");
        });
        whole("netzach_dance_ring", k -> k.disc(0, 0, 9, 0, "dry_moss|withered_soil").ring(0, 0, 6, 7.6, 0, "coarse_dirt|podzol|rooted_dirt").col(0, 0, 1, 6, LOG + "[axis=y]").ball(0, 7, 0, 1.4, 1, 1.4, LEAF).loose(0.9, 5, 0, "purple_wool", 0, 0, 20, 0.12, 3.6, 0.03).loose(-0.9, 5, 0.3, "yellow_wool", 0, 0, -24, 0.12, 3.6, 0.03).loose(0.2, 5, 0.9, "red_wool", 90, 0, 22, 0.12, 3.6, 0.03));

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
        add("netzach_rest", k -> k.rest(LOG, "green_wool").strew(5, 0.3, GREEN));
        whole("netzach_fallen_pillar", k -> k.fallen("travertine_pillar", "chiseled_travertine").strew(9, 0.3, GREEN));
    }
}
