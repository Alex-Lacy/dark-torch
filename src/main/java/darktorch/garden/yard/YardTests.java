package darktorch.garden.yard;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The first hour of the Yard: up three kinds of stair and down again, out of her block, stopped by a block put in her way, and butted off a perch. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class YardTests {
    private YardTests() {}

    /** Far from anybody else's tests, each on a floor of its own. */
    private static final int X = 56000, Y = 120, Z = 56000, APART = 96;
    private static int n;

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        YardChild.nights = false;
        add(event, "slides_down_slabs", 900, (h, at) -> slides(h, at, YardTests::slabs));
        add(event, "slides_down_stairs", 900, (h, at) -> slides(h, at, YardTests::stairs));
        add(event, "slides_down_blocks_by_a_wall", 900, (h, at) -> slides(h, at, YardTests::blocks));
        add(event, "a_block_set_down_ahead_of_her_sends_her_home", 700, (h, at) -> blocked(h, at, 0.5));
        add(event, "a_block_set_down_while_shes_in_the_air_sends_her_home", 700, (h, at) -> blocked(h, at, 0.6));
        add(event, "a_block_set_down_on_her_sends_her_home", 700, YardTests::buried);
        add(event, "a_floor_taken_away_lets_her_down", 400, YardTests::dropped);
        add(event, "horns_butt_another_off_a_perch", 900, YardTests::butts);
        add(event, "a_game_runs_its_steps_and_is_told_if_its_cut_short", 300, YardTests::game);
        add(event, "nothing_hurts_or_moves_her", 100, YardTests::safe);
        LivesTests.register(event);
        ArrivalTests.register(event);
        YardSpecTests.register(event);
    }

    static void add(RegisterGameTestsEvent event, String name, int ticks, BiConsumer<GameTestHelper, BlockPos> body) {
        BlockPos at = new BlockPos(X + APART * n++, Y, Z);
        String id = "garden_yard_" + name;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id(id));
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, h -> {
            ground(h.getLevel(), at);
            List<Runnable> all = new ArrayList<>();
            WATCHING.put(h, all);
            h.onEachTick(() -> List.copyOf(all).forEach(Runnable::run));
            body.accept(h, at);
        }));
    }

    private static final class Instance extends GameTestInstance {
        private static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("registered in code");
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
            return Component.literal("The Yard: " + name);
        }
    }

    // ---- What they play on. Each climbs east from the block after 'at', which is the ground before it. ----

    /** A bare floor, with every chunk of it running. */
    private static void ground(ServerLevel level, BlockPos at) {
        int x0 = at.getX() - 24 >> 4, x1 = at.getX() + 24 >> 4, z0 = at.getZ() - 24 >> 4, z1 = at.getZ() + 24 >> 4;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.setChunkForced(x, z, true);
        for (int x = x0 - 2; x <= x1 + 2; x++) for (int z = z0 - 2; z <= z1 + 2; z++) level.getChunk(x, z);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.waitForEntities(new ChunkPos(x, z), 0);
        long late = System.nanoTime() + 20_000_000_000L;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
            while (!level.isPositionEntityTicking(new BlockPos(x * 16 + 8, Y, z * 16 + 8)) && System.nanoTime() < late) if (!level.getChunkSource().pollTask()) LockSupport.parkNanos(200_000);
        level.getEntitiesOfClass(YardChild.class, new AABB(at).inflate(40)).forEach(YardChild::discard);
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-12, 0, -10), at.offset(12, 12, 10)))
            level.setBlock(p, (p.getY() == at.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
    }

    static void set(ServerLevel level, BlockPos at, int x, int y, int z, Block b) {
        level.setBlock(at.offset(x, y, z), b.defaultBlockState(), 3);
    }

    static int slabs(ServerLevel level, BlockPos at) {
        set(level, at, 1, 1, 0, Blocks.STONE_BRICK_SLAB);
        set(level, at, 2, 1, 0, Blocks.STONE_BRICKS);
        set(level, at, 3, 1, 0, Blocks.STONE_BRICKS);
        set(level, at, 3, 2, 0, Blocks.STONE_BRICK_SLAB);
        for (int y = 1; y <= 2; y++) set(level, at, 4, y, 0, Blocks.STONE_BRICKS);
        return 4;
    }

    private static int stairs(ServerLevel level, BlockPos at) {
        BlockState stair = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
        for (int x = 1; x <= 3; x++) {
            for (int y = 1; y < x; y++) set(level, at, x, y, 0, Blocks.STONE_BRICKS);
            level.setBlock(at.offset(x, x, 0), stair, 3);
        }
        return 3;
    }

    private static int blocks(ServerLevel level, BlockPos at) {
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= x; y++) set(level, at, x, y, 0, Blocks.STONE_BRICKS);
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= 5; y++) set(level, at, x, y, 1, Blocks.STONE_BRICKS);
        for (int x = -2; x <= -1; x++) set(level, at, x, 1, -1, Blocks.OAK_FENCE);
        return 3;
    }

    // ---- Tests ----

    static void check(GameTestHelper helper, boolean right, String wrong) {
        if (!right) throw helper.assertionException(Component.literal(wrong));
    }

    static Vec3 on(BlockPos at, double x, double y, double z) {
        return new Vec3(at.getX() + 0.5 + x, at.getY() + 1 + y, at.getZ() + 0.5 + z);
    }

    /** Watched every tick: never inside a block, never standing on nothing, and never further in a tick than a hop goes, unless she's allowed to be put home. */
    private static void watch(GameTestHelper helper, YardChild c, boolean mayBePutHome) {
        Vec3[] was = {c.position()};
        int[] still = {0};
        each(helper, () -> {
            if (c.isRemoved()) return; // only a test's own end takes her away
            check(helper, !c.inside(), "she's inside a block at " + c.position() + " doing " + c.act());
            double far = c.position().distanceTo(was[0]);
            check(helper, mayBePutHome || far < 1, "she jumped " + far + " at " + c.position());
            still[0] = far < 1.0E-6 ? still[0] + 1 : 0;
            check(helper, still[0] < 12 || Hops.stands(c.level(), c.position()), "she hangs in the air at " + c.position() + " doing " + c.act());
            was[0] = c.position();
        });
    }

    /** What's asked every tick. The game's own list can't be added to while it's being gone through, which is when most of these are. */
    private static final Map<GameTestHelper, List<Runnable>> WATCHING = new WeakHashMap<>();

    static void each(GameTestHelper helper, Runnable what) {
        WATCHING.get(helper).add(what);
    }

    static void after(GameTestHelper helper, int ticks, Runnable what) {
        long at = helper.getTick() + ticks;
        then(helper, () -> helper.getTick() >= at, what);
    }

    static void then(GameTestHelper helper, BooleanSupplier when, Runnable what) {
        boolean[] done = {false};
        each(helper, () -> {
            if (done[0] || !when.getAsBoolean()) return;
            done[0] = true;
            what.run();
        });
    }

    private interface Builds {
        int on(ServerLevel level, BlockPos at);
    }

    /** Up and down in her block, out of it, and up and down again on her feet. */
    private static void slides(GameTestHelper helper, BlockPos at, Builds stair) {
        ServerLevel level = helper.getLevel();
        int steps = stair.on(level, at);
        YardChild c = Yard.child(level, on(at, -5, 0, 3), 0, false, null);
        watch(helper, c, false);
        var found = Playthings.round(level, c.position());
        check(helper, found.slides().size() == 1 && found.slides().getFirst().steps().size() == steps && found.slides().getFirst().down() == Direction.WEST, "one slide of " + steps + " steps, not " + found.slides());
        check(helper, found.perches().isEmpty(), "and no perch");
        double top = found.slides().getFirst().head().y;
        double[] high = {0};
        boolean[] slid = {false}, looked = {false};
        each(helper, () -> {
            if (Hops.stands(level, c.position())) high[0] = Math.max(high[0], c.getY());
            slid[0] |= c.act() == Acts.SLIDE;
            looked[0] |= c.freed() && c.act() == Acts.LOOK;
        });
        after(helper, 5, () -> check(helper, c.play(level, YardChild.Play.SLIDE), "she should find it"));
        then(helper, () -> helper.getTick() > 10 && c.playing() == null, () -> {
            check(helper, slid[0] && Math.abs(high[0] - top) < 0.01, "she should have been to the top, not only " + high[0]);
            check(helper, c.freed(), "she should be out of her block");
            check(helper, level.getBlockState(at.offset(-2, 1, 0)).is(Yard.PLINTH.get()), "which should be at the foot");
            check(helper, c.position().distanceTo(on(at, -2, 0, 0)) < 2.1 && c.getY() == at.getY() + 1, "with her beside it, not at " + c.position());
            Vec3 block = on(at, -2, 0, 0).subtract(c.position()).normalize();
            check(helper, looked[0] && Vec3.directionFromRotation(0, c.getYRot()).dot(block) > 0.95, "looking back at it, not to " + c.getYRot());
            slid[0] = false;
            check(helper, c.play(level, YardChild.Play.SLIDE), "her block shouldn't be in the way of the slide");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, slid[0] && c.position().distanceTo(on(at, -1, 0, 0)) < 0.01, "she should be at the foot again, not at " + c.position());
                c.discard();
                helper.succeed();
            });
        });
    }

    /** Put on the second step when she's this far along from the ground before the first. */
    private static void blocked(GameTestHelper helper, BlockPos at, double past) {
        ServerLevel level = helper.getLevel();
        slabs(level, at);
        YardChild c = Yard.child(level, on(at, -4, 0, 2), 0, false, null);
        Vec3 home = c.position();
        watch(helper, c, false);
        boolean[] looked = {false}, put = {false};
        after(helper, 5, () -> check(helper, c.play(level, YardChild.Play.SLIDE), "she should find it"));
        // 0.5: she's on the first step. More: she has left it.
        then(helper, () -> past > 0.5 ? c.getX() > at.getX() + 1 + past : c.position().distanceTo(on(at, 1, 0.5, 0)) < 0.01, () -> {
            set(level, at, 2, 2, 0, Blocks.STONE_BRICKS);
            put[0] = true;
        });
        each(helper, () -> looked[0] |= put[0] && c.act() == Acts.LOOK);
        then(helper, () -> put[0] && c.playing() == null, () -> {
            check(helper, looked[0], "she should have looked at it");
            check(helper, !c.freed() && c.position().distanceTo(home) < 0.01, "she should be home, not at " + c.position());
            c.discard();
            helper.succeed();
        });
    }

    private static void buried(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        slabs(level, at);
        YardChild c = Yard.child(level, on(at, -4, 0, 2), 0, false, null);
        Vec3 home = c.position();
        after(helper, 5, () -> check(helper, c.play(level, YardChild.Play.SLIDE), "she should find it"));
        then(helper, () -> c.position().distanceTo(on(at, 2, 1, 0)) < 0.01, () -> {
            set(level, at, 2, 2, 0, Blocks.STONE_BRICKS);
            after(helper, 2, () -> {
                check(helper, !c.inside() && c.position().distanceTo(home) < 0.01, "she should be home at once, not at " + c.position());
                // And with a block on that too, as near as there's room.
                level.setBlock(BlockPos.containing(home), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                after(helper, 2, () -> {
                    check(helper, !c.inside() && Hops.stands(level, c.position()) && c.position().distanceTo(home) < 2, "she should be beside it, not at " + c.position());
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void dropped(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, 0, Blocks.STONE_BRICKS);
        YardChild c = Yard.child(level, on(at, 0, 1, 0), 0, true, null);
        watch(helper, c, false);
        after(helper, 5, () -> set(level, at, 0, 1, 0, Blocks.AIR));
        after(helper, 40, () -> {
            check(helper, c.getY() == at.getY() + 1 && Hops.stands(level, c.position()), "she should be on the ground, not at " + c.position());
            c.discard();
            helper.succeed();
        });
    }

    private static void butts(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, 0, Blocks.CHISELED_STONE_BRICKS);
        YardChild sits = Yard.child(level, on(at, 3, 0, 2), 0, true, null), horned = Yard.child(level, on(at, -4, 0, 1), 0, false, Part.HORNS);
        watch(helper, sits, false);
        watch(helper, horned, false);
        Vec3 top = on(at, 0, 1, 0);
        boolean[] tumbled = {false};
        each(helper, () -> tumbled[0] |= sits.act() == Acts.TUMBLE);
        after(helper, 5, () -> check(helper, sits.play(level, YardChild.Play.PERCH), "she should find the perch"));
        then(helper, () -> sits.position().distanceTo(top) < 0.01 && sits.act() == Acts.LOOK, () -> {
            check(helper, horned.play(level, YardChild.Play.BUTT), "the other should see her on it");
            then(helper, () -> horned.playing() == null, () -> {
                check(helper, tumbled[0], "she should have been knocked off");
                after(helper, YardChild.TUMBLES, () -> {
                    check(helper, sits.getY() == at.getY() + 1 && sits.act() != Acts.TUMBLE && sits.getHealth() == sits.getMaxHealth(), "and be up again and unhurt, at " + sits.position());
                    double side = (sits.getX() - top.x) * (horned.getX() - top.x) + (sits.getZ() - top.z) * (horned.getZ() - top.z);
                    check(helper, side < 0, "on the far side");
                    sits.discard();
                    horned.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void game(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, 0, 0, 0), 0, true, null);
        watch(helper, c, false);
        int[] then = {0};
        boolean[] cut = {false};
        then(helper, () -> helper.getTick() > 3, () -> {
            check(helper, c.free(), "she should be free, not at " + c.playing() + " with act " + c.act() + ", in the air " + c.airborne() + ", alive " + c.isAlive());
            check(helper, c.starts(List.of(Steps.doing(Acts.AIM, 10, on(at, 5, 0, 0)), Steps.goTo(on(at, 5, 0, 0)), Steps.then(() -> then[0]++)), () -> cut[0] = true) && !c.free(), "she should start");
            then(helper, () -> c.playing() == null, () -> {
                check(helper, then[0] == 1 && !cut[0] && c.position().distanceTo(on(at, 5, 0, 0)) < 0.01, "she should have gone there and been told so, once");
                c.starts(List.of(Steps.hopTo(on(at, 11, 5, 0)), Steps.then(() -> then[0]++)), () -> cut[0] = true);
                then(helper, () -> c.playing() == null, () -> {
                    check(helper, then[0] == 1 && cut[0], "up in the air with no way there, so it should be cut short");
                    c.discard();
                    helper.succeed();
                });
            });
        });
    }

    private static void safe(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = Yard.child(level, on(at, 0, 0, 0), 0, false, null);
        Vec3 was = c.position();
        after(helper, 3, () -> {
            check(helper, !c.hurtServer(level, level.damageSources().lava(), 100) && c.getHealth() == c.getMaxHealth(), "nothing hurts her");
            c.push(1, 1, 1);
            c.knockback(3, 1, 1, level.damageSources().generic(), 1);
            after(helper, 5, () -> {
                check(helper, c.position().equals(was), "nor shoves her");
                c.kill(level);
                after(helper, 3, () -> {
                    check(helper, c.isRemoved(), "but a command can take her away");
                    helper.succeed();
                });
            });
        });
    }
}
