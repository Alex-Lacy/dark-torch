package darktorch.abyss;

import static darktorch.abyss.FindSites.add;
import static darktorch.abyss.FindSites.whole;

import net.minecraft.core.Direction;

/**
 * The buildings a floor's countries are known for, and the larger ones a player might cross a country to reach. They're placed and built the way
 * the small finds are ({@link Finds}), on islands wide enough for them.
 */
final class Works {
    private Works() {}

    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    // ---- What they're put together from ----

    /** Four walls with a post at each corner, emptied out, on a floor. */
    static Kit room(Kit k, int x0, int z0, int x1, int z1, int high, String floor, String wall, String post) {
        k.box(x0, 0, z0, x1, 0, z1, floor).box(x0, 1, z0, x1, high, z1, wall).box(x0 + 1, 1, z0 + 1, x1 - 1, high, z1 - 1, "air");
        return k.col(x0, z0, 1, high, post).col(x1, z0, 1, high, post).col(x0, z1, 1, high, post).col(x1, z1, 1, high, post);
    }

    /** A pitched roof over a rectangle, its ridge along z, with its two ends filled in. */
    static Kit roof(Kit k, int x0, int z0, int x1, int z1, int y, String stairs, String slab, String end) {
        for (int j = 0; x0 - 1 + j <= x1 + 1 - j; j++) {
            int a = x0 - 1 + j, b = x1 + 1 - j, up = y - 1 + j;
            if (a == b) k.box(a, up, z0 - 1, a, up, z1 + 1, slab);
            else k.box(a, up, z0 - 1, a, up, z1 + 1, stairs + "[facing=east]").box(b, up, z0 - 1, b, up, z1 + 1, stairs + "[facing=west]");
            // The eaves hang over the walls, and the first course over the walls stands on them.
            if (j > 0 && b - a > 1) k.box(a + 1, up, z0, b - 1, up, z0, end).box(a + 1, up, z1, b - 1, up, z1, end).box(a + 1, up, z0 + 1, b - 1, up, z1 - 1, "air");
        }
        return k;
    }

    /** A round tower's wall, hollow. */
    static Kit shell(Kit k, double r, int y0, int y1, String wall) {
        for (int y = y0; y <= y1; y++) k.ring(0, 0, r - 1.2, r, y, wall).disc(0, 0, r - 1.25, y, "air");
        return k;
    }

    /** Half a hollow ball on top of something. */
    static Kit dome(Kit k, double r, int y, double tall, String of) {
        int out = (int) Math.ceil(r);
        for (int x = -out; x <= out; x++) for (int z = -out; z <= out; z++) for (int up = 0; up <= tall; up++) {
            double d = (x * x + z * z) / (r * r) + up * up / (tall * tall), in = (x * x + z * z) / ((r - 1.3) * (r - 1.3)) + up * up / ((tall - 1.3) * (tall - 1.3));
            if (d <= 1) k.set(x, y + up, z, in <= 1 ? "air" : of);
        }
        return k;
    }

    /** Steps going up round the inside of a round tower, a block at a time. */
    static Kit winding(Kit k, double r, int y0, int y1, String slab, String full) {
        for (int j = 0; j <= (y1 - y0) * 2; j++) {
            double a = j * 0.9 / r * 1.05, y = y0 + j / 2.0;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            for (double q = r; q > r - 1.6; q -= 0.8) k.set((int) Math.round(Math.cos(a) * q), (int) Math.floor(y), (int) Math.round(Math.sin(a) * q), j % 2 == 0 ? slab + "[type=bottom]" : slab + "[type=top]");
            if (full != null && j % 8 == 0) k.set(x, (int) Math.floor(y) - 1, z, full);
        }
        return k;
    }

    static void all() {
        keter();
        chokmah();
        binah();
        chesed();
        gevurah();
        tiferet();
        netzach();
        yesod();
    }

    // ---- Keter ----

    private static void keter() {
        String brick = "crownstone_bricks", polished = "polished_crownstone", pillar = "crownstone_pillar[axis=y]", stair = "crownstone_brick_stairs", slab = "crownstone_brick_slab", halo = "halo_stone", script = "inscribed_halo_stone";
        // Eight thrones in a ring, all facing out. Whoever sat here wasn't looking at each other.
        whole("keter_throne_ring", k -> {
            for (int y = 0; y < 4; y++) k.disc(0, 0, 21 - y * 2.2, y, y == 3 ? polished : brick);
            k.ring(0, 0, 12.4, 13.2, 3, "chiseled_crownstone");
            for (int j = 0; j < 8; j++) {
                double a = j * Math.PI / 4 + Math.PI / 8, c = Math.cos(a), s = Math.sin(a);
                boolean tall = j % 2 == 0;
                if (j == 5) {
                    // One has been thrown down on its face, outward, over the steps.
                    for (int q = 0; q < 7; q++) k.box((int) Math.round(c * (13 + q)) - 1, 3 - q / 2, (int) Math.round(s * (13 + q)) - 1, (int) Math.round(c * (13 + q)) + 1, 4 - q / 2, (int) Math.round(s * (13 + q)) + 1, q == 6 ? halo : brick);
                    continue;
                }
                int up = tall ? 13 : 10;
                // The seat, its arms, and a back that narrows as it goes up.
                for (double q = 9.6; q <= 12.6; q += 0.5) for (double e = -2; e <= 2; e += 0.5)
                    for (int y = 4; y <= (q < 10.4 ? up - (Math.abs(e) > 1.2 ? 3 : 0) : Math.abs(e) > 1.6 ? 6 : 5); y++) k.set((int) Math.round(c * q - s * e), y, (int) Math.round(s * q + c * e), q < 10.4 ? Math.abs(e) < 0.6 ? pillar : brick : polished);
                k.set((int) Math.round(c * 9.9), up + 1, (int) Math.round(s * 9.9), tall ? script : halo);
            }
            // The middle, which none of them can see, is a hole with nothing under it.
            for (int y = -26; y <= 3; y++) k.disc(0, 0, 4.4, y, "air");
            k.ring(0, 0, 4.4, 5.4, 4, "crownstone_brick_wall|crownstone_brick_wall|crownstone_brick_wall|air");
        });
        // The one halo that is almost all there. A span of it's missing at the top, and the writing runs on round the inside.
        whole("keter_near_whole_ring", k -> {
            k.disc(0, 0, 9, 0, polished).box(-11, 0, -3, 11, 1, 3, brick).box(-8, 2, -2, 8, 2, 2, brick);
            for (double a = 0; a < Math.PI * 2; a += 0.012) {
                double up = Math.abs(Math.toDegrees(a) - 62);
                if (up < 13) continue;
                for (int z = -3; z <= 3; z++) for (int q = 0; q < 3; q++) {
                    double r = 21 + q;
                    if (Math.abs(z) == 3 && q == 1) continue;
                    if (up < 17 && k.roll((int) (a * 40) * 7 + z * 3 + q) < 0.5) continue;
                    k.set((int) Math.round(Math.cos(a) * r), (int) Math.round(23 + Math.sin(a) * r), z, q == 0 && Math.abs(z) < 2 ? script : halo);
                }
            }
            k.box(-3, 0, -3, 3, 1, 3, brick).box(-6, 3, -3, 6, 3, 3, "").set(9, 1, 6, halo).set(10, 1, 6, halo).set(10, 1, 7, script).set(-8, 1, -8, halo);
        });
        // Several trunks that came up through the rock together and closed over it in thorns.
        whole("keter_great_crown", k -> {
            String log = "crownwood_log[axis=y]", side = "crownwood_log[axis=x]|crownwood_log[axis=z]";
            for (int j = 0; j < 7; j++) {
                double a = j * Math.PI * 2 / 7, c = Math.cos(a), s = Math.sin(a);
                k.bar(c * 15, -3, s * 15, c * 13, 8, s * 13, 2.2, log).bar(c * 13, 8, s * 13, c * 15.5, 17 + j % 3 * 2, s * 15.5, 1.4, log).bar(c * 15.5, 17 + j % 3 * 2, s * 15.5, c * 13.4, 25 + j % 3 * 3, s * 13.4, 0.9, log);
                // Two bands of it wound from one trunk to the next.
                double b = a + Math.PI * 2 / 7;
                for (int w = 0; w < 2; w++) {
                    double ya = 8 + w * 6 + Math.sin(j * 2.1 + w) * 1.5, yb = 8 + w * 6 + Math.sin((j + 1) % 7 * 2.1 + w) * 1.5;
                    k.bar(c * 13.6, ya, s * 13.6, Math.cos((a + b) / 2) * 15, (ya + yb) / 2 + 2, Math.sin((a + b) / 2) * 15, 1.1, side).bar(Math.cos((a + b) / 2) * 15, (ya + yb) / 2 + 2, Math.sin((a + b) / 2) * 15, Math.cos(b) * 13.6, yb, Math.sin(b) * 13.6, 1.1, side);
                }
                for (int y = 5; y < 26; y += 3) {
                    double q = 16.8 + Math.sin(y + j) * 0.8;
                    boolean wide = Math.abs(c) > Math.abs(s);
                    k.bar(c * (q - 2.4), y, s * (q - 2.4), c * q, y + 1, s * q, 0, log).set((int) Math.round(c * q) + (wide ? (c > 0 ? 1 : -1) : 0), y + 1, (int) Math.round(s * q) + (wide ? 0 : s > 0 ? 1 : -1), "crownwood_thorn[facing=" + (wide ? c > 0 ? "east" : "west" : s > 0 ? "south" : "north") + "]");
                }
            }
            k.patch(0, 0, 7, 1, "pale_ash[layers=2]|pale_ash[layers=3]").disc(0, 0, 2.4, 0, polished).disc(0, 0, 1.4, 1, brick).chest(0, 2, 0, S);
        });
    }

