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
 * The gold wreath of the King of the Wood: two sprays of laurel tied at the back that meet over the brow. Worn on the
 * head, whose origin is the neck, as with Minecraft's own head part. It's wide enough for hair, a hood or a helmet.
 * In half-size pixels. Painted by tools/draw_king_of_the_wood.py.
 */
public class WreathModel extends EntityModel<EntityRenderState> {
    /** How far out it runs, in half pixels: a helmet reaches 10. */
    private static final float OUT = 10.5F;
    /** Where the leaves are on the right side, from the knot to the brow: x, z, and which way they point (0 is to the front). */
    private static final float[][] LEAVES = {{-2.5F, OUT, -1.5708F}, {-6.5F, OUT, -1.5708F}, {-10, 9.4F, -0.7854F}, {-OUT, 6, 0}, {-OUT, 2, 0}, {-OUT, -2, 0}, {-OUT, -6, 0}, {-10, -9.4F, 0.7854F}, {-7, -OUT, 1.5708F}, {-3.4F, -OUT, 1.5708F}};

    public WreathModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        // Higher in front than behind.
        PartDefinition wreath = mesh.getRoot().addOrReplaceChild("wreath", CubeListBuilder.create(), PartPose.offsetAndRotation(0, -6.4F, 0, -0.1F, 0, 0).withScale(0.5F));
        wreath.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.5F, 0, -10.4F, 21, 1, 1).texOffs(0, 0).addBox(-10.5F, 0, 9.4F, 21, 1, 1)
                .texOffs(0, 2).addBox(-10.4F, 0, -9.4F, 1, 1, 19).texOffs(0, 2).addBox(9.4F, 0, -9.4F, 1, 1, 19), PartPose.ZERO);
        for (int side = 0; side < 2; side++) {
            String name = side == 0 ? "right" : "left";
            float s = side == 0 ? 1 : -1;
            for (int i = 0; i < LEAVES.length; i++) {
                float[] at = LEAVES[i];
                PartDefinition leaf = wreath.addOrReplaceChild(name + "_leaf_" + i, CubeListBuilder.create(), PartPose.offsetAndRotation(at[0] * s, 0.5F, at[1], 0, -at[2] * s, 0));
                // One over the other, and both standing a little away from the head at the tip.
                leaf.addOrReplaceChild(name + "_up_" + i, CubeListBuilder.create().mirror(side == 1)
                        .texOffs(i % 3 * 14, 22).addBox(0, -2, -6, 0, 4, 7), PartPose.offsetAndRotation(0, -1, 0, -0.5F - i % 2 * 0.14F, 0.24F * s, 0));
                leaf.addOrReplaceChild(name + "_down_" + i, CubeListBuilder.create().mirror(side == 1)
                        .texOffs((i + 1) % 3 * 14, 22).addBox(0, -2, -6, 0, 4, 7), PartPose.offsetAndRotation(0, 1, 0, 0.42F + i % 2 * 0.12F, 0.34F * s, 0));
            }
            // Berries where the sprays end, and the ribbon's two tails.
            wreath.addOrReplaceChild(name + "_berry", CubeListBuilder.create()
                    .texOffs(42, 2).addBox(-1, -1, -1, 2, 2, 2), PartPose.offset(-7.6F * s, -2.2F, -10.8F));
            wreath.addOrReplaceChild(name + "_tail", CubeListBuilder.create().mirror(side == 1)
                    .texOffs(50, 2).addBox(-1.5F, 0, 0, 3, 8, 0), PartPose.offsetAndRotation(-0.8F * s, 1, 11.2F, 0.2F, 0, 0.3F * s));
        }
        // An acorn at the brow, and the knot.
        wreath.addOrReplaceChild("acorn", CubeListBuilder.create()
                .texOffs(42, 8).addBox(-1.5F, -3, -1.5F, 3, 2, 3).texOffs(42, 13).addBox(-1, -1, -1, 2, 3, 2), PartPose.offset(0, 0.4F, -11));
        wreath.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(54, 13).addBox(-1.5F, -1, -1, 3, 3, 2), PartPose.offset(0, 0, 11));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
