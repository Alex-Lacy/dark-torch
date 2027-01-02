package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatZizNeckModel extends EntityModel<LivingEntityRenderState> {
    public GreatZizNeckModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition neck = root.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-12F, -11F, -12F, 24F, 23F, 24F)
                        .texOffs(0, 0).addBox(-11F, -10F, -15F, 22F, 21F, 30F),
                PartPose.offset(0F, 0F, 0F));
        neck.addOrReplaceChild("mantle",
                CubeListBuilder.create()
                        .texOffs(0, 51).addBox(-10.5F, -3F, 0F, 21F, 6F, 26F)
                        .texOffs(180, 80).addBox(-5F, -4F, 2F, 10F, 3F, 27F),
                PartPose.offsetAndRotation(0F, -10F, -11F, 0.1570796F, 0F, 0F));
        neck.addOrReplaceChild("hackle_left",
                CubeListBuilder.create()
                        .texOffs(104, 47).addBox(-3F, -4F, 0F, 6F, 9F, 24F)
                        .texOffs(20, 83).addBox(-2F, -2F, 23F, 4F, 5F, 6F),
                PartPose.offsetAndRotation(10F, -6F, -11F, 0.1047198F, 0.1745329F, 0F));
        neck.addOrReplaceChild("down_left",
                CubeListBuilder.create()
                        .texOffs(164, 47).addBox(-3F, -4F, 0F, 6F, 10F, 23F)
                        .texOffs(0, 83).addBox(-2F, -2F, 22F, 4F, 6F, 6F),
                PartPose.offsetAndRotation(10F, 3F, -12F, -0.1919862F, 0.1919862F, 0F));
        neck.addOrReplaceChild("hackle_right",
                CubeListBuilder.create()
                        .texOffs(104, 47).addBox(-3F, -4F, 0F, 6F, 9F, 24F)
                        .texOffs(20, 83).addBox(-2F, -2F, 23F, 4F, 5F, 6F),
                PartPose.offsetAndRotation(-10F, -6F, -11F, 0.1047198F, -0.1745329F, 0F));
        neck.addOrReplaceChild("down_right",
                CubeListBuilder.create()
                        .texOffs(164, 47).addBox(-3F, -4F, 0F, 6F, 10F, 23F)
                        .texOffs(0, 83).addBox(-2F, -2F, 22F, 4F, 6F, 6F),
                PartPose.offsetAndRotation(-10F, 3F, -12F, -0.1919862F, -0.1919862F, 0F));
        neck.addOrReplaceChild("throat",
                CubeListBuilder.create()
                        .texOffs(94, 80).addBox(-9F, -2F, 0F, 18F, 5F, 25F)
                        .texOffs(40, 83).addBox(-5F, -1F, 24F, 10F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 10F, -11F, -0.1745329F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
