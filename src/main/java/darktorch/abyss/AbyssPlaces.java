package darktorch.abyss;

import java.util.List;
import net.minecraft.world.phys.Vec3;

/** Finds the nearest of something in the Abyss, for the /darktorch abyss goto command. */
final class AbyssPlaces {
    private AbyssPlaces() {}

    /** The middle of a place, and somewhere to stand that looks at it (real coordinates). */
    record Place(Vec3 middle, Vec3 stand, float yaw, float pitch) {}

    /** Remnants in the order AbyssSites picks them by. */
    private static final List<String> REMNANTS = List.of("throne", "doorway", "stair", "table", "colonnade", "casts");
    static final List<String> NAMES = List.of("throne", "doorway", "stair", "table", "colonnade", "casts", "pool", "shard", "crown", "thorn_chest", "thorns", "star", "lift_ophan", "starfield", "scorched", "wheel", "stacks", "camp", "night", "tarn", "graveyard", "weeping", "barrow", "unmarked", "covered_lamp", "covered_grave", "covered_barrow", "covered_mausoleum", "colonnade_drowned", "vigil", "loam", "rain", "thunder", "ice", "meadow", "scar", "shrine", "hospice", "campfire", "oil", "lotus", "node", "live_ore", "court", "tent", "shelter", "palace", "walled_palace", "round_palace", "stepped_palace", "storm", "landing", "rock", "doubt", "doubt_camp", "doubt_wood", "doubt_grove", "borrowed", "tree_of_knowledge", "tree_of_life", "deep", "scorched_island", "cinder", "vent", "blades", "soul", "slag", "petards", "maiden", "crucible", "pillories", "trial", "cell", "city", "dead_city", "gate", "court1", "court2", "court3", "cathedral", "crypt", "heart", "disputers", "root", "curtain", "marble", "statues", "grove", "chapel", "rootfall", "web", "garden", "hedges", "fountain", "glasshouse", "mouth", "giant", "fallen", "roost", "tower", "serpent", "mire", "lodge", "grotto", "stone_camp", "bower", "moonrock", "granaries", "stepwell", "dreaming", "ivory", "observatory", "mills", "mount", "moon_camp", "well", "low_well", "wreck", "hulk", "sealed_jar", "ribs", "colony", "stones", "vault", "altar", "throne_of_malkuth", "shut_door", "fire_temple", "town", "watchtower", "black_plains", "russet_desert", "olive_fen", "citrine_highland", "pitch_river", "lesser_pit", "great_pit", "ruined_city", "pitch_bridge", "last_root", "root_climb", "great_hall", "archive_room", "letters", "accounts", "scrolls", "burnt", "sealed", "attic", "air_shaft", "porters_lodge", "hod_bough", "hod_trunk", "ink_mill", "empty_desk", "returns_chute", "sorting_room");
    private static final int REACH = 1600;
    /** What the odd islands are called here: "odd_split". */
    private static final String ODD = "odd_";

    /** One of the Tree's boughs on each floor that has them, and its trunk or root on the last two. */
    private static final List<String> TREE = List.of("tree_keter", "tree_chokmah", "tree_binah", "tree_daat", "tree_chesed", "tree_gevurah", "tree_tiferet", "tree_netzach", "tree_hod", "tree_yesod", "tree_malkuth");

    private static Place tree(AbyssMap map, int slab, double x, double z) {
        if (slab >= AbyssMap.YESOD) {
            Hearts.Heart h = map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
            if (slab == AbyssMap.YESOD) return look(slab, h.x(), YesodMap.LOW + 70, h.z(), 44, 6);
            double[] c = Kingdom.root(h, Slabs.exactDepth(slab, Kingdom.LEVEL + 30));
            return look(slab, c[0], Kingdom.LEVEL + 30, c[1], c[2] + 22, 4);
        }
        // The nearest that has some air round it, or failing that the nearest.
        double reach = slab == AbyssMap.TIFERET ? 4000 : 1200;
        AbyssMap.Wood best = null;
        double least = Double.MAX_VALUE;
        for (AbyssMap.Wood w : map.wood(x - reach, z - reach, x + reach, z + reach, Slabs.depth(slab, Slabs.LAND_MAX_Y), Slabs.depth(slab, Slabs.landMinY(slab)))) {
            int y = (int) (Slabs.yAt(slab, 0) - w.d1());
            if (w.tier() == AbyssMap.TRUNK || w.r1() > 1.55 || slab == AbyssMap.TIFERET && (w.r1() < 1.2 || !map.hearts.at((long) Math.floor(w.x1() / Hearts.CELL), (long) Math.floor(w.z1() / Hearts.CELL)).alive()) || y < Slabs.landMinY(slab) + 60 || y > Slabs.LAND_MAX_Y - 60) continue;
            double d = Math.hypot(w.x1() - x, w.z1() - z) + 400 * map.islands(slab, w.x1() - 20, w.z1() - 28, w.x1() + 20, w.z1() + 28, y - 14, y + 18).size();
            if (d < least) {
                least = d;
                best = w;
            }
        }
        return best == null ? null : look(slab, best.x1(), Slabs.yAt(slab, 0) - best.d1(), best.z1(), 26, 2);
    }

