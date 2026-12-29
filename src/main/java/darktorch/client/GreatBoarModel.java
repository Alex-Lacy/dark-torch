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
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -7.6F, -13.0F, 16.0F, 15.0F, 16.0F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition rump = body.addOrReplaceChild("rump",
                CubeListBuilder.create().texOffs(64, 0).addBox(-6.5F, -5.7F, -9.0F, 13.0F, 12.0F, 17.0F),
                PartPose.offsetAndRotation(0F, 0F, 10F, -0.10472F, 0F, 0F));
        PartDefinition rightSkirt = rump.addOrReplaceChild("rightSkirt",
                CubeListBuilder.create().texOffs(174, 138).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(-4.9F, -3.5F, 4.0F, -0.5236F, -0.1222F, -0.1571F));
        PartDefinition leftSkirt = rump.addOrReplaceChild("leftSkirt",
                CubeListBuilder.create().texOffs(200, 138).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(4.9F, -3.5F, 4.0F, -0.5236F, 0.1222F, 0.1571F));
        PartDefinition withers = body.addOrReplaceChild("withers",
                CubeListBuilder.create().texOffs(124, 0).addBox(-6.0F, -4.0F, -8.5F, 12.0F, 8.0F, 18.0F),
                PartPose.offsetAndRotation(0F, -7F, -5F, -0.17453F, 0F, 0F));
        PartDefinition leftLock = withers.addOrReplaceChild("leftLock",
                CubeListBuilder.create().texOffs(60, 114).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 11.0F),
                PartPose.offsetAndRotation(6.0F, -0.4F, -1.0F, -0.1745F, 0.1047F, 0.2793F));
        PartDefinition rightLock = withers.addOrReplaceChild("rightLock",
                CubeListBuilder.create().texOffs(214, 114).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 11.0F),
                PartPose.offsetAndRotation(-6.0F, -0.4F, -1.0F, -0.1745F, -0.1047F, -0.2793F));
        PartDefinition crest = body.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(184, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 6.0F, 16.0F),
                PartPose.offsetAndRotation(0F, -9F, -12F, -0.20944F, 0F, 0F));
        PartDefinition hackles = crest.addOrReplaceChild("hackles",
                CubeListBuilder.create().texOffs(0, 31).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 13.0F),
                PartPose.offsetAndRotation(0F, -2F, 6F, -0.12217F, 0F, 0F));
        PartDefinition ridge0 = crest.addOrReplaceChild("ridge0",
                CubeListBuilder.create().texOffs(36, 31).addBox(-3.0F, -3.45F, -1.4F, 6.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -3F, 2F, -0.66323F, 0F, 0F));
        PartDefinition ridge1 = crest.addOrReplaceChild("ridge1",
                CubeListBuilder.create().texOffs(54, 31).addBox(-2.5F, -3.15F, -1.4F, 5.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -2.55F, 5F, -0.66323F, 0F, 0F));
        PartDefinition ridge2 = crest.addOrReplaceChild("ridge2",
                CubeListBuilder.create().texOffs(70, 31).addBox(-2.0F, -2.85F, -1.4F, 4.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -2.1F, 8F, -0.66323F, 0F, 0F));
        PartDefinition ridge3 = crest.addOrReplaceChild("ridge3",
                CubeListBuilder.create().texOffs(84, 31).addBox(-1.5F, -2.55F, -1.4F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0F, -1.65F, 11F, -0.66323F, 0F, 0F));
        PartDefinition leftQuill = crest.addOrReplaceChild("leftQuill",
                CubeListBuilder.create().texOffs(88, 114).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(2.7F, -2.0F, 4.0F, -1.0297F, 0.0F, 0.2094F));
        PartDefinition rightQuill = crest.addOrReplaceChild("rightQuill",
                CubeListBuilder.create().texOffs(242, 114).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-2.7F, -2.0F, 4.0F, -1.0297F, 0.0F, -0.2094F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(96, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -3F, 18F, 0.40143F, 0F, -0.20944F));
        PartDefinition switchHair = tail.addOrReplaceChild("switchHair",
                CubeListBuilder.create().texOffs(104, 31).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0F, 8F, 0F, -0.41888F, 0F, 0F));
        PartDefinition rightTuft = switchHair.addOrReplaceChild("rightTuft",
                CubeListBuilder.create().texOffs(168, 138).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-0.84F, -1.0F, 0.15F, 0.2094F, 0.0F, 0.3316F));
        PartDefinition leftTuft = switchHair.addOrReplaceChild("leftTuft",
                CubeListBuilder.create().texOffs(194, 138).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.84F, -1.0F, 0.15F, 0.2094F, 0.0F, -0.3316F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(116, 31).addBox(-6.5F, -5.6F, -10.0F, 13.0F, 12.0F, 12.0F),
                PartPose.offsetAndRotation(0F, -1F, -12F, 0.38397F, 0F, 0F));
        PartDefinition bridge = head.addOrReplaceChild("bridge",
                CubeListBuilder.create().texOffs(166, 31).addBox(-4.5F, -4.9F, -6.0F, 9.0F, 9.0F, 11.0F),
                PartPose.offsetAndRotation(0F, 0F, -11F, 0.17453F, 0F, 0F));
        PartDefinition muzzle = head.addOrReplaceChild("muzzle",
                CubeListBuilder.create().texOffs(206, 31).addBox(-3.5F, -2.8F, -3.5F, 7.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(0F, 1F, -16F, 0F, 0F, 0F));
        PartDefinition nose = head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(232, 31).addBox(-4.5F, -2.8F, -1.0F, 9.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0.6F, -19F, 0F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(0, 55).addBox(-4.0F, -0.65F, -11.0F, 8.0F, 3.0F, 13.0F),
                PartPose.offsetAndRotation(0F, 5F, -7F, -0.10472F, 0F, 0F));
        PartDefinition leftEar = head.addOrReplaceChild("leftEar",
                CubeListBuilder.create().texOffs(42, 55).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(5F, -4F, -3F, -0.38397F, 0.45379F, 0.68068F));
        PartDefinition leftTorn = leftEar.addOrReplaceChild("leftTorn",
                CubeListBuilder.create().texOffs(146, 114).addBox(-1.5F, -3.0F, -0.5F, 3.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.4F, 0.0F, -0.3316F, 0.0F, -0.1745F));
        PartDefinition leftBrow = head.addOrReplaceChild("leftBrow",
                CubeListBuilder.create().texOffs(56, 55).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(5.6F, -3.1F, -8.6F, 0.2618F, -0.15708F, -0.31416F));
        PartDefinition leftCheek = head.addOrReplaceChild("leftCheek",
                CubeListBuilder.create().texOffs(76, 55).addBox(-1.9F, -3.5F, -3.4F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(6.2F, 2F, -5F, -0.24435F, 0.15708F, -0.13963F));
        PartDefinition leftRoot = head.addOrReplaceChild("leftRoot",
                CubeListBuilder.create().texOffs(100, 55).addBox(-3.0F, -1.5F, -2.0F, 6.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(4F, 3.7F, -14F, 0F, 0.38397F, 0.22689F));
        PartDefinition leftFang = head.addOrReplaceChild("leftFang",
                CubeListBuilder.create().texOffs(120, 55).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(7F, 4.6F, -15.3F, 0.24435F, 0F, 0.47124F));
        PartDefinition leftPoint = head.addOrReplaceChild("leftPoint",
                CubeListBuilder.create().texOffs(132, 55).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(9F, -0.1F, -16.5F, -0.22689F, 0F, -0.17453F));
        PartDefinition edge = leftPoint.addOrReplaceChild("edge",
                CubeListBuilder.create().texOffs(142, 114).addBox(-0.5F, -2.6F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, -0.3665F, 0.0F, -0.4363F));
        PartDefinition rightEar = head.addOrReplaceChild("rightEar",
                CubeListBuilder.create().texOffs(22, 75).addBox(-2.5F, -7.0F, -1.0F, 5.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(-5F, -4F, -3F, -0.38397F, -0.45379F, -0.68068F));
        PartDefinition rightTorn = rightEar.addOrReplaceChild("rightTorn",
                CubeListBuilder.create().texOffs(50, 138).addBox(-1.5F, -3.0F, -0.5F, 3.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.4F, 0.0F, -0.3316F, 0.0F, 0.1745F));
        PartDefinition rightBrow = head.addOrReplaceChild("rightBrow",
                CubeListBuilder.create().texOffs(36, 75).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(-5.6F, -3.1F, -8.6F, 0.2618F, 0.15708F, 0.31416F));
        PartDefinition rightCheek = head.addOrReplaceChild("rightCheek",
                CubeListBuilder.create().texOffs(56, 75).addBox(-1.9F, -3.5F, -3.4F, 4.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(-6.2F, 2F, -5F, -0.24435F, -0.15708F, 0.13963F));
        PartDefinition rightRoot = head.addOrReplaceChild("rightRoot",
                CubeListBuilder.create().texOffs(80, 75).addBox(-3.0F, -1.5F, -2.0F, 6.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-4F, 3.7F, -14F, 0F, -0.38397F, -0.22689F));
        PartDefinition rightFang = head.addOrReplaceChild("rightFang",
                CubeListBuilder.create().texOffs(100, 75).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-7F, 4.6F, -15.3F, 0.24435F, 0F, -0.47124F));
        PartDefinition rightPoint = head.addOrReplaceChild("rightPoint",
                CubeListBuilder.create().texOffs(112, 75).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-9F, -0.1F, -16.5F, -0.22689F, 0F, 0.17453F));
        PartDefinition chip = rightPoint.addOrReplaceChild("chip",
                CubeListBuilder.create().texOffs(46, 138).addBox(-0.5F, -1.2F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.45F, -3.7F, 0.3F));
        PartDefinition crown = head.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(192, 95).addBox(-3.0F, -1.0F, -12.0F, 6.0F, 2.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, -5.6F, -5.0F, 0.2618F, 0.0F, 0.0F));
        PartDefinition leftSocket = head.addOrReplaceChild("leftSocket",
                CubeListBuilder.create().texOffs(96, 114).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.85F, -0.85F, -10.0F, 0.0F, -0.4189F, -0.2094F));
        PartDefinition leftLip = head.addOrReplaceChild("leftLip",
                CubeListBuilder.create().texOffs(108, 114).addBox(-1.0F, -1.5F, -3.0F, 2.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(4.2F, 3.0F, -14.0F, 0.2094F, 0.1745F, -0.3491F));
        PartDefinition leftGrinder = head.addOrReplaceChild("leftGrinder",
                CubeListBuilder.create().texOffs(124, 114).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(5.1F, 0.4F, -12.8F, -0.4014F, 0.0F, -0.6981F));
        PartDefinition leftHook = head.addOrReplaceChild("leftHook",
                CubeListBuilder.create().texOffs(132, 114).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(7.2F, 2.7F, -13.9F, -0.384F, 0.0F, -0.3491F));
        PartDefinition rightSocket = head.addOrReplaceChild("rightSocket",
                CubeListBuilder.create().texOffs(0, 138).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-5.85F, -0.85F, -10.0F, 0.0F, 0.4189F, 0.2094F));
        PartDefinition rightLip = head.addOrReplaceChild("rightLip",
                CubeListBuilder.create().texOffs(12, 138).addBox(-1.0F, -1.5F, -3.0F, 2.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(-4.2F, 3.0F, -14.0F, 0.2094F, -0.1745F, 0.3491F));
        PartDefinition rightGrinder = head.addOrReplaceChild("rightGrinder",
                CubeListBuilder.create().texOffs(28, 138).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-5.1F, 0.4F, -12.8F, -0.4014F, 0.0F, 0.6981F));
        PartDefinition rightHook = head.addOrReplaceChild("rightHook",
                CubeListBuilder.create().texOffs(36, 138).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-7.2F, 2.7F, -13.9F, -0.384F, 0.0F, 0.3491F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore",
                CubeListBuilder.create().texOffs(140, 55).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 12.0F, 8.0F),
                PartPose.offsetAndRotation(7F, 2F, -8F, 0F, 0F, 0F));
        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin",
                CubeListBuilder.create().texOffs(168, 55).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        PartDefinition leftForeHoof = leftForeShin.addOrReplaceChild("leftForeHoof",
                CubeListBuilder.create().texOffs(184, 55).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind",
                CubeListBuilder.create().texOffs(206, 55).addBox(-2.5F, -5.0F, -3.5F, 5.0F, 12.0F, 7.0F),
                PartPose.offsetAndRotation(5.6F, 2F, 12F, 0F, 0F, 0F));
        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin",
                CubeListBuilder.create().texOffs(230, 55).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        PartDefinition leftHindHoof = leftHindShin.addOrReplaceChild("leftHindHoof",
                CubeListBuilder.create().texOffs(0, 75).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition leftHaunch = leftHind.addOrReplaceChild("leftHaunch",
                CubeListBuilder.create().texOffs(32, 114).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(-0.35F, -2.0F, 0.0F, 0.3316F, 0.0F, 0.0F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore",
                CubeListBuilder.create().texOffs(120, 75).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 12.0F, 8.0F),
                PartPose.offsetAndRotation(-7F, 2F, -8F, 0F, 0F, 0F));
        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin",
                CubeListBuilder.create().texOffs(148, 75).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        PartDefinition rightForeHoof = rightForeShin.addOrReplaceChild("rightForeHoof",
                CubeListBuilder.create().texOffs(164, 75).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind",
                CubeListBuilder.create().texOffs(186, 75).addBox(-2.5F, -5.0F, -3.5F, 5.0F, 12.0F, 7.0F),
                PartPose.offsetAndRotation(-5.6F, 2F, 12F, 0F, 0F, 0F));
        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin",
                CubeListBuilder.create().texOffs(210, 75).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0F, 6F, 0.6F, 0F, 0F, 0F));
        PartDefinition rightHindHoof = rightHindShin.addOrReplaceChild("rightHindHoof",
                CubeListBuilder.create().texOffs(226, 75).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0F, 5F, -0.9F, 0F, 0F, 0F));
        PartDefinition rightHaunch = rightHind.addOrReplaceChild("rightHaunch",
                CubeListBuilder.create().texOffs(186, 114).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(0.35F, -2.0F, 0.0F, 0.3316F, 0.0F, 0.0F));
        PartDefinition lance = body.addOrReplaceChild("lance",
                CubeListBuilder.create().texOffs(248, 75).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offsetAndRotation(6F, -6F, -3F, -0.57596F, 0F, 0.55851F));
        PartDefinition lanceBand = lance.addOrReplaceChild("lanceBand",
                CubeListBuilder.create().texOffs(0, 95).addBox(-1.0F, -0.6F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -9.2F, 0F, 0F, 0F, 0F));
        PartDefinition rag = lanceBand.addOrReplaceChild("rag",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.5F, -0.1571F, 0.1222F, 0.4189F));
        PartDefinition fray = rag.addOrReplaceChild("fray",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -0.95F, 5.6F, -0.5934F, -0.1047F, 0.0F));
        PartDefinition banner = lanceBand.addOrReplaceChild("banner",
                CubeListBuilder.create().texOffs(54, 160).addBox(-0.5F, -0.4F, -1.0F, 1.0F, 8.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6806F, 0.2841F, -0.8547F));
        PartDefinition splinter = lance.addOrReplaceChild("splinter",
                CubeListBuilder.create().texOffs(82, 138).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.15F, -11.0F, 0.2F, -0.3491F, 0.0F, 0.0F));
        PartDefinition lanceKnot = lance.addOrReplaceChild("lanceKnot",
                CubeListBuilder.create().texOffs(86, 138).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.4363F, 0.0F));
        PartDefinition shard = body.addOrReplaceChild("shard",
                CubeListBuilder.create().texOffs(8, 95).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(-7F, -5F, -8F, -0.38397F, 0F, -0.48869F));
        PartDefinition shardBand = shard.addOrReplaceChild("shardBand",
                CubeListBuilder.create().texOffs(12, 95).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, -5.2F, 0F, 0F, 0F, 0F));
        PartDefinition shardKnot = shard.addOrReplaceChild("shardKnot",
                CubeListBuilder.create().texOffs(98, 138).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.4363F, 0.0F));
        PartDefinition stem = shard.addOrReplaceChild("stem",
                CubeListBuilder.create().texOffs(122, 138).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.6807F, 0.0F, -0.0698F));
        PartDefinition calyx = stem.addOrReplaceChild("calyx",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.2443F, 0.4189F, 0.0F));
        PartDefinition petals = calyx.addOrReplaceChild("petals",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.733F, 0.2967F));
        PartDefinition sepal = calyx.addOrReplaceChild("sepal",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -0.75F, 0.0F, 0.2443F, 0.6981F, -0.3142F));
        PartDefinition bud = stem.addOrReplaceChild("bud",
                CubeListBuilder.create(),
                PartPose.offset(1.0F, -3.0F, 0.0F));
        PartDefinition leaf = stem.addOrReplaceChild("leaf",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.16F, -2.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
        PartDefinition pistil = stem.addOrReplaceChild("pistil",
                CubeListBuilder.create().texOffs(0, 160).addBox(-0.52F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, -0.2636F, 0.2919F, 0.4125F));
        PartDefinition petal0 = stem.addOrReplaceChild("petal0",
                CubeListBuilder.create().texOffs(12, 160).addBox(-0.32F, -3.75F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, -0.1711F, 0.2645F, 0.3125F));
        PartDefinition petal1 = stem.addOrReplaceChild("petal1",
                CubeListBuilder.create().texOffs(20, 160).addBox(-0.32F, -3.75F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, 1.0855F, 0.2645F, 0.3125F));
        PartDefinition petal2 = stem.addOrReplaceChild("petal2",
                CubeListBuilder.create().texOffs(28, 160).addBox(-0.32F, -3.75F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, 2.3422F, 0.2645F, 0.3125F));
        PartDefinition petal3 = stem.addOrReplaceChild("petal3",
                CubeListBuilder.create().texOffs(36, 160).addBox(-0.32F, -3.75F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, -2.6844F, 0.2645F, 0.3125F));
        PartDefinition petal4 = stem.addOrReplaceChild("petal4",
                CubeListBuilder.create().texOffs(44, 160).addBox(-0.32F, -3.75F, -1.0F, 1.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5844F, -5.9015F, 0.5984F, -1.4278F, 0.2645F, 0.3125F));
        PartDefinition vine = body.addOrReplaceChild("vine",
                CubeListBuilder.create().texOffs(20, 95).addBox(0.95F, -1.0F, -6.5F, 1.0F, 2.0F, 13.0F),
                PartPose.offsetAndRotation(9F, -4F, -2F, -0.54105F, 0F, 0F));
        PartDefinition thorn = body.addOrReplaceChild("thorn",
                CubeListBuilder.create().texOffs(48, 95).addBox(0.8F, -2.5F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(9.2F, -5F, -4F, 0.45379F, 0F, 0F));
        PartDefinition twig = body.addOrReplaceChild("twig",
                CubeListBuilder.create().texOffs(52, 95).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(6F, -5F, 9F, -0.50615F, 0F, 0.33161F));
        PartDefinition fork = twig.addOrReplaceChild("fork",
                CubeListBuilder.create().texOffs(56, 95).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0F, -5F, 0F, 1.0821F, 0F, -0.22689F));
        PartDefinition twigKnot = twig.addOrReplaceChild("twigKnot",
                CubeListBuilder.create().texOffs(110, 138).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4363F, 0.0F));
        PartDefinition briar = body.addOrReplaceChild("briar",
                CubeListBuilder.create().texOffs(60, 95).addBox(-2.0F, -1.0F, -7.0F, 1.0F, 2.0F, 14.0F),
                PartPose.offsetAndRotation(-8.9F, -4F, -5F, 0.48869F, 0F, 0F));
        PartDefinition loin = body.addOrReplaceChild("loin",
                CubeListBuilder.create().texOffs(90, 95).addBox(-5.0F, -2.0F, -1.0F, 10.0F, 4.0F, 15.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.2269F, 0.0F, 0.0F));
        PartDefinition keel = body.addOrReplaceChild("keel",
                CubeListBuilder.create().texOffs(140, 95).addBox(-6.0F, -2.0F, -2.0F, 12.0F, 4.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 5.9F, -1.0F, 0.1745F, 0.0F, 0.0F));
        PartDefinition leftShield = body.addOrReplaceChild("leftShield",
                CubeListBuilder.create().texOffs(0, 114).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 12.0F, 12.0F),
                PartPose.offsetAndRotation(8.55F, -1.7F, -7.0F, -0.3316F, -0.1396F, -0.1047F));
        PartDefinition leftMantle = leftShield.addOrReplaceChild("leftMantle",
                CubeListBuilder.create().texOffs(74, 160).addBox(-0.5F, -0.7F, -5.5F, 1.0F, 6.0F, 11.0F),
                PartPose.offsetAndRotation(1.87F, -5.7F, 0.3F, -0.12F, 0.0F, 0.03F));
        PartDefinition rightShield = body.addOrReplaceChild("rightShield",
                CubeListBuilder.create().texOffs(154, 114).addBox(-2.0F, -6.0F, -6.0F, 4.0F, 12.0F, 12.0F),
                PartPose.offsetAndRotation(-8.55F, -1.7F, -7.0F, -0.3316F, 0.1396F, 0.1047F));
        PartDefinition rightMantle = rightShield.addOrReplaceChild("rightMantle",
                CubeListBuilder.create().texOffs(100, 160).addBox(-0.5F, -0.7F, -5.5F, 1.0F, 6.0F, 11.0F),
                PartPose.offsetAndRotation(-1.87F, -5.7F, 0.3F, -0.12F, 0.0F, -0.03F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
