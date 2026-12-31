package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.Sling;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** As the trip of the egg on their back begins, a puff of down in its first colour drifts over their shoulder and past their eyes: whoever plays without sound sees it begin. */
final class Puff extends SingleQuadParticle {
    private static final int BITS = 14;
    private static @Nullable Sling was;
    private final float turn, sways;

    static void forget() {
        was = null;
    }

    /** Once a tick. */
    static void watch() {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) {
            was = null;
            return;
        }
        Sling now = p.getData(Fledge.SLING);
        if (Sling.begins(was, now)) blow(p, Palette.of(now.eggFill().name()).body());
        was = now;
    }

    /** From their left, across before their eyes, spreading and sinking. It keeps up with them, however fast they go. */
    private static void blow(LocalPlayer p, int colour) {
        RandomSource random = p.getRandom();
        Vec3 look = Vec3.directionFromRotation(p.getXRot() * 0.5f, p.getYRot()), left = new Vec3(look.z, 0, -look.x).normalize();
        for (int i = 0; i < BITS; i++) {
            Vec3 at = p.getEyePosition().add(look.scale(1 + random.nextDouble())).add(left.scale(0.3 + random.nextDouble() * 0.9)).add(0, (random.nextDouble() - 0.2) * 0.6, 0);
            Vec3 goes = new Vec3(p.getX() - p.xo, 0, p.getZ() - p.zo).add(look.scale(random.nextDouble() * 0.015)).add(left.scale(-0.015 - random.nextDouble() * 0.025));
            p.level().addParticle(ColorParticleOption.create(Fledge.DOWN.get(), colour), at.x, at.y, at.z, goes.x, goes.y, goes.z);
        }
    }

    private Puff(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        xd = dx;
        yd = dy;
        zd = dz;
        friction = 0.995f;
        gravity = 0.008f;
        lifetime = 45 + random.nextInt(25);
        quadSize = 0.045f + random.nextFloat() * 0.035f;
        turn = (random.nextFloat() - 0.5f) * 0.12f;
        sways = random.nextFloat() * Mth.TWO_PI;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    @Override
    public float getQuadSize(float partial) {
        return quadSize * Mth.clamp((lifetime - age - partial) / 12, 0, 1);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += turn;
        xd += Mth.sin(age * 0.2f + sways) * 0.001;
        zd += Mth.cos(age * 0.2f + sways) * 0.001;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<ColorParticleOption> {
        @Override
        public Particle createParticle(ColorParticleOption type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz, RandomSource random) {
            Puff p = new Puff(level, x, y, z, dx, dy, dz, sprites, random);
            p.setColor(type.getRed(), type.getGreen(), type.getBlue());
            return p;
        }
    }
}
