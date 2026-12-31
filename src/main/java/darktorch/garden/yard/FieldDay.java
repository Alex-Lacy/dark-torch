package darktorch.garden.yard;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/**
 * A Field Day (The Yard, section 11). A pennant planted in the yard brings three children from another school. The owner carries one of their own
 * to each of three events, theirs and any two there's something here for, and plays the hoop themself. There's no luck in it: the same three in the same
 * yard always do as well. Whatever's lost, the visitors show how they did it, and that's never forgotten.
 */
public final class FieldDay {
    /** What there can be an event at, and which build it favours: under nothing is heavy, over it light, and nothing's the middle. The last two are only ever a school's own. */
    enum Kind {SLIDE(1), PERCH(-1), POND(-1), SAND(0), HIDE(0), CLIMB(1), BELL(0), FLOWERS(0), HOOP(0), OVER(1), THROW(1);

        final int favours;

        Kind(int favours) {
            this.favours = favours;
        }

        /** How much whatever she's practised is worth here: one for each rank in what it's a kind of. */
        int rank(FieldDays.Raised r) {
            return switch (this) {
                case SLIDE, CLIMB, THROW -> r.rank("air");
                case OVER, POND -> r.rank("water");
                case PERCH, SAND -> r.rank("games");
                case BELL, FLOWERS -> r.rank("company");
                case HIDE -> Math.max(r.rank("games"), r.rank("away"));
                case HOOP -> 0;
            };
        }

