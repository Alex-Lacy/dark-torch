// Written by tools/sculpt.py from tools/creatures/watcher.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** I never saw it. I saw my own footprints fill in behind me. */
public class WatcherModel extends EntityModel<LivingEntityRenderState> {
    public WatcherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition frame = root.addOrReplaceChild("frame",
                CubeListBuilder.create(),
                PartPose.offset(0F, -9F, 0F));
        PartDefinition body = frame.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(32, 105).addBox(-2.5F, -3F, -1.5F, 5F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(8, 50).addBox(-1F, -15F, -0.6F, 2F, 15F, 2F)
                        .texOffs(22, 113).addBox(-1.9F, -2.8F, -2F, 5F, 2F, 4F)
                        .texOffs(78, 113).addBox(-2.8F, -5.8F, -1.2F, 4F, 2F, 3F)
                        .texOffs(48, 105).addBox(-3.1F, -8.8F, -2.7F, 8F, 2F, 5F)
                        .texOffs(74, 105).addBox(-4.5F, -11.8F, -3.1F, 7F, 2F, 5F)
                        .texOffs(52, 95).addBox(-4.7F, -14.8F, -3.3F, 10F, 2F, 6F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition shoulders = trunk.addOrReplaceChild("shoulders",
                CubeListBuilder.create()
                        .texOffs(84, 95).addBox(-6.5F, -3F, -2.5F, 13F, 3F, 5F)
                        .texOffs(92, 113).addBox(-5F, -4F, -2F, 9F, 1F, 4F)
                        .texOffs(40, 120).addBox(4F, -3.6F, -1.6F, 3F, 1F, 3F)
                        .texOffs(52, 120).addBox(-4F, -5F, -1.4F, 5F, 1F, 3F),
                PartPose.offset(0F, -15F, 0F));
        shoulders.addOrReplaceChild("fall_0",
                CubeListBuilder.create()
                        .texOffs(22, 28).addBox(0F, 0F, -0.5F, 4F, 19F, 1F),
                PartPose.offsetAndRotation(-6.4F, -0.4F, -2.7F, -0.069813F, 0F, -0.034907F));
        shoulders.addOrReplaceChild("fall_1",
                CubeListBuilder.create()
                        .texOffs(92, 50).addBox(0F, 0F, -0.5F, 4F, 12F, 1F),
                PartPose.offsetAndRotation(-2.2F, -0.4F, -3F, -0.034907F, 0F, 0F));
        shoulders.addOrReplaceChild("fall_2",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(0F, 0F, -0.5F, 4F, 24F, 1F),
                PartPose.offsetAndRotation(2.2F, -0.4F, -2.7F, -0.05236F, 0F, 0.034907F));
        shoulders.addOrReplaceChild("fall_3",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, 0F, -0.5F, 6F, 27F, 1F),
                PartPose.offsetAndRotation(-5.4F, -0.4F, 2.7F, 0.069813F, 0F, -0.034907F));
        shoulders.addOrReplaceChild("fall_4",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(0F, 0F, -0.5F, 5F, 21F, 1F),
                PartPose.offsetAndRotation(0.8F, -0.4F, 2.9F, 0.10472F, 0F, 0F));
        body.addOrReplaceChild("hem_0",
                CubeListBuilder.create()
                        .texOffs(36, 50).addBox(0F, 0F, -0.5F, 2F, 15F, 1F),
                PartPose.offsetAndRotation(-2.8F, -1F, -1.7F, -0.087266F, 0F, 0F));
        body.addOrReplaceChild("hem_1",
                CubeListBuilder.create()
                        .texOffs(32, 28).addBox(0F, 0F, -0.5F, 3F, 19F, 1F),
                PartPose.offsetAndRotation(0.6F, -1F, -1.9F, -0.05236F, 0F, 0F));
        body.addOrReplaceChild("hem_2",
                CubeListBuilder.create()
                        .texOffs(12, 28).addBox(0F, 0F, -0.5F, 4F, 21F, 1F),
                PartPose.offsetAndRotation(-1.8F, -1F, 1.8F, 0.10472F, 0F, 0F));
        PartDefinition neck = shoulders.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(120, 95).addBox(-1F, -5F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -3F, -0.4F, 0.24435F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(102, 50).addBox(-2.5F, -8F, -2.6F, 5F, 7F, 6F)
                        .texOffs(16, 50).addBox(-2F, -9.2F, -3.1F, 4F, 11F, 6F)
                        .texOffs(0, 105).addBox(-1.5F, -7.4F, -3.5F, 3F, 7F, 1F)
                        .texOffs(40, 113).addBox(-1.5F, 1F, -2.7F, 3F, 2F, 4F)
                        .texOffs(0, 120).addBox(-1.5F, -10F, -1.8F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, -4.6F, -0.4F, -0.24435F, 0F, 0F));
        PartDefinition ring = head.addOrReplaceChild("ring",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.6F, -5.4F, 4.6F, -0.24435F, 0F, 0.22689F));
        ring.addOrReplaceChild("ring0",
                CubeListBuilder.create()
                        .texOffs(112, 125).addBox(-1.5F, -8.6F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.1293F));
        ring.addOrReplaceChild("ring1",
                CubeListBuilder.create()
                        .texOffs(84, 120).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.4435F));
        ring.addOrReplaceChild("ring2",
                CubeListBuilder.create()
                        .texOffs(92, 120).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7576F));
        ring.addOrReplaceChild("ring3",
                CubeListBuilder.create()
                        .texOffs(100, 120).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.0718F));
        ring.addOrReplaceChild("ring4",
                CubeListBuilder.create()
                        .texOffs(108, 120).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.3859F));
        ring.addOrReplaceChild("ring5",
                CubeListBuilder.create()
                        .texOffs(116, 120).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.7001F));
        ring.addOrReplaceChild("ring6",
                CubeListBuilder.create()
                        .texOffs(0, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.0143F));
        ring.addOrReplaceChild("ring7",
                CubeListBuilder.create()
                        .texOffs(8, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3284F));
        ring.addOrReplaceChild("ring8",
                CubeListBuilder.create()
                        .texOffs(16, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.6426F));
        ring.addOrReplaceChild("ring9",
                CubeListBuilder.create()
                        .texOffs(24, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.9567F));
        ring.addOrReplaceChild("ring10",
                CubeListBuilder.create()
                        .texOffs(32, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.2709F));
        ring.addOrReplaceChild("ring11",
                CubeListBuilder.create()
                        .texOffs(40, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.5851F));
        ring.addOrReplaceChild("ring12",
                CubeListBuilder.create()
                        .texOffs(48, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0.3F, 0F, 0F, 0F, 0F, 5.9865F));
        ring.addOrReplaceChild("ring13",
                CubeListBuilder.create()
                        .texOffs(56, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(1.1F, -0.5F, 0F, 0F, 0F, 6.4577F));
        ring.addOrReplaceChild("gap0",
                CubeListBuilder.create()
                        .texOffs(64, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 6.5275F));
        ring.addOrReplaceChild("gap1",
                CubeListBuilder.create()
                        .texOffs(72, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 6.8417F));
        ring.addOrReplaceChild("gap2",
                CubeListBuilder.create()
                        .texOffs(80, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 7.1558F));
        ring.addOrReplaceChild("gap3",
                CubeListBuilder.create()
                        .texOffs(88, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 7.47F));
        ring.addOrReplaceChild("gap4",
                CubeListBuilder.create()
                        .texOffs(96, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 7.7842F));
        ring.addOrReplaceChild("gap5",
                CubeListBuilder.create()
                        .texOffs(104, 125).addBox(-1.5F, -8.6F, -0.5F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 8.0983F));
        PartDefinition leftArm = shoulders.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(80, 82).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(60, 50).addBox(-1F, 5F, -1F, 2F, 13F, 2F),
                PartPose.offset(6F, -1.6F, 0F));
        leftArm.addOrReplaceChild("fall_arm_left",
                CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-2F, 0F, -0.5F, 4F, 18F, 1F),
                PartPose.offsetAndRotation(0F, 1F, 1.3F, 0.087266F, 0F, 0F));
        PartDefinition leftFore = leftArm.addOrReplaceChild("left_fore",
                CubeListBuilder.create()
                        .texOffs(98, 105).addBox(-1.5F, -1.5F, -1.5F, 3F, 4F, 3F)
                        .texOffs(120, 28).addBox(-1F, 2F, -1F, 2F, 16F, 2F),
                PartPose.offset(0F, 17F, 0F));
        leftFore.addOrReplaceChild("fall_fore_left",
                CubeListBuilder.create()
                        .texOffs(46, 68).addBox(-1.5F, 0F, -0.5F, 3F, 12F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 1.3F, 0.069813F, 0F, 0F));
        PartDefinition leftHand = leftFore.addOrReplaceChild("left_hand",
                CubeListBuilder.create()
                        .texOffs(118, 113).addBox(-2F, -0.6F, -0.5F, 4F, 4F, 1F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition leftFinger0 = leftHand.addOrReplaceChild("left_finger0",
                CubeListBuilder.create()
                        .texOffs(54, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(-1.6F, 3F, 0F));
        leftFinger0.addOrReplaceChild("left_tip0",
                CubeListBuilder.create()
                        .texOffs(68, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition leftFinger1 = leftHand.addOrReplaceChild("left_finger1",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(-0.54F, 3F, 0F));
        leftFinger1.addOrReplaceChild("left_tip1",
                CubeListBuilder.create()
                        .texOffs(14, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition leftFinger2 = leftHand.addOrReplaceChild("left_finger2",
                CubeListBuilder.create()
                        .texOffs(124, 50).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0.52F, 3F, 0F));
        leftFinger2.addOrReplaceChild("left_tip2",
                CubeListBuilder.create()
                        .texOffs(18, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition leftFinger3 = leftHand.addOrReplaceChild("left_finger3",
                CubeListBuilder.create()
                        .texOffs(58, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(1.58F, 3F, 0F));
        leftFinger3.addOrReplaceChild("left_tip3",
                CubeListBuilder.create()
                        .texOffs(72, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 5F, 0F));
        leftHand.addOrReplaceChild("left_thumb",
                CubeListBuilder.create()
                        .texOffs(62, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-2F, 0.6F, -0.2F, 0F, 0F, 0.59341F));
        PartDefinition leftLeg = frame.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(102, 68).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F)
                        .texOffs(34, 82).addBox(-1F, 7F, -1F, 2F, 9F, 2F),
                PartPose.offset(2.2F, 0F, 0F));
        PartDefinition leftShin = leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create()
                        .texOffs(8, 105).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(68, 50).addBox(-1F, 3F, -1F, 2F, 13F, 2F),
                PartPose.offset(0F, 15F, 0F));
        leftShin.addOrReplaceChild("fall_leg_left",
                CubeListBuilder.create()
                        .texOffs(54, 68).addBox(-1.5F, 0F, -0.5F, 3F, 12F, 1F),
                PartPose.offsetAndRotation(0F, -2F, 1.4F, 0.087266F, 0F, 0F));
        PartDefinition leftFoot = leftShin.addOrReplaceChild("left_foot",
                CubeListBuilder.create(),
                PartPose.offset(0F, 15F, 0F));
        leftFoot.addOrReplaceChild("left_sole0",
                CubeListBuilder.create()
                        .texOffs(104, 82).addBox(-1.5F, 0F, -6.16F, 3F, 1F, 8F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.15708F, 0F));
        leftFoot.addOrReplaceChild("left_sole1",
                CubeListBuilder.create()
                        .texOffs(42, 82).addBox(-2.5F, 0F, -7F, 5F, 1F, 10F),
                PartPose.offsetAndRotation(0F, 1.02F, 0F, 0F, 0.22689F, 0F));
        leftFoot.addOrReplaceChild("left_sole2",
                CubeListBuilder.create()
                        .texOffs(62, 68).addBox(-2F, 0F, -9.24F, 4F, 1F, 12F),
                PartPose.offsetAndRotation(0F, 2.04F, 0F, 0F, -0.069813F, 0F));
        PartDefinition rightArm = shoulders.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(92, 82).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(76, 50).addBox(-1F, 5F, -1F, 2F, 13F, 2F),
                PartPose.offset(-6F, -1.6F, 0F));
        rightArm.addOrReplaceChild("fall_arm_right",
                CubeListBuilder.create()
                        .texOffs(42, 50).addBox(-2F, 0F, -0.5F, 4F, 15F, 1F),
                PartPose.offsetAndRotation(0F, 1F, 1.3F, 0.087266F, 0F, 0F));
        PartDefinition rightFore = rightArm.addOrReplaceChild("right_fore",
                CubeListBuilder.create()
                        .texOffs(110, 105).addBox(-1.5F, -1.5F, -1.5F, 3F, 4F, 3F)
                        .texOffs(0, 50).addBox(-1F, 2F, -1F, 2F, 16F, 2F),
                PartPose.offset(0F, 17F, 0F));
        rightFore.addOrReplaceChild("fall_fore_right",
                CubeListBuilder.create()
                        .texOffs(52, 50).addBox(-1.5F, 0F, -0.5F, 3F, 15F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 1.3F, 0.069813F, 0F, 0F));
        PartDefinition rightHand = rightFore.addOrReplaceChild("right_hand",
                CubeListBuilder.create()
                        .texOffs(22, 120).addBox(-2F, -0.6F, -0.5F, 4F, 4F, 1F),
                PartPose.offset(0F, 18F, 0F));
        PartDefinition rightFinger0 = rightHand.addOrReplaceChild("right_finger0",
                CubeListBuilder.create()
                        .texOffs(66, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(-1.6F, 3F, 0F));
        rightFinger0.addOrReplaceChild("right_tip0",
                CubeListBuilder.create()
                        .texOffs(76, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition rightFinger1 = rightHand.addOrReplaceChild("right_finger1",
                CubeListBuilder.create()
                        .texOffs(122, 105).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(-0.54F, 3F, 0F));
        rightFinger1.addOrReplaceChild("right_tip1",
                CubeListBuilder.create()
                        .texOffs(32, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rightFinger2 = rightHand.addOrReplaceChild("right_finger2",
                CubeListBuilder.create()
                        .texOffs(0, 113).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                PartPose.offset(0.52F, 3F, 0F));
        rightFinger2.addOrReplaceChild("right_tip2",
                CubeListBuilder.create()
                        .texOffs(36, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rightFinger3 = rightHand.addOrReplaceChild("right_finger3",
                CubeListBuilder.create()
                        .texOffs(70, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offset(1.58F, 3F, 0F));
        rightFinger3.addOrReplaceChild("right_tip3",
                CubeListBuilder.create()
                        .texOffs(80, 120).addBox(-0.5F, -0.2F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(0F, 5F, 0F));
        rightHand.addOrReplaceChild("right_thumb",
                CubeListBuilder.create()
                        .texOffs(74, 113).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(2F, 0.6F, -0.2F, 0F, 0F, -0.59341F));
        PartDefinition rightLeg = frame.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(114, 68).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F)
                        .texOffs(72, 82).addBox(-1F, 7F, -1F, 2F, 9F, 2F),
                PartPose.offset(-2.2F, 0F, 0F));
        PartDefinition rightShin = rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create()
                        .texOffs(20, 105).addBox(-1.5F, -1.5F, -1.5F, 3F, 5F, 3F)
                        .texOffs(84, 50).addBox(-1F, 3F, -1F, 2F, 13F, 2F),
                PartPose.offset(0F, 15F, 0F));
        rightShin.addOrReplaceChild("fall_leg_right",
                CubeListBuilder.create()
                        .texOffs(94, 68).addBox(-1.5F, 0F, -0.5F, 3F, 12F, 1F),
                PartPose.offsetAndRotation(0F, -2F, 1.4F, 0.087266F, 0F, 0F));
        PartDefinition rightFoot = rightShin.addOrReplaceChild("right_foot",
                CubeListBuilder.create(),
                PartPose.offset(0F, 15F, 0F));
        rightFoot.addOrReplaceChild("right_sole0",
                CubeListBuilder.create()
                        .texOffs(0, 95).addBox(-2F, 0F, -6.48F, 4F, 1F, 9F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.19199F, 0F));
        rightFoot.addOrReplaceChild("right_sole1",
                CubeListBuilder.create()
                        .texOffs(4, 113).addBox(-1.5F, 0F, -3.32F, 3F, 1F, 6F),
                PartPose.offsetAndRotation(0F, 1.02F, 0F, 0F, -0.29671F, 0F));
        rightFoot.addOrReplaceChild("right_sole2",
                CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-2.5F, 0F, -9.24F, 5F, 1F, 12F),
                PartPose.offsetAndRotation(0F, 2.04F, 0F, 0F, 0.087266F, 0F));
        root.addOrReplaceChild("heap",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-14F, -2F, -11F, 27F, 2F, 23F)
                        .texOffs(50, 28).addBox(-10F, -4F, -9F, 18F, 2F, 17F)
                        .texOffs(0, 68).addBox(-5F, -6F, -6F, 11F, 2F, 12F)
                        .texOffs(26, 95).addBox(-2F, -8F, -4F, 6F, 2F, 7F),
                PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
