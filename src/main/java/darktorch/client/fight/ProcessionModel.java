package darktorch.client.fight;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The Procession, a length at a time. Each faces +z and stands on y 0, which is the rock. A first draft by Opus, for Astra to go over; its
 * skin is drawn by tools/draw_procession.py.
 */
final class ProcessionModel {
    private ProcessionModel() {}

    private static final CubeDeformation NONE = CubeDeformation.NONE;

    /** One plate of it, with its two legs and, where it has one, its arm on either side. */
    static LayerDefinition plate() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-13, -22, -16, 26, 14, 32), PartPose.ZERO);
        // The back edge of each rides over the front of the next one behind.
        PartDefinition shell = body.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 46).addBox(-12, -5, -20, 24, 5, 36), PartPose.offsetAndRotation(0, -24, 0, -0.07f, 0, 0));
        for (int side : new int[] {1, -1}) {
            String of = side > 0 ? "_left" : "_right";
            boolean flip = side < 0;
            shell.addOrReplaceChild("slope" + of, CubeListBuilder.create().texOffs(0, 87).mirror(flip).addBox(flip ? -15 : 0, 0, -20, 15, 4, 36, new CubeDeformation(-0.02f)).texOffs(100, 234).mirror(flip).addBox(flip ? -18 : 13, 0.5f, -23, 5, 3, 7), PartPose.offsetAndRotation(side * 11, -5, 0, 0, 0, side * 0.6f));
            PartDefinition leg = body.addOrReplaceChild("leg" + of, CubeListBuilder.create().texOffs(0, 127).mirror(flip).addBox(flip ? -16 : 0, -2.5f, -2.5f, 16, 5, 5), PartPose.offsetAndRotation(side * 12, -13, 0, 0, 0, side * -0.25f));
            PartDefinition shin = leg.addOrReplaceChild("shin" + of, CubeListBuilder.create().texOffs(42, 127).mirror(flip).addBox(flip ? -19 : -1, -2, -2, 20, 4, 4), PartPose.offsetAndRotation(side * 15, 0, 0, 0, 0, side * 1.35f));
            shin.addOrReplaceChild("toe" + of, CubeListBuilder.create().texOffs(90, 127).mirror(flip).addBox(flip ? -8 : 0, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(side * 18, 0, 0, 0, 0, side * 0.3f));
            arm(body, side, of, flip);
        }
        // The last of it trails two long ones.
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 46).addBox(-12, -23, -28, 24, 5, 14, new CubeDeformation(-2, 0, 0)), PartPose.ZERO);
        for (int side : new int[] {1, -1}) {
            PartDefinition a = tail.addOrReplaceChild("trail" + side, CubeListBuilder.create().texOffs(32, 230).addBox(-1.5f, -1.5f, -20, 3, 3, 20, NONE), PartPose.offsetAndRotation(side * 8, -16, -24, 0.25f, side * -0.35f, 0));
            a.addOrReplaceChild("trail_end" + side, CubeListBuilder.create().texOffs(32, 230).addBox(-1.5f, -1.5f, -20, 3, 3, 20, new CubeDeformation(-0.4f)), PartPose.offsetAndRotation(0, 0, -19, -0.35f, side * 0.2f, 0));
        }
        return LayerDefinition.create(mesh, 128, 256);
    }

    private static void arm(PartDefinition body, int side, String of, boolean flip) {
        PartDefinition arm = body.addOrReplaceChild("arm" + of, CubeListBuilder.create().texOffs(0, 139).mirror(flip).addBox(flip ? -14 : 0, -3, -3, 14, 6, 6), PartPose.offsetAndRotation(side * 12, -19, 6, 0, 0, side * 0.1f));
        PartDefinition fore = arm.addOrReplaceChild("fore" + of, CubeListBuilder.create().texOffs(40, 139).mirror(flip).addBox(flip ? -14 : 0, -2.5f, -2.5f, 14, 5, 5), PartPose.offsetAndRotation(side * 13, 0, 0, 0, 0, side * -0.25f));
        PartDefinition hand = fore.addOrReplaceChild("hand" + of, CubeListBuilder.create().texOffs(78, 139).mirror(flip).addBox(flip ? -6 : 0, -1.5f, -3.5f, 6, 3, 7), PartPose.offsetAndRotation(side * 13.5f, 0, 0, 0, 0, side * 0.5f));
        for (int k = 0; k < 4; k++) {
            PartDefinition f = hand.addOrReplaceChild("finger" + k + of, CubeListBuilder.create().texOffs(104, 139).mirror(flip).addBox(flip ? -4 : 0, -1, -0.8f, 4, 2, 1.6f), PartPose.offsetAndRotation(side * 5.5f, -0.4f, -2.7f + k * 1.8f, 0, 0, side * 1));
            f.addOrReplaceChild("tip" + k + of, CubeListBuilder.create().texOffs(104, 139).mirror(flip).addBox(flip ? -3.5f : 0, -1, -0.8f, 3.5f, 2, 1.6f, new CubeDeformation(-0.1f)), PartPose.offsetAndRotation(side * 3.6f, 0, 0, 0, 0, side * 1.2f));
        }
        hand.addOrReplaceChild("thumb" + of, CubeListBuilder.create().texOffs(104, 139).mirror(flip).addBox(flip ? -4 : 0, -1, -1, 4, 2, 2), PartPose.offsetAndRotation(side * 1.5f, 0.5f, 3.4f, 0, side * -0.7f, side * 0.8f));
        PartDefinition lamp = hand.addOrReplaceChild("lamp" + of, CubeListBuilder.create().texOffs(0, 153).addBox(-4, 5, -4, 8, 10, 8)
                .texOffs(52, 153).addBox(-5, 3.5f, -5, 10, 2, 10).texOffs(52, 153).addBox(-5, 14.5f, -5, 10, 2, 10).texOffs(92, 153).addBox(-3, 0, 0, 6, 4, 0), PartPose.offset(side * 5, 1, 0));
        lamp.addOrReplaceChild("flame" + of, CubeListBuilder.create().texOffs(32, 153).addBox(-2.5f, 6.5f, -2.5f, 5, 7, 5), PartPose.ZERO);
    }

    static LayerDefinition head() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 171).addBox(-15, -29, -14, 30, 12, 30).texOffs(0, 0).addBox(-13, -20, -18, 26, 14, 32, new CubeDeformation(-1.5f, -2, -2)), PartPose.ZERO);
        head.addOrReplaceChild("brow", CubeListBuilder.create().texOffs(0, 213).addBox(-11, -4, 0, 22, 9, 12), PartPose.offsetAndRotation(0, -23, 14, -0.25f, 0, 0));
        for (int side : new int[] {1, -1}) {
            String of = side > 0 ? "_left" : "_right";
            boolean flip = side < 0;
            head.addOrReplaceChild("cheek" + of, CubeListBuilder.create().texOffs(0, 87).mirror(flip).addBox(flip ? -15 : 0, 0, -20, 15, 4, 36, new CubeDeformation(-1.5f, 0, -3)), PartPose.offsetAndRotation(side * 13, -28, 2, 0, side * 0.12f, side * 0.75f));
            for (int k = 0; k < 2; k++) head.addOrReplaceChild("eye" + k + of, CubeListBuilder.create().texOffs(84, 234).addBox(-2.5f, -2.5f, -1, 5, 5, 2, new CubeDeformation(k * -0.5f)), PartPose.offsetAndRotation(side * (k == 0 ? 7.5f : 13), k == 0 ? -23 : -22, k == 0 ? 26 : 15.5f, -0.2f, side * (k == 0 ? 0.3f : 0.7f), 0));
            // Jaws that come round from the sides and meet in front.
            PartDefinition jaw = head.addOrReplaceChild("jaw" + of, CubeListBuilder.create().texOffs(68, 213).mirror(flip).addBox(-2.5f, -2.5f, 0, 5, 5, 14), PartPose.offsetAndRotation(side * 11, -12, 12, 0.1f, side * 0.75f, 0));
            PartDefinition mid = jaw.addOrReplaceChild("jaw_mid" + of, CubeListBuilder.create().texOffs(0, 234).mirror(flip).addBox(-2, -2, 0, 4, 4, 12), PartPose.offsetAndRotation(0, 0, 13, 0, side * -0.75f, 0));
            mid.addOrReplaceChild("jaw_tip" + of, CubeListBuilder.create().texOffs(0, 234).mirror(flip).addBox(-1.5f, -1.5f, 0, 3, 3, 10, NONE), PartPose.offsetAndRotation(0, 0, 11.5f, 0, side * -0.85f, 0));
            PartDefinition at = head;
            for (int k = 0; k < 4; k++) at = at.addOrReplaceChild("feeler" + k + of, CubeListBuilder.create().texOffs(32, 230).addBox(-1, -1, 0, 2, 2, 20, new CubeDeformation(-0.12f * k)), k == 0 ? PartPose.offsetAndRotation(side * 7, -28, 20, 0.75f, side * 0.45f, 0) : PartPose.offsetAndRotation(0, 0, 19.5f, k == 3 ? -0.5f : -0.32f, side * 0.16f, 0));
            // The first pair of legs is for holding things up to the jaws.
            PartDefinition leg = head.addOrReplaceChild("leg" + of, CubeListBuilder.create().texOffs(0, 127).mirror(flip).addBox(flip ? -16 : 0, -2.5f, -2.5f, 16, 5, 5), PartPose.offsetAndRotation(side * 11, -12, 4, 0, side * -0.6f, side * -0.1f));
            PartDefinition shin = leg.addOrReplaceChild("shin" + of, CubeListBuilder.create().texOffs(42, 127).mirror(flip).addBox(flip ? -19 : -1, -2, -2, 20, 4, 4), PartPose.offsetAndRotation(side * 15, 0, 0, 0, side * -0.8f, side * 0.9f));
            shin.addOrReplaceChild("toe" + of, CubeListBuilder.create().texOffs(90, 127).mirror(flip).addBox(flip ? -8 : 0, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(side * 18, 0, 0, 0, 0, side * 0.3f));
        }
        return LayerDefinition.create(mesh, 128, 256);
    }
}
