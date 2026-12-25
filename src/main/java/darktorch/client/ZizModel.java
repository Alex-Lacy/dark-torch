package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ZizModel extends EntityModel<LivingEntityRenderState> {
    public ZizModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Lift carries the feet. The body can pitch independently over planted toes.
        PartDefinition flight = root.addOrReplaceChild("flight", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));

        PartDefinition body = flight.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7F, -7F, -7F, 14F, 14F, 18F)
                .texOffs(64, 0).addBox(-5.5F, -5F, 9F, 11F, 10F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));

        body.addOrReplaceChild("breast", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-7.5F, -5F, -6F, 15F, 14F, 11F)
                .texOffs(152, 0).addBox(-5F, 4F, -7F, 10F, 7F, 7F),
                PartPose.offsetAndRotation(0F, -2F, -5F, -0.20944F, 0F, 0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(186, 0).addBox(-6F, -7F, -5F, 12F, 11F, 11F)
                .texOffs(232, 0).addBox(-4.5F, -4F, -6F, 9F, 10F, 6F),
                PartPose.offsetAndRotation(0F, -6.5F, -6F, -0.20944F, 0F, 0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(262, 0).addBox(-5F, -5F, -6F, 10F, 10F, 11F)
                .texOffs(304, 0).addBox(-4F, -4.15F, 4F, 8F, 9F, 5F)
                .texOffs(330, 0).addBox(-3F, -1F, -11F, 6F, 3F, 6F)
                .texOffs(354, 0).addBox(-2F, 0F, -13F, 4F, 4F, 3F)
                .texOffs(368, 0).addBox(-1.5F, 3F, -12.8F, 3F, 2F, 2F),
                PartPose.offsetAndRotation(0F, -6F, -2F, 0.20944F, 0F, 0F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(378, 0).addBox(-2.5F, -0.1F, -5F, 5F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 2F, -5F, 0F, 0F, 0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(400, 0).addBox(-2.5F, -1F, 0F, 5F, 2F, 18F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0.31416F, 0F, 0F));

        head.addOrReplaceChild("brow_left", CubeListBuilder.create()
                .texOffs(446, 0).addBox(-2F, -1F, -2F, 4F, 2F, 9F),
                PartPose.offsetAndRotation(4F, -2F, -5F, 0.17453F, 0F, -0.20944F));

        neck.addOrReplaceChild("hackle_left", CubeListBuilder.create()
                .texOffs(472, 0).addBox(-2F, -1F, 0F, 4F, 11F, 7F),
                PartPose.offsetAndRotation(4F, -4F, 0F, -0.41888F, 0F, -0.22689F));

        tail.addOrReplaceChild("fan1_left", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.5F, -0.8F, 0F, 5F, 2F, 16F),
                PartPose.offsetAndRotation(1.7F, 0.37F, 0F, 0F, 0.19199F, 0F));

        tail.addOrReplaceChild("fan2_left", CubeListBuilder.create()
                .texOffs(42, 32).addBox(-2.5F, -0.8F, 0F, 5F, 2F, 14F),
                PartPose.offsetAndRotation(3.4F, 0.74F, 0F, 0F, 0.38397F, 0F));

        PartDefinition leg_left = flight.addOrReplaceChild("leg_left", CubeListBuilder.create()
                .texOffs(80, 32).addBox(-3F, -1F, -4F, 6F, 7F, 8F)
                .texOffs(108, 32).addBox(-1.5F, 4F, -2F, 3F, 5F, 4F),
                PartPose.offsetAndRotation(4.15F, 4F, 1F, 0F, 0F, 0F));

        PartDefinition foot_left = leg_left.addOrReplaceChild("foot_left", CubeListBuilder.create()
                .texOffs(122, 32).addBox(-2F, 0F, -3F, 4F, 2F, 6F)
                .texOffs(142, 32).addBox(-1F, 0.1F, 2F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 8F, -1.15F, 0F, 0F, 0F));

        foot_left.addOrReplaceChild("toe0_left", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, -0.13F, -2F, 0F, 0.31416F, 0F));

        foot_left.addOrReplaceChild("toe1_left", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -2F, 0F, 0F, 0F));

        foot_left.addOrReplaceChild("toe2_left", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(1.7F, -0.13F, -2F, 0F, -0.31416F, 0F));

        // Each shoulder swings aft. Span scale models the overlap of closed feathers.
        PartDefinition wing_left = body.addOrReplaceChild("wing_left", CubeListBuilder.create(),
                PartPose.offsetAndRotation(7.5F, -6F, -6F, -1.5708F, -1.5708F, 0F));

        PartDefinition span_left = wing_left.addOrReplaceChild("span_left", CubeListBuilder.create()
                .texOffs(182, 32).addBox(-2F, -3F, -2.35F, 19F, 6F, 11F)
                .texOffs(242, 32).addBox(0.85F, -2F, 6.5F, 16F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F).scaled(0.5F, 1F, .76F));

        span_left.addOrReplaceChild("inner0_left", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(2F, 0F, 8F, 0F, 0.08727F, 0F));

        span_left.addOrReplaceChild("inner1_left", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(6F, 0.23F, 8F, 0F, 0.08727F, 0F));

        span_left.addOrReplaceChild("inner2_left", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(10F, 0.46F, 8F, 0F, 0.08727F, 0F));

        span_left.addOrReplaceChild("inner3_left", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(14F, 0.69F, 8F, 0F, 0.08727F, 0F));

        PartDefinition arm_left = span_left.addOrReplaceChild("arm_left", CubeListBuilder.create()
                .texOffs(356, 32).addBox(-1F, -2.6F, -1.9F, 18F, 5F, 10F)
                .texOffs(412, 32).addBox(-0.15F, -1.8F, 6.55F, 17F, 4F, 7F),
                PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0F));

        span_left.addOrReplaceChild("covert0_left", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(2F, 2.8F, 3F, 0.08727F, 0.24435F, 0F));

        span_left.addOrReplaceChild("covert1_left", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(6.6F, 2.71F, 3F, 0.08727F, 0.24435F, 0F));

        span_left.addOrReplaceChild("covert2_left", CubeListBuilder.create()
                .texOffs(28, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 8F),
                PartPose.offsetAndRotation(11.2F, 2.62F, 3F, 0.08727F, 0.24435F, 0F));

        span_left.addOrReplaceChild("covert3_left", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(15.8F, 2.53F, 3F, 0.08727F, 0.24435F, 0F));

        arm_left.addOrReplaceChild("covert4_left", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(4.4F, 2.44F, 3F, 0.08727F, 0.24435F, 0F));

        arm_left.addOrReplaceChild("covert5_left", CubeListBuilder.create()
                .texOffs(28, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 8F),
                PartPose.offsetAndRotation(9F, 2.35F, 3F, 0.08727F, 0.24435F, 0F));

        arm_left.addOrReplaceChild("covert6_left", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(13.6F, 2.26F, 3F, 0.08727F, 0.24435F, 0F));

        arm_left.addOrReplaceChild("outer0_left", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(2F, 0F, 8F, 0F, 0.13963F, 0F));

        arm_left.addOrReplaceChild("outer1_left", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(6F, 0.3F, 8F, 0F, 0.22689F, 0F));

        arm_left.addOrReplaceChild("outer2_left", CubeListBuilder.create()
                .texOffs(54, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(10F, 0.6F, 8F, 0F, 0.31416F, 0F));

        arm_left.addOrReplaceChild("outer3_left", CubeListBuilder.create()
                .texOffs(84, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(14F, 0.9F, 8F, 0F, 0.40143F, 0F));

        PartDefinition hand_left = arm_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
                .texOffs(112, 50).addBox(-1F, -2F, -1F, 12F, 4F, 12F)
                .texOffs(160, 50).addBox(1F, -1.3F, 8F, 13F, 3F, 7F),
                PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0F));

        hand_left.addOrReplaceChild("blade0_left", CubeListBuilder.create()
                .texOffs(200, 50).addBox(0F, -1F, 0F, 17F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 0F, 0F, 0F, 0.20944F, 0F));

        hand_left.addOrReplaceChild("blade1_left", CubeListBuilder.create()
                .texOffs(240, 50).addBox(0F, -1F, 0F, 19F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 0.29F, 2.42F, 0F, 0.08727F, 0F));

        hand_left.addOrReplaceChild("blade2_left", CubeListBuilder.create()
                .texOffs(200, 50).addBox(0F, -1F, 0F, 17F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 0.58F, 4.84F, 0F, -0.03491F, 0F));

        hand_left.addOrReplaceChild("blade3_left", CubeListBuilder.create()
                .texOffs(284, 50).addBox(0F, -1F, 0F, 15F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 0.87F, 7.26F, 0F, -0.15708F, 0F));

        hand_left.addOrReplaceChild("blade4_left", CubeListBuilder.create()
                .texOffs(320, 50).addBox(0F, -1F, 0F, 13F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 1.16F, 9.68F, 0F, -0.27925F, 0F));

        hand_left.addOrReplaceChild("blade5_left", CubeListBuilder.create()
                .texOffs(352, 50).addBox(0F, -1F, 0F, 11F, 2F, 3F),
                PartPose.offsetAndRotation(6F, 1.45F, 12.1F, 0F, -0.40143F, 0F));

        head.addOrReplaceChild("brow_right", CubeListBuilder.create()
                .texOffs(446, 0).addBox(-2F, -1F, -2F, 4F, 2F, 9F),
                PartPose.offsetAndRotation(-4F, -2F, -5F, 0.17453F, 0F, 0.20944F));

        neck.addOrReplaceChild("hackle_right", CubeListBuilder.create()
                .texOffs(472, 0).addBox(-2F, -1F, 0F, 4F, 11F, 7F),
                PartPose.offsetAndRotation(-4F, -4F, 0F, -0.41888F, 0F, 0.22689F));

        tail.addOrReplaceChild("fan1_right", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.5F, -0.8F, 0F, 5F, 2F, 16F),
                PartPose.offsetAndRotation(-1.7F, 0.37F, 0F, 0F, -0.19199F, 0F));

        tail.addOrReplaceChild("fan2_right", CubeListBuilder.create()
                .texOffs(42, 32).addBox(-2.5F, -0.8F, 0F, 5F, 2F, 14F),
                PartPose.offsetAndRotation(-3.4F, 0.74F, 0F, 0F, -0.38397F, 0F));

        PartDefinition leg_right = flight.addOrReplaceChild("leg_right", CubeListBuilder.create()
                .texOffs(80, 32).addBox(-3F, -1F, -4F, 6F, 7F, 8F)
                .texOffs(108, 32).addBox(-1.5F, 4F, -2F, 3F, 5F, 4F),
                PartPose.offsetAndRotation(-4.15F, 4F, 1F, 0F, 0F, 0F));

        PartDefinition foot_right = leg_right.addOrReplaceChild("foot_right", CubeListBuilder.create()
                .texOffs(122, 32).addBox(-2F, 0F, -3F, 4F, 2F, 6F)
                .texOffs(142, 32).addBox(-1F, 0.1F, 2F, 2F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 8F, -1.15F, 0F, 0F, 0F));

        foot_right.addOrReplaceChild("toe0_right", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(-1.7F, -0.13F, -2F, 0F, 0.31416F, 0F));

        foot_right.addOrReplaceChild("toe1_right", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -2F, 0F, 0F, 0F));

        foot_right.addOrReplaceChild("toe2_right", CubeListBuilder.create()
                .texOffs(152, 32).addBox(-1F, -0.25F, -4F, 2F, 2F, 5F)
                .texOffs(166, 32).addBox(-0.91F, -0.2F, -6F, 2F, 2F, 3F)
                .texOffs(176, 32).addBox(-0.5F, 0F, -7F, 1F, 2F, 2F),
                PartPose.offsetAndRotation(1.7F, -0.13F, -2F, 0F, -0.31416F, 0F));

        PartDefinition wing_right = body.addOrReplaceChild("wing_right", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-7.5F, -6F, -6F, -1.5708F, 1.5708F, 0F));

        PartDefinition span_right = wing_right.addOrReplaceChild("span_right", CubeListBuilder.create()
                .texOffs(182, 32).addBox(-17F, -3F, -2.35F, 19F, 6F, 11F)
                .texOffs(242, 32).addBox(-16.85F, -2F, 6.5F, 16F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F).scaled(0.5F, 1F, .76F));

        span_right.addOrReplaceChild("inner0_right", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(-2F, 0F, 8F, 0F, -0.08727F, 0F));

        span_right.addOrReplaceChild("inner1_right", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(-6F, 0.23F, 8F, 0F, -0.08727F, 0F));

        span_right.addOrReplaceChild("inner2_right", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(-10F, 0.46F, 8F, 0F, -0.08727F, 0F));

        span_right.addOrReplaceChild("inner3_right", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(-14F, 0.69F, 8F, 0F, -0.08727F, 0F));

        PartDefinition arm_right = span_right.addOrReplaceChild("arm_right", CubeListBuilder.create()
                .texOffs(356, 32).addBox(-17F, -2.6F, -1.9F, 18F, 5F, 10F)
                .texOffs(412, 32).addBox(-16.85F, -1.8F, 6.55F, 17F, 4F, 7F),
                PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, 0F));

        span_right.addOrReplaceChild("covert0_right", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(-2F, 2.8F, 3F, 0.08727F, -0.24435F, 0F));

        span_right.addOrReplaceChild("covert1_right", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(-6.6F, 2.71F, 3F, 0.08727F, -0.24435F, 0F));

        span_right.addOrReplaceChild("covert2_right", CubeListBuilder.create()
                .texOffs(28, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 8F),
                PartPose.offsetAndRotation(-11.2F, 2.62F, 3F, 0.08727F, -0.24435F, 0F));

        span_right.addOrReplaceChild("covert3_right", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(-15.8F, 2.53F, 3F, 0.08727F, -0.24435F, 0F));

        arm_right.addOrReplaceChild("covert4_right", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(-4.4F, 2.44F, 3F, 0.08727F, -0.24435F, 0F));

        arm_right.addOrReplaceChild("covert5_right", CubeListBuilder.create()
                .texOffs(28, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 8F),
                PartPose.offsetAndRotation(-9F, 2.35F, 3F, 0.08727F, -0.24435F, 0F));

        arm_right.addOrReplaceChild("covert6_right", CubeListBuilder.create()
                .texOffs(460, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(-13.6F, 2.26F, 3F, 0.08727F, -0.24435F, 0F));

        arm_right.addOrReplaceChild("outer0_right", CubeListBuilder.create()
                .texOffs(290, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 12F),
                PartPose.offsetAndRotation(-2F, 0F, 8F, 0F, -0.13963F, 0F));

        arm_right.addOrReplaceChild("outer1_right", CubeListBuilder.create()
                .texOffs(324, 32).addBox(-2.5F, -1F, 0F, 5F, 2F, 11F),
                PartPose.offsetAndRotation(-6F, 0.3F, 8F, 0F, -0.22689F, 0F));

        arm_right.addOrReplaceChild("outer2_right", CubeListBuilder.create()
                .texOffs(54, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 10F),
                PartPose.offsetAndRotation(-10F, 0.6F, 8F, 0F, -0.31416F, 0F));

        arm_right.addOrReplaceChild("outer3_right", CubeListBuilder.create()
                .texOffs(84, 50).addBox(-2.5F, -1F, 0F, 5F, 2F, 9F),
                PartPose.offsetAndRotation(-14F, 0.9F, 8F, 0F, -0.40143F, 0F));

        PartDefinition hand_right = arm_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
                .texOffs(112, 50).addBox(-11F, -2F, -1F, 12F, 4F, 12F)
                .texOffs(160, 50).addBox(-14F, -1.3F, 8F, 13F, 3F, 7F),
                PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, 0F));

        hand_right.addOrReplaceChild("blade0_right", CubeListBuilder.create().mirror()
                .texOffs(200, 50).addBox(-17F, -1F, 0F, 17F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 0F, 0F, 0F, -0.20944F, 0F));

        hand_right.addOrReplaceChild("blade1_right", CubeListBuilder.create().mirror()
                .texOffs(240, 50).addBox(-19F, -1F, 0F, 19F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 0.29F, 2.42F, 0F, -0.08727F, 0F));

        hand_right.addOrReplaceChild("blade2_right", CubeListBuilder.create().mirror()
                .texOffs(200, 50).addBox(-17F, -1F, 0F, 17F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 0.58F, 4.84F, 0F, 0.03491F, 0F));

        hand_right.addOrReplaceChild("blade3_right", CubeListBuilder.create().mirror()
                .texOffs(284, 50).addBox(-15F, -1F, 0F, 15F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 0.87F, 7.26F, 0F, 0.15708F, 0F));

        hand_right.addOrReplaceChild("blade4_right", CubeListBuilder.create().mirror()
                .texOffs(320, 50).addBox(-13F, -1F, 0F, 13F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 1.16F, 9.68F, 0F, 0.27925F, 0F));

        hand_right.addOrReplaceChild("blade5_right", CubeListBuilder.create().mirror()
                .texOffs(352, 50).addBox(-11F, -1F, 0F, 11F, 2F, 3F),
                PartPose.offsetAndRotation(-6F, 1.45F, 12.1F, 0F, 0.40143F, 0F));

        return LayerDefinition.create(mesh, 512, 512);
    }
}
