package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.Judgment;
import darktorch.court.Seraph;
import darktorch.court.SeraphCoal;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Seraph, rule by rule (gevurah-boss-seraph.md, Tests). Each test has its own stone floor in the sky. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class SeraphGameTests {
    private SeraphGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("seraph"));
        add(event, env, "judgment_reads_through_netherite", 20, SeraphGameTests::reads);
        add(event, env, "blows_capped_and_held_at_half", 200, SeraphGameTests::capped);
        add(event, env, "dives_after_its_line", 400, SeraphGameTests::dives);
        add(event, env, "a_sword_in_time_stuns_it", 400, SeraphGameTests::sword);
        add(event, env, "an_arrow_stuns_it", 400, SeraphGameTests::arrow);
        add(event, env, "no_dive_while_a_coal_is_live", 600, SeraphGameTests::coalFirst);
        add(event, env, "the_coal_cleanses", 400, SeraphGameTests::cleanses);
        add(event, env, "the_bare_face_burns", 600, SeraphGameTests::gaze);
        add(event, env, "lays_a_coal_among_a_crowd", 300, SeraphGameTests::lays);
        add(event, env, "shamed_after_a_stun", 400, SeraphGameTests::shamed);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int maxTicks, Consumer<GameTestHelper> body) {
        String id = "seraph_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), maxTicks, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static final int HALF = 16;

    /** Where the test's players look, when a test says. */
    private static final Vec3[] looks = new Vec3[1];

    record Floor(GameTestHelper helper, ServerLevel level, BlockPos middle, List<ServerPlayer> players) {
        /** A floor of its own for one test. No two tests may share a storey: they stand close enough that one would clear away the other. */
        static void at(GameTestHelper helper, int storey, Consumer<Floor> test) {
            BlockPos m = helper.absolutePos(new BlockPos(1, 110 + storey * 8, 1));
            Floor f = new Floor(helper, helper.getLevel(), m, new ArrayList<>());
            ChunkPos low = ChunkPos.containing(m.offset(-HALF - 4, 0, -HALF - 4)), high = ChunkPos.containing(m.offset(HALF + 4, 0, HALF + 4));
            ChunkPos.rangeClosed(low, high).forEach(c -> f.level.setChunkForced(c.x(), c.z(), true));
            for (int x = low.x() - 2; x <= high.x() + 2; x++) for (int z = low.z() - 2; z <= high.z() + 2; z++) f.level.getChunk(x, z);
            for (BlockPos p : BlockPos.betweenClosed(m.offset(-HALF, -1, -HALF), m.offset(HALF, -1, HALF))) f.level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
            helper.startSequence().thenWaitUntil(() -> check(helper, f.level.isPositionEntityTicking(m) && f.level.isPositionEntityTicking(m.offset(HALF, 0, HALF)), "its chunks should load"))
                    .thenExecute(() -> test.accept(f));
        }

        Vec3 spot(double x, double y, double z) { return Vec3.atBottomCenterOf(middle).add(x, y, z); }

        String tag() { return "seraph_test_" + middle.getY(); }

        /** A Seraph hanging here, choosing nothing until the test says. */
        Seraph seraph(double x, double y, double z) {
            Seraph s = Court.SERAPH.get().create(level, EntitySpawnReason.TRIGGERED);
            s.setPos(spot(x, y, z));
            s.hold(true);
            s.setPersistenceRequired();
            s.addTag(tag());
            level.addFreshEntity(s);
            return s;
        }

        /** Any creature, tagged as this test's. It stays: with a player only in some other test, far off, the game would remove it at once. */
        <T extends Entity> T add(T e, double x, double y, double z) {
            if (e instanceof net.minecraft.world.entity.Mob mob) mob.setPersistenceRequired();
            e.setPos(spot(x, y, z));
            e.addTag(tag());
            level.addFreshEntity(e);
            return e;
        }

        ServerPlayer player(double x, double z) {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "witness"), false);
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
            Vec3 at = spot(x, 0, z);
            p.setPos(at.x, at.y, at.z);
            players.add(p);
            return p;
        }

        void done() {
            for (ServerPlayer p : players) level.getServer().getPlayerList().remove(p);
            // Only what this test made: the floors of other tests are near, above and below.
            level.getEntities((Entity) null, new AABB(middle).inflate(HALF + 8, 30, HALF + 8), e -> e.entityTags().contains(tag())).forEach(Entity::discard);
            level.getEntities((Entity) null, new AABB(middle).inflate(HALF, 3, HALF), e -> e instanceof net.minecraft.world.entity.item.ItemEntity || e instanceof SeraphCoal).forEach(Entity::discard);
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-HALF, -1, -HALF), middle.offset(HALF, -1, HALF))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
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
    }

    /** Hearts are hearts through full enchanted netherite: the raw damage works back to them. */
    static void reads(GameTestHelper helper) {
        for (double hearts : new double[] {1, 5, 6})
            check(helper, Math.abs(Judgment.through(Judgment.raw(hearts)) - hearts * 2) < 0.01, "raw damage for " + hearts + " hearts should take " + hearts + " hearts through netherite");
        check(helper, Judgment.raw(6) > Judgment.raw(5), "more hearts should need more damage");
        helper.succeed();
    }

    /** No blow takes more than 40, and damage stops at half until its face is bare. */
    static void capped(GameTestHelper helper) {
        Floor.at(helper, 0, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 2, 3);
            s.hurtServer(f.level, f.level.damageSources().playerAttack(p), 100);
            check(helper, Math.abs(s.getHealth() - 160) < 0.01, "a blow of 100 should take only 40, health " + s.getHealth());
            for (int i = 0; i < 5; i++) {
                s.damageCooldownTime = 0;
                s.hurtServer(f.level, f.level.damageSources().playerAttack(p), 40);
            }
            check(helper, Math.abs(s.getHealth() - 100) < 0.01, "nothing should take it below half before the unveiling, health " + s.getHealth());
            f.after(Seraph.UNVEIL + 5, true, () -> check(helper, s.bare(), "at half it should unveil"));
        });
    }

    /** The line, three notes and a rest; the dive at 1.7 s; it strikes whoever stands on the line. */
    static void dives(GameTestHelper helper) {
        Floor.at(helper, 1, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 10, 6);
            s.target(p);
            s.lineUp();
            StringBuilder trail = new StringBuilder();
            for (int t = 30; t < Seraph.DIVE_AT + 20; t++) helper.runAfterDelay(t, () -> trail.append(String.format(" %.1f/%d/%s/%.0f", s.getZ() - p.getZ(), s.action(), s.isRemoved() ? s.getRemovalReason() + "-" + s.getLastDamageSource() : "", s.getHealth())));
            f.after(Seraph.DIVE_AT - 2, false, () -> check(helper, s.action() == Seraph.LINE && p.getHealth() == 500, "it should still hang at its end of the line"));
            f.after(Seraph.DIVE_AT + 1, false, () -> check(helper, s.action() == Seraph.DIVE, "it should dive at 1.7 s"));
            f.after(Seraph.DIVE_AT + 20, true, () -> check(helper, p.getHealth() < 500, "the dive should strike the player on its line: player at " + p.position() + " health " + p.getHealth() + ", seraph at " + s.position() + " action " + s.action() + " trail" + trail));
        });
    }

    /** A sword swung in the last 0.4 s, standing on the line: it is struck out of the air, and the player takes nothing. */
    static void sword(GameTestHelper helper) {
        Floor.at(helper, 2, f -> {
            ServerPlayer p = f.player(0, 0);
            p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            Seraph s = f.seraph(0, 10, 6);
            s.target(p);
            s.lineUp();
            // It reaches the player 14 blocks down the line, 11 or 12 ticks into the dive: swing 4 ticks before.
            f.after(Seraph.DIVE_AT + 7, false, () -> s.swungBy(p));
            f.after(Seraph.DIVE_AT + 16, true, () -> {
                check(helper, s.action() == Seraph.STUNNED, "a sword swung in time should stun it, action " + s.action());
                check(helper, p.getHealth() == 500, "and the player should take nothing, health " + p.getHealth());
            });
        });
    }

    /** An arrow that hits it in the dive brings it down. */
    static void arrow(GameTestHelper helper) {
        Floor.at(helper, 3, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 10, 6);
            s.target(p);
            s.lineUp();
            f.after(Seraph.DIVE_AT + 3, false, () -> {
                var arrow = net.minecraft.world.entity.EntityTypes.ARROW.create(f.level, EntitySpawnReason.TRIGGERED);
                arrow.setOwner(p);
                arrow.setPos(s.position());
                s.hurtServer(f.level, f.level.damageSources().arrow(arrow, p), 6);
                arrow.discard();
            });
            f.after(Seraph.DIVE_AT + 5, true, () -> check(helper, s.action() == Seraph.STUNNED, "an arrow in the dive should stun it, action " + s.action()));
        });
    }

    /** While its coal is live it never dives. */
    static void coalFirst(GameTestHelper helper) {
        Floor.at(helper, 4, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 10, 3);
            s.target(p);
            s.throwCoal();
            s.hold(false);
            boolean[] wasLive = {false};
            for (int t = 1; t < 100; t++)
                helper.runAfterDelay(t, () -> {
                    if (s.coalLive()) wasLive[0] = true;
                    check(helper, !(s.coalLive() && (s.action() == Seraph.LINE || s.action() == Seraph.DIVE)), "it shouldn't dive while its coal is live");
                });
            f.after(100, true, () -> check(helper, wasLive[0], "the coal should have been thrown"));
        });
    }

    /** A coal that bursts on you takes 5 hearts, burns off Wrath and Wither, and lets you look at the face for 6 seconds. */
    static void cleanses(GameTestHelper helper) {
        Floor.at(helper, 5, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 6, 4);
            darktorch.abyss.Gevurah.setWrath(p, 3);
            p.addEffect(new MobEffectInstance(MobEffects.WITHER, 400));
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 400));
            SeraphCoal c = new SeraphCoal(Court.COAL.get(), f.level);
            c.setOwner(s);
            c.addTag(f.tag());
            c.setPos(p.position());
            f.level.addFreshEntity(c);
            c.stickTo(p);
            f.after(SeraphCoal.FUSE + 3, true, () -> {
                check(helper, c.isRemoved(), "the coal should have burst");
                check(helper, p.getHealth() < 490, "it should have hurt, health " + p.getHealth() + " at " + p.position() + " alive " + p.isAlive() + " fire " + p.isOnFire() + " in water " + p.isInWater() + " hurt by " + p.getLastDamageSource() + " invulnerable " + p.isInvulnerable() + " difficulty " + f.level.getDifficulty());
                check(helper, darktorch.abyss.Gevurah.wrath(p) == 0 && !p.hasEffect(MobEffects.WITHER), "it should burn off Wrath and Wither");
                check(helper, p.hasEffect(MobEffects.NAUSEA), "but not the ascent curse");
                check(helper, p.hasEffect(Court.CLEANSED), "and give the licence to look");
            });
        });
    }

    /** Bare: 0.4 s of looking does nothing, 0.6 s sets you alight; a pumpkin changes nothing; looking during a dive is safe. */
    static void gaze(GameTestHelper helper) {
        Floor.at(helper, 6, f -> {
            ServerPlayer p = f.player(0, 0);
            p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
            Seraph s = f.seraph(0, 6, 6);
            s.unveilNow();
            Runnable look = () -> looks[0] = s.position().add(0, 1.3, 0).subtract(p.getEyePosition()).normalize();
            Seraph.VIEW = who -> who == p && looks[0] != null ? looks[0] : who.getLookAngle();
            // The helper keeps one time per Runnable, so each tick needs a Runnable of its own.
            for (int t = 0; t < 14; t++) helper.runAfterDelay(t, new Runnable() { public void run() { look.run(); } });
            f.after(8, false, () -> check(helper, !p.isOnFire(), "0.4 s of looking should do nothing"));
            f.after(13, false, () -> {
                check(helper, p.isOnFire() && p.getHealth() < 500, "0.6 s of looking should set the player alight, even in a pumpkin: " + s.lookReport(f.level, p) + " looking " + s.looking(f.level, p) + " burns " + s.burnsToLook() + " rot " + p.getXRot() + "/" + p.getYRot() + " removed " + s.isRemoved() + " fire " + p.isOnFire() + " health " + p.getHealth() + " eye " + p.getEyePosition() + " seraph " + s.position());
                p.clearFire();
                p.setHealth(500);
                s.target(p);
                s.lineUp();
            });
            for (int t = 14; t < 14 + Seraph.DIVE_AT - 2; t++) helper.runAfterDelay(t, new Runnable() { public void run() { look.run(); } });
            f.after(14 + Seraph.DIVE_AT - 3, true, () -> {
                looks[0] = null;
                Seraph.VIEW = net.minecraft.world.entity.player.Player::getLookAngle;
                check(helper, !p.isOnFire() && p.getHealth() == 500, "looking at it as it lines up a dive should be safe");
            });
        });
    }

    /** Two creatures within 6 of each other: it comes down and lays the coal between them, a coal that waits longer and bursts wider. */
    static void lays(GameTestHelper helper) {
        Floor.at(helper, 7, f -> {
            ServerPlayer p = f.player(0, 0);
            f.add(net.minecraft.world.entity.EntityTypes.PIG.create(f.level, EntitySpawnReason.TRIGGERED), 3, 0, 0);
            Seraph s = f.seraph(0, 10, 3);
            s.target(p);
            s.hold(false);
            f.after(100, true, () -> {
                Vec3 mid = p.position().add(1.5, 0, 0);
                var laid = f.level.getEntitiesOfClass(SeraphCoal.class, new net.minecraft.world.phys.AABB(mid, mid).inflate(4), SeraphCoal::laid);
                check(helper, !laid.isEmpty(), "it should have laid a coal between the two, action " + s.action());
            });
        });
    }

    /** Up from a stun it is shamed: it climbs higher than it circles, and opens with a coal, not a dive. */
    static void shamed(GameTestHelper helper) {
        Floor.at(helper, 8, f -> {
            ServerPlayer p = f.player(0, 0);
            Seraph s = f.seraph(0, 6, 3);
            s.target(p);
            s.hold(false);
            s.stunNow();
            for (int t = 1; t < 200; t++)
                helper.runAfterDelay(t, () -> check(helper, s.action() != Seraph.LINE && s.action() != Seraph.DIVE, "shamed, it shouldn't dive"));
            helper.runAfterDelay(Seraph.STUN + Seraph.CLIMB_TICKS + 30, () -> check(helper, s.mood() == Seraph.Mood.SHAMED && s.getY() - p.getY() > 13,
                    "it should be shamed and high: " + s.mood() + ", " + (s.getY() - p.getY()) + " up"));
            f.after(200, true, () -> {});
        });
    }
}
