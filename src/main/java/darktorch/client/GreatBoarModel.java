package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatBoarModel extends EntityModel<LivingEntityRenderState> {
    public GreatBoarModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -9F, -14F, 18F, 17F, 19F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("rump",
                CubeListBuilder.create().texOffs(74, 0).addBox(-7F, -6.5F, -8.5F, 14F, 13F, 17F),
                PartPose.offsetAndRotation(0F, 0F, 10F, -0.10472F, 0F, 0F));
        body.addOrReplaceChild("withers",
                CubeListBuilder.create().texOffs(136, 0).addBox(-7F, -3.5F, -8.5F, 14F, 7F, 17F),
                PartPose.offsetAndRotation(0F, -7F, -5F, -0.17453F, 0F, 0F));
        PartDefinition crest = body.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(198, 0).addBox(-4F, -4F, 0F, 8F, 6F, 15F),
                PartPose.offsetAndRotation(0F, -9F, -12F, -0.20944F, 0F, 0F));
        crest.addOrReplaceChild("hackles",
                CubeListBuilder.create().texOffs(0, 36).addBox(-2.5F, -2F, 0F, 5F, 4F, 13F),
                PartPose.offsetAndRotation(0F, -2F, 6F, -0.12217F, 0F, 0F));
        crest.addOrReplaceChild("ridge0",
                CubeListBuilder.create().texOffs(36, 36).addBox(-3F, -2F, -1.5F, 6F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 2F, -0.66323F, 0F, 0F));
        crest.addOrReplaceChild("ridge1",
                CubeListBuilder.create().texOffs(54, 36).addBox(-2.5F, -2F, -1.5F, 5F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -2.55F, 5F, -0.66323F, 0F, 0F));
        crest.addOrReplaceChild("ridge2",
                CubeListBuilder.create().texOffs(70, 36).addBox(-2F, -2F, -1.5F, 4F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -2.1F, 8F, -0.66323F, 0F, 0F));
        crest.addOrReplaceChild("ridge3",
                CubeListBuilder.create().texOffs(84, 36).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -1.65F, 11F, -0.66323F, 0F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(96, 36).addBox(-1F, 0F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -3F, 18F, 0.40143F, 0F, -0.20944F));
        tail.addOrReplaceChild("switchHair",
                CubeListBuilder.create().texOffs(104, 36).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.41888F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(116, 36).addBox(-7F, -6F, -10F, 14F, 13F, 12F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.38397F, 0F, 0F));
        head.addOrReplaceChild("bridge",
                CubeListBuilder.create().texOffs(168, 36).addBox(-5F, -4.5F, -5F, 10F, 9F, 10F),
                PartPose.offsetAndRotation(0F, 0F, -11F, 0.17453F, 0F, 0F));
        head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(208, 36).addBox(-4F, -3.5F, -3F, 8F, 7F, 6F),
                PartPose.offsetAndRotation(0F, 1F, -16F, 0F, 0F, 0F));
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(0, 61).addBox(-4.5F, -3F, -1F, 9F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 0.6F, -19F, 0F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(22, 61).addBox(-4.5F, -1F, -11F, 9F, 3F, 13F),
                PartPose.offsetAndRotation(0F, 5F, -7F, -0.10472F, 0F, 0F));
        head.addOrReplaceChild("leftEar",
                CubeListBuilder.create().texOffs(66, 61).addBox(-2.5F, -7F, -1F, 5F, 8F, 2F),
                PartPose.offsetAndRotation(5F, -4F, -3F, -0.38397F, 0.45379F, 0.68068F));
        head.addOrReplaceChild("leftBrow",
                CubeListBuilder.create().texOffs(80, 61).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(5.6F, -3.1F, -8.6F, 0.2618F, -0.15708F, -0.31416F));
        head.addOrReplaceChild("leftCheek",
                CubeListBuilder.create().texOffs(100, 61).addBox(-2F, -4F, -4F, 4F, 8F, 8F),
                PartPose.offsetAndRotation(6.2F, 2F, -5F, -0.24435F, 0.15708F, -0.13963F));
        head.addOrReplaceChild("leftRoot",
                CubeListBuilder.create().texOffs(124, 61).addBox(-3F, -1.5F, -2F, 6F, 3F, 4F),
                PartPose.offsetAndRotation(4F, 3.7F, -14F, 0F, 0.38397F, 0.22689F));
        head.addOrReplaceChild("leftFang",
                CubeListBuilder.create().texOffs(144, 61).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(7F, 4.6F, -15.3F, 0.24435F, 0F, 0.47124F));
        head.addOrReplaceChild("leftPoint",
                CubeListBuilder.create().texOffs(156, 61).addBox(-1F, -7F, -1F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(9F, -0.1F, -16.5F, -0.22689F, 0F, -0.17453F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore",
                CubeListBuilder.create().texOffs(164, 61).addBox(-3F, -4F, -4F, 6F, 11F, 8F),
                PartPose.offsetAndRotation(7F, 2F, -8F, 0F, 0F, 0F));
        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin",
                CubeListBuilder.create().texOffs(192, 61).addBox(-2F, -1F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        leftForeShin.addOrReplaceChild("leftForeHoof",
                CubeListBuilder.create().texOffs(208, 61).addBox(-2.5F, -1F, -3F, 5F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind",
                CubeListBuilder.create().texOffs(0, 80).addBox(-3F, -4F, -4F, 6F, 11F, 8F),
                PartPose.offsetAndRotation(5.6F, 2F, 12F, 0F, 0F, 0F));
        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin",
                CubeListBuilder.create().texOffs(28, 80).addBox(-2F, -1F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        leftHindShin.addOrReplaceChild("leftHindHoof",
                CubeListBuilder.create().texOffs(44, 80).addBox(-2.5F, -1F, -3F, 5F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        head.addOrReplaceChild("rightEar",
                CubeListBuilder.create().texOffs(66, 80).addBox(-2.5F, -7F, -1F, 5F, 8F, 2F),
                PartPose.offsetAndRotation(-5F, -4F, -3F, -0.38397F, -0.45379F, -0.68068F));
        head.addOrReplaceChild("rightBrow",
                CubeListBuilder.create().texOffs(80, 80).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F),
                PartPose.offsetAndRotation(-5.6F, -3.1F, -8.6F, 0.2618F, 0.15708F, 0.31416F));
        head.addOrReplaceChild("rightCheek",
                CubeListBuilder.create().texOffs(100, 80).addBox(-2F, -4F, -4F, 4F, 8F, 8F),
                PartPose.offsetAndRotation(-6.2F, 2F, -5F, -0.24435F, -0.15708F, 0.13963F));
        head.addOrReplaceChild("rightRoot",
                CubeListBuilder.create().texOffs(124, 80).addBox(-3F, -1.5F, -2F, 6F, 3F, 4F),
                PartPose.offsetAndRotation(-4F, 3.7F, -14F, 0F, -0.38397F, -0.22689F));
        head.addOrReplaceChild("rightFang",
                CubeListBuilder.create().texOffs(144, 80).addBox(-1.5F, -5F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-7F, 4.6F, -15.3F, 0.24435F, 0F, -0.47124F));
        head.addOrReplaceChild("rightPoint",
                CubeListBuilder.create().texOffs(156, 80).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(-9F, -0.1F, -16.5F, -0.22689F, 0F, 0.17453F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore",
                CubeListBuilder.create().texOffs(164, 80).addBox(-3F, -4F, -4F, 6F, 11F, 8F),
                PartPose.offsetAndRotation(-7F, 2F, -8F, 0F, 0F, 0F));
        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin",
                CubeListBuilder.create().texOffs(192, 80).addBox(-2F, -1F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        rightForeShin.addOrReplaceChild("rightForeHoof",
                CubeListBuilder.create().texOffs(208, 80).addBox(-2.5F, -1F, -3F, 5F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind",
                CubeListBuilder.create().texOffs(0, 99).addBox(-3F, -4F, -4F, 6F, 11F, 8F),
                PartPose.offsetAndRotation(-5.6F, 2F, 12F, 0F, 0F, 0F));
        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin",
                CubeListBuilder.create().texOffs(28, 99).addBox(-2F, -1F, -2F, 4F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        rightHindShin.addOrReplaceChild("rightHindHoof",
                CubeListBuilder.create().texOffs(44, 99).addBox(-2.5F, -1F, -3F, 5F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition lance = body.addOrReplaceChild("lance",
                CubeListBuilder.create().texOffs(66, 99).addBox(-1F, -11F, -1F, 2F, 11F, 2F),
                PartPose.offsetAndRotation(6F, -6F, -3F, -0.57596F, 0F, 0.55851F));
        lance.addOrReplaceChild("lanceBand",
                CubeListBuilder.create().texOffs(74, 99).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -9.2F, 0F, 0F, 0F, 0F));
        PartDefinition shard = body.addOrReplaceChild("shard",
                CubeListBuilder.create().texOffs(86, 99).addBox(-1F, -7F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-7F, -5F, -8F, -0.38397F, 0F, -0.48869F));
        shard.addOrReplaceChild("shardBand",
                CubeListBuilder.create().texOffs(94, 99).addBox(-1.5F, -1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -5.2F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("vine",
                CubeListBuilder.create().texOffs(106, 99).addBox(-0.5F, -1F, -6.5F, 1F, 2F, 13F),
                PartPose.offsetAndRotation(9F, -4F, -2F, -0.54105F, 0F, 0F));
        body.addOrReplaceChild("thorn",
                CubeListBuilder.create().texOffs(134, 99).addBox(-0.5F, -2.5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(9.2F, -5F, -4F, 0.45379F, 0F, 0F));
        PartDefinition twig = body.addOrReplaceChild("twig",
                CubeListBuilder.create().texOffs(138, 99).addBox(-0.5F, -8F, -0.5F, 1F, 9F, 1F),
                PartPose.offsetAndRotation(6F, -5F, 9F, -0.50615F, 0F, 0.33161F));
        twig.addOrReplaceChild("fork",
                CubeListBuilder.create().texOffs(142, 99).addBox(-0.5F, -4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -5F, 0F, 1.0821F, 0F, -0.22689F));
        body.addOrReplaceChild("briar",
                CubeListBuilder.create().texOffs(146, 99).addBox(-0.5F, -1F, -7F, 1F, 2F, 14F),
                PartPose.offsetAndRotation(-8.9F, -4F, -5F, 0.48869F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
