package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Malkuth;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What Malkuth's dark does to lights, and its pitch to feet. There's no Abyss on the test server, so its map is in KingdomTest. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class MalkuthGameTests {
    private MalkuthGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("malkuth"));
        add(event, env, "dark_puts_lights_out", MalkuthGameTests::out);
        add(event, env, "carried_light_goes_with_its_owner", MalkuthGameTests::carried);
        add(event, env, "pitch_holds_feet_and_burning_pitch_burns", MalkuthGameTests::pitch);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "malkuth_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 4), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A torch burns down to its stick, a campfire goes out where it stands, and a lantern drops. */
    private static void out(GameTestHelper helper) {
        BlockPos torch = new BlockPos(0, 1, 0), fire = new BlockPos(2, 1, 0), stone = new BlockPos(1, 1, 2);
        helper.setBlock(torch.below(), Blocks.STONE);
        helper.setBlock(torch, Blocks.TORCH);
        helper.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        helper.setBlock(stone, Blocks.GLOWSTONE);
        for (BlockPos p : new BlockPos[] {torch, fire, stone}) Malkuth.out(helper.getLevel(), helper.absolutePos(p), helper.getBlockState(p));
        check(helper, helper.getBlockState(torch).is(AbyssBlocks.SPENT_TORCH.get()), "the torch should be a spent one");
        check(helper, helper.getBlockState(fire).is(Blocks.CAMPFIRE) && !helper.getBlockState(fire).getValue(BlockStateProperties.LIT), "the campfire should stand there unlit");
        check(helper, helper.getBlockState(stone).isAir(), "the glowstone should have dropped");
        helper.succeed();
    }

    /** With nobody there to carry it, it goes out by itself. */
    private static void carried(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, AbyssBlocks.CARRIED_LIGHT.get());
        check(helper, helper.getBlockState(at).getLightEmission(helper.getLevel(), helper.absolutePos(at)) > 10, "it should shine");
        helper.succeedWhen(() -> check(helper, helper.getBlockState(at).isAir(), "still there"));
    }

    private static void pitch(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), AbyssBlocks.PITCH.get());
        helper.setBlock(new BlockPos(2, 0, 2), AbyssBlocks.BURNING_PITCH.get());
        var cold = helper.spawn(EntityTypes.ARMOR_STAND, new BlockPos(0, 1, 0));
        var hot = helper.spawn(EntityTypes.PIG, new BlockPos(2, 1, 2));
        hot.setNoAi(false);
        double top = helper.absolutePos(BlockPos.ZERO).getY() + 1;
        helper.succeedWhen(() -> {
            check(helper, cold.getY() < top - 0.4, "it should sink into the pitch");
            check(helper, hot.isOnFire() || !hot.isAlive(), "burning pitch should burn");
        });
    }
}
