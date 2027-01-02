package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AshRamModel extends EntityModel<LivingEntityRenderState> {
    public AshRamModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 9.0F, 16.0F)
                .texOffs(48, 0).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 7.0F)
                .texOffs(82, 0).addBox(-4.5F, -4.4F, 3.8F, 9.0F, 9.0F, 6.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 9.0F, -0.41888F, 0.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-3.5F, -6.0F, -5.0F, 7.0F, 9.0F, 6.0F)
                .texOffs(26, 25).addBox(-2.5F, -2.7F, -6.0F, 5.0F, 8.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -6.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(42, 25).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(66, 25).addBox(-2.0F, 0.0F, -8.0F, 4.0F, 4.0F, 5.0F)
                .texOffs(84, 25).addBox(-1.0F, -3.3F, -5.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, -5.0F, -5.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(92, 25).addBox(-1.5F, 0.0F, -4.7F, 3.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, 3.0F, -3.0F));
        PartDefinition leftEar = head.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(108, 25).addBox(0.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, 1.0F, 0.0F, -0.55851F, 0.20944F));
        PartDefinition leftHorn0 = head.addOrReplaceChild("leftHorn0", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.15F, -1.25F, -0.39F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(3.8F, -2.0F, -2.0F, 0.62832F, 0.0F, 0.0F));
        PartDefinition leftHorn1 = head.addOrReplaceChild("leftHorn1", CubeListBuilder.create()
                .texOffs(14, 40).addBox(-0.95F, -2.25F, -0.55F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(4.3F, -4.0F, 0.14F, 0.0F, 0.0F, 0.0F));
        PartDefinition leftHorn2 = head.addOrReplaceChild("leftHorn2", CubeListBuilder.create()
                .texOffs(28, 40).addBox(-0.95F, -3.05F, -1.48F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(4.65F, -3.7F, 2.5F, -0.76794F, 0.0F, 0.0F));
        PartDefinition leftHorn3 = head.addOrReplaceChild("leftHorn3", CubeListBuilder.create()
                .texOffs(42, 40).addBox(-0.95F, -3.02F, -2.59F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(5.13F, -1.5F, 4.0F, -1.46608F, 0.0F, 0.0F));
        PartDefinition leftHorn4 = head.addOrReplaceChild("leftHorn4", CubeListBuilder.create()
                .texOffs(56, 40).addBox(-0.45F, -1.73F, -3.46F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(5.35F, 1.0F, 3.7F, -2.19911F, 0.0F, 0.0F));
        PartDefinition leftHorn5 = head.addOrReplaceChild("leftHorn5", CubeListBuilder.create()
                .texOffs(68, 40).addBox(-0.45F, -0.33F, -3.49F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(5.6F, 2.5F, 1.5F, -3.08923F, 0.0F, 0.0F));
        PartDefinition leftHorn6 = head.addOrReplaceChild("leftHorn6", CubeListBuilder.create()
                .texOffs(80, 40).addBox(0.05F, 1.12F, -1.72F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(5.72F, 1.8F, -0.6F, -4.10152F, 0.0F, 0.0F));
        PartDefinition leftHorn7 = head.addOrReplaceChild("leftHorn7", CubeListBuilder.create()
                .texOffs(88, 40).addBox(0.05F, 0.23F, 0.46F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(5.83F, 0.45F, -0.5F, -5.34071F, 0.0F, 0.0F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(94, 40).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 4.0F),
                PartPose.offset(2.9F, 2.0F, -5.0F));
        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin", CubeListBuilder.create()
                .texOffs(108, 40).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(116, 40).addBox(-1.5F, 4.0F, -1.82F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 5.0F, 0.3F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 4.0F),
                PartPose.offset(2.9F, 2.0F, 6.0F));
        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin", CubeListBuilder.create()
                .texOffs(14, 50).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(22, 50).addBox(-1.5F, 4.0F, -1.82F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 5.0F, -0.3F));
        PartDefinition rightEar = head.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(34, 50).addBox(-4.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 1.0F, 0.0F, 0.55851F, -0.20944F));
        PartDefinition rightHorn0 = head.addOrReplaceChild("rightHorn0", CubeListBuilder.create()
                .texOffs(44, 50).addBox(-1.85F, -1.25F, -0.39F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-3.8F, -2.0F, -2.0F, 0.62832F, 0.0F, 0.0F));
        PartDefinition rightHorn1 = head.addOrReplaceChild("rightHorn1", CubeListBuilder.create()
                .texOffs(58, 50).addBox(-2.05F, -2.25F, -0.55F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-4.3F, -4.0F, 0.14F, 0.0F, 0.0F, 0.0F));
        PartDefinition rightHorn2 = head.addOrReplaceChild("rightHorn2", CubeListBuilder.create()
                .texOffs(72, 50).addBox(-2.05F, -3.05F, -1.48F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-4.65F, -3.7F, 2.5F, -0.76794F, 0.0F, 0.0F));
        PartDefinition rightHorn3 = head.addOrReplaceChild("rightHorn3", CubeListBuilder.create()
                .texOffs(86, 50).addBox(-2.05F, -3.02F, -2.59F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-5.13F, -1.5F, 4.0F, -1.46608F, 0.0F, 0.0F));
        PartDefinition rightHorn4 = head.addOrReplaceChild("rightHorn4", CubeListBuilder.create()
                .texOffs(100, 50).addBox(-1.55F, -1.73F, -3.46F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(-5.35F, 1.0F, 3.7F, -2.19911F, 0.0F, 0.0F));
        PartDefinition rightHorn5 = head.addOrReplaceChild("rightHorn5", CubeListBuilder.create()
                .texOffs(112, 50).addBox(-1.55F, -0.33F, -3.49F, 2.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(-5.6F, 2.5F, 1.5F, -3.08923F, 0.0F, 0.0F));
        PartDefinition rightHorn6 = head.addOrReplaceChild("rightHorn6", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-1.05F, 1.12F, -1.72F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-5.72F, 1.8F, -0.6F, -4.10152F, 0.0F, 0.0F));
        PartDefinition rightHorn7 = head.addOrReplaceChild("rightHorn7", CubeListBuilder.create()
                .texOffs(8, 60).addBox(-1.05F, 0.23F, 0.46F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-5.83F, 0.45F, -0.5F, -5.34071F, 0.0F, 0.0F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(14, 60).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 4.0F),
                PartPose.offset(-2.9F, 2.0F, -5.0F));
        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin", CubeListBuilder.create()
                .texOffs(28, 60).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(36, 60).addBox(-1.5F, 4.0F, -1.82F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 5.0F, 0.3F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind", CubeListBuilder.create()
                .texOffs(48, 60).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 4.0F),
                PartPose.offset(-2.9F, 2.0F, 6.0F));
        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin", CubeListBuilder.create()
                .texOffs(62, 60).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(70, 60).addBox(-1.5F, 4.0F, -1.82F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 5.0F, -0.3F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
