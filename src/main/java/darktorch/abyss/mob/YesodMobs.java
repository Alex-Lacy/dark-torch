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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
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

    public static final DeferredHolder<EntityType<?>, EntityType<Crab>> CRAB = type("hermit_crab", Crab::new, MobCategory.MISC, 0.98f, 1.44f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Hare>> HARE = type("moon_hare", Hare::new, MobCategory.MONSTER, 0.7f, 1.6f, 1.35f);
    public static final DeferredHolder<EntityType<?>, EntityType<Selenite>> SELENITE = type("selenite", Selenite::new, MobCategory.MONSTER, 1.2f, 1.5f, 1.1f);
    /** The ivory gate's copies of two of the High's own. */
    public static final DeferredHolder<EntityType<?>, EntityType<IvoryHare>> IVORY_HARE = type("ivory_hare", IvoryHare::new, MobCategory.MONSTER, 0.7f, 1.6f, 1.35f);
    public static final DeferredHolder<EntityType<?>, EntityType<IvorySelenite>> IVORY_SELENITE = type("ivory_selenite", IvorySelenite::new, MobCategory.MONSTER, 1.2f, 1.5f, 1.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<Eel>> EEL = type("tide_eel", Eel::new, MobCategory.MISC, 0.8f, 0.6f, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Mare>> MARE = type("mare", Mare::new, MobCategory.MONSTER, 1.1f, 2.6f, 2.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Pale>> ENDERMAN = type("pale_enderman", Pale::new, MobCategory.MONSTER, 0.6f, 2.9f, 2.55f);

    public static final DeferredHolder<EntityType<?>, EntityType<Dulcinea>> DULCINEA = type("dulcinea", Dulcinea::new, MobCategory.MISC, 0.7f, 1.95f, 1.7f);

    static {
        for (var t : List.of(CRAB, HARE, SELENITE, IVORY_HARE, IVORY_SELENITE, EEL, MARE, ENDERMAN)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(t.get())));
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
        event.put(IVORY_HARE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.ATTACK_KNOCKBACK, 1.6).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 1).add(Attributes.JUMP_STRENGTH, 0.6).add(Attributes.SAFE_FALL_DISTANCE, 12).add(Attributes.FOLLOW_RANGE, 28).build());
        event.put(IVORY_SELENITE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.STEP_HEIGHT, 1.2).add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
        event.put(EEL.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 3).build());
        event.put(MARE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(DULCINEA.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(ENDERMAN.get(), Enderman.createAttributes().add(Attributes.MAX_HEALTH, 46).build());
    }

    /** Puts something on the ground there, going by the Moon, or in the country of the ivory gate by nothing of the kind. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room) {
        int phase = Moon.phase(Yesod.time(level)), k = r.nextInt(100);
        if (at.getY() < Moon.tide(Yesod.time(level)) + 1 || Yesod.camp(level, at)) return false;
        if (Yesod.ivory(level, at)) {
            EntityType<? extends Mob> made = k < 52 ? IVORY_HARE.get() : k < 86 ? IVORY_SELENITE.get() : MARE.get();
            for (int i = 0, n = Math.min(room, k < 52 ? 1 + r.nextInt(3) : 1); i < n; i++) made.spawn(level, at, EntitySpawnReason.NATURAL);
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
        // Selenites don't come like the rest. See Yesod.nests.
        if (!bright && k < 72) return false;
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
        /** What it's about: loose, still down among the stones, still a stone on top of them, getting up from either, on its way, or drawing itself in. */
        public enum Does { ROAMS, LIES_UNDER, LIES, CLIMBS, RISES, MARCHES, SETTLES }

        private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.INT);
        public static final int GETS_UP = 24;
        private static final double PACE = 0.11;
        private static final int FARTHEST = 45;
        private Direction way = Direction.NORTH;
        private @Nullable BlockPos under;
        private @Nullable BlockPos into;
        private int gone, wait, drawn;
        /** On the client, the tick it last pinched, and the tick it began what it's doing. */
        public int struck = -1000, since = -1000;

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
            c.wait = wait + GETS_UP;
            c.snapTo(shell.getX() + 0.5, shell.getY() + (sunk ? 1 : 0), shell.getZ() + 0.5, way.toYRot(), 0);
            c.yBodyRot = c.yHeadRot = way.toYRot();
            c.entityData.set(DOES, (sunk ? Does.LIES_UNDER : Does.LIES).ordinal());
            level.addFreshEntity(c);
            if (level.getRandom().nextInt(LINKED) == 0) c.putOn(level);
            return c;
        }

        /** One in so many has Yesod's Link of the Golden Chain round it, while nobody has that. */
        private static final int LINKED = 20;
        private static final String LINK = "golden_link_yesod", WEARS = "darktorch.linked";
        /** How near somebody has to be for a crab with something to lose to stay a stone. */
        private static final double SHY = 9;

        /** Puts the Link round its shell. It's only a Link once the crab is dead: until then nobody has it. */
        public boolean putOn(ServerLevel level) {
            var link = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(darktorch.DarkTorchMod.id(LINK)).orElse(null);
            if (link == null || darktorch.relic.RelicRegister.of(level).isOut(link)) return false;
            var tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("id", "minecraft:item_display");
            tag.store("item", net.minecraft.world.item.ItemStack.CODEC, new net.minecraft.world.item.ItemStack(link));
            tag.putString("item_display", "fixed");
            tag.store("Pos", Vec3.CODEC, position());
// Caught on top of the shell, and turned to whoever looks: the shell turns under it, so it can't have a front of its own.
            tag.putString("billboard", "vertical");
            tag.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(new org.joml.Vector3f(0, 0.2f, 0),
                    new org.joml.Quaternionf().rotationZ(0.35f), new org.joml.Vector3f(0.75f), new org.joml.Quaternionf()));
            Entity worn = EntityType.loadEntityRecursive(tag, level, new net.minecraft.world.entity.EntitySpawnRequest(EntitySpawnReason.TRIGGERED, false), e -> e);
            if (worn == null) return false;
            level.addFreshEntity(worn);
            worn.startRiding(this, true, false);
            addTag(WEARS);
            return true;
        }

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        public void remove(Entity.RemovalReason reason) {
            if (reason.shouldDestroy() && level() instanceof ServerLevel) for (Entity e : List.copyOf(getPassengers())) if (e instanceof net.minecraft.world.entity.Display) e.discard();
            super.remove(reason);
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            if (!removeTag(WEARS)) return;
            for (Entity e : List.copyOf(getPassengers())) if (e instanceof net.minecraft.world.entity.Display) e.discard();
            net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(darktorch.DarkTorchMod.id(LINK)).filter(i -> darktorch.relic.RelicRegister.of(level).claim(i))
                    .ifPresent(i -> spawnAtLocation(level, darktorch.relic.RelicRegister.of(level).again(i)));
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
            builder.define(DOES, 0);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
            super.onSyncedDataUpdated(data);
            if (data == DOES && level().isClientSide()) since = tickCount;
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else super.handleEntityEvent(id);
        }

        public Does does() {
            return Does.values()[entityData.get(DOES)];
        }

        private void set(Does does) {
            entityData.set(DOES, does.ordinal());
        }

        public boolean marching() {
            return does() != Does.ROAMS;
        }

        @Override
        public boolean isNoGravity() {
            return marching() || super.isNoGravity();
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new Strike(this, 1.4, 1.9, 5, 15, 8, SoundEvents.SPIDER_STEP, 0.5f));
            goalSelector.addGoal(3, new Strike.Chase(this, 1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || marching();
        }

        @Override
        public boolean canBeCollidedWith(@Nullable Entity by) {
            return marching() && does() != Does.LIES_UNDER && isAlive();
        }

        @Override
        public boolean isPickable() {
            return does() != Does.LIES_UNDER && super.isPickable();
        }

        @Override
        public boolean isPushable() {
            return !marching() && super.isPushable();
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level) || !isAlive()) return;
            setAggressive(getTarget() != null);
            if (marching()) march(level);
            else if (getTarget() == null && tickCount > 200 && onGround()) settle(level, blockPosition());
        }

        private void march(ServerLevel level) {
            setDeltaMovement(Vec3.ZERO);
            if (wait > 0) {
                // It won't come out while anybody's standing there.
                if (wait == GETS_UP && entityTags().contains(WEARS) && level.hasNearbyAlivePlayer(getX(), getY(), getZ(), SHY)) return;
                if (wait-- == GETS_UP) {
                    set(does() == Does.LIES_UNDER ? Does.CLIMBS : Does.RISES);
                    playSound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 0.7f, 0.7f);
                }
                return;
            }
            if (into != null) {
                draw(level, into);
                return;
            }
            if (under == null) {
                set(Does.ROAMS);
                return;
            }
            if (does() != Does.MARCHES) set(Does.MARCHES);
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
                // Two on one spot could neither of them settle there.
                if (!level.getEntitiesOfClass(Crab.class, new AABB(next.above(up + 1)).deflate(0.01), e -> e != this).isEmpty()) {
                    wait = 10;
                    return;
                }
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

        private boolean taken(ServerLevel level, BlockPos at) {
            return stands(level, at) || !level.getEntitiesOfClass(LivingEntity.class, new AABB(at).deflate(0.01), e -> e != this).isEmpty();
        }

        private void settle(ServerLevel level, BlockPos at) {
            if (taken(level, at)) {
                wait = 20;
                if (gone > FARTHEST + 5) set(Does.ROAMS);
                return;
            }
            into = at;
            drawn = 0;
            set(Does.SETTLES);
        }

        /** Out over the edge if that's where it's going, then down, with its legs in under it. */
        private void draw(ServerLevel level, BlockPos at) {
            Vec3 to = Vec3.atBottomCenterOf(at), left = to.subtract(position()), flat = new Vec3(left.x, 0, left.z);
            if (flat.length() > 0.01) left = flat;
            if (left.length() > PACE) setPos(position().add(left.normalize().scale(PACE)));
            else setPos(position().add(left));
            if (++drawn < GETS_UP || position().distanceToSqr(to) > 1e-4 && drawn < 60) return;
            into = null;
            if (taken(level, at)) {
                under = at.below();
                set(Does.MARCHES);
                wait = 20;
                return;
            }
            level.setBlock(at, AbyssBlocks.HERMIT_CRAB_SHELL.get().defaultBlockState(), 3);
            level.playSound(null, at, SoundEvents.DRIPSTONE_BLOCK_PLACE, getSoundSource(), 0.8f, 0.6f);
            discard();
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            boolean hurt = super.hurtServer(level, source, damage);
            if (hurt) {
                into = null;
                set(Does.ROAMS);
            }
            return hurt;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.HERMIT_CRAB_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.HERMIT_CRAB_DEATH.get();
        }

        @Override
        protected @Nullable SoundEvent getAmbientSound() {
            return null;
        }
    }

    // ---- Moon hares ----

    /** Shy while the Moon is new. When it's full they come at you together and kick. */
    public static class Hare extends Monster {
        /** On the client, the tick it last kicked, and the tick it last left the ground. */
        public int struck = -1000, left = -1000;
        private boolean stood = true;

        public Hare(EntityType<? extends Monster> type, Level level) {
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
        public void tick() {
            super.tick();
            if (stood && !onGround()) left = tickCount;
            stood = onGround();
        }

        /** How many ticks after its kick is seen to land it's felt. */
        int late() {
            return 0;
        }

        public boolean wild() {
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
            goalSelector.addGoal(2, new Strike(this, 1.6, 2.1, 8, 19, 8, Voices.MOON_HARE_STRIKE.get(), 0.6f).late(late()));
            goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.5f));
            goalSelector.addGoal(4, new Strike.Chase(this, 1.15, false));
            goalSelector.addGoal(5, new AtWell(this));
            goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, l) -> wild() && !Yesod.camp(l, e.blockPosition())));
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            // Nor after anyone who has got to a camp, unless they hit it first.
            if (tickCount % 20 == 0 && getTarget() != null && getTarget() != getLastHurtByMob() && Yesod.camp(level, getTarget().blockPosition())) setTarget(null);
            setAggressive(getTarget() != null);
            // It never simply walks.
            if (onGround() && !getNavigation().isDone() && tickCount % 9 == 0) {
                Vec3 v = getDeltaMovement(), f = Vec3.directionFromRotation(0, getYRot()).scale(0.18);
                setDeltaMovement(v.x + f.x, 0.42, v.z + f.z);
            }
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return Voices.MOON_HARE_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.MOON_HARE_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.MOON_HARE_DEATH.get();
        }

        @Override
        public float getVoicePitch() {
            return 0.75f;
        }
    }

    /** Moon hares go to a well while it's open and sit round it, and are off as soon as it's about to go. */
    private static final class AtWell extends net.minecraft.world.entity.ai.goal.Goal {
        private static final double REACH = 56, RING = 6;
        private final Hare hare;
        private Vec3 to;
        private boolean off;

        AtWell(Hare hare) {
            this.hare = hare;
            setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (hare.getTarget() != null || (hare.tickCount + hare.getId()) % 20 != 0 || !(hare.level() instanceof ServerLevel level)) return false;
            darktorch.abyss.Wells.Near w = darktorch.abyss.Wells.near(level, hare, REACH);
            if (w == null) return false;
            Vec3 mid = Vec3.atBottomCenterOf(w.at().above()), out = hare.position().subtract(mid).multiply(1, 0, 1);
            double far = out.horizontalDistance(), a = Math.atan2(out.z, out.x) + (hare.getRandom().nextDouble() - 0.5) * 0.8;
            off = w.state() != Moon.State.SOLID;
            // Already sitting there, or already gone: now and then it shifts round a little.
            if (off ? w.state() != Moon.State.GOING || far > 24 : far < RING + 4 && hare.getRandom().nextInt(8) != 0) return false;
            double r = off ? far + 18 : RING + hare.getRandom().nextDouble() * 2;
            to = mid.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            return true;
        }

        @Override
        public void start() {
            hare.getNavigation().moveTo(to.x, to.y, to.z, off ? 1.5 : 0.95);
        }

        @Override
        public boolean canContinueToUse() {
            return hare.getTarget() == null && !hare.getNavigation().isDone();
        }
    }

    // ---- Selenites ----

    /** They live in the Moon's stone, and come out when it's gone. When it comes back they go back in, and are no trouble to anyone. */
    public static class Selenite extends Monster {
        private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(Selenite.class, EntityDataSerializers.INT);
        public static final int OUT = 36;

        public enum Does { ROAMS, EMERGES, RETURNS }

        /** On the client, the tick it last struck, and the tick it began to come out or go in. */
        public int struck = -1000, since = -1000;
        private int moving;

        public Selenite(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(DOES, 0);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
            super.onSyncedDataUpdated(data);
            if (data == DOES && level().isClientSide()) since = tickCount;
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else super.handleEntityEvent(id);
        }

        public Does does() {
            return Does.values()[entityData.get(DOES)];
        }

        private void set(Does does) {
            entityData.set(DOES, does.ordinal());
            moving = 0;
        }

        /** How many ticks after its blow is seen to land it's felt. */
        int late() {
            return 0;
        }

        /** Whether the full Moon sends it back into the stone. */
        boolean minds() {
            return true;
        }

        /** Whatever puts it there, it comes up out of the stone. */
        @Override
        public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
            set(Does.EMERGES);
            return super.finalizeSpawn(level, difficulty, reason, group);
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || does() != Does.ROAMS;
        }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel level) || does() == Does.ROAMS || !isAlive()) return;
            if (moving % 4 == 0 && (does() == Does.EMERGES ? moving < 20 : moving > 16)) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.MOONSTONE.get().defaultBlockState()), getX(), getY() + 0.1, getZ(), 12, 0.3, 0.05, 0.3, 0.05);
                playSound(SoundEvents.CALCITE_BREAK, 0.8f, 0.6f);
            }
            if (++moving < OUT) return;
            if (does() == Does.RETURNS) {
                playSound(SoundEvents.CALCITE_PLACE, 1.2f, 0.6f);
                discard();
            } else set(Does.ROAMS);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new Strike(this, 2, 2.5, 7, 20, 8, SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f).late(late()));
            goalSelector.addGoal(3, new Strike.Chase(this, 1, true));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep(ServerLevel level) {
            super.customServerAiStep(level);
            setAggressive(getTarget() != null);
            if (!minds()) return;
            int p = phase(this);
            if (p != Moon.FULL && p != 7 && (p != 1 || Moon.left(Yesod.time(level)) < Moon.TURNING * 2) || tickCount % 10 != 0 || !onGround() || getRandom().nextInt(6) != 0) return;
            set(Does.RETURNS);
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

    // ---- The ivory gate's copies ----

    /** The kick goes past, and there's time to think it missed. */
    private static final int BEAT = 10;

    /** A moon hare that isn't one. It's wild whatever the Moon does, it has no shadow, and its kick is felt a beat after it's seen. */
    public static class IvoryHare extends Hare {
        public IvoryHare(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        int late() {
            return BEAT;
        }

        @Override
        public boolean wild() {
            return true;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.CALCITE_STEP;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.CALCITE_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.CALCITE_BREAK;
        }
    }

    /** A Selenite that isn't one. No Moon sends it back. */
    public static class IvorySelenite extends Selenite {
        public IvorySelenite(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        int late() {
            return BEAT;
        }

        @Override
        boolean minds() {
            return false;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.CALCITE_STEP;
        }
    }

    // ---- Tide eels ----

    /** Long, silver, and only under the tide. They come to whoever stays down there, and nobody's seen one start. */
    public static class Eel extends Mob {
        /** How far its mouth is in front of the middle of it, and how long after it opens that it shuts. */
        private static final double MOUTH = 1.6;
        private static final int BITES = 7;
        private int alone, bit, opening, leaping;
        /** How long a leap takes to come to where someone will be, and how fast it falls back. */
        private static final int LEAP = 14;
        private static final double FALLS = 0.05;
        private static final byte LEAPS = 91;
        /** On the client, the ticks it last struck and leapt. */
        public int struck = -1000, leapt = -1000;

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else if (id == LEAPS) leapt = tickCount;
            else super.handleEntityEvent(id);
        }

        /** Out of the water at someone going low over it. */
        private boolean leaps(ServerLevel level, Player prey) {
            double over = prey.getY() - top();
            if (leaping > 0 || bit > 0 || over < 0 || over > 8 || prey.onGround() || getY() < top() - 4) return false;
            Vec3 v = prey.getBoundingBox().getCenter().add(prey.getKnownMovement().scale(LEAP)).subtract(position()).scale(1.0 / LEAP).add(0, FALLS * LEAP / 2, 0);
            if (v.lengthSqr() > 1.44) return false;
            setDeltaMovement(v);
            leaping = 60;
            level.broadcastEntityEvent(this, LEAPS);
            playSound(Voices.TIDE_EEL_LEAP.get(), 1.5f, 0.6f);
            level.sendParticles(ParticleTypes.CLOUD, getX(), top() + 1, getZ(), 14, 0.5, 0.1, 0.5, 0.05);
            return true;
        }

        private void inTheAir(ServerLevel level, @Nullable Player prey) {
            setDeltaMovement(getDeltaMovement().add(0, -FALLS, 0));
            if (bit == 0 && prey != null && reaches(prey, 1.2)) {
                bit = 50;
                playSound(Voices.TIDE_EEL_STRIKE.get(), 1, 0.7f);
                prey.hurtServer(level, level.damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 2);
            }
            if (--leaping == 0 || getY() < top() - 1 && getDeltaMovement().y < 0) {
                leaping = 0;
                bit = Math.max(bit, 40);
            }
        }

        private void point(Vec3 v) {
            setYRot((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90);
            setXRot((float) -(Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
            yBodyRot = yHeadRot = getYRot();
        }

        /** Whether that's within so far of its mouth. */
        private boolean reaches(Entity prey, double far) {
            return prey.getBoundingBox().distanceToSqr(getBoundingBox().getCenter().add(Vec3.directionFromRotation(getXRot(), getYRot()).scale(MOUTH))) < far * far;
        }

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
            setAggressive(prey != null && AbyssRules.canHurt(prey));
            if (leaping > 0 || prey != null && AbyssRules.canHurt(prey) && Yesod.here(level, blockPosition()) && leaps(level, prey)) {
                inTheAir(level, prey);
                point(getDeltaMovement());
                return;
            }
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
                to = bit > 0 && opening == 0 || opening == 0 && (tickCount / 60 + getId()) % 3 != 0 ? c.add(Math.cos(t) * 6, Math.sin(t * 1.7) * 2.5, Math.sin(t) * 6) : c;
                if (bit == 0 && reaches(prey, 1.4)) {
                    level.broadcastEntityEvent(this, Strike.EVENT);
                    opening = BITES;
                    bit = 50;
                }
                if (opening > 0 && --opening == 0) {
                    playSound(Voices.TIDE_EEL_STRIKE.get(), 1, 0.7f);
                    if (reaches(prey, 1)) prey.hurtServer(level, level.damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                }
            } else to = position().add(Math.cos(t) * 5, Math.sin(t) * 0.6, Math.sin(t) * 5);
            to = new Vec3(to.x, Math.min(to.y, top()), to.z);
            Vec3 v = getDeltaMovement().scale(0.86).add(to.subtract(position()).normalize().scale(0.055));
            setDeltaMovement(v);
            point(v);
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
            return Voices.TIDE_EEL_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.TIDE_EEL_DEATH.get();
        }
    }

    // ---- The mare ----

    /** What sits on a sleeper's chest. It has some of what you'd learnt, and it means to keep it. */
    public static class Mare extends Monster {
        /** How long it takes to get off whoever it was on. */
        public static final int OFF = 28;
        private static final EntityDataAccessor<Boolean> SITS = SynchedEntityData.defineId(Mare.class, EntityDataSerializers.BOOLEAN);
        private int took;
        /** On the client, the tick it last struck, and the tick it was first seen. */
        public int struck = -1000;

        @Override
        protected BodyRotationControl createBodyControl() {
            return SquareOn.whenTurning(this);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(SITS, false);
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == Strike.EVENT) struck = tickCount;
            else super.handleEntityEvent(id);
        }

        /** Whether it's still getting off them. */
        public boolean sits() {
            return entityData.get(SITS);
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || sits();
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide()) return;
            if (sits() && tickCount >= OFF) entityData.set(SITS, false);
            setAggressive(getTarget() != null);
        }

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
            m.entityData.set(SITS, true);
            m.setPersistenceRequired();
            level.addFreshEntity(m);
            m.setTarget(p);
            m.playSound(Voices.MARE_STRIKE.get(), 1.2f, 0.5f);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new Strike(this, 2.2, 2.7, 9, 24, 6, Voices.MARE_STRIKE.get(), 0.4f));
            goalSelector.addGoal(3, new Strike.Chase(this, 1.1, false));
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
            return Voices.MARE_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.MARE_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.MARE_DEATH.get();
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

        /** Never onto ground that's about to go, or that isn't there. */
        @Override
        public boolean teleport(double x, double y, double z) {
            BlockPos.MutableBlockPos at = BlockPos.containing(x, y, z).mutable();
            while (at.getY() > level().getMinY() && level().getBlockState(at).getCollisionShape(level(), at).isEmpty()) at.move(0, -1, 0);
            BlockState on = level().getBlockState(at);
            return !(on.getBlock() instanceof darktorch.abyss.MoonBlock b && b.state(on, level(), at) != Moon.State.SOLID) && super.teleport(x, y, z);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return isCreepy() ? Voices.PALE_ENDERMAN_SCREAM.get() : Voices.PALE_ENDERMAN_AMBIENT.get();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return Voices.PALE_ENDERMAN_HURT.get();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return Voices.PALE_ENDERMAN_DEATH.get();
        }
    }
}
