package darktorch.garden.goat;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.relic.Captives;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** That there's one of each goat, whatever becomes of its body. Registered only on a dedicated server: a client that's sent tests can't open its world. */
final class GoatTests {
    private GoatTests() {}

    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> KINDS = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);
    private static final BlockPos POST = new BlockPos(1, 1, 1);
    /** Farther than any goat is seen from. */
    private static final double FAR = 200;

    static void register(IEventBus modBus) {
        KINDS.register("garden_goat_test", () -> Instance.CODEC);
        KINDS.register(modBus);
        modBus.addListener((RegisterGameTestsEvent e) -> {
            if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
            add(e, "record_survives_saving", 40, GoatTests::codec);
            add(e, "altar_refuses_a_kid", 40, GoatTests::altar);
            add(e, "nothing_hurts_or_saves_a_kid", 40, GoatTests::unhurt);
            add(e, "home_has_one_body", 100, GoatTests::home);
            add(e, "a_body_nobody_knows_goes", 60, GoatTests::stray);
            add(e, "sent_then_called", 60, GoatTests::sent);
            add(e, "restart_leaves_one_body", 100, GoatTests::restart);
            add(e, "two_to_a_camp_and_only_on_their_floor", 60, GoatTests::camp);
            add(e, "nobody_comes_in_keter", 60, GoatTests::keter);
            add(e, "one_comes_to_a_rest_and_once_a_dive", 900, GoatTests::met);
            add(e, "hops_land_on_top", 320, GoatTests::lands);
            add(e, "thread_on_a_fence_makes_a_post", 60, GoatTests::ties);
            add(e, "only_its_owner_breaks_a_post", 60, GoatTests::breaks);
            add(e, "only_its_own_thread_sends_it", 400, GoatTests::threads);
            add(e, "a_kid_with_no_post_follows", 100, GoatTests::follows);
            add(e, "send_call_nine", 60, GoatTests::nine);
            add(e, "a_fold_from_before_the_bell", 40, GoatTests::before);
            add(e, "one_broken_goat_leaves_the_rest", 40, GoatTests::broken);
            add(e, "family_survives_saving", 40, GoatTests::family);
            add(e, "horns_lean_then_set", 40, GoatTests::horns);
            add(e, "horns_come_in_once", 160, GoatTests::comeIn);
            add(e, "sure_only_within_reach", 40, GoatTests::sure);
            add(e, "marks_ripen", 40, GoatTests::ripens);
            add(e, "the_bell_and_the_kid", 60, GoatTests::bells);
            add(e, "a_bell_asks_and_then_is_taken", 420, GoatTests::rings);
            add(e, "a_fourth_elder_is_picked", 60, GoatTests::fourth);
            add(e, "an_elder_goes_to_its_own_floor", 60, GoatTests::guest);
            add(e, "an_elder_keeps_its_route", 420, GoatTests::keeps);
            add(e, "one_try_a_dive", 40, GoatTests::tries);
            add(e, "elders_come_after_the_young", 60, GoatTests::elders);
            add(e, "a_slide_goes_on_in_the_air", 60, GoatTests::slides);
            add(e, "flock_three", 60, GoatTests::flock);
            add(e, "thread_reties", 100, GoatTests::reties);
            add(e, "the_nearest_have_the_bodies", 60, GoatTests::nearest);
            add(e, "nothing_carries_it_even_a_little_way", 40, GoatTests::carried);
            add(e, "quiet_goats_scrape_quietly", 40, GoatTests::quiet);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        // An environment to each, so that they run one after another: they share one fold. Open to the sky, or there is a barrier over them to hop into.
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, true, 8), name, body));
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The goats' game tests are registered in code");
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
            return Component.literal("Scapegoats: " + name);
        }
    }

    // ---- What they share ----

    /** One test's player and goats, all taken away again when it's done. */
    private static final class Scene {
        final GameTestHelper helper;
        final MinecraftServer server;
        final ServerPlayer p;
        final BlockPos post;
        final List<UUID> goats = new ArrayList<>();

        Scene(GameTestHelper helper) {
            this.helper = helper;
            server = helper.getLevel().getServer();
            for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            post = helper.absolutePos(POST);
            p = helper.makeMockServerPlayerInLevel();
            p.connection.markClientLoaded();
            p.setGameMode(GameType.SURVIVAL);
            near();
        }

        void near() {
            p.snapTo(Vec3.atBottomCenterOf(post));
            p.setOnGround(true);
        }

        /** Straight up, for to one side there may be the post of another test. */
        void leaves() {
            p.snapTo(Vec3.atBottomCenterOf(post).add(0, FAR, 0));
        }

        Fold fold() {
            return Fold.of(server);
        }

        GoatRecord goat(UUID owner) {
            GoatRecord g = new GoatRecord(UUID.randomUUID(), owner, "Somebody", "Goat", GlobalPos.of(Level.OVERWORLD, post), new int[] {1, 2, 3});
            goats.add(g.id);
            fold().add(g);
            return g;
        }

        void pass() {
            fold().views.pass(server);
        }

        int bodies() {
            return goats.stream().mapToInt(id -> GoatCommands.living(server, id)).sum();
        }

        void expects(int n, String when) {
            int is = bodies();
            check(is == n, when + " there should be " + n + " and there are " + is);
        }

        void check(boolean right, String wrong) {
            if (!right) {
                clear();
                throw helper.assertionException(Component.literal(wrong));
            }
        }

        private void clear() {
            Floors.standIn = null;
            for (GoatRecord g : fold().of(p.getUUID())) if (!goats.contains(g.id)) goats.add(g.id);
            for (UUID id : goats) {
                fold().views.gone(id);
                fold().forget(id);
            }
            server.getPlayerList().remove(p);
        }

        void done() {
            clear();
            helper.succeed();
        }

        /** This place counts as a floor of the Abyss, and the player is on it wherever they go in the test. */
        void floor(int floor) {
            Floors.standIn = new Floors.StandIn(helper.getLevel(), new AABB(post).inflate(FAR * 2), floor);
        }
    }

    // ---- The tests ----

    private static void codec(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        g.floor = AbyssMap.CHESED;
        g.carried.addAll(List.of(Mark.STRUCK, Mark.BURNED, Mark.BLASTED));
        g.worn.put(Mark.Place.HORNS, Mark.STRUCK);
        g.worn.put(Mark.Place.FLEECE, Mark.BURNED);
        g.lead = Mark.Place.FLEECE.ordinal();
        g.route.addAll(List.of(new BlockPos(1, 0, 2), new BlockPos(-3, 4, 5)));
        g.best = 7;
        g.beads.add(0x112233);
        g.practised.addAll(List.of(1, 4, 4));
        g.tries[4] = 3;
        g.waits = g.post;
        Tag once = Fold.CODEC.encodeStart(NbtOps.INSTANCE, s.fold()).getOrThrow();
        Fold read = Fold.CODEC.parse(NbtOps.INSTANCE, once).getOrThrow();
        GoatRecord r = read.get(g.id);
        s.check(r != null && r.owner.equals(g.owner) && r.ownerName.equals(g.ownerName) && r.name.equals(g.name) && r.post.equals(g.post) && g.post.equals(r.waits) && r.floor == g.floor, "who it is and where should be read back");
        s.check(r.carried.equals(g.carried) && r.worn.equals(g.worn) && r.lead == g.lead && r.packed() == g.packed() && java.util.Arrays.equals(r.blanket, g.blanket), "how it looks should be read back");
        s.check(r.route.equals(g.route) && r.best == g.best && r.beads.equals(g.beads) && r.practised.equals(g.practised) && java.util.Arrays.equals(r.tries, g.tries), "its game should be read back");
        s.check(Mark.worn(g.packed(), Mark.Place.HORNS) == Mark.STRUCK && Mark.worn(g.packed(), Mark.Place.FLEECE) == Mark.BURNED && Mark.worn(g.packed(), Mark.Place.EYES) == null, "the packed marks should unpack");
        s.check(Fold.CODEC.encodeStart(NbtOps.INSTANCE, read).getOrThrow().equals(once), "saved again it should be the same");
        s.done();
    }

    private static Kid seen(Scene s, GoatRecord g) {
        s.pass();
        s.expects(1, "with its owner beside the post");
        return s.fold().views.body(g.id).kid();
    }

    private static void altar(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = seen(s, s.goat(s.p.getUUID()));
        kid.snapTo(s.p.position());
        kid.setHealth(1);
        ItemStack vessel = new ItemStack(Relics.BRAZEN_VESSEL.get());
        // A sheep as near death is taken, so it's the kid that's refused and not the jar.
        var sheep = EntityTypes.SHEEP.create(helper.getLevel(), EntitySpawnReason.COMMAND);
        sheep.snapTo(s.p.position());
        sheep.setHealth(1);
        s.check(Captives.refuses(s.p, vessel, sheep) == null, "a sheep near death should be taken");
        s.check("".equals(Captives.refuses(s.p, vessel, kid)), "a kid isn't an offering, but it said " + Captives.refuses(s.p, vessel, kid));
        s.done();
    }

    private static void unhurt(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = seen(s, s.goat(s.p.getUUID()));
        float was = kid.getHealth();
        kid.hurtServer(helper.getLevel(), helper.getLevel().damageSources().genericKill(), 1000);
        kid.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(s.p), 1000);
        s.check(kid.isAlive() && kid.getHealth() == was, "nothing should hurt it");
        s.check(!kid.getType().canSerialize(), "it should never be saved");
        s.check(!kid.canBeLeashed() && !kid.removeWhenFarAway(1.0E9), "it can't be led away, and it doesn't wander off");
        s.done();
    }

    private static void home(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goat(s.p.getUUID());
        for (int k = 0; k < 5; k++) s.pass();
        s.expects(1, "after five looks");
        helper.runAfterDelay(30, () -> {
            s.expects(1, "after thirty ticks");
            for (int k = 0; k < 3; k++) {
                s.leaves();
                s.pass();
                s.expects(0, "with nobody near");
                s.near();
                s.pass();
                s.pass();
                s.expects(1, "come back to");
            }
            // Its body taken away by something else, and it's there again.
            for (GoatRecord g : s.fold().of(s.p.getUUID())) s.fold().views.body(g.id).kid().discard();
            s.expects(0, "its body thrown away");
            s.pass();
            s.expects(1, "after the next look");
            s.done();
        });
    }

    private static void stray(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        Kid real = seen(s, g), other = Scapegoats.KID.get().create(helper.getLevel(), EntitySpawnReason.COMMAND);
        other.snapTo(s.p.position());
        other.wears(g);
        helper.getLevel().addFreshEntity(other);
        s.expects(2, "with a second one forced in");
        helper.runAfterDelay(5, () -> {
            s.expects(1, "a moment later");
            s.check(real.isAlive() && other.isRemoved(), "the one that isn't known should be the one to go");
            s.done();
        });
    }

    private static void sent(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        s.pass();
        s.expects(1, "at home");
        s.fold().send(g, AbyssMap.BINAH);
        s.pass();
        s.expects(0, "sent away");
        s.fold().call(g);
        s.pass();
        s.pass();
        s.expects(1, "called home");
        s.done();
    }

    private static void restart(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        Kid old = seen(s, g);
        Tag saved = Fold.CODEC.encodeStart(NbtOps.INSTANCE, s.fold()).getOrThrow();
        // Worse than a restart: the old body is left standing, and nothing remembers it.
        s.server.getDataStorage().set(Fold.TYPE, Fold.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow());
        s.check(s.fold().get(g.id) != g, "the record should be a new one");
        s.pass();
        helper.runAfterDelay(15, () -> {
            s.expects(1, "after the restart");
            s.check(old.isRemoved(), "the body from before should be gone");
            s.leaves();
            s.pass();
            s.expects(0, "after the restart, with nobody near");
            s.near();
            s.pass();
            s.expects(1, "after the restart, come back to");
            s.done();
        });
    }

    private static void camp(GameTestHelper helper) {
        Scene s = new Scene(helper);
        helper.setBlock(new BlockPos(1, 1, 0), AbyssBlocks.VIGIL_LAMP.get());
        s.floor(AbyssMap.BINAH);
        // The old one that lives there would take a place, if there's anything here to lead somebody over.
        s.fold().views.beaten(s.p, AbyssMap.BINAH);
        GoatRecord other = s.goat(UUID.randomUUID());
        s.fold().send(other, AbyssMap.CHESED);
        s.pass();
        s.expects(0, "at a camp, with the only goat on another floor");
        GoatRecord first = s.goat(UUID.randomUUID());
        s.fold().send(first, AbyssMap.BINAH);
        for (int k = 0; k < 3; k++) s.pass();
        s.expects(1, "at a camp on its floor");
        for (int k = 0; k < 2; k++) s.fold().send(s.goat(UUID.randomUUID()), AbyssMap.BINAH);
        for (int k = 0; k < 3; k++) s.pass();
        s.expects(Views.TO_A_CAMP, "at a camp on a floor where three live");
        s.leaves();
        s.pass();
        s.expects(0, "at a camp with nobody near");
        s.near();
        s.pass();
        s.expects(Views.TO_A_CAMP, "at the camp again");
        s.done();
    }

    private static void keter(GameTestHelper helper) {
        Scene s = new Scene(helper);
        helper.setBlock(new BlockPos(1, 1, 0), AbyssBlocks.VIGIL_LAMP.get());
        s.floor(AbyssMap.KETER);
        s.fold().send(s.goat(s.p.getUUID()), AbyssMap.BINAH);
        helper.runAfterDelay(50, () -> {
            s.expects(0, "in Keter");
            s.done();
        });
    }

    private static void met(GameTestHelper helper) {
        Scene s = new Scene(helper);
        // Not their own floor, and no camp.
        s.floor(AbyssMap.GEVURAH);
        for (int k = 0; k < 2; k++) s.fold().send(s.goat(s.p.getUUID()), AbyssMap.BINAH);
        int rested = Views.RESTS + 3 * Views.EVERY;
        helper.runAfterDelay(Views.RESTS / 2, () -> s.expects(0, "before their owner has rested"));
        helper.runAfterDelay(rested, () -> s.expects(1, "once their owner has rested"));
        helper.runAfterDelay(rested * 2, () -> {
            s.expects(1, "still at the same rest");
            s.p.snapTo(s.p.position().add(1, 0, 0));
        });
        helper.runAfterDelay(rested * 3 + 20, () -> {
            s.expects(2, "at the next rest");
            s.leaves();
            s.pass();
            s.expects(0, "when their owner has gone on");
            s.near();
        });
        helper.runAfterDelay(rested * 4 + 40, () -> {
            s.expects(0, "at a third rest in the same dive");
            Floors.standIn = null;
            s.pass();
            s.floor(AbyssMap.GEVURAH);
        });
        helper.runAfterDelay(rested * 5 + 60, () -> {
            s.expects(1, "in the next dive");
            s.done();
        });
    }

    private static void lands(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = seen(s, s.goat(s.p.getUUID()));
        kid.hold(s);
        BlockPos ground = helper.absolutePos(new BlockPos(1, 0, 1)), slab = helper.absolutePos(new BlockPos(1, 1, 2)), high = helper.absolutePos(new BlockPos(0, 2, 1));
        var level = helper.getLevel();
        level.setBlock(slab, Blocks.STONE_SLAB.defaultBlockState(), 3);
        level.setBlock(high, Blocks.STONE.defaultBlockState(), 3);
        kid.putAt(Vec3.atBottomCenterOf(ground.above()));
        s.check(!kid.hop(ground.offset(9, 0, 0), 0), "it can't go nine blocks in a hop");
        s.check(!kid.hop(ground.above(), 0), "it can't stand on nothing");
        BlockPos[] goes = {ground, slab, high, ground};
        double[] tops = {ground.getY() + 1, slab.getY() + 0.5, high.getY() + 1, ground.getY() + 1};
        helper.runAfterDelay(5, () -> next(helper, s, kid, goes, tops, 1));
    }

    private static void next(GameTestHelper helper, Scene s, Kid kid, BlockPos[] goes, double[] tops, int k) {
        if (k == goes.length) {
            BlockPos was = kid.standing();
            s.check(kid.hop(goes[1], 1), "it should try, and fall short");
            helper.runAfterDelay(110, () -> {
                s.check(!kid.hopping() && kid.standing().equals(was) && Math.abs(kid.getY() - tops[0]) < 1.0E-6, "a hop that falls short should end where it began");
                s.done();
            });
            return;
        }
        s.check(kid.hop(goes[k], 0), "it should hop to " + goes[k] + " from " + kid.position());
        s.check(kid.hopping() && !kid.hop(goes[0], 0), "one hop at a time");
        helper.runAfterDelay(42, () -> {
            s.check(!kid.hopping() && kid.standing().equals(goes[k]) && Math.abs(kid.getY() - tops[k]) < 1.0E-6 && Math.abs(kid.getX() - goes[k].getX() - 0.5) < 1.0E-6, "it should stand on top of " + goes[k] + ", and is at " + kid.position());
            next(helper, s, kid, goes, tops, k + 1);
        });
    }

    /** A post of the player's, made as anybody would, with a fence beside it. */
    private static GoatPost.Knotted post(Scene s) {
        s.helper.setBlock(POST, Blocks.OAK_FENCE);
        s.helper.setBlock(POST.east(), Blocks.NETHER_BRICK_FENCE);
        ItemStack thread = new ItemStack(Scapegoats.THREAD.get(), 2);
        s.check(s.fold().views.knots.ties(s.p, s.post, thread), "thread on a fence should tie");
        s.check(thread.getCount() == 1, "one thread should be used");
        return (GoatPost.Knotted) s.helper.getLevel().getBlockEntity(s.post);
    }

    private static void ties(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatPost.Knotted k = post(s);
        List<GoatRecord> own = s.fold().of(s.p.getUUID());
        s.check(own.size() == 1 && own.getFirst().post.pos().equals(s.post), "somebody with no goat should get one, tied there");
        s.goats.add(own.getFirst().id);
        s.pass();
        s.expects(1, "at a new post");
        var level = helper.getLevel();
        s.check(level.getBlockState(s.post.east()).getValue(net.minecraft.world.level.block.FenceBlock.WEST) && level.getBlockState(s.post).getValue(net.minecraft.world.level.block.FenceBlock.EAST), "the fence beside it should still be joined to it");
        s.check(k.knot(0) == GoatPost.RED && k.knot(1) == GoatPost.NONE, "it should have one red knot");
        s.check(GoatPost.side(level.getBlockState(s.post), 1) == net.minecraft.core.Direction.SOUTH, "the second knot should pass over the side with a fence on it");
        ItemStack more = new ItemStack(Scapegoats.THREAD.get());
        s.check(!s.fold().views.knots.ties(s.p, s.post.east(), more) && more.getCount() == 1, "a second post should do nothing");
        // Another comes when the first is grown, and only one.
        for (Mark m : List.of(Mark.STRUCK, Mark.BURNED, Mark.FELL, Mark.DARK)) own.getFirst().worn.put(m.place, m);
        s.pass();
        s.pass();
        s.check(s.fold().of(s.p.getUUID()).size() == 2, "a second kid should come when the first is grown, and no third");
        s.done();
    }

    private static void breaks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        post(s);
        var level = helper.getLevel();
        ServerPlayer other = helper.makeMockServerPlayerInLevel();
        var state = level.getBlockState(s.post);
        float theirs = state.getDestroyProgress(other, level, s.post), own = state.getDestroyProgress(s.p, level, s.post);
        state.onDestroyedByPlayer(level, s.post, other, ItemStack.EMPTY, false, level.getFluidState(s.post));
        s.server.getPlayerList().remove(other);
        s.check(theirs == 0 && own > 0 && level.getBlockState(s.post).getBlock() instanceof GoatPost, "only its owner should get anywhere with it");
        level.explode(null, s.post.getX() + 0.5, s.post.getY() + 2, s.post.getZ() + 0.5, 4, Level.ExplosionInteraction.TNT);
        s.check(level.getBlockState(s.post).getBlock() instanceof GoatPost, "a blast shouldn't break it");
        s.p.getInventory().clearContent();
        state.onDestroyedByPlayer(level, s.post, s.p, ItemStack.EMPTY, false, level.getFluidState(s.post));
        s.check(level.getBlockState(s.post).is(Blocks.OAK_FENCE), "its owner should get the fence back");
        s.check(s.p.getInventory().countItem(Scapegoats.THREAD.get()) == 1, "and one thread");
        s.check(s.fold().of(s.p.getUUID()).size() == 1 && s.fold().of(s.p.getUUID()).getFirst().post == null, "the goat should be theirs still, and tied to nothing");
        s.done();
    }

    /** What the game wrote before there were bells (3140cf21). */
    private static final String BEFORE = """
            {goats:[{been:6,game:{beads:[1122867,-1,-1,-1],best:13,practised:[1,1,2,4],route:[[I;11,65,-3],[I;12,66,-4]],tries:[0,9,4,0,0]},id:"00000000-0000-4000-8000-000000000001",looks:{blanket:[1,2,3],carried:["burned","fell","struck","dark","chokmah"],lead:1,worn:["struck","burned","fell","dark"]},met:393238,name:"Goat 1",owner:"00000000-0000-4000-8000-0000000000aa",owner_name:"Somebody",post:{dimension:"minecraft:overworld",pos:[I;10,64,-3]}},{floor:8,game:{tries:[0,0,0,0,0]},id:"00000000-0000-4000-8000-000000000002",looks:{blanket:[1,2,3]},name:"Bramble",owner:"00000000-0000-4000-8000-0000000000aa",owner_name:"Somebody",post:{dimension:"minecraft:overworld",pos:[I;10,64,-3]}},{been:1,game:{best:15,tries:[0,0,0,0,0]},id:"00000000-0000-4000-8000-000000000003",looks:{blanket:[4,5,6]},name:"Old goat",owner:"00000000-0000-4000-8000-0000000000aa",owner_name:"Somebody",post:{dimension:"minecraft:overworld",pos:[I;10,64,-3]}}],owed:["00000000-0000-4000-8000-0000000000aa"],tricks:{"00000000-0000-4000-8000-0000000000aa":4}}""";

    private static Fold reads(String saved) {
        return Fold.CODEC.parse(NbtOps.INSTANCE, raw(saved)).getOrThrow();
    }

    private static Tag writes(Fold fold) {
        return Fold.CODEC.encodeStart(NbtOps.INSTANCE, fold).getOrThrow();
    }

    private static void before(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Fold f = reads(BEFORE);
        GoatRecord g = f.get(UUID.fromString("00000000-0000-4000-8000-000000000001"));
        s.check(f.goats().size() == 3 && f.ripens() && f.owed.size() == 1, "all of them should be there, and marks ripen");
        s.check(g.name.equals("Goat 1") && g.grew && g.went && !g.old && g.best == 13 && g.lead == 1 && g.packed() != 0 && g.carried.size() == 5 && g.practised.equals(List.of(1, 1, 2, 4)) && g.tries[1] == 9 && g.beads.size() == 4 && g.route.size() == 2, "it should be the goat it was");
        s.check(!g.family.belled && g.family.mother == null && g.family.generation == 1 && g.family.patches.isEmpty() && g.family.horns == -1 && g.own() == -1 && g.family.reach == 0 && g.family.licks.isEmpty() && g.family.stage.isEmpty(), "with no family yet");
        s.check(g.passed(AbyssMap.CHOKMAH) && g.passed(AbyssMap.BINAH) && g.passed(AbyssMap.CHESED) && !g.passed(AbyssMap.HOD) && !g.passed(0), "the old goats it has met should count as passed");
        s.check(g.ripeness(Mark.BURNED) == 0 && f.young(g.owner).size() == 2 && f.elders(g.owner).isEmpty() && f.get(UUID.fromString("00000000-0000-4000-8000-000000000003")).old, "two of them young and the old one old");
        // Whatever was there before is written just as it was.
        s.check(strip((net.minecraft.nbt.CompoundTag) writes(f)).getListOrEmpty("goats").equals(raw(BEFORE).getListOrEmpty("goats")), "saved again, nothing else should have changed");
        s.done();
    }

    private static net.minecraft.nbt.CompoundTag strip(net.minecraft.nbt.CompoundTag all) {
        for (Tag t : all.getListOrEmpty("goats")) ((net.minecraft.nbt.CompoundTag) t).remove("family");
        return all;
    }

    private static net.minecraft.nbt.CompoundTag raw(String saved) {
        try {
            return net.minecraft.nbt.TagParser.parseCompoundFully(saved);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void broken(GameTestHelper helper) {
        Scene s = new Scene(helper);
        String saved = BEFORE.replace("\"fell\",\"struck\"", "\"fell\",\"no_such_mark\"");
        Fold f = reads(saved);
        s.check(!saved.equals(BEFORE) && f.goats().size() == 2 && f.goats().stream().anyMatch(g -> g.name.equals("Bramble")), "the other two should be there");
        s.check(writes(f).toString().contains("no_such_mark") && reads(writes(f).toString()).goats().size() == 2, "and the broken one should still be in the save");
        s.done();
    }

    private static void family(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        Family a = g.family;
        a.belled = true;
        a.mother = UUID.randomUUID();
        a.generation = 4;
        a.patch(Mark.BURNED);
        a.patches.add(new Family.Patch(Mark.HOD, true));
        a.horns = a.own = 3;
        a.reach = 6;
        a.licks.put(Mark.BURNED, 5);
        a.stage.put(Mark.BURNED, 1);
        a.passed = 5;
        a.stands = false;
        s.fold().ripens(false);
        Tag once = writes(s.fold());
        s.fold().ripens(true);
        Fold f = Fold.CODEC.parse(NbtOps.INSTANCE, once).getOrThrow();
        Family b = f.get(g.id).family;
        s.check(!f.ripens() && b.belled && a.mother.equals(b.mother) && b.generation == 4 && b.patches.equals(a.patches) && b.horns == 3 && b.own == 3 && b.reach == 6 && b.licks.equals(a.licks) && b.stage.equals(a.stage) && b.passed == 5 && !b.stands, "all of it should be read back");
        s.check(writes(f).equals(once), "saved again it should be the same");
        for (int k = 0; k < 9; k++) a.patch(Mark.FELL);
        s.check(a.patches.size() == Family.PATCHES && a.patches.getFirst().mark() == Mark.BURNED && a.patches.get(1).mark() == Mark.FELL, "the first patch and the latest six should be kept");
        s.done();
    }

    private static void hops(GoatRecord g, int... kinds) {
        g.practised.clear();
        for (int k = 1; k <= 4; k++) for (int n = 0; n < kinds[k - 1]; n++) g.practised.add(k);
    }

    private static void horns(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        int[] best = {5, 6, 11, 12, 19, 20, 31, 32}, long_ = {0, 1, 1, 2, 2, 3, 3, 4};
        for (int k = 0; k < best.length; k++) {
            g.best = best[k];
            s.check(g.hornLength() == long_[k], "a record of " + best[k] + " should be length " + long_[k]);
        }
        hops(g, 11, 0, 0, 0);
        s.check(g.leaning() == -1, "eleven hops are too few");
        hops(g, 12, 0, 0, 0);
        s.check(g.leaning() == 1, "twelve aren't");
        hops(g, 10, 20, 5, 5);
        s.check(g.leaning() == 2, "half of forty is enough");
        hops(g, 0, 20, 0, 20);
        s.check(g.leaning() == 4, "of two halves, the last");
        hops(g, 10, 19, 6, 5);
        s.check(g.leaning() == 0 && !g.setsHorns(), "less than half is prongs, and one that isn't grown keeps its buds");
        g.grew = true;
        hops(g, 10, 10, 10, 9);
        s.check(!g.setsHorns(), "thirty-nine are too few");
        hops(g, 0, 10, 30, 0);
        s.check(g.setsHorns(), "forty and grown are enough");
        g.setHorns();
        s.check(g.family.horns == 3 && g.own() == 3 && !g.setsHorns(), "they should be curls");
        hops(g, 40, 0, 0, 0);
        g.setHorns();
        s.check(g.family.horns == 3 && g.own() == 3, "and stay curls");
        s.done();
    }

    private static void comeIn(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        g.grew = true;
        g.best = 5;
        hops(g, 0, 40, 0, 0);
        Kid kid = seen(s, g);
        s.check(!kid.hornsSet() && kid.horns() == 2, "its buds should lean back");
        g.setHorns();
        s.check(g.family.horns == 2 && !kid.hornsSet(), "they've set, but nobody has seen it yet");
        helper.runAfterDelay(70, () -> {
            s.check(kid.hornsSet() && kid.horns() == 2 && (kid.playing() == Kid.Act.HORNS_COME_IN || kid.playing() == Kid.Act.PROUD || !Moments.is(kid)), "they should have come in: " + kid.playing());
            helper.runAfterDelay(75, () -> {
                s.check(!Moments.is(kid) && kid.heldBy() == null, "it should be its own goat again");
                s.done();
            });
        });
    }

    private static void sure(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        g.family.horns = g.family.own = 2;
        g.family.reach = 1 << 4;
        java.util.Arrays.fill(g.tries, 30);
        g.tries[4] = 18;
        s.check(!g.sure(HopKind.LONG) && !g.sure(HopKind.TWIST) && g.canBeSure(HopKind.LONG) && g.canBeSure(HopKind.TWIST), "not yet of either");
        g.tries[2] = 31;
        g.tries[4] = 19;
        g.tries[1] = 99;
        s.check(g.sure(HopKind.LONG) && g.sure(HopKind.TWIST) && !g.canBeSure(HopKind.UP) && !g.sure(HopKind.UP) && g.clean(HopKind.UP), "of both, and never of one that's neither its own nor its mother's");
        // Prongs: whichever comes first.
        GoatRecord two = s.goat(s.p.getUUID());
        two.family.horns = 0;
        two.tries[3] = 31;
        s.check(two.sure(HopKind.DROP), "with prongs it should be sure of the first it has practised enough");
        two.tries[1] = 60;
        s.check(!two.sure(HopKind.UP) && two.own() == 3, "and of no other");
        s.done();
    }

    private static void ripens(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.goat(s.p.getUUID());
        g.carried.addAll(List.of(Mark.BURNED, Mark.STRUCK));
        s.check(g.ripeness(Mark.BURNED) == 0 && g.ripeness(Mark.STRUCK) == 0, "the first lick is only the first");
        int[] licks = {3, 4, 11, 12}, is = {0, 1, 1, 2};
        for (int k = 0; k < 4; k++) {
            g.family.licks.put(Mark.BURNED, licks[k]);
            s.check(g.ripeness(Mark.BURNED) == is[k], licks[k] + " licks should be stage " + is[k]);
        }
        for (Mark m : List.of(Mark.STRUCK, Mark.SCULKED, Mark.WHEEL)) {
            g.family.licks.put(m, 2);
            s.check(g.ripeness(m) == 1, "two of a rare one");
            g.family.licks.put(m, 3);
            s.check(g.ripeness(m) == 2, "three of a rare one");
        }
        s.check(g.worn(Mark.BURNED) == 2, "as ripe as it is, if nobody chose");
        g.family.stage.put(Mark.BURNED, 1);
        s.check(g.worn(Mark.BURNED) == 1, "or as was chosen");
        g.worn.put(Mark.BURNED.place, Mark.BURNED);
        g.worn.put(Mark.STRUCK.place, Mark.STRUCK);
        Kid kid = seen(s, g);
        s.check(kid.ripe(Mark.Place.FLEECE) == 1 && kid.ripe(Mark.Place.HORNS) == 2 && kid.ripe(Mark.Place.EYES) == 0, "its body should be told");
        s.fold().ripens(false);
        boolean none = g.ripeness(Mark.BURNED) == 0 && g.worn(Mark.STRUCK) == 0;
        s.fold().ripens(true);
        s.check(none, "none at all with that turned off");
        s.done();
    }

    /** One that has done all it needs to for the bell. */
    private static GoatRecord ready(Scene s) {
        GoatRecord g = s.goat(s.p.getUUID());
        g.grew = true;
        g.worn.put(Mark.Place.FLEECE, Mark.BURNED);
        g.worn.put(Mark.Place.HORNS, Mark.STRUCK);
        g.lead = Mark.Place.HORNS.ordinal();
        g.family.horns = g.family.own = 2;
        g.tries[2] = 31;
        g.tries[1] = 8;
        g.tries[3] = 6;
        g.best = 12;
        return g;
    }

    private static void bells(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = ready(s);
        Fold f = s.fold();
        s.pass();
        g.family.horns = -1;
        s.check(!f.canBell(g), "not without its horns");
        g.family.horns = 2;
        g.best = 11;
        s.check(!f.canBell(g), "not with a record of eleven");
        g.best = 12;
        g.tries[2] = 30;
        s.check(!f.canBell(g) && f.bells(s.p, g) == null && !g.family.belled, "not before it's sure of its own kind of hop");
        g.tries[2] = 31;
        g.floor = AbyssMap.BINAH;
        s.check(!f.canBell(g), "not while it's away");
        g.floor = GoatRecord.HOME;
        GoatRecord named = s.goat(s.p.getUUID());
        named.name = "Goat 3";
        GoatRecord kid = f.bells(s.p, g);
        s.check(kid != null && g.fixed() && g.family.stands && f.get(g.id) == g && f.get(kid.id) == kid && !f.canBell(g), "with all that it should take the bell, stay, and have a kid");
        s.check(kid.tries[1] == 5 && kid.tries[2] == 5 && kid.tries[3] == 0 && kid.tries[4] == 0 && kid.practised.isEmpty(), "born five tries on where its mother was clean, and nowhere else");
        s.check(kid.family.reach == 1 << 2 && kid.canBeSure(HopKind.LONG) && !kid.canBeSure(HopKind.UP) && kid.family.horns == -1, "it should reach what its mother was sure of");
        s.check(kid.family.generation == 2 && g.id.equals(kid.family.mother) && kid.family.patches.equals(List.of(new Family.Patch(Mark.STRUCK, false))) && java.util.Arrays.equals(kid.blanket, g.blanket), "with one more patch, of the mark she leads with");
        s.check(f.of(s.p.getUUID()).stream().map(o -> o.name).distinct().count() == 3, "and a name of its own");
        s.check(f.young(s.p.getUUID()).size() == 2 && f.elders(s.p.getUUID()).equals(List.of(g)), "one elder and two young");
        f.stitches(kid);
        s.check(kid.family.patches.getLast().stitched(), "her patch should be stitched");
        int beads = kid.beads.size();
        s.check(f.passes(kid, 0) && !f.passes(kid, 0) && kid.beads.size() == beads + 1 && f.passes(kid, AbyssMap.TIFERET) && !f.passes(kid, AbyssMap.TIFERET) && kid.beads.size() == beads + 2 && !kid.meets(AbyssMap.TIFERET), "a trial counts once, for one bead of bone, and so does the one at home");
        s.pass();
        Kid body = f.views.kid(g.id), young = f.views.kid(kid.id);
        s.check(body != null && body.belled() && body.sure(2) && body.hornsSet() && body.horns() == 2 && body.hornLength() == 2, "her body should show it");
        s.check(young != null && young.patches().equals(kid.family.patches) && !young.belled() && young.canBeSure(2) && !young.sure(2), "and her kid's its patch");
        s.expects(2, "of the first two");
        s.done();
    }

    /** The first at a post, ready for the bell, with one in its owner's hand. */
    private static GoatRecord belled(Scene s) {
        post(s);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst(), like = ready(s);
        s.fold().forget(like.id);
        s.goats.remove(like.id);
        s.goats.add(g.id);
        g.grew = true;
        g.worn.putAll(like.worn);
        g.lead = like.lead;
        g.family.horns = g.family.own = 2;
        System.arraycopy(like.tries, 0, g.tries, 0, like.tries.length);
        g.best = 12;
        s.p.getInventory().clearContent();
        s.p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.BELL, 2));
        s.pass();
        return g;
    }

    private static void rings(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = belled(s);
        Fold f = s.fold();
        helper.runAfterDelay(20, () -> {
            Kid kid = f.views.kid(g.id);
            kid.idle.runs(List.of());
            Tag was = writes(f);
            kid.hold(null);
            Runnable still = () -> s.check(!g.family.belled && writes(f).equals(was) && s.p.getMainHandItem().getCount() == 2, "one use changes nothing");
            s.check(Bells.uses(s.p, kid), "it should ring");
            still.run();
            ServerPlayer other = helper.makeMockServerPlayerInLevel();
            s.check(!Bells.uses(other, kid) && !Bells.takes(other, g, null), "a stranger's does nothing");
            s.server.getPlayerList().remove(other);
            still.run();
            s.check(Bells.uses(s.p, kid) && g.family.belled && s.p.getMainHandItem().getCount() == 1, "the second time it takes it, and it's used up");
            List<GoatRecord> own = f.of(s.p.getUUID());
            // The next of the flock has come as well by now, because this one was grown.
            List<GoatRecord> hers = own.stream().filter(o -> g.id.equals(o.family.mother)).toList();
            s.check(f.elders(s.p.getUUID()).equals(List.of(g)) && hers.size() == 1 && own.size() == 3, "there should be one elder and one kid of its");
            GoatRecord young = hers.getFirst();
            s.pass();
            s.check(f.views.kid(young.id) == null && !kid.belled(), "nobody sees either yet");
            s.check(!Bells.uses(s.p, kid), "and it won't take another");
            GoatPost.Knotted post = (GoatPost.Knotted) helper.getLevel().getBlockEntity(s.post);
            helper.runAfterDelay(140, () -> {
                s.check(kid.belled(), "it should show by now");
                helper.runAfterDelay(230, () -> {
                    s.check(post.draped().isEmpty() && f.views.kid(young.id) instanceof Kid k && !k.bare() && !Moments.is(k), "the kid should be here, with its blanket");
                    post.reads();
                    s.check(post.knot(0) == GoatPost.RED && post.knot(3) == GoatPost.RED && post.at(1) == young && post.at(3) == g && post.knot(1) == GoatPost.RED && post.knot(2) == GoatPost.NONE && post.knot(4) == GoatPost.NONE, "each should have a knot, the elder's under the kid's");
                    s.done();
                });
            });
        });
    }

    private static void fourth(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Fold f = s.fold();
        List<GoatRecord> all = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            GoatRecord g = ready(s);
            f.bells(s.p, g);
            all.add(g);
        }
        GoatRecord g = ready(s);
        s.pass();
        s.p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.BELL));
        Kid kid = f.views.kid(g.id);
        s.check(Bells.uses(s.p, kid) && Bells.uses(s.p, kid) && !g.family.belled && s.p.getMainHandItem().getCount() == 1, "with three there already it should ask first");
        s.check(!Bells.takes(s.p, g, null) && !Bells.takes(s.p, g, java.util.Set.of(all.get(0).id, all.get(1).id, all.get(2).id, g.id)) && !Bells.takes(s.p, g, java.util.Set.of(g.id, UUID.randomUUID())), "four can't stand, nor one that isn't theirs");
        all.get(2).floor = AbyssMap.BINAH;
        s.check(!Bells.takes(s.p, g, java.util.Set.of(all.get(0).id, all.get(1).id, g.id)) && !f.stands(all.get(2), false), "one that's away keeps its place");
        all.get(2).floor = GoatRecord.HOME;
        s.check(Bells.takes(s.p, g, java.util.Set.of(all.get(0).id, all.get(1).id, g.id)) && g.family.belled && g.family.stands && !all.get(2).family.stands && s.p.getMainHandItem().isEmpty(), "with three picked it takes the bell");
        s.done();
    }

    private static void guest(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.getInventory().clearContent();
        post(s);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        s.goats.add(g.id);
        g.family.belled = true;
        s.pass();
        Knots knots = s.fold().views.knots;
        for (int floor : Floors.CAMPED) darktorch.abyss.YourBook.been(s.p, floor);
        g.carried.addAll(List.of(Mark.BURNED, Mark.DAAT, Mark.MALKUTH));
        s.check(!knots.unties(s.p, g) && g.home(), "with no mark from a floor with camps it should stay");
        g.carried.addAll(List.of(Mark.BINAH, Mark.CHOKMAH, Mark.GEVURAH));
        s.check(knots.unties(s.p, g) && knots.sends(s.p, g) && g.floor == AbyssMap.GEVURAH, "it should go to the deepest whose mark it has: " + g.floor);
        s.fold().views.gone(g.id);
        for (int k = 0; k < 3; k++) s.pass();
        s.check(g.floor == AbyssMap.GEVURAH, "and no deeper");
        helper.setBlock(new BlockPos(1, 1, 0), AbyssBlocks.VIGIL_LAMP.get());
        s.floor(AbyssMap.GEVURAH);
        s.fold().views.beaten(s.p, AbyssMap.GEVURAH);
        for (int k = 0; k < 3; k++) s.goat(UUID.randomUUID()).floor = AbyssMap.GEVURAH;
        s.pass();
        s.pass();
        s.check(s.fold().views.kid(g.id) != null, "it should be at the camp");
        s.expects(3, "with two others, for it isn't counted,");
        s.done();
    }

    /** As soon as something's so, or when it's too late for it. */
    private static void once(GameTestHelper helper, int ticks, java.util.function.BooleanSupplier is, Runnable then) {
        if (ticks <= 0 || is.getAsBoolean()) then.run();
        else helper.runAfterDelay(5, () -> once(helper, ticks - 5, is, then));
    }

    private static void keeps(GameTestHelper helper) {
        Scene s = new Scene(helper);
        var level = helper.getLevel();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) level.setChunkForced((s.post.getX() >> 4) + x, (s.post.getZ() >> 4) + z, true);
        List<BlockPos> put = new ArrayList<>();
        for (int[] q : new int[][] {{3, 0}, {5, 2}, {5, -2}, {7, 0}, {8, 3}, {3, 4}, {0, 5}, {-3, 4}, {-5, 1}, {-3, -3}}) {
            BlockPos at = s.post.offset(q[0], 0, q[1]);
            put.add(at);
            level.setBlockAndUpdate(at.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
        }
        GoatRecord g = s.goat(s.p.getUUID());
        g.family.belled = true;
        g.route.addAll(put.subList(0, 4));
        g.best = 4;
        // The land round here may not be running yet.
        once(helper, 380, () -> put.stream().allMatch(level::isPositionEntityTicking), () -> {
            Kid kid = seen(s, g);
            List<BlockPos> was = List.copyOf(g.route), led = OldGoat.led(kid);
            level.setBlockAndUpdate(put.get(1), Blocks.AIR.defaultBlockState());
            List<BlockPos> now = OldGoat.led(kid), again = OldGoat.led(kid);
            boolean leads = OldGoat.leads(s.p, kid);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) level.setChunkForced((s.post.getX() >> 4) + x, (s.post.getZ() >> 4) + z, false);
            for (BlockPos q : put) {
                level.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(q.below(), Blocks.AIR.defaultBlockState());
            }
            s.check(led.equals(was), "it should lead its own route");
            s.check(leads && now.size() > 1 && !now.contains(put.get(1)) && now.equals(again), "with one of its blocks gone it should lead another like it, the same each time: " + now.size());
            s.check(g.route.equals(was), "and what it was should stay as it was");
            s.done();
        });
    }

    private static void tries(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Views v = s.fold().views;
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        s.floor(AbyssMap.BINAH);
        s.check(v.tries(s.p, a) && !v.tries(s.p, a) && v.tries(s.p, b), "once each");
        v.untries(s.p, a);
        s.check(v.tries(s.p, a), "again if it came to nothing");
        s.pass();
        s.check(!v.tries(s.p, a), "but not while they're still down there");
        Floors.standIn = null;
        s.pass();
        s.check(v.tries(s.p, a), "and again on the next dive");
        s.done();
    }

    private static void elders(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Fold f = s.fold();
        List<GoatRecord> all = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            GoatRecord g = ready(s);
            s.check(f.bells(s.p, g) != null, "each of them should take the bell");
            all.add(g);
        }
        s.check(all.get(2).family.stands && !all.get(3).family.stands && !f.stands(all.get(3), true), "three should stand, and no fourth");
        s.pass();
        s.check(f.views.kid(all.get(3).id) == null && f.views.kid(all.getFirst().id) != null, "only those that stand should be seen");
        s.check(f.stands(all.getFirst(), false) && f.stands(all.get(3), true), "another in place of the first");
        s.pass();
        s.check(Lick.body(f, all.getFirst().id) == null && f.views.kid(all.get(3).id) != null, "and it should be there, and the first not");
        // A world full of bodies: a young one comes in place of an elder, however near she is.
        List<GoatRecord> many = new ArrayList<>();
        while (f.views.kid(all.get(1).id) != null && many.size() < Views.MOST) {
            GoatRecord g = s.goat(UUID.randomUUID());
            g.post = GlobalPos.of(Level.OVERWORLD, s.post.above(30));
            many.add(g);
            s.pass();
            s.check(f.views.kid(g.id) != null, "a young one should always find room");
        }
        s.pass();
        s.check(many.stream().allMatch(g -> f.views.kid(g.id) != null), "and an elder shouldn't take it back");
        s.done();
    }

    private static void slides(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = seen(s, s.goat(s.p.getUUID()));
        kid.hold(s);
        helper.runAfterDelay(20, () -> {
            s.check(kid.hop(kid.standing(), 0, Hop.PLAIN), "it should hop where it stands");
            kid.play(Kid.Act.SLIDE);
            s.check(kid.hopping() && kid.playing() == Kid.Act.SLIDE, "a slide begins in the air");
            helper.runAfterDelay(25, () -> {
                s.check(!kid.hopping() && kid.playing() == Kid.Act.SLIDE, "and goes on after");
                kid.play(Kid.Act.IDLE);
                s.check(kid.playing() == Kid.Act.IDLE, "until it's told");
                s.done();
            });
        });
    }

    /** Nine times away and back, and it's the same goat. */
    private static void nine(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.getInventory().clearContent();
        post(s);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        s.goats.add(g.id);
        g.name = "Nine";
        g.worn.put(Mark.Place.HORNS, Mark.STRUCK);
        g.carried.addAll(List.of(Mark.STRUCK, Mark.BURNED));
        g.beads.add(0x112233);
        g.best = 5;
        darktorch.abyss.YourBook.been(s.p, AbyssMap.CHOKMAH);
        darktorch.abyss.YourBook.been(s.p, AbyssMap.BINAH);
        s.pass();
        Knots knots = s.fold().views.knots;
        String look = null, record = null;
        for (int k = 1; k <= 9; k++) {
            s.check(knots.unties(s.p, g) && knots.sends(s.p, g) && !g.home(), "it should go, time " + k);
            s.check(s.bodies() <= 1, "there should never be two, time " + k);
            knots.calls(s.p, g);
            s.pass();
            s.expects(1, "called home, time " + k);
            s.check(g.home() && s.fold().get(g.id) == g && s.fold().of(s.p.getUUID()).stream().filter(o -> o.name.equals("Nine")).count() == 1, "it should be home, the one goat, time " + k);
            Kid kid = s.fold().views.kid(g.id);
            String is = kid.record() + kid.worn(Mark.Place.HORNS) + kid.band(0) + "," + kid.band(1) + "," + kid.band(2) + java.util.Arrays.toString(kid.beads());
            String kept = g.id + g.name + g.owner + g.post + g.carried + g.worn + g.beads + g.best + java.util.Arrays.toString(g.blanket);
            s.check((look == null || look.equals(is)) && (record == null || record.equals(kept)), "it should be the same goat, time " + k + ": " + is + " " + kept);
            look = is;
            record = kept;
            s.check(s.p.getInventory().countItem(Scapegoats.THREAD.get()) == 0, "it should leave no thread behind, time " + k);
        }
        s.done();
    }

    /** One comes when the last is grown, up to three, however long anybody waits. */
    private static void flock(GameTestHelper helper) {
        Scene s = new Scene(helper);
        post(s);
        for (int n = 1; n <= 5; n++) {
            List<GoatRecord> own = s.fold().of(s.p.getUUID());
            s.check(own.size() == Math.min(n, 3), "there should be " + Math.min(n, 3) + " and there are " + own.size());
            for (int k = 0; k < 3; k++) s.pass();
            s.check(s.fold().of(s.p.getUUID()).size() == own.size(), "no other should come before the last is grown");
            for (Mark m : List.of(Mark.STRUCK, Mark.BURNED, Mark.FELL, Mark.DARK)) own.getLast().worn.put(m.place, m);
            s.pass();
            s.pass();
        }
        s.fold().of(s.p.getUUID()).forEach(g -> s.goats.add(g.id));
        s.expects(3, "with all of them grown");
        s.done();
    }

    /** Whatever becomes of its thread but the one thing, the goat has stayed and the thread is gone. */
    private static void reties(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.getInventory().clearContent();
        post(s);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        s.goats.add(g.id);
        Knots knots = s.fold().views.knots;
        darktorch.abyss.YourBook.been(s.p, AbyssMap.CHOKMAH);
        darktorch.abyss.YourBook.been(s.p, AbyssMap.BINAH);
        s.pass();
        var level = helper.getLevel();
        var chest = new net.minecraft.world.SimpleContainer(27);
        var opens = new net.minecraft.world.SimpleMenuProvider((id, inventory, who) -> net.minecraft.world.inventory.ChestMenu.threeRows(id, inventory, chest), Component.literal("chest"));
        java.util.Map<String, Runnable> ways = new java.util.LinkedHashMap<>();
        ways.put("used on the post", () -> knots.reties(s.server, g.id));
        ways.put("lost", () -> s.p.getInventory().clearContent());
        ways.put("dropped", () -> s.p.drop(s.p.getInventory().removeItem(s.p.getInventory().getSelectedSlot(), 1), false, net.minecraft.util.Prediction.SERVER_ONLY));
        ways.put("stored", () -> {
            s.p.openMenu(opens);
            s.p.containerMenu.getSlot(0).set(s.p.getInventory().removeItem(s.p.getInventory().getSelectedSlot(), 1));
        });
        ways.put("dead", () -> s.p.setHealth(0));
        ways.put("out of the fold", s::leaves);
        ways.forEach((way, does) -> {
            s.check(knots.unties(s.p, g) && knots.isLoose(g.id), way + ": the knot should come undone first");
            does.run();
            s.pass();
            s.check(!knots.isLoose(g.id) && g.home() && !knots.sends(s.p, g), way + ": it should be tied again, and stay");
            s.check(s.p.getInventory().countItem(Scapegoats.THREAD.get()) == 0 && chest.isEmpty(), way + ": no thread should be left");
            s.p.closeContainer();
            s.p.setHealth(20);
            s.near();
            s.pass();
            s.expects(1, way);
        });
        // One shut away before anybody looked: gone as soon as somebody does.
        ItemStack stale = new ItemStack(Scapegoats.THREAD.get());
        stale.set(Scapegoats.OF.get(), g.id);
        chest.setItem(3, stale);
        chest.setItem(4, new ItemStack(Scapegoats.THREAD.get()));
        s.p.openMenu(opens);
        s.check(chest.getItem(3).isEmpty() && chest.getItem(4).getCount() == 1, "a thread shut away should be gone when that's opened, and plain thread not");
        s.p.closeContainer();
        helper.runAfterDelay(5, () -> {
            s.check(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(s.post).inflate(8), i -> GoatThread.of(i.getItem()) != null).isEmpty(), "none should be lying about");
            s.check(knots.unties(s.p, g), "the knot should come undone once more");
            ItemStack held = s.p.getMainHandItem();
            s.server.getPlayerList().remove(s.p);
            s.pass();
            s.check(!knots.isLoose(g.id) && g.home(), "logged out: it should be tied again, and stay");
            held.inventoryTick(level, s.p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            s.check(held.isEmpty(), "logged out: the thread should be gone when they're back");
            s.done();
        });
    }

    /** With more goats than a world has bodies for, it's the nearest that have them. */
    private static void nearest(GameTestHelper helper) {
        Scene s = new Scene(helper);
        List<GoatRecord> far = new ArrayList<>();
        for (int k = 0; k < Views.MOST; k++) {
            GoatRecord g = s.goat(UUID.randomUUID());
            g.post = GlobalPos.of(Level.OVERWORLD, s.post.above(k == 7 ? 40 : 20));
            far.add(g);
        }
        s.pass();
        s.expects(Views.MOST, "as many as may be");
        GoatRecord near = s.goat(UUID.randomUUID()), farther = s.goat(UUID.randomUUID());
        farther.post = GlobalPos.of(Level.OVERWORLD, s.post.above(44));
        s.pass();
        s.expects(Views.MOST, "with two more");
        s.check(s.fold().views.kid(near.id) != null && s.fold().views.kid(far.get(7).id) == null && s.fold().views.kid(farther.id) == null, "the near one should be there in place of the farthest");
        s.done();
    }

    private static void carried(GameTestHelper helper) {
        Scene s = new Scene(helper);
        Kid kid = seen(s, s.goat(s.p.getUUID()));
        Vec3 at = kid.position();
        s.check(!kid.teleportTo(helper.getLevel(), at.x, at.y + 5, at.z, java.util.Set.of(), 0, 0, true) && kid.position().equals(at), "nothing should carry it, even five blocks");
        kid.putAt(at.add(0, 2, 0));
        s.check(kid.position().equals(at.add(0, 2, 0)), "it should still be able to be put back where it belongs");
        s.done();
    }

    private static void quiet(GameTestHelper helper) {
        Scene s = new Scene(helper);
        var stone = Blocks.STONE.defaultBlockState().getSoundType();
        s.check(Kid.makes(stone.getHitSound().location(), net.minecraft.sounds.SoundSource.NEUTRAL) && Kid.makes(net.minecraft.sounds.SoundEvents.GOAT_STEP.location(), net.minecraft.sounds.SoundSource.NEUTRAL), "a scrape and a step are a goat's");
        s.check(!Kid.makes(stone.getPlaceSound().location(), net.minecraft.sounds.SoundSource.BLOCKS) && !Kid.makes(net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT.location(), net.minecraft.sounds.SoundSource.NEUTRAL), "a block put down beside one, or a sheep, isn't");
        s.done();
    }

    private static void threads(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.getInventory().clearContent();
        GoatPost.Knotted k = post(s);
        GoatRecord g = s.fold().of(s.p.getUUID()).getFirst();
        s.goats.add(g.id);
        Knots knots = s.fold().views.knots;
        s.pass();
        s.check(!knots.unties(s.p, g), "it shouldn't come undone before its owner has been to the Abyss");
        darktorch.abyss.YourBook.been(s.p, AbyssMap.CHOKMAH);
        darktorch.abyss.YourBook.been(s.p, AbyssMap.BINAH);
        darktorch.abyss.YourBook.been(s.p, AbyssMap.DAAT);
        s.check(!knots.sends(s.p, g), "it shouldn't go with its knot tied");
        s.check(knots.unties(s.p, g) && g.id.equals(GoatThread.of(s.p.getMainHandItem())), "undone, its thread should be in its owner's hand");
        k.reads();
        s.check(k.knot(0) == GoatPost.LOOSE, "the knot should be undone");
        // Thrown away, and it's tied again.
        s.p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.pass();
        s.check(!knots.isLoose(g.id) && g.home() && !knots.sends(s.p, g), "without the thread it should be tied again, and stay");
        s.check(knots.unties(s.p, g) && knots.sends(s.p, g), "with the thread it should go");
        k.reads();
        s.check(g.floor == AbyssMap.BINAH && k.knot(0) == GoatPost.WHITE && s.p.getMainHandItem().isEmpty(), "it should live on the deepest floor with lamps that its owner has stood on, and its knot be white");
        s.check(s.bodies() <= 1, "there should never be two");
        knots.calls(s.p, g);
        s.pass();
        s.expects(1, "called back before it was out of sight");
        s.check(g.home(), "it should be home");
        s.check(knots.unties(s.p, g) && knots.sends(s.p, g), "it should go again");
        helper.runAfterDelay(320, () -> {
            s.expects(0, "when it has had time to go");
            knots.calls(s.p, g);
            s.pass();
            s.expects(1, "called home");
            s.done();
        });
    }

    private static void follows(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatRecord g = s.fold().arrive(s.p, s.post);
        s.goats.add(g.id);
        s.pass();
        s.expects(1, "waiting");
        Kid kid = s.fold().views.kid(g.id);
        s.check(kid.position().distanceTo(Vec3.atBottomCenterOf(s.post)) < 0.1, "it should wait where it was told to");
        helper.runAfterDelay(30, () -> {
            s.check(!kid.hopping() && kid.position().distanceTo(Vec3.atBottomCenterOf(s.post)) < 0.1, "it should stay there while it waits");
            g.waits = null;
            s.pass();
            s.pass();
            s.check(s.bodies() <= 1, "with no post there should be one at most");
            s.done();
        });
    }
}
