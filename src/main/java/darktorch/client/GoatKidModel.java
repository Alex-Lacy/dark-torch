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
                        .texOffs(0, 28).addBox(-2.5F, -5.8F, -7.2F, 5F, 1F, 8F, new CubeDeformation(0.05F))
                        .texOffs(0, 45).addBox(-2.5F, -4F, 0.6F, 5F, 5F, 1F, new CubeDeformation(0.05F))
                        .texOffs(16, 37).addBox(-3F, -4.2F, -8.8F, 6F, 5F, 2F, new CubeDeformation(0.05F))
                        .texOffs(32, 37).addBox(-3F, 1.4F, -6.6F, 6F, 1F, 6F, new CubeDeformation(0.05F)),
                PartPose.offset(0F, -6F, 3.5F));
        trunk.addOrReplaceChild("blanket",
                CubeListBuilder.create()
                        .texOffs(26, 16).addBox(-4F, -6F, -3F, 8F, 5F, 6F, new CubeDeformation(0.3F)),
                PartPose.offset(0F, 0F, -3.5F));
        PartDefinition tail = trunk.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(76, 45).addBox(-1F, -3F, -0.4F, 2F, 3F, 2F, new CubeDeformation(0.05F)),
                PartPose.offsetAndRotation(0F, -3.6F, 1F, -0.55851F, 0F, 0F));
        PartDefinition legFrontLeft = trunk.addOrReplaceChild("leg_front_left",
                CubeListBuilder.create()
                        .texOffs(118, 0).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, 1F, -6.4F));
        PartDefinition legFrontRight = trunk.addOrReplaceChild("leg_front_right",
                CubeListBuilder.create()
                        .texOffs(118, 28).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, 1F, -6.4F));
        PartDefinition legBackLeft = body.addOrReplaceChild("leg_back_left",
                CubeListBuilder.create()
                        .texOffs(56, 37).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(2.2F, -5F, 3F));
        PartDefinition legBackRight = body.addOrReplaceChild("leg_back_right",
                CubeListBuilder.create()
                        .texOffs(64, 37).addBox(-1F, 0F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2.2F, -5F, 3F));
        PartDefinition head = trunk.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4F, -5F, -5F, 8F, 6F, 6F)
                        .texOffs(84, 45).addBox(-1.5F, -5.9F, -5.5F, 3F, 3F, 2F, new CubeDeformation(0.05F))
                        .texOffs(0, 56).addBox(-3F, -5.6F, -1.2F, 6F, 1F, 3F, new CubeDeformation(0.05F))
                        .texOffs(94, 45).addBox(-2F, -0.9F, -7.2F, 4F, 2F, 3F),
                PartPose.offset(0F, -4F, -7.5F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(18, 56).addBox(-1.5F, 0.05F, -2.2F, 3F, 1F, 3F),
                PartPose.offset(0F, 1F, -4.6F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(118, 51).addBox(-1F, -0.2F, -2.4F, 2F, 1F, 3F),
                PartPose.offset(0F, 0.4F, -4.6F));
        PartDefinition earLeft = head.addOrReplaceChild("ear_left",
                CubeListBuilder.create()
                        .texOffs(30, 56).addBox(0F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(3.7F, -3.4F, -1.4F, 0F, 0.20944F, 0.069813F));
        PartDefinition earRight = head.addOrReplaceChild("ear_right",
                CubeListBuilder.create()
                        .texOffs(40, 56).addBox(-4F, -1.2F, -0.5F, 4F, 3F, 1F),
                PartPose.offsetAndRotation(-3.7F, -3.4F, -1.4F, 0F, -0.20944F, -0.069813F));
        earLeft.addOrReplaceChild("ear_tip_left",
                CubeListBuilder.create()
                        .texOffs(50, 56).addBox(0F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(3.8F, -1.2F, 0F, 0F, 0F, 0.66323F));
        earRight.addOrReplaceChild("ear_tip_right",
                CubeListBuilder.create()
                        .texOffs(60, 56).addBox(-4F, 0F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(-3.8F, -1.2F, 0F, 0F, 0F, -0.66323F));
        PartDefinition eyeLeft = head.addOrReplaceChild("eye_left",
                CubeListBuilder.create()
                        .texOffs(12, 45).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(2.6F, -1.9F, -4F));
        PartDefinition eyeRight = head.addOrReplaceChild("eye_right",
                CubeListBuilder.create()
                        .texOffs(22, 45).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F),
                PartPose.offset(-2.6F, -1.9F, -4F));
        head.addOrReplaceChild("lid_left",
                CubeListBuilder.create()
                        .texOffs(32, 45).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("lid_right",
                CubeListBuilder.create()
                        .texOffs(42, 45).addBox(-1.5F, -2F, -1.4F, 3F, 4F, 2F, new CubeDeformation(0.12F)),
                PartPose.offset(-2.2F, -1.9F, -2.8F));
        head.addOrReplaceChild("horns_buds",
                CubeListBuilder.create()
                        .texOffs(70, 56).addBox(0.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(78, 56).addBox(-2.6F, -1.9F, -1F, 2F, 2F, 2F)
                        .texOffs(60, 60).addBox(1.2F, -2.9F, -0.2F, 1F, 1F, 1F)
                        .texOffs(64, 60).addBox(-2.2F, -2.9F, -0.2F, 1F, 1F, 1F),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition hornsGrown = head.addOrReplaceChild("horns_grown",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition grownLeft = hornsGrown.addOrReplaceChild("grown_left",
                CubeListBuilder.create()
                        .texOffs(108, 45).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, -0.17453F, 0F, 0.17453F));
        PartDefinition grownRight = hornsGrown.addOrReplaceChild("grown_right",
                CubeListBuilder.create()
                        .texOffs(116, 45).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, -0.17453F, 0F, -0.17453F));
        PartDefinition grownBendLeft = grownLeft.addOrReplaceChild("grown_bend_left",
                CubeListBuilder.create()
                        .texOffs(0, 51).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, 0.13963F));
        PartDefinition grownBendRight = grownRight.addOrReplaceChild("grown_bend_right",
                CubeListBuilder.create()
                        .texOffs(8, 51).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(-0.15F)),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.66323F, 0F, -0.13963F));
        grownBendLeft.addOrReplaceChild("grown_tip_left",
                CubeListBuilder.create()
                        .texOffs(86, 56).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, 0.13963F));
        grownBendRight.addOrReplaceChild("grown_tip_right",
                CubeListBuilder.create()
                        .texOffs(90, 56).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.6F, 0F, -0.73304F, 0F, -0.13963F));
        PartDefinition markStruck = head.addOrReplaceChild("mark_struck",
                CubeListBuilder.create(),
                PartPose.offset(0F, -5F, -2.4F));
        PartDefinition struckLeft = markStruck.addOrReplaceChild("struck_left",
                CubeListBuilder.create()
                        .texOffs(52, 45).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(1.6F, 0.2F, 0F, 0F, 0F, 0.41888F));
        PartDefinition struckRight = markStruck.addOrReplaceChild("struck_right",
                CubeListBuilder.create()
                        .texOffs(60, 45).addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-1.6F, 0.2F, 0F, 0F, 0F, -0.41888F));
        struckLeft.addOrReplaceChild("struck_up_left",
                CubeListBuilder.create()
                        .texOffs(68, 45).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(36, 60).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, -0.59341F));
        struckRight.addOrReplaceChild("struck_up_right",
                CubeListBuilder.create()
                        .texOffs(72, 45).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F)
                        .texOffs(40, 60).addBox(-0.5F, -6.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0F, -3.6F, 0F, 0F, 0F, 0.59341F));
        struckLeft.addOrReplaceChild("struck_out_left",
                CubeListBuilder.create()
                        .texOffs(124, 45).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(44, 60).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.4F, -2.6F, 0F, 0F, 0F, 0.80285F));
        struckRight.addOrReplaceChild("struck_out_right",
                CubeListBuilder.create()
                        .texOffs(16, 51).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F)
                        .texOffs(48, 60).addBox(-0.5F, -5.6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(-0.4F, -2.6F, 0F, 0F, 0F, -0.80285F));
        head.addOrReplaceChild("mark_shot",
                CubeListBuilder.create()
                        .texOffs(68, 60).addBox(-6.5F, -0.5F, -0.5F, 13F, 1F, 1F)
                        .texOffs(94, 56).addBox(-8F, -1.5F, 0F, 4F, 3F, 1F)
                        .texOffs(104, 56).addBox(-8F, 0F, -1.5F, 4F, 1F, 3F)
                        .texOffs(118, 56).addBox(6F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-1.6F, -6.2F, -2.4F, 0F, -0.45379F, 0.24435F));
        PartDefinition thread = head.addOrReplaceChild("thread",
                CubeListBuilder.create()
                        .texOffs(52, 60).addBox(-1F, -0.6F, -1F, 2F, 1F, 2F, new CubeDeformation(0.32F))
                        .texOffs(96, 60).addBox(1.1F, -0.9F, -0.4F, 2F, 1F, 1F),
                PartPose.offset(1.6F, -5.2F, -2.4F));
        PartDefinition threadEnd = thread.addOrReplaceChild("thread_end",
                CubeListBuilder.create()
                        .texOffs(0, 60).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2.75F, 0F, 0.17F, 0F, 0F, -0.24435F));
        threadEnd.addOrReplaceChild("bead",
                CubeListBuilder.create()
                        .texOffs(4, 60).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0.1F, 2F, 0F));
        trunk.addOrReplaceChild("mark_blasted",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-5F, -7F, -9.6F, 10F, 9F, 3F)
                        .texOffs(46, 28).addBox(-6F, -5.6F, -9F, 12F, 6F, 2F)
                        .texOffs(0, 16).addBox(-5F, -7F, -0.4F, 10F, 9F, 3F)
                        .texOffs(74, 28).addBox(-6F, -5.6F, 0F, 12F, 6F, 2F)
                        .texOffs(26, 28).addBox(-4F, -5.6F, 2F, 8F, 7F, 2F)
                        .texOffs(54, 16).addBox(-4.6F, -0.4F, -6.8F, 9F, 3F, 7F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("mark_blasted_head",
                CubeListBuilder.create()
                        .texOffs(86, 16).addBox(-4.5F, -3.4F, -1.2F, 9F, 6F, 4F)
                        .texOffs(20, 51).addBox(-3F, -4.8F, -0.8F, 6F, 2F, 3F)
                        .texOffs(72, 37).addBox(-5.3F, -2F, -0.6F, 11F, 4F, 3F),
                PartPose.offset(0F, -5F, 0F));
        tail.addOrReplaceChild("mark_blasted_tail",
                CubeListBuilder.create()
                        .texOffs(112, 16).addBox(-2F, -2.4F, -2F, 4F, 4F, 4F),
                PartPose.offset(0F, -2F, 0.6F));
        legFrontLeft.addOrReplaceChild("mark_fell_front_left",
                CubeListBuilder.create()
                        .texOffs(38, 51).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F)
                        .texOffs(50, 51).addBox(1.3F, -0.8F, 0F, 1F, 2F, 3F)
                        .texOffs(12, 60).addBox(1.4F, -1.8F, 1.8F, 1F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        legFrontRight.addOrReplaceChild("mark_fell_front_right",
                CubeListBuilder.create()
                        .texOffs(58, 51).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F)
                        .texOffs(70, 51).addBox(-2.3F, -0.8F, 0F, 1F, 2F, 3F)
                        .texOffs(18, 60).addBox(-2.4F, -1.8F, 1.8F, 1F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        legBackLeft.addOrReplaceChild("mark_fell_back_left",
                CubeListBuilder.create()
                        .texOffs(78, 51).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F)
                        .texOffs(90, 51).addBox(1.3F, -0.8F, 0F, 1F, 2F, 3F)
                        .texOffs(24, 60).addBox(1.4F, -1.8F, 1.8F, 1F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        legBackRight.addOrReplaceChild("mark_fell_back_right",
                CubeListBuilder.create()
                        .texOffs(98, 51).addBox(-1.5F, 0F, -1.5F, 3F, 2F, 3F)
                        .texOffs(110, 51).addBox(-2.3F, -0.8F, 0F, 1F, 2F, 3F)
                        .texOffs(30, 60).addBox(-2.4F, -1.8F, 1.8F, 1F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        eyeLeft.addOrReplaceChild("mark_dark_left",
                CubeListBuilder.create()
                        .texOffs(100, 37).addBox(-1.2F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeLeft.addOrReplaceChild("mark_poisoned_left",
                CubeListBuilder.create()
                        .texOffs(102, 28).addBox(-2F, -2.8F, -2F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_dark_right",
                CubeListBuilder.create()
                        .texOffs(114, 37).addBox(-2.8F, -2.2F, -2F, 4F, 4F, 3F),
                PartPose.offset(0F, 0F, 0F));
        eyeRight.addOrReplaceChild("mark_poisoned_right",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-3F, -2.8F, -2F, 5F, 5F, 3F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
