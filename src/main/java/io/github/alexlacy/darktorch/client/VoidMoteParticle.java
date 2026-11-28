package io.github.alexlacy.darktorch.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A mote of shadow being swallowed: it circles the dark block, faster and tighter as it falls in (like
 * water round a drain), and shrinks to nothing as it arrives. Faint black and purple, drawn translucent,
 * so a dark block wears a slow vortex rather than a spray of sparks (also under shader packs, which treat
 * full-bright particles as emissive).
 */
public class VoidMoteParticle extends SingleQuadParticle {
    private final double tx, ty, tz, r0, a0, h0;
    private final float spin;
    private final float startSize;
    private final float peakAlpha;
    private final SpriteSet sprites;

    VoidMoteParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.sprites = sprites;
        this.tx = x + dx;
        this.ty = y + dy;
        this.tz = z + dz;
        // Polar position round the target's vertical axis.
        this.r0 = Math.sqrt(dx * dx + dz * dz);
        this.a0 = Math.atan2(-dz, -dx);
        this.h0 = -dy;
        this.xd = this.yd = this.zd = 0;
        this.hasPhysics = false;
        this.gravity = 0;
        this.lifetime = 40 + random.nextInt(30);
        // Every mote round one block turns the same way, so they read as one vortex.
        this.spin = (float) (1.1 + random.nextFloat() * 0.5);
        this.startSize = 0.05f + random.nextFloat() * 0.06f;
        this.quadSize = startSize;
        float roll = random.nextFloat();
        if (roll < 0.5f) {          // near-black
            setColor(0.05f, 0.02f, 0.08f);
            peakAlpha = 0.7f;
        } else if (roll < 0.85f) {  // deep purple
            setColor(0.24f, 0.08f, 0.40f);
            peakAlpha = 0.55f;
        } else {                    // a faint violet spark
            setColor(0.55f, 0.30f, 0.95f);
            peakAlpha = 0.45f;
        }
        this.alpha = 0.0f;
        this.setSpriteFromAge(sprites);
    }

    private void setColor(float r, float g, float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    /** Faintly self-lit, or the motes would vanish into the very shadow they make. */
    @Override
    public int getLightCoords(float partialTick) {
        return net.minecraft.util.LightCoordsUtil.addSmoothBlockEmission(super.getLightCoords(partialTick), 0.35f);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        float p = (float) this.age / this.lifetime;
        // Falls in slowly, then rushes the last stretch.
        float e = p * p * (3 - 2 * p);
        double k = 1 - e * e;
        // Turns faster as it tightens: about a turn and a half all told, most of it near the end.
        double ang = a0 + spin * 2 * Math.PI * (0.35 * p + 0.75 * p * p * p);
        double r = r0 * k;
        this.setPos(tx + Math.cos(ang) * r, ty + h0 * k, tz + Math.sin(ang) * r);
        this.quadSize = startSize * (1 - p * 0.8f);
        // Fades in, holds, and is swallowed.
        this.alpha = peakAlpha * Mth.clamp(p * 5, 0, 1) * Mth.clamp((1 - p) * 6, 0, 1);
        this.setSpriteFromAge(sprites);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new VoidMoteParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
