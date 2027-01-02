package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Gevurah;
import darktorch.abyss.kin.Acting;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gevurah's blaze and its ghast: the Nether's two, each with one thing of its own. The blaze strikes one line of flame, and where the ghast's fire lands the air goes up. */
public final class GevurahFires {
    private GevurahFires() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<WarBlaze>> BLAZE = TYPES.register("war_blaze", key -> EntityType.Builder.of(WarBlaze::new, MobCategory.MONSTER).fireImmune().sized(0.6f, 1.8f).clientTrackingRange(8).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<WarGhast>> GHAST = TYPES.register("war_ghast", key -> EntityType.Builder.of(WarGhast::new, MobCategory.MONSTER).fireImmune().sized(3.6f, 5).eyeHeight(2.2f).clientTrackingRange(10).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<FurnaceGhast>> FURNACE = TYPES.register("furnace_ghast", key -> EntityType.Builder.of(FurnaceGhast::new, MobCategory.MONSTER).fireImmune().sized(5, 7.5f).eyeHeight(4.6f).clientTrackingRange(10).notInPeaceful().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    public static final DeferredHolder<EntityType<?>, EntityType<RisingAir>> AIR = TYPES.register("rising_air", key -> EntityType.Builder.<RisingAir>of(RisingAir::new, MobCategory.MISC).fireImmune().noSave().noSummon().sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        for (var type : java.util.List.of(BLAZE, GHAST, FURNACE))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(BLAZE.get(), Blaze.createAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ATTACK_DAMAGE, 10).build());
            event.put(FURNACE.get(), Ghast.createAttributes().add(Attributes.MAX_HEALTH, 140).add(Attributes.ARMOR, 6).add(Attributes.FLYING_SPEED, 0.07).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 64).build());
            event.put(GHAST.get(), Ghast.createAttributes().add(Attributes.MAX_HEALTH, 16).build());
        });
    }

    /** What either is doing. */
    public static final int REST = 0, WIND = 1, STRIKE = 2;

    /** It lifts its fire over its head, and brings it down once, in a line. Where the line will fall is fixed, and smoulders, before it does. */
    public static class WarBlaze extends Blaze implements Acting {
        private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(WarBlaze.class, EntityDataSerializers.INT);
        /** When its aim is fixed and when the line falls, in ticks from its lifting the fire, and when it's done. */
        public static final int AIMS = 14, FALLS = 26, ENDS = 44;
        /** How long it waits between strokes, and how far one reaches. */
        private static final int WAITS = 45;
        private static final double REACH = 24, WIDE = 0.7;

        private int since;

        public WarBlaze(EntityType<? extends Blaze> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            goalSelector.removeAllGoals(g -> !(g instanceof net.minecraft.world.entity.ai.goal.RandomLookAroundGoal) && g.getFlags().contains(Goal.Flag.MOVE) && g.getFlags().contains(Goal.Flag.LOOK));
            goalSelector.addGoal(4, new Stroke(this));
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(ACT, REST);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (ACT.equals(key)) since = tickCount;
        }

        @Override
        public int act() {
            return entityData.get(ACT);
        }

        @Override
        public int since() {
            return since;
        }

        @Override
        public int dies() {
            return 32;
        }

        private void act(int what) {
            entityData.set(ACT, what);
        }

        /** Its smoke, which a blaze's whole body gives off, comes only from its crown, or nobody would see the sword. */
        @Override
        public double getRandomY() {
            return getY() + 2.3 + 0.3 * random.nextDouble();
        }

        /** Where the line comes from. */
        private Vec3 from() {
            return position().add(0, 1.1, 0);
        }

        private Vec3 end(Vec3 along) {
            Vec3 from = from();
            return level().clip(new ClipContext(from, from.add(along.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        }

        private void smoulder(ServerLevel level, Vec3 along) {
            Vec3 from = from(), way = end(along).subtract(from);
            int n = (int) Math.ceil(way.length());
            for (int i = 1; i <= n; i++) {
                Vec3 at = from.add(way.scale((i - 0.5) / n));
                level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
            }
        }

        /** The stroke: everything on the line is struck once. */
        public void strike(ServerLevel level, Vec3 along) {
            Vec3 from = from(), to = end(along), way = to.subtract(from);
            int n = (int) Math.ceil(way.length() * 3);
            for (int i = 0; i <= n; i++) {
                Vec3 at = from.add(way.scale((double) i / n));
                // Tall and thin, as a blade would leave it.
                if (i % 3 == 0) level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.04, 0.5, 0.04, 0.01);
                if (i % 6 == 0) level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
            playSound(SoundEvents.BLAZE_SHOOT, 2, 0.6f);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6f, 0.5f);
            DamageSource by = damageSources().mobAttack(this);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(WIDE), e -> e != this && !(e instanceof Enemy && e != getTarget()) && canAttack(e))) {
                AABB box = e.getBoundingBox().inflate(WIDE);
                if (!box.contains(from) && box.clip(from, to).isEmpty()) continue;
                if (e.hurtServer(level, by, (float) getAttributeValue(Attributes.ATTACK_DAMAGE))) e.igniteForSeconds(5);
            }
        }

        private static final class Stroke extends Goal {
            private final WarBlaze blaze;
            private int at, rests;
            private Vec3 along = Vec3.ZERO;

            private Stroke(WarBlaze blaze) {
                this.blaze = blaze;
                setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            }

            @Override
            public boolean canUse() {
                LivingEntity t = blaze.getTarget();
                return t != null && t.isAlive() && blaze.canAttack(t);
            }

            @Override
            public boolean canContinueToUse() {
                // A stroke that's begun is finished.
                return at > 0 || canUse();
            }

            @Override
            public void start() {
                at = 0;
                rests = 20;
            }

            @Override
            public void stop() {
                at = 0;
                blaze.act(REST);
            }

            @Override
            public boolean requiresUpdateEveryTick() {
                return true;
            }

            @Override
            public void tick() {
                ServerLevel level = getServerLevel(blaze);
                LivingEntity t = blaze.getTarget();
                if (at == 0) {
                    if (t == null) return;
                    boolean sees = blaze.getSensing().hasLineOfSight(t);
                    double d = blaze.distanceTo(t);
                    blaze.getLookControl().setLookAt(t, 20, 20);
                    if (!sees || d > REACH * 0.7) blaze.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), 1);
                    if (--rests > 0 || !sees || d > REACH * 0.85) return;
                    blaze.act(WIND);
                    blaze.playSound(SoundEvents.BLAZE_AMBIENT, 2, 0.5f);
                }
                at++;
                if (at <= AIMS && t != null) along = t.getBoundingBox().getCenter().subtract(blaze.from()).normalize();
                // Faces down its line, and stays facing it.
                blaze.getLookControl().setLookAt(blaze.from().add(along.scale(8)));
                blaze.setDeltaMovement(blaze.getDeltaMovement().multiply(0.6, 0.6, 0.6));
                if (at > AIMS && at < FALLS && at % 2 == 0) blaze.smoulder(level, along);
                if (at == FALLS) {
                    blaze.act(STRIKE);
                    blaze.strike(level, along);
                }
                if (at < ENDS) return;
                at = 0;
                rests = WAITS + blaze.getRandom().nextInt(20);
                blaze.act(REST);
            }
        }
    }

    /** It spits as a ghast does. Where that lands, the air goes up for a while, and takes up whoever's there. */
    public static class WarGhast extends Ghast implements Acting {
        private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(WarGhast.class, EntityDataSerializers.INT);
        /** When it spits, in ticks from its starting to, and when it's done. */
        public static final int SPITS = 24, ENDS = 44;
        private static final int WAITS = 30;

        private int since;

        public WarGhast(EntityType<? extends Ghast> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            // Of its own goals only the spitting asks for neither legs nor eyes.
            goalSelector.removeAllGoals(g -> g.getFlags().isEmpty());
            goalSelector.addGoal(7, new Spit(this));
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(ACT, REST);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (ACT.equals(key)) since = tickCount;
        }

        @Override
        public int act() {
            return entityData.get(ACT);
        }

        @Override
        public int since() {
            return since;
        }

        @Override
        public int dies() {
            return 48;
        }

        private void act(int what) {
            entityData.set(ACT, what);
            setCharging(what == WIND);
        }

        public void spit(ServerLevel level, Vec3 at) {
            Vec3 look = getViewVector(1), from = new Vec3(getX() + look.x * 2.4, getY() + 1, getZ() + look.z * 2.4);
            LargeFireball fire = new LargeFireball(level, this, at.subtract(from).normalize(), getExplosionPower()) {
                @Override
                protected void onHit(HitResult hit) {
                    super.onHit(hit);
                    if (level() instanceof ServerLevel l) RisingAir.at(l, hit.getLocation());
                }
            };
            fire.setPos(from);
            level.addFreshEntity(fire);
            if (!isSilent()) level.levelEvent(null, 1016, blockPosition(), 0);
        }

        private static final class Spit extends Goal {
            private final WarGhast ghast;
            private int at, rests;

            private Spit(WarGhast ghast) {
                this.ghast = ghast;
            }

            @Override
            public boolean canUse() {
                return ghast.getTarget() != null;
            }

            @Override
            public void start() {
                at = 0;
                rests = 10;
            }

            @Override
            public void stop() {
                at = 0;
                ghast.act(REST);
            }

            @Override
            public boolean requiresUpdateEveryTick() {
                return true;
            }

            @Override
            public void tick() {
                LivingEntity t = ghast.getTarget();
                if (t == null) return;
                boolean sees = t.distanceToSqr(ghast) < 64 * 64 && ghast.hasLineOfSight(t);
                if (at == 0) {
                    if (--rests > 0 || !sees) return;
                    ghast.act(WIND);
                    if (!ghast.isSilent()) ghast.level().levelEvent(null, 1015, ghast.blockPosition(), 0);
                }
                at++;
                if (at == SPITS) {
                    if (sees) ghast.spit(getServerLevel(ghast), t.getBoundingBox().getCenter());
                    ghast.act(STRIKE);
                }
                if (at < ENDS) return;
                at = 0;
                rests = WAITS;
                ghast.act(REST);
            }
        }
    }

    /** A column of hot air that lasts ten seconds. It lifts as the floor's own does, and harms nobody. */
    public static class RisingAir extends Entity {
        public static final double WIDE = 2.5, TALL = 24;
        /** It sinks over its last three seconds, and lets down whoever it's holding. */
        private static final int LASTS = 200, SINKS = 60;

        public RisingAir(EntityType<? extends RisingAir> type, Level level) {
            super(type, level);
            noPhysics = true;
        }

        static void at(ServerLevel level, Vec3 at) {
            RisingAir air = AIR.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (air == null) return;
            air.setPos(at);
            level.addFreshEntity(air);
        }

        private double tall() {
            return TALL * Math.clamp((LASTS - tickCount) / (double) SINKS, 0, 1);
        }

        /** Whether it has hold of something. */
        public boolean lifts(Entity e) {
            double up = e.getY() - getY();
            return up > -3 && up < tall() && Math.hypot(e.getX() - getX(), e.getZ() - getZ()) < WIDE && !e.isSpectator();
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level)) {
                drift();
                return;
            }
            if (tickCount > LASTS) {
                discard();
                return;
            }
            if (tickCount == 1 || tickCount % 40 == 0) playSound(SoundEvents.FIRE_AMBIENT, 2, 0.5f);
            for (Entity e : level.getEntities(this, new AABB(getX() - WIDE, getY() - 3, getZ() - WIDE, getX() + WIDE, getY() + TALL, getZ() + WIDE), e -> e instanceof LivingEntity && !(e instanceof Ghast) || e instanceof ItemEntity)) {
                if (!lifts(e)) continue;
                // A player's own game moves them (GevurahSky).
                if (!(e instanceof Player)) Gevurah.lift(e);
                e.resetFallDistance();
            }
        }

        private void drift() {
            for (int i = 0; i < 5; i++) {
                double a = random.nextDouble() * Math.TAU, r = Math.sqrt(random.nextDouble()) * WIDE, h = random.nextDouble() * random.nextDouble() * tall();
                level().addParticle(i == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : random.nextInt(3) == 0 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, getX() + Math.cos(a) * r, getY() + h, getZ() + Math.sin(a) * r, 0, i == 0 ? 0.25 : 0.38, 0);
            }
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {}

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            return false;
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {}

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {}
    }
}
