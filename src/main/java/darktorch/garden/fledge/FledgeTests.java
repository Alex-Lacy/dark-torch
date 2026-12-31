package darktorch.garden.fledge;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That a bird let go comes home once, whatever happens on the way: one record, and never two bodies. */
final class FledgeTests {
    private FledgeTests() {}

    /** How far off a bird is let go, well out of its owner's sight of home; and how much of the world round home and round there is kept running. */
    static final int AWAY = 200, ROUND_HOME = 48, ROUND_AWAY = 16;
    /** Long enough for a climb, a flight in, and the seconds they wait for. */
    private static final int LONG = 1400;

    private static int n;

    static void register(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        add(event, "let_go_at_home_it_flies_in", FledgeTests::flownIn);
        add(event, "let_go_far_off_and_beaten_home_it_flies_in", FledgeTests::beaten);
        add(event, "first_home_it_is_found_on_its_perch", FledgeTests::first);
        add(event, "a_restart_keeps_it_flying", FledgeTests::restart);
        add(event, "its_owner_dying_changes_nothing", FledgeTests::death);
        add(event, "its_owner_leaving_the_game_stops_the_count", FledgeTests::left);
        add(event, "matching_again_makes_no_second_body", FledgeTests::again);
        add(event, "a_body_without_a_record_goes", FledgeTests::unrecorded);
        add(event, "a_name_nobody_knows_reads_as_plain", FledgeTests::unknown);
        FledgeLoopTests.register(event);
        FledgePlayTests.register(event);
        FledgeLifeTests.register(event);
        FledgePageTests.register(event);
        FledgeHomeTests.register(event);
        FledgeDeepTests.register(event);
        FledgeHandsTests.register(event);
        FledgeLessonTests.register(event);
    }

