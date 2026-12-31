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
                        .texOffs(42, 144).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition chestBulk = chest.addOrReplaceChild("chest_bulk",
                CubeListBuilder.create()
                        .texOffs(16, 135).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(66, 159).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(34, 135).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(84, 38).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(122, 116).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(78, 159).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(16, 172).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(100, 159).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(224, 178).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(24, 172).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(112, 159).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(230, 178).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(124, 159).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(198, 204).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(136, 159).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(206, 204).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(32, 191).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(32, 172).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(148, 159).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(156, 159).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(164, 159).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(68, 105).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(102, 20).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(122, 20).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(214, 54).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(152, 116).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(60, 172).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(72, 172).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(244, 126).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(240, 135).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(84, 172).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(60, 191).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(96, 172).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(172, 159).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(180, 159).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(188, 159).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(92, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(96, 105).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(124, 172).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(142, 172).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(154, 172).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(62, 144).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(248, 135).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(166, 172).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(52, 135).addBox(-4F, -7F, -3.54F, 8F, 7F, 1F)
                        .texOffs(88, 191).addBox(-2F, -2F, -3.9F, 4F, 2F, 1F, new CubeDeformation(-0.34F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(114, 38).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(196, 159).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(236, 178).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(72, 144).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(84, 144).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(96, 144).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(108, 144).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(178, 172).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(98, 191).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(186, 172).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(102, 191).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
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
                        .texOffs(218, 159).addBox(-8.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(106, 191).addBox(-7.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(110, 191).addBox(-6.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(222, 159).addBox(7.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(114, 191).addBox(6.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(118, 191).addBox(5.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(214, 204).addBox(-5.5F, -6F, -0.5F, 11F, 1F, 1F)
                        .texOffs(0, 183).addBox(-2.5F, -6.5F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0.7854F, 0F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(194, 172).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(122, 191).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(128, 191).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(136, 191).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(148, 191).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(164, 191).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(182, 191).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(198, 191).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(216, 191).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(234, 191).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(0, 195).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(248, 191).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(10, 195).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(22, 195).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(38, 195).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(56, 195).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(72, 195).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(90, 195).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(108, 195).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(122, 195).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(144, 38).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(188, 38).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(70, 135).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(198, 172).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(238, 204).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(132, 195).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(226, 159).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(14, 183).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(64, 93).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(120, 144).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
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
                        .texOffs(132, 105).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(226, 68).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(246, 68).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(246, 93).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(144, 195).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(244, 204).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(98, 135).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(150, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(162, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(174, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(186, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(198, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(210, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(222, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(234, 195).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(0, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(12, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(24, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(36, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(0, 166).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(202, 172).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(214, 172).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(22, 183).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(246, 54).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(48, 198).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(246, 195).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(60, 198).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(68, 198).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(72, 198).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(46, 183).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.5F, -8.12F, -1.5F, 0F, 0.7854F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(252, 68).addBox(-0.5F, -6F, -0.5F, 1F, 8F, 1F)
                        .texOffs(52, 183).addBox(-1F, -5.5F, -1F, 2F, 2F, 2F)
                        .texOffs(184, 116).addBox(-4F, -6.5F, -4F, 8F, 1F, 8F)
                        .texOffs(148, 144).addBox(-3F, -7.5F, -3F, 6F, 1F, 6F)
                        .texOffs(128, 135).addBox(-2.5F, -10.5F, -2.5F, 5F, 3F, 5F)
                        .texOffs(60, 183).addBox(-1.5F, -11.5F, -1.5F, 3F, 1F, 3F)
                        .texOffs(72, 183).addBox(-1F, -13F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(232, 159).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(236, 159).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(172, 144).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.80285F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(80, 183).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(80, 198).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(250, 204).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(90, 183).addBox(-8F, -1F, -1.5F, 16F, 1F, 3F)
                        .texOffs(88, 198).addBox(-6F, -2F, -1F, 14F, 1F, 2F)
                        .texOffs(176, 144).addBox(6F, -4F, -2F, 3F, 3F, 4F, new CubeDeformation(-0.04F))
                        .texOffs(246, 159).addBox(7.5F, -7.5F, -2.5F, 1F, 5F, 1F)
                        .texOffs(0, 207).addBox(7.5F, -8.5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(250, 159).addBox(7.5F, -7.5F, 1.5F, 1F, 5F, 1F)
                        .texOffs(4, 207).addBox(7.5F, -8.5F, 1.5F, 1F, 1F, 1F, new CubeDeformation(0.15F))
                        .texOffs(148, 135).addBox(-5F, -7F, -1.5F, 6F, 5F, 3F)
                        .texOffs(216, 116).addBox(-4F, -8F, -1F, 4F, 7F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.2F, -8.12F, 1.2F, 0F, 0.7854F, 0F));
        PartDefinition bucketFull = chest.addOrReplaceChild("bucket_full",
                CubeListBuilder.create()
                        .texOffs(0, 126).addBox(-4F, -0.6F, -4F, 8F, 1F, 8F)
                        .texOffs(156, 105).addBox(-4F, 0.2F, -4F, 8F, 2F, 8F, new CubeDeformation(-0.14F))
                        .texOffs(188, 105).addBox(-3.5F, 1.8F, -3.5F, 7F, 3F, 7F, new CubeDeformation(-0.02F))
                        .texOffs(32, 126).addBox(-4F, 1.4F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.04F)),
                PartPose.offset(0F, -1.4F, -5.8F));
        bucketFull.addOrReplaceChild("bucket_bail",
                CubeListBuilder.create()
                        .texOffs(128, 183).addBox(-4.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(132, 183).addBox(3.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(8, 207).addBox(-4F, 2.6F, -0.6F, 8F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(136, 183).addBox(-1.5F, 2.2F, -1.1F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, -4F, -0.13963F, 0F, 0F));
        bucketFull.addOrReplaceChild("bucket_water",
                CubeListBuilder.create()
                        .texOffs(190, 144).addBox(-3F, -0.7F, -3F, 6F, 1F, 6F),
                PartPose.offset(0F, -0.6F, 0F));
        PartDefinition hoopHome = chest.addOrReplaceChild("hoop_home",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, -5F, -0.13963F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit0",
                CubeListBuilder.create()
                        .texOffs(120, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit1",
                CubeListBuilder.create()
                        .texOffs(132, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHome.addOrReplaceChild("hoop_home_bit2",
                CubeListBuilder.create()
                        .texOffs(144, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHome.addOrReplaceChild("hoop_home_bit3",
                CubeListBuilder.create()
                        .texOffs(156, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHome.addOrReplaceChild("hoop_home_bit4",
                CubeListBuilder.create()
                        .texOffs(168, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHome.addOrReplaceChild("hoop_home_bit5",
                CubeListBuilder.create()
                        .texOffs(180, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHome.addOrReplaceChild("hoop_home_bit6",
                CubeListBuilder.create()
                        .texOffs(192, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHome.addOrReplaceChild("hoop_home_bit7",
                CubeListBuilder.create()
                        .texOffs(204, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHome.addOrReplaceChild("hoop_home_bit8",
                CubeListBuilder.create()
                        .texOffs(216, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHome.addOrReplaceChild("hoop_home_bit9",
                CubeListBuilder.create()
                        .texOffs(228, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHome.addOrReplaceChild("hoop_home_bit10",
                CubeListBuilder.create()
                        .texOffs(240, 198).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHome.addOrReplaceChild("hoop_home_bit11",
                CubeListBuilder.create()
                        .texOffs(0, 201).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        chest.addOrReplaceChild("boat_home",
                CubeListBuilder.create()
                        .texOffs(28, 166).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(226, 172).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(238, 172).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(146, 183).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(250, 54).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(12, 201).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(24, 201).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(34, 201).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(252, 198).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(42, 201).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(170, 183).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.6F, 1.6F, -5F, 0.27925F, 0F, 0.62832F));
        PartDefinition ashCap = head.addOrReplaceChild("ash_cap",
                CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-5.5F, -1.8F, -5.5F, 11F, 3F, 11F)
                        .texOffs(84, 81).addBox(-4.5F, -4.6F, -4.5F, 9F, 3F, 9F),
                PartPose.offsetAndRotation(0F, -6.3F, 0F, -0.05236F, 0F, 0.05236F));
        PartDefinition ashCapFold = ashCap.addOrReplaceChild("ash_cap_fold",
                CubeListBuilder.create()
                        .texOffs(100, 93).addBox(-3.5F, -3.8F, -3.5F, 7F, 4F, 7F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.3F, -4.2F, 0F, 0.17453F, 0F, 0.41888F));
        PartDefinition ashCapBend = ashCapFold.addOrReplaceChild("ash_cap_bend",
                CubeListBuilder.create()
                        .texOffs(216, 105).addBox(-2.5F, -4F, -2.5F, 5F, 5F, 5F),
                PartPose.offsetAndRotation(0.6F, -3.2F, 0F, 0.34907F, 0F, 0.80285F));
        ashCapBend.addOrReplaceChild("ash_cap_tip",
                CubeListBuilder.create()
                        .texOffs(214, 144).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F)
                        .texOffs(226, 144).addBox(-2F, -6F, -2F, 4F, 3F, 4F),
                PartPose.offsetAndRotation(0.2F, -3.6F, 0F, 0.41888F, 0F, 0.73304F));
        PartDefinition brokenToy = armRight.addOrReplaceChild("broken_toy",
                CubeListBuilder.create()
                        .texOffs(0, 178).addBox(-8F, -3F, -2F, 9F, 1F, 4F)
                        .texOffs(176, 183).addBox(-7.7F, -2.6F, -2.5F, 3F, 3F, 1F)
                        .texOffs(184, 183).addBox(-7.7F, -2.6F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        brokenToy.addOrReplaceChild("toy_horse",
                CubeListBuilder.create()
                        .texOffs(192, 183).addBox(-6F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(196, 183).addBox(-6F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(200, 183).addBox(-1F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(204, 183).addBox(-1F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(0, 152).addBox(-6.5F, -5.6F, -2F, 7F, 3F, 4F)
                        .texOffs(242, 144).addBox(-4.6F, -6F, -2F, 3F, 3F, 4F, new CubeDeformation(0.12F))
                        .texOffs(56, 166).addBox(-7.6F, -9F, -1F, 3F, 4F, 2F)
                        .texOffs(66, 166).addBox(-9.8F, -10.4F, -1.5F, 5F, 3F, 3F)
                        .texOffs(208, 183).addBox(-6.4F, -11.8F, -0.9F, 1F, 2F, 2F)
                        .texOffs(250, 172).addBox(-4.8F, -9.4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(26, 207).addBox(0.2F, -5.4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(26, 178).addBox(1.2F, -5.2F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition starWreath = head.addOrReplaceChild("star_wreath",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3.6F, 5.6F));
        starWreath.addOrReplaceChild("star_wreath_bit0",
                CubeListBuilder.create()
                        .texOffs(214, 183).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        starWreath.addOrReplaceChild("star_wreath_bit1",
                CubeListBuilder.create()
                        .texOffs(228, 183).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        starWreath.addOrReplaceChild("star_wreath_bit2",
                CubeListBuilder.create()
                        .texOffs(242, 183).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        starWreath.addOrReplaceChild("star_wreath_bit3",
                CubeListBuilder.create()
                        .texOffs(0, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        starWreath.addOrReplaceChild("star_wreath_bit4",
                CubeListBuilder.create()
                        .texOffs(14, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        starWreath.addOrReplaceChild("star_wreath_bit5",
                CubeListBuilder.create()
                        .texOffs(28, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        starWreath.addOrReplaceChild("star_wreath_bit6",
                CubeListBuilder.create()
                        .texOffs(42, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        starWreath.addOrReplaceChild("star_wreath_bit7",
                CubeListBuilder.create()
                        .texOffs(56, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        starWreath.addOrReplaceChild("star_wreath_bit8",
                CubeListBuilder.create()
                        .texOffs(70, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        starWreath.addOrReplaceChild("star_wreath_bit9",
                CubeListBuilder.create()
                        .texOffs(84, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        starWreath.addOrReplaceChild("star_wreath_bit10",
                CubeListBuilder.create()
                        .texOffs(98, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        starWreath.addOrReplaceChild("star_wreath_bit11",
                CubeListBuilder.create()
                        .texOffs(112, 187).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        starWreath.addOrReplaceChild("star_0",
                CubeListBuilder.create()
                        .texOffs(22, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(32, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(50, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        starWreath.addOrReplaceChild("star_1",
                CubeListBuilder.create()
                        .texOffs(26, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(44, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(56, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.1781F));
        starWreath.addOrReplaceChild("star_2",
                CubeListBuilder.create()
                        .texOffs(30, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(56, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(62, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        starWreath.addOrReplaceChild("star_3",
                CubeListBuilder.create()
                        .texOffs(34, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(68, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(68, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7489F));
        starWreath.addOrReplaceChild("star_4",
                CubeListBuilder.create()
                        .texOffs(38, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(80, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(74, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        starWreath.addOrReplaceChild("star_5",
                CubeListBuilder.create()
                        .texOffs(42, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(92, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(80, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3197F));
        starWreath.addOrReplaceChild("star_6",
                CubeListBuilder.create()
                        .texOffs(46, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(104, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(86, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        starWreath.addOrReplaceChild("star_7",
                CubeListBuilder.create()
                        .texOffs(50, 152).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(116, 207).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(92, 201).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.8905F));
        PartDefinition glimmerBeetle = head.addOrReplaceChild("glimmer_beetle",
                CubeListBuilder.create()
                        .texOffs(128, 93).addBox(-4F, -8.6F, -2F, 8F, 7F, 4F)
                        .texOffs(120, 81).addBox(-3F, -9.4F, -1.2F, 6F, 9F, 3F, new CubeDeformation(-0.04F))
                        .texOffs(54, 152).addBox(-3F, -7.6F, -3F, 6F, 5F, 2F, new CubeDeformation(-0.02F))
                        .texOffs(70, 152).addBox(-3F, -7.5F, 1F, 6F, 6F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(84, 152).addBox(-2.5F, -11.5F, -2.6F, 5F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -8.1F, 0.6F, -0.41888F, 0.17453F, 0F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_left",
                CubeListBuilder.create()
                        .texOffs(128, 207).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(138, 207).addBox(3F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -7.9F, 0.8F, 0F, 0.41888F, -0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_right",
                CubeListBuilder.create()
                        .texOffs(142, 207).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(152, 207).addBox(-4F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -7.9F, 0.8F, 0F, -0.41888F, 0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_left",
                CubeListBuilder.create()
                        .texOffs(156, 207).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(126, 187).addBox(3F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -5.2F, 0.8F, 0F, 0.41888F, -0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_right",
                CubeListBuilder.create()
                        .texOffs(166, 207).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(130, 187).addBox(-4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -5.2F, 0.8F, 0F, -0.41888F, 0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_left",
                CubeListBuilder.create()
                        .texOffs(176, 207).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(134, 187).addBox(3F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -2.4F, 0.8F, 0F, 0.41888F, 0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_right",
                CubeListBuilder.create()
                        .texOffs(186, 207).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F)
                        .texOffs(138, 187).addBox(-4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -2.4F, 0.8F, 0F, -0.41888F, -0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_left",
                CubeListBuilder.create()
                        .texOffs(30, 178).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(196, 207).addBox(-0.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(1.4F, -11.2F, 0F, 0.45379F, 0F, 0.48869F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_right",
                CubeListBuilder.create()
                        .texOffs(34, 178).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(204, 207).addBox(-2.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-1.4F, -11.2F, 0F, 0.45379F, 0F, -0.48869F));
        PartDefinition skippingStone = armRight.addOrReplaceChild("skipping_stone",
                CubeListBuilder.create()
                        .texOffs(64, 126).addBox(-7.5F, -3.4F, -3.5F, 10F, 2F, 7F)
                        .texOffs(152, 93).addBox(-6.5F, -3.2F, -4.5F, 8F, 2F, 9F, new CubeDeformation(-0.1F))
                        .texOffs(38, 178).addBox(-4F, -4.8F, -1.5F, 3F, 2F, 3F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition skippingStone2 = skippingStone.addOrReplaceChild("skipping_stone_2",
                CubeListBuilder.create()
                        .texOffs(166, 135).addBox(-3.5F, -2.2F, -3F, 8F, 2F, 6F)
                        .texOffs(142, 187).addBox(-1F, -3.6F, -1F, 2F, 2F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(-2.6F, -4.6F, 0F, 0F, 0.41888F, -0.10472F));
        skippingStone2.addOrReplaceChild("skipping_stone_3",
                CubeListBuilder.create()
                        .texOffs(82, 166).addBox(-3F, -2F, -2F, 5F, 2F, 4F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, -0.69813F, 0.17453F));
        PartDefinition raven = head.addOrReplaceChild("raven",
                CubeListBuilder.create()
                        .texOffs(98, 201).addBox(-0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(102, 201).addBox(-0.8F, -2F, 0.8F, 1F, 2F, 1F)
                        .texOffs(106, 201).addBox(0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(110, 201).addBox(0.8F, -2F, 0.8F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.6F, -8.1F, 0.6F, 0F, -0.20944F, 0F));
        PartDefinition ravenBody = raven.addOrReplaceChild("raven_body",
                CubeListBuilder.create()
                        .texOffs(0, 116).addBox(-4F, -4.6F, -2.5F, 9F, 5F, 5F)
                        .texOffs(100, 166).addBox(3.4F, -3.4F, -2F, 5F, 2F, 4F)
                        .texOffs(150, 187).addBox(7F, -3F, -1.5F, 4F, 1F, 3F)
                        .texOffs(228, 116).addBox(-2.5F, -4.2F, -3F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, 0F, 0F, 0F, 0.41888F));
        ravenBody.addOrReplaceChild("raven_head",
                CubeListBuilder.create()
                        .texOffs(98, 126).addBox(-3F, -5F, -2F, 5F, 5F, 4F)
                        .texOffs(164, 187).addBox(-6.4F, -3.6F, -1F, 4F, 2F, 2F)
                        .texOffs(114, 201).addBox(-8F, -3F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, -0.34907F));
        PartDefinition greyApple = armRight.addOrReplaceChild("grey_apple",
                CubeListBuilder.create()
                        .texOffs(176, 187).addBox(-1F, -2.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        greyApple.addOrReplaceChild("apple_body",
                CubeListBuilder.create()
                        .texOffs(226, 0).addBox(-3F, -9.5F, -4F, 6F, 9F, 8F)
                        .texOffs(92, 68).addBox(2F, -8.5F, -3F, 2F, 7F, 6F)
                        .texOffs(116, 126).addBox(-6F, -3.7F, -3F, 4F, 3F, 6F)
                        .texOffs(194, 135).addBox(-5.5F, -9F, -3F, 3F, 2F, 6F)
                        .texOffs(236, 105).addBox(-4F, -7.6F, -2.5F, 2F, 5F, 5F, new CubeDeformation(-0.06F))
                        .texOffs(118, 166).addBox(-0.6F, -13.4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(120, 201).addBox(0.2F, -13F, -1F, 4F, 1F, 2F, new CubeDeformation(0.05F))
                        .texOffs(212, 207).addBox(3.6F, -12.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0.73304F, 0F));
        PartDefinition smallSerpent = head.addOrReplaceChild("small_serpent",
                CubeListBuilder.create()
                        .texOffs(28, 116).addBox(-5F, -2F, -4F, 10F, 2F, 8F)
                        .texOffs(138, 81).addBox(-4F, -2F, -5F, 8F, 2F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(102, 152).addBox(-3.2F, -4F, -2.6F, 7F, 2F, 5F)
                        .texOffs(132, 201).addBox(4.6F, -1.6F, 1F, 4F, 1F, 2F)
                        .texOffs(218, 207).addBox(8F, -2.2F, 1.5F, 2F, 1F, 1F),
                PartPose.offset(0F, -8.1F, 0.4F));
        PartDefinition serpentNeck = smallSerpent.addOrReplaceChild("serpent_neck",
                CubeListBuilder.create()
                        .texOffs(126, 152).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.2F, -3.4F, 0F, 0F, 0F, 0.76794F));
        PartDefinition serpentBend = serpentNeck.addOrReplaceChild("serpent_bend",
                CubeListBuilder.create()
                        .texOffs(134, 152).addBox(-1F, -5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -1.6057F));
        PartDefinition serpentTop = serpentBend.addOrReplaceChild("serpent_top",
                CubeListBuilder.create()
                        .texOffs(50, 178).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, -4.4F, 0F, 0F, 0F, 1.0821F));
        serpentTop.addOrReplaceChild("serpent_head",
                CubeListBuilder.create()
                        .texOffs(142, 152).addBox(-4F, -2.4F, -2F, 6F, 3F, 4F)
                        .texOffs(224, 207).addBox(-7F, -0.6F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, 0F, 0F, 0F, -0.31416F));
        head.addOrReplaceChild("rain_hat",
                CubeListBuilder.create()
                        .texOffs(142, 20).addBox(-8.5F, -0.6F, -7.5F, 17F, 1F, 15F)
                        .texOffs(136, 0).addBox(-7.5F, -0.6F, -8.5F, 15F, 1F, 17F, new CubeDeformation(-0.04F))
                        .texOffs(32, 38).addBox(-6.5F, -2.4F, -6.5F, 13F, 2F, 13F)
                        .texOffs(174, 81).addBox(-5F, -4.2F, -5F, 10F, 2F, 10F)
                        .texOffs(136, 126).addBox(-3.5F, -6F, -3.5F, 7F, 2F, 7F)
                        .texOffs(122, 166).addBox(-2F, -7.8F, -2F, 4F, 2F, 4F)
                        .texOffs(184, 187).addBox(-0.5F, -9.8F, -0.5F, 1F, 3F, 1F)
                        .texOffs(232, 207).addBox(-8.4F, 1F, -4F, 1F, 1F, 1F)
                        .texOffs(144, 201).addBox(-8.2F, 1.4F, 3F, 1F, 2F, 1F)
                        .texOffs(236, 207).addBox(7.4F, 1F, -5F, 1F, 1F, 1F)
                        .texOffs(148, 201).addBox(7.3F, 1.4F, 1F, 1F, 2F, 1F)
                        .texOffs(240, 207).addBox(-4F, 1F, -8.3F, 1F, 1F, 1F)
                        .texOffs(152, 201).addBox(3.4F, 1.4F, -8.2F, 1F, 2F, 1F)
                        .texOffs(244, 207).addBox(-2F, 1F, 7.3F, 1F, 1F, 1F)
                        .texOffs(156, 201).addBox(5F, 1.4F, 7.2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, 0.05236F, 0F, -0.069813F));
        PartDefinition frog = head.addOrReplaceChild("frog",
                CubeListBuilder.create()
                        .texOffs(186, 93).addBox(-5F, -6F, -5F, 10F, 5F, 6F)
                        .texOffs(164, 126).addBox(-4F, -4.4F, 0F, 8F, 4F, 5F)
                        .texOffs(58, 178).addBox(-3F, -2.6F, 4F, 6F, 2F, 3F)
                        .texOffs(138, 166).addBox(2.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(150, 166).addBox(-5.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(162, 152).addBox(-3.5F, -1.8F, -4.7F, 7F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0F, 0.12217F, 0F));
        frog.addOrReplaceChild("frog_knee_left",
                CubeListBuilder.create()
                        .texOffs(218, 93).addBox(-0.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(186, 152).addBox(-1F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, 3.4F, -0.17453F, -0.24435F, 0.17453F));
        frog.addOrReplaceChild("frog_knee_right",
                CubeListBuilder.create()
                        .texOffs(232, 93).addBox(-1.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(204, 152).addBox(-2F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, 3.4F, -0.17453F, 0.24435F, -0.17453F));
        frog.addOrReplaceChild("frog_hand_left",
                CubeListBuilder.create()
                        .texOffs(160, 201).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(164, 201).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(3.4F, -2F, -4.4F));
        frog.addOrReplaceChild("frog_hand_right",
                CubeListBuilder.create()
                        .texOffs(174, 201).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(178, 201).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(-3.4F, -2F, -4.4F));
        PartDefinition tongs = armRight.addOrReplaceChild("tongs",
                CubeListBuilder.create()
                        .texOffs(188, 187).addBox(-3F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition tongsIn = tongs.addOrReplaceChild("tongs_in",
                CubeListBuilder.create()
                        .texOffs(252, 93).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(222, 152).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, 0.35F, 0F, 0F, 0.41888F));
        tongsIn.addOrReplaceChild("tongs_jaw_in",
                CubeListBuilder.create()
                        .texOffs(162, 166).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(248, 207).addBox(-1.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, -0.59341F));
        PartDefinition tongsOut = tongs.addOrReplaceChild("tongs_out",
                CubeListBuilder.create()
                        .texOffs(250, 105).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(226, 152).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, -0.35F, 0F, 0F, -0.41888F));
        tongsOut.addOrReplaceChild("tongs_jaw_out",
                CubeListBuilder.create()
                        .texOffs(166, 166).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(0, 209).addBox(-0.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, 0.59341F));
        tongs.addOrReplaceChild("tongs_ember",
                CubeListBuilder.create()
                        .texOffs(170, 166).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F)
                        .texOffs(230, 152).addBox(-1F, -2.5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2F, -14.4F, 0F, 0F, 0F, 0.20944F));
        PartDefinition giltCirclet = head.addOrReplaceChild("gilt_circlet",
                CubeListBuilder.create()
                        .texOffs(108, 68).addBox(-5.5F, -2F, -5F, 11F, 3F, 10F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, -0.05236F, 0F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point0",
                CubeListBuilder.create()
                        .texOffs(196, 187).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(188, 201).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(194, 201).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(198, 201).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offset(0F, -1.6F, -5F));
        giltCirclet.addOrReplaceChild("circlet_point1",
                CubeListBuilder.create()
                        .texOffs(206, 187).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(204, 201).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(210, 201).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(214, 201).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1.6F, 5F, 0F, 3.1416F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point2",
                CubeListBuilder.create()
                        .texOffs(216, 187).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(220, 201).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(226, 201).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(230, 201).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5.5F, -1.6F, 0F, 0F, -1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point3",
                CubeListBuilder.create()
                        .texOffs(226, 187).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(236, 201).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(242, 201).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(246, 201).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5.5F, -1.6F, 0F, 0F, 1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_low0",
                CubeListBuilder.create()
                        .texOffs(76, 178).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(6, 209).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low1",
                CubeListBuilder.create()
                        .texOffs(84, 178).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(10, 209).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low2",
                CubeListBuilder.create()
                        .texOffs(92, 178).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(14, 209).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, 4.5F));
        giltCirclet.addOrReplaceChild("circlet_low3",
                CubeListBuilder.create()
                        .texOffs(100, 178).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(18, 209).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, 4.5F));
        PartDefinition handMirror = armRight.addOrReplaceChild("hand_mirror",
                CubeListBuilder.create()
                        .texOffs(238, 152).addBox(-1.5F, -3F, -1F, 2F, 5F, 2F)
                        .texOffs(108, 178).addBox(-2F, 1.5F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        handMirror.addOrReplaceChild("mirror_glass",
                CubeListBuilder.create()
                        .texOffs(236, 187).addBox(-1F, -2.4F, -0.7F, 2F, 3F, 1F)
                        .texOffs(230, 20).addBox(-4F, -15F, -0.5F, 8F, 13F, 1F)
                        .texOffs(0, 105).addBox(-5.5F, -13.5F, -0.5F, 11F, 10F, 1F, new CubeDeformation(0.05F))
                        .texOffs(190, 126).addBox(-4.5F, -12.5F, -0.8F, 9F, 8F, 1F)
                        .texOffs(214, 81).addBox(-3F, -14F, -0.8F, 6F, 11F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(22, 209).addBox(-0.5F, -16F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -2.6F, 0F, -0.13963F, 0.69813F, 0F));
        PartDefinition skippingVine = chest.addOrReplaceChild("skipping_vine",
                CubeListBuilder.create()
                        .texOffs(184, 166).addBox(5.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F))
                        .texOffs(192, 166).addBox(-7.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F)),
                PartPose.offset(0F, -3.4F, 0F));
        skippingVine.addOrReplaceChild("vine_0_left",
                CubeListBuilder.create()
                        .texOffs(246, 152).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(0, 204).addBox(0.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(6.6F, 0F, 0F, 0F, 0F, 0.41451F));
        skippingVine.addOrReplaceChild("vine_0_right",
                CubeListBuilder.create()
                        .texOffs(250, 152).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(10, 204).addBox(-3.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-6.6F, 0F, 0F, 0F, 0F, -0.41451F));
        skippingVine.addOrReplaceChild("vine_1_left",
                CubeListBuilder.create()
                        .texOffs(0, 159).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(20, 204).addBox(0.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(30, 204).addBox(-2.8F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.8F, -5F, 0F, 0F, 0F, -0.11488F));
        skippingVine.addOrReplaceChild("vine_1_right",
                CubeListBuilder.create()
                        .texOffs(4, 159).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(40, 204).addBox(-3.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(50, 204).addBox(-0.2F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.8F, -5F, 0F, 0F, 0F, 0.11488F));
        skippingVine.addOrReplaceChild("vine_2_left",
                CubeListBuilder.create()
                        .texOffs(8, 159).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(60, 204).addBox(0.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.2F, -10.2F, 0F, 0F, 0F, -0.65108F));
        skippingVine.addOrReplaceChild("vine_2_right",
                CubeListBuilder.create()
                        .texOffs(12, 159).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(70, 204).addBox(-3.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.2F, -10.2F, 0F, 0F, 0F, 0.65108F));
        skippingVine.addOrReplaceChild("vine_3_left",
                CubeListBuilder.create()
                        .texOffs(16, 159).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(80, 204).addBox(0.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(90, 204).addBox(-2.8F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(5F, -14.4F, 0F, 0.010472F, 0.010472F, -1.2611F));
        skippingVine.addOrReplaceChild("vine_3_right",
                CubeListBuilder.create()
                        .texOffs(20, 159).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(100, 204).addBox(-3.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(110, 204).addBox(-0.2F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, -14.4F, 0F, 0.010472F, -0.010472F, 1.2611F));
        PartDefinition bee = head.addOrReplaceChild("bee",
                CubeListBuilder.create()
                        .texOffs(228, 81).addBox(-4F, -3F, -3F, 8F, 6F, 6F)
                        .texOffs(64, 116).addBox(-5F, -2.4F, -2.4F, 10F, 5F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(212, 135).addBox(-7F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(26, 209).addBox(4.6F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(252, 201).addBox(-3.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(120, 204).addBox(-3.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(124, 204).addBox(-0.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(128, 204).addBox(-0.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(132, 204).addBox(2.9F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(136, 204).addBox(2.9F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(32, 209).addBox(-8.4F, -2.8F, -1.5F, 2F, 1F, 1F)
                        .texOffs(38, 209).addBox(-8.4F, -2.8F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -15.2F, 0F, 0F, 0.31416F, 0.13963F));
        bee.addOrReplaceChild("bee_wing_left",
                CubeListBuilder.create()
                        .texOffs(24, 159).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(140, 204).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, 1.2F, -0.45379F, 0F, 0.24435F));
        bee.addOrReplaceChild("bee_wing_right",
                CubeListBuilder.create()
                        .texOffs(38, 159).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(146, 204).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, -1.2F, 0.45379F, 0F, 0.24435F));
        PartDefinition paperHat = head.addOrReplaceChild("paper_hat",
                CubeListBuilder.create()
                        .texOffs(120, 178).addBox(-7F, -2.4F, -5.2F, 14F, 4F, 1F)
                        .texOffs(150, 178).addBox(-7F, -2.4F, 4.2F, 14F, 4F, 1F)
                        .texOffs(0, 93).addBox(-7F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F))
                        .texOffs(20, 93).addBox(6F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0.069813F, 0F, -0.087266F));
        paperHat.addOrReplaceChild("paper_peak0",
                CubeListBuilder.create()
                        .texOffs(24, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, -1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_peak1",
                CubeListBuilder.create()
                        .texOffs(46, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, 1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_ridge",
                CubeListBuilder.create()
                        .texOffs(40, 93).addBox(-4.5F, -4.5F, -1.5F, 9F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0F, 0F, 0.7854F));
        PartDefinition paperBird = armRight.addOrReplaceChild("paper_bird",
                CubeListBuilder.create()
                        .texOffs(242, 187).addBox(-2.5F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition paperBody = paperBird.addOrReplaceChild("paper_body",
                CubeListBuilder.create()
                        .texOffs(200, 166).addBox(-3F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(152, 204).addBox(-2F, -0.4F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.6F, -1.6F, 0F, 0F, 0.66323F, 0F));
        paperBody.addOrReplaceChild("paper_wing_left",
                CubeListBuilder.create()
                        .texOffs(218, 166).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(180, 178).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(190, 178).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, 0.9F, -0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_wing_right",
                CubeListBuilder.create()
                        .texOffs(232, 166).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(196, 178).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(206, 178).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, -0.9F, 0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_neck",
                CubeListBuilder.create()
                        .texOffs(210, 126).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                        .texOffs(44, 209).addBox(-3.6F, -7.6F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0F, -0.87266F));
        paperBody.addOrReplaceChild("paper_tail",
                CubeListBuilder.create()
                        .texOffs(246, 166).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F)
                        .texOffs(250, 187).addBox(-0.5F, -8F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.03F)),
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
                        .texOffs(94, 116).addBox(-3F, -2.5F, -2.5F, 3F, 5F, 5F),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        PartDefinition shell4 = shell3.addOrReplaceChild("shell_4",
                CubeListBuilder.create()
                        .texOffs(226, 135).addBox(-3F, -2F, -2F, 3F, 4F, 4F),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.13963F));
        shell4.addOrReplaceChild("shell_5",
                CubeListBuilder.create()
                        .texOffs(0, 191).addBox(-4F, -1F, -1F, 4F, 2F, 2F),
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
                        .texOffs(0, 144).addBox(-2F, -2.4F, -9.2F, 4F, 3F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, -0.069813F, 0F, 0F));
        PartDefinition candle = minersCandle.addOrReplaceChild("candle",
                CubeListBuilder.create()
                        .texOffs(110, 116).addBox(-1.5F, -7F, -1.5F, 3F, 7F, 3F)
                        .texOffs(212, 178).addBox(-2.2F, -4.4F, -1F, 1F, 4F, 1F)
                        .texOffs(12, 191).addBox(1.2F, -5.6F, -0.6F, 1F, 3F, 1F)
                        .texOffs(54, 209).addBox(-0.5F, -8F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, -7.3F, 0.069813F, 0F, 0F));
        candle.addOrReplaceChild("candle_flame",
                CubeListBuilder.create()
                        .texOffs(0, 172).addBox(-1.5F, -3.4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(16, 191).addBox(-1F, -5F, -1F, 2F, 2F, 2F)
                        .texOffs(164, 204).addBox(-0.5F, -6.4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -7.8F, 0F));
        PartDefinition clod = armRight.addOrReplaceChild("clod",
                CubeListBuilder.create()
                        .texOffs(178, 54).addBox(-7F, -8F, -4F, 10F, 6F, 8F)
                        .texOffs(218, 126).addBox(-5.5F, -10F, -3F, 7F, 3F, 6F)
                        .texOffs(0, 135).addBox(-8.4F, -6.5F, -2.5F, 3F, 4F, 5F)
                        .texOffs(18, 144).addBox(-5F, -3F, -3F, 6F, 2F, 6F)
                        .texOffs(52, 159).addBox(1.6F, -9F, -2F, 3F, 3F, 4F)
                        .texOffs(216, 178).addBox(-6.6F, -2.4F, 1F, 1F, 4F, 1F)
                        .texOffs(24, 191).addBox(-7.6F, -3F, -2F, 1F, 3F, 1F)
                        .texOffs(252, 166).addBox(1.6F, -2.4F, 0.6F, 1F, 5F, 1F)
                        .texOffs(220, 178).addBox(2.6F, -6.4F, -1F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        clod.addOrReplaceChild("clod_shoot",
                CubeListBuilder.create()
                        .texOffs(12, 172).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(168, 204).addBox(-3.5F, -6F, -1F, 3F, 1F, 2F)
                        .texOffs(178, 204).addBox(0.4F, -7F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-3.4F, -9.6F, 0F, 0F, 0F, -0.17453F));
        clod.addOrReplaceChild("clod_sprig",
                CubeListBuilder.create()
                        .texOffs(28, 191).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                        .texOffs(188, 204).addBox(-0.5F, -4F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, 0.6F, 0F, 0F, 0.34907F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
