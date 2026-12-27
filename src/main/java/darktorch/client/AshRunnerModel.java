package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AshRunnerModel extends EntityModel<LivingEntityRenderState> {
    public AshRunnerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -1.9F, 6.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition torso = body.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(21, 0).addBox(-2.5F, -4.0F, -1.5F, 5.0F, 3.0F, 3.0F)
                .texOffs(38, 0).addBox(-3.5F, -10.0F, -2.0F, 7.0F, 2.0F, 4.0F)
                .texOffs(61, 0).addBox(-3.0F, -8.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(70, 0).addBox(2.0F, -8.0F, -1.5F, 1.0F, 4.0F, 3.0F)
                .texOffs(79, 0).addBox(-1.5F, -11.5F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition sand = torso.addOrReplaceChild("sand", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(99, 0).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F)
                .texOffs(104, 0).addBox(-1.5F, 0.5F, -0.5F, 3.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(25, 8).addBox(-2.0F, -1.0F, -2.6F, 4.0F, 1.0F, 5.0F)
                .texOffs(44, 8).addBox(-2.5F, -7.0F, -2.4F, 5.0F, 1.0F, 5.0F)
                .texOffs(65, 8).addBox(-1.7F, -7.65F, 0.4F, 3.0F, 1.0F, 2.0F)
                .texOffs(76, 8).addBox(1.55F, -7.3F, 1.2F, 1.0F, 1.0F, 1.0F)
                .texOffs(81, 8).addBox(-2.0F, -5.0F, 3.0F, 4.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -11.0F, -0.5F));
        PartDefinition leftWake = head.addOrReplaceChild("leftWake", CubeListBuilder.create()
                .texOffs(92, 8).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(105, 8).addBox(-0.6F, -1.4F, 3.7F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(1.45F, -4.1F, 3.8F));
        PartDefinition leftDrift = leftWake.addOrReplaceChild("leftDrift", CubeListBuilder.create()
                .texOffs(112, 8).addBox(-0.5F, -0.45F, 0.2F, 1.0F, 1.0F, 3.0F)
                .texOffs(121, 8).addBox(-0.45F, -1.2F, 4.0F, 1.0F, 1.0F, 1.0F)
                .texOffs(0, 20).addBox(0.65F, 0.6F, 1.6F, 1.0F, 1.0F, 1.0F)
                .texOffs(5, 20).addBox(-0.65F, -2.3F, 7.4F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 4.0F));
        PartDefinition leftDust = torso.addOrReplaceChild("leftDust", CubeListBuilder.create()
                .texOffs(10, 20).addBox(0.25F, -1.0F, 0.4F, 1.0F, 1.0F, 1.0F)
                .texOffs(15, 20).addBox(-0.5F, 0.8F, 1.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(3.0F, -4.0F, 1.8F));
        PartDefinition leftSocket = torso.addOrReplaceChild("leftSocket", CubeListBuilder.create(),
                PartPose.offset(5.0F, -8.0F, 0.0F));
        PartDefinition leftArm = leftSocket.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-1.5F, -1.45F, -1.5F, 3.0F, 5.0F, 3.0F)
                .texOffs(33, 20).addBox(-1.0F, 3.55F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("leftForearm", CubeListBuilder.create()
                .texOffs(42, 20).addBox(-1.5F, -0.25F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(55, 20).addBox(-0.91F, 3.75F, -0.9F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition leftHand = leftForearm.addOrReplaceChild("leftHand", CubeListBuilder.create()
                .texOffs(64, 20).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(75, 20).addBox(-1.85F, 0.0F, -1.7F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition leftThigh = body.addOrReplaceChild("leftThigh", CubeListBuilder.create()
                .texOffs(80, 20).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(95, 20).addBox(-1.0F, 4.5F, -1.42F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(1.85F, 0.0F, 0.0F));
        PartDefinition leftShin = leftThigh.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(106, 20).addBox(-1.5F, -0.4F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(119, 20).addBox(-1.0F, 3.6F, -1.09F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition leftFoot = leftShin.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightWake = head.addOrReplaceChild("rightWake", CubeListBuilder.create()
                .texOffs(15, 30).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(28, 30).addBox(-0.6F, -1.4F, 3.7F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(-1.45F, -4.1F, 3.8F));
        PartDefinition rightDrift = rightWake.addOrReplaceChild("rightDrift", CubeListBuilder.create()
                .texOffs(35, 30).addBox(-0.5F, -0.45F, 0.2F, 1.0F, 1.0F, 3.0F)
                .texOffs(44, 30).addBox(-0.45F, -1.2F, 4.0F, 1.0F, 1.0F, 1.0F)
                .texOffs(49, 30).addBox(-1.65F, 0.6F, 1.6F, 1.0F, 1.0F, 1.0F)
                .texOffs(54, 30).addBox(-0.65F, -2.3F, 5.4F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 4.0F));
        PartDefinition rightDust = torso.addOrReplaceChild("rightDust", CubeListBuilder.create()
                .texOffs(59, 30).addBox(-1.25F, -1.0F, 0.4F, 1.0F, 1.0F, 1.0F)
                .texOffs(64, 30).addBox(-0.5F, 0.8F, 1.8F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(-3.0F, -4.0F, 1.8F));
        PartDefinition rightSocket = torso.addOrReplaceChild("rightSocket", CubeListBuilder.create(),
                PartPose.offset(-5.0F, -8.0F, 0.0F));
        PartDefinition rightArm = rightSocket.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(69, 30).addBox(-1.5F, -1.45F, -1.5F, 3.0F, 5.0F, 3.0F)
                .texOffs(82, 30).addBox(-1.0F, 3.55F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("rightForearm", CubeListBuilder.create()
                .texOffs(91, 30).addBox(-1.5F, -0.25F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(104, 30).addBox(-0.91F, 3.75F, -0.9F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightHand = rightForearm.addOrReplaceChild("rightHand", CubeListBuilder.create()
                .texOffs(113, 30).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(124, 30).addBox(0.85F, 0.0F, -1.7F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 5.5F, 0.0F));
        PartDefinition rightThigh = body.addOrReplaceChild("rightThigh", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(15, 39).addBox(-1.0F, 4.5F, -1.42F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(-1.85F, 0.0F, 0.0F));
        PartDefinition rightShin = rightThigh.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(26, 39).addBox(-1.5F, -0.4F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(39, 39).addBox(-1.0F, 3.6F, -1.09F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightFoot = rightShin.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(48, 39).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
