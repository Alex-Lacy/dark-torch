package darktorch.garden.makeshift.game;

import static darktorch.garden.makeshift.game.GameTests.*;

import darktorch.ModBlocks;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Hearts;
import darktorch.abyss.Kingdom;
import darktorch.abyss.Slabs;
import darktorch.fight.Lilith;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.StackRules.Answer;
import darktorch.garden.makeshift.game.StackRules.Built;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That every belly answers a foot as it should, that twelve can stand and only just, and that each crew is where it is at home while somebody is by. */
final class StackTwoTests {
    private StackTwoTests() {}

    private static final Block W = Blocks.WOOL.white(), IRON = Blocks.IRON_BLOCK, PLANKS = Blocks.OAK_PLANKS;
    private static final List<Family> OVERWORLD = List.of(Family.DARK, Family.WOOL, Family.HAY, Family.METAL, Family.ICE, Family.WOOD, Family.SLIME, Family.GLASS, Family.LOOSE, Family.STONE);
    private static final List<Family> FLOORS = List.of(Family.GILT, Family.ASH, Family.STAR, Family.NIGHT, Family.MERCY, Family.WRATH, Family.LAUREL, Family.PAPER, Family.DREAM, Family.KINGDOM);

    static void register(RegisterGameTestsEvent event) {
        add(event, "every_belly_answers", 40, StackTwoTests::answers);
        add(event, "bearing_and_steadying", 40, StackTwoTests::bearing);
        add(event, "fewest_friendships_for_twelve", 400, StackTwoTests::fewest);
        add(event, "friendship_alone_is_not_enough", 400, StackTwoTests::friendshipAlone);
        add(event, "twelve_with_kingdom_climb_and_hold", 6000, h -> twelve(h, Twelve.KINGDOM));
        add(event, "twelve_from_the_overworld_climb_and_hold", 6000, h -> twelve(h, Twelve.OVERWORLD));
        add(event, "twelve_strangers_fall", 6000, StackTwoTests::strangers);
        add(event, "last_summit_needs_all_twelve", 40, StackTwoTests::last);
        add(event, "last_twelve_do_as_the_lowest_does", 700, StackTwoTests::asOne);
        add(event, "friends_hoist_and_hold_on", 500, StackTwoTests::hoists);
        add(event, "glass_steps_out_from_under_hard_feet", 500, StackTwoTests::glass);
        add(event, "paper_slips_out_under_three", 500, StackTwoTests::paper);
        add(event, "wrath_is_too_hot_even_for_a_friend", 400, StackTwoTests::wrath);
        add(event, "laurel_climbs_straight_back_once", 500, StackTwoTests::laurel);
        add(event, "laurel_hops_up_past_a_dark_one", 500, StackTwoTests::laurelPast);
        add(event, "mercy_is_slippery", 400, StackTwoTests::mercy);
        add(event, "slime_holds_anyone", 400, StackTwoTests::slime);
        add(event, "climb_again_in_the_same_order", 1200, StackTwoTests::order);
        add(event, "coming_down_from_twelve_is_no_fall", 400, StackTwoTests::down);
        for (int k = 4; k <= 6; k++) {
            int which = k;
            add(event, "crew_" + k + "_stands_clean", 5000, h -> crewStands(h, which));
            add(event, "crew_" + k + "_is_beaten", 5000, h -> crewFight(h, which, true));
            add(event, "crew_" + k + "_is_not_beaten_by_less", 5000, h -> crewFight(h, which, false));
        }
        add(event, "crew_refuses_with_a_shake", 100, StackTwoTests::refuses);
        add(event, "crew_is_whole_or_not_there", 200, StackTwoTests::whole);
        add(event, "crew_goes_with_whoever_it_was_there_for", 20000, StackTwoTests::goes);
        add(event, "crew_of_malkuth_is_away_while_lilith_is_up", 20000, StackTwoTests::lilith);
        add(event, "crew_places_come_from_the_seed", 60, StackTwoTests::places);
        add(event, "crew_places_have_room", 60, StackTwoTests::room);
        add(event, "crew_places_are_kept", 40, StackTwoTests::kept);
        add(event, "crew_by_the_first_lamp_found", 100, h -> lamp(h, 4));
        add(event, "crew_by_the_keepers_fire", 100, h -> lamp(h, 6));
        add(event, "crew_lamps_are_only_camps", 400, StackTwoTests::camps);
        add(event, "one_points_for_the_whole_yard", 1200, StackTwoTests::points);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        GameTests.add(event, "stacktwo_" + name, ticks, body);
    }

    // ---- The rules ----

    private static Built belly(Family f) {
        return new Built(Family.METAL, f, Family.WOOL);
    }

    private static Built feet(Family f) {
        return new Built(f, Family.METAL, Family.WOOL);
    }

    private static void answers(GameTestHelper h) {
        var grips = List.of(Family.HAY, Family.WOOL, Family.DARK, Family.SLIME, Family.MERCY);
        var hard = List.of(Family.METAL, Family.STONE, Family.NIGHT, Family.WRATH, Family.GILT, Family.KINGDOM);
        for (Family on : Family.values()) for (Family by : Family.values()) for (int many = 1; many <= 4; many++) for (boolean friend : new boolean[] {false, true}) {
            Answer want = switch (on) {
                case METAL, WOOD, GILT, LOOSE, ASH, STAR, NIGHT, LAUREL, DREAM, KINGDOM -> Answer.STEADY;
                case STONE -> many > 2 ? Answer.FALLS_APART : Answer.STEADY;
                case HAY -> Answer.SNEEZES;
                case WOOL -> friend ? Answer.STEADY : Answer.BOINGS;
                case ICE, MERCY -> friend || grips.contains(by) ? Answer.STEADY : Answer.SLIDES;
                case DARK -> friend ? Answer.STEADY : Answer.DROPS;
                case SLIME -> Answer.STICKS;
                case GLASS -> !friend && hard.contains(by) ? Answer.STEPS_OUT : Answer.STEADY;
                case WRATH -> hard.contains(by) ? Answer.STEADY : Answer.TOO_HOT;
                case PAPER -> many > 2 ? Answer.STEPS_OUT : Answer.STEADY;
            };
            Answer is = StackRules.answer(belly(on), feet(by), many, friend);
            check(h, is == want, on + " under " + by + ", " + many + " on it" + (friend ? ", friends" : "") + ", should be " + want + " and is " + is);
        }
        h.succeed();
    }

