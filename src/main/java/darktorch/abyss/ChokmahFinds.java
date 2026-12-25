package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** Chokmah's small finds: things that look, and things to be looked at. */
final class ChokmahFinds {
    private ChokmahFinds() {}

    private static final String BRICK = "sagestone_bricks", POLISHED = "polished_sagestone", STAR = "starry_sagestone", GLASS = "star_glass", WHEEL = "wheelwork", WOOD = "starwood_planks", BRASS = "armillary_ring";

    /** A hoop standing or leaning: its middle, how big, how it's turned about the upright and how far tipped. */
    static void hoop(Kit k, double x, double y, double z, double r, double yaw, double tip, double from, double to, String of) {
        double cy = Math.cos(yaw), sy = Math.sin(yaw), ct = Math.cos(tip), st = Math.sin(tip);
        for (double a = from; a < to; a += 0.6 / r) {
            double u = Math.cos(a) * r, v = Math.sin(a) * r;
            k.set((int) Math.round(x + u * cy - v * st * sy), (int) Math.round(y + v * ct), (int) Math.round(z + u * sy + v * st * cy), of);
        }
    }

    static final double ROUND = Math.PI * 2;

    private static void desk(Kit k, int x, int y, int z) {
        k.set(x, y, z, "starwood_fence").set(x + 1, y, z, "starwood_fence").set(x, y + 1, z, "starwood_slab[type=bottom]").set(x + 1, y + 1, z, "starwood_slab[type=bottom]").set(x, y, z + 1, "starwood_stairs[facing=south]");
    }

