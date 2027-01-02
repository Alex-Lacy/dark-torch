package darktorch.darkness;

import darktorch.block.Absorption;
import darktorch.core.DarkCube;
import darktorch.core.SectionDarkness;
import darktorch.core.Zone;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * The darkness around every dark block in one level (each side keeps its own: the server for spawning,
 * crops and burning, the client for what you see).
 *
 * <p>Minecraft's light engine stores 0..15 and has no negative light, so darkness lives here instead:
 * each source floods its own field ({@link DarkCube}), the fields are merged per 16x16x16 section, and
 * the light engine's answer is reduced by it whenever light is read (see LightEngineMixin).
 *
 * <p>Block changes and chunk loads are queued from wherever they happen and applied once a tick on the
 * game thread; readers (which include chunk-meshing threads) see an immutable snapshot, so a read is
 * one volatile load and a hash lookup, and nothing at all while the level has no dark blocks.
 */
public final class DarknessField {
    /** Set on the client when Sodium is in but the hooks made for it couldn't attach: light then reaches it darkened another way (LightEngineMixin). */
    public static volatile boolean sodiumFallback;

    private static final Map<Level, DarknessField> FIELDS = new WeakHashMap<>();

    /** The client level's field, for render threads that can't afford the lookup. */
    private static volatile DarknessField client;

    public static DarknessField of(Level level) {
        DarknessField f;
        synchronized (FIELDS) {
            f = FIELDS.computeIfAbsent(level, DarknessField::new);
        }
        if (level.isClientSide()) client = f;
        return f;
    }

    /** The field of the level the player is in, or null before one loads. */
    public static DarknessField client() {
        return client;
    }

    static void forget(Level level) {
        synchronized (FIELDS) {
            DarknessField f = FIELDS.remove(level);
            if (f != null && f == client) client = null;
        }
    }

    private final Level level;

    // Game-thread state.
    private final Long2ObjectOpenHashMap<DarkCube> sources = new Long2ObjectOpenHashMap<>();
    /** Sources by chunk column, so a block change only looks at the 3x3 columns around it. */
    private final Long2ObjectOpenHashMap<LongOpenHashSet> byColumn = new Long2ObjectOpenHashMap<>();
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    private final Long2ObjectOpenHashMap<byte[]> sections = new Long2ObjectOpenHashMap<>();
    /** Abyssal range bits per section (see SectionDarkness.range). */
    private final Long2ObjectOpenHashMap<long[]> ranges = new Long2ObjectOpenHashMap<>();
    private final LongOpenHashSet dirtySources = new LongOpenHashSet();
    private final LongOpenHashSet dirtySections = new LongOpenHashSet();
    /**
     * Sections dirtied only by moving sources (a herd stepping about), merged under a time budget, oldest
     * first so none starves. Block, zone and chunk changes go in dirtySections and are merged at once.
     */
    private final it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet movedSections = new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet();
    /** Moving sources, by entity id: dark mobs, armour wearers, held and dropped dark items (both sides). */
    private final Int2ObjectOpenHashMap<DarkCube> carried = new Int2ObjectOpenHashMap<>();
    /** Moving sources whose surroundings changed (a wall, a chunk loading): re-flooded when next carried, even standing still. */
    private final IntOpenHashSet staleCarried = new IntOpenHashSet();
    /** Ticks each moving source has waited past the budget, so far ones aren't starved by a busy crowd near a player. */
    private final Int2IntOpenHashMap carryWaits = new Int2IntOpenHashMap();
    /** Darkness Singularities: huge plain spheres, by block position. */
    private final Long2ObjectOpenHashMap<Zone> zones = new Long2ObjectOpenHashMap<>();

    // Fed from any thread.
    private final ConcurrentLinkedQueue<Long> changed = new ConcurrentLinkedQueue<>();
    /** Changed positions whose light blocking changed too (so nearby sources must refill their shadows). */
    private final java.util.Set<Long> reshaped = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final ConcurrentLinkedQueue<LevelChunk> loaded = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<Long> unloaded = new ConcurrentLinkedQueue<>();

