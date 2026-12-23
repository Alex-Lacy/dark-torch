package darktorch.client.raziel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BookOfRazielModel extends EntityModel<LivingEntityRenderState> {
    public BookOfRazielModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition book = mesh.getRoot().addOrReplaceChild("book", CubeListBuilder.create(), PartPose.ZERO);
        makeFoot(book);
        makeTablet(book);
        PartDefinition wheel = book.addOrReplaceChild("wheel", CubeListBuilder.create(), PartPose.offset(0, -2.45F, 0));
        // Radial envelopes from the common pivot: eye < 3.60, inner 3.76..4.73, outer 5.03..6.05.
        ring(wheel, "ring_outer", 5.5F, 1.2F, 0.74F, 0.94F, -0.54F, 0);
        ring(wheel, "ring_inner", 4.22F, 0.94F, 0.72F, -1.04F, 0.62F, 12);
        makeEye(wheel);
        return LayerDefinition.create(mesh, 128, 128);
    }

    // Centre a small cut stone or inlay on a single texel per face.
    private static void detail(CubeListBuilder b, int u, int v, float x, float y, float z,
                               float w, float h, float d) {
        b.texOffs(u, v).addBox(x - 0.5F, y - 0.5F, z - 0.5F, 1, 1, 1,
            new CubeDeformation((w - 1) / 2, (h - 1) / 2, (d - 1) / 2));
    }

    private static void makeFoot(PartDefinition book) {
        CubeListBuilder b = CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7, 23, -7, 14, 1, 14)
            .texOffs(0, 16).addBox(-6.5F, 21, -6.5F, 13, 2, 13)
            .texOffs(0, 32).addBox(-6, 20, -6, 12, 1, 12)
            .texOffs(0, 46).addBox(-5, 19, -3, 10, 1, 6)
            .texOffs(0, 54).addBox(-4, 17, -2, 8, 2, 4)
            .texOffs(0, 61).addBox(-5, 16, -2.5F, 10, 1, 5);
        for (int s = -1; s <= 1; s += 2) {
            b.texOffs(32, 54).addBox(s * 4.5F - 0.5F, 17, -1.5F, 1, 2, 3);
            b.texOffs(42, 54).addBox(s * 5.5F - 0.5F, 15, -2, 1, 6, 4, new CubeDeformation(0, -1, 0.14F));
            b.texOffs(54, 54).addBox(s * 6.5F - 0.5F, 16.5F, -1, 1, 4, 2, new CubeDeformation(0, -0.5F, 0));
        }
        PartDefinition foot = book.addOrReplaceChild("foot", b, PartPose.ZERO);
        for (int i = 0; i < 12; i++) {
            CubeListBuilder seal = CubeListBuilder.create();
            float x = (i % 3 - 1) * 4;
            detail(seal, 0, 72, x, 0, -6.65F, 1.94F, 0.86F, 0.3F);
            detail(seal, 4, 72, x, 0, -6.69F, 1.54F, 1.54F, 0.26F);
            detail(seal, 0, 72, x, 0, -6.61F, 0.86F, 1.94F, 0.22F);
            detail(seal, 8, 72, x, 0, -6.9F, 1, 1, 0.16F);
            foot.addOrReplaceChild("seal_" + i, seal,
                PartPose.offsetAndRotation(0, 22, 0, 0, -(i / 3) * 1.5707963F, 0));
        }
    }

    private static void makeTablet(PartDefinition book) {
        CubeListBuilder b = CubeListBuilder.create()
            .texOffs(60, 0).addBox(-5, -6, -1.5F, 10, 12, 3)
            .texOffs(88, 0).addBox(-5.5F, -6F, -1.5F, 1, 12, 3, new CubeDeformation(0, 0.05F, 0.2F));
        for (int s = -1; s <= 1; s += 2) {
            b.texOffs(98, 0).addBox(-5.6F, s * 4 - 0.5F, -2, 1, 1, 4, new CubeDeformation(0.12F, 0, 0));
            b.texOffs(98, 6).addBox(3.1F, s * 5 - 0.5F, -2, 2, 1, 4, new CubeDeformation(-0.12F, 0, 0));
        }
        PartDefinition tablet = book.addOrReplaceChild("tablet", b, PartPose.offset(0, 10F, 0));
        for (int i = 0; i < 6; i++) {
            CubeListBuilder row = CubeListBuilder.create();
            for (int k = 0; k < 7; k++) {
                int cut = (k * k + i * 3 + i * k + k / 2 + i / 2) % 5;
                if (cut == 4) continue;
                for (int side = -1; side <= 1; side += 2) {
                    float x = k - 2.75F;
                    detail(row, 12 + cut * 4, 72, x, 0, side * 1.55F, 0.32F, 0.44F + cut * 0.15F, 0.1F);
                    detail(row, 12 + cut * 4, 72, x + 0.39F, (cut - 1.5F) * 0.21F,
                        side * 1.55F, 0.29F, 0.24F, 0.1F);
                }
            }
            tablet.addOrReplaceChild("letters_" + i, row, PartPose.offset(0, i * 1.5F - 3.75F, 0));
        }
        CubeListBuilder crack = CubeListBuilder.create();
        for (int i = 0; i < 12; i++) {
            for (int side = -1; side <= 1; side += 2) {
                detail(crack, 28, 72, (i % 3 - 1) * 0.19F, i + 0.5F, side * 1.67F, 0.55F, 1, 0.12F);
            }
        }
        tablet.addOrReplaceChild("crack", crack, PartPose.offset(0, -6, 0));
    }

    private static void ring(PartDefinition wheel, String name, float radius, float half,
                             float width, float pitch, float roll, int u) {
        PartDefinition hub = wheel.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rim = hub.addOrReplaceChild(name + "_tilt", CubeListBuilder.create(),
            PartPose.offsetAndRotation(0, 0, 0, pitch, 0, roll));
        for (int i = 0; i < 16; i++) {
            CubeListBuilder bar = CubeListBuilder.create();
            bar.texOffs(u + (i % 2) * 6, 76).addBox(-1, -radius - 0.5F, -0.5F, 2, 1, 1,
                new CubeDeformation(half - 1, (width - 1) / 2, -0.13F + (i % 2) * 0.06F));
            if (i % 4 == 0) {
                detail(bar, 24, 76, 0, -radius, 0, 0.7F, width + 0.2F, 1.04F);
            }
            rim.addOrReplaceChild(name + "_arc_" + i, bar,
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, i * 0.3926991F));
        }
    }

    private static void makeEye(PartDefinition wheel) {
        CubeListBuilder b = CubeListBuilder.create()
            .texOffs(60, 20).addBox(-2, -1.5F, -1, 4, 3, 2)
            .texOffs(74, 20).addBox(-1.5F, -1, 1, 3, 2, 1)
            .texOffs(84, 20).addBox(-2, -1.5F, -2, 4, 3, 1);
        for (int s = -1; s <= 1; s += 2) {
            detail(b, 32, 72, s * 2.24F, 0, 0, 0.48F, 1.4F, 1.5F);
        }
        PartDefinition eye = wheel.addOrReplaceChild("eye", b, PartPose.ZERO);
        CubeListBuilder pupil = CubeListBuilder.create();
        detail(pupil, 36, 72, 0, 0, -2.08F, 1.22F, 1.94F, 0.16F);
        detail(pupil, 40, 72, -0.32F, -0.6F, -2.2F, 0.45F, 0.44F, 0.08F);
        eye.addOrReplaceChild("pupil", pupil, PartPose.ZERO);
        lid(eye, "lid_top", -1);
        lid(eye, "lid_bottom", 1);
    }

    private static void lid(PartDefinition eye, String name, int sign) {
        CubeListBuilder b = CubeListBuilder.create().texOffs(60, 28)
            .addBox(-2, -0.5F - sign * 0.25F, -2.92F, 4, 1, 1, new CubeDeformation(0, -0.25F, -0.35F));
        for (int side = -1; side <= 1; side += 2) {
            detail(b, 0, 72, side * 1.73F, -sign * 0.32F, -2.59F, 0.54F, 0.36F, 0.04F);
        }
        if (sign < 0) {
            detail(b, 44, 72, 0, 0.47F, -2.6F, 3.1F, 0.06F, 0.06F);
        }
        eye.addOrReplaceChild(name, b, PartPose.offset(0, sign * 1.5F, 0));
    }
}
