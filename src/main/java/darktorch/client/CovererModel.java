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

        PartDefinition mound = body.addOrReplaceChild("mound", CubeListBuilder.create()
                .texOffs(128, 0).addBox(-15F, -5F, -14F, 30F, 5F, 29F)
                .texOffs(36, 0).addBox(-12F, -20F, -10F, 24F, 16F, 22F)
                .texOffs(118, 72).addBox(-9F, -27F, -8F, 18F, 9F, 17F),
                PartPose.offset(0F, 0F, 0F).withScale(0.01F));
        mound.addOrReplaceChild("summit", CubeListBuilder.create()
                .texOffs(0, 146).addBox(-6F, -4F, -6F, 12F, 6F, 12F),
                PartPose.offsetAndRotation(-2F, -27F, -1F, 0.12217F, 0.24435F, -0.13963F));
        mound.addOrReplaceChild("tuck0", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(-0.0F, -25F, -7.0F, -0.31416F, 0.0F, 0.05236F));
        mound.addOrReplaceChild("tuck1", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(-4.95F, -24F, -4.95F, -0.34907F, 0.7854F, 0.03491F));
        mound.addOrReplaceChild("tuck2", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(-7.0F, -23F, -0.0F, -0.38397F, 1.5708F, 0.01745F));
        mound.addOrReplaceChild("tuck3", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(-4.95F, -25F, 4.95F, -0.31416F, 2.35619F, 0.0F));
        mound.addOrReplaceChild("tuck4", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(-0.0F, -24F, 7.0F, -0.34907F, 3.14159F, -0.01745F));
        mound.addOrReplaceChild("tuck5", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(4.95F, -23F, 4.95F, -0.38397F, 3.92699F, -0.03491F));
        mound.addOrReplaceChild("tuck6", CubeListBuilder.create()
                .texOffs(144, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(7.0F, -25F, 0.0F, -0.31416F, 4.71239F, -0.05236F));
        mound.addOrReplaceChild("tuck7", CubeListBuilder.create()
                .texOffs(174, 40).addBox(-5F, -1F, -2F, 10F, 25F, 5F),
                PartPose.offsetAndRotation(4.95F, -24F, -4.95F, -0.34907F, 5.49779F, -0.06981F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
