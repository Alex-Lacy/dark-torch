package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Gevurah's small finds: judgment's tools, and what they were used on. Fewer than other floors have. */
final class GevurahFinds {
    private GevurahFinds() {}

    private static final String BRICK = "wrathstone_bricks", STONE = "wrathstone", POLISHED = "polished_wrathstone", LOG = "emberwood_log", WOOD = "emberwood_planks", ASHES = "cinders|wrath_grit|cinders";

    static void all() {
        // ---- Cinder ----
        whole("gevurah_brand", k -> {
            // Pressed into the ground, and not cold yet.
            k.disc(0, 0, 4.4, 0, "blackstone").ring(0, 0, 3.2, 4.2, 0, "magma_block").box(-2, 0, 0, 2, 0, 0, "magma_block").box(0, 0, -3, 0, 0, 3, "magma_block").set(-2, 0, 1, "magma_block").set(2, 0, -1, "magma_block");
        });
        whole("gevurah_lava_door", k -> {
            k.ball(0, 3, -3, 7, 8, 4.4, "wrathstone|blackstone|basalt").box(-1, 9, 0, 1, 10, 2, "air").box(-1, 1, -4, 1, 3, 0, "air").box(-1, 0, -4, 1, 0, 1, BRICK).box(-1, 8, 1, 1, 8, 1, "lava").box(-2, 0, 1, 2, 0, 3, "blackstone").box(-1, 0, 2, 1, 0, 2, "lava").box(-1, 1, 1, 1, 7, 1, "lava[level=8]").set(0, 1, -1, "iron_bars").set(1, 2, -4, "shroomlight").chest(0, 1, -4, Direction.SOUTH);
        });
        add("gevurah_charcoal_tree", k -> k.bar(0, 0, 0, 1, 7, 0, 1.2, "coal_block|blackstone|coal_block").bar(1, 7, 0, 5, 12, 2, 0, "coal_block").bar(1, 6, 0, -4, 10, -1, 0, "coal_block").bar(1, 7, 0, 1, 13, -3, 0, "coal_block").bar(5, 12, 2, 7, 13, 1, 0, "coal_block").bar(-4, 10, -1, -5, 13, 0, 0, "coal_block").patch(0, 0, 5, 0, ASHES).set(0, 2, 1, "magma_block").set(1, 5, -1, "magma_block"));
        whole("gevurah_scorched_ring", k -> {
            // Something walked in a circle until it stopped being here.
            k.disc(0, 0, 7, 0, "wrath_grit");
            for (int j = 0; j < 22; j++) k.loose(Math.cos(j * Math.PI / 11) * (5.4 + j % 2 * 0.8), 1.015, Math.sin(j * Math.PI / 11) * (5.4 + j % 2 * 0.8), "black_concrete", j * 180.0 / 11, 0, 0, 0.3, 0.03, 0.62);
            k.patch(0, 0, 1.4, 0, "magma_block|blackstone");
        });

        // ---- The Field of Swords ----
        whole("gevurah_war_drum", k -> {
            k.disc(0, 0, 3, 0, STONE).ring(0, 0, 0, 1.6, 1, "red_wool").disc(0, 0, 1.6, 2, "red_wool").disc(0, 0, 1.6, 3, "white_wool");
            for (int j = 0; j < 8; j++) k.loose(Math.cos(j * 0.785) * 1.62, 2.5, Math.sin(j * 0.785) * 1.62, "gold_block", -45 * j, 0, 0, 0.08, 3, 0.2);
            k.loose(0.5, 4.1, 0.3, WOOD, 40, 0, 88, 0.12, 1.3, 0.12).loose(-0.3, 4.1, -0.4, WOOD, 120, 0, 88, 0.12, 1.3, 0.12);
        });

        // ---- The Works ----
        whole("gevurah_half_sword", k -> k.disc(0, 0, 3, 0, BRICK).set(0, 1, 0, LOG + "[axis=y]").set(0, 2, 0, "anvil[facing=east]").loose(0.1, 3.06, 0, "magma_block", 0, 0, 90, 0.22, 1.4, 0.08).loose(-0.9, 3.05, 0, "iron_block", 0, 0, 90, 0.1, 0.6, 0.08).set(2, 1, 1, "water_cauldron[level=3]").show(1.2, 1.06, 1.6, "iron_shovel", 50, 90, 0, 0.8).set(-2, 1, 0, "blast_furnace[facing=east,lit=true]").barrel(-2, 1, 1));
        whole("gevurah_whetstone", k -> k.box(-1, 0, -2, 1, 0, 2, BRICK).set(0, 1, -1, "emberwood_fence").set(0, 1, 1, "emberwood_fence").set(0, 1, 0, "water_cauldron[level=2]").set(0, 2, 0, "grindstone[face=floor,facing=east]").loose(0, 3.2, 0, "smooth_stone", 0, 45, 0, 0.24, 1.1, 1.1).loose(0, 3.2, 0, "smooth_stone", 0, 0, 0, 0.26, 1.1, 1.1).show(0.9, 1.06, 1, "iron_sword", 30, 90, 0, 0.9));
        whole("gevurah_heart_scale", k -> k.disc(0, 0, 2.6, 0, POLISHED).col(0, 0, 1, 4, "wrathstone_brick_wall").loose(0, 5.1, 0, "iron_block", 0, 0, 0, 4.2, 0.14, 0.14).loose(-2, 4.3, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(2, 4.3, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(-2, 3.5, 0, "iron_block", 0, 0, 0, 1.2, 0.1, 1.2).loose(2, 3.5, 0, "iron_block", 0, 0, 0, 1.2, 0.1, 1.2).show(-2, 3.6, 0, "feather", 30, 90, 0, 0.8).loose(2, 3.75, 0, "redstone_block", 45, 0, 45, 0.34, 0.34, 0.3));
        add("gevurah_great_bellows", k -> {
            for (int z = -6; z <= 5; z++) {
                int w = (int) Math.round(4.4 - Math.max(0, z) * 0.75), h = (int) Math.round(3 - Math.max(0, z) * 0.45 + (z < 0 ? -z * 0.35 : 0));
                k.box(-w, 1, z, w, 1, z, WOOD).box(-w, h + 2, z, w, h + 2, z, WOOD);
                for (int y = 2; y < h + 2; y++) k.set(-w + (y & 1), y, z, "brown_wool").set(w - (y & 1), y, z, "brown_wool");
            }
            k.bar(0, 2, 6, 0, 1, 10, 0.7, "iron_block").box(-4, 2, -6, 4, 5, -6, "brown_wool").box(-5, 6, -8, -5, 6, -4, LOG + "[axis=z]").set(0, 1, 11, "magma_block").box(-1, 0, 11, 1, 0, 13, "magma_block|coal_block");
        });
        whole("gevurah_great_mould", k -> {
            // For a key, by the shape of it.
            k.box(-9, 0, -4, 9, 0, 4, "sand").box(-9, 1, -4, 9, 1, 4, "smooth_sandstone").box(-9, 1, -5, 9, 2, -5, BRICK).box(-9, 1, 5, 9, 2, 5, BRICK).box(-10, 1, -5, -10, 2, 5, BRICK).box(10, 1, -5, 10, 2, 5, BRICK).disc(-5, 0, 3.4, 1, "air").disc(-5, 0, 1.4, 1, "smooth_sandstone").box(-2, 1, 0, 8, 1, 0, "air").box(5, 1, 1, 5, 1, 3, "air").box(7, 1, 1, 8, 1, 2, "air").set(2, 0, 0, "iron_block").set(-7, 0, 1, "magma_block");
        });
        whole("gevurah_blade_rack", k -> {
            k.box(-6, 0, 0, 6, 0, 1, BRICK).box(-6, 1, 0, 6, 1, 0, LOG + "[axis=x]").col(-6, 0, 1, 3, LOG + "[axis=y]").col(6, 0, 1, 3, LOG + "[axis=y]").box(-5, 3, 0, 5, 3, 0, "emberwood_fence");
            for (int j = 0; j < 7; j++) k.loose(-4.4 + j * 1.45, 2.3 + (7 - j) * 0.09, 0.66, j < 3 ? "iron_block" : j < 5 ? "waxed_exposed_copper" : "slag", 0, -12, j * j * 0.9, 0.26 + j * 0.04, 2.2 - j * 0.14, 0.07);
        });
        whole("gevurah_quench_trough", k -> k.box(-3, 0, -1, 3, 0, 1, BRICK).box(-3, 1, -1, 3, 1, 1, BRICK).box(-2, 1, 0, 2, 1, 0, "magma_block").set(-2, 2, 0, "|").set(1, 1, 0, "campfire[lit=true]").set(3, 1, 0, BRICK).show(0, 2.06, 0.9, "iron_sword", 80, 90, 0, 0.9).show(-1.4, 2.06, 1, "iron_axe", 20, 90, 0, 0.9));
        whole("gevurah_cracked_bell", k -> {
            for (int y = 1; y < 8; y++) {
                double r = y == 1 ? 4.2 : y == 2 ? 3.7 : y < 6 ? 3.2 - (y - 3) * 0.2 : y == 6 ? 2.2 : 1.2;
                k.ring(0, 0, r - 1.2, r, y, "waxed_exposed_copper|waxed_exposed_copper|waxed_exposed_cut_copper");
            }
            k.set(0, 8, 0, "waxed_exposed_copper").disc(0, 0, 0.9, 7, "waxed_exposed_copper");
            for (int y = 1; y < 7; y++) k.box(y % 3 - 1, y, 1, y % 3 - 1, y, 4, "air");
            k.disc(0, 0, 5, 0, BRICK).col(0, 0, 3, 6, "iron_chain[axis=y]").set(0, 2, 0, "iron_block");
        });
        whole("gevurah_one_gold_link", k -> {
            k.disc(0, 0, 4.4, 0, POLISHED).col(-4, 0, 1, 5, "wrathstone_pillar[axis=y]").col(4, 0, 1, 5, "wrathstone_pillar[axis=y]");
            for (int j = 0; j < 9; j++) {
                double x = -3.2 + j * 0.8, y = 3.1 + (x * x) * 0.13;
                String of = j == 5 ? "gold_block" : "iron_block";
                double up = Math.toDegrees(Math.atan(0.26 * x));
                k.loose(x, y + 0.2, 0, of, 0, j % 2 * 90, up, 0.9, 0.12, 0.12).loose(x, y - 0.2, 0, of, 0, j % 2 * 90, up, 0.9, 0.12, 0.12);
            }
        });
        whole("gevurah_smiths_apron", k -> k.disc(0, 0, 2, 0, BRICK).col(0, -1, 1, 4, LOG + "[axis=y]").loose(0, 4.2, -0.35, "iron_block", 0, 0, 0, 0.1, 0.1, 0.4).loose(0, 3.1, -0.4, "brown_wool", 0, 0, 2, 0.9, 1.7, 0.08).loose(0, 4.02, -0.42, "brown_wool", 0, 0, 2, 0.5, 0.4, 0.08).loose(0.2, 2.7, -0.34, "brown_terracotta", 0, 0, 2, 0.5, 0.4, 0.06).set(1, 1, 0, "barrel[facing=up]").show(1, 2.06, 0, "iron_ingot", 30, 90, 0, 0.6));

        // ---- Anywhere ----
        add("gevurah_rest", k -> k.rest(LOG, "red_wool"));
        whole("gevurah_fallen_pillar", k -> k.fallen("wrathstone_pillar", "chiseled_wrathstone"));
    }
}
