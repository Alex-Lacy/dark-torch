package darktorch.abyss.mob;

import darktorch.abyss.AbyssNet;
import darktorch.endgame.Endgame;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * What a relic does in a mob's hands, for the ones a mob can use. A relic that isn't here is worn and seen and does nothing.
 * Every one that can hurt gives one of three warnings, and each warning has one answer.
 */
public enum Gifts {
    /** Lightning off his arms. */
    THUNDER(Stance.WIDE, 5) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            for (int k = 0; k < 6; k++) {
                double a = k * Math.PI / 3 + by.getRandom().nextDouble();
                Vec3 end = by.position().add(Math.cos(a) * reach, 0.1, Math.sin(a) * reach);
                AbyssNet.bolt(level, by.position().add(0, 2.4, 0), end.y, end);
            }
            level.playSound(null, by.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, by.getSoundSource(), 1.4f, 1.2f);
            if (near(by, to)) Blows.hit(level, by, to, 3.5);
        }
    },
    /** Fire, going out in a ring. */
    FLAME(Stance.WIDE, 4.5) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            burst(level, by);
            if (near(by, to) && Blows.hit(level, by, to, 2.5)) to.igniteForSeconds(4);
        }
    },
    /** A star let out of its box. */
    STAR(Stance.WIDE, 6) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            burst(level, by);
            level.sendParticles(ParticleTypes.LAVA, by.getX(), by.getY() + 1, by.getZ(), 30, 1.5, 0.8, 1.5, 0);
            if (near(by, to) && Blows.hit(level, by, to, 4)) to.igniteForSeconds(5);
        }
    },
    /** Time goes thick round him. */
    HOURGLASS(Stance.WIDE, 7) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            level.playSound(null, by.blockPosition(), SoundEvents.SAND_BREAK, by.getSoundSource(), 2, 0.5f);
            for (int k = 0; k < 60; k++) level.sendParticles(ParticleTypes.END_ROD, by.getX() + Math.cos(k * 0.105) * reach, by.getY() + 0.3, by.getZ() + Math.sin(k * 0.105) * reach, 1, 0, 0.1, 0, 0.01);
            if (near(by, to)) to.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2));
        }
    },
    /** A bolt from where there isn't any sky, onto where you were. */
    BOLT(Stance.GROUND, 2.6) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            for (int k = 0; k < 3; k++) AbyssNet.bolt(level, spot.add(k - 1, 18, 1 - k), spot.y, spot);
            level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.LIGHTNING_BOLT_IMPACT, by.getSoundSource(), 2, 0.9f);
            Blows.ripple(level, spot, reach, 0.4);
            if (to.position().distanceTo(spot) < reach) Blows.hit(level, by, to, 4);
        }
    },
    /** The spear that stirred the sea: salt water, standing up where you were. */
    SEA(Stance.GROUND, 2.4) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, by.getSoundSource(), 2, 0.6f);
            level.sendParticles(ParticleTypes.SPLASH, spot.x, spot.y + 0.5, spot.z, 160, reach * 0.4, 1.6, reach * 0.4, 0.4);
            level.sendParticles(ParticleTypes.BUBBLE_POP, spot.x, spot.y + 1, spot.z, 60, reach * 0.4, 1.2, reach * 0.4, 0.1);
            if (to.position().distanceTo(spot) < reach && Blows.hit(level, by, to, 2.5)) Blows.push(to, Vec3.ZERO, 0, 0.95);
        }
    },
    /** Soot, flung in a straight line. */
    SOOT(Stance.POINTS, 14) {
        @Override
        void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way) {
            level.playSound(null, by.blockPosition(), SoundEvents.BLAZE_SHOOT, by.getSoundSource(), 1.4f, 0.5f);
            Vec3 from = by.position().add(0, 1.3, 0);
            for (double d = 0.8; d < reach; d += 0.4) level.sendParticles(ParticleTypes.LARGE_SMOKE, from.x + way.x * d, from.y + way.y * d, from.z + way.z * d, 3, 0.12, 0.12, 0.12, 0.01);
            if (to.getBoundingBox().inflate(0.35).clip(from, from.add(way.scale(reach))).isPresent() && Blows.hit(level, by, to, 3)) to.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
        }
    };

    /** What he does with his body beforehand: get away from it, step to the side of it, or get off the spot. */
    public enum Stance { WIDE, POINTS, GROUND }

    public final Stance stance;
    final double reach;

    Gifts(Stance stance, double reach) {
        this.stance = stance;
        this.reach = reach;
    }

    /** {@code spot} is where the other one stood when the hand came down, and {@code way} is where he pointed. */
    abstract void use(ServerLevel level, LivingEntity by, LivingEntity to, Vec3 spot, Vec3 way);

    boolean near(LivingEntity by, LivingEntity to) {
        return to.position().subtract(by.position()).horizontalDistance() < reach + to.getBbWidth() / 2 && Math.abs(to.getY() - by.getY()) < 3;
    }

    private static void burst(ServerLevel level, LivingEntity by) {
        for (int k = 0; k < 70; k++) {
            double a = k * Math.PI * 2 / 70;
            level.sendParticles(ParticleTypes.FLAME, by.getX() + Math.cos(a), by.getY() + 0.5, by.getZ() + Math.sin(a), 0, Math.cos(a), 0.06, Math.sin(a), 0.38);
        }
        level.playSound(null, by.blockPosition(), SoundEvents.BLAZE_SHOOT, by.getSoundSource(), 1.4f, 0.6f);
    }

    private static @org.jspecify.annotations.Nullable Gifts of(Item i) {
        if (i == Relics.THUNDER_BAND.get()) return THUNDER;
        if (i == Endgame.HALO_OF_FLAME.get()) return FLAME;
        if (i == Relics.CAUGHT_STAR.get()) return STAR;
        if (i == Relics.SATURNS_HOURGLASS.get()) return HOURGLASS;
        if (i == Relics.KERAUNOS.get()) return BOLT;
        if (i == Relics.SPEAR_THAT_STIRRED_THE_SEA.get()) return SEA;
        return i == Relics.SOOT_JAR.get() ? SOOT : null;
    }

    static List<Gifts> in(List<ItemStack> relics) {
        List<Gifts> out = new ArrayList<>();
        for (ItemStack s : relics) if (of(s.getItem()) instanceof Gifts g && !out.contains(g)) out.add(g);
        return out;
    }
}
