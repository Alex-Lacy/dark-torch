package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The word they turned into screech owl is a name. */
public class ScreechOwlModel extends EntityModel<LivingEntityRenderState> {
    public ScreechOwlModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.5F, -7.7F, -4.3F, 11.0F, 10.0F, 9.0F)
                        .texOffs(0, 19).addBox(-4.5F, 2.3F, -4.3F, 9.0F, 5.0F, 8.0F)
                        .texOffs(34, 19).addBox(-3.5F, 4.3F, -3.0F, 7.0F, 4.0F, 6.0F)
                        .texOffs(0, 42).addBox(-6.0F, -7.55F, -0.55F, 12.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.17453F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-2.5F, -0.6F, -0.6F, 5.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 3.0F, 0.24435F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5.0F, -8.0F, -4.0F, 10.0F, 9.0F, 8.0F)
                        .texOffs(76, 0).addBox(-4.0F, -9.0F, -3.4F, 8.0F, 2.0F, 7.0F)
                        .texOffs(106, 0).addBox(-0.8F, -4.4F, -5.4F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -0.4F, -0.17453F, 0.0F, 0.0F));

        PartDefinition wing_left = body.addOrReplaceChild("wing_left",
                CubeListBuilder.create()
                        .texOffs(82, 19).addBox(-0.75F, -1.67F, -3.2F, 8.0F, 2.0F, 11.0F),
                PartPose.offset(3.8F, -7.0F, 0.4F));

        PartDefinition tip_left = wing_left.addOrReplaceChild("tip_left",
                CubeListBuilder.create(),
                PartPose.offset(6.6F, 0.1F, -0.4F));

        PartDefinition fan_left = tip_left.addOrReplaceChild("fan_left",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0873F));
        fan_left.addOrReplaceChild("fan_left_curve",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-0.45F, -1.28F, -2.6F, 12.0F, 2.0F, 4.0F)
                        .texOffs(32, 34).addBox(-0.45F, -1.19F, 1.35F, 11.0F, 2.0F, 4.0F)
                        .texOffs(62, 34).addBox(-0.45F, -1.1F, 5.3F, 9.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.09F, -0.29F));

        PartDefinition leg_left = body.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(86, 34).addBox(-1.62F, -0.91F, -1.45F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(2.0F, 4.4F, -0.4F));

        PartDefinition claw_left = leg_left.addOrReplaceChild("claw_left",
                CubeListBuilder.create()
                        .texOffs(98, 34).addBox(-1.5F, 0.0F, -1.6F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        PartDefinition toe0_left = claw_left.addOrReplaceChild("toe0_left",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.3F, -0.37F, -2.6F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-1.1F, 0.3F, -1.3F, 0.0F, 0.27925F, 0.0F));

        PartDefinition nail0_left = toe0_left.addOrReplaceChild("nail0_left",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.5F));
        nail0_left.addOrReplaceChild("nail0_left_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.13F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.58F, 0.11F, 0F));

        PartDefinition toe1_left = claw_left.addOrReplaceChild("toe1_left",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.5F, -0.37F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.3F, -1.3F));

        PartDefinition nail1_left = toe1_left.addOrReplaceChild("nail1_left",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.9F));
        nail1_left.addOrReplaceChild("nail1_left_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.44F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.47F, 0F, 0F));

        PartDefinition toe2_left = claw_left.addOrReplaceChild("toe2_left",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.5F, -0.37F, -2.6F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(1.1F, 0.3F, -1.3F, 0.0F, -0.27925F, 0.0F));

        PartDefinition nail2_left = toe2_left.addOrReplaceChild("nail2_left",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.5F));
        nail2_left.addOrReplaceChild("nail2_left_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.44F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.58F, -0.11F, 0F));

        PartDefinition thumb_left = claw_left.addOrReplaceChild("thumb_left",
                CubeListBuilder.create()
                        .texOffs(110, 34).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.3F, 0.9F));

        PartDefinition wing_right = body.addOrReplaceChild("wing_right",
                CubeListBuilder.create()
                        .texOffs(82, 19).addBox(-7.25F, -1.67F, -3.2F, 8.0F, 2.0F, 11.0F),
                PartPose.offset(-3.8F, -7.0F, 0.4F));

        PartDefinition tip_right = wing_right.addOrReplaceChild("tip_right",
                CubeListBuilder.create(),
                PartPose.offset(-6.6F, 0.1F, -0.4F));

        PartDefinition fan_right = tip_right.addOrReplaceChild("fan_right",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0873F));
        fan_right.addOrReplaceChild("fan_right_curve",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-11.55F, -1.28F, -2.6F, 12.0F, 2.0F, 4.0F)
                        .texOffs(32, 34).addBox(-10.55F, -1.19F, 1.35F, 11.0F, 2.0F, 4.0F)
                        .texOffs(62, 34).addBox(-8.55F, -1.1F, 5.3F, 9.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.09F, 0.29F));

        PartDefinition leg_right = body.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(86, 34).addBox(-1.38F, -0.91F, -1.45F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-2.0F, 4.4F, -0.4F));

        PartDefinition claw_right = leg_right.addOrReplaceChild("claw_right",
                CubeListBuilder.create()
                        .texOffs(98, 34).addBox(-1.5F, 0.0F, -1.6F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        PartDefinition toe0_right = claw_right.addOrReplaceChild("toe0_right",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.5F, -0.37F, -2.6F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(-1.1F, 0.3F, -1.3F, 0.0F, 0.27925F, 0.0F));

        PartDefinition nail0_right = toe0_right.addOrReplaceChild("nail0_right",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.5F));
        nail0_right.addOrReplaceChild("nail0_right_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.56F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.58F, -0.11F, 0F));

        PartDefinition toe1_right = claw_right.addOrReplaceChild("toe1_right",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.5F, -0.37F, -3.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.3F, -1.3F));

        PartDefinition nail1_right = toe1_right.addOrReplaceChild("nail1_right",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.9F));
        nail1_right.addOrReplaceChild("nail1_right_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.56F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.47F, 0F, 0F));

        PartDefinition toe2_right = claw_right.addOrReplaceChild("toe2_right",
                CubeListBuilder.create()
                        .texOffs(118, 34).addBox(-0.7F, -0.37F, -2.6F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(1.1F, 0.3F, -1.3F, 0.0F, -0.27925F, 0.0F));

        PartDefinition nail2_right = toe2_right.addOrReplaceChild("nail2_right",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, -2.5F));
        nail2_right.addOrReplaceChild("nail2_right_curve",
                CubeListBuilder.create()
                        .texOffs(110, 39).addBox(-0.87F, -0.48F, -1.75F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.58F, 0.11F, 0F));

        PartDefinition thumb_right = claw_right.addOrReplaceChild("thumb_right",
                CubeListBuilder.create()
                        .texOffs(110, 34).addBox(-0.5F, -0.2F, -0.2F, 1.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.3F, 0.9F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
