package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ArrowSnakeModel extends EntityModel<LivingEntityRenderState> {
    public ArrowSnakeModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition throat = root.addOrReplaceChild("throat", CubeListBuilder.create(),
                PartPose.offset(0F, 22.45F, -8F));
        PartDefinition head = throat.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition upper = head.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.49F, -14F, 3F, 2F, 14F)
                .texOffs(34, 0).addBox(-1F, -1.46F, -16F, 2F, 2F, 3F)
                .texOffs(44, 0).addBox(-0.5F, -0.96F, -17F, 1F, 1F, 2F)
                .texOffs(50, 0).addBox(-0.51F, -1.87F, -12F, 1F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lower = head.addOrReplaceChild("lower", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.48F, 0.52F, -14.06F, 3F, 1F, 14F)
                .texOffs(104, 0).addBox(-0.98F, 0.55F, -15.94F, 2F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightEye = upper.addOrReplaceChild("rightEye", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-0.5F, -1F, -2F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(-1.47F, -0.53F, -11F, 0F, 0.18F, 0F));
        PartDefinition leftEye = upper.addOrReplaceChild("leftEye", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-0.5F, -1F, -2F, 1F, 2F, 4F),
                PartPose.offsetAndRotation(1.47F, -0.53F, -11F, 0F, -0.18F, 0F));
        PartDefinition link1 = throat.addOrReplaceChild("link1", CubeListBuilder.create()
                .texOffs(10, 16).addBox(-1.535F, -1.5F, -0.48F, 3F, 3F, 5F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition link2 = link1.addOrReplaceChild("link2", CubeListBuilder.create()
                .texOffs(26, 16).addBox(-1.455F, -1.46F, -0.48F, 3F, 3F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link3 = link2.addOrReplaceChild("link3", CubeListBuilder.create()
                .texOffs(42, 16).addBox(-1.535F, -1.5F, -0.48F, 3F, 3F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link4 = link3.addOrReplaceChild("link4", CubeListBuilder.create()
                .texOffs(58, 16).addBox(-1.455F, -1.46F, -0.48F, 3F, 3F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link5 = link4.addOrReplaceChild("link5", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-1.535F, -0.55F, -0.48F, 3F, 2F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link6 = link5.addOrReplaceChild("link6", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-0.955F, -0.51F, -0.48F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link7 = link6.addOrReplaceChild("link7", CubeListBuilder.create()
                .texOffs(104, 16).addBox(-1.035F, -0.55F, -0.48F, 2F, 2F, 5F),
                PartPose.offset(0F, 0F, 4F));
        PartDefinition link8 = link7.addOrReplaceChild("link8", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-0.455F, 0.48F, -0.48F, 1F, 1F, 5F),
                PartPose.offset(0F, 0F, 4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
