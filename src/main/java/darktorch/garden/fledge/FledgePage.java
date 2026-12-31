package darktorch.garden.fledge;

import darktorch.DarkTorchMod;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/** The loft's page (spec 12), the card that asks about sounds and flashes, and what comes back from both. */
public final class FledgePage {
    private FledgePage() {}

    /** One bird on its owner's list. */
    public record Row(UUID id, int number, boolean chick, boolean overhead, boolean home, boolean stray, Marks marks, List<Integer> learned) {
        static final StreamCodec<ByteBuf, Row> STREAM = StreamCodec.of((buf, r) -> {
            UUIDUtil.STREAM_CODEC.encode(buf, r.id);
            ByteBufCodecs.VAR_INT.encode(buf, r.number);
            buf.writeByte((r.chick ? 1 : 0) | (r.overhead ? 2 : 0) | (r.home ? 4 : 0) | (r.stray ? 8 : 0));
            buf.writeLong(r.marks.packed());
            NUMBERS.encode(buf, r.learned);
        }, buf -> {
            UUID id = UUIDUtil.STREAM_CODEC.decode(buf);
            int number = ByteBufCodecs.VAR_INT.decode(buf), n = buf.readByte();
            return new Row(id, number, (n & 1) != 0, (n & 2) != 0, (n & 4) != 0, (n & 8) != 0, Marks.unpacked(buf.readLong()), NUMBERS.decode(buf));
        });

        public List<Manoeuvre> knows() {
            return learned.stream().map(n -> Named.at(Manoeuvre.values(), n)).toList();
        }
    }

    private static final StreamCodec<ByteBuf, List<Integer>> NUMBERS = ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list());

    /**
     * To open the page.
     *
     * @param first it's only the card, for somebody's first nest box
     * @param mine the box is theirs, so their birds are listed
     * @param full no more birds can come down
     * @param seen how many downs, crowns, wings and tails they have had
     * @param orders which order birds they have had, by number
     */
    public record Page(boolean first, boolean mine, boolean full, Settings settings, List<Integer> seen, List<Integer> orders, List<Row> birds) implements CustomPacketPayload {
        static final Type<Page> TYPE = FledgePage.type("page");
        static final StreamCodec<ByteBuf, Page> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Page::first, ByteBufCodecs.BOOL, Page::mine, ByteBufCodecs.BOOL, Page::full, Settings.STREAM, Page::settings,
                NUMBERS, Page::seen, NUMBERS, Page::orders, Row.STREAM.apply(ByteBufCodecs.list()), Page::birds, Page::new);

        /** The order birds they have had. */
        public List<Order> named() {
            return orders.stream().map(n -> Named.at(Order.values(), n)).toList();
        }

        @Override
        public Type<Page> type() {
            return TYPE;
        }
    }

    /** What the switches say now. The first one of these also lets the stray come. */
    public record Set(Settings settings) implements CustomPacketPayload {
        static final Type<Set> TYPE = FledgePage.type("settings");
        static final StreamCodec<ByteBuf, Set> CODEC = Settings.STREAM.map(Set::new, Set::settings);

        @Override
        public Type<Set> type() {
            return TYPE;
        }
    }

    /** Send a bird up to fly overhead, or call one down. */
    public record Send(UUID bird, boolean up) implements CustomPacketPayload {
        static final Type<Send> TYPE = FledgePage.type("send");
        static final StreamCodec<ByteBuf, Send> CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Send::bird, ByteBufCodecs.BOOL, Send::up, Send::new);

        @Override
        public Type<Send> type() {
            return TYPE;
        }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        Identifier id = DarkTorchMod.id("garden_fledge_" + name);
        return new CustomPacketPayload.Type<>(id);
    }

    /** Set by the client. */
    public static Consumer<Page> opens = p -> {};

    /** How many of each kind of mark there are to have in this build: downs, crowns, wings, tails. */
    public static List<Integer> all() {
        return List.of(Down.values().length, Crown.values().length - 1, Wings.values().length, Tail.values().length);
    }

    /** The numbers the page speaks of, from where the rules have them. */
    public static Object[] numbers() {
        return new Object[] {Numbers.COMMIT_BLOCKS, Numbers.CAP_HITS, Numbers.SHARD_HITS - 1, Numbers.SHARD_HITS};
    }

    static void open(ServerPlayer p, @Nullable UUID boxOf) {
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        boolean mine = p.getUUID().equals(boxOf) && loft != null;
        List<Row> rows = new ArrayList<>();
        if (mine) loft.birds.stream().filter(b -> b.stage != Stage.EGG).sorted(Comparator.comparingInt(b -> b.order)).limit(MOST_ROWS)
                .forEach(b -> rows.add(new Row(b.id, rows.size() + 1, b.stage == Stage.CHICK, b.where == Where.WHEEL, b.where == Where.NEST && !b.hatching(), b.stray, b.marks, b.learned.stream().map(Enum::ordinal).toList())));
        send(p, new Page(false, mine, loft != null && loft.places() >= Numbers.MAX_BODIES, loft == null ? Settings.FIRST : loft.settings, loft == null ? List.of(0, 0, 0, 0) : loft.seen(), loft == null ? List.of() : loft.orders().stream().map(Enum::ordinal).toList(), rows));
    }

    private static final int MOST_ROWS = 200;

    /** Asks somebody with a new nest box about sounds and flashes. */
    static void ask(ServerPlayer p, Loft loft) {
        loft.asking = true;
        send(p, new Page(true, true, false, loft.settings, List.of(0, 0, 0, 0), List.of(), List.of()));
    }

    private static void send(ServerPlayer p, CustomPacketPayload payload) {
        if (p.connection.hasChannel(payload.type())) PacketDistributor.sendToPlayer(p, payload);
    }

    static void payloads(net.neoforged.neoforge.network.registration.PayloadRegistrar net) {
        net.playToClient(Page.TYPE, Page.CODEC, (m, c) -> opens.accept(m));
        net.playToServer(Set.TYPE, Set.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p) Lofts.of(p.level().getServer()).set(p, m.settings);
        });
        net.playToServer(Send.TYPE, Send.CODEC, (m, c) -> {
            if (!(c.player() instanceof ServerPlayer p)) return;
            Lofts lofts = Lofts.of(p.level().getServer());
            if (m.up ? lofts.sendUp(p, m.bird) : lofts.callDown(p, m.bird)) open(p, p.getUUID());
        });
    }
}
