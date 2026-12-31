// Written by tools/sculpt.py from tools/creatures/garden_goat_kid.py. Change that, not this.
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

/** It wants what happened to you. */
public class GoatKidModel extends EntityModel<LivingEntityRenderState> {
    public GoatKidModel(ModelPart root) {
        super(root);
        // Her own horns, until somebody says which she has.
        ModelPart head = root.getChild("body").getChild("trunk").getChild("head");
        head.getChild("horns_prongs").visible = false;
        head.getChild("horns_spires").visible = false;
        head.getChild("horns_sabres").visible = false;
        head.getChild("horns_curls").visible = false;
        head.getChild("horns_corkscrews").visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition trunk = body.addOrReplaceChild("trunk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -5F, -8F, 7F, 7F, 9F, new CubeDeformation(0.05F))
                        .texOffs(32, 0).addBox(-4F, -4F, -7.4F, 8F, 5F, 8F, new CubeDeformation(0.05F))
                        .texOffs(144, 16).addBox(-2.5F, -5.8F, -7.2F, 5F, 1F, 8F, new CubeDeformation(0.05F))
                        .texOffs(234, 43).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(32, 35).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(48, 35).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(206, 56).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -3.6F, 1F, -0.55851F, 0F, 0F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(244, 26).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, 1F, -6.4F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(72, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, 1F, -6.4F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(80, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, -5F, 3F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(88, 35).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, -5F, 3F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4F, -5F, -5F, 8F, 6F, 6F)
                        .texOffs(214, 56).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(28, 72).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(224, 56).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(46, 72).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(58, 72).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(68, 72).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(78, 72).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(88, 72).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(98, 72).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-1.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(12, 50).addBox(-2.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(24, 50).addBox(-2.3F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.1F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(36, 50).addBox(-1.7F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.1F, -1.9F, -2.8F));
        head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create()
                        .texOffs(108, 72).addBox(0.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(116, 72).addBox(-2.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(172, 84).addBox(1.2F, -2.9F, -0.2F, 1F, 1F, 1F)
                        .texOffs(176, 84).addBox(-2.2F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(238, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(246, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(8, 62).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(124, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(128, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(246, 43).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(48, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(56, 50).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(0, 81).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(60, 50).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(4, 81).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(16, 62).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(8, 81).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(20, 62).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(12, 81).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        PartDefinition markShot = head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(180, 84).addBox(-7F, -0.5F, -0.5F, 14F, 1F, 1F, new CubeDeformation(0.3F))
                        .texOffs(64, 50).addBox(-10F, -2.5F, -0.5F, 6F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(78, 50).addBox(-10F, -0.5F, -2.5F, 6F, 1F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(24, 62).addBox(7F, -1.5F, -1F, 2F, 3F, 2F)
                        .texOffs(210, 84).addBox(9F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -8F, -2.6F, 0F, -0.41888F, 0.22689F));
        markShot.addOrReplaceChild("shot_stub",
                CubeListBuilder.create()
                        .texOffs(252, 26).addBox(-0.5F, -5F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.3F))
                        .texOffs(32, 62).addBox(-2.5F, -7.6F, -0.5F, 5F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(170, 16).addBox(-0.5F, -7.6F, -2.5F, 1F, 4F, 5F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3F, 0.6F, 0.4F, -0.27925F, 0.34907F, 0.27925F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(16, 81).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(214, 84).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(132, 72).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        thread.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(136, 72).addBox(-1F, -0.4F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.9F, 0.9F, 0.2F));
        PartDefinition threadLow = threadEnd.addOrReplaceChild("thread_low",
                CubeListBuilder.create(),
                PartPose.offset(0F, 5.6F, 0F));
        threadEnd.addOrReplaceChild("bead_1",
                CubeListBuilder.create()
                        .texOffs(220, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 2.4F, 0F));
        threadEnd.addOrReplaceChild("bead_2",
                CubeListBuilder.create()
                        .texOffs(224, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.65F, 0F));
        threadEnd.addOrReplaceChild("bead_3",
                CubeListBuilder.create()
                        .texOffs(228, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 4.9F, 0F));
        threadLow.addOrReplaceChild("bead_4",
                CubeListBuilder.create()
                        .texOffs(232, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.55F, 0F));
        threadLow.addOrReplaceChild("bead_5",
                CubeListBuilder.create()
                        .texOffs(236, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 1.8F, 0F));
        threadLow.addOrReplaceChild("bead_6",
                CubeListBuilder.create()
                        .texOffs(240, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.05F, 0F));
        threadLow.addOrReplaceChild("bead_7",
                CubeListBuilder.create()
                        .texOffs(244, 84).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 4.3F, 0F));
        trunk.addOrReplaceChild("mark_blasted",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-5F, -7F, -9.6F, 10F, 9F, 3F)
                        .texOffs(54, 26).addBox(-6F, -5.6F, -9F, 12F, 6F, 2F)
                        .texOffs(118, 0).addBox(-5F, -7F, -0.4F, 10F, 9F, 3F)
                        .texOffs(82, 26).addBox(-6F, -5.6F, 0F, 12F, 6F, 2F)
                        .texOffs(182, 16).addBox(-4F, -5.6F, 2F, 8F, 7F, 2F)
                        .texOffs(0, 16).addBox(-4.6F, -0.4F, -6.8F, 9F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mark_blasted_head",
                CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-4.5F, -3.4F, -1.2F, 9F, 6F, 4F)
                        .texOffs(44, 62).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(96, 35).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(110, 26).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        trunk.addOrReplaceChild("bristles",
                CubeListBuilder.create()
                        .texOffs(24, 81).addBox(-2.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-0.5F, -2.6F, -3.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(1.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-2.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-0.5F, -2.6F, 2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(1.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-1.6F, -2.6F, 3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(0.7F, -2.6F, -3.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-2.6F, 0.6F, -2.8F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(1.6F, 0.6F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-2.4F, 0.6F, 0.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(1.8F, 0.6F, 2.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-0.6F, 0.6F, -2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(24, 81).addBox(-0.2F, 0.6F, 1.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(-3.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 84).addBox(1.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-2.4F, -1.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-0.6F, -0.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(1.4F, -1.6F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-1.6F, 1F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(0.8F, 1.2F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-2.4F, -1.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-0.6F, -0.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(1.4F, -1.6F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(-1.6F, 1F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(28, 81).addBox(0.8F, 1.2F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, -1.6F, -3.5F));
        PartDefinition markFellFrontLeft = legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(62, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontLeft.addOrReplaceChild("fell_wing_front_left",
                CubeListBuilder.create()
                        .texOffs(74, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(100, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(82, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellFrontRight = legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(92, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontRight.addOrReplaceChild("fell_wing_front_right",
                CubeListBuilder.create()
                        .texOffs(104, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(110, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(112, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markFellBackLeft = legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(122, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackLeft.addOrReplaceChild("fell_wing_back_left",
                CubeListBuilder.create()
                        .texOffs(134, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(120, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(142, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellBackRight = legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(152, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackRight.addOrReplaceChild("fell_wing_back_right",
                CubeListBuilder.create()
                        .texOffs(164, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(130, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(172, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markWebbed = trunk.addOrReplaceChild("mark_webbed",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-3F, 3.4F, -6.9F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
                        .texOffs(14, 87).addBox(-3F, 5F, 0.6F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
                        .texOffs(126, 26).addBox(2.3F, 3.2F, -6F, 1F, 1F, 7F, new CubeDeformation(-0.24F))
                        .texOffs(142, 26).addBox(-3.3F, 4.4F, -6F, 1F, 1F, 7F, new CubeDeformation(-0.24F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition webBehind = markWebbed.addOrReplaceChild("web_behind",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(2.2F, -3.6F, 0.6F, 0.069813F, 0.45379F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_0",
                CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 11F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_0",
                CubeListBuilder.create()
                        .texOffs(34, 81).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_1",
                CubeListBuilder.create()
                        .texOffs(144, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 6.4F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_2",
                CubeListBuilder.create()
                        .texOffs(182, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_1",
                CubeListBuilder.create()
                        .texOffs(58, 16).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 9F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.45379F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_0",
                CubeListBuilder.create()
                        .texOffs(40, 81).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.57814F, 3.23566F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_1",
                CubeListBuilder.create()
                        .texOffs(152, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.80558F, 5.75228F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_2",
                CubeListBuilder.create()
                        .texOffs(192, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -4.03301F, 8.26891F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_2",
                CubeListBuilder.create()
                        .texOffs(232, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 10F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.90757F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_0",
                CubeListBuilder.create()
                        .texOffs(46, 81).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.83684F, 2.21638F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_1",
                CubeListBuilder.create()
                        .texOffs(160, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -5.04327F, 3.94023F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_2",
                CubeListBuilder.create()
                        .texOffs(202, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -7.2497F, 5.66409F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_3",
                CubeListBuilder.create()
                        .texOffs(168, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 11F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.3614F, 0F, 0F));
        webBehind.addOrReplaceChild("web_spider",
                CubeListBuilder.create()
                        .texOffs(212, 62).addBox(-0.5F, -1F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(168, 72).addBox(-1F, 2.4F, -1F, 2F, 2F, 2F)
                        .texOffs(28, 87).addBox(-2F, 2.9F, -0.5F, 4F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(216, 62).addBox(-0.5F, 2.9F, -2F, 1F, 1F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0.6F, 10F));
        legFrontLeft.addOrReplaceChild("mark_webbed_front_left",
                CubeListBuilder.create()
                        .texOffs(226, 62).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markWebbedFrontRight = legFrontRight.addOrReplaceChild("mark_webbed_front_right",
                CubeListBuilder.create()
                        .texOffs(238, 62).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_webbed_back_left",
                CubeListBuilder.create()
                        .texOffs(0, 67).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_webbed_back_right",
                CubeListBuilder.create()
                        .texOffs(12, 67).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition webBefore = markWebbedFrontRight.addOrReplaceChild("web_before",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.2F, 0.8F, 0F, 0F, -1.2566F, 0F));
        webBefore.addOrReplaceChild("web_before_out_0",
                CubeListBuilder.create()
                        .texOffs(124, 35).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 6F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_0_0",
                CubeListBuilder.create()
                        .texOffs(38, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_0_1",
                CubeListBuilder.create()
                        .texOffs(176, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_1",
                CubeListBuilder.create()
                        .texOffs(24, 67).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 4F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.59341F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_0",
                CubeListBuilder.create()
                        .texOffs(42, 87).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.4539F, 2.1555F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_1",
                CubeListBuilder.create()
                        .texOffs(184, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.57229F, 3.81357F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_2",
                CubeListBuilder.create()
                        .texOffs(140, 50).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 5F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.1868F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(138, 35).addBox(-1.55F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(52, 81).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(46, 87).addBox(2.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(50, 87).addBox(3.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(54, 87).addBox(2.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(60, 87).addBox(2.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(64, 87).addBox(3.2F, 2.6F, -1.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dizzy_left",
                CubeListBuilder.create()
                        .texOffs(152, 50).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0.6F, -0.1F, -2.1F));
        eyeLeft.addOrReplaceChild("mark_hungry_left",
                CubeListBuilder.create()
                        .texOffs(158, 26).addBox(-1.6F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(152, 35).addBox(-2.45F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(56, 81).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(68, 87).addBox(-3.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(72, 87).addBox(-4.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(76, 87).addBox(-4.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(82, 87).addBox(-3.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(86, 87).addBox(-4.2F, 2.6F, -1.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dizzy_right",
                CubeListBuilder.create()
                        .texOffs(166, 35).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, new CubeDeformation(-0.4F)),
                PartPose.offset(-0.5F, 0.2F, -2F));
        eyeRight.addOrReplaceChild("mark_hungry_right",
                CubeListBuilder.create()
                        .texOffs(174, 26).addBox(-3.4F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markThrown = head.addOrReplaceChild("mark_thrown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2F));
        PartDefinition thrownLeft = markThrown.addOrReplaceChild("thrown_left",
                CubeListBuilder.create()
                        .texOffs(202, 16).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.6F, 0F, 0F, 0F, 1.1519F));
        PartDefinition thrownRight = markThrown.addOrReplaceChild("thrown_right",
                CubeListBuilder.create()
                        .texOffs(218, 16).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.6F, 0F, 0F, 0F, -1.1519F));
        PartDefinition thrown0Left = thrownLeft.addOrReplaceChild("thrown_0_left",
                CubeListBuilder.create()
                        .texOffs(234, 16).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, -1.0123F));
        PartDefinition thrown0Right = thrownRight.addOrReplaceChild("thrown_0_right",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, 1.0123F));
        PartDefinition thrown1Left = thrown0Left.addOrReplaceChild("thrown_1_left",
                CubeListBuilder.create()
                        .texOffs(16, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown1Right = thrown0Right.addOrReplaceChild("thrown_1_right",
                CubeListBuilder.create()
                        .texOffs(32, 26).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown2Left = thrown1Left.addOrReplaceChild("thrown_2_left",
                CubeListBuilder.create()
                        .texOffs(190, 26).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown2Right = thrown1Right.addOrReplaceChild("thrown_2_right",
                CubeListBuilder.create()
                        .texOffs(202, 26).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown3Left = thrown2Left.addOrReplaceChild("thrown_3_left",
                CubeListBuilder.create()
                        .texOffs(214, 26).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, 0.087266F));
        PartDefinition thrown3Right = thrown2Right.addOrReplaceChild("thrown_3_right",
                CubeListBuilder.create()
                        .texOffs(226, 26).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, -0.087266F));
        PartDefinition thrown4Left = thrown3Left.addOrReplaceChild("thrown_4_left",
                CubeListBuilder.create()
                        .texOffs(164, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown4Right = thrown3Right.addOrReplaceChild("thrown_4_right",
                CubeListBuilder.create()
                        .texOffs(172, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, -0.087266F));
        PartDefinition thrown5Left = thrown4Left.addOrReplaceChild("thrown_5_left",
                CubeListBuilder.create()
                        .texOffs(180, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown5Right = thrown4Right.addOrReplaceChild("thrown_5_right",
                CubeListBuilder.create()
                        .texOffs(188, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, -0.087266F));
        thrown5Left.addOrReplaceChild("thrown_6_left",
                CubeListBuilder.create()
                        .texOffs(192, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, 0.087266F));
        thrown5Right.addOrReplaceChild("thrown_6_right",
                CubeListBuilder.create()
                        .texOffs(196, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, -0.087266F));
        PartDefinition markPricked = head.addOrReplaceChild("mark_pricked",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        markPricked.addOrReplaceChild("pricked_left",
                CubeListBuilder.create()
                        .texOffs(180, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(34, 67).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(90, 87).addBox(1.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(200, 72).addBox(2.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(96, 87).addBox(-2.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(100, 87).addBox(-0.4F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(104, 87).addBox(-0.6F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(108, 87).addBox(1.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.10472F, 0F, 0.27925F));
        PartDefinition prickedRight = markPricked.addOrReplaceChild("pricked_right",
                CubeListBuilder.create()
                        .texOffs(192, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(42, 67).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(112, 87).addBox(-3.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(204, 72).addBox(-3.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(118, 87).addBox(1.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(122, 87).addBox(-0.6F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(126, 87).addBox(-0.4F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(130, 87).addBox(-2.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.10472F, 0F, -0.27925F));
        prickedRight.addOrReplaceChild("pricked_flower",
                CubeListBuilder.create()
                        .texOffs(196, 50).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(208, 72).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -6.5F, 0F));
        PartDefinition markTiferet = head.addOrReplaceChild("mark_tiferet",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition tiferetLeft = markTiferet.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(204, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.13963F, 0F, 0.27925F));
        PartDefinition tiferetRight = markTiferet.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(216, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.13963F, 0F, -0.27925F));
        PartDefinition tiferetBendLeft = tiferetLeft.addOrReplaceChild("tiferet_bend_left",
                CubeListBuilder.create()
                        .texOffs(216, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tiferetBendRight = tiferetRight.addOrReplaceChild("tiferet_bend_right",
                CubeListBuilder.create()
                        .texOffs(224, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, -0.17453F));
        tiferetBendLeft.addOrReplaceChild("tiferet_tip_left",
                CubeListBuilder.create()
                        .texOffs(250, 62).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, -0.24435F));
        tiferetBendRight.addOrReplaceChild("tiferet_tip_right",
                CubeListBuilder.create()
                        .texOffs(50, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, 0.24435F));
        PartDefinition markWheel = head.addOrReplaceChild("mark_wheel",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5F, -9.4F, -2.9F, 0F, 0.24435F, -0.17453F));
        markWheel.addOrReplaceChild("wheel_rim",
                CubeListBuilder.create()
                        .texOffs(78, 16).addBox(-4.5F, -4.5F, -0.5F, 9F, 9F, 1F)
                        .texOffs(134, 87).addBox(-2.5F, -5.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(138, 87).addBox(2F, -5.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(142, 87).addBox(4.4F, -2.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(146, 87).addBox(4.5F, 1.6F, -0.5F, 1F, 1F, 1F)
                        .texOffs(150, 87).addBox(1.5F, 4.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(154, 87).addBox(-2.4F, 4.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(158, 87).addBox(-5.4F, 1.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(162, 87).addBox(-5.5F, -2.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        markWheel.addOrReplaceChild("wheel_eye",
                CubeListBuilder.create()
                        .texOffs(54, 67).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markNetzach = head.addOrReplaceChild("mark_netzach",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition netzachLeft = markNetzach.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(232, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(166, 87).addBox(0.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(172, 87).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0F, -0.10472F, 0F, 0.5236F));
        PartDefinition netzachRight = markNetzach.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(240, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(176, 87).addBox(-2.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(182, 87).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0F, -0.10472F, 0F, -0.5236F));
        PartDefinition netzachBendLeft = netzachLeft.addOrReplaceChild("netzach_bend_left",
                CubeListBuilder.create()
                        .texOffs(248, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(186, 87).addBox(-2.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(60, 81).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.73304F));
        PartDefinition netzachBendRight = netzachRight.addOrReplaceChild("netzach_bend_right",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(192, 87).addBox(0.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(66, 81).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.73304F));
        netzachBendLeft.addOrReplaceChild("netzach_arch_left",
                CubeListBuilder.create()
                        .texOffs(8, 56).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(198, 87).addBox(0.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(72, 81).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, 1.117F));
        netzachBendRight.addOrReplaceChild("netzach_arch_right",
                CubeListBuilder.create()
                        .texOffs(12, 56).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(204, 87).addBox(-2.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(78, 81).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, -1.117F));
        netzachLeft.addOrReplaceChild("netzach_shoot_left",
                CubeListBuilder.create()
                        .texOffs(64, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(84, 81).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0.6F, -2F, 0F, 0.34907F, 0F, 0.90757F));
        netzachRight.addOrReplaceChild("netzach_shoot_right",
                CubeListBuilder.create()
                        .texOffs(68, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(90, 81).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.6F, -2F, 0F, 0.34907F, 0F, -0.90757F));
        netzachBendRight.addOrReplaceChild("netzach_blossom",
                CubeListBuilder.create()
                        .texOffs(72, 67).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(16, 56).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(96, 81).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(210, 87).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(214, 87).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(218, 87).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(222, 87).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, -3.6F, -0.6F, 0.66323F, 0F, -0.069813F));
        PartDefinition markHod = trunk.addOrReplaceChild("mark_hod",
                CubeListBuilder.create()
                        .texOffs(98, 16).addBox(3.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(118, 16).addBox(-4.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(226, 87).addBox(-4.4F, -0.8F, -9.4F, 9F, 1F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(0, 89).addBox(-4.4F, -0.8F, 1.2F, 9F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offset(0F, 0F, 0F));
        markHod.addOrReplaceChild("hod_tag_1",
                CubeListBuilder.create()
                        .texOffs(84, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(246, 87).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(250, 87).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.7F, -5F, -5F, -0.13963F, 1.5708F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_2",
                CubeListBuilder.create()
                        .texOffs(94, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(20, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(24, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -6.6F, -0.24435F, 1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_3",
                CubeListBuilder.create()
                        .texOffs(104, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(28, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(32, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -1.8F, -0.24435F, 1.5708F, -0.10472F));
        markHod.addOrReplaceChild("hod_tag_4",
                CubeListBuilder.create()
                        .texOffs(114, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(36, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(40, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.7F, -5F, -4.6F, -0.13963F, -1.5708F, 0.087266F));
        markHod.addOrReplaceChild("hod_tag_5",
                CubeListBuilder.create()
                        .texOffs(124, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(44, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(48, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -6.4F, -0.24435F, -1.5708F, -0.12217F));
        markHod.addOrReplaceChild("hod_tag_6",
                CubeListBuilder.create()
                        .texOffs(134, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(52, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(56, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -1.6F, -0.24435F, -1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_7",
                CubeListBuilder.create()
                        .texOffs(144, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(60, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(64, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-2F, -0.6F, 2F, -0.24435F, 3.1416F, 0.12217F));
        markHod.addOrReplaceChild("hod_tag_8",
                CubeListBuilder.create()
                        .texOffs(154, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(68, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(72, 89).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0.4F, -0.8F, -9.4F, -0.17453F, 0F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_9",
                CubeListBuilder.create()
                        .texOffs(36, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(76, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(220, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.2F, -4.8F, -8.4F, -0.90757F, 0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_10",
                CubeListBuilder.create()
                        .texOffs(46, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(80, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(224, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.2F, -4.8F, -8.2F, -0.90757F, -0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_11",
                CubeListBuilder.create()
                        .texOffs(56, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(84, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(228, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(3.4F, -4.8F, 1.4F, -0.97738F, 2.4086F, 0F));
        markHod.addOrReplaceChild("hod_tag_12",
                CubeListBuilder.create()
                        .texOffs(66, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(88, 89).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(232, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-3.4F, -4.8F, 1.4F, -0.87266F, -2.4086F, 0F));
        eyeRight.addOrReplaceChild("mark_yesod",
                CubeListBuilder.create()
                        .texOffs(228, 35).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F),
                PartPose.offset(-0.5F, 0F, -1.3F));
        PartDefinition markDrowned = trunk.addOrReplaceChild("mark_drowned",
                CubeListBuilder.create()
                        .texOffs(104, 81).addBox(-4.6F, -6.9F, -1F, 9F, 1F, 2F)
                        .texOffs(126, 81).addBox(-4.4F, -6.8F, 2.6F, 9F, 1F, 2F)
                        .texOffs(242, 35).addBox(-1F, -7.7F, -2F, 1F, 1F, 6F)
                        .texOffs(164, 67).addBox(1.4F, -7.7F, -1F, 1F, 1F, 4F)
                        .texOffs(192, 0).addBox(4.5F, -6.6F, -1.4F, 1F, 10F, 2F)
                        .texOffs(0, 43).addBox(4.2F, -3F, 4.6F, 1F, 5F, 2F)
                        .texOffs(250, 16).addBox(4.6F, -6.4F, 2.8F, 1F, 7F, 2F)
                        .texOffs(138, 16).addBox(-5.5F, -6.6F, -1F, 1F, 8F, 2F)
                        .texOffs(48, 26).addBox(-5.2F, -4F, 4.6F, 1F, 7F, 2F)
                        .texOffs(198, 0).addBox(-5.6F, -6.4F, 2.8F, 1F, 10F, 2F)
                        .texOffs(238, 26).addBox(3.7F, -4F, -4.6F, 1F, 6F, 2F)
                        .texOffs(6, 43).addBox(-4.7F, -4F, -4.6F, 1F, 5F, 2F),
                PartPose.offset(0F, 0F, -4F));
        markDrowned.addOrReplaceChild("drowned_drip",
                CubeListBuilder.create()
                        .texOffs(236, 72).addBox(2.8F, 2.4F, -2.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(148, 81).addBox(-3.4F, 2.4F, 1.2F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(240, 72).addBox(0.4F, 2.4F, 3.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(152, 81).addBox(-1.6F, 2.4F, -3.4F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(156, 81).addBox(1.6F, 2.4F, 0.6F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(244, 72).addBox(-3F, 2.4F, -1.6F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(160, 81).addBox(3F, 2.4F, 2.6F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, 0F, 0F));
        markDrowned.addOrReplaceChild("drowned_bone",
                CubeListBuilder.create()
                        .texOffs(12, 43).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F)
                        .texOffs(248, 72).addBox(-0.5F, -1.5F, 0.4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(174, 67).addBox(-0.5F, -2F, 2.2F, 1F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(252, 72).addBox(-0.5F, -1.5F, 4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(164, 81).addBox(-0.5F, -1.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(170, 81).addBox(-0.5F, 0.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(0, 77).addBox(-1F, -1.2F, -2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-0.6F, -7.2F, 2.4F, 0.48869F, 0.41888F, 0F));
        markDrowned.addOrReplaceChild("drowned_star",
                CubeListBuilder.create()
                        .texOffs(92, 89).addBox(-2.5F, 0F, -0.5F, 5F, 1F, 1F)
                        .texOffs(76, 56).addBox(-0.5F, 0F, -2.5F, 1F, 1F, 5F)
                        .texOffs(176, 81).addBox(-1F, -0.4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(3.4F, -7.2F, -0.6F, -0.24435F, 0.34907F, 0.45379F));
        trunk.addOrReplaceChild("mark_frozen",
                CubeListBuilder.create()
                        .texOffs(184, 81).addBox(-3.2F, 1.8F, -5F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(8, 77).addBox(-2.4F, 1.8F, -2.6F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(12, 77).addBox(2.4F, 1.8F, -4F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(188, 81).addBox(1.9F, 1.8F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(192, 81).addBox(-1.6F, 1.8F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(196, 81).addBox(-2F, -6.6F, -0.4F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("mark_frozen_beard",
                CubeListBuilder.create()
                        .texOffs(16, 77).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F)
                        .texOffs(26, 77).addBox(-1.6F, 1.8F, -0.8F, 1F, 3F, 1F)
                        .texOffs(88, 56).addBox(-0.4F, 1.8F, -0.9F, 1F, 5F, 1F)
                        .texOffs(208, 81).addBox(0.8F, 1.8F, -0.6F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, -1F));
        legFrontLeft.addOrReplaceChild("mark_binah_front_left",
                CubeListBuilder.create()
                        .texOffs(30, 77).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(42, 77).addBox(0.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(212, 81).addBox(1F, 1.6F, 0.4F, 1F, 2F, 1F)
                        .texOffs(104, 89).addBox(-1.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(46, 77).addBox(0.2F, -0.4F, -1.6F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontLeft.addOrReplaceChild("mark_mauled_front_left",
                CubeListBuilder.create()
                        .texOffs(26, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(54, 77).addBox(0.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(216, 81).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 81).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(224, 81).addBox(1.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(228, 81).addBox(1.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_binah_front_right",
                CubeListBuilder.create()
                        .texOffs(62, 77).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(232, 81).addBox(-1.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(74, 77).addBox(-2F, 1.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(236, 81).addBox(0.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(78, 77).addBox(-2.2F, -0.4F, 0.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_mauled_front_right",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(86, 77).addBox(-2.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(240, 81).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(244, 81).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(248, 81).addBox(-2.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(252, 81).addBox(-2.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_binah_back_left",
                CubeListBuilder.create()
                        .texOffs(94, 77).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(0, 84).addBox(0.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(106, 77).addBox(1F, 1.6F, 0.8F, 1F, 3F, 1F)
                        .texOffs(4, 84).addBox(-1.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(110, 77).addBox(0.2F, -0.4F, -0.4F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_mauled_back_left",
                CubeListBuilder.create()
                        .texOffs(16, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(118, 77).addBox(0.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(8, 84).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(12, 84).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(16, 84).addBox(1.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(20, 84).addBox(1.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_binah_back_right",
                CubeListBuilder.create()
                        .texOffs(126, 77).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(138, 77).addBox(-1.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(24, 84).addBox(-2F, 1.6F, -0.2F, 1F, 2F, 1F)
                        .texOffs(108, 89).addBox(0.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(142, 77).addBox(-2.2F, -0.4F, -1.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_mauled_back_right",
                CubeListBuilder.create()
                        .texOffs(42, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(150, 77).addBox(-2.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(28, 84).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(32, 84).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(36, 84).addBox(-2.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(40, 84).addBox(-2.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_chesed",
                CubeListBuilder.create()
                        .texOffs(158, 77).addBox(-2.6F, -6.8F, -0.4F, 4F, 2F, 2F)
                        .texOffs(170, 77).addBox(1.4F, -5.4F, -8F, 3F, 2F, 2F)
                        .texOffs(178, 67).addBox(-4.8F, -2F, -8.4F, 2F, 3F, 2F)
                        .texOffs(186, 67).addBox(3.4F, -0.6F, -0.8F, 2F, 3F, 2F)
                        .texOffs(92, 56).addBox(-4.8F, 0F, -3.4F, 1F, 3F, 3F)
                        .texOffs(44, 84).addBox(-1.2F, -8.4F, 0.2F, 1F, 2F, 1F)
                        .texOffs(48, 84).addBox(-1.7F, -9.2F, -0.3F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud = root.addOrReplaceChild("cloud",
                CubeListBuilder.create()
                        .texOffs(58, 43).addBox(-4F, -2F, -2.5F, 8F, 2F, 5F)
                        .texOffs(100, 56).addBox(-2.5F, -3.5F, -2F, 5F, 2F, 4F)
                        .texOffs(180, 77).addBox(-5F, -1.4F, -1.5F, 10F, 1F, 3F)
                        .texOffs(56, 84).addBox(0.4F, -4.2F, -0.8F, 2F, 1F, 2F),
                PartPose.offset(0F, 3.5F, 3F));
        cloud.addOrReplaceChild("cloud_rain",
                CubeListBuilder.create()
                        .texOffs(84, 43).addBox(-3.6F, 0F, -1.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(88, 43).addBox(-1.4F, 0F, 0.8F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(92, 43).addBox(0.6F, 0F, -1.4F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(96, 43).addBox(2.6F, 0F, 0.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0.4F, 0F));
        PartDefinition markChokmah = head.addOrReplaceChild("mark_chokmah",
                CubeListBuilder.create()
                        .texOffs(118, 56).addBox(-2F, -2.5F, -0.7F, 4F, 5F, 1F),
                PartPose.offset(0F, -5F, -5.4F));
        markChokmah.addOrReplaceChild("chokmah_speck",
                CubeListBuilder.create()
                        .texOffs(206, 77).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(112, 89).addBox(-0.5F, -0.5F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -0.95F));
        PartDefinition ladenHorns = head.addOrReplaceChild("laden_horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        ladenHorns.addOrReplaceChild("laden_horn_1",
                CubeListBuilder.create()
                        .texOffs(100, 43).addBox(-1F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(64, 84).addBox(-0.5F, -6.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 0.4F, -0.9F));
        ladenHorns.addOrReplaceChild("laden_horn_2",
                CubeListBuilder.create()
                        .texOffs(128, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(68, 84).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.9F, 0.4F, -0.6F, -0.069813F, 0F, 0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_3",
                CubeListBuilder.create()
                        .texOffs(136, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(72, 84).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.9F, 0.4F, -0.6F, -0.069813F, 0F, -0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_4",
                CubeListBuilder.create()
                        .texOffs(194, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(76, 84).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(3.2F, 0.4F, 0.9F, -0.20944F, 0F, 0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_5",
                CubeListBuilder.create()
                        .texOffs(202, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(80, 84).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-3.2F, 0.4F, 0.9F, -0.20944F, 0F, -0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_6",
                CubeListBuilder.create()
                        .texOffs(210, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(84, 84).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.4F, 2.6F, -0.62832F, 0F, 0.34907F));
        ladenHorns.addOrReplaceChild("laden_horn_7",
                CubeListBuilder.create()
                        .texOffs(218, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(88, 84).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.4F, 2.6F, -0.62832F, 0F, -0.34907F));
        PartDefinition ladenEyes = head.addOrReplaceChild("laden_eyes",
                CubeListBuilder.create()
                        .texOffs(92, 84).addBox(-3F, 0F, -7.3F, 6F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        ladenEyes.addOrReplaceChild("laden_eye_1",
                CubeListBuilder.create()
                        .texOffs(108, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(106, 84).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, -5.3F, -5.2F));
        ladenEyes.addOrReplaceChild("laden_eye_2",
                CubeListBuilder.create()
                        .texOffs(122, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(112, 84).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(2.9F, -4.9F, -4.7F, 0F, -0.10472F, 0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_3",
                CubeListBuilder.create()
                        .texOffs(136, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(118, 84).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-2.9F, -4.9F, -4.7F, 0F, 0.10472F, -0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_4",
                CubeListBuilder.create()
                        .texOffs(150, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(124, 84).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(3.2F, 1.1F, -4.6F, 0F, -0.13963F, -0.13963F));
        ladenEyes.addOrReplaceChild("laden_eye_5",
                CubeListBuilder.create()
                        .texOffs(164, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(130, 84).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-3.2F, 1.1F, -4.6F, 0F, 0.13963F, 0.13963F));
        PartDefinition hornsOld = head.addOrReplaceChild("horns_old",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.2F));
        PartDefinition oldHornLeft = hornsOld.addOrReplaceChild("old_horn_left",
                CubeListBuilder.create()
                        .texOffs(178, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.6F, 0F, -0.48869F, 0F, 0.24435F));
        PartDefinition oldHorn1Left = oldHornLeft.addOrReplaceChild("old_horn_1_left",
                CubeListBuilder.create()
                        .texOffs(190, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.087266F));
        PartDefinition oldHorn2Left = oldHorn1Left.addOrReplaceChild("old_horn_2_left",
                CubeListBuilder.create()
                        .texOffs(144, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        PartDefinition oldHorn3Left = oldHorn2Left.addOrReplaceChild("old_horn_3_left",
                CubeListBuilder.create()
                        .texOffs(152, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        oldHorn3Left.addOrReplaceChild("old_horn_4_left",
                CubeListBuilder.create()
                        .texOffs(226, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.27925F, 0F, 0.087266F));
        PartDefinition oldHornRight = hornsOld.addOrReplaceChild("old_horn_right",
                CubeListBuilder.create()
                        .texOffs(202, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.6F, 0F, -0.48869F, 0F, -0.24435F));
        PartDefinition oldHorn1Right = oldHornRight.addOrReplaceChild("old_horn_1_right",
                CubeListBuilder.create()
                        .texOffs(214, 43).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.087266F));
        PartDefinition oldHorn2Right = oldHorn1Right.addOrReplaceChild("old_horn_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        oldHorn2Right.addOrReplaceChild("old_horn_3_right",
                CubeListBuilder.create()
                        .texOffs(168, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        PartDefinition bell = trunk.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(214, 77).addBox(-3.5F, -0.5F, -0.6F, 7F, 1F, 3F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -2.4F, -8.6F));
        bell.addOrReplaceChild("bell_swings",
                CubeListBuilder.create()
                        .texOffs(116, 89).addBox(-0.5F, 0F, -0.4F, 1F, 1F, 1F)
                        .texOffs(230, 67).addBox(-1.5F, 0.8F, -1.4F, 3F, 2F, 3F)
                        .texOffs(0, 72).addBox(-2F, 2.6F, -1.9F, 4F, 1F, 4F)
                        .texOffs(120, 89).addBox(-0.5F, 3.4F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.4F, -0.5F));
        jaw.addOrReplaceChild("beard_old",
                CubeListBuilder.create()
                        .texOffs(176, 56).addBox(-1.5F, 0F, -1F, 3F, 4F, 2F)
                        .texOffs(242, 67).addBox(-1F, 3F, -0.6F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.8F, -1.2F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("brows_old",
                CubeListBuilder.create()
                        .texOffs(136, 84).addBox(1F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(234, 77).addBox(3.6F, -0.1F, -0.6F, 1F, 2F, 2F)
                        .texOffs(148, 84).addBox(-4.6F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(240, 77).addBox(-4.6F, -0.1F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -4F, -5.4F));
        PartDefinition hornsProngs = head.addOrReplaceChild("horns_prongs",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornProngs1Left = hornsProngs.addOrReplaceChild("horn_prongs_1_left",
                CubeListBuilder.create()
                        .texOffs(186, 56).addBox(-1.5F, -2.7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.4F, 0F, 0.53158F, -0.084753F, 0.30903F));
        PartDefinition hornProngs1Right = hornsProngs.addOrReplaceChild("horn_prongs_1_right",
                CubeListBuilder.create()
                        .texOffs(186, 56).addBox(-1.5F, -2.7F, -1.5F, 3F, 3F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.4F, 0F, 0.53158F, 0.084753F, -0.30903F));
        hornProngs1Left.addOrReplaceChild("horn_prongs_end_1_left",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -2.96985F, 0F));
        hornProngs1Right.addOrReplaceChild("horn_prongs_end_1_right",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -2.96985F, 0F));
        PartDefinition hornProngs2Left = hornProngs1Left.addOrReplaceChild("horn_prongs_2_left",
                CubeListBuilder.create()
                        .texOffs(16, 72).addBox(-1.5F, -1.7F, -1.5F, 3F, 2F, 3F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.96985F, 0F, 0.026586F, -0.00021205F, 0.01595F));
        PartDefinition hornProngs2Right = hornProngs1Right.addOrReplaceChild("horn_prongs_2_right",
                CubeListBuilder.create()
                        .texOffs(16, 72).addBox(-1.5F, -1.7F, -1.5F, 3F, 2F, 3F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.96985F, 0F, 0.026586F, 0.00021205F, -0.01595F));
        hornProngs2Left.addOrReplaceChild("horn_prongs_end_2_left",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        hornProngs2Right.addOrReplaceChild("horn_prongs_end_2_right",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        PartDefinition hornProngs3Left = hornProngs2Left.addOrReplaceChild("horn_prongs_3_left",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -1.9F, 0F, -1.5959e-16F, -4.1633e-17F, -3.747e-16F));
        PartDefinition hornProngs3Right = hornProngs2Right.addOrReplaceChild("horn_prongs_3_right",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -1.9F, 0F, -1.5959e-16F, 4.1633e-17F, 3.747e-16F));
        hornProngs3Left.addOrReplaceChild("horn_prongs_end_3_left",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        hornProngs3Right.addOrReplaceChild("horn_prongs_end_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        PartDefinition hornProngs4Left = hornProngs3Left.addOrReplaceChild("horn_prongs_4_left",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -1.9F, 0F, -1.3531e-16F, -5.5511e-17F, 3.5388e-16F));
        PartDefinition hornProngs4Right = hornProngs3Right.addOrReplaceChild("horn_prongs_4_right",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -1.9F, 0F, -1.3531e-16F, 5.5511e-17F, -3.5388e-16F));
        hornProngs4Left.addOrReplaceChild("horn_prongs_end_4_left",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        hornProngs4Right.addOrReplaceChild("horn_prongs_end_4_right",
                CubeListBuilder.create()
                        .texOffs(160, 84).addBox(-1F, -0.8F, -1F, 2F, 1F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -1.9F, 0F));
        PartDefinition hornsSpires = head.addOrReplaceChild("horns_spires",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornSpires1Left = hornsSpires.addOrReplaceChild("horn_spires_1_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(1.8F, 0.4F, 0F));
        PartDefinition hornSpires1Right = hornsSpires.addOrReplaceChild("horn_spires_1_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(-1.8F, 0.4F, 0F));
        hornSpires1Left.addOrReplaceChild("horn_spires_end_1_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.2F, 0F));
        hornSpires1Right.addOrReplaceChild("horn_spires_end_1_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.2F, 0F));
        PartDefinition hornSpires2Left = hornSpires1Left.addOrReplaceChild("horn_spires_2_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.2F, 0F));
        PartDefinition hornSpires2Right = hornSpires1Right.addOrReplaceChild("horn_spires_2_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -3.2F, 0F));
        hornSpires2Left.addOrReplaceChild("horn_spires_end_2_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3F, 0F));
        hornSpires2Right.addOrReplaceChild("horn_spires_end_2_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition hornSpires3Left = hornSpires2Left.addOrReplaceChild("horn_spires_3_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, -3F, 0F));
        PartDefinition hornSpires3Right = hornSpires2Right.addOrReplaceChild("horn_spires_3_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, -3F, 0F));
        hornSpires3Left.addOrReplaceChild("horn_spires_end_3_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        hornSpires3Right.addOrReplaceChild("horn_spires_end_3_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition hornSpires4Left = hornSpires3Left.addOrReplaceChild("horn_spires_4_left",
                CubeListBuilder.create()
                        .texOffs(226, 43).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -4F, 0F));
        PartDefinition hornSpires4Right = hornSpires3Right.addOrReplaceChild("horn_spires_4_right",
                CubeListBuilder.create()
                        .texOffs(226, 43).addBox(-1F, -4.7F, -1F, 2F, 5F, 2F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, -4F, 0F));
        hornSpires4Left.addOrReplaceChild("horn_spires_end_4_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -5F, 0F));
        hornSpires4Right.addOrReplaceChild("horn_spires_end_4_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition hornsSabres = head.addOrReplaceChild("horns_sabres",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornSabres1Left = hornsSabres.addOrReplaceChild("horn_sabres_1_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(1.6F, 0.4F, 0F, -0.44671F, 0.061472F, 0.26908F));
        PartDefinition hornSabres1Right = hornsSabres.addOrReplaceChild("horn_sabres_1_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-1.6F, 0.4F, 0F, -0.44671F, -0.061472F, -0.26908F));
        hornSabres1Left.addOrReplaceChild("horn_sabres_end_1_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.01496F, 0F));
        hornSabres1Right.addOrReplaceChild("horn_sabres_end_1_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.01496F, 0F));
        PartDefinition hornSabres2Left = hornSabres1Left.addOrReplaceChild("horn_sabres_2_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.01496F, 0F, -0.40584F, 0.032712F, 0.15867F));
        PartDefinition hornSabres2Right = hornSabres1Right.addOrReplaceChild("horn_sabres_2_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.01496F, 0F, -0.40584F, -0.032712F, -0.15867F));
        hornSabres2Left.addOrReplaceChild("horn_sabres_end_2_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.98998F, 0F));
        hornSabres2Right.addOrReplaceChild("horn_sabres_end_2_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.98998F, 0F));
        PartDefinition hornSabres3Left = hornSabres2Left.addOrReplaceChild("horn_sabres_3_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -2.98998F, 0F, -0.34649F, 0.024767F, 0.1413F));
        PartDefinition hornSabres3Right = hornSabres2Right.addOrReplaceChild("horn_sabres_3_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -2.98998F, 0F, -0.34649F, -0.024767F, -0.1413F));
        hornSabres3Left.addOrReplaceChild("horn_sabres_end_3_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.95221F, 0F));
        hornSabres3Right.addOrReplaceChild("horn_sabres_end_3_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.95221F, 0F));
        PartDefinition hornSabres4Left = hornSabres3Left.addOrReplaceChild("horn_sabres_4_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -3.95221F, 0F, -0.24304F, 0.022087F, 0.18038F));
        PartDefinition hornSabres4Right = hornSabres3Right.addOrReplaceChild("horn_sabres_4_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -3.95221F, 0F, -0.24304F, -0.022087F, -0.18038F));
        PartDefinition hornSabres4aLeft = hornSabres4Left.addOrReplaceChild("horn_sabres_4a_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.82489F, 0F, -0.22215F, 0.018502F, 0.16551F));
        PartDefinition hornSabres4aRight = hornSabres4Right.addOrReplaceChild("horn_sabres_4a_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.82489F, 0F, -0.22215F, -0.018502F, -0.16551F));
        hornSabres4aLeft.addOrReplaceChild("horn_sabres_end_4_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.95296F, 0F));
        hornSabres4aRight.addOrReplaceChild("horn_sabres_end_4_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.95296F, 0F));
        PartDefinition hornsCurls = head.addOrReplaceChild("horns_curls",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornCurls1Left = hornsCurls.addOrReplaceChild("horn_curls_1_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(1.6F, 0.4F, 0F, 0.061016F, -0.03426F, 1.023F));
        PartDefinition hornCurls1Right = hornsCurls.addOrReplaceChild("horn_curls_1_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-1.6F, 0.4F, 0F, 0.061016F, 0.03426F, -1.023F));
        hornCurls1Left.addOrReplaceChild("horn_curls_end_1_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.28177F, 0F));
        hornCurls1Right.addOrReplaceChild("horn_curls_end_1_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.28177F, 0F));
        PartDefinition hornCurls2Left = hornCurls1Left.addOrReplaceChild("horn_curls_2_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.28177F, 0F, 0.12392F, -0.071691F, 1.0482F));
        PartDefinition hornCurls2Right = hornCurls1Right.addOrReplaceChild("horn_curls_2_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.28177F, 0F, 0.12392F, 0.071691F, -1.0482F));
        hornCurls2Left.addOrReplaceChild("horn_curls_end_2_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.24962F, 0F));
        hornCurls2Right.addOrReplaceChild("horn_curls_end_2_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.24962F, 0F));
        PartDefinition hornCurls3Left = hornCurls2Left.addOrReplaceChild("horn_curls_3_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.24962F, 0F, -0.013998F, 0.0046661F, 0.64351F));
        PartDefinition hornCurls3Right = hornCurls2Right.addOrReplaceChild("horn_curls_3_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.24962F, 0F, -0.013998F, -0.0046661F, -0.64351F));
        PartDefinition hornCurls3aLeft = hornCurls3Left.addOrReplaceChild("horn_curls_3a_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.95466F, 0F, 0.59225F, -0.066744F, 0.21798F));
        PartDefinition hornCurls3aRight = hornCurls3Right.addOrReplaceChild("horn_curls_3a_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -2.95466F, 0F, 0.59225F, 0.066744F, -0.21798F));
        hornCurls3aLeft.addOrReplaceChild("horn_curls_end_3_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.55734F, 0F));
        hornCurls3aRight.addOrReplaceChild("horn_curls_end_3_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.55734F, 0F));
        PartDefinition hornCurls4Left = hornCurls3aLeft.addOrReplaceChild("horn_curls_4_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.55734F, 0F, 0.78696F, 0.10106F, -0.24245F));
        PartDefinition hornCurls4Right = hornCurls3aRight.addOrReplaceChild("horn_curls_4_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.55734F, 0F, 0.78696F, -0.10106F, 0.24245F));
        PartDefinition hornCurls4aLeft = hornCurls4Left.addOrReplaceChild("horn_curls_4a_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.55147F, 0F, 0.81728F, 0.1028F, -0.23651F));
        PartDefinition hornCurls4aRight = hornCurls4Right.addOrReplaceChild("horn_curls_4a_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.55147F, 0F, 0.81728F, -0.1028F, 0.23651F));
        PartDefinition hornCurls4bLeft = hornCurls4aLeft.addOrReplaceChild("horn_curls_4b_left",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.42074F, 0F, 0.78757F, 0.11357F, -0.27196F));
        PartDefinition hornCurls4bRight = hornCurls4aRight.addOrReplaceChild("horn_curls_4b_right",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.42074F, 0F, 0.78757F, -0.11357F, 0.27196F));
        hornCurls4bLeft.addOrReplaceChild("horn_curls_end_4_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.0025F, 0F));
        hornCurls4bRight.addOrReplaceChild("horn_curls_end_4_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.0025F, 0F));
        PartDefinition hornsCorkscrews = head.addOrReplaceChild("horns_corkscrews",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornCorkscrews1Left = hornsCorkscrews.addOrReplaceChild("horn_corkscrews_1_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(1.6F, 0.3F, 0F, -0.065373F, 0.053408F, 1.3699F));
        PartDefinition hornCorkscrews1Right = hornsCorkscrews.addOrReplaceChild("horn_corkscrews_1_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-1.6F, 0.3F, 0F, -0.065373F, -0.053408F, -1.3699F));
        hornCorkscrews1Left.addOrReplaceChild("horn_corkscrews_end_1_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.06594F, 0F));
        hornCorkscrews1Right.addOrReplaceChild("horn_corkscrews_end_1_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.06594F, 0F));
        PartDefinition hornCorkscrews2Left = hornCorkscrews1Left.addOrReplaceChild("horn_corkscrews_2_left",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.06594F, 0F, -0.15902F, -0.094545F, -1.0716F));
        PartDefinition hornCorkscrews2Right = hornCorkscrews1Right.addOrReplaceChild("horn_corkscrews_2_right",
                CubeListBuilder.create()
                        .texOffs(248, 67).addBox(-1F, -2.7F, -1F, 2F, 3F, 2F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(0F, -3.06594F, 0F, -0.15902F, 0.094545F, 1.0716F));
        hornCorkscrews2Left.addOrReplaceChild("horn_corkscrews_end_2_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.995F, 0F));
        hornCorkscrews2Right.addOrReplaceChild("horn_corkscrews_end_2_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -2.995F, 0F));
        PartDefinition hornCorkscrews3Left = hornCorkscrews2Left.addOrReplaceChild("horn_corkscrews_3_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -2.995F, 0F, 0.42968F, -0.28045F, 1.1483F));
        PartDefinition hornCorkscrews3Right = hornCorkscrews2Right.addOrReplaceChild("horn_corkscrews_3_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -2.995F, 0F, 0.42968F, 0.28045F, -1.1483F));
        PartDefinition hornCorkscrews3aLeft = hornCorkscrews3Left.addOrReplaceChild("horn_corkscrews_3a_left",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -3.28177F, 0F, 0.16612F, 0.10642F, -1.1383F));
        PartDefinition hornCorkscrews3aRight = hornCorkscrews3Right.addOrReplaceChild("horn_corkscrews_3a_right",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -3.28177F, 0F, 0.16612F, -0.10642F, 1.1383F));
        hornCorkscrews3aLeft.addOrReplaceChild("horn_corkscrews_end_3_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.44914F, 0F));
        hornCorkscrews3aRight.addOrReplaceChild("horn_corkscrews_end_3_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -1.44914F, 0F));
        PartDefinition hornCorkscrews4Left = hornCorkscrews3aLeft.addOrReplaceChild("horn_corkscrews_4_left",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.44914F, 0F, -0.16179F, -0.010256F, -0.12634F));
        PartDefinition hornCorkscrews4Right = hornCorkscrews3aRight.addOrReplaceChild("horn_corkscrews_4_right",
                CubeListBuilder.create()
                        .texOffs(246, 77).addBox(-1F, -1.7F, -1F, 2F, 2F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.44914F, 0F, -0.16179F, 0.010256F, 0.12634F));
        PartDefinition hornCorkscrews4aLeft = hornCorkscrews4Left.addOrReplaceChild("horn_corkscrews_4a_left",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.86815F, 0F, -0.57779F, 0.33368F, 1.031F));
        PartDefinition hornCorkscrews4aRight = hornCorkscrews4Right.addOrReplaceChild("horn_corkscrews_4a_right",
                CubeListBuilder.create()
                        .texOffs(198, 56).addBox(-1F, -3.7F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -1.86815F, 0F, -0.57779F, -0.33368F, -1.031F));
        hornCorkscrews4aLeft.addOrReplaceChild("horn_corkscrews_end_4_left",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.70945F, 0F));
        hornCorkscrews4aRight.addOrReplaceChild("horn_corkscrews_end_4_right",
                CubeListBuilder.create()
                        .texOffs(168, 84).addBox(-0.5F, -1.2F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.15F)),
                PartPose.offset(0F, -3.70945F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
