package darktorch.client;

import com.mojang.blaze3d.vertex.QuadInstance;
import darktorch.block.Absorption;
import darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The abyssal core, on screen. Darkness alone only takes light away, and Minecraft still shows a block
 * with no light at all as dim grey. Inside an abyssal core the block faces themselves are painted black
 * as the chunk is built, so the core is a true hole whatever light (or shader) falls on it; the abyssal
 * source in the middle renders emissive so its violet rim burns in the black. Works in vanilla meshing
 * (ModelBlockRendererMixin) and in Sodium's, which Iris shaders run on (mixin.client.sodium).
 */
public final class Abyss {
    private Abyss() {}

    /** Whether the local player wears a full abyssal set, which sees through every core but a corrupted singularity's. */
    private static volatile int immune;

    /** The core depth as the local player sees it. */
    public static int seen(int depth) {
        // The Abyssal Halo and a full abyssal set see through every core, but never a corrupted singularity's.
        return immune >= 1 && depth < darktorch.core.Zone.PIERCING ? 0 : depth;
    }

    /** True if the local player sees through abyssal darkness (full abyssal set or the halo). */
    public static boolean seesThrough() {
        return immune >= 1;
    }

    /** Called each client tick; re-meshes the world when the full abyssal set goes on or comes off. */
    public static void setImmune(int now) {
        if (now == immune) return;
        immune = now;
        var level = net.minecraft.client.Minecraft.getInstance().level;
        DarknessField field = DarknessField.client();
        if (level == null || field == null) return;
        // Re-mesh every section an abyssal core or a singularity reaches.
        field.forEachAbyssal(c -> redraw(level, c.x, c.y, c.z, c.strength));
        field.forEachZone(z -> redraw(level, z.x, z.y, z.z, z.core + darktorch.core.Zone.CORE_FADE));
    }

    private static void redraw(net.minecraft.client.multiplayer.ClientLevel level, int x, int y, int z, int r) {
        for (int sx = (x - r) >> 4; sx <= (x + r) >> 4; sx++)
            for (int sy = (y - r) >> 4; sy <= (y + r) >> 4; sy++)
                for (int sz = (z - r) >> 4; sz <= (z + r) >> 4; sz++) level.setSectionDirtyWithNeighbors(sx, sy, sz);
    }

    /** How black a core depth paints a face: fully black three blocks in, fading out by the edge. */
    public static float blackness(int depth) {
        return Math.max(0f, Math.min(1f, (depth - 1) / 4f));
    }

    /** Tints for a wearer who sees through abyssal darkness: faces in range, and in a core (depth 4 or more). */
    private static final float[] SEEN_RANGE = {0.82f, 0.76f, 0.92f}, SEEN_CORE = {0.50f, 0.42f, 0.66f};
    private static final float[] KEEP_ALL = {1f, 1f, 1f};

