package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class HindererAnimations {
    private HindererAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe lid(float t, float angle) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(angle, 0F, 0F), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe roll(float t, float angle) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(0F, 0F, angle), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe lift(float t, float height) {
        return new Keyframe(t, KeyframeAnimations.posVec(0F, height, 0F), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe shift(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(5.2F).looping()
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.64F, 0F, 0F, 7F),
                    turn(1.3F, 0F, 0F, 10F),
                    turn(1.95F, 0F, 0F, 6F),
                    turn(2.6F, 0F, 0F, 0F),
                    turn(3.25F, 0F, 0F, -6F),
                    turn(3.9F, 0F, 0F, -9F),
                    turn(4.55F, 0F, 0F, -6F),
                    turn(5.2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.64F, -3.36F, 0.58959F, 0F),
                    shift(1.3F, -4.8F, 0.75324F, 0F),
                    shift(1.95F, -2.88F, 0.52309F, 0F),
                    shift(2.6F, 0F, 0F, 0F),
                    shift(3.25F, 2.88F, 0.52309F, 0F),
                    shift(3.9F, 4.32F, 0.70469F, 0F),
                    shift(4.55F, 2.88F, 0.52309F, 0F),
                    shift(5.2F, 0F, 0F, 0F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.64F, 0F, 0F, -7.98F),
                    turn(1.3F, 0F, 0F, -11.4F),
                    turn(1.95F, 0F, 0F, -6.84F),
                    turn(2.6F, 0F, 0F, 0F),
                    turn(3.25F, 0F, 0F, 6.84F),
                    turn(3.9F, 0F, 0F, 10.26F),
                    turn(4.55F, 0F, 0F, 6.84F),
                    turn(5.2F, 0F, 0F, 0F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(1.37F, 0F),
                    lid(1.49F, 86F),
                    lid(1.55F, 86F),
                    lid(1.82F, 0F),
                    lid(4.43F, 0F),
                    lid(4.59F, 86F),
                    lid(4.88F, 0F),
                    lid(5.2F, 0F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(1.37F, 0F),
                    lid(1.49F, -86F),
                    lid(1.55F, -86F),
                    lid(1.82F, 0F),
                    lid(4.43F, 0F),
                    lid(4.59F, -86F),
                    lid(4.88F, 0F),
                    lid(5.2F, 0F)))
            .build();

    // Support height of the rotating rim, sampled at most five degrees apart.
    // A small allowance covers the chord error between samples.

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(2.4F).looping()
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 0F),
                    roll(2.4F, 360F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0F, 0.012F),
                    lift(0.03333F, 0.51063F),
                    lift(0.06667F, 0.81324F),
                    lift(0.08333F, 0.90826F),
                    lift(0.0875F, 0.92681F),
                    lift(0.09167F, 1.05121F),
                    lift(0.1F, 1.29287F),
                    lift(0.13333F, 2.17426F),
                    lift(0.16667F, 2.94351F),
                    lift(0.2F, 4.38428F),
                    lift(0.23333F, 5.69608F),
                    lift(0.24167F, 5.99814F),
                    lift(0.24583F, 6.14472F),
                    lift(0.25F, 6.37223F),
                    lift(0.26667F, 7.33578F),
                    lift(0.3F, 9.13538F),
                    lift(0.31667F, 9.97408F),
                    lift(0.325F, 10.37288F),
                    lift(0.33333F, 10.92555F),
                    lift(0.36667F, 13.15919F),
                    lift(0.4F, 15.20918F),
                    lift(0.40833F, 15.68164F),
                    lift(0.41667F, 16.33472F),
                    lift(0.43333F, 17.64575F),
                    lift(0.46667F, 20.05651F),
                    lift(0.5F, 22.17049F),
                    lift(0.53333F, 24.14997F),
                    lift(0.56667F, 25.85607F),
                    lift(0.6F, 27.50003F),
                    lift(0.63333F, 28.79056F),
                    lift(0.66667F, 29.71783F),
                    lift(0.7F, 30.27478F),
                    lift(0.73333F, 30.45718F),
                    lift(0.76667F, 30.26364F),
                    lift(0.8F, 29.69563F),
                    lift(0.83333F, 28.75747F),
                    lift(0.86667F, 27.45631F),
                    lift(0.9F, 25.80204F),
                    lift(0.93333F, 23.83484F),
                    lift(0.96667F, 21.95902F),
                    lift(1F, 19.77193F),
                    lift(1.03333F, 17.56926F),
                    lift(1.06667F, 15.15853F),
                    lift(1.1F, 12.48829F),
                    lift(1.13333F, 9.57887F),
                    lift(1.16667F, 6.45239F),
                    lift(1.2F, 3.13267F),
                    lift(1.20833F, 2.27548F),
                    lift(1.21667F, 3.02527F),
                    lift(1.23333F, 4.6253F),
                    lift(1.26667F, 8.24541F),
                    lift(1.3F, 11.76513F),
                    lift(1.33333F, 15.05118F),
                    lift(1.36667F, 18.07852F),
                    lift(1.4F, 20.85905F),
                    lift(1.43333F, 23.47618F),
                    lift(1.46667F, 25.77051F),
                    lift(1.5F, 27.72456F),
                    lift(1.53333F, 29.32347F),
                    lift(1.56667F, 30.55506F),
                    lift(1.6F, 31.40996F),
                    lift(1.63333F, 31.88167F),
                    lift(1.66667F, 31.9666F),
                    lift(1.7F, 31.6641F),
                    lift(1.73333F, 30.97647F),
                    lift(1.76667F, 29.90894F),
                    lift(1.8F, 28.46965F),
                    lift(1.83333F, 26.66954F),
                    lift(1.86667F, 24.52231F),
                    lift(1.9F, 22.17049F),
                    lift(1.93333F, 20.05651F),
                    lift(1.96667F, 17.64575F),
                    lift(1.98333F, 16.33472F),
                    lift(1.99167F, 15.68164F),
                    lift(2F, 15.20918F),
                    lift(2.03333F, 13.15919F),
                    lift(2.06667F, 10.92555F),
                    lift(2.075F, 10.37288F),
                    lift(2.08333F, 9.97408F),
                    lift(2.1F, 9.13538F),
                    lift(2.13333F, 7.33578F),
                    lift(2.15F, 6.37223F),
                    lift(2.15417F, 6.14472F),
                    lift(2.15833F, 5.99814F),
                    lift(2.16667F, 5.69608F),
                    lift(2.2F, 4.38428F),
                    lift(2.23333F, 2.94351F),
                    lift(2.26667F, 2.17426F),
                    lift(2.3F, 1.29287F),
                    lift(2.30833F, 1.05121F),
                    lift(2.3125F, 0.92681F),
                    lift(2.31667F, 0.90826F),
                    lift(2.33333F, 0.81324F),
                    lift(2.36667F, 0.51063F),
                    lift(2.4F, 0.012F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    roll(0F, 0F),
                    roll(2.4F, -360F)))
            .build();

    public static final AnimationDefinition SETTLES = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.22F, 0F, 0F, 19F),
                    turn(0.44F, 0F, 0F, 0F),
                    turn(0.63F, 0F, 0F, -11F),
                    turn(0.82F, 0F, 0F, 0F),
                    turn(0.99F, 0F, 0F, 6F),
                    turn(1.14F, 0F, 0F, 0F),
                    turn(1.28F, 0F, 0F, -3F),
                    turn(1.4F, 0F, 0F, 0F),
                    turn(1.47F, 0F, 0F, 1.4F),
                    turn(1.54F, 0F, 0F, 0F),
                    turn(1.6F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.22F, -9.12F, 1.94092F, 0F),
                    shift(0.44F, 0F, 0F, 0F),
                    shift(0.63F, 5.28F, 0.79577F, 0F),
                    shift(0.82F, 0F, 0F, 0F),
                    shift(0.99F, -2.88F, 0.52309F, 0F),
                    shift(1.14F, 0F, 0F, 0F),
                    shift(1.28F, 1.44F, 0.28798F, 0F),
                    shift(1.4F, 0F, 0F, 0F),
                    shift(1.47F, -0.672F, 0.14092F, 0F),
                    shift(1.54F, 0F, 0F, 0F),
                    shift(1.6F, 0F, 0F, 0F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.22F, 0F, 0F, -21.66F),
                    turn(0.44F, 0F, 0F, 0F),
                    turn(0.63F, 0F, 0F, 12.54F),
                    turn(0.82F, 0F, 0F, 0F),
                    turn(0.99F, 0F, 0F, -6.84F),
                    turn(1.14F, 0F, 0F, 0F),
                    turn(1.28F, 0F, 0F, 3.42F),
                    turn(1.4F, 0F, 0F, 0F),
                    turn(1.47F, 0F, 0F, -1.596F),
                    turn(1.54F, 0F, 0F, 0F),
                    turn(1.6F, 0F, 0F, 0F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.19F, 24F),
                    lid(0.43F, 0F),
                    lid(1.32F, 0F),
                    lid(1.42F, 47F),
                    lid(1.6F, 0F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.19F, -24F),
                    lid(0.43F, 0F),
                    lid(1.32F, 0F),
                    lid(1.42F, -47F),
                    lid(1.6F, 0F)))
            .build();

    public static final AnimationDefinition SETTLED = AnimationDefinition.Builder.withLength(4.8F).looping()
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.22F, 0F, 0F, 1.25F),
                    turn(2.4F, 0F, 0F, 0F),
                    turn(3.7F, 0F, 0F, -1F),
                    turn(4.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(1.22F, -0.6F, 0.12637F, 0F),
                    shift(2.4F, 0F, 0F, 0F),
                    shift(3.7F, 0.48F, 0.10182F, 0F),
                    shift(4.8F, 0F, 0F, 0F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.22F, 0F, 0F, -1.425F),
                    turn(2.4F, 0F, 0F, 0F),
                    turn(3.7F, 0F, 0F, 1.14F),
                    turn(4.8F, 0F, 0F, 0F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(2.13F, 0F),
                    lid(2.36F, 86F),
                    lid(2.5F, 86F),
                    lid(2.87F, 0F),
                    lid(4.8F, 0F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(2.13F, 0F),
                    lid(2.36F, -86F),
                    lid(2.5F, -86F),
                    lid(2.87F, 0F),
                    lid(4.8F, 0F)))
            .build();

    public static final AnimationDefinition LEANS = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.12F, -4F, 0F, 0F),
                    turn(0.23F, 0F, 0F, 0F),
                    turn(0.42F, 18F, 0F, 0F),
                    turn(0.6F, 36F, 0F, 0F),
                    turn(0.71F, 32F, 0F, 0F),
                    turn(0.97F, 14F, 0F, 0F),
                    turn(1.19F, 0F, 0F, 0F),
                    turn(1.29F, -2F, 0F, 0F),
                    turn(1.4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.12F, 0F, 0.51177F, 1F),
                    shift(0.23F, 0F, 0F, 0F),
                    shift(0.42F, 0F, 2.08884F, -4F),
                    shift(0.6F, 0F, 3.57766F, -10F),
                    shift(0.71F, 0F, 3.40805F, -9F),
                    shift(0.97F, 0F, 1.70864F, -3F),
                    shift(1.19F, 0F, 0F, 0F),
                    shift(1.29F, 0F, 0.26762F, 0.4F),
                    shift(1.4F, 0F, 0F, 0F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.18F, 8F),
                    lid(0.59F, 31F),
                    lid(0.84F, 16F),
                    lid(1.4F, 0F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.18F, -8F),
                    lid(0.59F, -31F),
                    lid(0.84F, -16F),
                    lid(1.4F, 0F)))
            .build();

    public static final AnimationDefinition FOOLED = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.32F, 0F, 0F, -3F),
                    turn(0.7F, 0F, 0F, 4F),
                    turn(1.14F, 0F, 0F, -2F),
                    turn(1.52F, 0F, 0F, 1F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.32F, 1.44F, 0.28798F, 0F),
                    shift(0.7F, -1.92F, 0.37226F, 0F),
                    shift(1.14F, 0.96F, 0.19782F, 0F),
                    shift(1.52F, -0.48F, 0.10182F, 0F),
                    shift(2F, 0F, 0F, 0F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.32F, 0F, 0F, 3.42F),
                    turn(0.7F, 0F, 0F, -4.56F),
                    turn(1.14F, 0F, 0F, 2.28F),
                    turn(1.52F, 0F, 0F, -1.14F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, 0F),
                    turn(0.23F, 6F, 29F, 0F),
                    turn(0.49F, 5F, 27F, 0F),
                    turn(0.61F, -8F, -29F, 0F),
                    turn(0.87F, -7F, -26F, 0F),
                    turn(0.98F, -21F, 12F, 0F),
                    turn(1.18F, -19F, 11F, 0F),
                    turn(1.49F, 14F, 0F, 0F),
                    turn(2F, 0F, 0F, 0F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(1.14F, 0F),
                    lid(1.5F, 9F),
                    lid(1.85F, 26F),
                    lid(2F, 28.66667F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(1.14F, 0F),
                    lid(1.5F, -9F),
                    lid(1.85F, -26F),
                    lid(2F, -28.66667F)))
            .build();

    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("arc", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.4F, 0F, 0F, 8F),
                    turn(0.86F, 0F, 0F, 0F),
                    turn(1.22F, 0F, 0F, -5F),
                    turn(1.56F, 0F, 0F, 0F),
                    turn(1.84F, 0F, 0F, 2.4F),
                    turn(2.14F, 0F, 0F, 0F),
                    turn(2.4F, 0F, 0F, -0.6F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.4F, -3.84F, 0.65013F, 0F),
                    shift(0.86F, 0F, 0F, 0F),
                    shift(1.22F, 2.4F, 0.45063F, 0F),
                    shift(1.56F, 0F, 0F, 0F),
                    shift(1.84F, -1.152F, 0.23459F, 0F),
                    shift(2.14F, 0F, 0F, 0F),
                    shift(2.4F, 0.288F, 0.06179F, 0F)))
            .addAnimation("needle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.4F, 0F, 0F, -9.12F),
                    turn(0.86F, 0F, 0F, 0F),
                    turn(1.22F, 0F, 0F, 5.7F),
                    turn(1.56F, 0F, 0F, 0F),
                    turn(1.84F, 0F, 0F, -2.736F),
                    turn(2.14F, 0F, 0F, 0F),
                    turn(2.4F, 0F, 0F, 0.684F)))
            .addAnimation("lid_top", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.48F, 14F),
                    lid(0.94F, 39F),
                    lid(1.17F, 33F),
                    lid(1.8F, 73F),
                    lid(2.12F, 86F),
                    lid(2.4F, 86F)))
            .addAnimation("lid_low", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    lid(0F, 0F),
                    lid(0.48F, -14F),
                    lid(0.94F, -39F),
                    lid(1.17F, -33F),
                    lid(1.8F, -73F),
                    lid(2.12F, -86F),
                    lid(2.4F, -86F)))
            .build();
}
