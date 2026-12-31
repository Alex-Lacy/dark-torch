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
            for (Mark mark : EnumSet.of(Mark.BURNED, Mark.BLASTED, Mark.DROWNED, Mark.FROZEN, Mark.SCULKED, Mark.FELL, Mark.WEBBED, Mark.MAULED, Mark.STRUCK, Mark.SHOT, Mark.THROWN, Mark.PRICKED, Mark.DARK, Mark.DIZZY, Mark.HUNGRY,
                    Mark.WHEEL, Mark.CHOKMAH, Mark.BINAH, Mark.DAAT, Mark.CHESED, Mark.GEVURAH, Mark.TIFERET, Mark.NETZACH, Mark.HOD, Mark.YESOD, Mark.MALKUTH))
                add(e, "habit_" + mark.getSerializedName(), 2100, h -> habit(h, mark));
            add(e, "no_mark_no_habit", 100, GoatHabitsTests::none);
            add(e, "tiferet_among_the_treetops", 1300, GoatHabitsTests::among);
            add(e, "tiferet_turns_its_head", 1300, GoatHabitsTests::head);
            add(e, "yesod_wakes_to_play", 900, GoatHabitsTests::dozes);
            add(e, "they_set_off_again", 1200, GoatHabitsTests::again);
            add(e, "a_lick_takes_her_from_a_habit", 200, GoatHabitsTests::lick);
            add(e, "a_hand_stops_a_habit", 200, GoatHabitsTests::hand);
            add(e, "hod_does_as_you_do", 400, GoatHabitsTests::echo);
            add(e, "gevurah_is_never_butted_off", 1200, GoatHabitsTests::heavy);
            add(e, "tiferet_stands_until_you_come", 1300, GoatHabitsTests::statue);
            add(e, "goats_have_their_names_over_them", 40, GoatHabitsTests::name);
            add(e, "king_of_the_hill", 900, GoatHabitsTests::hill);
            add(e, "a_nap_ends_when_the_owner_comes", 900, GoatHabitsTests::nap);
            add(e, "the_fence_is_not_harmed", 900, GoatHabitsTests::chew);
            for (HopKind kind : HopKind.values()) if (kind != HopKind.PLAIN) add(e, "one_shows_another_" + kind.name().toLowerCase(java.util.Locale.ROOT), 1500, h -> teaches(h, kind));
            add(e, "no_lesson_past_the_sixth", 400, GoatHabitsTests::taught);
            add(e, "no_lesson_with_the_owner_away", 900, GoatHabitsTests::unattended);
            add(e, "a_lesson_comes_by_itself", 9000, GoatHabitsTests::lessons);
            add(e, "chesed_makes_things_grow", 900, GoatHabitsTests::rains);
            add(e, "at_most_one_plant_a_minute", 6200, GoatHabitsTests::pace);
            add(e, "nothing_grows_where_it_should_not", 2400, GoatHabitsTests::barren);
            add(e, "nothing_grows_beyond_the_fold", 600, GoatHabitsTests::beyond);
            add(e, "never_more_than_enough_plants", 400, GoatHabitsTests::enough);
            add(e, "they_pile_round_an_owner_who_died", 900, GoatHabitsTests::pile);
            add(e, "they_wait_for_one_who_woke_far_off", 1800, GoatHabitsTests::far);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_habits_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_habits_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 20), name, body));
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
            // The test's own glass box, wherever that is from here: somewhere to stand, and a roof.
            for (int x = -2; x <= 4; x++) for (int y = -2; y <= 4; y++) for (int z = -2; z <= 4; z++) level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState());
            for (int x = -WIDE; x <= WIDE; x++) for (int z = -WIDE; z <= WIDE; z++) {
                block(post.offset(x, -1, z), Blocks.STONE);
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
            // Some earth with a bush on it.
            for (int x = -5; x <= -3; x++) block(post.offset(x, -1, -3), Blocks.DIRT);
            block(post.offset(-5, 0, -3), Blocks.SWEET_BERRY_BUSH);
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
            return goat(lead, post);
        }

        Kid goat(@org.jspecify.annotations.Nullable Mark lead, BlockPos post) {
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

    /** Its owner keeps up with it. */
    private static boolean beside(Scene s, Kid kid) {
        s.p.snapTo(kid.position().add(2, 0, 0));
        s.p.setOnGround(true);
        return true;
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
        float[] turned = new float[2];
        // The sun may set while it's at it.
        boolean[] was = new boolean[1], day = new boolean[1];
        s.when(700, "the habit begins", () -> {
            if (mark == Mark.HOD) beside(s, kid);
            // The light may not have found out yet what's here.
            return GoatGamesTests.sees(s.level, s.top.above()) && Habits.now(kid);
        }, () -> {
            from[0] = kid.standing();
            day[0] = s.level.isBrightOutside();
            turned[1] = kid.getYRot();
            s.check(doing(kid, mark == Mark.HOD ? "echo" : mark.getSerializedName()), "it should be held for its habit");
            s.when(1300, "the habit ends", () -> {
                seen.add(kid.playing());
                if (kid.hopping() && !was[0]) hops[0]++;
                was[0] = kid.hopping();
                turned[0] += Math.abs(net.minecraft.util.Mth.wrapDegrees(kid.getYRot() - turned[1]));
                turned[1] = kid.getYRot();
                return !(kid.heldBy() instanceof GoatHabits.Routine);
            }, () -> {
                Kid.Act act = switch (mark) {
                    case BURNED, BLASTED -> Kid.Act.SNEEZE;
                    case DROWNED -> Kid.Act.SHAKE_DRY;
                    case MAULED -> Kid.Act.PLAY_DEAD;
                    case SCULKED, BINAH -> Kid.Act.WATCH;
                    case HUNGRY -> Kid.Act.MUNCH;
                    case MALKUTH -> Kid.Act.PAW;
                    case THROWN -> Kid.Act.BUTT;
                    case SHOT, PRICKED, WEBBED, DAAT, GEVURAH, NETZACH -> Kid.Act.PROUD;
                    case YESOD -> day[0] ? Kid.Act.NAP : Kid.Act.PROUD;
                    default -> Kid.Act.IDLE;
                };
                s.check(seen.contains(act), "it should have played " + act + ", not " + seen + ", from " + from[0].subtract(s.post) + " to " + kid.standing().subtract(s.post) + " in " + hops[0] + " hops");
                if (mark == Mark.BLASTED) s.check(seen.contains(Kid.Act.SWELL), "it should swell first");
                if (mark == Mark.DROWNED) s.check(kid.standing().closerThan(Follow.support(s.p), 2.5), "it should have come up to its owner");
                if (mark == Mark.PRICKED) s.check(kid.standing().equals(s.fence), "it should balance on the fence, not on " + kid.standing());
                if (mark == Mark.FROZEN) s.check(hops[0] == 2, "it should hop and slide on, not hop " + hops[0] + " times");
                if (mark == Mark.DIZZY) s.check(hops[0] == 3, "it should hop three times, not " + hops[0]);
                if (mark == Mark.FELL) s.check(hops[0] == 2, "it should hop up and down, not " + hops[0] + " times");
                if (mark == Mark.WHEEL) s.check(turned[0] > 1000 && turned[0] < 1200, "it should go round three times, not " + turned[0] / 360);
                if (mark == Mark.DAAT || mark == Mark.GEVURAH || mark == Mark.HOD) s.check(hops[0] == 1 && kid.standing().equals(from[0]), "it should hop once where it is, not " + hops[0] + " times to " + kid.standing());
                if (mark == Mark.BINAH) s.check(Perches.raised(s.level, kid.standing()), "it should stand at an edge, not on " + kid.standing());
                if (mark == Mark.CHESED) s.check(kid.standing().closerThan(s.post.offset(-5, -1, -3), 1.1), "it should stand by the bush, not on " + kid.standing());
                if (mark == Mark.MALKUTH) s.check(s.level.getBlockState(kid.standing()).is(Blocks.DIRT), "it should stand on the earth, not on " + kid.standing());
                if (mark == Mark.TIFERET) s.check(kid.standing().equals(s.top) || kid.standing().getY() > s.top.getY(), "it should stand on the highest, not on " + kid.standing());
                if (mark == Mark.NETZACH) s.check(hops[0] >= 2 && Perches.raised(s.level, kid.standing()), "it should try, and then try again, but it hopped " + hops[0] + " times to " + kid.standing());
                if (mark == Mark.SHOT) s.check(hops[0] == 1 && !kid.standing().equals(from[0]), "it should take one long hop");
                s.check(kid.playing().ticks > 0 || kid.playing() == Kid.Act.IDLE, "it shouldn't be left at " + kid.playing());
                s.done();
            });
        });
    }

    private static void none(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid plain = s.goat(null);
        helper.runAfterDelay(40, () -> {
            s.check(!Habits.now(plain), "it has no habit yet");
            s.done();
        });
    }

    private static void lick(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.SCULKED);
        s.when(150, "the habit begins", () -> Habits.now(kid), () -> {
            Kept.waits(s.p, new Kept.Trouble(Mark.BURNED, false, 6, s.level.getGameTime(), false));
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

    private static void echo(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.HOD);
        s.stands(s.post.offset(2, 0, 2));
        s.when(200, "it has nothing to do", () -> helper.getTick() > 20 && beside(s, kid) && GoatHabits.free(kid), () -> {
            s.p.jumpFromGround();
            s.check(doing(kid, "echo"), "it should be about to do as they did");
            s.when(20, "it hops", kid::hopping, () -> s.when(100, "it's done", () -> beside(s, kid) && GoatHabits.free(kid), () -> {
                s.p.setShiftKeyDown(true);
                s.p.setPose(net.minecraft.world.entity.Pose.CROUCHING);
                s.when(20, "it goes down too", () -> doing(kid, "echo") && kid.playing() == Kid.Act.WATCH, () -> s.when(60, "it gets up", () -> kid.playing() != Kid.Act.WATCH, s::done));
            }));
        });
    }

    private static void statue(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.stands(s.post.offset(-6, 0, 6));
        // Nothing higher than the steps.
        for (int y = 0; y < 4; y++) s.block(s.post.offset(0, y, -5), Blocks.AIR);
        Kid kid = s.goat(Mark.TIFERET);
        s.when(500, "it sets off", () -> GoatGamesTests.sees(s.level, s.top.above()) && Habits.now(kid), () -> s.when(400, "it's up there", () -> kid.standing().equals(s.top) && !kid.hopping(), () -> {
            float turn = kid.getYRot();
            helper.runAfterDelay(60, () -> {
                s.check(kid.standing().equals(s.top) && kid.playing() == Kid.Act.IDLE && kid.getYRot() == turn, "it should stand quite still, and it's at " + kid.playing() + " on " + kid.standing().subtract(s.top) + ", held by " + kid.heldBy() + ", turned " + (kid.getYRot() - turn));
                s.stands(s.top.offset(-2, 0, 0));
                s.when(40, "it sees them", () -> kid.playing() == Kid.Act.GREET, s::done);
            });
        }));
    }

    /** Higher things all round that it can't get up on don't keep it from the highest that it can. */
    private static void among(GameTestHelper helper) {
        Scene s = new Scene(helper);
        for (BlockPos p : List.of(s.post.offset(-6, 0, -6), s.post.offset(6, 0, -6), s.post.offset(-6, 0, 6), s.post.offset(6, 0, 6), s.post.offset(0, 0, 7))) for (int y = 0; y < 5; y++) s.block(p.above(y), Blocks.STONE);
        Kid kid = s.goat(Mark.TIFERET);
        s.when(500, "it sets off", () -> GoatGamesTests.sees(s.level, s.top.above()) && Habits.now(kid), () -> s.when(400, "it's up there", () -> kid.standing().equals(s.top) && !kid.hopping(), s::done));
    }

    private static void head(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.stands(s.post.offset(-6, 0, 6));
        for (int y = 0; y < 4; y++) s.block(s.post.offset(0, y, -5), Blocks.AIR);
        Kid kid = s.goat(Mark.TIFERET);
        s.when(500, "it sets off", () -> GoatGamesTests.sees(s.level, s.top.above()) && Habits.now(kid), () -> s.when(400, "it's up there", () -> kid.standing().equals(s.top) && !kid.hopping() && kid.playing() == Kid.Act.IDLE, () -> {
            float body = kid.getYRot(), most = 0;
            for (BlockPos at : List.of(s.post.offset(-4, 0, 6), s.post.offset(6, 0, 6), s.post.offset(-4, 0, -6))) {
                s.stands(at);
                Habits.tick(s.server);
                Vec3 way = s.p.position().subtract(kid.position()).multiply(1, 0, 1).normalize();
                float turned = net.minecraft.util.Mth.wrapDegrees(kid.getYHeadRot() - body);
                s.check(kid.getYRot() == body && Math.abs(turned) <= 80.01f, "only its head turns, and no further than a neck does: " + turned);
                s.check(Vec3.directionFromRotation(0, kid.getYHeadRot()).dot(way) > 0.99 || Math.abs(turned) > 79, "it should look at them, and it's turned " + turned);
                most = Math.max(most, Math.abs(turned));
            }
            s.check(most > 5, "it should have turned its head");
            s.done();
        }));
    }

    /** Asleep in the sun, it still asks its owner to play when it's time. */
    private static void dozes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.YESOD);
        s.when(200, "it's free", () -> helper.getTick() > 20 && GoatHabits.free(kid), () -> {
            GoatHabits.Routine.takes("yesod", List.of(kid), 800).plays(kid, Kid.Act.NAP).rests(700);
            s.when(20, "it naps", () -> kid.playing() == Kid.Act.NAP, () -> s.when(300, "it asks", () -> {
                s.p.snapTo(kid.position().add(3, 0, 0));
                s.p.setOnGround(true);
                if (kid.heldBy() instanceof GoatHabits.Routine) Follow.offers(s.p, 2400);
                return kid.heldBy() instanceof Follow.Game;
            }, () -> s.when(100, "it stamps", () -> kid.playing() == Kid.Act.INVITE, s::done)));
        });
    }

    private static void name(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(null);
        s.check(kid.hasCustomName() && kid.getCustomName().getString().equals("Goat"), "its name should be over it");
        net.minecraft.world.item.ItemStack tag = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Biscuit"));
        s.check(Uses.names(s.p, kid, tag) && kid.getCustomName().getString().equals("Biscuit") && kid.goat().name.equals("Biscuit"), "and the new one, when it's given one");
        s.done();
    }

    // ---- The flock ----

    /** Whichever of the two's on top, with Gevurah's mark on both of them it stays there. */
    private static void heavy(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid a = s.goat(Mark.GEVURAH), b = s.goat(Mark.GEVURAH);
        boolean[] butted = new boolean[1];
        Kid[] king = new Kid[1];
        s.when(300, "the game begins", () -> FlockLife.now(s.p, FlockLife.Kind.HILL), () -> s.when(700, "the game ends", () -> {
            for (Kid k : List.of(a, b)) if (k.playing() == Kid.Act.BUTT && !butted[0]) {
                butted[0] = true;
                king[0] = k == a ? b : a;
            }
            return !doing(a, "hill") && !doing(b, "hill");
        }, () -> {
            s.check(butted[0] && king[0].standing().getY() >= s.top.getY(), "it should have been butted, and be up there still, not on " + (king[0] == null ? null : king[0].standing()));
            s.done();
        }));
    }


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

    /** Stopped on its way, it comes all the same. */
    private static void again(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.stands(s.post.offset(6, 0, 6));
        Kid kid = s.goat(null);
        helper.runAfterDelay(20, () -> {
            FlockLife.respawned(s.p);
            s.when(380, "it sets off", () -> doing(kid, "pile"), () -> {
                ((GoatHabits.Routine) kid.heldBy()).ends();
                s.when(300, "it has greeted its owner", () -> doing(kid, "pile") && kid.playing() == Kid.Act.GREET && kid.standing().closerThan(Follow.support(s.p), 3.5), () -> {
                    s.when(100, "it's let go", () -> !doing(kid, "pile"), () -> helper.runAfterDelay(45, () -> {
                        s.check(!doing(kid, "pile"), "once it has been, that's all");
                        s.done();
                    }));
                });
            });
        });
    }

    private static void pile(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<Kid> all = List.of(s.goat(null), s.goat(null), s.goat(null));
        Set<Kid> came = new HashSet<>();
        helper.runAfterDelay(20, () -> {
            FlockLife.respawned(s.p);
            s.when(600, "every goat has greeted its owner", () -> {
                for (Kid k : all) if (doing(k, "pile") && k.playing() == Kid.Act.GREET && k.standing().closerThan(Follow.support(s.p), 3.5)) came.add(k);
                return came.size() == all.size();
            }, s::done);
        });
    }

    /** A long walk home from a bed somewhere else. It's still a homecoming, and only once. */
    private static void far(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<Kid> all = List.of(s.goat(null), s.goat(null));
        Set<Kid> came = new HashSet<>();
        s.stands(s.post.offset(40, 0, 0));
        FlockLife.respawned(s.p);
        helper.runAfterDelay(700, () -> {
            s.check(all.stream().noneMatch(k -> doing(k, "pile")) && FlockLife.died(s.p), "they aren't home yet");
            s.stands(s.post.offset(0, 0, 5));
            s.when(600, "every goat has greeted its owner", () -> {
                for (Kid k : all) if (doing(k, "pile") && k.playing() == Kid.Act.GREET && k.standing().closerThan(Follow.support(s.p), 3.5)) came.add(k);
                return came.size() == all.size();
            }, () -> s.when(450, "that's behind them", () -> !FlockLife.died(s.p), s::done));
        });
    }

    // ---- Lessons ----

    /** One of them does it and looks back, the other watches and then tries, and that's one try more and nothing else. */
    private static void teaches(GameTestHelper helper, HopKind kind) {
        Scene s = new Scene(helper);
        Kid shows = s.goat(null), learns = s.goat(null);
        int k = kind.ordinal();
        shows.goat().tries[k] = HopKind.CLEAN;
        learns.goat().tries[k] = kind == HopKind.UP ? 5 : 1;
        int was = learns.goat().tries[k];
        Set<Kid.Act> seen = EnumSet.noneOf(Kid.Act.class), after = EnumSet.noneOf(Kid.Act.class);
        boolean[] did = new boolean[3];
        s.when(700, "the lesson begins", () -> FlockLife.now(s.p, FlockLife.Kind.TEACH), () -> s.when(720, "the lesson ends", () -> {
            if (shows.hopping() && shows.hopStyle() == k && shows.flub() == 0) {
                if (!did[0]) s.check(learns.playing() == Kid.Act.WATCH, "the other should be watching, not at " + learns.playing());
                did[0] = true;
            }
            if (did[0] && shows.playing() == Kid.Act.PROUD) did[1] = true;
            if (did[1] && learns.hopping() && learns.flub() == 0 && learns.hopStyle() == k) s.check(false, "it can't do it clean yet");
            if (learns.hopping() && learns.flub() > 0) {
                s.check(did[1], "it should be shown first");
                s.check(learns.hopStyle() == k, "it should try the same kind");
                did[2] = true;
            }
            seen.add(learns.playing());
            after.add(shows.playing());
            return !doing(learns, "teach");
        }, () -> {
            s.check(did[0] && did[1] && did[2], "shown " + did[0] + ", looked back " + did[1] + ", tried " + did[2]);
            s.check(seen.contains(Kid.Act.FLUB_SIT) || seen.contains(Kid.Act.FLUB_SCRABBLE), "it should flub, but it only did " + seen);
            s.check(after.contains(Kid.Act.GREET), "the one that showed it should bleat");
            s.check(learns.goat().tries[k] == was + 1, "one more try, not " + (learns.goat().tries[k] - was));
            s.check(java.util.stream.IntStream.range(0, GoatRecord.KINDS).allMatch(n -> n == k || learns.goat().tries[n] == 0 && shows.goat().tries[n] == 0) && shows.goat().tries[k] == HopKind.CLEAN, "and nothing else");
            s.check(learns.goat().practised.isEmpty() && shows.goat().practised.isEmpty(), "how they move every day is their owner's to set");
            s.done();
        }));
    }

    private static void taught(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid shows = s.goat(null), learns = s.goat(null);
        for (int k = 1; k < GoatRecord.KINDS; k++) {
            shows.goat().tries[k] = 20;
            learns.goat().tries[k] = HopKind.COPIES;
            HopKind.values()[k].copies(learns.goat());
            s.check(learns.goat().tries[k] == HopKind.COPIES, "never past the sixth");
        }
        s.when(300, "they're free", () -> GoatHabits.free(shows) && GoatHabits.free(learns), () -> {
            s.check(!FlockLife.now(s.p, FlockLife.Kind.TEACH), "there's nothing left that it could copy");
            for (int k = 1; k < GoatRecord.KINDS; k++) {
                shows.goat().tries[k] = 6;
                learns.goat().tries[k] = 0;
            }
            s.check(!FlockLife.now(s.p, FlockLife.Kind.TEACH), "nor from one that can't do it clean itself");
            s.done();
        });
    }

    private static void unattended(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid shows = s.goat(null), learns = s.goat(null);
        shows.goat().tries[HopKind.LONG.ordinal()] = 20;
        s.stands(s.post.offset(Follow.FOLD + 2, 0, 0));
        s.when(300, "they're free", () -> GoatHabits.free(shows) && GoatHabits.free(learns), () -> {
            s.check(!FlockLife.now(s.p, FlockLife.Kind.TEACH), "not with nobody to see it");
            s.stands(s.post.offset(0, 0, 5));
            s.when(300, "the lesson begins", () -> FlockLife.now(s.p, FlockLife.Kind.TEACH), () -> {
                s.stands(s.post.offset(Follow.FOLD + 2, 0, 0));
                s.when(250, "it's over", () -> !doing(learns, "teach"), () -> {
                    s.check(learns.goat().tries[HopKind.LONG.ordinal()] == 0, "it shouldn't have learnt anything");
                    s.done();
                });
            });
        });
    }

    /** Nobody tells them to. */
    private static void lessons(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid shows = s.goat(null), learns = s.goat(null);
        for (int k = 1; k < GoatRecord.KINDS; k++) shows.goat().tries[k] = 20;
        s.when(8800, "one shows the other something", () -> java.util.Arrays.stream(learns.goat().tries).sum() > 0, s::done);
    }

    // ---- Chesed's rain ----

    /** Earth all round the post, and nothing else to stand on but that. */
    private static List<BlockPos> earth(Scene s, Block what, int wide) {
        List<BlockPos> all = new ArrayList<>();
        for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
            BlockPos p = s.post.offset(x, -1, z);
            s.block(p, what);
            all.add(p);
        }
        return all;
    }

    private static List<BlockPos> plants(Scene s) {
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(s.post.offset(-7, -2, -7), s.post.offset(7, 5, 7))) if (Rains.plant(s.level.getBlockState(p))) {
            all.add(p.immutable());
            s.set.add(p.immutable());
        }
        return all;
    }

    private static void rains(GameTestHelper helper) {
        Scene s = new Scene(helper);
        earth(s, Blocks.GRASS_BLOCK, 2);
        // It wears it, but something else leads.
        Kid kid = s.goat(Mark.SCULKED);
        kid.goat().worn.put(Mark.CHESED.place, Mark.CHESED);
        // It may hop off as soon as it's done.
        BlockPos[] on = new BlockPos[1];
        s.when(400, "it rains", () -> Rains.now(kid), () -> s.when(620, "it stops", () -> {
            if (!doing(kid, "rains")) return true;
            on[0] = kid.standing();
            return false;
        }, () -> {
            List<BlockPos> grew = plants(s);
            s.check(grew.size() == 1, "one plant should have come up, not " + grew.size());
            BlockPos earth = grew.getFirst().below();
            s.check(s.level.getBlockState(earth).is(Blocks.GRASS_BLOCK) && on[0].closerThan(earth, 1.8), "on the earth beside it");
            s.check(Rains.Grown.of(s.server).standing(s.level, s.post) == 1, "and it should be counted");
            s.level.setBlockAndUpdate(grew.getFirst(), Blocks.AIR.defaultBlockState());
            s.check(Rains.Grown.of(s.server).standing(s.level, s.post) == 0, "until somebody picks it");
            s.done();
        }));
    }

    /** By itself, and slowly. */
    private static void pace(GameTestHelper helper) {
        Scene s = new Scene(helper);
        earth(s, Blocks.DIRT, 4);
        s.goat(Mark.CHESED);
        helper.runAfterDelay(1100, () -> s.check(plants(s).isEmpty(), "nothing in the first minute"));
        helper.runAfterDelay(6000, () -> {
            int n = plants(s).size();
            s.check(n >= 1 && n <= 5, "between one and five in five minutes, not " + n);
            s.done();
        });
    }

    private static void barren(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = s.goat(Mark.CHESED), plain = s.goat(Mark.DAAT);
        // The earth under the bush, and somebody's own. Neither is any of its business.
        for (int x = -5; x <= -3; x++) s.block(s.post.offset(x, -1, -3), Blocks.STONE);
        List<BlockPos> mine = earth(s, Blocks.DIRT, 1);
        for (BlockPos p : mine) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(net.neoforged.neoforge.common.util.BlockSnapshot.create(s.level.dimension(), s.level, p), Blocks.STONE.defaultBlockState(), s.p));
        s.when(400, "they're free", () -> GoatHabits.free(kid) && GoatHabits.free(plain), () -> {
            s.check(!Rains.now(kid), "never on what somebody placed");
            BlockPos on = s.post.offset(1, -1, 1);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.block.BreakBlockEvent(s.level, on, s.level.getBlockState(on), s.p));
            s.stands(s.post.offset(Follow.FOLD + 2, 0, 0));
            s.check(!Rains.now(kid), "nor with its owner away");
            s.stands(s.post.offset(0, 0, 5));
            s.check(!Rains.now(plain), "nor without the cloud");
            GoatRecord g = kid.goat();
            g.old = true;
            s.check(!Rains.now(kid), "nor an old one");
            g.old = false;
            s.block(on.above(), Blocks.TORCH);
            s.check(!Rains.now(kid), "nor in place of anything");
            s.block(on.above(), Blocks.AIR);
            s.block(on, Blocks.STONE);
            s.check(!Rains.now(kid), "nor on stone");
            s.block(on, Blocks.MUD);
            s.when(100, "mud that nobody placed will do", () -> Rains.now(kid), () -> {
                // Everything's right when it begins to rain, but not when it's over.
                s.stands(s.post.offset(Follow.FOLD + 2, 0, 0));
                s.when(620, "it stops", () -> !doing(kid, "rains"), () -> {
                    s.check(plants(s).isEmpty(), "nothing should have come up with nobody there");
                    for (BlockPos p : mine) Rains.broken(s.level, p);
                    s.done();
                });
            });
        });
    }

    /** Thirteen blocks from the post is too far, and twelve isn't. */
    private static void beyond(GameTestHelper helper) {
        Scene s = new Scene(helper);
        for (int x = -5; x <= -3; x++) s.block(s.post.offset(x, -1, -3), Blocks.STONE);
        Kid kid = s.goat(Mark.CHESED, s.post.offset(7, 0, 0));
        s.block(s.post.offset(-6, -1, 0), Blocks.DIRT);
        s.when(300, "it's free", () -> GoatHabits.free(kid), () -> {
            s.check(!Rains.now(kid), "that's out of its fold");
            s.block(s.post.offset(-5, -1, 0), Blocks.DIRT);
            s.when(100, "that isn't", () -> Rains.now(kid), s::done);
        });
    }

    private static void enough(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<BlockPos> all = earth(s, Blocks.GRASS_BLOCK, 3);
        Kid kid = s.goat(Mark.CHESED);
        Rains.Grown grown = Rains.Grown.of(s.server);
        for (int k = 0; k < Rains.MOST; k++) {
            s.block(all.get(k).above(), Blocks.SHORT_GRASS);
            grown.add(s.level, all.get(k).above());
        }
        s.when(300, "it's free", () -> GoatHabits.free(kid), () -> {
            s.check(!Rains.now(kid), "there's enough");
            s.block(all.getFirst().above(), Blocks.AIR);
            s.check(Rains.now(kid), "there's room for one more");
            for (int k = 0; k < Rains.MOST; k++) s.level.setBlockAndUpdate(all.get(k).above(), Blocks.AIR.defaultBlockState());
            s.check(grown.standing(s.level, s.post) == 0, "none left");
            s.done();
        });
    }
}
