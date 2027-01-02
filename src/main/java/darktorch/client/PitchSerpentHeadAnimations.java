package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PitchSerpentHeadAnimations {
    private static Keyframe pos(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe rot(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe scale(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition SURFACE = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, -7F, 0F),
                    rot(0.55F, -24F, 0F, -6F),
                    rot(1F, -9F, 1F, 4F),
                    rot(1.68F, 4F, 0F, -1F),
                    rot(2F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, 0F),
                    pos(0.55F, 0F, -0.45F, 0F),
                    pos(1F, 0F, 1F, 0F),
                    pos(1.68F, 0F, 0F, 0F),
                    pos(2F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, -29F, 0F, 0F),
                    rot(0.55F, -29F, 0F, 0F),
                    rot(1F, -27F, 0F, 0F),
                    rot(1.68F, 7F, 0F, 0F),
                    rot(2F, 0F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, -1F),
                    pos(0.55F, 0F, 0F, -1F),
                    pos(1F, 0F, 0F, -1F),
                    pos(1.68F, 0F, 0F, -1.44F),
                    pos(2F, 0F, 0F, -1.4F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 0.25F),
                    scale(0.55F, 1F, 1F, 0.25F),
                    scale(1F, 1F, 1F, 0.25F),
                    scale(1.68F, 1F, 1F, 0.36F),
                    scale(2F, 1F, 1F, 0.35F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.55F, 0F, 6F, 0F),
                    rot(1F, 0F, -4F, 0F),
                    rot(1.68F, 0F, 1F, 0F),
                    rot(2F, 0F, 0F, 0F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.333333F, 1F),
                    scale(0.55F, 1F, 0.333333F, 1F),
                    scale(1F, 1F, 0.384519F, 1F),
                    scale(1.68F, 1F, 1.19542F, 1F),
                    scale(2F, 1F, 1.04439F, 1F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, -14.5F, 0F, 0F),
                    rot(0.55F, -14.5F, 0F, 0F),
                    rot(1F, -13.5F, 0F, 0F),
                    rot(1.68F, 3.5F, 0F, 0F),
                    rot(2F, 0F, 0F, 0F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 0.333333F, 1F),
                    scale(0.55F, 1F, 0.333333F, 1F),
                    scale(1F, 1F, 0.407786F, 1F),
                    scale(1.68F, 1F, 1.58727F, 1F),
                    scale(2F, 1F, 1.36759F, 1F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, -14.5F, 0F, 0F),
                    rot(0.55F, -14.5F, 0F, 0F),
                    rot(1F, -13.5F, 0F, 0F),
                    rot(1.68F, 3.5F, 0F, 0F),
                    rot(2F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LOOK_ABOUT = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.86F, 9F, -23F, -8F),
                    rot(1.35F, 7F, -25F, -5F),
                    rot(1.56F, 6F, -23F, -3F),
                    rot(1.79F, 4F, -17F, -3F),
                    rot(2.3F, -4F, 5F, 3F),
                    rot(3.1F, 3F, 21F, 8F),
                    rot(4F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, 0F),
                    pos(0.86F, 0F, -0.6F, 0F),
                    pos(1.35F, 0F, -0.5F, 0F),
                    pos(1.56F, 0F, -0.4F, 0F),
                    pos(1.79F, 0F, -0.3F, 0F),
                    pos(2.3F, 0F, 0.2F, 0F),
                    pos(3.1F, 0F, -0.2F, 0F),
                    pos(4F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.86F, -10F, 0F, 0F),
                    rot(1.35F, -6F, 0F, 0F),
                    rot(1.56F, -8F, 0F, 0F),
                    rot(1.79F, -5F, 0F, 0F),
                    rot(2.3F, 4F, 0F, 0F),
                    rot(3.1F, -4F, 0F, 0F),
                    rot(4F, 0F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, -1.4F),
                    pos(0.86F, 0F, 0F, -1.2F),
                    pos(1.35F, 0F, 0F, -4F),
                    pos(1.56F, 0F, 0F, -2.6F),
                    pos(1.79F, 0F, 0F, -4F),
                    pos(2.3F, 0F, 0F, -1.32F),
                    pos(3.1F, 0F, 0F, -1.2F),
                    pos(4F, 0F, 0F, -1.4F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 0.35F),
                    scale(0.86F, 1F, 1F, 0.3F),
                    scale(1.35F, 1F, 1F, 1F),
                    scale(1.56F, 1F, 1F, 0.65F),
                    scale(1.79F, 1F, 1F, 1F),
                    scale(2.3F, 1F, 1F, 0.33F),
                    scale(3.1F, 1F, 1F, 0.3F),
                    scale(4F, 1F, 1F, 0.35F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.86F, 0F, 8F, 0F),
                    rot(1.35F, -14F, 5F, 0F),
                    rot(1.56F, -4F, 3F, 0F),
                    rot(1.79F, -12F, 3F, 0F),
                    rot(2.3F, 0F, -3F, 0F),
                    rot(3.1F, 0F, -8F, 0F),
                    rot(4F, 0F, 0F, 0F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.04439F, 1F),
                    scale(0.86F, 1F, 0.810833F, 1F),
                    scale(1.35F, 1F, 0.906406F, 1F),
                    scale(1.56F, 1F, 0.85894F, 1F),
                    scale(1.79F, 1F, 0.92988F, 1F),
                    scale(2.3F, 1F, 1.13214F, 1F),
                    scale(3.1F, 1F, 0.953173F, 1F),
                    scale(4F, 1F, 1.04439F, 1F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.86F, -5F, 0F, 0F),
                    rot(1.35F, -3F, 0F, 0F),
                    rot(1.56F, -4F, 0F, 0F),
                    rot(1.79F, -2.5F, 0F, 0F),
                    rot(2.3F, 2F, 0F, 0F),
                    rot(3.1F, -2F, 0F, 0F),
                    rot(4F, 0F, 0F, 0F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.36759F, 1F),
                    scale(0.86F, 1F, 1.02788F, 1F),
                    scale(1.35F, 1F, 1.16689F, 1F),
                    scale(1.56F, 1F, 1.09785F, 1F),
                    scale(1.79F, 1F, 1.20104F, 1F),
                    scale(2.3F, 1F, 1.49523F, 1F),
                    scale(3.1F, 1F, 1.23492F, 1F),
                    scale(4F, 1F, 1.36759F, 1F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.86F, -5F, 0F, 0F),
                    rot(1.35F, -3F, 0F, 0F),
                    rot(1.56F, -4F, 0F, 0F),
                    rot(1.79F, -2.5F, 0F, 0F),
                    rot(2.3F, 2F, 0F, 0F),
                    rot(3.1F, -2F, 0F, 0F),
                    rot(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition FOUND = AnimationDefinition.Builder.withLength(1F)
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.13F, -4F, 0F, 1F),
                    rot(0.42F, 1F, 0F, 0F),
                    rot(0.54F, 0F, 0F, 0F),
                    rot(1F, 0F, 0F, 0F)))
            .addAnimation("skull", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, 0F),
                    pos(0.13F, 0F, 0.2F, 0F),
                    pos(0.42F, 0F, 0F, 0F),
                    pos(0.54F, 0F, 0F, 0F),
                    pos(1F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.13F, 3F, 0F, 0F),
                    rot(0.42F, -24F, 0F, 0F),
                    rot(0.54F, -22F, 0F, 0F),
                    rot(1F, -22F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    pos(0F, 0F, 0F, -1.4F),
                    pos(0.13F, 0F, 0F, -1.2F),
                    pos(0.42F, 0F, 0F, -1F),
                    pos(0.54F, 0F, 0F, -1F),
                    pos(1F, 0F, 0F, -1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 0.35F),
                    scale(0.13F, 1F, 1F, 0.3F),
                    scale(0.42F, 1F, 1F, 0.25F),
                    scale(0.54F, 1F, 1F, 0.25F),
                    scale(1F, 1F, 1F, 0.25F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.13F, 0F, -1F, 0F),
                    rot(0.42F, 0F, 0F, 0F),
                    rot(0.54F, 0F, 0F, 0F),
                    rot(1F, 0F, 0F, 0F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.04439F, 1F),
                    scale(0.13F, 1F, 1.11055F, 1F),
                    scale(0.42F, 1F, 0.461162F, 1F),
                    scale(0.54F, 1F, 0.512075F, 1F),
                    scale(1F, 1F, 0.512075F, 1F)))
            .addAnimation("strand_left", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.13F, 1.5F, 0F, 0F),
                    rot(0.42F, -12F, 0F, 0F),
                    rot(0.54F, -11F, 0F, 0F),
                    rot(1F, -11F, 0F, 0F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.36759F, 1F),
                    scale(0.13F, 1F, 1.46383F, 1F),
                    scale(0.42F, 1F, 0.519266F, 1F),
                    scale(0.54F, 1F, 0.593321F, 1F),
                    scale(1F, 1F, 0.593321F, 1F)))
            .addAnimation("strand_right", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rot(0F, 0F, 0F, 0F),
                    rot(0.13F, 1.5F, 0F, 0F),
                    rot(0.42F, -12F, 0F, 0F),
                    rot(0.54F, -11F, 0F, 0F),
                    rot(1F, -11F, 0F, 0F)))
            .build();
}
