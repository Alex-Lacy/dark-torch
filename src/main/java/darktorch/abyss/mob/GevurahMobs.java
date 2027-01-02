package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Gevurah's own creatures. The rest of what lives there is the Nether's: wither skeletons and magma cubes, and its blaze and ghast, a little changed ({@link GevurahFires}). */
public final class GevurahMobs {
    private GevurahMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<WarHusk>> HUSK = type("war_husk", WarHusk::new, 0.6f, 1.95f, 1.74f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<Gremlin>> GREMLIN = type("gremlin", Gremlin::new, 0.7f, 1.8f, 1.35f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<WarCreeper>> CREEPER = type("war_creeper", WarCreeper::new, 0.6f, 1.7f, 1.445f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<WitherArcher>> ARCHER = type("wither_archer", WitherArcher::new, 0.84f, 2.88f, 2.52f, true);

    static {
        for (var type : java.util.List.of(HUSK, GREMLIN, CREEPER, ARCHER))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye, boolean fireproof) {
        return TYPES.register(id, key -> {
            var b = EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful();
            return (fireproof ? b.fireImmune() : b).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(GevurahMobs::attributes);
    }

    /** One ghast in this many is the furnace. */
    private static final int FURNACES = 25;

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HUSK.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 42).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(GREMLIN.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 42).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 32).build());
        event.put(CREEPER.get(), Creeper.createAttributes().add(Attributes.MAX_HEALTH, 28).build());
        event.put(ARCHER.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.FOLLOW_RANGE, 28).build());
    }

    /** Puts one of them (or a couple) at a spot on the ground of a kind of island. Whether anything came. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room, AbyssMap.Kind on) {
        boolean lava = on == AbyssMap.Kind.CINDER || on == AbyssMap.Kind.VENT || on == AbyssMap.Kind.SLAG;
        int k = r.nextInt(100);
        // The Bailiff: always in the sword fields, one or two to an island; rarely on scorched ground; never on camps.
        if (on == AbyssMap.Kind.BLADES || on == AbyssMap.Kind.SCORCHED && k == 89) {
            int near = level.getEntitiesOfClass(darktorch.court.Bailiff.class, new net.minecraft.world.phys.AABB(at).inflate(on == AbyssMap.Kind.BLADES ? 40 : 64)).size();
            if (near < (on == AbyssMap.Kind.BLADES ? 2 : 1) && (on != AbyssMap.Kind.BLADES || near == 0 || r.nextInt(3) == 0))
                return darktorch.court.Court.BAILIFF.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        }
        if (lava && k < 45) {
            if (r.nextBoolean()) return GevurahFires.BLAZE.get().spawn(level, at.above(2), EntitySpawnReason.NATURAL) != null;
            MagmaCube cube = EntityTypes.MAGMA_CUBE.spawn(level, at, EntitySpawnReason.NATURAL);
            return cube != null;
        }
        if (k < (on == AbyssMap.Kind.SOUL ? 75 : 24)) return r.nextInt(4) == 0 ? ARCHER.get().spawn(level, at, EntitySpawnReason.NATURAL) != null : tough(EntityTypes.WITHER_SKELETON.spawn(level, at, EntitySpawnReason.NATURAL), 34);
        if (k >= 93) {
            // A ghast needs the open air between islands.
            BlockPos up = at.above(16);
            // Now and then it's the big one, and never two of those anywhere near each other.
            if (r.nextInt(FURNACES) == 0 && level.noCollision(GevurahFires.FURNACE.get().getSpawnAABB(up.getX() + 0.5, up.getY(), up.getZ() + 0.5).inflate(2)) && level.getEntitiesOfClass(FurnaceGhast.class, new net.minecraft.world.phys.AABB(at).inflate(256)).isEmpty())
                return GevurahFires.FURNACE.get().spawn(level, up, EntitySpawnReason.NATURAL) != null;
            return level.noCollision(GevurahFires.GHAST.get().getSpawnAABB(up.getX() + 0.5, up.getY(), up.getZ() + 0.5).inflate(2)) && GevurahFires.GHAST.get().spawn(level, up, EntitySpawnReason.NATURAL) != null;
        }
        // A Seraph, uncommon, and only one near anyone at a time: it circles high over the island.
        if (k >= 90 && level.getEntitiesOfClass(darktorch.court.Seraph.class, new net.minecraft.world.phys.AABB(at).inflate(96)).isEmpty())
            return darktorch.court.Court.SERAPH.get().spawn(level, at.above(12), EntitySpawnReason.NATURAL) != null;
        if (k >= 78) return CREEPER.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        for (int i = 0, n = Math.min(room, 2); i < n; i++) (r.nextBoolean() ? HUSK : GREMLIN).get().spawn(level, at, EntitySpawnReason.NATURAL);
        return true;
    }

    private static boolean tough(@Nullable Mob mob, double health) {
        if (mob == null) return false;
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        mob.setHealth(mob.getMaxHealth());
        return true;
    }

    /** A husk that has done this before: quick, sets you alight, and comes round your side when you turn to face it. */
    public static class WarHusk extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        public WarHusk(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            goalSelector.addGoal(1, new Flank(this));
        }