    static void all() {
        // ---- The Starfields ----
        add("chokmah_dead_star", k -> {
            // Burned out, and hollow.
            k.ball(0, 4, 0, 5.4, 5.4, 5.4, "scorched_sagestone|scorched_sagestone|blackstone|star_glass").ball(0, 4, 0, 3.6, 3.6, 3.6, "air").patch(0, 0, 7, 0, "scorched_sagestone").box(-1, 1, 3, 1, 3, 6, "air").disc(0, 0, 3.4, 0, "scorched_sagestone").set(0, 0, 0, "magma_block").chest(0, 1, -2, Direction.SOUTH);
        });
        add("chokmah_crater", k -> {
            for (int d = 0; d < 4; d++) k.disc(0, 0, 7.4 - d * 1.7, 0 - d, "air").ring(0, 0, 5.6 - d * 1.7, 7.4 - d * 1.7, -1 - d, "star_glass|scorched_sagestone");
            k.ring(0, 0, 7.4, 8.8, 1, "|scorched_sagestone|sagestone_slab").disc(0, 0, 1.6, -4, "star_glass").ball(0, -3, 0, 1.4, 1.3, 1.4, "raw_iron_block|magma_block|iron_ore").strew(9, 0.03, "cinder_bloom");
        });
        whole("chokmah_rope_ladder", k -> {
            // From an island that isn't there any more.
            for (int y = 1; y < 22; y++) k.set(0, y, 0, y > 19 ? "|well_rope[tail=false]" : "well_rope[tail=false]").set(0, y, 1, y > 18 ? "" : y % 2 == 0 ? "starwood_fence[east=false,west=false,north=true,south=true]" : "").set(0, y, 2, y > 17 ? "" : "well_rope[tail=false]");
            k.set(0, 1, 0, STAR).set(0, 1, 2, STAR).strew(5, 0.35, "stargrass");
        });
        add("chokmah_great_ball", k -> {
            // What a beetle was rolling, and something in it.
            k.ball(0, 4, 0, 4.4, 4.2, 4.4, "star_dust|star_dust|starry_sagestone|gravel").ball(0, 4, 0, 1.4, 1.2, 1.4, "air").box(-1, 3, 1, 0, 4, 5, "air").set(0, 3, 0, "star_dust").chest(0, 4, 0, Direction.SOUTH);
            for (int z = 4; z > -14; z--) k.set(-1, 0, z - 6, "sagestone").set(0, 0, z - 6, "gravel|sagestone").set(1, 0, z - 6, "sagestone");
        });
        add("chokmah_broken_ball", k -> k.ball(0, 2, 0, 3.6, 3, 3.6, "star_dust|starry_sagestone").ball(0.8, 3, 1, 3, 2.8, 3, "air").strew(6, 0.07, "gravel|star_dust"));
        add("chokmah_shepherds_staff", k -> k.strew(6, 0.5, "stargrass").disc(0, 0, 1.4, 0, "sagestone").set(0, 1, 0, "sagestone_slab").loose(0, 3.2, 0, WOOD, 0, 4, 5, 0.16, 3.6, 0.16).loose(0.3, 5.1, 0, WOOD, 0, 0, 65, 0.15, 0.8, 0.15).loose(0.72, 4.85, 0, WOOD, 0, 0, 0, 0.14, 0.5, 0.14).loose(0.72, 4.45, 0, "gold_block", 0, 0, 0, 0.3, 0.32, 0.3));
        add("chokmah_shy_ring", k -> k.ring(0, 0, 5, 6.6, 1, "comet_thistle|stargrass|comet_thistle").ring(0, 0, 5, 6.6, 0, "star_dust").disc(0, 0, 4, 0, "star_dust|star_dust|starry_sagestone").set(0, 1, 0, "closed_eyeblossom"));
        whole("chokmah_framing_stone", k -> {
            // One star, exactly in the middle of the hole.
            k.box(-1, 0, -4, 1, 8, 4, "").ball(0, 4, 0, 1.4, 5, 3.8, "sagestone|sagestone|sagestone_bricks").ball(0, 5, 0, 3, 1.5, 1.5, "air").set(5, 1, 0, "sagestone_stairs[facing=east]").set(5, 0, 0, POLISHED);
        });
        whole("chokmah_childs_stars", k -> k.box(-4, 0, 0, 4, 0, 1, "sagestone").box(-4, 1, 0, 4, 4, 0, "polished_sagestone").box(-3, 5, 0, 2, 5, 0, "sagestone_slab").loose(-2.5, 2, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(-1, 3.4, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(0.6, 2.9, 0.52, "white_concrete", 0, 0, 0, 0.22, 0.22, 0.04).loose(2.4, 3.9, 0.52, "white_concrete", 0, 0, 0, 0.3, 0.3, 0.04)
                .loose(-1.75, 2.7, 0.51, "white_concrete", 0, 0, -47, 0.05, 2, 0.02).loose(-0.2, 3.15, 0.51, "white_concrete", 0, 0, 72, 0.05, 1.6, 0.02).loose(1.5, 3.4, 0.51, "white_concrete", 0, 0, -61, 0.05, 2, 0.02).show(1, 1.05, 1.6, "bone_meal", 20, 90, 0, 0.4));
        add("chokmah_star_bucket", k -> k.set(0, 0, 0, POLISHED).set(0, 1, 0, "cauldron").loose(0, 1.75, 0, "white_concrete", 30, 40, 0, 0.42, 0.42, 0.42).loose(0, 1.8, 0, "white_concrete", 0, 10, 45, 0.36, 0.36, 0.36).set(1, 1, 1, "starwood_stairs[facing=south]").strew(5, 0.4, "stargrass"));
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
        whole("chokmah_orrery", k -> {
            // Seven arms, and six planets.
            k.disc(0, 0, 9.4, 0, POLISHED).col(0, 0, 1, 7, "sagestone_pillar[axis=y]").ball(0, 8, 0, 1.6, 1.6, 1.6, "gold_block");
            for (double r = 3; r < 9.5; r += 2) k.ring(0, 0, r - 0.4, r + 0.4, 0, STAR);
            String[] of = {"iron_block", "waxed_copper_block", "lapis_block", "redstone_block", "", "waxed_oxidized_copper", "amethyst_block"};
            for (int j = 0; j < 7; j++) {
                double a = j * 2.3 + 0.4, r = 3 + j;
                int y = 2 + j % 5;
                k.bar(0, y, 0, Math.cos(a) * r, y, Math.sin(a) * r, 0, "starwood_fence");
                if (!of[j].isEmpty()) k.ball(Math.cos(a) * r, y, Math.sin(a) * r, j == 5 ? 1.5 : 0.9, j == 5 ? 1.5 : 0.9, j == 5 ? 1.5 : 0.9, of[j]);
            }
        });
        whole("chokmah_great_lens", k -> {
            hoop(k, 0, 6, 0, 4, 0, 0, 0, ROUND, "gilded_tiles");
            for (int x = -3; x <= 3; x++) for (int y = 3; y <= 9; y++) if (Math.hypot(x, y - 6) < 3.5) k.set(x, y, 0, "light_blue_stained_glass|glass|glass");
            k.box(-1, 0, -1, 1, 1, 1, BRICK).set(-4, 1, 0, BRICK).set(4, 1, 0, BRICK).bar(-4, 1, 0, -4, 5, 0, 0, "sagestone_brick_wall").bar(4, 1, 0, 4, 5, 0, 0, "sagestone_brick_wall").set(0, 1, 4, "starwood_stairs[facing=south]");
        });
        add("chokmah_floor_chart", k -> {
            k.disc(0, 0, 8.4, 0, POLISHED).ring(0, 0, 7.5, 8.4, 0, BRICK);
            int[][] at = {{-5, -3}, {-2, -5}, {1, -2}, {4, -4}, {3, 2}, {-1, 4}, {-5, 3}};
            for (int j = 0; j < at.length; j++) {
                if (j > 0) k.bar(at[j - 1][0], 0, at[j - 1][1], at[j][0], 0, at[j][1], 0, "polished_diorite");
            }
            for (int[] p : at) k.set(p[0], 0, p[1], "star_glass");
            k.set(3, 0, 2, "gold_block").set(3, -1, 2, "air").chest(3, -1, 2, Direction.NORTH);
        });
        add("chokmah_lit_desk", k -> {
            desk(k, 0, 1, 0);
            k.disc(0, 0, 3, 0, POLISHED).set(1, 2, 0, "starwood_slab").loose(0, 2.55, 0, "white_wool", 5, 0, 0, 0.6, 0.06, 0.44).set(-1, 1, 0, "sage_shelf").set(-1, 2, 0, "candle[candles=3,lit=true]").set(-1, 1, -1, "sage_shelf").set(2, 1, 1, "loose_paper|").show(0.3, 2.62, 0.1, "feather", 60, 90, 0, 0.5);
        });
        whole("chokmah_telescope", k -> k.disc(0, 0, 3, 0, POLISHED).loose(0, 3.4, 0, "waxed_copper_block", 0, 0, 0, 0.7, 2.2, 0.7).loose(0, 2.1, 0, "waxed_cut_copper", 0, 0, 0, 0.5, 0.9, 0.5).loose(0, 1.55, 0, "glass", 0, 0, 0, 0.4, 0.2, 0.4).bar(-2, 1, -1, 0, 5, 0, 0, "starwood_fence").bar(2, 1, -1, 0, 5, 0, 0, "starwood_fence")
                .set(1, 1, 1, "skeleton_skull[rotation=6]").show(1.6, 1.06, 1.6, "bone", 20, 90, 0, 0.8).show(0.8, 1.06, 2, "bone", 80, 90, 0, 0.8).show(1.4, 1.06, 0.8, "writable_book", 120, 90, 0, 0.6));
        whole("chokmah_feather_scale", k -> k.disc(0, 0, 2.6, 0, POLISHED).box(0, 1, 0, 0, 4, 0, "sagestone_brick_wall").loose(0, 5.1, 0, "gold_block", 0, 0, 9, 4.2, 0.14, 0.14).loose(-2, 3.9, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(2, 4.5, 0, "iron_chain", 0, 0, 0, 0.6, 1.5, 0.6).loose(-2, 3.1, 0, "gold_block", 0, 0, 0, 1.2, 0.1, 1.2).loose(2, 3.7, 0, "gold_block", 0, 0, 0, 1.2, 0.1, 1.2).show(-2, 3.2, 0, "feather", 30, 90, 0, 0.8));
        whole("chokmah_hourglass", k -> {
            // The sand is in the top half, and more is going up.
            k.disc(0, 0, 3, 0, BRICK).disc(0, 0, 2.3, 1, "starwood_planks").disc(0, 0, 2.3, 10, "starwood_planks");
            for (int y = 2; y < 10; y++) {
                double r = 0.4 + Math.abs(y - 5.5) * 0.48;
                k.ring(0, 0, r - 0.9, r + 0.35, y, "glass").disc(0, 0, r - 0.6, y, y > 6 ? "sand" : "air");
            }
            k.set(0, 5, 0, "glass").set(0, 6, 0, "glass").disc(0, 0, 0.5, 6, "sandstone_wall|sandstone_wall");
            for (int x = -2; x <= 2; x += 4) k.col(x, 0, 2, 9, "starwood_fence");
        });
        add("chokmah_same_book", k -> k.box(-3, 0, -1, 3, 0, 1, POLISHED).box(-3, 1, 0, 3, 4, 0, "sage_shelf").box(-4, 1, 0, -4, 4, 0, "starwood_log[axis=y]").box(4, 1, 0, 4, 3, 0, "starwood_log[axis=y]").box(-3, 5, 0, 2, 5, 0, "starwood_slab").show(1, 1.06, 1.6, "book", 30, 90, 0, 0.7).show(-0.6, 1.06, 2, "book", 100, 90, 0, 0.7).show(-0.4, 1.12, 2.1, "book", 130, 90, 0, 0.7).barrel(3, 1, 2));
        add("chokmah_chalk", k -> {
            k.disc(0, 0, 7.3, 0, POLISHED).ring(0, 0, 5.6, 6.4, 0, "polished_diorite").ring(0, 0, 2.6, 3.4, 0, "polished_diorite");
            for (int j = 0; j < 14; j++) k.loose(Math.cos(j * 0.4) * 4.6, 1.01, Math.sin(j * 0.4) * 4.6, "white_concrete", j * 47, 0, 0, j % 3 * 0.3 + 0.3, 0.02, 0.08);
            k.bar(3, 0, 3, 7, 0, 6, 0.9, "calcite").show(5, 1.06, 4, "bone_meal", 0, 90, 0, 0.4);
        });
        add("chokmah_abacus", k -> k.box(-3, 0, 0, 3, 0, 0, POLISHED).col(-3, 0, 1, 5, "starwood_log[axis=y]").col(3, 0, 1, 5, "starwood_log[axis=y]").box(-2, 5, 0, 2, 5, 0, "starwood_log[axis=x]").box(-2, 1, 0, 2, 1, 0, "starwood_log[axis=x]").loose(0, 2.5, 0, "iron_block", 0, 0, 0, 5, 0.08, 0.08).loose(0, 3.5, 0, "iron_block", 0, 0, 0, 5, 0.08, 0.08).loose(0, 4.4, 0, "iron_block", 0, 0, 0, 5, 0.08, 0.08).loose(1.2, 3.5, 0, "redstone_block", 0, 0, 0, 0.4, 0.7, 0.7));
        add("chokmah_spectacles", k -> k.box(-1, 0, -1, 1, 0, 1, POLISHED).set(0, 1, 0, "chiseled_sagestone").loose(-0.2, 2.15, 0.1, "glass", 0, 0, 0, 0.26, 0.26, 0.03).loose(0.2, 2.15, 0.1, "glass", 0, 0, 0, 0.26, 0.26, 0.03).loose(0, 2.16, 0.1, "gold_block", 0, 0, 0, 0.16, 0.04, 0.04).loose(-0.34, 2.15, -0.1, "gold_block", 0, 0, 0, 0.03, 0.04, 0.42).loose(0.34, 2.15, -0.1, "gold_block", 0, 0, 0, 0.03, 0.04, 0.42).set(0, 1, -3, "starwood_stairs[facing=north]"));

        // ---- The Burning ----
        add("chokmah_glass_tree", k -> k.bar(0, 0, 0, 1, 7, 0, 1, GLASS).bar(1, 7, 0, 5, 11, 2, 0, GLASS).bar(1, 6, 0, -4, 10, -1, 0, GLASS).bar(1, 7, 0, 1, 12, -3, 0, GLASS).patch(0, 0, 4, 0, "scorched_sagestone|star_glass"));
        whole("chokmah_burned_shadow", k -> {
            // They had their arms up.
            k.box(-3, 0, -1, 3, 0, 1, "scorched_sagestone").box(-3, 1, 0, 3, 5, 0, "polished_sagestone|sagestone_bricks").set(3, 5, 0, "air").set(3, 4, 0, "sagestone_slab").set(-3, 5, 0, "sagestone_slab");
            k.loose(0, 2.3, 0.51, "black_concrete", 0, 0, 0, 0.8, 1.7, 0.02).loose(0, 3.5, 0.51, "black_concrete", 0, 0, 0, 0.55, 0.55, 0.02).loose(-0.6, 3.5, 0.51, "black_concrete", 0, 0, 24, 0.22, 1.3, 0.02).loose(0.6, 3.5, 0.51, "black_concrete", 0, 0, -24, 0.22, 1.3, 0.02).loose(-0.24, 1.2, 0.51, "black_concrete", 0, 0, 0, 0.3, 0.8, 0.02).loose(0.24, 1.2, 0.51, "black_concrete", 0, 0, 0, 0.3, 0.8, 0.02);
        });
        whole("chokmah_melted_bell", k -> k.disc(0, 0, 3, 0, "scorched_sagestone").col(-2, 0, 1, 4, "scorched_sagestone").col(2, 0, 1, 4, "scorched_sagestone").box(-2, 5, 0, 2, 5, 0, "scorched_sagestone").loose(0, 4, 0, "waxed_cut_copper", 0, 0, 0, 1, 0.8, 1).loose(0.1, 3, 0, "waxed_copper_block", 0, 0, 6, 1.1, 1.3, 0.9).loose(0.25, 1.9, 0.1, "waxed_copper_block", 0, 0, 0, 0.4, 1.2, 0.36).loose(0.2, 1.1, 0.1, "waxed_copper_block", 30, 0, 0, 1.7, 0.2, 1.3));
        whole("chokmah_bloom_line", k -> {
            for (int x = -6; x < 40 && k.ground(x, 0) > -50; x += 2) {
                int z = (int) Math.round(Math.sin(x * 0.2) * 2), y = k.ground(x, z);
                if (y > -50) k.set(x, y, z, "scorched_sagestone").set(x, y + 1, z, "cinder_bloom");
            }
        });
        whole("chokmah_fused_armour", k -> k.patch(0, 0, 3, 0, "star_glass|scorched_sagestone").stand(0, 1, 0, 0, true, "minecraft:netherite_helmet", "minecraft:iron_chestplate", "minecraft:netherite_leggings", "minecraft:iron_boots").loose(0, 1.3, 0, GLASS, 20, 0, 0, 1, 0.6, 0.9).loose(0.5, 1.7, 0.1, GLASS, 0, 0, -20, 0.4, 0.8, 0.4));
        whole("chokmah_glass_prints", k -> {
            k.disc(0, 0, 3, 0, "scorched_sagestone");
            for (int x = -8; x < 40 && k.ground(x, 0) > -50; x++) {
                int z = x % 2 == 0 ? 0 : 1, y = k.ground(x, z);
                if (y > -50) k.set(x, y, z, GLASS);
            }
        });

        // ---- The Wheelyard ----
        whole("chokmah_fallen_eye", k -> {
            // It still looks.
            k.ball(0, 3, 0, 3.4, 3.2, 3.4, "white_concrete|white_concrete|bone_block").ball(0, 3, 2, 1.8, 1.8, 1.8, "light_blue_concrete").ball(0, 3, 3, 1.1, 1.1, 1.1, "black_concrete").patch(0, 0, 5, 0, "wheelwork|sagestone");
        });
        add("chokmah_weeping_rim", k -> {
            hoop(k, 0, -3, 0, 12, 0.3, 0.1, 0.35, 2.7, WHEEL);
            hoop(k, 0, -3, 0, 11, 0.3, 0.1, 0.35, 2.7, WHEEL);
            for (int j = 0; j < 7; j++) k.loose(-6 + j * 2, 6.5 - Math.abs(j - 3) * 0.8, -1.4 + j * 0.62, "waxed_oxidized_cut_copper", 17, 0, 0, 0.2, 3, 0.05);
        });
        add("chokmah_wheel_eggs", k -> {
            k.ring(0, 0, 3, 4.6, 1, "wheelwork_slab|wheelwork").disc(0, 0, 3, 0, WHEEL);
            hoop(k, -1, 2, 0, 1.3, 0.4, 0.2, 0, ROUND, "wheelwork");
            hoop(k, 2, 2, 1, 1.2, 1.6, 0.4, 0, ROUND, "wheelwork");
            hoop(k, 0, 2, -2, 1.2, 2.6, 0.1, 0, ROUND, "wheelwork");
        });
        add("chokmah_axle", k -> k.bar(-3, -14, -2, 4, 17, 3, 1.5, WHEEL).ball(3.6, 15, 2.6, 2.6, 2.6, 2.6, "gilded_tiles|wheelwork").patch(0, 0, 5, 1, "|sagestone|sagestone_slab|"));
        whole("chokmah_one_open", k -> {
            k.disc(0, 0, 7.3, 0, "sagestone|polished_sagestone");
            for (int j = 0; j < 12; j++) {
                int x = (int) Math.round(Math.cos(j * Math.PI / 6) * 6), z = (int) Math.round(Math.sin(j * Math.PI / 6) * 6);
                String in = Math.abs(x) > Math.abs(z) ? x > 0 ? "west" : "east" : z > 0 ? "north" : "south";
                k.set(x, 1, z, WHEEL).set(x, 2, z, "wheel_eye[open=" + (j == 4) + ",facing=" + in + "]").set(x, 3, z, "wheelwork_slab");
            }
        });
        whole("chokmah_groove", k -> {
            for (int j = 0; j < 90; j++) {
                double a = j * ROUND / 90;
                k.set((int) Math.round(Math.cos(a) * 7), 0, (int) Math.round(Math.sin(a) * 7), "air").set((int) Math.round(Math.cos(a) * 7), -1, (int) Math.round(Math.sin(a) * 7), "wheelwork|polished_sagestone|polished_sagestone");
            }
            k.disc(0, 0, 1.4, 1, "sagestone_slab").col(0, 0, 1, 2, "wheelwork");
        });
        add("chokmah_great_feather", k -> {
            for (double t = -8; t <= 8; t += 0.5) {
                double w = t < -5 ? 0 : 2 * Math.sqrt(Math.max(0, 1 - Math.pow((t - 1) / 7.2, 4)));
                int y = 1 + (int) Math.round(t * t * 0.02);
                for (double e = -w; e <= w; e += 0.5) k.set((int) Math.round(t), y, (int) Math.round(e + Math.sin(t * 0.2)), Math.abs(e) < 0.4 ? "bone_block[axis=x]" : Math.abs(e) > w - 0.8 ? "calcite" : "white_wool|white_wool|smooth_quartz");
                if (w == 0) k.set((int) Math.round(t), y, (int) Math.round(Math.sin(t * 0.2)), "bone_block[axis=x]");
            }
        });
        add("chokmah_eye_bed", k -> {
            // All of them face the same way, and it's yours.
            k.disc(0, 0, 5, 0, "star_dust");
            for (int x = -4; x <= 4; x += 2) for (int z = -4; z <= 4; z += 2) if (Math.hypot(x, z) < 5.2) k.set(x, 1, z, "open_eyeblossom").set(x, 0, z, "pale_moss_block");
            k.ring(0, 0, 5.2, 6.2, 1, "|sagestone_slab|");
        });
        add("chokmah_spoke_bridge", k -> k.bar(-20, 1, -6, 20, 1, 6, 1, WHEEL).box(-1, 2, -1, 1, 2, 1, "air").ball(-20, 1, -6, 2, 2, 2, "gilded_tiles|wheelwork"));
        add("chokmah_mended_wheel", k -> {
            hoop(k, 0, 6, 0, 5, 0.2, 0.12, 0, 2.2, WHEEL);
            hoop(k, 0, 6, 0, 5, 0.2, 0.12, 2.6, ROUND - 0.3, WHEEL);
            k.bar(-4, 4, 0, 4, 8, 1, 0, WHEEL).bar(-3, 9, 0, 3, 3, 1, 0, WHEEL).bar(-4, 8, 0, -2, 10, 0, 0, "brown_wool").set(-4, 7, 0, "brown_wool").set(-3, 10, 0, "brown_wool").set(5, 5, 1, "brown_wool").set(4, 1, 3, "wheelwork_slab").barrel(-3, 1, 3).show(2, 1.06, 3, "string", 40, 90, 0, 0.8);
        });

        // ---- Anywhere ----
        whole("chokmah_arch", k -> k.arch(BRICK, STAR, "sagestone_brick_stairs"));
        whole("chokmah_waymark", k -> k.waymark(POLISHED, "sagestone_brick_wall", GLASS));
        add("chokmah_rest", k -> k.rest("starwood_log", "blue_wool"));
        add("chokmah_fallen_pillar", k -> k.fallen("sagestone_pillar", "chiseled_sagestone"));
    }
}
