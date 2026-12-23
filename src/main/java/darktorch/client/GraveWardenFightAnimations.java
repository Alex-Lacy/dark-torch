package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * PLACEHOLDERS: the three movements the fight needs that haven't been designed yet (the horse's collapse, the thrown
 * scythe, the raised hand). The Visual pass replaces them; the approved movements are in {@link GraveWardenAnimations}.
 * All are played on top of the waiting pose, and all but the collapse end where they began.
 */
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

    /** The horse's fire goes out, its legs give, and it falls in a heap of bones. Only the horse: the rider is blended to its feet. */
    public static final AnimationDefinition COLLAPSE = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("horse", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F), move(0.3F, 0F, 1F, 0F), move(0.7F, 0F, -14F, 0F), move(0.8F, 0F, -12.5F, 0F), move(1F, 0F, -19F, 0F),
                    move(1.6F, 0F, -20F, 0F), move(2F, 0F, -34F, 0F)))
            .addAnimation("horse", spin(turn(0F, 0F, 0F, 0F), turn(0.3F, -6F, 0F, 0F), turn(0.7F, 9F, 0F, 5F), turn(1F, 2F, 0F, 9F), turn(2F, 2F, 0F, 9F)))
            .addAnimation("heart", new AnimationChannel(AnimationChannel.Targets.SCALE, stretch(0F, 1F, 1F, 1F), stretch(0.3F, 1.1F, 1.4F, 1.1F), stretch(0.8F, 0.02F, 0.02F, 0.02F)))
            .addAnimation("mane", new AnimationChannel(AnimationChannel.Targets.SCALE, stretch(0F, 1F, 1F, 1F), stretch(0.3F, 1F, 1F, 1.3F), stretch(0.9F, 0.02F, 0.02F, 0.02F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.SCALE, stretch(0F, 1F, 1F, 1F), stretch(0.8F, 0.02F, 0.02F, 0.02F)))
            .addAnimation("neck", spin(turn(0F, 0F, 0F, 0F), turn(0.3F, -14F, 0F, 0F), turn(0.8F, 40F, 0F, 12F), turn(1.1F, 62F, 0F, 30F), turn(2F, 64F, 0F, 32F)))
            .addAnimation("skull", spin(turn(0F, 0F, 0F, 0F), turn(0.3F, -18F, 0F, 0F), turn(1.1F, -20F, 20F, 40F), turn(2F, -20F, 24F, 46F)))
            .addAnimation("rightFore", spin(turn(0F, 0F, 0F, 0F), turn(0.3F, 0F, 0F, 0F), turn(1F, -30F, 0F, 78F), turn(2F, -30F, 0F, 82F)))
            .addAnimation("leftFore", spin(turn(0F, 0F, 0F, 0F), turn(0.35F, 0F, 0F, 0F), turn(1F, -50F, 0F, -74F), turn(2F, -50F, 0F, -80F)))
            .addAnimation("rightHind", spin(turn(0F, 0F, 0F, 0F), turn(0.4F, 0F, 0F, 0F), turn(1F, 40F, 0F, 80F), turn(2F, 40F, 0F, 84F)))
            .addAnimation("leftHind", spin(turn(0F, 0F, 0F, 0F), turn(0.4F, 0F, 0F, 0F), turn(1F, 24F, 0F, -76F), turn(2F, 24F, 0F, -82F)))
            .addAnimation("rightForeShin", spin(turn(0F, 0F, 0F, 0F), turn(1F, 60F, 0F, 0F)))
            .addAnimation("leftForeShin", spin(turn(0F, 0F, 0F, 0F), turn(1F, 35F, 0F, 0F)))
            .addAnimation("rightHindShin", spin(turn(0F, 0F, 0F, 0F), turn(1F, 30F, 0F, 0F)))
            .addAnimation("leftHindShin", spin(turn(0F, 0F, 0F, 0F), turn(1F, 55F, 0F, 0F)))
            .addAnimation("rightRib0", spin(turn(0.6F, 0F, 0F, 0F), turn(1.1F, 0F, 0F, 50F)))
            .addAnimation("rightRib1", spin(turn(0.65F, 0F, 0F, 0F), turn(1.15F, 0F, 0F, 62F)))
            .addAnimation("rightRib2", spin(turn(0.7F, 0F, 0F, 0F), turn(1.2F, 0F, 0F, 46F)))
            .addAnimation("rightRib3", spin(turn(0.6F, 0F, 0F, 0F), turn(1.1F, 0F, 0F, 66F)))
            .addAnimation("leftRib0", spin(turn(0.65F, 0F, 0F, 0F), turn(1.15F, 0F, 0F, -60F)))
            .addAnimation("leftRib1", spin(turn(0.6F, 0F, 0F, 0F), turn(1.1F, 0F, 0F, -48F)))
            .addAnimation("leftRib2", spin(turn(0.7F, 0F, 0F, 0F), turn(1.2F, 0F, 0F, -66F)))
            .addAnimation("leftRib3", spin(turn(0.65F, 0F, 0F, 0F), turn(1.1F, 0F, 0F, -52F)))
            .build();

    /** On foot: a coil away, then the whole body thrown round. The scythe leaves the hand at 0.8 seconds. */
    public static final AnimationDefinition THROW = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("waist", spin(rotate(0F, 0F, 0F, 0F), rotate(0.4F, 0F, -48F, 0F), rotate(0.65F, 0F, -58F, 0F), rotate(0.8F, 0F, 20F, 0F),
                    rotate(0.95F, 0F, 58F, 0F), rotate(1.15F, 0F, 52F, 0F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("body", spin(rotate(0F, 0F, 0F, 0F), rotate(0.6F, -20F, 0F, 0F), rotate(0.85F, 16F, 0F, 0F), rotate(1.1F, 12F, 0F, 0F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("leftSleeve", spin(rotate(0F, 0F, 0F, 0F), rotate(0.6F, 0F, 0F, -34F), rotate(0.85F, 0F, 0F, -20F), rotate(1.1F, 0F, 0F, -8F), rotate(1.5F, 0F, 0F, 0F)))
            .addAnimation("train", spin(rotate(0F, 0F, 0F, 0F), rotate(0.65F, -4F, 0F, -8F), rotate(0.95F, 12F, 0F, 12F), rotate(1.5F, 0F, 0F, 0F)))
            .build();

    /** On the horse: the free arm swings out and up beside the hood, and is held while the bell tolls. */
    public static final AnimationDefinition SUMMON = summon(18F, 119F, 30F, 65F, 44F);
    /** The same on foot, from the lower hand. */
    public static final AnimationDefinition SUMMON_FOOT = summon(90F, 98F, -13F, 7F, 44F);

    private static AnimationDefinition summon(float sleeveX, float sleeveZ, float elbowX, float elbowY, float elbowZ) {
        return AnimationDefinition.Builder.withLength(2.5F)
                .addAnimation("rightSleeve", spin(rotate(0F, 0F, 0F, 0F), rotate(0.2F, 6F, 0F, -8F), rotate(0.7F, sleeveX, 0F, sleeveZ),
                        rotate(1.2F, sleeveX, 0F, sleeveZ + 5F), rotate(1.9F, sleeveX, 0F, sleeveZ), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.POSITION, move(0.2F, 0F, 0F, 0F), move(0.7F, -2F, 5F, 0F), move(1.9F, -2F, 5F, 0F), move(2.4F, 0F, 0F, 0F)))
                .addAnimation("elbow", spin(rotate(0F, 0F, 0F, 0F), rotate(0.7F, elbowX, elbowY, elbowZ), rotate(1.9F, elbowX, elbowY, elbowZ), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("body", spin(rotate(0F, 0F, 0F, 0F), rotate(0.7F, -8F, 0F, 0F), rotate(1.9F, -9F, 0F, 0F), rotate(2.5F, 0F, 0F, 0F)))
                .addAnimation("head", spin(rotate(0F, 0F, 0F, 0F), rotate(0.7F, -8F, 0F, 0F), rotate(1.9F, -8F, 0F, 0F), rotate(2.5F, 0F, 0F, 0F)))
                .build();
    }
}
