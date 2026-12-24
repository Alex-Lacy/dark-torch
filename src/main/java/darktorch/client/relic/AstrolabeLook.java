package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The Mazzaroth Astrolabe. Held or lying about, it is a real thing: a bronze ring on a handle, inside it a ring that stays
 * level however the hand turns, one that turns to face the way, and a needle aimed straight at the camp, up or down too.
 * In the inventory it is a flat dial that reads like a compass, with a mark for a camp that's well above or below.
 * The pictures come from tools/draw_astrolabe.py.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AstrolabeLook implements SpecialModelRenderer<ItemStack> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("mazzaroth_astrolabe"), "main");
    private static final Identifier TEXTURE = DarkTorchMod.id("textures/entity/relic/astrolabe.png");
    private static final int SIDES = 24;

    private final ModelPart frame, level, turning, needle, tail;

    private AstrolabeLook(ModelPart root) {
        frame = root.getChild("frame");
        level = root.getChild("level");
        turning = root.getChild("turning");
        needle = root.getChild("needle");
        tail = root.getChild("tail");
    }

    // ---- Where it points ----

    /** From {@code from} to the camp in this stack's needle, or null if there's none to find from here. */
    private static @Nullable Vec3 way(ItemStack stack, Vec3 from) {
        var p = Minecraft.getInstance().player;
        Vec3 camp = p == null ? null : RelicSight.aim(p, stack);
        return camp == null ? null : camp.subtract(from);
    }

    /** With nothing to find it turns and tumbles, never quite the same way twice. */
    private static Vec3 lost(double time) {
        double a = time * 0.13 + Math.sin(time * 0.043) * 2.2;
        return new Vec3(Math.sin(a), Math.sin(time * 0.071) * 0.7, Math.cos(a));
    }

    /** For the flat dial: whether the camp is well below (-1), about level (0) or well above (1). Which way round it lies is a compass's own business. */
    public record Height() implements RangeSelectItemModelProperty {
        static final MapCodec<Height> CODEC = MapCodec.unit(new Height());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            ItemOwner at = owner != null ? owner : Minecraft.getInstance().player;
            Vec3 way = at == null ? null : way(stack, at.position());
            return way == null || Math.abs(way.y) < 8 || Math.abs(way.y) < way.horizontalDistance() * 0.1 ? 0 : (float) Math.signum(way.y);
        }

        @Override
        public MapCodec<Height> type() {
            return CODEC;
        }
    }

    // ---- The thing itself, in pixels round its own middle, with y up ----

    private static LayerDefinition shape() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.8f, -9.6f, -0.8f, 1.6f, 3, 1.6f)
                .texOffs(16, 0).addBox(-1.3f, -7.4f, -1.3f, 2.6f, 0.8f, 2.6f).addBox(-1.2f, -10.4f, -1.2f, 2.4f, 1, 2.4f)
                .texOffs(16, 0).addBox(-1, 6.6f, -1, 2, 0.7f, 2)
                .texOffs(0, 0).addBox(-1.1f, 7.3f, -0.4f, 0.6f, 1.6f, 0.8f).addBox(0.5f, 7.3f, -0.4f, 0.6f, 1.6f, 0.8f).addBox(-1.1f, 8.9f, -0.4f, 2.2f, 0.6f, 0.8f), PartPose.ZERO);
        ring(frame, 6.4f, 0.7f, 1.3f, 0, false);
        ring(root.addOrReplaceChild("level", CubeListBuilder.create(), PartPose.ZERO), 5.4f, 0.8f, 0.45f, 16, true);
        ring(root.addOrReplaceChild("turning", CubeListBuilder.create(), PartPose.ZERO), 4.5f, 0.4f, 0.5f, 0, false);
        // Both point along +z.
        PartDefinition needle = root.addOrReplaceChild("needle", CubeListBuilder.create().texOffs(0, 8)
                .addBox(-0.35f, -0.35f, 0.5f, 0.7f, 0.7f, 2.4f).addBox(-0.2f, -0.2f, 2.9f, 0.4f, 0.4f, 2.1f), PartPose.ZERO);
        for (int i = 0; i < 2; i++)
            needle.addOrReplaceChild("head" + i, CubeListBuilder.create().texOffs(0, 8).addBox(-0.75f, -0.2f, -0.75f, 1.5f, 0.4f, 1.5f), PartPose.offsetAndRotation(0, 0, 3, 0, Mth.PI / 4, i * Mth.HALF_PI));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 0).addBox(-0.6f, -0.6f, -0.6f, 1.2f, 1.2f, 1.2f)
                .texOffs(16, 8).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.5f, 2.6f).addBox(-0.6f, -0.6f, -3.9f, 1.2f, 1.2f, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    /** A ring of short bars, upright (facing z) or lying flat. A flat one has degrees cut in its upper side, a long one every quarter. */
    private static void ring(PartDefinition parent, float r, float thick, float wide, int u, boolean flat) {
        float side = (float) (2 * (r + thick / 2) * Math.tan(Math.PI / SIDES));
        for (int i = 0; i < SIDES; i++) {
            CubeListBuilder bar = CubeListBuilder.create().texOffs(u + i % 4 * 2, 0);
            float a = i * Mth.TWO_PI / SIDES;
            if (flat) {
                float cut = i % 6 == 0 ? 0.9f : 0.45f;
                bar.addBox(-side / 2, -wide / 2, r - thick / 2, side, wide, thick).texOffs(0, 16).addBox(-0.12f, wide / 2 - 0.1f, r + thick / 2 - cut + 0.05f, 0.24f, 0.15f, cut);
                parent.addOrReplaceChild("bar" + i, bar, PartPose.rotation(0, a, 0));
            } else parent.addOrReplaceChild("bar" + i, bar.addBox(-side / 2, r - thick / 2, -wide / 2, side, thick, wide), PartPose.rotation(0, 0, a));
        }
    }

    @Override
    public void submit(@Nullable ItemStack stack, PoseStack pose, SubmitNodeCollector out, int light, int overlay, boolean foil, int outline) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double time = mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        RenderType type = RenderTypes.entityCutout(TEXTURE);
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        part(frame, pose, out, type, light, overlay, outline);
        // Both the hand and the world are drawn from the camera with the world's own axes, so undoing the turn so far leaves the world's.
        Matrix4f now = pose.last().pose();
        Vector3f at = now.getTranslation(new Vector3f());
        Quaternionf turned = new Matrix3f(now).getNormalizedRotation(new Quaternionf());
        pose.rotate(turned.invert());
        Vec3 cam = mc.gameRenderer.mainCamera().position();
        Vec3 way = stack == null ? null : way(stack, cam.add(at.x, at.y, at.z));
        if (way == null) way = lost(time);
        way = way.normalize();
        float shake = 0.02f, yaw = (float) Math.atan2(way.x, way.z) + shake * Mth.sin((float) (time * 0.31)), pitch = (float) -Math.asin(way.y) + shake * Mth.sin((float) (time * 0.23 + 1));
        pose.rotate(Axis.YP.rotation(yaw));
        part(level, pose, out, type, light, overlay, outline);
        pose.pushPose();
        pose.rotate(Axis.YP.rotation(Mth.HALF_PI));
        part(turning, pose, out, type, light, overlay, outline);
        pose.popPose();
        pose.rotate(Axis.XP.rotation(pitch));
        part(tail, pose, out, type, light, overlay, outline);
        part(needle, pose, out, type, LightCoordsUtil.FULL_BRIGHT, overlay, outline);
        pose.popPose();
    }

    private static void part(ModelPart part, PoseStack pose, SubmitNodeCollector out, RenderType type, int light, int overlay, int outline) {
        out.submitModelPart(part, pose, type, light, overlay, null, -1, outline);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (int i = 0; i < 8; i++) output.accept(new Vector3f((i & 1) == 0 ? 0.05f : 0.95f, (i & 2) == 0 ? -0.15f : 1.1f, (i & 4) == 0 ? 0.05f : 0.95f));
    }

    @Override
    public ItemStack extractArgument(ItemStack stack) {
        return stack;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {
        static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<ItemStack> bake(SpecialModelRenderer.BakingContext context) {
            return new AstrolabeLook(context.entityModelSet().bakeLayer(LAYER));
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void shapes(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, AstrolabeLook::shape);
    }

    @SubscribeEvent
    public static void models(RegisterSpecialModelRendererEvent event) {
        event.register(DarkTorchMod.id("mazzaroth_astrolabe"), Unbaked.CODEC);
    }

    @SubscribeEvent
    public static void readings(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(DarkTorchMod.id("astrolabe_height"), Height.CODEC);
    }
}
