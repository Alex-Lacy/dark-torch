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

/** Always looking at something shiny. */
public class SwordCrowModel extends EntityModel<LivingEntityRenderState> {
    public SwordCrowModel(ModelPart root) {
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
                        .texOffs(0, 0).addBox(-2F, -3F, -3F, 4F, 4F, 7F)
                        .texOffs(22, 18).addBox(-1.5F, -2F, -4F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 0F, -0.31416F, 0F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.5F, -3F, -2.5F, 3F, 3F, 4F)
                        .texOffs(32, 18).addBox(-0.5F, -2F, -5.5F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -2F, -3.5F, 0.31416F, 0F, 0F));
        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(40, 18).addBox(-0.5F, 0F, -2.6F, 1F, 1F, 3F),
                PartPose.offset(0F, -1F, -2.5F));
        PartDefinition wingLeft = trunk.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(0F, -0.5F, -1F, 7F, 1F, 6F),
                PartPose.offset(2F, -2F, -2F));
        wingLeft.addOrReplaceChild("tip_left",
                CubeListBuilder.create()
                        .texOffs(26, 11).addBox(0F, -0.5F, -1F, 6F, 1F, 5F),
                PartPose.offset(7F, 0F, 0F));
        trunk.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(48, 18).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(56, 18).addBox(-1F, 2.5F, -1.5F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(1F, 1F, 0F, 0.31416F, 0F, 0F));
        PartDefinition wingRight = trunk.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 11).addBox(-7F, -0.5F, -1F, 7F, 1F, 6F),
                PartPose.offset(-2F, -2F, -2F));
        wingRight.addOrReplaceChild("tip_right",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-6F, -0.5F, -1F, 6F, 1F, 5F),
                PartPose.offset(-7F, 0F, 0F));
        trunk.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(52, 18).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F)
                        .texOffs(0, 24).addBox(-1F, 2.5F, -1.5F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(-1F, 1F, 0F, 0.31416F, 0F, 0F));
        trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(48, 11).addBox(-1.5F, 0F, 0F, 3F, 1F, 5F),
                PartPose.offsetAndRotation(0F, -2F, 4F, -0.13963F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
