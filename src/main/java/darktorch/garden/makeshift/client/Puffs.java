package darktorch.garden.makeshift.client;

import darktorch.DarkTorchMod;
import darktorch.client.SootParticle;
import darktorch.garden.makeshift.MakeshiftParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** How a makeshift's straw and soot fly. Its soot is the Soot Jar's. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class Puffs {
    private Puffs() {}

    @SubscribeEvent
    static void providers(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(MakeshiftParticles.STRAW, StrawProvider::new);
        event.registerSpriteSet(MakeshiftParticles.SOOT_PUFF, SootParticle.Provider::new);
    }

    // First draft by Opus: needs Astra review
    /** Thrown out, turning over, and lying a moment where it lands. */
    private static final class Straw extends SingleQuadParticle {
        private final float turn;

        Straw(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
            super(level, x, y, z, sprites.get(random));
            xd = dx + (random.nextDouble() - 0.5) * 0.08;
            yd = dy + random.nextDouble() * 0.06;
            zd = dz + (random.nextDouble() - 0.5) * 0.08;
            gravity = 0.35f;
            friction = 0.92f;
            lifetime = 24 + random.nextInt(16);
            quadSize = 0.08f + random.nextFloat() * 0.05f;
            turn = (random.nextFloat() - 0.5f) * 0.6f;
            roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        }

        @Override
        public Layer getLayer() {
            return Layer.OPAQUE;
        }

        @Override
        public void tick() {
            super.tick();
            oRoll = roll;
            if (!onGround) roll += turn;
            if (age > lifetime - 5) quadSize *= 0.75f;
        }
    }

    private record StrawProvider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new Straw(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
