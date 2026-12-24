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

public class SisterOfMercyModel extends EntityModel<LivingEntityRenderState> {
    public SisterOfMercyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -10.0F, -2.5F, 7.0F, 9.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(76, 0).addBox(-3.0F, -12.0F, -2.5F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(30, 7).addBox(-3.0F, -10.0F, -4.0F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(60, 18).addBox(-4.5F, -10.5F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(98, 18).addBox(-4.0F, -1.0F, -3.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 18).addBox(-5.0F, 5.0F, -4.0F, 10.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(38, 18).addBox(0.5F, 11.0F, -3.8F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(38, 18).addBox(-3.5F, 11.0F, -3.8F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(60, 94).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

        skirt.addOrReplaceChild("leftGore", CubeListBuilder.create().texOffs(114, 96).addBox(0.04F, 0.0F, -3.8F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(92, 94).addBox(-1.08F, 0.0F, -3.5F, 2.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1571F));

        skirt.addOrReplaceChild("front_panel", CubeListBuilder.create().texOffs(40, 108).addBox(-3.0F, 0.0F, -3.85F, 6.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1222F, 0.0F, 0.0F));

        skirt.addOrReplaceChild("back_panel", CubeListBuilder.create().texOffs(40, 108).addBox(-3.0F, 0.0F, 2.85F, 6.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1222F, 0.0F, 0.0F));

        skirt.addOrReplaceChild("rightGore", CubeListBuilder.create().texOffs(92, 94).addBox(-0.92F, 0.0F, -3.5F, 2.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1571F));

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -3.0F, -4.6F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(34, 40).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(0, 94).addBox(-4.0F, -11.0F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(34, 94).addBox(-4.0F, 1.0F, -4.6F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.0F));

        head.addOrReplaceChild("leftFold", CubeListBuilder.create().texOffs(100, 40).addBox(-0.5F, 0.0F, -4.1F, 1.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.42F, -9.6F, 0.0F, 0.0F, 0.0F, -0.1047F));

        head.addOrReplaceChild("rightFold", CubeListBuilder.create().texOffs(100, 40).addBox(-0.5F, 0.0F, -4.1F, 1.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.42F, -9.6F, 0.0F, 0.0F, 0.0F, 0.1047F));

        // Hang the train from the hood edge and counter the resting bow.
        head.addOrReplaceChild("train", CubeListBuilder.create().texOffs(100, 64).addBox(-4.0F, 0.4F, -2.94F, 8.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(52, 0).addBox(-5.0F, -0.03F, -1.97F, 10.0F, 10.0F, 2.0F, new CubeDeformation(-0.03F)), PartPose.offsetAndRotation(0.0F, -3.0F, 5.0F, -0.1833F, 0.0F, 0.0F));

        head.addOrReplaceChild("rightFall", CubeListBuilder.create().texOffs(76, 40).addBox(-0.5F, 0.0F, -4.9F, 1.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.5F, -3.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

        head.addOrReplaceChild("leftFall", CubeListBuilder.create().texOffs(76, 40).addBox(-0.5F, 0.0F, -4.9F, 1.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, -3.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));

        left_arm.addOrReplaceChild("leftHand", CubeListBuilder.create().texOffs(42, 66).addBox(2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 7.0F, -8.0F, 0.0F, 0.0F, -0.1571F));

        left_arm.addOrReplaceChild("leftCuff", CubeListBuilder.create().texOffs(20, 66).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.7F, 5.0F, -2.1F, -0.3491F, 0.2094F, 0.0F));

        left_arm.addOrReplaceChild("leftSleeve", CubeListBuilder.create().texOffs(0, 66).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.55F, 0.0F, 0.0F, -0.3665F, 0.0F, 0.0F));

        // Both hands share the resting tilt. The handle travels with the left arm.
        PartDefinition ewer = left_arm.addOrReplaceChild("ewer", CubeListBuilder.create().texOffs(0, 80).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(22, 80).addBox(-1.5F, 2.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(36, 80).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(46, 80).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(60, 80).addBox(-3.5F, -6.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(70, 80).addBox(-4.5F, -7.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(78, 80).addBox(1.0F, -5.0F, -0.5F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(88, 80).addBox(2.5F, -2.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 7.0F, -8.0F, 0.0F, 0.0F, -0.1571F));

        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));

        right_arm.addOrReplaceChild("rightHand", CubeListBuilder.create().texOffs(56, 66).addBox(-3.5F, 2.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(42, 66).addBox(-4.5F, 0.0F, -1.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 7.0F, -8.0F, 0.0F, 0.0F, -0.1571F));

        right_arm.addOrReplaceChild("rightCuff", CubeListBuilder.create().texOffs(20, 66).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7F, 5.0F, -2.35F, 0.3665F, -0.2094F, 0.0F));

        right_arm.addOrReplaceChild("rightSleeve", CubeListBuilder.create().texOffs(0, 66).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.55F, 0.0F, 0.0F, -0.3665F, 0.0F, 0.0F));

        // The ring spins independently of the bow at the neck.
        PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(22, 60).addBox(-0.5F, -2.6F, 7.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-3.561F, -1.978F, 6.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-6.157F, -1.631F, 5.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-7.891F, -1.112F, 2.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(-8.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-7.891F, 0.112F, -3.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-6.157F, 0.631F, -6.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(-3.561F, 0.978F, -7.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(-0.5F, 0.6F, -8.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(2.561F, 0.978F, -7.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(5.157F, 0.631F, -6.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(6.891F, 0.112F, -3.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(22, 60).addBox(7.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(6.891F, -1.112F, 2.561F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(5.157F, -1.631F, 5.157F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 60).addBox(2.561F, -1.978F, 6.891F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -14.0F, -1.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
