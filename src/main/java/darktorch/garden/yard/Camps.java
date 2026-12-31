package darktorch.garden.yard;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Where a carried child will get down away from any yard, and the game she learns there: each floor of the Abyss has one of its own, and so has a campfire. */
public final class Camps {
    private Camps() {}

    /** Blocks from a campfire, and from a Vigil Lamp or a fire bowl. */
    static final int FIRE = 8, LAMP = 16;
    /** Ticks a game goes on for before she knows it, and between one try at it and the next. */
    static final int PLAYS = 400;

    /** @param light the fire or lamp @param trick what she learns by it, as it's called in her record */
    public record Camp(BlockPos light, String trick) {}

    private static final Map<Integer, String> FLOORS = Map.of(AbyssMap.CHOKMAH, "chokmah", AbyssMap.BINAH, "binah", AbyssMap.CHESED, "chesed", AbyssMap.GEVURAH, "gevurah", AbyssMap.TIFERET, "tiferet", AbyssMap.NETZACH, "netzach",
            AbyssMap.HOD, "hod", AbyssMap.YESOD, "yesod", AbyssMap.MALKUTH, "malkuth");
    /** What each looks like, till it has steps of its own. */
    private static final Map<String, int[]> LOOKS = Map.of("chokmah", new int[] {Acts.REACH, Acts.CLAP}, "binah", new int[] {Acts.ROLL, Acts.CLAP}, "chesed", new int[] {Acts.SPLASH, Acts.LAUGH}, "gevurah", new int[] {Acts.CHEER, Acts.WOBBLE},
            "tiferet", new int[] {Acts.WOBBLE, Acts.HOLD}, "netzach", new int[] {Acts.GLAD, Acts.CLAP}, "hod", new int[] {Acts.AIM, Acts.ROLL}, "yesod", new int[] {Acts.HOLD, Acts.PEEK}, "malkuth", new int[] {Acts.PAT, Acts.DRAW}, "fire", new int[] {Acts.SIT, Acts.CLAP});

    /** The camp a place is at, or null. In the overworld that's a lit campfire; in the Abyss a Vigil Lamp, or in Malkuth, which has none, a fire bowl; in Keter and Da'at nothing is. */
    public static @Nullable Camp near(ServerLevel level, BlockPos at) {
        if (level.dimension() == Level.OVERWORLD) {
            BlockPos fire = light(level, at, FIRE, s -> s.is(BlockTags.CAMPFIRES) && s.hasProperty(CampfireBlock.LIT) && s.getValue(CampfireBlock.LIT));
            return fire == null ? null : new Camp(fire, "fire");
        }
        if (level.dimension() != Abyss.LEVEL) return null;
        return floor(level, at, Slabs.slabAt(at.getX(), at.getZ()));
    }

    static @Nullable Camp floor(ServerLevel level, BlockPos at, int slab) {
        String floor = FLOORS.get(slab);
        if (floor == null) return null;
        BlockPos lamp = light(level, at, LAMP, s -> s.is(AbyssBlocks.VIGIL_LAMP.get()) || slab == AbyssMap.MALKUTH && s.is(AbyssBlocks.FIRE_BOWL.get()));
        return lamp == null ? null : new Camp(lamp, floor);
    }

    private static @Nullable BlockPos light(ServerLevel level, BlockPos at, int far, java.util.function.Predicate<BlockState> is) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-far, -far, -far), at.offset(far, far, far)))
            if (p.distSqr(at) <= far * far && (best == null || p.distSqr(at) < best.distSqr(at)) && level.isLoaded(p) && is.test(level.getBlockState(p))) best = p.immutable();
        return best;
    }

    static String trick(Camp camp) {
        return "camp_" + camp.trick;
    }

    /** Asked now and then of every child on a visit: if she's at a camp whose game she doesn't know, she plays it, by the light, and then she does. */
    static void plays(ServerLevel level, YardChild child, Life l) {
        if (!child.free()) return;
        Camp camp = near(level, l.visit.pos());
        if (camp == null || child.knows(trick(camp))) return;
        List<Step> game = new ArrayList<>();
        Vec3 light = Vec3.atBottomCenterOf(camp.light), by = light.add(l.visit.at().subtract(light).multiply(1, 0, 1).normalize().scale(2));
        Vec3 to = Hops.nearest(level, by, 2, v -> v.distanceTo(light) > 1.3);
        if (to != null && Hops.route(level, child.position(), to, l.visit.at(), List.of()) != null) game.add(Steps.goTo(to));
        int[] acts = LOOKS.get(camp.trick);
        int each = 40;
        for (int t = 0; t < PLAYS; t += each) game.add(Steps.doing(acts[t / each % acts.length], each, light));
        game.add(Steps.then(() -> child.learns(trick(camp))));
        game.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        child.starts(game, null);
    }
}
