package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StoneArcherModel extends EntityModel<LivingEntityRenderState> {
    public StoneArcherModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition foot = root.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7F, -3F, -6F, 14F, 3F, 12F)
                .texOffs(52, 0).addBox(-6F, -5F, -5F, 12F, 2F, 10F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition shaft = foot.addOrReplaceChild("shaft", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-5F, -9F, -4F, 10F, 9F, 8F)
                .texOffs(36, 15).addBox(-3F, -9F, -5F, 6F, 9F, 1F)
                .texOffs(36, 15).addBox(-3F, -9F, 4F, 6F, 9F, 1F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition mantle = shaft.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(50, 15).addBox(-5F, -7F, -4F, 10F, 7F, 8F)
                .texOffs(0, 32).addBox(-6F, -3F, -5F, 12F, 3F, 10F)
                .texOffs(44, 32).addBox(-7F, -8F, -5F, 14F, 3F, 10F)
                .texOffs(92, 32).addBox(-4F, -9F, -4F, 8F, 1F, 8F),
                PartPose.offset(0F, -9F, 0F));
        PartDefinition head = mantle.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-4F, -5F, -4F, 8F, 5F, 8F)
                .texOffs(32, 45).addBox(-5F, -7F, -5F, 10F, 2F, 10F)
                .texOffs(72, 45).addBox(-3F, -9F, -3F, 6F, 2F, 6F)
                .texOffs(96, 45).addBox(-5F, -5F, -5F, 2F, 5F, 8F)
                .texOffs(96, 45).addBox(3F, -5F, -5F, 2F, 5F, 8F),
                PartPose.offset(0F, -9F, 0F));
        PartDefinition bowArm = mantle.addOrReplaceChild("bowArm", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-2F, -2F, -9F, 4F, 4F, 10F)
                .texOffs(28, 58).addBox(-1.5F, -2.5F, -11F, 4F, 5F, 3F)
                .texOffs(42, 58).addBox(-3.2F, -2F, -14F, 5F, 4F, 3F)
                .texOffs(58, 58).addBox(-3F, -5F, -14.5F, 2F, 10F, 2F),
                PartPose.offsetAndRotation(7F, -6F, -2F, 0.314159F, 0F, 0.523599F));
        PartDefinition upper = bowArm.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(66, 58).addBox(-0.93F, -7F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-2F, -4F, -13.5F, -0.36F, 0F, 0F));
        PartDefinition upperTip = bowArm.addOrReplaceChild("upperTip", CubeListBuilder.create()
                .texOffs(74, 58).addBox(-1.04F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-2F, -10.3F, -11F, -0.77F, 0F, 0F));
        PartDefinition upperCord = bowArm.addOrReplaceChild("upperCord", CubeListBuilder.create()
                .texOffs(82, 58).addBox(-0.5F, 0F, -0.5F, 1F, 13F, 1F),
                PartPose.offset(-2F, -13F, -8.3F));
        PartDefinition lower = bowArm.addOrReplaceChild("lower", CubeListBuilder.create()
                .texOffs(66, 58).addBox(-0.93F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(-2F, 4F, -13.5F, 0.36F, 0F, 0F));
        PartDefinition lowerTip = bowArm.addOrReplaceChild("lowerTip", CubeListBuilder.create()
                .texOffs(74, 58).addBox(-1.04F, 0F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-2F, 10.3F, -11F, 0.77F, 0F, 0F));
        PartDefinition lowerCord = bowArm.addOrReplaceChild("lowerCord", CubeListBuilder.create()
                .texOffs(82, 58).addBox(-0.5F, -13F, -0.5F, 1F, 13F, 1F),
                PartPose.offset(-2F, 13F, -8.3F));
        PartDefinition release = bowArm.addOrReplaceChild("release", CubeListBuilder.create()
                .texOffs(86, 58).addBox(-2F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-3F, 0F, -8.3F));
        PartDefinition elbow = mantle.addOrReplaceChild("elbow", CubeListBuilder.create()
                .texOffs(98, 58).addBox(-2F, -2F, -7F, 4F, 4F, 9F)
                .texOffs(0, 72).addBox(-2.5F, -2.5F, -8F, 5F, 5F, 3F),
                PartPose.offsetAndRotation(-6.0F, -6.0F, -2.0F, 0.0481F, -0.222238F, 0.0F));
        PartDefinition wrist = mantle.addOrReplaceChild("wrist", CubeListBuilder.create()
                .texOffs(16, 72).addBox(-2F, -1.5F, -8F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(-4.348814F, -5.639391F, -9.307089F, 0.0481F, -1.492401F, 0.0F));
        PartDefinition grit0 = foot.addOrReplaceChild("grit0", CubeListBuilder.create()
                .texOffs(42, 72).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-6F, -19F, -5.42F));
        PartDefinition grit1 = foot.addOrReplaceChild("grit1", CubeListBuilder.create()
                .texOffs(42, 72).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-1F, -19F, -5.42F));
        PartDefinition grit2 = foot.addOrReplaceChild("grit2", CubeListBuilder.create()
                .texOffs(42, 72).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(4F, -19F, -5.42F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
