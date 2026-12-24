package darktorch.relic;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.mob.ChesedMobs;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Keraunos (abyss-chesed-spec.md section 14): Atziluth, held, unique. The King's sceptre. Raise it and a storm
 * gathers over you for 60 seconds and follows you, striking your enemies. The price is that it is a true storm: its
 * rain heals and charges every mob under it, and its bolts strike you too unless you carry a lightning rod or wear the
 * Thunder Band.
 *
 * <p>Starting numbers for Balance: a volley every 1.5 seconds at up to 3 enemies within 16 blocks, 9 damage a bolt; a
 * 1 in 4 chance each volley that one comes down on you; the rain heals mobs within 10 blocks half a heart a second;
 * 5 minutes before it can be raised again.
 */
public final class KeraunosItem extends RelicItem {
    public static final int LASTS = 1200, COOLDOWN = 6000, EVERY = 30, REACH = 16, TARGETS = 3, RAIN = 10;
    public static final float DAMAGE = 9;
    static final String UNTIL = "darktorch_keraunos_until";

    KeraunosItem(Properties properties) {
        super(properties, Grade.ATZILUTH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack stack = p.getItemInHand(hand);
        p.getPersistentData().putLong(UNTIL, p.level().getGameTime() + LASTS);
        p.getCooldowns().addCooldown(stack, LASTS + COOLDOWN);
        level.playSound(null, p.getX(), p.getY() + 12, p.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2f, 0.5f);
        p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 2.2, p.getZ(), 30, 0.2, 0.4, 0.2, 0.3);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Whether a storm is over this player now. */
    public static boolean raging(ServerPlayer p) {
        return p.getPersistentData().getLongOr(UNTIL, 0L) > p.level().getGameTime();
    }

    /** Each tick of a raised storm: cloud and rain over its holder, the rain's gifts to mobs, and the volleys. */
    static void tick(ServerPlayer p) {
        if (!raging(p)) return;
        ServerLevel level = p.level();
        RandomSource r = level.getRandom();
        double top = p.getY() + 14;
        if (p.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, p.getX(), top, p.getZ(), 12, 5, 0.6, 5, 0.01);
            level.sendParticles(ParticleTypes.FALLING_WATER, p.getX(), top - 1, p.getZ(), 30, RAIN * 0.6, 0.2, RAIN * 0.6, 0);
        }
        if (p.tickCount % 20 == 0) rain(level, p);
        if (p.tickCount % EVERY == 0) volley(level, p, top, r);
    }

    /** For tests: one fall of rain, and one volley at enemies only. */
    public static void rainOn(ServerPlayer p) {
        rain(p.level(), p);
    }

    public static void strikeNearest(ServerPlayer p) {
        var enemies = p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(REACH), m -> m instanceof Enemy && m.isAlive());
        if (!enemies.isEmpty()) strike(p.level(), enemies.get(0), p.getY() + 14);
    }

    /** Its rain heals every mob under it, and charges them. */
    static void rain(ServerLevel level, ServerPlayer p) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RAIN, 6, RAIN), Mob::isAlive)) {
            m.heal(1);
            m.clearFire();
            if (m instanceof ChesedMobs.Charged c) {
                if (!c.charged()) c.charge();
            } else {
                m.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, true));
                m.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 0, true, true));
            }
        }
    }

    /** Bolts at up to three enemies, and now and then one at the holder. */
    static void volley(ServerLevel level, ServerPlayer p, double top, RandomSource r) {
        var enemies = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(REACH), m -> m instanceof Enemy && m.isAlive());
        enemies.sort(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(p)));
        for (int i = 0; i < Math.min(TARGETS, enemies.size()); i++) strike(level, enemies.get(i), top);
        if (r.nextInt(4) == 0 && !safe(p)) strike(level, p, top);
        level.playSound(null, p.getX(), top, p.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.2f, 0.6f + r.nextFloat() * 0.3f);
    }

    /** A carried lightning rod or the Thunder Band takes the storm's bolts for its holder. */
    public static boolean safe(Player p) {
        if (Relics.isWorn(p, Relics.THUNDER_BAND.get())) return true;
        for (ItemStack s : p.getInventory())
            if (s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock().defaultBlockState().is(net.minecraft.tags.BlockTags.LIGHTNING_RODS)) return true;
        return false;
    }

    static void strike(ServerLevel level, LivingEntity e, double top) {
        AbyssNet.bolt(level, new Vec3(e.getX(), top, e.getZ()), e.getY(), e.position());
        level.playSound(null, e.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.2f, 1f);
        ChesedStorms.jolt(level, e, DAMAGE);
    }
}
