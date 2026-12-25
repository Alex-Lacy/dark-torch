package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BailiffModel extends EntityModel<LivingEntityRenderState> {
    public BailiffModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, -3F, -3.5F, 10F, 5F, 7F)
                .texOffs(34, 0).addBox(-5.45F, -2.1F, -4F, 11F, 2F, 8F)
                .texOffs(72, 0).addBox(-1.5F, -2.5F, -4.6F, 3F, 3F, 1F),
                PartPose.offset(0F, 10F, 0F));

        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.5F, -11F, -3F, 9F, 11F, 6F)
                .texOffs(110, 0).addBox(-6F, -12F, -4F, 12F, 4F, 8F)
                .texOffs(150, 0).addBox(-5F, -13F, -3.5F, 10F, 2F, 7F)
                .texOffs(184, 0).addBox(-2F, -9F, -4.1F, 4F, 8F, 1F)
                .texOffs(194, 0).addBox(-1.5F, -10F, -5F, 3F, 3F, 1F)
                .texOffs(202, 0).addBox(-4.7F, -8.9F, -3.6F, 3F, 9F, 1F)
                .texOffs(202, 0).addBox(1.7F, -8.9F, -3.6F, 3F, 9F, 1F),
                PartPose.offset(0F, -2F, 0F));

        PartDefinition train = torso.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(210, 0).addBox(-5.5F, 0F, 0F, 11F, 18F, 2F)
                .texOffs(236, 0).addBox(-2F, 0.2F, 1.1F, 4F, 20F, 1F),
                PartPose.offset(0F, -10F, 3.6F));

        PartDefinition mask = torso.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-3.5F, -8.2F, -3.2F, 7F, 9F, 6F)
                .texOffs(26, 21).addBox(-3F, -6F, -3.6F, 6F, 7F, 1F)
                .texOffs(40, 21).addBox(-0.5F, -8F, -4F, 1F, 3F, 1F)
                .texOffs(44, 21).addBox(-5.5F, -7.9F, -4.5F, 11F, 1F, 9F)
                .texOffs(84, 21).addBox(-4F, -10.1F, -3.5F, 8F, 2F, 7F)
                .texOffs(114, 21).addBox(-4.5F, -6.8F, -2F, 1F, 6F, 2F)
                .texOffs(114, 21).addBox(3.5F, -6.8F, -2F, 1F, 6F, 2F)
                .texOffs(120, 21).addBox(-4.5F, -9F, -4F, 9F, 1F, 8F),
                PartPose.offset(0F, -12F, -1F));

        PartDefinition rightLeg = hips.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(154, 21).addBox(-2.5F, 0F, -3F, 5F, 7F, 6F)
                .texOffs(176, 21).addBox(-2F, 1.15F, -3.6F, 4F, 6F, 1F),
                PartPose.offset(-2.9F, 0F, 0F));

        PartDefinition rightBoot = rightLeg.addOrReplaceChild("rightBoot", CubeListBuilder.create()
                .texOffs(186, 21).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(202, 21).addBox(-2.5F, 1F, -2.5F, 5F, 2F, 5F)
                .texOffs(222, 21).addBox(-2.5F, 4F, -5F, 5F, 3F, 8F)
                .texOffs(0, 36).addBox(-2.4F, 4.1F, -5.5F, 5F, 2F, 2F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition rightArm = torso.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(14, 36).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                .texOffs(30, 36).addBox(-3F, -2.3F, -3.1F, 6F, 4F, 6F)
                .texOffs(54, 36).addBox(-2.5F, 2F, -2.5F, 5F, 1F, 5F),
                PartPose.offset(-8F, -10F, 0F));

        PartDefinition rightFore = rightArm.addOrReplaceChild("rightFore", CubeListBuilder.create()
                .texOffs(186, 21).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(74, 36).addBox(-2.5F, 2F, -2.5F, 5F, 3F, 5F)
                .texOffs(54, 36).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition leftLeg = hips.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(154, 21).addBox(-2.5F, 0F, -3F, 5F, 7F, 6F)
                .texOffs(176, 21).addBox(-2F, 1.15F, -3.6F, 4F, 6F, 1F),
                PartPose.offset(2.9F, 0F, 0F));

        PartDefinition leftBoot = leftLeg.addOrReplaceChild("leftBoot", CubeListBuilder.create()
                .texOffs(186, 21).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(202, 21).addBox(-2.5F, 1F, -2.5F, 5F, 2F, 5F)
                .texOffs(222, 21).addBox(-2.5F, 4F, -5F, 5F, 3F, 8F)
                .texOffs(0, 36).addBox(-2.4F, 4.1F, -5.5F, 5F, 2F, 2F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition leftArm = torso.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(14, 36).addBox(-2F, -1F, -2F, 4F, 8F, 4F)
                .texOffs(30, 36).addBox(-3F, -2.3F, -3.1F, 6F, 4F, 6F)
                .texOffs(54, 36).addBox(-2.5F, 2F, -2.5F, 5F, 1F, 5F),
                PartPose.offset(8F, -10F, 0F));

        PartDefinition leftFore = leftArm.addOrReplaceChild("leftFore", CubeListBuilder.create()
                .texOffs(186, 21).addBox(-2F, 0F, -2F, 4F, 5F, 4F)
                .texOffs(74, 36).addBox(-2.5F, 2F, -2.5F, 5F, 3F, 5F)
                .texOffs(54, 36).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition grip = rightFore.addOrReplaceChild("grip", CubeListBuilder.create()
                .texOffs(94, 36).addBox(-2F, -1F, -2F, 4F, 4F, 4F)
                .texOffs(110, 36).addBox(1F, -0.5F, -2.5F, 2F, 2F, 3F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition cudgel = grip.addOrReplaceChild("cudgel", CubeListBuilder.create()
                .texOffs(120, 36).addBox(-1F, -1F, -13F, 2F, 2F, 18F)
                .texOffs(160, 36).addBox(-1.5F, -1.5F, 4F, 3F, 3F, 2F)
                .texOffs(170, 36).addBox(-2F, -2F, -16.1F, 4F, 4F, 9F)
                .texOffs(196, 36).addBox(-2.5F, -2.5F, -16.2F, 5F, 5F, 2F)
                .texOffs(196, 36).addBox(-2.5F, -2.5F, -9F, 5F, 5F, 2F)
                .texOffs(72, 0).addBox(-1.5F, -1.5F, -17F, 3F, 3F, 1F),
                PartPose.offset(0F, 1F, 0F));

        PartDefinition socket = leftFore.addOrReplaceChild("socket", CubeListBuilder.create()
                .texOffs(210, 36).addBox(-2.5F, -1F, -1.5F, 5F, 3F, 3F)
                .texOffs(226, 36).addBox(-1F, 0F, -1.7F, 2F, 1F, 1F),
                PartPose.offset(0F, 7F, 0F));

        PartDefinition swivel = socket.addOrReplaceChild("swivel", CubeListBuilder.create(),
                PartPose.offset(0F, 1F, 0F));

        PartDefinition tether = swivel.addOrReplaceChild("tether", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition link = root.addOrReplaceChild("link", CubeListBuilder.create()
                .texOffs(232, 36).addBox(-2F, -1.5F, -0.5F, 1F, 3F, 1F)
                .texOffs(232, 36).addBox(1F, -1.5F, -0.5F, 1F, 3F, 1F)
                .texOffs(236, 36).addBox(-2F, -2.5F, -0.5F, 4F, 1F, 1F)
                .texOffs(236, 36).addBox(-2F, 1.5F, -0.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition chain = tether.addOrReplaceChild("chain", CubeListBuilder.create()
                .texOffs(246, 36).addBox(-2F, -0.5F, -5.4F, 1F, 1F, 3F)
                .texOffs(246, 36).addBox(1F, -0.5F, -5.4F, 1F, 1F, 3F)
                .texOffs(236, 36).addBox(-2F, -0.5F, -2.4F, 4F, 1F, 1F)
                .texOffs(236, 36).addBox(-2F, -0.5F, -6.4F, 4F, 1F, 1F)
                .texOffs(246, 36).addBox(-0.5F, -2F, -8.9F, 1F, 1F, 3F)
                .texOffs(246, 36).addBox(-0.5F, 1F, -8.9F, 1F, 1F, 3F)
                .texOffs(0, 56).addBox(-0.5F, -2F, -5.9F, 1F, 4F, 1F)
                .texOffs(0, 56).addBox(-0.5F, -2F, -9.9F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition hand = tether.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(4, 56).addBox(-3F, -1F, -5F, 6F, 2F, 5F)
                .texOffs(26, 56).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F)
                .texOffs(40, 56).addBox(-1.5F, -2F, -4.5F, 3F, 2F, 3F)
                .texOffs(52, 56).addBox(-0.5F, -6F, -3.5F, 1F, 5F, 1F)
                .texOffs(56, 56).addBox(-2.5F, -1.6F, -5.1F, 5F, 1F, 1F)
                .texOffs(68, 56).addBox(-4.5F, -1.3F, -6F, 2F, 2F, 4F)
                .texOffs(80, 56).addBox(-2.8F, -1.4F, -8F, 1F, 2F, 3F)
                .texOffs(88, 56).addBox(-1.25F, -1.4F, -9F, 1F, 2F, 4F)
                .texOffs(88, 56).addBox(0.3F, -1.4F, -9F, 1F, 2F, 4F)
                .texOffs(80, 56).addBox(1.85F, -1.4F, -8F, 1F, 2F, 3F),
                PartPose.offset(0F, 0F, -9F));

        PartDefinition stake = root.addOrReplaceChild("stake", CubeListBuilder.create()
                .texOffs(98, 56).addBox(-2F, -15F, -1.9F, 4F, 14F, 4F)
                .texOffs(114, 56).addBox(-3F, -16F, -3.1F, 6F, 3F, 6F)
                .texOffs(54, 36).addBox(-2.5F, -13.1F, -2.5F, 5F, 1F, 5F)
                .texOffs(138, 56).addBox(-4F, -2.05F, -4F, 8F, 2F, 8F),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition nailed = stake.addOrReplaceChild("nailed", CubeListBuilder.create()
                .texOffs(170, 56).addBox(-3F, 0F, -1F, 6F, 5F, 2F)
                .texOffs(186, 56).addBox(-2.5F, -1F, -1.5F, 5F, 2F, 3F)
                .texOffs(202, 56).addBox(-1.5F, 1.5F, -2F, 3F, 3F, 2F)
                .texOffs(212, 56).addBox(-0.5F, 2.5F, -6F, 1F, 1F, 5F)
                .texOffs(56, 56).addBox(-2.5F, 4.1F, -1.6F, 5F, 1F, 1F)
                .texOffs(224, 56).addBox(-4.5F, 2F, -1.3F, 2F, 4F, 2F)
                .texOffs(232, 56).addBox(-2.8F, 5F, -1.4F, 1F, 3F, 2F)
                .texOffs(238, 56).addBox(-1.25F, 5F, -1.4F, 1F, 4F, 2F)
                .texOffs(238, 56).addBox(0.3F, 5F, -1.4F, 1F, 4F, 2F)
                .texOffs(232, 56).addBox(1.85F, 5F, -1.4F, 1F, 3F, 2F),
                PartPose.offset(0F, -11.1F, -3F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
