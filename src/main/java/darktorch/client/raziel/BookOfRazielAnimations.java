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
        .addAnimation("letters_0", wave(0))
        .addAnimation("letters_1", wave(1))
        .addAnimation("letters_2", wave(2))
        .addAnimation("letters_3", wave(3))
        .addAnimation("letters_4", wave(4))
        .addAnimation("letters_5", wave(5))
        .build();

    public static final AnimationDefinition SEAL_BREAK = AnimationDefinition.Builder.withLength(2F)
        .addAnimation("crack", new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, 0, 0), size(0.48F, 0, 0), size(0.6F, 0.42F, 0.13F),
            size(0.87F, 0.78F, 1), size(0.99F, 1.23F, 1), size(1.21F, 0.92F, 1),
            size(1.42F, 1.05F, 1), size(1.68F, 0.5F, 0.49F), size(1.91F, 0, 0), size(2, 0, 0)))
        .build();

    // Each quarter second the brightest line hands off to the one below it.
    private static AnimationChannel wave(int row) {
        return new AnimationChannel(AnimationChannel.Targets.SCALE,
            pulse(0, row), pulse(1, row), pulse(2, row), pulse(3, row),
            pulse(4, row), pulse(5, row), pulse(6, row));
    }

    private static Keyframe pulse(int beat, int row) {
        int phase = (beat + 6 - row) % 6;
        float t = beat * 0.25F;
        if (phase == 0) return size(t, 1.05F, 1.76F);
        if (phase == 1) return size(t, 0.94F, 0.97F);
        if (phase == 2) return size(t, 0.78F, 0.51F);
        if (phase == 3) return size(t, 0.53F, 0.28F);
        if (phase == 4) return size(t, 0.61F, 0.35F);
        return size(t, 0.81F, 0.66F);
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
