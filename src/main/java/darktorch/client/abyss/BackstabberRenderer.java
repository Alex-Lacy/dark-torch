package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Backstabber;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * The Backstabber, fading in and out of sight a few pixels at a time: from its feet up, and its knife last, which is the first of it to come
 * back. An ordinary body, with a hood for a hat and a knife that's part of its arm. The skin is a first draft, for Astra to finish.
 */
final class BackstabberRenderer extends MobRenderer<Backstabber, BackstabberRenderer.State, BackstabberRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("backstabber"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chokmah/backstabber.png"), FADE = DarkTorchMod.id("textures/entity/chokmah/backstabber_fade.png");

    static final class State extends HumanoidRenderState {
        int act;
        float into, seen = 1;
    }

    static LayerDefinition body() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        root.getChild("right_arm").addOrReplaceChild("knife", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, -0.5f, -2, 1, 1, 4).texOffs(0, 38).addBox(-1, -1.5f, -3, 2, 3, 1)
                .texOffs(12, 32).addBox(-0.5f, -1, -11, 1, 2, 8), PartPose.offset(-1, 8.5f, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static final class Body extends HumanoidModel<State> {
        Body(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            float up = switch (s.act) {
                case Backstabber.RAISED -> ease(s.into / 6);
                case Backstabber.STABS -> 1;
                case Backstabber.AFTER -> 1 - ease(s.into / 12);
                default -> 0;
            };
            // Arm up, arm down.
            float down = s.act == Backstabber.STABS ? ease(s.into / 3) : s.act == Backstabber.AFTER ? 1 : 0;
            rightArm.xRot = Mth.lerp(up, rightArm.xRot, Mth.lerp(down, -2.1f, -0.5f));
            rightArm.zRot = Mth.lerp(up, rightArm.zRot, 0);
        }

        private static float ease(float t) {
            return (float) Mth.smoothstep(Mth.clamp(t, 0, 1));
        }
    }

    BackstabberRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER)), 0.5f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Backstabber e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.act = e.act();
        s.into = e.tickCount - e.since() + partial;
        s.seen = e.seen(partial);
    }

    @Override
    protected float getShadowRadius(State s) {
        return super.getShadowRadius(s) * s.seen;
    }

    @Override
    protected int getModelTint(State s) {
        return ARGB.white(s.seen);
    }

    @Override
    protected @Nullable RenderType getRenderType(State s, boolean visible, boolean through, boolean glows) {
        if (visible && s.seen < 1) return s.seen > 0.01f ? RenderTypes.entityCutoutDissolve(SKIN, FADE) : glows ? RenderTypes.outline(SKIN) : null;
        return super.getRenderType(s, visible, through, glows);
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return SKIN;
    }
}
