package darktorch.abyss;

import static darktorch.abyss.FindSites.whole;

import darktorch.abyss.HodMap.Section;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;

/**
 * Hod's furnished rooms, a third of all its small ones, and its little scenes, one room in fifty. Each is in the middle eleven blocks of a
 * room, five high, with the way round the walls left clear. The rooms are blocks and nothing else, since there are so many of them.
 */
final class HodFinds {
    private HodFinds() {}

    /** Out of a thousand ordinary rooms. */
    static final int ROOMS = 330, SCENES = 20;

    /** Which section has which rooms, as they are in {@link Finds}. */
    private static final Map<Section, int[]> OF = new EnumMap<>(Map.of(
            Section.STACKS, of("card_hall choir scriptorium chapter_room book_ossuary side_chapel reading_ring bindery"),
            Section.LETTERS, of("sorting_hall tube_junction dead_letters sealing_room postmaster parcel_cage press_room drying_loft"),
            Section.ACCOUNTS, of("court_room jury_room holding_cell robing_room counting_room strong_lobby abacus_room pay_window"),
            Section.SCROLLS, of("globe_room drafting_room plan_chests surveyors floor_map self_map"),
            Section.BURNT, of("seat_of_fire burnt_court burnt_choir ash_drift fallen_ceiling"),
            Section.SEALED, of("chained_aisle censer_room chained_desk endless_stair lead_vault")));
    private static final int[] SMALL = java.util.stream.IntStream.range(0, Finds.ALL.size()).filter(k -> Finds.ALL.get(k).slab() == AbyssMap.HOD && java.util.Arrays.stream(new int[][] {OF.get(Section.STACKS), OF.get(Section.LETTERS), OF.get(Section.ACCOUNTS), OF.get(Section.SCROLLS), OF.get(Section.BURNT), OF.get(Section.SEALED)})
            .noneMatch(of -> java.util.Arrays.stream(of).anyMatch(n -> n == k))).toArray();

    private static int[] of(String names) {
        return java.util.Arrays.stream(names.split(" ")).mapToInt(n -> java.util.stream.IntStream.range(0, Finds.ALL.size()).filter(k -> Finds.ALL.get(k).name().equals("hod_" + n)).findFirst().orElseThrow(() -> new IllegalStateException("No room called " + n))).toArray();
    }

    /** What's in an ordinary room, by the room's own number, or -1 for one that's laid out some other way. */
    static int in(Section section, long h, long cx, int s, long cz) {
        int n = HodMap.pick(h, 30, 1000);
        if (n >= ROOMS + SCENES || n >= ROOMS && section == Section.BURNT) return -1;
        int[] all = n < ROOMS ? OF.get(section) : SMALL;
        // Dealt in turn, so that rooms next to each other or over each other aren't furnished the same.
        return all[(int) Math.floorMod(n < ROOMS ? cx + cz * 3 + s * 2L : cx * 7 + cz * 11 + s * 5L, (long) all.length)];
    }

    /** The small scenes that aren't an ordinary desk's depth out from the wall. At 0 their back is the room's own wall. */
    private static final Map<String, Integer> OUT = Map.ofEntries(Map.entry("one_gap", 0), Map.entry("two_clocks", 0), Map.entry("false_door", 0), Map.entry("bricked_window", 0), Map.entry("mouse_hole", 0), Map.entry("pinned_moth", 0), Map.entry("key_on_nail", 0),
            Map.entry("chair_to_wall", 1), Map.entry("bookmould", 1), Map.entry("book_lift", 1), Map.entry("umbrella_stand", 1), Map.entry("tube_capsule", 2), Map.entry("fallen_shelf", 2), Map.entry("left_hat", 2), Map.entry("book_tower", 2), Map.entry("stopped_broom", 5), Map.entry("measuring_tape", 7));

    /** How far out from a wall one of these stands, or -1 for what fills its room. */
    static int out(int find) {
        if (java.util.Arrays.binarySearch(SMALL, find) < 0) return -1;
        return OUT.getOrDefault(Finds.ALL.get(find).name().substring(4), 3);
    }

    /** Whether it's the one that goes out by the door, and so stands before it with its back to the room. */
    static boolean leaves(int find) {
        return Finds.ALL.get(find).name().equals("hod_measuring_tape");
    }

    private static final String WOOD = "hallwood_planks", SLAB = "hallwood_slab[type=top]", SEAT = "hallwood_slab", FENCE = "hallwood_fence", POST = "hallwood_post[axis=y]", BRASS = "hall_brass[axis=y]", RAIL = "hall_brass_rail",
            BOOKS = "archive_shelf|archive_shelf|archive_shelf_worn|archive_shelf_empty", OLD = "archive_shelf_worn|archive_shelf_empty", HOLES = "pigeonholes", DRAWERS = "card_drawers", ROLLS = "scroll_niches", PAPER = "loose_paper", FLAG = "hall_flagstone", WAINSCOT = "hall_wainscot",
            LAMP = "reading_lamp[lit=true]|reading_lamp[lit=false]", CHAR = "charred_hallwood", BURNT = "charred_shelf", LEAD = "lead_sheet", CHAIN = "iron_chain[axis=y]";

    private static String stair(String facing) {
        return "hallwood_stairs[facing=" + facing + "]";
    }

    /** A table with a leg at each end of it, along x. */
    private static Kit table(Kit k, int x0, int x1, int z) {
        return k.box(x0, 1, z, x1, 1, z, SLAB).set(x0, 1, z, FENCE).set(x1, 1, z, FENCE).set(x0, 2, z, "brown_carpet").set(x1, 2, z, "brown_carpet");
    }

    /** A desk against nothing, with drawers at one end and somebody's chair at it. */
    private static Kit desk(Kit k, int x, int z) {
        return k.set(x, 1, z, DRAWERS).set(x + 1, 1, z, SLAB).set(x + 2, 1, z, SLAB).set(x + 3, 1, z, WOOD).set(x + 1, 1, z + 1, stair("south"));
    }

    static void all() {
        stacks();
        letters();
        accounts();
        scrolls();
        lost();
        scenes();
    }

