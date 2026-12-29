package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.StarRules;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What a dying star does to what's near it, as far as that can be asked without the Abyss, which the test server hasn't got. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class StarGameTests {
    private StarGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("stars"));
        add(event, env, "takes_a_chest_and_leaves_what_cant_burn", StarGameTests::chest);
        add(event, env, "rock_shelters_from_the_blast", StarGameTests::shelter);
        add(event, env, "lets_lie_all_that_somebody_died_with", StarGameTests::died);
        add(event, env, "knows_a_block_a_piston_moved", StarGameTests::pushed);
        add(event, env, "knows_a_block_that_fell", StarGameTests::fell);
        add(event, env, "spares_nobody_for_a_name", StarGameTests::named);
        // These put stars of their own in a map, and a giant's fire reaches a long way, so they're on their own.
        Holder<TestEnvironmentDefinition<?>> alone = event.registerEnvironment(DarkTorchMod.id("stars_alone"));
        add(event, alone, "a_new_block_isnt_held_against_a_gone_giant", StarGameTests::goneGiant);
        add(event, alone, "a_star_far_above_still_burns", StarGameTests::farAbove);
    }

    /** A star of a test's own, at a real place, as far through its life as asked at a time. */
    private static darktorch.abyss.AbyssMap.Star star(darktorch.abyss.AbyssMap map, Vec3 real, double age, long time) {
        long off = Math.floorMod((long) age - time - map.starSet, (long) darktorch.abyss.StarLife.LIFE);
        int c = darktorch.abyss.AbyssMap.CHOKMAH;
        return new darktorch.abyss.AbyssMap.Star(c, real.x - darktorch.abyss.Slabs.realX(c, 0), real.y, real.z - darktorch.abyss.Slabs.realZ(c, 0), 3, off << 17);
    }

    private static void only(darktorch.abyss.AbyssMap map, Vec3 real, darktorch.abyss.AbyssMap.Star... these) {
        int c = darktorch.abyss.AbyssMap.CHOKMAH;
        double x = real.x - darktorch.abyss.Slabs.realX(c, 0), z = real.z - darktorch.abyss.Slabs.realZ(c, 0);
        map.onlyStars(x - 1200, z - 1200, x + 1200, z + 1200, java.util.List.of(these));
    }

    private static final double COLLAPSED = darktorch.abyss.StarLife.Stage.COLLAPSE.start() + 190;

    /** A block put down just after a giant has collapsed isn't burned for it, though what was there before is held against all it did (co-review 18). */
    private static void goneGiant(GameTestHelper helper) {
        var level = helper.getLevel();
        var map = new darktorch.abyss.AbyssMap(1);
        long now = level.getGameTime();
        BlockPos old = helper.absolutePos(new BlockPos(1, 1, 1)), fresh = helper.absolutePos(new BlockPos(1, 2, 1));
        // The giant was 30 blocks below the new one, too far from the old one 32 above that, and has been gone 190 ticks.
        var s = star(map, Vec3.atCenterOf(fresh).add(0, -30, 0), COLLAPSED, now);
        only(map, Vec3.atCenterOf(fresh), s);
        level.setBlock(old.above(50), Blocks.OAK_PLANKS.defaultBlockState(), 3);
        StarRules.count(level, map, old.above(50), now - 400);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.OAK_PLANKS);
        StarRules.count(level, map, fresh, now);
        StarRules.lookAt(level, map, fresh, s.y(), now + 20);
        check(helper, level.getBlockState(fresh).is(Blocks.OAK_PLANKS), "the new block came after the giant and should stand");
        check(helper, level.getBlockState(old.above(50)).is(Blocks.OAK_PLANKS), "and the old one was out of its reach");
        check(helper, StarRules.counted(level, old.above(50)) && StarRules.counted(level, fresh), "both are still counted");
        level.setBlock(old.above(50), Blocks.AIR.defaultBlockState(), 3);
        helper.succeed();
    }

    /** A star far above the one asking still burns what it reached in the same chunk (co-review 19). */
    private static void farAbove(GameTestHelper helper) {
        var level = helper.getLevel();
        var map = new darktorch.abyss.AbyssMap(1);
        long now = level.getGameTime();
        BlockPos b = helper.absolutePos(new BlockPos(1, 1, 1));
        Vec3 at = Vec3.atCenterOf(b);
        // The one asking is at rest 530 below; the giant 30 to one side of the block was a giant in the last 400 ticks.
        var below = star(map, at.add(0, -530, 0), 1000, now);
        var giant = star(map, at.add(30, 0, 0), COLLAPSED, now);
        only(map, at, below, giant);
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.OAK_PLANKS);
        StarRules.count(level, map, b, now - 400);
        StarRules.lookAt(level, map, b, below.y(), now);
        check(helper, level.getBlockState(b).isAir() && !StarRules.counted(level, b), "the giant should have burned it");
        helper.succeed();
    }


    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "star_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void chest(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1), real = helper.absolutePos(at);
        helper.setBlock(at, Blocks.CHEST);
        Container chest = (Container) helper.getLevel().getBlockEntity(real);
        chest.setItem(0, new ItemStack(Items.OAK_LOG, 12));
        chest.setItem(1, new ItemStack(Items.NETHERITE_INGOT, 3));
        StarRules.take(helper.getLevel(), real);
        check(helper, helper.getBlockState(at).isAir(), "the chest is still there");
        var left = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(real).inflate(2));
        check(helper, left.size() == 1 && left.getFirst().getItem().is(Items.NETHERITE_INGOT) && left.getFirst().getItem().getCount() == 3, "it should have left the netherite and nothing else, not " + left);
        helper.succeed();
    }

    private static void shelter(GameTestHelper helper) {
        Vec3 here = Vec3.atCenterOf(helper.absolutePos(new BlockPos(0, 1, 1))), star = here.add(3.2, 0, 0);
        check(helper, !StarRules.sheltered(helper.getLevel(), here, star, 1), "there's nothing in the way");
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
        check(helper, StarRules.sheltered(helper.getLevel(), here, star, 1), "rock should shelter");
        helper.succeed();
    }

    private static void died(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        var drops = new java.util.ArrayList<ItemEntity>();
        drops.add(new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.OAK_LOG)));
        // Something worn, which is only added to the rest as they drop.
        Consumer<net.neoforged.neoforge.event.entity.living.LivingDropsEvent> worn = e -> {
            if (e.getEntity() == player) e.getDrops().add(new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.PAPER)));
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingDropsEvent.class, worn);
        bus.post(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(player, helper.getLevel().damageSources().generic(), drops, true));
        bus.unregister(worn);
        check(helper, drops.size() == 2, "both should drop, not " + drops);
        check(helper, drops.stream().allMatch(d -> d.getPersistentData().getBooleanOr(StarRules.DROPPED, false)), "a star would pull in something they had on");
        helper.succeed();
    }

    private static void pushed(GameTestHelper helper) {
        BlockPos piston = new BlockPos(0, 1, 1), block = new BlockPos(1, 1, 1), after = new BlockPos(2, 1, 1);
        helper.setBlock(block, Blocks.OAK_PLANKS);
        StarRules.count(helper.getLevel(), helper.absolutePos(block));
        Consumer<net.neoforged.neoforge.event.level.PistonEvent.Post> saw = e -> {
            if (e.getPos().equals(helper.absolutePos(piston))) StarRules.pushed(helper.getLevel(), e.getPos(), e.getPistonMoveType().isExtend ? e.getDirection() : e.getDirection().getOpposite());
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.level.PistonEvent.Post.class, saw);
        helper.setBlock(piston, Blocks.STICKY_PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.DirectionalBlock.FACING, net.minecraft.core.Direction.EAST));
        helper.setBlock(piston.above(), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(8, () -> {
            helper.assertBlockPresent(Blocks.OAK_PLANKS, after);
            check(helper, StarRules.counted(helper.getLevel(), helper.absolutePos(after)) && !StarRules.counted(helper.getLevel(), helper.absolutePos(block)), "it was lost count of as it was pushed");
            helper.setBlock(piston.above(), Blocks.AIR);
        });
        helper.runAfterDelay(20, () -> {
            bus.unregister(saw);
            helper.assertBlockPresent(Blocks.OAK_PLANKS, block);
            check(helper, StarRules.counted(helper.getLevel(), helper.absolutePos(block)) && !StarRules.counted(helper.getLevel(), helper.absolutePos(after)), "it was lost count of as it was drawn back");
            helper.succeed();
        });
    }

    private static void fell(GameTestHelper helper) {
        BlockPos from = new BlockPos(1, 3, 1), to = new BlockPos(1, 1, 1);
        helper.setBlock(to.below(), Blocks.STONE);
        helper.setBlock(from, Blocks.SAND);
        StarRules.count(helper.getLevel(), helper.absolutePos(from));
        Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> falls = e -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.item.FallingBlockEntity f && f.blockPosition().equals(helper.absolutePos(from))) StarRules.falls(helper.getLevel(), f);
        };
        Consumer<net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent> landed = e -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.item.FallingBlockEntity f) StarRules.landed(helper.getLevel(), f);
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, falls);
        bus.addListener(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent.class, landed);
        helper.runAfterDelay(40, () -> {
            bus.unregister(falls);
            bus.unregister(landed);
            helper.assertBlockPresent(Blocks.SAND, to);
            check(helper, StarRules.counted(helper.getLevel(), helper.absolutePos(to)) && !StarRules.counted(helper.getLevel(), helper.absolutePos(from)), "it was lost count of as it fell");
            helper.succeed();
        });
    }

    private static void named(GameTestHelper helper) {
        var zombie = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        zombie.setCustomName(Component.literal("Bob"));
        zombie.setPersistenceRequired();
        check(helper, !StarRules.spared(zombie), "a name tag shouldn't keep a star off");
        var reader = darktorch.abyss.mob.ChokmahMobs.ZOMBIE.get().create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        reader.reads(true);
        check(helper, StarRules.spared(reader), "a reader was here with the land");
        helper.succeed();
    }
}