        Component title() {
            return Component.translatable("garden_yard.darktorch.event." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** The parts that do well in each, and what a part costs that gets in the way of it. */
    private static final Map<Kind, List<Part>> SUITS = Map.of(Kind.SLIDE, List.of(Part.LEAF_HAT, Part.BUCKET, Part.STAR_WREATH, Part.RAIN_HAT, Part.PAPER_HAT, Part.MOON_BALL), Kind.PERCH, List.of(Part.HORNS, Part.FEATHER, Part.RAVEN, Part.GILT_CIRCLET, Part.SHELL_HAT),
            Kind.POND, List.of(Part.BOAT, Part.BUCKET, Part.SKIPPING_STONE, Part.FROG), Kind.SAND, List.of(Part.SNAIL, Part.BROKEN_TOY, Part.HAND_MIRROR, Part.SKIPPING_VINE, Part.CLOD),
            Kind.HIDE, List.of(Part.SCARF, Part.MASK, Part.ASH_CAP, Part.GLIMMER_BEETLE, Part.SMALL_SERPENT, Part.MINERS_CANDLE), Kind.CLIMB, List.of(Part.LEAF_HAT, Part.PAPER_BIRD), Kind.BELL, List.of(Part.BELL), Kind.FLOWERS, List.of(Part.POT, Part.GREY_APPLE, Part.BEE));
    private static final Map<Kind, List<Part.Cost>> COSTS = Map.of(Kind.SLIDE, List.of(Part.Cost.FLIES), Kind.PERCH, List.of(Part.Cost.HOLD), Kind.POND, List.of(Part.Cost.SINKS), Kind.CLIMB, List.of(Part.Cost.HANDS_FULL), Kind.THROW, List.of(Part.Cost.HANDS_FULL),
            Kind.OVER, List.of(Part.Cost.SHORT, Part.Cost.HANDS_FULL), Kind.HIDE, List.of(Part.Cost.FOUND, Part.Cost.LAUGHS, Part.Cost.SHY), Kind.BELL, List.of(Part.Cost.LATE), Kind.FLOWERS, List.of(Part.Cost.SHY_OFF));

    /** Which floor's stone is good at each. */
    private static final Map<Kind, String> STONES = Map.of(Kind.SLIDE, "chokmah", Kind.HIDE, "binah", Kind.OVER, "chesed", Kind.PERCH, "gevurah", Kind.CLIMB, "tiferet", Kind.FLOWERS, "netzach", Kind.THROW, "hod", Kind.POND, "yesod", Kind.SAND, "malkuth");

    static final int TEAM = 3, KINDS = 2;
    /** Ticks: for the ground to be cleared, for them to hop in, for anybody's turn, for the rings to be shown, for a look at how it went, and to hop off home. */
    private static final int CLEARS = 50, ARRIVES = 400, TURN = 900, SHOWS = 60, LOOKS = 50, LEAVES = 400, AWAY = 200;
    /** Goes at the hoop, and how far off sets a child down at an event. */
    private static final int MISSES = 3, GIVES_UP = 3;
    private static final double AT = 3.2, FAR = 40;
    /** Ticks they stay about when it's over, in case somebody's to go with them; and how near you stay to them, or to her, for them to wait for her. */
    private static final int STAYS = 160;
    private static final double WAITS = 12;
    /** How near a drawing or a plaything nobody stands who isn't in it, how far from the pennant they wait, and how far off a gate you're sent for. */
    private static final double CLEAR = 2.6, ROUND = 4.5, CALLED = 12;
    private static final int TELLS = 70;

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** What a visitor's cut from: one more than her school's number, or 0 for field stone. The renderer reads it by {@link #stone}. */
    static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> STONE = ATTACHMENTS.register("garden_yard_stone", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    /** The end of the name of her skin, as binah, or nothing for field stone. */
    public static String stone(YardChild c) {
        Integer n = c.getExistingDataOrNull(STONE);
        School s = n == null ? null : School.of(n - 1);
        return s == null ? "" : s.stone;
    }

    enum Phase {ARRIVES, CHOOSES, PLAYS, LEAVES, OVER}

    /** @param by where a child's set down for it @param theirs the one the school brought @param both what it is on the yard's own day */
    record Event(Kind kind, List<Vec3> by, boolean theirs, Founders.@Nullable Both both) {
        Event(Kind kind, List<Vec3> by, boolean theirs) {
            this(kind, by, theirs, null);
        }

        Component title() {
            return both == null ? kind.title() : both.title();
        }

        double from(Vec3 at) {
            return by.stream().mapToDouble(v -> Math.abs(v.y - at.y) > 3 ? 99 : v.subtract(at).horizontalDistance()).min().orElse(99);
        }
    }

    /** @param child null for the hoop, which is the owner's, and is counted in rings */
    record Result(Event event, @Nullable UUID child, int ours, int theirs, boolean won) {}

    private static final List<FieldDay> ALL = new ArrayList<>();

    final ServerLevel level;
    final Pennant pennant;
    final UUID owner;
    /** Null for the mirror's, and on the yard's own day. */
    final @Nullable School school;
    /** It's Founders' Day: one comes from every school, and there are the yard's own three events. */
    final boolean founders;
    private final FieldDays.Sheet sheet;
    private final Life.Spot yard;
    /** Everybody as she was when the third was set down. */
    private final Map<UUID, FieldDays.Kid> kids = new HashMap<>();
    final List<YardChild> visitors = new ArrayList<>();
    final List<Event> events = new ArrayList<>();
    /** Whose turn is where. */
    final Map<Event, UUID> team = new LinkedHashMap<>();
    final List<Result> results = new ArrayList<>();
    /** Your own who are at this school, and who's here looking like each. */
    final Map<UUID, YardChild> pupils = new LinkedHashMap<>();
    /** Those of them who are to come home as soon as it's over. */
    private final java.util.Set<UUID> called = new java.util.HashSet<>();
    /** Whoever's been set down among them as they go, and hasn't been sent off with them yet. */
    private @Nullable UUID offered;
    private int left;
    /** What puts the drawing on the ground, whether she's at it, and how often she's been stopped. */
    private Runnable sketch = () -> {};
    private boolean sketching;
    private int tries;
    /** Whether they've shown what one of yours has taught them, for how long, and what it was, for tests. */
    private boolean shared;
    /** On the yard's own day: ticks they wait at the edge for whoever's to bring them in, whether she has got there, and whether she's gone for them. */
    private static final int OPENS = 500;
    private boolean[] leader = {true};
    private boolean opened;
    private @Nullable UUID opener;
    private static final int SHARES = 28;
    @Nullable Part taught;
    private final Map<UUID, Life.Where> was = new HashMap<>();
    private final Vec3 edge;
    private @Nullable Scratch drawn;
    /** They've drawn it, and shown it. */
    private boolean told;
    private Gate gate;
    private Phase phase = Phase.ARRIVES;
    private int since, away, cheered;
    /** Turns that something put a stop to, which changes nothing. For tests. */
    int stopped;
    private @Nullable Runnable again;
    private int againIn;

    // Where the turn that's on has got to.
    private List<Event> order = List.of();
    private int turn = -1, part, partSince, misses, best, games;
    private boolean theirsDone, oursDone, showsDone;
    private @Nullable HoopGame hoop;
    private final List<GateRing> shown = new ArrayList<>();

    private FieldDay(ServerLevel level, Pennant pennant, UUID owner, @Nullable School school, FieldDays.Sheet sheet, Life.Spot yard, Gate gate, Vec3 edge, boolean founders) {
        this.founders = founders;
        this.level = level;
        this.pennant = pennant;
        this.owner = owner;
        this.school = school;
        this.sheet = sheet;
        this.yard = yard;
        this.gate = gate;
        this.edge = edge;
    }

    // ---- Before it ----

    static @Nullable FieldDay of(UUID owner) {
        for (FieldDay d : ALL) if (d.owner.equals(owner)) return d;
        return null;
    }

    static boolean in(YardChild c) {
        return ALL.stream().anyMatch(d -> d.visitors.contains(c) || c.life() != null && (d.team.containsValue(c.life()) || d.phase == Phase.ARRIVES && c.life().equals(d.opener)));
    }

    /** Nobody changes what their children wear once the third has been set down. */
    static boolean dressed(UUID owner) {
        return locks(owner) && of(owner).phase == Phase.PLAYS;
    }

    /** Nor moves where any of them lives in the middle of it. */
    static boolean locks(UUID owner) {
        FieldDay d = of(owner);
        return d != null && d.phase != Phase.LEAVES && d.phase != Phase.OVER;
    }

    static List<YardChild> theirs(ServerLevel level, UUID owner) {
        Lives lives = Lives.of(level.getServer());
        return lives.ofOwner(owner).stream().filter(l -> l.freed && l.where() == Life.Where.HOME).map(lives::body).filter(c -> c != null && c.awake()).toList();
    }

    /** What there is to have an event at. Plinths don't count. */
    static List<Event> events(ServerLevel level, Vec3 yard) {
        Things t = Things.look(level, yard);
        List<Event> all = new ArrayList<>();
        java.util.function.BiConsumer<Kind, List<Vec3>> add = (k, by) -> {
            if (!by.isEmpty()) all.add(new Event(k, by, false));
        };
        add.accept(Kind.SLIDE, t.first().slides().stream().flatMap(s -> java.util.stream.Stream.of(s.base(), s.foot())).toList());
        add.accept(Kind.PERCH, perches(level, t).stream().map(Playthings.Perch::top).toList());
        add.accept(Kind.POND, t.ponds().stream().flatMap(p -> p.bank().stream()).toList());
        add.accept(Kind.SAND, t.sands().stream().map(Things.Sand::middle).toList());
        add.accept(Kind.HIDE, t.hides().stream().flatMap(h -> java.util.stream.Stream.of(h.one(), h.other())).toList());
        add.accept(Kind.CLIMB, t.climbs().stream().map(Things.Climb::foot).toList());
        add.accept(Kind.BELL, t.bells().stream().flatMap(b -> b.beside().stream()).toList());
        add.accept(Kind.FLOWERS, t.flowers().stream().flatMap(f -> f.beside().stream()).toList());
        return all;
    }

    static List<Playthings.Perch> perches(ServerLevel level, Things t) {
        return t.first().perches().stream().filter(p -> !(level.getBlockState(net.minecraft.core.BlockPos.containing(p.top().add(0, -0.1, 0))).getBlock() instanceof Plinth)).toList();
    }

    /** Which school's next, or the mirror's. Null if there isn't one, and then whoever asked is told why, or one of the children draws what's missing. */
    static @Nullable FieldDay begins(ServerPlayer p, Pennant pennant, @Nullable School school, boolean mirror) {
        ServerLevel level = p.level();
        FieldDay on = of(p.getUUID());
        if (on != null) {
            if (on.phase != Phase.LEAVES) return null;
            on.off();
        }
        Life.Spot yard = Lives.of(level.getServer()).yard(p.getUUID());
        if (yard == null || !Lives.inYard(yard, level, pennant.blockPosition())) {
            Gifts.says(p, "pennant_yard");
            return null;
        }
        List<YardChild> all = theirs(level, p.getUUID());
        FieldDays.Sheet sheet = FieldDays.of(level.getServer()).sheet(p.getUUID());
        boolean founders = school == null && !mirror && Founders.next(sheet);
        // Whoever opens the yard's own day comes home for it.
        Life opens = founders ? Founders.first(level.getServer(), p.getUUID()) : null;
        int many = all.size() + (opens != null && opens.where() == Life.Where.SCHOOL ? 1 : 0);
        if (many < TEAM - 1 || many < TEAM && all.stream().map(c -> Lives.of(level.getServer()).get(c.life())).noneMatch(l -> l != null && FieldDays.Kid.of(l).raised().twice())) {
            // More of them, please.
            all.stream().filter(c -> Plays.asked(c) == null).findFirst().ifPresent(c -> Plays.draws(c, level, Scratch.Of.CHILDREN));
            Gifts.says(p, "pennant_three");
            return null;
        }
        List<Event> events = events(level, yard.at());
        List<Gate> gates = Gate.round(level, yard.at(), Playthings.REACH - 2);
        Scratch.Of missing = founders ? gates.isEmpty() ? Scratch.Of.POSTS : Founders.missing(level, yard.at(), sheet.founding().events()) : null;
        if (founders && (missing != null || Founders.chalked(p.getUUID()).isEmpty())) {
            // Not till they're all there to be set down at.
            if (missing == null) Founders.tick(p);
            else if (all.stream().noneMatch(c -> Plays.draws(c, level, missing))) Gifts.says(p, "founders_more");
            else Gifts.says(p, "pennant_draws");
            if (missing != null || Founders.chalked(p.getUUID()).isEmpty()) return null;
        }
        if (!founders && (gates.isEmpty() || events.size() < KINDS)) {
            Scratch.Of wants = gates.isEmpty() ? Scratch.Of.POSTS : events.stream().noneMatch(e -> e.kind == Kind.SLIDE) ? Scratch.Of.STEPS : Scratch.Of.PERCH;
            if (all.stream().noneMatch(c -> Plays.draws(c, level, wants))) Gifts.says(p, "pennant_more");
            else Gifts.says(p, "pennant_draws");
            return null;
        }
        if (school == null && !mirror && !founders) {
            mirror = sheet.mirrored();
            if (!mirror) school = School.of(Math.min(sheet.won(), School.values().length - 1));
        }
        if (mirror && !sheet.mayMirror()) {
            Gifts.says(p, "pennant_mirror");
            return null;
        }
        // From the edge of it, where nobody's looking if there's anywhere like that.
        Vec3 edge = OldFriends.edge(level, yard.at(), pennant.position());
        if (edge == null) {
            Gifts.says(p, "pennant_room");
            return null;
        }
        FieldDay d = new FieldDay(level, pennant, p.getUUID(), mirror ? null : school, sheet, yard, gates.getFirst(), edge, founders);
        if (founders) {
            List<Scratch> chalked = Founders.chalked(p.getUUID());
            for (int i = 0; i < chalked.size(); i++) d.events.add(new Event(sheet.founding().events().get(i).kind, List.of(chalked.get(i).position()), false, sheet.founding().events().get(i)));
        } else d.events.addAll(events);
        for (Life l : Lives.of(level.getServer()).ofOwner(d.owner)) if (l.freed) d.kids.put(l.id, FieldDays.Kid.of(l));
        d.come();
        ALL.add(d);
        return d;
    }

    private void come() {
        boolean[] leads = {!founders || !opens()};
        // One from each, or as many of one; and yours if you have any there.
        List<YardChild> all = new ArrayList<>();
        if (founders) for (School s : School.values()) {
            Life l = Pupils.at(level, owner, s).stream().findFirst().orElse(null);
            all.add(l == null ? s.child(level, 0) : like(l));
        } else {
            List<Life> yours = school == null ? List.of() : Pupils.at(level, owner, school);
            // Yours come last: whoever's first has all the talking to do.
            for (int i = 0; i < TEAM; i++) all.add(school == null ? copy(sheet.best().get(i)) : i < TEAM - yours.size() ? school.child(level, i) : like(yours.get(i - TEAM + yours.size())));
        }
        for (int i = 0; i < all.size(); i++) {
            YardChild c = all.get(i);
            Vec3 at = Hops.nearest(level, edge, 4, v -> visitors.stream().allMatch(o -> o.position().distanceTo(v) > 0.8));
            c.snapTo(at == null ? edge : at, 0, 0);
            c.livesAt(yard.at());
            level.addFreshEntity(c);
            visitors.add(c);
            Vec3 by = pennant.position().add(Vec3.directionFromRotation(0, 360f / all.size() * i).scale(founders ? 2.6 : 1.6));
            List<Step> in = new ArrayList<>(List.of(Moves.until(Acts.IDLE, () -> leads[0], OPENS), Steps.doing(Acts.IDLE, 4 + 14 * i, null), (x, w) -> {
                Vec3 to = Moves.near(w, x, by, 0, 2);
                if (to != null) x.goes(w, to);
                return Step.How.DONE;
            }, Steps.doing(Acts.WAVE, 24, pennant.position())));
            // She knows you.
            ServerPlayer you = you();
            if (pupils.containsValue(c)) in.add(2, Steps.doing(Acts.WAVE, 24, you == null ? null : you.position()));
            c.starts(in, null);
        }
        if (founders) leader = leads;
        note(1);
    }

    private YardChild like(Life l) {
        YardChild c = Pupils.like(level, l);
        pupils.put(l.id, c);
        return c;
    }

    private YardChild copy(FieldDays.Kid k) {
        YardChild c = Yard.CHILD.get().create(level, EntitySpawnReason.COMMAND);
        c.addTag(Tricks.PASSING);
        c.freed(true);
        c.face(2);
        c.leaning(k.lean());
        for (Part p : k.on()) c.wear(p.place, p, Math.clamp(k.gifts().getOrDefault(p, 1), 1, Part.LARGEST));
        c.temperament(k.temperament());
        return c;
    }

    /** The first of yours to have signed carries the pennant in from the edge, with all of them after her. She comes home from school for it. False if she can't. */
    private boolean opens() {
        Life l = Founders.first(level.getServer(), owner);
        if (l != null && l.where() == Life.Where.SCHOOL) Pupils.home(level, l, null);
        opener = l != null && l.where() == Life.Where.HOME && body(l.id) != null ? l.id : null;
        return opener != null;
    }

    private void leads() {
        if (opened || leader[0]) return;
        YardChild c = body(opener);
        if (c == null) {
            leader[0] = true;
            return;
        }
        opened = c.starts(List.of(Steps.doing(Acts.CHEER, 16, pennant.position()), Floors.ifCan(edge, 0, 4), Steps.doing(Acts.WAVE, 24, edge), Steps.then(() -> {
            Toy.over(level, c, Toy.What.PENNANT, 0.55);
            leader[0] = true;
        }), Floors.ifCan(pennant.position(), 0.8, 2), Steps.doing(Acts.CHEER, 32, pennant.position())), () -> opened = false);
    }

    // ---- How well each does ----

    int theirScore(Event e) {
        if (founders) return Founders.SCORE;
        if (school != null) return school.score + pupils.size();
        // As well as whoever it was did, or as the best of them would have.
        for (FieldDays.Kid k : sheet.best()) if (k.did().equals(e.kind.name())) return score(e.kind, k, null, null);
        return sheet.best().stream().mapToInt(k -> score(e.kind, k, null, null)).max().orElse(0);
    }

    int rally() {
        return founders ? Founders.RALLY : school != null ? school.rally : Math.max(School.HILL.rally, sheet.rally());
    }

    /** What they're best at: a school's own event, or for the mirror's, the one that was won most narrowly. */
    Kind theirKind() {
        return school != null ? school.best : sheet.best().stream().filter(k -> !k.did().isEmpty() && k.by() > 0).min(Comparator.comparingInt(FieldDays.Kid::by)).map(k -> Kind.valueOf(k.did())).orElse(Kind.SLIDE);
    }

    /** What she's cut from is good at that. */
    static boolean stone(Kind kind, FieldDays.Kid k) {
        return !k.raised().stone().isEmpty() && k.raised().stone().equals(STONES.get(kind));
    }

    /** She can do some trick that is, with the part or only by having been told of it. */
    static boolean tricked(Kind kind, FieldDays.Kid k) {
        List<Part> suits = kind == Kind.OVER ? School.RAIN.suits : kind == Kind.THROW ? School.PAPER.suits : SUITS.getOrDefault(kind, List.of());
        return k.on().stream().anyMatch(suits::contains) || k.raised().handed().stream().anyMatch(suits::contains);
    }

    /** The whole of it: nothing here is left to chance. */
    static int score(Kind kind, FieldDays.Kid k, @Nullable List<Part> suits, @Nullable String trick) {
        int s = 10;
        s += kind.favours == 0 ? 6 - 2 * Math.abs(k.lean()) : 2 * kind.favours * k.lean();
        for (Part p : k.on()) {
            int gifts = k.gifts().getOrDefault(p, 1), size = Math.clamp(gifts, 1, Part.LARGEST), better = Math.clamp(gifts - Part.LARGEST, 0, Part.MOST - Part.LARGEST);
            if ((suits != null ? suits : SUITS.getOrDefault(kind, List.of())).contains(p)) s += 4 + size - 1 + better / 2;
            else if (COSTS.getOrDefault(kind, List.of()).contains(p.cost)) s -= better > 0 ? 6 : 3;
        }
        // One handed down is a part of size one that she hasn't got on. If she has, it's only that one.
        for (Part p : k.raised().handed()) if (!k.on().contains(p)) {
            if ((suits != null ? suits : SUITS.getOrDefault(kind, List.of())).contains(p)) s += 4;
            else if (COSTS.getOrDefault(kind, List.of()).contains(p.cost)) s -= 3;
        }
        if (trick != null && k.tricks().contains(trick)) s += 2;
        s += kind.rank(k.raised());
        if (stone(kind, k)) s += 2;
        return s;
    }

    /** For tests: she's become something else. */
    void is(UUID child, FieldDays.Raised to) {
        kids.computeIfPresent(child, (id, k) -> k.raised(to));
    }

    FieldDays.Kid kid(UUID child) {
        return kids.get(child);
    }

    int score(Event e, UUID child) {
        if (e.both != null) return Founders.score(e.both, kids.get(child));
        // The second of two is where a player who comes of players does best.
        boolean second = kids.get(child).raised().further() && order.stream().filter(x -> child.equals(team.get(x))).skip(1).anyMatch(e::equals);
        return score(e.kind, kids.get(child), e.theirs && school != null ? school.suits : null, school == null ? null : school.trick()) + (second ? 2 : 0);
    }

    // ---- Each tick ----

    static void tick(ServerLevel level) {
        for (FieldDay d : List.copyOf(ALL)) if (d.level == level) d.tick();
    }

    static void clear() {
        ALL.clear();
    }

    private @Nullable ServerPlayer you() {
        return level.getPlayerByUUID(owner) instanceof ServerPlayer p && p.isAlive() ? p : null;
    }

    private void phase(Phase to) {
        phase = to;
        since = 0;
    }

    private void tick() {
        since++;
        ServerPlayer p = you();
        away = p == null || p.position().distanceTo(pennant.position()) > FAR ? away + 1 : 0;
        if (pennant.isRemoved() || away > AWAY || visitors.stream().anyMatch(YardChild::isRemoved)) {
            off();
            return;
        }
        if (again != null && --againIn <= 0) {
            Runnable now = again;
            again = null;
            now.run();
        }
        switch (phase) {
            case ARRIVES -> {
                leads();
                if (since < (founders ? ARRIVES + OPENS : ARRIVES) && !visitors.stream().allMatch(c -> c.playing() == null || c.playing() != YardChild.Play.GAME)) return;
                if (!founders) draws();
                told |= founders;
                phase(Phase.CHOOSES);
                for (Life l : Lives.of(level.getServer()).ofOwner(owner)) was.put(l.id, l.where());
                if (founders) says("founders_come");
                else says("day_come", theirKind().title());
                gathers();
            }
            case CHOOSES -> {
                // A line at a time: no more than that fits on a screen.
                if (since == TELLS) says(founders ? "founders_carry" : "day_carry");
                if (!founders && !sketching && since % 5 == 0) sketch.run();
                shares();
                if (since % 20 == 0) clears();
                waits(visitors);
                chooses();
            }
            case PLAYS -> plays();
            case LEAVES -> {
                offers();
                if (!stays()) left++;
                if (left > LEAVES || left > 0 && visitors.stream().allMatch(c -> c.playing() == null)) off();
            }
            default -> {}
        }
    }

    /** The first of them scratches what they've come to play on the ground. */
    private void draws() {
        YardChild c = visitors.getFirst();
        Vec3 at = Plays.ground(c, level);
        if (at == null) at = Hops.nearest(level, pennant.position(), 4, v -> v.distanceTo(pennant.position()) > 1.5);
        if (at == null) at = pennant.position();
        Vec3 on = at;
        events.addFirst(new Event(theirKind(), List.of(at), true));
        sketch = () -> {
            // If she was in the air, or something stopped her, she has another go at it.
            if (drawn != null || tries >= GIVES_UP || !c.starts(List.of(Moves.beside(x -> on, 0.8, 1.8), Steps.then(() -> drawn = Scratch.put(level, c, pictures(), on, c.getYRot(), () -> phase == Phase.OVER, null)), Steps.doing(Acts.DRAW, Scratch.DRAWS, on), Steps.doing(Acts.TEACH, 30, on), Steps.then(() -> told = true), back()), () -> {
                tries++;
                told = told || drawn != null || tries >= GIVES_UP;
                sketching = told;
            })) return;
            sketching = true;
        };
        sketch.run();
    }

    private Scratch.Of pictures() {
        return school != null ? school.picture : switch (theirKind()) {
            case POND, OVER -> Scratch.Of.WATER;
            case BELL -> Scratch.Of.BELL;
            case SAND -> Scratch.Of.SAND;
            case PERCH -> Scratch.Of.PERCH;
            case HIDE -> Scratch.Of.COLUMN;
            case CLIMB, THROW -> Scratch.Of.LADDER;
            case FLOWERS -> Scratch.Of.FLOWERS;
            default -> Scratch.Of.STEPS;
        };
    }

    /** Everybody who's at home comes to see who they are, and stays by till it's known who's in it. */
    private void gathers() {
        for (YardChild c : theirs(level, owner)) if (c.life() != null && !team.containsValue(c.life())) c.startsSoon(List.of(Steps.doing(Acts.LOOK, 4 + level.getRandom().nextInt(16), pennant.position()), back(), new Watches()));
    }

    /** Nobody who isn't in it stands where one of yours is to be set down, or goes off where you'd have to look for her. */
    private void clears() {
        for (YardChild c : visitors) if (told && c.playing() == YardChild.Play.GAME && c.act() == Acts.IDLE && !c.airborne() && inTheWay(c.position())) c.starts(List.of(back(), new Watches()), null);
        for (YardChild c : theirs(level, owner)) if (!team.containsValue(c.life()) && !c.airborne() && (c.playing() != YardChild.Play.GAME || c.act() == Acts.IDLE) && (inTheWay(c.position()) || c.position().distanceTo(pennant.position()) > ROUND + 1.5 || c.playing() == null)) c.starts(List.of(back(), new Watches()), null);
    }

    private boolean inTheWay(Vec3 at) {
        return events.stream().anyMatch(e -> e.from(at) < (e.theirs ? CLEAR : 1));
    }

    /** Anybody who isn't doing anything stands and watches. */
    private void waits(List<YardChild> all) {
        for (YardChild c : all) if (c != null && c.playing() == null && !c.airborne()) c.starts(List.of(new Watches()), null);
    }

    private final class Watches implements Step {
        private boolean begun;

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (phase == Phase.OVER || phase == Phase.LEAVES) return How.DONE;
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            YardChild on = performer();
            ServerPlayer p = you();
            if (on != null && on != c) c.faces(on.position(), 12);
            else if (p != null) c.faces(p.position(), 12);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    private @Nullable YardChild performer() {
        if (phase != Phase.PLAYS || turn < 0 || turn >= order.size()) return null;
        return part == 0 ? visitor(turn) : body(team.get(order.get(turn)));
    }

    private YardChild visitor(int n) {
        return visitors.get(n % visitors.size());
    }

    private @Nullable YardChild body(@Nullable UUID id) {
        Lives lives = Lives.of(level.getServer());
        Life l = lives.get(id);
        return l == null ? null : lives.body(l);
    }

    private List<YardChild> ours() {
        return team.values().stream().distinct().map(this::body).filter(java.util.Objects::nonNull).toList();
    }

    // ---- Choosing ----

    private void chooses() {
        Lives lives = Lives.of(level.getServer());
        for (Life l : lives.ofOwner(owner)) {
            Life.Where before = was.put(l.id, l.where());
            // Somebody who may be in two is only being taken from the one to the other.
            if (l.where() != Life.Where.HOME && !(l.where() == Life.Where.CARRIED && twice(l.id))) team.values().removeIf(l.id::equals);
            YardChild c = lives.body(l);
            if (before != Life.Where.CARRIED || l.where() != Life.Where.HOME || c == null || !kids.containsKey(l.id)) continue;
            Event e = events.stream().filter(x -> x.from(c.position()) <= AT).min(Comparator.comparingDouble(x -> x.from(c.position()))).orElse(null);
            if (e == null) {
                team.values().removeIf(l.id::equals);
                says(founders ? "founders_where" : "day_where");
                continue;
            }
            puts(e, l.id);
            if (phase != Phase.CHOOSES) return;
        }
        waits(ours());
    }

    /** Whether she may be in two: she has the player's move, and nobody else is in two already. */
    private boolean twice(UUID child) {
        return kids.containsKey(child) && kids.get(child).raised().twice() && team.values().stream().filter(id -> !id.equals(child)).distinct().noneMatch(id -> java.util.Collections.frequency(team.values(), id) > 1);
    }

    /** She's to be in it, instead of anybody who was. False if there's no room: one of the three has to be in the visitors' own. */
    boolean puts(Event e, UUID child) {
        if (phase != Phase.CHOOSES || !kids.containsKey(child) || !events.contains(e)) return false;
        // Nobody's ever in three: whichever she was put in first makes way.
        List<Event> had = new ArrayList<>(team.keySet().stream().filter(x -> child.equals(team.get(x))).toList());
        boolean twice = twice(child);
        had.remove(e);
        while (had.size() > (twice ? 1 : 0)) team.remove(had.removeFirst());
        team.remove(e);
        if (!founders && !e.theirs && team.keySet().stream().filter(x -> !x.theirs).count() >= TEAM - 1) {
            says("day_theirs");
            return false;
        }
        team.put(e, child);
        YardChild c = body(child);
        if (c != null) c.startsSoon(List.of(Steps.doing(Acts.CHEER, 16, null), new Watches()));
        note(1.2f);
        says(twice && had.isEmpty() ? "day_in_one" : "day_in", e.title());
        if (team.size() == TEAM) begins();
        return true;
    }

    /** Theirs, then the two that were chosen, and the hoop to end with. */
    private void begins() {
        // As they are now, and nothing's changed after this.
        for (Life l : Lives.of(level.getServer()).ofOwner(owner)) if (kids.containsKey(l.id)) kids.put(l.id, FieldDays.Kid.of(l));
        order = new ArrayList<>(team.keySet().stream().sorted(Comparator.comparingInt(e -> e.theirs ? 0 : 1)).toList());
        order.add(new Event(Kind.HOOP, List.of(gate.middle()), false));
        phase(Phase.PLAYS);
        // Everybody, whether she's in it or not: anyone left standing at a thing would be in the way of it.
        for (YardChild c : theirs(level, owner)) c.startsSoon(List.of(Steps.doing(Acts.CHEER, 16, null), back()));
        next();
    }

    private void next() {
        turn++;
        part = -1;
        misses = best = games = 0;
        hoop = null;
        if (turn >= order.size()) {
            ends();
            return;
        }
        says("day_event", order.get(turn).title());
        part(0);
    }

    private void part(int to) {
        part = to;
        again = null;
        partSince = 0;
        theirsDone = oursDone = showsDone = false;
    }

    /** Sneaking at one of the visitors with a child on your back means there, beside her: they stand about their drawing, and it's easily done. */
    static void setsDown(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getTarget() instanceof YardChild c) || !p.isSecondaryUseActive() || !e.getItemStack().isEmpty() || Carry.looks(p) == null) return;
        FieldDay d = of(p.getUUID());
        if (d == null || !d.visitors.contains(c)) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS_SERVER);
        if (e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        Vec3 at = Hops.nearest(d.level, c.position(), 2, v -> v.distanceTo(c.position()) > 0.8 && !Moves.taken(d.level, v, c));
        if (at != null) Carry.down(p, at);
    }

    // ---- Playing ----

    private void plays() {
        partSince++;
        Event e = order.get(turn);
        if (e.kind == Kind.HOOP && part < 2) {
            hoops(e);
            return;
        }
        YardChild on = visitor(turn), our = body(team.get(e));
        waits(visitors.stream().filter(c -> part % 2 != 0 || c != on || partSince > 1).toList());
        // All of the owner's come and watch, so that nobody's in the way.
        waits(theirs(level, owner).stream().filter(c -> part != 1 || c != our || partSince > 1).toList());
        switch (part) {
            // The visitors go first.
            case 0 -> {
                if (partSince == CLEARS) performs(on, e, () -> theirsDone = true);
                if (theirsDone || partSince > turnTicks()) part(1);
            }
            case 1 -> {
                if (our == null) oursDone = true;
                else if (partSince == 1) performs(our, e, () -> oursDone = true);
                if (!oursDone && partSince <= turnTicks()) return;
                int ours = score(e, team.get(e)), theirs = theirScore(e);
                settles(new Result(e, team.get(e), ours, theirs, ours > theirs));
            }
            // How it went.
            case 2 -> {
                if (partSince <= LOOKS) return;
                Result r = results.getLast();
                if (r.won || school == null) next();
                else part(3);
            }
            // Lost: they show her how it's done.
            case 3 -> shows(e);
            default -> {}
        }
    }

    /** Two moves take their time. */
    private int turnTicks() {
        return founders ? 2 * TURN : TURN;
    }

    private void settles(Result r) {
        results.add(r);
        part(2);
        note(r.won ? 1.5f : 0.7f);
        says(r.won ? "day_won" : "day_lost", r.event.title());
        YardChild on = visitor(turn), our = body(r.child);
        on.startsSoon(List.of(Steps.doing(r.won ? Acts.CLAP : Acts.CHEER, LOOKS - 6, our == null ? null : our.position())));
        for (YardChild c : ours()) c.startsSoon(List.of(Steps.doing(r.won ? c == our || our == null ? Acts.GLAD : Acts.CHEER : Acts.CLAP, r.won ? YardChild.GLADDENS : 24, on.position())));
    }

    /** She does it again, slowly, and whoever lost it watches, tries it, falls over and knows it. */
    private void shows(Event e) {
        YardChild on = visitor(turn), who = body(team.get(e));
        if (who == null) who = ours().stream().filter(c -> !c.knows(school.trick())).findFirst().orElse(ours().isEmpty() ? null : ours().getFirst());
        if (who == null) {
            next();
            return;
        }
        YardChild learns = who;
        if (partSince == 1) {
            // Said now, whatever becomes of the showing of it.
            Tricks.learnt(level, learns, school.trick());
            // From wherever she is, if there's no way to her: it has to be shown.
            on.startsSoon(List.of(Floors.ifCan(learns.position(), 0.9, 2.5), Steps.doing(Acts.TEACH, 30, learns.position()), Steps.doing(Acts.CHEER, 16, learns.position()), Steps.then(() ->
                    learns.startsSoon(List.of(Steps.doing(Acts.AIM, 20, on.position()), Moves.falls(null), Steps.doing(Acts.GLAD, YardChild.GLADDENS, on.position()), Steps.then(() -> showsDone = true))))));
            says("day_shown");
        }
        if (showsDone || partSince > TURN / 2) next();
    }

    /** She goes and does it, the way she joins anything. What she's like doing it decides nothing. */
    void performs(YardChild c, Event e, Runnable done) {
        performs(c, e, done, 0);
    }

    private void performs(YardChild c, Event e, Runnable done, int tried) {
        if (e.both != null) {
            both(c, e, done, tried);
            return;
        }
        List<Step> steps = new ArrayList<>(tried > 0 ? List.of() : Joins.first(c, level, e.by.getFirst()));
        Things t = Things.look(level, yard.at());
        // With what she has on, if it's for that. After one try that came to nothing she keeps to what anybody can do.
        List<Step> how = tried > 0 ? null : worn(c, e.kind);
        if (how == null) how = switch (e.kind) {
            case THROW -> Floors.birds(c, level, 5 + 0.5 * c.leaning(), null);
            case SLIDE -> t.first().slides().isEmpty() ? null : Plays.slides(c, level, t.first().slides().getFirst(), Plays.built(c), null);
            case OVER -> Floors.leaps(c, level, 4, null);
            case POND -> t.ponds().isEmpty() ? null : Plays.pond(c, level, c.leaning() == -3);
            case PERCH -> up(c, perches(level, t));
            case HIDE -> Plays.hide(c, level);
            case CLIMB -> Plays.climb(c, level);
            case BELL -> Plays.bell(c, level);
            case FLOWERS -> Plays.flowers(c, level);
            default -> null;
        };
        if (how != null) steps.addAll(how);
        else {
            steps.add((x, l) -> {
                Vec3 to = Moves.near(l, x, e.by.getFirst(), 0.8, 2.2);
                if (to != null) x.goes(l, to);
                return Step.How.DONE;
            });
            steps.add(Steps.doing(e.kind == Kind.SAND ? Acts.DRAW : Acts.CHEER, 40, e.by.getFirst()));
            steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        }
        steps.add(back());
        steps.add(Steps.then(done));
        // Somebody was in the way: she has another go, and after a few of those it's done with all the same.
        int in = turn, as = part;
        if (!c.starts(steps, () -> {
            // She'd done it, and has been set on something else since.
            if (turn != in || part != as || (as == 0 ? theirsDone : oursDone)) return;
            if (tried < GIVES_UP) {
                again = () -> performs(c, e, done, tried + 1);
                againIn = YardChild.LOOKS + 6;
                return;
            }
            stopped++;
            done.run();
        })) c.startsSoon(steps);
    }

    /** The visitors have both moves, as they do each other's. One of yours has whatever she has. */
    private void both(YardChild c, Event e, Runnable done, int tried) {
        FieldDays.Kid k = c.life() == null ? null : kids.get(c.life());
        List<String> has = k == null ? List.of(e.both.one.getSerializedName(), e.both.other.getSerializedName()) : k.raised().moves();
        // After a few goes that came to nothing it's done with, however well she'd have done.
        if (tried >= GIVES_UP) stopped++;
        List<Step> steps = tried >= GIVES_UP ? new ArrayList<>(List.of(Steps.doing(Acts.CHEER, 32, e.by.getFirst()))) : Founders.steps(c, level, e.both, friend(c), has.contains(e.both.one.getSerializedName()), has.contains(e.both.other.getSerializedName()));
        steps.addFirst(Moves.beside(x -> e.by.getFirst(), 0.6, 1.8));
        steps.add(back());
        steps.add(Steps.then(done));
        int in = turn, as = part;
        if (!c.starts(steps, () -> {
            if (turn != in || part != as || (as == 0 ? theirsDone : oursDone)) return;
            if (tried < GIVES_UP) {
                again = () -> performs(c, e, done, tried + 1);
                againIn = YardChild.LOOKS + 6;
                return;
            }
            stopped++;
            done.run();
        })) c.startsSoon(steps);
    }

    /** Whoever's with her in it: one of her own lot, and nobody who's to be in something if there's anybody else. */
    private @Nullable YardChild friend(YardChild of) {
        List<YardChild> all = visitors.contains(of) ? visitors : theirs(level, owner);
        return all.stream().filter(c -> c != of && !c.airborne()).min(Comparator.<YardChild>comparingInt(c -> c.life() != null && team.containsValue(c.life()) ? 1 : 0).thenComparingDouble(c -> c.distanceToSqr(of))).orElse(null);
    }

    private @Nullable List<Step> worn(YardChild c, Kind kind) {
        for (Part.Place at : Part.Place.values()) {
            Part p = c.worn(at);
            // Hers is good off a climb as well, and that isn't what they're here to see.
            if (p == Part.LEAF_HAT && kind == Kind.SLIDE) return Plays.slides(c, level, Plays.HAT + Plays.built(c) + c.reach(p));
            Activities.Activity does = p == null || !(kind == Kind.OVER ? List.of(Part.FROG) : kind == Kind.THROW ? List.of(Part.PAPER_BIRD) : SUITS.getOrDefault(kind, List.of())).contains(p) ? null : Plays.ALL.get(Floors.TRICKS.get(p));
            List<Step> steps = does == null ? null : does.choose(c, level);
            if (steps != null) return steps;
        }
        return null;
    }

    /** To somewhere round the pennant, out of the way of whoever's next. */
    private Step back() {
        return (x, l) -> {
            List<Vec3> all = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                Vec3 v = Hops.nearest(l, pennant.position().add(Vec3.directionFromRotation(0, i * 45 + (i / 8) * 20).scale(1.4 + 0.7 * (i / 8))), 1, at -> !Moves.taken(l, at, x));
                if (v != null && !inTheWay(v) && v.distanceTo(pennant.position()) > 0.8 && v.distanceTo(pennant.position()) <= ROUND) all.add(v);
            }
            all.sort(Comparator.comparingDouble(v -> v.distanceToSqr(x.position())));
            for (Vec3 v : all.subList(0, Math.min(8, all.size()))) if (x.goes(l, v)) return Step.How.DONE;
            Vec3 to = Moves.near(l, x, pennant.position(), 1, 4);
            if (to != null) x.goes(l, to);
            return Step.How.DONE;
        };
    }

    private @Nullable List<Step> up(YardChild c, List<Playthings.Perch> all) {
        // The lowest, which is the least trouble to get to, unless somebody's there.
        for (Playthings.Perch p : all.stream().sorted(Comparator.comparingDouble(p -> p.top().y)).toList()) for (Vec3 side : p.beside())
            if (!Moves.taken(level, p.top(), c) && !Moves.taken(level, side, c) && Hops.route(level, c.position(), side, Moves.home(c), List.of()) != null) return List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.doing(Poses.KING, 80, null), Steps.hopTo(side));
        return null;
    }

    /** The visitors show as many rings as they can keep up, and then it's the owner's go, with one of them to roll it back. */
    private void hoops(Event e) {
        YardChild on = visitors.getFirst();
        if (part == 0) {
            waits(visitors);
            waits(theirs(level, owner));
            if (partSince == 1) {
                if (!gate.stands(level)) Gate.round(level, yard.at(), Playthings.REACH - 2).stream().findFirst().ifPresent(g -> gate = g);
                HoopGame.clears(level, gate);
            }
            if (partSince <= 5 * rally() && partSince % 5 == 0) {
                shown.add(GateRing.put(level, gate, shown.size()));
                level.playSound(null, gate.middle().x, gate.middle().y, gate.middle().z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.35f, 0.8f + 0.05f * shown.size());
            }
            if (partSince < 5 * rally() + SHOWS) return;
            shown.forEach(GateRing::discard);
            shown.clear();
            says("day_hoop", rally());
            part(1);
            return;
        }
        waits(visitors.stream().filter(c -> c != on).toList());
        waits(theirs(level, owner));
        if (hoop != null && HoopGame.of(on) == hoop) {
            best = Math.max(best, hoop.rings());
            misses = Math.max(misses, hoop.missed());
            if (best > rally() || misses >= MISSES) rallied(best);
            return;
        }
        // Not begun yet, or they walked off for a moment.
        if (hoop != null && ++games > MISSES || partSince > 4 * TURN) {
            rallied(best);
            return;
        }
        if (on.airborne() || partSince % 20 != 1) return;
        ServerPlayer p = you();
        if (p == null) return;
        // Too far off for it to be sent to: they wait, and say where it is.
        if (hoop == null && p.position().distanceTo(gate.middle()) > CALLED) {
            if (partSince % 100 == 1) says("day_posts");
            return;
        }
        // Some of the children have got to it first.
        HoopGame.clears(level, gate);
        on.wear(Part.Place.HANDS, Part.HOOP, 1);
        hoop = HoopGame.start(level, on, gate, p);
        if (hoop == null && partSince > turnTicks()) rallied(best);
    }

    /** That many rings were got. */
    void rallied(int rings) {
        if (phase != Phase.PLAYS || order.get(turn).kind != Kind.HOOP || part >= 2) return;
        if (hoop != null) hoop.finish();
        HoopGame.clears(level, gate);
        hoop = null;
        shown.forEach(GateRing::discard);
        shown.clear();
        best = rings;
        settles(new Result(order.get(turn), null, rings, rally(), rings > rally()));
    }

    // ---- After it ----

    boolean won() {
        long won = results.stream().filter(Result::won).count();
        if (founders) return won >= Founders.WINS;
        return won >= 3 || won >= 2 && results.stream().anyMatch(r -> r.won && r.event.kind == Kind.HOOP);
    }

    /** She's in the middle of it, and is to come home when it's over. */
    boolean keeps(UUID pupil) {
        if (!pupils.containsKey(pupil) || phase == Phase.LEAVES || phase == Phase.OVER) return false;
        called.add(pupil);
        return true;
    }

    /** She isn't going back with them. Where whoever looked like her was, or null if there's nobody here like that. */
    @Nullable Vec3 leaves(UUID pupil) {
        YardChild c = pupils.remove(pupil);
        if (c == null) return null;
        visitors.remove(c);
        Vec3 at = c.position();
        c.discard();
        return at;
    }

    /** What she's best at she has taught the rest of them, and they all show it. */
    private void shares() {
        if (shared || !told || visitors.stream().anyMatch(c -> c.airborne() || c.playing() != null && c.act() != Acts.IDLE)) return;
        shared = true;
        Lives lives = Lives.of(level.getServer());
        int wait = 0;
        for (Map.Entry<UUID, YardChild> e : pupils.entrySet()) {
            Life l = lives.get(e.getKey());
            Part does = l == null ? null : Pupils.practised(l);
            if (does == null) continue;
            ServerPlayer p = you();
            Vec3 to = p == null ? null : p.position();
            e.getValue().starts(List.of(Steps.doing(Pupils.looks(does), SHARES, to), Steps.doing(Acts.CHEER, 16, to)), null);
            for (YardChild c : visitors) if (!pupils.containsValue(c) || pupils.size() == TEAM && c != e.getValue()) c.starts(List.of(Steps.doing(Acts.LOOK, SHARES / 2 + 4 * wait++, e.getValue().position()), Steps.doing(Pupils.looks(does), SHARES, to)), null);
            taught = does;
            return;
        }
    }

    // ---- And who goes with them ----

    /** They don't go while you've a child on your back beside them, or somebody's there who may be going too. */
    private boolean stays() {
        if (school == null || offered != null) return school != null;
        ServerPlayer p = you();
        Carry.Carried on = p == null ? null : Carry.looks(p);
        Life l = on == null ? null : Lives.of(level.getServer()).get(on.id());
        return since < STAYS || l != null && l.freed && p.position().distanceTo(pennant.position()) <= WAITS;
    }

    /** One set down among them as they go might be going too, if you say so. */
    private void offers() {
        if (school == null) return;
        Lives lives = Lives.of(level.getServer());
        ServerPlayer p = you();
        if (since == TELLS && sheet.won() < 3 && lives.ofOwner(owner).stream().noneMatch(l -> l.where() == Life.Where.SCHOOL)) says("school_how");
        if (offered != null) {
            Life l = lives.get(offered);
            YardChild c = l == null ? null : lives.body(l);
            if (c == null || l.where() != Life.Where.HOME) offered = null;
            else if (p == null || p.position().distanceTo(c.position()) > WAITS) {
                offered = null;
                c.startsSoon(List.of(Steps.doing(Acts.WAVE, 24, pennant.position())));
            }
        }
        for (Life l : lives.ofOwner(owner)) {
            Life.Where before = was.put(l.id, l.where());
            YardChild c = lives.body(l);
            if (before != Life.Where.CARRIED || l.where() != Life.Where.HOME || c == null || !l.freed || p == null || visitors.stream().noneMatch(v -> v.position().distanceTo(c.position()) <= AT)) continue;
            if (Pupils.at(level, owner, school).size() >= Pupils.MOST) {
                c.startsSoon(List.of(Steps.doing(Acts.SHAKE, 16, p.position())));
                says("school_full");
                continue;
            }
            offered = l.id;
            c.startsSoon(List.of(Steps.doing(Acts.IDLE, 8, p.position()), Steps.doing(Poses.NOD, 20, p.position()), new Offers(l.id)));
            says("school_tap");
        }
    }

    /** By them, looking up at you, till it's settled one way or the other. */
    private final class Offers implements Step {
        private final UUID who;
        private boolean begun;

        private Offers(UUID who) {
            this.who = who;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (!who.equals(offered) || phase != Phase.LEAVES) return How.DONE;
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            ServerPlayer p = you();
            if (p != null) c.faces(p.position(), 12);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    /** A tap on her while she's waiting to know: off she goes with them. False if that isn't what it was. */
    static boolean sendsOff(ServerPlayer p, YardChild c) {
        FieldDay d = of(p.getUUID());
        return d != null && d.phase == Phase.LEAVES && d.school != null && c.life() != null && c.life().equals(d.offered) && d.sends(p, c);
    }

    private boolean sends(ServerPlayer p, YardChild c) {
        Lives lives = Lives.of(level.getServer());
        Life l = lives.get(offered);
        offered = null;
        if (l == null || Pupils.at(level, owner, school).size() >= Pupils.MOST) return false;
        YardChild goes = Pupils.like(level, l);
        goes.snapTo(c.position(), c.getYRot(), 0);
        goes.yBodyRot = goes.yHeadRot = c.getYRot();
        goes.livesAt(yard.at());
        lives.leaves(level, l, c.position());
        // What's kept of her has gone already, whatever becomes of this one.
        lives.goesToSchool(l, school);
        level.addFreshEntity(goes);
        for (YardChild v : visitors) v.starts(List.of(Steps.doing(Acts.CHEER, 16, goes.position()), new Lingers(), away()), null);
        visitors.add(goes);
        pupils.put(l.id, goes);
        goes.starts(List.of(Steps.doing(Acts.WAVE, 24, p.position()), new Lingers(), away()), null);
        note(1.6f);
        says("school_goes");
        return true;
    }

    /** Till they go. */
    private final class Lingers implements Step {
        private boolean begun;

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (!stays()) return How.DONE;
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            ServerPlayer p = you();
            if (p != null) c.faces(p.position(), 12);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    /** To where they came in from. */
    private Step away() {
        return (x, l) -> {
            Vec3 to = Moves.near(l, x, edge, 0, 3);
            if (to != null) x.goes(l, to);
            return Step.How.DONE;
        };
    }

    private void ends() {
        ServerPlayer p = you();
        Deeds.stood(level, results.stream().filter(r -> r.child != null).collect(java.util.stream.Collectors.groupingBy(r -> r.child, java.util.stream.Collectors.mapping(r -> r.event.kind.name(), java.util.stream.Collectors.toList()))));
        if (founders) {
            // All four have been played, and that's what a place comes of, however it went.
            FieldDays days = FieldDays.of(level.getServer());
            days.founding(owner, days.sheet(owner).founding().whenPlayed(won()));
            pennant.shows();
            note(won() ? 2 : 1);
            says(won() ? "founders_won" : "founders_lost");
        } else if (won()) {
            List<FieldDays.Kid> by = results.stream().filter(r -> r.child != null).map(r -> kids.get(r.child).did(r.event.kind, r.ours - r.theirs)).toList();
            FieldDays.of(level.getServer()).won(owner, school, by, best);
            pennant.shows();
            note(2);
            level.playSound(null, pennant.getX(), pennant.getY(), pennant.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.8f, 1.2f);
            says(school == null ? "day_mirror_won" : "day_all_won");
        } else says("day_all_lost");
        phase(Phase.LEAVES);
        for (Life l : Lives.of(level.getServer()).ofOwner(owner)) was.put(l.id, l.where());
        for (YardChild c : ours()) c.startsSoon(List.of(Steps.doing(won() ? Acts.CHEER : Acts.WAVE, 40, pennant.position())));
        for (YardChild c : visitors) c.startsSoon(List.of(Steps.doing(won() ? Acts.CLAP : Acts.WAVE, 40, p == null ? null : p.position()), new Lingers(), away()));
    }

    /** It's over, however it went. */
    void off() {
        if (phase == Phase.OVER) return;
        phase = Phase.OVER;
        ALL.remove(this);
        if (hoop != null) {
            hoop.finish();
            HoopGame.clears(level, gate);
        }
        shown.forEach(GateRing::discard);
        if (drawn != null) drawn.fades();
        for (UUID id : called) {
            Life l = Lives.of(level.getServer()).get(id);
            if (l != null) Pupils.home(level, l, leaves(id));
        }
        for (YardChild c : visitors) if (!c.isRemoved()) {
            c.puff(level);
            c.discard();
        }
    }

    /** The owner has jumped: whoever's watching cheers. */
    static void cheers(ServerPlayer p) {
        FieldDay d = of(p.getUUID());
        if (d == null || d.phase != Phase.PLAYS || p.tickCount - d.cheered < 30 && p.tickCount >= d.cheered) return;
        d.cheered = p.tickCount;
        YardChild on = d.performer();
        for (YardChild c : d.ours()) if (c != on && !c.airborne() && c.act() == Acts.IDLE) c.starts(List.of(Steps.doing(Acts.CHEER, 20, on == null ? null : on.position())), null);
    }

    /** For tests: whether it has come to your own go at the hoop, and whether somebody's being shown how. */
    boolean atTheHoop() {
        return phase == Phase.PLAYS && order.get(turn).kind == Kind.HOOP && part == 1;
    }

    boolean shows() {
        return phase == Phase.PLAYS && part == 3;
    }

    Gate gate() {
        return gate;
    }

    Phase phase() {
        return phase;
    }

    /** For filming and tests: the first three children each to an event, theirs first. */
    boolean picks() {
        if (phase != Phase.CHOOSES) return false;
        List<UUID> free = new ArrayList<>(theirs(level, owner).stream().map(YardChild::life).filter(id -> !team.containsValue(id)).toList());
        for (Event e : List.copyOf(events)) if (phase == Phase.CHOOSES && !free.isEmpty() && !team.containsKey(e) && puts(e, free.getFirst())) free.removeFirst();
        for (UUID id : List.copyOf(team.values())) if (twice(id)) for (Event e : List.copyOf(events)) if (phase == Phase.CHOOSES && !team.containsKey(e)) puts(e, id);
        return phase == Phase.PLAYS;
    }

    private void note(float pitch) {
        level.playSound(null, pennant.getX(), pennant.getY(), pennant.getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.5f, pitch);
    }

    private void says(String what, Object... with) {
        ServerPlayer p = you();
        if (p != null) Gifts.says(p, what, with);
    }
}
