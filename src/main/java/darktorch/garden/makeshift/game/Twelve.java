package darktorch.garden.makeshift.game;

import darktorch.abyss.AbyssBlocks;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Bodies;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Two twelves that stand without a sway, for an operator to put down and for the tests: one with kingdomstone in it and six pairs who hold on to each other, and one of blocks from the overworld and ten. */
final class Twelve {
    private Twelve() {}

    private static final Block W = Blocks.WOOL.white(), IRON = Blocks.IRON_BLOCK, ICE = Blocks.PACKED_ICE;

    /** Feet, belly and head of each, bottom first. */
    static final Block[][] KINGDOM = {{IRON, AbyssBlocks.KINGDOMSTONE.get(), W}, {ICE, AbyssBlocks.KINGDOMSTONE.get(), W}, {Blocks.OAK_PLANKS, AbyssBlocks.KINGDOMSTONE.get(), W}, {Blocks.HAY_BLOCK, AbyssBlocks.KINGDOMSTONE.get(), W},
            {W, AbyssBlocks.KINGDOMSTONE.get(), W}, {W, AbyssBlocks.KINGDOMSTONE.get(), W}, {IRON, W, W}, {W, Blocks.SAND, W}, {W, Blocks.HAY_BLOCK, W}, {W, W, W}, {W, W, W}, {W, W, W}};
    static final Block[][] OVERWORLD = {{IRON, IRON, W}, {IRON, ICE, W}, {IRON, Blocks.SAND, W}, {W, IRON, W}, {W, IRON, W}, {W, ICE, W}, {W, ICE, W}, {W, Blocks.HAY_BLOCK, W}, {W, W, W}, {W, W, W}, {W, W, W}, {W, W, W}};
    /** How many of each, from the second up, hold on to the one below. */
    static final int KINGDOM_HOLDS = 6, OVERWORLD_HOLDS = 10;

    static boolean[] holds(Block[][] bodies) {
        boolean[] all = new boolean[bodies.length];
        Arrays.fill(all, 1, 1 + (bodies == KINGDOM ? KINGDOM_HOLDS : bodies == OVERWORLD ? OVERWORLD_HOLDS : bodies.length - 1), true);
        return all;
    }

    static List<StackRules.Built> built(Block[][] bodies) {
        return Arrays.stream(bodies).map(b -> new StackRules.Built(Family.of(b[0].defaultBlockState()), Family.of(b[1].defaultBlockState()), Family.of(b[2].defaultBlockState()))).toList();
    }

    /** In rows behind the first, all one player's, each from another country, and those that have to know each other doing so. */
    static List<Makeshift> put(ServerLevel level, Block[][] bodies, boolean friends, UUID owner, Vec3 at, float yaw) {
        boolean[] holds = holds(bodies);
        Vec3 back = Vec3.directionFromRotation(0, yaw + 180), side = Vec3.directionFromRotation(0, yaw + 90);
        List<Makeshift> all = new ArrayList<>();
        for (int i = 0; i < bodies.length; i++) {
            Vec3 to = i == 0 ? at : at.add(back.scale(1.6 + (i - 1) / 4)).add(side.scale((i - 1) % 4 - 1.5));
            Makeshift m = Crew.put(level, to, yaw, bodies[i][0], bodies[i][1], bodies[i][2]);
            if (m == null) continue;
            m.stays = true;
            Record r = Records.of(m);
            r.owner = m.owner = owner;
            // Put down, and not on its way into anybody's pack.
            r.settled = true;
            r.from = i;
            m.home = at;
            r.home = net.minecraft.core.GlobalPos.of(level.dimension(), net.minecraft.core.BlockPos.containing(at));
            if (i > 0) {
                m.mark(Mark.LADDER);
                r.mark = Mark.LADDER.ordinal();
            }
            r.changed();
            // Known to be about from now on, not from its first tick. Until then it could be taken for missing, and made again.
            Bodies.stands(m);
            if (friends && holds[i] && !all.isEmpty()) {
                Record under = Records.of(all.getLast());
                r.grips.put(under.id, Records.GRIPS);
                under.grips.put(r.id, Records.GRIPS);
                under.changed();
            }
            all.add(m);
        }
        return all;
    }

    /** Up they go, in the order they were put down in. */
    static void climb(List<Makeshift> all) {
        if (all.size() < 2) return;
        Order.keep(all, all.getFirst().level().getGameTime());
        for (Makeshift m : all) if (m.mark() == Mark.LADDER) m.notes.put(Climb.NOW, true);
    }
}
