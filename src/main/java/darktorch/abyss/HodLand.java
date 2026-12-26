package darktorch.abyss;

import static darktorch.abyss.HodMap.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Builds Hod out of {@link HodMap}. Every block follows from its place alone, so any one of them can be worked out again later.
 * In a cell, the walls are at local x 0 and z 0 (the other two belong to the next cells), and height 0 is the floor, which is also the ceiling of the room below.
 */
final class HodLand {
    private static final BlockState AIR = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    private static final BlockState PLASTER = of(AbyssBlocks.HALL_PLASTER.get()), WAINSCOT = of(AbyssBlocks.HALL_WAINSCOT.get()), CEILING = of(AbyssBlocks.HALL_CEILING.get()), PARQUET = of(AbyssBlocks.HALL_PARQUET.get()),
            FLAG = of(AbyssBlocks.HALL_FLAGSTONE.get()), PLANKS = of(AbyssBlocks.HALLWOOD_PLANKS.get()), POST = of(AbyssBlocks.HALLWOOD_POST.get()), LAMP = of(AbyssBlocks.HALL_LAMP.get()), DULL = of(AbyssBlocks.DULL_HALL_LAMP.get()),
            SHELF = of(AbyssBlocks.ARCHIVE_SHELF.get()), WORN = of(AbyssBlocks.ARCHIVE_SHELF_WORN.get()), EMPTY = of(AbyssBlocks.ARCHIVE_SHELF_EMPTY.get()), PIGEONHOLES = of(AbyssBlocks.PIGEONHOLES.get()), DRAWERS = of(AbyssBlocks.CARD_DRAWERS.get()),
            NICHES = of(AbyssBlocks.SCROLL_NICHES.get()), LEAD = of(AbyssBlocks.LEAD_SHEET.get()), LEAD_DOOR = of(AbyssBlocks.LEAD_DOOR_LEAF.get()), CHARRED = of(AbyssBlocks.CHARRED_HALLWOOD.get()), CHARRED_SHELF = of(AbyssBlocks.CHARRED_SHELF.get()),
            PAPER = of(AbyssBlocks.LOOSE_PAPER.get()), FENCE = block("hallwood_fence"), BRASS = of(AbyssBlocks.HALL_BRASS.get()), RAIL = of(AbyssBlocks.HALL_BRASS_RAIL.get());
    private static final BlockState TABLE = block("hallwood_slab").setValue(SlabBlock.TYPE, SlabType.TOP), SEAT = block("hallwood_slab"), STEP = block("hallwood_stairs");

    private static BlockState of(Block b) {
        return b.defaultBlockState();
    }

