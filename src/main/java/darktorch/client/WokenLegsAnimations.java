package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WokenLegsAnimations {
    private static Keyframe pos(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe tip(float t, float x, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, 0, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe height(float t, float y) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(1, y, 1), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationChannel lean(float side) {
        return new AnimationChannel(Targets.SCALE, height(0, 1), height(0.8F, 1 - side * 0.06F),
                height(1.65F, 0.96F), height(2.4F, 1 + side * 0.06F), height(3.2F, 1));
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("load", new AnimationChannel(Targets.POSITION, pos(0, 0, 0, 0),
                    pos(0.8F, 0.55F, 0, 0), pos(1.65F, 0, -0.3F, 0.2F),
                    pos(2.4F, -0.55F, 0, 0), pos(3.2F, 0, 0, 0)))
            .addAnimation("load", new AnimationChannel(Targets.ROTATION, tip(0, 0, 0), tip(0.8F, 0, 3),
                    tip(1.65F, 2, 0), tip(2.4F, 0, -3), tip(3.2F, 0, 0)))
            .addAnimation("front_left", lean(1))
            .addAnimation("back_left", lean(1))
            .addAnimation("front_right", lean(-1))
            .addAnimation("back_right", lean(-1))
            .build();

    // Diagonal pairs trade places, toes up on the way through.
    private static Keyframe foot(float t, float lift, float stride) {
        return new Keyframe(t, KeyframeAnimations.posVec(0, lift, stride), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe roll(float t, float lift, float bank) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(lift, 0, bank), AnimationChannel.Interpolations.LINEAR);
    }

    private static AnimationChannel step(float side) {
        float a = (1 + side) / 2;
        float b = 1 - a;
        return new AnimationChannel(Targets.POSITION, foot(0, 0, side * 1.8F),
                foot(0.08F, a * 1.25F, side), foot(0.16F, a * 1.9F, 0), foot(0.24F, a * 1.1F, -side),
                foot(0.32F, 0, -side * 1.8F),
                foot(0.4F, b * 1.25F, -side), foot(0.48F, b * 1.9F, 0), foot(0.56F, b * 1.1F, side),
                foot(0.64F, 0, side * 1.8F));
    }

    private static AnimationChannel toe(float side) {
        return new AnimationChannel(Targets.ROTATION, roll(0, 0, 0), roll(0.16F, -8 - side * 8, 3 + side * 3),
                roll(0.32F, 0, 0), roll(0.48F, -8 + side * 8, -3 + side * 3), roll(0.64F, 0, 0));
    }

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(0.64F).looping()
            .addAnimation("load", new AnimationChannel(Targets.POSITION, pos(0, 0, -0.55F, 0),
                    pos(0.16F, -0.65F, 0.35F, 0), pos(0.32F, 0, -0.55F, 0),
                    pos(0.48F, 0.65F, 0.35F, 0), pos(0.64F, 0, -0.55F, 0)))
            .addAnimation("load", new AnimationChannel(Targets.ROTATION, tip(0, 3, 0), tip(0.16F, -1, -6),
                    tip(0.32F, 3, 0), tip(0.48F, -1, 6), tip(0.64F, 3, 0)))
            .addAnimation("front_left", step(1))
            .addAnimation("front_left", toe(1))
            .addAnimation("front_right", step(-1))
            .addAnimation("front_right", toe(-1))
            .addAnimation("back_left", step(-1))
            .addAnimation("back_left", toe(-1))
            .addAnimation("back_right", step(1))
            .addAnimation("back_right", toe(1))
            .build();

    private static AnimationChannel unfold(float t) {
        return new AnimationChannel(Targets.SCALE, height(0, 0.18F), height(t, 0.18F), height(t + 0.22F, 0.63F),
                height(1.16F, 0.64F), height(1.42F, 1.09F), height(1.6F, 1));
    }

    private static AnimationChannel fold(float t) {
        return new AnimationChannel(Targets.SCALE, height(0, 1), height(0.12F, 1.09F), height(0.3F, 0.64F),
                height(t, 0.63F), height(t + 0.15F, 0.18F), height(1.1F, 0.18F));
    }

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("front_left", unfold(0.08F))
            .addAnimation("back_right", unfold(0.33F))
            .addAnimation("back_left", unfold(0.58F))
            .addAnimation("front_right", unfold(0.83F))
            .addAnimation("load", new AnimationChannel(Targets.POSITION, pos(0, 0, -5, 0), pos(0.3F, 0, -4, 0),
                    pos(0.55F, 0, -3.6F, 0), pos(0.8F, 0, -3.2F, 0), pos(1.05F, 0, -2, 0),
                    pos(1.16F, 0, -2.4F, 0), pos(1.42F, 0, 0.8F, 0), pos(1.6F, 0, 0, 0)))
            .addAnimation("load", new AnimationChannel(Targets.ROTATION, tip(0, 0, 0), tip(0.3F, -5, -5),
                    tip(0.55F, 2, 1), tip(0.8F, 5, -5), tip(1.05F, -2, 1), tip(1.42F, 2, 0), tip(1.6F, 0, 0)))
            .build();

    public static final AnimationDefinition SIT = AnimationDefinition.Builder.withLength(1.1F)
            .addAnimation("front_right", fold(0.37F))
            .addAnimation("back_left", fold(0.54F))
            .addAnimation("back_right", fold(0.71F))
            .addAnimation("front_left", fold(0.88F))
            .addAnimation("load", new AnimationChannel(Targets.POSITION, pos(0, 0, 0, 0), pos(0.12F, 0, 0.8F, 0),
                    pos(0.3F, 0, -2.4F, 0), pos(0.37F, 0, -2, 0), pos(0.54F, 0, -3.2F, 0),
                    pos(0.71F, 0, -3.6F, 0), pos(0.88F, 0, -4, 0), pos(1.1F, 0, -5, 0)))
            .addAnimation("load", new AnimationChannel(Targets.ROTATION, tip(0, 0, 0), tip(0.12F, 2, 0),
                    tip(0.37F, -2, 1), tip(0.54F, 5, -5), tip(0.71F, 2, 1), tip(0.88F, -5, -5), tip(1.1F, 0, 0)))
            .build();
}
