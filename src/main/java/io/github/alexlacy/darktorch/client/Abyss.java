package io.github.alexlacy.darktorch.client;

import com.mojang.blaze3d.vertex.QuadInstance;
import io.github.alexlacy.darktorch.block.Absorption;
import io.github.alexlacy.darktorch.darkness.DarknessField;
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
        if (immune >= 2) return 0;   // the Abyssal Halo sees through everything, a corrupted singularity included
        return immune == 1 && depth < io.github.alexlacy.darktorch.core.Zone.PIERCING ? 0 : depth;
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
        field.forEachZone(z -> redraw(level, z.x, z.y, z.z, z.core + io.github.alexlacy.darktorch.core.Zone.CORE_FADE));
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

    /**
     * How much of its colour a block's faces keep (1 outside every core, 0 deep inside). Abyssal sources
     * themselves keep theirs; they render emissive, so the rim glows.
     */
    public static float keep(BlockState state, BlockPos pos) {
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty() || Absorption.isAbyssal(state)) return 1f;
        // A micro sun always shows, burning in the black, though it lights nothing inside a core.
        if (state.getBlock() instanceof io.github.alexlacy.darktorch.block.MicroSunBlock) return 1f;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        // Solid blocks hold no darkness themselves (it stops at them), so look at the air around them too.
        int depth = field.abyssAt(x, y, z);
        depth = Math.max(depth, field.abyssAt(x + 1, y, z));
        depth = Math.max(depth, field.abyssAt(x - 1, y, z));
        depth = Math.max(depth, field.abyssAt(x, y + 1, z));
        depth = Math.max(depth, field.abyssAt(x, y - 1, z));
        depth = Math.max(depth, field.abyssAt(x, y, z + 1));
        depth = Math.max(depth, field.abyssAt(x, y, z - 1));
        return 1f - blackness(seen(depth));
    }

    /** Scales the colour channels of a packed colour with alpha in the top byte, leaving alpha alone. */
    public static int scale(int colour, float keep) {
        if (keep >= 1f) return colour;
        int a = Math.round(((colour >> 16) & 255) * keep), b = Math.round(((colour >> 8) & 255) * keep), c = Math.round((colour & 255) * keep);
        return (colour & 0xFF000000) | (a << 16) | (b << 8) | c;
    }

    /** Vanilla chunk meshing: called for every block quad. */
    public static void shade(QuadInstance quad, BlockState state, BlockPos pos) {
        float keep = keep(state, pos);
        if (keep >= 1f) return;
        for (int i = 0; i < 4; i++) quad.setColor(i, scale(quad.getColor(i), keep));
    }
}
