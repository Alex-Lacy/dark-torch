package darktorch.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** One head of the Hydra: five parts of neck, each on the end of the last, and a head with a jaw. */
public final class HydraHeadModel {
    private HydraHeadModel() {}

    /** How long each part of the neck is. */
    public static final float PART = 12.8f;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition on = mesh.getRoot();
        for (int k = 0; k < 5; k++) {
            float r = 5 - k * 0.45f;
            CubeListBuilder c = CubeListBuilder.create().texOffs(0, 0).addBox(-r, -PART - 1, -r, 2 * r, PART + 2, 2 * r);
            float y = -4 - k % 2 * 3;
            c.texOffs(40, 0).addBox(-0.5f, y, r, 1, 2, 4).texOffs(40, 0).addBox(-0.5f, y - 5, -r - 2.5f, 1, 2, 3).texOffs(40, 8).addBox(r, y - 3, -1, 4, 2, 1).texOffs(40, 8).addBox(-r - 4, y - 1, 0, 4, 2, 1);
            on = on.addOrReplaceChild("neck_" + k, c, PartPose.offset(0, k == 0 ? 0 : -PART, 0));
        }
        PartDefinition head = on.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-5, -5, -6, 10, 7, 10).texOffs(0, 46).addBox(-3.5f, -3, -14, 7, 5, 8)
                .texOffs(56, 0).addBox(-3, 2, -13.5f, 1, 3, 1).texOffs(56, 0).addBox(2, 2, -13.5f, 1, 3, 1).texOffs(56, 0).addBox(-3, 2, -9, 1, 2, 1).texOffs(56, 0).addBox(2, 2, -9, 1, 2, 1)
                .texOffs(40, 0).addBox(-4.5f, -9, 0, 1, 4, 4).texOffs(40, 0).addBox(3.5f, -9, 0, 1, 4, 4).texOffs(40, 0).addBox(-0.5f, -8, -3, 1, 3, 4), PartPose.offset(0, -PART, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(30, 46).addBox(-3, 0, -13, 6, 2.5f, 14).texOffs(56, 0).addBox(-2.6f, -2, -12, 1, 2, 1).texOffs(56, 0).addBox(1.6f, -2, -12, 1, 2, 1), PartPose.offset(0, 2, 0));
        return LayerDefinition.create(mesh, 80, 64);
    }
}
