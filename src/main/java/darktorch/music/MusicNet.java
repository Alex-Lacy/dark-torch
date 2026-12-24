package darktorch.music;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * What the server tells a player's music: which boss they're fighting, and which floors' music they've already heard
 * (kept with the player, across deaths and logins). The client says when a floor's first track has played long enough.
 */
public final class MusicNet {
    private MusicNet() {}

    private static final String HEARD = "darktorch_music_heard";

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(MusicNet::payloads);
        gameBus.addListener(MusicNet::login);
    }

    /** A boss fight this player is in: the boss's name ("" when it's over), its entity, whether its first attack has come, and its phase. */
    public record Boss(String boss, int id, boolean underWay, int phase) implements CustomPacketPayload {
        static final Type<Boss> TYPE = new Type<>(DarkTorchMod.id("music_boss"));
        static final StreamCodec<RegistryFriendlyByteBuf, Boss> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Boss::boss, ByteBufCodecs.VAR_INT, Boss::id,
                ByteBufCodecs.BOOL, Boss::underWay, ByteBufCodecs.VAR_INT, Boss::phase, Boss::new);

        @Override
        public Type<Boss> type() {
            return TYPE;
        }
    }

    /** The floors heard, as bits: the server's memory, to the client. */
    public record Heard(int floors) implements CustomPacketPayload {
        static final Type<Heard> TYPE = new Type<>(DarkTorchMod.id("music_heard"));
        static final StreamCodec<RegistryFriendlyByteBuf, Heard> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Heard::floors, Heard::new);

        @Override
        public Type<Heard> type() {
            return TYPE;
        }
    }

    /** From the client: a floor's first track has now played long enough to count. */
    public record Hear(int floor) implements CustomPacketPayload {
        public static final Type<Hear> TYPE = new Type<>(DarkTorchMod.id("music_hear"));
        static final StreamCodec<RegistryFriendlyByteBuf, Hear> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Hear::floor, Hear::new);

        @Override
        public Type<Hear> type() {
            return TYPE;
        }
    }

    // ---- the client's copy (plain data, read by the client's music) ----

    /** The last message from each boss fight the client is in, by the boss's entity, with the client tick it came on. */
    public record Seen(Boss boss, long at) {}
    public static final Map<Integer, Seen> clientBosses = new ConcurrentHashMap<>();
    public static volatile int clientHeard;
    /** Set by the client: counts its own ticks, so boss messages can go stale. */
    public static volatile long clientTicks;

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(Boss.TYPE, Boss.CODEC, (payload, context) -> {
                    if (payload.boss().isEmpty()) clientBosses.remove(payload.id());
                    else clientBosses.put(payload.id(), new Seen(payload, clientTicks));
                })
                .playToClient(Heard.TYPE, Heard.CODEC, (payload, context) -> clientHeard = payload.floors())
                .playToServer(Hear.TYPE, Hear.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer p && payload.floor() >= 0 && payload.floor() < 31)
                        p.getPersistentData().putInt(HEARD, p.getPersistentData().getIntOr(HEARD, 0) | 1 << payload.floor());
                });
    }

    /** A fight's message is refreshed every half second; one not heard of for two seconds is over. */
    public static final int STALE = 40;

    /** The boss fights the client is in now (the client picks the nearer). */
    public static List<Boss> fights() {
        clientBosses.values().removeIf(seen -> clientTicks - seen.at() > STALE);
        List<Boss> all = new ArrayList<>();
        for (Seen seen : clientBosses.values()) all.add(seen.boss());
        return all;
    }

    public static Set<Integer> heardFloors() {
        Set<Integer> s = new HashSet<>();
        for (int i = 0; i < 31; i++) if ((clientHeard & 1 << i) != 0) s.add(i);
        return s;
    }

    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.connection.hasChannel(Heard.TYPE))
            PacketDistributor.sendToPlayer(p, new Heard(p.getPersistentData().getIntOr(HEARD, 0)));
    }

    /** Sent by a boss to someone in its fight, every half second while it lasts. */
    public static void fight(ServerPlayer p, String boss, int id, boolean underWay, int phase) {
        if (p.connection.hasChannel(Boss.TYPE)) PacketDistributor.sendToPlayer(p, new Boss(boss, id, underWay, phase));
    }

    /** The fight is over for this player (the boss died, or faded). */
    public static void over(ServerPlayer p, int id) {
        if (p.connection.hasChannel(Boss.TYPE)) PacketDistributor.sendToPlayer(p, new Boss("", id, false, 0));
    }
}
