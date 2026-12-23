package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GraveWardenModel extends EntityModel<LivingEntityRenderState> {
    public GraveWardenModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition mount = root.addOrReplaceChild("mount", CubeListBuilder.create(),
                PartPose.offset(0F, -2F, 13F));

        PartDefinition horse = mount.addOrReplaceChild("horse", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-2F, -5F, -15F, 4F, 4F, 32F)
                .texOffs(82, 93).addBox(-6F, -6F, -4F, 12F, 3F, 10F)
                .texOffs(100, 107).addBox(-5F, -4.8F, 8.7F, 10F, 4F, 8F)
                .texOffs(40, 132).addBox(-3.5F, -3F, -15.3F, 7F, 4F, 5F)
                .texOffs(24, 120).addBox(-1.5F, 7.6F, -14F, 3F, 2F, 9F)
                .texOffs(222, 77).addBox(-8.1F, -3.9F, 9.2F, 6F, 6F, 8F)
                .texOffs(64, 132).addBox(-8.35F, -4F, 12F, 2F, 5F, 4F)
                .texOffs(48, 120).addBox(-6F, -6F, 5F, 4F, 4F, 7F)
                .texOffs(182, 120).addBox(-7.2F, -5.5F, 7F, 3F, 6F, 4F)
                .texOffs(222, 77).addBox(2.1F, -3.9F, 9.2F, 6F, 6F, 8F)
                .texOffs(64, 132).addBox(6.35F, -4F, 12F, 2F, 5F, 4F)
                .texOffs(48, 120).addBox(2F, -6F, 5F, 4F, 4F, 7F)
                .texOffs(182, 120).addBox(4.2F, -5.5F, 7F, 3F, 6F, 4F),
                PartPose.offset(0F, 0F, -13F));

        PartDefinition rightHind = horse.addOrReplaceChild("rightHind", CubeListBuilder.create()
                .texOffs(70, 120).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(136, 107).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(238, 132).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-5.75F, 0F, 13F, -0.27925F, 0F, 0F));

        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin", CubeListBuilder.create()
                .texOffs(0, 142).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(148, 107).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(54, 142).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.5236F, 0F, 0F));

        rightHindShin.addOrReplaceChild("rightHindHoof", CubeListBuilder.create()
                .texOffs(196, 120).addBox(-2F, 0F, -3F, 4F, 5F, 5F)
                .texOffs(0, 150).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(144, 142).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(160, 142).addBox(-2.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.24435F, 0F, 0F));

        PartDefinition rightFore = horse.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(70, 120).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(136, 107).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(238, 132).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-5.75F, 0F, -13F, 0.08727F, 0F, 0F));

        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin", CubeListBuilder.create()
                .texOffs(0, 142).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(148, 107).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(54, 142).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.17453F, 0F, 0F));

        rightForeShin.addOrReplaceChild("rightForeHoof", CubeListBuilder.create()
                .texOffs(76, 132).addBox(-2F, 0F, -3F, 4F, 4F, 5F)
                .texOffs(0, 150).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(144, 142).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(160, 142).addBox(-2.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.08727F, 0F, 0F));

        PartDefinition leftHind = horse.addOrReplaceChild("leftHind", CubeListBuilder.create()
                .texOffs(70, 120).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(136, 107).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(238, 132).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(5.75F, 0F, 13F, -0.27925F, 0F, 0F));

        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin", CubeListBuilder.create()
                .texOffs(0, 142).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(148, 107).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(54, 142).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.5236F, 0F, 0F));

        leftHindShin.addOrReplaceChild("leftHindHoof", CubeListBuilder.create()
                .texOffs(196, 120).addBox(-2F, 0F, -3F, 4F, 5F, 5F)
                .texOffs(0, 150).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(144, 142).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(160, 142).addBox(0.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.24435F, 0F, 0F));

        PartDefinition leftFore = horse.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(70, 120).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(136, 107).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(238, 132).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(5.75F, 0F, -13F, 0.08727F, 0F, 0F));

        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin", CubeListBuilder.create()
                .texOffs(0, 142).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(148, 107).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(54, 142).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.17453F, 0F, 0F));

        leftForeShin.addOrReplaceChild("leftForeHoof", CubeListBuilder.create()
                .texOffs(76, 132).addBox(-2F, 0F, -3F, 4F, 4F, 5F)
                .texOffs(0, 150).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(144, 142).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(160, 142).addBox(0.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.08727F, 0F, 0F));

        horse.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(90, 120).addBox(-2.5F, 0F, -2F, 5F, 6F, 5F)
                .texOffs(70, 57).addBox(-2F, 5F, -0.8F, 4F, 14F, 5F)
                .texOffs(0, 93).addBox(-3F, 8F, 0.2F, 2F, 12F, 2F)
                .texOffs(156, 107).addBox(1F, 13F, 0.5F, 2F, 10F, 2F)
                .texOffs(8, 93).addBox(-4F, 6F, 1F, 2F, 10F, 4F)
                .texOffs(150, 77).addBox(2.2F, 7F, 0F, 2F, 12F, 3F)
                .texOffs(8, 93).addBox(-0.5F, 11F, 2F, 2F, 10F, 4F),
                PartPose.offsetAndRotation(0F, -4F, 16F, 0.27925F, 0F, 0F));

        PartDefinition neck = horse.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(208, 0).addBox(-2.5F, -15F, -2F, 5F, 17F, 4F)
                .texOffs(214, 120).addBox(-3.5F, -10F, -3F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0F, 1F, -13F, 0.61087F, 0F, 0F));

        neck.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-3F, -14F, -1F, 6F, 15F, 5F)
                .texOffs(94, 132).addBox(-1.5F, -16F, 2F, 3F, 3F, 6F)
                .texOffs(110, 120).addBox(-1.5F, -12F, 2F, 3F, 3F, 8F)
                .texOffs(94, 132).addBox(-1.5F, -8F, 2F, 3F, 3F, 6F)
                .texOffs(110, 120).addBox(-1.5F, -4F, 2F, 3F, 3F, 8F)
                .texOffs(22, 57).addBox(-4.65F, -12F, -2F, 3F, 13F, 7F)
                .texOffs(112, 132).addBox(-5F, -10F, 2F, 2F, 3F, 6F)
                .texOffs(128, 132).addBox(-4.8F, -6F, 1F, 2F, 4F, 5F)
                .texOffs(22, 57).addBox(1.65F, -12F, -2F, 3F, 13F, 7F)
                .texOffs(112, 132).addBox(3F, -10F, 2F, 2F, 3F, 6F)
                .texOffs(128, 132).addBox(2.8F, -6F, 1F, 2F, 4F, 5F),
                PartPose.offsetAndRotation(0F, -3F, 3F, 0.20944F, 0F, 0F));

        neck.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(142, 57).addBox(-4F, -4F, -6F, 8F, 8F, 9F)
                .texOffs(132, 120).addBox(-2.5F, -3F, -12F, 5F, 4F, 7F)
                .texOffs(142, 132).addBox(-2F, -2F, -17F, 4F, 3F, 6F)
                .texOffs(126, 93).addBox(-2.5F, 3F, -16F, 5F, 1F, 12F)
                .texOffs(48, 150).addBox(-1.5F, -1F, -17.2F, 3F, 2F, 2F)
                .texOffs(66, 142).addBox(-3F, -3.3F, -10F, 6F, 5F, 2F)
                .texOffs(240, 120).addBox(-5.1F, -2.5F, -7F, 3F, 5F, 5F)
                .texOffs(168, 142).addBox(-5.35F, -1.9F, -7.3F, 2F, 3F, 3F)
                .texOffs(82, 142).addBox(-5F, -4.2F, -7.5F, 4F, 2F, 5F)
                .texOffs(14, 150).addBox(-3.8F, -6F, 0.1F, 2F, 3F, 2F)
                .texOffs(178, 142).addBox(-3.7F, 0F, -9.5F, 2F, 4F, 2F)
                .texOffs(120, 150).addBox(-1.85F, 0.7F, -16F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(-1.85F, 0.7F, -14F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(-1.85F, 0.7F, -9F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(-1.85F, 0.7F, -7F, 1F, 2F, 1F)
                .texOffs(240, 120).addBox(2.1F, -2.5F, -7F, 3F, 5F, 5F)
                .texOffs(168, 142).addBox(3.35F, -1.9F, -7.3F, 2F, 3F, 3F)
                .texOffs(82, 142).addBox(1F, -4.2F, -7.5F, 4F, 2F, 5F)
                .texOffs(14, 150).addBox(1.8F, -6F, 0.1F, 2F, 3F, 2F)
                .texOffs(178, 142).addBox(1.7F, 0F, -9.5F, 2F, 4F, 2F)
                .texOffs(120, 150).addBox(0.85F, 0.7F, -16F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(0.85F, 0.7F, -14F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(0.85F, 0.7F, -9F, 1F, 2F, 1F)
                .texOffs(120, 150).addBox(0.85F, 0.7F, -7F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -14F, 0F, 0.05236F, 0F, 0F));

        horse.addOrReplaceChild("heart", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-3F, -11F, -6.2F, 6F, 10F, 14F)
                .texOffs(138, 77).addBox(-1F, -14F, -8F, 2F, 12F, 4F)
                .texOffs(212, 132).addBox(-7F, -8F, -4F, 2F, 6F, 3F)
                .texOffs(222, 132).addBox(-8F, -13F, -4F, 2F, 7F, 2F)
                .texOffs(156, 120).addBox(-5.65F, -9F, -8F, 3F, 8F, 3F)
                .texOffs(116, 142).addBox(-6F, -12F, -7F, 2F, 5F, 2F)
                .texOffs(66, 107).addBox(-5.4F, -8F, 0F, 2F, 7F, 6F)
                .texOffs(212, 132).addBox(5F, -8F, -4F, 2F, 6F, 3F)
                .texOffs(222, 132).addBox(6F, -13F, -4F, 2F, 7F, 2F)
                .texOffs(156, 120).addBox(2.65F, -9F, -8F, 3F, 8F, 3F)
                .texOffs(116, 142).addBox(4F, -12F, -7F, 2F, 5F, 2F)
                .texOffs(66, 107).addBox(3.4F, -8F, 0F, 2F, 7F, 6F),
                PartPose.offset(0F, 9F, -8F));

        horse.addOrReplaceChild("rightRib0", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-1F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(82, 107).addBox(-0.55F, 0.2F, 0.2F, 1F, 11F, 2F)
                .texOffs(88, 150).addBox(-0.6F, 10F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-8.5F, -3F, -14F, 0.10472F, 0F, -0.13963F));

        horse.addOrReplaceChild("rightRib1", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-1F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(214, 107).addBox(-0.55F, 0.2F, 0.2F, 1F, 10F, 2F)
                .texOffs(88, 150).addBox(-0.6F, 9F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-8.72F, -2.82F, -10F, 0.17453F, 0F, -0.17453F));

        horse.addOrReplaceChild("rightRib2", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-1F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(168, 120).addBox(-0.55F, 0.2F, 0.2F, 1F, 9F, 2F)
                .texOffs(88, 150).addBox(-0.6F, 8F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-8.94F, -2.64F, -6F, 0.24435F, 0F, -0.20944F));

        horse.addOrReplaceChild("rightRib3", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-1F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(26, 132).addBox(-0.55F, 0.2F, 0.2F, 1F, 8F, 2F)
                .texOffs(88, 150).addBox(-0.6F, 7F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(-9.16F, -2.46F, -2F, 0.31416F, 0F, -0.24435F));

        horse.addOrReplaceChild("leftRib0", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-7F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(82, 107).addBox(-0.55F, 0.2F, 0.2F, 1F, 11F, 2F)
                .texOffs(88, 150).addBox(-6.4F, 10F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(8.5F, -3F, -14F, 0.10472F, 0F, 0.13963F));

        horse.addOrReplaceChild("leftRib1", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-7F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(214, 107).addBox(-0.55F, 0.2F, 0.2F, 1F, 10F, 2F)
                .texOffs(88, 150).addBox(-6.4F, 9F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(8.72F, -2.82F, -10F, 0.17453F, 0F, 0.17453F));

        horse.addOrReplaceChild("leftRib2", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-7F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(168, 120).addBox(-0.55F, 0.2F, 0.2F, 1F, 9F, 2F)
                .texOffs(88, 150).addBox(-6.4F, 8F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(8.94F, -2.64F, -6F, 0.24435F, 0F, 0.20944F));

        horse.addOrReplaceChild("leftRib3", CubeListBuilder.create()
                .texOffs(68, 150).addBox(-7F, -0.8F, 0F, 8F, 2F, 2F)
                .texOffs(26, 132).addBox(-0.55F, 0.2F, 0.2F, 1F, 8F, 2F)
                .texOffs(88, 150).addBox(-6.4F, 7F, 0.35F, 7F, 2F, 2F),
                PartPose.offsetAndRotation(9.16F, -2.46F, -2F, 0.31416F, 0F, 0.24435F));

        PartDefinition rider = mount.addOrReplaceChild("rider", CubeListBuilder.create()
                .texOffs(0, 77).addBox(-7F, -4F, -5F, 14F, 6F, 10F),
                PartPose.offset(0F, -6F, -13F));

        PartDefinition rightSkirt = rider.addOrReplaceChild("rightSkirt", CubeListBuilder.create()
                .texOffs(226, 0).addBox(-3F, 0F, -3F, 6F, 15F, 6F)
                .texOffs(160, 93).addBox(-2.5F, 16F, -5F, 5F, 6F, 7F)
                .texOffs(42, 57).addBox(-3.4F, 5F, -3.5F, 7F, 13F, 7F)
                .texOffs(176, 57).addBox(-4F, 1F, -2F, 2F, 13F, 4F)
                .texOffs(16, 142).addBox(-2F, 13F, -4F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(-9F, -1F, 4F, 0.05236F, 0F, 0.12217F));

        rightSkirt.addOrReplaceChild("rightFold", CubeListBuilder.create()
                .texOffs(70, 93).addBox(-1F, 0F, -2F, 2F, 10F, 4F)
                .texOffs(210, 77).addBox(-1.3F, 1F, 1F, 3F, 12F, 3F)
                .texOffs(174, 120).addBox(-0.6F, 5F, 3F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(-3F, 7F, 1F, 0.15708F, 0F, 0.06981F));

        PartDefinition leftSkirt = rider.addOrReplaceChild("leftSkirt", CubeListBuilder.create()
                .texOffs(226, 0).addBox(-3F, 0F, -3F, 6F, 15F, 6F)
                .texOffs(160, 93).addBox(-2.5F, 16F, -5F, 5F, 6F, 7F)
                .texOffs(42, 57).addBox(-3.4F, 5F, -3.5F, 7F, 13F, 7F)
                .texOffs(176, 57).addBox(2F, 1F, -2F, 2F, 13F, 4F)
                .texOffs(16, 142).addBox(-2F, 13F, -4F, 3F, 6F, 2F),
                PartPose.offsetAndRotation(9F, -1F, 4F, 0.05236F, 0F, -0.12217F));

        leftSkirt.addOrReplaceChild("leftFold", CubeListBuilder.create()
                .texOffs(70, 93).addBox(-1F, 0F, -2F, 2F, 10F, 4F)
                .texOffs(210, 77).addBox(-1.3F, 1F, 1F, 3F, 12F, 3F)
                .texOffs(174, 120).addBox(-0.6F, 5F, 3F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(3F, 7F, 1F, 0.15708F, 0F, -0.06981F));

        rider.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(0, 132).addBox(-5F, 0F, -2F, 10F, 7F, 3F)
                .texOffs(26, 142).addBox(-2F, 0.2F, -3F, 4F, 6F, 2F)
                .texOffs(38, 142).addBox(-4.5F, 2F, -2.5F, 2F, 6F, 2F)
                .texOffs(46, 142).addBox(2.5F, 1F, -2.7F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -2F, -4F, -1.3439F, 0F, 0F));

        PartDefinition train = rider.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(88, 57).addBox(-7F, 0F, 0F, 14F, 16F, 3F)
                .texOffs(122, 57).addBox(-4F, 0.2F, 2F, 8F, 16F, 2F)
                .texOffs(48, 77).addBox(-8.4F, 2F, 0.8F, 4F, 13F, 3F)
                .texOffs(20, 93).addBox(-6.2F, 4F, 3.1F, 2F, 12F, 2F)
                .texOffs(48, 77).addBox(4.4F, 2F, 0.8F, 4F, 13F, 3F)
                .texOffs(20, 93).addBox(4.2F, 4F, 3.1F, 2F, 12F, 2F),
                PartPose.offsetAndRotation(0F, -10F, 3F, 0.68068F, 0F, 0F));

        PartDefinition fringe = train.addOrReplaceChild("fringe", CubeListBuilder.create()
                .texOffs(220, 107).addBox(-6F, 0F, -1F, 12F, 9F, 3F)
                .texOffs(0, 120).addBox(-3F, -0.1F, 1.5F, 6F, 10F, 2F)
                .texOffs(136, 142).addBox(-2.2F, 8F, 1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(0F, 15F, 1F, -0.59341F, 0F, 0F));

        fringe.addOrReplaceChild("rightTatter", CubeListBuilder.create()
                .texOffs(88, 107).addBox(-1.5F, -1F, 0F, 3F, 10F, 3F)
                .texOffs(32, 132).addBox(-0.8F, 3F, 2F, 2F, 8F, 2F)
                .texOffs(230, 132).addBox(-1F, 7F, 0.2F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-6F, 1F, 0F, 0.12217F, 0F, 0.17453F));

        fringe.addOrReplaceChild("leftTatter", CubeListBuilder.create()
                .texOffs(88, 107).addBox(-1.5F, -1F, 0F, 3F, 10F, 3F)
                .texOffs(16, 120).addBox(-0.8F, 3F, 2F, 2F, 10F, 2F)
                .texOffs(242, 142).addBox(-1F, 7F, 0.2F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(6F, 1F, 0F, 0.12217F, 0F, -0.17453F));

        PartDefinition waist = rider.addOrReplaceChild("waist", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition body = waist.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-6F, -16F, -4F, 12F, 16F, 8F)
                .texOffs(184, 93).addBox(-6.5F, -6F, -4.5F, 13F, 4F, 9F)
                .texOffs(186, 142).addBox(-2F, -5.9F, -5F, 4F, 4F, 2F)
                .texOffs(62, 77).addBox(-8F, -18F, -5F, 16F, 6F, 10F)
                .texOffs(160, 77).addBox(-7F, -19F, -5.5F, 14F, 4F, 11F)
                .texOffs(186, 142).addBox(-2F, -16.3F, -6F, 4F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-6.5F, -12F, -4F, 13F, 13F, 11F)
                .texOffs(0, 107).addBox(-5.5F, -14F, -5F, 11F, 3F, 10F)
                .texOffs(42, 107).addBox(-4.5F, -10F, -6F, 9F, 10F, 3F)
                .texOffs(198, 142).addBox(-6F, -12.5F, -7F, 12F, 2F, 4F)
                .texOffs(188, 57).addBox(-7F, -11F, -6.5F, 3F, 13F, 4F)
                .texOffs(188, 57).addBox(4F, -11F, -6.5F, 3F, 13F, 4F),
                PartPose.offsetAndRotation(0F, -17F, -1F, 0.12217F, -0.13963F, 0F));

        head.addOrReplaceChild("soul", CubeListBuilder.create()
                .texOffs(100, 142).addBox(-3F, -5F, -1F, 6F, 5F, 2F)
                .texOffs(116, 142).addBox(-2F, -9F, -0.6F, 2F, 5F, 2F)
                .texOffs(22, 150).addBox(1.2F, -7F, -0.5F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, -6F));

        PartDefinition rightSleeve = body.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
                .texOffs(114, 77).addBox(-3F, -1F, -3F, 6F, 10F, 6F),
                PartPose.offsetAndRotation(-8F, -15F, 0F, -0.68068F, 0F, 0.20944F));

        rightSleeve.addOrReplaceChild("elbow", CubeListBuilder.create()
                .texOffs(90, 120).addBox(-2.5F, -1F, -2.5F, 5F, 6F, 5F)
                .texOffs(0, 142).addBox(-2F, 4F, -2F, 4F, 4F, 4F)
                .texOffs(106, 150).addBox(1F, 5.2F, -2.6F, 2F, 2F, 2F)
                .texOffs(114, 150).addBox(-2F, 7.7F, -2.2F, 1F, 2F, 2F)
                .texOffs(42, 150).addBox(0.3F, 7.6F, -2.1F, 1F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.54105F, -1.13446F, -0.24435F));

        PartDefinition shoulder = body.addOrReplaceChild("shoulder", CubeListBuilder.create(),
                PartPose.offset(6F, -15F, -2F));

        PartDefinition leftSleeve = shoulder.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
                .texOffs(164, 107).addBox(0F, -3F, -3F, 10F, 6F, 6F)
                .texOffs(28, 93).addBox(7.1F, -3.5F, -3.5F, 3F, 7F, 7F)
                .texOffs(162, 132).addBox(10F, -2F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.4184F, 0.57653F, 0.68425F));

        PartDefinition scythe = leftSleeve.addOrReplaceChild("scythe", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -48F, -1F, 2F, 55F, 2F)
                .texOffs(30, 150).addBox(-1.5F, -44F, -1.5F, 3F, 2F, 3F)
                .texOffs(30, 150).addBox(-1.5F, -39F, -1.5F, 3F, 2F, 3F)
                .texOffs(30, 150).addBox(-1.5F, -10F, -1.5F, 3F, 2F, 3F)
                .texOffs(30, 150).addBox(-1.5F, 5.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(14.33042F, 11.78302F, -1.34534F, 0.30188F, -1.95744F, -0.4349F));

        scythe.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(48, 93).addBox(-2F, -3F, -4F, 4F, 7F, 7F)
                .texOffs(178, 132).addBox(-2.5F, -2F, -5F, 5F, 4F, 5F)
                .texOffs(202, 57).addBox(-1F, -3F, -15F, 2F, 6F, 11F)
                .texOffs(196, 107).addBox(-1F, -2F, -22F, 2F, 5F, 7F)
                .texOffs(198, 132).addBox(-1F, 0F, -27F, 2F, 4F, 5F)
                .texOffs(124, 142).addBox(-1F, 2F, -31F, 2F, 3F, 4F)
                .texOffs(230, 142).addBox(-1F, 4F, -35F, 2F, 2F, 4F)
                .texOffs(58, 150).addBox(-1F, 6F, -38F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -46F, 0F, 0.17453F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
