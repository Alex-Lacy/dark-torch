package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MoonDogModel extends EntityModel<LivingEntityRenderState> {
    public MoonDogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -4F, -8F, 7F, 9F, 9F)
                .texOffs(32, 0).addBox(-3F, -3.9F, 0F, 6F, 6F, 8F)
                .texOffs(60, 0).addBox(-3.5F, -4.1F, 5F, 7F, 8F, 5F)
                .texOffs(84, 0).addBox(-3F, -3F, -8.92F, 6F, 9F, 5F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-2F, -5F, -4.9F, 4F, 8F, 6F),
                PartPose.offsetAndRotation(0F, -1F, -6F, 0F, 0F, 0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-3F, -3F, -5F, 6F, 6F, 6F)
                .texOffs(24, 18).addBox(-2F, 0.4F, -9F, 4F, 2F, 5F)
                .texOffs(42, 18).addBox(-1.5F, 0.1F, -9.6F, 3F, 1F, 1F),
                PartPose.offset(0F, -3F, -4.9F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(50, 18).addBox(-1.5F, 0F, -4F, 3F, 1F, 4F),
                PartPose.offset(0F, 2.4F, -4.7F));
        PartDefinition earRight = head.addOrReplaceChild("earRight", CubeListBuilder.create()
                .texOffs(64, 18).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(74, 18).addBox(-0.5F, -4.92F, -0.96F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(-2F, -2.5F, -2F, -0.15708F, 0F, -0.36652F));
        PartDefinition earLeft = head.addOrReplaceChild("earLeft", CubeListBuilder.create()
                .texOffs(80, 18).addBox(-1.5F, -4F, -1F, 3F, 5F, 2F)
                .texOffs(90, 18).addBox(-0.5F, -4.92F, -0.96F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(2F, -2.5F, -2F, -0.15708F, 0F, 0.36652F));
        PartDefinition ruff0 = neck.addOrReplaceChild("ruff0", CubeListBuilder.create()
                .texOffs(96, 18).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(0F, -6F, -3.72F, -0.55851F, 0F, 0F));
        PartDefinition ruff1 = neck.addOrReplaceChild("ruff1", CubeListBuilder.create()
                .texOffs(110, 18).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(2.12132F, -5.12132F, -3.37F, -0.55851F, 0F, 0.7854F));
        PartDefinition ruff2 = neck.addOrReplaceChild("ruff2", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(3F, -3F, -3.72F, -0.55851F, 0F, 1.5708F));
        PartDefinition ruff3 = neck.addOrReplaceChild("ruff3", CubeListBuilder.create()
                .texOffs(14, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(2.12132F, -0.87868F, -3.37F, -0.55851F, 0F, 2.35619F));
        PartDefinition ruff4 = neck.addOrReplaceChild("ruff4", CubeListBuilder.create()
                .texOffs(28, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(0F, 0F, -3.72F, -0.55851F, 0F, 3.14159F));
        PartDefinition ruff5 = neck.addOrReplaceChild("ruff5", CubeListBuilder.create()
                .texOffs(42, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(-2.12132F, -0.87868F, -3.37F, -0.55851F, 0F, 3.92699F));
        PartDefinition ruff6 = neck.addOrReplaceChild("ruff6", CubeListBuilder.create()
                .texOffs(56, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(-3F, -3F, -3.72F, -0.55851F, 0F, 4.71239F));
        PartDefinition ruff7 = neck.addOrReplaceChild("ruff7", CubeListBuilder.create()
                .texOffs(70, 30).addBox(-2.5F, -5F, -1F, 5F, 6F, 2F),
                PartPose.offsetAndRotation(-2.12132F, -5.12132F, -3.37F, -0.55851F, 0F, 5.49779F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(84, 30).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(0F, -2F, 9F, -0.68068F, 0F, 0F));
        PartDefinition brush = tail.addOrReplaceChild("brush", CubeListBuilder.create()
                .texOffs(104, 30).addBox(-2F, -2F, 0F, 4F, 4F, 7F)
                .texOffs(0, 41).addBox(-1F, -1F, 6.92F, 2F, 2F, 3F),
                PartPose.offsetAndRotation(0F, 0F, 6F, 0.33161F, 0F, 0F));
        PartDefinition foreRight = body.addOrReplaceChild("foreRight", CubeListBuilder.create()
                .texOffs(10, 41).addBox(-1.5F, -2F, -2F, 3F, 8F, 4F),
                PartPose.offsetAndRotation(-2.85F, 1F, -6.22F, 0F, 0F, 0F));
        PartDefinition foreRightShin = foreRight.addOrReplaceChild("foreRightShin", CubeListBuilder.create()
                .texOffs(24, 41).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition foreRightPaw = foreRightShin.addOrReplaceChild("foreRightPaw", CubeListBuilder.create()
                .texOffs(32, 41).addBox(-1.08F, 0F, -1.16F, 2F, 1F, 2F)
                .texOffs(40, 41).addBox(-1.5F, 1F, -2.25F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 6.05F, 0F, 0F, 0F, 0F));
        PartDefinition hindRight = body.addOrReplaceChild("hindRight", CubeListBuilder.create()
                .texOffs(52, 41).addBox(-1.5F, -2F, -2.5F, 3F, 8F, 5F),
                PartPose.offsetAndRotation(-2.85F, 1F, 6.22F, -0.31416F, 0F, 0F));
        PartDefinition hindRightShin = hindRight.addOrReplaceChild("hindRightShin", CubeListBuilder.create()
                .texOffs(68, 41).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.66323F, 0F, 0F));
        PartDefinition hindRightPaw = hindRightShin.addOrReplaceChild("hindRightPaw", CubeListBuilder.create()
                .texOffs(76, 41).addBox(-1.08F, 0F, -1.16F, 2F, 2F, 2F)
                .texOffs(84, 41).addBox(-1.5F, 1.55F, -2.25F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.34907F, 0F, 0F));
        PartDefinition foreLeft = body.addOrReplaceChild("foreLeft", CubeListBuilder.create()
                .texOffs(96, 41).addBox(-1.5F, -2F, -2F, 3F, 8F, 4F),
                PartPose.offsetAndRotation(2.85F, 1F, -6.22F, 0F, 0F, 0F));
        PartDefinition foreLeftShin = foreLeft.addOrReplaceChild("foreLeftShin", CubeListBuilder.create()
                .texOffs(110, 41).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition foreLeftPaw = foreLeftShin.addOrReplaceChild("foreLeftPaw", CubeListBuilder.create()
                .texOffs(118, 41).addBox(-1.08F, 0F, -1.16F, 2F, 1F, 2F)
                .texOffs(0, 54).addBox(-1.5F, 1F, -2.25F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 6.05F, 0F, 0F, 0F, 0F));
        PartDefinition hindLeft = body.addOrReplaceChild("hindLeft", CubeListBuilder.create()
                .texOffs(12, 54).addBox(-1.5F, -2F, -2.5F, 3F, 8F, 5F),
                PartPose.offsetAndRotation(2.85F, 1F, 6.22F, -0.31416F, 0F, 0F));
        PartDefinition hindLeftShin = hindLeft.addOrReplaceChild("hindLeftShin", CubeListBuilder.create()
                .texOffs(28, 54).addBox(-1F, 0F, -1F, 2F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.66323F, 0F, 0F));
        PartDefinition hindLeftPaw = hindLeftShin.addOrReplaceChild("hindLeftPaw", CubeListBuilder.create()
                .texOffs(36, 54).addBox(-1.08F, 0F, -1.16F, 2F, 2F, 2F)
                .texOffs(44, 54).addBox(-1.5F, 1.55F, -2.25F, 3F, 1F, 3F),
                PartPose.offsetAndRotation(0F, 6F, 0F, -0.34907F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 256);
    }
}
