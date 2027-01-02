package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreatZizHeadModel extends EntityModel<LivingEntityRenderState> {
    public GreatZizHeadModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-15F, -14F, -31F, 30F, 28F, 34F)
                        .texOffs(0, 98).addBox(-12F, -10F, -35F, 24F, 22F, 9F)
                        .texOffs(66, 75).addBox(-11F, 10F, -30F, 22F, 9F, 26F)
                        .texOffs(128, 39).addBox(-12F, -17F, -29F, 24F, 5F, 31F)
                        .texOffs(162, 107).addBox(-8F, -19F, -25.4F, 16F, 4F, 27F)
                        .texOffs(0, 192).addBox(-11F, -7.3F, -42F, 22F, 12F, 10F)
                        .texOffs(128, 167).addBox(-9F, -8F, -50F, 18F, 13F, 11F)
                        .texOffs(64, 192).addBox(-7F, -6.2F, -55F, 14F, 11F, 7F)
                        .texOffs(64, 210).addBox(-5F, -3F, -59F, 10F, 10F, 6F),
                PartPose.offset(0F, 0F, 0F));
        head.addOrReplaceChild("hook",
                CubeListBuilder.create()
                        .texOffs(226, 207).addBox(-3.5F, -1F, -3F, 7F, 9F, 5F)
                        .texOffs(206, 210).addBox(-2F, 7F, -2F, 4F, 5F, 3F),
                PartPose.offsetAndRotation(0F, 5F, -57F, 0.418879F, 0F, 0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 168).addBox(-8F, -0.1F, -22F, 16F, 2F, 22F)
                        .texOffs(52, 140).addBox(-7.5F, 1F, -21F, 15F, 5F, 23F)
                        .texOffs(122, 213).addBox(-4.5F, 1.3F, -23F, 9F, 3F, 6F)
                        .texOffs(128, 191).addBox(-8F, 5.3F, -12F, 16F, 7F, 15F),
                PartPose.offset(0F, 5F, -31F));
        head.addOrReplaceChild("lid",
                CubeListBuilder.create()
                        .texOffs(190, 193).addBox(-18.6F, 0F, -8F, 2F, 1F, 16F)
                        .texOffs(190, 193).addBox(16.6F, 0F, -8F, 2F, 1F, 16F),
                PartPose.offset(0F, -10F, -21F));
        head.addOrReplaceChild("mask_left",
                CubeListBuilder.create()
                        .texOffs(128, 0).addBox(-2F, -8F, -11F, 4F, 16F, 23F)
                        .texOffs(190, 138).addBox(-1.6F, -6F, -8F, 4F, 12F, 16F),
                PartPose.offset(15F, -3F, -21F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create()
                        .texOffs(130, 138).addBox(-2.5F, -2F, -12F, 5F, 4F, 25F),
                PartPose.offsetAndRotation(16F, -11F, -22F, -0.1745329F, 0F, 0F));
        head.addOrReplaceChild("cheek_left",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-2F, -2F, 0F, 4F, 7F, 29F)
                        .texOffs(106, 192).addBox(-1F, 0F, 27F, 2F, 4F, 9F),
                PartPose.offsetAndRotation(14F, 6F, -28F, -0.2094395F, 0.1047198F, 0F));
        head.addOrReplaceChild("stripe_left",
                CubeListBuilder.create()
                        .texOffs(0, 129).addBox(-2F, -4F, 0F, 4F, 8F, 22F)
                        .texOffs(226, 193).addBox(-1F, -2F, 20F, 2F, 4F, 10F),
                PartPose.offsetAndRotation(14F, -3F, -14F, 0.1570796F, 0.1570796F, 0F));
        head.addOrReplaceChild("ruff_left",
                CubeListBuilder.create()
                        .texOffs(162, 75).addBox(-3F, -2F, 0F, 6F, 6F, 26F),
                PartPose.offsetAndRotation(11F, 11F, -19F, -0.1745329F, 0.2268928F, 0F));
        head.addOrReplaceChild("nostril_left",
                CubeListBuilder.create()
                        .texOffs(190, 210).addBox(-1F, -2F, -3F, 2F, 4F, 6F)
                        .texOffs(152, 213).addBox(-0.1F, -1F, -2F, 2F, 2F, 3F),
                PartPose.offset(10.8F, -3F, -38F));
        head.addOrReplaceChild("mask_right",
                CubeListBuilder.create()
                        .texOffs(128, 0).addBox(-2F, -8F, -11F, 4F, 16F, 23F)
                        .texOffs(190, 138).addBox(-1.6F, -6F, -8F, 4F, 12F, 16F),
                PartPose.offset(-15F, -3F, -21F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create()
                        .texOffs(130, 138).addBox(-2.5F, -2F, -12F, 5F, 4F, 25F),
                PartPose.offsetAndRotation(-16F, -11F, -22F, -0.1745329F, 0F, 0F));
        head.addOrReplaceChild("cheek_right",
                CubeListBuilder.create()
                        .texOffs(0, 62).addBox(-2F, -2F, 0F, 4F, 7F, 29F)
                        .texOffs(106, 192).addBox(-1F, 0F, 27F, 2F, 4F, 9F),
                PartPose.offsetAndRotation(-14F, 6F, -28F, -0.2094395F, -0.1047198F, 0F));
        head.addOrReplaceChild("stripe_right",
                CubeListBuilder.create()
                        .texOffs(0, 129).addBox(-2F, -4F, 0F, 4F, 8F, 22F)
                        .texOffs(226, 193).addBox(-1F, -2F, 20F, 2F, 4F, 10F),
                PartPose.offsetAndRotation(-14F, -3F, -14F, 0.1570796F, -0.1570796F, 0F));
        head.addOrReplaceChild("ruff_right",
                CubeListBuilder.create()
                        .texOffs(162, 75).addBox(-3F, -2F, 0F, 6F, 6F, 26F),
                PartPose.offsetAndRotation(-11F, 11F, -19F, -0.1745329F, -0.2268928F, 0F));
        head.addOrReplaceChild("nostril_right",
                CubeListBuilder.create()
                        .texOffs(190, 210).addBox(-1F, -2F, -3F, 2F, 4F, 6F)
                        .texOffs(152, 213).addBox(-1.3F, -1F, -2F, 2F, 2F, 3F),
                PartPose.offset(-10.8F, -3F, -38F));
        PartDefinition crest = head.addOrReplaceChild("crest",
                CubeListBuilder.create(),
                PartPose.offset(0F, -16F, -21F));
        crest.addOrReplaceChild("plume_0",
                CubeListBuilder.create()
                        .texOffs(76, 168).addBox(-3F, -2F, 0F, 6F, 4F, 20F)
                        .texOffs(96, 210).addBox(-2F, -1.5F, 19F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(-10F, 1.6F, 0F, 0.2094395F, -0.2792527F, 0F));
        crest.addOrReplaceChild("plume_1",
                CubeListBuilder.create()
                        .texOffs(190, 166).addBox(-3F, -2F, 0F, 6F, 4F, 23F)
                        .texOffs(96, 210).addBox(-2F, -1.5F, 22F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(-5F, 0.3F, 0F, 0.2792527F, -0.1396263F, 0F));
        crest.addOrReplaceChild("plume_2",
                CubeListBuilder.create()
                        .texOffs(66, 110).addBox(-3F, -2F, 0F, 6F, 4F, 26F)
                        .texOffs(96, 210).addBox(-2F, -1.5F, 25F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(0F, -1F, 0F, 0.3490659F, 0F, 0F));
        crest.addOrReplaceChild("plume_3",
                CubeListBuilder.create()
                        .texOffs(190, 166).addBox(-3F, -2F, 0F, 6F, 4F, 23F)
                        .texOffs(96, 210).addBox(-2F, -1.5F, 22F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(5F, 0.3F, 0F, 0.2792527F, 0.1396263F, 0F));
        crest.addOrReplaceChild("plume_4",
                CubeListBuilder.create()
                        .texOffs(76, 168).addBox(-3F, -2F, 0F, 6F, 4F, 20F)
                        .texOffs(96, 210).addBox(-2F, -1.5F, 19F, 4F, 3F, 9F),
                PartPose.offsetAndRotation(10F, 1.6F, 0F, 0.2094395F, 0.2792527F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
