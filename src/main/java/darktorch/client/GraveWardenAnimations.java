package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GraveWardenAnimations {
    private GraveWardenAnimations() {}

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe move(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe stretch(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.8F, 4F, -4F, -3F),
                    rotate(1.6F, 6F, 20F, 0F),
                    rotate(2.4F, -2F, 26F, 2F),
                    rotate(3.2F, 0F, 5F, 1F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 5F, 0F, 0F),
                    rotate(2F, 3F, 0F, 0F),
                    rotate(3F, -2F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, -3F, 0F, 0F),
                    rotate(2F, 2F, 0F, 0F),
                    rotate(3F, 4F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 2F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F),
                    rotate(3F, -1F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 0F, 0F, -3F),
                    rotate(2F, 0F, 0F, 0F),
                    rotate(3F, 0F, 0F, 2F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("soul", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F),
                    stretch(0.5F, 1F, 0.86F, 1F),
                    stretch(1F, 1F, 1.06F, 1F),
                    stretch(1.5F, 1F, 0.95F, 1F),
                    stretch(2F, 1F, 1.08F, 1F),
                    stretch(2.5F, 1F, 0.91F, 1F),
                    stretch(3F, 1F, 1.03F, 1F),
                    stretch(3.5F, 1F, 0.89F, 1F),
                    stretch(4F, 1F, 1F, 1F)))
            .addAnimation("mane", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6667F, 6F, 0F, 0F),
                    rotate(1.3333F, -3F, 0F, 0F),
                    rotate(2F, 4F, 0F, 0F),
                    rotate(2.6667F, -4F, 0F, 0F),
                    rotate(3.3333F, 5F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 4F, 0F, 6F),
                    rotate(2F, -2F, 0F, -3F),
                    rotate(3F, 2F, 0F, -6F),
                    rotate(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition RIDE = AnimationDefinition.Builder.withLength(0.6F).looping()
            .addAnimation("mount", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 2F, 0F),
                    move(0.1F, 0F, 1.1F, 0F),
                    move(0.2F, 0F, 1F, 0F),
                    move(0.3F, 0F, -0.25F, 0F),
                    move(0.4F, 0F, -1.6F, 0F),
                    move(0.5F, 0F, 1F, 0F),
                    move(0.6F, 0F, 2F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 6F, 0F, 0F),
                    rotate(0.1F, 11F, 0F, 0F),
                    rotate(0.2F, 8F, 0F, 0F),
                    rotate(0.3F, 1F, 0F, 0F),
                    rotate(0.4F, -3F, 0F, 0F),
                    rotate(0.5F, 0F, 0F, 0F),
                    rotate(0.6F, 6F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -16F, 0F, 0F),
                    rotate(0.1F, -21F, 0F, 0F),
                    rotate(0.2F, -18F, 0F, 0F),
                    rotate(0.3F, -12F, 0F, 0F),
                    rotate(0.4F, -10F, 0F, 0F),
                    rotate(0.5F, -13F, 0F, 0F),
                    rotate(0.6F, -16F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -14F, 0F, 0F),
                    rotate(0.1F, -17F, 0F, 0F),
                    rotate(0.2F, -18F, 0F, 0F),
                    rotate(0.3F, -13F, 0F, 0F),
                    rotate(0.4F, -10F, 0F, 0F),
                    rotate(0.5F, -12F, 0F, 0F),
                    rotate(0.6F, -14F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 6F, 0F, 0F),
                    rotate(0.15F, 10F, 0F, 0F),
                    rotate(0.3F, 12F, 0F, 0F),
                    rotate(0.45F, 7F, 0F, 0F),
                    rotate(0.6F, 6F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -20F, 8F),
                    rotate(0.15F, 0F, -20F, 14F),
                    rotate(0.3F, 0F, -20F, 10F),
                    rotate(0.45F, 0F, -20F, 5F),
                    rotate(0.6F, 0F, -20F, 8F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 10F, 0F, 0F),
                    rotate(0.15F, 18F, 0F, 0F),
                    rotate(0.3F, 24F, 0F, 0F),
                    rotate(0.45F, 12F, 0F, 0F),
                    rotate(0.6F, 10F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 29F, 0F, 0F),
                    rotate(0.15F, 44F, 0F, 0F),
                    rotate(0.3F, 38F, 0F, 0F),
                    rotate(0.45F, 28F, 0F, 0F),
                    rotate(0.6F, 29F, 0F, 0F)))
            .addAnimation("mane", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 11F, 0F, 0F),
                    rotate(0.15F, 19F, 0F, 0F),
                    rotate(0.3F, 8F, 0F, 0F),
                    rotate(0.45F, 16F, 0F, 0F),
                    rotate(0.6F, 11F, 0F, 0F)))
            .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 50F, 0F, 0F),
                    rotate(0.1F, 35F, 0F, 0F),
                    rotate(0.2F, 10F, 0F, 0F),
                    rotate(0.3F, -19F, 0F, 0F),
                    rotate(0.4F, -32F, 0F, 0F),
                    rotate(0.5F, 18F, 0F, 0F),
                    rotate(0.6F, 50F, 0F, 0F)))
            .addAnimation("leftHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 16F, 0F, 0F),
                    rotate(0.1F, -8F, 0F, 0F),
                    rotate(0.2F, -19F, 0F, 0F),
                    rotate(0.3F, -12F, 0F, 0F),
                    rotate(0.4F, 24F, 0F, 0F),
                    rotate(0.5F, 40F, 0F, 0F),
                    rotate(0.6F, 16F, 0F, 0F)))
            .addAnimation("leftHindHoof", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -29F, 0F, 0F),
                    rotate(0.1F, -20F, 0F, 0F),
                    rotate(0.2F, 4F, 0F, 0F),
                    rotate(0.3F, 22F, 0F, 0F),
                    rotate(0.4F, 25F, 0F, 0F),
                    rotate(0.5F, -20F, 0F, 0F),
                    rotate(0.6F, -29F, 0F, 0F)))
            .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -62F, 0F, 0F),
                    rotate(0.1F, -46F, 0F, 0F),
                    rotate(0.2F, -20F, 0F, 0F),
                    rotate(0.3F, 8F, 0F, 0F),
                    rotate(0.4F, 27F, 0F, 0F),
                    rotate(0.5F, -18F, 0F, 0F),
                    rotate(0.6F, -62F, 0F, 0F)))
            .addAnimation("leftForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 7F, 0F, 0F),
                    rotate(0.1F, 15F, 0F, 0F),
                    rotate(0.2F, 6F, 0F, 0F),
                    rotate(0.3F, -6F, 0F, 0F),
                    rotate(0.4F, 14F, 0F, 0F),
                    rotate(0.5F, 72F, 0F, 0F),
                    rotate(0.6F, 7F, 0F, 0F)))
            .addAnimation("leftForeHoof", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 20F, 0F, 0F),
                    rotate(0.1F, 15F, 0F, 0F),
                    rotate(0.2F, 4F, 0F, 0F),
                    rotate(0.3F, -3F, 0F, 0F),
                    rotate(0.4F, -15F, 0F, 0F),
                    rotate(0.5F, 5F, 0F, 0F),
                    rotate(0.6F, 20F, 0F, 0F)))
            .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 35F, 0F, 0F),
                    rotate(0.1F, 10F, 0F, 0F),
                    rotate(0.2F, -19F, 0F, 0F),
                    rotate(0.3F, -32F, 0F, 0F),
                    rotate(0.4F, 18F, 0F, 0F),
                    rotate(0.5F, 50F, 0F, 0F),
                    rotate(0.6F, 35F, 0F, 0F)))
            .addAnimation("rightHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -8F, 0F, 0F),
                    rotate(0.1F, -19F, 0F, 0F),
                    rotate(0.2F, -12F, 0F, 0F),
                    rotate(0.3F, 24F, 0F, 0F),
                    rotate(0.4F, 40F, 0F, 0F),
                    rotate(0.5F, 16F, 0F, 0F),
                    rotate(0.6F, -8F, 0F, 0F)))
            .addAnimation("rightHindHoof", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -20F, 0F, 0F),
                    rotate(0.1F, 4F, 0F, 0F),
                    rotate(0.2F, 22F, 0F, 0F),
                    rotate(0.3F, 25F, 0F, 0F),
                    rotate(0.4F, -20F, 0F, 0F),
                    rotate(0.5F, -29F, 0F, 0F),
                    rotate(0.6F, -20F, 0F, 0F)))
            .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -46F, 0F, 0F),
                    rotate(0.1F, -20F, 0F, 0F),
                    rotate(0.2F, 8F, 0F, 0F),
                    rotate(0.3F, 27F, 0F, 0F),
                    rotate(0.4F, -18F, 0F, 0F),
                    rotate(0.5F, -62F, 0F, 0F),
                    rotate(0.6F, -46F, 0F, 0F)))
            .addAnimation("rightForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 15F, 0F, 0F),
                    rotate(0.1F, 6F, 0F, 0F),
                    rotate(0.2F, -6F, 0F, 0F),
                    rotate(0.3F, 14F, 0F, 0F),
                    rotate(0.4F, 72F, 0F, 0F),
                    rotate(0.5F, 7F, 0F, 0F),
                    rotate(0.6F, 15F, 0F, 0F)))
            .addAnimation("rightForeHoof", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 15F, 0F, 0F),
                    rotate(0.1F, 4F, 0F, 0F),
                    rotate(0.2F, -3F, 0F, 0F),
                    rotate(0.3F, -15F, 0F, 0F),
                    rotate(0.4F, 5F, 0F, 0F),
                    rotate(0.5F, 20F, 0F, 0F),
                    rotate(0.6F, 15F, 0F, 0F)))
            .build();

    public static final AnimationDefinition REAR = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("mount", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.25F, 1F, 0F, 0F),
                    turn(0.36F, -5F, 0F, 0F),
                    turn(0.6F, -43F, 0F, 0F),
                    turn(0.7F, -49F, 0F, 0F),
                    turn(1.08F, -54F, 0F, 0F),
                    turn(1.37F, -48F, 0F, 0F),
                    turn(1.47F, -41F, 0F, 0F),
                    turn(1.66F, -4F, 0F, 0F),
                    turn(1.74F, 1F, 0F, 0F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("mount", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.25F, 0F, 0.7F, 0F),
                    move(0.7F, 0F, 0.1F, 0F),
                    move(1.08F, 0F, 0.1F, 0F),
                    move(1.37F, 0F, 0.1F, 0F),
                    move(1.74F, 0F, 0.7F, 0F),
                    move(2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, -6F, 0F, 0F),
                    rotate(0.7F, 19F, 0F, 0F),
                    rotate(1.08F, 24F, 0F, 0F),
                    rotate(1.37F, 21F, 0F, 0F),
                    rotate(1.74F, -9F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 6F, 0F, 0F),
                    rotate(0.7F, 11F, 0F, 0F),
                    rotate(1.08F, 15F, 0F, 0F),
                    rotate(1.37F, 8F, 0F, 0F),
                    rotate(1.74F, 4F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("mane", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F),
                    stretch(0.25F, 1F, 1F, 0.96F),
                    stretch(0.7F, 1F, 1F, 0.63F),
                    stretch(1.08F, 1F, 1F, 0.57F),
                    stretch(1.37F, 1F, 1F, 0.68F),
                    stretch(1.74F, 1F, 1F, 0.88F),
                    stretch(2F, 1F, 1F, 1F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 9F, 0F, 0F),
                    rotate(0.7F, 10F, 0F, 0F),
                    rotate(1.08F, 15F, 0F, 0F),
                    rotate(1.37F, 12F, 0F, 0F),
                    rotate(1.74F, 12F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 4F, 0F, 0F),
                    rotate(0.7F, 9F, 0F, 0F),
                    rotate(1.08F, 14F, 0F, 0F),
                    rotate(1.37F, 12F, 0F, 0F),
                    rotate(1.74F, -3F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 1F, 0F, 0F),
                    rotate(0.7F, 34F, 0F, 0F),
                    rotate(1.08F, 49F, 0F, 0F),
                    rotate(1.37F, 43F, 0F, 0F),
                    rotate(1.74F, 16F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 2F, 0F, 0F),
                    rotate(0.7F, 21F, 0F, 0F),
                    rotate(1.08F, 24F, 0F, 0F),
                    rotate(1.37F, 21F, 0F, 0F),
                    rotate(1.74F, 4F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.25F, 0F, 0F, 0F),
                    move(0.7F, 0F, -2F, -4F),
                    move(1.08F, 0F, -2F, -5F),
                    move(1.37F, 0F, -2F, -4F),
                    move(1.74F, 0F, 0F, 0F),
                    move(2F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 0F, 0F, 6F),
                    rotate(0.7F, 0F, 0F, -16F),
                    rotate(1.08F, 0F, 0F, -23F),
                    rotate(1.37F, 0F, 0F, -18F),
                    rotate(1.74F, 0F, 0F, 9F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.25F, -1F, 0F, 0F),
                    turn(0.36F, 5F, 0F, 0F),
                    turn(0.6F, 43F, 0F, 0F),
                    turn(0.7F, 49F, 0F, 0F),
                    turn(1.08F, 54F, 0F, 0F),
                    turn(1.37F, 48F, 0F, 0F),
                    turn(1.47F, 41F, 0F, 0F),
                    turn(1.66F, 4F, 0F, 0F),
                    turn(1.74F, -1F, 0F, 0F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, -3F, 0F, 0F),
                    rotate(0.7F, -42F, 0F, 0F),
                    rotate(1.08F, -16F, 0F, 0F),
                    rotate(1.37F, -34F, 0F, 0F),
                    rotate(1.74F, -12F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("leftForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 5F, 0F, 0F),
                    rotate(0.7F, 84F, 0F, 0F),
                    rotate(1.08F, 102F, 0F, 0F),
                    rotate(1.37F, 73F, 0F, 0F),
                    rotate(1.74F, 9F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.25F, -1F, 0F, 0F),
                    turn(0.36F, 5F, 0F, 0F),
                    turn(0.6F, 43F, 0F, 0F),
                    turn(0.7F, 49F, 0F, 0F),
                    turn(1.08F, 54F, 0F, 0F),
                    turn(1.37F, 48F, 0F, 0F),
                    turn(1.47F, 41F, 0F, 0F),
                    turn(1.66F, 4F, 0F, 0F),
                    turn(1.74F, -1F, 0F, 0F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, -3F, 0F, 0F),
                    rotate(0.7F, -42F, 0F, 0F),
                    rotate(1.08F, -47F, 0F, 0F),
                    rotate(1.37F, -34F, 0F, 0F),
                    rotate(1.74F, -12F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("rightForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.25F, 5F, 0F, 0F),
                    rotate(0.7F, 84F, 0F, 0F),
                    rotate(1.08F, 69F, 0F, 0F),
                    rotate(1.37F, 73F, 0F, 0F),
                    rotate(1.74F, 9F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition REAP = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, -23F, 0F),
                    turn(1.14F, 0F, -23F, 0F),
                    turn(1.34F, 0F, 0F, 0F),
                    turn(1.84F, 0F, 180F, 0F),
                    turn(2.04F, 0F, 180F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, -14F, -57F),
                    turn(1.14F, 0F, -14F, -57F),
                    turn(1.34F, 0F, -14F, -22F),
                    turn(1.84F, 0F, -14F, -22F),
                    turn(2.04F, 0F, -14F, -57F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, 14F, 58F),
                    turn(1.14F, 0F, 14F, 58F),
                    turn(1.34F, 0F, 14F, 89F),
                    turn(1.84F, 0F, 14F, 89F),
                    turn(2.04F, 0F, 14F, 58F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -37F, -26F, 0F),
                    turn(1.14F, -37F, -26F, 0F),
                    turn(1.34F, -37F, -64F, 0F),
                    turn(1.84F, -37F, -64F, 0F),
                    turn(2.04F, -37F, -26F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.54F, 6F, 30F, 0F),
                    rotate(1.14F, 4F, 38F, 0F),
                    rotate(1.34F, 3F, 49F, 0F),
                    rotate(1.84F, 8F, -60F, 0F),
                    rotate(2.04F, 0F, -64F, 0F),
                    rotate(2.4F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.55F, 5F, 0F, 0F),
                    rotate(1.1F, 12F, 0F, 0F),
                    rotate(1.38F, 61F, 0F, 0F),
                    rotate(1.83F, 61F, 0F, 0F),
                    rotate(2.4F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.1F, 0F, 0F, 0F),
                    rotate(1.38F, -47F, 0F, 0F),
                    rotate(1.83F, -47F, 0F, 0F),
                    rotate(2.4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition ON_FOOT = AnimationDefinition.Builder.withLength(2.8F).looping()
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, -11F, 0F)))
            .addAnimation("rightSkirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 5.7F, 0F, -4.4F)))
            .addAnimation("rightSkirt", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 19F, 0F, -4F)))
            .addAnimation("leftSkirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, -5.7F, 0F, -1.6F)))
            .addAnimation("leftSkirt", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 9F, 0F, 4F)))
            .addAnimation("apron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 73F, 0F, 0F)))
            .addAnimation("apron", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 2.93F, 1F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -33F, 0F, 0F),
                    rotate(0.7F, -28F, 0F, 0F),
                    rotate(1.4F, -32F, 0F, 0F),
                    rotate(2.1F, -30F, 0F, 0F),
                    rotate(2.8F, -33F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -16F, 0F),
                    rotate(0.7F, -4F, -16F, 0F),
                    rotate(1.4F, -2F, -20F, 0F),
                    rotate(2.1F, 1F, -18F, 0F),
                    rotate(2.8F, 0F, -16F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 2F, 22F, 0F),
                    rotate(0.7F, 6F, 20F, 0F),
                    rotate(1.4F, 1F, 34F, -4F),
                    rotate(2.1F, -2F, 29F, 0F),
                    rotate(2.8F, 2F, 22F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 21F, -9F),
                    rotate(0.7F, 0F, 21F, -13F),
                    rotate(1.4F, 0F, 21F, -10F),
                    rotate(2.1F, 0F, 21F, -7F),
                    rotate(2.8F, 0F, 21F, -9F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -15F, 0F, 0F),
                    rotate(0.7F, -21F, 0F, 0F),
                    rotate(1.4F, -19F, 0F, 0F),
                    rotate(2.1F, -12F, 0F, 0F),
                    rotate(2.8F, -15F, 0F, 0F)))
            .addAnimation("soul", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 1F, 0.88F, 1F),
                    rotate(0.7F, 1F, 1.06F, 1F),
                    rotate(1.4F, 1F, 0.92F, 1F),
                    rotate(2.1F, 1F, 1.04F, 1F),
                    rotate(2.8F, 1F, 0.88F, 1F)))
            .build();
}
