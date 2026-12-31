package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** What happens once in a goat's life, and is worth stopping for: its horns come in, or it takes the bell. Whatever its record says is so already; this is only what's seen. */
final class Moments {
    private Moments() {}

    /** Ticks it's given to finish what it was at. */
    private static final int WAITS = 80;
    /** Ticks into {@link Kid.Act#HORNS_COME_IN} at which they break through. */
    static final int THROUGH = 26;
    private static final List<Moment> ALL = new ArrayList<>();

    /** One goat's, with what's to be done at each tick of it. */
    static final class Moment {
        final Kid kid;
        private final TreeMap<Integer, Runnable> at = new TreeMap<>();
        private final int length;
        private final Runnable after;
        private int age = -1, waited, worked;

        Moment(Kid kid, int length, Runnable after) {
            this.kid = kid;
            this.length = length;
            this.after = after;
        }

        Moment at(int tick, Runnable does) {
            at.put(tick, does);
            return this;
        }

        /** False when it's over. */
        private boolean tick() {
            if (kid.isRemoved()) return false;
            if (age < 0) {
                // It has better to do than what it was at.
                Follow.stops(kid);
                if (kid.idle.going() && waited++ < WAITS) return true;
                if (kid.heldBy() instanceof GoatHabits.Routine r) r.ends();
                if (kid.heldBy() == null) kid.hold(this);
                if (kid.heldBy() != this || kid.hopping() || !kid.onGround() || kid.busy() && worked++ < WAITS) return true;
            } else if (kid.heldBy() != this) return false;
            if (at.get(++age) instanceof Runnable does) does.run();
            return age < length;
        }
    }

    static void clear() {
        ALL.clear();
    }

    static boolean is(Kid kid) {
        return ALL.stream().anyMatch(m -> m.kid == kid);
    }

    static void begins(Moment m) {
        if (!is(m.kid)) ALL.add(m);
    }

    static void tick() {
        for (Moment m : List.copyOf(ALL)) {
            if (m.tick()) continue;
            ALL.remove(m);
            m.kid.release(m);
            m.after.run();
        }
    }

    private static @Nullable ServerLevel level(Kid kid) {
        return kid.level() instanceof ServerLevel level ? level : null;
    }

    /** Its horns are what its record says for life. Until it stands still for this it's seen with its buds. */
    static void horns(Kid kid) {
        kid.budsStill(true);
        begins(new Moment(kid, Kid.Act.HORNS_COME_IN.ticks + 2, () -> kid.budsStill(false))
                .at(0, () -> {
                    if (kid.owner() != null) kid.face(kid.owner());
                    kid.budsStill(false);
                    kid.play(Kid.Act.HORNS_COME_IN);
                }).at(THROUGH, () -> {
                    ServerLevel level = level(kid);
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), kid.getX(), kid.getY() + 0.95, kid.getZ(), 18, 0.16, 0.08, 0.16, 0.08);
                    level.sendParticles(ParticleTypes.WAX_OFF, kid.getX(), kid.getY() + 1.1, kid.getZ(), 6, 0.3, 0.15, 0.3, 0.5);
                    level.playSound(null, kid.blockPosition(), SoundEvents.GOAT_HORN_BREAK, kid.getSoundSource(), 0.7f, 1.5f);
                }).at(Kid.Act.HORNS_COME_IN.ticks + 1, () -> kid.play(Kid.Act.PROUD)));
    }
}
