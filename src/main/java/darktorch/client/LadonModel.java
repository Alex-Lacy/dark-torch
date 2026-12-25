// Written by tools/sculpt.py from tools/creatures/upper_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Eight heads round a tree, and one of them awake. Built at half size. */
public class LadonModel extends EntityModel<LivingEntityRenderState> {
    public LadonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition tree = body.addOrReplaceChild("tree",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -40F, -6F, 12F, 40F, 12F)
                        .texOffs(0, 78).addBox(-9F, -5F, -9F, 18F, 5F, 18F)
                        .texOffs(144, 0).addBox(-5F, -56F, -4F, 9F, 18F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition bough0 = tree.addOrReplaceChild("bough_0",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(2.86891F, -42F, 0.877115F, 0.26313F, 0F, -0.86067F));
        bough0.addOrReplaceChild("twig_0",
                CubeListBuilder.create()
                        .texOffs(492, 0).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, -0.15309F, 0F, 0.56748F));
        bough0.addOrReplaceChild("twig_b_0",
                CubeListBuilder.create()
                        .texOffs(476, 78).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, 0.66763F, 0F, 0.20411F));
        PartDefinition bough1 = tree.addOrReplaceChild("bough_1",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(0.674853F, -48F, 2.92311F, 0.87693F, 0F, -0.20246F));
        bough1.addOrReplaceChild("twig_1",
                CubeListBuilder.create()
                        .texOffs(500, 0).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, -0.51018F, 0F, 0.13349F));
        bough1.addOrReplaceChild("twig_b_1",
                CubeListBuilder.create()
                        .texOffs(484, 78).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, 0.15705F, 0F, 0.68024F));
        PartDefinition bough2 = tree.addOrReplaceChild("bough_2",
                CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(-2.19406F, -54F, 2.046F, 0.6138F, 0F, 0.65822F));
        bough2.addOrReplaceChild("twig_2",
                CubeListBuilder.create()
                        .texOffs(488, 52).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, -0.35709F, 0F, -0.43399F));
        bough2.addOrReplaceChild("twig_b_2",
                CubeListBuilder.create()
                        .texOffs(492, 78).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, -0.51058F, 0F, 0.47612F));
        PartDefinition bough3 = tree.addOrReplaceChild("bough_3",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(-2.86891F, -42F, -0.877115F, -0.26313F, 0F, 0.86067F));
        bough3.addOrReplaceChild("twig_3",
                CubeListBuilder.create()
                        .texOffs(496, 52).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0.15309F, 0F, -0.56748F));
        bough3.addOrReplaceChild("twig_b_3",
                CubeListBuilder.create()
                        .texOffs(500, 78).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, -0.66763F, 0F, -0.20411F));
        PartDefinition bough4 = tree.addOrReplaceChild("bough_4",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(-0.674853F, -48F, -2.92311F, -0.87693F, 0F, 0.20246F));
        bough4.addOrReplaceChild("twig_4",
                CubeListBuilder.create()
                        .texOffs(504, 52).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0.51018F, 0F, -0.13349F));
        bough4.addOrReplaceChild("twig_b_4",
                CubeListBuilder.create()
                        .texOffs(498, 101).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, -0.15705F, 0F, -0.68024F));
        PartDefinition bough5 = tree.addOrReplaceChild("bough_5",
                CubeListBuilder.create()
                        .texOffs(128, 0).addBox(-2F, -26F, -2F, 4F, 27F, 4F),
                PartPose.offsetAndRotation(2.19406F, -54F, -2.046F, -0.6138F, 0F, -0.65822F));
        bough5.addOrReplaceChild("twig_5",
                CubeListBuilder.create()
                        .texOffs(72, 78).addBox(-1F, -18F, -1F, 2F, 19F, 2F),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0.35709F, 0F, 0.43399F));
        bough5.addOrReplaceChild("twig_b_5",
                CubeListBuilder.create()
                        .texOffs(498, 122).addBox(-1F, -14F, -1F, 2F, 15F, 2F),
                PartPose.offsetAndRotation(0F, -14F, 0F, 0.51058F, 0F, -0.47612F));
        body.addOrReplaceChild("coil_0_0",
                CubeListBuilder.create()
                        .texOffs(0, 371).addBox(-15.6774F, 1.5F, -2.5F, 31F, 1F, 5F)
                        .texOffs(136, 371).addBox(-15.6774F, -0.5F, -0.5F, 31F, 1F, 1F)
                        .texOffs(72, 371).addBox(-15.6774F, -2.5F, 1.5F, 31F, 5F, 1F),
                PartPose.offsetAndRotation(54.7165F, -2.5F, 36.9067F, 0F, -2.1642F, 0F));
        body.addOrReplaceChild("coil_0_1",
                CubeListBuilder.create()
                        .texOffs(208, 325).addBox(-15.6774F, -1F, -5F, 31F, 2F, 10F)
                        .texOffs(290, 325).addBox(-15.6774F, -3F, -3F, 31F, 6F, 6F)
                        .texOffs(364, 325).addBox(-15.6774F, -5F, -1F, 31F, 10F, 2F),
                PartPose.offsetAndRotation(37.7211F, -5F, 54.1583F, 0F, -2.5332F, 0F));
        body.addOrReplaceChild("coil_0_2",
                CubeListBuilder.create()
                        .texOffs(100, 244).addBox(-15.6774F, 0.5F, -7.5F, 31F, 1F, 15F)
                        .texOffs(132, 296).addBox(-15.6774F, -3.5F, -3.5F, 31F, 7F, 7F)
                        .texOffs(192, 244).addBox(-15.6774F, -7.5F, 0.5F, 31F, 15F, 1F),
                PartPose.offsetAndRotation(15.6473F, -7.5F, 64.1183F, 0F, -2.9022F, 0F));
        body.addOrReplaceChild("coil_0_3",
                CubeListBuilder.create()
                        .texOffs(80, 78).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(256, 244).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(182, 78).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-8.53315F, -10F, 65.446F, 0F, -3.2712F, 0F));
        body.addOrReplaceChild("coil_0_4",
                CubeListBuilder.create()
                        .texOffs(246, 78).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(334, 244).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(348, 78).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-31.5648F, -10F, 57.9626F, 0F, -3.6403F, 0F));
        body.addOrReplaceChild("coil_0_5",
                CubeListBuilder.create()
                        .texOffs(0, 101).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(412, 244).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(412, 78).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-50.3468F, -10F, 42.6756F, 0F, -4.0093F, 0F));
        body.addOrReplaceChild("coil_0_6",
                CubeListBuilder.create()
                        .texOffs(102, 101).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(0, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(204, 101).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-62.3505F, -10F, 21.643F, 0F, -4.3783F, 0F));
        body.addOrReplaceChild("coil_0_7",
                CubeListBuilder.create()
                        .texOffs(268, 101).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(78, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(370, 101).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-65.9598F, -10F, -2.30337F, 0F, -4.7473F, 0F));
        body.addOrReplaceChild("coil_0_8",
                CubeListBuilder.create()
                        .texOffs(0, 122).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(156, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(434, 101).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-60.6888F, -10F, -25.9397F, 0F, -5.1163F, 0F));
        body.addOrReplaceChild("coil_0_9",
                CubeListBuilder.create()
                        .texOffs(102, 122).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(234, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(204, 122).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-47.2472F, -10F, -46.0836F, 0F, -5.4853F, 0F));
        body.addOrReplaceChild("coil_0_10",
                CubeListBuilder.create()
                        .texOffs(268, 122).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(312, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(370, 122).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-27.4446F, -10F, -60.0233F, 0F, -5.8543F, 0F));
        body.addOrReplaceChild("coil_0_11",
                CubeListBuilder.create()
                        .texOffs(0, 143).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(390, 264).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(434, 122).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(-3.94707F, -10F, -65.8819F, 0F, -6.2233F, 0F));
        body.addOrReplaceChild("coil_0_12",
                CubeListBuilder.create()
                        .texOffs(102, 143).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(0, 280).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(204, 143).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(20.0819F, -10F, -62.8707F, 0F, -6.5924F, 0F));
        body.addOrReplaceChild("coil_0_13",
                CubeListBuilder.create()
                        .texOffs(268, 143).addBox(-15.6774F, 2F, -10F, 31F, 1F, 20F)
                        .texOffs(78, 280).addBox(-15.6774F, -4F, -4F, 31F, 8F, 8F)
                        .texOffs(370, 143).addBox(-15.6774F, -10F, 2F, 31F, 20F, 1F),
                PartPose.offsetAndRotation(41.4071F, -10F, -51.395F, 0F, -6.9614F, 0F));
        body.addOrReplaceChild("coil_1_0",
                CubeListBuilder.create()
                        .texOffs(0, 164).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(434, 143).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(90, 164).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(-35.7083F, -9F, -12.9968F, 0F, -5.0615F, 0F));
        body.addOrReplaceChild("coil_1_1",
                CubeListBuilder.create()
                        .texOffs(148, 164).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(238, 164).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(312, 164).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(-24.2221F, -9F, -29.2795F, 0F, -5.592F, 0F));
        body.addOrReplaceChild("coil_1_2",
                CubeListBuilder.create()
                        .texOffs(370, 164).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(0, 184).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(74, 184).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(-6.07549F, -9F, -37.5112F, 0F, -6.1226F, 0F));
        body.addOrReplaceChild("coil_1_3",
                CubeListBuilder.create()
                        .texOffs(132, 184).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(222, 184).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(296, 184).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(13.7417F, -9F, -35.4283F, 0F, -6.6532F, 0F));
        body.addOrReplaceChild("coil_1_4",
                CubeListBuilder.create()
                        .texOffs(354, 184).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(0, 204).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(444, 184).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(29.7804F, -9F, -23.6036F, 0F, -7.1838F, 0F));
        body.addOrReplaceChild("coil_1_5",
                CubeListBuilder.create()
                        .texOffs(74, 204).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(164, 204).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(238, 204).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(37.6302F, -9F, -5.28858F, 0F, -7.7144F, 0F));
        body.addOrReplaceChild("coil_1_6",
                CubeListBuilder.create()
                        .texOffs(296, 204).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(386, 204).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(0, 224).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(35.1327F, -9F, 14.4807F, 0F, -8.2449F, 0F));
        body.addOrReplaceChild("coil_1_7",
                CubeListBuilder.create()
                        .texOffs(58, 224).addBox(-13.581F, -1F, -9F, 27F, 2F, 18F)
                        .texOffs(148, 224).addBox(-13.581F, -5F, -5F, 27F, 10F, 10F)
                        .texOffs(222, 224).addBox(-13.581F, -9F, -1F, 27F, 18F, 2F),
                PartPose.offsetAndRotation(22.9748F, -9F, 30.2681F, 0F, -8.7755F, 0F));
        body.addOrReplaceChild("coil_1_8",
                CubeListBuilder.create()
                        .texOffs(156, 280).addBox(-13.581F, 0.35F, -7.65F, 27F, 1F, 15F)
                        .texOffs(208, 296).addBox(-13.581F, -3.65F, -3.65F, 27F, 7F, 7F)
                        .texOffs(240, 280).addBox(-13.581F, -7.65F, 0.35F, 27F, 15F, 1F),
                PartPose.offsetAndRotation(4.49935F, -7.65F, 37.7327F, 0F, -9.3061F, 0F));
        body.addOrReplaceChild("coil_1_9",
                CubeListBuilder.create()
                        .texOffs(276, 296).addBox(-13.581F, 1.7F, -6.3F, 27F, 1F, 13F)
                        .texOffs(120, 339).addBox(-13.581F, -2.3F, -2.3F, 27F, 5F, 5F)
                        .texOffs(356, 296).addBox(-13.581F, -6.3F, 1.7F, 27F, 13F, 1F),
                PartPose.offsetAndRotation(-15.2133F, -6.3F, 34.8218F, 0F, -9.8367F, 0F));
        body.addOrReplaceChild("coil_2_0",
                CubeListBuilder.create()
                        .texOffs(412, 296).addBox(-10.6995F, 1.5F, -6.5F, 21F, 1F, 13F)
                        .texOffs(184, 339).addBox(-10.6995F, -2.5F, -2.5F, 21F, 5F, 5F)
                        .texOffs(0, 311).addBox(-10.6995F, -6.5F, 1.5F, 21F, 13F, 1F),
                PartPose.offsetAndRotation(14.0954F, -18.5F, 5.1303F, 0F, -1.9199F, 0F));
        body.addOrReplaceChild("coil_2_1",
                CubeListBuilder.create()
                        .texOffs(44, 311).addBox(-10.6995F, 1.5F, -6.5F, 21F, 1F, 13F)
                        .texOffs(236, 339).addBox(-10.6995F, -2.5F, -2.5F, 21F, 5F, 5F)
                        .texOffs(112, 311).addBox(-10.6995F, -6.5F, 1.5F, 21F, 13F, 1F),
                PartPose.offsetAndRotation(3.88229F, -18.5F, 14.4889F, 0F, -2.8798F, 0F));
        body.addOrReplaceChild("coil_2_2",
                CubeListBuilder.create()
                        .texOffs(156, 311).addBox(-10.6995F, 1.5F, -6.5F, 21F, 1F, 13F)
                        .texOffs(288, 339).addBox(-10.6995F, -2.5F, -2.5F, 21F, 5F, 5F)
                        .texOffs(224, 311).addBox(-10.6995F, -6.5F, 1.5F, 21F, 13F, 1F),
                PartPose.offsetAndRotation(-9.64181F, -18.5F, 11.4907F, 0F, -3.8397F, 0F));
        body.addOrReplaceChild("coil_2_3",
                CubeListBuilder.create()
                        .texOffs(268, 311).addBox(-10.6995F, 1.5F, -6.5F, 21F, 1F, 13F)
                        .texOffs(340, 339).addBox(-10.6995F, -2.5F, -2.5F, 21F, 5F, 5F)
                        .texOffs(336, 311).addBox(-10.6995F, -6.5F, 1.5F, 21F, 13F, 1F),
                PartPose.offsetAndRotation(-14.9429F, -18.5F, -1.30734F, 0F, -4.7997F, 0F));
        body.addOrReplaceChild("coil_2_4",
                CubeListBuilder.create()
                        .texOffs(380, 311).addBox(-10.6995F, -1.525F, -5.525F, 21F, 3F, 11F)
                        .texOffs(444, 311).addBox(-10.6995F, -3.525F, -3.525F, 21F, 7F, 7F)
                        .texOffs(0, 325).addBox(-10.6995F, -5.525F, -1.525F, 21F, 11F, 3F),
                PartPose.offsetAndRotation(-7.5F, -17.525F, -12.9904F, 0F, -5.7596F, 0F));
        body.addOrReplaceChild("coil_2_5",
                CubeListBuilder.create()
                        .texOffs(392, 339).addBox(-10.6995F, -0.55F, -4.55F, 21F, 1F, 9F)
                        .texOffs(452, 339).addBox(-10.6995F, -2.55F, -2.55F, 21F, 5F, 5F)
                        .texOffs(0, 351).addBox(-10.6995F, -4.55F, -0.55F, 21F, 9F, 1F),
                PartPose.offsetAndRotation(6.33927F, -16.55F, -13.5946F, 0F, -6.7195F, 0F));
        PartDefinition neck0 = body.addOrReplaceChild("neck_0",
                CubeListBuilder.create()
                        .texOffs(180, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(37.4227F, -21F, 6.59863F, -0.34907F, -2.2689F, 0F));
        PartDefinition neckB0 = neck0.addOrReplaceChild("neck_b_0",
                CubeListBuilder.create()
                        .texOffs(104, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head0 = neckB0.addOrReplaceChild("head_0",
                CubeListBuilder.create()
                        .texOffs(460, 164).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(480, 224).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(490, 244).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(44, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head0.addOrReplaceChild("jaw_0",
                CubeListBuilder.create()
                        .texOffs(468, 264).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(68, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head0.addOrReplaceChild("eye_0_left",
                CubeListBuilder.create()
                        .texOffs(500, 311).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head0.addOrReplaceChild("lid_0_left",
                CubeListBuilder.create()
                        .texOffs(62, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head0.addOrReplaceChild("eye_0_right",
                CubeListBuilder.create()
                        .texOffs(276, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head0.addOrReplaceChild("lid_0_right",
                CubeListBuilder.create()
                        .texOffs(78, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_0",
                CubeListBuilder.create()
                        .texOffs(430, 325).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(508, 0).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(40.3162F, -18F, 17.3875F));
        PartDefinition neck1 = body.addOrReplaceChild("neck_1",
                CubeListBuilder.create()
                        .texOffs(232, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(37.856F, -21F, 54.064F, -0.34907F, -2.1118F, 0F));
        PartDefinition neckB1 = neck1.addOrReplaceChild("neck_b_1",
                CubeListBuilder.create()
                        .texOffs(152, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head1 = neckB1.addOrReplaceChild("head_1",
                CubeListBuilder.create()
                        .texOffs(460, 204).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(472, 280).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(94, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(112, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head1.addOrReplaceChild("jaw_1",
                CubeListBuilder.create()
                        .texOffs(296, 280).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(94, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head1.addOrReplaceChild("eye_1_left",
                CubeListBuilder.create()
                        .texOffs(288, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head1.addOrReplaceChild("lid_1_left",
                CubeListBuilder.create()
                        .texOffs(130, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head1.addOrReplaceChild("eye_1_right",
                CubeListBuilder.create()
                        .texOffs(300, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head1.addOrReplaceChild("lid_1_right",
                CubeListBuilder.create()
                        .texOffs(146, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_1",
                CubeListBuilder.create()
                        .texOffs(454, 325).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(508, 78).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(32.5011F, -20F, 63.2097F));
        PartDefinition neck2 = body.addOrReplaceChild("neck_2",
                CubeListBuilder.create()
                        .texOffs(284, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(-6.59863F, -21F, 37.4227F, -0.34907F, -2.8972F, 0F));
        PartDefinition neckB2 = neck2.addOrReplaceChild("neck_b_2",
                CubeListBuilder.create()
                        .texOffs(200, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head2 = neckB2.addOrReplaceChild("head_2",
                CubeListBuilder.create()
                        .texOffs(280, 224).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(480, 296).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(162, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(180, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head2.addOrReplaceChild("jaw_2",
                CubeListBuilder.create()
                        .texOffs(340, 280).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(120, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head2.addOrReplaceChild("eye_2_left",
                CubeListBuilder.create()
                        .texOffs(312, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head2.addOrReplaceChild("lid_2_left",
                CubeListBuilder.create()
                        .texOffs(198, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head2.addOrReplaceChild("eye_2_right",
                CubeListBuilder.create()
                        .texOffs(324, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head2.addOrReplaceChild("lid_2_right",
                CubeListBuilder.create()
                        .texOffs(214, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_2",
                CubeListBuilder.create()
                        .texOffs(478, 325).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(506, 101).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-17.5194F, -18F, 39.5678F));
        PartDefinition neck3 = body.addOrReplaceChild("neck_3",
                CubeListBuilder.create()
                        .texOffs(336, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(-54.064F, -21F, 37.856F, -0.34907F, -4.6251F, 0F));
        PartDefinition neckB3 = neck3.addOrReplaceChild("neck_b_3",
                CubeListBuilder.create()
                        .texOffs(248, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head3 = neckB3.addOrReplaceChild("head_3",
                CubeListBuilder.create()
                        .texOffs(330, 224).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(48, 325).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(230, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(248, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head3.addOrReplaceChild("jaw_3",
                CubeListBuilder.create()
                        .texOffs(384, 280).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(146, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head3.addOrReplaceChild("eye_3_left",
                CubeListBuilder.create()
                        .texOffs(336, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head3.addOrReplaceChild("lid_3_left",
                CubeListBuilder.create()
                        .texOffs(266, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head3.addOrReplaceChild("eye_3_right",
                CubeListBuilder.create()
                        .texOffs(348, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head3.addOrReplaceChild("lid_3_right",
                CubeListBuilder.create()
                        .texOffs(282, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_3",
                CubeListBuilder.create()
                        .texOffs(0, 339).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(506, 122).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-64.291F, -20F, 31.744F));
        PartDefinition neck4 = body.addOrReplaceChild("neck_4",
                CubeListBuilder.create()
                        .texOffs(388, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(-37.4227F, -21F, -6.59863F, -0.34907F, -4.468F, 0F));
        PartDefinition neckB4 = neck4.addOrReplaceChild("neck_b_4",
                CubeListBuilder.create()
                        .texOffs(296, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head4 = neckB4.addOrReplaceChild("head_4",
                CubeListBuilder.create()
                        .texOffs(380, 224).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(80, 325).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(298, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(316, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head4.addOrReplaceChild("jaw_4",
                CubeListBuilder.create()
                        .texOffs(428, 280).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(172, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head4.addOrReplaceChild("eye_4_left",
                CubeListBuilder.create()
                        .texOffs(360, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head4.addOrReplaceChild("lid_4_left",
                CubeListBuilder.create()
                        .texOffs(334, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head4.addOrReplaceChild("eye_4_right",
                CubeListBuilder.create()
                        .texOffs(372, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head4.addOrReplaceChild("lid_4_right",
                CubeListBuilder.create()
                        .texOffs(350, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_4",
                CubeListBuilder.create()
                        .texOffs(24, 339).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(508, 143).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-40.3162F, -18F, -17.3875F));
        PartDefinition neck5 = body.addOrReplaceChild("neck_5",
                CubeListBuilder.create()
                        .texOffs(440, 0).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(-37.856F, -21F, -54.064F, -0.34907F, -5.2534F, 0F));
        PartDefinition neckB5 = neck5.addOrReplaceChild("neck_b_5",
                CubeListBuilder.create()
                        .texOffs(344, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head5 = neckB5.addOrReplaceChild("head_5",
                CubeListBuilder.create()
                        .texOffs(430, 224).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(112, 325).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(366, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(384, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head5.addOrReplaceChild("jaw_5",
                CubeListBuilder.create()
                        .texOffs(0, 296).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(198, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head5.addOrReplaceChild("eye_5_left",
                CubeListBuilder.create()
                        .texOffs(384, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head5.addOrReplaceChild("lid_5_left",
                CubeListBuilder.create()
                        .texOffs(402, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head5.addOrReplaceChild("eye_5_right",
                CubeListBuilder.create()
                        .texOffs(396, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head5.addOrReplaceChild("lid_5_right",
                CubeListBuilder.create()
                        .texOffs(418, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_5",
                CubeListBuilder.create()
                        .texOffs(48, 339).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(502, 184).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-32.5011F, -20F, -63.2097F));
        PartDefinition neck6 = body.addOrReplaceChild("neck_6",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(6.59863F, -21F, -37.4227F, -0.34907F, -6.9813F, 0F));
        PartDefinition neckB6 = neck6.addOrReplaceChild("neck_b_6",
                CubeListBuilder.create()
                        .texOffs(392, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head6 = neckB6.addOrReplaceChild("head_6",
                CubeListBuilder.create()
                        .texOffs(0, 244).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(144, 325).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(434, 351).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(452, 351).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head6.addOrReplaceChild("jaw_6",
                CubeListBuilder.create()
                        .texOffs(44, 296).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(224, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head6.addOrReplaceChild("eye_6_left",
                CubeListBuilder.create()
                        .texOffs(408, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head6.addOrReplaceChild("lid_6_left",
                CubeListBuilder.create()
                        .texOffs(470, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head6.addOrReplaceChild("eye_6_right",
                CubeListBuilder.create()
                        .texOffs(420, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head6.addOrReplaceChild("lid_6_right",
                CubeListBuilder.create()
                        .texOffs(486, 351).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_6",
                CubeListBuilder.create()
                        .texOffs(72, 339).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(506, 184).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(17.5194F, -18F, -39.5678F));
        PartDefinition neck7 = body.addOrReplaceChild("neck_7",
                CubeListBuilder.create()
                        .texOffs(52, 52).addBox(-5F, -8F, -14F, 10F, 10F, 16F),
                PartPose.offsetAndRotation(54.064F, -21F, -37.856F, -0.34907F, -6.8242F, 0F));
        PartDefinition neckB7 = neck7.addOrReplaceChild("neck_b_7",
                CubeListBuilder.create()
                        .texOffs(440, 52).addBox(-4.5F, -5F, -13F, 9F, 9F, 15F),
                PartPose.offsetAndRotation(0F, -3F, -13F, 0.38397F, 0.24435F, 0F));
        PartDefinition head7 = neckB7.addOrReplaceChild("head_7",
                CubeListBuilder.create()
                        .texOffs(50, 244).addBox(-6F, -5F, -12F, 12F, 7F, 13F)
                        .texOffs(176, 325).addBox(-4F, -4F, -19F, 8F, 5F, 8F)
                        .texOffs(0, 361).addBox(-6.5F, -6F, -7F, 2F, 3F, 7F)
                        .texOffs(18, 361).addBox(4.5F, -6F, -7F, 2F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.13963F, 0F, 0F));
        head7.addOrReplaceChild("jaw_7",
                CubeListBuilder.create()
                        .texOffs(88, 296).addBox(-5F, 0F, -11F, 10F, 3F, 12F)
                        .texOffs(250, 361).addBox(-3F, 0F, -17F, 6F, 2F, 7F),
                PartPose.offset(0F, 2F, -1F));
        head7.addOrReplaceChild("eye_7_left",
                CubeListBuilder.create()
                        .texOffs(432, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head7.addOrReplaceChild("lid_7_left",
                CubeListBuilder.create()
                        .texOffs(36, 361).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(6.2F, -2.5F, -8F));
        head7.addOrReplaceChild("eye_7_right",
                CubeListBuilder.create()
                        .texOffs(444, 361).addBox(-0.6F, -1.5F, -2.5F, 1F, 3F, 5F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        head7.addOrReplaceChild("lid_7_right",
                CubeListBuilder.create()
                        .texOffs(52, 361).addBox(-0.9F, -2F, -3F, 2F, 4F, 6F),
                PartPose.offset(-6.2F, -2.5F, -8F));
        body.addOrReplaceChild("apple_7",
                CubeListBuilder.create()
                        .texOffs(96, 339).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                        .texOffs(508, 244).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(64.291F, -20F, -31.744F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
