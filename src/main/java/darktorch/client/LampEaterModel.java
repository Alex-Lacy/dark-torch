// Written by tools/sculpt.py from tools/creatures/lamp_eater.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A moth eleven blocks across. */
public class LampEaterModel extends EntityModel<LivingEntityRenderState> {
    public LampEaterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, -24F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(404, 0).addBox(-9F, -9F, -14F, 18F, 17F, 24F)
                        .texOffs(404, 59).addBox(-11F, -6F, -10F, 22F, 12F, 17F)
                        .texOffs(220, 175).addBox(-7F, -11F, -9F, 14F, 4F, 16F)
                        .texOffs(322, 175).addBox(-6F, 7F, -9F, 12F, 3F, 15F),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("ruff",
                CubeListBuilder.create()
                        .texOffs(108, 175).addBox(-12F, -10F, -3F, 24F, 19F, 6F)
                        .texOffs(456, 118).addBox(-10F, -12F, -1F, 20F, 23F, 5F),
                PartPose.offset(0F, -1F, -13F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(280, 175).addBox(-6F, -6F, -9F, 12F, 11F, 9F)
                        .texOffs(22, 202).addBox(-4F, 3F, -10F, 8F, 4F, 6F),
                PartPose.offset(0F, -1F, -16F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(460, 175).addBox(-2.5F, -4F, -4F, 5F, 8F, 7F),
                PartPose.offset(6F, -1F, -5F));
        head.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(488, 0).addBox(-0.5F, -24F, -1F, 1F, 24F, 1F)
                        .texOffs(458, 202).addBox(0F, -3F, -0.5F, 2F, 1F, 1F)
                        .texOffs(464, 202).addBox(0F, -5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(472, 202).addBox(0F, -7F, -0.5F, 4F, 1F, 1F)
                        .texOffs(482, 202).addBox(0F, -9F, -0.5F, 4F, 1F, 1F)
                        .texOffs(492, 202).addBox(0F, -11F, -0.5F, 4F, 1F, 1F)
                        .texOffs(0, 213).addBox(0F, -13F, -0.5F, 5F, 1F, 1F)
                        .texOffs(502, 202).addBox(0F, -15F, -0.5F, 4F, 1F, 1F)
                        .texOffs(12, 213).addBox(0F, -17F, -0.5F, 4F, 1F, 1F)
                        .texOffs(22, 213).addBox(0F, -19F, -0.5F, 4F, 1F, 1F)
                        .texOffs(32, 213).addBox(0F, -21F, -0.5F, 3F, 1F, 1F)
                        .texOffs(40, 213).addBox(0F, -23F, -0.5F, 2F, 1F, 1F)
                        .texOffs(46, 213).addBox(-2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(52, 213).addBox(-2.4F, -6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(58, 213).addBox(-2.8F, -8F, -0.5F, 2F, 1F, 1F)
                        .texOffs(64, 213).addBox(-3.2F, -10F, -0.5F, 3F, 1F, 1F)
                        .texOffs(72, 213).addBox(-3.6F, -12F, -0.5F, 4F, 1F, 1F)
                        .texOffs(82, 213).addBox(-4F, -14F, -0.5F, 4F, 1F, 1F)
                        .texOffs(92, 213).addBox(-3.6F, -16F, -0.5F, 4F, 1F, 1F)
                        .texOffs(102, 213).addBox(-3.2F, -18F, -0.5F, 3F, 1F, 1F)
                        .texOffs(110, 213).addBox(-2.8F, -20F, -0.5F, 2F, 1F, 1F)
                        .texOffs(116, 213).addBox(-2.4F, -22F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(3F, -5F, -7F, 0.66323F, 0F, 0.45379F));
        PartDefinition leg0Left = chest.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(496, 0).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(6F, 7F, -8F, -0.38397F, 0F, -0.59341F));
        leg0Left.addOrReplaceChild("shin_0_left",
                CubeListBuilder.create()
                        .texOffs(508, 0).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(270, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 1.0123F));
        PartDefinition leg1Left = chest.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(482, 59).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(6F, 7F, -1F, 0.034907F, 0F, -0.59341F));
        leg1Left.addOrReplaceChild("shin_1_left",
                CubeListBuilder.create()
                        .texOffs(494, 59).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(280, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 1.0123F));
        PartDefinition leg2Left = chest.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(498, 59).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(6F, 7F, 6F, 0.45379F, 0F, -0.59341F));
        leg2Left.addOrReplaceChild("shin_2_left",
                CubeListBuilder.create()
                        .texOffs(506, 118).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(290, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 1.0123F));
        PartDefinition wingLeft = chest.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -0.5F, -18F, 44F, 1F, 58F)
                        .texOffs(90, 202).addBox(0F, -1.5F, -18F, 42F, 2F, 3F),
                PartPose.offset(8F, -7F, -8F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(0F, -0.5F, -18F, 42F, 1F, 58F)
                        .texOffs(300, 202).addBox(0F, -1.5F, -18F, 30F, 2F, 2F),
                PartPose.offset(43F, 0F, 0F));
        chest.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(0, 118).addBox(0F, -0.5F, -12F, 58F, 1F, 56F),
                PartPose.offset(7F, -5F, 6F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(484, 175).addBox(-2.5F, -4F, -4F, 5F, 8F, 7F),
                PartPose.offset(-6F, -1F, -5F));
        head.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(492, 0).addBox(-0.5F, -24F, -1F, 1F, 24F, 1F)
                        .texOffs(122, 213).addBox(-3F, -3F, -0.5F, 2F, 1F, 1F)
                        .texOffs(128, 213).addBox(-3.4F, -5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(136, 213).addBox(-3.8F, -7F, -0.5F, 4F, 1F, 1F)
                        .texOffs(146, 213).addBox(-4.2F, -9F, -0.5F, 4F, 1F, 1F)
                        .texOffs(156, 213).addBox(-4.6F, -11F, -0.5F, 4F, 1F, 1F)
                        .texOffs(166, 213).addBox(-5F, -13F, -0.5F, 5F, 1F, 1F)
                        .texOffs(178, 213).addBox(-4.6F, -15F, -0.5F, 4F, 1F, 1F)
                        .texOffs(188, 213).addBox(-4.2F, -17F, -0.5F, 4F, 1F, 1F)
                        .texOffs(198, 213).addBox(-3.8F, -19F, -0.5F, 4F, 1F, 1F)
                        .texOffs(208, 213).addBox(-3.4F, -21F, -0.5F, 3F, 1F, 1F)
                        .texOffs(216, 213).addBox(-3F, -23F, -0.5F, 2F, 1F, 1F)
                        .texOffs(222, 213).addBox(0F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(228, 213).addBox(0F, -6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(234, 213).addBox(0F, -8F, -0.5F, 2F, 1F, 1F)
                        .texOffs(240, 213).addBox(0F, -10F, -0.5F, 3F, 1F, 1F)
                        .texOffs(248, 213).addBox(0F, -12F, -0.5F, 4F, 1F, 1F)
                        .texOffs(258, 213).addBox(0F, -14F, -0.5F, 4F, 1F, 1F)
                        .texOffs(268, 213).addBox(0F, -16F, -0.5F, 4F, 1F, 1F)
                        .texOffs(278, 213).addBox(0F, -18F, -0.5F, 3F, 1F, 1F)
                        .texOffs(286, 213).addBox(0F, -20F, -0.5F, 2F, 1F, 1F)
                        .texOffs(292, 213).addBox(0F, -22F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-3F, -5F, -7F, 0.66323F, 0F, -0.45379F));
        PartDefinition leg0Right = chest.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(412, 175).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-6F, 7F, -8F, -0.38397F, 0F, 0.59341F));
        leg0Right.addOrReplaceChild("shin_0_right",
                CubeListBuilder.create()
                        .texOffs(424, 175).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(364, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, -1.0123F));
        PartDefinition leg1Right = chest.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(428, 175).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-6F, 7F, -1F, 0.034907F, 0F, 0.59341F));
        leg1Right.addOrReplaceChild("shin_1_right",
                CubeListBuilder.create()
                        .texOffs(440, 175).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(374, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, -1.0123F));
        PartDefinition leg2Right = chest.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(444, 175).addBox(-1.5F, 0F, -1.5F, 3F, 13F, 3F),
                PartPose.offsetAndRotation(-6F, 7F, 6F, 0.45379F, 0F, 0.59341F));
        leg2Right.addOrReplaceChild("shin_2_right",
                CubeListBuilder.create()
                        .texOffs(456, 175).addBox(-0.5F, 0F, -0.5F, 1F, 15F, 1F)
                        .texOffs(384, 202).addBox(-1F, 14F, -1.5F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, -1.0123F));
        PartDefinition wingRight = chest.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-44F, -0.5F, -18F, 44F, 1F, 58F)
                        .texOffs(180, 202).addBox(-42F, -1.5F, -18F, 42F, 2F, 3F),
                PartPose.offset(-8F, -7F, -8F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(204, 59).addBox(-42F, -0.5F, -18F, 42F, 1F, 58F)
                        .texOffs(394, 202).addBox(-30F, -1.5F, -18F, 30F, 2F, 2F),
                PartPose.offset(-43F, 0F, 0F));
        chest.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(228, 118).addBox(-58F, -0.5F, -12F, 58F, 1F, 56F),
                PartPose.offset(-7F, -5F, 6F));
        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(0, 175).addBox(-8F, -7F, 0F, 16F, 14F, 13F)
                        .texOffs(58, 175).addBox(-7F, -8F, 1F, 14F, 16F, 11F),
                PartPose.offset(0F, 0F, 9F));
        belly.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(168, 175).addBox(-7F, -6F, 0F, 14F, 12F, 12F)
                        .texOffs(376, 175).addBox(-5F, -5F, 11F, 10F, 10F, 8F)
                        .texOffs(0, 202).addBox(-3F, -3F, 18F, 6F, 6F, 5F),
                PartPose.offset(0F, 0F, 12F));
        PartDefinition tongue = head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(50, 202).addBox(-1F, -1F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 6F, -8F, -0.69813F, 0F, 0F));
        PartDefinition tongue1 = tongue.addOrReplaceChild("tongue_1",
                CubeListBuilder.create()
                        .texOffs(58, 202).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        PartDefinition tongue2 = tongue1.addOrReplaceChild("tongue_2",
                CubeListBuilder.create()
                        .texOffs(66, 202).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        PartDefinition tongue3 = tongue2.addOrReplaceChild("tongue_3",
                CubeListBuilder.create()
                        .texOffs(74, 202).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        PartDefinition tongue4 = tongue3.addOrReplaceChild("tongue_4",
                CubeListBuilder.create()
                        .texOffs(508, 175).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        PartDefinition tongue5 = tongue4.addOrReplaceChild("tongue_5",
                CubeListBuilder.create()
                        .texOffs(82, 202).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        tongue5.addOrReplaceChild("tongue_6",
                CubeListBuilder.create()
                        .texOffs(86, 202).addBox(-0.5F, 0F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, 5.5F, 0F, -1.3265F, 0F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }
}
