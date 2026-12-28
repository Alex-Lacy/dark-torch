package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Binah's small finds: what the grieving leave, and what is left of them. */
final class BinahFinds {
    private BinahFinds() {}

    private static final String BRICK = "nightstone_bricks", STONE = "nightstone", SOIL = "gravesoil", WOOD = "ebonwood_planks", LOG = "ebonwood_log";

    private static void willow(Kit k, int h, double r) {
        k.bar(0, 0, 0, 1, h, 1, 0.9, LOG + "[axis=y]");
        for (int j = 0; j < 9; j++) {
            double a = j * 0.7, x = 1 + Math.cos(a) * r, z = 1 + Math.sin(a) * r;
            k.bar(1, h, 1, x, h + 1 - j % 2, z, 0, LOG + "[axis=x]");
            for (int d = 0; d < 3 + j * 5 % 4; d++) k.set((int) Math.round(x), h - d - j % 2, (int) Math.round(z), "dark_oak_leaves[persistent=true]");
        }
        k.ball(1, h + 1, 1, r * 0.9, 1.6, r * 0.9, "dark_oak_leaves[persistent=true]|dark_oak_leaves[persistent=true]|");
    }

    static void all() {
        // ---- The Yards ----
        whole("binah_yew_seat", k -> {
            k.bar(0, 0, 0, 0, 8, 0, 1.6, LOG + "[axis=y]").ball(0, 9, 0, 5.4, 3.4, 5.4, "dark_oak_leaves[persistent=true]").ball(0, 7, 0, 6, 1.4, 6, "dark_oak_leaves[persistent=true]|").box(-1, 1, 2, 1, 2, 2, "air").set(0, 1, 1, "air").set(0, 2, 1, "air").set(0, 1, 0, "ebonwood_stairs[facing=north]").set(0, 2, 0, "air");
        });

        // ---- The Shore ----
        whole("binah_sea_bench", k -> {
            willow(k, 7, 3.6);
            k.box(-1, 1, 4, 1, 1, 4, "ebonwood_stairs[facing=north]");
        });
        whole("binah_upturned_boat", k -> {
            for (int z = -4; z <= 4; z++) {
                double w = 2.1 * Math.sqrt(Math.max(0, 1 - z * z / 22.0));
                for (int x = -2; x <= 2; x++) if (Math.abs(x) <= w) k.set(x, 1 + (Math.abs(x) + 0.5 > w ? 0 : 1), z, WOOD);
                k.set(0, 3, z, Math.abs(z) < 4 ? "ebonwood_slab[type=bottom]" : "");
            }
            k.box(-1, 1, -2, 1, 1, 2, "air").chest(0, 1, 0, Direction.EAST).set(0, 2, 0, "ebonwood_slab[type=top]").set(2, 1, 0, "air");
        });
        whole("binah_landing_bell", k -> k.box(-1, 0, -3, 1, 0, 8, WOOD).col(-1, 7, 1, 1, "ebonwood_fence").col(1, 7, 1, 3, "ebonwood_fence").box(0, 3, 7, 0, 3, 7, "ebonwood_fence").set(0, 2, 7, "bell[attachment=ceiling,facing=south]").set(-1, 2, 7, "marah_lamp").col(-1, -3, 1, 1, "ebonwood_fence").col(1, -3, 1, 1, "ebonwood_fence"));
        whole("binah_widows_walk", k -> {
            for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) k.col(x, z, 0, 8, LOG + "[axis=y]");
            k.box(-4, 9, -4, 4, 9, 4, WOOD).box(-4, 10, -4, 4, 10, -4, "ebonwood_fence").box(-4, 10, 4, 4, 10, 4, "ebonwood_fence").box(-4, 10, -3, -4, 10, 3, "ebonwood_fence").box(4, 10, -3, 4, 10, 3, "ebonwood_fence").col(3, 2, 1, 9, "ladder[facing=north]").box(0, 10, 3, 1, 10, 3, "ebonwood_stairs[facing=north]").set(-3, 10, 3, "ebonwood_fence").set(-3, 11, 3, "marah_lamp");
        });
        whole("binah_left_lantern", k -> k.ball(0, 0, 0, 3, 2.6, 2.4, STONE).loose(0, 3.4, 0, "tinted_glass", 20, 0, 0, 0.4, 0.5, 0.4).loose(0, 3.7, 0, "iron_block", 20, 0, 0, 0.46, 0.08, 0.46).loose(0, 3.12, 0, "iron_block", 20, 0, 0, 0.46, 0.08, 0.46).loose(0, 3.86, 0, "iron_chain", 20, 0, 0, 0.5, 0.3, 0.5).set(1, 2, 1, "ebonwood_stairs[facing=west]"));
        whole("binah_washed_trunk", k -> k.patch(0, 0, 4, 0, "black_sand").chest(0, 1, 0, Direction.SOUTH).loose(0.9, 1.1, 0.9, "white_wool", 30, 0, 0, 0.9, 0.12, 0.6).loose(-0.9, 1.1, 1.3, "blue_wool", 70, 0, 0, 0.8, 0.12, 0.5).loose(0.3, 1.1, 2, "red_wool", 110, 0, 0, 0.6, 0.1, 0.5));
        whole("binah_shoes", k -> {
            k.patch(0, 0, 4, 0, "black_sand");
            for (int side = -1; side <= 1; side += 2) k.loose(side * 0.2, 1.08, 0, "black_wool", 4 * side, 0, 0, 0.24, 0.14, 0.56).loose(side * 0.2, 1.24, -0.18, "black_wool", 4 * side, 0, 0, 0.24, 0.24, 0.22);
            for (int z = 2; z < 10; z += 1) k.set(z % 2, 0, z, "soul_sand");
        });
        whole("binah_upright_oar", k -> k.patch(0, 0, 4, 1, "|black_sand|").patch(0, 0, 4, 0, "black_sand").loose(0, 2.9, 0, WOOD, 20, 0, 5, 0.14, 4, 0.14).loose(0.2, 5.4, 0, WOOD, 20, 0, 5, 0.5, 1.4, 0.08).show(0.9, 1.05, 0.6, "skeleton_skull", 40, 90, 0, 0.6));
        whole("binah_coin_net", k -> {
            // The boat it was meant for is under it.
            k.box(-1, 1, -1, 1, 1, 1, "cobweb|gilded_tiles").set(0, 2, 0, "cobweb").set(1, 2, 0, "cobweb").patch(0, 0, 3.4, 0, "black_sand");
            for (int z = -4; z <= 4; z++) k.set(Math.abs(z) > 2 ? 0 : -1, 0, z, WOOD).set(Math.abs(z) > 2 ? 0 : 1, 0, z, WOOD);
        });
        whole("binah_bottle", k -> k.patch(0, 0, 3.4, 0, "black_sand|black_sand|gravel").loose(0, 1.13, 0, "green_stained_glass", 30, 90, 0, 0.26, 0.6, 0.26).loose(0.22, 1.13, 0.38, "green_stained_glass", 30, 90, 0, 0.12, 0.3, 0.12).loose(0, 1.13, 0, "white_wool", 30, 90, 0, 0.1, 0.4, 0.1).sign(1, 1, -1, "dark_oak_sign[rotation=2]", "bottle", 3));
        whole("binah_sunk_boats", k -> {
            // All of them, side by side, with only the prows showing.
            k.patch(0, 0, 8, 0, "black_sand|black_sand|gravel");
            for (int j = 0; j < 4; j++) for (int d = 0; d < 4; d++) k.box(-6 + j * 4 - (d < 2 ? 1 : 0), d == 3 ? 2 : 1, 2 - d + j % 2, -6 + j * 4 + (d < 2 ? 1 : 0), d == 3 ? 3 : 1, 2 - d + j % 2, d == 0 ? "ebonwood_slab" : WOOD);
        });
        whole("binah_cut_mooring", k -> k.patch(0, 0, 3.4, 0, "black_sand").col(0, 0, 0, 2, LOG + "[axis=y]").loose(0, 2.5, 0, "brown_wool", 0, 0, 0, 1.14, 0.3, 1.14).loose(0.7, 1.9, 0.2, "brown_wool", 0, 0, 14, 0.1, 1.3, 0.1).loose(1.4, 1.06, 0.5, "brown_wool", 24, 0, 0, 1.2, 0.08, 0.1));
        whole("binah_driftwood", k -> k.bar(-6, 1, -1, 4, 2, 1, 0.8, "bone_block[axis=x]").bar(1, 1, 0, 3, 6, -3, 0, "bone_block[axis=y]").bar(3, 6, -3, 6, 7, -3, 0, "bone_block[axis=x]").bar(-3, 1, 0, -5, 4, 3, 0, "bone_block[axis=y]").patch(0, 0, 6, 0, "black_sand"));