    private static void bearing(GameTestHelper h) {
        check(h, belly(Family.KINGDOM).bears() == 48 && belly(Family.METAL).bears() == 36 && belly(Family.NIGHT).bears() == 33, "kingdom should bear four times its feet and belly, and the rest three");
        Built metal = belly(Family.METAL), loose = belly(Family.LOOSE), wood = belly(Family.WOOD), wool = new Built(Family.WOOL, Family.WOOL, Family.WOOL), night = belly(Family.NIGHT);
        check(h, StackRules.sway(List.of(wood, metal)) == 1 && StackRules.sway(List.of(loose, wood, metal)) == 0, "a loose belly should steady a wooden one");
        Built plank = new Built(Family.WOOL, Family.WOOD, Family.WOOL);
        check(h, StackRules.sway(List.of(loose, loose, plank, plank, wool)) == 1, "but only once for the whole stack");
        check(h, StackRules.sway(List.of(metal, wood, loose)) == 1, "and not when nobody stands on it");
        check(h, StackRules.sway(List.of(loose, wool)) == 0, "a sway should never be less than none");
        // Thirteen on six, and then as seven.
        check(h, StackRules.sway(List.of(wool, metal)) == 7 && StackRules.sway(List.of(wool, metal), false, true) == 1, "one that holds on should count for half, rounded up");
        check(h, StackRules.sway(List.of(wool, metal), true, false) == 7, "the lowest has nobody to hold on to");
        check(h, StackRules.weight(List.of(wool, metal)) == 16, "but weighs what it weighs");
        check(h, StackRules.shoved(List.of(metal, wool), 4) == 4 && StackRules.shoved(List.of(night, wool), 4) == 2 && StackRules.shoved(List.of(night, night, night), 4) == 2, "night should halve a shove, once");
        // The two that are known to stand, and that every friendship in them is needed.
        for (Block[][] each : new Block[][][] {Twelve.KINGDOM, Twelve.OVERWORLD}) {
            List<Built> all = Twelve.built(each);
            boolean[] holds = Twelve.holds(each);
            check(h, StackRules.clean(all, holds), "these twelve should stand clean, and sway " + StackRules.sway(all, holds));
            check(h, StackRules.weight(all) == (each == Twelve.KINGDOM ? 85 : 78), "they weigh " + StackRules.weight(all));
            for (int i = 0; i < holds.length; i++) if (holds[i]) {
                boolean[] less = holds.clone();
                less[i] = false;
                check(h, !StackRules.clean(all, less), "without number " + i + "'s hold they shouldn't");
            }
        }
        h.succeed();
    }

    // ---- What can be built ----

    /** Of stacks that are alike in all that matters to whoever goes under them, only the lightest count: what the rest of it weighs on the one below, and the lowest of it by itself. */
    private record Alike(int friendships, int feet, int others, int sway, boolean loose) {}

    private static final Family[] LIKE = {Family.WOOL, Family.METAL, Family.WOOD};

    private static int like(Family feet) {
        return StackRules.grips(feet) ? 0 : StackRules.hard(feet) ? 1 : 2;
    }

    /** Built from the top down out of every body there is of these families, with a head of the lightest: the fewest friendships a stack of each height needs that sways no more than this. Shorter than thirteen, and as tall as they go. */
    private static List<Integer> fewest(List<Family> of, int most) {
        List<Built> bodies = new ArrayList<>();
        for (Family f : of) for (Family b : of) bodies.add(new Built(f, b, Family.WOOL));
        List<Integer> each = new ArrayList<>(List.of(0));
        Map<Alike, List<int[]>> now = new HashMap<>();
        for (Built b : bodies) lightest(now, new Alike(0, like(b.feet()), 0, 0, false), 0, b.weight());
        for (int above = 1; above < Stack.MOST; above++) {
            Map<Alike, List<int[]>> next = new HashMap<>();
            for (var e : now.entrySet()) for (int hold = 0; hold < 2; hold++) for (Built b : bodies) {
                Alike a = e.getKey();
                if (!lets(b, a, above, hold == 1)) continue;
                for (int[] w : e.getValue()) {
                    int weighs = w[0] + (hold == 1 ? (w[1] + 1) / 2 : w[1]), sway = a.sway + Math.max(0, weighs - b.bears()) + (b.belly() == Family.WOOD ? 1 : 0);
                    if (sway > most + StackRules.STEADIES) continue;
                    lightest(next, new Alike(a.friendships + hold, like(b.feet()), a.others | 1 << a.feet, sway, a.loose || b.belly() == Family.LOOSE), weighs, b.weight());
                }
            }
            now = next;
            int least = Integer.MAX_VALUE;
            for (Alike a : now.keySet()) if (a.sway - (a.loose ? StackRules.STEADIES : 0) <= most) least = Math.min(least, a.friendships);
            if (least == Integer.MAX_VALUE) break;
            each.add(least);
        }
        return each;
    }

    private static void lightest(Map<Alike, List<int[]>> all, Alike a, int rest, int lowest) {
        List<int[]> known = all.computeIfAbsent(a, k -> new ArrayList<>());
        for (int[] w : known) if (w[0] <= rest && w[1] <= lowest) return;
        known.removeIf(w -> w[0] >= rest && w[1] >= lowest);
        known.add(new int[] {rest, lowest});
    }

    /** Whether all of them could have climbed up past this one, or onto it. */
    private static boolean lets(Built b, Alike a, int above, boolean hold) {
        if (!StackRules.answer(b, feet(LIKE[a.feet]), 1, hold).stays()) return false;
        for (int k = 0; k < LIKE.length; k++) if ((a.others >> k & 1) != 0 && !StackRules.answer(b, feet(LIKE[k]), above, false).stays()) return false;
        return true;
    }

    private static int alone(List<Integer> fewest) {
        return (int) fewest.stream().filter(n -> n == 0).count();
    }

    private static void fewest(GameTestHelper h) {
        List<Integer> over = fewest(OVERWORLD, 0);
        check(h, alone(over) == 8, "with no friends the tallest from the overworld should be eight, and is " + alone(over));
        check(h, over.size() == 12 && over.getLast() == 10, "twelve from the overworld should need ten friendships: " + over);
        List<Integer> stands = fewest(OVERWORLD, (int) StackRules.TOPPLES);
        check(h, stands.size() == 12 && stands.getLast() == 8, "or eight only to stand: " + stands);
        for (Family f : FLOORS) {
            List<Family> with = new ArrayList<>(OVERWORLD);
            with.add(f);
            List<Integer> all = fewest(with, 0);
            check(h, all.size() == 12 && all.getLast() == (f == Family.KINGDOM ? 6 : 10), "with " + f + " it should be " + (f == Family.KINGDOM ? 6 : 10) + ": " + all);
            if (f == Family.KINGDOM) check(h, alone(all) == 9 && fewest(with, (int) StackRules.TOPPLES).getLast() == 5, "with kingdom, nine without a friend, and five to stand");
        }
        List<Family> every = new ArrayList<>(OVERWORLD);
        every.addAll(FLOORS);
        List<Integer> all = fewest(every, 0), only = fewest(every, (int) StackRules.TOPPLES);
        check(h, alone(all) == 9 && all.getLast() == 6 && only.getLast() == 5, "with everything, nine, six and five: " + all + " and " + only);
        org.slf4j.LoggerFactory.getLogger("makeshift").info("Fewest friendships by height: overworld {} clean, {} standing; everything {} clean, {} standing", over, stands, all, only);
        h.succeed();
    }

