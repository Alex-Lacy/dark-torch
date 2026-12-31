package darktorch.garden.yard;

import static darktorch.garden.yard.LivesTests.ends;
import static darktorch.garden.yard.LivesTests.lives;
import static darktorch.garden.yard.LivesTests.player;
import static darktorch.garden.yard.YardTests.after;
import static darktorch.garden.yard.YardTests.check;
import static darktorch.garden.yard.YardTests.on;
import static darktorch.garden.yard.YardTests.then;

import com.mojang.serialization.JsonOps;
import darktorch.garden.yard.Raising.Stage;
import darktorch.garden.yard.Raising.Tally;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** How a child's raised: what counts and for how much, her ranks, what's kept of it, and being dressed (The Yard, section 18). */
final class YardRaisingTests {
    private YardRaisingTests() {}

    static void register(RegisterGameTestsEvent event) {
        YardTests.add(event, "raised_how_shes_raised_is_kept", 40, YardRaisingTests::kept);
        YardTests.add(event, "raised_what_you_ask_for_counts_three", 60, YardRaisingTests::counts);
        YardTests.add(event, "raised_everything_she_does_is_of_a_kind", 40, YardRaisingTests::kinds);
        YardTests.add(event, "raised_ranks_wait_for_her_mark", 40, YardRaisingTests::ranks);
        YardTests.add(event, "raised_a_slide_you_ask_for_counts", 600, YardRaisingTests::slides);
        YardTests.add(event, "raised_at_school_her_plinth_stays", 100, YardRaisingTests::school);
        YardTests.add(event, "raised_marks_above_hand_down_their_moves", 40, YardRaisingTests::marks);
    }

    static Raising.Mark mark(Tally calling, Temperament t, int build) {
        return new Raising.Mark(UUID.randomUUID(), calling, t, build, Optional.empty());
    }

    private static void kept(GameTestHelper helper, BlockPos at) {
        Life l = new Life(UUID.randomUUID(), UUID.randomUUID());
        Raising r = l.raised;
        UUID hands = UUID.randomUUID();
        r.adds(Tally.AWAY, 45);
        r.does(Tally.AIR, "slide", true);
        r.stage = Stage.SIGNED;
        r.calling = Tally.WATER;
        r.mark = mark(Tally.WATER, Temperament.SHY, -1);
        r.above.add(mark(Tally.AIR, Temperament.BOLD, 1).with(Part.HORNS));
        r.taught.add("glide");
        r.learned = true;
        r.days = 4;
        r.school = School.RAIN.name();
        l.where = Life.Where.SCHOOL;
        r.handled(hands, "pat");
        r.weathers();
        Life b = Life.CODEC.parse(JsonOps.INSTANCE, Life.CODEC.encodeStart(JsonOps.INSTANCE, l).getOrThrow()).getOrThrow();
        Raising q = b.raised;
        check(helper, q.tally(Tally.AWAY) == 45 && q.tally(Tally.AIR) == 3 && q.rank(Tally.AWAY) == 1, "her tallies should be kept");
        check(helper, q.signed() && q.calling() == Tally.WATER && r.mark.equals(q.mark()) && r.above().equals(q.above()) && q.trim() == Tally.AIR, "what she is should be kept");
        check(helper, q.taught.contains("glide") && q.learned && q.days == 4 && q.school() == School.RAIN && b.where == Life.Where.SCHOOL, "where she's got to should be kept");
        check(helper, q.polish(hands) == 1 && q.weather() == 1 && q.lately().equals(List.of(hands.toString(), "")), "how she's been treated should be kept");
        check(helper, !q.does(Tally.AIR, "slide", false) && q.does(Tally.AIR, "slide", true) && q.tally(Tally.AIR) == 4, "and the last thing she did");
        // One saved before there was any of this.
        var old = Life.CODEC.encodeStart(JsonOps.INSTANCE, l).getOrThrow().getAsJsonObject();
        old.remove("raised");
        check(helper, Life.CODEC.parse(JsonOps.INSTANCE, old).getOrThrow().raised.stage() == Stage.PLAIN, "one from before should still be read");
        helper.succeed();
    }

