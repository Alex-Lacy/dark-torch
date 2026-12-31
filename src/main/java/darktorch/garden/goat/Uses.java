package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What using a goat does: a brush opens its card, sneaking opens the page, and otherwise it licks, or it's petted. */
final class Uses {
    private Uses() {}

    static final Identifier THREAD = DarkTorchMod.id("garden_goat_thread"), POST = DarkTorchMod.id("garden_goat_post");

    static void register(IEventBus bus) {
        bus.addListener(Uses::goat);
        // Last, so that whoever minds the knots has had their say.
        bus.addListener(EventPriority.LOWEST, Uses::post);
    }

    private static boolean thread(ItemStack held) {
        return !held.isEmpty() && BuiltInRegistries.ITEM.getKey(held.getItem()).equals(THREAD);
    }

    private static void goat(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Kid kid) || thread(e.getEntity().getMainHandItem()) || thread(e.getEntity().getOffhandItem())) return;
        ItemStack held = e.getItemStack();
        boolean brush = held.is(Items.BRUSH), sneaks = e.getEntity().isSecondaryUseActive();
        if (!(e.getEntity() instanceof ServerPlayer p)) {
            // The server answers. Here it's only whether the arm swings, and that the brush doesn't start brushing.
            if (sneaks || brush || held.isEmpty()) done(e);
            return;
        }
        if (sneaks) {
            if (e.getHand() == InteractionHand.MAIN_HAND) Page.opens(p);
            done(e);
        } else if (brush) {
            if (Card.opens(p, kid)) done(e);
        } else if (e.getHand() == InteractionHand.MAIN_HAND) {
            if (uses(p, kid)) done(e);
        }
    }

    private static void done(PlayerInteractEvent.EntityInteract e) {
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** True if it licks, and false if it was only petted. */
    static boolean uses(ServerPlayer p, Kid kid) {
        if (Lick.licks(p, kid)) return true;
        if (!kid.busy() && kid.heldBy() == null) {
            kid.face(p);
            kid.play(kid.getRandom().nextInt(3) == 0 ? Kid.Act.PROUD : Kid.Act.GREET);
        }
        return false;
    }

    private static void post(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !p.isSecondaryUseActive() || thread(e.getItemStack())) return;
        if (BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(e.getPos()).getBlock()).equals(POST)) Page.opens(p);
    }
}

