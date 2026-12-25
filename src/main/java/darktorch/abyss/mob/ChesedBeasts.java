package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** What lives in Chesed and means you no harm. The frogs and the herons know when a storm is coming before you do. */
public final class ChesedBeasts {
    private ChesedBeasts() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<DewFrog>> FROG = type("dew_frog", DewFrog::new, 0.5f, 0.5f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Heron>> HERON = type("heron", Heron::new, 0.6f, 1.7f, 1.55f);
    public static final DeferredHolder<EntityType<?>, EntityType<RainJelly>> JELLY = type("rain_jelly", RainJelly::new, 0.8f, 1.2f, 0.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<Unicorn>> UNICORN = type("unicorn", Unicorn::new, 1.3f, 1.9f, 2.1f);

    static {
        for (var type : java.util.List.of(FROG, HERON, JELLY, UNICORN)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    /** The most of each round a player, how far out they're counted, and the ring they appear in. */
    private static final int FROGS = 6, HERONS = 2, JELLIES = 6, EVERY = 60;
    private static final double COUNTED = 72, NEAR = 14, FAR = 48;
    /** How long a bolt's charge lasts in one of these, and how far off a storm sends a heron up. */
    private static final int CHARGE = 1200, STORM = 100;

    private static <T extends Animal> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.CREATURE).sized(w, h).eyeHeight(eye).clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(ChesedBeasts::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FROG.get(), Frog.createAttributes().build());
        event.put(HERON.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.2).build());
        event.put(UNICORN.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 80).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
        event.put(JELLY.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6).build());
    }

    // ---- Where they come ----

    public static void tick(ServerLevel level, AbyssMap map, ServerPlayer player) {
        if ((level.getGameTime() + player.getId()) % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        // A tall column: what hops or walks off an edge lives on below, and must still count, or they pile up under you.
        AABB round = new AABB(player.position(), player.position()).inflate(COUNTED, 256, COUNTED);
        Vec3 v = Slabs.virtual(player.position());
        double dx = player.getX() - v.x, dz = player.getZ() - v.z;
        RandomSource r = level.getRandom();
        int frogs = FROGS - level.getEntitiesOfClass(DewFrog.class, round).size(), herons = level.getEntitiesOfClass(Heron.class, round).isEmpty() && !storm(map, level.getGameTime(), v, STORM + 60) ? HERONS : 0, jellies = JELLIES - level.getEntitiesOfClass(RainJelly.class, round).size();
        for (AbyssMap.Island i : map.islands(AbyssMap.CHESED, v.x - FAR, v.z - FAR, v.x + FAR, v.z + FAR, v.y - 40, v.y + 40)) {
            boolean wet = i.kind() == AbyssMap.Kind.RAIN || i.kind() == AbyssMap.Kind.THUNDER || i.kind() == AbyssMap.Kind.LOAM || i.kind() == AbyssMap.Kind.MEADOW, pools = i.kind() == AbyssMap.Kind.LOAM || i.kind() == AbyssMap.Kind.MEADOW;
            if (!wet) continue;
            Unicorn.appear(level, i, dx, dz, player);
            darktorch.abyss.kin.UpperMobs.meadow(level, i, dx, dz, player);
            // Not every island has herons on it, and the ones that do always do.
            boolean waded = pools && AbyssMap.unit(i.hash(), 97) < (i.kind() == AbyssMap.Kind.MEADOW ? 0.8 : 0.25);
            for (int tries = 0; tries < 3; tries++) {
                double a = r.nextDouble() * Math.PI * 2, d = i.r() * 0.75 * Math.sqrt(r.nextDouble());
                BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(i.x() + dx + Math.cos(a) * d, i.y() + 8, i.z() + dz + Math.sin(a) * d), 14);
                if (at == null || player.distanceToSqr(Vec3.atCenterOf(at)) < NEAR * NEAR) continue;
                if (waded && herons > 0) {
                    if (HERON.get().spawn(level, at, EntitySpawnReason.NATURAL) != null) herons--;
                } else if (frogs > 0 && r.nextInt(3) == 0 && FROG.get().spawn(level, at, EntitySpawnReason.NATURAL) != null) frogs--;
            }
        }
        for (int tries = 0; tries < 16 && jellies > 0; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = NEAR + r.nextDouble() * (FAR - NEAR - 8), x = player.getX() + Math.cos(a) * d, y = player.getY() - 6 + r.nextInt(26), z = player.getZ() + Math.sin(a) * d;
            BlockPos at = BlockPos.containing(x, y, z);
            if (!AbyssRules.ready(level, at) || !level.isEmptyBlock(at) || !level.isEmptyBlock(at.above()) || !level.isEmptyBlock(at.below()) || !raining(level, map, new Vec3(x, y, z))) continue;
            for (int k = 0, n = Math.min(jellies, 1 + r.nextInt(3)); k < n; k++) if (JELLY.get().spawn(level, at.offset(r.nextInt(5) - 2, r.nextInt(3), r.nextInt(5) - 2), EntitySpawnReason.NATURAL) != null) jellies--;
        }
    }

