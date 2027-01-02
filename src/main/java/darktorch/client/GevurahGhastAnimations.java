package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GevurahGhastAnimations {
    private GevurahGhastAnimations() {}

    private static Keyframe rotateAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shiftAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe sizeAt(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(5.6F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(1.4F, 0.8F, 1.6F, 0.0F),
                    shiftAt(2.8F, 0.0F, 0.3F, 0.0F),
                    shiftAt(4.2F, -0.8F, -1.3F, 0.0F),
                    shiftAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, -4.0F, 6.0F, 6.0F),
                    rotateAt(2.8F, 1.0F, 2.0F, 2.0F),
                    rotateAt(4.2F, 5.0F, -5.0F, -6.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("vent", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(1.4F, 1.0F, 1.14F, 1.0F),
                    sizeAt(2.8F, 1.0F, 1.0F, 1.0F),
                    sizeAt(4.2F, 1.0F, 0.86F, 1.0F),
                    sizeAt(5.6F, 1.0F, 1.0F, 1.0F)))
            .addAnimation("leftTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 14.0F, 0.0F, 0.0F),
                    rotateAt(2.8F, -2.0F, 0.0F, 0.0F),
                    rotateAt(4.2F, -11.0F, 0.0F, 0.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, -11.0F, 0.0F, 0.0F),
                    rotateAt(2.8F, 3.0F, 0.0F, 0.0F),
                    rotateAt(4.2F, 14.0F, 0.0F, 0.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, -17.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, 1.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, 19.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, 17.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, -1.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, -19.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("weight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, -11.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, -3.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, 12.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, -12.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, -4.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, 8.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, 4.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, -6.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, -12.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftCurl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, 16.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, 5.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, -12.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightCurl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.4F, 0.0F, 0.0F, 12.0F),
                    rotateAt(2.8F, 0.0F, 0.0F, -7.0F),
                    rotateAt(4.2F, 0.0F, 0.0F, -17.0F),
                    rotateAt(5.6F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.8F, 0.8F, 1.6F, 0.0F),
                    shiftAt(1.6F, 0.0F, 0.3F, 0.0F),
                    shiftAt(2.4F, -0.8F, -1.3F, 0.0F),
                    shiftAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 13.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 9.0F, 6.0F, 6.0F),
                    rotateAt(1.6F, 14.0F, 2.0F, 2.0F),
                    rotateAt(2.4F, 18.0F, -5.0F, -6.0F),
                    rotateAt(3.2F, 13.0F, 0.0F, 0.0F)))
            .addAnimation("vent", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.8F, 1.0F, 1.14F, 1.0F),
                    sizeAt(1.6F, 1.0F, 1.0F, 1.0F),
                    sizeAt(2.4F, 1.0F, 0.86F, 1.0F),
                    sizeAt(3.2F, 1.0F, 1.0F, 1.0F)))
            .addAnimation("leftTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 18.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 32.0F, 0.0F, 0.0F),
                    rotateAt(1.6F, 16.0F, 0.0F, 0.0F),
                    rotateAt(2.4F, 7.0F, 0.0F, 0.0F),
                    rotateAt(3.2F, 18.0F, 0.0F, 0.0F)))
            .addAnimation("rightTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 18.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 7.0F, 0.0F, 0.0F),
                    rotateAt(1.6F, 21.0F, 0.0F, 0.0F),
                    rotateAt(2.4F, 32.0F, 0.0F, 0.0F),
                    rotateAt(3.2F, 18.0F, 0.0F, 0.0F)))
            .addAnimation("leftTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, -17.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, 1.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, 19.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, 17.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, -1.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, -19.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("weight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, -11.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, -3.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, 12.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, -12.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, -4.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, 8.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, 4.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, -6.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, -12.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftCurl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, 16.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, 5.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, -12.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightCurl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.8F, 0.0F, 0.0F, 12.0F),
                    rotateAt(1.6F, 0.0F, 0.0F, -7.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, -17.0F),
                    rotateAt(3.2F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition SHOOT = AnimationDefinition.Builder.withLength(2.1F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.36F, 0.0F, -0.6F, 0.4F),
                    shiftAt(0.76F, 0.0F, 1.0F, 1.0F),
                    shiftAt(0.95F, 0.0F, 1.3F, 0.0F),
                    shiftAt(1.0F, 0.0F, 1.2F, -1.0F),
                    shiftAt(1.12F, 0.0F, 2.0F, 3.0F),
                    shiftAt(1.39F, 0.0F, 1.0F, 2.0F),
                    shiftAt(1.7F, 0.0F, -0.4F, 0.4F),
                    shiftAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.36F, -7.0F, 0.0F, 0.0F),
                    rotateAt(0.76F, -13.0F, 0.0F, 0.0F),
                    rotateAt(0.95F, -6.0F, 0.0F, 0.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(1.12F, -19.0F, 0.0F, 0.0F),
                    rotateAt(1.39F, -9.0F, 0.0F, 0.0F),
                    rotateAt(1.7F, 4.0F, 0.0F, 0.0F),
                    rotateAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("mouth", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.36F, 0.76F, 0.68F, 1.0F),
                    sizeAt(0.76F, 1.08F, 1.75F, 1.5F),
                    sizeAt(0.95F, 1.2F, 2.1F, 1.8F),
                    sizeAt(1.0F, 1.2F, 2.1F, 2.0F),
                    sizeAt(1.12F, 1.0F, 1.5F, 1.2F),
                    sizeAt(1.39F, 0.82F, 0.65F, 1.0F),
                    sizeAt(1.7F, 1.0F, 1.1F, 1.0F),
                    sizeAt(2.1F, 1.0F, 1.0F, 1.0F)))
            .addAnimation("vent", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.36F, 1.0F, 0.7F, 1.0F),
                    sizeAt(0.76F, 1.0F, 1.3F, 1.0F),
                    sizeAt(0.95F, 1.0F, 1.45F, 1.0F),
                    sizeAt(1.0F, 1.0F, 1.46F, 1.0F),
                    sizeAt(1.12F, 1.0F, 0.62F, 1.0F),
                    sizeAt(1.39F, 1.0F, 0.9F, 1.0F),
                    sizeAt(1.7F, 1.0F, 1.1F, 1.0F),
                    sizeAt(2.1F, 1.0F, 1.0F, 1.0F)))
            .addAnimation("leftFlue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.36F, 0.0F, 0.0F, -7.0F),
                    rotateAt(0.76F, 0.0F, 0.0F, 24.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, 31.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, 32.0F),
                    rotateAt(1.12F, 0.0F, 0.0F, 12.0F),
                    rotateAt(1.39F, 0.0F, 0.0F, -6.0F),
                    rotateAt(1.7F, 0.0F, 0.0F, 3.0F),
                    rotateAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFlue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.36F, 0.0F, 0.0F, 7.0F),
                    rotateAt(0.76F, 0.0F, 0.0F, -24.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, -31.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, -32.0F),
                    rotateAt(1.12F, 0.0F, 0.0F, -12.0F),
                    rotateAt(1.39F, 0.0F, 0.0F, 6.0F),
                    rotateAt(1.7F, 0.0F, 0.0F, -3.0F),
                    rotateAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.36F, 0.0F, 0.0F, 6.0F),
                    rotateAt(0.76F, 0.0F, 0.0F, -25.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, -36.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, -37.0F),
                    rotateAt(1.12F, 0.0F, 0.0F, -22.0F),
                    rotateAt(1.39F, 0.0F, 0.0F, 4.0F),
                    rotateAt(1.7F, 0.0F, 0.0F, -7.0F),
                    rotateAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.36F, 0.0F, 0.0F, -6.0F),
                    rotateAt(0.76F, 0.0F, 0.0F, 25.0F),
                    rotateAt(0.95F, 0.0F, 0.0F, 36.0F),
                    rotateAt(1.0F, 0.0F, 0.0F, 37.0F),
                    rotateAt(1.12F, 0.0F, 0.0F, 22.0F),
                    rotateAt(1.39F, 0.0F, 0.0F, -4.0F),
                    rotateAt(1.7F, 0.0F, 0.0F, 7.0F),
                    rotateAt(2.1F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shiftAt(0.0F, 0.0F, 0.0F, 0.0F),
                    shiftAt(0.4F, 0.0F, 1.8F, 0.0F),
                    shiftAt(0.92F, 0.0F, 1.0F, 0.0F),
                    shiftAt(1.45F, 0.0F, -2.0F, 0.0F),
                    shiftAt(1.9F, 0.0F, -6.0F, 0.0F),
                    shiftAt(2.4F, 0.0F, -14.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, -12.0F, 4.0F, 9.0F),
                    rotateAt(0.92F, -8.0F, 10.0F, -7.0F),
                    rotateAt(1.45F, 15.0F, 20.0F, -35.0F),
                    rotateAt(1.9F, 28.0F, 16.0F, -65.0F),
                    rotateAt(2.4F, 43.0F, 0.0F, -96.0F)))
            .addAnimation("vent", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.4F, 1.0F, 1.3F, 1.0F),
                    sizeAt(0.92F, 1.0F, 0.45F, 1.0F),
                    sizeAt(1.45F, 0.6F, 0.1F, 0.6F),
                    sizeAt(1.9F, 0.1F, 0.1F, 0.1F),
                    sizeAt(2.4F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("mouth", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.4F, 1.1F, 1.5F, 1.0F),
                    sizeAt(0.92F, 1.0F, 0.75F, 1.0F),
                    sizeAt(1.45F, 1.0F, 0.18F, 1.0F),
                    sizeAt(1.9F, 0.5F, 0.1F, 1.0F),
                    sizeAt(2.4F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    sizeAt(0.0F, 1.0F, 1.0F, 1.0F),
                    sizeAt(0.4F, 1.06F, 1.0F, 1.06F),
                    sizeAt(0.92F, 1.0F, 0.88F, 1.0F),
                    sizeAt(1.45F, 0.94F, 0.64F, 0.94F),
                    sizeAt(1.9F, 0.69F, 0.42F, 0.69F),
                    sizeAt(2.4F, 0.06F, 0.06F, 0.06F)))
            .addAnimation("leftCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 0.0F, 0.0F, -23.0F),
                    rotateAt(0.92F, 0.0F, 0.0F, 6.0F),
                    rotateAt(1.45F, 0.0F, 0.0F, 8.0F),
                    rotateAt(1.9F, 0.0F, 0.0F, 10.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, 13.0F)))
            .addAnimation("rightCord", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotateAt(0.0F, 0.0F, 0.0F, 0.0F),
                    rotateAt(0.4F, 0.0F, 0.0F, 23.0F),
                    rotateAt(0.92F, 0.0F, 0.0F, -6.0F),
                    rotateAt(1.45F, 0.0F, 0.0F, 17.0F),
                    rotateAt(1.9F, 0.0F, 0.0F, 33.0F),
                    rotateAt(2.4F, 0.0F, 0.0F, 54.0F)))
            .build();
}
