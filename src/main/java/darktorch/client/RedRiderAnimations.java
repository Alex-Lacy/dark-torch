package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class RedRiderAnimations {
    private RedRiderAnimations() {}

    private static Keyframe r(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe p(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(5F).looping()
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 4.0F, 0.0F, 0.0F), r(2.0F, -6.0F, 0.0F, 0.0F),
            r(2.38F, -8.0F, 0.0F, 0.0F), r(2.75F, 3.0F, 0.0F, 0.0F), r(3.9F, 6.0F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 2.2F, 8.0F, 0.0F), r(2.0F, -3.3F, -12.0F, 0.0F),
            r(2.38F, -4.4F, -16.0F, 0.0F), r(2.75F, 1.65F, 6.0F, 0.0F), r(3.9F, 3.3F, 12.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 6.0F, 12.0F, 0.0F), r(2.0F, 19.0F, 38.0F, 0.0F),
            r(2.38F, 4.0F, 8.0F, 0.0F), r(2.75F, -2.0F, -4.0F, 0.0F), r(3.9F, 12.0F, 24.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, -6.0F, 0.0F), r(2.0F, 0.0F, -19.0F, 0.0F),
            r(2.38F, 0.0F, -4.0F, 0.0F), r(2.75F, 0.0F, 2.0F, 0.0F), r(3.9F, 0.0F, -12.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 6.0F, 0.0F, 0.0F), r(2.0F, 19.0F, 0.0F, 0.0F),
            r(2.38F, 4.0F, 0.0F, 0.0F), r(2.75F, -2.0F, 0.0F, 0.0F), r(3.9F, 12.0F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, -3.6F, 0.0F, 0.0F), r(2.0F, -11.4F, 0.0F, 0.0F),
            r(2.38F, -2.4F, 0.0F, 0.0F), r(2.75F, 1.2F, 0.0F, 0.0F), r(3.9F, -7.2F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 2.4F, 0.0F, 0.0F), r(2.0F, 7.6F, 0.0F, 0.0F),
            r(2.38F, 1.6F, 0.0F, 0.0F), r(2.75F, -0.8F, 0.0F, 0.0F), r(3.9F, 4.8F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 1.12F, -2.4F, 0.0F), r(2.0F, -1.68F, 3.6F, 0.0F),
            r(2.38F, -2.24F, 4.8F, 0.0F), r(2.75F, 0.84F, -1.8F, 0.0F), r(3.9F, 1.68F, -3.6F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("earR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 12.0F, 0.0F, 6.0F), r(2.0F, -18.0F, 0.0F, 19.0F),
            r(2.38F, -24.0F, 0.0F, 4.0F), r(2.75F, 9.0F, 0.0F, -2.0F), r(3.9F, 18.0F, 0.0F, 12.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("earL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, -6.0F, 0.0F, 4.0F), r(2.0F, -19.0F, 0.0F, -6.0F),
            r(2.38F, -4.0F, 0.0F, -8.0F), r(2.75F, 2.0F, 0.0F, 3.0F), r(3.9F, -12.0F, 0.0F, 6.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.72F, 0.0F, 0.0F), r(2.0F, -1.08F, 0.0F, 0.0F),
            r(2.38F, -1.44F, 0.0F, 0.0F), r(2.75F, 0.54F, 0.0F, 0.0F), r(3.9F, 1.08F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F), r(2.0F, -10.0F, 0.0F, 0.0F),
            r(2.38F, -32.0F, 0.0F, 0.0F), r(2.75F, 0.0F, 0.0F, 0.0F), r(3.9F, 0.0F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F), r(2.0F, 16.5F, 0.0F, 0.0F),
            r(2.38F, 52.8F, 0.0F, 0.0F), r(2.75F, 0.0F, 0.0F, 0.0F), r(3.9F, 0.0F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F), r(2.0F, 1.5F, 0.0F, 0.0F),
            r(2.38F, 4.8F, 0.0F, 0.0F), r(2.75F, 0.0F, 0.0F, 0.0F), r(3.9F, 0.0F, 0.0F, 0.0F),
            r(5.0F, 0.0F, 0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.2F).looping()
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 1.8F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, -1.8F, 0.0F, 0.0F), r(0.6F, -0.0F, 0.0F, 0.0F), r(0.75F, 1.8F, 0.0F, 0.0F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, -1.8F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.1F, 0.0F), p(0.15F, 0.0F, -0.24F, 0.0F), p(0.3F, 0.0F, -0.1F, 0.0F),
            p(0.45F, 0.0F, -0.17F, 0.0F), p(0.6F, 0.0F, -0.1F, 0.0F), p(0.75F, 0.0F, -0.24F, 0.0F),
            p(0.9F, 0.0F, -0.1F, 0.0F), p(1.05F, 0.0F, -0.17F, 0.0F), p(1.2F, 0.0F, -0.1F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 2.0F, 0.0F, 0.0F), r(0.15F, 5.6F, 0.0F, 0.0F), r(0.3F, 2.0F, 0.0F, 0.0F),
            r(0.45F, -1.6F, 0.0F, 0.0F), r(0.6F, 2.0F, 0.0F, 0.0F), r(0.75F, 5.6F, 0.0F, 0.0F),
            r(0.9F, 2.0F, 0.0F, 0.0F), r(1.05F, -1.6F, 0.0F, 0.0F), r(1.2F, 2.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 1.8F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, -1.8F, 0.0F, 0.0F), r(0.6F, -0.0F, 0.0F, 0.0F), r(0.75F, 1.8F, 0.0F, 0.0F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, -1.8F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 5.0F, -0.0F, 0.0F), r(0.15F, 5.0F, -9.0F, 0.0F), r(0.3F, 5.0F, -0.0F, 0.0F),
            r(0.45F, 5.0F, 9.0F, 0.0F), r(0.6F, 5.0F, 0.0F, 0.0F), r(0.75F, 5.0F, -9.0F, 0.0F),
            r(0.9F, 5.0F, -0.0F, 0.0F), r(1.05F, 5.0F, 9.0F, 0.0F), r(1.2F, 5.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -1.8F, 0.0F, 0.0F), r(0.15F, -0.99F, 0.0F, 0.0F), r(0.3F, -1.8F, 0.0F, 0.0F),
            r(0.45F, -2.61F, 0.0F, 0.0F), r(0.6F, -1.8F, 0.0F, 0.0F), r(0.75F, -0.99F, 0.0F, 0.0F),
            r(0.9F, -1.8F, 0.0F, 0.0F), r(1.05F, -2.61F, 0.0F, 0.0F), r(1.2F, -1.8F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 4.0F, 0.0F, 0.0F), r(0.15F, 2.2F, 0.0F, 0.0F), r(0.3F, 4.0F, 0.0F, 0.0F),
            r(0.45F, 5.8F, 0.0F, 0.0F), r(0.6F, 4.0F, 0.0F, 0.0F), r(0.75F, 2.2F, 0.0F, 0.0F),
            r(0.9F, 4.0F, 0.0F, 0.0F), r(1.05F, 5.8F, 0.0F, 0.0F), r(1.2F, 4.0F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -2.4F, 0.0F, 0.0F), r(0.15F, -1.32F, 0.0F, 0.0F), r(0.3F, -2.4F, 0.0F, 0.0F),
            r(0.45F, -3.48F, 0.0F, 0.0F), r(0.6F, -2.4F, 0.0F, 0.0F), r(0.75F, -1.32F, 0.0F, 0.0F),
            r(0.9F, -2.4F, 0.0F, 0.0F), r(1.05F, -3.48F, 0.0F, 0.0F), r(1.2F, -2.4F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 1.6F, 0.0F, 0.0F), r(0.15F, 0.88F, 0.0F, 0.0F), r(0.3F, 1.6F, 0.0F, 0.0F),
            r(0.45F, 2.32F, 0.0F, 0.0F), r(0.6F, 1.6F, 0.0F, 0.0F), r(0.75F, 0.88F, 0.0F, 0.0F),
            r(0.9F, 1.6F, 0.0F, 0.0F), r(1.05F, 2.32F, 0.0F, 0.0F), r(1.2F, 1.6F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -0.0F, 0.0F, 0.0F), r(0.15F, -1.8F, 0.0F, 1.8F), r(0.3F, -0.0F, 0.0F, 0.0F),
            r(0.45F, 1.8F, 0.0F, -1.8F), r(0.6F, 0.0F, 0.0F, -0.0F), r(0.75F, -1.8F, 0.0F, 1.8F),
            r(0.9F, -0.0F, 0.0F, 0.0F), r(1.05F, 1.8F, 0.0F, -1.8F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 1.8F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, -1.8F, 0.0F, 0.0F), r(0.6F, -0.0F, 0.0F, 0.0F), r(0.75F, 1.8F, 0.0F, 0.0F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, -1.8F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 5.4F, 0.0F, 1.8F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, -5.4F, 0.0F, -1.8F), r(0.6F, -0.0F, 0.0F, 0.0F), r(0.75F, 5.4F, 0.0F, 1.8F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, -5.4F, 0.0F, -1.8F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -25.0F, 0.0F, 0.0F), r(0.15F, -14.8F, 0.0F, 0.0F), r(0.3F, -0.0F, 0.0F, 0.0F),
            r(0.45F, 14.8F, 0.0F, 0.0F), r(0.6F, 25.0F, 0.0F, 0.0F), r(0.75F, 13.2F, 0.0F, 0.0F),
            r(0.9F, -24.0F, 0.0F, 0.0F), r(1.05F, -34.2F, 0.0F, 0.0F), r(1.2F, -25.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F), r(0.75F, 28.0F, 0.0F, 0.0F),
            r(0.9F, 54.0F, 0.0F, 0.0F), r(1.05F, 25.0F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 25.0F, 0.0F, 0.0F), r(0.15F, 13.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F),
            r(0.45F, -13.0F, 0.0F, 0.0F), r(0.6F, -20.0F, 0.0F, 0.0F), r(0.75F, -8.0F, 0.0F, 0.0F),
            r(0.9F, -3.0F, 0.0F, 0.0F), r(1.05F, 14.0F, 0.0F, 0.0F), r(1.2F, 25.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 25.0F, 0.0F, 0.0F), r(0.15F, 13.2F, 0.0F, 0.0F), r(0.3F, -24.0F, 0.0F, 0.0F),
            r(0.45F, -34.2F, 0.0F, 0.0F), r(0.6F, -25.0F, 0.0F, 0.0F), r(0.75F, -14.8F, 0.0F, 0.0F),
            r(0.9F, -0.0F, 0.0F, 0.0F), r(1.05F, 14.8F, 0.0F, 0.0F), r(1.2F, 25.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, 28.0F, 0.0F, 0.0F), r(0.3F, 54.0F, 0.0F, 0.0F),
            r(0.45F, 25.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F), r(0.75F, 0.0F, 0.0F, 0.0F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, 0.0F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -20.0F, 0.0F, 0.0F), r(0.15F, -8.0F, 0.0F, 0.0F), r(0.3F, -3.0F, 0.0F, 0.0F),
            r(0.45F, 14.0F, 0.0F, 0.0F), r(0.6F, 25.0F, 0.0F, 0.0F), r(0.75F, 13.0F, 0.0F, 0.0F),
            r(0.9F, 0.0F, 0.0F, 0.0F), r(1.05F, -13.0F, 0.0F, 0.0F), r(1.2F, -20.0F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 1.0F, 0.0F, 0.0F), r(0.15F, 12.2F, 0.0F, 0.0F), r(0.3F, 27.0F, 0.0F, 0.0F),
            r(0.45F, 40.8F, 0.0F, 0.0F), r(0.6F, 24.0F, 0.0F, 0.0F), r(0.75F, -4.8F, 0.0F, 0.0F),
            r(0.9F, -23.0F, 0.0F, 0.0F), r(1.05F, -10.2F, 0.0F, 0.0F), r(1.2F, 1.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -1.0F, 0.0F, 0.0F), r(0.15F, -1.0F, 0.0F, 0.0F), r(0.3F, -2.0F, 0.0F, 0.0F),
            r(0.45F, -31.0F, 0.0F, 0.0F), r(0.6F, -47.0F, 0.0F, 0.0F), r(0.75F, -31.0F, 0.0F, 0.0F),
            r(0.9F, -2.0F, 0.0F, 0.0F), r(1.05F, -1.0F, 0.0F, 0.0F), r(1.2F, -1.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.15F, -13.0F, 0.0F, 0.0F), r(0.3F, -19.0F, 0.0F, 0.0F),
            r(0.45F, 12.0F, 0.0F, 0.0F), r(0.6F, 29.0F, 0.0F, 0.0F), r(0.75F, 14.0F, 0.0F, 0.0F),
            r(0.9F, 25.0F, 0.0F, 0.0F), r(1.05F, 13.0F, 0.0F, 0.0F), r(1.2F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 24.0F, 0.0F, 0.0F), r(0.15F, -4.8F, 0.0F, 0.0F), r(0.3F, -23.0F, 0.0F, 0.0F),
            r(0.45F, -10.2F, 0.0F, 0.0F), r(0.6F, 1.0F, 0.0F, 0.0F), r(0.75F, 12.2F, 0.0F, 0.0F),
            r(0.9F, 27.0F, 0.0F, 0.0F), r(1.05F, 40.8F, 0.0F, 0.0F), r(1.2F, 24.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -47.0F, 0.0F, 0.0F), r(0.15F, -31.0F, 0.0F, 0.0F), r(0.3F, -2.0F, 0.0F, 0.0F),
            r(0.45F, -1.0F, 0.0F, 0.0F), r(0.6F, -1.0F, 0.0F, 0.0F), r(0.75F, -1.0F, 0.0F, 0.0F),
            r(0.9F, -2.0F, 0.0F, 0.0F), r(1.05F, -31.0F, 0.0F, 0.0F), r(1.2F, -47.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 29.0F, 0.0F, 0.0F), r(0.15F, 14.0F, 0.0F, 0.0F), r(0.3F, 25.0F, 0.0F, 0.0F),
            r(0.45F, 13.0F, 0.0F, 0.0F), r(0.6F, -0.0F, 0.0F, 0.0F), r(0.75F, -13.0F, 0.0F, 0.0F),
            r(0.9F, -19.0F, 0.0F, 0.0F), r(1.05F, 12.0F, 0.0F, 0.0F), r(1.2F, 29.0F, 0.0F, 0.0F)))
        .build();

    // Both rears land on frame zero of their gallop. Keep the stagger between hoof strikes.
    public static final AnimationDefinition RIDE_RIGHT = AnimationDefinition.Builder.withLength(0.5F).looping()
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -6.0F, 0.0F, 0.0F), r(0.0625F, -3.0F, 0.0F, 0.0F), r(0.125F, 3.0F, 0.0F, 0.0F),
            r(0.1875F, 9.0F, 0.0F, 0.0F), r(0.25F, 7.0F, 0.0F, 0.0F), r(0.3125F, 2.0F, 0.0F, 0.0F),
            r(0.375F, -4.0F, 0.0F, 0.0F), r(0.4375F, -10.0F, 0.0F, 0.0F), r(0.5F, -6.0F, 0.0F, 0.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 2.0F, 0.0F), p(0.0625F, 0.0F, -0.0F, 0.0F), p(0.125F, 0.0F, 0.46F, 0.0F),
            p(0.1875F, 0.0F, -0.58F, 0.0F), p(0.25F, 0.0F, 1.0F, 0.0F), p(0.3125F, 0.0F, 2.0F, 0.0F),
            p(0.375F, 0.0F, -1.0F, 0.0F), p(0.4375F, 0.0F, -0.0F, 0.0F), p(0.5F, 0.0F, 2.0F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 33.2F, 0.0F, 0.0F), r(0.0625F, 31.1F, 0.0F, 0.0F), r(0.125F, 26.9F, 0.0F, 0.0F),
            r(0.1875F, 22.7F, 0.0F, 0.0F), r(0.25F, 24.1F, 0.0F, 0.0F), r(0.3125F, 27.6F, 0.0F, 0.0F),
            r(0.375F, 31.8F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 33.2F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -18.0F, 0.0F, 0.0F), r(0.0625F, -18.0F, 0.0F, 0.0F), r(0.125F, -18.0F, 0.0F, 0.0F),
            r(0.1875F, -18.0F, 0.0F, 0.0F), r(0.25F, -18.0F, 0.0F, 0.0F), r(0.3125F, -18.0F, 0.0F, 0.0F),
            r(0.375F, -18.0F, 0.0F, 0.0F), r(0.4375F, -18.0F, 0.0F, 0.0F), r(0.5F, -18.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 38.8F, 0.0F, 0.0F), r(0.0625F, 40.9F, 0.0F, 0.0F), r(0.125F, 45.1F, 0.0F, 0.0F),
            r(0.1875F, 49.3F, 0.0F, 0.0F), r(0.25F, 47.9F, 0.0F, 0.0F), r(0.3125F, 44.4F, 0.0F, 0.0F),
            r(0.375F, 40.2F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -17.46F, 0.0F, 0.0F), r(0.0625F, -18.4F, 0.0F, 0.0F), r(0.125F, -20.3F, 0.0F, 0.0F),
            r(0.1875F, -22.18F, 0.0F, 0.0F), r(0.25F, -21.56F, 0.0F, 0.0F), r(0.3125F, -19.98F, 0.0F, 0.0F),
            r(0.375F, -18.09F, 0.0F, 0.0F), r(0.4375F, -16.2F, 0.0F, 0.0F), r(0.5F, -17.46F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 38.8F, 0.0F, 0.0F), r(0.0625F, 40.9F, 0.0F, 0.0F), r(0.125F, 45.1F, 0.0F, 0.0F),
            r(0.1875F, 49.3F, 0.0F, 0.0F), r(0.25F, 47.9F, 0.0F, 0.0F), r(0.3125F, 44.4F, 0.0F, 0.0F),
            r(0.375F, 40.2F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -46.0F, 0.0F, 0.0F), r(0.0625F, -43.0F, 0.0F, 0.0F), r(0.125F, -37.0F, 0.0F, 0.0F),
            r(0.1875F, -31.0F, 0.0F, 0.0F), r(0.25F, -33.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -44.0F, 0.0F, 0.0F), r(0.4375F, -50.0F, 0.0F, 0.0F), r(0.5F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 15.52F, 0.0F, 0.0F), r(0.0625F, 16.36F, 0.0F, 0.0F), r(0.125F, 18.04F, 0.0F, 0.0F),
            r(0.1875F, 19.72F, 0.0F, 0.0F), r(0.25F, 19.16F, 0.0F, 0.0F), r(0.3125F, 17.76F, 0.0F, 0.0F),
            r(0.375F, 16.08F, 0.0F, 0.0F), r(0.4375F, 14.4F, 0.0F, 0.0F), r(0.5F, 15.52F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 21.8F, 0.0F, 10.0F), r(0.0625F, 19.4F, 0.0F, 10.0F), r(0.125F, 14.6F, 0.0F, 10.0F),
            r(0.1875F, 9.8F, 0.0F, 10.0F), r(0.25F, 11.4F, 0.0F, 10.0F), r(0.3125F, 15.4F, 0.0F, 10.0F),
            r(0.375F, 20.2F, 0.0F, 10.0F), r(0.4375F, 25.0F, 0.0F, 10.0F), r(0.5F, 21.8F, 0.0F, 10.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -1.6F, -0.0F, 0.0F), p(0.0625F, -1.6F, 1.0F, 0.0F), p(0.125F, -1.6F, 1.0F, 0.0F),
            p(0.1875F, -1.6F, -0.0F, 0.0F), p(0.25F, -1.6F, 0.6F, 0.0F), p(0.3125F, -1.6F, 1.7F, 0.0F),
            p(0.375F, -1.6F, 1.3F, 0.0F), p(0.4375F, -1.6F, -0.0F, 0.0F), p(0.5F, -1.6F, -0.0F, 0.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 12.0F, -5.0F), r(0.0625F, 0.0F, 12.0F, -5.0F), r(0.125F, 0.0F, 12.0F, -5.0F),
            r(0.1875F, 0.0F, 12.0F, -5.0F), r(0.25F, 0.0F, 12.0F, -5.0F), r(0.3125F, 0.0F, 12.0F, -5.0F),
            r(0.375F, 0.0F, 12.0F, -5.0F), r(0.4375F, 0.0F, 12.0F, -5.0F), r(0.5F, 0.0F, 12.0F, -5.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -18.28F, -10.0F, -5.0F), r(0.0625F, -17.14F, -10.0F, -5.0F), r(0.125F, -14.86F, -10.0F, -5.0F),
            r(0.1875F, -12.58F, -10.0F, -5.0F), r(0.25F, -13.34F, -10.0F, -5.0F), r(0.3125F, -15.24F, -10.0F, -5.0F),
            r(0.375F, -17.52F, -10.0F, -5.0F), r(0.4375F, -19.8F, -10.0F, -5.0F), r(0.5F, -18.28F, -10.0F, -5.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -24.49F, 0.0F, 9.69F), r(0.0625F, -24.49F, 0.0F, 9.69F), r(0.125F, -24.49F, 0.0F, 9.69F),
            r(0.1875F, -24.49F, 0.0F, 9.69F), r(0.25F, -24.49F, 0.0F, 9.69F), r(0.3125F, -24.49F, 0.0F, 9.69F),
            r(0.375F, -24.49F, 0.0F, 9.69F), r(0.4375F, -24.49F, 0.0F, 9.69F), r(0.5F, -24.49F, 0.0F, 9.69F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -0.87F, -0.64F, 1.46F), p(0.0625F, -0.87F, -0.64F, 1.46F), p(0.125F, -0.87F, -0.64F, 1.46F),
            p(0.1875F, -0.87F, -0.64F, 1.46F), p(0.25F, -0.87F, -0.64F, 1.46F), p(0.3125F, -0.87F, -0.64F, 1.46F),
            p(0.375F, -0.87F, -0.64F, 1.46F), p(0.4375F, -0.87F, -0.64F, 1.46F), p(0.5F, -0.87F, -0.64F, 1.46F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.24F, 17.44F, 0.0F), r(0.0625F, 0.24F, 17.44F, 0.0F), r(0.125F, 0.24F, 17.44F, 0.0F),
            r(0.1875F, 0.24F, 17.44F, 0.0F), r(0.25F, 0.24F, 17.44F, 0.0F), r(0.3125F, 0.24F, 17.44F, 0.0F),
            r(0.375F, 0.24F, 17.44F, 0.0F), r(0.4375F, 0.24F, 17.44F, 0.0F), r(0.5F, 0.24F, 17.44F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -2.01F, 0.03F, -1.94F), p(0.0625F, -2.01F, 0.03F, -1.94F), p(0.125F, -2.01F, 0.03F, -1.94F),
            p(0.1875F, -2.01F, 0.03F, -1.94F), p(0.25F, -2.01F, 0.03F, -1.94F), p(0.3125F, -2.01F, 0.03F, -1.94F),
            p(0.375F, -2.01F, 0.03F, -1.94F), p(0.4375F, -2.01F, 0.03F, -1.94F), p(0.5F, -2.01F, 0.03F, -1.94F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 4.8F), r(0.0625F, 0.0F, 0.0F, 3.9F), r(0.125F, 0.0F, 0.0F, 2.1F),
            r(0.1875F, 0.0F, 0.0F, 0.3F), r(0.25F, 0.0F, 0.0F, 0.9F), r(0.3125F, 0.0F, 0.0F, 2.4F),
            r(0.375F, 0.0F, 0.0F, 4.2F), r(0.4375F, 0.0F, 0.0F, 6.0F), r(0.5F, 0.0F, 0.0F, 4.8F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -4.0F, 0.0F, -1.0F), p(0.0625F, -4.0F, 0.0F, -1.0F), p(0.125F, -4.0F, 0.0F, -1.0F),
            p(0.1875F, -4.0F, 0.0F, -1.0F), p(0.25F, -4.0F, 0.0F, -1.0F), p(0.3125F, -4.0F, 0.0F, -1.0F),
            p(0.375F, -4.0F, 0.0F, -1.0F), p(0.4375F, -4.0F, 0.0F, -1.0F), p(0.5F, -4.0F, 0.0F, -1.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 2.99F, -67.78F, 0.0F), r(0.0625F, 2.99F, -67.78F, 0.0F), r(0.125F, 2.99F, -67.78F, 0.0F),
            r(0.1875F, 2.99F, -67.78F, 0.0F), r(0.25F, 2.99F, -67.78F, 0.0F), r(0.3125F, 2.99F, -67.78F, 0.0F),
            r(0.375F, 2.99F, -67.78F, 0.0F), r(0.4375F, 2.99F, -67.78F, 0.0F), r(0.5F, 2.99F, -67.78F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -1.22F, 0.55F, -1.46F), p(0.0625F, -1.22F, 0.55F, -1.46F), p(0.125F, -1.22F, 0.55F, -1.46F),
            p(0.1875F, -1.22F, 0.55F, -1.46F), p(0.25F, -1.22F, 0.55F, -1.46F), p(0.3125F, -1.22F, 0.55F, -1.46F),
            p(0.375F, -1.22F, 0.55F, -1.46F), p(0.4375F, -1.22F, 0.55F, -1.46F), p(0.5F, -1.22F, 0.55F, -1.46F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -2.66F, 0.0F, 11.02F), r(0.0625F, -2.66F, 0.0F, 11.02F), r(0.125F, -2.66F, 0.0F, 11.02F),
            r(0.1875F, -2.66F, 0.0F, 11.02F), r(0.25F, -2.66F, 0.0F, 11.02F), r(0.3125F, -2.66F, 0.0F, 11.02F),
            r(0.375F, -2.66F, 0.0F, 11.02F), r(0.4375F, -2.66F, 0.0F, 11.02F), r(0.5F, -2.66F, 0.0F, 11.02F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -0.08F, 0.42F, 1.11F), p(0.0625F, -0.08F, 0.42F, 1.11F), p(0.125F, -0.08F, 0.42F, 1.11F),
            p(0.1875F, -0.08F, 0.42F, 1.11F), p(0.25F, -0.08F, 0.42F, 1.11F), p(0.3125F, -0.08F, 0.42F, 1.11F),
            p(0.375F, -0.08F, 0.42F, 1.11F), p(0.4375F, -0.08F, 0.42F, 1.11F), p(0.5F, -0.08F, 0.42F, 1.11F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 1.0F, 1.0F), p(0.0625F, 0.0F, 1.0F, 1.0F), p(0.125F, 0.0F, 1.0F, 1.0F),
            p(0.1875F, 0.0F, 1.0F, 1.0F), p(0.25F, 0.0F, 1.0F, 1.0F), p(0.3125F, 0.0F, 1.0F, 1.0F),
            p(0.375F, 0.0F, 1.0F, 1.0F), p(0.4375F, 0.0F, 1.0F, 1.0F), p(0.5F, 0.0F, 1.0F, 1.0F)))
        .addAnimation("earR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -38.0F, 0.0F, 0.0F), r(0.0625F, -38.0F, 0.0F, 0.0F), r(0.125F, -38.0F, 0.0F, 0.0F),
            r(0.1875F, -38.0F, 0.0F, 0.0F), r(0.25F, -38.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -38.0F, 0.0F, 0.0F), r(0.4375F, -38.0F, 0.0F, 0.0F), r(0.5F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("earL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -38.0F, 0.0F, 0.0F), r(0.0625F, -38.0F, 0.0F, 0.0F), r(0.125F, -38.0F, 0.0F, 0.0F),
            r(0.1875F, -38.0F, 0.0F, 0.0F), r(0.25F, -38.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -38.0F, 0.0F, 0.0F), r(0.4375F, -38.0F, 0.0F, 0.0F), r(0.5F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -55.0F, 0.0F, 0.0F), r(0.0625F, -29.0F, 0.0F, 0.0F), r(0.125F, -1.0F, 0.0F, 0.0F),
            r(0.1875F, 21.0F, 0.0F, 0.0F), r(0.25F, 5.0F, 0.0F, 0.0F), r(0.3125F, -40.0F, 0.0F, 0.0F),
            r(0.375F, -72.0F, 0.0F, 0.0F), r(0.4375F, -74.0F, 0.0F, 0.0F), r(0.5F, -55.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 13.0F, 0.0F, 0.0F), r(0.0625F, 5.0F, 0.0F, 0.0F), r(0.125F, 0.0F, 0.0F, 0.0F),
            r(0.1875F, 9.0F, 0.0F, 0.0F), r(0.25F, 82.0F, 0.0F, 0.0F), r(0.3125F, 113.0F, 0.0F, 0.0F),
            r(0.375F, 95.0F, 0.0F, 0.0F), r(0.4375F, 52.0F, 0.0F, 0.0F), r(0.5F, 13.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 18.0F, 0.0F, 0.0F), r(0.0625F, 27.0F, 0.0F, 0.0F), r(0.125F, -2.0F, 0.0F, 0.0F),
            r(0.1875F, -15.0F, 0.0F, 0.0F), r(0.25F, -19.0F, 0.0F, 0.0F), r(0.3125F, -7.0F, 0.0F, 0.0F),
            r(0.375F, 20.0F, 0.0F, 0.0F), r(0.4375F, 27.0F, 0.0F, 0.0F), r(0.5F, 18.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -26.0F, 0.0F, 0.0F), r(0.0625F, 5.0F, 0.0F, 0.0F), r(0.125F, 27.0F, 0.0F, 0.0F),
            r(0.1875F, 3.0F, 0.0F, 0.0F), r(0.25F, -45.0F, 0.0F, 0.0F), r(0.3125F, -78.0F, 0.0F, 0.0F),
            r(0.375F, -80.0F, 0.0F, 0.0F), r(0.4375F, -51.0F, 0.0F, 0.0F), r(0.5F, -26.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 5.0F, 0.0F, 0.0F), r(0.0625F, 0.0F, 0.0F, 0.0F), r(0.125F, 9.0F, 0.0F, 0.0F),
            r(0.1875F, 82.0F, 0.0F, 0.0F), r(0.25F, 113.0F, 0.0F, 0.0F), r(0.3125F, 95.0F, 0.0F, 0.0F),
            r(0.375F, 52.0F, 0.0F, 0.0F), r(0.4375F, 13.0F, 0.0F, 0.0F), r(0.5F, 5.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 27.0F, 0.0F, 0.0F), r(0.0625F, -2.0F, 0.0F, 0.0F), r(0.125F, -15.0F, 0.0F, 0.0F),
            r(0.1875F, -19.0F, 0.0F, 0.0F), r(0.25F, -7.0F, 0.0F, 0.0F), r(0.3125F, 20.0F, 0.0F, 0.0F),
            r(0.375F, 27.0F, 0.0F, 0.0F), r(0.4375F, 18.0F, 0.0F, 0.0F), r(0.5F, 27.0F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 77.0F, 0.0F, 0.0F), r(0.0625F, 58.0F, 0.0F, 0.0F), r(0.125F, 20.0F, 0.0F, 0.0F),
            r(0.1875F, -15.0F, 0.0F, 0.0F), r(0.25F, -24.0F, 0.0F, 0.0F), r(0.3125F, 16.0F, 0.0F, 0.0F),
            r(0.375F, 50.0F, 0.0F, 0.0F), r(0.4375F, 78.0F, 0.0F, 0.0F), r(0.5F, 77.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -46.0F, 0.0F, 0.0F), r(0.0625F, -91.0F, 0.0F, 0.0F), r(0.125F, -84.0F, 0.0F, 0.0F),
            r(0.1875F, -46.0F, 0.0F, 0.0F), r(0.25F, -10.0F, 0.0F, 0.0F), r(0.3125F, -6.0F, 0.0F, 0.0F),
            r(0.375F, -5.0F, 0.0F, 0.0F), r(0.4375F, -11.0F, 0.0F, 0.0F), r(0.5F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 35.0F, 0.0F, 0.0F), r(0.0625F, 56.0F, 0.0F, 0.0F), r(0.125F, 31.0F, 0.0F, 0.0F),
            r(0.1875F, 11.0F, 0.0F, 0.0F), r(0.25F, 27.0F, 0.0F, 0.0F), r(0.3125F, -12.0F, 0.0F, 0.0F),
            r(0.375F, -23.0F, 0.0F, 0.0F), r(0.4375F, -10.0F, 0.0F, 0.0F), r(0.5F, 35.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 61.0F, 0.0F, 0.0F), r(0.0625F, 26.0F, 0.0F, 0.0F), r(0.125F, -9.0F, 0.0F, 0.0F),
            r(0.1875F, -26.0F, 0.0F, 0.0F), r(0.25F, 11.0F, 0.0F, 0.0F), r(0.3125F, 44.0F, 0.0F, 0.0F),
            r(0.375F, 72.0F, 0.0F, 0.0F), r(0.4375F, 81.0F, 0.0F, 0.0F), r(0.5F, 61.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -91.0F, 0.0F, 0.0F), r(0.0625F, -84.0F, 0.0F, 0.0F), r(0.125F, -46.0F, 0.0F, 0.0F),
            r(0.1875F, -10.0F, 0.0F, 0.0F), r(0.25F, -6.0F, 0.0F, 0.0F), r(0.3125F, -5.0F, 0.0F, 0.0F),
            r(0.375F, -11.0F, 0.0F, 0.0F), r(0.4375F, -46.0F, 0.0F, 0.0F), r(0.5F, -91.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 56.0F, 0.0F, 0.0F), r(0.0625F, 31.0F, 0.0F, 0.0F), r(0.125F, 11.0F, 0.0F, 0.0F),
            r(0.1875F, 27.0F, 0.0F, 0.0F), r(0.25F, -12.0F, 0.0F, 0.0F), r(0.3125F, -23.0F, 0.0F, 0.0F),
            r(0.375F, -10.0F, 0.0F, 0.0F), r(0.4375F, 35.0F, 0.0F, 0.0F), r(0.5F, 56.0F, 0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition REAR = AnimationDefinition.Builder.withLength(1.4F)
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -8.0F, 0.0F, 0.0F), r(0.52F, -29.0F, 0.0F, 0.0F),
            r(0.8F, -41.0F, 0.0F, 0.0F), r(1.0F, -45.0F, 0.0F, 0.0F), r(1.15F, -43.0F, 0.0F, 0.0F),
            r(1.28F, -28.0F, 0.0F, 0.0F), r(1.4F, -6.0F, 0.0F, 0.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, 1.65F, 0.0F), p(0.52F, 0.0F, 5.57F, 0.0F),
            p(0.8F, 0.0F, 7.38F, 0.0F), p(1.0F, 0.0F, 7.9F, 0.0F), p(1.15F, 0.0F, 7.65F, 0.0F),
            p(1.28F, 0.0F, 5.4F, 0.0F), p(1.4F, 0.0F, 2.0F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -6.0F, 0.0F, 0.0F), r(0.52F, -13.0F, 0.0F, 0.0F),
            r(0.8F, -3.0F, 0.0F, 0.0F), r(1.0F, 9.0F, 0.0F, 0.0F), r(1.15F, 18.0F, 0.0F, 0.0F),
            r(1.28F, 25.0F, 0.0F, 0.0F), r(1.4F, 33.2F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 4.2F, 0.0F, 0.0F), r(0.52F, 9.1F, 0.0F, 0.0F),
            r(0.8F, 2.1F, 0.0F, 0.0F), r(1.0F, -6.3F, 0.0F, 0.0F), r(1.15F, -12.6F, 0.0F, 0.0F),
            r(1.28F, -17.5F, 0.0F, 0.0F), r(1.4F, -18.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 30.0F, 0.0F, 0.0F), r(1.0F, 33.0F, 0.0F, 0.0F), r(1.15F, 37.0F, 0.0F, 0.0F),
            r(1.28F, 39.0F, 0.0F, 0.0F), r(1.4F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -3.6F, 0.0F, 0.0F), r(0.52F, -9.45F, 0.0F, 0.0F),
            r(0.8F, -13.5F, 0.0F, 0.0F), r(1.0F, -14.85F, 0.0F, 0.0F), r(1.15F, -16.65F, 0.0F, 0.0F),
            r(1.28F, -17.55F, 0.0F, 0.0F), r(1.4F, -17.46F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 30.0F, 0.0F, 0.0F), r(1.0F, 33.0F, 0.0F, 0.0F), r(1.15F, 37.0F, 0.0F, 0.0F),
            r(1.28F, 39.0F, 0.0F, 0.0F), r(1.4F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -4.8F, 0.0F, 0.0F), r(0.52F, -12.6F, 0.0F, 0.0F),
            r(0.8F, -18.0F, 0.0F, 0.0F), r(1.0F, -19.8F, 0.0F, 0.0F), r(1.15F, -22.2F, 0.0F, 0.0F),
            r(1.28F, -23.4F, 0.0F, 0.0F), r(1.4F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 3.2F, 0.0F, 0.0F), r(0.52F, 8.4F, 0.0F, 0.0F),
            r(0.8F, 12.0F, 0.0F, 0.0F), r(1.0F, 13.2F, 0.0F, 0.0F), r(1.15F, 14.8F, 0.0F, 0.0F),
            r(1.28F, 15.6F, 0.0F, 0.0F), r(1.4F, 15.52F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 29.0F, 0.0F, 0.0F),
            r(0.8F, 41.0F, 0.0F, 0.0F), r(1.0F, 45.0F, 0.0F, 0.0F), r(1.15F, 43.0F, 0.0F, 0.0F),
            r(1.28F, 28.0F, 0.0F, 0.0F), r(1.4F, 77.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, 35.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -8.0F, 0.0F, 0.0F), r(0.52F, -38.0F, 0.0F, 0.0F),
            r(0.8F, -52.0F, 0.0F, 0.0F), r(1.0F, -37.0F, 0.0F, 0.0F), r(1.15F, -50.0F, 0.0F, 0.0F),
            r(1.28F, -57.0F, 0.0F, 0.0F), r(1.4F, -55.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 42.0F, 0.0F, 0.0F), r(0.52F, 97.0F, 0.0F, 0.0F),
            r(0.8F, 108.0F, 0.0F, 0.0F), r(1.0F, 92.0F, 0.0F, 0.0F), r(1.15F, 94.0F, 0.0F, 0.0F),
            r(1.28F, 66.0F, 0.0F, 0.0F), r(1.4F, 13.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 11.0F, 0.0F, 0.0F), r(0.52F, 7.0F, 0.0F, 0.0F),
            r(0.8F, 22.0F, 0.0F, 0.0F), r(1.0F, 27.0F, 0.0F, 0.0F), r(1.15F, 36.0F, 0.0F, 0.0F),
            r(1.28F, 56.0F, 0.0F, 0.0F), r(1.4F, 18.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 29.0F, 0.0F, 0.0F),
            r(0.8F, 41.0F, 0.0F, 0.0F), r(1.0F, 45.0F, 0.0F, 0.0F), r(1.15F, 43.0F, 0.0F, 0.0F),
            r(1.28F, 28.0F, 0.0F, 0.0F), r(1.4F, 61.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -91.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, 56.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -22.0F, 0.0F, 0.0F), r(0.52F, -52.0F, 0.0F, 0.0F),
            r(0.8F, -66.0F, 0.0F, 0.0F), r(1.0F, -51.0F, 0.0F, 0.0F), r(1.15F, -64.0F, 0.0F, 0.0F),
            r(1.28F, -71.0F, 0.0F, 0.0F), r(1.4F, -26.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 42.0F, 0.0F, 0.0F), r(0.52F, 97.0F, 0.0F, 0.0F),
            r(0.8F, 108.0F, 0.0F, 0.0F), r(1.0F, 92.0F, 0.0F, 0.0F), r(1.15F, 94.0F, 0.0F, 0.0F),
            r(1.28F, 66.0F, 0.0F, 0.0F), r(1.4F, 5.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 25.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 36.0F, 0.0F, 0.0F), r(1.0F, 41.0F, 0.0F, 0.0F), r(1.15F, 50.0F, 0.0F, 0.0F),
            r(1.28F, 70.0F, 0.0F, 0.0F), r(1.4F, 27.0F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 6.4F, 0.0F, 1.5F), r(0.52F, 23.2F, 0.0F, 3.0F),
            r(0.8F, 32.8F, 0.0F, 4.5F), r(1.0F, 36.0F, 0.0F, 6.0F), r(1.15F, 34.4F, 0.0F, 7.5F),
            r(1.28F, 22.4F, 0.0F, 9.0F), r(1.4F, 21.8F, 0.0F, 10.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 3.0F, -1.0F),
            r(0.8F, 0.0F, 6.0F, -2.0F), r(1.0F, 0.0F, 9.0F, -3.0F), r(1.15F, 0.0F, 12.0F, -4.0F),
            r(1.28F, 0.0F, 15.0F, -5.0F), r(1.4F, 0.0F, 12.0F, -5.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, -2.0F, -2.4F, -1.0F),
            r(0.8F, -4.0F, -4.8F, -2.0F), r(1.0F, -6.0F, -7.2F, -3.0F), r(1.15F, -8.0F, -9.6F, -4.0F),
            r(1.28F, -10.0F, -12.0F, -5.0F), r(1.4F, -18.28F, -10.0F, -5.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -5.86F, 0.0F, 3.54F), r(0.52F, -22.76F, 0.0F, 13.17F),
            r(0.8F, -20.56F, 0.0F, 24.83F), r(1.0F, -18.91F, 0.0F, 32.72F), r(1.15F, -18.82F, 0.0F, 42.18F),
            r(1.28F, -22.9F, 0.0F, 28.03F), r(1.4F, -24.49F, 0.0F, 9.69F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, -0.0F, 0.0F), p(0.52F, -0.2F, -0.12F, 0.37F),
            p(0.8F, -0.38F, -0.25F, 0.73F), p(1.0F, -0.53F, -0.38F, 1.1F), p(1.15F, -0.67F, -0.51F, 1.46F),
            p(1.28F, -0.78F, -0.63F, 1.81F), p(1.4F, -0.87F, -0.64F, 1.46F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -6.73F, 3.25F, 0.0F), r(0.52F, -16.18F, 8.5F, 0.0F),
            r(0.8F, -29.95F, 14.44F, 0.0F), r(1.0F, -38.62F, 17.71F, 0.0F), r(1.15F, -45.42F, 22.8F, 0.0F),
            r(1.28F, -29.87F, 17.76F, 0.0F), r(1.4F, 0.24F, 17.44F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, -0.49F, 0.13F, -0.8F), p(0.52F, -1.72F, 0.84F, -2.79F),
            p(0.8F, -2.97F, 1.93F, -2.12F), p(1.0F, -3.69F, 2.73F, -1.52F), p(1.15F, -4.31F, 3.83F, -1.15F),
            p(1.28F, -3.57F, 1.94F, -1.36F), p(1.4F, -2.01F, 0.03F, -1.94F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 9.0F), r(0.52F, 0.0F, 0.0F, 26.0F),
            r(0.8F, 0.0F, 0.0F, 41.0F), r(1.0F, 0.0F, 0.0F, 53.0F), r(1.15F, 0.0F, 0.0F, 61.0F),
            r(1.28F, 0.0F, 0.0F, 43.0F), r(1.4F, 0.0F, 0.0F, 4.8F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, -1.0F, 1.0F, -1.0F), p(0.52F, -3.0F, 3.0F, -3.0F),
            p(0.8F, -5.0F, 6.0F, -2.0F), p(1.0F, -6.0F, 8.0F, -1.0F), p(1.15F, -7.0F, 10.0F, 0.0F),
            p(1.28F, -6.0F, 6.0F, -1.0F), p(1.4F, -4.0F, 0.0F, -1.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 2.08F, -32.73F, 0.0F), r(0.52F, 2.37F, -42.4F, 0.0F),
            r(0.8F, 2.12F, -52.11F, 0.0F), r(1.0F, 1.37F, -61.26F, 0.0F), r(1.15F, 0.19F, -69.45F, 0.0F),
            r(1.28F, -1.33F, -76.5F, 0.0F), r(1.4F, 2.99F, -67.78F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, -0.0F, 0.0F), p(0.52F, -0.22F, 0.12F, -0.37F),
            p(0.8F, -0.46F, 0.24F, -0.73F), p(1.0F, -0.72F, 0.35F, -1.1F), p(1.15F, -1.01F, 0.45F, -1.46F),
            p(1.28F, -1.31F, 0.54F, -1.81F), p(1.4F, -1.22F, 0.55F, -1.46F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -3.88F, 0.0F, 23.87F), r(0.52F, -4.22F, 0.0F, 20.54F),
            r(0.8F, -4.6F, 0.0F, 16.43F), r(1.0F, -5.0F, 0.0F, 11.45F), r(1.15F, -5.38F, 0.0F, 5.51F),
            r(1.28F, -5.7F, 0.0F, -1.43F), r(1.4F, -2.66F, 0.0F, 11.02F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.9F, -0.09F, 1.16F), p(0.52F, 0.83F, 0.02F, 1.17F),
            p(0.8F, 0.74F, 0.14F, 1.19F), p(1.0F, 0.63F, 0.28F, 1.2F), p(1.15F, 0.5F, 0.44F, 1.21F),
            p(1.28F, 0.34F, 0.61F, 1.22F), p(1.4F, -0.08F, 0.42F, 1.11F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, 1.0F, 1.0F, 1.0F), p(0.52F, 1.0F, 1.0F, 1.0F),
            p(0.8F, 1.0F, 1.0F, 1.0F), p(1.0F, 1.0F, 1.0F, 1.0F), p(1.15F, 1.0F, 1.0F, 1.0F),
            p(1.28F, 1.0F, 1.0F, 1.0F), p(1.4F, 0.0F, 1.0F, 1.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, -0.0F, 0.0F), p(0.52F, 0.0F, -0.0F, 0.0F),
            p(0.8F, 0.0F, -0.0F, 0.0F), p(1.0F, 0.0F, -0.0F, 0.0F), p(1.15F, 0.0F, -0.0F, 0.0F),
            p(1.28F, 0.0F, -0.0F, 0.0F), p(1.4F, -1.6F, -0.0F, 0.0F)))
        .addAnimation("earR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("earL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -38.0F, 0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition RIDE_LEFT = AnimationDefinition.Builder.withLength(0.5F).looping()
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -6.0F, 0.0F, 0.0F), r(0.0625F, -3.0F, 0.0F, 0.0F), r(0.125F, 3.0F, 0.0F, 0.0F),
            r(0.1875F, 9.0F, 0.0F, 0.0F), r(0.25F, 7.0F, 0.0F, 0.0F), r(0.3125F, 2.0F, 0.0F, 0.0F),
            r(0.375F, -4.0F, 0.0F, 0.0F), r(0.4375F, -10.0F, 0.0F, 0.0F), r(0.5F, -6.0F, 0.0F, 0.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 2.0F, 0.0F), p(0.0625F, 0.0F, -0.0F, 0.0F), p(0.125F, 0.0F, 0.46F, 0.0F),
            p(0.1875F, 0.0F, -0.58F, 0.0F), p(0.25F, 0.0F, 1.0F, 0.0F), p(0.3125F, 0.0F, 2.0F, 0.0F),
            p(0.375F, 0.0F, -1.0F, 0.0F), p(0.4375F, 0.0F, -0.0F, 0.0F), p(0.5F, 0.0F, 2.0F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 33.2F, 0.0F, 0.0F), r(0.0625F, 31.1F, 0.0F, 0.0F), r(0.125F, 26.9F, 0.0F, 0.0F),
            r(0.1875F, 22.7F, 0.0F, 0.0F), r(0.25F, 24.1F, 0.0F, 0.0F), r(0.3125F, 27.6F, 0.0F, 0.0F),
            r(0.375F, 31.8F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 33.2F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -18.0F, 0.0F, 0.0F), r(0.0625F, -18.0F, 0.0F, 0.0F), r(0.125F, -18.0F, 0.0F, 0.0F),
            r(0.1875F, -18.0F, 0.0F, 0.0F), r(0.25F, -18.0F, 0.0F, 0.0F), r(0.3125F, -18.0F, 0.0F, 0.0F),
            r(0.375F, -18.0F, 0.0F, 0.0F), r(0.4375F, -18.0F, 0.0F, 0.0F), r(0.5F, -18.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 38.8F, 0.0F, 0.0F), r(0.0625F, 40.9F, 0.0F, 0.0F), r(0.125F, 45.1F, 0.0F, 0.0F),
            r(0.1875F, 49.3F, 0.0F, 0.0F), r(0.25F, 47.9F, 0.0F, 0.0F), r(0.3125F, 44.4F, 0.0F, 0.0F),
            r(0.375F, 40.2F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -17.46F, 0.0F, 0.0F), r(0.0625F, -18.4F, 0.0F, 0.0F), r(0.125F, -20.3F, 0.0F, 0.0F),
            r(0.1875F, -22.18F, 0.0F, 0.0F), r(0.25F, -21.56F, 0.0F, 0.0F), r(0.3125F, -19.98F, 0.0F, 0.0F),
            r(0.375F, -18.09F, 0.0F, 0.0F), r(0.4375F, -16.2F, 0.0F, 0.0F), r(0.5F, -17.46F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 38.8F, 0.0F, 0.0F), r(0.0625F, 40.9F, 0.0F, 0.0F), r(0.125F, 45.1F, 0.0F, 0.0F),
            r(0.1875F, 49.3F, 0.0F, 0.0F), r(0.25F, 47.9F, 0.0F, 0.0F), r(0.3125F, 44.4F, 0.0F, 0.0F),
            r(0.375F, 40.2F, 0.0F, 0.0F), r(0.4375F, 36.0F, 0.0F, 0.0F), r(0.5F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -46.0F, 0.0F, 0.0F), r(0.0625F, -43.0F, 0.0F, 0.0F), r(0.125F, -37.0F, 0.0F, 0.0F),
            r(0.1875F, -31.0F, 0.0F, 0.0F), r(0.25F, -33.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -44.0F, 0.0F, 0.0F), r(0.4375F, -50.0F, 0.0F, 0.0F), r(0.5F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 15.52F, 0.0F, 0.0F), r(0.0625F, 16.36F, 0.0F, 0.0F), r(0.125F, 18.04F, 0.0F, 0.0F),
            r(0.1875F, 19.72F, 0.0F, 0.0F), r(0.25F, 19.16F, 0.0F, 0.0F), r(0.3125F, 17.76F, 0.0F, 0.0F),
            r(0.375F, 16.08F, 0.0F, 0.0F), r(0.4375F, 14.4F, 0.0F, 0.0F), r(0.5F, 15.52F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 21.8F, 0.0F, -10.0F), r(0.0625F, 19.4F, 0.0F, -10.0F), r(0.125F, 14.6F, 0.0F, -10.0F),
            r(0.1875F, 9.8F, 0.0F, -10.0F), r(0.25F, 11.4F, 0.0F, -10.0F), r(0.3125F, 15.4F, 0.0F, -10.0F),
            r(0.375F, 20.2F, 0.0F, -10.0F), r(0.4375F, 25.0F, 0.0F, -10.0F), r(0.5F, 21.8F, 0.0F, -10.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 1.6F, -0.0F, 0.0F), p(0.0625F, 1.6F, 1.0F, 0.0F), p(0.125F, 1.6F, 1.0F, 0.0F),
            p(0.1875F, 1.6F, -0.0F, 0.0F), p(0.25F, 1.6F, 0.6F, 0.0F), p(0.3125F, 1.6F, 1.7F, 0.0F),
            p(0.375F, 1.6F, 1.3F, 0.0F), p(0.4375F, 1.6F, -0.0F, 0.0F), p(0.5F, 1.6F, -0.0F, 0.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, -73.0F, 5.0F), r(0.0625F, 0.0F, -73.0F, 5.0F), r(0.125F, 0.0F, -73.0F, 5.0F),
            r(0.1875F, 0.0F, -73.0F, 5.0F), r(0.25F, 0.0F, -73.0F, 5.0F), r(0.3125F, 0.0F, -73.0F, 5.0F),
            r(0.375F, 0.0F, -73.0F, 5.0F), r(0.4375F, 0.0F, -73.0F, 5.0F), r(0.5F, 0.0F, -73.0F, 5.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -18.28F, 52.0F, 5.0F), r(0.0625F, -17.14F, 52.0F, 5.0F), r(0.125F, -14.86F, 52.0F, 5.0F),
            r(0.1875F, -12.58F, 52.0F, 5.0F), r(0.25F, -13.34F, 52.0F, 5.0F), r(0.3125F, -15.24F, 52.0F, 5.0F),
            r(0.375F, -17.52F, 52.0F, 5.0F), r(0.4375F, -19.8F, 52.0F, 5.0F), r(0.5F, -18.28F, 52.0F, 5.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -17.43F, 0.0F, -77.48F), r(0.0625F, -17.43F, 0.0F, -77.48F), r(0.125F, -17.43F, 0.0F, -77.48F),
            r(0.1875F, -17.43F, 0.0F, -77.48F), r(0.25F, -17.43F, 0.0F, -77.48F), r(0.3125F, -17.43F, 0.0F, -77.48F),
            r(0.375F, -17.43F, 0.0F, -77.48F), r(0.4375F, -17.43F, 0.0F, -77.48F), r(0.5F, -17.43F, 0.0F, -77.48F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 6.01F, 0.13F, -6.69F), p(0.0625F, 6.01F, 0.13F, -6.69F), p(0.125F, 6.01F, 0.13F, -6.69F),
            p(0.1875F, 6.01F, 0.13F, -6.69F), p(0.25F, 6.01F, 0.13F, -6.69F), p(0.3125F, 6.01F, 0.13F, -6.69F),
            p(0.375F, 6.01F, 0.13F, -6.69F), p(0.4375F, 6.01F, 0.13F, -6.69F), p(0.5F, 6.01F, 0.13F, -6.69F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -34.6F, -67.91F, 0.0F), r(0.0625F, -34.6F, -67.91F, 0.0F), r(0.125F, -34.6F, -67.91F, 0.0F),
            r(0.1875F, -34.6F, -67.91F, 0.0F), r(0.25F, -34.6F, -67.91F, 0.0F), r(0.3125F, -34.6F, -67.91F, 0.0F),
            r(0.375F, -34.6F, -67.91F, 0.0F), r(0.4375F, -34.6F, -67.91F, 0.0F), r(0.5F, -34.6F, -67.91F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 15.79F, 1.28F, -9.11F), p(0.0625F, 15.79F, 1.28F, -9.11F), p(0.125F, 15.79F, 1.28F, -9.11F),
            p(0.1875F, 15.79F, 1.28F, -9.11F), p(0.25F, 15.79F, 1.28F, -9.11F), p(0.3125F, 15.79F, 1.28F, -9.11F),
            p(0.375F, 15.79F, 1.28F, -9.11F), p(0.4375F, 15.79F, 1.28F, -9.11F), p(0.5F, 15.79F, 1.28F, -9.11F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 263.2F), r(0.0625F, 0.0F, 0.0F, 264.1F), r(0.125F, 0.0F, 0.0F, 265.9F),
            r(0.1875F, 0.0F, 0.0F, 267.7F), r(0.25F, 0.0F, 0.0F, 267.1F), r(0.3125F, 0.0F, 0.0F, 265.6F),
            r(0.375F, 0.0F, 0.0F, 263.8F), r(0.4375F, 0.0F, 0.0F, 262.0F), r(0.5F, 0.0F, 0.0F, 263.2F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 24.0F, 6.0F, -7.0F), p(0.0625F, 24.0F, 6.0F, -7.0F), p(0.125F, 24.0F, 6.0F, -7.0F),
            p(0.1875F, 24.0F, 6.0F, -7.0F), p(0.25F, 24.0F, 6.0F, -7.0F), p(0.3125F, 24.0F, 6.0F, -7.0F),
            p(0.375F, 24.0F, 6.0F, -7.0F), p(0.4375F, 24.0F, 6.0F, -7.0F), p(0.5F, 24.0F, 6.0F, -7.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -44.3F, 14.92F, 0.0F), r(0.0625F, -44.3F, 14.92F, 0.0F), r(0.125F, -44.3F, 14.92F, 0.0F),
            r(0.1875F, -44.3F, 14.92F, 0.0F), r(0.25F, -44.3F, 14.92F, 0.0F), r(0.3125F, -44.3F, 14.92F, 0.0F),
            r(0.375F, -44.3F, 14.92F, 0.0F), r(0.4375F, -44.3F, 14.92F, 0.0F), r(0.5F, -44.3F, 14.92F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -3.92F, -0.22F, 6.69F), p(0.0625F, -3.92F, -0.22F, 6.69F), p(0.125F, -3.92F, -0.22F, 6.69F),
            p(0.1875F, -3.92F, -0.22F, 6.69F), p(0.25F, -3.92F, -0.22F, 6.69F), p(0.3125F, -3.92F, -0.22F, 6.69F),
            p(0.375F, -3.92F, -0.22F, 6.69F), p(0.4375F, -3.92F, -0.22F, 6.69F), p(0.5F, -3.92F, -0.22F, 6.69F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 8.82F, 0.0F, -76.32F), r(0.0625F, 8.82F, 0.0F, -76.32F), r(0.125F, 8.82F, 0.0F, -76.32F),
            r(0.1875F, 8.82F, 0.0F, -76.32F), r(0.25F, 8.82F, 0.0F, -76.32F), r(0.3125F, 8.82F, 0.0F, -76.32F),
            r(0.375F, 8.82F, 0.0F, -76.32F), r(0.4375F, 8.82F, 0.0F, -76.32F), r(0.5F, 8.82F, 0.0F, -76.32F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, -3.62F, 3.42F, 1.29F), p(0.0625F, -3.62F, 3.42F, 1.29F), p(0.125F, -3.62F, 3.42F, 1.29F),
            p(0.1875F, -3.62F, 3.42F, 1.29F), p(0.25F, -3.62F, 3.42F, 1.29F), p(0.3125F, -3.62F, 3.42F, 1.29F),
            p(0.375F, -3.62F, 3.42F, 1.29F), p(0.4375F, -3.62F, 3.42F, 1.29F), p(0.5F, -3.62F, 3.42F, 1.29F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 1.0F, 1.0F), p(0.0625F, 0.0F, 1.0F, 1.0F), p(0.125F, 0.0F, 1.0F, 1.0F),
            p(0.1875F, 0.0F, 1.0F, 1.0F), p(0.25F, 0.0F, 1.0F, 1.0F), p(0.3125F, 0.0F, 1.0F, 1.0F),
            p(0.375F, 0.0F, 1.0F, 1.0F), p(0.4375F, 0.0F, 1.0F, 1.0F), p(0.5F, 0.0F, 1.0F, 1.0F)))
        .addAnimation("earR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -38.0F, 0.0F, 0.0F), r(0.0625F, -38.0F, 0.0F, 0.0F), r(0.125F, -38.0F, 0.0F, 0.0F),
            r(0.1875F, -38.0F, 0.0F, 0.0F), r(0.25F, -38.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -38.0F, 0.0F, 0.0F), r(0.4375F, -38.0F, 0.0F, 0.0F), r(0.5F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("earL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -38.0F, 0.0F, 0.0F), r(0.0625F, -38.0F, 0.0F, 0.0F), r(0.125F, -38.0F, 0.0F, 0.0F),
            r(0.1875F, -38.0F, 0.0F, 0.0F), r(0.25F, -38.0F, 0.0F, 0.0F), r(0.3125F, -38.0F, 0.0F, 0.0F),
            r(0.375F, -38.0F, 0.0F, 0.0F), r(0.4375F, -38.0F, 0.0F, 0.0F), r(0.5F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -55.0F, 0.0F, 0.0F), r(0.0625F, -29.0F, 0.0F, 0.0F), r(0.125F, -1.0F, 0.0F, 0.0F),
            r(0.1875F, 21.0F, 0.0F, 0.0F), r(0.25F, 5.0F, 0.0F, 0.0F), r(0.3125F, -40.0F, 0.0F, 0.0F),
            r(0.375F, -72.0F, 0.0F, 0.0F), r(0.4375F, -74.0F, 0.0F, 0.0F), r(0.5F, -55.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 13.0F, 0.0F, 0.0F), r(0.0625F, 5.0F, 0.0F, 0.0F), r(0.125F, 0.0F, 0.0F, 0.0F),
            r(0.1875F, 9.0F, 0.0F, 0.0F), r(0.25F, 82.0F, 0.0F, 0.0F), r(0.3125F, 113.0F, 0.0F, 0.0F),
            r(0.375F, 95.0F, 0.0F, 0.0F), r(0.4375F, 52.0F, 0.0F, 0.0F), r(0.5F, 13.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 18.0F, 0.0F, 0.0F), r(0.0625F, 27.0F, 0.0F, 0.0F), r(0.125F, -2.0F, 0.0F, 0.0F),
            r(0.1875F, -15.0F, 0.0F, 0.0F), r(0.25F, -19.0F, 0.0F, 0.0F), r(0.3125F, -7.0F, 0.0F, 0.0F),
            r(0.375F, 20.0F, 0.0F, 0.0F), r(0.4375F, 27.0F, 0.0F, 0.0F), r(0.5F, 18.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -26.0F, 0.0F, 0.0F), r(0.0625F, 5.0F, 0.0F, 0.0F), r(0.125F, 27.0F, 0.0F, 0.0F),
            r(0.1875F, 3.0F, 0.0F, 0.0F), r(0.25F, -45.0F, 0.0F, 0.0F), r(0.3125F, -78.0F, 0.0F, 0.0F),
            r(0.375F, -80.0F, 0.0F, 0.0F), r(0.4375F, -51.0F, 0.0F, 0.0F), r(0.5F, -26.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 5.0F, 0.0F, 0.0F), r(0.0625F, 0.0F, 0.0F, 0.0F), r(0.125F, 9.0F, 0.0F, 0.0F),
            r(0.1875F, 82.0F, 0.0F, 0.0F), r(0.25F, 113.0F, 0.0F, 0.0F), r(0.3125F, 95.0F, 0.0F, 0.0F),
            r(0.375F, 52.0F, 0.0F, 0.0F), r(0.4375F, 13.0F, 0.0F, 0.0F), r(0.5F, 5.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 27.0F, 0.0F, 0.0F), r(0.0625F, -2.0F, 0.0F, 0.0F), r(0.125F, -15.0F, 0.0F, 0.0F),
            r(0.1875F, -19.0F, 0.0F, 0.0F), r(0.25F, -7.0F, 0.0F, 0.0F), r(0.3125F, 20.0F, 0.0F, 0.0F),
            r(0.375F, 27.0F, 0.0F, 0.0F), r(0.4375F, 18.0F, 0.0F, 0.0F), r(0.5F, 27.0F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 77.0F, 0.0F, 0.0F), r(0.0625F, 58.0F, 0.0F, 0.0F), r(0.125F, 20.0F, 0.0F, 0.0F),
            r(0.1875F, -15.0F, 0.0F, 0.0F), r(0.25F, -24.0F, 0.0F, 0.0F), r(0.3125F, 16.0F, 0.0F, 0.0F),
            r(0.375F, 50.0F, 0.0F, 0.0F), r(0.4375F, 78.0F, 0.0F, 0.0F), r(0.5F, 77.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -46.0F, 0.0F, 0.0F), r(0.0625F, -91.0F, 0.0F, 0.0F), r(0.125F, -84.0F, 0.0F, 0.0F),
            r(0.1875F, -46.0F, 0.0F, 0.0F), r(0.25F, -10.0F, 0.0F, 0.0F), r(0.3125F, -6.0F, 0.0F, 0.0F),
            r(0.375F, -5.0F, 0.0F, 0.0F), r(0.4375F, -11.0F, 0.0F, 0.0F), r(0.5F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 35.0F, 0.0F, 0.0F), r(0.0625F, 56.0F, 0.0F, 0.0F), r(0.125F, 31.0F, 0.0F, 0.0F),
            r(0.1875F, 11.0F, 0.0F, 0.0F), r(0.25F, 27.0F, 0.0F, 0.0F), r(0.3125F, -12.0F, 0.0F, 0.0F),
            r(0.375F, -23.0F, 0.0F, 0.0F), r(0.4375F, -10.0F, 0.0F, 0.0F), r(0.5F, 35.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 61.0F, 0.0F, 0.0F), r(0.0625F, 26.0F, 0.0F, 0.0F), r(0.125F, -9.0F, 0.0F, 0.0F),
            r(0.1875F, -26.0F, 0.0F, 0.0F), r(0.25F, 11.0F, 0.0F, 0.0F), r(0.3125F, 44.0F, 0.0F, 0.0F),
            r(0.375F, 72.0F, 0.0F, 0.0F), r(0.4375F, 81.0F, 0.0F, 0.0F), r(0.5F, 61.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -91.0F, 0.0F, 0.0F), r(0.0625F, -84.0F, 0.0F, 0.0F), r(0.125F, -46.0F, 0.0F, 0.0F),
            r(0.1875F, -10.0F, 0.0F, 0.0F), r(0.25F, -6.0F, 0.0F, 0.0F), r(0.3125F, -5.0F, 0.0F, 0.0F),
            r(0.375F, -11.0F, 0.0F, 0.0F), r(0.4375F, -46.0F, 0.0F, 0.0F), r(0.5F, -91.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 56.0F, 0.0F, 0.0F), r(0.0625F, 31.0F, 0.0F, 0.0F), r(0.125F, 11.0F, 0.0F, 0.0F),
            r(0.1875F, 27.0F, 0.0F, 0.0F), r(0.25F, -12.0F, 0.0F, 0.0F), r(0.3125F, -23.0F, 0.0F, 0.0F),
            r(0.375F, -10.0F, 0.0F, 0.0F), r(0.4375F, 35.0F, 0.0F, 0.0F), r(0.5F, 56.0F, 0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition REAR_LEFT = AnimationDefinition.Builder.withLength(1.4F)
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -8.0F, 0.0F, 0.0F), r(0.52F, -29.0F, 0.0F, 0.0F),
            r(0.8F, -41.0F, 0.0F, 0.0F), r(1.0F, -45.0F, 0.0F, 0.0F), r(1.15F, -43.0F, 0.0F, 0.0F),
            r(1.28F, -28.0F, 0.0F, 0.0F), r(1.4F, -6.0F, 0.0F, 0.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, 1.65F, 0.0F), p(0.52F, 0.0F, 5.57F, 0.0F),
            p(0.8F, 0.0F, 7.38F, 0.0F), p(1.0F, 0.0F, 7.9F, 0.0F), p(1.15F, 0.0F, 7.65F, 0.0F),
            p(1.28F, 0.0F, 5.4F, 0.0F), p(1.4F, 0.0F, 2.0F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -6.0F, 0.0F, 0.0F), r(0.52F, -9.0F, 0.0F, 0.0F),
            r(0.8F, 11.0F, 0.0F, 0.0F), r(1.0F, 28.0F, 0.0F, 0.0F), r(1.15F, 36.0F, 0.0F, 0.0F),
            r(1.28F, 35.0F, 0.0F, 0.0F), r(1.4F, 33.2F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 4.2F, 0.0F, 0.0F), r(0.52F, 9.1F, 0.0F, 0.0F),
            r(0.8F, 2.1F, 0.0F, 0.0F), r(1.0F, -6.3F, 0.0F, 0.0F), r(1.15F, -12.6F, 0.0F, 0.0F),
            r(1.28F, -17.5F, 0.0F, 0.0F), r(1.4F, -18.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 30.0F, 0.0F, 0.0F), r(1.0F, 33.0F, 0.0F, 0.0F), r(1.15F, 37.0F, 0.0F, 0.0F),
            r(1.28F, 39.0F, 0.0F, 0.0F), r(1.4F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -3.6F, 0.0F, 0.0F), r(0.52F, -9.45F, 0.0F, 0.0F),
            r(0.8F, -13.5F, 0.0F, 0.0F), r(1.0F, -14.85F, 0.0F, 0.0F), r(1.15F, -16.65F, 0.0F, 0.0F),
            r(1.28F, -17.55F, 0.0F, 0.0F), r(1.4F, -17.46F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 30.0F, 0.0F, 0.0F), r(1.0F, 33.0F, 0.0F, 0.0F), r(1.15F, 37.0F, 0.0F, 0.0F),
            r(1.28F, 39.0F, 0.0F, 0.0F), r(1.4F, 38.8F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -4.8F, 0.0F, 0.0F), r(0.52F, -12.6F, 0.0F, 0.0F),
            r(0.8F, -18.0F, 0.0F, 0.0F), r(1.0F, -19.8F, 0.0F, 0.0F), r(1.15F, -22.2F, 0.0F, 0.0F),
            r(1.28F, -23.4F, 0.0F, 0.0F), r(1.4F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 3.2F, 0.0F, 0.0F), r(0.52F, 8.4F, 0.0F, 0.0F),
            r(0.8F, 12.0F, 0.0F, 0.0F), r(1.0F, 13.2F, 0.0F, 0.0F), r(1.15F, 14.8F, 0.0F, 0.0F),
            r(1.28F, 15.6F, 0.0F, 0.0F), r(1.4F, 15.52F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 29.0F, 0.0F, 0.0F),
            r(0.8F, 41.0F, 0.0F, 0.0F), r(1.0F, 45.0F, 0.0F, 0.0F), r(1.15F, 43.0F, 0.0F, 0.0F),
            r(1.28F, 28.0F, 0.0F, 0.0F), r(1.4F, 77.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -46.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, 35.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -8.0F, 0.0F, 0.0F), r(0.52F, -38.0F, 0.0F, 0.0F),
            r(0.8F, -52.0F, 0.0F, 0.0F), r(1.0F, -37.0F, 0.0F, 0.0F), r(1.15F, -50.0F, 0.0F, 0.0F),
            r(1.28F, -57.0F, 0.0F, 0.0F), r(1.4F, -55.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 42.0F, 0.0F, 0.0F), r(0.52F, 97.0F, 0.0F, 0.0F),
            r(0.8F, 108.0F, 0.0F, 0.0F), r(1.0F, 92.0F, 0.0F, 0.0F), r(1.15F, 94.0F, 0.0F, 0.0F),
            r(1.28F, 66.0F, 0.0F, 0.0F), r(1.4F, 13.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 11.0F, 0.0F, 0.0F), r(0.52F, 7.0F, 0.0F, 0.0F),
            r(0.8F, 22.0F, 0.0F, 0.0F), r(1.0F, 27.0F, 0.0F, 0.0F), r(1.15F, 36.0F, 0.0F, 0.0F),
            r(1.28F, 56.0F, 0.0F, 0.0F), r(1.4F, 18.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 8.0F, 0.0F, 0.0F), r(0.52F, 29.0F, 0.0F, 0.0F),
            r(0.8F, 41.0F, 0.0F, 0.0F), r(1.0F, 45.0F, 0.0F, 0.0F), r(1.15F, 43.0F, 0.0F, 0.0F),
            r(1.28F, 28.0F, 0.0F, 0.0F), r(1.4F, 61.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -91.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, 56.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -22.0F, 0.0F, 0.0F), r(0.52F, -52.0F, 0.0F, 0.0F),
            r(0.8F, -66.0F, 0.0F, 0.0F), r(1.0F, -51.0F, 0.0F, 0.0F), r(1.15F, -64.0F, 0.0F, 0.0F),
            r(1.28F, -71.0F, 0.0F, 0.0F), r(1.4F, -26.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 42.0F, 0.0F, 0.0F), r(0.52F, 97.0F, 0.0F, 0.0F),
            r(0.8F, 108.0F, 0.0F, 0.0F), r(1.0F, 92.0F, 0.0F, 0.0F), r(1.15F, 94.0F, 0.0F, 0.0F),
            r(1.28F, 66.0F, 0.0F, 0.0F), r(1.4F, 5.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 25.0F, 0.0F, 0.0F), r(0.52F, 21.0F, 0.0F, 0.0F),
            r(0.8F, 36.0F, 0.0F, 0.0F), r(1.0F, 41.0F, 0.0F, 0.0F), r(1.15F, 50.0F, 0.0F, 0.0F),
            r(1.28F, 70.0F, 0.0F, 0.0F), r(1.4F, 27.0F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 6.4F, 0.0F, -1.5F), r(0.52F, 23.2F, 0.0F, -3.0F),
            r(0.8F, 32.8F, 0.0F, -4.5F), r(1.0F, 36.0F, 0.0F, -6.0F), r(1.15F, 34.4F, 0.0F, -7.5F),
            r(1.28F, 22.4F, 0.0F, -9.0F), r(1.4F, 21.8F, 0.0F, -10.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, -6.0F, 0.0F), r(0.52F, 0.0F, -23.0F, 1.0F),
            r(0.8F, 0.0F, -42.0F, 2.0F), r(1.0F, 0.0F, -55.0F, 3.0F), r(1.15F, 0.0F, -63.0F, 4.0F),
            r(1.28F, 0.0F, -67.0F, 5.0F), r(1.4F, 0.0F, -73.0F, 5.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 4.8F, 0.0F), r(0.52F, -2.0F, 18.4F, 1.0F),
            r(0.8F, -4.0F, 33.6F, 2.0F), r(1.0F, -6.0F, 44.0F, 3.0F), r(1.15F, -8.0F, 50.4F, 4.0F),
            r(1.28F, -10.0F, 53.6F, 5.0F), r(1.4F, -18.28F, 52.0F, 5.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -4.43F, 0.0F, 6.52F), r(0.52F, -36.03F, 0.0F, 11.38F),
            r(0.8F, -48.93F, 0.0F, -29.49F), r(1.0F, -7.38F, 0.0F, -74.2F), r(1.15F, -18.42F, 0.0F, -92.38F),
            r(1.28F, -17.18F, 0.0F, -92.64F), r(1.4F, -17.43F, 0.0F, -77.48F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.04F, -0.0F, -0.73F), p(0.52F, 0.77F, 0.11F, -2.74F),
            p(0.8F, 2.22F, 0.17F, -4.68F), p(1.0F, 3.62F, 0.19F, -5.73F), p(1.15F, 4.67F, 0.19F, -6.24F),
            p(1.28F, 5.32F, 0.19F, -6.44F), p(1.4F, 6.01F, 0.13F, -6.69F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -19.43F, 0.27F, 0.0F), r(0.52F, -58.0F, -35.64F, 0.0F),
            r(0.8F, -78.01F, -54.1F, 0.0F), r(1.0F, -59.81F, -53.07F, 0.0F), r(1.15F, -22.1F, -82.55F, 0.0F),
            r(1.28F, -36.3F, -74.05F, 0.0F), r(1.4F, -34.6F, -67.91F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, -0.77F, 0.39F, -1.34F), p(0.52F, -0.25F, 1.26F, -7.67F),
            p(0.8F, 6.04F, 0.24F, -11.21F), p(1.0F, 13.05F, 1.06F, -6.75F), p(1.15F, 15.66F, 3.02F, -8.79F),
            p(1.28F, 16.34F, 3.05F, -8.82F), p(1.4F, 15.79F, 1.28F, -9.11F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 42.0F), r(0.52F, 0.0F, 0.0F, 98.0F),
            r(0.8F, 0.0F, 0.0F, 136.0F), r(1.0F, 0.0F, 0.0F, 177.0F), r(1.15F, 0.0F, 0.0F, 201.0F),
            r(1.28F, 0.0F, 0.0F, 218.0F), r(1.4F, 0.0F, 0.0F, 263.2F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, -1.0F, 3.0F, -2.0F), p(0.52F, 4.0F, 9.0F, -7.0F),
            p(0.8F, 11.0F, 10.0F, -8.0F), p(1.0F, 19.0F, 9.0F, -5.0F), p(1.15F, 25.0F, 6.0F, -5.0F),
            p(1.28F, 25.0F, 8.0F, -6.0F), p(1.4F, 24.0F, 6.0F, -7.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -0.62F, -19.17F, 0.0F), r(0.52F, -12.5F, 2.37F, 0.0F),
            r(0.8F, -33.09F, 14.63F, 0.0F), r(1.0F, -42.75F, 16.33F, 0.0F), r(1.15F, -43.75F, 14.33F, 0.0F),
            r(1.28F, -44.21F, 13.63F, 0.0F), r(1.4F, -44.3F, 14.92F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, -0.04F, -0.0F, 0.73F), p(0.52F, -0.35F, -0.11F, 2.74F),
            p(0.8F, -1.38F, -0.19F, 4.68F), p(1.0F, -2.36F, -0.23F, 5.73F), p(1.15F, -2.99F, -0.25F, 6.24F),
            p(1.28F, -3.23F, -0.28F, 6.44F), p(1.4F, -3.92F, -0.22F, 6.69F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -4.73F, 0.0F, 19.62F), r(0.52F, -6.55F, 0.0F, -5.96F),
            r(0.8F, 2.82F, 0.0F, -59.37F), r(1.0F, 9.81F, 0.0F, -72.68F), r(1.15F, 9.54F, 0.0F, -76.89F),
            r(1.28F, 9.38F, 0.0F, -78.48F), r(1.4F, 8.82F, 0.0F, -76.32F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.76F, 0.03F, 1.19F), p(0.52F, 0.16F, 0.65F, 1.25F),
            p(0.8F, -1.35F, 2.51F, 0.86F), p(1.0F, -2.34F, 3.42F, 0.81F), p(1.15F, -2.66F, 3.4F, 1.06F),
            p(1.28F, -2.77F, 3.39F, 1.16F), p(1.4F, -3.62F, 3.42F, 1.29F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, 1.0F, 1.0F, 1.0F), p(0.52F, 1.0F, 1.0F, 1.0F),
            p(0.8F, 1.0F, 1.0F, 1.0F), p(1.0F, 1.0F, 1.0F, 1.0F), p(1.15F, 1.0F, 1.0F, 1.0F),
            p(1.28F, 1.0F, 1.0F, 1.0F), p(1.4F, 0.0F, 1.0F, 1.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, -0.0F, 0.0F), p(0.52F, 0.0F, -0.0F, 0.0F),
            p(0.8F, 0.0F, -0.0F, 0.0F), p(1.0F, 0.0F, -0.0F, 0.0F), p(1.15F, 0.0F, -0.0F, 0.0F),
            p(1.28F, 0.0F, -0.0F, 0.0F), p(1.4F, 1.6F, -0.0F, 0.0F)))
        .addAnimation("earR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -38.0F, 0.0F, 0.0F)))
        .addAnimation("earL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 0.0F), r(0.52F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.15F, 0.0F, 0.0F, 0.0F),
            r(1.28F, 0.0F, 0.0F, 0.0F), r(1.4F, -38.0F, 0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition SALUTE = AnimationDefinition.Builder.withLength(2.1F)
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 4.8F, 0.0F, 0.0F), r(0.56F, 11.2F, 0.0F, 0.0F),
            r(0.83F, 17.6F, 0.0F, 0.0F), r(1.14F, 20.8F, 0.0F, 0.0F), r(1.43F, 24.0F, 0.0F, 0.0F),
            r(1.68F, 14.4F, 0.0F, 0.0F), r(1.88F, 4.8F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.96F, 0.0F, 0.0F), r(0.56F, 2.24F, 0.0F, 0.0F),
            r(0.83F, 3.52F, 0.0F, 0.0F), r(1.14F, 4.16F, 0.0F, 0.0F), r(1.43F, 4.8F, 0.0F, 0.0F),
            r(1.68F, 2.88F, 0.0F, 0.0F), r(1.88F, 0.96F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 1.26F, 0.0F, 0.0F), r(0.56F, 2.94F, 0.0F, 0.0F),
            r(0.83F, 4.62F, 0.0F, 0.0F), r(1.14F, 5.46F, 0.0F, 0.0F), r(1.43F, 6.3F, 0.0F, 0.0F),
            r(1.68F, 3.78F, 0.0F, 0.0F), r(1.88F, 1.26F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -0.57F, 0.0F, 0.0F), r(0.56F, -1.32F, 0.0F, 0.0F),
            r(0.83F, -2.08F, 0.0F, 0.0F), r(1.14F, -2.46F, 0.0F, 0.0F), r(1.43F, -2.84F, 0.0F, 0.0F),
            r(1.68F, -1.7F, 0.0F, 0.0F), r(1.88F, -0.57F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 1.26F, 0.0F, 0.0F), r(0.56F, 2.94F, 0.0F, 0.0F),
            r(0.83F, 4.62F, 0.0F, 0.0F), r(1.14F, 5.46F, 0.0F, 0.0F), r(1.43F, 6.3F, 0.0F, 0.0F),
            r(1.68F, 3.78F, 0.0F, 0.0F), r(1.88F, 1.26F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -0.76F, 0.0F, 0.0F), r(0.56F, -1.76F, 0.0F, 0.0F),
            r(0.83F, -2.77F, 0.0F, 0.0F), r(1.14F, -3.28F, 0.0F, 0.0F), r(1.43F, -3.78F, 0.0F, 0.0F),
            r(1.68F, -2.27F, 0.0F, 0.0F), r(1.88F, -0.76F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.5F, 0.0F, 0.0F), r(0.56F, 1.18F, 0.0F, 0.0F),
            r(0.83F, 1.85F, 0.0F, 0.0F), r(1.14F, 2.18F, 0.0F, 0.0F), r(1.43F, 2.52F, 0.0F, 0.0F),
            r(1.68F, 1.51F, 0.0F, 0.0F), r(1.88F, 0.5F, 0.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, -6.0F, 0.0F), r(0.56F, 0.0F, -20.0F, 0.0F),
            r(0.83F, 0.0F, -31.0F, 0.0F), r(1.14F, 0.0F, -33.0F, 0.0F), r(1.43F, 0.0F, -35.0F, 0.0F),
            r(1.68F, 0.0F, -16.0F, 0.0F), r(1.88F, 0.0F, -3.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -1.38F, 6.0F, 0.0F), r(0.56F, -3.22F, 20.0F, 0.0F),
            r(0.83F, -5.06F, 31.0F, 0.0F), r(1.14F, -5.98F, 33.0F, 0.0F), r(1.43F, -6.9F, 35.0F, 0.0F),
            r(1.68F, -4.14F, 16.0F, 0.0F), r(1.88F, -1.38F, 3.0F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -5.71F, 0.0F, 5.07F), r(0.56F, -37.43F, 0.0F, 15.6F),
            r(0.83F, -65.44F, 0.0F, -65.87F), r(1.14F, -61.47F, 0.0F, -84.74F), r(1.43F, -62.28F, 0.0F, -88.47F),
            r(1.68F, -14.28F, 0.0F, 5.76F), r(1.88F, -5.96F, 0.0F, 5.75F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, 0.04F, -0.0F, -0.73F), p(0.56F, 0.42F, -0.0F, -2.39F),
            p(0.83F, 1.0F, -0.0F, -3.61F), p(1.14F, 1.13F, -0.0F, -3.81F), p(1.43F, 1.27F, -0.0F, -4.02F),
            p(1.68F, 0.27F, -0.0F, -1.93F), p(1.88F, 0.01F, -0.0F, -0.37F), p(2.1F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -13.22F, 1.63F, 0.0F), r(0.56F, -64.01F, -44.2F, 0.0F),
            r(0.83F, -87.63F, -51.71F, 0.0F), r(1.14F, -89.19F, -41.46F, 0.0F), r(1.43F, -92.04F, -39.23F, 0.0F),
            r(1.68F, -50.03F, -28.15F, 0.0F), r(1.88F, -5.4F, 9.67F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, -0.63F, 0.25F, -1.51F), p(0.56F, -0.93F, 1.59F, -7.51F),
            p(0.83F, 7.86F, 2.53F, -11.81F), p(1.14F, 9.51F, 3.43F, -11.66F), p(1.43F, 9.77F, 3.77F, -11.94F),
            p(1.68F, -0.52F, 0.23F, -3.9F), p(1.88F, -0.73F, 0.3F, -1.18F), p(2.1F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 35.0F), r(0.56F, 0.0F, 0.0F, 100.0F),
            r(0.83F, 0.0F, 0.0F, 132.0F), r(1.14F, 0.0F, 0.0F, 133.0F), r(1.43F, 0.0F, 0.0F, 134.0F),
            r(1.68F, 0.0F, 0.0F, 91.0F), r(1.88F, 0.0F, 0.0F, 20.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, -1.0F, 2.0F, -2.0F), p(0.56F, 4.0F, 10.0F, -6.0F),
            p(0.83F, 12.0F, 13.0F, -7.8F), p(1.14F, 13.0F, 14.0F, -7.8F), p(1.43F, 13.0F, 14.5F, -7.8F),
            p(1.68F, 3.0F, 7.0F, -4.0F), p(1.88F, -2.0F, 1.0F, -1.0F), p(2.1F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -4.81F, 7.96F, 0.0F), r(0.56F, -19.13F, 18.52F, 0.0F),
            r(0.83F, -36.79F, 25.44F, 0.0F), r(1.14F, -37.18F, 24.91F, 0.0F), r(1.43F, -37.57F, 24.36F, 0.0F),
            r(1.68F, -14.45F, 16.04F, 0.0F), r(1.88F, -2.31F, 4.41F, 0.0F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, -0.04F, -0.0F, 0.73F), p(0.56F, -0.42F, -0.0F, 2.39F),
            p(0.83F, -1.0F, -0.0F, 3.61F), p(1.14F, -1.13F, -0.0F, 3.81F), p(1.43F, -1.27F, -0.0F, 4.02F),
            p(1.68F, -0.27F, -0.0F, 1.93F), p(1.88F, -0.01F, -0.0F, 0.37F), p(2.1F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -0.02F, 0.0F, -7.09F), r(0.56F, 3.06F, 0.0F, -32.66F),
            r(0.83F, 14.42F, 0.0F, -55.77F), r(1.14F, 14.03F, 0.0F, -56.6F), r(1.43F, 13.66F, 0.0F, -57.46F),
            r(1.68F, 1.39F, 0.0F, -24.2F), r(1.88F, -0.06F, 0.0F, -3.24F), r(2.1F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, -0.2F, 0.25F, 0.0F), p(0.56F, -0.98F, 1.3F, -0.15F),
            p(0.83F, -2.16F, 3.03F, -0.76F), p(1.14F, -2.22F, 3.03F, -0.66F), p(1.43F, -2.29F, 3.03F, -0.55F),
            p(1.68F, -0.7F, 0.91F, -0.07F), p(1.88F, -0.09F, 0.12F, 0.0F), p(2.1F, 0.0F, -0.0F, 0.0F)))
        .build();

    public static final AnimationDefinition POINT = AnimationDefinition.Builder.withLength(2.3F)
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 9.8F, 0.0F, 0.0F), r(0.46F, 14.0F, 0.0F, 0.0F),
            r(0.68F, 20.6F, 0.0F, 0.0F), r(1.12F, 21.2F, 0.0F, 0.0F), r(1.66F, 21.8F, 0.0F, 0.0F),
            r(1.87F, 15.8F, 0.0F, 0.0F), r(2.1F, 10.4F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -0.9F, 15.0F, 0.0F), r(0.46F, -3.0F, 15.0F, 0.0F),
            r(0.68F, -6.3F, 15.0F, 0.0F), r(1.12F, -6.6F, 15.0F, 0.0F), r(1.66F, -6.9F, 15.0F, 0.0F),
            r(1.87F, -3.9F, 15.0F, 0.0F), r(2.1F, -1.2F, 15.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 1.8F, 0.0F, 0.0F), r(0.46F, 6.0F, 0.0F, 0.0F),
            r(0.68F, 12.6F, 0.0F, 0.0F), r(1.12F, 13.2F, 0.0F, 0.0F), r(1.66F, 13.8F, 0.0F, 0.0F),
            r(1.87F, 7.8F, 0.0F, 0.0F), r(2.1F, 2.4F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -0.81F, 0.0F, 0.0F), r(0.46F, -2.7F, 0.0F, 0.0F),
            r(0.68F, -5.67F, 0.0F, 0.0F), r(1.12F, -5.94F, 0.0F, 0.0F), r(1.66F, -6.21F, 0.0F, 0.0F),
            r(1.87F, -3.51F, 0.0F, 0.0F), r(2.1F, -1.08F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 1.8F, 0.0F, 0.0F), r(0.46F, 6.0F, 0.0F, 0.0F),
            r(0.68F, 12.6F, 0.0F, 0.0F), r(1.12F, 13.2F, 0.0F, 0.0F), r(1.66F, 13.8F, 0.0F, 0.0F),
            r(1.87F, 7.8F, 0.0F, 0.0F), r(2.1F, 2.4F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -1.08F, 0.0F, 0.0F), r(0.46F, -3.6F, 0.0F, 0.0F),
            r(0.68F, -7.56F, 0.0F, 0.0F), r(1.12F, -7.92F, 0.0F, 0.0F), r(1.66F, -8.28F, 0.0F, 0.0F),
            r(1.87F, -4.68F, 0.0F, 0.0F), r(2.1F, -1.44F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.72F, 0.0F, 0.0F), r(0.46F, 2.4F, 0.0F, 0.0F),
            r(0.68F, 5.04F, 0.0F, 0.0F), r(1.12F, 5.28F, 0.0F, 0.0F), r(1.66F, 5.52F, 0.0F, 0.0F),
            r(1.87F, 3.12F, 0.0F, 0.0F), r(2.1F, 0.96F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 3.0F, 0.0F), r(0.46F, 0.0F, 10.0F, 0.0F),
            r(0.68F, 0.0F, 21.0F, 0.0F), r(1.12F, 0.0F, 22.0F, 0.0F), r(1.66F, 0.0F, 23.0F, 0.0F),
            r(1.87F, 0.0F, 13.0F, 0.0F), r(2.1F, 0.0F, 4.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.57F, -8.0F, 0.0F), r(0.46F, 1.9F, -15.0F, 0.0F),
            r(0.68F, 3.99F, -26.0F, 0.0F), r(1.12F, 4.18F, -27.0F, 0.0F), r(1.66F, 4.37F, -28.0F, 0.0F),
            r(1.87F, 2.47F, -18.0F, 0.0F), r(2.1F, 0.76F, -9.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 24.03F, 0.0F, 0.3F), r(0.46F, 19.48F, 0.0F, 0.87F),
            r(0.68F, 11.43F, 0.0F, 2.05F), r(1.12F, 10.66F, 0.0F, 2.18F), r(1.66F, 9.88F, 0.0F, 2.32F),
            r(1.87F, 17.37F, 0.0F, 1.15F), r(2.1F, 23.41F, 0.0F, 0.38F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.01F, -0.0F, 0.37F), p(0.46F, 0.11F, -0.0F, 1.22F),
            p(0.68F, 0.46F, -0.0F, 2.51F), p(1.12F, 0.51F, -0.0F, 2.62F), p(1.66F, 0.56F, -0.0F, 2.74F),
            p(1.87F, 0.18F, -0.0F, 1.57F), p(2.1F, 0.02F, -0.0F, 0.49F), p(2.3F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 10.65F, 19.07F, 0.0F), r(0.46F, 8.18F, 16.35F, 0.0F),
            r(0.68F, 4.87F, 14.52F, 0.0F), r(1.12F, 4.63F, 14.49F, 0.0F), r(1.66F, 4.4F, 14.48F, 0.0F),
            r(1.87F, 7.18F, 15.56F, 0.0F), r(2.1F, 10.29F, 18.6F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.74F, 1.28F, 3.35F), p(0.46F, 0.59F, 1.0F, 3.69F),
            p(0.68F, 0.53F, 0.6F, 4.01F), p(1.12F, 0.53F, 0.58F, 4.02F), p(1.66F, 0.54F, 0.55F, 4.04F),
            p(1.87F, 0.55F, 0.88F, 3.8F), p(2.1F, 0.71F, 1.24F, 3.41F), p(2.3F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, 0.0F, 0.0F, 2.0F), r(0.46F, 0.0F, 0.0F, 2.0F),
            r(0.68F, 0.0F, 0.0F, 2.0F), r(1.12F, 0.0F, 0.0F, 2.0F), r(1.66F, 0.0F, 0.0F, 2.0F),
            r(1.87F, 0.0F, 0.0F, 2.0F), r(2.1F, 0.0F, 0.0F, 2.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, -1.0F, 0.0F, 5.0F), p(0.46F, -1.0F, 0.0F, 5.0F),
            p(0.68F, -1.0F, 0.0F, 5.0F), p(1.12F, -1.0F, 0.0F, 5.0F), p(1.66F, -1.0F, 0.0F, 5.0F),
            p(1.87F, -1.0F, 0.0F, 5.0F), p(2.1F, -1.0F, 0.0F, 5.0F), p(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -9.75F, -53.75F, 0.0F), r(0.46F, -42.89F, -33.97F, 0.0F),
            r(0.68F, -95.94F, 19.67F, 0.0F), r(1.12F, -91.57F, 23.54F, 0.0F), r(1.66F, -88.4F, 23.36F, 0.0F),
            r(1.87F, -30.19F, -21.42F, 0.0F), r(2.1F, -7.35F, -17.85F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, -0.01F, -0.0F, -0.37F), p(0.46F, -0.11F, -0.0F, -1.22F),
            p(0.68F, -0.46F, -0.0F, -2.51F), p(1.12F, -0.51F, -0.0F, -2.62F), p(1.66F, -0.56F, -0.0F, -2.74F),
            p(1.87F, -0.18F, -0.0F, -1.57F), p(2.1F, -0.02F, -0.0F, -0.49F), p(2.3F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -9.78F, 0.0F, 82.55F), r(0.46F, 20.47F, 0.0F, 100.99F),
            r(0.68F, 7.2F, 0.0F, 136.05F), r(1.12F, 2.32F, 0.0F, 129.08F), r(1.66F, -0.82F, 0.0F, 130.58F),
            r(1.87F, 6.12F, 0.0F, 102.0F), r(2.1F, -8.36F, 0.0F, 38.98F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 2.7F, 0.57F, 1.33F), p(0.46F, 4.85F, 3.85F, -2.39F),
            p(0.68F, -0.89F, 11.03F, -7.32F), p(1.12F, -1.42F, 10.53F, -7.87F), p(1.66F, -1.44F, 10.03F, -7.93F),
            p(1.87F, 3.13F, 2.38F, -3.32F), p(2.1F, 1.32F, 0.41F, -0.7F), p(2.3F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.24F, -83.0F, 0.0F, 0.0F), r(0.46F, -83.0F, 0.0F, 0.0F),
            r(0.68F, -83.0F, 0.0F, 0.0F), r(1.12F, -83.0F, 0.0F, 0.0F), r(1.66F, -83.0F, 0.0F, 0.0F),
            r(1.87F, -83.0F, 0.0F, 0.0F), r(2.1F, -83.0F, 0.0F, 0.0F), r(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.24F, 4.0F, 3.0F, 1.0F), p(0.46F, 5.0F, 10.0F, -1.0F),
            p(0.68F, 2.0F, 16.0F, -7.0F), p(1.12F, 1.0F, 15.0F, -8.0F), p(1.66F, 1.0F, 14.0F, -8.0F),
            p(1.87F, 4.0F, 7.0F, -3.0F), p(2.1F, 2.0F, 2.0F, -1.0F), p(2.3F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.24F, 0.0F, -2.65F, 0.0F), p(0.46F, 0.0F, -2.65F, 0.0F),
            p(0.68F, 0.0F, -2.65F, 0.0F), p(1.12F, 0.0F, -2.65F, 0.0F), p(1.66F, 0.0F, -2.65F, 0.0F),
            p(1.87F, 0.0F, -2.65F, 0.0F), p(2.1F, 0.0F, -2.65F, 0.0F), p(2.3F, 0.0F, -0.0F, 0.0F)))
        .build();

    // Gather for one second, turn through 360 degrees by 2.0, then recover.
    public static final AnimationDefinition WHEEL = AnimationDefinition.Builder.withLength(2.4F)
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 23.0F, 0.0F, 0.0F), r(0.6F, 52.0F, 0.0F, 0.0F),
            r(0.84F, 69.0F, 0.0F, 0.0F), r(1.0F, 76.0F, 0.0F, 0.0F), r(1.14F, 79.0F, 0.0F, 0.0F),
            r(1.28F, 80.0F, 0.0F, 0.0F), r(1.42F, 81.0F, 0.0F, 0.0F), r(1.56F, 80.0F, 0.0F, 0.0F),
            r(1.7F, 79.0F, 0.0F, 0.0F), r(1.85F, 77.0F, 0.0F, 0.0F), r(2.0F, 74.0F, 0.0F, 0.0F),
            r(2.13F, 55.0F, 0.0F, 0.0F), r(2.27F, 25.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -11.96F, 0.0F, 0.0F), r(0.6F, -27.04F, 0.0F, 0.0F),
            r(0.84F, -35.88F, 0.0F, 0.0F), r(1.0F, -39.52F, 0.0F, 0.0F), r(1.14F, -41.08F, 0.0F, 0.0F),
            r(1.28F, -41.6F, 0.0F, 0.0F), r(1.42F, -42.12F, 0.0F, 0.0F), r(1.56F, -41.6F, 0.0F, 0.0F),
            r(1.7F, -41.08F, 0.0F, 0.0F), r(1.85F, -40.04F, 0.0F, 0.0F), r(2.0F, -38.48F, 0.0F, 0.0F),
            r(2.13F, -28.6F, 0.0F, 0.0F), r(2.27F, -13.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 10.58F, -11.04F, 0.0F), r(0.6F, 23.92F, -24.96F, 0.0F),
            r(0.84F, 31.74F, -33.12F, 0.0F), r(1.0F, 34.96F, -36.48F, 0.0F), r(1.14F, 36.34F, -37.92F, 0.0F),
            r(1.28F, 36.8F, -38.4F, 0.0F), r(1.42F, 37.26F, -38.88F, 0.0F), r(1.56F, 36.8F, -38.4F, 0.0F),
            r(1.7F, 36.34F, -37.92F, 0.0F), r(1.85F, 35.42F, -36.96F, 0.0F), r(2.0F, 34.04F, -35.52F, 0.0F),
            r(2.13F, 25.3F, -26.4F, 0.0F), r(2.27F, 11.5F, -12.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -4.76F, 0.0F, 0.0F), r(0.6F, -10.76F, 0.0F, 0.0F),
            r(0.84F, -14.28F, 0.0F, 0.0F), r(1.0F, -15.73F, 0.0F, 0.0F), r(1.14F, -16.35F, 0.0F, 0.0F),
            r(1.28F, -16.56F, 0.0F, 0.0F), r(1.42F, -16.77F, 0.0F, 0.0F), r(1.56F, -16.56F, 0.0F, 0.0F),
            r(1.7F, -16.35F, 0.0F, 0.0F), r(1.85F, -15.94F, 0.0F, 0.0F), r(2.0F, -15.32F, 0.0F, 0.0F),
            r(2.13F, -11.38F, 0.0F, 0.0F), r(2.27F, -5.18F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 10.58F, 0.0F, 0.0F), r(0.6F, 23.92F, 0.0F, 0.0F),
            r(0.84F, 31.74F, 0.0F, 0.0F), r(1.0F, 34.96F, 0.0F, 0.0F), r(1.14F, 36.34F, 0.0F, 0.0F),
            r(1.28F, 36.8F, 0.0F, 0.0F), r(1.42F, 37.26F, 0.0F, 0.0F), r(1.56F, 36.8F, 0.0F, 0.0F),
            r(1.7F, 36.34F, 0.0F, 0.0F), r(1.85F, 35.42F, 0.0F, 0.0F), r(2.0F, 34.04F, 0.0F, 0.0F),
            r(2.13F, 25.3F, 0.0F, 0.0F), r(2.27F, 11.5F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -6.35F, 0.0F, 0.0F), r(0.6F, -14.35F, 0.0F, 0.0F),
            r(0.84F, -19.04F, 0.0F, 0.0F), r(1.0F, -20.98F, 0.0F, 0.0F), r(1.14F, -21.8F, 0.0F, 0.0F),
            r(1.28F, -22.08F, 0.0F, 0.0F), r(1.42F, -22.36F, 0.0F, 0.0F), r(1.56F, -22.08F, 0.0F, 0.0F),
            r(1.7F, -21.8F, 0.0F, 0.0F), r(1.85F, -21.25F, 0.0F, 0.0F), r(2.0F, -20.42F, 0.0F, 0.0F),
            r(2.13F, -15.18F, 0.0F, 0.0F), r(2.27F, -6.9F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 4.23F, 0.0F, 0.0F), r(0.6F, 9.57F, 0.0F, 0.0F),
            r(0.84F, 12.7F, 0.0F, 0.0F), r(1.0F, 13.98F, 0.0F, 0.0F), r(1.14F, 14.54F, 0.0F, 0.0F),
            r(1.28F, 14.72F, 0.0F, 0.0F), r(1.42F, 14.9F, 0.0F, 0.0F), r(1.56F, 14.72F, 0.0F, 0.0F),
            r(1.7F, 14.54F, 0.0F, 0.0F), r(1.85F, 14.17F, 0.0F, 0.0F), r(2.0F, 13.62F, 0.0F, 0.0F),
            r(2.13F, 10.12F, 0.0F, 0.0F), r(2.27F, 4.6F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("turn", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, 0.0F, -21.0F, 0.0F),
            r(1.28F, 0.0F, -76.0F, 0.0F), r(1.42F, 0.0F, -147.0F, 0.0F), r(1.56F, 0.0F, -218.0F, 0.0F),
            r(1.7F, 0.0F, -286.0F, 0.0F), r(1.85F, 0.0F, -338.0F, 0.0F), r(2.0F, 0.0F, -360.0F, 0.0F),
            r(2.13F, 0.0F, -360.0F, 0.0F), r(2.27F, 0.0F, -360.0F, 0.0F), r(2.4F, 0.0F, -360.0F, 0.0F)))
        .addAnimation("chest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, -3.92F, 0.0F), r(0.6F, 0.0F, -13.44F, 0.0F),
            r(0.84F, 0.0F, -15.96F, 0.0F), r(1.0F, 0.0F, -16.24F, 0.0F), r(1.14F, 0.0F, -16.24F, 0.0F),
            r(1.28F, 0.0F, -16.24F, 0.0F), r(1.42F, 0.0F, -16.24F, 0.0F), r(1.56F, 0.0F, -16.24F, 0.0F),
            r(1.7F, 0.0F, -16.24F, 0.0F), r(1.85F, 0.0F, -16.24F, 0.0F), r(2.0F, 0.0F, -16.24F, 0.0F),
            r(2.13F, 0.0F, -14.0F, 0.0F), r(2.27F, 0.0F, -5.6F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 6.02F, 0.0F), r(0.6F, 0.0F, 20.64F, 0.0F),
            r(0.84F, 0.0F, 24.51F, 0.0F), r(1.0F, 0.0F, 24.94F, 0.0F), r(1.14F, 0.0F, 24.94F, 0.0F),
            r(1.28F, 0.0F, 24.94F, 0.0F), r(1.42F, 0.0F, 24.94F, 0.0F), r(1.56F, 0.0F, 24.94F, 0.0F),
            r(1.7F, 0.0F, 24.94F, 0.0F), r(1.85F, 0.0F, 24.94F, 0.0F), r(2.0F, 0.0F, 24.94F, 0.0F),
            r(2.13F, 0.0F, 21.5F, 0.0F), r(2.27F, 0.0F, 8.6F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -13.08F, 0.0F, 7.29F), r(0.6F, -39.69F, 0.0F, -0.03F),
            r(0.84F, -57.03F, 0.0F, -15.73F), r(1.0F, -66.44F, 0.0F, -40.73F), r(1.14F, -66.44F, 0.0F, -40.73F),
            r(1.28F, -66.44F, 0.0F, -40.73F), r(1.42F, -66.44F, 0.0F, -40.73F), r(1.56F, -66.44F, 0.0F, -40.73F),
            r(1.7F, -66.44F, 0.0F, -40.73F), r(1.85F, -66.44F, 0.0F, -40.73F), r(2.0F, -66.44F, 0.0F, -40.73F),
            r(2.13F, -40.48F, 0.0F, -2.06F), r(2.27F, -15.14F, 0.0F, 8.22F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.28F, 0.02F, -0.0F, -0.48F), p(0.6F, 0.19F, -0.0F, -1.63F),
            p(0.84F, 0.27F, -0.0F, -1.92F), p(1.0F, 0.28F, -0.0F, -1.96F), p(1.14F, 0.28F, -0.0F, -1.96F),
            p(1.28F, 0.28F, -0.0F, -1.96F), p(1.42F, 0.28F, -0.0F, -1.96F), p(1.56F, 0.28F, -0.0F, -1.96F),
            p(1.7F, 0.28F, -0.0F, -1.96F), p(1.85F, 0.28F, -0.0F, -1.96F), p(2.0F, 0.28F, -0.0F, -1.96F),
            p(2.13F, 0.21F, -0.0F, -1.69F), p(2.27F, 0.03F, -0.0F, -0.68F), p(2.4F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -19.62F, -1.07F, 0.0F), r(0.6F, -19.05F, -12.65F, 0.0F),
            r(0.84F, -7.86F, -18.14F, 0.0F), r(1.0F, 12.46F, -23.6F, 0.0F), r(1.14F, 12.46F, -23.6F, 0.0F),
            r(1.28F, 12.46F, -23.6F, 0.0F), r(1.42F, 12.46F, -23.6F, 0.0F), r(1.56F, 12.46F, -23.6F, 0.0F),
            r(1.7F, 12.46F, -23.6F, 0.0F), r(1.85F, 12.46F, -23.6F, 0.0F), r(2.0F, 12.46F, -23.6F, 0.0F),
            r(2.13F, -12.41F, -10.67F, 0.0F), r(2.27F, -11.78F, 6.39F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.28F, -0.95F, 0.37F, -2.28F), p(0.6F, 0.46F, 0.45F, -7.03F),
            p(0.84F, 2.71F, 0.97F, -9.33F), p(1.0F, 5.13F, 1.65F, -10.46F), p(1.14F, 5.13F, 1.65F, -10.46F),
            p(1.28F, 5.13F, 1.65F, -10.46F), p(1.42F, 5.13F, 1.65F, -10.46F), p(1.56F, 5.13F, 1.65F, -10.46F),
            p(1.7F, 5.13F, 1.65F, -10.46F), p(1.85F, 5.13F, 1.65F, -10.46F), p(2.0F, 5.13F, 1.65F, -10.46F),
            p(2.13F, 0.73F, 0.36F, -7.2F), p(2.27F, -1.03F, 0.45F, -2.78F), p(2.4F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 18.0F), r(0.6F, 0.0F, 0.0F, 25.0F),
            r(0.84F, 0.0F, 0.0F, 23.0F), r(1.0F, 0.0F, 0.0F, 24.0F), r(1.14F, 0.0F, 0.0F, 24.0F),
            r(1.28F, 0.0F, 0.0F, 24.0F), r(1.42F, 0.0F, 0.0F, 24.0F), r(1.56F, 0.0F, 0.0F, 24.0F),
            r(1.7F, 0.0F, 0.0F, 24.0F), r(1.85F, 0.0F, 0.0F, 24.0F), r(2.0F, 0.0F, 0.0F, 24.0F),
            r(2.13F, 0.0F, 0.0F, 25.0F), r(2.27F, 0.0F, 0.0F, 16.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.28F, -1.0F, 3.0F, -3.0F), p(0.6F, 2.0F, 3.0F, -8.0F),
            p(0.84F, 5.0F, 2.0F, -10.0F), p(1.0F, 8.0F, 0.0F, -10.0F), p(1.14F, 8.0F, 0.0F, -10.0F),
            p(1.28F, 8.0F, 0.0F, -10.0F), p(1.42F, 8.0F, 0.0F, -10.0F), p(1.56F, 8.0F, 0.0F, -10.0F),
            p(1.7F, 8.0F, 0.0F, -10.0F), p(1.85F, 8.0F, 0.0F, -10.0F), p(2.0F, 8.0F, 0.0F, -10.0F),
            p(2.13F, 2.0F, 2.0F, -8.0F), p(2.27F, -2.0F, 2.0F, -3.0F), p(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -21.33F, -117.42F, 0.0F), r(0.6F, -14.86F, -108.92F, 0.0F),
            r(0.84F, -13.44F, -106.12F, 0.0F), r(1.0F, -13.29F, -105.79F, 0.0F), r(1.14F, -13.29F, -105.79F, 0.0F),
            r(1.28F, -13.29F, -105.79F, 0.0F), r(1.42F, -13.29F, -105.79F, 0.0F), r(1.56F, -13.29F, -105.79F, 0.0F),
            r(1.7F, -13.29F, -105.79F, 0.0F), r(1.85F, -13.29F, -105.79F, 0.0F), r(2.0F, -13.29F, -105.79F, 0.0F),
            r(2.13F, -14.54F, -108.32F, 0.0F), r(2.27F, -20.08F, -116.15F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("armL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.28F, -0.02F, -0.0F, 0.48F), p(0.6F, -0.19F, -0.0F, 1.63F),
            p(0.84F, -0.27F, -0.0F, 1.92F), p(1.0F, -0.28F, -0.0F, 1.96F), p(1.14F, -0.28F, -0.0F, 1.96F),
            p(1.28F, -0.28F, -0.0F, 1.96F), p(1.42F, -0.28F, -0.0F, 1.96F), p(1.56F, -0.28F, -0.0F, 1.96F),
            p(1.7F, -0.28F, -0.0F, 1.96F), p(1.85F, -0.28F, -0.0F, 1.96F), p(2.0F, -0.28F, -0.0F, 1.96F),
            p(2.13F, -0.21F, -0.0F, 1.69F), p(2.27F, -0.03F, -0.0F, 0.68F), p(2.4F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, -2.49F, 0.0F, -25.34F), r(0.6F, -6.32F, 0.0F, -19.04F),
            r(0.84F, -7.18F, 0.0F, -18.13F), r(1.0F, -7.28F, 0.0F, -18.06F), r(1.14F, -7.28F, 0.0F, -18.06F),
            r(1.28F, -7.28F, 0.0F, -18.06F), r(1.42F, -7.28F, 0.0F, -18.06F), r(1.56F, -7.28F, 0.0F, -18.06F),
            r(1.7F, -7.28F, 0.0F, -18.06F), r(1.85F, -7.28F, 0.0F, -18.06F), r(2.0F, -7.28F, 0.0F, -18.06F),
            r(2.13F, -6.52F, 0.0F, -18.81F), r(2.27F, -3.24F, 0.0F, -24.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("forearmL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.28F, 2.0F, 1.5F, 7.11F), p(0.6F, 1.9F, 0.94F, 7.24F),
            p(0.84F, 1.85F, 0.83F, 7.27F), p(1.0F, 1.84F, 0.82F, 7.27F), p(1.14F, 1.84F, 0.82F, 7.27F),
            p(1.28F, 1.84F, 0.82F, 7.27F), p(1.42F, 1.84F, 0.82F, 7.27F), p(1.56F, 1.84F, 0.82F, 7.27F),
            p(1.7F, 1.84F, 0.82F, 7.27F), p(1.85F, 1.84F, 0.82F, 7.27F), p(2.0F, 1.84F, 0.82F, 7.27F),
            p(2.13F, 1.88F, 0.92F, 7.25F), p(2.27F, 1.99F, 1.39F, 7.14F), p(2.4F, 0.0F, -0.0F, 0.0F)))
        .addAnimation("fistL", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F), p(0.28F, 3.0F, 1.0F, 7.0F), p(0.6F, 3.0F, 1.0F, 7.0F),
            p(0.84F, 3.0F, 1.0F, 7.0F), p(1.0F, 3.0F, 1.0F, 7.0F), p(1.14F, 3.0F, 1.0F, 7.0F),
            p(1.28F, 3.0F, 1.0F, 7.0F), p(1.42F, 3.0F, 1.0F, 7.0F), p(1.56F, 3.0F, 1.0F, 7.0F),
            p(1.7F, 3.0F, 1.0F, 7.0F), p(1.85F, 3.0F, 1.0F, 7.0F), p(2.0F, 3.0F, 1.0F, 7.0F),
            p(2.13F, 3.0F, 1.0F, 7.0F), p(2.27F, 3.0F, 1.0F, 7.0F), p(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, -14.0F, 0.0F), r(0.6F, 0.0F, -48.0F, 0.0F),
            r(0.84F, 0.0F, -57.0F, 0.0F), r(1.0F, 0.0F, -58.0F, 0.0F), r(1.14F, 0.0F, -58.0F, 0.0F),
            r(1.28F, 0.0F, -58.0F, 0.0F), r(1.42F, 0.0F, -58.0F, 0.0F), r(1.56F, 0.0F, -58.0F, 0.0F),
            r(1.7F, 0.0F, -58.0F, 0.0F), r(1.85F, 0.0F, -58.0F, 0.0F), r(2.0F, 0.0F, -58.0F, 0.0F),
            r(2.13F, 0.0F, -50.0F, 0.0F), r(2.27F, 0.0F, -20.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -12.0F, 0.0F, 0.0F),
            r(1.28F, 12.0F, 0.0F, 0.0F), r(1.42F, -12.0F, 0.0F, 0.0F), r(1.56F, 12.0F, 0.0F, 0.0F),
            r(1.7F, -12.0F, 0.0F, 0.0F), r(1.85F, 12.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, 32.0F, 0.0F, 0.0F),
            r(1.28F, -10.0F, 0.0F, 0.0F), r(1.42F, 32.0F, 0.0F, 0.0F), r(1.56F, -10.0F, 0.0F, 0.0F),
            r(1.7F, 32.0F, 0.0F, 0.0F), r(1.85F, -10.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -4.0F, 0.0F, 0.0F),
            r(1.28F, -2.0F, 0.0F, 0.0F), r(1.42F, -4.0F, 0.0F, 0.0F), r(1.56F, -2.0F, 0.0F, 0.0F),
            r(1.7F, -4.0F, 0.0F, 0.0F), r(1.85F, -2.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, 12.0F, 0.0F, 0.0F),
            r(1.28F, -12.0F, 0.0F, 0.0F), r(1.42F, 12.0F, 0.0F, 0.0F), r(1.56F, -12.0F, 0.0F, 0.0F),
            r(1.7F, 12.0F, 0.0F, 0.0F), r(1.85F, -12.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -10.0F, 0.0F, 0.0F),
            r(1.28F, 32.0F, 0.0F, 0.0F), r(1.42F, -10.0F, 0.0F, 0.0F), r(1.56F, 32.0F, 0.0F, 0.0F),
            r(1.7F, -10.0F, 0.0F, 0.0F), r(1.85F, 32.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -2.0F, 0.0F, 0.0F),
            r(1.28F, -4.0F, 0.0F, 0.0F), r(1.42F, -2.0F, 0.0F, 0.0F), r(1.56F, -4.0F, 0.0F, 0.0F),
            r(1.7F, -2.0F, 0.0F, 0.0F), r(1.85F, -4.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, 12.0F, 0.0F, 0.0F),
            r(1.28F, -12.0F, 0.0F, 0.0F), r(1.42F, 12.0F, 0.0F, 0.0F), r(1.56F, -12.0F, 0.0F, 0.0F),
            r(1.7F, 12.0F, 0.0F, 0.0F), r(1.85F, -12.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -10.0F, 0.0F, 0.0F),
            r(1.28F, 32.0F, 0.0F, 0.0F), r(1.42F, -10.0F, 0.0F, 0.0F), r(1.56F, 32.0F, 0.0F, 0.0F),
            r(1.7F, -10.0F, 0.0F, 0.0F), r(1.85F, 32.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -2.0F, 0.0F, 0.0F),
            r(1.28F, -4.0F, 0.0F, 0.0F), r(1.42F, -2.0F, 0.0F, 0.0F), r(1.56F, -4.0F, 0.0F, 0.0F),
            r(1.7F, -2.0F, 0.0F, 0.0F), r(1.85F, -4.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -12.0F, 0.0F, 0.0F),
            r(1.28F, 12.0F, 0.0F, 0.0F), r(1.42F, -12.0F, 0.0F, 0.0F), r(1.56F, 12.0F, 0.0F, 0.0F),
            r(1.7F, -12.0F, 0.0F, 0.0F), r(1.85F, 12.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, 32.0F, 0.0F, 0.0F),
            r(1.28F, -10.0F, 0.0F, 0.0F), r(1.42F, 32.0F, 0.0F, 0.0F), r(1.56F, -10.0F, 0.0F, 0.0F),
            r(1.7F, 32.0F, 0.0F, 0.0F), r(1.85F, -10.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.28F, 0.0F, 0.0F, 0.0F), r(0.6F, 0.0F, 0.0F, 0.0F),
            r(0.84F, 0.0F, 0.0F, 0.0F), r(1.0F, 0.0F, 0.0F, 0.0F), r(1.14F, -4.0F, 0.0F, 0.0F),
            r(1.28F, -2.0F, 0.0F, 0.0F), r(1.42F, -4.0F, 0.0F, 0.0F), r(1.56F, -2.0F, 0.0F, 0.0F),
            r(1.7F, -4.0F, 0.0F, 0.0F), r(1.85F, -2.0F, 0.0F, 0.0F), r(2.0F, 0.0F, 0.0F, 0.0F),
            r(2.13F, 0.0F, 0.0F, 0.0F), r(2.27F, 0.0F, 0.0F, 0.0F), r(2.4F, 0.0F, 0.0F, 0.0F)))
        .build();

    // The mount hits first. The rider slides clear and the sword tip settles last.
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(2.65F)
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 0.0F, 0.0F, 5.0F),
            r(0.85F, 0.0F, 0.0F, 15.0F), r(1.06F, 0.0F, 0.0F, 32.0F), r(1.24F, 0.0F, 0.0F, 56.0F),
            r(1.4F, 0.0F, 0.0F, 82.0F), r(1.53F, 0.0F, 0.0F, 90.0F), r(1.78F, 0.0F, 0.0F, 90.0F),
            r(2.04F, 0.0F, 0.0F, 90.0F), r(2.33F, 0.0F, 0.0F, 90.0F), r(2.65F, 0.0F, 0.0F, 90.0F)))
        .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, 0.0F, -0.0F, 0.0F), p(0.61F, 0.0F, -0.4F, 0.0F),
            p(0.85F, 0.0F, -1.8F, 0.0F), p(1.06F, 0.0F, -3.9F, 0.0F), p(1.24F, 0.0F, -8.2F, 0.0F),
            p(1.4F, 0.0F, -13.8F, 0.0F), p(1.53F, 0.0F, -16.0F, 0.0F), p(1.78F, 0.0F, -16.0F, 0.0F),
            p(2.04F, 0.0F, -16.0F, 0.0F), p(2.33F, 0.0F, -16.0F, 0.0F), p(2.65F, 0.0F, -16.0F, 0.0F)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -12.0F, 0.0F, 0.0F), r(0.61F, 18.0F, 0.0F, 0.0F),
            r(0.85F, 30.0F, 0.0F, 0.0F), r(1.06F, 35.0F, 0.0F, 0.0F), r(1.24F, 27.0F, 0.0F, 0.0F),
            r(1.4F, 24.0F, 0.0F, 0.0F), r(1.53F, 19.0F, 0.0F, 0.0F), r(1.78F, 16.0F, 0.0F, 0.0F),
            r(2.04F, 19.0F, 0.0F, 0.0F), r(2.33F, 20.0F, 0.0F, 0.0F), r(2.65F, 20.0F, 0.0F, 0.0F)))
        .addAnimation("poll", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 4.8F, 0.0F, 0.0F), r(0.61F, -7.2F, 0.0F, 0.0F),
            r(0.85F, -12.0F, 0.0F, 0.0F), r(1.06F, -14.0F, 0.0F, 0.0F), r(1.24F, -10.8F, 0.0F, 0.0F),
            r(1.4F, -9.6F, 0.0F, 0.0F), r(1.53F, -7.6F, 0.0F, 0.0F), r(1.78F, -6.4F, 0.0F, 0.0F),
            r(2.04F, -7.6F, 0.0F, 0.0F), r(2.33F, -8.0F, 0.0F, 0.0F), r(2.65F, -8.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 15.0F, 0.0F, 0.0F), r(0.61F, 15.0F, 0.0F, 0.0F),
            r(0.85F, 15.0F, 0.0F, 0.0F), r(1.06F, 15.0F, 0.0F, 0.0F), r(1.24F, 15.0F, 0.0F, 0.0F),
            r(1.4F, 15.0F, 0.0F, 0.0F), r(1.53F, 15.0F, 0.0F, 0.0F), r(1.78F, 15.0F, 0.0F, 0.0F),
            r(2.04F, 15.0F, 0.0F, 0.0F), r(2.33F, 15.0F, 0.0F, 0.0F), r(2.65F, 15.0F, 0.0F, 0.0F)))
        .addAnimation("switchTail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -6.75F, 0.0F, 0.0F), r(0.61F, -6.75F, 0.0F, 0.0F),
            r(0.85F, -6.75F, 0.0F, 0.0F), r(1.06F, -6.75F, 0.0F, 0.0F), r(1.24F, -6.75F, 0.0F, 0.0F),
            r(1.4F, -6.75F, 0.0F, 0.0F), r(1.53F, -6.75F, 0.0F, 0.0F), r(1.78F, -6.75F, 0.0F, 0.0F),
            r(2.04F, -6.75F, 0.0F, 0.0F), r(2.33F, -6.75F, 0.0F, 0.0F), r(2.65F, -6.75F, 0.0F, 0.0F)))
        .addAnimation("cape", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 3.1F, 0.0F, 0.0F),
            r(0.85F, 9.3F, 0.0F, 0.0F), r(1.06F, 19.84F, 0.0F, 0.0F), r(1.24F, 34.72F, 0.0F, 0.0F),
            r(1.4F, 50.84F, 0.0F, 0.0F), r(1.53F, 55.8F, 0.0F, 0.0F), r(1.78F, 55.8F, 0.0F, 0.0F),
            r(2.04F, 55.8F, 0.0F, 0.0F), r(2.33F, 55.8F, 0.0F, 0.0F), r(2.65F, 55.8F, 0.0F, 0.0F)))
        .addAnimation("hem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, -1.6F, 0.0F, 0.0F),
            r(0.85F, -4.8F, 0.0F, 0.0F), r(1.06F, -10.24F, 0.0F, 0.0F), r(1.24F, -17.92F, 0.0F, 0.0F),
            r(1.4F, -26.24F, 0.0F, 0.0F), r(1.53F, -28.8F, 0.0F, 0.0F), r(1.78F, -28.8F, 0.0F, 0.0F),
            r(2.04F, -28.8F, 0.0F, 0.0F), r(2.33F, -28.8F, 0.0F, 0.0F), r(2.65F, -28.8F, 0.0F, 0.0F)))
        .addAnimation("crest", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 6.0F, 0.0F, 0.0F), r(0.61F, 6.0F, 0.0F, 0.0F),
            r(0.85F, 6.0F, 0.0F, 0.0F), r(1.06F, 6.0F, 0.0F, 0.0F), r(1.24F, 6.0F, 0.0F, 0.0F),
            r(1.4F, 6.0F, 0.0F, 0.0F), r(1.53F, 6.0F, 0.0F, 0.0F), r(1.78F, 6.0F, 0.0F, 0.0F),
            r(2.04F, 6.0F, 0.0F, 0.0F), r(2.33F, 6.0F, 0.0F, 0.0F), r(2.65F, 6.0F, 0.0F, 0.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, 0.0F, -0.0F, 0.0F), p(0.61F, 0.0F, -0.0F, 0.0F),
            p(0.85F, -0.21F, 1.0F, 0.45F), p(1.06F, -0.85F, 4.0F, 1.8F), p(1.24F, -2.13F, 10.0F, 4.5F),
            p(1.4F, -3.41F, 16.0F, 7.2F), p(1.53F, -4.05F, 19.0F, 8.55F), p(1.78F, -4.26F, 20.0F, 9.0F),
            p(2.04F, -4.26F, 20.0F, 9.0F), p(2.33F, -4.26F, 20.0F, 9.0F), p(2.65F, -4.26F, 20.0F, 9.0F)))
        .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -9.0F, 0.0F, 0.0F), r(0.61F, 12.0F, 0.0F, 0.0F),
            r(0.85F, 21.0F, 0.0F, 0.0F), r(1.06F, 8.0F, 0.0F, 0.0F), r(1.24F, -4.0F, 0.0F, 0.0F),
            r(1.4F, -8.0F, 0.0F, 0.0F), r(1.53F, 0.0F, 0.0F, 0.0F), r(1.78F, 0.0F, 0.0F, 0.0F),
            r(2.04F, 0.0F, 0.0F, 0.0F), r(2.33F, 0.0F, 0.0F, 0.0F), r(2.65F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -9.0F, 0.0F, 0.0F), r(0.61F, 13.0F, 1.15F, 0.0F),
            r(0.85F, 24.0F, 3.45F, 0.0F), r(1.06F, 14.4F, 7.36F, 0.0F), r(1.24F, 7.2F, 12.88F, 0.0F),
            r(1.4F, 8.4F, 18.86F, 0.0F), r(1.53F, 18.0F, 20.7F, 0.0F), r(1.78F, 18.0F, 20.7F, 0.0F),
            r(2.04F, 18.0F, 20.7F, 0.0F), r(2.33F, 18.0F, 20.7F, 0.0F), r(2.65F, 18.0F, 20.7F, 0.0F)))
        .addAnimation("armR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 0.0F, 0.0F, 0.0F),
            r(0.85F, 0.0F, 0.0F, 0.0F), r(1.06F, 0.0F, 0.0F, 0.0F), r(1.24F, 0.0F, 0.0F, 0.0F),
            r(1.4F, -4.65F, 0.0F, 0.86F), r(1.53F, -17.63F, 0.0F, 2.43F), r(1.78F, -36.56F, 0.0F, 5.38F),
            r(2.04F, -57.89F, 0.0F, 10.97F), r(2.33F, -79.74F, 0.0F, 25.07F), r(2.65F, -79.74F, 0.0F, 25.07F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 0.0F, 0.0F, 0.0F),
            r(0.85F, 0.0F, 0.0F, 0.0F), r(1.06F, 0.0F, 0.0F, 0.0F), r(1.24F, 0.0F, 0.0F, 0.0F),
            r(1.4F, -19.77F, -11.46F, 0.0F), r(1.53F, -38.29F, -21.95F, 0.0F), r(1.78F, -52.86F, -32.44F, 0.0F),
            r(2.04F, -60.87F, -40.51F, 0.0F), r(2.33F, -62.18F, -41.82F, 0.0F), r(2.65F, -62.18F, -41.82F, 0.0F)))
        .addAnimation("forearmR", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, 0.0F, -0.0F, 0.0F), p(0.61F, 0.0F, -0.0F, 0.0F),
            p(0.85F, 0.0F, -0.0F, 0.0F), p(1.06F, 0.0F, -0.0F, 0.0F), p(1.24F, 0.0F, -0.0F, 0.0F),
            p(1.4F, -0.17F, -0.05F, -0.64F), p(1.53F, -0.41F, -0.02F, -2.44F), p(1.78F, -0.4F, 0.68F, -5.01F),
            p(2.04F, 0.11F, 2.33F, -7.49F), p(2.33F, 1.23F, 4.79F, -9.25F), p(2.65F, 1.23F, 4.79F, -9.25F)))
        .addAnimation("fistR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 17.0F), r(0.61F, 0.0F, 0.0F, 24.0F),
            r(0.85F, 0.0F, 0.0F, 34.0F), r(1.06F, 0.0F, 0.0F, 48.0F), r(1.24F, 0.0F, 0.0F, 71.0F),
            r(1.4F, 0.0F, 0.0F, 96.0F), r(1.53F, 0.0F, 0.0F, 118.0F), r(1.78F, 0.0F, 0.0F, 143.0F),
            r(2.04F, 0.0F, 0.0F, 157.0F), r(2.33F, 0.0F, 0.0F, 156.0F), r(2.65F, 0.0F, 0.0F, 156.0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.0F, 0.0F), p(0.3F, 0.0F, -0.0F, 0.0F), p(0.61F, 0.0F, -0.0F, 0.0F),
            p(0.85F, 0.0F, -0.0F, 0.0F), p(1.06F, 0.0F, -0.0F, 0.0F), p(1.24F, 0.0F, -0.0F, 0.0F),
            p(1.4F, 1.2F, 2.6F, -1.6F), p(1.53F, 2.4F, 5.2F, -3.2F), p(1.78F, 3.6F, 7.8F, -4.8F),
            p(2.04F, 4.8F, 10.4F, -6.4F), p(2.33F, 6.0F, 13.0F, -8.0F), p(2.65F, 6.0F, 13.0F, -8.0F)))
        .addAnimation("frontR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, -24.0F, 0.0F, 0.0F),
            r(0.85F, -43.0F, 0.0F, 0.0F), r(1.06F, -57.0F, 0.0F, 0.0F), r(1.24F, -65.0F, 0.0F, 0.0F),
            r(1.4F, -54.0F, 0.0F, 0.0F), r(1.53F, -37.0F, 0.0F, 0.0F), r(1.78F, -28.0F, 0.0F, 0.0F),
            r(2.04F, -24.0F, 0.0F, 0.0F), r(2.33F, -23.0F, 0.0F, 0.0F), r(2.65F, -23.0F, 0.0F, 0.0F)))
        .addAnimation("frontRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 37.44F, 0.0F, 0.0F),
            r(0.85F, 67.08F, 0.0F, 0.0F), r(1.06F, 88.92F, 0.0F, 0.0F), r(1.24F, 101.4F, 0.0F, 0.0F),
            r(1.4F, 84.24F, 0.0F, 0.0F), r(1.53F, 57.72F, 0.0F, 0.0F), r(1.78F, 43.68F, 0.0F, 0.0F),
            r(2.04F, 37.44F, 0.0F, 0.0F), r(2.33F, 35.88F, 0.0F, 0.0F), r(2.65F, 35.88F, 0.0F, 0.0F)))
        .addAnimation("frontRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, -3.84F, 0.0F, 0.0F),
            r(0.85F, -6.88F, 0.0F, 0.0F), r(1.06F, -9.12F, 0.0F, 0.0F), r(1.24F, -10.4F, 0.0F, 0.0F),
            r(1.4F, -8.64F, 0.0F, 0.0F), r(1.53F, -5.92F, 0.0F, 0.0F), r(1.78F, -4.48F, 0.0F, 0.0F),
            r(2.04F, -3.84F, 0.0F, 0.0F), r(2.33F, -3.68F, 0.0F, 0.0F), r(2.65F, -3.68F, 0.0F, 0.0F)))
        .addAnimation("frontL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -2.0F, 0.0F, 0.0F), r(0.61F, -26.0F, 0.0F, 0.0F),
            r(0.85F, -45.0F, 0.0F, 0.0F), r(1.06F, -59.0F, 0.0F, 0.0F), r(1.24F, -67.0F, 0.0F, 0.0F),
            r(1.4F, -56.0F, 0.0F, 0.0F), r(1.53F, -39.0F, 0.0F, 0.0F), r(1.78F, -30.0F, 0.0F, 0.0F),
            r(2.04F, -26.0F, 0.0F, 0.0F), r(2.33F, -25.0F, 0.0F, 0.0F), r(2.65F, -25.0F, 0.0F, 0.0F)))
        .addAnimation("frontLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, 37.44F, 0.0F, 0.0F),
            r(0.85F, 67.08F, 0.0F, 0.0F), r(1.06F, 88.92F, 0.0F, 0.0F), r(1.24F, 101.4F, 0.0F, 0.0F),
            r(1.4F, 84.24F, 0.0F, 0.0F), r(1.53F, 57.72F, 0.0F, 0.0F), r(1.78F, 43.68F, 0.0F, 0.0F),
            r(2.04F, 37.44F, 0.0F, 0.0F), r(2.33F, 35.88F, 0.0F, 0.0F), r(2.65F, 35.88F, 0.0F, 0.0F)))
        .addAnimation("frontLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 2.0F, 0.0F, 0.0F), r(0.61F, -1.84F, 0.0F, 0.0F),
            r(0.85F, -4.88F, 0.0F, 0.0F), r(1.06F, -7.12F, 0.0F, 0.0F), r(1.24F, -8.4F, 0.0F, 0.0F),
            r(1.4F, -6.64F, 0.0F, 0.0F), r(1.53F, -3.92F, 0.0F, 0.0F), r(1.78F, -2.48F, 0.0F, 0.0F),
            r(2.04F, -1.84F, 0.0F, 0.0F), r(2.33F, -1.68F, 0.0F, 0.0F), r(2.65F, -1.68F, 0.0F, 0.0F)))
        .addAnimation("hindR", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 4.0F, 0.0F, 0.0F), r(0.61F, 28.0F, 0.0F, 0.0F),
            r(0.85F, 47.0F, 0.0F, 0.0F), r(1.06F, 61.0F, 0.0F, 0.0F), r(1.24F, 69.0F, 0.0F, 0.0F),
            r(1.4F, 58.0F, 0.0F, 0.0F), r(1.53F, 41.0F, 0.0F, 0.0F), r(1.78F, 32.0F, 0.0F, 0.0F),
            r(2.04F, 28.0F, 0.0F, 0.0F), r(2.33F, 27.0F, 0.0F, 0.0F), r(2.65F, 27.0F, 0.0F, 0.0F)))
        .addAnimation("hindRShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, -37.44F, 0.0F, 0.0F),
            r(0.85F, -67.08F, 0.0F, 0.0F), r(1.06F, -88.92F, 0.0F, 0.0F), r(1.24F, -101.4F, 0.0F, 0.0F),
            r(1.4F, -84.24F, 0.0F, 0.0F), r(1.53F, -57.72F, 0.0F, 0.0F), r(1.78F, -43.68F, 0.0F, 0.0F),
            r(2.04F, -37.44F, 0.0F, 0.0F), r(2.33F, -35.88F, 0.0F, 0.0F), r(2.65F, -35.88F, 0.0F, 0.0F)))
        .addAnimation("hindRFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -4.0F, 0.0F, 0.0F), r(0.61F, -0.16F, 0.0F, 0.0F),
            r(0.85F, 2.88F, 0.0F, 0.0F), r(1.06F, 5.12F, 0.0F, 0.0F), r(1.24F, 6.4F, 0.0F, 0.0F),
            r(1.4F, 4.64F, 0.0F, 0.0F), r(1.53F, 1.92F, 0.0F, 0.0F), r(1.78F, 0.48F, 0.0F, 0.0F),
            r(2.04F, -0.16F, 0.0F, 0.0F), r(2.33F, -0.32F, 0.0F, 0.0F), r(2.65F, -0.32F, 0.0F, 0.0F)))
        .addAnimation("hindL", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 6.0F, 0.0F, 0.0F), r(0.61F, 30.0F, 0.0F, 0.0F),
            r(0.85F, 49.0F, 0.0F, 0.0F), r(1.06F, 63.0F, 0.0F, 0.0F), r(1.24F, 71.0F, 0.0F, 0.0F),
            r(1.4F, 60.0F, 0.0F, 0.0F), r(1.53F, 43.0F, 0.0F, 0.0F), r(1.78F, 34.0F, 0.0F, 0.0F),
            r(2.04F, 30.0F, 0.0F, 0.0F), r(2.33F, 29.0F, 0.0F, 0.0F), r(2.65F, 29.0F, 0.0F, 0.0F)))
        .addAnimation("hindLShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, 0.0F, 0.0F, 0.0F), r(0.61F, -37.44F, 0.0F, 0.0F),
            r(0.85F, -67.08F, 0.0F, 0.0F), r(1.06F, -88.92F, 0.0F, 0.0F), r(1.24F, -101.4F, 0.0F, 0.0F),
            r(1.4F, -84.24F, 0.0F, 0.0F), r(1.53F, -57.72F, 0.0F, 0.0F), r(1.78F, -43.68F, 0.0F, 0.0F),
            r(2.04F, -37.44F, 0.0F, 0.0F), r(2.33F, -35.88F, 0.0F, 0.0F), r(2.65F, -35.88F, 0.0F, 0.0F)))
        .addAnimation("hindLFoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F), r(0.3F, -6.0F, 0.0F, 0.0F), r(0.61F, -2.16F, 0.0F, 0.0F),
            r(0.85F, 0.88F, 0.0F, 0.0F), r(1.06F, 3.12F, 0.0F, 0.0F), r(1.24F, 4.4F, 0.0F, 0.0F),
            r(1.4F, 2.64F, 0.0F, 0.0F), r(1.53F, -0.08F, 0.0F, 0.0F), r(1.78F, -1.52F, 0.0F, 0.0F),
            r(2.04F, -2.16F, 0.0F, 0.0F), r(2.33F, -2.32F, 0.0F, 0.0F), r(2.65F, -2.32F, 0.0F, 0.0F)))
        .build();
}
