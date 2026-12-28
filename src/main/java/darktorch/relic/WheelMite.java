package darktorch.relic;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** The Wheel-mite (relics/round-2026-12-28-c.md section 8): a husk ring. You mine 3% faster. */
public final class WheelMite {
    private WheelMite() {}

    private static final Identifier ID = darktorch.DarkTorchMod.id("wheel_mite");
    public static final double MINES = 0.03;

    /** Every 10 ticks, with the rest of what worn relics give. */
    public static void mines(ServerPlayer p) {
        Rings.set(p, Attributes.BLOCK_BREAK_SPEED, ID, Relics.isWorn(p, Relics.WHEEL_MITE.get()) ? MINES : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
