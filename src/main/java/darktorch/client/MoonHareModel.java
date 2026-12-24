package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MoonHareModel extends EntityModel<LivingEntityRenderState> {
    public MoonHareModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -2F, -2F, 6F, 4F, 5F),
                PartPose.offset(0F, 17F, 0F));
        hips.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(23, 0).addBox(-1.5F, -2F, 0F, 3F, 3F, 3F),
                PartPose.offset(0F, -1F, 2.7F));
        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-2.5F, -8F, -2.5F, 5F, 8F, 5F)
                .texOffs(57, 0).addBox(-3F, -8.4F, -3F, 6F, 4F, 4F)
                .texOffs(78, 0).addBox(-2F, -6F, -3.4F, 4F, 5F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(91, 0).addBox(-3.5F, -5F, -4F, 7F, 6F, 6F)
                .texOffs(0, 14).addBox(-2.5F, -2.1F, -6F, 5F, 3F, 3F)
                .texOffs(17, 14).addBox(-1F, -2.5F, -6.4F, 2F, 1F, 1F),
                PartPose.offset(0F, -8F, -1.2F));
        head.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-1F, -1F, -0.65F, 2F, 2F, 2F),
                PartPose.offset(2.7F, -2.7F, -3.7F));
        head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(33, 14).addBox(-1.5F, -7F, -1F, 3F, 8F, 2F)
                .texOffs(44, 14).addBox(-1F, -9F, -0.95F, 2F, 3F, 2F),
                PartPose.offset(1.85F, -4.6F, 0F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(53, 14).addBox(-1F, -0.6F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(3.65F, -6.6F, -2.4F, -0.95993F, 0F, 0F));
        leftArm.addOrReplaceChild("leftPaw", CubeListBuilder.create()
                .texOffs(62, 14).addBox(-1.5F, -0.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 3F, 0F, -0.69813F, 0F, 0F));
        PartDefinition leftThigh = hips.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(75, 14).addBox(-1.5F, -1.8F, -2.1F, 3F, 7F, 4F),
                PartPose.offsetAndRotation(3.25F, 0F, 0F, -0.7854F, 0F, 0F));
        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(90, 14).addBox(-1F, -0.5F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 1.5708F, 0F, 0F));
        leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(99, 14).addBox(-1.5F, -1.3F, -5.1F, 3F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 4F, 0F, -0.7854F, 0F, 0F));
        head.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(118, 14).addBox(-1F, -1F, -0.65F, 2F, 2F, 2F),
                PartPose.offset(-2.7F, -2.7F, -3.7F));
        head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-1.5F, -7F, -1F, 3F, 8F, 2F)
                .texOffs(11, 26).addBox(-1F, -9F, -0.95F, 2F, 3F, 2F),
                PartPose.offset(-1.85F, -4.6F, 0F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(20, 26).addBox(-1F, -0.6F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-3.65F, -6.6F, -2.4F, -0.95993F, 0F, 0F));
        rightArm.addOrReplaceChild("rightPaw", CubeListBuilder.create()
                .texOffs(29, 26).addBox(-1.5F, -0.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 3F, 0F, -0.69813F, 0F, 0F));
        PartDefinition rightThigh = hips.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(42, 26).addBox(-1.5F, -1.8F, -2.1F, 3F, 7F, 4F),
                PartPose.offsetAndRotation(-3.25F, 0F, 0F, -0.7854F, 0F, 0F));
        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(57, 26).addBox(-1F, -0.5F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 1.5708F, 0F, 0F));
        rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(66, 26).addBox(-1.5F, -1.3F, -5.1F, 3F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 4F, 0F, -0.7854F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
