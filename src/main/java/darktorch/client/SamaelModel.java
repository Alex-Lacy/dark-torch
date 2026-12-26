// Written by tools/sculpt.py from tools/creatures/samael.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** He never told you a thing that was not half so. */
public class SamaelModel extends EntityModel<LivingEntityRenderState> {
    public SamaelModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition desk = root.addOrReplaceChild("desk",
                CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-20F, -18F, -26F, 40F, 2F, 16F)
                        .texOffs(126, 0).addBox(-20.4F, -18.4F, -26.4F, 2F, 3F, 17F)
                        .texOffs(164, 0).addBox(18.8F, -18.4F, -26.4F, 2F, 3F, 17F)
                        .texOffs(0, 0).addBox(-19F, -16F, -25F, 10F, 16F, 14F)
                        .texOffs(48, 0).addBox(9F, -16F, -25F, 10F, 16F, 14F)
                        .texOffs(128, 64).addBox(-9F, -16F, -24F, 18F, 13F, 1F)
                        .texOffs(0, 119).addBox(-8F, -18.7F, -20F, 8F, 1F, 9F)
                        .texOffs(34, 119).addBox(0.4F, -18.7F, -20F, 8F, 1F, 9F)
                        .texOffs(120, 107).addBox(-8.6F, -18.4F, -20.6F, 17F, 1F, 10F)
                        .texOffs(64, 93).addBox(11F, -23F, -24F, 7F, 5F, 8F)
                        .texOffs(68, 119).addBox(11.6F, -25F, -23F, 6F, 2F, 7F)
                        .texOffs(174, 107).addBox(-18F, -21F, -24F, 6F, 3F, 8F)
                        .texOffs(194, 119).addBox(-13.4F, -21F, -15F, 3F, 3F, 3F)
                        .texOffs(86, 129).addBox(-12.6F, -21.2F, -14.2F, 1F, 1F, 1F)
                        .texOffs(206, 119).addBox(11.8F, -26F, -21.6F, 5F, 1F, 5F)
                        .texOffs(182, 119).addBox(12.8F, -30F, -20.6F, 3F, 4F, 3F)
                        .texOffs(226, 119).addBox(12.2F, -31F, -21.2F, 5F, 1F, 5F)
                        .texOffs(74, 129).addBox(13.4F, -32.4F, -20F, 2F, 1F, 2F)
                        .texOffs(0, 129).addBox(-16.4F, -22.6F, -21F, 2F, 2F, 4F),
                PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("stool",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(-6F, -13.6F, -4F, 12F, 2F, 10F)
                        .texOffs(240, 30).addBox(-5.4F, -11.6F, -3.4F, 2F, 12F, 2F)
                        .texOffs(248, 30).addBox(3.4F, -11.6F, -3.4F, 2F, 12F, 2F)
                        .texOffs(230, 48).addBox(-5.4F, -11.6F, 3.4F, 2F, 12F, 2F)
                        .texOffs(238, 48).addBox(3.4F, -11.6F, 3.4F, 2F, 12F, 2F),
                PartPose.offset(0F, 24F, 0F));
        desk.addOrReplaceChild("rope",
                CubeListBuilder.create()
                        .texOffs(166, 64).addBox(-0.7F, -0.9F, -13F, 1F, 1F, 13F)
                        .texOffs(202, 0).addBox(-0.7F, -0.9F, -14.2F, 1F, 18F, 1F)
                        .texOffs(246, 48).addBox(-1F, 16.4F, -17F, 1F, 1F, 4F),
                PartPose.offset(9F, -18F, -13F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(64, 48).addBox(-5F, -3F, -5F, 10F, 6F, 9F)
                        .texOffs(194, 64).addBox(-5.4F, -1.6F, -11F, 5F, 5F, 9F)
                        .texOffs(222, 64).addBox(0.8F, -1.6F, -11F, 5F, 5F, 9F)
                        .texOffs(112, 30).addBox(-4.8F, 2F, -11F, 4F, 13F, 4F)
                        .texOffs(128, 30).addBox(1.2F, 2F, -11F, 4F, 13F, 4F),
                PartPose.offset(0F, 8F, 1F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-4.6F, -15F, -3F, 9F, 16F, 6F)
                        .texOffs(44, 107).addBox(-7F, -15.4F, -3.4F, 14F, 5F, 7F)
                        .texOffs(94, 119).addBox(-4.8F, -1.4F, -3.3F, 10F, 2F, 7F),
                PartPose.offset(0F, -2F, 0F));
        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(128, 119).addBox(-1.8F, -3.4F, -1.8F, 4F, 5F, 4F)
                        .texOffs(156, 119).addBox(-3.4F, -1.6F, -3F, 7F, 2F, 6F),
                PartPose.offset(0F, -15F, -0.2F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(144, 30).addBox(-4F, -9F, -4F, 8F, 9F, 8F)
                        .texOffs(86, 107).addBox(-4.4F, -9.8F, -3F, 9F, 4F, 8F)
                        .texOffs(224, 107).addBox(-4.3F, -6F, 0.4F, 9F, 6F, 4F)
                        .texOffs(22, 129).addBox(-4.4F, -9.6F, -4.4F, 4F, 2F, 2F)
                        .texOffs(82, 129).addBox(-0.7F, -4.6F, -5F, 1F, 2F, 1F),
                PartPose.offset(0F, -3F, 0F));
        head.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(242, 0).addBox(-2F, -1F, -0.6F, 4F, 13F, 2F)
                        .texOffs(34, 129).addBox(-2.3F, 1F, -0.9F, 5F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -2F, 4F, 0.13963F, 0F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(206, 0).addBox(-2.2F, -1.6F, -2.4F, 4F, 13F, 5F),
                PartPose.offset(6.4F, -12.8F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 79).addBox(-1.4F, -1F, -1.4F, 3F, 11F, 3F)
                        .texOffs(12, 79).addBox(-2.6F, -0.8F, -2.6F, 5F, 9F, 5F),
                PartPose.offset(0F, 11F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(246, 119).addBox(-1.6F, -0.2F, -1.1F, 3F, 3F, 2F)
                        .texOffs(250, 64).addBox(-1.6F, 2.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(250, 107).addBox(-0.5F, 2.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(50, 129).addBox(0.6F, 2.6F, -0.9F, 1F, 3F, 1F),
                PartPose.offset(0F, 10.4F, 0F));
        handLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(54, 129).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1.4F, 0.8F, -0.6F, -0.41888F, 0F, 0.59341F));
        handLeft.addOrReplaceChild("slip_left",
                CubeListBuilder.create()
                        .texOffs(242, 93).addBox(-2.4F, -4F, 0F, 5F, 8F, 1F),
                PartPose.offset(0F, 3F, 1.3F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(224, 0).addBox(-2.2F, -1.6F, -2.4F, 4F, 13F, 5F),
                PartPose.offset(-6.4F, -12.8F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(32, 79).addBox(-1.4F, -1F, -1.4F, 3F, 11F, 3F)
                        .texOffs(44, 79).addBox(-2.6F, -0.8F, -2.6F, 5F, 9F, 5F),
                PartPose.offset(0F, 11F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(12, 129).addBox(-1.6F, -0.2F, -1.1F, 3F, 3F, 2F)
                        .texOffs(58, 129).addBox(-1.6F, 2.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(62, 129).addBox(-0.5F, 2.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(66, 129).addBox(0.6F, 2.6F, -0.9F, 1F, 3F, 1F),
                PartPose.offset(0F, 10.4F, 0F));
        handRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(70, 129).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(1.4F, 0.8F, -0.6F, -0.41888F, 0F, -0.59341F));
        handRight.addOrReplaceChild("slip_right",
                CubeListBuilder.create()
                        .texOffs(144, 119).addBox(-2.4F, -4F, 0F, 5F, 8F, 1F),
                PartPose.offset(0F, 3F, 1.3F));
        handRight.addOrReplaceChild("quill",
                CubeListBuilder.create()
                        .texOffs(202, 107).addBox(-0.4F, -0.4F, -9F, 1F, 1F, 10F)
                        .texOffs(94, 93).addBox(-0.2F, -2.2F, -13F, 1F, 4F, 9F),
                PartPose.offset(0.6F, 3.4F, -1.6F));
        PartDefinition wingLeft0 = chest.addOrReplaceChild("wing_left_0",
                CubeListBuilder.create()
                        .texOffs(176, 30).addBox(-0.6F, -1.6F, -0.4F, 13F, 15F, 1F),
                PartPose.offset(1.8F, -14.4F, 3.4F));
        wingLeft0.addOrReplaceChild("tip_left_0",
                CubeListBuilder.create()
                        .texOffs(204, 30).addBox(-0.6F, -1.6F, -0.3F, 17F, 15F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingLeft1 = chest.addOrReplaceChild("wing_left_1",
                CubeListBuilder.create()
                        .texOffs(102, 48).addBox(-0.6F, -1.6F, -0.4F, 13F, 14F, 1F),
                PartPose.offset(1.8F, -11.9F, 3.95F));
        wingLeft1.addOrReplaceChild("tip_left_1",
                CubeListBuilder.create()
                        .texOffs(130, 48).addBox(-0.6F, -1.6F, -0.3F, 17F, 14F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingLeft2 = chest.addOrReplaceChild("wing_left_2",
                CubeListBuilder.create()
                        .texOffs(166, 48).addBox(-0.6F, -1.6F, -0.4F, 13F, 14F, 1F),
                PartPose.offset(1.8F, -9.4F, 4.5F));
        wingLeft2.addOrReplaceChild("tip_left_2",
                CubeListBuilder.create()
                        .texOffs(194, 48).addBox(-0.6F, -1.6F, -0.3F, 17F, 14F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingLeft3 = chest.addOrReplaceChild("wing_left_3",
                CubeListBuilder.create()
                        .texOffs(64, 79).addBox(-0.6F, -1.6F, -0.4F, 13F, 13F, 1F),
                PartPose.offset(1.8F, -6.9F, 5.05F));
        wingLeft3.addOrReplaceChild("tip_left_3",
                CubeListBuilder.create()
                        .texOffs(92, 79).addBox(-0.6F, -1.6F, -0.3F, 17F, 13F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingLeft4 = chest.addOrReplaceChild("wing_left_4",
                CubeListBuilder.create()
                        .texOffs(128, 79).addBox(-0.6F, -1.6F, -0.4F, 13F, 13F, 1F),
                PartPose.offset(1.8F, -4.4F, 5.6F));
        wingLeft4.addOrReplaceChild("tip_left_4",
                CubeListBuilder.create()
                        .texOffs(156, 79).addBox(-0.6F, -1.6F, -0.3F, 17F, 13F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingLeft5 = chest.addOrReplaceChild("wing_left_5",
                CubeListBuilder.create()
                        .texOffs(114, 93).addBox(-0.6F, -1.6F, -0.4F, 13F, 12F, 1F),
                PartPose.offset(1.8F, -1.9F, 6.15F));
        wingLeft5.addOrReplaceChild("tip_left_5",
                CubeListBuilder.create()
                        .texOffs(142, 93).addBox(-0.6F, -1.6F, -0.3F, 17F, 12F, 1F),
                PartPose.offset(12F, 0.2F, 0F));
        PartDefinition wingRight0 = chest.addOrReplaceChild("wing_right_0",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-12.4F, -1.6F, -0.4F, 13F, 15F, 1F),
                PartPose.offset(-1.8F, -14.4F, 3.4F));
        wingRight0.addOrReplaceChild("tip_right_0",
                CubeListBuilder.create()
                        .texOffs(28, 48).addBox(-16.4F, -1.6F, -0.3F, 17F, 15F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        PartDefinition wingRight1 = chest.addOrReplaceChild("wing_right_1",
                CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-12.4F, -1.6F, -0.4F, 13F, 14F, 1F),
                PartPose.offset(-1.8F, -11.9F, 3.95F));
        wingRight1.addOrReplaceChild("tip_right_1",
                CubeListBuilder.create()
                        .texOffs(28, 64).addBox(-16.4F, -1.6F, -0.3F, 17F, 14F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        PartDefinition wingRight2 = chest.addOrReplaceChild("wing_right_2",
                CubeListBuilder.create()
                        .texOffs(64, 64).addBox(-12.4F, -1.6F, -0.4F, 13F, 14F, 1F),
                PartPose.offset(-1.8F, -9.4F, 4.5F));
        wingRight2.addOrReplaceChild("tip_right_2",
                CubeListBuilder.create()
                        .texOffs(92, 64).addBox(-16.4F, -1.6F, -0.3F, 17F, 14F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        PartDefinition wingRight3 = chest.addOrReplaceChild("wing_right_3",
                CubeListBuilder.create()
                        .texOffs(192, 79).addBox(-12.4F, -1.6F, -0.4F, 13F, 13F, 1F),
                PartPose.offset(-1.8F, -6.9F, 5.05F));
        wingRight3.addOrReplaceChild("tip_right_3",
                CubeListBuilder.create()
                        .texOffs(220, 79).addBox(-16.4F, -1.6F, -0.3F, 17F, 13F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        PartDefinition wingRight4 = chest.addOrReplaceChild("wing_right_4",
                CubeListBuilder.create()
                        .texOffs(0, 93).addBox(-12.4F, -1.6F, -0.4F, 13F, 13F, 1F),
                PartPose.offset(-1.8F, -4.4F, 5.6F));
        wingRight4.addOrReplaceChild("tip_right_4",
                CubeListBuilder.create()
                        .texOffs(28, 93).addBox(-16.4F, -1.6F, -0.3F, 17F, 13F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        PartDefinition wingRight5 = chest.addOrReplaceChild("wing_right_5",
                CubeListBuilder.create()
                        .texOffs(178, 93).addBox(-12.4F, -1.6F, -0.4F, 13F, 12F, 1F),
                PartPose.offset(-1.8F, -1.9F, 6.15F));
        wingRight5.addOrReplaceChild("tip_right_5",
                CubeListBuilder.create()
                        .texOffs(206, 93).addBox(-16.4F, -1.6F, -0.3F, 17F, 12F, 1F),
                PartPose.offset(-12F, 0.2F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
