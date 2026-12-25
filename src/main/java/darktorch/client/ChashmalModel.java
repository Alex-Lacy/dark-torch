package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ChashmalModel extends EntityModel<LivingEntityRenderState> {
    public ChashmalModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition knot = mesh.getRoot().addOrReplaceChild("knot", CubeListBuilder.create(),
                PartPose.offset(0, 10, 0));
        knot.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -2, -2.5F, 5, 4, 5)
                .texOffs(0, 10).addBox(-2, -3, -2, 4, 1, 4)
                .texOffs(0, 16).addBox(-1, -4, -1, 2, 1, 2)
                .texOffs(16, 10).addBox(-2, 2, -2, 4, 1, 4)
                .texOffs(10, 16).addBox(-1, 3, -1, 2, 2, 2),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0.61F, 0));

        // Four broken lines from right to left, two on each side of the crystal.
        float[] rise = {0, 5, 8, 5};
        float[] tilt = {48, 34, -34, -48};
        for (int row = 0; row < 4; row++) {
            int side = row % 2 == 0 ? -1 : 1;
            int depth = row < 2 ? -1 : 1;
            for (int i = 0; i < 4; i++) {
                stroke(knot, "arc" + (row * 4 + i), -9 + i * 4.5F, side * rise[i],
                        depth * 4, side * tilt[i], row < 2 ? 0 : 1);
            }
            stroke(knot, "fork" + row, depth * 4.5F, side * 5, depth * 4,
                    (depth < 0 ? 180 : 0) + side * depth * 55, 2);
        }
        stroke(knot, "flash", -3, -4, 6, -12, 0);
        return LayerDefinition.create(mesh, 32, 32);
    }

    // A six-unit chord with two sharp bends. Roll the whole stroke to reverse its kinks.
    private static void stroke(PartDefinition parent, String name, float x, float y, float z,
                               float angle, int palette) {
        PartDefinition path = parent.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offsetAndRotation(x, y, z, 0, 0, angle * 0.017453292F));
        segment(path, name + "Root", 0, 0, 0.463648F, 2, 0.25F, palette);
        segment(path, name + "Bend", 2, 1, -1.107149F, 2, 0.22F, palette);
        segment(path, name + "Tip", 3, -1, 0.321751F, 3, 0.18F, palette);
    }

    private static void segment(PartDefinition parent, String name, float x, float y, float angle,
                                int length, float extra, int palette) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 22 + 3 * palette)
                .addBox(-0.1F, -0.5F, -0.5F, length, 1, 1, new CubeDeformation(extra, -0.13F, -0.13F)),
                PartPose.offsetAndRotation(x, y, 0, 0, 0, angle));
    }
}
