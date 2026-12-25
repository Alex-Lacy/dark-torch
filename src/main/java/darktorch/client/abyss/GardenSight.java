package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Paradise;
import darktorch.abyss.ShutDoorBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

/** What's seen of Paradise by one person only: Malkuth's door standing open with light in it, and the white of looking too long at the bright water. And the gold in the air there, which is Keter's. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GardenSight {
    private GardenSight() {}

    private static volatile boolean open;
    private static float white, before;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean now = Paradise.opened(mc.player);
        if (now != open) {
            open = now;
            if (mc.level != null) mc.levelExtractor.allChanged();
        }
        before = white;
        if (mc.player == null || mc.isPaused()) return;
        boolean here = Paradise.here(mc.level);
        white = Math.clamp(white + (here && Paradise.staring(mc.player) ? 1f / Paradise.stares() : -0.04f), 0, 1);
        RandomSource r = mc.level.getRandom();
        if (here && r.nextInt(3) == 0) mc.level.addParticle(ParticleTypes.WAX_ON, mc.player.getX() + r.nextInt(31) - 15, mc.player.getY() + r.nextInt(9) - 1, mc.player.getZ() + r.nextInt(31) - 15, (r.nextDouble() - 0.5) * 2, 0.8, (r.nextDouble() - 0.5) * 2);
        // Light comes out of the door towards whoever it's open to.
        if (open && mc.level.dimension() == darktorch.abyss.Abyss.LEVEL) for (int n = 0; n < 40; n++) {
            BlockPos at = mc.player.blockPosition().offset(r.nextInt(25) - 12, r.nextInt(9) - 3, r.nextInt(25) - 12);
            BlockState s = mc.level.getBlockState(at);
            if (!s.is(AbyssBlocks.SHUT_DOOR_LEAF.get())) continue;
            Direction out = s.getValue(ShutDoorBlock.FACING);
            mc.level.addParticle(ParticleTypes.END_ROD, at.getX() + r.nextDouble(), at.getY() + r.nextDouble(), at.getZ() + r.nextDouble(), out.getStepX() * 0.03, 0.005, out.getStepZ() * 0.03);
        }
    }

    @SubscribeEvent
    public static void tints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(net.minecraft.client.color.block.BlockTintSources.water()), AbyssBlocks.CLEAR_MARBLE.get());
    }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("bright_place"), (graphics, delta) -> {
            float k = before + (white - before) * delta.getGameTimeDeltaPartialTick(false);
            if (k > 0.004f) graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), Math.round(255 * Math.min(1, k * k * 1.1f)) << 24 | 0xFFFDF4);
        });
    }

    /** The light that fills it is the garden's own, borrowed for the leaf. */
    @SubscribeEvent
    public static void models(ModelEvent.ModifyBakingResult event) {
        var all = event.getBakingResult().blockStateModels();
        BlockStateModel along = all.get(light(Direction.Axis.Z)), across = all.get(light(Direction.Axis.X));
        all.replaceAll((state, model) -> state.is(AbyssBlocks.SHUT_DOOR_LEAF.get()) ? new Leaf(model, state.getValue(ShutDoorBlock.FACING).getAxis() == Direction.Axis.Z ? along : across) : model);
    }

    private static BlockState light(Direction.Axis way) {
        return AbyssBlocks.GARDEN_LIGHT.get().defaultBlockState().setValue(Paradise.LightBlock.AXIS, way);
    }

    private static final class Leaf extends DelegateBlockStateModel {
        private final BlockStateModel light;

        Leaf(BlockStateModel of, BlockStateModel light) {
            super(of);
            this.light = light;
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            if (!open) super.collectParts(level, pos, state, random, parts);
            else light.collectParts(level, pos, light(state.getValue(ShutDoorBlock.FACING).getAxis()), random, parts);
        }
    }
}
