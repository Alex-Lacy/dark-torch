package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/** What was left behind in Keter. Nothing here is alive, and nothing here can hurt anyone. */
final class KeterFinds {
    private KeterFinds() {}

    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", HALO = "halo_stone", SCRIPT = "inscribed_halo_stone", WOOD = "crownwood_planks", ASH = "pale_ash", VANE = "white_wool|white_wool|calcite";

    /** How wide a bell is so far down from its crown, ten and a half blocks to its lip. */
    private static double bell(double t) {
        double shoulder = t < 2.4 ? 1.7 + 2 * Math.sqrt(Math.max(0, 1 - Math.pow(1 - Math.max(t, 0) / 2.4, 2))) : 3.7;
        return shoulder + (t > 2.4 ? (t - 2.4) * 0.08 : 0) + (t > 6.5 ? Math.pow((t - 6.5) / 4, 1.7) * 2.4 : 0);
    }

    static void all() {
        // ---- The Drifts ----
        whole("keter_kneeling", KeterSights::kneeling);
        whole("keter_toy", KeterSights::toy);
        whole("keter_burned_book", KeterSights::burnedBook);
        whole("keter_staff", KeterSights::staff);
        whole("keter_sandal", KeterSights::sandal);
        add("keter_far_prints", k -> {
            // They come from the middle and don't come back.
            k.disc(0, 0, 2, 0, POLISHED).disc(0, 0, 1, 1, "crownstone_brick_slab");
            for (int x = 2; x < 60 && k.ground(x, 0) > -50; x++) {
                int z = (int) Math.round(Math.sin(x * 0.35) * 1.4), y = k.ground(x, z);
                if (y > -50) k.set(x, y + 1, z, x % 2 == 0 ? "pale_ash[layers=2,print=old,facing=east]" : "pale_ash[layers=2]").set(x, y + 2, z, "air").set(x, y + 3, z, "air");
            }
        });

        // ---- The Thorn Brake ----
        whole("keter_harp", KeterSights::harp);
        whole("keter_white_cloth", KeterSights::whiteCloth);
        whole("keter_ash_nest", k -> {
            for (int j = 0; j < 9; j++) {
                double a = j * Math.PI * 2 / 9;
                k.bar(Math.cos(a) * 5, 1, Math.sin(a) * 5, Math.cos(a + 1.1) * 5.4, 3, Math.sin(a + 1.1) * 5.4, 0, "crownwood_log[axis=x]|crownwood_log[axis=z]").set((int) Math.round(Math.cos(a) * 6.4), 3, (int) Math.round(Math.sin(a) * 6.4), "crownwood_thorn[facing=up]|");
            }
            k.ring(0, 0, 3.6, 5.2, 1, "packed_ash").ring(0, 0, 3.8, 4.8, 2, "packed_ash|pale_ash[layers=5]").disc(0, 0, 3.5, 1, "pale_ash[layers=4]|pale_ash[layers=2]").set(1, 1, 0, "pale_ash[layers=1]").set(0, 1, 0, "pale_ash[layers=1]");
        });
        whole("keter_gold_drop", KeterSights::goldDrop);
        whole("keter_thorn_ladder", k -> {
            for (int y = 1; y < 17; y++) k.set(0, y, 0, "crownwood_log[axis=y]").set(3, y, 0, y > 14 ? "" : "crownwood_log[axis=y]");
            for (int y = 2; y < 14; y += 2) k.box(1, y, 0, 2, y, 0, y == 8 ? "|" : "crownwood_log[axis=x]").set(1, y + 1, 0, "|crownwood_thorn[facing=up]").set(-1, y, 0, "|crownwood_thorn[facing=west]").set(4, y, 0, "|crownwood_thorn[facing=east]");
            k.set(0, 17, 0, "crownwood_thorn[facing=up]").set(3, 15, 0, "crownwood_thorn[facing=up]");
        });
        whole("keter_small_crown", KeterSights::smallCrown);

        // ---- The Shard Field ----
        whole("keter_lone_door", k -> {
            // Trampled on one side, and untouched on the other.
            k.box(-1, 0, 0, 1, 0, 0, HALO).col(-2, 0, 1, 4, HALO).col(2, 0, 1, 4, HALO).box(-1, 5, 0, 1, 5, 0, SCRIPT).set(-2, 5, 0, "halo_stone_slab").set(2, 5, 0, "halo_stone_slab");
            k.box(-4, 1, 1, 4, 1, 5, "pale_ash[layers=1,print=old]|pale_ash[layers=2,print=old]|pale_ash[layers=2]").box(-4, 1, -5, 4, 1, -1, "pale_ash[layers=5]");
        });
        whole("keter_sundial", k -> {
            k.disc(0, 0, 5.3, 0, POLISHED).ring(0, 0, 4.4, 5.4, 0, HALO).ring(0, 0, 0, 1.5, 0, SCRIPT);
            for (int j = 0; j < 12; j++) k.set((int) Math.round(Math.cos(j * Math.PI / 6) * 4.6), 1, (int) Math.round(Math.sin(j * Math.PI / 6) * 4.6), j == 7 ? "air" : "halo_stone_slab");
            for (int y = 1; y < 6; y++) k.box(0, y, y - 3, 0, y, 2, "crownstone_wall|crownstone");
        });
        whole("keter_gouged", k -> k.box(-5, 0, -1, 5, 0, 1, HALO).box(-5, 1, 0, 5, 4, 0, SCRIPT).box(-5, 5, 0, 5, 5, 0, "halo_stone_slab|halo_stone").box(0, 2, 0, 1, 3, 0, "air").set(0, 2, 0, "crownstone").set(1, 3, 0, "cobbled_deepslate_slab").set(1, 2, 0, "crownstone_slab").set(-5, 4, 0, "air").set(0, 1, 1, "crownstone_slab").set(2, 1, 2, "crownstone_brick_slab")
                .show(1.2, 1.08, 1.4, "iron_pickaxe", 30, 90, 0, 0.8));
        add("keter_shard_table", k -> {
            for (int x = -5; x <= 5; x++) k.box(x, (int) Math.round(2 + x * x * 0.05), -1, x, (int) Math.round(2 + x * x * 0.05), 1, x % 3 == 0 ? SCRIPT : HALO);
            k.set(-2, 1, 0, BRICK).set(2, 1, 0, BRICK).set(-1, 3, 0, "candle[candles=2]").set(1, 3, 1, "flower_pot").show(0.4, 3.05, -0.3, "bowl", 30, 90, 0, 0.6).set(0, 1, 3, "crownwood_stairs[facing=south]").set(0, 1, -3, "crownwood_stairs[facing=north]").chest(4, 1, 2, Direction.SOUTH);
        });
        whole("keter_crossed_shards", k -> {
            for (int side = -1; side <= 1; side += 2) for (double t = 0; t < 15; t += 0.4) {
                double x = side * (6 - t * 0.85 + t * t * 0.012), y = t * 0.9;
                k.box((int) Math.round(x), (int) Math.round(y), side < 0 ? 0 : 1, (int) Math.round(x) + 1, (int) Math.round(y), side < 0 ? 0 : 1, (int) (t * 2) % 5 == 0 ? SCRIPT : HALO);
            }
            k.patch(0, 0, 4, 1, "|crownstone_slab||pale_ash[layers=3]");
        });
        whole("keter_dark_glyph", k -> k.disc(0, 0, 4.4, 0, HALO).ring(0, 0, 2.3, 3.4, 0, SCRIPT).disc(0, 0, 1.4, 0, "gilded_tiles").set(-5, 1, 0, BRICK).set(5, 1, 0, BRICK).set(0, 1, 5, BRICK).set(0, 1, -5, BRICK).set(-5, 2, 0, "candle[candles=1]").set(5, 2, 0, "candle[candles=3]").set(0, 2, 5, "candle[candles=2]").set(0, 2, -5, "candle[candles=4]"));

        // ---- The Feather Fall ----
        whole("keter_wings", KeterSights::wings);
        whole("keter_quill", KeterSights::quill);
        add("keter_down_bed", k -> {
            k.ring(0, 0, 4.2, 6, 1, VANE).ring(0, 0, 4.8, 5.8, 2, VANE + "|").disc(0, 0, 4.1, 1, "white_carpet").disc(0.8, 0.4, 2.4, 1, "air").disc(0.8, 0.4, 2.4, 0, "white_wool").strew(7.5, 0.1, "pinion");
        });
        whole("keter_bowl_feather", KeterSights::bowlFeather);
        whole("keter_wing_bone", KeterSights::wingBone);
        whole("keter_feather_heap", KeterSights::featherHeap);

        // ---- The Court ----
        whole("keter_outward_thrones", KeterSights::outwardThrones);
        whole("keter_censer", KeterSights::censer);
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
        whole("keter_trumpet", Instruments::trumpet);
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
        whole("keter_arch", k -> k.arch(BRICK, HALO, "crownstone_brick_stairs").strew(8, 0.4, "pale_ash[layers=1]|pale_ash[layers=2]"));
        whole("keter_waymark", k -> k.waymark(POLISHED, "crownstone_brick_wall", "candle[candles=3]", "crownwood_planks"));
        add("keter_rest", k -> k.rest("crownwood_log", "white_wool"));
        whole("keter_fallen_pillar", k -> k.fallen("crownstone_pillar", HALO));
    }
}
