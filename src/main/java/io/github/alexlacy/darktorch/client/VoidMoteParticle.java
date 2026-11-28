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
 * A mote of shadow being swallowed: it starts out at its spawn point, curls round and accelerates into
 * the dark block, shrinking to nothing as it arrives. Like a portal particle in reverse, but dark and
 * drawn translucent, so it reads as shadow rather than glow (also under shader packs, which treat
 * full-bright particles as emissive).
 */
public class VoidMoteParticle extends SingleQuadParticle {
    private final double sx, sy, sz, tx, ty, tz;
    private final float spin;
    private final float startSize;
    private final SpriteSet sprites;

    VoidMoteParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.sprites = sprites;
        this.sx = x;
        this.sy = y;
        this.sz = z;
        this.tx = x + dx;
        this.ty = y + dy;
        this.tz = z + dz;
        this.xd = this.yd = this.zd = 0;
        this.hasPhysics = false;
        this.gravity = 0;
        this.lifetime = 22 + random.nextInt(18);
        this.spin = (random.nextBoolean() ? 1 : -1) * (0.6f + random.nextFloat() * 0.6f);
        this.startSize = 0.06f + random.nextFloat() * 0.05f;
        this.quadSize = startSize;
        // Near-black with a violet cast; a few brighter violet sparks.
        float v = random.nextFloat() < 0.2f ? 0.55f : 0.12f;
        this.rCol = v * 0.55f;
        this.gCol = v * 0.22f;
        this.bCol = v;
        this.alpha = 0.0f;
        this.setSpriteFromAge(sprites);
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
        // Ease in: slow drift, then a rush at the end.
        float e = p * p * (3 - 2 * p);
        e = e * e;
        // Curl round the axis to the target while closing in.
        double ox = sx - tx, oz = sz - tz;
        double ang = spin * p * Math.PI;
        double cos = Math.cos(ang), sin = Math.sin(ang);
        double rx = ox * cos - oz * sin, rz = ox * sin + oz * cos;
        double k = 1 - e;
        this.setPos(tx + rx * k, ty + (sy - ty) * k, tz + rz * k);
        this.quadSize = startSize * (1 - p * 0.85f);
        this.alpha = Mth.clamp(p * 4, 0, 1) * 0.85f;
        this.setSpriteFromAge(sprites);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new VoidMoteParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
