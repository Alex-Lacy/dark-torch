package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreyOwlModel extends EntityModel<LivingEntityRenderState> {
    public GreyOwlModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.6F, -6F, -2.55F, 5F, 4F, 5F)
                .texOffs(20, 0).addBox(-3.5F, -4F, -3F, 7F, 9F, 6F)
                .texOffs(46, 0).addBox(-3F, -3F, 2.8F, 6F, 7F, 2F),
                PartPose.offset(0F, 17F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-4.5F, -7F, -3.5F, 9F, 7F, 7F)
                .texOffs(94, 0).addBox(-0.5F, -3F, -5.4F, 1F, 2F, 2F),
                PartPose.offset(0F, -3.85F, -0.6F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3F, 0F, -0.5F, 6F, 5F, 1F)
                .texOffs(114, 0).addBox(-2F, 0.8F, 0.35F, 4F, 5F, 1F),
                PartPose.offsetAndRotation(0.08F, 1.85F, 3F, 0.54105F, 0F, 0F));
        PartDefinition rightMask = head.addOrReplaceChild("rightMask", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-2F, -2.5F, -0.75F, 4F, 5F, 1F),
                PartPose.offset(-2.05F, -3.25F, -3.6F));
        PartDefinition rightPlume = head.addOrReplaceChild("rightPlume", CubeListBuilder.create()
                .texOffs(10, 15).addBox(-1F, -2F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-3F, -6F, -1F, 0F, 0F, -0.41888F));
        PartDefinition rightFoot = body.addOrReplaceChild("rightFoot", CubeListBuilder.create()
                .texOffs(20, 15).addBox(-1F, -0.3F, -2.5F, 2F, 2F, 4F),
                PartPose.offset(-1.88F, 5.3F, 0F));
        PartDefinition rightWing = body.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(32, 15).addBox(-7F, -2.5F, -1F, 7F, 6F, 2F),
                PartPose.offsetAndRotation(-3.42F, -3.05F, 0F, 0F, 0F, -1.36136F));
        PartDefinition rightFan = rightWing.addOrReplaceChild("rightFan", CubeListBuilder.create()
                .texOffs(50, 15).addBox(-7F, -2.6F, -0.56F, 7F, 2F, 1F)
                .texOffs(66, 15).addBox(-6F, -0.59F, -0.48F, 6F, 2F, 1F)
                .texOffs(80, 15).addBox(-5F, 1.42F, -0.4F, 5F, 2F, 1F),
                PartPose.offsetAndRotation(-6F, 0F, 0.1F, 0F, 1.20428F, 0.68068F));
        PartDefinition rightDown = body.addOrReplaceChild("rightDown", CubeListBuilder.create()
                .texOffs(92, 15).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-3F, 1F, -2.56F, 0F, 0F, -0.27925F));
        PartDefinition leftMask = head.addOrReplaceChild("leftMask", CubeListBuilder.create()
                .texOffs(96, 15).addBox(-2F, -2.5F, -0.75F, 4F, 5F, 1F),
                PartPose.offset(2.05F, -3.25F, -3.6F));
        PartDefinition leftPlume = head.addOrReplaceChild("leftPlume", CubeListBuilder.create()
                .texOffs(106, 15).addBox(-1F, -2F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(3F, -6F, -1F, 0F, 0F, 0.41888F));
        PartDefinition leftFoot = body.addOrReplaceChild("leftFoot", CubeListBuilder.create()
                .texOffs(116, 15).addBox(-1F, -0.3F, -2.5F, 2F, 2F, 4F),
                PartPose.offset(1.88F, 5.3F, 0F));
        PartDefinition leftWing = body.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 23).addBox(0F, -2.5F, -1F, 7F, 6F, 2F),
                PartPose.offsetAndRotation(3.42F, -3.05F, 0F, 0F, 0F, 1.36136F));
        PartDefinition leftFan = leftWing.addOrReplaceChild("leftFan", CubeListBuilder.create()
                .texOffs(18, 23).addBox(0F, -2.6F, -0.56F, 7F, 2F, 1F)
                .texOffs(34, 23).addBox(0F, -0.59F, -0.48F, 6F, 2F, 1F)
                .texOffs(48, 23).addBox(0F, 1.42F, -0.4F, 5F, 2F, 1F),
                PartPose.offsetAndRotation(6F, 0F, 0.1F, 0F, -1.20428F, -0.68068F));
        PartDefinition leftDown = body.addOrReplaceChild("leftDown", CubeListBuilder.create()
                .texOffs(60, 23).addBox(-0.5F, -1F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(3F, 1F, -2.56F, 0F, 0F, 0.27925F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
