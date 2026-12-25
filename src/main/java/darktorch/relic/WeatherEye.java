package darktorch.relic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The Weather Eye's foresight, shared by both sides: where a projectile in flight will come down. Drawn by WeatherSight. */
public final class WeatherEye {
    private WeatherEye() {}

    public static final int STEPS = 200, RED = 0xFFE03A3A, WHITE = 0xFFFFFFFF, OWN = 0xFF8C8C8C;

    public record Mark(Vec3 at, int colour, boolean ground) {}

    /** Where it comes down, by the game's own rules for its kind. */
    public static @Nullable Mark land(Projectile e, Player me) {
        var level = e.level();
        Vec3 at = e.position(), v = e.getDeltaMovement();
        if (v.lengthSqr() < 1e-6) return null;
        double g = e.getGravity(), drag = e instanceof AbstractHurtingProjectile ? 1 : e instanceof FishingHook ? 0.92 : 0.99;
        boolean mine = e.getOwner() == me;
        AABB body = me.getBoundingBox().inflate(0.3);
        for (int i = 0; i < STEPS; i++) {
            Vec3 next = at.add(v);
            if (!mine && body.clip(at, next).isPresent()) return new Mark(body.clip(at, next).get(), RED, false);
            var hit = level.clip(new ClipContext(at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
            if (hit.getType() == HitResult.Type.BLOCK) return new Mark(hit.getLocation(), mine ? OWN : WHITE, true);
            at = next;
            v = v.scale(drag).subtract(0, g, 0);
            if (at.y < level.getMinY()) return null;
        }
        return new Mark(at, mine ? OWN : WHITE, false);
    }

}
