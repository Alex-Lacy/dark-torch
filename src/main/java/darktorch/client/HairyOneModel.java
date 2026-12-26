// Written by tools/sculpt.py from tools/creatures/malkuth_beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The satyr shall cry to his fellow. */
public class HairyOneModel extends EntityModel<LivingEntityRenderState> {
    public HairyOneModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-4F, -4F, -3F, 8F, 7F, 6F)
                        .texOffs(74, 0).addBox(-4.6F, 0F, -3.6F, 9F, 8F, 8F),
                PartPose.offset(0F, 4F, 1F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.6F, -11F, -3.6F, 9F, 12F, 8F)
                        .texOffs(60, 20).addBox(-5.2F, -13F, -3F, 10F, 6F, 8F)
                        .texOffs(34, 0).addBox(-5.4F, -9F, -4F, 11F, 9F, 9F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.80285F, 0F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(104, 36).addBox(-2.6F, -5F, -2.6F, 5F, 7F, 5F)
                        .texOffs(96, 20).addBox(-3.2F, -4F, -1F, 6F, 9F, 5F),
                PartPose.offsetAndRotation(0F, -11.4F, -1F, 0.069813F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(88, 50).addBox(-2.8F, -4.4F, -3.6F, 6F, 5F, 6F)
                        .texOffs(0, 63).addBox(-2F, -3F, -8F, 4F, 4F, 5F)
                        .texOffs(118, 63).addBox(-1.6F, -2.6F, -9.4F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -4.4F, -0.6F, -0.59341F, 0F, 0F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(58, 72).addBox(-0.6F, -0.7F, -1F, 1F, 1F, 2F),
                PartPose.offset(2.5F, -2.8F, -3F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(64, 72).addBox(-0.6F, -0.7F, -1F, 1F, 1F, 2F),
                PartPose.offset(-2.5F, -2.8F, -3F));
        neck.addOrReplaceChild("maw",
                CubeListBuilder.create()
                        .texOffs(112, 50).addBox(-2.3F, -3.6F, -0.4F, 5F, 7F, 1F),
                PartPose.offset(0F, -0.6F, -2.9F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(18, 63).addBox(-1.6F, 0F, -6F, 3F, 2F, 6F)
                        .texOffs(52, 63).addBox(-1.2F, 1.4F, -5.6F, 2F, 5F, 2F),
                PartPose.offset(0F, 1F, -2.4F));
        PartDefinition hornLeft = head.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(60, 63).addBox(-0.9F, -3.4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, -4F, -1F, -0.45379F, 0F, 0.38397F));
        PartDefinition hornBLeft = hornLeft.addOrReplaceChild("horn_b_left",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.8F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0.4F, -0.69813F, 0F, 0.20944F));
        hornBLeft.addOrReplaceChild("horn_c_left",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-0.5F, -4F, -0.6F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.62832F, 0F, 0.34907F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(70, 72).addBox(-0.4F, -0.8F, -0.8F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(2.6F, -2.6F, 1F, 0F, -0.27925F, 0.38397F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-1.8F, -1.6F, -2F, 4F, 12F, 4F)
                        .texOffs(0, 36).addBox(-2.2F, 1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(5F, -9.4F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(18, 36).addBox(-1.4F, -1F, -1.5F, 3F, 11F, 3F)
                        .texOffs(28, 50).addBox(-1.8F, 0F, -1.9F, 4F, 8F, 4F),
                PartPose.offset(0F, 9.6F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(76, 63).addBox(-1.4F, -0.4F, -1.8F, 3F, 3F, 3F)
                        .texOffs(26, 72).addBox(-1.5F, 1.4F, -4F, 1F, 2F, 3F)
                        .texOffs(34, 72).addBox(0.3F, 1.4F, -4F, 1F, 2F, 3F),
                PartPose.offset(0F, 9.8F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-2.4F, -1.4F, -2.8F, 5F, 10F, 6F)
                        .texOffs(30, 36).addBox(-2.7F, 1F, -3.1F, 5F, 8F, 6F),
                PartPose.offset(2.6F, 2F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(44, 50).addBox(-1.6F, -1F, -1.8F, 3F, 8F, 4F),
                PartPose.offset(0F, 7.6F, 0F));
        shinLeft.addOrReplaceChild("cannon_left",
                CubeListBuilder.create()
                        .texOffs(118, 20).addBox(-1.1F, -0.8F, -1.1F, 2F, 6F, 2F)
                        .texOffs(88, 63).addBox(-1.4F, 4.8F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition hornRight = head.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(102, 63).addBox(-0.9F, -3.4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, -4F, -1F, -0.45379F, 0F, -0.38397F));
        PartDefinition hornBRight = hornRight.addOrReplaceChild("horn_b_right",
                CubeListBuilder.create()
                        .texOffs(110, 63).addBox(-0.8F, -4F, -0.9F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0.4F, -0.69813F, 0F, -0.20944F));
        hornBRight.addOrReplaceChild("horn_c_right",
                CubeListBuilder.create()
                        .texOffs(124, 36).addBox(-0.5F, -4F, -0.6F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.62832F, 0F, -0.34907F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(80, 72).addBox(-4F, -0.8F, -0.8F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(-2.6F, -2.6F, 1F, 0F, 0.27925F, -0.38397F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(22, 20).addBox(-1.8F, -1.6F, -2F, 4F, 12F, 4F)
                        .texOffs(52, 36).addBox(-2.2F, 1F, -2.4F, 4F, 9F, 5F),
                PartPose.offset(-5F, -9.4F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(70, 36).addBox(-1.4F, -1F, -1.5F, 3F, 11F, 3F)
                        .texOffs(58, 50).addBox(-1.8F, 0F, -1.9F, 4F, 8F, 4F),
                PartPose.offset(0F, 9.6F, 0F));
        foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-1.4F, -0.4F, -1.8F, 3F, 3F, 3F)
                        .texOffs(42, 72).addBox(-1.5F, 1.4F, -4F, 1F, 2F, 3F)
                        .texOffs(50, 72).addBox(0.3F, 1.4F, -4F, 1F, 2F, 3F),
                PartPose.offset(0F, 9.8F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(38, 20).addBox(-2.4F, -1.4F, -2.8F, 5F, 10F, 6F)
                        .texOffs(82, 36).addBox(-2.7F, 1F, -3.1F, 5F, 8F, 6F),
                PartPose.offset(-2.6F, 2F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(74, 50).addBox(-1.6F, -1F, -1.8F, 3F, 8F, 4F),
                PartPose.offset(0F, 7.6F, 0F));
        shinRight.addOrReplaceChild("cannon_right",
                CubeListBuilder.create()
                        .texOffs(36, 63).addBox(-1.1F, -0.8F, -1.1F, 2F, 6F, 2F)
                        .texOffs(12, 72).addBox(-1.4F, 4.8F, -2F, 3F, 2F, 4F),
                PartPose.offset(0F, 7F, 0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(44, 63).addBox(-1F, 0F, -0.4F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -2F, 3F, 0.62832F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
