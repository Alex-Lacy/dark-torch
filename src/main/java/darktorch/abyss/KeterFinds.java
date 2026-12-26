package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** What was left behind in Keter. Nothing here is alive, and nothing here can hurt anyone. */
final class KeterFinds {
    private KeterFinds() {}

    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", HALO = "halo_stone", SCRIPT = "inscribed_halo_stone", WOOD = "crownwood_planks", ASH = "pale_ash", VANE = "white_wool|white_wool|calcite";

    /** A feather as tall as it's told, standing or lying: a curved shaft with a vane to each side that narrows to its tip. */
    private static void feather(Kit k, double x, double y, double z, double leanX, double leanZ, double up, double length, double wide) {
        double side = Math.hypot(leanX, leanZ), ax = side < 0.01 ? 1 : -leanZ / side, az = side < 0.01 ? 0 : leanX / side;
        for (double t = 0; t <= length; t += 0.5) {
            double q = t / length, px = x + leanX * t + leanX * q * t * 0.3, py = y + up * t - (up > 0 ? q * q * length * 0.12 : 0), pz = z + leanZ * t + leanZ * q * t * 0.3;
            double w = q < 0.16 ? 0 : wide * Math.sin(Math.min(1, (q - 0.16) / 0.5) * Math.PI / 2) * Math.sqrt(Math.max(0, 1 - Math.pow(q, 5)));
            for (double e = -w; e <= w; e += 0.5) k.set((int) Math.round(px + ax * e), (int) Math.round(py - Math.abs(e) * 0.25), (int) Math.round(pz + az * e), Math.abs(e) < 0.4 ? "bone_block[axis=y]" : VANE);
            if (w == 0) k.set((int) Math.round(px), (int) Math.round(py), (int) Math.round(pz), "bone_block[axis=y]");
        }
    }

    /** How wide a bell is so far down from its crown, ten and a half blocks to its lip. */
    private static double bell(double t) {
        double shoulder = t < 2.4 ? 1.7 + 2 * Math.sqrt(Math.max(0, 1 - Math.pow(1 - Math.max(t, 0) / 2.4, 2))) : 3.7;
        return shoulder + (t > 2.4 ? (t - 2.4) * 0.08 : 0) + (t > 6.5 ? Math.pow((t - 6.5) / 4, 1.7) * 2.4 : 0);
    }

