package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Yesod's own creatures. Nearly all of them go by the Moon. */
public final class YesodMobs {
    private YesodMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Crab>> CRAB = type("hermit_crab", Crab::new, MobCategory.MISC, 0.98f, 1.1f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Hare>> HARE = type("moon_hare", Hare::new, MobCategory.MONSTER, 0.7f, 1.1f, 0.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<Selenite>> SELENITE = type("selenite", Selenite::new, MobCategory.MONSTER, 0.7f, 2.5f, 2.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<Eel>> EEL = type("tide_eel", Eel::new, MobCategory.MISC, 0.8f, 0.6f, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Mare>> MARE = type("mare", Mare::new, MobCategory.MONSTER, 0.8f, 1.1f, 0.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<Pale>> ENDERMAN = type("pale_enderman", Pale::new, MobCategory.MONSTER, 0.6f, 2.9f, 2.55f);

    static {
        for (var t : List.of(CRAB, HARE, SELENITE, EEL, MARE, ENDERMAN)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(t.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, MobCategory kind, float w, float h, float eye) {
        return TYPES.register(id, key -> {
            var b = EntityType.Builder.of(make, kind).sized(w, h).eyeHeight(eye).clientTrackingRange(8);
            return (kind == MobCategory.MONSTER ? b.notInPeaceful() : b).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(YesodMobs::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(CRAB.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 12).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
        event.put(HARE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.ATTACK_KNOCKBACK, 1.6).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.STEP_HEIGHT, 1).add(Attributes.JUMP_STRENGTH, 0.6).add(Attributes.SAFE_FALL_DISTANCE, 12).add(Attributes.FOLLOW_RANGE, 28).build());
        event.put(SELENITE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.ARMOR, 8).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.STEP_HEIGHT, 1.2).add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
        event.put(EEL.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 3).build());
        event.put(MARE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(ENDERMAN.get(), Enderman.createAttributes().add(Attributes.MAX_HEALTH, 46).build());
    }

    /** Puts something on the ground there, going by the Moon, or in the country of the ivory gate by nothing of the kind. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room) {
        int phase = Moon.phase(Yesod.time(level)), k = r.nextInt(100);
        if (at.getY() < Moon.tide(Yesod.time(level)) + 1) return false;
        if (Yesod.ivory(level, at)) {
            for (int i = 0, n = Math.min(room, 1 + r.nextInt(3)); i < n; i++) (k < 86 ? EntityTypes.HUSK : MARE.get()).spawn(level, at, EntitySpawnReason.NATURAL);
            return true;
        }
        BlockState on = level.getBlockState(at.below());
        boolean moon = on.is(AbyssBlocks.MOONSTONE.get()), dark = on.is(AbyssBlocks.SHADOWSTONE.get());
        if ((moon || dark) && r.nextInt(14) == 0) return NetzachMobs.Mimic.lump(level, at, on.getBlock().defaultBlockState());
        if ((moon || dark) && r.nextInt(12) == 0) {
            var s = EntityTypes.SHULKER.spawn(level, at, EntitySpawnReason.NATURAL);
            if (s != null) s.setComponent(net.minecraft.core.component.DataComponents.SHULKER_COLOR, dark ? net.minecraft.world.item.DyeColor.BLACK : net.minecraft.world.item.DyeColor.WHITE);
            return s != null;
        }
        boolean bright = phase == Moon.FULL || phase == 1 || phase == 7;
        if (k < (bright ? 66 : 26)) {
            for (int i = 0, n = Math.min(room, bright ? 3 + r.nextInt(2) : 1); i < n; i++) HARE.get().spawn(level, at, EntitySpawnReason.NATURAL);
            return true;
        }
        if (!bright && k < 72) {
            for (int i = 0, n = Math.min(room, phase == Moon.NEW ? 2 : 1); i < n; i++) SELENITE.get().spawn(level, at, EntitySpawnReason.NATURAL);
            return true;
        }
        return ENDERMAN.get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
    }

    private static int phase(Entity e) {
        return Yesod.here(e.level(), e.blockPosition()) ? Moon.phase(Yesod.time(e.level())) : Moon.HALF;
    }

    // ---- Hermit crabs ----

    /**
     * A real stone until the phase turns. Then it gets up and goes where the rest of its colony is going, over the ground a block at a time,
     * and where the ground stops it draws itself in and is a stone again, with the next one walking over its back.
     */
    public static class Crab extends Monster {
        private static final EntityDataAccessor<Boolean> MARCHING = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
        private static final double PACE = 0.11;
        private static final int FARTHEST = 45;
        private Direction way = Direction.NORTH;
        private @Nullable BlockPos under;
        private int gone, wait;

        public Crab(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        /** Gets one up out of its place, which goes back to being what the land there is. */
        public static @Nullable Crab rise(ServerLevel level, BlockPos shell, Direction way, int wait) {
            Crab c = CRAB.get().create(level, EntitySpawnReason.TRIGGERED);
            if (c == null) return null;
            level.setBlock(shell, Yesod.land(level, shell), 3);
            // Out of the ground it climbs up; off the ground it's already there.
            boolean sunk = !level.getBlockState(shell).isAir();
            c.under = sunk ? shell : shell.below();
            c.way = way;
            c.wait = wait;
            c.snapTo(shell.getX() + 0.5, shell.getY() + (sunk ? 1 : 0), shell.getZ() + 0.5, way.toYRot(), 0);
            c.yBodyRot = c.yHeadRot = way.toYRot();
            c.entityData.set(MARCHING, true);
            level.addFreshEntity(c);
            c.playSound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 0.7f, 0.7f);
            return c;
        }

        /** Somebody has broken into one. */
        public static void broken(ServerLevel level, BlockPos shell, Player by) {
            Crab c = CRAB.get().create(level, EntitySpawnReason.TRIGGERED);
            if (c == null) return;
            c.snapTo(shell.getX() + 0.5, shell.getY(), shell.getZ() + 0.5, by.getYRot() + 180, 0);
            level.addFreshEntity(c);
            c.setTarget(by);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(MARCHING, false);
        }

        public boolean marching() {
            return entityData.get(MARCHING);
        }

        @Override
        public boolean isNoGravity() {
            return marching() || super.isNoGravity();
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(3, new MeleeAttackGoal(this, 1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || marching();
        }

        @Override
        public boolean canBeCollidedWith(@Nullable Entity by) {
            return marching() && isAlive();
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level) || !isAlive()) return;
            if (marching()) march(level);
            else if (getTarget() == null && tickCount > 200 && onGround()) settle(level, blockPosition());
        }

        private void march(ServerLevel level) {
            setDeltaMovement(Vec3.ZERO);
            if (wait > 0) {
                wait--;
                return;
            }
            if (under == null) {
                entityData.set(MARCHING, false);
                return;
            }
            Vec3 to = new Vec3(under.getX() + 0.5, under.getY() + 1, under.getZ() + 0.5), left = to.subtract(position());
            if (left.length() > PACE) {
                Vec3 at = position().add(left.normalize().scale(PACE));
                setPos(at.x, at.y, at.z);
                if (tickCount % 7 == 0) playSound(SoundEvents.SPIDER_STEP, 0.25f, 0.6f);
                return;
            }
            setPos(to.x, to.y, to.z);
            BlockPos next = under.relative(way);
            if (++gone > FARTHEST) {
                settle(level, under.above());
                return;
            }
            for (int up : new int[] {0, 1, -1}) if (stands(level, next.above(up)) && !stands(level, next.above(up + 1))) {
                under = next.above(up);
                return;
            }
            if (stands(level, next)) {
                // A wall.
                settle(level, under.above());
                return;
            }
            // Nothing there: be something there.
            settle(level, next);
        }

        private static boolean stands(ServerLevel level, BlockPos pos) {
            return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
        }

        private void settle(ServerLevel level, BlockPos at) {
            if (stands(level, at) || !level.getEntitiesOfClass(LivingEntity.class, new AABB(at), e -> e != this).isEmpty()) {
                wait = 20;
                if (gone > FARTHEST + 5) entityData.set(MARCHING, false);
                return;
            }
            level.setBlock(at, AbyssBlocks.HERMIT_CRAB_SHELL.get().defaultBlockState(), 3);
            level.playSound(null, at, SoundEvents.DRIPSTONE_BLOCK_PLACE, getSoundSource(), 0.8f, 0.6f);
            discard();
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean hurt = super.hurtServer(level, source, damage);
            if (hurt) entityData.set(MARCHING, false);
            return hurt;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.TURTLE_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.TURTLE_DEATH;
        }

        @Override
        protected @Nullable SoundEvent getAmbientSound() {
            return null;
        }
    }

    // ---- Moon hares ----

    /** Shy while the Moon is new. When it's full they come at you together and kick. */
    public static class Hare extends Monster {
        public Hare(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        private boolean wild() {
            int p = phase(this);
            return p == Moon.FULL || p == 1 || p == 7;
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 12, 1, 1.35) {
                @Override
                public boolean canUse() {
                    return !wild() && Hare.this.getTarget() == null && super.canUse();
                }
            });
            goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.5f));
            goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, l) -> wild()));
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            // It never simply walks.
            if (onGround() && !getNavigation().isDone() && tickCount % 9 == 0) {
                Vec3 v = getDeltaMovement(), f = Vec3.directionFromRotation(0, getYRot()).scale(0.18);
                setDeltaMovement(v.x + f.x, 0.42, v.z + f.z);
            }
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.RABBIT_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.RABBIT_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.RABBIT_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.75f;
        }
    }

    // ---- Selenites ----

    /** They live in the Moon's stone, and come out when it's gone. When it comes back they go back in, and are no trouble to anyone. */
    public static class Selenite extends Monster {
        public Selenite(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(3, new MeleeAttackGoal(this, 1, true));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            int p = phase(this);
            if (p != Moon.FULL && p != 1 && p != 7 || tickCount % 10 != 0 || !onGround() || getRandom().nextInt(6) != 0) return;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.MOONSTONE.get().defaultBlockState()), getX(), getY() + 1.1, getZ(), 60, 0.3, 0.9, 0.3, 0.02);
            playSound(SoundEvents.CALCITE_PLACE, 1.2f, 0.6f);
            discard();
        }

