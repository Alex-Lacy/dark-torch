package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The micro sun: a Darkness Singularity fused with a nether star, turned inside out. Its zone is flooded
 * with full block light out to the same 24 blocks (fading over 15 more), through walls, outshining any
 * darkness there; anything within a couple of blocks catches fire (see SingularityEvents). It throws rays
 * of light, and is never hidden by abyssal blackness or fog.
 */
public class MicroSunBlock extends SingularityBlock {
    private static final int RAYS = 8;

    public MicroSunBlock(Block twin, int core, Properties properties) {
        super(twin, core, false, true, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        // Flares licking off the surface, and sparks thrown outward.
        for (int i = 0; i < 3; i++) {
            double dx = random.nextGaussian(), dy = random.nextGaussian(), dz = random.nextGaussian();
            double len = Math.max(0.01, Math.sqrt(dx * dx + dy * dy + dz * dz));
            dx /= len;
            dy /= len;
            dz /= len;
            level.addParticle(ParticleTypes.FLAME, x + dx * 0.35, y + dy * 0.35, z + dz * 0.35, dx * 0.02, dy * 0.02, dz * 0.02);
            if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.END_ROD, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, dx * 0.08, dy * 0.08, dz * 0.08);
        }
        if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.LAVA, x, y + 0.3, z, 0, 0, 0);
        // Rays: a handful of slowly turning spokes, each shooting a line of light straight out from the core.
        double turn = level.getGameTime() * 0.01;
        for (int k = 0; k < RAYS; k++) {
            if (random.nextInt(2) != 0) continue;
            double yaw = turn + k * (Math.PI * 2 / RAYS) * 1.618, pitch = Math.sin(k * 2.39 + turn * 0.7) * 1.1;
            double dx = Math.cos(pitch) * Math.cos(yaw), dy = Math.sin(pitch), dz = Math.cos(pitch) * Math.sin(yaw);
            double speed = 0.35 + random.nextDouble() * 0.15, start = 0.4 + random.nextDouble() * 0.4;
            level.addParticle(ParticleTypes.END_ROD, x + dx * start, y + dy * start, z + dz * start, dx * speed, dy * speed, dz * speed);
            if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.SMALL_FLAME, x + dx * start, y + dy * start, z + dz * start, dx * speed * 0.6, dy * speed * 0.6, dz * speed * 0.6);
        }
    }
}
