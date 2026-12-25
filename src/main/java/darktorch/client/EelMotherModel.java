// Written by tools/sculpt.py from tools/creatures/eels.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** She wants the egg back. */
public class EelMotherModel extends EntityModel<LivingEntityRenderState> {
    public EelMotherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 3F, 0F));
        PartDefinition middle = body.addOrReplaceChild("middle",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-11F, -20F, -21F, 22F, 40F, 42F)
                        .texOffs(0, 82).addBox(-17F, -14F, -21F, 34F, 28F, 42F)
                        .texOffs(736, 152).addBox(-0.5F, -31F, -21F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition front1 = middle.addOrReplaceChild("front_1",
                CubeListBuilder.create()
                        .texOffs(128, 0).addBox(-10F, -19F, -43F, 20F, 38F, 44F)
                        .texOffs(152, 82).addBox(-16F, -13F, -43F, 32F, 26F, 44F)
                        .texOffs(822, 152).addBox(-0.5F, -30F, -42F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, -21F));
        PartDefinition front2 = front1.addOrReplaceChild("front_2",
                CubeListBuilder.create()
                        .texOffs(384, 0).addBox(-9F, -18F, -43F, 18F, 36F, 44F)
                        .texOffs(456, 82).addBox(-15F, -12F, -43F, 30F, 24F, 44F)
                        .texOffs(908, 152).addBox(-0.5F, -29F, -42F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, -42F));
        PartDefinition front3 = front2.addOrReplaceChild("front_3",
                CubeListBuilder.create()
                        .texOffs(632, 0).addBox(-8F, -17F, -43F, 16F, 34F, 44F)
                        .texOffs(864, 82).addBox(-14F, -11F, -43F, 28F, 22F, 44F)
                        .texOffs(900, 218).addBox(-0.5F, -24F, -42F, 1F, 8F, 42F),
                PartPose.offset(0F, 0F, -42F));
        PartDefinition back1 = middle.addOrReplaceChild("back_1",
                CubeListBuilder.create()
                        .texOffs(256, 0).addBox(-10F, -19F, -1F, 20F, 38F, 44F)
                        .texOffs(304, 82).addBox(-16F, -13F, -1F, 32F, 26F, 44F)
                        .texOffs(0, 218).addBox(-0.5F, -30.4054F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 21F));
        PartDefinition back2 = back1.addOrReplaceChild("back_2",
                CubeListBuilder.create()
                        .texOffs(508, 0).addBox(-9F, -18F, -1F, 18F, 36F, 44F)
                        .texOffs(604, 82).addBox(-15F, -12F, -1F, 30F, 24F, 44F)
                        .texOffs(86, 218).addBox(-0.5F, -29.1974F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back3 = back2.addOrReplaceChild("back_3",
                CubeListBuilder.create()
                        .texOffs(752, 0).addBox(-8F, -17F, -1F, 16F, 34F, 44F)
                        .texOffs(0, 152).addBox(-14F, -11F, -1F, 28F, 22F, 44F)
                        .texOffs(172, 218).addBox(-0.5F, -27.5515F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back4 = back3.addOrReplaceChild("back_4",
                CubeListBuilder.create()
                        .texOffs(872, 0).addBox(-8F, -15F, -1F, 16F, 30F, 44F)
                        .texOffs(144, 152).addBox(-12F, -11F, -1F, 24F, 22F, 44F)
                        .texOffs(258, 218).addBox(-0.5F, -25.5357F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back5 = back4.addOrReplaceChild("back_5",
                CubeListBuilder.create()
                        .texOffs(752, 82).addBox(-6F, -12F, -1F, 12F, 24F, 44F)
                        .texOffs(384, 152).addBox(-10F, -8F, -1F, 20F, 16F, 44F)
                        .texOffs(344, 218).addBox(-0.5F, -23.191F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back6 = back5.addOrReplaceChild("back_6",
                CubeListBuilder.create()
                        .texOffs(280, 152).addBox(-4F, -10F, -1F, 8F, 20F, 44F)
                        .texOffs(616, 152).addBox(-8F, -6F, -1F, 16F, 12F, 44F)
                        .texOffs(430, 218).addBox(-0.5F, -20.546F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back7 = back6.addOrReplaceChild("back_7",
                CubeListBuilder.create()
                        .texOffs(512, 152).addBox(-4F, -7F, -1F, 8F, 14F, 44F)
                        .texOffs(516, 218).addBox(-6F, -5F, -1F, 12F, 10F, 44F)
                        .texOffs(628, 218).addBox(-0.5F, -17.6218F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition back8 = back7.addOrReplaceChild("back_8",
                CubeListBuilder.create()
                        .texOffs(714, 218).addBox(-3F, -5F, -1F, 6F, 10F, 44F)
                        .texOffs(814, 218).addBox(-0.5F, -15.8F, 0F, 1F, 12F, 42F),
                PartPose.offset(0F, 0F, 42F));
        PartDefinition head = front3.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(206, 272).addBox(-16F, -15F, -20F, 32F, 18F, 22F)
                        .texOffs(602, 272).addBox(-19F, -10F, -24F, 38F, 13F, 20F)
                        .texOffs(718, 272).addBox(-17F, -8F, -34F, 34F, 11F, 12F)
                        .texOffs(296, 316).addBox(-12F, -6F, -40F, 24F, 9F, 7F)
                        .texOffs(466, 272).addBox(-17F, 2F, -36F, 34F, 2F, 34F),
                PartPose.offset(0F, 0F, -42F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(992, 0).addBox(-1.5F, -3F, -3F, 3F, 6F, 6F),
                PartPose.offset(17.6F, -7F, -26F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(994, 152).addBox(-1.5F, -3F, -3F, 3F, 6F, 6F),
                PartPose.offset(-17.6F, -7F, -26F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(54, 272).addBox(-22F, 0F, -30F, 44F, 9F, 32F)
                        .texOffs(104, 316).addBox(-19F, 0F, -39F, 38F, 7F, 10F)
                        .texOffs(314, 272).addBox(-20F, -1F, -36F, 40F, 2F, 36F),
                PartPose.offset(0F, 4F, 0F));
        head.addOrReplaceChild("tooth_0",
                CubeListBuilder.create()
                        .texOffs(1016, 152).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-16F, 3F, -31F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_0",
                CubeListBuilder.create()
                        .texOffs(1020, 152).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-17.92F, 0F, -32F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_1",
                CubeListBuilder.create()
                        .texOffs(1010, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-12F, 3F, -31F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_1",
                CubeListBuilder.create()
                        .texOffs(1014, 0).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-13.44F, 0F, -32F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_2",
                CubeListBuilder.create()
                        .texOffs(1014, 218).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-8F, 3F, -36F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_2",
                CubeListBuilder.create()
                        .texOffs(1018, 218).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(-8.96F, 0F, -36F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_3",
                CubeListBuilder.create()
                        .texOffs(1018, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-4F, 3F, -36F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_3",
                CubeListBuilder.create()
                        .texOffs(1008, 82).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(-4.48F, 0F, -36F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_4",
                CubeListBuilder.create()
                        .texOffs(1010, 272).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 3F, -36F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_4",
                CubeListBuilder.create()
                        .texOffs(1014, 272).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 0F, -36F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_5",
                CubeListBuilder.create()
                        .texOffs(1012, 82).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(4F, 3F, -36F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_5",
                CubeListBuilder.create()
                        .texOffs(1016, 82).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(4.48F, 0F, -36F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_6",
                CubeListBuilder.create()
                        .texOffs(1018, 272).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(8F, 3F, -36F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_6",
                CubeListBuilder.create()
                        .texOffs(470, 316).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(8.96F, 0F, -36F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_7",
                CubeListBuilder.create()
                        .texOffs(1020, 82).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(12F, 3F, -31F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_7",
                CubeListBuilder.create()
                        .texOffs(1012, 152).addBox(-0.5F, -8F, -0.5F, 1F, 8F, 1F),
                PartPose.offsetAndRotation(13.44F, 0F, -32F, -0.20944F, 0F, 0F));
        head.addOrReplaceChild("tooth_8",
                CubeListBuilder.create()
                        .texOffs(474, 316).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(16F, 3F, -31F, 0.20944F, 0F, 0F));
        jaw.addOrReplaceChild("fang_8",
                CubeListBuilder.create()
                        .texOffs(478, 316).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(17.92F, 0F, -32F, -0.20944F, 0F, 0F));
        PartDefinition inner = head.addOrReplaceChild("inner",
                CubeListBuilder.create()
                        .texOffs(922, 272).addBox(-6F, -4F, -16F, 12F, 4F, 18F)
                        .texOffs(986, 218).addBox(-4F, -5F, -20F, 8F, 4F, 6F)
                        .texOffs(482, 316).addBox(-4F, -1F, -20F, 1F, 4F, 1F)
                        .texOffs(486, 316).addBox(-1F, -1F, -20F, 1F, 4F, 1F)
                        .texOffs(490, 316).addBox(2F, -1F, -20F, 1F, 4F, 1F),
                PartPose.offset(0F, 2F, -4F));
        inner.addOrReplaceChild("inner_jaw",
                CubeListBuilder.create()
                        .texOffs(44, 316).addBox(-6F, 0F, -16F, 12F, 3F, 18F)
                        .texOffs(982, 272).addBox(-4F, 0F, -20F, 8F, 3F, 6F)
                        .texOffs(494, 316).addBox(-3F, -2F, -20F, 1F, 3F, 1F)
                        .texOffs(498, 316).addBox(0F, -2F, -20F, 1F, 3F, 1F)
                        .texOffs(502, 316).addBox(3F, -2F, -20F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("egg",
                CubeListBuilder.create()
                        .texOffs(200, 316).addBox(-6F, -10F, -6F, 12F, 5F, 12F)
                        .texOffs(810, 272).addBox(-5F, -5F, -9F, 10F, 5F, 18F)
                        .texOffs(358, 316).addBox(-9F, -5F, -5F, 18F, 5F, 10F)
                        .texOffs(866, 272).addBox(-5F, 0F, -9F, 10F, 5F, 18F)
                        .texOffs(414, 316).addBox(-9F, 0F, -5F, 18F, 5F, 10F)
                        .texOffs(248, 316).addBox(-6F, 5F, -6F, 12F, 5F, 12F),
                PartPose.offset(0F, 4F, -26F));
        back8.addOrReplaceChild("tip",
                CubeListBuilder.create()
                        .texOffs(0, 272).addBox(-0.5F, -9F, 0F, 1F, 18F, 26F)
                        .texOffs(0, 316).addBox(-2F, -2F, -3F, 4F, 4F, 18F),
                PartPose.offset(0F, 0F, 42F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
}
