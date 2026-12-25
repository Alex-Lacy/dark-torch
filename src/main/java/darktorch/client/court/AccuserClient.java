package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.AccuserAnimations;
import darktorch.client.AccuserModel;
import darktorch.court.Accuser;
import darktorch.court.Court;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the Accuser looks: his scroll, rolled with a seal for each line to come and then open, and his iron, in his hand or planted while he reads.
 * What he writes on the floor is drawn by {@link FireMarkClient}.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AccuserClient {
    private AccuserClient() {}

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("accuser"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/accuser.png"), GLOW = DarkTorchMod.id("textures/entity/gevurah/accuser_glow.png");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, AccuserModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.ACCUSER.get(), Prosecutor::new);
    }

    static final class ProsecutorState extends LivingEntityRenderState {
        int action, last, seals;
        float age, lastAge, walk, walkTime, struck, dying, contempt;
    }

    /** His movements, blended one into the next. */
    static final class Moves extends AccuserModel {
        /** Ticks: a blend; how long three of his movements run, past the end of what they show; and one stride's worth of his walk, for the ground he covers. */
        private static final float BLEND = 3, SWORN = 20, STAMP = 24, SWEEP = 24, STRIDE = 1.67f;
        /** When, into opening the scroll and into holding it, the iron leaves his hand, the scroll falls open, and it is rolled again. */
        private static final float PLANTED = 6, OPENED = 8, ROLLED = 19;
        private final ModelPart rolled, open, iron, planted, head;
        private final ModelPart[] seals = new ModelPart[Accuser.MOST_LINES];
        private final KeyframeAnimation enter, idle, walk, opening, line, hold, sworn, stamp, sweep, flinch, death;

        Moves(ModelPart root) {
            super(root);
            rolled = root.getChild("docket").getChild("rolled");
            open = root.getChild("docket").getChild("open");
            for (int k = 0; k < seals.length; k++) seals[k] = rolled.getChild("seal_" + (k + 1));
            iron = root.getChild("iron");
            planted = root.getChild("planted");
            head = root.getChild("mantle").getChild("head");
            enter = AccuserAnimations.ENTER.bake(root);
            idle = AccuserAnimations.IDLE.bake(root);
            walk = AccuserAnimations.MOVE.bake(root);
            opening = AccuserAnimations.OPEN.bake(root);
            line = AccuserAnimations.LINE.bake(root);
            hold = AccuserAnimations.HOLD.bake(root);
            sworn = AccuserAnimations.SWORN.bake(root);
            stamp = AccuserAnimations.STAMP.bake(root);
            sweep = AccuserAnimations.CONTEMPT.bake(root);
            flinch = AccuserAnimations.FLINCH.bake(root);
            death = AccuserAnimations.DEATH.bake(root);
        }

        /** How long what he did last is still to be seen after it is over. */
        private static float runs(int action) {
            return switch (action) {
                case Accuser.SWEARING -> SWORN;
                case Accuser.STAMPING -> STAMP;
                case Accuser.SWEEPING -> SWEEP - Accuser.SWING;
                default -> 0;
            };
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            resetPose();
            ProsecutorState s = (ProsecutorState) state;
            int now = s.action, last = s.last;
            float age = s.age, lastAge = s.lastAge + s.age;
            if (now == Accuser.ROLLED && lastAge < runs(last)) {
                now = last;
                age = lastAge;
            } else if (now == Accuser.ROLLED && runs(last) > 0) age = lastAge - runs(last);
            // The nod and the sweep after it are one movement.
            float in = Mth.clamp(s.dying / BLEND, 0, 1), k = now == last || last == Accuser.TIPPING && now == Accuser.SWEEPING ? 1 : Mth.clamp(age / BLEND, 0, 1);
            play(s, last, lastAge, (1 - k) * (1 - in));
            play(s, now, age, k * (1 - in));
            at(death, s.dying, in);
            boolean dying = s.dying > 0, reads = s.action == Accuser.READING;
            if (!dying) {
                if (s.struck > 0) at(flinch, s.struck, 1);
                head.yRot += Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD * 0.7f;
                head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7f;
                // Stand too near and his head goes slowly over to one side.
                head.zRot += s.contempt * 0.5f;
            }
            boolean opened = dying || reads || s.action == Accuser.OPENING && s.age >= OPENED || s.action == Accuser.HOLDING && s.age < ROLLED;
            open.visible = opened;
            rolled.visible = !opened;
            planted.visible = dying || reads || s.action == Accuser.OPENING && s.age >= PLANTED || s.action == Accuser.HOLDING;
            iron.visible = !planted.visible;
            for (int i = 0; i < seals.length; i++) seals[i].visible = i < s.seals;
        }

        private void play(ProsecutorState s, int action, float age, float weight) {
            switch (action) {
                case Accuser.ENTERING -> at(enter, age, weight);
                case Accuser.OPENING -> at(opening, age, weight);
                case Accuser.READING -> at(line, age, weight);
                case Accuser.HOLDING -> at(hold, age, weight);
                case Accuser.SWEARING -> at(sworn, age, weight);
                case Accuser.STAMPING -> at(stamp, age, weight);
                // The thrown brand, for now: the stamp's draw, the iron back over his shoulder, without the plunge (Art to make its own).
                case Accuser.THROWING -> at(stamp, Math.min(age, Accuser.THROW) * 12.4f / Accuser.THROW, weight);
                case Accuser.TIPPING -> at(sweep, age, weight);
                case Accuser.SWEEPING -> at(sweep, age + Accuser.SWING, weight);
                default -> {
                    at(idle, s.ageInTicks, weight * (1 - s.walk));
                    at(walk, s.walkTime, weight * s.walk);
                }
            }
        }

        private static void at(KeyframeAnimation a, float ticks, float weight) {
            if (weight > 0) a.apply((long) (ticks * 50), weight);
        }
    }

    static final class Prosecutor extends MobRenderer<Accuser, LivingEntityRenderState, AccuserModel> {
        Prosecutor(EntityRendererProvider.Context context) {
            super(context, new Moves(context.bakeLayer(LAYER)), 0.7f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (state.isInvisible) return;
                    collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
                }
            });
        }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new ProsecutorState(); }

        @Override
        public void extractRenderState(Accuser a, LivingEntityRenderState state, float partial) {
            super.extractRenderState(a, state, partial);
            ProsecutorState s = (ProsecutorState) state;
            s.action = a.action();
            s.last = a.lastAction();
            s.age = a.actionAge(partial);
            s.lastAge = a.lastActionAge();
            s.seals = a.seals();
            s.contempt = a.contempt(partial);
            s.walk = Mth.clamp(state.walkAnimationSpeed * 2, 0, 1);
            s.walkTime = state.walkAnimationPos * Moves.STRIDE;
            s.struck = a.hurtTime > 0 ? 10 - a.hurtTime + partial : 0;
            // He burns as his own movement has it, and doesn't stay red while he does.
            s.dying = state.deathTime;
            state.deathTime = 0;
            state.hasRedOverlay = a.hurtTime > 0;
        }

        // What he carries reaches a long way past what can be struck.
        @Override protected AABB getBoundingBoxForCulling(Accuser a, float partial) { return super.getBoundingBoxForCulling(a, partial).inflate(1.8); }
    }
}
