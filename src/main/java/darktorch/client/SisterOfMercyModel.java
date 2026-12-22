package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SisterOfMercyModel extends EntityModel<LivingEntityRenderState> {
    public SisterOfMercyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -10, -5, 10, 7, 10)
                .texOffs(40, 0).addBox(-4, -3, -4, 8, 3, 8)
                .texOffs(72, 0).addBox(-1, -3, -6, 2, 3, 2)
                .texOffs(80, 0).addBox(-5, -3, -4, 1, 3, 9)
                .texOffs(100, 0).addBox(4, -3, -4, 1, 3, 9)
                .texOffs(40, 18).addBox(-3, 0, -2, 6, 2, 4)
                .texOffs(40, 11).addBox(-4, -3, 4, 8, 3, 1),
                PartPose.offsetAndRotation(0, -0.6F, -0.7F, 0.19F, 0, 0));

        // The veil falls nearly straight from the nape despite the bow.
        head.addOrReplaceChild("veil", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-5, 0, 0, 10, 9, 1)
                .texOffs(22, 18).addBox(-4, 9, 0, 8, 2, 1),
                PartPose.offsetAndRotation(0, 0, 4, -0.13F, 0, 0));

        CubeListBuilder drops = CubeListBuilder.create();
        for (int i = 0; i < 16; i++) {
            float angle = i * 0.39269908F;
            float x = 7.5F * (float) Math.cos(angle);
            float z = 7.5F * (float) Math.sin(angle);
            if (i % 4 == 0) {
                drops.texOffs(120, 0).addBox(x - 0.5F, -1, z - 0.5F, 1, 2, 1);
            } else {
                drops.texOffs(124, 0).addBox(x - 0.5F, -0.5F, z - 0.5F, 1, 1, 1);
            }
        }
        // Counter the bow so the near and far arcs separate at player eye level.
        PartDefinition ring = head.addOrReplaceChild("ring_mount", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0, -14.3F, -0.85F, -0.35F, 0, 0));
        ring.addOrReplaceChild("halo", drops, PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(60, 18).addBox(-6, 0, -4, 2, 4, 1)
                .texOffs(66, 18).addBox(4, 0, -4, 2, 4, 1)
                .texOffs(0, 30).addBox(-4, 0, -3, 8, 13, 6), PartPose.ZERO);
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(28, 30).addBox(-5, 0, -4, 10, 9, 8), PartPose.offset(0, 13, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(64, 30).addBox(-2, 0, -3, 4, 2, 5), PartPose.offset(-2, 22, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(64, 30).addBox(-2, 0, -3, 4, 2, 5), PartPose.offset(2, 22, 0));

        PartDefinition right = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 78).addBox(-2, 0, -3, 4, 12, 5)
                .texOffs(18, 50).addBox(-2, 7, -7, 4, 6, 4)
                .texOffs(34, 50).addBox(0, 8, -10, 3, 3, 3),
                PartPose.offset(-6, 0, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(46, 78).addBox(-2, 0, -3, 4, 12, 5)
                .texOffs(64, 50).addBox(-2, 8, -7, 4, 5, 4)
                .texOffs(80, 50).addBox(-3, 10, -10, 3, 3, 3),
                PartPose.offset(6, 0, 0));

        // Pivot at the grip. The other palm steadies the bowl.
        right.addOrReplaceChild("ewer", CubeListBuilder.create()
                .texOffs(0, 66).addBox(2, 0, -2.5F, 6, 5, 5)
                .texOffs(22, 66).addBox(3, -1, -2, 4, 1, 4)
                .texOffs(38, 66).addBox(3.5F, -4, -1.5F, 3, 3, 3)
                .texOffs(50, 66).addBox(3, -5, -2, 4, 1, 4)
                .texOffs(66, 66).addBox(3, 5, -2, 4, 1, 4)
                .texOffs(82, 66).addBox(-0.5F, -3, -0.5F, 4, 1, 1)
                .texOffs(92, 66).addBox(-0.5F, -2, -0.5F, 1, 2, 1)
                .texOffs(96, 66).addBox(0, 3, -0.5F, 2, 1, 1)
                .texOffs(102, 66).addBox(8, -2, -1, 2, 4, 2)
                .texOffs(110, 66).addBox(9, -4, -1, 2, 2, 2)
                .texOffs(118, 66).addBox(10, -5, -1, 3, 1, 2),
                PartPose.offset(1, 8, -8.5F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
