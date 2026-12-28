package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class CovererModel extends EntityModel<LivingEntityRenderState> {
    public CovererModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition skirt = body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-9F, -27F, 4F, 18F, 26F, 6F)
                .texOffs(0, 124).addBox(-11F, -3F, -6F, 23F, 3F, 19F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition apron = skirt.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(104, 40).addBox(-8F, -2F, -2F, 16F, 26F, 4F),
                PartPose.offsetAndRotation(0F, -25F, -4F, -0.10472F, 0.0F, 0.0F));
        apron.addOrReplaceChild("pleat", CubeListBuilder.create()
                .texOffs(204, 40).addBox(-2F, -1F, -1F, 4F, 25F, 3F),
                PartPose.offsetAndRotation(-3F, 0F, -2F, -0.05236F, 0.20944F, 0.10472F));
        apron.addOrReplaceChild("lap", CubeListBuilder.create()
                .texOffs(104, 72).addBox(-2F, 0F, -1F, 5F, 24F, 2F),
                PartPose.offsetAndRotation(4F, 0F, -2F, 0.0F, -0.29671F, -0.06981F));
        PartDefinition panel_left = skirt.addOrReplaceChild("panel_left", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -2F, -7F, 4F, 26F, 14F)
                .texOffs(46, 72).addBox(-1.6F, 1F, -8F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(7F, -25F, 1F, 0.05236F, 0.10472F, -0.15708F));
        panel_left.addOrReplaceChild("selvage_left", CubeListBuilder.create()
                .texOffs(218, 40).addBox(-1F, -1F, -2F, 2F, 24F, 4F),
                PartPose.offsetAndRotation(1.8F, 1F, -3F, 0.10472F, 0.24435F, -0.06981F));
        panel_left.addOrReplaceChild("gore_left", CubeListBuilder.create()
                .texOffs(230, 40).addBox(-2F, 0F, -2F, 4F, 23F, 5F),
                PartPose.offsetAndRotation(1.4F, 2F, 4F, 0.22689F, -0.15708F, -0.13963F));
        skirt.addOrReplaceChild("pool_left", CubeListBuilder.create()
                .texOffs(44, 100).addBox(-4F, -1.2F, -10F, 8F, 2F, 21F),
                PartPose.offsetAndRotation(11F, -1F, 1F, 0.0F, -0.22689F, 0.0F));
        PartDefinition panel_right = skirt.addOrReplaceChild("panel_right", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -2F, -7F, 4F, 26F, 14F)
                .texOffs(46, 72).addBox(-1.6F, 1F, -8F, 3F, 24F, 3F),
                PartPose.offsetAndRotation(-7F, -25F, 1F, 0.05236F, -0.10472F, 0.15708F));
        panel_right.addOrReplaceChild("selvage_right", CubeListBuilder.create()
                .texOffs(218, 40).addBox(-1F, -1F, -2F, 2F, 24F, 4F),
                PartPose.offsetAndRotation(-1.8F, 1F, -3F, 0.10472F, -0.24435F, 0.06981F));
        panel_right.addOrReplaceChild("gore_right", CubeListBuilder.create()
                .texOffs(230, 40).addBox(-2F, 0F, -2F, 4F, 23F, 5F),
                PartPose.offsetAndRotation(-1.4F, 2F, 4F, 0.22689F, 0.15708F, 0.13963F));
        skirt.addOrReplaceChild("pool_right", CubeListBuilder.create()
                .texOffs(44, 100).addBox(-4F, -1.2F, -10F, 8F, 2F, 21F),
                PartPose.offsetAndRotation(-11F, -1F, 1F, 0.0F, 0.22689F, 0.0F));
        PartDefinition train = skirt.addOrReplaceChild("train", CubeListBuilder.create()
                .texOffs(158, 124).addBox(-10F, -1.3F, -2F, 21F, 3F, 16F),
                PartPose.offset(0F, -1.65F, 8F));
        train.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(48, 146).addBox(-6F, -0.8F, -3F, 13F, 2F, 15F),
                PartPose.offsetAndRotation(-4F, 0.54F, 11F, 0.0F, -0.29671F, 0.0F));
        train.addOrReplaceChild("cascade", CubeListBuilder.create()
                .texOffs(176, 100).addBox(-5F, -16F, -2F, 10F, 17F, 4F),
                PartPose.offsetAndRotation(1F, 0F, 0F, 0.38397F, -0.13963F, 0.06981F));
        train.addOrReplaceChild("trailRidge", CubeListBuilder.create()
                .texOffs(204, 100).addBox(-2F, -3F, -1F, 4F, 3F, 18F),
                PartPose.offsetAndRotation(-4F, 0F, 0F, -0.10472F, 0.17453F, 0.0F));
        train.addOrReplaceChild("trailingEdge", CubeListBuilder.create()
                .texOffs(130, 146).addBox(-2F, -2F, -1F, 5F, 2F, 14F),
                PartPose.offsetAndRotation(7F, 0F, 2F, -0.06981F, 0.24435F, 0.0F));

        PartDefinition back = body.addOrReplaceChild("back", CubeListBuilder.create()
                .texOffs(48, 40).addBox(-8F, -16F, -5F, 16F, 19F, 12F),
                PartPose.offset(0F, -23F, 1F));
        back.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(102, 100).addBox(-12F, -3F, -5F, 24F, 10F, 13F)
                .texOffs(0, 164).addBox(-9F, -5F, -4F, 17F, 4F, 11F),
                PartPose.offsetAndRotation(0F, -16F, -3F, 0.36652F, 0.0F, 0.0F));
        back.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(58, 72).addBox(-4F, -1F, -2F, 9F, 22F, 5F),
                PartPose.offsetAndRotation(-2F, -19F, 2F, 0.24435F, 0.10472F, -0.12217F));
        back.addOrReplaceChild("drape_left", CubeListBuilder.create()
                .texOffs(0, 72).addBox(-3F, -1F, -4F, 6F, 22F, 6F),
                PartPose.offsetAndRotation(8F, -17F, 3F, 0.20944F, 0.24435F, -0.13963F));
        back.addOrReplaceChild("drape_right", CubeListBuilder.create()
                .texOffs(0, 72).addBox(-3F, -1F, -4F, 6F, 22F, 6F),
                PartPose.offsetAndRotation(-8F, -17F, 3F, 0.20944F, -0.24435F, 0.13963F));
        back.addOrReplaceChild("cowl", CubeListBuilder.create()
                .texOffs(84, 124).addBox(-7F, -5F, -4F, 14F, 10F, 10F),
                PartPose.offsetAndRotation(0F, -17F, -6F, 0.2618F, -0.06981F, -0.08727F));

        PartDefinition head = back.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 100).addBox(-6F, -7F, -6F, 12F, 14F, 10F)
                .texOffs(56, 164).addBox(-5F, -8F, -5F, 10F, 3F, 11F),
                PartPose.offsetAndRotation(0F, -16F, -10F, 0.20944F, -0.08727F, -0.10472F));
        head.addOrReplaceChild("veil", CubeListBuilder.create()
                .texOffs(204, 146).addBox(-5F, 0F, -1F, 10F, 13F, 2F),
                PartPose.offsetAndRotation(0F, 5F, -5F, -0.2618F, 0.0F, 0.0F));
        head.addOrReplaceChild("cheek_left", CubeListBuilder.create()
                .texOffs(86, 72).addBox(-1.5F, -1F, -2F, 3F, 21F, 6F),
                PartPose.offsetAndRotation(5F, -5F, -5F, -0.13963F, -0.24435F, -0.08727F));
        head.addOrReplaceChild("temple_left", CubeListBuilder.create()
                .texOffs(228, 146).addBox(-1.5F, -1F, -1F, 3F, 9F, 5F),
                PartPose.offsetAndRotation(4.4F, -6F, -5F, 0.15708F, -0.22689F, -0.20944F));
        head.addOrReplaceChild("brow_left", CubeListBuilder.create()
                .texOffs(164, 164).addBox(-2F, -0.6F, -0.8F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(2F, -2.5F, -6F, 0.0F, 0.0F, -0.29671F));
        head.addOrReplaceChild("cheek_right", CubeListBuilder.create()
                .texOffs(220, 72).addBox(-1.5F, -1F, -2F, 3F, 17F, 6F),
                PartPose.offsetAndRotation(-5F, -5F, -5F, -0.13963F, 0.24435F, 0.08727F));
        head.addOrReplaceChild("temple_right", CubeListBuilder.create()
                .texOffs(228, 146).addBox(-1.5F, -1F, -1F, 3F, 9F, 5F),
                PartPose.offsetAndRotation(-4.4F, -6F, -5F, 0.15708F, 0.22689F, 0.20944F));
        head.addOrReplaceChild("brow_right", CubeListBuilder.create()
                .texOffs(164, 164).addBox(-2F, -0.6F, -0.8F, 4F, 1F, 1F),
                PartPose.offsetAndRotation(-2F, -2.5F, -6F, 0.0F, 0.0F, 0.29671F));
        head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(136, 164).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, -2.5F, -6F, -0.33161F, 0.0F, 0.0F));
        head.addOrReplaceChild("cry", CubeListBuilder.create()
                .texOffs(144, 164).addBox(-2F, -1F, -0.65F, 4F, 4F, 1F)
                .texOffs(154, 164).addBox(-1.5F, 2.7F, -1F, 3F, 1F, 2F),
                PartPose.offset(0F, 3F, -6F));

        head.addOrReplaceChild("hush", CubeListBuilder.create()
                .texOffs(126, 164).addBox(-1F, -2F, -0.6F, 3F, 5F, 2F)
                .texOffs(174, 164).addBox(-5F, -2.0F, -0.5F, 5F, 1F, 1F)
                .texOffs(164, 164).addBox(-4F, -0.7F, -0.43F, 4F, 1F, 1F)
                .texOffs(186, 164).addBox(-3F, 0.6000000000000001F, -0.36F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(4F, 4F, -7F, 0.0F, -0.10472F, 0.31416F));

        PartDefinition arm_left = back.addOrReplaceChild("arm_left", CubeListBuilder.create()
                .texOffs(188, 72).addBox(-3.5F, -3F, -4F, 7F, 16F, 9F)
                .texOffs(232, 124).addBox(-2.5F, -2F, -5F, 5F, 14F, 3F),
                PartPose.offsetAndRotation(11F, -14F, -5F, 0.13963F, 0.0F, -0.22689F));
        arm_left.addOrReplaceChild("pinch_left", CubeListBuilder.create()
                .texOffs(238, 72).addBox(-2F, -2F, -3F, 4F, 18F, 5F),
                PartPose.offsetAndRotation(2F, -2F, 0F, 0.20944F, 0.0F, 0.08727F));
        arm_left.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(24, 72).addBox(-3F, -1F, -2F, 6F, 23F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 3F, 0.41888F, 0.0F, 0.24435F));
        PartDefinition fore_left = arm_left.addOrReplaceChild("fore_left", CubeListBuilder.create()
                .texOffs(132, 124).addBox(-3F, -1F, -3F, 6F, 13F, 7F)
                .texOffs(244, 146).addBox(-2F, 0.2F, -4F, 4F, 10F, 2F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.62832F, 0.0F, 0.0F));
        PartDefinition hand_left = fore_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
                .texOffs(98, 164).addBox(-3F, -1F, -2F, 6F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.15708F, 0.41888F, 0.15708F));
        hand_left.addOrReplaceChild("digit0_left", CubeListBuilder.create()
                .texOffs(248, 124).addBox(-0.65F, 0F, -1.5F, 1F, 6F, 3F),
                PartPose.offsetAndRotation(-2.25F, 4F, 0F, -0.20944F, 0.0F, 0.15708F));
        hand_left.addOrReplaceChild("digit1_left", CubeListBuilder.create()
                .texOffs(248, 40).addBox(-0.65F, 0F, -1.5F, 1F, 8F, 3F),
                PartPose.offsetAndRotation(-0.75F, 4F, 0F, -0.10472F, 0.0F, 0.05236F));
        hand_left.addOrReplaceChild("digit2_left", CubeListBuilder.create()
                .texOffs(246, 0).addBox(-0.65F, 0F, -1.5F, 1F, 9F, 3F),
                PartPose.offsetAndRotation(0.75F, 4F, 0F, 0.0F, 0.0F, -0.05236F));
        hand_left.addOrReplaceChild("digit3_left", CubeListBuilder.create()
                .texOffs(248, 100).addBox(-0.65F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(2.25F, 4F, 0F, 0.10472F, 0.0F, -0.15708F));
        hand_left.addOrReplaceChild("thumb_left", CubeListBuilder.create()
                .texOffs(118, 164).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(-2F, 1F, -1F, -0.55851F, 0.0F, 0.50615F));

        PartDefinition arm_right = back.addOrReplaceChild("arm_right", CubeListBuilder.create()
                .texOffs(188, 72).addBox(-3.5F, -3F, -4F, 7F, 16F, 9F)
                .texOffs(232, 124).addBox(-2.5F, -2F, -5F, 5F, 14F, 3F),
                PartPose.offsetAndRotation(-11F, -14F, -5F, 0.13963F, 0.0F, 0.22689F));
        arm_right.addOrReplaceChild("pinch_right", CubeListBuilder.create()
                .texOffs(238, 72).addBox(-2F, -2F, -3F, 4F, 18F, 5F),
                PartPose.offsetAndRotation(-2F, -2F, 0F, 0.20944F, 0.0F, -0.08727F));
        arm_right.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(24, 72).addBox(-3F, -1F, -2F, 6F, 23F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 3F, 0.41888F, 0.0F, -0.24435F));
        PartDefinition fore_right = arm_right.addOrReplaceChild("fore_right", CubeListBuilder.create()
                .texOffs(132, 124).addBox(-3F, -1F, -3F, 6F, 13F, 7F)
                .texOffs(244, 146).addBox(-2F, 0.2F, -4F, 4F, 10F, 2F),
                PartPose.offsetAndRotation(0F, 12F, 0F, -0.41888F, 0.0F, 0.0F));
        PartDefinition hand_right = fore_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
                .texOffs(98, 164).addBox(-3F, -1F, -2F, 6F, 6F, 4F),
                PartPose.offsetAndRotation(0F, 11F, 0F, 0.15708F, -0.41888F, -0.15708F));
        hand_right.addOrReplaceChild("digit0_right", CubeListBuilder.create()
                .texOffs(248, 124).addBox(-0.65F, 0F, -1.5F, 1F, 6F, 3F),
                PartPose.offsetAndRotation(2.25F, 4F, 0F, -0.20944F, 0.0F, -0.15708F));
        hand_right.addOrReplaceChild("digit1_right", CubeListBuilder.create()
                .texOffs(248, 40).addBox(-0.65F, 0F, -1.5F, 1F, 8F, 3F),
                PartPose.offsetAndRotation(0.75F, 4F, 0F, -0.10472F, 0.0F, -0.05236F));
        hand_right.addOrReplaceChild("digit2_right", CubeListBuilder.create()
                .texOffs(246, 0).addBox(-0.65F, 0F, -1.5F, 1F, 9F, 3F),
                PartPose.offsetAndRotation(-0.75F, 4F, 0F, 0.0F, 0.0F, 0.05236F));
        hand_right.addOrReplaceChild("digit3_right", CubeListBuilder.create()
                .texOffs(248, 100).addBox(-0.65F, 0F, -1.5F, 1F, 7F, 3F),
                PartPose.offsetAndRotation(-2.25F, 4F, 0F, 0.10472F, 0.0F, 0.15708F));
        hand_right.addOrReplaceChild("thumb_right", CubeListBuilder.create()
                .texOffs(118, 164).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(2F, 1F, -1F, -0.55851F, 0.0F, -0.50615F));

        hand_right.addOrReplaceChild("bundle", CubeListBuilder.create()
                .texOffs(168, 146).addBox(-5F, -4F, -4F, 10F, 8F, 8F)
                .texOffs(104, 146).addBox(-4F, -5F, -3F, 7F, 11F, 6F),
                PartPose.offsetAndRotation(3F, 6F, -3F, 0.24435F, 0.27925F, 0.43633F).withScale(0.01F));

        // Somebody bent over under a cloth, more to one side than the other. No two folds hang alike.
        PartDefinition mound = body.addOrReplaceChild("mound", CubeListBuilder.create()
                .texOffs(118, 72).addBox(-9F, -9F, -8F, 18F, 9F, 17F),
                PartPose.offset(0F, 0F, 0F).withScale(0.01F));
        mound.addOrReplaceChild("stoop", CubeListBuilder.create()
                .texOffs(118, 72).addBox(-9F, -9F, -8F, 18F, 9F, 17F),
                PartPose.offsetAndRotation(0F, -7F, -1F, 0.05F, 0.72F, -0.04F));
        mound.addOrReplaceChild("fall_0", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -3F, 10F, 22F, 5F),
                PartPose.offsetAndRotation(-0.146F, -19.271F, -9.389F, -0.354F, 0.015F, 0.062F));
        mound.addOrReplaceChild("fall_1", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 20F, 5F),
                PartPose.offsetAndRotation(-5.674F, -17.294F, -6.531F, -0.432F, 0.679F, 0.039F));
        mound.addOrReplaceChild("fall_2", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 19F, 5F),
                PartPose.offsetAndRotation(-8.814F, -17.314F, -1.902F, -0.308F, 1.305F, 0.011F));
        mound.addOrReplaceChild("fall_3", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -3F, 10F, 18F, 5F),
                PartPose.offsetAndRotation(-8.549F, -15.8F, 3.362F, -0.348F, 1.894F, 0.108F));
        mound.addOrReplaceChild("fall_4", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 21F, 5F),
                PartPose.offsetAndRotation(-5.163F, -19.283F, 8.105F, -0.258F, 2.545F, 0.031F));
        mound.addOrReplaceChild("fall_5", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 21F, 5F),
                PartPose.offsetAndRotation(-0.403F, -19.728F, 9.493F, -0.272F, 3.097F, -0.074F));
        mound.addOrReplaceChild("fall_6", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -3F, 10F, 19F, 5F),
                PartPose.offsetAndRotation(6.366F, -16.236F, 8.273F, -0.408F, 3.828F, 0.01F));
        mound.addOrReplaceChild("fall_7", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 22F, 5F),
                PartPose.offsetAndRotation(8.852F, -20.146F, 3.169F, -0.33F, 4.42F, 0.121F));
        mound.addOrReplaceChild("fall_8", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -3F, 10F, 18F, 5F),
                PartPose.offsetAndRotation(8.754F, -16.667F, -2.809F, -0.292F, 5.074F, -0.092F));
        mound.addOrReplaceChild("fall_9", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -3F, 10F, 20F, 5F),
                PartPose.offsetAndRotation(5.89F, -18.119F, -6.776F, -0.241F, 5.603F, 0.046F));
        mound.addOrReplaceChild("over_0", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2.5F, 10F, 14F, 5F),
                PartPose.offsetAndRotation(-0.415F, -26.975F, -5.955F, -0.455F, 0.168F, -0.037F));
        mound.addOrReplaceChild("over_1", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2.5F, 10F, 17F, 5F),
                PartPose.offsetAndRotation(-2.633F, -26.222F, -5.26F, -0.473F, 0.982F, -0.095F));
        mound.addOrReplaceChild("over_2", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2.5F, 10F, 17F, 5F),
                PartPose.offsetAndRotation(-3.775F, -24.817F, -2.536F, -0.646F, 1.821F, -0.027F));
        mound.addOrReplaceChild("over_3", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2.5F, 10F, 14F, 5F),
                PartPose.offsetAndRotation(-1.936F, -23.776F, -0.477F, -0.78F, 2.572F, 0.091F));
        mound.addOrReplaceChild("over_4", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2.5F, 10F, 18F, 5F),
                PartPose.offsetAndRotation(0.607F, -23.517F, 0.831F, -0.901F, 3.281F, -0.031F));
        mound.addOrReplaceChild("over_5", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2.5F, 10F, 13F, 5F),
                PartPose.offsetAndRotation(3.15F, -24.241F, -1.278F, -0.794F, 4.098F, 0.05F));
        mound.addOrReplaceChild("over_6", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2.5F, 10F, 17F, 5F),
                PartPose.offsetAndRotation(3.413F, -25.699F, -4.406F, -0.537F, 4.972F, -0.082F));
        mound.addOrReplaceChild("over_7", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2.5F, 10F, 14F, 5F),
                PartPose.offsetAndRotation(1.672F, -26.677F, -5.855F, -0.502F, 5.666F, 0.085F));
        mound.addOrReplaceChild("summit", CubeListBuilder.create()
                .texOffs(0, 146).addBox(-6F, -2F, -6F, 12F, 5F, 12F),
                PartPose.offsetAndRotation(0F, -27F, -3.6F, 0.3F, 0.35F, -0.1F));
        mound.addOrReplaceChild("crease", CubeListBuilder.create()
                .texOffs(0, 146).addBox(-6F, -2F, -6F, 12F, 5F, 12F),
                PartPose.offsetAndRotation(0.6F, -26F, -2F, -0.28F, 1.12F, 0.2F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
