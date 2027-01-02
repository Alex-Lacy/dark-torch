package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class VimanaAnimations {
    private static Keyframe roll(float time, float angle) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(0F, 0F, angle), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe swing(float time, float angle) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(angle, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition MOORED = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -47F),
                    roll(1.5F, -43F),
                    roll(3F, -47F),
                    roll(4.5F, -51F),
                    roll(6F, -47F)))
            .addAnimation("left_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 108F),
                    roll(1.5F, 106F),
                    roll(3F, 103F),
                    roll(4.5F, 109F),
                    roll(6F, 108F)))
            .addAnimation("leftLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.75F, 12F),
                    swing(1.5F, 0F),
                    swing(2.25F, -12F),
                    swing(3F, 0F),
                    swing(3.75F, 12F),
                    swing(4.5F, 0F),
                    swing(5.25F, -12F),
                    swing(6F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 47F),
                    roll(1.5F, 43F),
                    roll(3F, 47F),
                    roll(4.5F, 51F),
                    roll(6F, 47F)))
            .addAnimation("right_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -108F),
                    roll(1.5F, -106F),
                    roll(3F, -103F),
                    roll(4.5F, -109F),
                    roll(6F, -108F)))
            .addAnimation("rightLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.75F, 12F),
                    swing(1.5F, 0F),
                    swing(2.25F, -12F),
                    swing(3F, 0F),
                    swing(3.75F, 12F),
                    swing(4.5F, 0F),
                    swing(5.25F, -12F),
                    swing(6F, 0F)))
            .build();

    public static final AnimationDefinition SAIL = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -30F),
                    roll(0.5F, -39F),
                    roll(1F, -29F),
                    roll(1.5F, -5F),
                    roll(2F, 18F),
                    roll(2.5F, 23F),
                    roll(3F, 7F),
                    roll(3.5F, -14F),
                    roll(4F, -30F)))
            .addAnimation("left_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 18F),
                    roll(0.5F, 3F),
                    roll(1F, -16F),
                    roll(1.5F, -19F),
                    roll(2F, -9F),
                    roll(2.5F, 4F),
                    roll(3F, 22F),
                    roll(3.5F, 28F),
                    roll(4F, 18F)))
            .addAnimation("leftLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.5F, -7F),
                    swing(1F, -12F),
                    swing(1.5F, -8F),
                    swing(2F, 0F),
                    swing(2.5F, 8F),
                    swing(3F, 12F),
                    swing(3.5F, 7F),
                    swing(4F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 30F),
                    roll(0.5F, 39F),
                    roll(1F, 29F),
                    roll(1.5F, 5F),
                    roll(2F, -18F),
                    roll(2.5F, -23F),
                    roll(3F, -7F),
                    roll(3.5F, 14F),
                    roll(4F, 30F)))
            .addAnimation("right_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -18F),
                    roll(0.5F, -3F),
                    roll(1F, 16F),
                    roll(1.5F, 19F),
                    roll(2F, 9F),
                    roll(2.5F, -4F),
                    roll(3F, -22F),
                    roll(3.5F, -28F),
                    roll(4F, -18F)))
            .addAnimation("rightLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.5F, -7F),
                    swing(1F, -12F),
                    swing(1.5F, -8F),
                    swing(2F, 0F),
                    swing(2.5F, 8F),
                    swing(3F, 12F),
                    swing(3.5F, 7F),
                    swing(4F, 0F)))
            .build();

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -47F),
                    roll(0.3333F, -55F),
                    roll(0.6667F, -47F),
                    roll(1F, -29F),
                    roll(1.333F, -44F),
                    roll(1.667F, -30F),
                    roll(2F, 16F),
                    roll(2.333F, 19F),
                    roll(2.667F, -9F),
                    roll(3F, -30F)))
            .addAnimation("left_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 108F),
                    roll(0.3333F, 96F),
                    roll(0.6667F, 66F),
                    roll(1F, 27F),
                    roll(1.333F, 8F),
                    roll(1.667F, -16F),
                    roll(2F, -21F),
                    roll(2.333F, 3F),
                    roll(2.667F, 25F),
                    roll(3F, 18F)))
            .addAnimation("leftLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.3333F, 7F),
                    swing(0.6667F, 10F),
                    swing(1F, -4F),
                    swing(1.333F, -14F),
                    swing(1.667F, -6F),
                    swing(2F, 13F),
                    swing(2.333F, 17F),
                    swing(2.667F, 8F),
                    swing(3F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 47F),
                    roll(0.3333F, 55F),
                    roll(0.6667F, 47F),
                    roll(1F, 29F),
                    roll(1.333F, 44F),
                    roll(1.667F, 30F),
                    roll(2F, -16F),
                    roll(2.333F, -19F),
                    roll(2.667F, 9F),
                    roll(3F, 30F)))
            .addAnimation("right_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -108F),
                    roll(0.3333F, -96F),
                    roll(0.6667F, -66F),
                    roll(1F, -27F),
                    roll(1.333F, -8F),
                    roll(1.667F, 16F),
                    roll(2F, 21F),
                    roll(2.333F, -3F),
                    roll(2.667F, -25F),
                    roll(3F, -18F)))
            .addAnimation("rightLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.3333F, 7F),
                    swing(0.6667F, 10F),
                    swing(1F, -4F),
                    swing(1.333F, -14F),
                    swing(1.667F, -6F),
                    swing(2F, 13F),
                    swing(2.333F, 17F),
                    swing(2.667F, 8F),
                    swing(3F, 0F)))
            .build();

    public static final AnimationDefinition SETTLE = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -30F),
                    roll(0.375F, -22F),
                    roll(0.75F, 9F),
                    roll(1.125F, 15F),
                    roll(1.5F, -12F),
                    roll(1.875F, -43F),
                    roll(2.25F, -53F),
                    roll(2.625F, -42F),
                    roll(3F, -47F)))
            .addAnimation("left_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 18F),
                    roll(0.375F, -2F),
                    roll(0.75F, -19F),
                    roll(1.125F, 1F),
                    roll(1.5F, 32F),
                    roll(1.875F, 56F),
                    roll(2.25F, 85F),
                    roll(2.625F, 115F),
                    roll(3F, 108F)))
            .addAnimation("leftLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.375F, 10F),
                    swing(0.75F, 15F),
                    swing(1.125F, 4F),
                    swing(1.5F, -12F),
                    swing(1.875F, -10F),
                    swing(2.25F, 5F),
                    swing(2.625F, 7F),
                    swing(3F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 30F),
                    roll(0.375F, 22F),
                    roll(0.75F, -9F),
                    roll(1.125F, -15F),
                    roll(1.5F, 12F),
                    roll(1.875F, 43F),
                    roll(2.25F, 53F),
                    roll(2.625F, 42F),
                    roll(3F, 47F)))
            .addAnimation("right_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, -18F),
                    roll(0.375F, 2F),
                    roll(0.75F, 19F),
                    roll(1.125F, -1F),
                    roll(1.5F, -32F),
                    roll(1.875F, -56F),
                    roll(2.25F, -85F),
                    roll(2.625F, -115F),
                    roll(3F, -108F)))
            .addAnimation("rightLamp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    swing(0F, 0F),
                    swing(0.375F, 10F),
                    swing(0.75F, 15F),
                    swing(1.125F, 4F),
                    swing(1.5F, -12F),
                    swing(1.875F, -10F),
                    swing(2.25F, 5F),
                    swing(2.625F, 7F),
                    swing(3F, 0F)))
            .build();
}