    private static void counts(GameTestHelper helper, BlockPos at) {
        ServerPlayer p = player(helper, on(at, 3, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(helper.getLevel(), on(at, 0, 0, 0), p.getUUID(), true);
        after(helper, 5, () -> {
            Raising r = l.raised;
            r.does(Tally.WATER, "pond", true);
            check(helper, r.tally(Tally.WATER) == 3, "asked for, three");
            r.does(Tally.WATER, "pond", true);
            check(helper, r.tally(Tally.WATER) == 4, "again at once, one");
            r.does(Tally.AIR, "slide", true);
            r.does(Tally.WATER, "pond", true);
            check(helper, r.tally(Tally.WATER) == 7 && r.tally(Tally.AIR) == 3, "after something else, three again");
            r.may = 0;
            check(helper, !r.does(Tally.AIR, "perch", false) && r.tally(Tally.AIR) == 3, "of her own with nobody doing anything, nothing");
            for (int i = 0; i < 10; i++) Deeds.busy(p);
            for (int i = 0; i < 5; i++) r.does(Tally.AIR, i % 2 == 0 ? "slide" : "perch", false);
            check(helper, r.tally(Tally.AIR) == 6, "three of her own, however many blocks: " + r.tally(Tally.AIR));
            p.teleportTo(p.getX() + 60, p.getY(), p.getZ());
            Deeds.busy(p);
            check(helper, r.may == 0, "nothing you do outside the yard is anything to her");
            ends(helper, l, p);
        });
    }

    private static void kinds(GameTestHelper helper, BlockPos at) {
        for (String name : Plays.ALL.keySet()) check(helper, Deeds.of(name) != null || Deeds.of("trick_" + name) != null || name.equals(Tricks.HOOP), name + " is of no kind");
        for (Part p : Part.values()) if (p != Part.HOOP) check(helper, Deeds.of("trick_" + Gifts.trick(p)) != null, Gifts.trick(p) + " is of no kind");
        for (String s : List.of("pond", "trick_sail", "trick_tip", "rain")) check(helper, s.equals("rain") || Deeds.of(s) == Tally.WATER, s + " is water");
        for (String s : List.of("slide", "perch", "climb", "fence_walk", "trick_throws")) check(helper, Deeds.of(s) == Tally.AIR, s + " is air");
        for (String s : List.of("statues", "hide", "butt", "sand", "camp_hod", "event_hoop")) check(helper, Deeds.of(s) == Tally.GAMES, s + " is a game");
        for (String s : List.of("learns", "teaches", "piggyback", "flowers", "bell", "waters", "tune", "castle", "plate", "tidies")) check(helper, Deeds.of(s) == Tally.COMPANY, s + " is company");
        check(helper, Deeds.of("trick_camp_hod") == Tally.AWAY, "a camp's game by its light is away");
        helper.succeed();
    }

    private static void ranks(GameTestHelper helper, BlockPos at) {
        Raising r = new Raising();
        int[] at0 = {0, 39, 40, 119, 120, 249, 250, 450, 700}, is = {0, 0, 1, 1, 2, 2, 3, 3, 3}, signed = {0, 0, 1, 1, 2, 2, 3, 4, 5};
        for (int i = 0; i < at0.length; i++) {
            r.adds(Tally.GAMES, at0[i] - r.tally(Tally.GAMES));
            r.stage = Stage.DRESSED;
            check(helper, r.rank(Tally.GAMES) == is[i], at0[i] + " should be rank " + is[i]);
            r.stage = Stage.SIGNED;
            check(helper, r.rank(Tally.GAMES) == signed[i], at0[i] + " should be rank " + signed[i] + " once she's signed");
        }
        r.adds(Tally.AIR, 700);
        check(helper, r.most() == Tally.AIR, "of two alike, the one that grew last");
        r.adds(Tally.GAMES, 1);
        check(helper, r.most() == Tally.GAMES, "the most");
        helper.succeed();
    }

    private static void slides(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardTests.slabs(level, at);
        ServerPlayer p = player(helper, on(at, 3, 0, 5));
        Lives lives = lives(helper);
        Life l = lives.found(level, on(at, 0, 0, 4), p.getUUID(), true);
        l.temperament = Temperament.BOLD;
        after(helper, 12, () -> {
            YardChild c = lives.body(l);
            Playthings.Slide s = Playthings.round(level, c.home()).slides().getFirst();
            check(helper, c.asked(level, YardChild.Play.SLIDE, s.head()), "she should come");
            then(helper, () -> l.done().contains("slide"), () -> {
                check(helper, l.raised.tally(Tally.AIR) == 3, "a slide you asked for is three, not " + l.raised.tally(Tally.AIR));
                ends(helper, l, p);
            });
        });
    }

    private static void school(GameTestHelper helper, BlockPos at) {
        ServerPlayer p = player(helper, on(at, 3, 0, 0));
        Lives lives = lives(helper);
        Life l = lives.found(helper.getLevel(), on(at, 0, 0, 0), p.getUUID(), true);
        after(helper, 15, () -> {
            lives.goesToSchool(l, School.POND);
            check(helper, lives.body(l) == null && l.raised.school() == School.POND, "she should be gone");
            after(helper, 25, () -> {
                check(helper, lives.body(l) == null && helper.getLevel().getBlockState(l.home.pos()).is(Yard.PLINTH.get()) && lives.ofOwner(p.getUUID()).contains(l), "her plinth and her place should be kept");
                check(helper, !Carry.lift(lives, p, l, true), "nobody lifts it while she's away");
                lives.goesHome(l);
                check(helper, l.where == Life.Where.HOME && l.raised.school() == null, "and home again");
                then(helper, () -> lives.body(l) != null, () -> ends(helper, l, p));
            });
        });
    }

    private static void marks(GameTestHelper helper, BlockPos at) {
        Raising r = new Raising();
        r.above.addAll(List.of(mark(Tally.WATER, Temperament.SHY, 0), mark(Tally.AIR, Temperament.KIND, 1)));
        check(helper, r.moves().equals(java.util.Set.of(Tally.WATER, Tally.AIR)) && r.trim() == Tally.WATER && r.calling() == null, "both moves, and only her own carver's trim");
        r.calling = Tally.AIR;
        check(helper, !r.further(Tally.AIR), "not till she's dressed");
        r.stage = Stage.DRESSED;
        check(helper, r.further(Tally.AIR) && !r.further(Tally.WATER), "her own and her carver's carver's go further");
        java.util.Set<Integer> all = new java.util.HashSet<>();
        for (Tally c : Tally.values()) for (Temperament t : Temperament.values()) for (int b = -1; b < 2; b++) all.add(mark(c, t, b).which());
        check(helper, all.size() == 75, "seventy-five marks, not " + all.size());
        helper.succeed();
    }
}
