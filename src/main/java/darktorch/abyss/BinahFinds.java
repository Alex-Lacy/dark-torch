package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Binah's small finds: what the grieving leave, and what is left of them. */
final class BinahFinds {
    private BinahFinds() {}

    private static final String BRICK = "nightstone_bricks", WOOD = "ebonwood_planks", LOG = "ebonwood_log";

    static void all() {
        // ---- The Yards ----
        whole("binah_yew_seat", k -> {
            k.bar(0, 0, 0, 0, 8, 0, 1.6, LOG + "[axis=y]").ball(0, 9, 0, 5.4, 3.4, 5.4, "dark_oak_leaves[persistent=true]").ball(0, 7, 0, 6, 1.4, 6, "dark_oak_leaves[persistent=true]|").box(-1, 1, 2, 1, 2, 2, "air").set(0, 1, 1, "air").set(0, 2, 1, "air").set(0, 1, 0, "ebonwood_stairs[facing=north]").set(0, 2, 0, "air");
        });

        // ---- The Shore ----
        whole("binah_widows_walk", k -> {
            for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) k.col(x, z, 0, 8, LOG + "[axis=y]");
            k.box(-4, 9, -4, 4, 9, 4, WOOD).box(-4, 10, -4, 4, 10, -4, "ebonwood_fence").box(-4, 10, 4, 4, 10, 4, "ebonwood_fence").box(-4, 10, -3, -4, 10, 3, "ebonwood_fence").box(4, 10, -3, 4, 10, 3, "ebonwood_fence").col(3, 2, 1, 9, "ladder[facing=north]").box(0, 10, 3, 1, 10, 3, "ebonwood_stairs[facing=north]").set(-3, 10, 3, "ebonwood_fence").set(-3, 11, 3, "marah_lamp");
        });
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
