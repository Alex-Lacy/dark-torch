package darktorch.abyss;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/**
 * What's said in Da'at goes nowhere: only whoever said it sees it. And now and then something they once typed comes back to them there
 * (bosses/daat-hearsay.md): most often hung in the dark ahead of them, letter by letter, and otherwise as a line in chat with nobody's name to it.
 * Nothing explains it. A player's lines are kept with that player, a few of them, and never logged, or shown or told to anybody else.
 */
public final class Hearsay {
    private Hearsay() {}

    private static final String LAST = "darktorch_hearsay_at";

    private static final Codec<HearsayRules.Line> LINE = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("text").forGetter(HearsayRules.Line::text), Codec.LONG.fieldOf("when").forGetter(HearsayRules.Line::when),
            Codec.BOOL.optionalFieldOf("below", false).forGetter(HearsayRules.Line::below), Codec.BOOL.optionalFieldOf("shown", false).forGetter(HearsayRules.Line::shown), Codec.BOOL.optionalFieldOf("whispered", false).forGetter(HearsayRules.Line::whispered)).apply(i, HearsayRules.Line::new));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** Never synced: it's nobody's business but the server's. */
    private static final Supplier<AttachmentType<List<HearsayRules.Line>>> LINES = ATTACHMENTS.register("hearsay", () -> AttachmentType.<List<HearsayRules.Line>>builder(() -> List.of())
            .serialize(LINE.listOf().fieldOf("lines"), l -> !l.isEmpty()).copyOnDeath().build());

    /** When each player's visit began, and when they were last seen on it. */
    private record Visit(long since, long seen) {}

    private static final Map<UUID, Visit> HERE = new HashMap<>();

    static void register(IEventBus modBus, IEventBus game) {
        ATTACHMENTS.register(modBus);
        game.addListener(EventPriority.HIGHEST, Hearsay::said);
        game.addListener(EventPriority.HIGHEST, Hearsay::whispered);
        // Last, and only if nobody has stopped it: what a muted player tried to say isn't kept.
        game.addListener(EventPriority.LOWEST, Hearsay::heardAbove);
        game.addListener(EventPriority.LOWEST, Hearsay::whisperedAbove);
        game.addListener(Hearsay::tick);
        game.addListener(Hearsay::left);
        game.addListener(Hearsay::started);
    }

    private static boolean under(ServerPlayer p) {
        return p.level().dimension() == Abyss.LEVEL && AbyssRules.slab(p) == AbyssMap.DAAT;
    }

    private static void keep(ServerPlayer p, String line, boolean whisper) {
        if (!ModConfigs.HEARSAY.getAsBoolean() || whisper && !ModConfigs.HEARSAY_WHISPERS.getAsBoolean()) return;
        List<HearsayRules.Line> had = p.getData(LINES), now = HearsayRules.keep(had, new HearsayRules.Line(line, System.currentTimeMillis(), under(p), false, whisper), p.getRandom()::nextDouble);
        if (now != had) p.setData(LINES, now);
    }

    private static void said(ServerChatEvent event) {
        ServerPlayer p = event.getPlayer();
        if (!under(p)) return;
        keep(p, event.getRawText(), false);
        event.setCanceled(true);
        p.sendSystemMessage(Component.literal(event.getRawText()));
        darktorch.fight.FaceOfTheDeep.hears(p, event.getRawText());
        if (Faces.known(p) && p.getY() < Daat.DEEP_Y + 6) p.sendSystemMessage(echo(event.getRawText()));
    }

    public static Component echo(String line) {
        return Component.literal(line).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC);
    }

    private static void heardAbove(ServerChatEvent event) {
        if (!under(event.getPlayer())) keep(event.getPlayer(), event.getRawText(), false);
    }

    /** Whether a command, or one that it runs, says something to somebody; and, if it's a whisper, what. */
    public record Said(boolean speaks, @Nullable String whisper) {}

    public static Said spoken(ParseResults<CommandSourceStack> typed) {
        boolean speaks = false, whispers = false;
        String words = null;
        // "tell" goes on as "msg", and "execute ... run" as whatever comes after it.
        for (var c = typed.getContext(); c != null; c = c.getChild()) for (var n : c.getNodes()) {
            if (n.getNode() instanceof LiteralCommandNode<?> l) {
                speaks |= HearsayRules.speaks(l.getName());
                whispers |= HearsayRules.whispers(l.getName());
            } else if (whispers && n.getNode().getName().equals("message")) words = n.getRange().get(typed.getReader().getString());
        }
        return new Said(speaks, typed.getExceptions().isEmpty() ? words : null);
    }

    /** Whispers don't leave Da'at either. Nothing says so. */
    private static void whispered(CommandEvent event) {
        if (!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer p) || !under(p)) return;
        Said s = spoken(event.getParseResults());
        if (s.whisper != null) keep(p, s.whisper, true);
        if (s.speaks) event.setCanceled(true);
    }

    private static void whisperedAbove(CommandEvent event) {
        if (!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer p) || under(p)) return;
        Said s = spoken(event.getParseResults());
        if (s.whisper != null) keep(p, s.whisper, true);
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !under(p) || !ModConfigs.HEARSAY.getAsBoolean()) return;
        long now = p.level().getGameTime();
        Visit v = HERE.get(p.getUUID());
        v = new Visit(v == null || now - v.seen > 200 || now < v.seen ? now : v.since, now);
        HERE.put(p.getUUID(), v);
        long last = p.getPersistentData().getLongOr(LAST, Long.MIN_VALUE / 2);
        if (now - v.since < HearsayRules.FIRST || now >= last && now - last < HearsayRules.EVERY || darktorch.fight.FaceOfTheDeep.hushes(p)) return;
        p.getPersistentData().putLong(LAST, now);
        if (p.getRandom().nextDouble() < HearsayRules.HAPPENS) comes(p);
    }

    /** One of their own lines comes back. False if they have none that can. */
    static boolean comes(ServerPlayer p) {
        List<HearsayRules.Line> all = p.getData(LINES);
        // Whoever runs the server has said whispers aren't to be kept, so any from before go.
        if (!ModConfigs.HEARSAY_WHISPERS.getAsBoolean() && all.stream().anyMatch(HearsayRules.Line::whispered)) p.setData(LINES, all = all.stream().filter(l -> !l.whispered()).toList());
        long now = System.currentTimeMillis();
        int which = HearsayRules.next(all, now, p.getRandom()::nextDouble);
        if (which < 0) return false;
        p.setData(LINES, HearsayRules.shown(all, which, now));
        String line = all.get(which).text();
        if (p.getRandom().nextDouble() < HearsayRules.IN_CHAT || !p.connection.hasChannel(Heard.TYPE)) p.sendSystemMessage(echo(line));
        else hangs(p, line, p.getRandom().nextDouble());
        return true;
    }

    /** Hangs a line in the air for one player, who finds the place for it. */
    static void hangs(ServerPlayer p, String line, double roll) {
        if (p.connection.hasChannel(Heard.TYPE)) PacketDistributor.sendToPlayer(p, new Heard(line, (float) roll));
    }

    private static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        HERE.remove(event.getEntity().getUUID());
    }

    /** A line to hang, and a throw of the dice for how far off. */
    public record Heard(String line, float roll) implements CustomPacketPayload {
        static final Type<Heard> TYPE = new Type<>(DarkTorchMod.id("hearsay"));
        static final StreamCodec<RegistryFriendlyByteBuf, Heard> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Heard::line, ByteBufCodecs.FLOAT, Heard::roll, Heard::new);

        @Override
        public Type<Heard> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static java.util.function.Consumer<Heard> heard = h -> {};

    // ---- What was kept before ----

    /** Until 31 December 2026 everybody's lines went into one list with nobody's names, which could come up for anybody. It's emptied. */
    private static final class Old extends SavedData {
        static final SavedDataType<Old> TYPE = new SavedDataType<>(DarkTorchMod.id("unheard"), () -> new Old(List.of()), Codec.STRING.listOf().xmap(Old::new, o -> o.lines));
        private List<String> lines;

        Old(List<String> lines) {
            this.lines = lines;
        }
    }

    private static void started(ServerStartedEvent event) {
        HERE.clear();
        Old old = event.getServer().overworld().getDataStorage().get(Old.TYPE);
        if (old == null || old.lines.isEmpty()) return;
        old.lines = List.of();
        old.setDirty();
    }
}
