package darktorch.garden.goat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What a goat does when nothing has hold of it: hops about its fold, rests, and looks at its owner. One with no post goes after its owner instead. */
final class Idle {
    /** Blocks: the fold, how near its owner it stops, how far behind it gives up hopping, and where it turns up again. */
    static final int FOLD = 12, CLOSE = 4, LOST = 28, BEHIND = 9;
    private final Kid kid;
    private int rest = 20, stuck;

    Idle(Kid kid) {
        this.kid = kid;
    }

    void step(ServerLevel level) {
        if (kid.busy() || --rest > 0) return;
        GoatRecord g = kid.goat();
        if (g == null) return;
        ServerPlayer owner = kid.owner();
        if (owner != null && (owner.level() != level || owner.isSpectator())) owner = null;
        if (g.home() && g.waits != null) waits(level, owner);
        else if (g.home() && g.post == null) follows(level, owner);
        else about(level, owner);
    }

    private void waits(ServerLevel level, @Nullable ServerPlayer owner) {
        rest = 20;
        if (owner != null && kid.distanceTo(owner) < 24) kid.face(owner);
    }

    private void follows(ServerLevel level, @Nullable ServerPlayer owner) {
        rest = 5;
        if (owner == null) return;
        double far = kid.distanceTo(owner);
        if (far <= CLOSE) {
            stuck = 0;
            if (kid.getRandom().nextInt(4) == 0) kid.face(owner);
            if (kid.getRandom().nextInt(30) == 0) kid.play(Kid.Act.PROUD);
            return;
        }
        // Too far behind, or something's in the way: it turns up again where they aren't looking.
        if (far > LOST || stuck > 6) {
            Vec3 at = Views.unseen(level, owner, BEHIND);
            if (at != null) {
                kid.putAt(at);
                stuck = 0;
            }
            return;
        }
        Vec3 to = owner.position();
        double was = kid.position().distanceTo(to);
        boolean nearer = kid.hopToBest(p -> {
            double d = Vec3.atBottomCenterOf(p).add(0, 1, 0).distanceTo(to);
            return d < 2 ? 10 + d : d;
        }, 8);
        rest = 1;
        stuck = nearer && kid.standing() != null && Vec3.atBottomCenterOf(kid.standing()).distanceTo(to) < was - 0.5 ? 0 : stuck + 1;
        if (!nearer) rest = 10;
    }

    private void about(ServerLevel level, @Nullable ServerPlayer owner) {
        RandomSource r = kid.getRandom();
        BlockPos middle = Fold.of(level.getServer()).views.anchor(kid);
        if (middle == null) return;
        boolean near = owner != null && kid.distanceTo(owner) < 8;
        int k = r.nextInt(12);
        if (k == 0 && near) {
            kid.face(owner);
            kid.play(Kid.Act.GREET);
        } else if (k == 1) kid.play(near ? Kid.Act.PROUD : Kid.Act.IDLE);
        else if (k == 2 && near) kid.face(owner);
        else {
            // Up onto things as often as not, or it would never leave the grass.
            boolean climbs = r.nextInt(2) == 0;
            double turn = r.nextDouble() * Math.PI * 2, want = 1 + r.nextInt(3);
            Vec3 way = kid.position().add(Math.cos(turn) * want, 0, Math.sin(turn) * want);
            kid.hopToBest(p -> {
                double out = Math.sqrt(p.distSqr(middle));
                return Vec3.atBottomCenterOf(p).subtract(way).horizontalDistance() - (climbs ? Math.min(3, p.getY() - middle.getY()) * 1.5 : 0) + (out > FOLD ? out * 10 : 0);
            }, 6);
            // Two or three together, and then a rest.
            rest = r.nextInt(3) == 0 ? 40 + r.nextInt(80) : 2;
            return;
        }
        rest = 40 + r.nextInt(60);
    }
}