    // ---- Chokmah ----

    private static void chokmah() {
        String brick = "sagestone_bricks", polished = "polished_sagestone", pillar = "sagestone_pillar[axis=y]", stair = "sagestone_brick_stairs", slab = "sagestone_brick_slab", carved = "chiseled_sagestone", wood = "starwood_planks", log = "starwood_log";
        // Where somebody watched the stars for long enough to make a map of them that still works.
        add("chokmah_observatory", k -> {
            k.disc(0, 0, 20, 0, polished + "|" + brick + "|" + polished).ring(0, 0, 18.6, 19.8, 1, "sagestone_brick_wall|sagestone_brick_wall|");
            shell(k, 12, 1, 11, brick);
            for (int j = 0; j < 12; j++) {
                double a = j * Math.PI / 6;
                k.col((int) Math.round(Math.cos(a) * 12), (int) Math.round(Math.sin(a) * 12), 1, 12, pillar);
                if (j % 3 != 0) for (int y = 4; y <= 7; y++) k.set((int) Math.round(Math.cos(a + 0.26) * 11.3), y, (int) Math.round(Math.sin(a + 0.26) * 11.3), "blue_stained_glass_pane");
            }
            k.ring(0, 0, 11.4, 13.2, 12, carved);
            dome(k, 12.2, 13, 11, "waxed_weathered_cut_copper|waxed_weathered_copper|waxed_exposed_cut_copper");
            // The slit it looks out of, and the way in.
            k.box(-1, 14, 0, 1, 25, 13, "air").box(-1, 1, 10, 1, 4, 13, "air").box(-2, 5, 11, 2, 5, 12, carved);
            // The instrument: a long tube on a turning stand, pointing up through the slit.
            k.disc(0, 0, 3.4, 1, brick).disc(0, 0, 2.2, 2, polished).col(0, 0, 3, 6, pillar).box(-1, 6, 0, 1, 7, 0, "waxed_copper_block");
            k.bar(0, 5, -6, 0, 17, 7, 1.5, "waxed_copper_block|waxed_cut_copper").bar(0, 5, -6, 0, 6, -5, 1.7, "gold_block").bar(0, 16.4, 6.4, 0, 17, 7, 1.7, "gold_block").set(0, 18, 8, "light_blue_stained_glass").set(0, 4, -7, "black_stained_glass");
            // The charts are on the floor and the walls are books.
            for (int j = 0; j < 40; j++) {
                double a = j * 2.4, r = 4 + j * 0.16;
                k.set((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r), j % 5 == 0 ? "sea_lantern" : "starry_sagestone");
            }
            for (int side = -1; side <= 1; side += 2) k.box(side * 9, 1, -4, side * 9, 4, 4, "sage_shelf").box(side * 9, 5, -4, side * 9, 5, 4, slab).set(side * 9, 3, 1, "archive_shelf_empty").set(side * 9, 2, -2, "archive_shelf_empty");
            k.box(-3, 1, -10, 3, 1, -9, "starwood_slab[type=top]").show(-2, 2.06, -9, "map", 20, 90, 0, 0.9).show(1.4, 2.06, -9, "spyglass", 70, 90, 0, 0.8).show(2.6, 2.06, -9.4, "writable_book", 10, 90, 0, 0.7).set(-3, 2, -10, "candle[candles=3]").set(0, 1, -7, stair + "[facing=south]");
            k.chest(0, 2, -10, S, "chokmah_observatory");
        });
        whole("chokmah_standing_ring", k -> {
            // Set up to mark something in the sky that has moved on since.
            k.disc(0, 0, 3, 0, polished).box(-2, 1, 0, 2, 1, 1, brick).box(-2, 2, 0, 2, 2, 1, slab);
            for (int j = 0; j < 14; j++) {
                double a = j * Math.PI / 7, r = 13;
                int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r), high = 6 + (int) (k.roll(20 + j) * 3);
                if (j == 5) {
                    k.box(x - 1, 1, z - 5, x, 2, z + 1, "sagestone");
                    continue;
                }
                k.box(x - 1, 0, z, x, high, z + 1, "sagestone|sagestone|starry_sagestone");
                k.set(x, 4, z, "starry_sagestone");
                // Some of them still carry the stone across.
                if (j % 4 == 0) k.bar(Math.cos(a) * r, high + 1, Math.sin(a) * r, Math.cos(a + Math.PI / 7) * r, high + 1, Math.sin(a + Math.PI / 7) * r, 1, "sagestone").col((int) Math.round(Math.cos(a + Math.PI / 7) * r), (int) Math.round(Math.sin(a + Math.PI / 7) * r), 1, high, "sagestone");
            }
            k.strew(12, 0.08, "stargrass");
        });
        add("chokmah_scholars_cell", k -> {
            // One room, one bed, one window, and more books than either has space for.
            room(k, -5, -4, 5, 4, 5, polished, brick, pillar);
            roof(k, -5, -4, 5, 4, 6, stair, slab, brick);
            k.box(0, 1, 4, 0, 2, 4, "air").set(0, 3, 4, carved).box(-3, 2, -4, -1, 3, -4, "blue_stained_glass_pane").box(4, 1, -3, 4, 4, 3, "sage_shelf").box(-4, 1, 1, -4, 3, 3, "sage_shelf").set(4, 2, 0, "archive_shelf_empty").set(4, 4, 2, "air")
                    .set(-2, 1, -3, "lectern[facing=south]").set(-4, 1, -3, "blue_bed[part=head,facing=north]").set(-4, 1, -2, "blue_bed[part=foot,facing=north]").set(1, 1, -3, "starwood_slab[type=top]").set(2, 1, -3, "starwood_slab[type=top]").set(2, 2, -3, "candle[candles=2]").set(1, 1, -2, stair + "[facing=south]");
            for (int j = 0; j < 14; j++) k.loose(1.6 + j % 3 * 0.7, 1.1 + j / 3 * 0.16, 1.6 + j % 2 * 0.8, j % 3 == 0 ? "blue_wool" : j % 3 == 1 ? "brown_wool" : "white_wool", j * 37, 0, 0, 0.6, 0.14, 0.44);
            k.set(-6, 1, 5, "decorated_pot[facing=south]").chest(3, 1, -3, S);
        });
    }

    // ---- Binah ----

    private static void binah() {
        String brick = "nightstone_bricks", polished = "polished_nightstone", pillar = "nightstone_pillar[axis=y]", stair = "nightstone_brick_stairs", slab = "nightstone_brick_slab", wall = "nightstone_brick_wall", wood = "ebonwood_planks", log = "ebonwood_log";
        add("binah_lych_gate", k -> {
            // Where the dead were set down and waited for somebody to say a word. There's no yard behind it.
            k.box(-4, 0, -4, 4, 0, 4, polished);
            for (int x = -3; x <= 3; x += 6) k.box(x, 1, -3, x, 2, 3, brick).col(x, -3, 3, 5, log + "[axis=y]").col(x, 3, 3, 5, log + "[axis=y]").box(x, 6, -4, x, 6, 4, log + "[axis=z]").set(x, 3, 0, "ebonwood_fence").set(x, 4, 0, "ebonwood_fence").set(x, 5, 0, "ebonwood_fence");
            roof(k, -3, -4, 3, 4, 7, stair, slab, "air");
            k.box(-3, 6, -4, 3, 6, -4, log + "[axis=x]").box(-3, 6, 4, 3, 6, 4, log + "[axis=x]").box(-1, 1, -1, -1, 1, 1, wall).box(1, 1, -1, 1, 1, 1, wall).box(-1, 2, -2, 1, 2, 2, "ebonwood_slab").loose(0, 2.62, 0, "black_wool", 0, 0, 0, 0.9, 0.24, 3.4).set(0, 5, 4, "iron_chain[axis=y]").set(0, 4, 4, "bell[attachment=ceiling,facing=east]").set(0, 5, 4, log + "[axis=x]");
            k.strew(10, 0.03, "headstone");
        });
        add("binah_sextons_hut", k -> {
            room(k, -4, -5, 4, 4, 4, polished, brick, log + "[axis=y]");
            roof(k, -4, -5, 4, 4, 5, stair, slab, wood);
            k.box(0, 1, 4, 0, 2, 4, "air").set(-4, 2, 0, "gray_stained_glass_pane").set(4, 2, -1, "gray_stained_glass_pane").box(-1, 1, -5, 1, 7, -6, brick).box(-1, 1, -4, 1, 1, -4, polished).set(0, 1, -4, "campfire[lit=false]").set(0, 2, -4, "air")
                    .set(-3, 1, -3, "black_bed[part=head,facing=north]").set(-3, 1, -2, "black_bed[part=foot,facing=north]").set(3, 1, 0, "ebonwood_slab[type=top]").set(3, 1, 1, "ebonwood_slab[type=top]").set(2, 1, 1, "ebonwood_stairs[facing=west]").show(3, 2.06, 0.4, "bowl", 20, 90, 0, 0.6).set(3, 2, 1, "black_candle[candles=2]");
            // His spades are by the door in order of size, and beside the hut is the work he had left.
            for (int j = 0; j < 4; j++) k.show(-3.1 + j * 0.6, 1.5 + j * 0.12, 3.35, "iron_shovel", 0, 0, 45, 0.8 + j * 0.2);
            for (int j = 0; j < 3; j++) k.box(7, 0, -5 + j * 4, 8, 0, -3 + j * 4, "air").box(7, -1, -5 + j * 4, 8, -1, -3 + j * 4, "air").box(9, 1, -5 + j * 4, 9, 1, -3 + j * 4, "gravesoil").set(7, 1, -6 + j * 4, j == 2 ? "air" : "headstone");
            k.chest(3, 1, -3, S);
        });
        add("binah_drowned_colonnade", k -> {
            // A walk down to the water, from before there was so much of it.
            k.box(-6, 0, -17, 6, 0, 17, polished + "|" + brick + "|" + polished);
            for (int z = -15; z <= 15; z += 5) for (int side = -1; side <= 1; side += 2) {
                int high = (int) (5 + 6 * k.roll(30 + z * 2 + side));
                k.box(side * 5 - 1, 1, z - 1, side * 5 + 1, 1, z + 1, brick).col(side * 5, z, 2, Math.min(9, high), pillar);
                if (high >= 9) k.box(side * 5 - 1, 10, z - 1, side * 5 + 1, 10, z + 1, "chiseled_nightstone");
                if (high >= 9 && z < 15) k.box(side * 5, 11, z, side * 5, 11, z + 4, brick);
                if (high < 7) k.box(side * 3, 1, z, side * 3, 1, z + 3, "nightstone_pillar[axis=z]");
            }
            k.box(-1, 0, -17, 1, 0, 17, "heavy_water").box(-1, -1, -17, 1, -1, 17, brick).disc(0, -17, 3, 0, "heavy_water").disc(0, -17, 3, -1, brick).box(-1, 1, -20, 1, 3, -20, brick).set(0, 4, -20, "mourner").chest(3, 1, -16, S);
        });
    }

    // ---- Chesed ----

    private static void chesed() {
        String brick = "mercystone_bricks", moss = "mossy_mercystone_bricks", polished = "polished_mercystone", pillar = "mercystone_pillar[axis=y]", stair = "mercystone_brick_stairs", slab = "mercystone_brick_slab", wall = "mercystone_brick_wall", wood = "mercywood_planks", log = "mercywood_log";
        whole("chesed_open_tent", k -> {
            // Open on all four sides, so that whoever was coming could come straight in.
            k.disc(0, 0, 13, 0, "sand|dew_moss|sandstone|sand").box(-7, 1, -7, 7, 1, 7, "white_carpet|light_blue_carpet|white_carpet").box(-7, 1, 0, 7, 1, 0, "blue_carpet").box(0, 1, -7, 0, 1, 7, "blue_carpet");
            for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
                int m = Math.max(Math.abs(x), Math.abs(z)), y = 6 + (int) Math.round(7 * Math.pow(1 - m / 10.0, 1.6));
                k.set(x, y, z, Math.floorMod(x + (Math.abs(x) >= Math.abs(z) ? 0 : z), 4) < 2 ? "white_wool" : "light_blue_wool");
                if (m > 0 && m < 8 && y > 8) k.set(x, y - 1, z, "white_wool");
                if (m == 10 && Math.floorMod(x + z, 2) == 0) k.set(x, 5, z, "light_blue_wool");
            }
            for (int side = -1; side <= 1; side += 2) k.col(side * 9, 9, 1, 5, log + "[axis=y]").col(side * 9, -9, 1, 5, log + "[axis=y]");
            k.col(4, 4, 1, 9, log + "[axis=y]").col(-4, 4, 1, 9, log + "[axis=y]").col(4, -4, 1, 9, log + "[axis=y]").col(-4, -4, 1, 9, log + "[axis=y]").set(0, 12, 0, "iron_chain[axis=y]").set(0, 11, 0, "dew_lantern");
            // The table's always laid.
            k.box(-3, 1, -1, 3, 1, 1, "mercywood_slab[type=top]").box(-3, 1, -3, 3, 1, -3, "white_wool").box(-3, 1, 3, 3, 1, 3, "white_wool");
            for (int x = -2; x <= 2; x += 2) k.show(x, 2.06, 0, "bread", 30 + x * 40, 90, 0, 0.7).show(x + 0.6, 2.1, -0.6, "bowl", 0, 90, 0, 0.5).show(x - 0.4, 2.06, 0.7, x == 0 ? "honey_bottle" : "apple", 10, 90, 0, 0.5);
            k.set(3, 2, 0, "candle[candles=2,lit=true]").set(-3, 2, 0, "cake").set(-8, 1, 6, "water_cauldron[level=3]").set(7, 1, -7, "barrel[facing=up]").barrel(8, 1, -7);
        });
        add("chesed_frozen_hospice", k -> {
            // They're still in their cots, under ice you can see through. Whoever wants what's in the chests will want a fire.
            room(k, -7, -13, 7, 13, 7, brick + "|" + moss + "|" + brick, brick + "|" + moss + "|" + brick, pillar);
            roof(k, -7, -13, 7, 13, 8, stair, slab, brick);
            for (int z = -10; z <= 10; z += 4) for (int side = -1; side <= 1; side += 2) k.box(side * 7, 3, z, side * 7, 5, z, "light_blue_stained_glass_pane").col(side * 7, z + 2, 1, 7, pillar);
            k.box(-1, 1, 13, 1, 4, 13, "air").box(-1, 5, 13, 1, 5, 13, "chiseled_mercystone");
            // The snow has come in through the roof, and the ice up from the floor.
            for (int x = -6; x <= 6; x++) for (int z = -12; z <= 12; z++) {
                double n = AbyssMap.noise(k.hash() + 77, x / 4.0, z / 4.0);
                if (n > 0.66) for (int y = 8; y <= 15; y++) k.set(x, y, z, "air");
                if (Math.abs(x) < 3) k.set(x, 0, z, "packed_ice|ice").set(x, 1, z, n > 0.6 ? "snow[layers=5]" : "snow[layers=2]");
            }
            for (int z = -10; z <= 8; z += 3) for (int side = -1; side <= 1; side += 2) {
                k.set(side * 5, 1, z, "white_bed[part=head,facing=" + (side < 0 ? "west" : "east") + "]").set(side * 4, 1, z, "white_bed[part=foot,facing=" + (side < 0 ? "west" : "east") + "]").set(side * 5, 2, z, "ice").set(side * 4, 2, z, "ice").set(side * 6, 1, z, "ice").set(side * 6, 2, z, "ice");
                if ((z + 10) % 6 == 0) k.box(side * 4, 3, z, side * 5, 3, z, "snow[layers=3]");
            }
            k.box(-3, 1, -12, 3, 3, -11, "ice").chest(-2, 1, -12, S, "chesed_hospice").chest(2, 1, -12, S, "chesed_hospice").box(-2, 2, -12, -2, 2, -12, "ice").set(0, 1, -12, "mercystone_brick_wall").set(0, 2, -12, "blue_ice").set(0, 5, 0, "iron_chain[axis=y]").set(0, 4, 0, "raindrop_lamp");
            for (int j = 0; j < 9; j++) k.col(-6 + j * 7 % 13, -11 + j * 5 % 23, 6, 7, "packed_ice|ice");
        });
        add("chesed_tithe_barn", k -> {
            // A tenth of everything went in here. A tenth of nothing is what's left.
            room(k, -6, -11, 6, 11, 7, "coarse_dirt|" + polished, wood, log + "[axis=y]");
            k.box(-6, 1, -11, 6, 2, 11, brick).box(-5, 1, -10, 5, 2, 10, "air");
            for (int z = -7; z <= 7; z += 7) for (int side = -1; side <= 1; side += 2) k.col(side * 6, z, 1, 7, log + "[axis=y]").col(side * 3, z, 1, 8, log + "[axis=y]").box(-5, 8, z, 5, 8, z, log + "[axis=x]");
            roof(k, -6, -11, 6, 11, 8, "mercywood_stairs", "mercywood_slab", wood);
            for (int z = -7; z <= 7; z += 7) k.box(-5, 8, z, 5, 8, z, log + "[axis=x]");
            k.box(-2, 1, 11, 2, 5, 11, "air").box(-5, 1, -10, -4, 1, -8, "hay_block").set(4, 1, -9, "barrel[facing=south]").set(4, 1, -8, "barrel[facing=up,open=true]").set(4, 2, -9, "barrel[facing=up]").show(0, 1.06, -4, "wheat", 40, 90, 0, 0.9).show(1.6, 1.06, 1, "wheat", 100, 90, 0, 0.8).set(3, 1, 9, "composter")
                    .barrel(4, 1, -10);
        });
        whole("chesed_rain_cistern", k -> {
            // It was built for a hundred years of drought. It has rained every day since.
            k.disc(0, 0, 10.6, 0, brick);
            for (int y = 1; y <= 4; y++) k.ring(0, 0, 8.4, 10, y, y == 4 ? "chiseled_mercystone|" + brick : brick + "|" + moss);
            for (int y = -4; y <= 3; y++) k.disc(0, 0, 8.4, y, "water");
            for (int y = -5; y <= 0; y++) k.ring(0, 0, 8.4, 9.6, y, brick);
            k.disc(0, 0, 9, -5, brick);
            for (int x = -4; x <= 4; x += 4) for (int z = -4; z <= 4; z += 4) k.col(x, z, -4, 5, pillar);
            for (int j = 0; j < 8; j++) {
                double a = j * Math.PI / 4;
                k.col((int) Math.round(Math.cos(a) * 9.4), (int) Math.round(Math.sin(a) * 9.4), 5, 7, pillar);
            }
            k.ring(0, 0, 8.6, 10.2, 8, slab).box(-1, 1, 9, 1, 1, 12, stair + "[facing=north]").box(-1, 2, 9, 1, 2, 11, stair + "[facing=north]").box(-1, 3, 9, 1, 3, 10, stair + "[facing=north]").box(-1, 1, 10, 1, 1, 11, brick).box(-1, 2, 10, 1, 2, 10, brick).box(-1, 4, 8, 1, 5, 10, "air").set(3, 4, 0, "lily_pad").set(-2, 4, 3, "lily_pad").set(1, 4, -5, "lily_pad").chest(0, -4, 1, S);
        });
        add("chesed_wayside_shelter", k -> {
            // Three walls and a roof, by nobody's order, for whoever the rain caught.
            k.box(-5, 0, -3, 5, 0, 4, brick + "|" + moss).box(-5, 1, -3, 5, 4, -3, brick + "|" + moss).box(-5, 1, -2, -5, 4, 1, brick).box(5, 1, -2, 5, 4, 1, brick).col(-5, 3, 1, 4, log + "[axis=y]").col(5, 3, 1, 4, log + "[axis=y]").col(0, 3, 1, 4, log + "[axis=y]");
            for (int j = 0; j < 4; j++) k.box(-6, 7 - j, -4 + j * 2, 6, 7 - j, -3 + j * 2, "mercywood_slab[type=top]").box(-6, 7 - j, -4 + j * 2 + 1, 6, 7 - j, -4 + j * 2 + 1, "mercywood_slab[type=bottom]");
            k.box(-5, 5, -3, 5, 6, -3, wood).box(-4, 1, -2, 4, 1, -2, "mercywood_stairs[facing=north]").set(0, 1, 0, "campfire[lit=true]").set(-4, 1, 1, "barrel[facing=up]").set(4, 1, 0, "light_blue_bed[part=foot,facing=south]").set(4, 1, 1, "light_blue_bed[part=head,facing=south]").set(-3, 3, 0, "air").set(0, 4, 2, "dew_lantern").barrel(-4, 1, 0);
        });
    }

    // ---- Gevurah ----

    private static void gevurah() {
        String brick = "wrathstone_bricks", cracked = "wrathstone_bricks|wrathstone_bricks|cracked_wrathstone", polished = "polished_wrathstone", pillar = "wrathstone_pillar[axis=y]", stair = "wrathstone_brick_stairs", slab = "wrathstone_brick_slab", wall = "wrathstone_brick_wall", wood = "emberwood_planks", log = "emberwood_log", bars = "iron_bars";
        add("gevurah_great_forge", k -> {
            // Every sword on the floor came out of this hall. The fires went out in the middle of one.
            room(k, -12, -19, 12, 19, 11, polished + "|blackstone|" + brick, cracked, pillar);
            for (int z = -15; z <= 15; z += 6) for (int side = -1; side <= 1; side += 2) {
                k.box(side * 13, 1, z, side * 13, 8, z, brick).box(side * 12, 9, z, side * 13, 9, z, brick).col(side * 7, z, 1, 11, pillar).set(side * 7, 1, z, "chiseled_wrathstone");
                if (z < 15) k.box(side * 12, 5, z + 2, side * 12, 9, z + 4, bars);
            }
            // The roof's ribs, and what's left on them.
            for (int z = -19; z <= 19; z++) for (int x = -12; x <= 12; x++) {
                int y = 12 + (int) ((12 - Math.abs(x)) * 0.5);
                boolean rib = Math.floorMod(z + 15, 6) == 0;
                if (rib) k.set(x, y, z, log + "[axis=x]").set(x, y - 1, z, Math.abs(x) % 4 == 0 ? log + "[axis=y]" : "");
                else if (AbyssMap.noise(k.hash() + 78, x / 5.0, z / 5.0) < 0.42) k.set(x, y, z, slab);
            }
            k.box(-2, 1, 19, 2, 6, 19, "air").box(-3, 7, 19, 3, 7, 19, "chiseled_wrathstone");
            // Three hearths down one side with their hoods, cold.
            for (int z = -12; z <= 8; z += 10) {
                k.box(-11, 1, z - 2, -9, 2, z + 2, brick).box(-10, 2, z - 1, -9, 2, z + 1, "cinders").box(-10, 1, z - 1, -9, 1, z + 1, "coal_block").box(-11, 6, z - 2, -9, 7, z + 2, brick).box(-11, 8, z - 1, -10, 16, z + 1, brick).box(-11, 9, z, -11, 17, z, "air").set(-8, 1, z + 2, "water_cauldron[level=1]").set(-6, 1, z, "damaged_anvil[facing=north]");
                k.box(-11, 3, z - 2, -11, 5, z + 2, brick);
            }
            // A blade as long as the hall is wide, half drawn out of its mould.
            k.box(2, 1, -14, 10, 1, 6, "blackstone").box(4, 1, -13, 7, 1, 5, "magma_block|blackstone|blackstone").bar(5.5, 2, -13, 5.5, 2, 2, 0, "iron_block").box(5, 2, -12, 6, 2, 1, "iron_block").box(4, 2, 2, 7, 2, 2, "gold_block").box(5, 2, 3, 6, 2, 6, "stripped_emberwood_log[axis=z]");
            k.col(9, -16, 1, 8, log + "[axis=y]").box(5, 9, -16, 9, 9, -16, log + "[axis=x]").col(5, -16, 4, 8, "iron_chain[axis=y]").set(5, 3, -16, "crucible_plate|iron_block").set(10, 1, 10, "grindstone[face=floor,facing=west]").set(10, 1, 12, "smithing_table").box(8, 1, 15, 11, 1, 16, "raw_iron_block|coal_block").bloodChest(0, 1, -17, S, "gevurah_forge").bloodChest(10, 1, 8, W, "gevurah_forge");
        });
        whole("gevurah_city_of_refuge", k -> {
            // Six cities had gates that were never shut, for anyone who had killed and not meant to. This is one of them.
            k.disc(0, 0, 26, 0, brick + "|wrathstone|wrathstone").ring(0, 0, 0, 5, 0, polished).box(-1, 0, 0, 1, 0, 27, polished);
            for (double a = 0; a < Math.PI * 2; a += 0.01) {
                int x = (int) Math.round(Math.cos(a) * 25), z = (int) Math.round(Math.sin(a) * 25), top = 9 + (int) (Math.toDegrees(a) / 5) % 2;
                k.col(x, z, 1, top, brick).col((int) Math.round(Math.cos(a) * 24), (int) Math.round(Math.sin(a) * 24), 1, 7, "wrathstone").set((int) Math.round(Math.cos(a) * 23), 7, (int) Math.round(Math.sin(a) * 23), slab + "[type=top]");
            }
            for (int j = 0; j < 8; j++) {
                double a = j * Math.PI / 4 + Math.PI / 8;
                int x = (int) Math.round(Math.cos(a) * 24.5), z = (int) Math.round(Math.sin(a) * 24.5);
                k.box(x - 2, 1, z - 2, x + 2, 12, z + 2, brick).box(x - 1, 8, z - 1, x + 1, 11, z + 1, "air").box(x - 2, 13, z - 2, x + 2, 13, z + 2, wall + "|" + wall + "|air").box(x - 1, 13, z - 1, x + 1, 13, z + 1, slab).set(x, 9, z + (z > 0 ? -2 : 2), "air").set(x, 10, z + (z > 0 ? -2 : 2), "air");
            }
            // The gate. Its leaves have been standing back against the wall so long that the hinges are gone.
            k.box(-6, 1, 22, 6, 14, 27, brick).box(-2, 1, 22, 2, 8, 27, "air").box(-1, 9, 22, 1, 9, 27, "air").box(-6, 15, 22, 6, 15, 27, wall + "|air").box(-3, 1, 28, -3, 8, 30, wood).box(3, 1, 28, 3, 8, 30, wood).box(-3, 3, 28, -3, 3, 30, "iron_block").box(3, 3, 28, 3, 3, 30, "iron_block").box(-4, 11, 28, 4, 11, 28, "chiseled_wrathstone").sign(-4, 3, 28, "crimson_wall_sign[facing=south]", "refuge", 4);
            // Houses round a well: whoever was let in stayed until a priest had died.
            int[][] houses = {{-15, -8, 6, 5}, {-14, 3, 5, 6}, {9, -9, 6, 5}, {9, 4, 5, 5}, {-4, -18, 8, 5}, {-9, 13, 5, 4}, {6, 13, 5, 4}};
            for (int n = 0; n < houses.length; n++) {
                int[] h = houses[n];
                int x1 = h[0] + h[2], z1 = h[1] + h[3], high = 4 + n % 3;
                room(k, h[0], h[1], x1, z1, high, polished, cracked, pillar);
                k.box(h[0], high + 1, h[1], x1, high + 1, z1, slab + "[type=bottom]").box(h[0], high + 1, h[1], h[0], high + 1, z1, wall).box(x1, high + 1, h[1], x1, high + 1, z1, wall);
                boolean south = h[1] < -10, north = h[1] > 10, west = h[0] > 0;
                int cx = (h[0] + x1) / 2, cz = (h[1] + z1) / 2;
                if (south) k.box(cx, 1, z1, cx, 2, z1, "air").set(cx - 2, 3, z1, bars).set(cx + 2, 3, z1, bars);
                else if (north) k.box(cx, 1, h[1], cx, 2, h[1], "air").set(cx + 2, 3, h[1], bars);
                else k.box(west ? h[0] : x1, 1, cz, west ? h[0] : x1, 2, cz, "air").set(west ? h[0] : x1, 3, cz + 2, bars);
                k.set(h[0] + 1, 1, h[1] + 1, "red_bed[part=head,facing=north]").set(h[0] + 1, 1, h[1] + 2, "red_bed[part=foot,facing=north]").set(x1 - 1, 1, h[1] + 1, n % 2 == 0 ? "crafting_table" : "barrel[facing=up]").set(x1 - 1, 2, h[1] + 1, "red_candle[candles=2]");
            }
            k.ring(0, 0, 1.6, 2.8, 1, brick).disc(0, 0, 1.6, 0, "blackstone").col(-2, 0, 2, 4, "emberwood_fence").col(2, 0, 2, 4, "emberwood_fence").box(-2, 5, 0, 2, 5, 0, slab).set(0, 4, 0, "iron_chain[axis=y]").set(0, 3, 0, "iron_chain[axis=y]").bloodChest(0, 1, -15, S, "gevurah_forge").chest(-12, 1, 4, S);
        });
        add("gevurah_watch_tower", k -> {
            for (int y = 0; y <= 20; y++) k.box(-3 - (y < 3 ? 1 : 0), y, -3 - (y < 3 ? 1 : 0), 3 + (y < 3 ? 1 : 0), y, 3 + (y < 3 ? 1 : 0), cracked);
            k.box(-2, 1, -2, 2, 19, 2, "air").box(-4, 18, -4, 4, 18, 4, polished).box(-2, 18, -2, -2, 18, -2, "air").box(-4, 19, -4, 4, 19, 4, wall).box(-3, 19, -3, 3, 25, 3, "air").box(-2, 7, -2, 2, 7, 2, wood).box(-2, 13, -2, 2, 13, 2, wood);
            for (int y = 1; y <= 18; y++) k.set(-2, y, -2, "ladder[facing=south]");
            for (int side = -1; side <= 1; side += 2) k.col(side * 4, 4, 19, 23, log + "[axis=y]").col(side * 4, -4, 19, 23, log + "[axis=y]").set(0, 9, side * 3, bars).set(side * 3, 15, 0, bars);
            for (int j = 0; j < 3; j++) k.box(-5 + j * 2, 24 + j, -5 + j * 2, 5 - j * 2, 24 + j, 5 - j * 2, slab);
            k.box(0, 1, 3, 0, 2, 4, "air").set(0, 19, 0, brick).set(0, 20, 0, "campfire[lit=false]").set(2, 8, 2, "barrel[facing=up]").set(1, 14, -2, "red_bed[part=foot,facing=east]").set(2, 14, -2, "red_bed[part=head,facing=east]").bloodChest(2, 14, 1, W, "gevurah_find");
        });
        add("gevurah_armoury", k -> {
            room(k, -6, -9, 6, 9, 6, polished, cracked, pillar);
            k.box(-7, 7, -10, 7, 7, 10, slab + "[type=bottom]").box(-6, 7, -9, 6, 7, 9, brick).box(-7, 8, -10, 7, 8, -10, wall).box(-7, 8, 10, 7, 8, 10, wall).box(-1, 1, 9, 1, 3, 9, bars).box(0, 1, 9, 0, 2, 9, "air");
            for (int z = -7; z <= 5; z += 3) for (int side = -1; side <= 1; side += 2) {
                k.box(side * 5, 1, z, side * 5, 1, z + 1, "emberwood_slab[type=top]").set(side * 6, 4, z, bars);
                k.show(side * 5.4, 3, z + 0.5, z % 2 == 0 ? "iron_sword" : "iron_axe", side < 0 ? 90 : -90, 0, 45, 1).show(side * 5, 2.06, z + 0.5, z % 2 == 0 ? "iron_helmet" : "arrow", side * 60, 90, 0, 0.8);
            }
            for (int z = -5; z <= 3; z += 4) k.stand(0, 1, z, 0, true, z == -1 ? "" : "minecraft:iron_helmet", "minecraft:chainmail_chestplate", "", z == 3 ? "" : "minecraft:iron_boots", z == -5 ? "minecraft:iron_sword" : "");
            k.bloodChest(0, 1, -8, S, "gevurah_forge");
        });
        whole("gevurah_gibbet_row", k -> {
            // Along what must have been a road.
            for (int z = -15; z <= 15; z++) k.box(-1, 0, z, 1, 0, z, "gravel|wrath_grit|" + brick);
            for (int j = 0; j < 5; j++) for (int side = -1; side <= 1; side += 2) {
                int z = -14 + j * 7, high = 7 + (j + side) % 2;
                k.set(side * 5, 0, z, brick).col(side * 5, z, 1, high, log + "[axis=y]").box(Math.min(side * 5, side * 3), high, z, Math.max(side * 5, side * 3), high, z, log + "[axis=x]").set(side * 4, high - 1, z, "emberwood_fence");
                if (j == 2 && side > 0) k.show(side * 3, 1.06, z, "iron_chain", 30, 90, 0, 0.9);
                else k.set(side * 3, high - 1, z, "iron_chain[axis=y]").set(side * 3, high - 2, z, "gibbet_cage");
            }
            k.strew(12, 0.03, "bone_block[axis=x]|cinders|cinders");
        });
        whole("gevurah_ordeal", k -> {
            // Walk from one post to the other. If you were telling the truth it wouldn't burn.
            k.box(-5, 0, -11, 5, 0, 11, brick).box(-2, 0, -8, 2, 0, 8, "magma_block|coal_block|magma_block|cinders").box(-2, 1, -7, 2, 1, 7, "fire||");
            for (int side = -1; side <= 1; side += 2) k.box(-1, 1, side * 10, 1, 1, side * 10, polished).col(0, side * 10, 2, 7, "stripped_emberwood_log[axis=y]").set(0, 8, side * 10, "chiseled_wrathstone").box(side * 4, 1, -9, side * 4, 1, 9, wall + "|" + wall + "|").box(side * 7, 1, -5, side * 7, 1, 5, stair + "[facing=" + (side < 0 ? "west" : "east") + "]").box(side * 8, 1, -5, side * 8, 1, 5, brick).box(side * 8, 2, -5, side * 8, 2, 5, stair + "[facing=" + (side < 0 ? "west" : "east") + "]");
            k.loose(0, 5, 9.4, "iron_chain", 0, 0, 90, 1.2, 1.4, 1.2).loose(0, 5, -9.4, "iron_chain", 0, 0, 90, 1.2, 1.4, 1.2);
        });
        add("gevurah_cell_block", k -> {
            room(k, -8, -5, 8, 5, 5, polished, cracked, pillar);
            k.box(-9, 6, -6, 9, 6, 6, slab + "[type=bottom]").box(-8, 6, -5, 8, 6, 5, brick);
            for (int x = -7; x <= 5; x += 4) for (int side = -1; side <= 1; side += 2) {
                k.box(x + 3, 1, side * 2, x + 3, 5, side * 4, brick).box(x, 1, side * 2, x + 2, 4, side * 2, bars).box(x, 5, side * 2, x + 2, 5, side * 2, brick).set(x + 1, 4, side * 5, bars);
                if (k.roll(50 + x + side) < 0.6) k.box(x + 1, 1, side * 2, x + 1, 2, side * 2, "air");
                k.set(x, 1, side * 4, "emberwood_slab[type=bottom]").set(x + 1, 1, side * 4, "emberwood_slab[type=bottom]").show(x + 1.6, 1.06, side * 3, k.roll(60 + x + side) < 0.5 ? "bone" : "bowl", 40, 90, 0, 0.7);
            }
            k.box(-8, 1, 0, -8, 2, 0, "air").col(7, 0, 1, 1, "emberwood_slab[type=top]").show(7, 2.06, 0, "iron_chain", 20, 90, 0, 0.8).bloodChest(7, 1, 1, W, "gevurah_find");
        });
    }

    // ---- Tiferet ----

    private static void tiferet() {
        String brick = "bethel_bricks", stone = "gilt_marble", polished = "polished_bethel_stone", pillar = "bethel_pillar[axis=y]", stair = "bethel_brick_stairs", slab = "bethel_brick_slab", wall = "bethel_brick_wall", wood = "olive_planks", log = "olive_log";
        whole("tiferet_quarry", k -> {
            // Where the angels were cut. Some are half out of the rock, and were left that way.
            for (int y = 0; y >= -9; y--) k.box(-17 - y, y, -14 - y, 17 + y, y, 15 + y, "air");
            for (int y = 0; y >= -9; y -= 3) k.ring(0, 0, 0, 0.5, y, "air");
            for (int step = 0; step < 3; step++) k.box(-17 + step * 4, -step * 3 - 3, -14 + step * 3, 17 - step * 4, -step * 3 - 3, 15 - step * 3, stone).box(-13 + step * 4, -step * 3 - 3, -11 + step * 3, 13 - step * 4, -step * 3 - 3, 12 - step * 3, step == 2 ? stone : "air");
            for (int j = 0; j < 7; j++) {
                int x = -12 + j * 4, z = j % 2 == 0 ? -9 : -7, y = j % 2 == 0 ? -2 : -5;
                k.box(x - 1, y, z - 2, x + 1, y + 4, z, stone);
                // A head, one wing, and hands.
                if (j % 3 != 1) k.set(x, y + 5, z, "chiseled_bethel_stone").set(x - 2, y + 3, z, "polished_bethel_stone").set(x - 2, y + 4, z, stair + "[facing=east]").set(x, y + 2, z + 1, wall);
            }
            k.box(9, -5, 4, 12, -3, 8, stone).box(9, -2, 4, 12, -2, 6, polished).col(14, 10, 1, 9, log + "[axis=y]").box(7, 9, 10, 14, 9, 10, log + "[axis=x]").col(7, 10, -2, 8, "iron_chain[axis=y]").box(6, -4, 9, 8, -3, 11, stone);
            k.show(10, -1.9, 7, "iron_pickaxe", 20, 90, 0, 1).show(-9, 1.06, 13, "iron_pickaxe", 80, 90, 0, 1).set(-12, 1, 13, "barrel[facing=up]").set(-13, 1, 13, "barrel[facing=east]");
            for (int y = 0; y < 9; y++) k.set(-6 + y, -8 + y, 9, stair + "[facing=east]").set(-6 + y, -8 + y, 10, stair + "[facing=east]").box(-6 + y, -7 + y, 9, -6 + y, -4 + y, 10, "air");
        });
        whole("tiferet_cairn", k -> {
            // The stone he'd slept on, stood on its end and oiled, and the heap they ate on, with twelve stones round the two of them.
            k.disc(0, 0, 5, 0, polished + "|" + polished + "|" + stone).disc(-3, 0, 2.6, 1, polished);
            double[] wide = {2.4, 2.3, 2.2, 2.2, 2.1, 2, 2, 1.8, 1.8, 1.6, 1.5, 1.2, 0.8};
            for (int y = 0; y < wide.length; y++) k.ball(-3 + y * 0.09, 2 + y, -y * 0.05, wide[y], 0.7, wide[y] * 0.75, stone + "|" + stone + "|gilt_marble");
            // Oil, run down every side of it from the top.
            for (int n = 0; n < 14; n++) {
                double a = n * 2.4, length = 1.4 + n * 5 % 7 * 0.7, top = 13.2 - n % 4 * 0.6;
                k.loose(-2.1 + Math.cos(a) * 1.75, top - length / 2, 0.1 + Math.sin(a) * 1.35, "honey_block", (int) Math.toDegrees(-a), 0, 0, 0.5, length, 0.4);
            }
            k.ball(6, 0, 1, 5.4, 5.2, 4.8, "gilt_marble|bethel_stone|bethel_stone|cobblestone|andesite").ball(3.4, 0, 4.2, 2, 1.8, 2, "bethel_stone|cobblestone").ball(9.6, 0, -2.6, 2.2, 2, 2, "bethel_stone|andesite");
            for (int n = 0; n < 12; n++) {
                double a = n * Math.PI / 6 + 0.26;
                int x = (int) Math.round(1 + Math.cos(a) * 13), z = (int) Math.round(Math.sin(a) * 13);
                k.col(x, z, 1, 2 + n * 7 % 3, stone).loose(x + 0.3, 1.3, z - 0.3, stone, n * 40, 10, 6, 0.9, 1.4, 0.9);
            }
            k.set(1, 1, 8, "campfire[lit=false]").set(-1, 1, 9, log + "[axis=z]").set(3, 1, 9, log + "[axis=z]").set(1, 1, 10, log + "[axis=x]").strew(14, 0.1, "short_grass|short_grass|poppy");
        });
        whole("tiferet_covered_well", k -> {
            // It took all of them together to move the stone. He did it by himself when he saw who was waiting.
            k.disc(0, 0, 6, 0, polished + "|" + brick);
            for (int y = -5; y <= 1; y++) k.ring(0, 0, 2, 3.2, y, brick).disc(0, 0, 1.9, y, y < 0 ? "water" : "air");
            k.disc(0, 0, 3.4, -6, brick);
            for (int j = 0; j < 2; j++) k.disc(2.6, 0.6, 2.8, 2 + j, "bethel_stone|bethel_stone|gilt_marble");
            k.box(-7, 1, -3, -6, 1, 3, brick).box(-7, 1, -2, -6, 1, 2, "water_cauldron[level=3]").set(5, 1, 5, "decorated_pot[facing=west]").set(4, 1, 6, "decorated_pot[facing=north]").strew(10, 0.12, "short_grass|short_grass|dandelion");
        });
        add("tiferet_bell_tower", k -> {
            for (int y = 0; y <= 22; y++) k.box(-3, y, -3, 3, y, 3, y % 7 == 6 ? polished : brick);
            k.box(-2, 1, -2, 2, 21, 2, "air").box(-4, 0, -4, 4, 1, 4, polished).box(-2, 1, -2, 2, 1, 2, "air").box(-1, 1, 3, 1, 3, 4, "air").box(-1, 4, 4, 1, 4, 4, "chiseled_bethel_stone").box(-4, 16, -4, 4, 16, 4, slab + "[type=top]").box(-2, 16, -2, 2, 16, 2, wood).set(-2, 16, -2, "air");
            for (int side = -1; side <= 1; side += 2) k.box(side * 3, 17, -1, side * 3, 20, 1, "air").box(-1, 17, side * 3, 1, 20, side * 3, "air").box(side * 3, 8, 0, side * 3, 10, 0, "yellow_stained_glass_pane").box(0, 8, side * 3, 0, 10, side * 3, "yellow_stained_glass_pane");
            for (int y = 1; y <= 16; y++) k.set(-2, y, -2, "ladder[facing=south]");
            k.box(-2, 22, 0, 2, 22, 0, log + "[axis=x]").set(0, 21, 0, "bell[attachment=ceiling,facing=east]");
            for (int j = 0; j < 5; j++) k.box(-4 + j, 23 + j * 2, -4 + j, 4 - j, 24 + j * 2, 4 - j, "gilded_tiles").box(-3 + j, 23 + j * 2, -3 + j, 3 - j, 23 + j * 2, 3 - j, j < 3 ? "air" : "gilded_tiles");
            k.set(0, 33, 0, "gold_block").set(0, 34, 0, "lightning_rod[facing=up]").barrel(2, 1, -2);
        });
        add("tiferet_hunters_lodge", k -> {
            // Esau's sort of place: everything in it was shot.
            room(k, -6, -5, 6, 5, 4, polished, wood, log + "[axis=y]");
            k.box(-6, 1, -5, 6, 1, 5, brick).box(-5, 1, -4, 5, 1, 4, "air");
            roof(k, -6, -5, 6, 5, 5, "olive_stairs", "olive_slab", wood);
            k.box(0, 1, 5, 0, 2, 5, "air").box(-4, 2, 5, -3, 3, 5, "yellow_stained_glass_pane").box(3, 2, 5, 4, 3, 5, "yellow_stained_glass_pane").box(-1, 1, -5, 1, 10, -6, brick).set(0, 1, -5, "campfire[lit=false]").set(0, 2, -5, "air").set(-1, 1, -4, slab).set(1, 1, -4, slab)
                    .box(-3, 1, -1, -1, 1, 0, "brown_carpet").set(-5, 1, -4, "red_bed[part=head,facing=north]").set(-5, 1, -3, "red_bed[part=foot,facing=north]").set(5, 1, 0, "olive_slab[type=top]").set(5, 1, 1, "olive_slab[type=top]").set(4, 1, 1, "olive_stairs[facing=west]").show(5, 2.06, 0.5, "bowl", 0, 90, 0, 0.7)
                    .show(-2.5, 3.6, -4.4, "bow", 0, 0, 0, 1.1).show(2.6, 3.4, -4.4, "crossbow", 0, 0, 0, 1).loose(0, 4.4, -4.3, "bone_block", 0, 0, 30, 0.12, 0.9, 0.12).loose(0, 4.4, -4.3, "bone_block", 0, 0, -30, 0.12, 0.9, 0.12).col(8, -2, 1, 3, "olive_fence").col(8, 2, 1, 3, "olive_fence").box(8, 4, -2, 8, 4, 2, "olive_fence").show(8, 3.3, -0.8, "leather", 90, 0, 0, 1).show(8, 3.3, 0.8, "rabbit_hide", 90, 0, 0, 1).chest(5, 1, -4, S);
        });
    }

    // ---- Netzach ----

    private static void netzach() {
        String brick = "travertine_bricks", polished = "polished_travertine", pillar = "travertine_pillar[axis=y]", stair = "travertine_brick_stairs", slab = "travertine_brick_slab", wall = "travertine_brick_wall", wood = "laurelwood_planks", log = "laurelwood_log", plate = "waxed_oxidized_cut_copper";
        whole("netzach_vineyard", k -> {
            // Rows of it, all dead and none of it fallen down.
            for (int x = -15; x <= 15; x += 5) {
                int half = (int) Math.sqrt(17 * 17 - x * x);
                for (int z = -half; z <= half; z++) {
                    k.set(x, 0, z, "coarse_dirt|rooted_dirt|podzol").set(x + 1, 0, z, "coarse_dirt|dry_moss");
                    boolean post = Math.floorMod(z, 4) == 0;
                    if (post) k.col(x, z, 1, 3, "laurelwood_fence");
                    k.set(x, 3, z, post ? "laurelwood_fence" : "laurelwood_fence||laurelwood_fence");
                    if (!post && k.roll(x * 41 + z) < 0.75) k.set(x, 2, z, "bramble_hedge|dead_vine|dead_vine");
                    if (!post && k.roll(x * 43 + z) < 0.4) k.set(x, 1, z, "dead_vine");
                }
            }
            k.set(3, 1, 9, "wine_press").show(3, 1.06, 5, "shears", 30, 90, 0, 0.8).box(-3, 1, -8, -2, 1, -7, "barrel[facing=up]").set(-2, 1, -7, "air");
        });
        whole("netzach_great_press", k -> {
            // They trod it out here by the hundred. The vats under the floor are deep enough to drown in.
            k.box(-15, 0, -15, 15, 0, 15, brick + "|" + polished + "|" + brick);
            for (int x = -15; x <= 15; x += 6) for (int side = -1; side <= 1; side += 2) k.col(x, side * 15, 1, 6, pillar).col(side * 15, x, 1, 6, pillar);
            for (int side = -1; side <= 1; side += 2) k.box(-15, 7, side * 15, 15, 7, side * 15, brick).box(side * 15, 7, -15, side * 15, 7, 15, brick).box(-16, 8, side * 15 - 1, 16, 8, side * 15 + 1, slab).box(side * 15 - 1, 8, -16, side * 15 + 1, 8, 16, slab);
            // The treading floor: a shallow basin, stained, with spouts through its lip.
            k.box(-9, 1, -12, 9, 2, 0, brick).box(-8, 2, -11, 8, 2, -1, "air").box(-8, 1, -11, 8, 1, -1, "purple_terracotta|red_terracotta|purple_terracotta|brown_terracotta").box(-2, 1, 1, 2, 1, 1, stair + "[facing=north]").box(-1, 2, 0, 1, 2, 0, "air");
            // The great beam and its screw, over the middle.
            k.col(-6, -6, 2, 11, log + "[axis=y]").col(6, -6, 2, 11, log + "[axis=y]").box(-8, 11, -7, 8, 12, -5, log + "[axis=x]").col(0, -6, 4, 10, "stripped_laurelwood_log[axis=y]").disc(0, -6, 2.6, 3, wood).box(-4, 7, -6, 4, 7, -6, "laurelwood_fence").box(0, 7, -10, 0, 7, -2, "laurelwood_fence");
            // Four vats below, open at floor level.
            int[][] vats = {{-9, 7}, {-3, 7}, {3, 7}, {9, 7}};
            for (int n = 0; n < 4; n++) {
                for (int y = -4; y <= 1; y++) k.ring(vats[n][0], vats[n][1], 1.6, 2.6, y, y == 1 ? polished : brick).disc(vats[n][0], vats[n][1], 1.6, y, "air");
                k.disc(vats[n][0], vats[n][1], 2.5, -5, brick).disc(vats[n][0], vats[n][1], 1.6, -4, n == 2 ? "purple_concrete_powder" : "purple_terracotta|brown_terracotta").box(vats[n][0], 1, 1, vats[n][0], 1, 4, "travertine_wall|");
            }
            k.show(-3, -2.9, 7, "skeleton_skull", 40, 0, 0, 0.9).set(-12, 1, -4, "wine_press").set(-12, 1, -2, "wine_vat").set(-12, 1, 0, "wine_vat").set(12, 1, -4, "barrel[facing=west]").set(12, 1, -3, "barrel[facing=west]").set(12, 2, -4, "barrel[facing=west]").set(12, 1, -8, "decorated_pot[facing=west]").set(12, 1, -9, "decorated_pot[facing=west]").chest(12, 1, 0, W, "netzach_glasshouse").strew(20, 0.02, "dead_rose");
        });
        add("netzach_feast_hall", k -> {
            // Laid for forty. Nobody has sat down, and nobody has cleared it.
            k.box(-8, 0, -14, 8, 0, 14, polished + "|" + brick + "|" + polished);
            for (int z = -14; z <= 14; z += 4) for (int side = -1; side <= 1; side += 2) k.col(side * 8, z, 1, 7, pillar).box(side * 9, 8, z, side * 7, 8, z, brick).set(side * 8, 1, z, "chiseled_travertine");
            for (int side = -1; side <= 1; side += 2) k.box(side * 8, 8, -14, side * 8, 9, 14, brick);
            k.box(-8, 1, -14, 8, 9, -14, brick).box(-3, 1, -13, 3, 1, -12, polished);
            for (int z = -14; z <= 14; z++) for (int x = -8; x <= 8; x++) if (Math.floorMod(z, 4) == 2 || AbyssMap.noise(k.hash() + 79, x / 4.0, z / 4.0) < 0.4) k.set(x, 10 + (8 - Math.abs(x)) / 3, z, Math.floorMod(z, 4) == 2 ? log + "[axis=x]" : "laurelwood_slab");
            for (int side = -1; side <= 1; side += 2) {
                k.box(side * 3, 1, -9, side * 3, 1, 10, "laurelwood_slab[type=top]").box(side * 5, 1, -9, side * 5, 1, 10, "laurelwood_stairs[facing=" + (side < 0 ? "west" : "east") + "]");
                for (int z = -8; z <= 9; z += 2) k.show(side * 3.2, 2.06, z, z % 4 == 0 ? "bowl" : "glass_bottle", z * 31, 90, 0, 0.55).show(side * 2.8, 2.06, z + 0.8, z % 3 == 0 ? "poisonous_potato" : "bone", z * 47, 90, 0, 0.5);
                k.set(side * 3, 2, 0, "green_candle[candles=3]").set(side * 3, 2, 6, "green_candle[candles=1]").set(side * 6, 1, -11, "decorated_pot[facing=south]");
            }
            k.box(-1, 2, -13, 1, 2, -13, "laurelwood_stairs[facing=north]").strew(18, 0.03, "dead_rose|briar").chest(6, 1, -13, S, "netzach_find");
        });
        add("netzach_triumphal_arch", k -> {
            // It says who won. That part has been cut out.
            k.box(-11, 0, -5, 11, 0, 5, polished).box(-10, 1, -3, 10, 16, 3, brick).box(-3, 1, -3, 3, 8, 3, "air").box(-2, 9, -3, 2, 9, 3, "air").box(-1, 10, -3, 1, 10, 3, "air").box(-8, 1, -3, -6, 5, 3, "air").box(6, 1, -3, 8, 5, 3, "air").set(-7, 6, 0, "");
            for (int z = -4; z <= 4; z += 8) {
                for (int x : new int[] {-10, -5, 5, 10}) k.set(x, 1, z, "chiseled_travertine").col(x, z, 2, 10, pillar).set(x, 11, z, "chiseled_travertine");
                k.box(-11, 12, z, 11, 12, z, slab + "[type=bottom]");
                k.box(-7, 14, z < 0 ? -3 : 3, 7, 15, z < 0 ? -3 : 3, "smooth_sandstone").box(-3, 14, z < 0 ? -3 : 3, 2, 15, z < 0 ? -3 : 3, "travertine");
                for (int side = -1; side <= 1; side += 2) k.loose(side * 7.5, 8.6, z < 0 ? -3.55 : 3.55, plate, 0, 0, 0, 1.4, 1.4, 0.12).show(side * 7.5, 8.6, z < 0 ? -3.7 : 3.7, "shield", z < 0 ? 180 : 0, 0, 0, 1.2);
            }
            k.box(-11, 17, -4, 11, 17, 4, slab + "[type=bottom]").box(-3, 17, -1, 3, 18, 1, brick);
            // What stood on top: four horses of green copper, or the legs of them.
            for (int x = -4; x <= 4; x += 3) k.box(x, 19, -2, x, 19, -2, "waxed_oxidized_copper_bars").set(x, 19, 1, "waxed_oxidized_copper_bars").box(x, 20, -2, x, 21, 1, x == 2 ? "air" : plate).box(x, 21, 2, x, 23, 2, x == 2 ? "air" : plate).set(x, 23, 3, x == 2 ? "air" : plate);
            for (int side = -1; side <= 1; side += 2) for (int z = -9; z <= 9; z += 18) k.col(side * 7, z, 1, 5, log + "[axis=y]").box(side * 7 - 1, 4, z, side * 7 + 1, 4, z, "laurelwood_fence").stand(side * 7, 2.6, z + (z < 0 ? -0.55 : 0.55), z < 0 ? 180 : 0, false, "minecraft:copper_helmet", "minecraft:copper_chestplate");
        });
        whole("netzach_stone_tents", k -> {
            // An army slept here, once, and went on doing it.
            int[][] at = {{-9, -8}, {0, -10}, {9, -8}, {-11, 3}, {11, 3}, {0, 9}};
            for (int n = 0; n < at.length; n++) {
                int cx = at[n][0], cz = at[n][1], big = n == 1 ? 4 : 3;
                for (int j = 0; j <= big; j++) k.box(cx - big + j, 1 + j, cz - big, cx - big + j, 1 + j, cz + big, "smooth_sandstone|travertine|smooth_sandstone").box(cx + big - j, 1 + j, cz - big, cx + big - j, 1 + j, cz + big, "smooth_sandstone|travertine|smooth_sandstone");
                for (int j = 0; j < big; j++) k.box(cx - big + j + 1, 1 + j, cz - big, cx + big - j - 1, 1 + j, cz - big, "travertine");
                k.set(cx, big + 2, cz + big, "waxed_oxidized_lightning_rod[facing=up]").set(cx - 1, 1, cz - big + 2, "ash_cast[half=lower,facing=south]");
                if (n % 2 == 0) k.set(cx - 1, 1, cz - big + 2, slab).set(cx + 1, 1, cz - big + 2, slab).set(cx - 1, 1, cz - big + 1, slab);
            }
            k.disc(0, 0, 2.6, 0, polished).set(0, 1, 0, "campfire[lit=false]").set(0, 0, 0, "travertine").chest(0, 1, -12, S);
        });
    }

    // ---- Yesod ----

    private static void yesod() {
        String brick = "violet_bricks", stone = "polished_violet_rock", wall = "violet_brick_wall", stair = "violet_brick_stairs", slab = "violet_brick_slab", white = "whitewash", log = "birch_log", wood = "birch_planks";
        add("yesod_shepherds_fold", k -> {
            // A wall against the wind and a hut against the rest of it.
            k.disc(0, 0, 12, 0, "grass_block|grass_block|coarse_dirt").ring(-3, 0, 7.4, 8.4, 1, "cobblestone").ring(-3, 0, 7.4, 8.4, 2, "cobblestone_wall|cobblestone_wall|air").box(-4, 1, 7, -2, 2, 9, "air").set(-4, 1, 8, "birch_fence_gate[facing=south,open=true]").set(-3, 1, 8, "birch_fence_gate[facing=south,open=true]");
            room(k, 6, -4, 12, 2, 4, stone, white, log + "[axis=y]");
            roof(k, 6, -4, 12, 2, 5, stair, slab, white);
            k.box(9, 1, 2, 9, 2, 2, "air").set(6, 2, -1, "white_stained_glass_pane").set(11, 1, -3, "white_bed[part=head,facing=north]").set(11, 1, -2, "white_bed[part=foot,facing=north]").set(7, 1, -3, "furnace[facing=south]").set(7, 1, -2, "crafting_table").set(-6, 1, -3, "hay_block").set(-5, 1, -3, "hay_block").set(-3, 1, 2, "water_cauldron[level=3]").show(8, 1.6, 1.35, "stick", 0, 0, 20, 1.4).mob(-4, 1, 0, "minecraft:sheep").mob(-1, 1, 3, "minecraft:sheep").mob(-6, 1, 2, "minecraft:sheep").chest(11, 1, 1, W);
        });
        whole("yesod_bell_buoy", k -> {
            // It rings when the tide's coming. By then you'd have noticed.
            k.disc(0, 0, 6, 0, "gravel|violet_silt|" + stone).disc(0, 0, 4.4, 1, "waxed_weathered_cut_copper").ring(0, 0, 3.6, 4.6, 2, "waxed_weathered_copper");
            for (int j = 0; j < 4; j++) {
                double a = j * Math.PI / 2 + Math.PI / 4;
                k.bar(Math.cos(a) * 3.6, 2, Math.sin(a) * 3.6, Math.cos(a) * 1.4, 15, Math.sin(a) * 1.4, 0, "waxed_weathered_copper|waxed_oxidized_copper");
                for (int y = 5; y <= 12; y += 7) {
                    double r = 3.6 - (y - 2) * 0.17;
                    k.bar(Math.cos(a) * r, y, Math.sin(a) * r, Math.cos(a + Math.PI / 2) * r, y, Math.sin(a + Math.PI / 2) * r, 0, "waxed_weathered_cut_copper");
                }
            }
            k.disc(0, 0, 2.2, 15, "waxed_weathered_cut_copper").set(0, 14, 0, "iron_chain[axis=y]").set(0, 13, 0, "iron_chain[axis=y]").ball(0, 10, 0, 1.6, 2.4, 1.6, "gold_block").box(-1, 7, -1, 1, 8, 1, "air").set(0, 8, 0, "iron_block").set(0, 16, 0, "lantern").strew(6, 0.15, "sea_pickle[pickles=2,waterlogged=false]|dead_tube_coral_fan[waterlogged=false]");
        });
    }
}
