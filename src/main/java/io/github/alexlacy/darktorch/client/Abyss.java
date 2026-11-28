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
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        // Solid blocks hold no darkness themselves (it stops at them), so look at the air around them too.
        int depth = field.abyssAt(x, y, z);
        depth = Math.max(depth, field.abyssAt(x + 1, y, z));
        depth = Math.max(depth, field.abyssAt(x - 1, y, z));
        depth = Math.max(depth, field.abyssAt(x, y + 1, z));
        depth = Math.max(depth, field.abyssAt(x, y - 1, z));
        depth = Math.max(depth, field.abyssAt(x, y, z + 1));
        depth = Math.max(depth, field.abyssAt(x, y, z - 1));
        return 1f - blackness(depth);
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
