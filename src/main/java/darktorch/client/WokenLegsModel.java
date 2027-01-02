package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WokenLegsModel extends EntityModel<LivingEntityRenderState> {
    public WokenLegsModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // The load pivot is at the centre of the block's underside.
        root.addOrReplaceChild("load", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4, -6, -10, 8, 7, 2)
                .texOffs(24, 36).addBox(-3, -7, -9.75F, 6, 1, 1),
                PartPose.offset(0, 18, 0));
        leg(root, "front_left", 5, -5, 0);
        leg(root, "front_right", -5, -5, 9);
        leg(root, "back_left", 5, 5, 18);
        leg(root, "back_right", -5, 5, 27);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void leg(PartDefinition root, String name, int x, int z, int v) {
        // Squash from the sole so weight changes leave the foot planted.
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, v).addBox(-2, -7, -2, 4, 5, 4)
                .texOffs(18, v).addBox(-2.5F, -2, -4, 5, 2, 6)
                .texOffs(42, v).addBox(-1.5F, -4, -3, 3, 2, 1),
                PartPose.offset(x, 24, z));
    }
}
