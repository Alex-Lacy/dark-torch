package darktorch.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The Lesser Proxy of the Distant One: a player's own body in a player's own layout, in bright matter, with room round it for a crust, which it has none of now. */
public final class DistantProxyModel {
    private DistantProxyModel() {}

    /** The crust stands off the body by this much, so light gets out at its edges. */
    private static final CubeDeformation CRUST = new CubeDeformation(0.3f), HAIR = new CubeDeformation(0.5f);

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO)
                .addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, HAIR), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4).texOffs(16, 32).addBox(-4, 0, -2, 8, 12, 4, CRUST), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", limb(40, 16, 40, 32, -3, -2), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", limb(32, 48, 48, 48, -1, -2), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", limb(0, 16, 0, 32, -2, 0), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", limb(16, 48, 0, 48, -2, 0), PartPose.offset(1.9f, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder limb(int u, int v, int crustU, int crustV, float x, float y) {
        return CubeListBuilder.create().texOffs(u, v).addBox(x, y, -2, 4, 12, 4).texOffs(crustU, crustV).addBox(x, y, -2, 4, 12, 4, CRUST);
    }
}
