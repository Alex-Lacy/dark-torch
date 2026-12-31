package darktorch.garden.yard;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Yard's games: how the hoop rolls, what the rings count, what she does with your shots, and that nobody moves in Statues while they're seen. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class YardToysTests {
    private YardToysTests() {}

    /** Far from anybody else's tests, the Yard's own too, each on a floor of its own. */
    private static final int X = 56000, Y = 120, Z = 58000, APART = 96;
    private static int n;

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        YardChild.bores = 100;
        add(event, "hoop_comes_off_a_wall_and_goes_through_a_gate", 200, YardToysTests::bounces);
        add(event, "hoop_goes_where_you_look_and_down_a_step", 300, YardToysTests::rolls);
        add(event, "gates_are_found_and_only_gates", 60, YardToysTests::gates);
        add(event, "hoop_game_leaves_out_who_never_touches_it", 3000, YardToysTests::leftOut);
        add(event, "hoop_game_with_a_player", 3000, YardToysTests::rally);
        add(event, "hoop_game_copies_a_banked_shot", 3000, YardToysTests::banks);
        add(event, "hoop_game_follows_a_moved_post", 1200, YardToysTests::moved);
        add(event, "hoop_game_between_two_children", 4000, YardToysTests::two);
        add(event, "hoop_from_further_back_with_practice", 2400, YardToysTests::practised);
        add(event, "hoop_silly_runs_after_it", 3000, YardToysTests::chases);
        add(event, "hoop_game_started_by_herself", 4000, YardToysTests::herself);
        add(event, "a_child_who_watches_three_times_learns_it", 400, YardToysTests::learns);
        add(event, "statues_never_move_while_seen", 3000, YardToysTests::unseen);
        add(event, "statues_caught_in_the_air_sit_out", 1600, YardToysTests::caught);
        add(event, "statues_among_themselves", 3000, YardToysTests::among);
        add(event, "statues_start_with_your_face_to_a_post", 200, YardToysTests::crouch);
        YardPlaysTests.register(event);
        YardFieldTests.register(event);
        YardFloorTests.register(event);
        YardDayTests.register(event);
        YardSchoolTests.register(event);
        YardFoundersTests.register(event);
        YardJobsTests.register(event);
        YardTwoTests.register(event);
        YardLongDayTests.register(event);
    }

    static void add(RegisterGameTestsEvent event, String name, int ticks, BiConsumer<GameTestHelper, BlockPos> body) {
        BlockPos at = new BlockPos(X + APART * n++, Y, Z);
        String id = "garden_yard_toys_" + name;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id(id));
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, h -> {
            ground(h.getLevel(), at);
            List<Runnable> all = new ArrayList<>();
            EACH.put(h, all);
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
            return Component.literal("The Yard's games: " + name);
        }
    }

    /** A bare floor, with every chunk of it running. */
    private static void ground(ServerLevel level, BlockPos at) {
        int x0 = at.getX() - 24 >> 4, x1 = at.getX() + 24 >> 4, z0 = at.getZ() - 24 >> 4, z1 = at.getZ() + 24 >> 4;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.setChunkForced(x, z, true);
        for (int x = x0 - 2; x <= x1 + 2; x++) for (int z = z0 - 2; z <= z1 + 2; z++) level.getChunk(x, z);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.waitForEntities(new ChunkPos(x, z), 0);
        long late = System.nanoTime() + 20_000_000_000L;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
            while (!level.isPositionEntityTicking(new BlockPos(x * 16 + 8, Y, z * 16 + 8)) && System.nanoTime() < late) if (!level.getChunkSource().pollTask()) LockSupport.parkNanos(200_000);
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-20, 1, -20), at.offset(20, 5, 20))) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-20, 0, -20), at.offset(20, 0, 20))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        level.getEntities((net.minecraft.world.entity.Entity) null, AABB.encapsulatingFullBlocks(at.offset(-24, -4, -24), at.offset(24, 12, 24)), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
    }

    static void set(ServerLevel level, BlockPos at, int x, int y, int z, Block block) {
        level.setBlock(at.offset(x, y, z), block.defaultBlockState(), 3);
    }

    static void check(GameTestHelper helper, boolean right, String wrong) {
        if (!right) throw helper.assertionException(Component.literal(wrong));
    }

    static Vec3 on(BlockPos at, double x, double y, double z) {
        return new Vec3(at.getX() + 0.5 + x, at.getY() + 1 + y, at.getZ() + 0.5 + z);
    }

    /** What each test does every tick. The game's own list can't be added to while it's being gone through. */
    private static final Map<GameTestHelper, List<Runnable>> EACH = new HashMap<>();

    static void each(GameTestHelper helper, Runnable what) {
        EACH.get(helper).add(what);
    }

    static void after(GameTestHelper helper, int ticks, Runnable what) {
        int[] t = {0};
        then(helper, () -> ++t[0] >= ticks, what);
    }

    static void then(GameTestHelper helper, BooleanSupplier when, Runnable what) {
        boolean[] done = {false};
        each(helper, () -> {
            if (done[0] || !when.getAsBoolean()) return;
            done[0] = true;
            what.run();
        });
    }

    /** Two fences with a gap of two between them, east to west: at x -1 and 2, so that its middle is at half. */
    static Gate gate(ServerLevel level, BlockPos at) {
        set(level, at, -1, 1, 0, Blocks.OAK_FENCE);
        set(level, at, 2, 1, 0, Blocks.OAK_FENCE);
        return Gate.at(level, at.offset(-1, 1, 0));
    }

    @SuppressWarnings("removal")
    static ServerPlayer player(GameTestHelper helper, Vec3 at) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    static void looks(ServerPlayer p, Vec3 at) {
        Vec3 way = at.subtract(p.position());
        p.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        p.setYHeadRot(p.getYRot());
        p.setXRot(0);
    }

    static void gone(ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
    }

    static YardChild child(ServerLevel level, Vec3 at, Temperament is) {
        YardChild c = Yard.child(level, at, 0, true, null);
        c.temperament(is);
        return c;
    }

    // ---- The hoop ----

    private static void bounces(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        for (int z = 2; z <= 8; z++) for (int y = 1; y <= 2; y++) set(level, at, 5, y, z, Blocks.STONE_BRICKS);
        // From the wall's own side of a mirror: it's slower one way after, so it's worked out as she would.
        Vec3 stands = on(at, 0, 0, 9);
        Aim.Shot s = Aim.bank(level, gate, stands, new Roll.Bounce(on(at, 4.29, 0, 5), Direction.Axis.X, at.offset(5, 1, 5)));
        check(helper, s != null, "there should be a way in off the wall");
        RollingHoop hoop = RollingHoop.put(level, s.from(), null);
        hoop.rolls(s.speed());
        boolean[] east = {false};
        double[] most = {0};
        each(helper, () -> {
            east[0] |= !hoop.flat() && hoop.roll().speed().x < 0;
            most[0] = Math.max(most[0], hoop.getX());
        });
        then(helper, hoop::flat, () -> {
            Roll r = hoop.roll();
            int in = gate.passed(r.way, 1);
            check(helper, in > 0 && hoop.getZ() < at.getZ(), "it should have gone in, not stopped at " + hoop.position());
            check(helper, east[0] && Aim.banked(gate, r, in) != null && Math.abs(most[0] - (at.getX() + 4.8)) < 0.2, "off the wall, not from " + most[0]);
            check(helper, hoop.position().distanceTo(s.tried(level).at) < 0.01, "just where it was worked out to go");
            hoop.discard();
            helper.succeed();
        });
    }

    private static void rolls(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        // A step up at the west, a block high.
        for (int x = -12; x <= 0; x++) for (int z = -2; z <= 2; z++) set(level, at, x, 1, z, Blocks.STONE);
        ServerPlayer p = player(helper, on(at, -6, 1, 0));
        RollingHoop hoop = RollingHoop.put(level, on(at, -5, 1, 0), null);
        looks(p, on(at, 0, 1, 0));
        p.attack(hoop);
        then(helper, () -> hoop.roll() != null && hoop.flat(), () -> {
            check(helper, Math.abs(hoop.getZ() - at.getZ() - 0.5) < 0.01 && hoop.getY() == at.getY() + 1, "it should be down the step and straight on, not at " + hoop.position());
            double far = hoop.getX() - on(at, -5, 0, 0).x;
            check(helper, far > 8 && far < 13, "about ten blocks on, not " + far);
            check(helper, !hoop.isRemoved(), "and not hurt");
            hoop.discard();
            gone(p);
            helper.succeed();
        });
    }

    private static void gates(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate g = gate(level, at);
        check(helper, g != null && g.gap() == 2 && g.along() == Direction.EAST && g.middle().distanceTo(on(at, 0.5, 0, 0)) < 0.01, "a gate of two, not " + g);
        check(helper, Gate.round(level, on(at, 0, 0, 3), 14).equals(List.of(g)), "and only that");
        set(level, at, 0, 1, 2, Blocks.STONE);
        check(helper, Gate.round(level, on(at, 0, 0, 3), 14).isEmpty(), "none with something in front of it");
        set(level, at, 0, 1, 2, Blocks.AIR);
        set(level, at, 2, 1, 0, Blocks.AIR);
        set(level, at, 4, 1, 0, Blocks.COBBLESTONE_WALL);
        check(helper, Gate.round(level, on(at, 0, 0, 3), 14).isEmpty(), "none with a gap of four");
        set(level, at, 3, 1, 0, Blocks.COBBLESTONE_WALL);
        check(helper, Gate.round(level, on(at, 0, 0, 3), 14).size() == 1, "one with a gap of three");
        // Faster than the gap is wide, it still goes through it.
        check(helper, g.passed(List.of(on(at, 0, 0, 9), on(at, 1, 0, -9)), 1) == 1 && g.passed(List.of(on(at, 0, 0, 9), on(at, 9, 0, -9)), 1) < 0, "the way is what counts");
        helper.succeed();
    }

    // ---- The game ----

    /** She starts, sends it back, and then: one in, one further off, and a miss. */
    private static void rally(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        YardChild c = child(level, on(at, 3, 0, 3), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, 0.5, 0, 7));
        // Tapping a post is what brings her over.
        after(helper, 5, () -> {
            check(helper, HoopGame.asked(level, at.offset(2, 1, 0), p), "she should come");
            HoopGame g = HoopGame.of(c);
            g.sure = false;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS, () -> {
                check(helper, g.rings() == 0, "she missed, so there should be no ring");
                double far = g.hoop().position().distanceTo(p.position());
                check(helper, far < 1, "it should have stopped at your feet, not " + far + " off");
                check(helper, !c.wears(Part.HOOP), "and she shouldn't have it any more");
                Vec3 lies = g.hoop().position();
                p.snapTo(lies.x, lies.y, lies.z + 1, 0, 0);
                looks(p, gate.middle().add(p.position().subtract(lies).multiply(1, 0, 0)));
                Vec3 stood = p.position();
                p.attack(g.hoop());
                boolean[] high = {false};
                then(helper, () -> g.phase() == HoopGame.Phase.HERS, () -> {
                    check(helper, g.rings() == 1, "yours went in: a ring, not " + g.rings());
                    check(helper, level.getEntitiesOfClass(GateRing.class, AABB.ofSize(gate.middle(), 6, 4, 6)).size() == 1, "round the post");
                    then(helper, () -> g.phase() == HoopGame.Phase.HERS_ROLLS, () ->
                            check(helper, g.shot().from().distanceTo(stood) < 2.6, "she should go from where you stood, not " + g.shot().from()));
                    then(helper, () -> g.phase() == HoopGame.Phase.YOURS, () -> {
                        check(helper, g.rings() == 1, "her miss shouldn't have cost you it");
                        double off = g.hoop().position().distanceTo(gate.middle());
                        check(helper, Math.abs(off - 4) < 1.1, "one in, it should be a block further off than three, not " + off);
                        p.snapTo(g.hoop().getX(), g.hoop().getY(), g.hoop().getZ() + 1, 0, 0);
                        looks(p, p.position().add(8, 0, 1));
                        p.attack(g.hoop());
                        then(helper, () -> g.phase() == HoopGame.Phase.HERS, () -> {
                            check(helper, g.rings() == 0, "you missed, so they should all be off");
                            check(helper, g.missed() == 1, "and only yours are counted: " + g.missed());
                            g.finish();
                            check(helper, c.wears(Part.HOOP), "she should have her hoop back");
                            c.discard();
                            gone(p);
                            helper.succeed();
                        });
                    });
                });
            });
        });
    }

    private static void banks(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        for (int z = 1; z <= 9; z++) for (int y = 1; y <= 2; y++) set(level, at, 5, y, z, Blocks.STONE_BRICKS);
        YardChild c = child(level, on(at, -3, 0, 4), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        Vec3 stands = on(at, 0, 0, 8);
        ServerPlayer p = player(helper, stands);
        HoopGame g = HoopGame.start(level, c, gate, p);
        check(helper, g != null, "it should start");
        Roll.Bounce wall = new Roll.Bounce(on(at, 4.29, 0, 5), Direction.Axis.X, at.offset(5, 1, 5));
        List<Boolean> hers = new ArrayList<>();
        HoopGame.Phase[] was = {null};
        each(helper, () -> {
            HoopGame.Phase now = g.phase();
            if (now == was[0]) return;
            if (was[0] == HoopGame.Phase.HERS && now == HoopGame.Phase.HERS_ROLLS && g.rings() > 0) {
                check(helper, g.shot().wall() != null && Math.abs(g.shot().at().x - wall.at().x) < 0.6, "she should aim for the wall, not " + g.shot().at());
                hers.add(Aim.goesIn(level, gate, g.shot()));
                if (hers.size() == 4) {
                    check(helper, hers.getLast(), "she should have it by the fourth, one in four better each time: " + hers);
                    g.finish();
                    c.discard();
                    gone(p);
                    helper.succeed();
                }
            }
            if (now == HoopGame.Phase.YOURS) {
                // Wherever she has sent it, it's hit off the wall from the same place.
                p.snapTo(stands.x, stands.y, stands.z, 0, 0);
                Aim.Shot s = Aim.bank(level, gate, stands, wall);
                g.hoop().snapTo(s.from().x, s.from().y, s.from().z, 0, 0);
                g.struck(p);
                g.hoop().rolls(s.speed());
            }
            was[0] = g.phase();
        });
    }

    private static void moved(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        YardChild c = child(level, on(at, 0, 0, 5), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, 0, 0, 7));
        HoopGame g = HoopGame.start(level, c, gate, p);
        g.sure = true;
        then(helper, () -> c.act() == Acts.AIM, () -> {
            set(level, at, 2, 1, 0, Blocks.AIR);
            set(level, at, -3, 1, 0, Blocks.OAK_FENCE);
            then(helper, () -> g.phase() == HoopGame.Phase.HERS_ROLLS, () -> {
                check(helper, !g.gate().equals(gate) && g.gate().gap() == 1 && Math.abs(g.shot().at().x - on(at, -2, 0, 0).x) < 0.8, "she should aim at the new gap, not " + g.shot().at());
                then(helper, () -> g.phase() == HoopGame.Phase.BACK, () -> {
                    check(helper, g.rings() == 1, "and get it in");
                    g.finish();
                    c.discard();
                    gone(p);
                    helper.succeed();
                });
            });
        });
    }

    private static void two(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        gate(level, at);
        YardChild a = child(level, on(at, 1, 0, 4), Temperament.KIND), b = child(level, on(at, 1, 0, -5), Temperament.KIND);
        a.wear(Part.Place.HANDS, Part.HOOP, 1);
        b.wear(Part.Place.HANDS, Part.BELL, 2);
        Tricks.of(level.getServer()).learns(b.getUUID(), Tricks.HOOP);
        HoopGame g = HoopGame.start(level, a, null, null);
        g.sure = true;
        List<Vec3> from = new ArrayList<>();
        int[] most = {0};
        HoopGame.Phase[] was = {null};
        each(helper, () -> {
            if (g.phase() == HoopGame.Phase.HERS_ROLLS && was[0] != g.phase()) from.add(g.shot().from());
            was[0] = g.phase();
            most[0] = Math.max(most[0], g.rings());
        });
        then(helper, () -> HoopGame.of(a) == null, () -> {
            check(helper, most[0] == 8 && from.size() == 8, "eight there and back, not " + most[0] + " of " + from.size());
            check(helper, (from.get(0).z - at.getZ() - 0.5) * (from.get(1).z - at.getZ() - 0.5) < 0, "from either side");
            check(helper, a.wears(Part.HOOP) && b.wears(Part.BELL) && b.size(Part.Place.HANDS) == 2, "and each has her own thing back");
            a.discard();
            b.discard();
            helper.succeed();
        });
    }

    private static void practised(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        ServerPlayer p = player(helper, on(at, -6, 0, 4));
        Lives lives = Lives.of(level.getServer());
        Life l = lives.found(level, on(at, 1, 0, 4), p.getUUID(), true);
        l.temperament = Temperament.KIND;
        for (int i = 0; i < Part.LARGEST; i++) l.given(Part.HOOP);
        after(helper, 12, () -> {
            YardChild c = lives.body(l);
            c.dress(l);
            c.stops();
            HoopGame g = HoopGame.start(level, c, null, null);
            g.sure = true;
            then(helper, () -> g.phase() == HoopGame.Phase.HERS_ROLLS, () -> {
                double first = g.shot().from().distanceTo(gate.middle());
                g.finish();
                for (int i = Part.LARGEST; i < Part.MOST; i++) l.given(Part.HOOP);
                c.dress(l);
                // Again, from the same place.
                then(helper, c::stops, () -> {
                    HoopGame now = HoopGame.start(level, c, null, null);
                    now.sure = true;
                    then(helper, () -> now.phase() == HoopGame.Phase.HERS_ROLLS, () -> {
                        double far = now.shot().from().distanceTo(gate.middle());
                        check(helper, far > first + 1.5 && far < first + 3.5, "two and a quarter further off, or about it, not " + first + " and then " + far);
                        now.finish();
                        lives.forget(l);
                        gone(p);
                        helper.succeed();
                    });
                });
            });
        });
    }

    private static void chases(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        gate(level, at);
        YardChild a = child(level, on(at, 1, 0, 5), Temperament.SILLY), b = child(level, on(at, 1, 0, -5), Temperament.KIND);
        a.wear(Part.Place.HANDS, Part.HOOP, 1);
        Tricks.of(level.getServer()).learns(b.getUUID(), Tricks.HOOP);
        HoopGame g = HoopGame.start(level, a, null, null);
        g.sure = true;
        double[] from = {-1};
        int[] most = {0};
        boolean[] saw = {false, false};
        each(helper, () -> {
            most[0] = Math.max(most[0], g.rings());
            if (g.phase() == HoopGame.Phase.HERS_ROLLS && from[0] < 0) from[0] = a.position().distanceTo(g.gate().middle());
            if (from[0] < 0) return;
            saw[0] |= a.position().distanceTo(g.gate().middle()) < from[0] - 0.8;
            saw[1] |= saw[0] && a.act() == Acts.LAUGH;
        });
        then(helper, () -> HoopGame.of(a) == null, () -> {
            check(helper, saw[0] && saw[1], "she should have been after it, and laughed: " + saw[0] + saw[1]);
            check(helper, most[0] == 8, "and it's a game all the same, not " + most[0]);
            a.discard();
            b.discard();
            helper.succeed();
        });
    }

    /** Nobody has asked her to. */
    private static void herself(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        gate(level, at);
        YardChild c = child(level, on(at, 1, 0, 4), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        then(helper, () -> HoopGame.of(c) != null && HoopGame.of(c).phase() == HoopGame.Phase.HERS_ROLLS, () -> {
            check(helper, !c.wears(Part.HOOP), "it should be out of her hands");
            HoopGame.of(c).finish();
            check(helper, c.wears(Part.HOOP) && level.getEntitiesOfClass(RollingHoop.class, c.getBoundingBox().inflate(20)).isEmpty(), "and back in them after");
            c.discard();
            helper.succeed();
        });
    }

    private static void learns(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardChild c = child(level, on(at, 0, 0, 0), Temperament.KIND);
        Tricks t = Tricks.of(level.getServer());
        check(helper, !t.watches(c.getUUID(), "test") && !t.watches(c.getUUID(), "test") && t.watches(c.getUUID(), "test") && !t.knows(c.getUUID(), "test"), "three times");
        t.learns(c.getUUID(), "test");
        check(helper, t.knows(c.getUUID(), "test") && !t.watches(c.getUUID(), "test"), "and then she knows it");
        // And in the yard, watching another at it alone.
        gate(level, at.offset(0, 0, 8));
        YardChild a = child(level, on(at, 1, 0, 13), Temperament.KIND);
        a.wear(Part.Place.HANDS, Part.HOOP, 1);
        t.watches(c.getUUID(), Tricks.HOOP);
        t.watches(c.getUUID(), Tricks.HOOP);
        HoopGame g = HoopGame.start(level, a, null, null);
        g.sure = true;
        boolean[] fell = {false};
        each(helper, () -> fell[0] |= c.act() == Acts.TUMBLE);
        then(helper, () -> t.knows(c.getUUID(), Tricks.HOOP), () -> {
            check(helper, fell[0], "she should have fallen over trying it");
            g.finish();
            a.discard();
            c.discard();
            helper.succeed();
        });
    }

    // ---- Statues ----

    /** Nobody who's seen moves, till she has been caught in the air. */
    private static void watch(GameTestHelper helper, Statues s, ServerPlayer p) {
        Map<YardChild, Vec3> were = new HashMap<>();
        Map<YardChild, Boolean> seen = new HashMap<>();
        each(helper, () -> {
            for (Statues.Kid k : s.kids) {
                YardChild c = k.child;
                if (s.end() == null && s.on() && !k.caught && seen.getOrDefault(c, false)) check(helper, c.position().equals(were.get(c)), "she moved while she was seen, to " + c.position());
                were.put(c, c.position());
                seen.put(c, Statues.sees(c.level(), p, p.getLookAngle(), c));
            }
        });
    }

    private static List<YardChild> four(ServerLevel level, BlockPos at) {
        List<YardChild> all = new ArrayList<>();
        for (int i = 0; i < 4; i++) all.add(child(level, on(at, i * 2 - 3, 0, 2), Temperament.values()[i]));
        return all;
    }

    /** Looks round every two seconds for one. They get there all the same. */
    private static void unseen(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -7, Blocks.OAK_FENCE);
        List<YardChild> all = four(level, at);
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        looks(p, on(at, 0, 0, -9));
        after(helper, 5, () -> {
            Statues s = Statues.start(p);
            check(helper, s != null && s.kids.size() == 4, "all four should play");
            for (Statues.Kid k : s.kids) check(helper, k.mark.z > on(at, 0, 0, 3).z, "and line up well back, not at " + k.mark);
            watch(helper, s, p);
            int[] t = {0};
            each(helper, () -> {
                // Only when nobody's in the air, so that nobody's out.
                boolean up = s.kids.stream().anyMatch(k -> k.child.airborne());
                if (s.on() && ++t[0] % 60 >= 40 && (!up || t[0] % 60 > 40 && p.getYRot() == 0)) looks(p, on(at, 0, 0, 9));
                else looks(p, on(at, 0, 0, -9));
            });
            then(helper, () -> s.end() != null, () -> {
                check(helper, s.end() == Statues.End.THEY_WON, "they should have got there, not " + s.end());
                after(helper, 8, () -> {
                    check(helper, all.stream().anyMatch(c -> c.act() == Acts.CLAP), "and clap");
                    all.forEach(net.minecraft.world.entity.Entity::discard);
                    gone(p);
                    helper.succeed();
                });
            });
        });
    }

    private static void caught(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -7, Blocks.OAK_FENCE);
        List<YardChild> all = four(level, at);
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        looks(p, on(at, 0, 0, -9));
        after(helper, 5, () -> {
            Statues s = Statues.start(p);
            watch(helper, s, p);
            boolean[] wobbled = {false};
            int[] until = {0}, t = {0};
            Map<YardChild, Vec3> out = new HashMap<>();
            each(helper, () -> {
                t[0]++;
                for (Statues.Kid k : s.kids) {
                    wobbled[0] |= k.child.act() == Acts.WOBBLE;
                    if (k.out && s.end() == null) check(helper, out.computeIfAbsent(k.child, c -> c.position()).equals(k.child.position()), "she's out, and shouldn't move");
                }
                // Round as soon as there's somebody well off the ground.
                if (s.on() && t[0] > until[0] && s.kids.stream().anyMatch(k -> !k.out && k.child.getY() > at.getY() + 1.15)) until[0] = t[0] + 25;
                looks(p, on(at, 0, 0, t[0] < until[0] ? 9 : -9));
            });
            then(helper, () -> s.end() != null, () -> {
                check(helper, wobbled[0], "whoever was caught should have wobbled");
                check(helper, s.end() == Statues.End.YOU_WON && s.kids.size() == 4 && s.kids.stream().allMatch(k -> k.out), "all four should be out, and you should have won, not " + s.end());
                all.forEach(net.minecraft.world.entity.Entity::discard);
                gone(p);
                helper.succeed();
            });
        });
    }

    private static void among(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -7, Blocks.OAK_FENCE);
        List<YardChild> all = four(level, at);
        after(helper, 5, () -> {
            List<Step> game = Statues.choose(all.getFirst(), level);
            check(helper, game != null, "she should want to");
            all.getFirst().starts(game, null);
            // The rest have nothing better to do till she asks them.
            each(helper, () -> {
                if (Statues.of(all.getFirst()) == null) for (YardChild c : all.subList(1, 4)) if (c.playing() != null) c.stops();
            });
            then(helper, () -> Statues.of(all.getFirst()) != null, () -> {
                Statues s = Statues.of(all.getFirst());
                check(helper, s.kids.size() == 3, "with the other three, not " + s.kids.size());
                then(helper, () -> s.end() != null, () -> {
                    check(helper, s.end() != Statues.End.NOBODY, "somebody should have won");
                    all.forEach(net.minecraft.world.entity.Entity::discard);
                    helper.succeed();
                });
            });
        });
    }

    /** They're only standing there. She waits a little, once, and then plays by herself. */
    private static void leftOut(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at);
        YardChild c = child(level, on(at, 0, 0, 4), Temperament.BOLD);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, 0.5, 0, 6));
        after(helper, 5, () -> then(helper, () -> !c.airborne() && HoopGame.of(c) == null && HoopGame.start(level, c, gate, null) != null, () -> {
            HoopGame g = HoopGame.of(c);
            int[] waited = {0};
            each(helper, () -> {
                if (HoopGame.of(c) == g && g.phase() == HoopGame.Phase.YOURS) waited[0]++;
            });
            then(helper, () -> HoopGame.of(c) == null, () -> {
                check(helper, g.played() && waited[0] > 300 && waited[0] < 500 && HoopGame.rests(c), "she should have waited for them, but not for long: " + waited[0]);
                then(helper, () -> !c.airborne(), () -> {
                    HoopGame again = HoopGame.start(level, c, gate, null);
                    check(helper, again != null && !again.played(), "and leave them out of the next");
                    again.finish();
                    c.stops();
                    check(helper, HoopGame.asked(level, at.offset(-1, 1, 0), p) && HoopGame.of(c).played(), "till they ask");
                    HoopGame.of(c).finish();
                    c.discard();
                    gone(p);
                    helper.succeed();
                });
            });
        }));
    }

    private static void crouch(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 0, 1, -7, Blocks.OAK_FENCE);
        YardChild c = child(level, on(at, 0, 0, 2), Temperament.KIND);
        ServerPlayer p = player(helper, on(at, 0, 0, -6));
        looks(p, on(at, 0, 0, 9));
        p.setShiftKeyDown(true);
        p.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        after(helper, 3, () -> {
            for (int i = 0; i < 60; i++) Statues.crouches(p);
            check(helper, Statues.of(p) == null, "not with your back to it");
            looks(p, on(at, 0, 0, -9));
            for (int i = 0; i < Statues.HIDES - 1; i++) Statues.crouches(p);
            check(helper, Statues.of(p) == null, "not yet");
            Statues.crouches(p);
            Statues s = Statues.of(p);
            check(helper, s != null, "now");
            s.ends(Statues.End.NOBODY);
            c.discard();
            gone(p);
            helper.succeed();
        });
    }
}
