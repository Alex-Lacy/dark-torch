package darktorch.garden.goat;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/** Every goat there is, saved with the world. Which of them can be seen just now is {@link Views}, and isn't saved. */
public final class Fold extends SavedData {
    private final Map<UUID, GoatRecord> goats = new LinkedHashMap<>();
    final Views views = new Views(this);
    /** Whoever is owed a red thread, because their post was undone while they were away. */
    final java.util.Set<UUID> owed = new java.util.HashSet<>();

    /** The tricks that each owner's goats know, one bit to a {@link Flourish}. */
    private final Map<UUID, Integer> tricks = new LinkedHashMap<>();

    /** Goats that couldn't be read. Nobody sees them, and they're saved again just as they were. */
    private final List<Dynamic<?>> broken = new ArrayList<>();
    /** Whether a trouble licked off again ripens the mark it left. */
    private boolean ripens = true;

    private List<Either<GoatRecord, Dynamic<?>>> all() {
        List<Either<GoatRecord, Dynamic<?>>> all = new ArrayList<>();
        for (GoatRecord g : goats.values()) all.add(Either.left(g));
        for (Dynamic<?> d : broken) all.add(Either.right(d));
        return all;
    }

    static final Codec<Fold> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.either(GoatRecord.CODEC, Codec.PASSTHROUGH).listOf().fieldOf("goats").forGetter(Fold::all),
            UUIDUtil.STRING_CODEC.listOf().optionalFieldOf("owed", List.of()).forGetter(f -> List.copyOf(f.owed)),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("tricks", Map.of()).forGetter(f -> Map.copyOf(f.tricks)),
            Codec.BOOL.optionalFieldOf("ripens", true).forGetter(f -> f.ripens)).apply(i, (saved, owed, tricks, ripens) -> {
        Fold f = new Fold();
        for (Either<GoatRecord, Dynamic<?>> one : saved) one.ifLeft(f::put).ifRight(broken -> {
            DarkTorchMod.LOGGER.error("A goat couldn't be read, and is kept as it is: {}", broken.getValue());
            f.broken.add(broken);
        });
        f.ripens = ripens;
        f.owed.addAll(owed);
        f.tricks.putAll(tricks);
        return f;
    }));

    static final SavedDataType<Fold> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_fold"), Fold::new, CODEC);

    public static Fold of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public Collection<GoatRecord> goats() {
        return List.copyOf(goats.values());
    }

    /** All of somebody's goats, with and without the bell. */
    public List<GoatRecord> of(UUID owner) {
        return goats.values().stream().filter(g -> !g.old && g.owner.equals(owner)).toList();
    }

    /** Those that haven't taken the bell. There's room for {@link Knots#FLOCK}. */
    public List<GoatRecord> young(UUID owner) {
        return of(owner).stream().filter(g -> !g.family.belled).toList();
    }

    public List<GoatRecord> elders(UUID owner) {
        return of(owner).stream().filter(g -> g.family.belled).toList();
    }

    public @Nullable GoatRecord get(UUID id) {
        return goats.get(id);
    }

    private void put(GoatRecord g) {
        g.fold = this;
        goats.put(g.id, g);
    }

    public void add(GoatRecord g) {
        put(g);
        setDirty();
    }

    /** A new kid for somebody, waiting for them at a spot with no post yet. The page and the first lick are what end its waiting (`waits = null`). */
    public GoatRecord arrive(ServerPlayer owner, BlockPos at) {
        GoatRecord g = blank(owner);
        g.name = named(owner.getUUID());
        g.waits = GlobalPos.of(owner.level().dimension(), at);
        add(g);
        return g;
    }

    /** What somebody's next goat is called until they say otherwise. */
    String named(UUID owner) {
        List<String> has = of(owner).stream().map(g -> g.name).toList();
        int n = has.size() + 1;
        while (has.contains("Goat " + n)) n++;
        return "Goat " + n;
    }

    // ---- The bell ----

    /** How many with the bell on stand in a fold at once. */
    static final int STAND = 3;
    /** Its longest clean route has to be this long. */
    static final int BELLED_AT = 12;

    /** Whether it has done enough to take the bell, and is at home to. */
    public boolean canBell(GoatRecord g) {
        return !g.old && !g.family.belled && g.home() && g.post != null && !views.knots.isLoose(g.id) && g.family.horns != Family.NONE && g.best >= BELLED_AT && g.own() > 0 && g.sure(HopKind.values()[g.own()]);
    }

    /** It takes the bell and stays, and its kid comes with one more patch on the blanket. All in one, so that there's never the one without the other. Null if it can't. */
    public @Nullable GoatRecord bells(ServerPlayer owner, GoatRecord mother) {
        return bells(owner, mother, 0);
    }

    /** The same, but nobody sees the kid for so many ticks, or until {@link Views#now}. */
    @Nullable GoatRecord bells(ServerPlayer owner, GoatRecord mother, int later) {
        if (!mother.owner.equals(owner.getUUID()) || !canBell(mother)) return null;
        GoatRecord kid = new GoatRecord(UUID.randomUUID(), mother.owner, mother.ownerName, named(mother.owner), mother.post, mother.blanket);
        kid.family.mother = mother.id;
        kid.family.generation = mother.family.generation + 1;
        kid.family.patches.addAll(mother.family.patches);
        Mark led = mother.lead < 0 ? null : mother.worn.get(Mark.Place.values()[mother.lead]);
        if (led == null) led = mother.worn.values().stream().findFirst().or(() -> mother.carried.stream().findFirst()).orElse(null);
        if (led != null) kid.family.patch(led);
        for (HopKind k : HopKind.values()) {
            if (k == HopKind.PLAIN) continue;
            // Its next try is its sixth: a teeter and a stumble, and then clean.
            if (mother.clean(k)) kid.tries[k.ordinal()] = BORN;
            if (mother.sure(k)) kid.family.reach |= 1 << k.ordinal();
        }
        mother.family.stands = standing(mother.owner) < STAND;
        mother.family.belled = true;
        if (!mother.family.stands) views.bounds(mother);
        if (views.kid(mother.id) instanceof Kid body) body.refresh();
        add(kid);
        if (later > 0) views.later(kid.id, owner.level().getServer().getTickCount() + later);
        else views.enters(kid, owner);
        return kid;
    }

    /** Tries it's born with, of whatever its mother could do. */
    private static final int BORN = 5;

    long standing(UUID owner) {
        return elders(owner).stream().filter(g -> g.family.stands).count();
    }

    /** Whether one with the bell on is among those that stand in the fold. False if there are as many there already, or it's away: its place is kept for it. */
    public boolean stands(GoatRecord elder, boolean is) {
        if (!is && !elder.home()) return false;
        if (!elder.family.belled || is == elder.family.stands || is && standing(elder.owner) >= STAND) return elder.family.belled && is == elder.family.stands;
        elder.family.stands = is;
        if (!is) views.bounds(elder);
        setDirty();
        return true;
    }

    /** It has passed the trial of a floor, or of the old goat at home (0). True the first time. */
    public boolean passes(GoatRecord g, int floor) {
        if (!g.passes(floor)) return false;
        if (views.kid(g.id) instanceof Kid body) body.refresh();
        setDirty();
        return true;
    }

    /** It has passed its mother's route: there's gold round her patch. */
    public void stitches(GoatRecord kid) {
        List<Family.Patch> all = kid.family.patches;
        if (kid.family.mother == null || all.isEmpty() || all.getLast().stitched()) return;
        all.set(all.size() - 1, new Family.Patch(all.getLast().mark(), true));
        if (views.kid(kid.id) instanceof Kid body) body.refresh();
        setDirty();
    }

    public boolean ripens() {
        return ripens;
    }

    void ripens(boolean is) {
        ripens = is;
        setDirty();
    }

    /** A kid with nothing on it yet, not kept until it's added. Its blanket is three colours of its owner's own until they're read from the skin. */
    static GoatRecord blank(ServerPlayer owner) {
        int h = owner.getUUID().hashCode();
        return new GoatRecord(UUID.randomUUID(), owner.getUUID(), owner.getGameProfile().name(), "Goat", null, new int[] {h & 0xFFFFFF, h * 31 & 0xFFFFFF, h * 961 & 0xFFFFFF});
    }

    /** What a goat may do on its hops: whatever its owner has been taught, or an old one's own. */
    List<Flourish> tricks(GoatRecord g) {
        if (g.old) return Flourish.of(g.floor) instanceof Flourish f ? List.of(f) : List.of();
        int known = tricks.getOrDefault(g.owner, 0);
        return known == 0 ? List.of() : java.util.Arrays.stream(Flourish.values()).filter(f -> (known >> f.ordinal() & 1) != 0).toList();
    }

    void learns(UUID owner, Flourish f) {
        tricks.merge(owner, 1 << f.ordinal(), (a, b) -> a | b);
        setDirty();
    }

    /** Only for tests: a goat is never lost in play. */
    void forget(UUID id) {
        goats.remove(id);
        setDirty();
    }

    /** It goes to live on a floor of the Abyss. */
    public void send(GoatRecord g, int floor) {
        g.floor = floor;
        g.went = true;
        views.gone(g.id);
        setDirty();
    }

    /** It comes home, wherever it was. */
    public void call(GoatRecord g) {
        g.floor = GoatRecord.HOME;
        g.beaded();
        views.gone(g.id);
        setDirty();
    }
}
