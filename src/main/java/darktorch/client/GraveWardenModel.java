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
                .texOffs(84, 57).addBox(-7.5F, -6F, -7F, 15F, 6F, 14F)
                .texOffs(0, 81).addBox(-7F, -4.8F, 8F, 14F, 8F, 10F)
                .texOffs(52, 99).addBox(-6F, -4F, -16F, 12F, 9F, 6F)
                .texOffs(232, 128).addBox(-3.5F, -1F, -17F, 7F, 7F, 2F)
                .texOffs(154, 149).addBox(-1.5F, 1F, -17.5F, 3F, 3F, 1F)
                .texOffs(48, 81).addBox(-3F, -0.7F, -11.25F, 6F, 6F, 11F)
                .texOffs(122, 81).addBox(-2F, 6F, -13F, 4F, 2F, 14F)
                .texOffs(104, 149).addBox(-8.1F, -3.6F, -11F, 6F, 3F, 2F)
                .texOffs(112, 128).addBox(-8.2F, -2F, -10.85F, 2F, 8F, 2F)
                .texOffs(162, 149).addBox(-7.5F, 5F, -10.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(-8.1F, -3.29F, -8F, 6F, 3F, 2F)
                .texOffs(0, 140).addBox(-8.2F, -1.69F, -7.85F, 2F, 7F, 2F)
                .texOffs(162, 149).addBox(-7.5F, 4.32F, -7.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(-8.1F, -2.98F, -5F, 6F, 3F, 2F)
                .texOffs(106, 140).addBox(-8.2F, -1.38F, -4.85F, 2F, 6F, 2F)
                .texOffs(162, 149).addBox(-7.5F, 3.64F, -4.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(-8.1F, -2.67F, -2F, 6F, 3F, 2F)
                .texOffs(158, 140).addBox(-8.2F, -1.07F, -1.85F, 2F, 5F, 2F)
                .texOffs(162, 149).addBox(-7.5F, 2.96F, -1.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(-8.1F, -2.36F, 1F, 6F, 3F, 2F)
                .texOffs(214, 140).addBox(-8.2F, -0.76F, 1.15F, 2F, 4F, 2F)
                .texOffs(162, 149).addBox(-7.5F, 2.28F, 1.3F, 6F, 2F, 2F)
                .texOffs(88, 99).addBox(-8F, -3.9F, 9F, 6F, 7F, 8F)
                .texOffs(8, 140).addBox(-8.1F, -4F, 12F, 2F, 5F, 4F)
                .texOffs(104, 149).addBox(2.1F, -3.6F, -11F, 6F, 3F, 2F)
                .texOffs(112, 128).addBox(6.2F, -2F, -10.85F, 2F, 8F, 2F)
                .texOffs(162, 149).addBox(1.5F, 5F, -10.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(2.1F, -3.29F, -8F, 6F, 3F, 2F)
                .texOffs(0, 140).addBox(6.2F, -1.69F, -7.85F, 2F, 7F, 2F)
                .texOffs(162, 149).addBox(1.5F, 4.32F, -7.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(2.1F, -2.98F, -5F, 6F, 3F, 2F)
                .texOffs(106, 140).addBox(6.2F, -1.38F, -4.85F, 2F, 6F, 2F)
                .texOffs(162, 149).addBox(1.5F, 3.64F, -4.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(2.1F, -2.67F, -2F, 6F, 3F, 2F)
                .texOffs(158, 140).addBox(6.2F, -1.07F, -1.85F, 2F, 5F, 2F)
                .texOffs(162, 149).addBox(1.5F, 2.96F, -1.7F, 6F, 2F, 2F)
                .texOffs(104, 149).addBox(2.1F, -2.36F, 1F, 6F, 3F, 2F)
                .texOffs(214, 140).addBox(6.2F, -0.76F, 1.15F, 2F, 4F, 2F)
                .texOffs(162, 149).addBox(1.5F, 2.28F, 1.3F, 6F, 2F, 2F)
                .texOffs(88, 99).addBox(2F, -3.9F, 9F, 6F, 7F, 8F)
                .texOffs(8, 140).addBox(6.1F, -4F, 12F, 2F, 5F, 4F),
                PartPose.offset(0F, 0F, -13F));

        PartDefinition rightHind = horse.addOrReplaceChild("rightHind", CubeListBuilder.create()
                .texOffs(50, 128).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(164, 115).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(114, 140).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-5.75F, 0F, 13F, -0.27925F, 0F, 0F));

        PartDefinition rightHindShin = rightHind.addOrReplaceChild("rightHindShin", CubeListBuilder.create()
                .texOffs(130, 140).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(176, 115).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(166, 140).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.5236F, 0F, 0F));

        rightHindShin.addOrReplaceChild("rightHindHoof", CubeListBuilder.create()
                .texOffs(120, 128).addBox(-2F, 0F, -3F, 4F, 5F, 5F)
                .texOffs(120, 149).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(222, 140).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(238, 140).addBox(-2.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.24435F, 0F, 0F));

        PartDefinition rightFore = horse.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(50, 128).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(164, 115).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(114, 140).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-5.75F, 0F, -13F, 0.08727F, 0F, 0F));

        PartDefinition rightForeShin = rightFore.addOrReplaceChild("rightForeShin", CubeListBuilder.create()
                .texOffs(130, 140).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(176, 115).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(166, 140).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.17453F, 0F, 0F));

        rightForeShin.addOrReplaceChild("rightForeHoof", CubeListBuilder.create()
                .texOffs(20, 140).addBox(-2F, 0F, -3F, 4F, 4F, 5F)
                .texOffs(120, 149).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(222, 140).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(238, 140).addBox(-2.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.08727F, 0F, 0F));

        PartDefinition leftHind = horse.addOrReplaceChild("leftHind", CubeListBuilder.create()
                .texOffs(50, 128).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(164, 115).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(114, 140).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(5.75F, 0F, 13F, -0.27925F, 0F, 0F));

        PartDefinition leftHindShin = leftHind.addOrReplaceChild("leftHindShin", CubeListBuilder.create()
                .texOffs(130, 140).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(176, 115).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(166, 140).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.5236F, 0F, 0F));

        leftHindShin.addOrReplaceChild("leftHindHoof", CubeListBuilder.create()
                .texOffs(120, 128).addBox(-2F, 0F, -3F, 4F, 5F, 5F)
                .texOffs(120, 149).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(222, 140).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(238, 140).addBox(0.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.24435F, 0F, 0F));

        PartDefinition leftFore = horse.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(50, 128).addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F)
                .texOffs(164, 115).addBox(-1.5F, 3F, -1.5F, 3F, 9F, 3F)
                .texOffs(114, 140).addBox(-2F, 5F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(5.75F, 0F, -13F, 0.08727F, 0F, 0F));

        PartDefinition leftForeShin = leftFore.addOrReplaceChild("leftForeShin", CubeListBuilder.create()
                .texOffs(130, 140).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(176, 115).addBox(-1F, 2F, -1F, 2F, 10F, 2F)
                .texOffs(166, 140).addBox(-1.5F, 8.2F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, 11F, 0F, -0.17453F, 0F, 0F));

        leftForeShin.addOrReplaceChild("leftForeHoof", CubeListBuilder.create()
                .texOffs(20, 140).addBox(-2F, 0F, -3F, 4F, 4F, 5F)
                .texOffs(120, 149).addBox(-1.5F, 0.5F, -3.2F, 3F, 1F, 4F)
                .texOffs(222, 140).addBox(-2F, -2F, -1.5F, 4F, 2F, 4F)
                .texOffs(238, 140).addBox(0.6F, -4F, 1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.08727F, 0F, 0F));

        horse.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(70, 128).addBox(-2.5F, 0F, -2F, 5F, 6F, 5F)
                .texOffs(226, 57).addBox(-2F, 5F, -0.8F, 4F, 14F, 5F)
                .texOffs(198, 99).addBox(-3F, 8F, 0.2F, 2F, 12F, 2F)
                .texOffs(184, 115).addBox(1F, 13F, 0.5F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(0F, -4F, 16F, 0.27925F, 0F, 0F));

        PartDefinition neck = horse.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(154, 0).addBox(-2.5F, -16F, -3F, 5F, 18F, 6F)
                .texOffs(0, 115).addBox(-3.5F, -10F, -3.5F, 7F, 6F, 7F),
                PartPose.offsetAndRotation(0F, -2F, -12F, 0.45379F, 0F, 0F));

        neck.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(142, 57).addBox(-3F, -14F, -1F, 6F, 15F, 5F)
                .texOffs(38, 140).addBox(-1.5F, -16F, 2F, 3F, 3F, 6F)
                .texOffs(90, 128).addBox(-1.5F, -12F, 2F, 3F, 3F, 8F)
                .texOffs(38, 140).addBox(-1.5F, -8F, 2F, 3F, 3F, 6F)
                .texOffs(90, 128).addBox(-1.5F, -4F, 2F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, -3F, 3F, 0.20944F, 0F, 0F));

        neck.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(164, 57).addBox(-4.5F, -5F, -7F, 9F, 10F, 10F)
                .texOffs(116, 99).addBox(-3.5F, -3F, -15F, 7F, 6F, 9F)
                .texOffs(138, 128).addBox(-3F, 2F, -14.2F, 6F, 2F, 8F)
                .texOffs(192, 115).addBox(-3.5F, 3.5F, -14.5F, 7F, 2F, 10F)
                .texOffs(166, 128).addBox(-4F, -3.5F, -13F, 8F, 7F, 3F)
                .texOffs(0, 149).addBox(-5F, -4F, -9F, 10F, 2F, 4F)
                .texOffs(188, 128).addBox(-5.5F, -1.9F, -8.9F, 3F, 4F, 6F)
                .texOffs(28, 149).addBox(-5.55F, -1.6F, -9.2F, 2F, 2F, 4F)
                .texOffs(188, 149).addBox(-3F, -2F, -15.2F, 2F, 2F, 1F)
                .texOffs(158, 140).addBox(-4F, -9F, 0F, 2F, 5F, 2F)
                .texOffs(40, 149).addBox(-5F, 1F, -11.8F, 2F, 4F, 2F)
                .texOffs(188, 128).addBox(2.5F, -1.9F, -8.9F, 3F, 4F, 6F)
                .texOffs(28, 149).addBox(3.55F, -1.6F, -9.2F, 2F, 2F, 4F)
                .texOffs(188, 149).addBox(1F, -2F, -15.2F, 2F, 2F, 1F)
                .texOffs(158, 140).addBox(2F, -9F, 0F, 2F, 5F, 2F)
                .texOffs(40, 149).addBox(3F, 1F, -11.8F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -15F, 0F, 0.15708F, 0F, 0F));

        PartDefinition rider = mount.addOrReplaceChild("rider", CubeListBuilder.create()
                .texOffs(158, 81).addBox(-7F, -4F, -5F, 14F, 6F, 10F),
                PartPose.offset(0F, -6F, -13F));

        rider.addOrReplaceChild("rightSkirt", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.5F, 0F, -5F, 7F, 19F, 10F)
                .texOffs(28, 115).addBox(-2.5F, 17F, -7F, 5F, 5F, 8F)
                .texOffs(68, 57).addBox(-4F, 1F, -4F, 2F, 15F, 6F),
                PartPose.offsetAndRotation(-9F, -1F, 3F, -0.24435F, 0F, 0.10472F));

        rider.addOrReplaceChild("leftSkirt", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.5F, 0F, -5F, 7F, 19F, 10F)
                .texOffs(28, 115).addBox(-2.5F, 17F, -7F, 5F, 5F, 8F)
                .texOffs(68, 57).addBox(2F, 1F, -4F, 2F, 15F, 6F),
                PartPose.offsetAndRotation(9F, -1F, 3F, -0.24435F, 0F, -0.10472F));

        rider.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(206, 128).addBox(-5F, 0F, -2F, 10F, 7F, 3F)
                .texOffs(146, 140).addBox(-2F, 0.2F, -3F, 4F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -2F, -4F, -1.3439F, 0F, 0F));

        rider.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-8.5F, 0F, 0F, 17F, 24F, 3F)
                .texOffs(48, 57).addBox(-4F, 1F, 2F, 8F, 21F, 2F),
                PartPose.offsetAndRotation(0F, -10F, 3F, 0.68068F, 0F, 0F));

        PartDefinition body = rider.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(176, 0).addBox(-6F, -16F, -4F, 12F, 16F, 8F)
                .texOffs(54, 115).addBox(-6.5F, -6F, -4.5F, 13F, 4F, 9F)
                .texOffs(48, 149).addBox(-2F, -5.9F, -5F, 4F, 4F, 2F)
                .texOffs(0, 99).addBox(-8F, -18F, -5F, 16F, 6F, 10F)
                .texOffs(148, 99).addBox(-7F, -19F, -5.5F, 14F, 4F, 11F)
                .texOffs(48, 149).addBox(-2F, -16.3F, -6F, 4F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-6.5F, -12F, -4F, 13F, 13F, 11F)
                .texOffs(98, 115).addBox(-5.5F, -14F, -5F, 11F, 3F, 10F)
                .texOffs(140, 115).addBox(-4.5F, -10F, -6F, 9F, 10F, 3F)
                .texOffs(60, 149).addBox(-6F, -12.5F, -7F, 12F, 2F, 4F)
                .texOffs(82, 81).addBox(-7F, -11F, -6.5F, 3F, 13F, 4F)
                .texOffs(82, 81).addBox(4F, -11F, -6.5F, 3F, 13F, 4F),
                PartPose.offsetAndRotation(0F, -17F, -1F, 0.12217F, -0.13963F, 0F));

        head.addOrReplaceChild("soul", CubeListBuilder.create()
                .texOffs(178, 140).addBox(-3F, -5F, -1F, 6F, 5F, 2F)
                .texOffs(194, 140).addBox(-2F, -9F, -0.6F, 2F, 5F, 2F)
                .texOffs(134, 149).addBox(1.2F, -7F, -0.5F, 2F, 3F, 2F),
                PartPose.offset(0F, 0F, -6F));

        body.addOrReplaceChild("rightSleeve", CubeListBuilder.create()
                .texOffs(202, 57).addBox(-3F, -1F, -3F, 6F, 14F, 6F)
                .texOffs(56, 140).addBox(-2F, 11F, -4F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(-8F, -15F, 0F, -0.41888F, 0F, 0.15708F));

        PartDefinition leftSleeve = body.addOrReplaceChild("leftSleeve", CubeListBuilder.create()
                .texOffs(0, 128).addBox(0F, -3F, -3F, 10F, 6F, 6F)
                .texOffs(206, 99).addBox(7.1F, -3.5F, -3.5F, 3F, 7F, 7F)
                .texOffs(56, 140).addBox(10F, -2F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(6F, -15F, -2F, 0F, 0.24435F, 0.55851F));

        PartDefinition scythe = leftSleeve.addOrReplaceChild("scythe", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -48F, -1F, 2F, 55F, 2F)
                .texOffs(142, 149).addBox(-1.5F, -44F, -1.5F, 3F, 2F, 3F)
                .texOffs(142, 149).addBox(-1.5F, -39F, -1.5F, 3F, 2F, 3F)
                .texOffs(142, 149).addBox(-1.5F, -10F, -1.5F, 3F, 2F, 3F)
                .texOffs(142, 149).addBox(-1.5F, 5.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(12F, 0F, 0F, 0F, -0.24435F, 0.20944F));

        scythe.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(226, 99).addBox(-2F, -3F, -4F, 4F, 7F, 7F)
                .texOffs(72, 140).addBox(-2.5F, -2F, -5F, 5F, 4F, 5F)
                .texOffs(96, 81).addBox(-1F, -3F, -15F, 2F, 6F, 11F)
                .texOffs(32, 128).addBox(-1F, -2F, -22F, 2F, 5F, 7F)
                .texOffs(92, 140).addBox(-1F, 0F, -27F, 2F, 4F, 5F)
                .texOffs(202, 140).addBox(-1F, 2F, -31F, 2F, 3F, 4F)
                .texOffs(92, 149).addBox(-1F, 4F, -35F, 2F, 2F, 4F)
                .texOffs(178, 149).addBox(-1F, 6F, -38F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, -46F, 0F, 0.64577F, 1.11701F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
