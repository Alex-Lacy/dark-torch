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
                        .texOffs(96, 33).addBox(-4.4F, -4F, -2.8F, 9F, 5F, 6F)
                        .texOffs(0, 46).addBox(-4.8F, -1.4F, -3.2F, 10F, 5F, 6F)
                        .texOffs(16, 67).addBox(-5F, -2.6F, -3.4F, 10F, 2F, 7F)
                        .texOffs(118, 67).addBox(-1.6F, -2.4F, -4.2F, 3F, 3F, 1F),
                PartPose.offset(0F, 2F, 0F));
        body.addOrReplaceChild("wrap_front",
                CubeListBuilder.create()
                        .texOffs(50, 67).addBox(-4F, 0F, -0.6F, 8F, 8F, 1F)
                        .texOffs(120, 19).addBox(-1.4F, -1.4F, -1.2F, 2F, 8F, 1F),
                PartPose.offset(0F, 2F, -2.6F));
        body.addOrReplaceChild("wrap_back",
                CubeListBuilder.create()
                        .texOffs(32, 46).addBox(-4.2F, 0F, -0.4F, 8F, 9F, 1F),
                PartPose.offset(0F, 2F, 2.6F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(50, 46).addBox(-4.4F, -5F, -2.7F, 9F, 5F, 5F)
                        .texOffs(76, 0).addBox(-6F, -11F, -3.6F, 12F, 7F, 7F)
                        .texOffs(0, 86).addBox(-5F, -12.4F, -2.4F, 10F, 2F, 5F)
                        .texOffs(90, 86).addBox(-3.2F, -13.6F, -2F, 6F, 2F, 4F),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(68, 67).addBox(-2.7F, -3F, -2.4F, 5F, 4F, 5F)
                        .texOffs(48, 0).addBox(-3.4F, -10F, -3.8F, 7F, 8F, 7F)
                        .texOffs(40, 93).addBox(-0.7F, -6.6F, -4.8F, 1F, 3F, 1F)
                        .texOffs(78, 46).addBox(-3.6F, -10.4F, -3F, 7F, 3F, 7F)
                        .texOffs(92, 93).addBox(-2.6F, -3.4F, -4.2F, 5F, 2F, 1F),
                PartPose.offset(0F, -12.6F, -0.4F));
        head.addOrReplaceChild("hood",
                CubeListBuilder.create()
                        .texOffs(88, 67).addBox(-3.6F, -7.2F, -3.6F, 7F, 1F, 8F)
                        .texOffs(42, 33).addBox(-4.4F, -6F, -4.6F, 9F, 2F, 10F)
                        .texOffs(30, 86).addBox(-2.4F, -6F, 4.4F, 5F, 4F, 3F)
                        .texOffs(118, 57).addBox(-1.4F, -4.4F, 6.6F, 3F, 4F, 2F)
                        .texOffs(0, 0).addBox(-4.4F, -4.6F, -4.8F, 2F, 9F, 10F)
                        .texOffs(24, 0).addBox(2.8F, -4.6F, -4.8F, 2F, 9F, 10F)
                        .texOffs(84, 19).addBox(-3.4F, -4.8F, 2.6F, 7F, 10F, 3F)
                        .texOffs(44, 93).addBox(-3.6F, -6.4F, -5.8F, 7F, 2F, 2F)
                        .texOffs(62, 93).addBox(-3F, -3.4F, -4.2F, 6F, 3F, 1F),
                PartPose.offset(0F, -5F, 0F));
        chest.addOrReplaceChild("cowl",
                CubeListBuilder.create()
                        .texOffs(0, 57).addBox(-4.8F, -2.8F, -4F, 10F, 2F, 8F)
                        .texOffs(0, 33).addBox(-6.2F, -1.2F, -4.4F, 12F, 4F, 9F),
                PartPose.offset(0F, -11.6F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(106, 46).addBox(-2.4F, -2.2F, -2.6F, 5F, 5F, 5F)
                        .texOffs(36, 57).addBox(-2F, 2F, -2.2F, 4F, 6F, 4F),
                PartPose.offset(7F, -9.4F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(46, 86).addBox(-1.9F, -1.4F, -2F, 4F, 3F, 4F)
                        .texOffs(114, 0).addBox(-1.7F, 1F, -1.9F, 3F, 6F, 4F)
                        .texOffs(110, 86).addBox(-1.9F, 4.6F, -2.1F, 4F, 2F, 4F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition handLeft = foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(116, 77).addBox(-1.2F, -0.6F, -1.9F, 2F, 3F, 4F)
                        .texOffs(0, 93).addBox(-1F, 1.8F, -1.9F, 2F, 2F, 4F)
                        .texOffs(76, 93).addBox(-1.8F, 0.4F, -2.8F, 2F, 2F, 2F),
                PartPose.offset(0F, 8F, 0F));
        handLeft.addOrReplaceChild("light_left",
                CubeListBuilder.create()
                        .texOffs(52, 57).addBox(-1.6F, -2F, -2.4F, 3F, 5F, 5F),
                PartPose.offset(0F, 1.8F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.4F, 0F, -2.6F, 5F, 9F, 5F)
                        .texOffs(20, 19).addBox(-2.7F, 0F, -2.9F, 5F, 8F, 6F),
                PartPose.offset(2.5F, 0F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(44, 77).addBox(-2.1F, -1.8F, -2.5F, 4F, 3F, 5F)
                        .texOffs(104, 19).addBox(-1.9F, 1.4F, -2F, 4F, 8F, 4F)
                        .texOffs(62, 77).addBox(-2.1F, 5.6F, -2.2F, 4F, 3F, 5F),
                PartPose.offset(0F, 10F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(0, 77).addBox(-1.9F, -0.4F, -4F, 4F, 2F, 7F),
                PartPose.offset(0F, 9.6F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(68, 57).addBox(-2.4F, -2.2F, -2.6F, 5F, 5F, 5F)
                        .texOffs(88, 57).addBox(-2F, 2F, -2.2F, 4F, 6F, 4F),
                PartPose.offset(-7F, -9.4F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(62, 86).addBox(-1.9F, -1.4F, -2F, 4F, 3F, 4F)
                        .texOffs(104, 57).addBox(-1.7F, 1F, -1.9F, 3F, 6F, 4F)
                        .texOffs(12, 93).addBox(-1.9F, 4.6F, -2.1F, 4F, 2F, 4F),
                PartPose.offset(0F, 8.6F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(78, 86).addBox(-1.2F, -0.6F, -1.9F, 2F, 3F, 4F)
                        .texOffs(28, 93).addBox(-1F, 1.8F, -1.9F, 2F, 2F, 4F)
                        .texOffs(84, 93).addBox(0.2F, 0.4F, -2.8F, 2F, 2F, 2F),
                PartPose.offset(0F, 8F, 0F));
        handRight.addOrReplaceChild("light_right",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-1.6F, -2F, -2.4F, 3F, 5F, 5F),
                PartPose.offset(0F, 1.8F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(42, 19).addBox(-2.4F, 0F, -2.6F, 5F, 9F, 5F)
                        .texOffs(62, 19).addBox(-2.7F, 0F, -2.9F, 5F, 8F, 6F),
                PartPose.offset(-2.5F, 0F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(80, 77).addBox(-2.1F, -1.8F, -2.5F, 4F, 3F, 5F)
                        .texOffs(80, 33).addBox(-1.9F, 1.4F, -2F, 4F, 8F, 4F)
                        .texOffs(98, 77).addBox(-2.1F, 5.6F, -2.2F, 4F, 3F, 5F),
                PartPose.offset(0F, 10F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(22, 77).addBox(-1.9F, -0.4F, -4F, 4F, 2F, 7F),
                PartPose.offset(0F, 9.6F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
