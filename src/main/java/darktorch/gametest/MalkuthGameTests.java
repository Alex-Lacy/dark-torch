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
import net.minecraft.world.phys.Vec3;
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
        add(event, env, "burning_pitch_costs_armoured_player", MalkuthGameTests::pitchCost);
        add(event, env, "newcomers_get_15_seconds_before_spawns", MalkuthGameTests::settling);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "malkuth_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 4), id, body));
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

    /**
     * For Balance (floor-changes.md, Part L): a survival player in full netherite with Protection IV stands in burning pitch for
     * 5 seconds, and the test logs what it cost them, second by second, and what hurt them.
     */
    private static void pitchCost(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), AbyssBlocks.BURNING_PITCH.get());
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.getAbilities().invulnerable = false;
        var prot = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION);
        var armour = java.util.Map.of(net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.item.Items.NETHERITE_HELMET,
                net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.Items.NETHERITE_CHESTPLATE,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.item.Items.NETHERITE_LEGGINGS,
                net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.item.Items.NETHERITE_BOOTS);
        armour.forEach((slot, item) -> {
            var stack = new net.minecraft.world.item.ItemStack(item);
            stack.enchant(prot, 4);
            p.setItemSlot(slot, stack);
        });
        p.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        // Hungry enough not to heal, so what is lost stays lost.
        p.getFoodData().setFoodLevel(17);
        p.getFoodData().setSaturation(0);
        float start = p.getHealth();
        StringBuilder log = new StringBuilder();
        // A mock player has no client moving it, so each tick does what a real one's would: the blocks it stands in act on it,
        // then it ticks (which is where burning hurts).
        helper.onEachTick(() -> {
            if (!p.isAlive() || p.isRemoved()) return;
            Vec3 at = p.position();
            p.applyEffectsFromBlocks(at, at);
            p.doTick();
        });
        for (int s = 1; s <= 5; s++) {
            int second = s;
            helper.runAfterDelay(20 * s, () -> {
                var last = p.getLastDamageSource();
                log.append(" ").append(second).append("s: ").append(start - p.getHealth()).append(" hp lost")
                        .append(last == null ? "" : " (last " + last.getMsgId() + ")").append(";");
                if (second == 5) {
                    DarkTorchMod.LOGGER.info("Burning pitch, full netherite with Protection IV, 5 s:{}", log);
                    p.level().getServer().getPlayerList().remove(p);
                    check(helper, start - p.getHealth() > 0, "burning pitch should cost something:" + log);
                    helper.succeed();
                }
            });
        }
    }

    /** A player who has just come onto Malkuth is left alone by its spawning for 15 seconds (Balance, Part L). */
    private static void settling(GameTestHelper helper) {
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        darktorch.abyss.kin.MalkuthMobs.tick(helper.getLevel(), p);
        check(helper, darktorch.abyss.kin.MalkuthMobs.settling(p), "just arrived, they should be settling in");
        long at = helper.getLevel().getGameTime();
        helper.onEachTick(() -> darktorch.abyss.kin.MalkuthMobs.tick(helper.getLevel(), p));
        helper.runAfterDelay(darktorch.abyss.kin.MalkuthMobs.SETTLING + 5, () -> {
            boolean still = darktorch.abyss.kin.MalkuthMobs.settling(p);
            p.level().getServer().getPlayerList().remove(p);
            check(helper, !still, "after " + (helper.getLevel().getGameTime() - at) + " ticks they should be fair game");
            helper.succeed();
        });
    }
}
