// Written by tools/sculpt.py from tools/creatures/garden_fledge_flock.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** A bird of the loft seen from far below: a body and two wings. */
public class FledgeFlockModel extends EntityModel<LivingEntityRenderState> {
    public FledgeFlockModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bird = root.addOrReplaceChild("bird",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition body = bird.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2F, -1.5F, -9F, 4F, 3F, 18F),
                PartPose.offset(0F, -7.6F, 1F));
        body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 21).addBox(0F, -0.5F, -4F, 16F, 1F, 8F),
                PartPose.offset(1.4F, -1.15F, -1.5F));
        body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-16F, -0.5F, -4F, 16F, 1F, 8F),
                PartPose.offset(-1.4F, -1.15F, -1.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
