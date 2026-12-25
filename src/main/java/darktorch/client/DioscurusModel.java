package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DioscurusModel extends EntityModel<LivingEntityRenderState> {
    public DioscurusModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition base = root.addOrReplaceChild("base", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightHip = base.addOrReplaceChild("rightHip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -0.95F, -2F, 4F, 7F, 4F)
                .texOffs(16, 0).addBox(-2.5F, -1F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(-2.65F, 0F, 0F, 0.0F, 0.08727F, 0.0F));
        PartDefinition rightKnee = rightHip.addOrReplaceChild("rightKnee", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-2F, 0.05F, -2F, 4F, 7F, 4F)
                .texOffs(52, 0).addBox(-2.1F, -1F, -3F, 4F, 3F, 2F)
                .texOffs(64, 0).addBox(-2.5F, 6F, -4.2F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftHip = base.addOrReplaceChild("leftHip", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-2F, -0.95F, -2F, 4F, 7F, 4F)
                .texOffs(102, 0).addBox(-2.5F, -1F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(2.65F, 0F, 0F, 0.0F, -0.08727F, 0.0F));
        PartDefinition leftKnee = leftHip.addOrReplaceChild("leftKnee", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-2F, 0.05F, -2F, 4F, 7F, 4F)
                .texOffs(16, 11).addBox(-2.1F, -1F, -3F, 4F, 3F, 2F)
                .texOffs(28, 11).addBox(-2.5F, 6F, -4.2F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition body = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(50, 11).addBox(-4F, -9F, -2.5F, 8F, 10F, 5F)
                .texOffs(76, 11).addBox(-5F, -11F, -3F, 10F, 7F, 6F)
                .texOffs(0, 26).addBox(-4.5F, -2F, -3F, 9F, 2F, 6F)
                .texOffs(30, 26).addBox(-3F, -10F, -4F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition sun = body.addOrReplaceChild("sun", CubeListBuilder.create()
                .texOffs(46, 26).addBox(-2F, -2F, -1F, 4F, 4F, 2F)
                .texOffs(58, 26).addBox(-1F, -1F, -1.4F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -7F, -4F, 0.0F, 0.0F, 0.7854F));
        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(64, 26).addBox(-4F, 0F, 0F, 8F, 15F, 1F)
                .texOffs(82, 26).addBox(-4.1F, 0.1F, 0.2F, 2F, 17F, 1F),
                PartPose.offsetAndRotation(0F, -9F, 3F, 0.24435F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(88, 26).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                .texOffs(0, 44).addBox(-3.5F, -4.8F, -3.8F, 7F, 5F, 2F)
                .texOffs(18, 44).addBox(-0.5F, -6.2F, -4F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -11F, 0F, 0.0F, 0.13963F, 0.0F));
        PartDefinition rightWing = head.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(22, 44).addBox(-1F, -5F, -1F, 2F, 6F, 3F)
                .texOffs(32, 44).addBox(-0.5F, -4F, -0.6F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0.43633F, 0.0F, -0.55851F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(44, 44).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F)
                .texOffs(56, 44).addBox(-2.5F, -2F, -3.5F, 5F, 4F, 7F)
                .texOffs(80, 44).addBox(-2F, 1F, -3F, 4F, 2F, 6F),
                PartPose.offsetAndRotation(-6.5F, -9F, 0F, -0.13963F, 0.0F, 0.15708F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(100, 44).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(116, 44).addBox(-1.5F, 4F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.69813F, 0.0F, 0.0F));
        PartDefinition leftWing = head.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-1F, -5F, -1F, 2F, 6F, 3F)
                .texOffs(10, 55).addBox(-0.5F, -4F, -0.6F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(3F, -4F, 0F, 0.43633F, 0.0F, 0.55851F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(22, 55).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F)
                .texOffs(34, 55).addBox(-2.5F, -2F, -3.5F, 5F, 4F, 7F)
                .texOffs(58, 55).addBox(-2F, 1F, -3F, 4F, 2F, 6F),
                PartPose.offsetAndRotation(6.5F, -9F, 0F, -0.13963F, 0.0F, -0.15708F));
        PartDefinition leftElbow = leftArm.addOrReplaceChild("leftElbow", CubeListBuilder.create()
                .texOffs(78, 55).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(94, 55).addBox(-1.5F, 4F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -1.16937F, 0.0F, 0.0F));
        PartDefinition sword = rightElbow.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(106, 55).addBox(-0.5F, -0.5F, -2.8F, 1F, 1F, 7F)
                .texOffs(0, 66).addBox(-3.5F, -1F, -3F, 7F, 2F, 1F)
                .texOffs(16, 66).addBox(-1.5F, -0.5F, -18F, 3F, 1F, 16F)
                .texOffs(54, 66).addBox(-0.5F, -0.6F, -19F, 1F, 1F, 16F)
                .texOffs(88, 66).addBox(-1F, -1F, 3F, 2F, 2F, 2F),
                // Held with the edge forward and back, which is how it cuts.
                PartPose.offsetAndRotation(0F, 5.5F, 0F, 0.0F, 0.0F, -1.2217F));
        PartDefinition shield = leftElbow.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(96, 66).addBox(-3F, -6F, -3F, 7F, 12F, 2F)
                .texOffs(114, 66).addBox(-2F, 5F, -2.9F, 5F, 3F, 2F)
                .texOffs(0, 83).addBox(-1F, 7F, -2.8F, 3F, 3F, 2F)
                .texOffs(10, 83).addBox(-0.5F, -6F, -3.4F, 1F, 14F, 1F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 1.309F, -0.2618F, 0.0F));
        PartDefinition boss = shield.addOrReplaceChild("boss", CubeListBuilder.create()
                .texOffs(14, 83).addBox(-2F, -2F, -1F, 4F, 4F, 2F)
                .texOffs(26, 83).addBox(-1F, -1F, -1.3F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -3.5F, 0.0F, 0.0F, 0.7854F));
        PartDefinition pinion0 = shield.addOrReplaceChild("pinion0", CubeListBuilder.create()
                .texOffs(32, 83).addBox(-1F, -9F, -0.8F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(3F, -2F, -2F, 0.0F, 0.0F, 0.61087F));
        PartDefinition pinion1 = shield.addOrReplaceChild("pinion1", CubeListBuilder.create()
                .texOffs(40, 83).addBox(-1F, -8F, -0.8F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(3F, 1F, -2F, 0.0F, 0.0F, 0.7854F));
        PartDefinition pinion2 = shield.addOrReplaceChild("pinion2", CubeListBuilder.create()
                .texOffs(48, 83).addBox(-1F, -7F, -0.8F, 2F, 8F, 2F),
                PartPose.offsetAndRotation(3F, 4F, -2F, 0.0F, 0.0F, 0.95993F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
