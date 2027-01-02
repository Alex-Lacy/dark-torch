package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class ZizWingAnimations {
    public static final AnimationDefinition UNFOLD = unfold();
    public static final AnimationDefinition HOLD = hold();
    public static final AnimationDefinition OPEN = open();

    private static Keyframe turn(float t, float pitch, float yaw) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(pitch, yaw, 0), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float s) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(s, s, s), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe lift(float t, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(0, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationDefinition unfold() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.85F);
        // The pinion starts at zero scale in the layer. scaleVec adds its argument minus one.
        b.addAnimation("pinion", new AnimationChannel(AnimationChannel.Targets.SCALE,
                size(0, 2), size(0.09F, 2.12F), size(0.21F, 1)))
            .addAnimation("pinion", new AnimationChannel(AnimationChannel.Targets.POSITION,
                lift(0, 0, 0), lift(0.09F, 1, 0), lift(0.21F, 2, -1)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.SCALE,
                size(0, 0), size(0.08F, 0), size(0.24F, 0.54F), size(0.45F, 1), size(0.85F, 1)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                lift(0, 0, 2), lift(0.25F, 2, 1), lift(0.52F, 0.9F, 0),
                lift(0.69F, -0.05F, 0), lift(0.77F, 0.12F, 0), lift(0.85F, 0, 0)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                turn(0, 0, -70), turn(0.35F, 0, -38), turn(0.69F, 0, 2), turn(0.85F, 0, 0)));
        for (int i = 0; i < 14; i++) {
            float arc = (i - 6.5F) * 360F / 14F;
            float lag = i * 0.009F;
            b.addAnimation("rib" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0, 25, -arc * 0.94F), turn(0.24F, 38 + i * 2, -arc * 0.74F),
                    turn(0.4F, 41 + i, -arc * 0.42F), turn(0.58F + lag, -0.2F, 0),
                    turn(0.66F + lag, 2, 0), turn(0.85F, 0, 0)));
        }
        return b.build();
    }

    private static AnimationDefinition hold() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(3.2F).looping();

        for (int i = 0; i < 14; i++) {
            float delay = (i % 7) * 0.14F;
            b.addAnimation("covert" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0, 0, 0), turn(0.22F + delay, 1, 0), turn(0.62F + delay, 6, 0),
                    turn(1.3F + delay, 2, 0), turn(1.62F + delay, 4, 0), turn(3.2F, 0, 0)));
            b.addAnimation("bend" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0, 0, 0), turn(0.84F + delay, 3, 0), turn(1.9F + delay, 0.4F, 0), turn(3.2F, 0, 0)));
        }
        return b.build();
    }

    private static AnimationDefinition open() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(0.65F);
        b.addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                lift(0, 0, 0), lift(0.08F, -0.15F, 0), lift(0.36F, 1, 0), lift(0.65F, 6, 0)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.SCALE,
                size(0, 1), size(0.29F, 1), size(0.46F, 0.7F), size(0.65F, 0)));
        for (int i = 0; i < 14; i++) {
            float lag = (i % 4) * 0.016F;
            b.addAnimation("rib" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0, 0, 0), turn(0.07F + lag, 1, 0), turn(0.29F + lag, 48, 12),
                    turn(0.48F, 72 + i % 3 * 5, 27), turn(0.65F, 92, 38)));
        }
        return b.build();
    }
}
