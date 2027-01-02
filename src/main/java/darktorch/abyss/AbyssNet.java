package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells each client the Abyss's seed as it joins, so it can work out its stars, light and landmarks for itself. */
public final class AbyssNet {
    private AbyssNet() {}

    record MapSeed(long seed) implements CustomPacketPayload {
        static final Type<MapSeed> TYPE = new Type<>(DarkTorchMod.id("abyss_map"));
        static final StreamCodec<RegistryFriendlyByteBuf, MapSeed> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, MapSeed::seed, MapSeed::new);

        @Override
        public Type<MapSeed> type() {
            return TYPE;
        }
    }

    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(MapSeed.TYPE, MapSeed.CODEC, (payload, context) -> AbyssLight.setClient(payload.seed()))
                .playToClient(Call.TYPE, Call.CODEC, (payload, context) -> {
                    if (AbyssLight.client() != null) AbyssLight.client().call(payload.x, payload.y, payload.z, payload.until);
                })
                .playToClient(Bolt.TYPE, Bolt.CODEC, (payload, context) -> draw.accept(payload))
                .playToClient(MoonSet.TYPE, MoonSet.CODEC, (payload, context) -> Yesod.setClient(payload.on()))
                .playToClient(StarSet.TYPE, StarSet.CODEC, (payload, context) -> {
                    if (AbyssLight.client() != null) AbyssLight.client().starSet = payload.on();
                })
                .playToClient(Lamps.TYPE, Lamps.CODEC, (payload, context) -> Yesod.setClientLamps(payload.lit().toArray(Yesod.Lamp[]::new)))
                .playToClient(Taken.TYPE, Taken.CODEC, (payload, context) -> Lashes.mine = payload.lashes())
                .playToClient(Dream.TYPE, Dream.CODEC, (payload, context) -> dream.accept(payload))
                .playToClient(Blank.TYPE, Blank.CODEC, (payload, context) -> clientBlankUntil = payload.until())
                .playToClient(YourBook.Pages.TYPE, YourBook.Pages.CODEC, (payload, context) -> YourBook.show.accept(payload.pages()))
                .playToClient(Ripple.TYPE, Ripple.CODEC, (payload, context) -> ripple.accept(payload))
                .playToClient(Dark.TYPE, Dark.CODEC, (payload, context) -> Tiferet.darkens(true, payload))
                .playToClient(Hearsay.Heard.TYPE, Hearsay.Heard.CODEC, (payload, context) -> Hearsay.heard.accept(payload))
                .playToClient(Ways.TYPE, Ways.CODEC, (payload, context) -> AbyssGates.ways = payload.rings())
                .playToClient(Rests.TYPE, Rests.CODEC, (payload, context) -> Graves.known(payload.yards(), context.player().level().getGameTime(), payload.joined()))
                .playToClient(Echoes.Shown.TYPE, Echoes.Shown.CODEC, (payload, context) -> Echoes.shown.accept(payload))
                .playToClient(Eden.Hunters.TYPE, Eden.Hunters.CODEC, (payload, context) -> Eden.hunters = java.util.Set.copyOf(payload.ids()))
                .playToServer(Echoes.Swung.TYPE, Echoes.Swung.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer p) Echoes.swung(p);
                });
    }

    /** The rings in Keter that lead home, by the middle of each. */
    record Ways(java.util.List<net.minecraft.core.BlockPos> rings) implements CustomPacketPayload {
        static final Type<Ways> TYPE = new Type<>(DarkTorchMod.id("ways_home"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ways> CODEC = StreamCodec.composite(net.minecraft.core.BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), Ways::rings, Ways::new);

        @Override
        public Type<Ways> type() {
            return TYPE;
        }
    }

    static void ways(ServerPlayer p, java.util.List<net.minecraft.core.BlockPos> rings) {
        if (p.connection.hasChannel(Ways.TYPE)) PacketDistributor.sendToPlayer(p, new Ways(rings));
    }

    /** Binah's graveyards at rest, by the middle of each. */
    record Rests(java.util.List<net.minecraft.core.BlockPos> yards, boolean joined) implements CustomPacketPayload {
        static final Type<Rests> TYPE = new Type<>(DarkTorchMod.id("graves_at_rest"));
        static final StreamCodec<RegistryFriendlyByteBuf, Rests> CODEC = StreamCodec.composite(net.minecraft.core.BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), Rests::yards, ByteBufCodecs.BOOL, Rests::joined, Rests::new);

        @Override
        public Type<Rests> type() {
            return TYPE;
        }
    }

    static void rests(ServerPlayer p, java.util.List<net.minecraft.core.BlockPos> yards, boolean joined) {
        if (p.connection.hasChannel(Rests.TYPE)) PacketDistributor.sendToPlayer(p, new Rests(yards, joined));
    }

    /** How far on from the world's clock the Moon's is. */
    record MoonSet(long on) implements CustomPacketPayload {
        static final Type<MoonSet> TYPE = new Type<>(DarkTorchMod.id("moon_set"));
        static final StreamCodec<RegistryFriendlyByteBuf, MoonSet> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, MoonSet::on, MoonSet::new);

        @Override
        public Type<MoonSet> type() {
            return TYPE;
        }
    }

    /** How far on from the world's clock Chokmah's stars are. */
    record StarSet(long on) implements CustomPacketPayload {
        static final Type<StarSet> TYPE = new Type<>(DarkTorchMod.id("star_set"));
        static final StreamCodec<RegistryFriendlyByteBuf, StarSet> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, StarSet::on, StarSet::new);

        @Override
        public Type<StarSet> type() {
            return TYPE;
        }
    }

    static void stars(ServerPlayer p, long on) {
        if (p.connection.hasChannel(StarSet.TYPE)) PacketDistributor.sendToPlayer(p, new StarSet(on));
    }

    /** The dew lanterns that are burning. */
    record Lamps(java.util.List<Yesod.Lamp> lit) implements CustomPacketPayload {
        static final Type<Lamps> TYPE = new Type<>(DarkTorchMod.id("dew_lamps"));
        static final StreamCodec<RegistryFriendlyByteBuf, Lamps> CODEC = StreamCodec.composite(StreamCodec.composite(ByteBufCodecs.DOUBLE, Yesod.Lamp::x, ByteBufCodecs.DOUBLE, Yesod.Lamp::y, ByteBufCodecs.DOUBLE, Yesod.Lamp::z, ByteBufCodecs.LONG, Yesod.Lamp::until, Yesod.Lamp::new).apply(ByteBufCodecs.list()), Lamps::lit, Lamps::new);

        @Override
        public Type<Lamps> type() {
            return TYPE;
        }
    }

    /** How many lashes this player has taken for Dulcinea. */
    record Taken(int lashes) implements CustomPacketPayload {
        static final Type<Taken> TYPE = new Type<>(DarkTorchMod.id("lashes"));
        static final StreamCodec<RegistryFriendlyByteBuf, Taken> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Taken::lashes, Taken::new);

        @Override
        public Type<Taken> type() {
            return TYPE;
        }
    }

    static void lashes(ServerPlayer p, int taken) {
        if (p.connection.hasChannel(Taken.TYPE)) PacketDistributor.sendToPlayer(p, new Taken(taken));
    }

    /** A dream: which picture, and which gate it came through. */
    public record Dream(String of, boolean horn) implements CustomPacketPayload {
        static final Type<Dream> TYPE = new Type<>(DarkTorchMod.id("dream"));
        static final StreamCodec<RegistryFriendlyByteBuf, Dream> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Dream::of, ByteBufCodecs.BOOL, Dream::horn, Dream::new);

        @Override
        public Type<Dream> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static java.util.function.Consumer<Dream> dream = d -> {};

    static void dream(ServerPlayer p, String of, boolean horn) {
        if (p.connection.hasChannel(Dream.TYPE)) PacketDistributor.sendToPlayer(p, new Dream(of, horn));
    }

    static void moon(ServerPlayer p) {
        if (p.connection.hasChannel(MoonSet.TYPE)) PacketDistributor.sendToPlayer(p, new MoonSet(Yesod.set()));
        lamps(p);
    }

    static void lamps(ServerPlayer p) {
        if (p.connection.hasChannel(Lamps.TYPE)) PacketDistributor.sendToPlayer(p, new Lamps(java.util.List.of(Yesod.lamps(p.level().getServer().getLevel(Abyss.LEVEL)))));
    }

    /** Da'at's curse for climbing out of it: the interface stays gone until this game time (0: it isn't). */
    record Blank(long until) implements CustomPacketPayload {
        static final Type<Blank> TYPE = new Type<>(DarkTorchMod.id("abyss_blank"));
        static final StreamCodec<RegistryFriendlyByteBuf, Blank> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, Blank::until, Blank::new);

        @Override
        public Type<Blank> type() {
            return TYPE;
        }
    }

    /** The client's copy: its interface stays gone until this game time. */
    public static volatile long clientBlankUntil;

    static void blank(ServerPlayer p, long until) {
        if (p.connection.hasChannel(Blank.TYPE)) PacketDistributor.sendToPlayer(p, new Blank(until));
    }

    static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) blank(p, AbyssRules.blankUntil(p));
    }

    /** A storm called down at one of Chesed's circles. */
    record Call(double x, double y, double z, long until) implements CustomPacketPayload {
        static final Type<Call> TYPE = new Type<>(DarkTorchMod.id("abyss_call"));
        static final StreamCodec<RegistryFriendlyByteBuf, Call> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Call::x, ByteBufCodecs.DOUBLE, Call::y, ByteBufCodecs.DOUBLE, Call::z, ByteBufCodecs.LONG, Call::until, Call::new);

        @Override
        public Type<Call> type() {
            return TYPE;
        }
    }

    /** A bolt to draw: from one point to another. */
    public record Bolt(double x, double y, double z, double tx, double ty, double tz) implements CustomPacketPayload {
        static final Type<Bolt> TYPE = new Type<>(DarkTorchMod.id("abyss_bolt"));
        static final StreamCodec<RegistryFriendlyByteBuf, Bolt> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Bolt::x, ByteBufCodecs.DOUBLE, Bolt::y, ByteBufCodecs.DOUBLE, Bolt::z,
                ByteBufCodecs.DOUBLE, Bolt::tx, ByteBufCodecs.DOUBLE, Bolt::ty, ByteBufCodecs.DOUBLE, Bolt::tz, Bolt::new);

        @Override
        public Type<Bolt> type() {
            return TYPE;
        }
    }

    /** Set by the client: what it does with a bolt. */
    public static java.util.function.Consumer<Bolt> draw = b -> {};

    /** A bolt straight down. */
    static void bolt(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 from, double toY) {
        bolt(level, from, toY, from);
    }

    /** An arc from one place to another. */
    public static void bolt(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 from, double toY, net.minecraft.world.phys.Vec3 to) {
        Bolt b = new Bolt(from.x, from.y, from.z, to.x, toY, to.z);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(to.x, toY, to.z) < 200 * 200 && p.connection.hasChannel(Bolt.TYPE)) PacketDistributor.sendToPlayer(p, b);
    }

    /** Ground lifting and settling in a ring, or in the part of one within an angle of a direction. */
    public record Ripple(double x, double y, double z, float radius, float high, float wayX, float wayZ, float within) implements CustomPacketPayload {
        static final Type<Ripple> TYPE = new Type<>(DarkTorchMod.id("ripple"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ripple> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Ripple::x, ByteBufCodecs.DOUBLE, Ripple::y, ByteBufCodecs.DOUBLE, Ripple::z, ByteBufCodecs.FLOAT, Ripple::radius,
                ByteBufCodecs.FLOAT, Ripple::high, ByteBufCodecs.FLOAT, Ripple::wayX, ByteBufCodecs.FLOAT, Ripple::wayZ, ByteBufCodecs.FLOAT, Ripple::within, Ripple::new);

        @Override
        public Type<Ripple> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static java.util.function.Consumer<Ripple> ripple = r -> {};

    public static void ripple(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, double radius, double high, net.minecraft.world.phys.Vec3 way, double within) {
        Ripple r = new Ripple(at.x, at.y, at.z, (float) radius, (float) high, (float) way.x, (float) way.z, (float) within);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(at) < 64 * 64 && p.connection.hasChannel(Ripple.TYPE)) PacketDistributor.sendToPlayer(p, r);
    }

    /** A patch of a lit country with its lamps out, until a game time. */
    public record Dark(double x, double y, double z, long until) implements CustomPacketPayload {
        static final Type<Dark> TYPE = new Type<>(DarkTorchMod.id("lights_out"));
        static final StreamCodec<RegistryFriendlyByteBuf, Dark> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Dark::x, ByteBufCodecs.DOUBLE, Dark::y, ByteBufCodecs.DOUBLE, Dark::z, ByteBufCodecs.LONG, Dark::until, Dark::new);

        @Override
        public Type<Dark> type() {
            return TYPE;
        }
    }

    static void dark(net.minecraft.server.level.ServerLevel level, Dark d) {
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(d.x, d.y, d.z) < 128 * 128 && p.connection.hasChannel(Dark.TYPE)) PacketDistributor.sendToPlayer(p, d);
    }

    static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.connection.hasChannel(MapSeed.TYPE)) PacketDistributor.sendToPlayer(p, new MapSeed(AbyssMap.abyssSeed(p.level().getServer().overworld().getSeed())));
        if (event.getEntity() instanceof ServerPlayer p) {
            lashes(p, Lashes.suit(p).lashes());
            blank(p, AbyssRules.blankUntil(p));
            Graves.tell(p, true);
            AbyssGates.tell(p);
            moon(p);
            stars(p, StarRules.set(p.level().getServer().getLevel(Abyss.LEVEL)));
        }
    }
}
