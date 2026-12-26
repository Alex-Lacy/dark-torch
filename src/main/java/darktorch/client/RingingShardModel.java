package darktorch.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * A piece of a great halo, hung as a chime in what's left of the rest of it. {@code frame} stands still; {@code chime} hangs from the beam by its cords
 * and is free to swing (xRot, to and fro through the frame) or to tremble (yRot). Drawn by tools/draw_ringing_shard.py. A block and a half across, five high.
 */
public final class RingingShardModel {
    private RingingShardModel() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition frame = mesh.getRoot().addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12, -3, -6, 24, 3, 12)
                .texOffs(0, 16).addBox(-9, -6, -4, 18, 3, 8)
                .texOffs(54, 16).addBox(-9, -57, -1.5f, 18, 3, 3)
                .texOffs(0, 28).addBox(9, -58, -2, 3, 55, 4)
                .texOffs(16, 28).addBox(-12, -58, -2, 3, 55, 4), PartPose.offset(0, 24, 0));
        // The frame goes on up and in as the halo did, and breaks off: soon on one side, and on the other not until it's nearly over the middle.
        PartDefinition left = frame.addOrReplaceChild("horn_left", CubeListBuilder.create().texOffs(32, 28).addBox(-1.5f, -16, -2, 3, 16, 4), PartPose.offsetAndRotation(10.5f, -57.2f, 0, 0, 0, -0.27f));
        left.addOrReplaceChild("point_left", CubeListBuilder.create().texOffs(64, 28).addBox(-1, -9, -1.5f, 2, 9, 3), PartPose.offsetAndRotation(0, -15.4f, 0, 0, 0, -0.42f));
        frame.addOrReplaceChild("horn_right", CubeListBuilder.create().texOffs(48, 28).addBox(-1.5f, -7, -2, 3, 7, 4).texOffs(76, 28).addBox(-1.5f, -11, -2, 1, 4, 3), PartPose.offsetAndRotation(-10.5f, -57.2f, 0, 0, 0, 0.27f));
        mesh.getRoot().addOrReplaceChild("chime", CubeListBuilder.create()
                .texOffs(90, 28).addBox(-3, 0.5f, -0.5f, 1, 7, 1)
                .texOffs(90, 28).addBox(2, 0.5f, -0.5f, 1, 7, 1)
                .texOffs(74, 0).addBox(-5, 7.5f, -2.5f, 10, 4, 5)
                .texOffs(32, 50).addBox(-5, 11.5f, -2, 12, 14, 4)
                .texOffs(66, 50).addBox(-6, 25.5f, -2, 12, 14, 4)
                .texOffs(32, 70).addBox(-7, 39.5f, -2, 10, 6, 4)
                .texOffs(62, 70).addBox(-7, 45.5f, -1.5f, 6, 3, 3), PartPose.offset(0, 24 - 55.5f, 0));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
