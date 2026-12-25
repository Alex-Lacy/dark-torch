package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class GreaterOphanAnimations {
    private GreaterOphanAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe move(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe lid(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe arc(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static Keyframe drop(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition ASLEEP = AnimationDefinition.Builder.withLength(10F).looping()
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(2.5F, -90F, 6F, 0F),
                    turn(5F, -90F, 0F, 0F), turn(7.5F, -90F, -6F, 0F),
                    turn(10F, -90F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(2.5F, -90F, -10F, 0F),
                    turn(5F, -90F, 0F, 0F), turn(7.5F, -90F, 10F, 0F),
                    turn(10F, -90F, 0F, 0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(2.5F, -90F, 14F, 0F),
                    turn(5F, -90F, 0F, 0F), turn(7.5F, -90F, -14F, 0F),
                    turn(10F, -90F, 0F, 0F)))
            .build();

    public static final AnimationDefinition WAKE = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(0.13F, -94F, 0F, 0F),
                    turn(0.75F, -7F, 18.3F, -11F), turn(1.5F, -24F, 15F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(0.36F, -94F, 0F, 0F),
                    turn(0.675F, -18F, -34F, 5F), turn(0.99F, 55F, -58.56F, 4F),
                    turn(1.5F, 38F, -48F, 15F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -90F, 0F, 0F), turn(0.59F, -94F, 0F, 0F),
                    turn(1.23F, -26F, 70.76F, -26F), turn(1.5F, -43F, 58F, -15F)))
            .build();

    public static final AnimationDefinition TURNING = AnimationDefinition.Builder.withLength(9F).looping()
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -24F, 15F, 0F), turn(0.75F, -3.215F, 30.5F, 30F),
                    turn(1.5F, -3.215F, 41.847F, 60F), turn(2.25F, -24F, 46F, 90F),
                    turn(3F, -44.785F, 41.847F, 120F), turn(3.75F, -44.785F, 30.5F, 150F),
                    turn(4.5F, -24F, 15F, 180F), turn(5.25F, -3.215F, -0.5F, 210F),
                    turn(6F, -3.215F, -11.847F, 240F), turn(6.75F, -24F, -16F, 270F),
                    turn(7.5F, -44.785F, -11.847F, 300F), turn(8.25F, -44.785F, -0.5F, 330F),
                    turn(9F, -24F, 15F, 360F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 38F, -48F, 15F), turn(0.75F, 8F, -28.081F, -15F),
                    turn(1.5F, -22F, -28.081F, -45F), turn(2.25F, -52F, -48F, -75F),
                    turn(3F, -82F, -67.919F, -105F), turn(3.75F, -112F, -67.919F, -135F),
                    turn(4.5F, -142F, -48F, -165F), turn(5.25F, -172F, -28.081F, -195F),
                    turn(6F, -202F, -28.081F, -225F), turn(6.75F, -232F, -48F, -255F),
                    turn(7.5F, -262F, -67.919F, -285F), turn(8.25F, -292F, -67.919F, -315F),
                    turn(9F, -322F, -48F, -345F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -43F, 58F, -15F), turn(0.75F, -25F, 118F, 15F),
                    turn(1.5F, -11.823F, 178F, 45F), turn(2.25F, -7F, 238F, 75F),
                    turn(3F, -11.823F, 298F, 105F), turn(3.75F, -25F, 358F, 135F),
                    turn(4.5F, -43F, 418F, 165F), turn(5.25F, -61F, 478F, 195F),
                    turn(6F, -74.177F, 538F, 225F), turn(6.75F, -79F, 598F, 255F),
                    turn(7.5F, -74.177F, 658F, 285F), turn(8.25F, -61F, 718F, 315F),
                    turn(9F, -43F, 778F, 345F)))
            .build();

    public static final AnimationDefinition FACE_ON = AnimationDefinition.Builder.withLength(1.5F).looping()
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.44F, 0F, 0F, 8F),
                    turn(0.99F, 0F, 0F, -2.8F), turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.44F, 0F, 0F, -14F),
                    turn(0.99F, 0F, 0F, 4.9F), turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.44F, 0F, 0F, 22F),
                    turn(0.99F, 0F, 0F, -7.7F), turn(1.5F, 0F, 0F, 0F)))
            .addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F), size(0.32F, 0.885F, 0.885F, 0.885F),
                    size(0.47F, 0.905F, 0.905F, 0.905F), size(0.93F, 0.87F, 0.87F, 0.87F),
                    size(1.5F, 1F, 1F, 1F)))
            .build();

    public static final AnimationDefinition TUMBLING = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -24F, 15F, 0F), turn(0.2F, -69F, 34.799F, 45F),
                    turn(0.4F, -114F, 43F, 90F), turn(0.6F, -159F, 34.799F, 135F),
                    turn(0.8F, -204F, 15F, 180F), turn(1F, -249F, -4.799F, 225F),
                    turn(1.2F, -294F, -13F, 270F), turn(1.4F, -339F, -4.799F, 315F),
                    turn(1.6F, -384F, 15F, 360F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 38F, -48F, 15F), turn(0.2F, 83F, -138F, 15F),
                    turn(0.4F, 128F, -228F, 15F), turn(0.6F, 173F, -318F, 15F),
                    turn(0.8F, 218F, -408F, 15F), turn(1F, 263F, -498F, 15F),
                    turn(1.2F, 308F, -588F, 15F), turn(1.4F, 353F, -678F, 15F),
                    turn(1.6F, 398F, -768F, 15F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -43F, 58F, -15F), turn(0.2F, -133F, 58F, -105F),
                    turn(0.4F, -223F, 58F, -195F), turn(0.6F, -313F, 58F, -285F),
                    turn(0.8F, -403F, 58F, -375F), turn(1F, -493F, 58F, -465F),
                    turn(1.2F, -583F, 58F, -555F), turn(1.4F, -673F, 58F, -645F),
                    turn(1.6F, -763F, 58F, -735F)))
            .build();

    public static final AnimationDefinition LOOSE = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.1F, 0F, 0F, 0F),
                    turn(0.19F, -17F, 0F, 21F), turn(0.41F, -32.4F, 18.75F, 0F),
                    turn(0.6F, -24F, 15F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.1F, 0F, 0F, 0F),
                    turn(0.19F, -1F, 0F, -21F), turn(0.41F, 51.3F, -60F, 15F),
                    turn(0.6F, 38F, -48F, 15F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F), turn(0.1F, 0F, 0F, 0F),
                    turn(0.19F, 15F, 0F, 21F), turn(0.41F, -58.05F, 72.5F, -15F),
                    turn(0.6F, -43F, 58F, -15F)))
            .addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.1F, 0F, 0F, -1F),
                    move(0.18F, 0F, 1.2F, 6F), move(0.39F, 0F, -0.6F, -0.8F),
                    move(0.6F, 0F, 0F, 0F)))
            .addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F), size(0.1F, 0.88F, 0.88F, 0.88F),
                    size(0.2F, 1.02F, 1.02F, 1.02F), size(0.6F, 1F, 1F, 1F)))
            .build();

    public static final AnimationDefinition DRAW = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -24F, 15F, 0F), turn(0.27F, -3.6F, 2.25F, 42F),
                    turn(0.55F, -31.2F, 19.5F, -15F), turn(0.81F, 0F, 0F, 28F),
                    turn(1F, -24F, 15F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 38F, -48F, 15F), turn(0.27F, 5.7F, -7.2F, 57F),
                    turn(0.55F, 49.4F, -62.4F, 0F), turn(0.81F, 0F, 0F, 43F),
                    turn(1F, 38F, -48F, 15F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -43F, 58F, -15F), turn(0.27F, -6.45F, 8.7F, 27F),
                    turn(0.55F, -55.9F, 75.4F, -30F), turn(0.81F, 0F, 0F, 13F),
                    turn(1F, -43F, 58F, -15F)))
            .addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F), size(0.27F, 0.64F, 0.64F, 0.64F),
                    size(0.55F, 1F, 1F, 1F), size(0.81F, 0.7F, 0.7F, 0.7F),
                    size(1F, 1F, 1F, 1F)))
            .addAnimation("ophan", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.27F, 0F, 0F, 3F),
                    move(0.55F, 0F, 0F, 0F), move(0.81F, 0F, 0F, 3F),
                    move(1F, 0F, 0F, 0F)))
            .build();

    // Brake together. Let the weight settle only after the locked beat.
    public static final AnimationDefinition SINK = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, -24F, 15F, 0F), arc(0.11F, -30F, 15F, 5F),
                    arc(0.44F, -30F, 15F, 5F), arc(0.93F, -43F, 5F, 5F),
                    arc(1.5F, -48F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, 38F, -48F, 15F), arc(0.11F, 32F, -48F, 20F),
                    arc(0.44F, 32F, -48F, 20F), arc(1.01F, 5F, 35F, 5F),
                    arc(1.5F, 0F, 30F, 0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, -43F, 58F, -15F), arc(0.11F, -49F, 58F, -10F),
                    arc(0.44F, -49F, 58F, -10F), arc(1.09F, 20F, 5F, 50F),
                    arc(1.5F, 15F, 0F, 45F)))
            .addAnimation("upper0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.51F, 1F, 1F, 1F),
                    lid(0.69F, 1F, 0.09F, 1F), lid(0.8F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("lower0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.51F, 1F, 1F, 1F),
                    lid(0.69F, 1F, 0.09F, 1F), lid(0.8F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("upper3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.63F, 1F, 1F, 1F),
                    lid(0.81F, 1F, 0.09F, 1F), lid(0.92F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("lower3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.63F, 1F, 1F, 1F),
                    lid(0.81F, 1F, 0.09F, 1F), lid(0.92F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("upper6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.75F, 1F, 1F, 1F),
                    lid(0.93F, 1F, 0.09F, 1F), lid(1.04F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("lower6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.75F, 1F, 1F, 1F),
                    lid(0.93F, 1F, 0.09F, 1F), lid(1.04F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("upper9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.87F, 1F, 1F, 1F),
                    lid(1.05F, 1F, 0.09F, 1F), lid(1.16F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .addAnimation("lower9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 1F, 1F), lid(0.87F, 1F, 1F, 1F),
                    lid(1.05F, 1F, 0.09F, 1F), lid(1.16F, 1F, 0.24F, 1F),
                    lid(1.5F, 1F, 0.16F, 1F)))
            .build();

    public static final AnimationDefinition UNWATCHED = AnimationDefinition.Builder.withLength(3F).looping()
            .addAnimation("upper0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.64F, 1F, 0.16F, 1F),
                    lid(0.76F, 1F, 0.7F, 1F), lid(0.85F, 1F, 0.12F, 1F),
                    lid(0.96F, 1F, 0.34F, 1F), lid(1.09F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("lower0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.64F, 1F, 0.16F, 1F),
                    lid(0.76F, 1F, 0.7F, 1F), lid(0.85F, 1F, 0.12F, 1F),
                    lid(0.96F, 1F, 0.34F, 1F), lid(1.09F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("pupil0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.32F, 0F, 0F, 0F),
                    drop(0.41F, 1.6F, 0F, 0F), drop(1.38F, 1.6F, 0F, 0F),
                    drop(1.48F, -1F, 0F, 0F), drop(2.39F, -1F, 0F, 0F),
                    drop(2.52F, 0F, 0F, 0F), drop(3F, 0F, 0F, 0F)))
            .addAnimation("upper3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.695F, 1F, 0.16F, 1F),
                    lid(0.815F, 1F, 0.7F, 1F), lid(0.905F, 1F, 0.12F, 1F),
                    lid(1.015F, 1F, 0.34F, 1F), lid(1.145F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("lower3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.695F, 1F, 0.16F, 1F),
                    lid(0.815F, 1F, 0.7F, 1F), lid(0.905F, 1F, 0.12F, 1F),
                    lid(1.015F, 1F, 0.34F, 1F), lid(1.145F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("pupil3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.32F, 0F, 0F, 0F),
                    drop(0.41F, 0F, -0.72F, 0F), drop(1.38F, 0F, -0.72F, 0F),
                    drop(1.48F, 0F, 0.45F, 0F), drop(2.39F, 0F, 0.45F, 0F),
                    drop(2.52F, 0F, 0F, 0F), drop(3F, 0F, 0F, 0F)))
            .addAnimation("upper6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.75F, 1F, 0.16F, 1F),
                    lid(0.87F, 1F, 0.7F, 1F), lid(0.96F, 1F, 0.12F, 1F),
                    lid(1.07F, 1F, 0.34F, 1F), lid(1.2F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("lower6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.75F, 1F, 0.16F, 1F),
                    lid(0.87F, 1F, 0.7F, 1F), lid(0.96F, 1F, 0.12F, 1F),
                    lid(1.07F, 1F, 0.34F, 1F), lid(1.2F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("pupil6", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.32F, 0F, 0F, 0F),
                    drop(0.41F, -1.6F, 0F, 0F), drop(1.38F, -1.6F, 0F, 0F),
                    drop(1.48F, 1F, 0F, 0F), drop(2.39F, 1F, 0F, 0F),
                    drop(2.52F, 0F, 0F, 0F), drop(3F, 0F, 0F, 0F)))
            .addAnimation("upper9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.805F, 1F, 0.16F, 1F),
                    lid(0.925F, 1F, 0.7F, 1F), lid(1.015F, 1F, 0.12F, 1F),
                    lid(1.125F, 1F, 0.34F, 1F), lid(1.255F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("lower9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.805F, 1F, 0.16F, 1F),
                    lid(0.925F, 1F, 0.7F, 1F), lid(1.015F, 1F, 0.12F, 1F),
                    lid(1.125F, 1F, 0.34F, 1F), lid(1.255F, 1F, 0.16F, 1F),
                    lid(3F, 1F, 0.16F, 1F)))
            .addAnimation("pupil9", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.32F, 0F, 0F, 0F),
                    drop(0.41F, 0F, 0.72F, 0F), drop(1.38F, 0F, 0.72F, 0F),
                    drop(1.48F, 0F, -0.45F, 0F), drop(2.39F, 0F, -0.45F, 0F),
                    drop(2.52F, 0F, 0F, 0F), drop(3F, 0F, 0F, 0F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -48F, 0F, 0F), turn(3F, -48F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 30F, 0F), turn(3F, 0F, 30F, 0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 15F, 0F, 45F), turn(3F, 15F, 0F, 45F)))
            .build();

    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("upper0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.08F, 1F, 0.13F, 1F),
                    lid(0.155F, 1F, 1F, 1F), lid(0.24F, 1F, 0.94F, 1F),
                    lid(0.29F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("lower0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.08F, 1F, 0.13F, 1F),
                    lid(0.155F, 1F, 1F, 1F), lid(0.24F, 1F, 0.94F, 1F),
                    lid(0.29F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("upper3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.185F, 1F, 0.13F, 1F),
                    lid(0.26F, 1F, 1F, 1F), lid(0.345F, 1F, 0.94F, 1F),
                    lid(0.395F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("lower3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.185F, 1F, 0.13F, 1F),
                    lid(0.26F, 1F, 1F, 1F), lid(0.345F, 1F, 0.94F, 1F),
                    lid(0.395F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("upper6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.29F, 1F, 0.13F, 1F),
                    lid(0.365F, 1F, 1F, 1F), lid(0.45F, 1F, 0.94F, 1F),
                    lid(0.5F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("lower6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.29F, 1F, 0.13F, 1F),
                    lid(0.365F, 1F, 1F, 1F), lid(0.45F, 1F, 0.94F, 1F),
                    lid(0.5F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("upper9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.395F, 1F, 0.13F, 1F),
                    lid(0.47F, 1F, 1F, 1F), lid(0.555F, 1F, 0.94F, 1F),
                    lid(0.605F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("lower9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.395F, 1F, 0.13F, 1F),
                    lid(0.47F, 1F, 1F, 1F), lid(0.555F, 1F, 0.94F, 1F),
                    lid(0.605F, 1F, 1F, 1F), lid(1.5F, 1F, 1F, 1F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -48F, 0F, 0F), turn(0.59F, -48F, 0F, 0F),
                    turn(0.68F, -59F, 0F, -16F), turn(1.2F, -2F, 24F, 24F),
                    turn(1.5F, -24F, 15F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 30F, 0F), turn(0.68F, 0F, 30F, 0F),
                    turn(0.77F, -11F, 30F, -16F), turn(1.2F, 60F, -39F, 39F),
                    turn(1.5F, 38F, -48F, 15F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 15F, 0F, 45F), turn(0.77F, 15F, 0F, 45F),
                    turn(0.86F, 4F, 0F, 29F), turn(1.2F, -21F, 67F, 9F),
                    turn(1.5F, -43F, 58F, -15F)))
            .build();

    // Descending cone of precession. Each height follows the lowest corner of the tilted rim.
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, -48F, 0F, 0F), arc(0.14F, -54F, 0F, 0F),
                    arc(0.28F, -60F, 0F, 0F), arc(0.33F, -63.798F, 0F, 9.225F),
                    arc(0.38F, -70.84F, 0F, 16.999F), arc(0.43F, -80.646F, 0F, 21.569F),
                    arc(0.48F, -91.617F, 0F, 21.405F), arc(0.53F, -101.142F, 0F, 15.986F),
                    arc(0.58F, -106.316F, 0F, 6.519F), arc(0.63F, -105.231F, 0F, -3.898F),
                    arc(0.68F, -98.336F, 0F, -11.176F), arc(0.73F, -88.935F, 0F, -12.19F),
                    arc(0.78F, -81.935F, 0F, -6.888F), arc(0.83F, -81.008F, 0F, 1.071F),
                    arc(0.88F, -85.853F, 0F, 6.356F), arc(0.93F, -92.1F, 0F, 5.846F),
                    arc(0.98F, -94.771F, 0F, 1.241F), arc(1.03F, -92.703F, 0F, -2.599F),
                    arc(1.08F, -89.3F, 0F, -2.59F), arc(1.13F, -88.288F, 0F, -0.328F),
                    arc(1.18F, -89.469F, 0F, 0.786F), arc(1.23F, -90.195F, 0F, 0.273F),
                    arc(1.28F, -90F, 0F, -0F)))
            .addAnimation("outer", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.14F, 0F, -0.52F, 0F),
                    drop(0.28F, 0F, -4.171F, 0F), drop(0.33F, 0F, -3.623F, 0F),
                    drop(0.38F, 0F, -5.491F, 0F), drop(0.43F, 0F, -6.14F, 0F),
                    drop(0.48F, 0F, -6.497F, 0F), drop(0.53F, 0F, -7.926F, 0F),
                    drop(0.58F, 0F, -8.155F, 0F), drop(0.63F, 0F, -8.74F, 0F),
                    drop(0.68F, 0F, -9.755F, 0F), drop(0.73F, 0F, -10.053F, 0F),
                    drop(0.78F, 0F, -10.875F, 0F), drop(0.83F, 0F, -11.217F, 0F),
                    drop(0.88F, 0F, -11.928F, 0F), drop(0.93F, 0F, -12.297F, 0F),
                    drop(0.98F, 0F, -12.768F, 0F), drop(1.03F, 0F, -13.302F, 0F),
                    drop(1.08F, 0F, -13.638F, 0F), drop(1.13F, 0F, -14.001F, 0F),
                    drop(1.18F, 0F, -14.318F, 0F), drop(1.23F, 0F, -14.539F, 0F),
                    drop(1.28F, 0F, -14.66F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, 0F, 30F, 0F), arc(0.74F, 0F, 30F, 0F),
                    arc(0.88F, -34F, 15F, 0F), arc(1.02F, -68F, 0F, -0F),
                    arc(1.07F, -70.785F, 0F, -6.765F), arc(1.12F, -75.949F, 0F, -12.466F),
                    arc(1.17F, -83.141F, 0F, -15.817F), arc(1.22F, -91.186F, 0F, -15.697F),
                    arc(1.27F, -98.171F, 0F, -11.723F), arc(1.32F, -101.965F, 0F, -4.781F),
                    arc(1.37F, -101.169F, 0F, 2.858F), arc(1.42F, -96.113F, 0F, 8.196F),
                    arc(1.47F, -89.219F, 0F, 8.94F), arc(1.52F, -84.085F, 0F, 5.052F),
                    arc(1.57F, -83.406F, 0F, -0.786F), arc(1.62F, -86.959F, 0F, -4.661F),
                    arc(1.67F, -91.54F, 0F, -4.287F), arc(1.72F, -93.499F, 0F, -0.91F),
                    arc(1.77F, -91.982F, 0F, 1.906F), arc(1.82F, -89.487F, 0F, 1.9F),
                    arc(1.87F, -88.745F, 0F, 0.24F), arc(1.92F, -89.611F, 0F, -0.577F),
                    arc(1.97F, -90.143F, 0F, -0.2F), arc(2.02F, -90F, 0F, 0F)))
            .addAnimation("middle", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(0.74F, 0F, 0F, 0F),
                    drop(0.88F, 0F, -1.25F, 0F), drop(1.02F, 0F, -10.109F, 0F),
                    drop(1.07F, 0F, -9.218F, 0F), drop(1.12F, 0F, -10.218F, 0F),
                    drop(1.17F, 0F, -11.068F, 0F), drop(1.22F, 0F, -11.049F, 0F),
                    drop(1.27F, 0F, -11.696F, 0F), drop(1.32F, 0F, -12.017F, 0F),
                    drop(1.37F, 0F, -12.335F, 0F), drop(1.42F, 0F, -12.653F, 0F),
                    drop(1.47F, 0F, -12.947F, 0F), drop(1.52F, 0F, -13.263F, 0F),
                    drop(1.57F, 0F, -13.526F, 0F), drop(1.62F, 0F, -13.777F, 0F),
                    drop(1.67F, 0F, -14.052F, 0F), drop(1.72F, 0F, -14.258F, 0F),
                    drop(1.77F, 0F, -14.477F, 0F), drop(1.82F, 0F, -14.677F, 0F),
                    drop(1.87F, 0F, -14.84F, 0F), drop(1.92F, 0F, -14.986F, 0F),
                    drop(1.97F, 0F, -15.098F, 0F), drop(2.02F, 0F, -15.16F, 0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    arc(0F, 15F, 0F, 45F), arc(1.48F, 15F, 0F, 45F),
                    arc(1.62F, -18.5F, 0F, 22.5F), arc(1.76F, -52F, 0F, 0F),
                    arc(1.81F, -56.811F, 0F, 11.685F), arc(1.86F, -65.73F, 0F, 21.533F),
                    arc(1.91F, -78.152F, 0F, 27.321F), arc(1.96F, -92.048F, 0F, 27.113F),
                    arc(2.01F, -104.113F, 0F, 20.249F), arc(2.06F, -110.666F, 0F, 8.258F),
                    arc(2.11F, -109.292F, 0F, -4.937F), arc(2.16F, -100.559F, 0F, -14.156F),
                    arc(2.21F, -88.65F, 0F, -15.441F), arc(2.26F, -79.784F, 0F, -8.725F),
                    arc(2.31F, -78.61F, 0F, 1.357F), arc(2.36F, -84.747F, 0F, 8.051F),
                    arc(2.41F, -92.66F, 0F, 7.405F), arc(2.46F, -96.043F, 0F, 1.572F),
                    arc(2.51F, -93.424F, 0F, -3.292F), arc(2.56F, -89.113F, 0F, -3.281F),
                    arc(2.61F, -87.832F, 0F, -0.415F), arc(2.66F, -89.328F, 0F, 0.996F),
                    arc(2.71F, -90.247F, 0F, 0.345F), arc(2.76F, -90F, 0F, -0F)))
            .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    drop(0F, 0F, 0F, 0F), drop(1.48F, 0F, 0F, 0F),
                    drop(1.62F, 0F, -2.3F, 0F), drop(1.76F, 0F, -11.314F, 0F),
                    drop(1.81F, 0F, -10.339F, 0F), drop(1.86F, 0F, -11.337F, 0F),
                    drop(1.91F, 0F, -11.98F, 0F), drop(1.96F, 0F, -11.985F, 0F),
                    drop(2.01F, 0F, -12.518F, 0F), drop(2.06F, 0F, -12.8F, 0F),
                    drop(2.11F, 0F, -13.05F, 0F), drop(2.16F, 0F, -13.343F, 0F),
                    drop(2.21F, 0F, -13.625F, 0F), drop(2.26F, 0F, -13.891F, 0F),
                    drop(2.31F, 0F, -14.123F, 0F), drop(2.36F, 0F, -14.353F, 0F),
                    drop(2.41F, 0F, -14.585F, 0F), drop(2.46F, 0F, -14.8F, 0F),
                    drop(2.51F, 0F, -15.024F, 0F), drop(2.56F, 0F, -15.188F, 0F),
                    drop(2.61F, 0F, -15.354F, 0F), drop(2.66F, 0F, -15.493F, 0F),
                    drop(2.71F, 0F, -15.601F, 0F), drop(2.76F, 0F, -15.66F, 0F)))
            .addAnimation("upper0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("lower0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("upper3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("lower3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("upper6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("lower6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("upper9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .addAnimation("lower9", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    lid(0F, 1F, 0.16F, 1F), lid(0.2F, 1F, 0.16F, 1F),
                    lid(0.3F, 1F, 1F, 1F), lid(3F, 1F, 1F, 1F)))
            .build();

}
