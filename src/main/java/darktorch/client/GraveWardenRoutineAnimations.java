package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Grave Warden attack variants layered over the waiting poses in {@link GraveWardenAnimations}. */
public final class GraveWardenRoutineAnimations {
    private GraveWardenRoutineAnimations() {}

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe move(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static AnimationChannel spin(Keyframe... frames) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    // Pivot on the haunches. The outside forefoot catches the fall before the next stride.
    public static final AnimationDefinition WHEEL = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("mount", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 1F, 0F, 3F), rotate(0.22F, -24F, 0F, 11F),
                    rotate(0.35F, -32F, 0F, 19F), rotate(0.48F, -14F, 0F, 12F), rotate(0.58F, 1F, 0F, -3F),
                    rotate(0.68F, 0F, 0F, -2F), rotate(0.75F, -6F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("mount", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.08F, 0F, 1F, 2F), move(0.22F, 2F, -2F, 6F),
                    move(0.35F, 4F, -3F, 7F), move(0.48F, 2F, -1F, 4F), move(0.58F, 0F, 1F, 1F),
                    move(0.68F, 0F, 0F, 1F), move(0.75F, 0F, 1F, 0F), move(0.8F, 0F, 0F, 0F)))
            .addAnimation("neck", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 14F, -18F, 0F), rotate(0.22F, -9F, -35F, -9F),
                    rotate(0.35F, 5F, -28F, -12F), rotate(0.48F, 20F, -14F, -8F), rotate(0.58F, 22F, 0F, 0F),
                    rotate(0.68F, 6F, 0F, 0F), rotate(0.75F, -8F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("skull", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -12F, 0F, 0F), rotate(0.22F, 17F, 0F, 0F),
                    rotate(0.35F, 24F, 0F, 0F), rotate(0.48F, 6F, 0F, 0F), rotate(0.58F, -10F, 0F, 0F),
                    rotate(0.68F, -4F, 0F, 0F), rotate(0.75F, 5F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 23F, -15F, 9F), rotate(0.22F, 9F, -32F, 18F),
                    rotate(0.35F, 18F, -23F, 14F), rotate(0.48F, 29F, -9F, 4F), rotate(0.58F, 32F, 3F, -5F),
                    rotate(0.68F, 21F, 0F, 0F), rotate(0.75F, 13F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -14F, -24F, -7F), rotate(0.22F, 4F, -22F, -9F),
                    rotate(0.35F, 1F, -14F, -14F), rotate(0.48F, -17F, -6F, -9F), rotate(0.58F, -23F, 0F, 0F),
                    rotate(0.68F, -12F, 0F, 0F), rotate(0.75F, -4F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -22F, 0F, 0F), rotate(0.22F, 14F, 0F, 0F),
                    rotate(0.35F, 23F, 0F, 0F), rotate(0.48F, -8F, 0F, 0F), rotate(0.58F, -21F, 0F, 0F),
                    rotate(0.68F, -16F, 0F, 0F), rotate(0.75F, -9F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("shoulder", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 0F, -8F, -6F), rotate(0.22F, 0F, 2F, -16F),
                    rotate(0.35F, 0F, 5F, -22F), rotate(0.48F, 0F, 2F, -16F), rotate(0.58F, 0F, -7F, -4F),
                    rotate(0.68F, 0F, -4F, 4F), rotate(0.75F, 0F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("leftFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -23F, 0F, 0F), rotate(0.22F, -58F, 0F, 0F),
                    rotate(0.35F, -71F, 0F, 0F), rotate(0.48F, -45F, 0F, 0F), rotate(0.58F, -16F, 0F, 0F),
                    rotate(0.68F, 6F, 0F, 0F), rotate(0.75F, -29F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("rightFore", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -12F, 0F, 0F), rotate(0.22F, -37F, 0F, 0F),
                    rotate(0.35F, -59F, 0F, 0F), rotate(0.48F, -24F, 0F, 0F), rotate(0.58F, 9F, 0F, 0F),
                    rotate(0.68F, 14F, 0F, 0F), rotate(0.75F, -15F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("leftForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 21F, 0F, 0F), rotate(0.22F, 64F, 0F, 0F),
                    rotate(0.35F, 97F, 0F, 0F), rotate(0.48F, 58F, 0F, 0F), rotate(0.58F, 19F, 0F, 0F),
                    rotate(0.68F, 18F, 0F, 0F), rotate(0.75F, 31F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("rightForeShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 16F, 0F, 0F), rotate(0.22F, 76F, 0F, 0F),
                    rotate(0.35F, 88F, 0F, 0F), rotate(0.48F, 25F, 0F, 0F), rotate(0.58F, 11F, 0F, 0F),
                    rotate(0.68F, 20F, 0F, 0F), rotate(0.75F, 42F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("leftHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -17F, 0F, 0F), rotate(0.22F, -5F, 0F, 0F),
                    rotate(0.35F, 4F, 0F, 0F), rotate(0.48F, -12F, 0F, 0F), rotate(0.58F, -24F, 0F, 0F),
                    rotate(0.68F, -16F, 0F, 0F), rotate(0.75F, 9F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("rightHind", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, -23F, 0F, 0F), rotate(0.22F, -11F, 0F, 0F),
                    rotate(0.35F, -4F, 0F, 0F), rotate(0.48F, -24F, 0F, 0F), rotate(0.58F, -31F, 0F, 0F),
                    rotate(0.68F, -19F, 0F, 0F), rotate(0.75F, 4F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("leftHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 24F, 0F, 0F), rotate(0.22F, 42F, 0F, 0F),
                    rotate(0.35F, 54F, 0F, 0F), rotate(0.48F, 36F, 0F, 0F), rotate(0.58F, 35F, 0F, 0F),
                    rotate(0.68F, 26F, 0F, 0F), rotate(0.75F, 11F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("rightHindShin", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 30F, 0F, 0F), rotate(0.22F, 37F, 0F, 0F),
                    rotate(0.35F, 44F, 0F, 0F), rotate(0.48F, 42F, 0F, 0F), rotate(0.58F, 46F, 0F, 0F),
                    rotate(0.68F, 34F, 0F, 0F), rotate(0.75F, 14F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("tail", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 8F, 6F, 0F), rotate(0.22F, 35F, 36F, 0F),
                    rotate(0.35F, 54F, 54F, 0F), rotate(0.48F, 41F, 47F, 0F), rotate(0.58F, 16F, 24F, 0F),
                    rotate(0.68F, 12F, -7F, 0F), rotate(0.75F, 23F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.08F, 4F, 6F, 0F), rotate(0.22F, 21F, 24F, 4F),
                    rotate(0.35F, 38F, 38F, 8F), rotate(0.48F, 27F, 31F, 10F), rotate(0.58F, 2F, 13F, 6F),
                    rotate(0.68F, -6F, 0F, 0F), rotate(0.75F, 8F, 0F, 0F), rotate(0.8F, 0F, 0F, 0F)))
            .build();

    // Brace the haft across the canter, compensating for the change of grip from idle to ride.
    public static final AnimationDefinition PASS = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("body", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, -6F, 0F, 4F), rotate(0.45F, 8F, 0F, 12F),
                    rotate(0.74F, 9F, 0F, 14F), rotate(1.3F, 6F, 0F, 12F), rotate(1.9F, 10F, 0F, 15F),
                    rotate(2.5F, 7F, 0F, 13F), rotate(3F, 8F, 0F, 12F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, 3F, 12F, -2F), rotate(0.45F, -8F, 20F, -10F),
                    rotate(0.74F, -13F, 17F, -12F), rotate(1.3F, -10F, 13F, -8F), rotate(1.9F, -15F, 20F, -11F),
                    rotate(2.5F, -12F, 16F, -10F), rotate(3F, -10F, 14F, -9F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, -7F, 0F, 0F), rotate(0.45F, -18F, 0F, 0F),
                    rotate(0.74F, -14F, 0F, 0F), rotate(1.3F, -12F, 0F, 0F), rotate(1.9F, -18F, 0F, 0F),
                    rotate(2.5F, -15F, 0F, 0F), rotate(3F, -13F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.18F, -3F, 0F, 0F), rotate(0.45F, 2F, 0F, 0F),
                    rotate(0.74F, 17F, 0F, 0F), rotate(1.3F, 12F, 0F, 0F), rotate(1.9F, 19F, 0F, 0F),
                    rotate(2.5F, 14F, 0F, 0F), rotate(3F, 17F, 0F, 0F)))
            .addAnimation("scythe", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.1F, 2.7F, 13.15F, 5.92F), turn(0.2F, -6.3F, 41.15F, 22.92F),
                    turn(0.3F, -15.3F, 80.15F, 44.92F), turn(0.38F, -19.3F, 103.15F, 57.92F), turn(0.45F, -17.3F, 112.15F, 64.92F),
                    turn(0.5F, -17.3F, 112.15F, 64.92F), turn(0.55F, -26.98F, 113.81F, 76.83F), turn(0.6F, -47.66F, 117.45F, 103.27F),
                    turn(0.65F, -67.67F, 121.09F, 129.87F), turn(0.7F, -75.45F, 122.74F, 142.32F), turn(0.8F, -74.02F, 122.74F, 142.63F),
                    turn(0.9F, -78.58F, 122.74F, 141.07F), turn(1F, -83.02F, 122.74F, 139.63F), turn(1.1F, -81.08F, 122.74F, 140.44F),
                    turn(1.2F, -78.02F, 122.74F, 141.63F), turn(1.3F, -75.45F, 122.74F, 142.32F), turn(1.4F, -74.02F, 122.74F, 142.63F),
                    turn(1.5F, -78.58F, 122.74F, 141.07F), turn(1.6F, -83.02F, 122.74F, 139.63F), turn(1.7F, -81.08F, 122.74F, 140.44F),
                    turn(1.8F, -78.02F, 122.74F, 141.63F), turn(1.9F, -75.45F, 122.74F, 142.32F), turn(2F, -74.02F, 122.74F, 142.63F),
                    turn(2.1F, -78.58F, 122.74F, 141.07F), turn(2.2F, -83.02F, 122.74F, 139.63F), turn(2.3F, -81.08F, 122.74F, 140.44F),
                    turn(2.4F, -78.02F, 122.74F, 141.63F), turn(2.5F, -75.45F, 122.74F, 142.32F), turn(2.6F, -74.02F, 122.74F, 142.63F),
                    turn(2.7F, -78.58F, 122.74F, 141.07F), turn(2.8F, -83.02F, 122.74F, 139.63F), turn(2.9F, -81.08F, 122.74F, 140.44F),
                    turn(3F, -78.02F, 122.74F, 141.63F)))
            .addAnimation("leftSleeve", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.1F, -2.97F, -2.03F, -4F), turn(0.2F, -9.97F, -10.03F, -6.7F),
                    turn(0.3F, -23.97F, -24.03F, -5.34F), turn(0.38F, -30.97F, -31.03F, -3.02F), turn(0.45F, -31.21F, -27.7F, -1.53F),
                    turn(0.5F, -32.2F, -27.13F, -2.13F), turn(0.55F, -31.09F, -24.52F, -0.2F), turn(0.6F, -27.92F, -18.94F, 4.64F),
                    turn(0.65F, -25.21F, -13.73F, 8.5F), turn(0.7F, -24.92F, -11.64F, 9F), turn(0.8F, -25.26F, -13.06F, 7.08F),
                    turn(0.9F, -23.34F, -13.99F, 7.45F), turn(1F, -20.36F, -15.02F, 8.51F), turn(1.1F, -19.21F, -14.74F, 10.13F),
                    turn(1.2F, -20.02F, -13.01F, 12.48F), turn(1.3F, -22.06F, -13.16F, 11.06F), turn(1.4F, -22.94F, -14.16F, 9.1F),
                    turn(1.5F, -22.22F, -14.44F, 8.71F), turn(1.6F, -20.8F, -14.72F, 8.38F), turn(1.7F, -21.24F, -13.77F, 8.3F),
                    turn(1.8F, -23.32F, -11.6F, 9.16F), turn(1.9F, -25.94F, -11.63F, 7.12F), turn(2F, -26.34F, -12.76F, 5.8F),
                    turn(2.1F, -24.36F, -13.44F, 6.83F), turn(2.2F, -21.41F, -14.39F, 7.98F), turn(2.3F, -20.36F, -14.2F, 8.98F),
                    turn(2.4F, -21.22F, -12.64F, 10.59F), turn(2.5F, -23.16F, -12.96F, 9.12F), turn(2.6F, -23.58F, -13.96F, 8.23F),
                    turn(2.7F, -22.16F, -14.22F, 9.48F), turn(2.8F, -20.11F, -14.67F, 10.48F), turn(2.9F, -19.99F, -13.96F, 10.91F),
                    turn(3F, -21.59F, -12.04F, 11.71F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.1F, -2.9F, 0.26F, 0.88F), move(0.2F, -4.61F, 1.4F, 2.43F),
                    move(0.3F, -6.66F, 3.98F, 1.95F), move(0.38F, -7.57F, 6.67F, 1.32F), move(0.45F, -7.85F, 8.11F, 1.63F),
                    move(0.5F, -7.85F, 8.11F, 1.63F), move(0.55F, -8.28F, 7.64F, 2.57F), move(0.6F, -9.42F, 6.53F, 4.65F),
                    move(0.65F, -10.78F, 5.31F, 6.69F), move(0.7F, -11.67F, 4.62F, 7.58F), move(0.8F, -12.07F, 4.39F, 7.51F),
                    move(0.9F, -10.76F, 5.02F, 7.67F), move(1F, -9.38F, 5.44F, 7.74F), move(1.1F, -10.02F, 5.27F, 7.72F),
                    move(1.2F, -10.99F, 4.95F, 7.68F), move(1.3F, -11.67F, 4.62F, 7.58F), move(1.4F, -12.07F, 4.39F, 7.51F),
                    move(1.5F, -10.76F, 5.02F, 7.67F), move(1.6F, -9.38F, 5.44F, 7.74F), move(1.7F, -10.02F, 5.27F, 7.72F),
                    move(1.8F, -10.99F, 4.95F, 7.68F), move(1.9F, -11.67F, 4.62F, 7.58F), move(2F, -12.07F, 4.39F, 7.51F),
                    move(2.1F, -10.76F, 5.02F, 7.67F), move(2.2F, -9.38F, 5.44F, 7.74F), move(2.3F, -10.02F, 5.27F, 7.72F),
                    move(2.4F, -10.99F, 4.95F, 7.68F), move(2.5F, -11.67F, 4.62F, 7.58F), move(2.6F, -12.07F, 4.39F, 7.51F),
                    move(2.7F, -10.76F, 5.02F, 7.67F), move(2.8F, -9.38F, 5.44F, 7.74F), move(2.9F, -10.02F, 5.27F, 7.72F),
                    move(3F, -10.99F, 4.95F, 7.68F)))
            .build();

    // Carry the reap through. Turn the sleeve over as the waist starts back, then let the arm catch up.
    public static final AnimationDefinition RETURN = AnimationDefinition.Builder.withLength(2.35F)
            .addAnimation("waist", spin(
                    rotate(1.1F, 0F, 78F, 0F), rotate(1.23F, 0F, 92F, 0F), rotate(1.36F, 0F, 89F, 0F),
                    rotate(1.47F, 0F, 76F, 0F), rotate(1.55F, 0F, 48F, 0F), rotate(1.6F, 0F, 14F, 0F),
                    rotate(1.67F, 0F, -44F, 0F), rotate(1.79F, 0F, -83F, 0F), rotate(1.95F, 0F, -66F, 0F),
                    rotate(2.17F, 0F, -19F, 0F), rotate(2.35F, 0F, 0F, 0F)))
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.1F, 0F, -1.7F, -6F), move(1.23F, 0F, -1F, -5F), move(1.36F, 0F, -1.4F, -4F),
                    move(1.47F, 0F, -2F, -5F), move(1.55F, 0F, -2.6F, -7F), move(1.6F, 0F, -3F, -8F),
                    move(1.67F, 0F, -2F, -6F), move(1.79F, 0F, -1F, -3F), move(1.95F, 0F, -0.5F, 1F),
                    move(2.17F, 0F, 0F, 1F), move(2.35F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(1.1F, -12F, -83F, -4F), rotate(1.23F, -8F, -95F, -3F), rotate(1.36F, -9F, -103F, 0F),
                    rotate(1.47F, -10F, -106F, 2F), rotate(1.55F, -13F, -89F, 4F), rotate(1.6F, -13F, -56F, 4F),
                    rotate(1.67F, -5F, -4F, 6F), rotate(1.79F, 2F, 27F, 4F), rotate(1.95F, 4F, 22F, 3F),
                    rotate(2.17F, 0F, 6F, 1F), rotate(2.35F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(1.1F, 5F, -58F, -16F), rotate(1.23F, 9F, -60F, -19F), rotate(1.36F, 4F, -54F, -20F),
                    rotate(1.47F, -7F, -36F, -13F), rotate(1.55F, -8F, -15F, 3F), rotate(1.6F, 4F, 8F, 12F),
                    rotate(1.67F, 20F, 25F, 22F), rotate(1.79F, 32F, 37F, 26F), rotate(1.95F, 29F, 32F, 19F),
                    rotate(2.17F, 11F, 13F, 7F), rotate(2.35F, 0F, 0F, 0F)))
            .addAnimation("elbow", spin(
                    rotate(1.1F, -36F, 15F, 14F), rotate(1.23F, -55F, 17F, 15F), rotate(1.36F, -64F, 18F, 12F),
                    rotate(1.47F, -54F, 22F, 6F), rotate(1.55F, -43F, 20F, 3F), rotate(1.6F, -30F, 15F, 1F),
                    rotate(1.67F, -16F, 6F, 0F), rotate(1.79F, -9F, -3F, 0F), rotate(1.95F, -13F, -6F, 0F),
                    rotate(2.17F, -7F, -3F, 0F), rotate(2.35F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(1.1F, 19F, 0F, 15F), rotate(1.23F, 24F, 0F, 19F), rotate(1.36F, 18F, 0F, 12F),
                    rotate(1.47F, 13F, 0F, 6F), rotate(1.55F, 8F, 0F, -5F), rotate(1.6F, 6F, 0F, -12F),
                    rotate(1.67F, 4F, 0F, -21F), rotate(1.79F, 0F, 0F, -26F), rotate(1.95F, -6F, 0F, -12F),
                    rotate(2.17F, -3F, 0F, 3F), rotate(2.35F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    turn(1.1F, -1.01F, 33.29F, -0.41F), turn(1.22F, -1.83F, 31.33F, -0.75F), turn(1.3F, 0.27F, 30.15F, -2.37F),
                    turn(1.38F, 2.92F, 29.2F, -4.06F), turn(1.47F, 8.01F, 28.35F, -5.81F), turn(1.53F, 12.76F, 27.79F, -8.65F),
                    turn(1.6F, 15.22F, 27.17F, -10.48F), turn(1.68F, 10.37F, 26.51F, -12.31F), turn(1.8F, 0.85F, 25.68F, -14.11F),
                    turn(1.94F, -8.85F, 21.07F, -10.98F), turn(2.06F, -7.84F, 9.94F, -4.98F), turn(2.2F, -3.12F, 1.48F, -0.15F),
                    turn(2.35F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(
                    turn(1.1F, 168F, 20F, 122.18F), turn(1.22F, 159F, 31F, 132.49F), turn(1.3F, 132F, 43F, 137.26F),
                    turn(1.38F, 78F, 44F, 137.87F), turn(1.47F, -14F, 44F, 106.38F), turn(1.53F, -95F, 44F, 42.7F),
                    turn(1.6F, -180F, 38F, -40.97F), turn(1.68F, -179F, 21F, -42.63F), turn(1.8F, -178F, 10F, -39.23F),
                    turn(1.94F, -146F, 3F, -31.97F), turn(2.06F, -85F, -2F, -24.96F), turn(2.2F, -23F, -2F, -8.3F),
                    turn(2.35F, 0F, 0F, 0F)))
            .addAnimation("scythe", spin(
                    turn(1.1F, -10F, 8F, 32.72F), turn(1.22F, -6F, 4F, 41.8F), turn(1.3F, 0F, 0F, 47.42F),
                    turn(1.38F, 0F, 0F, 49.91F), turn(1.47F, 0F, 0F, 49.28F), turn(1.53F, 0F, 0F, 47.49F),
                    turn(1.6F, 0F, 0F, 45.69F), turn(1.68F, 0F, 0F, 43.88F), turn(1.8F, 0F, 0F, 40.06F),
                    turn(1.94F, 0F, 0F, 37.12F), turn(2.06F, 0F, 0F, 28.05F), turn(2.2F, 0F, 0F, 9.75F),
                    turn(2.35F, 0F, 0F, 0F)))
            .addAnimation("shoulder", spin(
                    turn(1.1F, 0F, 0F, 0F), turn(1.22F, -6F, 0F, 0F), turn(1.3F, -13F, 0F, 0F),
                    turn(1.38F, -19F, 0F, 0F), turn(1.47F, -24F, 0F, 0F), turn(1.53F, -29F, 0F, 0F),
                    turn(1.6F, -32F, 0F, 0F), turn(1.68F, -28F, 0F, 0F), turn(1.8F, -20F, 0F, 0F),
                    turn(1.94F, -10F, 0F, 0F), turn(2.06F, -5F, 0F, 0F), turn(2.2F, -1F, 0F, 0F),
                    turn(2.35F, 0F, 0F, 0F)))
            .addAnimation("scythe", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.1F, -4.39F, -1.48F, -0.81F), move(1.22F, -3.9F, -0.8F, -0.42F), move(1.3F, -2.98F, -0.37F, 0F),
                    move(1.38F, -1.99F, -0.18F, 0F), move(1.47F, -1.99F, -0.21F, 0F), move(1.53F, -1.98F, -0.28F, 0F),
                    move(1.6F, -1.97F, -0.35F, 0F), move(1.68F, -1.96F, -0.42F, 0F), move(1.8F, -1.92F, -0.55F, 0F),
                    move(1.94F, -0.95F, -0.33F, 0F), move(2.06F, 0F, 0F, 0F), move(2.2F, 0F, 0F, 0F),
                    move(2.35F, 0F, 0F, 0F)))
            .addAnimation("blade", spin(
                    rotate(1.1F, -13F, -39F, 0F), rotate(1.22F, -13F, -39F, 0F), rotate(1.3F, -13F, -39F, 0F),
                    rotate(1.38F, -13F, -39F, 0F), rotate(1.47F, -13F, -39F, 0F), rotate(1.53F, -13F, -39F, 0F),
                    rotate(1.6F, -13F, -39F, 0F), rotate(1.68F, -13F, -39F, 0F), rotate(1.8F, -13F, -39F, 0F),
                    rotate(1.94F, -11.8F, -35.4F, 0F), rotate(2.06F, -7.71F, -23.14F, 0F), rotate(2.2F, -2.34F, -7.03F, 0F),
                    rotate(2.35F, 0F, 0F, 0F)))
            .build();

    // Sink into a low backswing. Lead with the hips and follow the release across the chest.
    public static final AnimationDefinition WIDE = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("waist", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, 0F, -10F, 0F), rotate(0.35F, 0F, -37F, 0F),
                    rotate(0.59F, 0F, -56F, 0F), rotate(0.72F, 0F, -35F, 0F), rotate(0.82F, 0F, 31F, 0F),
                    rotate(0.93F, 0F, 88F, 0F), rotate(1.1F, 0F, 69F, 0F), rotate(1.32F, 0F, 21F, 0F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("rider", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.15F, 0F, -0.4F, 1F), move(0.35F, 0F, -2F, 2F),
                    move(0.59F, 0F, -3F, 3F), move(0.72F, 0F, -3F, 1F), move(0.82F, 0F, -3F, -6F),
                    move(0.93F, 0F, -2F, -7F), move(1.1F, 0F, -1F, -4F), move(1.32F, 0F, 0F, -1F),
                    move(1.5F, 0F, 0F, 0F)))
            .addAnimation("head", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, 2F, 12F, 1F), rotate(0.35F, 1F, 44F, 4F),
                    rotate(0.59F, 4F, 61F, 7F), rotate(0.72F, -2F, 38F, 6F), rotate(0.82F, -9F, -40F, 0F),
                    rotate(0.93F, -6F, -93F, -8F), rotate(1.1F, -2F, -74F, -6F), rotate(1.32F, 1F, -24F, -2F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("rightSleeve", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, -6F, 7F, 6F), rotate(0.35F, -15F, 22F, 23F),
                    rotate(0.59F, -19F, 33F, 32F), rotate(0.72F, -12F, 23F, 22F), rotate(0.82F, 18F, -15F, -7F),
                    rotate(0.93F, 39F, -25F, -12F), rotate(1.1F, 31F, -15F, -7F), rotate(1.32F, 11F, -4F, 1F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("elbow", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, -5F, 0F, 0F), rotate(0.35F, -14F, 0F, 0F),
                    rotate(0.59F, -21F, 0F, 0F), rotate(0.72F, -28F, 0F, 0F), rotate(0.82F, -42F, 0F, 0F),
                    rotate(0.93F, -34F, 0F, 0F), rotate(1.1F, -20F, 0F, 0F), rotate(1.32F, -9F, 0F, 0F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("train", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, 0F, 0F, -3F), rotate(0.35F, -6F, 0F, -14F),
                    rotate(0.59F, -9F, 0F, -19F), rotate(0.72F, -3F, 0F, -11F), rotate(0.82F, 14F, 0F, 12F),
                    rotate(0.93F, 26F, 0F, 29F), rotate(1.1F, 17F, 0F, 22F), rotate(1.32F, 4F, 0F, 8F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("body", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.15F, 0.82F, 7.16F, 0.61F), turn(0.35F, -0.62F, 23.56F, 4.81F),
                    turn(0.6F, -6.93F, 30.88F, 8.04F), turn(0.71F, -1.97F, 33.98F, 3.01F), turn(0.77F, 4.42F, 37.69F, -0.89F),
                    turn(0.79F, 7.62F, 37.54F, -4.84F), turn(0.81F, 8.84F, 37.37F, -6.79F), turn(0.85F, 8.37F, 36.97F, -11.65F),
                    turn(0.95F, 4.05F, 35.69F, -16.22F), turn(1.1F, 1.99F, 28.29F, -12.41F), turn(1.32F, 0.48F, 7.89F, -2.28F),
                    turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.15F, 0F, -14F, -5.78F), turn(0.35F, 0F, -34F, -14.38F),
                    turn(0.6F, 0F, -42F, -18.92F), turn(0.71F, 0F, -36F, -19.99F), turn(0.77F, 0F, -29F, -17.79F),
                    turn(0.79F, 0F, -18F, -17.69F), turn(0.81F, 0F, 3F, -17.58F), turn(0.85F, 0F, 26F, -20.31F),
                    turn(0.95F, 4F, 55F, -23.44F), turn(1.1F, 11F, 44F, -13.82F), turn(1.32F, 6F, 13F, -1.57F),
                    turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("scythe", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.15F, 0F, 0F, 1.41F), turn(0.35F, 0F, 0F, 12.19F),
                    turn(0.6F, 0F, 0F, 13.03F), turn(0.71F, 0F, 0F, 17.01F), turn(0.77F, 0F, 0F, 24.19F),
                    turn(0.79F, 0F, 0F, 21.28F), turn(0.81F, 0F, 0F, 20.38F), turn(0.85F, 0F, 0F, 18.61F),
                    turn(0.95F, 0F, 0F, 12.36F), turn(1.1F, 0F, 0F, 6.72F), turn(1.32F, 0F, 0F, 2.56F),
                    turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("shoulder", spin(
                    turn(0F, 0F, 0F, 0F), turn(0.15F, -6F, 0F, 0F), turn(0.35F, -19F, 0F, 0F),
                    turn(0.6F, -19F, 0F, 0F), turn(0.71F, -24F, 0F, 0F), turn(0.77F, -30F, 0F, 0F),
                    turn(0.79F, -33F, 0F, 0F), turn(0.81F, -34F, 0F, 0F), turn(0.85F, -33F, 0F, 0F),
                    turn(0.95F, -23F, 0F, 0F), turn(1.1F, -13F, 0F, 0F), turn(1.32F, -4F, 0F, 0F),
                    turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("blade", spin(
                    rotate(0F, 0F, 0F, 0F), rotate(0.15F, -5F, -15F, 0F), rotate(0.35F, -13F, -39F, 0F),
                    rotate(0.6F, -13F, -39F, 0F), rotate(0.71F, -13F, -39F, 0F), rotate(0.77F, -13F, -39F, 0F),
                    rotate(0.79F, -13F, -39F, 0F), rotate(0.81F, -13F, -39F, 0F), rotate(0.85F, -13F, -39F, 0F),
                    rotate(0.95F, -13F, -39F, 0F), rotate(1.1F, -13F, -39F, 0F), rotate(1.32F, -13F, -39F, 0F),
                    rotate(1.5F, 0F, 0F, 0F)))
            .build();
}
