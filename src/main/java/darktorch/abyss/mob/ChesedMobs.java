package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedStorms;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Chesed's hostile creatures: the familiar ones, rain-soaked, any of which a bolt can charge for the rest of its life;
 * creepers that are always charged; the {@link Chashmal}; and the {@link SisterOfMercy}, who harms no one.
 */
public final class ChesedMobs {
    private ChesedMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    /** Marks an arrow loosed by something charged. */
    private static final String BOLT = "darktorch_bolt";
    private static final Identifier QUICK = DarkTorchMod.id("charged");

    /** Something lightning changes. */
    public interface Charged {
        boolean charged();

        void charge();
    }

    public static final DeferredHolder<EntityType<?>, EntityType<RainZombie>> ZOMBIE = type("rain_zombie", RainZombie::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<RainSkeleton>> SKELETON = type("rain_skeleton", RainSkeleton::new, 0.6f, 1.99f, 1.74f);
    /** Nobody sees it: only its bow, the rain on it, and what has been shot into it. */
    public static final DeferredHolder<EntityType<?>, EntityType<UnseenSkeleton>> UNSEEN = type("unseen_skeleton", UnseenSkeleton::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<RainStray>> STRAY = type("rain_stray", RainStray::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<RainSpider>> SPIDER = type("rain_spider", RainSpider::new, 1.4f, 0.9f, 0.65f);
    public static final DeferredHolder<EntityType<?>, EntityType<StormCreeper>> CREEPER = type("rain_creeper", StormCreeper::new, 0.6f, 1.7f, 1.445f);
    public static final DeferredHolder<EntityType<?>, EntityType<Chashmal>> CHASHMAL = type("chashmal", Chashmal::new, 0.9f, 1.4f, 0.85f);
    public static final DeferredHolder<EntityType<?>, EntityType<SisterOfMercy>> SISTER = type("sister_of_mercy", SisterOfMercy::new, 0.6f, 2.2f, 1.8f);

    static {
        for (var type : java.util.List.of(ZOMBIE, SKELETON, UNSEEN, STRAY, SPIDER, CREEPER, CHASHMAL, SISTER))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful()
                .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(ChesedMobs::attributes);
        NeoForge.EVENT_BUS.addListener(ChesedMobs::landed);
        NeoForge.EVENT_BUS.addListener(SisterOfMercy::died);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ZOMBIE.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ARMOR, 6).build());
        event.put(SKELETON.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.FOLLOW_RANGE, 24).build());
        event.put(UNSEEN.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.FOLLOW_RANGE, 20).build());
        event.put(STRAY.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.FOLLOW_RANGE, 24).build());
        event.put(SPIDER.get(), Spider.createAttributes().add(Attributes.MAX_HEALTH, 32).add(Attributes.ATTACK_DAMAGE, 5).build());
        event.put(CREEPER.get(), Creeper.createAttributes().add(Attributes.MAX_HEALTH, 26).build());
        event.put(CHASHMAL.get(), Chashmal.createAttributes().build());
        event.put(SISTER.get(), SisterOfMercy.createAttributes().build());
    }

    /** Puts one of them (or a couple) at a spot on the ground. Whether anything came. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room, boolean storm, boolean ice, boolean scarred) {
        int k = r.nextInt(100);
        if (storm && k < 30) {
            for (int i = 0, n = Math.min(room, 2); i < n; i++) CHASHMAL.get().spawn(level, at.offset(i * 3, 5 + r.nextInt(6), 0), EntitySpawnReason.NATURAL);
            return true;
        }
        if (scarred ? k < 70 : k < 44 && k >= 30) return charged(CREEPER.get().spawn(level, at, EntitySpawnReason.NATURAL), scarred || storm && r.nextInt(5) == 0);
        if (k >= 96) return SISTER.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        if (k >= 82) return charged(SPIDER.get().spawn(level, at, EntitySpawnReason.NATURAL), storm && r.nextInt(5) == 0);
        // One archer in five, where the rain will show it.
        if (k >= 62 && !ice && r.nextInt(5) == 0 && UnseenSkeleton.rained(level, at)) return UNSEEN.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        if (k >= 62) return charged((ice ? STRAY : SKELETON).get().spawn(level, at, EntitySpawnReason.NATURAL), storm && r.nextInt(5) == 0);
        if (ice && r.nextBoolean()) return darktorch.abyss.kin.UpperMobs.FROZEN.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        for (int i = 0, n = Math.min(room, 1 + r.nextInt(2)); i < n; i++) charged(ZOMBIE.get().spawn(level, at, EntitySpawnReason.NATURAL), storm && r.nextInt(5) == 0);
        return true;
    }

    private static boolean charged(Mob mob, boolean charge) {
        if (charge && mob instanceof Charged c) c.charge();
        return mob != null;
    }

    private static void crackle(LivingEntity e) {
        e.level().playSound(null, e.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, e.getSoundSource(), 0.6f, 1.7f);
    }

    /** Hits by something charged leave a player's wings shut. */
    private static void shock(Entity target, int ticks) {
        if (target instanceof Player p) p.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, ticks, 0, false, false, true));
    }

    /** Charged arrows fly twice as fast, and arc to everyone near where they land. */
    private static void loose(AbstractSkeleton archer, LivingEntity target, java.util.function.Supplier<AbstractArrow> make) {
        AbstractArrow arrow = make.get();
        arrow.getPersistentData().putBoolean(BOLT, true);
        Vec3 to = new Vec3(target.getX(), target.getY(0.4), target.getZ()).subtract(arrow.position());
        arrow.shoot(to.x, to.y + to.horizontalDistance() * 0.05, to.z, 3.2f, 4);
        archer.level().addFreshEntity(arrow);
        archer.playSound(SoundEvents.SKELETON_SHOOT, 1, 1.5f);
    }

    /** Whether an arrow is charged. Those already hit twice as hard, for flying twice as fast. */
    static boolean bolt(AbstractArrow arrow) {
        return arrow.getPersistentData().getBooleanOr(BOLT, false);
    }

    private static void landed(ProjectileImpactEvent event) {
        if (!(event.getProjectile().level() instanceof ServerLevel level) || !event.getProjectile().getPersistentData().getBooleanOr(BOLT, false)) return;
        event.getProjectile().getPersistentData().remove(BOLT);
        Vec3 at = event.getRayTraceResult().getLocation();
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(at, at).inflate(3))) {
            if (!darktorch.abyss.AbyssRules.canHurt(p)) continue;
            AbyssNet.bolt(level, at, p.getY() + 1, p.position());
            p.hurtServer(level, level.damageSources().lightningBolt(), 4);
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_IMPACT, net.minecraft.sounds.SoundSource.HOSTILE, 0.5f, 1.8f);
    }

    // ---- The familiar ones ----

    public static class RainZombie extends Zombie implements Charged {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(RainZombie.class, EntityDataSerializers.BOOLEAN);

        public RainZombie(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            if (charged()) return;
            entityData.set(CHARGED, true);
            getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(QUICK, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            crackle(this);
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && charged()) shock(target, 30);
            return hit;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Charged", charged());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(CHARGED, in.getBooleanOr("Charged", false));
        }
    }

    public static class RainSkeleton extends Skeleton implements Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(RainSkeleton.class, EntityDataSerializers.BOOLEAN);

        public RainSkeleton(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            if (!charged()) crackle(this);
            entityData.set(CHARGED, true);
        }

        @Override
        public void performRangedAttack(LivingEntity target, float power) {
            if (charged()) loose(this, target, () -> getArrow(getProjectile(getMainHandItem()), power, getMainHandItem()));
            else super.performRangedAttack(target, power);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Charged", charged());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(CHARGED, in.getBooleanOr("Charged", false));
        }
    }

    public static class RainStray extends Stray implements Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(RainStray.class, EntityDataSerializers.BOOLEAN);

        public RainStray(EntityType<? extends Stray> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            if (!charged()) crackle(this);
            entityData.set(CHARGED, true);
        }

        @Override
        public void performRangedAttack(LivingEntity target, float power) {
            if (charged()) loose(this, target, () -> getArrow(getProjectile(getMainHandItem()), power, getMainHandItem()));
            else super.performRangedAttack(target, power);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Charged", charged());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(CHARGED, in.getBooleanOr("Charged", false));
        }
    }

    /** Charged, it leaps up to eight blocks along an arc of its own. */
    public static class RainSpider extends Spider implements Charged {
        /** Nobody rides one. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            net.minecraft.world.entity.SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, group);
            darktorch.abyss.mob.Riders.spider(this);
            return out;
        }

        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(RainSpider.class, EntityDataSerializers.BOOLEAN);

        public RainSpider(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            if (!charged()) crackle(this);
            entityData.set(CHARGED, true);
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            LivingEntity target = getTarget();
            if (!charged() || target == null || tickCount % 80 != 0 || distanceTo(target) > 10 || distanceTo(target) < 2.5 || !hasLineOfSight(target)) return;
            Vec3 to = target.position().subtract(position());
            AbyssNet.bolt(level, position().add(0, 0.6, 0), target.getY() + 0.8, target.position());
            setDeltaMovement(to.x * 0.2, 0.32 + Math.max(0, to.y) * 0.1, to.z * 0.2);
            needsSync = true;
            playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.9f);
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && charged()) shock(target, 30);
            return hit;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Charged", charged());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(CHARGED, in.getBooleanOr("Charged", false));
        }
    }

    /** Every creeper here has the blast of a charged one. A bolt makes it a storm creeper, whose blast has a storm in it. */
    public static class StormCreeper extends Creeper implements Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(StormCreeper.class, EntityDataSerializers.BOOLEAN);

        public StormCreeper(EntityType<? extends Creeper> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
        }

        @Override
        public boolean isPowered() {
            return true;
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            if (!charged()) crackle(this);
            entityData.set(CHARGED, true);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (charged() && level().isClientSide() && random.nextInt(3) == 0)
                level().addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, getRandomX(0.9), getY() + random.nextDouble() * 1.2, getRandomZ(0.9), 0, -0.4, 0);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Charged", charged());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(CHARGED, in.getBooleanOr("Charged", false));
        }
    }
}
