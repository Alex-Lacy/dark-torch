package darktorch.gametest;

import com.mojang.authlib.GameProfile;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Bodies;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.SnuffedBlock;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.FloorAngels;
import darktorch.abyss.mob.LesserOphan;
import darktorch.abyss.mob.LesserOphan.Kind;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What the lesser Ophan that belongs to each floor does, and how each is got out of. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class FloorAngelTests {
    private FloorAngelTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("floor_angels"));
        add(event, env, "each_floor_has_four", FloorAngelTests::floors);
        add(event, env, "binah_weighs_down", FloorAngelTests::weighs);
        add(event, env, "chesed_strikes_the_highest", FloorAngelTests::strikes);
        add(event, env, "gevurah_gives_back", FloorAngelTests::mirrors);
        add(event, env, "tiferet_blinds_who_looks", FloorAngelTests::blinds);
        add(event, env, "netzach_wakes_the_dead", FloorAngelTests::wakes);
        add(event, env, "hod_swaps", FloorAngelTests::swaps);
        add(event, env, "yesod_pushes_and_pulls", FloorAngelTests::tides);
        add(event, env, "malkuth_lights_come_back", FloorAngelTests::snuffs);
        add(event, env, "broken_while_out_it_still_drops", FloorAngelTests::broken);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "angel_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 20), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** High over the test, each at a height of its own, so that none of them sees another's. */
    private static Vec3 high(GameTestHelper helper, int n) {
        return Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 50 + n * 27, 1)));
    }

    private static <T extends Mob> T put(GameTestHelper helper, EntityType<T> type, Vec3 at) {
        T m = type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
        m.setNoAi(true);
        m.setNoGravity(true);
        m.setPos(at);
        helper.getLevel().addFreshEntity(m);
        return m;
    }

    private static LesserOphan angel(GameTestHelper helper, Kind kind, Vec3 at) {
        LesserOphan o = put(helper, ChokmahMobs.LESSER_OPHAN.get(), at);
        o.setKind(kind);
        return o;
    }

    /** The game's own stand-in is always in creative, and none of this touches those. */
    private static ServerPlayer player(GameTestHelper helper, Vec3 at, float yaw) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "runner"), false);
        ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {
            @Override public GameType gameMode() { return GameType.SURVIVAL; }
            @Override public boolean isInvulnerableTo(ServerLevel l, DamageSource s) { return false; }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
        p.setGameMode(GameType.SURVIVAL);
        p.setNoGravity(true);
        p.snapTo(at.x, at.y, at.z, yaw, 0);
        p.setYHeadRot(yaw);
        return p;
    }

    private static void gone(ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
    }

    private static void floors(GameTestHelper helper) {
        for (int slab : new int[] {AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.HOD, AbyssMap.YESOD, AbyssMap.MALKUTH}) {
            var kinds = FloorAngels.kinds(slab);
            check(helper, kinds.size() == 4 && kinds.containsAll(java.util.List.of(Kind.GAZE, Kind.EMBER, Kind.GRACE)) && kinds.getLast().own(), "floor " + slab + " has " + kinds);
        }
        check(helper, FloorAngels.own(AbyssMap.KETER) == null && FloorAngels.own(AbyssMap.DAAT) == null && FloorAngels.own(AbyssMap.CHOKMAH) == null, "three floors have none of their own");
        check(helper, FloorAngels.kinds(AbyssMap.CHOKMAH).stream().noneMatch(Kind::own), "Chokmah keeps its five");
        helper.succeed();
    }

    private static void weighs(GameTestHelper helper) {
        Vec3 at = high(helper, 0);
        LesserOphan o = angel(helper, Kind.WEIGH, at);
        ServerPlayer near = player(helper, at.add(0, 0, 6), 180), far = player(helper, at.add(0, 0, FloorAngels.WEIGH_REACH + 2), 180);
        near.getAbilities().mayfly = near.getAbilities().flying = true;
        for (int n = 0; n <= FloorAngels.WEIGH_WARNS; n++) {
            check(helper, !near.hasEffect(ChesedStorms.WEIGHED), "before its time, at " + n);
            o.attack(helper.getLevel(), near, n);
        }
        boolean held = near.hasEffect(ChesedStorms.WEIGHED), away = far.hasEffect(ChesedStorms.WEIGHED), flies = near.getAbilities().flying;
        double jump = near.getAttributeValue(Attributes.JUMP_STRENGTH);
        near.removeEffect(ChesedStorms.WEIGHED);
        double after = near.getAttributeValue(Attributes.JUMP_STRENGTH);
        o.discard();
        gone(near);
        gone(far);
        check(helper, held && jump == 0 && !flies, "they should neither jump nor fly: " + held + " " + jump + " " + flies);
        check(helper, after > 0.4, "and should jump again afterwards: " + after);
        check(helper, !away, "whoever got out of its reach is free");
        helper.succeed();
    }

    private static void strikes(GameTestHelper helper) {
        Vec3 at = high(helper, 1);
        LesserOphan o = angel(helper, Kind.STORM, at);
        var low = put(helper, EntityTypes.COW, at.add(0, 0, 6));
        var tall = put(helper, EntityTypes.COW, at.add(0, 3, 9));
        for (int n = 0; n < FloorAngels.STORM_WARNS; n++) o.attack(helper.getLevel(), low, n);
        // At the last moment the other one is the higher.
        low.setPos(low.position().add(0, 5, 0));
        check(helper, low.getHealth() == low.getMaxHealth() && tall.getHealth() == tall.getMaxHealth(), "nothing is struck before its time");
        o.attack(helper.getLevel(), low, FloorAngels.STORM_WARNS);
        float a = low.getHealth(), b = tall.getHealth();
        o.discard();
        boolean hit = a < low.getMaxHealth(), spared = b == tall.getMaxHealth();
        low.discard();
        tall.discard();
        check(helper, hit && spared, "the highest is struck and nobody else: " + a + " " + b);
        helper.succeed();
    }

    private static void mirrors(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 at = high(helper, 2);
        LesserOphan o = angel(helper, Kind.MIRROR, at);
        ServerPlayer p = player(helper, at.add(0, 0, 3), 180);
        o.attack(level, p, 4);
        o.hurtServer(level, level.damageSources().playerAttack(p), 4);
        float own = o.getHealth();
        boolean whole = p.getHealth() == p.getMaxHealth();
        o.attack(level, p, FloorAngels.MIRROR_WARNS + 3);
        o.hurtServer(level, level.damageSources().playerAttack(p), 500);
        float left = p.getHealth(), still = o.getHealth();
        o.discard();
        gone(p);
        check(helper, own < o.getMaxHealth() && whole, "with its eye shut it's hurt like anything else: " + own);
        check(helper, still == own, "with its eye open it isn't: " + still);
        check(helper, left < 20 && left >= 20 - FloorAngels.MIRROR_MOST, "the blow comes back, and no more than it may: " + left);
        helper.succeed();
    }

    private static void blinds(GameTestHelper helper) {
        Vec3 at = high(helper, 3);
        LesserOphan o = angel(helper, Kind.FLASH, at);
        ServerPlayer looks = player(helper, at.add(0, 0, 8), 180), turned = player(helper, at.add(0, 0, 9), 0);
        for (int n = 0; n <= FloorAngels.FLASH_WARNS; n++) o.attack(helper.getLevel(), looks, n);
        boolean a = looks.hasEffect(MobEffects.BLINDNESS), b = turned.hasEffect(MobEffects.BLINDNESS);
        o.discard();
        gone(looks);
        gone(turned);
        check(helper, a && !b, "only whoever looks is blinded: " + a + " " + b);
        helper.succeed();
    }

    private static void wakes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 1, 0))), 0);
        Mob m = helper.spawnWithNoFreeWill(EntityTypes.SKELETON, new BlockPos(1, 1, 1));
        m.addTag(Bodies.ANYWHERE);
        m.hurtServer(level, level.damageSources().playerAttack(p), 1000);
        helper.runAfterDelay(30, () -> {
            var lying = level.getEntitiesOfClass(Mob.class, helper.getBounds().inflate(3), x -> Bodies.of(x) != null);
            check(helper, lying.size() == 1 && Bodies.of(lying.getFirst()).does() == Bodies.Does.LIES, "there should be one lying dead: " + lying);
            LesserOphan o = angel(helper, Kind.RAISE, Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 5, 1))));
            for (int n = 0; n < FloorAngels.RAISE_WARNS; n++) o.attack(level, p, n);
            check(helper, Bodies.of(lying.getFirst()).does() == Bodies.Does.LIES, "not before its time");
            o.attack(level, p, FloorAngels.RAISE_WARNS);
            var now = Bodies.of(lying.getFirst());
            o.discard();
            lying.getFirst().discard();
            gone(p);
            check(helper, now.does() == Bodies.Does.RISES && now.risen() == 0, "it should be getting up, at no cost to it: " + now);
            helper.succeed();
        });
    }

    private static void swaps(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos mid = BlockPos.containing(high(helper, 4));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 9; z++) level.setBlockAndUpdate(mid.offset(x, -1, z), Blocks.STONE.defaultBlockState());
        Vec3 up = Vec3.atBottomCenterOf(mid.above(3)), down = Vec3.atBottomCenterOf(mid.south(6));
        LesserOphan o = angel(helper, Kind.SWAP, up);
        var cow = put(helper, EntityTypes.COW, down);
        for (int n = 0; n <= FloorAngels.SWAP_WARNS; n++) o.attack(level, cow, n);
        boolean swapped = o.position().distanceTo(down) < 0.1 && cow.position().distanceTo(up) < 0.1;
        // With a wall where it would put somebody, it stays where it is.
        o.setPos(up);
        cow.setPos(down);
        level.setBlockAndUpdate(BlockPos.containing(up).above(), Blocks.STONE.defaultBlockState());
        o.setPos(up.add(0, -0.15, 0));
        for (int n = FloorAngels.SWAP_WARNS; n <= FloorAngels.SWAP_WARNS; n++) o.attack(level, cow, n);
        boolean stays = cow.position().distanceTo(down) < 0.1;
        level.setBlockAndUpdate(BlockPos.containing(up).above(), Blocks.AIR.defaultBlockState());
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 9; z++) level.setBlockAndUpdate(mid.offset(x, -1, z), Blocks.AIR.defaultBlockState());
        o.discard();
        cow.discard();
        check(helper, swapped, "each should be where the other was");
        check(helper, stays, "nobody is put into a wall");
        helper.succeed();
    }

    private static void tides(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 at = high(helper, 5);
        LesserOphan o = angel(helper, Kind.TIDE, at);
        ServerPlayer p = player(helper, at.add(0, 0, 5), 180);
        p.setDeltaMovement(Vec3.ZERO);
        o.attack(level, p, FloorAngels.TIDE_WARNS);
        double edge = p.getDeltaMovement().z;
        for (int z = 3; z <= 17; z++) level.setBlockAndUpdate(BlockPos.containing(at).offset(0, -1, z), Blocks.STONE.defaultBlockState());
        o.attack(level, p, FloorAngels.TIDE_WARNS);
        double out = p.getDeltaMovement().z;
        p.setDeltaMovement(Vec3.ZERO);
        p.setPos(at.add(0, 0, 3.6));
        o.attack(level, p, FloorAngels.TIDE_TURNS + 1);
        double held = p.getDeltaMovement().z;
        p.setPos(at.add(0, 0, 9));
        p.setDeltaMovement(Vec3.ZERO);
        o.attack(level, p, FloorAngels.TIDE_TURNS + 1);
        double in = p.getDeltaMovement().z;
        for (int z = 3; z <= 17; z++) level.setBlockAndUpdate(BlockPos.containing(at).offset(0, -1, z), Blocks.AIR.defaultBlockState());
        o.discard();
        gone(p);
        check(helper, edge == 0 && held == 0, "nobody is taken over an edge: " + edge + " " + held);
        check(helper, out > 0.5 && in < -0.03, "out and then in: " + out + " " + in);
        helper.succeed();
    }

    private static void snuffs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos mid = BlockPos.containing(high(helper, 0)).offset(0, -12, 0);
        for (int x = -2; x <= 2; x++) level.setBlockAndUpdate(mid.offset(x, -1, 0), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(mid.offset(0, 0, -1), Blocks.STONE.defaultBlockState());
        BlockState[] were = {Blocks.TORCH.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, net.minecraft.core.Direction.SOUTH), Blocks.CAMPFIRE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()};
        for (int i = 0; i < 5; i++) level.setBlockAndUpdate(mid.offset(i - 2, 0, 0), were[i]);
        LesserOphan o = angel(helper, Kind.SNUFF, Vec3.atBottomCenterOf(mid.above(4)));
        for (int n = 0; n < FloorAngels.SNUFF_WARNS; n++) o.attack(level, o, n);
        for (int i = 0; i < 5; i++) check(helper, level.getBlockState(mid.offset(i - 2, 0, 0)) == were[i], were[i] + " went out early");
        o.attack(level, o, FloorAngels.SNUFF_WARNS);
        // Whatever happens to it, they come back.
        o.discard();
        for (int i = 0; i < 5; i++) check(helper, level.getBlockState(mid.offset(i - 2, 0, 0)).getLightEmission() == 0, were[i] + " is still alight");
        // And look it: every one of these would be drawn burning if it were drawn as what it was.
        for (int i = 0; i < 5; i++) check(helper, level.getBlockEntity(mid.offset(i - 2, 0, 0)) instanceof SnuffedBlock.Out out && out.looks() != were[i], were[i] + " still looks alight");
        helper.runAfterDelay(FloorAngels.DARK_FOR - 10, () -> check(helper, level.getBlockState(mid).is(AbyssBlocks.SNUFFED.get()), "they should still be out"));
        helper.runAfterDelay(FloorAngels.DARK_FOR + 5, () -> {
            boolean all = true;
            StringBuilder said = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                BlockState now = level.getBlockState(mid.offset(i - 2, 0, 0));
                all &= now == were[i];
                said.append(now).append(' ');
            }
            for (BlockPos b : BlockPos.betweenClosed(mid.offset(-2, -1, -1), mid.offset(2, 0, 0))) level.setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
            check(helper, all, "every one should be as it was: " + said);
            helper.succeed();
        });
    }

    private static void broken(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(at, Blocks.LANTERN.defaultBlockState());
        SnuffedBlock.snuff(level, at, 60);
        check(helper, level.getBlockState(at).is(AbyssBlocks.SNUFFED.get()), "it should be out");
        level.destroyBlock(at, true);
        helper.runAfterDelay(2, () -> {
            var lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(2));
            int n = lying.stream().mapToInt(i -> i.getItem().getCount()).sum();
            boolean lantern = n == 1 && lying.getFirst().getItem().is(Blocks.LANTERN.asItem());
            lying.forEach(ItemEntity::discard);
            check(helper, lantern, "it should leave one lantern: " + lying);
            helper.succeed();
        });
    }
}
