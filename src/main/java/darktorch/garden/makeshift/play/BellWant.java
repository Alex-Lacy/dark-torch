package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Doing;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The bell: sings its head block's note, in time with the world. Others near it bob. Bells near each other take turns, low voices first, so what
 * their heads are made of is the band. It is only a sound: no note block plays and no sculk stirs.
 */
public final class BellWant implements Doing {
    private static final double HEARS = 10;
    /** Ticks to a beat, and beats to each one's turn. */
    private static final int BEAT = 6, TURN = 4, ROUNDS = 3;
    private static final int REST = 160, RANGE = 200;
    /** What each sings, by its place in the band: a line that goes on from the one before. */
    private static final int[][] LINES = {{1, 8, 5, 8}, {8, 12, 10, 8}, {13, 12, 8, 12}, {15, 13, 12, 8}, {20, 17, 15, 13}};
    private static final String SINGING = "singing";

    private long next;
    private int beats;
    private boolean shared;

    @Override
    public boolean wants(Makeshift m) {
        if (!PlayActs.idle(m) || Knocked.sliding(m) || m.block(Makeshift.HEAD) == null) return false;
        if (next == 0) next = m.level().getGameTime() + m.getRandom().nextInt(60);
        // One that starts brings in the rest.
        return m.level().getGameTime() >= next || band(m).size() > 0 && !m.notes.containsKey("sung");
    }

    /** Every bell near it that is singing now, low voices first. */
    public static List<Makeshift> band(Makeshift m) {
        return m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(HEARS), o -> o.mark() == Mark.BELL && o.notes.containsKey(SINGING)).stream()
                .sorted(Comparator.comparingInt((Makeshift o) -> voice(o)).thenComparingInt(o -> o.getId())).toList();
    }

    /** How high its head sings. */
    public static int voice(Makeshift m) {
        BlockState b = m.block(Makeshift.HEAD);
        if (b == null) return 0;
        return switch (Voice.of(b)) {
            case BASEDRUM -> 0;
            case DIDGERIDOO -> 1;
            case BASS -> 2;
            case GUITAR -> 3;
            case BANJO, SNARE -> 4;
            case HARP, PLING, BIT, IRON_XYLOPHONE -> 5;
            case COW_BELL, FLUTE -> 7;
            case BELL, CHIME, XYLOPHONE, HAT -> 8;
            default -> 6;
        };
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        beats = 0;
        shared = false;
        m.notes.put(SINGING, true);
        m.notes.put("sung", true);
    }

    @Override
    public void tick(Makeshift m, int t) {
        long now = m.level().getGameTime();
        if (now % BEAT != 0) return;
        long beat = now / BEAT;
        List<Makeshift> band = band(m);
        int place = band.indexOf(m), turn = (int) Math.floorMod(beat / TURN, (long) Math.max(1, band.size())), on = (int) Math.floorMod(beat, (long) TURN);
        beats++;
        if (band.size() > 1 && !shared) {
            shared = true;
            // Once for each pair, though they both sing.
            for (Makeshift o : band) if (o.getId() > m.getId()) Records.shared(m, o);
        }
        if (place != turn) {
            bob(m);
            return;
        }
        Noise.sing(m, LINES[Math.min(place, LINES.length - 1)][on], 1);
        PlayActs.play(m, PlayActs.SING);
        if (m.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.NOTE, m.getX(), m.getY() + 1.45, m.getZ(), 1, 0.1, 0.05, 0.1, 1);
        // Whoever leads the band keeps the listeners moving.
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(HEARS), o -> o != m && !o.notes.containsKey(SINGING))) bob(o);
    }

    private static void bob(Makeshift m) {
        if ((PlayActs.idle(m) || m.act() == PlayActs.BOB || m.act() == PlayActs.SING) && !m.walk().going(m) && !Knocked.sliding(m)) PlayActs.play(m, PlayActs.BOB);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return Learning.late(m) || beats > TURN * ROUNDS * Math.max(1, band(m).size()) || !PlayActs.idle(m) && !PlayActs.ours(m.act()) || Knocked.sliding(m);
    }

    @Override
    public void stop(Makeshift m) {
        m.notes.remove(SINGING);
        // It joins nobody else's song until that one is over.
        next = m.level().getGameTime() + REST + m.getRandom().nextInt(RANGE);
        m.notes.put("sung", true);
    }

    /** Once nobody near is singing, it's ready to join in again. */
    public static void tick(Makeshift m) {
        if (m.tickCount % 20 == 0 && m.mark() == Mark.BELL && m.notes.containsKey("sung") && !m.notes.containsKey(SINGING) && band(m).isEmpty()) m.notes.remove("sung");
    }
}
