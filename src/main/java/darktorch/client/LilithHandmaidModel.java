// Written by tools/sculpt.py from tools/creatures/lilith.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** For three things the earth is disquieted. */
public class LilithHandmaidModel extends EntityModel<LivingEntityRenderState> {
    public LilithHandmaidModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(16, 50).addBox(-4.4F, -3F, -3F, 9F, 5F, 6F),
                PartPose.offset(0F, 14F, 1.5F));
        PartDefinition lap = body.addOrReplaceChild("lap",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-4.8F, -2.6F, -7.6F, 10F, 5F, 9F),
                PartPose.offset(0F, 0F, -1.5F));
        lap.addOrReplaceChild("fall",
                CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-4.6F, -1.4F, -1.6F, 9F, 10F, 5F)
                        .texOffs(56, 36).addBox(-5.4F, 3F, -2.2F, 11F, 7F, 6F),
                PartPose.offset(0F, -0.4F, -6.4F));
        body.addOrReplaceChild("train",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-5F, -1F, -0.6F, 10F, 17F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, 0.10472F, 0F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(28, 21).addBox(-3.8F, -9.6F, -2.6F, 8F, 10F, 5F)
                        .texOffs(90, 50).addBox(-5F, -9.8F, -2.8F, 10F, 4F, 6F)
                        .texOffs(52, 63).addBox(-4F, -1.4F, -2.9F, 8F, 1F, 6F),
                PartPose.offset(0F, -2.4F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(80, 63).addBox(-1.3F, -2.4F, -1.3F, 3F, 3F, 3F),
                PartPose.offset(0F, -9.4F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(90, 36).addBox(-3F, -7F, -3F, 6F, 7F, 6F)
                        .texOffs(54, 21).addBox(-3.4F, -7.4F, -2F, 7F, 9F, 6F),
                PartPose.offset(0F, -1.8F, 0F));
        PartDefinition veil = head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(80, 21).addBox(-3.9F, -0.9F, -3.9F, 8F, 7F, 8F),
                PartPose.offset(0F, -7F, 0F));
        veil.addOrReplaceChild("veil_front",
                CubeListBuilder.create()
                        .texOffs(38, 36).addBox(-3.9F, 0F, -0.7F, 8F, 13F, 1F)
                        .texOffs(32, 63).addBox(-4.6F, 7.4F, -1.1F, 9F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -0.4F, -3.9F, -0.087266F, 0F, 0F));
        veil.addOrReplaceChild("veil_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.4F, 0F, -4F, 1F, 13F, 8F),
                PartPose.offsetAndRotation(3.8F, 0F, 0F, 0F, 0F, -0.34907F));
        veil.addOrReplaceChild("veil_right",
                CubeListBuilder.create()
                        .texOffs(18, 0).addBox(-0.6F, 0F, -4F, 1F, 13F, 8F),
                PartPose.offsetAndRotation(-3.8F, 0F, 0F, 0F, 0F, 0.34907F));
        veil.addOrReplaceChild("veil_back",
                CubeListBuilder.create()
                        .texOffs(94, 0).addBox(-4.4F, 0F, -0.2F, 9F, 16F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 3.9F, 0.087266F, 0F, 0F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(46, 50).addBox(-5F, -9.6F, -5F, 10F, 10F, 1F)
                        .texOffs(68, 50).addBox(-5F, -9.6F, 4F, 10F, 10F, 1F)
                        .texOffs(58, 0).addBox(-5F, -9.6F, -4F, 1F, 10F, 8F)
                        .texOffs(76, 0).addBox(4F, -9.6F, -4F, 1F, 10F, 8F),
                PartPose.offsetAndRotation(0.4F, -4.6F, 0.2F, 0.12217F, 0F, -0.12217F));
        crown.addOrReplaceChild("gem",
                CubeListBuilder.create()
                        .texOffs(122, 50).addBox(-1F, -1.5F, -0.7F, 2F, 3F, 1F),
                PartPose.offset(0F, -1.5F, -5F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(112, 21).addBox(-1.8F, -1.4F, -1.8F, 4F, 9F, 4F),
                PartPose.offset(4.4F, -8.2F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F)
                        .texOffs(0, 63).addBox(-2.2F, 1F, -2.2F, 4F, 6F, 4F),
                PartPose.offset(0F, 7.6F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(92, 63).addBox(-1.2F, -0.6F, -0.7F, 2F, 3F, 1F),
                PartPose.offset(0F, 7.6F, 0F));
        handLeft.addOrReplaceChild("finger_left",
                CubeListBuilder.create()
                        .texOffs(98, 63).addBox(-0.4F, 0F, -0.4F, 1F, 3F, 1F),
                PartPose.offset(-0.8F, 2.1F, 0F));
        handLeft.addOrReplaceChild("fingers_left",
                CubeListBuilder.create()
                        .texOffs(102, 63).addBox(-0.85F, 0F, -0.4F, 2F, 3F, 1F),
                PartPose.offset(0.45F, 2.1F, 0F));
        handLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(124, 63).addBox(-0.4F, 0F, -0.4F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.1F, 0.4F, -0.3F, -0.34907F, 0F, 0.5236F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-1.8F, -1.4F, -1.8F, 4F, 9F, 4F),
                PartPose.offset(-4.4F, -8.2F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(114, 36).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F)
                        .texOffs(16, 63).addBox(-2.2F, 1F, -2.2F, 4F, 6F, 4F),
                PartPose.offset(0F, 7.6F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(108, 63).addBox(-1.2F, -0.6F, -0.7F, 2F, 3F, 1F),
                PartPose.offset(0F, 7.6F, 0F));
        handRight.addOrReplaceChild("finger_right",
                CubeListBuilder.create()
                        .texOffs(114, 63).addBox(-0.4F, 0F, -0.4F, 1F, 3F, 1F),
                PartPose.offset(0.8F, 2.1F, 0F));
        handRight.addOrReplaceChild("fingers_right",
                CubeListBuilder.create()
                        .texOffs(118, 63).addBox(-0.85F, 0F, -0.4F, 2F, 3F, 1F),
                PartPose.offset(-0.45F, 2.1F, 0F));
        handRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(0, 73).addBox(-0.4F, 0F, -0.4F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.1F, 0.4F, -0.3F, -0.34907F, 0F, -0.5236F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
