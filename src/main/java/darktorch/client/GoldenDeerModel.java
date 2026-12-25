// Written by tools/sculpt.py from tools/creatures/beasts.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It stands stock still when something is coming. */
public class GoldenDeerModel extends EntityModel<LivingEntityRenderState> {
    public GoldenDeerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -5F, -9F, 8F, 9F, 10F)
                        .texOffs(36, 0).addBox(-3.5F, -5F, 0F, 7F, 8F, 10F)
                        .texOffs(70, 0).addBox(-3F, -6F, -8F, 6F, 2F, 16F),
                PartPose.offset(0F, -19F, 0F));
        PartDefinition neck = trunk.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-2.5F, -9F, -3F, 5F, 11F, 5F)
                        .texOffs(58, 19).addBox(-3F, -3F, -3.5F, 6F, 6F, 5F),
                PartPose.offsetAndRotation(0F, -3F, -8F, 0.48869F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(80, 19).addBox(-2.5F, -4F, -4F, 5F, 5F, 6F)
                        .texOffs(8, 35).addBox(-1.5F, -2F, -9F, 3F, 3F, 5F)
                        .texOffs(30, 45).addBox(-1.5F, -2.2F, -9.4F, 3F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -8F, -1F, -0.24435F, 0F, 0F));
        head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(114, 35).addBox(-0.4F, -1F, -1F, 1F, 2F, 2F),
                PartPose.offset(2.5F, -1.8F, -2.5F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(0, 45).addBox(0F, -1.5F, -0.5F, 5F, 3F, 1F),
                PartPose.offsetAndRotation(2F, -3.5F, 1F, 0F, 0.34907F, -0.41888F));
        PartDefinition antler0Left = head.addOrReplaceChild("antler_0_left",
                CubeListBuilder.create()
                        .texOffs(24, 35).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(1.5F, -4F, 0F, -0.5236F, 0F, 0.45379F));
        antler0Left.addOrReplaceChild("tine_0_left",
                CubeListBuilder.create()
                        .texOffs(58, 35).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -3.85F, 0F, 0.97738F, 0F, 0.24435F));
        PartDefinition antler1Left = antler0Left.addOrReplaceChild("antler_1_left",
                CubeListBuilder.create()
                        .texOffs(28, 35).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -7F, 0F, 0.41888F, 0F, 0.13963F));
        antler1Left.addOrReplaceChild("tine_1_left",
                CubeListBuilder.create()
                        .texOffs(66, 35).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.85F, 0F, 0.97738F, 0F, 0.24435F));
        PartDefinition antler2Left = antler1Left.addOrReplaceChild("antler_2_left",
                CubeListBuilder.create()
                        .texOffs(40, 35).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -7F, 0F, 0.34907F, 0F, -0.5236F));
        antler2Left.addOrReplaceChild("tine_2_left",
                CubeListBuilder.create()
                        .texOffs(120, 35).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.97738F, 0F, 0.24435F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(34, 19).addBox(-1.5F, -1F, -1.5F, 3F, 11F, 3F),
                PartPose.offset(2.5F, 2F, -7F));
        legFrontLeft.addOrReplaceChild("shin_front_left",
                CubeListBuilder.create()
                        .texOffs(102, 19).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                        .texOffs(70, 35).addBox(-1F, 7F, -1.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition legBackLeft = trunk.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-1.5F, -3F, -2.5F, 3F, 12F, 4F),
                PartPose.offset(2.5F, 2F, 8F));
        legBackLeft.addOrReplaceChild("shin_back_left",
                CubeListBuilder.create()
                        .texOffs(110, 19).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                        .texOffs(80, 35).addBox(-1F, 7F, -1.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 8F, 0F));
        head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(12, 45).addBox(-0.4F, -1F, -1F, 1F, 2F, 2F),
                PartPose.offset(-2.5F, -1.8F, -2.5F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(18, 45).addBox(-5F, -1.5F, -0.5F, 5F, 3F, 1F),
                PartPose.offsetAndRotation(-2F, -3.5F, 1F, 0F, -0.34907F, 0.41888F));
        PartDefinition antler0Right = head.addOrReplaceChild("antler_0_right",
                CubeListBuilder.create()
                        .texOffs(32, 35).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(-1.5F, -4F, 0F, -0.5236F, 0F, -0.45379F));
        antler0Right.addOrReplaceChild("tine_0_right",
                CubeListBuilder.create()
                        .texOffs(62, 35).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -3.85F, 0F, 0.97738F, 0F, -0.24435F));
        PartDefinition antler1Right = antler0Right.addOrReplaceChild("antler_1_right",
                CubeListBuilder.create()
                        .texOffs(36, 35).addBox(-0.5F, -7F, -0.5F, 1F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -7F, 0F, 0.41888F, 0F, -0.13963F));
        antler1Right.addOrReplaceChild("tine_1_right",
                CubeListBuilder.create()
                        .texOffs(90, 35).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.85F, 0F, 0.97738F, 0F, -0.24435F));
        PartDefinition antler2Right = antler1Right.addOrReplaceChild("antler_2_right",
                CubeListBuilder.create()
                        .texOffs(44, 35).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -7F, 0F, 0.34907F, 0F, 0.5236F));
        antler2Right.addOrReplaceChild("tine_2_right",
                CubeListBuilder.create()
                        .texOffs(124, 35).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, 0.97738F, 0F, -0.24435F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(46, 19).addBox(-1.5F, -1F, -1.5F, 3F, 11F, 3F),
                PartPose.offset(-2.5F, 2F, -7F));
        legFrontRight.addOrReplaceChild("shin_front_right",
                CubeListBuilder.create()
                        .texOffs(118, 19).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                        .texOffs(94, 35).addBox(-1F, 7F, -1.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 8F, 0F));
        PartDefinition legBackRight = trunk.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(20, 19).addBox(-1.5F, -3F, -2.5F, 3F, 12F, 4F),
                PartPose.offset(-2.5F, 2F, 8F));
        legBackRight.addOrReplaceChild("shin_back_right",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-1F, 0F, -1F, 2F, 8F, 2F)
                        .texOffs(104, 35).addBox(-1F, 7F, -1.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 8F, 0F));
        trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(48, 35).addBox(-1.5F, 0F, -0.5F, 3F, 5F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 10F, 0.41888F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
