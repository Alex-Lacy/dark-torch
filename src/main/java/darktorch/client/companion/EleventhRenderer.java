package darktorch.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.companion.Bubble;
import darktorch.companion.Companion;
import darktorch.companion.Eleventh;
import darktorch.companion.Eleventh.Act;
import darktorch.companion.Mood;
import darktorch.companion.Nature;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

/** Draws the Eleventh, what it carries, the glow it has in the dark, and the picture it is thinking. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class EleventhRenderer extends MobRenderer<Eleventh, EleventhRenderer.State, EleventhModel> {
    static final class State extends LivingEntityRenderState {
        Nature nature = Nature.KIND;
        Mood mood = Mood.CALM;
        Bubble bubble = Bubble.NONE;
        Act act = Act.NONE;
        int beads;
        float actAge, offset, ring, shard, tip, lean, droop, radius, dark, bubbleSize;
        /** Its ribbon, from where it is backwards, each point with how much of it is left. */
        final List<Vector4f> trail = new ArrayList<>();
        final ItemStackRenderState carried = new ItemStackRenderState(), picture = new ItemStackRenderState();
    }

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(id("eleventh"), "main");
    private static final Identifier BUBBLES = id("textures/entity/bubbles.png"), HALO = id("textures/entity/halo.png");
    private static final Identifier[] SKINS = new Identifier[Nature.values().length];
    static {
        for (Nature n : Nature.values()) SKINS[n.ordinal()] = id("textures/entity/eleventh_" + n.name().toLowerCase(java.util.Locale.ROOT) + ".png");
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Companion.ASSETS, path);
    }

    @SubscribeEvent
    static void models(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, EleventhModel::create);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Companion.ELEVENTH.get(), EleventhRenderer::new);
    }

    @SubscribeEvent
    static void tints(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(id("nature"), NatureTint.CODEC);
    }

    @SubscribeEvent
    static void lids(RegisterSelectItemModelPropertyEvent event) {
        event.register(id("nature"), Lid.TYPE);
    }

    /** Whose lid to draw on the relic, or nobody's while it is sealed. */
    record Lid() implements SelectItemModelProperty<String> {
        static final Type<Lid, String> TYPE = Type.create(MapCodec.unit(new Lid()), Codec.STRING);

        @Override
        public @Nullable String get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            Companion.Vessel v = stack.get(Companion.VESSEL.get());
            return v == null ? null : Nature.byId(v.nature()).name().toLowerCase(java.util.Locale.ROOT);
        }

        @Override
        public Type<Lid, String> type() {
            return TYPE;
        }

        @Override
        public Codec<String> valueCodec() {
            return Codec.STRING;
        }
    }

    /** The colour of whoever is in the relic. */
    enum NatureTint implements ItemTintSource {
        INSTANCE;

        static final MapCodec<NatureTint> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            Companion.Vessel v = stack.get(Companion.VESSEL.get());
            return 0xFF000000 | (v == null ? 0xFFFFFF : Nature.byId(v.nature()).colour);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return CODEC;
        }
    }

    private EleventhRenderer(EntityRendererProvider.Context context) {
        super(context, new EleventhModel(context.bakeLayer(LAYER), false), 0.25f);
        addLayer(new Light(this, new EleventhModel(context.bakeLayer(LAYER), true)));
    }

    /** The body, its face and the lit beads: always as bright as day. */
    private static final class Light extends RenderLayer<State, EleventhModel> {
        private final EleventhModel model;

        Light(EleventhRenderer parent, EleventhModel model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State s, float yRot, float xRot) {
            if (s.isInvisible) return;
            collector.order(1).submitModel(model, s, pose, RenderTypes.entityCutout(SKINS[s.nature.ordinal()]), LightCoordsUtil.FULL_BRIGHT, getOverlayCoords(s, 0), s.outlineColor);
            // Once more without the sun's shading on its sides, because it is a light and lights have no dark side.
            if (!s.hasRedOverlay) collector.order(2).submitModel(model, s, pose, RenderTypes.eyes(SKINS[s.nature.ordinal()]), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return SKINS[s.nature.ordinal()];
    }

    /** Asleep on your own head it is out of sight, and never a wall of clay across your view. */
    @Override
    public boolean shouldRender(Eleventh e, net.minecraft.client.renderer.culling.Frustum culler, double x, double y, double z, float partial) {
        if (!e.trail().isEmpty()) return true;
        return e.getBoundingBox().getCenter().distanceToSqr(x, y, z) > 1.5 * 1.5 && !e.getBoundingBox().inflate(0.12, 0.7, 0.12).contains(x, y, z) && super.shouldRender(e, culler, x, y, z, partial);
    }

    /** Its thought goes where its name would, so the name waits. */
    @Override
    protected boolean shouldShowName(Eleventh e, double distanceSq) {
        return e.act() != Eleventh.Act.HIDE && e.eased(Eleventh.THINKING, 1) < 0.02f && super.shouldShowName(e, distanceSq);
    }

    @Override
    public void extractRenderState(Eleventh e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.nature = e.nature();
        s.mood = e.mood();
        s.act = e.act();
        s.beads = e.beads();
        s.actAge = e.tickCount - e.actSince + partial;
        s.offset = e.getId() * 17 % 83;
        s.ring = e.eased(Eleventh.RING, partial);
        s.shard = e.eased(Eleventh.SHARD, partial);
        s.tip = e.eased(Eleventh.TIP, partial);
        s.lean = e.eased(Eleventh.LEAN, partial);
        s.droop = e.eased(Eleventh.DROOP, partial);
        s.radius = e.eased(Eleventh.RADIUS, partial);
        s.bubbleSize = e.eased(Eleventh.THINKING, partial);
        s.bubble = e.lastBubble();
        s.dark = 1 - Math.max(LightCoordsUtil.block(s.lightCoords), LightCoordsUtil.sky(s.lightCoords) - e.level().getSkyDarken()) / 15f;
        ribbon(e, s, partial);
        itemModelResolver.updateForNonLiving(s.carried, e.carried(), ItemDisplayContext.GROUND, e);
        itemModelResolver.updateForNonLiving(s.picture, e.lastPicture(), ItemDisplayContext.GUI, e);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        if (s.isInvisible) return;
        if (s.trail.size() > 1) {
            List<Vector4f> t = List.copyOf(s.trail);
            collector.order(1).submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(HALO), (p, vc) -> {
                strand(p, vc, t, 0.5f, 0, 0, s.nature.colour, 0.75f);
                strand(p, vc, t, 0.16f, 0, 0, 0xFFFFFF, 1);
                strand(p, vc, t, 0.14f, 0.26f, 0, 0xFFD76A, 1);
                strand(p, vc, t, 0.14f, 0.26f, Mth.PI, 0xFFF6D8, 0.9f);
            });
        }
        if ((s.act == Act.POP || s.act == Act.HATCH) && s.actAge < 16) {
            float k = s.actAge / 16, out = 1 - (1 - k) * (1 - k);
            int fade = (int) (255 * (1 - k)) << 24;
            collector.order(1).submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(HALO), (p, vc) -> {
                ring(p, vc, 0.28f, 0.3f + 2.6f * out, 0.5f, fade | s.nature.colour);
                ring(p, vc, 0.3f, 0.2f + 1.7f * out, 0.3f, fade | 0xFFF6D8);
            });
        }
        if (s.dark > 0.45f && s.mood != Mood.ASLEEP) {
            float strength = (s.dark - 0.45f) / 0.55f * (0.42f + 0.05f * Mth.sin(s.ageInTicks * 0.07f));
            pose.pushPose();
            pose.translate(0, 0.32, 0);
            pose.rotate(camera.orientation);
            // Behind it, so it never hides the face.
            pose.translate(0, 0, -0.35);
            int colour = (int) (strength * 255) << 24 | s.nature.colour;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(HALO), (p, vc) -> card(p, vc, 0.95f, 0, 0, 1, 1, colour));
            pose.popPose();
        }
        if (!s.carried.isEmpty()) {
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, 180 - s.bodyRot);
            pose.translate(0, -0.16, -0.42);
            pose.scale(0.8f, 0.8f, 0.8f);
            s.carried.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }
        if (s.bubbleSize > 0.02f && s.bubble != Bubble.NONE && s.distanceToCameraSq < 32 * 32) {
            pose.pushPose();
            pose.translate(0, (s.nature == Nature.SHOWOFF ? 1.42 : s.nature == Nature.FIERCE ? 1.28 : 1.16) + 0.02 * Mth.sin(s.ageInTicks * 0.1f) + 0.012 * Math.sqrt(s.distanceToCameraSq), 0);
            pose.rotate(camera.orientation);
            // A little to one side, so it can be read past the hat, and no smaller than it can be read from afar.
            float size = s.bubbleSize * (0.3f + 0.012f * (float) Math.sqrt(s.distanceToCameraSq));
            pose.scale(size, size, size);
            int cell = s.bubble.ordinal();
            float u = cell % 4 / 4f, v = cell / 4 / 4f;
            collector.order(3).submitCustomGeometry(pose, RenderTypes.entityCutout(BUBBLES), (p, vc) -> card(p, vc, 1, u, v, u + 0.25f, v + 0.25f, 0xFFFFFFFF));
            if (s.bubble.showsItem() && !s.picture.isEmpty()) {
                pose.pushPose();
                pose.translate(s.bubble == Bubble.ITEM ? 0 : -0.22, 0.12, 0.06);
                pose.scale(0.98f, 0.98f, 0.02f);
                s.picture.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
            pose.popPose();
        }
    }

    private static void ribbon(Eleventh e, State s, float partial) {
        s.trail.clear();
        List<Eleventh.Trail> t = List.copyOf(e.trail());
        Vec3 here = e.getPosition(partial);
        for (int i = 0; i < t.size() - 1; i++) {
            // A curve through the places it was, or it would be all corners.
            Vec3 a = t.get(Math.max(0, i - 1)).pos(), b = t.get(i).pos(), c = t.get(i + 1).pos(), d = t.get(Math.min(t.size() - 1, i + 2)).pos();
            for (int k = 0; k < 5; k++) {
                double u = k / 5.0;
                Vec3 at = new Vec3(Mth.catmullrom((float) u, (float) (a.x - here.x), (float) (b.x - here.x), (float) (c.x - here.x), (float) (d.x - here.x)),
                        Mth.catmullrom((float) u, (float) (a.y - here.y), (float) (b.y - here.y), (float) (c.y - here.y), (float) (d.y - here.y)),
                        Mth.catmullrom((float) u, (float) (a.z - here.z), (float) (b.z - here.z), (float) (c.z - here.z), (float) (d.z - here.z)));
                float left = 1 - (e.tickCount + partial - t.get(i).at() + (float) u) / Eleventh.TRAIL_LASTS;
                if (left > 0) s.trail.add(new Vector4f((float) at.x, (float) at.y, (float) at.z, left));
            }
        }
    }

    /** One strand of the ribbon, winding round the middle of it. */
    private static void strand(PoseStack.Pose p, VertexConsumer vc, List<Vector4f> t, float tall, float wind, float phase, int rgb, float strength) {
        for (int i = 0; i < t.size() - 1; i++) {
            Vector4f a = t.get(i), b = t.get(i + 1);
            float ya = a.y + wind * Mth.sin(i * 0.3f + phase), yb = b.y + wind * Mth.sin((i + 1) * 0.3f + phase), ha = tall * a.w, hb = tall * b.w;
            int ca = (int) (255 * strength * Math.min(1, a.w * 1.6f)) << 24 | rgb, cb = (int) (255 * strength * Math.min(1, b.w * 1.6f)) << 24 | rgb;
            point(p, vc, a.x, ya - ha, a.z, 0.2f, ca);
            point(p, vc, b.x, yb - hb, b.z, 0.2f, cb);
            point(p, vc, b.x, yb + hb, b.z, 0.8f, cb);
            point(p, vc, a.x, ya + ha, a.z, 0.8f, ca);
        }
    }

    /** A ring of light running out from under it as it lands. */
    private static void ring(PoseStack.Pose p, VertexConsumer vc, float y, float r, float wide, int argb) {
        for (int i = 0; i < 40; i++) {
            float a = Mth.TWO_PI * i / 40, b = Mth.TWO_PI * (i + 1) / 40;
            point(p, vc, Mth.cos(a) * r, y, Mth.sin(a) * r, 0.1f, argb);
            point(p, vc, Mth.cos(a) * (r + wide), y, Mth.sin(a) * (r + wide), 0.9f, argb);
            point(p, vc, Mth.cos(b) * (r + wide), y, Mth.sin(b) * (r + wide), 0.9f, argb);
            point(p, vc, Mth.cos(b) * r, y, Mth.sin(b) * r, 0.1f, argb);
        }
    }

    /** Across the halo's middle, so that every edge is soft. */
    private static void point(PoseStack.Pose p, VertexConsumer vc, float x, float y, float z, float v, int argb) {
        vc.addVertex(p, x, y, z).setColor(argb).setUv(0.5f, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    private static void card(PoseStack.Pose p, VertexConsumer vc, float r, float u0, float v0, float u1, float v1, int argb) {
        corner(p, vc, -r, -r, u0, v1, argb);
        corner(p, vc, r, -r, u1, v1, argb);
        corner(p, vc, r, r, u1, v0, argb);
        corner(p, vc, -r, r, u0, v0, argb);
    }

    private static void corner(PoseStack.Pose p, VertexConsumer vc, float x, float y, float u, float v, int argb) {
        vc.addVertex(p, x, y, 0).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
