package io.github.alexlacy.darktorch.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** The vanilla flame sprite tinted to a violet-edged black, sinking slowly and shrinking away. */
public class DarkFlameParticle extends SingleQuadParticle {
    DarkFlameParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.hasPhysics = false;
        this.gravity = 0;
        this.friction = 0.96f;
        this.lifetime = 10 + random.nextInt(10);
        this.quadSize = 0.07f + random.nextFloat() * 0.03f;
        this.rCol = 0.20f;
        this.gCol = 0.07f;
        this.bCol = 0.34f;
        this.alpha = 0.9f;
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        float p = (float) this.age / this.lifetime;
        this.alpha = 0.9f * (1 - p);
        this.quadSize *= 0.97f;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new DarkFlameParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