    /** Twelve thrown together out of anything from the overworld, everybody friends with everybody. */
    private static void friendshipAlone(GameTestHelper h) {
        Random random = new Random(12);
        boolean[] holds = new boolean[Stack.MOST];
        Arrays.fill(holds, 1, holds.length, true);
        int light = 0;
        for (int n = 0; n < 200_000; n++) {
            List<Built> all = new ArrayList<>();
            for (int i = 0; i < Stack.MOST; i++) all.add(new Built(OVERWORLD.get(random.nextInt(10)), OVERWORLD.get(random.nextInt(10)), OVERWORLD.get(random.nextInt(10))));
            if (StackRules.sway(all, holds) > StackRules.TOPPLES) continue;
            light++;
            // Even if each held on to everyone it passed.
            boolean up = true;
            for (int top = 1; top < all.size() && up; top++) for (int i = 0; i < top && up; i++) up = StackRules.answer(all.get(i), all.get(top), top - i, true).stays();
            check(h, !up && !StackRules.stands(all, holds), "friendship alone shouldn't hold twelve up: " + all);
        }
        org.slf4j.LoggerFactory.getLogger("makeshift").info("Of 200000 random twelves, all friends, {} could have borne their own weight and none could have been climbed", light);
        h.succeed();
    }

    // ---- Twelve, climbing ----

    /** What has gone on lately with some of them, for a test that fails to tell. */
    private static java.util.function.Supplier<String> watch(GameTestHelper h, java.util.function.Supplier<List<Makeshift>> who) {
        java.util.ArrayDeque<String> lately = new java.util.ArrayDeque<>();
        String[] last = {""};
        long from = h.getLevel().getGameTime();
        h.onEachTick(() -> {
            StringBuilder b = new StringBuilder();
            Stack was = null;
            for (Makeshift m : who.get()) {
                Stack s = Stack.of(m);
                if (s != null && s != was) b.append("[").append(s.size()).append(" sway ").append(Math.round(s.sway())).append(s.climber == null ? "" : " climber").append("] ");
                was = s;
                b.append(m.isRemoved() ? "gone" : "" + m.act()).append(s == null ? "" : "^").append(Stack.fallen(m) ? "f" : "").append(Stack.aside(m) ? "a" : "").append(Order.of(m) == null ? "" : "o").append(m.onGround() ? " " : "~ ");
            }
            if (b.toString().equals(last[0])) return;
            last[0] = b.toString();
            lately.add(h.getLevel().getGameTime() - from + ": " + b);
            if (lately.size() > 40) lately.removeFirst();
        });
        return () -> " " + String.join(" / ", lately);
    }

    private static List<Makeshift> put(GameTestHelper h, ServerPlayer p, Block[][] bodies, boolean friends, double x) {
        return Twelve.put(h.getLevel(), bodies, friends, p.getUUID(), h.absoluteVec(new Vec3(x, 3, 4.5)), -90);
    }

    /** Somebody at the side, whose they are, looking the other way. */
    private static ServerPlayer by(GameTestHelper h) {
        ServerPlayer p = player(h, 9, 0.5);
        lookAt(p, p.getEyePosition().add(0, 0, -5));
        return p;
    }

