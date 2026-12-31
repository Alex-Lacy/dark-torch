package darktorch.garden.yard;

import static darktorch.garden.yard.YardFieldTests.yard;
import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.then;

import com.mojang.serialization.JsonOps;
import darktorch.garden.yard.YardFieldTests.Yards;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Children who go off to school (The Yard, section 20). Registered with {@link YardToysTests}. */
final class YardSchoolTests {
    private YardSchoolTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "school_takes_a_child_you_tap", 9000, YardSchoolTests::goes);
        add(event, "school_takes_nobody_you_leave_or_carry_off", 6000, YardSchoolTests::stays);
        add(event, "school_takes_three", 6000, YardSchoolTests::full);
        add(event, "school_shows_what_she_taught_it", 2400, YardSchoolTests::shows);
    }

    private static String kept(Life l) {
        return Life.CODEC.encodeStart(JsonOps.INSTANCE, l).getOrThrow().toString();
    }

    private static void taps(Yards y, Life l) {
        ServerLevel level = y.p().level();
        level.getBlockState(l.home.pos()).useWithoutItem(level, y.p(), new BlockHitResult(l.home.at(), Direction.UP, l.home.pos(), false));
    }

    /** Lifted, and down beside one of them. */
    private static void among(GameTestHelper helper, Yards y, FieldDay d, Life l, Runnable then) {
        check(helper, Carry.lift(Lives.of(helper.getLevel().getServer()), y.p(), l, false), "she should come up");
        after(helper, 3, () -> {
            Vec3 by = d.visitors.getFirst().position(), to = Hops.nearest(helper.getLevel(), by, 2, v -> v.distanceTo(by) > 0.8);
            y.p().snapTo(to.add(1, 0, 0));
            check(helper, Carry.down(y.p(), to), "down she goes");
            after(helper, 3, then);
        });
    }

    private static void goes(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 3);
        Lives lives = Lives.of(helper.getLevel().getServer());
        Life l = y.all().getFirst();
        l.stone = "hod";
        after(helper, 5, () -> YardFieldTests.day(helper, y, School.HILL, 9, d -> among(helper, y, d, l, () -> {
            check(helper, l.where() == Life.Where.HOME && lives.body(l) != null, "she isn't gone till she's tapped");
            lives.body(l).interact(y.p(), InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, l.where() == Life.Where.SCHOOL && l.raised.school() == School.HILL && lives.body(l) == null, "off she goes: " + l.where());
            YardChild like = d.pupils.get(l.id);
            check(helper, like != null && d.visitors.size() == 4 && like.life() == null && like.stone().equals("hod") && like.wears(Part.LEAF_HAT), "and hops off with them");
            then(helper, () -> y.day() == null, () -> {
                check(helper, like.isRemoved() && helper.getLevel().getBlockState(l.home.pos()).is(Yard.PLINTH.get()), "she's gone, and her plinth isn't");
                lives.found(helper.getLevel(), on(at, 4, 0, 0), y.p().getUUID(), true);
                String was = kept(l);
                after(helper, 5, () -> {
                    FieldDay again = FieldDay.begins(y.p(), y.pennant(), School.HILL, false);
                    check(helper, again != null && again.visitors.size() == 3 && again.pupils.size() == 1, "she should come with them");
                    YardChild her = again.pupils.get(l.id);
                    check(helper, her.stone().equals("hod") && her.wears(Part.LEAF_HAT) && her.leaning() == 3 && Tricks.passing(her) && her.life() == null, "in her own stone and hat");
                    then(helper, () -> again.taught != null, () -> {
                        check(helper, again.taught == Part.LEAF_HAT, "she's taught them what she's best at, not " + again.taught);
                        check(helper, again.theirScore(again.events.getFirst()) == School.HILL.score + 1, "they're better by one");
                        check(helper, kept(l).equals(was), "nothing's written down of her: " + was + " but " + kept(l));
                        taps(y, l);
                        check(helper, l.where() == Life.Where.SCHOOL, "not in the middle of a day");
                        again.off();
                        check(helper, l.where() == Life.Where.HOME && lives.body(l) != null && l.knows(School.HILL.trick()) && her.isRemoved(), "home when it's over, and knows what they know");
                        FieldDay after = FieldDay.begins(y.p(), y.pennant(), School.HILL, false);
                        check(helper, after != null && after.pupils.isEmpty() && after.theirScore(after.events.getFirst()) == School.HILL.score, "and her point's gone with her");
                        after.off();
                        lives.goesToSchool(l, School.POND);
                        taps(y, l);
                        check(helper, l.where() == Life.Where.HOME && l.knows(School.POND.trick()) && l.raised.school() == null, "at any other time she's home at once");
                        lives.ofOwner(y.p().getUUID()).stream().filter(o -> !y.all().contains(o)).toList().forEach(lives::forget);
                        y.ends(helper);
                    });
                });
            });
        })));
    }

    private static void stays(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        Lives lives = Lives.of(helper.getLevel().getServer());
        Life l = y.all().getFirst();
        after(helper, 5, () -> YardFieldTests.day(helper, y, School.HILL, 9, d -> among(helper, y, d, l, () -> {
            check(helper, Carry.lift(lives, y.p(), l, false), "up again");
            after(helper, 3, () -> {
                check(helper, Carry.down(y.p(), on(at, -8, 0, -2)), "and down somewhere else");
                after(helper, 3, () -> {
                    check(helper, !FieldDay.sendsOff(y.p(), lives.body(l)) && l.where() == Life.Where.HOME, "she's staying");
                    among(helper, y, d, l, () -> after(helper, 300, () -> {
                        check(helper, y.day() == d && d.visitors.stream().noneMatch(YardChild::isRemoved), "they wait for her");
                        y.p().snapTo(on(at, 0, 0, -14));
                        after(helper, 5, () -> {
                            check(helper, !FieldDay.sendsOff(y.p(), lives.body(l)) && l.where() == Life.Where.HOME, "and if you walk off she stays");
                            then(helper, () -> y.day() == null, () -> y.ends(helper));
                        });
                    }));
                });
            });
        })));
    }

    private static void full(GameTestHelper helper, BlockPos at) {
        Yards y = yard(helper, at, 0);
        Lives lives = Lives.of(helper.getLevel().getServer());
        List<Life> more = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) more.add(lives.found(helper.getLevel(), on(at, i * 2 - 2, 0, -2), y.p().getUUID(), true));
        more.forEach(l -> lives.goesToSchool(l, School.HILL));
        Life l = y.all().getFirst();
        after(helper, 5, () -> YardFieldTests.day(helper, y, School.HILL, 9, d -> {
            check(helper, d.pupils.size() == 3 && d.theirScore(d.events.getFirst()) == School.HILL.score + 3, "three of them are yours");
            among(helper, y, d, l, () -> {
                boolean[] shook = {false};
                YardChild c = lives.body(l);
                then(helper, () -> shook[0] |= c.act() == Acts.SHAKE, () -> {
                    check(helper, !FieldDay.sendsOff(y.p(), c) && l.where() == Life.Where.HOME, "a fourth isn't going");
                    more.forEach(lives::forget);
                    y.ends(helper);
                });
            });
        }));
    }

    /** Each part, once: whatever she's had most of, or if it's all one, what she has on. */
    private static void shows(GameTestHelper helper, BlockPos at) {
        Life l = new Life(java.util.UUID.randomUUID(), java.util.UUID.randomUUID());
        check(helper, Pupils.practised(l) == null, "she's nothing to teach them yet");
        l.tricks.add("ring");
        check(helper, Pupils.practised(l) == Part.BELL, "only what she's seen");
        l.given(Part.SCARF);
        check(helper, Pupils.practised(l) == Part.SCARF, "sooner what she's been given");
        for (int i = 0; i < 3; i++) l.given(Part.HORNS);
        l.given(Part.LEAF_HAT);
        check(helper, Pupils.practised(l) == Part.HORNS, "and most of all what she's had most of");
        helper.succeed();
    }
}
