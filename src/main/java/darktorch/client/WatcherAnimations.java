// Written by tools/sculpt.py from tools/creatures/watcher.py. Change that, not this.
package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WatcherAnimations {
    private WatcherAnimations() {}

    public static final AnimationDefinition STAND = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -0.6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6.918F, -82.739F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.48F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.96F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.44F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(169.797F, -5.737F, -179.639F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.261F, 113.397F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.651F, -8.649F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-22.786F, -176.988F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6.403F, 74.199F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6.72F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-7.44F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8.16F, 0F, -3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(167.458F, 5.768F, 179.633F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.261F, -104.921F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.346F, 10.603F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-22.786F, 175.027F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-7.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-7.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-7.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-7.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition STEP_LEFT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(9F, 6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -3.4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-26F, -12F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8.824F, 172.575F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8.96F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-9.92F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.88F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(169.125F, -5.916F, -177.951F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.261F, -160.342F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-50.829F, -3.616F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-45.68F, 176.686F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(14F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-42.388F, 49.168F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-22.4F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24.8F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-27.2F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(142.617F, 5.84F, 178.243F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-85.535F, -91.613F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.253F, 15.629F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-49.254F, 169.855F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-26F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(8F, 6F, -3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(7F, 8F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition STEP_RIGHT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(17F, -8F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-41F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-41F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-41F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-41F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-41F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -5.6F, -3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, 8F, -20F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-59.373F, -18.754F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-16F, 0F, 15F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-17.92F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-19.84F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-21.76F, 0F, -15F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(151.97F, -7.29F, -177.428F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-92.687F, 47.428F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(47.386F, -17.828F, -24.405F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-11.544F, -159.163F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-51.293F, -27.018F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20.8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(16F, 10F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-55.495F, 47.226F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 15F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-13.44F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-14.88F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-16.32F, 0F, -15F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(160.701F, 5.392F, 178.115F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-120.5F, -15.753F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(69.895F, 17.093F, 31.818F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-46.973F, 5.711F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-66.183F, -180F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(12F, -4F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(12F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition TAKE = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-6F, 0F, 9F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-29.737F, -51.954F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 13.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-13.44F, 0F, 4.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-14.88F, 0F, -4.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-16.32F, 0F, -13.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(167.295F, -5.701F, -179.322F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-97.914F, 66.712F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(18.914F, -18.189F, 3.659F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-16.739F, -7.672F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-29.37F, -177.952F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(30F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-30.513F, 49.021F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12F, 0F, 13.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-13.44F, 0F, 4.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-14.88F, 0F, -4.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-16.32F, 0F, -13.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(163.345F, 5.753F, 179.308F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-98.254F, -62.917F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(21.001F, 18.578F, -4.236F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-12.836F, 10.029F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-29.37F, 175.572F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(14F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition CRAWL = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(76F, 0F, 4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-92F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.55F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-84F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.462F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-92F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.374F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-84F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.55F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-92F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.462F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -19.5F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-62F, 6F, 16F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-76F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-76F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-76F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-116.165F, -121.938F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 16.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.48F, 0F, 5.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.96F, 0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.44F, 0F, -16.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(62.201F, -69.87F, -99.14F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-121.523F, 56.555F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(85.501F, -39.657F, -146.796F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-92.632F, -104.172F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-115.469F, -143.629F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-79.84F, 87.702F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 16.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.48F, 0F, 5.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.96F, 0F, -5.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.44F, 0F, -16.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(143.462F, 47.699F, 162.807F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-127.991F, -87.909F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(12.399F, 61.137F, 88.329F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-101.404F, 75.002F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-125.656F, 169.231F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition REACH = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(84F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-98F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.55F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-90F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.462F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-98F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.374F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-90F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.55F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-98F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.462F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -21.5F, 2F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-66F, 0F, -9F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-84F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-84F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-84F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.605F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-159.059F, -125.159F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 19.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.24F, 0F, 6.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.48F, 0F, -6.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.72F, 0F, -19.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(25.856F, -78.877F, -62.591F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-57.648F, 20.625F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(134.934F, -28.3F, -158.197F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-103.148F, -110.245F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-112.597F, -141.823F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-20F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-164.061F, 114.646F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2F, 0F, 19.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.24F, 0F, 6.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.48F, 0F, -6.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.72F, 0F, -19.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-19.273F, 65.482F, 26.102F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-42.639F, -30.809F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(144.199F, 31.088F, 162.883F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-98.563F, 126.625F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-90.956F, 136.155F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-2.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition SIT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-15F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -13.8F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(2F, 0F, 6F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-25.426F, -83.132F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-22F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-24.64F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-27.28F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-29.92F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-175.806F, -5.798F, -179.013F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-102.04F, 108.665F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(25.679F, -27.475F, -30.584F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-85.242F, -5.593F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-81.066F, 178.588F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-28.6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(18F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-19.433F, 110.524F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-8.96F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-9.92F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.88F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(178.602F, 5.722F, -179.611F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-67.711F, -121.931F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(39.278F, 23.42F, -0.74F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-85.392F, 5.753F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-86.783F, 179.47F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-10.4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(5F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition FALL = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(34F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-68F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.4F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-68F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.336F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-68F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.272F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-68F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.4F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-68F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fall_4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.336F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("frame", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, -23F, 7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gap5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(0.001F, 0.001F, 0.001F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(16F, 0F, 16F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("heap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, 0F, -7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.44F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, 0F, -7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.44F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-34F, 0F, -7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hem_2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0.44F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-134.529F, -71.03F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.48F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.96F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.44F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(118.319F, -38.519F, -130.207F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-100.426F, 86.725F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(83.307F, -31.093F, -126.926F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-65.959F, -68.699F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-143.462F, -117.763F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(34F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-90.092F, 70.84F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4F, 0F, 7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.48F, 0F, 2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-4.96F, 0F, -2.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_finger3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.44F, 0F, -7.5F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(129.831F, 46.32F, 138.022F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-104.283F, -123.299F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(88.217F, 36.84F, -179.335F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-73.217F, 54.757F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_shin", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-146.897F, 123.22F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_tip3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-5.2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoulders", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(14F, 0F, 6F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("trunk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(20F, 0F, 5F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();
}
