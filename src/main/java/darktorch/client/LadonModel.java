package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LadonModel extends EntityModel<LivingEntityRenderState> {
    public LadonModel(ModelPart root) {
        super(root);
    }

    private static PartPose pose(float x, float y, float z, float pitch, float yaw, float roll) {
        float rad = (float) Math.PI / 180F;
        return PartPose.offsetAndRotation(x, y, z, pitch * rad, yaw * rad, roll * rad);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        ring(body, 0, 16, 66, 34, 330, 20, 25, 0, 0);
        ring(body, 16, 12, 38, 200, 504, 18, 22, 0, 46);
        ring(body, 28, 8, 15, 20, 350, 13, 17, 12, 88);

        serpent(body, 0, 37.4F, 6.6F, -130, 40.3F, 17.4F);
        serpent(body, 1, 37.9F, 54.1F, -121, 32.5F, 63.2F);
        serpent(body, 2, -6.6F, 37.4F, -166, -17.5F, 39.6F);
        serpent(body, 3, -54.1F, 37.9F, -265, -64.3F, 31.7F);
        serpent(body, 4, -37.4F, -6.6F, -256, -40.3F, -17.4F);
        serpent(body, 5, -37.9F, -54.1F, -301, -32.5F, -63.2F);
        serpent(body, 6, 6.6F, -37.4F, -400, 17.5F, -39.6F);
        serpent(body, 7, 54.1F, -37.9F, -391, 64.3F, -31.7F);
        tree(body);
        return LayerDefinition.create(mesh, 256, 256);
    }

    // Overlapping tangents. The narrow dorsal and ventral plates round off each flank.
    private static void ring(PartDefinition body, int start, int count, float radius, float from, float to,
                             int width, int length, int lift, int v) {
        for (int i = 0; i < count; i++) {
            float angle = from + (to - from) * (i + 0.5F) / count;
            float a = (float) Math.toRadians(angle);
            float taper = i == count - 1 ? 0.79F : (i == 0 || i == count - 2 ? 0.89F : 1F);
            // Pull the two inner ends back to keep the narrow entrance clear.
            float end = lift == 0 ? 0 : (i == 0 ? 2 : (i == count - 1 ? -2 : 0));
            float rise = (i % 2) * 0.24F;
            float inset = width * (1F - taper) / 2F;
            body.addOrReplaceChild("coil_" + (start + i), CubeListBuilder.create()
                .texOffs(0, v).addBox(-width / 2F, -width + 3, end - length / 2F, width, width - 6, length,
                    new CubeDeformation(-inset, -inset, 0))
                .texOffs(96, v).addBox(3 - width / 2F, -width, end - length / 2F + 0.5F, width - 6, width, length - 1,
                    new CubeDeformation(-inset, -inset, 0)),
                pose(radius * (float) Math.cos(a), -lift - rise + inset, radius * (float) Math.sin(a), 0, -angle, 0));
        }
    }

    private static void serpent(PartDefinition body, int k, float x, float z, float yaw, float ax, float az) {
        PartDefinition neck = body.addOrReplaceChild("neck_" + k, CubeListBuilder.create()
            .texOffs(0, 122).addBox(-6, -7, -15, 12, 13, 19), pose(x, -21, z, -20, yaw, 0));
        PartDefinition bend = neck.addOrReplaceChild("neck_b_" + k, CubeListBuilder.create()
            .texOffs(64, 122).addBox(-5, -6, -15, 10, 11, 19), pose(0, -3, -13, 22, 14, 0));
        PartDefinition head = bend.addOrReplaceChild("head_" + k, CubeListBuilder.create()
            .texOffs(0, 158).addBox(-8, -6, -10, 16, 9, 14)
            .texOffs(64, 158).addBox(-6, -3.15F, -17, 12, 6, 9), pose(0, -1, -12, 8, 0, 0));
        head.addOrReplaceChild("jaw_" + k, CubeListBuilder.create()
            .texOffs(0, 184).addBox(-6.5F, 0, -16, 13, 4, 18), PartPose.offset(0, 2.8F, 0));
        socket(head, k + "_left", 1);
        socket(head, k + "_right", -1);

        float fruitZ = k == 7 ? -6 : 0;
        float fruitX = k == 7 ? 1.4F : 0;
        float sink = k == 7 ? 4.5F : (k == 4 || k == 2 ? 2 : 0);
        body.addOrReplaceChild("apple_" + k, CubeListBuilder.create()
            .texOffs(128, 122).addBox(fruitX - 4, sink - 8, fruitZ - 4, 8, 8, 8)
            .texOffs(162, 122).addBox(fruitX - 1, sink - 11, fruitZ - 1, 2, 4, 2),
            pose(ax, -18 - 2 * (k % 2), az, 0, k == 7 ? 0 : 17 + 47 * k, 7 - k * 2));
    }

    private static void socket(PartDefinition head, String side, int sign) {
        head.addOrReplaceChild("eye_" + side, CubeListBuilder.create()
            .texOffs(128, 144).addBox(-1, -2.5F, -4, 2, 5, 8), PartPose.offset(sign * 7.8F, -1.6F, -5.9F));
        head.addOrReplaceChild("lid_" + side, CubeListBuilder.create()
            .texOffs(152, 144).addBox(-1, -2.5F, -4, 2, 5, 8), PartPose.offset(sign * 7.9F, -1.6F, -5.9F));
    }

    private static PartDefinition limb(PartDefinition parent, String name, float x, float y, float z,
                                       int w, int length, float pitch, float yaw, float roll) {
        PartDefinition fork = parent.addOrReplaceChild(name + "_base", CubeListBuilder.create(),
            pose(x, y, z, 0, yaw, 0));
        return fork.addOrReplaceChild(name, CubeListBuilder.create()
            .texOffs(184, 0).addBox(-w / 2F, 1 - length, -w / 2F, w, length, w),
            pose(0, 0, 0, pitch, 0, roll));
    }

    private static void tree(PartDefinition body) {
        PartDefinition stump = body.addOrReplaceChild("tree", CubeListBuilder.create()
            .texOffs(184, 0).addBox(-8, -31, -8, 16, 31, 16), pose(0, 0, 0, 1, 0, -4));
        for (int i = 0; i < 5; i++) {
            limb(stump, "rootlet_" + i, 0, -15, 0, 7, 24, 0, i * 72, 120);
        }
        PartDefinition bole = limb(stump, "bole", 0, -27, 0, 12, 22, -8, 0, 16);
        PartDefinition crook = limb(bole, "crook", 0, -19, 0, 8, 20, 20, 0, -34);
        PartDefinition crown = limb(crook, "crown", 0, -17, 0, 5, 18, -7, 0, 42);
        limb(crown, "thorn", 0, -13, 0, 2, 9, 12, 0, -52);
        limb(crook, "spur", 0, -14, 0, 3, 15, 17, 0, -48);
        finger(bole, "east", -15, 16, 50, -60, 27);
        finger(bole, "west", -16, 202, 71, -61, 30);
        finger(bole, "north", -17, 109, 51, -38, 23);
        finger(bole, "south", -17, -84, 53, -56, 23);
        limb(stump, "splinter", 5, -18, 2, 4, 13, 0, 34, 55);
        limb(crown, "hook", 0, -16, 0, 3, 8, -46, 0, 25);
        limb(bole, "snag", -3, -16, -3, 3, 12, 38, 0, -34);
    }

    private static void finger(PartDefinition trunk, String name, int y, int yaw, int roll, int bend, int length) {
        PartDefinition arm = limb(trunk, name, 0, y, 0, 7, length, 0, yaw, roll);
        PartDefinition tip = limb(arm, name + "_tip", 0, 2 - length, 0, 4, 18, 11, 0, bend);
        limb(tip, name + "_nail", 0, -15, 0, 2, 11, -18, 0, -41);
        limb(arm, name + "_fork", 0, 6 - length, 0, 3, 16, -27, 0, 34);
    }
}
