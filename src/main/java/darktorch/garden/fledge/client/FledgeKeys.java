package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.Act;
import darktorch.garden.fledge.Course;
import darktorch.garden.fledge.Fist;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgeBird;
import darktorch.garden.fledge.FledgeNet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** What use does with an empty hand where birds are (spec 9): it holds up a fist, and crouching it lets a riding flier go. One press asks once, however long it's held. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FledgeKeys {
    private FledgeKeys() {}

    /** A press this long after the bird has gone by is still for the bird, and opens no door behind it (ticks). */
    private static final int AFTER = 8;
    /** It hasn't been let up since it was pressed; and that press was for a bird. */
    private static boolean held, ours;

    @SubscribeEvent
    static void pressed(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        boolean fresh = !held;
        if (fresh) {
            if (event.getHand() != InteractionHand.MAIN_HAND) return;
            held = true;
            // With something in that hand it can't land there, and says so. The press still does whatever it does.
            if (p != null && !p.isSpectator() && p.isSecondaryUseActive() && !p.getMainHandItem().isEmpty() && (mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS)
                    && p.getData(Fledge.SLING).flier() != null) ClientPacketDistributor.sendToServer(FledgeNet.LetGo.NOW);
            ours = p != null && !p.isSpectator() && p.getMainHandItem().isEmpty() && asks(p, mc.hitResult);
        }
        // A press on a bird itself goes to the bird, once.
        if (!ours && (fresh || !(mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof FledgeBird))) return;
        // Held down, the same press comes again every few ticks, and mustn't open a door the bird has just flown past.
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** Sends what this press asks for. False if it has nothing to do with birds. */
    private static boolean asks(LocalPlayer p, @Nullable HitResult hit) {
        boolean nothing = hit == null || hit.getType() == HitResult.Type.MISS;
        Fist fist = p.getExistingDataOrNull(Fledge.FIST);
        boolean onFist = fist != null && fist.bird() != null && !fist.chick();
        if (p.isSecondaryUseActive()) {
            if (!onFist && (!nothing || p.getData(Fledge.SLING).flier() == null)) return false;
            ClientPacketDistributor.sendToServer(FledgeNet.LetGo.NOW);
            return true;
        }
        if (onFist) return lift(p, 0, 0);
        List<FledgeBird> near = p.level().getEntitiesOfClass(FledgeBird.class, p.getBoundingBox().inflate(FAR));
        for (FledgeBird b : near) {
            Course.Aim aim = b.aim();
            if (aim == null || b.act() == Act.BOARD || b.act() == Act.LEAVE || aim.opens() <= 0 || !aim.who().equals(p.getUUID()) || b.seen() > aim.closes() + AFTER) continue;
            if (aim.catchable() && b.seen() >= aim.opens() && b.seen() < aim.closes()) b.expectCatch();
            return lift(p, b.approach(), b.seen());
        }
        if (nothing) for (FledgeBird b : near) if (b.calledBy(p)) return lift(p, 0, 0);
        return false;
    }

    private static final double FAR = 40;

    private static boolean lift(LocalPlayer p, long approach, int seen) {
        ClientPacketDistributor.sendToServer(new FledgeNet.Lift(approach, seen));
        Fists.raise(p);
        return true;
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().options.keyUse.isDown()) held = false;
    }
}
