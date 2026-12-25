package darktorch.abyss;

import darktorch.abyss.HodMap.Section;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

/**
 * What stands in Hod's big rooms. A room of two storeys has ten clear blocks every way from its middle and eleven up; a great hall has
 * twenty-five and at least forty-eight. The sealed rooms of two storeys are left to whatever waits in them.
 */
final class HodHalls {
    private HodHalls() {}

    /** How far from a great hall's middle one of these reaches. Past it are the hall's own cases of books. */
    static final int REACH = 25;

    private static final Map<String, Consumer<Kit>> BUILD = new LinkedHashMap<>();
    private static final Map<Section, List<String>> ROOMS = Map.of(
            Section.STACKS, List.of("genizah", "catalogue", "bell_loft"),
            Section.LETTERS, List.of("tube_station", "genizah", "surgery"),
            Section.ACCOUNTS, List.of("strong_room", "great_abacus"),
            Section.SCROLLS, List.of("scroll_snail", "bell_loft", "surgery"),
            Section.BURNT, List.of("fallen_lamp"),
            Section.SEALED, List.of());

    /** What a room of two storeys has in it, or null for tables or shelves: three in five have something. */
    static @Nullable String room(Section section, HodMap.Room r) {
        List<String> all = ROOMS.get(section);
        return all.isEmpty() || HodMap.pick(r.hash(), 9, 5) < 2 ? null : all.get(HodMap.pick(r.hash(), 8, all.size()));
    }

    /** What a great hall has in it, or null for what they all have. */
    static @Nullable String hall(Section section, HodMap.Room r) {
        // The lowest halls are cut short by the bottom of the building.
        if (r.bottom() - r.top() < 7) return null;
        int n = HodMap.pick(r.hash(), 71, 100);
        return switch (section) {
            case STACKS -> n < 10 ? "your_book" : null;
            case LETTERS -> n < 40 ? "sorting_engine" : null;
            case ACCOUNTS -> n < 40 ? "hall_of_law" : null;
            case SCROLLS -> n < 40 ? "model_of_the_abyss" : null;
            case BURNT -> n < 60 ? "seat_of_the_fire" : null;
            case SEALED -> n < 60 ? "sealed_stack" : null;
        };
    }

    static java.util.Set<String> names() {
        return BUILD.keySet();
    }

    /** Whether one can be made at all. */
    static @Nullable String wrong(String name, AbyssMap.Island any) {
        try {
            BUILD.get(name).accept(new Kit(new AbyssSites.Site(null, any)));
            return null;
        } catch (RuntimeException e) {
            return name + ": " + e.getMessage();
        }
    }

    private static AbyssSites.Site site(AbyssGenerator.@Nullable Builder b, double x, int floor, double z, long hash) {
        return new AbyssSites.Site(b, new AbyssMap.Island(AbyssMap.HOD, x, floor, z, 9, 9, AbyssMap.Kind.FIND, false, hash, null, AbyssMap.Form.PLAIN, 0));
    }

    /** How many quarter turns one has been given. */
    static int turn(long hash, double x, double z) {
        return site(null, x, 0, z, hash).turn;
    }

    static void build(AbyssGenerator.Builder b, String name, double x, int floor, double z, long hash) {
        Kit k = new Kit(site(b, x, floor, z, hash));
        BUILD.get(name).accept(k);
        k.placed();
    }

    // ---- What they're made of ----

    private static final String WOOD = "hallwood_planks", SLAB = "hallwood_slab[type=top]", FENCE = "hallwood_fence", POST = "hallwood_post[axis=y]", BRASS = "hall_brass[axis=y]", RAIL = "hall_brass_rail",
            BOOKS = "archive_shelf|archive_shelf|archive_shelf_worn|archive_shelf_empty", OLD = "archive_shelf_worn|archive_shelf_empty", DRAWERS = "card_drawers", ROLLS = "scroll_niches", PAPER = "loose_paper", LAMP = "hall_lamp",
            DESK_LAMP = "reading_lamp[lit=true]", CHAR = "charred_hallwood", BURNT = "charred_shelf", LEAD = "lead_sheet", CHAIN = "iron_chain[axis=y]";

    private static String stair(String facing) {
        return "hallwood_stairs[facing=" + facing + "]";
    }

    /** Which way a block at a place round the middle has to face to have its back to the outside. */
    private static String out(double x, double z) {
        return Math.abs(x) > Math.abs(z) ? x > 0 ? "east" : "west" : z > 0 ? "south" : "north";
    }

    private static double unit(Kit k, int a, int b) {
        return AbyssMap.unit(k.hash(), 900 + a * 64 + b);
    }

    /** The big lamp that hangs in the middle of a room of two storeys, taken down. */
    private static Kit dark(Kit k) {
        return k.box(-1, 5, -1, 1, 11, 1, "air");
    }

