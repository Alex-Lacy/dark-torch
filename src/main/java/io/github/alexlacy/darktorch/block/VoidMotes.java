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

    /** Motes converging on (cx, cy, cz), a point inside the block at pos. */
    public static void drift(BlockState state, Level level, BlockPos pos, RandomSource random, double cx, double cy, double cz) {
        int strength = Absorption.of(state);
        if (strength <= 0) return;
        // About one mote a tick for a level-15 source, rarer for weak ones.
        float chance = 0.25f + strength / 20f;
        int count = random.nextFloat() < chance ? 1 : 0;
        if (strength >= 12 && random.nextFloat() < 0.35f) count++;
        for (int i = 0; i < count; i++) {
            double r = 0.9 + random.nextDouble() * (0.6 + strength / 10.0);
            double theta = random.nextDouble() * Math.PI * 2;
            double phi = Math.acos(2 * random.nextDouble() - 1);
            double ox = r * Math.sin(phi) * Math.cos(theta);
            double oy = r * Math.cos(phi) * 0.7;
            double oz = r * Math.sin(phi) * Math.sin(theta);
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
