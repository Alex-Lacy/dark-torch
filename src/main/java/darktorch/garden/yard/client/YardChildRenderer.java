package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.YardChildAnimations;
import darktorch.client.YardChildModel;
import darktorch.garden.yard.Hops;
import darktorch.garden.yard.YardChild;
import java.util.function.Function;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** A {@link YardChild}: in her block or out of it, with what she wears, going from each movement into the next. */
final class YardChildRenderer extends MobRenderer<YardChild, YardChildRenderer.State, YardChildRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_yard_child"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/child.png");
    /** Ticks to go from one movement into another. */
    private static final float BLENDS = 3;

    static final class State extends LivingEntityRenderState {
        int act, was, head;
        /** Ticks into each, and how long her hop is. */
        float into, wasInto, hop, lean;
        boolean freed;
    }

    YardChildRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER)), 0.3f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return SKIN;
    }

    @Override
    public void extractRenderState(YardChild c, State s, float partial) {
        super.extractRenderState(c, s, partial);
        s.act = c.act();
        s.was = c.was();
        // Where she's drawn is a tick behind where she is, and so is what she's doing.
        s.into = Math.max(0, s.ageInTicks - c.since() - 1);
        s.wasInto = Math.max(0, s.ageInTicks - c.wasSince() - 1);
        s.hop = c.hopTicks();
        s.lean = c.lean(partial);
        s.freed = c.freed();
        s.head = c.head();
        s.bodyRot = Mth.rotLerp(partial, c.yRotO, c.getYRot());
    }

    /** Down a slide she's tipped to lie along it. Her box is held up by its back edge there, so she's let down onto it. */
    @Override
    protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
        if (s.lean > 0) pose.translate(0, -Math.tan(s.lean) * Hops.WIDE / 2, 0);
        super.setupRotations(s, pose, bodyRot, scale);
        if (s.lean > 0) pose.rotate(Axis.XP.rotation(-s.lean));
    }

    static final class Body extends YardChildModel {
        private final KeyframeAnimation[] does;
        private final ModelPart block, left, right, horns;

        Body(ModelPart root) {
            super(root);
            // In the order of the numbers in YardChild.
            does = new KeyframeAnimation[] {YardChildAnimations.IDLE.bake(root), YardChildAnimations.HOP.bake(root), YardChildAnimations.SLIDE.bake(root), YardChildAnimations.FREE.bake(root),
                    YardChildAnimations.BUTT.bake(root), YardChildAnimations.TUMBLE.bake(root), YardChildAnimations.GLAD.bake(root), YardChildAnimations.LOOK.bake(root), YardChildAnimations.SIT.bake(root)};
            Function<String, ModelPart> parts = root.createPartLookup();
            block = parts.apply("block");
            left = parts.apply("leg_left");
            right = parts.apply("leg_right");
            horns = parts.apply("horns");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            block.visible = !s.freed;
            left.visible = right.visible = s.freed;
            horns.visible = s.head == YardChild.HORNS;
            float now = Math.min(1, s.into / BLENDS);
            if (now < 1) does(s.was, s.wasInto, s.hop, 1 - now);
            does(s.act, s.into, s.hop, now);
        }

        private void does(int act, float into, float hop, float much) {
            if (much <= 0 || act < 0 || act >= does.length) return;
            // A hop's movement is stretched over however long the hop is.
            float ticks = act == YardChild.HOP ? Math.min(1, into / hop) * YardChildAnimations.HOP.lengthInSeconds() * 20 : into;
            does[act].apply((long) (ticks * 50), much);
        }
    }
}
