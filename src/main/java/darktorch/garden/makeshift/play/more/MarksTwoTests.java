package darktorch.garden.makeshift.play.more;

import static darktorch.garden.makeshift.play.PlayTests.*;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.FindPart;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.LifeTests;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.Stamps;
import darktorch.garden.makeshift.play.Voice;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.joml.Vector3f;

/** That the wants of the puff, the fan, the laurel, the moon and the root are found where they should be, do what they should alone and with others, and leave the world and everyone's homes as they were. */
final class MarksTwoTests {
    private MarksTwoTests() {}

    private static final Mark[] OURS = {Mark.PUFF, Mark.FAN, Mark.LAUREL, Mark.MOON, Mark.ROOT};

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "stamps_are_carved_from_blocks", 40, MarksTwoTests::blocks);
        add(event, "stamps_are_carved_from_a_peacock_and_two_clocks", 60, MarksTwoTests::notBlocks);
        add(event, "the_moon_is_taken_only_on_its_own_floor", 20, MarksTwoTests::moon);
        add(event, "puff_alone_goes_up_and_nowhere_else", 260, MarksTwoTests::puffAlone);
        add(event, "puff_goes_no_higher_than_there_is_room", 200, MarksTwoTests::puffIndoors);
        add(event, "puff_goes_round_the_others", 800, MarksTwoTests::puffsOthers);
        add(event, "fan_struts_both_ways_before_a_player", 700, MarksTwoTests::fanAlone);
        add(event, "fan_has_the_others_stand_round", 900, MarksTwoTests::fanRing);
        add(event, "two_fans_take_turns", 900, MarksTwoTests::twoFans);
        for (LaurelFeats.Kind kind : LaurelFeats.Kind.values()) add(event, "laurel_runs_to_cheer_a_" + kind.name().toLowerCase(java.util.Locale.ROOT), 400, h -> cheers(h, kind));
        add(event, "laurel_never_cheers_itself", 300, MarksTwoTests::notItself);
        add(event, "laurel_claps_for_its_owner", 640, MarksTwoTests::claps);
        add(event, "moon_leaps_to_the_highest_place", 700, MarksTwoTests::moonUp);
        add(event, "moon_walks_where_it_cannot_leap", 700, MarksTwoTests::moonWalks);
        add(event, "moon_leaps_over_the_others", 700, MarksTwoTests::moonFrogs);
        add(event, "root_goes_down_and_only_its_head_can_be_touched", 480, MarksTwoTests::rootAlone);
        add(event, "root_taps_on_hard_ground", 200, MarksTwoTests::rootHard);
        add(event, "a_hand_a_block_or_a_lift_brings_a_root_up", 400, MarksTwoTests::rootUp);
        add(event, "too_few_pull_and_tire", 800, h -> tug(h, false));
        add(event, "enough_pull_and_out_it_comes", 800, h -> tug(h, true));
        add(event, "herds_take_only_who_may_be_led", 60, MarksTwoTests::herds);
        add(event, "herds_end_and_give_back_homes", 700, MarksTwoTests::homes);
        add(event, "a_mark_costs_no_more_than_it_may", 240, MarksTwoTests::costs);
        add(event, "wants_change_nothing_in_the_world", 1200, MarksTwoTests::nothing);
        add(event, "acts_end_as_they_began", 20, MarksTwoTests::poses);
        add(event, "commands_stage_them", 300, MarksTwoTests::commands);
        for (Mark mark : OURS) {
            add(event, mark.id() + "_shows_its_moves_often", 2200, h -> often(h, mark));
            add(event, mark.id() + "_gives_way_to_sleep_hands_and_games", 900, h -> givesWay(h, mark));
        }
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        LifeTests.add(event, "marktwo_" + name, ticks, body);
    }

    // ---- What the tests share ----

    @SuppressWarnings("removal")
    private static ServerPlayer someone(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    /** Its body has to be known for its own before it has an owner, or one more would be made for them at home. */
    private static void owns(GameTestHelper h, ServerPlayer p, Makeshift... all) {
        for (Makeshift m : all) {
            Record r = Records.of(m);
            h.runAfterDelay(2, () -> {
                m.owner = r.owner = p.getUUID();
                r.settled = true;
                r.home = GlobalPos.of(m.level().dimension(), m.blockPosition());
            });
        }
    }

    private static void leaves(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
    }

    private static void looksAway(ServerPlayer p, Makeshift m) {
        p.lookAt(EntityAnchorArgument.Anchor.EYES, p.position().add(p.position().subtract(m.position())));
    }

    /** Marked, and told not to wait. */
    private static void wants(Makeshift m, Mark mark) {
        Stamps.mark(m, mark);
        m.notes.put(MarksTwoWant.NOW, true);
        // Its moves, and its habit, are for other tests.
        quiet(m);
    }

    /** It has only just done all it can, so that it does nothing by itself for a while. */
    private static void quiet(Makeshift m) {
        long[] played = new long[Move.values().length];
        Arrays.fill(played, m.level().getGameTime());
        m.notes.put("performed", played);
        m.notes.put("heads.next", Long.MAX_VALUE);
    }

    private static Body posed(Makeshift m, int act, float t) {
        Body b = new Body();
        b.stand();
        ActPoses.of(act).pose(b, t, m);
        return b;
    }

    /** Whenever one of these begins something else, when, which and what. */
    private static List<String> traced(GameTestHelper h, Makeshift... all) {
        List<String> did = new ArrayList<>();
        int[] was = new int[all.length];
        h.onEachTick(() -> {
            for (int i = 0; i < all.length; i++) if (all[i].act() != was[i]) did.add(h.getTick() + "." + i + ":" + (was[i] = all[i].act()));
        });
        return did;
    }

    /** Everything heard close to each of these, until the test is over. */
    private static Map<Makeshift, List<SoundEvent>> hears(GameTestHelper h, int until, Makeshift... all) {
        Map<Makeshift, List<SoundEvent>> heard = new HashMap<>();
        for (Makeshift m : all) heard.put(m, new ArrayList<>());
        Consumer<PlayLevelSoundEvent.AtPosition> on = e -> heard.forEach((m, sounds) -> {
            if (e.getLevel() == m.level() && e.getPosition().distanceTo(m.position()) < 0.4) sounds.add(e.getSound().value());
        });
        NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.AtPosition.class, on);
        h.runAfterDelay(until, () -> NeoForge.EVENT_BUS.unregister(on));
        return heard;
    }

    // ---- Where they are found ----

    private static ItemStack blank(ServerPlayer p) {
        ItemStack blank = new ItemStack(Stamps.BLANK.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, blank);
        return blank;
    }

    private static void blocks(GameTestHelper h) {
        yard(h, Blocks.STONE);
        ServerPlayer p = someone(h, 4.5, 4.5);
        BlockPos at = new BlockPos(6, 4, 4);
        Map<Block, Mark> sources = Map.of(AbyssBlocks.BRIMSTONE.get(), Mark.PUFF, AbyssBlocks.LAUREL_LEAVES.get(), Mark.LAUREL, AbyssBlocks.PITCH_ROOT.get(), Mark.ROOT, AbyssBlocks.CARD_DRAWERS.get(), Mark.ECHO);
        sources.forEach((block, mark) -> {
            h.setBlock(at, block);
            BlockPos on = h.absolutePos(at);
            BlockState was = h.getLevel().getBlockState(on);
            ItemStack blank = blank(p);
            p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(on));
            Stamps.BLANK.get().inventoryTick(blank, h.getLevel(), p, EquipmentSlot.MAINHAND);
            check(h, blank.hasFoil(), "a blank stamp should glint at " + block);
            Stamps.BLANK.get().onItemUseFirst(blank, new UseOnContext(h.getLevel(), p, InteractionHand.MAIN_HAND, blank, new BlockHitResult(Vec3.atCenterOf(on), Direction.WEST, on, false)));
            check(h, p.getMainHandItem().is(Stamps.CARVED.get(mark).get()), block + " should carve " + mark + ", and it's " + p.getMainHandItem());
            check(h, h.getLevel().getBlockState(on) == was, block + " should be as it was");
        });
        h.setBlock(at, Blocks.OAK_LEAVES);
        check(h, Stamps.in(h.getLevel(), h.absolutePos(at), h.getLevel().getBlockState(h.absolutePos(at))) == null, "there's no laurel in oak");
        leaves(h, p);
        h.succeed();
    }

    private static void notBlocks(GameTestHelper h) {
        yard(h, Blocks.STONE);
        roof(h);
        ServerPlayer p = someone(h, 4.5, 4.5);
        var bird = h.spawnWithNoFreeWill(QuietBeasts.PEACOCK.get(), new Vec3(6.5, 3, 4.5));
        FindPart clocks = FindPart.alone(h.getLevel(), h.absoluteVec(new Vec3(4.5, 4, 6.5)), new Vector3f(1.2f, 1.2f, 0.4f), "hod_two_clocks", 991);
        FindPart other = FindPart.alone(h.getLevel(), h.absoluteVec(new Vec3(4.5, 4, 2.5)), new Vector3f(1.2f, 1.2f, 0.4f), "binah_bottle", 992);
        h.runAfterDelay(5, () -> {
            float well = bird.getHealth();
            for (var each : List.of(bird, clocks)) {
                ItemStack blank = blank(p);
                p.lookAt(EntityAnchorArgument.Anchor.EYES, each.getBoundingBox().getCenter());
                Stamps.BLANK.get().inventoryTick(blank, h.getLevel(), p, EquipmentSlot.MAINHAND);
                check(h, blank.hasFoil(), "a blank stamp should glint at " + each);
                p.interactOn(each, InteractionHand.MAIN_HAND, each.position());
                Mark mark = each == bird ? Mark.FAN : Mark.ECHO;
                check(h, p.getMainHandItem().is(Stamps.CARVED.get(mark).get()), each + " should carve " + mark + ", and it's " + p.getMainHandItem());
                check(h, !each.isRemoved(), "it should still be there");
            }
            check(h, bird.getHealth() == well, "nobody should be hurt");
            check(h, Stamps.of(other) == null, "another find has nothing in it");
            clocks.discard();
            other.discard();
            leaves(h, p);
            h.succeed();
        });
    }

    /** A game test has no Abyss, so this asks what is asked there. */
    private static void moon(GameTestHelper h) {
        check(h, MarksTwo.moon(AbyssMap.YESOD, -45, true) && MarksTwo.moon(AbyssMap.YESOD, -30, true), "held up on Yesod, under the open sky, it should be taken");
        check(h, !MarksTwo.moon(AbyssMap.YESOD, -29, true) && !MarksTwo.moon(AbyssMap.YESOD, 45, true), "it should have to be held up");
        check(h, !MarksTwo.moon(AbyssMap.YESOD, -45, false), "not under a roof");
        for (int floor = 0; floor <= 12; floor++) check(h, floor == AbyssMap.YESOD || !MarksTwo.moon(floor, -90, true), "not on " + floor);
        ServerPlayer p = someone(h, 4.5, 4.5);
        p.setXRot(-60);
        check(h, MarksTwo.inAir(p) == null, "nor at home");
        leaves(h, p);
        h.succeed();
    }

    // ---- Puff ----

    private static void puffAlone(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, COPPER);
        Vec3 stood = m.position();
        var heard = hears(h, 250, m);
        double[] high = new double[1];
        int[] pops = new int[1];
        h.runAfterDelay(3, () -> wants(m, Mark.PUFF));
        h.onEachTick(() -> {
            high[0] = Math.max(high[0], m.getY() - stood.y);
            if (m.act() == MarksTwoActs.POPS && m.into(0) == 0) pops[0]++;
            check(h, m.position().subtract(stood).horizontalDistance() < 0.05, "it should go straight up and down");
            check(h, m.act() != PlayActs.KNOCKED, "coming down shouldn't be a fall");
        });
        h.runAfterDelay(240, () -> {
            check(h, pops[0] == 2 && high[0] > 0.95 && high[0] < 1.1, "even copper should go a block up, twice, and it went " + high[0] + ", " + pops[0] + " times");
            check(h, m.onGround() && !m.isNoGravity() && Math.abs(m.getY() - stood.y) < 0.01, "and be down again");
            check(h, heard.get(m).contains(SoundEvents.BELL_BLOCK), "metal should clang");
            h.succeed();
        });
    }

    private static void puffIndoors(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int x = 1; x < 17; x++) for (int z = 1; z < 8; z++) h.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        double[] high = new double[1];
        h.runAfterDelay(3, () -> wants(m, Mark.PUFF));
        h.onEachTick(() -> high[0] = Math.max(high[0], at(h, m).y - 3));
        h.runAfterDelay(180, () -> {
            check(h, high[0] > 0.2 && high[0] < 0.65, "it should go as high as there's room for, and went " + high[0]);
            h.succeed();
        });
    }

    private static void puffsOthers(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL), a = put(h, 9.5, 3.5, COPPER), b = put(h, 4.5, 6.5, ICE), sitter = put(h, 3.5, 2.5, WOOL);
        owned(m, a, b, sitter);
        sitter.sits(true);
        List<Makeshift> all = List.of(a, b);
        Vec3[] stood = {a.position(), b.position()};
        double[] up = new double[2];
        boolean[] patted = new boolean[3], popped = new boolean[1];
        List<String> did = traced(h, m, a, b);
        for (Makeshift each : List.of(a, b, sitter)) quiet(each);
        h.runAfterDelay(3, () -> wants(m, Mark.PUFF));
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) {
                up[i] = Math.max(up[i], all.get(i).getY() - stood[i].y);
                patted[i] |= all.get(i).act() == PlayActs.PAT;
                check(h, all.get(i).position().subtract(stood[i]).horizontalDistance() < 0.1, "a puff should send nobody anywhere");
                check(h, !Knocked.sliding(all.get(i)) && all.get(i).act() != PlayActs.KNOCKED, "nor knock them");
            }
            patted[2] |= sitter.act() == PlayActs.PAT;
            popped[0] |= m.act() == MarksTwoActs.POPS;
        });
        h.succeedWhen(() -> {
            check(h, patted[0] && patted[1], "each should be puffed under and answer as to a hand: " + did);
            for (double u : up) check(h, u > 0.18 && u < 0.45, "each should get about four pixels up, and got " + Arrays.toString(up));
            check(h, popped[0] && m.act() == 0, "and last it should do it to itself");
            check(h, !patted[2], "one told to sit should be left alone");
        });
    }

    // ---- Fan ----

    private static void fanAlone(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 8.5, 1.6);
        Makeshift m = put(h, 8.5, 5.5, HAY);
        looksAway(p, m);
        h.runAfterDelay(3, () -> wants(m, Mark.FAN));
        double[] reach = {99, -99};
        int[] shows = new int[1];
        h.onEachTick(() -> {
            if (h.getTick() < 5 || m.mark() != Mark.FAN) return;
            reach[0] = Math.min(reach[0], at(h, m).x);
            reach[1] = Math.max(reach[1], at(h, m).x);
            if (m.act() != MarksTwoActs.SHOWS) return;
            if (m.into(0) == 0) shows[0]++;
            Vec3 faces = h.absoluteVec(Vec3.directionFromRotation(0, m.yBodyRot)).subtract(h.absoluteVec(Vec3.ZERO));
            Vec3 to = p.position().subtract(m.position()).multiply(1, 0, 1).normalize();
            if (m.into(0) > 5) check(h, Vec3.directionFromRotation(0, m.yBodyRot).dot(to) > 0.6, "it should show itself to whoever is looking, and faces " + faces);
        });
        h.succeedWhen(() -> {
            check(h, reach[0] < 6.4 && reach[1] > 10.6, "it should strut three blocks each way, and went from " + reach[0] + " to " + reach[1]);
            check(h, shows[0] >= 2 && m.act() == 0, "and stop at each end to show both sides, and did " + shows[0] + " times");
            Body b = posed(m, MarksTwoActs.SHOWS, 11), c = posed(m, MarksTwoActs.SHOWS, 26);
            check(h, b.turn > 60 && c.turn < -60, "one side, and the other");
            leaves(h, p);
        });
    }

    private static void fanRing(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 8.5, 6.5, WOOL), a = put(h, 8.5, 2.5, WOOD), b = put(h, 4.5, 3.5, WOOL), c = put(h, 12.5, 3.5, HAY), sitter = put(h, 14.5, 6.5, WOOL), stranger = put(h, 2.5, 6.5, WOOL);
        owned(m, a, b, c, sitter);
        owned(stranger);
        sitter.sits(true);
        List<Makeshift> all = List.of(a, b, c);
        Map<Makeshift, Vec3> homes = new HashMap<>();
        for (Makeshift each : List.of(a, b, c, sitter, stranger)) {
            quiet(each);
            each.home = each.position();
            homes.put(each, each.home);
        }
        h.runAfterDelay(3, () -> wants(m, Mark.FAN));
        Set<Makeshift> watched = new HashSet<>();
        boolean[] together = new boolean[1], over = new boolean[1];
        h.onEachTick(() -> {
            int now = 0;
            for (Makeshift o : all) if (o.act() == MarksTwoActs.WATCHES) {
                watched.add(o);
                now++;
                double far = o.position().distanceTo(h.absoluteVec(new Vec3(8.5, 3, 6.5)));
                check(h, far > 1.2 && far < 4.2, "they should stand about three blocks off, and one is " + far);
            }
            together[0] |= now == 3 && (m.act() == MarksTwoActs.STRUTS || m.act() == MarksTwoActs.SHOWS);
            check(h, sitter.act() != MarksTwoActs.WATCHES && stranger.act() != MarksTwoActs.WATCHES && !MarksTwoHerds.led(sitter) && !MarksTwoHerds.led(stranger), "neither a sitter nor somebody else's should be led");
            over[0] |= together[0] && all.stream().noneMatch(MarksTwoHerds::led);
        });
        h.succeedWhen(() -> {
            check(h, watched.size() == 3 && together[0], "all three should come and look on together, and " + watched.size() + " did");
            check(h, over[0] && h.getTick() < 620, "it should be over in half a minute");
            for (Makeshift o : all) check(h, homes.get(o).equals(o.home) && o.sent == null && o.act() != MarksTwoActs.WATCHES, "each should have its own home again, and one has " + o.home);
        });
    }

    private static void twoFans(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 9.5, 6.5, WOOL), rival = put(h, 6.5, 6.5, WOOL), looks = put(h, 9.5, 3.5, WOOL);
        owned(m, rival, looks);
        quiet(looks);
        h.runAfterDelay(3, () -> {
            wants(m, Mark.FAN);
            Stamps.mark(rival, Mark.FAN);
            quiet(rival);
        });
        List<Makeshift> turns = new ArrayList<>();
        Set<Makeshift> looked = new HashSet<>();
        List<String> did = traced(h, m, rival, looks);
        h.onEachTick(() -> {
            for (Makeshift each : List.of(m, rival)) if (each.act() == MarksTwoActs.SHOWS) {
                Makeshift other = each == m ? rival : m;
                check(h, other.act() != MarksTwoActs.SHOWS && other.act() != MarksTwoActs.STRUTS, "one at a time, and the other is doing " + other.act());
                if (turns.isEmpty() || turns.getLast() != each) turns.add(each);
                double want = Math.toDegrees(Math.atan2(looks.getX() - each.getX(), each.getZ() - looks.getZ()));
                if (looks.act() == MarksTwoActs.WATCHES && each.into(0) == 40) did.add("looks %.0f for %.0f, body %.0f, %s to %s".formatted(looks.yHeadRot, want, looks.yBodyRot, at(h, looks), at(h, each)));
                if (looks.act() == MarksTwoActs.WATCHES && each.into(0) > 30 && Math.abs(Mth.wrapDegrees(looks.yHeadRot - want)) < 15) looked.add(each);
            }
        });
        h.succeedWhen(() -> {
            check(h, turns.size() == 2, "each should have its turn, and " + turns.size() + " have: " + did);
            check(h, looked.size() == 2, "and a head should go from one to the other, and went to " + looked + ": " + did);
            check(h, !MarksTwoHerds.led(m) && !MarksTwoHerds.led(rival) && !MarksTwoHerds.led(looks), "and then it is over");
        });
    }

    // ---- Laurel ----

    private static void cheers(GameTestHelper h, LaurelFeats.Kind kind) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL), did = put(h, 11.5, 4.5, WOOD), near = put(h, 12.5, 6.5, HAY), sleeps = put(h, 13.5, 2.5, WOOL);
        owned(m, did, near, sleeps);
        for (Makeshift each : List.of(m, did, near, sleeps)) quiet(each);
        Stamps.mark(m, Mark.LAUREL);
        var heard = hears(h, 390, near);
        List<String> acts = traced(h, m, did, near);
        h.runAfterDelay(20, () -> sleeps.act(LifeActs.SLEEP));
        boolean[] seen = new boolean[4];
        h.onEachTick(() -> {
            if (h.getTick() < 28) check(h, m.act() != MarksTwoActs.CHEERS, "there was nothing to cheer yet");
            if (m.act() == MarksTwoActs.CHEERS) {
                seen[0] = true;
                Vec3 to = did.position().subtract(m.position()).multiply(1, 0, 1);
                check(h, to.length() < 2.6 && Vec3.directionFromRotation(0, m.yBodyRot).dot(to.normalize()) > 0.8, "it should run right up to them, and turn to them");
            }
            seen[1] |= near.act() == MarksTwoActs.JOINS;
            seen[2] |= did.act() == MarksTwoActs.JOINS || sleeps.act() == MarksTwoActs.JOINS;
        });
        // Each as it really comes about.
        h.runAfterDelay(30, () -> {
            switch (kind) {
                case POINT -> did.act(GameActs.HOPS);
                case SUMMIT -> did.star(true);
                case LEARNED -> {
                    did.act(0);
                    Learning.learn(did, Move.HOP);
                    did.act(0);
                    check(h, Learning.perform(did, Move.HOP), "it should do what it learned");
                }
                case LEAP -> {
                    Vec3 to = did.position().add(along(h).scale(-2));
                    MarksTwoArc.leap(did, did.position(), to, 1.5).begin(did);
                }
            }
        });
        if (kind == LaurelFeats.Kind.POINT) h.runAfterDelay(52, () -> did.act(0));
        h.succeedWhen(() -> {
            check(h, seen[0] && seen[1], "it should come and cheer, and the other join in: " + Arrays.toString(seen) + ", " + acts);
            check(h, !seen[2], "neither whoever it is for nor a sleeper should");
            check(h, heard.get(near).contains(Voice.of(near.block(Makeshift.HEAD)).getSoundEvent().value()), "in its head's voice");
        });
    }

    private static void notItself(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL), other = put(h, 7.5, 4.5, WOOD);
        owned(m, other);
        quiet(m);
        quiet(other);
        Stamps.mark(m, Mark.LAUREL);
        h.runAfterDelay(20, () -> m.star(true));
        h.runAfterDelay(30, () -> m.act(GameActs.HOPS));
        h.runAfterDelay(50, () -> m.act(0));
        h.onEachTick(() -> check(h, m.act() != MarksTwoActs.CHEERS && m.act() != MarksTwoActs.CLAPS && other.act() != MarksTwoActs.JOINS, "it should never do it for itself"));
        h.runAfterDelay(280, h::succeed);
    }

    private static void claps(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 7.5, 2.5);
        Makeshift m = put(h, 7.5, 5.5, WOOL);
        owns(h, p, m);
        looksAway(p, m);
        quiet(m);
        Stamps.mark(m, Mark.LAUREL);
        int[] clapped = new int[1];
        List<String> did = traced(h, m);
        h.onEachTick(() -> {
            if (m.act() == MarksTwoActs.CLAPS && m.into(0) == 0) clapped[0]++;
        });
        h.runAfterDelay(200, () -> {
            // It has said hello by now, which is its owner come home.
            check(h, clapped[0] == 1, "it should have clapped once for its owner coming home, and did " + clapped[0] + " times: " + did);
            m.notes.remove("marktwo.clapped");
            p.jumpFromGround();
        });
        h.runAfterDelay(360, () -> {
            check(h, clapped[0] == 2, "it should clap for a jump, and has " + clapped[0] + " times");
            p.jumpFromGround();
        });
        h.runAfterDelay(430, () -> {
            check(h, clapped[0] == 2, "but not for every jump");
            m.notes.remove("marktwo.clapped");
            // What a player does to a head in the air.
            var head = new darktorch.garden.makeshift.game.ThrownHead(darktorch.garden.makeshift.parts.GameParts.HEAD.get(), h.getLevel());
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(p, head));
        });
        h.runAfterDelay(590, () -> {
            check(h, clapped[0] == 3, "it should clap for a bat, and has " + clapped[0] + " times");
            leaves(h, p);
            h.succeed();
        });
    }

    // ---- Moon ----

    private static void moonUp(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        // Two high, then four, too high to step up for any feet, and with nothing else near as high.
        for (int z = 3; z < 6; z++) for (int y = 3; y < 7; y++) {
            if (y < 5) h.setBlock(new BlockPos(8, y, z), Blocks.STONE);
            h.setBlock(new BlockPos(11, y, z), Blocks.STONE);
        }
        Makeshift m = put(h, 5.5, 4.5, COPPER);
        m.home = h.absoluteVec(new Vec3(8.5, 3, 4.5));
        var heard = hears(h, 690, m);
        h.runAfterDelay(3, () -> wants(m, Mark.MOON));
        int[] leaps = new int[1];
        double[] fast = new double[1];
        h.onEachTick(() -> {
            if (m.act() == MarksTwoActs.LEAPS && m.into(0) == 0) leaps[0]++;
            if (m.act() == MarksTwoActs.LEAPS) fast[0] = Math.max(fast[0], m.getDeltaMovement().horizontalDistance());
            check(h, m.act() != PlayActs.KNOCKED && m.act() != PlayActs.KNOCKED_ON, "it should land softly");
        });
        h.succeedWhen(() -> {
            check(h, at(h, m).y > 6.9 && m.act() == MarksTwoActs.MOONS, "copper should get to the top and look up, and is at " + at(h, m));
            check(h, leaps[0] >= 2 && leaps[0] < 8 && fast[0] < 0.2, "by slow leaps: " + leaps[0] + " at " + fast[0]);
            check(h, m.onGround() && !m.isNoGravity(), "and stand there");
            check(h, !heard.get(m).contains(SoundEvents.BELL_BLOCK), "without a clang");
        });
    }

    private static void moonWalks(GameTestHelper h) {
        yard(h, Blocks.STONE);
        // A ceiling too low to leap under, and a step up beyond it. It is roofed over so that nothing else is high.
        for (int x = 1; x < 17; x++) for (int z = 1; z < 8; z++) h.setBlock(new BlockPos(x, x < 9 ? 5 : 6, z), Blocks.STONE);
        for (int z = 1; z < 8; z++) for (int x = 11; x < 17; x++) h.setBlock(new BlockPos(x, 3, z), Blocks.STONE);
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 6; y < 8; y++) if (y == 7 || x < 9 || x == 17 || z == 0 || z == 8) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        Makeshift m = put(h, 8.5, 4.5, HAY);
        m.home = m.position();
        h.runAfterDelay(3, () -> wants(m, Mark.MOON));
        h.onEachTick(() -> check(h, m.act() != MarksTwoActs.LEAPS, "it shouldn't leap where there's no room to"));
        h.succeedWhen(() -> check(h, at(h, m).y > 3.9 || m.act() == MarksTwoActs.MOONS, "it should walk up instead, and is at " + at(h, m)));
    }

    private static void moonFrogs(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, STONE), a = put(h, 7.5, 4.5, WOOL), b = put(h, 11.5, 4.5, WOOD);
        owned(m, a, b);
        List<Makeshift> all = List.of(a, b);
        all.forEach(MarksTwoTests::quiet);
        Vec3[] stood = {a.position(), b.position()};
        h.runAfterDelay(3, () -> wants(m, Mark.MOON));
        double[] clear = {-1, -1};
        List<String> did = traced(h, m, a, b);
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) {
                Makeshift o = all.get(i);
                if (m.act() == MarksTwoActs.LEAPS && !m.onGround() && m.position().subtract(o.position()).horizontalDistance() < 0.15) clear[i] = Math.max(clear[i], m.getY() - o.getY() - o.getBbHeight());
                check(h, o.position().distanceTo(stood[i]) < 0.1 && !Knocked.sliding(o), "nobody should be touched");
            }
        });
        h.succeedWhen(() -> {
            check(h, clear[0] >= 0.45 && clear[1] >= 0.45, "it should go over each with half a block to spare, and had " + Arrays.toString(clear) + ": " + did);
            check(h, m.act() == MarksTwoActs.MOONS && !m.isNoGravity(), "and then look up, and is doing " + m.act());
        });
    }

    // ---- Root ----

    private static void rootAlone(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOD);
        h.runAfterDelay(3, () -> wants(m, Mark.ROOT));
        double[] tall = {m.getBbHeight()};
        boolean[] down = new boolean[1];
        h.onEachTick(() -> {
            if (m.act() == MarksTwoActs.PLANTED && m.into(0) > 2 && !down[0]) {
                down[0] = true;
                check(h, m.getBbHeight() < 0.55 && tall[0] > 1.3, "only its head should be there to be touched, and it is " + m.getBbHeight() + " tall");
                check(h, h.getLevel().getBlockState(m.blockPosition().below()).is(Blocks.GRASS_BLOCK) && h.getLevel().getBlockState(m.blockPosition()).isAir(), "the ground should be as it was");
                Body b = posed(m, MarksTwoActs.PLANTED, 40);
                b.stack(new boolean[] {true, true, true});
                check(h, b.up < -13 && b.sprout == 1 && Math.abs(b.bottom[Body.HEAD]) < 0.2, "only its head should show, with a sprout on it, and its bottom is at " + b.bottom[Body.HEAD]);
            }
        });
        h.succeedWhen(() -> {
            check(h, down[0] && m.act() == 0, "it should go down, and come out again by itself");
            check(h, m.getBbHeight() == tall[0] && m.getPose() == Pose.STANDING && Math.abs(at(h, m).y - 3) < 0.05, "all of it, where it was, and it is at " + at(h, m) + " and " + m.getBbHeight() + " tall");
        });
    }

    private static void rootHard(GameTestHelper h) {
        yard(h, Blocks.STONE);
        Makeshift m = put(h, 6.5, 4.5, WOOD);
        Vec3 stood = m.position();
        h.runAfterDelay(3, () -> wants(m, Mark.ROOT));
        boolean[] tapped = new boolean[1];
        h.onEachTick(() -> {
            tapped[0] |= m.act() == MarksTwoActs.TAPS;
            check(h, m.act() != MarksTwoActs.PLANTS && !MarksTwoActs.planted(m.act()), "there's no going down in stone");
        });
        h.runAfterDelay(100, () -> {
            check(h, tapped[0] && m.position().distanceTo(stood) < 0.05, "it should tap the ground and sit");
            h.succeed();
        });
    }

    private static void rootUp(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.7);
        Makeshift m = put(h, 6.5, 4.5, WOOD);
        owns(h, p, m);
        quiet(m);
        looksAway(p, m);
        for (int i = 0; i < 3; i++) {
            int way = i;
            h.runAfterDelay(60 + i * 100, () -> {
                m.act(MarksTwoActs.PLANTED);
                p.setShiftKeyDown(false);
                looksAway(p, m);
            });
            h.runAfterDelay(65 + i * 100, () -> {
                check(h, m.getPose() == RootWant.SUNK && m.getBbHeight() < 0.55, "it should be in the ground, and is doing " + m.act());
                p.lookAt(EntityAnchorArgument.Anchor.EYES, m.position().add(0, 0.3, 0));
                p.setItemInHand(InteractionHand.MAIN_HAND, way == 1 ? new ItemStack(WOOL) : ItemStack.EMPTY);
                if (way == 2) p.setShiftKeyDown(true);
                else p.interactOn(m, InteractionHand.MAIN_HAND, m.position());
            });
            h.runAfterDelay(68 + i * 100, () -> {
                String what = List.of("a hand", "a block", "its owner bending to lift it").get(way);
                check(h, m.getPose() == Pose.STANDING && m.getBbHeight() > 1.3, what + " should bring it up at once, and it is doing " + m.act());
                check(h, way != 0 || m.act() == PlayActs.PAT, "and it should answer the hand, and is doing " + m.act());
                check(h, way != 2 || m.act() == LifeActs.ASK, "and have its mitts up, and is doing " + m.act());
            });
        }
        h.runAfterDelay(280, () -> {
            leaves(h, p);
            h.succeed();
        });
    }

    private static void tug(GameTestHelper h, boolean enough) {
        yard(h, Blocks.GRASS_BLOCK);
        // Wood weighs nine, and takes three.
        Makeshift m = put(h, 4.5, 4.5, WOOD), a = put(h, 8.5, 3.5, WOOL), b = put(h, 9.5, 5.5, WOOL), c = put(h, 11.5, 4.5, HAY);
        check(h, RootWant.takes(m) == 3, "wood should take three");
        if (!enough) c.discard();
        List<Makeshift> all = enough ? List.of(a, b, c) : List.of(a, b);
        owned(m, a, b, c);
        Map<Makeshift, Vec3> homes = new HashMap<>();
        for (Makeshift each : all) {
            quiet(each);
            each.home = each.position();
            homes.put(each, each.home);
        }
        h.runAfterDelay(3, () -> wants(m, Mark.ROOT));
        long[] began = {-1}, ended = {-1};
        int[] pulled = new int[1];
        Set<Makeshift> fell = new HashSet<>(), tired = new HashSet<>();
        h.onEachTick(() -> {
            if (m.act() == MarksTwoActs.TUGGED && began[0] < 0) began[0] = h.getTick();
            if (began[0] >= 0 && ended[0] < 0) {
                if (m.act() != MarksTwoActs.TUGGED) ended[0] = h.getTick();
                pulled[0] = Math.max(pulled[0], (int) all.stream().filter(o -> o.act() == MarksTwoActs.TUGS).count());
                // In a line: none beside another.
                for (Makeshift o : all) for (Makeshift q : all) if (o != q && o.act() == MarksTwoActs.TUGS && q.act() == MarksTwoActs.TUGS) check(h, o.distanceTo(q) > 0.45, "they should stand one behind another");
            }
            for (Makeshift o : all) {
                if (o.act() == MarksTwoActs.FALLS) fell.add(o);
                if (o.act() == MarksTwoActs.TIRED) tired.add(o);
            }
        });
        h.succeedWhen(() -> {
            check(h, ended[0] > 0 && pulled[0] == all.size(), "all of them should pull, and " + pulled[0] + " did");
            long took = ended[0] - began[0];
            check(h, enough ? Math.abs(took - RootWant.GIVES) < 4 : Math.abs(took - RootWant.TIRES) < 4, "it should be settled in time, and took " + took);
            check(h, enough ? fell.size() == 3 && tired.isEmpty() : tired.size() == 2 && fell.isEmpty(), "with enough they fall over, and with too few they tire: " + fell.size() + ", " + tired.size());
            check(h, m.act() == 0 && m.getBbHeight() > 1.3 && h.getTick() < 640, "and it is out, one way or the other, and is doing " + m.act());
            for (Makeshift o : all) check(h, homes.get(o).equals(o.home), "each should have its own home again");
        });
    }

    // ---- Herds and what they cost ----

    private static void herds(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 2.5, 4.5, WOOL), other = put(h, 4.5, 4.5, WOOL), a = put(h, 6.5, 4.5, WOOL), sleeps = put(h, 8.5, 4.5, WOOL), sitter = put(h, 10.5, 4.5, WOOL), crew = put(h, 12.5, 4.5, WOOL), stranger = put(h, 14.5, 4.5, WOOL),
                wild = put(h, 15.5, 6.5, WOOL);
        owned(m, other, a, sleeps, sitter, crew);
        owned(stranger);
        sleeps.act(LifeActs.SLEEP);
        sitter.sits(true);
        Vec3 to = h.absoluteVec(new Vec3(8.5, 3, 6.5));
        for (Makeshift no : List.of(m, sleeps, sitter, stranger, wild)) check(h, !MarksTwoHerds.lead(m, no, to, 100) && !MarksTwoHerds.led(no) && no.sent == null, "it shouldn't lead that one");
        Crew c = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(12.5, 3, 2.5)), 0);
        Makeshift member = c.members.getFirst();
        member.owner = m.owner;
        check(h, !MarksTwoHerds.lead(m, member, to, 100), "nor a crew's");
        c.members.forEach(Makeshift::discard);
        check(h, MarksTwoHerds.lead(m, a, to, 100) && MarksTwoHerds.led(a) && a.sent == to, "its owner's other one it should");
        check(h, !MarksTwoHerds.lead(other, a, to, 100), "one at a time");
        check(h, MarksTwoHerds.lead(m, a, to.add(1, 0, 0), 100), "whoever leads it may change its mind");
        MarksTwoHerds.free(a);
        check(h, !MarksTwoHerds.led(a) && a.sent == null && MarksTwoHerds.lead(other, a, to, 100), "let go, another may lead it");
        h.succeed();
    }

    private static void homes(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 2.5, 4.5, WOOL), a = put(h, 6.5, 4.5, WOOL), b = put(h, 6.5, 6.5, WOOL);
        owned(m, a, b);
        Vec3 home = a.position(), its = b.position();
        a.home = home;
        b.home = its;
        Vec3 told = h.absoluteVec(new Vec3(3.5, 3, 6.5));
        // However long it asks for.
        check(h, MarksTwoHerds.lead(m, a, h.absoluteVec(new Vec3(12.5, 3, 4.5)), 5000) && MarksTwoHerds.lead(m, b, h.absoluteVec(new Vec3(12.5, 3, 6.5)), 100), "it should lead them");
        h.runAfterDelay(20, () -> b.sent = told);
        h.runAfterDelay(300, () -> {
            check(h, at(h, a).x > 11.5 && MarksTwoHerds.led(a), "it should have gone there, and be led still");
            check(h, !MarksTwoHerds.led(b) && b.home != null && b.home.distanceTo(told) < 1.5, "one a player has sent somewhere should live there now");
        });
        h.runAfterDelay(610, () -> {
            check(h, !MarksTwoHerds.led(a) && home.equals(a.home), "in half a minute it should be over, and it should have its own home");
            h.succeed();
        });
    }

    private static void costs(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        int[] looks = new int[1], asks = new int[1];
        h.onEachTick(() -> {
            if (h.getTick() > 200) return;
            if (MarksTwoLooking.round(m)) looks[0]++;
            if (MarksTwoLooking.asks(m)) asks[0]++;
        });
        h.runAfterDelay(210, () -> {
            check(h, looks[0] >= 2 && looks[0] <= 3 && asks[0] >= 6 && asks[0] <= 9, "it should look once and ask three times in five seconds, and in ten it did " + looks[0] + " and " + asks[0]);
            h.succeed();
        });
    }

    private static void nothing(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        h.setBlock(new BlockPos(3, 3, 2), Blocks.SHORT_GRASS);
        h.setBlock(new BlockPos(13, 3, 2), Blocks.REDSTONE_LAMP);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < 5; i++) all.add(put(h, 3.5 + 2.5 * i, 4.5, List.of(WOOL, COPPER, WOOD, STONE, HAY).get(i)));
        owned(all.toArray(new Makeshift[0]));
        for (int i = 0; i < 5; i++) Stamps.mark(all.get(i), OURS[i]);
        Map<BlockPos, BlockState> was = new HashMap<>();
        h.runAfterDelay(1, () -> {
            for (int x = 0; x < 18; x++) for (int y = 0; y < 8; y++) for (int z = 0; z < 9; z++) {
                BlockPos p = h.absolutePos(new BlockPos(x, y, z));
                was.put(p, h.getLevel().getBlockState(p));
            }
        });
        for (int i = 0; i < 5; i++) {
            Makeshift m = all.get(i);
            h.runAfterDelay(5 + i * 230, () -> m.notes.put(MarksTwoWant.NOW, true));
        }
        h.runAfterDelay(1180, () -> {
            // Grass goes to dirt, or comes back, by itself.
            was.forEach((p, b) -> check(h, h.getLevel().getBlockState(p) == b || b.is(Blocks.GRASS_BLOCK) && h.getLevel().getBlockState(p).is(Blocks.DIRT), b + " should be as it was, and is " + h.getLevel().getBlockState(p)));
            for (Makeshift m : all) check(h, !m.isNoGravity() || !m.onGround(), "nobody should be left weightless");
            h.succeed();
        });
    }

    // ---- How they look, and staging them ----

    private static void poses(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (Block of : new Block[] {WOOL, COPPER}) {
            Makeshift m = put(h, of == WOOL ? 4.5 : 8.5, 4.5, of);
            MarksTwoActs.LENGTHS.forEach((act, ticks) -> {
                for (float t = 0; t < Math.max(ticks, 80); t += 0.5f) {
                    Body b = posed(m, act, t);
                    for (int i = 0; i < 3; i++) check(h, b.tall[i] > 0.3 && b.tall[i] < 1.6 && Float.isFinite(b.tall[i] + b.wide[i] + b.up + b.lean + b.tip), act + " should keep its shape at " + t);
                }
                // Into the ground is where the next one goes on from.
                if (ticks == 0 || act == MarksTwoActs.PLANTS) return;
                Body end = posed(m, act, ticks);
                check(h, Math.abs(end.turn % 360) < 0.1 && Math.abs(end.tip) < 0.6 && Math.abs(end.up) < 0.3 && Math.abs(end.lean) < 0.6 && end.sprout < 0.05 && end.mittOut[0] < 0.1 && Math.abs(end.stub - Body.STUB) < 0.1,
                        act + " should end as it began: turn " + end.turn + ", tip " + end.tip + ", up " + end.up + ", lean " + end.lean + ", mitts " + end.mittOut[0] + ", stub " + end.stub);
            });
            Body down = posed(m, MarksTwoActs.PLANTS, MarksTwoActs.LENGTHS.get(MarksTwoActs.PLANTS)), in = posed(m, MarksTwoActs.PLANTED, 0), out = posed(m, MarksTwoActs.OUT, 0);
            check(h, Math.abs(down.up - in.up) < 0.6 && Math.abs(in.up - out.up) < 0.6, "it should go on from where it was: " + down.up + ", " + in.up + ", " + out.up);
        }
        h.succeed();
    }

    private static void commands(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 9.5, 4.5, WOOD);
        owned(m, other);
        quiet(m);
        quiet(other);
        var server = h.getLevel().getServer();
        Consumer<String> run = c -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(h.getLevel()).withPosition(m.position()).withSuppressedOutput(), "darktorch garden_makeshift marktwo " + c);
        Stamps.mark(m, Mark.LAUREL);
        h.runAfterDelay(5, () -> run.accept("well point"));
        boolean[] did = new boolean[3];
        h.onEachTick(() -> {
            did[0] |= m.act() == MarksTwoActs.CHEERS;
            did[1] |= m.act() == MarksTwoActs.POPS;
        });
        h.runAfterDelay(150, () -> {
            check(h, did[0], "told somebody has won a point, it should cheer");
            m.act(0);
            other.discard();
            Stamps.mark(m, Mark.PUFF);
            run.accept("now");
        });
        h.runAfterDelay(200, () -> {
            check(h, did[1], "told to, it should puff");
            run.accept("act tired");
            check(h, m.act() == MarksTwoActs.TIRED, "and do whatever it is told");
            h.succeed();
        });
    }

    // ---- Among the rest of its life ----

    /** As the marks before them: its own moves come round, and what it has learned. */
    private static void often(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 9.5, 4.5, COPPER);
        owns(h, p, m, other);
        looksAway(p, m);
        // It would come to play, and the point of this is that nobody asks.
        Learning.learn(m, Move.STOMP);
        Stamps.mark(m, mark);
        List<Move> all = List.of(Move.HOP, Move.of(mark), Move.STOMP);
        long[] last = new long[3];
        int[] most = new int[3];
        int[] wanted = new int[1], habits = new int[1];
        List<String> did = new ArrayList<>();
        int[] was = {-1};
        h.onEachTick(() -> {
            if (m.act() != was[0]) {
                did.add(h.getTick() + ":" + (was[0] = m.act()));
                if (MarksTwoActs.LENGTHS.containsKey(m.act())) wanted[0]++;
                if (m.act() >= PlayActs.HABIT && m.act() < PlayActs.GREET) habits[0]++;
            }
            for (int i = 0; i < 3; i++) if (m.act() == all.get(i).act && m.into(0) == 0) {
                most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
                last[i] = h.getTick();
            }
        });
        h.runAfterDelay(2180, () -> {
            for (int i = 0; i < 3; i++) most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
            org.slf4j.LoggerFactory.getLogger("makeshift").info("Marked {}, it left at most {} ticks between its {}, did {} things its mark wants and {} of its habit", mark, Arrays.toString(most), all, wanted[0], habits[0]);
            check(h, most[0] <= 760 && most[1] <= 760, "its own moves should come round, and took " + Arrays.toString(most) + ": " + did);
            check(h, most[2] < 1700, "it should find room for what it has learned too: " + did);
            check(h, wanted[0] > 0 && habits[0] > 0, "and for its mark and its habit: " + did);
            leaves(h, p);
            h.succeed();
        });
    }

    /** Whatever its mark has it doing, its owner going to bed, crouching over it, or asking for a game comes first. */
    private static void givesWay(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 8.5, 4.5, WOOD);
        owns(h, p, m, other);
        Stamps.mark(m, mark);
        looksAway(p, m);
        h.runAfterDelay(90, () -> m.notes.put(MarksTwoWant.NOW, true));
        h.runAfterDelay(150, () -> {
            p.setPose(Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(290, () -> {
            check(h, m.act() == LifeActs.SLEEP && m.getPose() == Pose.STANDING && !m.isNoGravity(), "it should sleep when its owner does, and is doing " + m.act());
            check(h, other.act() == LifeActs.SLEEP && !MarksTwoHerds.led(other), "and so should whoever it had round it, and that one is doing " + other.act());
            p.clearSleepingPos();
            p.setPose(Pose.STANDING);
        });
        h.runAfterDelay(380, () -> m.notes.put(MarksTwoWant.NOW, true));
        h.runAfterDelay(450, () -> {
            check(h, m.act() != LifeActs.SLEEP, "it should be up again");
            p.setShiftKeyDown(true);
        });
        // Whatever it was doing it may have moved a little since.
        for (int i = 451; i < 500; i++) h.runAfterDelay(i, () -> {
            Vec3 by = m.position().add(0, 0, 1.6);
            p.snapTo(by.x, at0(h), by.z, 180, 40);
            p.lookAt(EntityAnchorArgument.Anchor.EYES, m.position().add(0, 0.3, 0));
        });
        h.runAfterDelay(500, () -> {
            check(h, m.act() == LifeActs.ASK, "it should have its mitts up to be lifted, and is doing " + m.act());
            p.setShiftKeyDown(false);
            looksAway(p, m);
        });
        h.runAfterDelay(560, () -> m.notes.put("heads.now", p.getUUID()));
        boolean[] played = new boolean[1];
        h.onEachTick(() -> played[0] |= m.headOut());
        h.succeedWhen(() -> {
            check(h, h.getTick() > 560 && played[0], "it should play when it's asked to, and is doing " + m.act());
            leaves(h, p);
        });
    }

    private static double at0(GameTestHelper h) {
        return h.absoluteVec(new Vec3(0, 3, 0)).y;
    }
}
