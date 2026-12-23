package darktorch.raziel;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import darktorch.ModEntities;
import darktorch.endgame.Endgame;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * What the game itself knows to be true of a player, from Minecraft's own statistics, so it can't be argued with: a line
 * to greet them with, and the record that goes with each question.
 */
final class Deeds {
    private Deeds() {}

    private static final int TICKS_A_DAY = 24000;

    /** Last blows struck by this player. Minecraft credits only the one who lands it. */
    private static int slain(ServerPlayer p, EntityType<?> type) {
        return p.getStats().getValue(Stats.ENTITY_KILLED.get(type));
    }

    private static int slainBy(ServerPlayer p, EntityType<?> type) {
        return p.getStats().getValue(Stats.ENTITY_KILLED_BY.get(type));
    }

    /** Whether they were among those who hurt Abaddon in a fight it lost, by whoever's hand it fell. Its advancement remembers. */
    static boolean beatAbaddon(ServerPlayer p) {
        var won = p.level().getServer().getAdvancements().get(DarkTorchMod.id("wheels_within_wheels"));
        return slain(p, Endgame.ABADDON.get()) > 0 || won != null && p.getAdvancements().getOrStartProgress(won).isDone();
    }

    private static int days(ServerPlayer p) {
        return p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / TICKS_A_DAY;
    }

    private static MutableComponent line(String key, Object... with) {
        return Component.translatable("raziel.greet." + key, with);
    }

    private static Component times(int n) {
        return n == 1 ? line("once") : n == 2 ? line("twice") : line("times", n);
    }

    /** He speaks first: their name, and the most telling true thing they have done. Written lines, so it costs nothing and works while he sleeps. */
    static Component greeting(ServerPlayer p) {
        int fell = slain(p, Endgame.ABADDON.get()), died = slainBy(p, Endgame.ABADDON.get());
        int eyes = slain(p, Endgame.WATCHING_EYE.get());
        int dark = slain(p, ModEntities.DARK_CREEPER.get()) + slain(p, ModEntities.ABYSSAL_CREEPER.get());
        int deaths = p.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)), days = days(p);
        Component deed = fell > 0 && died > 0 ? line("fell_and_died", times(fell), times(died))
                : fell > 0 ? line("fell", times(fell))
                : died > 0 ? line("died", times(died))
                : eyes > 0 ? line("eyes", eyes)
                : dark > 0 ? line("dark", dark)
                : deaths > 0 ? line("deaths", times(deaths))
                : days > 0 ? line("days", days)
                : line("new");
        return line("frame", p.getGameProfile().name(), deed);
    }

    /** The record that goes with a question, in plain lines. */
    static String record(ServerPlayer p) {
        ServerLevel level = p.level();
        StringBuilder s = new StringBuilder();
        s.append("The asker's name is \"").append(p.getGameProfile().name().replaceAll("[^A-Za-z0-9_ .-]", "")).append("\".\n");
        count(s, "Abaddon, last blow struck by the asker", slain(p, Endgame.ABADDON.get()));
        s.append("Was among those who beat Abaddon: ").append(beatAbaddon(p) ? "yes" : "no record of it").append('\n');
        count(s, "Asker killed by Abaddon", slainBy(p, Endgame.ABADDON.get()));
        count(s, "Watching Eyes slain by the asker", slain(p, Endgame.WATCHING_EYE.get()));
        count(s, "Asker killed by Watching Eyes", slainBy(p, Endgame.WATCHING_EYE.get()));
        count(s, "Dark creepers slain by the asker", slain(p, ModEntities.DARK_CREEPER.get()));
        count(s, "Abyssal creepers slain by the asker", slain(p, ModEntities.ABYSSAL_CREEPER.get()));
        count(s, "Asker's deaths of every kind", p.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)));
        s.append("Days of this world the asker has lived through: ").append(days(p)).append('\n');
        s.append("(For every other creature only the last blow is recorded, so someone who fought beside others may have won without it showing here. Say so before you doubt them.)\n");
        s.append("Now: ").append(level.isThundering() ? "a thunderstorm" : level.isRaining() ? "rain" : "clear skies").append(level.isDarkOutside() ? ", night" : ", day")
                .append(", ").append(level.getServer().getPlayerCount()).append(" player(s) in the world, difficulty ").append(level.getDifficulty().getSerializedName()).append(".\n");
        s.append("Settings of this world, true now:\n");
        settings(s, ModConfigs.SPEC.getValues(), ModConfigs.SPEC.getSpec());
        return s.toString().strip();
    }

    private static void count(StringBuilder s, String what, int n) {
        s.append(what).append(": ").append(n == 0 ? "never" : n + " time(s)").append('\n');
    }

    private static void settings(StringBuilder s, UnmodifiableConfig values, UnmodifiableConfig spec) {
        for (UnmodifiableConfig.Entry e : values.entrySet()) {
            Object v = e.getRawValue(), rule = spec.valueMap().get(e.getKey());
            if (v instanceof UnmodifiableConfig inner && rule instanceof UnmodifiableConfig innerSpec) settings(s, inner, innerSpec);
            else if (v instanceof ModConfigSpec.ConfigValue<?> set && rule instanceof ModConfigSpec.ValueSpec r)
                s.append("  ").append(e.getKey()).append(" = ").append(set.get()).append("  (").append(String.join(" ", List.of(String.valueOf(r.getComment()).split("\n")))).append(")\n");
        }
    }
}
