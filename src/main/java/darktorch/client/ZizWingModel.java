package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ZizWingModel extends EntityModel<LivingEntityRenderState> {
    public ZizWingModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("pinion", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-1.5F, 0, -0.5F, 3, 11, 1), PartPose.offsetAndRotation(0, 8, 2, 0, 0.28F, 0).withScale(0F));
        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.offset(0, 8.3F, 0));

        // Each spoke carries the whole bend of the wing. The short coverts straddle the seams.
        for (int i = 0; i < 14; i++) {
            int parity = i % 2;
            int u = 24 * (i % 4);
            PartDefinition spoke = crown.addOrReplaceChild("rib" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0, 0, 0, 0, (i - 6.5F) * 0.448799F, 0));
            feather(spoke, "mantle" + i, u, 0, 5, 9, -0.3F, -0.6F, 1.39F + parity * 0.035F);
            feather(spoke, "bend" + i, u, 16, 7, 9, 0.4F, 6.55F, 0.87F + parity * 0.04F);
            feather(spoke, "flight" + i, u, 32, 9, 12, 3.96F, 12.16F, 0.053F + parity * 0.016F);
            PartDefinition seam = spoke.addOrReplaceChild("seam" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0, 0, 0, 0, 0.2244F, 0));
            feather(seam, "covert" + i, u, 48, 7, 8, 3.85F, 11.95F, 0.216F + parity * 0.028F);
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void feather(PartDefinition parent, String name, int u, int v, int w, int h,
                                float y, float z, float pitch) {
        PartDefinition hinge = parent.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offsetAndRotation(0, y, z, pitch, 0, 0));
        // Turn one edge under its neighbour like a shutter.
        hinge.addOrReplaceChild(name + "_vane", CubeListBuilder.create()
                .texOffs(u, v).addBox(-w * 0.5F, 0, -1, w, h, 2),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0.19F, 0));
    }
}
