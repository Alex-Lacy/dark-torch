package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.LiftOphan;
import darktorch.client.LesserOphanModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** The Lift Ophan, lying flat. */
final class LiftOphanRenderer extends MobRenderer<LiftOphan, LiftOphanRenderer.State, LesserOphanModel> {
    static final class State extends LivingEntityRenderState {
        /** How long it has been holding somebody, in ticks, or -1. */
        float holding = -1;
    }

    LiftOphanRenderer(EntityRendererProvider.Context context, LesserOphanModel model) {
        super(context, model, 0);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LiftOphan e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        if (e.holding() && e.holdingSince < 0) e.holdingSince = e.tickCount;
        if (!e.holding()) e.holdingSince = -1;
        s.holding = e.holding() ? e.tickCount - e.holdingSince + partial : -1;
    }

    @Override
    protected void scale(State s, PoseStack pose) {
        pose.rotate(Axis.XP.rotationDegrees(90));
        pose.scale(8, 8, 8);
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return DarkTorchMod.id("textures/entity/chokmah/lesser_ophan.png");
    }
}
