package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class BlackDogAnimations {
    private BlackDogAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(5.6F).looping()
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-3F, 9F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(1F, 13F, 4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(4F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(4F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(2F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(-3F, 0F, -7F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("brush", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.8F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.2F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(0.84F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, -1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.posVec(0F, 0.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.posVec(0F, -1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.posVec(0F, 0.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.posVec(0F, -1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.posVec(0F, -0.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.posVec(0F, 1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.posVec(0F, -0.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.posVec(0F, 1.2F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(12F, 0F, -11F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(12F, 0F, 11F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(12F, 0F, -11F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("brush", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-13F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(-39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-45F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-27F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(33F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(54F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftForePaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-51F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(-22F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(-39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-51F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(48F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(-38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(-23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-45F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(-27F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(33F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-13F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(-39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-45F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightForeShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(54F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightForePaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(-39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-51F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-22F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(35F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(48F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(40F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-32F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(-38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(-25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.105F, KeyframeAnimations.degreeVec(-12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.21F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.315F, KeyframeAnimations.degreeVec(20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(50F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.63F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.735F, KeyframeAnimations.degreeVec(-23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.84F, KeyframeAnimations.degreeVec(-23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition SIT = AnimationDefinition.Builder.withLength(6F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(-42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.5F, KeyframeAnimations.degreeVec(21F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(16F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(19F, -4F, -3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.5F, KeyframeAnimations.degreeVec(22F, 8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.5F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.5F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(96F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(97F, 0F, 28F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(96F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("brush", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4.5F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(6F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition LOOK = AnimationDefinition.Builder.withLength(2.9F)
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.17F, KeyframeAnimations.degreeVec(27F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.9F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(-17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.175F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(-7F, 13F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(-5F, -17F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.175F, KeyframeAnimations.degreeVec(-3F, -14F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.42F, KeyframeAnimations.degreeVec(-6F, 24F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.77F, KeyframeAnimations.degreeVec(-4F, 26F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(6F, -49F, 9F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.88F, KeyframeAnimations.degreeVec(2F, -55F, 14F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.25F, KeyframeAnimations.degreeVec(5F, -51F, 8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(-7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.175F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("brush", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.175F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.9F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition LEAVE = AnimationDefinition.Builder.withLength(2.4F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(-39.06F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(23F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(21.39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.85F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(96F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(77F, 0F, 17F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(13F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(2F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("brush", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(-8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(39.06F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.7F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(-9.3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(110.67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(-62.31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(42F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(39F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.87F, KeyframeAnimations.degreeVec(12F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(21F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.85F, KeyframeAnimations.degreeVec(-19F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(-11F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindShin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(119F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(110.67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightHindPaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(-67F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.44F, KeyframeAnimations.degreeVec(-62.31F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.27F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(0F, 0.3F, -1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.85F, KeyframeAnimations.posVec(0F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.4F, KeyframeAnimations.posVec(0F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    /** A quick snap at something, and back as if nothing had happened. The jaw shuts in the sixth tick. */
    public static final AnimationDefinition NIP = AnimationDefinition.Builder.withLength(0.7F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(0F, -0.8F, 1.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(0F, -0.5F, -3.2F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(0F, -0.3F, -1.2F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(38F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-14F, 0F, -6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-24F, 0F, 14F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.38F, KeyframeAnimations.degreeVec(-18F, 0F, -12F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.46F, KeyframeAnimations.degreeVec(-12F, 0F, 8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("leftEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("rightEar", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-24F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(16F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(8F, 0F, 10F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();
}
