package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Chashmal;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The oil that some of Chesed's islands weep and its Sisters throw. It heals, and nothing it's on can fly. */
public final class ChesedOil {
    private ChesedOil() {}

    /** How long it stays on you after a column, and after a flask. */
    public static final int COLUMN = 400, THROWN = 200;

    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<Flask>> FLASK = TYPES.register("anointing_oil", key -> EntityType.Builder.<Flask>of(Flask::new, MobCategory.MISC).noLootTable().sized(0.3f, 0.3f)
            .clientTrackingRange(4).updateInterval(5).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, key)));

    public static void anoint(LivingEntity e, int ticks) {
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        MobEffectInstance on = e.getEffect(ChesedStorms.OILED);
        if (on == null || on.getDuration() < ticks) e.addEffect(new MobEffectInstance(ChesedStorms.OILED, ticks, 0, false, false, true));
    }

    static void wash(LivingEntity e) {
        if (e.hasEffect(ChesedStorms.OILED)) e.removeEffect(ChesedStorms.OILED);
    }

    static final class Slick extends MobEffect {
        Slick() {
            super(MobEffectCategory.HARMFUL, 0xD9A53A);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
            return true;
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amplifier) {
            if (e.isInWater() || e.level().isRainingAt(e.blockPosition())) return false;
            if (e instanceof Player p) {
                if (!p.isCreative()) ChesedStorms.drop(p);
            } else if (e instanceof Mob m && !m.onGround() && !(m instanceof Chashmal) && (m.isNoGravity() || m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation || m instanceof net.minecraft.world.entity.monster.Phantom)) {
                Vec3 v = m.getDeltaMovement();
                m.setDeltaMovement(v.x * 0.6, Math.max(-0.7, Math.min(0, v.y) - 0.08), v.z * 0.6);
                m.needsSync = true;
            }
            if (e.tickCount % 4 == 0) level.sendParticles(ParticleTypes.FALLING_HONEY, e.getX(), e.getY(0.7), e.getZ(), 1, e.getBbWidth() * 0.4, e.getBbHeight() * 0.2, e.getBbWidth() * 0.4, 0);
            return true;
        }
    }

    /** A Flask of Anointing Oil. */
    public static final class FlaskItem extends Item implements ProjectileItem {
        public FlaskItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5f, 0.8f);
            if (level instanceof ServerLevel server) Projectile.spawnProjectileFromRotation(Flask::new, server, stack, player, -8, 0.9f, 1);
            player.awardStat(Stats.ITEM_USED.get(this));
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        }

        @Override
        public Projectile asProjectile(Level level, Position at, ItemStack stack, Direction direction) {
            return new Flask(level, at.x(), at.y(), at.z(), stack);
        }
    }

    /** One in the air. It oils only what it hits. */
    public static final class Flask extends ThrowableItemProjectile {
        public static final double WEIGHT = 0.04;

        public Flask(EntityType<? extends Flask> type, Level level) {
            super(type, level);
        }

        public Flask(Level level, LivingEntity from, ItemStack stack) {
            super(FLASK.get(), from, level, stack);
        }

        Flask(Level level, double x, double y, double z, ItemStack stack) {
            super(FLASK.get(), x, y, z, level, stack);
        }

        @Override
        protected Item getDefaultItem() {
            return AbyssBlocks.ANOINTING_OIL.get();
        }

        @Override
        protected double getDefaultGravity() {
            return WEIGHT;
        }

        @Override
        protected void onHitEntity(EntityHitResult hit) {
            super.onHitEntity(hit);
            if (level() instanceof ServerLevel && hit.getEntity() instanceof LivingEntity e) anoint(e, THROWN);
        }

        @Override
        protected void onHit(HitResult hit) {
            super.onHit(hit);
            if (!(level() instanceof ServerLevel level)) return;
            level.sendParticles(ParticleTypes.LANDING_HONEY, getX(), getY(), getZ(), 20, 0.35, 0.2, 0.35, 0);
            level.sendParticles(ParticleTypes.FALLING_HONEY, getX(), getY() + 0.3, getZ(), 14, 0.4, 0.3, 0.4, 0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.SPLASH_POTION_BREAK, getSoundSource(), 0.8f, 0.8f);
            discard();
        }
    }
}
