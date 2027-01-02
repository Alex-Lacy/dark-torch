package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Netzach;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Netzach's own creatures. What they do once they're dead is in {@link darktorch.abyss.Bodies}. */
public final class NetzachMobs {
    private NetzachMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BrambleHusk>> HUSK = monster("bramble_husk", BrambleHusk::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<BlossomSkull>> BLOSSOM = monster("blossom_skull", BlossomSkull::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<Hollow>> HOLLOW = monster("hollow", Hollow::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<Weaver>> WEAVER = monster("canopy_weaver", Weaver::new, 1.5f, 1, 0.7f);
    public static final DeferredHolder<EntityType<?>, EntityType<Serpent>> SERPENT = monster("fiery_serpent", Serpent::new, 0.7f, 0.4f, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Mimic>> MIMIC = monster("hedge_mimic", Mimic::new, 1.9f, 1.95f, 1.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<Raven>> RAVEN = TYPES.register("raven", key -> EntityType.Builder.of(Raven::new, MobCategory.CREATURE).sized(0.6f, 0.7f).eyeHeight(0.55f).clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<GardenQueen>> QUEEN = TYPES.register("garden_queen", key -> EntityType.Builder.of(GardenQueen::new, MobCategory.MISC).sized(1, 3.2f).eyeHeight(2.5f).clientTrackingRange(8).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** Somebody who died here. It carries what they dropped, so Peaceful mustn't take it away. */
    public static final DeferredHolder<EntityType<?>, EntityType<RisenPlayer>> RISEN = TYPES.register("risen_player", key -> EntityType.Builder.of(RisenPlayer::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** The Sleepwalker's copy of its wearer (a relic, darktorch.relic.Sleepwalker): never saved. */
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.Sleepwalker>> SLEEPWALKER = TYPES.register("sleepwalker", key -> EntityType.Builder.of(darktorch.relic.Sleepwalker::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** The Hermit (a relic, darktorch.relic.HermitCrab): a block hermit crab of your own. */
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.Grim>> GRIM = TYPES.register("grim", key -> EntityType.Builder.of(darktorch.relic.Grim::new, MobCategory.CREATURE).sized(1.0f, 1.7f).eyeHeight(1.45f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.StoneChild>> STONE_CHILD = TYPES.register("stone_child", key -> EntityType.Builder.of(darktorch.relic.StoneChild::new, MobCategory.MISC).sized(0.5f, 1.1f).eyeHeight(0.95f).clientTrackingRange(10).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.HermitCrab>> HERMIT = TYPES.register("hermit", key -> EntityType.Builder.of(darktorch.relic.HermitCrab::new, MobCategory.MISC).sized(0.98f, 1.44f).eyeHeight(0.4f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** The Little Ark (a relic, darktorch.relic.LittleArk), set down. */
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.LittleArk>> LITTLE_ARK = TYPES.register("little_ark", key -> EntityType.Builder.<darktorch.relic.LittleArk>of(darktorch.relic.LittleArk::new, MobCategory.MISC).noLootTable().sized(2.9f, 2.9f).clientTrackingRange(10).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** The Folding Boat (a relic, darktorch.relic.FoldingBoat), shaken out. */
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.FletchersPattern.Shaft>> PINNING_ARROW = TYPES.register("pinning_arrow", key -> EntityType.Builder.<darktorch.relic.FletchersPattern.Shaft>of(darktorch.relic.FletchersPattern.Shaft::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.FletchersPattern.Shaft>> SPLITTING_ARROW = TYPES.register("splitting_arrow", key -> EntityType.Builder.<darktorch.relic.FletchersPattern.Shaft>of(darktorch.relic.FletchersPattern.Shaft::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.FletchersPattern.Shaft>> LAMP_ARROW = TYPES.register("lamp_arrow", key -> EntityType.Builder.<darktorch.relic.FletchersPattern.Shaft>of(darktorch.relic.FletchersPattern.Shaft::new, MobCategory.MISC).noLootTable().sized(0.5f, 0.5f).eyeHeight(0.13f).clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<darktorch.relic.FoldingBoat>> FOLDING_BOAT = TYPES.register("folding_boat", key -> EntityType.Builder.<darktorch.relic.FoldingBoat>of(darktorch.relic.FoldingBoat::new, MobCategory.MISC).noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<WeaverWeb>> WEB = TYPES.register("weaver_web", key -> EntityType.Builder.of(WeaverWeb::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(6).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<LocustSwarm>> SWARM = TYPES.register("locust_swarm", key -> EntityType.Builder.of(LocustSwarm::new, MobCategory.MISC).sized(4, 4).clientTrackingRange(16).updateInterval(5).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** The {@link Hydra}: its trunk, its heads, the end of a neck, one that has been cut off, and what it spits. */
    public static final DeferredHolder<EntityType<?>, EntityType<Hydra>> HYDRA = TYPES.register("hydra", key -> EntityType.Builder.of(Hydra::new, MobCategory.MISC).sized(1, 4).clientTrackingRange(8).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<HydraHead>> HYDRA_HEAD = TYPES.register("hydra_head", key -> EntityType.Builder.of(HydraHead::new, MobCategory.MISC).sized(1.2f, 3.6f).clientTrackingRange(8).eyeHeight(2.9f).updateInterval(1).fireImmune().noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<HydraPod>> HYDRA_POD = TYPES.register("hydra_pod", key -> EntityType.Builder.of(HydraPod::new, MobCategory.MISC).sized(1.4f, 1.3f).clientTrackingRange(8).updateInterval(20).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<SeveredHead>> SEVERED_HEAD = TYPES.register("severed_head", key -> EntityType.Builder.of(SeveredHead::new, MobCategory.MISC).sized(1.5f, 0.9f).clientTrackingRange(8).updateInterval(1).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<HydraGlob>> HYDRA_GLOB = TYPES.register("hydra_glob", key -> EntityType.Builder.of(HydraGlob::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1).noSave().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        for (var type : List.of(HUSK, BLOSSOM, HOLLOW, WEAVER, SERPENT, MIMIC, RAVEN))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> monster(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(NetzachMobs::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HUSK.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 38).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(BLOSSOM.get(), Bogged.createAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(HOLLOW.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.ARMOR, 0).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(WEAVER.get(), Spider.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(SERPENT.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(MIMIC.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.36).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(RAVEN.get(), net.minecraft.world.entity.animal.Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8).build());
        event.put(HYDRA_HEAD.get(), HydraHead.createAttributes().build());
        event.put(QUEEN.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(GRIM.get(), net.minecraft.world.entity.animal.Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(STONE_CHILD.get(), net.minecraft.world.entity.animal.Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(HERMIT.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 12).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
        event.put(SLEEPWALKER.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.25).build());
        event.put(RISEN.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48).build());
    }

    /** Puts something on the ground there. The dry beds have the serpents, and the glasshouses the most of what still grows. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room, AbyssMap.Kind on, darktorch.abyss.@Nullable Countries in) {
        int k = r.nextInt(100);
        // One in three goes by the country: the ones eaten right through in the Vintage, and the overgrown dead on the Field of Victory.
        if (r.nextInt(3) == 0) k = in == darktorch.abyss.Countries.NETZACH_VINTAGE ? 50 : in == darktorch.abyss.Countries.NETZACH_VICTORY ? 80 : k;
        if (k < (on == AbyssMap.Kind.FOUNTAIN || on == AbyssMap.Kind.SERPENT ? 70 : 12)) {
            for (int i = 0, n = Math.min(room, 1 + r.nextInt(3)); i < n; i++) SERPENT.get().spawn(level, at, EntitySpawnReason.NATURAL);
            return true;
        }
        boolean hedges = on == AbyssMap.Kind.HEDGES || on == AbyssMap.Kind.GARDEN || on == AbyssMap.Kind.ROOTFALL;
        if (hedges && r.nextInt(on == AbyssMap.Kind.HEDGES ? 12 : 30) == 0 && Mimic.among(level, at)) return true;
        // They keep to where there's something to root in.
        if (hedges && k < 38 && k > 25) return darktorch.fight.FightMobs.BOAR.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        if (k < 26) return Weaver.string(level, at);
        if (k < 46) return BLOSSOM.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        if (k < 68) {
            for (int i = 0, n = Math.min(room, 2); i < n; i++) HOLLOW.get().spawn(level, at, EntitySpawnReason.NATURAL);
            return true;
        }
        return HUSK.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
    }

    // ---- The plain ones ----

    /** A zombie the hedge has grown through. Slow, and it hurts to hit it with your hand. */
    public static class BrambleHusk extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        public BrambleHusk(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean hurt = super.hurtServer(level, source, damage);
            if (hurt && source.isDirect() && source.getEntity() instanceof Player p && p.getMainHandItem().isEmpty()) p.hurtServer(level, level.damageSources().thorns(this), 2);
            return hurt;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.BRAMBLE_HUSK_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.BRAMBLE_HUSK_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.BRAMBLE_HUSK_DEATH.get();
        }
    }

    /** One that's been eaten right through. There's hardly anything of it, so it's quick, and two blows end it. */
    public static class Hollow extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        public Hollow(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        public float getVoicePitch() {
            return 1.5f;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.HOLLOW_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.HOLLOW_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.HOLLOW_DEATH.get();
        }

        /** No armor would stay on it. */
        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {}
    }

    /** An archer with dead roses in its skull. */
    public static class BlossomSkull extends Bogged {
        public BlossomSkull(EntityType<? extends Bogged> type, Level level) {
            super(type, level);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.BLOSSOM_SKULL_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.BLOSSOM_SKULL_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.BLOSSOM_SKULL_DEATH.get();
        }

        /** A bow, and nothing on it that would hide the roses. */
        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        }
    }

    // ---- The Canopy Weaver ----

    /** Hangs head down in its web, feeling for whoever flies into it. Then it comes along the threads. */
    public static class Weaver extends Spider {
        private static final EntityDataAccessor<Integer> HANGS = SynchedEntityData.defineId(Weaver.class, EntityDataSerializers.INT);
        private static final byte TUGS = 91;
        /** How long it feels at the threads before it moves. */
        private static final int FEELS = 18;
        private static final double DOWN = 0.3;

        public enum Does { HUNTS, WAITS, COMES }

        /** On the client, the ticks it last struck and last felt something. */
        public int struck = -1000, tugged = -1000;
        /** On the client, how far it is out of the upright and into the plane of its web, and which way it's heading there, 0 being down. */
        public float hang, hangWas, turn, turnWas;
        private int feeling;

        public Weaver(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.CANOPY_WEAVER_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.CANOPY_WEAVER_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.CANOPY_WEAVER_DEATH.get();
        }

        /** One on its own, with a web across the nearest gap that will take one. */
        static boolean string(ServerLevel level, BlockPos at) {
            Weaver w = WEAVER.get().spawn(level, at, EntitySpawnReason.NATURAL);
            if (w == null) return false;
            for (int up = 4; up <= 12; up += 2) for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) if (WeaverWeb.string(level, w, at.above(up), axis)) return true;
            return true;
        }

        public Does does() {
            return Does.values()[Math.floorMod(entityData.get(HANGS), 3)];
        }

        /** Which way its back is turned while it hangs. */
        public Direction back() {
            return Direction.from2DDataValue(entityData.get(HANGS) / 3);
        }

        private void set(Does does, Direction back) {
            entityData.set(HANGS, back.get2DDataValue() * 3 + does.ordinal());
            setNoGravity(does != Does.HUNTS);
        }

        /** Goes up into a web, if there's room for it there. */
        void hang(WeaverWeb web) {
            Vec3 at = web.position().add(0, web.wide() * 0.5, 0);
            if (!level().noCollision(this, getDimensions(getPose()).makeBoundingBox(at))) return;
            snapTo(at);
            setDeltaMovement(Vec3.ZERO);
            set(Does.WAITS, Direction.fromAxisAndDirection(web.alongX() ? Direction.Axis.Z : Direction.Axis.X, random.nextBoolean() ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE));
        }

        /** Somebody's in the web. */
        void feel(Player p, boolean alongX) {
            setTarget(p);
            feeling = FEELS;
            set(Does.COMES, does() != Does.HUNTS ? back() : alongX ? Direction.SOUTH : Direction.EAST);
            level().broadcastEntityEvent(this, TUGS);
            playSound(Voices.CANOPY_WEAVER_AMBIENT.get(), 1.2f, 0.5f);
        }

        private final class Hang extends Goal {
            Hang() {
                setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
            }

            @Override
            public boolean canUse() {
                return does() != Does.HUNTS;
            }

            @Override
            public boolean requiresUpdateEveryTick() {
                return true;
            }

            @Override
            public void start() {
                getNavigation().stop();
            }

            @Override
            public void tick() {
                setDeltaMovement(Vec3.ZERO);
                LivingEntity to = getTarget();
                if (does() == Does.WAITS) {
                    if (tickCount % 10 == 0 && level().getEntitiesOfClass(WeaverWeb.class, getBoundingBox()).isEmpty()) set(Does.HUNTS, back());
                    return;
                }
                if (to == null || !to.hasEffect(Netzach.WEBBED)) {
                    set(Does.HUNTS, back());
                    return;
                }
                if (feeling > 0 && --feeling > 0) return;
                Vec3 way = to.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter());
                if (way.length() < 1.5) return;
                setDeltaMovement(way.normalize().scale(Math.min(DOWN, way.length() - 1.4)));
                needsSync = true;
            }
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Strike(this, 2, 2.6, 9, 21, 6, Voices.CANOPY_WEAVER_AMBIENT.get(), 1.3f));
            goalSelector.addGoal(2, new Hang());
            goalSelector.addGoal(3, new Strike.Chase(this, 1, true));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(HANGS, 0);
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else if (id == TUGS) tugged = tickCount;
            else super.handleEntityEvent(id);
        }

        @Override
        public void tick() {
            super.tick();
            if (!level().isClientSide()) {
                if (does() != Does.HUNTS && (isNoAi() || isDeadOrDying())) set(Does.HUNTS, back());
                return;
            }
            hangWas = hang;
            turnWas = turn;
            hang = Math.clamp(hang + (does() == Does.HUNTS ? -0.2f : 0.2f), 0, 1);
            if (does() != Does.COMES) turn *= 0.8f;
            Vec3 went = position().subtract(xo, yo, zo);
            if (does() != Does.COMES || went.lengthSqr() < 1e-3) return;
            Direction side = back().getCounterClockWise();
            double across = went.x * side.getStepX() + went.z * side.getStepZ();
            turn = (float) net.minecraft.util.Mth.rotLerp(0.35, turn, Math.toDegrees(Math.atan2(across, -went.y)));
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean hurt = super.hurtServer(level, source, damage);
            if (hurt && does() == Does.WAITS) set(Does.HUNTS, back());
            return hurt;
        }

        /** It's at home up there. */
        @Override
        public boolean causeFallDamage(double distance, float by, DamageSource source) {
            return false;
        }

        @Override
        public boolean isPushable() {
            return does() == Does.HUNTS && super.isPushable();
        }

        /** Nobody rides one. */
        @Override
        public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
            SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, group);
            for (Entity rider : List.copyOf(getPassengers())) rider.discard();
            return out;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.putInt("hangs", entityData.get(HANGS));
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            super.readAdditionalSaveData(input);
            entityData.set(HANGS, Math.floorMod(input.getIntOr("hangs", 0), 12));
        }
    }

    // ---- The serpents ----

    /** Copper-red and quick, in the dry beds. The bite burns from the inside, and water doesn't put it out. */
    public static class Serpent extends Monster {
        /** On the client, the tick it last struck. */
        public int struck = -1000;

        public Serpent(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else super.handleEntityEvent(id);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new Strike(this, 2.5, 3, 7, 22, 10, Voices.FIERY_SERPENT_STRIKE.get(), 0.7f));
            goalSelector.addGoal(3, new Strike.Chase(this, 1.1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && target instanceof LivingEntity l) l.addEffect(new MobEffectInstance(Netzach.BITTEN, Netzach.BITE, 0, false, true, true), this);
            return hit;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.FIERY_SERPENT_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.FIERY_SERPENT_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.FIERY_SERPENT_DEATH.get();
        }

        @Override
        public float getVoicePitch() {
            return 0.6f;
        }
    }

    // ---- The hedge that isn't ----

    /** Two blocks of hedge by two, a little too clean, that blink now and then. It does nothing at all until it's struck or stood on. */
    public static class Mimic extends Monster {
        private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(Mimic.class, EntityDataSerializers.BOOLEAN);
        private static final EntityDataAccessor<net.minecraft.world.level.block.state.BlockState> LOOK = SynchedEntityData.defineId(Mimic.class, EntityDataSerializers.BLOCK_STATE);
        /** How long it takes to come out of the hedge, and how far into that its first bite begins. */
        private static final int UNFOLDS = 20, SNAPS = 10;
        private int holding, waking;
        /** On the client, the ticks it last bit and it came out. */
        public int struck = -1000, opened = -1000;
        private @Nullable LivingEntity held;

        public Mimic(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        /** Puts one down against a real hedge near there, squared up to the blocks, if there's a hedge and room for it. */
        static boolean among(ServerLevel level, BlockPos near) {
            var hedge = AbyssBlocks.BRAMBLE_HEDGE.get();
            for (BlockPos p : BlockPos.withinManhattan(near, 6)) {
                if (!level.getBlockState(p).is(hedge) || !level.getBlockState(p.above()).is(hedge)) continue;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    // Its middle is on the corner of four blocks.
                    BlockPos a = p.relative(d);
                    Vec3 at = new Vec3(a.getX() + (d == Direction.WEST ? 0 : 1), a.getY(), a.getZ() + (d == Direction.NORTH ? 0 : 1));
                    if (!level.noCollision(MIMIC.get().getSpawnAABB(at.x, at.y, at.z)) || level.isEmptyBlock(BlockPos.containing(at.x - 0.5, at.y - 1, at.z - 0.5)) || level.isEmptyBlock(BlockPos.containing(at.x + 0.5, at.y - 1, at.z + 0.5))) continue;
                    Mimic m = MIMIC.get().create(level, EntitySpawnReason.NATURAL);
                    if (m == null) return false;
                    m.snapTo(at.x, at.y, at.z, 0, 0);
                    m.yBodyRot = m.yHeadRot = 0;
                    level.addFreshEntity(m);
                    return true;
                }
            }
            return false;
        }

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(AWAKE, false);
            builder.define(LOOK, AbyssBlocks.BRAMBLE_HEDGE.get().defaultBlockState());
        }

        public boolean awake() {
            return entityData.get(AWAKE);
        }

        /** What it's passing for. */
        public net.minecraft.world.level.block.state.BlockState look() {
            return entityData.get(LOOK);
        }

        /** Puts one down on open ground, as a lump of what the ground is. It doesn't come and go with the Moon, which is how you can tell. */
        public static boolean lump(ServerLevel level, BlockPos on, net.minecraft.world.level.block.state.BlockState of) {
            Vec3 at = new Vec3(on.getX(), on.getY(), on.getZ());
            for (int k = 0; k < 4; k++) if (!level.getBlockState(on.offset(-(k & 1), -1, -(k >> 1))).isSolidRender() && level.getBlockState(on.offset(-(k & 1), -1, -(k >> 1))).getCollisionShape(level, on.offset(-(k & 1), -1, -(k >> 1))).isEmpty()) return false;
            if (!level.noCollision(MIMIC.get().getSpawnAABB(at.x, at.y, at.z))) return false;
            Mimic m = MIMIC.get().create(level, EntitySpawnReason.NATURAL);
            if (m == null) return false;
            m.snapTo(at.x, at.y, at.z, 0, 0);
            m.yBodyRot = m.yHeadRot = 0;
            m.entityData.set(LOOK, of);
            return level.addFreshEntity(m);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new Strike(this, 2.4, 3, 10, 24, 12, Voices.HEDGE_MIMIC_STRIKE.get(), 0.8f));
            goalSelector.addGoal(3, new Strike.Chase(this, 1, true));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || !awake() || waking > 0;
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (AWAKE.equals(key) && awake() && tickCount > 2) opened = tickCount;
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else super.handleEntityEvent(id);
        }

        @Override
        public boolean isPushable() {
            return awake() && super.isPushable();
        }

        /** While it's a hedge you walk into it like a hedge. */
        @Override
        public boolean canBeCollidedWith(@Nullable Entity by) {
            return !awake() && isAlive();
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level)) return;
            if (!awake()) {
                setYRot(0);
                yBodyRot = yHeadRot = 0;
                for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().move(0, 0.3, 0), AbyssRules::canHurt)) if (p.getY() > getY() + 1.7) {
                    bite(level, p);
                    return;
                }
                return;
            }
            if (waking > 0) {
                LivingEntity who = getTarget();
                if (who != null) {
                    lookAt(who, 40, 40);
                    yBodyRot = yHeadRot = getYRot();
                }
                if (--waking == UNFOLDS - SNAPS) level.broadcastEntityEvent(this, Strike.EVENT);
                if (waking == 0 && who != null) snap(level, who);
            }
            if (holding <= 0 || held == null) return;
            holding--;
            if (!held.isAlive() || held.distanceTo(this) > 6) {
                held = null;
                return;
            }
            held.setDeltaMovement(getBoundingBox().getCenter().subtract(held.position()).normalize().scale(0.12).multiply(1, 0, 1));
            held.syncVelocity = true;
            if (holding % 10 == 0) held.hurtServer(level, level.damageSources().mobAttack(this), 1.5f);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean asleep = !awake(), hurt = super.hurtServer(level, source, damage);
            if (asleep && hurt) bite(level, source.getEntity() instanceof LivingEntity l ? l : null);
            return hurt;
        }

        /** It comes out of the hedge at whoever woke it. */
        private void bite(ServerLevel level, @Nullable LivingEntity who) {
            entityData.set(AWAKE, true);
            playSound(Voices.HEDGE_MIMIC_WAKE.get(), 1.6f, 0.7f);
            setTarget(who);
            waking = UNFOLDS;
        }

        /** Once, hard, and it doesn't let go for two seconds. */
        private void snap(ServerLevel level, LivingEntity who) {
            playSound(Voices.HEDGE_MIMIC_STRIKE.get(), 1.2f, 0.7f);
            if (!who.isAlive() || who.distanceTo(this) > 3.6) return;
            who.hurtServer(level, level.damageSources().mobAttack(this), 10);
            held = who;
            holding = 40;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.putBoolean("awake", awake());
            output.store("look", net.minecraft.world.level.block.state.BlockState.CODEC, look());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            super.readAdditionalSaveData(input);
            entityData.set(AWAKE, input.getBooleanOr("awake", false));
            input.read("look", net.minecraft.world.level.block.state.BlockState.CODEC).ifPresent(b -> entityData.set(LOOK, b));
        }

        @Override
        protected @Nullable SoundEvent getAmbientSound() {
            return awake() ? Voices.HEDGE_MIMIC_AMBIENT.get() : null;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SWEET_BERRY_BUSH_BREAK;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.HEDGE_MIMIC_DEATH.get();
        }
    }
}
