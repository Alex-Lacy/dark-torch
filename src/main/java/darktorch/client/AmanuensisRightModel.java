package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AmanuensisRightModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisRightModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hand = root.addOrReplaceChild("hand", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition grip = hand.addOrReplaceChild("grip", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10.0F, -5.0F, -9.0F, 20.0F, 10.0F, 18.0F)
            .texOffs(182, 17).addBox(-8.0F, -6.0F, -6.0F, 16.0F, 3.0F, 13.0F)
            .texOffs(182, 0).addBox(-8.0F, -4.0F, 8.0F, 16.0F, 8.0F, 9.0F)
            .texOffs(76, 0).addBox(-10.0F, -7.0F, 14.0F, 20.0F, 14.0F, 8.0F)
            .texOffs(132, 0).addBox(-11.0F, -8.0F, 13.0F, 22.0F, 16.0F, 3.0F)
            .texOffs(132, 19).addBox(-8.0F, -5.0F, 21.0F, 16.0F, 10.0F, 2.0F)
            .texOffs(240, 12).addBox(-9.0F, -6.6F, 20.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(44, 56).addBox(-3.0F, -6.6F, 20.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(24, 56).addBox(4.4F, -6.6F, 20.0F, 4.0F, 4.0F, 6.0F),
            PartPose.offsetAndRotation(-5.0F, -21.0F, 24.0F, -0.174533F, 0.0F, 0.15708F));

        PartDefinition index = hand.addOrReplaceChild("index", CubeListBuilder.create()
            .texOffs(118, 31).addBox(-2.5F, -3.0F, -12.0F, 5.0F, 6.0F, 14.0F),
            PartPose.offsetAndRotation(1.0F, -22.0F, 17.0F, -0.20944F, -0.069813F, 0.0F));

        PartDefinition hook = index.addOrReplaceChild("hook", CubeListBuilder.create()
            .texOffs(32, 28).addBox(-2.0F, -2.5F, -9.0F, 4.0F, 5.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 1.064651F, -0.226893F, 0.0F));

        PartDefinition tip = hook.addOrReplaceChild("tip", CubeListBuilder.create()
            .texOffs(180, 52).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 7.0F)
            .texOffs(62, 38).addBox(-1.5F, -2.6F, -5.0F, 3.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.628319F, -0.244346F, 0.0F));

        PartDefinition thumb = hand.addOrReplaceChild("thumb", CubeListBuilder.create()
            .texOffs(76, 22).addBox(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 15.0F),
            PartPose.offsetAndRotation(3.0F, -18.0F, 25.0F, 0.331613F, -0.436332F, 0.0F));

        PartDefinition pad = thumb.addOrReplaceChild("pad", CubeListBuilder.create()
            .texOffs(216, 33).addBox(-2.5F, -2.5F, -10.0F, 5.0F, 5.0F, 12.0F)
            .texOffs(62, 28).addBox(1.8F, -2.0F, -9.0F, 1.0F, 4.0F, 6.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, -0.15708F, 0.628319F, 0.0F));

        PartDefinition middle = hand.addOrReplaceChild("middle", CubeListBuilder.create()
            .texOffs(180, 33).addBox(-2.25F, -2.5F, -12.0F, 4.0F, 5.0F, 14.0F),
            PartPose.offsetAndRotation(-4.0F, -20.0F, 17.0F, 0.575959F, -0.139626F, 0.0F));

        PartDefinition middleJoint = middle.addOrReplaceChild("middleJoint", CubeListBuilder.create()
            .texOffs(62, 43).addBox(-2.0F, -2.25F, -8.0F, 4.0F, 4.0F, 10.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.296706F, -0.244346F, 0.0F));

        PartDefinition middleTip = middleJoint.addOrReplaceChild("middleTip", CubeListBuilder.create()
            .texOffs(156, 44).addBox(-1.8F, -2.0F, -7.0F, 4.0F, 4.0F, 8.0F)
            .texOffs(118, 22).addBox(-1.3F, -2.4F, -6.0F, 3.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.820305F, -0.314159F, 0.0F));

        PartDefinition ring = hand.addOrReplaceChild("ring", CubeListBuilder.create()
            .texOffs(216, 50).addBox(-2.25F, -2.5F, -11.0F, 4.0F, 5.0F, 13.0F),
            PartPose.offsetAndRotation(-8.8F, -21.0F, 18.0F, 0.663225F, -0.034907F, 0.0F));

        PartDefinition ringJoint = ring.addOrReplaceChild("ringJoint", CubeListBuilder.create()
            .texOffs(90, 43).addBox(-2.0F, -2.25F, -7.0F, 4.0F, 4.0F, 9.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.506145F, -0.244346F, 0.0F));

        PartDefinition ringTip = ringJoint.addOrReplaceChild("ringTip", CubeListBuilder.create()
            .texOffs(232, 0).addBox(-1.8F, -2.0F, -7.0F, 4.0F, 4.0F, 8.0F)
            .texOffs(240, 20).addBox(-1.3F, -2.4F, -6.0F, 3.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.925025F, -0.314159F, 0.0F));

        PartDefinition little = hand.addOrReplaceChild("little", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-2.25F, -2.5F, -10.0F, 4.0F, 5.0F, 12.0F),
            PartPose.offsetAndRotation(-13.6F, -22.0F, 19.0F, 0.750492F, 0.069813F, 0.0F));

        PartDefinition littleJoint = little.addOrReplaceChild("littleJoint", CubeListBuilder.create()
            .texOffs(32, 44).addBox(-2.0F, -2.25F, -6.0F, 4.0F, 4.0F, 8.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.715585F, -0.244346F, 0.0F));

        PartDefinition littleTip = littleJoint.addOrReplaceChild("littleTip", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-1.8F, -2.0F, -7.0F, 4.0F, 4.0F, 8.0F)
            .texOffs(240, 25).addBox(-1.3F, -2.4F, -6.0F, 3.0F, 1.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 1.029744F, -0.314159F, 0.0F));

        PartDefinition pen = hand.addOrReplaceChild("pen", CubeListBuilder.create()
            .texOffs(20, 57).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F)
            .texOffs(232, 12).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(202, 59).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 3.0F, 3.0F)
            .texOffs(156, 31).addBox(-1.5F, -18.0F, -1.5F, 3.0F, 10.0F, 3.0F)
            .texOffs(0, 57).addBox(-2.5F, -20.0F, -2.5F, 5.0F, 2.0F, 5.0F)
            .texOffs(168, 19).addBox(-1.5F, -42.0F, -1.5F, 3.0F, 22.0F, 3.0F)
            .texOffs(0, 64).addBox(-2.5F, -44.0F, -2.5F, 5.0F, 2.0F, 5.0F)
            .texOffs(202, 52).addBox(-1.5F, -48.0F, -1.5F, 3.0F, 4.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.296706F, 0.0F, 0.244346F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
