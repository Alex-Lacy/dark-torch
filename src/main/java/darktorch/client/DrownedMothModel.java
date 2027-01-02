// Written by tools/sculpt.py from tools/creatures/folk.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** It wants the light more than you do. */
public class DrownedMothModel extends EntityModel<LivingEntityRenderState> {
    public DrownedMothModel(ModelPart root) {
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
                        .texOffs(0, 18).addBox(-1.8F, -1.8F, -2.5F, 4F, 3F, 4F)
                        .texOffs(50, 0).addBox(-1F, -1F, 1.5F, 2F, 2F, 5F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(50, 9).addBox(-1F, -1.09F, -2.4F, 2F, 2F, 2F, new CubeDeformation(0.39F, 0.34F, 0.45F))
                        .texOffs(48, 25).addBox(-2.05F, -0.86F, -2.44F, 1F, 1F, 1F)
                        .texOffs(52, 25).addBox(1.05F, -0.86F, -2.44F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, -2.5F));
        head.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(0F, -0.68F, -0.5F, 5F, 1F, 2F, new CubeDeformation(-0.12F, -0.17F, -0.51F)),
                PartPose.offsetAndRotation(0.6F, -1F, -1.6F, -0.34907F, 0.69813F, -0.5236F));
        PartDefinition wingLeft = trunk.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, 0F, -1F, 5F, 1F, 8F),
                PartPose.offset(0.6F, -1.4F, -2F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(0F, 0F, -0.92F, 4F, 1F, 8F),
                PartPose.offsetAndRotation(5F, 0F, 0F, 0F, 0F, 0.38397F));
        trunk.addOrReplaceChild("hind_left",
                CubeListBuilder.create()
                        .texOffs(16, 18).addBox(0F, 0F, 0F, 6F, 1F, 6F),
                PartPose.offsetAndRotation(1.2F, -0.6F, 2.5F, 0F, -0.24435F, 0F));
        trunk.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(58, 9).addBox(-0.3F, 0F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1F, 1F, -1.6F, 0F, 0F, -0.5236F));
        trunk.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(14, 25).addBox(-0.3F, 0F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1F, 1F, -0.3F, 0F, 0F, -0.5236F));
        trunk.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(18, 25).addBox(-0.3F, 0.04F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1F, 1F, 1F, 0F, 0F, -0.5236F));
        head.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(22, 25).addBox(-5F, -0.68F, -0.5F, 5F, 1F, 2F, new CubeDeformation(-0.12F, -0.17F, -0.51F)),
                PartPose.offsetAndRotation(-0.6F, -1F, -1.6F, -0.34907F, -0.69813F, 0.5236F));
        PartDefinition wingRight = trunk.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 9).addBox(-5F, 0F, -1F, 5F, 1F, 8F),
                PartPose.offset(-0.6F, -1.4F, -2F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(26, 9).addBox(-4F, 0F, -0.92F, 4F, 1F, 8F),
                PartPose.offsetAndRotation(-5F, 0F, 0F, 0F, 0F, -0.38397F));
        trunk.addOrReplaceChild("hind_right",
                CubeListBuilder.create()
                        .texOffs(40, 18).addBox(-6F, 0.04F, 0F, 6F, 1F, 6F),
                PartPose.offsetAndRotation(-1.2F, -0.6F, 2.5F, 0F, 0.24435F, 0F));
        trunk.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(36, 25).addBox(-0.3F, 0F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1F, 1F, -1.6F, 0F, 0F, 0.5236F));
        trunk.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(40, 25).addBox(-0.3F, 0F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1F, 1F, -0.3F, 0F, 0F, 0.5236F));
        trunk.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(44, 25).addBox(-0.3F, 0F, -0.3F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1F, 1F, 1F, 0F, 0F, 0.5236F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
