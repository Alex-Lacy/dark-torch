package darktorch.client.alchemy;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** What comes off a pot in the brew's own colour: the puffs of its column, the sparks of its bright moment, and its bubbles. */
final class PotColumn extends SingleQuadParticle {
    enum Kind { PUFF, SPARK, BUBBLE }

    private final Kind kind;
    private final SpriteSet sprites;
    private final float size, thick, turn;

    private PotColumn(ClientLevel level, double x, double y, double z, Kind kind, SpriteSet sprites, ColorParticleOption colour, RandomSource random) {
        super(level, x, y, z, kind == Kind.BUBBLE ? sprites.first() : sprites.get(random));
        this.kind = kind;
        this.sprites = sprites;
        hasPhysics = false;
        gravity = 0;
        float r = random.nextFloat();
        double a = random.nextDouble() * Math.PI * 2, out = random.nextDouble();
        setColor(colour.getRed(), colour.getGreen(), colour.getBlue());
        thick = colour.getAlpha();
        switch (kind) {
            case PUFF -> {
                lifetime = 36 + random.nextInt(16);
                yd = 0.036 + r * 0.012;
                out *= 0.006;
                size = 0.17f + r * 0.07f;
                turn = (r - 0.5f) * 0.04f;
                roll = oRoll = random.nextFloat() * Mth.TWO_PI;
            }
            case SPARK -> {
                lifetime = 22 + random.nextInt(14);
                yd = 0.15 + r * 0.12;
                out *= 0.06;
                size = 0.06f + random.nextFloat() * 0.0525f;
                turn = 0;
            }
            default -> {
                lifetime = 5;
                yd = 0.01;
                out = 0;
                size = 0.06f + r * 0.05f;
                turn = 0;
            }
        }
        xd = Math.cos(a) * out;
        zd = Math.sin(a) * out;
        quadSize = kind == Kind.BUBBLE ? size : 0;
        alpha = kind == Kind.PUFF ? 0 : 1;
    }

    @Override
    public Layer getLayer() {
        return kind == Kind.PUFF ? Layer.TRANSLUCENT : Layer.OPAQUE;
    }

    /** Sparks burn by their own light. */
    @Override
    protected int getLightCoords(float partial) {
        return kind == Kind.SPARK ? 0xF000F0 : super.getLightCoords(partial);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += turn;
        float p = (float) age / lifetime;
        switch (kind) {
            case PUFF -> {
                quadSize = size * (0.8f + p);
                alpha = thick * Mth.clamp(p * 8, 0, 1) * Mth.clamp((1 - p) * 1.8f, 0, 1);
            }
            case SPARK -> {
                yd -= 0.005;
                quadSize = size * Mth.clamp((1 - p) * 3, 0, 1);
            }
            case BUBBLE -> setSpriteFromAge(sprites);
        }
    }

    record Provider(Kind kind, SpriteSet sprites) implements ParticleProvider<ColorParticleOption> {
        @Override
        public Particle createParticle(ColorParticleOption colour, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new PotColumn(level, x, y, z, kind, sprites, colour, random);
        }
    }
}
