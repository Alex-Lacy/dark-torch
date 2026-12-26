package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LeviathanModel extends EntityModel<LivingEntityRenderState> {
    public LeviathanModel(ModelPart root) {
        super(root);
    }

    private static PartDefinition plate(PartDefinition parent, String name, int u, int v,
            float x, float y, float z, int w, int h, int d, float pitch, float yaw, float roll) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v)
                .addBox(-w / 2F, -h / 2F, -d / 2F, w, h, d),
                PartPose.offsetAndRotation(x, y, z, pitch, yaw, roll));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition neck = mesh.getRoot().addOrReplaceChild("neck", CubeListBuilder.create(),
                PartPose.offset(0, -22, -164));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-27, -26, -32, 54, 36, 36)
                .texOffs(0, 179).addBox(-24, -11, -68, 48, 15, 58)
                .texOffs(0, 88).addBox(-21, -19, -59, 42, 12, 32)
                .texOffs(96, 152).addBox(-20, 3, -65, 40, 3, 23), PartPose.ZERO);
        plate(head, "crown", 0, 88, 0, -26, -18, 45, 14, 32, .21F, 0, 0);
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 179).addBox(-25, 0, -61, 50, 15, 62)
                .texOffs(96, 152).addBox(-19, -2, -57, 38, 3, 23),
                PartPose.offset(0, 11, -6));
        for (int s = -1; s <= 1; s += 2) {
            plate(head, "temple" + s, 176, 88, s * 27, -8, -9, 10, 34, 30, -.29F, s * .24F, 0);
            plate(head, "eye" + s, 0, 136, s * 24, -14, -40, 7, 10, 18, .2F, 0, 0);
            plate(head, "brow" + s, 176, 88, s * 23, -21, -38, 10, 9, 30, .32F, s * .22F, s * .12F);
            plate(head, "nostril" + s, 0, 163, s * 13, -13, -62, 10, 6, 9, .23F, 0, 0);
            plate(jaw, "ramus" + s, 176, 88, s * 25, 3, -8, 9, 20, 28, .32F, 0, 0);
            for (int j = 0; j < 3; j++) {
                plate(head, "incisor" + s + "_" + j, 56, 136, s * (3 + 6 * j), 6, -65,
                        5, j == 2 ? 10 : 7, 4, .12F, 0, 0);
                plate(jaw, "cusp" + s + "_" + j, 56, 136, s * (2.8F + 5 * j), -3, -54,
                        4, 8, 4, -.14F, 0, 0);
            }
            for (int i = 0; i < 5; i++) {
                plate(head, "fang" + s + "_" + i, 56, 136, s * 21.5F, 6, -62 + 7 * i,
                        4, i == 0 ? 10 : 7, 5, .16F, 0, 0);
                plate(jaw, "tooth" + s + "_" + i, 56, 136, s * 16.5F, -3, -53 + 7 * i,
                        4, 8, 5, -.18F, 0, 0);
            }
        }
        int[] widths = {46, 50, 53, 54, 53, 51, 49, 46, 43, 40, 36, 32, 28, 24, 20, 16};
        PartDefinition parent = neck;
        for (int i = 0; i < widths.length; i++) {
            int w = widths[i];
            int h = w - 2;
            parent = parent.addOrReplaceChild("ring" + i, CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-w / 2F, -h / 2F, -6, w, h, 36),
                    PartPose.offset(0, 0, i == 0 ? 0 : 23));
            plate(parent, "shield" + i, 0, 88, 0, -h / 2F, 13, w - 8, 14, 32, .23F, 0, 0);
            for (int s = -1; s <= 1; s += 2) {
                plate(parent, "gill" + i + "_" + s, 176, 88, s * w / 2F, -h * .14F, 12,
                        10, w * 5 / 8, 30, -.18F, s * .24F, -s * .26F);
                if (i == 2) {
                    plate(parent, "oar" + s, 0, 88, s * 40, 16, 27, 46, 9, 28, -.22F, -s * .72F, s * .32F);
                }
            }
            if (i == 3 || i == 7 || i == 10) {
                int rise = i == 3 ? 48 : (i == 7 ? 36 : 24);
                PartDefinition fin = plate(parent, "sail" + i, 184, 0, 0, -h / 2F - rise * .44F,
                        23, 10, rise, 22, -.57F, 0, 0);
                plate(fin, "hook" + i, 184, 0, 0, -rise * .48F, 4, 6, rise / 2, 10, -.34F, 0, 0);
                plate(fin, "spur" + i, 184, 0, 0, rise * .21F, 14, 7, rise * 2 / 3, 15, -.24F, 0, 0);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            plate(parent, "fluke" + s, 0, 88, s * 17, 0, 33, 44, 10, 28, .08F, -s * .61F, -s * .22F);
            plate(parent, "tip" + s, 0, 88, s * 37, -6, 54, 32, 6, 16, .19F, -s * .99F, -s * .24F);
        }
        return LayerDefinition.create(mesh, 256, 256);
    }
}
