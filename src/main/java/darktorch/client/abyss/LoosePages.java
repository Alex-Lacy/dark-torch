package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.ModParticles;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.HodMap;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Pages that have come loose from Hod and never landed: many in the cloud over it, and one now and then inside. They're the first thing seen of it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class LoosePages {
    private LoosePages() {}

    /** One page in this many ticks indoors. */
    private static final int INDOORS = 50;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused() || mc.level.dimension() != Abyss.LEVEL || Slabs.slabAt(p.getBlockX(), p.getBlockZ()) != AbyssMap.HOD) return;
        RandomSource r = mc.level.getRandom();
        boolean cloud = p.getY() > HodMap.TOP;
        if (!cloud && r.nextInt(INDOORS) != 0) return;
        for (int n = 0; n < (cloud ? 2 : 1); n++) {
            // They fall slower than anybody who's falling past them, so most start below.
            double x = p.getX() + (r.nextDouble() - 0.5) * (cloud ? 22 : 14), z = p.getZ() + (r.nextDouble() - 0.5) * (cloud ? 22 : 14), y = p.getY() + (cloud ? r.nextDouble() * 20 - 14 : 1 + r.nextDouble() * 3);
            BlockPos at = BlockPos.containing(x, y, z);
            if (!mc.level.getBlockState(at).isAir() || !cloud && !mc.level.getBlockState(at.below()).isAir()) continue;
            mc.level.addParticle(ModParticles.LOOSE_PAGE.get(), x, y, z, 0, 0, 0);
        }
    }

    /** One page, swinging down from side to side. It turns over as it goes, which is done with four pictures of it. */
    public static final class Page extends SingleQuadParticle {
        private final SpriteSet sprites;
        private final double way, wide;
        private final float phase, fast;

        Page(ClientLevel level, double x, double y, double z, SpriteSet sprites, RandomSource random) {
            super(level, x, y, z, sprites.get(0, 3));
            this.sprites = sprites;
            way = random.nextDouble() * Math.PI * 2;
            wide = 0.035 + random.nextDouble() * 0.035;
            phase = random.nextFloat() * Mth.TWO_PI;
            fast = 0.1f + random.nextFloat() * 0.06f;
            gravity = 0;
            quadSize = 0.13f + random.nextFloat() * 0.05f;
            lifetime = 90 + random.nextInt(60);
            roll = oRoll = random.nextFloat() * 0.8f - 0.4f;
        }

        @Override
        public Layer getLayer() {
            return Layer.OPAQUE;
        }

        @Override
        public void tick() {
            float t = phase + age * fast;
            double s = Math.cos(t);
            if (onGround) {
                xd = yd = zd = 0;
                setSprite(sprites.get(0, 3));
            } else {
                xd = Math.cos(way) * wide * s;
                zd = Math.sin(way) * wide * s;
                // It drops through the middle of a swing and hangs at the ends.
                yd = -0.015 - 0.045 * s * s;
                setSprite(sprites.get(Math.floorMod((int) (t * 1.27f), 4), 3));
            }
            oRoll = roll;
            if (!onGround) roll += (float) (s * 0.03);
            super.tick();
            if (age > lifetime - 10) quadSize *= 0.8f;
        }
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new Page(level, x, y, z, sprites, random);
        }
    }
}
