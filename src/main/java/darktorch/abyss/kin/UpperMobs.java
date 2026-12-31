package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.ChesedMobs;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.abyss.mob.Malach;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The game's own creatures as they are on the upper floors: Binah's bogged, Chesed's frozen and its bees, and the cats of Tiferet's cities. */
public final class UpperMobs {
    private UpperMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Bogged>> BOGGED = type("blackwater_bogged", Bogged::new, MobCategory.MONSTER, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<Frozen>> FROZEN = type("frozen", Frozen::new, MobCategory.MONSTER, 0.7f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<DewBee>> BEE = type("dew_bee", DewBee::new, MobCategory.CREATURE, 0.7f, 0.6f, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<CityCat>> CAT = type("city_cat", CityCat::new, MobCategory.CREATURE, 0.6f, 0.7f, 0.35f);

    /** The most of each round a player, how far out they're counted, and the ring they appear in. */
    private static final int BEES = 5, CATS = 3, EVERY = 80;
    private static final double COUNTED = 72, NEAR = 14, FAR = 44;

    static {
        for (var type : List.of(BOGGED, FROZEN, BEE, CAT)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, MobCategory kind, float w, float h, float eye) {
        return TYPES.register(id, key -> {
            var of = EntityType.Builder.of(make, kind).sized(w, h).eyeHeight(eye).clientTrackingRange(8);
            return (kind == MobCategory.MONSTER ? of.notInPeaceful() : of).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(UpperMobs::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BOGGED.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ARMOR, 4).add(Attributes.MOVEMENT_SPEED, 0.17).add(Attributes.KNOCKBACK_RESISTANCE, 0.75).build());
        event.put(FROZEN.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 6).build());
        event.put(BEE.get(), Bee.createAttributes().build());
        event.put(CAT.get(), Cat.createAttributes().build());
    }

    // ---- Where the animals come ----

    /** Bees over about half the meadows. */
    public static void meadow(ServerLevel level, AbyssMap.Island i, double dx, double dz, ServerPlayer player) {
        if (i.kind() != AbyssMap.Kind.MEADOW || AbyssMap.unit(i.hash(), 103) > 0.5 || (level.getGameTime() + player.getId()) % (EVERY * 3) != 0) return;
        AABB round = new AABB(player.position(), player.position()).inflate(COUNTED, 256, COUNTED);
        RandomSource r = level.getRandom();
        int left = BEES - level.getEntitiesOfClass(DewBee.class, round).size();
        for (int tries = 0; tries < 4 && left > 0; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = i.r() * 0.7 * Math.sqrt(r.nextDouble());
            BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(i.x() + dx + Math.cos(a) * d, i.y() + 8, i.z() + dz + Math.sin(a) * d), 14);
            if (at == null || player.distanceToSqr(Vec3.atCenterOf(at)) < NEAR * NEAR || !level.isEmptyBlock(at.above(2))) continue;
            for (int k = 0, n = Math.min(left, 2 + r.nextInt(2)); k < n; k++) if (BEE.get().spawn(level, at.above(1 + k % 2), EntitySpawnReason.NATURAL) != null) left--;
        }
    }

    /** Cats where there are statues for them to sit on. */
    public static void city(ServerLevel level, ServerPlayer player) {
        if ((level.getGameTime() + player.getId()) % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        Vec3 here = player.position();
        if (level.getEntitiesOfClass(CityCat.class, new AABB(here, here).inflate(COUNTED, 256, COUNTED), c -> !c.isTame()).size() >= CATS) return;
        RandomSource r = level.getRandom();
        List<Malach> statues = level.getEntitiesOfClass(Malach.class, new AABB(here, here).inflate(FAR, 16, FAR), m -> m.state() == Malach.State.STONE && m.distanceToSqr(player) > NEAR * NEAR);
        if (statues.isEmpty()) return;
        Malach by = statues.get(r.nextInt(statues.size()));
        BlockPos at = GevurahBeasts.floor(level, by.blockPosition().offset(r.nextInt(9) - 4, 2, r.nextInt(9) - 4), 8);
        if (at != null) CAT.get().spawn(level, at, EntitySpawnReason.NATURAL);
    }

    // ---- Binah ----

    /** It went into the black water with its bow and came out again. What it shoots has the water in it. */
    public static class Bogged extends Skeleton {
        /** The water, still coming out of it. */
        private static final net.minecraft.core.particles.DustParticleOptions DRIP = new net.minecraft.core.particles.DustParticleOptions(0x0B1214, 0.7f);

        public Bogged(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }

        @Override
        protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
            AbstractArrow arrow = super.getArrow(projectile, power, weapon);
            if (arrow instanceof Arrow a) a.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            return arrow;
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (level().isClientSide() && random.nextInt(12) == 0) level().addParticle(DRIP, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0, 0, 0);
        }
    }

    // ---- Chesed ----

    /** Ice has closed over one of the rain's dead with the rod still sticking out of it. Lightning lets it go, and then it's as quick as any charged thing. */
    public static class Frozen extends ChesedMobs.RainZombie {
        private static final EntityDataAccessor<Boolean> ICED = SynchedEntityData.defineId(Frozen.class, EntityDataSerializers.BOOLEAN);
        private static final net.minecraft.resources.Identifier CASED = DarkTorchMod.id("cased_in_ice");
        /** How long its blow slows you while the ice is on it, in ticks. */
        private static final int CHILLS = 60;

        public Frozen(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
            ice(true);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(ICED, true);
        }

        public boolean iced() {
            return entityData.get(ICED);
        }

        private void ice(boolean on) {
            entityData.set(ICED, on);
            if (on) {
                getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(CASED, -0.62, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                getAttribute(Attributes.ARMOR).addOrReplacePermanentModifier(new AttributeModifier(CASED, 10, AttributeModifier.Operation.ADD_VALUE));
                getAttribute(Attributes.KNOCKBACK_RESISTANCE).addOrReplacePermanentModifier(new AttributeModifier(CASED, 1, AttributeModifier.Operation.ADD_VALUE));
            } else for (var a : List.of(Attributes.MOVEMENT_SPEED, Attributes.ARMOR, Attributes.KNOCKBACK_RESISTANCE)) getAttribute(a).removeModifier(CASED);
        }

        @Override
        public void charge() {
            if (iced()) {
                ice(false);
                if (level() instanceof ServerLevel level) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), getX(), getY(0.55), getZ(), 90, 0.35, 0.6, 0.35, 0.2);
                playSound(SoundEvents.GLASS_BREAK, 1.4f, 0.6f);
            }
            super.charge();
        }

        /** Slow as it is, whoever it reaches is soon no quicker. */
        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && iced() && target instanceof LivingEntity e && e.canFreeze()) {
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, CHILLS, 1), this);
                e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() - 1));
                playSound(SoundEvents.PLAYER_HURT_FREEZE, 1, 0.7f);
            }
            return hit;
        }

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        public boolean canFreeze() {
            return false;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Iced", iced());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            ice(in.getBooleanOr("Iced", true));
        }
    }

    /** The only bees in the Abyss. They keep hives and make honey as any bees do, and breed with the ones from above, but nothing you do will make one sting. */
    public static class DewBee extends Bee {
        public DewBee(EntityType<? extends Bee> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            targetSelector.removeAllGoals(g -> true);
            // A bee looks only for its own kind, and any bee will do.
            goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.BreedGoal(this, 1, Bee.class));
        }

        @Override
        public boolean canMate(net.minecraft.world.entity.animal.Animal partner) {
            return partner != this && partner instanceof Bee && isInLove() && partner.isInLove();
        }

        @Override
        public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {}

        @Override
        public void setPersistentAngerEndTime(long time) {}

        @Override
        public void startPersistentAngerTimer() {}

        @Override
        public void setTarget(@Nullable LivingEntity target) {}

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            return false;
        }

        @Override
        public @Nullable Bee getBreedOffspring(ServerLevel level, AgeableMob partner) {
            DewBee young = BEE.get().create(level, EntitySpawnReason.BREEDING);
            if (young != null) young.setPersistenceRequired();
            return young;
        }

        /** One that somebody has fed doesn't go away when they do. */
        @Override
        public void setInLove(net.minecraft.world.entity.player.@Nullable Player by) {
            super.setInLove(by);
            if (by != null) setPersistenceRequired();
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !hasHive() && !isPersistenceRequired();
        }
    }

    // ---- Tiferet ----

    /** It likes a high seat, and it never picks a statue that can't get up. Watch it: it knows before you do. */
    public static class CityCat extends Cat {
        /** Wants its seat now, and not when the fancy takes it. For the test, which can't wait on a fancy. */
        public boolean keen;

        public CityCat(EntityType<? extends Cat> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            goalSelector.addGoal(4, new Seat(this));
        }

        @Override
        public @Nullable Cat getBreedOffspring(ServerLevel level, AgeableMob partner) {
            CityCat baby = CAT.get().create(level, EntitySpawnReason.BREEDING);
            if (baby != null && isTame()) {
                baby.setOwnerReference(getOwnerReference());
                baby.setTame(true, true);
            }
            return baby;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !isTame() && !isPersistenceRequired();
        }
    }

    /** Up onto the head of a statue, and down again in a hurry when it moves. */
    static final class Seat extends Goal {
        private static final int LEAP = 14;
        private final CityCat cat;
        private @Nullable Malach on;
        private Vec3 from = Vec3.ZERO;
        private int up, stays, gave;

        Seat(CityCat cat) {
            this.cat = cat;
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
        }

        static boolean asleep(Malach m) {
            return m.isAlive() && m.state() == Malach.State.STONE && m.wear() != 2;
        }

        private static Vec3 top(Malach m) {
            return m.position().add(0, SEAT, 0);
        }

        /** How high a statue's head is. */
        private static final double SEAT = 4.55;

        @Override
        public boolean canUse() {
            if (cat.isTame() || cat.isBaby() || !cat.keen && cat.getRandom().nextInt(reducedTickDelay(80)) != 0) return false;
            on = null;
            for (Malach m : cat.level().getEntitiesOfClass(Malach.class, cat.getBoundingBox().inflate(16, 5, 16), Seat::asleep))
                if ((on == null || m.distanceToSqr(cat) < on.distanceToSqr(cat)) && cat.level().getEntitiesOfClass(CityCat.class, new AABB(top(m), top(m)).inflate(1.5), c -> c != cat).isEmpty()) on = m;
            return on != null;
        }

        @Override
        public void start() {
            up = 0;
            gave = 200;
            stays = 900 + cat.getRandom().nextInt(1500);
        }

        @Override
        public boolean canContinueToUse() {
            return on != null && asleep(on) && stays > 0 && gave > 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Vec3 top = top(on);
            if (up == 0) {
                gave--;
                if (cat.position().subtract(on.position()).horizontalDistance() > 2.8) {
                    if (gave % 10 == 0) cat.getNavigation().moveTo(on, 0.9);
                    return;
                }
                cat.getNavigation().stop();
                from = cat.position();
                cat.setNoGravity(true);
            }
            if (up < LEAP) {
                up++;
                double t = up / (double) LEAP;
                Vec3 at = from.lerp(top, t);
                cat.setPos(at.x, Mth.lerp(t, from.y, top.y) + Math.sin(t * Math.PI) * 0.9, at.z);
                cat.setDeltaMovement(Vec3.ZERO);
                float yaw = (float) (Mth.atan2(top.z - from.z, top.x - from.x) * Mth.RAD_TO_DEG) - 90;
                cat.setYRot(yaw);
                cat.setYBodyRot(yaw);
                return;
            }
            // Sat facing the way the statue does, watching whoever comes.
            cat.setPos(top.x, top.y, top.z);
            cat.setDeltaMovement(Vec3.ZERO);
            cat.setYRot(on.yBodyRot);
            cat.setYBodyRot(on.yBodyRot);
            cat.setInSittingPose(true);
            var who = cat.level().getNearestPlayer(cat, 24);
            if (who != null) cat.getLookControl().setLookAt(who, 20, 40);
            stays--;
        }

        @Override
        public void stop() {
            cat.setNoGravity(false);
            cat.setInSittingPose(false);
            if (on != null && up > 0) {
                boolean moved = !asleep(on);
                double a = cat.getRandom().nextDouble() * Math.PI * 2, far = moved ? 0.42 : 0.22;
                cat.setDeltaMovement(Math.cos(a) * far, moved ? 0.45 : 0.25, Math.sin(a) * far);
                cat.needsSync = true;
                cat.fallDistance = -8;
                if (moved) cat.hiss();
            }
            on = null;
        }
    }
}
