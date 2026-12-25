// Written by tools/sculpt.py from tools/creatures/glutton.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A barn of a belly and a reed of a neck. */
public class GluttonModel extends EntityModel<LivingEntityRenderState> {
    public GluttonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(868, 84).addBox(-14F, -57F, -20F, 28F, 8F, 40F)
                        .texOffs(388, 212).addBox(-22F, -57F, -12F, 44F, 8F, 24F)
                        .texOffs(480, 84).addBox(-23F, -49F, -29F, 46F, 9F, 58F)
                        .texOffs(0, 212).addBox(-33F, -49F, -19F, 66F, 9F, 38F)
                        .texOffs(748, 0).addBox(-26F, -40F, -34F, 52F, 8F, 68F)
                        .texOffs(504, 156).addBox(-38F, -40F, -22F, 76F, 8F, 44F)
                        .texOffs(244, 0).addBox(-28F, -32F, -36F, 56F, 8F, 72F)
                        .texOffs(0, 156).addBox(-40F, -32F, -24F, 80F, 8F, 48F)
                        .texOffs(500, 0).addBox(-27F, -24F, -35F, 54F, 9F, 70F)
                        .texOffs(256, 156).addBox(-39F, -24F, -23F, 78F, 9F, 46F)
                        .texOffs(0, 84).addBox(-23F, -15F, -32F, 46F, 8F, 64F)
                        .texOffs(744, 156).addBox(-35F, -15F, -20F, 70F, 8F, 40F)
                        .texOffs(688, 84).addBox(-20F, -7F, -25F, 40F, 8F, 50F)
                        .texOffs(208, 212).addBox(-28F, -7F, -17F, 56F, 8F, 34F)
                        .texOffs(386, 282).addBox(-3F, -20F, -37F, 6F, 6F, 1F),
                PartPose.offset(0F, -9F, 4F));
        body.addOrReplaceChild("rags",
                CubeListBuilder.create()
                        .texOffs(220, 84).addBox(-35F, -6F, -30F, 70F, 12F, 60F)
                        .texOffs(0, 0).addBox(-26F, -8F, -35F, 52F, 14F, 70F),
                PartPose.offset(0F, -12F, 4F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(524, 212).addBox(-13F, -14F, -8F, 26F, 15F, 16F)
                        .texOffs(508, 259).addBox(-9F, -19F, -6F, 18F, 5F, 12F)
                        .texOffs(0, 282).addBox(-17F, -16F, -5F, 34F, 5F, 9F),
                PartPose.offset(0F, -65F, 4F));
        PartDefinition neck0 = chest.addOrReplaceChild("neck_0",
                CubeListBuilder.create()
                        .texOffs(1004, 84).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(400, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -17F, -2F, 0.41888F, 0F, 0F));
        neck0.addOrReplaceChild("lump_0",
                CubeListBuilder.create()
                        .texOffs(652, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(616, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(940, 212).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(986, 212).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck1 = neck0.addOrReplaceChild("neck_1",
                CubeListBuilder.create()
                        .texOffs(964, 156).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(420, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.034907F, 0F, 0F));
        neck1.addOrReplaceChild("lump_1",
                CubeListBuilder.create()
                        .texOffs(700, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(662, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(0, 259).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(46, 259).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck2 = neck1.addOrReplaceChild("neck_2",
                CubeListBuilder.create()
                        .texOffs(980, 156).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(440, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.034907F, 0F, 0F));
        neck2.addOrReplaceChild("lump_2",
                CubeListBuilder.create()
                        .texOffs(748, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(708, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(78, 259).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(124, 259).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck3 = neck2.addOrReplaceChild("neck_3",
                CubeListBuilder.create()
                        .texOffs(996, 156).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(460, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.034907F, 0F, 0F));
        neck3.addOrReplaceChild("lump_3",
                CubeListBuilder.create()
                        .texOffs(796, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(754, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(156, 259).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(202, 259).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck4 = neck3.addOrReplaceChild("neck_4",
                CubeListBuilder.create()
                        .texOffs(608, 212).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(480, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.034907F, 0F, 0F));
        neck4.addOrReplaceChild("lump_4",
                CubeListBuilder.create()
                        .texOffs(844, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(800, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(234, 259).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(280, 259).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition neck5 = neck4.addOrReplaceChild("neck_5",
                CubeListBuilder.create()
                        .texOffs(624, 212).addBox(-2F, -22F, -2F, 4F, 23F, 4F)
                        .texOffs(500, 282).addBox(-2.5F, -11F, -2.5F, 5F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0.034907F, 0F, 0F));
        neck5.addOrReplaceChild("lump_5",
                CubeListBuilder.create()
                        .texOffs(892, 212).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                        .texOffs(846, 259).addBox(-7.5F, -4F, -4F, 15F, 8F, 8F)
                        .texOffs(312, 259).addBox(-4F, -4F, -7.5F, 8F, 8F, 15F)
                        .texOffs(358, 259).addBox(-4F, -7.5F, -4F, 8F, 15F, 8F),
                PartPose.offset(0F, -6F, 0F));
        PartDefinition head = neck5.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(390, 259).addBox(-7F, -11F, -8F, 14F, 9F, 14F)
                        .texOffs(166, 282).addBox(-6F, -13F, -5F, 12F, 2F, 10F)
                        .texOffs(944, 259).addBox(-8F, -4F, -9F, 16F, 3F, 12F)
                        .texOffs(528, 282).addBox(-6F, -2F, -9F, 12F, 2F, 1F)
                        .texOffs(210, 282).addBox(-5F, -3F, -7F, 10F, 2F, 9F),
                PartPose.offsetAndRotation(0F, -10F, 0F, -0.59341F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(892, 259).addBox(-7F, 0F, -10F, 14F, 4F, 12F)
                        .texOffs(554, 282).addBox(-6F, -1.5F, -10F, 12F, 2F, 1F)
                        .texOffs(284, 282).addBox(-5F, -0.5F, -8F, 10F, 1F, 9F)
                        .texOffs(248, 282).addBox(-5F, 3F, -8F, 10F, 3F, 8F),
                PartPose.offset(0F, -1F, 2F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(446, 259).addBox(-6F, 0F, 0F, 12F, 20F, 1F)
                        .texOffs(472, 259).addBox(-7F, 0F, -8F, 1F, 13F, 8F)
                        .texOffs(490, 259).addBox(6F, 0F, -8F, 1F, 13F, 8F),
                PartPose.offset(0F, -12F, 5F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(988, 0).addBox(-2F, -2F, -2F, 4F, 26F, 4F)
                        .texOffs(1000, 259).addBox(-2.5F, 22F, -2.5F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(17F, -13F, 0F, -0.59341F, 0F, -0.5236F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(1012, 156).addBox(-1.5F, 0F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(0F, 25F, 0F, -0.41888F, 0F, 0.31416F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(322, 282).addBox(-3F, 0F, -1.5F, 6F, 6F, 3F)
                        .texOffs(378, 282).addBox(-3F, 6F, -1F, 1F, 7F, 1F)
                        .texOffs(1020, 0).addBox(-1F, 6F, -1F, 1F, 9F, 1F)
                        .texOffs(1018, 212).addBox(1F, 6F, -1F, 1F, 8F, 1F)
                        .texOffs(520, 282).addBox(3F, 1F, -1F, 1F, 5F, 1F),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(568, 259).addBox(-3F, 0F, -3F, 6F, 11F, 6F)
                        .texOffs(86, 282).addBox(-4F, 9F, -9F, 8F, 2F, 12F),
                PartPose.offsetAndRotation(22F, -11F, -10F, 0F, -0.34907F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(1004, 0).addBox(-2F, -2F, -2F, 4F, 26F, 4F)
                        .texOffs(340, 282).addBox(-2.5F, 22F, -2.5F, 5F, 4F, 5F),
                PartPose.offsetAndRotation(-17F, -13F, 0F, -0.59341F, 0F, 0.5236F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(640, 212).addBox(-1.5F, 0F, -1.5F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(0F, 25F, 0F, -0.41888F, 0F, -0.31416F));
        foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(360, 282).addBox(-3F, 0F, -1.5F, 6F, 6F, 3F)
                        .texOffs(382, 282).addBox(-3F, 6F, -1F, 1F, 7F, 1F)
                        .texOffs(1020, 84).addBox(-1F, 6F, -1F, 1F, 9F, 1F)
                        .texOffs(1020, 259).addBox(1F, 6F, -1F, 1F, 8F, 1F)
                        .texOffs(524, 282).addBox(3F, 1F, -1F, 1F, 5F, 1F),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(592, 259).addBox(-3F, 0F, -3F, 6F, 11F, 6F)
                        .texOffs(126, 282).addBox(-4F, 9F, -9F, 8F, 2F, 12F),
                PartPose.offsetAndRotation(-22F, -11F, -10F, 0F, 0.34907F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
