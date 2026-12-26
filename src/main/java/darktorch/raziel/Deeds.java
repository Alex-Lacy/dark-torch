package darktorch.raziel;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import darktorch.DarkTorchMod;
import darktorch.ModConfigs;
import darktorch.ModEntities;
import darktorch.endgame.Abaddon;
import darktorch.endgame.Endgame;
import darktorch.endgame.WatchingEye;
import darktorch.raziel.core.Seals;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * What the game itself knows to be true of a player, so it can't be argued with: a line to greet them with, the record that
 * goes with each question, and what the designer's list is judged by. Partly from Minecraft's own statistics, partly from
 * the {@link Annals}, which the mod writes as things happen: Minecraft credits a kill only to whoever landed the last blow.
 */
public final class Deeds {
    private Deeds() {}

    private static final int TICKS_A_DAY = 24000;

    /** Writes down what a player has done to, or suffered from, a creature: summoned, fought, died_to or slain. They needn't be online. */
    public static void note(ServerLevel level, UUID player, String deed, EntityType<?> thing) {
        Annals.of(level.getServer()).did(player, deed, id(thing));
    }

    private static String id(EntityType<?> thing) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(thing).toString();
    }

    /** A death counts as Abaddon's if it or one of its Watching Eyes struck the blow, or if whatever else did came while they were fighting it. */
    static void died(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Entity killer = event.getSource().getEntity();
        if (killer instanceof Abaddon || killer instanceof WatchingEye || !p.level().getEntities(Endgame.ABADDON.get(), a -> a.isAlive() && a.woundedBy(p.getUUID())).isEmpty())
            note(p.level(), p.getUUID(), "died_to", Endgame.ABADDON.get());
    }

    /** Their life as the designer's list asks about it. Read on the server's thread. */
    static Seals.Life life(ServerPlayer p) {
        Annals annals = Annals.of(p.level().getServer());
        return new Seals.Life() {
            @Override
            public int times(String deed, String thing) {
                int noted = annals.times(p.getUUID(), deed, thing);
                Identifier id = Identifier.parse(thing);
                // A floor by its key, such as darktorch:hod: whether they have stood on it.
                if (deed.equals("reached") && id.getNamespace().equals(DarkTorchMod.MODID)) return Math.max(noted, darktorch.abyss.YourBook.reached(p, id.getPath()) ? 1 : 0);
                if (deed.equals("carries")) return p.getInventory().hasAnyMatching(i -> BuiltInRegistries.ITEM.getKey(i.getItem()).equals(id)) ? 1 : 0;
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
                if (type == null) return noted;
                // Worlds older than the annals have only the statistics, and the advancement for beating Abaddon.
                boolean won = type == Endgame.ABADDON.get() && wonAgainstAbaddon(p);
                return switch (deed) {
                    case "slain" -> Math.max(noted, Math.max(p.getStats().getValue(Stats.ENTITY_KILLED.get(type)), won ? 1 : 0));
                    case "died_to" -> Math.max(noted, p.getStats().getValue(Stats.ENTITY_KILLED_BY.get(type)));
                    case "fought" -> Math.max(noted, won ? 1 : 0);
                    default -> noted;
                };
            }

            @Override
            public boolean broke(String seal) {
                return annals.broke(p.getUUID(), seal);
            }
        };
    }

    private static boolean wonAgainstAbaddon(ServerPlayer p) {
        var won = p.level().getServer().getAdvancements().get(DarkTorchMod.id("wheels_within_wheels"));
        return won != null && p.getAdvancements().getOrStartProgress(won).isDone();
    }

    private static int times(ServerPlayer p, String deed, EntityType<?> thing) {
        return life(p).times(deed, id(thing));
    }

    private static int slain(ServerPlayer p, EntityType<?> type) {
        return times(p, "slain", type);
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

    /** What the screen opens with. The first time someone finds him seated in the machine, he says who he is before he greets them. */
    static Component greeting(ServerPlayer p, Mode mode) {
        if (mode == Mode.MACHINE) return line("machine", p.getGameProfile().name());
        Annals annals = Annals.of(p.level().getServer());
        if (mode == Mode.ALONE || annals.times(p.getUUID(), "introduced", "raziel") > 0) return greeting(p);
        annals.did(p.getUUID(), "introduced", "raziel");
        return line("introduction").append("\n\n").append(greeting(p));
    }

    /** He speaks first: their name, and the most telling true thing they have done. Written lines, so it costs nothing and works while he sleeps. */
    static Component greeting(ServerPlayer p) {
        int fell = slain(p, Endgame.ABADDON.get()), died = times(p, "died_to", Endgame.ABADDON.get());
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
        count(s, "Called Abaddon down", times(p, "summoned", Endgame.ABADDON.get()));
        count(s, "Fights in which the asker wounded Abaddon", times(p, "fought", Endgame.ABADDON.get()));
        count(s, "Fights Abaddon lost in which the asker wounded it", slain(p, Endgame.ABADDON.get()));
        count(s, "Asker died fighting Abaddon", times(p, "died_to", Endgame.ABADDON.get()));
        count(s, "Watching Eyes slain by the asker", slain(p, Endgame.WATCHING_EYE.get()));
        count(s, "Asker killed by Watching Eyes", times(p, "died_to", Endgame.WATCHING_EYE.get()));
        count(s, "Dark creepers slain by the asker", slain(p, ModEntities.DARK_CREEPER.get()));
        count(s, "Abyssal creepers slain by the asker", slain(p, ModEntities.ABYSSAL_CREEPER.get()));
        count(s, "Asker's deaths of every kind", p.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)));
        s.append("Days of this world the asker has lived through: ").append(days(p)).append('\n');
        s.append("(Of Abaddon, fights from before this record was kept may be missing. Of every other creature only the last blow is recorded, so someone who fought beside others may have won without it showing here.)\n");
        s.append("Now: ").append(level.isThundering() ? "a thunderstorm" : level.isRaining() ? "rain" : "clear skies").append(level.isDarkOutside() ? ", night" : ", day")
                .append(", ").append(level.getServer().getPlayerCount()).append(" player(s) in the world, difficulty ").append(level.getDifficulty().getSerializedName()).append(".\n");
        return s.append(settings()).toString();
    }

    static String settings() {
        StringBuilder s = new StringBuilder("Settings of this world, true now:\n");
        settings(s, ModConfigs.SPEC.getValues(), ModConfigs.SPEC.getSpec());
        return s.toString().strip();
    }

    private static void count(StringBuilder s, String what, int n) {
        s.append(what).append(": ").append(n == 0 ? "never" : n + " time(s)").append('\n');
    }

    private static void settings(StringBuilder s, UnmodifiableConfig values, UnmodifiableConfig spec) {
        for (UnmodifiableConfig.Entry e : values.entrySet()) {
            // What the owner spends on Claude for the Eleventh is no fact of the world.
            if (e.getKey().matches("eleventh.*(Claude|Dollars|Model|PerHour).*")) continue;
            Object v = e.getRawValue(), rule = spec.valueMap().get(e.getKey());
            if (v instanceof UnmodifiableConfig inner && rule instanceof UnmodifiableConfig innerSpec) settings(s, inner, innerSpec);
            else if (v instanceof ModConfigSpec.ConfigValue<?> set && rule instanceof ModConfigSpec.ValueSpec r)
                s.append("  ").append(e.getKey()).append(" = ").append(set.get()).append("  (").append(String.join(" ", List.of(String.valueOf(r.getComment()).split("\n")))).append(")\n");
        }
    }
}
