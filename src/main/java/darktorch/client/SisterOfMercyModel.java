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

/**
 * The Sister of Mercy: a nun in soaked robes, head bowed over the bronze ewer she carries in both hands.
 * The texture is drawn by tools/draw_sister_of_mercy.py, which repeats the box sizes and texture offsets below.
 *
 * <pre>
 * root
 *   body                torso, cape and belt
 *     head              turns at the neck; at rest it is bowed
 *       veil_front, veil_back, veil_right, veil_left
 *       halo            the ring of droplets: spin it with yRot
 *     scapular_front, scapular_back, cord
 *     right_arm         upper arm, turning at the shoulder
 *       right_forearm   sleeve and hand, turning at the elbow
 *         grip          undoes the arm's turn, so that the ewer hangs upright
 *           ewer        zRot tips it: more pours, less rights it
 *     left_arm
 *       left_forearm    its hand cradles the ewer from below
 *   skirt
 *   right_leg, left_leg
 * </pre>
 */
public class SisterOfMercyModel extends EntityModel<LivingEntityRenderState> {
    private static final float HEAD_BOW = 0.3F;
    private static final int DROPLETS = 12;
    private static final float HALO_RADIUS = 7.0F;

    public SisterOfMercyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.2F))
                .texOffs(28, 22).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.9F))
                .texOffs(56, 34).addBox(-4.0F, 10.5F, -3.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.75F, 0.25F, 0.75F)),
                PartPose.ZERO);
        addHead(body);
        addHabit(root, body);
        addArms(body);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addHead(PartDefinition body) {
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(32, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.5F))
                .texOffs(40, 80).addBox(-3.5F, -10.2F, -3.5F, 7.0F, 1.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, HEAD_BOW, 0.0F, 0.0F));
        // Cloth hangs straight down whatever the head does, so the front of the veil swings a little clear of her bowed face.
        head.addOrReplaceChild("veil_front", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.7F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(0.0F, -9.7F, -4.1F, -0.2F, 0.0F, 0.0F));
        head.addOrReplaceChild("veil_back", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-5.0F, 0.0F, -2.0F, 10.0F, 18.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -8.8F, 4.7F, -0.02F, 0.0F, 0.0F));
        head.addOrReplaceChild("veil_right", CubeListBuilder.create()
                .texOffs(0, 80).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 11.0F, 8.0F),
                PartPose.offsetAndRotation(-4.3F, -9.2F, 0.6F, 0.0F, 0.0F, 0.17F));
        head.addOrReplaceChild("veil_left", CubeListBuilder.create()
                .texOffs(20, 80).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 11.0F, 8.0F),
                PartPose.offsetAndRotation(4.3F, -9.2F, 0.6F, 0.0F, 0.0F, -0.17F));

        // Large and small drops take turns. The ring is level with the head, so it bows with her.
        CubeListBuilder drops = CubeListBuilder.create();
        for (int i = 0; i < DROPLETS; i++) {
            float angle = (float) Math.PI * 2.0F * i / DROPLETS;
            float x = HALO_RADIUS * (float) Math.cos(angle);
            float z = HALO_RADIUS * (float) Math.sin(angle);
            if (i % 3 == 0) {
                drops.texOffs(0, 110).addBox(x - 1.0F, -1.0F, z - 1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F));
                // The narrow tip that makes it a drop and not a cube.
                drops.texOffs(8, 110).addBox(x - 0.5F, -1.5F, z - 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F));
            } else if (i % 3 == 1) {
                drops.texOffs(8, 110).addBox(x - 0.5F, -0.5F, z - 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F));
            } else {
                drops.texOffs(12, 110).addBox(x - 0.5F, -1.0F, z - 0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F, 0.0F, -0.12F));
            }
        }
        head.addOrReplaceChild("halo", drops, PartPose.offset(0.0F, -13.2F, 0.0F));
    }

    private static void addHabit(PartDefinition root, PartDefinition body) {
        body.addOrReplaceChild("scapular_front", CubeListBuilder.create()
                .texOffs(84, 22).addBox(-3.0F, 0.0F, -1.0F, 6.0F, 18.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.5F, -2.8F, -0.06F, 0.0F, 0.0F));
        body.addOrReplaceChild("scapular_back", CubeListBuilder.create()
                .texOffs(98, 22).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 18.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.5F, 2.8F, 0.06F, 0.0F, 0.0F));
        body.addOrReplaceChild("cord", CubeListBuilder.create()
                .texOffs(112, 22).addBox(0.0F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(4.4F, 11.0F, -1.5F, 0.0F, 0.0F, -0.08F));

        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(56, 22).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.4F, 0.4F, 0.7F))
                .texOffs(0, 44).addBox(-5.0F, 5.0F, -4.0F, 10.0F, 7.0F, 8.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 60).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(48, 60).addBox(-1.5F, 10.0F, -4.5F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.1F, 0.0F, 0.1F)),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 60).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(66, 60).addBox(-1.5F, 10.0F, -4.5F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.1F, 0.0F, 0.1F)),
                PartPose.offset(2.0F, 12.0F, 0.0F));
    }

    private static void addArms(PartDefinition body) {
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(36, 44).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(-5.8F, 2.5F, 0.0F, -0.3F, 0.0F, 0.0F));
        // The sleeve, the wet cloth sagging under it, and the hand.
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(68, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.25F))
                .texOffs(84, 60).addBox(-2.0F, 2.0F, 2.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(0, 60).addBox(0.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -1.047F, -0.048F, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(52, 44).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offsetAndRotation(5.8F, 2.5F, 0.0F, -0.3F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(92, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.25F))
                .texOffs(96, 60).addBox(-2.0F, 2.0F, 2.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(12, 60).addBox(-2.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.63F, 0.22F, 0.0F));

        // These angles undo the right arm's and forearm's together. Change all three together.
        PartDefinition grip = rightForearm.addOrReplaceChild("grip", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.0F, 7.0F, 0.0F, 1.3477F, 0.0241F, 0.0418F));
        // The hand closes round the handle, at the ewer's own zero point.
        grip.addOrReplaceChild("ewer", CubeListBuilder.create()
                .texOffs(0, 100).addBox(2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.2F))
                .texOffs(20, 100).addBox(3.5F, 4.0F, -1.5F, 3.0F, 1.0F, 3.0F)
                .texOffs(32, 100).addBox(3.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F, 0.1F, -0.2F))
                .texOffs(44, 100).addBox(3.0F, -4.0F, -2.0F, 4.0F, 1.0F, 4.0F)
                .texOffs(60, 100).addBox(6.9F, -4.2F, -1.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(68, 100).addBox(-0.5F, -3.9F, -0.5F, 4.0F, 1.0F, 1.0F)
                .texOffs(78, 100).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.05F, 0.0F, -0.05F))
                .texOffs(82, 100).addBox(0.0F, 0.9F, -0.5F, 3.0F, 1.0F, 1.0F)
                .texOffs(90, 100).addBox(7.9F, -3.3F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F, 0.0F, -0.15F)),
                PartPose.rotation(0.0F, 0.0F, 0.14F));
    }
}
