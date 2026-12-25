package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PaleFishAnimations {
    private PaleFishAnimations() {}

    public static final AnimationDefinition SWIM = AnimationDefinition.Builder.withLength(1.8F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(1.44F, 6F, 3.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(-1.44F, -6F, -3.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("stem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(0F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(0F, 14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 17F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(0F, 0.45F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0F, -0.35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-4.9F, 9.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(4.9F, -9.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-4.9F, -9.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(4.9F, 9.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition DART = AnimationDefinition.Builder.withLength(0.8F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1143F, KeyframeAnimations.degreeVec(2.88F, 12F, 7.2F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2286F, KeyframeAnimations.degreeVec(-6.48F, -27F, -16.2F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3429F, KeyframeAnimations.degreeVec(4.32F, 18F, 10.8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4571F, KeyframeAnimations.degreeVec(-2.64F, -11F, -6.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5714F, KeyframeAnimations.degreeVec(1.44F, 6F, 3.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6857F, KeyframeAnimations.degreeVec(-0.72F, -3F, -1.8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("stem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1143F, KeyframeAnimations.degreeVec(0F, 23F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2286F, KeyframeAnimations.degreeVec(0F, -36F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3429F, KeyframeAnimations.degreeVec(0F, 34F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4571F, KeyframeAnimations.degreeVec(0F, -25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5714F, KeyframeAnimations.degreeVec(0F, 18F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6857F, KeyframeAnimations.degreeVec(0F, -9F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1143F, KeyframeAnimations.degreeVec(0F, 18F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2286F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3429F, KeyframeAnimations.degreeVec(0F, -39F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4571F, KeyframeAnimations.degreeVec(0F, 34F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5714F, KeyframeAnimations.degreeVec(0F, -24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6857F, KeyframeAnimations.degreeVec(0F, 9F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0F, 0.45F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(0F, -0.35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1143F, KeyframeAnimations.degreeVec(8.05F, -16.1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2286F, KeyframeAnimations.degreeVec(-12.6F, 25.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3429F, KeyframeAnimations.degreeVec(11.9F, -23.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4571F, KeyframeAnimations.degreeVec(-8.75F, 17.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5714F, KeyframeAnimations.degreeVec(6.3F, -12.6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6857F, KeyframeAnimations.degreeVec(-3.15F, 6.3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1143F, KeyframeAnimations.degreeVec(8.05F, 16.1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2286F, KeyframeAnimations.degreeVec(-12.6F, -25.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3429F, KeyframeAnimations.degreeVec(11.9F, 23.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4571F, KeyframeAnimations.degreeVec(-8.75F, -17.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5714F, KeyframeAnimations.degreeVec(6.3F, 12.6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6857F, KeyframeAnimations.degreeVec(-3.15F, -6.3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition FLOP = AnimationDefinition.Builder.withLength(0.7F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 84F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(0F, -24F, 72F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0F, 4F, 86F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(0F, 27F, 97.5F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 84F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("stem", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(0F, 31F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(0F, -30F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(0F, 35F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(0F, -39F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, -2.6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(0F, 0.1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(0F, -2.3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(0F, -2.6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(10.85F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-10.5F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(10.85F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-10.5F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();
}
