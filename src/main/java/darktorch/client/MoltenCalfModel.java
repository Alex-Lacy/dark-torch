package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MoltenCalfModel extends EntityModel<LivingEntityRenderState> {
    public MoltenCalfModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition casting = root.addOrReplaceChild("casting", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition trunk = casting.addOrReplaceChild("trunk", CubeListBuilder.create(),
                PartPose.offset(0.0F, -60.0F, 20.0F));
        PartDefinition body = trunk.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.0F, -15.0F, -23.0F, 30.0F, 27.0F, 48.0F)
                .texOffs(156, 0).addBox(-17.0F, -19.0F, -27.5F, 34.0F, 33.0F, 21.0F)
                .texOffs(386, 0).addBox(-16.0F, -16.0F, 9.0F, 32.0F, 29.0F, 20.0F)
                .texOffs(0, 121).addBox(-10.5F, -20.0F, -19.0F, 21.0F, 7.0F, 36.0F)
                .texOffs(0, 164).addBox(-12.0F, -6.0F, -31.0F, 24.0F, 23.0F, 12.0F),
                PartPose.offset(0.0F, 0.0F, -20.0F));
        PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create()
                .texOffs(266, 0).addBox(-14.5F, -5.0F, -12.5F, 29.0F, 22.0F, 31.0F)
                .texOffs(294, 121).addBox(-11.0F, 3.0F, -11.0F, 22.0F, 17.0F, 24.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));
        PartDefinition runner = body.addOrReplaceChild("runner", CubeListBuilder.create()
                .texOffs(218, 245).addBox(-3.5F, -6.0F, -4.0F, 7.0F, 6.0F, 8.0F)
                .texOffs(274, 245).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 3.0F, 10.0F)
                .texOffs(172, 245).addBox(-2.0F, -5.3F, 3.5F, 4.0F, 5.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, -17.0F, -14.0F, 0.0F, 0.0F, 0.15708F));
        PartDefinition flash = body.addOrReplaceChild("flash", CubeListBuilder.create()
                .texOffs(386, 121).addBox(-16.0F, -20.0F, -1.0F, 32.0F, 35.0F, 2.0F)
                .texOffs(160, 227).addBox(12.4F, 7.0F, -1.5F, 4.0F, 14.0F, 3.0F)
                .texOffs(314, 245).addBox(-15.4F, 7.0F, -1.5F, 4.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, -0.15708F, 0.0F, 0.0F));
        PartDefinition imprint = body.addOrReplaceChild("imprint", CubeListBuilder.create()
                .texOffs(174, 227).addBox(-0.7F, -5.0F, -3.5F, 2.0F, 10.0F, 7.0F)
                .texOffs(206, 262).addBox(0.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(502, 121).addBox(0.2F, 3.0F, -2.0F, 1.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(15.0F, 0.0F, 2.0F, 0.13963F, 0.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(490, 0).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 32.0F, 4.0F)
                .texOffs(410, 199).addBox(-3.5F, 29.0F, -1.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(436, 245).addBox(-2.5F, 39.0F, 0.0F, 3.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 28.0F, 0.17453F, 0.0F, 0.0F));
        PartDefinition head = trunk.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 75).addBox(-11.5F, -13.0F, -17.5F, 23.0F, 27.0F, 19.0F)
                .texOffs(400, 164).addBox(-6.5F, 1.0F, -17.0F, 13.0F, 16.0F, 12.0F),
                PartPose.offset(0.0F, -8.0F, -42.0F));
        PartDefinition ringsLeft = head.addOrReplaceChild("ringsLeft", CubeListBuilder.create()
                .texOffs(504, 199).addBox(-0.4F, -8.0F, -4.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(502, 245).addBox(-0.4F, -8.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(16, 262).addBox(-0.1F, -9.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(30, 262).addBox(-0.1F, -4.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(44, 262).addBox(-0.4F, 0.0F, -4.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(52, 262).addBox(-0.4F, 0.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(60, 262).addBox(-0.1F, -1.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(74, 262).addBox(-0.1F, 4.0F, -2.5F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(11.0F, 0.0F, -8.0F, 0.22689F, 0.0F, 0.0F));
        PartDefinition ringsRight = head.addOrReplaceChild("ringsRight", CubeListBuilder.create()
                .texOffs(88, 262).addBox(-1.6F, -8.0F, -4.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(96, 262).addBox(-1.6F, -8.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(104, 262).addBox(-1.9F, -9.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(118, 262).addBox(-1.9F, -4.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(132, 262).addBox(-1.6F, 0.0F, -4.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(140, 262).addBox(-1.6F, 0.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(148, 262).addBox(-1.9F, -1.0F, -2.5F, 2.0F, 2.0F, 5.0F)
                .texOffs(162, 262).addBox(-1.9F, 4.0F, -2.5F, 2.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-11.0F, 0.0F, -8.0F, 0.22689F, 0.0F, 0.0F));
        PartDefinition poll = head.addOrReplaceChild("poll", CubeListBuilder.create()
                .texOffs(210, 75).addBox(-14.0F, -14.0F, -16.5F, 28.0F, 24.0F, 21.0F)
                .texOffs(438, 199).addBox(-9.5F, -16.0F, -13.0F, 19.0F, 4.0F, 14.0F)
                .texOffs(328, 164).addBox(-10.5F, 0.0F, -21.5F, 21.0F, 15.0F, 15.0F)
                .texOffs(342, 199).addBox(-12.0F, 4.6F, -26.0F, 24.0F, 10.0F, 10.0F)
                .texOffs(480, 75).addBox(-1.0F, -14.3F, -17.8F, 2.0F, 18.0F, 11.0F),
                PartPose.offset(0.0F, -5.0F, -15.0F));
        PartDefinition jaw = poll.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 199).addBox(-9.5F, 1.0F, -17.0F, 19.0F, 8.0F, 20.0F),
                PartPose.offset(0.0F, 10.0F, -7.0F));
        PartDefinition leftBud = poll.addOrReplaceChild("leftBud", CubeListBuilder.create()
                .texOffs(192, 227).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 9.0F, 8.0F)
                .texOffs(450, 245).addBox(-2.0F, -11.0F, -2.5F, 4.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(10.0F, -12.0F, -5.0F, -0.15708F, 0.0F, 0.50615F));
        PartDefinition leftEar = poll.addOrReplaceChild("leftEar", CubeListBuilder.create()
                .texOffs(328, 245).addBox(-0.5F, -3.0F, -2.5F, 17.0F, 7.0F, 5.0F)
                .texOffs(486, 245).addBox(15.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(12.0F, -7.0F, -2.0F, 0.0F, -0.27925F, 0.2618F));
        PartDefinition leg_front_left = casting.addOrReplaceChild("leg_front_left", CubeListBuilder.create()
                .texOffs(420, 75).addBox(-6.5F, -9.0F, -8.5F, 13.0F, 25.0F, 17.0F)
                .texOffs(454, 121).addBox(-4.7F, 12.0F, -7.0F, 10.0F, 17.0F, 14.0F),
                PartPose.offset(12.0F, -60.0F, -18.0F));
        PartDefinition knee_front_left = leg_front_left.addOrReplaceChild("knee_front_left", CubeListBuilder.create()
                .texOffs(142, 199).addBox(-6.0F, -5.0F, -6.5F, 12.0F, 11.0F, 13.0F)
                .texOffs(450, 164).addBox(-4.0F, 4.0F, -4.0F, 8.0F, 19.0F, 8.0F)
                .texOffs(0, 227).addBox(-5.0F, 18.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                PartPose.offset(0.0F, 28.0F, 0.0F));
        PartDefinition hoof_front_left = knee_front_left.addOrReplaceChild("hoof_front_left", CubeListBuilder.create()
                .texOffs(222, 227).addBox(-6.0F, -1.0F, -5.3F, 12.0F, 7.0F, 10.0F)
                .texOffs(266, 227).addBox(-6.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F)
                .texOffs(298, 227).addBox(0.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition leg_hind_left = casting.addOrReplaceChild("leg_hind_left", CubeListBuilder.create()
                .texOffs(114, 121).addBox(-6.5F, -9.0F, -8.5F, 13.0F, 25.0F, 17.0F)
                .texOffs(184, 164).addBox(-4.7F, 12.0F, -4.0F, 10.0F, 17.0F, 14.0F),
                PartPose.offset(12.0F, -60.0F, 20.0F));
        PartDefinition knee_hind_left = leg_hind_left.addOrReplaceChild("knee_hind_left", CubeListBuilder.create()
                .texOffs(192, 199).addBox(-6.0F, -5.0F, -6.5F, 12.0F, 11.0F, 13.0F)
                .texOffs(78, 199).addBox(-4.0F, 4.0F, -4.0F, 8.0F, 19.0F, 8.0F)
                .texOffs(40, 227).addBox(-5.0F, 18.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                PartPose.offset(0.0F, 28.0F, 6.0F));
        PartDefinition hoof_hind_left = knee_hind_left.addOrReplaceChild("hoof_hind_left", CubeListBuilder.create()
                .texOffs(330, 227).addBox(-6.0F, -1.0F, -5.3F, 12.0F, 7.0F, 10.0F)
                .texOffs(374, 227).addBox(-6.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F)
                .texOffs(406, 227).addBox(0.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition rightBud = poll.addOrReplaceChild("rightBud", CubeListBuilder.create()
                .texOffs(438, 227).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 9.0F, 8.0F)
                .texOffs(468, 245).addBox(-2.0F, -11.0F, -2.5F, 4.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(-10.0F, -12.0F, -5.0F, -0.15708F, 0.0F, -0.50615F));
        PartDefinition rightEar = poll.addOrReplaceChild("rightEar", CubeListBuilder.create()
                .texOffs(372, 245).addBox(-16.5F, -3.0F, -2.5F, 17.0F, 7.0F, 5.0F)
                .texOffs(0, 262).addBox(-19.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-12.0F, -7.0F, -2.0F, 0.0F, 0.27925F, -0.2618F));
        PartDefinition leg_front_right = casting.addOrReplaceChild("leg_front_right", CubeListBuilder.create()
                .texOffs(174, 121).addBox(-6.5F, -9.0F, -8.5F, 13.0F, 25.0F, 17.0F)
                .texOffs(232, 164).addBox(-5.3F, 12.0F, -7.0F, 10.0F, 17.0F, 14.0F),
                PartPose.offset(-12.0F, -60.0F, -18.0F));
        PartDefinition knee_front_right = leg_front_right.addOrReplaceChild("knee_front_right", CubeListBuilder.create()
                .texOffs(242, 199).addBox(-6.0F, -5.0F, -6.5F, 12.0F, 11.0F, 13.0F)
                .texOffs(482, 164).addBox(-3.0F, 4.0F, -4.0F, 6.0F, 19.0F, 8.0F)
                .texOffs(202, 245).addBox(1.5F, 2.0F, -2.5F, 3.0F, 10.0F, 5.0F)
                .texOffs(80, 227).addBox(-5.0F, 18.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                PartPose.offset(0.0F, 28.0F, 0.0F));
        PartDefinition hoof_front_right = knee_front_right.addOrReplaceChild("hoof_front_right", CubeListBuilder.create()
                .texOffs(468, 227).addBox(-6.0F, -1.0F, -5.3F, 12.0F, 7.0F, 10.0F)
                .texOffs(0, 245).addBox(-6.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F)
                .texOffs(32, 245).addBox(0.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition leg_hind_right = casting.addOrReplaceChild("leg_hind_right", CubeListBuilder.create()
                .texOffs(234, 121).addBox(-6.5F, -9.0F, -8.5F, 13.0F, 25.0F, 17.0F)
                .texOffs(280, 164).addBox(-5.3F, 12.0F, -4.0F, 10.0F, 17.0F, 14.0F),
                PartPose.offset(-12.0F, -60.0F, 20.0F));
        PartDefinition knee_hind_right = leg_hind_right.addOrReplaceChild("knee_hind_right", CubeListBuilder.create()
                .texOffs(292, 199).addBox(-6.0F, -5.0F, -6.5F, 12.0F, 11.0F, 13.0F)
                .texOffs(110, 199).addBox(-4.0F, 4.0F, -4.0F, 8.0F, 19.0F, 8.0F)
                .texOffs(120, 227).addBox(-5.0F, 18.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                PartPose.offset(0.0F, 28.0F, 6.0F));
        PartDefinition hoof_hind_right = knee_hind_right.addOrReplaceChild("hoof_hind_right", CubeListBuilder.create()
                .texOffs(64, 245).addBox(-6.0F, -1.0F, -5.3F, 12.0F, 7.0F, 10.0F)
                .texOffs(108, 245).addBox(-6.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F)
                .texOffs(140, 245).addBox(0.3F, 1.0F, -10.0F, 6.0F, 7.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition bangle = leg_front_left.addOrReplaceChild("bangle", CubeListBuilder.create()
                .texOffs(176, 262).addBox(-6.0F, -2.0F, -7.5F, 12.0F, 4.0F, 3.0F)
                .texOffs(248, 245).addBox(4.5F, -2.4F, -6.0F, 3.0F, 4.0F, 10.0F)
                .texOffs(416, 245).addBox(3.5F, -3.0F, -8.9F, 5.0F, 6.0F, 5.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        PartDefinition pool = body.addOrReplaceChild("pool", CubeListBuilder.create()
                .texOffs(84, 75).addBox(-12.5F, -4.2F, -21.0F, 25.0F, 8.0F, 38.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition spill = pool.addOrReplaceChild("spill", CubeListBuilder.create()
                .texOffs(72, 164).addBox(-14.2F, -3.3F, -14.0F, 28.0F, 6.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition tongue = pool.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(308, 75).addBox(-6.1F, -2.0F, -23.5F, 17.0F, 5.0F, 39.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }
}
