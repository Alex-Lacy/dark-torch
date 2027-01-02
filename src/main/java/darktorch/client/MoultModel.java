package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MoultModel extends EntityModel<LivingEntityRenderState> {
    public MoultModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition husk = root.addOrReplaceChild("husk", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition skin = husk.addOrReplaceChild("skin", CubeListBuilder.create()
            .texOffs(24, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition mask = skin.addOrReplaceChild("mask", CubeListBuilder.create()
            .texOffs(0, 15).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F))
            .texOffs(30, 28).addBox(-4.0F, -8.5F, -3.5F, 8.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.44F, 0.0F)),
            PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftRibs = skin.addOrReplaceChild("leftRibs", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 12.0F, 3.0F, new CubeDeformation(-0.44F, 0.0F, 0.0F))
            .texOffs(42, 0).addBox(-3.0F, 0.0F, 2.5F, 3.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(3.95F, -12.0F, -1.5F, 0.0F, 0.22689F, 0.0F));
        PartDefinition leftShell = mask.addOrReplaceChild("leftShell", CubeListBuilder.create()
            .texOffs(8, 0).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 7.0F, new CubeDeformation(-0.44F, 0.0F, 0.0F))
            .texOffs(54, 0).addBox(-3.0F, 0.0F, 6.5F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F))
            .texOffs(30, 23).addBox(-3.0F, -0.47F, 3.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F, -0.44F, 0.0F)),
            PartPose.offsetAndRotation(3.95F, -8.0F, -3.5F, 0.0F, 0.15708F, 0.0F));
        leftRibs.addOrReplaceChild("leftCurl", CubeListBuilder.create()
            .texOffs(50, 0).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(-2.97F, 0.0F, 3.0F, 0.0F, 1.18682F, 0.0F));
        leftShell.addOrReplaceChild("crownCurl", CubeListBuilder.create()
            .texOffs(54, 9).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(-2.97F, 0.0F, 7.0F, 0.0F, 1.32645F, 0.0F));
        PartDefinition leftSleeve = skin.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
            .texOffs(24, 13).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            PartPose.offsetAndRotation(5.5F, -11.0F, 0.0F, 0.10472F, 0.0F, -0.17453F));
        leftSleeve.addOrReplaceChild("leftWrist", CubeListBuilder.create()
            .texOffs(52, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.31416F, 0.0F, 0.08727F));
        PartDefinition leftHip = husk.addOrReplaceChild("leftHip", CubeListBuilder.create()
            .texOffs(36, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, -0.29671F, 0.0F, -0.08727F));
        leftHip.addOrReplaceChild("leftCalf", CubeListBuilder.create()
            .texOffs(18, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.59341F, 0.0F, 0.15708F));
        PartDefinition rightRibs = skin.addOrReplaceChild("rightRibs", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 12.0F, 3.0F, new CubeDeformation(-0.44F, 0.0F, 0.0F))
            .texOffs(42, 0).addBox(0.0F, 0.0F, 2.5F, 3.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(-3.95F, -12.0F, -1.5F, 0.0F, -0.22689F, 0.0F));
        mask.addOrReplaceChild("rightShell", CubeListBuilder.create()
            .texOffs(8, 0).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 7.0F, new CubeDeformation(-0.44F, 0.0F, 0.0F))
            .texOffs(54, 0).addBox(0.0F, 0.0F, 6.5F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F))
            .texOffs(30, 23).addBox(0.0F, -0.47F, 3.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F, -0.44F, 0.0F)),
            PartPose.offsetAndRotation(-3.95F, -8.0F, -3.5F, 0.0F, -0.15708F, 0.0F));
        rightRibs.addOrReplaceChild("rightCurl", CubeListBuilder.create()
            .texOffs(50, 0).addBox(0.0F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.44F)),
            PartPose.offsetAndRotation(2.97F, 0.0F, 3.0F, 0.0F, -1.18682F, 0.0F));
        PartDefinition rightSleeve = skin.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
            .texOffs(24, 13).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            PartPose.offsetAndRotation(-5.5F, -11.0F, 0.0F, 0.10472F, 0.0F, 0.17453F));
        rightSleeve.addOrReplaceChild("rightWrist", CubeListBuilder.create()
            .texOffs(52, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.31416F, 0.0F, -0.08727F));
        PartDefinition rightHip = husk.addOrReplaceChild("rightHip", CubeListBuilder.create()
            .texOffs(36, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, -0.29671F, 0.0F, 0.08727F));
        rightHip.addOrReplaceChild("rightCalf", CubeListBuilder.create()
            .texOffs(18, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.59341F, 0.0F, -0.15708F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
