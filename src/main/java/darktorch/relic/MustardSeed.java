package darktorch.relic;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Mustard Seed (relics/build-entries/16-first-builds-2026-12-27.md; a first build, for AL's review): while worn you're half your
 * size, your reach with you, and knocked back half again as far. A second does nothing more. Taken off where you don't fit, you're
 * put in the nearest space that does.
 */
public final class MustardSeed {
    private MustardSeed() {}

    static final Identifier ID = DarkTorchMod.id("mustard_seed");
    public static final double SIZE = 0.5, KNOCKED = 1.5;

    /** Every tick for every player. */
    static void tick(ServerPlayer p) {
        boolean small = Relics.isWorn(p, Relics.MUSTARD_SEED.get());
        var scale = p.getAttribute(Attributes.SCALE);
        boolean was = scale != null && scale.getModifier(ID) != null;
        if (small == was) return;
        double by = small ? SIZE - 1 : 0;
        Rings.set(p, Attributes.SCALE, ID, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.BLOCK_INTERACTION_RANGE, ID, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.ENTITY_INTERACTION_RANGE, ID, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        // The game's scale leaves the step as it was: half the size steps half as high.
        Rings.set(p, Attributes.STEP_HEIGHT, ID, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (!small) fit(p);
        else p.refreshDimensions();
    }

    static void knocked(net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent event) {
        if (Relics.isWorn(event.getEntity(), Relics.MUSTARD_SEED.get())) event.setStrength((float) (event.getStrength() * KNOCKED));
    }

    /** Something that has grown where it doesn't fit goes to the nearest space that does, never into a block. Returns whether it fits now. */
    public static boolean fit(LivingEntity e) {
        e.refreshDimensions();
        if (e.level().noCollision(e, e.getBoundingBox())) return true;
        BlockPos at = e.blockPosition();
        Vec3 best = null;
        double near = Double.MAX_VALUE;
        for (BlockPos c : BlockPos.betweenClosed(at.offset(-3, -2, -3), at.offset(3, 3, 3))) {
            Vec3 to = Vec3.atBottomCenterOf(c);
            AABB box = e.getDimensions(e.getPose()).makeBoundingBox(to);
            if (!e.level().noCollision(e, box)) continue;
            double d = to.distanceToSqr(e.position());
            if (d < near) {
                near = d;
                best = to;
            }
        }
        if (best == null) return false;
        e.teleportTo(best.x, best.y, best.z);
        return true;
    }
}
