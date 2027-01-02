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
            .addAnimation("dawnRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("dawnBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -52.826709F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -26.906174F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("duskRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("duskBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -52.826709F),
                    fold(0.85F, -52.826709F),
                    fold(1.15F, -47.826709F),
                    fold(1.8F, -27.826709F),
                    fold(2F, -26.826709F)))
            .addAnimation("dusk", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 1F, 0.001F),
                    size(0.85F, 0.001F, 1F, 0.001F),
                    size(1.3F, 1F, 1F, 1F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -26.906174F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("noonRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("noonBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -52.826709F)))
            .addAnimation("noon", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -26.906174F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("nightRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("nightBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -52.826709F)))
            .addAnimation("night", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -26.906174F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F)))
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
            .addAnimation("dawnRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("dawnBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -52.826709F),
                    fold(0.29F, -31.826709F),
                    fold(0.48F, -26.826709F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.29F, -26.906174F),
                    fold(0.6F, -8.56678F),
                    fold(0.9F, -2.56678F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.29F, 0.001F, 0.001F, 0.001F),
                    size(0.5F, 1F, 0.21F, 1F),
                    size(0.8F, 1F, 0.571181F, 1F),
                    size(0.9F, 1F, 0.607639F, 1F)))
            .addAnimation("duskRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("duskBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0F, -26.826709F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.97F, -26.906174F),
                    fold(1.28F, -8.56678F),
                    fold(1.58F, -2.56678F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.97F, 0.001F, 0.001F, 0.001F),
                    size(1.18F, 1F, 0.21F, 1F),
                    size(1.48F, 1F, 0.571181F, 1F),
                    size(1.58F, 1F, 0.607639F, 1F)))
            .addAnimation("noonRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("noonBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.36F, -52.826709F),
                    fold(1.65F, -31.826709F),
                    fold(1.84F, -26.826709F)))
            .addAnimation("noon", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.36F, 0.001F, 0.001F, 0.001F),
                    size(1.54F, 0.6F, 0.83F, 0.6F),
                    size(1.68F, 1F, 1F, 1F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(1.65F, -26.906174F),
                    fold(1.96F, -8.56678F),
                    fold(2.26F, -2.56678F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.65F, 0.001F, 0.001F, 0.001F),
                    size(1.86F, 1F, 0.21F, 1F),
                    size(2.16F, 1F, 0.571181F, 1F),
                    size(2.26F, 1F, 0.607639F, 1F)))
            .addAnimation("nightRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F)))
            .addAnimation("nightBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(2.04F, -52.826709F),
                    fold(2.33F, -31.826709F),
                    fold(2.52F, -26.826709F)))
            .addAnimation("night", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.04F, 0.001F, 0.001F, 0.001F),
                    size(2.22F, 0.6F, 0.83F, 0.6F),
                    size(2.36F, 1F, 1F, 1F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(2.33F, -26.906174F),
                    fold(2.64F, -8.56678F),
                    fold(2.94F, -2.56678F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.33F, 0.001F, 0.001F, 0.001F),
                    size(2.54F, 1F, 0.21F, 1F),
                    size(2.84F, 1F, 0.571181F, 1F),
                    size(2.94F, 1F, 0.607639F, 1F)))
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
            .addAnimation("dawnRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F),
                    size(0.35F, 1F, 3.5F, 1F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("dawnBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -26.826709F),
                    fold(0.2F, -26.170212F),
                    fold(0.4F, -24.264986F),
                    fold(0.6F, -21.297526F),
                    fold(0.8F, -17.558309F),
                    fold(1.0F, -13.413354F),
                    fold(1.2F, -9.2684F),
                    fold(1.4F, -5.529182F),
                    fold(1.6F, -2.561723F),
                    fold(1.8F, -0.656496F),
                    fold(2.0F, 0.0F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -2.56678F),
                    fold(0.2F, -2.00326F),
                    fold(0.4F, -0.547082F),
                    fold(0.6F, 1.203712F),
                    fold(0.8F, 2.577118F),
                    fold(1.0F, 3.149637F),
                    fold(1.2F, 2.885683F),
                    fold(1.4F, 2.055585F),
                    fold(1.6F, 1.062283F),
                    fold(1.8F, 0.288946F),
                    fold(2.0F, 0.0F)))
            .addAnimation("dawnFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607639F, 1F),
                    size(0.2F, 1F, 0.614426F, 1F),
                    size(0.4F, 1F, 0.635518F, 1F),
                    size(0.6F, 1F, 0.671969F, 1F),
                    size(0.8F, 1F, 0.722861F, 1F),
                    size(1.0F, 1F, 0.784011F, 1F),
                    size(1.2F, 1F, 0.848593F, 1F),
                    size(1.4F, 1F, 0.908823F, 1F),
                    size(1.6F, 1F, 0.95752F, 1F),
                    size(1.8F, 1F, 0.989082F, 1F),
                    size(2.0F, 1F, 1.0F, 1F)))
            .addAnimation("duskRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F),
                    size(0.35F, 1F, 3.5F, 1F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("duskBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -26.826709F),
                    fold(0.2F, -26.170212F),
                    fold(0.4F, -24.264986F),
                    fold(0.6F, -21.297526F),
                    fold(0.8F, -17.558309F),
                    fold(1.0F, -13.413354F),
                    fold(1.2F, -9.2684F),
                    fold(1.4F, -5.529182F),
                    fold(1.6F, -2.561723F),
                    fold(1.8F, -0.656496F),
                    fold(2.0F, 0.0F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -2.56678F),
                    fold(0.2F, -2.00326F),
                    fold(0.4F, -0.547082F),
                    fold(0.6F, 1.203712F),
                    fold(0.8F, 2.577118F),
                    fold(1.0F, 3.149637F),
                    fold(1.2F, 2.885683F),
                    fold(1.4F, 2.055585F),
                    fold(1.6F, 1.062283F),
                    fold(1.8F, 0.288946F),
                    fold(2.0F, 0.0F)))
            .addAnimation("duskFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607639F, 1F),
                    size(0.2F, 1F, 0.614426F, 1F),
                    size(0.4F, 1F, 0.635518F, 1F),
                    size(0.6F, 1F, 0.671969F, 1F),
                    size(0.8F, 1F, 0.722861F, 1F),
                    size(1.0F, 1F, 0.784011F, 1F),
                    size(1.2F, 1F, 0.848593F, 1F),
                    size(1.4F, 1F, 0.908823F, 1F),
                    size(1.6F, 1F, 0.95752F, 1F),
                    size(1.8F, 1F, 0.989082F, 1F),
                    size(2.0F, 1F, 1.0F, 1F)))
            .addAnimation("noonRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F),
                    size(0.35F, 1F, 3.5F, 1F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("noonBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -26.826709F),
                    fold(0.2F, -26.170212F),
                    fold(0.4F, -24.264986F),
                    fold(0.6F, -21.297526F),
                    fold(0.8F, -17.558309F),
                    fold(1.0F, -13.413354F),
                    fold(1.2F, -9.2684F),
                    fold(1.4F, -5.529182F),
                    fold(1.6F, -2.561723F),
                    fold(1.8F, -0.656496F),
                    fold(2.0F, 0.0F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -2.56678F),
                    fold(0.2F, -2.00326F),
                    fold(0.4F, -0.547082F),
                    fold(0.6F, 1.203712F),
                    fold(0.8F, 2.577118F),
                    fold(1.0F, 3.149637F),
                    fold(1.2F, 2.885683F),
                    fold(1.4F, 2.055585F),
                    fold(1.6F, 1.062283F),
                    fold(1.8F, 0.288946F),
                    fold(2.0F, 0.0F)))
            .addAnimation("noonFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607639F, 1F),
                    size(0.2F, 1F, 0.614426F, 1F),
                    size(0.4F, 1F, 0.635518F, 1F),
                    size(0.6F, 1F, 0.671969F, 1F),
                    size(0.8F, 1F, 0.722861F, 1F),
                    size(1.0F, 1F, 0.784011F, 1F),
                    size(1.2F, 1F, 0.848593F, 1F),
                    size(1.4F, 1F, 0.908823F, 1F),
                    size(1.6F, 1F, 0.95752F, 1F),
                    size(1.8F, 1F, 0.989082F, 1F),
                    size(2.0F, 1F, 1.0F, 1F)))
            .addAnimation("nightRoot", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 3.5F, 1F),
                    size(0.35F, 1F, 3.5F, 1F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("nightBeam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -26.826709F),
                    fold(0.2F, -26.170212F),
                    fold(0.4F, -24.264986F),
                    fold(0.6F, -21.297526F),
                    fold(0.8F, -17.558309F),
                    fold(1.0F, -13.413354F),
                    fold(1.2F, -9.2684F),
                    fold(1.4F, -5.529182F),
                    fold(1.6F, -2.561723F),
                    fold(1.8F, -0.656496F),
                    fold(2.0F, 0.0F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    fold(0.0F, -2.56678F),
                    fold(0.2F, -2.00326F),
                    fold(0.4F, -0.547082F),
                    fold(0.6F, 1.203712F),
                    fold(0.8F, 2.577118F),
                    fold(1.0F, 3.149637F),
                    fold(1.2F, 2.885683F),
                    fold(1.4F, 2.055585F),
                    fold(1.6F, 1.062283F),
                    fold(1.8F, 0.288946F),
                    fold(2.0F, 0.0F)))
            .addAnimation("nightFall", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1F, 0.607639F, 1F),
                    size(0.2F, 1F, 0.614426F, 1F),
                    size(0.4F, 1F, 0.635518F, 1F),
                    size(0.6F, 1F, 0.671969F, 1F),
                    size(0.8F, 1F, 0.722861F, 1F),
                    size(1.0F, 1F, 0.784011F, 1F),
                    size(1.2F, 1F, 0.848593F, 1F),
                    size(1.4F, 1F, 0.908823F, 1F),
                    size(1.6F, 1F, 0.95752F, 1F),
                    size(1.8F, 1F, 0.989082F, 1F),
                    size(2.0F, 1F, 1.0F, 1F)))
            .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.001F, 0.001F, 0.001F),
                    size(0.3F, 0.24F, 0.24F, 0.24F),
                    size(0.95F, 1F, 1F, 1F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.65F, 0.001F, 0.001F, 0.001F),
                    size(1.45F, 1F, 1F, 1F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.45F, 0.001F, 0.001F, 0.001F),
                    size(1.25F, 1F, 1F, 1F)))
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
