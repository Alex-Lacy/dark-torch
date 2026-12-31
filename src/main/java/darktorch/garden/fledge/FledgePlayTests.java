package darktorch.garden.fledge;

import darktorch.garden.fledge.FledgeTests.Scene;
import darktorch.garden.fledge.Play.Pressed;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The catching game: when a press is right, what each miss does, and whose fist a bird comes to. */
final class FledgePlayTests {
    private FledgePlayTests() {}

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "the_window_opens_and_shuts_on_the_tick", FledgePlayTests::window);
        FledgeTests.add(event, "every_way_down_opens_three_blocks_off", FledgePlayTests::ways);
        FledgeTests.add(event, "pressed_too_early_it_lands_at_their_feet_and_goes_home", FledgePlayTests::early);
        FledgeTests.add(event, "pressed_in_time_it_sits_on_the_fist_and_then_goes_home", FledgePlayTests::caught);
        FledgeTests.add(event, "never_pressed_it_goes_by_three_times_and_goes_home", FledgePlayTests::late);
        FledgeTests.add(event, "a_catch_brings_the_next_bird_and_a_miss_ends_it", FledgePlayTests::string);
        FledgeTests.add(event, "for_anybody_else_it_only_flies_past", FledgePlayTests::visitor);
        FledgeTests.add(event, "a_full_hand_or_a_second_press_does_nothing", FledgePlayTests::refused);
        FledgeTests.add(event, "a_perch_swung_in_its_absence_is_missed_once", FledgePlayTests::overshoots);
        FledgeTests.add(event, "a_caught_bird_can_be_taken_along", FledgePlayTests::ridden);
    }

    /** An owner at home by a perch with fliers, and a note of all that the first of them does. */
    private static final class Game {
        final Scene s;
        final BlockPos perch;
        final Bird[] birds;
        final List<Act> did = new ArrayList<>();
        /** What to press at, by ticks into an approach, or -1 for never. Relative to when the window opens. */
        int press = NEVER;
        Pressed got;
        long pressedAt;

        Game(GameTestHelper helper, int fliers) {
            s = new Scene(helper);
            s.box();
            perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
            birds = new Bird[fliers];
            for (int i = 0; i < fliers; i++) birds[i] = s.add(Stage.FLIER, Marks.PLAIN);
            s.lofts().reconcile(s.owner);
            helper.onEachTick(this::watch);
        }

        void watch() {
            FledgeBird b = body(0);
            if (b == null) return;
            if (did.isEmpty() || did.getLast() != b.act()) did.add(b.act());
            Course.Aim aim = b.aim();
            if (press == NEVER || aim == null || aim.opens() <= 0 || b.approach() == pressedAt || b.into() != aim.opens() + press) return;
            pressedAt = b.approach();
            got = Play.lift(s.owner, b.approach(), b.into());
        }

        FledgeBird body(int i) {
            return Lofts.body(s.owner.getUUID(), birds[i]);
        }

        boolean call() {
            return body(0).interact(s.owner, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction();
        }

        /** Once it's all over and the bird has sat again for a moment. */
        void after(Runnable then) {
            int[] still = new int[1];
            helper().onEachTick(() -> {
                FledgeBird b = body(0);
                boolean rests = b != null && Play.of(s.owner.getUUID()) == null && b.act() == Act.SIT && b.position().distanceTo(s.loft().seat(s.level, birds[0]).at()) < 0.05;
                if (still[0] < 0) return;
                still[0] = rests ? still[0] + 1 : 0;
                if (still[0] < 10) return;
                still[0] = -1;
                then.run();
            });
        }

        private GameTestHelper helper() {
            return s.helper;
        }

        void settled() {
            FledgeBird b = body(0);
            s.check(b.act() == Act.SIT && b.position().distanceTo(s.loft().seat(s.level, birds[0]).at()) < 0.05, "it should be back on its perch, not at " + b.position() + " in " + b.act() + " after " + did);
            s.check(Play.of(s.owner.getUUID()) == null && !s.owner.getData(Fledge.FIST).up(), "the game should be over");
        }
    }

    private static final int NEVER = Integer.MIN_VALUE;

    private static void window(GameTestHelper helper) {
        Scene s = new Scene(helper);
        int opens = 26, shuts = 34;
        s.check(Play.judge(25, opens, shuts) == Pressed.EARLY && Play.judge(26, opens, shuts) == Pressed.CAUGHT && Play.judge(33, opens, shuts) == Pressed.CAUGHT && Play.judge(34, opens, shuts) == Pressed.LATE, "25, 26, 33 and 34 should be early, caught, caught and late");
        s.check(Play.allowed(33, 36, 0) == 33, "word of a press takes a moment to come");
        s.check(Play.allowed(33, 41, 100) == 36, "but not that long");
        s.check(Play.allowed(10, 40, 100_000) == 40 - Numbers.PING_MAX, "however bad the line is");
        s.check(Play.allowed(30, 26, 0) == 26, "nobody has seen what hasn't been yet");
        s.done();
    }

    private static void ways(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Vec3 fist = new Vec3(0, 1, 0), side = new Vec3(0, 0, 1);
        for (Manoeuvre how : Manoeuvre.values()) for (int pace = 0; pace < 3; pace++) {
            Ways.Approach a = Ways.approach(how, fist, side, -0.6, Numbers.DIVE_TICKS[pace], 1);
            double open = a.path().at((double) a.opens() / a.ticks()).distanceTo(fist), shut = a.path().at((double) a.closes() / a.ticks()).distanceTo(fist);
            s.check(open > 2.5 && open < 3.5 && shut < 1.1, how + " opens its wings " + open + " off and shuts them " + shut + " off");
            s.check(a.closes() - a.opens() == (how == Manoeuvre.HOMECOMING ? 12 : 8), "the window is " + (a.closes() - a.opens()));
            Vec3 was = a.path().at(0);
            for (int t = 1; t <= a.ticks(); t++) {
                Vec3 now = a.path().at((double) t / a.ticks());
                s.check(now.distanceTo(was) < 2, how + " jumps " + now.distanceTo(was) + " at " + t + " of " + a.ticks());
                was = now;
            }
        }
        s.done();
    }

    private static void early(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.press = -1;
        g.s.check(g.call(), "it should come when it's called");
        g.after(() -> {
            g.s.check(g.got == Pressed.EARLY, "the tick before should be too early, and it was " + g.got);
            g.s.check(g.did.contains(Act.EARLY_MISS) && !g.did.contains(Act.ON_FIST) && !g.did.contains(Act.LATE_MISS), "it should have landed at their feet, and it did " + g.did);
            g.settled();
            g.s.done();
        });
    }

    private static void caught(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.press = Numbers.WINDOW_TICKS - 1;
        g.call();
        boolean[] held = new boolean[1];
        helper.onEachTick(() -> {
            Fist f = g.s.owner.getData(Fledge.FIST);
            FledgeBird b = g.body(0);
            if (b == null || b.act() != Act.ON_FIST) return;
            held[0] = true;
            g.s.check(f.up() && f.bird() != null && f.body() == b.getId(), "everyone should be told it's on the fist");
            g.s.check(b.position().distanceTo(Fist.of(g.s.owner)) < 0.05, "it should be where the fist is");
        });
        g.after(() -> {
            g.s.check(g.got == Pressed.CAUGHT && held[0], "the last tick of the window should be right, and it was " + g.got + ", " + g.did);
            g.s.check(!g.did.contains(Act.LATE_MISS) && !g.did.contains(Act.EARLY_MISS), "it didn't miss, and it did " + g.did);
            g.settled();
            g.s.done();
        });
    }

    private static void late(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.call();
        g.after(() -> {
            g.s.check(g.did.stream().filter(a -> a == Act.FLARE).count() == Numbers.PASSES && g.did.stream().filter(a -> a == Act.LATE_MISS).count() == Numbers.PASSES, "it should have come by three times, and it did " + g.did);
            g.settled();
            g.s.done();
        });
    }

    private static void string(GameTestHelper helper) {
        Game g = new Game(helper, 3);
        g.press = 1;
        g.call();
        List<FledgeBird> came = new ArrayList<>();
        helper.onEachTick(() -> {
            for (int i = 0; i < 3; i++) {
                FledgeBird b = g.body(i);
                if (b == null || b.aim() == null || b.aim().opens() <= 0) continue;
                if (came.contains(b)) continue;
                came.add(b);
                g.s.check(came.size() == i + 1, "they should come in the order they perch");
            }
        });
        g.after(() -> {
            g.s.check(g.got == Pressed.CAUGHT, "the first should be caught");
            g.s.check(came.size() == 2, "the second should have come, been missed, and been the last, and " + came.size() + " came");
            g.settled();
            g.s.done();
        });
    }

    private static void visitor(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        ServerPlayer other = helper.makeMockServerPlayerInLevel();
        other.connection.markClientLoaded();
        other.snapTo(g.s.owner.position().add(1, 0, 1));
        g.s.check(g.body(0).interact(other, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "it should fly for them");
        helper.onEachTick(() -> {
            FledgeBird b = g.body(0);
            if (b != null && b.aim() != null && b.into() == b.aim().opens() + 1) g.s.check(Play.lift(other, b.approach(), b.into()) == Pressed.NOTHING, "it isn't theirs to catch");
        });
        g.after(() -> {
            g.s.check(g.did.contains(Act.STOOP) && g.did.contains(Act.LATE_MISS) && !g.did.contains(Act.FLARE) && !g.did.contains(Act.ON_FIST), "it should have flown past with its wings shut, and it did " + g.did);
            g.s.check(other.getData(Fledge.FIST).bird() == null, "it's on their fist");
            g.s.server.getPlayerList().remove(other);
            g.settled();
            g.s.done();
        });
    }

    private static void refused(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        g.s.check(!g.call() && Play.lift(g.s.owner, 0, 0) == Pressed.NOTHING, "not with a full hand");
        g.s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        // It's behind them.
        g.s.owner.setYRot(90);
        g.s.check(Play.lift(g.s.owner, 0, 0) == Pressed.NOTHING, "a fist held up the other way calls nobody");
        g.s.owner.setYRot(-90);
        g.s.check(Play.lift(g.s.owner, 0, 0) == Pressed.CALLED, "held up at it, it does");
        g.s.check(!g.call(), "it's on its way already");
        g.s.check(Play.lift(g.s.owner, 0, 0) == Pressed.NOTHING, "nothing on the way round");
        boolean[] once = new boolean[1];
        helper.onEachTick(() -> {
            FledgeBird b = g.body(0);
            if (once[0] || b == null || b.aim() == null || b.aim().opens() <= 0) return;
            if (b.into() == b.aim().closes()) {
                once[0] = true;
                g.s.check(Play.lift(g.s.owner, b.approach() + 1, b.into()) == Pressed.NOTHING, "that was some other approach");
                g.s.check(Play.lift(g.s.owner, b.approach(), b.into()) == Pressed.LATE, "that's too late");
                g.s.check(Play.lift(g.s.owner, b.approach(), b.aim().opens() + 1) == Pressed.NOTHING, "a second press does nothing");
            }
        });
        g.after(() -> {
            g.s.check(g.did.stream().filter(a -> a == Act.LATE_MISS).count() == Numbers.PASSES + 1 && !g.did.contains(Act.ON_FIST), "too late, it goes by and comes again, and it did " + g.did);
            g.settled();
            g.s.done();
        });
    }

    private static void overshoots(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.call();
        helper.runAfterDelay(20, () -> g.s.use(g.perch));
        helper.runAfterDelay(500, () -> {
            g.s.check(g.did.stream().filter(a -> a == Act.NO_PERCH).count() == 1 && g.did.getLast() == Act.SIT, "it should have come down on nothing, once, and it did " + g.did);
            g.settled();
            g.did.clear();
            g.body(0).bob();
            g.body(0).fly(List.of(g.body(0).position(), g.body(0).position().add(2, 2, 0), g.body(0).position().add(0, 2, 3)), 2, g.body(0)::home);
        });
        helper.runAfterDelay(590, () -> {
            g.s.check(!g.did.contains(Act.NO_PERCH), "now it knows where the arm is");
            g.settled();
            g.s.done();
        });
    }

    private static void ridden(GameTestHelper helper) {
        Game g = new Game(helper, 1);
        g.press = 0;
        g.call();
        boolean[] taken = new boolean[1];
        helper.onEachTick(() -> {
            FledgeBird b = g.body(0);
            if (taken[0] || b == null || b.act() != Act.ON_FIST) return;
            g.s.owner.setShiftKeyDown(true);
            taken[0] = g.s.lofts().letGo(g.s.owner);
            g.s.check(taken[0] && g.birds[0].where == Where.CARRIED && g.s.owner.getData(Fledge.SLING).flier() != null, "it should be on the back");
        });
        helper.runAfterDelay(200, () -> {
            g.s.check(taken[0] && !g.s.owner.getData(Fledge.FIST).up() && Play.of(g.s.owner.getUUID()) == null, "and off the fist");
            g.s.done();
        });
    }
}
