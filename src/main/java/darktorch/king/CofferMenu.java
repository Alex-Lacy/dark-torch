package darktorch.king;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;

/**
 * The Coffer's screen: 27 places for an offering, its worth, and the Offer button (button 0). What is put in and not
 * offered comes back when the screen is closed.
 */
public final class CofferMenu extends ChestMenu {
    /** The Coffer, on the server; null on the client. */
    private final BlockPos coffer;

    CofferMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    CofferMenu(int id, Inventory inventory, BlockPos coffer) {
        super(King.COFFER_MENU.get(), id, inventory, new SimpleContainer(27), 3);
        this.coffer = coffer;
    }

    /** What the offering is worth now, on either side. */
    public int worth() {
        return Worth.of(getContainer());
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != 0) return false;
        if (player instanceof ServerPlayer p && coffer != null) Tithes.offer(p, coffer, getContainer());
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        if (coffer == null) return true;
        return player.level().getBlockState(coffer).is(King.COFFER.get()) && player.distanceToSqr(coffer.getX() + 0.5, coffer.getY() + 0.5, coffer.getZ() + 0.5) <= 64;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        clearContainer(player, getContainer());
    }
}
