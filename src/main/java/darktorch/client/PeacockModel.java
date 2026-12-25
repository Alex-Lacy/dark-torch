package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PeacockModel extends EntityModel<LivingEntityRenderState> {
    public PeacockModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 133).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 7.0F, 12.0F),
            PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("breast", CubeListBuilder.create()
            .texOffs(92, 170).addBox(-3.0F, -4.0F, -3.4F, 6.0F, 8.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.20944F, 0.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(116, 170).addBox(-1.5F, -8.0F, -2.0F, 3.0F, 9.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, -2.0F, -5.0F, 0.20944F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(206, 170).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.20944F, 0.0F, 0.0F));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
            .texOffs(18, 187).addBox(-1.0F, -0.5F, -3.0F, 2.0F, 1.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -2.8F, 0.15708F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(40, 187).addBox(-0.97F, 0.05F, -2.0F, 2.0F, 1.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.52F, -2.7F, 0.15708F, 0.0F, 0.0F));
        head.addOrReplaceChild("leftCrest", CubeListBuilder.create()
            .texOffs(28, 187).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(48, 187).addBox(-0.55F, -4.0F, -0.56F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.62F, -1.6F, 0.5F, -0.38397F, 0.0F, 0.57596F));
        body.addOrReplaceChild("leftWing", CubeListBuilder.create()
            .texOffs(130, 170).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 8.0F)
            .texOffs(170, 170).addBox(-0.95F, 1.13F, 2.0F, 2.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(3.3F, -1.0F, -3.0F, 0.13963F, 0.0F, 0.0F));
        PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(232, 170).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(1.8F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("leftShank", CubeListBuilder.create()
            .texOffs(224, 170).addBox(-0.5F, -0.08F, -0.5F, 1.0F, 5.0F, 1.0F)
            .texOffs(240, 170).addBox(-0.55F, 4.01F, -2.6F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("rightCrest", CubeListBuilder.create()
            .texOffs(32, 187).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(52, 187).addBox(-0.55F, -4.0F, -0.56F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(-0.62F, -1.6F, 0.5F, -0.38397F, 0.0F, -0.57596F));
        body.addOrReplaceChild("rightWing", CubeListBuilder.create()
            .texOffs(150, 170).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 8.0F)
            .texOffs(188, 170).addBox(-0.95F, 1.13F, 2.0F, 2.0F, 3.0F, 7.0F),
            PartPose.offsetAndRotation(-3.3F, -1.0F, -3.0F, 0.13963F, 0.0F, 0.0F));
        PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offsetAndRotation(-1.8F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("rightShank", CubeListBuilder.create()
            .texOffs(228, 170).addBox(-0.5F, -0.08F, -0.5F, 1.0F, 5.0F, 1.0F)
            .texOffs(8, 187).addBox(-0.55F, 4.01F, -2.6F, 1.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("middleCrest", CubeListBuilder.create()
            .texOffs(36, 187).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(56, 187).addBox(-0.55F, -4.0F, -0.56F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, -1.6F, 0.5F, -0.38397F, 0.0F, 0.0F));
        PartDefinition train = body.addOrReplaceChild("train", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, -0.5F, 4.0F, -0.2618F, 0.0F, 0.0F));
        train.addOrReplaceChild("eye0", CubeListBuilder.create()
            .texOffs(124, 108).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 23.0F),
            PartPose.offsetAndRotation(-0.677F, 0.936F, 0.0F, 0.0F, -0.09495F, 0.0F));
        train.addOrReplaceChild("eye1", CubeListBuilder.create()
            .texOffs(128, 82).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 24.0F),
            PartPose.offsetAndRotation(-0.587F, 0.819F, 0.0F, 0.0F, -0.08308F, 0.0F));
        train.addOrReplaceChild("eye2", CubeListBuilder.create()
            .texOffs(190, 82).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 24.0F),
            PartPose.offsetAndRotation(-0.497F, 0.702F, 0.0F, 0.0F, -0.07121F, 0.0F));
        train.addOrReplaceChild("eye3", CubeListBuilder.create()
            .texOffs(66, 55).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 25.0F),
            PartPose.offsetAndRotation(-0.407F, 0.585F, 0.0F, 0.0F, -0.05934F, 0.0F));
        train.addOrReplaceChild("eye4", CubeListBuilder.create()
            .texOffs(130, 55).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 25.0F),
            PartPose.offsetAndRotation(-0.317F, 0.468F, 0.0F, 0.0F, -0.04747F, 0.0F));
        train.addOrReplaceChild("eye5", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 26.0F),
            PartPose.offsetAndRotation(-0.227F, 0.351F, 0.0F, 0.0F, -0.0356F, 0.0F));
        train.addOrReplaceChild("eye6", CubeListBuilder.create()
            .texOffs(66, 28).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 26.0F),
            PartPose.offsetAndRotation(-0.137F, 0.234F, 0.0F, 0.0F, -0.02374F, 0.0F));
        train.addOrReplaceChild("eye7", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 27.0F),
            PartPose.offsetAndRotation(-0.047F, 0.117F, 0.0F, 0.0F, -0.01187F, 0.0F));
        train.addOrReplaceChild("eye8", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 27.0F),
            PartPose.offsetAndRotation(0.043F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        train.addOrReplaceChild("eye9", CubeListBuilder.create()
            .texOffs(136, 0).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 27.0F),
            PartPose.offsetAndRotation(0.133F, 0.143F, 0.0F, 0.0F, 0.01187F, 0.0F));
        train.addOrReplaceChild("eye10", CubeListBuilder.create()
            .texOffs(132, 28).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 26.0F),
            PartPose.offsetAndRotation(0.223F, 0.286F, 0.0F, 0.0F, 0.02374F, 0.0F));
        train.addOrReplaceChild("eye11", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 26.0F),
            PartPose.offsetAndRotation(0.313F, 0.429F, 0.0F, 0.0F, 0.0356F, 0.0F));
        train.addOrReplaceChild("eye12", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 25.0F),
            PartPose.offsetAndRotation(0.403F, 0.572F, 0.0F, 0.0F, 0.04747F, 0.0F));
        train.addOrReplaceChild("eye13", CubeListBuilder.create()
            .texOffs(64, 82).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 25.0F),
            PartPose.offsetAndRotation(0.493F, 0.715F, 0.0F, 0.0F, 0.05934F, 0.0F));
        train.addOrReplaceChild("eye14", CubeListBuilder.create()
            .texOffs(0, 108).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 24.0F),
            PartPose.offsetAndRotation(0.583F, 0.858F, 0.0F, 0.0F, 0.07121F, 0.0F));
        train.addOrReplaceChild("eye15", CubeListBuilder.create()
            .texOffs(62, 108).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 24.0F),
            PartPose.offsetAndRotation(0.673F, 1.001F, 0.0F, 0.0F, 0.08308F, 0.0F));
        train.addOrReplaceChild("eye16", CubeListBuilder.create()
            .texOffs(184, 108).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 23.0F),
            PartPose.offsetAndRotation(0.763F, 1.144F, 0.0F, 0.0F, 0.09495F, 0.0F));
        train.addOrReplaceChild("cover0", CubeListBuilder.create()
            .texOffs(144, 152).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(-0.592F, -0.575F, 0.1F, 0.0F, -0.10385F, 0.0F));
        train.addOrReplaceChild("cover1", CubeListBuilder.create()
            .texOffs(190, 152).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(-0.482F, -0.7F, 0.1F, 0.0F, -0.08308F, 0.0F));
        train.addOrReplaceChild("cover2", CubeListBuilder.create()
            .texOffs(188, 133).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 17.0F),
            PartPose.offsetAndRotation(-0.372F, -0.825F, 0.1F, 0.0F, -0.06231F, 0.0F));
        train.addOrReplaceChild("cover3", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 17.0F),
            PartPose.offsetAndRotation(-0.262F, -0.95F, 0.1F, 0.0F, -0.04154F, 0.0F));
        train.addOrReplaceChild("cover4", CubeListBuilder.create()
            .texOffs(38, 133).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 18.0F),
            PartPose.offsetAndRotation(-0.152F, -1.075F, 0.1F, 0.0F, -0.02077F, 0.0F));
        train.addOrReplaceChild("cover5", CubeListBuilder.create()
            .texOffs(88, 133).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 18.0F),
            PartPose.offsetAndRotation(-0.042F, -1.2F, 0.1F, 0.0F, 0.0F, 0.0F));
        train.addOrReplaceChild("cover6", CubeListBuilder.create()
            .texOffs(138, 133).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 18.0F),
            PartPose.offsetAndRotation(0.068F, -1.045F, 0.1F, 0.0F, 0.02077F, 0.0F));
        train.addOrReplaceChild("cover7", CubeListBuilder.create()
            .texOffs(48, 152).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 17.0F),
            PartPose.offsetAndRotation(0.178F, -0.89F, 0.1F, 0.0F, 0.04154F, 0.0F));
        train.addOrReplaceChild("cover8", CubeListBuilder.create()
            .texOffs(96, 152).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 17.0F),
            PartPose.offsetAndRotation(0.288F, -0.735F, 0.1F, 0.0F, 0.06231F, 0.0F));
        train.addOrReplaceChild("cover9", CubeListBuilder.create()
            .texOffs(0, 170).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0.398F, -0.58F, 0.1F, 0.0F, 0.08308F, 0.0F));
        train.addOrReplaceChild("cover10", CubeListBuilder.create()
            .texOffs(46, 170).addBox(-3.5F, -0.5F, 0.0F, 7.0F, 1.0F, 16.0F),
            PartPose.offsetAndRotation(0.508F, -0.425F, 0.1F, 0.0F, 0.10385F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
