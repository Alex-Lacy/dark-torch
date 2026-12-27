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
}
