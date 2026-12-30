package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkTorchMod;
import darktorch.king.King;
import darktorch.king.KingFight;
import darktorch.king.KingOfTithes;
import darktorch.king.KingsDue;
import darktorch.king.ThroneHall;
import darktorch.king.TitheCofferBlock;
import darktorch.king.Tithes;
import darktorch.king.Tribute;
import darktorch.king.Worth;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The King of Tithes: his hall, the Coffer, the tenth and his mercy. Each test builds its own hall in the sky, at its own height. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class KingGameTests {
    private KingGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer() || !System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("king"));
        add(event, env, "worth_by_tags", 40, KingGameTests::worth);
        add(event, env, "hall_turns", 400, KingGameTests::turns);
        add(event, env, "fair_offering_lifts_the_due", 400, KingGameTests::fair);
        add(event, env, "paltry_offering_calls_him", 800, KingGameTests::paltry);
        add(event, env, "takes_his_tenth", 1200, KingGameTests::tenth);
        add(event, env, "kneels_and_is_spared", 1200, KingGameTests::spared);
        add(event, env, "the_high_sweep_goes_over_heads", 400, KingGameTests::highSweep);
        add(event, env, "a_sweep_turns_to_whom_it_is_for", 400, KingGameTests::sweepTurns);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int maxTicks, Consumer<GameTestHelper> body) {
        String id = "king_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), maxTicks, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A throne hall in the sky, its gate facing north, cleared away when the test ends. */
    private record Court(GameTestHelper helper, ServerLevel level, ThroneHall.Hall hall, BlockPos coffer, List<ServerPlayer> players) {
        static void at(GameTestHelper helper, int storey, Consumer<Court> test) {
            ServerLevel level = helper.getLevel();
            BlockPos corner = helper.absolutePos(new BlockPos(-12, 100 + storey * 18, -20));
            ThroneHall.Hall hall = new ThroneHall.Hall(corner, Rotation.NONE);
            BoundingBox b = hall.box();
            ChunkPos low = ChunkPos.containing(new BlockPos(b.minX() - 4, 0, b.minZ() - 4)), high = ChunkPos.containing(new BlockPos(b.maxX() + 4, 0, b.maxZ() + 4));
            ChunkPos.rangeClosed(low, high).forEach(c -> level.setChunkForced(c.x(), c.z(), true));
            for (int x = low.x() - 2; x <= high.x() + 2; x++) for (int z = low.z() - 2; z <= high.z() + 2; z++) level.getChunk(x, z);
            ThroneHall.place(level, corner, Rotation.NONE);
            Court c = new Court(helper, level, hall, hall.at(ThroneHall.COFFER), new ArrayList<>());
            helper.startSequence().thenWaitUntil(() -> check(helper, level.isPositionEntityTicking(c.coffer) && level.isPositionEntityTicking(hall.at(ThroneHall.GATE)), "its chunks should load"))
                    .thenExecute(() -> test.accept(c));
        }

        /** A player standing in the hall, this many blocks toward the gate from the Coffer. */
        ServerPlayer player(int toGate) {
            CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "tither"), false);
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
            Vec3 at = Vec3.atBottomCenterOf(coffer.relative(hall.toGate(), toGate));
            p.setPos(at.x, at.y, at.z);
            players.add(p);
            return p;
        }

        SimpleContainer offering(ItemStack... stacks) {
            SimpleContainer c = new SimpleContainer(27);
            for (ItemStack s : stacks) c.addItem(s);
            return c;
        }

        KingOfTithes king() {
            return KingFight.at(level, coffer);
        }

        /** Calls him with a paltry offering, quiets him and his mobs, and waits until he has risen. */
        void call(ServerPlayer p, Consumer<KingOfTithes> then) {
            Tithes.offer(p, coffer, offering(new ItemStack(Items.BREAD)));
            KingOfTithes k = king();
            check(helper, k != null, "a paltry offering should call him");
            k.hold(true);
            k.skipEntrance();
            helper.runAfterDelay(40, () -> {
                level.getEntities((Entity) null, hall.space(), e -> e instanceof net.minecraft.world.entity.monster.Monster && !(e instanceof KingOfTithes)).forEach(Entity::discard);
                then.accept(k);
            });
        }

        void done() {
            KingOfTithes k = king();
            if (k != null) k.discard();
            for (ServerPlayer p : players) level.getServer().getPlayerList().remove(p);
            // (Not upward: the next court's King may be sitting two blocks over this one's roof.)
            level.getEntities((Entity) null, hall.space().inflate(4, 0, 4), e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
            BoundingBox b = hall.box();
            for (BlockPos q : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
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

    /** Worth goes by tag: insults count against you, common blocks for nothing, then food, metal, gems. */
    static void worth(GameTestHelper helper) {
        check(helper, Worth.of(new ItemStack(Items.ROTTEN_FLESH, 3)) < 0, "rotten flesh should be an insult");
        check(helper, Worth.of(new ItemStack(Items.COBBLESTONE, 64)) == 0, "cobblestone should be worth nothing");
        int bread = Worth.of(new ItemStack(Items.BREAD)), iron = Worth.of(new ItemStack(Items.IRON_INGOT)), diamond = Worth.of(new ItemStack(Items.DIAMOND));
        check(helper, 0 < bread && bread < iron && iron < diamond, "food < metal < gem, got " + bread + ", " + iron + ", " + diamond);
        check(helper, Worth.word(-1) == Worth.Word.INSULT && Worth.word(10) == Worth.Word.PALTRY && Worth.word(60) == Worth.Word.FAIR && Worth.word(5000) == Worth.Word.ROYAL, "the words should follow the worth");
        check(helper, Worth.of(new ItemStack(darktorch.relic.Relics.QUALITY_OF_MERCY.get())) == 1500, "a Briah relic should be worth 1500");
        check(helper, Worth.of(new ItemStack(Items.DIAMOND_BLOCK)) == 9 * Worth.of(new ItemStack(Items.DIAMOND)), "a diamond block should be worth nine diamonds");
        check(helper, Worth.of(new ItemStack(Items.IRON_BLOCK, 2)) == 18 * Worth.of(new ItemStack(Items.IRON_INGOT)), "two iron blocks should be worth eighteen ingots");
        check(helper, Worth.of(new ItemStack(Items.ANCIENT_DEBRIS)) == 40, "ancient debris should be worth 40");
        helper.succeed();
    }

    /** The hall is the same whichever way it faces: its parts where they should be, and its places turn back to themselves. */
    static void turns(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos coffer = helper.absolutePos(new BlockPos(5, 20, 5));
            ThroneHall.Hall hall = ThroneHall.of(coffer, facing);
            check(helper, hall.at(ThroneHall.COFFER).equals(coffer), "the hall found from a coffer facing " + facing + " should put the coffer back where it is");
            for (BlockPos local : List.of(ThroneHall.GATE, ThroneHall.RACK, ThroneHall.THRONE_SEAT, new BlockPos(3, 4, 30)))
                check(helper, hall.local(hall.at(local)).equals(local), "a place in the hall should turn back to itself, facing " + facing);
            BoundingBox b = hall.box();
            int w = b.getXSpan(), l = b.getZSpan();
            check(helper, b.getYSpan() == ThroneHall.SIZE.getY() && Math.min(w, l) == ThroneHall.SIZE.getX() && Math.max(w, l) == ThroneHall.SIZE.getZ(), "the hall should be its size, facing " + facing);
        }
        Court.at(helper, 0, c -> c.after(1, true, () -> {
            check(helper, c.level.getBlockState(c.coffer).is(King.COFFER.get()), "the Coffer should stand in the hall");
            check(helper, c.level.getBlockState(c.hall.at(ThroneHall.THRONE_SEAT)).is(King.THRONE.get()), "the throne should stand behind it");
            check(helper, c.level.getBlockState(c.coffer).getValue(TitheCofferBlock.FACING) == c.hall.toGate(), "the Coffer should face the gate");
            check(helper, c.level.getBlockState(c.hall.at(ThroneHall.GATE)).isAir(), "the gate should be open");
        }));
    }

    /** A fair offering goes into the tribute and lifts the Due; the Coffer won't take another from you for three days. */
    static void fair(GameTestHelper helper) {
        Court.at(helper, 1, c -> {
            ServerPlayer p = c.player(2);
            int before = Tribute.of(c.level).size();
            Tithes.offer(p, c.coffer, c.offering(new ItemStack(Items.DIAMOND, 5)));
            check(helper, KingsDue.lifted(p), "a fair offering should lift the Due");
            check(helper, Tribute.of(c.level).size() == before + 1, "the offering should go into the tribute");
            check(helper, c.king() == null, "a fair offering shouldn't call him");
            SimpleContainer again = c.offering(new ItemStack(Items.DIAMOND, 5));
            Tithes.offer(p, c.coffer, again);
            check(helper, again.countItem(Items.DIAMOND) == 5, "a second offering inside three days should be refused");
            c.after(1, true, () -> {});
        });
    }

    /** A paltry offering is spat back and calls him; he can't be hurt while he gathers, and his health is for one player. */
    static void paltry(GameTestHelper helper) {
        Court.at(helper, 2, c -> {
            ServerPlayer p = c.player(4);
            Tithes.offer(p, c.coffer, c.offering(new ItemStack(Items.BREAD)));
            KingOfTithes k = c.king();
            check(helper, k != null && k.isFighter(p), "a paltry offering should call him, and the giver should be fighting");
            k.hold(true);
            k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 50);
            check(helper, k.getHealth() == k.getMaxHealth(), "he can't be hurt as he gathers");
            check(helper, Math.abs(k.getMaxHealth() - 900) < 1, "alone, he should have 900 health, has " + k.getMaxHealth());
            check(helper, !c.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, c.hall.space(), e -> e.getItem().is(Items.BREAD)).isEmpty(), "the bread should be spat back");
            c.after(200, true, () -> check(helper, k.action() != KingOfTithes.GATHER && k.isAlive(), "he should have risen"));
        });
    }

    /** Nine blows light his crown; the tenth unpaid is his, and takes a heart; paying at the Coffer puts the crown out. */
    static void tenth(GameTestHelper helper) {
        Court.at(helper, 3, c -> {
            ServerPlayer p = c.player(1);
            c.call(p, k -> {
                for (int i = 0; i < 9; i++) {
                    k.damageCooldownTime = 0;
                    k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 5);
                }
                check(helper, k.points() == 9, "nine blows should light nine points, lit " + k.points());
                c.helper.runAfterDelay(40, () -> {
                    float hp = k.getHealth();
                    k.damageCooldownTime = 0;
                    k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 5);
                    check(helper, k.getHealth() == hp, "a blow struck unpaid should do nothing");
                    check(helper, k.heartsTaken(p) == 1 && p.getMaxHealth() == 498, "an unpaid blow should take one heart, max health " + p.getMaxHealth());
                    p.hurtTime = 0;
                    p.setPos(Vec3.atBottomCenterOf(c.coffer.relative(c.hall.toGate())));
                    KingFight.payStart(p, c.coffer);
                    c.after(30, true, () -> check(helper, k.points() == 0, "paying at the Coffer should put the crown out, still " + k.points()));
                });
            });
        });
    }

    /** The high sweep runs 3 blocks up: over a player standing on the floor, through one up on a pillar top. */
    static void highSweep(GameTestHelper helper) {
        Court.at(helper, 4, c -> {
            ServerPlayer caller = c.player(1);
            c.call(caller, k -> {
                Vec3 ahead = Vec3.directionFromRotation(0, k.getYRot());
                ServerPlayer low = c.player(2), up = c.player(3);
                Vec3 a = k.position().add(ahead.scale(4)), b = k.position().add(ahead.scale(7)).add(0, 3, 0);
                low.setPos(a.x, k.getY(), a.z);
                up.setPos(b.x, b.y, b.z);
                // Both are in the fight, so that he has someone to stay for whoever the sweep finds.
                k.addFighter(low);
                k.addFighter(up);
                float before = up.getHealth();
                k.sweepNow(true, low);
                // Judged by whom the sweep itself found: his other blows, or anything else in the world, can land on the low player in the same window.
                c.after(40, true, () -> {
                    check(helper, !k.swept(low), "the high sweep should pass over a player standing");
                    check(helper, k.swept(up) && up.getHealth() < before, "and through one up high: " + before + " -> " + up.getHealth());
                });
            });
        });
    }

    /** A sweep goes at whoever he means it for, though they stand off to his side and he hasn't walked a step. */
    static void sweepTurns(GameTestHelper helper) {
        Court.at(helper, 7, c -> {
            ServerPlayer caller = c.player(1);
            c.call(caller, k -> {
                ServerPlayer side = c.player(2);
                Vec3 at = k.position().add(Vec3.directionFromRotation(0, k.getYRot() + 90).scale(5));
                side.setPos(at.x, k.getY(), at.z);
                k.addFighter(side);
                k.sweepNow(false, side);
                c.after(40, true, () -> check(helper, k.swept(side), "the sweep should go where he was aiming"));
            });
        });
    }

    /** In his last form the blow that would kill him doesn't: he kneels with bread and wine. Eat, and he is spared. */
    static void spared(GameTestHelper helper) {
        Court.at(helper, 5, c -> {
            ServerPlayer p = c.player(3);
            c.call(p, k -> {
                k.damageCooldownTime = 0;
                k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 5);
                k.force(3);
                k.setHealth(2);
                k.damageCooldownTime = 0;
                k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 40);
                check(helper, k.isAlive() && k.kneeling(), "the first killing blow should leave him kneeling");
                check(helper, c.level.getBlockState(c.hall.at(KingOfTithes.BREAD_AT)).is(King.BREAD.get()), "he should set out bread and wine");
                k.damageCooldownTime = 0;
                k.hurtServer(c.level, c.level.damageSources().playerAttack(p), 40);
                check(helper, k.isAlive(), "for three seconds nothing should hurt him on his knee");
                k.eaten(c.level, p);
                // Checked at once: out of the Abyss, the player's next tick takes the Due and the Favour back.
                boolean lifted = KingsDue.lifted(p), favoured = KingsDue.favour(p) == 3;
                // The hoard may have handed out a relic: leave it unfound for the other tests.
                for (var r : List.of(darktorch.relic.Relics.QUALITY_OF_MERCY.get(), darktorch.relic.Relics.KERAUNOS.get())) darktorch.relic.RelicRegister.of(c.level).lost(r);
                c.after(1, true, () -> {
                    check(helper, k.isRemoved(), "eating should spare him: he goes");
                    check(helper, lifted && favoured, "the fighter should have the Due lifted and the strongest Favour");
                    check(helper, p.getMaxHealth() == 500, "every heart taken should come back");
                    check(helper, c.level.getBlockState(c.hall.at(KingOfTithes.BREAD_AT)).isAir(), "the bread and wine should be gone");
                });
            });
        });
    }
}
