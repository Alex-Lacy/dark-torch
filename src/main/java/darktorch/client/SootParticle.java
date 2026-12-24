package darktorch.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** A ragged flake of soot, matt black, drifting and turning over. One going up at exactly {@link #BILLOW} is a billow of the Soot Jar's Cloud instead: a block or two wide and slow. */
public class SootParticle extends SingleQuadParticle {
    public static final double BILLOW = 0.0125;
    private final float size, turn;

    SootParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        boolean billow = dy == BILLOW;
        xd = dx + (random.nextDouble() - 0.5) * 0.02;
        yd = dy;
        zd = dz + (random.nextDouble() - 0.5) * 0.02;
        hasPhysics = false;
        gravity = 0;
        lifetime = billow ? 45 + random.nextInt(25) : 14 + random.nextInt(12);
        size = billow ? 1.1f + random.nextFloat() * 0.8f : 0.07f + random.nextFloat() * 0.07f;
        turn = (random.nextFloat() - 0.5f) * (billow ? 0.02f : 0.12f);
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        quadSize = 0;
    }

    @Override
    public Layer getLayer() {
        return Layer.OPAQUE;
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += turn;
        float p = (float) age / lifetime;
        // It swells and shrinks away; fading would turn it grey.
        quadSize = size * Mth.sin(Math.min(1, p * 4) * Mth.HALF_PI) * Mth.clamp((1 - p) * 2.5f, 0, 1);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new SootParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
