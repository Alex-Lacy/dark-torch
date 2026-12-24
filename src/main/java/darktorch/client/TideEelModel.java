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

public class TideEelModel extends EntityModel<LivingEntityRenderState> {
    public TideEelModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition current = root.addOrReplaceChild("current", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 12F, -18.2F, 0F, 0F, 0F));
        PartDefinition head = current.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -4F, -8F, 8F, 7F, 9F)
                .texOffs(34, 0).addBox(-3F, -3F, -13F, 6F, 4F, 5F)
                .texOffs(56, 0).addBox(-3.3F, 0.8F, -12F, 1F, 2F, 1F)
                .texOffs(56, 0).addBox(2.3F, 0.8F, -12F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-3F, 0F, -7.5F, 6F, 2F, 8F)
                .texOffs(88, 0).addBox(-2.5F, -1F, -7.35F, 5F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 1.1F, -6F, 0F, 0F, 0F));
        PartDefinition rightGill = head.addOrReplaceChild("rightGill", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1.5F, -2F, -1F, 2F, 5F, 7F)
                .texOffs(118, 0).addBox(-2F, -1F, -0.6F, 1F, 2F, 3F),
                PartPose.offsetAndRotation(-3.8F, -1F, -6F, 0F, -0.2967F, 0F));
        PartDefinition leftGill = head.addOrReplaceChild("leftGill", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-0.5F, -2F, -1F, 2F, 5F, 7F)
                .texOffs(118, 0).addBox(1F, -1F, -0.6F, 1F, 2F, 3F),
                PartPose.offsetAndRotation(3.8F, -1F, -6F, 0F, 0.2967F, 0F));
        PartDefinition wave0 = current.addOrReplaceChild("wave0", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4F, -4F, -0.8F, 8F, 8F, 7F, new CubeDeformation(0.14F))
                .texOffs(30, 16).addBox(-0.5F, -6F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition wave1 = wave0.addOrReplaceChild("wave1", CubeListBuilder.create()
                .texOffs(44, 16).addBox(-4F, -4F, -0.8F, 8F, 8F, 7F, new CubeDeformation(0.05F))
                .texOffs(74, 16).addBox(-0.5F, -7F, 0F, 1F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave2 = wave1.addOrReplaceChild("wave2", CubeListBuilder.create()
                .texOffs(88, 16).addBox(-3.5F, -4F, -0.8F, 7F, 8F, 7F, new CubeDeformation(-0.04F))
                .texOffs(0, 31).addBox(-0.5F, -7F, 0F, 1F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave3 = wave2.addOrReplaceChild("wave3", CubeListBuilder.create()
                .texOffs(14, 31).addBox(-3.5F, -3.5F, -0.8F, 7F, 7F, 7F, new CubeDeformation(0.08F))
                .texOffs(42, 31).addBox(-0.5F, -5.5F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave4 = wave3.addOrReplaceChild("wave4", CubeListBuilder.create()
                .texOffs(56, 31).addBox(-3F, -3.5F, -0.8F, 6F, 7F, 7F, new CubeDeformation(-0.06F))
                .texOffs(82, 31).addBox(-0.5F, -5.5F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave5 = wave4.addOrReplaceChild("wave5", CubeListBuilder.create()
                .texOffs(96, 31).addBox(-2.5F, -3F, -0.8F, 5F, 6F, 7F, new CubeDeformation(0.05F))
                .texOffs(0, 45).addBox(-0.5F, -5F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave6 = wave5.addOrReplaceChild("wave6", CubeListBuilder.create()
                .texOffs(14, 45).addBox(-2F, -2.5F, -0.8F, 4F, 5F, 7F, new CubeDeformation(-0.06F))
                .texOffs(36, 45).addBox(-0.5F, -4.5F, 0F, 1F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave7 = wave6.addOrReplaceChild("wave7", CubeListBuilder.create()
                .texOffs(50, 45).addBox(-1.5F, -2F, -0.8F, 3F, 4F, 7F, new CubeDeformation(0.05F))
                .texOffs(70, 45).addBox(-0.5F, -5F, 0F, 1F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave8 = wave7.addOrReplaceChild("wave8", CubeListBuilder.create()
                .texOffs(84, 45).addBox(-1F, -1.5F, -0.8F, 2F, 3F, 7F, new CubeDeformation(-0.04F))
                .texOffs(102, 45).addBox(-0.5F, -5.5F, 0F, 1F, 4F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition wave9 = wave8.addOrReplaceChild("wave9", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-1F, -1F, -0.8F, 2F, 2F, 7F, new CubeDeformation(-0.12F))
                .texOffs(18, 57).addBox(-0.5F, -4F, 0F, 1F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        PartDefinition rightFin = wave0.addOrReplaceChild("rightFin", CubeListBuilder.create()
                .texOffs(32, 57).addBox(-1F, -0.5F, 0F, 2F, 1F, 10F)
                .texOffs(56, 57).addBox(-0.5F, -0.5F, 10F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-3F, 0F, 3F, 0F, -0.6283F, -0.2793F));
        PartDefinition leftFin = wave0.addOrReplaceChild("leftFin", CubeListBuilder.create()
                .texOffs(32, 57).addBox(-1F, -0.5F, 0F, 2F, 1F, 10F)
                .texOffs(56, 57).addBox(-0.5F, -0.5F, 10F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(3F, 0F, 3F, 0F, 0.6283F, 0.2793F));
        PartDefinition fluke = wave9.addOrReplaceChild("fluke", CubeListBuilder.create()
                .texOffs(66, 57).addBox(-0.5F, -3F, 0F, 1F, 5F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
