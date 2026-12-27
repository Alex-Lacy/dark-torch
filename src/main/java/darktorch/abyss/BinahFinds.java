package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

/** Binah's small finds: what the grieving leave, and what is left of them. */
final class BinahFinds {
    private BinahFinds() {}

    private static final String BRICK = "nightstone_bricks", STONE = "nightstone", MARAH = "marahstone_bricks", WOOD = "ebonwood_planks", LOG = "ebonwood_log";

    static void all() {
        // ---- The Yards ----
        whole("binah_fresh_flowers", BinahSights::freshFlowers);
        whole("binah_open_grave", BinahSights::openGrave);
        whole("binah_empty_plinth", BinahSights::emptyPlinth);
        whole("binah_two_candles", BinahSights::twoCandles);
        whole("binah_lead_sundial", BinahSights::leadSundial);
        whole("binah_small_stones", BinahSights::smallStones);
        whole("binah_wreath_gate", BinahSights::wreathGate);
        whole("binah_bell_grave", BinahSights::bellGrave);
        whole("binah_masons_stone", BinahSights::masonsStone);
        whole("binah_folded_coat", BinahSights::foldedCoat);
        whole("binah_veiled_one", BinahSights::veiledOne);
        whole("binah_yew_seat", k -> {
            k.bar(0, 0, 0, 0, 8, 0, 1.6, LOG + "[axis=y]").ball(0, 9, 0, 5.4, 3.4, 5.4, "dark_oak_leaves[persistent=true]").ball(0, 7, 0, 6, 1.4, 6, "dark_oak_leaves[persistent=true]|").box(-1, 1, 2, 1, 2, 2, "air").set(0, 1, 1, "air").set(0, 2, 1, "air").set(0, 1, 0, "ebonwood_stairs[facing=north]").set(0, 2, 0, "air");
        });

        // ---- The Shore ----
        whole("binah_sea_bench", BinahSights::seaBench);
        whole("binah_upturned_boat", BinahSights::upturnedBoat);
        whole("binah_landing_bell", BinahSights::landingBell);
        whole("binah_widows_walk", k -> {
            for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) k.col(x, z, 0, 8, LOG + "[axis=y]");
            k.box(-4, 9, -4, 4, 9, 4, WOOD).box(-4, 10, -4, 4, 10, -4, "ebonwood_fence").box(-4, 10, 4, 4, 10, 4, "ebonwood_fence").box(-4, 10, -3, -4, 10, 3, "ebonwood_fence").box(4, 10, -3, 4, 10, 3, "ebonwood_fence").col(3, 2, 1, 9, "ladder[facing=north]").box(0, 10, 3, 1, 10, 3, "ebonwood_stairs[facing=north]").set(-3, 10, 3, "ebonwood_fence").set(-3, 11, 3, "marah_lamp");
        });
        whole("binah_left_lantern", BinahSights::leftLantern);
        whole("binah_washed_trunk", BinahSights::washedTrunk);
        whole("binah_shoes", BinahSights::shoes);
        whole("binah_upright_oar", BinahSights::uprightOar);
        whole("binah_coin_net", BinahSights::coinNet);
        whole("binah_bottle", BinahSights::bottle);
        whole("binah_sunk_boats", BinahSights::sunkBoats);
        whole("binah_cut_mooring", BinahSights::cutMooring);
        whole("binah_driftwood", k -> k.bar(-6, 1, -1, 4, 2, 1, 0.8, "bone_block[axis=x]").bar(1, 1, 0, 3, 6, -3, 0, "bone_block[axis=y]").bar(3, 6, -3, 6, 7, -3, 0, "bone_block[axis=x]").bar(-3, 1, 0, -5, 4, 3, 0, "bone_block[axis=y]").patch(0, 0, 6, 0, "black_sand"));

        // ---- The Weeping ----
        whole("binah_worn_cup", BinahSights::wornCup);
        whole("binah_stone_child", BinahSights::stoneChild);
        whole("binah_caught_veil", BinahSights::caughtVeil);
        whole("binah_hooded_ring", BinahSights::hoodedRing);
        whole("binah_cradle", BinahSights::cradle);
        whole("binah_lamp_niche", k -> k.ball(0, 2, -2, 4.4, 5.6, 2.4, "nightstone|nightstone|obsidian").box(0, 2, -1, 0, 3, 1, "air").set(0, 2, -1, "black_candle[candles=1]").box(0, 1, 0, 0, 1, 1, "polished_nightstone").set(0, 2, 0, "air").set(0, 2, 1, "black_candle[candles=2]"));
        whole("binah_hair_harp", BinahSights::hairHarp);
        whole("binah_turned_mirror", BinahSights::turnedMirror);
        whole("binah_shroud_loom", BinahSights::shroudLoom);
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
        whole("binah_arch", k -> k.arch(BRICK, "chiseled_nightstone", "nightstone_brick_stairs").loose(-1.5, 8.6, 0.2, "black_wool", 6, 0, 3, 2.6, 5, 0.06).loose(0.6, 9.6, 0.1, "black_wool", -8, 0, -4, 1.4, 3, 0.06));
        whole("binah_waymark", k -> k.waymark("polished_nightstone", "nightstone_brick_wall", "marah_lamp", "pale_oak_planks").loose(0, 3.4, 0.36, "black_wool", 0, 0, 4, 0.7, 2.2, 0.06));
        whole("binah_well", Wells::shallow);
        add("binah_rest", k -> k.rest(LOG, "black_wool"));
        whole("binah_fallen_pillar", k -> k.fallen("nightstone_pillar", "chiseled_nightstone"));
    }
}
