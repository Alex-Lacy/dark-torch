package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Paradise;
import darktorch.abyss.ShutDoorBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.jspecify.annotations.Nullable;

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
        if (here && mc.player.tickCount % 20 == 0) carve(mc);
        // Light comes out of the door towards whoever it's open to.
        if (open && mc.level.dimension() == darktorch.abyss.Abyss.LEVEL) for (int n = 0; n < 40; n++) {
            BlockPos at = mc.player.blockPosition().offset(r.nextInt(25) - 12, r.nextInt(9) - 3, r.nextInt(25) - 12);
            BlockState s = mc.level.getBlockState(at);
            if (!s.is(AbyssBlocks.SHUT_DOOR_LEAF.get())) continue;
            Direction out = s.getValue(ShutDoorBlock.FACING);
            mc.level.addParticle(ParticleTypes.END_ROD, at.getX() + r.nextDouble(), at.getY() + r.nextDouble(), at.getZ() + r.nextDouble(), out.getStepX() * 0.03, 0.005, out.getStepZ() * 0.03);
        }
    }

    /** The name cut in one of the trees is always that of whoever's reading it. */
    private static void carve(Minecraft mc) {
        Component name = Component.literal(mc.player.getGameProfile().name());
        int cx = mc.player.chunkPosition().x(), cz = mc.player.chunkPosition().z();
        for (int k = 0; k < 25; k++) {
            LevelChunk chunk = mc.level.getChunkSource().getChunkNow(cx + k % 5 - 2, cz + k / 5 - 2);
            if (chunk == null) continue;
            for (var e : chunk.getBlockEntities().values()) {
                if (e instanceof SignBlockEntity sign && sign.getText(SignTextSlot.FRONT).getMessages(false).getFirst().getContents() instanceof TranslatableContents t && t.getKey().equals("find.darktorch.carved_name.1"))
                    sign.setText(sign.getText(SignTextSlot.FRONT).asMutable().setLine(0, name).setLine(1, Component.empty()).asImmutable(), SignTextSlot.FRONT);
            }
        }
    }

    /** How far off, and how far down, the clear marble looks for you. */
    private static final int BESIDE = 4, BELOW = 3;
    private static final double SURFACE = 14.2 / 16;

    /** The clear marble shows whoever looks into it, with nothing on their head. */
    @SubscribeEvent
    public static void mirror(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Paradise.here(mc.level) || mc.player.isSpectator()) return;
        BlockPos under = marble(mc);
        if (under == null) return;
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (!(mc.getEntityRenderDispatcher().extractEntity(mc.player, part) instanceof AvatarRenderState you)) return;
        you.headEquipment = ItemStack.EMPTY;
        you.headItem.clear();
        you.wornHeadType = null;
        you.nameTag = null;
        you.scoreText = null;
        you.shadowPieces.clear();
        // It has the water over it to shine through.
        you.lightCoords = net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;
        var camera = event.getLevelRenderState().cameraRenderState;
        Vec3 at = mc.player.getPosition(part);
        double face = under.getY() + SURFACE;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x - camera.pos.x, 2 * face - at.y - camera.pos.y, at.z - camera.pos.z);
        // Lit from above, like the one it's the image of.
        var upright = new org.joml.Matrix3f(pose.last().normal());
        pose.scale(1, -1, 1);
        pose.last().normal().set(upright);
        mc.getEntityRenderDispatcher().submit(you, camera, 0, 0, 0, pose, event.getSubmitNodeCollector());
        pose.popPose();
    }

    /** The clear marble nearest to you whose surface you're over. */
    private static @Nullable BlockPos marble(Minecraft mc) {
        BlockPos feet = mc.player.blockPosition(), best = null;
        for (BlockPos p : BlockPos.betweenClosed(feet.offset(-BESIDE, -BELOW, -BESIDE), feet.offset(BESIDE, 0, BESIDE))) {
            BlockState s = mc.level.getBlockState(p);
            if (s.is(AbyssBlocks.CLEAR_MARBLE.get()) && !s.getValue(Paradise.ClearMarbleBlock.UP) && (best == null || p.distSqr(feet) < best.distSqr(feet))) best = p.immutable();
        }
        return best;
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
