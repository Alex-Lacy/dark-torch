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

public class PointingPostModel extends EntityModel<LivingEntityRenderState> {
    public PointingPostModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition post = root.addOrReplaceChild("post", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -31F, -1.5F, 3F, 31F, 3F)
                .texOffs(12, 0).addBox(-2F, -32F, -2F, 4F, 2F, 4F)
                .texOffs(28, 0).addBox(-2F, -4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition socket_1 = post.addOrReplaceChild("socket_1", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -28F, 0F, 0F, -1.36136F, 0F));

        PartDefinition arm_1 = socket_1.addOrReplaceChild("arm_1", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                .texOffs(74, 0).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 1F, new CubeDeformation(-0.035F))
                .texOffs(82, 0).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(90, 0).addBox(0.72F, -0.7F, -8.4F, 1F, 1F, 2F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, -3.8F));

        PartDefinition index_1 = arm_1.addOrReplaceChild("index_1", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(-0.035F)),
                PartPose.offset(-0.5F, -0.5F, -7.9F));

        PartDefinition socket_2 = post.addOrReplaceChild("socket_2", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 2.00713F, 0F));

        PartDefinition arm_2 = socket_2.addOrReplaceChild("arm_2", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                .texOffs(18, 34).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 1F, new CubeDeformation(-0.035F))
                .texOffs(26, 34).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(34, 34).addBox(0.72F, -0.7F, -8.4F, 1F, 1F, 2F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, -3.8F));

        PartDefinition index_2 = arm_2.addOrReplaceChild("index_2", CubeListBuilder.create()
                .texOffs(40, 34).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(-0.035F)),
                PartPose.offset(-0.5F, -0.5F, -7.9F));

        PartDefinition socket_3 = post.addOrReplaceChild("socket_3", CubeListBuilder.create()
                .texOffs(48, 34).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -20F, 0F, 0F, -2.28638F, 0F));

        PartDefinition arm_3 = socket_3.addOrReplaceChild("arm_3", CubeListBuilder.create()
                .texOffs(60, 34).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                .texOffs(78, 34).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 1F, new CubeDeformation(-0.035F))
                .texOffs(86, 34).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(94, 34).addBox(0.72F, -0.7F, -8.4F, 1F, 1F, 2F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, -3.8F));

        PartDefinition index_3 = arm_3.addOrReplaceChild("index_3", CubeListBuilder.create()
                .texOffs(100, 34).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(-0.035F)),
                PartPose.offset(-0.5F, -0.5F, -7.9F));

        PartDefinition socket_4 = post.addOrReplaceChild("socket_4", CubeListBuilder.create()
                .texOffs(108, 34).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -16F, 0F, 0F, 1.06465F, 0F));

        PartDefinition arm_4 = socket_4.addOrReplaceChild("arm_4", CubeListBuilder.create()
                .texOffs(0, 43).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                .texOffs(18, 43).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 1F, new CubeDeformation(-0.035F))
                .texOffs(26, 43).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(34, 43).addBox(0.72F, -0.7F, -8.4F, 1F, 1F, 2F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, -3.8F));

        PartDefinition index_4 = arm_4.addOrReplaceChild("index_4", CubeListBuilder.create()
                .texOffs(40, 43).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(-0.035F)),
                PartPose.offset(-0.5F, -0.5F, -7.9F));

        PartDefinition socket_5 = post.addOrReplaceChild("socket_5", CubeListBuilder.create()
                .texOffs(48, 43).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -12F, 0F, 0F, -0.680678F, 0F));

        PartDefinition arm_5 = socket_5.addOrReplaceChild("arm_5", CubeListBuilder.create()
                .texOffs(60, 43).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 6F)
                .texOffs(78, 43).addBox(-1.5F, -1.5F, -6F, 3F, 3F, 1F, new CubeDeformation(-0.035F))
                .texOffs(86, 43).addBox(-1F, -1F, -8F, 2F, 2F, 2F)
                .texOffs(94, 43).addBox(0.72F, -0.7F, -8.4F, 1F, 1F, 2F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, 0F, -3.8F));

        PartDefinition index_5 = arm_5.addOrReplaceChild("index_5", CubeListBuilder.create()
                .texOffs(100, 43).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(-0.035F)),
                PartPose.offset(-0.5F, -0.5F, -7.9F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
