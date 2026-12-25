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

/** The speck that moves. */
public class GlimmerBeetleModel extends EntityModel<LivingEntityRenderState> {
    public GlimmerBeetleModel(ModelPart root) {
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
                        .texOffs(0, 0).addBox(-3F, -3F, -3F, 6F, 3F, 8F)
                        .texOffs(24, 21).addBox(-2F, -4F, -1F, 4F, 1F, 5F)
                        .texOffs(0, 29).addBox(-2.5F, -2.5F, -5F, 5F, 2F, 2F),
                PartPose.offset(0F, -2F, 0F));
        trunk.addOrReplaceChild("speck",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, -4F, 1F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(14, 29).addBox(-1.5F, -1F, -2F, 3F, 2F, 2F),
                PartPose.offset(0F, -1.5F, -5F));
        head.addOrReplaceChild("feeler_left",
                CubeListBuilder.create()
                        .texOffs(42, 21).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1F, -1F, -2F, -0.41888F, -0.41888F, 0F));
        trunk.addOrReplaceChild("leg_0_left",
                CubeListBuilder.create()
                        .texOffs(24, 29).addBox(0F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(3F, -0.5F, -2F, 0F, 0.34907F, 0.41888F));
        trunk.addOrReplaceChild("leg_1_left",
                CubeListBuilder.create()
                        .texOffs(34, 29).addBox(0F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(3F, -0.5F, 0.6F, 0F, 0F, 0.41888F));
        trunk.addOrReplaceChild("leg_2_left",
                CubeListBuilder.create()
                        .texOffs(44, 29).addBox(0F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(3F, -0.5F, 3.2F, 0F, -0.34907F, 0.41888F));
        head.addOrReplaceChild("feeler_right",
                CubeListBuilder.create()
                        .texOffs(52, 21).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1F, -1F, -2F, -0.41888F, 0.41888F, 0F));
        trunk.addOrReplaceChild("leg_0_right",
                CubeListBuilder.create()
                        .texOffs(54, 29).addBox(-4F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-3F, -0.5F, -2F, 0F, -0.34907F, -0.41888F));
        trunk.addOrReplaceChild("leg_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-4F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-3F, -0.5F, 0.6F, 0F, 0F, -0.41888F));
        trunk.addOrReplaceChild("leg_2_right",
                CubeListBuilder.create()
                        .texOffs(10, 33).addBox(-4F, 0F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-3F, -0.5F, 3.2F, 0F, 0.34907F, -0.41888F));
        body.addOrReplaceChild("ball",
                CubeListBuilder.create()
                        .texOffs(32, 11).addBox(-3F, -4F, -3F, 6F, 2F, 6F)
                        .texOffs(28, 0).addBox(-4F, -2F, -4F, 8F, 2F, 8F)
                        .texOffs(0, 11).addBox(-4F, 0F, -4F, 8F, 2F, 8F)
                        .texOffs(0, 21).addBox(-3F, 2F, -3F, 6F, 2F, 6F),
                PartPose.offset(0F, -4F, 9F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
