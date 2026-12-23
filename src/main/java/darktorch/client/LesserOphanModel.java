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
        // Each kind has a 48-pixel band. The final argument sets the trail angle.
        wheels(ophan, "gaze", 0, 2, -1.09F);
        wheels(ophan, "ember", 48, 2, -1.12F);
        wheels(ophan, "grace", 96, 3, -1.09F);
        wheels(ophan, "sunfall", 144, 3, -1.06F);
        wheels(ophan, "pull", 192, 2, -1.18F);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void wheels(PartDefinition parent, String name, int v, int count, float sweep) {
        PartDefinition kind = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        if (count == 2) {
            rim(kind, name + "Outer", v, 0, 7.6F, 7, 2, sweep);
            rim(kind, name + "Inner", v, 16, 3.65F, 4, 2, 0);
        } else {
            rim(kind, name + "Outer", v, 0, 8.1F, 7, 2, sweep);
            rim(kind, name + "Middle", v, 8, 5.25F, 5, 2, 0);
            rim(kind, name + "Inner", v, 16, 2.4F, 3, 1, 0);
        }
    }

    private static void rim(PartDefinition kind, String name, int v, int row, float radius,
                            int width, int height, float sweep) {
        PartDefinition axle = kind.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition wheel = axle.addOrReplaceChild(name + "Spin", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            int depth = 2 + i % 2;
            int h = height;
            // Heavy cast links on Ember, thin vanes on Grace and a broad inner band on Pull.
            if (row == 0 && (v == 48 || (v == 0 && i % 2 == 0))) h = 3;
            if (row == 0 && (v == 192 || (v == 96 && i % 2 == 1))) h = 1;
            if (row == 8 && v == 144) h = 1;
            if (row == 16 && v == 192) h = 3;
            float edge = radius + h * 0.5F;
            String link = name + i;
            PartDefinition facet = wheel.addOrReplaceChild(link, CubeListBuilder.create()
                    .texOffs(i * 24, v + row)
                    .addBox(-width * 0.5F, -edge, -depth * 0.5F, width, h, depth),
                    PartPose.rotation(0, 0, i * 0.7853982F));
            if (row == 0) {
                if (i % 4 == 0 || (v == 0 && i % 2 == 0)) {
                    float centre = v == 192 ? 8.45F : 8.2F;
                    if (v == 96) centre = 9.5F;
                    if (v == 144) centre = 9.1F;
                    float tilt = v == 96 ? 0.72F : (v == 48 ? 0.42F : 0);
                    float offset = 1.94F + tilt * 0.7F;
                    facet.addOrReplaceChild(link + "Eye", CubeListBuilder.create()
                            .texOffs(200, v).addBox(-3.5F, -2.5F, 0, 7, 5, 1),
                            PartPose.offsetAndRotation(0, -centre, -offset, -tilt, 0, 0));
                    facet.addOrReplaceChild(link + "BackEye", CubeListBuilder.create()
                            .texOffs(200, v).addBox(-3.5F, -2.5F, -1, 7, 5, 1),
                            PartPose.offsetAndRotation(0, -centre, offset, tilt, 0, 0));
                }
                flame(facet, link, i, v, edge, sweep);
            }
        }
    }

    private static void flame(PartDefinition facet, String link, int i, int v, float edge, float sweep) {
        int u = i * 24;
        int length = 1 + (i * 3 + v / 48) % 4 / 2;
        float z = i % 2 == 0 ? 0.65F : -0.65F;
        float pitch = i % 3 == 0 ? z * 0.8F : z * 0.46F;
        // Keep the root clear of the next wheel on the thin rims.
        float root = v == 96 || v == 192 ? -0.47F : -1.5F;
        facet.addOrReplaceChild(link + "Fire", CubeListBuilder.create()
                .texOffs(u, v + 24).addBox(root, -1.6F, -1.12F, 3, 2, 2)
                .texOffs(u, v + 32).addBox(-0.9F, -3.4F, z - 0.5F, 2, 2, 1)
                .texOffs(u, v + 40).addBox(0.18F, -3.25F - length, z - 0.42F, 1, length, 1),
                PartPose.offsetAndRotation(0.65F, -edge + 0.85F, 0, pitch, 0, sweep));
    }
}
