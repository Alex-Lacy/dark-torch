package darktorch.garden.makeshift.play.more;

import darktorch.abyss.Abyss;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.life.Living;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The small cloud that goes about with a makeshift that has the Rain mark. It and its drops are specks and nothing more, but for one thing:
 * farmland under it is kept wet, unless the server says not to, and never in the Abyss. It grows nothing, puts nothing out and fills nothing.
 */
public final class RainCloud {
    private RainCloud() {}

    /** The world's time when a makeshift was last under somebody's cloud. */
    public static final String UNDER = "under_cloud";
    private static final String CLOUD = "rain.cloud";
    /** Over the head of whoever it is over, in blocks: 6 pixels. How wide it is, and how quickly it goes across to somebody else. */
    private static final double OVER = 6 / 16.0, WIDE = 0.22, DRIFTS = 0.18;
    /** Ticks between one puff of it and the next, between drops, and between one wetting and the next. */
    private static final int PUFFS = 4, DROPS = 5, WETS = 10;
    private static final double BESIDE = 0.45;

    private static final class Cloud {
        Vec3 at;
        /** Whoever it is raining on just now, if not the one it belongs to. */
        @Nullable Makeshift over;
        boolean pours;

        Cloud(Vec3 at) {
            this.at = at;
        }
    }

    private static @Nullable Cloud of(Makeshift m) {
        return m.notes.get(CLOUD) instanceof Cloud c ? c : null;
    }

    /** Sends its cloud over somebody else, or with null back over itself, and has it come down harder or not. */
    static void send(Makeshift m, @Nullable Makeshift over, boolean pours) {
        Cloud c = of(m);
        if (c == null) return;
        c.over = over;
        c.pours = pours;
    }

    /** What its cloud is over: the place on the ground. Null if it has none. */
    public static @Nullable Vec3 over(Makeshift m) {
        Cloud c = of(m);
        return c == null ? null : c.at;
    }

    /** Whether somebody else's cloud is over it. */
    public static boolean under(Makeshift m) {
        return m.notes.get(UNDER) instanceof Long at && m.level().getGameTime() - at <= 1;
    }

    static void tick(Makeshift m) {
        if (m.mark() != Mark.RAIN || Living.asleep(m) || m.block(Makeshift.HEAD) == null) {
            m.notes.remove(CLOUD);
            return;
        }
        Cloud c = of(m);
        if (c == null) m.notes.put(CLOUD, c = new Cloud(m.position()));
        if (c.over != null && (c.over.isRemoved() || c.over.level() != m.level())) c.over = null;
        Makeshift under = c.over == null ? m : c.over;
        Vec3 to = under.position().add(under.ride().x(), under.ride().y(), under.ride().z());
        c.at = c.at.distanceTo(to) > 4 ? to : c.at.lerp(to, c.over == null && to.distanceTo(c.at) < BESIDE ? 1 : DRIFTS);
        ServerLevel level = (ServerLevel) m.level();
        long now = level.getGameTime();
        if (c.over != null && c.at.distanceTo(to) < BESIDE) c.over.notes.put(UNDER, now);
        Vec3 high = c.at.add(0, under.getBbHeight() + OVER, 0);
        long own = now + m.getId();
        if (own % PUFFS == 0) level.sendParticles(ParticleTypes.CLOUD, high.x, high.y, high.z, 3, WIDE, 0.04, WIDE, 0);
        if (own % (c.pours ? 2 : DROPS) == 0) level.sendParticles(ParticleTypes.FALLING_WATER, high.x, high.y - 0.08, high.z, 1, WIDE, 0, WIDE, 0);
        if (own % WETS == 0) wet(level, c.at, RainConfig.wets());
    }

    /** Whether it wets anything there. */
    static boolean wets(ResourceKey<Level> where, boolean allowed) {
        return allowed && where != Abyss.LEVEL;
    }

    /** The one block under it, if that is farmland and could be wetter. That is all there is to it. */
    static void wet(ServerLevel level, Vec3 at, boolean allowed) {
        if (!wets(level.dimension(), allowed)) return;
        // Farmland isn't quite as high as a block, so whoever stands on it stands in it.
        BlockPos p = BlockPos.containing(at.x, at.y + 0.01, at.z);
        if (!(level.getBlockState(p).getBlock() instanceof FarmlandBlock)) p = p.below();
        BlockState b = level.getBlockState(p);
        if (!(b.getBlock() instanceof FarmlandBlock) || b.getValue(FarmlandBlock.MOISTURE) == FarmlandBlock.MAX_MOISTURE) return;
        level.setBlock(p, b.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
    }
}
