package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Gevurah's small finds: judgment's tools, and what they were used on. Fewer than other floors have. */
final class GevurahFinds {
    private GevurahFinds() {}

    private static final String BRICK = "wrathstone_bricks", STONE = "wrathstone", LOG = "emberwood_log", WOOD = "emberwood_planks", ASHES = "cinders|wrath_grit|cinders";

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

        // ---- Anywhere ----
        add("gevurah_rest", k -> k.rest(LOG, "red_wool"));
        whole("gevurah_fallen_pillar", k -> k.fallen("wrathstone_pillar", "chiseled_wrathstone"));
    }
}
