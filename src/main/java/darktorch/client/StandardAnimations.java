package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class StandardAnimations {
    private StandardAnimations() {}

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe lift(float time, float height) {
        return new Keyframe(time, KeyframeAnimations.posVec(0.0F, height, 0.0F), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition PLANT = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0.0F, 3.0F),
                    lift(0.24F, 6.0F),
                    lift(0.34F, 5.0F),
                    lift(0.41F, 2.8F),
                    lift(0.45F, -0.9F),
                    lift(0.5F, 0.15F),
                    lift(0.58F, 0.0F),
                    lift(1.6F, 0.0F)))
            .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, -11.0F, 0.0F, -7.0F),
                    rotate(0.25F, -16.0F, 0.0F, -10.0F),
                    rotate(0.41F, -4.0F, 0.0F, -2.0F),
                    rotate(0.45F, 2.0F, 0.0F, 2.0F),
                    rotate(0.51F, -2.0F, 0.0F, -2.0F),
                    rotate(0.59F, 1.0F, 0.0F, 1.0F),
                    rotate(0.7F, -0.5F, 0.0F, -0.5F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("hoist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 28.0F, 0.0F),
                    rotate(0.29F, 0.0F, 42.0F, 0.0F),
                    rotate(0.49F, 0.0F, -12.0F, 0.0F),
                    rotate(0.69F, 0.0F, 9.0F, 0.0F),
                    rotate(1.0F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("field", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 34.0F, 0.0F),
                    rotate(0.355F, 0.0F, 27.0F, 0.0F),
                    rotate(0.555F, 0.0F, -12.0F, 0.0F),
                    rotate(0.755F, 0.0F, 9.0F, 0.0F),
                    rotate(1.065F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, -14.259F, 0.0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 20.0F, 0.0F),
                    rotate(0.42F, 0.0F, 14.0F, 0.0F),
                    rotate(0.62F, 0.0F, -12.0F, 0.0F),
                    rotate(0.82F, 0.0F, 9.0F, 0.0F),
                    rotate(1.13F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, -7.349F, 0.0F)))
            .addAnimation("seam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -25.0F, 0.0F),
                    rotate(0.485F, 0.0F, -22.0F, 0.0F),
                    rotate(0.685F, 0.0F, -12.0F, 0.0F),
                    rotate(0.885F, 0.0F, 9.0F, 0.0F),
                    rotate(1.195F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, 9.346F, 0.0F)))
            .addAnimation("fork", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -40.0F, 0.0F),
                    rotate(0.55F, 0.0F, -36.0F, 0.0F),
                    rotate(0.75F, 0.0F, -12.0F, 0.0F),
                    rotate(0.95F, 0.0F, 9.0F, 0.0F),
                    rotate(1.26F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, 22.975F, 0.0F)))
            .addAnimation("tails", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -25.0F, 0.0F),
                    rotate(0.615F, 0.0F, -25.0F, 0.0F),
                    rotate(0.815F, 0.0F, -12.0F, 0.0F),
                    rotate(1.015F, 0.0F, 9.0F, 0.0F),
                    rotate(1.325F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, 20.213F, 0.0F)))
            .addAnimation("taper", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 10.0F, 0.0F),
                    rotate(0.68F, 0.0F, 12.0F, 0.0F),
                    rotate(0.88F, 0.0F, -12.0F, 0.0F),
                    rotate(1.08F, 0.0F, 9.0F, 0.0F),
                    rotate(1.39F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, -0.572F, 0.0F)))
            .addAnimation("points", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 18.0F, 0.0F),
                    rotate(0.745F, 0.0F, 20.0F, 0.0F),
                    rotate(0.945F, 0.0F, -12.0F, 0.0F),
                    rotate(1.145F, 0.0F, 9.0F, 0.0F),
                    rotate(1.455F, 0.0F, -6.0F, 0.0F),
                    rotate(1.6F, 0.0F, -25.501F, 0.0F)))
            .build();

    public static final AnimationDefinition STREAM = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("hoist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 0.0F, 0.0F),
                    rotate(0.4F, 0.0F, 10.607F, 0.0F),
                    rotate(0.8F, 0.0F, 15.0F, 0.0F),
                    rotate(1.2F, 0.0F, 10.607F, 0.0F),
                    rotate(1.6F, 0.0F, 0.0F, 0.0F),
                    rotate(2.0F, 0.0F, -10.607F, 0.0F),
                    rotate(2.4F, 0.0F, -15.0F, 0.0F),
                    rotate(2.8F, 0.0F, -10.607F, 0.0F),
                    rotate(3.2F, 0.0F, -0.0F, 0.0F)))
            .addAnimation("field", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -14.259F, 0.0F),
                    rotate(0.4F, 0.0F, -12.354F, 0.0F),
                    rotate(0.8F, 0.0F, -3.213F, 0.0F),
                    rotate(1.2F, 0.0F, 7.811F, 0.0F),
                    rotate(1.6F, 0.0F, 14.259F, 0.0F),
                    rotate(2.0F, 0.0F, 12.354F, 0.0F),
                    rotate(2.4F, 0.0F, 3.213F, 0.0F),
                    rotate(2.8F, 0.0F, -7.811F, 0.0F),
                    rotate(3.2F, 0.0F, -14.259F, 0.0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -7.349F, 0.0F),
                    rotate(0.4F, 0.0F, -16.457F, 0.0F),
                    rotate(0.8F, 0.0F, -15.925F, 0.0F),
                    rotate(1.2F, 0.0F, -6.064F, 0.0F),
                    rotate(1.6F, 0.0F, 7.349F, 0.0F),
                    rotate(2.0F, 0.0F, 16.457F, 0.0F),
                    rotate(2.4F, 0.0F, 15.925F, 0.0F),
                    rotate(2.8F, 0.0F, 6.064F, 0.0F),
                    rotate(3.2F, 0.0F, -7.349F, 0.0F)))
            .addAnimation("seam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 9.346F, 0.0F),
                    rotate(0.4F, 0.0F, -6.275F, 0.0F),
                    rotate(0.8F, 0.0F, -18.221F, 0.0F),
                    rotate(1.2F, 0.0F, -19.493F, 0.0F),
                    rotate(1.6F, 0.0F, -9.346F, 0.0F),
                    rotate(2.0F, 0.0F, 6.275F, 0.0F),
                    rotate(2.4F, 0.0F, 18.221F, 0.0F),
                    rotate(2.8F, 0.0F, 19.493F, 0.0F),
                    rotate(3.2F, 0.0F, 9.346F, 0.0F)))
            .addAnimation("fork", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 22.975F, 0.0F),
                    rotate(0.4F, 0.0F, 13.0F, 0.0F),
                    rotate(0.8F, 0.0F, -4.59F, 0.0F),
                    rotate(1.2F, 0.0F, -19.491F, 0.0F),
                    rotate(1.6F, 0.0F, -22.975F, 0.0F),
                    rotate(2.0F, 0.0F, -13.0F, 0.0F),
                    rotate(2.4F, 0.0F, 4.59F, 0.0F),
                    rotate(2.8F, 0.0F, 19.491F, 0.0F),
                    rotate(3.2F, 0.0F, 22.975F, 0.0F)))
            .addAnimation("tails", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 20.213F, 0.0F),
                    rotate(0.4F, 0.0F, 26.286F, 0.0F),
                    rotate(0.8F, 0.0F, 16.96F, 0.0F),
                    rotate(1.2F, 0.0F, -2.3F, 0.0F),
                    rotate(1.6F, 0.0F, -20.213F, 0.0F),
                    rotate(2.0F, 0.0F, -26.286F, 0.0F),
                    rotate(2.4F, 0.0F, -16.96F, 0.0F),
                    rotate(2.8F, 0.0F, 2.3F, 0.0F),
                    rotate(3.2F, 0.0F, 20.213F, 0.0F)))
            .addAnimation("taper", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -0.572F, 0.0F),
                    rotate(0.4F, 0.0F, 20.344F, 0.0F),
                    rotate(0.8F, 0.0F, 29.343F, 0.0F),
                    rotate(1.2F, 0.0F, 21.153F, 0.0F),
                    rotate(1.6F, 0.0F, 0.572F, 0.0F),
                    rotate(2.0F, 0.0F, -20.344F, 0.0F),
                    rotate(2.4F, 0.0F, -29.343F, 0.0F),
                    rotate(2.8F, 0.0F, -21.153F, 0.0F),
                    rotate(3.2F, 0.0F, -0.572F, 0.0F)))
            .addAnimation("points", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -25.501F, 0.0F),
                    rotate(0.4F, 0.0F, -3.999F, 0.0F),
                    rotate(0.8F, 0.0F, 19.846F, 0.0F),
                    rotate(1.2F, 0.0F, 32.066F, 0.0F),
                    rotate(1.6F, 0.0F, 25.501F, 0.0F),
                    rotate(2.0F, 0.0F, 3.999F, 0.0F),
                    rotate(2.4F, 0.0F, -19.846F, 0.0F),
                    rotate(2.8F, 0.0F, -32.066F, 0.0F),
                    rotate(3.2F, 0.0F, -25.501F, 0.0F)))
            .build();

    public static final AnimationDefinition STRUCK = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 0.0F, 0.0F),
                    rotate(0.09F, -4.0F, 6.0F, 9.0F),
                    rotate(0.22F, 2.0F, -4.0F, -5.0F),
                    rotate(0.38F, -1.0F, 2.0F, 2.0F),
                    rotate(0.56F, 0.0F, 0.0F, -1.0F),
                    rotate(0.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("hoist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 0.0F, 0.0F),
                    rotate(0.11F, 0.0F, 12.0F, 0.0F),
                    rotate(0.27F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("field", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -14.259F, 0.0F),
                    rotate(0.165F, 0.0F, 12.0F, 0.0F),
                    rotate(0.325F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, -14.259F, 0.0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -7.349F, 0.0F),
                    rotate(0.22F, 0.0F, 12.0F, 0.0F),
                    rotate(0.38F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, -7.349F, 0.0F)))
            .addAnimation("seam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 9.346F, 0.0F),
                    rotate(0.275F, 0.0F, 12.0F, 0.0F),
                    rotate(0.435F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, 9.346F, 0.0F)))
            .addAnimation("fork", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 22.975F, 0.0F),
                    rotate(0.33F, 0.0F, 12.0F, 0.0F),
                    rotate(0.49F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, 22.975F, 0.0F)))
            .addAnimation("tails", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 20.213F, 0.0F),
                    rotate(0.385F, 0.0F, 12.0F, 0.0F),
                    rotate(0.545F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, 20.213F, 0.0F)))
            .addAnimation("taper", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -0.572F, 0.0F),
                    rotate(0.44F, 0.0F, 12.0F, 0.0F),
                    rotate(0.6F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, -0.572F, 0.0F)))
            .addAnimation("points", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -25.501F, 0.0F),
                    rotate(0.495F, 0.0F, 12.0F, 0.0F),
                    rotate(0.655F, 0.0F, -10.0F, 0.0F),
                    rotate(0.8F, 0.0F, -25.501F, 0.0F)))
            .build();

    public static final AnimationDefinition FALL = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    lift(0.0F, 0.0F),
                    lift(0.65F, 1.0F),
                    lift(0.95F, 2.5F),
                    lift(1.25F, 2.5F),
                    lift(1.7F, 2.5F)))
            .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 0.0F, 0.0F),
                    rotate(0.15F, 0.0F, 0.0F, -4.0F),
                    rotate(0.5F, 0.0F, 0.0F, 15.0F),
                    rotate(0.8F, 0.0F, 0.0F, 50.0F),
                    rotate(0.99F, 0.0F, 0.0F, 90.0F),
                    rotate(1.11F, 0.0F, 0.0F, 84.0F),
                    rotate(1.27F, 0.0F, 0.0F, 90.0F),
                    rotate(1.36F, 0.0F, 0.0F, 89.0F),
                    rotate(1.48F, 0.0F, 0.0F, 90.0F),
                    rotate(1.7F, 0.0F, 0.0F, 90.0F)))
            .addAnimation("hoist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 0.0F, 0.0F),
                    rotate(0.5F, 0.0F, 5.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 1.0F, 0.0F),
                    rotate(1.14F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, -1.78F, 0.0F)))
            .addAnimation("field", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -14.259F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.18F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -7.349F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.22F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("seam", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 9.346F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.26F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("fork", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 22.975F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.3F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("tails", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, 20.213F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.34F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("taper", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -0.572F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.38F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("points", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0.0F, 0.0F, -25.501F, 0.0F),
                    rotate(0.5F, 0.0F, 0.0F, 0.0F),
                    rotate(0.84F, 0.0F, 0.0F, 0.0F),
                    rotate(0.99F, 0.0F, 0.0F, 0.0F),
                    rotate(1.42F, 0.0F, 0.0F, 0.0F),
                    rotate(1.7F, 0.0F, 0.0F, 0.0F)))
            .build();
}
