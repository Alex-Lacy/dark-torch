package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class JackalModel extends EntityModel<LivingEntityRenderState> {
    public JackalModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -3F, -7F, 6F, 7F, 7F)
                .texOffs(26, 0).addBox(-2.5F, -2.8F, -0.1F, 5F, 5F, 6F)
                .texOffs(48, 0).addBox(-2.6F, -2.9F, 5F, 5F, 6F, 4F)
                .texOffs(66, 0).addBox(-2F, -3.45F, -6F, 4F, 2F, 14F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-2.46F, -4F, -4.2F, 5F, 6F, 5F)
                .texOffs(0, 16).addBox(-2F, -2F, -5F, 4F, 5F, 3F),
                PartPose.offsetAndRotation(0F, -1F, -5F, 0F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(14, 16).addBox(-2.5F, -2.5F, -4F, 5F, 5F, 5F)
                .texOffs(34, 16).addBox(-1.5F, 0F, -7F, 3F, 2F, 4F)
                .texOffs(48, 16).addBox(-1F, 0.25F, -8F, 2F, 1F, 2F),
                PartPose.offset(0F, -3F, -4F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-1F, 0F, -4.5F, 2F, 1F, 5F),
                PartPose.offset(0F, 1.8F, -3F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(70, 16).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1F, 8F, -0.64F, 0F, 0F));
        tail.addOrReplaceChild("brush", CubeListBuilder.create()
                .texOffs(88, 16).addBox(-1.4F, -1.4F, 0F, 3F, 3F, 4F)
                .texOffs(102, 16).addBox(-1F, -1F, 3F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 5.6F, 0.26F, 0F, 0F));
        head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(110, 16).addBox(-1F, -4F, -0.5F, 2F, 5F, 1F)
                .texOffs(116, 16).addBox(-0.5F, -5F, -0.55F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.55F, -2F, -1F, 0.17F, 0F, 0.25F));
        PartDefinition foreLeft = body.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(2.35F, 0F, -5F));
        foreLeft.addOrReplaceChild("foreLeftShin", CubeListBuilder.create()
                .texOffs(12, 26).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(20, 26).addBox(-0.99F, 5.85F, -2.12F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.08F, 0F, 0F));
        PartDefinition hindLeft = body.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(30, 26).addBox(-1.5F, -1F, -2.5F, 3F, 7F, 5F),
                PartPose.offset(2.35F, 0F, 6F));
        hindLeft.addOrReplaceChild("hindLeftShin", CubeListBuilder.create()
                .texOffs(46, 26).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(54, 26).addBox(-0.99F, 5.85F, -2.12F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.23F, 0F, 0F));
        head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(64, 26).addBox(-1F, -4F, -0.5F, 2F, 5F, 1F)
                .texOffs(70, 26).addBox(-0.5F, -5F, -0.55F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.55F, -2F, -1F, 0.17F, 0F, -0.25F));
        PartDefinition foreRight = body.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(74, 26).addBox(-1.5F, -1F, -1.5F, 3F, 7F, 3F),
                PartPose.offset(-2.35F, 0F, -5F));
        foreRight.addOrReplaceChild("foreRightShin", CubeListBuilder.create()
                .texOffs(86, 26).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(94, 26).addBox(-0.99F, 5.85F, -2.12F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.08F, 0F, 0F));
        PartDefinition hindRight = body.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(104, 26).addBox(-1.5F, -1F, -2.5F, 3F, 7F, 5F),
                PartPose.offset(-2.35F, 0F, 6F));
        hindRight.addOrReplaceChild("hindRightShin", CubeListBuilder.create()
                .texOffs(120, 26).addBox(-1F, 0F, -1F, 2F, 6F, 2F)
                .texOffs(0, 38).addBox(-0.99F, 5.85F, -2.12F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 5F, 0F, -0.23F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
