package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gate;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What went wrong the first time anybody played through a Field Day. Registered with {@link YardToysTests}. */
final class YardDayTests {
    private YardDayTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "in_her_block_only_a_slide_will_do", 60, YardDayTests::wants);
        add(event, "day_first_school_by_the_second_try", 40, YardDayTests::firstSchool);
        add(event, "day_each_school_is_beaten_by_who_should", 40, YardDayTests::beaten);
        add(event, "a_hoop_gets_to_you_behind_the_slide", 1600, (h, at) -> hoop(h, at, false));
        add(event, "a_hoop_gets_to_you_where_she_cant", 1600, (h, at) -> hoop(h, at, true));
        add(event, "day_waits_for_you_at_the_hoop", 6000, YardDayTests::waits);
        add(event, "day_lesson_ends_when_its_over", 6000, YardDayTests::lesson);
        add(event, "day_others_stand_by_and_out_of_the_way", 3000, YardDayTests::stands);
        add(event, "yard_messages_fit_on_a_screen", 40, YardDayTests::fits);
    }

    private static void wants(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 3, 1, 0, Blocks.STONE_BRICKS);
        YardChild in = Yard.child(level, on(at, 0, 0, 0), 0, false, null), out = Yard.child(level, on(at, 0, 0, 3), 0, true, null);
        after(helper, 3, () -> {
            check(helper, Plays.wants(in, level, null) == Scratch.Of.STEPS, "in her block she wants a slide, whatever else there is");
            check(helper, Plays.wants(out, level, null) == null, "out of it a perch will do");
            YardPlaysTests.stairs(level, at.offset(-8, 0, 0));
            Things.clear();
            check(helper, Plays.wants(in, level, null) == null, "and with one there she has nothing to ask for");
            in.discard();
            out.discard();
            helper.succeed();
        });
    }

    /** Thirteen from the gate, with the steps in between, and either ground she can't cross or all of it open. */
    private static void hoop(GameTestHelper helper, BlockPos at, boolean cut) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at.offset(4, 0, 0));
        for (int x = 0; x < 3; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= x + 1; y++) set(level, at, x - 7, y, z, Blocks.STONE_BRICKS);
        if (cut) for (int z = -20; z <= 20; z++) for (int y = 1; y <= 4; y++) set(level, at, -4, y, z, Blocks.STONE_BRICKS);
        YardChild c = YardToysTests.child(level, on(at, 6, 0, 3), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, -8.5, 0, 0));
        after(helper, 5, () -> {
            HoopGame g = HoopGame.start(level, c, gate, p);
            check(helper, g != null, "it should start");
            g.sure = true;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS || g.phase() == HoopGame.Phase.ENDS, () -> {
                check(helper, g.phase() == HoopGame.Phase.YOURS && g.hoop() != null, "it should be your go, not " + g.phase());
                double far = g.hoop().position().distanceTo(p.position());
                if (!cut) check(helper, far < 3, "and at your feet, not " + far);
                else check(helper, gate.side(g.hoop().position()) == gate.side(p.position()), "and on your side of the gate");
                g.finish();
                c.discard();
                gone(p);
                helper.succeed();
            });
        });
    }

    private static FieldDay begins(GameTestHelper helper, YardFieldTests.Yards y, School school) {
        FieldDay d = FieldDay.begins(y.p(), y.pennant(), school, false);
        check(helper, d != null, "they should come");
        return d;
    }

    private static void waits(GameTestHelper helper, BlockPos at) {
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.HILL);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, d::picks);
            then(helper, () -> d.atTheHoop(), () -> {
                Vec3 m = d.gate().middle();
                y.p().snapTo(m.x, m.y, m.z - 16, 0, 0);
                after(helper, 1000, () -> {
                    check(helper, d.phase() == FieldDay.Phase.PLAYS && d.results.size() == 3, "it isn't lost for being a long way off");
                    y.p().snapTo(m.x, m.y, m.z - 4, 0, 0);
                    then(helper, () -> HoopGame.of(d.visitors.getFirst()) != null && HoopGame.of(d.visitors.getFirst()).phase() == HoopGame.Phase.YOURS, () -> y.ends(helper));
                });
            });
        });
    }

    private static void lesson(GameTestHelper helper, BlockPos at) {
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.OLD);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, d::picks);
            int[] t = {0};
            List<Integer> took = new ArrayList<>();
            each(helper, () -> {
                if (d.shows()) t[0]++;
                else if (t[0] > 0) {
                    took.add(t[0]);
                    t[0] = 0;
                }
            });
            then(helper, () -> took.size() == 3, () -> {
                check(helper, took.stream().allMatch(n -> n > 60 && n < 260), "each lesson is over when she knows it: " + took);
                y.ends(helper);
            });
        });
    }

    private static void stands(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.HILL);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> after(helper, 500, () -> {
                check(helper, d.phase() == FieldDay.Phase.CHOOSES, "they should be waiting");
                Vec3 drawing = d.events.getFirst().by().getFirst();
                for (Life l : y.all()) check(helper, Lives.of(level.getServer()).body(l).distanceTo(y.pennant()) < 6.5, "yours stand by the pennant, not " + Lives.of(level.getServer()).body(l).distanceTo(y.pennant()) + " off");
                for (YardChild c : d.visitors) check(helper, c.position().distanceTo(drawing) > 1.5, "nobody stands where she's to be set down");
                // A visitor's clicked by mistake: she gets down beside her all the same.
                Life l = y.all().getFirst();
                YardChild by = d.visitors.getFirst();
                by.stops();
                by.placeHome(level);
                by.put(drawing.add(1.2, 0, 0));
                check(helper, Carry.lift(Lives.of(level.getServer()), y.p(), l, false), "she should come up");
                after(helper, 3, () -> {
                    y.p().setShiftKeyDown(true);
                    PlayerInteractEvent.EntityInteract e = new PlayerInteractEvent.EntityInteract(y.p(), InteractionHand.MAIN_HAND, by, by.position());
                    FieldDay.setsDown(e);
                    check(helper, e.isCanceled() && l.where() == Life.Where.HOME, "she should be down");
                    then(helper, () -> l.id.equals(d.team.get(d.events.getFirst())), () -> y.ends(helper));
                });
            }));
        });
    }

    /** Seventy letters, with the longest thing that could be in each. */
    private static void fits(GameTestHelper helper, BlockPos at) {
        JsonObject all = JsonParser.parseReader(new InputStreamReader(YardDayTests.class.getResourceAsStream("/assets/darktorch_garden_yard_toys/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        int event = 0;
        for (String k : all.keySet()) if (k.startsWith("garden_yard.darktorch.event.")) event = Math.max(event, all.get(k).getAsString().length());
        for (String k : all.keySet()) if (k.startsWith("message.")) {
            // How many rings is only a number.
            String s = all.get(k).getAsString().replace("%s", "x".repeat(k.endsWith("day_hoop") ? 2 : event));
            check(helper, s.length() <= 70, k + " is " + s.length() + " letters");
        }
        helper.succeed();
    }

    /** What three children have had by the end of a first hour, and what there is in the yard. */
    private record Hour(String who, List<FieldDays.Kid> team) {}

    private static FieldDays.Kid had(Part... gifts) {
        int lean = 0;
        Map<Part, Integer> all = new java.util.HashMap<>();
        Map<Part.Place, Part> on = new java.util.EnumMap<>(Part.Place.class);
        for (Part p : gifts) {
            lean = Life.leans(lean, p);
            all.merge(p, 1, Integer::sum);
            on.put(p.place, p);
        }
        return new FieldDays.Kid(lean, List.copyOf(on.values()), all, Set.of(), Temperament.KIND, "", 0);
    }

    /** The scores of a day as near won as these three can have it: the first of them in the school's own event, and the others in two of these. */
    private static List<Integer> day(School s, List<FieldDays.Kid> team, List<FieldDay.Kind> yard, List<Integer> who) {
        List<Integer> best = List.of();
        int most = -1;
        for (int[] o : new int[][] {{0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}}) for (FieldDay.Kind a : yard) for (FieldDay.Kind b : yard) {
            if (a == b) continue;
            List<Integer> does = List.of(FieldDay.score(s.best, team.get(o[0]), s.suits, s.trick()), FieldDay.score(a, team.get(o[1]), null, s.trick()), FieldDay.score(b, team.get(o[2]), null, s.trick()));
            int well = 100 * (int) does.stream().filter(n -> n > s.score).count() + does.stream().mapToInt(n -> Math.min(n, s.score + 1)).sum();
            if (well <= most) continue;
            most = well;
            best = does;
            who.clear();
            for (int i : o) who.add(i);
        }
        return best;
    }

    /** The day it's won, or 0 if it isn't by the fifth. Whoever loses is shown their trick; so is one of them if the hoop's lost. */
    private static int won(School s, List<FieldDays.Kid> team, List<FieldDay.Kind> yard, boolean hoop, List<String> told) {
        List<FieldDays.Kid> now = new ArrayList<>(team);
        for (int day = 1; day <= 5; day++) {
            List<Integer> who = new ArrayList<>(), does = day(s, now, yard, who);
            long wins = does.stream().filter(n -> n > s.score).count();
            if (day <= 2) told.add(does.toString());
            if (wins == 3 || hoop && wins > 0) return day;
            Set<Integer> learn = new HashSet<>();
            for (int i = 0; i < 3; i++) if (does.get(i) <= s.score) learn.add(who.get(i));
            if (!hoop) for (int i = 0; i < 3; i++) if (!learn.contains(i) && !now.get(i).tricks().contains(s.trick())) {
                learn.add(i);
                break;
            }
            for (int i : learn) {
                FieldDays.Kid k = now.get(i);
                now.set(i, new FieldDays.Kid(k.lean(), k.on(), k.gifts(), Set.of(s.trick()), k.temperament(), "", 0));
            }
        }
        return 0;
    }

    /** The spec's table: who beats each of them at their own event, knowing what they've shown her, and with how many gifts of each. */
    private static void beaten(GameTestHelper helper, BlockPos at) {
        beats(helper, School.HILL, 2, 1, 0, 20, Part.LEAF_HAT);
        beats(helper, School.POND, -3, 0, 0, 18);
        beats(helper, School.NIGHT, 0, 1, 0, 22, Part.SCARF);
        beats(helper, School.RAIN, 3, 2, 1, 29, Part.FROG, Part.LEAF_HAT);
        beats(helper, School.FORGE, -3, 3, 2, 32, Part.RAVEN, Part.SHELL_HAT);
        beats(helper, School.FORGE, -3, 3, 2, 32, Part.RAVEN, Part.HORNS);
        beats(helper, School.PAPER, 3, 7, 3, 37, Part.PAPER_BIRD, Part.LEAF_HAT);
        beats(helper, School.OLD, 0, 9, 3, 39, Part.SCARF, Part.SMALL_SERPENT);
        helper.succeed();
    }

    /** She does, and one who's had a gift less of each of them doesn't, nor one who's built the other way. With twelve and a fifth rank, three pupils of her own aren't too many for her. */
    private static void beats(GameTestHelper helper, School s, int lean, int gifts, int rank, int does, Part... on) {
        int n = scores(s, lean, gifts, rank, on);
        check(helper, n == does && n > s.score, s + " should be beaten by " + List.of(on) + " with " + gifts + " each, by " + does + ", not " + n + " to " + s.score);
        if (s.ordinal() >= 2) check(helper, scores(s, lean, gifts - 1, rank, on) <= s.score, s + " shouldn't be beaten with a gift less: " + scores(s, lean, gifts - 1, rank, on));
        check(helper, FieldDay.score(s.best, had(), s.suits, s.trick()) <= s.score, s + " shouldn't be beaten by just anybody");
        if (s != School.HILL) check(helper, scores(s, lean > 0 ? lean - 3 : lean + 3, gifts, rank, on) <= s.score, s + " shouldn't be beaten by the wrong build: " + scores(s, lean > 0 ? lean - 3 : lean + 3, gifts, rank, on));
        if (s.ordinal() >= 3) check(helper, scores(s, lean, Part.MOST, 5, on) == 43 && 43 > s.score + 3, "at her best she's at 43, not " + scores(s, lean, Part.MOST, 5, on));
    }

    private static int scores(School s, int lean, int gifts, int rank, Part... on) {
        Map<Part, Integer> had = new java.util.HashMap<>();
        for (Part p : on) had.put(p, gifts);
        Map<String, Integer> ranks = Map.of("air", rank, "water", rank, "games", rank, "company", rank, "away", rank);
        return FieldDay.score(s.best, new FieldDays.Kid(lean, gifts == 0 ? List.of() : List.of(on), had, Set.of(s.trick()), Temperament.KIND, "", 0, new FieldDays.Raised(ranks, "", List.of(), false, false)), s.suits, s.trick());
    }

    /** The first hour ends with a pennant by about the second try: worked out for whoever there'd be by then, wherever they'd play. */
    private static void firstSchool(GameTestHelper helper, BlockPos at) {
        FieldDays.Kid none = had(), hoop = had(Part.HOOP), leaf = had(Part.LEAF_HAT), bucket = had(Part.BUCKET), boat = had(Part.BOAT), feather = had(Part.FEATHER), pot = had(Part.POT);
        List<Hour> hours = List.of(new Hour("Hoop; bucket; leaf hat (the first hour)", List.of(hoop, bucket, leaf)), new Hour("Hoop; bucket; nothing", List.of(hoop, bucket, none)), new Hour("Hoop; leaf hat; nothing", List.of(hoop, leaf, none)),
                new Hour("Hoop; nothing; nothing", List.of(hoop, none, none)), new Hour("Hoop and bucket; leaf hat; bucket", List.of(had(Part.HOOP, Part.BUCKET), leaf, bucket)), new Hour("Hoop; two buckets; two leaf hats", List.of(hoop, had(Part.BUCKET, Part.BUCKET), had(Part.LEAF_HAT, Part.LEAF_HAT))),
                new Hour("Hoop; feather; flower pot", List.of(hoop, feather, pot)), new Hour("Hoop; boat; bucket", List.of(hoop, boat, bucket)), new Hour("Bucket; bucket; bucket", List.of(bucket, bucket, bucket)), new Hour("Leaf hat; leaf hat; leaf hat", List.of(leaf, leaf, leaf)));
        List<List<FieldDay.Kind>> yards = List.of(List.of(FieldDay.Kind.SLIDE, FieldDay.Kind.PERCH), List.of(FieldDay.Kind.SLIDE, FieldDay.Kind.POND), List.of(FieldDay.Kind.SLIDE, FieldDay.Kind.PERCH, FieldDay.Kind.POND, FieldDay.Kind.SAND));
        for (Hour h : hours) for (List<FieldDay.Kind> yard : yards) {
            List<String> told = new ArrayList<>();
            int without = won(School.HILL, h.team, yard, false, told), with = won(School.HILL, h.team, yard, true, new ArrayList<>());
            check(helper, hours.indexOf(h) > 3 || without == 1 || without == 2, h.who + " at " + yard + " should have it by the second try, not on day " + without);
            check(helper, with == 1 || with == 2, h.who + " at " + yard + " should have it by the second try with the hoop, not on day " + with);
        }
        helper.succeed();
    }
}
