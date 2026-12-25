package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Fight movements layered over the waiting poses in {@link GraveWardenAnimations}. */
public final class GraveWardenFightAnimations {
    private GraveWardenFightAnimations() {}

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe move(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe stretch(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static AnimationChannel spin(Keyframe... frames) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    // The forelegs fold first. The spine rocks back on impact before the ribs come loose.
    public static final AnimationDefinition COLLAPSE = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F), stretch(0.16F, 1.18F, 1.32F, 1.18F), stretch(0.27F, 0.72F, 0.58F, 0.72F),
                    stretch(0.34F, 0.89F, 0.96F, 0.89F), stretch(0.46F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("mane", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F), stretch(0.22F, 1F, 1.08F, 1.25F), stretch(0.36F, 0.85F, 0.82F, 0.78F),
                    stretch(0.52F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F), stretch(0.3F, 1F, 1F, 1F), stretch(0.48F, 0.73F, 0.62F, 0.68F),
                    stretch(0.64F, 0.01F, 0.01F, 0.01F)))
            .addAnimation("tail", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.27F, -16F, 0F, 6F), rotate(0.59F, 22F, 0F, 9F)))
            .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.2F, 0F, 0.6F, 0F), move(0.34F, 0F, 0F, 0F),
                    move(0.46F, -0.5F, -2F, -1F), move(0.56F, -1F, -6F, -2F), move(0.64F, -2F, -11F, -3F),
                    move(0.69F, -2F, -13F, -4F), move(0.76F, -2F, -12F, -4F), move(0.86F, -2F, -16F, -4F),
                    move(0.94F, -2F, -22F, -4F), move(1.01F, -2F, -20.7F, -4F), move(1.12F, -2F, -23F, -4F),
                    move(1.46F, -2F, -23.5F, -4F), move(1.7F, -2F, -26F, -4F), move(2F, -2F, -40F, -4F)))
            .addAnimation("horse", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.22F, -2F, 0F, 0F), turn(0.36F, 1F, 0F, 1F),
                    turn(0.56F, 13F, 2F, -4F), turn(0.68F, 20F, 4F, -6F), turn(0.76F, 15F, 5F, -4F),
                    turn(0.94F, -4F, 7F, -7F), turn(1.02F, 2F, 7F, -3F), turn(1.14F, 0F, 8F, -5F),
                    turn(1.6F, 1F, 8F, -6F), turn(2F, 4F, 8F, -18F)))
            .addAnimation("neck", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.23F, -12F, -3F, 0F), rotate(0.39F, -6F, -2F, 1F),
                    rotate(0.56F, 12F, 8F, -8F), rotate(0.67F, 21F, 14F, -10F), rotate(0.77F, 15F, 18F, -13F),
                    rotate(0.95F, 40F, 19F, -12F), rotate(1.04F, 35F, 20F, -10F), rotate(1.16F, 48F, 23F, -9F),
                    rotate(1.5F, 50F, 24F, -8F)))
            .addAnimation("skull", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.28F, -9F, 0F, 0F), rotate(0.48F, 14F, 0F, 0F),
                    rotate(0.65F, -30F, 4F, -7F), rotate(0.73F, -47F, 8F, -19F), rotate(0.87F, -48F, 12F, -32F),
                    rotate(1F, -82F, 15F, -48F), rotate(1.17F, -78F, 18F, -60F), rotate(1.4F, -88F, 20F, -72F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.75F, 0F, 0F, 0F), move(0.96F, -2F, 1F, -3F),
                    move(1.16F, -4F, 1F, -5F), move(1.51F, -5F, 1F, -6F)))
            .addAnimation("rightFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.31F, 0F, 0F, 0F), rotate(0.46F, -35F, 0F, 11F),
                    rotate(0.63F, -66F, 0F, 38F), rotate(0.74F, -49F, 0F, 57F), rotate(0.97F, -22F, 0F, 91F),
                    rotate(1.13F, -27F, 0F, 86F)))
            .addAnimation("leftFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.4F, 0F, 0F, 0F), rotate(0.52F, -30F, 0F, -9F),
                    rotate(0.67F, -62F, 0F, -31F), rotate(0.82F, -52F, 0F, -55F), rotate(1.04F, -42F, 0F, -79F),
                    rotate(1.23F, -48F, 0F, -76F)))
            .addAnimation("rightForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.32F, 0F, 0F, 0F), rotate(0.51F, 92F, 0F, 0F),
                    rotate(0.66F, 134F, 0F, 0F), rotate(0.83F, 88F, 0F, 0F), rotate(1.08F, 54F, 0F, 0F),
                    rotate(1.24F, 59F, 0F, 0F)))
            .addAnimation("leftForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.4F, 0F, 0F, 0F), rotate(0.55F, 78F, 0F, 0F),
                    rotate(0.7F, 120F, 0F, 0F), rotate(0.94F, 63F, 0F, 0F), rotate(1.18F, 27F, 0F, 0F)))
            .addAnimation("rightHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.42F, 0F, 0F, 0F), rotate(0.65F, -14F, 0F, 13F),
                    rotate(0.78F, -25F, 0F, 38F), rotate(0.94F, -16F, 0F, 93F), rotate(1.04F, -10F, 0F, 83F),
                    rotate(1.22F, -4F, 0F, 91F)))
            .addAnimation("leftHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.48F, 0F, 0F, 0F), rotate(0.68F, -14F, 0F, -8F),
                    rotate(0.81F, -30F, 0F, -29F), rotate(0.97F, -12F, 0F, -70F), rotate(1.13F, 9F, 0F, -78F)))
            .addAnimation("rightHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.49F, 0F, 0F, 0F), rotate(0.73F, 32F, 0F, 0F),
                    rotate(0.88F, 60F, 0F, 0F), rotate(1.05F, 20F, 0F, 0F), rotate(1.28F, 14F, 0F, 0F)))
            .addAnimation("leftHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.55F, 0F, 0F, 0F), rotate(0.78F, 42F, 0F, 0F),
                    rotate(0.98F, 58F, 0F, 0F), rotate(1.14F, 4F, 0F, 0F), rotate(1.25F, 11F, 0F, 0F)))
            .addAnimation("rightRib0", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.65F, 0F, 0F, 0F), turn(0.88F, 0F, -12F, 92F),
                    turn(0.96F, 0F, -15F, 77F), turn(1.11F, 0F, -18F, 86F)))
            .addAnimation("rightRib0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.65F, 0F, 0F, 0F), move(0.96F, -3F, -2F, -2F),
                    move(1.22F, -5F, -3F, -4F)))
            .addAnimation("rightRib1", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.71F, 0F, 0F, 0F), turn(0.94F, 0F, -8F, 77F),
                    turn(1.02F, 0F, -10F, 62F), turn(1.17F, 0F, -12F, 71F)))
            .addAnimation("rightRib1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.71F, 0F, 0F, 0F), move(1.02F, -2F, -4F, -1F),
                    move(1.28F, -3F, -6F, -2F)))
            .addAnimation("rightRib2", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.76F, 0F, 0F, 0F), turn(0.99F, 0F, -4F, 101F),
                    turn(1.07F, 0F, -5F, 86F), turn(1.22F, 0F, -6F, 95F)))
            .addAnimation("rightRib2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.76F, 0F, 0F, 0F), move(1.07F, -5F, -2F, 0F),
                    move(1.33F, -7F, -3F, 0F)))
            .addAnimation("rightRib3", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.81F, 0F, 0F, 0F), turn(1.04F, 0F, 0F, 88F),
                    turn(1.12F, 0F, 0F, 73F), turn(1.27F, 0F, 0F, 82F)))
            .addAnimation("rightRib3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.81F, 0F, 0F, 0F), move(1.12F, -3F, -2F, 1F),
                    move(1.38F, -5F, -3F, 2F)))
            .addAnimation("leftRib0", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.69F, 0F, 0F, 0F), turn(0.92F, 0F, -4F, -85F),
                    turn(1F, 0F, -5F, -70F), turn(1.15F, 0F, -6F, -79F)))
            .addAnimation("leftRib0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.69F, 0F, 0F, 0F), move(1F, 4F, -2F, -2F),
                    move(1.26F, 6F, -3F, -4F)))
            .addAnimation("leftRib1", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.72F, 0F, 0F, 0F), turn(0.95F, 0F, -8F, -105F),
                    turn(1.03F, 0F, -10F, -90F), turn(1.18F, 0F, -12F, -99F)))
            .addAnimation("leftRib1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.72F, 0F, 0F, 0F), move(1.03F, 5F, -2F, -1F),
                    move(1.29F, 7F, -3F, -2F)))
            .addAnimation("leftRib2", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.79F, 0F, 0F, 0F), turn(1.02F, 0F, -12F, -79F),
                    turn(1.1F, 0F, -15F, -64F), turn(1.25F, 0F, -18F, -73F)))
            .addAnimation("leftRib2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.79F, 0F, 0F, 0F), move(1.1F, 3F, -2F, 0F),
                    move(1.36F, 5F, -3F, 0F)))
            .addAnimation("leftRib3", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.84F, 0F, 0F, 0F), turn(1.07F, 0F, -16F, -96F),
                    turn(1.15F, 0F, -20F, -81F), turn(1.3F, 0F, -24F, -90F)))
            .addAnimation("leftRib3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.84F, 0F, 0F, 0F), move(1.15F, 4F, -2F, 1F),
                    move(1.41F, 6F, -3F, 2F)))
            .build();

    // Lead with the hips. The weapon leaves at 0.8 s while the arm is still accelerating.
    public static final AnimationDefinition THROW = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.16F, 1F, -0.5F, 0F), move(0.38F, 2F, -1.4F, 1F),
                    move(0.52F, 2F, -2F, 1F), move(0.65F, 0F, -1F, 0F), move(0.78F, -2F, 0F, -2F),
                    move(0.94F, -2F, -1F, -3F), move(1.12F, -1F, -0.8F, -2F), move(1.36F, 0F, -0.2F, 0F),
                    move(1.5F, 0F, 0F, 0F)))
            .addAnimation("rightSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, 0F, 0F, 0F), rotate(0.41F, -9F, -10F, 6F),
                    rotate(0.57F, -7F, -4F, 5F), rotate(0.8F, 8F, 15F, -6F), rotate(1.04F, 5F, 9F, -4F),
                    rotate(1.32F, 1F, 2F, -1F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("leftSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.14F, 4F, -5F, 1F), rotate(0.46F, 10F, -14F, 6F),
                    rotate(0.62F, 4F, -5F, 3F), rotate(0.85F, -11F, 14F, -6F), rotate(1.08F, -6F, 8F, -3F),
                    rotate(1.35F, -1F, 1F, 0F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("waist", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.13F, 0F, -6F, 0F), rotate(0.36F, 0F, -35F, 0F),
                    rotate(0.52F, 0F, -46F, 0F), rotate(0.62F, 0F, -39F, 0F), rotate(0.72F, 0F, -9F, 0F),
                    rotate(0.8F, 0F, 27F, 0F), rotate(0.93F, 0F, 61F, 0F), rotate(1.06F, 0F, 57F, 0F),
                    rotate(1.27F, 0F, 21F, 0F), rotate(1.44F, 0F, 2F, 0F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, -5F, -2F, -3F), rotate(0.38F, -18F, -7F, -9F),
                    rotate(0.57F, -27F, -10F, -13F), rotate(0.68F, -23F, -5F, -12F), rotate(0.8F, -12F, 7F, -7F),
                    rotate(0.96F, 9F, 14F, 4F), rotate(1.1F, 8F, 10F, 5F), rotate(1.31F, -2F, 2F, 0F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, 3F, 4F, 1F), rotate(0.4F, 16F, 28F, 6F),
                    rotate(0.6F, 19F, 33F, 9F), rotate(0.72F, 10F, 8F, 7F), rotate(0.85F, -2F, -45F, 0F),
                    rotate(0.99F, -13F, -64F, -6F), rotate(1.15F, -11F, -51F, -4F), rotate(1.36F, 0F, -10F, 0F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("shoulder", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, 0F, -5F, -5F), rotate(0.4F, 0F, -17F, -21F),
                    rotate(0.61F, 0F, -24F, -32F), rotate(0.72F, 0F, -18F, -33F), rotate(0.8F, 0F, 8F, -27F),
                    rotate(0.95F, 0F, 39F, -14F), rotate(1.1F, 0F, 32F, 2F), rotate(1.33F, 0F, 6F, 3F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.2F, 1F, -2F, -3F), rotate(0.42F, 7F, -6F, -9F),
                    rotate(0.64F, 12F, -9F, -14F), rotate(0.74F, 6F, -6F, -12F), rotate(0.8F, -4F, 5F, -10F),
                    rotate(0.93F, -14F, 23F, -3F), rotate(1.09F, -9F, 16F, 9F), rotate(1.3F, 1F, 1F, 6F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("scythe", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.2F, 0F, 0F, 9F), rotate(0.4F, 0F, -6F, 19F),
                    rotate(0.55F, 0F, -29F, 48F), rotate(0.65F, 0F, -40F, 58F), rotate(0.7F, 0F, -37F, 55F),
                    rotate(0.75F, 0F, -35F, 46F), rotate(0.8F, 0F, -42F, 27F), rotate(1.05F, 0F, -21F, 12F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.19F, 15F, 0F, 14F), rotate(0.48F, 29F, 0F, 43F),
                    rotate(0.63F, 21F, 0F, 48F), rotate(0.83F, 49F, 0F, 20F), rotate(1F, 58F, 0F, 14F),
                    rotate(1.24F, 25F, 0F, 8F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.28F, 3F, -6F, -3F), rotate(0.63F, 4F, -16F, -8F),
                    rotate(0.79F, 10F, -6F, -4F), rotate(1F, 14F, 21F, 12F), rotate(1.22F, 6F, 17F, 8F),
                    rotate(1.42F, -2F, 1F, 0F), rotate(1.5F, 0F, 0F, 0F)))
            .build();

    // Reach out at the bell, then lift the dead. The standing pose starts hunched over the free arm.
    public static final AnimationDefinition SUMMON = summon(-2F, 92F, 24F, 65F, -6F, 0F, 10F, -29F, 3F);
    public static final AnimationDefinition SUMMON_FOOT = summon(32F, 86F, -24F, 10F, 30F, -22F, 2F, -46F, -7F);

    // Extend the sleeve with the reach. Turn the weapon shoulder back so the shaft clears the hand in profile.
    private static AnimationDefinition summon(float lift, float spread, float bend, float twist,
                                              float yaw, float pitch, float lean, float sweep, float counterweight) {
        return AnimationDefinition.Builder.withLength(2.5F)
                .addAnimation("rightSleeve", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.19F, 13F, 0F, 5F), rotate(0.4F, lift + 16F, 0F, 46F),
                        rotate(0.7F, lift, 0F, spread), rotate(0.91F, lift - 3F, 0F, spread - 5F),
                        rotate(1.2F, lift + 5F, 0F, spread + 24F), rotate(1.39F, lift + 9F, 0F, spread + 27F),
                        rotate(1.8F, lift + 5F, 0F, spread + 21F), rotate(2.1F, lift, 0F, spread - 5F),
                        rotate(2.36F, 9F, 0F, 14F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.POSITION,
                        move(0F, 0F, 0F, 0F), move(0.2F, 0F, -1F, 0F), move(0.45F, -2F, 0F, -2F),
                        move(0.7F, -3F, 3F, -4F), move(0.93F, -3F, 2F, -5F), move(1.2F, -2F, 5F, -5F),
                        move(1.75F, -2F, 4F, -5F), move(2.12F, -2F, 0F, -2F), move(2.5F, 0F, 0F, 0F)))
                .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.SCALE,
                        stretch(0F, 1F, 1F, 1F), stretch(0.25F, 1F, 1F, 1F), stretch(0.68F, 1.08F, 1.32F, 1.08F),
                        stretch(1.24F, 1.08F, 1.36F, 1.08F), stretch(1.8F, 1.08F, 1.32F, 1.08F), stretch(2.45F, 1F, 1F, 1F)))
                .addAnimation("elbow", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.23F, -8F, 4F, 2F), rotate(0.47F, bend - 9F, twist, 11F),
                        rotate(0.7F, bend, twist, 49F), rotate(0.95F, bend - 8F, twist, 39F),
                        rotate(1.23F, bend + 2F, twist, 39F), rotate(1.68F, bend, twist, 35F),
                        rotate(2.07F, bend - 7F, twist, 43F), rotate(2.32F, -10F, 8F, 11F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("waist", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.2F, 0F, -3F, 0F), rotate(0.7F, 0F, yaw, 0F),
                        rotate(1.32F, 0F, yaw - 4F, 0F), rotate(1.8F, 0F, yaw - 2F, 0F),
                        rotate(2.3F, 0F, 1F, 0F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("body", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.22F, 8F, 0F, -4F),
                        rotate(0.7F, pitch + 3F, 0F, lean), rotate(0.92F, pitch + 6F, 0F, lean - 2F),
                        rotate(1.24F, pitch - 11F, 0F, lean + 4F), rotate(1.7F, pitch - 8F, 0F, lean + 2F),
                        rotate(2.19F, 6F, 0F, -2F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("head", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.27F, 13F, 4F, -5F), rotate(0.7F, 6F - pitch, 12F - yaw, -6F),
                        rotate(0.94F, 8F - pitch, 8F - yaw, -5F), rotate(1.32F, -15F - pitch, 2F - yaw, -2F),
                        rotate(1.7F, -8F - pitch, -yaw, -1F), rotate(2.17F, 12F, -2F, 2F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("shoulder", spin(
                        rotate(0F, 0F, 0F, 0F), rotate(0.26F, 0F, 4F, 4F), rotate(0.7F, 0F, sweep, counterweight),
                        rotate(1.26F, 0F, sweep - 6F, counterweight + 6F), rotate(1.78F, 0F, sweep - 3F, counterweight + 3F),
                        rotate(2.23F, 0F, 2F, 3F), rotate(2.5F, 0F, 0F, 0F)))
                .build();
    }

    // Lay the hook out to the side, then keep the wrist set as the weight comes back.
    public static final AnimationDefinition GATHER = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.22F, 1F, -1F, 1F), move(0.4F, 2F, -2F, -3F),
                    move(0.63F, 1F, -4F, -17F), move(0.8F, 0F, -5F, -28F), move(0.91F, 0F, -5.5F, -30F),
                    move(1F, 0F, -4F, -17F), move(1.13F, -2F, -2F, 1F), move(1.23F, -2F, -1F, 3F),
                    move(1.48F, -1F, -0.5F, 1F), move(1.7F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, -4F, -6F, 4F), rotate(0.32F, 1F, 11F, -2F),
                    rotate(0.4F, 12F, 24F, -2F), rotate(0.6F, 25F, 42F, -4F), rotate(0.8F, 38F, 52F, -5F),
                    rotate(0.91F, 40F, 52F, -5F), rotate(1F, 28F, 41F, -4F), rotate(1.06F, 13F, 29F, -3F),
                    rotate(1.14F, -10F, 16F, -3F), rotate(1.23F, -13F, 11F, -2F), rotate(1.45F, 1F, -5F, 1F),
                    rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.25F, 8F, 3F, -6F), rotate(0.4F, -3F, -19F, -4F),
                    rotate(0.8F, -28F, -44F, 7F), rotate(0.94F, -26F, -45F, 6F), rotate(1.12F, 14F, -18F, -8F),
                    rotate(1.29F, 9F, -6F, -4F), rotate(1.52F, -4F, 3F, 1F), rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, 10F, -10F, -8F), rotate(0.32F, 4F, -4F, -42F),
                    rotate(0.4F, -10F, -4F, -54F), rotate(0.6F, -32F, -3F, -78F), rotate(0.8F, -49F, -9F, -94F),
                    rotate(0.91F, -50F, -9F, -94F), rotate(1F, -39F, 5F, -89F), rotate(1.06F, -10F, 19F, -66F),
                    rotate(1.11F, 32F, 18F, -26F), rotate(1.16F, 47F, 10F, -10F), rotate(1.25F, 45F, 2F, -11F),
                    rotate(1.48F, 12F, -7F, 3F), rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("scythe", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.14F, 2F, -4F, 14F), turn(0.32F, 5F, -22F, 38F),
                    turn(0.4F, 5F, -22F, 37.5F), turn(0.8F, 5F, -22F, 37F), turn(0.91F, 5F, -22F, 37.5F),
                    turn(1F, 5F, -22F, 38.4F), turn(1.16F, 5F, -22F, 40F), turn(1.25F, 5F, -22F, 40.6F),
                    turn(1.45F, 2F, -12F, 24F), turn(1.7F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.34F, 29F, -8F, 15F), rotate(0.82F, 15F, 18F, 42F),
                    rotate(0.95F, 12F, 20F, 44F), rotate(1.19F, 37F, -12F, 4F), rotate(1.46F, -5F, -4F, -6F),
                    rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("elbow", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.4F, -16F, 4F, -7F), rotate(0.89F, 6F, 8F, 8F),
                    rotate(1.21F, -21F, -6F, 4F), rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.3F, -6F, 0F, 0F), rotate(0.82F, 24F, 5F, 2F),
                    rotate(0.99F, 26F, 6F, 3F), rotate(1.27F, -13F, -4F, -2F), rotate(1.53F, 5F, 0F, 1F),
                    rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("rightSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.35F, 6F, 0F, 0F), rotate(0.86F, 30F, 5F, 2F),
                    rotate(1.2F, -9F, -3F, 3F), rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("leftSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.4F, 9F, 0F, 0F), rotate(0.91F, 23F, 0F, -3F),
                    rotate(1.26F, -11F, 0F, -2F), rotate(1.7F, 0F, 0F, 0F)))
            .addAnimation("apron", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.82F, 26F, 0F, 0F), rotate(1.2F, -10F, 0F, 0F),
                    rotate(1.7F, 0F, 0F, 0F)))
            .build();

    // The forefeet catch. The saddle pitches round the haunches and the rider overruns it.
    public static final AnimationDefinition STUMBLE = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("mount", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.12F, 0F, 1F, -2F), move(0.25F, 0F, -2F, -6F),
                    move(0.38F, 1F, -8F, -10F), move(0.49F, 1F, -6F, -9F), move(0.72F, 1F, -8F, -9F),
                    move(1.55F, 1F, -9F, -10F), move(2.18F, 1F, -8F, -10F), move(2.39F, 0F, -10F, -7F),
                    move(2.61F, 0F, -5F, -4F), move(2.75F, 0F, -6F, -2F), move(2.94F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("mount", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.13F, 9F, 0F, 0F), rotate(0.27F, 26F, -2F, 2F),
                    rotate(0.38F, 36F, -3F, 4F), rotate(0.48F, 30F, -3F, 3F), rotate(0.72F, 33F, -4F, 4F),
                    rotate(1.6F, 34F, -5F, 5F), rotate(2.17F, 32F, -4F, 4F), rotate(2.39F, 24F, 0F, -2F),
                    rotate(2.61F, 7F, 2F, -3F), rotate(2.73F, 9F, 1F, -1F), rotate(2.93F, -2F, 0F, 1F),
                    rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rightFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.13F, -35F, 0F, 0F), rotate(0.27F, -41F, 0F, 4F),
                    rotate(0.43F, -52F, 0F, 6F), rotate(1.6F, -48F, 0F, 6F), rotate(2.2F, -59F, 0F, 8F),
                    rotate(2.45F, -75F, 0F, 4F), rotate(2.67F, -28F, 0F, 1F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rightForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, 11F, 0F, 0F), rotate(0.38F, 69F, 0F, 0F),
                    rotate(1.84F, 76F, 0F, 0F), rotate(2.36F, 96F, 0F, 0F), rotate(2.58F, 8F, 0F, 0F),
                    rotate(2.78F, 28F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("leftFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.12F, -17F, 0F, 0F), rotate(0.3F, -53F, 0F, -7F),
                    rotate(0.58F, -62F, 0F, -8F), rotate(2F, -56F, 0F, -7F), rotate(2.26F, -78F, 0F, -10F),
                    rotate(2.52F, -31F, 0F, -4F), rotate(2.72F, -21F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("leftForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.14F, 29F, 0F, 0F), rotate(0.38F, 94F, 0F, 0F),
                    rotate(1.6F, 85F, 0F, 0F), rotate(2.26F, 105F, 0F, 0F), rotate(2.46F, 14F, 0F, 0F),
                    rotate(2.7F, 32F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rightHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.17F, 36F, 0F, 0F), rotate(0.34F, 21F, 0F, 6F),
                    rotate(0.58F, -36F, 0F, 4F), rotate(1F, -50F, 0F, 1F), rotate(2.1F, -46F, 0F, 2F),
                    rotate(2.36F, -67F, 0F, 3F), rotate(2.63F, -23F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rightHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, -19F, 0F, 0F), rotate(0.39F, 22F, 0F, 0F),
                    rotate(0.7F, 49F, 0F, 0F), rotate(2F, 42F, 0F, 0F), rotate(2.36F, 64F, 0F, 0F),
                    rotate(2.63F, 15F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("leftHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, 14F, 0F, 0F), rotate(0.32F, -9F, 0F, -6F),
                    rotate(0.48F, -63F, 0F, -3F), rotate(0.84F, -59F, 0F, -5F), rotate(2.16F, -65F, 0F, -3F),
                    rotate(2.44F, -39F, 0F, 0F), rotate(2.76F, -28F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("leftHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.23F, -15F, 0F, 0F), rotate(0.49F, 46F, 0F, 0F),
                    rotate(1.92F, 52F, 0F, 0F), rotate(2.24F, 63F, 0F, 0F), rotate(2.55F, 11F, 0F, 0F),
                    rotate(2.75F, 28F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("neck", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.13F, 13F, 1F, 0F), rotate(0.26F, -14F, 15F, -8F),
                    rotate(0.39F, 3F, 43F, -22F), rotate(0.56F, -6F, 40F, -21F), rotate(1.38F, 0F, 45F, -20F),
                    rotate(2.05F, -6F, 42F, -18F), rotate(2.31F, -31F, 21F, -6F), rotate(2.59F, -19F, 11F, 3F),
                    rotate(2.78F, 8F, 2F, 1F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("skull", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.19F, -21F, 0F, 0F), rotate(0.38F, -46F, 11F, -24F),
                    rotate(0.52F, -32F, 6F, -20F), rotate(1.53F, -39F, 9F, -22F), rotate(2.2F, -34F, 6F, -15F),
                    rotate(2.43F, 16F, 0F, 5F), rotate(2.71F, -12F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("tail", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.21F, 33F, 0F, 8F), rotate(0.41F, 52F, 0F, 13F),
                    rotate(0.8F, -19F, 0F, -10F), rotate(1.4F, -11F, 0F, -3F), rotate(2.26F, -24F, 0F, 4F),
                    rotate(2.72F, 14F, 0F, 7F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.2F, 0F, 2F, 0F), move(0.37F, 2F, 4F, -6F),
                    move(0.54F, 3F, 2F, -7F), move(1.62F, 4F, 1F, -8F), move(2.16F, 4F, 2F, -7F),
                    move(2.48F, 2F, 1F, -4F), move(2.77F, 0F, 0F, -1F), move(3F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.16F, -13F, 0F, 0F), rotate(0.3F, 16F, 0F, 6F),
                    rotate(0.4F, 45F, -6F, 14F), rotate(0.53F, 33F, -7F, 13F), rotate(0.95F, 35F, -6F, 14F),
                    rotate(1.72F, 38F, -4F, 15F), rotate(2.12F, 31F, -3F, 14F), rotate(2.29F, 37F, -1F, 10F),
                    rotate(2.61F, 12F, 3F, 3F), rotate(2.84F, -8F, 0F, -2F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.27F, -20F, 0F, 0F), rotate(0.46F, 9F, -23F, -7F),
                    rotate(0.64F, -10F, -29F, -10F), rotate(1.56F, 4F, -32F, -14F), rotate(2.06F, -24F, -23F, -5F),
                    rotate(2.34F, 0F, -9F, 6F), rotate(2.72F, -13F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.25F, -48F, 0F, 19F), rotate(0.46F, -90F, 0F, 32F),
                    rotate(0.83F, -60F, 0F, 25F), rotate(1.8F, -55F, 0F, 18F), rotate(2.21F, -78F, 0F, 26F),
                    rotate(2.7F, 9F, 0F, 4F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.21F, 0F, 17F, -24F), rotate(0.42F, -9F, 28F, -16F),
                    rotate(0.68F, -5F, 19F, 2F), rotate(1.7F, -3F, 16F, 6F), rotate(2.23F, -6F, 22F, -4F),
                    rotate(2.66F, 3F, -8F, 6F), rotate(3F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.28F, -11F, 0F, 0F), rotate(0.45F, 22F, 0F, 5F),
                    rotate(0.81F, -21F, 0F, 3F), rotate(1.9F, -26F, 0F, 5F), rotate(2.63F, 9F, 0F, 0F),
                    rotate(3F, 0F, 0F, 0F)))
            .addAnimation("shoulder", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.19F, -13F, 0F, 0F), rotate(0.39F, -65F, 0F, -8F),
                    rotate(0.63F, -57F, 0F, -4F), rotate(1.76F, -74F, 0F, -4F), rotate(2.26F, -65F, 0F, -6F),
                    rotate(2.66F, -8F, 0F, 0F), rotate(3F, 0F, 0F, 0F)))
            .build();

    // The light gutters out. The hem pools first, then the shoulders and finally the hood.
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("soul", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F), stretch(0.19F, 1F, 0.79F, 1F), stretch(0.26F, 0.88F, 0.91F, 0.88F),
                    stretch(0.4F, 0.38F, 0.39F, 0.38F), stretch(0.48F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.29F, -16F, 3F, 6F), rotate(0.48F, -14F, 6F, 7F),
                    rotate(0.77F, 14F, 4F, 12F), rotate(1.05F, 29F, -3F, 11F), rotate(1.36F, 8F, -16F, 24F),
                    rotate(1.56F, 14F, -22F, 31F)))
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.38F, -17F, 14F, -6F), rotate(0.63F, -12F, 21F, -10F),
                    rotate(0.92F, 1F, 24F, -14F), rotate(1.18F, 27F, 32F, -18F), rotate(1.44F, 59F, 39F, -12F),
                    rotate(1.59F, 64F, 40F, -10F)))
            .addAnimation("leftSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.35F, 4F, -12F, 8F), rotate(0.62F, 5F, -25F, 26F),
                    rotate(0.74F, 5F, -31F, 32F), rotate(1F, 1F, -39F, 26F), rotate(1.39F, -9F, -57F, -18F),
                    rotate(1.55F, -14F, -61F, -22F)))
            .addAnimation("scythe", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.36F, 1F, 0F, -13F), rotate(0.58F, 4F, 3F, -11F),
                    rotate(0.7F, 6F, 4F, -9F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.4F, 29F, 0F, -4F), rotate(0.83F, 63F, 0F, -9F),
                    rotate(1.15F, 43F, 0F, 6F), rotate(1.47F, -6F, 0F, 32F), rotate(1.58F, -12F, 0F, 36F)))
            .addAnimation("elbow", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.79F, 17F, 0F, 2F), rotate(1.5F, 2F, 0F, 18F)))
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.45F, 0F, 1F, 0F), move(0.7F, 0F, -1F, 0F),
                    move(0.94F, -1F, -6F, 1F), move(1.16F, -2F, -13F, 1F), move(1.38F, -2F, -17F, 0F),
                    move(1.54F, -2F, -19F, 0F), move(1.6F, -2F, -19.5F, 0F)))
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    stretch(0F, 1F, 1F, 1F), stretch(0.72F, 1F, 1F, 1F), stretch(1F, 1.04F, 0.79F, 1F),
                    stretch(1.24F, 1.12F, 0.49F, 1F), stretch(1.43F, 1.15F, 0.29F, 1F), stretch(1.6F, 1.17F, 0.24F, 1F)))
            .addAnimation("rightSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.75F, 0F, 0F, 0F), rotate(1.22F, -43F, 12F, 34F),
                    rotate(1.48F, -49F, 21F, 48F)))
            .addAnimation("leftSkirt", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F), rotate(1.31F, 39F, -12F, -42F),
                    rotate(1.53F, 47F, -22F, -51F)))
            .addAnimation("apron", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.75F, 0F, 0F, 0F), rotate(1.32F, -49F, 0F, 6F),
                    rotate(1.55F, -58F, 0F, 9F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.71F, 0F, 0F, 0F), rotate(1.22F, 32F, 8F, 4F),
                    rotate(1.55F, 46F, 12F, 5F)))
            .addAnimation("fringe", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.88F, 0F, 0F, 0F), rotate(1.39F, 21F, 3F, 6F),
                    rotate(1.6F, 15F, 7F, 9F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.57F, 0F, 0F, 0F), move(0.65F, 1F, -1F, 0F),
                    move(0.7F, 4F, -2F, 0F)))
            .build();
}
