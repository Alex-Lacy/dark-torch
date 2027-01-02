package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SleeperUnderFloorModel extends EntityModel<LivingEntityRenderState> {
    public SleeperUnderFloorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition drift = root.addOrReplaceChild("drift", CubeListBuilder.create(),
            PartPose.offset(0.0F, 21.0F, 0.0F));
        PartDefinition face = drift.addOrReplaceChild("face", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10.0F, -12.14F, 0.0F, 20.0F, 19.0F, 3.0F)
            .texOffs(46, 0).addBox(-8.0F, -9.0F, -1.6F, 16.0F, 17.0F, 3.0F)
            .texOffs(84, 0).addBox(-6.0F, 7.0F, -1.4F, 12.0F, 3.0F, 3.0F)
            .texOffs(0, 22).addBox(-4.0F, 9.0F, -1.15F, 8.0F, 2.0F, 3.0F)
            .texOffs(22, 22).addBox(-1.0F, -2.0F, -3.1F, 2.0F, 5.0F, 2.0F)
            .texOffs(30, 22).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(40, 22).addBox(-9.0F, -11.0F, -1.85F, 18.0F, 3.0F, 3.0F)
            .texOffs(82, 22).addBox(-8.86F, -9.0F, -1.9F, 3.0F, 5.0F, 2.0F)
            .texOffs(92, 22).addBox(5.86F, -9.0F, -1.95F, 3.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.570796F, 0.0F, 0.0F));
        PartDefinition rightEye = face.addOrReplaceChild("rightEye", CubeListBuilder.create()
            .texOffs(102, 22).addBox(-2.5F, -2.0F, -0.3F, 5.0F, 4.0F, 1.0F),
            PartPose.offset(-4.0F, -3.5F, -1.85F));
        PartDefinition rightLid = face.addOrReplaceChild("rightLid", CubeListBuilder.create()
            .texOffs(114, 22).addBox(-2.6F, 0.0F, -0.12F, 5.0F, 4.0F, 1.0F),
            PartPose.offset(-4.0F, -5.55F, -2.4F));
        PartDefinition rightLocks = face.addOrReplaceChild("rightLocks", CubeListBuilder.create()
            .texOffs(0, 29).addBox(-6.0F, -3.0F, -1.6F, 6.0F, 12.0F, 2.0F)
            .texOffs(16, 29).addBox(-7.0F, 4.0F, -1.3F, 4.0F, 9.0F, 2.0F)
            .texOffs(28, 29).addBox(-4.0F, 10.0F, -0.65F, 3.0F, 6.0F, 2.0F)
            .texOffs(38, 29).addBox(-5.7F, -6.0F, -0.7F, 2.0F, 6.0F, 2.0F),
            PartPose.offsetAndRotation(-6.5F, -6.0F, 1.0F, 0.0F, 0.0F, 0.20944F));
        PartDefinition rightCurl = face.addOrReplaceChild("rightCurl", CubeListBuilder.create()
            .texOffs(46, 29).addBox(-2.0F, -6.0F, -1.2F, 4.0F, 7.0F, 2.0F)
            .texOffs(58, 29).addBox(-1.0F, -8.0F, -0.75F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(-5.0F, -9.0F, 1.14F, 0.0F, 0.0F, -0.523599F));
        PartDefinition leftEye = face.addOrReplaceChild("leftEye", CubeListBuilder.create()
            .texOffs(66, 29).addBox(-2.5F, -2.0F, -0.3F, 5.0F, 4.0F, 1.0F),
            PartPose.offset(4.0F, -3.5F, -1.85F));
        PartDefinition leftLid = face.addOrReplaceChild("leftLid", CubeListBuilder.create()
            .texOffs(78, 29).addBox(-2.6F, 0.0F, -0.12F, 5.0F, 4.0F, 1.0F),
            PartPose.offset(4.0F, -5.55F, -2.4F));
        PartDefinition leftLocks = face.addOrReplaceChild("leftLocks", CubeListBuilder.create()
            .texOffs(90, 29).addBox(0.0F, -3.0F, -1.6F, 6.0F, 12.0F, 2.0F)
            .texOffs(106, 29).addBox(3.0F, 4.0F, -1.3F, 4.0F, 9.0F, 2.0F)
            .texOffs(118, 29).addBox(1.0F, 10.0F, -0.65F, 3.0F, 6.0F, 2.0F)
            .texOffs(0, 43).addBox(3.7F, -6.0F, -0.7F, 2.0F, 6.0F, 2.0F),
            PartPose.offsetAndRotation(6.5F, -6.0F, 1.0F, 0.0F, 0.0F, -0.20944F));
        PartDefinition leftCurl = face.addOrReplaceChild("leftCurl", CubeListBuilder.create()
            .texOffs(8, 43).addBox(-2.0F, -6.0F, -1.2F, 4.0F, 7.0F, 2.0F)
            .texOffs(20, 43).addBox(-1.0F, -8.0F, -0.75F, 2.0F, 4.0F, 2.0F),
            PartPose.offsetAndRotation(5.0F, -9.0F, 1.14F, 0.0F, 0.0F, 0.523599F));
        PartDefinition breath = face.addOrReplaceChild("breath", CubeListBuilder.create()
            .texOffs(28, 43).addBox(-5.0F, -2.0F, 0.0F, 10.0F, 8.0F, 1.0F),
            PartPose.offset(0.0F, 6.0F, -3.32F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
