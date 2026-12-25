package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BlackDogModel extends EntityModel<LivingEntityRenderState> {
    public BlackDogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -4F, -2F, 9F, 9F, 11F)
                .texOffs(40, 0).addBox(-3.5F, -3.8F, 8F, 7F, 7F, 8F)
                .texOffs(70, 0).addBox(-4F, -4.2F, 12F, 8F, 8F, 6F)
                .texOffs(98, 0).addBox(-5F, -5F, -4F, 10F, 11F, 7F)
                .texOffs(132, 0).addBox(-3F, 4F, -3.5F, 6F, 4F, 5F),
            PartPose.offset(0F, 8F, -7F));
        PartDefinition neck = body.addOrReplaceChild("neck",
            CubeListBuilder.create()
                .texOffs(154, 0).addBox(-3.5F, -7F, -3.5F, 7F, 9F, 8F)
                .texOffs(184, 0).addBox(-3F, -6F, 3F, 6F, 7F, 3F),
            PartPose.offsetAndRotation(0F, -2F, -2F, 0.5411F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(202, 0).addBox(-4F, -4F, -6F, 8F, 8F, 8F)
                .texOffs(234, 0).addBox(-2.5F, -0.6F, -11F, 5F, 4F, 6F)
                .texOffs(0, 20).addBox(-2F, -1F, -11.6F, 4F, 2F, 2F)
                .texOffs(12, 20).addBox(-2F, 3.15F, -10.2F, 4F, 1F, 5F),
            PartPose.offsetAndRotation(0F, -6F, 0F, -0.5411F, 0F, 0F));
        PartDefinition rightEar = head.addOrReplaceChild("rightEar",
            CubeListBuilder.create()
                .texOffs(30, 20).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(40, 20).addBox(-1F, -5.8F, -0.8F, 2F, 2F, 2F),
            PartPose.offsetAndRotation(-2.8F, -3.3F, -1.5F, -0.1745F, 0F, -0.2094F));
        PartDefinition rightTuft = head.addOrReplaceChild("rightTuft",
            CubeListBuilder.create()
                .texOffs(48, 20).addBox(-1F, -1F, -1.5F, 2F, 5F, 4F),
            PartPose.offsetAndRotation(-3.3F, 1F, -2F, 0.384F, 0F, 0.2967F));
        PartDefinition rightFore = body.addOrReplaceChild("rightFore",
            CubeListBuilder.create()
                .texOffs(60, 20).addBox(-2F, -3F, -2.5F, 4F, 8F, 5F)
                .texOffs(78, 20).addBox(-1.5F, 4F, -2F, 3F, 4F, 4F),
            PartPose.offsetAndRotation(-2.8F, 1F, 0F, 0.1047F, 0F, 0F));
        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin",
            CubeListBuilder.create()
                .texOffs(92, 20).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                .texOffs(100, 20).addBox(-1.6F, -0.8F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.2094F, 0F, 0F));
        PartDefinition rightForePaw = rightForeShin.addOrReplaceChild("rightForePaw",
            CubeListBuilder.create()
                .texOffs(112, 20).addBox(-1.5F, 0F, -3F, 3F, 2F, 4F),
            PartPose.offsetAndRotation(0F, 6F, 0F, 0.1047F, 0F, 0F));
        PartDefinition rightHind = body.addOrReplaceChild("rightHind",
            CubeListBuilder.create()
                .texOffs(126, 20).addBox(-2F, -3F, -2.5F, 4F, 8F, 5F)
                .texOffs(144, 20).addBox(-1.5F, 4F, -2F, 3F, 4F, 4F),
            PartPose.offsetAndRotation(-4.65F, 1F, 14F, -0.384F, 0F, 0F));
        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin",
            CubeListBuilder.create()
                .texOffs(158, 20).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                .texOffs(166, 20).addBox(-1.6F, -0.8F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.7679F, 0F, 0F));
        PartDefinition rightHindPaw = rightHindShin.addOrReplaceChild("rightHindPaw",
            CubeListBuilder.create()
                .texOffs(178, 20).addBox(-1.5F, 0F, -3F, 3F, 2F, 4F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.384F, 0F, 0F));
        PartDefinition leftEar = head.addOrReplaceChild("leftEar",
            CubeListBuilder.create()
                .texOffs(192, 20).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(202, 20).addBox(-1F, -5.8F, -0.8F, 2F, 2F, 2F),
            PartPose.offsetAndRotation(2.8F, -3.3F, -1.5F, -0.1745F, 0F, 0.2094F));
        PartDefinition leftTuft = head.addOrReplaceChild("leftTuft",
            CubeListBuilder.create()
                .texOffs(210, 20).addBox(-1F, -1F, -1.5F, 2F, 5F, 4F),
            PartPose.offsetAndRotation(3.3F, 1F, -2F, 0.384F, 0F, -0.2967F));
        PartDefinition leftFore = body.addOrReplaceChild("leftFore",
            CubeListBuilder.create()
                .texOffs(222, 20).addBox(-2F, -3F, -2.5F, 4F, 8F, 5F)
                .texOffs(240, 20).addBox(-1.5F, 4F, -2F, 3F, 4F, 4F),
            PartPose.offsetAndRotation(2.8F, 1F, 0F, 0.1047F, 0F, 0F));
        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin",
            CubeListBuilder.create()
                .texOffs(0, 33).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                .texOffs(8, 33).addBox(-1.6F, -0.8F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.2094F, 0F, 0F));
        PartDefinition leftForePaw = leftForeShin.addOrReplaceChild("leftForePaw",
            CubeListBuilder.create()
                .texOffs(20, 33).addBox(-1.5F, 0F, -3F, 3F, 2F, 4F),
            PartPose.offsetAndRotation(0F, 6F, 0F, 0.1047F, 0F, 0F));
        PartDefinition leftHind = body.addOrReplaceChild("leftHind",
            CubeListBuilder.create()
                .texOffs(34, 33).addBox(-2F, -3F, -2.5F, 4F, 8F, 5F)
                .texOffs(52, 33).addBox(-1.5F, 4F, -2F, 3F, 4F, 4F),
            PartPose.offsetAndRotation(4.65F, 1F, 14F, -0.384F, 0F, 0F));
        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin",
            CubeListBuilder.create()
                .texOffs(66, 33).addBox(-1F, 0F, -1F, 2F, 7F, 2F)
                .texOffs(74, 33).addBox(-1.6F, -0.8F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 7F, 0F, 0.7679F, 0F, 0F));
        PartDefinition leftHindPaw = leftHindShin.addOrReplaceChild("leftHindPaw",
            CubeListBuilder.create()
                .texOffs(86, 33).addBox(-1.5F, 0F, -3F, 3F, 2F, 4F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.384F, 0F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
            CubeListBuilder.create()
                .texOffs(100, 33).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F),
            PartPose.offsetAndRotation(0F, -2F, 16F, 0.4538F, 0F, 0F));
        PartDefinition brush = tail.addOrReplaceChild("brush",
            CubeListBuilder.create()
                .texOffs(112, 33).addBox(-2F, -0.5F, -2F, 4F, 7F, 4F)
                .texOffs(128, 33).addBox(-1.5F, 6F, -1.5F, 3F, 3F, 3F),
            PartPose.offsetAndRotation(0F, 7F, 0F, -0.2618F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
