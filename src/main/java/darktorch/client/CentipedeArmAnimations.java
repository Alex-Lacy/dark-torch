package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class CentipedeArmAnimations {
    private CentipedeArmAnimations() {}

    public static final AnimationDefinition CARRY = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 3F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, -3F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, -2F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.4F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition STREAM = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -19F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, -24F, -17F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -22F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, -16F, -9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, -19F, -12F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 13F, 8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 16F, 11F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 14F, 8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 11F, 7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 13F, 8F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(36F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(47F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(55F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition LIFT = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, -6F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.59F, KeyframeAnimations.degreeVec(0F, -9F, -38F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.91F, KeyframeAnimations.degreeVec(0F, 2F, -64F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, -59F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 0F, -6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.59F, KeyframeAnimations.degreeVec(0F, 0F, -29F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.91F, KeyframeAnimations.degreeVec(0F, 0F, -33F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, -30F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.59F, KeyframeAnimations.degreeVec(0F, 8F, 51F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.91F, KeyframeAnimations.degreeVec(0F, 0F, 99F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, 89F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.59F, KeyframeAnimations.degreeVec(24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.91F, KeyframeAnimations.degreeVec(-16F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition OPEN = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 6F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 11F, -7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 14F, -22F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 7F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 4F, -8F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, -10F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(13F, 0F, -22F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(8F, 0F, -8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(5F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(-4.5F, 0F, -16F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(-16.5F, 0F, -75F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(-24F, 0F, -104F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(-16.5F, 0F, -88F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(-12F, 0F, -81F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, -14.08F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -66F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, -91.52F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -77.44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, -71.28F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(-1.5F, 0F, -15.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(-5.5F, 0F, -71.25F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(-8F, 0F, -98.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(-5.5F, 0F, -83.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(-4F, 0F, -76.95F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, -14.72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -69F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, -95.68F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -80.96F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, -74.52F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(1.5F, 0F, -14.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(5.5F, 0F, -67.5F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(8F, 0F, -93.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(5.5F, 0F, -79.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(4F, 0F, -72.9F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, -15.36F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, -99.84F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -84.48F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, -77.76F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(4.5F, 0F, -13.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(16.5F, 0F, -63.75F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(24F, 0F, -88.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(16.5F, 0F, -74.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(12F, 0F, -68.85F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, -16F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, -75F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, -104F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -88F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, -81F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(-3F, 0F, 8.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(-11F, 0F, 41.25F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(-16F, 0F, 57.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(-11F, 0F, 48.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(-8F, 0F, 44.55F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.14F, KeyframeAnimations.degreeVec(0F, 0F, 9.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.15F, KeyframeAnimations.degreeVec(0F, 0F, 45F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.29F, KeyframeAnimations.degreeVec(0F, 0F, 62.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, 52.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 48.6F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("lamp", new AnimationChannel(AnimationChannel.Targets.SCALE,
                new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(0.14F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(0.15F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(0.29F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(0.48F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(0.8F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition BECKON = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -14F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -17F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -16F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(180F, 0F, 12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(180F, 0F, 16F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(180F, 0F, 25F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(180F, 0F, 23F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(180F, 0F, 13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(180F, 0F, 12F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(-4.5F, 0F, -86F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(-1.5F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(-0F, 0F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(-4.5F, 0F, -87F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(-6F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -82.72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -75.68F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -21.12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -11.44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -76.56F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, -82.72F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, -89.3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(-1.5F, 0F, -81.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(-0.5F, 0F, -22.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(-0F, 0F, -12.35F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(-1.5F, 0F, -82.65F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(-2F, 0F, -89.3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -86.48F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -79.12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -22.08F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -11.96F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -80.04F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, -86.48F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(2F, 0F, -84.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(1.5F, 0F, -77.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0.5F, 0F, -21.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -11.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(1.5F, 0F, -78.3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(2F, 0F, -84.6F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -90.24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -82.56F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -23.04F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -12.48F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -83.52F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, -90.24F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, -79.9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(4.5F, 0F, -73.1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(1.5F, 0F, -20.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -11.05F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(4.5F, 0F, -73.95F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(6F, 0F, -79.9F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, -86F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -87F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 51.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(-3F, 0F, 47.3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(-1F, 0F, 13.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, 7.15F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(-3F, 0F, 47.85F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(-4F, 0F, 51.7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 56.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.67F, KeyframeAnimations.degreeVec(0F, 0F, 51.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.53F, KeyframeAnimations.degreeVec(0F, 0F, 14.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.04F, KeyframeAnimations.degreeVec(0F, 0F, 7.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 52.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 56.4F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition TAKE = AnimationDefinition.Builder.withLength(1.3F)
            .addAnimation("shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, -9F, -6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 4F, -14F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 8F, -11F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 16F, -15F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 39F, -27F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, -16F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, -34F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, -81F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(180F, 0F, 12F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(180F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(180F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(180F, 0F, 17F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(180F, 0F, 31F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(180F, 0F, 59F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(-7.5F, 0F, -88F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(-15F, 0F, -103F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(-0F, 0F, 6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("index_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -82.72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, -77.44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, -90.64F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 5.28F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, -89.3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(-2.5F, 0F, -83.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(-5F, 0F, -97.85F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(-0F, 0F, 5.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(-0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("middle_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -86.48F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, -80.96F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, -94.76F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 5.52F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(2F, 0F, -84.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(2.5F, 0F, -79.2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(5F, 0F, -92.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 5.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ring_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -90.24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, -84.48F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, -98.88F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 5.76F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, -79.9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(7.5F, 0F, -74.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(15F, 0F, -87.55F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 5.1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("little_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -94F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, -88F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, -103F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 51.7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(-5F, 0F, 48.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(-10F, 0F, 56.65F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, -3.3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 56.4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.24F, KeyframeAnimations.degreeVec(0F, 0F, 52.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.52F, KeyframeAnimations.degreeVec(0F, 0F, 61.8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, -3.6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();
}
