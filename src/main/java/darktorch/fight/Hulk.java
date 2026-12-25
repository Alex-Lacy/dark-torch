package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Eel-mother's hulk, as offsets from the middle of its broken stern. Five decks go down it like stairs, each four high and twelve long, and
 * each has a hatch in its far end over the near end of the next.
 */
final class Hulk {
    private Hulk() {}

    static final int DECKS = 5, DROP = 5, RUN = 8, LONG = 12, WIDE = 7;
    /** Where the others lie, at the end of the bilge. */
    static final Vec3 CLUTCH = new Vec3(0, -20, 40.5);
    /** The middles of the gratings in each deck but the last. */
    static final int[] GRATES = {-5, 0, 5};

    static final Arena PLACE = place();

    /** The deck somewhere is on, from 0 at the top. */
    static int deck(Vec3 off) {
        return Math.clamp((int) Math.ceil(-off.y / DROP - 0.05), 0, DECKS - 1);
    }

    static double floor(int deck) {
        return -DROP * deck;
    }

    /** The middle of the hatch down from a deck, at that deck's own level. */
    static Vec3 hatch(int deck) {
        return new Vec3(0, floor(deck), RUN * deck + 9);
    }

    static Vec3 grate(int deck, int which) {
        return new Vec3(GRATES[which], floor(deck), RUN * deck + 3);
    }

    /** Whether somewhere is inside it, give or take. */
    static boolean inside(Vec3 off, double give) {
        int k = deck(off);
        return Math.abs(off.x) < WIDE + 0.5 + give && off.y > floor(DECKS - 1) - 0.5 - give && off.y < 4 + give && off.z > RUN * k - 0.5 - give && off.z < RUN * k + LONG + give;
    }

    /** Keeps somewhere clear of a deck's walls. */
    static Vec3 within(int deck, Vec3 off, double clear) {
        return new Vec3(Math.clamp(off.x, -WIDE - 0.5 + clear, WIDE + 0.5 - clear), off.y, Math.clamp(off.z, RUN * deck - 0.5 + clear, RUN * deck + LONG - 0.5 - clear));
    }

    /** The blocks of a hatch's grating, and what's there when it's open. */
    static BlockPos[] bars(int deck) {
        BlockPos[] out = new BlockPos[9];
        for (int k = 0; k < 9; k++) out[k] = new BlockPos(k % 3 - 1, -DROP * deck - 1, RUN * deck + 8 + k / 3);
        return out;
    }

    static BlockState open(BlockPos bar) {
        return PLACE.blocks().get(bar);
    }

    static BlockState shut() {
        return Blocks.COPPER_GRATE.waxed().oxidized().defaultBlockState();
    }

    private static Arena place() {
        Arena a = new Arena();
        Block plank = AbyssBlocks.LAURELWOOD_PLANKS.get(), rib = AbyssBlocks.STRIPPED_LAURELWOOD_LOG.get();
        // The hull first, and then the rooms cut out of it.
        for (int k = 0; k < DECKS; k++) {
            int y0 = -DROP * k, z0 = RUN * k;
            for (int x = -WIDE - 2; x <= WIDE + 2; x++) for (int z = z0 - 1; z <= z0 + LONG; z++) for (int y = y0 - 2; y <= y0 + 5; y++) {
                // Rounded where it lies on its side.
                double out = Math.abs(x) - WIDE - (y == y0 - 2 || y == y0 + 5 ? -2 : y == y0 - 1 || y == y0 + 4 ? 1 : 2);
                if (out > 0) continue;
                BlockPos p = new BlockPos(x, y, z);
                boolean bone = Math.floorMod(z, 4) == 0 && Math.abs(x) >= WIDE + 1;
                a.set(p.getX(), y, z, bone ? rib : plank);
            }
        }
        for (int k = 0; k < DECKS; k++) {
            int y0 = -DROP * k, z0 = RUN * k;
            a.box(-WIDE, y0, z0, WIDE, y0 + 3, z0 + LONG - 1, Blocks.AIR);
            // White with old salt.
            for (int x = -WIDE; x <= WIDE; x++) for (int z = z0; z < z0 + LONG; z++) if (((x * 7 + z * 13 + k * 5) & 7) == 0 && Math.abs(x) > 2) a.set(x, y0 - 1, z, AbyssBlocks.MOON_SALT.get());
            for (int side : new int[] {-1, 1}) {
                a.set(side * WIDE, y0, z0 + 6, rib);
                a.set(side * WIDE, y0 + 1, z0 + 6, rib);
                a.set(side * WIDE, y0 + 2, z0 + 6, AbyssBlocks.DEW_LANTERN.get().defaultBlockState().setValue(darktorch.abyss.DewLanternBlock.LIT, true));
            }
            if (k == DECKS - 1) continue;
            for (int x : GRATES) a.box(x - 1, y0 - 1, z0 + 2, x + 1, y0 - 1, z0 + 4, Blocks.COPPER_GRATE.waxed().oxidized());
        }
        for (int k = 0; k < DECKS - 1; k++) {
            int y0 = -DROP * k;
            Vec3 h = hatch(k);
            int z = (int) h.z;
            a.box(-1, y0 - 1, z - 1, 1, y0 - 1, z + 1, Blocks.AIR);
            // A ladder down one side of it.
            for (int y = y0 - DROP; y < y0; y++) {
                a.set(-2, y, z, rib);
                a.set(-1, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
            }
        }
        // Her stern's broken off, and stands open on the shoal.
        a.box(-5, 0, -1, 5, 3, -1, Blocks.AIR);
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= -2; z++) for (int y = 0; y < 6; y++) a.set(x, y, z, Blocks.AIR);
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= -2; z++) for (int y = 1; y <= 2; y++) a.set(x, -y, z, y == 1 && z > -4 && (x + z & 1) == 0 ? plank : AbyssBlocks.VIOLET_SILT.get());
        return a;
    }
}
