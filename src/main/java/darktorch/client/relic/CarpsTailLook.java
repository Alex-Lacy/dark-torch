package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.CarpsTailModel;
import darktorch.relic.CarpsTail;
import darktorch.relic.Relics;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * The Carp's Tail while it's a tail: in water, and for as long as its wearer flops after leaving it, their legs are gone and one tail hangs
 * from the hips. It beats forwards and back in a wave that grows towards the fluke, harder the faster they go, and on the ground it lies out
 * in front and slaps. It's drawn in place of whatever is worn on the legs and feet.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class CarpsTailLook {
    private CarpsTailLook() {}

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("carps_tail"), "swim");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/worn/carps_tail_swim.png");
    private static final List<String> JOINTS = List.of("tail1", "tail2", "tail3", "fluke");
    /** How far each joint beats, in degrees, and how far it's bent lying on the ground. */
    private static final float[] BEAT = {7, 14, 20, 28}, LIES = {-26, -8, 4, 4}, SLAPS = {-2, -8, -16, -30};
    /** On the ground they sit: so far down, in pixels. */
    private static final float SITS = 8;
    /** How long it takes to come, in ticks. */
    private static final float COMES = 6;

    /** {@code grown}: how much of it has come, 0 to 1. {@code beat}: where in its beat it is. {@code hard}: how hard it swims. {@code lies}: how far it's on the ground. {@code slaps}: how far it's flopping. {@code turn}: how far its wearer turns, in degrees. */
    public record Tail(float grown, float beat, float hard, float lies, float slaps, float turn) {}

    public static final ContextKey<Tail> TAIL = new ContextKey<>(DarkTorchMod.id("carps_tail"));

    private static final class Swims {
        float wet = Float.NEGATIVE_INFINITY, came, at, beat, hard, lies, slaps, turn, faced;
    }

    private static final Map<Player, Swims> SWIMS = new WeakHashMap<>();
    private static Bent model;

    static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, CarpsTailModel::createBodyLayer);
    }

    static void baked(net.minecraft.client.model.geom.EntityModelSet models) {
        model = new Bent(models.bakeLayer(LAYER));
    }

    static void state(Player p, AvatarRenderState state, List<String> worn) {
        if (!p.getItemBySlot(EquipmentSlot.LEGS).is(Relics.CARPS_TAIL.get()) || p.isSpectator()) {
            SWIMS.remove(p);
            return;
        }
        float now = p.tickCount + state.partialTick;
        boolean wet = p.isInWater() || p.isInLiquid() && !p.isInLava();
        Swims s = SWIMS.computeIfAbsent(p, q -> new Swims());
        float went = Mth.clamp(now - s.at, 0, 4);
        s.at = now;
        if (wet) {
            if (now - s.wet > CarpsTail.FLOPS) s.came = now;
            s.wet = now;
        } else if (now - s.wet >= CarpsTail.FLOPS) return;
        float fast = Math.min(1, (float) p.getDeltaMovement().length() * 3.2f);
        if (p != Minecraft.getInstance().player) fast = Math.min(1, state.walkAnimationSpeed);
        float ease = 1 - (float) Math.exp(-went * 0.22f);
        s.hard += ((wet ? Math.max(fast, state.swimAmount * 0.35f) : 0) - s.hard) * ease;
        s.lies += ((p.onGround() && state.swimAmount < 0.3f ? 1 : 0) - s.lies) * ease;
        s.slaps += ((wet ? 0 : 1) - s.slaps) * ease;
        s.turn += (Mth.clamp(Mth.wrapDegrees(state.bodyRot - s.faced) / Math.max(0.05f, went) * 2.5f, -30, 30) - s.turn) * ease * (went > 0 ? 1 : 0);
        s.faced = state.bodyRot;
        s.beat += went * Mth.lerp(s.slaps, Mth.lerp(s.hard, 0.09f, 0.52f), 0.62f);
        state.setRenderData(TAIL, new Tail(Mth.clamp((now - s.came) / COMES, 0.15f, 1), s.beat, s.hard, s.lies, s.slaps, s.turn));
        worn.remove("carps_tail");
        state.feetEquipment = ItemStack.EMPTY;
        state.legsEquipment = ItemStack.EMPTY;
    }

    /** Bent as each is drawn, since everybody with a tail shares the one model. */
    private static final class Bent extends CarpsTailModel {
        Bent(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState s) {
            super.setupAnim(s);
            Tail t = s.getRenderData(TAIL);
            if (t != null) bend(root().getChild("hips"), t, s.ageInTicks);
        }
    }

    @SubscribeEvent
    static void sits(RenderLivingEvent.Pre<?, ?, ?> event) {
        Tail t = event.getRenderState().getRenderData(TAIL);
        if (t == null) return;
        event.getPoseStack().pushPose();
        event.getPoseStack().translate(0, -SITS / 16 * t.lies, 0);
    }

    @SubscribeEvent
    static void stood(RenderLivingEvent.Post<?, ?, ?> event) {
        if (event.getRenderState().getRenderData(TAIL) != null) event.getPoseStack().popPose();
    }

    private static void bend(ModelPart hips, Tail t, float age) {
        ModelPart at = hips;
        // Flat out the whole tail follows the body; upright it hangs, and kicks a little.
        float hips0 = 4 * Mth.sin(t.beat) * (0.3f + t.hard);
        hips.xRot += Mth.DEG_TO_RAD * Mth.lerp(t.lies, hips0, -56);
        for (int i = 0; i < JOINTS.size(); i++) {
            at = at.getChild(JOINTS.get(i));
            float wave = BEAT[i] * (0.34f + 0.66f * t.hard) * Mth.sin(t.beat - (i + 1) * 0.85f);
            float slap = SLAPS[i] * t.slaps * Math.max(0, Mth.sin(t.beat - i * 0.35f));
            at.xRot += Mth.DEG_TO_RAD * Mth.lerp(t.lies, wave + (1 - t.hard) * 3, LIES[i] + wave * 0.25f + slap);
            at.zRot += Mth.DEG_TO_RAD * t.turn * 0.22f;
        }
        for (int k = -1; k < 2; k += 2) hips.getChild(k > 0 ? "left_fin" : "right_fin").zRot -= k * Mth.DEG_TO_RAD * (8 * Mth.sin(age * 0.12f) - 14 * t.hard - t.turn * k * 0.4f);
    }

    static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> wearer, HumanoidRenderState s, int light) {
        Tail t = s.getRenderData(TAIL);
        if (t == null || model == null) return;
        pose.pushPose();
        wearer.body.translateAndRotate(pose);
        // Its own shape stands at the hips, twelve below the neck.
        pose.translate(0, 12 / 16f, 0);
        pose.scale(1, t.grown, 1);
        pose.translate(0, -12 / 16f, 0);
        out.order(1).submitModel(model, s, pose, RenderTypes.entityCutout(SKIN), light, OverlayTexture.pack(0, s.hasRedOverlay ? 3 : 10), -1, null, s.outlineColor);
        pose.popPose();
    }
}
