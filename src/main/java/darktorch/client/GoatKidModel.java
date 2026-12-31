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
                        .texOffs(46, 0).addBox(-4F, -4F, -7.4F, 8F, 5F, 8F, new CubeDeformation(0.05F))
                        .texOffs(46, 28).addBox(-2.5F, -5.8F, -7.2F, 5F, 1F, 8F, new CubeDeformation(0.05F))
                        .texOffs(12, 69).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(96, 47).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(0, 55).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(52, 16).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 88).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -3.6F, 1F, -0.55851F, 0F, 0F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(118, 16).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, 1F, -6.4F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(120, 38).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, 1F, -6.4F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(112, 47).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, -5F, 3F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(120, 47).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, -5F, 3F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-4F, -5F, -5F, 8F, 6F, 6F)
                        .texOffs(8, 88).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(0, 103).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(18, 88).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(18, 103).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(118, 98).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(30, 103).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(40, 103).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(50, 103).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(60, 103).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(24, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(34, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(44, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(54, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create()
                        .texOffs(70, 103).addBox(0.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(78, 103).addBox(-2.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(118, 115).addBox(1.2F, -2.9F, -0.2F, 1F, 1F, 1F)
                        .texOffs(122, 115).addBox(-2.2F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(32, 88).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(40, 88).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(48, 88).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(56, 88).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(86, 103).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(90, 103).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(64, 69).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(72, 69).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(80, 69).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(62, 111).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(84, 69).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(66, 111).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(124, 76).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(70, 111).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(122, 82).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(74, 111).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(0, 118).addBox(-6.5F, -0.5F, -0.5F, 13F, 1F, 1F)
                        .texOffs(94, 103).addBox(-8F, -1.5F, 0F, 4F, 3F, 1F)
                        .texOffs(104, 103).addBox(-8F, 0F, -1.5F, 4F, 1F, 3F)
                        .texOffs(118, 103).addBox(6F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.6F, -6.2F, -2.4F, 0F, -0.45379F, 0.24435F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(78, 111).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(28, 118).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(0, 107).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        threadEnd.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(4, 107).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0.1F, 2F, 0F));
        trunk.addOrReplaceChild("mark_blasted",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-5F, -7F, -9.6F, 10F, 9F, 3F)
                        .texOffs(64, 38).addBox(-6F, -5.6F, -9F, 12F, 6F, 2F)
                        .texOffs(26, 16).addBox(-5F, -7F, -0.4F, 10F, 9F, 3F)
                        .texOffs(92, 38).addBox(-6F, -5.6F, 0F, 12F, 6F, 2F)
                        .texOffs(72, 28).addBox(-4F, -5.6F, 2F, 8F, 7F, 2F)
                        .texOffs(86, 16).addBox(-4.6F, -0.4F, -6.8F, 9F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mark_blasted_head",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-4.5F, -3.4F, -1.2F, 9F, 6F, 4F)
                        .texOffs(64, 88).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(24, 55).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(0, 47).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        PartDefinition markFellFrontLeft = legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(82, 88).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontLeft.addOrReplaceChild("fell_wing_front_left",
                CubeListBuilder.create()
                        .texOffs(94, 88).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(88, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(102, 88).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellFrontRight = legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(112, 88).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontRight.addOrReplaceChild("fell_wing_front_right",
                CubeListBuilder.create()
                        .texOffs(0, 93).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(98, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(8, 93).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markFellBackLeft = legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(18, 93).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackLeft.addOrReplaceChild("fell_wing_back_left",
                CubeListBuilder.create()
                        .texOffs(30, 93).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(108, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(38, 93).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellBackRight = legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(48, 93).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackRight.addOrReplaceChild("fell_wing_back_right",
                CubeListBuilder.create()
                        .texOffs(60, 93).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(118, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(68, 93).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        trunk.addOrReplaceChild("mark_webbed",
                CubeListBuilder.create()
                        .texOffs(106, 0).addBox(-0.5F, 0F, -4F, 1F, 4F, 8F)
                        .texOffs(32, 0).addBox(-0.5F, -4.6F, 4.6F, 1F, 8F, 6F)
                        .texOffs(12, 107).addBox(-1.1F, 3F, 6.2F, 2F, 2F, 2F)
                        .texOffs(34, 118).addBox(-1.6F, 3.4F, 6.7F, 3F, 1F, 1F),
                PartPose.offset(0F, 1.6F, -3.4F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(52, 55).addBox(-1.2F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dizzy_left",
                CubeListBuilder.create()
                        .texOffs(0, 76).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0.6F, -0.1F, -2.1F));
        eyeLeft.addOrReplaceChild("mark_hungry_left",
                CubeListBuilder.create()
                        .texOffs(16, 47).addBox(-1.4F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(66, 55).addBox(-2.8F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dizzy_right",
                CubeListBuilder.create()
                        .texOffs(80, 55).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, new CubeDeformation(-0.4F)),
                PartPose.offset(-0.3F, 0.2F, -2F));
        eyeRight.addOrReplaceChild("mark_hungry_right",
                CubeListBuilder.create()
                        .texOffs(32, 47).addBox(-3.6F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markThrown = head.addOrReplaceChild("mark_thrown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2F));
        PartDefinition thrownLeft = markThrown.addOrReplaceChild("thrown_left",
                CubeListBuilder.create()
                        .texOffs(92, 28).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.6F, 0F, 0F, 0F, 1.1519F));
        PartDefinition thrownRight = markThrown.addOrReplaceChild("thrown_right",
                CubeListBuilder.create()
                        .texOffs(108, 28).addBox(-2F, -4F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.6F, 0F, 0F, 0F, -1.1519F));
        PartDefinition thrown0Left = thrownLeft.addOrReplaceChild("thrown_0_left",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, -1.0123F));
        PartDefinition thrown0Right = thrownRight.addOrReplaceChild("thrown_0_right",
                CubeListBuilder.create()
                        .texOffs(16, 38).addBox(-2F, -5F, -2F, 4F, 5F, 4F),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.48869F, 0F, 1.0123F));
        PartDefinition thrown1Left = thrown0Left.addOrReplaceChild("thrown_1_left",
                CubeListBuilder.create()
                        .texOffs(32, 38).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown1Right = thrown0Right.addOrReplaceChild("thrown_1_right",
                CubeListBuilder.create()
                        .texOffs(48, 38).addBox(-2F, -5F, -2F, 4F, 5F, 4F, new CubeDeformation(0.02F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown2Left = thrown1Left.addOrReplaceChild("thrown_2_left",
                CubeListBuilder.create()
                        .texOffs(48, 47).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, 0.087266F));
        PartDefinition thrown2Right = thrown1Right.addOrReplaceChild("thrown_2_right",
                CubeListBuilder.create()
                        .texOffs(60, 47).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.90757F, 0F, -0.087266F));
        PartDefinition thrown3Left = thrown2Left.addOrReplaceChild("thrown_3_left",
                CubeListBuilder.create()
                        .texOffs(72, 47).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, 0.087266F));
        PartDefinition thrown3Right = thrown2Right.addOrReplaceChild("thrown_3_right",
                CubeListBuilder.create()
                        .texOffs(84, 47).addBox(-1.5F, -5F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.94248F, 0F, -0.087266F));
        PartDefinition thrown4Left = thrown3Left.addOrReplaceChild("thrown_4_left",
                CubeListBuilder.create()
                        .texOffs(12, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown4Right = thrown3Right.addOrReplaceChild("thrown_4_right",
                CubeListBuilder.create()
                        .texOffs(20, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, -0.087266F));
        PartDefinition thrown5Left = thrown4Left.addOrReplaceChild("thrown_5_left",
                CubeListBuilder.create()
                        .texOffs(28, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown5Right = thrown4Right.addOrReplaceChild("thrown_5_right",
                CubeListBuilder.create()
                        .texOffs(36, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, -0.087266F));
        thrown5Left.addOrReplaceChild("thrown_6_left",
                CubeListBuilder.create()
                        .texOffs(20, 107).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, 0.087266F));
        thrown5Right.addOrReplaceChild("thrown_6_right",
                CubeListBuilder.create()
                        .texOffs(24, 107).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, -0.087266F));
        PartDefinition markPricked = head.addOrReplaceChild("mark_pricked",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        markPricked.addOrReplaceChild("pricked_left",
                CubeListBuilder.create()
                        .texOffs(94, 55).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(78, 93).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(42, 118).addBox(1.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(28, 107).addBox(2.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(48, 118).addBox(-2.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(52, 118).addBox(-0.4F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(56, 118).addBox(-0.6F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(60, 118).addBox(1.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.10472F, 0F, 0.27925F));
        PartDefinition prickedRight = markPricked.addOrReplaceChild("pricked_right",
                CubeListBuilder.create()
                        .texOffs(106, 55).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(86, 93).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(64, 118).addBox(-3.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(32, 107).addBox(-3.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(70, 118).addBox(1.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(74, 118).addBox(-0.6F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(78, 118).addBox(-0.4F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(82, 118).addBox(-2.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.10472F, 0F, -0.27925F));
        prickedRight.addOrReplaceChild("pricked_flower",
                CubeListBuilder.create()
                        .texOffs(44, 76).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(36, 107).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -6.5F, 0F));
        PartDefinition markTiferet = head.addOrReplaceChild("mark_tiferet",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition tiferetLeft = markTiferet.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.13963F, 0F, 0.27925F));
        PartDefinition tiferetRight = markTiferet.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(12, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.13963F, 0F, -0.27925F));
        PartDefinition tiferetBendLeft = tiferetLeft.addOrReplaceChild("tiferet_bend_left",
                CubeListBuilder.create()
                        .texOffs(64, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tiferetBendRight = tiferetRight.addOrReplaceChild("tiferet_bend_right",
                CubeListBuilder.create()
                        .texOffs(72, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, -0.17453F));
        tiferetBendLeft.addOrReplaceChild("tiferet_tip_left",
                CubeListBuilder.create()
                        .texOffs(124, 88).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, -0.24435F));
        tiferetBendRight.addOrReplaceChild("tiferet_tip_right",
                CubeListBuilder.create()
                        .texOffs(94, 93).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, 0.24435F));
        PartDefinition markWheel = head.addOrReplaceChild("mark_wheel",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5F, -9.4F, -2.9F, 0F, 0.24435F, -0.17453F));
        markWheel.addOrReplaceChild("wheel_rim",
                CubeListBuilder.create()
                        .texOffs(26, 28).addBox(-4.5F, -4.5F, -0.5F, 9F, 9F, 1F)
                        .texOffs(86, 118).addBox(-2.5F, -5.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(90, 118).addBox(2F, -5.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(94, 118).addBox(4.4F, -2.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(98, 118).addBox(4.5F, 1.6F, -0.5F, 1F, 1F, 1F)
                        .texOffs(102, 118).addBox(1.5F, 4.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(106, 118).addBox(-2.4F, 4.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(110, 118).addBox(-5.4F, 1.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(114, 118).addBox(-5.5F, -2.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        markWheel.addOrReplaceChild("wheel_eye",
                CubeListBuilder.create()
                        .texOffs(98, 93).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markNetzach = head.addOrReplaceChild("mark_netzach",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition netzachLeft = markNetzach.addOrReplaceChild("netzach_left",
                CubeListBuilder.create()
                        .texOffs(80, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(118, 118).addBox(0.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(124, 118).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1.6F, 0.5F, 0F, -0.10472F, 0F, 0.5236F));
        PartDefinition netzachRight = markNetzach.addOrReplaceChild("netzach_right",
                CubeListBuilder.create()
                        .texOffs(88, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F)
                        .texOffs(0, 120).addBox(-2.8F, -2.6F, -0.5F, 2F, 1F, 1F)
                        .texOffs(6, 120).addBox(-0.5F, -3.4F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1.6F, 0.5F, 0F, -0.10472F, 0F, -0.5236F));
        PartDefinition netzachBendLeft = netzachLeft.addOrReplaceChild("netzach_bend_left",
                CubeListBuilder.create()
                        .texOffs(96, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(10, 120).addBox(-2.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(86, 111).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.73304F));
        PartDefinition netzachBendRight = netzachRight.addOrReplaceChild("netzach_bend_right",
                CubeListBuilder.create()
                        .texOffs(104, 76).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(-0.12F))
                        .texOffs(16, 120).addBox(0.4F, -2.2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(92, 111).addBox(-0.5F, -3F, 0.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.73304F));
        netzachBendLeft.addOrReplaceChild("netzach_arch_left",
                CubeListBuilder.create()
                        .texOffs(112, 76).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(22, 120).addBox(0.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(98, 111).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, 1.117F));
        netzachBendRight.addOrReplaceChild("netzach_arch_right",
                CubeListBuilder.create()
                        .texOffs(116, 76).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(28, 120).addBox(-2.3F, -2F, -0.5F, 2F, 1F, 1F)
                        .texOffs(104, 111).addBox(-0.5F, -3.6F, -2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.5236F, 0F, -1.117F));
        netzachLeft.addOrReplaceChild("netzach_shoot_left",
                CubeListBuilder.create()
                        .texOffs(108, 93).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(110, 111).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0.6F, -2F, 0F, 0.34907F, 0F, 0.90757F));
        netzachRight.addOrReplaceChild("netzach_shoot_right",
                CubeListBuilder.create()
                        .texOffs(112, 93).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(116, 111).addBox(-0.5F, -3F, 0.2F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-0.6F, -2F, 0F, 0.34907F, 0F, -0.90757F));
        netzachBendRight.addOrReplaceChild("netzach_blossom",
                CubeListBuilder.create()
                        .texOffs(116, 93).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F)
                        .texOffs(0, 82).addBox(-2.5F, -3F, -2.5F, 5F, 1F, 5F)
                        .texOffs(0, 115).addBox(-1F, -4F, -1F, 2F, 1F, 2F)
                        .texOffs(34, 120).addBox(-2.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(38, 120).addBox(1.9F, -3.8F, -0.5F, 1F, 1F, 1F)
                        .texOffs(42, 120).addBox(-0.5F, -3.8F, -2.9F, 1F, 1F, 1F)
                        .texOffs(46, 120).addBox(-0.5F, -3.8F, 1.9F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-0.2F, -3.6F, -0.6F, 0.66323F, 0F, -0.069813F));
        PartDefinition markHod = trunk.addOrReplaceChild("mark_hod",
                CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        markHod.addOrReplaceChild("hod_tag_1",
                CubeListBuilder.create()
                        .texOffs(0, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(50, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(54, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(3.9F, -4.4F, -7.2F, -0.24435F, 1.5708F, -0.10472F));
        markHod.addOrReplaceChild("hod_tag_2",
                CubeListBuilder.create()
                        .texOffs(8, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(58, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(62, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(4.6F, -1.6F, -5F, -0.24435F, 1.5708F, 0.13963F));
        markHod.addOrReplaceChild("hod_tag_3",
                CubeListBuilder.create()
                        .texOffs(16, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(66, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(70, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(4F, -3.2F, 0F, -0.24435F, 1.5708F, -0.069813F));
        markHod.addOrReplaceChild("hod_tag_4",
                CubeListBuilder.create()
                        .texOffs(24, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(74, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(78, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-3.9F, -4.4F, -6.8F, -0.24435F, -1.5708F, 0.12217F));
        markHod.addOrReplaceChild("hod_tag_5",
                CubeListBuilder.create()
                        .texOffs(32, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(82, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(86, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-4.6F, -1.2F, -3F, -0.24435F, -1.5708F, -0.13963F));
        markHod.addOrReplaceChild("hod_tag_6",
                CubeListBuilder.create()
                        .texOffs(40, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(90, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(94, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-4F, -3F, 0.2F, -0.24435F, -1.5708F, 0.087266F));
        markHod.addOrReplaceChild("hod_tag_7",
                CubeListBuilder.create()
                        .texOffs(48, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(98, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(102, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-1.6F, -4.2F, 1.8F, -0.24435F, 3.1416F, 0.15708F));
        markHod.addOrReplaceChild("hod_tag_8",
                CubeListBuilder.create()
                        .texOffs(56, 98).addBox(-1.5F, 0.9F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.12F))
                        .texOffs(106, 120).addBox(-0.5F, -0.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(110, 120).addBox(-0.5F, 0.4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(1.4F, -1.4F, -9F, -0.24435F, 0F, -0.12217F));
        eyeRight.addOrReplaceChild("mark_yesod",
                CubeListBuilder.create()
                        .texOffs(24, 62).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F),
                PartPose.offset(-0.5F, 0F, -1.3F));
        PartDefinition markDrowned = trunk.addOrReplaceChild("mark_drowned",
                CubeListBuilder.create()
                        .texOffs(8, 115).addBox(-4.6F, -6.9F, -1F, 9F, 1F, 2F)
                        .texOffs(80, 16).addBox(4.3F, -6.6F, -1F, 1F, 9F, 2F)
                        .texOffs(122, 111).addBox(4.9F, -3F, -2F, 1F, 2F, 1F)
                        .texOffs(30, 115).addBox(4.9F, 0F, 0.6F, 1F, 2F, 1F)
                        .texOffs(118, 55).addBox(-5.3F, -6.6F, -0.6F, 1F, 5F, 2F)
                        .texOffs(34, 115).addBox(-5.9F, -3.4F, 0.8F, 1F, 2F, 1F)
                        .texOffs(48, 107).addBox(-1F, -7.7F, -2F, 1F, 1F, 3F)
                        .texOffs(56, 107).addBox(1.4F, -7.7F, 0F, 1F, 1F, 3F),
                PartPose.offset(0F, 0F, -4F));
        markDrowned.addOrReplaceChild("drowned_drip",
                CubeListBuilder.create()
                        .texOffs(38, 115).addBox(2.8F, 2.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(114, 120).addBox(-3.4F, 2.8F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.15F))
                        .texOffs(42, 115).addBox(0.4F, 2.7F, 3.4F, 1F, 2F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(118, 120).addBox(-1.2F, 3.2F, -2.8F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_frozen",
                CubeListBuilder.create()
                        .texOffs(46, 115).addBox(-3.2F, 1.8F, -5F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(64, 107).addBox(-2.4F, 1.8F, -2.6F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(68, 107).addBox(2.4F, 1.8F, -4F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(50, 115).addBox(1.9F, 1.8F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(54, 115).addBox(-1.6F, 1.8F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(58, 115).addBox(-2F, -6.6F, -0.4F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("mark_frozen_beard",
                CubeListBuilder.create()
                        .texOffs(72, 107).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F)
                        .texOffs(82, 107).addBox(-1.6F, 1.8F, -0.8F, 1F, 3F, 1F)
                        .texOffs(120, 76).addBox(-0.4F, 1.8F, -0.9F, 1F, 5F, 1F)
                        .texOffs(70, 115).addBox(0.8F, 1.8F, -0.6F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, -1F));
        legFrontLeft.addOrReplaceChild("mark_mauled_front_left",
                CubeListBuilder.create()
                        .texOffs(20, 82).addBox(-1.5F, 1.1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(86, 107).addBox(1.2F, 0.4F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_mauled_front_right",
                CubeListBuilder.create()
                        .texOffs(38, 62).addBox(-1.5F, 0.1F, -1.5F, 3F, 4F, 3F)
                        .texOffs(92, 107).addBox(-2.2F, -0.6F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_mauled_back_left",
                CubeListBuilder.create()
                        .texOffs(50, 62).addBox(-1.5F, 0.1F, -1.5F, 3F, 4F, 3F)
                        .texOffs(98, 107).addBox(1.2F, -0.6F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_mauled_back_right",
                CubeListBuilder.create()
                        .texOffs(32, 82).addBox(-1.5F, 1.1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(104, 107).addBox(-2.2F, 0.4F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_chesed",
                CubeListBuilder.create()
                        .texOffs(110, 107).addBox(-2.6F, -6.8F, -0.4F, 4F, 2F, 2F)
                        .texOffs(0, 111).addBox(1.4F, -5.4F, -8F, 3F, 2F, 2F)
                        .texOffs(64, 98).addBox(-4.8F, -2F, -8.4F, 2F, 3F, 2F)
                        .texOffs(72, 98).addBox(3.4F, -0.6F, -0.8F, 2F, 3F, 2F)
                        .texOffs(44, 82).addBox(-4.8F, 0F, -3.4F, 1F, 3F, 3F)
                        .texOffs(74, 115).addBox(-1.2F, -8.4F, 0.2F, 1F, 2F, 1F)
                        .texOffs(78, 115).addBox(-1.7F, -9.2F, -0.3F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud = root.addOrReplaceChild("cloud",
                CubeListBuilder.create()
                        .texOffs(62, 62).addBox(-4F, -2F, -2.5F, 8F, 2F, 5F)
                        .texOffs(52, 82).addBox(-2.5F, -3.5F, -2F, 5F, 2F, 4F)
                        .texOffs(10, 111).addBox(-5F, -1.4F, -1.5F, 10F, 1F, 3F)
                        .texOffs(86, 115).addBox(0.4F, -4.2F, -0.8F, 2F, 1F, 2F),
                PartPose.offset(0F, 3.5F, 3F));
        cloud.addOrReplaceChild("cloud_rain",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-3.6F, 0F, -1.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(124, 28).addBox(-1.4F, 0F, 0.8F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(124, 55).addBox(0.6F, 0F, -1.4F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(88, 62).addBox(2.6F, 0F, 0.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0.4F, 0F));
        head.addOrReplaceChild("mark_chokmah",
                CubeListBuilder.create()
                        .texOffs(70, 82).addBox(-2F, -2.5F, -0.7F, 4F, 5F, 1F),
                PartPose.offset(0F, -5F, -5.4F));
        PartDefinition hornsOld = head.addOrReplaceChild("horns_old",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.2F));
        PartDefinition oldHornLeft = hornsOld.addOrReplaceChild("old_horn_left",
                CubeListBuilder.create()
                        .texOffs(92, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.6F, 0F, -0.48869F, 0F, 0.24435F));
        PartDefinition oldHorn1Left = oldHornLeft.addOrReplaceChild("old_horn_1_left",
                CubeListBuilder.create()
                        .texOffs(104, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.087266F));
        PartDefinition oldHorn2Left = oldHorn1Left.addOrReplaceChild("old_horn_2_left",
                CubeListBuilder.create()
                        .texOffs(80, 82).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        PartDefinition oldHorn3Left = oldHorn2Left.addOrReplaceChild("old_horn_3_left",
                CubeListBuilder.create()
                        .texOffs(88, 82).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        oldHorn3Left.addOrReplaceChild("old_horn_4_left",
                CubeListBuilder.create()
                        .texOffs(80, 98).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.27925F, 0F, 0.087266F));
        PartDefinition oldHornRight = hornsOld.addOrReplaceChild("old_horn_right",
                CubeListBuilder.create()
                        .texOffs(116, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.6F, 0F, -0.48869F, 0F, -0.24435F));
        PartDefinition oldHorn1Right = oldHornRight.addOrReplaceChild("old_horn_1_right",
                CubeListBuilder.create()
                        .texOffs(0, 69).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.087266F));
        PartDefinition oldHorn2Right = oldHorn1Right.addOrReplaceChild("old_horn_2_right",
                CubeListBuilder.create()
                        .texOffs(96, 82).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        oldHorn2Right.addOrReplaceChild("old_horn_3_right",
                CubeListBuilder.create()
                        .texOffs(104, 82).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        trunk.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(36, 111).addBox(-3.5F, -0.5F, -0.6F, 7F, 1F, 3F, new CubeDeformation(0.1F))
                        .texOffs(122, 120).addBox(-0.5F, 0.4F, -0.9F, 1F, 1F, 1F)
                        .texOffs(84, 98).addBox(-1.5F, 1.2F, -1.9F, 3F, 2F, 3F)
                        .texOffs(96, 98).addBox(-2F, 3F, -2.4F, 4F, 1F, 4F)
                        .texOffs(0, 122).addBox(-0.5F, 3.8F, -0.9F, 1F, 1F, 1F),
                PartPose.offset(0F, -2.4F, -8.6F));
        jaw.addOrReplaceChild("beard_old",
                CubeListBuilder.create()
                        .texOffs(112, 82).addBox(-1.5F, 0F, -1F, 3F, 4F, 2F)
                        .texOffs(112, 98).addBox(-1F, 3F, -0.6F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.8F, -1.2F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("brows_old",
                CubeListBuilder.create()
                        .texOffs(94, 115).addBox(1F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(122, 107).addBox(3.6F, -0.1F, -0.6F, 1F, 2F, 2F)
                        .texOffs(106, 115).addBox(-4.6F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(56, 111).addBox(-4.6F, -0.1F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -4F, -5.4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
