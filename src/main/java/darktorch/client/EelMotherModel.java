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

public class EelMotherModel extends EntityModel<LivingEntityRenderState> {
    public EelMotherModel(ModelPart root) {
        super(root);
    }

    // Concentric steps sample the same skin at matching heights. The narrower
    // steps reach farther past each joint to fill the outside of a bend.
    private static CubeListBuilder length(float z, float w, float h, int skin, int sail) {
        CubeListBuilder b = CubeListBuilder.create();
        band(b, z, w, h, 44, skin, 8);
        band(b, z, w * 0.91F, h, 47, skin, 5);
        band(b, z, w * 0.76F, h, 50, skin, 2);
        band(b, z, w * 0.49F, h, 45, skin, 0);
        band(b, z, w * 0.62F, h, 54, skin, 4);
        return b.texOffs(158, sail).addBox(-0.5F, -h / 2.0F - 12, z - 22, 1, 15, 44,
            new CubeDeformation(w * 0.012F, 0, 0));
    }

    private static void band(CubeListBuilder b, float z, float width, float height, float depth, int skin, int inset) {
        int rows = 36 - 2 * inset;
        b.texOffs(0, skin + inset).addBox(-16, -rows / 2.0F, z - 23, 32, rows, 46,
            new CubeDeformation((width - 32) / 2.0F, (height / 36.0F - 1) * rows / 2.0F, (depth - 46) / 2.0F));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition middle = body.addOrReplaceChild("middle", length(0, 34, 37, 0, 59), PartPose.offset(0, 5.5F, 0));
        PartDefinition f1 = middle.addOrReplaceChild("front_1", length(-21, 33, 36, 82, 0), PartPose.offset(0, 0, -21));
        PartDefinition f2 = f1.addOrReplaceChild("front_2", length(-21, 31, 35, 0, 0), PartPose.offset(0, 0, -42));
        PartDefinition neck = f2.addOrReplaceChild("front_3", length(-21, 29, 33, 82, 118), PartPose.offset(0, 0, -42));
        PartDefinition tail = middle;
        tail = tail.addOrReplaceChild("back_1", length(21, 33, 36, 82, 0), PartPose.offset(0, 0, 21));
        tail = tail.addOrReplaceChild("back_2", length(21, 31, 35, 0, 0), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_3", length(21, 28, 33, 82, 59), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_4", length(21, 24, 31, 0, 0), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_5", length(21, 20, 28, 82, 0), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_6", length(21, 16, 25, 0, 0), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_7", length(21, 12, 21, 82, 59), PartPose.offset(0, 0, 42));
        tail = tail.addOrReplaceChild("back_8", length(21, 8, 16, 0, 0), PartPose.offset(0, 0, 42));
        tail.addOrReplaceChild("tip", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-16, -18, -14, 32, 36, 46, new CubeDeformation(-13.5F, -12, -12))
            .texOffs(182, 207).addBox(-0.5F, -19, 0, 1, 30, 19, new CubeDeformation(0.1F, 0, 0))
            .texOffs(222, 210).addBox(-0.5F, -15, 18, 1, 25, 10), PartPose.offset(0, 0, 42));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 164).addBox(-15, -15, -38, 30, 13, 38)
            .texOffs(115, 224).addBox(-8, -20, -23.5F, 16, 8, 14, new CubeDeformation(3, 0, 4.5F))
            .texOffs(136, 179).addBox(-8, -14, -16, 16, 26, 18, new CubeDeformation(5.7F, 0.8F, -1.5F))
            .texOffs(0, 164).addBox(-15, -15, -44, 30, 13, 38, new CubeDeformation(-3, -2, -3))
            .texOffs(112, 101).addBox(-8, -3, -14.8F, 16, 10, 2, new CubeDeformation(1.25F, 2.5F, 0)),
            PartPose.offset(0, 0, -42));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(0, 215).addBox(-13, 7, -16, 26, 9, 31, new CubeDeformation(-2.35F, 1, -5))
            .texOffs(0, 215).addBox(-13, 2, -30, 26, 9, 31)
            .texOffs(0, 215).addBox(-13, 4, -35, 26, 9, 31, new CubeDeformation(-3, -1, -3)),
            PartPose.offset(0, 0, -10));

        for (int side = -1; side <= 1; side += 2) {
            head.addOrReplaceChild("cheek" + side, CubeListBuilder.create()
                .texOffs(136, 179).addBox(-8, -14, -17, 16, 26, 18, new CubeDeformation(-4, 1.3F, 0))
                .texOffs(115, 224).addBox(-8, -19, -25.5F, 16, 8, 14, new CubeDeformation(-3.5F, -0.5F, 3.5F))
                .texOffs(112, 82).addBox(side * 2 - 2, -13, -26, 4, 8, 9)
                .texOffs(138, 82).addBox(-side * 4 - 2, -18, -39, 4, 6, 5),
                PartPose.offset(side * 13, 0, 0));
            head.addOrReplaceChild("fangs" + side, CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -2.1F, -37, 0, 7, 22, new CubeDeformation(0.12F, 0, 0)), PartPose.offset(side * 12, 0, 0));
            jaw.addOrReplaceChild("teeth" + side, CubeListBuilder.create()
                .texOffs(112, 0).addBox(0, -3.9F, -29, 0, 6, 22, new CubeDeformation(0.12F, 0, 0)), PartPose.offset(side * 10, 0, 0));
        }

        PartDefinition inner = head.addOrReplaceChild("inner", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-6, -1.9F, -15, 12, 3, 14)
            .texOffs(0, 100).addBox(-4, -2.7F, -18.4F, 8, 3, 12)
            .texOffs(0, 100).addBox(-4, -2, -5, 8, 3, 12, new CubeDeformation(-1, 0.4F, 3.2F))
            .texOffs(0, 116).addBox(-5, 0, -17, 10, 7, 1)
            .texOffs(112, 114).addBox(-5.5F, 0, -16, 0, 7, 7, new CubeDeformation(0.12F, 0, 0))
            .texOffs(112, 114).addBox(5.5F, 0, -16, 0, 7, 7, new CubeDeformation(0.12F, 0, 0)),
            PartPose.offset(0, 0, 4));
        inner.addOrReplaceChild("inner_jaw", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-6, 1, -15.2F, 12, 3, 14, new CubeDeformation(-0.3F, 0, 0))
            .texOffs(23, 116).addBox(-5, -5, -14, 10, 7, 1)
            .texOffs(128, 114).addBox(-4.5F, -5, -13, 0, 7, 7, new CubeDeformation(0.12F, 0, 0))
            .texOffs(128, 114).addBox(4.5F, -5, -13, 0, 7, 7, new CubeDeformation(0.12F, 0, 0)), PartPose.ZERO);

        head.addOrReplaceChild("egg", CubeListBuilder.create()
            .texOffs(206, 179).addBox(-6, -8, -6, 12, 16, 12, new CubeDeformation(3, -3, 1))
            .texOffs(206, 179).addBox(-6, -8, -6, 12, 16, 12, new CubeDeformation(1, -1, 3))
            .texOffs(206, 179).addBox(-6, -8, -6, 12, 16, 12, new CubeDeformation(-1, 1, 0)),
            PartPose.offset(0, 7.1F, -32.7F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
