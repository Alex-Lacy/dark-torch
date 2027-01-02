package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatZizFeatherModel extends EntityModel<LivingEntityRenderState> {
    public GreatZizFeatherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition feather = root.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-2F, 0F, -2F, 4F, 28F, 4F)
                        .texOffs(0, 0).addBox(-1.5F, 27F, -1.5F, 3F, 35F, 3F)
                        .texOffs(28, 0).addBox(-1F, 61F, -1F, 2F, 18F, 2F),
                PartPose.offset(0F, 0F, 0F));
        feather.addOrReplaceChild("left_0",
                CubeListBuilder.create()
                        .texOffs(132, 7).addBox(-1F, -2.7F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 10F, 0.035F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_1",
                CubeListBuilder.create()
                        .texOffs(230, 0).addBox(-1F, -2.7F, -0.5F, 9F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 15F, 0.165F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_2",
                CubeListBuilder.create()
                        .texOffs(158, 0).addBox(-1F, -2.7F, -0.5F, 12F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 20F, 0.295F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_3",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-1F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 25F, 0.035F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_4",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-1F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 30F, 0.165F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_5",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-1F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 35F, 0.295F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_6",
                CubeListBuilder.create()
                        .texOffs(132, 7).addBox(-1F, -2.7F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 40F, 0.035F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_7",
                CubeListBuilder.create()
                        .texOffs(130, 0).addBox(-1F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 45F, 0.165F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_8",
                CubeListBuilder.create()
                        .texOffs(158, 0).addBox(-1F, -2.7F, -0.5F, 12F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 50F, 0.295F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_9",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-1F, -2.7F, -0.5F, 11F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 55F, 0.035F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_10",
                CubeListBuilder.create()
                        .texOffs(56, 7).addBox(-1F, -2.7F, -0.5F, 9F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 60F, 0.165F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_11",
                CubeListBuilder.create()
                        .texOffs(106, 7).addBox(-1F, -2.7F, -0.5F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 65F, 0.295F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("left_12",
                CubeListBuilder.create()
                        .texOffs(156, 7).addBox(-1F, -2.7F, -0.5F, 3F, 6F, 1F),
                PartPose.offsetAndRotation(0.65F, 70F, 0.035F, 0F, 0F, 0.4886922F));
        feather.addOrReplaceChild("right_0",
                CubeListBuilder.create()
                        .texOffs(92, 7).addBox(-5F, -2.7F, -0.5F, 6F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 11F, -0.035F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_1",
                CubeListBuilder.create()
                        .texOffs(208, 0).addBox(-9F, -2.7F, -0.5F, 10F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 16F, 0.095F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_2",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-12F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 21F, 0.225F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_3",
                CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-14F, -2.7F, -0.5F, 15F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 26F, -0.035F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_4",
                CubeListBuilder.create()
                        .texOffs(120, 7).addBox(-4F, -2.7F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 31F, 0.095F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_5",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-15F, -2.7F, -0.5F, 16F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 36F, 0.225F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_6",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-15F, -2.7F, -0.5F, 16F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 41F, -0.035F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_7",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-15F, -2.7F, -0.5F, 16F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 46F, 0.095F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_8",
                CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-14F, -2.7F, -0.5F, 15F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 51F, 0.225F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_9",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-12F, -2.7F, -0.5F, 13F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 56F, -0.035F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_10",
                CubeListBuilder.create()
                        .texOffs(76, 7).addBox(-6F, -2.7F, -0.5F, 7F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 61F, 0.095F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_11",
                CubeListBuilder.create()
                        .texOffs(36, 7).addBox(-8F, -2.7F, -0.5F, 9F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 66F, 0.225F, 0F, 0F, -0.4886922F));
        feather.addOrReplaceChild("right_12",
                CubeListBuilder.create()
                        .texOffs(144, 7).addBox(-4F, -2.7F, -0.5F, 5F, 6F, 1F),
                PartPose.offsetAndRotation(-0.65F, 71F, -0.035F, 0F, 0F, -0.4886922F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
