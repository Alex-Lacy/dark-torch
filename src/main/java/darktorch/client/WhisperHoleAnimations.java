package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WhisperHoleAnimations {
    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4.0F).looping()
        .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 0.01F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.65F, KeyframeAnimations.scaleVec(1.0F, 0.01F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0F, 0.11F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.25F, KeyframeAnimations.scaleVec(1.0F, 0.01F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4.0F, KeyframeAnimations.scaleVec(1.0F, 0.01F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.43F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.22F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition LOOK = AnimationDefinition.Builder.withLength(2.0F)
        .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 0.01F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.38F, KeyframeAnimations.scaleVec(1.0F, 0.02F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.63F, KeyframeAnimations.scaleVec(1.0F, 0.43F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.scaleVec(1.0F, 0.49F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.07F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.52F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.scaleVec(1.0F, 0.08F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.65F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(0.1F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.24F, KeyframeAnimations.posVec(-0.38F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(-0.38F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.62F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.62F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition TONGUE = AnimationDefinition.Builder.withLength(2.5F)
        .addAnimation("base", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.629F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.819F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.26F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.739F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.549F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.629F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.819F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.26F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.739F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.549F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.629F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.819F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.26F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.739F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.549F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("hinge", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.57F, KeyframeAnimations.posVec(0.0F, 0.0F, -3.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.posVec(0.0F, 0.0F, -4.1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.26F, KeyframeAnimations.posVec(0.0F, 0.0F, -3.7F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.posVec(0.0F, 0.0F, -2.75F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("curl", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.57F, KeyframeAnimations.posVec(0.0F, 0.0F, -3.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.95F, KeyframeAnimations.posVec(0.0F, 0.0F, -4.1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.26F, KeyframeAnimations.posVec(0.0F, 0.0F, -3.7F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.57F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.posVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.posVec(0.0F, 0.0F, -2.75F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.005F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.68F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.31F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.68F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("hinge", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.58F, KeyframeAnimations.degreeVec(14.0F, -12.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.94F, KeyframeAnimations.degreeVec(-19.0F, 18.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.28F, KeyframeAnimations.degreeVec(9.0F, -11.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.57F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.68F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("curl", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-42.0F, -18.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.97F, KeyframeAnimations.degreeVec(44.0F, 21.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.28F, KeyframeAnimations.degreeVec(-39.0F, -19.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.57F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.68F, KeyframeAnimations.degreeVec(-14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("key", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.04F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.28F, KeyframeAnimations.scaleVec(1.999F, 1.999F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.12F, KeyframeAnimations.scaleVec(1.999F, 1.999F, 1.999F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.37F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("key", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 4.0F, -14.13F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.04F, KeyframeAnimations.posVec(0.0F, 4.0F, -14.13F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.47F, KeyframeAnimations.posVec(0.0F, 0.0F, -14.13F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.68F, KeyframeAnimations.posVec(0.0F, 0.45F, -14.13F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.03F, KeyframeAnimations.posVec(0.0F, 0.0F, -7.53F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.38F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("key", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.28F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.57F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(-12.0F, 0.0F, 19.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.13F, KeyframeAnimations.degreeVec(-23.0F, 0.0F, -12.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.38F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();
}
