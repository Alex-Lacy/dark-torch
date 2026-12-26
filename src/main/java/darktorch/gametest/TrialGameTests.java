package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkFluids;
import darktorch.DarkTorchMod;
import darktorch.court.Accuser;
import darktorch.court.Court;
import darktorch.court.Executioner;
import darktorch.court.Shackles;
import darktorch.court.Seraph;
import darktorch.court.trial.Arena;
import darktorch.court.trial.Trial;
import darktorch.court.trial.TrialBlocks;
import io.netty.channel.embedded.EmbeddedChannel;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Gevurah's trial by combat: the arena, the rounds, the door out and its winnings, and what dying costs (abyss-gevurah-spec.md 11). */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class TrialGameTests {
    private TrialGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("trial"));
        add(event, env, "arena", TrialGameTests::arena);
        add(event, env, "executioner_worth_past_the_cap", TrialGameTests::worth);
        add(event, env, "no_boss_rises_as_golachab", TrialGameTests::noGolachab);
        add(event, env, "rounds_and_winnings", TrialGameTests::rounds);
        add(event, env, "dying_loses_all", TrialGameTests::dying);
        add(event, env, "accuser_charge_sheet", TrialGameTests::chargeSheet);
        add(event, env, "accuser_wrath_follows", TrialGameTests::wrath);
        add(event, env, "accuser_so_sworn", TrialGameTests::sworn);
        add(event, env, "accuser_throws_a_brand_at_the_still", TrialGameTests::thrown);
        add(event, env, "accuser_reads_in_pairs", TrialGameTests::pairs);
        add(event, env, "accuser_pressed_reads_on_a_brand", TrialGameTests::pressed);
        add(event, env, "round_four_rules", TrialGameTests::roundFour);
        add(event, env, "executioner_chop_and_shots", TrialGameTests::chop);
        add(event, env, "executioner_block_scene", TrialGameTests::blockScene);
        add(event, env, "executioner_sentence", TrialGameTests::sentence);
        add(event, env, "executioner_double_chop", TrialGameTests::doubleChop);
        add(event, env, "executioner_full_turn", TrialGameTests::fullTurn);
        add(event, env, "executioner_waits_at_the_block", TrialGameTests::waits);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "trial_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 1200, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    /** A sixth kill raises a Golachab, but never from a boss: the Bailiff stays down and the Wrath isn't spent. */
    @SuppressWarnings("removal")
    private static void noGolachab(GameTestHelper helper) {
        var b = helper.spawn(darktorch.court.Court.BAILIFF.get(), new BlockPos(1, 1, 1));
        var p = helper.makeMockServerPlayerInLevel();
        darktorch.abyss.Gevurah.setWrath(p, darktorch.abyss.Gevurah.MOST);
        darktorch.abyss.Gevurah.killed(p, b);
        check(helper, darktorch.abyss.Gevurah.wrath(p) == darktorch.abyss.Gevurah.MOST, "the Bailiff rose as a Golachab");
        b.discard();
        p.discard();
        helper.succeed();
    }

    /** Past the game's cap of 1,024 a blow takes a share: worth 1,500, a blow of 15 takes 10.24; at his 2,000 now, 7.68. */
    private static void worth(GameTestHelper helper) {
        var e = helper.spawn(darktorch.court.Court.EXECUTIONER.get(), new BlockPos(1, 1, 1));
        check(helper, e.getMaxHealth() == 1024, "his max health is " + e.getMaxHealth());
        float took = darktorch.boss.BossHealth.take(e, 1500, 15);
        check(helper, Math.abs(took - 10.24f) < 0.01f, "a blow of 15 took " + took);
        float now = darktorch.boss.BossHealth.take(e, Executioner.worth(), 15);
        check(helper, Math.abs(now - 15 * 1024 / Executioner.worth()) < 0.01, "at his worth now a blow of 15 took " + now);
        // A boss grown past the cap for more fighters: half its health lost stays half, and a blow takes half as much.
        var pig = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(1, 1, 1));
        pig.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(800);
        pig.setHealth(400);
        darktorch.boss.BossHealth.setWorth(pig, 2048);
        check(helper, pig.getMaxHealth() == 1024 && Math.abs(pig.getHealth() - 512) < 0.01f, "grown: " + pig.getHealth() + " of " + pig.getMaxHealth());
        check(helper, darktorch.boss.BossHealth.take(pig, 10) == 5, "a blow of 10 on a boss worth 2,048 took " + darktorch.boss.BossHealth.take(pig, 10));
        pig.discard();
        e.discard();
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** An arena's middle for a test, with its chunks held. */
    private static BlockPos place(GameTestHelper helper, int slot) {
        // Each test's arena has its own place, far from the test grid and from each other, so that one test's arena never builds over another's ring.
        BlockPos m = new BlockPos(40_000 + slot * 200, 240, 40_000);
        ServerLevel level = helper.getLevel();
        DarkTorchGameTests.awake(level, m.offset(-40, 0, -40), m.offset(40, 0, 40));
        return m;
    }

    private static ServerPlayer player(ServerLevel level, double x, double y, double z) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "challenger"), false);
        ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {
            @Override public GameType gameMode() { return GameType.SURVIVAL; }
            @Override public boolean isInvulnerableTo(ServerLevel l, DamageSource s) { return false; }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
        p.setGameMode(GameType.SURVIVAL);
        p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
        p.setHealth(500);
        p.setPos(x, y, z);
        return p;
    }

    /** A ring for the test: a floor, the gong and the rewards chest, beside the arena. */
    private static BlockPos ring(ServerLevel level, BlockPos middle) {
        BlockPos gong = middle.offset(34, 1, 0);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) level.setBlock(gong.offset(dx, -2, dz), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(gong, TrialBlocks.GONG.get().defaultBlockState(), 2);
        level.setBlock(gong.offset(2, -1, 2), TrialBlocks.REWARDS.get().defaultBlockState(), 2);
        return gong;
    }

    private static void cleanRing(ServerLevel level, BlockPos gong) {
        for (BlockPos at : BlockPos.betweenClosed(gong.offset(-4, -2, -4), gong.offset(4, 2, 4))) level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
        level.getEntities((Entity) null, new AABB(gong).inflate(6), e -> e instanceof net.minecraft.world.entity.item.ItemEntity).forEach(Entity::discard);
    }

    /** It is built as the spec says, and its floor falls into lava by rounds, sparing the causeways. */
    static void arena(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos m = place(helper, 0);
        Arena a = new Arena(level, m);
        a.build();
        try {
            check(helper, level.getBlockState(m).is(TrialBlocks.CHOPPING_BLOCK.get()), "the chopping block should stand in the middle");
            check(helper, level.getBlockState(m.offset(21, -1, 0)).is(TrialBlocks.TRIBUNAL_STONE.get()), "the floor should reach 21 out");
            check(helper, level.getBlockState(m.offset(0, Arena.ROOF, 0)).is(TrialBlocks.TRIBUNAL_GRATE.get()), "the grate should be 16 over the floor");
            check(helper, level.getBlockState(m.offset(23, 5, 0)).is(TrialBlocks.TRIBUNAL_STONE.get()), "the wall should stand at 23");
            BlockPos gate0 = m.offset(0, 1, 22);
            check(helper, level.getBlockState(gate0).is(TrialBlocks.TRIBUNAL_GRATE.get()), "gate 0, to the south, should be shut by a grate: " + level.getBlockState(gate0));
            a.fall(2);
            check(helper, a.floor() == 19, "round 2's floor should reach 19, not " + a.floor());
            check(helper, level.getBlockState(m.offset(-20, -1, 0)).is(DarkFluids.DARK_LAVA_BLOCK.get()), "the outer 3 should fall into dark lava");
            check(helper, level.getBlockState(m.offset(0, -1, 20)).is(TrialBlocks.TRIBUNAL_STONE.get()), "the causeway to gate 0 should stay");
            check(helper, level.getBlockState(m.offset(-20, -2, 0)).is(TrialBlocks.TRIBUNAL_STONE.get()), "the lava should lie flush, with stone under it");
            check(helper, Trial.trickleAt(7) == Court.SERAPH.get() && Trial.trickleAt(1) == Court.BAILIFF.get(), "round 3's eighth arrival should be a Seraph, its second a Bailiff");
        } finally {
            a.wipe();
        }
        check(helper, level.getBlockState(m.offset(21, -1, 0)).isAir(), "wiped, nothing should be left");
        helper.succeed();
    }

    /** 5 s of grace, waves of 8 from the gates, the next when half are dead; won, the door out pays the winnings into the ring's chest. */
    static void rounds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos m = place(helper, 1);
        BlockPos gong = ring(level, m);
        ServerPlayer p = player(level, gong.getX() + 0.5, gong.getY(), gong.getZ() + 2.5);
        Trial.Fight f = Trial.start(p, level, gong, level, m, 900);
        Runnable done = () -> {
            if (Trial.of(p) != null) Trial.end(level.getServer(), Trial.of(p), false);
            level.getServer().getPlayerList().remove(p);
            cleanRing(level, gong);
        };
        helper.runAfterDelay(Trial.LOAD - 5, () -> {
            try {
                check(helper, Trial.left(f) == 0, "nothing should come in the 5 s of grace");
                check(helper, f.arena.inside(p.position()), "the challenger should be in the arena");
                check(helper, Trial.inSession(level.dimension(), gong), "the ring's gong should be in session");
            } catch (RuntimeException e) { done.run(); throw e; }
        });
        helper.runAfterDelay(Trial.LOAD + 5, () -> {
            try {
                check(helper, f.round() == 1 && Trial.left(f) == 8, "round 1 should open with 8 husks, not " + Trial.left(f));
                // Kill half the wave: the next comes.
                level.getEntities((Entity) null, f.arena.box(), e -> e.entityTags().contains(Trial.TAG)).stream().limit(4).forEach(e -> ((Mob) e).kill(level));
            } catch (RuntimeException e) { done.run(); throw e; }
        });
        helper.runAfterDelay(Trial.LOAD + 8, () -> {
            try {
                check(helper, Trial.left(f) == 12, "with half the first wave dead the second should come: " + Trial.left(f));
                check(helper, Trial.of(p) == f, "the fight should go on");
                Trial.leaveForTest(p);
                check(helper, Trial.of(p) == f, "there should be no way out mid-round");
            } catch (RuntimeException e) { done.run(); throw e; }
        });
        // Kill everything as it comes until the round is won.
        for (int t = Trial.LOAD + 10; t < Trial.LOAD + 40; t++)
            helper.runAfterDelay(t, () -> level.getEntities((Entity) null, f.arena.box(), e -> e.entityTags().contains(Trial.TAG) && e.isAlive()).forEach(e -> ((Mob) e).kill(level)));
        helper.runAfterDelay(Trial.LOAD + 45, () -> {
            try {
                check(helper, f.phase() == Trial.BETWEEN, "with all three waves dead the round should be won, not phase " + f.phase() + ", left " + Trial.left(f));
                check(helper, level.getBlockState(f.arena.middle.offset(-3, 0, 0)).is(TrialBlocks.DOOR_OUT.get()), "the door out should appear");
                check(helper, level.getBlockState(f.arena.middle.offset(3, 0, 0)).is(TrialBlocks.GONG.get()), "and the gong for the next round");
                check(helper, !f.winnings().isEmpty(), "round 1 should add winnings");
                Trial.leaveForTest(p);
                check(helper, Trial.of(p) == null, "the door should end the trial");
                check(helper, p.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(gong)) < 6, "the challenger should be back at the ring: " + p.position());
                var box = (TrialBlocks.Rewards) level.getBlockEntity(gong.offset(2, -1, 2));
                check(helper, box != null && !box.of(p.getUUID()).isEmpty(), "the winnings should wait in the ring's chest");
                check(helper, !Trial.inSession(level.dimension(), gong), "the gong should be free again");
                Trial.strikeForTest(level, gong, p);
                check(helper, Trial.of(p) == null, "the same ring shouldn't take them again for 3 days");
            } finally {
                done.run();
            }
            helper.succeed();
        });
    }

    /** Dying in a round loses every winning, and what was carried comes out at the ring. */
    static void dying(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos m = place(helper, 2);
        BlockPos gong = ring(level, m);
        ServerPlayer p = player(level, gong.getX() + 0.5, gong.getY(), gong.getZ() + 2.5);
        p.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
        Trial.Fight f = Trial.start(p, level, gong, level, m, 901);
        helper.runAfterDelay(Trial.LOAD + 5, () -> p.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE));
        helper.runAfterDelay(Trial.LOAD + 10, () -> {
            try {
                check(helper, Trial.of(p) == null, "dying should end the trial");
                var box = (TrialBlocks.Rewards) level.getBlockEntity(gong.offset(2, -1, 2));
                check(helper, box != null && box.of(p.getUUID()).isEmpty(), "no winnings after a death");
                boolean sword = !level.getEntities((Entity) null, new AABB(gong).inflate(5), e -> e instanceof net.minecraft.world.entity.item.ItemEntity i && i.getItem().is(net.minecraft.world.item.Items.IRON_SWORD)).isEmpty();
                check(helper, sword, "what they carried should come out at the ring");
                check(helper, level.getBlockState(f.arena.middle).isAir(), "the arena should be wiped");
            } finally {
                level.getServer().getPlayerList().remove(p);
                cleanRing(level, gong);
            }
            helper.succeed();
        });
    }

    // ---- Round 4: the Accuser ----

    /** A fight already at round 4, with the challenger standing still 8 blocks from the Accuser, who is past his entrance. */
    private static Trial.Fight four(GameTestHelper helper, int slot, ServerPlayer[] who, BlockPos[] ring) {
        ServerLevel level = helper.getLevel();
        BlockPos m = place(helper, slot);
        BlockPos gong = ring(level, m);
        ServerPlayer p = player(level, gong.getX() + 0.5, gong.getY(), gong.getZ() + 2.5);
        Trial.Fight f = Trial.start(p, level, gong, level, m, 902 + slot);
        Trial.skipTo(f, 4);
        p.teleportTo(level, m.getX() + 0.5, m.getY(), m.getZ() + 8.5, java.util.Set.of(), 0, 0, true);
        Accuser a = f.accuser();
        a.skipEntrance();
        a.hold(true);
        who[0] = p;
        ring[0] = gong;
        return f;
    }

    private static void over(ServerLevel level, ServerPlayer p, BlockPos gong) {
        if (Trial.of(p) != null) Trial.end(level.getServer(), Trial.of(p), false);
        level.getServer().getPlayerList().remove(p);
        cleanRing(level, gong);
    }

    /** A witness of his own, killed by the challenger. */
    private static void slay(ServerLevel level, Trial.Fight f, ServerPlayer p, net.minecraft.world.entity.EntityType<? extends Mob> type) {
        Mob m = type.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        m.snapTo(f.arena.middle.getX() + 5.5, f.arena.middle.getY(), f.arena.middle.getZ() + 0.5, 0, 0);
        m.addTag(Trial.TAG);
        level.addFreshEntity(m);
        m.hurtServer(level, level.damageSources().playerAttack(p), 100000);
        if (m.isAlive()) m.kill(level);
    }

    /** Rolled, he takes no harm. No kills, two lines; four kills, six, and the seals say so. Open, no more than a tenth of him in 2 s. */
    static void chargeSheet(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 3, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        helper.runAfterDelay(2, () -> {
            try {
                check(helper, !a.hurtServer(level, level.damageSources().playerAttack(p), 50) && a.getHealth() == Accuser.HEALTH, "blows should ring off the rolled scroll");
                check(helper, a.seals() == 2, "with no kills there should be 2 seals, not " + a.seals());
                a.readNow();
                check(helper, a.lines().size() == 2, "with no kills the reading should be 2 lines, not " + a.lines().size());
                a.skipEntrance();
                for (int k = 0; k < 4; k++) slay(level, f, p, darktorch.abyss.mob.GevurahMobs.HUSK.get());
                check(helper, a.seals() == 6, "four kills should hang 6 seals, not " + a.seals());
                a.readNow();
                a.hold(false);
                check(helper, a.lines().size() == 6, "with four kills the reading should be 6 lines, not " + a.lines().size());
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(2 + Accuser.OPEN + 3, () -> {
            try {
                check(helper, a.open(), "he should be open once the first line is read, action " + a.action());
                check(helper, !a.marks().isEmpty(), "the first line should put a mark under the challenger");
                check(helper, !level.getEntitiesOfClass(darktorch.court.FireMark.class, p.getBoundingBox().inflate(1), m -> m.radius() == 1.5f).isEmpty(), "and the mark should be there to be seen");
                a.hurtServer(level, level.damageSources().playerAttack(p), 300);
                check(helper, a.getHealth() >= Accuser.HEALTH * 0.9f - 0.01f, "no more than a tenth should go in one blow: " + a.getHealth());
                p.setInvulnerableTime(0);
                a.setInvulnerableTime(0);
                a.hurtServer(level, level.damageSources().playerAttack(p), 300);
                check(helper, a.getHealth() >= Accuser.HEALTH * 0.9f - 0.01f, "nor in 2 s: " + a.getHealth());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** A kill at three Wrath is written in red: its mark follows the challenger for a second, then stays. */
    static void wrath(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 4, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        int third = 2 + Accuser.OPEN + 2 * Accuser.LINE;
        helper.runAfterDelay(2, () -> {
            try {
                darktorch.abyss.Gevurah.setWrath(p, 3);
                slay(level, f, p, darktorch.abyss.mob.GevurahMobs.HUSK.get());
                a.readNow();
                a.hold(false);
                check(helper, a.lines().get(2) == Accuser.Charge.WRATH, "the kill in wrath should be the third line: " + a.lines());
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(third + 2, () -> p.teleportTo(level, p.getX() + 4, p.getY(), p.getZ(), java.util.Set.of(), 0, 0, true));
        helper.runAfterDelay(third + 4, () -> {
            try {
                boolean follows = a.marks().stream().anyMatch(mk -> Math.abs(mk.at.x - p.getX()) < 0.3 && Math.abs(mk.at.z - p.getZ()) < 0.3 && mk.r == 1.5);
                check(helper, follows, "the red mark should follow the challenger");
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(third + Accuser.FOLLOW + 4, () -> p.teleportTo(level, p.getX() - 4, p.getY(), p.getZ(), java.util.Set.of(), 0, 0, true));
        helper.runAfterDelay(third + Accuser.FOLLOW + 6, () -> {
            try {
                boolean stayed = a.marks().stream().anyMatch(mk -> Math.abs(mk.at.x - (p.getX() + 4)) < 0.3 && Math.abs(mk.at.z - p.getZ()) < 0.3);
                check(helper, stayed, "after a second it should stop following and stay");
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** Stand still for 4 s when a brand is due and he throws it where you stand; its pillar rises half a second after it lands. */
    static void thrown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 10, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        float[] before = new float[1];
        helper.runAfterDelay(2, () -> {
            a.restFor(600);
            a.brandDue();
            a.hold(false);
        });
        int lands = 2 + Accuser.STILL + 4 + Accuser.THROW;
        helper.runAfterDelay(lands - Accuser.THROW + 2, () -> {
            try {
                check(helper, a.action() == Accuser.THROWING, "after 4 s standing still he should draw back to throw, action " + a.action());
                p.setInvulnerableTime(0);
                before[0] = p.getHealth();
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(lands + Accuser.THROWN_RISE - 10, () -> before[0] = justHurt(level, p));
        // While that hurt still shelters them (over 10 ticks left of it), so only the pillar can have landed.
        helper.runAfterDelay(lands + Accuser.THROWN_RISE - 2, () -> {
            try {
                check(helper, a.brands().stream().anyMatch(b -> Math.hypot(b.x - p.getX(), b.z - p.getZ()) < 0.6), "the brand should land where the challenger stands: " + a.brands());
                check(helper, p.getHealth() < before[0] - 1, "its pillar should rise there: " + before[0] + " -> " + p.getHealth());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** Five lines or more: the last two are read together, one mark under the challenger and one 6 blocks ahead, and the reading is a line shorter. */
    static void pairs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 11, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        helper.runAfterDelay(2, () -> {
            try {
                for (int k = 0; k < 3; k++) slay(level, f, p, darktorch.abyss.mob.GevurahMobs.HUSK.get());
                p.setYRot(0);
                a.readNow();
                a.hold(false);
                check(helper, a.lines().size() == 5 && a.paired(), "three kills should make 5 lines, read with the last two paired: " + a.lines() + " " + a.paired());
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        int pair = 2 + Accuser.OPEN + 3 * Accuser.LINE;
        helper.runAfterDelay(pair + 2, () -> {
            try {
                Vec3 ahead = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(Accuser.AHEAD));
                check(helper, a.marks().stream().anyMatch(mk -> Math.hypot(mk.at.x - ahead.x, mk.at.z - ahead.z) < 0.6), "the paired line should mark 6 blocks ahead of the challenger");
                check(helper, a.marks().stream().anyMatch(mk -> Math.hypot(mk.at.x - p.getX(), mk.at.z - p.getZ()) < 0.6), "and one under them");
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(pair + Accuser.LINE + 2, () -> {
            try {
                check(helper, a.action() == Accuser.HOLDING, "with the pair read there is no fifth line to wait for, action " + a.action());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** Hurt by a tenth of himself in one reading, he is pressed, and goes to read from on top of one of his brands. */
    static void pressed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 12, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        Vec3[] brand = new Vec3[1];
        helper.runAfterDelay(2, () -> {
            brand[0] = new Vec3(a.getX() + 3, a.getY(), a.getZ() - 1);
            a.brandNow(brand[0]);
            a.readNow();
            a.hold(false);
        });
        helper.runAfterDelay(2 + Accuser.OPEN + 2, () -> a.hurtServer(level, level.damageSources().playerAttack(p), 300));
        int shut = 2 + Accuser.OPEN + 2 * Accuser.LINE + Accuser.HOLD + 2;
        helper.runAfterDelay(shut, () -> {
            try {
                check(helper, a.pressed() == Accuser.PRESSED_READINGS && a.mood() == Accuser.Mood.PRESSED, "a tenth in one reading should press him: " + a.pressed() + " " + a.mood());
                a.restFor(1);
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(shut + 60, () -> {
            try {
                check(helper, Math.hypot(a.getX() - brand[0].x, a.getZ() - brand[0].z) < 1.5 && (a.action() == Accuser.OPENING || a.action() == Accuser.READING || a.action() == Accuser.HOLDING),
                        "pressed, he should read standing on his brand: " + a.position() + " brand " + brand[0] + " action " + a.action());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** Taken to half he swears: from then every reading ends with every brand erupting 2.5 s after the last line. */
    static void sworn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 5, who, ring);
        ServerPlayer p = who[0];
        Accuser a = f.accuser();
        // Two lines: the last is read OPEN + LINE after the scroll opens; the brands erupt 50 ticks after that.
        int last = 2 + Accuser.OPEN + Accuser.LINE, erupt = last + 50;
        float[] before = new float[1];
        helper.runAfterDelay(2, () -> {
            a.setHealth(Accuser.HEALTH / 2 + 1);
            a.brandNow(p.position());
            a.readNow();
            a.hold(false);
        });
        helper.runAfterDelay(2 + Accuser.OPEN + 2, () -> {
            try {
                a.hurtServer(level, level.damageSources().playerAttack(p), 50);
                check(helper, a.formTwo() && a.getHealth() == Accuser.HEALTH / 2, "he should stop at half and turn to form two: " + a.getHealth());
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(erupt - 2, () -> {
            p.setInvulnerableTime(0);
            before[0] = p.getHealth();
        });
        helper.runAfterDelay(erupt + 4, () -> {
            try {
                check(helper, p.getHealth() < before[0] - 1, "the brand under the challenger should erupt 2.5 s after the last line: " + before[0] + " -> " + p.getHealth());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** In round 4 a placed block burns in 4 s, no water goes down, no husk comes while a Seraph lives, and his death burns the rest and wins it. */
    static void roundFour(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = four(helper, 6, who, ring);
        ServerPlayer p = who[0];
        BlockPos placed = f.arena.middle.offset(6, 0, 6);
        helper.runAfterDelay(2, () -> {
            try {
                Trial.placeForTest(p, placed, Blocks.COBBLESTONE.defaultBlockState());
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
                var use = new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem(p, net.minecraft.world.InteractionHand.MAIN_HAND);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(use);
                check(helper, use.isCanceled(), "a water bucket shouldn't be usable in the arena");
                Trial.witnessesNow(f);
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(30, () -> {
            try {
                long seraphs = level.getEntities((Entity) null, f.arena.box(), e -> e instanceof Seraph && e.isAlive()).size();
                long husks = level.getEntities((Entity) null, f.arena.box(), e -> e.getType() == darktorch.abyss.mob.GevurahMobs.HUSK.get() && e.isAlive()).size();
                check(helper, seraphs == 1 && husks == 0, "a Seraph should come, and no husk while it lives: " + seraphs + " Seraphs, " + husks + " husks");
                check(helper, level.getBlockState(placed).is(Blocks.COBBLESTONE), "the placed block should still stand at 1.5 s");
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(2 + Trial.BURN_PLACED + 3, () -> {
            try {
                check(helper, level.getBlockState(placed).isAir(), "the placed block should burn away after 4 s");
                f.accuser().kill(level);
                check(helper, Trial.left(f) == 0, "his death should burn everything he called: " + Trial.left(f));
            } catch (RuntimeException e) { over(level, p, ring[0]); throw e; }
        });
        helper.runAfterDelay(2 + Trial.BURN_PLACED + 6, () -> {
            try {
                check(helper, f.phase() == Trial.BETWEEN, "with him dead round 4 should be won, phase " + f.phase());
                check(helper, !f.winnings().isEmpty(), "round 4 should add winnings");
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    // ---- Round 5: the Executioner ----

    /** A fight at round 5: the Executioner 4 north of the block facing south, the challenger 5 in front of him. */
    private static Trial.Fight five(GameTestHelper helper, int slot, ServerPlayer[] who, BlockPos[] ring) {
        ServerLevel level = helper.getLevel();
        BlockPos m = place(helper, slot);
        BlockPos gong = ring(level, m);
        ServerPlayer p = player(level, gong.getX() + 0.5, gong.getY(), gong.getZ() + 2.5);
        Trial.Fight f = Trial.start(p, level, gong, level, m, 902 + slot);
        Trial.skipTo(f, 5);
        p.teleportTo(level, m.getX() + 0.5, m.getY(), m.getZ() + 1.5, java.util.Set.of(), 0, 0, true);
        Executioner e = f.executioner();
        e.snapTo(m.getX() + 0.5, m.getY(), m.getZ() - 3.5, 0, 0);
        e.setYRot(0);
        e.setYBodyRot(0);
        e.setYHeadRot(0);
        e.skipEntrance();
        e.hold(true);
        who[0] = p;
        ring[0] = gong;
        return f;
    }

    /** A bigger hurt from something else a moment before, which would shelter them from any ordinary blow. Their health after it. */
    private static float justHurt(ServerLevel level, ServerPlayer p) {
        p.damageCooldownTime = 0;
        p.hurtServer(level, level.damageSources().generic(), 100);
        return p.getHealth();
    }

    private static DamageSource shot(ServerLevel level, ServerPlayer p) {
        var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(level, p.getX(), p.getY() + 1, p.getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
        arrow.setOwner(p);
        return level.damageSources().arrow(arrow, p);
    }

    /** The chop hits down its line and sticks for 2 s; an arrow from 12 lands only while it's stuck. */
    static void chop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 7, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        float[] before = new float[2];
        helper.runAfterDelay(2, () -> {
            before[0] = p.getHealth();
            e.attackNow(Executioner.CHOP, false);
        });
        helper.runAfterDelay(Executioner.CHOP_WARN - 1, () -> before[0] = justHurt(level, p));
        helper.runAfterDelay(2 + Executioner.CHOP_WARN + 3, () -> {
            try {
                check(helper, e.action() == Executioner.STUCK && e.stuck(), "the axe should stick after the chop, action " + e.action());
                check(helper, p.getHealth() < before[0] - 1, "the chop should hit down its line: " + before[0] + " -> " + p.getHealth());
                p.teleportTo(level, e.getX(), e.getY(), e.getZ() + 12, java.util.Set.of(), 0, 0, true);
                before[1] = e.getHealth();
                e.hurtServer(level, shot(level, p), 10);
                check(helper, e.getHealth() < before[1], "an arrow from 12 should land while the axe is stuck");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(2 + Executioner.CHOP_WARN + 3 + Executioner.STUCK_FOR + 2, () -> {
            try {
                check(helper, !e.stuck(), "after 2 s the axe should be free, action " + e.action());
                float was = e.getHealth();
                e.setInvulnerableTime(0);
                e.hurtServer(level, shot(level, p), 10);
                check(helper, e.getHealth() == was, "with the axe free an arrow from 12 should glance off");
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** The double chop: a lighter, shorter blow that bounces, then the full chop 0.9 s later, which sticks. */
    static void doubleChop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 13, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        float[] before = new float[2];
        helper.runAfterDelay(2, () -> {
            before[0] = p.getHealth();
            e.attackNow(Executioner.DOUBLE, false);
        });
        helper.runAfterDelay(2 + Executioner.CHOP_WARN + 2, () -> {
            try {
                check(helper, e.action() == Executioner.REDOUBLE && !e.stuck(), "the first blow should bounce, action " + e.action());
                check(helper, p.getHealth() < before[0] - 1, "and hit: " + before[0] + " -> " + p.getHealth());
                p.setInvulnerableTime(0);
                before[1] = p.getHealth();
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(2 + Executioner.CHOP_WARN + Executioner.AGAIN + 3, () -> {
            try {
                check(helper, e.action() == Executioner.STUCK, "the second blow should stick, action " + e.action());
                check(helper, p.getHealth() < before[1] - 1, "and hit again: " + before[1] + " -> " + p.getHealth());
                // Eight hearts of him in three seconds, and half again for somebody who wears nothing.
                float most = Executioner.MOST_HEARTS * 2 * 1.5f;
                check(helper, before[0] - p.getHealth() <= most + 0.5f, "the two took " + (before[0] - p.getHealth()) + ", more than " + most);
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** The full turn reaches whoever is behind him, right in to his legs. */
    static void fullTurn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 14, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        float[] before = new float[1];
        helper.runAfterDelay(2, () -> {
            // A block behind him: inside the reap's reach in, where only the full turn finds you.
            p.teleportTo(level, e.getX(), e.getY(), e.getZ() - 1.2, java.util.Set.of(), 0, 0, true);
            before[0] = p.getHealth();
            e.attackNow(Executioner.TURNING, false);
        });
        helper.runAfterDelay(2 + Executioner.REAP_WARN + 3, () -> {
            try {
                check(helper, p.getHealth() < before[0] - 1, "the full turn should reach in to his legs behind him: " + before[0] + " -> " + p.getHealth());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** Stay more than 8 off for 2 s and he goes to stand at the block, waiting, rather than walking at you. */
    static void waits(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 15, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        helper.runAfterDelay(2, () -> {
            // Far enough apart that he is still more than 8 off after walking at you for 2 s.
            p.teleportTo(level, f.arena.middle.getX() + 0.5, f.arena.middle.getY(), f.arena.middle.getZ() + 9.5, java.util.Set.of(), 0, 0, true);
            e.snapTo(f.arena.middle.getX() + 0.5, f.arena.middle.getY(), f.arena.middle.getZ() - 7.5, 0, 0);
            e.hold(false);
        });
        helper.runAfterDelay(2 + Executioner.WAIT_AFTER + 30, () -> {
            try {
                double fromBlock = Math.hypot(e.getX() - (f.arena.middle.getX() + 0.5), e.getZ() - (f.arena.middle.getZ() + 0.5));
                check(helper, e.mood() == Executioner.Mood.WAITING && fromBlock < 4, "he should wait at the block: " + e.mood() + ", " + fromBlock + " from it, action " + e.action() + ", the challenger " + p.position() + " the block " + f.arena.middle + " him " + e.position());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** At two thirds the block: pinned, one link taut at a time; all four broken and the axe bites the empty block, stuck 4 s. */
    static void blockScene(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 8, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        int s = 2, steps = s + Executioner.PIN + Executioner.AWAY_FOR, fall = steps + Executioner.STEP * Executioner.STEPS + Executioner.RAISE;
        helper.runAfterDelay(s, () -> {
            try {
                e.setHealth(e.getMaxHealth() * 2 / 3 + 5);
                e.hurtServer(level, level.damageSources().playerAttack(p), 100);
                check(helper, Math.abs(e.getHealth() - e.getMaxHealth() * 2 / 3) < 0.01, "damage should stop at two thirds: " + e.getHealth() + " of " + e.getMaxHealth());
                check(helper, e.inScene() && e.shackles() != null, "the block scene should begin, action " + e.action());
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(s + 4, () -> {
            try {
                Shackles sh = e.shackles();
                check(helper, sh.taut() == 0, "the first link should be taut when pinned, not " + sh.taut());
                check(helper, p.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(f.arena.middle)) < 1.6, "the challenger should be pinned to the block: " + p.position());
                sh.hurtServer(level, level.damageSources().playerAttack(p), 15);
                check(helper, sh.broken(0), "15 should break the first link");
                sh.hurtServer(level, level.damageSources().playerAttack(p), 15);
                check(helper, !sh.broken(1), "link two can't be damaged before his first step");
                check(helper, !e.hurtServer(level, level.damageSources().playerAttack(p), 50), "he can't be hurt during the scene");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        for (int k = 1; k <= 2; k++) {
            int link = k;
            helper.runAfterDelay(steps + Executioner.STEP * k + 4, () -> {
                try {
                    check(helper, e.shackles().taut() == link, "link " + (link + 1) + " should be taut on step " + link + ", not " + e.shackles().taut());
                    e.shackles().hurtServer(level, level.damageSources().playerAttack(p), 15);
                } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
            });
        }
        helper.runAfterDelay(steps + Executioner.STEP * Executioner.STEPS + 4, () -> {
            try {
                check(helper, e.action() == Executioner.RAISING && e.shackles().taut() == 3, "the last link should pull taut as the axe goes up");
                e.shackles().hurtServer(level, level.damageSources().playerAttack(p), 15);
                check(helper, e.shackles().allBroken(), "all four should be broken");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(fall + 4, () -> {
            try {
                check(helper, e.action() == Executioner.BITTEN && e.stuck(), "all four broken, the axe should bite the empty block, action " + e.action());
                check(helper, e.form() == 2, "and form two should begin, not " + e.form());
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(fall + Executioner.BITE - 6, () -> {
            try {
                check(helper, e.action() == Executioner.BITTEN, "he should still be stuck near 4 s");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(fall + Executioner.BITE + 6, () -> {
            try {
                check(helper, !e.stuck(), "after 4 s he should be free");
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }

    /** At no health he kneels. An arrow doesn't end it, nor a blow too soon; the challenger's own blow after 2 s still does, and round 5 is won. */
    static void sentence(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer[] who = new ServerPlayer[1];
        BlockPos[] ring = new BlockPos[1];
        Trial.Fight f = five(helper, 9, who, ring);
        ServerPlayer p = who[0];
        Executioner e = f.executioner();
        int s = 2, ready = s + Executioner.KNEEL + Executioner.STILL;
        helper.runAfterDelay(s, () -> {
            try {
                e.formNow(3);
                e.setHealth(6);
                e.hurtServer(level, level.damageSources().playerAttack(p), 100);
                check(helper, e.kneeling() && e.isAlive() && e.getHealth() == 1, "at no health he should kneel, not fall: action " + e.action() + ", health " + e.getHealth());
                check(helper, level.getBlockState(f.arena.middle.offset(-3, 0, 0)).is(TrialBlocks.DOOR_OUT.get()), "the door should stand open");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(s + 10, () -> {
            try {
                e.hurtServer(level, level.damageSources().playerAttack(p), 10);
                check(helper, e.action() == Executioner.KNEELING, "a blow before his head has lain still 2 s shouldn't count");
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(ready + 5, () -> {
            try {
                e.hurtServer(level, shot(level, p), 10);
                check(helper, e.action() == Executioner.KNEELING, "an arrow shouldn't carry out the sentence");
                e.hurtServer(level, level.damageSources().playerAttack(p), 1);
                check(helper, e.action() == Executioner.SENTENCED, "the challenger's own blow should, action " + e.action());
            } catch (RuntimeException ex) { over(level, p, ring[0]); throw ex; }
        });
        helper.runAfterDelay(ready + 5 + Executioner.CRUMBLE + 6, () -> {
            try {
                check(helper, !e.isAlive(), "two seconds after the blow he should crumble");
                check(helper, f.phase() == Trial.BETWEEN && !f.winnings().isEmpty(), "and round 5 should be won, phase " + f.phase());
            } finally {
                over(level, p, ring[0]);
            }
            helper.succeed();
        });
    }
}
