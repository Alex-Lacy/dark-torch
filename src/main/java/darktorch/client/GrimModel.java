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

/** It walks the graves, and then it walks with you. */
public class GrimModel extends EntityModel<LivingEntityRenderState> {
    public GrimModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));

        PartDefinition trunk = body.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -5.0F, -9.5F, 10.0F, 13.0F, 11.0F)
                .texOffs(42, 0).addBox(-4.0F, -4.4F, -0.5F, 8.0F, 10.0F, 11.0F)
                .texOffs(182, 60).addBox(-3.5F, -5.6F, 4.0F, 7.0F, 3.0F, 6.0F), PartPose.offset(0F, -20F, 0F));

        PartDefinition moss60_r1 = trunk.addOrReplaceChild("moss60_r1", CubeListBuilder.create()
                .texOffs(162, 60).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(-4.3F, -6.7F, 2.0F, 0.1222F, 0.0F, 0.1571F));

        PartDefinition slate59_r1 = trunk.addOrReplaceChild("slate59_r1", CubeListBuilder.create()
                .texOffs(152, 60).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-1.4F, -11.55F, -2.35F, 0.3665F, 0.0F, -0.192F));

        PartDefinition slate58_r1 = trunk.addOrReplaceChild("slate58_r1", CubeListBuilder.create()
                .texOffs(138, 60).addBox(-2.5F, 0.0F, -1.0F, 5.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-1.0F, -10.55F, -2.0F, 0.3665F, 0.0F, -0.192F));

        PartDefinition moss57_r1 = trunk.addOrReplaceChild("moss57_r1", CubeListBuilder.create()
                .texOffs(114, 60).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(3.7F, -7.0F, -4.0F, -0.1571F, 0.0F, -0.2094F));

        PartDefinition moss56_r1 = trunk.addOrReplaceChild("moss56_r1", CubeListBuilder.create()
                .texOffs(74, 60).addBox(-4.0F, 0.0F, -6.0F, 8.0F, 2.0F, 12.0F), PartPose.offsetAndRotation(-0.7F, -8.6F, -3.0F, -0.1222F, 0.0F, 0.0F));

        PartDefinition earth55_r1 = trunk.addOrReplaceChild("earth55_r1", CubeListBuilder.create()
                .texOffs(28, 60).addBox(-4.5F, 0.0F, -7.0F, 9.0F, 5.0F, 14.0F), PartPose.offsetAndRotation(0.12F, -7.52F, -2.0F, -0.1047F, 0.0F, 0.0F));

        PartDefinition root44_r1 = trunk.addOrReplaceChild("root44_r1", CubeListBuilder.create()
                .texOffs(138, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(4.38F, 3.35F, 3.4771F, 0.4014F, 0.0F, 0.0873F));

        PartDefinition root43_r1 = trunk.addOrReplaceChild("root43_r1", CubeListBuilder.create()
                .texOffs(132, 42).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(4.0F, -2.0F, 4.0F, -0.0873F, 0.0F, -0.0698F));

        PartDefinition root42_r1 = trunk.addOrReplaceChild("root42_r1", CubeListBuilder.create()
                .texOffs(128, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(5.38F, 2.35F, 2.8567F, 0.1571F, 0.0F, 0.0873F));

        PartDefinition root41_r1 = trunk.addOrReplaceChild("root41_r1", CubeListBuilder.create()
                .texOffs(122, 42).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -3.0F, -1.0F, 0.6981F, 0.0F, -0.0698F));

        PartDefinition root40_r1 = trunk.addOrReplaceChild("root40_r1", CubeListBuilder.create()
                .texOffs(118, 42).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(5.38F, 1.35F, -4.1459F, -0.5411F, 0.0F, 0.0873F));

        PartDefinition root39_r1 = trunk.addOrReplaceChild("root39_r1", CubeListBuilder.create()
                .texOffs(112, 42).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(5.0F, -4.0F, -6.0F, 0.3142F, 0.0F, -0.0698F));

        PartDefinition root23_r1 = trunk.addOrReplaceChild("root23_r1", CubeListBuilder.create()
                .texOffs(164, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(-4.38F, 3.35F, 2.6503F, 0.4014F, 0.0F, -0.0873F));

        PartDefinition root22_r1 = trunk.addOrReplaceChild("root22_r1", CubeListBuilder.create()
                .texOffs(158, 24).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, -2.0F, 4.0F, -0.2269F, 0.0F, 0.0698F));

        PartDefinition root21_r1 = trunk.addOrReplaceChild("root21_r1", CubeListBuilder.create()
                .texOffs(154, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-5.38F, 2.35F, 2.1795F, 0.1571F, 0.0F, -0.0873F));

        PartDefinition root20_r1 = trunk.addOrReplaceChild("root20_r1", CubeListBuilder.create()
                .texOffs(148, 24).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -3.0F, -1.0F, 0.5585F, 0.0F, 0.0698F));

        PartDefinition root19_r1 = trunk.addOrReplaceChild("root19_r1", CubeListBuilder.create()
                .texOffs(144, 24).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(-5.38F, 1.35F, -4.9581F, -0.5411F, 0.0F, -0.0873F));

        PartDefinition root18_r1 = trunk.addOrReplaceChild("root18_r1", CubeListBuilder.create()
                .texOffs(138, 24).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, -4.0F, -6.0F, 0.1745F, 0.0F, 0.0698F));

        PartDefinition ridge2_r1 = trunk.addOrReplaceChild("ridge2_r1", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.5F, 0.0F, -5.5F, 7.0F, 3.0F, 11.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -4.0F, -0.0698F, 0.0F, 0.0F));

        // One small candle on the stones, so its things can be found from far off.
        trunk.addOrReplaceChild("candle", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(10, 90).addBox(-0.5F, -5.25F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.6F, -11.2F, -2.0F));

        PartDefinition fungus = trunk.addOrReplaceChild("fungus", CubeListBuilder.create(), PartPose.offset(5F, 0F, -5F));

        PartDefinition neck = trunk.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(116, 0).addBox(-4.5F, -4.6F, -4.5F, 9.0F, 11.0F, 7.0F)
                .texOffs(148, 0).addBox(-3.0F, -3.5F, -8.5F, 6.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0F, -2.5F, -7.5F, -0.10472F, 0F, 0F));

        PartDefinition rope = neck.addOrReplaceChild("rope", CubeListBuilder.create()
                .texOffs(174, 0).addBox(-3.5F, -4.0F, -0.5F, 7.0F, 8.0F, 1.0F)
                .texOffs(190, 0).addBox(-1.0F, 3.5F, -1.3F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, -6F, -0.20944F, 0F, 0F));

        PartDefinition cord7_r1 = rope.addOrReplaceChild("cord7_r1", CubeListBuilder.create()
                .texOffs(198, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, -0.5F, 0.1047F, 0.0F, 0.2443F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(202, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(0, 24).addBox(-3.0F, -4.7F, -4.8F, 6.0F, 2.0F, 6.0F)
                .texOffs(24, 24).addBox(-2.0F, -1.0F, -12.3F, 4.0F, 3.0F, 7.0F)
                .texOffs(46, 24).addBox(-1.5F, -1.55F, -13.3F, 3.0F, 2.0F, 2.0F)
                .texOffs(88, 24).addBox(-2.45F, 0.26F, -12.12F, 1.0F, 2.0F, 6.0F)
                .texOffs(62, 42).addBox(1.45F, 0.26F, -12.12F, 1.0F, 2.0F, 6.0F)
                .texOffs(208, 60).addBox(-3.85F, -5.3F, -4.5F, 4.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0F, -1.5F, -8F, 0.20944F, 0F, 0F));

        PartDefinition cheek36_r1 = head.addOrReplaceChild("cheek36_r1", CubeListBuilder.create()
                .texOffs(76, 42).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.14F, -0.2F, -4.6F, 0.2094F, 0.0F, -0.1222F));

        PartDefinition brow34_r1 = head.addOrReplaceChild("brow34_r1", CubeListBuilder.create()
                .texOffs(52, 42).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(2.65F, -3.35F, -5.85F, 0.0F, 0.0F, 0.1396F));

        PartDefinition cheek15_r1 = head.addOrReplaceChild("cheek15_r1", CubeListBuilder.create()
                .texOffs(102, 24).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.14F, -0.2F, -4.6F, 0.2094F, 0.0F, 0.1222F));

        PartDefinition brow13_r1 = head.addOrReplaceChild("brow13_r1", CubeListBuilder.create()
                .texOffs(78, 24).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-2.65F, -3.35F, -5.85F, 0.0F, 0.0F, -0.1396F));

        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(56, 24).addBox(-1.5F, -0.09F, -7.6F, 3.0F, 1.0F, 8.0F), PartPose.offset(0F, 2F, -4F));

        PartDefinition ear_left = head.addOrReplaceChild("ear_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3.2F, -4F, -2.6F, 0.069813F, 0F, -0.34907F));

        PartDefinition silk38_r1 = ear_left.addOrReplaceChild("silk38_r1", CubeListBuilder.create()
                .texOffs(100, 42).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(1.7F, 4.0F, 2.0F, 0.5934F, 0.0F, 0.2094F));

        PartDefinition ear37_r1 = ear_left.addOrReplaceChild("ear37_r1", CubeListBuilder.create()
                .texOffs(86, 42).addBox(-1.0F, 0.0F, -2.5F, 2.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(1.02F, 0.2F, 0.0F, 0.4887F, 0.0F, -0.0524F));

        PartDefinition ear_right = head.addOrReplaceChild("ear_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.2F, -4F, -2.6F, 0.069813F, 0F, 0.34907F));

        PartDefinition silk17_r1 = ear_right.addOrReplaceChild("silk17_r1", CubeListBuilder.create()
                .texOffs(126, 24).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-1.7F, 4.0F, 2.0F, 0.5934F, 0.0F, -0.2094F));

        PartDefinition ear16_r1 = ear_right.addOrReplaceChild("ear16_r1", CubeListBuilder.create()
                .texOffs(112, 24).addBox(-1.0F, 0.0F, -2.5F, 2.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(-1.02F, 0.2F, 0.0F, 0.4887F, 0.0F, 0.0524F));

        PartDefinition leg_front_left = trunk.addOrReplaceChild("leg_front_left", CubeListBuilder.create()
                .texOffs(142, 42).addBox(-1.26F, -3.8F, -2.0F, 3.0F, 12.0F, 4.0F), PartPose.offset(2.7F, 3F, -6F));

        PartDefinition feather46_r1 = leg_front_left.addOrReplaceChild("feather46_r1", CubeListBuilder.create()
                .texOffs(156, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.36F, 1.0F, 1.6F, 0.2094F, 0.0F, 0.0F));

        PartDefinition shin_front_left = leg_front_left.addOrReplaceChild("shin_front_left", CubeListBuilder.create()
                .texOffs(168, 42).addBox(-1.35F, -0.65F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(0F, 7.8F, 0F));

        PartDefinition paw_front_left = shin_front_left.addOrReplaceChild("paw_front_left", CubeListBuilder.create()
                .texOffs(180, 42).addBox(-1.82F, 0.0F, -3.02F, 4.0F, 2.0F, 5.0F)
                .texOffs(198, 42).addBox(-1.36F, 0.9F, -4.0F, 3.0F, 1.0F, 2.0F), PartPose.offset(0F, 7.2F, 0F));

        PartDefinition leg_back_left = trunk.addOrReplaceChild("leg_back_left", CubeListBuilder.create()
                .texOffs(208, 42).addBox(-1.76F, -3.8F, -3.0F, 4.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(2.7F, 3F, 7F, -0.24435F, 0F, 0F));

        PartDefinition feather51_r1 = leg_back_left.addOrReplaceChild("feather51_r1", CubeListBuilder.create()
                .texOffs(228, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.36F, 1.0F, 1.6F, 0.2094F, 0.0F, 0.0F));

        PartDefinition shin_back_left = leg_back_left.addOrReplaceChild("shin_back_left", CubeListBuilder.create()
                .texOffs(240, 42).addBox(-1.35F, -0.65F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));

        PartDefinition paw_back_left = shin_back_left.addOrReplaceChild("paw_back_left", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-1.82F, 0.0F, -3.02F, 4.0F, 2.0F, 5.0F)
                .texOffs(18, 60).addBox(-1.36F, 0.9F, -4.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));

        PartDefinition leg_front_right = trunk.addOrReplaceChild("leg_front_right", CubeListBuilder.create()
                .texOffs(168, 24).addBox(-1.74F, -3.8F, -2.0F, 3.0F, 12.0F, 4.0F), PartPose.offset(-2.7F, 3F, -6F));

        PartDefinition feather25_r1 = leg_front_right.addOrReplaceChild("feather25_r1", CubeListBuilder.create()
                .texOffs(182, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(-0.36F, 1.0F, 1.6F, 0.2094F, 0.0F, 0.0F));

        PartDefinition shin_front_right = leg_front_right.addOrReplaceChild("shin_front_right", CubeListBuilder.create()
                .texOffs(194, 24).addBox(-1.65F, -0.65F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(0F, 7.8F, 0F));

        PartDefinition paw_front_right = shin_front_right.addOrReplaceChild("paw_front_right", CubeListBuilder.create()
                .texOffs(206, 24).addBox(-2.18F, 0.0F, -3.02F, 4.0F, 2.0F, 5.0F)
                .texOffs(224, 24).addBox(-1.64F, 0.9F, -4.0F, 3.0F, 1.0F, 2.0F), PartPose.offset(0F, 7.2F, 0F));

        PartDefinition leg_back_right = trunk.addOrReplaceChild("leg_back_right", CubeListBuilder.create()
                .texOffs(234, 24).addBox(-2.24F, -3.8F, -3.0F, 4.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(-2.7F, 3F, 7F, -0.24435F, 0F, 0F));

        PartDefinition feather30_r1 = leg_back_right.addOrReplaceChild("feather30_r1", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(-0.36F, 1.0F, 1.6F, 0.2094F, 0.0F, 0.0F));

        PartDefinition shin_back_right = leg_back_right.addOrReplaceChild("shin_back_right", CubeListBuilder.create()
                .texOffs(12, 42).addBox(-1.65F, -0.65F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0F, 7.8F, 0F, 0.5236F, 0F, 0F));

        PartDefinition paw_back_right = shin_back_right.addOrReplaceChild("paw_back_right", CubeListBuilder.create()
                .texOffs(24, 42).addBox(-2.18F, 0.0F, -3.02F, 4.0F, 2.0F, 5.0F)
                .texOffs(42, 42).addBox(-1.64F, 0.9F, -4.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0F, 7.2F, 0F, -0.27925F, 0F, 0F));

        PartDefinition tail = trunk.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(226, 60).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0F, -3F, 9.5F, 0.59341F, 0F, 0F));

        PartDefinition tail_tip = tail.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(240, 60).addBox(-1.36F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0F, 8.5F, 0F, 0.27925F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
