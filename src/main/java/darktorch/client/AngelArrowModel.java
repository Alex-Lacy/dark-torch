package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AngelArrowModel extends EntityModel<LivingEntityRenderState> {
    public AngelArrowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition lance = root.addOrReplaceChild("lance", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -17F, 1F, 1F, 3F)
                .texOffs(8, 0).addBox(-1.5F, -1F, -14F, 3F, 2F, 4F)
                .texOffs(22, 0).addBox(-2.5F, -1.5F, -10F, 5F, 3F, 5F)
                .texOffs(42, 0).addBox(-2F, -2F, -5F, 4F, 4F, 2F)
                .texOffs(54, 0).addBox(-1.5F, -1.5F, -3F, 3F, 3F, 18F)
                .texOffs(96, 0).addBox(-2F, -2F, 15F, 4F, 4F, 2F),
                PartPose.offset(0F, 8F, 0F));

        PartDefinition rightWing = lance.addOrReplaceChild("rightWing", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-1F, -1F, 0F, 1F, 2F, 11F)
                .texOffs(24, 21).addBox(-3F, -0.5F, 2F, 2F, 1F, 10F)
                .texOffs(48, 21).addBox(-5F, -0.5F, 5F, 2F, 1F, 9F),
                PartPose.offsetAndRotation(-2F, 0F, -9F, 0F, -0.42F, 0F));

        PartDefinition lower = lance.addOrReplaceChild("lower", CubeListBuilder.create()
                .texOffs(70, 21).addBox(-0.5F, -4.5F, 7F, 1F, 3F, 9F)
                .texOffs(90, 21).addBox(-0.5F, -6.5F, 10F, 1F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition rightVane = lance.addOrReplaceChild("rightVane", CubeListBuilder.create()
                .texOffs(106, 21).addBox(-4.5F, -0.5F, 9F, 3F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition leftWing = lance.addOrReplaceChild("leftWing", CubeListBuilder.create()
                .texOffs(0, 34).addBox(0F, -1F, 0F, 1F, 2F, 11F)
                .texOffs(24, 34).addBox(1F, -0.5F, 2F, 2F, 1F, 10F)
                .texOffs(48, 34).addBox(3F, -0.5F, 5F, 2F, 1F, 9F),
                PartPose.offsetAndRotation(2F, 0F, -9F, 0F, 0.42F, 0F));

        PartDefinition upper = lance.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(70, 34).addBox(-0.5F, 1.5F, 7F, 1F, 3F, 9F)
                .texOffs(90, 34).addBox(-0.5F, 4.5F, 10F, 1F, 2F, 7F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition leftVane = lance.addOrReplaceChild("leftVane", CubeListBuilder.create()
                .texOffs(106, 34).addBox(1.5F, -0.5F, 9F, 3F, 1F, 6F),
                PartPose.offset(0F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
