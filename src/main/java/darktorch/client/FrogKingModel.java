// Written by tools/sculpt.py from tools/creatures/frog_king.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A mossy hill with a mouth right across it. */
public class FrogKingModel extends EntityModel<LivingEntityRenderState> {
    public FrogKingModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-27F, -24F, -20F, 54F, 23F, 44F)
                        .texOffs(0, 67).addBox(-24F, -31F, -16F, 48F, 8F, 36F)
                        .texOffs(356, 0).addBox(-18F, -37F, -11F, 36F, 7F, 26F)
                        .texOffs(168, 67).addBox(-30F, -17F, -10F, 60F, 15F, 28F)
                        .texOffs(400, 111).addBox(-20F, -20F, 22F, 40F, 18F, 7F)
                        .texOffs(144, 169).addBox(-12F, -41F, -5F, 24F, 5F, 16F),
                PartPose.offset(0F, 0F, 6F));
        trunk.addOrReplaceChild("tuft",
                CubeListBuilder.create()
                        .texOffs(118, 192).addBox(-9F, -2F, -7F, 17F, 3F, 13F)
                        .texOffs(124, 223).addBox(3F, -4F, -3F, 6F, 3F, 6F)
                        .texOffs(504, 0).addBox(-1F, -9F, 0F, 1F, 6F, 1F)
                        .texOffs(504, 67).addBox(-5F, -7F, 3F, 1F, 5F, 1F)
                        .texOffs(508, 0).addBox(5F, -10F, -1F, 1F, 6F, 1F),
                PartPose.offset(0F, -41F, 2F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(344, 67).addBox(-28F, -10F, -20F, 56F, 10F, 24F)
                        .texOffs(0, 143).addBox(-24F, -15F, -14F, 48F, 6F, 20F)
                        .texOffs(270, 192).addBox(-23F, -8F, -25F, 46F, 8F, 6F)
                        .texOffs(348, 143).addBox(-26F, -1F, -19F, 52F, 1F, 22F),
                PartPose.offset(0F, -21F, -10F));
        PartDefinition jaw = body.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(140, 111).addBox(-27F, 0F, -19F, 54F, 6F, 24F)
                        .texOffs(60, 210).addBox(-22F, 0F, -24F, 44F, 5F, 6F)
                        .texOffs(0, 169).addBox(-25F, -0.5F, -18F, 50F, 1F, 22F),
                PartPose.offset(0F, -20F, -10F));
        jaw.addOrReplaceChild("throat",
                CubeListBuilder.create()
                        .texOffs(136, 143).addBox(-19F, -1F, -12F, 38F, 7F, 18F)
                        .texOffs(296, 111).addBox(-15F, 0F, -14F, 30F, 7F, 22F)
                        .texOffs(0, 192).addBox(-13F, 5F, -10F, 26F, 4F, 14F),
                PartPose.offset(0F, 5F, -6F));
        jaw.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(340, 169).addBox(-5F, -1F, -16F, 10F, 2F, 18F)
                        .texOffs(0, 223).addBox(-7F, -2F, -21F, 14F, 4F, 6F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(248, 143).addBox(-6F, -10F, -7F, 12F, 12F, 13F)
                        .texOffs(160, 210).addBox(-5F, -8F, -8F, 10F, 9F, 2F),
                PartPose.offset(17F, -12F, -8F));
        eyeLeft.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(184, 210).addBox(-6.5F, 0F, -7.5F, 13F, 2F, 9F),
                PartPose.offset(0F, -9F, -1F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-7F, -10F, -13F, 14F, 19F, 26F)
                        .texOffs(224, 169).addBox(-6F, -13F, -8F, 12F, 4F, 17F),
                PartPose.offsetAndRotation(25F, -11F, 12F, 0F, -0.27925F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(0, 111).addBox(-5F, -4F, -23F, 10F, 7F, 25F),
                PartPose.offset(4F, 8F, 9F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(178, 192).addBox(-6F, -1F, -12F, 4F, 2F, 13F)
                        .texOffs(464, 169).addBox(-1F, -1F, -14F, 4F, 2F, 15F)
                        .texOffs(374, 192).addBox(4F, -1F, -11F, 4F, 2F, 12F)
                        .texOffs(40, 223).addBox(-5F, -0.5F, -9F, 12F, 1F, 9F),
                PartPose.offset(1F, 2F, -21F));
        PartDefinition armLeft = body.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(396, 169).addBox(-4F, -3F, -5F, 8F, 11F, 9F),
                PartPose.offsetAndRotation(22F, -16F, -13F, -0.24435F, 0F, -0.24435F));
        armLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(480, 0).addBox(-3F, -1F, -4F, 6F, 9F, 6F)
                        .texOffs(228, 210).addBox(-6F, 7F, -9F, 3F, 2F, 9F)
                        .texOffs(438, 192).addBox(-1.5F, 7F, -11F, 3F, 2F, 11F)
                        .texOffs(252, 210).addBox(3F, 7F, -9F, 3F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 7F, -1F, 0.24435F, 0F, 0.24435F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(298, 143).addBox(-6F, -10F, -7F, 12F, 12F, 13F)
                        .texOffs(276, 210).addBox(-5F, -8F, -8F, 10F, 9F, 2F),
                PartPose.offset(-17F, -12F, -8F));
        eyeRight.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(300, 210).addBox(-6.5F, 0F, -7.5F, 13F, 2F, 9F),
                PartPose.offset(0F, -9F, -1F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(276, 0).addBox(-7F, -10F, -13F, 14F, 19F, 26F)
                        .texOffs(282, 169).addBox(-6F, -13F, -8F, 12F, 4F, 17F),
                PartPose.offsetAndRotation(-25F, -11F, 12F, 0F, 0.27925F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(70, 111).addBox(-5F, -4F, -23F, 10F, 7F, 25F),
                PartPose.offset(-4F, 8F, 9F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(212, 192).addBox(-6F, -1F, -12F, 4F, 2F, 13F)
                        .texOffs(80, 192).addBox(-1F, -1F, -14F, 4F, 2F, 15F)
                        .texOffs(406, 192).addBox(4F, -1F, -11F, 4F, 2F, 12F)
                        .texOffs(82, 223).addBox(-5F, -0.5F, -9F, 12F, 1F, 9F),
                PartPose.offset(-1F, 2F, -21F));
        PartDefinition armRight = body.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(430, 169).addBox(-4F, -3F, -5F, 8F, 11F, 9F),
                PartPose.offsetAndRotation(-22F, -16F, -13F, -0.24435F, 0F, 0.24435F));
        armRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(246, 192).addBox(-3F, -1F, -4F, 6F, 9F, 6F)
                        .texOffs(344, 210).addBox(-6F, 7F, -9F, 3F, 2F, 9F)
                        .texOffs(466, 192).addBox(-1.5F, 7F, -11F, 3F, 2F, 11F)
                        .texOffs(368, 210).addBox(3F, 7F, -9F, 3F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 7F, -1F, 0.24435F, 0F, -0.24435F));
        head.addOrReplaceChild("wart_0",
                CubeListBuilder.create()
                        .texOffs(392, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(494, 111).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-11.0322F, -14F, 0.925292F, -0.11082F, 0F, -0.17336F));
        head.addOrReplaceChild("wart_1",
                CubeListBuilder.create()
                        .texOffs(412, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(496, 143).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-13.9233F, -14F, -3.16377F, -0.018815F, 0F, -0.21879F));
        head.addOrReplaceChild("wart_2",
                CubeListBuilder.create()
                        .texOffs(432, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(494, 192).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-12.5831F, -14F, -7.50697F, 0.078907F, 0F, -0.19773F));
        head.addOrReplaceChild("wart_3",
                CubeListBuilder.create()
                        .texOffs(0, 210).addBox(-2.5F, -7F, -2.5F, 5F, 8F, 5F)
                        .texOffs(148, 223).addBox(-1.5F, -9F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-7.41887F, -14F, -10.7844F, 0.15265F, 0F, -0.11658F));
        head.addOrReplaceChild("wart_4",
                CubeListBuilder.create()
                        .texOffs(20, 210).addBox(-2.5F, -7F, -2.5F, 5F, 8F, 5F)
                        .texOffs(160, 223).addBox(-1.5F, -9F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -14F, -12F, 0.18F, 0F, 0F));
        head.addOrReplaceChild("wart_5",
                CubeListBuilder.create()
                        .texOffs(40, 210).addBox(-2.5F, -7F, -2.5F, 5F, 8F, 5F)
                        .texOffs(172, 223).addBox(-1.5F, -9F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(7.41887F, -14F, -10.7844F, 0.15265F, 0F, 0.11658F));
        head.addOrReplaceChild("wart_6",
                CubeListBuilder.create()
                        .texOffs(452, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(184, 223).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(12.5831F, -14F, -7.50697F, 0.078907F, 0F, 0.19773F));
        head.addOrReplaceChild("wart_7",
                CubeListBuilder.create()
                        .texOffs(472, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(196, 223).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(13.9233F, -14F, -3.16377F, -0.018815F, 0F, 0.21879F));
        head.addOrReplaceChild("wart_8",
                CubeListBuilder.create()
                        .texOffs(492, 210).addBox(-2.5F, -5F, -2.5F, 5F, 6F, 5F)
                        .texOffs(208, 223).addBox(-1.5F, -7F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(11.0322F, -14F, 0.925292F, -0.11082F, 0F, 0.17336F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
