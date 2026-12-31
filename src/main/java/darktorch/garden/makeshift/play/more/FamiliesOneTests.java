package darktorch.garden.makeshift.play.more;

import static darktorch.garden.makeshift.play.PlayTests.along;
import static darktorch.garden.makeshift.play.PlayTests.at;
import static darktorch.garden.makeshift.play.PlayTests.check;
import static darktorch.garden.makeshift.play.PlayTests.dark;
import static darktorch.garden.makeshift.play.PlayTests.owned;
import static darktorch.garden.makeshift.play.PlayTests.player;
import static darktorch.garden.makeshift.play.PlayTests.roof;
import static darktorch.garden.makeshift.play.PlayTests.yard;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.AbyssWeather;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.Stride;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.client.pose.WalkPoses;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.PlayTests;
import darktorch.garden.makeshift.play.client.MovePoses;
import darktorch.garden.makeshift.play.client.PlayPose;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That bodies of slime, glass, loose, ash, star and night walk, and answer a hand and a knock, each in its own way, and that no knock goes on for ever between any of them. */
final class FamiliesOneTests {
    private FamiliesOneTests() {}

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "slime_walks_and_no_fall_knocks_it", 700, FamiliesOneTests::slimeWalks);
        add(event, "glass_goes_round_a_drop", 900, FamiliesOneTests::glassWalks);
        add(event, "glass_stops_at_a_drop_with_no_way_round", 300, FamiliesOneTests::glassStops);
        add(event, "loose_gathers_itself_before_a_step", 700, FamiliesOneTests::looseWalks);
        add(event, "loose_is_slow_under_water", 700, FamiliesOneTests::looseWades);
        add(event, "ash_leaves_prints_for_ten_seconds", 700, FamiliesOneTests::ashWalks);
        add(event, "an_idle_one_steps_along_the_prints", 700, FamiliesOneTests::follows);
        add(event, "star_crosses_a_gap_under_the_sky", 600, FamiliesOneTests::starCrosses);
        add(event, "star_under_a_roof_does_not", 400, FamiliesOneTests::starRoofed);
        add(event, "star_comes_down_slowly", 300, FamiliesOneTests::starComesDown);
        add(event, "night_walks_and_stands_still_in_the_rain", 900, FamiliesOneTests::nightWalks);
        add(event, "slime_catches_a_makeshift", 160, FamiliesOneTests::slimeCatches);
        add(event, "glass_bends_a_knock_and_a_pat_turns_its_head", 260, FamiliesOneTests::glassBends);
        add(event, "loose_soaks_a_knock_and_is_slid_over", 260, FamiliesOneTests::looseSoaks);
        add(event, "ash_spreads_a_knock_once", 200, FamiliesOneTests::ashSpreads);
        add(event, "star_drifts_far_and_slowly_over_a_gap", 400, FamiliesOneTests::starDrifts);
        add(event, "star_passes_on_what_is_left", 300, FamiliesOneTests::starPasses);
        add(event, "night_saves_knocks_until_a_pat", 400, FamiliesOneTests::nightSaves);
        add(event, "night_keeps_what_a_knock_has_been_through", 200, FamiliesOneTests::nightKeepsFlags);
        add(event, "what_a_knock_has_been_through_goes_with_it", 200, FamiliesOneTests::flagsGoOn);
        add(event, "one_push_among_six_always_ends", 20 * 660, FamiliesOneTests::mixes);
        add(event, "no_cycle_plays_too_fast", 40, FamiliesOneTests::stride);
        add(event, "all_six_have_stilts", 900, FamiliesOneTests::stilts);
        add(event, "poses_begin_and_end_as_it_stands", 40, FamiliesOneTests::poses);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_famone_" + name;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id(id));
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("garden_makeshift_yard"), ticks, 0, true, Rotation.NONE, false, 1, 1, true, 8), id, body));
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The makeshifts' game tests are registered in code");
        });
        private final String name;
        private final Consumer<GameTestHelper> body;

        Instance(TestData<Holder<TestEnvironmentDefinition<?>>> data, String name, Consumer<GameTestHelper> body) {
            super(data);
            this.name = name;
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal(name);
        }
    }

    // ---- What they are made of ----

    private static final Block SLIME = Blocks.SLIME_BLOCK, GLASS = Blocks.GLASS, SAND = Blocks.SAND;

    private static Block ours(String id) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id));
    }

    private static Block ash() {
        return ours("packed_ash");
    }

    private static Block star() {
        return ours("star_dust");
    }

    private static Block night() {
        return ours("nightstone");
    }

    private static List<Block> six() {
        return List.of(SLIME, GLASS, SAND, ash(), star(), night());
    }

    /** One that hums now and then, which doesn't stop its walk as other habits do. */
    private static Makeshift put(GameTestHelper h, double x, double y, double z, Block feet, Block belly, Block head) {
        Makeshift m = PlayTests.put(h, x, y, z, feet, belly, head);
        m.born(0, Habits.HUMS);
        return m;
    }

    private static Makeshift put(GameTestHelper h, double x, double z, Block of) {
        return put(h, x, 3, z, of, of, of);
    }

    private static Makeshift belly(GameTestHelper h, double x, double z, Block belly) {
        return put(h, x, 3, z, PlayTests.WOOD, belly, PlayTests.WOOD);
    }

    private static boolean struck(Makeshift m) {
        return m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON;
    }

    private static Vec3 spot(GameTestHelper h, double x, double y, double z) {
        return h.absoluteVec(new Vec3(x, y, z));
    }

    private static void block(GameTestHelper h, int x, int y, int z, Block b) {
        h.setBlock(new BlockPos(x, y, z), b);
    }

    // ---- Walks ----

    private static void slimeWalks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 7.2, 4.5, SLIME, PlayTests.WOOD, PlayTests.WOOD), wood = put(h, 3.5, 7.2, 1.5, PlayTests.WOOD, PlayTests.WOOD, PlayTests.WOOD);
        boolean[] other = new boolean[1];
        h.onEachTick(() -> {
            check(h, !struck(m), "a fall should be nothing to slime feet");
            other[0] |= struck(wood);
        });
        h.runAfterDelay(30, () -> {
            check(h, other[0] && m.onGround(), "the same fall should be a knock to wood");
            m.sent = spot(h, 11.5, 3, 4.5);
        });
        h.succeedWhen(() -> check(h, at(h, m).x > 10.7, "slime feet should get there, and are at " + at(h, m)));
    }

    /** A ledge three high. Straight on is over the edge; at one end there are steps down. */
    private static void ledge(GameTestHelper h, boolean steps) {
        yard(h, Blocks.STONE);
        for (int x = 1; x < 8; x++) for (int z = 1; z < 8; z++) for (int y = 3; y < 6; y++) block(h, x, y, z, Blocks.STONE);
        for (int x = 1; x < 17; x++) for (int y = 6; y < 8; y++) for (int z : new int[] {0, 8}) block(h, x, y, z, Blocks.GLASS);
        if (steps) for (int k = 0; k < 2; k++) for (int y = 3; y < 5 - k; y++) block(h, 8 + k, y, 1, Blocks.STONE);
    }

    private static void glassWalks(GameTestHelper h) {
        ledge(h, true);
        Makeshift m = put(h, 4.5, 6, 6.5, GLASS, GLASS, GLASS);
        h.runAfterDelay(5, () -> m.sent = spot(h, 12.5, 3, 6.5));
        double[] fell = {6, 0};
        h.onEachTick(() -> {
            double y = at(h, m).y;
            if (m.onGround()) {
                fell[1] = Math.max(fell[1], fell[0] - y);
                fell[0] = y;
            }
        });
        h.succeedWhen(() -> {
            check(h, fell[1] < 1.6, "glass shouldn't go over a drop of two, and it went down " + fell[1]);
            check(h, at(h, m).x > 11.7 && at(h, m).y < 3.1, "glass feet should have gone round by the steps, and are at " + at(h, m));
        });
    }

    private static void glassStops(GameTestHelper h) {
        ledge(h, false);
        Makeshift m = put(h, 4.5, 6, 4.5, GLASS, GLASS, GLASS), wood = put(h, 4.5, 6, 2.5, PlayTests.WOOD, PlayTests.WOOD, PlayTests.WOOD);
        h.runAfterDelay(5, () -> {
            m.sent = spot(h, 12.5, 3, 4.5);
            wood.sent = spot(h, 12.5, 3, 2.5);
        });
        h.runAfterDelay(200, () -> {
            check(h, at(h, m).y > 5.9 && at(h, m).x > 5.5, "glass should stop at the edge, and is at " + at(h, m));
            check(h, at(h, wood).y < 3.1, "wood should have gone over, and is at " + at(h, wood));
            // Pushed, it goes over like anyone.
            Knocked.knock(m, along(h), 12, null);
            GlassHead.patted(m);
            m.snapTo(spot(h, 8.4, 6, 4.5));
        });
        h.runAfterDelay(280, () -> {
            check(h, at(h, m).y < 3.1, "over the edge it should fall, and is at " + at(h, m));
            h.succeed();
        });
    }

    private static void looseWalks(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int x = 7; x < 17; x++) for (int z = 1; z < 8; z++) block(h, x, 3, z, Blocks.STONE);
        Makeshift m = put(h, 4.5, 7.2, 4.5, SAND, PlayTests.WOOD, PlayTests.WOOD);
        h.onEachTick(() -> check(h, !struck(m), "a fall should be nothing to sand feet"));
        h.runAfterDelay(30, () -> m.sent = spot(h, 10.5, 4, 4.5));
        int[] waited = new int[2];
        h.onEachTick(() -> {
            Vec3 at = at(h, m);
            if (at.x > 6.6 && at.y < 3.05 && m.onGround()) waited[0]++;
            if (m.act() == FamiliesOne.GATHERS) waited[1]++;
        });
        h.succeedWhen(() -> {
            check(h, at(h, m).x > 9.7 && at(h, m).y > 3.99, "sand feet should get up a block, and are at " + at(h, m));
            check(h, waited[0] >= 20 && waited[0] < 60 && waited[1] > 10, "it should have taken a cycle longer over it, and took " + waited[0] + " ticks, " + waited[1] + " of them gathering itself");
        });
    }

    /** The same six blocks, dry and at the bottom of a pond. */
    private static void looseWades(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int x = 1; x < 17; x++) for (int z = 1; z < 4; z++) for (int y = 3; y < 5; y++) block(h, x, y, z, Blocks.WATER);
        for (int x = 1; x < 17; x++) for (int y = 3; y < 6; y++) block(h, x, y, 4, Blocks.GLASS);
        Makeshift dry = put(h, 3.5, 6.5, SAND), wet = put(h, 3.5, 2.5, SAND);
        h.runAfterDelay(5, () -> {
            dry.sent = spot(h, 13.5, 3, 6.5);
            wet.sent = spot(h, 13.5, 3, 2.5);
        });
        // When each passed the first mark, and the second. Neither sets off quite when it is told.
        long[][] passed = new long[2][2];
        double[] marks = {5.5, 9.5};
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) for (int k = 0; k < 2; k++) if (passed[i][k] == 0 && at(h, i == 0 ? dry : wet).x > marks[k]) passed[i][k] = h.getTick();
            check(h, at(h, wet).y < 3.1, "sand should walk along the bottom");
        });
        h.succeedWhen(() -> {
            check(h, passed[0][1] > 0 && passed[1][1] > 0, "both should get there, and are at " + at(h, dry) + " and " + at(h, wet));
            double times = (passed[1][1] - passed[1][0]) / (double) (passed[0][1] - passed[0][0]);
            check(h, times > 1.7 && times < 2.4, "sand should take twice as long at the bottom, and took " + times + " times as long");
        });
    }

    private static void ashWalks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 4.5, ash());
        h.runAfterDelay(5, () -> m.sent = spot(h, 10.5, 3, 4.5));
        int[] most = new int[1];
        long[] there = new long[1];
        h.onEachTick(() -> {
            most[0] = Math.max(most[0], AshPrints.left(m).size());
            if (there[0] == 0 && at(h, m).x > 9.7 && m.sent == null) there[0] = h.getTick();
            if (there[0] > 0 && h.getTick() == there[0] + 100) check(h, !AshPrints.left(m).isEmpty(), "its prints should still be there after five seconds");
        });
        h.succeedWhen(() -> {
            check(h, there[0] > 0, "ash feet should get there, and are at " + at(h, m));
            check(h, most[0] >= 5 && most[0] <= 8, "it should have left a print for each step, and left " + most[0]);
            check(h, h.getTick() > there[0] + AshPrints.LASTS && AshPrints.left(m).isEmpty(), "they should be gone after ten seconds");
        });
    }

    private static void follows(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift made = put(h, 14.5, 2.5, ash()), idle = put(h, 3.5, 5.5, PlayTests.HAY), told = put(h, 3.5, 3.5, PlayTests.HAY);
        // The one told to stay does. The other has nobody to be with and nowhere to be.
        idle.home = idle.position();
        h.runAfterDelay(20, () -> {
            idle.stays = false;
            for (int i = 0; i < 3; i++) AshPrints.leave(made, spot(h, 4.5 + i, 3, 4.5), -90);
        });
        // The rest come as they would from one walking on ahead.
        for (int i = 3; i < 8; i++) {
            int k = i;
            h.runAfterDelay(20 + (i - 2) * 12, () -> AshPrints.leave(made, spot(h, 4.5 + k, 3, 4.5 + (k > 3 ? 1 : 0)), -90));
        }
        boolean[] on = new boolean[8];
        h.onEachTick(() -> {
            if (!AshFollows.follows(idle)) return;
            for (int i = 0; i < 8; i++) on[i] |= at(h, idle).subtract(new Vec3(4.5 + i, 3, 4.5 + (i > 3 ? 1 : 0))).horizontalDistance() < 0.5;
        });
        h.succeedWhen(() -> {
            int trod = 0;
            for (boolean each : on) if (each) trod++;
            check(h, trod >= 5, "it should step along from print to print, and stepped on " + Arrays.toString(on));
            check(h, at(h, told).subtract(new Vec3(3.5, 3, 3.5)).horizontalDistance() < 0.3, "one that was told to stay should stay");
        });
    }

    private static void gap(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int z = 1; z < 8; z++) for (int y = 0; y < 3; y++) block(h, 7, y, z, y == 0 ? Blocks.STONE : Blocks.AIR);
    }

    private static void starCrosses(GameTestHelper h) {
        gap(h);
        Makeshift m = put(h, 4.5, 4.5, star());
        h.runAfterDelay(40, () -> {
            check(h, FamiliesOne.underTheSky(m), "there should be nothing over it");
            m.sent = spot(h, 11.5, 3, 4.5);
        });
        h.onEachTick(() -> check(h, at(h, m).y > 2.9, "it shouldn't go down in the gap: " + at(h, m)));
        h.succeedWhen(() -> check(h, at(h, m).x > 10.7, "star should get over a gap one block wide, and is at " + at(h, m)));
    }

    private static void starRoofed(GameTestHelper h) {
        gap(h);
        roof(h);
        Makeshift m = put(h, 4.5, 4.5, star());
        h.runAfterDelay(60, () -> {
            check(h, !FamiliesOne.underTheSky(m), "it should be under a roof");
            m.sent = spot(h, 11.5, 3, 4.5);
        });
        h.onEachTick(() -> check(h, !(at(h, m).x > 7.35 && at(h, m).x < 7.65 && at(h, m).y > 2.9), "it shouldn't be carried over the gap"));
        h.runAfterDelay(380, () -> {
            check(h, at(h, m).x > 5 && at(h, m).x < 8, "it should have gone as far as the gap, and is at " + at(h, m));
            h.succeed();
        });
    }

    private static void starComesDown(GameTestHelper h) {
        yard(h, Blocks.STONE);
        Makeshift m = put(h, 6.5, 7.2, 4.5, star(), star(), star()), wood = put(h, 9.5, 7.2, 4.5, PlayTests.WOOD, PlayTests.WOOD, PlayTests.WOOD);
        double[] was = {9, 0, 0};
        h.onEachTick(() -> {
            double y = at(h, m).y;
            if (h.getTick() > 4) was[1] = Math.max(was[1], was[0] - y);
            was[0] = y;
            check(h, !struck(m), "coming down like that shouldn't be a knock");
            if (was[2] == 0 && wood.onGround()) was[2] = h.getTick();
        });
        h.succeedWhen(() -> {
            check(h, m.onGround() && y(h, m) < 3.01, "it should be down, and is at " + at(h, m));
            check(h, was[1] <= 0.085 && h.getTick() > was[2] + 25, "it should come down no faster than 0.08 a tick, and came at " + was[1]);
        });
    }

    private static double y(GameTestHelper h, Makeshift m) {
        return at(h, m).y;
    }

    private static void nightWalks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 3.5, 4.5, night());
        check(h, FamiliesOneSky.wets(AbyssWeather.Rain.DRIZZLE) && FamiliesOneSky.wets(AbyssWeather.Rain.DOWNPOUR) && !FamiliesOneSky.wets(AbyssWeather.Rain.OIL), "rain should count in the Abyss, and oil shouldn't");
        boolean[] cloud = new boolean[1];
        h.onEachTick(() -> {
            if (cloud[0]) FamiliesOne.underCloud(m);
        });
        h.runAfterDelay(5, () -> m.sent = spot(h, 12.5, 3, 4.5));
        Vec3[] stood = new Vec3[2];
        h.runAfterDelay(65, () -> {
            check(h, at(h, m).x > 4.5, "it should be on its way, and is at " + at(h, m));
            cloud[0] = true;
        });
        h.runAfterDelay(75, () -> {
            stood[0] = m.position();
            stood[1] = at(h, m);
        });
        h.runAfterDelay(300, () -> {
            check(h, m.position().distanceTo(stood[0]) < 0.02 && FamiliesOne.rainedOn(m), "under a cloud it should stand quite still, and it went " + m.position().subtract(stood[0]));
            check(h, m.act() == FamiliesOne.STANDS_IN_RAIN, "and look up, and it is doing " + m.act());
            cloud[0] = false;
        });
        h.runAfterDelay(370, () -> {
            check(h, !FamiliesOne.rainedOn(m) && m.act() != FamiliesOne.STANDS_IN_RAIN && at(h, m).x > stood[1].x + 0.3, "with the cloud gone it should go on where it was going");
        });
        h.runAfterDelay(375, () -> h.succeedWhen(() -> check(h, at(h, m).x > 11.7, "night feet should get there, and are at " + at(h, m))));
    }

    // ---- Knocks ----

    private static void slimeCatches(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift slime = belly(h, 6.5, 4.5, SLIME), runs = belly(h, 4, 4.5, PlayTests.ICE), behind = belly(h, 7.6, 4.5, PlayTests.WOOD), nudged = belly(h, 12.5, 4.5, SLIME);
        Player p = player(h, 11.5, 4.5, GameType.SURVIVAL);
        long[] held = new long[2];
        Vec3[] when = new Vec3[1];
        h.onEachTick(() -> {
            if (SlimeCatch.stuck(runs)) {
                if (held[0] == 0) when[0] = runs.position();
                held[0]++;
                check(h, runs.position().distanceTo(when[0]) < 0.35, "it should be held where it struck");
            }
            check(h, !struck(behind), "nothing should be passed on");
        });
        h.runAfterDelay(4, () -> {
            Knocked.knock(runs, along(h), 9, null);
            Knocked.knock(nudged, along(h), 2, p);
        });
        h.runAfterDelay(120, () -> {
            check(h, Math.abs(held[0] - SlimeCatch.HOLDS) <= 2, "it should be held for a second, and was for " + held[0]);
            check(h, at(h, slime).subtract(new Vec3(6.5, 3, 4.5)).horizontalDistance() < 0.05, "slime shouldn't move, and is at " + at(h, slime));
            double clear = runs.distanceTo(slime);
            check(h, clear > 1.4 && clear < 2.6 && runs.onGround(), "it should have hopped a block clear, and is " + clear + " away");
            check(h, at(h, nudged).subtract(new Vec3(12.5, 3, 4.5)).horizontalDistance() < 0.05 && p.position().distanceTo(spot(h, 11.5, 3, 4.5)) < 0.01, "a player's hand shouldn't move it, or stick");
            h.succeed();
        });
    }

    /** It faces low x, with its left at high z or low, however the yard is turned. */
    private static void glassBends(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift left = belly(h, 4.5, 4.5, GLASS), right = belly(h, 12.5, 4.5, GLASS);
        Player p = player(h, 12.5, 2.5, GameType.SURVIVAL);
        Vec3[] side = new Vec3[2];
        h.runAfterDelay(4, () -> {
            check(h, !FamiliesOneSent.right(left) && !FamiliesOneSent.right(right), "a glass head should rest to its left to begin with");
            Knocked.pat(right, p);
        });
        h.runAfterDelay(10, () -> check(h, !FamiliesOneSent.right(right) && right.act() == PlayActs.PAT, "its head should ring before it turns"));
        h.runAfterDelay(40, () -> {
            check(h, FamiliesOneSent.right(right), "a pat should turn its head to its right");
            // The hand turned it round. Both face the same way again.
            Knocked.turn(right, along(h));
            for (Makeshift m : List.of(left, right)) {
                Knocked.knock(m, along(h), 6, null);
                side[m == left ? 0 : 1] = Vec3.directionFromRotation(0, m.yBodyRot + (m == left ? -90 : 90));
            }
        });
        h.runAfterDelay(150, () -> {
            Vec3 a = left.position().subtract(spot(h, 4.5, 3, 4.5)), b = right.position().subtract(spot(h, 12.5, 3, 4.5));
            check(h, Math.abs(side[0].dot(along(h))) < 0.01 && a.dot(side[0]) > 1.5 && Math.abs(a.dot(along(h))) < 0.05, "it should go off square to its left, and went " + a);
            check(h, b.dot(side[1]) > 1.5 && a.dot(b) < 0, "with its head the other way it should go the other way, and went " + b);
            Knocked.pat(right, p);
        });
        h.runAfterDelay(200, () -> {
            check(h, !FamiliesOneSent.right(right), "another pat should turn it back");
            h.succeed();
        });
    }

    private static void looseSoaks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift sand = belly(h, 6.5, 4.5, SAND), first = belly(h, 5.7, 4.5, PlayTests.WOOD), slides = belly(h, 2.5, 4.5, PlayTests.ICE), behind = belly(h, 9.3, 4.5, PlayTests.WOOD);
        double[] high = new double[1];
        h.runAfterDelay(4, () -> Knocked.knock(sand, along(h), 7, first));
        h.runAfterDelay(6, () -> check(h, struck(sand) && !struck(behind) && !Knocked.sliding(first), "the knock should have gone nowhere"));
        h.runAfterDelay(8, () -> {
            check(h, LooseSlump.lies(sand), "it should have slumped");
            first.discard();
            Knocked.knock(slides, along(h), 11, null);
        });
        h.onEachTick(() -> {
            if (Math.abs(at(h, slides).x - 6.5) < 0.5) high[0] = Math.max(high[0], at(h, slides).y);
        });
        boolean[] on = new boolean[1];
        h.onEachTick(() -> on[0] |= struck(behind));
        h.runAfterDelay(120, () -> {
            check(h, at(h, sand).subtract(new Vec3(6.5, 3, 4.5)).horizontalDistance() < 0.05 && !LooseSlump.lies(sand) && sand.act() != FamiliesOne.SLID_OVER, "sand should be up again where it was");
            check(h, high[0] > 3.7, "one sliding into it while it lay there should have gone over it, and got " + high[0] + " up");
            check(h, at(h, slides).x > 7.2 && on[0] && at(h, behind).x > 9.5, "and gone on with its knock, and is at " + at(h, slides) + " with the next at " + at(h, behind));
            // Up on its feet it stops one again.
            slides.snapTo(spot(h, 3.5, 3, 4.5));
            Knocked.knock(slides, along(h), 11, null);
        });
        h.runAfterDelay(200, () -> {
            check(h, at(h, slides).x < 6.4, "up on its feet it should stop whoever runs into it, and that is at " + at(h, slides));
            h.succeed();
        });
    }

    private static void ashSpreads(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift ash = belly(h, 6.5, 4.5, ash()), hitter = belly(h, 5.6, 4.5, PlayTests.WOOD), ahead = belly(h, 7.6, 4.5, PlayTests.WOOD), other = belly(h, 6.5, 6.1, ash()), beyond = belly(h, 6.5, 7.3, PlayTests.WOOD), far = belly(h, 11.5, 4.5, PlayTests.WOOD);
        owned(ash, ahead);
        int[] hit = new int[1], again = new int[1];
        h.onEachTick(() -> {
            if (struck(ash) && ash.into(0) <= 1) hit[0]++;
            if (struck(other) && other.into(0) <= 1) again[0]++;
        });
        h.runAfterDelay(4, () -> Knocked.knock(ash, along(h), 8, hitter));
        h.runAfterDelay(5, () -> check(h, (FamiliesOneFlags.on(ahead) & FamiliesOneFlags.SPREAD) != 0 && FamiliesOneFlags.on(far) == 0, "what is spread should say so"));
        h.runAfterDelay(120, () -> {
            check(h, at(h, ash).subtract(new Vec3(6.5, 3, 4.5)).horizontalDistance() < 0.05, "ash shouldn't move, and is at " + at(h, ash));
            check(h, at(h, ahead).x > 7.7 && at(h, hitter).x < 5.5, "whoever is near should get a little of it, outward: " + at(h, ahead) + " and " + at(h, hitter));
            check(h, at(h, beyond).subtract(new Vec3(6.5, 3, 7.3)).horizontalDistance() < 0.05 && !struck(far) && at(h, far).x < 11.6, "nobody further off should");
            check(h, hit[0] >= 1 && hit[0] <= 2 && again[0] >= 1 && again[0] <= 2, "two of ash shouldn't pass it to and fro: " + hit[0] + " and " + again[0]);
            check(h, Records.of(ash).friends.containsKey(Records.of(ahead).id), "a knock is something shared");
            for (Makeshift m : List.of(ash, ahead, other, hitter)) check(h, FamiliesOneFlags.on(m) == 0, "once it is over nothing of it should be left on them");
            h.succeed();
        });
    }

    /** Beside wood given twice as much, which carries half. */
    private static void starDrifts(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift star = belly(h, 2.5, 2.5, star()), wood = belly(h, 2.5, 6.5, PlayTests.WOOD), over = belly(h, 9.9, 4.5, star());
        for (int y = 1; y < 3; y++) block(h, 11, y, 4, Blocks.AIR);
        long[] stops = new long[2];
        h.runAfterDelay(4, () -> {
            Knocked.knock(star, along(h), 6, null);
            Knocked.knock(wood, along(h), 12, null);
            Knocked.knock(over, along(h), 9, null);
        });
        h.onEachTick(() -> {
            if (Knocked.sliding(star)) stops[0] = h.getTick();
            if (Knocked.sliding(wood)) stops[1] = h.getTick();
            check(h, at(h, over).y > 2.9, "it should be carried over a gap one block wide, and is at " + at(h, over));
            if (h.getTick() > 6 && Knocked.sliding(star)) check(h, star.getDeltaMovement().horizontalDistance() < 0.17, "it should go at a third of the speed");
        });
        h.runAfterDelay(300, () -> {
            double a = at(h, star).x - 2.5, b = at(h, wood).x - 2.5, slow = stops[0] - 4, quick = stops[1] - 4;
            check(h, a > b * 0.75 && a < b * 1.35, "it should go as far as another would, and went " + a + " against " + b);
            check(h, slow > quick * 2.4 && slow < quick * 3.8, "it should take three times as long, and took " + slow + " against " + quick);
            check(h, Math.abs(at(h, star).z - 2.5) < 0.05, "it should go straight");
            check(h, at(h, over).x > 11.9, "it should be over the gap, and is at " + at(h, over));
            h.succeed();
        });
    }

    private static void starPasses(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift star = belly(h, 4.5, 2.5, star()), next = belly(h, 6, 2.5, PlayTests.WOOD), back = belly(h, 4.5, 6.5, star()), wool = belly(h, 6, 6.5, PlayTests.WOOL);
        h.runAfterDelay(4, () -> {
            Knocked.knock(star, along(h), 8, null);
            Knocked.knock(back, along(h), 8, null);
        });
        boolean[] on = new boolean[1];
        h.onEachTick(() -> on[0] |= struck(next));
        h.runAfterDelay(160, () -> {
            check(h, on[0] && at(h, next).x > 6.2 && at(h, star).x < at(h, next).x - 0.4, "it should knock on what it meets, and that is at " + at(h, next));
            check(h, at(h, back).x < 5.2 && Math.abs(at(h, wool).x - 6) < 0.05, "wool should throw it back, and it is at " + at(h, back));
            check(h, !Knocked.sliding(star) && !Knocked.sliding(back) && !StarDrift.drifts(star) && !StarDrift.drifts(back), "both should be done");
            h.succeed();
        });
    }

    private static void nightSaves(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = belly(h, 6.5, 4.5, night()), next = belly(h, 7.6, 4.5, PlayTests.WOOD);
        Player p = player(h, 6.5, 2.5, GameType.SURVIVAL);
        float[] want = {5, 10, 12, 12};
        for (int i = 0; i < 4; i++) {
            int k = i;
            h.runAfterDelay(4 + i * 12, () -> {
                Knocked.knock(m, along(h), 5, null);
                check(h, FamiliesOne.stored(m) == want[k] && FamiliesOneSent.risen(m) == Math.min(3, k + 1), "after " + (k + 1) + " it should hold " + want[k] + " with its head up, and holds " + FamiliesOne.stored(m) + " and is up " + FamiliesOneSent.risen(m));
            });
        }
        h.runAfterDelay(90, () -> {
            check(h, at(h, m).subtract(new Vec3(6.5, 3, 4.5)).horizontalDistance() < 0.05 && at(h, next).x < 7.65 && !struck(next), "it shouldn't move, or pass anything on");
            // A shove looks like a pat, and isn't one.
            PlayActs.play(m, PlayActs.PAT);
        });
        h.runAfterDelay(125, () -> {
            check(h, FamiliesOne.stored(m) == 12, "a shove shouldn't let it go");
            Knocked.pat(m, p);
            check(h, m.act() == FamiliesOne.LETS_GO, "a pat should, and it is doing " + m.act());
        });
        h.runAfterDelay(200, () -> {
            check(h, FamiliesOne.stored(m) == 0 && FamiliesOneSent.risen(m) == 0, "it should have nothing left, and its head down");
            check(h, at(h, next).x > 8.6, "all of it should have gone the way it faced, and that one is at " + at(h, next));
            Knocked.pat(m, p);
            check(h, m.act() == PlayActs.PAT, "with nothing stored it only nods");
        });
        // Another's mitt is as good as a hand.
        h.runAfterDelay(240, () -> {
            Knocked.turn(m, along(h));
            Knocked.knock(m, along(h), 6, null);
        });
        h.runAfterDelay(290, () -> {
            next.snapTo(spot(h, 7.6, 3, 4.5));
            FamiliesOne.patted(m);
        });
        h.runAfterDelay(340, () -> {
            check(h, FamiliesOne.stored(m) == 0 && at(h, next).x > 7.9, "a pat from another should let it go too");
            m.wear(Makeshift.BELLY, PlayTests.WOOD.defaultBlockState());
            h.succeed();
        });
    }

    private static void nightKeepsFlags(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = belly(h, 6.5, 4.5, night()), by = belly(h, 5.6, 4.5, PlayTests.WOOD), ash = belly(h, 7.6, 4.5, ash()), near = belly(h, 8.7, 4.5, PlayTests.WOOD);
        h.runAfterDelay(4, () -> {
            FamiliesOneFlags.give(by, FamiliesOneFlags.SPREAD | FamiliesOneFlags.ANSWERED);
            Knocked.knock(m, along(h), 8, by);
            check(h, NightStore.flags(m) == (FamiliesOneFlags.SPREAD | FamiliesOneFlags.ANSWERED), "it should keep what the knock had been through");
        });
        boolean[] on = new boolean[2];
        h.onEachTick(() -> {
            on[0] |= struck(ash);
            on[1] |= struck(near);
        });
        h.runAfterDelay(60, () -> FamiliesOne.patted(m));
        h.runAfterDelay(120, () -> {
            check(h, on[0] && !on[1], "let go, it should still be one that has been spread, so ash should only puff: " + Arrays.toString(on));
            h.succeed();
        });
    }

    /** Spread by ash onto ice, off that through dark and by the blocks of a split one, to more ash. */
    private static void flagsGoOn(GameTestHelper h) {
        yard(h, Blocks.PACKED_ICE);
        Block[] between = {PlayTests.ICE, dark(), PlayTests.STONE};
        double[] lanes = {1.5, 4.5, 7.5};
        List<Makeshift> first = new ArrayList<>(), last = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            first.add(belly(h, 3.5, lanes[i], PlayTests.ICE));
            belly(h, 5, lanes[i], between[i]);
            last.add(belly(h, 6.3, lanes[i], ash()));
        }
        boolean[] on = new boolean[3], flagged = new boolean[3];
        h.runAfterDelay(4, () -> {
            for (Makeshift m : first) {
                Knocked.knock(m, along(h), 10, null);
                FamiliesOneFlags.give(m, FamiliesOneFlags.SPREAD);
            }
        });
        h.onEachTick(() -> {
            for (int i = 0; i < 3; i++) if (struck(last.get(i))) {
                on[i] = true;
                // One that spread it would have it on itself.
                flagged[i] |= FamiliesOneFlags.on(last.get(i)) != 0;
            }
        });
        Vec3[] stood = {first.get(0).position(), first.get(1).position(), first.get(2).position()};
        h.runAfterDelay(120, () -> {
            check(h, on[0] && on[1] && on[2], "all three should have been reached: " + Arrays.toString(on));
            for (int i = 0; i < 3; i++) {
                check(h, first.get(i).position().distanceTo(stood[i]) > 0.3, "it should have slid");
                check(h, at(h, last.get(i)).subtract(new Vec3(6.3, 3, lanes[i])).horizontalDistance() < 0.05, "ash shouldn't move");
            }
            check(h, FamiliesOneFlags.on(first.getFirst()) == 0, "and none of it should be left");
            h.succeed();
        });
    }

    /** Twenty sixes picked with fixed seeds, old bellies and new, on grass and on ice by turns, one after another. */
    private static void mixes(GameTestHelper h) {
        List<Block> all = new ArrayList<>(List.of(PlayTests.WOOL, PlayTests.COPPER, PlayTests.STONE, PlayTests.HAY, PlayTests.WOOD, PlayTests.ICE, dark(), ours("gilt_marble")));
        all.addAll(six());
        Mix[] now = {new Mix(h, all, 0)};
        int[] passed = new int[1];
        List<String> took = new ArrayList<>();
        h.onEachTick(() -> {
            if (now[0] == null || !now[0].done(h)) return;
            if (now[0].reached) passed[0]++;
            took.add(now[0].made + "" + (now[0].last - now[0].began));
            now[0].six.forEach(Makeshift::discard);
            now[0] = took.size() < MIXES ? new Mix(h, all, took.size()) : null;
        });
        h.succeedWhen(() -> {
            check(h, now[0] == null, "still at number " + took.size());
            check(h, passed[0] >= MIXES / 2, "in half of them at least somebody else should have been reached, and it was " + passed[0]);
            DarkTorchMod.LOGGER.info("One push among six stopped after {}", took);
        });
    }

    private static final int MIXES = 20, ENDS = 600, QUIET = 45, SETTLES = 4;

    /** Six in a row, the first of them pushed at the rest. */
    private static final class Mix {
        final List<Makeshift> six = new ArrayList<>();
        final StringBuilder made = new StringBuilder();
        final long began;
        long last;
        boolean reached;

        Mix(GameTestHelper h, List<Block> all, int which) {
            yard(h, which % 2 == 0 ? Blocks.GRASS_BLOCK : Blocks.PACKED_ICE);
            List<Block> starts = List.of(PlayTests.ICE, PlayTests.HAY, PlayTests.WOOD, ash(), star());
            Random random = new Random(1000 + which);
            double[][] stand = {{3.5, 4.5}, {4.8, 4.6}, {6.4, 4.4}, {7.8, 4.7}, {9.2, 4.5}, {10.4, 5.2}};
            for (int i = 0; i < 6; i++) {
                // Two of them at least are of the new ones, and the first is one that goes off with a push.
                Block b = i == 0 ? starts.get(random.nextInt(starts.size())) : i % 2 == 0 ? six().get(random.nextInt(6)) : all.get(random.nextInt(all.size()));
                six.add(put(h, stand[i][0], 3, stand[i][1], PlayTests.WOOD, b, all.get(random.nextInt(all.size()))));
                made.append(Family.of(b.defaultBlockState())).append(' ');
            }
            began = last = h.getTick() + SETTLES;
        }

        boolean done(GameTestHelper h) {
            long now = h.getTick();
            if (now < began) return false;
            if (now == began) Knocked.knock(six.getFirst(), along(h), 10, null);
            for (Makeshift m : six) {
                if (travels(m)) last = now;
                reached |= m != six.getFirst() && struck(m);
            }
            check(h, last - began <= ENDS, "one push among " + made + "is still going after " + (last - began));
            return now - last >= QUIET;
        }
    }

    private static boolean travels(Makeshift m) {
        return Knocked.sliding(m) || m.notes.containsKey(FamiliesOneFlags.SPLIT) || SlimeCatch.stuck(m) || FamiliesOneFlights.flies(m) || struck(m) && m.into(0) <= 1;
    }

    // ---- How they look ----

    /** Walked along at so many times its own pace, by one built long ago and one that is new. */
    private static void stride(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.5, 4.5, PlayTests.STONE);
        m.setOnGround(true);
        for (Family feet : List.of(Family.WOOL, Family.METAL, Family.SLIME, Family.NIGHT, Family.STAR)) for (double times : new double[] {0.5, 1, 1.5, 3}) {
            Walk walk = Walks.of(feet);
            Stride s = new Stride();
            Vec3 from = m.position();
            double pace = walk.stride / 16.0 / walk.cycle, gone = 0, posed = 0, furthest = 0;
            float was = 0;
            int ticks = walk.cycle * 10;
            for (int t = 0; t <= ticks; t++) {
                m.setPos(from.x + gone, from.y, from.z);
                m.setOnGround(true);
                s.tick(m, walk);
                float now = s.phase(1), on = now - was < -0.5f ? now - was + 1 : now - was;
                check(h, on >= -1.0e-4 && on <= 1.0 / walk.cycle + 1.0e-4, feet + " at " + times + " times its pace should go no faster through its cycle than its " + walk.cycle + " ticks, and went " + on * walk.cycle + " times that");
                posed += on;
                was = now;
                // How far the drawn body is from where it stands, once its own way forward is counted.
                Body b = new Body();
                b.stand();
                WalkPoses.of(feet).pose(b, now, new WalkPose.Going(1, 0, 99));
                if (t > walk.cycle) furthest = Math.max(furthest, Math.abs(b.forward + s.back(1, walk)));
                gone += pace * times;
            }
            check(h, furthest < walk.stride * Math.max(1, times) * 1.1, feet + " at " + times + " times its pace should be drawn about where it is, and was " + furthest + " pixels off");
            double want = walk.hold >= 1 ? 10 : 10 * Math.min(1, times);
            check(h, Math.abs(posed - want) < 1.3, feet + " at " + times + " times its pace should take " + want + " steps, and took " + posed);
            m.setPos(from.x, from.y, from.z);
        }
        h.succeed();
    }

    private static void stilts(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int x = 2; x < 17; x += 2) for (int z : new int[] {1, 7}) block(h, x, 3, z, ModBlocks.DARK_TORCH.get());
        for (int z = 1; z < 8; z++) block(h, 8, 3, z, Blocks.OAK_FENCE);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < 6; i++) all.add(put(h, 3.5 + i % 2 * 1.5, 2.5 + i / 2 * 1.7, six().get(i)));
        h.runAfterDelay(30, () -> {
            for (Makeshift m : all) {
                check(h, m.stilts() && m.walk().cycle == 24 && m.maxUpStep() > 1.5f, m.family(Makeshift.FEET) + " should be up on stilts");
                Body b = new Body();
                b.stand();
                PlayPose.always(b, m, 1);
                check(h, b.up == 0 && b.gap[Body.BELLY] == 0, m.family(Makeshift.FEET) + " should stand on them and not hang over them");
                m.sent = spot(h, 11.5 + all.indexOf(m) % 2 * 1.5, 3, 2.5 + all.indexOf(m) / 2 * 1.7);
            }
        });
        h.succeedWhen(() -> {
            for (Makeshift m : all) check(h, at(h, m).x > 9.5 && at(h, m).y < 3.1, m.family(Makeshift.FEET) + " on stilts should get over a fence, and is at " + at(h, m));
        });
    }

    /** Everything about how it is held that shows, but for where its eyes are. */
    private static double off(Body a, Body b) {
        double off = Math.abs(a.up - b.up) + Math.abs(a.lean - b.lean) + Math.abs(a.tip - b.tip) + Math.abs(turned(a.turn - b.turn)) + Math.abs(a.stub - b.stub) + Math.abs(a.pour - b.pour) + Math.abs(a.dotsWide - b.dotsWide) + Math.abs(a.askew - b.askew);
        for (int i = 0; i < 3; i++) {
            off += Math.abs(a.tall[i] - b.tall[i]) + Math.abs(a.wide[i] - b.wide[i]) + Math.abs(a.gap[i] - b.gap[i]) + Math.abs(a.x[i] - b.x[i]) + Math.abs(a.z[i] - b.z[i]) + Math.abs(turned(a.turned[i] - b.turned[i])) + Math.abs(a.pitched[i] - b.pitched[i]) + Math.abs(a.rolled[i] - b.rolled[i]) + Math.abs(a.size[i] - b.size[i]);
            off += a.hidden[i] == b.hidden[i] ? 0 : 1;
        }
        for (int k = 0; k < 2; k++) off += Math.abs(a.mittOut[k] - b.mittOut[k]) + Math.abs(a.stubZ[k] - b.stubZ[k]) + Math.abs(a.stubUp[k] - b.stubUp[k]);
        return off;
    }

    private static float turned(float by) {
        return net.minecraft.util.Mth.wrapDegrees(by);
    }

    private static Body stood() {
        Body b = new Body();
        b.stand();
        return b;
    }

    private static void poses(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < 6; i++) all.add(put(h, 2.5 + i * 2, 4.5, six().get(i)));
        List<String> wrong = new ArrayList<>();
        for (Makeshift m : all) {
            Family f = m.family(Makeshift.FEET);
            Walk walk = m.walk();
            WalkPose pose = WalkPoses.of(f);
            Body begins = stood(), ends = stood();
            pose.pose(begins, 0, new WalkPose.Going(1, 0, 99));
            pose.pose(ends, 0.99999f, new WalkPose.Going(1, 0, 99));
            if (off(begins, ends) > 0.05) wrong.add(f + " walks round to something else, off by " + off(begins, ends));
            if (Math.abs(begins.forward) > 0.01 || Math.abs(ends.forward - walk.stride) > 0.05) wrong.add(f + " should be one stride on, and is " + ends.forward);
            boolean moved = false;
            for (float p = 0; p < 1; p += 0.01f) {
                Body b = stood();
                pose.pose(b, p, new WalkPose.Going(1, 0, 99));
                b.stack(new boolean[] {true, true, true});
                moved |= off(b, begins) > 1;
                for (int i = 0; i < 3; i++) if (!(b.bottom[i] >= -0.01) || !(b.tall[i] > 0) || !(b.wide[i] > 0)) wrong.add(f + " at " + p + " has block " + i + " at " + b.bottom[i]);
                if (p > 0 && p < walk.hold && b.forward < -0.01) wrong.add(f + " goes backward at " + p);
            }
            if (!moved && f != Family.STAR) wrong.add(f + " hardly moves as it walks");
            Move own = Move.of(f);
            if (own.ordinal() < Move.WOBBLE.ordinal() || own.ordinal() > Move.VIGIL.ordinal()) wrong.add(f + " has " + own);
            acts(m, f + " patted", PlayActs.PAT, wrong);
            acts(m, f + " knocked from behind", PlayActs.KNOCKED_ON, wrong);
            acts(m, f + " knocked", PlayActs.KNOCKED, wrong);
            acts(m, own + "", own.act, wrong);
            // The same move takes wool further than it takes copper.
            Makeshift light = put(h, 15.5, 2.5, PlayTests.WOOL), heavy = put(h, 15.5, 6.5, PlayTests.COPPER);
            double most = 0;
            for (int t = 0; t < PlayActs.length(own.act); t++) {
                Body a = stood(), b = stood();
                MovePoses.pose(own, a, t, light);
                MovePoses.pose(own, b, t, heavy);
                most = Math.max(most, off(a, b));
            }
            if (most < 0.5) wrong.add(own + " should be done with the weight of the body");
            light.discard();
            heavy.discard();
        }
        for (int act : FamiliesOne.LENGTHS.keySet()) if (PlayActs.length(act) > 0 && act != FamiliesOne.SLID_OVER && act != FamiliesOne.STUCK) acts(all.getFirst(), "act " + act, act, wrong);
        // While its bottom block is gone the rest comes down onto its feet.
        Body gone = stood();
        WalkPoses.of(Family.ASH).pose(gone, 0.4f, new WalkPose.Going(1, 0, 99));
        gone.stack(new boolean[] {true, true, true});
        if (!gone.hidden[Body.FEET] || gone.bottom[Body.BELLY] > Body.STUB + 0.1) wrong.add("ash should be without its bottom block, on its feet");
        // Slumped, its dots stay open.
        for (int t = 0; t < 40; t++) {
            Body b = stood();
            b.shut = 1;
            ActPoses.of(PlayActs.KNOCKED).pose(b, t, all.get(2));
            if (b.shut > 0) wrong.add("sand should keep its dots open, slumped");
        }
        Body hangs = stood();
        PlayPose.always(hangs, all.get(4), 1);
        if (hangs.up < 3.5 || hangs.gap[Body.BELLY] < 1.5 || hangs.gap[Body.HEAD] < 1.5) wrong.add("star should hang off the ground with gaps in it, and is " + hangs.up + " up");
        Body left = stood();
        PlayPose.always(left, all.get(1), 1);
        if (Math.abs(left.turned[Body.HEAD] - 35) > 1) wrong.add("a glass head should rest to its left, and is at " + left.turned[Body.HEAD]);
        check(h, wrong.isEmpty(), String.join("; ", wrong.subList(0, Math.min(8, wrong.size()))));
        h.succeed();
    }

    /** It must have come to nothing by the end of it, and have done something before that. */
    private static void acts(Makeshift m, String what, int act, List<String> wrong) {
        Body still = stood(), begins = stood(), ends = stood();
        int length = PlayActs.length(act);
        ActPoses.of(act).pose(begins, 0, m);
        ActPoses.of(act).pose(ends, length - 0.001f, m);
        if (off(begins, still) > 0.6) wrong.add(what + " begins " + off(begins, still) + " off");
        if (off(ends, still) > 0.6) wrong.add(what + " ends " + off(ends, still) + " off");
        double most = 0;
        for (int t = 0; t < length; t++) {
            Body b = stood();
            ActPoses.of(act).pose(b, t, m);
            most = Math.max(most, off(b, still));
        }
        if (most < 0.3) wrong.add(what + " hardly shows");
    }
}
