package darktorch.garden.goat;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What goats do by themselves, alone and in a flock. Registered only on a dedicated server, as {@link GoatTests} is. */
final class GoatHabitsTests {
    private GoatHabitsTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> KINDS = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    static void register(IEventBus modBus) {
        KINDS.register("garden_goat_habits_test", () -> Instance.CODEC);
        KINDS.register(modBus);
        modBus.addListener((RegisterGameTestsEvent e) -> {
            if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
            add(e, "goats_keep_their_own_time", 40, GoatHabitsTests::times);
            for (Mark mark : EnumSet.of(Mark.BURNED, Mark.BLASTED, Mark.DROWNED, Mark.FROZEN, Mark.SCULKED, Mark.FELL, Mark.WEBBED, Mark.MAULED, Mark.SHOT, Mark.THROWN, Mark.PRICKED, Mark.DARK, Mark.DIZZY, Mark.HUNGRY))
                add(e, "habit_" + mark.getSerializedName(), 700, h -> habit(h, mark));
            add(e, "some_marks_have_none", 100, GoatHabitsTests::none);
            add(e, "a_lick_takes_her_from_a_habit", 200, GoatHabitsTests::lick);
            add(e, "a_hand_stops_a_habit", 200, GoatHabitsTests::hand);
            add(e, "king_of_the_hill", 900, GoatHabitsTests::hill);
            add(e, "a_nap_ends_when_the_owner_comes", 900, GoatHabitsTests::nap);
            add(e, "the_fence_is_not_harmed", 900, GoatHabitsTests::chew);
            add(e, "they_pile_round_an_owner_who_died", 900, GoatHabitsTests::pile);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_habits_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_habits_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), name, body));
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The goats' habit tests are registered in code");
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
            return Component.literal("Scapegoats' habits: " + name);
        }
    }

    // ---- What they share ----

    /** A stone floor with steps, a fence and a wall on it, a player, and goats tied in the middle. All of it's taken away again. */
    private static final class Scene {
        private static final int WIDE = 7;
        final GameTestHelper helper;
        final MinecraftServer server;
        final ServerLevel level;
        final BlockPos post, top, fence;
        final ServerPlayer p;
        private final Set<BlockPos> set = new HashSet<>();
        private int waited;

        Scene(GameTestHelper helper) {
            this.helper = helper;
            level = helper.getLevel();
            server = level.getServer();
            // In the middle of its chunk, which is the only one that's sure to be running.
            BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
            post = new BlockPos((at.getX() & ~15) + 8, at.getY(), (at.getZ() & ~15) + 8);
            for (int x = -WIDE; x <= WIDE; x++) for (int z = -WIDE; z <= WIDE; z++) {
                block(post.offset(x, -1, z), Blocks.STONE);
                // The test's own walls would be in the way.
                for (int y = 0; y < 6; y++) level.setBlockAndUpdate(post.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
            // Two steps up, a fence, and a wall.
            block(post.offset(3, 0, 0), Blocks.STONE);
            block(post.offset(4, 0, 0), Blocks.STONE);
            top = post.offset(4, 1, 0);
            block(top, Blocks.STONE);
            fence = post.offset(-3, 0, 2);
            block(fence, Blocks.OAK_FENCE);
            for (int y = 0; y < 4; y++) block(post.offset(0, y, -5), Blocks.STONE);
            p = helper.makeMockServerPlayerInLevel();
            p.connection.markClientLoaded();
            p.setGameMode(GameType.SURVIVAL);
            stands(post.offset(0, 0, 5));
        }

        private void block(BlockPos at, Block what) {
            level.setBlockAndUpdate(at, what.defaultBlockState());
            set.add(at);
        }

        void stands(BlockPos at) {
            p.snapTo(Vec3.atBottomCenterOf(at));
            p.setOnGround(true);
        }

        Fold fold() {
            return Fold.of(server);
        }

        Kid goat(@org.jspecify.annotations.Nullable Mark lead) {
            GoatRecord g = new GoatRecord(UUID.randomUUID(), p.getUUID(), "Somebody", "Goat", GlobalPos.of(Level.OVERWORLD, post), new int[] {1, 2, 3});
            if (lead != null) {
                g.worn.put(lead.place, lead);
                g.lead = lead.place.ordinal();
            }
            fold().add(g);
            fold().views.pass(server);
            Kid kid = Lick.body(fold(), g.id);
            check(kid != null, "the goat should have a body");
            return kid;
        }

        void check(boolean right, String wrong) {
            if (right) return;
            clear();
            throw helper.assertionException(Component.literal(wrong));
        }

        /** Then, once this is so. */
        void when(int longest, String what, BooleanSupplier so, Runnable then) {
            if (so.getAsBoolean()) {
                waited = 0;
                then.run();
                return;
            }
            check(waited++ < longest, "waited too long until " + what);
            helper.runAfterDelay(1, () -> when(longest, what, so, then));
        }

        private void clear() {
            for (GoatRecord g : List.copyOf(fold().goats())) {
                if (!g.owner.equals(p.getUUID())) continue;
                if (fold().views.kid(g.id) instanceof Kid kid) {
                    if (kid.heldBy() instanceof GoatHabits.Routine r) r.ends();
                    Follow.stops(kid);
                }
                fold().views.gone(g.id);
                fold().forget(g.id);
            }
            FlockLife.left(p.getUUID());
            server.getPlayerList().remove(p);
            for (BlockPos b : set) level.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        }

        void done() {
            clear();
            helper.succeed();
        }
    }

    private static boolean doing(Kid kid, String name) {
        return kid.heldBy() instanceof GoatHabits.Routine r && r.name.equals(name);
    }

    // ---- Habits ----

    private static void times(GameTestHelper helper) {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        boolean same = true;
        for (int n = 0; n < 50; n++) {
            int k = GoatHabits.own(a, n, 400);
            if (k < 0 || k >= 400 || k != GoatHabits.own(a, n, 400)) throw helper.assertionException(Component.literal("a goat's own time should always be the same, and in bounds"));
            same &= k == GoatHabits.own(b, n, 400);
        }
        if (same) throw helper.assertionException(Component.literal("two goats shouldn't keep time with each other"));
        helper.succeed();
    }

    /** It does it, it's let go, and it's still at home and doing nothing in particular. */
    private static void habit(GameTestHelper helper, Mark mark) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(mark);
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class);
        BlockPos[] from = new BlockPos[1];
        int[] hops = new int[1];
        boolean[] was = new boolean[1];
        s.when(200, "the habit begins", () -> Habits.now(kid), () -> {
            from[0] = kid.standing();
            s.check(doing(kid, mark.getSerializedName()), "it should be held for its habit");
            s.when(450, "the habit ends", () -> {
                seen.add(kid.playing());
                if (kid.hopping() && !was[0]) hops[0]++;
                was[0] = kid.hopping();
                return !(kid.heldBy() instanceof GoatHabits.Routine);
            }, () -> {
                Kid.Act act = switch (mark) {
                    case BURNED, BLASTED -> Kid.Act.SNEEZE;
                    case DROWNED -> Kid.Act.SHAKE_DRY;
                    case MAULED -> Kid.Act.PLAY_DEAD;
                    case SCULKED -> Kid.Act.WATCH;
                    case HUNGRY -> Kid.Act.MUNCH;
                    case THROWN -> Kid.Act.BUTT;
                    case SHOT, PRICKED, WEBBED -> Kid.Act.PROUD;
                    default -> Kid.Act.IDLE;
                };
                s.check(seen.contains(act), "it should have played " + act + ", not " + seen);
                if (mark == Mark.BLASTED) s.check(seen.contains(Kid.Act.SWELL), "it should swell first");
                if (mark == Mark.DROWNED) s.check(kid.standing().closerThan(Follow.support(s.p), 2.5), "it should have come up to its owner");
                if (mark == Mark.PRICKED) s.check(kid.standing().equals(s.fence), "it should balance on the fence, not on " + kid.standing());
                if (mark == Mark.FROZEN) s.check(hops[0] == 2, "it should hop and slide on, not hop " + hops[0] + " times");
                if (mark == Mark.DIZZY) s.check(hops[0] == 3, "it should hop three times, not " + hops[0]);
                if (mark == Mark.FELL) s.check(hops[0] == 2, "it should hop up and down, not " + hops[0] + " times");
                if (mark == Mark.SHOT) s.check(hops[0] == 1 && !kid.standing().equals(from[0]), "it should take one long hop");
                s.check(kid.playing().ticks > 0 || kid.playing() == Kid.Act.IDLE, "it shouldn't be left at " + kid.playing());
                s.done();
            });
        });
    }

    private static void none(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid plain = s.goat(null), struck = s.goat(Mark.STRUCK), below = s.goat(Mark.BINAH);
        helper.runAfterDelay(40, () -> {
            s.check(!Habits.now(plain) && !Habits.now(struck) && !Habits.now(below), "these have no habit of their own");
            s.done();
        });
    }

    private static void lick(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.SCULKED);
        s.when(150, "the habit begins", () -> Habits.now(kid), () -> {
            Kept.waits(s.p, new Kept.Trouble(Mark.BURNED, false, 6, s.level.getGameTime()));
            s.when(20, "it's on the ground", () -> kid.playing() == Kid.Act.WATCH, () -> {
                s.check(Lick.begins(s.p, kid), "a lick comes before any habit");
                helper.runAfterDelay(3, () -> {
                    s.check(Lick.licking(kid) && !(kid.heldBy() instanceof GoatHabits.Routine) && kid.playing() != Kid.Act.WATCH, "the lick should have it to itself, but it's at " + kid.playing());
                    s.done();
                });
            });
        });
    }

    private static void hand(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.SCULKED);
        s.when(150, "the habit begins", () -> Habits.now(kid), () -> s.when(20, "it listens", () -> kid.playing() == Kid.Act.WATCH, () -> {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(s.p, net.minecraft.world.InteractionHand.MAIN_HAND, kid, Vec3.ZERO));
            s.check(!(kid.heldBy() instanceof GoatHabits.Routine) && (kid.playing() == Kid.Act.GREET || kid.playing() == Kid.Act.PROUD), "it should be petted, but it's at " + kid.playing());
            s.done();
        }));
    }

    // ---- The flock ----

    private static void hill(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid a = s.goat(null), b = s.goat(null);
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class);
        boolean[] down = new boolean[1];
        s.when(200, "the game begins", () -> FlockLife.now(s.p, FlockLife.Kind.HILL), () -> s.when(650, "the game ends", () -> {
            seen.add(a.playing());
            seen.add(b.playing());
            return !doing(a, "hill") && !doing(b, "hill");
        }, () -> {
            s.check(seen.containsAll(List.of(Kid.Act.BUTT, Kid.Act.LAUGH, Kid.Act.PROUD)), "one should butt the other off and take the top, but they did " + seen);
            s.check(a.getHealth() == a.getMaxHealth() && b.getHealth() == b.getMaxHealth(), "nobody's hurt");
            s.done();
        }));
    }

    private static void nap(GameTestHelper helper) {
        Scene s = new Scene(helper);
        // Out of the way, in a corner.
        s.stands(s.post.offset(7, 0, 7));
        Kid a = s.goat(null), b = s.goat(null), c = s.goat(null);
        List<Kid> all = List.of(a, b, c);
        s.when(200, "the nap begins", () -> FlockLife.now(s.p, FlockLife.Kind.NAP) && all.stream().allMatch(k -> doing(k, "nap")), () -> s.when(500, "they sleep", () -> all.stream().allMatch(k -> k.playing() == Kid.Act.NAP), () -> {
            s.check(b.distanceTo(a) < 2.5 && c.distanceTo(a) < 2.5, "they should lie together");
            helper.runAfterDelay(40, () -> {
                if (a.distanceTo(s.p) > 5) s.check(a.playing() == Kid.Act.NAP, "they should sleep on");
                s.stands(a.blockPosition().offset(1, 0, 1));
                s.when(60, "they wake", () -> all.stream().noneMatch(k -> k.playing() == Kid.Act.NAP), () -> s.when(80, "they're let go", () -> all.stream().noneMatch(k -> doing(k, "nap")), s::done));
            });
        }));
    }

    private static void chew(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(null);
        s.when(200, "it sets off", () -> FlockLife.now(s.p, FlockLife.Kind.CHEW), () -> s.when(400, "it chews", () -> kid.playing() == Kid.Act.MUNCH, () -> {
            s.check(kid.blockPosition().closerThan(s.fence, 1.5), "it should be beside the fence");
            s.when(150, "it stops", () -> !doing(kid, "chew"), () -> {
                s.check(kid.playing() != Kid.Act.MUNCH && s.level.getBlockState(s.fence).is(Blocks.OAK_FENCE), "the fence should be as it was");
                s.done();
            });
        }));
    }

    private static void pile(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<Kid> all = List.of(s.goat(null), s.goat(null), s.goat(null));
        Set<Kid> came = new HashSet<>();
        helper.runAfterDelay(20, () -> {
            FlockLife.respawned(s.p);
            s.when(500, "every goat has greeted its owner", () -> {
                for (Kid k : all) if (doing(k, "pile") && k.playing() == Kid.Act.GREET && k.standing().closerThan(Follow.support(s.p), 3.5)) came.add(k);
                return came.size() == all.size();
            }, s::done);
        });
    }
}
