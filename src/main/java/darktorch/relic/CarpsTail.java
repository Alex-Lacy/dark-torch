package darktorch.relic;

import darktorch.DarkTorchMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.material.FluidState;

/**
 * The Carp's Tail (relics/build-entries/05-chesed.md): leggings of diamond strength that can be enchanted. In any liquid but lava
 * your legs are a tail: you swim as wings fly, see clearly, and climb falling water. For 4 seconds after leaving it you flop: you
 * can hop, but not walk or jump. Built as the engineer said: more swimming speed, an upward push in falling water, no new movement.
 * Provisional, for AL's review.
 */
public final class CarpsTail {
    private CarpsTail() {}

    public static final int FLOPS = 20 * 4;
    public static final double CLIMB = 0.32;
    private static final Identifier TAIL = DarkTorchMod.id("carps_tail");
    private static final String LEFT = "darktorch_carp_left";

    public static boolean wears(ServerPlayer p) {
        return p.getItemBySlot(EquipmentSlot.LEGS).is(Relics.CARPS_TAIL.get());
    }

    /** In a liquid but lava. */
    static boolean inLiquid(ServerPlayer p) {
        return p.isInWater() || p.isInLiquid() && !p.isInLava();
    }

    /** Every tick. */
    static void tick(ServerPlayer p) {
        if (!wears(p)) {
            if (p.getPersistentData().contains(LEFT)) {
                p.getPersistentData().remove(LEFT);
                set(p, false, false);
            }
            return;
        }
        long now = p.level().getGameTime();
        boolean in = inLiquid(p);
        if (in) p.getPersistentData().putLong(LEFT, now);
        boolean flops = !in && now - p.getPersistentData().getLongOr(LEFT, Long.MIN_VALUE / 2) < FLOPS;
        set(p, in, flops);
        if (in) {
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 25, 0, false, false, false));
            if (p.isUnderWater()) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false, false));
            // Up falling water: a waterfall, a bucket's pour, a rain column.
            FluidState f = p.level().getFluidState(p.blockPosition());
            if (f.is(FluidTags.WATER) && !f.isSource() && f.getValue(net.minecraft.world.level.material.FlowingFluid.FALLING) && p.getLastClientInput().jump()) {
                var v = p.getDeltaMovement();
                p.setDeltaMovement(v.x, Math.max(v.y, CLIMB), v.z);
                p.needsSync = true;
            }
        }
    }

    public static boolean flopping(ServerPlayer p) {
        return wears(p) && !inLiquid(p) && p.level().getGameTime() - p.getPersistentData().getLongOr(LEFT, Long.MIN_VALUE / 2) < FLOPS;
    }

    private static void set(ServerPlayer p, boolean in, boolean flops) {
        Rings.set(p, Attributes.WATER_MOVEMENT_EFFICIENCY, TAIL, in ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.MOVEMENT_SPEED, TAIL, flops ? -0.7 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.JUMP_STRENGTH, TAIL, flops ? -0.6 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** For tests. */
    public static void leftWater(ServerPlayer p, long at) {
        p.getPersistentData().putLong(LEFT, at);
    }
}
