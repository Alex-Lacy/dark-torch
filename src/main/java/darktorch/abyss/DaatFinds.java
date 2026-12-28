package darktorch.abyss;

import static darktorch.abyss.FindSites.whole;

/** What stands on Da'at's bare islands: things out of a life, looking as if someone had only just gone. None of them is there. */
final class DaatFinds {
    private DaatFinds() {}

    static void all() {
        whole("daat_laid_table", k -> {
            for (int x = -1; x <= 1; x++) k.set(x, 1, 0, "oak_fence").set(x, 2, 0, "white_carpet");
            k.set(-3, 1, 0, "oak_stairs[facing=west]").set(3, 1, 0, "oak_stairs[facing=east]").set(0, 3, 0, "candle[candles=3]");
            k.show(-0.8, 2.08, 0, "bowl", 0, 90, 0, 0.5).show(0.8, 2.08, 0, "bowl", 0, 90, 0, 0.5).show(0.75, 2.12, 0.1, "bread", 40, 90, 0, 0.4);
        });
        whole("daat_made_bed", k -> k.box(-1, 1, -1, 1, 1, 2, "stone_brick_slab").box(-1, 1, -2, 1, 2, -2, "oak_planks").set(-3, 1, -2, "barrel").set(-3, 2, -2, "candle[candles=1]")
                .loose(0, 1.6, -1, "white_wool", 0, 0, 0, 1.4, 0.3, 0.8).loose(0, 1.53, 1, "gray_wool", 0, 0, 0, 2.7, 0.16, 2.6));
        whole("daat_open_door", k -> k.box(-1, 1, 0, -1, 3, 0, "stone_bricks").box(1, 1, 0, 1, 3, 0, "stone_bricks").box(-1, 4, 0, 1, 4, 0, "stone_brick_slab").set(0, 1, 0, "oak_door[half=lower,open=true,facing=south]").set(0, 2, 0, "oak_door[half=upper,open=true,facing=south]")
                .set(0, 1, 2, "white_carpet").show(0.3, 1.1, 2, "leather_boots", 10, 90, 0, 0.6));
        whole("daat_lit_window", k -> k.box(-3, 1, 0, 3, 4, 0, "stone_bricks").box(-1, 2, 0, 1, 3, 0, "air").set(-1, 2, 0, "oak_fence").set(1, 2, 0, "oak_fence").set(-1, 3, 0, "oak_fence").set(1, 3, 0, "oak_fence").set(0, 3, 0, "lantern[hanging=true]")
                .box(-3, 5, 0, 3, 5, 0, "stone_brick_stairs[facing=south]"));
        whole("daat_coat", k -> k.col(0, 0, 1, 3, "oak_fence").set(1, 3, 0, "oak_fence").set(-1, 3, 0, "oak_fence").show(0.9, 2.6, 0.2, "leather_chestplate", 0, 0, 0, 1.1).show(-0.9, 3.1, 0.2, "leather_helmet", 0, 0, 8, 0.8).show(0.6, 1.05, 0.6, "leather_boots", 25, 90, 0, 0.7));
        whole("daat_cradle", k -> k.box(-1, 1, 0, 1, 1, 0, "oak_slab").set(-1, 2, 0, "oak_fence").set(1, 2, 0, "oak_fence").loose(0, 1.62, 0, "white_wool", 0, 0, 0, 1, 0.3, 0.7).set(-2, 1, 2, "oak_stairs[facing=south]").show(0.7, 1.1, 1.6, "feather", 60, 90, 0, 0.5));
        whole("daat_chimney", k -> k.box(-1, 1, -2, 1, 2, -2, "bricks").box(-1, 3, -2, 1, 3, -2, "bricks").col(0, -2, 4, 8, "bricks").set(0, 1, -2, "air").loose(0, 1.2, -2, "oak_log", 20, 0, 90, 0.3, 0.9, 0.3)
                .set(-2, 1, 1, "oak_stairs[facing=west]").set(2, 1, 1, "oak_stairs[facing=east]").box(-1, 1, 0, 1, 1, 1, "gray_carpet"));
        whole("daat_desks", k -> {
            for (int x = -4; x <= 4; x += 4) for (int z = 0; z <= 3; z += 3) k.set(x, 1, z, "oak_slab[type=top]").set(x, 1, z + 1, "oak_stairs[facing=south]");
            k.box(-2, 1, -4, 2, 1, -4, "stone_bricks").box(-2, 2, -4, 2, 3, -4, "blackstone").show(0, 1.6, 0, "book", 10, 90, 0, 0.5);
        });
        whole("daat_well", k -> k.ring(0, 0, 1.2, 2.3, 1, "stone_bricks").disc(0, 0, 1.2, 0, "blackstone").col(-2, 0, 2, 3, "oak_fence").col(2, 0, 2, 3, "oak_fence").box(-2, 4, 0, 2, 4, 0, "oak_slab").show(0, 2.6, 0, "bucket", 0, 0, 0, 0.8));
        whole("daat_own_grave", k -> k.box(0, 0, -1, 0, 0, 1, "air").box(0, 1, -3, 0, 2, -3, "stone_bricks").ring(2, 0, 0, 1.3, 1, "coarse_dirt").show(2, 2.2, 0, "iron_shovel", 0, 0, 135, 1).set(-1, 1, -3, "candle[candles=2]"));
        whole("daat_boat", k -> k.loose(0, 1.25, 0, "oak_planks", 30, 0, 6, 1.4, 0.2, 3).loose(-0.7, 1.6, -0.4, "oak_planks", 30, 0, 6, 0.2, 0.6, 3).loose(0.7, 1.75, 0.4, "oak_planks", 30, 0, 6, 0.2, 0.6, 3).col(3, -2, 1, 2, "oak_fence").show(1.8, 1.1, 1.8, "stick", 70, 90, 0, 1.6));
        whole("daat_stair", k -> {
            for (int n = 0; n < 6; n++) k.box(-1, n + 1, 3 - n, 1, n + 1, 3 - n, "stone_brick_stairs[facing=north]").box(-1, 1, 3 - n, 1, n, 3 - n, n == 0 ? "" : "stone_bricks");
            k.set(-1, 7, -2, "oak_fence").set(1, 7, -2, "oak_fence");
        });
    }
}
