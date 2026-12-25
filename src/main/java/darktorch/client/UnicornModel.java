package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class UnicornModel extends EntityModel<LivingEntityRenderState> {
    public UnicornModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -4.35F, -6F, 8, 9, 14)
                .texOffs(44, 0).addBox(-5F, -5F, -11F, 10, 11, 9)
                .texOffs(82, 0).addBox(-5.5F, -5F, 3F, 11, 10, 9),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("bib", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3F, -3F, -3F, 6, 10, 4)
                .texOffs(20, 23).addBox(-2F, 6F, -2F, 4, 3, 2),
                PartPose.offsetAndRotation(0F, 0F, -9F, 0.29671F, 0F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(32, 23).addBox(-3.5F, -9F, -4F, 7, 11, 8)
                .texOffs(62, 23).addBox(-2.5F, -14F, -3F, 5, 8, 6)
                .texOffs(84, 23).addBox(-2F, -13F, 2F, 4, 14, 3),
                PartPose.offsetAndRotation(0F, -2F, -8F, 0.54105F, 0F, 0F));
        neck.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(98, 23).addBox(-1.5F, -2F, 0F, 3, 9, 4)
                .texOffs(112, 23).addBox(-1F, 5F, 0.8F, 2, 7, 3),
                PartPose.offsetAndRotation(0F, -12F, 4F, -0.41888F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-3F, -3F, -5F, 6, 7, 8),
                PartPose.offsetAndRotation(0F, -13F, -1.2F, -0.54105F, 0F, 0F));
        PartDefinition nose = head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(28, 42).addBox(-2.5F, -1F, -5F, 5, 5, 6)
                .texOffs(50, 42).addBox(-2F, -0.82F, -8F, 4, 4, 4),
                PartPose.offsetAndRotation(0F, 0F, -4F, 0.47124F, 0F, 0F));
        nose.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(66, 42).addBox(-1.5F, 0F, -1F, 3, 4, 3)
                .texOffs(78, 42).addBox(-1F, 3F, -0.2F, 2, 4, 2),
                PartPose.offsetAndRotation(0F, 3F, -4F, -0.7854F, 0F, 0F));
        PartDefinition horn = head.addOrReplaceChild("horn", CubeListBuilder.create()
                .texOffs(86, 42).addBox(-1.5F, -4F, -1.5F, 3, 5, 3),
                PartPose.offsetAndRotation(0F, -2F, -4F, 0.94248F, 0F, 0F));
        PartDefinition spire = horn.addOrReplaceChild("spire", CubeListBuilder.create()
                .texOffs(98, 42).addBox(-1F, -7F, -1F, 2, 7, 2),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0.61087F, 0F));
        spire.addOrReplaceChild("point", CubeListBuilder.create()
                .texOffs(106, 42).addBox(-0.5F, -6F, -0.5F, 1, 6, 1),
                PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0.64577F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(110, 42).addBox(-1.5F, -1F, -1F, 3, 6, 3),
                PartPose.offsetAndRotation(0F, -3F, 11F, 0.90757F, 0F, 0F));
        PartDefinition lash = tail.addOrReplaceChild("lash", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1F, -1F, -1F, 2, 9, 2),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.55851F, 0F, 0F));
        PartDefinition curl = lash.addOrReplaceChild("curl", CubeListBuilder.create()
                .texOffs(8, 57).addBox(-1F, -1F, -1F, 2, 7, 2),
                PartPose.offsetAndRotation(0F, 8F, 0F, 1.09956F, 0.10472F, 0F));
        curl.addOrReplaceChild("tuft", CubeListBuilder.create()
                .texOffs(16, 57).addBox(-2F, -1F, -2F, 4, 7, 4)
                .texOffs(32, 57).addBox(-1.5F, 5F, -1.2F, 3, 4, 3),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0.97738F, 0F, 0F));
        neck.addOrReplaceChild("leftLock", CubeListBuilder.create()
                .texOffs(44, 57).addBox(-1F, -1F, 0F, 2, 8, 3)
                .texOffs(54, 57).addBox(-0.5F, 6F, 0.8F, 1, 4, 2),
                PartPose.offsetAndRotation(2.6F, -11F, 2F, -0.55851F, 0F, -0.17453F));
        head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(60, 57).addBox(-1F, -5F, -1F, 2, 6, 2),
                PartPose.offsetAndRotation(2F, -2F, 1F, -0.29671F, 0F, 0.59341F));
        head.addOrReplaceChild("leftBrow", CubeListBuilder.create()
                .texOffs(68, 57).addBox(-1F, -0.5F, -2F, 2, 1, 4),
                PartPose.offsetAndRotation(2.5F, -1.6F, -3.2F, 0F, 0F, 0.22689F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(80, 57).addBox(-2F, -3F, -2.5F, 4, 12, 5),
                PartPose.offsetAndRotation(3.7F, 0F, -7F, 0.06981F, 0F, 0F));
        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin", CubeListBuilder.create()
                .texOffs(98, 57).addBox(-1F, -1F, -1.5F, 2, 9, 3),
                PartPose.offsetAndRotation(0F, 9F, 0F, -0.13963F, 0F, 0F));
        PartDefinition leftForeFoot = leftForeShin.addOrReplaceChild("leftForeFoot", CubeListBuilder.create()
                .texOffs(108, 57).addBox(-1.5F, -1F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.06981F, 0F, 0F));
        leftForeFoot.addOrReplaceChild("leftForeInner", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(-0.66F, 1F, 0.6F, 0F, 0.10472F, 0F));
        leftForeFoot.addOrReplaceChild("leftForeOuter", CubeListBuilder.create()
                .texOffs(10, 74).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(0.66F, 1F, 0.6F, 0F, -0.10472F, 0F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind", CubeListBuilder.create()
                .texOffs(20, 74).addBox(-2.5F, -3F, -3F, 5, 11, 7),
                PartPose.offsetAndRotation(3.6F, 0F, 8F, -0.36652F, 0F, 0F));
        PartDefinition leftHindHock = leftHind.addOrReplaceChild("leftHindHock", CubeListBuilder.create()
                .texOffs(44, 74).addBox(-1.5F, -1F, -2F, 3, 8, 4),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.83776F, 0F, 0F));
        PartDefinition leftHindShin = leftHindHock.addOrReplaceChild("leftHindShin", CubeListBuilder.create()
                .texOffs(58, 74).addBox(-1F, -1F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.55851F, 0F, 0F));
        PartDefinition leftHindFoot = leftHindShin.addOrReplaceChild("leftHindFoot", CubeListBuilder.create()
                .texOffs(66, 74).addBox(-1.5F, -1F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.08727F, 0F, 0F));
        leftHindFoot.addOrReplaceChild("leftHindInner", CubeListBuilder.create()
                .texOffs(78, 74).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(-0.66F, 1.2F, 0.6F, 0F, 0.10472F, 0F));
        leftHindFoot.addOrReplaceChild("leftHindOuter", CubeListBuilder.create()
                .texOffs(88, 74).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(0.66F, 1.2F, 0.6F, 0F, -0.10472F, 0F));
        neck.addOrReplaceChild("rightLock", CubeListBuilder.create()
                .texOffs(98, 74).addBox(-1F, -1F, 0F, 2, 8, 3)
                .texOffs(108, 74).addBox(-0.5F, 6F, 0.8F, 1, 4, 2),
                PartPose.offsetAndRotation(-2.6F, -11F, 2F, -0.55851F, 0F, 0.17453F));
        head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(114, 74).addBox(-1F, -5F, -1F, 2, 6, 2),
                PartPose.offsetAndRotation(-2F, -2F, 1F, -0.29671F, 0F, -0.59341F));
        head.addOrReplaceChild("rightBrow", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-1F, -0.5F, -2F, 2, 1, 4),
                PartPose.offsetAndRotation(-2.5F, -1.6F, -3.2F, 0F, 0F, -0.22689F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(12, 92).addBox(-2F, -3F, -2.5F, 4, 12, 5),
                PartPose.offsetAndRotation(-3.7F, 0F, -7F, 0.06981F, 0F, 0F));
        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin", CubeListBuilder.create()
                .texOffs(30, 92).addBox(-1F, -1F, -1.5F, 2, 9, 3),
                PartPose.offsetAndRotation(0F, 9F, 0F, -0.13963F, 0F, 0F));
        PartDefinition rightForeFoot = rightForeShin.addOrReplaceChild("rightForeFoot", CubeListBuilder.create()
                .texOffs(40, 92).addBox(-1.5F, -1F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.06981F, 0F, 0F));
        rightForeFoot.addOrReplaceChild("rightForeInner", CubeListBuilder.create()
                .texOffs(52, 92).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(0.66F, 1F, 0.6F, 0F, -0.10472F, 0F));
        rightForeFoot.addOrReplaceChild("rightForeOuter", CubeListBuilder.create()
                .texOffs(62, 92).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(-0.66F, 1F, 0.6F, 0F, 0.10472F, 0F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind", CubeListBuilder.create()
                .texOffs(72, 92).addBox(-2.5F, -3F, -3F, 5, 11, 7),
                PartPose.offsetAndRotation(-3.6F, 0F, 8F, -0.36652F, 0F, 0F));
        PartDefinition rightHindHock = rightHind.addOrReplaceChild("rightHindHock", CubeListBuilder.create()
                .texOffs(96, 92).addBox(-1.5F, -1F, -2F, 3, 8, 4),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.83776F, 0F, 0F));
        PartDefinition rightHindShin = rightHindHock.addOrReplaceChild("rightHindShin", CubeListBuilder.create()
                .texOffs(110, 92).addBox(-1F, -1F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.55851F, 0F, 0F));
        PartDefinition rightHindFoot = rightHindShin.addOrReplaceChild("rightHindFoot", CubeListBuilder.create()
                .texOffs(0, 110).addBox(-1.5F, -1F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0.08727F, 0F, 0F));
        rightHindFoot.addOrReplaceChild("rightHindInner", CubeListBuilder.create()
                .texOffs(12, 110).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(0.66F, 1.2F, 0.6F, 0F, -0.10472F, 0F));
        rightHindFoot.addOrReplaceChild("rightHindOuter", CubeListBuilder.create()
                .texOffs(22, 110).addBox(-0.5F, 0F, -3F, 1, 2, 4),
                PartPose.offsetAndRotation(-0.66F, 1.2F, 0.6F, 0F, 0.10472F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
