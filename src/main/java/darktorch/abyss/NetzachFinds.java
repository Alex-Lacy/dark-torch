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
        whole("netzach_ivy_sundial", NetzachSights::ivySundial);
        whole("netzach_nest_hands", NetzachSights::nestHands);
        whole("netzach_split_bench", NetzachSights::splitBench);
        whole("netzach_no_wall_gate", k -> k.col(-2, 0, 0, 5, BRICK).col(2, 0, 0, 5, BRICK).set(-2, 6, 0, "chiseled_travertine").set(2, 6, 0, "chiseled_travertine").box(-1, 1, 0, 1, 4, 0, "iron_bars").box(0, 1, 0, 0, 3, 0, "air").box(-1, 5, 0, 1, 5, 0, "iron_bars").box(-1, 0, -5, 1, 0, 5, "gravel|dry_moss|travertine").set(-2, 4, 1, LEAF).set(-2, 3, 1, LEAF).set(2, 5, -1, LEAF).set(3, 5, 0, LEAF));
        whole("netzach_grown_barrow", NetzachSights::grownBarrow);
        whole("netzach_potted_helmet", NetzachSights::pottedHelmet);
        whole("netzach_skull_rose", NetzachSights::skullRose);
        whole("netzach_birdbath", NetzachSights::birdbath);
        add("netzach_shaggy_topiary", k -> {
            // It was a horse. It's becoming something else.
            k.ball(0, 5, 0, 4, 2, 1.7, LEAF).bar(3, 6, 0, 5, 10, 0, 1.2, LEAF).bar(5, 10, 0, 7, 9, 0, 1, LEAF).col(-3, -1, 1, 4, LEAF).col(-3, 1, 1, 4, LEAF).col(2, -1, 1, 4, LEAF).col(2, 1, 1, 4, LEAF).bar(-4, 6, 0, -6, 2, 0, 0, LEAF);
            for (int j = 0; j < 14; j++) k.set((int) (k.roll(20 + j) * 11) - 5, 4 + (int) (k.roll(40 + j) * 6), (int) (k.roll(60 + j) * 5) - 2, LEAF);
            k.disc(0, 0, 4, 0, "gravel|dry_moss").strew(6, 0.3, GREEN);
        });
        whole("netzach_laid_tools", NetzachSights::laidTools);

        // ---- The Vintage ----
        add("netzach_split_cask", k -> {
            for (int x = -2; x <= 2; x++) for (int y = 1; y < 6; y++) for (int z = -2; z <= 2; z++) {
                double d = Math.hypot(y - 3, z);
                if (d < (Math.abs(x) == 2 ? 2.1 : 2.6) && !(d < 1.4 && Math.abs(x) < 2)) k.set(x, y, z, Math.abs(x) == 1 ? "iron_block" : "dark_oak_planks");
            }
            k.box(0, 4, -1, 0, 5, 1, "air").bar(0, 1, 0, 0, 7, 1, 0, "laurelwood_log").ball(0, 8, 1, 2, 1, 2, LEAF).patch(0, 3, 2.6, 0, "purple_terracotta|podzol");
        });
        whole("netzach_broken_cart", NetzachSights::brokenCart);
        whole("netzach_cup_wall", NetzachSights::cupWall);
        whole("netzach_crowned_scarecrow", NetzachSights::crownedScarecrow);
        whole("netzach_spilled_amphora", NetzachSights::spilledAmphora);
        whole("netzach_one_place", NetzachSights::onePlace);
        whole("netzach_treaders_boots", NetzachSights::treadersBoots);
        whole("netzach_dance_ring", k -> k.disc(0, 0, 9, 0, "dry_moss|withered_soil").ring(0, 0, 6, 7.6, 0, "coarse_dirt|podzol|rooted_dirt").col(0, 0, 1, 6, LOG + "[axis=y]").ball(0, 7, 0, 1.4, 1, 1.4, LEAF).loose(0.9, 5, 0, "purple_wool", 0, 0, 20, 0.12, 3.6, 0.03).loose(-0.9, 5, 0.3, "yellow_wool", 0, 0, -24, 0.12, 3.6, 0.03).loose(0.2, 5, 0.9, "red_wool", 90, 0, 22, 0.12, 3.6, 0.03));
        whole("netzach_pan_pipes", NetzachSights::panPipes);
        whole("netzach_stone_reveller", NetzachSights::stoneReveller);
        whole("netzach_last_bunch", NetzachSights::lastBunch);

        // ---- The Field of Victory ----
        whole("netzach_spear_helmet", NetzachSights::spearHelmet);
        whole("netzach_shield_tree", NetzachSights::shieldTree);
        whole("netzach_chariot_wheel", NetzachSights::chariotWheel);
        whole("netzach_boot_row", NetzachSights::bootRow);
        whole("netzach_bare_standard", NetzachSights::bareStandard);
        whole("netzach_wreath_pile", NetzachSights::wreathPile);
        whole("netzach_sword_cross", NetzachSights::swordCross);
        whole("netzach_bone_horse", NetzachSights::boneHorse);
        whole("netzach_drum", NetzachSights::drum);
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
