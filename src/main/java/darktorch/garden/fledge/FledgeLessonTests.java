package darktorch.garden.fledge;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import darktorch.garden.fledge.FledgeTests.Scene;
import darktorch.garden.fledge.Play.Pressed;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Lessons: how well a bird flies, what makes that better, who learns it from whom, and the loft as a school. */
final class FledgeLessonTests {
    private FledgeLessonTests() {}

    private static final Marks SLATE = new Marks(Down.SLATE, Crown.CAP, Wings.TWO, Tail.WHEAT, null), KETER = new Marks(Down.KETER, Crown.HALO, Wings.THREE, Tail.STUB, null);

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "nothing_lowers_a_grade", FledgeLessonTests::neverFall);
        FledgeTests.add(event, "a_grade_never_changes_the_moment_of_the_catch", FledgeLessonTests::quietZone);
        FledgeTests.add(event, "a_loft_from_before_lessons_flies_rough", FledgeLessonTests::oldSave);
        FledgeTests.add(event, "what_a_homecoming_flies_and_whose_colour_its_ribbon_is", FledgeLessonTests::homecomingRules);
        FledgeTests.add(event, "on_the_beat_from_far_makes_it_clean", FledgeLessonTests::beatFar);
        FledgeTests.add(event, "on_the_beat_from_near_raises_nothing", FledgeLessonTests::beatNear);
        FledgeTests.add(event, "late_in_the_window_is_caught_and_raises_nothing", FledgeLessonTests::lateInWindow);
        FledgeTests.add(event, "a_gentle_catch_counts_to_the_last_tick", FledgeLessonTests::gentle);
        FledgeTests.add(event, "beaten_home_it_waits_overhead_and_is_caught_with_a_flourish", FledgeLessonTests::homecoming);
        FledgeTests.add(event, "a_homecoming_left_alone_lands_by_itself", FledgeLessonTests::ignored);
        FledgeTests.add(event, "a_bird_that_was_first_home_gives_no_homecoming", FledgeLessonTests::firstHome);
        FledgeTests.add(event, "a_chick_keeps_a_flourish_as_clean", FledgeLessonTests::taught);
        FledgeTests.add(event, "practice_teaches_only_its_own_chick_and_raises_nothing", FledgeLessonTests::practice);
        FledgeTests.add(event, "each_has_its_turn_within_a_minute_and_two_fly_at_once", FledgeLessonTests::school);
        FledgeTests.add(event, "beside_somebody_it_stretches_before_it_flies", FledgeLessonTests::beside);
        FledgeTests.add(event, "the_next_in_a_string_comes_by_its_newest_way", FledgeLessonTests::stringNewest);
        FledgeTests.add(event, "a_pass_that_is_missed_ends_the_string", FledgeLessonTests::stringLate);
        FledgeTests.add(event, "a_press_too_soon_ends_the_string", FledgeLessonTests::stringEarly);
        FledgeTests.add(event, "three_tries_off_the_beat_and_they_are_told_once", FledgeLessonTests::told);
        FledgeTests.add(event, "a_name_tag_names_a_bird_for_its_owner", FledgeLessonTests::named);
        FledgeTests.add(event, "an_empty_cauldron_is_a_spot_too", FledgeLessonTests::cauldron);
        FledgeTests.add(event, "the_page_lists_each_way_and_how_well", FledgeLessonTests::page);
    }

    private static FledgeBird body(Scene s, Bird b) {
        return Lofts.body(s.owner.getUUID(), b);
    }

    /** A home in the open, clear of the test's own walls, with perches four blocks east of it, and the owner so far west of them, looking at them. */
    private static BlockPos open(Scene s, int perches, double off) {
        s.box();
        s.level.removeBlock(s.home, false);
        // High up, in air of its own: nearer the ground, whatever the tests beside this one have built can stand in a bird's way.
        BlockPos out = s.home.offset(14, 27, 0);
        s.level.setBlock(out.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        s.placed.add(out.below());
        s.place(Fledge.NEST_BOX.get(), out);
        s.loft().strayIn = -1;
        for (int i = 0; i < perches; i++) s.place(Fledge.PERCH.get(), out.offset(4, 0, 2 * (i + 1) / 2 * (i % 2 == 0 ? 1 : -1)));
        s.owner.setNoGravity(true);
        s.owner.snapTo(Vec3.atBottomCenterOf(out.offset(4, 0, 0)).add(-off, 0, 0), -90, 0);
        return out;
    }

    /** Presses at a bird's approaches, each so many ticks after its wings open (or before). Null for not at all. */
    private static final class Presser {
        final Scene s;
        final List<Manoeuvre> came = new ArrayList<>();
        final List<Bird> who = new ArrayList<>();
        final List<Pressed> got = new ArrayList<>();
        final List<Integer> opens = new ArrayList<>();
        final List<Integer> rounds = new ArrayList<>();
        private final Set<Long> seen = new HashSet<>();
        private final Integer[] when;

        Presser(Scene s, Integer... when) {
            this.s = s;
            this.when = when;
            s.helper.onEachTick(this::tick);
        }

        private void tick() {
            for (Bird bird : s.loft().birds) {
                FledgeBird b = body(s, bird);
                if (b == null || b.aim() == null || !b.aim().catchable() || b.aim().opens() <= 0) continue;
                if (seen.add(b.approach())) {
                    came.add(b.aim().how());
                    who.add(bird);
                    opens.add(b.aim().opens());
                }
                int n = came.size() - 1;
                if (n >= when.length || got.size() > n || when[n] == null || b.into() != b.aim().opens() + when[n]) continue;
                while (got.size() < n) got.add(Pressed.NOTHING);
                got.add(Play.lift(s.owner, b.approach(), b.into()));
            }
        }
    }

    // ---- On record ----

    private static void neverFall(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird b = s.add(Stage.FLIER, SLATE);
        b.learn(Manoeuvre.HUSH);
        b.grades.put(Manoeuvre.HUSH, Grade.FLOURISHED);
        b.grades.put(Manoeuvre.STOOP, Grade.CLEAN);
        for (boolean beat : new boolean[] {false, true}) for (boolean far : new boolean[] {false, true}) b.caught(Manoeuvre.HUSH, beat, false, far);
        b.caught(Manoeuvre.HUSH, false, true, true);
        s.check(b.grade(Manoeuvre.HUSH) == Grade.FLOURISHED && b.ribbons.isEmpty(), "no catch should change it, late or away from a homecoming, and it is " + b.grade(Manoeuvre.HUSH) + " " + b.ribbons);
        b.copies(Manoeuvre.HUSH, Grade.ROUGH);
        s.check(b.grade(Manoeuvre.HUSH) == Grade.FLOURISHED, "nor seeing it done worse");
        // Let go again where it teaches the same, and dying, being away and a restart.
        b.where = Where.CARRIED;
        s.goAway();
        s.check(s.lofts().release(s.owner, b), "it should go");
        s.owner.setHealth(1);
        s.saveAndRead();
        b = s.loft().bird(b.id);
        s.check(b.grade(Manoeuvre.HUSH) == Grade.FLOURISHED && b.grade(Manoeuvre.STOOP) == Grade.CLEAN, "nor being let go and the world shut");
        b.caught(Manoeuvre.SPIRAL, true, true, true);
        s.check(!b.knows(Manoeuvre.SPIRAL) && b.grade(Manoeuvre.SPIRAL) == Grade.ROUGH, "it can't be good at what it doesn't know");
        s.done();
    }

    /** From six ticks before the wings open until they shut, and for all eighteen ways at all three speeds: what's added to how it's held, and to where it's drawn, is nothing. */
    private static void quietZone(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Vec3 fist = new Vec3(0, 1, 0), side = new Vec3(0, 0, 1);
        for (Manoeuvre how : Manoeuvre.values()) for (int dive : Numbers.DIVE_TICKS) {
            Ways.Approach a = Ways.approach(how, fist, side, -0.6, dive, 1);
            for (Grade g : Grade.values()) {
                Flair was = Flair.at(g, how, a.opens(), a.beats(), 0);
                float most = 0, wide = 0;
                for (int i = 0; i <= a.closes() * 10; i++) {
                    float t = i / 10f;
                    Flair f = Flair.at(g, how, a.opens(), a.beats(), t);
                    if (t >= a.opens() - Flair.QUIET) s.check(f.plain(), how + " " + g + " at " + t + " of " + a.opens() + " is " + f);
                    s.check(Math.abs(f.left() - was.left()) < 0.09 && Math.abs(f.bank() - was.bank()) < 5 && Math.abs(f.aside() - was.aside()) < 0.1, how + " " + g + " jumps at " + t + " from " + was + " to " + f);
                    s.check(f.left() == 0 || f.right() == 0, "both wings at once is the sign to press");
                    most = Math.max(most, Math.abs(f.left()));
                    wide = Math.max(wide, Math.abs(f.aside()));
                    was = f;
                }
                s.check(g != Grade.CLEAN || most == 0 && was.equals(Flair.NONE), "clean is as it was");
                s.check(g != Grade.FLOURISHED || was.ribbon() && Flair.at(g, how, a.opens(), a.beats(), 0).ribbon() && most == 0, how + " should have its ribbons all the way");
                boolean tumbles = a.beats().stream().anyMatch(b -> b.act() == Act.TUMBLE);
                s.check(g != Grade.ROUGH || was.shed() >= 1 && (tumbles || most == 1 && wide >= 0.5f), how + " at " + dive + " should slip, and it goes " + most + " and " + wide + " and sheds " + was.shed());
            }
        }
        s.check(Flair.before(Grade.FLOURISHED, -Flair.ROUND_BEFORE + 30f).plain() && Flair.before(Grade.FLOURISHED, 0).roll() == 1 && Flair.before(Grade.FLOURISHED, 0).glide() == 0, "the roll is over when it comes down, and doesn't begin as it sets off");
        s.check(Flair.before(Grade.FLOURISHED, -8).roll() > 0.3 && Flair.before(Grade.ROUGH, -8).equals(Flair.NONE), "and only one that flourishes rolls");
        s.done();
    }

    private static void oldSave(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird b = s.add(Stage.FLIER, SLATE);
        b.learn(Manoeuvre.DROP);
        b.grades.put(Manoeuvre.DROP, Grade.FLOURISHED);
        b.ribbons.put(Manoeuvre.DROP, Down.EMBER);
        b.lastCaught = Manoeuvre.DROP;
        b.name = "Pip";
        b.releasedAt = Down.BRINE;
        JsonObject saved = Bird.CODEC.encodeStart(JsonOps.INSTANCE, b).getOrThrow().getAsJsonObject();
        Bird again = Bird.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        s.check(again.grade(Manoeuvre.DROP) == Grade.FLOURISHED && again.ribbon(Manoeuvre.DROP) == Down.EMBER && again.lastCaught == Manoeuvre.DROP && again.name.equals("Pip") && again.releasedAt == Down.BRINE, "it should all be kept: " + saved);
        saved.remove("lessons");
        saved.remove("name");
        Bird old = Bird.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        s.check(old.knows(Manoeuvre.DROP) && old.grade(Manoeuvre.DROP) == Grade.ROUGH && old.grade(Manoeuvre.STOOP) == Grade.ROUGH && old.name == null && old.marks.equals(SLATE), "from before there were any it should be rough");
        s.done();
    }

    private static void homecomingRules(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird b = s.add(Stage.FLIER, SLATE);
        for (Manoeuvre m : new Manoeuvre[] {Manoeuvre.SKIM, Manoeuvre.HANG, Manoeuvre.HUSH}) b.learn(m);
        s.check(b.comingHome() == Manoeuvre.HUSH, "all rough: the newest");
        b.releasedAt = Down.BINAH;
        b.caught(Manoeuvre.HUSH, true, true, false);
        s.check(b.grade(Manoeuvre.HUSH) == Grade.CLEAN && b.ribbons.isEmpty(), "a rough one is clean after it, from however near");
        b.grades.put(Manoeuvre.SKIM, Grade.CLEAN);
        b.learn(Manoeuvre.DROP);
        s.check(b.comingHome() == Manoeuvre.HUSH, "the newest that's clean, before a newer one that's rough");
        b.caught(Manoeuvre.HUSH, true, true, false);
        s.check(b.grade(Manoeuvre.HUSH) == Grade.FLOURISHED && b.ribbon(Manoeuvre.HUSH) == Down.BINAH, "flourished, with ribbons from where it was let go");
        s.check(b.comingHome() == Manoeuvre.SKIM, "then the other clean one");
        for (Manoeuvre m : b.all()) b.grades.put(m, Grade.FLOURISHED);
        b.caught(Manoeuvre.HANG, false, false, false);
        s.check(b.comingHome() == Manoeuvre.HANG, "with nothing left to win, the one they caught last");
        b.releasedAt = Down.EMBER;
        b.caught(Manoeuvre.HUSH, false, true, true);
        s.check(b.ribbon(Manoeuvre.HUSH) == Down.BINAH, "a late one changes no colour");
        b.caught(Manoeuvre.HUSH, true, false, true);
        s.check(b.ribbon(Manoeuvre.HUSH) == Down.BINAH, "nor one that wasn't a homecoming");
        b.caught(Manoeuvre.HUSH, true, true, true);
        s.check(b.ribbon(Manoeuvre.HUSH) == Down.EMBER, "and one in time does");
        s.done();
    }

    // ---- Catches ----

    private static void one(GameTestHelper helper, double off, int press, boolean gentle, Grade then, boolean beat) {
        Scene s = new Scene(helper);
        open(s, 1, off);
        s.loft().settings = new Settings(true, true, true, gentle);
        Bird b = s.add(Stage.FLIER, SLATE);
        b.learn(Manoeuvre.HUSH);
        s.lofts().reconcile(s.owner);
        Presser p = new Presser(s, press);
        s.check(Play.start(s.owner, body(s, b)), "it should come");
        int[] round = new int[1];
        helper.onEachTick(() -> {
            if (p.came.isEmpty() && body(s, b).act() == Act.ROUND) round[0]++;
        });
        helper.succeedWhen(() -> {
            Fist f = s.owner.getData(Fledge.FIST);
            s.check(f.bird() != null, "not caught yet: " + p.got + " " + p.came);
            s.check(p.got.equals(List.of(Pressed.CAUGHT)), "it should be caught, not " + p.got);
            s.check(round[0] >= Flair.ROUND_BEFORE - 1, "the round is at least 44 ticks, not " + round[0]);
            s.check(b.grade(p.came.getFirst()) == then, "it should be " + then + " at " + p.came + ", not " + b.grades);
            s.check(f.beat() == beat && f.lands() == then, "it should land as it is now: " + f);
            s.check(b.grades.size() == (then == Grade.ROUGH ? 0 : 1), "and nothing else should change: " + b.grades);
            s.done();
        });
    }

    private static void beatFar(GameTestHelper helper) {
        one(helper, 9, Numbers.BEAT_TICKS - 1, false, Grade.CLEAN, true);
    }

    private static void beatNear(GameTestHelper helper) {
        one(helper, 7, 0, false, Grade.ROUGH, true);
    }

    private static void lateInWindow(GameTestHelper helper) {
        one(helper, 9, Numbers.BEAT_TICKS, false, Grade.ROUGH, false);
    }

    private static void gentle(GameTestHelper helper) {
        one(helper, 9, Numbers.WINDOW_TICKS - 1, true, Grade.CLEAN, true);
    }

    // ---- Coming home ----

    private static Bird letGo(Scene s, long left) {
        Bird b = s.add(Stage.FLIER, KETER);
        b.learn(Manoeuvre.HUSH);
        b.grades.put(Manoeuvre.HUSH, Grade.CLEAN);
        b.where = Where.FLYING;
        b.flightLeft = left;
        b.releasedAt = Down.EMBER;
        // Let go where every test goes away to, so that it always comes in from the same side: with nowhere it was let go from, its side is taken from its own id, which is new every run.
        b.releasedFrom = net.minecraft.core.GlobalPos.of(s.level.dimension(), s.home.east(FledgeTests.AWAY));
        s.second();
        return b;
    }

    private static void homecoming(GameTestHelper helper) {
        Scene s = new Scene(helper);
        open(s, 2, 6);
        // One that sits nearer to them than it flies.
        Bird sits = s.add(Stage.FLIER, SLATE);
        Bird b = letGo(s, 500);
        s.check(b.where == Where.NEST && body(s, b) != null && body(s, b).homeward() && !body(s, b).circles(), "it should be on its way in");
        Presser p = new Presser(s, 1);
        ServerPlayer other = helper.makeMockServerPlayerInLevel();
        boolean[] called = new boolean[1];
        helper.onEachTick(() -> {
            FledgeBird body = body(s, b);
            if (called[0] || body == null || !body.circles() || body.into() < 30) return;
            s.check(!Play.start(other, body), "it comes to nobody else");
            Vec3 way = body.position().subtract(s.owner.getEyePosition());
            s.check(way.y > 1, "it should be up over the loft, not at " + body.position());
            float up = (float) Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
            // The other way is down as well: up over their shoulder it would still be before them when it's high.
            s.owner.setXRot(up);
            s.owner.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)) + 180);
            // Until the one that sits isn't there either.
            if (body(s, sits).calledBy(s.owner)) return;
            s.check(Play.lift(s.owner, 0, 0) == Pressed.NOTHING, "a fist held up the other way isn't for it");
            s.owner.setXRot(-up);
            s.owner.setYRot(s.owner.getYRot() - 180);
            s.check(Play.lift(s.owner, 0, 0) == Pressed.CALLED, "a fist held up at it brings it");
            called[0] = true;
            s.server.getPlayerList().remove(other);
        });
        helper.succeedWhen(() -> {
            s.check(s.owner.getData(Fledge.FIST).bird() != null, "not caught yet: " + called[0] + " " + p.came + " " + p.got);
            s.check(p.came.equals(List.of(Manoeuvre.HUSH)), "it should come by what it can learn to flourish, not " + p.came);
            s.check(p.opens.getFirst() == Ways.approach(Manoeuvre.HUSH, Vec3.ZERO, new Vec3(1, 0, 0), 0, Numbers.DIVE_TICKS[2], 1).opens(), "and as fast as they come");
            s.check(b.grade(Manoeuvre.HUSH) == Grade.FLOURISHED && b.ribbon(Manoeuvre.HUSH) == Down.EMBER, "with a flourish, from where it was let go: " + b.grades + b.ribbons);
            s.check(s.owner.getData(Fledge.FIST).lands() == Grade.FLOURISHED && !body(s, b).homeward(), "it bows, and it's home");
            s.done();
        });
    }

    private static void ignored(GameTestHelper helper) {
        Scene s = new Scene(helper);
        open(s, 1, 6);
        Bird b = letGo(s, 500);
        int[] circled = new int[1];
        helper.onEachTick(() -> {
            if (body(s, b) != null && body(s, b).circles()) circled[0]++;
        });
        helper.succeedWhen(() -> {
            FledgeBird body = body(s, b);
            s.check(circled[0] > 0 && !body.homeward() && body.idle() && body.act() == Act.SIT && body.position().distanceTo(s.loft().seat(s.level, b).at()) < 0.05, "it isn't on its perch yet, after " + circled[0]);
            s.check(circled[0] >= Numbers.CIRCLES_TICKS - 2 && circled[0] <= Numbers.CIRCLES_TICKS + 2, "it should wait for twenty seconds, not " + circled[0] + " ticks");
            s.check(b.grade(Manoeuvre.HUSH) == Grade.CLEAN && b.ribbons.isEmpty() && s.loft().birds.stream().anyMatch(e -> b.id.equals(e.parent)), "it costs nothing, and it lays all the same");
            s.done();
        });
    }

    private static void firstHome(GameTestHelper helper) {
        Scene s = new Scene(helper);
        open(s, 1, 14);
        Bird b = letGo(s, 0);
        FledgeBird body = body(s, b);
        s.check(b.changedUnseen && body.act() == Act.SLEEP && !body.homeward() && body.position().distanceTo(s.loft().seat(s.level, b).at()) < 0.05, "it should be asleep on its perch");
        s.check(Play.start(s.owner, body), "it can be called");
        Presser p = new Presser(s, 0);
        helper.succeedWhen(() -> {
            s.check(!p.got.isEmpty(), "not caught yet");
            s.check(b.grade(p.came.getFirst()) == Grade.CLEAN && b.ribbons.isEmpty(), "that's no homecoming: " + b.grades);
            s.done();
        });
    }

    // ---- The school ----

    private static void taught(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird one = s.add(Stage.CHICK, SLATE), two = s.add(Stage.CHICK, SLATE), grown = s.add(Stage.FLIER, SLATE);
        s.lofts().reconcile(s.owner);
        Life.copied(s.owner.getUUID(), s.loft(), Manoeuvre.DROP, Grade.ROUGH);
        Life.copied(s.owner.getUUID(), s.loft(), Manoeuvre.HANG, Grade.CLEAN);
        Life.copied(s.owner.getUUID(), s.loft(), Manoeuvre.HUSH, Grade.FLOURISHED);
        for (Bird b : List.of(one, two)) s.check(b.knows(Manoeuvre.DROP) && b.grade(Manoeuvre.DROP) == Grade.ROUGH && b.knows(Manoeuvre.HANG) && b.grade(Manoeuvre.HANG) == Grade.ROUGH
                && b.knows(Manoeuvre.HUSH) && b.grade(Manoeuvre.HUSH) == Grade.CLEAN, "every chick keeps what's shown to a fist, rough or, from a flourish, clean: " + b.learned + b.grades);
        s.check(grown.learned.isEmpty() && grown.grades.isEmpty(), "and a grown bird copies nobody");
        Bird home = s.loft().add(Stage.FLIER, Where.FLYING);
        home.learn(Manoeuvre.TIDE);
        home.grades.put(Manoeuvre.TIDE, Grade.FLOURISHED);
        home.flightLeft = 500;
        s.second();
        s.check(one.grade(Manoeuvre.TIDE) == Grade.CLEAN && two.knows(Manoeuvre.TIDE), "what's brought home goes by the same rule");
        s.done();
    }

    private static void practice(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = open(s, 2, 12);
        // Somewhere for chicks to stand.
        for (BlockPos at : BlockPos.betweenClosed(box.offset(-4, -1, -4), box.offset(4, -1, 4))) {
            s.level.setBlock(at, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            s.placed.add(at.immutable());
        }
        Bird parent = s.add(Stage.FLIER, SLATE), hers = s.add(Stage.CHICK, SLATE), other = s.add(Stage.CHICK, SLATE);
        parent.learn(Manoeuvre.HANG);
        parent.grades.put(Manoeuvre.HANG, Grade.FLOURISHED);
        hers.parent = parent.id;
        other.parent = UUID.randomUUID();
        s.lofts().reconcile(s.owner);
        Set<Act> did = new HashSet<>(), otherDid = new HashSet<>();
        double[] roof = {100};
        Vec3 top = NestBoxBlock.roof(box, s.level.getBlockState(box));
        helper.onEachTick(() -> {
            if (body(s, parent) == null) return;
            did.add(body(s, hers).act());
            otherDid.add(body(s, other).act());
            if (body(s, parent).act() == Act.LAND) roof[0] = Math.min(roof[0], body(s, parent).position().distanceTo(top));
        });
        s.check(Life.practise(s.level, s.owner.getUUID(), s.loft(), body(s, parent), s.owner), "it should have room");
        s.check(!hers.knows(Manoeuvre.HANG), "not before it has seen it");
        helper.runAfterDelay(330, () -> {
            s.check(hers.knows(Manoeuvre.HANG) && hers.grade(Manoeuvre.HANG) == Grade.CLEAN && did.contains(Act.COPY_TOPPLE), "its own chick copies it and keeps it: " + hers.learned + hers.grades + did);
            s.check(other.learned.isEmpty() && other.grades.isEmpty() && otherDid.contains(Act.HOP) && !otherDid.contains(Act.COPY_TOPPLE), "the other only flaps: " + other.learned + otherDid);
            s.check(parent.grades.equals(java.util.Map.of(Manoeuvre.HANG, Grade.FLOURISHED)) && parent.lastCaught == null && parent.ribbons.isEmpty(), "and it's no better for it: " + parent.grades);
            s.check(roof[0] < 0.5, "it should have come down on the roof, and came no nearer than " + roof[0]);
            FledgeBird b = body(s, parent);
            s.check(b.act() == Act.SIT && b.position().distanceTo(s.loft().seat(s.level, parent).at()) < 0.05, "it should be back on its perch, not " + b.act() + " at " + b.position());
            s.done();
        });
    }

    private static void school(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = open(s, 12, 9);
        for (int i = 0; i < Numbers.MAX_BODIES; i++) {
            Bird b = s.add(Stage.FLIER, i % 3 == 0 ? Marks.PLAIN : KETER);
            b.learn(Manoeuvre.values()[1 + i]);
        }
        BlockPos hay = box.offset(-3, 0, 4);
        s.level.setBlock(hay, Blocks.HAY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        s.placed.add(hay);
        s.lofts().reconcile(s.owner);
        s.noon();
        Life.on = true;
        Set<Bird> went = new HashSet<>();
        int[] most = new int[1], ticks = new int[1];
        java.util.Map<Bird, java.util.Map<Manoeuvre, Grade>> before = new java.util.HashMap<>();
        for (Bird b : s.loft().birds) before.put(b, java.util.Map.copyOf(b.grades));
        helper.onEachTick(() -> {
            if (!Life.on) return;
            // Two that fly down to preen each other are no part of the school.
            s.loft().lastWhim = Life.Whim.TWO_PREEN.ordinal();
            ticks[0]++;
            int up = 0;
            for (Bird b : s.loft().birds) {
                FledgeBird body = body(s, b);
                if (body == null) continue;
                if (body.act().flies() || body.act() == Act.FLARE) {
                    up++;
                    went.add(b);
                }
            }
            most[0] = Math.max(most[0], up);
            s.check(up <= 2, up + " in the air at once");
            if (went.size() == Numbers.MAX_BODIES) {
                Life.on = false;
                s.check(ticks[0] <= 1200, "it took " + ticks[0]);
                for (Bird b : s.loft().birds) s.check(b.grades.equals(before.get(b)), "practice made it better");
                s.done();
            } else if (ticks[0] > 1200) {
                Life.on = false;
                s.check(false, "only " + went.size() + " of twelve had gone anywhere in a minute");
            }
        });
    }

    private static void beside(GameTestHelper helper) {
        Scene s = new Scene(helper);
        open(s, 1, 2);
        Bird b = s.add(Stage.FLIER, SLATE);
        s.lofts().reconcile(s.owner);
        s.check(Life.practise(s.level, s.owner.getUUID(), s.loft(), body(s, b), s.owner), "it should have room");
        s.check(body(s, b).act() == Act.STRETCH && body(s, b).inTheAir(), "it should stretch first, not " + body(s, b).act());
        helper.runAfterDelay(Numbers.STRETCH_TICKS + 5, () -> {
            s.check(body(s, b).act() == Act.ROUND, "and then go, and it's in " + body(s, b).act());
            s.check(body(s, b).free(), "and it can be called away from it");
            s.done();
        });
    }

    // ---- The string ----

    private static Bird[] three(Scene s) {
        open(s, 3, 9);
        Bird[] all = new Bird[3];
        for (int i = 0; i < 3; i++) all[i] = s.add(Stage.FLIER, SLATE);
        all[1].learn(Manoeuvre.DROP);
        all[1].learn(Manoeuvre.HUSH);
        s.lofts().reconcile(s.owner);
        // It was caught before, and would come by another way if it were called.
        body(s, all[1]).shown = 1;
        return all;
    }

    private static void stringNewest(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Bird[] b = three(s);
        Presser p = new Presser(s, 0, 0, 0);
        Play.start(s.owner, body(s, b[0]));
        Set<Act> after = new HashSet<>();
        helper.onEachTick(() -> {
            if (p.who.size() == 2 && body(s, b[0]) != null) after.add(body(s, b[0]).act());
        });
        helper.succeedWhen(() -> {
            s.check(p.got.size() == 3, "three should have come, and it's " + p.came);
            s.check(p.who.equals(List.of(b)), "in the order they perch");
            s.check(p.came.equals(List.of(Manoeuvre.STOOP, Manoeuvre.HUSH, Manoeuvre.STOOP)), "each by its newest way, not " + p.came);
            s.check(body(s, b[0]).position().distanceTo(s.loft().seat(s.level, b[0]).at()) < 0.05 && after.stream().allMatch(a -> a == Act.ROUND || a == Act.LAND || a == Act.SIT), "the first should be straight back on its perch: " + after);
            s.done();
        });
    }

    private static void ends(GameTestHelper helper, Integer second, int came) {
        Scene s = new Scene(helper);
        Bird[] b = three(s);
        // Caught, then missed, then (if the same one comes again) caught.
        Presser p = new Presser(s, 0, second, 0);
        Play.start(s.owner, body(s, b[0]));
        helper.succeedWhen(() -> {
            s.check(p.who.size() >= 2 && Play.of(s.owner.getUUID()) == null, "still going, with " + p.came);
            s.check(p.who.size() == came && !p.who.contains(b[2]), "nobody else should have come after a miss: " + p.came + p.got);
            s.done();
        });
    }

    private static void stringLate(GameTestHelper helper) {
        ends(helper, null, 3);
    }

    private static void stringEarly(GameTestHelper helper) {
        ends(helper, -1, 2);
    }

    private static void told(GameTestHelper helper) {
        Scene s = new Scene(helper);
        open(s, 1, 9);
        Bird b = s.add(Stage.FLIER, SLATE);
        s.lofts().reconcile(s.owner);
        // Too late, too late, and caught but late in the window.
        Presser p = new Presser(s, Numbers.WINDOW_TICKS, Numbers.WINDOW_TICKS, Numbers.BEAT_TICKS + 1);
        Play.start(s.owner, body(s, b));
        helper.onEachTick(() -> {
            if (p.got.size() < 3) s.check(!s.loft().toldGentler, "not after " + p.got);
        });
        helper.succeedWhen(() -> {
            s.check(p.got.size() == 3, "not yet: " + p.got);
            s.check(p.got.equals(List.of(Pressed.LATE, Pressed.LATE, Pressed.CAUGHT)) && s.loft().toldGentler, "they should have been told by now, after " + p.got);
            s.check(Loft.CODEC.parse(JsonOps.INSTANCE, Loft.CODEC.encodeStart(JsonOps.INSTANCE, s.loft()).getOrThrow()).getOrThrow().toldGentler, "once and for all");
            s.done();
        });
    }

    // ---- Names, spots and the page ----

    private static void named(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird flier = s.add(Stage.FLIER, SLATE), chick = s.add(Stage.CHICK, SLATE);
        s.lofts().reconcile(s.owner);
        ItemStack tags = new ItemStack(Items.NAME_TAG, 3);
        ServerPlayer other = helper.makeMockServerPlayerInLevel();
        other.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        s.owner.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, tags);
        s.owner.interactOn(body(s, flier), InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.check(flier.name == null && tags.getCount() == 3, "a tag with nothing on it does nothing");
        tags.set(DataComponents.CUSTOM_NAME, Component.literal("Pip"));
        other.setItemInHand(InteractionHand.MAIN_HAND, tags.copy());
        other.interactOn(body(s, flier), InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.check(flier.name == null && other.getMainHandItem().getCount() == 3, "nobody else names it");
        s.owner.interactOn(body(s, flier), InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.owner.interactOn(body(s, chick), InteractionHand.MAIN_HAND, Vec3.ZERO);
        s.check("Pip".equals(flier.name) && "Pip".equals(chick.name) && tags.getCount() == 1, "it should be used up on each: " + flier.name + chick.name + tags.getCount());
        s.check(body(s, flier).getCustomName().getString().equals("Pip") && !body(s, flier).isCustomNameVisible(), "and it shows when it's looked at");
        s.saveAndRead();
        s.lofts().reconcile(s.owner);
        s.check(s.loft().bird(flier.id).name.equals("Pip") && body(s, s.loft().bird(flier.id)).hasCustomName(), "it's kept");
        s.server.getPlayerList().remove(other);
        s.done();
    }

    private static void cauldron(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        BlockPos at = s.home.offset(3, 0, 3);
        s.level.setBlock(at, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(at.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.placed.add(at);
        Bird brine = s.add(Stage.FLIER, new Marks(Down.BRINE, Crown.HALO, Wings.TWO, Tail.STUB, null));
        s.lofts().reconcile(s.owner);
        Loft.Seat seat = Spots.of(s.level, s.loft(), body(s, brine));
        s.check(seat != null && seat.at().distanceTo(Vec3.atBottomCenterOf(at.above())) < 0.6, "it should like the empty one, not " + seat);
        body(s, brine).spotAt(seat);
        s.level.setBlock(at, Blocks.WATER_CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
        s.check(Spots.still(s.level, s.loft(), body(s, brine)), "and stay when it rains into it");
        s.done();
    }

    private static void page(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird b = s.add(Stage.FLIER, SLATE);
        b.name = "Pip";
        b.learn(Manoeuvre.DROP);
        b.learn(Manoeuvre.HUSH);
        b.grades.put(Manoeuvre.HUSH, Grade.FLOURISHED);
        b.ribbons.put(Manoeuvre.HUSH, Down.PARADISE);
        b.grades.put(Manoeuvre.STOOP, Grade.CLEAN);
        FledgePage.Row row = FledgePage.Row.of(b);
        var buf = io.netty.buffer.Unpooled.buffer();
        FledgePage.Row.STREAM.encode(buf, row);
        FledgePage.Row there = FledgePage.Row.STREAM.decode(buf);
        s.check(there.equals(row) && there.name().equals("Pip"), "it should arrive as it was sent: " + there);
        s.check(there.knows().equals(List.of(new FledgePage.Lesson(Manoeuvre.HUSH, Grade.FLOURISHED, Down.PARADISE), new FledgePage.Lesson(Manoeuvre.DROP, Grade.ROUGH, null), new FledgePage.Lesson(Manoeuvre.STOOP, Grade.CLEAN, null))), "the page should have each: " + there.knows());
        Settings asked = new Settings(false, true, false, true);
        Settings.STREAM.encode(buf, asked);
        s.check(Settings.STREAM.decode(buf).equals(asked) && !Settings.FIRST.wholeCatch(), "and the switch, which is off to begin with");
        s.done();
    }
}
