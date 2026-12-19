package darktorch.client;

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
    /** Set just before the wearer's own first-person shroud adds a billow (client thread), and cleared after: see {@link #following}. */
    static net.minecraft.world.entity.Entity nextFollow;
    static final float FULL_ALPHA = 0.92f;
    static float nextScale = 1f, nextAlpha = FULL_ALPHA;
    /** The entity this billow circles as it moves (your own shroud walks with you), or null to circle where it was born. */
    private final net.minecraft.world.entity.Entity follow;
    private final float peak;
    private final double offY;

    /**
     * Adds a billow that circles an entity wherever it goes, at a scale and peak opacity of its own: the
     * thin ring an abyssal wearer sees of their own shroud.
     */
    static void following(ClientLevel level, net.minecraft.world.entity.Entity e, double x, double y, double z, double dx, double dz, float scale, float alpha) {
        nextFollow = e;
        nextScale = scale;
        nextAlpha = alpha;
        try {
            level.addParticle(darktorch.ModParticles.VOID_FOG.get(), x, y, z, dx, 0, dz);
        } finally {
            nextFollow = null;
            nextScale = 1f;
            nextAlpha = FULL_ALPHA;
        }
    }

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
        this.follow = nextFollow;
        this.peak = nextAlpha;
        this.offY = follow == null ? 0 : y - follow.getY();
        this.size = (0.9f + random.nextFloat() * 0.8f) * nextScale;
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
        if (follow != null && follow.isAlive())
            this.setPos(follow.getX() + Math.cos(angle) * radius, follow.getY() + offY + Math.sin(p * Mth.PI) * 0.1, follow.getZ() + Math.sin(angle) * radius);
        else this.setPos(cx + Math.cos(angle) * radius, cy + height + Math.sin(p * Mth.PI) * 0.15, cz + Math.sin(angle) * radius);
        this.quadSize = size * (0.6f + 0.4f * Mth.sin(p * Mth.PI));
        this.alpha = peak * Mth.clamp(p * 5, 0, 1) * Mth.clamp((1 - p) * 4, 0, 1);
        this.setSpriteFromAge(sprites);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            return new VoidFogParticle(level, x, y, z, dx, dy, dz, sprites, random);
        }
    }
}
