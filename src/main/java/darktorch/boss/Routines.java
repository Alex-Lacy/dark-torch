package darktorch.boss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How bosses choose their moves, as data: each boss has a file of numbers in {@code data/darktorch/boss_routines/<boss>.json}
 * (weights, chances and switches) that Balance can change without touching code. A boss asks for a number by name with a
 * default; the file, when it has that name, wins. A switch is a number too: 0 turns a variant off.
 */
public final class Routines {
    private Routines() {}

    private static final Codec<Map<String, Double>> NUMBERS = Codec.unboundedMap(Codec.STRING, Codec.DOUBLE);
    private static volatile Map<Identifier, Map<String, Double>> loaded = Map.of();
    private static boolean registered;

    /** Safe to call from every boss's own registration: it registers once. */
    public static synchronized void register() {
        if (registered) return;
        registered = true;
        NeoForge.EVENT_BUS.addListener((AddServerReloadListenersEvent e) -> e.addListener(DarkTorchMod.id("boss_routines"), new Listener()));
    }

    /** A boss's number by name, or the default when its file doesn't say. */
    public static double get(String boss, String key, double fallback) {
        Map<String, Double> numbers = loaded.get(DarkTorchMod.id(boss));
        if (numbers == null) return fallback;
        Double v = numbers.get(key);
        return v == null ? fallback : v;
    }

    /**
     * A boss's number in a mood: "mood.key" when its file has it, else the plain "key", else the default. So each mood
     * is a weight set laid over the plain one, and a mood names only what it changes.
     */
    public static double get(String boss, String mood, String key, double fallback) {
        if (mood != null) {
            Map<String, Double> numbers = loaded.get(DarkTorchMod.id(boss));
            Double v = numbers == null ? null : numbers.get(mood + "." + key);
            if (v != null) return v;
        }
        return get(boss, key, fallback);
    }

    /** A variant's switch: on unless the file sets it to 0. */
    public static boolean on(String boss, String variant) {
        return get(boss, "variant." + variant, 1) > 0;
    }

    /** True with the named chance (0 to 1). */
    public static boolean chance(String boss, String key, double fallback, RandomSource random) {
        return random.nextDouble() < get(boss, key, fallback);
    }

    /** For tests: set a boss's numbers outright, or clear them with null. */
    public static void override(String boss, Map<String, Double> numbers) {
        Map<Identifier, Map<String, Double>> next = new HashMap<>(loaded);
        if (numbers == null) next.remove(DarkTorchMod.id(boss));
        else next.put(DarkTorchMod.id(boss), Map.copyOf(numbers));
        loaded = Map.copyOf(next);
    }

    private static final class Listener extends SimpleJsonResourceReloadListener<Map<String, Double>> {
        Listener() { super(NUMBERS, FileToIdConverter.json("boss_routines")); }

        @Override
        protected void apply(Map<Identifier, Map<String, Double>> files, ResourceManager manager, ProfilerFiller profiler) {
            loaded = Map.copyOf(files);
        }
    }

    /**
     * One choice: moves, each with a weight that the situation has already shaped. Picks one at random by weight, so a
     * likelier move is not a certain one. Moves with no weight are left out.
     */
    public static final class Choice<T> {
        private final Map<T, Double> weights = new LinkedHashMap<>();

        public Choice<T> add(T move, double weight) {
            if (weight > 0) weights.merge(move, weight, Double::sum);
            return this;
        }

        /** Scales one move's weight, if it is in. */
        public Choice<T> scale(T move, double by) {
            weights.computeIfPresent(move, (k, w) -> w * by);
            return this;
        }

        public boolean isEmpty() { return weights.isEmpty(); }

        public List<T> moves() { return new ArrayList<>(weights.keySet()); }

        public double weight(T move) { return weights.getOrDefault(move, 0.0); }

        /** A move at random by weight, or the fallback when nothing is in. */
        public T pick(RandomSource random, T fallback) {
            double total = 0;
            for (double w : weights.values()) total += w;
            if (total <= 0) return fallback;
            double r = random.nextDouble() * total;
            for (Map.Entry<T, Double> e : weights.entrySet()) {
                r -= e.getValue();
                if (r < 0) return e.getKey();
            }
            return fallback;
        }
    }

    /**
     * What a fight remembers for its routine: the moves the player has met in their plain form (a variant waits for
     * that), the last moves used (none three times running), and whether the last one landed.
     */
    public static final class Memory<T> {
        private final java.util.Set<T> met = new java.util.HashSet<>();
        private final java.util.ArrayDeque<T> last = new java.util.ArrayDeque<>();
        private boolean lastHit = true;

        public void used(T move, boolean plain) {
            if (plain) met.add(move);
            last.addFirst(move);
            while (last.size() > 2) last.removeLast();
        }

        public void landed(boolean hit) { lastHit = hit; }

        public boolean met(T move) { return met.contains(move); }

        /** True when the last two moves were both this one. */
        public boolean twice(T move) {
            return last.size() == 2 && last.stream().allMatch(move::equals);
        }

        public T previous() { return last.peekFirst(); }

        public boolean lastHit() { return lastHit; }

        /** The usual weighing of what just happened: never three times running, and a move that just missed is less likely. */
        public void weigh(Choice<T> choice, String boss, T exceptFromMissing) {
            for (T move : choice.moves()) {
                if (twice(move)) choice.scale(move, 0);
                else if (move.equals(previous()) && !lastHit && !move.equals(exceptFromMissing)) choice.scale(move, get(boss, "missed", 0.6));
            }
        }
    }

    /** The baseline player's armour for a string's damage budget: full netherite, Protection IV on every piece. */
    public static final float BASE_ARMOR = 20, BASE_TOUGHNESS = 12, BASE_PROTECTION = 16;
    /** No string may take more than this many hearts from the baseline player. */
    public static final float STRING_BUDGET_HEARTS = 8;
    /** A follow-up deals no more than this share of the strike that opened its string. */
    public static final float FOLLOW_UP_SHARE = 2f / 3 + 0.01f;

    /** Hearts the baseline player loses to a string of strikes. */
    public static float heartsLost(net.minecraft.world.entity.LivingEntity victim, net.minecraft.world.damagesource.DamageSource source, float... strikes) {
        float lost = 0;
        for (float d : strikes) {
            float after = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(victim, d, source, BASE_ARMOR, BASE_TOUGHNESS);
            lost += net.minecraft.world.damagesource.CombatRules.getDamageAfterMagicAbsorb(after, BASE_PROTECTION);
        }
        return lost / 2;
    }
}