    private static void stacks() {
        whole("hod_card_hall", k -> {
            // A drawer for every book there ever was, and the drawer for this one is stuck.
            for (int x = -5; x <= 5; x += 5) k.box(x, 1, -5, x, 3, 5, DRAWERS).box(x, 4, -5, x, 4, 5, WOOD).box(x, 1, 0, x, 3, 0, x == 0 ? POST : "air").set(x, 1, 0, x == 0 ? POST : "air");
            k.set(-3, 1, 2, SLAB).set(-2, 1, 2, SLAB).set(-2, 2, 2, LAMP).set(3, 1, -2, SLAB).set(2, 1, -2, SLAB).set(2, 2, -2, LAMP).set(-3, 2, 2, PAPER).set(-4, 1, -3, "ladder[facing=east]").set(-4, 2, -3, "ladder[facing=east]").set(-4, 3, -3, "ladder[facing=east]");
        });
        whole("hod_choir", k -> {
            // Stalls facing each other across an aisle, and one great book for all of them.
            for (int side = -1; side <= 1; side += 2) {
                String f = side < 0 ? "west" : "east";
                for (int z = -4; z <= 4; z++) k.set(side * 3, 1, z, "hallwood_stairs[facing=" + f + "]").set(side * 4, 1, z, WOOD).set(side * 4, 2, z, "hallwood_stairs[facing=" + f + "]").set(side * 5, 1, z, WOOD).set(side * 5, 2, z, WOOD).set(side * 5, 3, z, z % 2 == 0 ? POST : WAINSCOT);
                k.box(side * 5, 4, -4, side * 5, 4, 4, "hallwood_slab");
            }
            k.set(0, 1, 0, BRASS).set(0, 2, 0, "lectern[facing=south]").box(0, 1, -4, 0, 1, -1, "red_carpet").box(0, 1, 1, 0, 1, 4, "red_carpet");
        });
        whole("hod_scriptorium", k -> {
            for (int x = -4; x <= 2; x += 3) for (int z = -4; z <= 2; z += 3) k.set(x, 1, z, "lectern[facing=north]").set(x, 1, z + 1, stair("south")).set(x + 1, 1, z, FENCE).set(x + 1, 2, z, "candle[candles=2,lit=true]|candle[candles=1]|candle[candles=3]");
            k.box(-5, 1, 5, 5, 2, 5, BOOKS).box(-1, 1, 5, 1, 2, 5, "air").set(5, 1, -5, "barrel[facing=up]").set(5, 1, -4, "barrel[facing=up]").strew(5, 0.08, PAPER);
        });
        whole("hod_chapter_room", k -> {
            // A bench all round, and a chair that's higher than the rest.
            for (int a = -4; a <= 4; a++) if (Math.abs(a) > 1) k.set(a, 1, 5, stair("south")).set(5, 1, a, stair("east")).set(-5, 1, a, stair("west"));
            for (int a = -4; a <= 4; a++) k.set(a, 1, -5, Math.abs(a) > 1 ? stair("north") : WOOD);
            k.box(-1, 2, -5, 1, 2, -5, WOOD).set(0, 2, -5, stair("north")).set(-1, 3, -5, FENCE).set(1, 3, -5, FENCE).ring(0, 0, 2.6, 3.4, 1, "brown_carpet").set(0, 1, 0, "lectern[facing=south]");
        });
        whole("hod_book_ossuary", k -> {
            // Where they put the ones that have been read to pieces.
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                int out = Math.max(Math.abs(x), Math.abs(z));
                if (Math.abs(x) <= 1 || Math.abs(z) <= 1) continue;
                int high = (int) (1 + (out - 1) * 0.7 + AbyssMap.unit(k.hash(), 600 + x * 16 + z) * 1.4);
                k.col(x, z, 1, Math.min(4, high), OLD);
            }
            k.set(0, 1, 0, "candle[candles=4,lit=true]").strew(5, 0.2, PAPER);
        });
        whole("hod_side_chapel", k -> {
            k.box(-3, 1, -5, 3, 4, -5, WAINSCOT).box(-1, 1, -5, 1, 3, -5, "hall_window[lit=true]").box(-1, 1, -3, 1, 1, -3, "hall_flagstone").set(-1, 2, -3, "candle[candles=3,lit=true]").set(1, 2, -3, "candle[candles=3,lit=true]");
            for (int z = 0; z <= 4; z += 2) k.box(-4, 1, z, -2, 1, z, stair("south")).box(2, 1, z, 4, 1, z, stair("south"));
            k.box(-3, 1, -4, -3, 3, -4, POST).box(3, 1, -4, 3, 3, -4, POST).box(0, 1, -2, 0, 1, 5, "red_carpet");
        });
        whole("hod_reading_ring", k -> {
            k.ring(0, 0, 4.4, 5.4, 1, BOOKS).ring(0, 0, 4.4, 5.4, 2, BOOKS).ring(0, 0, 4.4, 5.4, 3, "hallwood_slab").box(-1, 1, -5, 1, 3, 5, "air").ring(0, 0, 1.6, 2.4, 1, SLAB);
            k.set(0, 1, 0, BRASS).set(0, 2, 0, "hall_lamp").set(2, 2, 0, LAMP).set(-2, 2, 0, LAMP).set(0, 1, 3, stair("south")).set(0, 1, -3, stair("north")).set(3, 1, 0, stair("east")).set(-3, 1, 0, stair("west"));
        });
        whole("hod_bindery", k -> {
            // Presses with a book in each, and hides for the covers.
            for (int x = -4; x <= 4; x += 4) k.set(x, 1, -4, WOOD).set(x, 2, -4, "archive_shelf").set(x, 3, -4, BRASS).set(x, 4, -4, "hall_brass[axis=x]").set(x - 1, 4, -4, "hall_brass[axis=x]").set(x + 1, 4, -4, "hall_brass[axis=x]");
            table(k, -4, 4, 0).set(-2, 2, 0, PAPER).set(1, 2, 0, "brown_carpet").set(2, 2, 0, "red_carpet");
            k.box(-5, 4, 4, 5, 4, 4, "hallwood_post[axis=x]").box(-4, 2, 4, -3, 3, 4, "brown_wool").box(-1, 2, 4, 0, 3, 4, "brown_terracotta").box(2, 3, 4, 3, 3, 4, "black_wool").col(-5, 4, 1, 3, FENCE).col(5, 4, 1, 3, FENCE).set(5, 1, 0, "cauldron");
        });
    }

    private static void letters() {
        whole("hod_sorting_hall", k -> {
            k.box(-5, 1, -5, 5, 4, -5, HOLES).box(-5, 1, 5, 5, 4, 5, HOLES).box(-1, 1, 5, 1, 3, 5, "air").box(-1, 1, -5, 1, 3, -5, "air");
            table(k, -4, 4, -1);
            table(k, -4, 4, 1);
            for (int x = -3; x <= 3; x++) for (int z = -1; z <= 1; z += 2) k.set(x, 2, z, PAPER + "|" + PAPER + "|");
            k.set(-3, 1, 0, "white_wool").set(2, 1, 0, "light_gray_wool");
        });
        whole("hod_tube_junction", k -> {
            // Every tube on the storey comes in here and goes out again.
            for (int x = -4; x <= 4; x += 2) k.col(x, -4, 1, 5, BRASS).box(x, 3 + Math.abs(x) / 2 % 2, -3, x, 3 + Math.abs(x) / 2 % 2, 4, "hall_brass[axis=z]").col(x, 4, 1, 3 + Math.abs(x) / 2 % 2, BRASS);
            k.box(-5, 1, -5, 5, 1, -5, WOOD).box(-4, 4, 0, 4, 4, 0, "hall_brass[axis=x]").set(-3, 1, 1, SLAB).set(-2, 1, 1, SLAB).set(-3, 2, 1, PAPER).set(-2, 1, 2, stair("south")).set(3, 1, -1, "white_wool");
        });
        whole("hod_dead_letters", k -> {
            // To people who had gone, from people who hadn't heard.
            k.ball(0, 0, 0, 4.6, 3.6, 4.2, "white_wool|white_wool|light_gray_wool|" + HOLES).box(-5, 1, -5, 5, 3, -5, HOLES).strew(6, 0.6, PAPER).set(5, 1, 3, WOOD);
        });
        whole("hod_sealing_room", k -> {
            table(k, -3, 3, 0);
            for (int x = -2; x <= 2; x++) k.set(x, 2, 0, x % 2 == 0 ? "red_candle[candles=3,lit=true]" : PAPER);
            k.set(-2, 1, 1, stair("south")).set(1, 1, 1, stair("south")).set(5, 1, -4, "cauldron").set(4, 1, -4, "red_concrete").set(4, 1, -5, "red_concrete").set(4, 2, -5, "red_concrete").set(5, 1, -5, "red_concrete").box(-5, 1, -5, -2, 3, -5, HOLES).box(-5, 1, 5, -2, 1, 5, "white_wool");
        });
        whole("hod_postmaster", k -> {
            k.box(-2, 1, -3, 2, 1, 3, "red_carpet").box(-2, 1, -1, 2, 1, -1, WOOD).box(-2, 1, 0, -2, 1, 1, WOOD).set(2, 1, 0, DRAWERS).set(0, 2, -1, LAMP).set(1, 2, -1, PAPER).set(-2, 2, 0, "candle[candles=1]").set(0, 1, 1, stair("south")).box(-4, 1, 5, 4, 4, 5, HOLES).box(-1, 1, 5, 1, 1, 5, DRAWERS).set(-5, 1, -4, FENCE).set(-5, 2, -4, FENCE).set(5, 1, -4, "bell").box(-5, 1, 5, -5, 4, 5, POST).box(5, 1, 5, 5, 4, 5, POST);
        });
        whole("hod_parcel_cage", k -> {
            for (int a = -5; a <= 5; a++) k.col(a, -5, 1, 4, "iron_bars").col(a, 5, 1, 4, "iron_bars").col(-5, a, 1, 4, "iron_bars").col(5, a, 1, 4, "iron_bars");
            for (int c = 0; c < 4; c++) k.col(c % 2 == 0 ? -5 : 5, c < 2 ? -5 : 5, 1, 4, POST);
            k.box(0, 1, 5, 1, 3, 5, "air").box(-4, 1, -4, -2, 2, -2, "barrel[facing=up]|" + WOOD + "|brown_wool").set(-4, 3, -4, "barrel[facing=up]").box(2, 1, -4, 4, 1, -1, WOOD + "|barrel[facing=east]|brown_wool|air").set(3, 2, -4, "brown_wool").set(-4, 1, 2, "white_wool").set(-4, 1, 3, "barrel[facing=up]");
        });
        whole("hod_press_room", k -> {
            // One press in the middle, as tall as the room, with a sheet still in it.
            k.box(-2, 1, -1, 2, 1, 1, WOOD).col(-2, 0, 2, 5, POST).col(2, 0, 2, 5, POST).box(-1, 5, 0, 1, 5, 0, WOOD).set(0, 4, 0, "hall_brass[axis=y]").set(0, 3, 0, "iron_block").set(-1, 3, 0, "hallwood_slab").set(1, 3, 0, "hallwood_slab").set(0, 2, 0, PAPER).box(-1, 1, 2, 1, 1, 4, SLAB).set(0, 2, 3, PAPER).set(1, 4, 0, "hall_brass[axis=x]").set(3, 4, 0, "hall_brass[axis=x]");
            k.box(-5, 1, -5, -5, 2, 5, DRAWERS).set(5, 1, -3, "white_wool").set(5, 1, -2, "white_wool").set(5, 2, -3, "white_wool").set(4, 1, 3, "cauldron").set(5, 1, 4, "black_wool");
        });
        whole("hod_drying_loft", k -> {
            for (int z = -4; z <= 4; z += 2) {
                k.box(-5, 5, z, 5, 5, z, "hallwood_post[axis=x]");
                for (int x = -4; x <= 4; x++) if (AbyssMap.unit(k.hash(), 700 + x * 16 + z) < 0.62) k.col(x, z, 3 + (x + z & 1), 4, "white_stained_glass_pane[east=true,west=true]");
            }
            k.set(0, 5, 0, "air").col(0, 0, 3, 5, "air").strew(5, 0.15, PAPER);
        });
    }

    private static void accounts() {
        whole("hod_court_room", k -> {
            k.box(-3, 1, -5, 3, 2, -4, WOOD).box(-3, 3, -4, 3, 3, -4, WAINSCOT).set(0, 3, -5, stair("north")).box(-1, 4, -5, 1, 4, -5, "air").set(-1, 4, -4, LAMP).box(-3, 1, -3, -3, 1, -3, stair("south"));
            // The witness stands on one side, and whoever it's about on the other.
            k.box(-5, 1, -1, -4, 1, 0, WOOD).set(-5, 2, -1, FENCE).set(-4, 2, -1, FENCE).set(-5, 2, 0, "air").box(3, 1, -1, 5, 1, 1, RAIL).set(4, 1, 0, SEAT).box(-1, 1, 0, 1, 1, 0, SLAB).set(0, 2, 0, PAPER);
            for (int z = 3; z <= 5; z += 2) k.box(-5, 1, z, -2, 1, z, stair("south")).box(2, 1, z, 5, 1, z, stair("south"));
            k.box(-5, 1, 2, -2, 1, 2, FENCE).box(2, 1, 2, 5, 1, 2, FENCE);
        });
        whole("hod_jury_room", k -> {
            // Twelve chairs. Eleven are pushed in.
            k.box(-1, 1, -4, 1, 1, 4, SLAB).box(0, 1, -4, 0, 1, 4, FENCE).box(0, 2, -4, 0, 2, 4, "brown_carpet").set(0, 2, 0, LAMP);
            for (int z = -5; z <= 5; z += 2) if (z != 5) k.set(-2, 1, z, stair("west")).set(2, 1, z, stair("east"));
            k.set(0, 1, -5, stair("north")).set(5, 1, 5, stair("north")).set(1, 2, 3, PAPER).set(-1, 2, -2, PAPER);
        });
        whole("hod_holding_cell", k -> {
            k.box(-3, 1, -3, 3, 4, 3, FLAG).box(-2, 1, -2, 2, 4, 2, "air").box(-3, 5, -3, 3, 5, 3, "hallwood_slab").box(-1, 1, 3, 1, 4, 3, "iron_bars").set(0, 1, 3, "air").set(0, 2, 3, "air").set(-2, 1, -2, SEAT).set(-1, 1, -2, SEAT).set(2, 1, -2, "cauldron").set(2, 1, 2, PAPER).set(5, 1, 0, stair("east"));
        });
        whole("hod_robing_room", k -> {
            // Black for judging in, and one that's red.
            k.box(-5, 4, -3, 5, 4, -3, "hallwood_post[axis=x]").col(-5, -3, 1, 3, POST).col(5, -3, 1, 3, POST);
            for (int x = -4; x <= 4; x += 2) k.col(x, -3, 2, 3, x == 2 ? "red_wool" : "black_wool");
            k.box(-3, 1, 1, 3, 1, 1, stair("south")).box(-3, 1, 0, 3, 1, 0, stair("north")).box(-5, 1, 5, 5, 1, 5, DRAWERS).set(0, 1, 5, "air").set(-1, 1, 5, "air").set(1, 1, 5, "air").col(5, 3, 1, 3, "light_blue_stained_glass").col(4, 5, 2, 2, "white_wool");
        });
        whole("hod_counting_room", k -> {
            // Everybody's, down to the last nugget, in piles of ten.
            table(k, -4, 4, -2);
            table(k, -4, 4, 2);
            for (int x = -3; x <= 3; x++) k.set(x, 2, -2, x % 3 == 0 ? "yellow_candle[candles=4]" : "yellow_candle[candles=3]|yellow_candle[candles=2]|").set(x, 2, 2, "yellow_candle[candles=4]|" + PAPER + "|");
            for (int x = -3; x <= 3; x += 2) k.set(x, 1, -3, stair("north")).set(x, 1, 3, stair("south"));
            k.box(-5, 1, -5, 5, 2, -5, DRAWERS).box(-1, 1, -5, 1, 2, -5, "air");
        });
        whole("hod_strong_lobby", k -> {
            k.box(-5, 1, -5, 5, 5, -4, FLAG).disc(0, -4, 0, 1, FLAG);
            // The door is a yard thick and open a hand's breadth, on nothing but more door.
            for (int x = -2; x <= 2; x++) for (int y = 1; y <= 5; y++) k.set(x, y, -3, Math.hypot(x, y - 3) < 2.4 ? "iron_block" : FLAG).set(x, y, -4, Math.hypot(x, y - 3) < 1.6 ? "iron_block" : FLAG);
            k.set(0, 3, -2, "hall_brass[axis=z]").set(-1, 3, -2, "hall_brass[axis=x]").set(1, 3, -2, "hall_brass[axis=x]").set(0, 2, -2, BRASS).set(0, 4, -2, BRASS).box(-3, 1, 1, 3, 1, 1, RAIL).box(-1, 1, 1, 0, 1, 1, "air");
            desk(k, 1, 3);
        });
        whole("hod_abacus_room", k -> {
            // One the size of the room. Somebody was carrying the seven.
            k.box(-5, 1, 0, -5, 5, 0, POST).box(5, 1, 0, 5, 5, 0, POST);
            for (int y = 1; y <= 4; y++) {
                k.box(-4, y, 0, 4, y, 0, "hall_brass[axis=x]");
                int left = 1 + (int) (AbyssMap.unit(k.hash(), 720 + y) * 5);
                for (int n = 0; n < 6; n++) k.set(n < left ? -4 + n : 4 - (5 - n), y, 0, n == left - 1 ? "red_terracotta" : y % 2 == 0 ? "black_terracotta" : "brown_terracotta");
            }
            k.box(-4, 5, 0, -1, 5, 0, WOOD).box(1, 5, 0, 4, 5, 0, WOOD).set(3, 1, 3, stair("south")).set(-3, 1, -3, SLAB).set(-3, 2, -3, PAPER);
        });
        whole("hod_pay_window", k -> {
            k.box(-5, 1, 0, 5, 1, 0, WAINSCOT).box(-5, 2, 0, 5, 3, 0, "iron_bars").box(-5, 4, 0, 5, 4, 0, WOOD).box(-5, 5, 0, -1, 5, 0, WOOD).box(1, 5, 0, 5, 5, 0, WOOD);
            for (int x = -5; x <= 5; x += 5) k.col(x, 0, 1, 4, POST);
            k.set(-3, 2, 0, "air").set(2, 2, 0, "air").set(-3, 1, -1, SLAB).set(2, 1, -1, SLAB).set(-3, 1, -2, stair("north")).set(2, 1, -2, stair("north")).set(2, 2, -1, LAMP).box(-5, 1, -5, -2, 3, -5, DRAWERS).box(2, 1, -5, 5, 3, -5, DRAWERS);
            for (int z = 2; z <= 5; z++) k.set(-1, 1, z, RAIL).set(0, 1, z, RAIL);
        });
    }

    private static void scrolls() {
        whole("hod_globe_room", k -> {
            // The Abyss, as far as anybody has been. From the middle down it's bare.
            k.ball(0, 3, 0, 2.3, 2.3, 2.3, "blue_terracotta|light_gray_terracotta|green_terracotta|blue_terracotta");
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 1; y <= 2; y++) if (x * x + z * z + (y - 3) * (y - 3) <= 5.29) k.set(x, y, z, "white_terracotta");
            k.ring(0, 0, 2.7, 3.5, 3, "hall_brass[axis=x]").set(3, 1, 0, BRASS).set(-3, 1, 0, BRASS).set(0, 1, 3, BRASS).set(0, 1, -3, BRASS).set(3, 2, 0, BRASS).set(-3, 2, 0, BRASS).set(0, 2, 3, BRASS).set(0, 2, -3, BRASS);
            for (int c = 0; c < 4; c++) k.col(c % 2 == 0 ? -5 : 5, c < 2 ? -5 : 5, 1, 4, ROLLS);
        });
        whole("hod_drafting_room", k -> {
            for (int x = -4; x <= 2; x += 6) for (int z = -3; z <= 3; z += 3) k.set(x, 1, z, FENCE).set(x + 2, 1, z, FENCE).set(x, 2, z, "hallwood_stairs[facing=north]").set(x + 1, 2, z, "hallwood_stairs[facing=north]").set(x + 2, 2, z, "hallwood_stairs[facing=north]").set(x + 1, 1, z + 1, stair("south"));
            k.col(0, -5, 1, 4, ROLLS).col(-1, -5, 1, 4, ROLLS).col(1, -5, 1, 4, ROLLS).strew(5, 0.08, PAPER);
        });
        whole("hod_plan_chests", k -> {
            for (int x = -5; x <= 3; x += 4) for (int z = -4; z <= 3; z += 4) k.box(x, 1, z, x + 2, 1, z + 1, DRAWERS).box(x, 2, z, x + 2, 2, z + 1, "hallwood_slab");
            k.set(-4, 3, -4, "air").set(0, 1, 5, "air");
        });
        whole("hod_surveyors", k -> {
            // They had the instruments out for the next storey down.
            k.set(0, 1, 0, FENCE).set(0, 2, 0, FENCE).set(0, 3, 0, "hall_brass[axis=x]").set(1, 3, 0, "hall_brass[axis=x]");
            for (int j = -5; j <= 5; j++) if (j != 0) k.set(j, 1, 0, "red_carpet").set(0, 1, j, "red_carpet");
            k.col(-4, -4, 1, 4, "white_wool|red_wool").col(4, 4, 1, 4, "white_wool|red_wool").box(-5, 1, 4, -3, 1, 4, WOOD).set(-4, 2, 4, "brown_wool").set(-5, 2, 4, PAPER).set(4, 1, -4, "barrel[facing=up]").set(5, 1, -4, ROLLS).set(5, 2, -4, ROLLS);
        });
        whole("hod_floor_map", k -> {
            // This storey, on its own floor. The gold one is where you are.
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) k.set(x, 1, z, (x + 5) % 2 == 0 && (z + 5) % 2 == 0 ? "brown_carpet" : (x + 5) % 2 == 0 || (z + 5) % 2 == 0 ? AbyssMap.unit(k.hash(), 740 + x * 16 + z) < 0.45 ? "brown_carpet" : "white_carpet" : "white_carpet");
            k.set(0, 1, 0, "yellow_carpet").box(-5, 1, -5, 5, 1, -5, RAIL).box(-5, 1, 5, 5, 1, 5, RAIL).box(0, 1, 5, 1, 1, 5, "air").box(0, 1, -5, 1, 1, -5, "air");
        });
        whole("hod_self_map", k -> {
            // A model of this room, with a model of the model in it.
            k.box(-2, 1, -2, 2, 1, 2, WOOD).box(-2, 2, -2, 2, 2, 2, WAINSCOT).box(-1, 2, -1, 1, 2, 1, "air").set(0, 2, 2, "air").set(2, 2, 0, "air").loose(0, 2.12, 0, WOOD, 0, 0, 0, 0.6, 0.24, 0.6).loose(0, 2.28, 0, "white_terracotta", 0, 0, 0, 0.14, 0.08, 0.14);
            k.col(-5, -5, 1, 4, ROLLS).col(5, -5, 1, 4, ROLLS).col(-5, 5, 1, 4, ROLLS).col(5, 5, 1, 4, ROLLS);
        });
    }

    private static void lost() {
        whole("hod_seat_of_fire", k -> k.patch(0, 0, 4.4, 0, "coal_block|" + CHAR + "|coal_block").patch(0, 0, 2, 0, "magma_block|coal_block").ball(0, 0, 0, 4.4, 2.2, 4, BURNT + "||" + CHAR + "|").box(-1, 1, -1, 1, 3, 1, "air").set(0, 1, 0, "campfire[lit=false]").strew(6, 0.25, "gray_carpet|pale_ash[layers=2]"));
        whole("hod_burnt_court", k -> {
            k.box(-3, 1, -5, 3, 2, -4, CHAR + "|" + CHAR + "|" + CHAR + "|").box(-3, 3, -4, 3, 3, -4, CHAR + "||").box(-5, 1, 3, -2, 1, 3, CHAR + "||").box(2, 1, 3, 5, 1, 3, CHAR + "||").box(-5, 1, 5, -2, 1, 5, CHAR + "|");
            // His chair didn't burn.
            k.set(0, 3, -5, stair("north")).strew(6, 0.2, "pale_ash[layers=2]|gray_carpet");
        });
        whole("hod_burnt_choir", k -> {
            for (int side = -1; side <= 1; side += 2) for (int z = -4; z <= 4; z++) k.set(side * 3, 1, z, CHAR + "||").set(side * 4, 1, z, CHAR).set(side * 5, 1, z, CHAR).set(side * 5, 2, z, CHAR + "|" + CHAR + "|").set(side * 5, 3, z, CHAR + "||");
            k.set(0, 1, 0, BRASS).set(1, 1, 1, "hall_brass[axis=x]").strew(6, 0.22, "pale_ash[layers=2]|gray_carpet");
        });
        whole("hod_ash_drift", k -> {
            // It drifted in one corner, as snow does.
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                double deep = (x + z + 10) / 20.0 * 3.2 + AbyssMap.unit(k.hash(), 760 + x * 16 + z) * 0.4 - 0.5;
                for (int y = 1; y <= deep + 1; y++) k.set(x, y, z, y <= deep ? "white_concrete_powder|light_gray_concrete_powder|white_concrete_powder" : deep - Math.floor(deep) > 0.25 ? "pale_ash[layers=" + (1 + (int) ((deep - Math.floor(deep)) * 7)) + "]" : "");
            }
            k.col(3, 1, 1, 4, BURNT);
        });
        whole("hod_fallen_ceiling", k -> k.bar(-5, 5, -3, 4, 1, 3, 0, CHAR).bar(-5, 5, 0, 1, 1, 5, 0, CHAR).bar(-1, 5, -5, 5, 1, 0, 0, CHAR).patch(1, 1, 3.4, 1, CHAR + "|" + BURNT + "||").patch(1, 1, 1.6, 2, CHAR + "||").strew(6, 0.25, "pale_ash[layers=3]|gray_carpet"));
        whole("hod_chained_aisle", k -> {
            for (int x = -4; x <= 4; x += 4) {
                k.box(x, 1, -5, x, 4, 5, "archive_shelf|archive_shelf_worn").box(x, 1, 0, x, 4, 0, "air");
                // Every one is chained to its shelf, and the chains are on the outside.
                for (int z = -5; z <= 5; z += 2) if (z != 0) k.col(x + (x > 0 ? -1 : 1), z, 1, 4, CHAIN);
            }
            k.box(-5, 5, -5, -1, 5, 5, LEAD).box(1, 5, -5, 5, 5, 5, LEAD);
        });
        whole("hod_censer_room", k -> {
            for (int c = 0; c < 4; c++) k.col(c % 2 == 0 ? -4 : 4, c < 2 ? -4 : 4, 1, 4, LEAD);
            k.set(0, 5, 0, CHAIN).set(0, 4, 0, CHAIN).set(0, 3, 0, "soul_lantern[hanging=true]").ring(0, 0, 3.4, 4.4, 1, "light_gray_carpet|pale_ash[layers=1]|").set(0, 1, 0, "soul_campfire[lit=true]");
        });
        whole("hod_chained_desk", k -> {
            desk(k, -2, 0);
            k.set(-1, 2, 0, "black_candle[candles=3,lit=true]").set(0, 2, 0, PAPER);
            for (int c = 0; c < 4; c++) k.bar(c % 2 == 0 ? -5 : 5, 5, c < 2 ? -5 : 5, c % 2 == 0 ? -3 : 2, 1, c < 2 ? -1 : 2, 0, "iron_chain[axis=y]");
        });
        whole("hod_endless_stair", k -> {
            // Up to the ceiling, and by the sound of it, on.
            for (int j = 0; j < 5; j++) k.box(-1, 1, 3 - j, 1, j + 1, 3 - j, LEAD).box(-1, j + 1, 3 - j, 1, j + 1, 3 - j, stair("north"));
            k.box(-2, 5, -3, 2, 5, -2, "black_concrete").box(-2, 1, -2, 2, 4, -2, LEAD).col(-2, 3, 1, 3, FENCE).col(2, 3, 1, 3, FENCE);
        });
        whole("hod_lead_vault", k -> {
            String wall = "vault_lead[leaf=false]";
            k.box(-4, 0, -4, 4, 0, 4, wall).box(-4, 1, -4, 4, 4, 4, wall).box(-3, 1, -3, 3, 4, 3, "air").box(-4, 5, -4, 4, 5, 4, wall).box(-1, 1, 4, 1, 3, 4, "vault_door[slot=false]").set(0, 2, 4, "vault_door[slot=true]");
            k.box(-3, 1, -3, -3, 3, 3, OLD).box(3, 1, -3, 3, 3, 3, OLD).box(-1, 1, -3, 1, 1, -3, "diamond_ore|gold_ore|raw_gold_block").set(0, 2, -3, "soul_lantern").set(-1, 2, -3, PAPER).chest(0, 1, -2, Direction.SOUTH, "hod_sealed");
        });
    }

    // ---- The little scenes ----

    private static void scenes() {
        whole("hod_warm_cup", k -> desk(k, -2, 0).set(-1, 2, 0, LAMP).loose(0.2, 2.13, 0.1, "white_terracotta", 0, 0, 0, 0.24, 0.26, 0.24).loose(0.2, 2.25, 0.1, "brown_terracotta", 0, 0, 0, 0.18, 0.04, 0.18).show(-0.3, 2.04, 0.2, "book", 20, 90, 0, 0.5).set(0, 1, 1, stair("south")));
        whole("hod_one_gap", k -> k.box(-3, 1, 0, 3, 4, 0, "archive_shelf").set(1, 4, 0, "archive_shelf_empty").col(1, 1, 1, 4, "ladder[facing=south]").show(2.2, 1.05, 2, "book", 40, 90, 0, 0.6));
        whole("hod_rattling_book", k -> k.set(0, 1, 0, LEAD).loose(0, 2.12, 0, "brown_terracotta", 14, 0, 0, 0.6, 0.22, 0.8).loose(0, 2.12, 0, "iron_block", 14, 0, 0, 0.12, 0.27, 0.86).loose(0, 2.12, 0, "iron_block", 14, 0, 0, 0.66, 0.27, 0.12).set(-1, 1, 0, CHAIN).set(1, 1, 0, CHAIN));
        whole("hod_wastepaper", k -> desk(k, -2, -1).set(2, 1, 1, "composter[level=6]").strew(4, 0.3, PAPER).show(1.4, 1.05, 2, "map", 30, 90, 0, 0.5));
        whole("hod_two_clocks", k -> k.box(-2, 1, 0, 2, 4, 0, WAINSCOT).loose(-1, 3, 0.55, "white_terracotta", 0, 0, 0, 0.9, 0.9, 0.1).show(-1, 3, 0.64, "clock", 0, 0, 0, 0.9).loose(1, 3, 0.55, "white_terracotta", 0, 0, 0, 0.9, 0.9, 0.1).show(1, 3, 0.64, "clock", 0, 0, 48, 0.9));
        whole("hod_spectacles", k -> desk(k, -2, 0).loose(-0.4, 2.1, 0, "light_blue_stained_glass", 10, 0, 0, 0.18, 0.18, 0.03).loose(-0.12, 2.1, -0.05, "light_blue_stained_glass", 10, 0, 0, 0.18, 0.18, 0.03).loose(-0.26, 2.12, 0.02, "gold_block", 10, 0, 0, 0.12, 0.03, 0.03));
        whole("hod_spilled_ink", k -> desk(k, -2, 0).loose(0.1, 2.1, 0, "black_terracotta", 0, 0, 90, 0.18, 0.24, 0.18).loose(0.5, 2.01, 0.1, "black_concrete", 20, 0, 0, 0.7, 0.02, 0.5).loose(1, 1.02, 0.9, "black_concrete", 50, 0, 0, 0.9, 0.03, 0.7).loose(1.5, 1.02, 1.5, "black_concrete", 10, 0, 0, 0.5, 0.03, 0.4));
        whole("hod_chair_to_wall", k -> k.box(-2, 2, -1, 2, 4, -1, "hall_plaster").box(-2, 1, -1, 2, 1, -1, WAINSCOT).set(0, 1, 0, stair("south")).strew(2, 0.1, PAPER));
        whole("hod_false_door", k -> k.box(-2, 1, 0, 2, 1, 0, WAINSCOT).box(-2, 2, 0, 2, 4, 0, "hall_plaster").box(-1, 1, 0, -1, 3, 0, POST).box(1, 1, 0, 1, 3, 0, POST).set(0, 1, 0, "dark_oak_door[facing=north,half=lower]").set(0, 2, 0, "dark_oak_door[facing=north,half=upper]").set(0, 3, 0, WOOD).box(-1, 1, -1, 1, 3, -1, "hall_plaster"));
        whole("hod_tube_capsule", k -> k.col(0, -1, 2, 5, BRASS).set(0, 1, -1, WOOD).set(0, 2, -1, "hall_brass[axis=z]").loose(0.1, 1.14, 0.4, "gold_block", 30, 90, 0, 0.24, 0.6, 0.24).show(0.6, 1.05, 0.9, "paper", 50, 90, 0, 0.5));
        whole("hod_pressed_flower", k -> desk(k, -2, 0).loose(-0.4, 2.06, 0, "white_terracotta", 8, 0, 0, 0.9, 0.06, 0.6).loose(-0.4, 2.1, 0, "brown_terracotta", 8, 0, 0, 0.05, 0.04, 0.62).show(-0.62, 2.11, 0, "poppy", 30, 90, 0, 0.4));
        whole("hod_city_seal", k -> desk(k, -2, 0).loose(-0.2, 2.04, 0, "white_terracotta", -6, 0, 0, 0.6, 0.03, 0.8).loose(0, 2.08, 0.2, "red_concrete", 0, 0, 0, 0.2, 0.05, 0.2).loose(0, 2.12, 0.2, "gold_block", 45, 0, 0, 0.1, 0.03, 0.1).set(1, 2, 0, "red_candle[candles=1]"));
        whole("hod_judges_wig", k -> k.set(0, 1, 0, POST).loose(0, 2.3, 0, WOOD, 0, 0, 0, 0.3, 0.6, 0.3).loose(0, 2.62, -0.05, "white_wool", 0, 0, 0, 0.56, 0.32, 0.56).loose(-0.28, 2.36, -0.05, "white_wool", 0, 0, 0, 0.16, 0.6, 0.4).loose(0.28, 2.36, -0.05, "white_wool", 0, 0, 0, 0.16, 0.6, 0.4));
        whole("hod_half_globe", k -> k.set(0, 1, 0, FENCE).loose(0, 2.55, 0, "white_terracotta", 20, 0, 0, 0.7, 0.7, 0.7).loose(0, 2.72, 0, "blue_terracotta", 20, 0, 0, 0.73, 0.38, 0.73).loose(0, 2.55, 0, "gold_block", 20, 0, 24, 0.06, 1.1, 0.06));
        whole("hod_stub_count", k -> desk(k, -2, 0).set(-1, 2, 0, "candle[candles=4]").set(0, 2, 0, "candle[candles=4]").set(1, 1, -1, "candle[candles=4]").set(2, 1, -1, "candle[candles=3]").set(-1, 1, -1, "candle[candles=4]").set(0, 1, -1, "candle[candles=4]").set(-3, 1, 1, "candle[candles=2,lit=true]"));
        whole("hod_backward_type", k -> {
            table(k, -2, 2, 0);
            for (int j = 0; j < 9; j++) k.loose(-0.9 + j * 0.2, 2.08, 0, j == 6 ? "hallwood_planks" : "iron_block", 0, 0, 0, 0.15, j == 6 ? 0.04 : 0.16, 0.24);
            k.set(-2, 1, -1, DRAWERS).set(2, 1, -1, DRAWERS);
        });
        whole("hod_bricked_window", k -> k.box(-3, 1, 0, 3, 4, 0, WAINSCOT).box(-1, 2, 0, 1, 4, 0, "stone_bricks|cracked_stone_bricks|stone_bricks").box(-2, 2, 0, -2, 4, 0, POST).box(2, 2, 0, 2, 4, 0, POST).set(1, 4, 0, "hall_window[lit=true]").box(-1, 1, 1, 1, 1, 1, stair("north")));
        whole("hod_last_reader", k -> table(k, -2, 2, -1).set(0, 2, -1, "reading_lamp[lit=true]").set(0, 1, 0, SEAT).stand(0, 1.1, 0.1, 180, true, "minecraft:skeleton_skull", "minecraft:leather_chestplate", "", "", "minecraft:book").show(-1, 2.05, -1, "book", 10, 90, 0, 0.6));
        whole("hod_book_lift", k -> k.box(-1, 1, -1, 1, 5, 1, WAINSCOT).col(0, 0, 1, 5, "air").box(0, 1, 1, 0, 3, 1, "air").set(0, 1, 0, SLAB).col(0, 0, 3, 5, CHAIN).set(0, 2, 0, "archive_shelf").set(1, 3, 2, "air"));
        whole("hod_paper_nest", k -> {
            // Hung from the ceiling, as wasps make them, in layers of chewed pages.
            double[] wide = {0.5, 0.95, 1.3, 1.45, 1.35, 1.05, 0.65};
            for (int j = 0; j < wide.length; j++)
                for (int a = 0; a < 2; a++) k.loose(0, 4.85 - j * 0.24, 0, (j + a) % 3 == 0 ? "light_gray_wool" : "white_wool", j * 17 + a * 45, 0, 0, wide[j], 0.25 - a * 0.02, wide[j]);
            k.loose(0, 3.27, 0, "black_concrete", 10, 0, 0, 0.22, 0.04, 0.22).show(0.9, 1.05, 0.6, "paper", 25, 90, 0, 0.6).strew(3, 0.2, PAPER);
        });
        whole("hod_drip_bucket", k -> k.set(0, 1, 0, "water_cauldron[level=3]").loose(0, 4.96, 0, "brown_terracotta", 20, 0, 0, 1.4, 0.06, 1.1).set(1, 1, 1, PAPER).set(-1, 1, 1, "cauldron"));
        whole("hod_chess_game", k -> {
            table(k, -1, 1, 0).set(0, 1, 1, stair("south")).set(0, 1, -1, stair("north"));
            k.loose(0, 2.03, 0, "white_terracotta", 0, 0, 0, 0.9, 0.06, 0.9).loose(-0.2, 2.18, 0.1, "black_concrete", 0, 0, 0, 0.12, 0.26, 0.12).loose(0.1, 2.14, -0.2, "white_concrete", 0, 0, 0, 0.12, 0.2, 0.12).loose(0.32, 2.1, 0.3, "white_concrete", 0, 0, 90, 0.12, 0.26, 0.12);
        });
        whole("hod_mouse_hole", k -> k.box(-2, 1, 0, 2, 3, 0, WAINSCOT).loose(0, 1.18, 0.5, "black_concrete", 0, 0, 0, 0.4, 0.36, 0.04).show(0.5, 1.05, 1, "bread", 20, 90, 0, 0.3).loose(-0.6, 1.05, 0.9, "white_wool", 40, 0, 0, 0.16, 0.08, 0.26));
        whole("hod_stopped_broom", k -> {
            for (int x = -4; x <= 0; x++) for (int z = -3; z <= 3; z++) k.set(x, 1, z, x == 0 ? "loose_paper" : "");
            k.set(1, 1, 0, POST).loose(0.35, 1.9, 0.5, "stripped_oak_wood", 0, 0, -14, 0.08, 1.7, 0.08).loose(0.12, 1.15, 0.5, "hay_block", 0, 0, -14, 0.5, 0.36, 0.2);
        });
        whole("hod_umbrella_stand", k -> k.set(0, 1, 0, "cauldron").loose(0.1, 2.1, 0, "black_wool", 0, 6, 8, 0.16, 1.1, 0.16).loose(-0.2, 2, 0.1, "red_wool", 0, -8, -6, 0.16, 1, 0.16).loose(0.02, 2.76, 0.06, WOOD, 0, 6, 8, 0.05, 0.4, 0.05).set(2, 1, 0, "air"));
        whole("hod_left_hat", k -> k.col(0, 0, 1, 2, FENCE).set(0, 3, 0, FENCE).loose(0, 4.06, 0, "black_wool", 8, 0, 6, 0.7, 0.06, 0.7).loose(0, 4.24, 0, "black_wool", 8, 0, 6, 0.4, 0.34, 0.4).loose(0.3, 2.6, 0.2, "brown_wool", 0, 0, 4, 0.5, 1.4, 0.3));
        whole("hod_tea_for_two", k -> {
            table(k, -1, 1, 0).set(-2, 1, 0, stair("west")).set(2, 1, 0, stair("east")).set(0, 2, 0, "white_carpet");
            for (int side = -1; side <= 1; side += 2) k.loose(side * 0.7, 2.2, 0, "white_terracotta", 0, 0, 0, 0.2, 0.2, 0.2);
            k.loose(0, 2.26, 0, "light_blue_terracotta", 0, 0, 0, 0.36, 0.34, 0.36);
        });
        whole("hod_book_tower", k -> k.col(0, 0, 1, 4, "archive_shelf_worn").set(1, 1, 0, "archive_shelf_worn").set(0, 1, 1, OLD).loose(0.1, 5.2, 0, "red_terracotta", 30, 0, 0, 0.7, 0.2, 0.5).loose(0, 5.4, 0, "blue_terracotta", 70, 0, 0, 0.6, 0.18, 0.46).set(2, 1, 1, stair("south")).strew(3, 0.15, PAPER));
        whole("hod_pinned_moth", k -> k.box(-1, 1, 0, 1, 3, 0, WAINSCOT).loose(0, 2.6, 0.54, "white_terracotta", 0, 0, 0, 1.4, 1, 0.06).loose(-0.24, 2.64, 0.6, "orange_wool", 0, 0, 22, 0.44, 0.32, 0.03).loose(0.24, 2.64, 0.6, "orange_wool", 0, 0, -22, 0.44, 0.32, 0.03).loose(0, 2.56, 0.62, "brown_wool", 0, 0, 0, 0.08, 0.46, 0.06));
        whole("hod_half_letter", k -> desk(k, -2, 0).set(-1, 2, 0, LAMP).show(0.1, 2.05, 0.1, "paper", 10, 90, 0, 0.7).show(0.5, 2.1, 0, "feather", 60, 90, 0, 0.6).strew(3, 0.12, PAPER));
        whole("hod_key_on_nail", k -> k.box(-2, 1, 0, 2, 1, 0, WAINSCOT).box(-2, 2, 0, 2, 4, 0, "hall_plaster").loose(0, 3.1, 0.54, "iron_block", 0, 0, 0, 0.06, 0.06, 0.12).show(0, 2.8, 0.58, "trial_key", 0, 0, 45, 0.6));
        whole("hod_fallen_shelf", k -> k.box(-3, 1, 0, 2, 1, 1, "archive_shelf_empty|archive_shelf_worn").box(-3, 2, 0, -1, 2, 0, "archive_shelf_empty").strew(5, 0.35, PAPER).show(1, 1.05, 2.4, "book", 40, 90, 0, 0.6).show(-1.4, 1.05, 2.8, "book", 130, 90, 0, 0.6));
        whole("hod_night_cot", k -> k.set(0, 1, 0, "brown_bed[facing=north,part=foot]").set(0, 1, -1, "brown_bed[facing=north,part=head]").set(1, 1, -1, WOOD).set(1, 2, -1, "candle[candles=1,lit=true]").box(-2, 1, -2, 2, 2, -2, BOOKS).show(1, 1.05, 0.6, "book", 20, 90, 0, 0.5));
        whole("hod_bookmould", k -> k.box(-2, 1, 0, 2, 3, 0, OLD).set(-1, 4, 0, "brown_mushroom").set(1, 4, 0, "red_mushroom").set(-2, 1, 1, "brown_mushroom").set(1, 1, 1, "moss_carpet").set(0, 1, 1, "brown_mushroom").strew(3, 0.25, "moss_carpet|brown_mushroom|"));
        whole("hod_measuring_tape", k -> {
            // It goes out of the door, and it's still taut.
            k.loose(0, 1.2, 0, "gold_block", 0, 0, 0, 0.4, 0.4, 0.3).loose(0, 1.05, 3, "yellow_wool", 0, 0, 0, 0.12, 0.02, 6).show(0.6, 1.05, 0.2, "paper", 20, 90, 0, 0.5);
        });
        whole("hod_stopped_wall", k -> k.box(-3, 1, 0, 3, 1, 0, "stone_bricks").box(-3, 2, 0, 1, 2, 0, "stone_bricks").box(-3, 3, 0, -1, 3, 0, "stone_bricks").set(2, 1, 1, "stone_bricks").set(3, 1, 1, "stone_bricks").set(1, 1, 2, "cauldron").show(0.8, 1.05, 1.2, "iron_shovel", 50, 90, 0, 0.7).box(-2, 1, -1, 2, 1, -1, "air"));
    }
}
