// Written by tools/sculpt.py from tools/creatures/ziz.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** An eagle with a storm in six of its feathers. */
public class ZizModel extends EntityModel<LivingEntityRenderState> {
    public ZizModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(370, 0).addBox(-8F, -7F, -11F, 16F, 14F, 22F)
                        .texOffs(318, 162).addBox(-7F, -4F, -15F, 14F, 13F, 14F)
                        .texOffs(374, 162).addBox(-6F, -9F, -9F, 12F, 4F, 22F)
                        .texOffs(244, 318).addBox(-6F, -5F, 11F, 12F, 9F, 8F)
                        .texOffs(116, 294).addBox(-9F, -5F, -8F, 18F, 9F, 14F)
                        .texOffs(446, 339).addBox(-4F, -4F, 19F, 8F, 5F, 5F),
                PartPose.offset(0F, 11.2F, 0F));
        PartDefinition neck0 = body.addOrReplaceChild("neck_0",
                CubeListBuilder.create()
                        .texOffs(180, 269).addBox(-6.5F, -6.5F, -8F, 13F, 13F, 11F)
                        .texOffs(344, 318).addBox(-7.1F, -7.3F, -5F, 14F, 4F, 9F),
                PartPose.offset(0F, -3F, -11F));
        PartDefinition neck1 = neck0.addOrReplaceChild("neck_1",
                CubeListBuilder.create()
                        .texOffs(460, 269).addBox(-6F, -6F, -8F, 12F, 12F, 11F)
                        .texOffs(390, 318).addBox(-6.6F, -6.8F, -5F, 13F, 4F, 9F),
                PartPose.offset(0F, -1F, -3F));
        PartDefinition neck2 = neck1.addOrReplaceChild("neck_2",
                CubeListBuilder.create()
                        .texOffs(404, 294).addBox(-5.7F, -5.5F, -8F, 11F, 11F, 11F)
                        .texOffs(434, 318).addBox(-6.3F, -6.3F, -5F, 12F, 4F, 9F),
                PartPose.offset(0F, -1F, -2.5F));
        PartDefinition neck3 = neck2.addOrReplaceChild("neck_3",
                CubeListBuilder.create()
                        .texOffs(0, 318).addBox(-5.5F, -5F, -8F, 11F, 10F, 11F)
                        .texOffs(0, 339).addBox(-6.1F, -5.8F, -5F, 12F, 4F, 9F),
                PartPose.offset(0F, -1F, -2F));
        PartDefinition head = neck3.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(448, 294).addBox(-5.5F, -6F, -9F, 11F, 10F, 12F)
                        .texOffs(476, 318).addBox(-3F, -7.4F, -8F, 6F, 2F, 11F)
                        .texOffs(472, 339).addBox(-3F, -3F, -13F, 6F, 5F, 5F)
                        .texOffs(494, 339).addBox(-2F, -3.6F, -16F, 4F, 5F, 4F)
                        .texOffs(478, 352).addBox(-1.5F, 0.5F, -17F, 3F, 4F, 3F),
                PartPose.offset(0F, -2F, -7F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create()
                        .texOffs(70, 339).addBox(-1.5F, -1F, -5F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(5.2F, -4F, -5F, -0.27925F, 0F, 0F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create()
                        .texOffs(92, 339).addBox(-0.5F, -1F, -5F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(-5.2F, -4F, -5F, -0.27925F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(176, 352).addBox(-2.5F, 0F, -6F, 5F, 2F, 7F)
                        .texOffs(136, 362).addBox(-1F, -0.4F, -5F, 2F, 1F, 5F),
                PartPose.offset(0F, 2F, -7F));
        head.addOrReplaceChild("crest_0",
                CubeListBuilder.create()
                        .texOffs(0, 352).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F),
                PartPose.offsetAndRotation(-4F, -6F, 0F, 0.41888F, -0.20944F, 0F));
        head.addOrReplaceChild("crest_1",
                CubeListBuilder.create()
                        .texOffs(114, 339).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 10F),
                PartPose.offsetAndRotation(-2F, -6F, 0F, 0.50615F, -0.10472F, 0F));
        head.addOrReplaceChild("crest_2",
                CubeListBuilder.create()
                        .texOffs(42, 339).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 11F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0.41888F, 0F, 0F));
        head.addOrReplaceChild("crest_3",
                CubeListBuilder.create()
                        .texOffs(140, 339).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 10F),
                PartPose.offsetAndRotation(2F, -6F, 0F, 0.50615F, 0.10472F, 0F));
        head.addOrReplaceChild("crest_4",
                CubeListBuilder.create()
                        .texOffs(24, 352).addBox(-1.5F, -0.5F, 0F, 3F, 1F, 9F),
                PartPose.offsetAndRotation(4F, -6F, 0F, 0.41888F, 0.20944F, 0F));
        PartDefinition wingLeft = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(166, 339).addBox(-2F, -2F, -4F, 28F, 4F, 7F)
                        .texOffs(236, 339).addBox(0F, -2.6F, 1F, 26F, 2F, 9F)
                        .texOffs(442, 162).addBox(-0.4F, -0.7F, 2F, 6F, 1F, 25F)
                        .texOffs(434, 243).addBox(4.6F, -0.2F, 2F, 6F, 1F, 24F)
                        .texOffs(0, 243).addBox(9.6F, -0.7F, 2F, 6F, 1F, 25F)
                        .texOffs(0, 269).addBox(14.6F, -0.2F, 2F, 6F, 1F, 24F)
                        .texOffs(62, 243).addBox(19.6F, -0.7F, 2F, 6F, 1F, 25F),
                PartPose.offset(7F, -5F, -4F));
        PartDefinition foreLeft = wingLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(200, 352).addBox(-1F, -1.6F, -4F, 25F, 3F, 6F)
                        .texOffs(48, 352).addBox(0F, -2.2F, 0F, 24F, 2F, 8F)
                        .texOffs(228, 269).addBox(-0.4F, -0.5F, 1F, 6F, 1F, 23F)
                        .texOffs(180, 294).addBox(4.4F, 0F, 1F, 6F, 1F, 22F)
                        .texOffs(286, 269).addBox(9.2F, -0.5F, 1F, 6F, 1F, 23F)
                        .texOffs(236, 294).addBox(14F, 0F, 1F, 6F, 1F, 22F)
                        .texOffs(344, 269).addBox(18.8F, -0.5F, 1F, 6F, 1F, 23F),
                PartPose.offset(25F, 0F, 0F));
        PartDefinition tipLeft = foreLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(440, 352).addBox(-1F, -1.2F, -4F, 13F, 2F, 6F)
                        .texOffs(262, 352).addBox(0F, -1.8F, 0F, 11F, 2F, 7F)
                        .texOffs(44, 318).addBox(-0.4F, -0.3F, 1F, 6F, 1F, 20F)
                        .texOffs(148, 318).addBox(5.1F, 0.2F, 1F, 6F, 1F, 18F),
                PartPose.offset(24F, 0F, 0F));
        tipLeft.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(440, 370).addBox(0F, -0.5F, -3F, 9F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.5F, -3F, 0F, 0.24435F, 0F));
        tipLeft.addOrReplaceChild("pinion_0",
                CubeListBuilder.create()
                        .texOffs(150, 362).addBox(-1F, -0.5F, -2.5F, 28F, 1F, 5F),
                PartPose.offsetAndRotation(11F, 0F, -2.5F, 0F, -0.069813F, 0F));
        tipLeft.addOrReplaceChild("bright_0",
                CubeListBuilder.create()
                        .texOffs(216, 362).addBox(-1F, -0.5F, -2.5F, 28F, 1F, 5F),
                PartPose.offsetAndRotation(11F, 0F, -2.5F, 0F, -0.069813F, 0F));
        tipLeft.addOrReplaceChild("pinion_1",
                CubeListBuilder.create()
                        .texOffs(282, 362).addBox(-1F, -0.5F, -2.5F, 25F, 1F, 5F),
                PartPose.offsetAndRotation(10.3F, 0.2F, 1.5F, 0F, -0.33161F, 0F));
        tipLeft.addOrReplaceChild("bright_1",
                CubeListBuilder.create()
                        .texOffs(342, 362).addBox(-1F, -0.5F, -2.5F, 25F, 1F, 5F),
                PartPose.offsetAndRotation(10.3F, 0.2F, 1.5F, 0F, -0.33161F, 0F));
        tipLeft.addOrReplaceChild("pinion_2",
                CubeListBuilder.create()
                        .texOffs(402, 362).addBox(-1F, -0.5F, -2.5F, 22F, 1F, 5F),
                PartPose.offsetAndRotation(9.6F, 0.4F, 5.5F, 0F, -0.59341F, 0F));
        tipLeft.addOrReplaceChild("bright_2",
                CubeListBuilder.create()
                        .texOffs(456, 362).addBox(-1F, -0.5F, -2.5F, 22F, 1F, 5F),
                PartPose.offsetAndRotation(9.6F, 0.4F, 5.5F, 0F, -0.59341F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(284, 318).addBox(-3.5F, -3F, -4F, 7F, 9F, 8F)
                        .texOffs(298, 352).addBox(-2.5F, 6F, -3F, 5F, 3F, 6F),
                PartPose.offset(5F, 5F, 0F));
        PartDefinition shankLeft = thighLeft.addOrReplaceChild("shank_left",
                CubeListBuilder.create()
                        .texOffs(494, 243).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition footLeft = shankLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(0, 370).addBox(-2F, -0.5F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 6F, 0F));
        footLeft.addOrReplaceChild("toe_left_0",
                CubeListBuilder.create()
                        .texOffs(490, 352).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(504, 162).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, -0.55851F, 0F));
        footLeft.addOrReplaceChild("toe_left_1",
                CubeListBuilder.create()
                        .texOffs(38, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(504, 352).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offset(0F, 0.5F, 0F));
        footLeft.addOrReplaceChild("toe_left_2",
                CubeListBuilder.create()
                        .texOffs(52, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(16, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0.55851F, 0F));
        footLeft.addOrReplaceChild("toe_left_3",
                CubeListBuilder.create()
                        .texOffs(66, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(24, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 3.1416F, 0F));
        PartDefinition wingRight = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(306, 339).addBox(-26F, -2F, -4F, 28F, 4F, 7F)
                        .texOffs(376, 339).addBox(-26F, -2.6F, 1F, 26F, 2F, 9F)
                        .texOffs(124, 243).addBox(-5.4F, -0.7F, 2F, 6F, 1F, 25F)
                        .texOffs(60, 269).addBox(-10.4F, -0.2F, 2F, 6F, 1F, 24F)
                        .texOffs(186, 243).addBox(-15.4F, -0.7F, 2F, 6F, 1F, 25F)
                        .texOffs(120, 269).addBox(-20.4F, -0.2F, 2F, 6F, 1F, 24F)
                        .texOffs(248, 243).addBox(-25.4F, -0.7F, 2F, 6F, 1F, 25F),
                PartPose.offset(-7F, -5F, -4F));
        PartDefinition foreRight = wingRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(320, 352).addBox(-24F, -1.6F, -4F, 25F, 3F, 6F)
                        .texOffs(112, 352).addBox(-24F, -2.2F, 0F, 24F, 2F, 8F)
                        .texOffs(402, 269).addBox(-5.2F, -0.5F, 1F, 6F, 1F, 23F)
                        .texOffs(292, 294).addBox(-10F, 0F, 1F, 6F, 1F, 22F)
                        .texOffs(0, 294).addBox(-14.8F, -0.5F, 1F, 6F, 1F, 23F)
                        .texOffs(348, 294).addBox(-19.6F, 0F, 1F, 6F, 1F, 22F)
                        .texOffs(58, 294).addBox(-24.4F, -0.5F, 1F, 6F, 1F, 23F),
                PartPose.offset(-25F, 0F, 0F));
        PartDefinition tipRight = foreRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(0, 362).addBox(-12F, -1.2F, -4F, 13F, 2F, 6F)
                        .texOffs(382, 352).addBox(-11F, -1.8F, 0F, 11F, 2F, 7F)
                        .texOffs(96, 318).addBox(-5.9F, -0.3F, 1F, 6F, 1F, 20F)
                        .texOffs(196, 318).addBox(-11.4F, 0.2F, 1F, 6F, 1F, 18F),
                PartPose.offset(-24F, 0F, 0F));
        tipRight.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(464, 370).addBox(-9F, -0.5F, -3F, 9F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -0.5F, -3F, 0F, -0.24435F, 0F));
        tipRight.addOrReplaceChild("pinion_3",
                CubeListBuilder.create()
                        .texOffs(32, 370).addBox(-27F, -0.5F, -2.5F, 28F, 1F, 5F),
                PartPose.offsetAndRotation(-11F, 0F, -2.5F, 0F, 0.069813F, 0F));
        tipRight.addOrReplaceChild("bright_3",
                CubeListBuilder.create()
                        .texOffs(98, 370).addBox(-27F, -0.5F, -2.5F, 28F, 1F, 5F),
                PartPose.offsetAndRotation(-11F, 0F, -2.5F, 0F, 0.069813F, 0F));
        tipRight.addOrReplaceChild("pinion_4",
                CubeListBuilder.create()
                        .texOffs(164, 370).addBox(-24F, -0.5F, -2.5F, 25F, 1F, 5F),
                PartPose.offsetAndRotation(-10.3F, 0.2F, 1.5F, 0F, 0.33161F, 0F));
        tipRight.addOrReplaceChild("bright_4",
                CubeListBuilder.create()
                        .texOffs(224, 370).addBox(-24F, -0.5F, -2.5F, 25F, 1F, 5F),
                PartPose.offsetAndRotation(-10.3F, 0.2F, 1.5F, 0F, 0.33161F, 0F));
        tipRight.addOrReplaceChild("pinion_5",
                CubeListBuilder.create()
                        .texOffs(284, 370).addBox(-21F, -0.5F, -2.5F, 22F, 1F, 5F),
                PartPose.offsetAndRotation(-9.6F, 0.4F, 5.5F, 0F, 0.59341F, 0F));
        tipRight.addOrReplaceChild("bright_5",
                CubeListBuilder.create()
                        .texOffs(338, 370).addBox(-21F, -0.5F, -2.5F, 22F, 1F, 5F),
                PartPose.offsetAndRotation(-9.6F, 0.4F, 5.5F, 0F, 0.59341F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(314, 318).addBox(-3.5F, -3F, -4F, 7F, 9F, 8F)
                        .texOffs(418, 352).addBox(-2.5F, 6F, -3F, 5F, 3F, 6F),
                PartPose.offset(-5F, 5F, 0F));
        PartDefinition shankRight = thighRight.addOrReplaceChild("shank_right",
                CubeListBuilder.create()
                        .texOffs(494, 294).addBox(-1.5F, 0F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition footRight = shankRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(392, 370).addBox(-2F, -0.5F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 6F, 0F));
        footRight.addOrReplaceChild("toe_right_0",
                CubeListBuilder.create()
                        .texOffs(80, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(408, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, -0.55851F, 0F));
        footRight.addOrReplaceChild("toe_right_1",
                CubeListBuilder.create()
                        .texOffs(94, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(416, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offset(0F, 0.5F, 0F));
        footRight.addOrReplaceChild("toe_right_2",
                CubeListBuilder.create()
                        .texOffs(108, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(424, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0.55851F, 0F));
        footRight.addOrReplaceChild("toe_right_3",
                CubeListBuilder.create()
                        .texOffs(122, 362).addBox(-1F, -0.5F, -5F, 2F, 2F, 5F)
                        .texOffs(432, 370).addBox(-0.5F, -0.2F, -8F, 1F, 3F, 3F),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 3.1416F, 0F));
        body.addOrReplaceChild("tail_0",
                CubeListBuilder.create()
                        .texOffs(310, 243).addBox(-3F, -0.5F, 0F, 6F, 1F, 25F),
                PartPose.offsetAndRotation(-4.8F, -0.75F, 17F, 0.069813F, -0.41888F, 0F));
        body.addOrReplaceChild("tail_1",
                CubeListBuilder.create()
                        .texOffs(446, 0).addBox(-3F, -0.5F, 0F, 6F, 1F, 27F),
                PartPose.offsetAndRotation(-3.2F, -1F, 17F, 0.069813F, -0.27925F, 0F));
        body.addOrReplaceChild("tail_2",
                CubeListBuilder.create()
                        .texOffs(442, 81).addBox(-3F, -0.5F, 0F, 6F, 1F, 28F),
                PartPose.offsetAndRotation(-1.6F, -1.25F, 17F, 0.069813F, -0.13963F, 0F));
        body.addOrReplaceChild("tail_3",
                CubeListBuilder.create()
                        .texOffs(370, 81).addBox(-3F, -0.5F, 0F, 6F, 1F, 30F),
                PartPose.offsetAndRotation(0F, -1.5F, 17F, 0.069813F, 0F, 0F));
        body.addOrReplaceChild("tail_4",
                CubeListBuilder.create()
                        .texOffs(184, 162).addBox(-3F, -0.5F, 0F, 6F, 1F, 28F),
                PartPose.offsetAndRotation(1.6F, -1.25F, 17F, 0.069813F, 0.13963F, 0F));
        body.addOrReplaceChild("tail_5",
                CubeListBuilder.create()
                        .texOffs(252, 162).addBox(-3F, -0.5F, 0F, 6F, 1F, 27F),
                PartPose.offsetAndRotation(3.2F, -1F, 17F, 0.069813F, 0.27925F, 0F));
        body.addOrReplaceChild("tail_6",
                CubeListBuilder.create()
                        .texOffs(372, 243).addBox(-3F, -0.5F, 0F, 6F, 1F, 25F),
                PartPose.offsetAndRotation(4.8F, -0.75F, 17F, 0.069813F, 0.41888F, 0F));
        root.addOrReplaceChild("row_0",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("row_1",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("cover_0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.65874F, 0F, 0F));
        root.addOrReplaceChild("cover_1",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.68667F, -0.17453F, 0F));
        root.addOrReplaceChild("cover_2",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -0.34907F, 0F));
        root.addOrReplaceChild("cover_3",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -0.5236F, 0F));
        root.addOrReplaceChild("shine_0",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -0.5236F, 0F));
        root.addOrReplaceChild("cover_4",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -0.69813F, 0F));
        root.addOrReplaceChild("cover_5",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -0.87266F, 0F));
        root.addOrReplaceChild("cover_6",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -1.0472F, 0F));
        root.addOrReplaceChild("cover_7",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -1.2217F, 0F));
        root.addOrReplaceChild("cover_8",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -1.3963F, 0F));
        root.addOrReplaceChild("cover_9",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -1.5708F, 0F));
        root.addOrReplaceChild("shine_1",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -1.5708F, 0F));
        root.addOrReplaceChild("cover_10",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -1.7453F, 0F));
        root.addOrReplaceChild("cover_11",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -1.9199F, 0F));
        root.addOrReplaceChild("cover_12",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -2.0944F, 0F));
        root.addOrReplaceChild("cover_13",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -2.2689F, 0F));
        root.addOrReplaceChild("cover_14",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -2.4435F, 0F));
        root.addOrReplaceChild("cover_15",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -2.618F, 0F));
        root.addOrReplaceChild("shine_2",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -2.618F, 0F));
        root.addOrReplaceChild("cover_16",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -2.7925F, 0F));
        root.addOrReplaceChild("cover_17",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -2.9671F, 0F));
        root.addOrReplaceChild("cover_18",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -3.1416F, 0F));
        root.addOrReplaceChild("cover_19",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -3.3161F, 0F));
        root.addOrReplaceChild("cover_20",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -3.4907F, 0F));
        root.addOrReplaceChild("cover_21",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -3.6652F, 0F));
        root.addOrReplaceChild("shine_3",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -3.6652F, 0F));
        root.addOrReplaceChild("cover_22",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -3.8397F, 0F));
        root.addOrReplaceChild("cover_23",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -4.0143F, 0F));
        root.addOrReplaceChild("cover_24",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -4.1888F, 0F));
        root.addOrReplaceChild("cover_25",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -4.3633F, 0F));
        root.addOrReplaceChild("cover_26",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -4.5379F, 0F));
        root.addOrReplaceChild("cover_27",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -4.7124F, 0F));
        root.addOrReplaceChild("shine_4",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -4.7124F, 0F));
        root.addOrReplaceChild("cover_28",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -4.8869F, 0F));
        root.addOrReplaceChild("cover_29",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -5.0615F, 0F));
        root.addOrReplaceChild("cover_30",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -5.236F, 0F));
        root.addOrReplaceChild("cover_31",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -5.4105F, 0F));
        root.addOrReplaceChild("cover_32",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -5.5851F, 0F));
        root.addOrReplaceChild("cover_33",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -5.7596F, 0F));
        root.addOrReplaceChild("shine_5",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.63431F, -5.7596F, 0F));
        root.addOrReplaceChild("cover_34",
                CubeListBuilder.create()
                        .texOffs(0, 162).addBox(-6F, -0.5F, -80F, 12F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.60638F, -5.9341F, 0F));
        root.addOrReplaceChild("cover_35",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-6.5F, -0.5F, -80F, 13F, 1F, 80F),
                PartPose.offsetAndRotation(0F, -3.73333F, 0F, 0.68667F, -6.1087F, 0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
