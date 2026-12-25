// Written by tools/sculpt.py from tools/creatures/vessels.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It folds like a cloth, and goes in a pouch. */
public class LongshipModel extends EntityModel<LivingEntityRenderState> {
    public LongshipModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hull = root.addOrReplaceChild("hull",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-6F, -1.6F, -17F, 12F, 1F, 34F)
                        .texOffs(64, 115).addBox(-3.5F, -2F, -24F, 7F, 1F, 7F)
                        .texOffs(92, 115).addBox(-3.5F, -2F, 17F, 7F, 1F, 7F)
                        .texOffs(0, 0).addBox(-1F, -1F, -25F, 2F, 1F, 50F)
                        .texOffs(128, 102).addBox(-1F, -6F, -26F, 2F, 5F, 6F)
                        .texOffs(228, 102).addBox(-1F, -9F, -28F, 2F, 4F, 6F)
                        .texOffs(144, 102).addBox(-1F, -6F, 20F, 2F, 5F, 6F)
                        .texOffs(0, 115).addBox(-1F, -9F, 21F, 2F, 4F, 6F),
                PartPose.offset(0F, 24F, 0F));
        hull.addOrReplaceChild("strake_0_0_left",
                CubeListBuilder.create()
                        .texOffs(60, 102).addBox(-0.5F, 0F, -4.04622F, 1F, 4F, 8F),
                PartPose.offsetAndRotation(2.046F, -9.35F, -23.1F, -0.46987F, 0.54888F, 0F));
        hull.addOrReplaceChild("strake_0_0_right",
                CubeListBuilder.create()
                        .texOffs(78, 102).addBox(-0.5F, 0F, -4.04622F, 1F, 4F, 8F),
                PartPose.offsetAndRotation(-2.046F, -9.35F, -23.1F, -0.46987F, -0.54888F, 0F));
        hull.addOrReplaceChild("strake_0_1_left",
                CubeListBuilder.create()
                        .texOffs(48, 87).addBox(-0.5F, 0F, -5.03548F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(5.27F, -6.5F, -15.96F, -0.2431F, 0.32731F, 0F));
        hull.addOrReplaceChild("strake_0_1_right",
                CubeListBuilder.create()
                        .texOffs(70, 87).addBox(-0.5F, 0F, -5.03548F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(-5.27F, -6.5F, -15.96F, -0.2431F, -0.32731F, 0F));
        hull.addOrReplaceChild("strake_0_2_left",
                CubeListBuilder.create()
                        .texOffs(228, 0).addBox(-0.5F, 0F, -6.49599F, 1F, 4F, 13F),
                PartPose.offsetAndRotation(7.13F, -5F, -5.88F, -0.067739F, 0.073676F, 0F));
        hull.addOrReplaceChild("strake_0_2_right",
                CubeListBuilder.create()
                        .texOffs(216, 51).addBox(-0.5F, 0F, -6.49599F, 1F, 4F, 13F),
                PartPose.offsetAndRotation(-7.13F, -5F, -5.88F, -0.067739F, -0.073676F, 0F));
        hull.addOrReplaceChild("strake_0_3_left",
                CubeListBuilder.create()
                        .texOffs(0, 70).addBox(-0.5F, 0F, -6.49599F, 1F, 4F, 13F),
                PartPose.offsetAndRotation(7.13F, -4.9F, 5.88F, 0.050838F, -0.073676F, 0F));
        hull.addOrReplaceChild("strake_0_3_right",
                CubeListBuilder.create()
                        .texOffs(28, 70).addBox(-0.5F, 0F, -6.49599F, 1F, 4F, 13F),
                PartPose.offsetAndRotation(-7.13F, -4.9F, 5.88F, 0.050838F, 0.073676F, 0F));
        hull.addOrReplaceChild("strake_0_4_left",
                CubeListBuilder.create()
                        .texOffs(92, 87).addBox(-0.5F, 0F, -5.03548F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(5.27F, -6.1F, 15.96F, 0.20019F, -0.32731F, 0F));
        hull.addOrReplaceChild("strake_0_4_right",
                CubeListBuilder.create()
                        .texOffs(114, 87).addBox(-0.5F, 0F, -5.03548F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(-5.27F, -6.1F, 15.96F, 0.20019F, 0.32731F, 0F));
        hull.addOrReplaceChild("strake_0_5_left",
                CubeListBuilder.create()
                        .texOffs(160, 102).addBox(-0.5F, 0F, -3.69568F, 1F, 4F, 7F),
                PartPose.offsetAndRotation(2.046F, -8.3F, 22.68F, 0.39758F, -0.61972F, 0F));
        hull.addOrReplaceChild("strake_0_5_right",
                CubeListBuilder.create()
                        .texOffs(176, 102).addBox(-0.5F, 0F, -3.69568F, 1F, 4F, 7F),
                PartPose.offsetAndRotation(-2.046F, -8.3F, 22.68F, 0.39758F, 0.61972F, 0F));
        hull.addOrReplaceChild("strake_1_0_left",
                CubeListBuilder.create()
                        .texOffs(224, 87).addBox(-0.5F, 0F, -4.6656F, 1F, 4F, 9F),
                PartPose.offsetAndRotation(2.772F, -12.55F, -25.575F, -0.40647F, 0.64247F, 0F));
        hull.addOrReplaceChild("strake_1_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 102).addBox(-0.5F, 0F, -4.6656F, 1F, 4F, 9F),
                PartPose.offsetAndRotation(-2.772F, -12.55F, -25.575F, -0.40647F, -0.64247F, 0F));
        hull.addOrReplaceChild("strake_1_1_left",
                CubeListBuilder.create()
                        .texOffs(200, 70).addBox(-0.5F, 0F, -5.63539F, 1F, 4F, 11F),
                PartPose.offsetAndRotation(7.14F, -9.7F, -17.67F, -0.21508F, 0.39378F, 0F));
        hull.addOrReplaceChild("strake_1_1_right",
                CubeListBuilder.create()
                        .texOffs(224, 70).addBox(-0.5F, 0F, -5.63539F, 1F, 4F, 11F),
                PartPose.offsetAndRotation(-7.14F, -9.7F, -17.67F, -0.21508F, -0.39378F, 0F));
        hull.addOrReplaceChild("strake_1_2_left",
                CubeListBuilder.create()
                        .texOffs(96, 51).addBox(-0.5F, 0F, -7.1365F, 1F, 4F, 14F),
                PartPose.offsetAndRotation(9.66F, -8.2F, -6.51F, -0.061119F, 0.090078F, 0F));
        hull.addOrReplaceChild("strake_1_2_right",
                CubeListBuilder.create()
                        .texOffs(126, 51).addBox(-0.5F, 0F, -7.1365F, 1F, 4F, 14F),
                PartPose.offsetAndRotation(-9.66F, -8.2F, -6.51F, -0.061119F, -0.090078F, 0F));
        hull.addOrReplaceChild("strake_1_3_left",
                CubeListBuilder.create()
                        .texOffs(156, 51).addBox(-0.5F, 0F, -7.1365F, 1F, 4F, 14F),
                PartPose.offsetAndRotation(9.66F, -8.1F, 6.51F, 0.045864F, -0.090078F, 0F));
        hull.addOrReplaceChild("strake_1_3_right",
                CubeListBuilder.create()
                        .texOffs(186, 51).addBox(-0.5F, 0F, -7.1365F, 1F, 4F, 14F),
                PartPose.offsetAndRotation(-9.66F, -8.1F, 6.51F, 0.045864F, 0.090078F, 0F));
        hull.addOrReplaceChild("strake_1_4_left",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-0.5F, 0F, -5.63539F, 1F, 4F, 11F),
                PartPose.offsetAndRotation(7.14F, -9.3F, 17.67F, 0.17687F, -0.39378F, 0F));
        hull.addOrReplaceChild("strake_1_4_right",
                CubeListBuilder.create()
                        .texOffs(24, 87).addBox(-0.5F, 0F, -5.63539F, 1F, 4F, 11F),
                PartPose.offsetAndRotation(-7.14F, -9.3F, 17.67F, 0.17687F, 0.39378F, 0F));
        hull.addOrReplaceChild("strake_1_5_left",
                CubeListBuilder.create()
                        .texOffs(20, 102).addBox(-0.5F, 0F, -4.30381F, 1F, 4F, 9F),
                PartPose.offsetAndRotation(2.772F, -11.5F, 25.11F, 0.33756F, -0.71776F, 0F));
        hull.addOrReplaceChild("strake_1_5_right",
                CubeListBuilder.create()
                        .texOffs(40, 102).addBox(-0.5F, 0F, -4.30381F, 1F, 4F, 9F),
                PartPose.offsetAndRotation(-2.772F, -11.5F, 25.11F, 0.33756F, 0.71776F, 0F));
        hull.addOrReplaceChild("strake_2_0_left",
                CubeListBuilder.create()
                        .texOffs(136, 87).addBox(-0.5F, 0F, -5.14533F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(3.3F, -15.75F, -27.5F, -0.36752F, 0.69192F, 0F));
        hull.addOrReplaceChild("strake_2_0_right",
                CubeListBuilder.create()
                        .texOffs(158, 87).addBox(-0.5F, 0F, -5.14533F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(-3.3F, -15.75F, -27.5F, -0.36752F, -0.69192F, 0F));
        hull.addOrReplaceChild("strake_2_1_left",
                CubeListBuilder.create()
                        .texOffs(56, 70).addBox(-0.5F, 0F, -6.10364F, 1F, 4F, 12F),
                PartPose.offsetAndRotation(8.5F, -12.9F, -19F, -0.19727F, 0.43114F, 0F));
        hull.addOrReplaceChild("strake_2_1_right",
                CubeListBuilder.create()
                        .texOffs(82, 70).addBox(-0.5F, 0F, -6.10364F, 1F, 4F, 12F),
                PartPose.offsetAndRotation(-8.5F, -12.9F, -19F, -0.19727F, -0.43114F, 0F));
        hull.addOrReplaceChild("strake_2_2_left",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-0.5F, 0F, -7.63491F, 1F, 4F, 15F),
                PartPose.offsetAndRotation(11.5F, -11.4F, -7F, -0.056798F, 0.099669F, 0F));
        hull.addOrReplaceChild("strake_2_2_right",
                CubeListBuilder.create()
                        .texOffs(0, 51).addBox(-0.5F, 0F, -7.63491F, 1F, 4F, 15F),
                PartPose.offsetAndRotation(-11.5F, -11.4F, -7F, -0.056798F, -0.099669F, 0F));
        hull.addOrReplaceChild("strake_2_3_left",
                CubeListBuilder.create()
                        .texOffs(32, 51).addBox(-0.5F, 0F, -7.63491F, 1F, 4F, 15F),
                PartPose.offsetAndRotation(11.5F, -11.3F, 7F, 0.042619F, -0.099669F, 0F));
        hull.addOrReplaceChild("strake_2_3_right",
                CubeListBuilder.create()
                        .texOffs(64, 51).addBox(-0.5F, 0F, -7.63491F, 1F, 4F, 15F),
                PartPose.offsetAndRotation(-11.5F, -11.3F, 7F, 0.042619F, 0.099669F, 0F));
        hull.addOrReplaceChild("strake_2_4_left",
                CubeListBuilder.create()
                        .texOffs(108, 70).addBox(-0.5F, 0F, -6.10364F, 1F, 4F, 12F),
                PartPose.offsetAndRotation(8.5F, -12.5F, 19F, 0.16209F, -0.43114F, 0F));
        hull.addOrReplaceChild("strake_2_4_right",
                CubeListBuilder.create()
                        .texOffs(134, 70).addBox(-0.5F, 0F, -6.10364F, 1F, 4F, 12F),
                PartPose.offsetAndRotation(-8.5F, -12.5F, 19F, 0.16209F, 0.43114F, 0F));
        hull.addOrReplaceChild("strake_2_5_left",
                CubeListBuilder.create()
                        .texOffs(180, 87).addBox(-0.5F, 0F, -4.77253F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(3.3F, -14.7F, 27F, 0.30203F, -0.76845F, 0F));
        hull.addOrReplaceChild("strake_2_5_right",
                CubeListBuilder.create()
                        .texOffs(202, 87).addBox(-0.5F, 0F, -4.77253F, 1F, 4F, 10F),
                PartPose.offsetAndRotation(-3.3F, -14.7F, 27F, 0.30203F, 0.76845F, 0F));
        hull.addOrReplaceChild("rib_0_left",
                CubeListBuilder.create()
                        .texOffs(244, 51).addBox(0F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(5.332F, -2F, -9F, 0F, 0F, 0.47124F));
        hull.addOrReplaceChild("rib_0_right",
                CubeListBuilder.create()
                        .texOffs(248, 51).addBox(-1F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(-5.332F, -2F, -9F, 0F, 0F, -0.47124F));
        hull.addOrReplaceChild("rib_1_left",
                CubeListBuilder.create()
                        .texOffs(252, 51).addBox(0F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(5.332F, -2F, 7F, 0F, 0F, 0.47124F));
        hull.addOrReplaceChild("rib_1_right",
                CubeListBuilder.create()
                        .texOffs(248, 70).addBox(-1F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(-5.332F, -2F, 7F, 0F, 0F, -0.47124F));
        hull.addOrReplaceChild("rib_2_left",
                CubeListBuilder.create()
                        .texOffs(252, 70).addBox(0F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(3.72F, -2F, 19F, 0F, 0F, 0.47124F));
        hull.addOrReplaceChild("rib_2_right",
                CubeListBuilder.create()
                        .texOffs(244, 87).addBox(-1F, -8.4F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(-3.72F, -2F, 19F, 0F, 0F, -0.47124F));
        hull.addOrReplaceChild("thwart_0",
                CubeListBuilder.create()
                        .texOffs(0, 125).addBox(-8F, 0F, 0F, 16F, 1F, 3F),
                PartPose.offset(0F, -4.4F, 2.4F));
        hull.addOrReplaceChild("thwart_1",
                CubeListBuilder.create()
                        .texOffs(38, 125).addBox(-7F, 0F, 0F, 14F, 1F, 3F),
                PartPose.offset(0F, -4.4F, 14.4F));
        PartDefinition prow0 = hull.addOrReplaceChild("prow_0",
                CubeListBuilder.create()
                        .texOffs(244, 102).addBox(-1.5F, -6F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(0F, -1.5F, -26F, 0.90757F, 0F, 0F));
        PartDefinition prow1 = prow0.addOrReplaceChild("prow_1",
                CubeListBuilder.create()
                        .texOffs(28, 115).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -6F, 0F, -0.24435F, 0F, 0F));
        PartDefinition prow2 = prow1.addOrReplaceChild("prow_2",
                CubeListBuilder.create()
                        .texOffs(40, 115).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -5F, 0F, -0.24435F, 0F, 0F));
        PartDefinition prow3 = prow2.addOrReplaceChild("prow_3",
                CubeListBuilder.create()
                        .texOffs(52, 115).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -5F, 0F, -0.24435F, 0F, 0F));
        PartDefinition prow4 = prow3.addOrReplaceChild("prow_4",
                CubeListBuilder.create()
                        .texOffs(120, 115).addBox(-1.5F, -4F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, -5F, 0F, -0.34907F, 0F, 0F));
        PartDefinition prow5 = prow4.addOrReplaceChild("prow_5",
                CubeListBuilder.create()
                        .texOffs(248, 87).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, -0.59341F, 0F, 0F));
        PartDefinition prow6 = prow5.addOrReplaceChild("prow_6",
                CubeListBuilder.create()
                        .texOffs(152, 115).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, -0.76794F, 0F, 0F));
        PartDefinition prow7 = prow6.addOrReplaceChild("prow_7",
                CubeListBuilder.create()
                        .texOffs(160, 115).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.87266F, 0F, 0F));
        PartDefinition prow8 = prow7.addOrReplaceChild("prow_8",
                CubeListBuilder.create()
                        .texOffs(184, 115).addBox(-1F, -2F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, -0.97738F, 0F, 0F));
        prow8.addOrReplaceChild("prow_9",
                CubeListBuilder.create()
                        .texOffs(192, 115).addBox(-1F, -2F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2F, 0F, -1.0821F, 0F, 0F));
        PartDefinition stern0 = hull.addOrReplaceChild("stern_0",
                CubeListBuilder.create()
                        .texOffs(16, 115).addBox(-1.5F, -6F, -1.5F, 3F, 7F, 3F),
                PartPose.offsetAndRotation(0F, -1.5F, 25.5F, -0.87266F, 0F, 0F));
        PartDefinition stern1 = stern0.addOrReplaceChild("stern_1",
                CubeListBuilder.create()
                        .texOffs(132, 115).addBox(-1.5F, -4F, -1.5F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0.27925F, 0F, 0F));
        PartDefinition stern2 = stern1.addOrReplaceChild("stern_2",
                CubeListBuilder.create()
                        .texOffs(144, 115).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.34907F, 0F, 0F));
        PartDefinition stern3 = stern2.addOrReplaceChild("stern_3",
                CubeListBuilder.create()
                        .texOffs(168, 115).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.69813F, 0F, 0F));
        PartDefinition stern4 = stern3.addOrReplaceChild("stern_4",
                CubeListBuilder.create()
                        .texOffs(176, 115).addBox(-1F, -3F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0.90757F, 0F, 0F));
        stern4.addOrReplaceChild("stern_5",
                CubeListBuilder.create()
                        .texOffs(200, 115).addBox(-1F, -2F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 1.0472F, 0F, 0F));
        prow3.addOrReplaceChild("eye",
                CubeListBuilder.create()
                        .texOffs(72, 125).addBox(-2F, -1F, -1F, 4F, 2F, 2F),
                PartPose.offset(0F, -2.5F, 0F));
        hull.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(96, 102).addBox(-4.5F, -4.6F, -3.6F, 9F, 5F, 7F)
                        .texOffs(192, 102).addBox(-5F, -7F, -4F, 10F, 3F, 8F)
                        .texOffs(160, 70).addBox(-3.6F, -7.3F, -4.3F, 1F, 7F, 9F)
                        .texOffs(180, 70).addBox(2.6F, -7.3F, -4.3F, 1F, 7F, 9F)
                        .texOffs(84, 125).addBox(-1F, -5.2F, 3.6F, 2F, 2F, 1F),
                PartPose.offset(0F, -2F, -17.4F));
        hull.addOrReplaceChild("oar_left",
                CubeListBuilder.create()
                        .texOffs(90, 125).addBox(-7F, -0.5F, -0.5F, 24F, 1F, 1F)
                        .texOffs(208, 115).addBox(16F, -0.5F, -2F, 8F, 1F, 4F),
                PartPose.offsetAndRotation(11.6F, -11F, 5F, 0F, -0.48869F, 0.34907F));
        hull.addOrReplaceChild("oar_right",
                CubeListBuilder.create()
                        .texOffs(140, 125).addBox(-17F, -0.5F, -0.5F, 24F, 1F, 1F)
                        .texOffs(232, 115).addBox(-24F, -0.5F, -2F, 8F, 1F, 4F),
                PartPose.offsetAndRotation(-11.6F, -11F, 5F, 0F, 0.48869F, -0.34907F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
