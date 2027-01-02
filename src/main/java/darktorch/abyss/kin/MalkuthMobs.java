package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Malkuth;
import darktorch.abyss.Tiferet;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Malkuth's ten: the game's own creatures, each of them turned towards the one thing that matters down there, which is light. */
public final class MalkuthMobs {
    private MalkuthMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Snuffer>> SNUFFER = type("snuffer", Snuffer::new, 0.6f, 1.7f, 1.45f);
    public static final DeferredHolder<EntityType<?>, EntityType<PitchCreeper>> PITCH_CREEPER = type("pitch_creeper", PitchCreeper::new, 0.6f, 1.7f, 1.45f);
    public static final DeferredHolder<EntityType<?>, EntityType<LampBearer>> LAMP_BEARER = type("lamp_bearer", LampBearer::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<TorchEater>> TORCH_EATER = type("torch_eater", TorchEater::new, 0.7f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<BlindArcher>> BLIND_ARCHER = type("blind_archer", BlindArcher::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<PitchBow>> PITCH_BOW = type("pitch_bow", PitchBow::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<ShadeSpider>> SHADE_SPIDER = type("shade_spider", ShadeSpider::new, 1.4f, 0.9f, 0.65f);
    public static final DeferredHolder<EntityType<?>, EntityType<DarkWalker>> DARK_WALKER = type("dark_walker", DarkWalker::new, 0.6f, 2.9f, 2.55f);
    public static final DeferredHolder<EntityType<?>, EntityType<NightHag>> NIGHT_HAG = type("night_hag", NightHag::new, 0.9f, 0.5f, 0.18f);
    public static final DeferredHolder<EntityType<?>, EntityType<CinderMite>> CINDER_MITE = TYPES.register("cinder_mite", key -> EntityType.Builder.of(CinderMite::new, MobCategory.MONSTER).sized(0.4f, 0.3f).eyeHeight(0.13f).fireImmune().clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        for (var type : List.of(SNUFFER, PITCH_CREEPER, LAMP_BEARER, TORCH_EATER, BLIND_ARCHER, PITCH_BOW, SHADE_SPIDER, DARK_WALKER, NIGHT_HAG, CINDER_MITE))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(MalkuthMobs::attributes);
        NeoForge.EVENT_BUS.addListener(MalkuthMobs::landed);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SNUFFER.get(), Creeper.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.29).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(PITCH_CREEPER.get(), Creeper.createAttributes().add(Attributes.MAX_HEALTH, 44).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(LAMP_BEARER.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ATTACK_DAMAGE, 11).add(Attributes.ARMOR, 8).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 40).build());
        event.put(TORCH_EATER.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ATTACK_DAMAGE, 13).add(Attributes.ARMOR, 4).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 40).build());
        event.put(BLIND_ARCHER.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.FOLLOW_RANGE, 40).build());
        event.put(PITCH_BOW.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(SHADE_SPIDER.get(), Spider.createAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(DARK_WALKER.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(Attributes.STEP_HEIGHT, 1).add(Attributes.MAX_HEALTH, 80).add(Attributes.ATTACK_DAMAGE, 16).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.FOLLOW_RANGE, 48).build());
        event.put(NIGHT_HAG.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ATTACK_DAMAGE, 12).build());
        event.put(CINDER_MITE.get(), Silverfish.createAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.3).build());
    }

    // ---- Where they come from ----

    /** How many are kept round each player, how far off they start, and how far off they're counted. */
    private static final int MOST = 7, EVERY = 60;
    /** Nothing new spawns near a player in their first 15 seconds on the floor, while they change into wings (balance, Part L). */
    public static final int SETTLING = 15 * 20;
    /** When each player last came onto Malkuth, and the last tick they were seen on it. */
    private static final java.util.Map<java.util.UUID, long[]> HERE = new java.util.HashMap<>();
    private static final double NEAR = 16, FAR = 34, COUNTED = 64;

    /** Everything comes up at the edge of the light, never in it. */
    public static void tick(ServerLevel level, net.minecraft.server.level.ServerPlayer p) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        long now = level.getGameTime();
        long[] here = HERE.get(p.getUUID());
        if (here == null || now - here[1] > 20) HERE.put(p.getUUID(), here = new long[] {now, now});
        here[1] = now;
        vigil(level, p);
        if (!settling(p)) MalkuthBeasts.tick(level, p);
        // Where the vultures are, everything else comes sooner.
        long beat = (level.getGameTime() + p.getId()) % EVERY;
        if (beat != 0 && !(beat == EVERY / 2 && MalkuthBeasts.marked(level, p)) || !AbyssRules.canHurt(p) || Malkuth.kept(level, p.blockPosition())) return;
        int room = MOST - level.getEntitiesOfClass(Mob.class, new AABB(p.position(), p.position()).inflate(COUNTED), m -> ours(m) || m instanceof darktorch.abyss.mob.LesserOphan).size();
        if (room <= 0) return;
        RandomSource r = level.getRandom();
        for (int tries = 0; tries < 10; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = NEAR + r.nextDouble() * (FAR - NEAR);
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(p.getX() + Math.cos(a) * d, p.getY() + 12, p.getZ() + Math.sin(a) * d);
            if (!AbyssRules.ready(level, at)) continue;
            int low = at.getY() - 28;
            while (at.getY() > low && !(open(level, at) && open(level, at.above()) && !open(level, at.below()))) at.move(0, -1, 0);
            if (at.getY() <= low || level.getBrightness(LightLayer.BLOCK, at) > 0 || !level.getFluidState(at.below()).isEmpty() || level.getBlockState(at.below()).getBlock() instanceof darktorch.abyss.PitchBlock || Malkuth.kept(level, at)) continue;
            if (settling(level, at)) return;
            if (darktorch.abyss.mob.FloorAngels.come(level, at.immutable(), r)) return;
            if (r.nextInt(100) >= MalkuthBeasts.SHARE || !MalkuthBeasts.spawn(level, at.immutable(), r, room)) pick(r).spawn(level, at.immutable(), EntitySpawnReason.NATURAL);
            return;
        }
    }

    /** Whether a player who came onto the floor less than SETTLING ago is within spawning reach of this spot. */
    static boolean settling(ServerLevel level, BlockPos at) {
        long now = level.getGameTime();
        for (var other : level.players()) {
            long[] here = HERE.get(other.getUUID());
            if (here != null && now - here[1] <= 20 && now - here[0] < SETTLING && other.blockPosition().distSqr(at) <= (FAR + 8) * (FAR + 8)) return true;
        }
        return false;
    }

    /** For tests: whether this player is still settling in. */
    public static boolean settling(net.minecraft.server.level.ServerPlayer p) {
        long[] here = HERE.get(p.getUUID());
        return here != null && p.level().getGameTime() - here[0] < SETTLING;
    }

    /** One of the floor's night creatures at this spot, as the dark halo calls them. Returns whether it came. */
    public static boolean one(ServerLevel level, BlockPos at, RandomSource r) {
        return pick(r).spawn(level, at, EntitySpawnReason.MOB_SUMMONED) != null;
    }

    private static EntityType<? extends Mob> pick(RandomSource r) {
        int k = r.nextInt(100);
        return k < 14 ? SNUFFER.get() : k < 26 ? PITCH_CREEPER.get() : k < 40 ? LAMP_BEARER.get() : k < 53 ? TORCH_EATER.get() : k < 66 ? BLIND_ARCHER.get() : k < 78 ? PITCH_BOW.get() : k < 91 ? SHADE_SPIDER.get() : DARK_WALKER.get();
    }

    private static boolean open(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.getCollisionShape(level, pos).isEmpty() && s.getFluidState().isEmpty();
    }

    public static boolean ours(Mob m) {
        return m instanceof Snuffer || m instanceof PitchCreeper || m instanceof LampBearer || m instanceof TorchEater || m instanceof BlindArcher || m instanceof PitchBow || m instanceof ShadeSpider || m instanceof DarkWalker || m instanceof NightHag || MalkuthBeasts.fights(m);
    }

    /** What was in the flame, let out when a torch gutters. */
    public static void pour(ServerLevel level, BlockPos torch) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        for (int k = 0, n = 3 + level.getRandom().nextInt(3); k < n; k++) CINDER_MITE.get().spawn(level, torch, EntitySpawnReason.TRIGGERED);
    }

    /** Somebody with a flame, whom even the blind can find. */
    private static boolean shines(LivingEntity e) {
        return e instanceof Player p && Tiferet.carriesLight(p);
    }

    // ---- The creepers ----

    /** It doesn't explode. It breathes out, and every light within sixteen blocks is gone. */
    public static class Snuffer extends Creeper {
        public static final int REACH = 16;

        public Snuffer(EntityType<? extends Creeper> type, Level level) {
            super(type, level);
        }

        @Override
        public void tick() {
            if (level() instanceof ServerLevel level && isAlive() && getSwelling(1) >= 1) breathe(level);
            else super.tick();
        }

        public void breathe(ServerLevel level) {
            BlockPos mid = blockPosition();
            for (BlockPos at : BlockPos.betweenClosed(mid.offset(-REACH, -REACH, -REACH), mid.offset(REACH, REACH, REACH))) {
                if (at.distSqr(mid) > REACH * REACH) continue;
                BlockState s = level.getBlockState(at);
                if (!Malkuth.setDown(s) || Malkuth.kept(level, at)) continue;
                if (s.is(net.minecraft.tags.BlockTags.FIRE)) level.removeBlock(at.immutable(), false);
                else Malkuth.out(level, at.immutable(), s);
            }
            for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(REACH), AbyssRules::canHurt)) {
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 100, 0, false, false, true));
                p.clearFire();
            }
            level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 1, getZ(), 90, 0.6, 0.8, 0.6, 0.35);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 60, 2.5, 1, 2.5, 0.05);
            playSound(SoundEvents.FIRE_EXTINGUISH, 3, 0.5f);
            playSound(SoundEvents.CANDLE_EXTINGUISH, 3, 0.5f);
            discard();
        }
    }

    /** It leaves a pool of burning pitch behind it. That's a light, and nothing else down here will cross it. */
    public static class PitchCreeper extends Creeper {
        /** How long its fires burn, in ticks. */
        private static final int BURNS = 1200;

        public PitchCreeper(EntityType<? extends Creeper> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean fireImmune() {
            return true;
        }

        @Override
        public void tick() {
            if (level() instanceof ServerLevel level && isAlive() && getSwelling(1) >= 1) burst(level);
            else super.tick();
        }

        public void burst(ServerLevel level) {
            BlockPos mid = blockPosition();
            RandomSource r = getRandom();
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                double d = Math.sqrt(x * x + z * z) + r.nextDouble() * 0.9;
                if (d > 3.3) continue;
                for (int y = 2; y >= -3; y--) {
                    BlockPos at = mid.offset(x, y, z);
                    if (!level.getBlockState(at).canBeReplaced() || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) continue;
                    level.setBlockAndUpdate(at, AbyssBlocks.SPILT_PITCH.get().defaultBlockState());
                    level.scheduleTick(at, AbyssBlocks.SPILT_PITCH.get(), BURNS - 200 + r.nextInt(400));
                    break;
                }
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.4), e -> e != this && !(e instanceof PitchCreeper))) {
                e.hurtServer(level, level.damageSources().mobAttack(this), darktorch.abyss.mob.FloorDamage.pick(14f, 27f));
                e.igniteForSeconds(6);
            }
            level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.8, getZ(), 50, 0.8, 0.5, 0.8, 0.2);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.4, getZ(), 30, 1, 0.8, 1, 0.05);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.7f);
            discard();
        }
    }

    // ---- The dead ----

    /** A light walking towards you, on somebody's back. Kill it and the lantern is yours. */
    public static class LampBearer extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        /** Where its light is. */
        @Nullable BlockPos lit;

        public LampBearer(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {}

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level) || tickCount % 3 != 0) return;
            BlockPos now = isAlive() ? BlockPos.containing(getEyePosition().add(Vec3.directionFromRotation(0, yBodyRot).scale(0.7)).add(0, 0.4, 0)) : null;
            if (now != null && now.equals(lit)) return;
            BlockPos was = lit;
            lit = now != null && PassingLightBlock.put(level, now, 12) ? now : was != null && isAlive() && was.distToCenterSqr(position()) < 6 ? was : null;
            if (was != null && !was.equals(lit)) PassingLightBlock.clear(level, was);
        }

        @Override
        public void remove(RemovalReason reason) {
            if (level() instanceof ServerLevel level && lit != null) PassingLightBlock.clear(level, lit);
            super.remove(reason);
        }
    }

    /** It wants nothing of you. It wants the torch you put down. Whatever it has eaten is still in it. */
    public static class TorchEater extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        private static final EntityDataAccessor<Integer> EATEN = SynchedEntityData.defineId(TorchEater.class, EntityDataSerializers.INT);
        public static final int FULL = 5;

        public TorchEater(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(EATEN, 0);
        }

        /** How many lights it has in it. */
        public int eaten() {
            return entityData.get(EATEN);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        protected void addBehaviourGoals() {
            super.addBehaviourGoals();
            targetSelector.removeAllGoals(g -> g instanceof NearestAttackableTargetGoal);
            goalSelector.addGoal(1, new Feed(this));
        }

        void eat(ServerLevel level, BlockPos at) {
            BlockState s = level.getBlockState(at);
            level.levelEvent(net.minecraft.world.level.block.LevelEvent.PARTICLES_DESTROY_BLOCK, at, net.minecraft.world.level.block.Block.getId(s));
            level.removeBlock(at, false);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.getX() + 0.5, at.getY() + 0.6, at.getZ() + 0.5, 8, 0.1, 0.1, 0.1, 0.01);
            playSound(SoundEvents.GENERIC_EAT.value(), 1.4f, 0.6f);
            entityData.set(EATEN, eaten() + 1);
            heal(10);
        }

        /** It gives them all back. */
        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer) {
            super.dropCustomDeathLoot(level, source, byPlayer);
            if (eaten() > 0) spawnAtLocation(level, new ItemStack(Items.TORCH, Math.min(64, eaten())));
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.putInt("eaten", eaten());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            super.readAdditionalSaveData(input);
            entityData.set(EATEN, input.getIntOr("eaten", 0));
        }
    }

    /** Goes to the nearest light somebody has set down, bends over it, and it's gone. */
    private static final class Feed extends Goal {
        private static final int BITES = 24;
        private final TorchEater by;
        private @Nullable BlockPos at;
        private int next, biting;

        Feed(TorchEater by) {
            this.by = by;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (by.getTarget() != null || by.tickCount < next || !(by.level() instanceof ServerLevel level)) return false;
            next = by.tickCount + 20;
            at = Malkuth.nearestSet(level, by.position(), 32);
            return at != null;
        }

        @Override
        public boolean canContinueToUse() {
            return at != null && by.getTarget() == null && by.level() instanceof ServerLevel level && Malkuth.setDown(level.getBlockState(at));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            biting = 0;
            by.setAggressive(false);
        }

        @Override
        public void tick() {
            Vec3 to = Vec3.atCenterOf(at);
            by.getLookControl().setLookAt(to);
            if (by.position().distanceToSqr(to) > 4.5) {
                biting = 0;
                if (by.tickCount % 10 == 0 || by.getNavigation().isDone()) by.getNavigation().moveTo(to.x, at.getY(), to.z, 1.1);
                return;
            }
            by.getNavigation().stop();
            by.setAggressive(true);
            if (++biting == BITES && by.level() instanceof ServerLevel level) by.eat(level, at);
        }
    }

    // ---- The archers ----

    /** It can't see you. It hears flame, and shoots it out. */
    public static class BlindArcher extends Skeleton {
        /** Balance, Part E: an arrow lands for about 17 (two thirds of the floor's hit), at a skeleton's 1.6 a tick. */
        @Override
        protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
            AbstractArrow arrow = super.getArrow(projectile, power, weapon);
            arrow.setBaseDamage(darktorch.abyss.mob.FloorDamage.pick(2.0, 17 / 1.6));
            return arrow;
        }

        private @Nullable AbstractArrow loosed;
        private BlockPos flame = BlockPos.ZERO;

        public BlindArcher(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            targetSelector.removeAllGoals(g -> true);
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, (e, level) -> shines(e)));
            goalSelector.addGoal(3, new ShootOut(this));
        }

        @Override
        public void tick() {
            super.tick();
            // The flame goes out, and so do you.
            if (!level().isClientSide() && tickCount % 10 == 0 && getTarget() instanceof Player p && !shines(p) && getLastHurtByMob() != p) setTarget(null);
            // A flame is too small to stop an arrow, so what goes through it puts it out.
            if (loosed == null || !(level() instanceof ServerLevel level)) return;
            Vec3 from = loosed.oldPosition(), way = loosed.position().subtract(from), to = Vec3.atCenterOf(flame);
            double along = way.lengthSqr() < 1e-6 ? 0 : Math.clamp(to.subtract(from).dot(way) / way.lengthSqr(), 0, 1);
            if (from.add(way.scale(along)).distanceToSqr(to) < 0.8) {
                BlockState s = level.getBlockState(flame);
                if (Malkuth.setDown(s) && !Malkuth.kept(level, flame)) Malkuth.out(level, flame, s);
                loosed = null;
            } else if (loosed.isRemoved() || loosed.tickCount > 40) loosed = null;
        }

        void shootAt(ServerLevel level, BlockPos at) {
            Vec3 to = Vec3.atCenterOf(at);
            ItemStack bow = getMainHandItem();
            ItemStack shot = getProjectile(bow);
            AbstractArrow arrow = getArrow(shot, 1, bow);
            Vec3 way = to.subtract(arrow.position());
            double flat = Math.sqrt(way.x * way.x + way.z * way.z);
            net.minecraft.world.entity.projectile.Projectile.spawnProjectileUsingShoot(arrow, level, shot, way.x, way.y + 0.025 * Mth.square(flat / 2.2 + 0.5), way.z, 2.2f, 0.3f);
            loosed = arrow;
            flame = at;
            playSound(SoundEvents.SKELETON_SHOOT, 1, 0.8f);
        }
    }

    private static final class ShootOut extends Goal {
        private final BlindArcher by;
        private @Nullable BlockPos at;
        private int next, drawn;

        ShootOut(BlindArcher by) {
            this.by = by;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (by.getTarget() != null || by.tickCount < next || !by.getMainHandItem().is(Items.BOW) || !(by.level() instanceof ServerLevel level)) return false;
            next = by.tickCount + 30;
            at = Malkuth.nearestSet(level, by.position(), 24);
            return at != null && clear(level);
        }

        private boolean clear(ServerLevel level) {
            BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(by.getEyePosition(), Vec3.atCenterOf(at), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, by));
            return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS || hit.getBlockPos().distManhattan(at) <= 1;
        }

        @Override
        public boolean canContinueToUse() {
            return at != null && by.getTarget() == null && drawn < 30 && by.level() instanceof ServerLevel level && Malkuth.setDown(level.getBlockState(at));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            drawn = 0;
            by.getNavigation().stop();
            by.setAggressive(true);
            by.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
        }

        @Override
        public void stop() {
            by.stopUsingItem();
            by.setAggressive(false);
        }

        @Override
        public void tick() {
            Vec3 to = Vec3.atCenterOf(at);
            by.getLookControl().setLookAt(to.x, to.y, to.z, 30, 30);
            if (++drawn == 26 && by.level() instanceof ServerLevel level) {
                by.stopUsingItem();
                by.shootAt(level, at);
            }
        }
    }

    /** Its arrows burn, and one that misses you is a small light in the ground for a few seconds. */
    public static class PitchBow extends Skeleton {
        public PitchBow(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean fireImmune() {
            return true;
        }

        @Override
        protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
            AbstractArrow arrow = super.getArrow(projectile, power, weapon);
            arrow.igniteForSeconds(100);
            // Balance, Part E: about 17 where it lands (two thirds of the floor's hit), at a skeleton's 1.6 a tick.
            arrow.setBaseDamage(darktorch.abyss.mob.FloorDamage.pick(2.0, 17 / 1.6));
            return arrow;
        }
    }

    private static void landed(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel level)) return;
        Entity by = arrow.getOwner();
        if (event.getRayTraceResult() instanceof BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            if (by instanceof PitchBow) PassingLightBlock.put(level, hit.getBlockPos().relative(hit.getDirection()), 100);
            if (by instanceof BlindArcher) for (BlockPos p : BlockPos.withinManhattan(hit.getBlockPos().relative(hit.getDirection()), 1)) {
                BlockState s = level.getBlockState(p);
                if (!Malkuth.setDown(s) || Malkuth.kept(level, p)) continue;
                Malkuth.out(level, p.immutable(), s);
                break;
            }
        }
    }

    // ---- What you don't quite see ----

    /** Nobody has seen one. There's a shadow on the ground with nothing standing in it. */
    public static class ShadeSpider extends Spider {
        /** Nobody rides one. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            net.minecraft.world.entity.SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, group);
            darktorch.abyss.mob.Riders.spider(this);
            return out;
        }

        public ShadeSpider(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            // Vanilla's lose their nerve in the light. This one needs it.
            targetSelector.removeAllGoals(g -> g instanceof NearestAttackableTargetGoal);
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            goalSelector.removeAllGoals(g -> g instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);
            goalSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1, true));
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {}
    }

    /** While your light is on it, it's a post in a field. It moves when it isn't. */
    public static class DarkWalker extends net.minecraft.world.entity.monster.Monster {
        private static final EntityDataAccessor<Boolean> CAUGHT = SynchedEntityData.defineId(DarkWalker.class, EntityDataSerializers.BOOLEAN);
        /** The least light that holds it. */
        private static final int HOLDS = 3;
        /** On the client, how it was standing when the light found it. */
        public float walked, walking;

        public DarkWalker(EntityType<? extends net.minecraft.world.entity.monster.Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(CAUGHT, false);
        }

        public boolean caught() {
            return entityData.get(CAUGHT);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
            goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1, true));
            goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.5));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        }

        @Override
        public void tick() {
            super.tick();
            if (level() instanceof ServerLevel level) {
                boolean now = Math.max(level.getBrightness(LightLayer.BLOCK, blockPosition()), level.getBrightness(LightLayer.BLOCK, BlockPos.containing(getEyePosition()))) >= HOLDS;
                if (now != caught()) {
                    entityData.set(CAUGHT, now);
                    playSound(now ? SoundEvents.DEEPSLATE_PLACE : SoundEvents.DEEPSLATE_BREAK, 1, 0.5f);
                }
            } else if (!caught()) {
                walked = walkAnimation.position();
                walking = walkAnimation.speed();
            }
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || caught();
        }

        @Override
        public boolean isPushable() {
            return !caught() && super.isPushable();
        }

        @Override
        protected net.minecraft.sounds.@Nullable SoundEvent getAmbientSound() {
            return caught() ? null : SoundEvents.ENDERMAN_AMBIENT;
        }

        @Override
        protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.BAMBOO_WOOD_BREAK;
        }

        @Override
        protected net.minecraft.sounds.SoundEvent getDeathSound() {
            return SoundEvents.ENDERMAN_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.55f;
        }
    }

    /** She comes to whoever has been a long time from a fire. */
    public static class NightHag extends Phantom {
        public NightHag(EntityType<? extends Phantom> type, Level level) {
            super(type, level);
        }

        @Override
        public float getVoicePitch() {
            return 0.6f;
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && target instanceof LivingEntity e) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 80, 2), this);
            return hit;
        }
    }

    /** They were in the flame. */
    public static class CinderMite extends Silverfish {
        public CinderMite(EntityType<? extends Silverfish> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
            goalSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1, false));
            goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.8));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit) target.igniteForSeconds(2);
            return hit;
        }
    }

    // ---- How long somebody has been from a fire ----

    private static final java.util.Map<java.util.UUID, Long> SEEN = new java.util.HashMap<>();
    /** Ten minutes from the last fire, she starts to look for you. */
    private static final int ALONE = 12000;

    static void vigil(ServerLevel level, net.minecraft.server.level.ServerPlayer p) {
        long now = level.getGameTime();
        if (now % 100 != 0) return;
        if (Malkuth.kept(level, p.blockPosition()) || !SEEN.containsKey(p.getUUID())) {
            SEEN.put(p.getUUID(), now);
            return;
        }
        if (now - SEEN.get(p.getUUID()) < ALONE || !AbyssRules.canHurt(p)) return;
        if (level.getRandom().nextInt(6) != 0 || !level.getEntitiesOfClass(NightHag.class, p.getBoundingBox().inflate(80)).isEmpty()) return;
        NIGHT_HAG.get().spawn(level, p.blockPosition().above(24), EntitySpawnReason.NATURAL);
    }

    public static void clear() {
        SEEN.clear();
        MalkuthBeasts.clear();
        HERE.clear();
    }
}
