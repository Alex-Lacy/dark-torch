package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FierySerpentModel extends EntityModel<LivingEntityRenderState> {
    public FierySerpentModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition link0 = root.addOrReplaceChild("link0", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 5F, new CubeDeformation(0.02F)),
            PartPose.offsetAndRotation(-0.7F, 22.5F, 15F, 0F, 1.4835F, 0F));
        PartDefinition link1 = link0.addOrReplaceChild("link1", CubeListBuilder.create()
            .texOffs(20, 0).addBox(-1F, -1F, -4F, 2F, 2F, 5F, new CubeDeformation(0.07F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.1745F, 0F));
        PartDefinition link2 = link1.addOrReplaceChild("link2", CubeListBuilder.create()
            .texOffs(40, 0).addBox(-1F, -1F, -4F, 2F, 2F, 5F, new CubeDeformation(0.12F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.4712F, 0F));
        PartDefinition link3 = link2.addOrReplaceChild("link3", CubeListBuilder.create()
            .texOffs(60, 0).addBox(-1F, -1F, -4F, 2F, 2F, 5F, new CubeDeformation(-0.09F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.6632F, 0F));
        PartDefinition link4 = link3.addOrReplaceChild("link4", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.02F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.733F, 0F));
        PartDefinition link5 = link4.addOrReplaceChild("link5", CubeListBuilder.create()
            .texOffs(100, 0).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.09F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.576F, 0F));
        PartDefinition link6 = link5.addOrReplaceChild("link6", CubeListBuilder.create()
            .texOffs(0, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(-0.02F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.4712F, 0F));
        PartDefinition link7 = link6.addOrReplaceChild("link7", CubeListBuilder.create()
            .texOffs(20, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.04F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.1222F, 0F));
        PartDefinition link8 = link7.addOrReplaceChild("link8", CubeListBuilder.create()
            .texOffs(40, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(-0.04F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.5411F, 0F));
        PartDefinition link9 = link8.addOrReplaceChild("link9", CubeListBuilder.create()
            .texOffs(60, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.08F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.7679F, 0F));
        PartDefinition link10 = link9.addOrReplaceChild("link10", CubeListBuilder.create()
            .texOffs(80, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.01F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.7854F, 0F));
        PartDefinition link11 = link10.addOrReplaceChild("link11", CubeListBuilder.create()
            .texOffs(100, 10).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(-0.06F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.1745F, 0F));
        PartDefinition link12 = link11.addOrReplaceChild("link12", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(0.04F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.7854F, 0F));
        PartDefinition link13 = link12.addOrReplaceChild("link13", CubeListBuilder.create()
            .texOffs(20, 20).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(-0.03F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, -0.3491F, 0F, 0F));
        PartDefinition link14 = link13.addOrReplaceChild("link14", CubeListBuilder.create()
            .texOffs(40, 20).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 5F, new CubeDeformation(-0.12F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, -0.5585F, 0F, 0F));
        PartDefinition link15 = link14.addOrReplaceChild("link15", CubeListBuilder.create()
            .texOffs(60, 20).addBox(-1F, -1F, -4F, 2F, 2F, 5F, new CubeDeformation(0.12F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, -0.2443F, 0F, 0F));
        PartDefinition link16 = link15.addOrReplaceChild("link16", CubeListBuilder.create()
            .texOffs(80, 20).addBox(-1F, -1F, -4F, 2F, 2F, 5F, new CubeDeformation(0.04F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0.6632F, 0F, 0F));
        PartDefinition head = link16.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 32).addBox(-2.5F, -1.6F, -3F, 5F, 3F, 4F)
            .texOffs(20, 32).addBox(-1.5F, -1.3F, -5F, 3F, 2F, 3F)
            .texOffs(36, 32).addBox(-2.7F, -2F, -3.3F, 1F, 1F, 3F)
            .texOffs(46, 32).addBox(1.7F, -2F, -3.3F, 1F, 1F, 3F),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0.4887F, 0F, 0F));
        PartDefinition rightFang = head.addOrReplaceChild("rightFang", CubeListBuilder.create()
            .texOffs(60, 32).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.17F)),
            PartPose.offsetAndRotation(-1F, 0.5F, -4F, 1.3614F, 0F, 0F));
        PartDefinition leftFang = head.addOrReplaceChild("leftFang", CubeListBuilder.create()
            .texOffs(60, 32).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F, new CubeDeformation(-0.17F)),
            PartPose.offsetAndRotation(1F, 0.5F, -4F, 1.3614F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(68, 32).addBox(-1.5F, 0F, -3.7F, 3F, 1F, 4F),
            PartPose.offsetAndRotation(0F, 0.8F, -1.3F, 0.0873F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
