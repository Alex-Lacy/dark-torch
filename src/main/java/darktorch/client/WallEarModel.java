// Written by tools/sculpt.py from tools/creatures/archive.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Set into the plaster of a corridor, and easy to miss. */
public class WallEarModel extends EntityModel<LivingEntityRenderState> {
    public WallEarModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition ear = body.addOrReplaceChild("ear",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -6F, -1F, 8F, 12F, 1F),
                PartPose.offset(0F, -8F, 8F));
        ear.addOrReplaceChild("rim",
                CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-3F, -8F, -2.5F, 6F, 2F, 3F)
                        .texOffs(18, 0).addBox(2.5F, -7F, -2.4F, 2F, 9F, 3F)
                        .texOffs(42, 0).addBox(-4.6F, -7F, -2F, 2F, 5F, 2F)
                        .texOffs(28, 0).addBox(3.4F, -5F, -2F, 1F, 6F, 2F),
                PartPose.offset(0F, 0F, -0.5F));
        ear.addOrReplaceChild("fold",
                CubeListBuilder.create()
                        .texOffs(34, 0).addBox(0F, -4F, -1.6F, 2F, 6F, 2F)
                        .texOffs(46, 13).addBox(-1.6F, -4.6F, -1.4F, 3F, 1F, 2F)
                        .texOffs(50, 0).addBox(-3.4F, 0F, -1.8F, 2F, 3F, 2F),
                PartPose.offset(0F, -1F, -0.5F));
        ear.addOrReplaceChild("lobe",
                CubeListBuilder.create()
                        .texOffs(18, 13).addBox(-2.6F, -0.4F, -2.2F, 6F, 3F, 2F)
                        .texOffs(34, 13).addBox(-2F, 2.4F, -1.8F, 4F, 2F, 2F),
                PartPose.offset(0F, 3F, -0.4F));
        ear.addOrReplaceChild("hole",
                CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-1F, -1F, -0.3F, 2F, 3F, 1F),
                PartPose.offset(-0.8F, 0.6F, -0.9F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
