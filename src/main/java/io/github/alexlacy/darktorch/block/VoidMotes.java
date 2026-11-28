package io.github.alexlacy.darktorch.block;

import io.github.alexlacy.darktorch.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The client-side flourish: faint motes of shadow drifting in from around a dark block and vanishing
 * into it, more of them the more light it drinks. A void mote's velocity is the offset to its target.
 */
public final class VoidMotes {
    private VoidMotes() {}

    /** Motes spiralling in on (cx, cy, cz), a point inside the block at pos. */
    public static void drift(BlockState state, Level level, BlockPos pos, RandomSource random, double cx, double cy, double cz) {
        vortex(level, random, Absorption.of(state), cx, cy, cz);
    }

    /** A vortex of motes round any point, as strong as the darkness there (also used for held dark items). */
    public static void vortex(Level level, RandomSource random, int strength, double cx, double cy, double cz) {
        if (strength <= 0) return;
        // A level-15 source keeps about thirty motes in the air at once; weaker ones fewer.
        float rate = 0.3f + strength / 15f * 0.6f;
        int count = random.nextFloat() < rate ? 1 : 0;
        if (strength >= 10 && random.nextFloat() < 0.3f) count++;
        for (int i = 0; i < count; i++) {
            double r = 1.0 + random.nextDouble() * (0.6 + strength / 8.0);
            double theta = random.nextDouble() * Math.PI * 2;
            double ox = r * Math.cos(theta), oz = r * Math.sin(theta);
            // A flattened swirl, mostly round the block's middle.
            double oy = (random.nextDouble() - 0.5) * (0.4 + r * 0.5);
            level.addParticle(ModParticles.VOID_MOTE.get(), cx + ox, cy + oy, cz + oz, -ox, -oy, -oz);
        }
    }

    /** The same, centred on the middle of the block. */
    public static void drift(BlockState state, Level level, BlockPos pos, RandomSource random) {
        drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /** A sinking wisp of black flame (the inverse of a rising flame), at a torch tip or candle wick. */
    public static void flame(Level level, RandomSource random, double x, double y, double z) {
        level.addParticle(ModParticles.DARK_FLAME.get(), x, y, z, 0, -0.004 - random.nextDouble() * 0.006, 0);
    }
}
