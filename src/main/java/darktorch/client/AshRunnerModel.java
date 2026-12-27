// Written by tools/sculpt.py from tools/creatures/ash_runner.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Somebody ran here once. */
public class AshRunnerModel extends EntityModel<LivingEntityRenderState> {
    public AshRunnerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(42, 14).addBox(-3.4F, -3F, -2.2F, 7F, 5F, 4F)
                        .texOffs(86, 14).addBox(-3.8F, -0.6F, -2.5F, 8F, 2F, 5F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-3.2F, -3.2F, -2F, 6F, 3F, 4F)
                        .texOffs(110, 0).addBox(-4F, -8.4F, -2.4F, 2F, 6F, 5F)
                        .texOffs(0, 14).addBox(2F, -8.4F, -2.4F, 2F, 6F, 5F)
                        .texOffs(36, 25).addBox(-4.6F, -10.2F, -1.8F, 9F, 2F, 4F),
                PartPose.offset(0F, -3F, 0F));
        chest.addOrReplaceChild("glass",
                CubeListBuilder.create()
                        .texOffs(16, 32).addBox(-1.5F, -2.5F, -1F, 3F, 1F, 2F)
                        .texOffs(36, 32).addBox(-1F, -1.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(124, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(42, 32).addBox(-1F, 0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(26, 32).addBox(-1.5F, 1.5F, -1F, 3F, 1F, 2F),
                PartPose.offset(0F, -5.7F, 0F));
        chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(62, 25).addBox(-1.4F, -2F, -1.4F, 3F, 3F, 3F)
                        .texOffs(32, 0).addBox(-3F, -8.6F, -3.2F, 6F, 7F, 6F)
                        .texOffs(74, 25).addBox(-2.4F, -9.4F, -2.4F, 5F, 1F, 5F)
                        .texOffs(94, 25).addBox(-2.4F, -8F, 2.4F, 5F, 4F, 2F),
                PartPose.offset(0F, -10F, 0F));
        chest.addOrReplaceChild("streams",
                CubeListBuilder.create()
                        .texOffs(34, 14).addBox(-4.6F, 0F, -0.4F, 3F, 9F, 1F)
                        .texOffs(64, 14).addBox(1.6F, 0F, -0.2F, 3F, 7F, 1F),
                PartPose.offset(0F, -8.6F, 2.4F));
        body.addOrReplaceChild("wake",
                CubeListBuilder.create()
                        .texOffs(72, 14).addBox(-3F, 0F, -0.4F, 6F, 7F, 1F)
                        .texOffs(80, 0).addBox(-1F, 0.6F, 0.2F, 2F, 11F, 1F),
                PartPose.offset(0F, -1F, 2.4F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-1.5F, -1.3F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(5.2F, -9F, 0F));
        PartDefinition foreLeft = armLeft.addOrReplaceChild("fore_left",
                CubeListBuilder.create()
                        .texOffs(14, 14).addBox(-1.2F, -0.6F, -1.3F, 2F, 8F, 3F),
                PartPose.offset(0F, 7.6F, 0F));
        foreLeft.addOrReplaceChild("hand_left",
                CubeListBuilder.create()
                        .texOffs(108, 25).addBox(-1.1F, -0.4F, -1.4F, 2F, 3F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition thighLeft = body.addOrReplaceChild("thigh_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.9F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offset(1.9F, 0.4F, 0F));
        PartDefinition shinLeft = thighLeft.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-1.5F, -1F, -1.6F, 3F, 10F, 3F)
                        .texOffs(0, 32).addBox(-1.3F, 1F, 0.6F, 3F, 4F, 1F),
                PartPose.offset(0F, 9.6F, 0F));
        shinLeft.addOrReplaceChild("foot_left",
                CubeListBuilder.create()
                        .texOffs(112, 14).addBox(-1.5F, -0.2F, -3.8F, 3F, 2F, 5F),
                PartPose.offset(0F, 8.4F, 0F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(-1.5F, -1.3F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(-5.2F, -9F, 0F));
        PartDefinition foreRight = armRight.addOrReplaceChild("fore_right",
                CubeListBuilder.create()
                        .texOffs(24, 14).addBox(-1.2F, -0.6F, -1.3F, 2F, 8F, 3F),
                PartPose.offset(0F, 7.6F, 0F));
        foreRight.addOrReplaceChild("hand_right",
                CubeListBuilder.create()
                        .texOffs(118, 25).addBox(-1.1F, -0.4F, -1.4F, 2F, 3F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition thighRight = body.addOrReplaceChild("thigh_right",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-1.9F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offset(-1.9F, 0.4F, 0F));
        PartDefinition shinRight = thighRight.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-1.5F, -1F, -1.6F, 3F, 10F, 3F)
                        .texOffs(8, 32).addBox(-1.3F, 1F, 0.6F, 3F, 4F, 1F),
                PartPose.offset(0F, 9.6F, 0F));
        shinRight.addOrReplaceChild("foot_right",
                CubeListBuilder.create()
                        .texOffs(20, 25).addBox(-1.5F, -0.2F, -3.8F, 3F, 2F, 5F),
                PartPose.offset(0F, 8.4F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
