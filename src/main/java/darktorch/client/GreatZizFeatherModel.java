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
                        .texOffs(16, 0).addBox(-2F, 0F, -3F, 4F, 28F, 6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition midshaft = feather.addOrReplaceChild("midshaft",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -1F, -2.5F, 3F, 35F, 5F),
                PartPose.offset(0F, 28F, 0F));
        PartDefinition tipshaft = midshaft.addOrReplaceChild("tipshaft",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1F, -1F, -1.5F, 2F, 18F, 3F),
                PartPose.offset(0F, 34F, 0F));
        feather.addOrReplaceChild("left_0",
                CubeListBuilder.create()
                        .texOffs(176, 8).addBox(-1F, -2.7F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 10F, 0.05F, 0F, -0.296706F, 0.4886922F));
        feather.addOrReplaceChild("left_1",
                CubeListBuilder.create()
                        .texOffs(46, 8).addBox(-1F, -2.7F, -1F, 9F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 15F, 0.17F, 0F, -0.3281143F, 0.4886922F));
        feather.addOrReplaceChild("left_2",
                CubeListBuilder.create()
                        .texOffs(176, 0).addBox(-1F, -2.7F, -1F, 12F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 20F, 0.29F, 0F, -0.3574113F, 0.4886922F));
        feather.addOrReplaceChild("left_3",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-1F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 25F, 0.05F, 0F, -0.3826278F, 0.4886922F));
        midshaft.addOrReplaceChild("left_4",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-1F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 2F, 0.17F, 0F, -0.4020685F, 0.4886922F));
        midshaft.addOrReplaceChild("left_5",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-1F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 7F, 0.29F, 0F, -0.4144268F, 0.4886922F));
        midshaft.addOrReplaceChild("left_6",
                CubeListBuilder.create()
                        .texOffs(176, 8).addBox(-1F, -2.7F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 12F, 0.05F, 0F, -0.4188719F, 0.4886922F));
        midshaft.addOrReplaceChild("left_7",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-1F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 17F, 0.17F, 0F, -0.415105F, 0.4886922F));
        midshaft.addOrReplaceChild("left_8",
                CubeListBuilder.create()
                        .texOffs(176, 0).addBox(-1F, -2.7F, -1F, 12F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 22F, 0.29F, 0F, -0.4033793F, 0.4886922F));
        midshaft.addOrReplaceChild("left_9",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-1F, -2.7F, -1F, 11F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 27F, 0.05F, 0F, -0.384483F, 0.4886922F));
        midshaft.addOrReplaceChild("left_10",
                CubeListBuilder.create()
                        .texOffs(90, 8).addBox(-1F, -2.7F, -1F, 9F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 32F, 0.17F, 0F, -0.3596863F, 0.4886922F));
        tipshaft.addOrReplaceChild("left_11",
                CubeListBuilder.create()
                        .texOffs(146, 8).addBox(-1F, -2.7F, -1F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 3F, 0.29F, 0F, -0.3306561F, 0.4886922F));
        tipshaft.addOrReplaceChild("left_12",
                CubeListBuilder.create()
                        .texOffs(204, 8).addBox(-1F, -2.7F, -1F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(0.65F, 8F, 0.05F, 0F, -0.2993438F, 0.4886922F));
        feather.addOrReplaceChild("right_0",
                CubeListBuilder.create()
                        .texOffs(130, 8).addBox(-5F, -2.7F, -1F, 6F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 11F, -0.05F, 0F, 0.296706F, -0.4886922F));
        feather.addOrReplaceChild("right_1",
                CubeListBuilder.create()
                        .texOffs(230, 0).addBox(-9F, -2.7F, -1F, 10F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 16F, 0.07F, 0F, 0.3281143F, -0.4886922F));
        feather.addOrReplaceChild("right_2",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-12F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 21F, 0.19F, 0F, 0.3574113F, -0.4886922F));
        feather.addOrReplaceChild("right_3",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-14F, -2.7F, -1F, 15F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 26F, -0.05F, 0F, 0.3826278F, -0.4886922F));
        midshaft.addOrReplaceChild("right_4",
                CubeListBuilder.create()
                        .texOffs(162, 8).addBox(-4F, -2.7F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 3F, 0.07F, 0F, 0.4020685F, -0.4886922F));
        midshaft.addOrReplaceChild("right_5",
                CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-15F, -2.7F, -1F, 16F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 8F, 0.19F, 0F, 0.4144268F, -0.4886922F));
        midshaft.addOrReplaceChild("right_6",
                CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-15F, -2.7F, -1F, 16F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 13F, -0.05F, 0F, 0.4188719F, -0.4886922F));
        midshaft.addOrReplaceChild("right_7",
                CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-15F, -2.7F, -1F, 16F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 18F, 0.07F, 0F, 0.415105F, -0.4886922F));
        midshaft.addOrReplaceChild("right_8",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-14F, -2.7F, -1F, 15F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 23F, 0.19F, 0F, 0.4033793F, -0.4886922F));
        midshaft.addOrReplaceChild("right_9",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-12F, -2.7F, -1F, 13F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 28F, -0.05F, 0F, 0.384483F, -0.4886922F));
        midshaft.addOrReplaceChild("right_10",
                CubeListBuilder.create()
                        .texOffs(112, 8).addBox(-6F, -2.7F, -1F, 7F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 33F, 0.07F, 0F, 0.3596863F, -0.4886922F));
        tipshaft.addOrReplaceChild("right_11",
                CubeListBuilder.create()
                        .texOffs(68, 8).addBox(-8F, -2.7F, -1F, 9F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 4F, 0.19F, 0F, 0.3306561F, -0.4886922F));
        tipshaft.addOrReplaceChild("right_12",
                CubeListBuilder.create()
                        .texOffs(190, 8).addBox(-4F, -2.7F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(-0.65F, 9F, -0.05F, 0F, 0.2993438F, -0.4886922F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
