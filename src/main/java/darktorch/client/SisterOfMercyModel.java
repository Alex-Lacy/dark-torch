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
 * The Sister of Mercy, Chesed's stand-in for the witch: a veiled nun in soaked robes who carries a bronze ewer.
 *
 * <p>The resting pose is built in: head bowed, the ewer held by its handle in her right hand and steadied with her left.
 * Her left is +x, her front is -z, y points down and the ground is y = 24.
 *
 * <p>Parts, for whoever animates her:
 * <pre>
 * head                  bowed by HEAD_BOW; holds the wimple, the veil and the nose
 *   halo                the ring of droplets; spin it with yRot, it is centred on its own origin
 * body                  torso, the veil's collar and the veil's fall down her back
 * skirt                 the robe below the waist, pivoting at the waist
 * right_arm             upper arm, pivoting at the shoulder
 *   right_forearm       sleeve and hand, pivoting at the elbow
 *     ewer              upright while the forearm keeps FOREARM_PITCH; its origin is the grip on the handle
 * left_arm
 *   left_forearm
 * </pre>
 * The texture is drawn by tools/draw_sister_of_mercy.py, which repeats the texture offsets used here.
 */
public class SisterOfMercyModel extends EntityModel<LivingEntityRenderState> {
    /** How far the head is bowed at rest, in radians. */
    public static final float HEAD_BOW = 0.24F;
    /** The right forearm's resting pitch. The ewer is turned back by the same angle so that it stands upright. */
    public static final float FOREARM_PITCH = -1.35F;
    /** The left forearm reaches in to steady the ewer's belly. */
    public static final float LEFT_FOREARM_PITCH = -1.1F;
    public static final float LEFT_FOREARM_YAW = 0.4F;
    private static final float HALO_RADIUS = 7.0F;

    public final ModelPart head;
    public final ModelPart halo;
    public final ModelPart body;
    public final ModelPart skirt;
    public final ModelPart rightArm;
    public final ModelPart rightForearm;
    public final ModelPart ewer;
    public final ModelPart leftArm;
    public final ModelPart leftForearm;

    public SisterOfMercyModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.halo = this.head.getChild("halo");
        this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.ewer = this.rightForearm.getChild("ewer");
        this.leftArm = root.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Head in its wimple, the veil over it down to the nose, and the nose showing under the veil's edge.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(32, 0).addBox(-4.5F, -10.5F, -4.5F, 9.0F, 7.0F, 9.0F)
                .texOffs(56, 28).addBox(-1.0F, -4.0F, -6.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, HEAD_BOW, 0.0F, 0.0F));

        // Chesed's ring: six falling drops and six beads between them, a little lower.
        CubeListBuilder drops = CubeListBuilder.create();
        for (int i = 0; i < 12; i++) {
            float angle = (i + 0.5F) * (float) (Math.PI / 6.0);
            float x = HALO_RADIUS * (float) Math.sin(angle);
            float z = -HALO_RADIUS * (float) Math.cos(angle);
            if (i % 2 == 0) {
                drops.texOffs(98, 34).addBox(x - 1.0F, -1.0F, z - 1.0F, 2.0F, 2.0F, 2.0F);
                drops.texOffs(106, 34).addBox(x - 0.5F, -2.0F, z - 0.5F, 1.0F, 1.0F, 1.0F);
            } else {
                drops.texOffs(110, 34).addBox(x - 0.5F, 0.0F, z - 0.5F, 1.0F, 1.0F, 1.0F);
            }
        }
        head.addOrReplaceChild("halo", drops, PartPose.offset(0.0F, -12.5F, 0.0F));

        // Torso, the veil's collar over the shoulders and chest, and the veil's fall down the back.
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
                .texOffs(36, 18).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.5F))
                .texOffs(64, 18).addBox(-5.0F, -1.5F, 3.0F, 10.0F, 12.0F, 1.0F),
                PartPose.ZERO);

        // The robe below the waist, widening to a heavy hem that rests on the ground.
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-4.5F, 0.0F, -3.5F, 9.0F, 6.0F, 7.0F)
                .texOffs(0, 18).addBox(-5.0F, 6.0F, -4.0F, 10.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        // Right arm: the forearm is raised, with a sagging sleeve, and the hand grips the ewer's handle.
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(86, 18).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-6.0F, 2.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(102, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.25F))
                .texOffs(36, 28).addBox(-2.0F, 2.0F, 2.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(48, 28).addBox(0.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, FOREARM_PITCH, 0.0F, 0.0F));

        // The ewer. Its origin is the middle of the handle, inside her fist, and its upright axis is at x = 4.
        rightForearm.addOrReplaceChild("ewer", CubeListBuilder.create()
                .texOffs(84, 34).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F)      // handle
                .texOffs(76, 34).addBox(-0.5F, -3.0F, -0.5F, 3.0F, 1.0F, 1.0F)      // handle, top
                .texOffs(88, 34).addBox(0.5F, 1.0F, -0.5F, 1.0F, 1.0F, 1.0F)        // handle, foot
                .texOffs(36, 34).addBox(2.5F, -3.0F, -1.5F, 3.0F, 1.0F, 3.0F)       // lip
                .texOffs(92, 34).addBox(5.5F, -3.0F, -0.5F, 2.0F, 1.0F, 1.0F)       // spout
                .texOffs(60, 34).addBox(3.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F)       // neck
                .texOffs(48, 34).addBox(2.5F, 0.0F, -1.5F, 3.0F, 1.0F, 3.0F)        // shoulder
                .texOffs(0, 34).addBox(1.5F, 1.0F, -2.5F, 5.0F, 3.0F, 5.0F)         // belly
                .texOffs(68, 34).addBox(3.0F, 4.0F, -1.0F, 2.0F, 1.0F, 2.0F)        // stem
                .texOffs(20, 34).addBox(2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F),       // foot
                PartPose.offsetAndRotation(1.0F, 7.0F, 0.0F, -FOREARM_PITCH, 0.0F, 0.0F));

        // Left arm: the same sleeve, mirrored, with the forearm turned in to steady the ewer.
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror()
                .texOffs(86, 18).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(6.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create().mirror()
                .texOffs(102, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.25F))
                .texOffs(36, 28).addBox(-2.0F, 2.0F, 2.0F, 4.0F, 4.0F, 2.0F)
                .texOffs(48, 28).addBox(-2.0F, 6.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, LEFT_FOREARM_PITCH, LEFT_FOREARM_YAW, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }
}
