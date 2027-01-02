package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GevurahBlazeAnimations {
    private GevurahBlazeAnimations() {}

    private static Keyframe rotateAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shiftAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe sizeAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.6F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.9F, 0.4F, 1.4F, 0.0F),
                    shiftAt(1.8F, 0.0F, 0.3F, 0.0F),
                    shiftAt(2.7F, -0.4F, -0.8F, 0.0F),
                    shiftAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, 0.0F, 5.0F, 4.0F),
                    rotateAt(1.8F, 0.0F, 0.0F, 1.0F),
                    rotateAt(2.7F, 0.0F, -5.0F, -4.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, 0.0F, 0.0F, -6.0F),
                    rotateAt(1.8F, 0.0F, 0.0F, 1.0F),
                    rotateAt(2.7F, 0.0F, 0.0F, 5.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, -5.0F, 0.0F, 0.0F),
                    rotateAt(1.8F, -1.0F, 0.0F, 0.0F),
                    rotateAt(2.7F, 6.0F, 0.0F, 0.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, 0.0F, 0.0F, 4.0F),
                    rotateAt(1.8F, 0.0F, 0.0F, 0.0F),
                    rotateAt(2.7F, 0.0F, 0.0F, -5.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, 0.0F, 0.0F, -10.0F),
                    rotateAt(1.8F, 0.0F, 0.0F, -3.0F),
                    rotateAt(2.7F, 0.0F, 0.0F, 6.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.9F, 0.0F, 0.0F, 6.0F),
                    rotateAt(1.8F, 0.0F, 0.0F, -4.0F),
                    rotateAt(2.7F, 0.0F, 0.0F, -7.0F),
                    rotateAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSpark", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.9F, 1.0F, -1.0F, -3.0F),
                    shiftAt(1.8F, 1.0F, 1.0F, -5.0F),
                    shiftAt(2.7F, -1.0F, 2.0F, -2.0F),
                    shiftAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSpark", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.9F, 1.0F, 2.0F, -2.0F),
                    shiftAt(1.8F, -1.0F, 1.0F, -5.0F),
                    shiftAt(2.7F, -1.0F, -1.0F, -3.0F),
                    shiftAt(3.6F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.4F, 0.4F, 1.4F, 0.0F),
                    shiftAt(0.8F, 0.0F, 0.3F, 0.0F),
                    shiftAt(1.2F, -0.4F, -0.8F, 0.0F),
                    shiftAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 19.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 19.0F, 5.0F, 4.0F),
                    rotateAt(0.8F, 19.0F, 0.0F, 1.0F),
                    rotateAt(1.2F, 19.0F, -5.0F, -4.0F),
                    rotateAt(1.6F, 19.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, -15.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, -15.0F, 0.0F, -6.0F),
                    rotateAt(0.8F, -15.0F, 0.0F, 1.0F),
                    rotateAt(1.2F, -15.0F, 0.0F, 5.0F),
                    rotateAt(1.6F, -15.0F, 0.0F, 0.0F)))
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 17.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 12.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 16.0F, 0.0F, 0.0F),
                    rotateAt(1.2F, 23.0F, 0.0F, 0.0F),
                    rotateAt(1.6F, 17.0F, 0.0F, 0.0F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 0.0F, 0.0F, 4.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.2F, 0.0F, 0.0F, -5.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 0.0F, 0.0F, -10.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, -3.0F),
                    rotateAt(1.2F, 0.0F, 0.0F, 6.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 0.0F, 0.0F, 6.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, -4.0F),
                    rotateAt(1.2F, 0.0F, 0.0F, -7.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSpark", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.4F, 1.0F, -1.0F, -3.0F),
                    shiftAt(0.8F, 1.0F, 1.0F, -5.0F),
                    shiftAt(1.2F, -1.0F, 2.0F, -2.0F),
                    shiftAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSpark", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.4F, 1.0F, 2.0F, -2.0F),
                    shiftAt(0.8F, -1.0F, 1.0F, -5.0F),
                    shiftAt(1.2F, -1.0F, -1.0F, -3.0F),
                    shiftAt(1.6F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition STROKE = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.38F, 0.0F, 0.7F, 0.0F),
                    shiftAt(0.78F, 0.0F, 2.0F, 1.0F),
                    shiftAt(0.95F, 0.0F, 2.4F, 1.0F),
                    shiftAt(1.0F, 0.0F, 2.5F, 0.8F),
                    shiftAt(1.075F, 0.0F, 1.0F, -2.0F),
                    shiftAt(1.15F, 0.0F, 0.0F, -3.0F),
                    shiftAt(1.32F, 0.0F, -0.5F, -2.0F),
                    shiftAt(1.77F, 0.0F, 0.4F, -0.4F),
                    shiftAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, 0.0F, 0.0F, -10.0F),
                    rotateAt(0.78F, 0.0F, 0.0F, -21.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, -24.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, -24.0F),
                    rotateAt(1.075F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.15F, 0.0F, 0.0F, 23.0F),
                    rotateAt(1.32F, 0.0F, 0.0F, 26.0F),
                    rotateAt(1.77F, 0.0F, 0.0F, 9.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, 0.0F, 0.0F, 8.0F),
                    rotateAt(0.78F, 0.0F, 0.0F, 16.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, 18.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, 18.0F),
                    rotateAt(1.075F, 0.0F, 0.0F, 3.0F),
                    rotateAt(1.15F, 0.0F, 0.0F, -15.0F),
                    rotateAt(1.32F, 0.0F, 0.0F, -19.0F),
                    rotateAt(1.77F, 0.0F, 0.0F, -6.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.38F, 0.0F, 0.0F, -4.0F),
                    shiftAt(0.78F, 0.0F, 0.0F, -5.0F),
                    shiftAt(0.95F, 0.0F, 0.0F, -5.0F),
                    shiftAt(1.0F, 0.0F, 0.0F, -5.0F),
                    shiftAt(1.075F, 0.0F, 0.0F, -5.0F),
                    shiftAt(1.15F, 0.0F, 0.0F, -5.0F),
                    shiftAt(1.32F, 0.0F, 0.0F, -4.0F),
                    shiftAt(1.77F, 0.0F, 0.0F, -3.0F),
                    shiftAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, -18.0F, 0.0F, 0.0F),
                    rotateAt(0.78F, -20.0F, 0.0F, 0.0F),
                    rotateAt(0.95F, -21.0F, 0.0F, 0.0F),
                    rotateAt(1.0F, -22.0F, 0.0F, 0.0F),
                    rotateAt(1.075F, -50.0F, 0.0F, 0.0F),
                    rotateAt(1.15F, -43.0F, 0.0F, 0.0F),
                    rotateAt(1.32F, -28.0F, 0.0F, 0.0F),
                    rotateAt(1.77F, -14.0F, 0.0F, 0.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, 0.0F, 0.0F, -45.0F),
                    rotateAt(0.78F, 0.0F, 0.0F, -100.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, -109.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, -110.0F),
                    rotateAt(1.075F, 0.0F, 0.0F, -25.0F),
                    rotateAt(1.15F, 0.0F, 0.0F, 53.0F),
                    rotateAt(1.32F, 0.0F, 0.0F, 57.0F),
                    rotateAt(1.77F, 0.0F, 0.0F, 19.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, 0.0F, 0.0F, -18.0F),
                    rotateAt(0.78F, 0.0F, 0.0F, -38.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, -42.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, -43.0F),
                    rotateAt(1.075F, 0.0F, 0.0F, -37.0F),
                    rotateAt(1.15F, 0.0F, 0.0F, -29.0F),
                    rotateAt(1.32F, 0.0F, 0.0F, -20.0F),
                    rotateAt(1.77F, 0.0F, 0.0F, -4.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.38F, 0.0F, 0.0F, 18.0F),
                    rotateAt(0.78F, 0.0F, 0.0F, 38.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, 42.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, 43.0F),
                    rotateAt(1.075F, 0.0F, 0.0F, 37.0F),
                    rotateAt(1.15F, 0.0F, 0.0F, 29.0F),
                    rotateAt(1.32F, 0.0F, 0.0F, 20.0F),
                    rotateAt(1.77F, 0.0F, 0.0F, 4.0F),
                    rotateAt(2.2F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.32F, 0.0F, 1.0F, 0.0F),
                    shiftAt(0.62F, 0.0F, 0.4F, 0.0F),
                    shiftAt(1.1F, 0.0F, -4.0F, 0.0F),
                    shiftAt(1.5F, 0.0F, -9.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.32F, -12.0F, 5.0F, 14.0F),
                    rotateAt(0.62F, 11.0F, 10.0F, 8.0F),
                    rotateAt(1.1F, 30.0F, 20.0F, -10.0F),
                    rotateAt(1.5F, 57.0F, 22.0F, -20.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.32F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.62F, 0.85F, 1.0F, 0.85F),
                    sizeAt(1.1F, 0.4F, 0.55F, 0.4F),
                    sizeAt(1.5F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.32F, 1.0F, 1.05F, 1.0F),
                    sizeAt(0.62F, 0.5F, 0.55F, 0.5F),
                    sizeAt(1.1F, 0.1F, 0.04F, 0.1F),
                    sizeAt(1.5F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("leftFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.32F, 0.0F, 0.0F, -30.0F),
                    rotateAt(0.62F, 0.0F, 0.0F, -8.0F),
                    rotateAt(1.1F, 0.0F, 0.0F, 21.0F),
                    rotateAt(1.5F, 0.0F, 0.0F, 26.0F)))
            .addAnimation("rightFan", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.32F, 0.0F, 0.0F, 30.0F),
                    rotateAt(0.62F, 0.0F, 0.0F, 8.0F),
                    rotateAt(1.1F, 0.0F, 0.0F, -21.0F),
                    rotateAt(1.5F, 0.0F, 0.0F, -26.0F)))
            .build();
}
