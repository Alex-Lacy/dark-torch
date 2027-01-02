package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PitchBackAnimations {
    private static Keyframe pos(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe rot(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe scale(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition UNDER = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("nail_left", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -9F, -1F),
                    pos(6F, 0F, -9F, -1F)))
            .addAnimation("nail_right", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -9F, -1F),
                    pos(6F, 0F, -9F, -1F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.55F, 0.44F, 0.48F),
                    scale(6F, 0.55F, 0.44F, 0.48F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.105F, 1F),
                    scale(2.7F, 1F, 0.135F, 1.04F),
                    scale(4F, 1F, 0.12F, 1.03F),
                    scale(6F, 1F, 0.105F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -1F, 0F),
                    pos(3F, 0F, -0.6F, 0F),
                    pos(6F, 0F, -1F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -20F, 2F),
                    pos(6F, 0F, -20F, 2F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -12F, -3F),
                    pos(6F, 0F, -12F, -3F)))
            .addAnimation("shoulder_left", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(6F, 0F, -4F, 0F)))
            .addAnimation("shoulder_right", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(6F, 0F, -4F, 0F)))
            .build();

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(7F)
            .addAnimation("nail_left", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -9F, -1F),
                    pos(1F, 0F, -8F, -1F),
                    pos(1.6F, 0F, 0F, 0F)))
            .addAnimation("nail_right", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -9F, -1F),
                    pos(2.5F, 0F, -8F, -1F),
                    pos(3.1F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.55F, 0.44F, 0.48F),
                    scale(1.5F, 0.55F, 0.44F, 0.48F),
                    scale(3.35F, 1F, 1F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.105F, 1F),
                    scale(1F, 1F, 0.3F, 1F),
                    scale(3.6F, 1F, 0.76F, 1F),
                    scale(5.7F, 1F, 0.97F, 1F),
                    scale(7F, 1F, 1F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -1F, 0F),
                    pos(1F, 0F, -0.2F, 0F),
                    pos(4F, 0F, 0F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -20F, 2F),
                    pos(1.6F, 0F, -18F, 1F),
                    pos(3.5F, 0F, -3.5F, 0F),
                    pos(5.6F, 0F, -3F, 0F),
                    pos(6.6F, 0F, 0.45F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(4F, 6F, 4F, -6F),
                    rot(6F, 3F, 1F, 2F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -12F, -3F),
                    pos(3F, 0F, -10F, 0F),
                    pos(5F, 0F, -4F, 0F),
                    pos(6.7F, 0F, 0F, 0F)))
            .addAnimation("shoulder_left", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(0.65F, 0F, -4F, 0F),
                    pos(1.65F, 0F, 3F, 0F),
                    pos(2.2F, 0F, 1F, 0F),
                    pos(6F, 0F, 0.5F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("shoulder_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 4F, 0F, -13F),
                    rot(2.65F, -2F, 0F, 5F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_left_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.2F, 1F, 1.2F, 1F),
                    scale(1.8F, 0.57F, 1.38F, 0.7F),
                    scale(1.96F, 0.84F, 0.34F, 1F),
                    scale(2.38F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_left_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 0F, 0F, 12F),
                    rot(2.04F, 8F, 0F, -9F),
                    rot(2.6F, -3F, 0F, 4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_left_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(2.15F, 1F, 1.2F, 1F),
                    scale(2.75F, 0.57F, 1.38F, 0.7F),
                    scale(2.91F, 0.84F, 0.34F, 1F),
                    scale(3.33F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_left_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 0F, 0F, 12F),
                    rot(2.99F, 8F, 0F, -9F),
                    rot(3.55F, -3F, 0F, 4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_left_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.65F, 1F, 1.2F, 1F),
                    scale(2.25F, 0.57F, 1.38F, 0.7F),
                    scale(2.41F, 0.84F, 0.34F, 1F),
                    scale(2.83F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.67F, 1F)))
            .addAnimation("rope_left_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 0F, 0F, 12F),
                    rot(2.49F, 8F, 0F, -9F),
                    rot(3.05F, -3F, 0F, 4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_left_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(2.65F, 1F, 1.2F, 1F),
                    scale(3.25F, 0.57F, 1.38F, 0.7F),
                    scale(3.41F, 0.84F, 0.34F, 1F),
                    scale(3.83F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_left_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 0F, 0F, 12F),
                    rot(3.49F, 8F, 0F, -9F),
                    rot(4.05F, -3F, 0F, 4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_left_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.4F, 1F, 1.2F, 1F),
                    scale(2F, 0.57F, 1.38F, 0.7F),
                    scale(2.16F, 0.84F, 0.34F, 1F),
                    scale(2.58F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_left_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.65F, 0F, 0F, 12F),
                    rot(2.24F, 8F, 0F, -9F),
                    rot(2.8F, -3F, 0F, 4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("shoulder_right", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(2.08F, 0F, -4F, 0F),
                    pos(3.08F, 0F, 3F, 0F),
                    pos(3.63F, 0F, 1F, 0F),
                    pos(6F, 0F, 0.5F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("shoulder_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 4F, 0F, 13F),
                    rot(4.08F, -2F, 0F, -5F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(2.63F, 1F, 1.2F, 1F),
                    scale(3.23F, 0.57F, 1.38F, 0.7F),
                    scale(3.39F, 0.84F, 0.34F, 1F),
                    scale(3.81F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_right_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 0F, 0F, -12F),
                    rot(3.47F, 8F, 0F, 9F),
                    rot(4.03F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3.58F, 1F, 1.2F, 1F),
                    scale(4.18F, 0.57F, 1.38F, 0.7F),
                    scale(4.34F, 0.84F, 0.34F, 1F),
                    scale(4.76F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_right_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 0F, 0F, -12F),
                    rot(4.42F, 8F, 0F, 9F),
                    rot(4.98F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3.08F, 1F, 1.2F, 1F),
                    scale(3.68F, 0.57F, 1.38F, 0.7F),
                    scale(3.84F, 0.84F, 0.34F, 1F),
                    scale(4.26F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.67F, 1F)))
            .addAnimation("rope_right_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 0F, 0F, -12F),
                    rot(3.92F, 8F, 0F, 9F),
                    rot(4.48F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(4.08F, 1F, 1.2F, 1F),
                    scale(4.68F, 0.57F, 1.38F, 0.7F),
                    scale(4.84F, 0.84F, 0.34F, 1F),
                    scale(5.26F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_right_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 0F, 0F, -12F),
                    rot(4.92F, 8F, 0F, 9F),
                    rot(5.48F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(2.83F, 1F, 1.2F, 1F),
                    scale(3.43F, 0.57F, 1.38F, 0.7F),
                    scale(3.59F, 0.84F, 0.34F, 1F),
                    scale(4.01F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_right_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.08F, 0F, 0F, -12F),
                    rot(3.67F, 8F, 0F, 9F),
                    rot(4.23F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LIFT_HEAD = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.42F, 3F, -3F, -4F),
                    rot(1.58F, -68F, 3F, 1F),
                    rot(2.22F, -66F, 0F, 0F),
                    rot(3F, -61F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, 0F),
                    pos(0.42F, 0F, -0.4F, 0F),
                    pos(1.67F, 0F, -5F, -9F),
                    pos(3F, 0F, -5F, -9F)))
            .addAnimation("chin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(1.25F, 0F, 0F, 0F),
                    rot(1.98F, 21F, 0F, 0F),
                    rot(2.64F, 0F, 0F, 0F)))
            .addAnimation("veil_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.42F, -3F, 0F, 0F),
                    rot(1.58F, 68F, 0F, 0F),
                    rot(2.22F, 66F, 0F, 0F),
                    rot(3F, 66F, 0F, 0F)))
            .addAnimation("veil_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(0.84F, 1F, 1.16F, 1F),
                    scale(1.56F, 1F, 0.075F, 1F),
                    scale(2.05F, 1F, 0.085F, 1F),
                    scale(2.68F, 1F, 1.05F, 1F),
                    scale(3F, 1F, 1F, 1F)))
            .addAnimation("veil_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.42F, -3F, 0F, 0F),
                    rot(1.58F, 68F, 0F, 0F),
                    rot(2.22F, 66F, 0F, 0F),
                    rot(3F, 66F, 0F, 0F)))
            .addAnimation("veil_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(0.905F, 1F, 1.16F, 1F),
                    scale(1.62F, 1F, 0.075F, 1F),
                    scale(2.13F, 1F, 0.085F, 1F),
                    scale(2.77F, 1F, 1.05F, 1F),
                    scale(3F, 1F, 1F, 1F)))
            .addAnimation("veil_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.42F, -3F, 0F, 0F),
                    rot(1.58F, 68F, 0F, 0F),
                    rot(2.22F, 66F, 0F, 0F),
                    rot(3F, 66F, 0F, 0F)))
            .addAnimation("veil_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(0.97F, 1F, 1.16F, 1F),
                    scale(1.68F, 1F, 0.075F, 1F),
                    scale(2.21F, 1F, 0.085F, 1F),
                    scale(2.86F, 1F, 1.05F, 1F),
                    scale(3F, 1F, 1F, 1F)))
            .addAnimation("veil_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.42F, -3F, 0F, 0F),
                    rot(1.58F, 68F, 0F, 0F),
                    rot(2.22F, 66F, 0F, 0F),
                    rot(3F, 66F, 0F, 0F)))
            .addAnimation("veil_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.035F, 1F, 1.16F, 1F),
                    scale(1.74F, 1F, 0.075F, 1F),
                    scale(2.29F, 1F, 0.085F, 1F),
                    scale(2.95F, 1F, 1.05F, 1F),
                    scale(3F, 1F, 1F, 1F)))
            .addAnimation("rope_left_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.49F, 1F),
                    scale(3F, 1F, 0.47F, 1F)))
            .addAnimation("rope_left_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.58F, 1F),
                    scale(3F, 1F, 0.56F, 1F)))
            .addAnimation("rope_left_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.67F, 1F),
                    scale(3F, 1F, 0.65F, 1F)))
            .addAnimation("rope_left_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.49F, 1F),
                    scale(3F, 1F, 0.47F, 1F)))
            .addAnimation("rope_left_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.58F, 1F),
                    scale(3F, 1F, 0.56F, 1F)))
            .addAnimation("rope_right_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.49F, 1F),
                    scale(3F, 1F, 0.47F, 1F)))
            .addAnimation("rope_right_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.58F, 1F),
                    scale(3F, 1F, 0.56F, 1F)))
            .addAnimation("rope_right_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.67F, 1F),
                    scale(3F, 1F, 0.65F, 1F)))
            .addAnimation("rope_right_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.49F, 1F),
                    scale(3F, 1F, 0.47F, 1F)))
            .addAnimation("rope_right_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.58F, 1F),
                    scale(3F, 1F, 0.56F, 1F)))
            .build();
}
