package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WritingHandModel extends EntityModel<LivingEntityRenderState> {
    public WritingHandModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hand = root.addOrReplaceChild("hand",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8F, -1.5F, 9F, 8F, 3F),
                PartPose.offsetAndRotation(0F, 18F, 3F, 0.2269F, 0F, -0.1571F));
        PartDefinition heel = hand.addOrReplaceChild("heel",
                CubeListBuilder.create().texOffs(24, 0).addBox(-3F, -0.4F, -1.46F, 6F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition seal = heel.addOrReplaceChild("seal",
                CubeListBuilder.create().texOffs(42, 0).addBox(-2F, 0F, -1F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 1F, 0F, 0F, 0F, 0F));
        PartDefinition index0 = hand.addOrReplaceChild("index0",
                CubeListBuilder.create().texOffs(54, 0).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3.39F, -7.8F, 0F, 0.4014F, 0F, 0.1047F));
        PartDefinition index1 = index0.addOrReplaceChild("index1",
                CubeListBuilder.create().texOffs(62, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -2.87F, 0F, 0.384F, 0F, 0F));
        PartDefinition index2 = index1.addOrReplaceChild("index2",
                CubeListBuilder.create().texOffs(70, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.2967F, 0F, 0F));
        PartDefinition index3 = index2.addOrReplaceChild("index3",
                CubeListBuilder.create().texOffs(78, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.2443F, 0F, 0F));
        PartDefinition middle0 = hand.addOrReplaceChild("middle0",
                CubeListBuilder.create().texOffs(86, 0).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.13F, -7.8F, 0F, -0.21F, 0F, 0.0175F));
        PartDefinition middle1 = middle0.addOrReplaceChild("middle1",
                CubeListBuilder.create().texOffs(94, 0).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0.045F, -2.87F, 0F, 0.5934F, 0F, 0F));
        PartDefinition middle2 = middle1.addOrReplaceChild("middle2",
                CubeListBuilder.create().texOffs(102, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -2.87F, 0F, 0.92F, 0F, 0F));
        PartDefinition middle3 = middle2.addOrReplaceChild("middle3",
                CubeListBuilder.create().texOffs(110, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.75F, 0F, 0F));
        PartDefinition ring0 = hand.addOrReplaceChild("ring0",
                CubeListBuilder.create().texOffs(118, 0).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.13F, -7.8F, 0F, -0.1047F, 0F, -0.0698F));
        PartDefinition ring1 = ring0.addOrReplaceChild("ring1",
                CubeListBuilder.create().texOffs(0, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -2.87F, 0F, 0.5934F, 0F, 0F));
        PartDefinition ring2 = ring1.addOrReplaceChild("ring2",
                CubeListBuilder.create().texOffs(8, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.8378F, 0F, 0F));
        PartDefinition ring3 = ring2.addOrReplaceChild("ring3",
                CubeListBuilder.create().texOffs(16, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.5585F, 0F, 0F));
        PartDefinition little0 = hand.addOrReplaceChild("little0",
                CubeListBuilder.create().texOffs(24, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-3.39F, -7.2F, 0F, -0.192F, 0F, -0.192F));
        PartDefinition little1 = little0.addOrReplaceChild("little1",
                CubeListBuilder.create().texOffs(32, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.6283F, 0F, 0F));
        PartDefinition little2 = little1.addOrReplaceChild("little2",
                CubeListBuilder.create().texOffs(40, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.925F, 0F, 0F));
        PartDefinition little3 = little2.addOrReplaceChild("little3",
                CubeListBuilder.create().texOffs(48, 11).addBox(-1F, -1F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.92F, 0F, 0F));
        PartDefinition thumb0 = hand.addOrReplaceChild("thumb0",
                CubeListBuilder.create().texOffs(56, 11).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(3.55F, -1.6F, -0.54F, 0.3665F, 0F, 0.925F));
        PartDefinition thumb1 = thumb0.addOrReplaceChild("thumb1",
                CubeListBuilder.create().texOffs(64, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -2.87F, 0F, 0.3491F, 0F, -0.2967F));
        PartDefinition thumb2 = thumb1.addOrReplaceChild("thumb2",
                CubeListBuilder.create().texOffs(72, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.4712F, 0F, -0.2967F));
        PartDefinition thumb3 = thumb2.addOrReplaceChild("thumb3",
                CubeListBuilder.create().texOffs(80, 11).addBox(-1F, -1F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(0.045F, -1.87F, 0F, 0.384F, 0F, -0.2967F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
