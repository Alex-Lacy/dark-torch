package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SunMaskModel extends EntityModel<LivingEntityRenderState> {
    public SunMaskModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition stalk = root.addOrReplaceChild("stalk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, -20F, -1F, 2F, 20F, 2F)
                .texOffs(8, 0).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F),
                PartPose.offset(0F, 24F, 0F));

        PartDefinition east = stalk.addOrReplaceChild("east", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-1.5F, -7F, -0.5F, 3F, 7F, 1F)
                .texOffs(28, 0).addBox(-1F, -9F, -0.45F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0.174533F, 0F, 0.959931F));

        PartDefinition west = stalk.addOrReplaceChild("west", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.5F, -7F, -0.5F, 3F, 7F, 1F)
                .texOffs(42, 0).addBox(-1F, -9F, -0.45F, 2F, 2F, 1F),
                PartPose.offsetAndRotation(0F, -8F, 0F, -0.174533F, 0F, -0.959931F));

        PartDefinition flower = stalk.addOrReplaceChild("flower", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-5F, -5F, -1F, 10F, 10F, 3F)
                .texOffs(74, 0).addBox(-5.5F, -5F, -3F, 11F, 9F, 2F)
                .texOffs(100, 0).addBox(-3.5F, 3.8F, -2.9F, 7F, 2F, 2F)
                .texOffs(118, 0).addBox(-0.5F, -1F, -4F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -20.25F, 0F, -0.383972F, 0.977384F, 0F));

        PartDefinition dawn = flower.addOrReplaceChild("dawn", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-1.5F, 0F, -0.15F, 3F, 2F, 1F),
                PartPose.offset(-3F, -1F, -3.06F));

        PartDefinition dusk = flower.addOrReplaceChild("dusk", CubeListBuilder.create()
                .texOffs(8, 22).addBox(-1.5F, 0F, -0.15F, 3F, 2F, 1F),
                PartPose.offset(3F, -1F, -3.06F));

        PartDefinition ray0 = flower.addOrReplaceChild("ray0", CubeListBuilder.create()
                .texOffs(16, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 0F));

        PartDefinition ray1 = flower.addOrReplaceChild("ray1", CubeListBuilder.create()
                .texOffs(24, 22).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 0.392699F));

        PartDefinition ray2 = flower.addOrReplaceChild("ray2", CubeListBuilder.create()
                .texOffs(32, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 0.785398F));

        PartDefinition ray3 = flower.addOrReplaceChild("ray3", CubeListBuilder.create()
                .texOffs(40, 22).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 1.1781F));

        PartDefinition ray4 = flower.addOrReplaceChild("ray4", CubeListBuilder.create()
                .texOffs(48, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 1.5708F));

        PartDefinition ray5 = flower.addOrReplaceChild("ray5", CubeListBuilder.create()
                .texOffs(56, 22).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 1.96349F));

        PartDefinition ray6 = flower.addOrReplaceChild("ray6", CubeListBuilder.create()
                .texOffs(64, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 2.35619F));

        PartDefinition ray7 = flower.addOrReplaceChild("ray7", CubeListBuilder.create()
                .texOffs(72, 22).addBox(-1.5F, -10F, -0.5F, 3F, 6F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 2.74889F));

        PartDefinition ray8 = flower.addOrReplaceChild("ray8", CubeListBuilder.create()
                .texOffs(80, 22).addBox(-1.5F, -11F, -0.5F, 3F, 7F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 3.14159F));

        PartDefinition ray9 = flower.addOrReplaceChild("ray9", CubeListBuilder.create()
                .texOffs(88, 22).addBox(-1.5F, -10F, -0.5F, 3F, 6F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 3.53429F));

        PartDefinition ray10 = flower.addOrReplaceChild("ray10", CubeListBuilder.create()
                .texOffs(96, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 3.92699F));

        PartDefinition ray11 = flower.addOrReplaceChild("ray11", CubeListBuilder.create()
                .texOffs(104, 22).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 4.31969F));

        PartDefinition ray12 = flower.addOrReplaceChild("ray12", CubeListBuilder.create()
                .texOffs(112, 22).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 4.71239F));

        PartDefinition ray13 = flower.addOrReplaceChild("ray13", CubeListBuilder.create()
                .texOffs(120, 22).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 5.10509F));

        PartDefinition ray14 = flower.addOrReplaceChild("ray14", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-1.5F, -9F, -0.5F, 3F, 5F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, -0.4F, -0.069813F, 0F, 5.49779F));

        PartDefinition ray15 = flower.addOrReplaceChild("ray15", CubeListBuilder.create()
                .texOffs(8, 30).addBox(-1.5F, -8F, -0.5F, 3F, 4F, 1F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0F, 0F, 0.2F, 0.087266F, 0F, 5.89049F));

        PartDefinition beard0 = flower.addOrReplaceChild("beard0", CubeListBuilder.create()
                .texOffs(16, 30).addBox(-1F, 0F, -0.5F, 2F, 6F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(-2F, 4F, -1.74F, -0.191986F, 0F, 0.296706F));

        PartDefinition beard1 = flower.addOrReplaceChild("beard1", CubeListBuilder.create()
                .texOffs(22, 30).addBox(-1F, 0F, -0.5F, 2F, 7F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(0F, 4F, -1.74F, -0.191986F, 0F, 0F));

        PartDefinition beard2 = flower.addOrReplaceChild("beard2", CubeListBuilder.create()
                .texOffs(28, 30).addBox(-1F, 0F, -0.5F, 2F, 6F, 1F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(2F, 4F, -1.74F, -0.191986F, 0F, -0.296706F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
