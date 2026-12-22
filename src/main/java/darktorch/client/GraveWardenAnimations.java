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

    // Keep the hand level through the cut as the torso pitches over the saddle.
    private static Keyframe slide(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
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
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F),
                    stretch(0.5F, 1F, 0.83F, 1F),
                    stretch(1F, 1F, 1.05F, 1F),
                    stretch(1.5F, 1F, 0.9F, 1F),
                    stretch(2F, 1F, 1.1F, 1F),
                    stretch(2.5F, 1F, 0.82F, 1F),
                    stretch(3F, 1F, 1.02F, 1F),
                    stretch(3.5F, 1F, 0.93F, 1F),
                    stretch(4F, 1F, 1F, 1F)))
            .addAnimation("fringe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 4F, 0F, 0F),
                    rotate(2F, -2F, 0F, 0F),
                    rotate(3F, 1F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 7F, 6F, 0F),
                    rotate(2F, -2F, -5F, 0F),
                    rotate(3F, 2F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("leftFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, 4F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F),
                    rotate(3F, -4F, 0F, 0F),
                    rotate(4F, 0F, 0F, 0F)))
            .addAnimation("rightFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1F, -3F, 0F, 0F),
                    rotate(2F, 1F, 0F, 0F),
                    rotate(3F, 4F, 0F, 0F),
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
                    rotate(0F, 6F, 0F, 0F),
                    rotate(0.15F, 10F, 0F, 0F),
                    rotate(0.3F, 8F, 0F, 0F),
                    rotate(0.45F, 4F, 0F, 0F),
                    rotate(0.6F, 6F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 6F, 0F, 0F),
                    rotate(0.15F, 10F, 0F, 0F),
                    rotate(0.3F, 12F, 0F, 0F),
                    rotate(0.45F, 7F, 0F, 0F),
                    rotate(0.6F, 6F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -64F, -22F),
                    rotate(0.2F, 0F, -60F, -17F),
                    rotate(0.4F, 0F, -62F, -19F),
                    rotate(0.6F, 0F, -64F, -22F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -4F, 0F, 0F),
                    rotate(0.15F, -1F, 0F, 0F),
                    rotate(0.3F, 2F, 0F, 0F),
                    rotate(0.45F, -1F, 0F, 0F),
                    rotate(0.6F, -4F, 0F, 0F)))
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
            .addAnimation("fringe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 9F, 0F, 0F),
                    rotate(0.15F, 18F, 0F, 0F),
                    rotate(0.3F, 11F, 0F, 0F),
                    rotate(0.45F, 2F, 0F, 0F),
                    rotate(0.6F, 9F, 0F, 0F)))
            .addAnimation("leftTatter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 12F, 0F, 0F),
                    rotate(0.15F, 29F, 0F, 0F),
                    rotate(0.3F, 9F, 0F, 0F),
                    rotate(0.45F, 1F, 0F, 0F),
                    rotate(0.6F, 12F, 0F, 0F)))
            .addAnimation("rightTatter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 21F, 0F, 0F),
                    rotate(0.15F, 4F, 0F, 0F),
                    rotate(0.3F, -2F, 0F, 0F),
                    rotate(0.45F, 16F, 0F, 0F),
                    rotate(0.6F, 21F, 0F, 0F)))
            .addAnimation("leftFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 10F, 0F, 0F),
                    rotate(0.15F, 18F, 0F, 0F),
                    rotate(0.3F, 3F, 0F, 0F),
                    rotate(0.45F, -6F, 0F, 0F),
                    rotate(0.6F, 10F, 0F, 0F)))
            .addAnimation("rightFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 17F, 0F, 0F),
                    rotate(0.15F, 2F, 0F, 0F),
                    rotate(0.3F, -4F, 0F, 0F),
                    rotate(0.45F, 9F, 0F, 0F),
                    rotate(0.6F, 17F, 0F, 0F)))
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 0.78F, 1F),
                    stretch(0.15F, 1F, 1.14F, 1F),
                    stretch(0.3F, 1F, 0.94F, 1F),
                    stretch(0.45F, 1F, 1.06F, 1F),
                    stretch(0.6F, 1F, 0.78F, 1F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -8F, 0F, 0F),
                    rotate(0.15F, -15F, 0F, 0F),
                    rotate(0.3F, -9F, 0F, 0F),
                    rotate(0.45F, -5F, 0F, 0F),
                    rotate(0.6F, -8F, 0F, 0F)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 30F, 24F, 0F),
                    rotate(0.2F, 38F, 24F, 0F),
                    rotate(0.4F, 26F, 24F, 0F),
                    rotate(0.6F, 30F, 24F, 0F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -28F, 83F, 0F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -43F, 40F, 8F),
                    rotate(0.2F, -47F, 40F, 7F),
                    rotate(0.4F, -38F, 40F, 10F),
                    rotate(0.6F, -43F, 40F, 8F)))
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
                    rotate(0.7F, 11F, 0F, 0F),
                    rotate(1.3F, 12F, 0F, 0F),
                    rotate(1.8F, -6F, 0F, 0F),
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
            .addAnimation("fringe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.7F, 33F, 0F, 0F),
                    rotate(1.3F, 28F, 0F, 0F),
                    rotate(1.8F, -14F, 0F, 0F),
                    rotate(2F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.7F, -38F, 0F, 15F),
                    rotate(1.3F, -23F, 0F, 19F),
                    rotate(2F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition REAP = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, -23F, 0F),
                    turn(1.14F, 0F, -23F, 0F),
                    turn(1.34F, 0F, 0F, 0F),
                    turn(1.84F, 0F, 180F, 0F),
                    turn(2.04F, 0F, 180F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, -30F, -78F),
                    turn(1.14F, 0F, -30F, -78F),
                    turn(1.34F, 0F, -30F, -43F),
                    turn(1.84F, 0F, -30F, -43F),
                    turn(2.04F, 0F, -30F, -78F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 0F, 30F, 81F),
                    turn(1.14F, 0F, 30F, 81F),
                    turn(1.34F, 0F, 30F, 112F),
                    turn(1.84F, 0F, 30F, 112F),
                    turn(2.04F, 0F, 30F, 81F),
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
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    slide(0F, 0F, 0F, 0F),
                    slide(0.54F, 0F, 0F, 0F),
                    slide(1.14F, 0F, 0F, 0F),
                    slide(1.34F, 0F, 0F, 3.9F),
                    slide(1.84F, 0F, 0F, 3.9F),
                    slide(2.04F, 0F, 0F, 4F),
                    slide(2.4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -14F, 0F, 0F),
                    turn(1.14F, -14F, 0F, 0F),
                    turn(1.34F, 15F, 0F, 0F),
                    turn(1.84F, 15F, 0F, 0F),
                    turn(2.04F, 27F, 0F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 14F, 0F, 0F),
                    turn(1.14F, 14F, 0F, 0F),
                    turn(1.34F, -15F, 0F, 0F),
                    turn(1.84F, -15F, 0F, 0F),
                    turn(2.04F, -27F, 0F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -25F, 0F, 25F),
                    turn(1.14F, -25F, 0F, 25F),
                    turn(1.34F, 30F, 0F, 45F),
                    turn(1.84F, 51F, 0F, 42F),
                    turn(2.04F, 20F, 0F, 20F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -16F, 10F, 0F),
                    turn(1.14F, -16F, 10F, 0F),
                    turn(1.34F, 46F, 35F, 0F),
                    turn(1.84F, 46F, 35F, 0F),
                    turn(2.04F, -16F, 10F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition ON_FOOT = AnimationDefinition.Builder.withLength(2.8F).looping()
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, -11F, 0F)))
            .addAnimation("rightSkirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 5F, 0F, -6F)))
            .addAnimation("rightSkirt", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -17F, -9F, 1F)))
            .addAnimation("leftSkirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, -5F, 0F, -2F)))
            .addAnimation("leftSkirt", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 11F, 7F, -1F)))
            .addAnimation("apron", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 65F, 0F, 0F)))
            .addAnimation("apron", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 2.56F, 1F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -25F, 0F, 0F),
                    rotate(0.7F, -21F, 0F, 0F),
                    rotate(1.4F, -27F, 0F, 0F),
                    rotate(2.1F, -23F, 0F, 0F),
                    rotate(2.8F, -25F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 20F, -32F, 7F),
                    rotate(0.7F, 26F, -38F, 9F),
                    rotate(1.4F, 16F, -29F, 6F),
                    rotate(2.1F, 22F, -25F, 5F),
                    rotate(2.8F, 20F, -32F, 7F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -17F, 36F, -4F),
                    rotate(0.7F, -20F, 44F, -7F),
                    rotate(1.4F, -12F, 31F, -4F),
                    rotate(2.1F, -17F, 25F, -2F),
                    rotate(2.8F, -17F, 36F, -4F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 16F, -9F),
                    rotate(0.7F, 0F, 16F, -5F),
                    rotate(1.4F, 0F, 16F, -11F),
                    rotate(2.1F, 0F, 16F, -13F),
                    rotate(2.8F, 0F, 16F, -9F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -34F, 0F, 13F),
                    rotate(0.7F, -45F, 0F, 10F),
                    rotate(1.4F, -30F, 0F, 6F),
                    rotate(2.1F, -39F, 0F, 16F),
                    rotate(2.8F, -34F, 0F, 13F)))
            .addAnimation("soul", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 1F, 0.88F, 1F),
                    rotate(0.7F, 1F, 1.06F, 1F),
                    rotate(1.4F, 1F, 0.92F, 1F),
                    rotate(2.1F, 1F, 1.04F, 1F),
                    rotate(2.8F, 1F, 0.88F, 1F)))
            .addAnimation("rightTatter", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1.17F, 1F)))
            .addAnimation("rightTatter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -3F, 0F, 0F),
                    rotate(0.7F, 2F, 0F, 0F),
                    rotate(1.4F, -5F, 0F, 0F),
                    rotate(2.1F, 0F, 0F, 0F),
                    rotate(2.8F, -3F, 0F, 0F)))
            .addAnimation("leftTatter", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 4F, 0F, 0F),
                    rotate(0.7F, 11F, 0F, 0F),
                    rotate(1.4F, 1F, 0F, 0F),
                    rotate(2.1F, 7F, 0F, 0F),
                    rotate(2.8F, 4F, 0F, 0F)))
            .addAnimation("fringe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 32F, 0F, 0F),
                    rotate(0.7F, 35F, 0F, 0F),
                    rotate(1.4F, 30F, 0F, 0F),
                    rotate(2.1F, 34F, 0F, 0F),
                    rotate(2.8F, 32F, 0F, 0F)))
            .addAnimation("leftFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.7F, 6F, 0F, 0F),
                    rotate(1.4F, -2F, 0F, 0F),
                    rotate(2.1F, -6F, 0F, 0F),
                    rotate(2.8F, 0F, 0F, 0F)))
            .addAnimation("rightFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -7F, 0F, 0F),
                    rotate(0.7F, -4F, 0F, 0F),
                    rotate(1.4F, 2F, 0F, 0F),
                    rotate(2.1F, -2F, 0F, 0F),
                    rotate(2.8F, -7F, 0F, 0F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 30F, 48F),
                    rotate(0.7F, 0F, 30F, 51F),
                    rotate(1.4F, 0F, 30F, 46F),
                    rotate(2.1F, 0F, 30F, 45F),
                    rotate(2.8F, 0F, 30F, 48F)))
            .addAnimation("blade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, -24F, -25F, 0F)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 42F, 58F, 0F),
                    rotate(0.7F, 53F, 60F, 0F),
                    rotate(1.4F, 38F, 49F, 0F),
                    rotate(2.1F, 45F, 54F, 0F),
                    rotate(2.8F, 42F, 58F, 0F)))
            .addAnimation("soul", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 0.89F, 1F),
                    stretch(0.7F, 1F, 1.04F, 1F),
                    stretch(1.4F, 1F, 0.94F, 1F),
                    stretch(2.1F, 1F, 1.07F, 1F),
                    stretch(2.8F, 1F, 0.89F, 1F)))
            .build();
}
