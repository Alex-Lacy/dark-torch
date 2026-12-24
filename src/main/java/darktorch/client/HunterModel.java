package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HunterModel extends EntityModel<LivingEntityRenderState> {
    public HunterModel(ModelPart root) {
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
                .texOffs(50, 11).addBox(-3.5F, -10F, -2.5F, 7F, 11F, 5F)
                .texOffs(74, 11).addBox(-4.5F, -11F, -3F, 9F, 5F, 6F)
                .texOffs(0, 27).addBox(-4F, -2F, -2.9F, 8F, 2F, 6F)
                .texOffs(28, 27).addBox(-1.5F, -2.5F, -3.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition mantle = body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(36, 27).addBox(-5F, -1F, 0F, 10F, 10F, 2F)
                .texOffs(60, 27).addBox(-3F, 7F, 0.1F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -10F, 3F, 0.31416F, 0.0F, 0.0F));
        PartDefinition quiver = body.addOrReplaceChild("quiver", CubeListBuilder.create()
                .texOffs(76, 27).addBox(-2F, -6F, -2F, 4F, 12F, 4F)
                .texOffs(92, 27).addBox(-2.5F, -6.2F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(-3F, -4F, 5F, 0.0F, 0.0F, 0.40143F));
        PartDefinition bolt0 = quiver.addOrReplaceChild("bolt0", CubeListBuilder.create()
                .texOffs(112, 27).addBox(-0.5F, -6F, -0.5F, 1F, 7F, 1F)
                .texOffs(116, 27).addBox(-1F, -6.1F, -0.6F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(-1F, -5F, 0F, 0.0F, 0.0F, -0.20944F));
        PartDefinition bolt1 = quiver.addOrReplaceChild("bolt1", CubeListBuilder.create()
                .texOffs(122, 27).addBox(-0.5F, -7F, -0.5F, 1F, 8F, 1F)
                .texOffs(0, 43).addBox(-1F, -7.1F, -0.6F, 2F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -5F, 1F, 0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(6, 43).addBox(-3F, -6F, -3F, 6F, 6F, 6F)
                .texOffs(30, 43).addBox(-3.5F, -4F, -3.45F, 7F, 2F, 1F)
                .texOffs(46, 43).addBox(-1F, -3.4F, -4.1F, 2F, 3F, 2F)
                .texOffs(54, 43).addBox(-4F, -6.9F, -3.2F, 8F, 3F, 7F)
                .texOffs(84, 43).addBox(-2.5F, -1.5F, -3.6F, 5F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -11F, -0.4F, 0.10472F, 0.0F, 0.0F));
        PartDefinition beard = head.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(98, 43).addBox(-1.5F, 0F, -1.1F, 3F, 4F, 2F)
                .texOffs(108, 43).addBox(-1F, 3F, -1.2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 1F, -3F, -0.31416F, 0.0F, 0.0F));
        PartDefinition rightLock = head.addOrReplaceChild("rightLock", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-1.5F, -1F, -2.6F, 3F, 8F, 5F),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0.31416F, 0.0F, 0.17453F));
        PartDefinition rightTuft = head.addOrReplaceChild("rightTuft", CubeListBuilder.create()
                .texOffs(16, 55).addBox(-1.5F, -4F, -1F, 3F, 5F, 3F)
                .texOffs(28, 55).addBox(-1F, -4.3F, -1.3F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-2F, -6F, 1F, -0.64577F, 0.0F, -0.38397F));
        PartDefinition rightRuff = body.addOrReplaceChild("rightRuff", CubeListBuilder.create()
                .texOffs(34, 55).addBox(-2F, -4F, -3.5F, 4F, 6F, 7F),
                PartPose.offsetAndRotation(-4F, -10F, 0F, 0.0F, 0.0F, -0.66323F));
        PartDefinition leftLock = head.addOrReplaceChild("leftLock", CubeListBuilder.create()
                .texOffs(56, 55).addBox(-1.5F, -1F, -2.6F, 3F, 8F, 5F),
                PartPose.offsetAndRotation(3F, -4F, 0F, 0.31416F, 0.0F, -0.17453F));
        PartDefinition leftTuft = head.addOrReplaceChild("leftTuft", CubeListBuilder.create()
                .texOffs(72, 55).addBox(-1.5F, -4F, -1F, 3F, 5F, 3F)
                .texOffs(84, 55).addBox(-1F, -4.3F, -1.3F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(2F, -6F, 1F, -0.64577F, 0.0F, 0.38397F));
        PartDefinition leftRuff = body.addOrReplaceChild("leftRuff", CubeListBuilder.create()
                .texOffs(90, 55).addBox(-2F, -4F, -3.5F, 4F, 6F, 7F),
                PartPose.offsetAndRotation(4F, -10F, 0F, 0.0F, 0.0F, 0.66323F));
        PartDefinition aim = body.addOrReplaceChild("aim", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.31416F, 0.0F, 0.31416F));
        PartDefinition leftArm = aim.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(112, 55).addBox(-2F, -1F, -2F, 4F, 7F, 4F)
                .texOffs(0, 68).addBox(-1.5F, 5F, -1.5F, 3F, 9F, 3F)
                .texOffs(12, 68).addBox(-2.1F, 7F, -2F, 4F, 5F, 4F)
                .texOffs(28, 68).addBox(-1.6F, 11.9F, -1.6F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(7F, 0F, 0F, -1.5708F, 0.38397F, 0.0F));
        PartDefinition bow = leftArm.addOrReplaceChild("bow", CubeListBuilder.create()
                .texOffs(40, 68).addBox(-1F, -3F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 14F, 0F, 1.5708F, 0.0F, -0.38397F));
        PartDefinition lowerLimb = bow.addOrReplaceChild("lowerLimb", CubeListBuilder.create()
                .texOffs(48, 68).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F)
                .texOffs(60, 68).addBox(-1F, 0.3F, -1.8F, 2F, 6F, 1F),
                PartPose.offsetAndRotation(0F, 2F, 0F, 0.17453F, 0.0F, 0.0F));
        PartDefinition lowerHook = bow.addOrReplaceChild("lowerHook", CubeListBuilder.create()
                .texOffs(66, 68).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                .texOffs(74, 68).addBox(-1.5F, 5.1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 8.2F, 1F, 0.54105F, 0.0F, 0.0F));
        PartDefinition lowerSpur = bow.addOrReplaceChild("lowerSpur", CubeListBuilder.create()
                .texOffs(86, 68).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 13F, 4F, -0.47124F, 0.0F, 0.0F));
        PartDefinition upperLimb = bow.addOrReplaceChild("upperLimb", CubeListBuilder.create()
                .texOffs(90, 68).addBox(-1.5F, -7F, -1.5F, 3F, 7F, 3F)
                .texOffs(102, 68).addBox(-1F, -6.3F, -1.8F, 2F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -2F, 0F, -0.17453F, 0.0F, 0.0F));
        PartDefinition upperHook = bow.addOrReplaceChild("upperHook", CubeListBuilder.create()
                .texOffs(108, 68).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                .texOffs(116, 68).addBox(-1.5F, -7.1F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -8.2F, 1F, -0.54105F, 0.0F, 0.0F));
        PartDefinition upperSpur = bow.addOrReplaceChild("upperSpur", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -13F, 4F, 0.47124F, 0.0F, 0.0F));
        PartDefinition string = bow.addOrReplaceChild("string", CubeListBuilder.create()
                .texOffs(4, 80).addBox(-0.5F, 0F, -0.5F, 1F, 14F, 1F),
                PartPose.offsetAndRotation(-1.1F, -14F, 4.4F, 0.0F, 0.0F, 0.0F));
        PartDefinition lowerString = bow.addOrReplaceChild("lowerString", CubeListBuilder.create()
                .texOffs(8, 80).addBox(-0.5F, -14F, -0.5F, 1F, 14F, 1F),
                PartPose.offsetAndRotation(-1.1F, 14F, 4.4F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightArm = aim.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(12, 80).addBox(-2F, -1F, -2F, 4F, 6F, 4F)
                .texOffs(28, 80).addBox(-2.5F, -2F, -2.5F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(-6.5F, 0F, 0F, -1.5708F, -0.11075F, 0F));
        PartDefinition rightElbow = rightArm.addOrReplaceChild("rightElbow", CubeListBuilder.create()
                .texOffs(48, 80).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F)
                .texOffs(60, 80).addBox(-2F, 0F, -2.1F, 4F, 5F, 4F)
                .texOffs(76, 80).addBox(-1.6F, 5.5F, -1.6F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, -1.07683F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
