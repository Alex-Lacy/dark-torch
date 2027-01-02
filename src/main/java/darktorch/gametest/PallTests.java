package darktorch.gametest;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.BuriedBonesBlock;
import darktorch.abyss.CoveredBlock;
import darktorch.abyss.Slabs;
import darktorch.relic.Pall;
import darktorch.relic.Relics;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cloths over things on Binah's shore, and the Pall. */
final class PallTests {
    private PallTests() {}

    private static final BlockPos AT = new BlockPos(1, 1, 1);

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= 2; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
    }

    private static BlockPos chestAt(GameTestHelper helper) {
        floor(helper);
        helper.setBlock(AT, Blocks.CHEST);
        BlockPos at = helper.absolutePos(AT);
        ((ChestBlockEntity) helper.getLevel().getBlockEntity(at)).setItem(4, new ItemStack(Items.DIAMOND, 3));
        return at;
    }

    private static ServerPlayer player(GameTestHelper helper, Vec3 at) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.getInventory().clearContent();
        Vec3 to = helper.absoluteVec(at);
        p.snapTo(to.x, to.y, to.z, 0, -90);
        return p;
    }

    private static void gone(ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
    }

    private static List<ItemEntity> loose(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(AT)).inflate(2.5));
    }

    private static boolean whole(ServerLevel level, BlockPos at) {
        return level.getBlockEntity(at) instanceof ChestBlockEntity c && c.getItem(4).is(Items.DIAMOND) && c.getItem(4).getCount() == 3;
    }

    static void chest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = chestAt(helper);
        CoveredBlock.cover(level, at, List.of(new ItemStack(Items.APPLE)), null, null);
        check(helper, level.getBlockState(at).is(AbyssBlocks.COVERED.get()), "there should be a mound");
        check(helper, loose(helper).isEmpty(), "and nothing should have spilled");
        CoveredBlock.uncover(level, at, null);
        check(helper, whole(level, at), "the chest should be as it was");
        check(helper, loose(helper).stream().filter(i -> i.getItem().is(Items.APPLE)).count() == 1 && loose(helper).stream().allMatch(i -> i.getItem().is(Items.APPLE) || i.getItem().is(Relics.PALL.get())), "with the loose thing by it");
        helper.succeed();
    }

    static void lamp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper);
        helper.setBlock(AT, AbyssBlocks.VIGIL_LAMP.get());
        BlockPos at = helper.absolutePos(AT);
        double x = Slabs.virtualX(at.getX()), z = Slabs.virtualZ(at.getZ());
        check(helper, !CoveredBlock.dark(x, at.getY(), z), "an uncovered lamp shines");
        CoveredBlock.cover(level, at, List.of(), null, null);
        check(helper, CoveredBlock.dark(x, at.getY(), z), "a covered one doesn't");
        CoveredBlock.uncover(level, at, null);
        check(helper, !CoveredBlock.dark(x, at.getY(), z) && level.getBlockState(at).is(AbyssBlocks.VIGIL_LAMP.get()), "and it shines again");
        helper.succeed();
    }

    static void rich(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(AT);
        int plain = 0, gear = 0;
        var bones = AbyssBlocks.BURIED_BONES.get().defaultBlockState();
        for (int k = 0; k < 400; k++) {
            check(helper, Block.getDrops(bones.setValue(BuriedBonesBlock.RICH, true), level, at, null).stream().anyMatch(s -> s.is(AbyssBlocks.OBOL.get())), "a rich grave always has a coin");
            if (Block.getDrops(bones.setValue(BuriedBonesBlock.RICH, true), level, at, null).stream().anyMatch(s -> s.isDamaged() && s.isEnchanted())) gear++;
            if (Block.getDrops(bones, level, at, null).stream().anyMatch(s -> s.is(AbyssBlocks.OBOL.get()))) plain++;
        }
        check(helper, gear > 180 && gear < 300, "gear in 6 of 10, enchanted: " + gear);
        check(helper, plain > 140 && plain < 260, "an ordinary one has a coin half the time: " + plain);
        helper.succeed();
    }

    static void thrown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = chestAt(helper);
        ServerPlayer p = player(helper, new Vec3(0.2, 1, 0.2));
        var cloth = new Pall.Thrown(level, p, new ItemStack(Relics.PALL.get()));
        cloth.snapTo(at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5);
        cloth.setDeltaMovement(0, -0.3, 0);
        level.addFreshEntity(cloth);
        helper.runAfterDelay(15, () -> {
            check(helper, level.getBlockState(at).is(AbyssBlocks.COVERED.get()), "the chest should be covered, not " + level.getBlockState(at));
            CoveredBlock.uncover(level, at, p);
            check(helper, whole(level, at), "and be as it was");
            check(helper, p.getInventory().countItem(Relics.PALL.get()) == 1, "and the cloth go back to the pack");
            gone(p);
            helper.succeed();
        });
    }

    static void living(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper);
        ServerPlayer p = player(helper, new Vec3(0.2, 1, 0.2));
        Zombie z = helper.spawn(EntityTypes.ZOMBIE, AT);
        z.setNoAi(true);
        z.setTarget(p);
        check(helper, Pall.cover(level, z, new ItemStack(Relics.PALL.get()), p), "it should stay on a zombie");
        check(helper, z.getTarget() == null, "which loses you");
        z.setTarget(p);
        check(helper, z.getTarget() == null, "and can't find you");
        z.hurtServer(level, level.damageSources().generic(), 1);
        check(helper, !Pall.covered(z), "harm takes it off");
        check(helper, p.getInventory().countItem(Relics.PALL.get()) == 1, "and it goes back to the pack");
        check(helper, !Pall.cover(level, z, new ItemStack(Relics.PALL.get()), p), "and it can't be covered again so soon");
        gone(p);
        helper.succeed();
    }

    static void yourself(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper);
        ServerPlayer p = player(helper, new Vec3(1.5, 1, 1.5));
        Zombie z = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(0, 1, 0));
        z.setNoAi(true);
        z.setTarget(p);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Relics.PALL.get()));
        Relics.PALL.get().use(level, p, InteractionHand.MAIN_HAND);
        check(helper, p.getInventory().countItem(Relics.PALL.get()) == 0, "it should leave the hand");
        StringBuilder way = new StringBuilder();
        for (int t = 1; t < 70; t += 4) helper.runAfterDelay(t, () -> level.getEntitiesOfClass(Pall.Thrown.class, p.getBoundingBox().inflate(3, 30, 3)).forEach(c -> way.append(c.position().subtract(p.position())).append(' ')));
        helper.runAfterDelay(70, () -> {
            check(helper, Pall.covered(p), "it should come down on whoever threw it: " + way + p.getInventory().countItem(Relics.PALL.get()));
            check(helper, z.getTarget() == null, "and what hunted them loses them");
        });
        helper.runAfterDelay(68 + Pall.LASTS, () -> {
            check(helper, !Pall.covered(p), "it should be off after eight seconds");
            check(helper, p.getInventory().countItem(Relics.PALL.get()) == 1, "and be back in the pack");
            gone(p);
            helper.succeed();
        });
    }

    /** What was under a mound taken away some other way comes out, and what lay loose comes back with block drops turned off. */
    static void removed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = chestAt(helper);
        CoveredBlock.cover(level, at, List.of(new ItemStack(Items.APPLE)), null, null);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        check(helper, loose(helper).stream().anyMatch(i -> i.getItem().is(Items.DIAMOND) && i.getItem().getCount() == 3), "the chest's diamonds should be left: " + loose(helper));
        check(helper, loose(helper).stream().anyMatch(i -> i.getItem().is(Items.APPLE)), "and the apple");
        loose(helper).forEach(net.minecraft.world.entity.Entity::discard);
        helper.setBlock(AT, Blocks.STONE);
        CoveredBlock.cover(level, at, List.of(new ItemStack(Items.APPLE)), null, null);
        var rules = level.getGameRules();
        rules.set(net.minecraft.world.level.gamerules.GameRules.BLOCK_DROPS, false, level.getServer());
        try {
            CoveredBlock.uncover(level, at, null);
        } finally {
            rules.set(net.minecraft.world.level.gamerules.GameRules.BLOCK_DROPS, true, level.getServer());
        }
        check(helper, loose(helper).stream().anyMatch(i -> i.getItem().is(Items.APPLE)), "a loose thing comes back with block drops off");
        helper.succeed();
    }

    /** Nothing kept for someone goes under it; a blast takes it off; the Ark won't take a covered beast; and the wait lasts through a reload. */
    static void fair(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = chestAt(helper);
        ItemEntity kept = new ItemEntity(level, at.getX(), at.getY() + 1, at.getZ(), new ItemStack(Items.GOLD_INGOT));
        kept.setTarget(java.util.UUID.randomUUID());
        ItemEntity forever = new ItemEntity(level, at.getX(), at.getY() + 1, at.getZ(), new ItemStack(Items.GOLD_INGOT));
        forever.setUnlimitedLifetime();
        ItemEntity plain = new ItemEntity(level, at.getX(), at.getY() + 1, at.getZ(), new ItemStack(Items.APPLE));
        check(helper, !Pall.loose(kept) && !Pall.loose(forever) && Pall.loose(plain), "only what's nobody's goes under");
        CoveredBlock.cover(level, at, List.of(), null, new ItemStack(Relics.PALL.get()));
        level.explode(null, at.getX() + 0.5, at.getY() + 1.6, at.getZ() + 0.5, 2f, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        check(helper, whole(level, at), "a blast should take the cloth off, and leave the chest: " + level.getBlockState(at));
        Zombie z = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(0, 1, 0));
        z.setNoAi(true);
        check(helper, Pall.cover(level, z, new ItemStack(Relics.PALL.get()), null), "it should go on a zombie");
        check(helper, !darktorch.relic.LittleArk.mayCapture(z, null), "the Ark won't take it covered");
        Pall.uncover(z);
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        z.saveWithoutId(out);
        Zombie again = new Zombie(level);
        again.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
        check(helper, !Pall.cover(level, again, new ItemStack(Relics.PALL.get()), null), "a reloaded zombie still can't be covered again so soon");
        loose(helper).forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    /** A covered shulker box taken away some other way is left as a box with its things still in it. */
    static void shulker(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper);
        helper.setBlock(AT, Blocks.SHULKER_BOX);
        BlockPos at = helper.absolutePos(AT);
        ((net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity) level.getBlockEntity(at)).setItem(0, new ItemStack(Items.DIAMOND, 5));
        CoveredBlock.cover(level, at, List.of(), null, null);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        check(helper, loose(helper).stream().anyMatch(i -> i.getItem().is(Items.SHULKER_BOX) && i.getItem().getOrDefault(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY).nonEmptyItemCopyStream().anyMatch(d -> d.is(Items.DIAMOND) && d.getCount() == 5)), "the box should be left with its diamonds: " + loose(helper));
        loose(helper).forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    /** On something the world doesn't keep, put away while its thrower is gone, the Pall is kept for them until they come. */
    static void owed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        floor(helper);
        ServerPlayer p = player(helper, new Vec3(0.2, 1, 0.2));
        var w = darktorch.abyss.mob.NetzachMobs.SLEEPWALKER.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        w.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        level.addFreshEntity(w);
        check(helper, Pall.unkept(w), "a Sleepwalker isn't kept");
        check(helper, Pall.cover(level, w, new ItemStack(Relics.PALL.get()), p), "it should go on a Sleepwalker");
        java.util.UUID thrower = p.getUUID();
        gone(p);
        var owed = darktorch.relic.PallOwed.of(level);
        int before = owed.owedTo(thrower);
        Pall.putAway(w);
        w.discard();
        check(helper, owed.owedTo(thrower) == before + 1, "the cloth should be kept for its thrower");
        check(helper, loose(helper).stream().noneMatch(i -> i.getItem().is(Relics.PALL.get())), "not dropped where it would be lost");
        ServerPlayer back = player(helper, new Vec3(0.2, 1, 0.2));
        owed.owe(back.getUUID(), new ItemStack(Relics.PALL.get()));
        owed.giveBack(back);
        check(helper, back.getInventory().countItem(Relics.PALL.get()) == 1 && owed.owedTo(back.getUUID()) == 0, "and given back when they come");
        gone(back);
        helper.succeed();
    }
}
