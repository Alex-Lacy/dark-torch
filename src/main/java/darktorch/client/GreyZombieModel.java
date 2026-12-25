package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreyZombieModel extends EntityModel<LivingEntityRenderState> {
    public GreyZombieModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(72, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(88, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        head.addOrReplaceChild("cast",
                CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 5.0F),
                PartPose.offset(3.0F, -8.3F, -2.0F));
        head.addOrReplaceChild("runoff",
                CubeListBuilder.create().texOffs(14, 16).addBox(-0.5F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.45F, -4.4F, -1.0F, 0.0F, 0.0F, -0.17F));
        head.addOrReplaceChild("bead",
                CubeListBuilder.create().texOffs(18, 16).addBox(-0.5F, -0.1F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(4.48F, -4.4F, 1.5F));
        left_arm.addOrReplaceChild("shoulder",
                CubeListBuilder.create().texOffs(22, 16).addBox(0.0F, 0.0F, -1.5F, 2.0F, 4.0F, 3.0F),
                PartPose.offset(2.0F, -1.0F, 0.0F));
        left_arm.addOrReplaceChild("peel",
                CubeListBuilder.create().texOffs(32, 16).addBox(-0.5F, -0.3F, -1.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(3.7F, 3.0F, 0.0F, 0.0F, 0.0F, -0.23F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
