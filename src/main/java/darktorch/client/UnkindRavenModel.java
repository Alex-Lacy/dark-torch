package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class UnkindRavenModel extends EntityModel<LivingEntityRenderState> {
    public UnkindRavenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0F, 15F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 9F)
                .texOffs(30, 0).addBox(-2.5F, -2.7F, 3F, 5F, 5F, 4F)
                .texOffs(48, 0).addBox(-2.55F, -3.6F, -6.2F, 5F, 6F, 4F),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("hackles", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-2F, -1F, -1F, 4F, 5F, 2F)
                .texOffs(78, 0).addBox(-1F, -0.3F, -1.3F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -5.9F, -0.36F, 0F, 0F));
        PartDefinition head = trunk.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-3F, -4F, -4F, 6F, 6F, 6F),
                PartPose.offset(0.035F, -2F, -5.35F));
        PartDefinition beak = head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.5F, -1.44F, -3.35F, 3F, 1F, 4F)
                .texOffs(0, 15).addBox(-2F, -1F, -4F, 4F, 2F, 5F)
                .texOffs(18, 15).addBox(-1.55F, 0.96F, -3.9F, 3F, 1F, 4F),
                PartPose.offsetAndRotation(0F, -1F, -3.7F, -0.09F, 0F, 0F));
        beak.addOrReplaceChild("culmen", CubeListBuilder.create()
                .texOffs(32, 15).addBox(-1.5F, 0F, -2.5F, 3F, 2F, 3F)
                .texOffs(44, 15).addBox(-1F, 1.6F, -2.45F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -0.87F, -3.5F, 0.36F, 0F, 0F));
        head.addOrReplaceChild("beak_low", CubeListBuilder.create()
                .texOffs(50, 15).addBox(-1.5F, 0F, -4F, 3F, 1F, 4F),
                PartPose.offset(0F, 0.45F, -3.8F));
        trunk.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(64, 15).addBox(-3F, 0F, 0F, 6F, 1F, 6F)
                .texOffs(88, 15).addBox(-2F, -0.32F, 1F, 4F, 1F, 8F)
                .texOffs(0, 24).addBox(-1F, -0.62F, 2F, 2F, 1F, 9F),
                PartPose.offset(0F, -1F, 5F));
        head.addOrReplaceChild("eye_left", CubeListBuilder.create()
                .texOffs(22, 24).addBox(-0.5F, -2.5F, -2.5F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(3.24F, -1.3F, -2.65F, 0F, 0.46F, 0F));
        trunk.addOrReplaceChild("leg_left", CubeListBuilder.create()
                .texOffs(34, 24).addBox(-0.5F, -0.22F, -0.5F, 1F, 5F, 1F)
                .texOffs(38, 24).addBox(-1F, 4F, -3F, 2F, 1F, 3F)
                .texOffs(48, 24).addBox(-0.46F, 4.05F, -3.65F, 1F, 1F, 1F)
                .texOffs(52, 24).addBox(-0.46F, 3.93F, 0.1F, 1F, 1F, 2F),
                PartPose.offset(1.55F, 2F, 1F));
        PartDefinition wing_left = trunk.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(58, 24).addBox(-0.6F, -1F, 0F, 11F, 2F, 5F)
                .texOffs(90, 24).addBox(0F, -0.38F, 4F, 10F, 1F, 5F)
                .texOffs(0, 34).addBox(1F, -0.83F, 3F, 8F, 1F, 4F),
                PartPose.offset(2.8F, -1.65F, -3F));
        PartDefinition tip_left = wing_left.addOrReplaceChild("tip_left", CubeListBuilder.create()
                .texOffs(24, 34).addBox(-0.3F, -0.65F, 0.5F, 6F, 1F, 6F)
                .texOffs(48, 34).addBox(0F, -0.44F, 5F, 4F, 1F, 3F),
                PartPose.offset(10F, 0F, 0F));
        tip_left.addOrReplaceChild("left_primary_0", CubeListBuilder.create()
                .texOffs(62, 34).addBox(0F, -0.56F, 0F, 10F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 0F, 0.6F, 0F, 0.09F, 0F));
        tip_left.addOrReplaceChild("left_primary_1", CubeListBuilder.create()
                .texOffs(86, 34).addBox(0F, -0.49F, 0F, 11F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 0F, 2.15F, 0F, -0.015F, 0F));
        tip_left.addOrReplaceChild("left_primary_2", CubeListBuilder.create()
                .texOffs(0, 41).addBox(0F, -0.42F, 0F, 10F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 0F, 3.8F, 0F, -0.14F, 0F));
        tip_left.addOrReplaceChild("left_primary_3", CubeListBuilder.create()
                .texOffs(24, 41).addBox(0F, -0.35F, 0F, 8F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 0F, 5.3F, 0F, -0.29F, 0F));
        tip_left.addOrReplaceChild("left_primary_4", CubeListBuilder.create()
                .texOffs(44, 41).addBox(0F, -0.28F, 0F, 6F, 1F, 2F),
                PartPose.offsetAndRotation(1.4F, 0F, 6.6F, 0F, -0.46F, 0F));
        head.addOrReplaceChild("eye_right", CubeListBuilder.create()
                .texOffs(22, 24).addBox(-0.5F, -2.5F, -2.5F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(-3.24F, -1.3F, -2.65F, 0F, -0.46F, 0F));
        trunk.addOrReplaceChild("leg_right", CubeListBuilder.create()
                .texOffs(34, 24).addBox(-0.5F, -0.22F, -0.5F, 1F, 5F, 1F)
                .texOffs(38, 24).addBox(-1F, 4F, -3F, 2F, 1F, 3F)
                .texOffs(48, 24).addBox(-0.46F, 4.05F, -3.65F, 1F, 1F, 1F)
                .texOffs(52, 24).addBox(-0.46F, 3.93F, 0.1F, 1F, 1F, 2F),
                PartPose.offset(-1.55F, 2F, 1F));
        PartDefinition wing_right = trunk.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(58, 24).addBox(-10.4F, -1F, 0F, 11F, 2F, 5F)
                .texOffs(90, 24).addBox(-10F, -0.38F, 4F, 10F, 1F, 5F)
                .texOffs(0, 34).addBox(-9F, -0.83F, 3F, 8F, 1F, 4F),
                PartPose.offset(-2.8F, -1.65F, -3F));
        PartDefinition tip_right = wing_right.addOrReplaceChild("tip_right", CubeListBuilder.create()
                .texOffs(24, 34).addBox(-5.7F, -0.65F, 0.5F, 6F, 1F, 6F)
                .texOffs(48, 34).addBox(-4F, -0.44F, 5F, 4F, 1F, 3F),
                PartPose.offset(-10F, 0F, 0F));
        tip_right.addOrReplaceChild("right_primary_0", CubeListBuilder.create()
                .texOffs(62, 34).addBox(-10F, -0.56F, 0F, 10F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 0F, 0.6F, 0F, -0.09F, 0F));
        tip_right.addOrReplaceChild("right_primary_1", CubeListBuilder.create()
                .texOffs(86, 34).addBox(-11F, -0.49F, 0F, 11F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 0F, 2.15F, 0F, 0.015F, 0F));
        tip_right.addOrReplaceChild("right_primary_2", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-10F, -0.42F, 0F, 10F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 0F, 3.8F, 0F, 0.14F, 0F));
        tip_right.addOrReplaceChild("right_primary_3", CubeListBuilder.create()
                .texOffs(24, 41).addBox(-8F, -0.35F, 0F, 8F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 0F, 5.3F, 0F, 0.29F, 0F));
        tip_right.addOrReplaceChild("right_primary_4", CubeListBuilder.create()
                .texOffs(44, 41).addBox(-6F, -0.28F, 0F, 6F, 1F, 2F),
                PartPose.offsetAndRotation(-1.4F, 0F, 6.6F, 0F, 0.46F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