    private static void twelve(GameTestHelper h, Block[][] bodies) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, bodies, true, 13);
        check(h, all.size() == 12, "there should be twelve");
        Twelve.climb(all);
        double[] worst = {0};
        int[] held = {0};
        h.onEachTick(() -> {
            Stack s = Stack.of(all.getFirst());
            if (s == null || s.size() < 12) return;
            worst[0] = Math.max(worst[0], StackRules.sway(s.built(), holds(s)));
            held[0]++;
        });
        h.succeedWhen(() -> {
            Stack s = Stack.of(all.getFirst());
            for (Makeshift m : all) check(h, m.star() && m.starLast(), "twelve should have stood and bowed, and " + (s == null ? "nobody" : "" + s.size()) + " stand");
            check(h, s != null && s.members.equals(all) && worst[0] == 0, "in the order they were put, without a sway, and it was " + worst[0]);
            check(h, held[0] >= Stack.HOLDS, "for ten seconds, and stood " + held[0]);
            for (Makeshift m : all) check(h, Records.of(m).star && Records.of(m).starLast && Records.of(m).tallestStack == 12, "each should have it on record");
            for (int i = 1; i < 12; i++) check(h, s.holds(i) == Twelve.holds(bodies)[i], "number " + i + (s.holds(i) ? " shouldn't" : " should") + " hold on");
            leave(p);
        });
    }

    private static boolean[] holds(Stack s) {
        boolean[] all = new boolean[s.size()];
        for (int i = 0; i < all.length; i++) all[i] = s.holds(i);
        return all;
    }

    /** The same blocks as those that stand, and nobody knows anybody. They can't get up there, and couldn't stay. */
    private static void strangers(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, Twelve.OVERWORLD, false, 13);
        Twelve.climb(all);
        int[] tall = {0}, slips = {0};
        boolean[] was = {false};
        h.onEachTick(() -> {
            if (Stack.of(all.getFirst()) instanceof Stack s) tall[0] = Math.max(tall[0], s.size());
            // Iron feet on ice.
            boolean slid = Stack.fallen(all.get(2));
            if (slid && !was[0]) slips[0]++;
            was[0] = slid;
        });
        h.runAfterDelay(1500, () -> {
            check(h, slips[0] >= 3, "the third should have slid off the second time and again, and did " + slips[0] + " times");
            check(h, tall[0] < 12, "twelve strangers shouldn't stand");
            check(h, Order.of(all.get(2)) == null, "and nobody should go on waiting for it");
            for (Makeshift m : all) {
                check(h, !m.starLast(), "nobody should have a star for that");
                m.discard();
            }
            List<Makeshift> put = put(h, p, Twelve.OVERWORLD, false, 13);
            Stack s = stack(put);
            check(h, s.sway() > StackRules.TOPPLES, "put up there by hand they should sway too much, and sway " + s.sway());
            h.runAfterDelay(120, () -> {
                check(h, s.over(), "and come down");
                leave(p);
                h.succeed();
            });
        });
    }

    private static Stack stack(List<Makeshift> all) {
        Stack s = new Stack(all.getFirst());
        for (int i = 1; i < all.size(); i++) s.add(all.get(i), i);
        return s;
    }

    private static void last(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, Twelve.KINGDOM, true, 13);
        Stack s = stack(all);
        check(h, s.last(), "one player's twelve, one from each country, should be the last summit");
        var top = Records.of(all.getLast());
        top.from = 0;
        check(h, !s.last(), "two from one country shouldn't");
        top.from = -1;
        check(h, !s.last(), "nor one from nowhere");
        top.from = 11;
        top.owner = java.util.UUID.randomUUID();
        check(h, !s.last(), "nor one that is somebody else's");
        top.owner = p.getUUID();
        check(h, s.last() && s.sway() == 0, "and as it was, it should be again");
        leave(p);
        h.succeed();
    }

    private static void asOne(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, Twelve.KINGDOM, true, 13);
        for (Makeshift m : all) m.born(0, Habits.HUMS);
        all.getFirst().born(0, Habits.STANDS_ON_ONE);
        Stack s = stack(all);
        var watch = watch(h, () -> all);
        h.succeedWhen(() -> {
            check(h, all.stream().allMatch(Makeshift::starLast) && !s.parading(), "they should have bowed" + watch.get());
            for (Makeshift m : all) check(h, m.act() == PlayActs.HABIT + Habits.STANDS_ON_ONE, "all twelve should do as the lowest was born to, and one does " + m.act());
            check(h, s.size() == 12 && !s.over(), "and still stand");
            leave(p);
        });
    }

    // ---- What each belly does ----

    private static List<Makeshift> two(GameTestHelper h, ServerPlayer p, Block under, Block feet, Block belly, boolean friends) {
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, under, W}, {feet, belly, W}}, friends, 9);
        Twelve.climb(all);
        return all;
    }

    private static void hoists(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, IRON, W}, {W, IRON, W}, {W, IRON, W}}, false, 11);
        // The second knows the first. The third knows nobody.
        Records.of(all.get(0)).grips.put(all.get(1).record, 7);
        Records.of(all.get(1)).grips.put(all.get(0).record, 7);
        Twelve.climb(all);
        var watch = watch(h, () -> all);
        boolean[] hoisted = {false, false};
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) hoisted[i] |= all.get(i).act() == GameActs.HOISTS;
            check(h, all.get(2).act() != GameActs.GRIPS && all.get(0).act() != GameActs.GRIPS, "only the one that knows who is under it should hold on");
        });
        h.succeedWhen(() -> {
            Stack s = Stack.of(all.getFirst());
            check(h, s != null && s.size() == 3 && s.climber == null && s.held > 30, "three should stand, and it went" + watch.get());
            check(h, hoisted[0] && !hoisted[1], "the first should have hoisted its friend up, and the second no stranger");
            check(h, all.get(1).act() == GameActs.GRIPS && all.get(2).act() == GameActs.STACKED && all.get(0).act() == GameActs.STACKED, "one should hold on with both mitts, and the others keep theirs in");
            leave(p);
        });
    }

    private static void glass(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, IRON, W}, {W, Blocks.GLASS, W}, {W, IRON, W}, {IRON, W, W}}, false, 11);
        Stack s = stack(all.subList(0, 3));
        Twelve.climb(all);
        boolean[] out = {false};
        h.onEachTick(() -> out[0] |= all.get(1).act() == GameActs.STEPS_OUT && Stack.of(all.get(1)) == null);
        h.succeedWhen(() -> {
            check(h, out[0], "glass should step out from under iron feet");
            check(h, !s.over() && s.members.equals(List.of(all.get(0), all.get(2), all.get(3))) && !Knocked.sliding(all.get(1)), "and the rest stand a place lower, with the climber on top");
            check(h, Math.abs(all.get(2).getY() - all.get(0).getY() - 22 / 16.0) < 0.02, "right down on the one below");
            leave(p);
        });
    }

    private static void paper(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, AbyssBlocks.HALL_PLASTER.get(), W}, {W, IRON, W}, {W, W, W}, {W, W, W}}, false, 11);
        Stack s = stack(all.subList(0, 3));
        all.get(3).mark(Mark.NONE);
        h.runAfterDelay(20, () -> {
            check(h, s.size() == 3 && !s.over(), "paper should hold two");
            all.get(3).mark(Mark.LADDER);
            Twelve.climb(all);
        });
        h.succeedWhen(() -> {
            check(h, Stack.of(all.get(0)) == null && !s.over() && s.size() == 3 && s.members.getFirst() == all.get(1), "under three it should slide out, and the rest stand without it");
            check(h, all.get(1).onGround() && h.relativeVec(all.get(1).position()).y < 3.1 && !Knocked.sliding(all.get(1)), "on the ground, and nobody knocked");
            check(h, all.get(0).position().distanceTo(all.get(1).position()) < 4 && Stack.aside(all.get(0)), "it should stand beside them for a while");
            leave(p);
        });
    }

    private static void wrath(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> soft = two(h, p, AbyssBlocks.WRATHSTONE.get(), W, IRON, true);
        List<Makeshift> hard = put(h, p, new Block[][] {{IRON, AbyssBlocks.WRATHSTONE.get(), W}, {IRON, IRON, W}}, false, 16);
        Twelve.climb(hard);
        boolean[] hot = {false};
        h.onEachTick(() -> {
            hot[0] |= soft.get(1).act() == GameActs.HOT && Stack.aside(soft.get(1));
            check(h, Stack.of(soft.get(1)) == null && !Stack.fallen(soft.get(1)), "wool feet shouldn't stay on wrath, or tumble off it");
        });
        h.succeedWhen(() -> {
            Stack s = Stack.of(hard.getFirst());
            check(h, hot[0], "a friend's feet should be burnt like anyone's");
            check(h, s != null && s.size() == 2, "iron feet shouldn't mind");
            leave(p);
        });
    }

    private static void laurel(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = two(h, p, Blocks.PACKED_ICE, PLANKS, AbyssBlocks.LAURELWOOD_PLANKS.get(), false);
        Makeshift m = all.get(1);
        var watch = watch(h, () -> all);
        double[] out = {0};
        h.onEachTick(() -> {
            check(h, !Stack.fallen(m), "it shouldn't come down");
            if (m.isNoGravity()) out[0] = Math.max(out[0], Math.abs(m.getZ() - all.getFirst().getZ()));
        });
        h.succeedWhen(() -> {
            Stack s = Stack.of(all.getFirst());
            check(h, s != null && s.size() == 2 && s.wentBack.contains(m), "shed by ice, it should have climbed straight back" + watch.get());
            check(h, out[0] > 0.7, "having been out over the side, and went " + out[0]);
            leave(p);
        });
    }

    private static void laurelPast(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        Block dark = ModBlocks.DARK_WOOL.get();
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, IRON, W}, {dark, dark, W}, {W, W, W}, {W, AbyssBlocks.LAURELWOOD_PLANKS.get(), W}}, false, 11);
        Stack s = stack(all.subList(0, 3));
        Twelve.climb(all);
        h.succeedWhen(() -> {
            check(h, s.size() == 4 && s.members.equals(all), "it should have hopped up past the dark one, to the top");
            leave(p);
        });
    }

    private static void mercy(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> planks = two(h, p, AbyssBlocks.MERCYSTONE.get(), PLANKS, IRON, false);
        List<Makeshift> slime = put(h, p, new Block[][] {{IRON, AbyssBlocks.MERCYSTONE.get(), W}, {Blocks.SLIME_BLOCK, IRON, W}}, false, 16);
        Twelve.climb(slime);
        boolean[] slid = {false};
        h.onEachTick(() -> slid[0] |= Stack.fallen(planks.get(1)));
        h.succeedWhen(() -> {
            Stack s = Stack.of(slime.getFirst());
            check(h, slid[0] && s != null && s.size() == 2, "mercy should shed wooden feet and hold slime ones");
            leave(p);
        });
    }

    private static void slime(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = two(h, p, Blocks.SLIME_BLOCK, PLANKS, IRON, false);
        boolean[] stuck = {false};
        h.onEachTick(() -> {
            Stack s = Stack.of(all.getFirst());
            stuck[0] |= all.getFirst().act() == GameActs.STICKS && s != null && s.sway() == 1;
        });
        h.succeedWhen(() -> {
            Stack s = Stack.of(all.getFirst());
            check(h, s != null && s.size() == 2 && stuck[0] && s.sway() == 0, "slime should hold anyone, with a wobble that passes");
            leave(p);
        });
    }

    private static void order(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, new Block[][] {{IRON, IRON, W}, {W, IRON, W}, {W, IRON, W}, {W, W, W}}, false, 11);
        // The one at the bottom would climb too, if it were left to choose.
        all.getFirst().mark(Mark.LADDER);
        Stack s = stack(all);
        h.runAfterDelay(20, s::topple);
        h.runAfterDelay(30, () -> {
            check(h, s.over() && all.stream().allMatch(m -> Order.of(m) != null && Order.of(m).size() == 4), "they should all know the order they stood in");
        });
        h.runAfterDelay(100, () -> h.succeedWhen(() -> {
            Stack again = Stack.of(all.getFirst());
            check(h, again != null && again != s && again.members.equals(all), "they should stand again as they stood: " + (again == null ? "nobody" : again.members.stream().map(all::indexOf).toList()));
            check(h, Order.of(all.getFirst()) == null, "and then be done with it");
            again.topple();
            check(h, Order.of(all.get(2)) != null, "down again, they know it again");
            all.get(1).mark(Mark.FIST);
            check(h, Order.of(all.get(2)) == null, "until one of them has another mark");
            all.get(1).mark(Mark.LADDER);
            Order.keep(all, h.getLevel().getGameTime());
            all.get(3).wear(Makeshift.HEAD, Blocks.STONE.defaultBlockState());
            check(h, Order.of(all.getFirst()) == null, "or another block");
            leave(p);
        }));
    }

    /** From the top of twelve to the ground, by falling and by getting down. */
    private static void down(GameTestHelper h) {
        floor(h);
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, Twelve.KINGDOM, true, 9);
        Stack s = stack(all);
        h.onEachTick(() -> {
            if (s.over()) for (Makeshift m : all) check(h, m.act() != PlayActs.KNOCKED && !Knocked.sliding(m) || m.onGround(), "nobody should be knocked by it in the air");
        });
        h.runAfterDelay(20, s::topple);
        h.runAfterDelay(140, () -> {
            for (Makeshift m : all) {
                check(h, !m.isRemoved() && m.onGround() && !Stack.fallen(m) && Stack.of(m) == null && m.getHealth() == m.getMaxHealth(), "everyone should be up again");
                check(h, m.position().distanceTo(all.getFirst().position()) < 14, "and not too far off to come back, and one is " + m.position().distanceTo(all.getFirst().position()));
            }
            leave(p);
            h.succeed();
        });
    }

    // ---- Crews ----

    private static Vec3 crewAt(GameTestHelper h) {
        return h.absoluteVec(new Vec3(6, 3, 4.5));
    }

    private static void crewStands(GameTestHelper h, int which) {
        floor(h);
        int tall = new int[] {8, 10, 12}[which - 4], weighs = new int[] {70, 61, 84}[which - 4];
        List<Built> all = Crew.built(which);
        check(h, all.size() == tall && StackRules.weight(all) == weighs, "crew " + which + " should be " + tall + " and weigh " + weighs + ", and is " + all.size() + " and weighs " + StackRules.weight(all));
        check(h, StackRules.clean(all, Crew.holds(which)), "crew " + which + " should stand clean: " + all);
        for (Block[] body : Crew.bodies(which)) for (Block b : body) check(h, Family.fits(b.defaultBlockState()), b + " should fit a body");
        Crew c = Crew.call(h.getLevel(), which, crewAt(h), -90);
        List<Makeshift> members = List.copyOf(c.members);
        check(h, members.size() == tall, "all of it should have come");
        for (Makeshift a : members) for (Makeshift b : members) check(h, a == b || a.position().distanceTo(b.position()) > 0.8, "nobody should stand in anybody else");
        h.succeedWhen(() -> {
            check(h, c.stands() && c.stack.members.equals(members) && c.stack.sway() == 0, "they should stand in order, without a sway, and " + (c.stack == null ? 0 : c.stack.size()) + " stand");
            for (int i = 1; i < tall; i++) check(h, members.get(i).act() == GameActs.GRIPS, "each should hold on to the one below");
            c.dismiss();
        });
    }

    /** As heavy as a clean six can be. */
    private static final Block[][] SIX = {{IRON, IRON, IRON}, {PLANKS, IRON, W}, {W, IRON, W}, {W, IRON, W}, {W, Blocks.STONE, W}, {W, W, W}};

    private static void crewFight(GameTestHelper h, int which, boolean wins) {
        floor(h);
        ServerPlayer p = by(h);
        Crew c = Crew.call(h.getLevel(), which, crewAt(h), -90);
        // Twelve with kingdom in it outweigh them all. A good six is shorter than two of them, and twelve from the overworld lighter than the third.
        Block[][] bodies = wins ? Twelve.KINGDOM : which == 6 ? Twelve.OVERWORLD : SIX;
        List<Makeshift> ours = new ArrayList<>();
        boolean[] shoved = {false};
        var watch = watch(h, () -> java.util.stream.Stream.concat(c.members.stream(), ours.stream()).toList());
        h.onEachTick(() -> {
            if (ours.isEmpty() && c.stands()) {
                ours.addAll(put(h, p, bodies, bodies != SIX, 11));
                stack(ours);
            }
            shoved[0] |= c.shoving();
        });
        h.succeedWhen(() -> {
            check(h, shoved[0] && !c.shoving(), "they should have shoved each other for it" + watch.get());
            check(h, c.beaten == wins && Crew.beaten(p, which) == wins, "crew " + which + (wins ? " should" : " shouldn't") + " be beaten" + watch.get());
            check(h, Records.finds(h.getLevel(), p.getUUID()).crews == (wins ? 1 << which - 1 : 0), "and that should be written down");
            c.dismiss();
            leave(p);
        });
    }

    private static void refuses(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9, 4.5);
        Crew c = Crew.call(h.getLevel(), 4, crewAt(h), -90);
        Makeshift m = c.members.getLast();
        h.runAfterDelay(5, () -> {
            for (ItemStack each : List.of(new ItemStack(Blocks.STONE), new ItemStack(net.minecraft.world.item.Items.WET_SPONGE), new ItemStack(net.minecraft.world.item.Items.NAME_TAG),
                    new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(darktorch.DarkTorchMod.id("garden_makeshift_wave_stamp"))), new ItemStack(darktorch.garden.makeshift.life.Life.ITEM.get()))) {
                m.act(0);
                p.setItemInHand(InteractionHand.MAIN_HAND, each.copy());
                // At its middle: what a wet sponge does to a marked brow is asked before this.
                lookAt(p, m.position().add(0, 0.6, 0));
                p.interactOn(m, InteractionHand.MAIN_HAND, m.position());
                check(h, ItemStack.matches(p.getMainHandItem(), each), each + " should stay in the hand");
                check(h, m.act() == GameActs.REFUSES, "it should shake its head at " + each + ", and does " + m.act());
            }
            m.act(0);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.interactOn(m, InteractionHand.MAIN_HAND, m.position());
            check(h, m.act() == PlayActs.PAT, "a pat should still be a pat");
            c.dismiss();
            leave(p);
            h.succeed();
        });
    }

    /** What is round the yard has to be there too before anyone comes out. Every tick, since whatever test was here before lets go of its own. */
    private static void loads(GameTestHelper h) {
        h.onEachTick(() -> loads(h, true));
        loads(h, true);
    }

    private static void loads(GameTestHelper h, boolean is) {
        BlockPos at = BlockPos.containing(crewAt(h));
        for (int x = -32; x <= 32; x += 16) for (int z = -32; z <= 32; z += 16) h.getLevel().setChunkForced(at.getX() + x >> 4, at.getZ() + z >> 4, is);
    }

    /** Each at so many ticks after that is all there, which takes as long as it takes. */
    private static void once(GameTestHelper h, java.util.Map<Integer, Runnable> steps) {
        int[] t = {-1};
        BlockPos at = BlockPos.containing(crewAt(h));
        h.onEachTick(() -> {
            boolean there = true;
            for (int x = -16; x <= 16; x += 16) for (int z = -16; z <= 16; z += 16) there &= h.getLevel().isPositionEntityTicking(at.offset(x, 0, z));
            if (t[0] < 0 && !there || ++t[0] < 0) return;
            Runnable step = steps.get(t[0]);
            if (step != null) step.run();
        });
    }

    private static int bodies(GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(Makeshift.class, new net.minecraft.world.phys.AABB(BlockPos.containing(crewAt(h))).inflate(20), Crew::member).size();
    }

    private static void whole(GameTestHelper h) {
        floor(h);
        Crew c = Crew.call(h.getLevel(), 2, crewAt(h), -90);
        List<Makeshift> first = List.copyOf(c.members);
        h.runAfterDelay(10, () -> first.get(2).discard());
        h.runAfterDelay(14, () -> {
            check(h, c.members.size() == 4 && first.stream().allMatch(Makeshift::isRemoved) && Crew.ALL.contains(c), "one short, all of it should go and come again");
            check(h, bodies(h) == 4, "and there should be four of them, and are " + bodies(h));
            for (Makeshift m : first) check(h, m.record == null || Records.get(h.getLevel(), m.record) == null, "nothing should be left of the ones that went");
            for (Makeshift m : c.members) m.discard();
        });
        h.runAfterDelay(18, () -> {
            check(h, !Crew.ALL.contains(c) && bodies(h) == 0, "with nobody left it should be gone");
            h.succeed();
        });
    }

    private static void goes(GameTestHelper h) {
        floor(h);
        java.util.Map<Integer, Runnable> steps = new HashMap<>();
        ServerLevel level = h.getLevel();
        loads(h);
        BlockPos at = BlockPos.containing(crewAt(h));
        Places.set(level, 1, at, -90, null);
        Places.tick(level, 1);
        check(h, bodies(h) == 0, "with nobody about, it shouldn't be out");
        ServerPlayer[] p = {player(h, 9, 4.5)};
        Runnable comes = () -> {
            Places.tick(level, 1);
            Places.tick(level, 1);
            check(h, bodies(h) == 3 && Crew.ALL.stream().filter(c -> c.which == 1).count() == 1, "it should be out, once, and " + bodies(h) + " are");
        };
        Consumer<String> gone = why -> check(h, bodies(h) == 0 && Crew.ALL.isEmpty(), "it should have gone in when " + why);
        steps.put(40, comes);
        steps.put(45, () -> leave(p[0]));
        steps.put(48, () -> {
            gone.accept("its player left the game");
            p[0] = player(h, 9, 4.5);
            comes.run();
        });
        steps.put(52, () -> p[0].setHealth(0));
        steps.put(55, () -> {
            gone.accept("its player died");
            leave(p[0]);
            p[0] = player(h, 9, 4.5);
            comes.run();
        });
        steps.put(60, () -> p[0].setPos(p[0].getX() + Crew.AWAY + 12, p[0].getY(), p[0].getZ()));
        steps.put(63, () -> {
            gone.accept("its player went away");
            leave(p[0]);
            // One that somebody called goes with them, and with nobody else.
            p[0] = player(h, 9, 4.5);
            Crew.call(level, 1, crewAt(h), -90).whose = p[0].getUUID();
        });
        ServerPlayer[] other = {null};
        steps.put(66, () -> {
            check(h, bodies(h) == 3, "one that was called should be there");
            other[0] = player(h, 8, 1.5);
            leave(p[0]);
        });
        steps.put(69, () -> {
            gone.accept("whoever called it left, whoever else is there");
            leave(other[0]);
            Places.forget(level.getServer(), 1);
            loads(h, false);
            h.succeed();
        });
        once(h, steps);
    }

    private static void lilith(GameTestHelper h) {
        floor(h);
        java.util.Map<Integer, Runnable> steps = new HashMap<>();
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, 9, 4.5);
        Places.set(level, 6, BlockPos.containing(crewAt(h)), -90, p);
        loads(h);
        steps.put(40, () -> {
            Places.tick(level, 6);
            check(h, bodies(h) == 12, "Malkuth's should be out");
        });
        Lilith[] her = {null};
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        steps.put(44, () -> {
            her[0] = Lilith.called(level, h.absoluteVec(new Vec3(14.5, 3, 4.5)), 0, 0, p, Lilith.Offering.SHEEP, true, (l, who, end, by) -> {});
            check(h, her[0] != null, "she should come when she's called");
        });
        steps.put(50, () -> {
            boolean up = Lilith.in(level) != null;
            Places.tick(level, 6);
            int out = bodies(h);
            her[0].discard();
            check(h, up && out == 0, "while she is up (" + up + ") they should be away, and " + out + " are out");
        });
        steps.put(56, () -> {
            Places.tick(level, 6);
            check(h, bodies(h) == 12, "and back when she is gone");
            Places.forget(level.getServer(), 6);
            loads(h, false);
            leave(p);
            h.succeed();
        });
        once(h, steps);
    }

    // ---- Where they are ----

    private static void places(GameTestHelper h) {
        ServerLevel level = h.getLevel().getServer().overworld();
        BlockPos from = new BlockPos(100, 70, -40);
        int[][] far = {{200, 400}, {600, 900}, {1200, 1600}};
        for (long seed = 0; seed < 200; seed++) for (int k = 1; k <= 3; k++) {
            BlockPos at = Places.way(seed, from, k, 0), round = Places.way(seed, from, k, 2);
            double d = Math.hypot(at.getX() - from.getX(), at.getZ() - from.getZ()), e = Math.hypot(round.getX() - from.getX(), round.getZ() - from.getZ());
            check(h, d >= far[k - 1][0] - 2 && d <= far[k - 1][1] + 2, "crew " + k + " should be so far off, and is " + d);
            check(h, at.equals(Places.way(seed, from, k, 0)), "in the same place in the same world");
            double dot = ((at.getX() - from.getX()) * (double) (round.getX() - from.getX()) + (at.getZ() - from.getZ()) * (double) (round.getZ() - from.getZ())) / d / e;
            check(h, Math.abs(d - e) < 3 && Math.abs(dot) < 0.02, "two turns on should be a quarter of the way round");
        }
        check(h, !Places.way(1, from, 1, 0).equals(Places.way(2, from, 1, 0)), "another world should have it elsewhere");
        ServerPlayer p = player(h, 9, 4.5);
        for (int k = 1; k <= 3; k++) {
            Places.forget(level.getServer(), k);
            GlobalPos at = Places.crew(level.getServer(), k);
            check(h, at != null && at.dimension() == level.dimension() && Places.found(p, k), "the overworld's should be somewhere from the start, and anyone may know");
            var biome = level.getUncachedNoiseBiome(at.pos().getX() >> 2, at.pos().getY() >> 2, at.pos().getZ() >> 2);
            check(h, !biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_RIVER), "on land");
        }
        for (int k = 4; k <= 6; k++) {
            Places.forget(level.getServer(), k);
            check(h, Places.crew(level.getServer(), k) == null && !Places.found(p, k), "the others' should be nowhere until somebody finds them");
        }
        leave(p);
        h.succeed();
    }

    private static void room(GameTestHelper h) {
        floor(h);
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(6, 3, 4));
        check(h, Places.stands(level, at, 12), "there should be room for twelve on a bare floor");
        h.setBlock(new BlockPos(6, 14, 4), Blocks.STONE);
        check(h, !Places.stands(level, at, 12) && Places.stands(level, at, 6), "with a roof at eleven, for six");
        h.setBlock(new BlockPos(6, 14, 4), Blocks.AIR);
        h.setBlock(new BlockPos(8, 5, 6), Blocks.STONE);
        check(h, !Places.stands(level, at, 3), "nothing should be in their way within two blocks");
        h.setBlock(new BlockPos(8, 5, 6), Blocks.AIR);
        h.setBlock(new BlockPos(6, 3, 5), Blocks.WATER);
        check(h, !Places.stands(level, at, 3), "nor any water");
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) h.setBlock(new BlockPos(x, 3, z), Blocks.AIR);
        h.setBlock(new BlockPos(6, 2, 4), Blocks.OAK_LEAVES);
        check(h, !Places.stands(level, at, 3), "and what they stand on should be firm");
        BlockPos next = Places.spot(level, at, 0, 5, 3, 1);
        check(h, next != null && next.getY() == at.getY() && !next.equals(at) && next.closerThan(at, 3), "the nearest firm place should do, and is " + next);
        BlockPos off = Places.spot(level, at, 4, 8, 3, 1);
        check(h, off != null && Math.hypot(off.getX() - at.getX(), off.getZ() - at.getZ()) >= 4, "and never nearer than it should be");
        h.succeed();
    }

    private static void kept(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, 9, 4.5), other = player(h, 9, 2.5);
        BlockPos at = h.absolutePos(new BlockPos(6, 3, 4));
        Places.set(level, 5, at, 40, p);
        check(h, Places.found(p, 5) && !Places.found(other, 5), "only whoever has been there should be shown the way");
        var written = Places.Book.CODEC.encodeStart(NbtOps.INSTANCE, Places.book(level.getServer())).getOrThrow();
        var again = Places.Book.CODEC.parse(NbtOps.INSTANCE, written).getOrThrow();
        check(h, Places.Book.CODEC.encodeStart(NbtOps.INSTANCE, again).getOrThrow().equals(written), "what is kept should come back as it was");
        check(h, written.toString().contains(p.getUUID().toString()) || written.toString().contains("[I;"), "with who has found it");
        check(h, Places.crew(level.getServer(), 5).equals(GlobalPos.of(level.dimension(), at)), "and where it is");
        Places.forget(level.getServer(), 5);
        leave(p);
        leave(other);
        h.succeed();
    }

    /** The rule of a floor, without the floor: there is none in this world, so what counts as a camp is told. */
    private static void lamp(GameTestHelper h, int crew) {
        floor(h);
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, 9, 4.5), late = player(h, 9, 2.5);
        Block light = crew == 6 ? AbyssBlocks.FIRE_BOWL.get() : AbyssBlocks.VIGIL_LAMP.get();
        BlockPos lamp = new BlockPos(6, 3, 4);
        Places.forget(level.getServer(), crew);
        if (crew == 6) {
            h.setBlock(lamp, light);
            Places.finds(level, p, crew, q -> true);
            check(h, Places.crew(level.getServer(), crew) == null, "a fire on any other stone isn't the keepers'");
            h.setBlock(lamp.below(), AbyssBlocks.FIRE_TEMPLE_BRICK.get());
        } else h.setBlock(lamp, light);
        Places.finds(level, p, crew, q -> false);
        check(h, Places.crew(level.getServer(), crew) == null, "a lamp that is no camp's shouldn't count");
        Places.finds(level, p, crew, q -> true);
        GlobalPos at = Places.crew(level.getServer(), crew);
        BlockPos real = h.absolutePos(lamp);
        check(h, at != null && Places.found(p, crew) && !Places.found(late, crew), "the first to come by the lamp should have found them, and nobody else");
        double far = Math.hypot(at.pos().getX() - real.getX(), at.pos().getZ() - real.getZ());
        check(h, far >= 9 && far <= (crew == 6 ? 14 : 24), "they should stand a little way off, and stand " + far);
        check(h, Places.stands(level, at.pos(), Crew.built(crew).size()), "where there is room for them");
        // A second lamp changes nothing. The first one, for somebody else, does.
        late.setPos(late.getX() + 30, late.getY(), late.getZ());
        Places.finds(level, late, crew, q -> true);
        check(h, !Places.found(late, crew), "far from it they shouldn't have found it");
        late.setPos(p.getX(), p.getY(), p.getZ());
        Places.finds(level, late, crew, q -> true);
        check(h, Places.found(late, crew) && Places.crew(level.getServer(), crew).equals(at), "by it they should, and it should be where it was");
        Places.forget(level.getServer(), crew);
        leave(p);
        leave(late);
        h.succeed();
    }

    /** Against the map itself, which needs no world. */
    private static void camps(GameTestHelper h) {
        AbyssMap map = new AbyssMap(5);
        for (int floor : new int[] {AbyssMap.GEVURAH, AbyssMap.NETZACH}) {
            int crew = Places.on(floor), camps = 0, others = 0, room = 0;
            for (AbyssMap.Island i : map.islands(floor, -1500, -1500, 1500, 1500, Slabs.landMinY(floor), Slabs.landMinY(floor) + 900)) {
                Vec3 at = new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1.5, Math.floor(i.z()) + 0.5);
                if (i.kind() == AbyssMap.Kind.CAMP) {
                    camps++;
                    check(h, Places.camps(map, floor, at, crew), "a camp's lamp should count");
                    if (ground(i)) room++;
                } else if (others++ < 200 && map.islands(floor, at.x - 20, at.z - 20, at.x + 20, at.z + 20, at.y - 20, at.y + 20).stream().noneMatch(o -> o.kind() == AbyssMap.Kind.CAMP))
                    check(h, !Places.camps(map, floor, at, crew), "a lamp on an island of " + i.kind() + " shouldn't");
            }
            check(h, camps > 0, "there should be a camp or two on floor " + floor);
            org.slf4j.LoggerFactory.getLogger("makeshift").info("Floor {}: {} camps, {} of them with ground 9 to 24 blocks from the lamp", floor, camps, room);
            check(h, room > 0, "with ground round it");
        }
        Hearts.Heart heart = map.hearts.at(0, 0);
        int[] hearth = map.kingdom.hearth(heart);
        check(h, !Places.camps(map, AbyssMap.MALKUTH, new Vec3(hearth[0] + 0.5, hearth[1] + 2.5, hearth[2] + 0.5), 6), "the fire at a root's foot shouldn't count");
        Kingdom.Site temple = map.kingdom.nearest(Kingdom.Kind.TEMPLE, 0, 0);
        check(h, temple != null && Places.camps(map, AbyssMap.MALKUTH, new Vec3(temple.x() + 0.5, temple.y() + 3.5, temple.z() + 0.5), 6), "a temple's should");
        check(h, Places.on(AbyssMap.GEVURAH) == 4 && Places.on(AbyssMap.NETZACH) == 5 && Places.on(AbyssMap.MALKUTH) == 6 && Places.on(AbyssMap.YESOD) == 0, "each should be on its own floor");
        h.succeed();
    }

    /** Whether its land has a level three by three somewhere the crew could be. */
    private static boolean ground(AbyssMap.Island i) {
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            if (Math.hypot(x, z) < 9 || Math.hypot(x, z) > 24) continue;
            int[] here = AbyssMap.column(i, i.x() + x, i.z() + z);
            if (here == null || Math.abs(here[0] - i.y()) > 6) continue;
            boolean level = true;
            for (int dx = -1; dx <= 1 && level; dx++) for (int dz = -1; dz <= 1 && level; dz++) {
                int[] next = AbyssMap.column(i, i.x() + x + dx, i.z() + z + dz);
                level = next != null && next[0] == here[0];
            }
            if (level) return true;
        }
        return false;
    }

    // ---- Pointing ----

    private static void points(GameTestHelper h) {
        floor(h);
        ServerLevel level = h.getLevel();
        ServerPlayer p = by(h);
        List<Makeshift> all = put(h, p, new Block[][] {{W, W, W}, {W, W, W}, {W, W, W}}, false, 9);
        for (Makeshift m : all) m.mark(Mark.NONE);
        for (int k = 1; k <= Crew.CREWS; k++) Places.forget(level.getServer(), k);
        BlockPos at = h.absolutePos(new BlockPos(9, 3, 60));
        Places.set(level, 2, at, 0, null);
        GlobalPos there = GlobalPos.of(level.dimension(), at);
        var finds = Records.finds(level, p.getUUID());
        Makeshift[] one = {null};
        java.util.Map<Integer, Runnable> steps = new HashMap<>();
        steps.put(0, () -> {
            check(h, there.equals(Points.nearest(p)), "the nearest they haven't beaten should be the one to point at");
            check(h, one[0] != null && all.stream().filter(m -> m.act() == GameActs.POINTS).count() == 1, "one of them should point");
            Vec3 way = Vec3.atCenterOf(at).subtract(one[0].position()).multiply(1, 0, 1).normalize();
            check(h, Vec3.directionFromRotation(0, one[0].getYRot()).dot(way) > 0.99, "and that way");
        });
        Vec3[] stood = {null};
        steps.put(2, () -> stood[0] = one[0].position());
        steps.put(55, () -> {
            check(h, one[0].act() == GameActs.POINTS && one[0].position().distanceTo(stood[0]) < 0.1, "for three seconds, standing still");
            check(h, Math.abs(Mth.wrapDegrees(one[0].getYHeadRot() - one[0].yBodyRot)) > 40, "looking round at its owner at the last");
        });
        steps.put(65, () -> {
            check(h, one[0].act() != GameActs.POINTS, "and no longer");
            finds.crews = 1 << 1;
            check(h, !there.equals(Points.nearest(p)), "one they have beaten shouldn't be pointed at");
            finds.crews = 7;
            check(h, Points.nearest(p) == null && Points.point(p) == null, "with none left to beat there is nothing to point at");
            finds.crews = 0;
            // The whole yard has the one turn.
            Points.clear();
            Points.tick(level);
            for (Makeshift m : all) m.act(0);
            for (int i = 0; i < 20; i++) Points.tick(level);
            check(h, all.stream().noneMatch(m -> m.act() == GameActs.POINTS), "it should be a while before the first");
            Places.forget(level.getServer(), 2);
            Points.clear();
            leave(p);
            h.succeed();
        });
        int[] t = {-10};
        h.onEachTick(() -> {
            if (++t[0] < 0) return;
            // Not before one of them has nothing else to do.
            if (one[0] == null) {
                one[0] = Points.point(p);
                if (one[0] == null) return;
                t[0] = 0;
            }
            Runnable step = steps.get(t[0]);
            if (step != null) step.run();
        });
    }
}
