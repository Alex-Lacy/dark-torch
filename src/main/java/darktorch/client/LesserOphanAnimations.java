package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class LesserOphanAnimations {
    private LesserOphanAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe spin(float t, float angle) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(0, 0, angle), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe move(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationDefinition flames(AnimationDefinition.Builder builder, String name,
                                               int beats, float duration) {
        for (int i = 0; i < 8; i++) {
            float lean = (i % 2 == 0 ? 1 : -1) * (12 + i * 2);
            Keyframe[] keys = new Keyframe[beats * 2 + 1];
            for (int j = 0; j <= beats * 2; j++) {
                float angle = j % 2 == 0 ? 0 : (j % 4 == 1 ? lean : -lean);
                keys[j] = turn(duration * j / (beats * 2), angle, 0, -angle * 0.28F);
            }
            builder.addAnimation(name + "Outer" + i + "Fire",
                    new AnimationChannel(AnimationChannel.Targets.ROTATION, keys));
        }
        return builder.build();
    }

    public static final AnimationDefinition GAZE_IDLE = flames(
            AnimationDefinition.Builder.withLength(4).looping()
                .addAnimation("gaze", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1, 0, 0.48F, 0),
                        move(2, 0, 0, 0),
                        move(3, 0, -0.48F, 0),
                        move(4, 0, 0, 0)))
                .addAnimation("gazeOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -15, 0),
                        turn(1, 18, -29, 6),
                        turn(2, 0, 12, 0),
                        turn(3, -22, 0, -6),
                        turn(4, 0, -15, 0)))
                .addAnimation("gazeOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4, 360)))
                .addAnimation("gazeInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, 58, 0),
                        turn(1, -18, 44, 6),
                        turn(2, 0, 31, 0),
                        turn(3, 22, 73, -6),
                        turn(4, 0, 58, 0)))
                .addAnimation("gazeInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4, -360))),
            "gaze", 8, 4);

    public static final AnimationDefinition GAZE_ATTACK = flames(
            AnimationDefinition.Builder.withLength(2.2F)
                .addAnimation("gaze", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1.44F, 0, 0, -2),
                        move(1.54F, 0, 0, 3),
                        move(1.87F, 0, 0, 1),
                        move(2.2F, 0, 0, 0)))
                // Sight down the bore, then let the inner rim kick back through it.
                .addAnimation("gazeInner", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(0.7F, 0, 0, -1),
                        move(1.45F, 0, 0, -5),
                        move(1.57F, 0, 0, 3),
                        move(1.85F, 0, 0, 1),
                        move(2.2F, 0, 0, 0)))
                .addAnimation("gazeOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -15, 0),
                        turn(0.46F, -6, -8, 0),
                        turn(0.72F, 0, 0, 0),
                        turn(0.85F, 0, 0, 0),
                        turn(1.43F, 0, 0, 0),
                        turn(1.53F, 0, 0, 0),
                        turn(1.8F, 0, 0, 0),
                        turn(2.2F, 0, -15, 0)))
                .addAnimation("gazeOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.46F, 68),
                        spin(0.72F, 90),
                        spin(1.5F, 90),
                        spin(1.62F, 205),
                        spin(1.9F, 315),
                        spin(2.2F, 360)))
                .addAnimation("gazeInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, 58, 0),
                        turn(0.7F, 5, 28, 0),
                        turn(1.43F, 0, 3, 0),
                        turn(1.53F, 0, 0, 0),
                        turn(1.8F, 0, -4, 0),
                        turn(2.2F, 0, 58, 0)))
                .addAnimation("gazeInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.7F, 35),
                        spin(1.43F, 78),
                        spin(1.53F, 155),
                        spin(1.8F, 220),
                        spin(2.2F, 360))),
            "gaze", 4, 2.2F);

    public static final AnimationDefinition EMBER_IDLE = flames(
            AnimationDefinition.Builder.withLength(3.2F).looping()
                .addAnimation("ember", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(0.8F, 0, 0.48F, 0),
                        move(1.6F, 0, 0, 0),
                        move(2.4F, 0, -0.48F, 0),
                        move(3.2F, 0, 0, 0)))
                .addAnimation("emberOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 48, 0, 0),
                        turn(0.8F, 66, -14, 6),
                        turn(1.6F, 48, 27, 0),
                        turn(2.4F, 26, 15, -6),
                        turn(3.2F, 48, 0, 0)))
                .addAnimation("emberOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(3.2F, 360)))
                .addAnimation("emberInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -25, 25, 0),
                        turn(0.8F, -43, 11, 6),
                        turn(1.6F, -25, -2, 0),
                        turn(2.4F, -3, 40, -6),
                        turn(3.2F, -25, 25, 0)))
                .addAnimation("emberInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(3.2F, -360))),
            "ember", 6, 3.2F);

    public static final AnimationDefinition EMBER_ATTACK = flames(
            AnimationDefinition.Builder.withLength(1.6F)
                .addAnimation("ember", new AnimationChannel(AnimationChannel.Targets.SCALE,
                        size(0, 1, 1, 1),
                        size(0.32F, 0.68F, 0.68F, 0.68F),
                        size(0.46F, 1.32F, 1, 1.32F),
                        size(0.74F, 1, 1, 1),
                        size(1, 1.32F, 1, 1.32F),
                        size(1.6F, 1, 1, 1)))
                .addAnimation("emberOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 48, 0, 0),
                        turn(0.32F, 68, 0, 0),
                        turn(0.46F, 86, 0, 0),
                        turn(1, 98, 0, 0),
                        turn(1.24F, 70, 0, 0),
                        turn(1.6F, 48, 0, 0)))
                .addAnimation("emberOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.32F, 14),
                        spin(0.46F, 65),
                        spin(1, 300),
                        spin(1.24F, 345),
                        spin(1.6F, 360)))
                .addAnimation("emberInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -25, 25, 0),
                        turn(0.32F, -62, 15, 0),
                        turn(0.46F, -88, 0, 0),
                        turn(1, -80, 0, 0),
                        turn(1.24F, -45, 18, 0),
                        turn(1.6F, -25, 25, 0)))
                .addAnimation("emberInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.32F, -14),
                        spin(0.46F, -65),
                        spin(1, -300),
                        spin(1.24F, -345),
                        spin(1.6F, -360))),
            "ember", 4, 1.6F);

    public static final AnimationDefinition GRACE_IDLE = flames(
            AnimationDefinition.Builder.withLength(5.6F).looping()
                .addAnimation("grace", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1.4F, 0, 0.48F, 0),
                        move(2.8F, 0, 0, 0),
                        move(4.2F, 0, -0.48F, 0),
                        move(5.6F, 0, 0, 0)))
                .addAnimation("graceOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 68, 0, 0),
                        turn(1.4F, 86, -14, 6),
                        turn(2.8F, 68, 27, 0),
                        turn(4.2F, 46, 15, -6),
                        turn(5.6F, 68, 0, 0)))
                .addAnimation("graceOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(5.6F, 360)))
                .addAnimation("graceMiddle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 33, 0, 0),
                        turn(1.4F, 15, -14, 6),
                        turn(2.8F, 33, -27, 0),
                        turn(4.2F, 55, 15, -6),
                        turn(5.6F, 33, 0, 0)))
                .addAnimation("graceMiddleSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(5.6F, -360)))
                .addAnimation("graceInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -26, 0, 0),
                        turn(1.4F, -8, -14, 6),
                        turn(2.8F, -26, 27, 0),
                        turn(4.2F, -48, 15, -6),
                        turn(5.6F, -26, 0, 0)))
                .addAnimation("graceInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(5.6F, 720))),
            "grace", 12, 5.6F);

    public static final AnimationDefinition GRACE_ATTACK = flames(
            AnimationDefinition.Builder.withLength(3)
                .addAnimation("grace", new AnimationChannel(AnimationChannel.Targets.SCALE,
                        size(0, 1, 1, 1),
                        size(1.8F, 0.84F, 1.04F, 0.84F),
                        size(2.1F, 1.38F, 0.55F, 1.38F),
                        size(2.38F, 1, 0.85F, 1),
                        size(3, 1, 1, 1)))
                .addAnimation("graceOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 68, 0, 0),
                        turn(1, 40, 8, 0),
                        turn(1.8F, 5, 0, 0),
                        turn(2.08F, 90, 0, 0),
                        turn(2.36F, 96, 0, 0),
                        turn(3, 68, 0, 0)))
                .addAnimation("graceOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, 50),
                        spin(1.8F, 120),
                        spin(2.08F, 250),
                        spin(2.36F, 292),
                        spin(3, 360)))
                .addAnimation("graceMiddle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 33, 0, 0),
                        turn(1, 20, -12, 0),
                        turn(1.8F, -10, 0, 0),
                        turn(2.08F, 90, 0, 0),
                        turn(2.36F, 82, 0, 0),
                        turn(3, 33, 0, 0)))
                .addAnimation("graceMiddleSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, -50),
                        spin(1.8F, -120),
                        spin(2.08F, -250),
                        spin(2.36F, -292),
                        spin(3, -360)))
                .addAnimation("graceInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -26, 0, 0),
                        turn(1, 0, 20, 0),
                        turn(1.8F, -40, 0, 0),
                        turn(2.08F, 90, 0, 0),
                        turn(2.36F, 100, 0, 0),
                        turn(3, -26, 0, 0)))
                .addAnimation("graceInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, 50),
                        spin(1.8F, 120),
                        spin(2.08F, 250),
                        spin(2.36F, 292),
                        spin(3, 360))),
            "grace", 6, 3);

    public static final AnimationDefinition SUNFALL_IDLE = flames(
            AnimationDefinition.Builder.withLength(4.8F).looping()
                .addAnimation("sunfall", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1.2F, 0, 0.48F, 0),
                        move(2.4F, 0, 0, 0),
                        move(3.6F, 0, -0.48F, 0),
                        move(4.8F, 0, 0, 0)))
                .addAnimation("sunfallOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -8, 12, 0),
                        turn(1.2F, 10, -2, 6),
                        turn(2.4F, -8, 39, 0),
                        turn(3.6F, -30, 27, -6),
                        turn(4.8F, -8, 12, 0)))
                .addAnimation("sunfallOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4.8F, 360)))
                .addAnimation("sunfallMiddle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -50, 0),
                        turn(1.2F, -18, -64, 6),
                        turn(2.4F, 0, -77, 0),
                        turn(3.6F, 22, -35, -6),
                        turn(4.8F, 0, -50, 0)))
                .addAnimation("sunfallMiddleSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4.8F, -360)))
                .addAnimation("sunfallInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 40, 0, 0),
                        turn(1.2F, 58, -14, 6),
                        turn(2.4F, 40, 27, 0),
                        turn(3.6F, 18, 15, -6),
                        turn(4.8F, 40, 0, 0)))
                .addAnimation("sunfallInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4.8F, 720))),
            "sunfall", 10, 4.8F);

    public static final AnimationDefinition SUNFALL_ATTACK = flames(
            AnimationDefinition.Builder.withLength(3)
                .addAnimation("sunfall", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1.84F, 0, 3, 0),
                        move(2, 0, -5, 0),
                        move(2.3F, 0, -2, 0),
                        move(3, 0, 0, 0)))
                // Stack the rims along their shared axis, then drop the crown through the opening.
                .addAnimation("sunfallMiddleSpin", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1, 0, 0, 0),
                        move(1.2F, 0, 0, 0),
                        move(1.84F, 0, 0, 4),
                        move(2, 0, 0, -1),
                        move(2.2F, 0, 0, 0),
                        move(2.35F, 0, 0, 0),
                        move(3, 0, 0, 0)))
                .addAnimation("sunfallInnerSpin", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1, 0, 0, 0),
                        move(1.2F, 0, 0, 0),
                        move(1.84F, 0, 0, 8),
                        move(2, 0, 0, -3),
                        move(2.2F, 0, 0, 0),
                        move(2.35F, 0, 0, 0),
                        move(3, 0, 0, 0)))
                .addAnimation("sunfallOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, -8, 12, 0),
                        turn(1, 65, 0, 0),
                        turn(1.2F, 72, 0, 0),
                        turn(1.84F, 88, 0, 0),
                        turn(2, 100, 0, 0),
                        turn(2.2F, 94, 0, 0),
                        turn(2.35F, 87, 0, 0),
                        turn(3, -8, 12, 0)))
                .addAnimation("sunfallOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, 45),
                        spin(1.84F, 110),
                        spin(2, 204),
                        spin(2.35F, 275),
                        spin(3, 360)))
                .addAnimation("sunfallMiddle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -50, 0),
                        turn(1, 65, 0, 0),
                        turn(1.2F, 72, 0, 0),
                        turn(1.84F, 88, 0, 0),
                        turn(2, 100, 0, 0),
                        turn(2.2F, 94, 0, 0),
                        turn(2.35F, 87, 0, 0),
                        turn(3, 0, -50, 0)))
                .addAnimation("sunfallMiddleSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, -45),
                        spin(1.84F, -110),
                        spin(2, -204),
                        spin(2.35F, -275),
                        spin(3, -360)))
                .addAnimation("sunfallInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 40, 0, 0),
                        turn(1, 65, 0, 0),
                        turn(1.2F, 72, 0, 0),
                        turn(1.84F, 88, 0, 0),
                        turn(2, 100, 0, 0),
                        turn(2.2F, 94, 0, 0),
                        turn(2.35F, 87, 0, 0),
                        turn(3, 40, 0, 0)))
                .addAnimation("sunfallInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(1, 45),
                        spin(1.84F, 110),
                        spin(2, 204),
                        spin(2.35F, 275),
                        spin(3, 360))),
            "sunfall", 6, 3);

    public static final AnimationDefinition PULL_IDLE = flames(
            AnimationDefinition.Builder.withLength(4).looping()
                .addAnimation("pull", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0, 0, 0, 0),
                        move(1, 0, 0.48F, 0),
                        move(2, 0, 0, 0),
                        move(3, 0, -0.48F, 0),
                        move(4, 0, 0, 0)))
                .addAnimation("pullOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -48, 0),
                        turn(1, 18, -62, 6),
                        turn(2, 0, -21, 0),
                        turn(3, -22, -33, -6),
                        turn(4, 0, -48, 0)))
                .addAnimation("pullOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4, 360)))
                .addAnimation("pullInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 35, 35, 0),
                        turn(1, 17, 21, 6),
                        turn(2, 35, 8, 0),
                        turn(3, 57, 50, -6),
                        turn(4, 35, 35, 0)))
                .addAnimation("pullInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(4, -360))),
            "pull", 8, 4);

    public static final AnimationDefinition PULL_ATTACK = flames(
            AnimationDefinition.Builder.withLength(5)
                .addAnimation("pull", new AnimationChannel(AnimationChannel.Targets.SCALE,
                        size(0, 1, 1, 1),
                        size(0.42F, 1.04F, 1.04F, 1),
                        size(0.58F, 0.66F, 0.66F, 1),
                        size(1.4F, 1, 1, 1),
                        size(1.65F, 0.72F, 0.72F, 1),
                        size(2.4F, 1, 1, 1),
                        size(2.65F, 0.72F, 0.72F, 1),
                        size(3.4F, 1, 1, 1),
                        size(3.65F, 0.72F, 0.72F, 1),
                        size(4.3F, 1, 1, 1),
                        size(4.5F, 0.65F, 0.65F, 1),
                        size(5, 1, 1, 1)))
                .addAnimation("pullOuter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 0, -48, 0),
                        turn(0.42F, 0, 0, 0),
                        turn(0.58F, 8, 0, 0),
                        turn(1.5F, 0, 18, 0),
                        turn(2.5F, -18, 0, 0),
                        turn(3.5F, 0, -18, 0),
                        turn(4.5F, 12, 0, 0),
                        turn(4.7F, 5, -20, 0),
                        turn(5, 0, -48, 0)))
                .addAnimation("pullOuterSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.42F, 16),
                        spin(0.58F, 55),
                        spin(1.5F, 415),
                        spin(2.5F, 815),
                        spin(3.5F, 1215),
                        spin(4.5F, 1615),
                        spin(4.7F, 1720),
                        spin(5, 1800)))
                .addAnimation("pullInner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        turn(0, 35, 35, 0),
                        turn(0.42F, 0, 0, 0),
                        turn(0.58F, -12, 0, 0),
                        turn(1.5F, 0, -34, 0),
                        turn(2.5F, 36, 0, 0),
                        turn(3.5F, 0, 34, 0),
                        turn(4.5F, -24, 0, 0),
                        turn(4.7F, 10, 20, 0),
                        turn(5, 35, 35, 0)))
                .addAnimation("pullInnerSpin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        spin(0, 0),
                        spin(0.42F, -16),
                        spin(0.58F, -55),
                        spin(1.5F, -415),
                        spin(2.5F, -815),
                        spin(3.5F, -1215),
                        spin(4.5F, -1615),
                        spin(4.7F, -1720),
                        spin(5, -1800))),
            "pull", 10, 5);
}
