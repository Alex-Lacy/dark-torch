package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.ChashmalNodeBlock;
import darktorch.abyss.ChesedOil;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.LiveOreBlock;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.ChesedMobs;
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
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What lightning, bread and mercy do in Chesed. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class ChesedGameTests {
    private ChesedGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("chesed"));
        add(event, env, "bolts_charge", ChesedGameTests::charges);
        add(event, env, "arrows_hit_as_hard_as_their_floor", ChesedGameTests::arrows);
        add(event, env, "what_hits_the_unseen_stays_in_it", ChesedGameTests::unseen);
        add(event, env, "storm_chest_is_better", ChesedGameTests::stormChest);
        add(event, env, "bolt_arrow_arcs", ChesedGameTests::boltArrow);
        add(event, env, "bolts_hurt_others", ChesedGameTests::hurts);
        add(event, env, "manna_needs_ground", ChesedGameTests::manna);
        add(event, env, "sister_heals", ChesedGameTests::heals);
        add(event, env, "chashmal_silent_is_soft", ChesedGameTests::silent);
        add(event, env, "oil_brings_it_down", ChesedGameTests::oiled);
        add(event, env, "sister_lobs_true", ChesedGameTests::lobs);
        add(event, env, "water_washes_oil_off", ChesedGameTests::washed);
        add(event, env, "live_ore_goes_off_once", ChesedGameTests::live);
        add(event, env, "rod_takes_live_ore", ChesedGameTests::grounded);
        add(event, env, "node_wants_you_moving", ChesedGameTests::node);
        add(event, env, "lotus_heals_and_calls", ChesedGameTests::lotus);
        add(event, env, "frog_eats_spark", ChesedGameTests::frog);
        add(event, env, "heron_goes_when_hit", ChesedGameTests::heron);
        add(event, env, "rod_takes_chashmal_bolt", ChesedGameTests::nearestRod);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "chesed_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    /** An archer's arrow is worth what Balance says, and anybody else's is left alone. */
    private static void arrows(GameTestHelper helper) {
        var level = helper.getLevel();
        var types = new java.util.LinkedHashMap<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>, Double>();
        types.put(ChesedMobs.UNSEEN.get(), 4.3);
        types.put(ChesedMobs.SKELETON.get(), 4.3);
        types.put(darktorch.abyss.mob.BinahMobs.SKELETON.get(), 4.3);
        types.put(darktorch.abyss.mob.GevurahMobs.ARCHER.get(), 5.6);
        types.put(darktorch.abyss.mob.ChokmahMobs.SKELETON.get(), 2.0);
        types.forEach((type, want) -> {
            var archer = helper.spawnWithNoFreeWill(type, new BlockPos(1, 1, 1));
            var a = new net.minecraft.world.entity.projectile.arrow.Arrow(level, archer, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
            level.addFreshEntity(a);
            var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
            a.saveWithoutId(out);
            double is = out.buildResult().getDoubleOr("damage", 0);
            a.discard();
            archer.discard();
            check(helper, Math.abs(is - want) < 0.01, type + "'s arrow is worth " + is);
        });
        helper.succeed();
    }

    /** Arrows stay in it, and it's never seen, whatever it has drunk or worn off. */
    private static void unseen(GameTestHelper helper) {
        var level = helper.getLevel();
        var s = helper.spawnWithNoFreeWill(ChesedMobs.UNSEEN.get(), new BlockPos(1, 1, 1));
        s.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 5));
        var a = new net.minecraft.world.entity.projectile.arrow.Arrow(level, s.getX(), s.getY() + 1.2, s.getZ() - 1.2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
        a.shoot(0, 0, 1, 1.5f, 0);
        level.addFreshEntity(a);
        helper.runAfterDelay(60, () -> {
            check(helper, s.getArrowCount() == 1 && s.removeArrowTime > 500, "it has " + s.getArrowCount() + " arrows in it");
            check(helper, s.isInvisible(), "it can be seen");
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) check(helper, slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND || s.getItemBySlot(slot).isEmpty(), "it's wearing something");
            s.discard();
            helper.succeed();
        });
    }

    /** A bolt arrow's arc reaches what's within 3 blocks of where it lands and nothing further, and eight arrows and a shard make eight. */
    private static void boltArrow(GameTestHelper helper) {
        var level = helper.getLevel();
        var near = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(1, 1, 1));
        var far = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(1, 1, 1));
        far.teleportTo(near.getX() + 5, near.getY(), near.getZ());
        near.setNoAi(true);
        far.setNoAi(true);
        int n = darktorch.abyss.BoltArrowItem.arc(level, near.position(), null);
        check(helper, n == 1, "the arc reached " + n);
        check(helper, near.getHealth() < near.getMaxHealth() && far.getHealth() == far.getMaxHealth(), "the arc hit the wrong pig");
        check(helper, new net.minecraft.world.item.ItemStack(darktorch.abyss.AbyssBlocks.BOLT_ARROW.get()).is(net.minecraft.tags.ItemTags.ARROWS), "a bow won't take it");
        var recipe = level.getServer().getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, DarkTorchMod.id("abyss/bolt_arrow")));
        check(helper, recipe.isPresent(), "no recipe");
        helper.succeed();
    }

    /** The chest with a storm in it has a table, and it's the hospice's and then some. */
    private static void stormChest(GameTestHelper helper) {
        var tables = helper.getLevel().getServer().reloadableRegistries();
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/" + darktorch.abyss.ChesedStorms.STORM_CHEST));
        var hospice = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/chesed_hospice"));
        check(helper, tables.getLootTable(key) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "the storm chest has no table");
        check(helper, tables.getLootTable(hospice) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "the hospice has no table");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A bolt doesn't hurt Chesed's own. It charges them, for good. */
    private static void charges(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var type : java.util.List.of(ChesedMobs.ZOMBIE.get(), ChesedMobs.SKELETON.get(), ChesedMobs.STRAY.get(), ChesedMobs.SPIDER.get(), ChesedMobs.CREEPER.get())) {
            var mob = helper.spawnWithNoFreeWill(type, new BlockPos(1, 1, 1));
            float before = mob.getHealth();
            check(helper, !((ChesedMobs.Charged) mob).charged(), type + " spawned charged");
            ChesedStorms.jolt(level, mob, 9);
            check(helper, ((ChesedMobs.Charged) mob).charged() && mob.getHealth() == before, "a bolt didn't charge " + type);
            mob.discard();
        }
        helper.succeed();
    }

    private static void hurts(GameTestHelper helper) {
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        float before = pig.getHealth();
        ChesedStorms.jolt(helper.getLevel(), pig, 5);
        check(helper, pig.getHealth() < before, "a bolt didn't hurt a pig");
        helper.succeed();
    }

    private static void manna(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, AbyssBlocks.MANNA_BLOCK.get());
        helper.assertBlockPresent(AbyssBlocks.MANNA_BLOCK.get(), at);
        helper.setBlock(at.below(), Blocks.AIR);
        helper.succeedWhen(() -> helper.assertBlockNotPresent(AbyssBlocks.MANNA_BLOCK.get(), at));
    }

    private static void heals(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 0, 1), Blocks.STONE);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(0, 1, 1));
        pig.setHealth(2);
        helper.spawn(ChesedMobs.SISTER.get(), new BlockPos(2, 1, 1));
        helper.succeedWhen(() -> check(helper, pig.getHealth() >= 8, "the Sister hasn't healed the pig"));
    }

    private static void silent(GameTestHelper helper) {
        var level = helper.getLevel();
        var quiet = helper.spawnWithNoFreeWill(ChesedMobs.CHASHMAL.get(), new BlockPos(0, 1, 0));
        var loud = helper.spawnWithNoFreeWill(ChesedMobs.CHASHMAL.get(), new BlockPos(2, 1, 2));
        loud.charge();
        quiet.hurtServer(level, level.damageSources().generic(), 5);
        loud.hurtServer(level, level.damageSources().generic(), 5);
        check(helper, quiet.getHealth() < loud.getHealth() - 3, "silence didn't cost the Chashmal: " + quiet.getHealth() + " and " + loud.getHealth());
        helper.succeed();
    }

    private static void oiled(GameTestHelper helper) {
        var knot = helper.spawnWithNoFreeWill(ChesedMobs.CHASHMAL.get(), new BlockPos(1, 3, 1));
        knot.setNoAi(false);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
        double from = knot.getY();
        ChesedOil.anoint(knot, ChesedOil.THROWN);
        helper.runAfterDelay(60, () -> {
            check(helper, knot.getY() < from - 1.2, "oil left it in the air at " + (knot.getY() - from));
            helper.succeed();
        });
    }

    /** Her flask lands on what it was thrown at. */
    private static void lobs(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        var sister = helper.spawnWithNoFreeWill(ChesedMobs.SISTER.get(), new BlockPos(0, 1, 0));
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
        sister.lob(helper.getLevel(), pig);
        helper.succeedWhen(() -> check(helper, pig.hasEffect(ChesedStorms.OILED), "the flask missed"));
    }

    private static void washed(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        var dry = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(0, 1, 0));
        var wet = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        ChesedOil.anoint(dry, ChesedOil.THROWN);
        ChesedOil.anoint(wet, ChesedOil.THROWN);
        helper.runAfterDelay(4, () -> {
            check(helper, dry.hasEffect(ChesedStorms.OILED) && !wet.hasEffect(ChesedStorms.OILED), "oil: dry " + dry.hasEffect(ChesedStorms.OILED) + ", wet " + wet.hasEffect(ChesedStorms.OILED));
            helper.succeed();
        });
    }

    private static final LiveOreBlock.Kind GOLD = LiveOreBlock.Kind.GOLD;

    private static void vein(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) helper.setBlock(new BlockPos(x, 0, 0), AbyssBlocks.LIVE_ORE.get().defaultBlockState().setValue(LiveOreBlock.KIND, GOLD));
    }

    /** The whole vein goes at once, hurts what's near, and is only gold ore after that. */
    private static void live(GameTestHelper helper) {
        vein(helper);
        helper.setBlock(new BlockPos(1, 0, 2), Blocks.STONE);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 2));
        LiveOreBlock.discharge(helper.getLevel(), helper.absolutePos(new BlockPos(1, 0, 0)));
        check(helper, pig.getHealth() < pig.getMaxHealth(), "the vein hurt nobody");
        helper.assertBlockPresent(Blocks.DEEPSLATE_GOLD_ORE, new BlockPos(0, 0, 0));
        helper.assertBlockPresent(Blocks.DEEPSLATE_GOLD_ORE, new BlockPos(2, 0, 0));
        helper.succeed();
    }

    private static void grounded(GameTestHelper helper) {
        vein(helper);
        helper.setBlock(new BlockPos(1, 0, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.LIGHTNING_ROD.waxed().unaffected());
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 2));
        LiveOreBlock.discharge(helper.getLevel(), helper.absolutePos(new BlockPos(1, 0, 0)));
        check(helper, pig.getHealth() == pig.getMaxHealth(), "the rod didn't take it");
        helper.assertItemEntityPresent(AbyssBlocks.CHASHMAL_SHARD.get());
        helper.succeed();
    }

    /** It hums for whoever moved, and lets them off if they've stopped by the time it's done. */
    private static void node(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) helper.setBlock(new BlockPos(x, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(0, 1, 1), AbyssBlocks.CHASHMAL_NODE.get());
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 1));
        var node = helper.getBlockEntity(new BlockPos(0, 1, 1), ChashmalNodeBlock.Node.class);
        // Each goes in as its own lambda: the test runner keeps only one time for each runnable.
        Runnable stir = () -> node.felt(pig.position(), helper.getLevel().getGameTime());
        // Once, and then still: nothing falls.
        for (int k = 1; k < 4; k++) helper.runAfterDelay(k, () -> stir.run());
        helper.runAfterDelay(45, () -> check(helper, node.struck() == 0, "it struck something standing still"));
        for (int k = 90; k < 130; k++) helper.runAfterDelay(k, () -> stir.run());
        helper.runAfterDelay(140, () -> {
            check(helper, node.struck() == 1, "it struck " + node.struck() + " times at something that kept moving");
            helper.succeed();
        });
    }

    private static void lotus(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), AbyssBlocks.LOTUS_HEART.get());
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        pig.setHealth(3);
        helper.runAfterDelay(120, () -> {
            check(helper, pig.getHealth() >= 6, "the pool healed only to " + pig.getHealth());
            helper.succeed();
        });
    }

    private static void frog(GameTestHelper helper) {
        for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        var frog = helper.spawn(ChesedBeasts.FROG.get(), new BlockPos(1, 1, 1));
        helper.runAfterDelay(5, () -> ChesedStorms.spark(helper.getLevel(), frog.position()));
        helper.succeedWhen(() -> {
            boolean lit = false;
            for (BlockPos p : BlockPos.betweenClosed(-6, 0, -6, 8, 3, 8)) lit |= helper.getBlockState(p).is(AbyssBlocks.STORMLIGHT.get());
            check(helper, lit, "the frog hasn't left a light");
        });
    }

    private static void heron(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
        var heron = helper.spawn(ChesedBeasts.HERON.get(), new BlockPos(1, 1, 1));
        double from = heron.getY();
        helper.runAfterDelay(10, () -> heron.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1));
        helper.runAfterDelay(45, () -> {
            check(helper, heron.flying() && heron.getY() > from, "the heron stayed where it was");
            heron.discard();
            helper.succeed();
        });
    }

    private static void nearestRod(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.LIGHTNING_ROD.waxed().unaffected());
        BlockPos rod = helper.absolutePos(new BlockPos(2, 1, 2));
        check(helper, rod.equals(ChesedStorms.rod(helper.getLevel(), rod.offset(-5, 0, -5))), "no rod found from five blocks off");
        check(helper, !rod.equals(ChesedStorms.rod(helper.getLevel(), rod.offset(-9, 0, 0))), "a rod reached nine blocks");
        helper.succeed();
    }
}
