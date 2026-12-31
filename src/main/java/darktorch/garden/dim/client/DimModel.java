package darktorch.garden.dim.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Built at twice the size (32 units to a block), with the ground at y = 0. */
final class DimModel extends EntityModel<DimRenderer.State> {
    private final ModelPart left, right, tuft;

    DimModel(ModelPart root) {
        super(root);
        left = root.getChild("left_ear");
        right = root.getChild("right_ear");
        tuft = root.getChild("tuft");
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -20, -8, 16, 20, 16)
                .texOffs(0, 40).addBox(-10, -17, -7, 20, 16, 14)
                .texOffs(68, 0).addBox(-7, -18, -9.5f, 14, 17, 19), PartPose.ZERO);
        root.addOrReplaceChild("face", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-6, -9.5f, -9.6f, 12, 8, 0)
                .texOffs(26, 74).addBox(-6.5f, -16.5f, -9.6f, 5, 5, 0)
                .texOffs(38, 74).addBox(1.5f, -16.5f, -9.6f, 5, 5, 0), PartPose.ZERO);
        root.addOrReplaceChild("tuft", CubeListBuilder.create()
                .texOffs(52, 74).addBox(-2.5f, -4, -2.5f, 5, 5, 5)
                .texOffs(74, 74).addBox(-1.5f, -7, -1.5f, 3, 3, 3), PartPose.offset(0, -20, -1));
        root.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(90, 74).addBox(0, -2, -1.5f, 14, 4, 3), PartPose.offset(6, -17, 0));
        root.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(90, 74).mirror().addBox(-14, -2, -1.5f, 14, 4, 3), PartPose.offset(-6, -17, 0));
        return LayerDefinition.create(mesh, 160, 96);
    }

    @Override
    public void setupAnim(DimRenderer.State s) {
        super.setupAnim(s);
        left.visible = right.visible = s.shape == 2;
        float flap = (float) Math.sin(s.ageInTicks * 0.13) * 0.1f;
        left.zRot = -0.35f + flap;
        right.zRot = 0.35f - flap;
        tuft.zRot = (float) Math.sin(s.ageInTicks * 0.17) * 0.18f;
    }
}
