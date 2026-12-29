package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AmanuensisLeftModel extends EntityModel<LivingEntityRenderState> {
    public AmanuensisLeftModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition hand = root.addOrReplaceChild("hand", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-21.0F, -8.0F, -21.0F, 42.0F, 16.0F, 39.0F)
            .texOffs(162, 24).addBox(-18.0F, -7.0F, 17.0F, 36.0F, 14.0F, 10.0F)
            .texOffs(98, 55).addBox(-16.0F, -9.0F, -14.0F, 31.0F, 3.0F, 25.0F)
            .texOffs(0, 247).addBox(-3.0F, -10.0F, 1.0F, 7.0F, 2.0F, 7.0F)
            .texOffs(0, 84).addBox(-11.5F, 7.4F, -12.5F, 23.0F, 1.0F, 21.0F),
            PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition cuff = hand.addOrReplaceChild("cuff", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-20.0F, -11.15F, 0.0F, 40.0F, 20.0F, 9.0F)
            .texOffs(162, 0).addBox(-21.0F, -12.3F, -1.0F, 42.0F, 21.0F, 3.0F)
            .texOffs(98, 83).addBox(-17.0F, -9.0F, 8.0F, 34.0F, 15.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 22.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition upper = hand.addOrReplaceChild("upper", CubeListBuilder.create()
            .texOffs(112, 152).addBox(-12.0F, 0.0F, 0.0F, 24.0F, 1.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 8.0F, -13.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition lower = hand.addOrReplaceChild("lower", CubeListBuilder.create()
            .texOffs(0, 176).addBox(-12.0F, 0.0F, -11.0F, 24.0F, 1.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 8.0F, 9.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition index = hand.addOrReplaceChild("index", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-5.0F, -8.2F, -15.0F, 10.0F, 15.0F, 17.0F)
            .texOffs(54, 106).addBox(-4.0F, -10.6F, -6.5F, 8.0F, 4.0F, 8.0F),
            PartPose.offsetAndRotation(-15.6F, 2.0F, -19.0F, 0.0F, 0.122173F, 0.0F));

        PartDefinition indexJoint = index.addOrReplaceChild("indexJoint", CubeListBuilder.create()
            .texOffs(200, 120).addBox(-4.5F, -6.5F, -14.0F, 9.0F, 13.0F, 15.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition indexTip = indexJoint.addOrReplaceChild("indexTip", CubeListBuilder.create()
            .texOffs(0, 212).addBox(-4.0F, -5.0F, -14.0F, 8.0F, 11.0F, 12.0F)
            .texOffs(28, 247).addBox(-3.0F, -6.0F, -13.0F, 6.0F, 2.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, -13.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition middle = hand.addOrReplaceChild("middle", CubeListBuilder.create()
            .texOffs(88, 100).addBox(-5.0F, -8.2F, -17.0F, 10.0F, 15.0F, 19.0F)
            .texOffs(54, 118).addBox(-4.0F, -10.6F, -6.5F, 8.0F, 4.0F, 8.0F),
            PartPose.offsetAndRotation(-5.2F, 2.0F, -19.0F, 0.0F, 0.034907F, 0.0F));

        PartDefinition middleJoint = middle.addOrReplaceChild("middleJoint", CubeListBuilder.create()
            .texOffs(0, 138).addBox(-4.5F, -6.5F, -16.0F, 9.0F, 13.0F, 17.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition middleTip = middleJoint.addOrReplaceChild("middleTip", CubeListBuilder.create()
            .texOffs(40, 188).addBox(-4.0F, -5.0F, -14.0F, 8.0F, 11.0F, 12.0F)
            .texOffs(54, 247).addBox(-3.0F, -6.0F, -13.0F, 6.0F, 2.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition ring = hand.addOrReplaceChild("ring", CubeListBuilder.create()
            .texOffs(146, 120).addBox(-5.0F, -8.2F, -15.0F, 10.0F, 15.0F, 17.0F)
            .texOffs(0, 235).addBox(-4.0F, -10.6F, -6.5F, 8.0F, 4.0F, 8.0F),
            PartPose.offsetAndRotation(5.2F, 2.0F, -19.0F, 0.0F, -0.069813F, 0.0F));

        PartDefinition ringJoint = ring.addOrReplaceChild("ringJoint", CubeListBuilder.create()
            .texOffs(200, 148).addBox(-4.5F, -6.5F, -14.0F, 9.0F, 13.0F, 15.0F)
            .texOffs(112, 134).addBox(-5.0F, -7.35F, -6.0F, 10.0F, 14.0F, 4.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -14.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition ringTip = ringJoint.addOrReplaceChild("ringTip", CubeListBuilder.create()
            .texOffs(70, 164).addBox(-4.0F, -5.0F, -14.0F, 8.0F, 11.0F, 12.0F)
            .texOffs(80, 245).addBox(-3.0F, -6.0F, -13.0F, 6.0F, 2.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, -13.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition little = hand.addOrReplaceChild("little", CubeListBuilder.create()
            .texOffs(210, 48).addBox(-5.0F, -8.2F, -11.0F, 10.0F, 15.0F, 13.0F)
            .texOffs(32, 235).addBox(-4.0F, -10.6F, -6.5F, 8.0F, 4.0F, 8.0F),
            PartPose.offsetAndRotation(15.6F, 2.0F, -19.0F, 0.0F, -0.20944F, 0.0F));

        PartDefinition littleJoint = little.addOrReplaceChild("littleJoint", CubeListBuilder.create()
            .texOffs(0, 188).addBox(-4.5F, -6.5F, -10.0F, 9.0F, 13.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition littleTip = littleJoint.addOrReplaceChild("littleTip", CubeListBuilder.create()
            .texOffs(40, 211).addBox(-4.0F, -5.0F, -14.0F, 8.0F, 11.0F, 12.0F)
            .texOffs(80, 187).addBox(-3.0F, -6.0F, -13.0F, 6.0F, 2.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, -9.0F, 0.0F, 0.0F, 0.0F));

        PartDefinition thumb = hand.addOrReplaceChild("thumb", CubeListBuilder.create()
            .texOffs(170, 83).addBox(-7.0F, -8.2F, -19.0F, 14.0F, 16.0F, 21.0F),
            PartPose.offsetAndRotation(-16.0F, 1.0F, 11.0F, 0.0F, 0.750492F, 0.0F));

        PartDefinition pad = thumb.addOrReplaceChild("pad", CubeListBuilder.create()
            .texOffs(54, 134).addBox(-6.0F, -6.3F, -16.0F, 12.0F, 13.0F, 17.0F)
            .texOffs(64, 234).addBox(-4.0F, -7.0F, -15.0F, 8.0F, 2.0F, 9.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, -18.0F, 0.0F, -0.349066F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }
}
