package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BlossomSkullModel extends EntityModel<LivingEntityRenderState> {
    public BlossomSkullModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -12.0F, 0.21F, 2.0F, 11.0F, 2.0F)
                .texOffs(8, 0).addBox(-4.0F, -12.0F, -1.6F, 8.0F, 2.0F, 4.0F)
                .texOffs(32, 0).addBox(-3.5F, -9.0F, -1.7F, 7.0F, 1.0F, 3.0F)
                .texOffs(52, 0).addBox(-3.0F, -7.0F, -1.54F, 6.0F, 1.0F, 3.0F)
                .texOffs(70, 0).addBox(-2.5F, -5.0F, -1.33F, 5.0F, 1.0F, 3.0F)
                .texOffs(86, 0).addBox(-3.0F, -2.0F, -1.5F, 6.0F, 2.0F, 3.0F)
                .texOffs(104, 0).addBox(-0.5F, -10.0F, -1.91F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, -0.15708F, 0.0F));

        PartDefinition collar = body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-4.15F, -12.5F, -2.0F, 8.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.10472F));

        PartDefinition ribbon = collar.addOrReplaceChild("ribbon", CubeListBuilder.create()
                .texOffs(26, 13).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 10.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -11.0F, 2.8F, 0.36652F, 0.0F, -0.20944F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 13).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(64, 13).addBox(-3.0F, -2.0F, -3.8F, 6.0F, 2.0F, 5.0F)
                .texOffs(86, 13).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.05236F, 0.15708F, 0.05236F));

        PartDefinition rose = head.addOrReplaceChild("rose", CubeListBuilder.create()
                .texOffs(94, 13).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(106, 13).addBox(-3.0F, -1.6F, -1.4F, 2.0F, 3.0F, 2.0F)
                .texOffs(114, 13).addBox(1.0F, -1.0F, -1.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(0, 27).addBox(-1.4F, -3.0F, -1.3F, 3.0F, 2.0F, 2.0F)
                .texOffs(10, 27).addBox(-1.6F, 1.0F, -1.2F, 3.0F, 2.0F, 2.0F)
                .texOffs(20, 27).addBox(-1.5F, -1.5F, -1.9F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(3.4F, -6.0F, -3.5F, -0.20944F, -0.40143F, 0.45379F));

        PartDefinition sprig = head.addOrReplaceChild("sprig", CubeListBuilder.create()
                .texOffs(28, 27).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(32, 27).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 2.0F, 3.0F)
                .texOffs(44, 27).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, -7.0F, 0.0F, 0.22689F, 0.0F, -0.97738F));

        PartDefinition bud = head.addOrReplaceChild("bud", CubeListBuilder.create()
                .texOffs(52, 27).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(56, 27).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, -6.5F, -0.5F, -0.29671F, 0.0F, 0.22689F));

        PartDefinition sepal = head.addOrReplaceChild("sepal", CubeListBuilder.create()
                .texOffs(64, 27).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F)
                .texOffs(70, 27).addBox(-0.5F, -6.0F, -0.4F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 0.47124F, 0.0F, 1.01229F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(74, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, -0.55851F, 0.0F, 0.12217F));

        PartDefinition bracer = right_arm.addOrReplaceChild("bracer", CubeListBuilder.create()
                .texOffs(82, 27).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.20944F, 0.0F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(94, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(102, 27).addBox(-1.05F, 10.95F, -2.0F, 2.0F, 1.0F, 3.0F)
                .texOffs(112, 27).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-1.7F, 12.0F, 0.0F, 0.0F, 0.13963F, 0.06981F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 41).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, -0.20944F, 0.0F, -0.12217F));

        PartDefinition drawHand = left_arm.addOrReplaceChild("drawHand", CubeListBuilder.create()
                .texOffs(8, 41).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(16, 41).addBox(-1.13F, 4.6F, -1.12F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.50615F, 0.0F, 0.2618F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(24, 41).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(32, 41).addBox(-1.05F, 10.95F, -2.0F, 2.0F, 1.0F, 3.0F)
                .texOffs(42, 41).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(1.7F, 12.0F, 0.0F, 0.0F, -0.13963F, -0.06981F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
