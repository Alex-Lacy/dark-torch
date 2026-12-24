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
    public static final DeferredHolder<EntityType<?>, EntityType<RainJelly>> JELLY = type("rain_jelly", RainJelly::new, 0.8f, 0.7f, 0.4f);

    static {
        for (var type : java.util.List.of(FROG, HERON, JELLY)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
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
        event.put(JELLY.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6).build());
    }

    // ---- Where they come ----

    public static void tick(ServerLevel level, AbyssMap map, ServerPlayer player) {
        if ((level.getGameTime() + player.getId()) % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        AABB round = new AABB(player.position(), player.position()).inflate(COUNTED);
        Vec3 v = Slabs.virtual(player.position());
        double dx = player.getX() - v.x, dz = player.getZ() - v.z;
        RandomSource r = level.getRandom();
        int frogs = FROGS - level.getEntitiesOfClass(DewFrog.class, round).size(), herons = level.getEntitiesOfClass(Heron.class, round).isEmpty() && !storm(map, level.getGameTime(), v, STORM + 60) ? HERONS : 0, jellies = JELLIES - level.getEntitiesOfClass(RainJelly.class, round).size();
        for (AbyssMap.Island i : map.islands(AbyssMap.CHESED, v.x - FAR, v.z - FAR, v.x + FAR, v.z + FAR, v.y - 40, v.y + 40)) {
            boolean wet = i.kind() == AbyssMap.Kind.RAIN || i.kind() == AbyssMap.Kind.THUNDER || i.kind() == AbyssMap.Kind.LOAM || i.kind() == AbyssMap.Kind.MEADOW, pools = i.kind() == AbyssMap.Kind.LOAM || i.kind() == AbyssMap.Kind.MEADOW;
            if (!wet) continue;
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

    // ---- The frog ----

    /** It sings until a storm is half a minute off. It eats what bolts leave, and what it's eaten comes out as a light. */
    public static class DewFrog extends Frog implements ChesedMobs.Charged {
        private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(DewFrog.class, EntityDataSerializers.BOOLEAN);
        private int left, full;
        private boolean up;

        public DewFrog(EntityType<? extends Animal> type, Level level) {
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
                if (--full == 0) leave(level);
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
        private Vec3 away = Vec3.ZERO;
        private int aloft;

        public Heron(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(FLYING, false);
            builder.define(CHARGED, false);
        }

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
            Vec3 wish = away.scale(Math.min(0.42, 0.1 + aloft * 0.012)).add(0, aloft < 40 ? 0.26 : 0.1, 0);
            setDeltaMovement(getDeltaMovement().lerp(wish, 0.12));
            setYRot((float) Math.toDegrees(Math.atan2(-away.x, away.z)));
            yBodyRot = yHeadRot = getYRot();
            needsSync = true;
            if (aloft % 11 == 0) playSound(SoundEvents.PHANTOM_FLAP, 0.7f, 1.3f);
            if (charged()) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.8, getZ(), 3, 0.4, 0.2, 0.4, 0.05);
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
        private int left, dry;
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

        @Override
        protected void registerGoals() {}

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            if (hasEffect(ChesedStorms.OILED)) return;
            if (tickCount % 100 == 1) drift = new Vec3(random.nextGaussian() * 0.02, random.nextGaussian() * 0.012, random.nextGaussian() * 0.02);
            if (horizontalCollision || verticalCollision) drift = drift.scale(-1).add(0, onGround() ? 0.02 : 0, 0);
            // A push, and a long glide.
            double push = Math.max(0, Math.sin((tickCount + getId() * 13) * 0.09));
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