    private static boolean storm(AbyssMap map, double time, Vec3 v, double within) {
        return !map.storms(AbyssMap.CHESED, time, v.x, v.y, v.z, within).isEmpty();
    }

    private static boolean raining(ServerLevel level, AbyssMap map, Vec3 at) {
        Vec3 v = Slabs.virtual(at);
        AbyssWeather.Rain rain = AbyssWeather.on(map, level.getGameTime(), v.x, v.y, v.z);
        return rain == AbyssWeather.Rain.DRIZZLE || rain == AbyssWeather.Rain.DOWNPOUR;
    }

    private static boolean here(LivingEntity e) {
        return e.level() instanceof ServerLevel level && level.dimension() == darktorch.abyss.Abyss.LEVEL && Slabs.slabAt(e.getBlockX(), e.getBlockZ()) == AbyssMap.CHESED;
    }

    /** What a beast is seen to do, sent to whoever can see it. */
    private static final byte SINGS = 90, GULPS = 91, SPEARS = 92;

    // ---- The frog ----

    /** It sings until a storm is half a minute off. It eats what bolts leave, and what it's eaten comes out as a light. */
    public static class DewFrog extends Frog implements ChesedMobs.Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(DewFrog.class, EntityDataSerializers.BOOLEAN), FULL = SynchedEntityData.defineId(DewFrog.class, EntityDataSerializers.BOOLEAN);
        /** How long each thing it does takes to see, in ticks. */
        public static final int SONG = 32, GULP = 16, HOP = 16;
        private int left, full;
        private boolean up;
        // For the eye alone: when it last did each of these, and how bright its belly is.
        private int sang = -99, gulped = -99, hopped = -99;
        private float glow, glowed;

