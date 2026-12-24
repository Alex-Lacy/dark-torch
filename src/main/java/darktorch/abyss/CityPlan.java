package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.range;
import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.Hearts.Heart;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where everything in a Heart's city stands. It has no blocks in it, so that the generator, the rules and the tests all
 * read the same plan. Positions are the city's own: the middle is 0 0, the gate is towards +v, and turns are quarter
 * turns of a building whose front is towards its own +z.
 */
public final class CityPlan {
    public enum Type { HOUSE, TOWER_HOUSE, COURT, MARKET, CLOISTER, FOUNTAIN, SCRIPTORIUM, BELFRY, THEATRE, GARDEN, TOMBS, TREASURY, WHEEL, LIGHTHOUSE, HAND, SHIP;

        /** Whether it can stand on a terrace outside the walls. */
        final boolean outside = !List.of("HOUSE", "TOWER_HOUSE", "TREASURY", "SCRIPTORIUM", "MARKET").contains(name());
    }

    /** A building and the ground it takes: its middle, its half width and half depth as built, which way it faces, and its tier. */
    public record Lot(Type type, int u, int v, int hw, int hd, int turn, int tier, int number, long hash) {
        int hu() {
            return (turn & 1) == 0 ? hw : hd;
        }

        int hv() {
            return (turn & 1) == 0 ? hd : hw;
        }

        /** A place in the lot in the city's coordinates: {u, v}. */
        int[] at(int x, int z) {
            return switch (turn) {
                case 0 -> new int[] {u + x, v + z};
                case 1 -> new int[] {u - z, v + x};
                case 2 -> new int[] {u - x, v - z};
                default -> new int[] {u + z, v - x};
            };
        }
    }

    /** What a statue holds. */
    public enum Arms { SWORD, SHIELD, SPEAR, BOW, TRUMPET, CENSER }

    /** A statue on its plinth: where it stands, the way it looks (city quarter turns times 90, 0 is +v), and the court it belongs to, or -1. */
    public record Statue(double u, int y, double v, float yaw, Arms arms, int wear, int court, long hash) {}

    public record Lamp(int u, int v, int tier) {}

    public final Heart heart;
    public final List<Lot> lots = new ArrayList<>();
    public final List<Statue> statues = new ArrayList<>();
    public final List<Lamp> lamps = new ArrayList<>();
    /** Trees in the streets: u, v, tier. */
    public final List<int[]> trees = new ArrayList<>();
    /** How long the stairs between two tiers are. */
    static final int FLIGHT = 13;

    private static final ConcurrentHashMap<Heart, CityPlan> PLANS = new ConcurrentHashMap<>();

    public static CityPlan of(Heart h) {
        CityPlan known = PLANS.get(h);
        if (known != null) return known;
        if (PLANS.size() > 64) PLANS.clear();
        CityPlan made = new CityPlan(h);
        PLANS.put(h, made);
        return made;
    }

    private CityPlan(Heart h) {
        heart = h;
        int top = h.tiers() - 1;
        // The three courts first, in three different quarters, so there's always room for them.
        double[] quarter = unit(h.hash(), 200) < 0.5 ? new double[] {30, 210, 330} : new double[] {150, 330, 210};
        for (int n = 0; n < 3; n++) place(Type.COURT, 14, 14, quarter[n], n == 1 && top > 1 ? 1 : 0, n);
        Type mark = new Type[] {Type.WHEEL, Type.LIGHTHOUSE, Type.HAND, Type.SHIP}[(int) (unit(h.hash(), 201) * 4)];
        place(mark, mark == Type.SHIP ? 6 : 8, mark == Type.SHIP ? 13 : 8, range(h.hash(), 202, 0, 360), 0, 0);
        place(Type.TREASURY, 6, 7, range(h.hash(), 203, 0, 360), top > 1 ? 1 : 0, 0);
        List<Type> more = new ArrayList<>(List.of(Type.MARKET, Type.CLOISTER, Type.FOUNTAIN, Type.SCRIPTORIUM, Type.BELFRY, Type.THEATRE, Type.GARDEN, Type.TOMBS));
        // No city has all of them.
        int have = top > 1 ? 6 : 4;
        for (int k = 0; k < have; k++) {
            Type t = more.remove((int) (unit(h.hash(), 210 + k) * more.size()));
            int[] size = switch (t) {
                case MARKET -> new int[] {10, 6};
                case CLOISTER -> new int[] {9, 9};
                case FOUNTAIN -> new int[] {7, 7};
                case SCRIPTORIUM -> new int[] {5, 7};
                case BELFRY -> new int[] {4, 4};
                case THEATRE -> new int[] {10, 8};
                case GARDEN -> new int[] {9, 6};
                default -> new int[] {8, 5};
            };
            place(t, size[0], size[1], range(h.hash(), 230 + k, 0, 360), k % 3 == 2 && top > 1 ? 1 : 0, 0);
        }
        // Then houses wherever they'll fit, the big ones before the small.
        for (int k = 0; k < 1500; k++) {
            long own = mix(h.hash(), k, 0x686F757365L, 1);
            double small = k / 1500.0;
            int tier = unit(own, 0) < 0.62 || top == 1 ? 0 : 1;
            int hw = small < 0.3 ? 4 + (int) (unit(own, 1) * 2) : 3 + (int) (unit(own, 1) * 2), hd = small < 0.3 ? 5 + (int) (unit(own, 2) * 2) : 3 + (int) (unit(own, 2) * 2);
            double a = unit(own, 3) * Math.PI * 2, in = h.ring(tier + 1), out = h.ring(tier), d = Math.sqrt(in * in + (out * out - in * in) * unit(own, 4));
            boolean tower = small > 0.12 && unit(own, 5) < 0.12;
            fit(tower ? Type.TOWER_HOUSE : Type.HOUSE, (int) Math.round(Math.cos(a) * d), (int) Math.round(Math.sin(a) * d), tower ? 4 : hw, tower ? 4 : hd, tier, k, own, 2);
        }
        avenue();
        for (Lot l : lots) stand(l);
        streets();
    }

