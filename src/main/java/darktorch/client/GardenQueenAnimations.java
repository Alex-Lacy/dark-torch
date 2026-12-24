package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GardenQueenAnimations {
    private GardenQueenAnimations() {}

    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float time, float value) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(value, value, value), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.6F, -3F, 3F, -2F),
                    turn(3F, 0F, 4F, 0F),
                    turn(4.6F, 2F, -3F, 2F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.4F, -4F, 8F, 4F),
                    turn(3.3F, 5F, 1F, 2F),
                    turn(4.9F, 2F, -7F, -3F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2F, 6F, -4F, 0F),
                    turn(4.8F, -5F, 6F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("leftWrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.8F, -12F, 3F, -4F),
                    turn(4.5F, 7F, -4F, 6F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.6F, -5F, 0F, 5F),
                    turn(4.4F, 4F, 0F, -4F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2F, 7F, 0F, 4F),
                    turn(5F, -5F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("leftSpray", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2F, 3F, 0F, 9F),
                    turn(5F, -3F, 0F, -6F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("rightSpray", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, -5F, 0F, 4F),
                    turn(4F, 4F, 0F, -9F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("fruit", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0F),
                    size(6F, 0F)))
            .build();

    public static final AnimationDefinition SPEAK = AnimationDefinition.Builder.withLength(3.6F).looping()
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, -5F, -4F, 0F),
                    turn(2.8F, -2F, 3F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.45F, 6F, 3F, -5F),
                    turn(1.2F, -4F, 6F, -9F),
                    turn(1.8F, 3F, 3F, -6F),
                    turn(2.35F, -2F, -4F, 2F),
                    turn(2.95F, 5F, -3F, 3F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.7F, -6F, 0F, 0F),
                    turn(1.6F, 7F, 0F, 0F),
                    turn(3F, -5F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, -14F, 0F, -10F),
                    turn(2.6F, -9F, 0F, -4F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("leftWrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.6F, -10F, 0F, 0F),
                    turn(1.5F, -34F, 12F, 7F),
                    turn(2.6F, -21F, 4F, 5F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 9F, 0F, -8F),
                    turn(2F, -17F, 8F, 4F),
                    turn(3F, 5F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("rightWrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.4F, -10F, -5F, 0F),
                    turn(2.9F, 6F, 2F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("fruit", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0F),
                    size(3.6F, 0F)))
            .build();

    public static final AnimationDefinition GIVE = AnimationDefinition.Builder.withLength(2.6F)
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.32F, 2F, 4F, 0F),
                    turn(1F, -10F, -7F, 0F),
                    turn(1.55F, -9F, -6F, 0F),
                    turn(2.25F, 1F, 2F, 0F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.4F, 11F, -9F, 5F),
                    turn(1.15F, -6F, 7F, -4F),
                    turn(1.75F, 2F, 5F, -3F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.3F, 6F, 0F, 3F),
                    turn(0.95F, -44F, -4F, -12F),
                    turn(1.45F, -46F, -5F, -13F),
                    turn(2.25F, -4F, 0F, -3F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("rightWrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.32F, -10F, 3F, 0F),
                    turn(1F, 48F, 5F, 0F),
                    turn(1.5F, 45F, 3F, 0F),
                    turn(2.22F, -7F, 0F, 0F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.32F, 6F, 0F, 0F),
                    turn(1F, 6F, 0F, -5F),
                    turn(1.5F, 17F, 0F, -4F),
                    turn(2.1F, 8F, 0F, 0F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 8F, 0F, -12F),
                    turn(1.8F, 3F, 0F, -8F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("fruit", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0F),
                    size(0.22F, 1F),
                    size(1.1F, 1F),
                    size(1.16F, 0F),
                    size(2.6F, 0F)))
            .build();

    public static final AnimationDefinition STILL = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.6F, 4F, -6F, -3F),
                    turn(1.25F, -3F, 2F, 1F),
                    turn(1.85F, -2F, 1F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, -9F, 10F, 4F),
                    turn(1.2F, 9F, -3F, -2F),
                    turn(1.7F, 6F, -2F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.58F, -39F, -8F, -25F),
                    turn(0.9F, -37F, -6F, -24F),
                    turn(1.45F, -13F, 0F, -15F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftWrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.48F, -45F, -24F, 0F),
                    turn(0.86F, -26F, -14F, 0F),
                    turn(1.38F, 12F, 0F, -5F),
                    turn(1.9F, 7F, 0F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.7F, -23F, 0F, -15F),
                    turn(1.16F, 30F, 0F, 8F),
                    turn(1.7F, 12F, 0F, 0F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 3F, 0F, 9F),
                    turn(1.6F, -4F, 0F, 5F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("leftSpray", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 5F),
                    turn(1.45F, 0F, 0F, -21F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("rightSpray", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.95F, 0F, 0F, -4F),
                    turn(1.65F, 0F, 0F, 21F),
                    turn(2.4F, 0F, 0F, 0F)))
            .addAnimation("fruit", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0F),
                    size(2.4F, 0F)))
            .build();
}
