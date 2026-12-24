package darktorch.raziel;

import darktorch.DarkTorchMod;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** What passes between a player's screen and the server. Nothing here says anything about the key, the budget or the settings. */
public final class Letters {
    private Letters() {}

    /** Longer than any answer the model has room to give. */
    private static final int LONGEST_ANSWER = 32000;
    private static final StreamCodec<ByteBuf, String> TEXT = ByteBufCodecs.stringUtf8(LONGEST_ANSWER);

    private static final StreamCodec<ByteBuf, List<String>> TEXTS = TEXT.apply(ByteBufCodecs.list());

    /** One question and its answer, with the pieces of the answer to colour. */
    public record Said(String question, String answer, List<String> marked) {
        static final StreamCodec<ByteBuf, Said> CODEC = StreamCodec.composite(TEXT, Said::question, TEXT, Said::answer, TEXTS, Said::marked, Said::new);
    }

    static List<Said> said(List<Keeper.Said> said) {
        return said.stream().map(s -> new Said(s.question(), s.answer(), s.marked())).toList();
    }

    /** A seal as this player sees it. Its name and who first broke it are blank until they have met it. */
    public record Seal(String id, String label, boolean great, boolean open, boolean canPlead, String first) {
        static final StreamCodec<ByteBuf, Seal> CODEC = StreamCodec.composite(TEXT, Seal::id, TEXT, Seal::label, ByteBufCodecs.BOOL, Seal::great, ByteBufCodecs.BOOL, Seal::open,
                ByteBufCodecs.BOOL, Seal::canPlead, TEXT, Seal::first, Seal::new);

        static Seal of(Keeper.Mark m) {
            return m.met() ? new Seal(m.seal().id(), m.seal().label(), m.seal().great(), m.open(), m.canPlead(), m.first()) : new Seal("", "", false, false, false, "");
        }

        public boolean met() {
            return !id.isEmpty();
        }
    }

    /** How things stand for this player: is he asleep, must they accept the notice, today's questions and pleas, seconds until the next, the seals. */
    public record View(boolean asleep, boolean notice, int left, int pleas, int waitSeconds, List<Seal> seals) {
        static final StreamCodec<ByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, View::asleep, ByteBufCodecs.BOOL, View::notice,
                ByteBufCodecs.VAR_INT, View::left, ByteBufCodecs.VAR_INT, View::pleas, ByteBufCodecs.VAR_INT, View::waitSeconds, Seal.CODEC.apply(ByteBufCodecs.list()), View::seals, View::new);

        static View of(Keeper k, ServerPlayer p, Mode mode) {
            return new View(k.sleep(p) != Keeper.Sleep.AWAKE, k.owesNotice(p), Math.max(0, RazielConfig.QUESTIONS_A_DAY.get() - k.marks(p).asked()),
                    Math.max(0, RazielConfig.PLEAS_A_DAY.get() - k.marks(p).pleas()), k.waitSeconds(p), mode == Mode.MACHINE ? List.of() : k.seals(p).stream().map(Seal::of).toList());
        }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> named(String name) {
        return new CustomPacketPayload.Type<>(DarkTorchMod.id("raziel_" + name));
    }

    // ---- To the player ----

    public record Open(BlockPos book, Mode mode, Component greeting, List<Said> said, boolean thinking, View view) implements CustomPacketPayload {
        public static final Type<Open> TYPE = named("open");
        static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Open::book, Mode.CODEC, Open::mode, ComponentSerialization.STREAM_CODEC, Open::greeting,
                Said.CODEC.apply(ByteBufCodecs.list()), Open::said, ByteBufCodecs.BOOL, Open::thinking, View.CODEC, Open::view, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    /** {@code outcome} is one of Keeper.Outcome in small letters: "answer", or the name of one of his short lines ("raziel.outcome.x"). */
    public record Reply(String outcome, String title, String text, List<String> marked, View view) implements CustomPacketPayload {
        public static final Type<Reply> TYPE = named("reply");
        static final StreamCodec<RegistryFriendlyByteBuf, Reply> CODEC = StreamCodec.composite(TEXT, Reply::outcome, TEXT, Reply::title, TEXT, Reply::text, TEXTS, Reply::marked, View.CODEC, Reply::view, Reply::new);

        @Override
        public Type<Reply> type() {
            return TYPE;
        }
    }

    // ---- From the player ----

    public record Ask(BlockPos book, String text) implements CustomPacketPayload {
        public static final Type<Ask> TYPE = named("ask");
        static final StreamCodec<RegistryFriendlyByteBuf, Ask> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ask::book, ByteBufCodecs.stringUtf8(Keeper.LONGEST_QUESTION), Ask::text, Ask::new);

