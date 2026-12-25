package darktorch.abyss;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.jspecify.annotations.Nullable;

/**
 * Chesed's bolt arrow: eight arrows and a Chashmal shard make eight (abyss-chesed-spec.md, the shard). Where one lands,
 * lightning arcs to everything within {@link #ARC} blocks. It's spent doing it, so it never comes back.
 */
public class BoltArrowItem extends ArrowItem {
    /** How far the arc reaches. */
    public static final double ARC = 3;
    /** What the arc does to each it reaches (an assumption: Balance hasn't set it; a fifth of a cast bolt's 10). */
    public static final float DAMAGE = 4;
    private static final String TAG = "darktorch_bolt";

    public BoltArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        Arrow arrow = new Arrow(level, shooter, ammo.copyWithCount(1), weapon);
        arrow.addTag(TAG);
        return arrow;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        Arrow arrow = new Arrow(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        arrow.addTag(TAG);
        return arrow;
    }

    static void landed(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || !arrow.entityTags().contains(TAG) || !(arrow.level() instanceof ServerLevel level)) return;
        arc(level, event.getRayTraceResult().getLocation(), arrow.getOwner());
        arrow.removeTag(TAG);
        arrow.discard();
    }

    /** Lightning off a landed bolt arrow, at everything near but whoever shot it. How many it reached. */
    public static int arc(ServerLevel level, Vec3 at, net.minecraft.world.entity.@Nullable Entity by) {
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(ARC), e -> e != by && e.isAlive() && e.distanceToSqr(at) <= ARC * ARC)) {
            ChesedStorms.spark(level, e.position().add(0, e.getBbHeight() / 2, 0));
            ChesedStorms.jolt(level, e, DAMAGE);
            n++;
        }
        ChesedStorms.spark(level, at);
        level.playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.TRIDENT_THUNDER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.6f, 1.6f);
        return n;
    }
}
