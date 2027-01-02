package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class VeiledHillAnimations {
    private VeiledHillAnimations() {}

    private static Keyframe rotation(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe position(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe scale(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition KNEEL = AnimationDefinition.Builder.withLength(10.0F).looping()
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1.18F, 1F, 1F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, -0.4F, 0F, 0F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -3F, 0F, 0F),
                    rotation(5F, -3F, 0F, 0.6F),
                    rotation(10F, -3F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 1.2F, 0F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -0.9F, 0F, 0F),
                    rotation(5F, -0.68F, 0.6F, 0.6F),
                    rotation(10F, -0.9F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -0.9F, 0F, 0F),
                    rotation(5F, -0.68F, 0.6F, 0.6F),
                    rotation(10F, -0.9F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0.6F),
                    rotation(10F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition TURN = AnimationDefinition.Builder.withLength(4.0F)
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1.18F, 1F, 1F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, -8F, 1F, 0F),
                    rotation(2.7F, -33F, 47F, 0F),
                    rotation(3.55F, -38F, 58F, 0F),
                    rotation(4F, -37F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -3F, 0F, 0F),
                    rotation(0.9F, -1F, 0F, 0F),
                    rotation(2.7F, 2F, 0F, -7F),
                    rotation(3.55F, -3F, 0F, 2F),
                    rotation(4F, -3F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 3F, 0F, 0F),
                    rotation(2.7F, 7.5F, -14F, 0F),
                    rotation(3.55F, 0F, 4F, 0F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 0.6F, 0F, 0F),
                    rotation(2.7F, 1.5F, 0F, 0F),
                    rotation(3.55F, 0F, 0F, 0F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 2F, 0F, -0.8F),
                    rotation(2.7F, 5F, 0F, -9F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -0.9F, 0F, 0F),
                    rotation(0.9F, 5.5F, 0F, -1.2F),
                    rotation(2.7F, 22.25F, -7F, -10F),
                    rotation(3.55F, 20F, 2F, 2F),
                    rotation(4F, 19.45F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 1.2F, 0F, -2F),
                    rotation(2.7F, 3F, 0F, -12F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 2F, 0F, 0F),
                    rotation(2.7F, 5F, 0F, -7F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 0.6F, 0F, 0F),
                    rotation(2.7F, 1.5F, 0F, 0F),
                    rotation(3.55F, 0F, 0F, 0F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 2F, 0F, 0.8F),
                    rotation(2.7F, 5F, 0F, -5F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -0.9F, 0F, 0F),
                    rotation(0.9F, 5.5F, 0F, 1.2F),
                    rotation(2.7F, 22.25F, -7F, -4F),
                    rotation(3.55F, 20F, 2F, 2F),
                    rotation(4F, 19.45F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 1.2F, 0F, 2F),
                    rotation(2.7F, 3F, 0F, -2F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(0.9F, 2F, 0F, 0F),
                    rotation(2.7F, 5F, 0F, -7F),
                    rotation(3.55F, 0F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition WATCH = AnimationDefinition.Builder.withLength(8.0F).looping()
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1.18F, 1F, 1F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, -1F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -37F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -3F, 0F, 0F),
                    rotation(4F, -1F, 0F, -1F),
                    rotation(8F, -3F, 0F, 0F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1.5F, -2F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 0.3F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1F, 0F, -1.4F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 19.45F, 0F, 0F),
                    rotation(4F, 20.45F, -1F, -1.6F),
                    rotation(8F, 19.45F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 0.6F, 0F, -2F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1F, 0F, -1F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, -0F),
                    rotation(4F, 1F, 0F, -0F),
                    rotation(8F, 0F, 0F, -0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 0.3F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1F, 0F, -0.6F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 19.45F, 0F, 0F),
                    rotation(4F, 20.45F, -1F, -0.4F),
                    rotation(8F, 19.45F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 0.6F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(4F, 1F, 0F, -1F),
                    rotation(8F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(7.0F)
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 0F, 0F),
                    position(1.2F, 0F, 1F, 0F),
                    position(2.8F, 0F, 12F, 0F),
                    position(4.2F, 0F, 18F, 0F),
                    position(5.9F, 0F, 39F, 0F),
                    position(6.6F, 0F, 42F, 0F),
                    position(7F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1.18F, 1F, 1F),
                    scale(1.2F, 1.168095F, 1.045455F, 0.989524F),
                    scale(2.8F, 1.037143F, 1.545455F, 0.874286F),
                    scale(4.2F, 0.965714F, 1.818182F, 0.811429F),
                    scale(5.9F, 0.715714F, 2.772727F, 0.591429F),
                    scale(6.6F, 0.68F, 2.909091F, 0.56F),
                    scale(7F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, 6F, 0F, 0F),
                    rotation(2.8F, 9F, 0F, 0F),
                    rotation(4.2F, 4F, 0F, 0F),
                    rotation(5.9F, -16F, 0F, 0F),
                    rotation(6.6F, -21F, 0F, 0F),
                    rotation(7F, -20F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -37F, 57F, 0F),
                    rotation(1.2F, -39F, 57F, 0F),
                    rotation(2.8F, -43F, 57F, 0F),
                    rotation(4.2F, -43F, 57F, 0F),
                    rotation(5.9F, -24F, 57F, 0F),
                    rotation(6.6F, -16F, 57F, 0F),
                    rotation(7F, -14F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -3F, 0F, 0F),
                    rotation(1.2F, -14F, 0F, 1F),
                    rotation(2.8F, -8F, 0F, -2F),
                    rotation(4.2F, -1F, 0F, 1F),
                    rotation(5.9F, 21F, 0F, 0F),
                    rotation(6.6F, 15F, 0F, 0F),
                    rotation(7F, 17F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.2F, 1F, 1.015476F, 1F),
                    scale(2.8F, 1F, 1.185714F, 1F),
                    scale(4.2F, 1F, 1.278571F, 1F),
                    scale(5.9F, 1F, 1.603571F, 1F),
                    scale(6.6F, 1F, 1.65F, 1F),
                    scale(7F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -7.5F, 2F, 0F),
                    rotation(2.8F, 6F, -4F, 0F),
                    rotation(4.2F, 9F, 2F, 0F),
                    rotation(5.9F, 12F, 0F, 0F),
                    rotation(6.6F, -4.5F, 0F, 0F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -18F, 0F, -1.88F),
                    rotation(2.8F, -27F, 0F, -7.62F),
                    rotation(4.2F, -14F, 0F, -11.44F),
                    rotation(5.9F, 28F, 0F, -7F),
                    rotation(6.6F, 38F, 0F, -4F),
                    rotation(7F, 37F, 0F, -4F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, 10F, 0F, 1.88F),
                    rotation(2.8F, 31F, 0F, 7.62F),
                    rotation(4.2F, 19F, 0F, 11.44F),
                    rotation(5.9F, 17F, 0F, 7F),
                    rotation(6.6F, 21F, 0F, 4F),
                    rotation(7F, 21F, 0F, 4F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, 0.5F, 0F, 0F),
                    rotation(2.8F, -11.8F, 0F, 0F),
                    rotation(4.2F, -7.2F, 0F, 0F),
                    rotation(5.9F, -26.6F, 0F, 0F),
                    rotation(6.6F, -38.9F, 0F, 0F),
                    rotation(7F, -38F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.2F, 1F, 1F, 1F),
                    scale(2.8F, 1F, 1.5F, 1F),
                    scale(4.2F, 1F, 1.8F, 1F),
                    scale(5.9F, 1F, 2.45F, 1F),
                    scale(6.6F, 1F, 2.45F, 1F),
                    scale(7F, 1F, 2.45F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -5F, 0F, 3F),
                    rotation(2.8F, 4F, 0F, -3.6F),
                    rotation(4.2F, 6F, 0F, -1.4F),
                    rotation(5.9F, 8F, 0F, -3.2F),
                    rotation(6.6F, -3F, 0F, 1.2F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 19.45F, 0F, 0F),
                    rotation(1.2F, 15.55F, 1F, 4F),
                    rotation(2.8F, 26.75F, -2F, -4.4F),
                    rotation(4.2F, 28.75F, 1F, -2.6F),
                    rotation(5.9F, 20.3F, 0F, -4.8F),
                    rotation(6.6F, 4.9F, 0F, 1.8F),
                    rotation(7F, 6.8F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -3F, 0F, 6F),
                    rotation(2.8F, 2.4F, 0F, -6F),
                    rotation(4.2F, 3.6F, 0F, -5F),
                    rotation(5.9F, 4.8F, 0F, -8F),
                    rotation(6.6F, -1.8F, 0F, 3F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -5F, 0F, 1F),
                    rotation(2.8F, 4F, 0F, -2F),
                    rotation(4.2F, 6F, 0F, 1F),
                    rotation(5.9F, 8F, 0F, 0F),
                    rotation(6.6F, -3F, 0F, 0F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, -0F),
                    rotation(1.2F, -18F, 0F, 1.88F),
                    rotation(2.8F, -27F, 0F, 7.62F),
                    rotation(4.2F, -14F, 0F, 11.44F),
                    rotation(5.9F, 28F, 0F, 7F),
                    rotation(6.6F, 38F, 0F, 4F),
                    rotation(7F, 37F, 0F, 4F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, -0F),
                    rotation(1.2F, 10F, 0F, -1.88F),
                    rotation(2.8F, 31F, 0F, -7.62F),
                    rotation(4.2F, 19F, 0F, -11.44F),
                    rotation(5.9F, 17F, 0F, -7F),
                    rotation(6.6F, 21F, 0F, -4F),
                    rotation(7F, 21F, 0F, -4F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, 0.5F, 0F, 0F),
                    rotation(2.8F, -11.8F, 0F, 0F),
                    rotation(4.2F, -7.2F, 0F, 0F),
                    rotation(5.9F, -26.6F, 0F, 0F),
                    rotation(6.6F, -38.9F, 0F, 0F),
                    rotation(7F, -38F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1F, 1F),
                    scale(1.2F, 1F, 1F, 1F),
                    scale(2.8F, 1F, 1.5F, 1F),
                    scale(4.2F, 1F, 1.8F, 1F),
                    scale(5.9F, 1F, 2.45F, 1F),
                    scale(6.6F, 1F, 2.45F, 1F),
                    scale(7F, 1F, 2.45F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -5F, 0F, -1F),
                    rotation(2.8F, 4F, 0F, -0.4F),
                    rotation(4.2F, 6F, 0F, 3.4F),
                    rotation(5.9F, 8F, 0F, 3.2F),
                    rotation(6.6F, -3F, 0F, -1.2F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 19.45F, 0F, 0F),
                    rotation(1.2F, 15.55F, 1F, -2F),
                    rotation(2.8F, 26.75F, -2F, 0.4F),
                    rotation(4.2F, 28.75F, 1F, 4.6F),
                    rotation(5.9F, 20.3F, 0F, 4.8F),
                    rotation(6.6F, 4.9F, 0F, -1.8F),
                    rotation(7F, 6.8F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -3F, 0F, -4F),
                    rotation(2.8F, 2.4F, 0F, 2F),
                    rotation(4.2F, 3.6F, 0F, 7F),
                    rotation(5.9F, 4.8F, 0F, 8F),
                    rotation(6.6F, -1.8F, 0F, -3F),
                    rotation(7F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.2F, -5F, 0F, 1F),
                    rotation(2.8F, 4F, 0F, -2F),
                    rotation(4.2F, 6F, 0F, 1F),
                    rotation(5.9F, 8F, 0F, 0F),
                    rotation(6.6F, -3F, 0F, 0F),
                    rotation(7F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition STAND = AnimationDefinition.Builder.withLength(8.0F).looping()
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -20F, 0F, 0F),
                    rotation(2F, -20F, 0F, 0F),
                    rotation(4F, -18F, 0F, 0F),
                    rotation(6F, -20F, 0F, 0F),
                    rotation(8F, -20F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -14F, 57F, 0F),
                    rotation(2F, -13F, 57F, 0F),
                    rotation(4F, -15F, 57F, 0F),
                    rotation(6F, -14F, 57F, 0F),
                    rotation(8F, -14F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 17F, 0F, 0F),
                    rotation(2F, 19F, 0F, 2F),
                    rotation(4F, 15F, 0F, 0F),
                    rotation(6F, 15F, 0F, -2F),
                    rotation(8F, 17F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 3F, 4F, 0F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -3F, -4F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, -4F),
                    rotation(2F, 37F, 0F, -4F),
                    rotation(4F, 32F, 0F, -4F),
                    rotation(6F, 37F, 0F, -4F),
                    rotation(8F, 37F, 0F, -4F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, 4F),
                    rotation(2F, 21F, 0F, 4F),
                    rotation(4F, 24F, 0F, 4F),
                    rotation(6F, 21F, 0F, 4F),
                    rotation(8F, 21F, 0F, 4F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(2F, -37.4F, 0F, 0F),
                    rotation(4F, -38F, 0F, 0F),
                    rotation(6F, -38.6F, 0F, 0F),
                    rotation(8F, -38F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 2F, 0F, 1.2F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -2F, 0F, -1.2F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(2F, 8.25F, 2F, 0.8F),
                    rotation(4F, 7.35F, 0F, 0F),
                    rotation(6F, 4.8F, -2F, -0.8F),
                    rotation(8F, 6.8F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 1.2F, 0F, 0F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -1.2F, 0F, 0F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 2F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -2F, 0F, -2F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, 4F),
                    rotation(2F, 37F, 0F, 4F),
                    rotation(4F, 32F, 0F, 4F),
                    rotation(6F, 37F, 0F, 4F),
                    rotation(8F, 37F, 0F, 4F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, -4F),
                    rotation(2F, 21F, 0F, -4F),
                    rotation(4F, 24F, 0F, -4F),
                    rotation(6F, 21F, 0F, -4F),
                    rotation(8F, 21F, 0F, -4F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(2F, -37.4F, 0F, 0F),
                    rotation(4F, -38F, 0F, 0F),
                    rotation(6F, -38.6F, 0F, 0F),
                    rotation(8F, -38F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 2F, 0F, 2.8F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -2F, 0F, -2.8F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(2F, 8.25F, 2F, 3.2F),
                    rotation(4F, 7.35F, 0F, 0F),
                    rotation(6F, 4.8F, -2F, -3.2F),
                    rotation(8F, 6.8F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 1.2F, 0F, 4F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -1.2F, 0F, -4F),
                    rotation(8F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2F, 2F, 0F, 2F),
                    rotation(4F, 0F, 0F, 0F),
                    rotation(6F, -2F, 0F, -2F),
                    rotation(8F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(6.0F).looping()
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 42F, 0F),
                    position(1.5F, 2F, 40F, 0F),
                    position(3F, 0F, 42F, 0F),
                    position(4.5F, -2F, 40F, 0F),
                    position(6F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.68F, 2.909091F, 0.56F),
                    scale(1.5F, 0.70381F, 2.818182F, 0.580952F),
                    scale(3F, 0.68F, 2.909091F, 0.56F),
                    scale(4.5F, 0.70381F, 2.818182F, 0.580952F),
                    scale(6F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -20F, 0F, 0F),
                    rotation(1.5F, -16F, 5F, 3F),
                    rotation(3F, -19F, 0F, 0F),
                    rotation(4.5F, -16F, -5F, -3F),
                    rotation(6F, -20F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -14F, 57F, 0F),
                    rotation(1.5F, -14F, 57F, -1.8F),
                    rotation(3F, -16F, 57F, 0F),
                    rotation(4.5F, -14F, 57F, 1.8F),
                    rotation(6F, -14F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 17F, 0F, 0F),
                    rotation(1.5F, 19F, 0F, -3F),
                    rotation(3F, 16F, 0F, 0F),
                    rotation(4.5F, 19F, 0F, 3F),
                    rotation(6F, 17F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.65F, 1F),
                    scale(1.5F, 1F, 1.619048F, 1F),
                    scale(3F, 1F, 1.65F, 1F),
                    scale(4.5F, 1F, 1.619048F, 1F),
                    scale(6F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 9F, -6F, 0F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 9F, 6F, 0F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, -4F),
                    rotation(1.5F, 45F, 0F, -4F),
                    rotation(3F, 36F, 0F, -4F),
                    rotation(4.5F, 21F, 0F, -4F),
                    rotation(6F, 37F, 0F, -4F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, 4F),
                    rotation(1.5F, 17F, 0F, 4F),
                    rotation(3F, 21F, 0F, 4F),
                    rotation(4.5F, 25F, 0F, 4F),
                    rotation(6F, 21F, 0F, 4F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(1.5F, -44.2F, 0F, 0F),
                    rotation(3F, -38F, 0F, 0F),
                    rotation(4.5F, -28.2F, 0F, 0F),
                    rotation(6F, -38F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 6F, 0F, -5.4F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 6F, 0F, 0.6F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(1.5F, 12.8F, -3F, -6.6F),
                    rotation(3F, 7.9F, 0F, 0F),
                    rotation(4.5F, 12.8F, 3F, -0.6F),
                    rotation(6F, 6.8F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 3.6F, 0F, -9F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 3.6F, 0F, -3F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 13F, 0F, -3F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, -1F, 0F, 3F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, 4F),
                    rotation(1.5F, 21F, 0F, 4F),
                    rotation(3F, 36F, 0F, 4F),
                    rotation(4.5F, 45F, 0F, 4F),
                    rotation(6F, 37F, 0F, 4F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, -4F),
                    rotation(1.5F, 25F, 0F, -4F),
                    rotation(3F, 21F, 0F, -4F),
                    rotation(4.5F, 17F, 0F, -4F),
                    rotation(6F, 21F, 0F, -4F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(1.5F, -28.2F, 0F, 0F),
                    rotation(3F, -38F, 0F, 0F),
                    rotation(4.5F, -44.2F, 0F, 0F),
                    rotation(6F, -38F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 6F, 0F, -0.6F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 6F, 0F, 5.4F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(1.5F, 12.8F, -3F, 0.6F),
                    rotation(3F, 7.9F, 0F, 0F),
                    rotation(4.5F, 12.8F, 3F, 6.6F),
                    rotation(6F, 6.8F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, 3.6F, 0F, 3F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 3.6F, 0F, 9F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1.5F, -1F, 0F, -3F),
                    rotation(3F, 0F, 0F, 0F),
                    rotation(4.5F, 13F, 0F, 3F),
                    rotation(6F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LOWER = AnimationDefinition.Builder.withLength(5.0F)
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -20F, 0F, 0F),
                    rotation(1F, -17F, 0F, 0F),
                    rotation(2.4F, 1F, 0F, 3F),
                    rotation(3.5F, 21F, 0F, 0F),
                    rotation(4.55F, 42F, 0F, 0F),
                    rotation(5F, 41F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -14F, 57F, 0F),
                    rotation(1F, -4F, 57F, 0F),
                    rotation(2.4F, 2F, 57F, -1.8F),
                    rotation(3.5F, 4F, 57F, 0F),
                    rotation(4.55F, -2F, 57F, 0F),
                    rotation(5F, -2F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 17F, 0F, 0F),
                    rotation(1F, 23F, 0F, 0F),
                    rotation(2.4F, 13F, 0F, 0F),
                    rotation(3.5F, -20F, 0F, 0F),
                    rotation(4.55F, -52F, 0F, 0F),
                    rotation(5F, -44F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 13.5F, 0F, 0F),
                    rotation(2.4F, 25.5F, 0F, 0F),
                    rotation(3.5F, 6F, 0F, 0F),
                    rotation(4.55F, -10.5F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, -4F),
                    rotation(1F, 21F, 0F, -12F),
                    rotation(2.4F, -50F, 0F, -18.4F),
                    rotation(3.5F, -78F, 0F, -10.48F),
                    rotation(4.55F, -72F, 0F, 3.68F),
                    rotation(5F, -71F, 0F, 3.54F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, 4F),
                    rotation(1F, -2F, 0F, 12F),
                    rotation(2.4F, 14F, 0F, 18.4F),
                    rotation(3.5F, 58F, 0F, 10.48F),
                    rotation(4.55F, 69F, 0F, -3.68F),
                    rotation(5F, 69F, 0F, -3.54F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(1F, 0.7F, 0F, 0F),
                    rotation(2.4F, 40.1F, 0F, 0F),
                    rotation(3.5F, 0.2F, 0F, 0F),
                    rotation(4.55F, -41.1F, 0F, 0F),
                    rotation(5F, -39F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F),
                    scale(1F, 1F, 2.45F, 1F),
                    scale(2.4F, 1F, 3.1F, 1F),
                    scale(3.5F, 1F, 2.9F, 1F),
                    scale(4.55F, 1F, 2.55F, 1F),
                    scale(5F, 1F, 2.55F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 9F, 0F, -3.6F),
                    rotation(2.4F, 17F, 0F, -6.8F),
                    rotation(3.5F, 4F, 0F, -1.6F),
                    rotation(4.55F, -7F, 0F, 2.8F),
                    rotation(5F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(1F, 10.3F, 0F, -5.4F),
                    rotation(2.4F, 15F, 0F, -10.2F),
                    rotation(3.5F, -22.5F, 0F, -2.4F),
                    rotation(4.55F, -71.15F, 0F, 4.2F),
                    rotation(5F, -62.2F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5.4F, 0F, -9F),
                    rotation(2.4F, 10.2F, 0F, -17F),
                    rotation(3.5F, -16.8F, 0F, -4F),
                    rotation(4.55F, -57F, 0F, 7F),
                    rotation(5F, -51.2F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 9F, 0F, 0F),
                    rotation(2.4F, 17F, 0F, 0F),
                    rotation(3.5F, 4F, 0F, 0F),
                    rotation(4.55F, -7F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 37F, 0F, 4F),
                    rotation(1F, 21F, 0F, 12F),
                    rotation(2.4F, -50F, 0F, 18.4F),
                    rotation(3.5F, -78F, 0F, 10.48F),
                    rotation(4.55F, -72F, 0F, -3.68F),
                    rotation(5F, -71F, 0F, -3.54F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 21F, 0F, -4F),
                    rotation(1F, -2F, 0F, -12F),
                    rotation(2.4F, 14F, 0F, -18.4F),
                    rotation(3.5F, 58F, 0F, -10.48F),
                    rotation(4.55F, 69F, 0F, 3.68F),
                    rotation(5F, 69F, 0F, 3.54F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -38F, 0F, 0F),
                    rotation(1F, 0.7F, 0F, 0F),
                    rotation(2.4F, 40.1F, 0F, 0F),
                    rotation(3.5F, 0.2F, 0F, 0F),
                    rotation(4.55F, -41.1F, 0F, 0F),
                    rotation(5F, -39F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.45F, 1F),
                    scale(1F, 1F, 2.45F, 1F),
                    scale(2.4F, 1F, 3.1F, 1F),
                    scale(3.5F, 1F, 2.9F, 1F),
                    scale(4.55F, 1F, 2.55F, 1F),
                    scale(5F, 1F, 2.55F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 9F, 0F, 3.6F),
                    rotation(2.4F, 17F, 0F, 6.8F),
                    rotation(3.5F, 4F, 0F, 1.6F),
                    rotation(4.55F, -7F, 0F, -2.8F),
                    rotation(5F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 6.8F, 0F, 0F),
                    rotation(1F, 10.3F, 0F, 5.4F),
                    rotation(2.4F, 15F, 0F, 10.2F),
                    rotation(3.5F, -22.5F, 0F, 2.4F),
                    rotation(4.55F, -71.15F, 0F, -4.2F),
                    rotation(5F, -62.2F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5.4F, 0F, 9F),
                    rotation(2.4F, 10.2F, 0F, 17F),
                    rotation(3.5F, -16.8F, 0F, 4F),
                    rotation(4.55F, -57F, 0F, -7F),
                    rotation(5F, -51.2F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 9F, 0F, 0F),
                    rotation(2.4F, 17F, 0F, 0F),
                    rotation(3.5F, 4F, 0F, 0F),
                    rotation(4.55F, -7F, 0F, 0F),
                    rotation(5F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition OVER = AnimationDefinition.Builder.withLength(6.0F).looping()
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 41F, 0F, 0F),
                    rotation(2.6F, 37F, 0F, 0F),
                    rotation(4.6F, 40F, 0F, 0F),
                    rotation(6F, 41F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -2F, 57F, 0F),
                    rotation(2.6F, -1F, 57F, 0F),
                    rotation(4.6F, -1F, 57F, 0F),
                    rotation(6F, -2F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -44F, 0F, 0F),
                    rotation(2.6F, -37F, 0F, 2F),
                    rotation(4.6F, -45F, 0F, -1F),
                    rotation(6F, -44F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2.6F, 4.5F, 4F, 0F),
                    rotation(4.6F, -3F, -2F, 0F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -71F, 0F, 3.54F),
                    rotation(2.6F, -67F, 0F, 0.98F),
                    rotation(4.6F, -70F, 0F, 3.4F),
                    rotation(6F, -71F, 0F, 3.54F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 69F, 0F, -3.54F),
                    rotation(2.6F, 65F, 0F, -0.98F),
                    rotation(4.6F, 69F, 0F, -3.4F),
                    rotation(6F, 69F, 0F, -3.54F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -39F, 0F, 0F),
                    rotation(2.6F, -34.1F, 0F, 0F),
                    rotation(4.6F, -39.6F, 0F, 0F),
                    rotation(6F, -39F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.55F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2.6F, 3F, 0F, 0.8F),
                    rotation(4.6F, -2F, 0F, -0.2F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -62.2F, 0F, 0F),
                    rotation(2.6F, -51.95F, 2F, 0.2F),
                    rotation(4.6F, -62.8F, -1F, 0.2F),
                    rotation(6F, -62.2F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -51.2F, 0F, 0F),
                    rotation(2.6F, -43F, 0F, -1F),
                    rotation(4.6F, -50.8F, 0F, 1F),
                    rotation(6F, -51.2F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2.6F, 3F, 0F, 2F),
                    rotation(4.6F, -2F, 0F, -1F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -71F, 0F, -3.54F),
                    rotation(2.6F, -67F, 0F, -0.98F),
                    rotation(4.6F, -70F, 0F, -3.4F),
                    rotation(6F, -71F, 0F, -3.54F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 69F, 0F, 3.54F),
                    rotation(2.6F, 65F, 0F, 0.98F),
                    rotation(4.6F, 69F, 0F, 3.4F),
                    rotation(6F, 69F, 0F, 3.54F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -39F, 0F, 0F),
                    rotation(2.6F, -34.1F, 0F, 0F),
                    rotation(4.6F, -39.6F, 0F, 0F),
                    rotation(6F, -39F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.55F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2.6F, 3F, 0F, 3.2F),
                    rotation(4.6F, -2F, 0F, -1.8F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -62.2F, 0F, 0F),
                    rotation(2.6F, -51.95F, 2F, 3.8F),
                    rotation(4.6F, -62.8F, -1F, -2.2F),
                    rotation(6F, -62.2F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -51.2F, 0F, 0F),
                    rotation(2.6F, -43F, 0F, 5F),
                    rotation(4.6F, -50.8F, 0F, -3F),
                    rotation(6F, -51.2F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(2.6F, 3F, 0F, 2F),
                    rotation(4.6F, -2F, 0F, -1F),
                    rotation(6F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition AWAY = AnimationDefinition.Builder.withLength(6.0F)
            .addAnimation("waist", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    position(0F, 0F, 42F, 0F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 0.68F, 2.909091F, 0.56F)))
            .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 41F, 0F, 0F),
                    rotation(1F, 41F, 0F, 0F),
                    rotation(2.5F, 20F, 0F, 0F),
                    rotation(4.3F, -13F, 0F, 0F),
                    rotation(5.5F, -21F, 0F, 0F),
                    rotation(6F, -20F, 0F, 0F)))
            .addAnimation("hood", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -2F, 57F, 0F),
                    rotation(1F, -9F, 57F, 0F),
                    rotation(2.5F, -13F, 57F, 0F),
                    rotation(4.3F, -25F, 57F, 0F),
                    rotation(5.5F, -16F, 57F, 0F),
                    rotation(6F, -14F, 57F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -44F, 0F, 0F),
                    rotation(1F, -39F, 0F, 0F),
                    rotation(2.5F, -11F, 0F, 0F),
                    rotation(4.3F, 1F, 0F, 0F),
                    rotation(5.5F, 22F, 0F, 0F),
                    rotation(6F, 17F, 0F, 0F)))
            .addAnimation("mantle", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 1.65F, 1F)))
            .addAnimation("tongue", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 7.5F, 0F, 0F),
                    rotation(2.5F, 18F, 0F, 0F),
                    rotation(4.3F, -13.5F, 0F, 0F),
                    rotation(5.5F, 6F, 0F, 0F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -71F, 0F, 3.54F),
                    rotation(1F, -71F, 0F, 3.54F),
                    rotation(2.5F, -68F, 0F, -13.88F),
                    rotation(4.3F, -6F, 0F, -15F),
                    rotation(5.5F, 38F, 0F, -4F),
                    rotation(6F, 37F, 0F, -4F)))
            .addAnimation("leftElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 69F, 0F, -3.54F),
                    rotation(1F, 53F, 0F, -3.54F),
                    rotation(2.5F, 34F, 0F, 13.88F),
                    rotation(4.3F, 22F, 0F, 15F),
                    rotation(5.5F, 21F, 0F, 4F),
                    rotation(6F, 21F, 0F, 4F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -39F, 0F, 0F),
                    rotation(1F, -21.5F, 0F, 0F),
                    rotation(2.5F, 17.6F, 0F, 0F),
                    rotation(4.3F, -5.7F, 0F, 0F),
                    rotation(5.5F, -36.8F, 0F, 0F),
                    rotation(6F, -38F, 0F, 0F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.55F, 1F),
                    scale(1F, 1F, 2.55F, 1F),
                    scale(2.5F, 1F, 2.9F, 1F),
                    scale(4.3F, 1F, 2.65F, 1F),
                    scale(5.5F, 1F, 2.45F, 1F),
                    scale(6F, 1F, 2.45F, 1F)))
            .addAnimation("leftShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5F, 0F, -2F),
                    rotation(2.5F, 12F, 0F, -4.8F),
                    rotation(4.3F, -9F, 0F, 3.6F),
                    rotation(5.5F, 4F, 0F, -1.6F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -62.2F, 0F, 0F),
                    rotation(1F, -53.35F, 0F, -3F),
                    rotation(2.5F, -3.2F, 0F, -7.2F),
                    rotation(4.3F, 3.85F, 0F, 5.4F),
                    rotation(5.5F, 11.9F, 0F, -2.4F),
                    rotation(6F, 6.8F, 0F, 0F)))
            .addAnimation("leftFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -51.2F, 0F, 0F),
                    rotation(1F, -48.2F, 0F, -5F),
                    rotation(2.5F, -10.4F, 0F, -12F),
                    rotation(4.3F, -5.4F, 0F, 9F),
                    rotation(5.5F, 2.4F, 0F, -4F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("leftWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5F, 0F, 0F),
                    rotation(2.5F, 12F, 0F, 0F),
                    rotation(4.3F, -9F, 0F, 0F),
                    rotation(5.5F, 4F, 0F, 0F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -71F, 0F, -3.54F),
                    rotation(1F, -71F, 0F, -3.54F),
                    rotation(2.5F, -68F, 0F, 13.88F),
                    rotation(4.3F, -6F, 0F, 15F),
                    rotation(5.5F, 38F, 0F, 4F),
                    rotation(6F, 37F, 0F, 4F)))
            .addAnimation("rightElbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 69F, 0F, 3.54F),
                    rotation(1F, 53F, 0F, 3.54F),
                    rotation(2.5F, 34F, 0F, -13.88F),
                    rotation(4.3F, 22F, 0F, -15F),
                    rotation(5.5F, 21F, 0F, -4F),
                    rotation(6F, 21F, 0F, -4F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -39F, 0F, 0F),
                    rotation(1F, -21.5F, 0F, 0F),
                    rotation(2.5F, 17.6F, 0F, 0F),
                    rotation(4.3F, -5.7F, 0F, 0F),
                    rotation(5.5F, -36.8F, 0F, 0F),
                    rotation(6F, -38F, 0F, 0F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    scale(0F, 1F, 2.55F, 1F),
                    scale(1F, 1F, 2.55F, 1F),
                    scale(2.5F, 1F, 2.9F, 1F),
                    scale(4.3F, 1F, 2.65F, 1F),
                    scale(5.5F, 1F, 2.45F, 1F),
                    scale(6F, 1F, 2.45F, 1F)))
            .addAnimation("rightShroud", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5F, 0F, 2F),
                    rotation(2.5F, 12F, 0F, 4.8F),
                    rotation(4.3F, -9F, 0F, -3.6F),
                    rotation(5.5F, 4F, 0F, 1.6F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightVeil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -62.2F, 0F, 0F),
                    rotation(1F, -53.35F, 0F, 3F),
                    rotation(2.5F, -3.2F, 0F, 7.2F),
                    rotation(4.3F, 3.85F, 0F, -5.4F),
                    rotation(5.5F, 11.9F, 0F, 2.4F),
                    rotation(6F, 6.8F, 0F, 0F)))
            .addAnimation("rightFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, -51.2F, 0F, 0F),
                    rotation(1F, -48.2F, 0F, 5F),
                    rotation(2.5F, -10.4F, 0F, 12F),
                    rotation(4.3F, -5.4F, 0F, -9F),
                    rotation(5.5F, 2.4F, 0F, 4F),
                    rotation(6F, 0F, 0F, 0F)))
            .addAnimation("rightWing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotation(0F, 0F, 0F, 0F),
                    rotation(1F, 5F, 0F, 0F),
                    rotation(2.5F, 12F, 0F, 0F),
                    rotation(4.3F, -9F, 0F, 0F),
                    rotation(5.5F, 4F, 0F, 0F),
                    rotation(6F, 0F, 0F, 0F)))
            .build();
}
