// Written by tools/sculpt.py from tools/creatures/stone_child.py. Change that, not this.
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

/** The youngest. She has decided to come with you. */
public class StoneChildModel extends EntityModel<LivingEntityRenderState> {
    public StoneChildModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-3F, -2F, -2F, 6F, 4F, 4F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(20, 13).addBox(-2.5F, -5F, -1.5F, 5F, 5F, 3F),
                PartPose.offset(0F, -1.5F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -6F, -3.5F, 7F, 6F, 7F)
                        .texOffs(28, 0).addBox(-3.5F, -6.5F, -3.5F, 7F, 3F, 7F, new CubeDeformation(0.3F))
                        .texOffs(36, 13).addBox(-3.5F, -4F, 0.5F, 7F, 4F, 3F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, -5F, 0F));
        head.addOrReplaceChild("plait_left",
                CubeListBuilder.create()
                        .texOffs(16, 21).addBox(-0.6F, 0F, -1F, 2F, 4F, 2F)
                        .texOffs(40, 21).addBox(-0.6F, 3.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.12F))
                        .texOffs(56, 21).addBox(-0.1F, 4.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(3.6F, -2.4F, 1F, 0F, 0F, -0.22689F));
        head.addOrReplaceChild("plait_right",
                CubeListBuilder.create()
                        .texOffs(24, 21).addBox(-1.4F, 0F, -1F, 2F, 4F, 2F)
                        .texOffs(48, 21).addBox(-1.4F, 3.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.12F))
                        .texOffs(60, 21).addBox(-0.9F, 4.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-3.6F, -2.4F, 1F, 0F, 0F, 0.22689F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(0F, -0.5F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(2.5F, -4.4F, 0F, 0F, 0F, -0.12217F));
        chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(56, 13).addBox(-2F, -0.5F, -1F, 2F, 5F, 2F)
                        .texOffs(32, 21).addBox(-2F, 4F, -1.5F, 2F, 2F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-2.5F, -4.4F, 0F, 0F, 0F, 0.12217F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(0, 28).addBox(-1F, 3.5F, -1.6F, 2F, 1F, 1F),
                PartPose.offset(1.5F, 0.5F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(8, 21).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(6, 28).addBox(-1F, 3.5F, -1.6F, 2F, 1F, 1F),
                PartPose.offset(-1.5F, 0.5F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
