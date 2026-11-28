package io.github.alexlacy.darktorch;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * A fluid type that moves living things the way water (or lava) does. Minecraft only knows how to move
 * something through water and lava themselves; any other fluid gets no movement at all unless its type
 * supplies one, which is what froze players in place the moment they touched dark water, dark lava or
 * brightwater.
 */
public class DarkFluidType extends FluidType {
    private final boolean lava;

    public DarkFluidType(Properties properties, boolean lava) {
        super(properties);
        this.lava = lava;
    }

    @Override
    public boolean move(LivingEntity entity, Vec3 input, double gravity) {
        boolean falling = entity.getDeltaMovement().y <= 0;
        double y0 = entity.getY();
        Vec3 v;
        if (lava) {
            // As in lava: slow and heavy.
            entity.moveRelative(0.02f, input);
            entity.move(MoverType.SELF, entity.getDeltaMovement());
            v = entity.getDeltaMovement().scale(0.5);
            if (entity.getFluidTypeHeight(this) <= entity.getFluidJumpThreshold()) v = new Vec3(v.x, v.y * 0.8, v.z);
            v = entity.getFluidFallingAdjustedMovement(gravity, falling, v);
            if (!entity.isNoGravity()) v = v.add(0, -gravity / 4.0, 0);
        } else {
            // As in water: a little faster sprinting, a steady drift down.
            float slow = entity.isSprinting() ? 0.9f : 0.8f;
            entity.moveRelative(0.02f, input);
            entity.move(MoverType.SELF, entity.getDeltaMovement());
            v = entity.getDeltaMovement();
            if (entity.horizontalCollision && entity.onClimbable()) v = new Vec3(v.x, 0.2, v.z);
            v = entity.getFluidFallingAdjustedMovement(gravity, falling, v.multiply(slow, 0.8f, slow));
        }
        entity.setDeltaMovement(v);
        // Bump up out of the pool at its edge, as you do out of water.
        if (entity.horizontalCollision && entity.isFree(v.x, v.y + 0.6 - entity.getY() + y0, v.z)) entity.setDeltaMovement(v.x, 0.3, v.z);
        return true;
    }
}