        /** What it hits goes a long way, and there's often nothing there. */
        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && target instanceof LivingEntity l) {
                l.knockback(0.9, getX() - l.getX(), getZ() - l.getZ(), level.damageSources().mobAttack(this), 0);
                playSound(SoundEvents.CALCITE_HIT, 1.5f, 0.5f);
            }
            return hit;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.AMETHYST_BLOCK_CHIME;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.CALCITE_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.CALCITE_BREAK;
        }

        @Override
        public float getVoicePitch() {
            return 0.5f;
        }
    }

    // ---- Tide eels ----

    /** Long, black, and only under the tide. They come to whoever stays down there, and nobody's seen one start. */
    public static class Eel extends Mob {
        private int alone, bit;

        public Eel(EntityType<? extends Mob> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean isNoGravity() {
            return true;
        }

        private double top() {
            return Yesod.here(level(), blockPosition()) ? Moon.tide(Yesod.time(level())) - 1.2 : 1e6;
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            Player prey = level.getNearestPlayer(this, 40);
            boolean on = prey != null && AbyssRules.canHurt(prey) && (Yesod.under(prey) > 0 || !Yesod.here(level, blockPosition()));
            if (!on && ++alone > 300 && Yesod.here(level, blockPosition())) {
                discard();
                return;
            }
            if (bit > 0) bit--;
            Vec3 to;
            double t = tickCount * 0.035 + getId() * 1.7;
            if (on) {
                alone = 0;
                Vec3 c = prey.getBoundingBox().getCenter();
                // Round and round, and in, and away again.
                to = bit > 0 || (tickCount / 60 + getId()) % 3 != 0 ? c.add(Math.cos(t) * 6, Math.sin(t * 1.7) * 2.5, Math.sin(t) * 6) : c;
                if (bit == 0 && getBoundingBox().inflate(0.4).intersects(prey.getBoundingBox())) {
                    prey.hurtServer(level, level.damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                    playSound(SoundEvents.PHANTOM_BITE, 1, 0.7f);
                    bit = 50;
                }
            } else to = position().add(Math.cos(t) * 5, Math.sin(t) * 0.6, Math.sin(t) * 5);
            to = new Vec3(to.x, Math.min(to.y, top()), to.z);
            Vec3 v = getDeltaMovement().scale(0.86).add(to.subtract(position()).normalize().scale(0.055));
            setDeltaMovement(v);
            setYRot((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90);
            setXRot((float) -(Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
            yBodyRot = yHeadRot = getYRot();
        }

        @Override
        public void travel(Vec3 input) {
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        }

        @Override
        public boolean causeFallDamage(double distance, float by, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.GUARDIAN_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.GUARDIAN_DEATH;
        }
    }

    // ---- The mare ----

    /** What sits on a sleeper's chest. It has some of what you'd learnt, and it means to keep it. */
    public static class Mare extends Monster {
        private int took;

        public Mare(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        public static void on(ServerLevel level, Player p) {
            Mare m = MARE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (m == null) return;
            Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
            Vec3 at = p.position().add(f.x * 1.1, 0.1, f.z * 1.1);
            m.snapTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
            if (!level.noCollision(m)) m.snapTo(p.getX(), p.getY(), p.getZ(), p.getYRot() + 180, 0);
            m.took = Math.min(p.totalExperience, 20 + p.experienceLevel * 12);
            p.giveExperiencePoints(-m.took);
            m.setPersistenceRequired();
            level.addFreshEntity(m);
            m.setTarget(p);
            m.playSound(SoundEvents.VEX_CHARGE, 1.2f, 0.5f);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4f));
            goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void die(DamageSource source) {
            super.die(source);
            if (took > 0 && level() instanceof ServerLevel level) ExperienceOrb.award(level, position(), took);
            took = 0;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {
            super.addAdditionalSaveData(output);
            output.putInt("took", took);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput input) {
            super.readAdditionalSaveData(input);
            took = input.getIntOr("took", 0);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.VEX_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.VEX_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.VEX_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.45f;
        }
    }

    /** An enderman with the colour the Moon has. */
    public static class Pale extends Enderman {
        public Pale(EntityType<? extends Enderman> type, Level level) {
            super(type, level);
        }
    }
}
