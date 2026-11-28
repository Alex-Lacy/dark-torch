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
 * A slow billow of black fog inside an abyssal core. Many of them overlapping make the core an opaque
 * black cloud that turns slowly round its source. Unlike the mesh blackout (which shader packs may
 * relight), this is geometry with black colour, which every pack draws black. Its velocity is the
 * offset from the source, so it can orbit round it.
 */
public class VoidFogParticle extends SingleQuadParticle {
    private final double cx, cy, cz, radius, height;
    private double angle;
    private final double turn;
    private final float size;
    private final SpriteSet sprites;

    VoidFogParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.sprites = sprites;
        // Centre of the core, and this billow's place round it.
        this.cx = x - dx;
        this.cy = y - dy;
        this.cz = z - dz;
        this.radius = Math.sqrt(dx * dx + dz * dz);
        this.angle = Math.atan2(dz, dx);
        this.height = dy;
        this.turn = 0.006 + random.nextDouble() * 0.008;
        this.xd = this.yd = this.zd = 0;
        this.hasPhysics = false;
        this.gravity = 0;
        this.lifetime = 60 + random.nextInt(40);
        this.size = 0.9f + random.nextFloat() * 0.8f;
        this.quadSize = size * 0.6f;
        this.rCol = 0.012f;
        this.gCol = 0.004f;
        this.bCol = 0.02f;
        this.alpha = 0f;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    /** Unlit: it is a hole, not a cloud that catches light. */
    @Override
    public int getLightCoords(float partialTick) {
        return 0;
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
        angle += turn;
        this.setPos(cx + Math.cos(angle) * radius, cy + height + Math.sin(p * Mth.PI) * 0.15, cz + Math.sin(angle) * radius);
        this.quadSize = size * (0.6f + 0.4f * Mth.sin(p * Mth.PI));
        this.alpha = 0.92f * Mth.clamp(p * 5, 0, 1) * Mth.clamp((1 - p) * 4, 0, 1);
        this.setSpriteFromAge(sprites);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new VoidFogParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
