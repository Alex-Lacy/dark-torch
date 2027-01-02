// Written by tools/sculpt.py from tools/creatures/tree_serpent.py. Change that, not this.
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

/** The serpent at the foot of a tree of knowledge. */
public class TreeSerpentModel extends EntityModel<LivingEntityRenderState> {
    public TreeSerpentModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("coil_0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 0F));
        root.addOrReplaceChild("coil_1",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 4F));
        root.addOrReplaceChild("coil_2",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 8F));
        root.addOrReplaceChild("coil_3",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 12F));
        root.addOrReplaceChild("coil_4",
                CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 16F));
        root.addOrReplaceChild("coil_5",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 20F));
        root.addOrReplaceChild("coil_6",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 24F));
        root.addOrReplaceChild("coil_7",
                CubeListBuilder.create()
                        .texOffs(0, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 28F));
        root.addOrReplaceChild("coil_8",
                CubeListBuilder.create()
                        .texOffs(18, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 32F));
        root.addOrReplaceChild("coil_9",
                CubeListBuilder.create()
                        .texOffs(36, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 36F));
        root.addOrReplaceChild("coil_10",
                CubeListBuilder.create()
                        .texOffs(54, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 40F));
        root.addOrReplaceChild("coil_11",
                CubeListBuilder.create()
                        .texOffs(72, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 44F));
        root.addOrReplaceChild("coil_12",
                CubeListBuilder.create()
                        .texOffs(90, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 48F));
        root.addOrReplaceChild("coil_13",
                CubeListBuilder.create()
                        .texOffs(108, 8).addBox(-2F, -1.5F, -2.5F, 4F, 3F, 5F),
                PartPose.offset(0F, 22F, 52F));
        root.addOrReplaceChild("coil_14",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 56F));
        root.addOrReplaceChild("coil_15",
                CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 60F));
        root.addOrReplaceChild("coil_16",
                CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 64F));
        root.addOrReplaceChild("coil_17",
                CubeListBuilder.create()
                        .texOffs(48, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 68F));
        root.addOrReplaceChild("coil_18",
                CubeListBuilder.create()
                        .texOffs(64, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 72F));
        root.addOrReplaceChild("coil_19",
                CubeListBuilder.create()
                        .texOffs(80, 16).addBox(-1.5F, -1.5F, -2.5F, 3F, 3F, 5F),
                PartPose.offset(0F, 22F, 76F));
        root.addOrReplaceChild("coil_20",
                CubeListBuilder.create()
                        .texOffs(96, 16).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 22F, 80F));
        root.addOrReplaceChild("coil_21",
                CubeListBuilder.create()
                        .texOffs(110, 16).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 22F, 84F));
        root.addOrReplaceChild("coil_22",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 22F, 88F));
        root.addOrReplaceChild("coil_23",
                CubeListBuilder.create()
                        .texOffs(14, 24).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F),
                PartPose.offset(0F, 22F, 92F));
        root.addOrReplaceChild("coil_24",
                CubeListBuilder.create()
                        .texOffs(48, 24).addBox(-0.5F, -0.5F, -2.5F, 1F, 1F, 5F),
                PartPose.offset(0F, 22F, 96F));
        root.addOrReplaceChild("coil_25",
                CubeListBuilder.create()
                        .texOffs(60, 24).addBox(-0.5F, -0.5F, -2.5F, 1F, 1F, 5F),
                PartPose.offset(0F, 22F, 100F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-3F, -1.59F, -3.58F, 6F, 1.8F, 5F, new CubeDeformation(0.28F, 0.19F, 0.42F))
                        .texOffs(22, 32).addBox(-2F, -1.37F, -7F, 4F, 1.6F, 3F, new CubeDeformation(-0.08F, 0.17F, 0F))
                        .texOffs(36, 32).addBox(-3F, 0.4F, -3.58F, 6F, 0.3F, 5F, new CubeDeformation(0.28F, 0F, 0.42F))
                        .texOffs(58, 32).addBox(-2F, 0.4F, -7F, 4F, 0.3F, 3F, new CubeDeformation(-0.08F, 0F, 0F))
                        .texOffs(72, 32).addBox(-3F, 0.7F, -3.58F, 6F, 0.7F, 5F, new CubeDeformation(0.28F, 0F, 0.42F))
                        .texOffs(94, 32).addBox(-2F, 0.7F, -7F, 4F, 0.7F, 3F, new CubeDeformation(-0.08F, 0F, 0F)),
                PartPose.offset(0F, 22F, -4F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(116, 24).addBox(-0.5F, 0F, -4F, 1F, 0F, 4F),
                PartPose.offset(0F, 0.5F, -6.5F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
