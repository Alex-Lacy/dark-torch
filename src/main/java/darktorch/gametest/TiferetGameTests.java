package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.CityPlan;
import darktorch.abyss.Grove;
import darktorch.abyss.mob.Doorkeeper;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Twin;
import darktorch.abyss.mob.WoodKing;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Tiferet's statues and its pairs. Where a city stands and what's in it is {@code CityPlanTest}'s business. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class TiferetGameTests {
    private TiferetGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("tiferet"));
        add(event, env, "stone_angel_is_stone", TiferetGameTests::stone);
        add(event, env, "wrestled_angel_kneels", TiferetGameTests::kneels);
        add(event, env, "dioscuri_trade_places", TiferetGameTests::dioscuri);
        add(event, env, "hound_holds_on", TiferetGameTests::hound);
        add(event, env, "hierophant_wards_its_twin", TiferetGameTests::ward);
        add(event, env, "doorkeeper_light_turns_blows", TiferetGameTests::beam);
        add(event, env, "doorkeeper_door_can_be_shut", 420, TiferetGameTests::shut);
        add(event, env, "doorkeeper_comes_up_behind", 420, TiferetGameTests::behind);
        add(event, env, "doorkeeper_leaves_its_key", TiferetGameTests::key);
        // On their own: a duel closes the ground round it to everybody else, and that would be other tests.
        Holder<TestEnvironmentDefinition<?>> grove = event.registerEnvironment(DarkTorchMod.id("tiferet_grove"));
        add(event, grove, "king_guards", TiferetGameTests::guards);
        add(event, grove, "king_ring_is_closed", TiferetGameTests::closed);
        add(event, grove, "king_yields", 800, TiferetGameTests::yields);
        add(event, grove, "king_leaves_with_the_branch", 800, TiferetGameTests::withers);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        add(event, env, name, 200, body);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "tiferet_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static Malach angel(GameTestHelper helper, boolean living) {
        Malach m = helper.spawn(TiferetMobs.MALACH.get(), new BlockPos(1, 1, 1));
        m.set(CityPlan.Arms.SWORD, 0, living, 0, 0);
        return m;
    }

    /** Nothing breaks a statue, and it doesn't stir for that either. */
    private static void stone(GameTestHelper helper) {
        Malach m = angel(helper, false);
        ServerLevel level = helper.getLevel();
        helper.runAfterDelay(5, () -> {
            m.hurtServer(level, helper.makeMockPlayer(GameType.SURVIVAL).damageSources().generic(), 500);
            check(helper, m.isAlive() && m.getHealth() == m.getMaxHealth(), "the statue was hurt");
        });
        helper.runAfterDelay(20, () -> {
            check(helper, m.state() == Malach.State.STONE, "the statue woke up");
            helper.succeed();
        });
    }

    /** In a trial an angel is put on its knees and not killed, and afterwards it's as good as new. */
    private static void kneels(GameTestHelper helper) {
        Malach m = angel(helper, true);
        m.wrestle();
        helper.runAfterDelay(Malach.STIR + 5, () -> {
            check(helper, m.state() == Malach.State.AWAKE, "it never woke: " + m.state());
            m.hurtServer(helper.getLevel(), m.damageSources().generic(), 5000);
            check(helper, m.isAlive() && m.state() == Malach.State.KNEEL && m.beaten(), "it should be on its knees");
            m.rest(true);
            check(helper, m.getHealth() == 120 && m.state() == Malach.State.HOME, "it should be whole again and going home");
        });
        helper.runAfterDelay(Malach.STIR + 40, () -> {
            check(helper, m.state() == Malach.State.STONE, "it never went back to stone");
            helper.succeed();
        });
    }

    private static Twin[] pair(GameTestHelper helper, Twin.Role role) {
        Twin[] two = {helper.spawnWithNoFreeWill(TiferetMobs.TWINS.get(role).get(), new BlockPos(0, 1, 1)), helper.spawnWithNoFreeWill(TiferetMobs.TWINS.get(role).get(), new BlockPos(2, 1, 1))};
        two[0].with(two[1]);
        two[0].setNoAi(false);
        two[1].setNoAi(false);
        return two;
    }

    /** There's always one that can be hurt and one that can't, and they change places. */
    private static void dioscuri(GameTestHelper helper) {
        Twin[] two = pair(helper, Twin.Role.DIOSCURUS);
        boolean[] was = new boolean[1];
        helper.runAfterDelay(10, () -> {
            check(helper, two[0].safe() != two[1].safe(), "one should be stone and one warm");
            was[0] = two[0].safe();
        });
        helper.runAfterDelay(10 + Twin.TRADE, () -> {
            check(helper, two[0].safe() == !was[0] && two[1].safe() == was[0], "they should have changed places");
            Twin stone = two[0].safe() ? two[0] : two[1];
            stone.hurtServer(helper.getLevel(), stone.damageSources().generic(), 10);
            check(helper, stone.getHealth() == stone.getMaxHealth(), "the stone one was hurt");
            helper.succeed();
        });
    }

    /** It draws back, bites and hangs on, and then it lets go. */
    private static void hound(GameTestHelper helper) {
        Twin hound = helper.spawn(TiferetMobs.TWINS.get(Twin.Role.HOUND).get(), new BlockPos(0, 1, 1));
        var held = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ARMADILLO, new BlockPos(2, 1, 1));
        hound.setTarget(held);
        boolean[] was = new boolean[1];
        helper.onEachTick(() -> {
            if (!hound.busy() || was[0]) return;
            was[0] = true;
            check(helper, held.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) && held.getHealth() < held.getMaxHealth(), "it has hold of nobody");
            helper.runAfterDelay(Twin.GRIP - 4, () -> check(helper, hound.busy(), "it let go early"));
            helper.runAfterDelay(Twin.GRIP + 4, () -> {
                check(helper, !hound.busy(), "it never let go");
                helper.succeed();
            });
        });
    }

    /** The first priest can't be touched until somebody hits the second. */
    private static void ward(GameTestHelper helper) {
        Twin[] two = pair(helper, Twin.Role.HIEROPHANT);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.runAfterDelay(10, () -> {
            check(helper, two[0].safe() && !two[1].safe(), "the first should be warded");
            two[1].hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 2);
        });
        helper.runAfterDelay(15, () -> {
            check(helper, !two[0].safe(), "the ward should have broken");
            helper.succeed();
        });
    }

    // ---- The Doorkeeper ----

    /** A floor to fight on, and somebody on it, looking north. */
    @SuppressWarnings("removal")
    private static ServerPlayer hall(GameTestHelper helper) {
        for (int x = -2; x <= 4; x++) for (int z = -5; z <= 8; z++) for (int y = 0; y <= 7; y++) helper.setBlock(new BlockPos(x, y, z), y == 0 ? Blocks.STONE : Blocks.AIR);
        // It goes further than the test's own chunk, and a test that ends next door lets go of the ones they share.
        var here = net.minecraft.world.level.ChunkPos.containing(helper.absolutePos(BlockPos.ZERO));
        Runnable hold = () -> {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) helper.getLevel().setChunkForced(here.x() + x, here.z() + z, true);
        };
        hold.run();
        helper.onEachTick(hold);
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.snapTo(at.x, at.y, at.z, 180, 0);
        return p;
    }

    private static Doorkeeper keeper(GameTestHelper helper, int z, float yaw) {
        Doorkeeper k = helper.spawn(TiferetMobs.DOORKEEPER.get(), new BlockPos(1, 1, z));
        k.snapTo(k.getX(), k.getY(), k.getZ(), yaw, 35);
        return k;
    }

    /** A blow from inside its light does a third of what the same blow does from outside it. */
    private static void beam(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        Doorkeeper lit = keeper(helper, -3, 0), turned = keeper(helper, -3, 180);
        lit.setNoAi(true);
        turned.setNoAi(true);
        helper.runAfterDelay(2, () -> {
            var by = helper.getLevel().damageSources().playerAttack(p);
            lit.hurtServer(helper.getLevel(), by, 30);
            turned.hurtServer(helper.getLevel(), by, 30);
            double front = lit.getMaxHealth() - lit.getHealth(), back = turned.getMaxHealth() - turned.getHealth();
            check(helper, Math.abs(back - 30) < 0.5 && Math.abs(front - 10) < 0.5, "from in the light it took " + front + ", and from outside " + back);
            turned.hurtServer(helper.getLevel(), by, 5000);
            check(helper, turned.getHealth() > turned.getMaxHealth() * 0.7, "one blow took more than its share: " + turned.getHealth());
            p.discard();
            helper.succeed();
        });
    }

    /** With its light out it means to come through the door behind you. Shut it in time, and it has to find the key, and doesn't strike. */
    private static void shut(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        BlockPos door = new BlockPos(1, 1, 7);
        for (int x = 0; x <= 2; x++) for (int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(x, y, 7), Blocks.STONE);
        BlockState wood = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, helper.getAbsoluteDirection(Direction.SOUTH));
        helper.getLevel().setBlock(helper.absolutePos(door), wood, 2);
        helper.getLevel().setBlock(helper.absolutePos(door.above()), wood.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
        Doorkeeper k = keeper(helper, -4, 0);
        k.find(p);
        k.tire();
        float[] health = {-1};
        helper.onEachTick(() -> {
            BlockPos at = helper.absolutePos(door);
            BlockState s = helper.getLevel().getBlockState(at);
            if (health[0] < 0 && k.act() == Doorkeeper.Act.LATCHED && s.getValueOrElse(DoorBlock.OPEN, false)) {
                ((DoorBlock) s.getBlock()).setOpen(null, helper.getLevel(), s, at, false);
                health[0] = p.getHealth();
            }
            check(helper, health[0] < 0 || k.act() != Doorkeeper.Act.BLOW, "it struck through a shut door");
        });
        helper.succeedWhen(() -> {
            check(helper, health[0] > 0, "it hasn't opened the door: " + k.act());
            check(helper, k.act() == Doorkeeper.Act.FIGHT && k.dark(), "it should be through, with its lantern shut: " + k.act());
            check(helper, p.getHealth() >= health[0], "it struck");
            p.discard();
        });
    }

    /** With no door near, it draws one of its own behind you, and strikes from it. */
    private static void behind(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        Doorkeeper k = keeper(helper, -4, 0);
        k.find(p);
        k.tire();
        boolean[] came = new boolean[1];
        helper.onEachTick(() -> {
            if (k.act() != Doorkeeper.Act.BLOW || came[0]) return;
            came[0] = true;
            p.setHealth(20);
            check(helper, k.position().subtract(p.position()).dot(p.getLookAngle()) < 0, "it should come from behind");
        });
        helper.succeedWhen(() -> {
            check(helper, came[0], "it hasn't come: " + k.act());
            check(helper, p.getHealth() < 20 || !p.isAlive(), "the blow missed somebody standing still");
            p.discard();
        });
    }

    private static void key(GameTestHelper helper) {
        Doorkeeper k = keeper(helper, 1, 0);
        helper.runAfterDelay(2, () -> k.hurtServer(helper.getLevel(), helper.getLevel().damageSources().genericKill(), 1e9f));
        helper.succeedWhen(() -> {
            check(helper, k.isRemoved(), "it's still falling");
            check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(3), i -> i.getItem().is(AbyssBlocks.CRYPT_KEY.get())).size() == 1, "it should leave one key");
        });
    }

    /** A duel in a stone hall, with the branch already broken. */
    private static WoodKing duel(GameTestHelper helper, ServerPlayer p) {
        Vec3 tree = helper.absoluteVec(new Vec3(1.5, 1, -3.5)), out = helper.absoluteVec(new Vec3(1.5, 1, -2.5)).subtract(tree);
        check(helper, Grove.pluck(helper.getLevel(), p, new Grove.Place(tree, out, helper.absolutePos(BlockPos.ZERO).asLong())), "no branch came away");
        WoodKing k = helper.getLevel().getEntitiesOfClass(WoodKing.class, AABB.ofSize(tree, 6, 6, 6)).getFirst();
        check(helper, p.getOffhandItem().is(AbyssBlocks.PLUCKED_BRANCH.get()) && Grove.challenger(p), "the branch isn't in their other hand");
        return k;
    }

    private static void end(WoodKing k, ServerPlayer p) {
        k.discard();
        p.discard();
    }

    /** From the front his sword turns everything but a full swing of an axe, and that only once in a while. No blow takes more than a sixth of him. */
    private static void guards(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        WoodKing k = duel(helper, p);
        k.setNoAi(true);
        var by = helper.getLevel().damageSources().playerAttack(p);
        float full = k.getMaxHealth();
        Vec3 to = k.position().add(Vec3.directionFromRotation(0, k.getYRot()).scale(2));
        p.snapTo(to.x, to.y, to.z, k.getYRot() + 180, 0);
        k.act(WoodKing.Act.GUARD);
        k.swung(p, 1);
        k.hurtServer(helper.getLevel(), by, 10);
        check(helper, k.getHealth() == full && k.act() == WoodKing.Act.PUNISH, "a blow at his guard should be turned and answered: " + k.getHealth() + " " + k.act());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        k.act(WoodKing.Act.GUARD);
        k.swung(p, 1);
        k.hurtServer(helper.getLevel(), by, 10);
        check(helper, k.act() == WoodKing.Act.STAGGER && k.getHealth() < full, "an axe should break his guard: " + k.act());
        float left = k.getHealth();
        k.swung(p, 1);
        k.hurtServer(helper.getLevel(), by, 5000);
        check(helper, left - k.getHealth() <= full / 6 + 0.1, "one blow took " + (left - k.getHealth()));
        end(k, p);
        helper.succeed();
    }

    /** Nobody else can hurt either of them. */
    private static void closed(GameTestHelper helper) {
        ServerPlayer p = hall(helper), other = helper.makeMockServerPlayerInLevel();
        WoodKing k = duel(helper, p);
        k.setNoAi(true);
        k.act(WoodKing.Act.STAGGER);
        var level = helper.getLevel();
        k.hurtServer(level, level.damageSources().playerAttack(other), 20);
        k.hurtServer(level, level.damageSources().generic(), 20);
        check(helper, k.getHealth() == k.getMaxHealth(), "an outsider hurt him");
        var zombie = helper.spawn(net.minecraft.world.entity.EntityTypes.HUSK, new BlockPos(3, 1, 3));
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 6);
        check(helper, p.getHealth() == p.getMaxHealth(), "an outsider hurt the challenger");
        k.hurtServer(level, level.damageSources().playerAttack(p), 20);
        check(helper, k.getHealth() < k.getMaxHealth(), "the challenger can't hurt him");
        zombie.discard();
        other.discard();
        end(k, p);
        helper.succeed();
    }

    /** Beaten, he kneels rather than dies, and whoever beat him is King, in what they wore to do it. */
    private static void yields(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        WoodKing k = duel(helper, p);
        helper.runAfterDelay(12, () -> {
            k.act(WoodKing.Act.STAGGER);
            k.setHealth(1);
            k.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 20);
            check(helper, k.act() == WoodKing.Act.YIELD && k.isAlive(), "he should kneel: " + k.act() + " " + k.getHealth() + " " + k.isDeadOrDying() + " " + k.isRemoved());
        });
        helper.succeedWhen(() -> {
            check(helper, k.isRemoved(), "he's still here: " + k.tickCount + " " + helper.getLevel().isPositionEntityTicking(k.blockPosition()) + " " + k.act() + " " + k.position() + " " + p.position());
            Grove.Reign now = Grove.king(helper.getLevel());
            check(helper, now != null && now.name().equals(p.getGameProfile().name()) && now.has().get(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "the winner should be King, in diamond: " + now);
            p.discard();
        });
    }

    /** Let go of the branch and it's over. */
    private static void withers(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        WoodKing k = duel(helper, p);
        helper.runAfterDelay(5, () -> p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY));
        helper.succeedWhen(() -> {
            check(helper, helper.getTick() > 8 && !Grove.challenger(p), "the duel's still on");
            check(helper, k.isRemoved(), "he hasn't gone back into the tree: " + k.act() + " " + k.position());
            p.discard();
        });
    }
}
