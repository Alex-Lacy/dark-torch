package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.Finds;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That every small find can be built: it has a builder, and everything it's made of exists. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class FindsGameTests {
    private FindsGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("finds"));
        String id = "finds_can_all_be_built";
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, FindsGameTests::all));
        String book = "finds_your_book_is_yours";
        event.registerTest(DarkTorchMod.id(book), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), book, FindsGameTests::book));
        String high = "finds_how_high_the_land_stands";
        event.registerTest(DarkTorchMod.id(high), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), high, FindsGameTests::high));
        String only = "finds_relics_lie_there_only_once";
        event.registerTest(DarkTorchMod.id(only), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), only, FindsGameTests::only));
        String cast = "finds_ash_casts_fall_at_a_touch";
        event.registerTest(DarkTorchMod.id(cast), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), cast, FindsGameTests::cast));
        String stones = "finds_stacked_stones_open_once";
        event.registerTest(DarkTorchMod.id(stones), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), stones, FindsGameTests::stacked));
        String saved = "finds_empty_land_is_saved_the_same";
        event.registerTest(DarkTorchMod.id(saved), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), saved, FindsGameTests::saved));
    }

    private static final net.minecraft.world.level.block.Block STONE = net.minecraft.world.level.block.Blocks.TUFF;

    /** Two stones with somebody in them. */
    private static void wall(GameTestHelper helper, int x) {
        helper.setBlock(x, 0, 1, net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(x, 1, 1, STONE);
        helper.setBlock(x, 2, 1, STONE);
        helper.spawn(darktorch.abyss.Immured.TYPE.get(), x, 1, 1).in(STONE.defaultBlockState());
    }

    private static java.util.List<net.minecraft.world.item.ItemStack> lying(GameTestHelper helper, int x) {
        return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(new net.minecraft.core.BlockPos(x, 1, 1))).inflate(1.4)).stream().map(net.minecraft.world.entity.item.ItemEntity::getItem).filter(i -> !i.is(STONE.asItem())).toList();
    }

    /** Two stones stand as they are till one is broken, whichever it is. Then both go and the first to fall out has the Hiding Place, and the next has bones. */
    private static void stacked(GameTestHelper helper) {
        var register = darktorch.relic.RelicRegister.of(helper.getLevel());
        var relic = darktorch.relic.Relics.HIDING_PLACE.get();
        int all = darktorch.abyss.Immured.STANDS + darktorch.abyss.Immured.FALLS + darktorch.abyss.Immured.LIES + 6;
        wall(helper, 1);
        helper.runAfterDelay(20, () -> {
            helper.assertBlockPresent(STONE, 1, 1, 1);
            helper.assertBlockPresent(STONE, 1, 2, 1);
            register.lost(relic);
            helper.setBlock(1, 1, 1, net.minecraft.world.level.block.Blocks.AIR);
        });
        helper.runAfterDelay(20 + all, () -> {
            helper.assertBlockNotPresent(STONE, 1, 2, 1);
            var got = lying(helper, 1);
            if (got.size() != 1 || !got.getFirst().is(relic)) throw helper.assertionException(Component.literal("it should have had the relic: " + got));
            helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1))).inflate(1.4)).forEach(net.minecraft.world.entity.Entity::discard);
            register.claim(relic);
            wall(helper, 1);
        });
        helper.runAfterDelay(40 + all, () -> helper.setBlock(1, 2, 1, net.minecraft.world.level.block.Blocks.AIR));
        helper.runAfterDelay(40 + 2 * all, () -> {
            helper.assertBlockNotPresent(STONE, 1, 1, 1);
            var got = lying(helper, 1);
            register.lost(relic);
            if (got.size() != 1 || !got.getFirst().is(net.minecraft.world.item.Items.BONE)) throw helper.assertionException(Component.literal("it should have been bones: " + got));
            helper.succeed();
        });
    }

    /** Someone caught in ash stands still until anything alive walks into them, and then both halves are gone. */
    private static void cast(GameTestHelper helper) {
        var cast = darktorch.abyss.AbyssBlocks.ASH_CAST.get();
        var upper = cast.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER);
        helper.setBlock(1, 0, 1, net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(1, 1, 1, cast);
        helper.setBlock(1, 2, 1, upper);
        helper.runAfterDelay(20, () -> {
            helper.assertBlockPresent(cast, 1, 1, 1);
            helper.assertBlockPresent(cast, 1, 2, 1);
            helper.spawn(net.minecraft.world.entity.EntityTypes.COW, 1, 1, 1);
        });
        helper.runAfterDelay(30, () -> {
            helper.assertBlockNotPresent(cast, 1, 1, 1);
            helper.assertBlockNotPresent(cast, 1, 2, 1);
            helper.succeed();
        });
    }

    /** A section that is all one block is written down the short way, and that has to be exactly what the game's own long way would write. */
    private static void saved(GameTestHelper helper) {
        var of = net.minecraft.world.level.chunk.PalettedContainerFactory.create(helper.getLevel().registryAccess());
        var codec = of.blockStatesContainerCodec();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (int mixed = 0; mixed < 2; mixed++) {
            var brief = of.createForBlockStates();
            var full = of.createForBlockStates();
            // One that has held something else is no longer known to be all one block, so it goes the long way.
            full.set(1, 2, 3, stone);
            if (mixed == 0) full.set(1, 2, 3, air);
            else brief.set(1, 2, 3, stone);
            // Twice: the way out has to leave it open to be read and written again.
            for (int n = 0; n < 2; n++) {
                var a = codec.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, brief).getOrThrow();
                var b = codec.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, full).getOrThrow();
                if (!a.equals(b)) throw helper.assertionException(Component.literal("saved as " + a + ", not " + b));
                var back = codec.parse(net.minecraft.nbt.NbtOps.INSTANCE, a).getOrThrow();
                if (back.get(1, 2, 3) != (mixed == 0 ? air : stone) || back.get(0, 0, 0) != air) throw helper.assertionException(Component.literal("came back as something else"));
            }
            brief.set(4, 4, 4, stone);
            if (brief.get(4, 4, 4) != stone) throw helper.assertionException(Component.literal("can't be built in after it's saved"));
        }
        helper.succeed();
    }

    /** The book in Hod's empty hall tells whoever opens it about themselves, and nobody else. */
    private static void book(GameTestHelper helper) {
        var in = helper.makeMockServerPlayerInLevel();
        in.awardStat(net.minecraft.stats.Stats.ENTITY_KILLED.get(net.minecraft.world.entity.EntityTypes.COW), 3);
        darktorch.abyss.YourBook.been(in, darktorch.abyss.AbyssMap.HOD);
        var other = helper.makeMockServerPlayerInLevel();
        var pages = darktorch.abyss.YourBook.pages(in);
        String said = pages.toString();
        if (!said.contains("floor.hod") || !said.contains("cow") || said.contains("floor.keter")) throw helper.assertionException(Component.literal("it has it wrong: " + said));
        if (darktorch.abyss.YourBook.pages(other).toString().contains("cow")) throw helper.assertionException(Component.literal("it told somebody about somebody else"));
        helper.succeed();
    }

    /** The Little Ark is on its hill while there isn't one in the world, and not otherwise. */
    private static void only(GameTestHelper helper) {
        var level = helper.getLevel();
        var register = darktorch.relic.RelicRegister.of(level);
        var ark = darktorch.relic.Relics.LITTLE_ARK.get();
        register.lost(ark);
        helper.setBlock(1, 1, 1, net.minecraft.world.level.block.Blocks.STONE);
        var at = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
        // Nobody has the ark until they touch it, so more than one can be seen, and only the first is anyone's.
        var p = helper.makeMockServerPlayerInLevel();
        var arks = new java.util.ArrayList<net.minecraft.world.entity.Entity>();
        for (int n = 0; n < 2; n++) {
            var one = darktorch.abyss.mob.NetzachMobs.LITTLE_ARK.get().create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
            one.addTag("darktorch.aground");
            one.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            check(helper, level.addFreshEntity(one), "the ark isn't there");
            arks.add(one);
        }
        check(helper, !register.isOut(ark), "it's somebody's before it's touched");
        for (var one : arks) net.minecraft.world.entity.player.Player.class.cast(p).attack(one);
        check(helper, register.isOut(ark) && arks.get(1).isRemoved(), "there's a second ark");
        arks.forEach(net.minecraft.world.entity.Entity::discard);
        register.lost(ark);
        // What's laid out in the land is taken by hand, once.
        var seed = darktorch.relic.Relics.MILE_A_MINUTE_SEED.get();
        register.lost(seed);
        for (int n = 0; n < 3; n++) {
            var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, at, net.minecraft.core.Direction.UP);
            frame.addTag("darktorch.laid:mile_a_minute_seed");
            check(helper, level.addFreshEntity(frame) == (n < 2), n < 2 ? "the seed isn't there" : "it's there though somebody has it");
            if (n == 2) break;
            check(helper, frame.getItem().is(seed), "nothing shows");
            if (n == 0) {
                frame.discard();
                continue;
            }
            check(helper, !register.isOut(seed), "one that was passed by was claimed");
            p.interactOn(frame, net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
            check(helper, register.isOut(seed) && frame.isRemoved() && p.getInventory().hasAnyMatching(i -> i.is(seed)), "it can't be taken");
        }
        register.lost(seed);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean right, String wrong) {
        if (!right) throw helper.assertionException(Component.literal(wrong));
    }

    /** Stepping over the empty parts of a tall chunk finds the same heights as the game does by reading all of it. */
    private static void high(GameTestHelper helper) {
        var tall = net.minecraft.world.level.LevelHeightAccessor.create(-2032, 4064);
        var chunk = new net.minecraft.world.level.chunk.ProtoChunk(new net.minecraft.world.level.ChunkPos(0, 0), net.minecraft.world.level.chunk.UpgradeData.EMPTY, tall,
                net.minecraft.world.level.chunk.PalettedContainerFactory.create(helper.getLevel().registryAccess()), null);
        var rand = net.minecraft.util.RandomSource.create(5);
        var of = new net.minecraft.world.level.block.state.BlockState[] {net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState(),
                net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState(), net.minecraft.world.level.block.Blocks.CAVE_AIR.defaultBlockState()};
        for (int n = 0; n < 600; n++) chunk.setBlockState(new net.minecraft.core.BlockPos(rand.nextInt(16), -2032 + rand.nextInt(4064), rand.nextInt(15)), of[rand.nextInt(of.length)]);
        var types = java.util.EnumSet.allOf(net.minecraft.world.level.levelgen.Heightmap.Types.class);
        net.minecraft.world.level.levelgen.Heightmap.primeHeightmaps(chunk, types);
        for (var type : types) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            int y = 2031;
            while (y >= -2032 && !type.isOpaque().test(chunk.getBlockState(new net.minecraft.core.BlockPos(x, y, z)))) y--;
            int found = chunk.getOrCreateHeightmapUnprimed(type).getFirstAvailable(x, z);
            if (found != y + 1) throw helper.assertionException(Component.literal(type + " at " + x + " " + z + " is " + found + " and should be " + (y + 1)));
        }
        helper.succeed();
    }

    private static void all(GameTestHelper helper) {
        List<String> wrong = Finds.wrong();
        if (!wrong.isEmpty()) {
            wrong.forEach(w -> org.slf4j.LoggerFactory.getLogger("finds").error("wrong: {}", w));
            throw helper.assertionException(Component.literal(wrong.size() + " finds are wrong: " + String.join("; ", wrong)));
        }
        helper.succeed();
    }
}
