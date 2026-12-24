package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * The mask of the first King of the Wood, cut from living bark. Worn on the head: the origin is the neck, as with
 * Minecraft's own head part, and it clears a hood drawn on the second skin layer. In half-size pixels.
 * Painted by tools/draw_king_of_the_wood.py.
 */
public class BarkMaskModel extends EntityModel<EntityRenderState> {
    public BarkMaskModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition mask = mesh.getRoot().addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, 0, -1, 14, 19, 2)
                // A nose that was a branch once, and a brow split down the middle.
                .texOffs(32, 0).addBox(-1.5F, 5, -4, 3, 6, 3), PartPose.offset(0, -8.4F, -4.9F).withScale(0.5F));
        mask.addOrReplaceChild("chin", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-4, 0, -1, 8, 5, 2), PartPose.offsetAndRotation(0.5F, 18, 0.2F, -0.12F, 0, 0.06F));
        mask.addOrReplaceChild("right_brow", CubeListBuilder.create()
                .texOffs(32, 9).addBox(-7, -2, -2, 8, 3, 3), PartPose.offsetAndRotation(-0.5F, 4.6F, -1, 0, 0, 0.3F));
        mask.addOrReplaceChild("left_brow", CubeListBuilder.create()
                .texOffs(32, 15).addBox(-1, -2, -2, 9, 3, 3), PartPose.offsetAndRotation(0.8F, 4, -1, 0, 0, -0.16F));
        // Bark curling off at both edges.
        mask.addOrReplaceChild("right_cheek", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-4, 0, -1, 4, 17, 1), PartPose.offsetAndRotation(-6.6F, 1, 0.8F, 0, 0.75F, 0.03F));
        mask.addOrReplaceChild("left_cheek", CubeListBuilder.create()
                .texOffs(10, 21).addBox(0, 0, -1, 4, 15, 1), PartPose.offsetAndRotation(6.6F, 2, 0.8F, 0, -0.75F, -0.05F));
        // It's still growing.
        PartDefinition twig = mask.addOrReplaceChild("right_twig", CubeListBuilder.create()
                .texOffs(20, 21).addBox(-1, -8, -1, 2, 8, 2), PartPose.offsetAndRotation(-5, 1, 0, -0.35F, 0, -0.45F));
        twig.addOrReplaceChild("right_twig_end", CubeListBuilder.create()
                .texOffs(28, 21).addBox(-0.5F, -6, -0.5F, 1, 6, 1).texOffs(32, 24).addBox(0, -7, 0, 5, 5, 0), PartPose.offsetAndRotation(0, -7.5F, 0, 0, 0, 0.7F));
        twig.addOrReplaceChild("right_twig_side", CubeListBuilder.create()
                .texOffs(28, 21).addBox(-0.5F, -5, -0.5F, 1, 5, 1), PartPose.offsetAndRotation(0, -4, 0, 0, 0, -0.9F));
        mask.addOrReplaceChild("left_twig", CubeListBuilder.create()
                .texOffs(20, 21).addBox(-1, -5, -1, 2, 5, 2).texOffs(42, 24).addBox(0, -9, 0, 5, 5, 0), PartPose.offsetAndRotation(5.4F, 1.5F, 0, -0.3F, 0, 0.6F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
