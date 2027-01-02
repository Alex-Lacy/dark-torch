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

public class StargazersGlassModel extends EntityModel<LivingEntityRenderState> {
    public StargazersGlassModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition stand = root.addOrReplaceChild("stand", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2F, -1F, -2F, 4F, 2F, 4F),
                PartPose.offset(0F, 8.16F, 0F));

        PartDefinition yoke = stand.addOrReplaceChild("yoke", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1F, 0F, -1F, 2F, 3F, 2F)
                .texOffs(24, 0).addBox(-3F, -1F, -1F, 6F, 2F, 2F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(0F, -2.75F, 0F, 0F, 1.11701F, 0F));

        PartDefinition barrel = yoke.addOrReplaceChild("barrel", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-2F, -2F, -4F, 4F, 4F, 9F)
                .texOffs(66, 0).addBox(-2.5F, -2.5F, 4.08F, 5F, 5F, 1F)
                .texOffs(78, 0).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 5F)
                .texOffs(94, 0).addBox(-2F, -2F, 9.08F, 4F, 4F, 1F)
                .texOffs(104, 0).addBox(-1F, -1F, 10F, 2F, 2F, 2F)
                .texOffs(112, 0).addBox(-1.5F, -1.5F, 11.8F, 3F, 3F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.296706F, 0F, 0F));

        PartDefinition drawtube = barrel.addOrReplaceChild("drawtube", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-2.5F, -2.5F, -10.15F, 5F, 5F, 9F)
                .texOffs(28, 13).addBox(-3F, -3F, -1.94F, 6F, 6F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition rim0 = drawtube.addOrReplaceChild("rim0", CubeListBuilder.create()
                .texOffs(42, 13).addBox(-2.5F, -5.35F, -12.05F, 5F, 1F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition rim1 = drawtube.addOrReplaceChild("rim1", CubeListBuilder.create()
                .texOffs(56, 13).addBox(-2.5F, -5.35F, -12.095F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.785398F));

        PartDefinition rim2 = drawtube.addOrReplaceChild("rim2", CubeListBuilder.create()
                .texOffs(70, 13).addBox(-2.5F, -5.35F, -12.05F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));

        PartDefinition rim3 = drawtube.addOrReplaceChild("rim3", CubeListBuilder.create()
                .texOffs(84, 13).addBox(-2.5F, -5.35F, -12.095F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.35619F));

        PartDefinition rim4 = drawtube.addOrReplaceChild("rim4", CubeListBuilder.create()
                .texOffs(98, 13).addBox(-2.5F, -5.35F, -12.05F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.14159F));

        PartDefinition rim5 = drawtube.addOrReplaceChild("rim5", CubeListBuilder.create()
                .texOffs(112, 13).addBox(-2.5F, -5.35F, -12.095F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.92699F));

        PartDefinition rim6 = drawtube.addOrReplaceChild("rim6", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-2.5F, -5.35F, -12.05F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.71239F));

        PartDefinition rim7 = drawtube.addOrReplaceChild("rim7", CubeListBuilder.create()
                .texOffs(14, 27).addBox(-2.5F, -5.35F, -12.095F, 5F, 1F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.49779F));

        PartDefinition iris = drawtube.addOrReplaceChild("iris", CubeListBuilder.create()
                .texOffs(28, 27).addBox(-4.5F, -4.5F, -11.44F, 9F, 9F, 2F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition glass = drawtube.addOrReplaceChild("glass", CubeListBuilder.create()
                .texOffs(50, 27).addBox(-4.5F, -4.5F, -11.66F, 9F, 9F, 1F),
                PartPose.offset(0F, 0F, 0F));

        PartDefinition upperLid = drawtube.addOrReplaceChild("upperLid", CubeListBuilder.create()
                .texOffs(70, 27).addBox(-4.5F, 0F, 0F, 9F, 5F, 1F),
                PartPose.offset(0F, -4.5F, -11.12F));

        PartDefinition lowerLid = drawtube.addOrReplaceChild("lowerLid", CubeListBuilder.create()
                .texOffs(90, 27).addBox(-4.5F, -4F, 0F, 9F, 4F, 1F),
                PartPose.offset(0F, 4.5F, -11.11F));

        PartDefinition thigh0 = stand.addOrReplaceChild("thigh0", CubeListBuilder.create()
                .texOffs(110, 27).addBox(-1F, -0.5F, 0.3F, 2F, 9F, 2F, new CubeDeformation(-0.31F))
                .texOffs(118, 27).addBox(-1F, 7F, 0.3F, 2F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.506145F, 0F, 0F));

        PartDefinition shin0 = thigh0.addOrReplaceChild("shin0", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F, new CubeDeformation(-0.09F))
                .texOffs(4, 38).addBox(-0.5F, 7.45F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, 8F, 1.3F, -0.296706F, 0F, 0F));

        PartDefinition thigh1 = stand.addOrReplaceChild("thigh1", CubeListBuilder.create()
                .texOffs(8, 38).addBox(-1F, -0.5F, 0.3F, 2F, 9F, 2F, new CubeDeformation(-0.31F))
                .texOffs(16, 38).addBox(-1F, 7F, 0.3F, 2F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.506145F, 2.0944F, 0F));

        PartDefinition shin1 = thigh1.addOrReplaceChild("shin1", CubeListBuilder.create()
                .texOffs(24, 38).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F, new CubeDeformation(-0.09F))
                .texOffs(28, 38).addBox(-0.5F, 7.45F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, 8F, 1.3F, -0.296706F, 0F, 0F));

        PartDefinition thigh2 = stand.addOrReplaceChild("thigh2", CubeListBuilder.create()
                .texOffs(32, 38).addBox(-1F, -0.5F, 0.3F, 2F, 9F, 2F, new CubeDeformation(-0.31F))
                .texOffs(40, 38).addBox(-1F, 7F, 0.3F, 2F, 2F, 2F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0.506145F, -2.0944F, 0F));

        PartDefinition shin2 = thigh2.addOrReplaceChild("shin2", CubeListBuilder.create()
                .texOffs(48, 38).addBox(-0.5F, 0F, -0.5F, 1F, 9F, 1F, new CubeDeformation(-0.09F))
                .texOffs(52, 38).addBox(-0.5F, 7.45F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0F, 8F, 1.3F, -0.296706F, 0F, 0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
