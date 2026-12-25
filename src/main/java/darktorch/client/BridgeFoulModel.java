// Written by tools/sculpt.py from tools/creatures/separator.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It bars the edge. Each brand is something killed, and goes black as it is paid for. */
public class BridgeFoulModel extends EntityModel<LivingEntityRenderState> {
    public BridgeFoulModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(70, 45).addBox(-3.4F, -2F, -2.2F, 7F, 4F, 4F)
                        .texOffs(8, 45).addBox(-4F, -1.4F, -2.8F, 8F, 3F, 6F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition front = body.addOrReplaceChild("front",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-3.6F, 0F, -0.6F, 7F, 12F, 1F)
                        .texOffs(16, 34).addBox(-1.4F, 0F, -1.2F, 3F, 9F, 1F),
                PartPose.offset(0F, 0.6F, -2.4F));
        PartDefinition back = body.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(62, 0).addBox(-3.8F, 0F, -0.4F, 8F, 15F, 1F),
                PartPose.offset(0F, 0.6F, 2.4F));
        body.addOrReplaceChild("gore_left",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-0.5F, 0F, -2.4F, 1F, 13F, 5F),
                PartPose.offset(3.6F, 0.6F, 0F));
        body.addOrReplaceChild("gore_right",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-0.5F, 0F, -2.4F, 1F, 13F, 5F),
                PartPose.offset(-3.6F, 0.6F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(24, 34).addBox(-2.6F, -5F, -1.8F, 5F, 6F, 4F)
                        .texOffs(0, 21).addBox(-4F, -12F, -2.6F, 8F, 8F, 5F)
                        .texOffs(62, 21).addBox(-1.2F, -12F, 1.8F, 2F, 11F, 1F),
                PartPose.offset(0F, -1.4F, 0F));
        PartDefinition mantle = chest.addOrReplaceChild("mantle",
                CubeListBuilder.create()
                        .texOffs(36, 45).addBox(-5.6F, -1.4F, -3F, 11F, 3F, 6F)
                        .texOffs(42, 34).addBox(-6F, 1F, 1.4F, 12F, 8F, 2F)
                        .texOffs(70, 34).addBox(-6.2F, 1F, -3F, 4F, 5F, 5F),
                PartPose.offset(0F, -11.4F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(60, 55).addBox(-1.4F, -2F, -1.4F, 3F, 3F, 3F)
                        .texOffs(26, 21).addBox(-2.9F, -8.6F, -3F, 6F, 7F, 6F)
                        .texOffs(8, 63).addBox(-1.6F, -6.6F, -3.4F, 3F, 4F, 1F)
                        .texOffs(76, 63).addBox(-1.2F, -2.8F, -3.2F, 1F, 2F, 1F),
                PartPose.offset(0F, -12F, -1F));
        PartDefinition veil = head.addOrReplaceChild("veil",
                CubeListBuilder.create()
                        .texOffs(92, 45).addBox(-3.6F, -0.9F, -3.6F, 7F, 1F, 7F)
                        .texOffs(80, 0).addBox(-4F, 0F, -3.8F, 1F, 9F, 7F)
                        .texOffs(46, 0).addBox(3F, 0F, -3.8F, 1F, 10F, 7F)
                        .texOffs(80, 63).addBox(-3.4F, 0F, -4.1F, 7F, 2F, 1F),
                PartPose.offset(0F, -8.6F, 0F));
        PartDefinition fall = veil.addOrReplaceChild("fall",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-3.9F, -0.4F, -0.5F, 8F, 17F, 1F),
                PartPose.offset(0F, 0F, 3.4F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-1.8F, -1.8F, -1.8F, 4F, 4F, 4F)
                        .texOffs(68, 21).addBox(-1.3F, 1.6F, -1.4F, 3F, 9F, 3F)
                        .texOffs(112, 21).addBox(-2F, -1.4F, -2.2F, 4F, 7F, 4F),
                PartPose.offset(4.8F, -10F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(16, 55).addBox(-2.2F, -1.8F, -1.8F, 4F, 4F, 4F)
                        .texOffs(80, 21).addBox(-1.7F, 1.6F, -1.4F, 3F, 9F, 3F)
                        .texOffs(0, 34).addBox(-2F, -1.4F, -2.2F, 4F, 7F, 4F),
                PartPose.offset(-4.8F, -10F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(72, 55).addBox(-1.5F, -1.3F, -1.6F, 3F, 3F, 3F)
                        .texOffs(92, 21).addBox(-1.2F, 1F, -1.3F, 2F, 9F, 3F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(84, 55).addBox(-1.5F, -1.3F, -1.6F, 3F, 3F, 3F)
                        .texOffs(102, 21).addBox(-0.8F, 1F, -1.3F, 2F, 9F, 3F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(88, 34).addBox(-1F, -0.8F, -2.4F, 2F, 5F, 5F)
                        .texOffs(16, 63).addBox(-0.8F, 4F, -2.4F, 1F, 4F, 1F)
                        .texOffs(120, 45).addBox(-0.8F, 4F, -1.1F, 1F, 5F, 1F)
                        .texOffs(124, 45).addBox(-0.8F, 4F, 0.2F, 1F, 5F, 1F)
                        .texOffs(20, 63).addBox(-0.8F, 4F, 1.5F, 1F, 4F, 1F)
                        .texOffs(24, 63).addBox(-0.8F, 1F, -3.6F, 1F, 4F, 1F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(102, 34).addBox(-1F, -0.8F, -2.4F, 2F, 5F, 5F)
                        .texOffs(28, 63).addBox(-0.2F, 4F, -2.4F, 1F, 4F, 1F)
                        .texOffs(96, 55).addBox(-0.2F, 4F, -1.1F, 1F, 5F, 1F)
                        .texOffs(100, 55).addBox(-0.2F, 4F, 0.2F, 1F, 5F, 1F)
                        .texOffs(32, 63).addBox(-0.2F, 4F, 1.5F, 1F, 4F, 1F)
                        .texOffs(36, 63).addBox(-0.2F, 1F, -3.6F, 1F, 4F, 1F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.6F, -0.6F, -1.7F, 3F, 10F, 3F),
                PartPose.offset(1.9F, 1F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(50, 21).addBox(-1.4F, -0.6F, -1.7F, 3F, 10F, 3F),
                PartPose.offset(-1.9F, 1F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(104, 55).addBox(-1.3F, -1.2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(116, 34).addBox(-1F, 1.4F, -1.2F, 2F, 8F, 2F),
                PartPose.offset(0F, 9F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(116, 55).addBox(-1.7F, -1.2F, -1.5F, 3F, 3F, 3F)
                        .texOffs(0, 45).addBox(-1F, 1.4F, -1.2F, 2F, 8F, 2F),
                PartPose.offset(0F, 9F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(32, 55).addBox(-1.1F, -0.4F, -3.6F, 2F, 2F, 5F),
                PartPose.offset(0F, 8.6F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(46, 55).addBox(-0.9F, -0.4F, -3.6F, 2F, 2F, 5F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition bow = handLeft.addOrReplaceChild("bow",
                CubeListBuilder.create()
                        .texOffs(56, 63).addBox(-0.5F, -1.6F, -0.9F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 3.4F, -0.4F, 1.5708F, 0F, 0F));
        PartDefinition bowUp = bow.addOrReplaceChild("bow_up",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(0F, -1.4F, -0.4F, -0.38397F, 0F, 0F));
        PartDefinition bowLow = bow.addOrReplaceChild("bow_low",
                CubeListBuilder.create()
                        .texOffs(124, 34).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 1.4F, -0.4F, 0.38397F, 0F, 0F));
        bowUp.addOrReplaceChild("bow_tip",
                CubeListBuilder.create()
                        .texOffs(40, 63).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -7.6F, 0F, 0.69813F, 0F, 0F));
        bowLow.addOrReplaceChild("bow_toe",
                CubeListBuilder.create()
                        .texOffs(44, 63).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 7.6F, 0F, -0.69813F, 0F, 0F));
        handRight.addOrReplaceChild("shaft",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -1F, -0.5F, 1F, 20F, 1F)
                        .texOffs(60, 63).addBox(-1F, 19F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 5F, -1F));
        front.addOrReplaceChild("brand_0",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-2.4F, 4F, -0.7F, 0F, 0F, -0.74575F));
        front.addOrReplaceChild("spent_0",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-2.4F, 4F, -0.7F, 0F, 0F, -0.74575F));
        thighRight.addOrReplaceChild("brand_1",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 4.6F, -1.8F, 0F, 0F, -0.24399F));
        thighRight.addOrReplaceChild("spent_1",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(0.5F, -1F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 4.6F, -1.8F, 0F, 0F, -0.24399F));
        chest.addOrReplaceChild("brand_2",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -8.4F, -2.7F, 0F, 0F, -0.04331F));
        chest.addOrReplaceChild("spent_2",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.3F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -8.4F, -2.7F, 0F, 0F, -0.04331F));
        chest.addOrReplaceChild("brand_3",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(0.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-2.6F, -6.6F, -2.7F, 0F, 0F, 0.096412F));
        chest.addOrReplaceChild("spent_3",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(0.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-2.6F, -6.6F, -2.7F, 0F, 0F, 0.096412F));
        chest.addOrReplaceChild("brand_4",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.4F, -2.6F, -1.9F, 0F, 0F, -0.84031F));
        chest.addOrReplaceChild("spent_4",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(0.5F, 0F, -0.3F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-1.5F, 0F, -0.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.4F, -2.6F, -1.9F, 0F, 0F, -0.84031F));
        armRight.addOrReplaceChild("brand_5",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-0.2F, 7.4F, -1.5F, 0F, 0F, -0.70042F));
        armRight.addOrReplaceChild("spent_5",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-0.2F, 7.4F, -1.5F, 0F, 0F, -0.70042F));
        foreLeft.addOrReplaceChild("brand_6",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 7F, -1.4F, 0F, 0F, -0.62206F));
        foreLeft.addOrReplaceChild("spent_6",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(0.5F, -1F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.2F, 7F, -1.4F, 0F, 0F, -0.62206F));
        foreRight.addOrReplaceChild("brand_7",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.2F, 4F, -1.4F, 0F, 0F, 0.69958F));
        foreRight.addOrReplaceChild("spent_7",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.3F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-0.2F, 4F, -1.4F, 0F, 0F, 0.69958F));
        chest.addOrReplaceChild("brand_8",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(0.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, -6.4F, -2.7F, 0F, 0F, -0.56245F));
        chest.addOrReplaceChild("spent_8",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(0.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, -6.4F, -2.7F, 0F, 0F, -0.56245F));
        armLeft.addOrReplaceChild("brand_9",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 7.6F, -1.5F, 0F, 0F, -0.40743F));
        armLeft.addOrReplaceChild("spent_9",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(0.5F, 0F, -0.3F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-1.5F, 0F, -0.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 7.6F, -1.5F, 0F, 0F, -0.40743F));
        back.addOrReplaceChild("brand_10",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(1.8F, 8F, 0.7F, 0F, 0F, -0.47941F));
        back.addOrReplaceChild("spent_10",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.7F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(1.8F, 8F, 0.7F, 0F, 0F, -0.47941F));
        fall.addOrReplaceChild("brand_11",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.6F, 5F, 0.5F, 0F, 0F, -0.82715F));
        fall.addOrReplaceChild("spent_11",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.7F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(0.5F, -1F, -0.7F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.6F, 5F, 0.5F, 0F, 0F, -0.82715F));
        foreLeft.addOrReplaceChild("brand_12",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -1.4F, 0F, 0F, 0.13577F));
        foreLeft.addOrReplaceChild("spent_12",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.3F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -1.4F, 0F, 0F, 0.13577F));
        chest.addOrReplaceChild("brand_13",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(0.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, -10.2F, -2.7F, 0F, 0F, -0.11363F));
        chest.addOrReplaceChild("spent_13",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(0.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, -10.2F, -2.7F, 0F, 0F, -0.11363F));
        foreRight.addOrReplaceChild("brand_14",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, 8F, -1.4F, 0F, 0F, 0.51768F));
        foreRight.addOrReplaceChild("spent_14",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(0.5F, 0F, -0.3F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-1.5F, 0F, -0.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, 8F, -1.4F, 0F, 0F, 0.51768F));
        armLeft.addOrReplaceChild("brand_15",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(1.8F, 6.8F, 1.8F, -0.7725F, 0F, 0F));
        armLeft.addOrReplaceChild("spent_15",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.7F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(1.8F, 6.8F, 1.8F, -0.7725F, 0F, 0F));
        thighLeft.addOrReplaceChild("brand_16",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 6F, -1.8F, 0F, 0F, -0.17549F));
        thighLeft.addOrReplaceChild("spent_16",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(0.5F, -1F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 6F, -1.8F, 0F, 0F, -0.17549F));
        chest.addOrReplaceChild("brand_17",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-2.4F, -10F, -2.7F, 0F, 0F, -0.68642F));
        chest.addOrReplaceChild("spent_17",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.3F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-2.4F, -10F, -2.7F, 0F, 0F, -0.68642F));
        front.addOrReplaceChild("brand_18",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(0.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, 5.6F, -0.7F, 0F, 0F, -0.70944F));
        front.addOrReplaceChild("spent_18",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(0.5F, -2F, -0.3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.4F, 5.6F, -0.7F, 0F, 0F, -0.70944F));
        back.addOrReplaceChild("brand_19",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-2F, 5F, 0.7F, 0F, 0F, -0.83514F));
        back.addOrReplaceChild("spent_19",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.5F, -2F, -0.7F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(0.5F, 0F, -0.7F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-1.5F, 0F, -0.7F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-2F, 5F, 0.7F, 0F, 0F, -0.83514F));
        mantle.addOrReplaceChild("brand_20",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.4F, 3.4F, 0F, 0F, 0.27312F));
        mantle.addOrReplaceChild("spent_20",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.7F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.4F, 3.4F, 0F, 0F, 0.27312F));
        foreLeft.addOrReplaceChild("brand_21",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(-0.5F, -1F, 0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.9F, 5F, 0.9F, 0.62745F, 0F, 0F));
        foreLeft.addOrReplaceChild("spent_21",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.7F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(-0.7F, -1F, 0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.9F, 5F, 0.9F, 0.62745F, 0F, 0F));
        mantle.addOrReplaceChild("brand_22",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(3.4F, 5F, 3.4F, 0F, 0F, -0.47054F));
        mantle.addOrReplaceChild("spent_22",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.7F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.7F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(3.4F, 5F, 3.4F, 0F, 0F, -0.47054F));
        armRight.addOrReplaceChild("brand_23",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -1.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(-0.5F, -2F, 0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1.4F, 7F, -1.4F, -0.72278F, 0F, 0F));
        armRight.addOrReplaceChild("spent_23",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.3F, -2F, -1.5F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(-0.3F, -2F, 0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1.4F, 7F, -1.4F, -0.72278F, 0F, 0F));
        foreRight.addOrReplaceChild("brand_24",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(-0.5F, 0F, 0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-0.5F, 0F, -1.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.2F, 6F, -1.3F, -0.73676F, 0F, 0F));
        foreRight.addOrReplaceChild("spent_24",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.3F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(-0.3F, 0F, 0.5F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-0.3F, 0F, -1.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.2F, 6F, -1.3F, -0.73676F, 0F, 0F));
        shinRight.addOrReplaceChild("brand_25",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 4.6F, -1.3F, 0F, 0F, 0.77795F));
        shinRight.addOrReplaceChild("spent_25",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 4.6F, -1.3F, 0F, 0F, 0.77795F));
        chest.addOrReplaceChild("brand_26",
                CubeListBuilder.create()
                        .texOffs(48, 63).addBox(-0.5F, -2F, -0.5F, 1F, 4F, 1F)
                        .texOffs(96, 63).addBox(0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-0.6F, -4F, -1.9F, 0F, 0F, -0.17132F));
        chest.addOrReplaceChild("spent_26",
                CubeListBuilder.create()
                        .texOffs(52, 63).addBox(-0.5F, -2F, -0.3F, 1F, 4F, 1F)
                        .texOffs(100, 63).addBox(0.5F, -1F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-0.6F, -4F, -1.9F, 0F, 0F, -0.17132F));
        mantle.addOrReplaceChild("brand_27",
                CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F)
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-3.6F, 4F, 3.4F, 0F, 0F, 0.056392F));
        mantle.addOrReplaceChild("spent_27",
                CubeListBuilder.create()
                        .texOffs(4, 63).addBox(-0.5F, -2F, -0.7F, 1F, 5F, 1F)
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.7F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-3.6F, 4F, 3.4F, 0F, 0F, 0.056392F));
        fall.addOrReplaceChild("brand_28",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-1.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(68, 63).addBox(0.5F, -2F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1.6F, 9F, 0.5F, 0F, 0F, -0.38442F));
        fall.addOrReplaceChild("spent_28",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-1.5F, -2F, -0.7F, 1F, 3F, 1F)
                        .texOffs(72, 63).addBox(0.5F, -2F, -0.7F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1.6F, 9F, 0.5F, 0F, 0F, -0.38442F));
        head.addOrReplaceChild("brand_29",
                CubeListBuilder.create()
                        .texOffs(68, 63).addBox(-0.5F, -2F, -0.5F, 1F, 3F, 1F)
                        .texOffs(104, 63).addBox(0.5F, 0F, -0.5F, 1F, 1F, 1F)
                        .texOffs(104, 63).addBox(-1.5F, 0F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.7F, -6.8F, -3F, 0F, 0F, -0.82363F));
        head.addOrReplaceChild("spent_29",
                CubeListBuilder.create()
                        .texOffs(72, 63).addBox(-0.5F, -2F, -0.3F, 1F, 3F, 1F)
                        .texOffs(108, 63).addBox(0.5F, 0F, -0.3F, 1F, 1F, 1F)
                        .texOffs(108, 63).addBox(-1.5F, 0F, -0.3F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.7F, -6.8F, -3F, 0F, 0F, -0.82363F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
