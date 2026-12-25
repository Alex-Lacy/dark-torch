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

    /** The Divider is in its heap and the Little Ark on its hill while there isn't one in the world, and not otherwise. */
    private static void only(GameTestHelper helper) {
        var level = helper.getLevel();
        var register = darktorch.relic.RelicRegister.of(level);
        var glove = darktorch.relic.Relics.DIVIDER.get();
        var ark = darktorch.relic.Relics.LITTLE_ARK.get();
        register.lost(glove);
        register.lost(ark);
        helper.setBlock(1, 1, 1, net.minecraft.world.level.block.Blocks.STONE);
        var at = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
        check(helper, darktorch.abyss.RelicSites.glove(level, at), "the glove isn't put in its heap");
        var frames = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(at));
        check(helper, frames.size() == 1 && frames.getFirst().getItem().is(glove), "there's no glove there");
        check(helper, !darktorch.abyss.RelicSites.glove(level, at), "there's a second glove");
        frames.forEach(net.minecraft.world.entity.Entity::discard);
        register.lost(glove);
        check(helper, darktorch.abyss.RelicSites.glove(level, at), "a lost glove doesn't come back");
        level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(at)).forEach(net.minecraft.world.entity.Entity::discard);
        register.lost(glove);
        for (int n = 0; n < 2; n++) {
            var one = darktorch.abyss.mob.NetzachMobs.LITTLE_ARK.get().create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
            one.addTag("darktorch.aground");
            one.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            check(helper, level.addFreshEntity(one) == (n == 0), n == 0 ? "the ark isn't there" : "there's a second ark");
            if (n == 0) check(helper, !one.entityTags().contains("darktorch.aground"), "it would be asked again");
            one.discard();
        }
        register.lost(ark);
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
