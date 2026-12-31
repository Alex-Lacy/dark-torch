package darktorch.garden.goat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What using a goat does: a brush opens its card, sneaking opens the page, and otherwise it licks, or it's petted. Nothing that's held is ever used up, but for a name tag. */
final class Uses {
    private Uses() {}

    static void register(IEventBus bus) {
        bus.addListener(Uses::goat);
        // Last, so that whoever minds the knots has had their say.
        bus.addListener(EventPriority.LOWEST, Uses::post);
    }

    private static void goat(PlayerInteractEvent.EntityInteract e) {
        ItemStack held = e.getItemStack();
        // Its thread is the post's business.
        if (!(e.getTarget() instanceof Kid kid) || GoatThread.of(held) != null) return;
        // On both sides, so that nothing that's held is used up or put down.
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (held.is(Items.NAME_TAG) && names(p, kid, held)) return;
        if (p.isSecondaryUseActive()) Page.opens(p, kid.goat() == null || kid.goat().owner.equals(p.getUUID()));
        else if (held.is(Items.BRUSH) && Card.opens(p, kid)) return;
        else uses(p, kid, !held.isEmpty());
    }

    /** A name tag, from its owner. The name's kept in its record, for its body comes and goes. */
    static boolean names(ServerPlayer p, Kid kid, ItemStack tag) {
        GoatRecord g = kid.goat();
        String name = tag.get(DataComponents.CUSTOM_NAME) instanceof Component c ? c.getString().strip() : "";
        if (g == null || g.old || !g.owner.equals(p.getUUID()) || name.isEmpty()) return false;
        if (name.equals(g.name)) return true;
        g.name = name;
        GoatGames.named(kid);
        Fold.of(p.level().getServer()).setDirty();
        tag.consume(1, p);
        if (!kid.busy() && kid.heldBy() == null) {
            kid.face(p);
            kid.play(Kid.Act.GREET);
        }
        return true;
    }

    /** Goats that are chewing, and the ticks they have left of it. */
    private static final Map<Kid, Integer> CHEWING = new HashMap<>();
    private static final int CHEWS = 40;

    /** A plain use: it licks if it may, and if not it's petted, or tastes whatever that is. */
    static void uses(ServerPlayer p, Kid kid, boolean food) {
        if (Lick.body(Fold.of(p.level().getServer()), kid.of()) != kid || Lick.licks(p, kid) || Follow.accepted(p, kid) || kid.busy() || kid.heldBy() != null) return;
        kid.face(p);
        if (food) {
            kid.play(Kid.Act.MUNCH);
            CHEWING.put(kid, CHEWS);
            return;
        }
        kid.play(kid.getRandom().nextInt(3) == 0 ? Kid.Act.PROUD : Kid.Act.GREET);
        if (kid.goat().owner.equals(p.getUUID()) || OldGoat.body(p) == kid) Follow.petted(kid);
        else Follow.stroked(p, kid);
    }

    static void tick() {
        CHEWING.entrySet().removeIf(e -> {
            e.setValue(e.getValue() - 1);
            Kid kid = e.getKey();
            if (!kid.isRemoved() && kid.playing() == Kid.Act.MUNCH && e.getValue() > 0) return false;
            if (!kid.isRemoved() && kid.playing() == Kid.Act.MUNCH && kid.heldBy() == null) kid.play(Kid.Act.IDLE);
            return true;
        });
    }

    static void clear() {
        CHEWING.clear();
    }

    private static void post(PlayerInteractEvent.RightClickBlock e) {
        if (!e.getEntity().isSecondaryUseActive() || !(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof GoatPost)) return;
        // Nothing that's held is put down against it.
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() == InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p) Page.opens(p, !(p.level().getBlockEntity(e.getPos()) instanceof GoatPost.Knotted k) || k.owner == null || k.owner.equals(p.getUUID()));
    }
}