    /** Published for readers. */
    private volatile Long2ObjectMap<byte[]> snapshot = Long2ObjectMaps.emptyMap();
    /** Abyssal range, published for readers. */
    private volatile Long2ObjectMap<long[]> rangeSnapshot = Long2ObjectMaps.emptyMap();
    /** Micro suns, published for readers. */
    private volatile Zone[] suns = new Zone[0];
    /** True once any source has ever been seen; lets block changes skip the queue in levels without any. */
    private volatile boolean anySources;

    private DarknessField(Level level) {
        this.level = level;
    }

    /** Darkness (0..15) at a position. Safe from any thread. */
    public int at(int x, int y, int z) {
        return SectionDarkness.dark(cell(x, y, z));
    }

    /** Depth into an abyssal core at a position (0 outside every core). Safe from any thread. */
    public int abyssAt(int x, int y, int z) {
        return SectionDarkness.abyss(cell(x, y, z));
    }

    /** True if a position is in abyssal range, where light reads 0 (but for a micro sun). Safe from any thread. */
    public boolean inAbyssalRange(int x, int y, int z) {
        Long2ObjectMap<long[]> r = rangeSnapshot;
        if (r.isEmpty()) return false;
        return SectionDarkness.inRange(r.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4)), SectionDarkness.index(x & 15, y & 15, z & 15));
    }

    public boolean inAbyssalRange(BlockPos pos) {
        return inAbyssalRange(pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * What a light reading becomes here: darkness taken off, abyssal range black (both layers), and a micro
     * sun's light winning over both. Every light read goes through this (LightEngineMixin, Sodium's slice).
     */
    public int light(int light, boolean sky, BlockPos pos) {
        int sun = sky ? 0 : sunAt(pos);
        if (light == 0) return sun;
        if (sky && !darktorch.ModConfigs.absorbSkyLight()) return light;
        int dark = at(pos);
        if (dark == 0) return Math.max(light, sun);
        if (inAbyssalRange(pos)) return this == client ? Math.max(softEdge(light, dark), sun) : sun;
        return Math.max(SectionDarkness.absorb(light, dark), sun);
    }

    /** How many blocks at the outer edge of abyssal range the client draws as dusk rather than black. */
    public static final int SOFT_EDGE = 3;

    /**
     * What the client draws at the rim of abyssal range. The rule is light 0 right out to the edge, and the
     * server always reads it so (spawning, crops, burning). Drawn that way it ends in a one-block cliff from
     * daylight to black, so the client alone eases the outermost {@link #SOFT_EDGE} blocks up towards the
     * light outside: three quarters, a half, a quarter, then nothing.
     */
    private static int softEdge(int light, int dark) {
        return dark > SOFT_EDGE ? 0 : light * (SOFT_EDGE + 1 - dark) / (SOFT_EDGE + 1);
    }

    /** A micro sun's block light at a position (0 away from every sun). Safe from any thread. */
    public int sunAt(int x, int y, int z) {
        Zone[] s = suns;
        int best = 0;
        for (Zone zn : s) best = Math.max(best, zn.brightAt(x, y, z));
        return best;
    }

    public int sunAt(BlockPos pos) {
        return suns.length == 0 ? 0 : sunAt(pos.getX(), pos.getY(), pos.getZ());
    }

    /** True while the level has any darkness at all; lets hot render paths skip their work. */
    public boolean isEmpty() {
        return snapshot.isEmpty();
    }

    private byte cell(int x, int y, int z) {
        Long2ObjectMap<byte[]> s = snapshot;
        if (s.isEmpty()) return 0;
        byte[] a = s.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4));
        return a == null ? 0 : a[SectionDarkness.index(x & 15, y & 15, z & 15)];
    }

    public int at(BlockPos pos) {
        return at(pos.getX(), pos.getY(), pos.getZ());
    }

    public int sourceCount() {
        return sources.size();
    }

    /** Whether any dark source but the one at {@code except} (a block, a carried one, or a zone) could reach {@code at}. For tests run side by side. Game thread. */
    public boolean otherSourceReaches(BlockPos at, @org.jspecify.annotations.Nullable BlockPos except) {
        java.util.function.Predicate<DarkCube> near = c -> (except == null || c.x != except.getX() || c.y != except.getY() || c.z != except.getZ())
                && Math.max(Math.abs(c.x - at.getX()), Math.max(Math.abs(c.y - at.getY()), Math.abs(c.z - at.getZ()))) <= c.strength;
        for (DarkCube c : sources.values()) if (near.test(c)) return true;
        for (DarkCube c : carried.values()) if (near.test(c)) return true;
        for (Zone z : zones.values()) if (!z.sun && Math.max(Math.abs(z.x - at.getX()), Math.max(Math.abs(z.y - at.getY()), Math.abs(z.z - at.getZ()))) <= z.core + Zone.FADE) return true;
        return false;
    }

    // ---- Events (any thread) ----

    /** A block changed. Cheap unless it is or was a dark block, or the level has some. */
    public void blockChanged(BlockPos pos, BlockState oldState, BlockState newState) {
        if (Absorption.of(oldState) > 0 || Absorption.of(newState) > 0) {
            anySources = true;
            changed.add(pos.asLong());
            if (blocking(oldState) != blocking(newState)) reshaped.add(pos.asLong());
        } else if (anySources && blocking(oldState) != blocking(newState)) {
            // Only a change in how much light the block stops can reshape a shadow: crops growing, fire
            // spreading or leaves decaying (all see-through) cost nothing here.
            changed.add(pos.asLong());
            reshaped.add(pos.asLong());
        }
    }

    private static int blocking(BlockState s) {
        return Absorption.of(s) > 0 ? 0 : s.getLightDampening();
    }

    public void chunkLoaded(LevelChunk chunk) {
        loaded.add(chunk);
    }

    public void chunkUnloaded(int cx, int cz) {
        unloaded.add(column(cx, cz));
    }

    // ---- Game thread ----

    /**
     * Puts a moving source (a held dark item) at a position, or moves it there. Recomputed only when it
     * changes block or strength, so standing still costs nothing.
     */
    public void carry(int id, int x, int y, int z, int strength, boolean abyssal) {
        carry(id, x, y, z, strength, abyssal, abyssal);
    }

    /** As {@link #carry(int, int, int, int, int, boolean)}, with the blackout core and the abyssal range (light 0) set apart. */
    public void carry(int id, int x, int y, int z, int strength, boolean core, boolean range) {
        DarkCube old = carried.get(id);
        boolean stale = staleCarried.contains(id);
        if (!stale && old != null && old.x == x && old.y == y && old.z == z && old.strength == strength && old.abyssal == core && old.range == range) return;
        // A herd of dark sheep all moving at once (or a whole farm loading on one tick) would re-flood and
        // re-mesh every tick: past the budget, a moving source keeps its old place (or waits to appear) a
        // tick or two.
        if (carryBudget <= 0) {
            carryWaits.addTo(id, 1);
            return;
        }
        carryBudget--;
        carryWaits.remove(id);
        staleCarried.remove(id);
        if (old != null) markMoved(old);
        DarkCube c = DarkCube.compute(x, y, z, strength, core, this::opacity).withAbyss(core, range);
        carried.put(id, c);
        markMoved(c);
        anySources = true;
    }

    /**
     * True if a position is in abyssal range from anything but the moving source with the given id (game
     * thread only): so your own abyssal armour, which puts you in range, doesn't count against you.
     */
    public boolean inAbyssalRangeIgnoring(int x, int y, int z, int ignoreId) {
        if (!inAbyssalRange(x, y, z)) return false;
        for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; cx++) {
            for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
                LongOpenHashSet col = byColumn.get(column(cx, cz));
                if (col == null) continue;
                LongIterator it = col.iterator();
                while (it.hasNext()) {
                    DarkCube c = sources.get(it.nextLong());
                    if (c != null && c.rangeAt(x, y, z)) return true;
                }
            }
        }
        for (Zone zn : zones.values()) if (!zn.sun && zn.darkAt(x, y, z) > 0) return true;
        for (var e : carried.int2ObjectEntrySet()) if (e.getIntKey() != ignoreId && e.getValue().rangeAt(x, y, z)) return true;
        return false;
    }

    /**
     * The darkness at a position from everything but the moving source with the given id (game thread only):
     * what the dusk at the rim of abyssal range is drawn from, without your own armour's darkness.
     */
    public int darknessIgnoring(int x, int y, int z, int ignoreId) {
        int best = 0;
        for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; cx++) {
            for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
                LongOpenHashSet col = byColumn.get(column(cx, cz));
                if (col == null) continue;
                LongIterator it = col.iterator();
                while (it.hasNext()) {
                    DarkCube c = sources.get(it.nextLong());
                    if (c != null) best = Math.max(best, c.at(x, y, z));
                }
            }
        }
        for (Zone zn : zones.values()) if (!zn.sun) best = Math.max(best, zn.darkAt(x, y, z));
        for (var e : carried.int2ObjectEntrySet()) if (e.getIntKey() != ignoreId) best = Math.max(best, e.getValue().at(x, y, z));
        return best;
    }

    /** Every abyssal source (game thread only). */
    public void forEachAbyssal(java.util.function.Consumer<DarkCube> action) {
        for (DarkCube c : sources.values()) if (c.abyssal) action.accept(c);
    }

    private int carryBudget = Integer.MAX_VALUE;

    /** Ticks a moving source has been held back by the budget (0 if it's up to date). */
    public int carryWaited(int id) {
        return carryWaits.get(id);
    }

    /** How many moving sources may move this tick (the nearest are carried first). */
    public void carryBudget(int n) {
        carryBudget = n;
    }

    /** Drops every moving source whose id isn't in keep. */
    public void keepCarried(IntSet keep) {
        if (carried.isEmpty()) return;
        var it = carried.int2ObjectEntrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (!keep.contains(e.getIntKey())) {
                markMoved(e.getValue());
                staleCarried.remove(e.getIntKey());
                carryWaits.remove(e.getIntKey());
                it.remove();
            }
        }
        if (!carryWaits.isEmpty()) carryWaits.keySet().removeIf(id -> !keep.contains(id));
    }

    /** Applies everything queued since last tick. Returns the sections whose darkness changed. */
    public LongOpenHashSet tick() {
        LevelChunk chunk;
        while ((chunk = loaded.poll()) != null) scan(chunk);
        Long packed;
        while ((packed = unloaded.poll()) != null) dropChunk((int) (packed >> 32), (int) (long) packed);
        while ((packed = changed.poll()) != null) applyChange(BlockPos.of(packed), reshaped.remove(packed));
        if (dirtySources.isEmpty() && dirtySections.isEmpty() && movedSections.isEmpty()) return new LongOpenHashSet();

        // Refills are spread over ticks when there are many (a big build or blast beside a crowd of sources),
        // so one tick never stalls: what doesn't fit in the budget waits for the next.
        long deadline = System.nanoTime() + REFILL_BUDGET_NANOS;
        LongIterator it = dirtySources.iterator();
        while (it.hasNext()) {
            long p = it.nextLong();
            it.remove();
            DarkCube old = sources.get(p);
            if (old == null) continue;
            markSections(old);
            DarkCube fresh = DarkCube.compute(old.x, old.y, old.z, old.strength, old.abyssal, this::opacity).withAbyss(old.abyssal, old.range);
            sources.put(p, fresh);
            markSections(fresh);
            if (System.nanoTime() > deadline) break;
        }

        LongOpenHashSet changedSections = new LongOpenHashSet();
        LongIterator st = dirtySections.iterator();
        while (st.hasNext()) {
            long key = st.nextLong();
            movedSections.remove(key);
            changedSections.add(key);
            merge(key);
        }
        dirtySections.clear();
        // Moving sources are spread over ticks: a big herd stepping about can dirty dozens of sections a tick,
        // and each merge visits every source touching it. What doesn't fit waits for the next tick.
        long mergeDeadline = System.nanoTime() + MERGE_BUDGET_NANOS;
        LongIterator mt = movedSections.iterator();
        while (mt.hasNext()) {
            if (!changedSections.isEmpty() && System.nanoTime() > mergeDeadline) break;
            long key = mt.nextLong();
            mt.remove();
            changedSections.add(key);
            merge(key);
        }
        snapshot = sections.isEmpty() ? Long2ObjectMaps.emptyMap() : new Long2ObjectOpenHashMap<>(sections);
        rangeSnapshot = ranges.isEmpty() ? Long2ObjectMaps.emptyMap() : new Long2ObjectOpenHashMap<>(ranges);
        suns = zones.values().stream().filter(zn -> zn.sun).toArray(Zone[]::new);
        return changedSections;
    }

    /** Rebuilds one section's darkness and abyssal range from every source and zone touching it. */
    private void merge(long key) {
        int sx = SectionPos.x(key), sy = SectionPos.y(key), sz = SectionPos.z(key);
        List<DarkCube> touching = touching(sx, sy, sz);
        byte[] merged = SectionDarkness.merge(sx, sy, sz, touching);
        if (!zones.isEmpty()) merged = SectionDarkness.addZones(merged, sx, sy, sz, zones.values());
        if (merged == null) sections.remove(key);
        else sections.put(key, merged);
        long[] range = merged == null ? null : SectionDarkness.range(sx, sy, sz, touching, zones.values());
        if (range == null) ranges.remove(key);
        else ranges.put(key, range);
    }

    /** Time per tick for refilling shadows that walls reshaped (the rest carries over). */
    private static final long REFILL_BUDGET_NANOS = 8_000_000L;
    /** Time per tick for re-merging sections whose darkness changed (at least one always goes through). */
    private static final long MERGE_BUDGET_NANOS = 8_000_000L;

    private void applyChange(BlockPos pos, boolean reshape) {
        long key = pos.asLong();
        BlockState state = level.getBlockState(pos);
        if (zoneChange(key, pos.getX(), pos.getY(), pos.getZ(), state)) return;
        int strength = strength(state);
        boolean abyssal = Absorption.isAbyssal(state);
        DarkCube existing = sources.get(key);
        if (strength > 0 && (existing == null || existing.strength != strength || existing.abyssal != abyssal)) {
            if (existing != null) markSections(existing);
            DarkCube c = DarkCube.compute(pos.getX(), pos.getY(), pos.getZ(), strength, abyssal, this::opacity);
            put(key, c);
            markSections(c);
            anySources = true;
        } else if (strength == 0 && existing != null) {
            remove(key);
            markSections(existing);
        }
        // A wall built or broken near a source reshapes its shadow. (This one was just filled.)
        if (reshape) markNear(pos.getX(), pos.getY(), pos.getZ());
        dirtySources.remove(key);
    }

    /** Marks every source whose box contains (x, y, z) for a refill. */
    private void markNear(int x, int y, int z) {
        // Moving sources standing still would otherwise keep flooding through a wall that's gone, or past one just built.
        for (var e : carried.int2ObjectEntrySet()) if (e.getValue().covers(x, y, z)) staleCarried.add(e.getIntKey());
        if (sources.isEmpty()) return;
        // Reach is at most 14 blocks, under a chunk, so only the 3x3 columns around can hold one.
        for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; cx++) {
            for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
                LongOpenHashSet col = byColumn.get(column(cx, cz));
                if (col == null) continue;
                LongIterator it = col.iterator();
                while (it.hasNext()) {
                    long p = it.nextLong();
                    DarkCube c = sources.get(p);
                    if (c != null && c.covers(x, y, z)) dirtySources.add(p);
                }
            }
        }
    }

    private static long column(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    private void put(long key, DarkCube c) {
        sources.put(key, c);
        byColumn.computeIfAbsent(column(c.x >> 4, c.z >> 4), k -> new LongOpenHashSet()).add(key);
    }

    private DarkCube remove(long key) {
        DarkCube c = sources.remove(key);
        if (c != null) {
            long col = column(c.x >> 4, c.z >> 4);
            LongOpenHashSet set = byColumn.get(col);
            if (set != null && set.remove(key) && set.isEmpty()) byColumn.remove(col);
        }
        return c;
    }

    /**
     * How strong a block's darkness is here. The Abyss is black already, and whole lakes of dark lava stand in it: its
     * pools and fires have nothing to drink, and working them out would hold the game up for seconds at a time.
     */
    private int strength(BlockState state) {
        int s = Absorption.of(state);
        if (s > 0 && level.dimension() == darktorch.abyss.Abyss.LEVEL && !Absorption.isAbyssal(state)
                && (state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock || state.getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock)) return 0;
        return s;
    }

    private void scan(LevelChunk chunk) {
        int baseX = chunk.getPos().getMinBlockX(), baseZ = chunk.getPos().getMinBlockZ();
        LevelChunkSection[] secs = chunk.getSections();
        for (int i = 0; i < secs.length; i++) {
            LevelChunkSection s = secs[i];
            if (s == null || s.hasOnlyAir() || !s.maybeHas(st -> strength(st) > 0)) continue;
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = s.getBlockState(x, y, z);
                        int strength = strength(state);
                        if (strength <= 0) continue;
                        int wx = baseX + x, wy = baseY + y, wz = baseZ + z;
                        if (zoneChange(BlockPos.asLong(wx, wy, wz), wx, wy, wz, state)) continue;
                        DarkCube c = DarkCube.compute(wx, wy, wz, strength, Absorption.isAbyssal(state), this::opacity);
                        put(BlockPos.asLong(wx, wy, wz), c);
                        markSections(c);
                        anySources = true;
                    }
                }
            }
        }
        // Sources in neighbouring chunks were flooding through this chunk as if it were open air. Moving
        // ones too: an armour stand or a dropped item at the edge of the loaded area may never move again.
        int mx = baseX + 8, mz = baseZ + 8;
        for (var e : carried.int2ObjectEntrySet()) {
            DarkCube c = e.getValue();
            if (Math.abs(c.x - mx) <= 8 + c.reach() && Math.abs(c.z - mz) <= 8 + c.reach()) staleCarried.add(e.getIntKey());
        }
        if (!sources.isEmpty()) {
            int cx = baseX + 8, cz = baseZ + 8;
            for (Long2ObjectMap.Entry<DarkCube> e : sources.long2ObjectEntrySet()) {
                DarkCube c = e.getValue();
                if (Math.abs(c.x - cx) <= 8 + c.reach() && Math.abs(c.z - cz) <= 8 + c.reach()) dirtySources.add(e.getLongKey());
            }
        }
    }

    /**
     * Keeps a Darkness Singularity's zone in step with its block. Returns true if this position is or was
     * one (and so is handled here rather than as an ordinary source).
     */
    private boolean zoneChange(long key, int x, int y, int z, BlockState state) {
        int core = Absorption.zoneCore(state);
        Zone existing = zones.get(key);
        if (core > 0) {
            boolean piercing = Absorption.isPiercing(state), sun = Absorption.isSun(state);
            if (existing == null || existing.core != core || existing.piercing != piercing || existing.sun != sun) {
                if (existing != null) markZone(existing);
                Zone zn = new Zone(x, y, z, core, piercing, sun);
                zones.put(key, zn);
                markZone(zn);
                anySources = true;
            }
            return true;
        }
        if (existing != null) {
            zones.remove(key);
            markZone(existing);
            return false;   // and let whatever replaced it be handled as usual
        }
        return false;
    }

    private void markZone(Zone zn) {
        int r = zn.reach();
        for (int sx = (zn.x - r) >> 4; sx <= (zn.x + r) >> 4; sx++)
            for (int sy = (zn.y - r) >> 4; sy <= (zn.y + r) >> 4; sy++)
                for (int sz = (zn.z - r) >> 4; sz <= (zn.z + r) >> 4; sz++)
                    dirtySections.add(SectionPos.asLong(sx, sy, sz));
    }

    /** Every micro sun (game thread only). */
    public void forEachSun(java.util.function.Consumer<Zone> action) {
        for (Zone zn : zones.values()) if (zn.sun) action.accept(zn);
    }

    /** Every singularity zone, suns left out (game thread only). */
    public void forEachZone(java.util.function.Consumer<Zone> action) {
        for (Zone zn : zones.values()) if (!zn.sun) action.accept(zn);
    }

    private void dropChunk(int cx, int cz) {
        if (!zones.isEmpty()) {
            var it = zones.values().iterator();
            while (it.hasNext()) {
                Zone zn = it.next();
                if (zn.x >> 4 == cx && zn.z >> 4 == cz) {
                    markZone(zn);
                    it.remove();
                }
            }
        }
        LongOpenHashSet col = byColumn.get(column(cx, cz));
        if (col == null) return;
        List<Long> gone = new ArrayList<>(col);
        for (long p : gone) markSections(remove(p));
    }

    private void markMoved(DarkCube c) {
        for (int sx = c.minX() >> 4; sx <= c.maxX() >> 4; sx++)
            for (int sy = c.minY() >> 4; sy <= c.maxY() >> 4; sy++)
                for (int sz = c.minZ() >> 4; sz <= c.maxZ() >> 4; sz++)
                    movedSections.add(SectionPos.asLong(sx, sy, sz));
    }

    private void markSections(DarkCube c) {
        for (int sx = c.minX() >> 4; sx <= c.maxX() >> 4; sx++)
            for (int sy = c.minY() >> 4; sy <= c.maxY() >> 4; sy++)
                for (int sz = c.minZ() >> 4; sz <= c.maxZ() >> 4; sz++)
                    dirtySections.add(SectionPos.asLong(sx, sy, sz));
    }

    private List<DarkCube> touching(int sx, int sy, int sz) {
        List<DarkCube> out = new ArrayList<>();
        int bx = sx << 4, by = sy << 4, bz = sz << 4;
        // Reach is at most 14 blocks, under a chunk, so only block sources in the 3x3 columns round can touch it.
        for (int cx = sx - 1; cx <= sx + 1; cx++) {
            for (int cz = sz - 1; cz <= sz + 1; cz++) {
                LongOpenHashSet col = byColumn.get(column(cx, cz));
                if (col == null) continue;
                LongIterator it = col.iterator();
                while (it.hasNext()) {
                    DarkCube c = sources.get(it.nextLong());
                    if (c != null && touches(c, bx, by, bz)) out.add(c);
                }
            }
        }
        for (DarkCube c : carried.values()) if (touches(c, bx, by, bz)) out.add(c);
        return out;
    }

    private static boolean touches(DarkCube c, int bx, int by, int bz) {
        return c.maxX() >= bx && c.minX() <= bx + 15 && c.maxY() >= by && c.minY() <= by + 15 && c.maxZ() >= bz && c.minZ() <= bz + 15;
    }

    /** Light-blocking of a block, without loading chunks: unloaded ground counts as open air. */
    private int opacity(int x, int y, int z) {
        if (level.isOutsideBuildHeight(y)) return 0;
        LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        if (chunk == null) return 0;
        BlockState s = chunk.getBlockState(probe.set(x, y, z));
        if (Absorption.of(s) > 0) return 0;
        return s.getLightDampening();
    }
}