        @Override
        public Type<Ask> type() {
            return TYPE;
        }
    }

    public record Plead(BlockPos book, String seal, String text) implements CustomPacketPayload {
        public static final Type<Plead> TYPE = named("plead");
        static final StreamCodec<RegistryFriendlyByteBuf, Plead> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Plead::book, ByteBufCodecs.stringUtf8(64), Plead::seal,
                ByteBufCodecs.stringUtf8(Keeper.LONGEST_QUESTION), Plead::text, Plead::new);

        @Override
        public Type<Plead> type() {
            return TYPE;
        }
    }

    public record Accept(BlockPos book) implements CustomPacketPayload {
        public static final Type<Accept> TYPE = named("accept");
        static final StreamCodec<RegistryFriendlyByteBuf, Accept> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Accept::book, Accept::new);

        @Override
        public Type<Accept> type() {
            return TYPE;
        }
    }

    public record Close(BlockPos book) implements CustomPacketPayload {
        public static final Type<Close> TYPE = named("close");
        static final StreamCodec<RegistryFriendlyByteBuf, Close> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Close::book, Close::new);

        @Override
        public Type<Close> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        // Optional, so a player without the Book in their version can still join (they just can't open it).
        PayloadRegistrar r = event.registrar("raziel4").optional();
        r.playToClient(Open.TYPE, Open.CODEC);
        r.playToClient(Reply.TYPE, Reply.CODEC);
        r.playToServer(Ask.TYPE, Ask.CODEC, (m, c) -> hearing(c, m.book, (k, p, b) -> {
            Mode mode = b.answers(p);
            k.ask(p, m.text, mode, a -> reply(k, p, b, mode, a));
        }));
        r.playToServer(Plead.TYPE, Plead.CODEC, (m, c) -> hearing(c, m.book, (k, p, b) -> {
            Mode mode = b.answers(p);
            k.plead(p, m.seal, m.text, mode, a -> {
                if (a.outcome() == Keeper.Outcome.OPENED) b.sealBreaks();
                reply(k, p, b, mode, a);
            });
        }));
        r.playToServer(Accept.TYPE, Accept.CODEC, (m, c) -> hearing(c, m.book, (k, p, b) -> k.accept(p)));
        r.playToServer(Close.TYPE, Close.CODEC, (m, c) -> hearing(c, m.book, (k, p, b) -> b.leave(p)));
    }

    /**
     * What to call an outcome on the screen or in chat, which the machine words its own way.
     *
     * @param title    the page it fell open at, or the seal that opened, for an outcome that says so in its own line
     * @param seconds  how long to wait, for the rest
     */
    public static MutableComponent words(String outcome, Mode mode, String title, int seconds) {
        return words(outcome, mode, NAMED.contains(outcome) ? title : seconds);
    }

    private static final Set<String> NAMED = Set.of("opened", "fell_open", "no_marks");


    private static MutableComponent words(String outcome, Mode mode, Object arg) {
        String plain = "raziel.outcome." + outcome;
        return Component.translatable(mode == Mode.MACHINE && MACHINE_WORDS.contains(outcome) ? plain + ".machine" : plain, arg);
    }

    private static final Set<String> MACHINE_WORDS = Set.of("fell_open", "blank_leaf", "no_marks", "declined", "wait", "busy", "hello", "who", "help", "thanks");

    private static void reply(Keeper k, ServerPlayer p, Desk b, Mode asked, Keeper.Reply a) {
        // They may have died, or left and come back, while he was thinking. If they now face the other, it isn't its answer to give.
        ServerPlayer now = p.level().getServer().getPlayerList().getPlayer(p.getUUID());
        if (now != null && asked == b.answers(now) && now.connection.hasChannel(Reply.TYPE)) PacketDistributor.sendToPlayer(now, new Reply(a.outcome().name().toLowerCase(java.util.Locale.ROOT), a.title(), a.text(), a.marked(), View.of(k, now, asked)));
    }

    private interface Heard {
        void by(Keeper keeper, ServerPlayer player, Desk book);
    }

    /** Only from someone with that Book open and beside it. */
    private static void hearing(IPayloadContext c, BlockPos at, Heard then) {
        ServerPlayer p = (ServerPlayer) c.player();
        Keeper k = Keeper.current();
        if (k != null && p.level().isLoaded(at) && p.level().getBlockEntity(at) instanceof Desk b && b.hears(p)) then.by(k, p, b);
    }
}
