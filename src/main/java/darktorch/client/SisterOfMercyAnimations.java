package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class SisterOfMercyAnimations {
    private SisterOfMercyAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe move(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    // Angles in degrees, travel in model pixels. Pitch the arms about the shoulder
    // line, then tip the vessel and both palms together about their common pivot.
    private static Keyframe[] pose(float t, float sway, float drop, float lean, float yaw, float roll,
                                   float bow, float arms, float tip, float bank, float ring, float trail, float step) {
        double pitch = Math.toRadians(lean);
        double twist = Math.toRadians(yaw);
        double side = Math.toRadians(roll);
        float dx = (float) (Math.sin(side) * Math.cos(pitch) - Math.cos(side) * Math.sin(twist) * Math.sin(pitch));
        float dy = (float) (Math.cos(side) * Math.cos(pitch) + Math.sin(side) * Math.sin(twist) * Math.sin(pitch)) - 1;
        float dz = (float) (-Math.cos(twist) * Math.sin(pitch));
        float shoulderX = (float) (5 * Math.cos(side) * Math.cos(twist)) - 5;
        float shoulderY = (float) (-5 * Math.sin(side) * Math.cos(twist));
        float shoulderZ = (float) (-5 * Math.sin(twist));
        float neckX = sway + 11 * dx;
        float neckY = 11 * dy - drop;
        float neckZ = 11 * dz;
        float kneel = Math.max(0F, drop - 0.6F) / 6;
        float hem = trail * 0.45F;
        return new Keyframe[] {
            move(t, sway, -drop, 0),
            turn(t, lean, yaw, roll),
            move(t, neckX, neckY, neckZ),
            turn(t, bow, yaw * 0.6F, roll * 0.65F),
            turn(t, lean - bow + trail + 5, -yaw * 0.25F, -roll * 0.5F),
            move(t, sway + 9 * dx + shoulderX, 9 * dy - drop + shoulderY, 9 * dz + shoulderZ),
            move(t, sway + 9 * dx - shoulderX, 9 * dy - drop - shoulderY, 9 * dz - shoulderZ),
            turn(t, arms, yaw, roll),
            turn(t, tip - arms, 0, bank),
            move(t, neckX + roll * 0.14F, neckY + ring, neckZ - bow * 0.14F),
            turn(t, bow * 0.6F - ring * 2, 0, roll * 1.5F),
            move(t, sway, -drop, 0),
            turn(t, 0, step - yaw * 0.2F, sway * 4),
            new Keyframe(t, KeyframeAnimations.scaleVec(1 + kneel * 0.22F, 1 - drop / 13, 1 + kneel * 0.65F),
                AnimationChannel.Interpolations.CATMULLROM),
            turn(t, -kneel * 11 - hem - Math.abs(step) * 0.4F, 0, sway * 2),
            turn(t, kneel * 7 + hem, 0, sway * 2),
            turn(t, step, 0, -kneel * 8 - hem),
            turn(t, -step, 0, kneel * 8 + hem)
        };
    }

    private static AnimationDefinition animate(AnimationDefinition.Builder builder, Keyframe[][] poses) {
        Keyframe[][] tracks = new Keyframe[poses[0].length][poses.length];
        for (int i = 0; i < poses.length; i++) {
            for (int j = 0; j < tracks.length; j++) {
                tracks[j][i] = poses[i][j];
            }
        }
        AnimationChannel sleeves = rotation(tracks[7]);
        AnimationChannel grip = rotation(tracks[8]);
        return builder
            .addAnimation("body", position(tracks[0]))
            .addAnimation("body", rotation(tracks[1]))
            .addAnimation("head", position(tracks[2]))
            .addAnimation("head", rotation(tracks[3]))
            .addAnimation("train", rotation(tracks[4]))
            .addAnimation("left_arm", position(tracks[5]))
            .addAnimation("right_arm", position(tracks[6]))
            .addAnimation("left_arm", sleeves)
            .addAnimation("right_arm", sleeves)
            .addAnimation("ewer", grip)
            .addAnimation("leftHand", grip)
            .addAnimation("rightHand", grip)
            .addAnimation("halo", position(tracks[9]))
            .addAnimation("halo", rotation(tracks[10]))
            .addAnimation("skirt", position(tracks[11]))
            .addAnimation("skirt", rotation(tracks[12]))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE, tracks[13]))
            .addAnimation("front_panel", rotation(tracks[14]))
            .addAnimation("back_panel", rotation(tracks[15]))
            .addAnimation("leftGore", rotation(tracks[16]))
            .addAnimation("rightGore", rotation(tracks[17]))
            .build();
    }

    private static AnimationChannel rotation(Keyframe[] keys) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, keys);
    }

    private static AnimationChannel position(Keyframe[] keys) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION, keys);
    }

    private static Keyframe[] rest(float t) {
        return pose(t, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public static final AnimationDefinition IDLE = animate(AnimationDefinition.Builder.withLength(5.6F).looping(),
        new Keyframe[][] {
            rest(0),
            pose(1.2F, 0.32F, -0.3F, -2, 3, 2, -5, -4, -2, 2, 0.7F, 2, 0),
            pose(2, 0.42F, -0.2F, -1, 4, 1, -4, -6, -3, 3, 1.3F, 1, 0),
            pose(3.6F, -0.25F, 0.4F, 4, -2, -2, 8, 1, 2, -2, -0.4F, 5, 0),
            pose(4.5F, -0.36F, 0.3F, 3, -3, -2, 7, 2, 1, -1, -0.6F, 2, 0),
            rest(5.6F)
        });

    public static final AnimationDefinition WALK = animate(AnimationDefinition.Builder.withLength(1.6F).looping(),
        new Keyframe[][] {
            pose(0, 0, 0.6F, 6, -7, -2, 5, 1, 2, -2, 0, 6, 11),
            pose(0.2F, 0.85F, 0.1F, 5, -4, 3, 7, 3, 3, -4, -0.6F, 8, 7),
            pose(0.4F, 1.1F, -0.35F, 3, 1, 4, 1, -4, -1, -3, 0.4F, 4, -1),
            pose(0.6F, 0.7F, 0, 4, 5, 3, 0, -6, -4, 1, 0.9F, 2, -8),
            pose(0.8F, 0, 0.6F, 6, 7, 2, 5, 1, 2, 2, 0, 6, -11),
            pose(1, -0.85F, 0.1F, 5, 4, -3, 7, 3, 3, 4, -0.6F, 8, -7),
            pose(1.2F, -1.1F, -0.35F, 3, -1, -4, 1, -4, -1, 3, 0.4F, 4, 1),
            pose(1.4F, -0.7F, 0, 4, -5, -3, 0, -6, -4, -1, 0.9F, 2, 8),
            pose(1.6F, 0, 0.6F, 6, -7, -2, 5, 1, 2, -2, 0, 6, 11)
        });

    // Gather to one side and pour across the body. Water leaves on the way through.
    public static final AnimationDefinition MINISTER = animate(AnimationDefinition.Builder.withLength(1.8F),
        new Keyframe[][] {
            rest(0),
            pose(0.25F, 0.5F, 0.5F, 3, -12, 4, 3, -5, -4, 5, 0.4F, 3, 0),
            pose(0.48F, 0.9F, 0.8F, -5, -29, 7, -5, -14, -10, 10, 1, 6, 0),
            pose(0.58F, 0.8F, 0.6F, -3, -25, 6, -9, -19, -7, 8, 1.4F, 4, 0),
            pose(0.64F, 0.35F, 0.2F, 5, -13, 2, -10, -23, 12, 1, 1.8F, 10, 0),
            pose(0.7F, -0.3F, 0, 13, 2, -3, -8, -24, 38, -7, 2, 16, 0),
            pose(0.82F, -0.9F, 0.5F, 19, 18, -7, -2, -18, 55, -13, 1.2F, 23, 0),
            pose(1.05F, -0.7F, 0.7F, 16, 15, -5, 6, -12, 40, -8, -0.4F, 9, 0),
            pose(1.42F, -0.2F, 0.3F, 6, 5, -2, 8, -2, 6, 1, -0.6F, 1, 0),
            rest(1.8F)
        });

    // Look skyward first, sink under the weight, then lift through the release.
    public static final AnimationDefinition ANOINT = animate(AnimationDefinition.Builder.withLength(2F),
        new Keyframe[][] {
            rest(0),
            pose(0.22F, -0.2F, 0, -6, 3, -2, -25, 1, -3, 3, 1, 4, 0),
            pose(0.4F, -0.6F, 0.6F, -13, 8, -5, -44, 4, -8, 7, 2.7F, 6, 0),
            pose(0.6F, -0.8F, 1.6F, -8, 12, -6, -48, 6, -12, 9, 3.6F, 2, 0),
            pose(0.7F, -0.5F, 0.9F, -5, 9, -4, -51, -12, -18, 6, 3, 6, 0),
            pose(0.8F, 0.2F, -0.7F, -11, 1, 2, -54, -47, 8, 0, 2.4F, 12, 0),
            pose(0.91F, 0.5F, -0.9F, -16, -5, 4, -56, -62, 18, -4, 4.4F, 16, 0),
            pose(1.15F, 0.4F, -0.3F, -13, -6, 3, -52, -51, 9, -5, 5, 8, 0),
            pose(1.55F, 0, 0.5F, 1, -2, -1, -24, -9, -5, 1, 1, 3, 0),
            pose(1.8F, -0.1F, 0.3F, 3, 1, -1, 3, 2, 2, 2, -0.5F, 6, 0),
            rest(2)
        });

    // The ring rises out of the bow before she does.
    public static final AnimationDefinition RITES = animate(AnimationDefinition.Builder.withLength(3.2F),
        new Keyframe[][] {
            rest(0),
            pose(0.2F, 0.65F, 1, 6, -6, 4, 9, -6, -3, 3, 0.6F, 4, 0),
            pose(0.48F, 0.85F, 5.8F, 14, -8, 5, 17, -10, 3, 5, 2, 12, 0),
            pose(0.6F, 0.6F, 6.6F, 19, -5, 3, 23, -4, 8, 2, 2.5F, 14, 0),
            pose(0.95F, 0.15F, 6.5F, 26, -1, 1, 33, 5, 19, -3, 2, 7, 0),
            pose(1.45F, 0, 6.4F, 22, 2, -1, 27, -3, 10, -1, 2.6F, 3, 0),
            pose(2, -0.3F, 6.6F, 30, 4, -3, 36, 6, 25, -5, 3.5F, 8, 0),
            pose(2.38F, -0.2F, 6.5F, 26, 2, -2, 31, 1, 17, -3, 4, 6, 0),
            pose(2.6F, 0, 6.4F, 8, 0, 0, -9, -26, 0, 3, 6, 1, 0),
            pose(2.78F, -0.55F, 5.6F, 5, 5, -4, -12, -23, -6, 4, 4, 4, 0),
            pose(3.04F, -0.4F, 0.8F, 3, 3, -2, -4, -5, -2, 2, 0.2F, 8, 0),
            rest(3.2F)
        });

    public static final AnimationDefinition DRINK = animate(AnimationDefinition.Builder.withLength(1.9F),
        new Keyframe[][] {
            rest(0),
            pose(0.25F, 0.3F, 0.5F, 5, -4, 2, 7, -6, -4, 6, -0.3F, 4, 0),
            pose(0.55F, 0.5F, 0, 0, -7, 3, -9, -28, -30, 26, 0.4F, 6, 0),
            pose(0.8F, 0.3F, -0.2F, -6, -4, 2, -23, -35, -50, 39, 1, 4, 0),
            pose(1.05F, 0, -0.4F, -10, 0, 0, -32, -43, -59, 39, 1.8F, 2, 0),
            pose(1.22F, -0.2F, -0.2F, -8, 2, -1, -29, -40, -56, 38, 1.6F, 1, 0),
            pose(1.55F, -0.35F, 0.3F, 2, 4, -2, -6, -15, -18, 16, 0.2F, 5, 0),
            pose(1.74F, -0.2F, 0.4F, 4, 2, -1, 5, 1, 2, 3, -0.4F, 4, 0),
            rest(1.9F)
        });

    // Final movements
    // Let the drops clear the veil and settle around the hem.
    public static final AnimationDefinition DEATH = animate(AnimationDefinition.Builder.withLength(0.95F)
        .addAnimation("halo", position(new Keyframe[] {
            move(0, 0, 0, 0), move(0.16F, 0, 0, 0), move(0.42F, 0, -3, 3),
            move(0.65F, 0, -14, 6), move(0.82F, 0, -22, 8), move(0.95F, 0, -27.4F, 9)
        }))
        .addAnimation("halo", rotation(new Keyframe[] {
            turn(0, 0, 0, 0), turn(0.24F, -8, 9, 6), turn(0.6F, -13, 18, 1), turn(0.95F, -17.4F, 21, 6)
        }))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.scaleVec(1.35F, 1, 1.65F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.scaleVec(1.55F, 1.5F, 2), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.scaleVec(1.65F, 0.5F, 2.1F), AnimationChannel.Interpolations.CATMULLROM))),
        new Keyframe[][] {
            rest(0),
            pose(0.1F, 0, 0.9F, 4, 0, -2, 12, -6, 0, 5, 1, 5, 0),
            pose(0.24F, -0.2F, 2F, 8, 0, -3, 9, -7, 0, 11, 1, 7, 0),
            pose(0.46F, -0.4F, 4F, 16, 0, -4, 15, 0, 0, 13, 0, 9, 0),
            pose(0.7F, -0.5F, 7F, 30, 0, -4, 23, 8, 0, 13, 0, 6, 0),
            pose(0.95F, -0.5F, 7.5F, 36, 0, -4, 29, 9, 0, 13, 0, 0, 0)
        });

    // A sound off to one side. Look up, then check closer to the ground.
    public static final AnimationDefinition FIDGET = animate(AnimationDefinition.Builder.withLength(2.6F)
        .addAnimation("head", rotation(new Keyframe[] {
            turn(0, 0, 0, 0), turn(0.32F, 0, 28, -6), turn(0.86F, 0, 25, -3),
            turn(1.45F, 0, -23, 5), turn(1.98F, 0, -21, 3), turn(2.6F, 0, 0, 0)
        })),
        new Keyframe[][] {
            rest(0),
            pose(0.32F, -0.2F, -0.4F, -3, 5, -2, -16, -3, 0, 2, 0, -3, 0),
            pose(0.68F, -0.6F, -0.8F, -4, 16, -3, -19, -6, -2, 4, 1, 1, 0),
            pose(0.92F, -0.6F, -0.7F, -3, 17, -3, -16, -5, -2, 4, 1, 2, 0),
            pose(1.42F, 0.2F, 0, 3, -5, 1, 1, -2, 0, 0, 0, 6, 0),
            pose(1.82F, 0.65F, 0.5F, 7, -14, 4, 9, 1, 2, -3, -0.5F, 3, 0),
            pose(2.06F, 0.6F, 0.4F, 6, -13, 4, 7, 1, 1, -3, 0, 0, 0),
            rest(2.6F)
        });
}
