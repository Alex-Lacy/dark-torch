package darktorch.relic;

import darktorch.abyss.AbyssNet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The Thunder Band (abyss-chesed-spec.md section 14): Yetzirah, bracelet, unique. It takes a Shock for you, so your wings
 * stay open. It holds 3 charges, and your next blow hand to hand spends one as chain lightning. A rod struck while you
 * stand by it fills it. Numbers are builder's guesses for Balance.
 */
public final class ThunderBand {
    private ThunderBand() {}

    /** How near a struck rod you fill it, how far the lightning jumps, to how many, and how hard. */
    static final double FILL = 6, JUMP = 5;
    static final int JUMPS = 3;
    static final float DAMAGE = 4;

    /** Whether it takes the Shock for this player. */
    public static boolean shields(LivingEntity e) {
        return e instanceof Player p && Relics.isWorn(p, Relics.THUNDER_BAND.get());
    }

    public static int charges(Player p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.THUNDER_BAND.get())) return s.getOrDefault(Relics.CHARGES, 0);
        return 0;
    }

    /** A rod has just been struck: bands worn near it fill. */
    public static void struck(ServerLevel level, BlockPos rod) {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(Vec3.atCenterOf(rod)) > FILL * FILL || !Relics.isWorn(p, Relics.THUNDER_BAND.get()) || charges(p) >= CaughtStarItem.MOST) continue;
            Relics.change(p, Relics.THUNDER_BAND.get(), s -> s.set(Relics.CHARGES, CaughtStarItem.MOST));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.5, 0.3, 0.2);
            level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.6f, 1.6f);
        }
    }

    /** A blow hand to hand from someone with a charge: it jumps on to the nearest enemies. */
    static void hit(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || event.getInflictedDamage() <= 0) return;
        if (charges(p) <= 0) return;
        LivingEntity first = event.getEntity();
        if (!(first.level() instanceof ServerLevel level)) return;
        Relics.change(p, Relics.THUNDER_BAND.get(), s -> s.set(Relics.CHARGES, Math.max(0, s.getOrDefault(Relics.CHARGES, 0) - 1)));
        LivingEntity from = first;
        java.util.Set<LivingEntity> struck = new java.util.HashSet<>(java.util.List.of(first, p));
        AbyssNet.bolt(level, from.position().add(0, 8, 0), from.getY() + 1, from.position());
        for (int i = 0; i < JUMPS; i++) {
            LivingEntity next = null;
            double best = JUMP * JUMP;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(JUMP), e -> e.isAlive() && e instanceof Enemy && !struck.contains(e))) {
                double d = e.distanceToSqr(from);
                if (d < best) {
                    best = d;
                    next = e;
                }
            }
            if (next == null) break;
            AbyssNet.bolt(level, from.position().add(0, from.getBbHeight() / 2, 0), next.getY() + next.getBbHeight() / 2, next.position());
            next.hurtServer(level, level.damageSources().lightningBolt(), DAMAGE);
            struck.add(next);
            from = next;
        }
        level.playSound(null, first.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.8f, 1.5f);
    }

    /** PROVISIONAL, not yet approved by AL (abyss-relics.md section 28): a killed Chashmal drops the Band about 1 in 4 while no Band is out in the world. */
    static void chashmal(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        var e = event.getEntity();
        if (!e.is(darktorch.abyss.mob.ChesedMobs.CHASHMAL.get()) || !(event.getSource().getEntity() instanceof ServerPlayer) || !(e.level() instanceof ServerLevel level)) return;
        if (level.getRandom().nextFloat() >= 0.25f || !RelicRegister.of(level).claim(Relics.THUNDER_BAND.get())) return;
        var drop = new net.minecraft.world.entity.item.ItemEntity(level, e.getX(), e.getY() + 0.5, e.getZ(), new net.minecraft.world.item.ItemStack(Relics.THUNDER_BAND.get()));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
