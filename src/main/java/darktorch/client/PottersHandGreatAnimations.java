package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class PottersHandGreatAnimations {
    private static Keyframe r(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe p(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe s(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition HOVER = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.8F, 1F, 1.7F, -1F),
                    p(1.6F, 2F, 0.4F, -2F), p(2.4F, 0F, -1F, 0F),
                    p(3.2F, 0F, 0F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.8F, -3F, 2F, 2F),
                    r(1.6F, 0F, 4F, 0F), r(2.4F, 2F, 1F, -2F),
                    r(3.2F, 0F, 0F, 0F)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 8F, 13F, 0F), r(0.52F, 2.4F, 13F, 0F),
                    r(1.14F, 13F, 13F, 0F), r(2.05F, 5.28F, 13F, 0F),
                    r(3.2F, 8F, 13F, 0F)))
            .addAnimation("littleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6.8F, 0F, 0F), r(0.58F, 2.04F, 0F, 0F),
                    r(1.2F, 11.8F, 0F, 0F), r(2.05F, 4.488F, 0F, 0F),
                    r(3.2F, 6.8F, 0F, 0F)))
            .addAnimation("littleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.6F, 0F, 0F), r(0.64F, 1.68F, 0F, 0F),
                    r(1.26F, 10.6F, 0F, 0F), r(2.05F, 3.696F, 0F, 0F),
                    r(3.2F, 5.6F, 0F, 0F)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6F, 4F, 0F), r(0.68F, 1.8F, 4F, 0F),
                    r(1.3F, 11F, 4F, 0F), r(2.17F, 3.96F, 4F, 0F),
                    r(3.2F, 6F, 4F, 0F)))
            .addAnimation("ringFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.1F, 0F, 0F), r(0.74F, 1.53F, 0F, 0F),
                    r(1.36F, 10.1F, 0F, 0F), r(2.17F, 3.366F, 0F, 0F),
                    r(3.2F, 5.1F, 0F, 0F)))
            .addAnimation("ringTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.2F, 0F, 0F), r(0.8F, 1.26F, 0F, 0F),
                    r(1.42F, 9.2F, 0F, 0F), r(2.17F, 2.772F, 0F, 0F),
                    r(3.2F, 4.2F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -3F, 0F), r(0.84F, 1.2F, -3F, 0F),
                    r(1.46F, 9F, -3F, 0F), r(2.29F, 2.64F, -3F, 0F),
                    r(3.2F, 4F, -3F, 0F)))
            .addAnimation("middleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.4F, 0F, 0F), r(0.9F, 1.02F, 0F, 0F),
                    r(1.52F, 8.4F, 0F, 0F), r(2.29F, 2.244F, 0F, 0F),
                    r(3.2F, 3.4F, 0F, 0F)))
            .addAnimation("middleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.8F, 0F, 0F), r(0.96F, 0.84F, 0F, 0F),
                    r(1.58F, 7.8F, 0F, 0F), r(2.29F, 1.848F, 0F, 0F),
                    r(3.2F, 2.8F, 0F, 0F)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3F, -10F, 0F), r(1F, 0.9F, -10F, 0F),
                    r(1.62F, 8F, -10F, 0F), r(2.41F, 1.98F, -10F, 0F),
                    r(3.2F, 3F, -10F, 0F)))
            .addAnimation("indexFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.55F, 0F, 0F), r(1.06F, 0.765F, 0F, 0F),
                    r(1.68F, 7.55F, 0F, 0F), r(2.41F, 1.683F, 0F, 0F),
                    r(3.2F, 2.55F, 0F, 0F)))
            .addAnimation("indexTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.1F, 0F, 0F), r(1.12F, 0.63F, 0F, 0F),
                    r(1.74F, 7.1F, 0F, 0F), r(2.41F, 1.386F, 0F, 0F),
                    r(3.2F, 2.1F, 0F, 0F)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5F, 16F, 0F), r(1.16F, 1.5F, 16F, 0F),
                    r(1.78F, 10F, 16F, 0F), r(2.53F, 3.3F, 16F, 0F),
                    r(3.2F, 5F, 16F, 0F)))
            .addAnimation("thumbFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.25F, 14.72F, 0F), r(1.22F, 1.275F, 14.72F, 0F),
                    r(1.84F, 9.25F, 14.72F, 0F), r(2.53F, 2.805F, 14.72F, 0F),
                    r(3.2F, 4.25F, 14.72F, 0F)))
            .addAnimation("thumbTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.5F, 0F, 0F), r(1.28F, 1.05F, 0F, 0F),
                    r(1.9F, 8.5F, 0F, 0F), r(2.53F, 2.31F, 0F, 0F),
                    r(3.2F, 3.5F, 0F, 0F)))
            .build();

    public static final AnimationDefinition PRESS = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.22F, 0F, 2F, 1F),
                    p(0.4F, 0F, -12F, 0F), p(0.5F, 0F, -16F, 0F),
                    p(0.66F, 0F, -16.54F, 0F), p(0.89F, 0F, -16.24F, 0F),
                    p(1.17F, 0F, -5F, -1F), p(1.5F, 0F, 0F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.22F, -6F, 0F, 2F),
                    r(0.4F, -2F, 0F, 0F), r(0.5F, 0F, 0F, 0F),
                    r(0.66F, 0F, 0F, 0F), r(0.89F, 0F, 0F, 0F),
                    r(1.17F, 2F, 0F, -2F), r(1.5F, 0F, 0F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    s(0F, 1F, 1F, 1F), s(0.22F, 1F, 1F, 1F),
                    s(0.4F, 1F, 1F, 1F), s(0.5F, 1F, 1F, 1F),
                    s(0.66F, 1.035F, 0.91F, 1.02F), s(0.89F, 1.01F, 0.96F, 1F),
                    s(1.17F, 1F, 1F, 1F), s(1.5F, 1F, 1F, 1F)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 8F, 13F, 0F), r(0.24F, -3F, 13F, 0F),
                    r(0.49F, 2F, 13F, 0F), r(0.87F, 2F, 13F, 0F),
                    r(1.18F, 11F, 13F, 0F), r(1.5F, 8F, 13F, 0F)))
            .addAnimation("littleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6.8F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.6F, 0F, 0F), r(0.87F, 1.6F, 0F, 0F),
                    r(1.18F, 9.8F, 0F, 0F), r(1.5F, 6.8F, 0F, 0F)))
            .addAnimation("littleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.6F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.2F, 0F, 0F), r(0.87F, 1.2F, 0F, 0F),
                    r(1.18F, 8.6F, 0F, 0F), r(1.5F, 5.6F, 0F, 0F)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6F, 4F, 0F), r(0.24F, -3F, 4F, 0F),
                    r(0.49F, 2F, 4F, 0F), r(0.87F, 2F, 4F, 0F),
                    r(1.18F, 9F, 4F, 0F), r(1.5F, 6F, 4F, 0F)))
            .addAnimation("ringFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.1F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.6F, 0F, 0F), r(0.87F, 1.6F, 0F, 0F),
                    r(1.18F, 8.1F, 0F, 0F), r(1.5F, 5.1F, 0F, 0F)))
            .addAnimation("ringTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.2F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.2F, 0F, 0F), r(0.87F, 1.2F, 0F, 0F),
                    r(1.18F, 7.2F, 0F, 0F), r(1.5F, 4.2F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -3F, 0F), r(0.24F, -3F, -3F, 0F),
                    r(0.49F, 2F, -3F, 0F), r(0.87F, 2F, -3F, 0F),
                    r(1.18F, 7F, -3F, 0F), r(1.5F, 4F, -3F, 0F)))
            .addAnimation("middleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.4F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.6F, 0F, 0F), r(0.87F, 1.6F, 0F, 0F),
                    r(1.18F, 6.4F, 0F, 0F), r(1.5F, 3.4F, 0F, 0F)))
            .addAnimation("middleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.8F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.2F, 0F, 0F), r(0.87F, 1.2F, 0F, 0F),
                    r(1.18F, 5.8F, 0F, 0F), r(1.5F, 2.8F, 0F, 0F)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3F, -10F, 0F), r(0.24F, -3F, -10F, 0F),
                    r(0.49F, 2F, -10F, 0F), r(0.87F, 2F, -10F, 0F),
                    r(1.18F, 6F, -10F, 0F), r(1.5F, 3F, -10F, 0F)))
            .addAnimation("indexFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.55F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.6F, 0F, 0F), r(0.87F, 1.6F, 0F, 0F),
                    r(1.18F, 5.55F, 0F, 0F), r(1.5F, 2.55F, 0F, 0F)))
            .addAnimation("indexTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.1F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.2F, 0F, 0F), r(0.87F, 1.2F, 0F, 0F),
                    r(1.18F, 5.1F, 0F, 0F), r(1.5F, 2.1F, 0F, 0F)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5F, 16F, 0F), r(0.24F, -3F, 16F, 0F),
                    r(0.49F, 2F, 16F, 0F), r(0.87F, 2F, 16F, 0F),
                    r(1.18F, 8F, 16F, 0F), r(1.5F, 5F, 16F, 0F)))
            .addAnimation("thumbFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.25F, 14.72F, 0F), r(0.24F, -3F, 14.72F, 0F),
                    r(0.49F, 1.6F, 14.72F, 0F), r(0.87F, 1.6F, 14.72F, 0F),
                    r(1.18F, 7.25F, 14.72F, 0F), r(1.5F, 4.25F, 14.72F, 0F)))
            .addAnimation("thumbTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.5F, 0F, 0F), r(0.24F, -3F, 0F, 0F),
                    r(0.49F, 1.2F, 0F, 0F), r(0.87F, 1.2F, 0F, 0F),
                    r(1.18F, 6.5F, 0F, 0F), r(1.5F, 3.5F, 0F, 0F)))
            .build();

    public static final AnimationDefinition CUP = AnimationDefinition.Builder.withLength(1.65F)
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.25F, 0F, -6F, -1F),
                    p(0.45F, 0F, -12F, -2F), p(0.66F, 0F, -6F, -1F),
                    p(0.91F, 0F, 3F, 1F), p(1.22F, 0F, 9F, 2F),
                    p(1.65F, 0F, 0F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.25F, -4F, 0F, 1F),
                    r(0.45F, 0F, 0F, 0F), r(0.66F, -5F, 0F, 0F),
                    r(0.91F, -10F, -3F, 1F), r(1.22F, -8F, -5F, 3F),
                    r(1.65F, 0F, 0F, 0F)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 8F, 13F, 0F), r(0.35F, -3F, 15.21F, 0F),
                    r(0.51F, 4F, 13F, 0F), r(0.876F, 28F, 6.89F, 0F),
                    r(1.19F, 35F, 5.59F, 0F), r(1.42F, 16F, 11.44F, 0F),
                    r(1.65F, 8F, 13F, 0F)))
            .addAnimation("littleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6.8F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.54F, 4F, 0F, 0F), r(0.916F, 44F, 0F, 0F),
                    r(1.19F, 48F, 0F, 0F), r(1.42F, 14.8F, 0F, 0F),
                    r(1.65F, 6.8F, 0F, 0F)))
            .addAnimation("littleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.6F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.57F, 4F, 0F, 0F), r(0.956F, 27F, 0F, 0F),
                    r(1.19F, 34F, 0F, 0F), r(1.42F, 13.6F, 0F, 0F),
                    r(1.65F, 5.6F, 0F, 0F)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6F, 4F, 0F), r(0.35F, -3F, 4.68F, 0F),
                    r(0.51F, 4F, 4F, 0F), r(0.852F, 26.32F, 2.12F, 0F),
                    r(1.19F, 32.9F, 1.72F, 0F), r(1.42F, 14F, 3.52F, 0F),
                    r(1.65F, 6F, 4F, 0F)))
            .addAnimation("ringFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.1F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.54F, 4F, 0F, 0F), r(0.892F, 41.36F, 0F, 0F),
                    r(1.19F, 45.12F, 0F, 0F), r(1.42F, 13.1F, 0F, 0F),
                    r(1.65F, 5.1F, 0F, 0F)))
            .addAnimation("ringTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.2F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.57F, 4F, 0F, 0F), r(0.932F, 25.38F, 0F, 0F),
                    r(1.19F, 31.96F, 0F, 0F), r(1.42F, 12.2F, 0F, 0F),
                    r(1.65F, 4.2F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -3F, 0F), r(0.35F, -3F, -3.51F, 0F),
                    r(0.51F, 4F, -3F, 0F), r(0.828F, 24.64F, -1.59F, 0F),
                    r(1.19F, 30.8F, -1.29F, 0F), r(1.42F, 12F, -2.64F, 0F),
                    r(1.65F, 4F, -3F, 0F)))
            .addAnimation("middleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.4F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.54F, 4F, 0F, 0F), r(0.868F, 38.72F, 0F, 0F),
                    r(1.19F, 42.24F, 0F, 0F), r(1.42F, 11.4F, 0F, 0F),
                    r(1.65F, 3.4F, 0F, 0F)))
            .addAnimation("middleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.8F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.57F, 4F, 0F, 0F), r(0.908F, 23.76F, 0F, 0F),
                    r(1.19F, 29.92F, 0F, 0F), r(1.42F, 10.8F, 0F, 0F),
                    r(1.65F, 2.8F, 0F, 0F)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3F, -10F, 0F), r(0.35F, -3F, -11.7F, 0F),
                    r(0.51F, 4F, -10F, 0F), r(0.804F, 22.96F, -5.3F, 0F),
                    r(1.19F, 28.7F, -4.3F, 0F), r(1.42F, 11F, -8.8F, 0F),
                    r(1.65F, 3F, -10F, 0F)))
            .addAnimation("indexFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.55F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.54F, 4F, 0F, 0F), r(0.844F, 36.08F, 0F, 0F),
                    r(1.19F, 39.36F, 0F, 0F), r(1.42F, 10.55F, 0F, 0F),
                    r(1.65F, 2.55F, 0F, 0F)))
            .addAnimation("indexTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.1F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.57F, 4F, 0F, 0F), r(0.884F, 22.14F, 0F, 0F),
                    r(1.19F, 27.88F, 0F, 0F), r(1.42F, 10.1F, 0F, 0F),
                    r(1.65F, 2.1F, 0F, 0F)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5F, 16F, 0F), r(0.35F, -3F, 18.72F, 0F),
                    r(0.51F, 4F, 16F, 0F), r(0.78F, 21.28F, 8.48F, 0F),
                    r(1.19F, 26.6F, 6.88F, 0F), r(1.42F, 13F, 14.08F, 0F),
                    r(1.65F, 5F, 16F, 0F)))
            .addAnimation("thumbFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.25F, 14.72F, 0F), r(0.35F, -3F, 17.222F, 0F),
                    r(0.54F, 4F, 14.72F, 0F), r(0.82F, 33.44F, 7.802F, 0F),
                    r(1.19F, 36.48F, 6.33F, 0F), r(1.42F, 12.25F, 12.954F, 0F),
                    r(1.65F, 4.25F, 14.72F, 0F)))
            .addAnimation("thumbTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.5F, 0F, 0F), r(0.35F, -3F, 0F, 0F),
                    r(0.57F, 4F, 0F, 0F), r(0.86F, 20.52F, 0F, 0F),
                    r(1.19F, 25.84F, 0F, 0F), r(1.42F, 11.5F, 0F, 0F),
                    r(1.65F, 3.5F, 0F, 0F)))
            .build();

    public static final AnimationDefinition SMOOTH = AnimationDefinition.Builder.withLength(2F).looping()
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, -9F, -15F, 0F), p(0.25F, -6F, -15.7F, -2F),
                    p(0.5F, 0F, -16F, -3F), p(0.75F, 6F, -15.7F, -2F),
                    p(1F, 9F, -15F, 0F), p(1.25F, 6F, -15.7F, 2F),
                    p(1.5F, 0F, -16F, 3F), p(1.75F, -6F, -15.7F, 2F),
                    p(2F, -9F, -15F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, -6F, 2F), r(0.25F, 0F, -4F, 0.5F),
                    r(0.5F, 0F, 0F, 0F), r(0.75F, 0F, 4F, -0.5F),
                    r(1F, 0F, 6F, -2F), r(1.25F, 0F, 4F, -0.5F),
                    r(1.5F, 0F, 0F, 0F), r(1.75F, 0F, -4F, 0.5F),
                    r(2F, 0F, -6F, 2F)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 13F, 0F), r(0.5F, 1.6F, 13F, 0F),
                    r(1F, 1.8F, 13F, 0F), r(1.5F, 1.6F, 13F, 0F),
                    r(2F, 1.8F, 13F, 0F)))
            .addAnimation("littleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("littleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 4F, 0F), r(0.5F, 1.6F, 4F, 0F),
                    r(1F, 1.8F, 4F, 0F), r(1.5F, 1.6F, 4F, 0F),
                    r(2F, 1.8F, 4F, 0F)))
            .addAnimation("ringFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("ringTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, -3F, 0F), r(0.5F, 1.6F, -3F, 0F),
                    r(1F, 1.8F, -3F, 0F), r(1.5F, 1.6F, -3F, 0F),
                    r(2F, 1.8F, -3F, 0F)))
            .addAnimation("middleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("middleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, -10F, 0F), r(0.5F, 1.6F, -10F, 0F),
                    r(1F, 1.8F, -10F, 0F), r(1.5F, 1.6F, -10F, 0F),
                    r(2F, 1.8F, -10F, 0F)))
            .addAnimation("indexFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("indexTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 16F, 0F), r(0.5F, 1.6F, 16F, 0F),
                    r(1F, 1.8F, 16F, 0F), r(1.5F, 1.6F, 16F, 0F),
                    r(2F, 1.8F, 16F, 0F)))
            .addAnimation("thumbFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 14.72F, 0F), r(0.5F, 1.6F, 14.72F, 0F),
                    r(1F, 1.8F, 14.72F, 0F), r(1.5F, 1.6F, 14.72F, 0F),
                    r(2F, 1.8F, 14.72F, 0F)))
            .addAnimation("thumbTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 1.8F, 0F, 0F), r(0.5F, 1.6F, 0F, 0F),
                    r(1F, 1.8F, 0F, 0F), r(1.5F, 1.6F, 0F, 0F),
                    r(2F, 1.8F, 0F, 0F)))
            .build();

    public static final AnimationDefinition GO = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.25F, 0F, -4F, 1F),
                    p(0.48F, 0F, -14F, 1F), p(0.64F, 0F, -18F, 1F),
                    p(0.89F, 0F, -20F, 1F), p(1.2F, 0F, -21.5F, 1F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.25F, 4F, 0F, -4F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    s(0F, 1F, 1F, 1F), s(0.25F, 0.98F, 1.1F, 1F),
                    s(0.48F, 1F, 0.95F, 1F), s(0.64F, 1.07F, 0.62F, 1F),
                    s(0.89F, 1.08F, 0.29F, 0.89F), s(1.2F, 1.11F, 0.075F, 0.74F)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 8F, 13F, 0F), r(0.25F, 11F, 13F, 0F),
                    r(0.48F, 0F, 13F, 0F), r(0.64F, 0F, 13F, 0F),
                    r(0.89F, 0F, 13F, 0F), r(1.2F, 0F, 13F, 0F)))
            .addAnimation("littleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6.8F, 0F, 0F), r(0.25F, 9.8F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("littleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.6F, 0F, 0F), r(0.25F, 8.6F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 6F, 4F, 0F), r(0.25F, 9F, 4F, 0F),
                    r(0.48F, 0F, 4F, 0F), r(0.64F, 0F, 4F, 0F),
                    r(0.89F, 0F, 4F, 0F), r(1.2F, 0F, 4F, 0F)))
            .addAnimation("ringFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5.1F, 0F, 0F), r(0.25F, 8.1F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("ringTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.2F, 0F, 0F), r(0.25F, 7.2F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -3F, 0F), r(0.25F, 7F, -3F, 0F),
                    r(0.48F, 0F, -3F, 0F), r(0.64F, 0F, -3F, 0F),
                    r(0.89F, 0F, -3F, 0F), r(1.2F, 0F, -3F, 0F)))
            .addAnimation("middleFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.4F, 0F, 0F), r(0.25F, 6.4F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("middleTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.8F, 0F, 0F), r(0.25F, 5.8F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3F, -10F, 0F), r(0.25F, 6F, -10F, 0F),
                    r(0.48F, 0F, -10F, 0F), r(0.64F, 0F, -10F, 0F),
                    r(0.89F, 0F, -10F, 0F), r(1.2F, 0F, -10F, 0F)))
            .addAnimation("indexFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.55F, 0F, 0F), r(0.25F, 5.55F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("indexTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 2.1F, 0F, 0F), r(0.25F, 5.1F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5F, 16F, 0F), r(0.25F, 8F, 16F, 0F),
                    r(0.48F, 0F, 16F, 0F), r(0.64F, 0F, 16F, 0F),
                    r(0.89F, 0F, 16F, 0F), r(1.2F, 0F, 16F, 0F)))
            .addAnimation("thumbFold", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4.25F, 14.72F, 0F), r(0.25F, 7.25F, 14.72F, 0F),
                    r(0.48F, 0F, 14.72F, 0F), r(0.64F, 0F, 14.72F, 0F),
                    r(0.89F, 0F, 14.72F, 0F), r(1.2F, 0F, 14.72F, 0F)))
            .addAnimation("thumbTip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 3.5F, 0F, 0F), r(0.25F, 6.5F, 0F, 0F),
                    r(0.48F, 0F, 0F, 0F), r(0.64F, 0F, 0F, 0F),
                    r(0.89F, 0F, 0F, 0F), r(1.2F, 0F, 0F, 0F)))
            .build();

}
