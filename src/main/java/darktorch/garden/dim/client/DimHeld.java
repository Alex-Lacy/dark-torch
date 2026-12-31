package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.garden.dim.Dim;
import darktorch.garden.dim.DimGarden;
import darktorch.garden.dim.DimNet;
import darktorch.garden.dim.Kind;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * What the Dark Room does to the hands of whoever is playing (the Dark Room spec, sections 8 and 10): the eyes of a Dim that rides in the dark
 * lantern they hold, and hands that sink out of the way at a window, or a held torch would hide the Dim it is shown to. The lantern's
 * own model is only wrapped, never changed. First draft art; needs Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimHeld {
    private DimHeld() {}

    // ---- Hands ----

    private static final float SINKS = 0.15f, OUTWARD = 0.02f;
    private static float sunk, was;
    private static final float UP = 0.2f, IN = 0.1f;
    private static boolean done, lifted;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        was = sunk;
        Minecraft mc = Minecraft.getInstance();
        boolean window = mc.level != null && mc.player != null && mc.hitResult instanceof BlockHitResult at && mc.level.getBlockState(at.getBlockPos()).is(DimGarden.DUSK_GLASS.get())
                && !mc.level.getEntitiesOfClass(Dim.class, new AABB(at.getBlockPos()).inflate(2)).isEmpty();
        sunk = Mth.clamp(sunk + (window ? 0.12f : -0.12f), 0, 1);
    }

    /** Both hands are drawn from the same place, so it is moved once for the two of them. */
    @SubscribeEvent
    static void hand(RenderHandEvent event) {
        boolean second = event.getHand() == InteractionHand.OFF_HAND && done;
        done = event.getHand() == InteractionHand.MAIN_HAND;
        if (done) lifted = false;
        float k = Mth.smoothstep(Mth.lerp(event.getPartialTick(), was, sunk));
        // Whoever is in the lantern is held up where you can see them.
        if (lifted) event.getPoseStack().translate(IN, -UP, 0);
        lifted = false;
        if (k > 0 && !second) event.getPoseStack().translate(0, -SINKS * k, OUTWARD * k);
        if (event.getHand() == InteractionHand.MAIN_HAND && DimNet.carried != null && event.getItemStack().is(darktorch.ModBlocks.DARK_LANTERN.asItem())) {
            event.getPoseStack().translate(-IN, UP, 0);
            lifted = true;
        }
    }

    // ---- Eyes in the lantern ----

    @SubscribeEvent
    static void models(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().itemStackModels().computeIfPresent(DarkTorchMod.id("dark_lantern"), (id, model) -> new Lantern(model));
    }

    /** The lantern as it is, and in this player's own hand, whoever is in it. */
    private record Lantern(ItemModel plain) implements ItemModel {
        @Override
        public void update(ItemStackRenderState out, ItemStack item, ItemModelResolver resolver, ItemDisplayContext where, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            plain.update(out, item, resolver, where, level, owner, seed);
            int[] who = DimNet.carried;
            boolean first = where.firstPerson(), third = where == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || where == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            if (who == null || !first && !third || owner == null || owner.asLivingEntity() != Minecraft.getInstance().player) return;
            out.appendModelIdentityElement(this);
            out.setAnimated();
            ItemStackRenderState.LayerRenderState layer = out.newLayer();
            layer.setItemTransform(first ? FIRST : THIRD);
            layer.setExtents(() -> CORNERS);
            layer.setupSpecialModel(EYES, who);
        }
    }

    /** As the game holds any flat item. */
    private static final ItemTransform FIRST = new ItemTransform(new Vector3f(0, -90, 25), new Vector3f(1.13f / 16, 3.2f / 16, 1.13f / 16), new Vector3f(0.68f, 0.68f, 0.68f)),
            THIRD = new ItemTransform(new Vector3f(), new Vector3f(0, 3 / 16f, 1 / 16f), new Vector3f(0.55f, 0.55f, 0.55f));
    private static final Vector3fc[] CORNERS = {new Vector3f(0.3f, 0.1f, 0.4f), new Vector3f(0.7f, 0.6f, 0.6f)};

    /** Two eyes and a low belly light behind the lantern's glass, on both faces of it. */
    private static final SpecialModelRenderer<int[]> EYES = new SpecialModelRenderer<>() {
        @Override
        public void submit(int @Nullable [] who, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
            if (who == null || who.length < 3) return;
            float t = Minecraft.getInstance().gui == null ? 0 : (System.nanoTime() / 50_000_000L % 100_000) + (System.nanoTime() % 50_000_000L) / 50_000_000f;
            DimPose.Of of = new DimPose.Of();
            of.now = t;
            of.kind = Kind.of(who[0]);
            of.act = Dim.PAWS_UP;
            DimPose p = DimPose.of(of);
            int belly = who[2];
            for (int pass = 0; pass < 2; pass++)
                collector.order(pass * 2).submitCustomGeometry(pose, pass == 0 ? RenderTypes.entityCutout(Shaders.WHITE) : RenderTypes.eyes(Shaders.WHITE), (at, vc) -> {
                    for (int face = -1; face <= 1; face += 2) {
                        float z = 8 + face * 0.62f, near = z + face * 0.06f, nearer = z + face * 0.12f, sway = 0.35f * DimPose.wave(t, 70);
                        rect(at, vc, 6, 2.6f, 10, 7.6f, z, DimLook.lit(0x1A1226, 1), face);
                        // Its belly glows low in there, and breathes.
                        float big = 1 + 0.15f * DimPose.wave(t, 46);
                        rect(at, vc, 8 + sway - 1.7f * big, 2.6f, 8 + sway + 1.7f * big, 2.6f + 0.7f * big, near, DimLook.lit(belly, 0.7f), face);
                        rect(at, vc, 8 + sway - 1.1f * big, 2.6f, 8 + sway + 1.1f * big, 2.6f + 1.25f * big, near + face * 0.03f, DimLook.lit(belly, 0.95f), face);
                        for (int side = -1; side <= 1; side += 2) {
                            float x = 8 + sway + side * 0.98f, open = Math.max(0.14f, p.lid), y = 5.9f + 0.1f * DimPose.wave(t, 46);
                            rect(at, vc, x - 0.68f, y - 1.05f * open, x + 0.68f, y + 1.05f * open, near, p.lid < 0.2f ? 0xFFD8C49C : 0xFFFFF4DC, face);
                            if (p.lid > 0.25f) rect(at, vc, x - 0.32f + 0.3f * p.eyeX * face, y - 0.62f * open - 0.25f * p.eyeY, x + 0.32f + 0.3f * p.eyeX * face, y + 0.62f * open - 0.25f * p.eyeY, nearer, 0xFF180F22, face);
                        }
                    }
                });
        }

        @Override
        public void getExtents(Consumer<Vector3fc> to) {
            for (Vector3fc v : CORNERS) to.accept(v);
        }

        @Override
        public int @Nullable [] extractArgument(ItemStack item) {
            return DimNet.carried;
        }
    };

    /** A flat rectangle in the item's own pixels, facing out of one side of it. */
    private static void rect(PoseStack.Pose at, VertexConsumer vc, float x0, float y0, float x1, float y1, float z, int argb, int face) {
        float[][] q = {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
        for (int i = 0; i < 4; i++) {
            float[] c = q[face > 0 ? i : 3 - i];
            vc.addVertex(at, c[0] / 16, c[1] / 16, z / 16).setColor(argb).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.pack(15, 15)).setNormal(at, 0, 0, face);
        }
    }
}
