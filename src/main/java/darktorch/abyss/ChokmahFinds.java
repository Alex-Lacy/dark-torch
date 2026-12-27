package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Chokmah's small finds: things that look, and things to be looked at. */
final class ChokmahFinds {
    private ChokmahFinds() {}

    private static final String BRICK = "sagestone_bricks", POLISHED = "polished_sagestone", STAR = "starry_sagestone", GLASS = "star_glass", WHEEL = "wheelwork";

    static void all() {
        // ---- The Starfields ----
        whole("chokmah_dead_star", ChokmahSights::deadStar);
        add("chokmah_crater", k -> {
            for (int d = 0; d < 4; d++) k.disc(0, 0, 7.4 - d * 1.7, 0 - d, "air").ring(0, 0, 5.6 - d * 1.7, 7.4 - d * 1.7, -1 - d, "star_glass|scorched_sagestone");
            k.ring(0, 0, 7.4, 8.8, 1, "|scorched_sagestone|sagestone_slab").disc(0, 0, 1.6, -4, "star_glass").ball(0, -3, 0, 1.4, 1.3, 1.4, "raw_iron_block|magma_block|iron_ore").strew(9, 0.03, "cinder_bloom");
        });
        whole("chokmah_rope_ladder", ChokmahSights::ropeLadder);
        whole("chokmah_great_ball", ChokmahSights::greatBall);
        whole("chokmah_broken_ball", ChokmahSights::brokenBall);
        whole("chokmah_shepherds_staff", ChokmahSights::staff);
        add("chokmah_shy_ring", k -> k.ring(0, 0, 5, 6.6, 1, "comet_thistle|stargrass|comet_thistle").ring(0, 0, 5, 6.6, 0, "star_dust").disc(0, 0, 4, 0, "star_dust|star_dust|starry_sagestone").set(0, 1, 0, "closed_eyeblossom"));
        whole("chokmah_framing_stone", k -> {
            // One star, exactly in the middle of the hole.
            k.box(-1, 0, -4, 1, 8, 4, "").ball(0, 4, 0, 1.4, 5, 3.8, "sagestone|sagestone|sagestone_bricks").ball(0, 5, 0, 3, 1.5, 1.5, "air").set(5, 1, 0, "sagestone_stairs[facing=east]").set(5, 0, 0, POLISHED);
        });
        whole("chokmah_childs_stars", k -> k.box(-4, 0, 0, 4, 0, 1, "sagestone").box(-4, 1, 0, 4, 4, 0, "polished_sagestone").box(-3, 5, 0, 2, 5, 0, "sagestone_slab").loose(-2.5, 2, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(-1, 3.4, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(0.6, 2.9, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(2.4, 3.9, 0.52, "white_concrete", 0, 0, 0, 0.3, 0.3, 0.04)
                .loose(-1.75, 2.7, 0.51, "white_concrete", 0, 0, -47, 0.05, 2, 0.02).loose(-0.2, 3.15, 0.51, "white_concrete", 0, 0, 72, 0.05, 1.6, 0.02).loose(1.5, 3.4, 0.51, "white_concrete", 0, 0, -61, 0.05, 2, 0.02).show(1, 1.05, 1.6, "bone_meal", 20, 90, 0, 0.4));
        whole("chokmah_star_bucket", ChokmahSights::starBucket);
        add("chokmah_pressed_bed", k -> {
            k.disc(0, 0, 9, 1, "stargrass").disc(0, 0, 9, 0, "star_dust");
            for (int x = -7; x <= 7; x++) for (int z = -4; z <= 4; z++) if (x * x / 49.0 + z * z / 14.0 < 1) k.set(x, 1, z, "air").set(x, 0, z, "star_dust|gravel|star_dust");
            k.set(6, 1, 5, "wheel_eye[open=false,facing=up]").set(6, 0, 5, "sagestone");
        });
        whole("chokmah_comet_trail", k -> {
            // It came in low, and part of it is still in the air.
            for (int j = 0; j < 26; j++) k.set(-4 - j, 2 + j / 3 + j * j / 90, -2 - j / 4, j % 4 == 3 ? "" : "scorched_sagestone|magma_block|star_glass").set(-4 - j, 2 + j / 3 + j * j / 90, -1 - j / 4, "|star_glass|");
            k.patch(0, 0, 4, 0, "scorched_sagestone|star_glass").ball(1, 1, 0, 2, 1.6, 2, "magma_block|scorched_sagestone|star_glass");
        });

        // ---- Wherever people read ----
        whole("chokmah_orrery", Instruments::orrery);
        whole("chokmah_great_lens", Instruments::lens);
        add("chokmah_floor_chart", k -> {
            k.disc(0, 0, 8.4, 0, POLISHED).ring(0, 0, 7.5, 8.4, 0, BRICK);
            int[][] at = {{-5, -3}, {-2, -5}, {1, -2}, {4, -4}, {3, 2}, {-1, 4}, {-5, 3}};
            for (int j = 0; j < at.length; j++) {
                if (j > 0) k.bar(at[j - 1][0], 0, at[j - 1][1], at[j][0], 0, at[j][1], 0, "polished_diorite");
            }
            for (int[] p : at) k.set(p[0], 0, p[1], "star_glass");
            k.set(3, 0, 2, "gold_block").set(3, -1, 2, "air").chest(3, -1, 2, Direction.NORTH);
        });
        whole("chokmah_lit_desk", ChokmahSights::litDesk);
        whole("chokmah_telescope", ChokmahSights::telescope);
        whole("chokmah_feather_scale", Instruments::scale);
        whole("chokmah_hourglass", ChokmahSights::hourglass);
        add("chokmah_same_book", k -> k.box(-3, 0, -1, 3, 0, 1, POLISHED).box(-3, 1, 0, 3, 4, 0, "sage_shelf").box(-4, 1, 0, -4, 4, 0, "starwood_log[axis=y]").box(4, 1, 0, 4, 3, 0, "starwood_log[axis=y]").box(-3, 5, 0, 2, 5, 0, "starwood_slab").show(1, 1.06, 1.6, "book", 30, 90, 0, 0.7).show(-0.6, 1.06, 2, "book", 100, 90, 0, 0.7).show(-0.4, 1.12, 2.1, "book", 130, 90, 0, 0.7).barrel(3, 1, 2));
        add("chokmah_chalk", k -> {
            k.disc(0, 0, 7.3, 0, POLISHED).ring(0, 0, 5.6, 6.4, 0, "polished_diorite").ring(0, 0, 2.6, 3.4, 0, "polished_diorite");
            for (int j = 0; j < 14; j++) k.loose(Math.cos(j * 0.4) * 4.6, 1.01, Math.sin(j * 0.4) * 4.6, "white_concrete", j * 47, 0, 0, j % 3 * 0.3 + 0.3, 0.02, 0.08);
            k.bar(3, 0, 3, 7, 0, 6, 0.9, "calcite").show(5, 1.06, 4, "bone_meal", 0, 90, 0, 0.4);
        });
        whole("chokmah_abacus", ChokmahSights::abacus);
        whole("chokmah_spectacles", ChokmahSights::spectacles);

        // ---- The Burning ----
        whole("chokmah_glass_tree", ChokmahSights::glassTree);
        whole("chokmah_burned_shadow", k -> {
            // They had their arms up.
            k.box(-3, 0, -1, 3, 0, 1, "scorched_sagestone").box(-3, 1, 0, 3, 5, 0, "polished_sagestone|sagestone_bricks").set(3, 5, 0, "air").set(3, 4, 0, "sagestone_slab").set(-3, 5, 0, "sagestone_slab");
            k.loose(0, 2.3, 0.51, "black_concrete", 0, 0, 0, 0.8, 1.7, 0.02).loose(0, 3.5, 0.51, "black_concrete", 0, 0, 0, 0.55, 0.55, 0.02).loose(-0.6, 3.5, 0.51, "black_concrete", 0, 0, 24, 0.22, 1.3, 0.02).loose(0.6, 3.5, 0.51, "black_concrete", 0, 0, -24, 0.22, 1.3, 0.02).loose(-0.24, 1.2, 0.51, "black_concrete", 0, 0, 0, 0.3, 0.8, 0.02).loose(0.24, 1.2, 0.51, "black_concrete", 0, 0, 0, 0.3, 0.8, 0.02);
        });
        whole("chokmah_melted_bell", ChokmahSights::meltedBell);
        whole("chokmah_bloom_line", k -> {
            for (int x = -6; x < 40 && k.ground(x, 0) > -50; x += 2) {
                int z = (int) Math.round(Math.sin(x * 0.2) * 2), y = k.ground(x, z);
                if (y > -50) k.set(x, y, z, "scorched_sagestone").set(x, y + 1, z, "cinder_bloom");
            }
        });
        whole("chokmah_fused_armour", ChokmahSights::fusedArmour);
        whole("chokmah_glass_prints", ChokmahSights::burningPrints);

        // ---- The Wheelyard ----
        whole("chokmah_fallen_eye", ChokmahSights::fallenEye);
        whole("chokmah_weeping_rim", ChokmahSights::weepingRim);
        whole("chokmah_wheel_eggs", ChokmahSights::wheelEggs);
        whole("chokmah_axle", ChokmahSights::axle);
        whole("chokmah_one_open", k -> {
            k.disc(0, 0, 7.3, 0, "sagestone|polished_sagestone");
            for (int j = 0; j < 12; j++) {
                int x = (int) Math.round(Math.cos(j * Math.PI / 6) * 6), z = (int) Math.round(Math.sin(j * Math.PI / 6) * 6);
                String in = Math.abs(x) > Math.abs(z) ? x > 0 ? "west" : "east" : z > 0 ? "north" : "south";
                k.set(x, 1, z, WHEEL).set(x, 2, z, "wheel_eye[open=" + (j == 4) + ",facing=" + in + "]").set(x, 3, z, "wheelwork_slab");
            }
        });
        whole("chokmah_groove", ChokmahSights::groove);
        whole("chokmah_great_feather", ChokmahSights::greatFeather);
        add("chokmah_eye_bed", k -> {
            // All of them face the same way, and it's yours.
            k.disc(0, 0, 5, 0, "star_dust");
            for (int x = -4; x <= 4; x += 2) for (int z = -4; z <= 4; z += 2) if (Math.hypot(x, z) < 5.2) k.set(x, 1, z, "open_eyeblossom").set(x, 0, z, "pale_moss_block");
            k.ring(0, 0, 5.2, 6.2, 1, "|sagestone_slab|");
        });
        add("chokmah_spoke_bridge", k -> k.bar(-20, 1, -6, 20, 1, 6, 1, WHEEL).box(-1, 2, -1, 1, 2, 1, "air").ball(-20, 1, -6, 2, 2, 2, "gilded_tiles|wheelwork"));
        whole("chokmah_mended_wheel", ChokmahSights::mendedWheel);

        // ---- Anywhere ----
        whole("chokmah_arch", k -> k.arch(BRICK, STAR, "sagestone_brick_stairs").set(0, 10, 0, "iron_chain[axis=y]").set(0, 9, 0, GLASS));
        whole("chokmah_waymark", k -> k.waymark(POLISHED, "sagestone_brick_wall", GLASS, "starwood_planks"));
        add("chokmah_rest", k -> k.rest("starwood_log", "blue_wool"));
        whole("chokmah_fallen_pillar", k -> k.fallen("sagestone_pillar", "chiseled_sagestone"));
    }
}
