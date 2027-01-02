package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class ShiningOneAnimations {
    private ShiningOneAnimations() {}

    private static Keyframe fold(float time, float degrees) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(0F, 0F, degrees), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe size(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe lift(float time, float height) {
        return new Keyframe(time, KeyframeAnimations.posVec(0F, height - 40F, 0F), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition SPLIT = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("light", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0F, 2F)))
            .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("riseARoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("riseBRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("riseCRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("eastRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("westRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("southRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("zenithRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("zenithBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F),
                    size(0.05F, 0.42F, 1.4375F, 0.42F)))
            .addAnimation("riseABlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.1F, -60.945396F),
                    fold(1.32F, -55.945396F),
                    fold(1.8F, -36.945396F),
                    fold(2F, -34.945396F)))
            .addAnimation("riseABlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.1F, 0.001F, 0.001F, 0.001F),
                    size(1.25F, 0.32F, 0.78F, 0.32F),
                    size(2F, 0.64F, 1F, 0.64F)))
            .addAnimation("riseBBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.1F, -60.945396F),
                    fold(1.32F, -55.945396F),
                    fold(1.8F, -36.945396F),
                    fold(2F, -34.945396F)))
            .addAnimation("riseBBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.1F, 0.001F, 0.001F, 0.001F),
                    size(1.25F, 0.32F, 0.78F, 0.32F),
                    size(2F, 0.64F, 1F, 0.64F)))
            .addAnimation("riseCBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.1F, -60.945396F),
                    fold(1.32F, -55.945396F),
                    fold(1.8F, -36.945396F),
                    fold(2F, -34.945396F)))
            .addAnimation("riseCBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.1F, 0.001F, 0.001F, 0.001F),
                    size(1.25F, 0.32F, 0.78F, 0.32F),
                    size(2F, 0.64F, 1F, 0.64F)))
            .addAnimation("eastBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("eastBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -108.565051F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -28.1394F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 0.16F, 1F)))
            .addAnimation("westBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("westBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -108.565051F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -28.1394F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 0.16F, 1F)))
            .addAnimation("southBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("southBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -108.565051F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -28.1394F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 0.16F, 1F)))
            .build();

    public static final AnimationDefinition UNFOLD = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("light", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0F, 2F)))
            .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("riseARoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("riseBRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("riseCRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("eastRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("westRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("southRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("zenithRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F)))
            .addAnimation("zenithBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.42F, 1.4375F, 0.42F),
                    size(1.2F, 0.76F, 1.4375F, 0.76F)))
            .addAnimation("riseABlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -34.945396F),
                    fold(0.65F, -16.945396F),
                    fold(1.6F, 0F)))
            .addAnimation("riseABlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.64F, 1F, 0.64F),
                    size(1.6F, 1F, 1F, 1F)))
            .addAnimation("riseBBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -34.945396F),
                    fold(0.65F, -16.945396F),
                    fold(1.6F, 0F)))
            .addAnimation("riseBBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.64F, 1F, 0.64F),
                    size(1.6F, 1F, 1F, 1F)))
            .addAnimation("riseCBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -34.945396F),
                    fold(0.65F, -16.945396F),
                    fold(1.6F, 0F)))
            .addAnimation("riseCBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.64F, 1F, 0.64F),
                    size(1.6F, 1F, 1F, 1F)))
            .addAnimation("eastBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.14F, 0.001F, 0.001F, 0.001F),
                    size(0.44F, 1F, 1F, 1F)))
            .addAnimation("eastBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.14F, -108.565051F),
                    fold(0.45F, -72.565051F),
                    fold(0.97F, -53.130102F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.46F, -28.1394F),
                    fold(0.92F, 16.527057F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.14F, 1F, 0.16F, 1F),
                    size(0.57F, 1F, 0.46F, 1F),
                    size(1.08F, 1F, 0.607879F, 1F)))
            .addAnimation("westBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.98F, 0.001F, 0.001F, 0.001F),
                    size(1.28F, 1F, 1F, 1F)))
            .addAnimation("westBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.98F, -108.565051F),
                    fold(1.29F, -72.565051F),
                    fold(1.81F, -53.130102F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.3F, -28.1394F),
                    fold(1.76F, 16.527057F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.98F, 1F, 0.16F, 1F),
                    size(1.41F, 1F, 0.46F, 1F),
                    size(1.92F, 1F, 0.607879F, 1F)))
            .addAnimation("southBeam", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.82F, 0.001F, 0.001F, 0.001F),
                    size(2.12F, 1F, 1F, 1F)))
            .addAnimation("southBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.82F, -108.565051F),
                    fold(2.13F, -72.565051F),
                    fold(2.65F, -53.130102F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(2.14F, -28.1394F),
                    fold(2.6F, 16.527057F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.82F, 1F, 0.16F, 1F),
                    size(2.25F, 1F, 0.46F, 1F),
                    size(2.76F, 1F, 0.607879F, 1F)))
            .build();

    public static final AnimationDefinition STAND = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("light", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0.0F, 2.0F),
                    lift(0.2F, 2.929926F),
                    lift(0.4F, 5.628677F),
                    lift(0.6F, 9.83208F),
                    lift(0.8F, 15.128677F),
                    lift(1.0F, 21.0F),
                    lift(1.2F, 26.871323F),
                    lift(1.4F, 32.16792F),
                    lift(1.6F, 36.371323F),
                    lift(1.8F, 39.070074F),
                    lift(2.0F, 40.0F)))
            .addAnimation("zenithBlade", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.76F, 1.4375F, 0.76F),
                    size(1F, 1F, 1.21875F, 1F),
                    size(2F, 1F, 1F, 1F)))
            .addAnimation("riseARoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("riseBRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("riseCRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("eastRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("westRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("southRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("zenithRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1.8F, 1F),
                    size(0.4F, 1F, 1.8F, 1F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("eastBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -53.130102F),
                    fold(0.2F, -51.829916F),
                    fold(0.4F, -48.056629F),
                    fold(0.6F, -42.179596F),
                    fold(0.8F, -34.774103F),
                    fold(1.0F, -26.565051F),
                    fold(1.2F, -18.355999F),
                    fold(1.4F, -10.950506F),
                    fold(1.6F, -5.073473F),
                    fold(1.8F, -1.300186F),
                    fold(2.0F, 0.0F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, 16.527057F),
                    fold(0.2F, 16.733823F),
                    fold(0.4F, 17.199013F),
                    fold(0.6F, 17.433534F),
                    fold(0.8F, 16.733875F),
                    fold(1.0F, 14.616537F),
                    fold(1.2F, 11.209054F),
                    fold(1.4F, 7.20096F),
                    fold(1.6F, 3.50177F),
                    fold(1.8F, 0.923899F),
                    fold(2.0F, 0.003041F)))
            .addAnimation("eastFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607879F, 1F),
                    size(0.2F, 1F, 0.609964F, 1F),
                    size(0.4F, 1F, 0.618996F, 1F),
                    size(0.6F, 1F, 0.6413F, 1F),
                    size(0.8F, 1F, 0.681924F, 1F),
                    size(1.0F, 1F, 0.740474F, 1F),
                    size(1.2F, 1F, 0.810557F, 1F),
                    size(1.4F, 1F, 0.882024F, 1F),
                    size(1.6F, 1F, 0.943645F, 1F),
                    size(1.8F, 1F, 0.985336F, 1F),
                    size(2.0F, 1F, 1.000075F, 1F)))
            .addAnimation("westBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -53.130102F),
                    fold(0.2F, -51.829916F),
                    fold(0.4F, -48.056629F),
                    fold(0.6F, -42.179596F),
                    fold(0.8F, -34.774103F),
                    fold(1.0F, -26.565051F),
                    fold(1.2F, -18.355999F),
                    fold(1.4F, -10.950506F),
                    fold(1.6F, -5.073473F),
                    fold(1.8F, -1.300186F),
                    fold(2.0F, 0.0F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, 16.527057F),
                    fold(0.2F, 16.733823F),
                    fold(0.4F, 17.199013F),
                    fold(0.6F, 17.433534F),
                    fold(0.8F, 16.733875F),
                    fold(1.0F, 14.616537F),
                    fold(1.2F, 11.209054F),
                    fold(1.4F, 7.20096F),
                    fold(1.6F, 3.50177F),
                    fold(1.8F, 0.923899F),
                    fold(2.0F, 0.003041F)))
            .addAnimation("westFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607879F, 1F),
                    size(0.2F, 1F, 0.609964F, 1F),
                    size(0.4F, 1F, 0.618996F, 1F),
                    size(0.6F, 1F, 0.6413F, 1F),
                    size(0.8F, 1F, 0.681924F, 1F),
                    size(1.0F, 1F, 0.740474F, 1F),
                    size(1.2F, 1F, 0.810557F, 1F),
                    size(1.4F, 1F, 0.882024F, 1F),
                    size(1.6F, 1F, 0.943645F, 1F),
                    size(1.8F, 1F, 0.985336F, 1F),
                    size(2.0F, 1F, 1.000075F, 1F)))
            .addAnimation("southBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -53.130102F),
                    fold(0.2F, -51.829916F),
                    fold(0.4F, -48.056629F),
                    fold(0.6F, -42.179596F),
                    fold(0.8F, -34.774103F),
                    fold(1.0F, -26.565051F),
                    fold(1.2F, -18.355999F),
                    fold(1.4F, -10.950506F),
                    fold(1.6F, -5.073473F),
                    fold(1.8F, -1.300186F),
                    fold(2.0F, 0.0F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, 16.527057F),
                    fold(0.2F, 16.733823F),
                    fold(0.4F, 17.199013F),
                    fold(0.6F, 17.433534F),
                    fold(0.8F, 16.733875F),
                    fold(1.0F, 14.616537F),
                    fold(1.2F, 11.209054F),
                    fold(1.4F, 7.20096F),
                    fold(1.6F, 3.50177F),
                    fold(1.8F, 0.923899F),
                    fold(2.0F, 0.003041F)))
            .addAnimation("southFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607879F, 1F),
                    size(0.2F, 1F, 0.609964F, 1F),
                    size(0.4F, 1F, 0.618996F, 1F),
                    size(0.6F, 1F, 0.6413F, 1F),
                    size(0.8F, 1F, 0.681924F, 1F),
                    size(1.0F, 1F, 0.740474F, 1F),
                    size(1.2F, 1F, 0.810557F, 1F),
                    size(1.4F, 1F, 0.882024F, 1F),
                    size(1.6F, 1F, 0.943645F, 1F),
                    size(1.8F, 1F, 0.985336F, 1F),
                    size(2.0F, 1F, 1.000075F, 1F)))
            .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F),
                    size(0.3F, 0.24F, 0.24F, 0.24F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.57F, 0.001F, 0.001F, 0.001F),
                    size(2.0F, 1F, 1F, 1F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.49F, 0.001F, 0.001F, 0.001F),
                    size(1.9F, 1F, 1F, 1F)))
            .build();

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 360F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(6F, KeyframeAnimations.degreeVec(0F, -360F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(2.4F, 1F, 1F, 1F),
                    size(2.7F, 0.92F, 0.92F, 0.92F),
                    size(3F, 1.18F, 1.18F, 1.18F),
                    size(3.35F, 1.06F, 1.06F, 1.06F),
                    size(4F, 1F, 1F, 1F),
                    size(6F, 1F, 1F, 1F)))
            .build();

}
