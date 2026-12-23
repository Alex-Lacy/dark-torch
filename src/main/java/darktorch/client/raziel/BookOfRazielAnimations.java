package darktorch.client.raziel;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class BookOfRazielAnimations {
    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6F).looping()
        .addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.POSITION,
            drift(0, 0, 0), drift(1.5F, 0.29F, 0.56F), drift(3, 0, 0.24F),
            drift(4.5F, -0.29F, -0.26F), drift(6, 0, 0)))
        .addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            roll(0, 0), roll(1.5F, 4), roll(4.5F, -4), roll(6, 0)))
        .build();

    public static final AnimationDefinition OPEN = AnimationDefinition.Builder.withLength(0.6F)
        .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, 1, 3), size(0.12F, 1, 2.91F), size(0.3F, 1, 1.83F),
            size(0.47F, 1, 1.06F), size(0.6F, 1, 1)))
        .addAnimation("lid_bottom", new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, 1, 3), size(0.12F, 1, 2.8F), size(0.3F, 1, 2.17F),
            size(0.47F, 1, 1.24F), size(0.6F, 1, 1)))
        .build();

    public static final AnimationDefinition ANSWER = AnimationDefinition.Builder.withLength(1.5F).looping()
        .addAnimation("letters_0", run(0))
        .addAnimation("letters_1", run(0.14F))
        .addAnimation("letters_2", run(0.28F))
        .addAnimation("letters_3", run(0.42F))
        .addAnimation("letters_4", run(0.56F))
        .addAnimation("letters_5", run(0.7F))
        .build();

    public static final AnimationDefinition SEAL_BREAK = AnimationDefinition.Builder.withLength(2F)
        .addAnimation("crack", new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, 0, 0), size(0.48F, 0, 0), size(0.6F, 0.7F, 0.16F),
            size(0.83F, 1, 1), size(0.92F, 2.6F, 1), size(1.15F, 1.4F, 1),
            size(1.54F, 0.65F, 1), size(1.91F, 0, 0), size(2, 0, 0)))
        .build();

    private static AnimationChannel run(float t) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            drift(t, 0, 0), drift(t + 0.16F, -0.85F, 0), drift(t + 0.43F, 0.72F, 0),
            drift(t + 0.77F, 0, 0));
    }

    private static Keyframe drift(float time, float x, float y) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, 0), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe roll(float time, float angle) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(0, 0, angle), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float time, float x, float y) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, 1), AnimationChannel.Interpolations.LINEAR);
    }
}
