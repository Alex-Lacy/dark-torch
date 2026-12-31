package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.Act;
import darktorch.garden.fledge.Course;
import darktorch.garden.fledge.Fist;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgeBird;
import darktorch.garden.fledge.FledgeNet;
import darktorch.garden.fledge.Press;
import darktorch.garden.fledge.Stage;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

/** What use does with an empty hand where birds are (spec 9): it calls the bird that's looked at, holds up a fist, and crouching lets a riding flier go. {@link Press} decides which. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FledgeKeys {
    private FledgeKeys() {}

    private static final Press BUTTON = new Press();
    /** The press that's being held down was for a bird, or for something of the loft's. */
    private static boolean ours, loft;
    /** The approach and the bird that it was about. */
    private static @Nullable FledgeBird comes, looked;
    private static final double FAR = 40;

    @SubscribeEvent
    static void pressed(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || p.isSpectator()) return;
        if (event.getHand() == InteractionHand.MAIN_HAND && BUTTON.fresh()) {
            Press.Seen seen = seen(p, mc.hitResult);
            Press.Asks asks = Press.asks(seen);
            ours = asks.ours;
            loft = seen.empty() && seen.on() == Press.On.LOFT;
            does(p, asks);
            if (!ours) return;
        }
        // Held down, the same press comes again every few ticks, and mustn't open a door the bird has just flown past, or swing a perch round and round.
        else if (!ours && !(loft && event.getHand() == InteractionHand.MAIN_HAND)) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    private static Press.Seen seen(LocalPlayer p, @Nullable HitResult hit) {
        Press.On on = switch (hit) {
            case BlockHitResult b when b.getType() == HitResult.Type.BLOCK -> Press.on(p.level(), b.getBlockPos(), p.level().getBlockState(b.getBlockPos()));
            case EntityHitResult e -> e.getEntity() instanceof FledgeBird ? Press.On.NOTHING : Press.On.SOMEBODY;
            case null, default -> Press.On.NOTHING;
        };
        Fist fist = p.getExistingDataOrNull(Fledge.FIST);
        boolean low = p.isSecondaryUseActive(), onFist = fist != null && fist.bird() != null && !fist.chick();
        List<FledgeBird> near = p.level().getEntitiesOfClass(FledgeBird.class, p.getBoundingBox().inflate(FAR));
        comes = null;
        Press.Comes far = Press.Comes.NONE;
        for (FledgeBird b : near) {
            Course.Aim aim = b.aim();
            if (aim == null || b.act() == Act.BOARD || b.act() == Act.LEAVE || aim.opens() <= 0 || !aim.who().equals(p.getUUID())) continue;
            far = Press.comes(b.seen(), aim.opens(), aim.closes());
            if (far == Press.Comes.NONE) continue;
            comes = b;
            break;
        }
        // What's nearer and has a use is what they look at, and not the bird behind it.
        double nearer = on == Press.On.NOTHING || on == Press.On.PLAIN ? Double.MAX_VALUE : hit.getLocation().distanceTo(p.getEyePosition());
        looked = Press.looksAt(p, near, b -> b == comes || Fists.onFist(b) || b.act() == Act.BOARD || b.act() == Act.LEAVE || b.act() == Act.CLIMB || !p.getUUID().equals(b.ownerId()) && (low || b.stage() == Stage.CHICK), nearer);
        Press.Looks looks = looked == null ? Press.Looks.NONE : !looked.answers() ? Press.Looks.BUSY : looked.stage() == Stage.CHICK ? Press.Looks.CHICK : Press.Looks.FLIER;
        return new Press.Seen(low, p.getMainHandItem().isEmpty(), Press.idle(p.getMainHandItem().getItem()), onFist, p.getData(Fledge.SLING).flier() != null, near.stream().anyMatch(b -> b.calledBy(p)), on, looks, far);
    }

    private static void does(LocalPlayer p, Press.Asks asks) {
        switch (asks) {
            case GAME, NOTHING -> {}
            case GAME_AND_LET_GO, LET_GO -> send(FledgeNet.LetGo.NOW);
            case GAME_AND_TOLD -> p.sendOverlayMessage(Component.translatable("message.darktorch.garden_fledge.look_away"));
            case CALL -> lift(p, 0, 0);
            case BIRD -> {
                send(new FledgeNet.At(looked.getId()));
                if (!p.isSecondaryUseActive() && looked.stage() == Stage.FLIER) Fists.raise(p);
            }
            case LIFT -> {
                Course.Aim aim = comes.aim();
                if (aim.catchable() && Press.comes(comes.seen(), aim.opens(), aim.closes()) == Press.Comes.OPEN) comes.expectCatch();
                lift(p, comes.approach(), comes.seen());
            }
        }
    }

    private static void lift(LocalPlayer p, long approach, int seen) {
        send(new FledgeNet.Lift(approach, seen));
        Fists.raise(p);
    }

    private static void send(CustomPacketPayload what) {
        ClientPacketDistributor.sendToServer(what);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().options.keyUse.isDown()) BUTTON.up();
    }
}
