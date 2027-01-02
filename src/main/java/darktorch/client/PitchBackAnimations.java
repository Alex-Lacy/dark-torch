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
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.51F, 0.48F, 0.5F),
                    scale(6F, 0.51F, 0.48F, 0.5F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.17F, 1F),
                    scale(2.7F, 1F, 0.235F, 1.04F),
                    scale(4F, 1F, 0.21F, 1.03F),
                    scale(6F, 1F, 0.17F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -1F, 0F),
                    pos(3F, 0F, -0.6F, 0F),
                    pos(6F, 0F, -1F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -13F, 2F),
                    pos(6F, 0F, -13F, 2F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -11F, 0F),
                    pos(6F, 0F, -11F, 0F)))
            .addAnimation("shoulder_left", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(6F, 0F, -4F, 0F)))
            .addAnimation("shoulder_right", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -4F, 0F),
                    pos(6F, 0F, -4F, 0F)))
            .build();

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(7F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.51F, 0.48F, 0.5F),
                    scale(3.7F, 0.51F, 0.48F, 0.5F),
                    scale(5.2F, 1F, 1F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.17F, 1F),
                    scale(1F, 1F, 0.3F, 1F),
                    scale(3.6F, 1F, 0.69F, 1F),
                    scale(5.7F, 1F, 0.97F, 1F),
                    scale(7F, 1F, 1F, 1F)))
            .addAnimation("mass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -1F, 0F),
                    pos(1F, 0F, -0.2F, 0F),
                    pos(4F, 0F, 0F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -13F, 2F),
                    pos(3F, 0F, -13F, 2F),
                    pos(4.6F, 0F, -10F, 1F),
                    pos(5.6F, 0F, -6F, 0F),
                    pos(6.6F, 0F, 0.45F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(4F, 6F, 4F, -6F),
                    rot(6F, 3F, 1F, 2F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, -11F, 0F),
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
                    scale(1.8F, 0.57F, 1.65F, 0.7F),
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
                    scale(2.75F, 0.57F, 1.65F, 0.7F),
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
                    scale(2.25F, 0.57F, 1.65F, 0.7F),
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
                    scale(3.25F, 0.57F, 1.65F, 0.7F),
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
                    scale(2F, 0.57F, 1.65F, 0.7F),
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
                    pos(2.45F, 0F, -4F, 0F),
                    pos(3.45F, 0F, 3F, 0F),
                    pos(4F, 0F, 1F, 0F),
                    pos(6F, 0F, 0.5F, 0F),
                    pos(7F, 0F, 0F, 0F)))
            .addAnimation("shoulder_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 4F, 0F, 13F),
                    rot(4.45F, -2F, 0F, -5F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3F, 1F, 1.2F, 1F),
                    scale(3.6F, 0.57F, 1.65F, 0.7F),
                    scale(3.76F, 0.84F, 0.34F, 1F),
                    scale(4.18F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_right_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 0F, 0F, -12F),
                    rot(3.84F, 8F, 0F, 9F),
                    rot(4.4F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3.95F, 1F, 1.2F, 1F),
                    scale(4.55F, 0.57F, 1.65F, 0.7F),
                    scale(4.71F, 0.84F, 0.34F, 1F),
                    scale(5.13F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_right_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 0F, 0F, -12F),
                    rot(4.79F, 8F, 0F, 9F),
                    rot(5.35F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3.45F, 1F, 1.2F, 1F),
                    scale(4.05F, 0.57F, 1.65F, 0.7F),
                    scale(4.21F, 0.84F, 0.34F, 1F),
                    scale(4.63F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.67F, 1F)))
            .addAnimation("rope_right_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 0F, 0F, -12F),
                    rot(4.29F, 8F, 0F, 9F),
                    rot(4.85F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(4.45F, 1F, 1.2F, 1F),
                    scale(5.05F, 0.57F, 1.65F, 0.7F),
                    scale(5.21F, 0.84F, 0.34F, 1F),
                    scale(5.63F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.49F, 1F)))
            .addAnimation("rope_right_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 0F, 0F, -12F),
                    rot(5.29F, 8F, 0F, 9F),
                    rot(5.85F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .addAnimation("rope_right_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(3.2F, 1F, 1.2F, 1F),
                    scale(3.8F, 0.57F, 1.65F, 0.7F),
                    scale(3.96F, 0.84F, 0.34F, 1F),
                    scale(4.38F, 1F, 0.68F, 1F),
                    scale(7F, 1F, 0.58F, 1F)))
            .addAnimation("rope_right_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(3.45F, 0F, 0F, -12F),
                    rot(4.04F, 8F, 0F, 9F),
                    rot(4.6F, -3F, 0F, -4F),
                    rot(7F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LIFT_HEAD = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.65F, 3F, -3F, -4F),
                    rot(2.45F, -51F, 3F, 1F),
                    rot(3F, -48F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, 0F),
                    pos(0.7F, 0F, -0.5F, 0F),
                    pos(2.6F, 0F, 2F, 1F),
                    pos(3F, 0F, 1.6F, 1F)))
            .addAnimation("veil_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.65F, -3F, 0F, 0F),
                    rot(2.45F, 46F, 0F, 2F),
                    rot(3F, 48F, 0F, 0F)))
            .addAnimation("veil_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1F, 1F, 1.4F, 1F),
                    scale(2F, 0.72F, 0.54F, 1F),
                    scale(3F, 0.86F, 0.75F, 1F)))
            .addAnimation("veil_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.65F, -3F, 0F, 0F),
                    rot(2.45F, 46F, 0F, 1F),
                    rot(3F, 48F, 0F, 0F)))
            .addAnimation("veil_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.28F, 1F, 1.4F, 1F),
                    scale(2.27F, 0.72F, 0.54F, 1F),
                    scale(3F, 0.86F, 0.85F, 1F)))
            .addAnimation("veil_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.65F, -3F, 0F, 0F),
                    rot(2.45F, 46F, 0F, 0F),
                    rot(3F, 48F, 0F, 0F)))
            .addAnimation("veil_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.56F, 1F, 1.4F, 1F),
                    scale(2.54F, 0.72F, 0.54F, 1F),
                    scale(3F, 0.86F, 0.75F, 1F)))
            .addAnimation("veil_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.65F, -3F, 0F, 0F),
                    rot(2.45F, 46F, 0F, -1F),
                    rot(3F, 48F, 0F, 0F)))
            .addAnimation("veil_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.84F, 1F, 1.4F, 1F),
                    scale(2.81F, 0.72F, 0.54F, 1F),
                    scale(3F, 0.86F, 0.85F, 1F)))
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
