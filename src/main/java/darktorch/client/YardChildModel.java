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
                        .texOffs(74, 153).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition chestBulk = chest.addOrReplaceChild("chest_bulk",
                CubeListBuilder.create()
                        .texOffs(238, 136).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(174, 168).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(0, 145).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(176, 37).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(72, 126).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(186, 168).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(154, 181).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(208, 168).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(148, 192).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(162, 181).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(220, 168).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(154, 192).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(232, 168).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(124, 217).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(244, 168).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(132, 217).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(208, 201).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(170, 181).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(0, 175).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(8, 175).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(16, 175).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(186, 105).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(100, 20).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(120, 20).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(36, 67).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(102, 126).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(198, 181).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(210, 181).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(94, 153).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(104, 153).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(222, 181).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(0, 205).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(0, 187).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(24, 175).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(32, 175).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(40, 175).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(50, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(214, 105).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(234, 181).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(28, 187).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(40, 187).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(112, 153).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(122, 153).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(52, 187).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(18, 145).addBox(-4F, -7F, -3.54F, 8F, 7F, 1F)
                        .texOffs(236, 201).addBox(-2F, -2F, -3.9F, 4F, 2F, 1F, new CubeDeformation(-0.34F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(206, 37).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(48, 175).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(160, 192).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(130, 153).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(142, 153).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(154, 153).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(166, 153).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(64, 187).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(246, 201).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(72, 187).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(250, 201).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.90757F));
        PartDefinition bucket = head.addOrReplaceChild("bucket",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(36, 81).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                        .texOffs(68, 67).addBox(-5.5F, -6F, -5.5F, 11F, 2F, 11F)
                        .texOffs(112, 67).addBox(-6F, -7F, -6F, 12F, 1F, 12F)
                        .texOffs(76, 81).addBox(-5.5F, -5F, -5.5F, 11F, 1F, 11F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0.069813F));
        bucket.addOrReplaceChild("bucket_handle",
                CubeListBuilder.create()
                        .texOffs(70, 175).addBox(-8.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(28, 205).addBox(-7.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(32, 205).addBox(-6.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(74, 175).addBox(7.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(36, 205).addBox(6.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(40, 205).addBox(5.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(140, 217).addBox(-5.5F, -6F, -0.5F, 11F, 1F, 1F)
                        .texOffs(178, 192).addBox(-2.5F, -6.5F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0.7854F, 0F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(252, 181).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(44, 205).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(50, 205).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(58, 205).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(70, 205).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(86, 205).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(104, 205).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(120, 205).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(138, 205).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(156, 205).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(170, 205).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(180, 205).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(188, 205).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(200, 205).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(216, 205).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(234, 205).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(0, 208).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(18, 208).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(36, 208).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(50, 208).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(0, 53).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(44, 53).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(36, 145).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(80, 187).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(164, 217).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(60, 208).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(78, 175).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(192, 192).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(180, 93).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(178, 153).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.6F, 0F));
        scarf.addOrReplaceChild("scarf_end",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 2.6F, 0.38397F, 0F, -0.94248F));
        scarf.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(248, 20).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(-4F, 0.4F, -2.8F, -0.45379F, 0F, 0.87266F));
        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(0, 116).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(120, 81).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(250, 93).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(250, 105).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(250, 205).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(170, 217).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(64, 145).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(72, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(84, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(96, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(108, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(120, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(132, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(144, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(156, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(168, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(180, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(192, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(204, 208).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(84, 175).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(84, 187).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(96, 187).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(200, 192).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(252, 0).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(216, 208).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(228, 208).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(238, 208).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(246, 208).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(0, 211).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(224, 192).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.5F, -8.12F, -1.5F, 0F, 0.7854F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(134, 126).addBox(-0.5F, -6F, -0.5F, 1F, 8F, 1F)
                        .texOffs(230, 192).addBox(-1F, -5.5F, -1F, 2F, 2F, 2F)
                        .texOffs(138, 126).addBox(-4F, -6.5F, -4F, 8F, 1F, 8F)
                        .texOffs(206, 153).addBox(-3F, -7.5F, -3F, 6F, 1F, 6F)
                        .texOffs(94, 145).addBox(-2.5F, -10.5F, -2.5F, 5F, 3F, 5F)
                        .texOffs(238, 192).addBox(-1.5F, -11.5F, -1.5F, 3F, 1F, 3F)
                        .texOffs(0, 197).addBox(-1F, -13F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(112, 175).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(116, 175).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(250, 145).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.80285F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(8, 197).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(8, 211).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(176, 217).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(18, 197).addBox(-8F, -1F, -1.5F, 16F, 1F, 3F)
                        .texOffs(16, 211).addBox(-6F, -2F, -1F, 14F, 1F, 2F)
                        .texOffs(230, 153).addBox(6F, -4F, -2F, 3F, 3F, 4F, new CubeDeformation(-0.04F))
                        .texOffs(126, 175).addBox(7.5F, -6.35F, -2.1F, 1F, 5F, 1F, new CubeDeformation(-0.21F))
                        .texOffs(180, 217).addBox(7.5F, -7F, -2.1F, 1F, 1F, 1F)
                        .texOffs(130, 175).addBox(7.5F, -6.35F, 1.1F, 1F, 5F, 1F, new CubeDeformation(-0.21F))
                        .texOffs(184, 217).addBox(7.5F, -7F, 1.1F, 1F, 1F, 1F)
                        .texOffs(114, 145).addBox(-5F, -7F, -1.5F, 6F, 5F, 3F)
                        .texOffs(170, 126).addBox(-4F, -8F, -1F, 4F, 7F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.2F, -8.12F, 1.2F, 0F, 0.7854F, 0F));
        PartDefinition bucketFull = chest.addOrReplaceChild("bucket_full",
                CubeListBuilder.create()
                        .texOffs(182, 126).addBox(-4F, -0.6F, -4F, 8F, 1F, 8F)
                        .texOffs(24, 116).addBox(-4F, 0.2F, -4F, 8F, 2F, 8F, new CubeDeformation(-0.14F))
                        .texOffs(56, 116).addBox(-3.5F, 1.8F, -3.5F, 7F, 3F, 7F, new CubeDeformation(-0.02F))
                        .texOffs(214, 126).addBox(-4F, 1.4F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.04F)),
                PartPose.offset(0F, -1.4F, -5.8F));
        bucketFull.addOrReplaceChild("bucket_bail",
                CubeListBuilder.create()
                        .texOffs(250, 192).addBox(-4.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(56, 197).addBox(3.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(188, 217).addBox(-4F, 2.6F, -0.6F, 8F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(60, 197).addBox(-1.5F, 2.2F, -1.1F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, -4F, -0.13963F, 0F, 0F));
        bucketFull.addOrReplaceChild("bucket_water",
                CubeListBuilder.create()
                        .texOffs(0, 161).addBox(-3F, -0.7F, -3F, 6F, 1F, 6F),
                PartPose.offset(0F, -0.6F, 0F));
        PartDefinition hoopHome = chest.addOrReplaceChild("hoop_home",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, -5F, -0.13963F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit0",
                CubeListBuilder.create()
                        .texOffs(48, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit1",
                CubeListBuilder.create()
                        .texOffs(60, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHome.addOrReplaceChild("hoop_home_bit2",
                CubeListBuilder.create()
                        .texOffs(72, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHome.addOrReplaceChild("hoop_home_bit3",
                CubeListBuilder.create()
                        .texOffs(84, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHome.addOrReplaceChild("hoop_home_bit4",
                CubeListBuilder.create()
                        .texOffs(96, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHome.addOrReplaceChild("hoop_home_bit5",
                CubeListBuilder.create()
                        .texOffs(108, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHome.addOrReplaceChild("hoop_home_bit6",
                CubeListBuilder.create()
                        .texOffs(120, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHome.addOrReplaceChild("hoop_home_bit7",
                CubeListBuilder.create()
                        .texOffs(132, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHome.addOrReplaceChild("hoop_home_bit8",
                CubeListBuilder.create()
                        .texOffs(144, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHome.addOrReplaceChild("hoop_home_bit9",
                CubeListBuilder.create()
                        .texOffs(156, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHome.addOrReplaceChild("hoop_home_bit10",
                CubeListBuilder.create()
                        .texOffs(168, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHome.addOrReplaceChild("hoop_home_bit11",
                CubeListBuilder.create()
                        .texOffs(180, 211).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        chest.addOrReplaceChild("boat_home",
                CubeListBuilder.create()
                        .texOffs(134, 175).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(108, 187).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(120, 187).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(70, 197).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(252, 53).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(192, 211).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(204, 211).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(214, 211).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(250, 208).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(222, 211).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(94, 197).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.6F, 1.6F, -5F, 0.27925F, 0F, 0.62832F));
        PartDefinition ashCap = head.addOrReplaceChild("ash_cap",
                CubeListBuilder.create()
                        .texOffs(80, 53).addBox(-5.5F, -1.8F, -5.5F, 11F, 3F, 11F)
                        .texOffs(140, 81).addBox(-4.5F, -4.6F, -4.5F, 9F, 3F, 9F),
                PartPose.offsetAndRotation(0F, -6.3F, 0F, -0.05236F, 0F, 0.05236F));
        PartDefinition ashCapFold = ashCap.addOrReplaceChild("ash_cap_fold",
                CubeListBuilder.create()
                        .texOffs(216, 93).addBox(-3.5F, -2.6F, -3.5F, 7F, 4F, 7F)
                        .texOffs(132, 145).addBox(-2.4F, -4.2F, -3.1F, 6F, 2F, 6F),
                PartPose.offsetAndRotation(0.3F, -4.2F, 0F, 0.10472F, 0F, 0.15708F));
        PartDefinition ashCapBend = ashCapFold.addOrReplaceChild("ash_cap_bend",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-2.5F, -4.8F, -2.5F, 5F, 6F, 5F),
                PartPose.offsetAndRotation(0.6F, -3.2F, 0F, 0.66323F, 0F, 1.1519F));
        ashCapBend.addOrReplaceChild("ash_cap_tip",
                CubeListBuilder.create()
                        .texOffs(0, 136).addBox(-1.5F, -4.5F, -1.5F, 3F, 6F, 3F)
                        .texOffs(162, 175).addBox(-1F, -7.5F, -1F, 2F, 4F, 2F, new CubeDeformation(0.12F))
                        .texOffs(170, 175).addBox(-1.5F, -10F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0.2F, -3.6F, 0F, 0.31416F, 0F, 0.8203F));
        PartDefinition brokenToy = armRight.addOrReplaceChild("broken_toy",
                CubeListBuilder.create()
                        .texOffs(132, 187).addBox(-8F, -3F, -2F, 9F, 1F, 4F)
                        .texOffs(100, 197).addBox(-7.7F, -2.6F, -2.5F, 3F, 3F, 1F)
                        .texOffs(108, 197).addBox(-7.7F, -2.6F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        brokenToy.addOrReplaceChild("toy_horse",
                CubeListBuilder.create()
                        .texOffs(116, 197).addBox(-6F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(120, 197).addBox(-6F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(124, 197).addBox(-1F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(128, 197).addBox(-1F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(24, 161).addBox(-6.5F, -5.6F, -2F, 7F, 3F, 4F)
                        .texOffs(46, 161).addBox(-4.6F, -6F, -2F, 3F, 3F, 4F, new CubeDeformation(0.12F))
                        .texOffs(182, 175).addBox(-7.6F, -9F, -1F, 3F, 4F, 2F)
                        .texOffs(192, 175).addBox(-9.8F, -10.4F, -1.5F, 5F, 3F, 3F)
                        .texOffs(132, 197).addBox(-6.4F, -11.8F, -0.9F, 1F, 2F, 2F)
                        .texOffs(158, 187).addBox(-4.8F, -9.4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(206, 217).addBox(0.2F, -5.4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(162, 187).addBox(1.2F, -5.2F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition starWreath = head.addOrReplaceChild("star_wreath",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3.6F, 5.6F));
        starWreath.addOrReplaceChild("star_wreath_bit0",
                CubeListBuilder.create()
                        .texOffs(138, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        starWreath.addOrReplaceChild("star_wreath_bit1",
                CubeListBuilder.create()
                        .texOffs(152, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        starWreath.addOrReplaceChild("star_wreath_bit2",
                CubeListBuilder.create()
                        .texOffs(166, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        starWreath.addOrReplaceChild("star_wreath_bit3",
                CubeListBuilder.create()
                        .texOffs(180, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        starWreath.addOrReplaceChild("star_wreath_bit4",
                CubeListBuilder.create()
                        .texOffs(194, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        starWreath.addOrReplaceChild("star_wreath_bit5",
                CubeListBuilder.create()
                        .texOffs(208, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        starWreath.addOrReplaceChild("star_wreath_bit6",
                CubeListBuilder.create()
                        .texOffs(222, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        starWreath.addOrReplaceChild("star_wreath_bit7",
                CubeListBuilder.create()
                        .texOffs(236, 197).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        starWreath.addOrReplaceChild("star_wreath_bit8",
                CubeListBuilder.create()
                        .texOffs(0, 201).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        starWreath.addOrReplaceChild("star_wreath_bit9",
                CubeListBuilder.create()
                        .texOffs(14, 201).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        starWreath.addOrReplaceChild("star_wreath_bit10",
                CubeListBuilder.create()
                        .texOffs(28, 201).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        starWreath.addOrReplaceChild("star_wreath_bit11",
                CubeListBuilder.create()
                        .texOffs(42, 201).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        starWreath.addOrReplaceChild("star_0",
                CubeListBuilder.create()
                        .texOffs(244, 153).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(212, 217).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(230, 211).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        starWreath.addOrReplaceChild("star_1",
                CubeListBuilder.create()
                        .texOffs(248, 153).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(224, 217).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(236, 211).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.1781F));
        starWreath.addOrReplaceChild("star_2",
                CubeListBuilder.create()
                        .texOffs(252, 153).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(236, 217).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(242, 211).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        starWreath.addOrReplaceChild("star_3",
                CubeListBuilder.create()
                        .texOffs(60, 161).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(0, 220).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(248, 211).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7489F));
        starWreath.addOrReplaceChild("star_4",
                CubeListBuilder.create()
                        .texOffs(64, 161).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(12, 220).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(0, 214).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        starWreath.addOrReplaceChild("star_5",
                CubeListBuilder.create()
                        .texOffs(68, 161).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(24, 220).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(6, 214).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3197F));
        starWreath.addOrReplaceChild("star_6",
                CubeListBuilder.create()
                        .texOffs(72, 161).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(36, 220).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(12, 214).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        starWreath.addOrReplaceChild("star_7",
                CubeListBuilder.create()
                        .texOffs(76, 161).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(48, 220).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(18, 214).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.8905F));
        PartDefinition glimmerBeetle = head.addOrReplaceChild("glimmer_beetle",
                CubeListBuilder.create()
                        .texOffs(20, 105).addBox(-4F, -8.6F, -2F, 8F, 7F, 4F)
                        .texOffs(176, 81).addBox(-3F, -9.4F, -1.2F, 6F, 9F, 3F, new CubeDeformation(-0.04F))
                        .texOffs(80, 161).addBox(-3F, -7.6F, -3F, 6F, 5F, 2F, new CubeDeformation(-0.02F))
                        .texOffs(12, 136).addBox(-3F, -7.5F, 1F, 6F, 6F, 3F, new CubeDeformation(-0.02F))
                        .texOffs(96, 161).addBox(-2.5F, -11.5F, -2.6F, 5F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -8.1F, 0.6F, -0.24435F, 0.73304F, 0F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_left",
                CubeListBuilder.create()
                        .texOffs(60, 220).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(248, 217).addBox(4F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -7.9F, 0.8F, 0F, -0.10472F, -0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_right",
                CubeListBuilder.create()
                        .texOffs(72, 220).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(252, 217).addBox(-5F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -7.9F, 0.8F, 0F, 0.10472F, 0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_left",
                CubeListBuilder.create()
                        .texOffs(84, 220).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(250, 197).addBox(4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -5.2F, 0.8F, 0F, -0.10472F, -0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_right",
                CubeListBuilder.create()
                        .texOffs(96, 220).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(56, 201).addBox(-5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -5.2F, 0.8F, 0F, 0.10472F, 0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_left",
                CubeListBuilder.create()
                        .texOffs(108, 220).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(60, 201).addBox(4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -2.4F, 0.8F, 0F, -0.10472F, 0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_right",
                CubeListBuilder.create()
                        .texOffs(120, 220).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(64, 201).addBox(-5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -2.4F, 0.8F, 0F, 0.10472F, -0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_left",
                CubeListBuilder.create()
                        .texOffs(166, 187).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(132, 220).addBox(-0.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(1.4F, -11.2F, 0F, 0.45379F, 0F, 0.48869F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_right",
                CubeListBuilder.create()
                        .texOffs(170, 187).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(140, 220).addBox(-2.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-1.4F, -11.2F, 0F, 0.45379F, 0F, -0.48869F));
        PartDefinition skippingStone = armRight.addOrReplaceChild("skipping_stone",
                CubeListBuilder.create()
                        .texOffs(156, 145).addBox(-7.5F, -4.4F, -3F, 10F, 2F, 6F, new CubeDeformation(-0.16F))
                        .texOffs(84, 116).addBox(-6.5F, -4.4F, -4F, 8F, 2F, 8F, new CubeDeformation(-0.19F))
                        .texOffs(174, 187).addBox(-4F, -3.15F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition skippingStone2 = skippingStone.addOrReplaceChild("skipping_stone_2",
                CubeListBuilder.create()
                        .texOffs(114, 161).addBox(-3.6F, -2.8F, -2.2F, 8F, 2F, 5F, new CubeDeformation(-0.16F))
                        .texOffs(30, 136).addBox(-2.6F, -2.8F, -3.2F, 6F, 2F, 7F, new CubeDeformation(-0.19F))
                        .texOffs(186, 187).addBox(-1.1F, -1.55F, -1.2F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-2.6F, -4.6F, 0F, 0F, 0.13963F, -0.034907F));
        skippingStone2.addOrReplaceChild("skipping_stone_3",
                CubeListBuilder.create()
                        .texOffs(198, 187).addBox(-3.3F, -2F, -1.8F, 6F, 2F, 3F, new CubeDeformation(-0.16F))
                        .texOffs(140, 161).addBox(-2.3F, -2F, -2.8F, 4F, 2F, 5F, new CubeDeformation(-0.19F))
                        .texOffs(216, 187).addBox(-1.8F, -0.75F, -1.8F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, -0.27925F, 0.05236F));
        PartDefinition raven = head.addOrReplaceChild("raven",
                CubeListBuilder.create()
                        .texOffs(24, 214).addBox(-0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(28, 214).addBox(-0.8F, -2F, 0.8F, 1F, 2F, 1F)
                        .texOffs(32, 214).addBox(0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(36, 214).addBox(0.8F, -2F, 0.8F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.6F, -8.1F, 0.6F, 0F, -0.20944F, 0F));
        PartDefinition ravenBody = raven.addOrReplaceChild("raven_body",
                CubeListBuilder.create()
                        .texOffs(116, 116).addBox(-4F, -4.6F, -2.5F, 9F, 5F, 5F)
                        .texOffs(208, 175).addBox(3.4F, -3.4F, -2F, 5F, 2F, 4F)
                        .texOffs(68, 201).addBox(7F, -3F, -1.5F, 4F, 1F, 3F)
                        .texOffs(56, 136).addBox(-2.5F, -4.2F, -3F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, 0F, 0F, 0F, 0.41888F));
        ravenBody.addOrReplaceChild("raven_head",
                CubeListBuilder.create()
                        .texOffs(84, 136).addBox(-3F, -5F, -2F, 5F, 5F, 4F)
                        .texOffs(82, 201).addBox(-6.4F, -3.6F, -1F, 4F, 2F, 2F)
                        .texOffs(40, 214).addBox(-8F, -3F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, -0.34907F));
        PartDefinition greyApple = armRight.addOrReplaceChild("grey_apple",
                CubeListBuilder.create()
                        .texOffs(94, 201).addBox(-1F, -2.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        greyApple.addOrReplaceChild("apple_body",
                CubeListBuilder.create()
                        .texOffs(100, 37).addBox(-2F, -8.5F, -3.5F, 5F, 8F, 7F)
                        .texOffs(44, 105).addBox(2F, -7.5F, -2.5F, 2F, 6F, 5F)
                        .texOffs(158, 161).addBox(-1F, -9.5F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.03F))
                        .texOffs(176, 161).addBox(-5F, -3.8F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.03F))
                        .texOffs(226, 175).addBox(-4F, -2F, -2F, 4F, 2F, 4F, new CubeDeformation(-0.05F))
                        .texOffs(194, 161).addBox(-5.5F, -8.6F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.06F))
                        .texOffs(242, 175).addBox(-4.5F, -9.6F, -2F, 3F, 2F, 4F)
                        .texOffs(102, 136).addBox(-2.7F, -7F, -2.5F, 1F, 4F, 5F, new CubeDeformation(-0.04F))
                        .texOffs(0, 181).addBox(-0.6F, -13.4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(46, 214).addBox(0.2F, -13F, -1F, 4F, 1F, 2F, new CubeDeformation(0.05F))
                        .texOffs(148, 220).addBox(3.6F, -12.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0.73304F, 0F));
        PartDefinition smallSerpent = head.addOrReplaceChild("small_serpent",
                CubeListBuilder.create()
                        .texOffs(144, 116).addBox(-5F, -2F, -4F, 10F, 2F, 8F)
                        .texOffs(194, 81).addBox(-4F, -2F, -5F, 8F, 2F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(212, 161).addBox(-3.2F, -4F, -2.6F, 7F, 2F, 5F)
                        .texOffs(58, 214).addBox(4.6F, -1.6F, 1F, 4F, 1F, 2F)
                        .texOffs(154, 220).addBox(8F, -2.2F, 1.5F, 2F, 1F, 1F),
                PartPose.offset(0F, -8.1F, 0.4F));
        PartDefinition serpentNeck = smallSerpent.addOrReplaceChild("serpent_neck",
                CubeListBuilder.create()
                        .texOffs(236, 161).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.2F, -3.4F, 0F, 0F, 0F, 0.76794F));
        PartDefinition serpentBend = serpentNeck.addOrReplaceChild("serpent_bend",
                CubeListBuilder.create()
                        .texOffs(244, 161).addBox(-1F, -5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -1.6057F));
        PartDefinition serpentTop = serpentBend.addOrReplaceChild("serpent_top",
                CubeListBuilder.create()
                        .texOffs(228, 187).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, -4.4F, 0F, 0F, 0F, 1.0821F));
        serpentTop.addOrReplaceChild("serpent_head",
                CubeListBuilder.create()
                        .texOffs(0, 168).addBox(-4F, -2.4F, -2F, 6F, 3F, 4F)
                        .texOffs(160, 220).addBox(-7F, -0.6F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, 0F, 0F, 0F, -0.31416F));
        head.addOrReplaceChild("rain_hat",
                CubeListBuilder.create()
                        .texOffs(140, 20).addBox(-8.5F, -0.6F, -7.5F, 17F, 1F, 15F)
                        .texOffs(94, 0).addBox(-7.5F, -0.6F, -8.5F, 15F, 1F, 17F, new CubeDeformation(-0.04F))
                        .texOffs(124, 37).addBox(-6.5F, -2.4F, -6.5F, 13F, 2F, 13F)
                        .texOffs(0, 93).addBox(-5F, -4.2F, -5F, 10F, 2F, 10F)
                        .texOffs(114, 136).addBox(-3.5F, -6F, -3.5F, 7F, 2F, 7F)
                        .texOffs(4, 181).addBox(-2F, -7.8F, -2F, 4F, 2F, 4F)
                        .texOffs(102, 201).addBox(-0.5F, -9.8F, -0.5F, 1F, 3F, 1F)
                        .texOffs(168, 220).addBox(-8.4F, 1F, -4F, 1F, 1F, 1F)
                        .texOffs(70, 214).addBox(-8.2F, 1.4F, 3F, 1F, 2F, 1F)
                        .texOffs(172, 220).addBox(7.4F, 1F, -5F, 1F, 1F, 1F)
                        .texOffs(74, 214).addBox(7.3F, 1.4F, 1F, 1F, 2F, 1F)
                        .texOffs(176, 220).addBox(-4F, 1F, -8.3F, 1F, 1F, 1F)
                        .texOffs(78, 214).addBox(3.4F, 1.4F, -8.2F, 1F, 2F, 1F)
                        .texOffs(180, 220).addBox(-2F, 1F, 7.3F, 1F, 1F, 1F)
                        .texOffs(82, 214).addBox(5F, 1.4F, 7.2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, 0.05236F, 0F, -0.069813F));
        PartDefinition frog = head.addOrReplaceChild("frog",
                CubeListBuilder.create()
                        .texOffs(58, 105).addBox(-5F, -6F, -5F, 10F, 5F, 6F)
                        .texOffs(142, 136).addBox(-4F, -4.4F, 0F, 8F, 4F, 5F)
                        .texOffs(236, 187).addBox(-3F, -2.6F, 4F, 6F, 2F, 3F)
                        .texOffs(20, 181).addBox(2.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(32, 181).addBox(-5.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(20, 168).addBox(-3.5F, -1.8F, -4.7F, 7F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0F, 0.12217F, 0F));
        frog.addOrReplaceChild("frog_knee_left",
                CubeListBuilder.create()
                        .texOffs(90, 105).addBox(-0.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(44, 168).addBox(-1F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, 3.4F, -0.17453F, -0.24435F, 0.17453F));
        frog.addOrReplaceChild("frog_knee_right",
                CubeListBuilder.create()
                        .texOffs(104, 105).addBox(-1.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(62, 168).addBox(-2F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, 3.4F, -0.17453F, 0.24435F, -0.17453F));
        frog.addOrReplaceChild("frog_hand_left",
                CubeListBuilder.create()
                        .texOffs(86, 214).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(90, 214).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(3.4F, -2F, -4.4F));
        frog.addOrReplaceChild("frog_hand_right",
                CubeListBuilder.create()
                        .texOffs(100, 214).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(104, 214).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(-3.4F, -2F, -4.4F));
        PartDefinition tongs = armRight.addOrReplaceChild("tongs",
                CubeListBuilder.create()
                        .texOffs(106, 201).addBox(-3F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition tongsIn = tongs.addOrReplaceChild("tongs_in",
                CubeListBuilder.create()
                        .texOffs(246, 126).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(252, 161).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, 0.35F, 0F, 0F, 0.41888F));
        tongsIn.addOrReplaceChild("tongs_jaw_in",
                CubeListBuilder.create()
                        .texOffs(44, 181).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(184, 220).addBox(-1.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, -0.59341F));
        PartDefinition tongsOut = tongs.addOrReplaceChild("tongs_out",
                CubeListBuilder.create()
                        .texOffs(250, 126).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(80, 168).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, -0.35F, 0F, 0F, -0.41888F));
        tongsOut.addOrReplaceChild("tongs_jaw_out",
                CubeListBuilder.create()
                        .texOffs(48, 181).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(190, 220).addBox(-0.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, 0.59341F));
        tongs.addOrReplaceChild("tongs_ember",
                CubeListBuilder.create()
                        .texOffs(52, 181).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F)
                        .texOffs(84, 168).addBox(-1F, -2.5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2F, -14.4F, 0F, 0F, 0F, 0.20944F));
        PartDefinition giltCirclet = head.addOrReplaceChild("gilt_circlet",
                CubeListBuilder.create()
                        .texOffs(160, 67).addBox(-5.5F, -2F, -5F, 11F, 3F, 10F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, -0.05236F, 0F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point0",
                CubeListBuilder.create()
                        .texOffs(114, 201).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(114, 214).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(120, 214).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(124, 214).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offset(0F, -1.6F, -5F));
        giltCirclet.addOrReplaceChild("circlet_point1",
                CubeListBuilder.create()
                        .texOffs(124, 201).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(130, 214).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(136, 214).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(140, 214).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1.6F, 5F, 0F, 3.1416F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point2",
                CubeListBuilder.create()
                        .texOffs(134, 201).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(146, 214).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(152, 214).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(156, 214).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5.5F, -1.6F, 0F, 0F, -1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point3",
                CubeListBuilder.create()
                        .texOffs(144, 201).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(162, 214).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(168, 214).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(172, 214).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5.5F, -1.6F, 0F, 0F, 1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_low0",
                CubeListBuilder.create()
                        .texOffs(0, 192).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(196, 220).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low1",
                CubeListBuilder.create()
                        .texOffs(8, 192).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(200, 220).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low2",
                CubeListBuilder.create()
                        .texOffs(16, 192).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(204, 220).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, 4.5F));
        giltCirclet.addOrReplaceChild("circlet_low3",
                CubeListBuilder.create()
                        .texOffs(24, 192).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(208, 220).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, 4.5F));
        PartDefinition handMirror = armRight.addOrReplaceChild("hand_mirror",
                CubeListBuilder.create()
                        .texOffs(92, 168).addBox(-1.5F, -3F, -1F, 2F, 5F, 2F)
                        .texOffs(32, 192).addBox(-2F, 1.5F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        handMirror.addOrReplaceChild("mirror_glass",
                CubeListBuilder.create()
                        .texOffs(154, 201).addBox(-1F, -2.4F, -0.7F, 2F, 3F, 1F)
                        .texOffs(236, 37).addBox(-4F, -15F, -0.5F, 8F, 13F, 1F)
                        .texOffs(118, 105).addBox(-5.5F, -13.5F, -0.5F, 11F, 10F, 1F, new CubeDeformation(0.05F))
                        .texOffs(168, 136).addBox(-4.5F, -12.5F, -0.8F, 9F, 8F, 1F)
                        .texOffs(242, 67).addBox(-3F, -14F, -0.8F, 6F, 11F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(212, 220).addBox(-0.5F, -16F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -2.6F, 0F, -0.13963F, 0.69813F, 0F));
        PartDefinition skippingVine = chest.addOrReplaceChild("skipping_vine",
                CubeListBuilder.create()
                        .texOffs(66, 181).addBox(5.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F))
                        .texOffs(74, 181).addBox(-7.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F)),
                PartPose.offset(0F, -3.4F, 0F));
        skippingVine.addOrReplaceChild("vine_0_left",
                CubeListBuilder.create()
                        .texOffs(100, 168).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(178, 214).addBox(0.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(6.6F, 0F, 0F, 0F, 0F, 0.41451F));
        skippingVine.addOrReplaceChild("vine_0_right",
                CubeListBuilder.create()
                        .texOffs(104, 168).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(188, 214).addBox(-3.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-6.6F, 0F, 0F, 0F, 0F, -0.41451F));
        skippingVine.addOrReplaceChild("vine_1_left",
                CubeListBuilder.create()
                        .texOffs(108, 168).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(198, 214).addBox(0.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(208, 214).addBox(-2.8F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.8F, -5F, 0F, 0F, 0F, -0.11488F));
        skippingVine.addOrReplaceChild("vine_1_right",
                CubeListBuilder.create()
                        .texOffs(112, 168).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(218, 214).addBox(-3.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(228, 214).addBox(-0.2F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.8F, -5F, 0F, 0F, 0F, 0.11488F));
        skippingVine.addOrReplaceChild("vine_2_left",
                CubeListBuilder.create()
                        .texOffs(116, 168).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(238, 214).addBox(0.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.2F, -10.2F, 0F, 0F, 0F, -0.65108F));
        skippingVine.addOrReplaceChild("vine_2_right",
                CubeListBuilder.create()
                        .texOffs(120, 168).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(0, 217).addBox(-3.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.2F, -10.2F, 0F, 0F, 0F, 0.65108F));
        skippingVine.addOrReplaceChild("vine_3_left",
                CubeListBuilder.create()
                        .texOffs(124, 168).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(10, 217).addBox(0.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(20, 217).addBox(-2.8F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(5F, -14.4F, 0F, 0.010472F, 0.010472F, -1.2611F));
        skippingVine.addOrReplaceChild("vine_3_right",
                CubeListBuilder.create()
                        .texOffs(128, 168).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(30, 217).addBox(-3.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(40, 217).addBox(-0.2F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, -14.4F, 0F, 0.010472F, -0.010472F, 1.2611F));
        PartDefinition bee = head.addOrReplaceChild("bee",
                CubeListBuilder.create()
                        .texOffs(40, 93).addBox(-4F, -3F, -3F, 8F, 6F, 6F)
                        .texOffs(180, 116).addBox(-5F, -2.4F, -2.4F, 10F, 5F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(188, 145).addBox(-7F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(216, 220).addBox(4.6F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(248, 214).addBox(-3.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(252, 214).addBox(-3.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(50, 217).addBox(-0.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(54, 217).addBox(-0.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(58, 217).addBox(2.9F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(62, 217).addBox(2.9F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(222, 220).addBox(-8.4F, -2.8F, -1.5F, 2F, 1F, 1F)
                        .texOffs(228, 220).addBox(-8.4F, -2.8F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -15.2F, 0F, 0F, 0.31416F, 0.13963F));
        bee.addOrReplaceChild("bee_wing_left",
                CubeListBuilder.create()
                        .texOffs(132, 168).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(66, 217).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, 1.2F, -0.45379F, 0F, 0.24435F));
        bee.addOrReplaceChild("bee_wing_right",
                CubeListBuilder.create()
                        .texOffs(146, 168).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(72, 217).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, -1.2F, 0.45379F, 0F, 0.24435F));
        PartDefinition paperHat = head.addOrReplaceChild("paper_hat",
                CubeListBuilder.create()
                        .texOffs(44, 192).addBox(-7F, -2.4F, -5.2F, 14F, 4F, 1F)
                        .texOffs(74, 192).addBox(-7F, -2.4F, 4.2F, 14F, 4F, 1F)
                        .texOffs(230, 81).addBox(-7F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F))
                        .texOffs(68, 93).addBox(6F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0.069813F, 0F, -0.087266F));
        paperHat.addOrReplaceChild("paper_peak0",
                CubeListBuilder.create()
                        .texOffs(142, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, -1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_peak1",
                CubeListBuilder.create()
                        .texOffs(164, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, 1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_ridge",
                CubeListBuilder.create()
                        .texOffs(88, 93).addBox(-4.5F, -4.5F, -1.5F, 9F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0F, 0F, 0.7854F));
        PartDefinition paperBird = armRight.addOrReplaceChild("paper_bird",
                CubeListBuilder.create()
                        .texOffs(160, 201).addBox(-2.5F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition paperBody = paperBird.addOrReplaceChild("paper_body",
                CubeListBuilder.create()
                        .texOffs(82, 181).addBox(-3F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(78, 217).addBox(-2F, -0.4F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.6F, -1.6F, 0F, 0F, 0.66323F, 0F));
        paperBody.addOrReplaceChild("paper_wing_left",
                CubeListBuilder.create()
                        .texOffs(100, 181).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(104, 192).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(114, 192).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, 0.9F, -0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_wing_right",
                CubeListBuilder.create()
                        .texOffs(114, 181).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(120, 192).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(130, 192).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, -0.9F, 0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_neck",
                CubeListBuilder.create()
                        .texOffs(188, 136).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                        .texOffs(234, 220).addBox(-3.6F, -7.6F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0F, -0.87266F));
        paperBody.addOrReplaceChild("paper_tail",
                CubeListBuilder.create()
                        .texOffs(128, 181).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F)
                        .texOffs(168, 201).addBox(-0.5F, -8F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(2.4F, -1.8F, 0F, 0F, 0F, 1.0123F));
        PartDefinition shellHat = head.addOrReplaceChild("shell_hat",
                CubeListBuilder.create()
                        .texOffs(124, 53).addBox(-5.5F, -1.4F, -5.5F, 11F, 3F, 11F)
                        .texOffs(204, 20).addBox(4F, -7F, -4F, 2F, 8F, 8F, new CubeDeformation(-0.04F))
                        .texOffs(210, 116).addBox(4F, -8F, -4F, 4F, 2F, 8F)
                        .texOffs(0, 126).addBox(4F, 0F, -4F, 4F, 2F, 8F)
                        .texOffs(202, 145).addBox(4F, -6F, -5F, 4F, 6F, 2F, new CubeDeformation(0.04F))
                        .texOffs(214, 145).addBox(4F, -6F, 3F, 4F, 6F, 2F, new CubeDeformation(0.04F))
                        .texOffs(234, 116).addBox(7F, -9F, -4F, 2F, 2F, 8F, new CubeDeformation(0.06F))
                        .texOffs(24, 126).addBox(7F, 1F, -4F, 2F, 2F, 8F, new CubeDeformation(0.06F))
                        .texOffs(44, 126).addBox(7F, -7F, -6F, 2F, 8F, 2F, new CubeDeformation(0.08F))
                        .texOffs(52, 126).addBox(7F, -7F, 4F, 2F, 8F, 2F, new CubeDeformation(0.08F))
                        .texOffs(250, 81).addBox(7F, -8F, -5F, 2F, 10F, 1F, new CubeDeformation(0.03F))
                        .texOffs(244, 93).addBox(7F, -8F, 4F, 2F, 10F, 1F, new CubeDeformation(0.03F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0F, 0.69813F, 0.05236F));
        PartDefinition shell0 = shellHat.addOrReplaceChild("shell_0",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4F, -5F, -5F, 4F, 10F, 10F)
                        .texOffs(28, 0).addBox(-3.6F, -5F, -5F, 1F, 10F, 10F, new CubeDeformation(0.08F)),
                PartPose.offset(4.2F, -3.2F, 0F));
        PartDefinition shell1 = shell0.addOrReplaceChild("shell_1",
                CubeListBuilder.create()
                        .texOffs(224, 20).addBox(-4F, -4F, -4F, 4F, 8F, 8F)
                        .texOffs(0, 37).addBox(-3.6F, -4F, -4F, 1F, 8F, 8F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.10472F));
        PartDefinition shell2 = shell1.addOrReplaceChild("shell_2",
                CubeListBuilder.create()
                        .texOffs(112, 93).addBox(-4F, -3F, -3F, 4F, 6F, 6F)
                        .texOffs(132, 93).addBox(-3.6F, -3F, -3F, 1F, 6F, 6F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.20944F));
        PartDefinition shell3 = shell2.addOrReplaceChild("shell_3",
                CubeListBuilder.create()
                        .texOffs(226, 145).addBox(-3F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(240, 145).addBox(-2.6F, -2F, -2F, 1F, 4F, 4F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.2618F));
        PartDefinition shell4 = shell3.addOrReplaceChild("shell_4",
                CubeListBuilder.create()
                        .texOffs(172, 201).addBox(-3F, -1F, -1F, 3F, 2F, 2F)
                        .texOffs(182, 201).addBox(-2.6F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.27925F));
        shell4.addOrReplaceChild("shell_5",
                CubeListBuilder.create()
                        .texOffs(244, 220).addBox(-2F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(250, 220).addBox(-1.6F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.31416F));
        head.addOrReplaceChild("moon_ball",
                CubeListBuilder.create()
                        .texOffs(0, 153).addBox(-6F, -8F, -2F, 12F, 4F, 4F)
                        .texOffs(18, 37).addBox(-2F, -12F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.005F))
                        .texOffs(34, 37).addBox(-2F, -8F, -6F, 4F, 4F, 12F, new CubeDeformation(-0.01F))
                        .texOffs(146, 93).addBox(-5.5F, -9F, -3F, 11F, 6F, 6F, new CubeDeformation(-0.015F))
                        .texOffs(158, 0).addBox(-3F, -11.5F, -3F, 6F, 11F, 6F, new CubeDeformation(-0.02F))
                        .texOffs(182, 0).addBox(-3F, -9F, -5.5F, 6F, 6F, 11F, new CubeDeformation(-0.025F))
                        .texOffs(168, 53).addBox(-5F, -9.5F, -3.5F, 10F, 7F, 7F, new CubeDeformation(-0.03F))
                        .texOffs(216, 0).addBox(-3.5F, -11F, -3.5F, 7F, 10F, 7F, new CubeDeformation(-0.035F))
                        .texOffs(0, 20).addBox(-3.5F, -9.5F, -5F, 7F, 7F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(66, 37).addBox(-4.5F, -10F, -4F, 9F, 8F, 8F, new CubeDeformation(-0.045F))
                        .texOffs(34, 20).addBox(-4F, -10.5F, -4F, 8F, 9F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(66, 20).addBox(-4F, -10F, -4.5F, 8F, 8F, 9F, new CubeDeformation(-0.055F)),
                PartPose.offset(0F, -8.2F, 0F));
        PartDefinition minersCandle = head.addOrReplaceChild("miners_candle",
                CubeListBuilder.create()
                        .texOffs(202, 53).addBox(-6F, 0F, -7.5F, 12F, 1F, 13F)
                        .texOffs(202, 67).addBox(-5F, -3F, -4.8F, 10F, 3F, 10F)
                        .texOffs(32, 153).addBox(-2F, -2.4F, -9.2F, 4F, 3F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, -0.069813F, 0F, 0F));
        PartDefinition candle = minersCandle.addOrReplaceChild("candle",
                CubeListBuilder.create()
                        .texOffs(60, 126).addBox(-1.5F, -7F, -1.5F, 3F, 7F, 3F)
                        .texOffs(136, 192).addBox(-2.2F, -4.4F, -1F, 1F, 4F, 1F)
                        .texOffs(188, 201).addBox(1.2F, -5.6F, -0.6F, 1F, 3F, 1F)
                        .texOffs(0, 222).addBox(-0.5F, -8F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, -7.3F, 0.069813F, 0F, 0F));
        candle.addOrReplaceChild("candle_flame",
                CubeListBuilder.create()
                        .texOffs(134, 181).addBox(-1.5F, -3.4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(192, 201).addBox(-1F, -5F, -1F, 2F, 2F, 2F)
                        .texOffs(90, 217).addBox(-0.5F, -6.4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -7.8F, 0F));
        PartDefinition clod = armRight.addOrReplaceChild("clod",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-7F, -8F, -4F, 10F, 6F, 8F)
                        .texOffs(196, 136).addBox(-5.5F, -10F, -3F, 7F, 3F, 6F)
                        .texOffs(222, 136).addBox(-8.4F, -6.5F, -2.5F, 3F, 4F, 5F)
                        .texOffs(50, 153).addBox(-5F, -3F, -3F, 6F, 2F, 6F)
                        .texOffs(160, 168).addBox(1.6F, -9F, -2F, 3F, 3F, 4F)
                        .texOffs(140, 192).addBox(-6.6F, -2.4F, 1F, 1F, 4F, 1F)
                        .texOffs(200, 201).addBox(-7.6F, -3F, -2F, 1F, 3F, 1F)
                        .texOffs(146, 181).addBox(1.6F, -2.4F, 0.6F, 1F, 5F, 1F)
                        .texOffs(144, 192).addBox(2.6F, -6.4F, -1F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        clod.addOrReplaceChild("clod_shoot",
                CubeListBuilder.create()
                        .texOffs(150, 181).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(94, 217).addBox(-3.5F, -6F, -1F, 3F, 1F, 2F)
                        .texOffs(104, 217).addBox(0.4F, -7F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-3.4F, -9.6F, 0F, 0F, 0F, -0.17453F));
        clod.addOrReplaceChild("clod_sprig",
                CubeListBuilder.create()
                        .texOffs(204, 201).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                        .texOffs(114, 217).addBox(-0.5F, -4F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, 0.6F, 0F, 0F, 0.34907F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
