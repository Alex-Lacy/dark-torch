package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PointingPostAnimations {
    private PointingPostAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.6F).looping()
            .addAnimation("index_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.49F, 0F, 0F, 0F),
                    rotate(0.71F, 38F, 4F, 0F),
                    rotate(0.95F, -9F, 0F, 0F),
                    rotate(1.21F, 11F, 0F, 0F),
                    rotate(1.45F, 0F, 0F, 0F),
                    rotate(3.6F, 0F, 0F, 0F)))
            .addAnimation("index_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.98F, 0F, 0F, 0F),
                    rotate(1.2F, 38F, 4F, 0F),
                    rotate(1.44F, -9F, 0F, 0F),
                    rotate(1.7F, 11F, 0F, 0F),
                    rotate(1.94F, 0F, 0F, 0F),
                    rotate(3.6F, 0F, 0F, 0F)))
            .addAnimation("index_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.47F, 0F, 0F, 0F),
                    rotate(1.69F, 38F, 4F, 0F),
                    rotate(1.93F, -9F, 0F, 0F),
                    rotate(2.19F, 11F, 0F, 0F),
                    rotate(2.43F, 0F, 0F, 0F),
                    rotate(3.6F, 0F, 0F, 0F)))
            .addAnimation("index_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.96F, 0F, 0F, 0F),
                    rotate(2.18F, 38F, 4F, 0F),
                    rotate(2.42F, -9F, 0F, 0F),
                    rotate(2.68F, 11F, 0F, 0F),
                    rotate(2.92F, 0F, 0F, 0F),
                    rotate(3.6F, 0F, 0F, 0F)))
            .addAnimation("index_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(2.45F, 0F, 0F, 0F),
                    rotate(2.67F, 38F, 4F, 0F),
                    rotate(2.91F, -9F, 0F, 0F),
                    rotate(3.17F, 11F, 0F, 0F),
                    rotate(3.41F, 0F, 0F, 0F),
                    rotate(3.6F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition AGREE = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("socket_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.16F, 0F, -3.9F, 0F),
                    rotate(0.63F, 0F, 83.46F, 0F),
                    rotate(0.94F, 0F, 78F, 0F)))
            .addAnimation("index_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.27F, 28F, 0F, 0F),
                    rotate(0.7F, -8F, 0F, 0F),
                    rotate(0.96F, 0F, 0F, 0F)))
            .addAnimation("socket_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.51F, 0F, 0F, 0F),
                    rotate(0.67F, 0F, 5.75F, 0F),
                    rotate(1.14F, 0F, -123.05F, 0F),
                    rotate(1.45F, 0F, -115F, 0F)))
            .addAnimation("index_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.78F, 28F, 0F, 0F),
                    rotate(1.21F, -8F, 0F, 0F),
                    rotate(1.47F, 0F, 0F, 0F)))
            .addAnimation("socket_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.02F, 0F, 0F, 0F),
                    rotate(1.18F, 0F, -6.55F, 0F),
                    rotate(1.65F, 0F, 140.17F, 0F),
                    rotate(1.96F, 0F, 131F, 0F)))
            .addAnimation("index_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.29F, 28F, 0F, 0F),
                    rotate(1.72F, -8F, 0F, 0F),
                    rotate(1.98F, 0F, 0F, 0F)))
            .addAnimation("socket_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.53F, 0F, 0F, 0F),
                    rotate(1.69F, 0F, 3.05F, 0F),
                    rotate(2.16F, 0F, -65.27F, 0F),
                    rotate(2.47F, 0F, -61F, 0F)))
            .addAnimation("index_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(1.8F, 28F, 0F, 0F),
                    rotate(2.23F, -8F, 0F, 0F),
                    rotate(2.49F, 0F, 0F, 0F)))
            .addAnimation("socket_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(2.04F, 0F, 0F, 0F),
                    rotate(2.2F, 0F, -1.95F, 0F),
                    rotate(2.67F, 0F, 41.73F, 0F),
                    rotate(2.98F, 0F, 39F, 0F)))
            .addAnimation("index_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(2.31F, 28F, 0F, 0F),
                    rotate(2.74F, -8F, 0F, 0F),
                    rotate(3F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition DOWN = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("socket_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 78F, 0F),
                    rotate(0.67F, 0F, 6F, 0F),
                    rotate(1.5F, 0F, 6F, 0F)))
            .addAnimation("arm_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(1.22F, 93F, 0F, 0F),
                    rotate(1.5F, 90F, 0F, 0F)))
            .addAnimation("socket_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -115F, 0F),
                    rotate(0.67F, 0F, -43F, 0F),
                    rotate(1.5F, 0F, -43F, 0F)))
            .addAnimation("arm_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(1.22F, 93F, 0F, 0F),
                    rotate(1.5F, 90F, 0F, 0F)))
            .addAnimation("socket_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 131F, 0F),
                    rotate(0.67F, 0F, -13F, 0F),
                    rotate(1.5F, 0F, -13F, 0F)))
            .addAnimation("arm_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(1.22F, 93F, 0F, 0F),
                    rotate(1.5F, 90F, 0F, 0F)))
            .addAnimation("socket_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -61F, 0F),
                    rotate(0.67F, 0F, -61F, 0F),
                    rotate(1.5F, 0F, -61F, 0F)))
            .addAnimation("arm_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(1.22F, 93F, 0F, 0F),
                    rotate(1.5F, 90F, 0F, 0F)))
            .addAnimation("socket_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 39F, 0F),
                    rotate(0.67F, 0F, 183F, 0F),
                    rotate(1.5F, 0F, 183F, 0F)))
            .addAnimation("arm_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(1.22F, 93F, 0F, 0F),
                    rotate(1.5F, 90F, 0F, 0F)))
            .build();

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }
}
