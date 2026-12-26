package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WhiteKnightModel extends EntityModel<LivingEntityRenderState> {
    public WhiteKnightModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition horse = root.addOrReplaceChild("horse", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8F, -8F, -16F, 16F, 15F, 32F) // coat
            .texOffs(0, 47).addBox(-7F, -6F, -18F, 14F, 14F, 10F) // coat
            .texOffs(48, 47).addBox(-7F, -7.4F, 8.5F, 14F, 14F, 9F) // coat
            .texOffs(96, 0).addBox(-8.5F, -8.5F, -5.5F, 17F, 13F, 19F) // cloth
            .texOffs(76, 90).addBox(-7.5F, -10F, -5.2F, 15F, 4F, 13F) // leather
            .texOffs(110, 174).addBox(-7F, -11F, 5.5F, 14F, 3F, 3F) // gold
            .texOffs(136, 71).addBox(-8.5F, -7.3F, -10.5F, 17F, 15F, 3F) // strap
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition neck = horse.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(168, 0).addBox(-4.5F, -17F, -5.5F, 9F, 19F, 11F) // coat
            .texOffs(138, 47).addBox(-3F, -18F, 4F, 6F, 18F, 4F) // mane
            .texOffs(134, 108).addBox(-5.5F, -8F, -6F, 11F, 3F, 12F) // strap
            , PartPose.offsetAndRotation(0F, -3F, -12F, 0.50615F, 0F, 0F));

        neck.addOrReplaceChild("poll", CubeListBuilder.create()
            .texOffs(94, 47).addBox(-5F, -5F, -9F, 10F, 11F, 12F) // coat
            .texOffs(176, 71).addBox(-4F, -2.4F, -16F, 8F, 8F, 10F) // muzzle
            .texOffs(180, 139).addBox(-4.5F, -2.5F, -13F, 9F, 9F, 2F) // strap
            .texOffs(62, 139).addBox(-5.5F, -5.5F, -8.5F, 11F, 3F, 9F) // brow
            .texOffs(118, 153).addBox(-2.5F, -6F, -11F, 5F, 2F, 8F) // enamel
            .texOffs(176, 174).addBox(-1.5F, -6.6F, -10.5F, 3F, 2F, 3F) // gem
            .texOffs(244, 108).addBox(-4F, -10F, -1.5F, 2F, 6F, 3F) // ear
            .texOffs(244, 153).addBox(-5.5F, -2F, -9.3F, 1F, 3F, 4F) // eye
            .texOffs(144, 174).addBox(-6F, 2F, -5.5F, 2F, 3F, 3F) // gold
            .texOffs(246, 139).addBox(2F, -10F, -1.5F, 2F, 6F, 3F) // ear
            .texOffs(242, 164).addBox(4.5F, -2F, -9.3F, 1F, 3F, 4F) // eye
            .texOffs(154, 174).addBox(4F, 2F, -5.5F, 2F, 3F, 3F) // gold
            , PartPose.offsetAndRotation(0F, -15F, 0F, -0.06981F, 0F, 0F));

        horse.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(212, 71).addBox(-2.5F, -1F, -1.5F, 5F, 13F, 5F) // mane
            .texOffs(232, 71).addBox(-3F, 11F, -1F, 6F, 11F, 6F) // mane
            .texOffs(26, 174).addBox(-3F, 6F, -2F, 6F, 2F, 6F) // gold
            , PartPose.offsetAndRotation(0F, -5F, 16F, 0.38397F, 0F, 0F));

        PartDefinition foreL = horse.addOrReplaceChild("foreL", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-2.5F, -3F, -3F, 5F, 13F, 6F) // coat
            .texOffs(144, 153).addBox(-3F, 6F, -3.5F, 6F, 3F, 7F) // strap
            , PartPose.offsetAndRotation(5F, 2F, -12F, 0F, 0F, 0F));

        foreL.addOrReplaceChild("foreLShin", CubeListBuilder.create()
            .texOffs(180, 108).addBox(-2F, 0F, -2F, 4F, 11F, 4F) // coat
            .texOffs(170, 153).addBox(-3F, 6.8F, -3F, 6F, 4F, 6F) // mane
            .texOffs(128, 164).addBox(-2.5F, 10F, -3.5F, 5F, 3F, 6F) // hoof
            , PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        PartDefinition foreR = horse.addOrReplaceChild("foreR", CubeListBuilder.create()
            .texOffs(22, 71).addBox(-2.5F, -3F, -3F, 5F, 13F, 6F) // coat
            .texOffs(194, 153).addBox(-3F, 6F, -3.5F, 6F, 3F, 7F) // strap
            , PartPose.offsetAndRotation(-5F, 2F, -12F, 0F, 0F, 0F));

        foreR.addOrReplaceChild("foreRShin", CubeListBuilder.create()
            .texOffs(196, 108).addBox(-2F, 0F, -2F, 4F, 11F, 4F) // coat
            .texOffs(220, 153).addBox(-3F, 6.8F, -3F, 6F, 4F, 6F) // mane
            .texOffs(150, 164).addBox(-2.5F, 10F, -3.5F, 5F, 3F, 6F) // hoof
            , PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        PartDefinition hindL = horse.addOrReplaceChild("hindL", CubeListBuilder.create()
            .texOffs(44, 71).addBox(-2.5F, -3F, -3F, 5F, 13F, 6F) // coat
            .texOffs(0, 164).addBox(-3F, 6F, -3.5F, 6F, 3F, 7F) // strap
            , PartPose.offsetAndRotation(5F, 2F, 12F, 0F, 0F, 0F));

        hindL.addOrReplaceChild("hindLShin", CubeListBuilder.create()
            .texOffs(212, 108).addBox(-2F, 0F, -2F, 4F, 11F, 4F) // coat
            .texOffs(26, 164).addBox(-3F, 6.8F, -3F, 6F, 4F, 6F) // mane
            .texOffs(172, 164).addBox(-2.5F, 10F, -3.5F, 5F, 3F, 6F) // hoof
            , PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        PartDefinition hindR = horse.addOrReplaceChild("hindR", CubeListBuilder.create()
            .texOffs(66, 71).addBox(-2.5F, -3F, -3F, 5F, 13F, 6F) // coat
            .texOffs(50, 164).addBox(-3F, 6F, -3.5F, 6F, 3F, 7F) // strap
            , PartPose.offsetAndRotation(-5F, 2F, 12F, 0F, 0F, 0F));

        hindR.addOrReplaceChild("hindRShin", CubeListBuilder.create()
            .texOffs(228, 108).addBox(-2F, 0F, -2F, 4F, 11F, 4F) // coat
            .texOffs(76, 164).addBox(-3F, 6.8F, -3F, 6F, 4F, 6F) // mane
            .texOffs(194, 164).addBox(-2.5F, 10F, -3.5F, 5F, 3F, 6F) // hoof
            , PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));

        PartDefinition rider = horse.addOrReplaceChild("rider", CubeListBuilder.create()
            .texOffs(0, 108).addBox(-6F, -5.1F, -4F, 12F, 8F, 8F) // mail
            , PartPose.offsetAndRotation(0F, -10F, 1F, 0F, 0F, 0F));

        PartDefinition leftLeg = rider.addOrReplaceChild("leftLeg", CubeListBuilder.create()
            .texOffs(220, 90).addBox(-1.5F, 0F, -3F, 5F, 10F, 6F) // mail
            .texOffs(202, 139).addBox(-1F, 6F, -4.5F, 6F, 6F, 5F) // knee
            , PartPose.offsetAndRotation(8F, -2F, 0F, -0.55851F, 0F, 0F));

        leftLeg.addOrReplaceChild("leftBoot", CubeListBuilder.create()
            .texOffs(78, 124).addBox(-2F, 0F, -2.5F, 4F, 9F, 5F) // steel
            .texOffs(102, 139).addBox(-2.5F, 7F, -5F, 5F, 4F, 8F) // leather
            .texOffs(216, 164).addBox(-3F, 10F, -5.5F, 6F, 2F, 7F) // gold
            , PartPose.offsetAndRotation(2F, 10F, 0F, 0.76794F, 0F, 0F));

        PartDefinition rightLeg = rider.addOrReplaceChild("rightLeg", CubeListBuilder.create()
            .texOffs(40, 108).addBox(-3.5F, 0F, -3F, 5F, 10F, 6F) // mail
            .texOffs(224, 139).addBox(-5F, 6F, -4.5F, 6F, 6F, 5F) // knee
            , PartPose.offsetAndRotation(-8F, -2F, 0F, -0.55851F, 0F, 0F));

        rightLeg.addOrReplaceChild("rightBoot", CubeListBuilder.create()
            .texOffs(96, 124).addBox(-2F, 0F, -2.5F, 4F, 9F, 5F) // steel
            .texOffs(128, 139).addBox(-2.5F, 7F, -5F, 5F, 4F, 8F) // leather
            .texOffs(0, 174).addBox(-3F, 10F, -5.5F, 6F, 2F, 7F) // gold
            , PartPose.offsetAndRotation(-2F, 10F, 0F, 0.76794F, 0F, 0F));

        PartDefinition chest = rider.addOrReplaceChild("chest", CubeListBuilder.create()
            .texOffs(158, 47).addBox(-6.5F, -12F, -4.5F, 13F, 12F, 9F) // enamel
            .texOffs(114, 124).addBox(-7F, -3F, -5F, 14F, 4F, 10F) // steel
            .texOffs(188, 174).addBox(-2F, -2.2F, -6F, 4F, 3F, 2F) // gold
            .texOffs(0, 124).addBox(-7F, -14F, -5.5F, 14F, 4F, 11F) // collar
            .texOffs(62, 108).addBox(-6F, -11.8F, 4.2F, 12F, 14F, 2F) // cloth
            , PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));

        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(132, 90).addBox(-4F, -8F, -5F, 8F, 9F, 8F) // face
            .texOffs(200, 174).addBox(-1F, -4F, -6F, 2F, 3F, 2F) // nose
            .texOffs(164, 90).addBox(-5.5F, -9.4F, -2.5F, 11F, 10F, 7F) // steel
            .texOffs(88, 71).addBox(-6F, -11F, -6F, 12F, 7F, 12F) // helmet
            .texOffs(162, 124).addBox(-6.5F, -6F, -7.2F, 13F, 1F, 13F) // gold
            .texOffs(0, 153).addBox(-4F, -12F, -4.5F, 8F, 2F, 9F) // enamel
            .texOffs(164, 174).addBox(-1.5F, -14F, -0.5F, 3F, 3F, 3F) // gold
            , PartPose.offsetAndRotation(0F, -13F, 0F, 0F, 0F, 0F));

        head.addOrReplaceChild("plume", CubeListBuilder.create()
            .texOffs(50, 124).addBox(-2F, -5F, -2F, 4F, 5F, 10F) // mane
            .texOffs(242, 90).addBox(-1.5F, -4F, 7F, 3F, 8F, 4F) // mane
            , PartPose.offsetAndRotation(0F, -13F, 1F, -0.24435F, 0F, 0F));

        PartDefinition leftArm = chest.addOrReplaceChild("leftArm", CubeListBuilder.create()
            .texOffs(90, 108).addBox(-1.5F, -1F, -3F, 5F, 10F, 6F) // mail
            .texOffs(0, 90).addBox(-3F, -4.2F, -5.8F, 8F, 7F, 11F) // enamel
            .texOffs(214, 124).addBox(-3.5F, 2F, -6F, 9F, 2F, 12F) // gold
            .texOffs(34, 153).addBox(-2.5F, 4F, -4F, 7F, 3F, 8F) // steel
            , PartPose.offsetAndRotation(8F, -10F, 0F, 0F, 0F, 0F));

        PartDefinition rightArm = chest.addOrReplaceChild("rightArm", CubeListBuilder.create()
            .texOffs(112, 108).addBox(-3.5F, -1F, -3F, 5F, 10F, 6F) // mail
            .texOffs(38, 90).addBox(-5F, -4.2F, -5.8F, 8F, 7F, 11F) // enamel
            .texOffs(0, 139).addBox(-5.5F, 2F, -6F, 9F, 2F, 12F) // gold
            .texOffs(64, 153).addBox(-4.5F, 4F, -4F, 7F, 3F, 8F) // steel
            , PartPose.offsetAndRotation(-8F, -10F, 0F, 0F, 0F, 0F));

        rightArm.addOrReplaceChild("rein", CubeListBuilder.create()
            .texOffs(42, 139).addBox(-2.5F, -1F, -2.5F, 5F, 9F, 5F) // steel
            .texOffs(94, 153).addBox(-3F, 7F, -3F, 6F, 5F, 6F) // leather
            , PartPose.offsetAndRotation(-1.4F, 6F, -1F, -1.58825F, 0F, 0F));

        leftArm.addOrReplaceChild("shield", CubeListBuilder.create()
            .texOffs(214, 47).addBox(-9F, -9F, -1F, 18F, 18F, 2F) // disc
            , PartPose.offsetAndRotation(8F, 5F, 4F, 0F, -1.06465F, 0F));

        PartDefinition bracer = leftArm.addOrReplaceChild("bracer", CubeListBuilder.create()
            .texOffs(200, 90).addBox(-2.5F, -1F, -2.5F, 5F, 12F, 5F) // steel
            .texOffs(50, 174).addBox(-3F, 8F, -3F, 6F, 2F, 6F) // gold
            , PartPose.offsetAndRotation(5.4F, 7F, -2F, -1.5708F, 0F, 0F));

        PartDefinition cuff = bracer.addOrReplaceChild("cuff", CubeListBuilder.create()
            , PartPose.offsetAndRotation(0F, 13F, 0F, 1.5708F, 0F, 0F));

        PartDefinition wrist = cuff.addOrReplaceChild("wrist", CubeListBuilder.create()
            .texOffs(154, 139).addBox(-3.5F, -3F, -3F, 7F, 6F, 6F) // glove
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition lance = wrist.addOrReplaceChild("lance", CubeListBuilder.create()
            .texOffs(220, 0).addBox(-2F, -24F, -2F, 4F, 21F, 4F) // shaft
            .texOffs(100, 164).addBox(-3.5F, -6.3F, -3.5F, 7F, 3F, 7F) // gold
            .texOffs(74, 174).addBox(-2.5F, -25F, -2.5F, 5F, 3F, 5F) // gold
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        lance.addOrReplaceChild("butt", CubeListBuilder.create()
            .texOffs(202, 47).addBox(-1.5F, 2F, -1.5F, 3F, 18F, 3F) // leather
            .texOffs(94, 174).addBox(-2F, 18F, -2F, 4F, 4F, 4F) // gold
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition slide = lance.addOrReplaceChild("slide", CubeListBuilder.create()
            .texOffs(208, 0).addBox(-1.5F, -26F, -1.5F, 3F, 23F, 3F) // shaft
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        PartDefinition middle = slide.addOrReplaceChild("middle", CubeListBuilder.create()
            .texOffs(236, 0).addBox(-1F, -26.5F, -1F, 2F, 23F, 2F) // shaft
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        middle.addOrReplaceChild("spike", CubeListBuilder.create()
            .texOffs(244, 0).addBox(-0.5F, -27F, -0.5F, 1F, 23F, 1F) // steel
            .texOffs(248, 0).addBox(-1F, -33F, -1F, 2F, 6F, 2F) // gem
            , PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
