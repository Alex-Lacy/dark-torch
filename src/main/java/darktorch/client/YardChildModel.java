// Written by tools/sculpt.py from tools/creatures/garden_yard_child.py. Change that, not this.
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

/** A plain stone child, not finished yet. Which parts of her show is up to her yard. */
public class YardChildModel extends EntityModel<LivingEntityRenderState> {
    public YardChildModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hips = body.addOrReplaceChild("hips",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        hips.addOrReplaceChild("hips_bulk",
                CubeListBuilder.create()
                        .texOffs(134, 135).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition chestBulk = chest.addOrReplaceChild("chest_bulk",
                CubeListBuilder.create()
                        .texOffs(112, 126).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(74, 150).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(130, 126).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 38).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(28, 116).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(86, 150).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(62, 163).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(108, 150).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(230, 169).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(70, 163).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(120, 150).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(236, 169).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(132, 150).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(214, 191).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(144, 150).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(222, 191).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(0, 182).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(78, 163).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(156, 150).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(164, 150).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(172, 150).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(22, 105).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(102, 20).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(122, 20).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(214, 54).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(58, 116).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(106, 163).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(118, 163).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(244, 126).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(154, 135).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(130, 163).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(28, 182).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(142, 163).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(180, 150).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(188, 150).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(196, 150).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(92, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(50, 105).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(170, 163).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(188, 163).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(200, 163).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(162, 135).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(172, 135).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(212, 163).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(148, 126).addBox(-4F, -7F, -3.54F, 8F, 7F, 1F)
                        .texOffs(56, 182).addBox(-2F, -2F, -3.9F, 4F, 2F, 1F, new CubeDeformation(-0.34F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(114, 38).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(204, 150).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(0, 174).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(180, 135).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(192, 135).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(204, 135).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(216, 135).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(224, 163).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(66, 182).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(232, 163).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(70, 182).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.90757F));
        PartDefinition bucket = head.addOrReplaceChild("bucket",
                CubeListBuilder.create()
                        .texOffs(190, 68).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(0, 81).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                        .texOffs(0, 68).addBox(-5.5F, -6F, -5.5F, 11F, 2F, 11F)
                        .texOffs(44, 68).addBox(-6F, -7F, -6F, 12F, 1F, 12F)
                        .texOffs(40, 81).addBox(-5.5F, -5F, -5.5F, 11F, 1F, 11F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0.069813F));
        bucket.addOrReplaceChild("bucket_handle",
                CubeListBuilder.create()
                        .texOffs(226, 150).addBox(-8.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(74, 182).addBox(-7.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(78, 182).addBox(-6.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(230, 150).addBox(7.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(82, 182).addBox(6.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(86, 182).addBox(5.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(230, 191).addBox(-5.5F, -6F, -0.5F, 11F, 1F, 1F)
                        .texOffs(242, 169).addBox(-2.5F, -6.5F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0.7854F, 0F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(240, 163).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(90, 182).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(96, 182).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(104, 182).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(116, 182).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(132, 182).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(150, 182).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(166, 182).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(184, 182).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(202, 182).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(216, 182).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(226, 182).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(234, 182).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(0, 185).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(16, 185).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(34, 185).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(50, 185).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(68, 185).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(86, 185).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(246, 182).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(144, 38).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(188, 38).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(166, 126).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(244, 163).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(0, 194).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(100, 185).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(234, 150).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(18, 174).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(64, 93).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(228, 135).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.6F, 0F));
        scarf.addOrReplaceChild("scarf_end",
                CubeListBuilder.create()
                        .texOffs(248, 20).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 2.6F, 0.38397F, 0F, -0.94248F));
        scarf.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(246, 38).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(-4F, 0.4F, -2.8F, -0.45379F, 0F, 0.87266F));
        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(86, 105).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(226, 68).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(250, 54).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(246, 68).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(112, 185).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(6, 194).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(194, 126).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(118, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(130, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(142, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(154, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(166, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(178, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(190, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(202, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(214, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(226, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(238, 185).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(0, 188).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(0, 157).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(0, 169).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(12, 169).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(26, 174).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(246, 54).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(12, 188).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(24, 188).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(34, 188).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(250, 185).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(42, 188).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(50, 174).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.5F, -8.12F, -1.5F, 0F, 0.7854F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(252, 68).addBox(-0.5F, -6F, -0.5F, 1F, 8F, 1F)
                        .texOffs(56, 174).addBox(-1F, -5.5F, -1F, 2F, 2F, 2F)
                        .texOffs(90, 116).addBox(-4F, -6.5F, -4F, 8F, 1F, 8F)
                        .texOffs(0, 143).addBox(-3F, -7.5F, -3F, 6F, 1F, 6F)
                        .texOffs(224, 126).addBox(-2.5F, -10.5F, -2.5F, 5F, 3F, 5F)
                        .texOffs(64, 174).addBox(-1.5F, -11.5F, -1.5F, 3F, 1F, 3F)
                        .texOffs(76, 174).addBox(-1F, -13F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(240, 150).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(244, 150).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(24, 143).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.80285F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(84, 174).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(50, 188).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(12, 194).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(94, 174).addBox(-8F, -1F, -1.5F, 16F, 1F, 3F)
                        .texOffs(58, 188).addBox(-6F, -2F, -1F, 14F, 1F, 2F)
                        .texOffs(28, 143).addBox(6F, -4F, -2F, 3F, 3F, 4F, new CubeDeformation(-0.04F))
                        .texOffs(28, 157).addBox(7.5F, -7.5F, -2.5F, 1F, 5F, 1F)
                        .texOffs(16, 194).addBox(7.5F, -8.5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(32, 157).addBox(7.5F, -7.5F, 1.5F, 1F, 5F, 1F)
                        .texOffs(20, 194).addBox(7.5F, -8.5F, 1.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(0, 135).addBox(-5F, -7F, -1.5F, 6F, 5F, 3F)
                        .texOffs(122, 116).addBox(-4F, -8F, -1F, 4F, 7F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.2F, -8.12F, 1.2F, 0F, 0.7854F, 0F));
        PartDefinition ashCap = head.addOrReplaceChild("ash_cap",
                CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-5.5F, -1.8F, -5.5F, 11F, 3F, 11F)
                        .texOffs(84, 81).addBox(-4.5F, -4.6F, -4.5F, 9F, 3F, 9F),
                PartPose.offsetAndRotation(0F, -6.3F, 0F, -0.05236F, 0F, 0.05236F));
        PartDefinition ashCapFold = ashCap.addOrReplaceChild("ash_cap_fold",
                CubeListBuilder.create()
                        .texOffs(100, 93).addBox(-3.5F, -3.8F, -3.5F, 7F, 4F, 7F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.3F, -4.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition ashCapBend = ashCapFold.addOrReplaceChild("ash_cap_bend",
                CubeListBuilder.create()
                        .texOffs(110, 105).addBox(-2.5F, -4F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(0.6F, -3.2F, 0F, 0F, 0F, 0.80285F));
        ashCapBend.addOrReplaceChild("ash_cap_tip",
                CubeListBuilder.create()
                        .texOffs(42, 143).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F)
                        .texOffs(54, 143).addBox(-2F, -6F, -2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(0.2F, -3.6F, 0F, 0F, 0F, 0.76794F));
        PartDefinition brokenToy = armRight.addOrReplaceChild("broken_toy",
                CubeListBuilder.create()
                        .texOffs(24, 169).addBox(-8F, -3F, -2F, 9F, 1F, 4F)
                        .texOffs(132, 174).addBox(-7.7F, -2.6F, -2.5F, 3F, 3F, 1F)
                        .texOffs(140, 174).addBox(-7.7F, -2.6F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        brokenToy.addOrReplaceChild("toy_horse",
                CubeListBuilder.create()
                        .texOffs(148, 174).addBox(-6F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(152, 174).addBox(-6F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(156, 174).addBox(-1F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(160, 174).addBox(-1F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(70, 143).addBox(-6.5F, -5.6F, -2F, 7F, 3F, 4F)
                        .texOffs(92, 143).addBox(-4.6F, -6F, -2F, 3F, 3F, 4F, new CubeDeformation(0.12F))
                        .texOffs(36, 157).addBox(-7.6F, -9F, -1F, 3F, 4F, 2F)
                        .texOffs(46, 157).addBox(-9.8F, -10.4F, -1.5F, 5F, 3F, 3F)
                        .texOffs(164, 174).addBox(-6.4F, -11.8F, -0.9F, 1F, 2F, 2F)
                        .texOffs(248, 163).addBox(-4.8F, -9.4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(24, 194).addBox(0.2F, -5.4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(252, 163).addBox(1.2F, -5.2F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition starWreath = head.addOrReplaceChild("star_wreath",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3.6F, 5.6F));
        starWreath.addOrReplaceChild("star_wreath_bit0",
                CubeListBuilder.create()
                        .texOffs(170, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        starWreath.addOrReplaceChild("star_wreath_bit1",
                CubeListBuilder.create()
                        .texOffs(184, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        starWreath.addOrReplaceChild("star_wreath_bit2",
                CubeListBuilder.create()
                        .texOffs(198, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        starWreath.addOrReplaceChild("star_wreath_bit3",
                CubeListBuilder.create()
                        .texOffs(212, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        starWreath.addOrReplaceChild("star_wreath_bit4",
                CubeListBuilder.create()
                        .texOffs(226, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        starWreath.addOrReplaceChild("star_wreath_bit5",
                CubeListBuilder.create()
                        .texOffs(240, 174).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        starWreath.addOrReplaceChild("star_wreath_bit6",
                CubeListBuilder.create()
                        .texOffs(0, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        starWreath.addOrReplaceChild("star_wreath_bit7",
                CubeListBuilder.create()
                        .texOffs(14, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        starWreath.addOrReplaceChild("star_wreath_bit8",
                CubeListBuilder.create()
                        .texOffs(28, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        starWreath.addOrReplaceChild("star_wreath_bit9",
                CubeListBuilder.create()
                        .texOffs(42, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        starWreath.addOrReplaceChild("star_wreath_bit10",
                CubeListBuilder.create()
                        .texOffs(56, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        starWreath.addOrReplaceChild("star_wreath_bit11",
                CubeListBuilder.create()
                        .texOffs(70, 178).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        starWreath.addOrReplaceChild("star_0",
                CubeListBuilder.create()
                        .texOffs(106, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(30, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(90, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        starWreath.addOrReplaceChild("star_1",
                CubeListBuilder.create()
                        .texOffs(110, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(42, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(96, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.1781F));
        starWreath.addOrReplaceChild("star_2",
                CubeListBuilder.create()
                        .texOffs(114, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(54, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(102, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        starWreath.addOrReplaceChild("star_3",
                CubeListBuilder.create()
                        .texOffs(118, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(66, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(108, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7489F));
        starWreath.addOrReplaceChild("star_4",
                CubeListBuilder.create()
                        .texOffs(122, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(78, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(114, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        starWreath.addOrReplaceChild("star_5",
                CubeListBuilder.create()
                        .texOffs(126, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(90, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(120, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3197F));
        starWreath.addOrReplaceChild("star_6",
                CubeListBuilder.create()
                        .texOffs(130, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(102, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(126, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        starWreath.addOrReplaceChild("star_7",
                CubeListBuilder.create()
                        .texOffs(134, 143).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(114, 194).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(132, 188).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.8905F));
        PartDefinition glimmerBeetle = head.addOrReplaceChild("glimmer_beetle",
                CubeListBuilder.create()
                        .texOffs(130, 105).addBox(-4F, -8.6F, -1.5F, 8F, 7F, 3F)
                        .texOffs(120, 81).addBox(-3F, -9.4F, -1.2F, 6F, 9F, 3F, new CubeDeformation(-0.04F))
                        .texOffs(138, 143).addBox(-3F, -7.5F, 1F, 6F, 6F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(62, 157).addBox(-2.5F, -11.5F, -1.2F, 5F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -8.1F, 0.6F, -0.24435F, 0F, 0F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_left",
                CubeListBuilder.create()
                        .texOffs(126, 194).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(136, 194).addBox(3F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -7.9F, 0.8F, 0F, 0F, -0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_right",
                CubeListBuilder.create()
                        .texOffs(140, 194).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(150, 194).addBox(-4F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -7.9F, 0.8F, 0F, 0F, 0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_left",
                CubeListBuilder.create()
                        .texOffs(154, 194).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(84, 178).addBox(3F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -5.2F, 0.8F, 0F, 0F, -0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_right",
                CubeListBuilder.create()
                        .texOffs(164, 194).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(88, 178).addBox(-4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -5.2F, 0.8F, 0F, 0F, 0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_left",
                CubeListBuilder.create()
                        .texOffs(174, 194).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(92, 178).addBox(3F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -2.4F, 0.8F, 0F, 0F, 0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_right",
                CubeListBuilder.create()
                        .texOffs(184, 194).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(96, 178).addBox(-4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -2.4F, 0.8F, 0F, 0F, -0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_left",
                CubeListBuilder.create()
                        .texOffs(50, 169).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(194, 194).addBox(-0.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(1.4F, -11.2F, 0F, 0F, 0F, 0.48869F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_right",
                CubeListBuilder.create()
                        .texOffs(54, 169).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(202, 194).addBox(-2.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-1.4F, -11.2F, 0F, 0F, 0F, -0.48869F));
        PartDefinition skippingStone = armRight.addOrReplaceChild("skipping_stone",
                CubeListBuilder.create()
                        .texOffs(134, 116).addBox(-7.5F, -3.4F, -3.5F, 10F, 2F, 7F)
                        .texOffs(128, 93).addBox(-6.5F, -3.2F, -4.5F, 8F, 2F, 9F, new CubeDeformation(-0.1F))
                        .texOffs(58, 169).addBox(-4F, -4.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition skippingStone2 = skippingStone.addOrReplaceChild("skipping_stone_2",
                CubeListBuilder.create()
                        .texOffs(18, 135).addBox(-3.5F, -2.2F, -3F, 8F, 2F, 6F)
                        .texOffs(100, 178).addBox(-1F, -3.6F, -1F, 2F, 2F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(-2.6F, -4.6F, 0F, 0F, 0.41888F, -0.10472F));
        skippingStone2.addOrReplaceChild("skipping_stone_3",
                CubeListBuilder.create()
                        .texOffs(78, 157).addBox(-3F, -2F, -2F, 5F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, -0.69813F, 0.17453F));
        PartDefinition raven = head.addOrReplaceChild("raven",
                CubeListBuilder.create()
                        .texOffs(138, 188).addBox(-0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(142, 188).addBox(-0.8F, -2F, 0.8F, 1F, 2F, 1F)
                        .texOffs(146, 188).addBox(0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(150, 188).addBox(0.8F, -2F, 0.8F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.6F, -8.1F, 0.6F, 0F, -0.20944F, 0F));
        PartDefinition ravenBody = raven.addOrReplaceChild("raven_body",
                CubeListBuilder.create()
                        .texOffs(152, 105).addBox(-4F, -4.6F, -2.5F, 9F, 5F, 5F)
                        .texOffs(96, 157).addBox(3.4F, -3.4F, -2F, 5F, 2F, 4F)
                        .texOffs(108, 178).addBox(7F, -3F, -1.5F, 4F, 1F, 3F)
                        .texOffs(168, 116).addBox(-2.5F, -4.2F, -3F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, 0F, 0F, 0F, 0.41888F));
        ravenBody.addOrReplaceChild("raven_head",
                CubeListBuilder.create()
                        .texOffs(196, 116).addBox(-3F, -5F, -2F, 5F, 5F, 4F)
                        .texOffs(122, 178).addBox(-6.4F, -3.6F, -1F, 4F, 2F, 2F)
                        .texOffs(154, 188).addBox(-8F, -3F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, -0.34907F));
        armRight.addOrReplaceChild("grey_apple",
                CubeListBuilder.create()
                        .texOffs(226, 0).addBox(-3F, -10.5F, -4F, 6F, 9F, 8F)
                        .texOffs(92, 68).addBox(2F, -9.5F, -3F, 2F, 7F, 6F)
                        .texOffs(214, 116).addBox(-6F, -4.7F, -3F, 4F, 3F, 6F)
                        .texOffs(46, 135).addBox(-5.5F, -10F, -3F, 3F, 2F, 6F)
                        .texOffs(242, 93).addBox(-4F, -8.6F, -2.5F, 2F, 5F, 5F, new CubeDeformation(-0.06F))
                        .texOffs(114, 157).addBox(-2F, -2F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.1F))
                        .texOffs(70, 169).addBox(-0.6F, -13.4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(160, 188).addBox(0.2F, -13F, -1F, 4F, 1F, 2F, new CubeDeformation(0.05F))
                        .texOffs(210, 194).addBox(3.6F, -12.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition smallSerpent = head.addOrReplaceChild("small_serpent",
                CubeListBuilder.create()
                        .texOffs(180, 105).addBox(-5F, -2F, -4F, 10F, 2F, 8F)
                        .texOffs(138, 81).addBox(-4F, -2F, -5F, 8F, 2F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(152, 143).addBox(-3.2F, -4F, -2.6F, 7F, 2F, 5F)
                        .texOffs(172, 188).addBox(4.6F, -1.6F, 1F, 4F, 1F, 2F)
                        .texOffs(216, 194).addBox(8F, -2.2F, 1.5F, 2F, 1F, 1F),
                PartPose.offset(0F, -8.1F, 0.4F));
        PartDefinition serpentNeck = smallSerpent.addOrReplaceChild("serpent_neck",
                CubeListBuilder.create()
                        .texOffs(176, 143).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.2F, -3.4F, 0F, 0F, 0F, 0.76794F));
        PartDefinition serpentBend = serpentNeck.addOrReplaceChild("serpent_bend",
                CubeListBuilder.create()
                        .texOffs(184, 143).addBox(-1F, -5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -1.6057F));
        PartDefinition serpentTop = serpentBend.addOrReplaceChild("serpent_top",
                CubeListBuilder.create()
                        .texOffs(74, 169).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, -4.4F, 0F, 0F, 0F, 1.0821F));
        serpentTop.addOrReplaceChild("serpent_head",
                CubeListBuilder.create()
                        .texOffs(192, 143).addBox(-4F, -2.4F, -2F, 6F, 3F, 4F)
                        .texOffs(222, 194).addBox(-7F, -0.6F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, 0F, 0F, 0F, -0.31416F));
        head.addOrReplaceChild("rain_hat",
                CubeListBuilder.create()
                        .texOffs(142, 20).addBox(-8.5F, -0.6F, -7.5F, 17F, 1F, 15F)
                        .texOffs(136, 0).addBox(-7.5F, -0.6F, -8.5F, 15F, 1F, 17F, new CubeDeformation(-0.04F))
                        .texOffs(32, 38).addBox(-6.5F, -2.4F, -6.5F, 13F, 2F, 13F)
                        .texOffs(174, 81).addBox(-5F, -4.2F, -5F, 10F, 2F, 10F)
                        .texOffs(0, 126).addBox(-3.5F, -6F, -3.5F, 7F, 2F, 7F)
                        .texOffs(132, 157).addBox(-2F, -7.8F, -2F, 4F, 2F, 4F)
                        .texOffs(134, 178).addBox(-0.5F, -9.8F, -0.5F, 1F, 3F, 1F)
                        .texOffs(230, 194).addBox(-8.4F, 1F, -4F, 1F, 1F, 1F)
                        .texOffs(184, 188).addBox(-8.2F, 1.4F, 3F, 1F, 2F, 1F)
                        .texOffs(234, 194).addBox(7.4F, 1F, -5F, 1F, 1F, 1F)
                        .texOffs(188, 188).addBox(7.3F, 1.4F, 1F, 1F, 2F, 1F)
                        .texOffs(238, 194).addBox(-4F, 1F, -8.3F, 1F, 1F, 1F)
                        .texOffs(192, 188).addBox(3.4F, 1.4F, -8.2F, 1F, 2F, 1F)
                        .texOffs(242, 194).addBox(-2F, 1F, 7.3F, 1F, 1F, 1F)
                        .texOffs(196, 188).addBox(5F, 1.4F, 7.2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, 0.05236F, 0F, -0.069813F));
        PartDefinition frog = head.addOrReplaceChild("frog",
                CubeListBuilder.create()
                        .texOffs(162, 93).addBox(-5F, -5F, -3.5F, 10F, 4F, 7F)
                        .texOffs(212, 143).addBox(-4F, -1.4F, -3F, 8F, 1F, 6F)
                        .texOffs(148, 157).addBox(2.1F, -7.4F, -3F, 3F, 3F, 3F)
                        .texOffs(160, 157).addBox(-5.1F, -7.4F, -3F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0F, -8.1F, 0.2F, -0.10472F, 0F, 0F));
        frog.addOrReplaceChild("frog_knee_left",
                CubeListBuilder.create()
                        .texOffs(234, 116).addBox(-0.5F, -4.6F, -2F, 3F, 5F, 4F)
                        .texOffs(172, 157).addBox(-1F, -0.6F, -4.5F, 4F, 1F, 5F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(5F, -0.6F, 1.4F, 0F, -0.24435F, 0.27925F));
        frog.addOrReplaceChild("frog_knee_right",
                CubeListBuilder.create()
                        .texOffs(28, 126).addBox(-2.5F, -4.6F, -2F, 3F, 5F, 4F)
                        .texOffs(190, 157).addBox(-3F, -0.6F, -4.5F, 4F, 1F, 5F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-5F, -0.6F, 1.4F, 0F, 0.24435F, -0.27925F));
        frog.addOrReplaceChild("frog_hand_left",
                CubeListBuilder.create()
                        .texOffs(200, 188).addBox(-0.5F, 0F, -1F, 1F, 2F, 1F)
                        .texOffs(204, 188).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(3.6F, -1.6F, -3.4F));
        frog.addOrReplaceChild("frog_hand_right",
                CubeListBuilder.create()
                        .texOffs(214, 188).addBox(-0.5F, 0F, -1F, 1F, 2F, 1F)
                        .texOffs(218, 188).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(-3.6F, -1.6F, -3.4F));
        PartDefinition tongs = armRight.addOrReplaceChild("tongs",
                CubeListBuilder.create()
                        .texOffs(138, 178).addBox(-3F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition tongsIn = tongs.addOrReplaceChild("tongs_in",
                CubeListBuilder.create()
                        .texOffs(246, 105).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(240, 143).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, 0.35F, 0F, 0F, 0.41888F));
        tongsIn.addOrReplaceChild("tongs_jaw_in",
                CubeListBuilder.create()
                        .texOffs(208, 157).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(246, 194).addBox(-1.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, -0.59341F));
        PartDefinition tongsOut = tongs.addOrReplaceChild("tongs_out",
                CubeListBuilder.create()
                        .texOffs(250, 105).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(244, 143).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, -0.35F, 0F, 0F, -0.41888F));
        tongsOut.addOrReplaceChild("tongs_jaw_out",
                CubeListBuilder.create()
                        .texOffs(212, 157).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(0, 196).addBox(-0.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, 0.59341F));
        tongs.addOrReplaceChild("tongs_ember",
                CubeListBuilder.create()
                        .texOffs(216, 157).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F)
                        .texOffs(248, 143).addBox(-1F, -2.5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2F, -14.4F, 0F, 0F, 0F, 0.20944F));
        PartDefinition giltCirclet = head.addOrReplaceChild("gilt_circlet",
                CubeListBuilder.create()
                        .texOffs(108, 68).addBox(-5.5F, -2F, -5F, 11F, 3F, 10F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, -0.05236F, 0F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point0",
                CubeListBuilder.create()
                        .texOffs(146, 178).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(156, 178).addBox(-1F, -6F, -0.5F, 2F, 3F, 1F)
                        .texOffs(228, 188).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F)
                        .texOffs(232, 188).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offset(0F, -1.6F, -5F));
        giltCirclet.addOrReplaceChild("circlet_point1",
                CubeListBuilder.create()
                        .texOffs(162, 178).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(172, 178).addBox(-1F, -6F, -0.5F, 2F, 3F, 1F)
                        .texOffs(238, 188).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F)
                        .texOffs(242, 188).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1.6F, 5F, 0F, 3.1416F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point2",
                CubeListBuilder.create()
                        .texOffs(178, 178).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(188, 178).addBox(-1F, -6F, -0.5F, 2F, 3F, 1F)
                        .texOffs(248, 188).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F)
                        .texOffs(0, 191).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5.5F, -1.6F, 0F, 0F, -1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point3",
                CubeListBuilder.create()
                        .texOffs(194, 178).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(204, 178).addBox(-1F, -6F, -0.5F, 2F, 3F, 1F)
                        .texOffs(252, 188).addBox(-0.5F, -8F, -0.5F, 1F, 2F, 1F)
                        .texOffs(6, 191).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5.5F, -1.6F, 0F, 0F, 1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_low0",
                CubeListBuilder.create()
                        .texOffs(82, 169).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(252, 194).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low1",
                CubeListBuilder.create()
                        .texOffs(90, 169).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(6, 196).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low2",
                CubeListBuilder.create()
                        .texOffs(98, 169).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(10, 196).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, 4.5F));
        giltCirclet.addOrReplaceChild("circlet_low3",
                CubeListBuilder.create()
                        .texOffs(106, 169).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(14, 196).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, 4.5F));
        armRight.addOrReplaceChild("hand_mirror",
                CubeListBuilder.create()
                        .texOffs(248, 116).addBox(-2.5F, -4.5F, -1F, 2F, 7F, 2F)
                        .texOffs(114, 169).addBox(-3F, 1.5F, -1.5F, 3F, 2F, 3F)
                        .texOffs(230, 20).addBox(-5.5F, -17F, -0.5F, 8F, 13F, 1F)
                        .texOffs(196, 93).addBox(-7F, -15.5F, -0.5F, 11F, 10F, 1F, new CubeDeformation(0.05F))
                        .texOffs(42, 126).addBox(-6F, -14.5F, -0.8F, 9F, 8F, 1F)
                        .texOffs(214, 81).addBox(-4.5F, -16F, -0.8F, 6F, 11F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(18, 196).addBox(-2F, -18F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition skippingVine = chest.addOrReplaceChild("skipping_vine",
                CubeListBuilder.create()
                        .texOffs(230, 157).addBox(5.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F))
                        .texOffs(238, 157).addBox(-7.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F)),
                PartPose.offset(0F, -3.4F, 0F));
        skippingVine.addOrReplaceChild("vine_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 150).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(12, 191).addBox(0.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(6.6F, 0F, 0F, 0F, 0F, 0.41451F));
        skippingVine.addOrReplaceChild("vine_0_right",
                CubeListBuilder.create()
                        .texOffs(4, 150).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(22, 191).addBox(-3.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-6.6F, 0F, 0F, 0F, 0F, -0.41451F));
        skippingVine.addOrReplaceChild("vine_1_left",
                CubeListBuilder.create()
                        .texOffs(8, 150).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(32, 191).addBox(0.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(42, 191).addBox(-2.8F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.8F, -5F, 0F, 0F, 0F, -0.11488F));
        skippingVine.addOrReplaceChild("vine_1_right",
                CubeListBuilder.create()
                        .texOffs(12, 150).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(52, 191).addBox(-3.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(62, 191).addBox(-0.2F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.8F, -5F, 0F, 0F, 0F, 0.11488F));
        skippingVine.addOrReplaceChild("vine_2_left",
                CubeListBuilder.create()
                        .texOffs(16, 150).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(72, 191).addBox(0.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.2F, -10.2F, 0F, 0F, 0F, -0.65108F));
        skippingVine.addOrReplaceChild("vine_2_right",
                CubeListBuilder.create()
                        .texOffs(20, 150).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(82, 191).addBox(-3.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.2F, -10.2F, 0F, 0F, 0F, 0.65108F));
        skippingVine.addOrReplaceChild("vine_3_left",
                CubeListBuilder.create()
                        .texOffs(24, 150).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(92, 191).addBox(0.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(102, 191).addBox(-2.8F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(5F, -14.4F, 0F, 0.010472F, 0.010472F, -1.2611F));
        skippingVine.addOrReplaceChild("vine_3_right",
                CubeListBuilder.create()
                        .texOffs(28, 150).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(112, 191).addBox(-3.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(122, 191).addBox(-0.2F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, -14.4F, 0F, 0.010472F, -0.010472F, 1.2611F));
        PartDefinition bee = head.addOrReplaceChild("bee",
                CubeListBuilder.create()
                        .texOffs(228, 81).addBox(-4F, -3F, -3F, 8F, 6F, 6F)
                        .texOffs(216, 105).addBox(-5F, -2.4F, -2.4F, 10F, 5F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(64, 135).addBox(-7F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(22, 196).addBox(4.6F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(132, 191).addBox(-3.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(136, 191).addBox(-3.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(140, 191).addBox(-0.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(144, 191).addBox(-0.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(148, 191).addBox(2.9F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(152, 191).addBox(2.9F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(28, 196).addBox(-8.4F, -2.8F, -1.5F, 2F, 1F, 1F)
                        .texOffs(34, 196).addBox(-8.4F, -2.8F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -15.2F, 0F, 0F, 0.31416F, 0.13963F));
        bee.addOrReplaceChild("bee_wing_left",
                CubeListBuilder.create()
                        .texOffs(32, 150).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(156, 191).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, 1.2F, -0.45379F, 0F, 0.24435F));
        bee.addOrReplaceChild("bee_wing_right",
                CubeListBuilder.create()
                        .texOffs(46, 150).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(162, 191).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, -1.2F, 0.45379F, 0F, 0.24435F));
        PartDefinition paperHat = head.addOrReplaceChild("paper_hat",
                CubeListBuilder.create()
                        .texOffs(126, 169).addBox(-7F, -2.4F, -5.2F, 14F, 4F, 1F)
                        .texOffs(156, 169).addBox(-7F, -2.4F, 4.2F, 14F, 4F, 1F)
                        .texOffs(0, 93).addBox(-7F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F))
                        .texOffs(20, 93).addBox(6F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0.069813F, 0F, -0.087266F));
        paperHat.addOrReplaceChild("paper_peak0",
                CubeListBuilder.create()
                        .texOffs(220, 93).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, -1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_peak1",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, 1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_ridge",
                CubeListBuilder.create()
                        .texOffs(40, 93).addBox(-4.5F, -4.5F, -1.5F, 9F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0F, 0F, 0.7854F));
        PartDefinition paperBird = armRight.addOrReplaceChild("paper_bird",
                CubeListBuilder.create()
                        .texOffs(210, 178).addBox(-2.5F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition paperBody = paperBird.addOrReplaceChild("paper_body",
                CubeListBuilder.create()
                        .texOffs(0, 163).addBox(-3F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(168, 191).addBox(-2F, -0.4F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.6F, -1.6F, 0F, 0F, 0.66323F, 0F));
        paperBody.addOrReplaceChild("paper_wing_left",
                CubeListBuilder.create()
                        .texOffs(18, 163).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(186, 169).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(196, 169).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, 0.9F, -0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_wing_right",
                CubeListBuilder.create()
                        .texOffs(32, 163).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(202, 169).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(212, 169).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, -0.9F, 0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_neck",
                CubeListBuilder.create()
                        .texOffs(62, 126).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                        .texOffs(40, 196).addBox(-3.6F, -7.6F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0F, -0.87266F));
        paperBody.addOrReplaceChild("paper_tail",
                CubeListBuilder.create()
                        .texOffs(246, 157).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F)
                        .texOffs(218, 178).addBox(-0.5F, -8F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(2.4F, -1.8F, 0F, 0F, 0F, 1.0123F));
        PartDefinition shellHat = head.addOrReplaceChild("shell_hat",
                CubeListBuilder.create()
                        .texOffs(44, 54).addBox(-5.5F, -1.4F, -5.5F, 11F, 3F, 11F)
                        .texOffs(206, 20).addBox(4F, -5.6F, -4.5F, 3F, 7F, 9F)
                        .texOffs(80, 20).addBox(6.6F, -6.4F, -5F, 1F, 7F, 10F),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0F, 0F, 0.05236F));
        PartDefinition shell0 = shellHat.addOrReplaceChild("shell_0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -5F, -5F, 4F, 10F, 10F),
                PartPose.offset(4.2F, -3.2F, 0F));
        PartDefinition shell1 = shell0.addOrReplaceChild("shell_1",
                CubeListBuilder.create()
                        .texOffs(200, 0).addBox(-4F, -4.5F, -4.5F, 4F, 9F, 9F),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        PartDefinition shell2 = shell1.addOrReplaceChild("shell_2",
                CubeListBuilder.create()
                        .texOffs(224, 38).addBox(-4F, -3.5F, -3.5F, 4F, 7F, 7F),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        PartDefinition shell3 = shell2.addOrReplaceChild("shell_3",
                CubeListBuilder.create()
                        .texOffs(0, 116).addBox(-3F, -2.5F, -2.5F, 3F, 5F, 5F),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        PartDefinition shell4 = shell3.addOrReplaceChild("shell_4",
                CubeListBuilder.create()
                        .texOffs(78, 135).addBox(-3F, -2F, -2F, 3F, 4F, 4F),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        shell4.addOrReplaceChild("shell_5",
                CubeListBuilder.create()
                        .texOffs(222, 178).addBox(-4F, -1F, -1F, 4F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        head.addOrReplaceChild("moon_ball",
                CubeListBuilder.create()
                        .texOffs(88, 54).addBox(-6F, -9F, -4F, 12F, 6F, 8F)
                        .texOffs(0, 20).addBox(-4F, -9F, -6F, 8F, 6F, 12F, new CubeDeformation(0.02F))
                        .texOffs(28, 0).addBox(-4F, -12F, -4F, 8F, 12F, 8F, new CubeDeformation(0.04F))
                        .texOffs(40, 20).addBox(-5F, -10F, -5F, 10F, 8F, 10F, new CubeDeformation(0.06F))
                        .texOffs(0, 38).addBox(-5F, -11F, -3F, 10F, 10F, 6F, new CubeDeformation(0.08F))
                        .texOffs(60, 0).addBox(-3F, -11F, -5F, 6F, 10F, 10F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -8.2F, 0F));
        PartDefinition minersCandle = head.addOrReplaceChild("miners_candle",
                CubeListBuilder.create()
                        .texOffs(128, 54).addBox(-6F, 0F, -7.5F, 12F, 1F, 13F)
                        .texOffs(150, 68).addBox(-5F, -3F, -4.8F, 10F, 3F, 10F)
                        .texOffs(92, 135).addBox(-2F, -2.4F, -9.2F, 4F, 3F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, -0.069813F, 0F, 0F));
        PartDefinition candle = minersCandle.addOrReplaceChild("candle",
                CubeListBuilder.create()
                        .texOffs(16, 116).addBox(-1.5F, -7F, -1.5F, 3F, 7F, 3F)
                        .texOffs(218, 169).addBox(-2.2F, -4.4F, -1F, 1F, 4F, 1F)
                        .texOffs(234, 178).addBox(1.2F, -5.6F, -0.6F, 1F, 3F, 1F)
                        .texOffs(50, 196).addBox(-0.5F, -8F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, -7.3F, 0.069813F, 0F, 0F));
        candle.addOrReplaceChild("candle_flame",
                CubeListBuilder.create()
                        .texOffs(46, 163).addBox(-1.5F, -3.4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(238, 178).addBox(-1F, -5F, -1F, 2F, 2F, 2F)
                        .texOffs(180, 191).addBox(-0.5F, -6.4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -7.8F, 0F));
        PartDefinition clod = armRight.addOrReplaceChild("clod",
                CubeListBuilder.create()
                        .texOffs(178, 54).addBox(-7F, -8F, -4F, 10F, 6F, 8F)
                        .texOffs(70, 126).addBox(-5.5F, -10F, -3F, 7F, 3F, 6F)
                        .texOffs(96, 126).addBox(-8.4F, -6.5F, -2.5F, 3F, 4F, 5F)
                        .texOffs(110, 135).addBox(-5F, -3F, -3F, 6F, 2F, 6F)
                        .texOffs(60, 150).addBox(1.6F, -9F, -2F, 3F, 3F, 4F)
                        .texOffs(222, 169).addBox(-6.6F, -2.4F, 1F, 1F, 4F, 1F)
                        .texOffs(246, 178).addBox(-7.6F, -3F, -2F, 1F, 3F, 1F)
                        .texOffs(252, 157).addBox(1.6F, -2.4F, 0.6F, 1F, 5F, 1F)
                        .texOffs(226, 169).addBox(2.6F, -6.4F, -1F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        clod.addOrReplaceChild("clod_shoot",
                CubeListBuilder.create()
                        .texOffs(58, 163).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(184, 191).addBox(-3.5F, -6F, -1F, 3F, 1F, 2F)
                        .texOffs(194, 191).addBox(0.4F, -7F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-3.4F, -9.6F, 0F, 0F, 0F, -0.17453F));
        clod.addOrReplaceChild("clod_sprig",
                CubeListBuilder.create()
                        .texOffs(250, 178).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                        .texOffs(204, 191).addBox(-0.5F, -4F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, 0.6F, 0F, 0F, 0.34907F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
