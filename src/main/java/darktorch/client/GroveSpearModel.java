package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * The grove's spear: ash, two blocks long, with a leaf-shaped head and a strip of gold wound round it. Its foot is at
 * y = 24 and it points straight up; it's held at the middle, y = 8. Painted by tools/draw_king_of_the_wood.py.
 */
public class GroveSpearModel extends EntityModel<EntityRenderState> {
    public GroveSpearModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition spear = mesh.getRoot().addOrReplaceChild("spear", CubeListBuilder.create()
                // The shaft in two lengths, not quite in line, for it was a branch.
                .texOffs(0, 0).addBox(-0.5F, -13, -0.5F, 1, 12, 1)
                .texOffs(4, 0).addBox(-0.4F, -24, -0.6F, 1, 11, 1)
                // The spike at the foot that it stands on, the leather to hold it by, and the socket.
                .texOffs(8, 0).addBox(-0.5F, -1, -0.5F, 1, 1, 1).texOffs(8, 3).addBox(-1, -3, -1, 2, 2, 2)
                .texOffs(16, 0).addBox(-1, -18, -1, 2, 5, 2)
                .texOffs(24, 0).addBox(-1, -25, -1, 2, 3, 2), PartPose.offset(0, 24, 0));
        // A flat head like a bay leaf, with a rib down it.
        spear.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.5F, -9, 0, 5, 9, 0)
                .texOffs(12, 16).addBox(-0.5F, -7, -0.5F, 1, 7, 1), PartPose.offset(0, -23, 0));
        spear.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(18, 16).addBox(0, 0, 0, 3, 7, 0), PartPose.offsetAndRotation(0.8F, -21.6F, 0.4F, 0.1F, 0.5F, -0.25F));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
