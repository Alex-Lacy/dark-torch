package darktorch.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The one body all the Hydra's necks grow from: a beast as wide as a house, sunk to the belly in the mud. Nine swollen
 * shoulders, four legs, a tail, a hump of sepals lapped like scales, and something red under them. It's drawn over the
 * wood it stands on, at the same ten units to a block as the heads.
 */
public final class HydraBodyModel {
    private HydraBodyModel() {}

    public static final int SHOULDERS = 9, SEPALS = 6, LEGS = 4, TAIL = 5;
    /** Where in the texture the pieces that come in two kinds are. */
    private static final int[][] SHOULDER = {{136, 40}, {0, 56}}, KNUCKLE = {{56, 161}, {56, 175}}, LIP = {{222, 139}, {222, 148}}, LOW = {{0, 139}, {62, 95}, {116, 65}, {64, 139}, {0, 126}, {42, 126}},
            HIGH = {{172, 139}, {216, 14}, {244, 8}, {128, 160}, {216, 25}, {244, 15}}, LENGTHS = {{116, 79}, {0, 95}, {184, 111}, {126, 113}, {128, 138}};

    private static CubeListBuilder at(CubeListBuilder c, int[] uv) {
        return c.texOffs(uv[0], uv[1]);
    }

    private static CubeListBuilder at(int[] uv) {
        return at(CubeListBuilder.create(), uv);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int k = 0; k < SHOULDERS; k++) {
            // The front is where the neck comes out; every third one sits a little lower.
            int low = k % 3 == 1 ? 1 : 0;
            PartDefinition s = root.addOrReplaceChild("shoulder_" + k, at(at(SHOULDER[k % 2]).addBox(-15.5f, -11 + low, -45, 31, 12, 27), KNUCKLE[k % 2]).addBox(-12, -7, -50, 24, 8, 6),
                    PartPose.rotation(0, (k + 0.5f) * Mth.TWO_PI / SHOULDERS, 0));
            // A split collar where the neck comes through. With no neck in it, it's a wet hole.
            s.addOrReplaceChild("collar_" + k, CubeListBuilder.create().texOffs(0, 161).addBox(-7, -2.4f, -7, 14, 3, 14), PartPose.offset(0, -11, -32));
            for (int j = 0; j < 4; j++) s.addOrReplaceChild("lip_" + k + "_" + j, at(LIP[j % 2]).addBox(-5, -6, -1, 10, 7, 2),
                    PartPose.offsetAndRotation(j == 1 ? 7 : j == 3 ? -7 : 0, -11.5f, j == 0 ? -39 : j == 2 ? -25 : -32, 0.5f, -j * Mth.HALF_PI, 0));
            for (int j = -1; j <= 1; j += 2) s.addOrReplaceChild("thorn_" + k + "_" + j, CubeListBuilder.create()
                    .texOffs(244, 0).addBox(-1.5f, -5, -1.5f, 3, 5, 3).texOffs(244, 22).addBox(-1, -8, -0.5f, 2, 4, 2),
                    PartPose.offsetAndRotation(j * 11, -10 + low, j * 4 - 38, 0.45f, 0, j * 0.35f));
        }
        // Four legs, splayed out under the weight of it, with the knees up and the claws in the mud.
        for (int k = 0; k < LEGS; k++) {
            PartDefinition leg = root.addOrReplaceChild("leg_" + k, CubeListBuilder.create(), PartPose.rotation(0, (k < 2 ? 1 : -1) * (k % 2 == 0 ? 1 : 3) * Mth.TWO_PI / SHOULDERS, 0));
            PartDefinition thigh = leg.addOrReplaceChild("thigh_" + k, CubeListBuilder.create()
                    .texOffs(136, 0).addBox(-7, -7, -22, 14, 14, 26)
                    .texOffs(244, 0).addBox(-1.5f, -11, -20, 3, 5, 3).texOffs(244, 0).addBox(-1.5f, -10, -11, 3, 5, 3), PartPose.offsetAndRotation(0, -8, -40, -0.5f, 0, 0));
            PartDefinition shin = thigh.addOrReplaceChild("shin_" + k, CubeListBuilder.create()
                    .texOffs(184, 79).addBox(-5, -5, -20, 10, 10, 22), PartPose.offsetAndRotation(0, 0, -19, 1.45f, 0, 0));
            PartDefinition foot = shin.addOrReplaceChild("foot_" + k, CubeListBuilder.create()
                    .texOffs(178, 160).addBox(-7, -3, -12, 14, 6, 14), PartPose.offsetAndRotation(0, 0, -18, -0.95f, 0, 0));
            for (int j = -1; j <= 1; j++) foot.addOrReplaceChild("toe_" + k + "_" + j, CubeListBuilder.create()
                    .texOffs(216, 0).addBox(-2, -1.5f, -9, 4, 4, 10).texOffs(116, 56).addBox(-1, 0, -14, 2, 3, 6), PartPose.offsetAndRotation(j * 5, 0, -11, 0.2f, -j * 0.35f, 0));
        }
        // And a tail, on the side away from the way in.
        PartDefinition on = root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(0, -6, 42, 0, Mth.PI, 0));
        for (int k = 0; k < TAIL; k++) {
            int w = 16 - k * 3;
            on = on.addOrReplaceChild("tail_" + k, at(LENGTHS[k]).addBox(-w / 2f, -w / 2f, -16, w, w, 18).texOffs(244, 0).addBox(-1.5f, -w / 2f - 4, -9, 3, 5, 3),
                    PartPose.offset(0, k == 0 ? 0 : 1.2f, k == 0 ? 0 : -15));
        }
        root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-12, -20, -12, 24, 14, 24), PartPose.ZERO)
                .addOrReplaceChild("core_across", CubeListBuilder.create().texOffs(0, 0).addBox(-12, -19.6f, -12, 24, 14, 24), PartPose.rotation(0, Mth.PI / 4, 0));
        root.addOrReplaceChild("heart", CubeListBuilder.create().texOffs(62, 113).addBox(-6, -27, -6, 12, 8, 12), PartPose.ZERO);
        for (int k = 0; k < SEPALS; k++) {
            int odd = k % 2 * 3;
            root.addOrReplaceChild("low_" + k, CubeListBuilder.create(), PartPose.rotation(0, k * Mth.TWO_PI / SEPALS, 0))
                    .addOrReplaceChild("low_sepal_" + k, at(at(at(LOW[odd]).addBox(-14, -17, -2, 28, 18, 4), LOW[odd + 1]).addBox(-9, -24, -1.5f, 18, 8, 3), LOW[odd + 2]).addBox(-4, -29, -1, 8, 6, 2), PartPose.offset(0, -9, -26));
            root.addOrReplaceChild("high_" + k, CubeListBuilder.create(), PartPose.rotation(0, (k + 0.5f) * Mth.TWO_PI / SEPALS, 0))
                    .addOrReplaceChild("high_sepal_" + k, at(at(at(HIGH[odd]).addBox(-11, -17, -1.5f, 22, 18, 3), HIGH[odd + 1]).addBox(-6, -25, -1, 12, 9, 2), HIGH[odd + 2]).addBox(-2, -30, -0.5f, 4, 6, 1), PartPose.offset(0, -17, -18));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }
}
