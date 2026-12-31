package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Other players' company (the Dark Room spec, section 12): each client is told whose Dims don't know its player yet, so
 * that it can draw those as eyes only; and what two players' own Dims teach each other when they first meet.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class Company {
    private Company() {}

    // ---- Strangers ----

    /** All the owners near a player whose Dims don't know them. */
    record Strangers(List<UUID> owners) implements CustomPacketPayload {
        static final Type<Strangers> TYPE = new Type<>(DarkTorchMod.id("garden_dim_strangers"));
        static final StreamCodec<RegistryFriendlyByteBuf, Strangers> CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Strangers::owners, Strangers::new);

        @Override
        public Type<Strangers> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Strangers.TYPE, Strangers.CODEC, (m, c) -> {
            DimNet.strangers.clear();
            DimNet.strangers.addAll(m.owners);
        });
    }

    /** Further than any client is sent a Dim from, in blocks. */
    private static final double TOLD_FROM = 160;
    /** What each player's client has been told. */
    private static final Map<UUID, Set<UUID>> TOLD = new HashMap<>();

    static Set<UUID> told(UUID player) {
        return TOLD.getOrDefault(player, Set.of());
    }

    /** Brings every client near a nook up to date on whether its Dims know them. Called before any body is made, so that nobody is seen first. */
    static void tell(ServerLevel level, Nook n, Household h) {
        for (ServerPlayer p : level.players()) {
            if (n.distance(p.position()) > TOLD_FROM) continue;
            tell(p, h);
            for (Resident g : n.guests) if (g.guestOf != null) tell(p, g.guestOf);
        }
    }

    /** As {@link #tell(ServerLevel, Nook, Household)}, for a Dim that is out in the open. */
    static void tell(ServerLevel level, net.minecraft.world.phys.Vec3 at, Household h) {
        for (ServerPlayer p : level.players()) if (p.position().closerThan(at, TOLD_FROM)) tell(p, h);
    }

    private static void tell(ServerPlayer p, Household h) {
        Set<UUID> told = TOLD.computeIfAbsent(p.getUUID(), k -> new HashSet<>());
        if (h.knows(p.getUUID()) ? told.remove(h.owner) : told.add(h.owner)) send(p, told);
    }

    private static void send(ServerPlayer p, Collection<UUID> owners) {
        if (p.connection.hasChannel(Strangers.TYPE)) PacketDistributor.sendToPlayer(p, new Strangers(List.copyOf(owners)));
    }

    /** A client keeps nothing from the world it was in before. */
    @SubscribeEvent
    static void joins(PlayerEvent.PlayerLoggedInEvent event) {
        TOLD.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer p) send(p, List.of());
    }

    @SubscribeEvent
    static void leaves(PlayerEvent.PlayerLoggedOutEvent event) {
        TOLD.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    static void onStopped(ServerStoppedEvent event) {
        TOLD.clear();
    }

    // ---- Tricks ----

    /** What a household can teach another: one act each, by its owner's id. */
    static final int[] TRICKS = {Dim.TUMBLE, Dim.SWAY, Dim.BOW, Dim.FLOP, Dim.RASPBERRY, Dim.JUMP, Dim.PAWS_UP, Dim.SHRUG};
    private static final int TURN = 45;

    static int trick(UUID owner) {
        return TRICKS[Math.floorMod(owner.hashCode(), TRICKS.length)];
    }

    /** Two players' own Dims in one nook. The first time ever, each shows the other a trick, and each keeps it. True if they have just begun. */
    static boolean meet(ServerLevel level, Nook n, Household host, Household guest) {
        Resident a = host.yours(), b = guest.travels();
        if (a == null || b == null || a.nook != n || b.nook != n || a.body() == null || b.body() == null || a.body.is(Dim.OUTLINE) || b.body.steppedBack() || !host.acquainted.add(guest.owner)) return false;
        guest.acquainted.add(host.owner);
        int fromHost = trick(host.owner), fromGuest = trick(guest.owner);
        // If both know the same one, the guest has brought the next along.
        if (fromGuest == fromHost) fromGuest = TRICKS[(Math.floorMod(guest.owner.hashCode(), TRICKS.length) + 1) % TRICKS.length];
        int theirs = fromGuest;
        host.learned.add(fromGuest);
        guest.learned.add(fromHost);
        Roost.of(level.getServer()).setDirty();
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + TURN * 5);
        List<Runnable> turns = new ArrayList<>(List.of(() -> {
            a.body.lookAt(b.at);
            b.body.lookAt(a.at);
            a.body.act(Dim.HEAD_TILT, 0);
            b.body.act(Dim.HEAD_TILT, 0);
        }, () -> a.body.act(fromHost, 0), () -> b.body.act(fromHost, 0), () -> b.body.act(theirs, 0), () -> a.body.act(theirs, 0)));
        for (int i = 0; i < turns.size(); i++) {
            Runnable turn = turns.get(i);
            Nooks.later(level, 1 + i * TURN, () -> {
                if (a.nook == n && b.nook == n && a.body() != null && b.body() != null && !n.held) turn.run();
            });
        }
        return true;
    }
}
