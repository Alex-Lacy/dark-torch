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
                        .texOffs(226, 43).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(32, 35).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(48, 35).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(178, 56).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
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
                        .texOffs(186, 56).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(234, 67).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(196, 56).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(12, 72).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(22, 72).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(32, 72).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(42, 72).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(52, 72).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(238, 43).addBox(-1.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-2.5F, -2F, -1.4F, 4F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(12, 50).addBox(-2.3F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.1F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(24, 50).addBox(-1.7F, -2F, -1.4F, 4F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.1F, -1.9F, -2.8F));
        head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create()
                        .texOffs(62, 72).addBox(0.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(70, 72).addBox(-2.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(100, 83).addBox(1.2F, -2.9F, -0.2F, 1F, 1F, 1F)
                        .texOffs(104, 83).addBox(-2.2F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(210, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(218, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(226, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(234, 56).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(252, 67).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(78, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(36, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(44, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(250, 43).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(196, 76).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(52, 50).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(200, 76).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(242, 56).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(204, 76).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(246, 56).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(208, 76).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        PartDefinition markShot = head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(108, 83).addBox(-7F, -0.5F, -0.5F, 14F, 1F, 1F, new CubeDeformation(0.3F))
                        .texOffs(56, 50).addBox(-10F, -2.5F, -0.5F, 6F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(70, 50).addBox(-10F, -0.5F, -2.5F, 6F, 1F, 5F, new CubeDeformation(-0.1F))
                        .texOffs(0, 62).addBox(7F, -1.5F, -1F, 2F, 3F, 2F)
                        .texOffs(138, 83).addBox(9F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.6F, -8F, -2.6F, 0F, -0.41888F, 0.22689F));
        markShot.addOrReplaceChild("shot_stub",
                CubeListBuilder.create()
                        .texOffs(252, 26).addBox(-0.5F, -5F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0.3F))
                        .texOffs(8, 62).addBox(-2.5F, -7.6F, -0.5F, 5F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(170, 16).addBox(-0.5F, -7.6F, -2.5F, 1F, 4F, 5F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(3F, 0.6F, 0.4F, -0.27925F, 0.34907F, 0.27925F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(212, 76).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(142, 83).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(82, 72).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        thread.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(86, 72).addBox(-1F, -0.4F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.9F, 0.9F, 0.2F));
        PartDefinition threadLow = threadEnd.addOrReplaceChild("thread_low",
                CubeListBuilder.create(),
                PartPose.offset(0F, 5.6F, 0F));
        threadEnd.addOrReplaceChild("bead_1",
                CubeListBuilder.create()
                        .texOffs(148, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 2.4F, 0F));
        threadEnd.addOrReplaceChild("bead_2",
                CubeListBuilder.create()
                        .texOffs(152, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.65F, 0F));
        threadEnd.addOrReplaceChild("bead_3",
                CubeListBuilder.create()
                        .texOffs(156, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 4.9F, 0F));
        threadLow.addOrReplaceChild("bead_4",
                CubeListBuilder.create()
                        .texOffs(160, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.55F, 0F));
        threadLow.addOrReplaceChild("bead_5",
                CubeListBuilder.create()
                        .texOffs(164, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
                PartPose.offset(0F, 1.8F, 0F));
        threadLow.addOrReplaceChild("bead_6",
                CubeListBuilder.create()
                        .texOffs(168, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 3.05F, 0F));
        threadLow.addOrReplaceChild("bead_7",
                CubeListBuilder.create()
                        .texOffs(172, 83).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.28F)),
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
                        .texOffs(20, 62).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(96, 35).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(110, 26).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        trunk.addOrReplaceChild("bristles",
                CubeListBuilder.create()
                        .texOffs(220, 76).addBox(-2.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-0.5F, -2.6F, -3.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(1.8F, -2.6F, -3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-2.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-0.5F, -2.6F, 2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(1.8F, -2.6F, 2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-1.6F, -2.6F, 3F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(0.7F, -2.6F, -3.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-2.6F, 0.6F, -2.8F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(1.6F, 0.6F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-2.4F, 0.6F, 0.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(1.8F, 0.6F, 2.2F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-0.6F, 0.6F, -2.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(220, 76).addBox(-0.2F, 0.6F, 1.6F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(-3.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, -1.6F, -3.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, 0.2F, -2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, 1.2F, -0.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, 0.6F, 1.2F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, -1.4F, 2.4F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(176, 83).addBox(1.3F, 1F, 2.6F, 2F, 1F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-2.4F, -1.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-0.6F, -0.4F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(1.4F, -1.6F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-1.6F, 1F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(0.8F, 1.2F, -4.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-2.4F, -1.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-0.6F, -0.4F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(1.4F, -1.6F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(-1.6F, 1F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F))
                        .texOffs(224, 76).addBox(0.8F, 1.2F, 2.1F, 1F, 1F, 2F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, -1.6F, -3.5F));
        PartDefinition markFellFrontLeft = legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(38, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontLeft.addOrReplaceChild("fell_wing_front_left",
                CubeListBuilder.create()
                        .texOffs(50, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(92, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(58, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellFrontRight = legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(68, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontRight.addOrReplaceChild("fell_wing_front_right",
                CubeListBuilder.create()
                        .texOffs(80, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(102, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(88, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markFellBackLeft = legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(98, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackLeft.addOrReplaceChild("fell_wing_back_left",
                CubeListBuilder.create()
                        .texOffs(110, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(112, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(118, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellBackRight = legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(128, 62).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackRight.addOrReplaceChild("fell_wing_back_right",
                CubeListBuilder.create()
                        .texOffs(140, 62).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(122, 50).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(148, 62).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markWebbed = trunk.addOrReplaceChild("mark_webbed",
                CubeListBuilder.create()
                        .texOffs(182, 83).addBox(-3F, 3.4F, -6.9F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
                        .texOffs(196, 83).addBox(-3F, 5F, 0.6F, 6F, 1F, 1F, new CubeDeformation(-0.24F))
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
                        .texOffs(230, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 3.6F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_1",
                CubeListBuilder.create()
                        .texOffs(94, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 6.4F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_0_2",
                CubeListBuilder.create()
                        .texOffs(158, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 9.2F, 1.8859F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_1",
                CubeListBuilder.create()
                        .texOffs(58, 16).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 9F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.45379F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_0",
                CubeListBuilder.create()
                        .texOffs(236, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.57814F, 3.23566F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_1",
                CubeListBuilder.create()
                        .texOffs(102, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.80558F, 5.75228F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_1_2",
                CubeListBuilder.create()
                        .texOffs(168, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -4.03301F, 8.26891F, 2.3396F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_2",
                CubeListBuilder.create()
                        .texOffs(232, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 10F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.90757F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_0",
                CubeListBuilder.create()
                        .texOffs(242, 76).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 2F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.83684F, 2.21638F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_1",
                CubeListBuilder.create()
                        .texOffs(110, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -5.04327F, 3.94023F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_across_2_2",
                CubeListBuilder.create()
                        .texOffs(178, 62).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -7.2497F, 5.66409F, 2.7934F, 0F, 0F));
        webBehind.addOrReplaceChild("web_behind_out_3",
                CubeListBuilder.create()
                        .texOffs(168, 0).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 11F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.3614F, 0F, 0F));
        webBehind.addOrReplaceChild("web_spider",
                CubeListBuilder.create()
                        .texOffs(250, 56).addBox(-0.5F, -1F, -0.5F, 1F, 4F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(118, 72).addBox(-1F, 2.4F, -1F, 2F, 2F, 2F)
                        .texOffs(210, 83).addBox(-2F, 2.9F, -0.5F, 4F, 1F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(188, 62).addBox(-0.5F, 2.9F, -2F, 1F, 1F, 4F, new CubeDeformation(-0.1F)),
                PartPose.offset(0F, 0.6F, 10F));
        legFrontLeft.addOrReplaceChild("mark_webbed_front_left",
                CubeListBuilder.create()
                        .texOffs(198, 62).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markWebbedFrontRight = legFrontRight.addOrReplaceChild("mark_webbed_front_right",
                CubeListBuilder.create()
                        .texOffs(210, 62).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_webbed_back_left",
                CubeListBuilder.create()
                        .texOffs(222, 62).addBox(-1.5F, 1F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_webbed_back_right",
                CubeListBuilder.create()
                        .texOffs(234, 62).addBox(-1.5F, 2F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0.12F)),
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
                        .texOffs(220, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 2.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_0_1",
                CubeListBuilder.create()
                        .texOffs(126, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, 0F, 4.6F, 1.9342F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_1",
                CubeListBuilder.create()
                        .texOffs(246, 62).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 4F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.59341F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_0",
                CubeListBuilder.create()
                        .texOffs(224, 83).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -1.4539F, 2.1555F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_across_1_1",
                CubeListBuilder.create()
                        .texOffs(134, 72).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(-0.26F)),
                PartPose.offsetAndRotation(0F, -2.57229F, 3.81357F, 2.5276F, 0F, 0F));
        webBefore.addOrReplaceChild("web_before_out_2",
                CubeListBuilder.create()
                        .texOffs(132, 50).addBox(-0.5F, -0.5F, -0.3F, 1F, 1F, 5F, new CubeDeformation(-0.22F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 1.1868F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(138, 35).addBox(-1.55F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(248, 76).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(228, 83).addBox(2.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(232, 83).addBox(3.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(236, 83).addBox(2.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(242, 83).addBox(2.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(246, 83).addBox(3.2F, 2.6F, -1.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dizzy_left",
                CubeListBuilder.create()
                        .texOffs(144, 50).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0.6F, -0.1F, -2.1F));
        eyeLeft.addOrReplaceChild("mark_hungry_left",
                CubeListBuilder.create()
                        .texOffs(158, 26).addBox(-1.6F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(152, 35).addBox(-2.45F, -2.2F, -2F, 4F, 4F, 3F)
                        .texOffs(252, 76).addBox(-0.5F, -4.1F, -1.5F, 1F, 2F, 1F)
                        .texOffs(250, 83).addBox(-3.3F, -3.1F, -1.5F, 1F, 1F, 1F)
                        .texOffs(0, 86).addBox(-4.2F, -4F, -1.5F, 1F, 1F, 1F)
                        .texOffs(4, 86).addBox(-4.3F, -0.7F, -1.5F, 2F, 1F, 1F)
                        .texOffs(10, 86).addBox(-3.3F, 1.7F, -1.5F, 1F, 1F, 1F)
                        .texOffs(14, 86).addBox(-4.2F, 2.6F, -1.5F, 1F, 1F, 1F),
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
                        .texOffs(156, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown4Right = thrown3Right.addOrReplaceChild("thrown_4_right",
                CubeListBuilder.create()
                        .texOffs(164, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, -0.087266F));
        PartDefinition thrown5Left = thrown4Left.addOrReplaceChild("thrown_5_left",
                CubeListBuilder.create()
                        .texOffs(172, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown5Right = thrown4Right.addOrReplaceChild("thrown_5_right",
                CubeListBuilder.create()
                        .texOffs(180, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, -0.087266F));
        thrown5Left.addOrReplaceChild("thrown_6_left",
                CubeListBuilder.create()
                        .texOffs(142, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, 0.087266F));
        thrown5Right.addOrReplaceChild("thrown_6_right",
                CubeListBuilder.create()
                        .texOffs(146, 72).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, -0.087266F));
        PartDefinition markPricked = head.addOrReplaceChild("mark_pricked",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        markPricked.addOrReplaceChild("pricked_left",
                CubeListBuilder.create()
                        .texOffs(180, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(0, 67).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(18, 86).addBox(1.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(150, 72).addBox(2.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(24, 86).addBox(-2.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(28, 86).addBox(-0.4F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(32, 86).addBox(-0.6F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(36, 86).addBox(1.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.10472F, 0F, 0.27925F));
        PartDefinition prickedRight = markPricked.addOrReplaceChild("pricked_right",
                CubeListBuilder.create()
                        .texOffs(192, 35).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(8, 67).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(40, 86).addBox(-3.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(154, 72).addBox(-3.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(46, 86).addBox(1.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(50, 86).addBox(-0.6F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(54, 86).addBox(-0.4F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(58, 86).addBox(-2.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.10472F, 0F, -0.27925F));
        prickedRight.addOrReplaceChild("pricked_flower",
                CubeListBuilder.create()
                        .texOffs(188, 50).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(158, 72).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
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
                        .texOffs(208, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tiferetBendRight = tiferetRight.addOrReplaceChild("tiferet_bend_right",
                CubeListBuilder.create()
                        .texOffs(216, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, -0.17453F));
        tiferetBendLeft.addOrReplaceChild("tiferet_tip_left",
                CubeListBuilder.create()
                        .texOffs(16, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, -0.24435F));
        tiferetBendRight.addOrReplaceChild("tiferet_tip_right",
                CubeListBuilder.create()
                        .texOffs(20, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, 0.24435F));
        PartDefinition markWheel = head.addOrReplaceChild("mark_wheel",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5F, -9.4F, -2.9F, 0F, 0.24435F, -0.17453F));
        markWheel.addOrReplaceChild("wheel_rim",
                CubeListBuilder.create()
                        .texOffs(78, 16).addBox(-4.5F, -4.5F, -0.5F, 9F, 9F, 1F)
                        .texOffs(62, 86).addBox(-2.5F, -5.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(66, 86).addBox(2F, -5.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(70, 86).addBox(4.4F, -2.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(74, 86).addBox(4.5F, 1.6F, -0.5F, 1F, 1F, 1F)
                        .texOffs(78, 86).addBox(1.5F, 4.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(82, 86).addBox(-2.4F, 4.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(86, 86).addBox(-5.4F, 1.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(90, 86).addBox(-5.5F, -2.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        markWheel.addOrReplaceChild("wheel_eye",
                CubeListBuilder.create()
                        .texOffs(24, 67).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markNetzach = head.addOrReplaceChild("mark_netzach",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition netzachLeft = markNetzach.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(224, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(94, 86).addBox(0.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(100, 86).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0F, -0.10472F, 0F, 0.5236F));
        PartDefinition netzachRight = markNetzach.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(232, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(104, 86).addBox(-2.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(110, 86).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0F, -0.10472F, 0F, -0.5236F));
        PartDefinition netzachBendLeft = netzachLeft.addOrReplaceChild("netzach_bend_left",
                CubeListBuilder.create()
                        .texOffs(240, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(114, 86).addBox(-2.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(0, 80).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.73304F));
        PartDefinition netzachBendRight = netzachRight.addOrReplaceChild("netzach_bend_right",
                CubeListBuilder.create()
                        .texOffs(248, 50).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(120, 86).addBox(0.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(6, 80).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.73304F));
        netzachBendLeft.addOrReplaceChild("netzach_arch_left",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(126, 86).addBox(0.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(12, 80).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, 1.117F));
        netzachBendRight.addOrReplaceChild("netzach_arch_right",
                CubeListBuilder.create()
                        .texOffs(4, 56).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(132, 86).addBox(-2.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(18, 80).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, -1.117F));
        netzachLeft.addOrReplaceChild("netzach_shoot_left",
                CubeListBuilder.create()
                        .texOffs(34, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(24, 80).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0.6F, -2F, 0F, 0.34907F, 0F, 0.90757F));
        netzachRight.addOrReplaceChild("netzach_shoot_right",
                CubeListBuilder.create()
                        .texOffs(38, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(30, 80).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.6F, -2F, 0F, 0.34907F, 0F, -0.90757F));
        netzachBendRight.addOrReplaceChild("netzach_blossom",
                CubeListBuilder.create()
                        .texOffs(42, 67).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(8, 56).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(36, 80).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(138, 86).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(142, 86).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(146, 86).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(150, 86).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, -3.6F, -0.6F, 0.66323F, 0F, -0.069813F));
        PartDefinition markHod = trunk.addOrReplaceChild("mark_hod",
                CubeListBuilder.create()
                        .texOffs(98, 16).addBox(3.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(118, 16).addBox(-4.7F, -0.8F, -8.6F, 1F, 1F, 9F, new CubeDeformation(-0.2F))
                        .texOffs(154, 86).addBox(-4.4F, -0.8F, -9.4F, 9F, 1F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(174, 86).addBox(-4.4F, -0.8F, 1.2F, 9F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offset(0F, 0F, 0F));
        markHod.addOrReplaceChild("hod_tag_1",
                CubeListBuilder.create()
                        .texOffs(54, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(194, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(198, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.7F, -5F, -5F, -0.13963F, 1.5708F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_2",
                CubeListBuilder.create()
                        .texOffs(64, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(202, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(206, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -6.6F, -0.24435F, 1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_3",
                CubeListBuilder.create()
                        .texOffs(74, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(210, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(214, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.6F, -0.6F, -1.8F, -0.24435F, 1.5708F, -0.10472F));
        markHod.addOrReplaceChild("hod_tag_4",
                CubeListBuilder.create()
                        .texOffs(84, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(218, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(222, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.7F, -5F, -4.6F, -0.13963F, -1.5708F, 0.087266F));
        markHod.addOrReplaceChild("hod_tag_5",
                CubeListBuilder.create()
                        .texOffs(94, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(226, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(230, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -6.4F, -0.24435F, -1.5708F, -0.12217F));
        markHod.addOrReplaceChild("hod_tag_6",
                CubeListBuilder.create()
                        .texOffs(104, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(234, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(238, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.6F, -0.6F, -1.6F, -0.24435F, -1.5708F, 0.10472F));
        markHod.addOrReplaceChild("hod_tag_7",
                CubeListBuilder.create()
                        .texOffs(114, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(242, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(246, 86).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-2F, -0.6F, 2F, -0.24435F, 3.1416F, 0.12217F));
        markHod.addOrReplaceChild("hod_tag_8",
                CubeListBuilder.create()
                        .texOffs(124, 67).addBox(-2F, 0.8F, -0.5F, 4F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(250, 86).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(0, 88).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0.4F, -0.8F, -9.4F, -0.17453F, 0F, -0.087266F));
        markHod.addOrReplaceChild("hod_tag_9",
                CubeListBuilder.create()
                        .texOffs(28, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(4, 88).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(170, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(4.2F, -4.8F, -8.4F, -0.90757F, 0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_10",
                CubeListBuilder.create()
                        .texOffs(38, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(8, 88).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(174, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-4.2F, -4.8F, -8.2F, -0.90757F, -0.83776F, 0F));
        markHod.addOrReplaceChild("hod_tag_11",
                CubeListBuilder.create()
                        .texOffs(48, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(12, 88).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(178, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(3.4F, -4.8F, 1.4F, -0.97738F, 2.4086F, 0F));
        markHod.addOrReplaceChild("hod_tag_12",
                CubeListBuilder.create()
                        .texOffs(58, 56).addBox(-2F, 2.8F, -0.5F, 4F, 5F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(16, 88).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(182, 72).addBox(-0.5F, 0.4F, -0.5F, 1F, 3F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(-3.4F, -4.8F, 1.4F, -0.87266F, -2.4086F, 0F));
        eyeRight.addOrReplaceChild("mark_yesod",
                CubeListBuilder.create()
                        .texOffs(228, 35).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F),
                PartPose.offset(-0.5F, 0F, -1.3F));
        PartDefinition markDrowned = trunk.addOrReplaceChild("mark_drowned",
                CubeListBuilder.create()
                        .texOffs(44, 80).addBox(-4.6F, -6.9F, -1F, 9F, 1F, 2F)
                        .texOffs(66, 80).addBox(-4.4F, -6.8F, 2.6F, 9F, 1F, 2F)
                        .texOffs(242, 35).addBox(-1F, -7.7F, -2F, 1F, 1F, 6F)
                        .texOffs(134, 67).addBox(1.4F, -7.7F, -1F, 1F, 1F, 4F)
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
                        .texOffs(186, 72).addBox(2.8F, 2.4F, -2.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(88, 80).addBox(-3.4F, 2.4F, 1.2F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(190, 72).addBox(0.4F, 2.4F, 3.4F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(92, 80).addBox(-1.6F, 2.4F, -3.4F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(96, 80).addBox(1.6F, 2.4F, 0.6F, 1F, 2F, 1F, new CubeDeformation(0.1F))
                        .texOffs(194, 72).addBox(-3F, 2.4F, -1.6F, 1F, 3F, 1F, new CubeDeformation(0.1F))
                        .texOffs(100, 80).addBox(3F, 2.4F, 2.6F, 1F, 2F, 1F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, 0F, 0F));
        markDrowned.addOrReplaceChild("drowned_bone",
                CubeListBuilder.create()
                        .texOffs(12, 43).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F)
                        .texOffs(198, 72).addBox(-0.5F, -1.5F, 0.4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(144, 67).addBox(-0.5F, -2F, 2.2F, 1F, 4F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(202, 72).addBox(-0.5F, -1.5F, 4F, 1F, 3F, 1F, new CubeDeformation(-0.1F))
                        .texOffs(104, 80).addBox(-0.5F, -1.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(110, 80).addBox(-0.5F, 0.5F, 5.4F, 1F, 1F, 2F)
                        .texOffs(206, 72).addBox(-1F, -1.2F, -2F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-0.6F, -7.2F, 2.4F, 0.48869F, 0.41888F, 0F));
        markDrowned.addOrReplaceChild("drowned_star",
                CubeListBuilder.create()
                        .texOffs(20, 88).addBox(-2.5F, 0F, -0.5F, 5F, 1F, 1F)
                        .texOffs(68, 56).addBox(-0.5F, 0F, -2.5F, 1F, 1F, 5F)
                        .texOffs(116, 80).addBox(-1F, -0.4F, -1F, 2F, 1F, 2F),
                PartPose.offsetAndRotation(3.4F, -7.2F, -0.6F, -0.24435F, 0.34907F, 0.45379F));
        trunk.addOrReplaceChild("mark_frozen",
                CubeListBuilder.create()
                        .texOffs(124, 80).addBox(-3.2F, 1.8F, -5F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(214, 72).addBox(-2.4F, 1.8F, -2.6F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(218, 72).addBox(2.4F, 1.8F, -4F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(128, 80).addBox(1.9F, 1.8F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(132, 80).addBox(-1.6F, 1.8F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(136, 80).addBox(-2F, -6.6F, -0.4F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("mark_frozen_beard",
                CubeListBuilder.create()
                        .texOffs(222, 72).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F)
                        .texOffs(232, 72).addBox(-1.6F, 1.8F, -0.8F, 1F, 3F, 1F)
                        .texOffs(80, 56).addBox(-0.4F, 1.8F, -0.9F, 1F, 5F, 1F)
                        .texOffs(148, 80).addBox(0.8F, 1.8F, -0.6F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, -1F));
        legFrontLeft.addOrReplaceChild("mark_binah_front_left",
                CubeListBuilder.create()
                        .texOffs(236, 72).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(248, 72).addBox(0.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(152, 80).addBox(1F, 1.6F, 0.4F, 1F, 2F, 1F)
                        .texOffs(32, 88).addBox(-1.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(0, 76).addBox(0.2F, -0.4F, -1.6F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontLeft.addOrReplaceChild("mark_mauled_front_left",
                CubeListBuilder.create()
                        .texOffs(26, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(8, 76).addBox(0.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(156, 80).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(160, 80).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(164, 80).addBox(1.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(168, 80).addBox(1.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_binah_front_right",
                CubeListBuilder.create()
                        .texOffs(16, 76).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(172, 80).addBox(-1.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(252, 72).addBox(-2F, 1.6F, -0.9F, 1F, 3F, 1F)
                        .texOffs(176, 80).addBox(0.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(28, 76).addBox(-2.2F, -0.4F, 0.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_mauled_front_right",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(36, 76).addBox(-2.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(180, 80).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(184, 80).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(188, 80).addBox(-2.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(192, 80).addBox(-2.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_binah_back_left",
                CubeListBuilder.create()
                        .texOffs(44, 76).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(196, 80).addBox(0.4F, 1.6F, -1.9F, 1F, 2F, 1F)
                        .texOffs(56, 76).addBox(1F, 1.6F, 0.8F, 1F, 3F, 1F)
                        .texOffs(200, 80).addBox(-1.6F, 1.6F, 1F, 1F, 2F, 1F)
                        .texOffs(60, 76).addBox(0.2F, -0.4F, -0.4F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_mauled_back_left",
                CubeListBuilder.create()
                        .texOffs(16, 35).addBox(-2F, 0.1F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(68, 76).addBox(0.3F, -1.1F, -1F, 2F, 2F, 2F)
                        .texOffs(204, 80).addBox(-1.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(208, 80).addBox(0.6F, 0.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(212, 80).addBox(1.2F, 0.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(216, 80).addBox(1.2F, 0.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_binah_back_right",
                CubeListBuilder.create()
                        .texOffs(76, 76).addBox(-1.5F, 0.7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.2F))
                        .texOffs(88, 76).addBox(-1.4F, 1.6F, -1.9F, 1F, 3F, 1F)
                        .texOffs(220, 80).addBox(-2F, 1.6F, -0.2F, 1F, 2F, 1F)
                        .texOffs(36, 88).addBox(0.6F, 1.6F, 1F, 1F, 1F, 1F)
                        .texOffs(92, 76).addBox(-2.2F, -0.4F, -1.2F, 2F, 2F, 2F, new CubeDeformation(-0.3F)),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_mauled_back_right",
                CubeListBuilder.create()
                        .texOffs(42, 43).addBox(-2F, 1.1F, -2F, 4F, 3F, 4F, new CubeDeformation(-0.1F))
                        .texOffs(100, 76).addBox(-2.3F, -0.1F, -1F, 2F, 2F, 2F)
                        .texOffs(224, 80).addBox(-1.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(228, 80).addBox(0.6F, 1.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(232, 80).addBox(-2.2F, 1.6F, -1.5F, 1F, 2F, 1F, new CubeDeformation(-0.22F))
                        .texOffs(236, 80).addBox(-2.2F, 1.6F, 0.7F, 1F, 2F, 1F, new CubeDeformation(-0.22F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_chesed",
                CubeListBuilder.create()
                        .texOffs(108, 76).addBox(-2.6F, -6.8F, -0.4F, 4F, 2F, 2F)
                        .texOffs(120, 76).addBox(1.4F, -5.4F, -8F, 3F, 2F, 2F)
                        .texOffs(148, 67).addBox(-4.8F, -2F, -8.4F, 2F, 3F, 2F)
                        .texOffs(156, 67).addBox(3.4F, -0.6F, -0.8F, 2F, 3F, 2F)
                        .texOffs(84, 56).addBox(-4.8F, 0F, -3.4F, 1F, 3F, 3F)
                        .texOffs(240, 80).addBox(-1.2F, -8.4F, 0.2F, 1F, 2F, 1F)
                        .texOffs(244, 80).addBox(-1.7F, -9.2F, -0.3F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud = root.addOrReplaceChild("cloud",
                CubeListBuilder.create()
                        .texOffs(58, 43).addBox(-4F, -2F, -2.5F, 8F, 2F, 5F)
                        .texOffs(92, 56).addBox(-2.5F, -3.5F, -2F, 5F, 2F, 4F)
                        .texOffs(130, 76).addBox(-5F, -1.4F, -1.5F, 10F, 1F, 3F)
                        .texOffs(0, 83).addBox(0.4F, -4.2F, -0.8F, 2F, 1F, 2F),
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
                        .texOffs(110, 56).addBox(-2F, -2.5F, -0.7F, 4F, 5F, 1F),
                PartPose.offset(0F, -5F, -5.4F));
        markChokmah.addOrReplaceChild("chokmah_speck",
                CubeListBuilder.create()
                        .texOffs(156, 76).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(40, 88).addBox(-0.5F, -0.5F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -0.95F));
        PartDefinition ladenHorns = head.addOrReplaceChild("laden_horns",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        ladenHorns.addOrReplaceChild("laden_horn_1",
                CubeListBuilder.create()
                        .texOffs(100, 43).addBox(-1F, -5F, -1F, 2F, 5F, 2F)
                        .texOffs(252, 80).addBox(-0.5F, -6.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, 0.4F, -0.9F));
        ladenHorns.addOrReplaceChild("laden_horn_2",
                CubeListBuilder.create()
                        .texOffs(120, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(8, 83).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.9F, 0.4F, -0.6F, -0.069813F, 0F, 0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_3",
                CubeListBuilder.create()
                        .texOffs(128, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(12, 83).addBox(-0.5F, -5.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.9F, 0.4F, -0.6F, -0.069813F, 0F, -0.31416F));
        ladenHorns.addOrReplaceChild("laden_horn_4",
                CubeListBuilder.create()
                        .texOffs(164, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(16, 83).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(3.2F, 0.4F, 0.9F, -0.20944F, 0F, 0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_5",
                CubeListBuilder.create()
                        .texOffs(172, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(20, 83).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-3.2F, 0.4F, 0.9F, -0.20944F, 0F, -0.69813F));
        ladenHorns.addOrReplaceChild("laden_horn_6",
                CubeListBuilder.create()
                        .texOffs(180, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(24, 83).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1.8F, 0.4F, 2.6F, -0.62832F, 0F, 0.34907F));
        ladenHorns.addOrReplaceChild("laden_horn_7",
                CubeListBuilder.create()
                        .texOffs(188, 67).addBox(-1F, -3F, -1F, 2F, 3F, 2F)
                        .texOffs(28, 83).addBox(-0.5F, -4.8F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1.8F, 0.4F, 2.6F, -0.62832F, 0F, -0.34907F));
        PartDefinition ladenEyes = head.addOrReplaceChild("laden_eyes",
                CubeListBuilder.create()
                        .texOffs(32, 83).addBox(-3F, 0F, -7.3F, 6F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        ladenEyes.addOrReplaceChild("laden_eye_1",
                CubeListBuilder.create()
                        .texOffs(108, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(46, 83).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offset(0F, -5.3F, -5.2F));
        ladenEyes.addOrReplaceChild("laden_eye_2",
                CubeListBuilder.create()
                        .texOffs(122, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(52, 83).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(2.9F, -4.9F, -4.7F, 0F, -0.10472F, 0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_3",
                CubeListBuilder.create()
                        .texOffs(136, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(58, 83).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(-2.9F, -4.9F, -4.7F, 0F, 0.10472F, -0.17453F));
        ladenEyes.addOrReplaceChild("laden_eye_4",
                CubeListBuilder.create()
                        .texOffs(150, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(64, 83).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(3.2F, 1.1F, -4.6F, 0F, -0.13963F, -0.13963F));
        ladenEyes.addOrReplaceChild("laden_eye_5",
                CubeListBuilder.create()
                        .texOffs(164, 43).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 4F, new CubeDeformation(-0.3F))
                        .texOffs(70, 83).addBox(-1F, -1F, -0.6F, 2F, 2F, 1F, new CubeDeformation(-0.12F)),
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
                        .texOffs(136, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        PartDefinition oldHorn3Left = oldHorn2Left.addOrReplaceChild("old_horn_3_left",
                CubeListBuilder.create()
                        .texOffs(144, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        oldHorn3Left.addOrReplaceChild("old_horn_4_left",
                CubeListBuilder.create()
                        .texOffs(196, 67).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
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
                        .texOffs(152, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        oldHorn2Right.addOrReplaceChild("old_horn_3_right",
                CubeListBuilder.create()
                        .texOffs(160, 56).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        PartDefinition bell = trunk.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(164, 76).addBox(-3.5F, -0.5F, -0.6F, 7F, 1F, 3F, new CubeDeformation(0.1F)),
                PartPose.offset(0F, -2.4F, -8.6F));
        bell.addOrReplaceChild("bell_swings",
                CubeListBuilder.create()
                        .texOffs(44, 88).addBox(-0.5F, 0F, -0.4F, 1F, 1F, 1F)
                        .texOffs(200, 67).addBox(-1.5F, 0.8F, -1.4F, 3F, 2F, 3F)
                        .texOffs(212, 67).addBox(-2F, 2.6F, -1.9F, 4F, 1F, 4F)
                        .texOffs(48, 88).addBox(-0.5F, 3.4F, -0.4F, 1F, 1F, 1F),
                PartPose.offset(0F, 0.4F, -0.5F));
        jaw.addOrReplaceChild("beard_old",
                CubeListBuilder.create()
                        .texOffs(168, 56).addBox(-1.5F, 0F, -1F, 3F, 4F, 2F)
                        .texOffs(228, 67).addBox(-1F, 3F, -0.6F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.8F, -1.2F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("brows_old",
                CubeListBuilder.create()
                        .texOffs(76, 83).addBox(1F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(184, 76).addBox(3.6F, -0.1F, -0.6F, 1F, 2F, 2F)
                        .texOffs(88, 83).addBox(-4.6F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(190, 76).addBox(-4.6F, -0.1F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -4F, -5.4F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