    private static BlockState block(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name)).defaultBlockState();
    }

    private static BlockState brass(Direction.Axis way) {
        return BRASS.setValue(RotatedPillarBlock.AXIS, way);
    }

    private static BlockState step(Direction up, boolean over) {
        return STEP.setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, over ? Half.TOP : Half.BOTTOM);
    }

    private HodLand() {}

    // ---- One room's cell ----

    /** What a room is laid out as. */
    private enum Plan { BARE, STACKS, READING, CROSSING, DESKS, ROUND, WELL }

    /** Everything about one cell on one storey that its blocks need. */
    private static final class Cell {
        final HodMap map;
        final long cx, cz, h;
        final int s, i, doors, doorX, doorZ, light;
        final Floor f;
        final byte kind;
        final Room room;
        final Section section;
        final Plan plan;
        /** What furnishes it, by its place in {@link Finds}, or -1 if its plan does. */
        final int find;
        /** For a find that stands by a wall instead of filling its room: how far out from it, how far along it, and whether it's the low-x one. Or -1. */
        final int out, along;
        final boolean byX;
        /** What stands in it, if it's part of one of the big rooms that {@link HodHalls} furnishes, or null. */
        final String piece;
        /** Whether the room goes on past this cell's corner, whether its floor and its ceiling are open in the middle, and whether a great hall lies over its low-x or low-z wall. */
        final boolean corner, down, up, shaft, over, lodge, hallX, hallZ;

        Cell(HodMap map, long cx, int s, long cz) {
            this.map = map;
            this.cx = cx;
            this.s = s;
            this.cz = cz;
            f = map.at(cx, s, cz);
            i = index(cx, cz);
            kind = f.kind[i];
            room = f.room(i);
            section = f.section;
            doors = f.doors[i];
            doorX = map.doorAt(cx, s, cz, 0);
            doorZ = map.doorAt(cx, s, cz, 1);
            h = AbyssMap.mix(map.seed ^ 0x526F6F6DL, cx, s, cz);
            light = map.light(cx, s, cz);
            down = f.down[0] == i || f.down[1] == i;
            up = f.up[0] == i || f.up[1] == i;
            shaft = map.shaft(cx, s, cz);
            over = s > 0 && map.shaft(cx, s - 1, cz);
            lodge = map.lodge(cx, s, cz);
            hallX = kind != HALL && (doors & OPEN) == 0 && map.at(cx - 1, s, cz).kind[index(cx - 1, cz)] == HALL;
            hallZ = kind != HALL && (doors & OPEN << 1) == 0 && map.at(cx, s, cz - 1).kind[index(cx, cz - 1)] == HALL;
            corner = same(cx - 1, cz) && same(cx, cz - 1) && same(cx - 1, cz - 1);
            int n = pick(h, 1, 100);
            plan = shaft || over ? Plan.WELL : switch (section) {
                case STACKS -> n < 45 ? Plan.STACKS : n < 65 ? Plan.READING : n < 90 ? Plan.CROSSING : Plan.BARE;
                case LETTERS -> n < 30 ? Plan.DESKS : n < 70 ? Plan.CROSSING : n < 90 ? Plan.READING : Plan.BARE;
                case ACCOUNTS -> n < 60 ? Plan.DESKS : n < 90 ? Plan.STACKS : Plan.CROSSING;
                case SCROLLS -> n < 45 ? Plan.ROUND : n < 75 ? Plan.CROSSING : n < 90 ? Plan.READING : Plan.BARE;
                case BURNT -> n < 40 ? Plan.STACKS : n < 60 ? Plan.CROSSING : Plan.BARE;
                case SEALED -> n < 50 ? Plan.CROSSING : n < 80 ? Plan.STACKS : Plan.BARE;
            };
            piece = kind == MIDDLE ? HodHalls.room(section, room) : kind == HALL ? hall(map, cx, cz, room) : null;
            int in = kind != PLAIN || plan == Plan.WELL || up || down || lodge || s == STOREYS - 1 ? -1 : HodFinds.in(section, h, cx, s, cz), off = in < 0 ? -1 : HodFinds.out(in);
            // Not on a great hall's wall, which is books on both sides, nor let into lead.
            boolean x = (doors & OPEN) == 0 && !hallX, z = (doors & OPEN << 1) == 0 && !hallZ;
            boolean nowhere = off >= 0 && (!x && !z || off == 0 && section == Section.SEALED);
            find = nowhere ? -1 : in;
            out = nowhere ? -1 : off;
            byX = x && (!z || pick(h, 31, 2) == 0);
            int door = (doors & (byX ? DOOR : DOOR << 1)) == 0 ? -9 : byX ? doorX : doorZ;
            along = out < 0 ? 0 : HodFinds.leaves(find) && door > 0 ? door : door >= 8 ? 4 : 12;
        }

        /** Whether this is floor that a find by the wall needs for itself. */
        boolean kept(int lx, int lz) {
            return out >= 0 && Math.abs((byX ? lz : lx) - along) <= 4 && (byX ? lx : lz) <= out + 3;
        }

        private boolean same(long x, long z) {
            if (kind == PLAIN) return false;
            if (kind == TRUNK_ROOM) return map.trunkCell(x, z);
            return Math.floorDiv(x, (long) N) == Math.floorDiv(cx, (long) N) && Math.floorDiv(z, (long) N) == Math.floorDiv(cz, (long) N) && f.group[index(x, z)] == f.group[i];
        }

        /** A hall can go down through two sections: what's in it goes by the one its floor is in. */
        private static String hall(HodMap map, long cx, long cz, Room r) {
            return HodHalls.hall(map.section((int) Math.floorDiv(cx, (long) N), r.bottom(), (int) Math.floorDiv(cz, (long) N)), r);
        }

        int roll(int x, int y, int z, int n) {
            return pick(h, 1000 + x * 256 + z * 16 + y, n);
        }

        /** Whatever this section keeps its papers in. */
        BlockState shelf(int x, int y, int z) {
            int n = roll(x, y, z, 7);
            return switch (section) {
                case STACKS, SEALED -> n < 4 ? SHELF : n < 6 ? WORN : EMPTY;
                case LETTERS -> PIGEONHOLES;
                case ACCOUNTS -> DRAWERS;
                case SCROLLS -> NICHES;
                case BURNT -> n < 5 ? CHARRED_SHELF : AIR;
            };
        }

        BlockState wood() {
            return section == Section.BURNT ? CHARRED : PLANKS;
        }

        BlockState post() {
            return section == Section.BURNT ? CHARRED : section == Section.SEALED ? LEAD : POST;
        }

        BlockState lamp() {
            return light > 0 ? LAMP : DULL;
        }
    }

    // ---- Walls ----

    /** One block of a wall, so far along it. {@code door} is where its door starts, or below 0. */
    private static BlockState wall(Cell c, int along, int h, int door, boolean hall, boolean x) {
        if (h == 0) return PLANKS;
        if (door >= 0 && along >= door && along <= door + 1 && h <= 3) return AIR;
        boolean jamb = door >= 0 && (along == door - 1 || along == door + 2), lintel = door >= 0 && along >= door - 1 && along <= door + 2;
        int n = c.roll(x ? 0 : along, h, x ? along : 0, 100);
        switch (c.section) {
            case BURNT:
                if (jamb && h <= 4) return CHARRED;
                return burnt(c, along, h, x ? 1 : 2) ? AIR : n < 25 && h < 5 ? CHARRED_SHELF : CHARRED;
            case SEALED:
                return jamb && h <= 3 || lintel && h == 4 ? LEAD_DOOR : LEAD;
            default:
        }
        if (h == 5) return PLANKS;
        if (jamb || along == 8 && door < 0 && !hall) return h == 3 && along == 8 && !jamb ? c.lamp() : POST;
        if (lintel) return PLANKS;
        // A hall's own walls are books, all the way up. So is one wall in three of the stacks.
        if (hall || pick(c.h, x ? 7 : 8, 3) == 0) return along % 5 == 0 ? POST : c.shelf(x ? 0 : along, h, x ? along : 0);
        return h == 1 ? WAINSCOT : PLASTER;
    }

    /** Where the fire came through: a ragged hole in one wall of three and one floor of six, and none in the rest. */
    private static boolean burnt(Cell c, int a, int b, int which) {
        if (pick(c.h, 200 + which, which == 3 ? 6 : 3) != 0) return false;
        double da = a - 4 - pick(c.h, 210 + which, 8), db = which == 3 ? b - 4 - pick(c.h, 220 + which, 8) : (b - 2) * 1.2;
        return Math.sqrt(da * da + db * db) + AbyssMap.unit(c.h, 300 + a * 16 + b) * 1.4 < 3.3;
    }

    private static BlockState cell(Cell c, int lx, int h, int lz) {
        if (lx == 0 && lz == 0) {
            if (!c.corner) return h == 0 || h == 5 ? PLANKS : c.post();
        } else if (lx == 0) {
            if ((c.doors & OPEN) == 0) return wall(c, lz, h, (c.doors & DOOR) != 0 ? c.doorX : -9, c.kind == HALL || c.hallX, true);
        } else if (lz == 0 && (c.doors & OPEN << 1) == 0) return wall(c, lx, h, (c.doors & DOOR << 1) != 0 ? c.doorZ : -9, c.kind == HALL || c.hallZ, false);
        if (c.kind == HALL || c.kind == MIDDLE) return big(c, lx, h, lz);
        if (h == 0) return floor(c, lx, lz);
        if (c.kind == TRUNK_ROOM) return paper(c, lx, h, lz);
        return plain(c, lx, h, lz);
    }

    /** The floor of a room, or air where it's open. */
    private static BlockState floor(Cell c, int lx, int lz) {
        if (c.down && lx >= 5 && lx <= 8 && (lz == 7 || lz == 8)) return AIR;
        boolean middle = lx >= SHAFT_FROM && lx <= SHAFT_TO && lz >= SHAFT_FROM && lz <= SHAFT_TO;
        if (c.shaft && middle) return AIR;
        // The lowest rooms are open to the cloud, some of them.
        if (c.s == STOREYS - 1 && c.kind == PLAIN && !c.up && !c.lodge && (c.h & 3) == 0 && middle) return AIR;
        if (c.section == Section.BURNT) return c.s < STOREYS - 1 && c.kind == PLAIN && c.find < 0 && !c.up && !c.down && burnt(c, lx, lz, 3) ? AIR : CHARRED;
        if (c.section == Section.SEALED) return LEAD;
        boolean edge = lx < 3 || lx > 13 || lz < 3 || lz > 13;
        return switch (c.section) {
            case SCROLLS -> edge ? PLANKS : FLAG;
            case ACCOUNTS -> FLAG;
            default -> edge && c.kind == PLAIN ? PLANKS : PARQUET;
        };
    }

    private static BlockState paper(Cell c, int lx, int h, int lz) {
        return h == 1 && c.section != Section.BURNT && c.roll(lx, 1, lz, c.section == Section.LETTERS ? 22 : 60) == 0 && floor(c, lx, lz) != AIR ? PAPER : AIR;
    }

    /** The plate by a door, on the room's side of the wall. */
    private static BlockState mark(Cell c, int lx, int h, int lz) {
        if (h != 3 || c.section == Section.BURNT) return null;
        BlockState mark = AbyssBlocks.SHELFMARK.get().defaultBlockState();
        if (lx == 1 && (c.doors & DOOR) != 0 && lz == c.doorX + 2) return mark.setValue(ShelfmarkBlock.FACING, Direction.EAST);
        if (lz == 1 && (c.doors & DOOR << 1) != 0 && lx == c.doorZ + 2) return mark.setValue(ShelfmarkBlock.FACING, Direction.SOUTH);
        return null;
    }

    private static BlockState plain(Cell c, int lx, int h, int lz) {
        BlockState mark = mark(c, lx, h, lz);
        if (mark != null) return mark;
        // The message tubes run from room to room through the walls, close under the ceiling.
        if (c.section == Section.LETTERS && h == 5 && lz == 2) return brass(Direction.Axis.X);
        if (c.up) {
            if ((lz == 7 || lz == 8) && lx >= 4 && lx <= 8) {
                int k = lx - 4;
                if (h == 1 + k) return c.section == Section.BURNT ? CHARRED : step(Direction.EAST, false);
                if (h < 1 + k) return c.wood();
            }
            return paper(c, lx, h, lz);
        }
        if (c.down) return h == 1 && (lx >= 5 && lx <= 8 && (lz == 6 || lz == 9) || lx == 4 && lz >= 6 && lz <= 9) ? FENCE : AIR;
        if (c.lodge) return lodge(c, lx, h, lz);
        // A way two wide is kept clear all round.
        if (lx < 3 || lx > 13 || lz < 3 || lz > 13) return paper(c, lx, h, lz);
        int fx = Math.abs(lx - 8), fz = Math.abs(lz - 8);
        if (h == 5 && fx == 0 && fz == 0 && c.plan != Plan.WELL && c.plan != Plan.STACKS && c.section != Section.BURNT) return c.lamp();
        if (c.find >= 0 && c.out < 0 || c.kept(lx, lz)) return paper(c, lx, h, lz);
        BlockState in = switch (c.plan) {
            case STACKS -> h < 5 && fx != 0 && (lz == 4 || lz == 7 || lz == 10 || lz == 13) ? c.shelf(lx, h, lz) : h == 5 && fx == 0 && lz % 3 == 0 && c.section != Section.BURNT ? c.lamp() : AIR;
            case READING -> fx <= 4 && (fz == 2 || fz == 4) && h == 1 ? fz == 2 ? fx == 4 || fx == 0 ? FENCE : TABLE : AIR : fz == 2 && fx == 2 && h == 2 ? AbyssBlocks.READING_LAMP.get().defaultBlockState().setValue(ReadingLampBlock.LIT, c.light > 0)
                    : fz == 3 && fx < 4 && h == 1 ? SEAT : fx == 5 && fz == 5 ? c.post() : AIR;
            // Four blocks of shelves with a crossing between them: the nearest thing to a corridor, with too many ways out of it.
            case CROSSING -> fx >= 2 && fz >= 2 ? fx == 2 && fz == 2 ? c.post() : h == 5 ? c.wood() : c.shelf(lx, h, lz) : AIR;
            case DESKS -> lz % 3 == 0 && lx % 3 != 2 ? h == 1 ? lx % 3 == 0 ? DRAWERS : TABLE : h == 2 && lx % 3 == 1 && c.roll(lx, 2, lz, 3) == 0 ? PAPER : AIR : h == 1 && lz % 3 == 1 && lx % 3 == 1 ? SEAT : AIR;
            case ROUND -> {
                double d = Math.sqrt(fx * fx + fz * fz);
                yield d > 5.3 || d <= 4.3 || fx == 0 || fz == 0 ? h == 1 && d < 1.5 ? d == 0 ? POST : AIR : h == 2 && d == 0 ? PAPER : h == 5 && d > 4.3 && d <= 5.3 ? PLANKS : AIR : h < 5 ? c.shelf(lx, h, lz) : PLANKS;
            }
            // Borges's galleries: a low rail round the opening, and shelves on four sides behind you.
            case WELL -> h == 1 && c.shaft && Math.max(fx, fz) == 3 ? RAIL : Math.max(fx, fz) == 5 && Math.min(fx, fz) >= 2 ? h == 5 ? PLANKS : Math.min(fx, fz) == 5 ? POST : c.shelf(lx, h, lz) : AIR;
            case BARE -> AIR;
        };
        return in == AIR ? paper(c, lx, h, lz) : in;
    }

    /** The porter's lodge: a little room in the room, with the lamp in it, a bed, and somewhere to put things. */
    private static BlockState lodge(Cell c, int lx, int h, int lz) {
        int fx = lx - 8, fz = lz - 8, out = Math.max(Math.abs(fx), Math.abs(fz));
        if (out > 5) return paper(c, lx, h, lz);
        if (out == 5) {
            if (h == 5) return PLANKS;
            if (Math.abs(fx) == Math.abs(fz)) return POST;
            boolean door = fz == 5 && Math.abs(fx) <= 1, window = h >= 2 && h <= 3 && Math.min(Math.abs(fx), Math.abs(fz)) <= 1;
            return door ? h < 4 ? AIR : PLANKS : window ? FENCE : h == 1 ? WAINSCOT : h == 4 ? PLANKS : PLASTER;
        }
        if (h == 1) {
            if (fx == 0 && fz == 0) return AbyssBlocks.VIGIL_LAMP.get().defaultBlockState();
            if (fz == -4 && fx >= -4 && fx <= -2) return DRAWERS;
            if (fz == -4 && fx >= 1 && fx <= 2) return TABLE;
            if (fz == -3 && fx == 1) return SEAT;
        }
        if (h <= 4 && fx == 4 && fz >= -3 && fz <= 0) return SHELF;
        if (h == 2 && fz == -4 && fx == 2) return PAPER;
        return AIR;
    }

    // ---- Rooms of many cells ----

    private static BlockState big(Cell c, int lx, int h, int lz) {
        Room r = c.room;
        int x = (Math.floorMod((int) c.cx, N) - r.x0()) * CELL + lx, z = (Math.floorMod((int) c.cz, N) - r.z0()) * CELL + lz, w = (r.x1() - r.x0() + 1) * CELL, d = (r.z1() - r.z0() + 1) * CELL;
        int inX = Math.min(x, w - x), inZ = Math.min(z, d - z), in = Math.min(inX, inZ), wide = c.kind == HALL ? 6 : 4, y = (r.bottom() - c.s) * STOREY + h, tall = (r.bottom() - r.top() + 1) * STOREY;
        boolean ground = c.s == r.bottom(), top = c.s == r.top(), edge = in == wide;
        // Along the edge of the gallery: posts every eighth block, counted from the middle so that both ends match.
        int along = inX == wide ? Math.abs(z - d / 2) : Math.abs(x - w / 2), bay = along % 8;
        boolean post = edge && (bay == 0 || inX == wide && inZ == wide);
        if (h == 0) {
            if (ground) return big(c, x, z, w, d, in, wide);
            if (in <= wide) return c.section == Section.BURNT ? c.roll(lx / 2, 9, lz / 2, 9) == 0 && !post ? AIR : CHARRED : edge ? PLANKS : c.section == Section.SEALED ? LEAD : PARQUET;
            BlockState over = bridge(c, x, z, w, d, 0, wide);
            return over != AIR ? over : c.kind == HALL ? hall(c, r, x, y, z, w, d, tall, false, h, lx, lz) : AIR;
        }
        if (post) return h == 3 && c.section != Section.BURNT && along % 16 == 0 ? c.lamp() : c.post();
        if (edge) {
            // Under each gallery the posts lean out to it.
            if (h == 5) return c.wood();
            if (h == 4 && (bay == 1 || bay == 7) && c.section != Section.BURNT) return step(inX == wide ? (along == z - d / 2) == (bay == 7) ? Direction.SOUTH : Direction.NORTH : (along == x - w / 2) == (bay == 7) ? Direction.EAST : Direction.WEST, true);
            if (h == 1 && !ground) return bridgeAt(c, x, z, w, d) ? AIR : c.section == Section.BURNT && c.roll(lx, 1, lz, 3) == 0 ? AIR : c.section == Section.BURNT ? CHARRED : RAIL;
            return AIR;
        }
        if (in < wide) {
            BlockState mark = mark(c, lx, h, lz);
            return mark != null ? mark : h == 5 && in == 3 && bay(x, z, w, d, inX, inZ) == 4 && c.section != Section.BURNT ? c.lamp() : paper(c, lx, h, lz);
        }
        // Beams under the ceiling, one to each pair of posts.
        if (top && h == 5 && (Math.abs(x - w / 2) % 16 == 8 || Math.abs(z - d / 2) % 16 == 8)) return c.wood();
        BlockState b = bridge(c, x, z, w, d, h, wide);
        if (b != AIR) return b;
        return c.kind == HALL ? hall(c, r, x, y, z, w, d, tall, ground, h, lx, lz) : middle(c, x, z, w, d, ground, h, tall, y);
    }

    private static int bay(int x, int z, int w, int d, int inX, int inZ) {
        return Math.abs(inX < inZ ? z - d / 2 : x - w / 2) % 8;
    }

    /** The ground floor of a big room: a border, bands across, and a star in the middle. */
    private static BlockState big(Cell c, int x, int z, int w, int d, int in, int wide) {
        if (c.section == Section.BURNT) return CHARRED;
        if (c.section == Section.SEALED) return LEAD;
        int fx = Math.abs(x - w / 2), fz = Math.abs(z - d / 2);
        if (in <= wide) return in == wide ? PLANKS : PARQUET;
        double r = Math.sqrt(fx * fx + fz * fz);
        if (r < 12) return r > 10.8 || fx == 0 || fz == 0 || fx == fz || r < 3 ? PLANKS : FLAG;
        return fx % 16 == 8 || fz % 16 == 8 ? PLANKS : c.kind == HALL ? FLAG : PARQUET;
    }

    /** Which storeys of a great hall have a bridge over them, and which way: every third, turn about. */
    private static boolean bridged(Cell c, boolean alongX) {
        if (c.kind != HALL || c.piece != null || c.s == c.room.bottom() || c.section == Section.BURNT) return false;
        int up = c.room.bottom() - c.s;
        return up % 3 == 2 && (up / 3 + (int) (c.room.hash() & 1) & 1) == (alongX ? 0 : 1);
    }

    private static boolean bridgeAt(Cell c, int x, int z, int w, int d) {
        return bridged(c, true) && Math.abs(z - d / 2 - bridgeOff(c)) <= 1 || bridged(c, false) && Math.abs(x - w / 2 - bridgeOff(c)) <= 1;
    }

    private static int bridgeOff(Cell c) {
        return pick(c.room.hash(), 60 + c.s, 3) * 16 - 16 + 4;
    }

    private static BlockState bridge(Cell c, int x, int z, int w, int d, int h, int wide) {
        for (boolean alongX : new boolean[] {true, false}) {
            if (!bridged(c, alongX)) continue;
            int off = Math.abs((alongX ? z - d / 2 : x - w / 2) - bridgeOff(c)), along = Math.abs(alongX ? x - w / 2 : z - d / 2);
            if (off > 2) continue;
            if (h == 0) return off == 2 ? PLANKS : PARQUET;
            if (h == 1 && off == 2) return RAIL;
            if (h <= 3 && off == 2 && along % 12 == 0) return h == 3 ? c.lamp() : FENCE;
        }
        return AIR;
    }

    private static BlockState middle(Cell c, int x, int z, int w, int d, boolean ground, int h, int tall, int y) {
        int fx = Math.abs(x - w / 2), fz = Math.abs(z - d / 2);
        // One big light on a brass rod.
        if (c.section != Section.BURNT && fx + fz == 0 && y > tall - 4) return brass(Direction.Axis.Y);
        if (c.section != Section.BURNT && y == tall - 4 && Math.max(fx, fz) <= 1) return fx + fz == 0 ? PLANKS : c.lamp();
        if (!ground || h > 4 || c.piece != null) return AIR;
        boolean table = fz >= 3 && fz <= 4 && fx <= 8 && fx != 0;
        if (c.section == Section.BURNT) return h < 3 && fz % 4 == 3 && c.roll(x & 15, h, z & 15, 3) != 0 ? CHARRED_SHELF : AIR;
        if (pick(c.room.hash(), 9, 2) == 0) {
            if (table && h == 1) return fx % 4 == 1 && fz == 3 ? FENCE : TABLE;
            if (h == 2 && fz == 3 && fx % 4 == 3 && fx < 9) return AbyssBlocks.READING_LAMP.get().defaultBlockState().setValue(ReadingLampBlock.LIT, c.light > 0);
            return h == 1 && (fz == 2 || fz == 5) && fx <= 8 && fx % 2 == 1 ? SEAT : AIR;
        }
        return fz >= 2 && fz % 3 == 0 && fx >= 2 && fx <= 9 && h <= 3 ? c.shelf(x & 15, h, z & 15) : AIR;
    }

    /** What stands and hangs in a great hall. */
    private static BlockState hall(Cell c, Room r, int x, int y, int z, int w, int d, int tall, boolean ground, int h, int lx, int lz) {
        int fx = Math.abs(x - w / 2), fz = Math.abs(z - d / 2);
        double far = Math.sqrt(fx * fx + fz * fz);
        boolean burnt = c.section == Section.BURNT;
        int what = c.piece != null ? -1 : pick(r.hash(), 70, 3);
        if (what == 0 && !burnt) {
            // An armillary: three brass rings, one inside another, round a lamp.
            double up = y - tall * 0.55, all = Math.sqrt(far * far + up * up);
            int sx = x - w / 2, sz = z - d / 2;
            if (all < 2.3) return all < 1.3 ? PLANKS : c.lamp();
            if (Math.abs(all - 11) < 0.8 && Math.abs(up) < 0.6) return brass(fx > fz ? Direction.Axis.Z : Direction.Axis.X);
            if (Math.abs(all - 9.4) < 0.8 && Math.abs(sx * 0.8 + up * 0.6) < 0.8) return brass(fz > 5 ? Direction.Axis.X : Direction.Axis.Z);
            if (Math.abs(all - 7.4) < 0.8 && Math.abs(sz * 0.95 - up * 0.3) < 0.8) return brass(Math.abs(up) > 5 ? Direction.Axis.X : Direction.Axis.Y);
            if (far < 0.5 && y > tall * 0.55 + 7.6) return brass(Direction.Axis.Y);
        } else if (what == 1) {
            // A tower of shelves with a stair round it, up to three quarters of the way.
            int high = tall * 3 / 4;
            if (y <= high && far < 4.6) return y % STOREY == 0 ? c.wood() : far > 3.6 && (fx == fz || fx == 0 || fz == 0) ? c.post() : c.shelf(lx, h, lz);
            if (y <= high && far < 8.2 && !burnt) {
                double turn = (Math.atan2(z - d / 2, x - w / 2) / (Math.PI * 2) + 1) % 1, at = turn * 16;
                int level = Math.floorMod((int) Math.floor(at) - (y - 1), 16);
                if (level == 0) return SEAT;
                if (level == 15 && far > 7.2) return AIR;
                if (y > 1 && level == 1 && far < 5.6) return PLANKS;
            }
            if (y == high + 1 && far < 4.6 && !burnt) return far > 3.6 ? RAIL : AIR;
        }
        // Lamps on long rods, no two rows at one height.
        if (!burnt && fx % 16 == 0 && fz % 16 == 0 && (fx > 12 || fz > 12)) {
            int low = tall - 7 - pick(r.hash(), 80 + fx + fz * 3, Math.max(1, tall / 2));
            if (y > low) return brass(Direction.Axis.Y);
            if (y == low) return PLANKS;
            if (y == low - 1) return c.lamp();
        } else if (!burnt && (fx % 16 == 1 && fz % 16 == 0 || fx % 16 == 15 && fz % 16 == 0 || fz % 16 == 1 && fx % 16 == 0 || fz % 16 == 15 && fx % 16 == 0) && (fx > 13 || fz > 13)) {
            int nx = (fx + 1) / 16 * 16, nz = (fz + 1) / 16 * 16;
            if ((nx > 12 || nz > 12) && y == tall - 7 - pick(r.hash(), 80 + nx + nz * 3, Math.max(1, tall / 2))) return c.lamp();
        }
        if (!ground || far < 13 || c.piece != null && Math.max(fx, fz) <= HodHalls.REACH) return AIR;
        // On the ground, long cases with tables between them.
        int row = fz % 8, bay = fx % 16;
        if (bay < 3) return paper(c, lx, h, lz);
        if (row == 4 || row == 5) return h < 4 ? bay == 3 || bay == 15 ? h == 3 ? AIR : c.post() : c.shelf(lx, h, lz) : AIR;
        if (row == 0 && !burnt) return h == 1 ? bay % 6 == 3 ? FENCE : TABLE : h == 2 && bay % 6 == 0 ? AbyssBlocks.READING_LAMP.get().defaultBlockState().setValue(ReadingLampBlock.LIT, true) : AIR;
        return (row == 1 || row == 7) && h == 1 && bay % 3 == 1 && !burnt ? SEAT : paper(c, lx, h, lz);
    }

    // ---- The Tree ----

    // Its boughs go out three hundred blocks through the walls, thicker all the way in: whoever follows the wood comes to the trunk.

    /** A length of bough: from, to, and how thick at each end. */
    private record Limb(double x0, double y0, double z0, double r0, double x1, double y1, double z1, double r1) {
        boolean in(double x, double y, double z) {
            double px = x - x0, py = y - y0, pz = z - z0, ax = x1 - x0, ay = y1 - y0, az = z1 - z0;
            double k = Math.clamp((px * ax + py * ay + pz * az) / (ax * ax + ay * ay + az * az), 0, 1), r = r0 + (r1 - r0) * k;
            double qx = px - ax * k, qy = py - ay * k, qz = pz - az * k;
            return qx * qx + qy * qy + qz * qz <= r * r;
        }
    }

    private static final int LONGEST = 330;
    private static final ConcurrentHashMap<Long, List<Limb>> LIMBS = new ConcurrentHashMap<>();

    private static List<Limb> limbs(Hearts.Heart t) {
        if (LIMBS.size() > 200) LIMBS.clear();
        return LIMBS.computeIfAbsent(t.hash(), k -> {
            List<Limb> out = new ArrayList<>();
            for (int n = 0; n < 20; n++) {
                long h = AbyssMap.mix(t.hash(), n, 0x426F75, 1);
                double a = AbyssMap.unit(h, 0) * Math.PI * 2, x = t.x(), y = HodMap.TOP - 26 - n * 28, z = t.z(), r = 5.6;
                for (int q = 0; q < 28; q++) {
                    double way = a + (AbyssMap.unit(h, 10 + q) - 0.5) * 0.9, nx = x + Math.cos(way) * 11, ny = y + (AbyssMap.unit(h, 40 + q) - 0.4) * 5, nz = z + Math.sin(way) * 11, nr = Math.max(0.8, r - 0.17);
                    out.add(new Limb(x, y, z, r, nx, ny, nz, nr));
                    x = nx;
                    y = ny;
                    z = nz;
                    r = nr;
                }
            }
            return out;
        });
    }

    /** A place well out along a bough of a trunk, where it's still a sight in a room. */
    static double[] bough(Hearts.Heart t) {
        Limb l = limbs(t).get(28 * 4 + 21);
        return new double[] {l.x0, l.y0, l.z0};
    }

    /** Doors, stairs and the way round each wall, which wood must leave clear. */
    private static boolean way(Cell c, int lx, int h, int lz) {
        if (h < 1 || h > 3) return false;
        if (lx == 0) return (c.doors & DOOR) != 0 && lz >= c.doorX && lz <= c.doorX + 1 || (c.doors & OPEN) != 0;
        if (lz == 0) return (c.doors & DOOR << 1) != 0 && lx >= c.doorZ && lx <= c.doorZ + 1 || (c.doors & OPEN << 1) != 0;
        return lx <= 2 || lx >= 14 || lz <= 2 || lz >= 14 || (c.up || c.down) && lx < 11;
    }

    private static void tree(AbyssGenerator.Builder b, HodMap map) {
        Hearts.Heart t = map.heart(b.vx + 8, b.vz + 8);
        double far = AbyssMap.hypot(b.vx + 8 - t.x(), b.vz + 8 - t.z());
        if (far > LONGEST + 12) return;
        BlockState wood = (t.alive() ? AbyssBlocks.SEALED_HEARTWOOD : AbyssBlocks.SEALED_DEAD_HEARTWOOD).get().defaultBlockState(), bark = AbyssBlocks.VEILBARK.get().defaultBlockState();
        java.util.Map<Long, Cell> cells = new java.util.HashMap<>();
        for (Limb l : limbs(t)) {
            double r = Math.max(l.r0, l.r1) + 1;
            for (long x = Math.max(b.vx, (long) Math.floor(Math.min(l.x0, l.x1) - r)); x <= Math.min(b.vx + 15, (long) Math.ceil(Math.max(l.x0, l.x1) + r)); x++)
                for (long z = Math.max(b.vz, (long) Math.floor(Math.min(l.z0, l.z1) - r)); z <= Math.min(b.vz + 15, (long) Math.ceil(Math.max(l.z0, l.z1) + r)); z++)
                    for (int y = (int) Math.floor(Math.min(l.y0, l.y1) - r); y <= Math.max(l.y0, l.y1) + r; y++) {
                        int s = storey(y);
                        if (s < 0 || s >= STOREYS || !l.in(x + 0.5, y + 0.5, z + 0.5)) continue;
                        int cx = HodMap.cell(x), cz = HodMap.cell(z);
                        if (way(cells.computeIfAbsent((long) s << 2 | (cx & 1) << 1 | cz & 1, k -> new Cell(map, cx, s, cz)), local(x), y - floorY(s), local(z))) continue;
                        b.put(x, y, z, wood);
                    }
        }
        if (far < TRUNK + 14) for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x + 0.5 - t.x(), dz = z + 0.5 - t.z(), d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx);
            if (d > TRUNK + 2.5) continue;
            for (int y = Slabs.downAt(AbyssMap.HOD) - 90; y <= Slabs.MAX_Y; y++) {
                double r = TRUNK + 1.2 * Math.sin(a * 5 + y * 0.045) + 0.8 * Math.sin(a * 9 - y * 0.07);
                if (d <= r) b.put(x, y, z, d <= r - 1.5 ? wood : y > HodMap.TOP || y < HodMap.BOTTOM ? bark : AbyssBlocks.HALLWOOD_BARK.get().defaultBlockState());
            }
        }
    }

    // ---- A chunk ----

    static void build(AbyssGenerator.Builder b) {
        HodMap map = b.map.hod;
        int c0 = HodMap.cell(b.vx), c1 = HodMap.cell(b.vx + 15), d0 = HodMap.cell(b.vz), d1 = HodMap.cell(b.vz + 15);
        for (int cx = c0; cx <= c1; cx++) for (int cz = d0; cz <= d1; cz++) {
            int x0 = (int) Math.max(0, b.vx - start(cx)), x1 = (int) Math.min(15, b.vx + 15 - start(cx)), z0 = (int) Math.max(0, b.vz - start(cz)), z1 = (int) Math.min(15, b.vz + 15 - start(cz));
            for (int s = 0; s < STOREYS; s++) {
                Cell c = new Cell(map, cx, s, cz);
                int floor = floorY(s);
                for (int h = 0; h < STOREY; h++) for (int lz = z0; lz <= z1; lz++) for (int lx = x0; lx <= x1; lx++) {
                    BlockState block = cell(c, lx, h, lz);
                    if (block != AIR) b.fast(start(cx) + lx, floor + h, start(cz) + lz, block);
                }
                if (s == 0) for (int y = HodMap.TOP; y < HodMap.TOP + ATTIC; y++) for (int lz = z0; lz <= z1; lz++) for (int lx = x0; lx <= x1; lx++) {
                    // No roof: the attics' walls go on up into the cloud, bare.
                    boolean wall = lx == 0 && lz == 0 ? !c.corner : lx == 0 ? (c.doors & OPEN) == 0 : lz == 0 && (c.doors & OPEN << 1) == 0;
                    if (wall) b.fast(start(cx) + lx, y, start(cz) + lz, lx == 0 && lz == 0 || lx == 8 || lz == 8 ? POST : (y - HodMap.TOP) % 12 == 11 ? PLANKS : PLASTER);
                }
                if (c.find >= 0) {
                    AbyssMap.Island room = new AbyssMap.Island(AbyssMap.HOD, start(cx) + 8.5, floor, start(cz) + 8.5, 9, 9, AbyssMap.Kind.FIND, false, c.h, null, AbyssMap.Form.PLAIN, c.find);
                    FindSites.build(c.out < 0 ? new AbyssSites.Site(b, room)
                            : new AbyssSites.Site(b, room, start(cx) + (c.byX ? c.out : c.along), floor, start(cz) + (c.byX ? c.along : c.out), c.h, (c.byX ? 3 : 0) + (HodFinds.leaves(c.find) ? 2 : 0) & 3));
                }
                chest(b, c);
            }
        }
        pieces(b, map);
        chutes(b, map);
        tree(b, map);
    }

    private static final BlockState PIPE = net.minecraft.world.level.block.Blocks.CUT_COPPER.waxed().unaffected().defaultBlockState(), BAND = net.minecraft.world.level.block.Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState(), GRATE = net.minecraft.world.level.block.Blocks.COPPER_GRATE.waxed().unaffected().defaultBlockState();

    /** The chutes that returned books go down, and the room each lets out in, where part of the floor is open to the cloud. */
    private static void chutes(AbyssGenerator.Builder b, HodMap map) {
        for (int rx = Math.floorDiv(HodMap.cell(b.vx - 7), N); rx <= Math.floorDiv(HodMap.cell(b.vx + 22), N); rx++) for (int rz = Math.floorDiv(HodMap.cell(b.vz - 7), N); rz <= Math.floorDiv(HodMap.cell(b.vz + 22), N); rz++)
            for (HodMap.Chute c : map.chutes(rx, rz)) {
                long x = start(c.cx()), z = start(c.cz());
                if (x < b.vx - 7 || x > b.vx + 22 || z < b.vz - 7 || z > b.vz + 22) continue;
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (b.inside(x + dx, z + dz)) pipe(b, c, x, z, dx, dz);
                for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) if (b.inside(x + dx, z + dz)) sorting(b, c, x, z, dx, dz);
            }
    }

    private static void pipe(AbyssGenerator.Builder b, HodMap.Chute c, long x, long z, int dx, int dz) {
        int ax = Math.abs(dx), az = Math.abs(dz), mouth = floorY(c.from()), out = c.alongX() ? dx : dz, side = c.alongX() ? az : ax;
        for (int y = floorY(STOREYS - 2); y <= mouth + STOREY - 1; y++) {
            int h = Math.floorMod(y - floorY(STOREYS - 2), STOREY);
            boolean hall = y >= mouth;
            if (ax == 2 && az == 2) {
                // Round, but for the front of it.
                if (hall && out == 2 && h > 0) b.put(x + dx, y, z + dz, h == 5 ? BAND : brass(Direction.Axis.Y));
                continue;
            }
            if (ax < 2 && az < 2) b.put(x + dx, y, z + dz, hall && h >= 4 ? PIPE : AIR);
            else if (hall && out == 2 && h > 0 && h < 4) b.put(x + dx, y, z + dz, AIR);
            else b.put(x + dx, y, z + dz, h == 0 || h == 5 ? BAND : !hall && Math.min(ax, az) == 0 && (h == 2 || h == 3) ? GRATE : PIPE);
        }
        if (out == 2 && side == 0) {
            // Which storey it takes them from, and a few that never got that far.
            BlockState mark = AbyssBlocks.SHELFMARK.get().defaultBlockState().setValue(ShelfmarkBlock.FACING, c.alongX() ? Direction.EAST : Direction.SOUTH);
            b.put(x + dx + (c.alongX() ? 1 : 0), mouth + 4, z + dz + (c.alongX() ? 0 : 1), mark);
        }
    }

    private static void sorting(AbyssGenerator.Builder b, HodMap.Chute c, long x, long z, int dx, int dz) {
        int floor = floorY(STOREYS - 1), ax = Math.abs(dx), az = Math.abs(dz);
        long wx = x + dx, wz = z + dz, h = AbyssMap.mix(c.cx(), c.cz(), dx * 16L + dz, 0x536F7274L);
        double d = Math.sqrt(dx * dx + dz * dz);
        boolean open = dx >= 3 && dx <= 5 && dz >= 3 && dz <= 5;
        b.put(wx, floor, wz, open ? AIR : ax == 7 || az == 7 ? PLANKS : FLAG);
        for (int up = 1; up < STOREY; up++) b.put(wx, floor + up, wz, AIR);
        if (open) return;
        // What has come down it, in a heap.
        int heap = d < 1.3 ? 2 : d < 2.6 ? 1 : 0;
        for (int up = 1; up <= heap; up++) b.put(wx, floor + up, wz, pick(h, up, 3) == 0 ? SHELF : WORN);
        if (heap > 0 && pick(h, 5, 2) == 0 || heap == 0 && d < 5 && pick(h, 5, 4) == 0) b.put(wx, floor + heap + 1, wz, PAPER);
        // Pigeonholes along two sides to sort them into, and a lamp over each.
        boolean cases = dz == -7 && ax <= 5 && ax > 0 || dx == -7 && az <= 5 && az > 0;
        if (cases) for (int up = 1; up <= 3; up++) b.put(wx, floor + up, wz, up == 1 ? DRAWERS : PIGEONHOLES);
        if (dx == 0 && dz == -5 || dx == -5 && dz == 0) b.put(wx, floor + 5, wz, LAMP);
        if (dx >= 2 && dx <= 6 && dz == 6 || dz >= 2 && dz <= 6 && dx == 6) {
            b.put(wx, floor + 1, wz, RAIL);
            b.join(wx, floor + 1, wz);
        }
    }

    /** What stands in the big rooms, each once however many of its cells this chunk is over. */
    private static void pieces(AbyssGenerator.Builder b, HodMap map) {
        java.util.Set<Long> done = new java.util.HashSet<>();
        for (int cx = HodMap.cell(b.vx); cx <= HodMap.cell(b.vx + 15); cx++) for (int cz = HodMap.cell(b.vz); cz <= HodMap.cell(b.vz + 15); cz++) for (int s = 0; s < STOREYS; s++) {
            Floor f = map.at(cx, s, cz);
            Room r = f.room(index(cx, cz));
            if (r == null || s != r.bottom() || !done.add(r.hash())) continue;
            Cell c = new Cell(map, cx, s, cz);
            if (c.piece == null) continue;
            double[] m = middle(cx, cz, r);
            HodHalls.build(b, c.piece, m[0], floorY(s), m[1], r.hash());
        }
    }

    /** The middle of a room of several cells. */
    static double[] middle(long cx, long cz, Room r) {
        return new double[] {start(Math.floorDiv(cx, (long) N) * N + r.x0()) + (r.x1() - r.x0() + 1) * CELL / 2 + 0.5, start(Math.floorDiv(cz, (long) N) * N + r.z0()) + (r.z1() - r.z0() + 1) * CELL / 2 + 0.5};
    }

    /** What stands in a big room, or null. */
    static String piece(HodMap map, long cx, int s, long cz) {
        return new Cell(map, cx, s, cz).piece;
    }

    /** Where a small find by a wall stands in its room, and whether that's the low-x wall: {x, z, 1 or 0}, or null if it's in the middle. */
    static int @org.jspecify.annotations.Nullable [] byWall(HodMap map, long cx, int s, long cz) {
        Cell c = new Cell(map, cx, s, cz);
        return c.out < 0 ? null : c.byX ? new int[] {c.out, c.along, 1} : new int[] {c.along, c.out, 0};
    }

    /** What furnishes a room, by its place in {@link Finds}, or -1. */
    static int find(HodMap map, long cx, int s, long cz) {
        return new Cell(map, cx, s, cz).find;
    }

    private static final int CHESTS = 17;

    private static void chest(AbyssGenerator.Builder b, Cell c) {
        long x = start(c.cx), z = start(c.cz);
        int y = floorY(c.s) + 1;
        if (c.lodge) {
            b.chest(x + 5, y, z + 11, Direction.EAST, "hod_lodge");
            b.table(x + 9, y + 1, z + 4, 60);
        } else if (c.kind == PLAIN && !c.up && !c.down && !c.shaft && pick(c.h, 90, CHESTS) == 0) {
            // Against the high-x wall, which is the next cell's, clear of its door.
            int along = map(c) >= 8 ? 5 : 11;
            b.chest(x + 15, y, z + along, Direction.WEST, switch (c.section) { case SEALED -> "hod_sealed"; case BURNT -> "hod_burnt"; default -> "hod_room"; });
        } else if (c.kind == HALL && c.s == c.room.bottom() && Math.floorMod(c.cx, (long) N) == c.room.x0() && Math.floorMod(c.cz, (long) N) == c.room.z0()) {
            b.chest(x + 2, y, z + 2, Direction.SOUTH, "hod_hall");
        }
    }

    private static int map(Cell c) {
        return c.map.doorAt(c.cx + 1, c.s, c.cz, 0);
    }
}
