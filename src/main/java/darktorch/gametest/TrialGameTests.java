package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkFluids;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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
        add(event, env, "rounds_and_winnings", TrialGameTests::rounds);
        add(event, env, "dying_loses_all", TrialGameTests::dying);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "trial_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 1200, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** An arena's middle for a test, high above everything else's, with its chunks held. */
    private static BlockPos place(GameTestHelper helper, int slot) {
        BlockPos m = helper.absolutePos(new BlockPos(1, 0, 1)).atY(232 + slot * 24);
        ServerLevel level = helper.getLevel();
        ChunkPos low = ChunkPos.containing(m.offset(-40, 0, -40)), high = ChunkPos.containing(m.offset(40, 0, 40));
        ChunkPos.rangeClosed(low, high).forEach(c -> level.setChunkForced(c.x(), c.z(), true));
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
}
