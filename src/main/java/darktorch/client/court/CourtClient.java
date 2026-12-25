package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.SeraphAnimations;
import darktorch.client.SeraphModel;
import darktorch.court.Court;
import darktorch.court.Seraph;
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

/** How the court's creatures look: the Seraph's model and movements, and its coal. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class CourtClient {
    private CourtClient() {}

    static final ModelLayerLocation SERAPH = new ModelLayerLocation(DarkTorchMod.id("seraph"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SERAPH, SeraphModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.SERAPH.get(), Draw::new);
        event.registerEntityRenderer(Court.COAL.get(), CoalClient.Draw::new);
    }

    static final class State extends LivingEntityRenderState {
        int move, last;
        float age, lastAge, dying;
        boolean bare;
    }

    /** Its movements, blended one into the next. The bare face plays on top of whatever else it does. */
    static final class Moves extends SeraphModel {
        /** Ticks: a blend; how long COAL goes on closing after the throw; when it starts to go out as it dies, and is out. */
        private static final float BLEND = 3, COAL_AFTER = 16, OUT_FROM = 30, OUT_BY = 46;
        private final ModelPart tongs, coal;
        private final KeyframeAnimation circle, line, dive, snap, stunned, climb, coaling, unveil, bare, death;

        Moves(ModelPart root) {
            super(root);
            tongs = root.getChild("vessel").getChild("tongs");
            coal = tongs.getChild("coal");
            circle = SeraphAnimations.CIRCLE.bake(root);
            line = SeraphAnimations.LINE.bake(root);
            dive = SeraphAnimations.DIVE.bake(root);
            snap = SeraphAnimations.SNAP.bake(root);
            stunned = SeraphAnimations.STUNNED.bake(root);
            climb = SeraphAnimations.CLIMB.bake(root);
            coaling = SeraphAnimations.COAL.bake(root);
            unveil = SeraphAnimations.UNVEIL.bake(root);
            bare = SeraphAnimations.BARE.bake(root);
            death = SeraphAnimations.DEATH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            resetPose();
            State s = (State) state;
            int now = s.move, last = s.last;
            float age = s.age, lastAge = s.lastAge + s.age;
            // Laying the coal is the coal's pose held, the coal still in the tongs, until it is set down.
            if (now == Seraph.LAYING) {
                now = Seraph.COAL;
                age = Math.min(age, Seraph.COAL_WARN - 1);
            }
            if (last == Seraph.LAYING) last = Seraph.COAL;
            // The throw is over in the fight before its wings have closed again.
            if (now == Seraph.CIRCLE && last == Seraph.COAL) {
                if (age < COAL_AFTER) {
                    now = Seraph.COAL;
                    age = lastAge;
                } else age -= COAL_AFTER;
            }
            tongs.visible = now == Seraph.COAL && s.dying <= 0;
            coal.visible = age < Seraph.COAL_WARN;
            float in = s.dying > 0 ? Mth.clamp(s.dying / BLEND, 0, 1) : 0, k = Mth.clamp(age / BLEND, 0, 1);
            if (now == last) k = 1;
            play(s, last, lastAge, (1 - k) * (1 - in));
            play(s, now, age, k * (1 - in));
            at(death, s.dying, in);
        }

        private void play(State s, int move, float age, float weight) {
            switch (move) {
                case Seraph.LINE -> at(line, age, weight);
                case Seraph.DIVE -> at(dive, age, weight);
                case Seraph.SNAP -> at(snap, age, weight);
                case Seraph.STUNNED -> at(stunned, age, weight);
                case Seraph.CLIMB -> at(climb, age, weight);
                case Seraph.COAL -> at(coaling, age, weight);
                case Seraph.UNVEILING -> at(unveil, age, weight);
                default -> at(circle, s.ageInTicks, weight);
            }
            // Struck down, it covers its face again.
            if (s.bare && move != Seraph.STUNNED && move != Seraph.UNVEILING) at(bare, s.ageInTicks, weight);
        }

        private static void at(KeyframeAnimation a, float ticks, float weight) {
            if (weight > 0) a.apply((long) (ticks * 50), weight);
        }

        /** How far it has gone out, from 0 to 1. */
        static float out(LivingEntityRenderState state) { return Mth.clamp((((State) state).dying - OUT_FROM) / (OUT_BY - OUT_FROM), 0, 1); }
    }

    static final class Draw extends MobRenderer<Seraph, LivingEntityRenderState, SeraphModel> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/seraph.png");
        private static final Identifier GLOW = DarkTorchMod.id("textures/entity/gevurah/seraph_glow.png");
        private static final Identifier ASH = DarkTorchMod.id("textures/entity/gevurah/seraph_ash.png");

        Draw(EntityRendererProvider.Context context) {
            super(context, new Moves(context.bakeLayer(SERAPH)), 0.6f);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void submit(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
                    if (state.isInvisible) return;
                    float out = Moves.out(state);
                    if (out > 0) collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucent(ASH), light, OverlayTexture.NO_OVERLAY, faded(out), null, state.outlineColor);
                    if (out < 1) collector.order(2).submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(GLOW), light, OverlayTexture.NO_OVERLAY, faded(1 - out), null, state.outlineColor);
                }
            });
        }

        private static int faded(float a) { return (int) (a * 255) << 24 | 0xFFFFFF; }

        @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return Moves.out(state) >= 1 ? ASH : SKIN; }
        @Override public LivingEntityRenderState createRenderState() { return new State(); }

        @Override
        public void extractRenderState(Seraph seraph, LivingEntityRenderState state, float partial) {
            super.extractRenderState(seraph, state, partial);
            State s = (State) state;
            s.move = seraph.move();
            s.last = seraph.lastMove();
            s.age = seraph.moveAge(partial);
            s.lastAge = seraph.lastMoveAge();
            s.bare = seraph.bare();
            // It dies upright, in its own time, and doesn't stay red while it does.
            s.dying = state.deathTime;
            state.deathTime = 0;
            state.hasRedOverlay = seraph.hurtTime > 0;
        }

        /** It burns: always full bright, until it has gone out. */
        @Override protected int getBlockLightLevel(Seraph seraph, net.minecraft.core.BlockPos pos) { return seraph.deathTime < Moves.OUT_BY ? 15 : super.getBlockLightLevel(seraph, pos); }
        @Override protected AABB getBoundingBoxForCulling(Seraph seraph, float partial) { return super.getBoundingBoxForCulling(seraph, partial).inflate(2); }
    }
}
