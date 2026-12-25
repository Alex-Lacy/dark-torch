package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.CityPlan;
import darktorch.abyss.Grove;
import darktorch.abyss.mob.Disputer;
import darktorch.abyss.mob.Doorkeeper;
import darktorch.abyss.mob.GreatScales;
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
        add(event, env, "doorkeeper_looks_for_you", 420, TiferetGameTests::loses);
        // On their own: a duel closes the ground round it to everybody else, and that would be other tests.
        Holder<TestEnvironmentDefinition<?>> grove = event.registerEnvironment(DarkTorchMod.id("tiferet_grove"));
        add(event, grove, "king_guards", TiferetGameTests::guards);
        add(event, grove, "king_ring_is_closed", TiferetGameTests::closed);
        add(event, grove, "king_yields", 800, TiferetGameTests::yields);
        add(event, grove, "king_leaves_with_the_branch", 800, TiferetGameTests::withers);
        add(event, grove, "king_comes_straight_back", TiferetGameTests::again);
        add(event, grove, "king_changes_his_mind", 600, TiferetGameTests::minds);
        // And their hall is forty blocks across, so one of those at a time.
        lone(event, "disputers_verdict", TiferetGameTests::verdict);
        lone(event, "disputers_pan_holds_it", TiferetGameTests::weighs);
        lone(event, "disputers_was_speaking", TiferetGameTests::speaking);
        lone(event, "disputers_kneel", TiferetGameTests::kneel);
        lone(event, "disputers_say_it_again", TiferetGameTests::says);
        lone(event, "disputers_end", TiferetGameTests::both);
    }

    private static void lone(RegisterGameTestsEvent event, String name, Consumer<GameTestHelper> body) {
        add(event, event.registerEnvironment(DarkTorchMod.id("tiferet_" + name)), name, 1000, body);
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

    /**
     * Keeps the chunks round a test running. It goes further than the test's own chunk, and a test that ends next door lets go of the ones they share.
     * The server here runs hundreds of ticks in the time a chunk takes to load, so until they're all running, each tick waits a little.
     */
    static void hold(GameTestHelper helper, int wide) {
        var level = helper.getLevel();
        var here = net.minecraft.world.level.ChunkPos.containing(helper.absolutePos(BlockPos.ZERO));
        Runnable hold = () -> {
            boolean ready = true;
            for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
                level.setChunkForced(here.x() + x, here.z() + z, true);
                ready &= level.isPositionEntityTicking(new BlockPos((here.x() + x) * 16 + 8, helper.absolutePos(BlockPos.ZERO).getY(), (here.z() + z) * 16 + 8));
            }
            if (!ready) java.util.concurrent.locks.LockSupport.parkNanos(5_000_000);
        };
        BlockPos middle = new BlockPos(here.x() * 16 + 8, helper.absolutePos(BlockPos.ZERO).getY(), here.z() * 16 + 8);
        DarkTorchGameTests.awake(level, middle.offset(-16 * wide, 0, -16 * wide), middle.offset(16 * wide, 0, 16 * wide));
        helper.onEachTick(hold);
    }

    /** A floor to fight on, and somebody on it, looking north. */
    @SuppressWarnings("removal")
    static ServerPlayer hall(GameTestHelper helper) {
        for (int x = -2; x <= 4; x++) for (int z = -5; z <= 8; z++) for (int y = 0; y <= 7; y++) helper.setBlock(new BlockPos(x, y, z), y == 0 ? Blocks.STONE : Blocks.AIR);
        hold(helper, 1);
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

    /** With walls round them it doesn't know where they are any more. It goes and looks. */
    private static void loses(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        Doorkeeper k = keeper(helper, -4, 0);
        k.find(p);
        boolean[] lost = new boolean[1];
        helper.onEachTick(() -> {
            p.setHealth(p.getMaxHealth());
            if (k.act() != Doorkeeper.Act.FIGHT) return;
            // Shut in on every side, so that it can't come round and see them before it has given up.
            for (int x = -1; x <= 3; x++) for (int z = -1; z <= 3; z++) for (int y = 1; y <= 4; y++) if (y == 4 || x == -1 || x == 3 || z == -1 || z == 3) helper.setBlock(new BlockPos(x, y, z), lost[0] ? Blocks.AIR : Blocks.STONE);
            if (k.searching()) lost[0] = true;
        });
        helper.succeedWhen(() -> {
            check(helper, lost[0], "it should have lost them: " + k.act());
            check(helper, !k.searching(), "it should have found them again");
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

    /** Hurt again and again, he makes a stand at his tree. Turn your back on him, and he waits, and salutes you when you turn round. */
    private static void minds(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        WoodKing k = duel(helper, p);
        var by = helper.getLevel().damageSources().playerAttack(p);
        int[] since = {-1};
        boolean[] stood = new boolean[1], turned = new boolean[1];
        helper.onEachTick(() -> {
            p.setHealth(p.getMaxHealth());
            if (since[0] < 0 && k.act() != WoodKing.Act.GUARD && k.act() != WoodKing.Act.CIRCLE) return;
            since[0]++;
            if (since[0] == 1 || since[0] == 40) {
                k.act(WoodKing.Act.STAGGER);
                k.hurtServer(helper.getLevel(), by, 8);
            }
            if (since[0] > 40 && k.mood() == WoodKing.Mood.TREE) stood[0] = true;
            Vec3 to = p.position().subtract(k.position());
            float at = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
            p.setYRot(stood[0] ? at : at + 180);
            if (!stood[0]) return;
            Vec3 off = k.position().add(to.multiply(1, 0, 1).normalize().scale(3.2));
            p.snapTo(off.x, p.getY(), off.z, at, 0);
            if (k.act() == WoodKing.Act.RESTS && since[0] > 0) turned[0] = true;
            if (!turned[0]) return;
            // They turn round, and he salutes them first.
            p.snapTo(off.x, p.getY(), off.z, at + 180, 0);
            if (k.act() != WoodKing.Act.SALUTES) return;
            end(k, p);
            helper.succeed();
        });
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
            Vec3 tree = helper.absoluteVec(new Vec3(1.5, 1, -3.5)), out = helper.absoluteVec(new Vec3(1.5, 1, -2.5)).subtract(tree);
            Grove.Place place = new Grove.Place(tree, out, helper.absolutePos(BlockPos.ZERO).asLong());
            check(helper, Grove.vacant(helper.getLevel(), place) && !Grove.pluck(helper.getLevel(), p, place), "nobody should come while they're still there");
            check(helper, helper.getLevel().getEntitiesOfClass(WoodKing.class, AABB.ofSize(tree, 20, 6, 20)).isEmpty(), "and they shouldn't meet themselves");
            Grove.passes(helper.getLevel(), place, true, 1000);
            Grove.passes(helper.getLevel(), place, false, 2000);
            Grove.passes(helper.getLevel(), place, true, 2000 + 5 * 60000);
            Grove.passes(helper.getLevel(), place, false, 3000 + 5 * 60000);
            Grove.passes(helper.getLevel(), place, false, 2500 + 15 * 60000);
            check(helper, Grove.vacant(helper.getLevel(), place), "coming back early should put it off");
            Grove.passes(helper.getLevel(), place, false, 3000 + 15 * 60000);
            check(helper, !Grove.vacant(helper.getLevel(), place), "ten minutes with nobody there should be enough");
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

    /** Whoever wants another go gets it at once, while he's still on his way back. */
    private static void again(GameTestHelper helper) {
        ServerPlayer p = hall(helper);
        WoodKing k = duel(helper, p);
        helper.runAfterDelay(5, () -> p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY));
        helper.runAfterDelay(9, () -> {
            check(helper, !Grove.challenger(p) && !k.isRemoved(), "he should be on his way");
            Vec3 tree = helper.absoluteVec(new Vec3(1.5, 1, -3.5)), out = helper.absoluteVec(new Vec3(1.5, 1, -2.5)).subtract(tree);
            check(helper, Grove.pluck(helper.getLevel(), p, new Grove.Place(tree, out, helper.absolutePos(BlockPos.ZERO).asLong())), "the branch should break again");
            check(helper, k.isRemoved() && Grove.challenger(p), "there should be one of him, and a new duel");
            helper.getLevel().getEntitiesOfClass(WoodKing.class, AABB.ofSize(tree, 6, 6, 6)).forEach(x -> x.discard());
            p.discard();
            helper.succeed();
        });
    }

    // ---- The Disputers ----

    private interface Begun {
        void begin(GreatScales s, ServerPlayer p, Later later);
    }

    /** What to do so many ticks after they begin. The helper's own list can't be added to while it's being gone through. */
    private interface Later {
        void at(int ticks, Runnable what);
    }

    /** The scales, both of them out of their thrones, and one player who has never met them. */
    private static void disputers(GameTestHelper helper, Begun then) {
        ServerPlayer p = hall(helper);
        var here = net.minecraft.world.level.ChunkPos.containing(helper.absolutePos(BlockPos.ZERO));
        helper.onEachTick(() -> {
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) helper.getLevel().setChunkForced(here.x() + x, here.z() + z, true);
        });
        GreatScales s = new GreatScales(TiferetMobs.GREAT_SCALES.get(), helper.getLevel());
        s.setPos(p.position());
        helper.getLevel().addFreshEntity(s);
        int[] since = {-1};
        java.util.Map<Integer, Runnable> later = new java.util.HashMap<>();
        helper.onEachTick(() -> {
            p.setHealth(p.getMaxHealth());
            check(helper, helper.getTick() < 990, "stuck at " + since[0] + " in " + s.mood() + ", " + (s.elder() == null ? null : s.elder().act()) + " and " + (s.younger() == null ? null : s.younger().act()) + ", ticked " + s.tickCount + ", " + s.isRemoved() + ", player " + p.position().subtract(s.position()) + " " + p.isAlive());
            if (since[0] < 0 && (s.mood() != GreatScales.Mood.ARGUMENT || s.elder().act() == Disputer.Act.RISE || s.younger().act() == Disputer.Act.RISE)) return;
            if (++since[0] == 0) then.begin(s, p, later::put);
            Runnable now = later.remove(since[0]);
            if (now != null) now.run();
        });
    }

    private static void still(GreatScales s) {
        for (Disputer d : new Disputer[] {s.elder(), s.younger()}) {
            d.setNoAi(true);
            d.act(Disputer.Act.WAIT);
        }
    }

    private static void over(GameTestHelper helper, GreatScales s, ServerPlayer p) {
        s.discard();
        p.discard();
        helper.succeed();
    }

    /** Hurt one much more than the other, and the scales make them even. */
    private static void verdict(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            still(s);
            s.younger().setHealth(s.younger().getMaxHealth() * 0.4f);
            later.at(90, () -> check(helper, s.younger().share() < 0.45f && s.verdict(0) < 0, "it should take five clicks"));
            later.at(200, () -> {
                check(helper, s.younger().share() == s.elder().share(), "they should be level: " + s.younger().share() + " " + s.elder().share());
                over(helper, s, p);
            });
        });
    }

    /** Unless there's somebody standing in the higher pan. */
    private static void weighs(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            still(s);
            s.younger().setHealth(s.younger().getMaxHealth() * 0.4f);
            for (int k = 1; k < 240; k++) later.at(k, () -> {
                Vec3 at = s.position().add(s.pan(false, 0));
                p.snapTo(at.x, at.y + 0.1, at.z, 0, 0);
            });
            later.at(240, () -> {
                check(helper, s.younger().share() < 0.45f && s.verdict(0) < 0, "the pan was held down, and it fell anyway");
                over(helper, s, p);
            });
        });
    }

    /** The one that's waiting won't be hit three times. */
    private static void speaking(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            var by = helper.getLevel().damageSources().playerAttack(p);
            for (int k = 1; k <= 3; k++) later.at(k * 12, () -> s.younger().hurtServer(helper.getLevel(), by, 4));
            for (int k = 40; k <= 400; k++) {
                boolean last = k == 400;
                later.at(k, () -> {
                    if (s.isRemoved()) return;
                    boolean took = s.younger().act() != Disputer.Act.WAIT && s.elder().act() == Disputer.Act.WAIT;
                    check(helper, took || !last, "he never took the turn");
                    if (took) over(helper, s, p);
                });
            }
        });
    }

    /** The cut that comes back, and the bolts that come one after another, both land on somebody standing still, and both end. */
    private static void says(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            still(s);
            boolean[] had = new boolean[1];
            for (int k = 1; k < 168; k++) if (k != 62 && k != 66 + Disputer.BACK_DONE) later.at(k, () -> had[0] |= p.hurtTime > 0);
            later.at(62, () -> {
                s.elder().snapTo(p.getX(), p.getY(), p.getZ() + 3, 180, 0);
                Vec3 at = p.position();
                p.snapTo(at.x, at.y, at.z);
                p.hurtTime = 0;
                had[0] = false;
                s.elder().setNoAi(false);
                s.elder().act(Disputer.Act.RETURN);
            });
            later.at(62 + Disputer.BACK_DONE + 4, () -> {
                check(helper, had[0], "the cut should have come back: " + s.elder().act());
                check(helper, s.elder().act() != Disputer.Act.RETURN, "it never ended");
                s.elder().setNoAi(true);
                s.elder().act(Disputer.Act.WAIT);
                p.hurtTime = 0;
                had[0] = false;
                s.younger().snapTo(p.getX(), p.getY(), p.getZ() - 6, 0, 0);
                s.younger().setNoAi(false);
                s.younger().act(Disputer.Act.ROW);
            });
            later.at(168, () -> {
                check(helper, had[0], "none of the bolts landed: " + s.younger().act());
                check(helper, s.younger().act() != Disputer.Act.ROW, "it never ended");
                over(helper, s, p);
            });
        });
    }

    /** One of them can't be killed. He gets up again. */
    private static void kneel(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            Disputer d = s.elder();
            var by = helper.getLevel().damageSources().playerAttack(p);
            d.hurtServer(helper.getLevel(), by, 5000);
            check(helper, d.share() > 0.8f, "one blow took " + (1 - d.share()));
            d.setHealth(1);
            later.at(25, () -> {
                d.hurtServer(helper.getLevel(), by, 5000);
                check(helper, d.isAlive() && d.act() == Disputer.Act.KNEEL, "he should be on his knees: " + d.act());
            });
            later.at(200, () -> check(helper, d.act() == Disputer.Act.KNEEL, "he got up too soon"));
            later.at(235, () -> {
                check(helper, d.act() != Disputer.Act.KNEEL && Math.abs(d.share() - 0.25f) < 0.01f, "he should be up again at a quarter: " + d.act() + " " + d.share());
                over(helper, s, p);
            });
        });
    }

    /** Both of them, and it's finished. */
    private static void both(GameTestHelper helper) {
        disputers(helper, (s, p, later) -> {
            var by = helper.getLevel().damageSources().playerAttack(p);
            Disputer elder = s.elder(), younger = s.younger();
            for (Disputer d : new Disputer[] {elder, younger}) {
                d.setHealth(1);
                d.hurtServer(helper.getLevel(), by, 5000);
            }
            check(helper, s.mood() == GreatScales.Mood.END && younger.act() == Disputer.Act.DEATH, "that should be the end of it: " + s.mood());
            // The test's floor is small, and if he ends off the side of it, what he had falls out of the world: so it's looked for as it's left.
            boolean[] left = {false};
            for (int k = 2; k < 150; k += 2) later.at(k, () -> left[0] |= !helper.getLevel().getEntitiesOfClass(ItemEntity.class, s.getBoundingBox().inflate(48).expandTowards(0, -120, 0)).isEmpty());
            later.at(150, () -> {
                check(helper, elder.isRemoved() && younger.isRemoved() && s.mood() == GreatScales.Mood.OVER, "they should be gone");
                check(helper, left[0], "nothing was left behind");
                over(helper, s, p);
            });
        });
    }
}
