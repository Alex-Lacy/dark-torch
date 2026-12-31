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
                        .texOffs(46, 28).addBox(-2.5F, -5.8F, -7.2F, 5F, 1F, 8F, new CubeDeformation(0.05F))
                        .texOffs(114, 62).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(96, 47).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(0, 55).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(62, 16).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(52, 81).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -3.6F, 1F, -0.55851F, 0F, 0F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(120, 38).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, 1F, -6.4F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(112, 47).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, 1F, -6.4F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(120, 47).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, -5F, 3F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(24, 55).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, -5F, 3F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4F, -5F, -5F, 8F, 6F, 6F)
                        .texOffs(60, 81).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(90, 92).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(70, 81).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(108, 92).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(0, 97).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(10, 97).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(20, 97).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(30, 97).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(40, 97).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(0, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(10, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(20, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(30, 69).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create()
                        .texOffs(120, 92).addBox(0.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(50, 97).addBox(-2.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(52, 109).addBox(1.2F, -2.9F, -0.2F, 1F, 1F, 1F)
                        .texOffs(56, 109).addBox(-2.2F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(84, 81).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(92, 81).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(100, 81).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(108, 81).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(58, 97).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(62, 97).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(40, 69).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(48, 69).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(56, 69).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(32, 105).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(60, 69).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(36, 105).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(122, 75).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(40, 105).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(116, 81).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(44, 105).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(60, 109).addBox(-6.5F, -0.5F, -0.5F, 13F, 1F, 1F)
                        .texOffs(66, 97).addBox(-8F, -1.5F, 0F, 4F, 3F, 1F)
                        .texOffs(76, 97).addBox(-8F, 0F, -1.5F, 4F, 1F, 3F)
                        .texOffs(90, 97).addBox(6F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.6F, -6.2F, -2.4F, 0F, -0.45379F, 0.24435F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(48, 105).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(88, 109).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(98, 97).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        threadEnd.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(102, 97).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0.1F, 2F, 0F));
        trunk.addOrReplaceChild("mark_blasted",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-5F, -7F, -9.6F, 10F, 9F, 3F)
                        .texOffs(64, 38).addBox(-6F, -5.6F, -9F, 12F, 6F, 2F)
                        .texOffs(0, 16).addBox(-5F, -7F, -0.4F, 10F, 9F, 3F)
                        .texOffs(92, 38).addBox(-6F, -5.6F, 0F, 12F, 6F, 2F)
                        .texOffs(72, 28).addBox(-4F, -5.6F, 2F, 8F, 7F, 2F)
                        .texOffs(90, 16).addBox(-4.6F, -0.4F, -6.8F, 9F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mark_blasted_head",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-4.5F, -3.4F, -1.2F, 9F, 6F, 4F)
                        .texOffs(0, 87).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(32, 55).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(0, 47).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        PartDefinition markFellFrontLeft = legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(18, 87).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontLeft.addOrReplaceChild("fell_wing_front_left",
                CubeListBuilder.create()
                        .texOffs(120, 81).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(64, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(30, 87).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellFrontRight = legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(40, 87).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellFrontRight.addOrReplaceChild("fell_wing_front_right",
                CubeListBuilder.create()
                        .texOffs(52, 87).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(74, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(60, 87).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        PartDefinition markFellBackLeft = legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(70, 87).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackLeft.addOrReplaceChild("fell_wing_back_left",
                CubeListBuilder.create()
                        .texOffs(82, 87).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(84, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(90, 87).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(1.4F, 0.4F, 0.2F, 0.20944F, 0.83776F, 0F));
        PartDefinition markFellBackRight = legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(100, 87).addBox(-1.5F, -0.2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 2F, 0F));
        markFellBackRight.addOrReplaceChild("fell_wing_back_right",
                CubeListBuilder.create()
                        .texOffs(112, 87).addBox(-0.5F, -0.4F, -1F, 1F, 2F, 3F)
                        .texOffs(94, 69).addBox(-0.45F, -1.6F, -0.2F, 1F, 2F, 4F)
                        .texOffs(0, 92).addBox(-0.4F, -2.6F, 1.4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(-1.4F, 0.4F, 0.2F, 0.20944F, -0.83776F, 0F));
        trunk.addOrReplaceChild("mark_webbed",
                CubeListBuilder.create()
                        .texOffs(26, 16).addBox(2.6F, 0F, -4F, 1F, 4F, 8F)
                        .texOffs(44, 16).addBox(-3.6F, 0F, -4F, 1F, 4F, 8F)
                        .texOffs(110, 97).addBox(-0.5F, 0F, 3.6F, 1F, 3F, 1F)
                        .texOffs(56, 105).addBox(-1F, 2.6F, 3.1F, 2F, 1F, 2F),
                PartPose.offset(0F, 1.6F, -3.4F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(60, 55).addBox(-1.2F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_dizzy_left",
                CubeListBuilder.create()
                        .texOffs(104, 69).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(0.5F, 0F, -1.7F));
        eyeLeft.addOrReplaceChild("mark_hungry_left",
                CubeListBuilder.create()
                        .texOffs(16, 47).addBox(-1.4F, -2.8F, -2.1F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(74, 55).addBox(-2.8F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dizzy_right",
                CubeListBuilder.create()
                        .texOffs(116, 69).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F),
                PartPose.offset(-0.5F, 0F, -1.7F));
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
                        .texOffs(0, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown4Right = thrown3Right.addOrReplaceChild("thrown_4_right",
                CubeListBuilder.create()
                        .texOffs(8, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.08F)),
                PartPose.offsetAndRotation(0F, -4.2F, 0F, -0.97738F, 0F, -0.087266F));
        PartDefinition thrown5Left = thrown4Left.addOrReplaceChild("thrown_5_left",
                CubeListBuilder.create()
                        .texOffs(16, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, 0.087266F));
        PartDefinition thrown5Right = thrown4Right.addOrReplaceChild("thrown_5_right",
                CubeListBuilder.create()
                        .texOffs(24, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.97738F, 0F, -0.087266F));
        thrown5Left.addOrReplaceChild("thrown_6_left",
                CubeListBuilder.create()
                        .texOffs(114, 97).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, 0.087266F));
        thrown5Right.addOrReplaceChild("thrown_6_right",
                CubeListBuilder.create()
                        .texOffs(118, 97).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.12F)),
                PartPose.offsetAndRotation(0F, -3.2F, 0F, -0.76794F, 0F, -0.087266F));
        PartDefinition markPricked = head.addOrReplaceChild("mark_pricked",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        markPricked.addOrReplaceChild("pricked_left",
                CubeListBuilder.create()
                        .texOffs(88, 55).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(120, 87).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(94, 109).addBox(1.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(122, 97).addBox(2.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(100, 109).addBox(-2.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(104, 109).addBox(-0.4F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(108, 109).addBox(-0.6F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(112, 109).addBox(1.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.10472F, 0F, 0.27925F));
        PartDefinition prickedRight = markPricked.addOrReplaceChild("pricked_right",
                CubeListBuilder.create()
                        .texOffs(100, 55).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F)
                        .texOffs(10, 92).addBox(-1F, -6.5F, -1F, 2F, 3F, 2F)
                        .texOffs(116, 109).addBox(-3.2F, -4F, -0.5F, 2F, 1F, 1F)
                        .texOffs(0, 101).addBox(-3.2F, -6F, -0.5F, 1F, 3F, 1F)
                        .texOffs(122, 109).addBox(1.3F, -5F, -0.4F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(0, 112).addBox(-0.6F, -3.6F, -2.3F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(4, 112).addBox(-0.4F, -5.4F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F))
                        .texOffs(8, 112).addBox(-2.1F, -1.9F, -0.2F, 1F, 1F, 1F, new CubeDeformation(-0.3F)),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.10472F, 0F, -0.27925F));
        prickedRight.addOrReplaceChild("pricked_flower",
                CubeListBuilder.create()
                        .texOffs(32, 75).addBox(-2.5F, -0.8F, -2.5F, 5F, 1F, 5F)
                        .texOffs(4, 101).addBox(-1.5F, -1.8F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, -6.5F, 0F));
        PartDefinition markTiferet = head.addOrReplaceChild("mark_tiferet",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition tiferetLeft = markTiferet.addOrReplaceChild("tiferet_left",
                CubeListBuilder.create()
                        .texOffs(112, 55).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.3F, 0F, -0.13963F, 0F, 0.27925F));
        PartDefinition tiferetRight = markTiferet.addOrReplaceChild("tiferet_right",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.3F, 0F, -0.13963F, 0F, -0.27925F));
        PartDefinition tiferetBendLeft = tiferetLeft.addOrReplaceChild("tiferet_bend_left",
                CubeListBuilder.create()
                        .texOffs(52, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, 0.17453F));
        PartDefinition tiferetBendRight = tiferetRight.addOrReplaceChild("tiferet_bend_right",
                CubeListBuilder.create()
                        .texOffs(60, 75).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, -0.59341F, 0F, -0.17453F));
        tiferetBendLeft.addOrReplaceChild("tiferet_tip_left",
                CubeListBuilder.create()
                        .texOffs(18, 92).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, -0.24435F));
        tiferetBendRight.addOrReplaceChild("tiferet_tip_right",
                CubeListBuilder.create()
                        .texOffs(22, 92).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.7F, 0F, 0.5236F, 0F, 0.24435F));
        PartDefinition markWheel = head.addOrReplaceChild("mark_wheel",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5F, -9.4F, -2.9F, 0F, 0.24435F, -0.17453F));
        markWheel.addOrReplaceChild("wheel_rim",
                CubeListBuilder.create()
                        .texOffs(26, 28).addBox(-4.5F, -4.5F, -0.5F, 9F, 9F, 1F)
                        .texOffs(12, 112).addBox(-2.5F, -5.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(16, 112).addBox(2F, -5.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(20, 112).addBox(4.4F, -2.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(24, 112).addBox(4.5F, 1.6F, -0.5F, 1F, 1F, 1F)
                        .texOffs(28, 112).addBox(1.5F, 4.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(32, 112).addBox(-2.4F, 4.4F, -0.5F, 1F, 1F, 1F)
                        .texOffs(36, 112).addBox(-5.4F, 1.5F, -0.5F, 1F, 1F, 1F)
                        .texOffs(40, 112).addBox(-5.5F, -2.4F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        markWheel.addOrReplaceChild("wheel_eye",
                CubeListBuilder.create()
                        .texOffs(26, 92).addBox(-1.5F, -1.5F, -1F, 3F, 3F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition markDrowned = trunk.addOrReplaceChild("mark_drowned",
                CubeListBuilder.create()
                        .texOffs(64, 105).addBox(-4.6F, -6.9F, -1F, 9F, 1F, 2F)
                        .texOffs(118, 0).addBox(4.3F, -6.6F, -1F, 1F, 9F, 2F)
                        .texOffs(86, 105).addBox(4.9F, -3F, -2F, 1F, 2F, 1F)
                        .texOffs(90, 105).addBox(4.9F, 0F, 0.6F, 1F, 2F, 1F)
                        .texOffs(122, 16).addBox(-5.3F, -6.6F, -0.6F, 1F, 5F, 2F)
                        .texOffs(94, 105).addBox(-5.9F, -3.4F, 0.8F, 1F, 2F, 1F)
                        .texOffs(16, 101).addBox(-1F, -7.7F, -2F, 1F, 1F, 3F)
                        .texOffs(24, 101).addBox(1.4F, -7.7F, 0F, 1F, 1F, 3F),
                PartPose.offset(0F, 0F, -4F));
        markDrowned.addOrReplaceChild("drowned_drip",
                CubeListBuilder.create()
                        .texOffs(98, 105).addBox(2.8F, 2.6F, -2.4F, 1F, 2F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(44, 112).addBox(-3.4F, 2.8F, 1.2F, 1F, 1F, 1F, new CubeDeformation(-0.15F))
                        .texOffs(102, 105).addBox(0.4F, 2.7F, 3.4F, 1F, 2F, 1F, new CubeDeformation(-0.2F))
                        .texOffs(48, 112).addBox(-1.2F, 3.2F, -2.8F, 1F, 1F, 1F, new CubeDeformation(-0.15F)),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_frozen",
                CubeListBuilder.create()
                        .texOffs(106, 105).addBox(-3.2F, 1.8F, -5F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(32, 101).addBox(-2.4F, 1.8F, -2.6F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(36, 101).addBox(2.4F, 1.8F, -4F, 1F, 3F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(110, 105).addBox(1.9F, 1.8F, -1F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(114, 105).addBox(-1.6F, 1.8F, -0.4F, 1F, 2F, 1F, new CubeDeformation(-0.05F))
                        .texOffs(0, 109).addBox(-2F, -6.6F, -0.4F, 4F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        jaw.addOrReplaceChild("mark_frozen_beard",
                CubeListBuilder.create()
                        .texOffs(40, 101).addBox(-1.5F, 0F, -1F, 3F, 2F, 2F)
                        .texOffs(50, 101).addBox(-1.6F, 1.8F, -0.8F, 1F, 3F, 1F)
                        .texOffs(68, 75).addBox(-0.4F, 1.8F, -0.9F, 1F, 5F, 1F)
                        .texOffs(118, 105).addBox(0.8F, 1.8F, -0.6F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, -1F));
        legFrontLeft.addOrReplaceChild("mark_mauled_front_left",
                CubeListBuilder.create()
                        .texOffs(72, 75).addBox(-1.5F, 1.1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(54, 101).addBox(1.2F, 0.4F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legFrontRight.addOrReplaceChild("mark_mauled_front_right",
                CubeListBuilder.create()
                        .texOffs(12, 62).addBox(-1.5F, 0.1F, -1.5F, 3F, 4F, 3F)
                        .texOffs(60, 101).addBox(-2.2F, -0.6F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legBackLeft.addOrReplaceChild("mark_mauled_back_left",
                CubeListBuilder.create()
                        .texOffs(24, 62).addBox(-1.5F, 0.1F, -1.5F, 3F, 4F, 3F)
                        .texOffs(66, 101).addBox(1.2F, -0.6F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        legBackRight.addOrReplaceChild("mark_mauled_back_right",
                CubeListBuilder.create()
                        .texOffs(84, 75).addBox(-1.5F, 1.1F, -1.5F, 3F, 3F, 3F)
                        .texOffs(72, 101).addBox(-2.2F, 0.4F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        trunk.addOrReplaceChild("mark_chesed",
                CubeListBuilder.create()
                        .texOffs(78, 101).addBox(-2.6F, -6.8F, -0.4F, 4F, 2F, 2F)
                        .texOffs(90, 101).addBox(1.4F, -5.4F, -8F, 3F, 2F, 2F)
                        .texOffs(36, 92).addBox(-4.8F, -2F, -8.4F, 2F, 3F, 2F)
                        .texOffs(44, 92).addBox(3.4F, -0.6F, -0.8F, 2F, 3F, 2F)
                        .texOffs(96, 75).addBox(-4.8F, 0F, -3.4F, 1F, 3F, 3F)
                        .texOffs(122, 105).addBox(-1.2F, -8.4F, 0.2F, 1F, 2F, 1F)
                        .texOffs(12, 109).addBox(-1.7F, -9.2F, -0.3F, 2F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cloud = root.addOrReplaceChild("cloud",
                CubeListBuilder.create()
                        .texOffs(36, 62).addBox(-4F, -2F, -2.5F, 8F, 2F, 5F)
                        .texOffs(104, 75).addBox(-2.5F, -3.5F, -2F, 5F, 2F, 4F)
                        .texOffs(100, 101).addBox(-5F, -1.4F, -1.5F, 10F, 1F, 3F)
                        .texOffs(20, 109).addBox(0.4F, -4.2F, -0.8F, 2F, 1F, 2F),
                PartPose.offset(0F, 3.5F, 3F));
        cloud.addOrReplaceChild("cloud_rain",
                CubeListBuilder.create()
                        .texOffs(124, 0).addBox(-3.6F, 0F, -1.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(124, 28).addBox(-1.4F, 0F, 0.8F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(124, 55).addBox(0.6F, 0F, -1.4F, 1F, 6F, 1F, new CubeDeformation(-0.28F))
                        .texOffs(62, 62).addBox(2.6F, 0F, 0.6F, 1F, 6F, 1F, new CubeDeformation(-0.28F)),
                PartPose.offset(0F, 0.4F, 0F));
        head.addOrReplaceChild("mark_chokmah",
                CubeListBuilder.create()
                        .texOffs(0, 81).addBox(-2F, -2.5F, -0.7F, 4F, 5F, 1F),
                PartPose.offset(0F, -5F, -5.4F));
        PartDefinition hornsOld = head.addOrReplaceChild("horns_old",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.2F));
        PartDefinition oldHornLeft = hornsOld.addOrReplaceChild("old_horn_left",
                CubeListBuilder.create()
                        .texOffs(66, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(1.7F, 0.6F, 0F, -0.48869F, 0F, 0.24435F));
        PartDefinition oldHorn1Left = oldHornLeft.addOrReplaceChild("old_horn_1_left",
                CubeListBuilder.create()
                        .texOffs(78, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, 0.087266F));
        PartDefinition oldHorn2Left = oldHorn1Left.addOrReplaceChild("old_horn_2_left",
                CubeListBuilder.create()
                        .texOffs(10, 81).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        PartDefinition oldHorn3Left = oldHorn2Left.addOrReplaceChild("old_horn_3_left",
                CubeListBuilder.create()
                        .texOffs(18, 81).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, 0.087266F));
        oldHorn3Left.addOrReplaceChild("old_horn_4_left",
                CubeListBuilder.create()
                        .texOffs(52, 92).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.27925F, 0F, 0.087266F));
        PartDefinition oldHornRight = hornsOld.addOrReplaceChild("old_horn_right",
                CubeListBuilder.create()
                        .texOffs(90, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(-1.7F, 0.6F, 0F, -0.48869F, 0F, -0.24435F));
        PartDefinition oldHorn1Right = oldHornRight.addOrReplaceChild("old_horn_1_right",
                CubeListBuilder.create()
                        .texOffs(102, 62).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.31416F, 0F, -0.087266F));
        PartDefinition oldHorn2Right = oldHorn1Right.addOrReplaceChild("old_horn_2_right",
                CubeListBuilder.create()
                        .texOffs(26, 81).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        oldHorn2Right.addOrReplaceChild("old_horn_3_right",
                CubeListBuilder.create()
                        .texOffs(34, 81).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, -0.34907F, 0F, -0.087266F));
        trunk.addOrReplaceChild("bell",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-3.5F, -0.5F, -0.6F, 7F, 1F, 3F, new CubeDeformation(0.1F))
                        .texOffs(52, 112).addBox(-0.5F, 0.4F, -0.9F, 1F, 1F, 1F)
                        .texOffs(56, 92).addBox(-1.5F, 1.2F, -1.9F, 3F, 2F, 3F)
                        .texOffs(68, 92).addBox(-2F, 3F, -2.4F, 4F, 1F, 4F)
                        .texOffs(56, 112).addBox(-0.5F, 3.8F, -0.9F, 1F, 1F, 1F),
                PartPose.offset(0F, -2.4F, -8.6F));
        jaw.addOrReplaceChild("beard_old",
                CubeListBuilder.create()
                        .texOffs(42, 81).addBox(-1.5F, 0F, -1F, 3F, 4F, 2F)
                        .texOffs(84, 92).addBox(-1F, 3F, -0.6F, 2F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0.8F, -1.2F, -0.13963F, 0F, 0F));
        head.addOrReplaceChild("brows_old",
                CubeListBuilder.create()
                        .texOffs(28, 109).addBox(1F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(20, 105).addBox(3.6F, -0.1F, -0.6F, 1F, 2F, 2F)
                        .texOffs(40, 109).addBox(-4.6F, -0.6F, -0.8F, 4F, 1F, 2F)
                        .texOffs(26, 105).addBox(-4.6F, -0.1F, -0.6F, 1F, 2F, 2F),
                PartPose.offset(0F, -4F, -5.4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
