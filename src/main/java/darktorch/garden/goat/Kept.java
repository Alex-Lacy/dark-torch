package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * What a goats' owner carries about with them: the troubles waiting to be licked off (goat concept, section 4), which of their goats have
 * already licked since they last came home, and the colours read from their skin. Saved with the player, and kept through death.
 *
 * @param licked the goats that have licked since the last homecoming; true once the owner has been away since, so that coming home clears it
 */
public record Kept(List<Trouble> waiting, Map<UUID, Boolean> licked, List<Integer> colours) {
    static final Kept NONE = new Kept(List.of(), Map.of(), List.of());

    /** One bad thing that happened: whether it killed them, the health it left them, the game time, and whether it was far from their goats' post. */
    public record Trouble(Mark mark, boolean died, float left, long when, boolean far) {
        static final Codec<Trouble> CODEC = RecordCodecBuilder.create(i -> i.group(Mark.CODEC.fieldOf("mark").forGetter(Trouble::mark), Codec.BOOL.optionalFieldOf("died", false).forGetter(Trouble::died),
                Codec.FLOAT.optionalFieldOf("left", 0f).forGetter(Trouble::left), Codec.LONG.optionalFieldOf("when", 0L).forGetter(Trouble::when), Codec.BOOL.optionalFieldOf("far", false).forGetter(Trouble::far)).apply(i, Trouble::new));
        /** The worst first: what killed them, then what left them least, then the latest. */
        static final Comparator<Trouble> WORST = Comparator.comparing((Trouble t) -> !t.died).thenComparingDouble(t -> t.left).thenComparing(Comparator.comparingLong(Trouble::when).reversed());
    }

    static final MapCodec<Kept> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Trouble.CODEC.listOf().optionalFieldOf("waiting", List.of()).forGetter(Kept::waiting),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.BOOL).optionalFieldOf("licked", Map.of()).forGetter(Kept::licked), Codec.INT.listOf().optionalFieldOf("colours", List.of()).forGetter(Kept::colours)).apply(i, Kept::new));

    static Kept of(ServerPlayer p) {
        return p.getData(GoatGames.KEPT);
    }

    /** Each mark waits once at most, and it's the worse of the two that's remembered. If either was far away, so was that. */
    static void waits(ServerPlayer p, Trouble t) {
        Kept k = of(p);
        List<Trouble> all = new ArrayList<>(k.waiting);
        for (int n = 0; n < all.size(); n++) if (all.get(n).mark == t.mark) {
            Trouble was = all.remove(n), worse = Trouble.WORST.compare(t, was) < 0 ? t : was;
            t = new Trouble(worse.mark, worse.died, worse.left, worse.when, was.far || t.far);
            if (t.equals(was)) return;
            break;
        }
        all.add(t);
        p.setData(GoatGames.KEPT, new Kept(List.copyOf(all), k.licked, k.colours));
    }

    static void taken(ServerPlayer p, Mark mark) {
        Kept k = of(p);
        p.setData(GoatGames.KEPT, new Kept(k.waiting.stream().filter(t -> t.mark != mark).toList(), k.licked, k.colours));
    }

    static boolean waits(ServerPlayer p, Mark mark) {
        return of(p).waiting.stream().anyMatch(t -> t.mark == mark);
    }

    /** Whether the trouble of this mark that's waiting befell them a long way from the post. */
    static boolean far(ServerPlayer p, Mark mark) {
        return of(p).waiting.stream().anyMatch(t -> t.mark == mark && t.far);
    }

    static List<Mark> marks(ServerPlayer p) {
        return of(p).waiting.stream().sorted(Trouble.WORST).map(Trouble::mark).toList();
    }

    /** Sets how a goat stands with its owner: null when it may lick again. */
    static void licked(ServerPlayer p, UUID goat, @Nullable Boolean away) {
        Kept k = of(p);
        if (java.util.Objects.equals(k.licked.get(goat), away)) return;
        Map<UUID, Boolean> all = new HashMap<>(k.licked);
        if (away == null) all.remove(goat);
        else all.put(goat, away);
        p.setData(GoatGames.KEPT, new Kept(k.waiting, Map.copyOf(all), k.colours));
    }

    static void coloured(ServerPlayer p, List<Integer> colours) {
        Kept k = of(p);
        p.setData(GoatGames.KEPT, new Kept(k.waiting, k.licked, List.copyOf(colours)));
    }
}
