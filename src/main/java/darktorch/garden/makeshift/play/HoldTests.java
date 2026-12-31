package darktorch.garden.makeshift.play;

import static darktorch.garden.makeshift.play.PlayTests.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.GameTests;
import darktorch.garden.makeshift.game.visit.Visits;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.play.more.FamiliesTwo;
import darktorch.garden.makeshift.play.more.MarksOne;
import darktorch.garden.makeshift.play.more.MarksTwo;
import java.util.Map;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That two come to hold on to each other by knocks and climbs and nothing else, and that what each part adds keeps to its own numbers. */
final class HoldTests {
    private HoldTests() {}

    static void addAll(RegisterGameTestsEvent event) {
        add(event, "five_knocks_make_a_clasp", 500, HoldTests::knocks);
        add(event, "what_else_they_share_makes_no_clasp", 60, HoldTests::shares);
        add(event, "nobodys_makeshift_never_clasps", 500, HoldTests::nobodys);
        add(event, "the_fifth_climb_makes_a_clasp", 120, HoldTests::climbs);
        add(event, "acts_keep_to_their_own_numbers", 20, HoldTests::numbers);
        add(event, "a_blank_stamp_finds_nothing_in_plain_things", 20, HoldTests::nothing);
        add(event, "a_block_not_drawn_leaves_no_gap", 20, HoldTests::hidden);
    }

    /** One knocks the other this many times, from the same place each time. */
    private static void knock(GameTestHelper h, Makeshift by, Makeshift hit, int times) {
        for (int i = 0; i < times; i++) h.runAfterDelay(5 + i * 60, () -> {
            Vec3 a = h.absoluteVec(new Vec3(6, 3, 4.5)), b = h.absoluteVec(new Vec3(7, 3, 4.5));
            by.snapTo(a.x, a.y, a.z);
            hit.snapTo(b.x, b.y, b.z);
            Knocked.knock(hit, along(h), 3, by);
        });
    }

    private static void knocks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift a = put(h, 6, 4.5, WOOD), b = put(h, 7, 4.5, WOOD);
        owned(a, b);
        knock(h, a, b, 5);
        boolean[] both = new boolean[1];
        h.onEachTick(() -> both[0] |= a.act() == PlayActs.CLASP && b.act() == PlayActs.CLASP);
        h.runAfterDelay(240, () -> check(h, !both[0] && !Records.grips(a, b) && Records.of(a).grips.get(b.record) == 4, "four knocks shouldn't be enough"));
        h.runAfterDelay(250, () -> h.succeedWhen(() -> check(h, both[0] && Records.grips(a, b) && Records.grips(b, a) && a.act() != PlayActs.CLASP, "the fifth should make them clasp mitts, and then let go")));
    }

    private static void shares(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift a = put(h, 6, 4.5, WOOD), b = put(h, 7, 4.5, WOOD);
        owned(a, b);
        for (int i = 0; i < 10; i++) Records.shared(a, b);
        h.runAfterDelay(30, () -> {
            check(h, b.record.equals(Records.of(a).bestFriend()) && !Records.grips(a, b) && a.act() != PlayActs.CLASP, "what else they share should make them friends, and no more");
            h.succeed();
        });
    }

    private static void nobodys(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift a = put(h, 6, 4.5, WOOD), b = put(h, 7, 4.5, WOOD);
        owned(a);
        knock(h, a, b, 6);
        h.onEachTick(() -> check(h, a.act() != PlayActs.CLASP && b.act() != PlayActs.CLASP, "one that is nobody's shouldn't clasp"));
        h.runAfterDelay(400, () -> {
            check(h, Records.of(a).friends.isEmpty() && Records.of(a).grips.isEmpty() && Records.of(b).grips.isEmpty(), "nor share anything");
            h.succeed();
        });
    }

    private static void climbs(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift under = put(h, 7, 4.5, COPPER), over = put(h, 6, 4.5, WOOL);
        owned(under, over);
        for (int i = 0; i < 4; i++) Records.gripped(under, over);
        GameTests.stacked(under, over);
        boolean[] both = new boolean[1];
        h.onEachTick(() -> both[0] |= under.act() == PlayActs.CLASP && over.act() == PlayActs.CLASP);
        h.succeedWhen(() -> check(h, both[0] && Records.grips(over, under) && under.act() == GameActs.STACKED && over.act() == GameActs.STACKED, "they should clasp mitts, and then stand as before"));
    }

    private static void numbers(GameTestHelper h) {
        ranges(h, FamiliesOne.LENGTHS, FamiliesOne.FIRST, 159);
        ranges(h, FamiliesTwo.LENGTHS, FamiliesTwo.FIRST, 189);
        ranges(h, MarksOne.LENGTHS, MarksOne.FIRST, 229);
        ranges(h, MarksTwo.LENGTHS, MarksTwo.FIRST, 249);
        ranges(h, GameActs.MORE, 250, 289);
        ranges(h, Visits.LENGTHS, Visits.FIRST, 329);
        check(h, PlayActs.length(PlayActs.CLASP) == 40 && ActPoses.of(PlayActs.CLASP) != null && !GameActs.ours(PlayActs.CLASP), "the clasp should be play's");
        h.succeed();
    }

    private static void ranges(GameTestHelper h, Map<Integer, Integer> all, int first, int last) {
        all.forEach((act, ticks) -> {
            check(h, act >= first && act <= last, act + " should be from " + first + " to " + last);
            check(h, PlayActs.ours(act) != GameActs.ours(act), act + " should be play's or the games', and not both");
            check(h, (GameActs.ours(act) ? GameActs.length(act) : PlayActs.length(act)) == ticks, act + " should last " + ticks);
            check(h, ActPoses.of(act) != null, act + " should be seen");
        });
    }

    private static void nothing(GameTestHelper h) {
        yard(h, Blocks.STONE);
        Player p = player(h, 6.5, 4.5, GameType.SURVIVAL);
        ItemStack blank = new ItemStack(Stamps.BLANK.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, blank);
        for (int down : new int[] {90, 0}) {
            p.setXRot(down);
            check(h, Stamps.seen(p) == null, "there should be no want in what it sees");
            check(h, Stamps.BLANK.get().use(h.getLevel(), p, InteractionHand.MAIN_HAND) == InteractionResult.PASS && p.getMainHandItem() == blank && blank.getCount() == 1, "it should stay blank");
        }
        h.succeed();
    }

    private static void hidden(GameTestHelper h) {
        Body b = new Body();
        b.stand();
        boolean[] has = {true, true, true};
        b.stack(has);
        check(h, b.bottom[Body.HEAD] == Body.STUB + Body.SIZE[Body.FEET] + Body.SIZE[Body.BELLY] && b.through(Body.HEAD) == 1, "it should stand as tall as its blocks");
        b.hidden[Body.FEET] = true;
        b.wide[Body.HEAD] = 1.5f;
        b.stack(has);
        check(h, b.bottom[Body.BELLY] == Body.STUB && b.bottom[Body.HEAD] == Body.STUB + Body.SIZE[Body.BELLY] && b.through(Body.HEAD) == 1.5f, "without its feet the rest should come down onto its stubs");
        b.deep[Body.HEAD] = 0.5f;
        check(h, b.through(Body.HEAD) == 0.5f, "how deep it is should be its own once it is said");
        b.stand();
        check(h, !b.hidden[Body.FEET] && b.through(Body.HEAD) == 1, "standing, it should be whole again");
        h.succeed();
    }
}
