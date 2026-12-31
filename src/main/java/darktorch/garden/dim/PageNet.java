package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The messages behind the page (the Dark Room spec, section 11): the server opens it, and hears that it has been seen. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class PageNet {
    private PageNet() {}

    /** One resident for the page: its kind as a number, and the name it was given, or none. */
    public record Row(int kind, String name) {
        static final StreamCodec<RegistryFriendlyByteBuf, Row> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Row::kind, ByteBufCodecs.STRING_UTF8, Row::name, Row::new);
    }

    /** Two families of dark light tried together, and the kind that came of it, or -1 for nobody. */
    public record Pair(int a, int b, int came) {
        static final StreamCodec<RegistryFriendlyByteBuf, Pair> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pair::a, ByteBufCodecs.VAR_INT, Pair::b, ByteBufCodecs.VAR_INT, Pair::came, Pair::new);
    }

    /** One of the four odd ones the reader has met: its kind, and the two families and the want ({@link Arrivals.Want}) that draw it in this world. */
    public record Odd(int kind, int a, int b, int want) {
        static final StreamCodec<RegistryFriendlyByteBuf, Odd> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Odd::kind, ByteBufCodecs.VAR_INT, Odd::a, ByteBufCodecs.VAR_INT, Odd::b, ByteBufCodecs.VAR_INT, Odd::want, Odd::new);
    }

    /** One of the reader's line, first life first: what it grew up into ({@link Dim#grown()}), its knacks, and the callers it beat, one bit each. */
    public record Life(int lives, int grown, boolean elder, boolean yours, String name, int belly, List<Integer> knacks, int beat) {
        static final StreamCodec<RegistryFriendlyByteBuf, Life> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Life::lives, ByteBufCodecs.VAR_INT, Life::grown, ByteBufCodecs.BOOL, Life::elder,
                ByteBufCodecs.BOOL, Life::yours, ByteBufCodecs.STRING_UTF8, Life::name, ByteBufCodecs.INT, Life::belly, ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(Knacks.COUNT)), Life::knacks, ByteBufCodecs.VAR_INT, Life::beat, Life::new);
    }

    /**
     * How the reader's own Dim is getting on: which of its firsts (or a later life's deeds) are done, one bit each, whether it will grow up at the next show, and, if it could pass its flame on
     * now, what the young one would start with (otherwise empty).
     */
    public record Raised(int firsts, boolean ready, List<Integer> starts, int streak) {
        static final StreamCodec<RegistryFriendlyByteBuf, Raised> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Raised::firsts, ByteBufCodecs.BOOL, Raised::ready,
                ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(Knacks.COUNT)), Raised::starts, ByteBufCodecs.INT, Raised::streak, Raised::new);
    }

    /** {@link Open#stage()} while the reader has no Dim of their own. */
    public static final int NO_STAGE = 9;

    /** Opens the page, with the reader's own residents in the order they arrived, their own Dim's stage, the pairs they have tried, what drew the odd ones they have met, their line, and how their own Dim is getting on. */
    public record Open(List<Row> residents, int stage, List<Pair> tried, List<Odd> odd, List<Life> line, Raised raised) implements CustomPacketPayload {
        static final Type<Open> TYPE = new Type<>(DarkTorchMod.id("garden_dim_page"));
        static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(Row.CODEC.apply(ByteBufCodecs.list()), Open::residents, ByteBufCodecs.VAR_INT, Open::stage, Pair.CODEC.apply(ByteBufCodecs.list(256)), Open::tried, Odd.CODEC.apply(ByteBufCodecs.list(8)), Open::odd,
                Life.CODEC.apply(ByteBufCodecs.list()), Open::line, Raised.CODEC, Open::raised, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    /** The reader takes a point off one of their own Dim's knacks, to make room (section 17.1). Only the page asks for this, and only at the cap is it done. */
    public record Shorten(int knack) implements CustomPacketPayload {
        static final Type<Shorten> TYPE = new Type<>(DarkTorchMod.id("garden_dim_page_shorten"));
        static final StreamCodec<RegistryFriendlyByteBuf, Shorten> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Shorten::knack, Shorten::new);

        @Override
        public Type<Shorten> type() {
            return TYPE;
        }
    }

    static void shortens(ServerPlayer p, int knack) {
        Roost roost = Roost.of(p.level().getServer());
        Household h = roost.household(p.getUUID());
        if (!Knacks.shorten(h.yours(), knack)) return;
        Growing.refresh(h);
        roost.setDirty();
        open(p);
    }

    /** The page is on the reader's screen, its two sliders with it. */
    public record Seen() implements CustomPacketPayload {
        static final Type<Seen> TYPE = new Type<>(DarkTorchMod.id("garden_dim_page_seen"));
        static final StreamCodec<RegistryFriendlyByteBuf, Seen> CODEC = StreamCodec.unit(new Seen());

        @Override
        public Type<Seen> type() {
            return TYPE;
        }
    }

    /** Tells a client as it joins whether its player has seen the page, which is where it opens (see DimPage). */
    public record Known(boolean seen) implements CustomPacketPayload {
        static final Type<Known> TYPE = new Type<>(DarkTorchMod.id("garden_dim_page_known"));
        static final StreamCodec<RegistryFriendlyByteBuf, Known> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Known::seen, Known::new);

        @Override
        public Type<Known> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static Consumer<Open> page = o -> {};
    /** On a client: whether its player has seen the page in this world. */
    public static volatile boolean seen;

    @SubscribeEvent
    static void joins(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.connection.hasChannel(Known.TYPE))
            PacketDistributor.sendToPlayer(p, new Known(Roost.of(p.level().getServer()).household(p.getUUID()).pageSeen));
    }

    @SubscribeEvent
    static void payloads(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        net.playToClient(Open.TYPE, Open.CODEC, (m, c) -> page.accept(m));
        net.playToClient(Known.TYPE, Known.CODEC, (m, c) -> seen = m.seen());
        net.playToServer(Shorten.TYPE, Shorten.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) shortens(p, m.knack());
        });
        net.playToServer(Seen.TYPE, Seen.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Nooks.sawPage(p.level(), p.getUUID());
        });
    }

    /** Opens the page for a player. */
    static void open(ServerPlayer p) {
        if (p.connection.hasChannel(Open.TYPE)) PacketDistributor.sendToPlayer(p, write(p.level().getServer(), Roost.of(p.level().getServer()).household(p.getUUID())));
    }

    static Open write(net.minecraft.server.MinecraftServer server, Household h) {
        List<Row> rows = new ArrayList<>();
        for (Resident r : h.all()) rows.add(new Row(r.kind.ordinal(), r.name));
        List<Pair> tried = new ArrayList<>();
        h.tried.forEach((pair, came) -> {
            String[] two = pair.split("\\+");
            try {
                tried.add(new Pair(Kind.valueOf(two[0]).ordinal(), Kind.valueOf(two[1]).ordinal(), came.isEmpty() ? -1 : Kind.valueOf(came).ordinal()));
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                // Written by another version; it can't be shown.
            }
        });
        List<Odd> odd = new ArrayList<>();
        for (Oddities.Odd o : Oddities.of(server)) if (h.has(o.kind())) odd.add(new Odd(o.kind().ordinal(), o.a().ordinal(), o.b().ordinal(), o.want().ordinal()));
        List<Life> line = new ArrayList<>();
        Resident yours = h.yours();
        for (Resident r : h.line()) line.add(new Life(r.lives, r.grown, r.elder, r == yours, r.name, r.belly, ints(r.knacks), r.beat));
        boolean passes = Line.ready(yours);
        Raised raised = yours == null ? new Raised(0, false, List.of(), 0) : new Raised(yours.firsts, Growing.ready(yours), passes ? ints(Line.startsWith(yours)) : List.of(), passes ? Line.streak(yours) : 0);
        return new Open(rows, yours == null ? NO_STAGE : yours.stage(), tried, odd, line, raised);
    }

    private static List<Integer> ints(int[] a) {
        return java.util.Arrays.stream(a).boxed().toList();
    }
}