    static {
        BUILD.put("genizah", HodHalls::genizah);
        BUILD.put("catalogue", HodHalls::catalogue);
        BUILD.put("bell_loft", HodHalls::bells);
        BUILD.put("tube_station", HodHalls::tubes);
        BUILD.put("surgery", HodHalls::surgery);
        BUILD.put("strong_room", HodHalls::strongRoom);
        BUILD.put("great_abacus", HodHalls::abacus);
        BUILD.put("scroll_snail", HodHalls::snail);
        BUILD.put("fallen_lamp", HodHalls::fallenLamp);
        BUILD.put("your_book", HodHalls::yourBook);
        BUILD.put("sorting_engine", HodHalls::sortingEngine);
        BUILD.put("hall_of_law", HodHalls::law);
        BUILD.put("model_of_the_abyss", HodHalls::model);
        BUILD.put("seat_of_the_fire", HodHalls::fire);
        BUILD.put("sealed_stack", HodHalls::sealedStack);
    }

    // ---- Rooms of two storeys ----

    /** Nothing written may be thrown away here, so what's worn out is laid in a heap, and a way kept through it. */
    private static void genizah(Kit k) {
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = Math.max(Math.abs(x), Math.abs(z)), way = Math.min(Math.abs(x + 2 * Math.sin(z * 0.5)), d < 3.5 ? 0 : 9);
            if (way < 1.6 || d > 9.4 && unit(k, x + 20, z + 20) < 0.5) continue;
            double high = Math.min(way - 1, 11 - d) * 0.9 + 3 * AbyssMap.noise(k.hash(), x / 3.0, z / 3.0) - 0.6;
            for (int y = 1; y <= Math.min(5, high); y++) k.set(x, y, z, "archive_shelf_worn|archive_shelf_worn|archive_shelf_empty|pigeonholes|brown_wool");
            if (high >= 1 && unit(k, x + 20, z + 45) < 0.5) k.set(x, Math.min(5, (int) high) + 1, z, PAPER);
        }
        k.box(-1, 1, -1, 1, 1, 1, "brown_carpet").set(0, 1, 0, "candle[candles=4,lit=true]").chest(2, 1, 0, Direction.WEST, "hod_genizah");
    }

    /** A drawer for every book there is, in two rings, and a desk where nobody answers. */
    private static void catalogue(Kit k) {
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = AbyssMap.hypot(x, z);
            boolean gap = Math.abs(x) <= 1 || Math.abs(z) <= 1, inner = Math.abs(Math.abs(x) - Math.abs(z)) <= 1;
            if (d > 8.4 && d <= 9.6 && !gap) k.col(x, z, 1, 5, DRAWERS).set(x, 6, z, WOOD);
            else if (d > 8.4 && d <= 9.6) k.set(x, 5, z, WOOD).set(x, 6, z, WOOD);
            else if (d > 4.6 && d <= 5.7 && !inner) k.col(x, z, 1, 3, DRAWERS).set(x, 4, z, "hallwood_slab");
            else if (d > 6.4 && d <= 7.4 && Math.floorMod(x * 3 + z * 5, 17) == 0) k.set(x, 1, z, stair(out(-x, -z)));
        }
        for (int a = -1; a <= 1; a++) k.set(a, 1, -2, WOOD).set(a, 1, 2, WOOD).set(-2, 1, a, WOOD).set(2, 1, a, a == 0 ? "air" : WOOD);
        k.set(-2, 2, 0, DESK_LAMP).set(0, 2, 2, "bell[attachment=floor]").set(0, 2, -2, PAPER).set(0, 1, 0, stair("west"));
        k.set(8, 1, 3, "ladder[facing=west]").set(8, 2, 3, "ladder[facing=west]").set(8, 3, 3, "ladder[facing=west]").set(8, 4, 3, "ladder[facing=west]");
    }

    /** One great bell in a frame, and four small ones that can be rung. */
    private static void bells(Kit k) {
        dark(k);
        for (int side = -1; side <= 1; side += 2) for (int end = -1; end <= 1; end += 2) {
            k.col(side * 6, end * 5, 1, 9, POST).bar(side * 6, 6, end * 5, side * 3, 9, end * 5, 0.5, WOOD).set(side * 6, 1, end * 4, stair(end > 0 ? "south" : "north")).set(side * 6, 1, end * 6, stair(end > 0 ? "north" : "south"));
            k.set(side * 6, 8, end * 2, "bell[attachment=ceiling]").col(side * 6, end * 2, 3, 7, CHAIN);
        }
        for (int side = -1; side <= 1; side += 2) k.box(-7, 10, side * 5, 7, 10, side * 5, "hallwood_post[axis=x]").box(side * 6, 9, -5, side * 6, 9, 5, "hallwood_post[axis=z]");
        k.box(0, 10, -5, 0, 10, 5, "hallwood_post[axis=z]").set(0, 9, 0, "iron_block");
        // The bell: narrow at the crown, straight, and flared at the lip.
        double[] wide = {3.9, 3.3, 3, 2.9, 2.6, 1.7};
        for (int n = 0; n < wide.length; n++) k.ring(0, 0, n == wide.length - 1 ? 0 : wide[n] - 1.1, wide[n], 3 + n, n == 0 || n == 4 ? "gold_block" : "waxed_copper_block");
        k.col(0, 0, 3, 7, CHAIN).set(0, 2, 0, "iron_block").col(3, 1, 1, 2, "air");
        k.ring(0, 0, 4.4, 5.2, 0, WOOD).col(0, 4, 1, 1, "red_carpet").col(0, -4, 1, 1, "red_carpet");
    }

    /** Where every tube in the wing comes in, with a counter round it. */
    private static void tubes(Kit k) {
        dark(k);
        for (int n = 0; n < 12; n++) {
            double a = n * Math.PI / 6;
            int x = (int) Math.round(Math.cos(a) * 2.6), z = (int) Math.round(Math.sin(a) * 2.6), high = 8 + n % 3;
            k.col(x, z, 1, high, BRASS);
            boolean wide = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a));
            // Out over the room to the gallery, and up into the ceiling at the end.
            int ex = wide ? x > 0 ? 11 : -11 : x, ez = wide ? z : z > 0 ? 11 : -11;
            k.box(Math.min(x, ex), high, Math.min(z, ez), Math.max(x, ex), high, Math.max(z, ez), "hall_brass[axis=" + (wide ? "x" : "z") + "]");
        }
        k.disc(0, 0, 1.6, 1, "pigeonholes").disc(0, 0, 1.6, 2, "pigeonholes").disc(0, 0, 1.6, 3, "pigeonholes").disc(0, 0, 1.6, 4, WOOD).set(0, 5, 0, LAMP);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double d = Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.72);
            if (d < 6 || d >= 7 || Math.abs(x) <= 1) continue;
            k.set(x, 1, z, unit(k, x + 10, z + 10) < 0.3 ? DRAWERS : WOOD);
            double what = unit(k, x + 30, z + 10);
            if (what < 0.5) k.set(x, 2, z, what < 0.1 ? DESK_LAMP : what < 0.3 ? PAPER : "brown_carpet");
        }
        k.set(-4, 1, 4, "white_wool").set(4, 1, 3, "white_wool").set(4, 1, 4, "light_gray_wool").set(4, 2, 4, "white_wool").set(-5, 1, -2, stair("east")).set(5, 1, 0, stair("west"));
    }

    /** Rows of standing room, one over another, round a table. Whatever was taught here was taught on somebody. */
    private static void surgery(Kit k) {
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d < 4 || d > 10.4) continue;
            boolean aisle = z > 0 && Math.abs(x) <= 1;
            int row = (int) ((d - 4) / 1.6), high = Math.min(row, 3) + 1;
            if (aisle) continue;
            k.col(x, z, 1, high, high == 1 ? "hall_wainscot" : WOOD);
            if (d - 4 - row * 1.6 < 0.85) k.set(x, high + 1, z, row == 0 ? RAIL : FENCE);
        }
        // The way up is behind the last row, off the aisle.
        for (int n = 0; n < 4; n++) k.box(2, n + 1, 10 - n, 2, 6, 10 - n, "air").set(2, n + 1, 10 - n, stair("north"));
        k.disc(0, 0, 3.6, 0, "polished_andesite").box(-1, 1, 0, 1, 1, 0, "smooth_quartz_slab[type=top]").set(-1, 2, 0, "white_carpet").set(0, 2, 0, "red_carpet").set(1, 2, 0, "white_carpet").ring(0, 0, 1.8, 2.5, 1, "|||" + PAPER);
        k.set(-2, 1, -2, "cauldron").set(2, 1, -2, DRAWERS).set(2, 2, -2, "candle[candles=3,lit=true]");
    }

    /** A lead box with one door, and the door wants a slip. What's in it is the ore somebody thought worth keeping from everyone. */
    private static void strongRoom(Kit k) {
        String wall = "vault_lead[leaf=false]", leaf = "vault_lead[leaf=true]";
        k.box(-5, 0, -5, 5, 0, 5, wall).box(-5, 1, -5, 5, 6, 5, wall).box(-4, 1, -4, 4, 5, 4, "air");
        for (int a = -4; a <= 4; a += 2) for (int side = -1; side <= 1; side += 2) if (a != 0) k.col(a, side * 5, 1, 6, leaf).col(side * 5, a, 1, 6, leaf);
        // Bands of copper round the outside, and a way worn to the door.
        for (int a = -6; a <= 6; a++) for (int side = -1; side <= 1; side += 2) for (int y = 1; y <= 6; y += 5) {
            if (y > 1 || side < 0 || Math.abs(a) > 1) k.set(a, y, side * 6, "waxed_cut_copper");
            k.set(side * 6, y, a, "waxed_cut_copper");
        }
        k.box(-1, 1, 5, 1, 4, 5, "vault_door[slot=false]").set(0, 2, 5, "vault_door[slot=true]").col(-2, 6, 2, 5, "waxed_cut_copper").col(2, 6, 2, 5, "waxed_cut_copper").box(-2, 5, 6, 2, 5, 6, "waxed_cut_copper").box(-1, 0, 6, 1, 0, 9, "red_wool");
        k.set(3, 1, 8, WOOD).set(3, 2, 8, DESK_LAMP).sign(4, 1, 8, "oak_sign[rotation=0]", "vault", 3);
        k.box(-4, 1, -4, 4, 1, -4, "raw_gold_block|gold_block|raw_iron_block|raw_copper_block|" + DRAWERS).box(-4, 2, -4, 4, 2, -4, "gold_ore|iron_ore|lapis_ore|" + DRAWERS + "|" + DRAWERS + "|air").box(-4, 1, -3, -4, 3, 3, DRAWERS).box(4, 1, -3, 4, 3, 3, DRAWERS);
        k.box(-4, 1, 3, -3, 1, 4, "gold_ore|diamond_ore|raw_gold_block").set(-4, 2, 4, "gold_ore").box(3, 1, 3, 4, 1, 4, "emerald_ore|lapis_ore|raw_iron_block").set(4, 2, 4, "diamond_ore");
        k.set(0, 5, 0, LAMP).box(-1, 1, 0, 1, 1, 0, SLAB).set(0, 2, 0, PAPER).set(-1, 2, 0, "candle[candles=1]").chest(0, 1, -3, Direction.SOUTH, "hod_hall").chest(-1, 1, -3, Direction.SOUTH, "hod_room");
    }

    /** For sums too large for a desk. Its beads are as they were left. */
    private static void abacus(Kit k) {
        dark(k);
        for (int side = -1; side <= 1; side += 2) k.box(side * 9, 1, -1, side * 9, 10, 1, "hallwood_post[axis=y]").box(side * 9, 1, -2, side * 9, 1, 2, WOOD);
        k.box(-9, 10, 0, 9, 10, 0, "hallwood_post[axis=x]").box(-9, 11, -1, 9, 11, 1, WOOD);
        String[] beads = {"red_terracotta", "white_terracotta", "black_terracotta", "yellow_terracotta"};
        for (int row = 0; row < 4; row++) {
            int y = 3 + row * 2, gap = 2 + (int) (unit(k, row, 0) * 7);
            k.box(-8, y, 0, 8, y, 0, "hall_brass[axis=x]");
            for (int n = 0; n < 9; n++) {
                int x = -8 + n + (n >= gap ? 8 : 0);
                k.ring(x, 0, 0, 0.5, y, beads[row]).set(x, y, 1, beads[row]).set(x, y, -1, beads[row]);
            }
        }
        for (int x = -7; x <= 7; x += 7) k.set(x, 1, 5, DRAWERS).set(x + 1, 1, 5, SLAB).set(x + 1, 2, 5, PAPER).set(x + 1, 1, 6, stair("south")).set(x, 2, 5, DESK_LAMP);
        for (int x = -6; x <= 6; x += 4) k.set(x, 1, -6, DRAWERS).set(x + 1, 1, -6, SLAB).set(x + 1, 1, -7, stair("north"));
    }

    /** One long shelf wound up on itself. It's a short way in, if you know that it's the only way. */
    private static void snail(Kit k) {
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = AbyssMap.hypot(x, z), turn = (Math.atan2(z, x) / (Math.PI * 2) + 1) % 1, at = d - 1.6 - turn * 3;
            int lap = (int) Math.floor(at / 3);
            if (d > 10.3 || at < 0 || at - lap * 3 >= 1.05) continue;
            int high = 5 - Math.min(2, lap);
            k.col(x, z, 1, high, ROLLS).set(x, high + 1, z, "hallwood_slab");
        }
        k.box(0, 1, 0, 0, 1, 0, BRASS).set(0, 2, 0, "candle[candles=4,lit=true]");
    }

    /** The big lamp came down through the floor above, with some of the ceiling. */
    private static void fallenLamp(Kit k) {
        k.patch(0, 0, 5.5, 0, "charred_hallwood|coal_block|charred_hallwood|gray_concrete_powder").box(-2, 1, -1, 1, 2, 2, "dull_hall_lamp|" + CHAR).box(-1, 3, 0, 0, 3, 1, CHAR).bar(0, 3, 0, 6, 1, 4, 0.5, "hall_brass[axis=x]");
        for (int n = 0; n < 9; n++) {
            double a = n * 0.7 + unit(k, n, 1), r = 4 + 5 * unit(k, n, 2);
            k.bar(Math.cos(a) * r, 1, Math.sin(a) * r, Math.cos(a + 0.5) * (r + 1.5), 1 + n % 3, Math.sin(a + 0.5) * (r + 1.5), 0.5, n % 2 == 0 ? CHAR : BURNT);
        }
        for (int n = 0; n < 5; n++) k.col((int) (unit(k, n, 3) * 16) - 8, (int) (unit(k, n, 4) * 16) - 8, 6 + n % 4, 11, CHAIN);
    }

    // ---- Great halls ----

    /**
     * Your own book, on top of a stair that goes once round an empty shelf. Its place on the shelf is yours whoever you are, since everybody
     * who climbs it finds their own.
     */
    private static void yourBook(Kit k) {
        int top = 24;
        for (int y = 1; y <= top; y++) for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d <= 3.4) k.set(x, y, z, y % 6 == 0 ? WOOD : d > 2.6 && (x == 0 || z == 0) ? POST : d > 2.2 ? "archive_shelf_empty" : WOOD);
            else if (d <= 7.4) {
                // The stair: two blocks along for each one up, so it's easily climbed, and air over it.
                double turn = (Math.atan2(z, x) / (Math.PI * 2) + 1) % 1 * 24;
                int level = Math.floorMod((int) Math.floor(turn) - (y - 1), 24);
                if (level == 0) k.set(x, y, z, d > 6.5 ? WOOD : SLAB);
                else if (level == 23 && d > 6.5) k.set(x, y, z, RAIL);
            }
        }
        k.disc(0, 0, 4.4, top, WOOD).ring(0, 0, 3.6, 4.4, top + 1, RAIL).disc(0, 0, 2.6, top + 1, "red_carpet").set(4, top + 1, 0, "air").set(4, top + 1, -1, "air").set(4, top + 1, 1, "air");
        k.set(0, top + 1, 0, "your_book[facing=east]");
        for (int side = -1; side <= 1; side += 2) k.col(0, side * 3, top + 1, top + 4, BRASS).set(0, top + 5, side * 3, LAMP);
        // Low shelves all round it, every one of them empty.
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            double d = AbyssMap.hypot(x, z);
            if (Math.abs(x) <= 2 || Math.abs(z) <= 2) continue;
            for (int ring = 0; ring < 3; ring++) if (Math.abs(d - 13 - ring * 5) < 0.55) k.col(x, z, 1, 2 + ring, "archive_shelf_empty").set(x, 3 + ring, z, "hallwood_slab");
        }
    }

    /** Pipes like an organ's, that breathe letters in and out, and a bench where they're told apart. */
    private static void sortingEngine(Kit k) {
        for (int x = -20; x <= 20; x++) {
            int far = Math.abs(x), z = -14 + far * far / 60;
            int high = 10 + (int) (22 * Math.exp(-far * far / 90.0)) + (far % 5 == 0 ? 4 : far % 5 * 2 % 5);
            if (far % 5 == 0) k.box(x, 1, z - 1, x, high + 3, z, POST).set(x, high + 4, z, LAMP);
            else k.col(x, z, 5, high, BRASS).set(x, 4, z, "gold_block").set(x, 3, z, "hall_brass[axis=y]");
            k.box(x, 1, z - 1, x, 9, z - 1, WOOD).box(x, 1, z, x, 2, z, WOOD);
            if (far % 5 != 0) k.set(x, 2, z, "pigeonholes").box(x, 10, z - 1, x, high - 2, z - 1, WOOD);
        }
        // Three banks of keys, and somebody's stool.
        k.box(-5, 1, -9, 5, 3, -8, WOOD).box(-5, 2, -7, 5, 2, -7, WOOD).box(-5, 1, -7, 5, 1, -7, WOOD).box(-5, 1, -6, 5, 1, -6, "smooth_quartz_slab[type=top]|smooth_quartz_slab[type=top]|" + SLAB).box(-5, 3, -7, 5, 3, -7, "white_carpet|white_carpet|black_carpet").box(-5, 4, -8, 5, 4, -8, "white_carpet|black_carpet|white_carpet");
        k.set(-6, 1, -7, POST).set(-6, 2, -7, POST).set(-6, 3, -7, LAMP).set(6, 1, -7, POST).set(6, 2, -7, POST).set(6, 3, -7, LAMP).set(0, 1, -4, stair("south"));
        // What it's sorted, along two chutes, into bins that nobody has emptied.
        for (int side = -1; side <= 1; side += 2) {
            for (int z = -8; z <= 14; z++) k.set(side * 10, 5 - (z + 8) / 6, z, "smooth_stone_slab").set(side * 9, 5 - (z + 8) / 6, z, RAIL).set(side * 11, 5 - (z + 8) / 6, z, RAIL).set(side * 10, 6 - (z + 8) / 6, z, PAPER + "|" + PAPER + "|air");
            for (int z = -4; z <= 14; z += 6) k.col(side * 9, z, 1, 4 - (z + 8) / 6, FENCE).col(side * 11, z, 1, 4 - (z + 8) / 6, FENCE);
            for (int n = 0; n < 4; n++) {
                int x = side * 17, z = -2 + n * 6;
                k.box(x - 2, 1, z - 2, x + 2, 2, z + 2, WOOD).box(x - 1, 1, z - 1, x + 1, 2, z + 1, "white_wool|white_wool|light_gray_wool").ball(x, 2.4, z, 1.6, 1 + n * 0.5, 1.6, "white_wool|white_wool|light_gray_wool");
            }
            k.ball(side * 10, 0, 17, 3, 2.4, 3, "white_wool|light_gray_wool|white_wool");
        }
        k.strew(7, 0.12, PAPER);
    }

    /** The bench, the place for whoever it's about, and behind them a pair of scales that hasn't come to rest level. */
    private static void law(Kit k) {
        // Three steps up to a wall of the law, and the seat in the middle, higher than it needs to be.
        for (int n = 0; n < 3; n++) k.box(-14 + n, n + 1, -24, 14 - n, n + 1, -13 - n * 2, n == 2 ? "hall_parquet" : WOOD).box(-14 + n, n + 1, -12 - n * 2, 14 - n, n + 1, -12 - n * 2, stair("north"));
        k.box(-12, 4, -25, 12, 15, -25, BOOKS).box(-13, 4, -25, -13, 16, -24, POST).box(13, 4, -25, 13, 16, -24, POST).box(-13, 16, -25, 13, 16, -24, WOOD).box(-9, 17, -25, 9, 17, -25, WOOD).box(-5, 18, -25, 5, 18, -25, WOOD).box(-2, 19, -25, 2, 19, -25, "gold_block");
        k.box(-10, 4, -18, 10, 6, -17, "hall_wainscot").box(-10, 7, -18, 10, 7, -17, WOOD).box(-2, 4, -18, 2, 8, -17, "hall_wainscot").box(-2, 9, -18, 2, 9, -17, WOOD);
        k.box(-1, 4, -21, 1, 7, -20, WOOD).set(0, 8, -20, stair("north")).box(-1, 8, -22, 1, 13, -22, "hallwood_post[axis=y]").box(-1, 8, -21, 1, 13, -21, "red_wool").set(0, 14, -22, "gold_block").set(-1, 8, -20, FENCE).set(1, 8, -20, FENCE).box(2, 4, -20, 2, 5, -20, WOOD).set(3, 4, -20, WOOD).set(3, 5, -20, stair("west")).set(2, 6, -20, stair("west"));
        k.set(-2, 10, -17, DESK_LAMP).set(2, 10, -17, DESK_LAMP).set(0, 10, -17, PAPER);
        for (int x = -8; x <= 8; x += 4) if (x != 0) k.set(x, 8, -17, x % 8 == 0 ? DESK_LAMP : PAPER).set(x, 4, -20, stair("north"));
        // The scales, over the bench: a feather in one pan, and a heap of books in the other. The hall's own lamp there is taken down.
        k.box(-1, 17, -17, 1, 47, -15, "air").box(-1, 24, -10, 1, 26, -10, "gold_block").col(0, -10, 27, 40, CHAIN);
        k.bar(-11, 21, -10, 11, 29, -10, 1, "gold_block");
        for (int side = -1; side <= 1; side += 2) {
            int pan = side < 0 ? 11 : 18, x = side * 11;
            k.disc(x, -10, 3.6, pan, "gold_block").ring(x, -10, 3, 4.2, pan + 1, RAIL);
            for (int c = -1; c <= 1; c += 2) k.bar(x + c * 3, pan + 1, -10, x, 25 + side * 4 - 1, -10, 0.5, CHAIN).bar(x, pan + 1, -10 + c * 3, x, 25 + side * 4 - 1, -10, 0.5, CHAIN);
            if (side < 0) k.ball(x, pan + 1, -10, 2.4, 3.4, 2.4, BOOKS);
            else k.set(x, pan + 1, -10, "white_carpet");
        }
        // Whoever it's about.
        k.box(-3, 1, -3, 3, 1, 3, WOOD).box(-3, 2, -3, 3, 2, 3, RAIL).box(-2, 2, -2, 2, 2, 2, "air").box(-1, 2, 3, 1, 2, 3, "air").box(-1, 1, 4, 1, 1, 4, stair("north")).set(0, 2, 0, "hallwood_slab");
        for (int side = -1; side <= 1; side += 2) {
            // Twelve seats to a side, and then the benches.
            for (int row = 0; row < 2; row++) k.box(side * (14 + row * 2), 1, -8, side * (14 + row * 2), 1 + row, 4, row == 0 ? "hallwood_stairs[facing=" + (side < 0 ? "west" : "east") + "]" : WOOD);
            k.box(side * 16, 3, -8, side * 16, 3, 4, "hallwood_stairs[facing=" + (side < 0 ? "west" : "east") + "]").box(side * 15, 1, -8, side * 15, 1, 4, WOOD).box(side * 12, 1, -8, side * 12, 1, 4, "hall_wainscot").box(side * 12, 2, -8, side * 12, 2, 4, "hallwood_slab").box(side * 12, 1, -2, side * 12, 2, -2, "air");
            for (int z = 9; z <= 23; z += 2) k.box(side * 3, 1, z, side * 16, 1, z, stair("south")).set(side * 3, 1, z, POST).set(side * 16, 1, z, POST);
            k.col(side * 3, 7, 1, 3, POST).set(side * 3, 4, 7, LAMP);
        }
        k.box(-1, 1, 5, 1, 1, 24, "red_carpet").box(-1, 1, -11, 1, 1, -4, "red_carpet");
    }

    /**
     * The Abyss as the archive has it: twelve floors on one rod, each made of what it's made of, with the long fall left out between the last
     * two, and nothing at all where Da'at should be but its rim.
     */
    private static void model(Kit k) {
        String[] of = {"pale_ash[layers=8]|packed_ash", "starry_sagestone|sagestone", "nightstone|gravesoil", "", "dew_moss|mercystone", "wrathstone|scorched_sagestone", "bethel_stone|sun_moss", "travertine|dry_moss", "hallwood_planks|archive_shelf", "violet_rock|violet_silt", "kingdomstone|black_earth"};
        double[] wide = {4, 6, 6, 3.4, 8, 8, 9, 8, 7, 7, 10};
        int y = 41;
        k.col(0, 0, 1, 47, "hall_brass[axis=y]");
        for (int n = 0; n < of.length; n++) {
            if (n == of.length - 1) y = 3;
            double r = wide[n];
            k.ring(0, 0, r, r + 1.05, y, "hall_brass[axis=y]");
            if (n != 3) for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
                // Islands, with the gaps between them, as they are.
                double d = AbyssMap.hypot(x, z);
                if (d > r || n < of.length - 1 && n != 8 && AbyssMap.noise(k.hash() + n, x / 2.4, z / 2.4) < 0.36) continue;
                k.set(x, y, z, of[n]);
                if (n < of.length - 1 && d < r * 0.6 && n != 8) k.set(x, y - 1, z, of[n]);
            }
            for (int side = 0; side < 4; side++) k.set(side % 2 == 0 ? side == 0 ? (int) r + 1 : -(int) r - 1 : 0, y, side % 2 == 1 ? side == 1 ? (int) r + 1 : -(int) r - 1 : 0, "gold_block");
            if (n == 6) k.box(-1, y + 1, -1, 1, y + 2, 1, LAMP);
            else if (n == 9) k.set(3, y + 1, 2, "moonstone").set(3, y + 2, 2, "moonstone");
            else if (n == 5) k.set(-3, y + 1, 1, "magma_block").set(2, y + 1, -3, "magma_block");
            else if (n == 4) k.set(-3, y, 2, "blue_ice").set(-4, y, 2, "blue_ice").set(-3, y, 3, "blue_ice");
            else if (n == 0) k.set(0, y + 6, 0, "gold_block");
            k.set(0, y, 0, "hall_brass[axis=y]").set(0, y + 1, 0, n == 6 ? LAMP : "hall_brass[axis=y]");
            y -= n == 2 || n == 3 ? 3 : 4;
        }
        // The rail that keeps you from touching it, and desks where it's kept up to date.
        k.ring(0, 0, 13, 14, 1, RAIL).box(-1, 1, -14, 1, 1, 14, "air").ring(0, 0, 11, 12, 0, "gold_block").disc(0, 0, 2, 1, WOOD).disc(0, 0, 1.2, 2, WOOD);
        for (int side = -1; side <= 1; side += 2) for (int z = -16; z <= 16; z += 8) {
            k.box(side * 19, 1, z - 2, side * 20, 1, z + 2, SLAB).set(side * 19, 1, z - 2, FENCE).set(side * 20, 1, z + 2, FENCE).set(side * 19, 2, z, DESK_LAMP).set(side * 20, 2, z + 1, PAPER).set(side * 18, 1, z, "hallwood_stairs[facing=" + (side < 0 ? "east" : "west") + "]");
            k.box(side * 24, 1, z - 3, side * 24, 4, z + 3, ROLLS).box(side * 24, 5, z - 3, side * 24, 5, z + 3, WOOD);
        }
    }

    /** Where the fire began. It burned everything in the wing except for one chair, and whatever was in it. */
    private static void fire(Kit k) {
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            double d = AbyssMap.hypot(x, z), n = AbyssMap.noise(k.hash(), x / 4.0, z / 4.0);
            if (d > 23 - 5 * n) continue;
            // Cooler the further out, along cracks.
            boolean crack = Math.abs(n - 0.5) < 0.05 * (1.2 - d / 24) + 0.012;
            k.set(x, 0, z, d < 7 ? crack || n > 0.6 ? "magma_block" : "coal_block" : crack ? "magma_block" : n > 0.55 ? "coal_block" : "charred_hallwood|charred_hallwood|gray_concrete_powder");
            if (d > 9 && n > 0.62 && d < 20) k.set(x, 1, z, "gray_concrete_powder|charred_shelf|charred_hallwood");
        }
        // The shelves all fell outwards from it, and the beams after them.
        for (int n = 0; n < 14; n++) {
            double a = n * Math.PI / 7 + 0.2 * unit(k, n, 1), in = 8 + 3 * unit(k, n, 2), far = in + 7 + 6 * unit(k, n, 3), up = n % 3 == 0 ? 7 + 5 * unit(k, n, 4) : 1.4;
            k.bar(Math.cos(a) * in, 1, Math.sin(a) * in, Math.cos(a) * far, up, Math.sin(a) * far, n % 2 == 0 ? 1.1 : 0.5, n % 2 == 0 ? BURNT + "|" + BURNT + "|" + CHAR : CHAR);
        }
        k.disc(0, 0, 4.4, 1, CHAR).disc(0, 0, 3, 2, "hall_parquet").ring(0, 0, 3, 3.8, 2, "charred_hallwood");
        // Not so much as warm.
        k.box(-1, 3, -1, 1, 3, 1, "red_carpet").box(-1, 3, -2, 1, 7, -2, WOOD).box(0, 4, -2, 0, 6, -2, "red_wool").set(0, 8, -2, "gold_block").set(-1, 8, -2, FENCE).set(1, 8, -2, FENCE).set(0, 3, -1, stair("north")).set(-1, 3, -1, FENCE).set(1, 3, -1, FENCE).set(1, 4, -1, "candle[candles=1,lit=true]");
        k.box(-1, 2, 3, 1, 2, 4, "air").box(-1, 1, 4, 1, 1, 5, "air").box(-1, 2, 3, 1, 2, 3, stair("north")).box(-1, 1, 5, 1, 1, 5, stair("north")).box(-1, 1, 4, 1, 1, 4, WOOD);
        for (int n = 0; n < 10; n++) {
            double a = n * 0.63 + 0.3, r = 7 + 12 * unit(k, n, 6);
            int x = (int) (Math.cos(a) * r), z = (int) (Math.sin(a) * r), low = 14 + (int) (unit(k, n, 7) * 16);
            k.col(x, z, low, 47, CHAIN).set(x, low - 1, z, n % 3 == 0 ? "dull_hall_lamp" : CHAR);
        }
    }

    /** Shelves nobody may read, sheathed and chained, as high as the hall lets them; and a desk inside, with twelve pens. */
    private static void sealedStack(Kit k) {
        int high = 38;
        for (int y = 1; y <= high; y++) {
            int r = y > high - 3 ? 5 : 7;
            boolean band = y % 7 == 0 || y > high - 3 || y <= 5;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                int far = Math.max(Math.abs(x), Math.abs(z)), near = Math.min(Math.abs(x), Math.abs(z));
                if (far < r - 1 && y <= 5) k.set(x, y, z, "air");
                else if (far >= r - 1) k.set(x, y, z, band || near >= r - 1 ? LEAD : near == 0 ? "lead_door_leaf" : far == r ? OLD : LEAD);
            }
        }
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) k.set(x, 6, z, LEAD).set(x, high, z, LEAD);
        // Chains from its corners to the hall's, and four feet to stand on.
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            for (int n = 0; n < 3; n++) k.bar(sx * 8, 14 + n * 10, sz * 8, sx * 23, 22 + n * 10, sz * 23, 0.5, "iron_chain[axis=" + (n % 2 == 0 ? "x" : "z") + "]");
            k.bar(sx * 8, 10, sz * 8, sx * 13, 1, sz * 13, 1.2, LEAD).box(sx * 13 - 1, 1, sz * 13 - 1, sx * 13 + 1, 1, sz * 13 + 1, LEAD);
        }
        // Chains across each face, and one way in.
        for (int side = -1; side <= 1; side += 2) for (int n = 0; n < 4; n++) {
            int y = 8 + n * 7;
            k.bar(-7, y, side * 8, 7, y + 6, side * 8, 0.5, "iron_chain[axis=x]").bar(7, y, side * 8, -7, y + 6, side * 8, 0.5, "iron_chain[axis=x]").bar(side * 8, y, -7, side * 8, y + 6, 7, 0.5, "iron_chain[axis=z]").bar(side * 8, y, 7, side * 8, y + 6, -7, 0.5, "iron_chain[axis=z]");
        }
        k.box(-1, 1, 6, 1, 3, 7, "air").box(-2, 1, 8, -2, 4, 8, "lead_door_leaf").box(2, 1, 8, 2, 4, 8, "lead_door_leaf").box(-2, 4, 8, 2, 4, 8, "iron_block").set(0, 5, 8, "gold_block");
        k.box(-2, 1, -2, 2, 1, -2, SLAB).set(-2, 1, -2, DRAWERS).set(2, 1, -2, DRAWERS).set(0, 1, -3, stair("north")).set(-1, 2, -2, "black_candle[candles=1,lit=true]").set(0, 2, -2, PAPER).box(-1, 1, 1, 1, 1, 5, "black_carpet");
        k.box(-5, 1, -5, 5, 4, -5, BOOKS).box(-5, 1, -4, -5, 3, 0, BOOKS).box(5, 1, -4, 5, 3, 0, BOOKS).chest(-4, 1, 3, Direction.EAST, "hod_sealed").chest(4, 1, 3, Direction.WEST, "hod_sealed");
    }
}
