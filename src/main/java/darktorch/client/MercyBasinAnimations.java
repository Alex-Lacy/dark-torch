package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class MercyBasinAnimations {
    public static final AnimationDefinition DRY = AnimationDefinition.Builder.withLength(4F).looping()
        .addAnimation("water", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, -1.8F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("spill", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring1", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring2", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.42F, KeyframeAnimations.posVec(0F, -20.5F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.99F, KeyframeAnimations.posVec(0F, -20.5F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.42F, KeyframeAnimations.posVec(0F, -20.5F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.99F, KeyframeAnimations.posVec(0F, -20.5F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .build();

    public static final AnimationDefinition FILLS = AnimationDefinition.Builder.withLength(2F)
        .addAnimation("water", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, -1.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(0F, -1.8F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.8F, KeyframeAnimations.posVec(0F, -0.05F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("spill", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.65F, KeyframeAnimations.scaleVec(1F, 1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.86F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("fall", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 0F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.86F, KeyframeAnimations.scaleVec(1F, 0F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.42F, KeyframeAnimations.posVec(0F, -19.6F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.99F, KeyframeAnimations.posVec(0F, -19.6F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.42F, KeyframeAnimations.posVec(0F, -19.6F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.99F, KeyframeAnimations.posVec(0F, -19.6F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring1", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring2", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .build();

    public static final AnimationDefinition FULL = AnimationDefinition.Builder.withLength(4F).looping()
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.42F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.99F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.42F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.99F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.42F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.99F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.08F, KeyframeAnimations.posVec(0F, -1F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.29F, KeyframeAnimations.posVec(0F, -10F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.42F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.99F, KeyframeAnimations.posVec(0F, -18.8F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("drop", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.1F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.43F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring1", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 2.05F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("ring1", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.41F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.44F, KeyframeAnimations.scaleVec(0.15F, 1F, 0.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.58F, KeyframeAnimations.scaleVec(0.96F, 1F, 0.96F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.6F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.41F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.44F, KeyframeAnimations.scaleVec(0.15F, 1F, 0.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.58F, KeyframeAnimations.scaleVec(0.96F, 1F, 0.96F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.6F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("ring2", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 2.05F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("ring2", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.41F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.44F, KeyframeAnimations.scaleVec(0.15F, 1F, 0.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.58F, KeyframeAnimations.scaleVec(0.96F, 1F, 0.96F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.6F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.41F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.44F, KeyframeAnimations.scaleVec(0.15F, 1F, 0.15F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.scaleVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
        .addAnimation("fall", new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.4F, KeyframeAnimations.scaleVec(0.8F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(1.3F, KeyframeAnimations.scaleVec(1.25F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(2.6F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(3.8F, KeyframeAnimations.scaleVec(0.8F, 1F, 1F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(4F, KeyframeAnimations.scaleVec(1F, 1F, 1F), AnimationChannel.Interpolations.LINEAR)))
        .build();
}
