// Written by tools/sculpt.py from tools/creatures/reveller.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A dead guest in a mask, who dances. */
public class RevellerModel extends EntityModel<LivingEntityRenderState> {
    public RevellerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(36, 82).addBox(-4F, -3F, -2F, 8F, 4F, 4F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(88, 25).addBox(-4F, -10F, -2F, 8F, 10F, 4F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cloth_white",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-4.5F, -10.4F, -2.6F, 9F, 11F, 5F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt_white",
                CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-4.5F, 0F, -2.6F, 9F, 9F, 5F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cloth_red",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-4.5F, -10.4F, -2.6F, 9F, 11F, 5F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt_red",
                CubeListBuilder.create()
                        .texOffs(28, 41).addBox(-4.5F, 0F, -2.6F, 9F, 9F, 5F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cloth_green",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-4.5F, -10.4F, -2.6F, 9F, 11F, 5F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt_green",
                CubeListBuilder.create()
                        .texOffs(56, 41).addBox(-4.5F, 0F, -2.6F, 9F, 9F, 5F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cloth_yellow",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-4.5F, -10.4F, -2.6F, 9F, 11F, 5F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt_yellow",
                CubeListBuilder.create()
                        .texOffs(84, 41).addBox(-4.5F, 0F, -2.6F, 9F, 9F, 5F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("cloth_purple",
                CubeListBuilder.create()
                        .texOffs(28, 25).addBox(-4.5F, -10.4F, -2.6F, 9F, 11F, 5F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt_purple",
                CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-4.5F, 0F, -2.6F, 9F, 9F, 5F),
                PartPose.offset(0F, -2F, 0F));
        chest.addOrReplaceChild("sash",
                CubeListBuilder.create()
                        .texOffs(4, 0).addBox(-1.5F, -7F, -3F, 3F, 14F, 6F),
                PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0.66323F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(28, 55).addBox(-3.5F, -7F, -3.5F, 7F, 7F, 7F)
                        .texOffs(40, 69).addBox(-4F, -6F, -2.5F, 8F, 5F, 6F),
                PartPose.offset(0F, -10F, 0F));
        head.addOrReplaceChild("mask_laughs",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-5F, -6F, -1F, 10F, 11F, 1F)
                        .texOffs(122, 55).addBox(-1F, -1F, -2F, 2F, 3F, 1F),
                PartPose.offset(0F, -3F, -4F));
        head.addOrReplaceChild("mask_weeps",
                CubeListBuilder.create()
                        .texOffs(100, 55).addBox(-5F, -6F, -1F, 10F, 11F, 1F)
                        .texOffs(0, 98).addBox(-1F, -1F, -2F, 2F, 3F, 1F),
                PartPose.offset(0F, -3F, -4F));
        head.addOrReplaceChild("wreath",
                CubeListBuilder.create()
                        .texOffs(0, 69).addBox(-5F, -1.5F, -5F, 10F, 3F, 10F)
                        .texOffs(56, 55).addBox(-5.5F, -2.5F, -5.5F, 11F, 3F, 11F)
                        .texOffs(120, 25).addBox(-5F, 1F, 3F, 2F, 5F, 2F)
                        .texOffs(40, 91).addBox(3F, 1F, 3F, 2F, 4F, 2F),
                PartPose.offset(0F, -6.5F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(112, 41).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(84, 82).addBox(-2F, -1.4F, -2F, 4F, 3F, 4F),
                PartPose.offset(5.5F, -9F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(112, 69).addBox(-1.4F, 0F, -1.4F, 3F, 6F, 3F),
                PartPose.offset(0F, 5.5F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(100, 91).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 5.5F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-1.7F, 0F, -1.7F, 3F, 6F, 3F),
                PartPose.offset(2F, 0F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(60, 82).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(0F, 6F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(48, 91).addBox(-1.5F, 0F, -3F, 3F, 1F, 5F),
                PartPose.offset(0F, 5F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(68, 69).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F)
                        .texOffs(100, 82).addBox(-2F, -1.4F, -2F, 4F, 3F, 4F),
                PartPose.offset(-5.5F, -9F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(12, 82).addBox(-1.4F, 0F, -1.4F, 3F, 6F, 3F),
                PartPose.offset(0F, 5.5F, 0F));
        PartDefinition handRight = foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(112, 91).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 5.5F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(24, 82).addBox(-1.7F, 0F, -1.7F, 3F, 6F, 3F),
                PartPose.offset(-2F, 0F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(72, 82).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(0F, 6F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(64, 91).addBox(-1.5F, 0F, -3F, 3F, 1F, 5F),
                PartPose.offset(0F, 5F, 0F));
        handRight.addOrReplaceChild("staff",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -15F, -0.5F, 1F, 24F, 1F)
                        .texOffs(112, 25).addBox(-1F, -14F, -1F, 2F, 9F, 2F)
                        .texOffs(116, 82).addBox(-1.5F, -19F, -1.5F, 3F, 4F, 3F)
                        .texOffs(18, 98).addBox(-1F, -20F, -1F, 2F, 1F, 2F),
                PartPose.offset(0F, 1F, 0F));
        chest.addOrReplaceChild("jug",
                CubeListBuilder.create()
                        .texOffs(56, 25).addBox(-4F, -7F, -4F, 8F, 8F, 8F)
                        .texOffs(0, 91).addBox(-3F, -8F, -3F, 6F, 1F, 6F)
                        .texOffs(24, 91).addBox(-2F, -11F, -2F, 4F, 3F, 4F)
                        .texOffs(80, 91).addBox(-2.5F, -12F, -2.5F, 5F, 1F, 5F)
                        .texOffs(80, 69).addBox(-4.2F, -4F, -4.2F, 8F, 2F, 8F)
                        .texOffs(6, 98).addBox(-1.5F, -12.2F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -21F, -1F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
