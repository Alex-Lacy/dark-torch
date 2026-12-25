// Written by tools/sculpt.py from tools/creatures/binah_bosses.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The dark itself, thick enough to touch. */
public class FeltDarkModel extends EntityModel<LivingEntityRenderState> {
    public FeltDarkModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition hem = body.addOrReplaceChild("hem",
                CubeListBuilder.create()
                        .texOffs(76, 48).addBox(-13F, -14F, -9F, 26F, 14F, 18F)
                        .texOffs(0, 82).addBox(-17F, -6F, -12F, 34F, 6F, 24F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition low = hem.addOrReplaceChild("low",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-11F, -16F, -8F, 22F, 18F, 16F)
                        .texOffs(164, 48).addBox(-13F, -12F, -6F, 26F, 12F, 12F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition high = low.addOrReplaceChild("high",
                CubeListBuilder.create()
                        .texOffs(188, 0).addBox(-9F, -15F, -7F, 18F, 17F, 14F)
                        .texOffs(160, 82).addBox(-11F, -10F, -5F, 22F, 10F, 10F),
                PartPose.offset(0F, -15F, 0F));
        high.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(116, 82).addBox(-6F, -12F, -5F, 12F, 14F, 10F)
                        .texOffs(36, 112).addBox(-4F, -17F, -3F, 8F, 6F, 6F),
                PartPose.offset(0F, -14F, 0F));
        PartDefinition foldLeft = low.addOrReplaceChild("fold_left",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0F, -24F, -2F, 22F, 44F, 4F),
                PartPose.offsetAndRotation(9F, -2F, 0F, 0F, 1.3614F, 0F));
        foldLeft.addOrReplaceChild("edge_left",
                CubeListBuilder.create()
                        .texOffs(104, 0).addBox(0F, -20F, -1.5F, 18F, 38F, 3F),
                PartPose.offsetAndRotation(22F, 0F, 0F, 0F, 0.5236F, 0F));
        PartDefinition foldRight = low.addOrReplaceChild("fold_right",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-22F, -24F, -2F, 22F, 44F, 4F),
                PartPose.offsetAndRotation(-9F, -2F, 0F, 0F, -1.3614F, 0F));
        foldRight.addOrReplaceChild("edge_right",
                CubeListBuilder.create()
                        .texOffs(146, 0).addBox(-18F, -20F, -1.5F, 18F, 38F, 3F),
                PartPose.offsetAndRotation(-22F, 0F, 0F, 0F, -0.5236F, 0F));
        hem.addOrReplaceChild("wisp_0",
                CubeListBuilder.create()
                        .texOffs(240, 48).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(14.0954F, -3F, 3.4202F, 0.11939F, 0F, -0.32801F));
        hem.addOrReplaceChild("wisp_1",
                CubeListBuilder.create()
                        .texOffs(224, 82).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(2.60472F, -3F, 9.84808F, 0.34376F, 0F, -0.060615F));
        hem.addOrReplaceChild("wisp_2",
                CubeListBuilder.create()
                        .texOffs(236, 82).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(-11.4907F, -3F, 6.42788F, 0.22438F, 0F, 0.2674F));
        hem.addOrReplaceChild("wisp_3",
                CubeListBuilder.create()
                        .texOffs(0, 112).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(-14.0954F, -3F, -3.4202F, -0.11939F, 0F, 0.32801F));
        hem.addOrReplaceChild("wisp_4",
                CubeListBuilder.create()
                        .texOffs(12, 112).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(-2.60472F, -3F, -9.84808F, -0.34376F, 0F, 0.060615F));
        hem.addOrReplaceChild("wisp_5",
                CubeListBuilder.create()
                        .texOffs(24, 112).addBox(-2F, -12F, -1F, 4F, 13F, 2F),
                PartPose.offsetAndRotation(11.4907F, -3F, -6.42788F, -0.22438F, 0F, -0.2674F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
