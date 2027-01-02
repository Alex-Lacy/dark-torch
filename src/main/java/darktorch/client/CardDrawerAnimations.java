package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class CardDrawerAnimations {
    private CardDrawerAnimations() {}

    public static final AnimationDefinition SHUT = AnimationDefinition.Builder.withLength(3.0F).looping()
            .addAnimation("drawer", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition OPEN = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("drawer", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.08F, KeyframeAnimations.posVec(0F, 0F, -1F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.22F, KeyframeAnimations.posVec(0F, 0F, -9F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.34F, KeyframeAnimations.posVec(0F, 0F, -16.35F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.41F, KeyframeAnimations.posVec(0F, 0F, -15.6F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.47F, KeyframeAnimations.posVec(0F, 0F, -16.16F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.54F, KeyframeAnimations.posVec(0F, 0F, -15.94F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.6F, KeyframeAnimations.posVec(0F, 0F, -16F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition SLAM = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("drawer", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, -16F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.07F, KeyframeAnimations.posVec(0F, 0F, -15.6F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.17F, KeyframeAnimations.posVec(0F, 0F, -11F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.26F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 0F, -0.42F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();
}
