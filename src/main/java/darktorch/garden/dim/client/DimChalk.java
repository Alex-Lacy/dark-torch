package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.block.DarkSource;
import darktorch.client.Shaders;
import darktorch.garden.dim.FloorThingBlock;
import darktorch.garden.dim.Nook;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Chalk lines round the lamps, cauldrons and pots that stand in a dark cell, which would be black on black without them (the Dark Room
 * spec, section 8.2), a small flame on each light, and a coloured line for what a cauldron holds. First draft art; needs Astra review.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimChalk {
    private DimChalk() {}

    /** The chalk an outline Dim is drawn in, and what a full cauldron holds. */
    private static final int CHALK = 0xFFE2B2, WATER = 0x40E8D8, LAVA = 0xFF7A20, SNOW = 0xF4F8FF;
    /** How often a row is looked along again, and how long it is kept after its last Dim was drawn. */
    private static final int LOOK_EVERY = 10, KEPT = 100;
    private static final double THIN = 0.0065;
    /** A small flame, as pairs of points from the middle of its foot. */
    private static final double[] FLAME = {0, 0, 0.07, 0.05, 0.075, 0.12, 0.03, 0.19, 0.035, 0.26, -0.05, 0.18, -0.08, 0.1, -0.06, 0.03, 0, 0};

    /** One line, in the world. */
    private record Line(Vec3 a, Vec3 b, int rgb, float alpha, double half) {}

    private static final class Row {
        Direction front;
        List<BlockPos> cells = List.of();
        List<Line> lines = List.of();
        long looked = Long.MIN_VALUE / 2, seen;
    }

    /** Rows by their first cell, and which row each cell is in. */
    private static final Map<BlockPos, Row> ROWS = new HashMap<>();
    private static Level in;

    /** Called for each Dim that is drawn. */
    static void see(Level level, BlockPos cell, Direction front) {
        if (in != level) {
            ROWS.clear();
            in = level;
        }
        long now = level.getGameTime();
        Row row = ROWS.get(cell);
        if (row == null || row.front != front) {
            row = new Row();
            row.front = front;
            ROWS.put(cell.immutable(), row);
        }
        row.seen = now;
        if (now - row.looked < LOOK_EVERY && now >= row.looked) return;
        look(level, row, cell, now);
        for (BlockPos c : row.cells) ROWS.put(c, row);
    }

    private static boolean cell(Level level, BlockPos p, BlockState s) {
        return s.isAir() || Nook.isCellThing(s) || DimDrunk.has(p);
    }

    private static void look(Level level, Row row, BlockPos from, long now) {
        row.looked = now;
        Direction right = row.front.getCounterClockWise();
        List<BlockPos> cells = new ArrayList<>();
        List<Line> lines = new ArrayList<>();
        for (int way = -1; way <= 1; way += 2) {
            for (int i = way < 0 ? 0 : 1; i < Nook.LONGEST; i++) {
                BlockPos p = from.relative(right, way * i);
                BlockState s = level.getBlockState(p);
                if (!cell(level, p, s)) break;
                cells.add(p);
                if (!s.isAir()) draw(level, row.front, p, s, lines);
            }
        }
        row.cells = cells;
        row.lines = lines;
    }

    /** The edges of a thing's shape, drawn in a little and brought toward the glass, so that they lie just off its faces. A light has a small chalk flame too. */
    private static void draw(BlockGetter level, Direction front, BlockPos p, BlockState s, List<Line> to) {
        Vec3 out = Vec3.atLowerCornerOf(front.getUnitVec3i()), right = Vec3.atLowerCornerOf(front.getCounterClockWise().getUnitVec3i()), mid = Vec3.atBottomCenterOf(p).add(out.scale(0.525));
        int rgb = s.is(Blocks.WATER_CAULDRON) ? WATER : s.is(Blocks.LAVA_CAULDRON) ? LAVA : s.is(Blocks.POWDER_SNOW_CAULDRON) ? SNOW : 0;
        if (rgb != 0) {
            // On the front of the cauldron, since nobody sees into it from outside: the level, and a breath of its colour above that.
            double high = (6 + 3 * s.getValueOrElse(LayeredCauldronBlock.LEVEL, 3)) / 16.0 - 0.06;
            to.add(new Line(mid.add(right.scale(-0.42)).add(0, high, 0), mid.add(right.scale(0.42)).add(0, high, 0), rgb, 0.55f, 0.013));
            to.add(new Line(mid.add(right.scale(-0.42)).add(0, high + 0.065, 0), mid.add(right.scale(0.42)).add(0, high + 0.065, 0), rgb, 0.1f, 0.05));
            return;
        }
        if (drawn(front, p, s, mid, right, to)) return;
        // The Abyss's things have a light of their own to be seen by.
        if (s.getBlock() instanceof FloorThingBlock || DimDrunk.dark(s) != null) return;
        var shape = s.getShape(level, p);
        shape.forAllEdges((x, y, z, u, v, w) -> to.add(new Line(put(p, out, x, y, z), put(p, out, u, v, w), CHALK, 0.3f, THIN)));
        if (!(s.getBlock() instanceof DarkSource) || !s.getValueOrElse(BlockStateProperties.LIT, true) || shape.isEmpty()) return;
        // Over it if there's room, or on the front of it.
        double top = shape.max(Direction.Axis.Y), foot = top < 0.7 ? top + 0.04 : 0.36;
        for (int i = 0; i + 3 < FLAME.length; i += 2)
            to.add(new Line(mid.add(right.scale(FLAME[i])).add(0, foot + FLAME[i + 1], 0), mid.add(right.scale(FLAME[i + 2])).add(0, foot + FLAME[i + 3], 0), CHALK, 0.62f, 0.009));
    }

    /** A note for the front of a note block, an open book on its stand, and a candle with a wick: pairs of points, a turn of the pen to each row. In pixels from the middle of the floor. */
    private static final double[][] NOTE = {{-7.6, 0.6, 7.6, 0.6, 7.6, 15.4, -7.6, 15.4, -7.6, 0.6}, {-1.6, 4.6, -1.6, 11.6, 3, 10.2, 3, 8.6}, {-1.6, 4.6, -2.6, 5.6, -4.4, 5, -4.6, 3.8, -3, 3.4, -1.6, 4.6}},
            LECTERN = {{-6, 0.5, 6, 0.5, 6, 2, -6, 2, -6, 0.5}, {-2, 2, -2, 10}, {2, 2, 2, 10}, {-7, 10, 7, 10, 7, 11.4, -7, 11.4, -7, 10}},
            BOOK = {{0, 11.8, -6, 12.6, -6, 15.2, 0, 14.4, 6, 15.2, 6, 12.6, 0, 11.8, 0, 14.4}, {-4.6, 14, -1.4, 13.5}, {1.4, 13.5, 4.6, 14}},
            CANDLE = {{-1.2, 0.3, 1.2, 0.3, 1.2, 6, -1.2, 6, -1.2, 0.3}, {0, 6, 0.3, 7.6}, {-1.2, 4.6, -0.4, 4.2, -0.4, 6}};

    /** The things of section 17, whose own edges say nothing from the front: true if this is one. */
    private static boolean drawn(Direction front, BlockPos p, BlockState s, Vec3 mid, Vec3 right, List<Line> to) {
        boolean note = s.is(Blocks.NOTE_BLOCK), lectern = s.is(Blocks.LECTERN), candle = s.is(Blocks.CANDLE) && !s.getValueOrElse(BlockStateProperties.LIT, false);
        if (!note && !lectern && !candle) return false;
        for (double[] line : note ? NOTE : lectern ? LECTERN : CANDLE) pen(line, mid, right, CHALK, candle ? 0.75f : 0.5f, to);
        if (lectern) for (double[] line : BOOK) pen(line, mid, right, 0xF4ECFF, 0.62f, to);
        return true;
    }

    private static void pen(double[] line, Vec3 mid, Vec3 right, int rgb, float alpha, List<Line> to) {
        for (int i = 0; i + 3 < line.length; i += 2)
            to.add(new Line(mid.add(right.scale(line[i] / 16)).add(0, line[i + 1] / 16, 0), mid.add(right.scale(line[i + 2] / 16)).add(0, line[i + 3] / 16, 0), rgb, alpha, 0.011));
    }

    private static Vec3 put(BlockPos p, Vec3 out, double x, double y, double z) {
        return new Vec3(p.getX() + 0.5 + (x - 0.5) * 0.97, p.getY() + 0.5 + (y - 0.5) * 0.97, p.getZ() + 0.5 + (z - 0.5) * 0.97).add(out.scale(0.03));
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Level level = Minecraft.getInstance().level;
        if (level == null || level != in) {
            ROWS.clear();
            in = level;
            return;
        }
        long now = level.getGameTime();
        if (now % LOOK_EVERY == 0) ROWS.values().removeIf(r -> now - r.seen > KEPT);
    }

    @SubscribeEvent
    static void submit(SubmitCustomGeometryEvent event) {
        if (ROWS.isEmpty()) return;
        List<Line> lines = new ArrayList<>();
        for (Row r : new java.util.HashSet<>(ROWS.values())) lines.addAll(r.lines);
        if (lines.isEmpty()) return;
        Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
        Shaders.light(event.getSubmitNodeCollector().order(DimFx.LAST - 1), event.getPoseStack(), (pose, vc) -> {
            for (Line l : lines) ribbon(pose, vc, l, eye);
        });
    }

    /** A flat ribbon that faces whoever is looking, in both windings, since only one side of a shape made of light is drawn. */
    private static void ribbon(PoseStack.Pose pose, VertexConsumer vc, Line l, Vec3 eye) {
        Vec3 a = l.a.subtract(eye), b = l.b.subtract(eye), side = b.subtract(a).cross(a.add(b)).normalize().scale(l.half);
        Vec3[] q = {a.subtract(side), b.subtract(side), b.add(side), a.add(side)};
        int alpha = (int) (l.alpha * 255);
        for (int v = 0; v < 8; v++) {
            Vec3 c = q[v < 4 ? v : 7 - v];
            vc.addVertex(pose, (float) c.x, (float) c.y, (float) c.z).setColor(l.rgb >> 16 & 255, l.rgb >> 8 & 255, l.rgb & 255, alpha);
        }
    }
}
