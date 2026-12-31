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
        PartDefinition hipsBulk = hips.addOrReplaceChild("hips_bulk",
                CubeListBuilder.create()
                        .texOffs(184, 162).addBox(-3F, -3F, -2F, 6F, 3F, 4F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition chest = hips.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition chestBulk = chest.addOrReplaceChild("chest_bulk",
                CubeListBuilder.create()
                        .texOffs(178, 145).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(88, 191).addBox(-1.5F, 0.3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, -4F, 0F));
        chestBulk.addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(196, 145).addBox(-2.5F, -4F, -2F, 5F, 4F, 4F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(186, 37).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F)
                        .texOffs(168, 126).addBox(-4F, -7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.28F))
                        .texOffs(100, 191).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition armLeft = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(238, 204).addBox(-0.2F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(122, 191).addBox(-0.6F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(150, 220).addBox(-0.9F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(2.6F, -3.6F, 0F, 0F, 0F, -0.17453F));
        PartDefinition armRight = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(246, 204).addBox(-1.8F, -0.4F, -1F, 2F, 3F, 2F)
                        .texOffs(134, 191).addBox(-2.4F, 2.1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(156, 220).addBox(-0.1F, 2.3F, -2.2F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-2.6F, -3.6F, 0F, 0F, 0F, 0.17453F));
        hips.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(146, 191).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(10, 249).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(1.5F, 0F, 0F));
        hips.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(158, 191).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(-0.12F))
                        .texOffs(18, 249).addBox(-1.5F, 1.8F, -2.3F, 3F, 1F, 1F, new CubeDeformation(-0.14F)),
                PartPose.offset(-1.5F, 0F, 0F));
        body.addOrReplaceChild("block",
                CubeListBuilder.create()
                        .texOffs(74, 233).addBox(-6F, -1F, -6F, 12F, 1F, 2F)
                        .texOffs(0, 210).addBox(-6F, -8F, -6F, 12F, 3F, 2F)
                        .texOffs(170, 191).addBox(-6F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(178, 191).addBox(-1F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(186, 191).addBox(4F, -5F, -6F, 2F, 4F, 2F)
                        .texOffs(194, 105).addBox(-6F, -8F, 4F, 12F, 8F, 2F)
                        .texOffs(100, 20).addBox(-6F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(120, 20).addBox(4F, -8F, -4F, 2F, 8F, 8F)
                        .texOffs(50, 67).addBox(-4F, -6F, -3.6F, 8F, 5F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(198, 126).addBox(-4F, -1F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.02F))
                        .texOffs(28, 210).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F)
                        .texOffs(40, 210).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F)
                        .texOffs(204, 162).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F)
                        .texOffs(214, 162).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F)
                        .texOffs(52, 210).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(102, 233).addBox(-6F, -1F, -6F, 12F, 1F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(64, 210).addBox(-6F, -8F, -6F, 12F, 3F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(194, 191).addBox(-6F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(202, 191).addBox(-1F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(210, 191).addBox(4F, -5F, -6F, 2F, 4F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(50, 0).addBox(-6F, -8F, -4F, 12F, 8F, 10F, new CubeDeformation(-0.03F))
                        .texOffs(0, 116).addBox(-4.5F, -8F, -4.5F, 9F, 1F, 9F, new CubeDeformation(0.05F))
                        .texOffs(92, 210).addBox(-4F, -5F, -4.1F, 8F, 4F, 1F)
                        .texOffs(110, 210).addBox(-6.4F, -8.6F, -5F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(122, 210).addBox(3.1F, -8.8F, 3.1F, 3F, 2F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(222, 162).addBox(-6.5F, -4F, 1F, 1F, 3F, 4F, new CubeDeformation(-0.03F))
                        .texOffs(232, 162).addBox(5.5F, -5.5F, -3F, 1F, 4F, 3F, new CubeDeformation(-0.03F))
                        .texOffs(134, 210).addBox(-3F, -5F, 5.6F, 5F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(214, 145).addBox(-4F, -7F, -3.54F, 8F, 7F, 1F)
                        .texOffs(130, 233).addBox(-2F, -2F, -3.9F, 4F, 2F, 1F, new CubeDeformation(-0.34F)),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mouth",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create()
                        .texOffs(216, 37).addBox(-4F, -7F, -3.5F, 8F, 7F, 7F, new CubeDeformation(0.5F))
                        .texOffs(218, 191).addBox(-3F, -8F, -2.5F, 6F, 1F, 5F, new CubeDeformation(0.3F))
                        .texOffs(162, 220).addBox(-4F, -2F, 3.3F, 8F, 3F, 1F, new CubeDeformation(0.2F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition horns = head.addOrReplaceChild("horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5.2F, -0.5F));
        PartDefinition hornLeft = horns.addOrReplaceChild("horn_left",
                CubeListBuilder.create()
                        .texOffs(240, 162).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(3.4F, 0F, 0F, -0.10472F, 0F, 1.4312F));
        PartDefinition hornRight = horns.addOrReplaceChild("horn_right",
                CubeListBuilder.create()
                        .texOffs(0, 170).addBox(-1.5F, -3.6F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-3.4F, 0F, 0F, -0.10472F, 0F, -1.4312F));
        PartDefinition hornBendLeft = hornLeft.addOrReplaceChild("horn_bend_left",
                CubeListBuilder.create()
                        .texOffs(12, 170).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, -1.0123F));
        PartDefinition hornBendRight = hornRight.addOrReplaceChild("horn_bend_right",
                CubeListBuilder.create()
                        .texOffs(24, 170).addBox(-1.5F, -3.4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0F, -2.8F, 0F, 0F, 0F, 1.0123F));
        hornBendLeft.addOrReplaceChild("horn_tip_left",
                CubeListBuilder.create()
                        .texOffs(146, 210).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(252, 229).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.90757F));
        hornBendRight.addOrReplaceChild("horn_tip_right",
                CubeListBuilder.create()
                        .texOffs(154, 210).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F)
                        .texOffs(140, 233).addBox(-0.5F, -3.7F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.90757F));
        PartDefinition bucket = head.addOrReplaceChild("bucket",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-4.5F, -2F, -4.5F, 9F, 3F, 9F)
                        .texOffs(36, 81).addBox(-5F, -4F, -5F, 10F, 2F, 10F)
                        .texOffs(82, 67).addBox(-5.5F, -6F, -5.5F, 11F, 2F, 11F)
                        .texOffs(126, 67).addBox(-6F, -7F, -6F, 12F, 1F, 12F)
                        .texOffs(76, 81).addBox(-5.5F, -5F, -5.5F, 11F, 1F, 11F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0.069813F));
        bucket.addOrReplaceChild("bucket_handle",
                CubeListBuilder.create()
                        .texOffs(250, 177).addBox(-8.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(144, 233).addBox(-7.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(148, 233).addBox(-6.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(240, 191).addBox(7.5F, -4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(152, 233).addBox(6.5F, -5F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.03F))
                        .texOffs(156, 233).addBox(5.5F, -6F, -0.5F, 1F, 2F, 1F)
                        .texOffs(26, 249).addBox(-5.5F, -6F, -0.5F, 11F, 1F, 1F)
                        .texOffs(180, 220).addBox(-2.5F, -6.5F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0.7854F, 0F));
        PartDefinition leafHat = head.addOrReplaceChild("leaf_hat",
                CubeListBuilder.create()
                        .texOffs(162, 210).addBox(-0.5F, -4F, 4.4F, 1F, 4F, 1F)
                        .texOffs(160, 233).addBox(-0.5F, -4.6F, 2.6F, 1F, 1F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0.10472F, 0F, 0F));
        leafHat.addOrReplaceChild("leaf_left",
                CubeListBuilder.create()
                        .texOffs(166, 233).addBox(0F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(174, 233).addBox(0F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(186, 233).addBox(0F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(202, 233).addBox(0F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(220, 233).addBox(0F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(236, 233).addBox(0F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(0, 237).addBox(0F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(18, 237).addBox(0F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(32, 237).addBox(0F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, 0.015F, 0F, 0F, 0.22689F));
        leafHat.addOrReplaceChild("leaf_right",
                CubeListBuilder.create()
                        .texOffs(42, 237).addBox(-2F, 0.1F, -10F, 2F, 1F, 2F)
                        .texOffs(50, 237).addBox(-4F, -0.25F, -8F, 4F, 1F, 2F)
                        .texOffs(62, 237).addBox(-6F, -0.5F, -6F, 6F, 1F, 2F)
                        .texOffs(78, 237).addBox(-7F, -0.5F, -4F, 7F, 1F, 2F)
                        .texOffs(96, 237).addBox(-6F, -0.5F, -2F, 6F, 1F, 2F)
                        .texOffs(112, 237).addBox(-7F, -0.5F, 0F, 7F, 1F, 2F)
                        .texOffs(130, 237).addBox(-7F, -0.5F, 2F, 7F, 1F, 2F)
                        .texOffs(148, 237).addBox(-5F, -0.5F, 4F, 5F, 1F, 2F)
                        .texOffs(162, 237).addBox(-3F, -0.5F, 6F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -0.6F, -0.015F, 0F, 0F, -0.22689F));
        PartDefinition pot = head.addOrReplaceChild("pot",
                CubeListBuilder.create()
                        .texOffs(0, 53).addBox(-5.5F, -2F, -5.5F, 11F, 3F, 11F)
                        .texOffs(44, 53).addBox(-4.5F, -7F, -4.5F, 9F, 5F, 9F)
                        .texOffs(0, 154).addBox(-3.5F, -7.6F, -3.5F, 7F, 1F, 7F),
                PartPose.offsetAndRotation(0F, -5.3F, 0F, -0.05236F, 0F, -0.069813F));
        pot.addOrReplaceChild("pot_flower",
                CubeListBuilder.create()
                        .texOffs(166, 210).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.06F))
                        .texOffs(250, 246).addBox(0.3F, -2.4F, -0.5F, 2F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(172, 237).addBox(-2.5F, -6.5F, -0.5F, 5F, 2F, 1F)
                        .texOffs(244, 191).addBox(-1F, -8F, -0.4F, 2F, 5F, 1F, new CubeDeformation(0.02F))
                        .texOffs(194, 220).addBox(-1F, -6.5F, -1F, 2F, 2F, 2F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -7.4F, 0F, 0F, 0F, 0.10472F));
        PartDefinition scarf = chest.addOrReplaceChild("scarf",
                CubeListBuilder.create()
                        .texOffs(200, 93).addBox(-5F, -1.2F, -4F, 10F, 3F, 8F, new CubeDeformation(0.1F))
                        .texOffs(36, 170).addBox(-4F, 1F, -3.4F, 8F, 1F, 6F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.6F, 0F));
        scarf.addOrReplaceChild("scarf_end",
                CubeListBuilder.create()
                        .texOffs(248, 20).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(4F, 0.4F, 2.6F, 0.38397F, 0F, -0.94248F));
        scarf.addOrReplaceChild("scarf_tail",
                CubeListBuilder.create()
                        .texOffs(246, 37).addBox(-1.5F, 0F, -0.5F, 3F, 10F, 1F),
                PartPose.offsetAndRotation(-4F, 0.4F, -2.8F, -0.45379F, 0F, 0.87266F));
        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(222, 105).addBox(-5.5F, -4.5F, -1.7F, 11F, 9F, 1F)
                        .texOffs(120, 81).addBox(-4.5F, -5.5F, -1.5F, 9F, 11F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(230, 126).addBox(-6F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(236, 126).addBox(5F, -3.5F, -1.3F, 1F, 7F, 2F)
                        .texOffs(184, 237).addBox(-1F, -7.4F, -1.2F, 2F, 2F, 1F)
                        .texOffs(50, 249).addBox(0.4F, -8F, -1.2F, 2F, 1F, 1F, new CubeDeformation(0.04F))
                        .texOffs(28, 154).addBox(-4F, -1.6F, 0F, 8F, 1F, 7F, new CubeDeformation(0.75F)),
                PartPose.offset(0F, -3.5F, -3.5F));
        PartDefinition hoopHeld = armRight.addOrReplaceChild("hoop_held",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-6.6F, 3.2F, -0.6F, 0F, 0.48869F, -0.17453F));
        hoopHeld.addOrReplaceChild("hoop_held_bit0",
                CubeListBuilder.create()
                        .texOffs(190, 237).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHeld.addOrReplaceChild("hoop_held_bit1",
                CubeListBuilder.create()
                        .texOffs(202, 237).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit2",
                CubeListBuilder.create()
                        .texOffs(214, 237).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHeld.addOrReplaceChild("hoop_held_bit3",
                CubeListBuilder.create()
                        .texOffs(226, 237).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHeld.addOrReplaceChild("hoop_held_bit4",
                CubeListBuilder.create()
                        .texOffs(238, 237).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHeld.addOrReplaceChild("hoop_held_bit5",
                CubeListBuilder.create()
                        .texOffs(0, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHeld.addOrReplaceChild("hoop_held_bit6",
                CubeListBuilder.create()
                        .texOffs(12, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHeld.addOrReplaceChild("hoop_held_bit7",
                CubeListBuilder.create()
                        .texOffs(24, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHeld.addOrReplaceChild("hoop_held_bit8",
                CubeListBuilder.create()
                        .texOffs(36, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHeld.addOrReplaceChild("hoop_held_bit9",
                CubeListBuilder.create()
                        .texOffs(48, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHeld.addOrReplaceChild("hoop_held_bit10",
                CubeListBuilder.create()
                        .texOffs(60, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHeld.addOrReplaceChild("hoop_held_bit11",
                CubeListBuilder.create()
                        .texOffs(72, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        head.addOrReplaceChild("boat",
                CubeListBuilder.create()
                        .texOffs(0, 198).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(170, 210).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(182, 210).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(202, 220).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(246, 105).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(84, 240).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(96, 240).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(106, 240).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(250, 237).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(114, 240).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(226, 220).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.5F, -8.12F, -1.5F, 0F, 0.7854F, 0F));
        armRight.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(242, 126).addBox(-0.5F, -6F, -0.5F, 1F, 8F, 1F)
                        .texOffs(232, 220).addBox(-1F, -5.5F, -1F, 2F, 2F, 2F)
                        .texOffs(0, 136).addBox(-4F, -6.5F, -4F, 8F, 1F, 8F)
                        .texOffs(64, 170).addBox(-3F, -7.5F, -3F, 6F, 1F, 6F)
                        .texOffs(232, 145).addBox(-2.5F, -10.5F, -2.5F, 5F, 3F, 5F)
                        .texOffs(240, 220).addBox(-1.5F, -11.5F, -1.5F, 3F, 1F, 3F)
                        .texOffs(0, 225).addBox(-1F, -13F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition feather = armRight.addOrReplaceChild("feather",
                CubeListBuilder.create()
                        .texOffs(250, 191).addBox(-0.5F, -2F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(28, 198).addBox(-2F, 2.4F, -0.5F, 4F, 5F, 1F)
                        .texOffs(252, 145).addBox(-0.5F, 2F, -0.7F, 1F, 6F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(-0.9F, 4F, 0F, 0F, 0F, 0.80285F));
        feather.addOrReplaceChild("feather_top",
                CubeListBuilder.create()
                        .texOffs(8, 225).addBox(-1.5F, -0.2F, -0.5F, 4F, 3F, 1F, new CubeDeformation(-0.03F))
                        .texOffs(122, 240).addBox(-0.5F, 2.6F, -0.5F, 3F, 2F, 1F, new CubeDeformation(-0.04F))
                        .texOffs(56, 249).addBox(0.65F, 4.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.07F)),
                PartPose.offsetAndRotation(0F, 7.2F, 0F, 0F, 0F, -0.27925F));
        head.addOrReplaceChild("snail",
                CubeListBuilder.create()
                        .texOffs(18, 225).addBox(-8F, -1F, -1.5F, 16F, 1F, 3F)
                        .texOffs(130, 240).addBox(-6F, -2F, -1F, 14F, 1F, 2F)
                        .texOffs(88, 170).addBox(6F, -4F, -2F, 3F, 3F, 4F, new CubeDeformation(-0.04F))
                        .texOffs(38, 198).addBox(7.5F, -6.35F, -2.1F, 1F, 5F, 1F, new CubeDeformation(-0.21F))
                        .texOffs(60, 249).addBox(7.5F, -7F, -2.1F, 1F, 1F, 1F)
                        .texOffs(42, 198).addBox(7.5F, -6.35F, 1.1F, 1F, 5F, 1F, new CubeDeformation(-0.21F))
                        .texOffs(64, 249).addBox(7.5F, -7F, 1.1F, 1F, 1F, 1F)
                        .texOffs(58, 154).addBox(-5F, -7F, -1.5F, 6F, 5F, 3F)
                        .texOffs(32, 136).addBox(-4F, -8F, -1F, 4F, 7F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.2F, -8.12F, 1.2F, 0F, 0.7854F, 0F));
        PartDefinition bucketFull = chest.addOrReplaceChild("bucket_full",
                CubeListBuilder.create()
                        .texOffs(44, 136).addBox(-4F, -0.6F, -4F, 8F, 1F, 8F)
                        .texOffs(36, 116).addBox(-4F, 0.2F, -4F, 8F, 2F, 8F, new CubeDeformation(-0.14F))
                        .texOffs(68, 116).addBox(-3.5F, 1.8F, -3.5F, 7F, 3F, 7F, new CubeDeformation(-0.02F))
                        .texOffs(76, 136).addBox(-4F, 1.4F, -4F, 8F, 1F, 8F, new CubeDeformation(-0.04F)),
                PartPose.offset(0F, -1.4F, -5.8F));
        bucketFull.addOrReplaceChild("bucket_bail",
                CubeListBuilder.create()
                        .texOffs(252, 220).addBox(-4.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(56, 225).addBox(3.1F, 0F, -0.6F, 1F, 3F, 1F)
                        .texOffs(68, 249).addBox(-4F, 2.6F, -0.6F, 8F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(60, 225).addBox(-1.5F, 2.2F, -1.1F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, -4F, -0.13963F, 0F, 0F));
        bucketFull.addOrReplaceChild("bucket_water",
                CubeListBuilder.create()
                        .texOffs(102, 170).addBox(-3F, -0.7F, -3F, 6F, 1F, 6F),
                PartPose.offset(0F, -0.6F, 0F));
        PartDefinition hoopHome = chest.addOrReplaceChild("hoop_home",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, -5F, -0.13963F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit0",
                CubeListBuilder.create()
                        .texOffs(162, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        hoopHome.addOrReplaceChild("hoop_home_bit1",
                CubeListBuilder.create()
                        .texOffs(174, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        hoopHome.addOrReplaceChild("hoop_home_bit2",
                CubeListBuilder.create()
                        .texOffs(186, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        hoopHome.addOrReplaceChild("hoop_home_bit3",
                CubeListBuilder.create()
                        .texOffs(198, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        hoopHome.addOrReplaceChild("hoop_home_bit4",
                CubeListBuilder.create()
                        .texOffs(210, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        hoopHome.addOrReplaceChild("hoop_home_bit5",
                CubeListBuilder.create()
                        .texOffs(222, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        hoopHome.addOrReplaceChild("hoop_home_bit6",
                CubeListBuilder.create()
                        .texOffs(234, 240).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        hoopHome.addOrReplaceChild("hoop_home_bit7",
                CubeListBuilder.create()
                        .texOffs(0, 243).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        hoopHome.addOrReplaceChild("hoop_home_bit8",
                CubeListBuilder.create()
                        .texOffs(12, 243).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        hoopHome.addOrReplaceChild("hoop_home_bit9",
                CubeListBuilder.create()
                        .texOffs(24, 243).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        hoopHome.addOrReplaceChild("hoop_home_bit10",
                CubeListBuilder.create()
                        .texOffs(36, 243).addBox(-2F, -6F, -1F, 4F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        hoopHome.addOrReplaceChild("hoop_home_bit11",
                CubeListBuilder.create()
                        .texOffs(48, 243).addBox(-2F, -6F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        chest.addOrReplaceChild("boat_home",
                CubeListBuilder.create()
                        .texOffs(46, 198).addBox(-5F, -2F, -2F, 10F, 2F, 4F)
                        .texOffs(194, 210).addBox(-7F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(206, 210).addBox(4F, -3.2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(70, 225).addBox(-4.5F, -2.4F, -1.5F, 9F, 1F, 3F, new CubeDeformation(-0.05F))
                        .texOffs(250, 105).addBox(-0.5F, -11F, -0.5F, 1F, 9F, 1F)
                        .texOffs(60, 243).addBox(0.5F, -5F, -0.4F, 5F, 2F, 1F)
                        .texOffs(246, 240).addBox(0.5F, -7F, -0.4F, 4F, 2F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(72, 243).addBox(0.5F, -9F, -0.4F, 3F, 2F, 1F)
                        .texOffs(80, 243).addBox(0.6F, -10.6F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(84, 243).addBox(-3.5F, -5F, -0.4F, 3F, 2F, 1F)
                        .texOffs(94, 225).addBox(-2.5F, -8F, -0.4F, 2F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.6F, 1.6F, -5F, 0.27925F, 0F, 0.62832F));
        PartDefinition ashCap = head.addOrReplaceChild("ash_cap",
                CubeListBuilder.create()
                        .texOffs(80, 53).addBox(-5.5F, -1.8F, -5.5F, 11F, 3F, 11F)
                        .texOffs(140, 81).addBox(-4.5F, -4.6F, -4.5F, 9F, 3F, 9F),
                PartPose.offsetAndRotation(0F, -6.3F, 0F, -0.05236F, 0F, 0.05236F));
        PartDefinition ashCapFold = ashCap.addOrReplaceChild("ash_cap_fold",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-3.5F, -2.6F, -3.5F, 7F, 4F, 7F)
                        .texOffs(76, 154).addBox(-2.4F, -4.2F, -3.1F, 6F, 2F, 6F),
                PartPose.offsetAndRotation(0.3F, -4.2F, 0F, 0.10472F, 0F, 0.15708F));
        PartDefinition ashCapBend = ashCapFold.addOrReplaceChild("ash_cap_bend",
                CubeListBuilder.create()
                        .texOffs(236, 93).addBox(-2.5F, -4.8F, -2.5F, 5F, 6F, 5F),
                PartPose.offsetAndRotation(0.6F, -3.2F, 0F, 0.66323F, 0F, 1.1519F));
        ashCapBend.addOrReplaceChild("ash_cap_tip",
                CubeListBuilder.create()
                        .texOffs(108, 136).addBox(-1.5F, -4.5F, -1.5F, 3F, 6F, 3F)
                        .texOffs(74, 198).addBox(-1F, -7.5F, -1F, 2F, 4F, 2F, new CubeDeformation(0.12F))
                        .texOffs(82, 198).addBox(-1.5F, -10F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(0.2F, -3.6F, 0F, 0.31416F, 0F, 0.8203F));
        PartDefinition brokenToy = armRight.addOrReplaceChild("broken_toy",
                CubeListBuilder.create()
                        .texOffs(218, 210).addBox(-8F, -3F, -2F, 9F, 1F, 4F)
                        .texOffs(100, 225).addBox(-7.7F, -2.6F, -2.5F, 3F, 3F, 1F)
                        .texOffs(108, 225).addBox(-7.7F, -2.6F, 1.5F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        brokenToy.addOrReplaceChild("toy_horse",
                CubeListBuilder.create()
                        .texOffs(116, 225).addBox(-6F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(120, 225).addBox(-6F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(124, 225).addBox(-1F, -3F, -1.5F, 1F, 3F, 1F)
                        .texOffs(128, 225).addBox(-1F, -3F, 0.5F, 1F, 3F, 1F)
                        .texOffs(126, 170).addBox(-6.5F, -5.6F, -2F, 7F, 3F, 4F)
                        .texOffs(148, 170).addBox(-4.6F, -6F, -2F, 3F, 3F, 4F, new CubeDeformation(0.12F))
                        .texOffs(94, 198).addBox(-7.6F, -9F, -1F, 3F, 4F, 2F)
                        .texOffs(104, 198).addBox(-9.8F, -10.4F, -1.5F, 5F, 3F, 3F)
                        .texOffs(132, 225).addBox(-6.4F, -11.8F, -0.9F, 1F, 2F, 2F)
                        .texOffs(244, 210).addBox(-4.8F, -9.4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(86, 249).addBox(0.2F, -5.4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(248, 210).addBox(1.2F, -5.2F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition starWreath = head.addOrReplaceChild("star_wreath",
                CubeListBuilder.create(),
                PartPose.offset(0F, -3.6F, 5.6F));
        starWreath.addOrReplaceChild("star_wreath_bit0",
                CubeListBuilder.create()
                        .texOffs(138, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        starWreath.addOrReplaceChild("star_wreath_bit1",
                CubeListBuilder.create()
                        .texOffs(152, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        starWreath.addOrReplaceChild("star_wreath_bit2",
                CubeListBuilder.create()
                        .texOffs(166, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        starWreath.addOrReplaceChild("star_wreath_bit3",
                CubeListBuilder.create()
                        .texOffs(180, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        starWreath.addOrReplaceChild("star_wreath_bit4",
                CubeListBuilder.create()
                        .texOffs(194, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        starWreath.addOrReplaceChild("star_wreath_bit5",
                CubeListBuilder.create()
                        .texOffs(208, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        starWreath.addOrReplaceChild("star_wreath_bit6",
                CubeListBuilder.create()
                        .texOffs(222, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        starWreath.addOrReplaceChild("star_wreath_bit7",
                CubeListBuilder.create()
                        .texOffs(236, 225).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        starWreath.addOrReplaceChild("star_wreath_bit8",
                CubeListBuilder.create()
                        .texOffs(0, 229).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        starWreath.addOrReplaceChild("star_wreath_bit9",
                CubeListBuilder.create()
                        .texOffs(14, 229).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        starWreath.addOrReplaceChild("star_wreath_bit10",
                CubeListBuilder.create()
                        .texOffs(28, 229).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        starWreath.addOrReplaceChild("star_wreath_bit11",
                CubeListBuilder.create()
                        .texOffs(42, 229).addBox(-2.5F, -8.6F, -1F, 5F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        starWreath.addOrReplaceChild("star_0",
                CubeListBuilder.create()
                        .texOffs(252, 162).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(92, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(92, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        starWreath.addOrReplaceChild("star_1",
                CubeListBuilder.create()
                        .texOffs(162, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(104, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(98, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.1781F));
        starWreath.addOrReplaceChild("star_2",
                CubeListBuilder.create()
                        .texOffs(166, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(116, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(104, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        starWreath.addOrReplaceChild("star_3",
                CubeListBuilder.create()
                        .texOffs(170, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(128, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(110, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7489F));
        starWreath.addOrReplaceChild("star_4",
                CubeListBuilder.create()
                        .texOffs(174, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(140, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(116, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        starWreath.addOrReplaceChild("star_5",
                CubeListBuilder.create()
                        .texOffs(178, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(152, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(122, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3197F));
        starWreath.addOrReplaceChild("star_6",
                CubeListBuilder.create()
                        .texOffs(182, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(164, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(128, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        starWreath.addOrReplaceChild("star_7",
                CubeListBuilder.create()
                        .texOffs(186, 170).addBox(-0.5F, -14F, -0.9F, 1F, 6F, 1F, new CubeDeformation(0.06F))
                        .texOffs(176, 249).addBox(-2.5F, -11.5F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.03F))
                        .texOffs(134, 243).addBox(-1F, -12F, -1F, 2F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.8905F));
        PartDefinition glimmerBeetle = head.addOrReplaceChild("glimmer_beetle",
                CubeListBuilder.create()
                        .texOffs(28, 105).addBox(-4F, -8.6F, -2F, 8F, 7F, 4F)
                        .texOffs(176, 81).addBox(-3F, -9.4F, -1.2F, 6F, 9F, 3F, new CubeDeformation(-0.04F))
                        .texOffs(190, 170).addBox(-3F, -7.6F, -3F, 6F, 5F, 2F, new CubeDeformation(-0.02F))
                        .texOffs(120, 136).addBox(-3F, -7.5F, 1F, 6F, 6F, 3F, new CubeDeformation(-0.02F))
                        .texOffs(206, 170).addBox(-2.5F, -11.5F, -2.6F, 5F, 3F, 4F),
                PartPose.offsetAndRotation(0F, -8.1F, 0.6F, -0.24435F, 0.73304F, 0F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_left",
                CubeListBuilder.create()
                        .texOffs(188, 249).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(200, 249).addBox(4F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -7.9F, 0.8F, 0F, -0.10472F, -0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg7_right",
                CubeListBuilder.create()
                        .texOffs(204, 249).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(216, 249).addBox(-5F, 0F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -7.9F, 0.8F, 0F, 0.10472F, 0.59341F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_left",
                CubeListBuilder.create()
                        .texOffs(220, 249).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(250, 225).addBox(4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -5.2F, 0.8F, 0F, -0.10472F, -0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg5_right",
                CubeListBuilder.create()
                        .texOffs(232, 249).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(56, 229).addBox(-5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -5.2F, 0.8F, 0F, 0.10472F, 0.069813F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_left",
                CubeListBuilder.create()
                        .texOffs(244, 249).addBox(0F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(60, 229).addBox(4F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(3.5F, -2.4F, 0.8F, 0F, -0.10472F, 0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_leg2_right",
                CubeListBuilder.create()
                        .texOffs(0, 252).addBox(-5F, -0.5F, -0.5F, 5F, 1F, 1F)
                        .texOffs(64, 229).addBox(-5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3.5F, -2.4F, 0.8F, 0F, 0.10472F, -0.24435F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_left",
                CubeListBuilder.create()
                        .texOffs(252, 210).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(12, 252).addBox(-0.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(1.4F, -11.2F, 0F, 0.45379F, 0F, 0.48869F));
        glimmerBeetle.addOrReplaceChild("beetle_feeler_right",
                CubeListBuilder.create()
                        .texOffs(0, 215).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(20, 252).addBox(-2.5F, -4.5F, -0.5F, 3F, 1F, 1F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-1.4F, -11.2F, 0F, 0.45379F, 0F, -0.48869F));
        PartDefinition skippingStone = armRight.addOrReplaceChild("skipping_stone",
                CubeListBuilder.create()
                        .texOffs(100, 154).addBox(-7.5F, -4.4F, -3F, 10F, 2F, 6F, new CubeDeformation(-0.16F))
                        .texOffs(96, 116).addBox(-6.5F, -4.4F, -4F, 8F, 2F, 8F, new CubeDeformation(-0.19F))
                        .texOffs(4, 215).addBox(-4F, -3.15F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition skippingStone2 = skippingStone.addOrReplaceChild("skipping_stone_2",
                CubeListBuilder.create()
                        .texOffs(224, 170).addBox(-3.6F, -2.8F, -2.2F, 8F, 2F, 5F, new CubeDeformation(-0.16F))
                        .texOffs(138, 136).addBox(-2.6F, -2.8F, -3.2F, 6F, 2F, 7F, new CubeDeformation(-0.19F))
                        .texOffs(16, 215).addBox(-1.1F, -1.55F, -1.2F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-2.6F, -4.6F, 0F, 0F, 0.13963F, -0.034907F));
        skippingStone2.addOrReplaceChild("skipping_stone_3",
                CubeListBuilder.create()
                        .texOffs(28, 215).addBox(-3.3F, -2F, -1.8F, 6F, 2F, 3F, new CubeDeformation(-0.16F))
                        .texOffs(0, 177).addBox(-2.3F, -2F, -2.8F, 4F, 2F, 5F, new CubeDeformation(-0.19F))
                        .texOffs(46, 215).addBox(-1.8F, -0.75F, -1.8F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, -0.27925F, 0.05236F));
        PartDefinition raven = head.addOrReplaceChild("raven",
                CubeListBuilder.create()
                        .texOffs(140, 243).addBox(-0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(144, 243).addBox(-0.8F, -2F, 0.8F, 1F, 2F, 1F)
                        .texOffs(148, 243).addBox(0.8F, -2F, -1.4F, 1F, 2F, 1F)
                        .texOffs(152, 243).addBox(0.8F, -2F, 0.8F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0.6F, -8.1F, 0.6F, 0F, -0.20944F, 0F));
        PartDefinition ravenBody = raven.addOrReplaceChild("raven_body",
                CubeListBuilder.create()
                        .texOffs(128, 116).addBox(-4F, -4.6F, -2.5F, 9F, 5F, 5F)
                        .texOffs(120, 198).addBox(3.4F, -3.4F, -2F, 5F, 2F, 4F)
                        .texOffs(68, 229).addBox(7F, -3F, -1.5F, 4F, 1F, 3F)
                        .texOffs(164, 136).addBox(-2.5F, -4.2F, -3F, 8F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, 0F, 0F, 0F, 0.41888F));
        ravenBody.addOrReplaceChild("raven_head",
                CubeListBuilder.create()
                        .texOffs(192, 136).addBox(-3F, -5F, -2F, 5F, 5F, 4F)
                        .texOffs(82, 229).addBox(-6.4F, -3.6F, -1F, 4F, 2F, 2F)
                        .texOffs(156, 243).addBox(-8F, -3F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, -0.34907F));
        PartDefinition greyApple = armRight.addOrReplaceChild("grey_apple",
                CubeListBuilder.create()
                        .texOffs(94, 229).addBox(-1F, -2.6F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        greyApple.addOrReplaceChild("apple_body",
                CubeListBuilder.create()
                        .texOffs(110, 37).addBox(-2F, -8.5F, -3.5F, 5F, 8F, 7F)
                        .texOffs(52, 105).addBox(2F, -7.5F, -2.5F, 2F, 6F, 5F)
                        .texOffs(18, 177).addBox(-1F, -9.5F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.03F))
                        .texOffs(36, 177).addBox(-5F, -3.8F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.03F))
                        .texOffs(138, 198).addBox(-4F, -2F, -2F, 4F, 2F, 4F, new CubeDeformation(-0.05F))
                        .texOffs(54, 177).addBox(-5.5F, -8.6F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.06F))
                        .texOffs(154, 198).addBox(-4.5F, -9.6F, -2F, 3F, 2F, 4F)
                        .texOffs(210, 136).addBox(-2.7F, -7F, -2.5F, 1F, 4F, 5F, new CubeDeformation(-0.04F))
                        .texOffs(168, 198).addBox(-0.6F, -13.4F, -0.5F, 1F, 5F, 1F)
                        .texOffs(162, 243).addBox(0.2F, -13F, -1F, 4F, 1F, 2F, new CubeDeformation(0.05F))
                        .texOffs(28, 252).addBox(3.6F, -12.4F, -0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0.73304F, 0F));
        PartDefinition smallSerpent = head.addOrReplaceChild("small_serpent",
                CubeListBuilder.create()
                        .texOffs(156, 116).addBox(-5F, -2F, -4F, 10F, 2F, 8F)
                        .texOffs(194, 81).addBox(-4F, -2F, -5F, 8F, 2F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(72, 177).addBox(-3.2F, -4F, -2.6F, 7F, 2F, 5F)
                        .texOffs(174, 243).addBox(4.6F, -1.6F, 1F, 4F, 1F, 2F)
                        .texOffs(34, 252).addBox(8F, -2.2F, 1.5F, 2F, 1F, 1F),
                PartPose.offset(0F, -8.1F, 0.4F));
        PartDefinition serpentNeck = smallSerpent.addOrReplaceChild("serpent_neck",
                CubeListBuilder.create()
                        .texOffs(96, 177).addBox(-1F, -4F, -1F, 2F, 5F, 2F),
                PartPose.offsetAndRotation(1.2F, -3.4F, 0F, 0F, 0F, 0.76794F));
        PartDefinition serpentBend = serpentNeck.addOrReplaceChild("serpent_bend",
                CubeListBuilder.create()
                        .texOffs(104, 177).addBox(-1F, -5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -1.6057F));
        PartDefinition serpentTop = serpentBend.addOrReplaceChild("serpent_top",
                CubeListBuilder.create()
                        .texOffs(58, 215).addBox(-1F, -2.6F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0F, -4.4F, 0F, 0F, 0F, 1.0821F));
        serpentTop.addOrReplaceChild("serpent_head",
                CubeListBuilder.create()
                        .texOffs(112, 177).addBox(-4F, -2.4F, -2F, 6F, 3F, 4F)
                        .texOffs(40, 252).addBox(-7F, -0.6F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, 0F, 0F, 0F, -0.31416F));
        head.addOrReplaceChild("rain_hat",
                CubeListBuilder.create()
                        .texOffs(140, 20).addBox(-8.5F, -0.6F, -7.5F, 17F, 1F, 15F)
                        .texOffs(94, 0).addBox(-7.5F, -0.6F, -8.5F, 15F, 1F, 17F, new CubeDeformation(-0.04F))
                        .texOffs(134, 37).addBox(-6.5F, -2.4F, -6.5F, 13F, 2F, 13F)
                        .texOffs(0, 93).addBox(-5F, -4.2F, -5F, 10F, 2F, 10F)
                        .texOffs(222, 136).addBox(-3.5F, -6F, -3.5F, 7F, 2F, 7F)
                        .texOffs(172, 198).addBox(-2F, -7.8F, -2F, 4F, 2F, 4F)
                        .texOffs(102, 229).addBox(-0.5F, -9.8F, -0.5F, 1F, 3F, 1F)
                        .texOffs(48, 252).addBox(-8.4F, 1F, -4F, 1F, 1F, 1F)
                        .texOffs(186, 243).addBox(-8.2F, 1.4F, 3F, 1F, 2F, 1F)
                        .texOffs(52, 252).addBox(7.4F, 1F, -5F, 1F, 1F, 1F)
                        .texOffs(190, 243).addBox(7.3F, 1.4F, 1F, 1F, 2F, 1F)
                        .texOffs(56, 252).addBox(-4F, 1F, -8.3F, 1F, 1F, 1F)
                        .texOffs(194, 243).addBox(3.4F, 1.4F, -8.2F, 1F, 2F, 1F)
                        .texOffs(60, 252).addBox(-2F, 1F, 7.3F, 1F, 1F, 1F)
                        .texOffs(198, 243).addBox(5F, 1.4F, 7.2F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, 0.05236F, 0F, -0.069813F));
        PartDefinition frog = head.addOrReplaceChild("frog",
                CubeListBuilder.create()
                        .texOffs(66, 105).addBox(-5F, -6F, -5F, 10F, 5F, 6F)
                        .texOffs(0, 145).addBox(-4F, -4.4F, 0F, 8F, 4F, 5F)
                        .texOffs(66, 215).addBox(-3F, -2.6F, 4F, 6F, 2F, 3F)
                        .texOffs(188, 198).addBox(2.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(200, 198).addBox(-5.1F, -8.4F, -4F, 3F, 3F, 3F)
                        .texOffs(132, 177).addBox(-3.5F, -1.8F, -4.7F, 7F, 2F, 5F),
                PartPose.offsetAndRotation(0F, -8.1F, 0F, 0F, 0.12217F, 0F));
        frog.addOrReplaceChild("frog_knee_left",
                CubeListBuilder.create()
                        .texOffs(98, 105).addBox(-0.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(156, 177).addBox(-1F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, 3.4F, -0.17453F, -0.24435F, 0.17453F));
        frog.addOrReplaceChild("frog_knee_right",
                CubeListBuilder.create()
                        .texOffs(112, 105).addBox(-1.5F, -5.6F, -2.5F, 2F, 6F, 5F)
                        .texOffs(174, 177).addBox(-2F, -0.6F, -4.5F, 3F, 1F, 6F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, 3.4F, -0.17453F, 0.24435F, -0.17453F));
        frog.addOrReplaceChild("frog_hand_left",
                CubeListBuilder.create()
                        .texOffs(202, 243).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(206, 243).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(3.4F, -2F, -4.4F));
        frog.addOrReplaceChild("frog_hand_right",
                CubeListBuilder.create()
                        .texOffs(216, 243).addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F)
                        .texOffs(220, 243).addBox(-1.5F, 1F, -2F, 3F, 1F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offset(-3.4F, -2F, -4.4F));
        PartDefinition tongs = armRight.addOrReplaceChild("tongs",
                CubeListBuilder.create()
                        .texOffs(106, 229).addBox(-3F, -5F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition tongsIn = tongs.addOrReplaceChild("tongs_in",
                CubeListBuilder.create()
                        .texOffs(246, 126).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(250, 170).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, 0.35F, 0F, 0F, 0.41888F));
        tongsIn.addOrReplaceChild("tongs_jaw_in",
                CubeListBuilder.create()
                        .texOffs(212, 198).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(64, 252).addBox(-1.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, -0.59341F));
        PartDefinition tongsOut = tongs.addOrReplaceChild("tongs_out",
                CubeListBuilder.create()
                        .texOffs(250, 126).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F)
                        .texOffs(192, 177).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(-2F, -4F, -0.35F, 0F, 0F, -0.41888F));
        tongsOut.addOrReplaceChild("tongs_jaw_out",
                CubeListBuilder.create()
                        .texOffs(216, 198).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F, new CubeDeformation(0.14F))
                        .texOffs(70, 252).addBox(-0.5F, -6F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -5.6F, 0F, 0F, 0F, 0.59341F));
        tongs.addOrReplaceChild("tongs_ember",
                CubeListBuilder.create()
                        .texOffs(220, 198).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F)
                        .texOffs(196, 177).addBox(-1F, -2.5F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2F, -14.4F, 0F, 0F, 0F, 0.20944F));
        PartDefinition giltCirclet = head.addOrReplaceChild("gilt_circlet",
                CubeListBuilder.create()
                        .texOffs(174, 67).addBox(-5.5F, -2F, -5F, 11F, 3F, 10F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -6.6F, 0F, -0.05236F, 0F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point0",
                CubeListBuilder.create()
                        .texOffs(114, 229).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(230, 243).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(236, 243).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(240, 243).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offset(0F, -1.6F, -5F));
        giltCirclet.addOrReplaceChild("circlet_point1",
                CubeListBuilder.create()
                        .texOffs(124, 229).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(246, 243).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(252, 243).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(0, 246).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -1.6F, 5F, 0F, 3.1416F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point2",
                CubeListBuilder.create()
                        .texOffs(134, 229).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(6, 246).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(12, 246).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(16, 246).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(5.5F, -1.6F, 0F, 0F, -1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_point3",
                CubeListBuilder.create()
                        .texOffs(144, 229).addBox(-2F, -3F, -0.5F, 4F, 3F, 1F)
                        .texOffs(22, 246).addBox(-1F, -5F, -0.5F, 2F, 2F, 1F)
                        .texOffs(28, 246).addBox(-0.5F, -7F, -0.5F, 1F, 2F, 1F)
                        .texOffs(32, 246).addBox(-1F, -2.6F, -0.8F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(-5.5F, -1.6F, 0F, 0F, 1.5708F, 0F));
        giltCirclet.addOrReplaceChild("circlet_low0",
                CubeListBuilder.create()
                        .texOffs(84, 215).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(76, 252).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low1",
                CubeListBuilder.create()
                        .texOffs(92, 215).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(80, 252).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, -4.5F));
        giltCirclet.addOrReplaceChild("circlet_low2",
                CubeListBuilder.create()
                        .texOffs(100, 215).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(84, 252).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-5F, -1.8F, 4.5F));
        giltCirclet.addOrReplaceChild("circlet_low3",
                CubeListBuilder.create()
                        .texOffs(108, 215).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.03F))
                        .texOffs(88, 252).addBox(-0.5F, -4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(5F, -1.8F, 4.5F));
        PartDefinition handMirror = armRight.addOrReplaceChild("hand_mirror",
                CubeListBuilder.create()
                        .texOffs(204, 177).addBox(-1.5F, -3F, -1F, 2F, 5F, 2F)
                        .texOffs(116, 215).addBox(-2F, 1.5F, -1.5F, 3F, 2F, 3F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        handMirror.addOrReplaceChild("mirror_glass",
                CubeListBuilder.create()
                        .texOffs(154, 229).addBox(-1F, -2.4F, -0.7F, 2F, 3F, 1F)
                        .texOffs(124, 53).addBox(-4F, -15F, -0.5F, 8F, 13F, 1F)
                        .texOffs(126, 105).addBox(-5.5F, -13.5F, -0.5F, 11F, 10F, 1F, new CubeDeformation(0.05F))
                        .texOffs(26, 145).addBox(-4.5F, -12.5F, -0.8F, 9F, 8F, 1F)
                        .texOffs(230, 81).addBox(-3F, -14F, -0.8F, 6F, 11F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(92, 252).addBox(-0.5F, -16F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -2.6F, 0F, -0.13963F, 0.69813F, 0F));
        PartDefinition skippingVine = chest.addOrReplaceChild("skipping_vine",
                CubeListBuilder.create()
                        .texOffs(234, 198).addBox(5.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F))
                        .texOffs(242, 198).addBox(-7.6F, -1.6F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.07F)),
                PartPose.offset(0F, -3.4F, 0F));
        skippingVine.addOrReplaceChild("vine_0_left",
                CubeListBuilder.create()
                        .texOffs(212, 177).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(38, 246).addBox(0.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(6.6F, 0F, 0F, 0F, 0F, 0.41451F));
        skippingVine.addOrReplaceChild("vine_0_right",
                CubeListBuilder.create()
                        .texOffs(216, 177).addBox(-0.5F, -5.7626F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(48, 246).addBox(-3.4F, -3.82382F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-6.6F, 0F, 0F, 0F, 0F, -0.41451F));
        skippingVine.addOrReplaceChild("vine_1_left",
                CubeListBuilder.create()
                        .texOffs(220, 177).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(58, 246).addBox(0.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(68, 246).addBox(-2.8F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.8F, -5F, 0F, 0F, 0F, -0.11488F));
        skippingVine.addOrReplaceChild("vine_1_right",
                CubeListBuilder.create()
                        .texOffs(224, 177).addBox(-0.5F, -5.5345F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(78, 246).addBox(-3.4F, -3.66415F, -1F, 3F, 1F, 2F)
                        .texOffs(88, 246).addBox(-0.2F, -1.57035F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.8F, -5F, 0F, 0F, 0F, 0.11488F));
        skippingVine.addOrReplaceChild("vine_2_left",
                CubeListBuilder.create()
                        .texOffs(228, 177).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(98, 246).addBox(0.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(8.2F, -10.2F, 0F, 0F, 0F, -0.65108F));
        skippingVine.addOrReplaceChild("vine_2_right",
                CubeListBuilder.create()
                        .texOffs(232, 177).addBox(-0.5F, -5.58015F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.12F))
                        .texOffs(108, 246).addBox(-3.4F, -3.69611F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-8.2F, -10.2F, 0F, 0F, 0F, 0.65108F));
        skippingVine.addOrReplaceChild("vine_3_left",
                CubeListBuilder.create()
                        .texOffs(236, 177).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(118, 246).addBox(0.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(128, 246).addBox(-2.8F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(5F, -14.4F, 0F, 0.010472F, 0.010472F, -1.2611F));
        skippingVine.addOrReplaceChild("vine_3_right",
                CubeListBuilder.create()
                        .texOffs(240, 177).addBox(-0.5F, -5.34976F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.15F))
                        .texOffs(138, 246).addBox(-3.4F, -3.67483F, -1F, 3F, 1F, 2F)
                        .texOffs(148, 246).addBox(-0.2F, -1.57493F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-5F, -14.4F, 0F, 0.010472F, -0.010472F, 1.2611F));
        PartDefinition bee = head.addOrReplaceChild("bee",
                CubeListBuilder.create()
                        .texOffs(40, 93).addBox(-4F, -3F, -3F, 8F, 6F, 6F)
                        .texOffs(192, 116).addBox(-5F, -2.4F, -2.4F, 10F, 5F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(132, 154).addBox(-7F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(96, 252).addBox(4.6F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(158, 246).addBox(-3.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(162, 246).addBox(-3.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(166, 246).addBox(-0.1F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(170, 246).addBox(-0.1F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(174, 246).addBox(2.9F, 2.8F, -1.6F, 1F, 2F, 1F)
                        .texOffs(178, 246).addBox(2.9F, 2.8F, 0.6F, 1F, 2F, 1F)
                        .texOffs(102, 252).addBox(-8.4F, -2.8F, -1.5F, 2F, 1F, 1F)
                        .texOffs(108, 252).addBox(-8.4F, -2.8F, 0.5F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -15.2F, 0F, 0F, 0.31416F, 0.13963F));
        bee.addOrReplaceChild("bee_wing_left",
                CubeListBuilder.create()
                        .texOffs(0, 184).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(182, 246).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, 1.2F, -0.45379F, 0F, 0.24435F));
        bee.addOrReplaceChild("bee_wing_right",
                CubeListBuilder.create()
                        .texOffs(14, 184).addBox(-1F, -7F, -0.5F, 6F, 6F, 1F)
                        .texOffs(188, 246).addBox(0F, -1.2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.8F, -1.2F, 0.45379F, 0F, 0.24435F));
        PartDefinition paperHat = head.addOrReplaceChild("paper_hat",
                CubeListBuilder.create()
                        .texOffs(128, 215).addBox(-7F, -2.4F, -5.2F, 14F, 4F, 1F)
                        .texOffs(158, 215).addBox(-7F, -2.4F, 4.2F, 14F, 4F, 1F)
                        .texOffs(68, 93).addBox(-7F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F))
                        .texOffs(88, 93).addBox(6F, -2F, -4.4F, 1F, 3F, 9F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, 0.069813F, 0F, -0.087266F));
        paperHat.addOrReplaceChild("paper_peak0",
                CubeListBuilder.create()
                        .texOffs(150, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, -1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_peak1",
                CubeListBuilder.create()
                        .texOffs(172, 105).addBox(-5F, -5F, -0.5F, 10F, 10F, 1F),
                PartPose.offsetAndRotation(0F, -2.2F, 1.8F, 0F, 0F, 0.7854F));
        paperHat.addOrReplaceChild("paper_ridge",
                CubeListBuilder.create()
                        .texOffs(108, 93).addBox(-4.5F, -4.5F, -1.5F, 9F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -2.2F, 0F, 0F, 0F, 0.7854F));
        PartDefinition paperBird = armRight.addOrReplaceChild("paper_bird",
                CubeListBuilder.create()
                        .texOffs(160, 229).addBox(-2.5F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        PartDefinition paperBody = paperBird.addOrReplaceChild("paper_body",
                CubeListBuilder.create()
                        .texOffs(0, 204).addBox(-3F, -3F, -1.5F, 6F, 3F, 3F)
                        .texOffs(194, 246).addBox(-2F, -0.4F, -1F, 4F, 1F, 2F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.6F, -1.6F, 0F, 0F, 0.66323F, 0F));
        paperBody.addOrReplaceChild("paper_wing_left",
                CubeListBuilder.create()
                        .texOffs(18, 204).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(188, 215).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(198, 215).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, 0.9F, -0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_wing_right",
                CubeListBuilder.create()
                        .texOffs(32, 204).addBox(-2.9F, -4.6F, -0.5F, 6F, 5F, 1F)
                        .texOffs(204, 215).addBox(-1.5F, -8.2F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.02F))
                        .texOffs(214, 215).addBox(0.4F, -11.6F, -0.5F, 2F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, -2.4F, -0.9F, 0.73304F, 0F, 0F));
        paperBody.addOrReplaceChild("paper_neck",
                CubeListBuilder.create()
                        .texOffs(46, 145).addBox(-1F, -7F, -1F, 2F, 7F, 2F)
                        .texOffs(114, 252).addBox(-3.6F, -7.6F, -0.5F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-2.4F, -1.6F, 0F, 0F, 0F, -0.87266F));
        paperBody.addOrReplaceChild("paper_tail",
                CubeListBuilder.create()
                        .texOffs(250, 198).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F)
                        .texOffs(168, 229).addBox(-0.5F, -8F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(2.4F, -1.8F, 0F, 0F, 0F, 1.0123F));
        PartDefinition shellHat = head.addOrReplaceChild("shell_hat",
                CubeListBuilder.create()
                        .texOffs(142, 53).addBox(-5.5F, -1.4F, -5.5F, 11F, 3F, 11F)
                        .texOffs(204, 20).addBox(4F, -7F, -4F, 2F, 8F, 8F, new CubeDeformation(-0.04F))
                        .texOffs(222, 116).addBox(4F, -8F, -4F, 4F, 2F, 8F)
                        .texOffs(0, 126).addBox(4F, 0F, -4F, 4F, 2F, 8F)
                        .texOffs(146, 154).addBox(4F, -6F, -5F, 4F, 6F, 2F, new CubeDeformation(0.04F))
                        .texOffs(158, 154).addBox(4F, -6F, 3F, 4F, 6F, 2F, new CubeDeformation(0.04F))
                        .texOffs(24, 126).addBox(7F, -9F, -4F, 2F, 2F, 8F, new CubeDeformation(0.06F))
                        .texOffs(44, 126).addBox(7F, 1F, -4F, 2F, 2F, 8F, new CubeDeformation(0.06F))
                        .texOffs(246, 116).addBox(7F, -7F, -6F, 2F, 8F, 2F, new CubeDeformation(0.08F))
                        .texOffs(64, 126).addBox(7F, -7F, 4F, 2F, 8F, 2F, new CubeDeformation(0.08F))
                        .texOffs(244, 81).addBox(7F, -8F, -5F, 2F, 10F, 1F, new CubeDeformation(0.03F))
                        .texOffs(250, 81).addBox(7F, -8F, 4F, 2F, 10F, 1F, new CubeDeformation(0.03F)),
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
                        .texOffs(132, 93).addBox(-4F, -3F, -3F, 4F, 6F, 6F)
                        .texOffs(152, 93).addBox(-3.6F, -3F, -3F, 1F, 6F, 6F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.20944F));
        PartDefinition shell3 = shell2.addOrReplaceChild("shell_3",
                CubeListBuilder.create()
                        .texOffs(170, 154).addBox(-3F, -2F, -2F, 3F, 4F, 4F)
                        .texOffs(184, 154).addBox(-2.6F, -2F, -2F, 1F, 4F, 4F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-3.6F, 0.2F, 0F, 0F, 0F, 0.2618F));
        PartDefinition shell4 = shell3.addOrReplaceChild("shell_4",
                CubeListBuilder.create()
                        .texOffs(172, 229).addBox(-3F, -1F, -1F, 3F, 2F, 2F)
                        .texOffs(182, 229).addBox(-2.6F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.27925F));
        shell4.addOrReplaceChild("shell_5",
                CubeListBuilder.create()
                        .texOffs(124, 252).addBox(-2F, -0.5F, -0.5F, 2F, 1F, 1F)
                        .texOffs(130, 252).addBox(-1.6F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-2.6F, 0.2F, 0F, 0F, 0F, 0.31416F));
        head.addOrReplaceChild("moon_ball",
                CubeListBuilder.create()
                        .texOffs(194, 154).addBox(-6F, -8F, -2F, 12F, 4F, 4F)
                        .texOffs(18, 37).addBox(-2F, -12F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.005F))
                        .texOffs(34, 37).addBox(-2F, -8F, -6F, 4F, 4F, 12F, new CubeDeformation(-0.01F))
                        .texOffs(166, 93).addBox(-5.5F, -9F, -3F, 11F, 6F, 6F, new CubeDeformation(-0.015F))
                        .texOffs(158, 0).addBox(-3F, -11.5F, -3F, 6F, 11F, 6F, new CubeDeformation(-0.02F))
                        .texOffs(182, 0).addBox(-3F, -9F, -5.5F, 6F, 6F, 11F, new CubeDeformation(-0.025F))
                        .texOffs(186, 53).addBox(-5F, -9.5F, -3.5F, 10F, 7F, 7F, new CubeDeformation(-0.03F))
                        .texOffs(216, 0).addBox(-3.5F, -11F, -3.5F, 7F, 10F, 7F, new CubeDeformation(-0.035F))
                        .texOffs(0, 20).addBox(-3.5F, -9.5F, -5F, 7F, 7F, 10F, new CubeDeformation(-0.04F))
                        .texOffs(66, 37).addBox(-4.5F, -10F, -4F, 9F, 8F, 8F, new CubeDeformation(-0.045F))
                        .texOffs(34, 20).addBox(-4F, -10.5F, -4F, 8F, 9F, 8F, new CubeDeformation(-0.05F))
                        .texOffs(66, 20).addBox(-4F, -10F, -4.5F, 8F, 8F, 9F, new CubeDeformation(-0.055F)),
                PartPose.offset(0F, -8.2F, 0F));
        PartDefinition minersCandle = head.addOrReplaceChild("miners_candle",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-6F, 0F, -7.5F, 12F, 1F, 13F)
                        .texOffs(216, 67).addBox(-5F, -3F, -4.8F, 10F, 3F, 10F)
                        .texOffs(226, 154).addBox(-2F, -2.4F, -9.2F, 4F, 3F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -6.4F, 0F, -0.069813F, 0F, 0F));
        PartDefinition candle = minersCandle.addOrReplaceChild("candle",
                CubeListBuilder.create()
                        .texOffs(72, 126).addBox(-1.5F, -7F, -1.5F, 3F, 7F, 3F)
                        .texOffs(220, 215).addBox(-2.2F, -4.4F, -1F, 1F, 4F, 1F)
                        .texOffs(188, 229).addBox(1.2F, -5.6F, -0.6F, 1F, 3F, 1F)
                        .texOffs(134, 252).addBox(-0.5F, -8F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -2.4F, -7.3F, 0.069813F, 0F, 0F));
        candle.addOrReplaceChild("candle_flame",
                CubeListBuilder.create()
                        .texOffs(46, 204).addBox(-1.5F, -3.4F, -1.5F, 3F, 3F, 3F)
                        .texOffs(192, 229).addBox(-1F, -5F, -1F, 2F, 2F, 2F)
                        .texOffs(206, 246).addBox(-0.5F, -6.4F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -7.8F, 0F));
        PartDefinition clod = armRight.addOrReplaceChild("clod",
                CubeListBuilder.create()
                        .texOffs(220, 53).addBox(-7F, -8F, -4F, 10F, 6F, 8F)
                        .texOffs(54, 145).addBox(-5.5F, -10F, -3F, 7F, 3F, 6F)
                        .texOffs(80, 145).addBox(-8.4F, -6.5F, -2.5F, 3F, 4F, 5F)
                        .texOffs(0, 162).addBox(-5F, -3F, -3F, 6F, 2F, 6F)
                        .texOffs(28, 184).addBox(1.6F, -9F, -2F, 3F, 3F, 4F)
                        .texOffs(224, 215).addBox(-6.6F, -2.4F, 1F, 1F, 4F, 1F)
                        .texOffs(200, 229).addBox(-7.6F, -3F, -2F, 1F, 3F, 1F)
                        .texOffs(58, 204).addBox(1.6F, -2.4F, 0.6F, 1F, 5F, 1F)
                        .texOffs(228, 215).addBox(2.6F, -6.4F, -1F, 1F, 4F, 1F, new CubeDeformation(-0.03F)),
                PartPose.offsetAndRotation(-1.2F, 3.8F, -0.8F, 0F, 0F, -2.1293F));
        clod.addOrReplaceChild("clod_shoot",
                CubeListBuilder.create()
                        .texOffs(62, 204).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(210, 246).addBox(-3.5F, -6F, -1F, 3F, 1F, 2F)
                        .texOffs(220, 246).addBox(0.4F, -7F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(-3.4F, -9.6F, 0F, 0F, 0F, -0.17453F));
        clod.addOrReplaceChild("clod_sprig",
                CubeListBuilder.create()
                        .texOffs(204, 229).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F)
                        .texOffs(230, 246).addBox(-0.5F, -4F, -1F, 3F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -9.6F, 0.6F, 0F, 0F, 0.34907F));
        hipsBulk.addOrReplaceChild("smock_flyer_core",
                CubeListBuilder.create()
                        .texOffs(42, 184).addBox(-3F, -2.6F, -2.5F, 6F, 2F, 5F, new CubeDeformation(0.1F))
                        .texOffs(24, 162).addBox(-3F, -0.8F, -3.1F, 6F, 2F, 6F),
                PartPose.offset(0F, 0F, 0F));
        hipsBulk.addOrReplaceChild("smock_flyer_back",
                CubeListBuilder.create()
                        .texOffs(66, 204).addBox(-2.8F, 0F, -0.7F, 5F, 5F, 1F, new CubeDeformation(0.1F))
                        .texOffs(138, 252).addBox(-2.8F, 4.6F, -0.9F, 5F, 1F, 1F, new CubeDeformation(0.26F)),
                PartPose.offsetAndRotation(0F, -2F, 2F, 1.0123F, 0F, 0F));
        hipsBulk.addOrReplaceChild("smock_flyer_fill",
                CubeListBuilder.create()
                        .texOffs(64, 184).addBox(-2.6F, 0F, -1.6F, 5F, 4F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -1.4F, 1.4F, 0.5236F, 0F, 0F));
        PartDefinition smockFlyerSideLeft = hips.addOrReplaceChild("smock_flyer_side_left",
                CubeListBuilder.create()
                        .texOffs(84, 126).addBox(-0.6F, 0F, -2.5F, 2F, 5F, 5F),
                PartPose.offsetAndRotation(2.4F, -2.8F, 0F, 0F, 0F, -0.90757F));
        PartDefinition smockFlyerSideRight = hips.addOrReplaceChild("smock_flyer_side_right",
                CubeListBuilder.create()
                        .texOffs(98, 126).addBox(-1.4F, 0F, -2.5F, 2F, 5F, 5F),
                PartPose.offsetAndRotation(-2.4F, -2.8F, 0F, 0F, 0F, 0.90757F));
        smockFlyerSideLeft.addOrReplaceChild("smock_flyer_gore_left",
                CubeListBuilder.create()
                        .texOffs(112, 126).addBox(-0.8F, 0.3F, -2.6F, 2F, 5F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(-0.4F, 0F, 0F, 0F, 0F, 0.38397F));
        smockFlyerSideRight.addOrReplaceChild("smock_flyer_gore_right",
                CubeListBuilder.create()
                        .texOffs(126, 126).addBox(-1.2F, 0.3F, -2.6F, 2F, 5F, 5F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0.4F, 0F, 0F, 0F, 0F, -0.38397F));
        smockFlyerSideLeft.addOrReplaceChild("smock_flyer_inner_left",
                CubeListBuilder.create()
                        .texOffs(96, 145).addBox(-1F, 0.4F, -2.7F, 2F, 4F, 5F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(-0.6F, 0.2F, 0F, 0F, 0F, 0.76794F));
        smockFlyerSideRight.addOrReplaceChild("smock_flyer_inner_right",
                CubeListBuilder.create()
                        .texOffs(110, 145).addBox(-1F, 0.4F, -2.7F, 2F, 4F, 5F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.6F, 0.2F, 0F, 0F, 0F, -0.76794F));
        smockFlyerSideLeft.addOrReplaceChild("smock_flyer_tip_left",
                CubeListBuilder.create()
                        .texOffs(124, 145).addBox(-1F, -0.2F, -2.9F, 1F, 3F, 6F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0.5F, 4.4F, 0F, 0F, 0F, -0.97738F));
        smockFlyerSideRight.addOrReplaceChild("smock_flyer_tip_right",
                CubeListBuilder.create()
                        .texOffs(138, 145).addBox(0F, -0.2F, -2.9F, 1F, 3F, 6F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-0.5F, 4.4F, 0F, 0F, 0F, 0.97738F));
        hipsBulk.addOrReplaceChild("smock_pond_core",
                CubeListBuilder.create()
                        .texOffs(80, 184).addBox(-3F, -2.8F, -2.6F, 6F, 2F, 5F, new CubeDeformation(0.1F))
                        .texOffs(152, 145).addBox(-3F, -1.1F, -3.6F, 6F, 2F, 7F)
                        .texOffs(140, 126).addBox(-3F, 0.7F, -4.2F, 6F, 2F, 8F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, 0F, 0F));
        hips.addOrReplaceChild("smock_pond_side_left",
                CubeListBuilder.create()
                        .texOffs(78, 204).addBox(-0.5F, -2.8F, -2F, 2F, 2F, 4F)
                        .texOffs(102, 184).addBox(-0.5F, -1.4F, -3F, 3F, 1F, 6F, new CubeDeformation(0.12F))
                        .texOffs(90, 204).addBox(-0.5F, -0.6F, -2.4F, 3F, 1F, 5F)
                        .texOffs(48, 162).addBox(-0.5F, 0.4F, -3.4F, 4F, 1F, 7F, new CubeDeformation(0.16F))
                        .texOffs(120, 184).addBox(-0.5F, 1.2F, -2.8F, 4F, 1F, 6F)
                        .texOffs(70, 162).addBox(-0.5F, 1.9F, -3.6F, 4F, 1F, 7F, new CubeDeformation(0.02F)),
                PartPose.offset(3F, 0F, 0F));
        hips.addOrReplaceChild("smock_pond_side_right",
                CubeListBuilder.create()
                        .texOffs(106, 204).addBox(-1.5F, -2.8F, -2F, 2F, 2F, 4F)
                        .texOffs(140, 184).addBox(-2.5F, -1.4F, -3F, 3F, 1F, 6F, new CubeDeformation(0.12F))
                        .texOffs(118, 204).addBox(-2.5F, -0.6F, -2.4F, 3F, 1F, 5F)
                        .texOffs(92, 162).addBox(-3.5F, 0.4F, -3.4F, 4F, 1F, 7F, new CubeDeformation(0.16F))
                        .texOffs(158, 184).addBox(-3.5F, 1.2F, -2.8F, 4F, 1F, 6F)
                        .texOffs(114, 162).addBox(-3.5F, 1.9F, -3.6F, 4F, 1F, 7F, new CubeDeformation(0.02F)),
                PartPose.offset(-3F, 0F, 0F));
        chestBulk.addOrReplaceChild("smock_player_core",
                CubeListBuilder.create()
                        .texOffs(232, 215).addBox(-2.5F, 0.5F, -2F, 5F, 1F, 4F, new CubeDeformation(0.4F))
                        .texOffs(0, 220).addBox(-2.5F, 1.4F, -2F, 5F, 1F, 4F, new CubeDeformation(0.16F)),
                PartPose.offset(0F, 0F, 0F));
        hips.addOrReplaceChild("smock_player_thigh_left",
                CubeListBuilder.create()
                        .texOffs(18, 220).addBox(-1.1F, -2.6F, -1.2F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(1.7F, 0F, 0F));
        hips.addOrReplaceChild("smock_player_thigh_right",
                CubeListBuilder.create()
                        .texOffs(26, 220).addBox(-0.9F, -2.6F, -1.2F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(-1.7F, 0F, 0F));
        PartDefinition smockPlayerTails = chest.addOrReplaceChild("smock_player_tails",
                CubeListBuilder.create()
                        .texOffs(34, 220).addBox(-0.4F, -1.2F, -1.4F, 2F, 2F, 3F),
                PartPose.offset(2.5F, 1F, 0.4F));
        smockPlayerTails.addOrReplaceChild("smock_player_end_long",
                CubeListBuilder.create()
                        .texOffs(250, 136).addBox(-1F, 0F, -0.5F, 2F, 7F, 1F),
                PartPose.offsetAndRotation(0.8F, 0F, -0.4F, 0.48869F, 0F, -1.1519F));
        smockPlayerTails.addOrReplaceChild("smock_player_end_short",
                CubeListBuilder.create()
                        .texOffs(134, 204).addBox(-1F, 0F, -0.5F, 2F, 5F, 1F),
                PartPose.offsetAndRotation(0.8F, 0.4F, 0.5F, 0.76794F, 0F, -0.5236F));
        hipsBulk.addOrReplaceChild("smock_minder_core",
                CubeListBuilder.create()
                        .texOffs(44, 220).addBox(-3F, -3F, -2F, 6F, 1F, 4F, new CubeDeformation(0.3F))
                        .texOffs(178, 184).addBox(-3F, -2F, -4.8F, 6F, 3F, 4F)
                        .texOffs(208, 229).addBox(-2.5F, 0.4F, -4.3F, 5F, 1F, 3F)
                        .texOffs(64, 220).addBox(-3F, -2.6F, -5.2F, 6F, 1F, 4F, new CubeDeformation(0.06F)),
                PartPose.offset(0F, 0F, 0F));
        hips.addOrReplaceChild("smock_minder_side_left",
                CubeListBuilder.create()
                        .texOffs(136, 162).addBox(-0.5F, -1.7F, -4.5F, 3F, 3F, 5F)
                        .texOffs(84, 220).addBox(-0.4F, 0.6F, -4.2F, 2F, 1F, 4F, new CubeDeformation(0.04F))
                        .texOffs(140, 204).addBox(-0.5F, -2.3F, -4.8F, 3F, 1F, 5F, new CubeDeformation(0.14F))
                        .texOffs(156, 204).addBox(2.1F, -1F, -4F, 1F, 2F, 4F, new CubeDeformation(0.1F)),
                PartPose.offset(3F, 0F, 0F));
        hips.addOrReplaceChild("smock_minder_side_right",
                CubeListBuilder.create()
                        .texOffs(152, 162).addBox(-2.5F, -1.7F, -4.5F, 3F, 3F, 5F)
                        .texOffs(96, 220).addBox(-1.6F, 0.6F, -4.2F, 2F, 1F, 4F, new CubeDeformation(0.04F))
                        .texOffs(166, 204).addBox(-2.5F, -2.3F, -4.8F, 3F, 1F, 5F, new CubeDeformation(0.14F))
                        .texOffs(182, 204).addBox(-3.1F, -1F, -4F, 1F, 2F, 4F, new CubeDeformation(0.1F)),
                PartPose.offset(-3F, 0F, 0F));
        hips.addOrReplaceChild("smock_minder_bow_left",
                CubeListBuilder.create()
                        .texOffs(224, 229).addBox(0F, -1.4F, -0.5F, 6F, 3F, 1F)
                        .texOffs(250, 215).addBox(4.8F, -1.9F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(1F, -2.2F, 2.8F, 0F, -0.20944F, 0.45379F));
        hips.addOrReplaceChild("smock_minder_bow_right",
                CubeListBuilder.create()
                        .texOffs(238, 229).addBox(-6F, -1.4F, -0.5F, 6F, 3F, 1F)
                        .texOffs(108, 220).addBox(-5.8F, -1.9F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(-1F, -2.2F, 2.8F, 0F, 0.20944F, -0.45379F));
        chestBulk.addOrReplaceChild("smock_traveller_core",
                CubeListBuilder.create()
                        .texOffs(244, 154).addBox(-2.5F, 0F, 0F, 5F, 7F, 1F),
                PartPose.offsetAndRotation(0F, -3.8F, 1.9F, 0.27925F, 0F, 0F));
        chest.addOrReplaceChild("smock_traveller_side_left",
                CubeListBuilder.create()
                        .texOffs(168, 162).addBox(-0.6F, 0F, 0F, 3F, 7F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(2.2F, -3.6F, 2.2F, 0.27925F, 0F, -0.45379F));
        chest.addOrReplaceChild("smock_traveller_side_right",
                CubeListBuilder.create()
                        .texOffs(176, 162).addBox(-2.4F, 0F, 0F, 3F, 7F, 1F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(-2.2F, -3.6F, 2.2F, 0.27925F, 0F, 0.45379F));
        chest.addOrReplaceChild("smock_traveller_roll",
                CubeListBuilder.create()
                        .texOffs(198, 184).addBox(-6F, -2F, -1.5F, 12F, 4F, 3F)
                        .texOffs(0, 191).addBox(-6F, -1.5F, -2F, 12F, 3F, 4F, new CubeDeformation(-0.02F)),
                PartPose.offset(0F, -3F, 5.6F));
        chest.addOrReplaceChild("smock_traveller_end_left",
                CubeListBuilder.create()
                        .texOffs(228, 184).addBox(0F, -2F, -1.5F, 4F, 4F, 3F, new CubeDeformation(0.12F))
                        .texOffs(32, 191).addBox(0F, -1.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0.1F)),
                PartPose.offset(5F, -3F, 5.6F));
        chest.addOrReplaceChild("smock_traveller_end_right",
                CubeListBuilder.create()
                        .texOffs(242, 184).addBox(-4F, -2F, -1.5F, 4F, 4F, 3F, new CubeDeformation(0.12F))
                        .texOffs(48, 191).addBox(-4F, -1.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0.1F)),
                PartPose.offset(-5F, -3F, 5.6F));
        armLeft.addOrReplaceChild("trim_cuffs_left",
                CubeListBuilder.create()
                        .texOffs(0, 233).addBox(0F, -0.6F, -1.5F, 4F, 1F, 3F)
                        .texOffs(240, 246).addBox(0.4F, 0.3F, -1F, 3F, 1F, 2F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(1.6F, 2.2F, 0F, 0F, -0.48869F, -0.59341F));
        armRight.addOrReplaceChild("trim_cuffs_right",
                CubeListBuilder.create()
                        .texOffs(14, 233).addBox(-4F, -0.6F, -1.5F, 4F, 1F, 3F)
                        .texOffs(0, 249).addBox(-3.4F, 0.3F, -1F, 3F, 1F, 2F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-1.6F, 2.2F, 0F, 0F, 0.48869F, 0.59341F));
        hipsBulk.addOrReplaceChild("trim_ripple_core",
                CubeListBuilder.create()
                        .texOffs(64, 191).addBox(-3F, -0.9F, -3F, 6F, 1F, 6F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, 0F, 0F));
        hips.addOrReplaceChild("trim_ripple_side_left",
                CubeListBuilder.create()
                        .texOffs(192, 204).addBox(-0.4F, -0.5F, -2.4F, 3F, 1F, 5F, new CubeDeformation(0.05F))
                        .texOffs(112, 220).addBox(2F, -1.3F, -2F, 1F, 1F, 4F, new CubeDeformation(0.14F)),
                PartPose.offset(3F, -0.4F, 0F));
        hips.addOrReplaceChild("trim_ripple_side_right",
                CubeListBuilder.create()
                        .texOffs(208, 204).addBox(-2.6F, -0.5F, -2.4F, 3F, 1F, 5F, new CubeDeformation(0.05F))
                        .texOffs(122, 220).addBox(-3F, -1.3F, -2F, 1F, 1F, 4F, new CubeDeformation(0.14F)),
                PartPose.offset(-3F, -0.4F, 0F));
        chestBulk.addOrReplaceChild("trim_sash_core",
                CubeListBuilder.create()
                        .texOffs(132, 220).addBox(-2.5F, 0.45F, -2F, 5F, 1F, 4F, new CubeDeformation(0.38F)),
                PartPose.offset(0F, 0F, 0F));
        chest.addOrReplaceChild("trim_sash_tail",
                CubeListBuilder.create()
                        .texOffs(244, 177).addBox(-0.8F, 0F, -0.5F, 2F, 6F, 1F)
                        .texOffs(28, 233).addBox(-0.6F, -0.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(2.7F, 0.9F, 0.3F, 0.5236F, 0F, -0.83776F));
        hips.addOrReplaceChild("trim_pocket",
                CubeListBuilder.create()
                        .texOffs(224, 204).addBox(-3.6F, -0.8F, -1.5F, 4F, 3F, 3F)
                        .texOffs(36, 233).addBox(-3.8F, -1.4F, -1.5F, 4F, 1F, 3F, new CubeDeformation(0.14F)),
                PartPose.offset(-2.8F, -0.4F, -0.6F));
        chest.addOrReplaceChild("trim_bedroll",
                CubeListBuilder.create()
                        .texOffs(244, 0).addBox(-1F, -7F, -1.5F, 2F, 14F, 3F)
                        .texOffs(100, 37).addBox(-1.5F, -7F, -1F, 3F, 14F, 2F, new CubeDeformation(-0.03F))
                        .texOffs(50, 233).addBox(-1.5F, -5F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.16F))
                        .texOffs(62, 233).addBox(-1.5F, 4F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.16F)),
                PartPose.offsetAndRotation(0F, -2.2F, 4.4F, 0F, 0F, 0.90757F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
