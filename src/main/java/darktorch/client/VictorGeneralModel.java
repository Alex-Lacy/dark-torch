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

public class VictorGeneralModel extends EntityModel<LivingEntityRenderState> {
    public VictorGeneralModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(182, 35).addBox(-4F, -3F, -3F, 8F, 6F, 6F) // cloth
                .texOffs(218, 49).addBox(-4.5F, -4F, -3.5F, 9F, 2F, 7F, new CubeDeformation(0.04F)) // belt
                .texOffs(160, 77).addBox(-1.5F, -4F, -4F, 3F, 2F, 1F, new CubeDeformation(0.12F)) // gold
                .texOffs(242, 61).addBox(-2F, -2F, -3.6F, 4F, 6F, 1F, new CubeDeformation(0.06F)), // cloth
                PartPose.offset(0F, 3F, 0F));
        PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(210, 35).addBox(-3F, -7F, -2F, 6F, 8F, 4F, new CubeDeformation(-0.08F)) // skin
                .texOffs(218, 0).addBox(-5F, -14F, -3F, 10F, 9F, 6F) // ribs
                .texOffs(68, 61).addBox(-2F, -17F, -2F, 4F, 4F, 4F, new CubeDeformation(-0.1F)) // skin
                .texOffs(0, 70).addBox(-4F, -13F, 2.6F, 8F, 6F, 1F, new CubeDeformation(0.04F)) // skin
                .texOffs(84, 61).addBox(-8F, -13.7F, -1.9F, 4F, 4F, 4F) // skin
                .texOffs(100, 61).addBox(4F, -13.7F, -1.9F, 4F, 4F, 4F), // skin
                PartPose.offset(0F, -3F, 0F));
        body.addOrReplaceChild("cuirass", CubeListBuilder.create()
                .texOffs(178, 0).addBox(-6F, -14.5F, -4F, 12F, 9F, 8F, new CubeDeformation(0.04F)) // plate
                .texOffs(0, 49).addBox(-5F, -6F, -3.5F, 10F, 5F, 7F, new CubeDeformation(0.09F)) // bronze
                .texOffs(116, 61).addBox(-5.5F, -2F, -3.7F, 11F, 1F, 7F, new CubeDeformation(0.15F)) // gold
                .texOffs(58, 49).addBox(-4F, -15F, -4.3F, 8F, 3F, 8F, new CubeDeformation(0.08F)) // collar
                .texOffs(128, 70).addBox(-1F, -13F, -4.6F, 2F, 5F, 1F, new CubeDeformation(0.14F)) // gold
                .texOffs(152, 61).addBox(-9F, -14.8F, -2.6F, 4F, 3F, 5F, new CubeDeformation(0.06F)) // bronze
                .texOffs(134, 70).addBox(-9F, -12.3F, -2.8F, 4F, 1F, 5F, new CubeDeformation(0.16F)) // gold
                .texOffs(170, 61).addBox(5F, -14.8F, -2.6F, 4F, 3F, 5F, new CubeDeformation(0.06F)) // bronze
                .texOffs(152, 70).addBox(5F, -12.3F, -2.8F, 4F, 1F, 5F, new CubeDeformation(0.16F)), // gold
                PartPose.offset(0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-3.5F, -8F, -3.5F, 7F, 7F, 7F) // face
                .texOffs(170, 70).addBox(-2.5F, -2F, -3.7F, 5F, 2F, 4F, new CubeDeformation(0.06F)) // jaw
                .texOffs(168, 77).addBox(-0.5F, -4F, -4.3F, 1F, 2F, 1F, new CubeDeformation(0.09F)) // skin
                .texOffs(188, 70).addBox(-3F, -7F, 3F, 6F, 5F, 1F, new CubeDeformation(0.04F)), // hair
                PartPose.offset(0F, -15F, 0F));
        head.addOrReplaceChild("helm", CubeListBuilder.create()
                .texOffs(96, 35).addBox(-4.5F, -9F, -4.5F, 9F, 4F, 9F) // bronze
                .texOffs(90, 49).addBox(-5F, -6F, -5F, 10F, 1F, 10F, new CubeDeformation(0.08F)) // gold
                .texOffs(18, 70).addBox(-5F, -5F, 2F, 10F, 4F, 3F, new CubeDeformation(0.14F)) // bronze
                .texOffs(0, 61).addBox(-1F, -10F, -3F, 2F, 2F, 7F, new CubeDeformation(0.03F)) // gold
                .texOffs(132, 35).addBox(-1.5F, -13F, -4F, 3F, 3F, 10F) // crest
                .texOffs(18, 61).addBox(-1F, -12F, 6F, 2F, 6F, 3F, new CubeDeformation(0.04F)) // crest
                .texOffs(202, 70).addBox(-1F, -7F, 7F, 2F, 4F, 2F, new CubeDeformation(0.09F)) // crest
                .texOffs(154, 49).addBox(-4.5F, -5F, -4F, 1F, 5F, 5F, new CubeDeformation(0.06F)) // bronze
                .texOffs(104, 77).addBox(-4F, -3F, -4F, 2F, 3F, 1F, new CubeDeformation(0.16F)) // gold
                .texOffs(166, 49).addBox(3.5F, -5F, -4F, 1F, 5F, 5F, new CubeDeformation(0.06F)) // bronze
                .texOffs(110, 77).addBox(2F, -3F, -4F, 2F, 3F, 1F, new CubeDeformation(0.16F)), // gold
                PartPose.offset(0F, 0F, 0F));
        PartDefinition thigh_right = hips.addOrReplaceChild("thigh_right", CubeListBuilder.create()
                .texOffs(28, 35).addBox(-2F, 0F, -2F, 4F, 10F, 4F) // skin
                .texOffs(178, 49).addBox(-2.5F, -1F, -2.5F, 5F, 5F, 5F), // cloth
                PartPose.offset(-2.6F, 0F, 0F));
        PartDefinition shin_right = thigh_right.addOrReplaceChild("shin_right", CubeListBuilder.create()
                .texOffs(158, 35).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F) // skin
                .texOffs(44, 70).addBox(-2F, -1F, -2.2F, 4F, 3F, 4F, new CubeDeformation(0.07F)) // joint
                .texOffs(46, 77).addBox(-1.6F, 6F, -1.6F, 3F, 2F, 3F, new CubeDeformation(0.12F)), // wrap
                PartPose.offset(0F, 10F, 0F));
        shin_right.addOrReplaceChild("foot_right", CubeListBuilder.create()
                .texOffs(28, 61).addBox(-2F, -1F, -4F, 4F, 3F, 6F), // boot
                PartPose.offset(0F, 9F, 0F));
        shin_right.addOrReplaceChild("greaves_right", CubeListBuilder.create()
                .texOffs(44, 35).addBox(-2F, -1F, -2.5F, 4F, 9F, 5F, new CubeDeformation(0.12F)) // bronze
                .texOffs(210, 70).addBox(-2F, 6F, -2.7F, 4F, 1F, 5F, new CubeDeformation(0.19F)) // gold
                .texOffs(188, 61).addBox(-2.5F, -2F, -3F, 5F, 4F, 4F, new CubeDeformation(0.06F)) // plate
                .texOffs(228, 70).addBox(-0.5F, 1F, -3F, 1F, 5F, 1F, new CubeDeformation(0.11F)), // gold
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_right = body.addOrReplaceChild("arm_right", CubeListBuilder.create()
                .texOffs(34, 49).addBox(-1.5F, -1.5F, -1.5F, 3F, 9F, 3F) // skin
                .texOffs(58, 77).addBox(-1.6F, 3F, -1.6F, 3F, 2F, 3F, new CubeDeformation(0.12F)), // wrap
                PartPose.offsetAndRotation(-7F, -12F, 0F, 0.174533F, 0F, 0F));
        PartDefinition elbow_right = arm_right.addOrReplaceChild("elbow_right", CubeListBuilder.create()
                .texOffs(130, 49).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F, new CubeDeformation(-0.08F)) // skin
                .texOffs(232, 70).addBox(-1.6F, 3F, -1.6F, 3F, 3F, 3F, new CubeDeformation(0.09F)), // wrap
                PartPose.offsetAndRotation(0F, 7F, 0F, -0.593412F, 0F, 0F));
        PartDefinition wrist_right = elbow_right.addOrReplaceChild("wrist_right", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7F, 0F, 0.087266F, 0F, 0F));
        PartDefinition hand_right = wrist_right.addOrReplaceChild("hand_right", CubeListBuilder.create()
                .texOffs(60, 70).addBox(-1.5F, -1.5F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.08F)) // joint
                .texOffs(116, 77).addBox(1F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0.04F)), // skin
                PartPose.offset(0F, 0F, 0F));
        PartDefinition thigh_left = hips.addOrReplaceChild("thigh_left", CubeListBuilder.create()
                .texOffs(62, 35).addBox(-2F, 0F, -2F, 4F, 10F, 4F) // skin
                .texOffs(198, 49).addBox(-2.5F, -1F, -2.5F, 5F, 5F, 5F), // cloth
                PartPose.offset(2.6F, 0F, 0F));
        PartDefinition shin_left = thigh_left.addOrReplaceChild("shin_left", CubeListBuilder.create()
                .texOffs(170, 35).addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F) // skin
                .texOffs(72, 70).addBox(-2F, -1F, -2.2F, 4F, 3F, 4F, new CubeDeformation(0.07F)) // joint
                .texOffs(70, 77).addBox(-1.6F, 6F, -1.6F, 3F, 2F, 3F, new CubeDeformation(0.12F)), // wrap
                PartPose.offset(0F, 10F, 0F));
        shin_left.addOrReplaceChild("foot_left", CubeListBuilder.create()
                .texOffs(48, 61).addBox(-2F, -1F, -4F, 4F, 3F, 6F), // boot
                PartPose.offset(0F, 9F, 0F));
        shin_left.addOrReplaceChild("greaves_left", CubeListBuilder.create()
                .texOffs(78, 35).addBox(-2F, -1F, -2.5F, 4F, 9F, 5F, new CubeDeformation(0.12F)) // bronze
                .texOffs(0, 77).addBox(-2F, 6F, -2.7F, 4F, 1F, 5F, new CubeDeformation(0.19F)) // gold
                .texOffs(206, 61).addBox(-2.5F, -2F, -3F, 5F, 4F, 4F, new CubeDeformation(0.06F)) // plate
                .texOffs(18, 77).addBox(-0.5F, 1F, -3F, 1F, 5F, 1F, new CubeDeformation(0.11F)), // gold
                PartPose.offset(0F, 0F, 0F));
        PartDefinition arm_left = body.addOrReplaceChild("arm_left", CubeListBuilder.create()
                .texOffs(46, 49).addBox(-1.5F, -1.5F, -1.5F, 3F, 9F, 3F) // skin
                .texOffs(82, 77).addBox(-1.6F, 3F, -1.6F, 3F, 2F, 3F, new CubeDeformation(0.12F)), // wrap
                PartPose.offsetAndRotation(7F, -12F, 0F, -0.209440F, 0F, 0F));
        PartDefinition elbow_left = arm_left.addOrReplaceChild("elbow_left", CubeListBuilder.create()
                .texOffs(142, 49).addBox(-1.5F, -1F, -1.5F, 3F, 8F, 3F, new CubeDeformation(-0.08F)) // skin
                .texOffs(22, 77).addBox(-1.6F, 3F, -1.6F, 3F, 3F, 3F, new CubeDeformation(0.09F)), // wrap
                PartPose.offsetAndRotation(0F, 7F, 0F, -1.169371F, 0F, 0F));
        PartDefinition wrist_left = elbow_left.addOrReplaceChild("wrist_left", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7F, 0F, 1.378810F, 0F, 0F));
        PartDefinition hand_left = wrist_left.addOrReplaceChild("hand_left", CubeListBuilder.create()
                .texOffs(88, 70).addBox(-1.5F, -1.5F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.08F)) // joint
                .texOffs(122, 77).addBox(-2F, -1F, -1F, 1F, 2F, 2F, new CubeDeformation(0.04F)), // skin
                PartPose.offset(0F, 0F, 0F));
        hand_left.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-5.5F, -10F, -4F, 11F, 21F, 2F) // wood
                .texOffs(70, 0).addBox(-4.5F, -11F, -4.2F, 9F, 23F, 2F, new CubeDeformation(0.04F)) // rim
                .texOffs(118, 0).addBox(-5.5F, -10F, -5F, 11F, 21F, 1F, new CubeDeformation(0.07F)) // shield
                .texOffs(142, 0).addBox(-0.5F, -10F, -5.5F, 1F, 21F, 1F, new CubeDeformation(0.1F)) // gold
                .texOffs(172, 77).addBox(-5.5F, -1F, -5.6F, 11F, 2F, 1F, new CubeDeformation(0.16F)) // gold
                .texOffs(34, 77).addBox(-2.5F, -2.5F, -6F, 5F, 5F, 1F, new CubeDeformation(0.12F)) // bronze
                .texOffs(94, 77).addBox(-1.5F, -1.5F, -7F, 3F, 3F, 2F, new CubeDeformation(0.06F)) // gold
                .texOffs(100, 70).addBox(-1F, -1F, -2.5F, 2F, 2F, 5F, new CubeDeformation(0.08F)), // belt
                PartPose.offset(0F, 0F, 0F));
        hand_right.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(114, 70).addBox(-0.5F, 0F, -3F, 1F, 1F, 6F) // belt
                .texOffs(128, 77).addBox(-1F, -0.5F, 2F, 2F, 2F, 2F, new CubeDeformation(0.08F)) // gold
                .texOffs(224, 61).addBox(-1F, -3F, -3F, 2F, 7F, 1F, new CubeDeformation(0.13F)) // gold
                .texOffs(146, 0).addBox(-0.5F, -1F, -18F, 1F, 3F, 15F) // steel
                .texOffs(136, 77).addBox(-0.5F, 0F, -21F, 1F, 1F, 3F, new CubeDeformation(-0.06F)) // steel
                .texOffs(144, 77).addBox(-1F, -0.5F, -5F, 2F, 2F, 2F, new CubeDeformation(0.04F)), // gold
                PartPose.offset(0F, 0F, 0F));
        // THROW adds one to the resting scale until release at 1.3 seconds.
        hand_right.addOrReplaceChild("javelin", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, 0F, -21F, 1F, 1F, 34F) // wood
                .texOffs(196, 77).addBox(-0.5F, 0F, 13F, 1F, 1F, 2F) // gold
                .texOffs(230, 61).addBox(-0.5F, -1F, -26F, 1F, 3F, 5F) // steel
                .texOffs(152, 77).addBox(-0.5F, 0F, -29F, 1F, 1F, 3F), // steel
                PartPose.offset(0F, 0F, 0F).withScale(0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
