package darktorch.garden.makeshift.play.more;

import static darktorch.garden.makeshift.play.PlayTests.*;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.AbyssBlocks;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.client.pose.WalkPoses;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.client.more.DreamPoses;
import darktorch.garden.makeshift.play.client.more.FamiliesTwoPoses;
import darktorch.garden.makeshift.play.client.more.KingdomPoses;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That mercy, wrath, laurel, paper, dream and kingdom each get where they are going in their own way, answer a hand and a knock as they should, and come to rest. */
final class FamiliesTwoTests {
    private FamiliesTwoTests() {}

    /** Mixes of six in each of the four tests of them. */
    private static final int MIXES = 5;

    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "mercy_swims_low_and_quicker", 700, FamiliesTwoTests::swims);
        add(event, "wrath_sinks_and_marches_out", 900, h -> sinks(h, Family.WRATH));
        add(event, "kingdom_sinks_and_walks_out", 900, h -> sinks(h, Family.KINGDOM));
        add(event, "kingdom_shakes_whoever_is_near", 20, FamiliesTwoTests::shakes);
        add(event, "laurel_hops_a_step_and_is_never_still", 400, FamiliesTwoTests::jogs);
        add(event, "paper_slips_edge_on_and_over_water", 700, FamiliesTwoTests::slips);
        add(event, "dream_veers_and_stops_short", 700, FamiliesTwoTests::sleepwalks);
        add(event, "walks_begin_and_end_standing", 20, FamiliesTwoTests::stands);
        add(event, "acts_come_to_nothing", 20, FamiliesTwoTests::ends);
        add(event, "each_belly_answers_a_hand", 80, FamiliesTwoTests::pats);
        add(event, "each_does_its_move", 100, FamiliesTwoTests::moves);
        add(event, "mercy_pats_whoever_knocked_it", 120, FamiliesTwoTests::forgives);
        // Off until a night one can save knocks up, which is somebody else's work.
        if (stored() != null) add(event, "mercy_pat_lets_go_what_night_has_saved", 160, FamiliesTwoTests::letsGo);
        add(event, "mercy_holds_a_mitt_out_to_a_player", 60, FamiliesTwoTests::holdsOut);
        add(event, "wrath_answers_once_and_is_spent", 260, FamiliesTwoTests::answers);
        add(event, "two_wrath_ones_answer_once", 400, FamiliesTwoTests::wraths);
        add(event, "wrath_answers_a_player_with_air", 60, FamiliesTwoTests::air);
        add(event, "strangers_step_back_from_wrath_and_friends_stay", 300, FamiliesTwoTests::crowds);
        add(event, "laurel_comes_back_to_the_very_spot", 160, FamiliesTwoTests::returns);
        add(event, "laurel_gives_up_what_it_cannot_reach", 200, FamiliesTwoTests::givesUp);
        add(event, "paper_blows_twice_as_far", 200, FamiliesTwoTests::blows);
        add(event, "paper_and_dream_hand_on_half", 160, FamiliesTwoTests::halves);
        add(event, "dream_slides_asleep_and_wakes", 200, FamiliesTwoTests::slides);
        add(event, "kingdom_takes_any_knock_in_one_step", 160, FamiliesTwoTests::takes);
        add(event, "dream_feet_open_their_dots", 200, FamiliesTwoTests::dots);
        for (Family f : FamiliesTwoCommands.BLOCKS.keySet()) add(event, name(f) + "_strides_on_stilts", 600, h -> stilts(h, f));
        for (int i = 0; i < 4; i++) {
            int from = i * MIXES;
            add(event, "six_mixed_come_to_rest_" + (char) ('a' + i), MIXES * 660 + 50, h -> mixes(h, from));
        }
    }

    private static String name(Family f) {
        return f.name().toLowerCase(Locale.ROOT);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_famtwo_" + name;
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

    // ---- What the tests share ----

    private static Block of(Family f) {
        return FamiliesTwoCommands.BLOCKS.get(f).get();
    }

    private static Makeshift put(GameTestHelper h, double x, double z, Family f) {
        Makeshift m = darktorch.garden.makeshift.play.PlayTests.put(h, x, z, of(f));
        check(h, m.family(0) == f && m.family(1) == f && m.family(2) == f, "it should be made of " + f);
        return m;
    }

    @SuppressWarnings("removal")
    private static ServerPlayer someone(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    private static void done(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** Two blocks deep and three across, from wall to wall. */
    private static void pond(GameTestHelper h) {
        for (int x = 7; x < 10; x++) for (int z = 1; z < 8; z++) for (int y = 1; y < 3; y++) h.setBlock(new BlockPos(x, y, z), Blocks.WATER);
    }

    /** With stairs up out of it, for whoever goes along the bottom. */
    private static void stairs(GameTestHelper h) {
        for (int z = 1; z < 8; z++) for (int y = 1; y < 3; y++) {
            h.setBlock(new BlockPos(7 + y, y, z), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.WATERLOGGED, true));
            h.setBlock(new BlockPos(6, y, z), Blocks.WATER);
        }
        for (int z = 1; z < 8; z++) h.setBlock(new BlockPos(9, 1, z), Blocks.STONE);
    }

    private static boolean inPond(GameTestHelper h, Makeshift m) {
        return at(h, m).x > 7.4 && at(h, m).x < 9.6;
    }

    private static Body walked(Family f, float p) {
        Body b = new Body();
        b.stand();
        WalkPoses.of(f).pose(b, p, new WalkPose.Going(1, 0, 100));
        return b;
    }

    private static Body posed(Makeshift m, int act, float t) {
        Body b = new Body();
        b.stand();
        ActPoses.of(act).pose(b, t, m);
        return b;
    }

    // ---- Walks ----

    private static void swims(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h);
        Makeshift m = put(h, 3.5, 4.5, Family.MERCY);
        m.sent = h.absoluteVec(new Vec3(13.5, 3, 4.5));
        double[] was = {3.5, 0, 0, 99};
        h.onEachTick(() -> {
            Vec3 at = at(h, m);
            double gone = Math.hypot(at.x - was[0], 0);
            was[0] = at.x;
            if (inPond(h, m) && m.isInWater() && Math.abs(at.x - 8.5) < 0.8) {
                was[2] = Math.max(was[2], gone);
                was[3] = Math.min(was[3], at.y);
            } else if (at.x < 6) was[1] = Math.max(was[1], gone);
        });
        h.succeedWhen(() -> {
            check(h, at(h, m).x > 12.7 && at(h, m).y > 2.99, "it should have got over, and is at " + at(h, m));
            check(h, was[3] > 1.6 && was[3] < 2.35, "it should float with little but its head out, and got as low as " + was[3]);
            check(h, was[2] > was[1] * 1.2, "it should be quicker in water: " + was[2] + " and " + was[1]);
            check(h, FamiliesTwoBeats.steps(m) > 5, "it should have splashed where it trod");
        });
    }

    private static void sinks(GameTestHelper h, Family f) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h);
        stairs(h);
        Makeshift m = put(h, 3.5, 4.5, f);
        m.sent = h.absoluteVec(new Vec3(13.5, 3, 4.5));
        double[] low = {99};
        h.onEachTick(() -> low[0] = Math.min(low[0], at(h, m).y));
        h.succeedWhen(() -> check(h, at(h, m).x > 12.7 && at(h, m).y > 2.99 && low[0] < 1.1, "it should walk along the bottom and out, and is at " + at(h, m) + " after " + low[0]));
    }

    private static void shakes(GameTestHelper h) {
        yard(h, Blocks.STONE);
        Makeshift heavy = put(h, 6.5, 4.5, Family.KINGDOM), near = put(h, 8, 4.5, Family.PAPER), far = put(h, 10, 4.5, Family.PAPER);
        // Two feet come down in every cycle, however far apart it is looked at.
        for (float each : new float[] {0.02f, 0.07f, 0.13f}) {
            int feet = 0;
            float was = 0;
            for (int i = 1; i * each <= 10 + each / 2; i++) {
                float now = Mth.frac(i * each);
                if (KingdomPoses.lands(was, now)) feet++;
                was = now;
            }
            check(h, Math.abs(feet - 20) <= 1, "in ten cycles twenty feet should come down, and " + feet + " did");
        }
        h.runAfterDelay(5, () -> {
            KingdomPoses.throwsUp(heavy, h.getLevel().getGameTime() - 2.0);
            float[] up = new float[3];
            for (int i = 0; i < 3; i++) {
                Body b = new Body();
                b.stand();
                FamiliesTwoPoses.always(b, List.of(heavy, near, far).get(i), 0);
                up[i] = b.up;
            }
            check(h, up[0] == 0 && Math.abs(up[1] - 1) < 0.01 && up[2] == 0, "only the one within two blocks should bounce a pixel: " + java.util.Arrays.toString(up));
            check(h, KingdomPoses.thrown(4) < 0.01, "and come down again");
            Body one = walked(Family.KINGDOM, 0.25f), other = walked(Family.KINGDOM, 0.45f);
            check(h, one.mittOut[0] == 1 && other.mittZ[0] < -3 && other.mittZ[1] > 4 && other.stubZ[0] > 3 && other.stubZ[1] < -3, "its mitts should swing against its feet");
            h.succeed();
        });
    }

    private static void jogs(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int x = 9; x < 17; x++) for (int z = 1; z < 8; z++) h.setBlock(new BlockPos(x, 3, z), Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, Family.LAUREL);
        float[] least = {99}, most = {-99};
        // Standing, it is up and down all the time.
        h.onEachTick(() -> {
            if (h.getTick() > 40 || m.act() != 0) return;
            Body b = new Body();
            b.stand();
            FamiliesTwoPoses.always(b, m, 0);
            least[0] = Math.min(least[0], b.up);
            most[0] = Math.max(most[0], b.up);
        });
        h.runAfterDelay(41, () -> {
            check(h, most[0] - least[0] > 1.5, "standing about, it should jog on the spot, from " + least[0] + " to " + most[0]);
            m.sent = h.absoluteVec(new Vec3(13.5, 4, 4.5));
        });
        for (float p : new float[] {0.25f, 0.75f}) check(h, walked(Family.LAUREL, p).up > 2.5f && walked(Family.LAUREL, p).mittY[0] > 9, "both its feet should be off the ground at " + p);
        h.succeedWhen(() -> check(h, h.getTick() > 41 && at(h, m).x > 12.7 && at(h, m).y > 3.99, "it should have hopped up and got there, and is at " + at(h, m)));
    }

    private static void slips(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        pond(h);
        Makeshift m = put(h, 3.5, 4.5, Family.PAPER);
        m.sent = h.absoluteVec(new Vec3(13.5, 3, 4.5));
        double[] low = {99};
        h.onEachTick(() -> {
            if (inPond(h, m)) low[0] = Math.min(low[0], at(h, m).y);
        });
        Body dart = walked(Family.PAPER, 3f / 16), still = walked(Family.PAPER, 0.5f);
        check(h, Math.abs(dart.turn) > 85 && dart.through(1) < 0.45f && Math.abs(dart.rolled[1]) > 20, "it should go edge on, tipped forward");
        check(h, Math.abs(still.turn) < 0.01 && Math.abs(still.through(1) - 1) < 0.01 && Math.abs(still.rolled[1]) < 0.01, "and stand square, and is " + still.turn + " round and " + still.through(1) + " through");
        h.succeedWhen(() -> check(h, at(h, m).x > 12.7 && low[0] > 2.5, "it should have got over on top of the water, and is at " + at(h, m) + " after " + low[0]));
    }

    private static void sleepwalks(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 2.5, 4.5, Family.DREAM), other = put(h, 12.5, 4.5, Family.KINGDOM);
        m.sent = h.absoluteVec(new Vec3(15.5, 3, 4.5));
        float[] veers = new float[2];
        double[] was = {0}, closest = {99, 99};
        int[] stood = new int[1];
        h.onEachTick(() -> {
            Vec3 at = at(h, m);
            double far = other.getBoundingBox().minX - m.getBoundingBox().maxX;
            // Towards it, and not already past.
            if (at.x < 11.5 && at.x > 3.5) {
                Vec3 v = m.position().subtract(m.xo, m.yo, m.zo);
                float to = (float) Math.toDegrees(Math.atan2(v.z, v.x));
                if (v.horizontalDistance() > 0.03) {
                    veers[0] = Math.min(veers[0], to);
                    veers[1] = Math.max(veers[1], to);
                }
            }
            closest[1] = Math.min(closest[1], far < -0.7 ? 99 : Math.max(far, Math.abs(at.z - 4.5) - 0.7));
            if (at.x > 3.5 && far > 0 && far < 0.5 && Math.abs(at.x - was[0]) < 0.001) {
                stood[0]++;
                // Going on, it goes nearer.
                if (stood[0] <= 20) closest[0] = Math.min(closest[0], far);
            }
            was[0] = at.x;
        });
        Body b = walked(Family.DREAM, 0.3f);
        check(h, b.lean == -8 && b.mittOut[0] == 1 && b.mittZ[1] > 5 && Math.abs(b.tip) > 3 && b.rolled[Body.HEAD] > 5, "it should lean back with its mitts out, and sway");
        h.succeedWhen(() -> {
            check(h, at(h, m).x > 14.7, "it should have got there, and is at " + at(h, m));
            check(h, veers[0] < -8 && veers[1] > 8, "it should veer to both sides, and went " + veers[0] + " to " + veers[1]);
            check(h, stood[0] >= 20 && closest[0] > 0.03 && closest[0] < 0.2, "it should have stood a pixel short of the other, and stood " + stood[0] + " ticks " + closest[0] + " off, and came within " + closest[1] + ", with the other at " + at(h, other) + " doing " + other.act());
        });
    }

    /** At the start of a cycle, in the still part of it and at its end, each stands the same. */
    private static void stands(GameTestHelper h) {
        for (Family f : FamiliesTwoCommands.BLOCKS.keySet()) {
            Walk w = Walks.of(f);
            float[] at = w.hold < 1 ? new float[] {0, w.hold, (w.hold + 1) / 2, 0.9999f} : new float[] {0, 0.9999f};
            Body first = walked(f, 0);
            for (float p : at) {
                Body b = walked(f, p);
                check(h, Math.abs(b.forward - (p == 0 ? 0 : w.stride)) < 0.02, f + " should have gone its stride at " + p + ", and has gone " + b.forward);
                check(h, Math.abs(b.up - first.up) < 0.02 && Math.abs(b.tip - first.tip) < 0.05 && Math.abs(b.lean - first.lean) < 0.05 && Math.abs(b.turn - first.turn) < 0.05, f + " should stand as it began at " + p);
                for (int i = 0; i < 3; i++) check(h, Math.abs(b.z[i] - first.z[i]) < 0.05 && Math.abs(b.gap[i] - first.gap[i]) < 0.05 && Math.abs(b.pitched[i] - first.pitched[i]) < 0.1 && Math.abs(b.tall[i] - first.tall[i]) < 0.01 && Math.abs(b.through(i) - first.through(i)) < 0.01,
                        f + " should have its blocks as they were at " + p);
                for (int k = 0; k < 2; k++) check(h, Math.abs(b.stubZ[k] - first.stubZ[k]) < 0.05 && Math.abs(b.stubUp[k] - first.stubUp[k]) < 0.05, f + " should have its feet as they were at " + p);
            }
        }
        h.succeed();
    }

    /** Whatever ends by itself has to have come to nothing by then, and nothing it does goes into the ground or out of sight. */
    private static void ends(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (Family f : FamiliesTwoCommands.BLOCKS.keySet()) {
            Makeshift m = put(h, 8.5, 4.5, f);
            List<Integer> acts = new ArrayList<>(FamiliesTwo.LENGTHS.keySet());
            acts.addAll(List.of(PlayActs.PAT, PlayActs.KNOCKED, Move.of(f).act));
            for (int act : acts) {
                int n = PlayActs.length(act);
                for (float t = 0; t <= (n > 0 ? n : 60); t += 0.5f) {
                    Body b = posed(m, act, t);
                    float sum = b.up + b.lean + b.turn + b.tip + b.forward + b.x[2] + b.z[2] + b.gap[2] + b.bottom[2];
                    check(h, Float.isFinite(sum) && b.up > -1 && b.up < 14 && b.tall[1] > 0.2f && b.wide[1] < 2.5f, f + " doing " + act + " at " + t + " is out of shape");
                }
                if (n == 0) continue;
                Body b = posed(m, act, n - 0.01f);
                check(h, Math.abs(b.up) < 0.3 && Math.abs(b.lean) < 1.5 && Math.abs(b.tip) < 1.5 && Math.abs(Mth.wrapDegrees(b.turn)) < 2 && Math.abs(b.x[1]) < 0.6 && Math.abs(b.z[1]) < 0.6 && Math.abs(b.tall[1] - 1) < 0.05 && Math.abs(b.stub - 2) < 0.2 && b.shutEach[0] < 0.05 && b.shutEach[1] < 0.05,
                        f + " should stand again at the end of " + act + ": up " + b.up + " lean " + b.lean + " tip " + b.tip + " turn " + b.turn + " x " + b.x[1] + " z " + b.z[1] + " tall " + b.tall[1] + " feet " + b.stub);
            }
            m.discard();
        }
        h.succeed();
    }

    // ---- Tempers ----

    private static void pats(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 8.5, 6);
        List<Makeshift> all = new ArrayList<>();
        for (Family f : FamiliesTwoCommands.BLOCKS.keySet()) all.add(put(h, 6 + all.size(), 4.5, f));
        h.runAfterDelay(5, () -> {
            for (Makeshift m : all) {
                m.act(0);
                check(h, m.interact(p, InteractionHand.MAIN_HAND, m.position()).consumesAction() && m.act() == PlayActs.PAT, m.family(1) + " should answer a hand, and is doing " + m.act());
                Body b = posed(m, PlayActs.PAT, 10);
                check(h, b.lookY >= 0.7f, m.family(1) + " should look up at whoever did it");
            }
        });
        h.runAfterDelay(50, () -> {
            for (Makeshift m : all) check(h, m.act() != PlayActs.PAT, m.family(1) + " should have done with it");
            done(h, p);
        });
    }

    private static void moves(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        List<Makeshift> all = new ArrayList<>();
        for (Family f : FamiliesTwoCommands.BLOCKS.keySet()) all.add(put(h, 2.5 + 2.4 * all.size(), 4.5, f));
        h.runAfterDelay(5, () -> {
            for (Makeshift m : all) {
                m.act(0);
                Move move = Move.of(m.family(0));
                check(h, Learning.perform(m, move) && m.act() == move.act, m.family(0) + " should do its move");
                float most = 0;
                for (int t = 0; t < PlayActs.length(move.act); t++) {
                    Body b = posed(m, move.act, t);
                    most = Math.max(most, Math.abs(b.turn) + Math.abs(b.pitched[2]) + Math.abs(b.turned[2]) + 40 * Math.abs(1 - b.tall[1]) + 5 * b.mittOut[0] + 10 * Math.abs(2 - b.stub));
                }
                check(h, most > 8, move + " should be seen, and moves it only " + most);
            }
        });
        h.runAfterDelay(70, () -> {
            for (Makeshift m : all) check(h, Move.ofAct(m.act()) == null, m.family(0) + " should have done with its move");
            h.succeed();
        });
    }

    /** Whoever it was by that knocks it, right beside it. */
    private static Makeshift hitter(GameTestHelper h, Makeshift m) {
        return darktorch.garden.makeshift.play.PlayTests.put(h, at(h, m).x - 0.8, at(h, m).z, WOOD);
    }

    private static void forgives(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.8, 4.5, Family.MERCY), by = hitter(h, m), behind = darktorch.garden.makeshift.play.PlayTests.put(h, 7.7, 4.5, WOOD);
        Vec3 stood = m.position();
        boolean[] did = new boolean[2];
        h.runAfterDelay(5, () -> Knocked.knock(m, along(h), 7, by));
        h.onEachTick(() -> {
            did[0] |= m.act() == FamiliesTwo.PATS_BACK;
            did[1] |= by.act() == PlayActs.PAT;
            check(h, h.getTick() < 6 || behind.act() != PlayActs.KNOCKED && behind.act() != PlayActs.KNOCKED_ON && by.act() != PlayActs.KNOCKED && by.act() != PlayActs.KNOCKED_ON, "nothing should be passed on");
        });
        h.runAfterDelay(60, () -> {
            check(h, did[0] && did[1], "it should pat whoever knocked it (" + did[0] + "), who should answer that as a pat (" + did[1] + ")");
            check(h, m.position().distanceTo(stood) < 0.05, "and stay where it was");
            h.succeed();
        });
    }

    /** What says how much a night one has saved, or null if nothing does yet. */
    private static java.lang.reflect.@org.jspecify.annotations.Nullable Method stored() {
        try {
            return FamiliesOne.class.getMethod("stored", Makeshift.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static float stored(Makeshift m) {
        try {
            return (float) stored().invoke(null, m);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void letsGo(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 6.8, 4.5, Family.MERCY), night = darktorch.garden.makeshift.play.PlayTests.put(h, 6, 4.5, AbyssBlocks.BLACK_SAND.get());
        check(h, night.family(1) == Family.NIGHT, "it should be made of night");
        h.runAfterDelay(5, () -> Knocked.knock(night, along(h), 7, null));
        h.runAfterDelay(50, () -> {
            check(h, stored(night) > 0, "night should have saved the knock");
            Knocked.knock(m, along(h), 7, night);
        });
        h.runAfterDelay(120, () -> {
            check(h, stored(night) == 0, "the pat should have let it go, and it still has " + stored(night));
            h.succeed();
        });
    }

    private static void holdsOut(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.5);
        Makeshift m = put(h, 6.5, 4.5, Family.MERCY);
        Vec3 stood = m.position();
        h.runAfterDelay(5, () -> {
            m.skipAttackInteraction(p);
            check(h, m.act() == FamiliesTwo.HOLDS_OUT, "it should hold a mitt out, and is doing " + m.act());
        });
        h.runAfterDelay(50, () -> {
            check(h, m.act() != FamiliesTwo.HOLDS_OUT && m.position().distanceTo(stood) < 0.05, "and take it back, having stayed where it was");
            done(h, p);
        });
    }

    private static void answers(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 7.8, 4.5, Family.WRATH), by = hitter(h, m);
        owned(m, by);
        Vec3 stood = m.position(), its = by.position();
        h.runAfterDelay(5, () -> {
            Knocked.knock(m, along(h), 7, by);
            check(h, m.act() == FamiliesTwo.ANSWERS, "it should turn on whoever knocked it, and is doing " + m.act());
        });
        h.runAfterDelay(12, () -> check(h, by.act() != PlayActs.KNOCKED && by.act() != PlayActs.KNOCKED_ON && !Knocked.sliding(by), "the butt shouldn't have landed yet"));
        h.runAfterDelay(40, () -> {
            check(h, its.x - by.position().x > 1, "it should have butted it back the way it came, and it is at " + at(h, by));
            check(h, m.act() == FamiliesTwo.SPENT && WrathAnswers.spent(m) && m.position().distanceTo(stood) < 0.05, "and stand spent where it was, and is doing " + m.act());
            check(h, Records.of(m).grips.getOrDefault(by.record, 0) == 2, "a knock each way is two knocks shared");
            Vec3 back = h.absoluteVec(new Vec3(7, 3, 4.5));
            by.snapTo(back.x, back.y, back.z);
            Knocked.knock(m, along(h), 7, by);
            check(h, m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON, "spent, it should fall apart as stone does, and is doing " + m.act());
        });
        h.runAfterDelay(120, () -> {
            check(h, !WrathAnswers.spent(m) && m.act() != FamiliesTwo.SPENT, "it should have cooled");
            Knocked.knock(m, along(h), 7, by);
            check(h, m.act() == FamiliesTwo.ANSWERS, "and answer again, and is doing " + m.act());
            h.succeed();
        });
    }

    private static void wraths(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift a = put(h, 7, 4.5, Family.WRATH), b = put(h, 7.8, 4.5, Family.WRATH);
        // The one that knocks has done nothing yet that it could be spent by.
        h.runAfterDelay(5, () -> Knocked.knock(b, along(h), 7, a));
        int[] answers = new int[2], was = new int[2];
        boolean[] split = new boolean[1];
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) {
                int act = (i == 0 ? a : b).act();
                if (act == FamiliesTwo.ANSWERS && was[i] != act) answers[i]++;
                was[i] = act;
            }
            split[0] |= a.act() == PlayActs.KNOCKED || a.act() == PlayActs.KNOCKED_ON;
        });
        h.runAfterDelay(380, () -> {
            check(h, answers[0] == 0 && answers[1] == 1 && split[0], "one should answer, once, and the other take that as stone would: " + answers[0] + " and " + answers[1]);
            h.succeed();
        });
    }

    private static void air(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 3.4);
        Makeshift m = put(h, 6.5, 4.5, Family.WRATH);
        Vec3 stood = p.position();
        h.runAfterDelay(5, () -> {
            m.skipAttackInteraction(p);
            check(h, m.act() == FamiliesTwo.ANSWERS, "it should butt at whoever it was, and is doing " + m.act());
        });
        h.runAfterDelay(40, () -> {
            check(h, p.position().distanceTo(stood) < 0.01 && p.getDeltaMovement().horizontalDistance() < 0.01 && p.getHealth() == p.getMaxHealth(), "a player should never be pushed");
            check(h, m.act() == FamiliesTwo.SPENT, "and it should be spent, and is doing " + m.act());
            done(h, p);
        });
    }

    private static void crowds(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift friend = darktorch.garden.makeshift.play.PlayTests.put(h, 5.4, 4.5, WOOD), stranger = darktorch.garden.makeshift.play.PlayTests.put(h, 7.8, 4.5, WOOD);
        owned(friend, stranger);
        Makeshift[] wrath = new Makeshift[1];
        Vec3 stood = friend.position(), its = stranger.position();
        int[] steps = new int[1], was = new int[1];
        h.runAfterDelay(5, () -> {
            Makeshift m = wrath[0] = put(h, 6.6, 4.5, Family.WRATH);
            Records.of(m).owner = m.owner = friend.owner;
            darktorch.garden.makeshift.life.Living.of(m).awakeUntil = Long.MAX_VALUE;
            for (int i = 0; i < Records.GRIPS; i++) Records.gripped(m, friend);
        });
        h.onEachTick(() -> {
            check(h, friend.act() != FamiliesTwo.STEPS_BACK && friend.position().distanceTo(stood) < 0.02, "its friend should never step back from it");
            if (stranger.act() == FamiliesTwo.STEPS_BACK && was[0] != FamiliesTwo.STEPS_BACK) steps[0]++;
            was[0] = stranger.act();
        });
        h.runAfterDelay(140, () -> {
            double far = stranger.position().x - its.x;
            check(h, steps[0] == 1 && far > 0.4 && far < 0.6, "a stranger should step back half a block, once, and went " + far + " in " + steps[0]);
            Vec3 off = h.absoluteVec(new Vec3(12, 3, 4.5));
            stranger.snapTo(off.x, off.y, off.z);
        });
        h.runAfterDelay(170, () -> stranger.snapTo(its.x, its.y, its.z));
        h.succeedWhen(() -> check(h, h.getTick() > 170 && steps[0] == 2, "having been away it should step back again"));
    }

    private static void returns(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 5.5, 4.5, Family.LAUREL);
        Vec3 stood = m.position();
        double[] most = new double[1];
        long[] back = new long[1];
        h.runAfterDelay(5, () -> Knocked.knock(m, along(h), 8, null));
        h.onEachTick(() -> {
            double far = m.position().distanceTo(stood);
            most[0] = Math.max(most[0], far);
            if (h.getTick() > 6 && back[0] == 0 && most[0] > 1 && far < 0.03) back[0] = h.getTick();
        });
        h.runAfterDelay(80, () -> {
            check(h, most[0] > 1.2, "it should have been carried off, and went " + most[0]);
            check(h, back[0] > 0 && back[0] - 5 <= LaurelReturns.LONGEST && m.position().distanceTo(stood) < 0.03, "it should be back on the very spot inside " + LaurelReturns.LONGEST + " ticks, and was after " + (back[0] - 5) + ", and is at " + at(h, m));
            check(h, !LaurelReturns.returning(m) && m.act() != FamiliesTwo.RETURNS, "and have done with it");
            h.succeed();
        });
    }

    private static void givesUp(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 5.5, 4.5, Family.LAUREL);
        h.runAfterDelay(5, () -> Knocked.knock(m, along(h), 8, null));
        // A wall goes up behind it.
        h.runAfterDelay(20, () -> {
            for (int z = 1; z < 8; z++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(6, y, z), Blocks.STONE);
        });
        h.runAfterDelay(140, () -> {
            check(h, !LaurelReturns.returning(m) && m.act() != FamiliesTwo.RETURNS && at(h, m).x > 7, "with a wall in the way it should stay where it is, at " + at(h, m) + ", and is doing " + m.act());
            h.succeed();
        });
    }

    private static void blows(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        // Dream goes the whole way that anything goes on this ground.
        Makeshift paper = put(h, 3.5, 2.5, Family.PAPER), dream = put(h, 3.5, 6.5, Family.DREAM);
        h.runAfterDelay(5, () -> {
            for (Makeshift m : List.of(paper, dream)) Knocked.knock(m, along(h), 5, null);
            check(h, paper.act() == FamiliesTwo.BLOWN && Knocked.sliding(paper), "it should be blown off, and is doing " + paper.act());
        });
        boolean[] landed = new boolean[1];
        h.onEachTick(() -> landed[0] |= paper.act() == FamiliesTwo.LANDS);
        h.runAfterDelay(100, () -> {
            double ratio = (at(h, paper).x - 3.5) / (at(h, dream).x - 3.5);
            check(h, ratio > 1.7 && ratio < 2.4, "it should go about twice as far, and went " + ratio + " times");
            check(h, landed[0] && !Knocked.sliding(paper) && paper.act() != FamiliesTwo.BLOWN, "and land");
            h.succeed();
        });
    }

    private static void halves(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        List<Makeshift> all = List.of(put(h, 4.5, 2.5, Family.PAPER), put(h, 4.5, 6.5, Family.DREAM));
        List<Makeshift> next = new ArrayList<>();
        for (Makeshift m : all) next.add(darktorch.garden.makeshift.play.PlayTests.put(h, 5.8, 3, at(h, m).z, WOOD, ICE, WOOD));
        boolean[] hit = new boolean[2];
        double[] stood = new double[2];
        h.runAfterDelay(5, () -> all.forEach(m -> Knocked.knock(m, along(h), 8, null)));
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) if (!hit[i] && Knocked.sliding(next.get(i))) {
                hit[i] = true;
                stood[i] = at(h, all.get(i)).x;
            }
        });
        h.runAfterDelay(120, () -> {
            for (int i = 0; i < 2; i++) {
                check(h, hit[i] && at(h, next.get(i)).x > 6.5, all.get(i).family(1) + " should knock on whoever it meets, who is at " + at(h, next.get(i)));
                check(h, at(h, all.get(i)).x < stood[i] + 0.3, "and stop there itself");
            }
            h.succeed();
        });
    }

    private static void slides(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        // Awake on wooden feet until it is knocked.
        Makeshift m = darktorch.garden.makeshift.play.PlayTests.put(h, 4.5, 3, 4.5, WOOD, of(Family.DREAM), WOOD);
        boolean[] did = new boolean[2];
        h.runAfterDelay(5, () -> Knocked.knock(m, along(h), 7, null));
        h.onEachTick(() -> {
            if (m.act() == FamiliesTwo.SLID) {
                did[0] = true;
                Body b = posed(m, FamiliesTwo.SLID, Math.max(1, m.into(0)));
                check(h, b.shutEach[0] == 1 && b.shutEach[1] == 1 && b.lean == 0 && b.tip == 0, "it should slide standing up with its dots shut");
            }
            did[1] |= m.act() == FamiliesTwo.WAKES;
        });
        h.runAfterDelay(90, () -> {
            check(h, did[0] && did[1] && at(h, m).x > 6 && m.act() != FamiliesTwo.WAKES, "it should slide and then wake, and is at " + at(h, m) + " doing " + m.act());
            Body one = posed(m, FamiliesTwo.WAKES, 6), both = posed(m, FamiliesTwo.WAKES, 12);
            check(h, one.shutEach[0] == 0 && one.shutEach[1] == 1 && both.shutEach[1] == 0, "it should open one dot and then the other");
            h.succeed();
        });
    }

    private static void takes(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        List<Makeshift> all = List.of(put(h, 6.5, 2.5, Family.KINGDOM), put(h, 6.5, 6.5, Family.KINGDOM));
        List<Vec3> stood = all.stream().map(Makeshift::position).toList();
        double[] most = new double[2];
        h.runAfterDelay(5, () -> {
            Knocked.knock(all.get(0), along(h), 2, null);
            Knocked.knock(all.get(1), along(h), 15, null);
        });
        h.onEachTick(() -> {
            for (int i = 0; i < 2; i++) most[i] = Math.max(most[i], all.get(i).position().distanceTo(stood.get(i)));
        });
        h.runAfterDelay(35, () -> {
            for (int i = 0; i < 2; i++) {
                check(h, most[i] > 0.45 && most[i] < 0.55, "however hard, it should go half a block back, and went " + most[i]);
                check(h, all.get(i).position().distanceTo(stood.get(i)) < 0.02 && !KingdomStands.taking(all.get(i)), "and be back where it was");
            }
            // Half a block back is over an edge now.
            for (int x = 7; x < 16; x++) for (int z = 1; z < 8; z++) for (int y = 1; y < 3; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
            most[0] = 0;
            Knocked.knock(all.get(0), along(h), 15, null);
        });
        h.runAfterDelay(70, () -> {
            check(h, most[0] < 0.05, "it shouldn't step back off an edge, and went " + most[0]);
            h.succeed();
        });
    }

    private static Body seen(Makeshift m) {
        Body b = new Body();
        b.stand();
        FamiliesTwoPoses.always(b, m, 0);
        return b;
    }

    private static void dots(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 15.5, 4.5);
        Makeshift feet = put(h, 5.5, 4.5, Family.DREAM), head = darktorch.garden.makeshift.play.PlayTests.put(h, 9.5, 3, 2.5, WOOD, of(Family.DREAM), of(Family.DREAM));
        Records.of(feet).owner = feet.owner = p.getUUID();
        Records.of(feet).settled = true;
        darktorch.garden.makeshift.life.Living.of(feet).awakeUntil = Long.MAX_VALUE;
        h.onEachTick(() -> {
            if (feet.act() == 0) seen(feet);
            Body b = seen(head);
            check(h, b.shutEach[0] == 0 && b.shutEach[1] == 0 && !DreamSleeps.open(head), "worn as anything but feet, it is awake");
        });
        h.runAfterDelay(30, () -> {
            feet.act(0);
            Body b = seen(feet);
            check(h, !DreamSleeps.open(feet) && !DreamPoses.awake(feet) && b.shutEach[0] == 1 && b.shutEach[1] == 1, "with its owner far off its dots should be shut");
            feet.headOut(true);
            check(h, DreamPoses.awake(feet), "with its head off they should be open");
            feet.headOut(false);
            feet.act(PlayActs.HABIT);
            check(h, DreamPoses.awake(feet), "at its habit they should be open");
            feet.act(Move.HOP.act);
            check(h, DreamPoses.awake(feet), "at what it has learned they should be open");
            feet.act(Move.DOZE.act);
            check(h, !DreamPoses.awake(feet), "but not to doze");
            feet.act(0);
            Vec3 near = feet.position().add(3, 0, 0);
            p.snapTo(near.x, near.y, near.z);
        });
        boolean[] one = new boolean[1];
        h.onEachTick(() -> {
            if (h.getTick() < 31 || h.getTick() > 60) return;
            Body b = seen(feet);
            one[0] |= b.shutEach[0] < 0.1f && b.shutEach[1] > 0.9f;
        });
        h.runAfterDelay(60, () -> {
            Body b = seen(feet);
            check(h, DreamSleeps.open(feet) && b.shutEach[0] == 0 && b.shutEach[1] == 0 && one[0], "with its owner near it should open one and then the other");
            Vec3 far = feet.position().add(9, 0, 0);
            p.snapTo(far.x, far.y, far.z);
        });
        h.runAfterDelay(80, () -> {
            check(h, !DreamSleeps.open(feet), "and shut them again");
            Knocked.pat(feet, p);
        });
        h.runAfterDelay(90, () -> check(h, DreamSleeps.open(feet), "a pat should open them"));
        h.runAfterDelay(195, () -> {
            check(h, !DreamSleeps.open(feet), "for a hundred ticks and no more");
            done(h, p);
        });
    }

    // ---- Stilts ----

    private static void stilts(GameTestHelper h, Family f) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int z = 1; z < 8; z++) {
            for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(7, y, z), Blocks.AIR);
            h.setBlock(new BlockPos(10, 3, z), Blocks.OAK_FENCE);
        }
        for (int x : new int[] {3, 11}) for (int z : new int[] {1, 7}) h.setBlock(new BlockPos(x, 3, z), ModBlocks.DARK_TORCH.get());
        Makeshift m = put(h, 4.5, 4.5, f);
        boolean[] sent = new boolean[1];
        h.runAfterDelay(30, () -> {
            check(h, m.stilts(), "it should be on stilts");
            Body b = seen(m);
            check(h, b.lean == 0 && b.turn == 0 && b.mittOut[0] == 0 && b.up == 0, "and stand up straight on them");
            m.sent = h.absoluteVec(new Vec3(13.5, 3, 4.5));
            sent[0] = true;
        });
        h.onEachTick(() -> check(h, at(h, m).y > 2.9, "it shouldn't fall in the gap: " + at(h, m)));
        h.succeedWhen(() -> check(h, sent[0] && at(h, m).x > 12.5 && at(h, m).y < 3.1, name(f) + " on stilts should get over a gap and a fence, and is at " + at(h, m)));
    }

    // ---- That it all comes to rest ----

    /** Ticks one push may go on for, and how long it has to have been quiet to be over. */
    private static final int STOPS = 600, QUIET = 60;

    /** The same mixes every time: a row of six with one of each of these bellies, in any order, on any feet, with any heads, and one push. */
    private static void mixes(GameTestHelper h, int from) {
        int[] mix = {from};
        long[] began = {5}, last = {0};
        int[] longest = new int[1];
        List<Makeshift> six = new ArrayList<>();
        h.runAfterDelay(5, () -> six.addAll(mix(h, mix[0])));
        h.onEachTick(() -> {
            if (six.isEmpty() || mix[0] >= from + MIXES) return;
            long now = h.getTick();
            if (now == began[0] + 10) Knocked.knock(six.getFirst(), along(h), 10, null);
            if (now < began[0] + 12) {
                last[0] = now;
                return;
            }
            for (Makeshift m : six) if (FamiliesTwo.busy(m) || m.notes.containsKey("split") || m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON) last[0] = now;
            check(h, last[0] - began[0] < STOPS, "mix " + mix[0] + " is still going after " + STOPS + ": " + six.stream().map(m -> m.family(1) + " doing " + m.act()).toList());
            if (now - last[0] < QUIET) return;
            longest[0] = (int) Math.max(longest[0], last[0] - began[0] - 10);
            six.forEach(Makeshift::discard);
            six.clear();
            if (++mix[0] < from + MIXES) {
                began[0] = now;
                six.addAll(mix(h, mix[0]));
            }
        });
        h.succeedWhen(() -> check(h, mix[0] == from + MIXES, "still at mix " + mix[0] + ", and none has gone on for more than " + longest[0]));
    }

    private static List<Makeshift> mix(GameTestHelper h, int seed) {
        yard(h, seed % 3 == 2 ? Blocks.PACKED_ICE : Blocks.GRASS_BLOCK);
        Random random = new Random(seed * 7919L + 17);
        List<Family> all = new ArrayList<>(FamiliesTwoCommands.BLOCKS.keySet()), bellies = new ArrayList<>(all);
        java.util.Collections.shuffle(bellies, random);
        List<Makeshift> six = new ArrayList<>();
        for (int i = 0; i < 6; i++) six.add(darktorch.garden.makeshift.play.PlayTests.put(h, 3 + i * 1.3 + random.nextDouble() * 0.3, 3, 4.2 + random.nextDouble() * 0.6, of(all.get(random.nextInt(6))), of(bellies.get(i)), of(all.get(random.nextInt(6)))));
        return six;
    }
}
