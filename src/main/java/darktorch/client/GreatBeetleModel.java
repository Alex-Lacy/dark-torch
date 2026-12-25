// Written by tools/sculpt.py from tools/creatures/great_beetle.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A dung beetle nine blocks long, with one star on its back. */
public class GreatBeetleModel extends EntityModel<LivingEntityRenderState> {
    public GreatBeetleModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 45).addBox(-13F, -1F, -4F, 26F, 9F, 34F)
                        .texOffs(90, 88).addBox(-10F, 6F, -2F, 20F, 4F, 28F),
                PartPose.offset(0F, 8F, 0F));
        body.addOrReplaceChild("case_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -5F, 0F, 16F, 9F, 36F)
                        .texOffs(120, 45).addBox(0F, -9F, 2F, 13F, 4F, 32F)
                        .texOffs(186, 88).addBox(0F, -11F, 5F, 9F, 2F, 24F)
                        .texOffs(208, 0).addBox(2F, -4F, 34F, 12F, 8F, 4F),
                PartPose.offset(0F, -1F, -4F));
        body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 124).addBox(0F, 0F, 0F, 14F, 0F, 32F),
                PartPose.offset(3F, -3F, 0F));
        body.addOrReplaceChild("case_right",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-16F, -5F, 0F, 16F, 9F, 36F)
                        .texOffs(0, 88).addBox(-13F, -9F, 2F, 13F, 4F, 32F)
                        .texOffs(184, 124).addBox(-9F, -11F, 5F, 9F, 2F, 24F)
                        .texOffs(210, 45).addBox(-14F, -4F, 34F, 12F, 8F, 4F),
                PartPose.offset(0F, -1F, -4F));
        body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(92, 124).addBox(-14F, 0F, 0F, 14F, 0F, 32F),
                PartPose.offset(-3F, -3F, 0F));
        PartDefinition collar = body.addOrReplaceChild("collar",
                CubeListBuilder.create()
                        .texOffs(0, 156).addBox(-15F, -6F, -14F, 30F, 13F, 14F)
                        .texOffs(138, 156).addBox(-12F, -9F, -12F, 24F, 3F, 12F)
                        .texOffs(88, 198).addBox(-8F, -11F, -9F, 16F, 2F, 8F)
                        .texOffs(68, 183).addBox(-11F, -4F, -17F, 22F, 9F, 3F),
                PartPose.offset(0F, 1F, -4F));
        PartDefinition head = collar.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(88, 156).addBox(-8F, -4F, -8F, 16F, 8F, 9F)
                        .texOffs(108, 210).addBox(-5F, -6F, -6F, 10F, 2F, 6F),
                PartPose.offset(0F, 2F, -16F));
        PartDefinition shovel = head.addOrReplaceChild("shovel",
                CubeListBuilder.create()
                        .texOffs(0, 183).addBox(-11F, -1F, -12F, 22F, 3F, 12F)
                        .texOffs(118, 219).addBox(-8F, 0F, -15F, 16F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 1F, -6F, 0.20944F, 0F, 0F));
        shovel.addOrReplaceChild("tooth_0",
                CubeListBuilder.create()
                        .texOffs(230, 210).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(-10F, 0.5F, -12F, 0F, 0.38397F, 0F));
        shovel.addOrReplaceChild("tooth_1",
                CubeListBuilder.create()
                        .texOffs(0, 219).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(-6F, 0.5F, -15F, 0F, 0.13963F, 0F));
        shovel.addOrReplaceChild("tooth_2",
                CubeListBuilder.create()
                        .texOffs(14, 219).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(-2F, 0.5F, -15F, 0F, 0.034907F, 0F));
        shovel.addOrReplaceChild("tooth_3",
                CubeListBuilder.create()
                        .texOffs(28, 219).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(2F, 0.5F, -15F, 0F, -0.034907F, 0F));
        shovel.addOrReplaceChild("tooth_4",
                CubeListBuilder.create()
                        .texOffs(42, 219).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(6F, 0.5F, -15F, 0F, -0.13963F, 0F));
        shovel.addOrReplaceChild("tooth_5",
                CubeListBuilder.create()
                        .texOffs(56, 219).addBox(-1.5F, -0.5F, -4F, 3F, 2F, 4F),
                PartPose.offsetAndRotation(10F, 0.5F, -12F, 0F, -0.38397F, 0F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(240, 0).addBox(-1F, -1.5F, -1.5F, 2F, 3F, 4F),
                PartPose.offset(8F, -1F, -5F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(242, 45).addBox(-1F, -1.5F, -1.5F, 2F, 3F, 4F),
                PartPose.offset(-8F, -1F, -5F));
        head.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(168, 225).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F)
                        .texOffs(248, 156).addBox(6F, -1.5F, -1.5F, 3F, 3F, 1F)
                        .texOffs(20, 225).addBox(6F, -1.5F, 0F, 3F, 3F, 1F)
                        .texOffs(28, 225).addBox(6F, -1.5F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(6F, 1F, -8F, 0F, 0.61087F, -0.17453F));
        head.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(182, 225).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F)
                        .texOffs(36, 225).addBox(-9F, -1.5F, -1.5F, 3F, 3F, 1F)
                        .texOffs(44, 225).addBox(-9F, -1.5F, 0F, 3F, 3F, 1F)
                        .texOffs(52, 225).addBox(-9F, -1.5F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(-6F, 1F, -8F, 0F, -0.61087F, 0.17453F));
        PartDefinition frontLegLeft = body.addOrReplaceChild("front_leg_left",
                CubeListBuilder.create()
                        .texOffs(210, 156).addBox(0F, -3F, -3F, 13F, 6F, 6F)
                        .texOffs(232, 183).addBox(10F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(11F, 5F, -14F, 0F, 0.59341F, -0.41888F));
        PartDefinition frontLegRight = body.addOrReplaceChild("front_leg_right",
                CubeListBuilder.create()
                        .texOffs(118, 183).addBox(-13F, -3F, -3F, 13F, 6F, 6F)
                        .texOffs(140, 210).addBox(-15F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(-11F, 5F, -14F, 0F, -0.59341F, 0.41888F));
        PartDefinition frontShinLeft = frontLegLeft.addOrReplaceChild("front_shin_left",
                CubeListBuilder.create()
                        .texOffs(136, 198).addBox(0F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(156, 219).addBox(3F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(166, 219).addBox(7F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(244, 198).addBox(11F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(196, 225).addBox(2F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(13F, 0F, 0F, 0F, 0F, 1.4312F));
        PartDefinition frontShinRight = frontLegRight.addOrReplaceChild("front_shin_right",
                CubeListBuilder.create()
                        .texOffs(172, 198).addBox(-14F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(176, 219).addBox(-6F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(186, 219).addBox(-10F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(244, 210).addBox(-15F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(216, 225).addBox(-11F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(-13F, 0F, 0F, 0F, 0F, -1.4312F));
        frontShinLeft.addOrReplaceChild("front_foot_left",
                CubeListBuilder.create()
                        .texOffs(60, 225).addBox(0F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(250, 124).addBox(6F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(250, 183).addBox(6F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(13.5F, 0F, 0F, 0F, 0F, -0.38397F));
        frontShinRight.addOrReplaceChild("front_foot_right",
                CubeListBuilder.create()
                        .texOffs(78, 225).addBox(-7F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(236, 225).addBox(-8F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(242, 225).addBox(-8F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-13.5F, 0F, 0F, 0F, 0F, 0.38397F));
        PartDefinition middleLegLeft = body.addOrReplaceChild("middle_leg_left",
                CubeListBuilder.create()
                        .texOffs(156, 183).addBox(0F, -3F, -3F, 13F, 6F, 6F)
                        .texOffs(158, 210).addBox(10F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(11F, 5F, 6F, 0F, -0.13963F, -0.41888F));
        PartDefinition middleLegRight = body.addOrReplaceChild("middle_leg_right",
                CubeListBuilder.create()
                        .texOffs(194, 183).addBox(-13F, -3F, -3F, 13F, 6F, 6F)
                        .texOffs(176, 210).addBox(-15F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(-11F, 5F, 6F, 0F, 0.13963F, 0.41888F));
        PartDefinition middleShinLeft = middleLegLeft.addOrReplaceChild("middle_shin_left",
                CubeListBuilder.create()
                        .texOffs(208, 198).addBox(0F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(196, 219).addBox(3F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(206, 219).addBox(7F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(70, 219).addBox(11F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(0, 230).addBox(2F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(13F, 0F, 0F, 0F, 0F, 1.4312F));
        PartDefinition middleShinRight = middleLegRight.addOrReplaceChild("middle_shin_right",
                CubeListBuilder.create()
                        .texOffs(0, 210).addBox(-14F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(216, 219).addBox(-6F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(226, 219).addBox(-10F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(82, 219).addBox(-15F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(20, 230).addBox(-11F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(-13F, 0F, 0F, 0F, 0F, -1.4312F));
        middleShinLeft.addOrReplaceChild("middle_foot_left",
                CubeListBuilder.create()
                        .texOffs(96, 225).addBox(0F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(248, 225).addBox(6F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(40, 230).addBox(6F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(13.5F, 0F, 0F, 0F, 0F, -0.38397F));
        middleShinRight.addOrReplaceChild("middle_foot_right",
                CubeListBuilder.create()
                        .texOffs(114, 225).addBox(-7F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(46, 230).addBox(-8F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(52, 230).addBox(-8F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-13.5F, 0F, 0F, 0F, 0F, 0.38397F));
        PartDefinition hindLegLeft = body.addOrReplaceChild("hind_leg_left",
                CubeListBuilder.create()
                        .texOffs(0, 198).addBox(0F, -3F, -3F, 16F, 6F, 6F)
                        .texOffs(194, 210).addBox(13F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(11F, 5F, 20F, 0F, -0.73304F, -0.41888F));
        PartDefinition hindLegRight = body.addOrReplaceChild("hind_leg_right",
                CubeListBuilder.create()
                        .texOffs(44, 198).addBox(-16F, -3F, -3F, 16F, 6F, 6F)
                        .texOffs(212, 210).addBox(-18F, -2F, -2F, 5F, 4F, 4F),
                PartPose.offsetAndRotation(-11F, 5F, 20F, 0F, 0.73304F, 0.41888F));
        PartDefinition hindShinLeft = hindLegLeft.addOrReplaceChild("hind_shin_left",
                CubeListBuilder.create()
                        .texOffs(36, 210).addBox(0F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(236, 219).addBox(3F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(246, 219).addBox(7F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(94, 219).addBox(11F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(58, 230).addBox(2F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 1.4312F));
        PartDefinition hindShinRight = hindLegRight.addOrReplaceChild("hind_shin_right",
                CubeListBuilder.create()
                        .texOffs(72, 210).addBox(-14F, -2.5F, -2F, 14F, 5F, 4F)
                        .texOffs(0, 225).addBox(-6F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(10, 225).addBox(-10F, 2F, -1F, 3F, 3F, 2F)
                        .texOffs(106, 219).addBox(-15F, 2F, -1F, 4F, 4F, 2F)
                        .texOffs(78, 230).addBox(-11F, -3.5F, -0.5F, 9F, 1F, 1F),
                PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, -1.4312F));
        hindShinLeft.addOrReplaceChild("hind_foot_left",
                CubeListBuilder.create()
                        .texOffs(132, 225).addBox(0F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(98, 230).addBox(6F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(104, 230).addBox(6F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(13.5F, 0F, 0F, 0F, 0F, -0.38397F));
        hindShinRight.addOrReplaceChild("hind_foot_right",
                CubeListBuilder.create()
                        .texOffs(150, 225).addBox(-7F, -1F, -1F, 7F, 2F, 2F)
                        .texOffs(110, 230).addBox(-8F, -1.5F, -1.5F, 2F, 1F, 1F)
                        .texOffs(116, 230).addBox(-8F, 0.5F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-13.5F, 0F, 0F, 0F, 0F, 0.38397F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
