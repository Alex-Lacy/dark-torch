package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MareModel extends EntityModel<LivingEntityRenderState> {
    public MareModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition husk = root.addOrReplaceChild("husk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -4.0F, -6.0F, 10.0F, 7.0F, 13.0F)
                .texOffs(46, 0).addBox(-4.0F, 2.0F, -5.0F, 8.0F, 3.0F, 10.0F)
                .texOffs(82, 0).addBox(-3.0F, -5.0F, -5.0F, 6.0F, 2.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition neck = husk.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(116, 0).addBox(-2.5F, -12.0F, -3.0F, 5.0F, 13.0F, 6.0F)
                .texOffs(138, 0).addBox(-1.0F, -11.0F, 2.0F, 2.0F, 11.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, -0.48869F, 0.0F, 0.0F));
        PartDefinition throat = neck.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(148, 0).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 13.0F, 4.0F)
                .texOffs(164, 0).addBox(-1.5F, -11.0F, 1.0F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 1.18682F, 0.0F, 0.0F));
        PartDefinition head = throat.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(176, 0).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 9.0F, 7.0F)
                .texOffs(210, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 7.0F, 3.0F)
                .texOffs(232, 0).addBox(-3.0F, 3.0F, -5.0F, 6.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.48869F, 0.0F, -0.10472F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2.5F, 2.0F, -5.15F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition earLeft = head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(28, 20).addBox(-0.5F, -10.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -3.0F, 0.0F, -0.55851F, 0.0F, 0.85521F));
        PartDefinition threadLeft = jaw.addOrReplaceChild("threadLeft", CubeListBuilder.create()
                .texOffs(32, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(1.8F, 4.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ribLeft0 = husk.addOrReplaceChild("ribLeft0", CubeListBuilder.create()
                .texOffs(36, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(4.7F, -3.0F, -4.0F, 0.17453F, 0.0F, -0.19199F));
        PartDefinition ribLeft1 = husk.addOrReplaceChild("ribLeft1", CubeListBuilder.create()
                .texOffs(44, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(4.7F, -3.0F, -1.0F, 0.17453F, 0.0F, -0.19199F));
        PartDefinition ribLeft2 = husk.addOrReplaceChild("ribLeft2", CubeListBuilder.create()
                .texOffs(52, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(4.7F, -3.0F, 2.0F, 0.17453F, 0.0F, -0.19199F));
        PartDefinition ribLeft3 = husk.addOrReplaceChild("ribLeft3", CubeListBuilder.create()
                .texOffs(60, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(4.7F, -3.0F, 5.0F, 0.17453F, 0.0F, -0.19199F));
        PartDefinition foreLeft = husk.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(68, 20).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(4.8F, 0.0F, -4.8F, -0.45379F, 0.0F, -0.87266F));
        PartDefinition foreLeftShin = foreLeft.addOrReplaceChild("foreLeftShin", CubeListBuilder.create()
                .texOffs(80, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(88, 20).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.45379F, 0.0F, 1.0821F));
        PartDefinition midLeft = husk.addOrReplaceChild("midLeft", CubeListBuilder.create()
                .texOffs(102, 20).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(4.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.87266F));
        PartDefinition midLeftShin = midLeft.addOrReplaceChild("midLeftShin", CubeListBuilder.create()
                .texOffs(114, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(122, 20).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 1.0821F));
        PartDefinition rearLeft = husk.addOrReplaceChild("rearLeft", CubeListBuilder.create()
                .texOffs(136, 20).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(4.8F, 0.0F, 4.8F, 0.45379F, 0.0F, -0.87266F));
        PartDefinition rearLeftShin = rearLeft.addOrReplaceChild("rearLeftShin", CubeListBuilder.create()
                .texOffs(148, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(156, 20).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.45379F, 0.0F, 1.0821F));
        PartDefinition earRight = head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(170, 20).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(178, 20).addBox(-0.5F, -10.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, -0.55851F, 0.0F, -0.85521F));
        PartDefinition threadRight = jaw.addOrReplaceChild("threadRight", CubeListBuilder.create()
                .texOffs(182, 20).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-1.8F, 4.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ribRight0 = husk.addOrReplaceChild("ribRight0", CubeListBuilder.create()
                .texOffs(186, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.7F, -3.0F, -4.0F, 0.17453F, 0.0F, 0.19199F));
        PartDefinition ribRight1 = husk.addOrReplaceChild("ribRight1", CubeListBuilder.create()
                .texOffs(194, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.7F, -3.0F, -1.0F, 0.17453F, 0.0F, 0.19199F));
        PartDefinition ribRight2 = husk.addOrReplaceChild("ribRight2", CubeListBuilder.create()
                .texOffs(202, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.7F, -3.0F, 2.0F, 0.17453F, 0.0F, 0.19199F));
        PartDefinition ribRight3 = husk.addOrReplaceChild("ribRight3", CubeListBuilder.create()
                .texOffs(210, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.7F, -3.0F, 5.0F, 0.17453F, 0.0F, 0.19199F));
        PartDefinition foreRight = husk.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(218, 20).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-4.8F, 0.0F, -4.8F, -0.45379F, 0.0F, 0.87266F));
        PartDefinition foreRightShin = foreRight.addOrReplaceChild("foreRightShin", CubeListBuilder.create()
                .texOffs(230, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(238, 20).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.45379F, 0.0F, -1.0821F));
        PartDefinition midRight = husk.addOrReplaceChild("midRight", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-4.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.87266F));
        PartDefinition midRightShin = midRight.addOrReplaceChild("midRightShin", CubeListBuilder.create()
                .texOffs(12, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(20, 32).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -1.0821F));
        PartDefinition rearRight = husk.addOrReplaceChild("rearRight", CubeListBuilder.create()
                .texOffs(34, 32).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-4.8F, 0.0F, 4.8F, 0.45379F, 0.0F, 0.87266F));
        PartDefinition rearRightShin = rearRight.addOrReplaceChild("rearRightShin", CubeListBuilder.create()
                .texOffs(46, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(54, 32).addBox(-1.5F, 8.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.45379F, 0.0F, -1.0821F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
