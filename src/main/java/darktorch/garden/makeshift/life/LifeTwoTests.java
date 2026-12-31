package darktorch.garden.makeshift.life;

import static darktorch.garden.makeshift.life.LifeTests.*;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Immured;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Knocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.client.pose.LifePoses;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.StackRules;
import darktorch.garden.makeshift.life.abyss.Where;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That a makeshift sits where it is told to and stays, that dots leave two stacked stones alone, and what the page is told. Only on a test server. */
public final class LifeTwoTests {
    private LifeTwoTests() {}

    public static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "lifetwo_sits_and_stays", 1400, LifeTwoTests::stays);
        add(event, "lifetwo_a_pat_is_still_a_pat", 200, LifeTwoTests::pats);
        add(event, "lifetwo_sits_again_after_a_knock", 300, LifeTwoTests::knocked);
        add(event, "lifetwo_only_its_owners_hand_sits_it", 40, LifeTwoTests::strangers);
        add(event, "lifetwo_sleeps_where_it_sits", 300, LifeTwoTests::sleeps);
        add(event, "lifetwo_sits_there_when_it_is_made_again", 100, LifeTwoTests::again);
        add(event, "lifetwo_a_new_one_told_to_sit_is_not_taken_along", 260, LifeTwoTests::left);
        add(event, "lifetwo_waves_its_owner_home_from_its_place", 200, LifeTwoTests::waves);
        add(event, "lifetwo_sitters_are_none_of_the_twelve", 120, LifeTwoTests::many);
        add(event, "lifetwo_picked_up_it_sits_no_more", 60, LifeTwoTests::pocketed);
        add(event, "lifetwo_stacked_stones_stay_shut", 120, LifeTwoTests::stones);
        add(event, "lifetwo_the_top_of_the_pile_is_the_head", 60, LifeTwoTests::top);
        add(event, "lifetwo_page_tells_all", 60, LifeTwoTests::page);
        add(event, "lifetwo_page_points_the_right_way", 20, LifeTwoTests::ways);
        add(event, "lifetwo_totems_are_as_the_crews_are", 20, LifeTwoTests::totems);
        add(event, "lifetwo_each_belly_falls_its_own_way", 20, LifeTwoTests::falls);
        add(event, "lifetwo_seen_sitting", 60, LifeTwoTests::seen);
    }

    /** With an empty hand, from here, facing so, for a second. */
    private static void hold(ServerPlayer p, Makeshift m, float yaw) {
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.setYRot(yaw);
        Sitting.held(p, m.getId());
    }

    private static float off(Makeshift m, float yaw) {
        return Mth.degreesDifferenceAbs(m.getYRot(), yaw);
    }

    private static Makeshift about(GameTestHelper h, ServerPlayer p, double x, double z, Block feet, Block belly) {
        Makeshift m = standing(h, p, x, z, feet, belly, WOOL);
        m.stays = false;
        return m;
    }

    // ---- Sit, and stay ----

    /** Each with something it would rather be doing: one with a mark that is after its neighbour, one on ice, and one that would jump. */
    private static void stays(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 6.5);
        List<Makeshift> all = List.of(about(h, p, 8.5, 4.5, WOOL, WOOL), about(h, p, 7.3, 4.5, Blocks.PACKED_ICE, WOOL), about(h, p, 9.7, 4.5, Blocks.HAY_BLOCK, Blocks.STONE));
        all.get(0).mark(Mark.FIST);
        all.get(2).mark(Mark.LADDER);
        List<Vec3> at = new ArrayList<>();
        // They look away from all of them, so that nobody starts a game.
        h.runAfterDelay(5, () -> {
            for (Makeshift m : all) {
                hold(p, m, 37);
                check(h, m.sits() && Records.of(m).sits && m.act() == LifeActs.SITS_DOWN, "it should be sitting down, and is doing " + m.act());
                at.add(m.position());
            }
        });
        h.runAfterDelay(40, () -> {
            for (Makeshift m : all) check(h, off(m, 37) < 1, "it should face the way they looked, and is " + off(m, 37) + " off");
        });
        h.onEachTick(() -> {
            if (h.getTick() > 40) for (int i = 0; i < at.size(); i++) check(h, all.get(i).position().distanceTo(at.get(i)) < 0.05, i + " got up and went, at " + h.getTick());
        });
        h.runAfterDelay(1250, () -> {
            for (Makeshift m : all) check(h, m.sits() && off(m, 37) < 1 && Sitting.seated(m.act()), "a minute later it should still sit there, facing the same way, and is " + off(m, 37) + " off, doing " + m.act());
            hold(p, all.get(0), 37);
            check(h, !all.get(0).sits() && !Records.of(all.get(0)).sits && all.get(0).act() == LifeActs.STANDS_UP, "held again, it should get up");
            done(h, p);
        });
    }

    private static void pats(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift m = about(h, p, 6.5, 4.5, WOOL, WOOL);
        h.runAfterDelay(5, () -> {
            p.setYRot(-50);
            p.interactOn(m, InteractionHand.MAIN_HAND, new Vec3(0, 1, 0));
            check(h, m.act() == PlayActs.PAT && !m.sits(), "a touch should be a pat");
        });
        h.runAfterDelay(5 + Sitting.HELD, () -> hold(p, m, -50));
        h.runAfterDelay(60, () -> {
            check(h, m.sits() && off(m, -50) < 1, "held, it should sit");
            p.interactOn(m, InteractionHand.MAIN_HAND, new Vec3(0, 1, 0));
            check(h, m.act() == PlayActs.PAT && m.sits() && off(m, Living.towards(m.position(), p.position())) < 1, "sitting, it should turn to be patted, and is doing " + m.act());
        });
        h.runAfterDelay(140, () -> {
            check(h, m.sits() && off(m, -50) < 1, "and turn back, and it is " + off(m, -50) + " off");
            done(h, p);
        });
    }

    private static void knocked(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift m = about(h, p, 6.5, 4.5, WOOL, Blocks.OAK_PLANKS);
        Vec3[] was = {m.position(), null};
        boolean[] felt = new boolean[1], down = new boolean[1];
        h.runAfterDelay(5, () -> hold(p, m, 20));
        h.runAfterDelay(40, () -> {
            Knocks.knock(m, new Vec3(1, 0, 0), 8, null);
            felt[0] = m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON;
        });
        h.onEachTick(() -> down[0] |= h.getTick() > 45 && m.act() == LifeActs.SITS_DOWN);
        h.runAfterDelay(160, () -> {
            was[1] = m.position();
            check(h, felt[0] && was[1].distanceTo(was[0]) > 0.5, "it should have been knocked away, and went " + was[1].distanceTo(was[0]));
            check(h, down[0] && m.sits() && off(m, 20) < 1, "it should have sat down again, facing as it did, and is " + off(m, 20) + " off");
            check(h, Records.of(m).home.pos().equals(m.blockPosition()) && m.home.distanceTo(was[1]) < 0.05, "that should be its place now");
        });
        h.runAfterDelay(280, () -> {
            check(h, m.position().distanceTo(was[1]) < 0.05, "and it should stay there");
            done(h, p);
        });
    }

    private static void strangers(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5), other = player(h, 6.5, 2.5);
        Makeshift m = standing(h, p, 6.5, 4.5, WOOL, WOOL, WOOL);
        hold(other, m, 0);
        check(h, !m.sits(), "nobody else should be able to sit it down");
        hold(p, m, 0);
        check(h, m.sits(), "its owner should");
        hold(other, m, 90);
        check(h, m.sits(), "nobody else should be able to get it up");
        // Nor its owner, with something in their hand, crouching, from far off, or while it is on its way into the pack.
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(COPPER));
        Sitting.held(p, m.getId());
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.setShiftKeyDown(true);
        Sitting.held(p, m.getId());
        p.setShiftKeyDown(false);
        Vec3 near = p.position();
        p.snapTo(near.x + 8, near.y, near.z, 0, 0);
        Sitting.held(p, m.getId());
        p.snapTo(near.x, near.y, near.z, 0, 0);
        check(h, m.sits(), "a hand that isn't on it, or isn't empty, should do nothing");
        // One that nobody has made theirs, one that only came for them, and a crew's.
        Makeshift stray = standing(h, p, 9.5, 4.5, WOOL, WOOL, WOOL);
        Records.of(stray).owner = stray.owner = null;
        Records.of(stray).meant = p.getUUID();
        check(h, !Sitting.toggles(stray, p) && !stray.sits(), "one that isn't theirs yet shouldn't sit for them");
        Crew crew = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(13.5, 3, 4.5)), 0);
        for (Makeshift each : crew.members) check(h, !Sitting.toggles(each, p) && !each.sits(), "a crew's should sit for nobody");
        for (Makeshift each : List.copyOf(crew.members)) each.discard();
        // Nor does anybody else's item put it down, nor their hand pick it up.
        check(h, !Living.asks(m, other), "it shouldn't ask a stranger to lift it");
        Hands.pocket(m, other);
        check(h, !m.isRemoved(), "a stranger shouldn't be able to take it");
        Record r = held(h, p);
        ItemStack item = p.getMainHandItem();
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        other.setItemInHand(InteractionHand.MAIN_HAND, item);
        use(h, other, new BlockPos(4, 2, 2));
        check(h, r.state == Record.POCKETED && bodies(h, r) == 0 && !other.getMainHandItem().isEmpty(), "its item should do nothing in a stranger's hand");
        stray.discard();
        h.getLevel().getServer().getPlayerList().remove(other);
        done(h, p);
    }

    private static void sleeps(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 6.5);
        // Its best friend is close enough that it would go over and lie down against them.
        Makeshift m = about(h, p, 8.5, 4.5, WOOL, WOOL), friend = standing(h, p, 10.2, 4.5, WOOL, WOOL, WOOL);
        for (int i = 0; i < 5; i++) Records.shared(m, friend);
        Vec3 at = m.position();
        h.runAfterDelay(5, () -> {
            hold(p, m, 130);
            hold(p, friend, 0);
        });
        h.runAfterDelay(30, () -> {
            p.setPose(Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(150, () -> {
            check(h, m.act() == LifeActs.SLEEP && m.sits() && off(m, 130) < 1 && m.position().distanceTo(at) < 0.05, "it should be asleep where it sat, and is doing " + m.act() + ", " + off(m, 130) + " off");
            p.clearSleepingPos();
            p.setPose(Pose.STANDING);
        });
        h.runAfterDelay(260, () -> {
            check(h, m.act() != LifeActs.SLEEP && m.sits() && off(m, 130) < 1 && m.position().distanceTo(at) < 0.05, "and still be there in the morning, and is doing " + m.act());
            done(h, p);
        });
    }

    private static void again(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        // Not in the middle of its block.
        Makeshift m = about(h, p, 6.8, 4.2, WOOL, WOOL);
        Record r = Records.of(m);
        Vec3 at = m.position();
        hold(p, m, -75);
        check(h, r.settled, "told to sit, it has been put somewhere");
        m.discard();
        var ops = h.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        Seats back = Seats.CODEC.parse(ops, Seats.CODEC.encodeStart(ops, Seats.of(h.getLevel().getServer())).getOrThrow()).getOrThrow();
        check(h, back.get(r.id) != null && back.get(r.id).yaw() == -75 && back.get(r.id).at().distanceTo(at) < 1.0e-6, "where it sat should last");
        Bodies.keep(h.getLevel().getServer());
        Makeshift now = Bodies.body(r.id);
        check(h, now != null && now != m && now.sits(), "it should have been made again, sitting");
        h.runAfterDelay(30, () -> {
            check(h, now.position().distanceTo(at) < 0.05 && off(now, -75) < 1, "it should be just where it was, and is " + now.position().distanceTo(at) + " away and " + off(now, -75) + " off");
            done(h, p);
        });
    }

    private static void left(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 3.5, 6.5);
        Makeshift m = about(h, p, 3.5, 4.5, WOOL, WOOL);
        Record r = Records.of(m);
        r.settled = false;
        Vec3 at = m.position();
        hold(p, m, 0);
        h.runAfterDelay(20, () -> p.snapTo(p.getX() + 13, p.getY(), p.getZ(), 0, 0));
        h.runAfterDelay(240, () -> {
            check(h, !m.isRemoved() && m.sits() && m.position().distanceTo(at) < 0.05 && r.state == Record.AWAKE, "told to stay, it should have stayed");
            done(h, p);
        });
    }

    private static void waves(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift m = about(h, p, 6.5, 4.5, WOOL, WOOL);
        Vec3 near = p.position(), at = m.position();
        boolean[] waved = new boolean[1];
        hold(p, m, 10);
        h.runAfterDelay(30, () -> p.snapTo(near.x + 40, near.y, near.z, 0, 0));
        h.runAfterDelay(50, () -> p.snapTo(near.x, near.y, near.z, 10, 0));
        h.onEachTick(() -> waved[0] |= m.act() == LifeActs.GREET);
        h.runAfterDelay(150, () -> {
            check(h, waved[0], "it should have waved them home");
            check(h, m.position().distanceTo(at) < 0.05 && off(m, 10) < 1, "from its own place");
            done(h, p);
        });
    }

    private static void many(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 8.5, 0.5);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < Living.UP + 2; i++) all.add(standing(h, p, 2.5 + i % 7 * 2, 3.5 + i / 7 * 3, WOOL, WOOL, WOOL));
        Sitting.down(all.get(0), 0);
        Sitting.down(all.get(1), 0);
        h.runAfterDelay(80, () -> {
            for (Makeshift m : all) check(h, !Living.asleep(m), "two that sit and twelve that don't should all be up");
            done(h, p);
        });
    }

    private static void pocketed(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift m = standing(h, p, 6.5, 4.5, WOOL, WOOL, WOOL);
        Record r = Records.of(m);
        hold(p, m, 0);
        // A new block leaves it sitting.
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(COPPER));
        new Hands().use(m, p, InteractionHand.MAIN_HAND, Makeshift.FEET);
        check(h, m.sits() && m.block(Makeshift.FEET).is(COPPER), "in new feet it should go on sitting");
        Hands.pocket(m, p);
        check(h, !r.sits && Seats.of(h.getLevel().getServer()).get(r.id) == null, "in the pack it should have been forgotten");
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Life.ITEM.get())) p.setItemInHand(InteractionHand.MAIN_HAND, p.getInventory().removeItemNoUpdate(i));
        use(h, p, new BlockPos(8, 2, 5));
        check(h, Bodies.body(r.id) != null && !Bodies.body(r.id).sits(), "put down somewhere else, it shouldn't be sitting");
        done(h, p);
    }

    // ---- What the dots are used on ----

    private static final Block STONE = Blocks.TUFF;

    private static Immured walled(GameTestHelper h, int x) {
        for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(x, y, 5), STONE);
        Immured who = h.spawn(Immured.TYPE.get(), x, 3, 5);
        who.in(STONE.defaultBlockState());
        return who;
    }

    private static void stones(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 3.5);
        List<Immured> all = List.of(walled(h, 4), walled(h, 6), walled(h, 8));
        // Nothing on the first, one block on the next, and three on the last.
        h.setBlock(new BlockPos(6, 5, 5), WOOL);
        for (int y = 5; y < 8; y++) h.setBlock(new BlockPos(8, y, 5), COPPER);
        h.runAfterDelay(10, () -> {
            for (int[] at : new int[][] {{4, 4}, {4, 3}, {4, 2}, {6, 5}, {6, 4}, {6, 3}, {8, 7}, {8, 6}, {8, 5}, {8, 4}, {8, 3}}) {
                Record r = held(h, p);
                p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(p.getMainHandItem()));
                use(h, p, new BlockPos(at[0], at[1], 5));
                check(h, !p.getMainHandItem().isEmpty() && r.state == Record.POCKETED && bodies(h, r) == 0 && p.getCooldowns().isOnCooldown(p.getMainHandItem()), "on the " + at[1] + " of " + at[0] + " the dots should shake and stay in the hand");
            }
        });
        h.runAfterDelay(80, () -> {
            for (int x = 4; x < 9; x += 2) for (int y = 3; y < 5; y++) h.assertBlockPresent(STONE, new BlockPos(x, y, 5));
            h.assertBlockPresent(WOOL, new BlockPos(6, 5, 5));
            for (int y = 5; y < 8; y++) h.assertBlockPresent(COPPER, new BlockPos(8, y, 5));
            for (Immured who : all) check(h, !who.isRemoved() && who.fallen(1) == 0, "whoever is in them should be in them still");
            // Two like them with nobody inside are only stones.
            for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(2, y, 5), STONE);
            Record r = held(h, p);
            use(h, p, new BlockPos(2, 4, 5));
            check(h, r.size() == 3 && r.blocks[Makeshift.HEAD].is(STONE) && r.blocks[Makeshift.FEET].is(Blocks.STONE), "two with nobody in them should be taken as any others");
            all.forEach(Immured::discard);
            done(h, p);
        });
    }

    private static void top(GameTestHelper h) {
        floor(h, Blocks.BEDROCK);
        ServerPlayer p = player(h, 6.5, 2.5);
        Block[] up = {COPPER, Blocks.OAK_PLANKS, WOOL};
        for (int on = 0; on < 3; on++) {
            int x = 4 + on * 2;
            for (int i = 0; i < 3; i++) h.setBlock(new BlockPos(x, 3 + i, 5), up[i]);
            Record r = held(h, p);
            use(h, p, new BlockPos(x, 3 + on, 5));
            check(h, r.size() == 3 && r.blocks[Makeshift.HEAD].is(WOOL) && r.blocks[Makeshift.BELLY].is(Blocks.OAK_PLANKS) && r.blocks[Makeshift.FEET].is(COPPER), "used on block " + on + " it should wear all three, and wears " + Arrays.toString(r.blocks));
            for (int i = 0; i < 3; i++) h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 3 + i, 5));
        }
        // Of four, the top three, whichever it is used on, and nothing is left in the air.
        for (int i = 0; i < 4; i++) h.setBlock(new BlockPos(10, 3 + i, 4), i == 0 ? Blocks.BRICKS : up[i - 1]);
        Record four = held(h, p);
        use(h, p, new BlockPos(10, 3, 4));
        check(h, four.size() == 3 && four.blocks[Makeshift.HEAD].is(WOOL), "it should be made of the top of the pile");
        h.assertBlockPresent(Blocks.BRICKS, new BlockPos(10, 3, 4));
        h.assertBlockPresent(Blocks.AIR, new BlockPos(10, 4, 4));
        // The top of this one is out of reach.
        for (int i = 0; i < 12; i++) h.setBlock(new BlockPos(6, 3 + i, 0), WOOL);
        Record tall = held(h, p);
        use(h, p, new BlockPos(6, 4, 0));
        check(h, tall.state == Record.POCKETED && !p.getMainHandItem().isEmpty(), "it shouldn't take what they can't reach");
        for (int i = 0; i < 12; i++) h.assertBlockPresent(WOOL, new BlockPos(6, 3 + i, 0));
        for (int i = 0; i < 12; i++) h.setBlock(new BlockPos(6, 3 + i, 0), Blocks.AIR);
        done(h, p);
    }

    // ---- The page ----

    private static void page(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift a = standing(h, p, 4.5, 4.5, WOOL, WOOL, WOOL), b = standing(h, p, 8.5, 4.5, WOOL, WOOL, WOOL), c = standing(h, p, 12.5, 4.5, WOOL, WOOL, WOOL);
        Record ra = Records.of(a), rb = Records.of(b), rc = Records.of(c), rd = held(h, p);
        ra.from = 0;
        rb.from = 1;
        rc.from = 2;
        rd.from = 3;
        ra.learned = 1L << 36 | 1;
        // A climb or a knock short of holding on.
        for (int i = 0; i < Records.GRIPS; i++) Records.gripped(a, c);
        for (int i = 1; i < Records.GRIPS; i++) Records.gripped(a, b);
        check(h, Records.grips(a, c) && !Records.grips(a, b), "two of them should hold on to each other");
        // One that has gone, whose home is on another floor.
        b.discard();
        rb.home = GlobalPos.of(Abyss.LEVEL, new BlockPos(3, 100, 4));
        CompoundTag t = PageMessage.found(p);
        List<CompoundTag> all = t.getListOrEmpty("somebodies").stream().map(s -> s.asCompound().orElseThrow()).toList();
        check(h, all.size() == 4 && all.get(0).getLongOr("learned", 0) == ra.learned, "all four should be on it, with all that each has learned");
        for (int i = 0; i < 4; i++) check(h, Arrays.equals(all.get(i).getIntArray("grips").orElseThrow(), i == 2 ? new int[] {0} : new int[0]), "there should be one line, from the third to the first");
        CompoundTag here = all.get(0).getCompoundOrEmpty("where"), below = all.get(1).getCompoundOrEmpty("where"), pack = all.get(3).getCompoundOrEmpty("where");
        check(h, here.getStringOr("in", "").equals("minecraft:overworld") && here.getIntOr("floor", 0) == -1 && here.read("at", Vec3.CODEC).orElseThrow().distanceTo(a.position()) < 0.01, "it should say where one is that is about: " + here);
        check(h, below.getStringOr("in", "").equals(Abyss.LEVEL.identifier().toString()) && below.getIntOr("floor", -1) == AbyssMap.KETER, "and which floor another is on: " + below);
        check(h, !pack.isEmpty() && !pack.contains("at"), "and that one is in the pack: " + pack);
        check(h, t.getListOrEmpty("crews").size() == Crew.CREWS, "every crew should be on it");
        // A crew's place is told as soon as there is one, and a floor's only to whoever has found it.
        GlobalPos at = GlobalPos.of(Level.OVERWORLD, new BlockPos(300, 70, 20));
        check(h, PageMessage.crew(1, false, at, false).contains("where") && !PageMessage.crew(1, false, null, false).contains("where"), "a crew's place should be told if it has one");
        check(h, Totems.floor(3) == -1 && Totems.floor(4) == AbyssMap.GEVURAH && Totems.floor(5) == AbyssMap.NETZACH && Totems.floor(6) == 12, "three crews are of the overworld and three of the floors");
        if (Crew.CREWS >= 4) check(h, !PageMessage.crew(4, false, at, false).contains("where") && PageMessage.crew(4, false, at, true).contains("where"), "a floor's should be told only once it is found");
        // Somebody else's page has none of them.
        ServerPlayer other = player(h, 2.5, 2.5);
        check(h, PageMessage.found(other).getListOrEmpty("somebodies").isEmpty() && Where.where(other).isEmpty(), "nobody else should be told of them");
        h.getLevel().getServer().getPlayerList().remove(other);
        // It all goes over the wire, the made-up one too.
        for (CompoundTag each : new CompoundTag[] {t, PageSample.of(p)}) {
            var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), h.getLevel().registryAccess());
            PageMessage.CODEC.encode(buffer, new PageMessage(each));
            check(h, PageMessage.CODEC.decode(buffer).found().equals(each), "the page should arrive as it was sent");
        }
        done(h, p);
    }

    private static void ways(GameTestHelper h) {
        // Facing south, west is to the right.
        float[][] all = {{0, 0, 10, 0}, {0, -10, 0, 90}, {0, 10, 0, -90}, {90, -10, 0, 0}, {90, 0, -10, 90}, {-180, 0, -10, 0}, {-90, 10, 0, 0}, {450, -10, 0, 0}};
        for (float[] each : all) check(h, Math.abs(Mth.wrapDegrees(Ways.turned(5, 5, each[0], 5 + each[1], 5 + each[2]) - each[3])) < 0.01, "facing " + each[0] + ", " + each[1] + " " + each[2] + " is " + Ways.turned(5, 5, each[0], 5 + each[1], 5 + each[2]) + " round, and not " + each[3]);
        check(h, Ways.turned(0, 0, 0, 0, -10) == -180 || Ways.turned(0, 0, 0, 0, -10) == 180, "right behind");
        check(h, Ways.steep(3, 40, 0) == 1 && Ways.steep(3, -40, 0) == -1 && Ways.steep(30, 10, 0) == 0 && Ways.steep(0, 2, 0) == 0 && Ways.here(1, 1) && !Ways.here(2, 1), "well above, well below, and neither");
        float was = 2;
        for (double far : new double[] {16, 60, 200, 700, 1600}) {
            check(h, Ways.grows(far) < was, "the farther the smaller");
            was = Ways.grows(far);
        }
        check(h, Ways.grows(0) == 1 && Ways.grows(1.0e9) == was && was > 0.3f, "but never bigger than that nor smaller than this");
        for (int many = 2; many < 24; many++) {
            float[][] ring = Ways.ring(many, 236, 76);
            for (int i = 0; i < many; i++) for (int o = 0; o < i; o++) check(h, Math.hypot(ring[i][0] - ring[o][0], ring[i][1] - ring[o][1]) > Math.min(60, 400f / many * 0.6f), "of " + many + ", " + i + " and " + o + " stand on each other");
        }
        h.succeed();
    }

    private static void totems(GameTestHelper h) {
        for (int which = 1; which <= Crew.CREWS; which++) {
            List<Family> built = new ArrayList<>();
            for (StackRules.Built b : Crew.built(which)) built.addAll(List.of(b.feet(), b.belly(), b.head()));
            List<Block> wears = Totems.of(which);
            check(h, wears.stream().map(b -> Family.of(b.defaultBlockState())).toList().equals(built), "crew " + which + "'s picture isn't what it is made of");
            // Drawn block for block, and not only kind for kind.
            check(h, wears.stream().distinct().count() > built.stream().distinct().count() || which == 1, "crew " + which + " should be drawn in its own blocks: " + wears);
        }
        for (Family f : Family.values()) check(h, Family.of(Totems.sample(f).defaultBlockState()) == f && Family.fits(new ItemStack(Totems.sample(f))), Totems.sample(f) + " should stand for " + f);
        h.succeed();
    }

    // ---- Seen ----

    /** Every number a pose has, in one row. */
    private static float[] row(Body b) {
        List<Float> all = new ArrayList<>(List.of(b.forward, b.up, b.lean, b.turn, b.tip, b.pour, b.stub, b.shut, b.lookX, b.dotsWide));
        for (float[] each : new float[][] {b.tall, b.wide, b.deep, b.gap, b.x, b.z, b.turned, b.pitched, b.rolled, b.stubZ, b.stubUp, b.stubLean, b.mittOut, b.shutEach}) for (float f : each) all.add(f);
        float[] row = new float[all.size()];
        for (int i = 0; i < row.length; i++) row[i] = all.get(i);
        return row;
    }

    private static float apart(float[] a, float[] b) {
        float most = 0;
        for (int i = 0; i < a.length; i++) most = Math.max(most, Math.abs(a[i] - b[i]));
        return most;
    }

    private static float[] at(Makeshift m, int act, float t) {
        Body b = new Body();
        b.stand();
        ActPoses.of(act).pose(b, t, m);
        return row(b);
    }

    private static void falls(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 2.5, 2.5);
        Makeshift m = standing(h, p, 6.5, 4.5, WOOL, WOOL, WOOL);
        Body stands = new Body();
        stands.stand();
        Map<Family, float[][]> seen = new HashMap<>();
        for (Family f : Family.values()) {
            m.wear(Makeshift.BELLY, Totems.sample(f).defaultBlockState());
            float[][] all = new float[LifeActs.TRIP_TICKS + 1][];
            for (int t = 0; t <= LifeActs.TRIP_TICKS; t++) {
                all[t] = at(m, LifeActs.TRIP, t);
                for (float each : all[t]) check(h, Float.isFinite(each), f + " comes to nothing at " + t);
            }
            check(h, apart(all[LifeActs.TRIP_TICKS], row(stands)) < 0.05f && (f == Family.STONE || apart(all[0], row(stands)) < 0.05f), f + " should begin and end as it stands");
            // It is taken for one of the fall that has been put on again if it is no different at any time.
            for (var o : seen.entrySet()) {
                boolean floors = f.ordinal() > Family.STONE.ordinal() || f == Family.SLIME || f == Family.GLASS || f == Family.LOOSE;
                float most = 0;
                for (int t = 0; t <= LifeActs.TRIP_TICKS; t++) most = Math.max(most, apart(all[t], o.getValue()[t]));
                check(h, !floors || most > 10 || most > 0.4f && (f == Family.LOOSE || o.getKey() == Family.LOOSE), f + " falls just as " + o.getKey() + " does");
            }
            seen.put(f, all);
        }
        done(h, p);
    }

    private static void seen(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 6.5, 6.5);
        Makeshift m = standing(h, p, 6.5, 4.5, WOOL, WOOL, WOOL);
        check(h, LifePoses.seat(m, 0) == 0, "it is up");
        hold(p, m, 0);
        h.runAfterDelay(40, () -> {
            m.act(Acts.NONE);
            check(h, LifePoses.seat(m, 0) == 1, "it should be seen sitting");
            Body b = new Body();
            b.stand();
            // Whatever its feet do when it only stands about.
            b.up = 2;
            b.lean = 10;
            b.stubLean[0] = 30;
            LifePoses.always(b, m, 0);
            boolean[] has = {true, true, true};
            b.stack(has);
            check(h, Math.abs(b.bottom[0]) < 0.01 && b.stubZ[0] > 3 && b.stubZ[1] > 3 && b.stubLean[0] == 0 && b.tall[0] < 0.95 && b.lean < 0, "on the ground, its feet out in front, lower than it stands");
            m.act(PlayActs.KNOCKED);
            check(h, LifePoses.seat(m, 0) == 0, "knocked, it is off its seat");
            m.act(PlayActs.PAT);
            check(h, LifePoses.seat(m, 0) == 1, "patted, it isn't");
            done(h, p);
        });
    }
}
