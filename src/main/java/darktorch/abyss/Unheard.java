package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What's said in Da'at goes nowhere: only whoever said it sees it. Now and then a line somebody said once comes up out of it, and nothing says whose. */
final class Unheard extends SavedData {
    private static final int KEEPS = 300;
    /** Between one line coming up and the next, at the least, and how much longer it can be, in ticks. In the middle depth it's half. */
    private static final int LEAST = 1200, MORE = 2400;
    private static final String NEXT = "darktorch_echo_at";
    private static final Set<String> WHISPERS = Set.of("msg", "tell", "w", "teammsg", "tm", "me", "say");
    private static final SavedDataType<Unheard> TYPE = new SavedDataType<>(DarkTorchMod.id("unheard"), () -> new Unheard(List.of()), Codec.STRING.listOf().xmap(Unheard::new, u -> List.copyOf(u.lines)));

    private final List<String> lines;

    private Unheard(List<String> lines) {
        this.lines = new ArrayList<>(lines);
    }

    static void register(IEventBus game) {
        game.addListener(EventPriority.HIGHEST, Unheard::said);
        game.addListener(Unheard::whispered);
        game.addListener(Unheard::tick);
    }

    private static Unheard of(ServerPlayer p) {
        return p.level().getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static boolean under(ServerPlayer p) {
        return p.level().dimension() == Abyss.LEVEL && AbyssRules.slab(p) == AbyssMap.DAAT;
    }

    void keep(String line, RandomSource random) {
        if (line.isBlank()) return;
        if (lines.size() >= KEEPS) lines.remove(random.nextInt(lines.size() / 2));
        lines.add(line);
        setDirty();
    }

    private static void said(ServerChatEvent event) {
        ServerPlayer p = event.getPlayer();
        of(p).keep(event.getRawText(), p.getRandom());
        if (!under(p)) return;
        event.setCanceled(true);
        p.sendSystemMessage(Component.literal(event.getRawText()));
        darktorch.fight.FaceOfTheDeep.hears(p, event.getRawText());
        if (Faces.known(p) && p.getY() < Daat.DEEP_Y + 6) p.sendSystemMessage(echo(event.getRawText()));
    }

    private static Component echo(String line) {
        return Component.literal(line).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC);
    }

    /** Whispers don't arrive either. Nothing says so. They aren't kept. */
    private static void whispered(CommandEvent event) {
        if (!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer p) || !under(p)) return;
        String line = event.getParseResults().getReader().getString().replaceFirst("^/", "");
        if (WHISPERS.contains(line.split(" ", 2)[0])) event.setCanceled(true);
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !under(p)) return;
        long now = p.level().getGameTime(), at = p.getPersistentData().getLongOr(NEXT, 0);
        int depth = (int) ((Slabs.LAND_MAX_Y - p.getY()) / 200), half = depth == 1 ? 2 : 1;
        if (at > now || darktorch.fight.FaceOfTheDeep.hushes(p)) return;
        p.getPersistentData().putLong(NEXT, now + (LEAST + p.getRandom().nextInt(MORE)) / half);
        // Not as you come in.
        List<String> all = of(p).lines;
        if (at == 0 || now - at > 100 || all.isEmpty()) return;
        p.sendSystemMessage(echo(all.get(p.getRandom().nextInt(all.size()))));
    }
}
