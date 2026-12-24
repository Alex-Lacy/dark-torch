package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AcolyteModel extends EntityModel<LivingEntityRenderState> {
    public AcolyteModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -8.0F, -2.0F, 6.0F, 9.0F, 4.0F)
                .texOffs(20, 0).addBox(-3.5F, -2.0F, -2.5F, 7.0F, 2.0F, 5.0F)
                .texOffs(44, 0).addBox(-4.0F, -9.0F, -3.0F, 8.0F, 4.0F, 6.0F)
                .texOffs(72, 0).addBox(-1.5F, -7.0F, -3.6F, 3.0F, 3.0F, 1.0F)
                .texOffs(80, 0).addBox(-0.5F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F)
                .texOffs(84, 0).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 5.0F, 1.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-4.0F, -7.0F, -3.0F, 8.0F, 7.0F, 7.0F)
                .texOffs(124, 0).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(164, 0).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 2.0F, 8.0F)
                .texOffs(192, 0).addBox(-4.12F, -6.12F, 3.2F, 8.0F, 6.0F, 2.0F)
                .texOffs(212, 0).addBox(-3.0F, -4.0F, -3.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(218, 0).addBox(1.0F, -4.0F, -3.5F, 2.0F, 1.0F, 1.0F)
                .texOffs(224, 0).addBox(-1.0F, -6.0F, -4.8F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -9.0F, -1.0F));
        PartDefinition cowl = head.addOrReplaceChild("cowl", CubeListBuilder.create()
                .texOffs(230, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(246, 0).addBox(-1.0F, 0.0F, 4.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 4.0F, -0.38397F, 0.0F, 0.0F));
        PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 11.0F, 1.0F)
                .texOffs(18, 14).addBox(-2.0F, 0.1F, 0.3F, 4.0F, 15.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 3.1F, 0.20944F, 0.0F, 0.0F));
        PartDefinition leftHood = head.addOrReplaceChild("leftHood", CubeListBuilder.create()
                .texOffs(28, 14).addBox(-1.0F, 0.0F, -5.1F, 2.0F, 6.0F, 10.0F)
                .texOffs(52, 14).addBox(-1.5F, 5.0F, -4.15F, 3.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(4.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.13963F));
        PartDefinition leftShoulder = body.addOrReplaceChild("leftShoulder", CubeListBuilder.create()
                .texOffs(74, 14).addBox(-1.5F, -1.0F, -2.4F, 3.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(4.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.38397F));
        PartDefinition leftLeg = root.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(90, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(102, 14).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(110, 14).addBox(-1.5F, 9.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(122, 14).addBox(-1.5F, 11.0F, -2.5F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(2.0F, 11.0F, 0.0F));
        PartDefinition rightHood = head.addOrReplaceChild("rightHood", CubeListBuilder.create()
                .texOffs(136, 14).addBox(-1.0F, 0.0F, -5.1F, 2.0F, 6.0F, 10.0F)
                .texOffs(160, 14).addBox(-1.5F, 5.0F, -4.15F, 3.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(-4.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.13963F));
        PartDefinition rightShoulder = body.addOrReplaceChild("rightShoulder", CubeListBuilder.create()
                .texOffs(182, 14).addBox(-1.5F, -1.0F, -2.4F, 3.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(-4.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.38397F));
        PartDefinition rightLeg = root.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(198, 14).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(210, 14).addBox(-1.0F, 6.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(218, 14).addBox(-1.5F, 9.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(230, 14).addBox(-1.5F, 11.0F, -2.5F, 3.0F, 2.0F, 4.0F),
                PartPose.offset(-2.0F, 11.0F, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(244, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(0, 30).addBox(-1.25F, 4.0F, -1.25F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, -1.15192F, 0.0F, -0.27925F));
        PartDefinition bracer = leftArm.addOrReplaceChild("bracer", CubeListBuilder.create()
                .texOffs(12, 30).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(24, 30).addBox(-0.85F, -6.85F, -0.85F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(32, 30).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F)
                .texOffs(40, 30).addBox(-1.5F, 8.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, -1.0472F, -0.83776F, 0.0F));
        PartDefinition fingers = body.addOrReplaceChild("fingers", CubeListBuilder.create()
                .texOffs(52, 30).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
                .texOffs(62, 30).addBox(-3.0F, -1.0F, -0.9F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(4.0F, -2.0F, -6.0F));
        PartDefinition bow = body.addOrReplaceChild("bow", CubeListBuilder.create()
                .texOffs(70, 30).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(82, 30).addBox(-1.0F, -2.0F, -1.6F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(7.0F, -2.0F, -10.0F, 0.0F, -0.59341F, 0.2618F));
        PartDefinition upperLimb = bow.addOrReplaceChild("upperLimb", CubeListBuilder.create()
                .texOffs(88, 30).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(96, 30).addBox(-1.5F, -6.12F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.31416F, 0.0F, 0.0F));
        PartDefinition upperTip = bow.addOrReplaceChild("upperTip", CubeListBuilder.create()
                .texOffs(108, 30).addBox(-0.5F, -5.0F, -1.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(114, 30).addBox(-1.0F, -5.15F, -0.8F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.8F, 1.8F, -0.59341F, 0.0F, 0.0F));
        PartDefinition lowerLimb = bow.addOrReplaceChild("lowerLimb", CubeListBuilder.create()
                .texOffs(122, 30).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(130, 30).addBox(-1.5F, 4.12F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.31416F, 0.0F, 0.0F));
        PartDefinition lowerTip = bow.addOrReplaceChild("lowerTip", CubeListBuilder.create()
                .texOffs(142, 30).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(148, 30).addBox(-1.0F, 4.15F, -0.8F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 7.8F, 1.8F, 0.59341F, 0.0F, 0.0F));
        PartDefinition string = bow.addOrReplaceChild("string", CubeListBuilder.create(),
                PartPose.offset(0.07F, 0.0F, 4.5F));
        PartDefinition topCord = string.addOrReplaceChild("topCord", CubeListBuilder.create()
                .texOffs(156, 30).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition bottomCord = string.addOrReplaceChild("bottomCord", CubeListBuilder.create()
                .texOffs(160, 30).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 12.0F, 1.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
