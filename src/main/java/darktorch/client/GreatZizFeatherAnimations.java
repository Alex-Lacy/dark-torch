package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GreatZizFeatherAnimations {
    private GreatZizFeatherAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("feather", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.degreeVec(4F, 7F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4F, KeyframeAnimations.degreeVec(-2F, -4F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("midshaft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35F, KeyframeAnimations.degreeVec(-3F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8F, KeyframeAnimations.degreeVec(3F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.9F, KeyframeAnimations.degreeVec(-2F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("tipshaft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7F, KeyframeAnimations.degreeVec(-4F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.3F, KeyframeAnimations.degreeVec(4F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(5.3F, KeyframeAnimations.degreeVec(-2F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition LOWER = AnimationDefinition.Builder.withLength(2.8F)
            .addAnimation("feather", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 38F, 8F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.posVec(0F, 30F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.posVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8F, KeyframeAnimations.posVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("feather", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 14F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(-16F, 8F, -22F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(6F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8F, KeyframeAnimations.degreeVec(3F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("midshaft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95F, KeyframeAnimations.degreeVec(-9F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85F, KeyframeAnimations.degreeVec(-14F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5F, KeyframeAnimations.degreeVec(-2F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("tipshaft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(-6F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1F, KeyframeAnimations.degreeVec(-16F, 0F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6F, KeyframeAnimations.degreeVec(-6F, 0F, -7F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition LIFT = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("feather", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.32F, KeyframeAnimations.degreeVec(15F, 26F, -38F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(12F, 18F, -34F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15F, KeyframeAnimations.degreeVec(-2F, -3F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("feather", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4F, KeyframeAnimations.posVec(3F, 16F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition BURN = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("left_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(2.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.54F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(2.2F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.56F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.94F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(2.02F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.36F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.72F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(2.02F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.38F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.76F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.84F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.18F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.54F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.84F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.2F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.58F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.66F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.36F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.66F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.02F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.4F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.48F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.82F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.18F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.48F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.84F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.22F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.64F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.3F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.66F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.04F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.12F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.46F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.82F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.12F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.48F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.86F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.94F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.64F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.94F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.3F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.68F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_8", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.76F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.46F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_8", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.76F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.12F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_9", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.58F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.92F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.58F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.94F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.32F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_10", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.74F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_10", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.76F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.14F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_11", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.22F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.92F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_11", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.22F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.58F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.96F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("left_12", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.04F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(35F, 0F, -65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.74F, KeyframeAnimations.degreeVec(80F, 0F, -125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_12", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.04F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.78F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(2.16F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.86F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(2.16F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.52F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.9F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.98F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.32F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.68F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.98F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.34F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.72F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.14F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.8F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.16F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.54F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.62F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.96F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.32F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.62F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.98F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.36F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.44F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.78F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.14F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.44F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.8F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.18F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.26F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.96F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.26F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.62F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(1.08F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.42F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.78F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(1.08F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.44F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.82F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.24F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.9F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.26F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.64F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_8", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.72F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.06F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.42F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_8", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.72F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.08F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.46F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_9", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.54F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.88F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.24F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.54F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.9F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.28F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_10", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.06F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_10", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.72F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_11", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.52F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.88F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_11", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.18F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.54F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.92F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("right_12", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.34F, KeyframeAnimations.degreeVec(35F, 0F, 65F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7F, KeyframeAnimations.degreeVec(80F, 0F, 125F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_12", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(0.85F, 0.83F, 1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.74F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();
}
