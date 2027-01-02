package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class OilTickModel extends EntityModel<LivingEntityRenderState> {
    public OilTickModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition mouth = root.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F)
                        .texOffs(4, 0).addBox(-1.5F, -4.35F, -0.8F, 3F, 3F, 5F),
                PartPose.offset(0F, 24F, -3F));
        PartDefinition belly = mouth.addOrReplaceChild("belly",
                CubeListBuilder.create(),
                PartPose.offset(0F, -0.95F, 1.5F));
        belly.addOrReplaceChild("sack",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-2.5F, -2.5F, -2.5F, 5F, 5F, 5F),
                PartPose.offset(0F, -2.5F, 2.5F));
        belly.addOrReplaceChild("lantern",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F)
                        .texOffs(52, 0).addBox(-1F, -2.3F, -1F, 2F, 1F, 2F)
                        .texOffs(52, 0).addBox(-1F, 1.3F, -1F, 2F, 1F, 2F)
                        .texOffs(0, 10).addBox(-1F, -1F, -2.3F, 2F, 2F, 1F)
                        .texOffs(0, 10).addBox(-1F, -1F, 1.3F, 2F, 2F, 1F)
                        .texOffs(6, 10).addBox(-2.3F, -1F, -1F, 1F, 2F, 2F)
                        .texOffs(6, 10).addBox(1.3F, -1F, -1F, 1F, 2F, 2F),
                PartPose.offset(0F, -2.5F, 2.5F));
        mouth.addOrReplaceChild("leftHook0",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-0.28F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(1.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(1.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1F, -2.45F, 0.45F, 0F, 0.6458F, -0.1222F));
        mouth.addOrReplaceChild("leftHook1",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-0.28F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(1.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(1.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1F, -2.45F, 1.26F, 0F, -0.1745F, -0.1222F));
        mouth.addOrReplaceChild("leftHook2",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-0.28F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(1.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(1.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(1F, -2.45F, 2.07F, 0F, -0.9948F, -0.1222F));
        mouth.addOrReplaceChild("rightHook0",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-2.72F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(-2.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(-2.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1F, -2.45F, 0.45F, 0F, -0.6458F, 0.1222F));
        mouth.addOrReplaceChild("rightHook1",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-2.72F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(-2.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(-2.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1F, -2.45F, 1.26F, 0F, 0.1745F, 0.1222F));
        mouth.addOrReplaceChild("rightHook2",
                CubeListBuilder.create()
                        .texOffs(12, 10).addBox(-2.72F, -0.5F, -0.5F, 3F, 1F, 1F)
                        .texOffs(20, 10).addBox(-2.68F, -0.39F, -0.46F, 1F, 3F, 1F)
                        .texOffs(24, 10).addBox(-2.08F, 1.59F, -1.05F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(-1F, -2.45F, 2.07F, 0F, 0.9948F, 0.1222F));
        mouth.addOrReplaceChild("drop0",
                CubeListBuilder.create()
                        .texOffs(28, 10).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-0.56F, -3F, 2F));
        mouth.addOrReplaceChild("drop2",
                CubeListBuilder.create()
                        .texOffs(28, 10).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0.56F, -3F, 2F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
