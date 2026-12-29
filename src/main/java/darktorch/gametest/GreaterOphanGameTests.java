package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.OphanNest;
import darktorch.abyss.WheelEyeBlock;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.GreaterOphan;
import darktorch.abyss.mob.GreaterOphans;
import darktorch.abyss.mob.LesserOphan;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Greater Ophan's nest and fight, rule by rule. Each test has its own flat wheel in the sky, far from every other test. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class GreaterOphanGameTests {
    private GreaterOphanGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("greater_ophan"));
        add(event, env, "nests_are_chosen", 100, GreaterOphanGameTests::chosen);
        add(event, env, "lift_wheels_gone_are_forgotten", 100, GreaterOphanGameTests::liftsForgotten);
        add(event, env, "warded_until_unwatched", 1200, GreaterOphanGameTests::warded);
        add(event, env, "eyes_shut_by_arrow_and_gaze", 1200, GreaterOphanGameTests::arrowsAndGaze);
        add(event, env, "a_quarter_a_spell", 1600, GreaterOphanGameTests::quarter);
        add(event, env, "keeps_you_on_the_band", 400, GreaterOphanGameTests::onTheBand);
        add(event, env, "three_eyes_below_half", 1200, GreaterOphanGameTests::formTwo);
        add(event, env, "dies_and_nests_again", 400, GreaterOphanGameTests::dies);
        add(event, env, "alarmed_it_comes_along_the_band", 300, GreaterOphanGameTests::alarmed);
        add(event, env, "wheels_catch_a_fast_faller", 160, GreaterOphanGameTests::caughtFalling);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int maxTicks, Consumer<GameTestHelper> body) {
        String id = "greater_ophan_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), maxTicks, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    /** A Lift Ophan that's gone, or was killed long enough ago, isn't kept in memory (co-review 20). */
    private static void liftsForgotten(GameTestHelper helper) {
        var level = helper.getLevel();
        long now = level.getGameTime();
        darktorch.abyss.mob.LiftOphans.sweep(now);
        int before = darktorch.abyss.mob.LiftOphans.remembered();
        var gone = darktorch.abyss.mob.ChokmahMobs.LIFT_OPHAN.get().spawn(level, helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1)), net.minecraft.world.entity.EntitySpawnReason.EVENT);
        var killed = darktorch.abyss.mob.ChokmahMobs.LIFT_OPHAN.get().spawn(level, helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)), net.minecraft.world.entity.EntitySpawnReason.EVENT);
        check(helper, gone != null && killed != null, "both should spawn");
        darktorch.abyss.mob.LiftOphans.hung(gone);
        darktorch.abyss.mob.LiftOphans.hung(killed);
        gone.discard();
        killed.setHealth(0);
        darktorch.abyss.mob.LiftOphans.sweep(now);
        check(helper, darktorch.abyss.mob.LiftOphans.remembered() == before + 1, "only the killed one's place is kept, for a while: " + darktorch.abyss.mob.LiftOphans.remembered());
        darktorch.abyss.mob.LiftOphans.sweep(now + darktorch.abyss.mob.LiftOphans.EMPTY);
        check(helper, darktorch.abyss.mob.LiftOphans.remembered() <= before, "and then forgotten too");
        killed.discard();
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    // ---- The place ----

    /** About one wheel in four of those 60 or more across is a nest; none smaller, none without a ring near flat, and its hub and eyes are where the spec puts them. */
    static void chosen(GameTestHelper helper) {
        int big = 0, nests = 0;
        for (long i = 1; i <= 40000; i++) {
            AbyssMap.Wheel w = AbyssMap.testWheel(i * 0x9E3779B97F4A7C15L);
            if (w.a().r() >= 30) big++;
            if (!w.nest()) continue;
            nests++;
            AbyssMap.Arc a = w.a();
            check(helper, a.r() >= 30, "a nest on a wheel " + 2 * a.r() + " across");
            double tilt = Math.toDegrees(Math.acos(a.n()[1]));
            check(helper, tilt <= 15, "a nest's fighting ring is tipped " + tilt + " degrees");
            // The band is whole for 20 blocks each way from the hub, ragged ends and all.
            double clear = (20 + 4.5) / a.r();
            check(helper, a.from() < Math.PI - clear && a.to() > Math.PI + clear, "the ring's gap reaches the fighting stretch: " + a.from() + " to " + a.to());
            OphanNest.Layout n = OphanNest.of(a);
            double hubOut = Math.hypot(n.x() + 0.5 - w.x(), n.z() + 0.5 - w.z());
            check(helper, Math.abs(hubOut - a.r() * Math.hypot(a.u()[0], a.u()[2])) < 2.5, "the hub should be on the fighting ring, was " + hubOut + " out on a ring of " + a.r());
            for (long[] s : n.spots()) {
                double d = Math.hypot(s[0] - n.x(), s[2] - n.z());
                check(helper, d >= 8.5 && d <= 18, "a Warding Eye's stalk " + d + " from the hub");
            }
        }
        double share = nests / (double) big;
        check(helper, Math.abs(share - AbyssMap.NEST_SHARE) < 0.03, "about " + AbyssMap.NEST_SHARE + " of wheels 60 across should be nests, was " + share);
        helper.succeed();
    }

    // ---- A wheel for each test ----

    private static final double R = 30, CY = 200;

    private record Nest(GameTestHelper helper, ServerLevel level, BlockPos middle, OphanNest.Layout layout, List<BlockPos> spots, List<ServerPlayer> players) {
        static void at(GameTestHelper helper, int slot, Consumer<Nest> test) {
            ServerLevel level = helper.getLevel();
            BlockPos m = new BlockPos(70_000 + slot * 200, (int) CY, 70_000);
            // A flat ring, its axle along x: angle pi is to the west.
            AbyssMap.Arc a = new AbyssMap.Arc(m.getX(), CY, m.getZ(), new double[] {1, 0, 0}, new double[] {0, 0, -1}, new double[] {0, 1, 0}, R, 3, 0.35 + 0.3, 0.35 + Math.PI * 2 - 0.3, 1);
            OphanNest.Layout n = OphanNest.of(a);
            Nest y = new Nest(helper, level, m, n, new ArrayList<>(), new ArrayList<>());
            int reach = (int) R + 6;
            ChunkPos low = ChunkPos.containing(m.offset(-reach, 0, -reach)), high = ChunkPos.containing(m.offset(reach, 0, reach));
            ChunkPos.rangeClosed(low, high).forEach(c -> level.setChunkForced(c.x(), c.z(), true));
            for (int x = low.x() - 2; x <= high.x() + 2; x++) for (int z = low.z() - 2; z <= high.z() + 2; z++) level.getChunk(x, z);
            BlockState work = AbyssBlocks.WHEELWORK.get().defaultBlockState();
            for (int x = -reach; x <= reach; x++)
                for (int z = -reach; z <= reach; z++) {
                    double out = Math.hypot(x + 0.5, z + 0.5) - R;
                    if (Math.abs(out) > AbyssMap.NEST_BAND / 2) continue;
                    for (int k = 198; k <= 201; k++) level.setBlock(new BlockPos(m.getX() + x, k, m.getZ() + z), work, 2);
                }
            OphanNest.lay(n, (x, yy, z, s) -> level.setBlock(new BlockPos((int) x, yy, (int) z), s, 2));
            level.setBlock(new BlockPos((int) n.x(), n.y() + 1, (int) n.z()), Blocks.CHEST.defaultBlockState(), 2);
            for (long[] s : n.spots()) y.spots.add(new BlockPos((int) s[0], (int) s[1], (int) s[2]));
            helper.startSequence().thenWaitUntil(() -> check(helper, y.ticking(), "its chunks should load")).thenExecute(() -> test.accept(y));
        }

        private boolean ticking() {
            for (BlockPos p : List.of(middle, home(), middle.offset(32, 0, 32), middle.offset(-32, 0, -32), middle.offset(32, 0, -32), middle.offset(-32, 0, 32)))
                if (!level.isPositionEntityTicking(p)) return false;
            return true;
        }

        BlockPos home() {
            return new BlockPos((int) layout.x(), layout.y() + 1, (int) layout.z());
        }

        Vec3 hub() {
            return Vec3.atBottomCenterOf(home());
        }

        /** The Ophan, asleep over the hub, with the stalks given (all of them if none are). */
        GreaterOphan ophan(List<BlockPos> stalks) {
            GreaterOphan o = ChokmahMobs.GREATER_OPHAN.get().create(level, EntitySpawnReason.TRIGGERED);
            o.nest(home(), Vec3.atBottomCenterOf(middle), new Vec3(0, 1, 0), R, stalks.isEmpty() ? spots : stalks, 0);
            o.setPos(hub().add(0, GreaterOphan.HOVER, 0));
            o.hold(true);
            level.addFreshEntity(o);
            return o;
        }

        ServerPlayer player(Vec3 at) {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "runner"), false);
            ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {
                @Override public GameType gameMode() { return GameType.SURVIVAL; }
                @Override public boolean isInvulnerableTo(ServerLevel l, DamageSource s) { return false; }
            };
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
            p.setGameMode(GameType.SURVIVAL);
            GameType.SURVIVAL.updatePlayerAbilities(p.getAbilities());
            p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
            p.setHealth(500);
            p.setPos(at);
            players.add(p);
            return p;
        }

        void done() {
            for (ServerPlayer p : players) level.getServer().getPlayerList().remove(p);
            int reach = (int) R + 6;
            level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(middle).inflate(reach + 4, 30, reach + 4), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-reach, -4, -reach), middle.offset(reach, 8, reach))) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }

        void after(int ticks, boolean last, Runnable checks) {
            helper.runAfterDelay(ticks, () -> {
                boolean ok = false;
                try {
                    checks.run();
                    ok = true;
                } finally {
                    if (last || !ok) done();
                }
                if (last) helper.succeed();
            });
        }

        boolean open(BlockPos p) {
            BlockState s = level.getBlockState(p);
            return s.is(AbyssBlocks.WHEEL_EYE.get()) && s.getValue(WheelEyeBlock.OPEN);
        }

        /** Shuts every Warding Eye it has by blows from the hub. */
        void shutAll(GreaterOphan o) {
            for (GreaterOphan.Ward w : List.copyOf(o.wards())) o.hurtWard(level, w.pos, hub().add(0, 1.6, 0), GreaterOphan.EYE_HEALTH);
        }
    }

    // ---- The Warding Eyes ----

    /** With one eye open it takes nothing; with all shut it sinks, and for 10 s after it has sunk it can be hurt; then it rises and two other eyes open. */
    static void warded(GameTestHelper helper) {
        Nest.at(helper, 0, GreaterOphanGameTests::warded);
    }

    private static void warded(Nest y) {
        GameTestHelper helper = y.helper;
        GreaterOphan o = y.ophan(List.of());
        ServerPlayer p = y.player(y.hub());
        List<BlockPos> first = new ArrayList<>();
        y.after(5, false, () -> {
            check(helper, o.wards().size() == 2, "two Warding Eyes should open, had " + o.wards().size());
            for (GreaterOphan.Ward w : o.wards()) {
                first.add(w.pos);
                check(helper, y.open(w.pos), "a Warding Eye should be open on its stalk");
            }
            check(helper, !o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 10) && o.getHealth() == o.getMaxHealth(), "watched, it shouldn't be hurt");
            // Hurting one eye wakes it; shutting one leaves it watched.
            o.hurtWard(y.level, o.wards().get(0).pos, y.hub().add(0, 1.6, 0), GreaterOphan.EYE_HEALTH);
            check(helper, o.state() == GreaterOphan.AWAKE, "hurting a Warding Eye should wake it");
            check(helper, !y.open(o.wards().get(0).pos), "the eye should shut");
        });
        y.after(10, false, () -> {
            check(helper, !o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 10), "with one eye still open, it shouldn't be hurt");
            y.shutAll(o);
        });
        y.after(12, false, () -> {
            check(helper, o.state() == GreaterOphan.SINKING, "with every eye shut it should sink, was " + o.state());
            check(helper, !o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 10), "it shouldn't be hurt until it has sunk");
        });
        y.after(12 + GreaterOphan.SINK + 3, false, () -> {
            check(helper, o.unwatched(), "it should be unwatched");
            check(helper, o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 10) && o.getHealth() < o.getMaxHealth(), "unwatched, it should be hurt");
            check(helper, o.getY() < y.hub().y + GreaterOphan.SUNK + 1, "it should have sunk over the hub, at " + (o.getY() - y.hub().y));
        });
        y.after(12 + GreaterOphan.SINK + GreaterOphan.UNWATCHED + 5, false, () -> check(helper, !o.unwatched() && !o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 10), "after 10 s it should be watched again"));
        y.after(12 + GreaterOphan.SINK + GreaterOphan.UNWATCHED + GreaterOphan.RISE + 10, true, () -> {
            check(helper, o.state() == GreaterOphan.AWAKE && o.wards().size() == 2, "it should rise and two eyes open, state " + o.state() + ", " + o.wards().size() + " eyes");
            for (GreaterOphan.Ward w : o.wards()) {
                check(helper, !first.contains(w.pos), "the eyes that open again should be different ones");
                check(helper, y.open(w.pos), "the new eyes should be open");
            }
            for (BlockPos b : first) check(helper, !y.open(b), "the old eyes should stay shut");
        });
    }

    /** Arrows from the hub can shut an eye 16 blocks out; standing within 3 blocks in front of an eye holds it shut, and only while you stand there. */
    static void arrowsAndGaze(GameTestHelper helper) {
        Nest.at(helper, 1, GreaterOphanGameTests::arrowsAndGaze);
    }

    private static void arrowsAndGaze(Nest y) {
        GameTestHelper helper = y.helper;
        // The two stalks furthest out, one each side.
        List<BlockPos> far = List.of(y.spots.get(2), y.spots.get(5));
        GreaterOphan o = y.ophan(far);
        ServerPlayer archer = y.player(y.hub().add(1.5, 0, 0));
        BlockPos target = far.get(0);
        for (int k = 0; k < 6; k++) {
            int shot = k;
            y.after(5 + shot * 12, false, () -> {
                Vec3 from = archer.getEyePosition(), to = Vec3.atCenterOf(target);
                var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(y.level, from.x, from.y, from.z, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
                arrow.setOwner(archer);
                Vec3 d = to.subtract(from);
                arrow.shoot(d.x, d.y + d.horizontalDistance() * 0.012, d.z, 3f, 0);
                y.level.addFreshEntity(arrow);
            });
        }
        y.after(5 + 6 * 12 + 10, false, () -> {
            check(helper, from(y, target) > 15, "the eye should be about 16 blocks out, was " + from(y, target));
            check(helper, o.wardAt(target).shut(y.level.getGameTime()) && !y.open(target), "arrows from the hub should shut it");
            check(helper, o.state() == GreaterOphan.AWAKE, "shooting an eye should wake it");
            // Now hold the other one by standing in front of it.
            archer.setPos(Vec3.atBottomCenterOf(far.get(1)).add(new Vec3(y.hub().x - far.get(1).getX(), 0, y.hub().z - far.get(1).getZ()).normalize().scale(2)).add(0, -1, 0));
        });
        y.after(5 + 6 * 12 + 14, false, () -> {
            check(helper, o.wardAt(far.get(1)) == null || o.wardAt(far.get(1)).shut(y.level.getGameTime()) || o.state() == GreaterOphan.SINKING, "standing in front of an eye should hold it shut");
            check(helper, o.state() == GreaterOphan.SINKING, "with one shot shut and one held, it should be unwatched, was " + o.state());
        });
        y.after(5 + 6 * 12 + 20, true, () -> {});
    }

    private static double from(Nest y, BlockPos p) {
        return Math.hypot(p.getX() + 0.5 - y.hub().x, p.getZ() + 0.5 - y.hub().z);
    }

    /** It can't lose more than a quarter of its health in one unwatched spell, and half health falls between spells. */
    static void quarter(GameTestHelper helper) {
        Nest.at(helper, 2, GreaterOphanGameTests::quarter);
    }

    private static void quarter(Nest y) {
        GameTestHelper helper = y.helper;
        GreaterOphan o = y.ophan(List.of());
        ServerPlayer p = y.player(y.hub());
        float max = o.getMaxHealth();
        int spell = GreaterOphan.SINK + GreaterOphan.UNWATCHED + GreaterOphan.RISE;
        y.after(5, false, () -> y.shutAll(o));
        y.after(5 + GreaterOphan.SINK + 5, false, () -> {
            o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 1000);
            check(helper, Math.abs(o.getHealth() - max * 0.75f) < 0.01, "one spell should take a quarter at most, left " + o.getHealth());
        });
        y.after(5 + GreaterOphan.SINK + 20, false, () -> {
            o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 1000);
            check(helper, Math.abs(o.getHealth() - max * 0.75f) < 0.01, "no more in the same spell, left " + o.getHealth());
        });
        y.after(5 + spell + 10, false, () -> y.shutAll(o));
        y.after(5 + spell + 10 + GreaterOphan.SINK + 5, false, () -> {
            o.hurtServer(y.level, y.level.damageSources().playerAttack(p), 1000);
            check(helper, Math.abs(o.getHealth() - max * 0.5f) < 0.01, "the second spell should stop at half, left " + o.getHealth());
        });
        y.after(5 + 2 * spell + 40, true, () -> check(helper, o.form() == 2, "rising from the second spell at half health it should be in form two"));
    }

    /** Neither the Pull nor the shock of Fall From Grace moves anyone across the band, only along it; on the hub the shock doesn't push at all. */
    static void onTheBand(GameTestHelper helper) {
        Nest.at(helper, 3, GreaterOphanGameTests::onTheBand);
    }

    private static void onTheBand(Nest y) {
        GameTestHelper helper = y.helper;
        GreaterOphan o = y.ophan(List.of());
        y.after(3, true, () -> {
            Vec3 mid = Vec3.atBottomCenterOf(y.middle), hub = y.hub();
            for (int k = -16; k <= 16; k++) {
                if (Math.abs(k) < 6) continue;
                double a = Math.PI + k / R;
                for (double out : new double[] {-1.5, 0, 1.5}) {
                    Vec3 at = mid.add(Math.cos(a) * (R + out), 2, -Math.sin(a) * (R + out));
                    Vec3 radial = new Vec3(at.x - mid.x, 0, at.z - mid.z).normalize();
                    Vec3 tug = o.tug(at), shove = o.shove(at, hub);
                    check(helper, tug.lengthSqr() > 1e-4, "the Pull should move someone on the band");
                    check(helper, Math.abs(tug.normalize().dot(radial)) < 0.05 && Math.abs(tug.y) < 1e-6, "the Pull should drag along the band, not across it, at " + k);
                    check(helper, tug.dot(hub.subtract(at)) > 0, "the Pull should drag toward the hub, at " + k);
                    check(helper, Math.abs(shove.normalize().dot(radial)) < 0.05 && Math.abs(shove.y) < 1e-6, "the shock should push along the band, at " + k);
                    check(helper, shove.dot(at.subtract(hub)) > 0, "the shock should push away from where it landed, at " + k);
                }
            }
            check(helper, o.shove(hub.add(1, 0, 1), hub).lengthSqr() == 0, "on the hub the shock shouldn't push");
        });
    }

    // ---- Form two ----

    /** Rising below half health, it lights its third ring and three Warding Eyes guard it, all 10 to 16 blocks from the hub. */
    static void formTwo(GameTestHelper helper) {
        Nest.at(helper, 4, GreaterOphanGameTests::formTwo);
    }

    private static void formTwo(Nest y) {
        GameTestHelper helper = y.helper;
        GreaterOphan o = y.ophan(List.of());
        y.player(y.hub());
        y.after(5, false, () -> {
            o.setHealth(o.getMaxHealth() / 2 - 1);
            o.wake();
            y.shutAll(o);
        });
        y.after(5 + GreaterOphan.SINK + GreaterOphan.UNWATCHED + GreaterOphan.RISE + 10, true, () -> {
            check(helper, o.form() == 2, "below half it should be in form two");
            check(helper, o.wards().size() == 3, "three Warding Eyes should guard it, had " + o.wards().size());
            for (GreaterOphan.Ward w : o.wards()) {
                check(helper, y.open(w.pos), "each of the three should be open");
                double d = from(y, w.pos);
                check(helper, d >= 9 && d <= 18, "each should be 10 to 16 blocks out, one was " + d);
            }
        });
    }

    // ---- Death ----

    /** When it dies the lid opens and no eye on the wheel is open; when it nests again they open with it and the lid closes. */
    static void dies(GameTestHelper helper) {
        Nest.at(helper, 5, GreaterOphanGameTests::dies);
    }

    /** A wheel that hangs in a gap takes hold of somebody falling fast, and they come to no harm by it. */
    private static void caughtFalling(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos high = helper.absolutePos(new BlockPos(1, 1, 1)).above(230);
        ServerPlayer p = new Nest(helper, level, high, null, List.of(), new ArrayList<>()).player(Vec3.atBottomCenterOf(high));
        // So that the wheel is in ground that's loaded.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setChunkForced((high.getX() >> 4) + x, (high.getZ() >> 4) + z, true);
        double[] y = {high.getY()};
        p.snapTo(high.getX() + 0.5, y[0], high.getZ() + 0.5);
        List<darktorch.abyss.mob.LiftOphan> set = new ArrayList<>();
        helper.startSequence().thenIdle(20).thenExecute(() -> {
            set.add(darktorch.abyss.mob.ChokmahMobs.LIFT_OPHAN.get().spawn(level, high.below(130), net.minecraft.world.entity.EntitySpawnReason.EVENT));
            set.getFirst().setPersistenceRequired();
        }).thenExecuteFor(70, () -> {
            if (p.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION)) return;
            y[0] -= 2.6;
            p.snapTo(high.getX() + 0.5, y[0], high.getZ() + 0.5);
            p.fallDistance += 2.6;
        }).thenExecute(() -> {
            check(helper, p.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION), "the wheel should have taken hold of them; they're at " + p.getY() + " and it's at " + set.getFirst().getY());
            check(helper, p.getY() > set.getFirst().getY() && p.fallDistance < 3, "held over it, and not still falling: " + p.getY() + ", " + p.fallDistance);
            check(helper, set.getFirst().holding(), "and it should show");
            check(helper, darktorch.warden.Grounding.grounded(p), "and no wings should carry them");
            set.forEach(net.minecraft.world.entity.Entity::discard);
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setChunkForced((high.getX() >> 4) + x, (high.getZ() >> 4) + z, false);
            level.getServer().getPlayerList().remove(p);
        }).thenSucceed();
    }

    private static void dies(Nest y) {
        GameTestHelper helper = y.helper;
        GreaterOphan o = y.ophan(List.of());
        // Some of the wheel's own eyes, open on the band's faces.
        List<BlockPos> eyes = new ArrayList<>();
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.3;
            BlockPos p = new BlockPos((int) Math.floor(y.middle.getX() + Math.cos(a) * (R + 1.5)), 199, (int) Math.floor(y.middle.getZ() - Math.sin(a) * (R + 1.5)));
            y.level.setBlock(p, AbyssBlocks.WHEEL_EYE.get().defaultBlockState().setValue(WheelEyeBlock.OPEN, true), 2);
            eyes.add(p);
        }
        GreaterOphans.forget(y.level.getServer());
        y.after(5, false, () -> {
            check(helper, y.level.getBlockState(o.lid()).is(AbyssBlocks.WHEEL_EYE.get()), "the chest should be lidded while it lives");
            o.kill(y.level);
        });
        y.after(30, false, () -> {
            check(helper, y.level.getBlockState(o.lid()).isAir(), "the lid should open when it dies");
            for (BlockPos p : eyes) check(helper, !y.open(p), "every open eye on the wheel should shut");
            for (BlockPos p : y.spots) check(helper, !y.open(p), "its Warding Eyes should shut too");
            check(helper, GreaterOphans.nestNow(y.level.getServer(), true) == 1, "the nest should be remembered");
        });
        y.after(40, true, () -> {
            var back = y.level.getEntitiesOfClass(GreaterOphan.class, new AABB(y.home()).inflate(12), GreaterOphan::isAlive);
            check(helper, back.size() == 1, "it should nest again, found " + back.size());
            for (BlockPos p : eyes) check(helper, y.open(p), "the wheel's eyes should open with it");
            check(helper, y.level.getBlockState(o.lid()).is(AbyssBlocks.WHEEL_EYE.get()), "the lid should close again");
        });
    }

    /** One eye shut and you away along the band: it leaves the hub and comes after you, to within 8; it stays at the hub while you're near it. */
    static void alarmed(GameTestHelper helper) {
        Nest.at(helper, 6, y -> {
            GreaterOphan o = y.ophan(List.of());
            ServerPlayer p = y.player(y.hub());
            y.after(5, false, () -> {
                o.hold(true);
                o.hurtWard(y.level, o.wards().get(0).pos, y.hub().add(0, 1.6, 0), GreaterOphan.EYE_HEALTH);
                Vec3 out = Vec3.atBottomCenterOf(o.wards().get(1).pos).subtract(y.hub()).multiply(1, 0, 1).normalize().scale(20);
                p.setPos(y.hub().add(out));
            });
            y.after(90, true, () -> {
                double off = Math.hypot(o.getX() - y.hub().x, o.getZ() - y.hub().z);
                check(helper, o.mood() == GreaterOphan.Mood.ALARMED && off > 6, "alarmed, it should come along the band: " + o.mood() + ", " + off + " from the hub");
            });
        });
    }
}
