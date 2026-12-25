package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WheelFireAnimations {
    private WheelFireAnimations() {}

    public static final AnimationDefinition FLY = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 180F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 360F), AnimationChannel.Interpolations.LINEAR)))
            .build();
}
