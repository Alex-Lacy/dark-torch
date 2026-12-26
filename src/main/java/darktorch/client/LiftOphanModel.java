// Written by tools/sculpt.py from tools/creatures/lift_ophan.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It holds up whoever falls through it. */
public class LiftOphanModel extends EntityModel<LivingEntityRenderState> {
    public LiftOphanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ophan = root.addOrReplaceChild("ophan",
                CubeListBuilder.create(),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition wheel = ophan.addOrReplaceChild("wheel",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rim0 = wheel.addOrReplaceChild("rim_0",
                CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offset(0F, 0F, -62F));
        rim0.addOrReplaceChild("light_0",
                CubeListBuilder.create()
                        .texOffs(130, 169).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim0.addOrReplaceChild("flame_0",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(0F, 0F, -12F, 28F, 1F, 13F),
                PartPose.offset(-12.4F, -0.6F, -4F));
        rim0.addOrReplaceChild("eye_0",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim0.addOrReplaceChild("lid_0",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim0.addOrReplaceChild("mote_0_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim0.addOrReplaceChild("mote_0_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim1 = wheel.addOrReplaceChild("rim_1",
                CubeListBuilder.create()
                        .texOffs(82, 107).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(31F, 0F, -53.6936F, 0F, -0.5236F, 0F));
        rim1.addOrReplaceChild("light_1",
                CubeListBuilder.create()
                        .texOffs(0, 174).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -2.55F, 0F));
        rim1.addOrReplaceChild("flame_1",
                CubeListBuilder.create()
                        .texOffs(174, 107).addBox(0F, 0F, -12F, 27F, 1F, 13F),
                PartPose.offset(-12.4F, 0.2F, -4F));
        rim1.addOrReplaceChild("eye_1",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim1.addOrReplaceChild("lid_1",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim1.addOrReplaceChild("mote_1_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim1.addOrReplaceChild("mote_1_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim2 = wheel.addOrReplaceChild("rim_2",
                CubeListBuilder.create()
                        .texOffs(92, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offsetAndRotation(53.6936F, 0F, -31F, 0F, -1.0472F, 0F));
        rim2.addOrReplaceChild("light_2",
                CubeListBuilder.create()
                        .texOffs(76, 174).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim2.addOrReplaceChild("flame_2",
                CubeListBuilder.create()
                        .texOffs(0, 121).addBox(0F, 0F, -12F, 26F, 1F, 13F),
                PartPose.offset(-12.4F, -0.6F, -4F));
        rim2.addOrReplaceChild("eye_2",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim2.addOrReplaceChild("lid_2",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim2.addOrReplaceChild("mote_2_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim2.addOrReplaceChild("mote_2_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim3 = wheel.addOrReplaceChild("rim_3",
                CubeListBuilder.create()
                        .texOffs(78, 121).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(62F, 0F, -3.79641e-15F, 0F, -1.5708F, 0F));
        rim3.addOrReplaceChild("light_3",
                CubeListBuilder.create()
                        .texOffs(152, 174).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -2.55F, 0F));
        rim3.addOrReplaceChild("flame_3",
                CubeListBuilder.create()
                        .texOffs(170, 121).addBox(0F, 0F, -12F, 25F, 1F, 13F),
                PartPose.offset(-12.4F, 0.2F, -4F));
        rim3.addOrReplaceChild("eye_3",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim3.addOrReplaceChild("lid_3",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim3.addOrReplaceChild("mote_3_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim3.addOrReplaceChild("mote_3_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim4 = wheel.addOrReplaceChild("rim_4",
                CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offsetAndRotation(53.6936F, 0F, 31F, 0F, -2.0944F, 0F));
        rim4.addOrReplaceChild("light_4",
                CubeListBuilder.create()
                        .texOffs(0, 178).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim4.addOrReplaceChild("flame_4",
                CubeListBuilder.create()
                        .texOffs(0, 135).addBox(0F, 0F, -12F, 24F, 1F, 13F),
                PartPose.offset(-12.4F, -0.6F, -4F));
        rim4.addOrReplaceChild("eye_4",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim4.addOrReplaceChild("lid_4",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim4.addOrReplaceChild("mote_4_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim4.addOrReplaceChild("mote_4_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim5 = wheel.addOrReplaceChild("rim_5",
                CubeListBuilder.create()
                        .texOffs(82, 107).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(31F, 0F, 53.6936F, 0F, -2.618F, 0F));
        rim5.addOrReplaceChild("light_5",
                CubeListBuilder.create()
                        .texOffs(76, 178).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -2.55F, 0F));
        rim5.addOrReplaceChild("flame_5",
                CubeListBuilder.create()
                        .texOffs(184, 92).addBox(0F, 0F, -12F, 22F, 1F, 13F),
                PartPose.offset(-12.4F, 0.2F, -4F));
        rim5.addOrReplaceChild("eye_5",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim5.addOrReplaceChild("lid_5",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim5.addOrReplaceChild("mote_5_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim5.addOrReplaceChild("mote_5_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim6 = wheel.addOrReplaceChild("rim_6",
                CubeListBuilder.create()
                        .texOffs(92, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offsetAndRotation(7.59281e-15F, 0F, 62F, 0F, -3.1416F, 0F));
        rim6.addOrReplaceChild("light_6",
                CubeListBuilder.create()
                        .texOffs(152, 178).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim6.addOrReplaceChild("flame_6",
                CubeListBuilder.create()
                        .texOffs(74, 135).addBox(0F, 0F, -12F, 21F, 1F, 13F),
                PartPose.offset(-12.4F, -0.6F, -4F));
        rim6.addOrReplaceChild("eye_6",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim6.addOrReplaceChild("lid_6",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim6.addOrReplaceChild("mote_6_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim6.addOrReplaceChild("mote_6_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim7 = wheel.addOrReplaceChild("rim_7",
                CubeListBuilder.create()
                        .texOffs(78, 121).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(-31F, 0F, 53.6936F, 0F, -3.6652F, 0F));
        rim7.addOrReplaceChild("light_7",
                CubeListBuilder.create()
                        .texOffs(0, 182).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -2.55F, 0F));
        rim7.addOrReplaceChild("flame_7",
                CubeListBuilder.create()
                        .texOffs(142, 135).addBox(0F, 0F, -12F, 20F, 1F, 13F),
                PartPose.offset(-12.4F, 0.2F, -4F));
        rim7.addOrReplaceChild("eye_7",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim7.addOrReplaceChild("lid_7",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim7.addOrReplaceChild("mote_7_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim7.addOrReplaceChild("mote_7_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim8 = wheel.addOrReplaceChild("rim_8",
                CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offsetAndRotation(-53.6936F, 0F, 31F, 0F, -4.1888F, 0F));
        rim8.addOrReplaceChild("light_8",
                CubeListBuilder.create()
                        .texOffs(76, 182).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim8.addOrReplaceChild("flame_8",
                CubeListBuilder.create()
                        .texOffs(0, 149).addBox(0F, 0F, -12F, 18F, 1F, 13F),
                PartPose.offset(-12.4F, -0.6F, -4F));
        rim8.addOrReplaceChild("eye_8",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim8.addOrReplaceChild("lid_8",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim8.addOrReplaceChild("mote_8_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim8.addOrReplaceChild("mote_8_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim9 = wheel.addOrReplaceChild("rim_9",
                CubeListBuilder.create()
                        .texOffs(82, 107).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(-62F, 0F, 1.13892e-14F, 0F, -4.7124F, 0F));
        rim9.addOrReplaceChild("light_9",
                CubeListBuilder.create()
                        .texOffs(152, 182).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -2.55F, 0F));
        rim9.addOrReplaceChild("eye_9",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim9.addOrReplaceChild("lid_9",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim9.addOrReplaceChild("mote_9_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim9.addOrReplaceChild("mote_9_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim10 = wheel.addOrReplaceChild("rim_10",
                CubeListBuilder.create()
                        .texOffs(92, 92).addBox(-18.4F, -3F, -4.5F, 37F, 6F, 9F),
                PartPose.offsetAndRotation(-53.6936F, 0F, -31F, 0F, -5.236F, 0F));
        rim10.addOrReplaceChild("light_10",
                CubeListBuilder.create()
                        .texOffs(0, 186).addBox(-17.4F, -0.3F, -1.5F, 35F, 1F, 3F),
                PartPose.offset(0F, -3.05F, 0F));
        rim10.addOrReplaceChild("eye_10",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim10.addOrReplaceChild("lid_10",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim10.addOrReplaceChild("mote_10_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim10.addOrReplaceChild("mote_10_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition rim11 = wheel.addOrReplaceChild("rim_11",
                CubeListBuilder.create()
                        .texOffs(78, 121).addBox(-18.4F, -2.5F, -4.5F, 37F, 5F, 9F),
                PartPose.offsetAndRotation(-31F, 0F, -53.6936F, 0F, -5.7596F, 0F));
        rim11.addOrReplaceChild("eye_11",
                CubeListBuilder.create()
                        .texOffs(108, 163).addBox(-4F, -2F, -0.7F, 8F, 4F, 1F),
                PartPose.offset(0F, 0F, 4.5F));
        rim11.addOrReplaceChild("lid_11",
                CubeListBuilder.create()
                        .texOffs(126, 163).addBox(-4.5F, -0.1F, -0.5F, 9F, 4F, 1F),
                PartPose.offset(0F, -2F, 4.6F));
        rim11.addOrReplaceChild("mote_11_0",
                CubeListBuilder.create()
                        .texOffs(206, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-9F, 0F, 1F));
        rim11.addOrReplaceChild("mote_11_1",
                CubeListBuilder.create()
                        .texOffs(214, 169).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(8F, 0F, 1F));
        PartDefinition spoke0 = wheel.addOrReplaceChild("spoke_0",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.2618F, 0F));
        PartDefinition arm0 = spoke0.addOrReplaceChild("arm_0",
                CubeListBuilder.create()
                        .texOffs(64, 75).addBox(-3F, -3F, -4F, 6F, 6F, 10F)
                        .texOffs(64, 0).addBox(-2.5F, -2F, 6F, 5F, 4F, 24F),
                PartPose.offsetAndRotation(0F, 0F, -58F, 0F, 0.34907F, 0F));
        PartDefinition fore0 = arm0.addOrReplaceChild("fore_0",
                CubeListBuilder.create()
                        .texOffs(208, 135).addBox(-3F, -2.5F, -3F, 6F, 5F, 6F)
                        .texOffs(204, 54).addBox(-2.5F, -1.5F, 3F, 2F, 3F, 14F)
                        .texOffs(96, 75).addBox(1F, -1F, 3F, 2F, 2F, 14F)
                        .texOffs(180, 149).addBox(-3F, -2F, 14F, 6F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 31F, 0F, -0.87266F, 0F));
        arm0.addOrReplaceChild("cord_0",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-0.5F, -0.4F, 0F, 1F, 1F, 22F),
                PartPose.offset(0F, -2F, 6F));
        fore0.addOrReplaceChild("marrow_0",
                CubeListBuilder.create()
                        .texOffs(226, 29).addBox(-0.5F, -1F, 0F, 1F, 1F, 12F),
                PartPose.offset(0F, 0F, 3F));
        PartDefinition hand0 = fore0.addOrReplaceChild("hand_0",
                CubeListBuilder.create()
                        .texOffs(86, 149).addBox(-3.5F, -1.5F, -1F, 7F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1.5F, 16F, 0.069813F, 0.5236F, 0F));
        PartDefinition finger00 = hand0.addOrReplaceChild("finger_0_0",
                CubeListBuilder.create()
                        .texOffs(246, 121).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-3F, -0.5F, 4.5F, 0.45379F, -0.23562F, 0F));
        finger00.addOrReplaceChild("tip_0_0",
                CubeListBuilder.create()
                        .texOffs(246, 149).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        PartDefinition finger01 = hand0.addOrReplaceChild("finger_0_1",
                CubeListBuilder.create()
                        .texOffs(234, 149).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-1F, -0.5F, 4.5F, 0.45379F, -0.07854F, 0F));
        finger01.addOrReplaceChild("tip_0_1",
                CubeListBuilder.create()
                        .texOffs(146, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger02 = hand0.addOrReplaceChild("finger_0_2",
                CubeListBuilder.create()
                        .texOffs(0, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(1F, -0.5F, 4.5F, 0.45379F, 0.07854F, 0F));
        finger02.addOrReplaceChild("tip_0_2",
                CubeListBuilder.create()
                        .texOffs(156, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger03 = hand0.addOrReplaceChild("finger_0_3",
                CubeListBuilder.create()
                        .texOffs(166, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(3F, -0.5F, 4.5F, 0.45379F, 0.23562F, 0F));
        finger03.addOrReplaceChild("tip_0_3",
                CubeListBuilder.create()
                        .texOffs(176, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        hand0.addOrReplaceChild("thumb_0",
                CubeListBuilder.create()
                        .texOffs(238, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F),
                PartPose.offsetAndRotation(3.5F, 0F, 1F, 0.13963F, 0.59341F, 0F));
        PartDefinition spoke1 = wheel.addOrReplaceChild("spoke_1",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
        PartDefinition arm1 = spoke1.addOrReplaceChild("arm_1",
                CubeListBuilder.create()
                        .texOffs(128, 75).addBox(-3F, -3F, -4F, 6F, 6F, 10F)
                        .texOffs(122, 0).addBox(-2.5F, -2F, 6F, 5F, 4F, 24F),
                PartPose.offsetAndRotation(0F, 0F, -58F, 0F, 0.34907F, 0F));
        PartDefinition fore1 = arm1.addOrReplaceChild("fore_1",
                CubeListBuilder.create()
                        .texOffs(232, 135).addBox(-3F, -2.5F, -3F, 6F, 5F, 6F)
                        .texOffs(0, 75).addBox(-2.5F, -1.5F, 3F, 2F, 3F, 14F)
                        .texOffs(160, 75).addBox(1F, -1F, 3F, 2F, 2F, 14F)
                        .texOffs(198, 149).addBox(-3F, -2F, 14F, 6F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 31F, 0F, -0.87266F, 0F));
        arm1.addOrReplaceChild("cord_1",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-0.5F, -0.4F, 0F, 1F, 1F, 22F),
                PartPose.offset(0F, -2F, 6F));
        fore1.addOrReplaceChild("marrow_1",
                CubeListBuilder.create()
                        .texOffs(226, 29).addBox(-0.5F, -1F, 0F, 1F, 1F, 12F),
                PartPose.offset(0F, 0F, 3F));
        PartDefinition hand1 = fore1.addOrReplaceChild("hand_1",
                CubeListBuilder.create()
                        .texOffs(112, 149).addBox(-3.5F, -1.5F, -1F, 7F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1.5F, 16F, 0.069813F, 0.5236F, 0F));
        PartDefinition finger10 = hand1.addOrReplaceChild("finger_1_0",
                CubeListBuilder.create()
                        .texOffs(186, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-3F, -0.5F, 4.5F, 0.45379F, -0.23562F, 0F));
        finger10.addOrReplaceChild("tip_1_0",
                CubeListBuilder.create()
                        .texOffs(196, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        PartDefinition finger11 = hand1.addOrReplaceChild("finger_1_1",
                CubeListBuilder.create()
                        .texOffs(12, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-1F, -0.5F, 4.5F, 0.45379F, -0.07854F, 0F));
        finger11.addOrReplaceChild("tip_1_1",
                CubeListBuilder.create()
                        .texOffs(206, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger12 = hand1.addOrReplaceChild("finger_1_2",
                CubeListBuilder.create()
                        .texOffs(24, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(1F, -0.5F, 4.5F, 0.45379F, 0.07854F, 0F));
        finger12.addOrReplaceChild("tip_1_2",
                CubeListBuilder.create()
                        .texOffs(216, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger13 = hand1.addOrReplaceChild("finger_1_3",
                CubeListBuilder.create()
                        .texOffs(226, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(3F, -0.5F, 4.5F, 0.45379F, 0.23562F, 0F));
        finger13.addOrReplaceChild("tip_1_3",
                CubeListBuilder.create()
                        .texOffs(236, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        hand1.addOrReplaceChild("thumb_1",
                CubeListBuilder.create()
                        .texOffs(236, 54).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F),
                PartPose.offsetAndRotation(3.5F, 0F, 1F, 0.13963F, 0.59341F, 0F));
        PartDefinition spoke2 = wheel.addOrReplaceChild("spoke_2",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.4506F, 0F));
        PartDefinition arm2 = spoke2.addOrReplaceChild("arm_2",
                CubeListBuilder.create()
                        .texOffs(192, 75).addBox(-3F, -3F, -4F, 6F, 6F, 10F)
                        .texOffs(180, 0).addBox(-2.5F, -2F, 6F, 5F, 4F, 24F),
                PartPose.offsetAndRotation(0F, 0F, -58F, 0F, 0.34907F, 0F));
        PartDefinition fore2 = arm2.addOrReplaceChild("fore_2",
                CubeListBuilder.create()
                        .texOffs(62, 149).addBox(-3F, -2.5F, -3F, 6F, 5F, 6F)
                        .texOffs(32, 75).addBox(-2.5F, -1.5F, 3F, 2F, 3F, 14F)
                        .texOffs(224, 75).addBox(1F, -1F, 3F, 2F, 2F, 14F)
                        .texOffs(216, 149).addBox(-3F, -2F, 14F, 6F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 31F, 0F, -0.87266F, 0F));
        arm2.addOrReplaceChild("cord_2",
                CubeListBuilder.create()
                        .texOffs(116, 29).addBox(-0.5F, -0.4F, 0F, 1F, 1F, 22F),
                PartPose.offset(0F, -2F, 6F));
        fore2.addOrReplaceChild("marrow_2",
                CubeListBuilder.create()
                        .texOffs(226, 29).addBox(-0.5F, -1F, 0F, 1F, 1F, 12F),
                PartPose.offset(0F, 0F, 3F));
        PartDefinition hand2 = fore2.addOrReplaceChild("hand_2",
                CubeListBuilder.create()
                        .texOffs(138, 149).addBox(-3.5F, -1.5F, -1F, 7F, 2F, 6F),
                PartPose.offsetAndRotation(0F, -1.5F, 16F, 0.069813F, 0.5236F, 0F));
        PartDefinition finger20 = hand2.addOrReplaceChild("finger_2_0",
                CubeListBuilder.create()
                        .texOffs(246, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-3F, -0.5F, 4.5F, 0.45379F, -0.23562F, 0F));
        finger20.addOrReplaceChild("tip_2_0",
                CubeListBuilder.create()
                        .texOffs(0, 169).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        PartDefinition finger21 = hand2.addOrReplaceChild("finger_2_1",
                CubeListBuilder.create()
                        .texOffs(36, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-1F, -0.5F, 4.5F, 0.45379F, -0.07854F, 0F));
        finger21.addOrReplaceChild("tip_2_1",
                CubeListBuilder.create()
                        .texOffs(10, 169).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger22 = hand2.addOrReplaceChild("finger_2_2",
                CubeListBuilder.create()
                        .texOffs(48, 163).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(1F, -0.5F, 4.5F, 0.45379F, 0.07854F, 0F));
        finger22.addOrReplaceChild("tip_2_2",
                CubeListBuilder.create()
                        .texOffs(20, 169).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, -0.76794F, 0F, 0F));
        PartDefinition finger23 = hand2.addOrReplaceChild("finger_2_3",
                CubeListBuilder.create()
                        .texOffs(30, 169).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(3F, -0.5F, 4.5F, 0.45379F, 0.23562F, 0F));
        finger23.addOrReplaceChild("tip_2_3",
                CubeListBuilder.create()
                        .texOffs(40, 169).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, -0.76794F, 0F, 0F));
        hand2.addOrReplaceChild("thumb_2",
                CubeListBuilder.create()
                        .texOffs(164, 149).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F),
                PartPose.offsetAndRotation(3.5F, 0F, 1F, 0.13963F, 0.59341F, 0F));
        wheel.addOrReplaceChild("socket",
                CubeListBuilder.create()
                        .texOffs(50, 169).addBox(-9F, -1F, -13F, 18F, 3F, 2F)
                        .texOffs(90, 169).addBox(-9F, -1F, 11F, 18F, 3F, 2F)
                        .texOffs(0, 54).addBox(-13F, -1F, -9F, 2F, 3F, 18F)
                        .texOffs(40, 54).addBox(11F, -1F, -9F, 2F, 3F, 18F)
                        .texOffs(60, 163).addBox(-11F, -1F, -11F, 3F, 3F, 3F)
                        .texOffs(72, 163).addBox(8F, -1F, -11F, 3F, 3F, 3F)
                        .texOffs(84, 163).addBox(-11F, -1F, 8F, 3F, 3F, 3F)
                        .texOffs(96, 163).addBox(8F, -1F, 8F, 3F, 3F, 3F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition eye = ophan.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(80, 54).addBox(-10F, -5F, -6F, 20F, 9F, 12F)
                        .texOffs(0, 0).addBox(-6F, -5F, -10F, 12F, 9F, 20F)
                        .texOffs(0, 29).addBox(-7F, -4F, -7F, 14F, 11F, 14F),
                PartPose.offset(0F, 5F, 0F));
        eye.addOrReplaceChild("gaze",
                CubeListBuilder.create()
                        .texOffs(144, 54).addBox(-9F, -7F, -6F, 18F, 7F, 12F)
                        .texOffs(56, 29).addBox(-6F, -7F, -9F, 12F, 7F, 18F)
                        .texOffs(162, 29).addBox(-8F, -7.02F, -8F, 16F, 7F, 16F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
