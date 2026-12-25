package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MaidenModel extends EntityModel<LivingEntityRenderState> {
    public MaidenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        wall(root, "left_wall", "left_teeth", 5, 0);
        wall(root, "right_wall", "right_teeth", -5, 3.1415927F);
        return LayerDefinition.create(mesh, 128, 256);
    }

    // Pivot at the biting face. The half turn also offsets the opposing rows.
    private static void wall(PartDefinition root, String side, String teeth, float x, float yaw) {
        CubeListBuilder plate = CubeListBuilder.create()
            .texOffs(0, 0).addBox(0, -46, -24, 5, 46, 48)
            .texOffs(0, 94).addBox(5, -43, -24, 2, 6, 18)
            .texOffs(0, 94).addBox(5, -9, -24, 2, 6, 18)
            .texOffs(0, 94).addBox(5, -43, 6, 2, 6, 18)
            .texOffs(0, 94).addBox(5, -9, 6, 2, 6, 18)
            .texOffs(0, 148).addBox(5, -48, -6, 2, 45, 12)
            .texOffs(30, 148).addBox(7, -36, -2, 1, 25, 4)
            .texOffs(44, 148).addBox(7, -34, -9, 1, 3, 7)
            .texOffs(44, 148).addBox(7, -34, 2, 1, 3, 7);
        for (int z = -21; z <= 18; z += 39) {
            plate.texOffs(74, 148).addBox(7, -42, z, 1, 4, 3);
            plate.texOffs(74, 148).addBox(7, -8, z, 1, 4, 3);
        }
        PartDefinition wall = root.addOrReplaceChild(side, plate, PartPose.offsetAndRotation(x, 24, 0, 0, yaw, 0));
        CubeListBuilder rack = CubeListBuilder.create();
        for (int y = -39; y <= -7; y += 16) {
            for (int z = -20; z <= 12; z += 16) {
                rack.texOffs(84, 148).addBox(-2, y - 3, z - 3, 2, 6, 6)
                    .texOffs(84, 161).addBox(-6, y - 2, z - 2, 4, 4, 4)
                    .texOffs(84, 170).addBox(-9, y - 1, z - 1, 3, 2, 2);
            }
        }
        wall.addOrReplaceChild(teeth, rack, PartPose.offset(0.02F, 0, 0));
    }
}