        /** Told when it starts round somebody, 1 to its own left and -1 to its right, and 0 when it stops. */
        void flanking(int side) {}

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit) target.igniteForSeconds(4);
            return hit;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.HUSK_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.HUSK_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.HUSK_DEATH;
        }

        @Override
        protected SoundEvent getStepSound() {
            return SoundEvents.HUSK_STEP;
        }
    }

    /** Someone who beat a ploughshare into two swords. It fights like a husk, but crouched, and with everything it wears grown into it. */
    public static class Gremlin extends WarHusk {
        public enum Act { NONE, STRIKE, LEFT, RIGHT, RISE }

        private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Gremlin.class, EntityDataSerializers.INT);
        /** How long a strike and getting up take, and when in a strike the blades come round. */
        private static final int STRIKES = 18, RISES = 49, LANDS = 8;

        /** On the client, the tick that what it's doing last changed. */
        public int changed;
        private int left;
        private @Nullable Entity struck;

        public Gremlin(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(ACT, 0);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
            super.onSyncedDataUpdated(data);
            if (ACT.equals(data)) changed = tickCount;
        }

        public Act act() {
            return Act.values()[entityData.get(ACT)];
        }

        private void act(Act act, int ticks) {
            entityData.set(ACT, act.ordinal());
            left = ticks;
        }

        /** Lies where it is for a moment, then gets up. */
        public void getUp() {
            act(Act.RISE, RISES);
        }

        @Override
        void flanking(int side) {
            if (side == 0) {
                if (act() == Act.LEFT || act() == Act.RIGHT) act(Act.NONE, 0);
            } else if (act() == Act.NONE) act(side > 0 ? Act.LEFT : Act.RIGHT, 0);
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level) || left <= 0) return;
            left--;
            if (act() == Act.STRIKE && left == STRIKES - LANDS && struck != null) {
                if (isAlive() && struck.isAlive() && struck instanceof LivingEntity e && isWithinMeleeAttackRange(e)) super.doHurtTarget(level, struck);
                struck = null;
            }
            if (left == 0) act(Act.NONE, 0);
        }

        /** Only starts the blow. It lands when the blades do, on whoever is still in reach. */
        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            if (act() == Act.STRIKE || act() == Act.RISE) return false;
            struck = target;
            act(Act.STRIKE, STRIKES);
            return false;
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || act() == Act.RISE;
        }

        // There are no small ones, and nothing fits over what it's wearing.

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        public void setBaby(boolean baby) {}

        @Override
        public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
            group = super.finalizeSpawn(level, difficulty, reason, new ZombieGroupData(false, false));
            setCanPickUpLoot(false);
            for (EquipmentSlot slot : EquipmentSlot.values()) setItemSlot(slot, ItemStack.EMPTY);
            return group;
        }

        @Override
        public float getVoicePitch() {
            return super.getVoicePitch() * 0.8f;
        }
    }

    /** Runs for a point off to one side of whoever's facing it, half of them to the left and half to the right. */
    private static final class Flank extends Goal {
        private static final double FROM = 13, TO = 4.5;
        private final WarHusk mob;
        private final int side;
        private int left, rest;

        Flank(WarHusk mob) {
            this.mob = mob;
            side = (mob.getId() & 1) == 0 ? 1 : -1;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean faced() {
            LivingEntity t = mob.getTarget();
            if (t == null || !t.isAlive()) return false;
            double d = mob.distanceTo(t);
            Vec3 to = mob.position().subtract(t.position()).multiply(1, 0, 1).normalize();
            return d > TO && d < FROM && to.dot(Vec3.directionFromRotation(0, t.getYRot())) > 0.55;
        }

        @Override
        public boolean canUse() {
            return --rest <= 0 && faced();
        }

        @Override
        public boolean canContinueToUse() {
            return left > 0 && faced();
        }

        @Override
        public void start() {
            left = 50;
            mob.flanking(side);
        }

        @Override
        public void stop() {
            rest = 30;
            mob.flanking(0);
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity t = mob.getTarget();
            if (t == null) return;
            mob.getLookControl().setLookAt(t, 30, 30);
            if (left-- % 10 != 0) return;
            Vec3 away = mob.position().subtract(t.position()).multiply(1, 0, 1).normalize(), round = new Vec3(-away.z * side, 0, away.x * side);
            Vec3 to = t.position().add(away.scale(1.5)).add(round.scale(4.5));
            mob.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
        }
    }

    public static class WarCreeper extends Creeper {
        private Vec3 aim = Vec3.ZERO;

        public WarCreeper(EntityType<? extends Creeper> type, Level level) {
            super(type, level);
        }

        /** Where whoever it was after stood when its fuse was lit. */
        public Vec3 aim() {
            return aim == Vec3.ZERO ? position() : aim;
        }

        @Override
        public void tick() {
            if (getTarget() != null && getSwellDir() <= 0) aim = getTarget().position();
            super.tick();
        }
    }

    /** A wither skeleton a fifth larger than the rest, with a bow. */
    public static class WitherArcher extends WitherSkeleton {
        public WitherArcher(EntityType<? extends WitherSkeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        }

        @Override
        protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
            AbstractArrow arrow = super.getArrow(projectile, power, weapon);
            arrow.clearFire();
            if (arrow instanceof Arrow a) a.addEffect(new MobEffectInstance(MobEffects.WITHER, 100));
            return arrow;
        }
    }
}