        public DewFrog(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CHARGED, false);
            builder.define(FULL, false);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void tick() {
            super.tick();
            if (!level().isClientSide()) return;
            glowed = glow;
            // It's lit in a moment and takes three seconds to go out.
            glow = entityData.get(FULL) ? Math.min(1, glow + 0.2f) : Math.max(0, glow - 0.016f);
            if (tickCount - hopped >= HOP && (walkAnimation.speed() > 0.15f || !onGround() && getDeltaMovement().y > 0.1) && !isInWater()) hopped = tickCount;
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == SINGS) sang = tickCount;
            else if (id == GULPS) gulped = tickCount;
            else super.handleEntityEvent(id);
        }

        public float singing(float partial) { return tickCount - sang + partial; }
        public float gulping(float partial) { return tickCount - gulped + partial; }
        public float hopping(float partial) { return tickCount - hopped + partial; }
        public float glow(float partial) { return glowed + (glow - glowed) * partial; }

        /** For a minute it can't sit still, and everywhere it lands it stings. */
        @Override
        public void charge() {
            entityData.set(CHARGED, true);
            left = CHARGE;
            playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.8f);
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            if (left > 0) {
                if (--left == 0) entityData.set(CHARGED, false);
                if (onGround()) {
                    if (up) lands(level);
                    if (random.nextInt(12) == 0) {
                        double a = random.nextDouble() * Math.PI * 2;
                        setDeltaMovement(Math.cos(a) * 0.35, 0.5, Math.sin(a) * 0.35);
                        needsSync = true;
                    }
                }
                up = !onGround();
                return;
            }
            if (full > 0) {
                if (--full == 0) {
                    entityData.set(FULL, false);
                    leave(level);
                }
                return;
            }
            if (tickCount % 5 != 0) return;
            Vec3 spark = ChesedStorms.spark(level, position(), 9, 1.4);
            if (spark == null) return;
            if (spark.distanceTo(position()) >= 1.4) {
                getNavigation().moveTo(spark.x, spark.y, spark.z, 1.2);
                return;
            }
            full = 50;
            entityData.set(FULL, true);
            level.broadcastEntityEvent(this, GULPS);
            playSound(SoundEvents.FROG_TONGUE, 1.5f, 1);
        }

        private void leave(ServerLevel level) {
            BlockPos at = blockPosition();
            BlockState light = AbyssBlocks.STORMLIGHT.get().defaultBlockState();
            if (!level.getBlockState(at).canBeReplaced() || !level.getFluidState(at).isEmpty() || !light.canSurvive(level, at)) return;
            level.setBlockAndUpdate(at, light);
            level.playSound(null, at, SoundEvents.FROG_LAY_SPAWN, getSoundSource(), 1, 1.3f);
        }

        private void lands(ServerLevel level) {
            for (int k = 0; k < 16; k++) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX() + Math.cos(k * Math.PI / 8) * 1.6, getY() + 0.1, getZ() + Math.sin(k * Math.PI / 8) * 1.6, 1, 0.1, 0, 0.1, 0.02);
            for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(2, 0.5, 2), AbyssRules::canHurt)) if (p.distanceTo(this) < 2.3) p.hurtServer(level, level.damageSources().lightningBolt(), 2);
        }

        @Override
        public void playAmbientSound() {
            if (level() instanceof ServerLevel level && here(this)) {
                AbyssMap map = AbyssLight.map(level);
                Vec3 v = Slabs.virtual(position());
                if (storm(map, level.getGameTime(), v, 6) || storm(map, level.getGameTime() + AbyssWeather.HUSH, v, 6)) return;
            }
            if (level() instanceof ServerLevel level) level.broadcastEntityEvent(this, SINGS);
            super.playAmbientSound();
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return false;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !hasCustomName() && !isLeashed();
        }
    }

    // ---- The heron ----

    /** Stands in the shallows like something carved. When a storm's a hundred blocks off it goes, and you can see it go. */
    public static class Heron extends GevurahBeasts.Beast implements ChesedMobs.Charged {
        private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(Heron.class, EntityDataSerializers.BOOLEAN), CHARGED = SynchedEntityData.defineId(Heron.class, EntityDataSerializers.BOOLEAN);
        private static final int GONE = 260;
        /** How long it takes to spear a fish; and when its feet leave the ground, and its beak meets the water. */
        private static final int SPEAR = 28, SPRING = 9, STRIKE = 12;
        private Vec3 away = Vec3.ZERO;
        private int aloft, striking;
        private int rose = -99, speared = -99;

        public Heron(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(FLYING, false);
            builder.define(CHARGED, false);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            // One already up when you first see it is long past this.
            if (FLYING.equals(key) && flying() && tickCount > 2) rose = tickCount;
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == SPEARS) speared = tickCount;
            else super.handleEntityEvent(id);
        }

        public float rising(float partial) { return tickCount - rose + partial; }
        public float spearing(float partial) { return tickCount - speared + partial; }

        public boolean flying() {
            return entityData.get(FLYING);
        }

        @Override
        public boolean charged() {
            return entityData.get(CHARGED);
        }

        @Override
        public void charge() {
            entityData.set(CHARGED, true);
            rise(null);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8, 200));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        }

        @Override
        public boolean isNoGravity() {
            return flying();
        }

        /** Up, and away from whatever it was. */
        public void rise(@Nullable Vec3 from) {
            if (flying()) return;
            Vec3 off = from == null ? Vec3.directionFromRotation(0, random.nextFloat() * 360) : position().subtract(from).multiply(1, 0, 1).normalize();
            away = off.lengthSqr() < 0.5 ? new Vec3(1, 0, 0) : off;
            entityData.set(FLYING, true);
            aloft = 0;
            playSound(SoundEvents.PARROT_FLY, 2, 0.4f);
            playSound(SoundEvents.TURTLE_AMBIENT_LAND, 2, 0.5f);
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            if (!flying()) {
                fish(level);
                if (tickCount % 20 != 0 || !here(this)) return;
                Vec3 v = Slabs.virtual(position());
                var near = AbyssLight.map(level).storms(AbyssMap.CHESED, level.getGameTime(), v.x, v.y, v.z, STORM);
                if (!near.isEmpty()) rise(position().add(near.getFirst().x() - v.x, 0, near.getFirst().z() - v.z));
                return;
            }
            if (++aloft > GONE) {
                discard();
                return;
            }
            if (horizontalCollision) away = away.yRot(0.5f);
            // It crouches first, and goes up out of that.
            Vec3 wish = aloft < SPRING ? Vec3.ZERO : away.scale(Math.min(0.42, 0.1 + aloft * 0.012)).add(0, aloft < 40 ? 0.26 : 0.1, 0);
            setDeltaMovement(getDeltaMovement().lerp(wish, 0.12));
            setYRot((float) Math.toDegrees(Math.atan2(-away.x, away.z)));
            yBodyRot = yHeadRot = getYRot();
            needsSync = true;
            if (aloft % 11 == 0) playSound(SoundEvents.PHANTOM_FLAP, 0.7f, 1.3f);
            if (charged()) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.8, getZ(), 3, 0.4, 0.2, 0.4, 0.05);
        }

        /** Standing in water, or at the edge of it, it now and then spears a fish. */
        private void fish(ServerLevel level) {
            BlockPos pool = BlockPos.containing(position().add(Vec3.directionFromRotation(0, yBodyRot)));
            if (striking > 0) {
                getNavigation().stop();
                if (--striking == SPEAR - STRIKE) {
                    level.sendParticles(ParticleTypes.SPLASH, pool.getX() + 0.5, pool.getY() + 0.9, pool.getZ() + 0.5, 10, 0.15, 0.05, 0.15, 0.1);
                    playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.4f, 1.4f);
                }
                return;
            }
            if (random.nextInt(300) != 0 || !getNavigation().isDone()) return;
            if (!level.getFluidState(pool).is(net.minecraft.tags.FluidTags.WATER)) pool = pool.below();
            if (!level.getFluidState(pool).is(net.minecraft.tags.FluidTags.WATER)) return;
            striking = SPEAR;
            level.broadcastEntityEvent(this, SPEARS);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean hurt = super.hurtServer(level, source, damage);
            if (hurt && isAlive()) rise(source.getSourcePosition());
            return hurt;
        }

        @Override
        public boolean causeFallDamage(double distance, float by, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.PARROT_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.PARROT_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return super.getVoicePitch() * 0.5f;
        }
    }

    // ---- The jelly ----

    /** Hangs in the rain and drifts, and does nothing to anybody, unless lightning's been through it. */
    public static class RainJelly extends GevurahBeasts.Beast implements ChesedMobs.Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(RainJelly.class, EntityDataSerializers.BOOLEAN);
        /** How long the threads hang when they're live, in blocks. */
        public static final double CURTAIN = 3;
        /** One slow pulse and its glide, in ticks, where in it the push comes, and how long a fright lasts. */
        public static final int PULSE = 72, PUSH = 13, STARTLE = 24;
        private int left, dry;
        private int startled = -99;
        private Vec3 drift = Vec3.ZERO;

        public RainJelly(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean isNoGravity() {
            return !hasEffect(ChesedStorms.OILED);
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
            entityData.set(CHARGED, true);
            left = CHARGE;
        }

        /** Where it is in its pulse. Both sides reckon it from the world's own clock, so the push and the look of it are one. */
        public float pulse(float partial) {
            return Math.floorMod(level().getGameTime() + getId() * 13L, PULSE) + partial;
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide() && hurtTime > 0 && tickCount - startled >= STARTLE) startled = tickCount;
        }

        public float startled(float partial) {
            return tickCount - startled + partial;
        }

        @Override
        protected void registerGoals() {}

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            if (hasEffect(ChesedStorms.OILED)) return;
            if (tickCount % 100 == 1) drift = new Vec3(random.nextGaussian() * 0.02, random.nextGaussian() * 0.012, random.nextGaussian() * 0.02);
            if (horizontalCollision || verticalCollision) drift = drift.scale(-1).add(0, onGround() ? 0.02 : 0, 0);
            // A push, and a long glide.
            double push = Math.max(0, Math.sin((pulse(0) - PUSH) * Math.PI * 2 / PULSE));
            setDeltaMovement(getDeltaMovement().lerp(drift.add(0, push * 0.03 - 0.009, 0), 0.1));
            needsSync = true;
            if (tickCount % 40 == 0 && here(this)) {
                dry = raining(level, AbyssLight.map(level), position()) ? 0 : dry + 1;
                // Out of the rain it turns back, and before long there's nothing of it.
                if (dry == 1) drift = drift.scale(-1.5);
                if (dry > 12 && !hasCustomName()) discard();
            }
            if (left <= 0) return;
            if (--left == 0) entityData.set(CHARGED, false);
            for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().expandTowards(0, -CURTAIN, 0), AbyssRules::canHurt)) {
                if (p.hasEffect(ChesedStorms.SHOCKED)) continue;
                p.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, 30, 0, false, false, true));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 14, 0.3, 0.6, 0.3, 0.2);
                playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4f, 2);
            }
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        public boolean causeFallDamage(double distance, float by, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SLIME_HURT_SMALL;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SLIME_DEATH_SMALL;
        }
    }
}