    static void add(RegisterGameTestsEvent event, String name, Consumer<GameTestHelper> body) {
        // One at a time: a restart puts everybody's records back.
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_fledge_" + n++));
        String id = "garden_fledge_" + name;
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), LONG, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The loft's game tests are registered in code");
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
            return Component.literal("Dark Torch: " + name);
        }
    }

    /** A trip that gives these marks. */
    static Trip trip(Marks m) {
        Trip t = new Trip();
        t.committed = true;
        t.force(m.down());
        t.hits = m.crown() == Crown.CAP ? Numbers.CAP_HITS : m.crown() == Crown.SHARD ? Numbers.SHARD_HITS : 0;
        t.died = m.crown() == Crown.CROOKED;
        t.gone[m.wings().ordinal()] = 1000;
        t.did(m.tail());
        return t;
    }

    /** An owner with a home, one flier on their back, and somebody counting its bodies every tick. */
    static final class Scene {
        final GameTestHelper helper;
        final ServerLevel level;
        final MinecraftServer server;
        final BlockPos home;
        ServerPlayer owner;
        final java.util.UUID bird;
        final List<BlockPos> placed = new ArrayList<>();
        boolean climbed, flewIn;
        /** How far from home it was when it was first seen flying in. */
        double seenAt;

        Scene(GameTestHelper helper) {
            this.helper = helper;
            // What birds do of themselves is tested by itself.
            Life.on = false;
            FledgeBird.saysWhatBlocks = true;
            level = helper.getLevel();
            server = level.getServer();
            // However long the tests before this took, it's day: birds go to their perches at dusk.
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set noon");
            // Whoever a test before this left standing about would be somebody for the birds to be seen by.
            for (ServerPlayer left : List.copyOf(server.getPlayerList().getPlayers())) server.getPlayerList().remove(left);
            home = helper.absolutePos(new BlockPos(1, 1, 1));
            running(home, ROUND_HOME, true);
            running(home.east(AWAY), ROUND_AWAY, true);
            owner = helper.makeMockServerPlayerInLevel();
            owner.connection.markClientLoaded();
            goHome();
            loft().home = GlobalPos.of(level.dimension(), home);
            bird = loft().add(Stage.FLIER, Where.CARRIED).id;
            lofts().sling(owner);
            helper.onEachTick(this::watch);
        }

        Lofts lofts() {
            return Lofts.of(server);
        }

        Loft loft() {
            return lofts().loft(owner.getUUID());
        }

        Bird bird() {
            Bird b = loft().bird(bird);
            check(b != null, "its record is gone");
            return b;
        }

        /** Counted in the world itself, not in what Lofts thinks is there. */
        List<FledgeBird> bodies() {
            List<FledgeBird> out = new ArrayList<>();
            for (ServerLevel l : server.getAllLevels()) for (Entity e : l.getAllEntities()) if (e instanceof FledgeBird b && bird.equals(b.bird) && !b.isRemoved()) out.add(b);
            return out;
        }

        void watch() {
            List<FledgeBird> now = bodies();
            check(now.size() < 2, "there were " + now.size() + " bodies at once");
            for (FledgeBird b : now) {
                climbed |= b.act() == Act.CLIMB;
                // Where nothing is in its way it's first seen far out, flying in. Where something is (the tests beside this one build things), it's first seen already over the loft, going round.
                if ((b.act() == Act.FLY_IN || b.circles()) && !flewIn) {
                    flewIn = true;
                    seenAt = b.position().distanceTo(Vec3.atBottomCenterOf(home));
                }
            }
        }

        void goHome() {
            owner.snapTo(Vec3.atBottomCenterOf(home));
        }

        /** The first tests of a run may find it still dawn, and what birds do by day they don't do then. */
        void noon() {
            server.clockManager().setTotalTicks(level.dimensionType().defaultClock().orElseThrow(), 6000);
            level.updateSkyBrightness();
            check(level.isBrightOutside(), "it should be day");
        }

        void goAway() {
            owner.snapTo(Vec3.atBottomCenterOf(home.east(AWAY)));
        }

        void letGo() {
            check(lofts().release(owner, bird()), "it couldn't be let go");
            check(bird().where == Where.FLYING && bird().flightLeft >= Numbers.FLIGHT_SECONDS_LEAST * 20, "let go, it should be flying");
            check(owner.getData(Fledge.SLING).flier() == null, "let go, it's still drawn on the back");
        }

        /** One record, at home, and one body, sitting on its perch. */
        void home(boolean unseen) {
            check(loft().birds.size() == 1, "there are " + loft().birds.size() + " records");
            Bird b = bird();
            check(b.where == Where.NEST, "its record says " + b.where);
            check(b.changedUnseen == unseen, "changedUnseen is " + b.changedUnseen);
            List<FledgeBird> now = bodies();
            check(now.size() == 1, "there are " + now.size() + " bodies");
            check(now.getFirst().act() == (unseen ? Act.SLEEP : Act.SIT) && now.getFirst().position().distanceTo(loft().seat(level, b).at()) < 0.05, "it isn't on its perch");
        }

        void check(boolean right, String wrong) {
            if (!right) throw helper.assertionException(Component.literal(wrong));
        }

        /** What a restart does: every record written and read again, and every body gone. */
        void saveAndRead() {
            Lofts before = lofts();
            Tag saved = Lofts.CODEC.encodeStart(NbtOps.INSTANCE, before).getOrThrow();
            server.overworld().getDataStorage().set(Lofts.TYPE, Lofts.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow());
            Lofts.discard(owner.getUUID());
            Lofts.forget();
            check(lofts() != before, "the records weren't read back");
        }

        /** Sets a block of the loft down the way a player does. */
        BlockPos place(LoftBlock block, BlockPos at) {
            BlockState state = block.defaultBlockState();
            level.setBlock(at, state, Block.UPDATE_ALL);
            block.setPlacedBy(level, at, state, owner, ItemStack.EMPTY);
            placed.add(at);
            return at;
        }

        private static final int FLOOR = 6;

        /** A home with a nest box, no stray, and no bird but those a test adds. */
        BlockPos box() {
            loft().home = null;
            loft().birds.clear();
            // Something to stand on.
            for (BlockPos at : BlockPos.betweenClosed(home.offset(-FLOOR, -1, -FLOOR), home.offset(FLOOR, -1, FLOOR))) {
                if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) continue;
                level.setBlock(at, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                placed.add(at.immutable());
            }
            place(Fledge.NEST_BOX.get(), home);
            loft().strayIn = -1;
            return home;
        }

        NestBox nestBox(BlockPos at) {
            return (NestBox) level.getBlockEntity(at);
        }

        /** Uses a block with an empty hand. */
        void use(BlockPos at) {
            level.getBlockState(at).useWithoutItem(level, owner, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        }

        /** An egg on the back, on a trip that gives these. */
        Bird egg(Marks marks) {
            Bird egg = loft().add(Stage.EGG, Where.CARRIED);
            loft().trip = trip(marks);
            return egg;
        }

        Bird add(Stage stage, Marks marks) {
            Bird b = loft().add(stage, Where.NEST);
            b.marks = marks;
            return b;
        }

        void second() {
            lofts().second(owner, loft());
        }

        /** The bodies this owner has, counted in the world itself. */
        List<FledgeBird> all() {
            List<FledgeBird> out = new ArrayList<>();
            for (ServerLevel l : server.getAllLevels()) for (Entity e : l.getAllEntities()) if (e instanceof FledgeBird b && owner.getUUID().equals(b.owner) && !b.isRemoved()) out.add(b);
            return out;
        }

        void done() {
            server.getPlayerList().remove(owner);
            check(all().isEmpty(), "a body stayed when its owner left");
            for (BlockPos at : placed) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            loft().birds.clear();
            running(home, ROUND_HOME, false);
            running(home.east(AWAY), ROUND_AWAY, false);
            helper.succeed();
        }

        /** Keeps the chunks round a place running, and waits until they are, or lets them go. The server goes through hundreds of ticks while a chunk loads. */
        private void running(BlockPos at, int round, boolean on) {
            int x0 = at.getX() - round >> 4, x1 = at.getX() + round >> 4, z0 = at.getZ() - round >> 4, z1 = at.getZ() + round >> 4;
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.setChunkForced(x, z, on);
            if (!on) return;
            for (int x = x0 - 2; x <= x1 + 2; x++) for (int z = z0 - 2; z <= z1 + 2; z++) level.getChunk(x, z);
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.waitForEntities(new ChunkPos(x, z), 0);
            long late = System.nanoTime() + 20_000_000_000L;
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
                while (!level.isPositionEntityTicking(new BlockPos(x * 16 + 8, at.getY(), z * 16 + 8)) && System.nanoTime() < late)
                    if (!level.getChunkSource().pollTask()) LockSupport.parkNanos(200_000);
        }
    }

    /** Let go with its owner standing at home: it climbs away, and then comes in from far out. */
    private static void flownIn(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.letGo();
        helper.runAfterDelay(780, () -> {
            s.check(s.climbed, "it was never seen climbing");
            s.check(s.flewIn && s.seenAt > 25, "it was first seen flying in from " + s.seenAt);
            s.home(false);
            s.done();
        });
    }

    /** Let go 200 blocks off, with its owner home before it. */
    private static void beaten(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.letGo();
        helper.runAfterDelay(120, () -> {
            s.check(s.climbed && s.bodies().isEmpty(), "it should have climbed out of sight");
            s.check(s.bird().where == Where.FLYING && s.bird().flightLeft > 0, "it should still be flying");
            s.goHome();
        });
        helper.runAfterDelay(780, () -> {
            s.check(s.flewIn && s.seenAt > 25, "it was first seen flying in from " + s.seenAt);
            s.home(false);
            s.done();
        });
    }

    private static void first(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.letGo();
        s.bird().flightLeft = 0;
        helper.runAfterDelay(120, () -> {
            s.check(s.bird().where == Where.FLYING && s.bodies().isEmpty(), "nobody is home to see it yet");
            // Home, but not so close that it wakes.
            s.owner.snapTo(Vec3.atBottomCenterOf(s.home.east(Numbers.WAKE_BLOCKS * 2)));
        });
        helper.runAfterDelay(160, () -> {
            s.check(!s.flewIn, "it was home already and shouldn't fly in");
            s.home(true);
            s.goHome();
        });
        helper.runAfterDelay(170, () -> s.check(s.bodies().getFirst().act() == Act.STRETCH, "it should show them a wing"));
        helper.runAfterDelay(220, () -> {
            s.home(false);
            s.done();
        });
    }

    /** The records saved and read back while it's in the air, and every body gone. */
    private static void restart(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.letGo();
        helper.runAfterDelay(30, () -> {
            long left = s.bird().flightLeft;
            s.saveAndRead();
            s.check(s.loft().birds.size() == 1 && s.bird().where == Where.FLYING, "one bird should still be flying");
            s.check(s.bird().flightLeft == left && left > 0, "it had " + left + " ticks to go, and now " + s.bird().flightLeft);
            s.check(s.bodies().isEmpty(), "no body outlives a restart");
            s.goHome();
        });
        helper.runAfterDelay(700, () -> {
            s.check(s.flewIn, "it should have flown in");
            s.home(false);
            s.done();
        });
    }

    /** Killed and brought back by the game itself, with the bird still climbing. */
    private static void death(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.loft().add(Stage.EGG, Where.CARRIED);
        s.letGo();
        helper.runAfterDelay(30, () -> {
            s.owner.kill(s.level);
            s.check(s.owner.isDeadOrDying(), "its owner should be dead");
            s.owner = s.server.getPlayerList().respawn(s.owner, false, Entity.RemovalReason.KILLED);
            s.check(s.owner.getData(Fledge.SLING).hasEgg(), "the egg on the back should come through death");
            s.check(s.bird().where == Where.FLYING, "it should still be flying");
            s.goHome();
        });
        helper.runAfterDelay(760, () -> {
            s.check(s.loft().carried(Stage.EGG) != null, "the egg should still be carried");
            s.loft().birds.removeIf(b -> b.stage == Stage.EGG);
            s.home(false);
            s.done();
        });
    }

    /** With nobody online for it, it gets no nearer, and shows no body. */
    private static void left(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.letGo();
        long[] left = new long[1];
        helper.runAfterDelay(30, () -> {
            left[0] = s.bird().flightLeft;
            s.server.getPlayerList().remove(s.owner);
            s.check(s.bodies().isEmpty(), "its body stayed when its owner left");
        });
        helper.runAfterDelay(130, () -> {
            s.check(s.bird().where == Where.FLYING && s.bird().flightLeft == left[0], "it went on without its owner");
            s.check(s.bodies().isEmpty(), "it has a body with its owner gone");
            s.done();
        });
    }

    private static void again(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.bird().where = Where.NEST;
        for (int i = 0; i < 10; i++) s.lofts().reconcile(s.owner);
        s.home(false);
        FledgeBird body = s.bodies().getFirst();
        s.check(!body.hurtServer(s.level, s.level.damageSources().generic(), 100) && body.isAlive(), "it was hurt");
        s.check(!body.shouldBeSaved(), "it would be saved");
        // Two bodies on purpose, within one tick: one of them goes.
        FledgeBird second = FledgeBird.of(s.level, s.owner.getUUID(), s.bird());
        second.sit(s.loft().seat(s.level, s.bird()), false);
        Lofts.put(s.level, second);
        s.check(s.bodies().size() == 2, "the second body should be there to begin with");
        s.lofts().reconcile(s.owner);
        s.home(false);
        s.goAway();
        helper.runAfterDelay(30, () -> {
            s.check(s.bodies().isEmpty() && s.bird().where == Where.NEST, "with its owner away there should be a record and no body");
            s.goHome();
        });
        helper.runAfterDelay(60, () -> {
            s.home(false);
            s.done();
        });
    }

    private static void unrecorded(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.bird().where = Where.NEST;
        helper.runAfterDelay(30, () -> {
            s.home(false);
            s.loft().birds.clear();
        });
        helper.runAfterDelay(60, () -> {
            s.check(s.bodies().isEmpty(), "its body outlived its record");
            s.done();
        });
    }

    private static void unknown(GameTestHelper helper) {
        Bird b = new Bird(java.util.UUID.randomUUID(), Stage.FLIER, Where.NEST, 3);
        b.marks = new Marks(Down.EMBER, Crown.HALO, Wings.THREE, Tail.STREAMER, Down.FROST);
        CompoundTag saved = (CompoundTag) Bird.CODEC.encodeStart(NbtOps.INSTANCE, b).getOrThrow();
        Bird same = Bird.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        if (!same.marks.equals(b.marks) || !Marks.unpacked(b.marks.packed()).equals(b.marks) || same.order != 3) throw helper.assertionException(Component.literal("it came back as " + same.marks));
        saved.putString("tail", "a_tail_from_another_version");
        Marks read = Bird.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().marks;
        if (read.tail() != Tail.STUB || read.down() != Down.EMBER) throw helper.assertionException(Component.literal("it was read as " + read));
        helper.succeed();
    }
}