    /** Everything there is to go to: these, the small finds and the countries. */
    static List<String> names() {
        List<String> all = new java.util.ArrayList<>(NAMES);
        all.add(RUIN);
        all.add(TOWN);
        all.add(FARM);
        all.add(PASS);
        all.add(BRIDGE);
        all.add(ROAD_END);
        for (String n : TREE) if (!n.equals("tree_hod") && !n.equals("tree_daat")) all.add(n);
        for (Finds.Find f : Finds.ALL) all.add(f.name());
        for (String n : HodHalls.names()) all.add("hod_" + n);
        for (Countries c : Countries.values()) all.add(c.key);
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH}) for (AbyssMap.Form k : OddShapes.of(slab)) all.add(ODD + k.name().toLowerCase(java.util.Locale.ROOT));
        return all;
    }

    private static Countries country(String name) {
        for (Countries c : Countries.values()) if (c.key.equals(name)) return c;
        return null;
    }

    static final String RUIN = "chesed_ruin", TOWN = "chesed_town", FARM = "chesed_farm", PASS = "chesed_pass", BRIDGE = "chesed_bridge", ROAD_END = "chesed_road_end";

    private static int found(String name) {
        for (int k = 0; k < Finds.ALL.size(); k++) if (Finds.ALL.get(k).name().equals(name)) return k;
        return -1;
    }

    static int slabOf(String name) {
        if (country(name) != null) return country(name).slab;
        if (found(name) >= 0) return Finds.ALL.get(found(name)).slab();
        if (name.equals(RUIN) || name.equals(TOWN) || name.equals(FARM) || name.equals(PASS) || name.equals(BRIDGE) || name.equals(ROAD_END)) return AbyssMap.CHESED;
        if (name.startsWith(ODD)) return java.util.Arrays.stream(OddShapes.of(AbyssMap.KETER)).anyMatch(k -> name.equals(ODD + k.name().toLowerCase(java.util.Locale.ROOT))) ? AbyssMap.KETER : AbyssMap.CHOKMAH;
        if (name.startsWith("hod_")) return AbyssMap.HOD;
        if (TREE.contains(name)) return name.equals("tree_malkuth") ? AbyssMap.MALKUTH : TREE.indexOf(name);
        if (NAMES.indexOf(name) >= NAMES.indexOf("great_hall")) return AbyssMap.HOD;
        if (NAMES.indexOf(name) >= NAMES.indexOf("altar")) return AbyssMap.MALKUTH;
        if (NAMES.indexOf(name) >= NAMES.indexOf("moonrock")) return AbyssMap.YESOD;
        if (NAMES.indexOf(name) >= NAMES.indexOf("rootfall")) return AbyssMap.NETZACH;
        if (NAMES.indexOf(name) > NAMES.indexOf("cell")) return AbyssMap.TIFERET;
        return NAMES.indexOf(name) <= NAMES.indexOf("thorns") ? AbyssMap.KETER : NAMES.indexOf(name) <= NAMES.indexOf("camp") ? AbyssMap.CHOKMAH : NAMES.indexOf(name) <= NAMES.indexOf("vigil") || name.equals("landing") ? AbyssMap.BINAH : NAMES.indexOf(name) <= NAMES.indexOf("storm") ? AbyssMap.CHESED : NAMES.indexOf(name) <= NAMES.indexOf("deep") ? AbyssMap.DAAT : AbyssMap.GEVURAH;
    }

    /** Whether an island is well inside its country, and not on the border with the next. */
    private static boolean well(AbyssMap map, AbyssMap.Island i) {
        double r = i.slab() == AbyssMap.TIFERET ? 60 : 170;
        for (int k = 0; k < 8; k++) if (Countries.at(map, i.slab(), i.x() + r * Math.cos(k * Math.PI / 4), i.y(), i.z() + r * Math.sin(k * Math.PI / 4)) != i.country()) return false;
        return true;
    }

    private static boolean is(AbyssMap.Island i, String name) {
        if (name.startsWith(ODD)) return i.form().odd() && name.equals(ODD + i.form().name().toLowerCase(java.util.Locale.ROOT));
        if (found(name) >= 0) return Spots.of(i).stream().anyMatch(s -> s.find() == found(name));
        if (i.find() >= 0) return false;
        if (name.equals(RUIN)) return !Ruins.of(i).isEmpty();
        if (name.equals(TOWN)) return Ruins.of(i).size() >= 3 && i.country() == Countries.CHESED_KINGS_LAND;
        if (name.equals(FARM)) return Ruins.of(i).size() >= 3 && i.country() == Countries.CHESED_MEADOW;
        if (name.equals(PASS)) return Ruins.of(i).size() >= 3 && i.country() == Countries.CHESED_ICE;
        if (name.equals(BRIDGE)) return OldKingdom.bridge(i) != null && i.country() != Countries.CHESED_ICE;
        if (name.equals(ROAD_END)) return OldKingdom.end(i) != null && Ruins.of(i).isEmpty();
        if (country(name) != null) return i.country() == country(name) && i.r() > 26;
        boolean slag = i.kind() == AbyssMap.Kind.SLAG;
        if (i.slab() == AbyssMap.NETZACH) return switch (i.kind()) {
            case MONSTER -> name.equals(NetzachSites.giant(i) ? "giant" : "mouth");
            case CAMP -> name.equals(switch (NetzachSites.camp(i)) { case BOWER -> "bower"; case LODGE -> "lodge"; case GROTTO -> "grotto"; case MOUTH -> "stone_camp"; });
            default -> name.equals(i.kind().name().toLowerCase(java.util.Locale.ROOT));
        };
        if (i.slab() == AbyssMap.YESOD && AbyssMap.vault(i)) return name.equals("vault");
        if (i.slab() == AbyssMap.YESOD) return name.equals(i.kind() == AbyssMap.Kind.CAMP ? "moon_camp" : i.kind().name().toLowerCase(java.util.Locale.ROOT));
        switch (name) {
            case "tree_of_knowledge", "tree_of_life" -> { return AbyssMap.tree(i) == (name.equals("tree_of_life") ? 2 : 1); }
            case "walled_palace", "round_palace", "stepped_palace" -> { return i.kind() == AbyssMap.Kind.PALACE && AbyssMap.palacePlan(i) == java.util.List.of("walled_palace", "round_palace", "stepped_palace").indexOf(name); }
            case "petards" -> { return slag && AbyssSites.minefield(i) != null; }
            case "maiden", "crucible" -> { return slag && AbyssSites.forgeAt(i) != null && AbyssSites.forgeTrap(i) == (name.equals("maiden") ? AbyssSites.ForgeTrap.MAIDEN : AbyssSites.ForgeTrap.POT); }
            case "unmarked" -> { return GravePlan.unmarked(i); }
            case "covered_lamp" -> { return CoveredBlock.born(i); }
            case "covered_grave" -> { return i.kind() == AbyssMap.Kind.GRAVEYARD && GravePlan.covered(i) != null; }
            case "covered_barrow" -> { return i.kind() == AbyssMap.Kind.BARROW && AbyssSites.covered(i, 0, 3); }
            case "covered_mausoleum" -> { return i.kind() == AbyssMap.Kind.GRAVEYARD && GravePlan.mausoleum(i) && GravePlan.layout(i) < GravePlan.TERRACES && AbyssSites.covered(i, 0, 15); }
            case "oil" -> { return AbyssWeather.oily(i); }
            case "lotus" -> { return AbyssSites.heart(i) >= 0 && !AbyssMap.court(i); }
            case "node" -> { return !AbyssSites.nodes(i).isEmpty() && AbyssSites.nodes(i).getFirst()[2] == 0 && !AbyssMap.court(i); }
            case "live_ore" -> { return AbyssSites.liveSpire(i) != null; }
            case "court" -> { return AbyssMap.court(i); }
            case "tent", "shelter" -> { return i.slab() == AbyssMap.CHESED && i.kind() == AbyssMap.Kind.CAMP && AbyssSites.tent(i) == name.equals("tent"); }
            case "pillories" -> { return i.kind() == AbyssMap.Kind.SCORCHED && !Double.isNaN(AbyssSites.pilloryRow(i)); }
            default -> {}
        }
        return switch (i.kind()) {
            case REMNANT -> REMNANTS.indexOf(name) == remnant(i);
            case POOL -> name.equals("pool");
            case SHARD_ISLET -> name.equals("shard");
            case STARFIELD -> name.equals("starfield");
            case WHEEL -> name.equals("wheel");
            case STACKS -> name.equals("stacks");
            case CAMP -> name.equals(i.slab() == AbyssMap.BINAH ? "vigil" : i.slab() == AbyssMap.CHESED ? "campfire" : i.slab() == AbyssMap.GEVURAH ? "cell" : i.slab() == AbyssMap.TIFERET ? "chapel" : "camp");
            case NIGHT, TARN, GRAVEYARD, WEEPING, BARROW, LOAM, RAIN, THUNDER, ICE, MEADOW, SCAR, SHRINE, HOSPICE, PALACE, DOUBT, DOUBT_CAMP, DOUBT_WOOD, DOUBT_GROVE, BORROWED, CINDER, VENT, BLADES, SOUL, SLAG, MARBLE, STATUES, GROVE, TRIAL -> name.equals(i.kind().name().toLowerCase(java.util.Locale.ROOT));
            case SCORCHED -> name.equals("scorched_island");
            case DUST -> i.scorched() && name.equals("scorched");
            default -> false;
        };
    }

    /** Hod's rooms: the nearest of a sort, looking outwards ring by ring on this storey and those near it. */
    private static Place hod(AbyssMap map, String name, double x, double y, double z) {
        HodMap hod = map.hod;
        int slab = AbyssMap.HOD, from = Math.clamp(HodMap.storey((int) y), 0, HodMap.STOREYS - 1);
        long cx = HodMap.cell((long) x), cz = HodMap.cell((long) z);
        if (name.equals("hod_trunk")) {
            Hearts.Heart t = hod.heart(x, z);
            return look(slab, t.x(), HodMap.floorY(from) + 1, t.z(), HodMap.TRUNK + 6, 0);
        }
        if (name.equals("ink_mill") || name.equals("empty_desk")) {
            // Where a boss has the middle of a great hall: by the hall's own number, as Lairs has it.
            double first = name.equals("ink_mill") ? 0 : 0.3;
            for (int k = 0; k < 400; k++) {
                double a = k * 2.4, r = 110 * Math.sqrt(k);
                Vec3 near = new Vec3(Slabs.realX(slab, (long) (x + Math.cos(a) * r)), HodMap.floorY(HodMap.BAND + 6 + k % 6 * HodMap.BAND), Slabs.realZ(slab, (long) (z + Math.sin(a) * r)));
                for (GreatHalls.Bare h : GreatHalls.near(hod, near, 120)) {
                    double u = AbyssMap.unit(h.hash(), 78);
                    if (u >= first && u < first + 0.3) return new Place(h.at(), h.at().add(0, 2, 24), 180, 0);
                }
            }
            return null;
        }
        if (name.equals("returns_chute") || name.equals("sorting_room")) {
            HodMap.Chute best = null;
            int rx = (int) Math.floorDiv(cx, (long) HodMap.N), rz = (int) Math.floorDiv(cz, (long) HodMap.N);
            for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (HodMap.Chute c : hod.chutes(rx + a, rz + b)) if (best == null || Math.hypot(c.cx() - cx, c.cz() - cz) < Math.hypot(best.cx() - cx, best.cz() - cz)) best = c;
            if (best == null) return null;
            boolean mouth = name.equals("returns_chute");
            Vec3 at = new Vec3(Slabs.realX(slab, HodMap.start(best.cx())) + 0.5, HodMap.floorY(mouth ? best.from() : HodMap.STOREYS - 1) + 1, Slabs.realZ(slab, HodMap.start(best.cz())) + 0.5);
            return mouth && best.alongX() ? new Place(at, at.add(12, 0, 0), 90, 0) : mouth ? new Place(at, at.add(0, 0, 12), 180, 0) : new Place(at, at.add(-6, 1, 5.5), -130, 15);
        }
        if (name.equals("hod_bough")) {
            double[] at = HodLand.bough(hod.heart(x, z));
            return look(slab, at[0], HodMap.floorY(HodMap.storey((int) at[1])) + 1, at[2], 6, 0);
        }
        if (name.equals("porters_lodge")) {
            long[] at = hod.lodgeAt(Math.floorDiv(cx, (long) HodMap.LODGE_ACROSS), from / HodMap.LODGE_DOWN, Math.floorDiv(cz, (long) HodMap.LODGE_ACROSS));
            if (at == null) return null;
            // Its door is on the high-z side.
            Vec3 lamp = new Vec3(Slabs.realX(slab, HodMap.start(at[0]) + 8), HodMap.floorY((int) at[1]) + 1, Slabs.realZ(slab, HodMap.start(at[2]) + 8));
            return new Place(lamp, lamp.add(0.5, 0, 7), 180, 0);
        }
        String piece = name.startsWith("hod_") && HodHalls.names().contains(name.substring(4)) ? name.substring(4) : null;
        for (int ring = 0; ring < 70; ring++) for (int down = 0; down < HodMap.STOREYS; down += name.equals("attic") ? HodMap.STOREYS : 6) {
            int s = name.equals("attic") ? 0 : (from + down) % HodMap.STOREYS;
            for (long a = -ring; a <= ring; a++) for (long b = -ring; b <= ring; b += Math.abs(a) == ring || ring == 0 ? 1 : 2 * ring) {
                HodMap.Floor f = hod.at(cx + a, s, cz + b);
                int i = HodMap.index(cx + a, cz + b);
                boolean plain = f.kind[i] == HodMap.PLAIN && !f.stair(i);
                boolean is = piece != null ? f.room(i) != null && piece.equals(HodLand.piece(hod, cx + a, s, cz + b)) : found(name) >= 0 ? plain && HodLand.find(hod, cx + a, s, cz + b) == found(name) : switch (name) {
                    case "great_hall" -> f.kind[i] == HodMap.HALL && f.section != HodMap.Section.BURNT && f.section != HodMap.Section.SEALED;
                    case "attic" -> plain;
                    case "air_shaft" -> hod.shaft(cx + a, s, cz + b);
                    case "archive_room" -> plain && f.section == HodMap.Section.STACKS;
                    default -> plain && f.section.name().equalsIgnoreCase(name);
                };
                if (!is) continue;
                if (piece != null) {
                    double[] at = HodLand.middle(cx + a, cz + b, f.room(i));
                    // In front of it, however it's turned.
                    int turn = HodHalls.turn(f.room(i).hash(), at[0], at[1]);
                    double back = f.kind[i] == HodMap.HALL ? 24 : 10;
                    Vec3 m = new Vec3(Slabs.realX(slab, 0) + at[0], HodMap.floorY(f.room(i).bottom()) + 1, Slabs.realZ(slab, 0) + at[1]);
                    return new Place(m, m.add(turn == 1 ? -back : turn == 3 ? back : 0, 0, turn == 0 ? back : turn == 2 ? -back : 0), 180 + 90 * turn, 0);
                }
                if (f.kind[i] == HodMap.HALL) {
                    HodMap.Room r = f.hall;
                    long x0 = Math.floorDiv(cx + a, (long) HodMap.N) * HodMap.N + r.x0(), z0 = Math.floorDiv(cz + b, (long) HodMap.N) * HodMap.N + r.z0();
                    int mid = r.top() + 2;
                    return look(slab, HodMap.start(x0) + (r.x1() - r.x0() + 1) * 8.0, HodMap.floorY(mid) + 1, HodMap.start(z0) + (r.z1() - r.z0() + 1) * 8.0, (r.z1() - r.z0() + 1) * 8 - 5, 0);
                }
                int[] by = found(name) >= 0 ? HodLand.byWall(hod, cx + a, s, cz + b) : null;
                if (by != null) {
                    Vec3 m = new Vec3(Slabs.realX(slab, HodMap.start(cx + a) + by[0]) + 0.5, HodMap.floorY(s) + 1, Slabs.realZ(slab, HodMap.start(cz + b) + by[1]) + 0.5);
                    return new Place(m, m.add(by[2] * 4, 0, 4 - by[2] * 4), by[2] == 1 ? 90 : 180, 0);
                }
                return look(slab, HodMap.start(cx + a) + 8, HodMap.floorY(s) + 1, HodMap.start(cz + b) + 8, 6.5, 0);
            }
        }
        return null;
    }

    /** Which remnant stands on a remnant island. */
    static int remnant(AbyssMap.Island i) {
        return (int) (AbyssMap.unit(i.hash(), 60) * REMNANTS.size());
    }

    static Place find(AbyssMap map, long time, String name, Vec3 from) {
        if (!names().contains(name)) return null;
        int slab = slabOf(name), at = Slabs.slabAt((long) Math.floor(from.x), (long) Math.floor(from.z));
        double x = Slabs.virtualX((long) Math.floor(from.x)), z = Slabs.virtualZ((long) Math.floor(from.z)), y = at == slab ? from.y : Slabs.LAND_MAX_Y;
        if (TREE.contains(name)) return tree(map, slab, x, z);
        if (slab == AbyssMap.MALKUTH) return kingdom(map, name, x, z);
        if (slab == AbyssMap.HOD && country(name) == null) return hod(map, name, x, at == slab ? y : HodMap.TOP - 200, z);
        if (name.equals("thorns")) {
            double[] best = null;
            for (long tx = -2; tx <= 2; tx++)
                for (long tz = -2; tz <= 2; tz++) {
                    double[] c = map.crown((long) Math.floor(x / 1024) + tx, (long) Math.floor(z / 1024) + tz);
                    if (c != null && (best == null || Math.hypot(c[0] - x, c[2] - z) < Math.hypot(best[0] - x, best[2] - z))) best = c;
                }
            return best == null ? null : look(slab, best[0], Slabs.exactDepth(slab, 0) - best[1] + 14, best[2], 52, 16);
        }
        if (name.equals("thorn_chest")) {
            if (slab != AbyssMap.KETER) return null;
            int[] best = null;
            for (long tx = -4; tx <= 4; tx++)
                for (long tz = -4; tz <= 4; tz++) {
                    int[] c = map.thornChest((long) Math.floor(x / AbyssMap.TREE_CELL) + tx, (long) Math.floor(z / AbyssMap.TREE_CELL) + tz);
                    if (c != null && (best == null || Math.hypot(c[0] - x, c[2] - z) < Math.hypot(best[0] - x, best[2] - z))) best = c;
                }
            return best == null ? null : look(slab, best[0] + 0.5, best[1] + 8, best[2] + 0.5, 6, 12);
        }
        if (name.equals("web")) {
            // Over the middle of one, looking down at it.
            Webs.Span best = Webs.over(map, x - 500, z - 500, x + 500, z + 500, Slabs.MIN_Y, Slabs.MAX_Y).stream().min(java.util.Comparator.comparingDouble(w -> Vec3.ZERO.add(w.ax(), w.ay(), w.az()).distanceToSqr(x, y, z))).orElse(null);
            return best == null ? null : look(slab, (best.ax() + best.bx()) / 2, (best.ay() + best.by()) / 2 - best.sag(), (best.az() + best.bz()) / 2, 7, 11);
        }
        if (name.equals("star")) {
            AbyssMap.Star best = map.nearestStar(slab, x, y, z, REACH);
            return best == null ? null : look(slab, best.x(), best.y(), best.z(), 60, 4);
        }
        if (name.equals("lift_ophan")) {
            if (slab != AbyssMap.CHOKMAH) return null;
            double[] best = null;
            int cx = (int) Math.floor(x / WideGaps.CELL), cz = (int) Math.floor(z / WideGaps.CELL);
            for (int tx = -8; tx <= 8; tx++) for (int tz = -8; tz <= 8; tz++) for (int ty = Slabs.landMinY(slab) / WideGaps.CELL; ty <= Slabs.LAND_MAX_Y / WideGaps.CELL; ty++) {
                double[] c = WideGaps.in(map, cx + tx, ty, cz + tz);
                if (c != null && (best == null || Vec3.ZERO.add(c[0], c[1], c[2]).distanceToSqr(x, y, z) < Vec3.ZERO.add(best[0], best[1], best[2]).distanceToSqr(x, y, z))) best = c;
            }
            return best == null ? null : look(slab, best[0], best[1], best[2], 17, 9);
        }
        if (name.equals("well")) {
            YesodMap.Well w = YesodMap.wells(map, x, z, REACH).stream().min(java.util.Comparator.comparingDouble(k -> Math.hypot(k.x() - x, k.z() - z))).orElse(null);
            return w == null ? null : look(slab, w.x() + 0.5, w.y() + 2, w.z() + 0.5, 11, 6);
        }
        if (name.equals("low_well")) {
            YesodMap.Well w = YesodMap.wells(map, x, z, REACH * 2).stream().filter(k -> k.on() == YesodMap.On.LOW).min(java.util.Comparator.comparingDouble(k -> Math.hypot(k.x() - x, k.z() - z))).orElse(null);
            return w == null ? null : look(slab, w.x() + 0.5, w.y() + 2, w.z() + 0.5, 11, 6);
        }
        if (slab == AbyssMap.YESOD && name.equals("ribs")) {
            // Ones that the hunter comes to, if there are any.
            Reefs.Reef r = Reefs.ribs(map, x, z, REACH * 2).stream().min(java.util.Comparator.comparingDouble(k -> Math.hypot(k.at().getX() - x, k.at().getZ() - z))).orElse(null);
            if (r != null) return look(slab, r.at().getX(), YesodMap.low(map, r.at().getX(), r.at().getZ()) + 3, r.at().getZ(), 48, 14);
        }
        if (slab == AbyssMap.YESOD && name.equals("sealed_jar") && net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() instanceof net.minecraft.server.MinecraftServer server && server.getLevel(Abyss.LEVEL) != null) {
            Reefs.Reef r = darktorch.relic.SealedJar.jars(server.getLevel(Abyss.LEVEL), x, z, REACH * 2).stream().min(java.util.Comparator.comparingDouble(k -> Math.hypot(k.at().getX() - x, k.at().getZ() - z))).orElse(null);
            return r == null ? null : look(slab, r.at().getX(), r.at().getY(), r.at().getZ(), 14, 6);
        }
        if (slab == AbyssMap.YESOD && name.equals("hulk")) {
            Reefs.Reef r = Reefs.hulks(map, x, z, REACH * 2).stream().min(java.util.Comparator.comparingDouble(k -> Math.hypot(k.at().getX() - x, k.at().getZ() - z))).orElse(null);
            return r == null ? null : look(slab, r.at().getX(), r.at().getY(), r.at().getZ(), 30, 14);
        }
        if (slab == AbyssMap.YESOD && List.of("wreck", "ribs", "colony", "stones").contains(name)) {
            YesodMap.Find best = null;
            for (long ix = (long) Math.floor(x / YesodMap.LOWS) - 7; ix <= (long) Math.floor(x / YesodMap.LOWS) + 7; ix++) for (long iz = (long) Math.floor(z / YesodMap.LOWS) - 7; iz <= (long) Math.floor(z / YesodMap.LOWS) + 7; iz++) {
                YesodMap.Find f = YesodMap.find(map, ix, iz);
                if (f != null && f.kind().name().equalsIgnoreCase(name) && (best == null || Math.hypot(f.x() - x, f.z() - z) < Math.hypot(best.x() - x, best.z() - z))) best = f;
            }
            return best == null ? null : look(slab, best.x(), YesodMap.low(map, best.x(), best.z()) + 3, best.z(), name.equals("ribs") ? 48 : 30, 14);
        }
        if (slab == AbyssMap.TIFERET && List.of("city", "dead_city", "gate", "court1", "court2", "court3", "cathedral", "crypt", "heart", "disputers", "root", "curtain").contains(name)) return heart(map, name, x, z);
        if (name.equals("landing") || name.equals("rock")) {
            Daat.Landing l = Daat.nearest(map, slab, x, z, 6000);
            return l == null ? null : new Place(l.real(Daat.BOAT, 1), l.real(1.5, 4), l.yaw(), 12);
        }
        if (name.equals("deep")) {
            AbyssMap.Trunk t = map.trunk(slab, Daat.DEEP_Y + 2, x, z, 6000);
            return t == null ? null : look(slab, t.x(), Daat.DEEP_Y + 3, t.z(), t.r() + 22, 5);
        }
        if (name.equals("storm")) {
            // The land under the nearest storm, since the storm itself is only cloud.
            AbyssMap.Storm best = map.storms(slab, time, x, y, z, 600).stream().min(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - x, s.z() - z) + Math.abs(s.y() - y) * 0.3)).orElse(null);
            return best == null ? null : look(slab, best.x(), best.y() - 30, best.z(), best.r() + 25, 12);
        }
        if (name.equals("colonnade_drowned")) {
            AbyssMap.Colonnade best = null;
            for (AbyssMap.Colonnade c : map.colonnades(x - 500, z - 500, x + 500, z + 500)) if (best == null || Math.hypot(c.x() - x, c.z() - z) < Math.hypot(best.x() - x, best.z() - z)) best = c;
            return best == null ? null : look(slab, best.x(), AbyssMap.SEA_Y + 3, best.z(), 34, 8);
        }
        if (name.equals("crown")) {
            double[] best = null;
            for (AbyssMap.Arc a : map.shards(slab, x - 900, z - 900, x + 900, z + 900, map.islands(slab, x - 900, z - 900, x + 900, z + 900, Slabs.MIN_Y, Slabs.MAX_Y))) {
                double[] tip = a.upperTip();
                if (a.crowned() && (best == null || Vec3.ZERO.add(tip[0], tip[1], tip[2]).distanceToSqr(x, y, z) < Vec3.ZERO.add(best[0], best[1], best[2]).distanceToSqr(x, y, z))) best = tip;
            }
            return best == null ? null : look(slab, best[0], best[1] + 1, best[2], 4, 2.5);
        }
        AbyssMap.Island best = null;
        double least = Double.MAX_VALUE;
        for (int reach = 300; reach <= (found(name) >= 0 || country(name) != null ? 4800 : REACH) && best == null; reach *= 2)
            for (AbyssMap.Island i : map.islands(slab, x - reach, z - reach, x + reach, z + reach, Slabs.MIN_Y, Slabs.MAX_Y)) {
                double d = Math.pow(i.x() - x, 2) + Math.pow(i.y() - y, 2) + Math.pow(i.z() - z, 2);
                if (is(i, name) && d < least && (country(name) == null || well(map, i))) {
                    least = d;
                    best = i;
                }
            }
        if (best == null) return null;
        long mx = (long) Math.floor(best.x()), mz = (long) Math.floor(best.z());
        if (name.equals("maiden") || name.equals("crucible")) {
            // Inside the forge, looking along the way to its chest.
            int[] c = AbyssSites.forgeAt(best);
            Vec3 stand = new Vec3(mx + c[0] + 4 + Slabs.realX(slab, 0), Math.floor(best.y()) + 1, mz + c[1] + 1.5 + Slabs.realZ(slab, 0));
            return new Place(stand.add(-3.5, 0, 0), stand, 90, 12);
        }
        if (name.equals("node") || name.equals("live_ore") || name.equals("lotus")) {
            int[] n = name.equals("lotus") ? AbyssSites.lotus(best) : name.equals("node") ? AbyssSites.nodes(best).getFirst() : AbyssSites.liveSpire(best), c = AbyssMap.column(best, mx + n[0] + 0.5, mz + n[1] + 0.5);
            return look(slab, mx + n[0] + 0.5, (c == null ? best.y() : c[0]) + 1, mz + n[1] + 0.5, 12, 4);
        }
        if (best.kind() == AbyssMap.Kind.PALACE) {
            // On the road, looking up it to the gate.
            double[] v = AbyssMap.palaceRoad(best);
            v[0] *= 128;
            v[1] *= 128;
            int[] c = AbyssMap.column(best, best.x() + v[0], best.z() + v[1]);
            Vec3 stand = new Vec3(mx + 0.5 + v[0] + Slabs.realX(slab, 0), (c == null ? best.y() : c[0]) + 1, mz + 0.5 + v[1] + Slabs.realZ(slab, 0));
            return new Place(new Vec3(mx + 0.5 + Slabs.realX(slab, 0), best.y() + 1, mz + 0.5 + Slabs.realZ(slab, 0)), stand, (float) v[2], -4);
        }
        if (name.startsWith(ODD)) return look(slab, best.x(), best.y(), best.z(), best.r() * 1.6, best.r() * (best.form() == AbyssMap.Form.ARCH || best.form() == AbyssMap.Form.UNDERASH ? -0.1 : 0.9));
        if (name.equals(TOWN) || name.equals(FARM) || name.equals(PASS)) return look(slab, best.x(), best.y(), best.z(), best.r() * 1.2, best.r() * 0.8);
        if (name.equals(BRIDGE) || name.equals(ROAD_END)) {
            double[] spot = name.equals(BRIDGE) ? OldKingdom.bridge(best) : OldKingdom.end(best);
            return look(slab, spot[0], spot[1] + 2, spot[2], 26, 12);
        }
        if (name.equals(RUIN)) {
            Ruins.Ruin r = Ruins.of(best).getFirst();
            return look(slab, r.x(), r.y() + 3, r.z(), 26, 12);
        }
        for (Spots.Spot s : Spots.of(best)) if (s.find() == found(name)) {
            double off = Math.max(8, Finds.ALL.get(s.find()).level() * 1.45);
            return look(slab, s.x(), s.y() + 3, s.z(), off, off * 0.45);
        }
        if (name.equals("oil")) return look(slab, best.x(), best.y() - 24, best.z(), best.r() * 1.9, 2);
        if (name.equals("petards")) {
            double[] m = AbyssSites.minefield(best);
            return look(slab, mx + m[0], best.y() + 1, mz + m[1], 15, 8);
        }
        if (name.equals("pillories")) {
            double a = AbyssSites.pilloryRow(best), c = Math.cos(a), s = Math.sin(a);
            Vec3 edge = new Vec3(mx + c * best.r() + Slabs.realX(slab, 0), best.y() + 1, mz + s * best.r() + Slabs.realZ(slab, 0));
            return new Place(edge, edge.add(-c * 13, 5, -s * 13), (float) Math.toDegrees(Math.atan2(-c, s)), 14);
        }
        if (name.equals("mire")) {
            // At the mouth of the one way in.
            Vec3 middle = Mire.middle(best), out = Mire.way(best);
            return new Place(middle, middle.add(out.scale(21)), (float) Math.toDegrees(Math.atan2(out.x, -out.z)), 0);
        }
        if (slab == AbyssMap.YESOD && AbyssMap.flat(best) > 0) return look(slab, best.x(), best.y() + 3, best.z(), AbyssMap.flat(best) + 11, AbyssMap.flat(best) * 0.55 + 4);
        double back = best.kind() == AbyssMap.Kind.WHEEL ? 34 : best.kind() == AbyssMap.Kind.STACKS || best.kind() == AbyssMap.Kind.STARFIELD || best.kind() == AbyssMap.Kind.SHARD_ISLET || best.kind() == AbyssMap.Kind.GRAVEYARD || best.kind() == AbyssMap.Kind.BARROW || slab == AbyssMap.CHESED || slab == AbyssMap.GEVURAH || slab == AbyssMap.NETZACH || slab == AbyssMap.YESOD ? best.r() * 1.2 : best.kind() == AbyssMap.Kind.DOUBT_GROVE ? 30 : 12;
        return look(slab, best.x(), best.y() + 3, best.z(), back, back * 0.35 + 2);
    }

    private static Place kingdom(AbyssMap map, String name, double x, double z) {
        Kingdom k = map.kingdom;
        Kingdom.Altar a = k.altar(x, z);
        int slab = AbyssMap.MALKUTH, turn = (int) (AbyssMap.unit(a.hash(), 5) * 2);
        double tx = turn == 0 ? 0 : -1, tz = turn == 0 ? 1 : 0;
        switch (name) {
            case "altar" -> { return look(slab, a.x(), Kingdom.LEVEL + 3, a.z(), 27, 9); }
            case "throne_of_malkuth", "shut_door" -> {
                double way = name.equals("shut_door") ? 1 : -1;
                Vec3 to = new Vec3(a.x() + tx * way * 15 + Slabs.realX(slab, 0), Kingdom.LEVEL + 5, a.z() + tz * way * 15 + Slabs.realZ(slab, 0)), stand = to.add(-tx * way * 12, -1, -tz * way * 12);
                return new Place(to, stand, (float) Math.toDegrees(Math.atan2(-tx * way, tz * way)), 0);
            }
            case "fire_temple", "town", "watchtower" -> {
                Kingdom.Site s = k.nearest(name.equals("fire_temple") ? Kingdom.Kind.TEMPLE : Kingdom.Kind.TOWN, x, z);
                return s == null ? null : look(slab, s.x() + 0.5, s.y() + 4, s.z() + 0.5, s.kind() == Kingdom.Kind.TEMPLE ? 19 : 38, s.kind() == Kingdom.Kind.TEMPLE ? 5 : 17);
            }
            case "pitch_river" -> {
                double[] at = Kingdom.river(a, 0, 260);
                return look(slab, at[0], Kingdom.LEVEL, at[1], 14, 7);
            }
            case "lesser_pit", "great_pit" -> {
                // Looking down into it from the lip where the river comes in.
                for (int ring = 0; ring < 3; ring++) for (int cx = -ring; cx <= ring; cx++) for (int cz = -ring; cz <= ring; cz++)
                    for (Kingdom.Pit p : k.pits(k.altar(x + cx * Kingdom.ALTARS, z + cz * Kingdom.ALTARS))) if (p.great() == name.equals("great_pit")) return look(slab, p.x(), Kingdom.LEVEL - p.half() / 2.0, p.z(), p.half() + 14, p.half() * 0.7 + 16);
                return null;
            }
            case "ruined_city" -> {
                for (int ring = 0; ring < 3; ring++) for (int cx = -ring; cx <= ring; cx++) for (int cz = -ring; cz <= ring; cz++) {
                    Kingdom.Site s = k.city(k.altar(x + cx * Kingdom.ALTARS, z + cz * Kingdom.ALTARS));
                    if (s != null) return look(slab, s.x() + 0.5, s.y() + 4, s.z() + 0.5, 60, 34);
                }
                return null;
            }
            case "pitch_bridge" -> {
                for (int river = 0; river < 4; river++) {
                    double[] at = KingdomPits.bridge(a, river);
                    if (at != null) return look(slab, at[0], Kingdom.LEVEL + 2, at[1], 20, 8);
                }
                return null;
            }
            case "last_root" -> {
                Hearts.Heart h = map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
                double[] r = Kingdom.root(h, Slabs.exactDepth(slab, Kingdom.LEVEL + 10));
                return look(slab, r[0], k.top(r[0], r[1]) + 8, r[1], 34, 6);
            }
            case "root_climb" -> {
                // Against the last root, a little under where its light ends.
                Hearts.Heart h = map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
                double[] r = Kingdom.root(h, Slabs.exactDepth(slab, Kingdom.DARK - 30));
                return look(slab, r[0], Kingdom.DARK - 30, r[1], r[2] + 2.5, 0);
            }
            default -> {
                if (found(name) >= 0) {
                    Kingdom.Site best = null;
                    for (double reach = 700; reach <= 6000 && best == null; reach *= 2) for (boolean small : new boolean[] {true, false}) for (Kingdom.Site s : small ? k.pieces(x - reach, z - reach, x + reach, z + reach) : k.sites(x - reach, z - reach, x + reach, z + reach))
                        if (s.find() == found(name) && (best == null || Math.hypot(s.x() - x, s.z() - z) < Math.hypot(best.x() - x, best.z() - z))) best = s;
                    double off = best == null ? 0 : Math.max(9, best.r() * 1.5);
                    return best == null ? null : look(slab, best.x() + 0.5, best.y() + 3, best.z() + 0.5, off, off * 0.45);
                }
                Kingdom.Quarter q = Kingdom.Quarter.values()[List.of("black_plains", "russet_desert", "olive_fen", "citrine_highland").indexOf(name.replaceFirst("^malkuth_", ""))];
                for (double d = 420; d < 1300; d += 60) for (int n = 0; n < 24; n++) {
                    double at = n * Math.PI / 12, px = a.x() + Math.cos(at) * d, pz = a.z() + Math.sin(at) * d;
                    Kingdom.Ground g = k.ground(px, pz);
                    if (g.quarter() == q && g.toRiver() > 130 && k.ground(px, pz - 30).quarter() == q) return look(slab, px, Math.max(k.top(px, pz), k.top(px, pz - 24)) + 3, pz, 24, 8);
                }
                return null;
            }
        }
    }

    /** Somewhere in or about the nearest living Heart, or a dead one's city. */
    private static Place heart(AbyssMap map, String name, double x, double z) {
        Hearts.Heart best = null;
        for (long hx = (long) Math.floor(x / Hearts.CELL) - 2; hx <= (long) Math.floor(x / Hearts.CELL) + 2; hx++)
            for (long hz = (long) Math.floor(z / Hearts.CELL) - 2; hz <= (long) Math.floor(z / Hearts.CELL) + 2; hz++) {
                Hearts.Heart h = map.hearts.at(hx, hz);
                if (h.alive() != List.of("dead_city", "disputers").contains(name) && (best == null || Math.hypot(h.x() - x, h.z() - z) < Math.hypot(best.x() - x, best.z() - z))) best = h;
            }
        if (best == null) return null;
        int top = best.ground(best.tiers() - 1);
        float north = net.minecraft.util.Mth.wrapDegrees(180 + best.turn() * 90);
        if (name.startsWith("court")) {
            for (CityPlan.Lot l : CityPlan.of(best).lots) if (l.type() == CityPlan.Type.COURT && l.number() == name.charAt(5) - '1')
                return new Place(Tiferet.real(best, l.u(), best.ground(l.tier()) + 1, l.v()), Tiferet.real(best, l.u(), best.ground(l.tier()) + 1, l.v() + 4).add(0.5, 0, 0.5), north, 5);
            return null;
        }
        Vec3 middle = new Vec3(best.x() + Slabs.realX(AbyssMap.TIFERET, 0), best.y(), best.z() + Slabs.realZ(AbyssMap.TIFERET, 0));
        return switch (name) {
            case "gate" -> new Place(middle, Tiferet.real(best, 0, best.ground(0) + 1, best.ring(0) + 50).add(0.5, 0, 0.5), north, -3);
            case "cathedral" -> new Place(middle, Tiferet.real(best, 0, top + 1, CityPlan.of(best).front() + 7).add(0.5, 0, 0.5), north, -20);
            case "crypt" -> new Place(middle, Tiferet.real(best, 0, CityBuilder.crypt(best) + 1, 6).add(0.5, 0, 0.5), north, 10);
            case "heart" -> new Place(middle, Tiferet.real(best, 0, best.y() - 4, 14).add(0.5, 0, 0.5), north, -10);
            case "disputers" -> new Place(middle, Tiferet.real(best, 0, DisputersHall.floor(best) + 1, -24).add(0.5, 0, 0.5), net.minecraft.util.Mth.wrapDegrees(north + 180), 0);
            case "root" -> new Place(middle, Tiferet.real(best, 0, best.y() - best.r() - 90, 60).add(0.5, 0, 0.5), north, 0);
            case "curtain" -> new Place(middle, Tiferet.real(best, 0, Hearts.VEIL_Y + 6, 60).add(0.5, 0, 0.5), north, 5);
            default -> new Place(middle, Tiferet.real(best, best.r() * 0.45, best.ground(0) + 48, best.r() * 1.05), net.minecraft.util.Mth.wrapDegrees(north - 22), 24);
        };
    }

    private static Place look(int slab, double x, double y, double z, double back, double up) {
        double dx = Slabs.realX(slab, 0), dz = Slabs.realZ(slab, 0);
        return new Place(new Vec3(x + dx, y, z + dz), new Vec3(x + dx, y + up, z + dz - back), 0, (float) Math.toDegrees(Math.atan2(up, back)));
    }
}