    static void all() {
        // ---- The Drifts ----
        whole("keter_kneeling", k -> k.disc(0, 0, 4, 1, "pale_ash[layers=2]|pale_ash[layers=3]").set(0, 0, 0, "packed_ash").set(0, 1, 0, "ash_cast[half=lower,facing=south]").set(0, 2, 0, "air")
                .loose(0, 1.5, -0.6, "packed_ash", 0, -35, 0, 0.6, 0.5, 0.9).loose(-0.45, 1.2, 0.5, "packed_ash", 20, 0, 0, 0.3, 0.4, 0.8).loose(0.45, 1.2, 0.5, "packed_ash", -20, 0, 0, 0.3, 0.4, 0.8));
        add("keter_toy", k -> {
            // A wheel on a stick, small enough for a child, on the biggest dune there is.
            for (int r = 6, y = 1; r > 1; r -= 2, y++) k.patch(0, 0, r, y, "packed_ash|pale_ash[layers=8]");
            k.loose(0, 4.4, 0, WOOD, 20, 0, 24, 0.1, 1.4, 0.1).loose(0.32, 5.1, 0.1, WOOD, 20, 0, 0, 0.1, 0.6, 0.6).loose(0.32, 5.1, 0.1, "gold_block", 20, 0, 0, 0.16, 0.16, 0.16);
        });
        add("keter_burned_book", k -> k.disc(0, 0, 2.4, 0, POLISHED).set(0, 1, 0, "chiseled_crownstone").loose(0, 2.08, 0, "black_wool", 15, 0, 0, 0.7, 0.12, 0.5).loose(0, 2.16, 0, "white_wool", 15, 0, 0, 0.56, 0.06, 0.42)
                .strew(4, 0.12, "ash_lichen[down=true]").sign(1, 1, 1, "pale_oak_sign[rotation=14]", "burned_line", 2));
        add("keter_staff", k -> k.patch(0, 0, 3, 1, "pale_ash[layers=5]|pale_ash[layers=8]").loose(0, 2.6, 0, WOOD, 0, 6, 9, 0.14, 3.2, 0.14).loose(0.24, 4.25, 0.1, WOOD, 0, 0, 60, 0.13, 0.6, 0.13).loose(-0.1, 4.45, 0.1, WOOD, 0, 0, -40, 0.13, 0.5, 0.13));
        add("keter_sandal", k -> k.disc(0, 0, 3.4, 1, "pale_ash[layers=2]").loose(0.4, 1.32, 0, "stripped_oak_wood", 25, 0, 0, 0.36, 0.08, 0.86).loose(0.4, 1.46, -0.12, "brown_wool", 25, 0, 0, 0.4, 0.2, 0.1).loose(0.44, 1.44, 0.2, "brown_wool", 25, 0, 0, 0.4, 0.16, 0.08));
        add("keter_far_prints", k -> {
            // They come from the middle and don't come back.
            k.disc(0, 0, 2, 0, POLISHED).disc(0, 0, 1, 1, "crownstone_brick_slab");
            for (int x = 2; x < 60 && k.ground(x, 0) > -50; x++) {
                int z = (int) Math.round(Math.sin(x * 0.35) * 1.4), y = k.ground(x, z);
                if (y > -50) k.set(x, y + 1, z, x % 2 == 0 ? "pale_ash[layers=2,print=old,facing=east]" : "pale_ash[layers=2]").set(x, y + 2, z, "air").set(x, y + 3, z, "air");
            }
        });

        // ---- The Thorn Brake ----
        whole("keter_harp", k -> {
            // It hangs on a thorn, and has one string left.
            k.bar(-4, 0, 0, -1, 8, 0, 1, "crownwood_log[axis=y]").bar(-1, 8, 0, 4, 9, 0, 0.5, "crownwood_log[axis=x]").set(3, 10, 0, "crownwood_thorn[facing=up]").set(5, 9, 0, "crownwood_thorn[facing=east]").set(-3, 5, 1, "crownwood_thorn[facing=south]");
            k.loose(3, 7.7, 0, "gold_block", 0, 0, 0, 0.18, 2.4, 0.18).loose(4.1, 8.7, 0, "gold_block", 0, 0, -72, 0.18, 2.3, 0.18).loose(3.9, 7.2, 0, "gold_block", 0, 0, 52, 0.2, 2.5, 0.2).loose(3.7, 7.8, 0, "white_concrete", 0, 0, 0, 0.03, 1.5, 0.03);
        });
        add("keter_white_cloth", k -> k.bar(0, 0, 0, 1, 7, 1, 1, "crownwood_log[axis=y]").bar(1, 7, 1, 2, 10, 2, 0, "crownwood_log[axis=y]").set(2, 11, 2, "crownwood_thorn[facing=up]").set(1, 5, -1, "crownwood_thorn[facing=north]").set(3, 7, 1, "crownwood_thorn[facing=east]").set(-1, 4, 0, "crownwood_thorn[facing=west]")
                .loose(2.6, 10.2, 2, "white_wool", 10, 0, -18, 1.4, 0.9, 0.05).loose(3.6, 9.7, 2.1, "white_wool", 24, 0, -34, 0.9, 0.6, 0.05));
        add("keter_ash_nest", k -> {
            for (int j = 0; j < 9; j++) {
                double a = j * Math.PI * 2 / 9;
                k.bar(Math.cos(a) * 5, 1, Math.sin(a) * 5, Math.cos(a + 1.1) * 5.4, 3, Math.sin(a + 1.1) * 5.4, 0, "crownwood_log[axis=x]|crownwood_log[axis=z]").set((int) Math.round(Math.cos(a) * 6.4), 3, (int) Math.round(Math.sin(a) * 6.4), "crownwood_thorn[facing=up]|");
            }
            k.ring(0, 0, 3.6, 5.2, 1, "packed_ash").ring(0, 0, 3.8, 4.8, 2, "packed_ash|pale_ash[layers=5]").disc(0, 0, 3.5, 1, "pale_ash[layers=4]|pale_ash[layers=2]").set(1, 1, 0, "pale_ash[layers=1]").set(0, 1, 0, "pale_ash[layers=1]");
        });
        whole("keter_gold_drop", k -> k.bar(0, 0, 0, 0, 6, 1, 1.2, "crownwood_log[axis=y]").bar(0, 6, 1, 0, 9, 4, 0.9, "crownwood_log[axis=z]").bar(0, 9, 4, 0, 8, 7, 0, "crownwood_log[axis=z]").set(0, 7, 7, "crownwood_thorn[facing=down]").loose(0, 7.1, 7, "gold_block", 45, 45, 0, 0.26, 0.26, 0.26)
                .loose(0, 6.7, 7, "gold_block", 0, 0, 0, 0.14, 0.2, 0.14).disc(0, 7, 1.4, 0, "crownstone").loose(0, 1.04, 7, "gold_block", 20, 0, 0, 0.7, 0.08, 0.6).set(-1, 4, 0, "crownwood_thorn[facing=west]").set(1, 6, 1, "crownwood_thorn[facing=east]"));
        whole("keter_thorn_ladder", k -> {
            for (int y = 1; y < 17; y++) k.set(0, y, 0, "crownwood_log[axis=y]").set(3, y, 0, y > 14 ? "" : "crownwood_log[axis=y]");
            for (int y = 2; y < 14; y += 2) k.box(1, y, 0, 2, y, 0, y == 8 ? "|" : "crownwood_log[axis=x]").set(1, y + 1, 0, "|crownwood_thorn[facing=up]").set(-1, y, 0, "|crownwood_thorn[facing=west]").set(4, y, 0, "|crownwood_thorn[facing=east]");
            k.set(0, 17, 0, "crownwood_thorn[facing=up]").set(3, 15, 0, "crownwood_thorn[facing=up]");
        });
        add("keter_small_crown", k -> {
            k.disc(0, 0, 3.4, 0, POLISHED).disc(0, 0, 2.3, 1, BRICK).disc(0, 0, 1.3, 2, "white_wool");
            for (int j = 0; j < 8; j++) {
                double a = j * Math.PI / 4;
                k.loose(Math.cos(a) * 0.85, 3.2, Math.sin(a) * 0.85, "crownwood_log", -45 * j + 90, j % 2 * 24 - 12, 0, 0.8, 0.18, 0.18).loose(Math.cos(a) * 1.0, 3.5, Math.sin(a) * 1.0, "crownwood_planks", -45 * j, 0, -30, 0.1, 0.62, 0.1);
            }
        });

        // ---- The Shard Field ----
        whole("keter_lone_door", k -> {
            // Trampled on one side, and untouched on the other.
            k.box(-1, 0, 0, 1, 0, 0, HALO).col(-2, 0, 1, 4, HALO).col(2, 0, 1, 4, HALO).box(-1, 5, 0, 1, 5, 0, SCRIPT).set(-2, 5, 0, "halo_stone_slab").set(2, 5, 0, "halo_stone_slab");
            k.box(-4, 1, 1, 4, 1, 5, "pale_ash[layers=1,print=old]|pale_ash[layers=2,print=old]|pale_ash[layers=2]").box(-4, 1, -5, 4, 1, -1, "pale_ash[layers=5]");
        });
        add("keter_sundial", k -> {
            k.disc(0, 0, 5.3, 0, POLISHED).ring(0, 0, 4.4, 5.4, 0, HALO).ring(0, 0, 0, 1.5, 0, SCRIPT);
            for (int j = 0; j < 12; j++) k.set((int) Math.round(Math.cos(j * Math.PI / 6) * 4.6), 1, (int) Math.round(Math.sin(j * Math.PI / 6) * 4.6), j == 7 ? "air" : "halo_stone_slab");
            for (int y = 1; y < 6; y++) k.box(0, y, y - 3, 0, y, 2, "crownstone_wall|crownstone");
        });
        add("keter_gouged", k -> k.box(-5, 0, -1, 5, 0, 1, HALO).box(-5, 1, 0, 5, 4, 0, SCRIPT).box(-5, 5, 0, 5, 5, 0, "halo_stone_slab|halo_stone").box(0, 2, 0, 1, 3, 0, "air").set(0, 2, 0, "crownstone").set(1, 3, 0, "cobbled_deepslate_slab").set(1, 2, 0, "crownstone_slab").set(-5, 4, 0, "air").set(0, 1, 1, "crownstone_slab").set(2, 1, 2, "crownstone_brick_slab")
                .show(1.2, 1.08, 1.4, "iron_pickaxe", 30, 90, 0, 0.8));
        add("keter_shard_table", k -> {
            for (int x = -5; x <= 5; x++) k.box(x, (int) Math.round(2 + x * x * 0.05), -1, x, (int) Math.round(2 + x * x * 0.05), 1, x % 3 == 0 ? SCRIPT : HALO);
            k.set(-2, 1, 0, BRICK).set(2, 1, 0, BRICK).set(-1, 3, 0, "candle[candles=2]").set(1, 3, 1, "flower_pot").show(0.4, 3.05, -0.3, "bowl", 30, 90, 0, 0.6).set(0, 1, 3, "crownwood_stairs[facing=south]").set(0, 1, -3, "crownwood_stairs[facing=north]").chest(4, 1, 2, Direction.SOUTH);
        });
        add("keter_crossed_shards", k -> {
            for (int side = -1; side <= 1; side += 2) for (double t = 0; t < 15; t += 0.4) {
                double x = side * (6 - t * 0.85 + t * t * 0.012), y = t * 0.9;
                k.box((int) Math.round(x), (int) Math.round(y), side < 0 ? 0 : 1, (int) Math.round(x) + 1, (int) Math.round(y), side < 0 ? 0 : 1, (int) (t * 2) % 5 == 0 ? SCRIPT : HALO);
            }
            k.patch(0, 0, 4, 1, "|crownstone_slab||pale_ash[layers=3]");
        });
        add("keter_dark_glyph", k -> k.disc(0, 0, 4.4, 0, HALO).ring(0, 0, 2.3, 3.4, 0, SCRIPT).disc(0, 0, 1.4, 0, "gilded_tiles").set(-5, 1, 0, BRICK).set(5, 1, 0, BRICK).set(0, 1, 5, BRICK).set(0, 1, -5, BRICK).set(-5, 2, 0, "candle[candles=1]").set(5, 2, 0, "candle[candles=3]").set(0, 2, 5, "candle[candles=2]").set(0, 2, -5, "candle[candles=4]"));

        // ---- The Feather Fall ----
        add("keter_wings", k -> {
            // Folded, and laid out as if somebody meant to come back for them.
            for (int side = -1; side <= 1; side += 2) {
                for (int j = 0; j < 6; j++) feather(k, side * (1.6 + j * 0.9), 1 + j % 2, -6 + j * 0.8, side * (0.05 + j * 0.05), 0.95, 0, 13 - j * 1.5, 1.1);
                k.bar(side * 1.5, 2, -6, side * 7, 2, -3, 1.1, VANE);
            }
        });
        add("keter_quill", k -> {
            feather(k, 0, 1, 0, 0.22, 0.05, 0.95, 12, 1.6);
            k.col(0, 0, 0, 2, "black_concrete").patch(0, 0, 2.6, 0, "black_concrete|black_concrete|crownstone").set(-2, 0, 3, "black_concrete").set(-3, 0, 4, "black_concrete");
        });
        add("keter_down_bed", k -> {
            k.ring(0, 0, 4.2, 6, 1, VANE).ring(0, 0, 4.8, 5.8, 2, VANE + "|").disc(0, 0, 4.1, 1, "white_carpet").disc(0.8, 0.4, 2.4, 1, "air").disc(0.8, 0.4, 2.4, 0, "white_wool").strew(7.5, 0.1, "pinion");
        });
        add("keter_bowl_feather", k -> {
            k.disc(0, 0, 3.4, 0, POLISHED).disc(0, 0, 1.5, 1, HALO).ring(0, 0, 1.1, 2.3, 2, "halo_stone_slab[type=bottom]");
            feather(k, 0, 2, 0, 0.02, 0.05, 1, 6, 0.9);
        });
        add("keter_wing_bone", k -> k.bar(-7, 1, 0, 0, 3, -3, 1.1, "bone_block[axis=x]").bar(0, 3, -3, 7, 1, 1, 0.9, "bone_block[axis=x]").ball(0, 3, -3, 1.8, 1.7, 1.8, "bone_block[axis=y]").ball(-7, 1, 0, 1.6, 1.6, 1.6, "bone_block[axis=y]")
                .bar(7, 1, 1, 9, 1, 4, 0, "bone_block[axis=z]").bar(7, 1, 1, 10, 1, 2, 0, "bone_block[axis=x]").strew(8, 0.05, "pinion"));
        add("keter_feather_heap", k -> {
            // Swept together, as if for burning.
            for (int j = 0; j < 7; j++) feather(k, Math.cos(j * 0.9) * 2.6, 1, Math.sin(j * 0.9) * 2.6, -Math.cos(j * 0.9) * 0.45, -Math.sin(j * 0.9) * 0.45, 0.85, 7, 0.9);
            k.disc(0, 0, 2.4, 1, VANE).ring(0, 0, 5.4, 6.2, 1, "|crownstone").loose(5.6, 1.9, -1, WOOD, 0, 28, 0, 0.12, 2.4, 0.12).loose(5.6, 0.95, -1.6, "hay_block", 0, 28, 0, 0.7, 0.5, 0.2);
        });

        // ---- The Court ----
        add("keter_outward_thrones", k -> {
            k.disc(0, 0, 9.3, 0, POLISHED).ring(0, 0, 4.6, 5.4, 0, SCRIPT);
            for (int j = 0; j < 8; j++) {
                int x = (int) Math.round(Math.cos(j * Math.PI / 4) * 7), z = (int) Math.round(Math.sin(j * Math.PI / 4) * 7), ix = (int) Math.round(Math.cos(j * Math.PI / 4) * 6), iz = (int) Math.round(Math.sin(j * Math.PI / 4) * 6);
                String face = Math.abs(x) >= Math.abs(z) ? x > 0 ? "west" : "east" : z > 0 ? "north" : "south";
                if (j == 5) {
                    k.bar(x, 1, z, ix * 0.4, 1, iz * 0.4, 0, HALO).set(x + 1, 1, z, "crownstone_brick_stairs[facing=west,half=top]");
                    continue;
                }
                k.set(x, 1, z, "halo_stone_stairs[facing=" + face + "]").box(Math.min(ix, ix), 1, iz, ix, 4, iz, BRICK).set(ix, 5, iz, "halo_stone_slab");
            }
        });
        whole("keter_censer", k -> k.disc(0, 0, 2.4, 0, POLISHED).box(-2, 1, 0, -2, 5, 0, "crownstone_wall").box(-2, 6, 0, 0, 6, 0, "crownstone_brick_slab[type=bottom]").col(0, 0, 4, 5, "iron_chain[axis=y]").set(0, 3, 0, "gilded_tiles").set(0, 2, 0, "iron_bars").set(0, 1, 0, "campfire[lit=true,signal_fire=true]"));
        whole("keter_fallen_bell", k -> {
            // As big as a house. It came straight down out of its frame and sank to the lip, and split from the lip up, wide enough to walk in by.
            k.ring(0, 0, 0, 8.6, 0, "polished_crownstone|crownstone_bricks||crownstone").disc(0, 0, 5, 0, "packed_ash");
            for (int y = 1; y <= 11; y++) for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
                double r = AbyssMap.hypot(x, z) + (x == 0 || z == 0 ? 0.15 : 0), wide = bell(11.5 - y);
                if (r > wide) continue;
                if (y < 11 && r <= wide - (y < 3 ? 1.6 : 1.1) && r <= bell(10.5 - y) - 0.35) {
                    k.set(x, y, z, "air");
                    continue;
                }
                // The way in: ragged, narrowing as it goes up, and running on past where you could follow it.
                double off = z - 0.7 * Math.sin(y * 1.3);
                if (x > 0 && y < 9 && Math.abs(off) < 1.7 - y * 0.17) {
                    k.set(x, y, z, "air");
                    continue;
                }
                k.set(x, y, z, y == 2 || y == 5 || y == 9 ? "banded_bellmetal" : "bellmetal");
            }
            // The loops on its head, one of them gone, and what's left of the beam it hung from.
            k.box(-1, 12, 0, 1, 12, 0, "bellmetal").set(-1, 13, 0, "bellmetal").set(0, 13, 0, "banded_bellmetal").set(0, 12, 1, "bellmetal").set(0, 12, -1, "bellmetal_slab");
            k.bar(-3, 13, -8, -6, 1, -8, 0.6, "crownwood_log[axis=y]").bar(-7, 1, -7, 3, 1, -10, 0.6, "crownwood_log[axis=x]").bar(3, 1, -10, 3, 7, -9, 0.6, "crownwood_log[axis=y]").set(3, 8, -9, "splintered_crownwood[facing=up]").box(-3, 14, -8, -3, 14, -8, "splintered_crownwood[facing=up]");
            // Its tongue has dropped, and lies inside.
            k.bar(-3, 1, -1, 0, 1, 1, 0, "bellmetal").ball(1, 1.5, 1.8, 1.2, 1.2, 1.2, "banded_bellmetal").set(8, 1, 3, "bellmetal_slab").set(7, 1, -4, "bellmetal").set(8, 1, -4, "bellmetal_slab");
            k.patch(-5, 4, 4, 1, "|pale_ash[layers=5]|pale_ash[layers=3]").chest(-3, 1, 1, Direction.EAST);
        });
        whole("keter_trumpet", k -> {
            // As long as a ship's mast, and still on the rests somebody laid it on. A herald's, so it has a cloth on it.
            for (int x = -11; x <= 10; x++) {
                boolean band = x == -8 || x == -2 || x == 4;
                double wide = x == -11 ? 1.9 : x == -10 ? 1.5 : x > 4 ? 1.1 + Math.pow((x - 4) / 6.0, 2) * 3.4 : band ? 1.5 : 1.1;
                for (int y = 0; y <= 11; y++) for (int z = -5; z <= 5; z++) {
                    double r = AbyssMap.hypot(y - 5, z) + (wide > 2 && (y == 5 || z == 0) ? 0.15 : 0);
                    if (r > wide || x > 6 && r < wide - 1.2 || x == -11 && r < 1) continue;
                    k.set(x, y, z, band ? HALO : x == 10 ? "banded_bellmetal" : "bellmetal");
                }
            }
            for (int x : new int[] {-7, 5}) k.box(x - 1, 1, -1, x + 1, 1, 1, BRICK).box(x, 2, -1, x, 3, 1, BRICK).set(x, 4, -1, "crownstone_brick_slab").set(x, 4, 1, "crownstone_brick_slab").set(x - 1, 2, 0, "crownstone_brick_stairs[facing=east]").set(x + 1, 2, 0, "crownstone_brick_stairs[facing=west]");
            // The cloth hangs from it, and has torn off at different lengths.
            for (int j = 0; j < 5; j++) k.box(-1 + j, 3 - (j == 1 || j == 2 ? 2 : j == 4 ? 0 : 1), 0, -1 + j, 3, 0, j == 0 || j == 4 ? "light_gray_wool" : "white_wool");
            // What came out of it last has set hard.
            k.box(8, 4, -1, 9, 5, 1, "packed_ash").bar(9, 5, 0, 12, 4, 0, 1.3, "packed_ash").bar(12, 4, 0, 14, 1, 1, 1.1, "packed_ash").patch(14, 1, 3, 1, "pale_ash[layers=5]|packed_ash|pale_ash[layers=3]").patch(-6, 3, 3, 1, "pale_ash[layers=3]|");
        });
        whole("keter_sky_well", k -> {
            // It goes down through the island to open sky.
            k.ring(0, 0, 2.3, 3.4, 1, BRICK).ring(0, 0, 2.3, 3.4, 0, BRICK).ring(0, 0, 2.3, 3.4, 2, "crownstone_brick_slab");
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < 2.3) k.col(x, z, -44, 2, "air");
            k.col(-3, 0, 2, 5, "crownwood_fence").col(3, 0, 2, 5, "crownwood_fence").box(-3, 6, 0, 3, 6, 0, "crownwood_log[axis=x]").col(0, 0, 3, 5, "iron_chain[axis=y]");
        });
        whole("keter_half_stair", k -> {
            // It goes up, turns, and stops.
            for (int j = 0; j < 20; j++) {
                double a = j * 0.42;
                int x = (int) Math.round(Math.cos(a) * 4), z = (int) Math.round(Math.sin(a) * 4);
                k.box(x, 1 + j, z, x, 1 + j, z, j > 16 ? "|" + BRICK : BRICK).set((int) Math.round(Math.cos(a) * 3), 1 + j, (int) Math.round(Math.sin(a) * 3), j > 17 ? "" : "crownstone_brick_slab[type=top]").set((int) Math.round(Math.cos(a) * 2), 1 + j, (int) Math.round(Math.sin(a) * 2), j > 15 ? "" : "crownstone_brick_slab[type=top]");
            }
            k.col(0, 0, 1, 17, "crownstone_pillar[axis=y]").set(0, 18, 0, "chiseled_crownstone").disc(0, 0, 5.4, 0, POLISHED);
        });

        // ---- Anywhere ----
        whole("keter_arch", k -> k.arch(BRICK, "chiseled_crownstone", "crownstone_brick_stairs"));
        whole("keter_waymark", k -> k.waymark(POLISHED, "crownstone_brick_wall", "candle[candles=3]"));
        add("keter_rest", k -> k.rest("crownwood_log", "white_wool"));
        add("keter_fallen_pillar", k -> k.fallen("crownstone_pillar", HALO));
    }
}
