package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WallEarModel extends EntityModel<LivingEntityRenderState> {
    public WallEarModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ear = root.addOrReplaceChild("ear",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -5F, -1F, 8F, 10F, 1F),
                PartPose.offsetAndRotation(0F, 15F, 8F, 0F, 0F, 0F));
        PartDefinition bowl = ear.addOrReplaceChild("bowl",
                CubeListBuilder.create().texOffs(18, 0).addBox(-3F, -1.5F, 0F, 6F, 3F, 1F),
                PartPose.offsetAndRotation(0.6F, -4.9F, -1.1F, 0F, 0F, 0.1047F));
        PartDefinition base = ear.addOrReplaceChild("base",
                CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -1.5F, 0F, 5F, 3F, 1F),
                PartPose.offsetAndRotation(-0.6F, 4.6F, -1.13F, 0F, 0F, 0.2793F));
        PartDefinition crown = ear.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(44, 0).addBox(-3F, -1F, 0F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(0.65F, -6.25F, -3.6F, 0F, 0F, 0.0873F));
        PartDefinition hook = ear.addOrReplaceChild("hook",
                CubeListBuilder.create().texOffs(62, 0).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(-2.74F, -5.12F, -3.32F, 0F, 0F, 0.7156F));
        PartDefinition rim = ear.addOrReplaceChild("rim",
                CubeListBuilder.create().texOffs(72, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(4F, -4.46F, -3.78F, 0F, 0F, -0.5585F));
        PartDefinition helix = ear.addOrReplaceChild("helix",
                CubeListBuilder.create().texOffs(82, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(4.48F, -0.78F, -3.7F, 0F, 0F, 0.2618F));
        PartDefinition sweep = ear.addOrReplaceChild("sweep",
                CubeListBuilder.create().texOffs(92, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 3F),
                PartPose.offsetAndRotation(2.83F, 3.07F, -3.57F, 0F, 0F, 0.5934F));
        PartDefinition lobe = ear.addOrReplaceChild("lobe",
                CubeListBuilder.create().texOffs(102, 0).addBox(-2F, -2F, 0F, 4F, 4F, 3F),
                PartPose.offsetAndRotation(-0.49F, 5.53F, -3.42F, 0F, 0F, 0.384F));
        PartDefinition fold = ear.addOrReplaceChild("fold",
                CubeListBuilder.create().texOffs(116, 0).addBox(-1F, -2.5F, 0F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.62F, -1.25F, -2.89F, 0F, 0F, 0.2793F));
        PartDefinition fork = ear.addOrReplaceChild("fork",
                CubeListBuilder.create().texOffs(0, 11).addBox(-1F, -1.5F, 0F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.22F, -3.58F, -2.78F, 0F, 0F, -0.7156F));
        PartDefinition spur = ear.addOrReplaceChild("spur",
                CubeListBuilder.create().texOffs(8, 11).addBox(-0.5F, -1.5F, 0F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(2.47F, -3.63F, -2.69F, 0F, 0F, 0.3665F));
        PartDefinition bridge = ear.addOrReplaceChild("bridge",
                CubeListBuilder.create().texOffs(14, 11).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(0.1F, 2.85F, -3.16F, 0F, 0F, 0.733F));
        PartDefinition tragus = ear.addOrReplaceChild("tragus",
                CubeListBuilder.create().texOffs(24, 11).addBox(-1F, -2F, 0F, 2F, 4F, 3F),
                PartPose.offsetAndRotation(-3.34F, 1.12F, -3.68F, 0F, 0F, -0.2443F));
        PartDefinition canal = ear.addOrReplaceChild("canal",
                CubeListBuilder.create().texOffs(34, 11).addBox(-1.5F, -2F, 0F, 3F, 4F, 1F),
                PartPose.offsetAndRotation(-1.16F, 0.21F, -1.28F, 0F, 0F, 0.1571F));
        PartDefinition reed = ear.addOrReplaceChild("reed",
                CubeListBuilder.create().texOffs(42, 11).addBox(-0.5F, -1F, 0F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.16F, 0.21F, -1.53F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
