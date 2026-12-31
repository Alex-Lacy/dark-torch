// Written by tools/sculpt.py from tools/creatures/garden_yard_child.py. Change that, not this.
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

/** A yard child: a stand-in for how she moves, until the real one is drawn. */
public class YardChildModel extends EntityModel<LivingEntityRenderState> {
    public YardChildModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create()
                        .texOffs(44, 16).addBox(-2.5F, -2F, -1.5F, 5F, 4F, 3F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -5.5F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(28, 16).addBox(-2.5F, -5F, -1.5F, 5F, 5F, 3F),
                PartPose.offset(0F, -1.5F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3.5F, -6F, -3.5F, 7F, 6F, 7F)
                        .texOffs(0, 16).addBox(-3.5F, -6.2F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, -5F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(0F, -0.5F, -1F, 2F, 5F, 2F)
                        .texOffs(10, 32).addBox(0F, 3.4F, -1F, 2F, 2F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(2.5F, -4.4F, 0F, 0F, 0F, -0.15708F));
        chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(8, 25).addBox(-2F, -0.5F, -1F, 2F, 5F, 2F)
                        .texOffs(18, 32).addBox(-2F, 3.4F, -1F, 2F, 2F, 2F, new CubeDeformation(0.2F)),
                PartPose.offsetAndRotation(-2.5F, -4.4F, 0F, 0F, 0F, 0.15708F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(16, 25).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(58, 25).addBox(-1F, 3.5F, -1.6F, 2F, 1F, 1F),
                PartPose.offset(1.4F, 0.5F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(24, 25).addBox(-1F, 0F, -1F, 2F, 5F, 2F)
                        .texOffs(46, 32).addBox(-1F, 3.5F, -1.6F, 2F, 1F, 1F),
                PartPose.offset(-1.4F, 0.5F, 0F));
        head.addOrReplaceChild("horns",
                CubeListBuilder.create()
                        .texOffs(26, 32).addBox(2.6F, -6.4F, -1.4F, 3F, 2F, 2F)
                        .texOffs(32, 25).addBox(4.4F, -5.6F, -1.6F, 2F, 3F, 2F)
                        .texOffs(40, 25).addBox(4.2F, -3.6F, -3.4F, 2F, 2F, 3F)
                        .texOffs(36, 32).addBox(-5.6F, -6.4F, -1.4F, 3F, 2F, 2F)
                        .texOffs(50, 25).addBox(-6.4F, -5.6F, -1.6F, 2F, 3F, 2F)
                        .texOffs(0, 32).addBox(-6.2F, -3.6F, -3.4F, 2F, 2F, 3F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
