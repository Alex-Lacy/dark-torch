package darktorch.garden.fledge;

import darktorch.garden.fledge.FledgeTests.Scene;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The life of the loft: chicks that try for the fist and copy what they see, eggs that are turned, and where birds like to sit. */
final class FledgeLifeTests {
    private FledgeLifeTests() {}

    private static final Marks SLATE = new Marks(Down.SLATE, Crown.CAP, Wings.TWO, Tail.WHEAT, null);

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "three_good_hops_make_a_flier", FledgeLifeTests::hops);
        FledgeTests.add(event, "a_chick_copies_badly_then_well_and_keeps_it", FledgeLifeTests::copies);
        FledgeTests.add(event, "what_a_flier_brings_home_the_chicks_know", FledgeLifeTests::brought);
        FledgeTests.add(event, "an_egg_turns_face_by_face_and_its_parent_shows_it", FledgeLifeTests::turns);
        FledgeTests.add(event, "a_plain_egg_rocks_and_does_not_turn", FledgeLifeTests::rocks);
        FledgeTests.add(event, "a_bird_has_its_own_favourite_spot", FledgeLifeTests::spots);
        FledgeTests.add(event, "left_alone_they_fly_about_and_come_home", FledgeLifeTests::alone);
    }

    private static FledgeBird body(Scene s, Bird b) {
        return Lofts.body(s.owner.getUUID(), b);
    }

    private static void hops(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird chick = s.add(Stage.CHICK, SLATE);
        s.lofts().reconcile(s.owner);
        List<Act> did = new ArrayList<>();
        int[] tried = new int[1];
        helper.onEachTick(() -> {
            FledgeBird b = body(s, chick);
            if (b == null) return;
            if (did.isEmpty() || did.getLast() != b.act()) did.add(b.act());
            if (b.act() != Act.SIT || chick.stage == Stage.FLIER) return;
            s.check(chick.hops == tried[0], "one try at a time");
            if (b.interact(s.owner, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction()) tried[0]++;
        });
        helper.runAfterDelay(660, () -> {
            s.check(tried[0] == Life.FAILS + Life.LANDS, "it should take two that fail and three that land, not " + tried[0]);
            s.check(chick.stage == Stage.FLIER && body(s, chick).stage() == Stage.FLIER, "it should fly now, and it did " + did);
            s.check(did.indexOf(Act.FAIL_HOP) < did.indexOf(Act.DANGLE) && did.indexOf(Act.DANGLE) < did.indexOf(Act.ON_FIST) && did.stream().filter(a -> a == Act.ON_FIST).count() == Life.LANDS, "it should fall, then dangle, then land three times, and it did " + did);
            s.check(chick.marks.equals(SLATE), "its marks are its own");
            s.done();
        });
    }

    private static void copies(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        Bird flier = s.add(Stage.FLIER, SLATE), chick = s.add(Stage.CHICK, SLATE);
        flier.learn(Manoeuvre.DROP);
        s.lofts().reconcile(s.owner);
        List<Act> did = new ArrayList<>();
        helper.onEachTick(() -> {
            FledgeBird b = body(s, chick);
            if (b != null && (did.isEmpty() || did.getLast() != b.act())) did.add(b.act());
        });
        chick.parent = flier.id;
        s.check(Life.teaches(s.loft(), flier) && Life.practise(s.level, s.owner.getUUID(), s.loft(), body(s, flier), null), "it should have something to show");
        s.check(!chick.knows(Manoeuvre.DROP), "not before it has seen it");
        helper.runAfterDelay(360, () -> {
            s.check(chick.learned.equals(List.of(Manoeuvre.DROP)), "it should know the drop, and it knows " + chick.learned);
            s.check(did.indexOf(Act.COPY_TOPPLE) >= 0 && did.lastIndexOf(Act.HOP) > did.indexOf(Act.COPY_TOPPLE), "badly, and then well, and it did " + did);
            s.check(!Life.teaches(s.loft(), flier), "there's nothing more to show");
            s.saveAndRead();
            chick.stage = Stage.FLIER;
            s.check(s.loft().bird(chick.id).learned.equals(List.of(Manoeuvre.DROP)), "and it keeps it");
            s.done();
        });
    }

    private static void brought(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird chick = s.add(Stage.CHICK, SLATE), flier = s.loft().add(Stage.FLIER, Where.FLYING);
        flier.learn(Manoeuvre.SKIM);
        flier.flightLeft = 500;
        s.loft().beenAway = true;
        s.second();
        s.check(chick.learned.equals(List.of(Manoeuvre.SKIM)) && chick.stage == Stage.FLIER, "it should have learned it, and then grown");
        s.done();
    }

    private static void turns(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird parent = s.add(Stage.FLIER, SLATE);
        parent.kept = Face.TAIL.ordinal();
        Bird egg = s.lofts().lay(s.server, s.owner.getUUID(), s.loft(), parent);
        s.lofts().reconcile(s.owner);
        List<Act> did = new ArrayList<>();
        helper.onEachTick(() -> {
            FledgeBird b = body(s, parent);
            if (b != null && (did.isEmpty() || did.getLast() != b.act())) did.add(b.act());
        });
        s.check(egg.kept == Face.WINGS.ordinal() && s.nestBox(box).eggAlso() == Face.TAIL.ordinal() + 1, "wings up to begin with, and the tail as well");
        int[] seen = new int[4];
        for (int i = 0; i < 4; i++) {
            s.check(s.lofts().turn(s.owner, box), "it should turn");
            seen[i] = s.nestBox(box).turn();
            s.check(s.nestBox(box).eggKept() == seen[i] + 1, "the shape on its cap should be the face that's up");
            s.check(s.nestBox(box).eggAlso() == (seen[i] == Face.TAIL.ordinal() ? 0 : Face.TAIL.ordinal() + 1), "the same face twice is one");
        }
        s.check(seen[0] == 3 && seen[1] == 0 && seen[2] == 1 && seen[3] == 2, "tail, crown, down, wings, and round again");
        s.lofts().turn(s.owner, box);
        s.lofts().turn(s.owner, box);
        helper.runAfterDelay(200, () -> {
            s.check(did.indexOf(Act.SHOW_CROWN) >= 0 && did.indexOf(Act.SHOW_TAIL) > did.indexOf(Act.SHOW_CROWN), "its parent should lift its crown and then its tail, and it did " + did);
            s.use(box);
            s.check(egg.where == Where.CARRIED && s.owner.getData(Fledge.SLING).eggKept() == Face.CROWN.ordinal() + 1 && s.owner.getData(Fledge.SLING).eggAlso() == Face.TAIL.ordinal() + 1, "carried, it keeps both");
            s.loft().trip = FledgeTests.trip(new Marks(Down.FROST, Crown.HALO, Wings.THREE, Tail.FISH, null));
            s.use(box);
            s.check(egg.marks.crown() == Crown.CAP && egg.marks.tail() == Tail.WHEAT && egg.marks.down() == Down.FROST && egg.marks.wings() == Wings.THREE, "two marks from its parent and two from the trip, and it's " + egg.marks);
            s.check(egg.kept == Face.CROWN.ordinal(), "and it remembers the one that was up");
            s.done();
        });
    }

    private static void rocks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        Bird stray = s.add(Stage.FLIER, Marks.PLAIN);
        stray.stray = true;
        s.loft().strayCalled = true;
        s.lofts().placed(s.level, box, s.owner.getUUID(), true);
        s.check(s.nestBox(box).rockedAt() < 0 && s.lofts().turn(s.owner, box), "there should be a plain egg");
        s.check(s.nestBox(box).rockedAt() == s.level.getGameTime() && s.nestBox(box).eggKept() == 0 && s.nestBox(box).turn() == 0, "it should rock and keep nothing");
        s.done();
    }

    private static void spots(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.noon();
        s.box();
        BlockPos hay = s.home.offset(3, 0, 3), snow = s.home.offset(-3, 0, 3);
        s.level.setBlock(hay, Blocks.HAY_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(snow, Blocks.SNOW_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(hay.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.level.setBlock(snow.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        s.placed.add(hay);
        s.placed.add(snow);
        Bird dun = s.add(Stage.FLIER, Marks.PLAIN), frost = s.add(Stage.FLIER, new Marks(Down.FROST, Crown.HALO, Wings.ONE, Tail.STUB, null)), keter = s.add(Stage.FLIER, new Marks(Down.KETER, Crown.HALO, Wings.ONE, Tail.STUB, null));
        s.lofts().reconcile(s.owner);
        Loft.Seat one = Spots.of(s.level, s.loft(), body(s, dun)), two = Spots.of(s.level, s.loft(), body(s, frost));
        s.check(one != null && one.at().distanceTo(Vec3.atBottomCenterOf(hay.above())) < 0.05, "dun likes hay, not " + one + ", with " + s.loft().seats(s.level).values() + " taken and hay at " + hay);
        s.check(two != null && two.at().distanceTo(Vec3.atBottomCenterOf(snow.above())) < 0.05, "frost likes snow, not " + two);
        s.check(Spots.of(s.level, s.loft(), body(s, keter)) == null, "those of the Abyss like their perch");
        body(s, dun).spotAt(one);
        helper.runAfterDelay(140, () -> {
            s.check(body(s, dun).act() == Act.SIT && body(s, dun).position().distanceTo(one.at()) < 0.05, "it should be on it, not at " + body(s, dun).position() + " in " + body(s, dun).act());
            s.level.setBlock(hay, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            s.check(!Spots.still(s.level, s.loft(), body(s, dun)), "with the hay gone there's no reason to stay");
            s.done();
        });
    }

    /** Under the open sky, clear of the test's own walls. */
    private static void alone(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.noon();
        s.box();
        s.level.removeBlock(s.home, false);
        BlockPos out = s.home.offset(14, 2, 0);
        for (int x = -1; x <= 1; x++) {
            s.level.setBlock(out.offset(x, -1, 0), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            s.placed.add(out.offset(x, -1, 0));
        }
        s.place(Fledge.NEST_BOX.get(), out);
        s.loft().strayIn = -1;
        s.owner.snapTo(Vec3.atBottomCenterOf(out.west()));
        s.place(Fledge.PERCH.get(), out.offset(4, 0, 0));
        Bird one = s.add(Stage.FLIER, SLATE), two = s.add(Stage.FLIER, SLATE);
        s.lofts().reconcile(s.owner);
        s.loft().roundIn = 4;
        s.loft().bobIn = 1;
        Life.on = true;
        boolean[] did = new boolean[2];
        helper.onEachTick(() -> {
            int up = 0;
            for (FledgeBird b : s.all()) {
                did[0] |= b.act() == Act.BOB;
                if (b.act().flies()) up++;
            }
            did[1] |= up > 0;
            s.check(up <= 2, "two in the air at most");
        });
        helper.runAfterDelay(330, () -> {
            Life.on = false;
            s.check(did[0] && did[1], "one should have bobbed, " + did[0] + ", and one flown a round, " + did[1]);
        });
        helper.runAfterDelay(660, () -> {
            for (Bird b : List.of(one, two)) s.check(body(s, b).act() == Act.SIT && b.where == Where.NEST, "both should be sitting again, not " + body(s, b).act());
            s.done();
        });
    }
}
