package darktorch.garden.yard.client;

import darktorch.garden.yard.Raising.Tally;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import org.jspecify.annotations.Nullable;

/** One of the five smocks, or of the five small trims a carver hands down, as it hangs on a child of any build. The parts are named in {@code tools/creatures/garden_yard_child.py}. */
final class Dressed {
    private static final Map<Tally, String[]> SMOCKS = new EnumMap<>(Map.of(
            Tally.AIR, new String[] {"smock_flyer", "core", "back", "fill", "side_", "gore_", "inner_", "tip_"},
            Tally.WATER, new String[] {"smock_pond", "core", "side_"},
            Tally.GAMES, new String[] {"smock_player", "core", "thigh_", "tails", "end_long", "end_short"},
            Tally.COMPANY, new String[] {"smock_minder", "core", "side_", "bow_"},
            Tally.AWAY, new String[] {"smock_traveller", "core", "side_", "roll", "end_"}));
    private static final Map<Tally, String[]> TRIMS = new EnumMap<>(Map.of(
            Tally.AIR, new String[] {"trim_cuffs", "_"}, Tally.WATER, new String[] {"trim_ripple", "core", "side_"}, Tally.GAMES, new String[] {"trim_sash", "core", "tail"},
            Tally.COMPANY, new String[] {"trim_pocket", ""}, Tally.AWAY, new String[] {"trim_bedroll", ""}));

    private record Piece(ModelPart part, Follows how, int side) {}

    /** What it's moved with as she's built broader or slighter. What hangs in her chest or hips needs nothing. */
    private enum Follows {NOTHING, HIPS, CHEST, LEGS}

    private final List<Piece> pieces = new ArrayList<>();

    private Dressed() {}

    /** Those the model has: an artist's new one may be without a part, or have another. */
    static Map<Tally, Dressed> of(Function<String, @Nullable ModelPart> named, boolean smocks) {
        Map<Tally, Dressed> all = new EnumMap<>(Tally.class);
        (smocks ? SMOCKS : TRIMS).forEach((t, names) -> {
            Dressed d = new Dressed();
            for (int i = 1; i < names.length; i++) {
                String n = names[i].isEmpty() ? names[0] : names[i].equals("_") ? names[0] + "_" : names[0] + "_" + names[i];
                if (!n.endsWith("_")) d.adds(named.apply(n), n, names[0].endsWith("pocket") ? -1 : 1);
                else {
                    d.adds(named.apply(n + "left"), n, 1);
                    d.adds(named.apply(n + "right"), n, -1);
                }
            }
            if (!d.pieces.isEmpty()) all.put(t, d);
        });
        return all;
    }

    private void adds(@Nullable ModelPart part, String name, int side) {
        if (part != null) pieces.add(new Piece(part, how(name), side));
    }

    private static Follows how(String name) {
        return switch (name) {
            case "smock_flyer_side_", "smock_pond_side_", "smock_minder_side_", "smock_minder_bow_", "trim_ripple_side_", "trim_pocket" -> Follows.HIPS;
            case "smock_player_tails", "smock_traveller_side_", "smock_traveller_end_", "trim_sash_tail" -> Follows.CHEST;
            case "smock_player_thigh_" -> Follows.LEGS;
            default -> Follows.NOTHING;
        };
    }

    void shows(boolean is) {
        for (Piece p : pieces) p.part.visible = is;
    }

    /** across, below and deep: how much broader her chest and hips are than they were drawn, and how much deeper she is; leg: how much broader her legs are. */
    void follows(float across, float below, float deep, float leg) {
        for (Piece p : pieces) {
            if (!p.part.visible) continue;
            switch (p.how) {
                case HIPS -> p.part.x += p.side * 3 * (below - 1);
                case CHEST -> p.part.x += p.side * 2.5f * (across - 1);
                case LEGS -> {
                    p.part.xScale *= leg;
                    p.part.zScale *= 1 + (deep - 1) * 0.5f;
                    p.part.x += p.side * 1.5f * (leg - 1);
                }
                case NOTHING -> {}
            }
        }
    }
}
