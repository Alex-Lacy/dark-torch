package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SeraphModel extends EntityModel<LivingEntityRenderState> {
    public SeraphModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vessel = root.addOrReplaceChild("vessel", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8F, -14F, -6F, 16F, 16F, 13F)
                .texOffs(58, 0).addBox(-7F, 1F, -5F, 14F, 4F, 11F)
                .texOffs(108, 0).addBox(-5F, 4F, -4F, 10F, 5F, 9F)
                .texOffs(146, 0).addBox(-6F, -16F, -4F, 12F, 3F, 10F)
                .texOffs(190, 0).addBox(-1.5F, -17.5F, -1F, 3F, 5F, 4F)
                .texOffs(204, 0).addBox(-2F, -12F, 6F, 4F, 16F, 3F),
                PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
        PartDefinition oracle = vessel.addOrReplaceChild("oracle", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-7F, -7F, -1F, 14F, 14F, 2F),
                PartPose.offsetAndRotation(0F, -6F, -3F, 0F, 0F, 0F));
        PartDefinition tail = vessel.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-4F, 0F, -3F, 8F, 6F, 7F)
                .texOffs(30, 29).addBox(-3F, 5F, -2F, 6F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
        PartDefinition sting = tail.addOrReplaceChild("sting", CubeListBuilder.create()
                .texOffs(52, 29).addBox(-1.5F, 0F, -1F, 3F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));

        PartDefinition horn_left = vessel.addOrReplaceChild("horn_left", CubeListBuilder.create()
                .texOffs(64, 29).addBox(-1F, -6F, -1F, 3F, 7F, 3F)
                .texOffs(76, 29).addBox(0F, -9F, 0F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(5.8F, -9F, 1F, -0.31416F, 0F, 0.27925F));
        PartDefinition fly_left = vessel.addOrReplaceChild("fly_left", CubeListBuilder.create()
                .texOffs(80, 29).addBox(0F, -2F, -2F, 15F, 5F, 5F)
                .texOffs(120, 29).addBox(2F, 1F, -1.5F, 10F, 7F, 4F)
                .texOffs(148, 29).addBox(3F, 6F, 0F, 4F, 8F, 2F)
                .texOffs(160, 29).addBox(8F, 5F, 0.2F, 4F, 7F, 2F)
                .texOffs(172, 29).addBox(5F, -4F, -1F, 9F, 3F, 3F),
                PartPose.offsetAndRotation(7F, -7F, 3F, 0F, -0.22689F, -0.55851F));
        PartDefinition fan_left = fly_left.addOrReplaceChild("fan_left", CubeListBuilder.create()
                .texOffs(196, 29).addBox(-1F, -2.2F, -1.8F, 9F, 5F, 4F)
                .texOffs(222, 29).addBox(4F, -5F, -1F, 3F, 4F, 2F)
                .texOffs(0, 42).addBox(0F, -2F, -0.9F, 18F, 4F, 2F)
                .texOffs(40, 42).addBox(0F, 1.75F, -0.54F, 15F, 4F, 2F)
                .texOffs(74, 42).addBox(0F, 5.5F, -0.18F, 12F, 4F, 2F)
                .texOffs(102, 42).addBox(0F, 9.25F, 0.18F, 9F, 4F, 2F)
                .texOffs(124, 42).addBox(0F, 13F, 0.54F, 6F, 4F, 2F),
                PartPose.offsetAndRotation(13F, 0F, 0F, 0F, -0.17453F, 0.41888F));
        PartDefinition pinion_left = fan_left.addOrReplaceChild("pinion_left", CubeListBuilder.create()
                .texOffs(140, 42).addBox(0F, -1F, -0.7F, 5F, 2F, 1F),
                PartPose.offsetAndRotation(14F, -1F, 0F, 0F, 0F, -0.31416F));
        PartDefinition face_left = vessel.addOrReplaceChild("face_left", CubeListBuilder.create()
                .texOffs(152, 42).addBox(0F, 0F, -1F, 8F, 10F, 3F)
                .texOffs(174, 42).addBox(7F, 1F, -0.6F, 4F, 8F, 2F)
                .texOffs(186, 42).addBox(1F, -2F, -1.5F, 5F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -14F, -8F, 0F, 0F, 0F));
        PartDefinition veil_left = face_left.addOrReplaceChild("veil_left", CubeListBuilder.create()
                .texOffs(202, 42).addBox(0F, 0F, -1.1F, 3F, 11F, 2F)
                .texOffs(212, 42).addBox(3F, 0.1F, -0.8F, 3F, 9F, 2F)
                .texOffs(222, 42).addBox(6F, 0F, -0.5F, 3F, 7F, 2F)
                .texOffs(232, 42).addBox(9F, -1F, -0.3F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition feet_left = vessel.addOrReplaceChild("feet_left", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-2F, -1F, -1F, 7F, 9F, 3F)
                .texOffs(20, 55).addBox(4F, 0F, -0.6F, 4F, 7F, 2F)
                .texOffs(32, 55).addBox(1F, 1F, 1F, 5F, 6F, 5F),
                PartPose.offsetAndRotation(3F, 4F, -4.5F, 0.06981F, 0F, -0.38397F));
        PartDefinition train_left = feet_left.addOrReplaceChild("train_left", CubeListBuilder.create()
                .texOffs(52, 55).addBox(-2F, 0F, -1.2F, 3F, 11F, 2F)
                .texOffs(62, 55).addBox(1F, 0F, -0.9F, 3F, 9F, 2F)
                .texOffs(72, 55).addBox(4F, -1F, -0.4F, 3F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.24435F, 0F, 0.29671F));

        PartDefinition horn_right = vessel.addOrReplaceChild("horn_right", CubeListBuilder.create()
                .texOffs(64, 29).addBox(-2F, -6F, -1F, 3F, 7F, 3F)
                .texOffs(76, 29).addBox(-1F, -9F, 0F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-5.8F, -9F, 1F, -0.31416F, 0F, -0.27925F));
        PartDefinition fly_right = vessel.addOrReplaceChild("fly_right", CubeListBuilder.create()
                .texOffs(80, 29).addBox(-15F, -2F, -2F, 15F, 5F, 5F)
                .texOffs(120, 29).addBox(-12F, 1F, -1.5F, 10F, 7F, 4F)
                .texOffs(148, 29).addBox(-7F, 6F, 0F, 4F, 8F, 2F)
                .texOffs(160, 29).addBox(-12F, 5F, 0.2F, 4F, 7F, 2F)
                .texOffs(172, 29).addBox(-14F, -4F, -1F, 9F, 3F, 3F),
                PartPose.offsetAndRotation(-7F, -7F, 3F, 0F, 0.22689F, 0.55851F));
        PartDefinition fan_right = fly_right.addOrReplaceChild("fan_right", CubeListBuilder.create()
                .texOffs(196, 29).addBox(-8F, -2.2F, -1.8F, 9F, 5F, 4F)
                .texOffs(222, 29).addBox(-7F, -5F, -1F, 3F, 4F, 2F)
                .texOffs(82, 55).addBox(-18F, -2F, -0.9F, 18F, 4F, 2F)
                .texOffs(122, 55).addBox(-15F, 1.75F, -0.54F, 15F, 4F, 2F)
                .texOffs(156, 55).addBox(-12F, 5.5F, -0.18F, 12F, 4F, 2F)
                .texOffs(184, 55).addBox(-9F, 9.25F, 0.18F, 9F, 4F, 2F)
                .texOffs(206, 55).addBox(-6F, 13F, 0.54F, 6F, 4F, 2F),
                PartPose.offsetAndRotation(-13F, 0F, 0F, 0F, 0.17453F, -0.41888F));
        PartDefinition pinion_right = fan_right.addOrReplaceChild("pinion_right", CubeListBuilder.create()
                .texOffs(140, 42).addBox(-5F, -1F, -0.7F, 5F, 2F, 1F),
                PartPose.offsetAndRotation(-14F, -1F, 0F, 0F, 0F, 0.31416F));
        PartDefinition face_right = vessel.addOrReplaceChild("face_right", CubeListBuilder.create()
                .texOffs(222, 55).addBox(-8F, 0F, -1F, 8F, 10F, 3F)
                .texOffs(244, 55).addBox(-11F, 1F, -0.6F, 4F, 8F, 2F)
                .texOffs(186, 42).addBox(-6F, -2F, -1.5F, 5F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -14F, -8F, 0F, 0F, 0F));
        PartDefinition veil_right = face_right.addOrReplaceChild("veil_right", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-3F, 0F, -1.1F, 3F, 11F, 2F)
                .texOffs(10, 68).addBox(-6F, 0.1F, -0.8F, 3F, 9F, 2F)
                .texOffs(20, 68).addBox(-9F, 0F, -0.5F, 3F, 7F, 2F)
                .texOffs(30, 68).addBox(-11F, -1F, -0.3F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition feet_right = vessel.addOrReplaceChild("feet_right", CubeListBuilder.create()
                .texOffs(38, 68).addBox(-5F, -1F, -1F, 7F, 9F, 3F)
                .texOffs(58, 68).addBox(-8F, 0F, -0.6F, 4F, 7F, 2F)
                .texOffs(32, 55).addBox(-6F, 1F, 1F, 5F, 6F, 5F),
                PartPose.offsetAndRotation(-3F, 4F, -4.5F, 0.06981F, 0F, 0.38397F));
        PartDefinition train_right = feet_right.addOrReplaceChild("train_right", CubeListBuilder.create()
                .texOffs(70, 68).addBox(-1F, 0F, -1.2F, 3F, 11F, 2F)
                .texOffs(80, 68).addBox(-4F, 0F, -0.9F, 3F, 9F, 2F)
                .texOffs(90, 68).addBox(-7F, -1F, -0.4F, 3F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 7F, 0F, 0.24435F, 0F, -0.29671F));
        PartDefinition tongs = vessel.addOrReplaceChild("tongs", CubeListBuilder.create()
                .texOffs(100, 68).addBox(-1F, 0F, -1F, 2F, 10F, 2F)
                .texOffs(108, 68).addBox(-2F, 7F, -2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 5F, -7F, -0.66323F, 0F, 0F));
        PartDefinition jaw_left = tongs.addOrReplaceChild("jaw_left", CubeListBuilder.create()
                .texOffs(124, 68).addBox(0F, 0F, -1.5F, 8F, 2F, 3F)
                .texOffs(146, 68).addBox(6.15F, 1F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 9.2F, 0F, 0F, 0F, 0F));
        PartDefinition jaw_right = tongs.addOrReplaceChild("jaw_right", CubeListBuilder.create()
                .texOffs(124, 68).addBox(-8F, 0F, -1.5F, 8F, 2F, 3F)
                .texOffs(146, 68).addBox(-8.15F, 1F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 9.2F, 0F, 0F, 0F, 0F));
        PartDefinition coal = tongs.addOrReplaceChild("coal", CubeListBuilder.create()
                .texOffs(154, 68).addBox(-6F, -6F, -6F, 12F, 12F, 12F)
                .texOffs(202, 68).addBox(-5F, -7F, -5F, 10F, 14F, 10F),
                PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
