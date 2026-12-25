package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreySpiderModel extends EntityModel<LivingEntityRenderState> {
    public GreySpiderModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 15.0F, -3.0F));
        root.addOrReplaceChild("body0",
                CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        root.addOrReplaceChild("body1",
                CubeListBuilder.create().texOffs(56, 0).addBox(-5.0F, -4.0F, -6.0F, 10.0F, 8.0F, 12.0F),
                PartPose.offset(0.0F, 15.0F, 9.0F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 20).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, 2.0F, 0.0F, 0.78539816F, -0.78539816F));
        root.addOrReplaceChild("right_middle_hind_leg",
                CubeListBuilder.create().texOffs(36, 20).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, 1.0F, 0.0F, 0.39269908F, -0.58119464F));
        root.addOrReplaceChild("right_middle_front_leg",
                CubeListBuilder.create().texOffs(72, 20).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, -0.39269908F, -0.58119464F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 24).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, 0.0F, -0.78539816F, -0.78539816F));
        PartDefinition right_mandible = head.addOrReplaceChild("right_mandible",
                CubeListBuilder.create().texOffs(36, 24).addBox(-1.0F, -0.5F, -2.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-2.9F, -1.0F, -7.8F, 0.0F, 0.0F, 0.12F));
        right_mandible.addOrReplaceChild("right_fang",
                CubeListBuilder.create().texOffs(44, 24).addBox(0.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.1F, -1.0F, 0.0F, 0.0F, 0.35F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(50, 24).addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 15.0F, 2.0F, 0.0F, -0.78539816F, 0.78539816F));
        root.addOrReplaceChild("left_middle_hind_leg",
                CubeListBuilder.create().texOffs(86, 24).addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 15.0F, 1.0F, 0.0F, -0.39269908F, 0.58119464F));
        root.addOrReplaceChild("left_middle_front_leg",
                CubeListBuilder.create().texOffs(0, 31).addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, 0.39269908F, 0.58119464F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(36, 31).addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 15.0F, -1.0F, 0.0F, 0.78539816F, 0.78539816F));
        PartDefinition left_mandible = head.addOrReplaceChild("left_mandible",
                CubeListBuilder.create().texOffs(72, 31).addBox(-1.0F, -0.5F, -2.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(2.9F, -1.0F, -7.8F, 0.0F, 0.0F, -0.12F));
        left_mandible.addOrReplaceChild("left_fang",
                CubeListBuilder.create().texOffs(80, 31).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.1F, -1.0F, 0.0F, 0.0F, -0.35F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
