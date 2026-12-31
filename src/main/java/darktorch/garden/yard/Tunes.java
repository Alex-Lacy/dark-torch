package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Children play the yard's note blocks, by day, twice through and then something else. The tune goes from block to block as they stand, from the one nearest the
 * first plinth, whoever's at each. Nothing but the sound of it and the note that rises is made: no wire or sensor can tell.
 */
final class Tunes {
    /** The folder their notes are named from, so that whoever has quiet sounds on can hear a tap instead: see {@code client/JobsClient}. */
    static final String SPACE = "darktorch_garden_yard_toys", NOTE = "garden_yard.note.";
    private static final int PLAYERS = 4, BLOCKS = 12, TIMES = 2, STRIKES = 10, SOUNDS = 4, BEAT = 9, WAITS = 100, LOST = 200;

    static void register() {
        Jobs.add("tune", 2, Tunes::choose);
    }

    private final ServerLevel level;
    private final YardChild leads;
    private final List<BlockPos> blocks;
    private final List<YardChild> who = new ArrayList<>();
    private final int notes;
    private int note, waits, rests;
    private boolean over;
    /** What's been struck, in order. For tests. */
    final List<BlockPos> played = new ArrayList<>();
    static final java.util.Map<YardChild, Tunes> LAST = new java.util.WeakHashMap<>();

    private Tunes(ServerLevel level, YardChild leads, List<BlockPos> blocks) {
        this.level = level;
        this.leads = leads;
        this.blocks = blocks;
        notes = blocks.size() * TIMES;
        who.add(leads);
    }

    /** As they stand, each next the nearest to the last, from the one nearest the first plinth. */
    static List<BlockPos> row(YardChild c, ServerLevel level) {
        Life.Spot first = c.owner() == null ? null : Lives.of(level.getServer()).yard(c.owner());
        Vec3 from = first != null && first.dimension() == level.dimension() ? first.at() : Moves.home(c);
        List<BlockPos> left = new ArrayList<>(Jobs.round(level, Moves.home(c)).notes().stream().filter(p -> sounds(level, p) && by(level, c, p) != null).toList()), row = new ArrayList<>();
        while (!left.isEmpty() && row.size() < BLOCKS) {
            Vec3 at = from;
            BlockPos next = Jobs.nearest(at, left, Vec3::atCenterOf);
            left.remove(next);
            row.add(next);
            from = Vec3.atCenterOf(next);
        }
        return row;
    }

    static boolean sounds(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.is(Blocks.NOTE_BLOCK) && !s.getValue(NoteBlock.INSTRUMENT).worksAboveNoteBlock() && level.getBlockState(p.above()).isAir();
    }

    private static @Nullable Vec3 by(ServerLevel level, YardChild c, BlockPos p) {
        return Hops.nearest(level, Vec3.atBottomCenterOf(p), 1, v -> v.subtract(Vec3.atCenterOf(p)).horizontalDistance() > 0.7 && Math.abs(v.y - p.getY()) <= 1 && Moves.inYard(c, v));
    }

    private static @Nullable List<Step> choose(YardChild c, ServerLevel level) {
        if (!Arrival.day(level)) return null;
        List<BlockPos> row = row(c, level);
        if (row.isEmpty()) return null;
        Tunes t = new Tunes(level, c, row);
        return List.of(Moves.beside(x -> Vec3.atBottomCenterOf(row.getFirst()), 0.8, 1.7), Plays.now(t::gathers), t.new At(c), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
    }

    private void gathers() {
        LAST.put(leads, this);
        beat = level.getGameTime();
        for (YardChild o : Plays.friends(leads, level, 12)) {
            if (!o.freed() || Tricks.passing(o)) continue;
            // The rest stop, and listen.
            if (who.size() >= Math.min(PLAYERS, blocks.size())) o.starts(List.of(new Hears(), Steps.doing(Acts.CLAP, 24, leads.position())), null);
            else {
                who.add(o);
                o.starts(List.of(new At(o), Steps.doing(Acts.CLAP, 24, leads.position())), () -> who.remove(o));
            }
        }
    }

    private @Nullable BlockPos next(YardChild c) {
        for (int i = 0; i < blocks.size(); i++) if (whose(note + i) == c) return blocks.get((note + i) % blocks.size());
        return null;
    }

    /** Each has a stretch of the row to herself, so that nobody's for ever crossing anybody. */
    private YardChild whose(int n) {
        return who.get(n % blocks.size() * who.size() / blocks.size());
    }

    /** Where she can reach that one from, and as many of hers after it as may be, so that she needn't go back and forth. */
    private @Nullable Vec3 stand(YardChild c, BlockPos first) {
        int i = blocks.indexOf(first), end = i;
        while (end < blocks.size() && whose(end) == c) end++;
        for (int n = Math.min(end - i, 4); n > 1; n--) {
            List<BlockPos> all = blocks.subList(i, i + n);
            Vec3 middle = all.stream().map(Vec3::atBottomCenterOf).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / n);
            Vec3 to = Hops.nearest(level, middle, 2, v -> Moves.inYard(c, v) && !Moves.taken(level, v, c) && all.stream().allMatch(p -> {
                double d = v.subtract(Vec3.atCenterOf(p)).horizontalDistance();
                return d >= 0.8 && d <= 1.7 && Math.abs(v.y - p.getY()) <= 1.01;
            }));
            if (to != null && Moves.reaches(level, c, to)) return to;
        }
        return Moves.near(level, c, Vec3.atBottomCenterOf(first), 0.8, 1.7);
    }

