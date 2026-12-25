package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class LilithMonarchAnimations {
    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe move(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition PERCH = AnimationDefinition.Builder.withLength(7.6F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 4F, -6F, 3F),
                    turn(1.42F, 0F, -52F, -4F),
                    turn(2.5F, -4F, -66F, -9F),
                    turn(3.2F, 3F, -60F, 1F),
                    turn(3.65F, 7F, -12F, 9F),
                    turn(4.24F, 2F, 4F, 2F),
                    turn(4.64F, -5F, 58F, -6F),
                    turn(5.8F, 6F, 73F, 4F),
                    turn(6.36F, 4F, 69F, 7F),
                    turn(7F, 1F, 7F, -3F),
                    turn(7.6F, 0F, 0F, 0F)))
            .build();

    // Counterpitch the shoulders so the wrists can trail the stroke in world space.
    public static final AnimationDefinition FLY = AnimationDefinition.Builder.withLength(2.8F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 80F, 0F, 0F),
                    turn(0.68F, 76F, 0F, 0F),
                    turn(1.18F, 78F, 0F, 0F),
                    turn(1.93F, 85F, 0F, 0F),
                    turn(2.33F, 82F, 0F, 0F),
                    turn(2.8F, 80F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.68F, 0F, -10F, 2F),
                    move(1.18F, 0F, -13F, 3F),
                    move(1.93F, 0F, 10F, -4F),
                    move(2.33F, 0F, 11F, -3F),
                    move(2.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -72F, 0F, 0F),
                    turn(0.68F, -67F, 0F, 0F),
                    turn(1.18F, -66F, 0F, 0F),
                    turn(1.93F, -78F, 0F, 0F),
                    turn(2.33F, -76F, 0F, 0F),
                    turn(2.8F, -72F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 13F, 19F),
                    move(0.68F, 0F, 12F, 17F),
                    move(1.18F, 0F, 10F, 19F),
                    move(1.93F, 0F, 15F, 21F),
                    move(2.33F, 0F, 14F, 20F),
                    move(2.8F, 0F, 13F, 19F)))
            .addAnimation("left_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(0.68F, -76F, 0F, 0F),
                    turn(1.18F, -78F, 0F, 0F),
                    turn(1.93F, -85F, 0F, 0F),
                    turn(2.33F, -82F, 0F, 0F),
                    turn(2.8F, -80F, 0F, 0F)))
            .addAnimation("right_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(0.68F, -76F, 0F, 0F),
                    turn(1.18F, -78F, 0F, 0F),
                    turn(1.93F, -85F, 0F, 0F),
                    turn(2.33F, -82F, 0F, 0F),
                    turn(2.8F, -80F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, 69F, 1F),
                    turn(0.52F, 58F, 74F, -42F),
                    turn(0.94F, 68F, 81F, -55F),
                    turn(1.21F, 80F, 86F, -37F),
                    turn(1.55F, 88F, 87F, 14F),
                    turn(1.93F, 92F, 79F, 44F),
                    turn(2.23F, 77F, 66F, 32F),
                    turn(2.8F, 72F, 69F, 1F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -5F, -82F),
                    turn(0.52F, 0F, -12F, -69F),
                    turn(0.94F, 0F, -9F, -95F),
                    turn(1.21F, 0F, 2F, -131F),
                    turn(1.55F, 0F, 5F, -138F),
                    turn(1.93F, 0F, -7F, -110F),
                    turn(2.23F, 0F, -14F, -85F),
                    turn(2.8F, 0F, -5F, -82F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, -69F, -1F),
                    turn(0.52F, 58F, -74F, 42F),
                    turn(0.94F, 68F, -81F, 55F),
                    turn(1.21F, 80F, -86F, 37F),
                    turn(1.55F, 88F, -87F, -14F),
                    turn(1.93F, 92F, -79F, -44F),
                    turn(2.23F, 77F, -66F, -32F),
                    turn(2.8F, 72F, -69F, -1F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 5F, 82F),
                    turn(0.52F, 0F, 12F, 69F),
                    turn(0.94F, 0F, 9F, 95F),
                    turn(1.21F, 0F, -2F, 131F),
                    turn(1.55F, 0F, -5F, 138F),
                    turn(1.93F, 0F, 7F, 110F),
                    turn(2.23F, 0F, 14F, 85F),
                    turn(2.8F, 0F, 5F, 82F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, -4F),
                    turn(1F, -23F, 0F, -6F),
                    turn(2F, -32F, 0F, -3F),
                    turn(2.8F, -26F, 0F, -4F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(1F, 114F, 0F, 0F),
                    turn(2F, 121F, 0F, 0F),
                    turn(2.8F, 118F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(1F, 0F, 18.48F, 0F),
                    move(2F, 0F, 21.42F, 0F),
                    move(2.8F, 0F, 20.16F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, 4F),
                    turn(1F, -23F, 0F, 6F),
                    turn(2F, -32F, 0F, 3F),
                    turn(2.8F, -26F, 0F, 4F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(1F, 114F, 0F, 0F),
                    turn(2F, 121F, 0F, 0F),
                    turn(2.8F, 118F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(1F, 0F, 18.48F, 0F),
                    move(2F, 0F, 21.42F, 0F),
                    move(2.8F, 0F, 20.16F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -53F, 0F, 0F),
                    turn(0.93F, -44F, 0F, -3F),
                    turn(1.86F, -63F, 0F, 2F),
                    turn(2.8F, -53F, 0F, 0F)))
            .build();

    // Match FLY at both ends. The game supplies forward travel. Talons strike at 1.2 s.
    public static final AnimationDefinition STOOP = AnimationDefinition.Builder.withLength(2.6F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 80F, 0F, 0F),
                    turn(0.32F, 84F, 0F, 0F),
                    turn(0.76F, 132F, 0F, 0F),
                    turn(0.94F, 118F, 0F, 0F),
                    turn(1.2F, -12F, 0F, 0F),
                    turn(1.4F, -3F, 0F, 0F),
                    turn(1.87F, 49F, 0F, 0F),
                    turn(2.6F, 80F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 21F, 5F),
                    move(0.76F, 0F, 13F, 1F),
                    move(0.94F, 0F, 7F, -5F),
                    move(1.09F, 0F, 7F, -8F),
                    move(1.16F, 0F, -12F, -9F),
                    move(1.2F, 0F, -21F, -10F),
                    move(1.4F, 0F, -10F, -9F),
                    move(1.87F, 0F, 19F, -4F),
                    move(2.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -72F, 0F, 0F),
                    turn(0.32F, -62F, 0F, 0F),
                    turn(0.76F, -70F, 0F, 0F),
                    turn(0.94F, -69F, 0F, 0F),
                    turn(1.2F, 27F, 0F, 0F),
                    turn(1.4F, 11F, 0F, 0F),
                    turn(1.87F, -40F, 0F, 0F),
                    turn(2.6F, -72F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 13F, 19F),
                    move(0.32F, 0F, 14F, 19F),
                    move(0.76F, 0F, 15F, 21F),
                    move(0.94F, 0F, 11F, 16F),
                    move(1.2F, 0F, 0F, 0F),
                    move(1.4F, 0F, 2F, 1F),
                    move(1.87F, 0F, 8F, 11F),
                    move(2.6F, 0F, 13F, 19F)))
            .addAnimation("left_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(0.32F, -84F, 0F, 0F),
                    turn(0.76F, -80F, 0F, 0F),
                    turn(0.94F, -78F, 0F, 0F),
                    turn(1.2F, 0F, 0F, 0F),
                    turn(1.4F, -3F, 0F, 0F),
                    turn(1.87F, -50F, 0F, 0F),
                    turn(2.6F, -80F, 0F, 0F)))
            .addAnimation("right_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(0.32F, -84F, 0F, 0F),
                    turn(0.76F, -80F, 0F, 0F),
                    turn(0.94F, -78F, 0F, 0F),
                    turn(1.2F, 0F, 0F, 0F),
                    turn(1.4F, -3F, 0F, 0F),
                    turn(1.87F, -50F, 0F, 0F),
                    turn(2.6F, -80F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, 69F, 1F),
                    turn(0.3F, 70F, 78F, -30F),
                    turn(0.74F, 49F, 14F, 17F),
                    turn(0.95F, 43F, 13F, 26F),
                    turn(1.19F, 9F, 73F, -43F),
                    turn(1.42F, 22F, 86F, -25F),
                    turn(1.91F, 73F, 78F, 31F),
                    turn(2.6F, 72F, 69F, 1F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -5F, -82F),
                    turn(0.3F, 0F, -4F, -90F),
                    turn(0.74F, 0F, -18F, -92F),
                    turn(0.95F, 0F, -13F, -96F),
                    turn(1.19F, 0F, 1F, -103F),
                    turn(1.42F, 0F, 9F, -134F),
                    turn(1.91F, 0F, -9F, -99F),
                    turn(2.6F, 0F, -5F, -82F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, -69F, -1F),
                    turn(0.3F, 70F, -78F, 30F),
                    turn(0.74F, 49F, -14F, -17F),
                    turn(0.95F, 43F, -13F, -26F),
                    turn(1.19F, 9F, -73F, 43F),
                    turn(1.42F, 22F, -86F, 25F),
                    turn(1.91F, 73F, -78F, -31F),
                    turn(2.6F, 72F, -69F, -1F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 5F, 82F),
                    turn(0.3F, 0F, 4F, 90F),
                    turn(0.74F, 0F, 18F, 92F),
                    turn(0.95F, 0F, 13F, 96F),
                    turn(1.19F, 0F, -1F, 103F),
                    turn(1.42F, 0F, -9F, 134F),
                    turn(1.91F, 0F, 9F, 99F),
                    turn(2.6F, 0F, 5F, 82F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, -4F),
                    turn(0.76F, -24F, 0F, -4F),
                    turn(0.94F, -52F, 0F, -13F),
                    turn(1.19F, -51F, 0F, -16F),
                    turn(1.41F, -45F, 0F, -15F),
                    turn(1.83F, -29F, 0F, -8F),
                    turn(2.6F, -26F, 0F, -4F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(0.76F, 115F, 0F, 0F),
                    turn(0.94F, 69F, 0F, 0F),
                    turn(1.19F, 32F, 0F, 0F),
                    turn(1.41F, 21F, 0F, 0F),
                    turn(1.83F, 53F, 0F, 0F),
                    turn(2.6F, 118F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(0.76F, 0F, 18.9F, 0F),
                    move(0.94F, 0F, 0F, 0F),
                    move(1.19F, 0F, 0F, 0F),
                    move(1.41F, 0F, 0F, 0F),
                    move(1.83F, 0F, 0F, 0F),
                    move(2.6F, 0F, 20.16F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, 4F),
                    turn(0.76F, -24F, 0F, 4F),
                    turn(0.94F, -52F, 0F, 13F),
                    turn(1.19F, -51F, 0F, 16F),
                    turn(1.41F, -45F, 0F, 15F),
                    turn(1.83F, -29F, 0F, 8F),
                    turn(2.6F, -26F, 0F, 4F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(0.76F, 115F, 0F, 0F),
                    turn(0.94F, 69F, 0F, 0F),
                    turn(1.19F, 32F, 0F, 0F),
                    turn(1.41F, 21F, 0F, 0F),
                    turn(1.83F, 53F, 0F, 0F),
                    turn(2.6F, 118F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(0.76F, 0F, 18.9F, 0F),
                    move(0.94F, 0F, 0F, 0F),
                    move(1.19F, 0F, 0F, 0F),
                    move(1.41F, 0F, 0F, 0F),
                    move(1.83F, 0F, 0F, 0F),
                    move(2.6F, 0F, 20.16F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -53F, 0F, 0F),
                    turn(0.8F, -58F, 0F, 0F),
                    turn(1.2F, 23F, 0F, 0F),
                    turn(1.52F, 8F, 0F, 0F),
                    turn(2.6F, -53F, 0F, 0F)))
            .build();

    // Counterrotate the hips to hold the perch through the downstroke at 1.34 s.
    public static final AnimationDefinition WINGS = AnimationDefinition.Builder.withLength(2.9F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.35F, 19F, 0F, 0F),
                    turn(0.84F, -9F, 0F, 0F),
                    turn(1.09F, -29F, 0F, 0F),
                    turn(1.34F, 32F, 0F, 0F),
                    turn(1.5F, 39F, 0F, 0F),
                    turn(1.98F, -12F, 0F, 0F),
                    turn(2.42F, 7F, 0F, 0F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.35F, 0F, -0.708F, -4.232F),
                    move(0.84F, 0F, -0.16F, 2.034F),
                    move(1.09F, 0F, -1.63F, 6.303F),
                    move(1.34F, 0F, -1.975F, -6.889F),
                    move(1.5F, 0F, -2.897F, -8.181F),
                    move(1.98F, 0F, -0.284F, 2.703F),
                    move(2.42F, 0F, -0.097F, -1.584F),
                    move(2.9F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.35F, -19F, 0F, 0F),
                    turn(0.84F, 9F, 0F, 0F),
                    turn(1.09F, 29F, 0F, 0F),
                    turn(1.34F, -32F, 0F, 0F),
                    turn(1.5F, -39F, 0F, 0F),
                    turn(1.98F, 12F, 0F, 0F),
                    turn(2.42F, -7F, 0F, 0F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.35F, -19F, 0F, 0F),
                    turn(0.84F, 9F, 0F, 0F),
                    turn(1.09F, 29F, 0F, 0F),
                    turn(1.34F, -32F, 0F, 0F),
                    turn(1.5F, -39F, 0F, 0F),
                    turn(1.98F, 12F, 0F, 0F),
                    turn(2.42F, -7F, 0F, 0F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.33F, 7F, 13F, 12F),
                    turn(0.79F, -12F, 70F, -30F),
                    turn(1.08F, -24F, 79F, -63F),
                    turn(1.21F, 1F, 95F, -23F),
                    turn(1.34F, 30F, 106F, 26F),
                    turn(1.51F, 38F, 94F, 29F),
                    turn(1.99F, 7F, 72F, -6F),
                    turn(2.52F, 0F, 22F, 12F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.33F, 0F, -4F, -42F),
                    turn(0.79F, 0F, -13F, -68F),
                    turn(1.08F, 0F, 1F, -106F),
                    turn(1.21F, 0F, 4F, -131F),
                    turn(1.34F, 0F, 14F, -119F),
                    turn(1.51F, 0F, 8F, -94F),
                    turn(1.99F, 0F, 0F, -85F),
                    turn(2.52F, 0F, -4F, -43F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.33F, 7F, -13F, -12F),
                    turn(0.79F, -12F, -70F, 30F),
                    turn(1.08F, -24F, -79F, 63F),
                    turn(1.21F, 1F, -95F, 23F),
                    turn(1.34F, 30F, -106F, -26F),
                    turn(1.51F, 38F, -94F, -29F),
                    turn(1.99F, 7F, -72F, 6F),
                    turn(2.52F, 0F, -22F, -12F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.33F, 0F, 4F, 42F),
                    turn(0.79F, 0F, 13F, 68F),
                    turn(1.08F, 0F, -1F, 106F),
                    turn(1.21F, 0F, -4F, 131F),
                    turn(1.34F, 0F, -14F, 119F),
                    turn(1.51F, 0F, -8F, 94F),
                    turn(1.99F, 0F, 0F, 85F),
                    turn(2.52F, 0F, 4F, 43F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.35F, -11F, 4F, 0F),
                    turn(1.08F, 33F, 0F, 0F),
                    turn(1.37F, -16F, 0F, 0F),
                    turn(1.65F, -24F, 0F, -3F),
                    turn(2.04F, 12F, 0F, 2F),
                    turn(2.9F, 0F, 0F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.38F, -13F, 0F, 0F),
                    turn(1.12F, 27F, 0F, 0F),
                    turn(1.62F, -21F, 0F, 0F),
                    turn(2.15F, 11F, 0F, 0F),
                    turn(2.9F, 0F, 0F, 0F)))
            .build();

    // Fold the wrists inward and bring the gem outside the feathers at 1.6 s.
    public static final AnimationDefinition MANTLE = AnimationDefinition.Builder.withLength(3.8F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, -11F, 77F, -28F),
                    turn(1.11F, -4F, 108F, -14F),
                    turn(1.58F, -4F, 152F, 9F),
                    turn(2.12F, -4F, 154F, 10F),
                    turn(2.53F, -4F, 137F, 3F),
                    turn(3F, 8F, 81F, 13F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, 0F, -3F, -83F),
                    turn(1.11F, 0F, 9F, -110F),
                    turn(1.58F, 0F, 41F, -110F),
                    turn(2.12F, 0F, 40F, -109F),
                    turn(2.53F, 0F, 37F, -106F),
                    turn(3F, 0F, 7F, -99F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, -11F, -77F, 28F),
                    turn(1.11F, -4F, -108F, 14F),
                    turn(1.58F, -4F, -152F, -9F),
                    turn(2.12F, -4F, -154F, -10F),
                    turn(2.53F, -4F, -137F, -3F),
                    turn(3F, 8F, -81F, -13F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, 0F, 3F, 83F),
                    turn(1.11F, 0F, -9F, 110F),
                    turn(1.58F, 0F, -41F, 110F),
                    turn(2.12F, 0F, -40F, 109F),
                    turn(2.53F, 0F, -37F, 106F),
                    turn(3F, 0F, -7F, 99F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1F, 1.25F, 1F),
                    size(1.6F, 1F, 2.1F, 1F),
                    size(2.1F, 1F, 2.22F, 1F),
                    size(3F, 1F, 1F, 1F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1F, 1.25F, 1F),
                    size(1.6F, 1F, 2.1F, 1F),
                    size(2.1F, 1F, 2.22F, 1F),
                    size(3F, 1F, 1F, 1F)))
            .addAnimation("mask", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("diadem", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("breast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.85F, 0F, 7F, -4F),
                    move(1.65F, 0F, -12F, -2F),
                    move(2.13F, 0F, -15F, -2F),
                    move(2.84F, 0F, 4F, -6F),
                    move(3.8F, 0F, 0F, 0F)))
            .addAnimation("gem", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.1F, 0F, 0F, 0F),
                    move(1.6F, 0F, 0F, -82F),
                    move(2.14F, 0F, 3F, -86F),
                    move(2.75F, 0F, 0F, 0F),
                    move(3.8F, 0F, 0F, 0F)))
            .build();

    // Reach forward before rolling the crown beneath the face.
    public static final AnimationDefinition STARE = AnimationDefinition.Builder.withLength(3.6F)
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.5F, 1F, 1F, 1F),
                    size(1.3F, 1F, 1F, 2.05F),
                    size(2.15F, 1F, 1F, 2.24F),
                    size(2.74F, 1F, 1F, 1.92F),
                    size(3.6F, 1F, 1F, 1F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.54F, 0F, -0.071F, 1.359F),
                    move(1.36F, 0F, -1.033F, -5.08F),
                    move(2.3F, 0F, -1.218F, -5.494F),
                    move(3.1F, 0F, -0.032F, -0.907F),
                    move(3.6F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 6F, 0F, 0F),
                    turn(1.36F, -23F, 0F, 0F),
                    turn(2.3F, -25F, 0F, 0F),
                    turn(3.1F, -4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 6F, 0F, 0F),
                    turn(1.36F, -23F, 0F, 0F),
                    turn(2.3F, -25F, 0F, 0F),
                    turn(3.1F, -4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -6F, 0F, 0F),
                    turn(1.36F, 23F, 0F, 0F),
                    turn(2.3F, 25F, 0F, 0F),
                    turn(3.1F, 4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.5F, 0F, 5F, 0F),
                    move(1.3F, 0F, -9F, -41F),
                    move(2.15F, 0F, -13F, -47F),
                    move(2.74F, 0F, -7F, -34F),
                    move(3.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.6F, 12F, 7F, -14F),
                    turn(1.24F, -16F, 4F, 21F),
                    turn(1.87F, 12F, 0F, 174F),
                    turn(2.19F, 14F, -4F, 189F),
                    turn(2.54F, 11F, 3F, 178F),
                    turn(3.13F, -4F, 0F, 347F),
                    turn(3.6F, 0F, 0F, 360F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 1F, 60F, 1F),
                    turn(1.86F, 7F, 40F, -15F),
                    turn(2.55F, 4F, 36F, -8F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 0F, 0F, -72F),
                    turn(1.86F, 0F, -14F, -81F),
                    turn(2.55F, 0F, -8F, -77F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 1F, -60F, -1F),
                    turn(1.86F, 7F, -40F, 15F),
                    turn(2.55F, 4F, -36F, 8F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 72F),
                    turn(1.86F, 0F, 14F, 81F),
                    turn(2.55F, 0F, 8F, 77F),
                    turn(3.6F, 0F, 0F, 0F)))
            .build();

    // Release the primaries in sequence, then let the crown fall on its own.
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(6.8F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 3F, 54F, 18F),
                    turn(1.68F, -17F, 80F, -43F),
                    turn(2.46F, -4F, 86F, -21F),
                    turn(3.7F, 9F, 74F, 4F),
                    turn(5F, -4F, 77F, 17F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 0F, -5F, -55F),
                    turn(1.68F, 0F, 6F, -94F),
                    turn(2.46F, 0F, 8F, -120F),
                    turn(3.7F, 0F, -2F, -104F),
                    turn(5F, 0F, 0F, -101F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 3F, -54F, -18F),
                    turn(1.68F, -17F, -80F, 43F),
                    turn(2.46F, -4F, -86F, 21F),
                    turn(3.7F, 9F, -74F, -4F),
                    turn(5F, -4F, -77F, -17F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 0F, 5F, 55F),
                    turn(1.68F, 0F, -6F, 94F),
                    turn(2.46F, 0F, -8F, 120F),
                    turn(3.7F, 0F, 2F, 104F),
                    turn(5F, 0F, 0F, 101F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.74F, 20F, 10F, -13F),
                    turn(1.62F, -22F, -6F, 9F),
                    turn(2.55F, 6F, 0F, 0F),
                    turn(3.5F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.75F, 0F, 2F, 0F),
                    move(2F, 0F, 22F, 0F),
                    move(3.6F, 0F, 31F, 0F),
                    move(5F, 0F, 18F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.68F, 1F, 1F, 1F),
                    size(2.88F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.98F, 1F, 1F, 1F),
                    size(3.21F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.28F, 1F, 1F, 1F),
                    size(3.54F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("breast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.58F, 1F, 1F, 1F),
                    size(3.87F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("mask", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.88F, 1F, 1F, 1F),
                    size(4.2F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.1F, 1F, 1F, 1F),
                    size(3.48F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_fan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.57F, 1F, 1F, 1F),
                    size(3.8F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.84F, 0F, 0F, 0F),
                    move(2.61F, 28F, 38F, 44F),
                    move(3.99F, 72F, -93F, 92F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.84F, 0F, 0F, 0F),
                    turn(2.84F, 43F, 26F, 40F),
                    turn(3.99F, 190F, 93F, 138F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.84F, 1F, 1F, 1F),
                    size(3.99F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.0F, 0F, 0F, 0F),
                    move(2.77F, 32F, 31F, -44F),
                    move(4.15F, 61F, -93F, -92F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.0F, 0F, 0F, 0F),
                    turn(3.0F, 43F, 26F, 46F),
                    turn(4.15F, 190F, 93F, 159F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.0F, 1F, 1F, 1F),
                    size(4.15F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.16F, 0F, 0F, 0F),
                    move(2.93F, 36F, 24F, 44F),
                    move(4.31F, 50F, -93F, 92F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.16F, 0F, 0F, 0F),
                    turn(3.16F, 43F, 26F, 52F),
                    turn(4.31F, 190F, 93F, 180F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.16F, 1F, 1F, 1F),
                    size(4.31F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.32F, 0F, 0F, 0F),
                    move(3.09F, 40F, 17F, -44F),
                    move(4.47F, 39F, -93F, -92F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.32F, 0F, 0F, 0F),
                    turn(3.32F, 43F, 26F, 58F),
                    turn(4.47F, 190F, 93F, 201F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.32F, 1F, 1F, 1F),
                    size(4.47F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.48F, 0F, 0F, 0F),
                    move(3.25F, 44F, 10F, 44F),
                    move(4.63F, 28F, -93F, 92F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.48F, 0F, 0F, 0F),
                    turn(3.48F, 43F, 26F, 64F),
                    turn(4.63F, 190F, 93F, 222F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.48F, 1F, 1F, 1F),
                    size(4.63F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.64F, 0F, 0F, 0F),
                    move(3.41F, 48F, 3F, -44F),
                    move(4.79F, 17F, -93F, -92F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.64F, 0F, 0F, 0F),
                    turn(3.64F, 43F, 26F, 70F),
                    turn(4.79F, 190F, 93F, 243F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.64F, 1F, 1F, 1F),
                    size(4.79F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.8F, 0F, 0F, 0F),
                    move(3.57F, 52F, -4F, 44F),
                    move(4.95F, 6F, -93F, 92F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.8F, 0F, 0F, 0F),
                    turn(3.8F, 43F, 26F, 76F),
                    turn(4.95F, 190F, 93F, 264F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.8F, 1F, 1F, 1F),
                    size(4.95F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.96F, 0F, 0F, 0F),
                    move(3.73F, 56F, -11F, -44F),
                    move(5.11F, -5F, -93F, -92F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.96F, 0F, 0F, 0F),
                    turn(3.96F, 43F, 26F, 82F),
                    turn(5.11F, 190F, 93F, 285F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.96F, 1F, 1F, 1F),
                    size(5.11F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.1F, 1F, 1F, 1F),
                    size(3.48F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_fan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.57F, 1F, 1F, 1F),
                    size(3.8F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.66F, 0F, 0F, 0F),
                    move(2.43F, -28F, 38F, 44F),
                    move(3.81F, -72F, -93F, 92F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.66F, 0F, 0F, 0F),
                    turn(2.66F, 43F, -26F, -40F),
                    turn(3.81F, 190F, -93F, -138F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.66F, 1F, 1F, 1F),
                    size(3.81F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.82F, 0F, 0F, 0F),
                    move(2.59F, -32F, 31F, -44F),
                    move(3.97F, -61F, -93F, -92F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.82F, 0F, 0F, 0F),
                    turn(2.82F, 43F, -26F, -46F),
                    turn(3.97F, 190F, -93F, -159F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.82F, 1F, 1F, 1F),
                    size(3.97F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.98F, 0F, 0F, 0F),
                    move(2.75F, -36F, 24F, 44F),
                    move(4.13F, -50F, -93F, 92F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.98F, 0F, 0F, 0F),
                    turn(2.98F, 43F, -26F, -52F),
                    turn(4.13F, 190F, -93F, -180F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.98F, 1F, 1F, 1F),
                    size(4.13F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.14F, 0F, 0F, 0F),
                    move(2.91F, -40F, 17F, -44F),
                    move(4.29F, -39F, -93F, -92F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.14F, 0F, 0F, 0F),
                    turn(3.14F, 43F, -26F, -58F),
                    turn(4.29F, 190F, -93F, -201F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.14F, 1F, 1F, 1F),
                    size(4.29F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.3F, 0F, 0F, 0F),
                    move(3.07F, -44F, 10F, 44F),
                    move(4.45F, -28F, -93F, 92F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.3F, 0F, 0F, 0F),
                    turn(3.3F, 43F, -26F, -64F),
                    turn(4.45F, 190F, -93F, -222F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.3F, 1F, 1F, 1F),
                    size(4.45F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.46F, 0F, 0F, 0F),
                    move(3.23F, -48F, 3F, -44F),
                    move(4.61F, -17F, -93F, -92F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.46F, 0F, 0F, 0F),
                    turn(3.46F, 43F, -26F, -70F),
                    turn(4.61F, 190F, -93F, -243F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.46F, 1F, 1F, 1F),
                    size(4.61F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.62F, 0F, 0F, 0F),
                    move(3.39F, -52F, -4F, 44F),
                    move(4.77F, -6F, -93F, 92F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.62F, 0F, 0F, 0F),
                    turn(3.62F, 43F, -26F, -76F),
                    turn(4.77F, 190F, -93F, -264F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.62F, 1F, 1F, 1F),
                    size(4.77F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.78F, 0F, 0F, 0F),
                    move(3.55F, -56F, -11F, -44F),
                    move(4.93F, 5F, -93F, -92F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.78F, 0F, 0F, 0F),
                    turn(3.78F, 43F, -26F, -82F),
                    turn(4.93F, 190F, -93F, -285F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.78F, 1F, 1F, 1F),
                    size(4.93F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2F, 0F, 0F, 0F),
                    move(3.9F, 0F, 12F, 0F),
                    move(5.1F, 0F, 8F, -4F),
                    move(5.65F, 0F, 13F, -6F),
                    move(6.31F, 0F, -144F, -10F),
                    move(6.46F, 0F, -174F, -11F),
                    move(6.8F, 0F, -175F, -12F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2F, 0F, 0F, 0F),
                    turn(4F, 0F, 73F, 4F),
                    turn(5.58F, 0F, 155F, -5F),
                    turn(6.48F, 0F, 206F, 2F),
                    turn(6.8F, 0F, 211F, 0F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(6.48F, 1F, 1F, 1F),
                    size(6.8F, 0.001F, 0.001F, 0.001F)))
            .build();

    public static final AnimationDefinition GLIDE = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 80F, 0F, 0F),
                    turn(1.2F, 77F, 0F, 0F),
                    turn(2.65F, 82F, 0F, 0F),
                    turn(4F, 80F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.2F, 0F, 4F, -2F),
                    move(2.65F, 0F, -3F, 3F),
                    move(4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -72F, 0F, 0F),
                    turn(1.2F, -72F, 0F, 0F),
                    turn(2.65F, -70F, 0F, 0F),
                    turn(4F, -72F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 13F, 19F),
                    move(1.2F, 0F, 15F, 18F),
                    move(2.65F, 0F, 13F, 21F),
                    move(4F, 0F, 13F, 19F)))
            .addAnimation("left_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(1.2F, -77F, 0F, 0F),
                    turn(2.65F, -82F, 0F, 0F),
                    turn(4F, -80F, 0F, 0F)))
            .addAnimation("right_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -80F, 0F, 0F),
                    turn(1.2F, -77F, 0F, 0F),
                    turn(2.65F, -82F, 0F, 0F),
                    turn(4F, -80F, 0F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, -4F),
                    turn(2F, -29F, 0F, -5F),
                    turn(4F, -26F, 0F, -4F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(2F, 119F, 0F, 0F),
                    turn(4F, 118F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(2F, 0F, 20.58F, 0F),
                    move(4F, 0F, 20.16F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -26F, 0F, 4F),
                    turn(2F, -29F, 0F, 5F),
                    turn(4F, -26F, 0F, 4F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 118F, 0F, 0F),
                    turn(2F, 119F, 0F, 0F),
                    turn(4F, 118F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 20.16F, 0F),
                    move(2F, 0F, 20.58F, 0F),
                    move(4F, 0F, 20.16F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -53F, 0F, 0F),
                    turn(2F, -58F, 0F, 6F),
                    turn(4F, -53F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 75F, 77F, 1F),
                    turn(1.5F, 79F, 74F, -2F),
                    turn(3F, 72F, 73F, 3F),
                    turn(4F, 75F, 77F, 1F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -7F, -101F),
                    turn(1.5F, 0F, -8F, -104F),
                    turn(3F, 0F, -4F, -100F),
                    turn(4F, 0F, -7F, -101F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 75F, -77F, -1F),
                    turn(1.5F, 79F, -74F, 2F),
                    turn(3F, 72F, -73F, -3F),
                    turn(4F, 75F, -77F, -1F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 7F, 101F),
                    turn(1.5F, 0F, 8F, 104F),
                    turn(3F, 0F, 4F, 100F),
                    turn(4F, 0F, 7F, 101F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.0F, 4F, 3F, -3F),
                    turn(1.6F, 13F, 5F, -14F),
                    turn(2.3F, -6F, 0F, 6F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.13F, 4F, 3F, -3F),
                    turn(1.73F, 13F, 5F, -10F),
                    turn(2.43F, -6F, 0F, 5F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.26F, 4F, 3F, -3F),
                    turn(1.86F, 13F, 5F, -6F),
                    turn(2.56F, -6F, 0F, 4F),
                    turn(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LOW = AnimationDefinition.Builder.withLength(3.2F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 69F, 0F, 0F),
                    turn(1.17F, 66F, 0F, 0F),
                    turn(2.38F, 70F, 0F, 0F),
                    turn(3.2F, 69F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, -43F, 0F),
                    move(1.17F, 0F, -40F, 1F),
                    move(2.38F, 0F, -44F, 0F),
                    move(3.2F, 0F, -43F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -58F, 0F, 0F),
                    turn(1.17F, -60F, 0F, 0F),
                    turn(2.38F, -56F, 0F, 0F),
                    turn(3.2F, -58F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 9F, 12F),
                    move(1.17F, 0F, 10F, 14F),
                    move(2.38F, 0F, 9F, 12F),
                    move(3.2F, 0F, 9F, 12F)))
            .addAnimation("left_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -69F, 0F, 0F),
                    turn(1.17F, -66F, 0F, 0F),
                    turn(2.38F, -70F, 0F, 0F),
                    turn(3.2F, -69F, 0F, 0F)))
            .addAnimation("right_shoulder", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -69F, 0F, 0F),
                    turn(1.17F, -66F, 0F, 0F),
                    turn(2.38F, -70F, 0F, 0F),
                    turn(3.2F, -69F, 0F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 22F, 0F, -6F),
                    turn(1.17F, 23F, 0F, -6F),
                    turn(2.38F, 22F, 0F, -6F),
                    turn(3.2F, 22F, 0F, -6F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -91F, 0F, 0F),
                    turn(1.17F, -89F, 0F, 0F),
                    turn(2.38F, -92F, 0F, 0F),
                    turn(3.2F, -91F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 22F, 0F, 6F),
                    turn(1.17F, 23F, 0F, 6F),
                    turn(2.38F, 22F, 0F, 6F),
                    turn(3.2F, 22F, 0F, 6F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -91F, 0F, 0F),
                    turn(1.17F, -89F, 0F, 0F),
                    turn(2.38F, -92F, 0F, 0F),
                    turn(3.2F, -91F, 0F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -41F, 0F, 0F),
                    turn(1.4F, -36F, 0F, 0F),
                    turn(3.2F, -41F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, 68F, 33F),
                    turn(1.37F, 66F, 71F, 28F),
                    turn(2.48F, 72F, 66F, 34F),
                    turn(3.2F, 72F, 68F, 33F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -12F, -116F),
                    turn(1.37F, 0F, -9F, -111F),
                    turn(2.48F, 0F, -13F, -118F),
                    turn(3.2F, 0F, -12F, -116F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 72F, -68F, -33F),
                    turn(1.37F, 66F, -71F, -28F),
                    turn(2.48F, 72F, -66F, -34F),
                    turn(3.2F, 72F, -68F, -33F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 12F, 116F),
                    turn(1.37F, 0F, 9F, 111F),
                    turn(2.48F, 0F, 13F, 118F),
                    turn(3.2F, 0F, 12F, 116F)))
            .build();

    // Linear yaw keeps the same speed across the loop boundary.
    public static final AnimationDefinition TURN = AnimationDefinition.Builder.withLength(10F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(10F, KeyframeAnimations.degreeVec(0F, 360F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    // The pellet rests inside the bill. After release its path compensates for the rising head.
    public static final AnimationDefinition PELLET = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("pellet", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.12F, 0F, 0F, 0F),
                    move(1.23F, 0F, -8F, -6F),
                    move(1.3F, 0F, -12F, -13F),
                    move(1.36F, -0.3F, -9.8F, -16.1F),
                    move(1.45F, -1.4F, -23.6F, -30.2F),
                    move(1.55F, -1.8F, -51.8F, -45.8F),
                    move(1.65F, -1.6F, -75.6F, -58.7F),
                    move(1.7F, -1.3F, -90.2F, -63.4F),
                    move(1.72F, -1.2F, -96.6F, -65.1F),
                    move(1.74F, -1.2F, -96.6F, -65.1F),
                    move(2F, 0F, 0F, 0F),
                    move(2.2F, 0F, 0F, 0F)))
            .addAnimation("pellet", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1.12F, 1F, 1F, 1F),
                    size(1.3F, 1.7F, 1.5F, 1.7F),
                    size(1.64F, 1.7F, 1.5F, 1.7F),
                    size(1.7F, 0.001F, 0.001F, 0.001F),
                    size(2F, 0.001F, 0.001F, 0.001F),
                    size(2.2F, 1F, 1F, 1F)))
            .addAnimation("pellet", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.3F, 0F, 0F, 0F),
                    turn(1.68F, 190F, 17F, 62F),
                    turn(2F, 0F, 0F, 0F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.42F, 12F, 0F, 0F),
                    turn(0.83F, -9F, 0F, 0F),
                    turn(1.09F, -16F, 0F, 0F),
                    turn(1.31F, 29F, 0F, 0F),
                    turn(1.54F, 21F, 0F, 0F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.42F, 0F, -0.284F, -2.703F),
                    move(0.83F, 0F, -0.16F, 2.034F),
                    move(1.09F, 0F, -0.504F, 3.583F),
                    move(1.31F, 0F, -1.63F, -6.303F),
                    move(1.54F, 0F, -0.863F, -4.659F),
                    move(2.2F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.42F, -12F, 0F, 0F),
                    turn(0.83F, 9F, 0F, 0F),
                    turn(1.09F, 16F, 0F, 0F),
                    turn(1.31F, -29F, 0F, 0F),
                    turn(1.54F, -21F, 0F, 0F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.42F, -12F, 0F, 0F),
                    turn(0.83F, 9F, 0F, 0F),
                    turn(1.09F, 16F, 0F, 0F),
                    turn(1.31F, -29F, 0F, 0F),
                    turn(1.54F, -21F, 0F, 0F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.42F, 9F, 2F, -4F),
                    turn(0.85F, -18F, 0F, 0F),
                    turn(1.11F, -11F, 0F, 0F),
                    turn(1.31F, 22F, 0F, 0F),
                    turn(1.53F, 14F, -4F, 2F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.45F, 0F, -7F, 0F),
                    move(1F, 0F, 8F, -3F),
                    move(1.3F, 0F, -4F, -19F),
                    move(1.62F, 0F, -3F, -10F),
                    move(2.2F, 0F, 0F, 0F)))
            .addAnimation("hook", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.08F, 6F, 0F, 0F),
                    turn(1.29F, 62F, 0F, 0F),
                    turn(1.48F, 38F, 0F, 0F),
                    turn(1.62F, -6F, 0F, 0F),
                    turn(2.2F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.62F, 1.17F, 1.07F, 0.88F),
                    size(0.96F, 1.1F, 1.14F, 0.87F),
                    size(1.3F, 1F, 1F, 1.34F),
                    size(2.2F, 1F, 1F, 1F)))
            .build();

    public static final AnimationDefinition LISTEN = AnimationDefinition.Builder.withLength(5F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, 32F, 0F, 0F),
                    turn(1.59F, 38F, 0F, 0F),
                    turn(2.38F, 35F, 0F, 0F),
                    turn(3.37F, 41F, 0F, 0F),
                    turn(4F, 34F, 0F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.83F, 0F, -1.975F, -6.889F),
                    move(1.59F, 0F, -2.756F, -8.004F),
                    move(2.38F, 0F, -2.351F, -7.456F),
                    move(3.37F, 0F, -3.189F, -8.529F),
                    move(4F, 0F, -2.223F, -7.27F),
                    move(5F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, -32F, 0F, 0F),
                    turn(1.59F, -38F, 0F, 0F),
                    turn(2.38F, -35F, 0F, 0F),
                    turn(3.37F, -41F, 0F, 0F),
                    turn(4F, -34F, 0F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, -32F, 0F, 0F),
                    turn(1.59F, -38F, 0F, 0F),
                    turn(2.38F, -35F, 0F, 0F),
                    turn(3.37F, -41F, 0F, 0F),
                    turn(4F, -34F, 0F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1F, 0F, -4F, -21F),
                    move(1.8F, 3F, -8F, -26F),
                    move(2.3F, 0F, -5F, -23F),
                    move(3.5F, -4F, -7F, -28F),
                    move(4.2F, 0F, -4F, -17F),
                    move(5F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, -13F, 4F, 3F),
                    turn(1.19F, -29F, -21F, 42F),
                    turn(1.9F, -33F, -31F, 51F),
                    turn(2.32F, -22F, -5F, 8F),
                    turn(2.74F, -28F, 24F, -39F),
                    turn(3.55F, -36F, 33F, -54F),
                    turn(4F, -27F, 23F, -42F),
                    turn(4.41F, -12F, 2F, 6F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1F, 1F, 1.38F),
                    size(3.5F, 1F, 1F, 1.64F),
                    size(5F, 1F, 1F, 1F)))
            .build();
}
