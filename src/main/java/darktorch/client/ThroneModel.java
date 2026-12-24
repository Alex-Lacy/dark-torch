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
 * One of the eight thrones in the hall of the Disputers: black stone veined with gold, with a pointed back like a church
 * window, a sun carved in it, and a seat worn hollow. The seat is 16 up and the front is -z. It stands with its feet at
 * y = 24, like a mob. Painted by tools/draw_disputers_hall.py, which has the same numbers.
 */
public class ThroneModel extends EntityModel<EntityRenderState> {
    public ThroneModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition throne = mesh.getRoot().addOrReplaceChild("throne", CubeListBuilder.create()
                // Two steps, the seat, and a slab on it that stands out all round.
                .texOffs(0, 0).addBox(-14.5F, -3, -13, 29, 3, 26)
                .texOffs(0, 29).addBox(-12, -13, -10, 24, 10, 21)
                .texOffs(0, 60).addBox(-13, -16, -11.5F, 26, 3, 21)
                // The back, and the arch closing over it.
                .texOffs(0, 84).addBox(-10, -43, 8, 20, 27, 3)
                .texOffs(46, 84).addBox(-7.5F, -49, 8.2F, 15, 6, 3)
                .texOffs(46, 93).addBox(-5, -53, 8.2F, 10, 4, 3)
                .texOffs(72, 93).addBox(-2.5F, -56, 8.2F, 5, 3, 3), PartPose.offset(0, 24, 0));
        // The sun, standing out of the back.
        throne.addOrReplaceChild("sun", CubeListBuilder.create()
                .texOffs(46, 100).addBox(-4, -4, -1, 8, 8, 1), PartPose.offset(0, -36, 8));
        throne.addOrReplaceChild("rays", CubeListBuilder.create()
                .texOffs(64, 100).addBox(-4, -4, -0.6F, 8, 8, 1), PartPose.offsetAndRotation(0, -36, 8, 0, 0, 0.785398F));
        for (int side = -1; side <= 1; side += 2) {
            String name = side < 0 ? "right" : "left";
            PartDefinition half = throne.addOrReplaceChild(name + "_side", CubeListBuilder.create().mirror(side > 0)
                    // A pillar with its pinnacle, and an arm with a carved block at the end for a hand to close on.
                    .texOffs(96, 29).addBox(-2, -46, 6.5F, 4, 43, 5)
                    .texOffs(84, 84).addBox(-2.5F, -48, 6, 5, 2, 6)
                    .texOffs(106, 84).addBox(-1.5F, -52, 7.5F, 3, 4, 3)
                    .texOffs(118, 84).addBox(-0.5F, -55, 8.5F, 1, 3, 1)
                    .texOffs(82, 100).addBox(-1.5F, -26.1F, -9, 3, 3, 16)
                    .texOffs(0, 114).addBox(-2, -27, -12, 4, 5, 4)
                    .texOffs(16, 114).addBox(-1, -23, -10.8F, 2, 7.1F, 2), PartPose.offset(side * 12, 0, 0));
            half.addOrReplaceChild(name + "_foot", CubeListBuilder.create().mirror(side > 0)
                    .texOffs(24, 114).addBox(-1.5F, -4.5F, -11.5F, 4, 2, 3), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 128);
    }
}
