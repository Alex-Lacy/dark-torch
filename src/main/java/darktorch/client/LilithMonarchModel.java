package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LilithMonarchModel extends EntityModel<LivingEntityRenderState> {
    public LilithMonarchModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -64F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition breast = body.addOrReplaceChild("breast", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-30F, -29F, -21F, 60F, 54F, 40F)
                .texOffs(0, 0).addBox(-18F, -52F, -18F, 36F, 26F, 32F)
                .texOffs(92, 163).addBox(-1F, 5F, -23F, 2F, 19F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        breast.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-17F, -14F, -31F, 34F, 28F, 34F),
                PartPose.offsetAndRotation(0F, -18F, -7F, -0.38397F, 0.0F, 0.0F));

        // Keep the gem independent of the mask and goldwork when the wings close.
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -51F, -26F, 0.0F, 0.0F, 0.0F));
        PartDefinition mask = head.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-28F, -27F, -17F, 56F, 54F, 40F)
                .texOffs(176, 163).addBox(-6F, -3F, -37F, 12F, 14F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        mask.addOrReplaceChild("pellet", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -4F, -3F, 6F, 8F, 6F)
                .texOffs(176, 189).addBox(-1F, -4.5F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, 3F, -31F, 0.0F, 0.0F, 0.0F));
        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, -28F, -2F, 0.0F, 0.0F, 0.0F));
        PartDefinition diadem = crown.addOrReplaceChild("diadem", CubeListBuilder.create()
                .texOffs(100, 146).addBox(-29F, -6F, -25F, 58F, 9F, 6F)
                .texOffs(92, 163).addBox(-2F, -34F, -24F, 4F, 30F, 4F)
                .texOffs(100, 146).addBox(-29F, -6F, 16F, 58F, 9F, 6F)
                .texOffs(92, 163).addBox(-2F, -34F, 17F, 4F, 30F, 4F)
                .texOffs(92, 163).addBox(-7F, -9F, -26F, 14F, 14F, 4F)
                .texOffs(92, 163).addBox(23.7F, -5.4F, -20F, 5F, 8F, 37F)
                .texOffs(92, 163).addBox(-28.7F, -5.4F, -20F, 5F, 8F, 37F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        crown.addOrReplaceChild("gem", CubeListBuilder.create()
                .texOffs(224, 163).addBox(-5F, -5F, -3F, 10F, 10F, 6F),
                PartPose.offsetAndRotation(0F, -2F, -27F, 0.0F, 0.0F, 0.7854F));
        mask.addOrReplaceChild("hook", CubeListBuilder.create()
                .texOffs(176, 163).addBox(-3F, 0F, -4F, 6F, 11F, 7F),
                PartPose.offsetAndRotation(0F, 8F, -34F, -0.38397F, 0.0F, 0.0F));
        breast.addOrReplaceChild("pendant", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-8F, -8F, -3F, 16F, 16F, 6F)
                .texOffs(222, 190).addBox(-5F, -5F, -4F, 10F, 10F, 6F),
                PartPose.offsetAndRotation(0F, -3F, -28F, 0.0F, 0.0F, 0.7854F));

        // Fan the tail behind the feet.
        PartDefinition train = body.addOrReplaceChild("train", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 6F, 15F, 0.92502F, 0.0F, 0.0F));
        train.addOrReplaceChild("tail0", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-8F, 0F, -3F, 16F, 62F, 6F),
                PartPose.offsetAndRotation(-18F, 0F, -6F, -0.17453F, 0.0F, 0.45379F));
        train.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-8F, 0F, -3F, 16F, 62F, 6F),
                PartPose.offsetAndRotation(-9F, 0F, -3F, -0.08727F, 0.0F, 0.22689F));
        train.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-8F, 0F, -3F, 16F, 62F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        train.addOrReplaceChild("tail3", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-8F, 0F, -3F, 16F, 62F, 6F),
                PartPose.offsetAndRotation(9F, 0F, -3F, -0.08727F, 0.0F, -0.22689F));
        train.addOrReplaceChild("tail4", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-8F, 0F, -3F, 16F, 62F, 6F),
                PartPose.offsetAndRotation(18F, 0F, -6F, -0.17453F, 0.0F, -0.45379F));

        // Left crown points, facial disc and hair.
        diadem.addOrReplaceChild("left_spire0", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-4F, -31F, -3F, 8F, 32F, 6F)
                .texOffs(92, 163).addBox(-2F, -40F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(24F, -3F, -20F, 0.0F, 0.0F, 0.41888F));
        diadem.addOrReplaceChild("left_ray0", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(13F, -3F, -22F, 0.0F, 0.0F, 0.24435F));
        diadem.addOrReplaceChild("left_spire1", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-4F, -28F, -3F, 8F, 29F, 6F)
                .texOffs(92, 163).addBox(-2F, -37F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(24F, -3F, -2F, 0.0F, 0.0F, 0.50615F));
        diadem.addOrReplaceChild("left_ray1", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(19F, -3F, -5F, 0.0F, 0.0F, 0.24435F));
        diadem.addOrReplaceChild("left_spire2", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-4F, -25F, -3F, 8F, 26F, 6F)
                .texOffs(92, 163).addBox(-2F, -34F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(24F, -3F, 16F, 0.0F, 0.0F, 0.59341F));
        diadem.addOrReplaceChild("left_ray2", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(25F, -3F, 12F, 0.0F, 0.0F, 0.24435F));
        PartDefinition left_ruff = mask.addOrReplaceChild("left_ruff", CubeListBuilder.create()
                .texOffs(0, 163).addBox(-17F, -20F, -9F, 36F, 40F, 10F)
                .texOffs(200, 0).addBox(17F, -15F, -6F, 6F, 30F, 9F)
                .texOffs(200, 74).addBox(-10F, -9F, -11F, 20F, 18F, 4F),
                PartPose.offsetAndRotation(17.5F, 0F, -16F, 0.0F, -0.17453F, 0.0F));
        left_ruff.addOrReplaceChild("left_brow", CubeListBuilder.create()
                .texOffs(100, 146).addBox(0F, -4F, -2F, 39F, 6F, 4F),
                PartPose.offsetAndRotation(-16F, -6F, -11F, 0.0F, 0.0F, -0.34907F));
        mask.addOrReplaceChild("left_tuft", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -37F, -4F, 14F, 43F, 8F),
                PartPose.offsetAndRotation(26F, -13F, 1F, 0.20944F, 0.0F, 0.76794F));
        mask.addOrReplaceChild("left_hair0", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(28F, -16F, -10F, 0.15708F, 0.0F, -0.13963F));
        mask.addOrReplaceChild("left_hair1", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(28F, -16F, 2F, 0.24435F, 0.0F, -0.20944F));
        mask.addOrReplaceChild("left_hair2", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(28F, -16F, 14F, 0.33161F, 0.0F, -0.27925F));
        breast.addOrReplaceChild("left_collar", CubeListBuilder.create()
                .texOffs(100, 146).addBox(0F, -5F, -2F, 38F, 8F, 5F),
                PartPose.offsetAndRotation(3F, -3F, -23F, 0.0F, 0.0F, -0.5236F));
        PartDefinition left_hip = body.addOrReplaceChild("left_hip", CubeListBuilder.create()
                .texOffs(0, 94).addBox(-11F, 0F, -14F, 22F, 41F, 28F),
                PartPose.offsetAndRotation(16F, 13F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition left_foot = left_hip.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-7F, -1F, -7F, 14F, 31F, 14F)
                .texOffs(0, 94).addBox(-9F, 21F, -12F, 18F, 12F, 22F)
                .texOffs(176, 189).addBox(-3F, 26F, 8F, 6F, 11F, 10F),
                PartPose.offsetAndRotation(0F, 37F, -3F, 0.0F, 0.0F, 0.0F));
        left_foot.addOrReplaceChild("left_toe0", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(-7F, 27F, -8F, 0.0F, 0.20944F, 0.0F));
        left_foot.addOrReplaceChild("left_toe1", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 27F, -8F, 0.0F, 0.0F, 0.0F));
        left_foot.addOrReplaceChild("left_toe2", CubeListBuilder.create()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(7F, 27F, -8F, 0.0F, -0.20944F, 0.0F));
        PartDefinition left_shoulder = body.addOrReplaceChild("left_shoulder", CubeListBuilder.create(),
                PartPose.offsetAndRotation(26F, -22F, 4F, 0.0F, 0.0F, 0.0F));

        // The wrist carries eight independent primaries under a shorter fan of coverts.
        PartDefinition left_wing = left_shoulder.addOrReplaceChild("left_wing", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.06981F, -1.3439F, -0.15708F));
        PartDefinition left_arm = left_wing.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(100, 96).addBox(-3F, -15F, -6F, 56F, 38F, 12F)
                .texOffs(100, 146).addBox(1F, -16F, -7F, 51F, 6F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        left_arm.addOrReplaceChild("left_secondary0", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(6F, 0F, -5.0F, 0.15708F, 0.0F, -0.22689F));
        left_arm.addOrReplaceChild("left_secondary1", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(16F, 0F, -4.4F, 0.15708F, 0.0F, -0.2618F));
        left_arm.addOrReplaceChild("left_secondary2", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(26F, 0F, -3.8F, 0.15708F, 0.0F, -0.29671F));
        left_arm.addOrReplaceChild("left_secondary3", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(36F, 0F, -3.2F, 0.15708F, 0.0F, -0.33161F));
        left_arm.addOrReplaceChild("left_secondary4", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(46F, 0F, -2.6F, 0.15708F, 0.0F, -0.36652F));
        PartDefinition left_wrist = left_wing.addOrReplaceChild("left_wrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(47F, -4F, -0.35F, 0.0F, 0.0F, 1.91986F));
        left_wrist.addOrReplaceChild("left_quill0", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(83F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8F, 5.0F, 0.0F, 0.0F, -0.27925F));
        left_wrist.addOrReplaceChild("left_quill1", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(83F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 3.4F, 0.0F, 0.0F, -0.17453F));
        left_wrist.addOrReplaceChild("left_quill2", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(83F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 2F, 1.8F, 0.0F, 0.0F, -0.06981F));
        left_wrist.addOrReplaceChild("left_quill3", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 79F, 14F, 4F)
                .texOffs(185, 220).addBox(74F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 7F, 0.2F, 0.0F, 0.0F, 0.03491F));
        left_wrist.addOrReplaceChild("left_quill4", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 70F, 14F, 4F)
                .texOffs(185, 220).addBox(65F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 12F, -1.4F, 0.0F, 0.0F, 0.13963F));
        left_wrist.addOrReplaceChild("left_quill5", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 61F, 14F, 4F)
                .texOffs(185, 220).addBox(56F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 17F, -3.0F, 0.0F, 0.0F, 0.24435F));
        left_wrist.addOrReplaceChild("left_quill6", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 52F, 14F, 4F)
                .texOffs(185, 220).addBox(47F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 22F, -4.6F, 0.0F, 0.0F, 0.34907F));
        left_wrist.addOrReplaceChild("left_quill7", CubeListBuilder.create()
                .texOffs(0, 220).addBox(-4F, -7F, -2F, 43F, 14F, 4F)
                .texOffs(185, 220).addBox(38F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 27F, -6.2F, 0.0F, 0.0F, 0.45379F));
        PartDefinition left_fan = left_wrist.addOrReplaceChild("left_fan", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        left_fan.addOrReplaceChild("left_covert0", CubeListBuilder.create()
                .texOffs(100, 96).addBox(0F, -6F, -2F, 42F, 13F, 4F),
                PartPose.offsetAndRotation(-4F, -10F, -9.0F, 0.0F, 0.0F, -0.10472F));
        left_fan.addOrReplaceChild("left_covert1", CubeListBuilder.create()
                .texOffs(100, 96).addBox(0F, -6F, -2F, 38F, 13F, 4F),
                PartPose.offsetAndRotation(-4F, 1F, -9.6F, 0.0F, 0.0F, 0.0F));
        left_fan.addOrReplaceChild("left_covert2", CubeListBuilder.create()
                .texOffs(100, 96).addBox(0F, -6F, -2F, 34F, 13F, 4F),
                PartPose.offsetAndRotation(-4F, 12F, -10.2F, 0.0F, 0.0F, 0.10472F));
        left_fan.addOrReplaceChild("left_covert3", CubeListBuilder.create()
                .texOffs(100, 96).addBox(0F, -6F, -2F, 30F, 13F, 4F),
                PartPose.offsetAndRotation(-4F, 23F, -10.8F, 0.0F, 0.0F, 0.20944F));

        // Right crown points, facial disc and hair.
        diadem.addOrReplaceChild("right_spire0", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-4F, -31F, -3F, 8F, 32F, 6F)
                .texOffs(92, 163).addBox(-2F, -40F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(-24F, -3F, -20F, 0.0F, 0.0F, -0.41888F));
        diadem.addOrReplaceChild("right_ray0", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(-13F, -3F, -22F, 0.0F, 0.0F, -0.24435F));
        diadem.addOrReplaceChild("right_spire1", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-4F, -28F, -3F, 8F, 29F, 6F)
                .texOffs(92, 163).addBox(-2F, -37F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(-24F, -3F, -2F, 0.0F, 0.0F, -0.50615F));
        diadem.addOrReplaceChild("right_ray1", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(-19F, -3F, -5F, 0.0F, 0.0F, -0.24435F));
        diadem.addOrReplaceChild("right_spire2", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-4F, -25F, -3F, 8F, 26F, 6F)
                .texOffs(92, 163).addBox(-2F, -34F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(-24F, -3F, 16F, 0.0F, 0.0F, -0.59341F));
        diadem.addOrReplaceChild("right_ray2", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-2F, -20F, -2F, 4F, 22F, 4F),
                PartPose.offsetAndRotation(-25F, -3F, 12F, 0.0F, 0.0F, -0.24435F));
        PartDefinition right_ruff = mask.addOrReplaceChild("right_ruff", CubeListBuilder.create().mirror()
                .texOffs(0, 163).addBox(-19F, -20F, -9F, 36F, 40F, 10F)
                .texOffs(200, 0).addBox(-23F, -15F, -6F, 6F, 30F, 9F)
                .texOffs(200, 74).addBox(-10F, -9F, -11F, 20F, 18F, 4F),
                PartPose.offsetAndRotation(-17.5F, 0F, -16F, 0.0F, 0.17453F, 0.0F));
        right_ruff.addOrReplaceChild("right_brow", CubeListBuilder.create().mirror()
                .texOffs(100, 146).addBox(-39F, -4F, -2F, 39F, 6F, 4F),
                PartPose.offsetAndRotation(16F, -6F, -11F, 0.0F, 0.0F, 0.34907F));
        mask.addOrReplaceChild("right_tuft", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -37F, -4F, 14F, 43F, 8F),
                PartPose.offsetAndRotation(-26F, -13F, 1F, 0.20944F, 0.0F, -0.76794F));
        mask.addOrReplaceChild("right_hair0", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(-28F, -16F, -10F, 0.15708F, 0.0F, 0.13963F));
        mask.addOrReplaceChild("right_hair1", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(-28F, -16F, 2F, 0.24435F, 0.0F, 0.20944F));
        mask.addOrReplaceChild("right_hair2", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-6F, 0F, -6F, 12F, 62F, 12F)
                .texOffs(92, 163).addBox(-1F, 1F, -7F, 2F, 55F, 2F),
                PartPose.offsetAndRotation(-28F, -16F, 14F, 0.33161F, 0.0F, 0.27925F));
        breast.addOrReplaceChild("right_collar", CubeListBuilder.create().mirror()
                .texOffs(100, 146).addBox(-38F, -5F, -2F, 38F, 8F, 5F),
                PartPose.offsetAndRotation(-3F, -3F, -23F, 0.0F, 0.0F, 0.5236F));
        PartDefinition right_hip = body.addOrReplaceChild("right_hip", CubeListBuilder.create().mirror()
                .texOffs(0, 94).addBox(-11F, 0F, -14F, 22F, 41F, 28F),
                PartPose.offsetAndRotation(-16F, 13F, 0F, 0.0F, 0.0F, 0.0F));
        PartDefinition right_foot = right_hip.addOrReplaceChild("right_foot", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-7F, -1F, -7F, 14F, 31F, 14F)
                .texOffs(0, 94).addBox(-9F, 21F, -12F, 18F, 12F, 22F)
                .texOffs(176, 189).addBox(-3F, 26F, 8F, 6F, 11F, 10F),
                PartPose.offsetAndRotation(0F, 37F, -3F, 0.0F, 0.0F, 0.0F));
        right_foot.addOrReplaceChild("right_toe0", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(7F, 27F, -8F, 0.0F, -0.20944F, 0.0F));
        right_foot.addOrReplaceChild("right_toe1", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(0F, 27F, -8F, 0.0F, 0.0F, 0.0F));
        right_foot.addOrReplaceChild("right_toe2", CubeListBuilder.create().mirror()
                .texOffs(92, 163).addBox(-3F, -3F, -18F, 6F, 7F, 20F)
                .texOffs(176, 189).addBox(-2F, -2F, -23F, 4F, 10F, 7F)
                .texOffs(176, 189).addBox(-1F, 6F, -22F, 2F, 5F, 4F),
                PartPose.offsetAndRotation(-7F, 27F, -8F, 0.0F, 0.20944F, 0.0F));
        PartDefinition right_shoulder = body.addOrReplaceChild("right_shoulder", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-26F, -22F, 4F, 0.0F, 0.0F, 0.0F));

        // Mirror the feather pattern as well as the pivots.
        PartDefinition right_wing = right_shoulder.addOrReplaceChild("right_wing", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.06981F, 1.3439F, 0.15708F));
        PartDefinition right_arm = right_wing.addOrReplaceChild("right_arm", CubeListBuilder.create().mirror()
                .texOffs(100, 96).addBox(-53F, -15F, -6F, 56F, 38F, 12F)
                .texOffs(100, 146).addBox(-52F, -16F, -7F, 51F, 6F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        right_arm.addOrReplaceChild("right_secondary0", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(-6F, 0F, -5.0F, 0.15708F, 0.0F, 0.22689F));
        right_arm.addOrReplaceChild("right_secondary1", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(-16F, 0F, -4.4F, 0.15708F, 0.0F, 0.2618F));
        right_arm.addOrReplaceChild("right_secondary2", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(-26F, 0F, -3.8F, 0.15708F, 0.0F, 0.29671F));
        right_arm.addOrReplaceChild("right_secondary3", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(-36F, 0F, -3.2F, 0.15708F, 0.0F, 0.33161F));
        right_arm.addOrReplaceChild("right_secondary4", CubeListBuilder.create().mirror()
                .texOffs(200, 0).addBox(-7F, -5F, -3F, 14F, 54F, 6F),
                PartPose.offsetAndRotation(-46F, 0F, -2.6F, 0.15708F, 0.0F, 0.36652F));
        PartDefinition right_wrist = right_wing.addOrReplaceChild("right_wrist", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-47F, -4F, -0.35F, 0.0F, 0.0F, -1.91986F));
        right_wrist.addOrReplaceChild("right_quill0", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-84F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(-97F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8F, 5.0F, 0.0F, 0.0F, 0.27925F));
        right_wrist.addOrReplaceChild("right_quill1", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-84F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(-97F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -3F, 3.4F, 0.0F, 0.0F, 0.17453F));
        right_wrist.addOrReplaceChild("right_quill2", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-84F, -7F, -2F, 88F, 14F, 4F)
                .texOffs(185, 220).addBox(-97F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 2F, 1.8F, 0.0F, 0.0F, 0.06981F));
        right_wrist.addOrReplaceChild("right_quill3", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-75F, -7F, -2F, 79F, 14F, 4F)
                .texOffs(185, 220).addBox(-88F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 7F, 0.2F, 0.0F, 0.0F, -0.03491F));
        right_wrist.addOrReplaceChild("right_quill4", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-66F, -7F, -2F, 70F, 14F, 4F)
                .texOffs(185, 220).addBox(-79F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 12F, -1.4F, 0.0F, 0.0F, -0.13963F));
        right_wrist.addOrReplaceChild("right_quill5", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-57F, -7F, -2F, 61F, 14F, 4F)
                .texOffs(185, 220).addBox(-70F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 17F, -3.0F, 0.0F, 0.0F, -0.24435F));
        right_wrist.addOrReplaceChild("right_quill6", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-48F, -7F, -2F, 52F, 14F, 4F)
                .texOffs(185, 220).addBox(-61F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 22F, -4.6F, 0.0F, 0.0F, -0.34907F));
        right_wrist.addOrReplaceChild("right_quill7", CubeListBuilder.create().mirror()
                .texOffs(0, 220).addBox(-39F, -7F, -2F, 43F, 14F, 4F)
                .texOffs(185, 220).addBox(-52F, -5F, -1.5F, 14F, 9F, 3F),
                PartPose.offsetAndRotation(0F, 27F, -6.2F, 0.0F, 0.0F, -0.45379F));
        PartDefinition right_fan = right_wrist.addOrReplaceChild("right_fan", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.0F, 0.0F, 0.0F));
        right_fan.addOrReplaceChild("right_covert0", CubeListBuilder.create().mirror()
                .texOffs(100, 96).addBox(-42F, -6F, -2F, 42F, 13F, 4F),
                PartPose.offsetAndRotation(4F, -10F, -9.0F, 0.0F, 0.0F, 0.10472F));
        right_fan.addOrReplaceChild("right_covert1", CubeListBuilder.create().mirror()
                .texOffs(100, 96).addBox(-38F, -6F, -2F, 38F, 13F, 4F),
                PartPose.offsetAndRotation(4F, 1F, -9.6F, 0.0F, 0.0F, 0.0F));
        right_fan.addOrReplaceChild("right_covert2", CubeListBuilder.create().mirror()
                .texOffs(100, 96).addBox(-34F, -6F, -2F, 34F, 13F, 4F),
                PartPose.offsetAndRotation(4F, 12F, -10.2F, 0.0F, 0.0F, -0.10472F));
        right_fan.addOrReplaceChild("right_covert3", CubeListBuilder.create().mirror()
                .texOffs(100, 96).addBox(-30F, -6F, -2F, 30F, 13F, 4F),
                PartPose.offsetAndRotation(4F, 23F, -10.8F, 0.0F, 0.0F, -0.20944F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
