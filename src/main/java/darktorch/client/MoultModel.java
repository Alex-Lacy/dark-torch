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
            .texOffs(24, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition mask = skin.addOrReplaceChild("mask", CubeListBuilder.create()
            .texOffs(40, 13).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 1.0F)
            .texOffs(0, 24).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.013F)),
            PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skin.addOrReplaceChild("leftRibs", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 12.0F, 3.0F, new CubeDeformation(0.007F))
            .texOffs(42, 0).addBox(-3.0F, 0.0F, 3.0F, 3.0F, 12.0F, 1.0F, new CubeDeformation(0.022F)),
            PartPose.offsetAndRotation(4.0F, -12.0F, -1.0F, 0.0F, 0.22689F, 0.0F));
        mask.addOrReplaceChild("leftShell", CubeListBuilder.create()
            .texOffs(8, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 8.0F, 7.0F, new CubeDeformation(0.006F))
            .texOffs(0, 15).addBox(-3.0F, 0.0F, 7.0F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.022F))
            .texOffs(52, 22).addBox(-3.0F, 0.0F, 3.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.013F)),
            PartPose.offsetAndRotation(4.0F, -8.0F, -3.0F, 0.0F, 0.15708F, 0.0F));
        PartDefinition leftSleeve = skin.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
            .texOffs(50, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            PartPose.offsetAndRotation(5.5F, -11.0F, 0.0F, 0.10472F, 0.0F, -0.17453F));
        leftSleeve.addOrReplaceChild("leftWrist", CubeListBuilder.create()
            .texOffs(8, 15).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.31416F, 0.0F, 0.08727F));
        PartDefinition leftHip = husk.addOrReplaceChild("leftHip", CubeListBuilder.create()
            .texOffs(24, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, -0.29671F, 0.0F, -0.08727F));
        leftHip.addOrReplaceChild("leftCalf", CubeListBuilder.create()
            .texOffs(40, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F)
            .texOffs(20, 23).addBox(-1.5F, 4.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.025F)),
            PartPose.offsetAndRotation(0.0F, 5.6F, 0.0F, 0.59341F, 0.0F, 0.15708F));
        skin.addOrReplaceChild("rightRibs", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 12.0F, 3.0F, new CubeDeformation(0.007F))
            .texOffs(42, 0).addBox(0.0F, 0.0F, 3.0F, 3.0F, 12.0F, 1.0F, new CubeDeformation(0.022F)),
            PartPose.offsetAndRotation(-4.0F, -12.0F, -1.0F, 0.0F, -0.22689F, 0.0F));
        mask.addOrReplaceChild("rightShell", CubeListBuilder.create()
            .texOffs(8, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 7.0F, new CubeDeformation(0.006F))
            .texOffs(0, 15).addBox(0.0F, 0.0F, 7.0F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.022F))
            .texOffs(52, 22).addBox(1.0F, 0.0F, 3.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.013F)),
            PartPose.offsetAndRotation(-4.0F, -8.0F, -3.0F, 0.0F, -0.15708F, 0.0F));
        PartDefinition rightSleeve = skin.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
            .texOffs(50, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
            PartPose.offsetAndRotation(-5.5F, -11.0F, 0.0F, 0.10472F, 0.0F, 0.17453F));
        rightSleeve.addOrReplaceChild("rightWrist", CubeListBuilder.create()
            .texOffs(8, 15).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.31416F, 0.0F, -0.08727F));
        PartDefinition rightHip = husk.addOrReplaceChild("rightHip", CubeListBuilder.create()
            .texOffs(24, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, -0.29671F, 0.0F, 0.08727F));
        rightHip.addOrReplaceChild("rightCalf", CubeListBuilder.create()
            .texOffs(40, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F)
            .texOffs(20, 23).addBox(-1.5F, 4.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.025F)),
            PartPose.offsetAndRotation(0.0F, 5.6F, 0.0F, 0.59341F, 0.0F, -0.15708F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
