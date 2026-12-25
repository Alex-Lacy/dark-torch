package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkTorchMod;
import darktorch.warden.GraveSkeleton;
import darktorch.warden.GraveWarden;
import darktorch.warden.GraveWardens;
import darktorch.warden.Grounding;
import darktorch.warden.WardenScythe;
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
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Grave Warden's fight, rule by rule. Each test has its own graveyard floor in the sky, at its own height above every other test. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class GraveWardenGameTests {
    private GraveWardenGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        // Only for the test server: a client can't load tests that live in code, and with them registered it can't open a world.
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("grave_warden"));
        add(event, env, "arrives_after_the_bell", 1200, GraveWardenGameTests::arrives);
        add(event, env, "shrugs_off_outsiders", 1200, GraveWardenGameTests::immunities);
        add(event, env, "reaps_in_front", 1200, GraveWardenGameTests::reaps);
        add(event, env, "charges_down_its_line", 1200, GraveWardenGameTests::charges);
        add(event, env, "summons_skeletons", 1200, GraveWardenGameTests::summons);
        add(event, env, "loses_its_horse", 1200, GraveWardenGameTests::collapses);
        add(event, env, "throws_its_scythe", 1200, GraveWardenGameTests::throwsScythe);
        add(event, env, "heals_and_fades", 1200, GraveWardenGameTests::fades);
        add(event, env, "fights_by_itself", 2000, GraveWardenGameTests::fightsByItself);
        add(event, env, "remembers", 1200, GraveWardenGameTests::remembers);
        add(event, env, "ends_cleanly", 1200, GraveWardenGameTests::ends);
        add(event, env, "drops_its_reward", 100, GraveWardenGameTests::drops);
        add(event, env, "trips_in_a_robbed_grave", 1200, GraveWardenGameTests::trips);
        add(event, env, "gathers_from_behind", 1200, GraveWardenGameTests::gathers);
        add(event, env, "fence_has_a_ceiling", 1200, GraveWardenGameTests::ceiling);
        add(event, env, "paces_the_fence", 1200, GraveWardenGameTests::paces);
        add(event, env, "routine_waits_for_the_plain_form", 200, GraveWardenGameTests::routine);
        add(event, env, "wheels_at_the_fence", 400, GraveWardenGameTests::wheels);
        add(event, env, "reap_returns", 400, GraveWardenGameTests::returns);
        add(event, env, "scythe_flies_wide", 400, GraveWardenGameTests::wide);
        add(event, env, "reaps_in_passing", 400, GraveWardenGameTests::passes);
        add(event, env, "strings_keep_to_the_budget", 40, GraveWardenGameTests::budget);
        add(event, env, "its_moods_are_seen", 300, GraveWardenGameTests::moods);
    }

    /** Bones, 4 to 8 obols and a saddle, and sometimes Saturn's Hourglass (or a Star Chart, if someone has it). */
    static void drops(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("entities/grave_warden")));
        GraveWarden w = darktorch.warden.GraveWardens.GRAVE_WARDEN.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        w.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 2, 1.5)));
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, w)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, w.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        int bones = 0, obols = 0, saddles = 0, glasses = 0;
        for (var stack : table.getRandomItems(params)) {
            if (stack.is(net.minecraft.world.item.Items.BONE)) bones += stack.getCount();
            else if (stack.is(darktorch.abyss.AbyssBlocks.OBOL.get())) obols += stack.getCount();
            else if (stack.is(net.minecraft.world.item.Items.SADDLE)) saddles++;
            else if (stack.is(darktorch.relic.Relics.SATURNS_HOURGLASS.get())) glasses++;
        }
        // Leave the Hourglass unfound for the rest of the tests.
        if (glasses > 0) darktorch.relic.RelicRegister.of(level).lost(darktorch.relic.Relics.SATURNS_HOURGLASS.get());
        check(helper, bones >= 6 && obols >= 4 && obols <= 8 && saddles == 1, "the Warden should drop bones, 4 to 8 obols and a saddle, got " + bones + " bones, " + obols + " obols, " + saddles + " saddles");
        helper.succeed();
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int maxTicks, Consumer<GameTestHelper> body) {
        String id = "grave_warden_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), maxTicks, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static final int HALF = 14;

    /** A stone floor in the sky with a graveyard on it, cleared away by {@link #done}. */
    private record Yard(GameTestHelper helper, ServerLevel level, BlockPos middle, List<ServerPlayer> players) {
        /** Lays the floor and starts the test once everything on it will tick: it reaches past the chunks a test keeps loaded. */
        static void at(GameTestHelper helper, int storey, Consumer<Yard> test) {
            BlockPos m = helper.absolutePos(new BlockPos(1, 185 + storey * 14, 1));
            Yard y = new Yard(helper, helper.getLevel(), m, new ArrayList<>());
            ChunkPos low = ChunkPos.containing(m.offset(-HALF - 4, 0, -HALF - 4)), high = ChunkPos.containing(m.offset(HALF + 4, 0, HALF + 4));
            ChunkPos.rangeClosed(low, high).forEach(c -> y.level.setChunkForced(c.x(), c.z(), true));
            // A chunk only ticks once those two around it are loaded, and the test server doesn't wait for them on its own.
            for (int x = low.x() - 2; x <= high.x() + 2; x++) for (int z = low.z() - 2; z <= high.z() + 2; z++) y.level.getChunk(x, z);
            for (BlockPos p : BlockPos.betweenClosed(m.offset(-HALF, -1, -HALF), m.offset(HALF, -1, HALF))) y.level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
            // A sequence, since scheduling from inside a scheduled step can lose it.
            helper.startSequence().thenWaitUntil(() -> check(helper, y.ticking(), "its chunks should load")).thenExecute(() -> test.accept(y));
        }

        private boolean ticking() {
            for (int x = -1; x <= 1; x++)
                for (int z = -1; z <= 1; z++)
                    if (!level.isPositionEntityTicking(middle.offset(x * (HALF + 4), 0, z * (HALF + 4)))) return false;
            return true;
        }

        BoundingBox box() { return new BoundingBox(middle.getX() - HALF, middle.getY() - 2, middle.getZ() - HALF, middle.getX() + HALF, middle.getY() + 9, middle.getZ() + HALF); }
        Vec3 spot(double x, double y, double z) { return Vec3.atBottomCenterOf(middle).add(x, y, z); }

        /** A Warden standing in the middle, facing +z, that does only what the test tells it to. */
        GraveWarden warden() {
            GraveWarden w = GraveWardens.GRAVE_WARDEN.get().create(level, EntitySpawnReason.TRIGGERED);
            w.setYard(box(), List.of());
            w.setPos(spot(0, 0, 0));
            w.setYRot(0);
            w.force(GraveWarden.IDLE);
            w.pause(100000);
            level.addFreshEntity(w);
            return w;
        }

        /** A pig that stays where it is put: something for a blow to land on. */
        Mob pig(double x, double z) {
            var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("pig"));
            Mob pig = (Mob) type.create(level, EntitySpawnReason.TRIGGERED);
            pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
            pig.setHealth(100);
            pig.setNoAi(true);
            pig.setPos(spot(x, 0, z));
            level.addFreshEntity(pig);
            return pig;
        }

        ServerPlayer player(double x, double y, double z) {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "robber"), false);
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
            p.setPos(spot(x, y, z));
            players.add(p);
            return p;
        }

        void done() {
            for (ServerPlayer p : players) level.getServer().getPlayerList().remove(p);
            level.getEntities((net.minecraft.world.entity.Entity) null, AABB.of(box()).inflate(3), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-HALF, -1, -HALF), middle.offset(HALF, 4, HALF))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }

        /** Runs checks some ticks from now; the floor is cleared if they fail, too. */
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
    }

    /** The bell tolls and nothing can touch it; after three seconds it rides in from the gate and the fight begins. */
    static void arrives(GameTestHelper helper) {
        Yard.at(helper, 0, GraveWardenGameTests::arrives);
    }

    private static void arrives(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = GraveWarden.wake(y.level, y.box(), List.of(), y.spot(0, 0, -12), false);
        y.after(50, false, () -> {
            check(helper, w.unseen() && w.isInvisible(), "it shouldn't be seen for three seconds after the bell");
            check(helper, !w.hurtServer(y.level, y.level.damageSources().generic(), 20), "it can't be hurt before it arrives");
        });
        y.after(70, false, () -> check(helper, w.action() == GraveWarden.RIDE_IN, "it should be riding in, was doing " + w.action()));
        y.after(100, true, () -> {
            check(helper, w.action() != GraveWarden.RIDE_IN && !w.unseen(), "it should have arrived");
            check(helper, w.position().distanceTo(y.spot(0, 0, 0)) < 5, "it should have ridden to the middle, was at " + w.position().subtract(y.spot(0, 0, 0)));
        });
    }

    /** Only blows from inside the fence count, and fire, water, falls and knockback do nothing. */
    static void immunities(GameTestHelper helper) {
        Yard.at(helper, 1, GraveWardenGameTests::immunities);
    }

    private static void immunities(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        Mob inside = y.pig(3, 3), outside = y.pig(HALF + 3, 0);
        y.after(2, true, () -> {
            var s = y.level.damageSources();
            float full = w.getHealth();
            for (DamageSource none : List.of(s.mobAttack(outside), s.onFire(), s.lava(), s.drown(), s.fall(), s.inWall()))
                check(helper, !w.hurtServer(y.level, none, 10) && w.getHealth() == full, none.getMsgId() + " shouldn't hurt it");
            check(helper, w.hurtServer(y.level, s.mobAttack(inside), 10) && w.getHealth() < full, "a blow from inside the fence should land");
            check(helper, w.getDeltaMovement().horizontalDistance() < 0.01, "it can't be knocked back");
            // Blows with nobody behind them: a dispenser's arrow (even as it lands), and blasts from nowhere or from beyond the fence.
            var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(y.level, w.getX(), w.getY() + 1, w.getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
            float left = w.getHealth();
            for (DamageSource none : List.of(s.arrow(arrow, null), s.explosion(null, null), s.badRespawnPointExplosion(y.spot(HALF + 6, 0, 0)), s.explosion(outside, null))) {
                check(helper, !w.hurtServer(y.level, none, 40) && w.getHealth() == left, none.getMsgId() + " from nobody inside shouldn't hurt it");
            }
            check(helper, w.hurtServer(y.level, s.badRespawnPointExplosion(y.spot(4, 0, 0)), 40), "a blast inside the fence should hurt it");
            // Pressed against the inside of a fence, whose middle is half a block past the yard's last whole block.
            inside.setPos(y.spot(HALF + 0.6, 0, 0));
            check(helper, w.inYard(inside), "someone pressed against the fence should still count as inside");
            check(helper, !w.inYard(outside), "someone beyond the fence shouldn't");
        });
    }

    /** The Reap covers the half circle in front, 4 blocks deep: not behind the horse, and not further out. */
    static void reaps(GameTestHelper helper) {
        Yard.at(helper, 2, GraveWardenGameTests::reaps);
    }

    private static void reaps(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        Mob front = y.pig(0, 3.5), side = y.pig(3.5, 0.6), behind = y.pig(0, -2.5), far = y.pig(0, 5.5);
        w.force(GraveWarden.REAP);
        y.after(GraveWarden.REAP_CUT - 3, false, () -> check(helper, front.getHealth() == 100, "the wind-up shouldn't hurt"));
        y.after(GraveWarden.REAP_CUT + 5, true, () -> {
            check(helper, front.getHealth() < 100 && side.getHealth() < 100, "the Reap should cut what is in front and beside");
            check(helper, behind.getHealth() == 100, "close in behind the horse is safe");
            check(helper, far.getHealth() == 100, "backing out of its reach is safe");
        });
    }

    /** The Charge runs its line and hurts only what is on it, once, and stops inside the fence. */
    static void charges(GameTestHelper helper) {
        Yard.at(helper, 3, GraveWardenGameTests::charges);
    }

    private static void charges(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setPos(y.spot(0, 0, -10));
        // A headstone and a wall in the way: it goes through both.
        y.level.setBlock(y.middle.offset(0, 0, -3), Blocks.STONE.defaultBlockState(), 2);
        for (int h = 0; h < 3; h++) for (int x = -3; x <= 3; x++) y.level.setBlock(y.middle.offset(x, h, 5), Blocks.STONE.defaultBlockState(), 2);
        Mob on = y.pig(0.5, 0), off = y.pig(3, 0);
        w.force(GraveWarden.REAR);
        y.after(GraveWarden.REAR_TICKS - 2, false, () -> check(helper, on.getHealth() == 100 && w.position().distanceTo(y.spot(0, 0, -10)) < 1, "it should still be rearing"));
        y.after(GraveWarden.REAR_TICKS + 50, true, () -> {
            check(helper, on.getHealth() < 100 && on.getHealth() >= 100 - GraveWarden.chargeDamage(), "the charge should hit what is on the line, once: " + on.getHealth());
            check(helper, off.getHealth() == 100, "off the line is safe");
            double z = w.getZ() - y.spot(0, 0, 0).z;
            check(helper, z > 9 && z <= HALF + 0.5, "it should end near the far fence and inside it, was at " + z);
            check(helper, Math.abs(w.getY() - y.middle.getY()) < 0.1, "it should end on the ground, was " + (w.getY() - y.middle.getY()) + " up");
            check(helper, !y.level.getBlockState(y.middle.offset(0, 0, 5)).isAir(), "it breaks nothing");
        });
    }

    /** Two to four skeletons climb out, unhurt by the climb, and stand on the ground. */
    static void summons(GameTestHelper helper) {
        Yard.at(helper, 4, GraveWardenGameTests::summons);
    }

    private static void summons(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.force(GraveWarden.SUMMON);
        y.after(GraveWarden.SUMMON_RISE + 5, false, () -> {
            var up = skeletons(y);
            check(helper, up.size() >= 2 && up.size() <= 4, "2 to 4 skeletons should climb out, found " + up.size());
            check(helper, up.stream().allMatch(s -> s.climbing() && s.getY() < y.middle.getY()), "they should still be climbing");
        });
        y.after(GraveWarden.SUMMON_RISE + GraveSkeleton.CLIMB_TICKS + 15, true, () -> {
            check(helper, w.summonsUsed() == 1, "one summons should be used, was " + w.summonsUsed());
            for (GraveSkeleton s : skeletons(y)) {
                check(helper, !s.climbing() && Math.abs(s.getY() - y.middle.getY()) < 0.6, "a skeleton should be out and standing, was " + (s.getY() - y.middle.getY()));
                check(helper, s.getHealth() == (float) GraveSkeleton.HEALTH, "climbing out shouldn't hurt it, had " + s.getHealth());
                check(helper, s.getMainHandItem().is(net.minecraft.world.item.Items.BOW), "it should have its bow");
            }
        });
    }

    private static List<GraveSkeleton> skeletons(Yard y) {
        return y.level.getEntitiesOfClass(GraveSkeleton.class, AABB.of(y.box()).inflate(2));
    }

    /** Below 40% the horse collapses: it is on foot, and smaller. */
    static void collapses(GameTestHelper helper) {
        Yard.at(helper, 5, GraveWardenGameTests::collapses);
    }

    private static void collapses(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(w.getMaxHealth() * 0.41f);
        y.after(5, false, () -> {
            check(helper, w.mounted(), "at 41% it should still ride");
            w.setHealth(w.getMaxHealth() * 0.39f);
        });
        y.after(10, false, () -> check(helper, w.action() == GraveWarden.COLLAPSE && !w.mounted(), "below 40% the horse should collapse"));
        y.after(10 + GraveWarden.COLLAPSE_TICKS, true, () -> {
            check(helper, w.action() == GraveWarden.IDLE, "it should be on its feet, was doing " + w.action());
            check(helper, w.getBbWidth() < 1.2f && w.getBbHeight() < 3.3f, "on foot it should be smaller");
        });
    }

    /** The scythe goes 12 blocks and back, cuts once, and brings a flying player down for five seconds. */
    static void throwsScythe(GameTestHelper helper) {
        Yard.at(helper, 6, GraveWardenGameTests::throwsScythe);
    }

    private static void throwsScythe(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(w.getMaxHealth() * 0.3f);
        ServerPlayer near = y.player(-3, 0, 0), flier = y.player(-4, 3, 7);
        double[] far = {0};
        helper.onEachTick(() -> {
            if (!flier.isRemoved() && !Grounding.grounded(flier) && flier.getHealth() == 500) {
                // Gliding across, a quarter of a block a tick: only a throw aimed ahead of them hits.
                Vec3 glide = new Vec3(0.25, 0, 0);
                flier.setPos(w.action() == GraveWarden.THROW ? flier.position().add(glide) : y.spot(-4, 3, 7));
                flier.setKnownMovement(w.action() == GraveWarden.THROW ? glide : Vec3.ZERO);
                flier.getAbilities().mayfly = flier.getAbilities().flying = true;
            }
            for (WardenScythe s : y.level.getEntitiesOfClass(WardenScythe.class, AABB.of(y.box()).inflate(4))) far[0] = Math.max(far[0], s.flown());
        });
        y.after(50, false, () -> w.force(GraveWarden.THROW));
        y.after(50 + GraveWarden.THROW_RELEASE + 4, false, () -> check(helper, !w.armed(), "the scythe should be in the air"));
        y.after(50 + GraveWarden.THROW_RELEASE + 14, false, () -> {
            check(helper, flier.getHealth() < 500, "it should aim at whoever is in the air, and hit");
            check(helper, Grounding.grounded(flier) && !flier.getAbilities().flying, "a flying player it hits should be grounded");
            check(helper, !Grounding.grounded(near), "someone it didn't hit shouldn't be");
            flier.getAbilities().flying = true;
        });
        y.after(50 + GraveWarden.THROW_RELEASE + 17, false, () -> {
            // A stand-in player isn't ticked by the server, so its tick is sent by hand.
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(flier));
            check(helper, !flier.getAbilities().flying, "taking off again shouldn't work yet");
        });
        y.after(50 + GraveWarden.THROW_RELEASE + 50, false, () -> {
            check(helper, w.armed(), "the scythe should be back in its hand");
            check(helper, Math.abs(far[0] - WardenScythe.RANGE) < 0.01, "it should fly out 12 blocks, flew " + far[0]);
        });
        y.after(50 + GraveWarden.THROW_RELEASE + 14 + WardenScythe.GROUNDED_TICKS, true, () -> check(helper, !Grounding.grounded(flier), "the grounding should end after five seconds"));
    }

    /** Left alone it heals and fades after a minute; its skeletons go with it. */
    static void fades(GameTestHelper helper) {
        Yard.at(helper, 7, GraveWardenGameTests::fades);
    }

    private static void fades(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(100);
        y.after(GraveWarden.HEAL_DELAY - 20, false, () -> check(helper, w.getHealth() == 100, "it shouldn't heal in the first 5 s, had " + w.getHealth()));
        y.after(GraveWarden.HEAL_DELAY + 25, false, () -> {
            check(helper, w.getHealth() > 100, "with no one in the graveyard it should heal, had " + w.getHealth());
            check(helper, w.isAlive() && w.action() == GraveWarden.IDLE, "it shouldn't fade yet");
            w.leaveFor(GraveWarden.FADE_AFTER - 2);
        });
        y.after(GraveWarden.HEAL_DELAY + 35, false, () -> check(helper, w.action() == GraveWarden.FADE, "after a minute it should fade"));
        y.after(GraveWarden.HEAL_DELAY + 35 + GraveWarden.FADE_TICKS + 5, true, () -> check(helper, w.isRemoved(), "it should be gone"));
    }

    /** The whole fight, unscripted: it fights a robber in the yard, stays inside, keeps to three summons, and grows for a second robber. */
    static void fightsByItself(GameTestHelper helper) {
        Yard.at(helper, 8, GraveWardenGameTests::fightsByItself);
    }

    private static void fightsByItself(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.pause(0);
        ServerPlayer one = y.player(0, 0, 9);
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        int[] tick = {0};
        boolean[] hurt = {false};
        helper.onEachTick(() -> {
            if (w.isRemoved()) return;
            // Runs to another corner every few seconds, as a robber would.
            if (++tick[0] % 90 == 0) one.setPos(y.spot(tick[0] / 90 % 2 == 0 ? 10 : -10, 0, tick[0] / 90 % 4 < 2 ? 10 : -10));
            seen.add(w.action());
            check(helper, AABB.of(y.box()).contains(w.position()), "it left its graveyard: " + w.position().subtract(y.spot(0, 0, 0)));
            check(helper, w.summonsUsed() <= GraveWarden.MAX_SUMMONS, "at most three summons a fight");
            if (one.getHealth() < 500) hurt[0] = true;
            one.setHealth(500);
        });
        y.after(200, false, () -> {
            check(helper, w.getMaxHealth() == (float) GraveWarden.health(), "one robber: " + w.getMaxHealth());
            w.setHealth(w.getMaxHealth() / 2);
            y.player(5, 0, 5);
        });
        y.after(205, false, () -> {
            check(helper, w.robberCount() == 2 && w.getMaxHealth() == (float) (GraveWarden.health() + GraveWarden.HEALTH_PER_ROBBER), "it should grow for a second robber: " + w.getMaxHealth());
            check(helper, Math.abs(w.getHealth() / w.getMaxHealth() - 0.5f) < 0.02f, "growing should keep its share of health: " + w.getHealth());
        });
        y.after(500, false, () -> waits(y, 30, () -> seen.contains(GraveWarden.REAR) && (seen.contains(GraveWarden.REAP) || seen.contains(GraveWarden.PASS) || seen.contains(GraveWarden.CHARGE_REAP)) && seen.contains(GraveWarden.SUMMON),
                () -> "mounted it should charge, reap (standing or in passing) and summon, did " + seen, () -> {
            w.setHealth(w.getMaxHealth() * 0.3f);
            y.players.get(1).setPos(y.spot(-10, 0, -10));
            // Someone who keeps running can get away from it for the whole of the mounted part.
            y.after(300, false, () -> waits(y, 25, () -> seen.contains(GraveWarden.COLLAPSE) && seen.contains(GraveWarden.THROW) && hurt[0],
                    () -> "on foot it should throw its scythe, and hurt the robber (" + hurt[0] + "), did " + seen, () -> y.after(1, true, () -> {})));
        }));
    }

    /** What it does next is left to chance, so it's given until it has done it: this many more seconds at most. */
    private static void waits(Yard y, int seconds, java.util.function.BooleanSupplier done, java.util.function.Supplier<String> otherwise, Runnable then) {
        if (done.getAsBoolean()) {
            then.run();
            return;
        }
        check(y.helper, seconds > 0, otherwise.get());
        y.after(20, false, () -> waits(y, seconds - 1, done, otherwise, then));
    }

    /** On foot it throws at someone close too; its skeletons fall when it does; its bar never outstays it. */
    static void ends(GameTestHelper helper) {
        Yard.at(helper, -1, GraveWardenGameTests::ends);
    }

    private static void ends(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        ServerPlayer one = y.player(0, 0, 3);
        boolean[] threw = {false};
        GraveWarden[] other = {null};
        helper.onEachTick(() -> threw[0] |= w.action() == GraveWarden.THROW);
        w.force(GraveWarden.SUMMON);
        y.after(70, false, () -> {
            check(helper, w.showsBarTo(one), "someone in the graveyard should see its bar");
            check(helper, !skeletons(y).isEmpty(), "it should have skeletons");
            w.setHealth(w.getMaxHealth() * 0.39f);
        });
        y.after(70 + GraveWarden.COLLAPSE_TICKS + 40, false, () -> {
            check(helper, threw[0], "on foot it should throw its scythe at someone close by, too");
            one.setPos(y.spot(0, 0, 80));
        });
        y.after(130 + GraveWarden.COLLAPSE_TICKS, false, () -> {
            check(helper, !w.showsBarTo(one), "far from the graveyard its bar should go");
            one.setPos(y.spot(0, 0, 3));
        });
        y.after(150 + GraveWarden.COLLAPSE_TICKS, false, () -> {
            check(helper, w.showsBarTo(one), "and come back with them");
            w.kill(y.level);
        });
        y.after(165 + GraveWarden.COLLAPSE_TICKS, false, () -> check(helper, skeletons(y).stream().noneMatch(GraveSkeleton::isAlive), "its skeletons should fall with it"));
        y.after(155 + GraveWarden.COLLAPSE_TICKS + GraveWarden.DEATH_TICKS, false, () -> {
            check(helper, w.isRemoved() && !w.showsBarTo(one), "once it is gone its bar should be, too");
            other[0] = y.warden();
        });
        y.after(170 + GraveWarden.COLLAPSE_TICKS + GraveWarden.DEATH_TICKS, true, () -> {
            check(helper, other[0].showsBarTo(one), "another Warden should show its bar");
            other[0].setRemoved(net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK);
            check(helper, !other[0].showsBarTo(one), "its bar should go when its chunk unloads");
        });
    }

    /** What it has been through survives a save. */
    static void remembers(GameTestHelper helper) {
        Yard.at(helper, 9, GraveWardenGameTests::remembers);
    }

    private static void remembers(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(w.getMaxHealth() * 0.3f);
        w.force(GraveWarden.SUMMON);
        y.after(70, true, () -> {
            TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, y.level.registryAccess());
            w.saveWithoutId(out);
            GraveWarden again = GraveWardens.GRAVE_WARDEN.get().create(y.level, EntitySpawnReason.LOAD);
            again.load(TagValueInput.create(ProblemReporter.DISCARDING, y.level.registryAccess(), out.buildResult()));
            check(helper, !again.mounted() && again.summonsUsed() == w.summonsUsed(), "it should still be on foot with its summons counted");
            check(helper, y.box().equals(again.yard()) && !again.unseen(), "it should know its graveyard, and that it has arrived");
            check(helper, again.getHealth() == w.getHealth(), "it should keep its health");
        });
    }

    // ---- The pass: robbed graves, the gathering, the fence ----

    /** A Charge whose line crosses a robbed grave ends in it: stunned 3 s, the grave caves in, a headstone on the line shatters and stands again after. */
    static void trips(GameTestHelper helper) {
        Yard.at(helper, -2, GraveWardenGameTests::trips);
    }

    private static void trips(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setPos(y.spot(0, 0, -10));
        // A robbed grave: its bones gone and the pit above them open.
        BlockPos bones = y.middle.offset(0, -2, -3);
        y.level.setBlock(bones, Blocks.STONE.defaultBlockState(), 2);
        y.level.setBlock(bones.above(), Blocks.AIR.defaultBlockState(), 2);
        w.setPits(List.of(bones));
        BlockPos stone = y.middle.offset(0, 0, -6);
        y.level.setBlock(stone, darktorch.abyss.AbyssBlocks.HEADSTONE.get().defaultBlockState(), 2);
        float full = w.getHealth();
        w.force(GraveWarden.REAR);
        int down = GraveWarden.REAR_TICKS + 20;
        y.after(down, false, () -> {
            check(helper, w.stunned(), "the horse should go down in the robbed grave, action " + w.action() + " at " + w.position().subtract(y.spot(0, 0, 0)));
            check(helper, w.getHealth() < full && w.getHealth() >= full * (1 - GraveWarden.STUMBLE_SHARE) - 0.01f, "the fall should cost a twentieth: " + w.getHealth());
            check(helper, y.level.getBlockState(bones.above()).is(darktorch.abyss.AbyssBlocks.GRAVESOIL.get()), "the grave should cave in");
            check(helper, y.level.getBlockState(stone).isAir(), "the headstone on the line should shatter");
        });
        y.after(down + GraveWarden.STUMBLE_TICKS - 10, false, () -> check(helper, w.stunned(), "it should lie stunned for 3 s"));
        y.after(down + GraveWarden.STUMBLE_TICKS + 5, false, () -> {
            check(helper, !w.stunned(), "after 3 s it should be up");
            check(helper, w.action() == GraveWarden.LOOK, "rising, it should look down into the grave, was doing " + w.action());
            w.setPos(y.spot(0, 0, -10));
            w.setYRot(0);
            w.force(GraveWarden.REAR);
        });
        y.after(down + GraveWarden.STUMBLE_TICKS + 5 + GraveWarden.REAR_TICKS + 50, true, () -> {
            check(helper, !w.stunned() && w.getZ() - y.spot(0, 0, 0).z > 9, "a second Charge should pass over the filled grave, was at " + (w.getZ() - y.spot(0, 0, 0).z));
            w.kill(y.level);
            check(helper, y.level.getBlockState(stone).is(darktorch.abyss.AbyssBlocks.HEADSTONE.get()), "the headstone should stand again when the fight is over");
        });
    }

    /** Raises a shield for a test player, whose use only counts after it has been held a moment. */
    private static void raise(ServerPlayer p) {
        p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
        p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
    }

    private static void turn(ServerPlayer p, float yaw) {
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.yBodyRot = yaw;
    }

    /** The gathering comes from behind: a shield held toward the Warden stops nothing, one held away from it blocks the blade. */
    static void gathers(GameTestHelper helper) {
        Yard.at(helper, -3, GraveWardenGameTests::gathers);
    }

    private static void gathers(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.force(GraveWarden.IDLE);
        ServerPlayer p = y.player(0, 0, 4.5);
        float[] was = new float[1];
        // Facing the Warden, at -z.
        turn(p, 180);
        raise(p);
        helper.onEachTick(() -> {
            if (p.isUsingItem()) p.doTick();
            p.setDeltaMovement(Vec3.ZERO);
        });
        y.after(10, false, () -> {
            check(helper, p.isBlocking(), "the test player's shield should be up");
            was[0] = p.getHealth();
            w.force(GraveWarden.GATHER);
        });
        y.after(10 + GraveWarden.GATHER_WARN + 3, false, () -> {
            check(helper, p.getHealth() < was[0], "a shield held toward the Warden shouldn't stop the gathering: " + was[0] + " -> " + p.getHealth());
            w.force(GraveWarden.IDLE);
            w.pause(100000);
            p.setPos(y.spot(0, 0, 4.5));
            p.setHealth(500);
            // Back to the Warden: the shield faces where the blade comes from.
            turn(p, 0);
            raise(p);
        });
        y.after(10 + GraveWarden.GATHER_WARN + 15, false, () -> {
            check(helper, p.isBlocking(), "the shield should be up again");
            w.force(GraveWarden.GATHER);
        });
        y.after(10 + GraveWarden.GATHER_WARN * 2 + 18, true, () -> check(helper, p.getHealth() == 500, "a shield held away from the Warden should block the blade: " + p.getHealth()));
    }

    /** Above the fence's 12 blocks you are outside: you can't hurt it, and 5 s later it begins to heal. */
    static void ceiling(GameTestHelper helper) {
        Yard.at(helper, -4, GraveWardenGameTests::ceiling);
    }

    private static void ceiling(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(100);
        ServerPlayer p = y.player(0, 13, 6);
        p.getAbilities().flying = true;
        y.after(5, false, () -> {
            check(helper, !w.inYard(p), "13 blocks up should count as outside");
            check(helper, !w.hurtServer(y.level, y.level.damageSources().playerAttack(p), 5) && w.getHealth() == 100, "a blow from over the ceiling shouldn't land");
        });
        y.after(GraveWarden.HEAL_DELAY - 20, false, () -> check(helper, w.getHealth() == 100, "it shouldn't heal before 5 s"));
        y.after(GraveWarden.HEAL_DELAY + 30, true, () -> check(helper, w.getHealth() > 100, "after 5 s it should heal: " + w.getHealth()));
    }

    /** At the fence it rides the inside, keeping level with a robber walking the outside. */
    static void paces(GameTestHelper helper) {
        Yard.at(helper, -5, GraveWardenGameTests::paces);
    }

    private static void paces(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        ServerPlayer p = y.player(HALF + 3, 0, -8);
        helper.onEachTick(() -> p.setDeltaMovement(Vec3.ZERO));
        y.after(100, false, () -> {
            check(helper, Math.abs(w.getZ() - p.getZ()) < 3, "it should keep level with the robber: " + (w.getZ() - p.getZ()));
            p.setPos(y.spot(HALF + 3, 0, 8));
        });
        y.after(200, true, () -> check(helper, Math.abs(w.getZ() - p.getZ()) < 3 && w.getX() > y.spot(HALF - 5, 0, 0).x, "it should follow along the fence: " + w.position().subtract(p.position())));
    }

    // ---- The routine and its variants ----

    /** Its routine always has two choices, never shows a variant before its plain form, and a switch in its file turns one off. */
    static void routine(GameTestHelper helper) {
        Yard.at(helper, -6, GraveWardenGameTests::routine);
    }

    private static void routine(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        ServerPlayer one = y.player(0, 0, 6.5);
        y.after(3, true, () -> {
            w.pause(0);
            java.util.Map<Integer, Integer> seen = new java.util.HashMap<>();
            for (int i = 0; i < 400; i++) seen.merge(w.testPick(one), 1, Integer::sum);
            check(helper, seen.size() >= 2, "it should always have a choice, had only " + seen);
            check(helper, !seen.containsKey(GraveWarden.PASS), "no reap in passing before a plain Reap: " + seen);
            w.testMet(GraveWarden.REAP);
            seen.clear();
            for (int i = 0; i < 400; i++) seen.merge(w.testPick(one), 1, Integer::sum);
            check(helper, seen.containsKey(GraveWarden.PASS), "after a Reap it may reap in passing: " + seen);
            darktorch.boss.Routines.override(GraveWarden.ROUTINE_ID, java.util.Map.of("variant.in_passing", 0.0));
            try {
                seen.clear();
                for (int i = 0; i < 400; i++) seen.merge(w.testPick(one), 1, Integer::sum);
                check(helper, !seen.containsKey(GraveWarden.PASS), "switched off, there is no reap in passing: " + seen);
            } finally {
                darktorch.boss.Routines.override(GraveWarden.ROUTINE_ID, null);
            }
        });
    }

    /** Brought up at the fence, the wheel turns and runs back along a new line, shown first. */
    static void wheels(GameTestHelper helper) {
        Yard.at(helper, -7, GraveWardenGameTests::wheels);
    }

    private static void wheels(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setPos(y.spot(0, 0, -10));
        ServerPlayer one = y.player(6, 0, 2);
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        // How far from the robber it was as the wheel began, and the nearest it came along the wheel.
        double[] begun = {-1}, least = {Double.MAX_VALUE};
        helper.onEachTick(() -> {
            seen.add(w.action());
            if (w.action() == GraveWarden.WHEEL) {
                double d = w.position().distanceTo(one.position());
                if (begun[0] < 0) begun[0] = d;
                least[0] = Math.min(least[0], d);
            }
            if (w.action() == GraveWarden.IDLE && seen.contains(GraveWarden.WHEEL)) w.pause(100000);
            one.setHealth(500);
        });
        w.forceVariant(GraveWarden.REAR);
        y.after(GraveWarden.REAR_TICKS + 60 + GraveWarden.WHEEL_WARN + 50, true, () -> {
            check(helper, seen.contains(GraveWarden.CHARGE) || seen.contains(GraveWarden.CHARGE_REAP), "it should charge first: " + seen);
            check(helper, seen.contains(GraveWarden.WHEEL), "at the fence it should wheel: " + seen);
            check(helper, least[0] < begun[0] - 3, "the wheel should run back toward the robber: " + begun[0] + " away as it began, nearest " + least[0]);
            check(helper, AABB.of(y.box()).contains(w.position()), "it stays inside");
        });
    }

    /** On foot, the return brings the blade back along the same arc: two cuts, the second lighter, 0.65 s apart. */
    static void returns(GameTestHelper helper) {
        Yard.at(helper, -8, GraveWardenGameTests::returns);
    }

    private static void returns(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(w.getMaxHealth() * 0.3f);
        Mob front = y.pig(0, 2.5);
        float[] first = {0};
        y.after(GraveWarden.COLLAPSE_TICKS + 10, false, () -> {
            check(helper, !w.mounted(), "it should be on foot");
            w.forceVariant(GraveWarden.REAP);
        });
        int at = GraveWarden.COLLAPSE_TICKS + 10;
        y.after(at + GraveWarden.REAP_FOOT_CUT + 3, false, () -> {
            first[0] = 100 - front.getHealth();
            check(helper, first[0] > 0, "the first cut should land");
        });
        y.after(at + GraveWarden.REAP_FOOT_CUT + GraveWarden.RETURN_GAP + 3, true, () -> {
            float second = 100 - front.getHealth() - first[0];
            check(helper, second > 0 && second < first[0], "the return should land, lighter: first " + first[0] + ", second " + second);
        });
    }

    /** The wide arc swings out to one side of the straight line, and still comes back to its hand. */
    static void wide(GameTestHelper helper) {
        Yard.at(helper, -9, GraveWardenGameTests::wide);
    }

    private static void wide(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setHealth(w.getMaxHealth() * 0.3f);
        ServerPlayer one = y.player(0, 0, 9);
        double[] most = {0};
        helper.onEachTick(() -> {
            one.setHealth(500);
            for (WardenScythe s : y.level.getEntitiesOfClass(WardenScythe.class, AABB.of(y.box()).inflate(4)))
                most[0] = Math.max(most[0], Math.abs(s.getX() - y.spot(0, 0, 0).x));
        });
        y.after(GraveWarden.COLLAPSE_TICKS + 10, false, () -> w.forceVariant(GraveWarden.THROW));
        y.after(GraveWarden.COLLAPSE_TICKS + 10 + GraveWarden.THROW_RELEASE + 70, true, () -> {
            check(helper, most[0] > 2.5, "it should swing wide of the straight line, went " + most[0] + " to the side");
            check(helper, w.armed(), "it should be back in its hand");
        });
    }

    /** The reap in passing: a canter past with the scythe out to one side, one cut on that side only. */
    static void passes(GameTestHelper helper) {
        Yard.at(helper, -10, GraveWardenGameTests::passes);
    }

    private static void passes(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        w.setPos(y.spot(0, 0, -8));
        ServerPlayer one = y.player(0, 0, 0);
        float[] lost = {0};
        double[] furthest = {-99};
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        helper.onEachTick(() -> {
            seen.add(w.action());
            if (w.action() == GraveWarden.PASS) furthest[0] = Math.max(furthest[0], w.getZ() - y.spot(0, 0, 0).z);
            if (w.action() == GraveWarden.IDLE && seen.contains(GraveWarden.PASS)) w.pause(100000);
            if (one.getHealth() < 500) lost[0] += 500 - one.getHealth();
            one.setHealth(500);
        });
        y.after(2, false, () -> {
            w.testMet(GraveWarden.REAP);
            w.forcePass(one);
        });
        y.after(120, true, () -> {
            check(helper, seen.contains(GraveWarden.PASS), "it should ride by: " + seen);
            check(helper, lost[0] > 0 && lost[0] <= GraveWarden.passDamage(), "one cut as it passes, lost " + lost[0]);
            check(helper, furthest[0] > 1, "it should ride on past, got to " + furthest[0]);
        });
    }

    /** Every string it can throw takes no more than 8 hearts from a player in full Protection IV netherite, and each follow-up hits lighter. */
    static void budget(GameTestHelper helper) {
        GraveWarden w = GraveWardens.GRAVE_WARDEN.get().create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
        var hit = helper.getLevel().damageSources().mobAttack(w);
        float[][] strings = {
                {GraveWarden.chargeDamage(), GraveWarden.wheelDamage()},
                {GraveWarden.reapDamage(), GraveWarden.returnDamage()},
                {GraveWarden.passDamage()}, {GraveWarden.gatherDamage()}, {GraveWarden.scytheDamage()}};
        for (float[] string : strings) {
            float hearts = darktorch.boss.Routines.heartsLost(w, hit, string);
            check(helper, hearts <= darktorch.boss.Routines.STRING_BUDGET_HEARTS, "a string of " + java.util.Arrays.toString(string) + " takes " + hearts + " hearts");
            for (int i = 1; i < string.length; i++)
                check(helper, string[i] <= string[0] * darktorch.boss.Routines.FOLLOW_UP_SHARE, "a follow-up of " + string[i] + " after " + string[0] + " is too heavy");
        }
        helper.succeed();
    }

    /** Its mood follows you: riding the bounds while you are far, riding you down when you come close, each change a harmless look; and a grave robbed mid-fight stops it to look at you. */
    static void moods(GameTestHelper helper) {
        Yard.at(helper, -11, GraveWardenGameTests::moods);
    }

    private static void moods(Yard y) {
        GameTestHelper helper = y.helper;
        GraveWarden w = y.warden();
        ServerPlayer one = y.player(0, 0, 11);
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        helper.onEachTick(() -> {
            seen.add(w.action());
            one.setHealth(500);
        });
        y.after(30, false, () -> {
            check(helper, w.mood().equals(GraveWarden.BOUNDS), "far off, it should ride the bounds, was " + w.mood());
            seen.clear();
            one.setPos(w.position().add(0, 0, 3));
        });
        y.after(45, false, () -> {
            check(helper, w.mood().equals(GraveWarden.RIDING_DOWN), "close, it should ride you down, was " + w.mood());
            check(helper, seen.contains(GraveWarden.LOOK), "the change should be seen: " + seen);
        });
        y.after(80, false, () -> {
            w.force(GraveWarden.IDLE);
            w.robbed(1);
        });
        y.after(83, true, () -> check(helper, w.action() == GraveWarden.LOOK, "a grave robbed in the fight should stop it to look, was doing " + w.action()));
    }
}
