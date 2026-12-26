package darktorch.warden;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Players knocked out of the air: for a while neither wings nor an elytra will carry them. */
public final class Grounding {
    private Grounding() {}

    /** Who is grounded, and the server tick it ends on. */
    private static final Map<UUID, Integer> UNTIL = new HashMap<>();

    static void register(IEventBus gameBus) {
        gameBus.addListener(Grounding::tick);
        gameBus.addListener((ServerStoppedEvent e) -> UNTIL.clear());
    }

    public static boolean flying(ServerPlayer p) {
        return p.isFallFlying() || p.getAbilities().flying && !p.isCreative() && !p.isSpectator();
    }

    public static void ground(ServerPlayer p, int ticks) {
        shut(p, ticks);
        p.sendOverlayMessage(Component.translatable("message.darktorch.grounded"));
    }

    /** The same, without a word about scythes. */
    public static void shut(ServerPlayer p, int ticks) {
        UNTIL.merge(p.getUUID(), p.level().getServer().getTickCount() + ticks, Math::max);
        clip(p);
    }

    public static boolean grounded(ServerPlayer p) {
        Integer until = UNTIL.get(p.getUUID());
        return until != null && p.level().getServer().getTickCount() < until;
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (UNTIL.isEmpty() || !(event.getEntity() instanceof ServerPlayer p) || !UNTIL.containsKey(p.getUUID())) return;
        if (grounded(p)) clip(p);
        else UNTIL.remove(p.getUUID());
    }

    private static void clip(ServerPlayer p) {
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }
}
