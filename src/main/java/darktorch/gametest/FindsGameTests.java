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

    private static void all(GameTestHelper helper) {
        List<String> wrong = Finds.wrong();
        if (!wrong.isEmpty()) {
            wrong.forEach(w -> org.slf4j.LoggerFactory.getLogger("finds").error("wrong: {}", w));
            throw helper.assertionException(Component.literal(wrong.size() + " finds are wrong: " + String.join("; ", wrong)));
        }
        helper.succeed();
    }
}
