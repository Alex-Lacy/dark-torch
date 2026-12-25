// Written by tools/sculpt.py from tools/creatures/astrologer.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A blind man in the night sky, looking up. */
public class AstrologerModel extends EntityModel<LivingEntityRenderState> {
    public AstrologerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hem",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-9F, -11F, -7.5F, 18F, 11F, 15F)
                        .texOffs(0, 39).addBox(-10F, -5F, -8.5F, 20F, 5F, 17F)
                        .texOffs(0, 85).addBox(-4F, -1.5F, -10F, 3F, 2F, 4F)
                        .texOffs(14, 85).addBox(1F, -1.5F, -10F, 3F, 2F, 4F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-7.5F, -2F, -6F, 15F, 9F, 12F)
                        .texOffs(114, 0).addBox(-8.5F, 5F, -7F, 17F, 11F, 14F)
                        .texOffs(0, 61).addBox(-7F, -2.5F, -5.5F, 14F, 2F, 11F),
                PartPose.offset(0F, -2F, 0F));
        body.addOrReplaceChild("sash",
                CubeListBuilder.create()
                        .texOffs(126, 39).addBox(-2F, 0F, -0.6F, 4F, 15F, 1F)
                        .texOffs(130, 85).addBox(-2F, 13F, -0.7F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(3F, -1F, -6F, -0.069813F, 0F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-6.5F, -17F, -4.5F, 13F, 17F, 9F)
                        .texOffs(250, 0).addBox(-1F, -17F, -5F, 2F, 17F, 1F)
                        .texOffs(136, 39).addBox(-8.5F, -18F, -5F, 17F, 4F, 10F)
                        .texOffs(92, 61).addBox(-9F, -14.5F, -5.4F, 18F, 1F, 11F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(84, 74).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -17F, 0.5F, -0.34907F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(94, 39).addBox(-4F, -8F, -4F, 8F, 9F, 8F)
                        .texOffs(248, 74).addBox(-1F, -5F, -5.4F, 2F, 4F, 2F)
                        .texOffs(46, 85).addBox(-4.6F, -5F, -1F, 1F, 3F, 2F)
                        .texOffs(52, 85).addBox(3.6F, -5F, -1F, 1F, 3F, 2F)
                        .texOffs(210, 61).addBox(-4.4F, -4F, 0F, 9F, 6F, 5F),
                PartPose.offsetAndRotation(0F, -3.5F, 0F, -0.24435F, 0F, 0F));
        head.addOrReplaceChild("beard",
                CubeListBuilder.create()
                        .texOffs(100, 74).addBox(-3.5F, -1F, -1F, 7F, 6F, 3F)
                        .texOffs(120, 74).addBox(-2.5F, 4F, -0.8F, 5F, 6F, 2F)
                        .texOffs(214, 74).addBox(-1.5F, 9F, -0.6F, 3F, 5F, 2F),
                PartPose.offset(0F, 0.5F, -3.5F));
        PartDefinition cap = head.addOrReplaceChild("cap",
                CubeListBuilder.create()
                        .texOffs(150, 61).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(0, 74).addBox(-4.8F, 0.4F, -4.8F, 10F, 1F, 10F)
                        .texOffs(134, 74).addBox(-3F, -4F, -3F, 6F, 2F, 6F)
                        .texOffs(252, 39).addBox(-0.5F, -10F, -0.5F, 1F, 7F, 1F)
                        .texOffs(102, 85).addBox(-1F, -11F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -8F, 0F));
        PartDefinition ring0 = cap.addOrReplaceChild("ring_0",
                CubeListBuilder.create()
                        .texOffs(180, 85).addBox(-7F, -0.5F, -7F, 14F, 1F, 1F)
                        .texOffs(210, 85).addBox(-7F, -0.5F, 6F, 14F, 1F, 1F)
                        .texOffs(218, 39).addBox(-7F, -0.5F, -6F, 1F, 1F, 12F)
                        .texOffs(50, 61).addBox(6F, -0.5F, -6F, 1F, 1F, 12F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0.40143F));
        cap.addOrReplaceChild("ring_1",
                CubeListBuilder.create()
                        .texOffs(0, 91).addBox(-6F, -0.5F, -6F, 12F, 1F, 1F)
                        .texOffs(26, 91).addBox(-6F, -0.5F, 5F, 12F, 1F, 1F)
                        .texOffs(40, 74).addBox(-6F, -0.5F, -5F, 1F, 1F, 10F)
                        .texOffs(62, 74).addBox(5F, -0.5F, -5F, 1F, 1F, 10F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 1.0821F, 0F, 0F));
        ring0.addOrReplaceChild("star",
                CubeListBuilder.create()
                        .texOffs(110, 85).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(6.5F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(74, 39).addBox(-2.5F, -1.5F, -2.5F, 5F, 13F, 5F),
                PartPose.offset(7.5F, -15.5F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(238, 61).addBox(-2F, -1F, -2F, 4F, 7F, 4F)
                        .texOffs(186, 61).addBox(-3F, 4F, -3F, 6F, 6F, 6F)
                        .texOffs(224, 74).addBox(-3.2F, 9F, -3.2F, 6F, 1F, 6F)
                        .texOffs(158, 74).addBox(-1F, 6F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 11F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(28, 85).addBox(-1F, -0.5F, -1.5F, 2F, 3F, 3F),
                PartPose.offset(0F, 11.5F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(176, 0).addBox(-2.5F, -1.5F, -2.5F, 5F, 19F, 5F),
                PartPose.offset(-7.5F, -15.5F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(76, 61).addBox(-2F, -1F, -2F, 4F, 9F, 4F)
                        .texOffs(190, 39).addBox(-3.5F, 6F, -3.5F, 7F, 7F, 7F)
                        .texOffs(166, 74).addBox(-3.7F, 12F, -3.7F, 7F, 1F, 7F)
                        .texOffs(244, 39).addBox(-1F, 8F, -1F, 2F, 11F, 2F),
                PartPose.offset(0F, 17F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(194, 74).addBox(-1F, -0.5F, -2F, 2F, 4F, 4F),
                PartPose.offset(0F, 18.5F, 0F));
        PartDefinition fingerLeft0 = handLeft.addOrReplaceChild("finger_left_0",
                CubeListBuilder.create()
                        .texOffs(140, 85).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 2F, -1.2F, -0.10472F, 0F, 0F));
        fingerLeft0.addOrReplaceChild("tip_left_0",
                CubeListBuilder.create()
                        .texOffs(144, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 2.4F, 0F));
        PartDefinition fingerLeft1 = handLeft.addOrReplaceChild("finger_left_1",
                CubeListBuilder.create()
                        .texOffs(118, 85).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 2F, -0.4F, -0.034907F, 0F, 0F));
        fingerLeft1.addOrReplaceChild("tip_left_1",
                CubeListBuilder.create()
                        .texOffs(148, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 3.4F, 0F));
        PartDefinition fingerLeft2 = handLeft.addOrReplaceChild("finger_left_2",
                CubeListBuilder.create()
                        .texOffs(122, 85).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 2F, 0.4F, 0.034907F, 0F, 0F));
        fingerLeft2.addOrReplaceChild("tip_left_2",
                CubeListBuilder.create()
                        .texOffs(152, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 3.4F, 0F));
        PartDefinition fingerLeft3 = handLeft.addOrReplaceChild("finger_left_3",
                CubeListBuilder.create()
                        .texOffs(156, 85).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 2F, 1.2F, 0.10472F, 0F, 0F));
        fingerLeft3.addOrReplaceChild("tip_left_3",
                CubeListBuilder.create()
                        .texOffs(160, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 2.4F, 0F));
        handLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(126, 85).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0.5F, -1.5F, -0.73304F, 0F, 0F));
        PartDefinition fingerRight0 = handRight.addOrReplaceChild("finger_right_0",
                CubeListBuilder.create()
                        .texOffs(58, 85).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3F, -1.6F, -0.10472F, 0F, 0F));
        fingerRight0.addOrReplaceChild("tip_right_0",
                CubeListBuilder.create()
                        .texOffs(62, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition fingerRight1 = handRight.addOrReplaceChild("finger_right_1",
                CubeListBuilder.create()
                        .texOffs(38, 85).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 3F, -0.55F, -0.034907F, 0F, 0F));
        fingerRight1.addOrReplaceChild("tip_right_1",
                CubeListBuilder.create()
                        .texOffs(66, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition fingerRight2 = handRight.addOrReplaceChild("finger_right_2",
                CubeListBuilder.create()
                        .texOffs(42, 85).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 0.5F, 0.034907F, 0F, 0F));
        fingerRight2.addOrReplaceChild("tip_right_2",
                CubeListBuilder.create()
                        .texOffs(70, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition fingerRight3 = handRight.addOrReplaceChild("finger_right_3",
                CubeListBuilder.create()
                        .texOffs(74, 85).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3F, 1.55F, 0.10472F, 0F, 0F));
        fingerRight3.addOrReplaceChild("tip_right_3",
                CubeListBuilder.create()
                        .texOffs(78, 85).addBox(-0.5F, -0.2F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 4F, 0F));
        handRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(82, 85).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.5F, -1.5F, -0.73304F, 0F, 0F));
        handRight.addOrReplaceChild("rod",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -22F, -0.5F, 1F, 38F, 1F)
                        .texOffs(86, 85).addBox(-1F, 14F, -1F, 2F, 3F, 2F)
                        .texOffs(94, 85).addBox(-1F, -24F, -1F, 2F, 3F, 2F)
                        .texOffs(206, 74).addBox(-2F, -31F, -0.5F, 1F, 7F, 1F)
                        .texOffs(210, 74).addBox(1F, -31F, -0.5F, 1F, 7F, 1F)
                        .texOffs(240, 85).addBox(-1F, -31F, -0.5F, 2F, 1F, 1F)
                        .texOffs(246, 85).addBox(-1F, -25F, -0.5F, 2F, 1F, 1F)
                        .texOffs(52, 91).addBox(-3F, -20F, -0.5F, 6F, 1F, 1F)
                        .texOffs(164, 85).addBox(-1F, -5F, -1F, 2F, 1F, 2F)
                        .texOffs(172, 85).addBox(-1F, 2F, -1F, 2F, 1F, 2F),
                PartPose.offset(0F, 1.5F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