    private static boolean by(YardChild c, BlockPos p) {
        return !c.airborne() && c.position().subtract(Vec3.atCenterOf(p)).horizontalDistance() <= 1.75 && Math.abs(c.getY() - p.getY()) <= 1.01;
    }

    /** The one who began it keeps time. */
    private void beats() {
        if (over) return;
        if (rests > 0) {
            rests--;
            return;
        }
        if (note >= notes || !Arrival.day(level)) {
            over = true;
            return;
        }
        BlockPos p = blocks.get(note % blocks.size());
        YardChild c = whose(note);
        if (!level.getBlockState(p).is(Blocks.NOTE_BLOCK)) {
            note++;
            return;
        }
        if (!by(c, p)) {
            // She can't get to it: it's missed out.
            if (++waits > WAITS) {
                waits = 0;
                note++;
            }
            return;
        }
        waits = 0;
        c.does(Poses.STRIKE);
        c.faces(Vec3.atCenterOf(p), 180);
        struck = p;
        in = SOUNDS;
        rests = BEAT;
        note++;
    }

    /** When she who began it last kept time. Off at something else, she doesn't, and it's over. */
    private long beat;

    private boolean stopped() {
        return leads.isRemoved() || leads.playing() != YardChild.Play.GAME || level.getGameTime() - beat > LOST;
    }

    private @Nullable BlockPos struck;
    private int in;

    private void sounds() {
        if (struck == null || --in > 0) return;
        BlockPos p = struck;
        struck = null;
        BlockState s = level.getBlockState(p);
        if (!s.is(Blocks.NOTE_BLOCK)) return;
        played.add(p);
        int n = s.getValue(NoteBlock.NOTE);
        level.playSound(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, sound(s), SoundSource.NEUTRAL, 0.8f, NoteBlock.getPitchFromNote(n));
        level.sendParticles(ParticleTypes.NOTE, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 0, n / 24.0, 0, 0, 1);
    }

    /** Named for them, and the block's own sound all the same. */
    static Holder<SoundEvent> sound(BlockState s) {
        Holder<SoundEvent> own = s.getValue(NoteBlock.INSTRUMENT).getSoundEvent();
        String path = own.value().location().getPath();
        if (!path.startsWith("block.note_block.")) return own;
        return Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SPACE, NOTE + path.substring(17))));
    }

    /** Whether she's in one that's going on. */
    static boolean plays(YardChild c) {
        return LAST.values().stream().anyMatch(t -> !t.over && !t.stopped() && t.who.contains(c));
    }

    /** By her block, still, till it's her note; then off to her next one if she has more than one. */
    private final class At implements Step {
        private final YardChild of;
        private boolean begun;
        private int struckAt = -99, looks;

        At(YardChild of) {
            this.of = of;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel l) {
            if (c == leads) {
                beat = l.getGameTime();
                sounds();
                beats();
            }
            if (over || stopped()) {
                over = true;
                return How.DONE;
            }
            if (c.act() == Poses.STRIKE) {
                if (struckAt < 0) struckAt = c.tickCount;
                if (c.tickCount - struckAt < STRIKES) return How.GOING;
                struckAt = -99;
                c.does(Acts.IDLE);
            }
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            BlockPos p = next(c);
            if (p == null) return How.GOING;
            c.faces(Vec3.atCenterOf(p), 15);
            if (by(c, p) || --looks > 0) return How.GOING;
            Vec3 to = stand(c, p);
            // Looked for again in a while, if there's nowhere.
            looks = 10;
            if (to == null) return How.GOING;
            // Back to this after the way there.
            At again = new At(of);
            c.next(List.of(c == leads ? Jobs.job(List.of(again)).getFirst() : again));
            if (c.goes(l, to)) return How.DONE;
            return How.DONE;
        }
    }

    private final class Hears implements Step {
        private boolean begun;

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel l) {
            if (over || stopped()) return How.DONE;
            if (!begun) c.does(Acts.IDLE);
            begun = true;
            c.faces(Vec3.atCenterOf(blocks.get(note % blocks.size())), 8);
            return How.GOING;
        }
    }
}
