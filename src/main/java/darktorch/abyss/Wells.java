package darktorch.abyss;

/**
 * Wells: a low wall round a square of dark, with a little roof over it and a rope going down. From above they all look the same. Binah's are
 * two deep; Yesod's have no bottom.
 */
final class Wells {
    private Wells() {}

    /** The wall, the roof and the rope. Everything inside the wall is left to whoever's asking. */
    static Kit mouth(Kit k) {
        k.box(-3, 0, -3, 3, 0, 3, "deepslate_bricks|cracked_deepslate_bricks|deepslate_bricks|cobbled_deepslate");
        k.box(-2, 1, -2, 2, 1, 2, "deepslate_bricks|deepslate_bricks|cracked_deepslate_bricks");
        k.box(-1, 0, -1, 1, 1, 1, "air");
        for (int x = -2; x <= 2; x += 4) k.col(x, 0, 2, 4, "dark_oak_fence");
        for (int x = -3; x <= 3; x++) k.set(x, 5, -1, "dark_oak_stairs[facing=south]").set(x, 5, 1, "dark_oak_stairs[facing=north]").set(x, 6, 0, "dark_oak_slab").set(x, 5, 0, Math.abs(x) == 3 ? "air" : "dark_oak_log[axis=x]");
        return k;
    }

    /** Binah's: somebody has always wondered. */
    static void shallow(Kit k) {
        mouth(k);
        k.box(-2, -4, -2, 2, -1, 2, "deepslate_bricks|cracked_deepslate_bricks").box(-1, -2, -1, 1, -1, 1, "air").box(-1, -3, -1, 1, -3, 1, "deepslate_tiles");
        k.col(0, 0, 3, 4, "iron_chain[axis=y]");
        if (k.roll(20) < 0.5) k.box(-1, -2, -1, 1, -2, 1, "water");
        if (k.roll(21) < 0.1) k.chest(0, -2, 0, net.minecraft.core.Direction.SOUTH);
    }
}
