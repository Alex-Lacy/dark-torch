package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PitchSerpentHeadModel extends EntityModel<LivingEntityRenderState> {
    public PitchSerpentHeadModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition skull = root.addOrReplaceChild("skull",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -4F, -8F, 9F, 6F, 8F)
                        .texOffs(34, 0).addBox(-4F, -3.12F, -12.5F, 8F, 5F, 7F)
                        .texOffs(182, 0).addBox(-3F, -4.5F, -10.5F, 6F, 2F, 7F)
                        .texOffs(64, 0).addBox(-5F, -4.3F, -1.2F, 10F, 9F, 3F)
                        .texOffs(208, 0).addBox(-3.5F, 1.5F, -11.91F, 7F, 1F, 8F)
                        .texOffs(38, 14).addBox(-5.5F, -1F, -1F, 1F, 2F, 2F)
                        .texOffs(30, 14).addBox(-4.9F, -2F, -7.5F, 1F, 2F, 3F)
                        .texOffs(0, 14).addBox(-5F, -3.2F, -8.3F, 2F, 2F, 5F)
                        .texOffs(238, 0).addBox(-5F, 0F, -6.5F, 2F, 4F, 5F)
                        .texOffs(44, 14).addBox(-4.05F, 2F, -11.1F, 1F, 3F, 1F)
                        .texOffs(52, 14).addBox(-4.12F, 2F, -9.1F, 1F, 2F, 1F)
                        .texOffs(38, 14).addBox(4.5F, -1F, -1F, 1F, 2F, 2F)
                        .texOffs(30, 14).addBox(3.9F, -2F, -7.5F, 1F, 2F, 3F)
                        .texOffs(0, 14).addBox(3F, -3.2F, -8.3F, 2F, 2F, 5F)
                        .texOffs(238, 0).addBox(3F, 0F, -6.5F, 2F, 4F, 5F)
                        .texOffs(44, 14).addBox(3.05F, 2F, -11.1F, 1F, 3F, 1F)
                        .texOffs(52, 14).addBox(3.12F, 2F, -9.1F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(0F, 24F, 4F, 0F, 0F, 0F));
        skull.addOrReplaceChild("strand_right",
                CubeListBuilder.create()
                        .texOffs(48, 14).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-3.35F, 1.9F, -8.4F, 0.253073F, 0F, 0F));
        skull.addOrReplaceChild("strand_left",
                CubeListBuilder.create()
                        .texOffs(48, 14).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(3.35F, 1.9F, -6.4F, 0.253073F, 0F, 0F));
        PartDefinition jaw = skull.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-4F, 0.55F, -10F, 8F, 2F, 10F)
                        .texOffs(126, 0).addBox(-3F, 0.1F, -9.5F, 6F, 1F, 9F)
                        .texOffs(156, 0).addBox(-2.5F, 2F, -8.2F, 5F, 2F, 8F),
                PartPose.offsetAndRotation(0F, 2F, -2F, 0.506145F, 0F, 0F));
        jaw.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(14, 14).addBox(-1F, -0.6F, -6F, 2F, 1F, 6F)
                        .texOffs(56, 14).addBox(-1.46F, -0.55F, -7.8F, 1F, 1F, 2F)
                        .texOffs(56, 14).addBox(0.46F, -0.55F, -7.8F, 1F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0.15F, -2F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
