package darktorch.client;

import net.minecraft.client.animation.*;

public final class FatKineAnimations {
    private static Keyframe r(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe p(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe s(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4.8F).looping()
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.8F, -6.0F, 0.0F, 0.0F),
            r(1.7F, 3.0F, 0.0F, 0.0F),
            r(2.1F, 4.0F, 0.0F, 0.0F),
            r(2.45F, 3.0F, 0.0F, 0.0F),
            r(3.4F, 7.0F, 0.0F, 0.0F),
            r(4.8F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 4.0F, 0.0F, 21.0F),
            r(1.7F, 8.0F, 0.0F, -18.0F),
            r(2.1F, 1.0F, 0.0F, -22.0F),
            r(2.45F, 0.0F, 0.0F, -15.0F),
            r(3.4F, 4.0F, 0.0F, 8.0F),
            r(4.8F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("earLeft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F),
            r(1.7F, 0.0F, 0.0F, 0.0F),
            r(2.1F, 0.0F, 0.0F, -31.0F),
            r(2.45F, 0.0F, 0.0F, 0.0F),
            r(3.4F, 0.0F, 0.0F, 0.0F),
            r(4.8F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.SCALE,
            s(0.0F, 1.0F, 1.0F, 1.0F),
            s(0.8F, 1.035F, 1.0F, 1.0F),
            s(1.7F, 1.0F, 1.0F, 1.0F),
            s(2.1F, 1.0F, 1.0F, 1.0F),
            s(2.45F, 1.01F, 1.0F, 1.0F),
            s(3.4F, 1.04F, 1.0F, 1.0F),
            s(4.8F, 1.0F, 1.0F, 1.0F)))
        .build();

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(1.6F).looping()
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 3.0F, 0.0F, 0.0F),
            r(0.2F, -4.0F, 0.0F, 0.0F),
            r(0.4F, 0.0F, 0.0F, 0.0F),
            r(0.6F, 7.0F, 0.0F, 0.0F),
            r(0.8F, 3.0F, 0.0F, 0.0F),
            r(1.0F, -4.0F, 0.0F, 0.0F),
            r(1.2F, 0.0F, 0.0F, 0.0F),
            r(1.4F, 7.0F, 0.0F, 0.0F),
            r(1.6F, 3.0F, 0.0F, 0.0F)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.2F, 0.0F, 0.0F, 14.0F),
            r(0.4F, 0.0F, 0.0F, 18.0F),
            r(0.6F, 0.0F, 0.0F, 14.0F),
            r(0.8F, 0.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, -14.0F),
            r(1.2F, 0.0F, 0.0F, -18.0F),
            r(1.4F, 0.0F, 0.0F, -14.0F),
            r(1.6F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("foreLeft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 28.0F, 0.0F, 0.0F),
            r(0.2F, 8.0F, 0.0F, 0.0F),
            r(0.4F, -12.0F, 0.0F, 0.0F),
            r(0.6F, -33.0F, 0.0F, 0.0F),
            r(0.8F, -43.0F, 0.0F, 0.0F),
            r(1.0F, -14.0F, 0.0F, 0.0F),
            r(1.2F, 28.0F, 0.0F, 0.0F),
            r(1.4F, 43.0F, 0.0F, 0.0F),
            r(1.6F, 28.0F, 0.0F, 0.0F)))
        .addAnimation("foreLeft", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -0.4F, -2.0F),
            p(0.2F, 0.0F, 0.1F, -0.7F),
            p(0.4F, 0.0F, 0.0F, 0.3F),
            p(0.6F, 0.0F, -1.0F, 1.5F),
            p(0.8F, 0.0F, -1.0F, 2.0F),
            p(1.0F, 0.0F, 2.0F, 1.0F),
            p(1.2F, 0.0F, 2.0F, 0.0F),
            p(1.4F, 0.0F, 0.0F, -1.0F),
            p(1.6F, 0.0F, -0.4F, -2.0F)))
        .addAnimation("hindRight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 8.0F, 0.0F, 0.0F),
            r(0.2F, -12.0F, 0.0F, 0.0F),
            r(0.4F, -33.0F, 0.0F, 0.0F),
            r(0.6F, -43.0F, 0.0F, 0.0F),
            r(0.8F, -14.0F, 0.0F, 0.0F),
            r(1.0F, 28.0F, 0.0F, 0.0F),
            r(1.2F, 43.0F, 0.0F, 0.0F),
            r(1.4F, 28.0F, 0.0F, 0.0F),
            r(1.6F, 8.0F, 0.0F, 0.0F)))
        .addAnimation("hindRight", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.1F, -0.7F),
            p(0.2F, 0.0F, 0.0F, 0.3F),
            p(0.4F, 0.0F, -1.0F, 1.5F),
            p(0.6F, 0.0F, -1.0F, 2.0F),
            p(0.8F, 0.0F, 2.0F, 1.0F),
            p(1.0F, 0.0F, 2.0F, 0.0F),
            p(1.2F, 0.0F, 0.0F, -1.0F),
            p(1.4F, 0.0F, -0.4F, -2.0F),
            p(1.6F, 0.0F, 0.1F, -0.7F)))
        .addAnimation("foreRight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -43.0F, 0.0F, 0.0F),
            r(0.2F, -14.0F, 0.0F, 0.0F),
            r(0.4F, 28.0F, 0.0F, 0.0F),
            r(0.6F, 43.0F, 0.0F, 0.0F),
            r(0.8F, 28.0F, 0.0F, 0.0F),
            r(1.0F, 8.0F, 0.0F, 0.0F),
            r(1.2F, -12.0F, 0.0F, 0.0F),
            r(1.4F, -33.0F, 0.0F, 0.0F),
            r(1.6F, -43.0F, 0.0F, 0.0F)))
        .addAnimation("foreRight", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, -1.0F, 2.0F),
            p(0.2F, 0.0F, 2.0F, 1.0F),
            p(0.4F, 0.0F, 2.0F, 0.0F),
            p(0.6F, 0.0F, 0.0F, -1.0F),
            p(0.8F, 0.0F, -0.4F, -2.0F),
            p(1.0F, 0.0F, 0.1F, -0.7F),
            p(1.2F, 0.0F, 0.0F, 0.3F),
            p(1.4F, 0.0F, -1.0F, 1.5F),
            p(1.6F, 0.0F, -1.0F, 2.0F)))
        .addAnimation("hindLeft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, -14.0F, 0.0F, 0.0F),
            r(0.2F, 28.0F, 0.0F, 0.0F),
            r(0.4F, 43.0F, 0.0F, 0.0F),
            r(0.6F, 28.0F, 0.0F, 0.0F),
            r(0.8F, 8.0F, 0.0F, 0.0F),
            r(1.0F, -12.0F, 0.0F, 0.0F),
            r(1.2F, -33.0F, 0.0F, 0.0F),
            r(1.4F, -43.0F, 0.0F, 0.0F),
            r(1.6F, -14.0F, 0.0F, 0.0F)))
        .addAnimation("hindLeft", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 2.0F, 1.0F),
            p(0.2F, 0.0F, 2.0F, 0.0F),
            p(0.4F, 0.0F, 0.0F, -1.0F),
            p(0.6F, 0.0F, -0.4F, -2.0F),
            p(0.8F, 0.0F, 0.1F, -0.7F),
            p(1.0F, 0.0F, 0.0F, 0.3F),
            p(1.2F, 0.0F, -1.0F, 1.5F),
            p(1.4F, 0.0F, -1.0F, 2.0F),
            p(1.6F, 0.0F, 2.0F, 1.0F)))
        .build();

    public static final AnimationDefinition EATEN = AnimationDefinition.Builder.withLength(1.0F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, -9.0F, 0.0F, 0.0F),
            r(0.36F, -26.0F, 0.0F, 0.0F),
            r(0.65F, -43.0F, 0.0F, 0.0F),
            r(0.88F, -58.0F, 0.0F, 0.0F),
            r(1.0F, -65.0F, 0.0F, 0.0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, 12.0F, 0.0F, 0.0F),
            r(0.36F, 23.0F, 0.0F, 0.0F),
            r(0.65F, 6.0F, 0.0F, 0.0F),
            r(0.88F, 0.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("foreLeft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, 14.0F, 0.0F, 0.0F),
            r(0.36F, -46.0F, 0.0F, 0.0F),
            r(0.65F, -59.0F, 0.0F, 0.0F),
            r(0.88F, -18.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("foreRight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, 8.0F, 0.0F, 0.0F),
            r(0.36F, -31.0F, 0.0F, 0.0F),
            r(0.65F, -46.0F, 0.0F, 0.0F),
            r(0.88F, -23.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindLeft", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, -8.0F, 0.0F, 0.0F),
            r(0.36F, -34.0F, 0.0F, 0.0F),
            r(0.65F, -26.0F, 0.0F, 0.0F),
            r(0.88F, 0.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("hindRight", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            r(0.0F, 0.0F, 0.0F, 0.0F),
            r(0.14F, 0.0F, 0.0F, 0.0F),
            r(0.36F, -15.0F, 0.0F, 0.0F),
            r(0.65F, -45.0F, 0.0F, 0.0F),
            r(0.88F, 0.0F, 0.0F, 0.0F),
            r(1.0F, 0.0F, 0.0F, 0.0F)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            p(0.0F, 0.0F, 0.0F, 0.0F),
            p(0.14F, 0.0F, 2.0F, -1.0F),
            p(0.36F, 0.0F, 13.0F, -7.0F),
            p(0.65F, 0.0F, 24.0F, -19.0F),
            p(0.88F, 0.0F, 29.0F, -27.0F),
            p(1.0F, 0.0F, 30.0F, -29.0F)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.SCALE,
            s(0.0F, 1.0F, 1.0F, 1.0F),
            s(0.14F, 1.04F, 0.95F, 1.0F),
            s(0.36F, 0.84F, 0.81F, 1.17F),
            s(0.65F, 0.48F, 0.4F, 0.9F),
            s(0.88F, 0.09F, 0.09F, 0.32F),
            s(1.0F, 0.001F, 0.001F, 0.001F)))
        .build();
}
