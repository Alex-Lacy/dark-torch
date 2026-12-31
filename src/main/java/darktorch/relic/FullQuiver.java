package darktorch.relic;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Full Quiver (relics/build-entries/07-tiferet.md): your last one is never spent. Plain arrows, and firework rockets with
 * at most one star, shot from any weapon, cost nothing (ProjectileWeaponItemMixin). Special arrows, relics and richer rockets
 * are spent as usual, and so are rockets used to fly.
 */
public final class FullQuiver {
    private FullQuiver() {}

    /** A Hunter put down by a player gives it 1 time in 40, while none is held. */
    static final int HUNTER_IN = 40;

    static void drops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof darktorch.abyss.mob.Twin t) || t.role != darktorch.abyss.mob.Twin.Role.HUNTER || !(event.getSource().getEntity() instanceof Player)) return;
        if (!(t.level() instanceof net.minecraft.server.level.ServerLevel level) || level.getRandom().nextInt(HUNTER_IN) != 0 || !RelicRegister.of(level).claim(Relics.FULL_QUIVER.get())) return;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level, t.getX(), t.getY(), t.getZ(), RelicRegister.of(level).again(Relics.FULL_QUIVER.get())));
    }

    public static boolean free(LivingEntity holder, ItemStack ammo) {
        if (!(holder instanceof Player p) || !Relics.isWorn(p, Relics.FULL_QUIVER.get())) return false;
        if (ammo.is(Items.ARROW)) return true;
        if (!ammo.is(Items.FIREWORK_ROCKET)) return false;
        var fw = ammo.get(DataComponents.FIREWORKS);
        return fw == null || fw.explosions().size() <= 1;
    }
}
