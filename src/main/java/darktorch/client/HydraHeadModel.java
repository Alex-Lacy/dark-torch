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

public class HydraHeadModel extends EntityModel<LivingEntityRenderState> {
    public static final float PART = 12.8f;

    public HydraHeadModel(ModelPart root) {
        super(root);
    }

    // Cross two strips of bark to bevel the stem. At each cut the neighbouring
    // link supplies the overlap so the sap stays inside even on a tight bend.
    private static CubeListBuilder stem(int u, int v, int width, float top, int length, float trim,
                                        float barb, int side) {
        float r = width * 0.5f;
        CubeDeformation taper = new CubeDeformation(-trim, 0, -trim);
        CubeListBuilder c = CubeListBuilder.create()
                .texOffs(u, v).addBox(-r, top, 1 - r, width, length, width - 2, taper)
                .texOffs(u + 4 * width - 4, v).addBox(1 - r, top + 0.15f, -r, width - 2, length, width, taper);
        // Keep the hooks on the link itself. The crawler skips its first three links.
        float x = side * (r + 1 - trim);
        return c.texOffs(88, 109).addBox(x - 2, barb, -1, 4, 2, 2)
                .texOffs(88, 114).addBox(x + side * 2 - 1, barb + 1.7f, -0.5f, 2, 2, 1)
                .texOffs(100, 109).addBox(-1, -10 - barb * 0.4f, r - 1, 2, 2, 4)
                .texOffs(100, 116).addBox(-side * 2 - 0.5f, barb - 2, -r - 2, 1, 2, 3);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartPose next = PartPose.offset(0, -PART, 0);
        PartDefinition base = mesh.getRoot().addOrReplaceChild("neck_0",
                stem(0, 0, 9, -PART, 15, 0, -7, 1), PartPose.ZERO);
        PartDefinition lower = base.addOrReplaceChild("neck_1",
                stem(0, 30, 9, -16.3f, 21, 0.25f, -9, -1), next);
        PartDefinition middle = lower.addOrReplaceChild("neck_2",
                stem(64, 0, 8, -17, 20, 0, -6, 1), next);
        PartDefinition upper = middle.addOrReplaceChild("neck_3",
                stem(64, 30, 8, -16, 16, 0.25f, -8, -1), next);
        PartDefinition throat = upper.addOrReplaceChild("neck_4",
                stem(64, 60, 7, -16, 20, 0.1f, -6, 1), next);

        PartDefinition head = throat.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-6, -6, -6, 12, 8, 10)
                .texOffs(44, 90).addBox(-4.5f, -3.5f, -16, 9, 5, 11)
                .texOffs(54, 108).addBox(-3, -5, -15, 6, 4, 11), next);
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(84, 90).addBox(-3.5f, 0, -11, 7, 3, 14)
                .texOffs(0, 60).addBox(-1.5f, -0.8f, -10, 3, 1, 8), PartPose.offset(0, 1.7f, -4));
        for (int s = -1; s <= 1; s += 2) {
            // Outer petals peel back from the cheeks, inner ones rise above the eyes.
            head.addOrReplaceChild("sepal_" + s, CubeListBuilder.create()
                    .texOffs(0, 108).addBox(-1.5f, -5, 0, 3, 8, 12)
                    .texOffs(24, 60).addBox(-1, -3.5f, 11, 2, 4, 4),
                    PartPose.offsetAndRotation(s * 5, -2, -1.5f, 0.25f, s * 0.52f, s * 0.18f));
            head.addOrReplaceChild("crown_" + s, CubeListBuilder.create()
                    .texOffs(30, 108).addBox(-1, -5, 0, 2, 6, 10)
                    .texOffs(38, 60).addBox(-0.5f, -4, 9, 1, 3, 4),
                    PartPose.offsetAndRotation(s * 3.4f, -4, -5, 0.65f, s * 0.22f, s * 0.28f));
            head.addOrReplaceChild("fang_" + s, CubeListBuilder.create()
                    .texOffs(112, 109).addBox(-1, 0, -1, 2, 3, 2)
                    .texOffs(121, 109).addBox(-0.5f, 2.8f, -0.5f, 1, 2, 1)
                    .texOffs(121, 109).addBox(-0.5f, 0, 3, 1, 2, 1)
                    .texOffs(121, 109).addBox(-0.5f, 0, 6, 1, 2, 1),
                    PartPose.offsetAndRotation(s * 4.3f, 1.25f, -14, 0.12f, 0, -s * 0.16f));
            jaw.addOrReplaceChild("briar_" + s, CubeListBuilder.create()
                    .texOffs(112, 116).addBox(-0.5f, -2, 0, 1, 3, 1)
                    .texOffs(112, 116).addBox(-0.5f, -2, 3, 1, 3, 1)
                    .texOffs(112, 116).addBox(-0.5f, -2, 6, 1, 3, 1),
                    PartPose.offset(s * 2.9f, 0, -10));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }
}
