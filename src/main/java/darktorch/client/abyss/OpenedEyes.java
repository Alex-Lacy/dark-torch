package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Eden;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** What whoever ate of the Tree of Knowledge sees: Doubts worn thin, whatever is after them through any wall, and how much life is left in things. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OpenedEyes {
    private OpenedEyes() {}

    /** Which tree the player had eaten of when the chunks were last drawn: 0, 1 Knowledge, 2 Life. */
    private static volatile int drawn;
    private static final double SEES = 24;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        int now = Eden.ate(mc.player, Eden.Tree.KNOWLEDGE) ? 1 : Eden.ate(mc.player, Eden.Tree.LIFE) ? 2 : 0;
        if (now == drawn) return;
        drawn = now;
        if (now != 1) Eden.hunters = java.util.Set.of();
        if (mc.level != null) mc.levelExtractor.allChanged();
    }

    /** One block in five of a Doubt is drawn, so that it's a cloud of itself. */
    @SubscribeEvent
    public static void models(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) -> {
            Block b = state.getBlock();
            String id = BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(DarkTorchMod.MODID) ? BuiltInRegistries.BLOCK.getKey(b).getPath() : "";
            // The other tree is a Doubt to whoever ate of this one, and looks it to those who know.
            boolean life = b == AbyssBlocks.LIFE_WOOD.get() || b == AbyssBlocks.LIFE_LEAVES.get() || b == AbyssBlocks.LIFE_FRUIT.get();
            return id.startsWith("doubt_") || life ? new Thin(model) : model;
        });
    }

    private static final class Thin extends DelegateBlockStateModel {
        Thin(BlockStateModel of) {
            super(of);
        }

        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            if (drawn == 1 && (pos.getX() * 73428767 ^ pos.getY() * 912931 ^ pos.getZ() * 42317861) * 0x9E3779B9 >>> 28 > 2) return;
            super.collectParts(level, pos, state, random, parts);
        }
    }

    @SubscribeEvent
    public static void outlines(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new com.google.common.reflect.TypeToken<net.minecraft.client.renderer.entity.LivingEntityRenderer<? extends LivingEntity, LivingEntityRenderState, ?>>() {}, OpenedEyes::outline);
    }

    private static void outline(LivingEntity e, LivingEntityRenderState state) {
        if (drawn == 1 && Eden.hunters.contains(e.getId())) state.outlineColor = 0xFFE8ECFF;
    }

    /** A line over everything alive: how much of it is left. */
    @SubscribeEvent
    public static void draw(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (drawn != 1 || mc.player == null || mc.gui.hud.isHidden()) return;
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        float part = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<LivingEntity> near = mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(cam, cam).inflate(SEES), e -> e != mc.player && e.isAlive() && !e.isInvisible() && !(e instanceof ArmorStand) && mc.player.hasLineOfSight(e));
        if (near.isEmpty()) return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), AbyssSky.CLOUD, (pose, out) -> {
            for (LivingEntity e : near) {
                Vec3 at = e.getPosition(part).add(0, e.getBbHeight() + 0.35, 0).subtract(cam);
                float left = Math.clamp(e.getHealth() / e.getMaxHealth(), 0, 1);
                double wide = Math.clamp(e.getBbWidth() * 0.6, 0.35, 1.6);
                bar(pose, out, at, -wide, wide, 0.045, 0.01, 0x10, 0x10, 0x16, 0.7f);
                bar(pose, out, at, -wide, -wide + 2 * wide * left, 0.028, 0, 0xE4, 0xE8, 0xF6, 0.95f);
            }
        });
    }

    private static void bar(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double from, double to, double high, double back, int r, int g, int b, float a) {
        double d = at.length() + 1e-6;
        double[] n = {at.x / d, at.y / d, at.z / d}, u = AbyssSky.side(n), w = AbyssSky.cross(n, u);
        for (double[] c : new double[][] {{from, -high}, {to, -high}, {to, high}, {from, high}})
            AbyssSky.point(pose, out, at.x + n[0] * back, at.y + n[1] * back, at.z + n[2] * back, u, w, c[0], c[1], r, g, b, a);
    }
}
