// Written by tools/sculpt.py from tools/creatures/wrestler.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Let me go, for the day breaketh. */
public class WrestlerModel extends EntityModel<LivingEntityRenderState> {
    public WrestlerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(62, 44).addBox(-4.4F, -4F, -2.8F, 9F, 5F, 6F)
                        .texOffs(92, 44).addBox(-4.8F, -1.4F, -3.2F, 10F, 5F, 6F)
                        .texOffs(34, 77).addBox(-5F, -2.6F, -3.4F, 10F, 2F, 7F)
                        .texOffs(84, 111).addBox(-1.6F, -2.4F, -4.2F, 3F, 3F, 1F),
                PartPose.offset(0F, 2F, 0F));
        body.addOrReplaceChild("wrap_front",
                CubeListBuilder.create()
                        .texOffs(68, 77).addBox(-4F, 0F, -0.6F, 8F, 8F, 1F)
                        .texOffs(116, 15).addBox(-1.4F, -1.4F, -1.2F, 2F, 8F, 1F),
                PartPose.offset(0F, 2F, -2.6F));
        body.addOrReplaceChild("wrap_back",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-4.2F, 0F, -0.4F, 8F, 9F, 1F),
                PartPose.offset(0F, 2F, 2.6F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-5F, -5F, -3F, 10F, 5F, 6F)
                        .texOffs(0, 0).addBox(-7F, -11F, -4.2F, 14F, 7F, 8F)
                        .texOffs(54, 87).addBox(-6F, -12.6F, -2.8F, 12F, 2F, 6F)
                        .texOffs(0, 104).addBox(-3.8F, -13.8F, -2.4F, 8F, 2F, 5F),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(86, 77).addBox(-2.7F, -3F, -2.4F, 5F, 4F, 5F)
                        .texOffs(44, 0).addBox(-3.4F, -10F, -3.8F, 7F, 8F, 7F)
                        .texOffs(122, 15).addBox(-0.6F, -5.7F, -4.6F, 1F, 2F, 1F)
                        .texOffs(18, 67).addBox(-3.6F, -10.4F, -3F, 7F, 3F, 7F)
                        .texOffs(108, 111).addBox(-2.6F, -3.4F, -4.2F, 5F, 2F, 1F),
                PartPose.offset(0F, -12.6F, -0.4F));
        head.addOrReplaceChild("hood",
                CubeListBuilder.create()
                        .texOffs(90, 87).addBox(-3F, -6.3F, -2.8F, 6F, 1F, 7F)
                        .texOffs(46, 67).addBox(-4F, -5.7F, -4.5F, 8F, 1F, 9F)
                        .texOffs(72, 0).addBox(-4.4F, -4.4F, -4.8F, 1F, 5F, 10F)
                        .texOffs(94, 0).addBox(3F, -4.4F, -4.8F, 1F, 5F, 10F)
                        .texOffs(0, 15).addBox(-5.2F, 0F, -5F, 2F, 5F, 10F)
                        .texOffs(24, 15).addBox(3.4F, 0F, -5F, 2F, 5F, 10F)
                        .texOffs(26, 104).addBox(-3.2F, -4.6F, 3F, 6F, 5F, 2F)
                        .texOffs(42, 104).addBox(-3.8F, 0F, 3.4F, 8F, 5F, 2F)
                        .texOffs(116, 87).addBox(-2F, -3.6F, 5F, 4F, 5F, 2F)
                        .texOffs(64, 118).addBox(-3.4F, -5.4F, -5.5F, 7F, 1F, 1F)
                        .texOffs(0, 118).addBox(-3F, -4.3F, -4.1F, 6F, 2F, 1F),
                PartPose.offset(0F, -5F, 0F));
        chest.addOrReplaceChild("cowl",
                CubeListBuilder.create()
                        .texOffs(32, 56).addBox(-6.2F, -2.4F, -4.4F, 12F, 2F, 9F)
                        .texOffs(24, 30).addBox(-7.6F, -0.8F, -4.9F, 15F, 3F, 10F)
                        .texOffs(14, 118).addBox(-4.6F, 1.6F, -5.1F, 9F, 2F, 1F),
                PartPose.offset(0F, -11.6F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-3F, -2.6F, -3.1F, 6F, 6F, 6F)
                        .texOffs(74, 56).addBox(-2.6F, 2F, -2.6F, 5F, 6F, 5F),
                PartPose.offset(8.2F, -9.2F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-2.3F, -1.4F, -2.4F, 5F, 3F, 5F)
                        .texOffs(80, 67).addBox(-2.1F, 1F, -2.2F, 4F, 6F, 4F)
                        .texOffs(62, 104).addBox(-2.3F, 4.6F, -2.4F, 5F, 2F, 5F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(82, 104).addBox(-1.4F, -0.6F, -2.2F, 3F, 3F, 4F)
                        .texOffs(96, 104).addBox(-1.2F, 2F, -2.2F, 2F, 3F, 4F)
                        .texOffs(68, 111).addBox(-2.1F, 0.4F, -3.2F, 2F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        handLeft.addOrReplaceChild("light_left",
                CubeListBuilder.create()
                        .texOffs(96, 67).addBox(-1.8F, -2F, -2.7F, 4F, 5F, 5F),
                PartPose.offset(0F, 1.8F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(48, 15).addBox(-2.7F, 0F, -2.8F, 5F, 9F, 6F)
                        .texOffs(92, 15).addBox(-3F, 0F, -3.1F, 6F, 8F, 6F),
                PartPose.offset(2.8F, 0F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(20, 96).addBox(-2.4F, -1.8F, -2.7F, 5F, 3F, 5F)
                        .texOffs(74, 30).addBox(-2.2F, 1.4F, -2.1F, 4F, 8F, 5F)
                        .texOffs(40, 96).addBox(-2.4F, 5.6F, -2.3F, 5F, 3F, 5F),
                PartPose.offset(0F, 10F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(106, 77).addBox(-1.9F, -0.4F, -4F, 4F, 2F, 7F),
                PartPose.offset(0F, 9.6F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(24, 44).addBox(-3F, -2.6F, -3.1F, 6F, 6F, 6F)
                        .texOffs(94, 56).addBox(-2.6F, 2F, -2.6F, 5F, 6F, 5F),
                PartPose.offset(-8.2F, -9.2F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(60, 96).addBox(-2.3F, -1.4F, -2.4F, 5F, 3F, 5F)
                        .texOffs(0, 77).addBox(-2.1F, 1F, -2.2F, 4F, 6F, 4F)
                        .texOffs(108, 104).addBox(-2.3F, 4.6F, -2.4F, 5F, 2F, 5F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(0, 111).addBox(-1.4F, -0.6F, -2.2F, 3F, 3F, 4F)
                        .texOffs(14, 111).addBox(-1.2F, 2F, -2.2F, 2F, 3F, 4F)
                        .texOffs(76, 111).addBox(0.3F, 0.4F, -3.2F, 2F, 3F, 2F),
                PartPose.offset(0F, 8F, 0F));
        handRight.addOrReplaceChild("light_right",
                CubeListBuilder.create()
                        .texOffs(16, 77).addBox(-1.8F, -2F, -2.7F, 4F, 5F, 5F),
                PartPose.offset(0F, 1.8F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(70, 15).addBox(-2.7F, 0F, -2.8F, 5F, 9F, 6F)
                        .texOffs(0, 30).addBox(-3F, 0F, -3.1F, 6F, 8F, 6F),
                PartPose.offset(-2.8F, 0F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(80, 96).addBox(-2.4F, -1.8F, -2.7F, 5F, 3F, 5F)
                        .texOffs(92, 30).addBox(-2.2F, 1.4F, -2.1F, 4F, 8F, 5F)
                        .texOffs(100, 96).addBox(-2.4F, 5.6F, -2.3F, 5F, 3F, 5F),
                PartPose.offset(0F, 10F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-1.9F, -0.4F, -4F, 4F, 2F, 7F),
                PartPose.offset(0F, 9.6F, 0F));
        armRight.addOrReplaceChild("held_arm",
                CubeListBuilder.create()
                        .texOffs(114, 67).addBox(-4.555F, -2.645F, -2.3F, 2F, 5F, 5F)
                        .texOffs(48, 44).addBox(-3F, -3.22F, -2.76F, 1F, 6F, 6F)
                        .texOffs(34, 111).addBox(-7.085F, -1.61F, -1.61F, 3F, 3F, 3F)
                        .texOffs(120, 111).addBox(-8.81F, -1.61F, -1.61F, 2F, 1F, 2F)
                        .texOffs(34, 118).addBox(-8.005F, 0.345F, 0F, 1F, 1F, 2F)
                        .texOffs(80, 118).addBox(-4.095F, -3.105F, -3.75F, 5F, 1F, 1F)
                        .texOffs(92, 118).addBox(-4.095F, -1.495F, -4.0375F, 6F, 1F, 1F)
                        .texOffs(106, 118).addBox(-4.095F, 0.115F, -3.75F, 6F, 1F, 1F)
                        .texOffs(0, 121).addBox(-4.095F, 1.725F, -4.0375F, 4F, 1F, 1F)
                        .texOffs(10, 121).addBox(-3.75F, -2.76F, 2.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 4.4F, 0F, 0F, 0F, 0.41888F));
        chest.addOrReplaceChild("held_shoulder",
                CubeListBuilder.create()
                        .texOffs(114, 56).addBox(3.4F, -2.76F, -2.4F, 2F, 6F, 5F)
                        .texOffs(110, 30).addBox(3.1F, -3.36F, -2.88F, 1F, 7F, 6F)
                        .texOffs(46, 111).addBox(5.44F, -1.68F, -1.68F, 3F, 3F, 3F)
                        .texOffs(40, 118).addBox(8.08F, -1.68F, -1.68F, 2F, 1F, 2F)
                        .texOffs(48, 118).addBox(8.08F, 0.36F, 0F, 1F, 1F, 2F)
                        .texOffs(20, 121).addBox(-0.56F, -3.24F, -6.2F, 6F, 1F, 1F)
                        .texOffs(34, 121).addBox(-1.76F, -1.56F, -6.5F, 7F, 1F, 1F)
                        .texOffs(50, 121).addBox(-1.28F, 0.12F, -6.2F, 6F, 1F, 1F)
                        .texOffs(64, 121).addBox(0.4F, 1.8F, -6.5F, 5F, 1F, 1F)
                        .texOffs(54, 118).addBox(0.52F, -2.88F, 4.9F, 4F, 2F, 1F),
                PartPose.offsetAndRotation(4.4F, -9.4F, 0.4F, 0F, 0F, -1.2566F));
        shinLeft.addOrReplaceChild("held_calf",
                CubeListBuilder.create()
                        .texOffs(120, 96).addBox(2.4F, -1.955F, -1.7F, 1F, 4F, 3F)
                        .texOffs(22, 87).addBox(2.1F, -2.38F, -2.04F, 1F, 5F, 4F)
                        .texOffs(92, 111).addBox(3.845F, -1.19F, -1.19F, 2F, 2F, 2F)
                        .texOffs(124, 30).addBox(5.715F, -1.19F, -1.19F, 1F, 1F, 1F)
                        .texOffs(124, 44).addBox(5.715F, 0.255F, 0F, 1F, 1F, 1F)
                        .texOffs(76, 121).addBox(-0.405F, -2.295F, -3.25F, 4F, 1F, 1F)
                        .texOffs(86, 121).addBox(-1.255F, -1.105F, -3.4625F, 5F, 1F, 1F)
                        .texOffs(98, 121).addBox(-0.915F, 0.085F, -3.25F, 4F, 1F, 1F)
                        .texOffs(120, 118).addBox(0.275F, 1.275F, -3.4625F, 3F, 1F, 1F)
                        .texOffs(108, 121).addBox(0.36F, -2.04F, 2.3F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 3.6F, 0F, 0F, 3.1416F, -0.34907F));
        body.addOrReplaceChild("held_waist",
                CubeListBuilder.create()
                        .texOffs(32, 87).addBox(-6.785F, -2.415F, -2.1F, 2F, 5F, 4F)
                        .texOffs(116, 0).addBox(-5.4F, -2.94F, -2.52F, 1F, 6F, 5F)
                        .texOffs(58, 111).addBox(-9.095F, -1.47F, -1.47F, 2F, 3F, 3F)
                        .texOffs(116, 121).addBox(-10.67F, -1.47F, -1.47F, 2F, 1F, 1F)
                        .texOffs(122, 121).addBox(-9.935F, 0.315F, 0F, 1F, 1F, 1F)
                        .texOffs(0, 123).addBox(-6.365F, -2.835F, -4.35F, 5F, 1F, 1F)
                        .texOffs(12, 123).addBox(-6.365F, -1.365F, -4.6125F, 6F, 1F, 1F)
                        .texOffs(26, 123).addBox(-6.365F, 0.105F, -4.35F, 5F, 1F, 1F)
                        .texOffs(38, 123).addBox(-6.365F, 1.575F, -4.6125F, 4F, 1F, 1F)
                        .texOffs(48, 123).addBox(-6.05F, -2.52F, 3.2F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0.48869F));
        foreLeft.addOrReplaceChild("held_wrist",
                CubeListBuilder.create()
                        .texOffs(26, 111).addBox(2.1F, -1.955F, -1.7F, 1F, 4F, 3F)
                        .texOffs(44, 87).addBox(1.8F, -2.38F, -2.04F, 1F, 5F, 4F)
                        .texOffs(100, 111).addBox(3.545F, -1.19F, -1.19F, 2F, 2F, 2F)
                        .texOffs(58, 123).addBox(5.415F, -1.19F, -1.19F, 1F, 1F, 1F)
                        .texOffs(62, 123).addBox(5.415F, 0.255F, 0F, 1F, 1F, 1F)
                        .texOffs(66, 123).addBox(-0.705F, -2.295F, -3.05F, 4F, 1F, 1F)
                        .texOffs(76, 123).addBox(-1.555F, -1.105F, -3.2625F, 5F, 1F, 1F)
                        .texOffs(88, 123).addBox(-1.215F, 0.085F, -3.05F, 4F, 1F, 1F)
                        .texOffs(98, 123).addBox(-0.025F, 1.275F, -3.2625F, 3F, 1F, 1F)
                        .texOffs(106, 123).addBox(0.06F, -2.04F, 2.1F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 2.4F, 0F, 0F, 0F, -0.45379F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
