package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LesserOphanModel extends EntityModel<LivingEntityRenderState> {
    public LesserOphanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition ophan = mesh.getRoot().addOrReplaceChild("ophan", CubeListBuilder.create(),
                PartPose.offset(0, 12, 0));
        // Each kind has a 48-pixel band of the sheet.
        wheels(ophan, "gaze", 0, 2);
        wheels(ophan, "ember", 48, 2);
        wheels(ophan, "grace", 96, 3);
        wheels(ophan, "sunfall", 144, 3);
        wheels(ophan, "pull", 192, 2);
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** One eye that always looks ahead, and round it an iron wheel with a wheel of fire inside it, or two. */
    private static void wheels(PartDefinition parent, String name, int v, int count) {
        PartDefinition kind = parent.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, v + 24).addBox(-2.5F, -2.5F, -2.5F, 5, 5, 5), PartPose.ZERO);
        // The weight of the outer wheel: light on Grace, heavy on Ember and Pull.
        rim(kind, name + "Outer", v, 0, 8.0F, 8, v == 96 ? 1 : v == 48 || v == 192 ? 3 : 2);
        if (count == 3) rim(kind, name + "Middle", v, 8, 6.7F, 6, 1);
        rim(kind, name + "Inner", v, 16, 5.0F, 5, v == 192 ? 2 : 1);
    }

    private static void rim(PartDefinition kind, String name, int v, int row, float radius, int width, int height) {
        PartDefinition axle = kind.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition wheel = axle.addOrReplaceChild(name + "Spin", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            // Every other piece is thicker, so that where two of them meet neither lies in the other's plane.
            int depth = 2 + i % 2;
            float edge = radius + height;
            PartDefinition facet = wheel.addOrReplaceChild(name + i, CubeListBuilder.create()
                    .texOffs(i * 24, v + row).addBox(-width * 0.5F, -edge, -depth * 0.5F, width, height, depth),
                    PartPose.rotation(0, 0, i * 0.7853982F));
            if (row == 0) spike(facet, name + i, i, v, edge);
        }
    }

    /** What two of the kinds have on the rim: Ember its flames, and Sunfall the rays of a sun. */
    private static void spike(PartDefinition facet, String link, int i, int v, float edge) {
        CubeListBuilder of = CubeListBuilder.create();
        if (v == 48 && i % 2 == 0) of.texOffs(24, v + 24).addBox(-1.5F, -2, -0.5F, 3, 2, 1).texOffs(32, v + 24).addBox(-0.5F, -4, -0.5F, 1, 2, 1);
        if (v == 144) of.texOffs(24, v + 24).addBox(-0.5F, i % 2 == 0 ? -3 : -2, -0.5F, 1, i % 2 == 0 ? 3 : 2, 1);
        facet.addOrReplaceChild(link + "Fire", of, PartPose.offset(0, -edge, 0));
    }
}
