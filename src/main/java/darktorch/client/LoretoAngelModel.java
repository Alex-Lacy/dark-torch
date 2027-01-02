package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LoretoAngelModel extends EntityModel<LivingEntityRenderState> {
    public LoretoAngelModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("habit", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -5.0F, -2.5F, 8.0F, 7.0F, 5.0F)
                .texOffs(26, 0).addBox(-4.5F, 1.0F, -3.0F, 9.0F, 3.0F, 6.0F)
                .texOffs(56, 0).addBox(-4.5F, -5.4F, -3.0F, 9.0F, 2.0F, 6.0F)
                .texOffs(86, 0).addBox(-1.5F, -4.15F, -3.3F, 3.0F, 8.0F, 1.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-4.0F, -5.5F, -4.12F, 8.0F, 6.0F, 7.0F)
                .texOffs(0, 13).addBox(-4.5F, -6.5F, -4.4F, 9.0F, 2.0F, 8.0F)
                .texOffs(34, 13).addBox(-0.95F, -2.9F, -5.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(42, 13).addBox(-2.7F, -5.8F, -4.9F, 3.0F, 2.0F, 2.0F)
                .texOffs(70, 32).addBox(3.45F, -4.9F, -2.75F, 2.0F, 4.0F, 5.0F)
                .texOffs(84, 32).addBox(-5.45F, -4.9F, -2.75F, 2.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        root.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(52, 13).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(64, 13).addBox(-2.0F, 3.0F, -2.45F, 4.0F, 2.0F, 4.0F),
                PartPose.offset(2.15F, 19.0F, 0.0F));

        root.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(80, 13).addBox(-0.8F, -3.0F, -0.48F, 6.0F, 5.0F, 3.0F)
                .texOffs(98, 13).addBox(4.0F, -5.16F, 0.1F, 3.0F, 7.0F, 2.0F)
                .texOffs(108, 13).addBox(3.3F, 1.0F, 0.25F, 2.0F, 4.0F, 2.0F)
                .texOffs(116, 13).addBox(1.1F, 0.8F, 0.1F, 2.0F, 6.0F, 2.0F)
                .texOffs(0, 23).addBox(5.6F, -6.8F, 0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(3.0F, 13.0F, 2.7F));

        root.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(6, 23).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(18, 23).addBox(-2.0F, 3.3F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 13.0F, 0.0F, -1.221F, 0.4779F, 0.0F));

        root.addOrReplaceChild("leftPalm", CubeListBuilder.create()
                .texOffs(34, 23).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 5.0F)
                .texOffs(52, 23).addBox(-1.9F, -2.3F, -1.4F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(2.1F, 15.3F, -5.6F));

        root.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(62, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(74, 23).addBox(-2.0F, 3.0F, -2.45F, 4.0F, 2.0F, 4.0F),
                PartPose.offset(-2.15F, 19.0F, 0.0F));

        root.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(90, 23).addBox(-5.2F, -3.0F, -0.48F, 6.0F, 5.0F, 3.0F)
                .texOffs(108, 23).addBox(-7.0F, -5.16F, 0.1F, 3.0F, 7.0F, 2.0F)
                .texOffs(118, 23).addBox(-5.3F, 1.0F, 0.25F, 2.0F, 4.0F, 2.0F)
                .texOffs(0, 32).addBox(-3.1F, 0.8F, 0.1F, 2.0F, 6.0F, 2.0F)
                .texOffs(8, 32).addBox(-7.6F, -6.8F, 0.5F, 2.0F, 3.0F, 1.0F),
                PartPose.offset(-3.0F, 13.0F, 2.7F));

        root.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(14, 32).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(26, 32).addBox(-2.0F, 3.3F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 13.0F, 0.0F, -1.221F, -0.4779F, 0.0F));

        root.addOrReplaceChild("rightPalm", CubeListBuilder.create()
                .texOffs(42, 32).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 5.0F)
                .texOffs(60, 32).addBox(-0.1F, -2.3F, -1.4F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(-2.1F, 15.3F, -5.6F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
