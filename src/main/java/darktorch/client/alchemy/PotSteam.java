package darktorch.client.alchemy;

import darktorch.alchemy.Virtue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * What comes off a pot: plain steam, or a virtue's own. Feathers drift up, sparks and embers climb, blossoms turn as they
 * rise, eyes open and blink and close, black motes creep over the edge and sink, and chips of bone jump and drop back.
 */
public final class PotSteam extends SingleQuadParticle {
    private final @Nullable Virtue virtue;
    private final SpriteSet sprites;
    private final float size, turn, sway;

    PotSteam(ClientLevel level, double x, double y, double z, @Nullable Virtue virtue, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.virtue = virtue;
        this.sprites = sprites;
        hasPhysics = false;
        gravity = 0;
        double a = random.nextDouble() * Math.PI * 2, out = random.nextDouble() * 0.012;
        xd = Math.cos(a) * out;
        zd = Math.sin(a) * out;
        float r = random.nextFloat();
        sway = r * Mth.TWO_PI;
        switch (virtue) {
            case null -> {
                lifetime = 30 + random.nextInt(20);
                yd = 0.02 + r * 0.012;
                size = 0.14f + r * 0.1f;
                turn = (r - 0.5f) * 0.03f;
            }
            case LIGHTNESS -> {
                lifetime = 50 + random.nextInt(25);
                yd = 0.022 + r * 0.01;
                size = 0.1f + r * 0.03f;
                turn = (r - 0.5f) * 0.08f;
            }
            case LIGHT, FIRE -> {
                lifetime = 22 + random.nextInt(18);
                yd = 0.035 + r * 0.03;
                size = 0.05f + r * 0.035f;
                turn = 0;
            }
            case DARK -> {
                // Up over the rim, where someone on the ground can see it, and then it spills.
                lifetime = 46 + random.nextInt(16);
                yd = 0.065 + r * 0.02;
                xd *= 3;
                zd *= 3;
                size = 0.07f + r * 0.05f;
                turn = (r - 0.5f) * 0.1f;
            }
            case MERCY -> {
                lifetime = 45 + random.nextInt(20);
                yd = 0.018 + r * 0.01;
                size = 0.08f + r * 0.03f;
                turn = (r < 0.5f ? -1 : 1) * 0.06f;
            }
            case HARDNESS -> {
                lifetime = 22 + random.nextInt(6);
                yd = 0.1 + r * 0.03;
                size = 0.075f + r * 0.045f;
                turn = (r - 0.5f) * 0.5f;
            }
            case SIGHT -> {
                lifetime = 48;
                yd = 0.012 + r * 0.006;
                size = 0.1f + r * 0.03f;
                turn = 0;
            }
        }
        if (turn != 0) roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        quadSize = 0;
        if (virtue == Virtue.SIGHT) setSprite(sprites.get(3, 3));
    }

    @Override
    public Layer getLayer() {
        return virtue == null ? Layer.TRANSLUCENT : Layer.OPAQUE;
    }

    /** Sparks and embers burn by their own light. */
    @Override
    protected int getLightCoords(float partial) {
        return virtue == Virtue.LIGHT || virtue == Virtue.FIRE ? 0xF000F0 : super.getLightCoords(partial);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += turn;
        float p = (float) age / lifetime;
        if (virtue == Virtue.DARK) yd -= 0.0035;
        else if (virtue == Virtue.HARDNESS) yd -= 0.011;
        else if (virtue == Virtue.LIGHTNESS || virtue == Virtue.MERCY) {
            xd += Math.cos(sway + age * 0.15) * 0.0009;
            zd += Math.sin(sway + age * 0.15) * 0.0009;
        }
        if (virtue == Virtue.SIGHT) {
            // Shut, half open, open, a blink, open, half, shut. The frames go 0 open, 1 half, 2 nearly shut, 3 shut.
            int frame = age < 5 ? 3 : age < 8 ? 2 : age < 11 ? 1 : age < 24 ? 0 : age < 26 ? 2 : age < 28 ? 3 : age < 30 ? 1 : age < 40 ? 0 : age < 43 ? 1 : 3;
            setSprite(sprites.get(frame, 3));
        }
        quadSize = size * Mth.clamp(p * 6, 0, 1) * (virtue == null ? 1 + p : Mth.clamp((1 - p) * 4, 0, 1));
        if (virtue == null) alpha = 0.4f * Mth.clamp(p * 6, 0, 1) * (1 - p);
    }

    public record Provider(@Nullable Virtue virtue, SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new PotSteam(level, x, y, z, virtue, sprites, random);
        }
    }
}
