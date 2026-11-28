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
 * source in the middle stays fully lit so its violet rim burns in the black.
 */
public final class Abyss {
    private Abyss() {}

    /** Full brightness, block and sky, in packed light coordinates. */
    private static final int FULL_BRIGHT = 0xF000F0;

    /** How black a core depth paints a face: fully black three blocks in, fading out by the edge. */
    public static float blackness(int depth) {
        return Math.max(0f, Math.min(1f, (depth - 1) / 4f));
    }

    /** Called for every block quad as a chunk section is meshed. */
    public static void shade(QuadInstance quad, BlockState state, BlockPos pos) {
        DarknessField field = DarknessField.client();
        if (field == null || field.isEmpty()) return;
        if (Absorption.isAbyssal(state)) {
            for (int i = 0; i < 4; i++) quad.setLightCoords(i, FULL_BRIGHT);
            return;
        }
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        // Solid blocks hold no darkness themselves (it stops at them), so look at the air around them too.
        int depth = field.abyssAt(x, y, z);
        depth = Math.max(depth, field.abyssAt(x + 1, y, z));
        depth = Math.max(depth, field.abyssAt(x - 1, y, z));
        depth = Math.max(depth, field.abyssAt(x, y + 1, z));
        depth = Math.max(depth, field.abyssAt(x, y - 1, z));
        depth = Math.max(depth, field.abyssAt(x, y, z + 1));
        depth = Math.max(depth, field.abyssAt(x, y, z - 1));
        float k = blackness(depth);
        if (k <= 0f) return;
        float keep = 1f - k;
        for (int i = 0; i < 4; i++) {
            int c = quad.getColor(i);
            int r = Math.round(((c >> 16) & 255) * keep), g = Math.round(((c >> 8) & 255) * keep), b = Math.round((c & 255) * keep);
            quad.setColor(i, (c & 0xFF000000) | (r << 16) | (g << 8) | b);
        }
    }
}
