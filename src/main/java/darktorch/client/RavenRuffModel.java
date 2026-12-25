// Written by tools/sculpt.py from tools/creatures/upper_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Black feathers at the neck and wrists of a body seven ravens are wearing. */
public class RavenRuffModel extends EntityModel<LivingEntityRenderState> {
    public RavenRuffModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("collar",
                CubeListBuilder.create()
                        .texOffs(52, 9).addBox(-2F, -2F, 5F, 4F, 6F, 2F)
                        .texOffs(28, 18).addBox(3.65685F, -2F, 3.24264F, 4F, 6F, 2F)
                        .texOffs(40, 18).addBox(6F, -2F, -1F, 4F, 6F, 2F)
                        .texOffs(52, 18).addBox(3.65685F, -2F, -5.24264F, 4F, 6F, 2F)
                        .texOffs(0, 27).addBox(-2F, -2F, -7F, 4F, 6F, 2F)
                        .texOffs(12, 27).addBox(-7.65685F, -2F, -5.24264F, 4F, 6F, 2F)
                        .texOffs(24, 27).addBox(-10F, -2F, -1F, 4F, 6F, 2F)
                        .texOffs(36, 27).addBox(-7.65685F, -2F, 3.24264F, 4F, 6F, 2F)
                        .texOffs(0, 0).addBox(-5F, -1F, -3F, 10F, 3F, 6F),
                PartPose.offset(0F, -24F, 0F));
        body.addOrReplaceChild("cuff_left",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3F, -1F, -3F, 6F, 3F, 6F)
                        .texOffs(0, 9).addBox(-3.5F, 1F, -3.5F, 7F, 2F, 7F),
                PartPose.offset(6F, -14F, 0F));
        body.addOrReplaceChild("cuff_right",
                CubeListBuilder.create()
                        .texOffs(28, 9).addBox(-3F, -1F, -3F, 6F, 3F, 6F)
                        .texOffs(0, 18).addBox(-3.5F, 1F, -3.5F, 7F, 2F, 7F),
                PartPose.offset(-6F, -14F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
