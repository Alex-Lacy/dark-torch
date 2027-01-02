package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.BladeBlock;
import darktorch.abyss.CrucibleBlock;
import darktorch.abyss.Gevurah;
import darktorch.abyss.MaidenBlock;
import darktorch.abyss.PetardBlock;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.abyss.mob.GevurahMobs;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Hot ground, hot air, blades, blood chests and what gets up again in Gevurah. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class GevurahGameTests {
    private GevurahGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("gevurah"));
        add(event, env, "brimstone_waits", GevurahGameTests::brimstone);
        add(event, env, "air_lifts", GevurahGameTests::lifts);
        add(event, env, "blade_point_pierces", GevurahGameTests::pierces);
        add(event, env, "great_sword_falls_whole", GevurahGameTests::swordFalls);
        add(event, env, "great_sword_keeps_its_shape", GevurahGameTests::swordSaves);
        add(event, env, "blood_chest_shuts_out_hoppers", GevurahGameTests::hopper);
        add(event, env, "golachab_drops_nothing", GevurahGameTests::golachab);
        add(event, env, "petards_go_off_together", GevurahGameTests::petards);
        add(event, env, "shears_cut_the_match", GevurahGameTests::shears);
        add(event, env, "maiden_shuts_and_lets_go", GevurahGameTests::maiden);
        add(event, env, "crucible_pours_once", GevurahGameTests::crucible);
        add(event, env, "ash_ram_butts_once", GevurahGameTests::ram);
        add(event, env, "gremlin_warns_first", GevurahGameTests::gremlin);
        add(event, env, "blaze_strikes_one_line", GevurahGameTests::stroke);
        add(event, env, "ghast_fire_leaves_rising_air", GevurahGameTests::rising);
        add(event, env, "sister_pours_before_it_heals", GevurahGameTests::sister);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "gevurah_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** Two seconds on the crust are free. The third isn't. */
    private static void brimstone(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), AbyssBlocks.BRIMSTONE.get());
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        helper.runAfterDelay(30, () -> check(helper, pig.getHealth() == pig.getMaxHealth(), "the crust burnt at once"));
        helper.runAfterDelay(90, () -> {
            check(helper, pig.getHealth() < pig.getMaxHealth(), "the crust never burnt");
            helper.succeed();
        });
    }

    /** What hot air does settles at the speed it's meant to, whatever is in it. */
    private static void lifts(GameTestHelper helper) {
        for (var type : java.util.List.of(EntityTypes.PIG, EntityTypes.CHICKEN, EntityTypes.VILLAGER)) {
            var e = helper.spawnWithNoFreeWill(type, new BlockPos(1, 1, 1));
            double v = -1;
            for (int i = 0; i < 60; i++) {
                e.setDeltaMovement(0, v, 0);
                Gevurah.lift(e);
                double up = e.getDeltaMovement().y;
                if (i == 59) check(helper, Math.abs(up - Gevurah.RISE) < 0.01, type + " rises at " + up);
                v = (up - e.getGravity()) * 0.98;
            }
            e.discard();
        }
        helper.succeed();
    }

    private static void pierces(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 0, 1);
        helper.setBlock(at, BladeBlock.of(AbyssBlocks.BLADE.get().defaultBlockState(), 0b0011));
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        var level = helper.getLevel();
        BlockPos real = helper.absolutePos(at);
        level.getBlockState(real).getBlock().fallOn(level, level.getBlockState(real), real, pig, 5);
        check(helper, pig.getHealth() <= pig.getMaxHealth() - 6, "the point only did " + (pig.getMaxHealth() - pig.getHealth()));
        helper.succeed();
    }

    private static darktorch.abyss.GreatSword sword(double x, double z, double lean) {
        Vec3 up = new Vec3(Math.sin(lean), Math.cos(lean), 0);
        return new darktorch.abyss.GreatSword(darktorch.abyss.GreatSword.Style.FLAME, new Vec3(x, -0.4, z), up, new Vec3(0, 0, 1), 5, 0.6, 0, 99, 0, true);
    }

    /** Break any part of a giant's sword and nothing unseen is left of it, but one that crosses it still stands. */
    private static void swordFalls(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos one = helper.absolutePos(new BlockPos(1, 21, 1)), two = one.offset(4, 0, 0);
        var steel = AbyssBlocks.GREAT_BLADE.get().defaultBlockState();
        for (BlockPos at : new BlockPos[] {one, two}) {
            level.setBlock(at, steel.setValue(darktorch.abyss.GreatSwordBlock.ROOT, true), 3);
            var root = (darktorch.abyss.GreatSwordBlock.Root) level.getBlockEntity(at);
            root.set(sword(0.5, 0.5, at == one ? 0.4 : -0.4));
            root.build(level);
        }
        java.util.function.IntSupplier left = () -> {
            int n = 0;
            for (BlockPos p : BlockPos.betweenClosed(one.offset(-6, -1, -4), one.offset(10, 12, 4))) if (level.getBlockState(p).getBlock() instanceof darktorch.abyss.GreatSwordBlock) n++;
            return n;
        };
        int both = left.getAsInt();
        check(helper, both > 15, "only " + both + " pieces were built");
        BlockPos hit = one.above(2);
        while (!(level.getBlockState(hit).getBlock() instanceof darktorch.abyss.GreatSwordBlock)) hit = hit.east();
        level.destroyBlock(hit, false);
        int after = left.getAsInt();
        check(helper, after > 5 && after < both, "breaking one of two left " + after + " of " + both);
        level.removeBlock(two, false);
        StringBuilder which = new StringBuilder();
        for (BlockPos p : BlockPos.betweenClosed(one.offset(-6, -1, -4), one.offset(10, 12, 4))) if (level.getBlockState(p).getBlock() instanceof darktorch.abyss.GreatSwordBlock) which.append(p.subtract(one).toShortString()).append("; ");
        check(helper, left.getAsInt() == 0, "of " + both + ", then " + after + " after " + hit.subtract(one).toShortString() + ", unseen pieces were left at " + which);
        helper.succeed();
    }

    private static void swordSaves(GameTestHelper helper) {
        var sword = sword(0.25, 0.75, 0.3);
        var tag = new net.minecraft.nbt.CompoundTag();
        tag.store("Sword", darktorch.abyss.GreatSword.CODEC, sword);
        check(helper, sword.equals(tag.read("Sword", darktorch.abyss.GreatSword.CODEC).orElse(null)), "it came back as " + tag);
        helper.succeed();
    }

    private static void hopper(GameTestHelper helper) {
        BlockPos chest = new BlockPos(1, 2, 1), below = new BlockPos(1, 1, 1);
        helper.setBlock(chest, AbyssBlocks.BLOOD_CHEST.get());
        helper.setBlock(below, Blocks.HOPPER);
        ((net.minecraft.world.Container) helper.getLevel().getBlockEntity(helper.absolutePos(chest))).setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        helper.runAfterDelay(30, () -> {
            check(helper, ((HopperBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(below))).isEmpty(), "a hopper got in without paying");
            helper.succeed();
        });
    }

    /** What gets up again burns without being hurt by it, and leaves nothing the second time. */
    private static void golachab(GameTestHelper helper) {
        var level = helper.getLevel();
        var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        var m = Gevurah.rise(level, GevurahMobs.HUSK.get(), at, 0);
        check(helper, m != null && Gevurah.burner(m), "nothing got up");
        m.setNoAi(true);
        m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        m.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2);
        m.kill(level);
        helper.runAfterDelay(25, () -> {
            helper.assertEntityNotPresent(EntityTypes.ITEM);
            helper.succeed();
        });
    }

    /** Whoever's on the line is struck, and whoever's a step to the side of it isn't. */
    private static void stroke(GameTestHelper helper) {
        var level = helper.getLevel();
        var b = helper.spawnWithNoFreeWill(darktorch.abyss.mob.GevurahFires.BLAZE.get(), 0, 1, 1);
        var on = helper.spawnWithNoFreeWill(EntityTypes.COW, 2, 1, 1);
        var off = helper.spawnWithNoFreeWill(EntityTypes.COW, 2, 1, 4);
        b.strike(level, on.getBoundingBox().getCenter().subtract(b.position().add(0, 1.1, 0)).normalize());
        check(helper, on.getHealth() < on.getMaxHealth() && on.isOnFire(), "the line missed what was on it");
        check(helper, off.getHealth() == off.getMaxHealth(), "the line struck what was beside it");
        helper.succeed();
    }

    /** A spit that lands leaves air that carries something up. */
    private static void rising(GameTestHelper helper) {
        var level = helper.getLevel();
        var at = helper.absolutePos(new BlockPos(1, 1, 1));
        var g = darktorch.abyss.mob.GevurahFires.GHAST.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        g.setPos(at.getX() + 0.5, at.getY() + 8, at.getZ() + 0.5);
        g.setNoAi(true);
        level.addFreshEntity(g);
        g.setXRot(90);
        g.spit(level, net.minecraft.world.phys.Vec3.atBottomCenterOf(at));
        helper.runAfterDelay(50, () -> {
            var air = level.getEntitiesOfClass(darktorch.abyss.mob.GevurahFires.RisingAir.class, new net.minecraft.world.phys.AABB(at).inflate(6));
            check(helper, air.size() == 1, "its fire left " + air.size() + " columns of air");
            var item = new net.minecraft.world.entity.item.ItemEntity(level, air.get(0).getX(), air.get(0).getY() + 1, air.get(0).getZ(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK), 0, 0, 0);
            level.addFreshEntity(item);
            double from = item.getY();
            g.discard();
            helper.runAfterDelay(20, () -> {
                check(helper, item.getY() > from + 3, "the air didn't carry it: " + (item.getY() - from));
                item.discard();
                air.get(0).discard();
                helper.succeed();
            });
        });
    }

    /** Its blades take a moment to come round, and it lies still while it's getting up. */
    private static void gremlin(GameTestHelper helper) {
        var level = helper.getLevel();
        var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        var m = (darktorch.abyss.mob.GevurahMobs.Gremlin) Gevurah.rise(level, GevurahMobs.GREMLIN.get(), at, 0);
        check(helper, m.act() == darktorch.abyss.mob.GevurahMobs.Gremlin.Act.RISE, "it was on its feet at once");
        // Players in other tests are far enough off for it to vanish.
        m.setPersistenceRequired();
        m.goalSelector.removeAllGoals(g -> true);
        m.targetSelector.removeAllGoals(g -> true);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, 1, 1, 1);
        check(helper, !m.doHurtTarget(level, pig) && m.act() == darktorch.abyss.mob.GevurahMobs.Gremlin.Act.RISE, "it struck lying down");
        helper.runAfterDelay(60, () -> {
            check(helper, m.act() == darktorch.abyss.mob.GevurahMobs.Gremlin.Act.NONE, "it never finished getting up");
            m.doHurtTarget(level, pig);
            check(helper, pig.getHealth() == pig.getMaxHealth(), "the blow landed before the blades came round");
        });
        helper.runAfterDelay(75, () -> {
            check(helper, pig.getHealth() < pig.getMaxHealth(), "the blow never landed");
            helper.succeed();
        });
    }

    /** What she pours heals when it leaves her hands, not when she thinks of it. */
    private static void sister(GameTestHelper helper) {
        var she = helper.spawn(darktorch.abyss.mob.ChesedMobs.SISTER.get(), 1, 1, 1);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, 1, 1, 1);
        pig.setHealth(2);
        boolean[] began = {false};
        helper.onEachTick(() -> {
            if (!began[0] && she.act() == darktorch.abyss.mob.SisterOfMercy.Act.MINISTER) {
                began[0] = true;
                check(helper, pig.getHealth() == 2, "it was healed before she poured");
            }
            if (began[0] && pig.getHealth() > 2) helper.succeed();
        });
    }

    private static net.minecraft.world.level.block.state.BlockState livePetard() {
        return AbyssBlocks.PETARD.get().defaultBlockState().setValue(PetardBlock.LIVE, true);
    }

    /** One goes off, and so does the one five blocks from it, though nobody went near that. */
    private static void petards(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 4, 0), b = new BlockPos(0, 9, 0);
        helper.setBlock(a, livePetard());
        helper.setBlock(b, livePetard());
        PetardBlock.light(helper.getLevel(), helper.absolutePos(a), PetardBlock.HISS);
        helper.runAfterDelay(20, () -> check(helper, helper.getBlockState(a).is(AbyssBlocks.PETARD.get()), "it went off without hissing"));
        helper.runAfterDelay(60, () -> {
            check(helper, helper.getBlockState(a).isAir(), "it never went off");
            check(helper, helper.getBlockState(b).isAir(), "the second never went off");
            helper.succeed();
        });
    }

    private static void shears(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, livePetard());
        PetardBlock.light(helper.getLevel(), helper.absolutePos(at), PetardBlock.HISS);
        var p = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHEARS));
        helper.useBlock(at, p);
        helper.runAfterDelay(50, () -> {
            check(helper, helper.getBlockState(at).is(AbyssBlocks.PETARD.get()) && !helper.getBlockState(at).getValue(PetardBlock.LIVE), "a cut petard went off");
            helper.assertItemEntityPresent(net.minecraft.world.item.Items.GUNPOWDER, at, 3);
            helper.succeed();
        });
    }

    /** Someone who stands still and can take it. */
    private static net.minecraft.world.entity.Mob sturdy(GameTestHelper helper, BlockPos at) {
        var v = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, at);
        v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
        v.setHealth(100);
        return v;
    }

    private static void maiden(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), AbyssBlocks.MAIDEN.get());
        var dummy = sturdy(helper, new BlockPos(1, 1, 1));
        helper.runAfterDelay(20, () -> {
            check(helper, dummy.getHealth() == dummy.getMaxHealth() - MaidenBlock.HURTS, "she did " + (dummy.getMaxHealth() - dummy.getHealth()));
            check(helper, dummy.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) == 0, "she isn't holding on");
        });
        helper.runAfterDelay(80, () -> {
            check(helper, dummy.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) > 0, "she never let go");
            check(helper, dummy.getHealth() == dummy.getMaxHealth() - MaidenBlock.HURTS, "she shut twice");
            helper.succeed();
        });
    }

    /** The lava is there, then it isn't, and nothing is left running. */
    private static void crucible(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        BlockPos pot = new BlockPos(1, 3, 1), under = new BlockPos(1, 1, 1);
        helper.setBlock(pot, AbyssBlocks.CRUCIBLE.get());
        CrucibleBlock.under(helper.getLevel(), helper.absolutePos(under));
        helper.runAfterDelay(30, () -> check(helper, helper.getBlockState(under).is(AbyssBlocks.POURED_LAVA.get()), "nothing came down"));
        helper.runAfterDelay(150, () -> {
            check(helper, helper.getBlockState(under).isAir(), "it never went");
            CrucibleBlock.under(helper.getLevel(), helper.absolutePos(under));
            check(helper, helper.getBlockState(pot).getValue(CrucibleBlock.EMPTY), "it filled again");
            helper.succeed();
        });
    }

    private static void ram(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        var ram = helper.spawn(GevurahBeasts.RAM.get(), new BlockPos(0, 1, 1));
        var dummy = sturdy(helper, new BlockPos(2, 1, 1));
        helper.runAfterDelay(10, () -> ram.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(dummy), 1));
        helper.runAfterDelay(150, () -> {
            check(helper, dummy.getHealth() < dummy.getMaxHealth(), "it never butted back");
            check(helper, dummy.getHealth() >= dummy.getMaxHealth() - 5, "it went on butting: " + dummy.getHealth());
            check(helper, ram.getTarget() == null, "it's still angry");
            helper.succeed();
        });
    }
}
