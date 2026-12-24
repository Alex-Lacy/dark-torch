package darktorch.abyss.mob;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A Spear Bearer's spear, thrown. It stands in whatever it hits for a little, and is gone. */
public class Javelin extends AbstractArrow {
    private int stands;

    public Javelin(EntityType<? extends Javelin> type, Level level) {
        super(type, level);
    }

    Javelin(Level level, Twin by) {
        super(TiferetMobs.JAVELIN.get(), by, level, new ItemStack(Items.ARROW), null);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isInGround() && ++stands > 60) discard();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}