        // ---- The Weeping ----
        whole("binah_lamp_niche", k -> k.ball(0, 2, -2, 4.4, 5.6, 2.4, "nightstone|nightstone|obsidian").box(0, 2, -1, 0, 3, 1, "air").set(0, 2, -1, "black_candle[candles=1]").box(0, 1, 0, 0, 1, 1, "polished_nightstone").set(0, 2, 0, "air").set(0, 2, 1, "black_candle[candles=2]"));
        whole("binah_spire_room", k -> {
            // Bare, but for the chair.
            for (int y = 0; y < 17; y++) k.disc(0, 0, 4.4 - y * 0.23, y, "nightstone|nightstone|obsidian|crying_obsidian");
            k.box(-1, 1, -1, 1, 3, 1, "air").box(0, 1, 2, 0, 2, 4, "air").set(0, 1, 3, "dark_oak_door[half=lower,facing=north]").set(0, 2, 3, "dark_oak_door[half=upper,facing=north]").set(0, 1, -1, "ebonwood_stairs[facing=north]").set(1, 1, -1, "black_candle[candles=1,lit=true]");
        });

        // ---- Anywhere ----
        whole("binah_name_wall", k -> {
            k.box(-7, 0, -1, 7, 0, 1, BRICK).box(-7, 1, 0, 7, 4, 0, "polished_nightstone").box(-7, 5, 0, 7, 5, 0, "nightstone_brick_slab").box(-7, 1, 0, -7, 5, 0, "nightstone_pillar[axis=y]").box(7, 1, 0, 7, 5, 0, "nightstone_pillar[axis=y]");
            for (int j = 0; j < 40; j++) k.loose(-6 + j % 10 * 1.3 + j / 10 * 0.2, 1.8 + j / 10 * 0.75, 0.51, "marahstone", 0, 0, 0, 0.5 + j * 7 % 5 * 0.12, 0.07, 0.03);
            k.set(-3, 1, 1, "black_candle[candles=3,lit=true]").set(4, 1, 1, "black_candle[candles=1]").set(1, 1, 1, "asphodel");
        });
        whole("binah_well", Wells::shallow);
        add("binah_rest", k -> k.rest(LOG, "black_wool"));
        whole("binah_fallen_pillar", k -> k.fallen("nightstone_pillar", "chiseled_nightstone"));
    }
}
