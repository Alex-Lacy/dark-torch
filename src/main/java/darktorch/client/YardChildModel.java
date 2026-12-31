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
                        .texOffs(150, 42).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition chestBulk = chest.addOrReplaceChild("chest_bulk",
                CubeListBuilder.create()
                        .texOffs(0, 42).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(244, 42).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(18, 42).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(124, 31).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(66, 50).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(14, 57).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(88, 50).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(224, 57).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(22, 57).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(100, 50).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(230, 57).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(112, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(218, 70).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(124, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(226, 70).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(128, 63).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(30, 57).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(136, 50).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(144, 50).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(152, 50).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(36, 31).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(44, 0).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(64, 0).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(224, 0).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(154, 31).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(58, 57).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(70, 57).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(242, 31).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(170, 42).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(82, 57).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(156, 63).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(94, 57).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(160, 50).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(168, 50).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(176, 50).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(0, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(64, 31).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(122, 57).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(140, 57).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(152, 57).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(178, 42).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(188, 42).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(164, 57).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(36, 42).addBox(-4F, -7F, -3.54F, 8F, 7F, 1F)
                        .texOffs(184, 63).addBox(-2F, -2F, -3.9F, 4F, 2F, 1F, new CubeDeformation(-0.34F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(184, 50).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(236, 57).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(196, 42).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(208, 42).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(220, 42).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(232, 42).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(176, 57).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(194, 63).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(184, 57).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(198, 63).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.90757F));
        PartDefinition bucket = head.addOrReplaceChild("bucket",
                CubeListBuilder.create()
                        .texOffs(92, 18).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(128, 18).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                        .texOffs(0, 18).addBox(-5.5F, -6F, -5.5F, 11F, 2F, 11F)
                        .texOffs(44, 18).addBox(-6F, -7F, -6F, 12F, 1F, 12F)
                        .texOffs(168, 18).addBox(-5.5F, -5F, -5.5F, 11F, 1F, 11F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0.069813F));
        bucket.addOrReplaceChild("bucket_handle",
                CubeListBuilder.create()
                        .texOffs(206, 50).addBox(-8.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(202, 63).addBox(-7.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(206, 63).addBox(-6.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(210, 50).addBox(7.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(210, 63).addBox(6.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(214, 63).addBox(5.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(0, 73).addBox(-5.5F, -6F, -0.5F, 11F, 1F, 1F)
                        .texOffs(0, 63).addBox(-2.5F, -6.5F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0.7854F, 0F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(192, 57).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(218, 63).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(224, 63).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(232, 63).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(0, 67).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(16, 67).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(34, 67).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(50, 67).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(68, 67).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(86, 67).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(244, 63).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(100, 67).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(108, 67).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(120, 67).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(136, 67).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(154, 67).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(170, 67).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(188, 67).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(206, 67).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(220, 67).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(188, 0).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(54, 42).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(196, 57).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(234, 70).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(230, 67).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(214, 50).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(14, 63).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(0, 50).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.6F, 0F));
        scarf.addOrReplaceChild("scarf_end",
                CubeListBuilder.create()
                        .texOffs(232, 18).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 2.6F, 0.38397F, 0F, -0.94248F));
        scarf.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(240, 18).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(-4F, 0.4F, -2.8F, -0.45379F, 0F, 0.87266F));
        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(100, 31).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(212, 18).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(186, 31).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(192, 31).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(242, 67).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(240, 70).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(82, 42).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(0, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(12, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(24, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(36, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(48, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(60, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(72, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(84, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(96, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(108, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(120, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(132, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(220, 50).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(200, 57).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(212, 57).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(22, 63).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(248, 18).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(144, 70).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(156, 70).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(248, 67).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(166, 70).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(170, 70).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(46, 63).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.5F, -8.12F, -1.5F, 0F, 0.7854F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(252, 18).addBox(-0.5F, -6F, -0.5F, 1F, 8F, 1F)
                        .texOffs(52, 63).addBox(-1F, -5.5F, -1F, 2F, 2F, 2F)
                        .texOffs(198, 31).addBox(-4F, -6.5F, -4F, 8F, 1F, 8F)
                        .texOffs(28, 50).addBox(-3F, -7.5F, -3F, 6F, 1F, 6F)
                        .texOffs(112, 42).addBox(-2.5F, -10.5F, -2.5F, 5F, 3F, 5F)
                        .texOffs(60, 63).addBox(-1.5F, -11.5F, -1.5F, 3F, 1F, 3F)
                        .texOffs(72, 63).addBox(-1F, -13F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(248, 50).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(0, 57).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(252, 31).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.80285F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(80, 63).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(178, 70).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(246, 70).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(90, 63).addBox(-8F, -1F, -1.5F, 16F, 1F, 3F)
                        .texOffs(186, 70).addBox(-6F, -2F, -1F, 14F, 1F, 2F)
                        .texOffs(52, 50).addBox(6F, -4F, -2F, 3F, 3F, 4F, new CubeDeformation(-0.04F))
                        .texOffs(252, 50).addBox(7.5F, -7.5F, -2.5F, 1F, 5F, 1F)
                        .texOffs(250, 70).addBox(7.5F, -8.5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(10, 57).addBox(7.5F, -7.5F, 1.5F, 1F, 5F, 1F)
                        .texOffs(24, 73).addBox(7.5F, -8.5F, 1.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(132, 42).addBox(-5F, -7F, -1.5F, 6F, 5F, 3F)
                        .texOffs(230, 31).addBox(-4F, -8F, -1F, 4F, 7F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.2F, -8.12F, 1.2F, 0F, 0.7854F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
