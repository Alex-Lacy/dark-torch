package darktorch.court;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Bailiff's hook, the blood lock's spiked iron hand on a chain. It flies straight at 30 blocks a second for 20 blocks and stops at the
 * first block or creature in its way; what it finds it tells the Bailiff, who does the rest.
 */
public class BailiffHook extends ThrowableItemProjectile {
    public static final double SPEED = 1.5;
    /** Ticks to fly its 20 blocks. */
    static final int FLIGHT = (int) Math.ceil(Bailiff.RANGE / SPEED);

    public BailiffHook(EntityType<? extends BailiffHook> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        // Only for the game's own use: what flies is drawn from the Bailiff's own iron hand (BailiffClient).
        return Items.IRON_CHAIN;
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    static BailiffHook thrown(Level level, Bailiff by, Vec3 at) {
        BailiffHook h = new BailiffHook(Court.HOOK.get(), level);
        h.setOwner(by);
        Vec3 start = by.hand();
        h.setPos(start);
        h.setDeltaMovement(at.subtract(start).normalize().scale(SPEED));
        level.addFreshEntity(h);
        return h;
    }

    private Bailiff bailiff() {
        return getOwner() instanceof Bailiff b && b.isAlive() ? b : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isRemoved()) return;
        if (bailiff() == null) discard();
        else if (tickCount > FLIGHT) missed();
    }

    private void missed() {
        Bailiff b = bailiff();
        if (b != null) b.missed();
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (!level().isClientSide()) missed();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level().isClientSide() || isRemoved()) return;
        Bailiff b = bailiff();
        if (b != null && hit.getEntity() instanceof LivingEntity e) b.caught(e, getDeltaMovement());
        else if (b != null) b.missed();
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e != getOwner() && !(e instanceof Bailiff) && !(e instanceof Stake) && super.canHitEntity(e);
    }
}
