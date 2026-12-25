// Written by tools/sculpt.py from tools/creatures/horn_gate_and_kine.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The one door of a granary bin. Its leaf slides up to open it, and dew seals it. */
public class BinDoorModel extends EntityModel<LivingEntityRenderState> {
    public BinDoorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8F, -13F, -1.5F, 2F, 13F, 3F)
                        .texOffs(10, 0).addBox(6F, -13F, -1.5F, 2F, 13F, 3F)
                        .texOffs(0, 29).addBox(-9F, -15F, -2F, 18F, 2F, 4F)
                        .texOffs(0, 35).addBox(-8F, -1F, -2F, 16F, 1F, 4F),
                PartPose.offset(0F, 24F, 0F));
        body.addOrReplaceChild("leaf",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-6F, -12F, -0.5F, 12F, 12F, 1F)
                        .texOffs(26, 16).addBox(-6F, -10F, -0.9F, 12F, 1F, 1F)
                        .texOffs(0, 40).addBox(-6F, -4F, -0.9F, 12F, 1F, 1F)
                        .texOffs(46, 0).addBox(-1F, -7F, -1.4F, 2F, 2F, 1F),
                PartPose.offset(0F, -1F, 0F));
        body.addOrReplaceChild("dew",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-6F, -12F, 0F, 12F, 12F, 1F),
                PartPose.offset(0F, -1F, -1.2F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