    /**
     * How much of each colour channel a block face keeps (1 outside every core, 0 deep inside), read from the
     * cell the face looks into: a one-block wall or roof over a core keeps its outside face. A face with no
     * direction reads the block's own cell. Abyssal sources themselves keep theirs; they render emissive, so
     * the rim glows. Someone who sees through the darkness gets a violet tint instead, so they still see where
     * it is.
     */
    public static float[] keep(BlockState state, BlockPos pos, net.minecraft.core.Direction face) {
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty() || Absorption.isAbyssal(state)) return KEEP_ALL;
        // A micro sun always shows, burning in the black, though it lights nothing inside a core.
        if (state.getBlock() instanceof darktorch.block.MicroSunBlock) return KEEP_ALL;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (face != null) {
            x += face.getStepX();
            y += face.getStepY();
            z += face.getStepZ();
        }
        int depth = field.abyssAt(x, y, z);
        int seen = seen(depth);
        if (seen > 0) {
            float k = 1f - blackness(seen);
            return k >= 1f ? KEEP_ALL : new float[] {k, k, k};
        }
        if (immune >= 1) {
            if (depth >= 4) return SEEN_CORE;
            if (field.inAbyssalRange(x, y, z)) return SEEN_RANGE;
        }
        return KEEP_ALL;
    }

    /** The least of a face's colour the sun paint leaves, however dark: about what Minecraft shows with no light at all. */
    private static final float SUN_FLOOR = 0.08f;

    /**
     * How much of its colour a corner of a block face keeps while a shader pack is on (1 away from darkness). Darkness
     * takes light levels away, but packs add sunlight from their own shadow map, which knows nothing of light levels, so
     * dark places in the sun would hardly darken. There the face itself is painted down too, to about how dark its light
     * level looks without a pack. Out of the sky's reach the light levels do it all, and this leaves the face alone.
     *
     * @param x the corner within the block (0 to 1), as are y and z
     */
    public static float sunKeep(BlockState state, BlockPos pos, net.minecraft.core.Direction face, float x, float y, float z) {
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty() || !Shaders.on()) return 1f;
        // Lanterns glow, and so do dark blocks' own flames and rims.
        if (state.getLightEmission() > 0 || Absorption.of(state) > 0 || state.getBlock() instanceof darktorch.block.MicroSunBlock) return 1f;
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return 1f;
        if (face == null) return sunKeep(level, field, pos);
        // Eased across the face like smooth lighting: the mean of the four cells that meet at this corner in front of it.
        BlockPos front = pos.relative(face);
        var axis = face.getAxis();
        int dx = axis == net.minecraft.core.Direction.Axis.X ? 0 : x < 0.5f ? -1 : 1;
        int dy = axis == net.minecraft.core.Direction.Axis.Y ? 0 : y < 0.5f ? -1 : 1;
        int dz = axis == net.minecraft.core.Direction.Axis.Z ? 0 : z < 0.5f ? -1 : 1;
        BlockPos a = axis == net.minecraft.core.Direction.Axis.X ? front.offset(0, dy, 0) : front.offset(dx, 0, 0);
        BlockPos b = axis == net.minecraft.core.Direction.Axis.Z ? front.offset(0, dy, 0) : front.offset(0, 0, dz);
        float own = sunKeep(level, field, front), sum = own;
        for (BlockPos p : new BlockPos[] {a, b, front.offset(dx, dy, dz)})
            sum += level.getBlockState(p).canOcclude() ? own : sunKeep(level, field, p);
        return sum / 4;
    }

    private static float sunKeep(net.minecraft.client.multiplayer.ClientLevel level, DarknessField field, BlockPos pos) {
        if (field.at(pos) == 0) return 1f;
        if (immune >= 1 && field.inAbyssalRange(pos)) return 1f;
        int open = openSky(level, pos);
        int left = Math.max(level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos), level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos));
        // The square root, because the pack still dims its own share of the light by the level.
        return left >= open ? 1f : Math.max(SUN_FLOOR, (float) Math.sqrt(shown(left) / shown(open)));
    }

    /** The sky light at a position before darkness takes its share. */
    private static int openSky(net.minecraft.client.multiplayer.ClientLevel level, BlockPos pos) {
        var sky = level.getLightEngine().getLayerListener(net.minecraft.world.level.LightLayer.SKY);
        int y = pos.getY();
        // A section with no light stored takes it from the bottom of the next one up that has some; above them all is open sky.
        for (int sy = y >> 4; sy <= level.getMaxSectionY() + 1; sy++, y = sy << 4) {
            var stored = sky.getDataLayerData(net.minecraft.core.SectionPos.of(pos.getX() >> 4, sy, pos.getZ() >> 4));
            if (stored != null) return stored.get(pos.getX() & 15, y & 15, pos.getZ() & 15);
        }
        return level.dimensionType().hasSkyLight() ? 15 : 0;
    }

    /** How bright Minecraft shows a light level (0 to 1). */
    private static float shown(int light) {
        float f = light / 15f;
        return f / (4 - 3 * f);
    }

    /** Scales the colour channels of a packed colour with alpha in the top byte, leaving alpha alone. */
    public static int scale(int colour, float keep) {
        return keep >= 1f ? colour : scale(colour, new float[] {keep, keep, keep});
    }

    public static int scale(int colour, float[] keep) {
        if (keep == KEEP_ALL) return colour;
        int a = Math.round(((colour >> 16) & 255) * keep[0]), b = Math.round(((colour >> 8) & 255) * keep[1]), c = Math.round((colour & 255) * keep[2]);
        return (colour & 0xFF000000) | (a << 16) | (b << 8) | c;
    }

    /** Vanilla chunk meshing: called for every block quad. */
    public static void shade(QuadInstance quad, BlockState state, BlockPos pos, net.minecraft.core.Direction face) {
        float[] keep = keep(state, pos, face);
        if (keep == KEEP_ALL) return;
        for (int i = 0; i < 4; i++) quad.setColor(i, scale(quad.getColor(i), keep));
    }
}
