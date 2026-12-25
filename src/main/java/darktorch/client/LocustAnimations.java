package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class LocustAnimations {
    private static Keyframe r(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe p(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe s(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition FLY = AnimationDefinition.Builder.withLength(0.28F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0F, 0F, 0F, 0F),
            p(0.065F, 0F, 0.38F, 0F),
            p(0.14F, 0F, 0.85F, 0F),
            p(0.215F, 0F, 0.44F, 0F),
            p(0.28F, 0F, 0F, 0F)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, -9F, 0F, 0F),
            r(0.065F, -5F, 0F, 0F),
            r(0.14F, -2F, 0F, 0F),
            r(0.215F, -6F, 0F, 0F),
            r(0.28F, -9F, 0F, 0F)))
        .addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, -6F, 0F, 0F),
            r(0.065F, -11F, 0F, 0F),
            r(0.14F, -7F, 0F, 0F),
            r(0.215F, 2F, 0F, 0F),
            r(0.28F, -6F, 0F, 0F)))
        .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.SCALE,
            s(0F, 0.85F, 1F, 1F),
            s(0.28F, 0.85F, 1F, 1F)))
        .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 3F, -6F, 67F),
            r(0.065F, 3F, -6F, 12F),
            r(0.14F, 3F, -6F, -27F),
            r(0.215F, 3F, -6F, 18F),
            r(0.28F, 3F, -6F, 67F)))
        .addAnimation("rightHip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, -42F, 0F, 0F),
            r(0.065F, -47F, 0F, 0F),
            r(0.14F, -51F, 0F, 0F),
            r(0.215F, -45F, 0F, 0F),
            r(0.28F, -42F, 0F, 0F)))
        .addAnimation("rightShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 119F, 0F, 0F),
            r(0.065F, 126F, 0F, 0F),
            r(0.14F, 120F, 0F, 0F),
            r(0.215F, 114F, 0F, 0F),
            r(0.28F, 119F, 0F, 0F)))
        .addAnimation("rightFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 54F, 0F, 0F),
            r(0.065F, 60F, 0F, 0F),
            r(0.14F, 50F, 0F, 0F),
            r(0.215F, 48F, 0F, 0F),
            r(0.28F, 54F, 0F, 0F)))
        .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.SCALE,
            s(0F, 0.85F, 1F, 1F),
            s(0.28F, 0.85F, 1F, 1F)))
        .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 3F, 6F, -67F),
            r(0.065F, 3F, 6F, -12F),
            r(0.14F, 3F, 6F, 27F),
            r(0.215F, 3F, 6F, -18F),
            r(0.28F, 3F, 6F, -67F)))
        .addAnimation("leftHip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, -42F, 0F, 0F),
            r(0.065F, -47F, 0F, 0F),
            r(0.14F, -51F, 0F, 0F),
            r(0.215F, -45F, 0F, 0F),
            r(0.28F, -42F, 0F, 0F)))
        .addAnimation("leftShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 119F, 0F, 0F),
            r(0.065F, 126F, 0F, 0F),
            r(0.14F, 120F, 0F, 0F),
            r(0.215F, 114F, 0F, 0F),
            r(0.28F, 119F, 0F, 0F)))
        .addAnimation("leftFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 54F, 0F, 0F),
            r(0.065F, 60F, 0F, 0F),
            r(0.14F, 50F, 0F, 0F),
            r(0.215F, 48F, 0F, 0F),
            r(0.28F, 54F, 0F, 0F)))
        .build();

    public static final AnimationDefinition EAT = AnimationDefinition.Builder.withLength(0.72F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 7F, 0F, 0F),
            r(0.12F, 13F, 0F, 0F),
            r(0.21F, 9F, 0F, 0F),
            r(0.32F, 14F, 0F, 0F),
            r(0.43F, 11F, 0F, 0F),
            r(0.6F, 3F, 0F, 0F),
            r(0.72F, 7F, 0F, 0F)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0F, 0F, 0F, 0F),
            p(0.12F, 0F, -0.25F, 0F),
            p(0.21F, 0F, -0.1F, 0F),
            p(0.32F, 0F, -0.25F, 0F),
            p(0.43F, 0F, -0.2F, 0F),
            p(0.6F, 0F, 0.1F, 0F),
            p(0.72F, 0F, 0F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 9F, 0F, 0F),
            r(0.12F, 26F, 0F, 0F),
            r(0.21F, 6F, 0F, 0F),
            r(0.32F, 23F, 0F, 0F),
            r(0.43F, 8F, 0F, 0F),
            r(0.6F, -12F, 0F, 0F),
            r(0.72F, 9F, 0F, 0F)))
        .addAnimation("abdomen", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 3F, 0F, 0F),
            r(0.12F, 0F, 0F, 0F),
            r(0.21F, 6F, 0F, 0F),
            r(0.32F, 1F, 0F, 0F),
            r(0.43F, 7F, 0F, 0F),
            r(0.6F, 12F, 0F, 0F),
            r(0.72F, 3F, 0F, 0F)))
        .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 14F, -5F, 48F),
            r(0.12F, 14F, -5F, 52F),
            r(0.21F, 14F, -5F, 49F),
            r(0.32F, 14F, -5F, 55F),
            r(0.43F, 14F, -5F, 50F),
            r(0.6F, 14F, -5F, 32F),
            r(0.72F, 14F, -5F, 48F)))
        .addAnimation("rightHorn", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, 16F, 0F, 0F),
            r(0.21F, 4F, 0F, 0F),
            r(0.32F, 20F, 0F, 0F),
            r(0.43F, 0F, 0F, 0F),
            r(0.6F, -13F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .addAnimation("rightFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, -8F, 0F, 0F),
            r(0.21F, 0F, 0F, 0F),
            r(0.32F, -10F, 0F, 0F),
            r(0.43F, -3F, 0F, 0F),
            r(0.6F, 12F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .addAnimation("rightShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, -6F, 0F, 0F),
            r(0.21F, -3F, 0F, 0F),
            r(0.32F, -7F, 0F, 0F),
            r(0.43F, -5F, 0F, 0F),
            r(0.6F, 3F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 14F, 5F, -48F),
            r(0.12F, 14F, 5F, -52F),
            r(0.21F, 14F, 5F, -49F),
            r(0.32F, 14F, 5F, -55F),
            r(0.43F, 14F, 5F, -50F),
            r(0.6F, 14F, 5F, -32F),
            r(0.72F, 14F, 5F, -48F)))
        .addAnimation("leftHorn", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, 16F, 0F, 0F),
            r(0.21F, 4F, 0F, 0F),
            r(0.32F, 20F, 0F, 0F),
            r(0.43F, 0F, 0F, 0F),
            r(0.6F, -13F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .addAnimation("leftFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, 8F, 0F, 0F),
            r(0.21F, 0F, 0F, 0F),
            r(0.32F, 10F, 0F, 0F),
            r(0.43F, 3F, 0F, 0F),
            r(0.6F, -12F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .addAnimation("leftShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0F, 0F, 0F, 0F),
            r(0.12F, -6F, 0F, 0F),
            r(0.21F, -3F, 0F, 0F),
            r(0.32F, -7F, 0F, 0F),
            r(0.43F, -5F, 0F, 0F),
            r(0.6F, 3F, 0F, 0F),
            r(0.72F, 0F, 0F, 0F)))
        .build();
}
