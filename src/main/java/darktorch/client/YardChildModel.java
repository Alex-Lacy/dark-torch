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
                        .texOffs(130, 42).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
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
                        .texOffs(56, 50).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(18, 42).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(92, 32).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(68, 50).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(10, 57).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(90, 50).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(246, 57).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(18, 57).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(102, 50).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(0, 63).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(114, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(134, 70).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(126, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(142, 70).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(88, 63).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(26, 57).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(138, 50).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(146, 50).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(154, 50).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(0, 32).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(44, 0).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(64, 0).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(36, 18).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(122, 32).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(54, 57).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(66, 57).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(246, 32).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(150, 42).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(78, 57).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(116, 63).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(90, 57).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(162, 50).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(170, 50).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(178, 50).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(0, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(28, 32).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(118, 57).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(136, 57).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(148, 57).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(158, 42).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(168, 42).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(160, 57).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(36, 42).addBox(-4F, -7.6F, -3.54F, 8F, 7F, 1F)
                        .texOffs(54, 42).addBox(-4F, -7F, -3.56F, 8F, 7F, 1F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(186, 50).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(154, 32).addBox(-5.2F, -2F, -2.1F, 1F, 3F, 6F)
                        .texOffs(168, 32).addBox(4.2F, -2F, -2.1F, 1F, 3F, 6F)
                        .texOffs(6, 63).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(176, 42).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(188, 42).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(200, 42).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(212, 42).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(172, 57).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(144, 63).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(180, 57).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(148, 63).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.90757F));
        PartDefinition bucket = head.addOrReplaceChild("bucket",
                CubeListBuilder.create()
                        .texOffs(124, 18).addBox(-5F, 0F, -5F, 10F, 1F, 10F, new CubeDeformation(0.25F))
                        .texOffs(144, 0).addBox(-5F, -4F, -5F, 10F, 4F, 10F, new CubeDeformation(-0.1F))
                        .texOffs(68, 18).addBox(-4.5F, -8F, -4.5F, 9F, 4F, 9F)
                        .texOffs(164, 18).addBox(-5F, -5F, -5F, 10F, 1F, 10F, new CubeDeformation(0.12F))
                        .texOffs(182, 32).addBox(-4F, -9F, -4F, 8F, 1F, 8F),
                PartPose.offsetAndRotation(0F, -5.2F, 0F, -0.05236F, 0F, 0.12217F));
        bucket.addOrReplaceChild("bucket_handle",
                CubeListBuilder.create()
                        .texOffs(214, 32).addBox(-0.5F, -1F, -6F, 1F, 8F, 1F)
                        .texOffs(218, 32).addBox(-0.5F, -1F, 5F, 1F, 8F, 1F)
                        .texOffs(228, 0).addBox(-0.5F, 7F, -6F, 1F, 1F, 12F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0F, -1.4661F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(250, 50).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(152, 63).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(158, 63).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(166, 63).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(178, 63).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(194, 63).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(212, 63).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(228, 63).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(0, 67).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(18, 67).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(246, 63).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(32, 67).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(40, 67).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(52, 67).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(68, 67).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(86, 67).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(102, 67).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(120, 67).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(138, 67).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(152, 67).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(184, 0).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(0, 18).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(72, 42).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(188, 57).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(150, 70).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(162, 67).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(208, 50).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(24, 63).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(204, 18).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(224, 42).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.6F, 0F));
        scarf.addOrReplaceChild("scarf_end",
                CubeListBuilder.create()
                        .texOffs(240, 18).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 2.6F, 0.38397F, 0F, -0.94248F));
        scarf.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(248, 18).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(-4F, 0.4F, -2.8F, -0.45379F, 0F, 0.87266F));
        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(64, 32).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(104, 18).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(222, 32).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(228, 32).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(174, 67).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(156, 70).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(100, 42).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(180, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(192, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(204, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(216, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(228, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(240, 67).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(0, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(12, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(24, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(36, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(48, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(60, 70).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(214, 50).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(192, 57).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(204, 57).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(32, 63).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(88, 32).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(72, 70).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(84, 70).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(94, 70).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(252, 67).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(102, 70).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(56, 63).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.4F, -0.5F, 0F, 0.41888F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(242, 50).addBox(-0.5F, -2.8F, -0.5F, 1F, 5F, 1F)
                        .texOffs(110, 70).addBox(-1F, -3.6F, -1F, 2F, 1F, 2F)
                        .texOffs(62, 63).addBox(-1.5F, 1.8F, -1.5F, 3F, 1F, 3F)
                        .texOffs(0, 50).addBox(-2F, 2.6F, -2F, 4F, 3F, 4F)
                        .texOffs(16, 50).addBox(-3F, 5.4F, -3F, 6F, 1F, 6F)
                        .texOffs(118, 70).addBox(-1F, 6F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(246, 50).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(0, 57).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(252, 42).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.59341F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(74, 63).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(126, 70).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(162, 70).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(216, 57).addBox(-4.5F, -1.5F, -1.5F, 8F, 2F, 3F, new CubeDeformation(-0.1F))
                        .texOffs(238, 57).addBox(2.8F, -3.6F, -1F, 2F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(252, 57).addBox(2.4F, -6F, -1F, 1F, 3F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(84, 63).addBox(4.3F, -6F, 0F, 1F, 3F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(40, 50).addBox(-4F, -5.4F, -1.4F, 5F, 4F, 3F, new CubeDeformation(0.04F))
                        .texOffs(234, 32).addBox(-3F, -6.3F, -1.4F, 3F, 6F, 3F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -8.2F, 0F, 0F, 0.34907F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
