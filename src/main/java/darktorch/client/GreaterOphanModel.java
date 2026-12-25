package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GreaterOphanModel extends EntityModel<LivingEntityRenderState> {
    public GreaterOphanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition ophan = mesh.getRoot().addOrReplaceChild("ophan", CubeListBuilder.create(),
                PartPose.offset(0, 6.4F, 0));
        // Keep even the tips in separate spherical shells, whatever the axle angles.
        rim(ophan, "outer", 0, 12, 18.5F, 10, 4, 5);
        rim(ophan, "middle", 64, 10, 12, 8, 4, 4);
        rim(ophan, "inner", 128, 8, 6.1F, 6, 3, 3);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void rim(PartDefinition hub, String name, int v, int count, float radius,
                            int width, int height, int depth) {
        PartDefinition ring = hub.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition fire = ring.addOrReplaceChild("fire_" + name, CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < count; i++) {
            float angle = i * 6.2831853F / count;
            PartPose spoke = PartPose.offsetAndRotation(0, 0, 0, 0, 0, angle);
            int d = depth - i % 2;
            int u = i % 6 * 32;
            String link = name + i;
            PartDefinition facet = ring.addOrReplaceChild(link, CubeListBuilder.create()
                    .texOffs(u, v).addBox(-width / 2F, -radius - height / 2F, -d / 2F, width, height, d),
                    spoke);
            if (v == 0 && i % 3 == 0) {
                eye(facet, i);
            } else {
                // A raised staple clasps each joint.
                facet.addOrReplaceChild(link + "Clasp", CubeListBuilder.create()
                        .texOffs(200, v).addBox(-1, -radius - height / 2F - 0.35F,
                                -depth / 2F - 0.56F, 2, height + 1, depth + 1),
                        PartPose.offsetAndRotation(0, 0, 0, 0, 0, 3.1415927F / count));
            }
            float edge = -radius - height / 2F;
            if (v == 0 && i % 3 != 0) {
                fire.addOrReplaceChild(link + "Flame", CubeListBuilder.create()
                        .texOffs(u, v + 16).addBox(-3, edge - 1.45F, -1, 6, 2, 2)
                        .texOffs(u, v + 24).addBox(-0.35F, edge - 2.35F - i % 3 * 0.25F, -0.6F, 3, 2, 1)
                        .texOffs(u, v + 32).addBox(1.25F, edge - 3.1F - i % 3 * 0.15F, -0.4F, 2, 2, 1), spoke);
            } else if (v != 0) {
                float side = i % 2 == 0 ? -1.17F : -depth + 0.17F;
                fire.addOrReplaceChild(link + "Flame", CubeListBuilder.create()
                        .texOffs(u, v + 16).addBox(-2, edge - 0.65F, side, 4, 2, depth + 1)
                        .texOffs(u, v + 24).addBox(-2.4F, edge - 0.95F, side + 0.5F, 2, 1, depth), spoke);
            }
        }
    }

    private static void eye(PartDefinition facet, int i) {
        PartDefinition socket = facet.addOrReplaceChild("socket" + i, CubeListBuilder.create()
                .texOffs(0, 208).addBox(-4.93F, -3, -3.08F, 10, 6, 6),
                PartPose.offset(0, -18.8F, 0));
        socket.addOrReplaceChild("pupil" + i, CubeListBuilder.create()
                .texOffs(40, 208).addBox(-1, -2, -3.3F, 2, 4, 1), PartPose.ZERO);
        socket.addOrReplaceChild("upper" + i, CubeListBuilder.create()
                .texOffs(56, 208).addBox(-5, 0, -4.35F, 10, 3, 1), PartPose.offset(0, -3, 0));
        socket.addOrReplaceChild("lower" + i, CubeListBuilder.create()
                .texOffs(80, 208).addBox(-5, -3, -4.35F, 10, 3, 1), PartPose.offset(0, 3, 0));
    }
}
