package darktorch.abyss.mob;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** The fire an Ophan throws: an eye with a burning wheel round it. It flies and burns as a small fireball does. */
public class WheelFire extends SmallFireball {
    /** Whether it leaves whoever it hits standing where they were: the Greater Ophan's band is narrow. */
    private boolean gentle;

    public WheelFire(EntityType<? extends WheelFire> type, Level level) {
        super(type, level);
    }

    WheelFire(Level level, LivingEntity by, Vec3 way, boolean gentle) {
        this(ChokmahMobs.WHEEL_FIRE.get(), level);
        this.gentle = gentle;
        setOwner(by);
        setPos(by.position());
        setDeltaMovement(way.normalize().scale(accelerationPower));
        needsSync = true;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Entity e = hit.getEntity();
        Vec3 before = e.getDeltaMovement();
        super.onHitEntity(hit);
        if (!gentle) return;
        e.setDeltaMovement(before);
        e.syncVelocity = true;
    }
}
