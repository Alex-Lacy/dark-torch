package darktorch.king;

import darktorch.abyss.AbyssBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The throne hall of a palace (chesed-boss-king-of-tithes.md section 5): 25 wide, 16 high, 45 long. The gate is in the
 * middle of the near wall, the throne on its dais at the far end, the Coffer at the foot of the dais steps. Two rows of
 * four pillars; dry channels half a block deep down the middle and across between the pillars; a roof open in the
 * middle; the rod rack beside the gate; twelve windows round the throne.
 *
 * <p>Laid out in its own frame: x across (0 to 24), y up (0 floor to 15 roof), z from the gate (0) to the back wall (44).
 * {@link #place} turns that frame by a rotation about the corner, so for Rotation.NONE the gate faces north.
 */
public final class ThroneHall {
    private ThroneHall() {}

    public static final int WIDE = 25, HIGH = 16, LONG = 45;
    /** How big a hall is, in its own frame. */
    public static final Vec3i SIZE = new Vec3i(WIDE, HIGH, LONG);
    /** Where things stand, in the hall's own frame. */
    public static final BlockPos COFFER = new BlockPos(12, 1, 34), THRONE_SEAT = new BlockPos(12, 3, 40), RACK = new BlockPos(4, 1, 2), GATE = new BlockPos(12, 1, 1);
    static final int[] PILLAR_X = {6, 18}, PILLAR_Z = {8, 16, 24, 32}, CROSS_Z = {12, 20, 28};

    /**
     * Writes a hall with its near corner at corner, turned by rotation, touching nothing outside {@link #bounds}.
     * Safe on a world-generation region. Returns its bounds.
     */
    public static BoundingBox place(LevelAccessor level, BlockPos corner, Rotation rotation) {
        write(level, corner, rotation, false);
        return bounds(corner, rotation);
    }

    /** The blocks a hall takes, turned as placed. */
    public static BoundingBox bounds(BlockPos corner, Rotation rotation) {
        return BoundingBox.fromCorners(corner, corner.offset(new BlockPos(WIDE - 1, HIGH - 1, LONG - 1).rotate(rotation)));
    }

    /** Puts a hall back as generated for a fight: rods a player planted stay where they are. */
    static void restore(ServerLevel level, BlockPos corner, Rotation rotation) {
        write(level, corner, rotation, true);
    }

    private static void write(LevelAccessor level, BlockPos corner, Rotation rotation, boolean keepRods) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = 0; x < WIDE; x++)
            for (int y = 0; y < HIGH; y++)
                for (int z = 0; z < LONG; z++) {
                    BlockState b = template(x, y, z);
                    if (b == null) continue;
                    at.set(corner.offset(new BlockPos(x, y, z).rotate(rotation)));
                    if (keepRods && b.isAir() && level.getBlockState(at).is(net.minecraft.tags.BlockTags.LIGHTNING_RODS)) continue;
                    level.setBlock(at, b.rotate(rotation), Block.UPDATE_CLIENTS);
                    if (b.is(King.COFFER.get()) || b.is(King.RACK.get())) level.getBlockEntity(at);
                }
    }

    /** What stands at a place in the hall's frame, unturned. Null means it is left as it is (nothing, inside these bounds). */
    public static BlockState template(int x, int y, int z) {
        BlockState marble = block("palace_marble"), polished = block("polished_palace_marble"), carved = block("chiseled_palace_marble"), dark = block("polished_mercystone"), air = Blocks.AIR.defaultBlockState();
        boolean wallX = x == 0 || x == WIDE - 1, wallZ = z == 0 || z == LONG - 1;
        int out = Math.abs(x - 12), row = 99;
        for (int pz : PILLAR_Z) if (Math.abs(z - pz) < Math.abs(row)) row = z - pz;
        if (y == 0) {
            if (channel(x, z)) return block("palace_marble_slab").setValue(SlabBlock.TYPE, SlabType.BOTTOM);
            if (wallX || wallZ) return marble;
            // Dark lines from pillar to pillar, and rain carved along both sides of the channel.
            if (row == 0 || out == 6 && z <= 34) return dark;
            return out == 1 && z >= 3 && z <= 33 && z % 4 == 2 ? carved : polished;
        }
        if (y == HIGH - 1) {
            // The roof is a crown, open in the middle so that the storm can come in.
            if (out <= 5 && z >= 6 && z <= 34) return air;
            if (wallX || wallZ) return (x + z) % 3 == 0 ? carved : marble;
            return out <= 6 && z >= 5 && z <= 35 ? carved : dark;
        }
        if (z == 0) {
            if (out <= 2 && y <= 6) return air;
            if (y == 7 && out <= 3) return carved;
            if (Math.hypot(out, y - 11) < 2.5) return rose(x - 12, y - 11);
            int in = out - 9;
            if (Math.abs(in) <= 1 && y >= 4 && y <= (in == 0 ? 10 : 8)) return pane(in, y - 4, 7);
            return y <= 2 ? dark : marble;
        }
        if (wallX || wallZ) {
            if (y == 3 && wallX && z >= 36 && z <= 41) return King.WINDOW.get().defaultBlockState();
            // A long cloth down the wall at each side of the throne.
            if (z == LONG - 1 && Math.abs(out - 8) <= 1 && y >= 4 && y <= 13 && !(y == 4 && out == 8)) return cloth(out - 8, 13 - y);
            // Dark stone behind the throne, so that its white steps stand out from the gate.
            if (z == LONG - 1 && out <= 6 && y >= 3 && y <= 13) return dark;
            // A frieze of rain along the top.
            if (y == 11) return (x + z) % 2 == 0 ? carved : polished;
            if (y == 10 || y == 12) return polished;
            // A tall window in every bay, in a frame of dressed stone.
            int in = z < 8 ? z - 4 : z < 32 ? (z - 8) % 8 - 4 : 9;
            if (wallX && Math.abs(in) <= 1 && y >= 4 && y <= (in == 0 ? 9 : 8)) return pane(in, y - 4, 6);
            if (wallX && Math.abs(in) <= 2 && y >= 4) return polished;
            return y <= 2 ? dark : y == 3 ? polished : marble;
        }
        // The columns: a dark stepped foot, a tall shaft and a head, a cage of candles on that, brackets all round, and beams from one to the next and out to the walls.
        if (out == 6 && row == 0) return y == 1 ? dark : y <= 11 ? AbyssBlocks.column(y - 2, 9) : y == 12 ? block("candle_cage") : polished;
        if (y == 1 && Math.abs(out - 6) <= 1 && Math.abs(row) <= 1) return foot(x - (x < 12 ? 6 : 18), row);
        // The same against the side walls, a block out from them, and between those a sill and a cornice over head height.
        if (out == 11 && row == 0 && y <= 13) return y == 1 ? dark : y >= 12 ? polished : AbyssBlocks.column(y - 2, 9);
        if (out == 11 && z > 1 && z < 34) {
            int in = z < 8 ? z - 4 : (z - 8) % 8 - 4;
            if (y == 3 && Math.abs(in) <= 2) return bracket(x < 12 ? Direction.WEST : Direction.EAST);
            if (y == 4 && Math.abs(in) <= 2) return candles(x, z);
            if (y == 12) return bracket(x < 12 ? Direction.WEST : Direction.EAST);
        }
        if (y == 14 && (out == 6 || out > 6 && row == 0)) return polished;
        if (y == 13 && out == 6 && (row == 1 || row == -1)) return bracket(row < 0 ? Direction.SOUTH : Direction.NORTH);
        if (y == 13 && row == 0 && (out == 5 || out == 7 || out == 10)) return bracket(x < 12 == (out == 7) ? Direction.EAST : Direction.WEST);
        // The dais: one step up at 36 and 37, a second from 38, the throne on top.
        if (z >= 35 && x >= 4 && x <= 20) {
            if (y == 1 && z == 35) return block("palace_marble_stairs").setValue(StairBlock.FACING, Direction.SOUTH);
            if (y == 1 && z >= 36) return polished;
            if (y == 2 && z == 37) return block("palace_marble_stairs").setValue(StairBlock.FACING, Direction.SOUTH);
            if (y == 2 && z >= 38) return polished;
        }
        BlockState throne = throne(x, y, z);
        if (throne != null) return throne;
        if (x == COFFER.getX() && y == COFFER.getY() && z == COFFER.getZ()) return King.COFFER.get().defaultBlockState().setValue(TitheCofferBlock.FACING, Direction.NORTH);
        if (x == RACK.getX() && y == RACK.getY() && z == RACK.getZ()) return King.RACK.get().defaultBlockState().setValue(RodRackBlock.FACING, Direction.EAST);
        return air;
    }

    /** The step round a column's foot, rising to the middle: how far across and along from it. */
    private static BlockState foot(int dx, int dz) {
        BlockState step = block("mercystone_brick_stairs");
        if (dz == 0) return step.setValue(StairBlock.FACING, dx < 0 ? Direction.EAST : Direction.WEST);
        step = step.setValue(StairBlock.FACING, dz < 0 ? Direction.SOUTH : Direction.NORTH);
        return dx == 0 ? step : step.setValue(StairBlock.SHAPE, dx < 0 == dz < 0 ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT);
    }

    /** Candles left on the sills of the windows, in uneven groups. A few have gone out. */
    private static BlockState candles(int x, int z) {
        int roll = Math.floorMod(x * 7 + z * 13 + z / 3 * 5, 11);
        if (roll < 4) return Blocks.AIR.defaultBlockState();
        return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, roll < 6 ? 2 : roll < 8 ? 3 : 4).setValue(CandleBlock.LIT, roll != 7);
    }

    private static BlockState bracket(Direction to) {
        return block("palace_marble_stairs").setValue(StairBlock.FACING, to).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
    }

    /** Blue glass with a bolt down it, in a window three wide: how far across from the middle, how far up, and how high the middle is. */
    private static BlockState pane(int in, int up, int high) {
        // The bolt comes down on the slant, and back again.
        int bolt = new int[] {0, 1, 0, -1, 0, 1, 0}[Math.floorMod(up, 7)];
        return (up == high - 1 ? Blocks.STAINED_GLASS.lightBlue() : in == bolt ? Blocks.STAINED_GLASS.white() : Blocks.STAINED_GLASS.blue()).defaultBlockState();
    }

    /** The round window over the gate: his crown in slits of light, which is all of it that shows in the dark, and blue glass round it. */
    private static BlockState rose(int x, int y) {
        int a = Math.abs(x);
        if (y == -1 && a <= 1 || y == 1 && a == 2 || y == 2 && a == 0) return block("palace_lamp");
        return (y == 0 ? Blocks.STAINED_GLASS.white() : y == 1 && a == 0 ? Blocks.STAINED_GLASS.lightBlue() : Blocks.STAINED_GLASS.blue()).defaultBlockState();
    }

    /** The King's cloth, three wide and ten long: his crown in gold under its top, a bolt down it, and a band of light blue at the foot. */
    private static BlockState cloth(int in, int down) {
        boolean gold = down == 1 && in != 0 || down == 2, bolt = down >= 4 && down <= 7 && in == new int[] {1, 0, 0, -1}[down - 4] || down == 5 && in == 1 || down == 6 && in == -1;
        return (gold ? Blocks.WOOL.yellow() : bolt ? Blocks.WOOL.white() : down == 8 ? Blocks.WOOL.lightBlue() : Blocks.WOOL.blue()).defaultBlockState();
    }

    /**
     * The great empty throne: a seat two blocks high on the dais, its arms, and a high back, where a bolt falls down a
     * window of storm between two rows of pillars that step up to a point.
     */
    private static BlockState throne(int x, int y, int z) {
        int out = Math.abs(x - 12);
        ThroneMarbleBlock.Piece p = null;
        if (z >= 40 && z <= 41 && out <= 2 && (y == 3 || y == 4)) {
            p = y == 4 && z == 40 && out != 1 ? ThroneMarbleBlock.Piece.GILDED : ThroneMarbleBlock.Piece.PLAIN;
        } else if (z >= 39 && z <= 41 && out == 3 && y >= 3 && y <= 5) {
            p = z == 39 && y == 5 ? ThroneMarbleBlock.Piece.CROWNED : z == 39 ? ThroneMarbleBlock.Piece.PILLAR : ThroneMarbleBlock.Piece.PLAIN;
        } else if (z == 42 && y >= 3) {
            int top = new int[] {13, 12, 11, 10, 8}[Math.min(out, 4)];
            if (out > 4 || y > top) return null;
            if (y == top) p = ThroneMarbleBlock.Piece.POINT;
            else if (out >= 3) p = y == top - 1 ? ThroneMarbleBlock.Piece.CAPITAL : ThroneMarbleBlock.Piece.PILLAR;
            else if (y == 11 && out == 0) p = ThroneMarbleBlock.Piece.CROWNED;
            else if (out <= 1 && y >= 5 && y <= 10) p = out == 0 ? ThroneMarbleBlock.Piece.BOLT : ThroneMarbleBlock.Piece.STORM;
            else p = out == 2 && y % 2 == 0 || y > 10 ? ThroneMarbleBlock.Piece.GILDED : ThroneMarbleBlock.Piece.PLAIN;
        }
        return p == null ? null : King.THRONE.get().defaultBlockState().setValue(ThroneMarbleBlock.PIECE, p);
    }

    /** The fountain course down the middle and across between the pillars. */
    static boolean channel(int x, int z) {
        if (x == 12 && z >= 3 && z <= 33) return true;
        for (int cz : CROSS_Z) if (z == cz && x >= 7 && x <= 17) return true;
        return false;
    }

    static BlockState block(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("darktorch", id)).defaultBlockState();
    }

    // ---- A placed hall, found again from its Coffer ----

    /** A hall in the world: its near corner and how it is turned. */
    public record Hall(BlockPos corner, Rotation rotation) {
        /** A place in the hall's frame, in the world. */
        public BlockPos at(int x, int y, int z) {
            return corner.offset(new BlockPos(x, y, z).rotate(rotation));
        }

        public BlockPos at(BlockPos local) {
            return at(local.getX(), local.getY(), local.getZ());
        }

        public Vec3 centre(BlockPos local) {
            return Vec3.atBottomCenterOf(at(local));
        }

        /** The same place back in the hall's frame. */
        public BlockPos local(BlockPos world) {
            return world.subtract(corner).rotate(back(rotation));
        }

        public BoundingBox box() {
            return bounds(corner, rotation);
        }

        /** Inside the walls, floor to roof. */
        public boolean inside(Vec3 v) {
            BlockPos l = local(BlockPos.containing(v));
            return l.getX() > 0 && l.getX() < WIDE - 1 && l.getZ() > 0 && l.getZ() < LONG - 1 && l.getY() >= 0 && l.getY() < HIGH + 2;
        }

        public AABB space() {
            BoundingBox b = box();
            return new AABB(b.minX(), b.minY(), b.minZ(), b.maxX() + 1, b.maxY() + 3, b.maxZ() + 1);
        }

        /** Whether the hall's own block stands at this place (it can't be broken or filled in a fight). */
        public boolean fixed(BlockPos world) {
            BlockPos l = local(world);
            if (l.getX() < 0 || l.getX() >= WIDE || l.getY() < 0 || l.getY() >= HIGH || l.getZ() < 0 || l.getZ() >= LONG) return false;
            BlockState t = template(l.getX(), l.getY(), l.getZ());
            return t != null && !t.isAir();
        }

        /** Whether this place is a channel, or the half block of water over one. */
        public boolean channel(BlockPos world) {
            BlockPos l = local(world);
            return (l.getY() == 0 || l.getY() == 1) && ThroneHall.channel(l.getX(), l.getZ());
        }

        public Direction toGate() {
            return rotation.rotate(Direction.NORTH);
        }
    }

    static Rotation back(Rotation r) {
        return switch (r) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            default -> r;
        };
    }

    /** The hall a Coffer stands in, from where it stands and which way it faces. */
    public static Hall of(BlockPos coffer, Direction facing) {
        Rotation r = Rotation.NONE;
        for (Rotation q : Rotation.values()) if (q.rotate(Direction.NORTH) == facing) r = q;
        return new Hall(coffer.subtract(COFFER.rotate(r)), r);
    }

    /** The Coffer of the hall a throne block belongs to, if it is near. */
    static BlockPos cofferNear(Level level, BlockPos throne) {
        for (BlockPos q : BlockPos.betweenClosed(throne.offset(-12, -6, -12), throne.offset(12, 3, 12)))
            if (level.getBlockState(q).is(King.COFFER.get())) return q.immutable();
        return null;
    }

    /** Fills the channels with rainwater, or empties them. */
    static void flood(ServerLevel level, Hall hall, boolean wet) {
        for (int x = 0; x < WIDE; x++)
            for (int z = 0; z < LONG; z++) {
                if (!channel(x, z)) continue;
                BlockPos at = hall.at(x, 0, z);
                BlockState b = level.getBlockState(at);
                if (b.hasProperty(BlockStateProperties.WATERLOGGED) && b.getValue(BlockStateProperties.WATERLOGGED) != wet) level.setBlock(at, b.setValue(BlockStateProperties.WATERLOGGED, wet), Block.UPDATE_ALL);
            }
    }

    /** Lights as many of the twelve windows as the fraction says. */
    static void windows(ServerLevel level, Hall hall, double lit) {
        int on = (int) Math.ceil(12 * lit - 1e-6), k = 0;
        for (int side = 0; side < 2; side++)
            for (int z = 36; z <= 41; z++, k++) {
                BlockPos at = hall.at(side == 0 ? 0 : WIDE - 1, 3, z);
                BlockState b = level.getBlockState(at);
                if (b.is(King.WINDOW.get()) && b.getValue(HallWindowBlock.LIT) != k < on) level.setBlock(at, b.setValue(HallWindowBlock.LIT, k < on), Block.UPDATE_ALL);
            }
    }

    // ---- The throne and the Coffer, broken ----

    /** Breaking the throne calls him at once, and the palace dies when the fight ends. Breaking the Coffer kills the palace. */
    static void broken(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        if (KingFight.protects(level, pos)) {
            event.setCanceled(true);
            return;
        }
        BlockState b = event.getState();
        if (b.is(King.COFFER.get())) {
            if (level.getBlockEntity(pos) instanceof TitheCofferBlock.Coffer c) c.die();
            return;
        }
        if (!b.is(King.THRONE.get())) return;
        BlockPos coffer = cofferNear(level, pos);
        if (coffer == null || !(level.getBlockEntity(coffer) instanceof TitheCofferBlock.Coffer c) || c.dead) return;
        c.doomed = true;
        c.setChanged();
        KingFight.summon(level, of(coffer, level.getBlockState(coffer).getValue(TitheCofferBlock.FACING)), coffer, event.getPlayer() instanceof net.minecraft.server.level.ServerPlayer p ? p : null, false);
    }
}