    /** How far past the wall a terrace can carry a corner of a building, and what's allowed for the one being placed. */
    private static final int OVER = 24;
    private int over;

    private void place(Type type, int hw, int hd, double angle, int tier, int number) {
        for (int k = 0; k < 1500; k++) {
            long own = mix(heart.hash(), type.ordinal() * 16 + number, k, 0x6C6F74L);
            // Where there's no room inside the walls it goes on a terrace that stands out past them.
            if (k == 90 && type.outside) tier = 0;
            over = k > 90 && tier == 0 && type.outside ? OVER + k / 100 : 0;
            double a = Math.toRadians(angle + range(own, 0, -1, 1) * Math.min(180, 12 + k * 0.5)), in = heart.ring(tier + 1), out = heart.ring(tier) + over, d = in + (out - in) * unit(own, 1);
            boolean fits = fit(type, (int) Math.round(Math.cos(a) * d), (int) Math.round(Math.sin(a) * d), hw, hd, tier, number, own, 3);
            over = 0;
            if (fits) return;
            // Nowhere there: a big building will do on another tier.
            if (k > 90 && k % 250 == 0 && heart.tiers() > 2 && !type.outside) tier = 1 - tier;
        }
    }

    /** Puts a building there if the ground is free, facing the nearest open street. */
    private boolean fit(Type type, int u, int v, int hw, int hd, int tier, int number, long own, int street) {
        // Fronts look at the avenue from beside it, and otherwise at the way round the foot of the tier above.
        int turn = Math.abs(u) < 30 && v > 0 ? u > 0 ? 1 : 3 : Math.abs(u) > Math.abs(v) ? u > 0 ? 1 : 3 : v > 0 ? 2 : 0;
        Lot l = new Lot(type, u, v, hw, hd, turn, tier, number, own);
        if (!clear(u, v, l.hu(), l.hv(), tier, street)) return false;
        lots.add(l);
        return true;
    }

