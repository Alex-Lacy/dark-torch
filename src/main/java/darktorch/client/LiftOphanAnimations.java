package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class LiftOphanAnimations {
    public static final AnimationDefinition IDLE = idle();
    public static final AnimationDefinition HOLD = hold();
    public static final AnimationDefinition DEATH = death();

    private static AnimationDefinition idle() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(10).looping();
        b.addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                spin(0, 0), spin(10, 360)));
        b.addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.POSITION,
                lift(0, 0), lift(2.5F, 1.4F), lift(5, 0), lift(7.5F, -1.4F), lift(10, 0)));
        for (int i = 3; i < 24; i += 6) {
            float sway = 4;
            if (i % 12 == 3) sway = -4;
            b.addAnimation("palm" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    bend(0, 0), bend(2, sway), bend(4, -sway), bend(7, sway), bend(9, -sway), bend(10, 0)));
        }
        return b.build();
    }

    private static AnimationDefinition hold() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(6);
        b.addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                spin(0, 0), spin(0.3F, 6), spin(0.7F, 30), spin(5.3F, 330), spin(5.7F, 354), spin(6, 360)));
        b.addAnimation("iris", new AnimationChannel(AnimationChannel.Targets.SCALE,
                size(0, 1), size(0.16F, 0.65F), size(0.52F, 1.28F), size(2, 1.1F),
                size(3.2F, 1.25F), size(4, 1.08F), size(5.4F, 1.3F), size(6, 1)));
        for (int i = 3; i < 24; i += 6) {
            float t = i * 0.018F;
            b.addAnimation("palm" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    bend(0, 0), bend(0.7F+t, 89), bend(1.4F+t, 74), bend(3+t, 94),
                    bend(4+t, 80), bend(5+t, 96), bend(6, 0)));
            b.addAnimation("fingers" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    bend(0, 0), bend(0.5F+t, -12), bend(1+t, 53), bend(2+t, 14),
                    bend(3.3F+t, 48), bend(4.4F+t, 21), bend(5+t, 56), bend(6, 0)));
            b.addAnimation("thumb" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    bend(0, 0), bend(1+t, 32), bend(2+t, 8), bend(3.4F+t, 28), bend(5+t, 16), bend(6, 0)));
        }
        return b.build();
    }

    private static AnimationDefinition death() {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(2.2F);
        vanish(b, "eye", 0, 0.24F);
        b.addAnimation("wheel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                spin(0, 0), spin(0.5F, 18), spin(2.2F, 38)));
        for (int i = 0; i < 24; i++) {
            float t = 0.48F + (i * 7 % 11) * 0.065F;
            if (i % 2 == 0) vanish(b, "socket" + i, 0.24F, t);
            if (i % 6 == 0) vanish(b, "thread" + i, 0.34F, t);
            String link = "rim" + i;
            b.addAnimation(link, new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(t, 0), lift(t+0.24F, 3), lift(t+0.62F, -11), lift(t+1, -54)));
            b.addAnimation(link, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    bend(t, 0), bend(t+0.5F, 30+i%4*14), bend(t+1, 175)));
            vanish(b, link, t+0.16F, t+1);
        }
        return b.build();
    }

    private static void vanish(AnimationDefinition.Builder b, String name, float start, float end) {
        b.addAnimation(name, new AnimationChannel(AnimationChannel.Targets.SCALE,
                size(start, 1), size(end, 0)));
    }

    private static Keyframe size(float t, float s) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(s, s, s), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe lift(float t, float y) {
        return new Keyframe(t, KeyframeAnimations.posVec(0, y, 0), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe bend(float t, float x) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, 0, 0), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe spin(float t, float y) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(0, y, 0), AnimationChannel.Interpolations.LINEAR);
    }
}
