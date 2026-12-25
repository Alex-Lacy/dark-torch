package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.abyss.CityPlan.Arms;
import darktorch.abyss.mob.Malach;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What the other stone angels hold in place of the sword: a tower shield, a spear, a bow, a trumpet or a censer, put into the finished model's hands. */
final class MalachArms extends RenderLayer<TiferetRenderers.MalachState, TiferetRenderers.MalachBody> {
    private static final Identifier TEXTURE = DarkTorchMod.id("textures/entity/tiferet/malach_arms.png");

    private final ModelPart root;

    MalachArms(RenderLayerParent<TiferetRenderers.MalachState, TiferetRenderers.MalachBody> parent, ModelPart root) {
        super(parent);
        this.root = root;
    }

    /** Everything that's held along its length runs up and down, with the hand at 0. */
    static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(0, 0).addBox(-9, -20, -6, 18, 44, 2), PartPose.ZERO);
        root.addOrReplaceChild("spear", CubeListBuilder.create().texOffs(42, 0).addBox(-1, -48, -1, 2, 78, 2).texOffs(52, 0).addBox(-3, -62, -1, 6, 14, 2), PartPose.ZERO);
        root.addOrReplaceChild("trumpet", CubeListBuilder.create().texOffs(70, 0).addBox(-1, -38, -1, 2, 44, 2).texOffs(80, 0).addBox(-4, -45, -4, 8, 7, 8), PartPose.ZERO);
        PartDefinition bow = root.addOrReplaceChild("bow", CubeListBuilder.create().texOffs(70, 48).addBox(-1, -9, -1, 2, 18, 2).texOffs(88, 48).addBox(-0.5f, -23, 7.5f, 1, 46, 1), PartPose.ZERO);
        bow.addOrReplaceChild("up", CubeListBuilder.create().texOffs(80, 48).addBox(-0.5f, -16, -1, 1, 17, 2), PartPose.offsetAndRotation(0, -8, 0, -0.5f, 0, 0));
        bow.addOrReplaceChild("down", CubeListBuilder.create().texOffs(80, 48).addBox(-0.5f, -1, -1, 1, 17, 2), PartPose.offsetAndRotation(0, 8, 0, 0.5f, 0, 0));
        root.addOrReplaceChild("censer", CubeListBuilder.create().texOffs(94, 20).addBox(-0.5f, 0, -0.5f, 1, 16, 1).texOffs(94, 48).addBox(-3.5f, 16, -3.5f, 7, 7, 7), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, TiferetRenderers.MalachState state, float yRot, float xRot) {
        if (state.arms == Arms.SWORD) return;
        boolean left = state.arms == Arms.SHIELD || state.arms == Arms.BOW, up = state.does == Malach.State.STONE || state.does == Malach.State.STIRRING || state.does == Malach.State.KNEEL;
        String side = left ? "left_" : "right_";
        pose.pushPose();
        Matrix4f before = new Matrix4f(pose.last().pose());
        ModelPart at = getParentModel().root();
        for (String part : new String[] {"malach", "body", side + "arm", side + "elbow", side + "hand"}) {
            at = at.getChild(part);
            at.translateAndRotate(pose);
        }
        if (state.arms == Arms.SHIELD || state.arms == Arms.CENSER || state.arms == Arms.SPEAR && up) {
            // These hang or stand upright however the hand is turned.
            Vector3f hand = before.invert(new Matrix4f()).mul(pose.last().pose()).getTranslation(new Vector3f());
            pose.popPose();
            pose.pushPose();
            pose.translate(hand.x, hand.y, hand.z);
        } else if (state.arms == Arms.SPEAR) pose.mulPose(new Matrix4f().rotationX((float) Math.PI / 2));
        else if (state.arms == Arms.TRUMPET) pose.mulPose(new Matrix4f().rotationX(state.blow > 0 ? (float) Math.PI / 2 : (float) -Math.PI / 2));
        else pose.mulPose(new Matrix4f().rotationX((float) Math.PI / 2));
        String name = state.arms.name().toLowerCase(java.util.Locale.ROOT);
        collector.submitModelPart(root.getChild(name), pose, RenderTypes.entityCutout(TEXTURE), light, LivingEntityRenderer.getOverlayCoords(state, 0), null, -1, state.outlineColor);
        pose.popPose();
    }
}
