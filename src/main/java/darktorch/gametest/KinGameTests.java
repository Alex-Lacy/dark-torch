package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Malkuth;
import darktorch.abyss.kin.BeastMobs;
import darktorch.abyss.kin.Boar;
import darktorch.abyss.kin.MalkuthMobs;
import darktorch.abyss.kin.UpperMobs;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Unicorn;
import io.netty.channel.embedded.EmbeddedChannel;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The one trick of each reskinned creature (darktorch.abyss.kin). */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class KinGameTests {
    private KinGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("kin"));
        add(event, env, "snuffer_puts_lights_out", KinGameTests::snuffer);
        add(event, env, "pitch_creeper_leaves_fire", KinGameTests::pitch);
        add(event, env, "torch_eater_goes_for_the_torch", KinGameTests::eater);
        add(event, env, "blind_archer_shoots_the_torch_out", KinGameTests::archer);
        add(event, env, "lamp_bearer_carries_its_light", KinGameTests::bearer);
        add(event, env, "dark_walker_stops_in_the_light", KinGameTests::walker);
        add(event, env, "unicorn_leaves_at_a_drawn_sword", KinGameTests::flees);
        add(event, env, "unicorn_is_won_with_lotus", KinGameTests::fed);
        add(event, env, "unicorn_struck_gores", KinGameTests::gored);
        add(event, env, "frozen_is_let_out_by_lightning", KinGameTests::frozen);
        add(event, env, "reader_wants_its_book_back", KinGameTests::reader);
        add(event, env, "cat_leaves_a_statue_that_stirs", KinGameTests::cat);
        add(event, env, "dew_bee_never_stings", KinGameTests::bee);
        add(event, env, "boar_goes_through_hedges", KinGameTests::boar);
        add(event, env, "boar_misses_who_steps_aside", KinGameTests::aside);
        add(event, env, "tree_serpent_keeps_to_its_tree", KinGameTests::serpent);
        add(event, env, "bogged_arrows_poison", KinGameTests::bogged);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "kin_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 14), id, body));
    }

    /** It finds the trunk beside it, and nothing done to it does anything. */
    private static void serpent(GameTestHelper helper) {
        floor(helper, 3);
        for (int y = 1; y < 8; y++) helper.setBlock(new BlockPos(1, y, 1), Blocks.OAK_LOG);
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.OAK_LOG);
        var it = helper.spawn(BeastMobs.TREE_SERPENT.get(), new BlockPos(1, 1, 2));
        it.setPersistenceRequired();
        Vec3 trunk = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.runAfterDelay(50, () -> {
            check(helper, it.winds(), "it should have found its tree");
            it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lightningBolt(), 50);
            it.push(1, 1, 1);
        });
        helper.runAfterDelay(100, () -> {
            check(helper, it.isAlive() && it.getHealth() == it.getMaxHealth(), "it should be unhurt");
            check(helper, it.position().distanceTo(trunk) < 0.01, "it should be round its trunk, " + trunk + ", not at " + it.position());
            helper.succeed();
        });
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void floor(GameTestHelper helper, int r) {
        // Its edges can lie in chunks the test itself doesn't keep ticking.
        BlockPos low = helper.absolutePos(new BlockPos(-r, 0, -r)), high = helper.absolutePos(new BlockPos(r, 0, r));
        for (int x = Math.min(low.getX(), high.getX()) >> 4; x <= Math.max(low.getX(), high.getX()) >> 4; x++)
            for (int z = Math.min(low.getZ(), high.getZ()) >> 4; z <= Math.max(low.getZ(), high.getZ()) >> 4; z++) helper.getLevel().setChunkForced(x, z, true);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            for (int y = 1; y < 5; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        }
    }

    private static BlockPos torch(GameTestHelper helper, int x, int z) {
        BlockPos at = new BlockPos(x, 1, z);
        helper.setBlock(at, Blocks.TORCH);
        Malkuth.light(helper.getLevel(), helper.absolutePos(at), 100000);
        return at;
    }

    private static Boar boarAt(GameTestHelper helper, ServerPlayer p) {
        // Something to stop it before it's run out of what the test keeps ticking.
        for (int x = -10; x <= 10; x++) for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(x, y, 10), Blocks.STONE);
        Boar b = helper.spawn(BeastMobs.BOAR.get(), new BlockPos(0, 1, -7));
        b.setPersistenceRequired();
        b.setTarget(p);
        return b;
    }

    private static void boar(GameTestHelper helper) {
        floor(helper, 10);
        ServerPlayer p = player(helper, 0.5, 7.5);
        Boar b = boarAt(helper, p);
        for (int x = -10; x <= 10; x++) for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(x, y, 0), AbyssBlocks.BRAMBLE_HEDGE.get());
        helper.succeedWhen(() -> {
            check(helper, p.getHealth() < p.getMaxHealth(), "it should have run them down, it's doing " + b.act());
            check(helper, helper.getBlockState(new BlockPos(0, 1, 0)).isAir(), "there should be a hole in the hedge");
            p.discard();
        });
    }

    private static void aside(GameTestHelper helper) {
        floor(helper, 10);
        ServerPlayer p = player(helper, 0.5, 4.5);
        Boar b = boarAt(helper, p);
        boolean[] ran = new boolean[2];
        helper.onEachTick(() -> {
            if (b.act() == Boar.CHARGE && !ran[0]) {
                ran[0] = true;
                p.snapTo(helper.absoluteVec(new Vec3(5.5, 1, 1)));
            }
            if (b.act() == Boar.SKID) ran[1] = true;
        });
        helper.succeedWhen(() -> {
            check(helper, ran[0] && ran[1], "it should have charged, and gone past: it's doing " + b.act());
            check(helper, !b.caught() && p.getHealth() == p.getMaxHealth(), "one step aside should be enough");
            p.discard();
        });
    }

    private static void snuffer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos near = torch(helper, 6, 0);
        helper.setBlock(new BlockPos(-5, 1, 2), Blocks.LANTERN);
        MalkuthMobs.Snuffer s = helper.spawn(MalkuthMobs.SNUFFER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            check(helper, s.isRemoved(), "it should have gone");
            check(helper, helper.getBlockState(near).is(AbyssBlocks.SPENT_TORCH.get()), "the torch should be out");
            check(helper, helper.getBlockState(new BlockPos(-5, 1, 2)).isAir(), "the lantern should have dropped");
            check(helper, helper.getBlockState(new BlockPos(0, 0, 0)).is(Blocks.STONE), "it shouldn't have broken the ground");
        });
    }

    private static void pitch(GameTestHelper helper) {
        floor(helper, 5);
        MalkuthMobs.PitchCreeper s = helper.spawn(MalkuthMobs.PITCH_CREEPER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            int n = 0;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (helper.getBlockState(new BlockPos(x, 1, z)).is(AbyssBlocks.SPILT_PITCH.get())) n++;
            check(helper, n > 12, "only " + n + " of pitch");
        });
    }

    private static void eater(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 1);
        MalkuthMobs.TorchEater s = helper.spawn(MalkuthMobs.TORCH_EATER.get(), new BlockPos(-5, 1, 0));
        helper.succeedWhen(() -> {
            check(helper, helper.getBlockState(at).isAir(), "the torch is still there");
            check(helper, s.eaten() == 1, "it should have it inside it");
        });
    }

    private static void archer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 0);
        MalkuthMobs.BlindArcher s = helper.spawn(MalkuthMobs.BLIND_ARCHER.get(), new BlockPos(-6, 1, 0));
        s.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
        helper.succeedWhen(() -> check(helper, helper.getBlockState(at).is(AbyssBlocks.SPENT_TORCH.get()), "the torch still burns"));
    }

    private static boolean lit(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(-4, 1, -4, 4, 4, 4)) if (helper.getBlockState(p).is(AbyssBlocks.PASSING_LIGHT.get())) return true;
        return false;
    }

    private static void bearer(GameTestHelper helper) {
        floor(helper, 4);
        MalkuthMobs.LampBearer s = helper.spawn(MalkuthMobs.LAMP_BEARER.get(), new BlockPos(0, 1, 0));
        s.setNoAi(true);
        helper.runAfterDelay(30, () -> {
            check(helper, lit(helper), "there should be a light by its face");
            s.discard();
            helper.succeedWhen(() -> check(helper, !lit(helper), "the light should have gone with it"));
        });
    }

    private static void walker(GameTestHelper helper) {
        floor(helper, 6);
        MalkuthMobs.DarkWalker s = helper.spawn(MalkuthMobs.DARK_WALKER.get(), new BlockPos(0, 1, 0));
        helper.runAfterDelay(5, () -> {
            check(helper, !s.caught(), "nothing's shining on it");
            helper.getLevel().setBlock(helper.absolutePos(new BlockPos(3, 1, 0)), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
            helper.succeedWhen(() -> check(helper, s.caught(), "the light should have caught it"));
        });
    }

    private static ServerPlayer player(GameTestHelper helper, double x, double z) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        // The helper's own mock player is always in creative, and nothing here minds those.
        ServerPlayer p = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, p, cookie);
        p.connection.markClientLoaded();
        p.setGameMode(GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getAbilities().invulnerable = false;
        p.snapTo(helper.absoluteVec(new Vec3(x, 1, z)));
        p.getInventory().clearContent();
        return p;
    }

    private static void flees(GameTestHelper helper) {
        floor(helper, 7);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(0, 1, 0));
        ServerPlayer p = player(helper, 5.5, 0.5);
        helper.runAfterDelay(30, () -> {
            check(helper, u.does() == Unicorn.Does.GRAZES, "empty hands shouldn't trouble it");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        });
        helper.runAfterDelay(50, () -> check(helper, u.does() == Unicorn.Does.STAMPS, "it should be stamping, not " + u.does()));
        helper.runAfterDelay(125, () -> {
            check(helper, u.isRemoved() || u.does() == Unicorn.Does.GALLOPS && u.distanceTo(p) > 10, "it should be off, not " + u.does() + " at " + u.distanceTo(p));
            u.discard();
            p.discard();
            helper.succeed();
        });
    }

    private static void fed(GameTestHelper helper) {
        floor(helper, 4);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(0, 1, 0));
        ServerPlayer p = player(helper, 2.5, 0.5);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.BLUE_LOTUS.get(), 3));
        for (int k = 0; k < 3; k++) {
            boolean last = k == 2;
            helper.runAfterDelay(5 + k * 80, () -> {
                u.mobInteract(p, InteractionHand.MAIN_HAND);
                check(helper, u.does() == Unicorn.Does.BOWS, "it should bow for a lotus");
                check(helper, u.tame() == last, "three lotuses should win it, not more or fewer");
            });
        }
        helper.runAfterDelay(170, () -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        });
        helper.runAfterDelay(270, () -> {
            check(helper, u.does() == Unicorn.Does.GRAZES, "a won one shouldn't mind a sword");
            u.discard();
            p.discard();
            helper.succeed();
        });
    }

    private static void gored(GameTestHelper helper) {
        floor(helper, 7);
        Unicorn u = helper.spawn(ChesedBeasts.UNICORN.get(), new BlockPos(-5, 1, 0));
        ServerPlayer p = player(helper, 5.5, 0.5);
        p.addEffect(new MobEffectInstance(MobEffects.SPEED, 2000));
        helper.runAfterDelay(5, () -> u.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 2));
        helper.succeedWhen(() -> {
            check(helper, p.getHealth() < 14, "it hasn't gored them; " + u.does() + " at " + u.distanceTo(p));
            check(helper, !p.hasEffect(MobEffects.SPEED), "the horn should have taken the speed");
            u.discard();
            p.discard();
        });
    }

    private static void frozen(GameTestHelper helper) {
        floor(helper, 4);
        var it = helper.spawn(UpperMobs.FROZEN.get(), new BlockPos(0, 1, 0));
        double slow = it.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(helper, it.iced() && slow < 0.1, "it should start in ice and slow: " + slow);
        it.charge();
        double quick = it.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(helper, !it.iced() && it.charged() && quick > slow * 2.5, "lightning should let it out: " + quick);
        helper.succeed();
    }

    private static void reader(GameTestHelper helper) {
        floor(helper, 5);
        ServerPlayer p = player(helper, 2, 0);
        var it = helper.spawn(ChokmahMobs.ZOMBIE.get(), new BlockPos(0, 1, 0));
        it.reads(true);
        helper.runAfterDelay(50, () -> {
            check(helper, it.reads() && it.getTarget() == null, "it shouldn't look up while it reads");
            it.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, !it.reads() && it.getTarget() == p, "it should want its book back");
            check(helper, p.getInventory().contains(s -> s.is(Items.WRITTEN_BOOK)), "the player should have the book");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOOK));
            it.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, it.reads() && it.getTarget() == null && p.getMainHandItem().isEmpty(), "another book should do");
            check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, it.getBoundingBox().inflate(3), e -> e.getItem().is(Items.PAPER)).isEmpty(), "a scrap should fall out");
            helper.getLevel().getServer().getPlayerList().remove(p);
            helper.succeed();
        });
    }

    private static void cat(GameTestHelper helper) {
        floor(helper, 7);
        for (int y = 5; y < 10; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        Malach m = helper.spawn(TiferetMobs.MALACH.get(), new BlockPos(0, 1, 0));
        m.set(darktorch.abyss.CityPlan.Arms.values()[0], 0, false, -1, 0);
        var cat = helper.spawn(UpperMobs.CAT.get(), new BlockPos(4, 1, 0));
        cat.setPersistenceRequired();
        boolean[] sat = new boolean[1];
        helper.succeedWhen(() -> {
            boolean up = cat.getY() > m.getY() + 4;
            if (up && cat.isInSittingPose() && !sat[0]) {
                sat[0] = true;
                m.wake();
            }
            check(helper, sat[0], "it never got up there");
            check(helper, !up && !cat.isInSittingPose() && !cat.isNoGravity(), "it should have jumped down");
            m.discard();
        });
    }

    private static void bee(GameTestHelper helper) {
        floor(helper, 5);
        ServerPlayer p = player(helper, 2, 0);
        var it = helper.spawn(UpperMobs.BEE.get(), new BlockPos(0, 2, 0));
        it.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 1);
        helper.runAfterDelay(100, () -> {
            check(helper, !it.isAngry() && it.getTarget() == null && p.getHealth() == p.getMaxHealth(), "it should never be angry");
            helper.getLevel().getServer().getPlayerList().remove(p);
            helper.succeed();
        });
    }

    private static void bogged(GameTestHelper helper) {
        floor(helper, 7);
        ServerPlayer p = player(helper, 6, 0);
        var it = helper.spawn(UpperMobs.BOGGED.get(), new BlockPos(-4, 1, 0));
        it.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        it.reassessWeaponGoal();
        it.setTarget(p);
        helper.succeedWhen(() -> {
            if (it.getTarget() == null) it.setTarget(p);
            check(helper, p.hasEffect(MobEffects.POISON), "its arrow should poison");
            helper.getLevel().getServer().getPlayerList().remove(p);
        });
    }
}
