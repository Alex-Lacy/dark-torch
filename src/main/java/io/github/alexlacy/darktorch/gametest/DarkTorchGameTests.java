package io.github.alexlacy.darktorch.gametest;

import com.mojang.serialization.MapCodec;
import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.block.Absorption;
import io.github.alexlacy.darktorch.darkness.DarknessField;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** In-game checks run by `./gradlew runGameTestServer` in CI, against the real light engine. */
public final class DarkTorchGameTests {
    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TYPES =
            DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    static {
        TYPES.register("function", () -> Instance.CODEC);
    }

    private DarkTorchGameTests() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(DarkTorchGameTests::onRegister);
    }

    private static void onRegister(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("default"));
        add(event, env, "absorbs_what_its_twin_emits", DarkTorchGameTests::absorbsWhatTwinEmits);
        add(event, env, "dark_torch_drinks_glowstone_light", DarkTorchGameTests::drinksLight);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 0);
        event.registerTest(DarkTorchMod.id(name), new Instance(data, name, body));
    }

    static void absorbsWhatTwinEmits(GameTestHelper helper) {
        check(helper, Absorption.of(ModBlocks.DARK_TORCH.get().defaultBlockState()) == 14, "dark torch should absorb 14");
        check(helper, Absorption.of(ModBlocks.DARK_GLOWSTONE.get().defaultBlockState()) == 15, "dark glowstone should absorb 15");
        BlockState candles = ModBlocks.DARK_CANDLE.get().defaultBlockState().setValue(CandleBlock.CANDLES, 3);
        check(helper, Absorption.of(candles) == 0, "an unlit dark candle should absorb nothing");
        check(helper, Absorption.of(candles.setValue(CandleBlock.LIT, true)) == 9, "three lit dark candles should absorb 9");
        check(helper, Absorption.of(Blocks.TORCH.defaultBlockState()) == 0, "a vanilla torch absorbs nothing");
        helper.succeed();
    }

    static void drinksLight(GameTestHelper helper) {
        BlockPos glow = new BlockPos(0, 1, 0), dark = new BlockPos(2, 1, 2), probe = new BlockPos(1, 1, 1);
        helper.setBlock(glow, Blocks.GLOWSTONE);
        helper.runAfterDelay(20, () -> {
            int lit = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(probe));
            check(helper, lit == 13, "glowstone two blocks away should give 13 block light, gave " + lit + " (raw " + raw(helper, probe)
                    + ", at the glowstone " + raw(helper, glow) + ", glowstone emits " + helper.getLevel().getBlockState(helper.absolutePos(glow)).getLightEmission() + ")");
            helper.setBlock(dark, ModBlocks.DARK_TORCH.get());
            helper.runAfterDelay(3, () -> {
                DarknessField field = DarknessField.of(helper.getLevel());
                int d = field.at(helper.absolutePos(probe));
                check(helper, d == 12, "dark torch two blocks away should cast 12 darkness, cast " + d);
                int left = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(probe));
                check(helper, left == 1, "13 light minus 12 darkness should leave 1, left " + left);
                helper.setBlock(dark, Blocks.AIR);
                helper.runAfterDelay(3, () -> {
                    int back = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(probe));
                    check(helper, back == 13, "light should come back when the dark torch goes, was " + back);
                    helper.succeed();
                });
            });
        });
    }

    /** Block light straight from the light engine's storage, without Dark Torch's adjustment. */
    private static int raw(GameTestHelper helper, BlockPos rel) {
        BlockPos p = helper.absolutePos(rel);
        var layer = helper.getLevel().getLightEngine().getLayerListener(LightLayer.BLOCK).getDataLayerData(net.minecraft.core.SectionPos.of(p));
        return layer == null ? -1 : layer.get(p.getX() & 15, p.getY() & 15, p.getZ() & 15);
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("Dark Torch game tests are registered in code");
        });

        private final String name;
        private final Consumer<GameTestHelper> body;

        Instance(TestData<Holder<TestEnvironmentDefinition<?>>> data, String name, Consumer<GameTestHelper> body) {
            super(data);
            this.name = name;
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Dark Torch: " + name);
        }
    }
}
