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
        // Atlas row, number of rims, first burning facet, spacing, flame sweep.
        wheels(ophan, "gaze", 0, 2, 2, 4, 0.12F);
        wheels(ophan, "ember", 16, 2, 0, 1, 0.48F);
        wheels(ophan, "grace", 32, 3, 1, 2, -0.85F);
        wheels(ophan, "sunfall", 48, 3, 0, 1, 0.0F);
        wheels(ophan, "pull", 64, 2, 0, 2, 1.05F);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void wheels(PartDefinition parent, String name, int v, int count,
                               int first, int step, float sweep) {
        PartDefinition kind = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        if (count == 2) {
            rim(kind, name + "Outer", v, 0, 8.1F, 7, 3, first, step, sweep);
            rim(kind, name + "Inner", v, 22, 4, 4, 2, 8, 1, 0);
        } else {
            rim(kind, name + "Outer", v, 40, 8.9F, 8, 2, first, step, sweep);
            rim(kind, name + "Middle", v, 64, 5.8F, 5, 2, 8, 1, 0);
            rim(kind, name + "Inner", v, 82, 2.6F, 3, 2, 8, 1, 0);
        }
    }

    // Each rim stays in its own spherical shell. Deeper alternate links cover the mitres.
    private static void rim(PartDefinition kind, String name, int v, int u, float radius,
                            int width, int height, int first, int step, float sweep) {
        PartDefinition axle = kind.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition wheel = axle.addOrReplaceChild(name + "Spin", CubeListBuilder.create(), PartPose.ZERO);
        float edge = radius + height * 0.5F;
        for (int i = 0; i < 8; i++) {
            int depth = 2 + i % 2;
            String link = name + i;
            PartDefinition facet = wheel.addOrReplaceChild(link, CubeListBuilder.create()
                    .texOffs(u, v + (i % 2) * 8)
                    .addBox(-width * 0.5F, -edge, -depth * 0.5F, width, height, depth),
                    PartPose.rotation(0, 0, i * 0.7853982F));
            if (i >= first && (i - first) % step == 0) {
                facet.addOrReplaceChild(link + "Fire", CubeListBuilder.create()
                        .texOffs(98, v).addBox(-1, -1.6F, -0.5F, 2, 2, 1)
                        .texOffs(108, v).addBox(0.15F, -2.45F, -0.45F, 1, 1, 1),
                        PartPose.offsetAndRotation(0, -edge + 0.35F, 0, 0, 0, sweep));
            }
        }
    }
}