    private boolean clear(int u, int v, int hu, int hv, int tier, int street) {
        double out = heart.ring(tier) - (tier == 0 ? 7 : 4) + over, in = tier + 1 < heart.tiers() ? heart.ring(tier + 1) + 4 : 0;
        if (Math.hypot(Math.abs(u) + hu, Math.abs(v) + hv) > out) return false;
        double nu = Math.max(0, Math.abs(u) - hu), nv = Math.max(0, Math.abs(v) - hv);
        if (Math.hypot(nu, nv) < in) return false;
        // The avenue, and the back stair.
        if (nu < (v + hv > 0 ? 11 : 6)) return false;
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3, x = Math.cos(a) * heart.r() * 0.97, z = Math.sin(a) * heart.r() * 0.97;
            if (Math.hypot(Math.max(0, Math.abs(u - x) - hu), Math.max(0, Math.abs(v - z) - hv)) < (over > 0 ? 17 : 15)) return false;
        }
        for (Lot l : lots) if (l.tier == tier && Math.abs(l.u - u) <= l.hu() + hu + street && Math.abs(l.v - v) <= l.hv() + hv + street) return false;
        return true;
    }

    // ---- Statues ----

    private int wear(long h) {
        double roll = unit(h, 3);
        return heart.alive() ? roll < 0.1 ? 1 : 0 : roll < 0.34 ? 2 : roll < 0.75 ? 1 : 0;
    }

    private void pair(double u0, double v0, double u1, double v1, int y, Arms one, Arms two, int court, long h) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(u1 - u0), v1 - v0));
        statues.add(new Statue(u0, y, v0, yaw, one, wear(mix(h, 1, 2, 3)), court, mix(h, 1, 2, 3)));
        statues.add(new Statue(u1, y, v1, yaw + 180, two, wear(mix(h, 4, 5, 6)), court, mix(h, 4, 5, 6)));
    }

    /** The Avenue of Twins: facing pairs every eight blocks from the gate to the cathedral's door. */
    private void avenue() {
        for (int v = (int) heart.ring(0) - 12, n = 0; v > 12; v -= 8, n++) {
            int tier = tier(v);
            if (tier < heart.tiers() - 1 && v < heart.ring(tier + 1) + FLIGHT + 3 || v > heart.ring(tier) - 3 || tier == heart.tiers() - 1 && v < front() + 5) continue;
            long own = mix(heart.hash(), n, 0x7477696E73L, 2);
            double roll = unit(own, 0);
            Arms one = roll < 0.42 ? Arms.SWORD : roll < 0.64 ? Arms.SPEAR : roll < 0.8 ? Arms.BOW : roll < 0.9 ? Arms.TRUMPET : Arms.CENSER;
            pair(-8, v, 8, v, heart.ground(tier) + 1, one == Arms.SPEAR ? Arms.SHIELD : one, one, -1, own);
        }
    }

    /** How far down the avenue the front of the cathedral is. */
    int front() {
        return (int) Math.min(30, heart.ring(heart.tiers() - 1) - 11);
    }

    int tier(double d) {
        int t = 0;
        for (int k = 1; k < heart.tiers(); k++) if (d <= heart.ring(k)) t = k;
        return t;
    }

    private void across(Lot l, int x0, int z0, int x1, int z1, Arms one, Arms two, int court, int n) {
        int[] a = l.at(x0, z0), b = l.at(x1, z1);
        pair(a[0], a[1], b[0], b[1], heart.ground(l.tier) + 1, one, two, court, mix(l.hash, n, 4, 4));
    }

    private void stand(Lot l) {
        switch (l.type) {
            case COURT -> {
                // Each court has angels of its own: swords; shields with spears; bows, and one trumpet to rouse them.
                Arms one = l.number == 0 ? Arms.SWORD : l.number == 1 ? Arms.SHIELD : Arms.BOW, two = l.number == 0 ? Arms.SWORD : l.number == 1 ? Arms.SPEAR : Arms.BOW;
                across(l, -11, 0, 11, 0, one, two, l.number, 0);
                if (l.number == 2) across(l, 0, -11, 0, 11, Arms.TRUMPET, Arms.SWORD, l.number, 1);
                else across(l, 0, -11, 0, 11, one, two, l.number, 1);
            }
            case GARDEN -> {
                across(l, -6, -3, -6, 3, Arms.SWORD, Arms.SWORD, -1, 0);
                across(l, 0, -3, 0, 3, Arms.CENSER, Arms.CENSER, -1, 1);
                across(l, 6, -3, 6, 3, Arms.BOW, Arms.BOW, -1, 2);
            }
            case TREASURY -> {
                across(l, -4, 9, 4, 9, Arms.SHIELD, Arms.SPEAR, -1, 0);
                across(l, -4, 0, 4, 0, Arms.SWORD, Arms.SWORD, -1, 1);
            }
            case TOMBS -> across(l, -7, 4, 7, 4, Arms.CENSER, Arms.CENSER, -1, 0);
            default -> {}
        }
    }

    // ---- What's left over ----

    private void streets() {
        for (int gu = -11; gu <= 11; gu++)
            for (int gv = -11; gv <= 11; gv++) {
                long own = mix(heart.hash(), gu, 0x6C616D70L, gv);
                int u = gu * 11 + (int) range(own, 0, -3, 4), v = gv * 11 + (int) range(own, 1, -3, 4);
                double d = Math.hypot(u, v);
                int tier = tier(d);
                if (d > heart.ring(0) - 6 || Math.abs(u) < 7 && Math.abs(v) > front() || tier == heart.tiers() - 1 && Math.abs(u) < 17 && Math.abs(v) < front() + 6 || tier + 1 < heart.tiers() && d < heart.ring(tier + 1) + 2 || d > heart.ring(tier) - 3) continue;
                if (lots.stream().anyMatch(l -> l.tier == tier && Math.abs(l.u - u) <= l.hu() + 1 && Math.abs(l.v - v) <= l.hv() + 1)) continue;
                if (statues.stream().anyMatch(s -> Math.hypot(s.u - u, s.v - v) < 3)) continue;
                boolean limb = false;
                for (int k = 0; k < 6; k++) limb |= Math.hypot(Math.cos(k * Math.PI / 3) * heart.r() * 0.97 - u, Math.sin(k * Math.PI / 3) * heart.r() * 0.97 - v) < 15;
                if (limb) continue;
                boolean room = lots.stream().noneMatch(l -> l.tier == tier && Math.abs(l.u - u) <= l.hu() + 3 && Math.abs(l.v - v) <= l.hv() + 3);
                if (room && Math.abs(u) > 11 && unit(own, 2) < 0.4) trees.add(new int[] {u, v, tier});
                else lamps.add(new Lamp(u, v, tier));
            }
        // And down both sides of the avenue, between the statues.
        for (int v = (int) heart.ring(0) - 16; v > front() + 3; v -= 16) {
            int tier = tier(v);
            if (tier < heart.tiers() - 1 && v < heart.ring(tier + 1) + FLIGHT + 2 || v > heart.ring(tier) - 2) continue;
            lamps.add(new Lamp(-8, v, tier));
            lamps.add(new Lamp(8, v, tier));
        }
    }
}
