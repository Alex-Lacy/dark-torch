package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** What lives in Gevurah and means you no harm: rams on the scorched ground, and salamanders on the hot. */
public final class GevurahBeasts {
    private GevurahBeasts() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<AshRam>> RAM = type("ash_ram", AshRam::new, 0.9f, 1.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<Salamander>> SALAMANDER = type("salamander", Salamander::new, 0.8f, 0.4f);

    static {
        for (var type : java.util.List.of(RAM, SALAMANDER)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    /** The most of each round a player, how far out they're counted, and the ring they appear in. */
    private static final int RAMS = 5, SALAMANDERS = 6, EVERY = 60;
    private static final double COUNTED = 72, NEAR = 18, FAR = 52;

    private static <T extends Animal> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.CREATURE).sized(w, h).eyeHeight(h * 0.85f).clientTrackingRange(8).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(GevurahBeasts::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(RAM.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ATTACK_KNOCKBACK, 1.6).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
        event.put(SALAMANDER.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.28).build());
    }

    /** Puts a few out round a player now and then: a herd on scorched ground, salamanders wherever it's brimstone. */
    public static void tick(ServerLevel level, AbyssMap map, ServerPlayer player) {
        if ((level.getGameTime() + player.getId()) % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        // A tall column: what hops or walks off an edge lives on below, and must still count, or they pile up under you.
        AABB round = new AABB(player.position(), player.position()).inflate(COUNTED, 256, COUNTED);
        boolean rams = level.getEntitiesOfClass(AshRam.class, round).isEmpty();
        int left = SALAMANDERS - level.getEntitiesOfClass(Salamander.class, round).size();
        RandomSource r = level.getRandom();
        if (left > 0) bask(level, map, player, r, left);
        for (int tries = 0; tries < 24 && rams; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = NEAR + r.nextDouble() * (FAR - NEAR);
            BlockPos at = floor(level, BlockPos.containing(player.getX() + Math.cos(a) * d, player.getY() + 16, player.getZ() + Math.sin(a) * d), 40);
            if (at == null) continue;
            // One look in ten, so that a herd isn't waiting on every island.
            if (r.nextInt(10) != 0 || !scorched(map, at)) continue;
            rams = false;
            for (int k = 0, n = 2 + r.nextInt(RAMS - 1); k < n; k++) {
                BlockPos one = floor(level, at.offset(r.nextInt(7) - 3, 4, r.nextInt(7) - 3), 9);
                if (one != null) RAM.get().spawn(level, one, EntitySpawnReason.NATURAL);
            }
        }
    }

    /** Looks for crust round the lava nearby, and lays salamanders out on it: a couple to an island at most each time. */
    private static void bask(ServerLevel level, AbyssMap map, ServerPlayer player, RandomSource r, int left) {
        Vec3 v = Slabs.virtual(player.position());
        double dx = player.getX() - v.x, dz = player.getZ() - v.z;
        for (AbyssMap.Island i : map.islands(AbyssMap.GEVURAH, v.x - FAR, v.z - FAR, v.x + FAR, v.z + FAR, v.y - 30, v.y + 30)) {
            double lava = AbyssMap.lava(i);
            if (lava <= 0) continue;
            for (int tries = 0, came = 0; tries < 10 && came < 2 && left > 0; tries++) {
                double a = r.nextDouble() * Math.PI * 2, d = lava + r.nextDouble() * 5 - 1;
                BlockPos at = floor(level, BlockPos.containing(i.x() + dx + Math.cos(a) * d, i.y() + 5, i.z() + dz + Math.sin(a) * d), 10);
                if (at == null || !level.getBlockState(at.below()).is(AbyssBlocks.BRIMSTONE.get()) || player.distanceToSqr(Vec3.atCenterOf(at)) < 100) continue;
                if (SALAMANDER.get().spawn(level, at, EntitySpawnReason.NATURAL) == null) continue;
                came++;
                left--;
            }
        }
    }

    private static boolean scorched(AbyssMap map, BlockPos at) {
        double x = Slabs.virtualX(at.getX()), z = Slabs.virtualZ(at.getZ());
        return map.islands(AbyssMap.GEVURAH, x, z, x, z, at.getY() - 8, at.getY() + 8).stream().anyMatch(i -> i.kind() == AbyssMap.Kind.SCORCHED && i.r() >= 14 && AbyssMap.column(i, x, z) != null);
    }

    public static @Nullable BlockPos floor(ServerLevel level, BlockPos from, int down) {
        if (!AbyssRules.ready(level, from)) return null;
        BlockPos.MutableBlockPos p = from.mutable();
        for (int k = 0; k < down; k++, p.move(0, -1, 0)) if (open(level, p) && open(level, p.above()) && !open(level, p.below())) return level.getFluidState(p.below()).isEmpty() ? p.immutable() : null;
        return null;
    }

    private static boolean open(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    /** What the Abyss's harmless animals share: they're not bred or fed, and none is kept once you've gone. */
    public abstract static class Beast extends Animal {
        private static final byte MOVE = 60;
        /** The tick its one sudden move began, on whichever side is asked: the ram's butt, or the salamander's start. */
        public int moved = -1000;

        void startMove() {
            moved = tickCount;
            level().broadcastEntityEvent(this, MOVE);
        }

        @Override
        public void handleEntityEvent(byte id) {
            if (id == MOVE) moved = tickCount;
            else super.handleEntityEvent(id);
        }

        Beast(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return false;
        }

        @Override
        public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
            return null;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !hasCustomName() && !isLeashed();
        }
    }

    /** Minds its own business until it's hit. Then it puts its head down once, and that's the end of it. */
    public static class AshRam extends Beast {
        public AshRam(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Butt(this));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 7));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this) {
                @Override
                public boolean canContinueToUse() {
                    return getTarget() != null && super.canContinueToUse();
                }
            });
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit) level.playSound(null, blockPosition(), SoundEvents.GOAT_RAM_IMPACT, getSoundSource(), 1.2f, 0.8f);
            calm();
            return hit;
        }

        private void calm() {
            setTarget(null);
            setLastHurtByMob(null);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.GOAT_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.GOAT_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.GOAT_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return super.getVoicePitch() * 0.75f;
        }
    }

    /** It gets close, puts its head down, and is through you a moment later. Step aside in that moment and it misses, which will do for it too. */
    private static final class Butt extends MeleeAttackGoal {
        private static final int LANDS = 9;
        private int due = -1;

        Butt(AshRam ram) {
            super(ram, 2.1, true);
        }

        @Override
        public boolean canContinueToUse() {
            return due >= 0 || super.canContinueToUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            super.start();
            due = -1;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            AshRam ram = (AshRam) mob;
            if (due < 0) {
                if (!ram.isWithinMeleeAttackRange(target) || !ram.getSensing().hasLineOfSight(target)) return;
                due = LANDS;
                ram.startMove();
            }
            ram.getNavigation().stop();
            if (due == 3) {
                Vec3 to = target.position().subtract(ram.position()).multiply(1, 0, 1).normalize();
                ram.setDeltaMovement(ram.getDeltaMovement().add(to.scale(0.35)));
            }
            if (--due >= 0) return;
            due = -1;
            if (ram.isWithinMeleeAttackRange(target)) ram.doHurtTarget(getServerLevel(ram), target);
            else ram.calm();
        }
    }

    /** Lies on hot crust all day. When a vent's about to go off it knows first, and runs. */
    public static class Salamander extends Beast {
        public Salamander(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Scatter(this));
            goalSelector.addGoal(2, new PanicGoal(this, 1.7));
            goalSelector.addGoal(3, new Bask(this));
            goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8, 0.0005f));
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SILVERFISH_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SILVERFISH_DEATH;
        }
    }

    /** Finds warm ground to lie on, and stays there. */
    private static final class Bask extends net.minecraft.world.entity.ai.goal.MoveToBlockGoal {
        Bask(Salamander mob) {
            super(mob, 1, 10, 4);
        }

        @Override
        public boolean canUse() {
            return !mob.getBlockStateOn().is(AbyssBlocks.BRIMSTONE.get()) && super.canUse();
        }

        @Override
        protected boolean isValidTarget(net.minecraft.world.level.LevelReader level, BlockPos pos) {
            return level.getBlockState(pos).is(AbyssBlocks.BRIMSTONE.get()) && level.isEmptyBlock(pos.above());
        }
    }

    /** How long before the boiling starts a salamander knows, and how close a vent or a fumarole has to be. */
    private static final int KNOWS = 40;
    private static final double VENT = 18, FUMAROLE = 5;

    /** Where something near a place is about to go off, or null. */
    public static @Nullable Vec3 stirring(ServerLevel level, Vec3 at) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.GEVURAH) return null;
        AbyssMap map = AbyssLight.map(level);
        Vec3 v = Slabs.virtual(at);
        long now = level.getGameTime();
        double dx = at.x - v.x, dz = at.z - v.z;
        Predicate<java.util.function.DoubleFunction<AbyssMap.Heat>> soon = heat -> heat.apply(now) != AbyssMap.Heat.REST || heat.apply(now + KNOWS) != AbyssMap.Heat.REST;
        for (AbyssMap.Thermal t : map.thermals(AbyssMap.GEVURAH, v.x, v.y, v.z, VENT))
            if (t.vent() && Math.abs(t.y() - v.y) < 12 && Math.hypot(t.x() - v.x, t.z() - v.z) < VENT && soon.test(t::heat)) return new Vec3(t.x() + dx, t.y(), t.z() + dz);
        for (AbyssMap.Island i : map.islands(AbyssMap.GEVURAH, v.x - FUMAROLE, v.z - FUMAROLE, v.x + FUMAROLE, v.z + FUMAROLE, v.y - 6, v.y + 6))
            for (AbyssMap.Fumarole f : AbyssMap.fumaroles(i))
                if (Math.abs(f.y() - v.y) < 6 && Math.hypot(f.x() + 0.5 - v.x, f.z() + 0.5 - v.z) < FUMAROLE && soon.test(f::heat)) return new Vec3(f.x() + 0.5 + dx, f.y(), f.z() + 0.5 + dz);
        return null;
    }

    private static final class Scatter extends Goal {
        private final Salamander mob;
        private @Nullable Vec3 from;

        Scatter(Salamander mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        private boolean look() {
            from = stirring((ServerLevel) mob.level(), mob.position());
            return from != null;
        }

        @Override
        public boolean canUse() {
            return mob.tickCount % 5 == 0 && look();
        }

        @Override
        public boolean canContinueToUse() {
            return mob.tickCount % 10 != 0 || look();
        }

        /** Its head comes up first, for as long as it takes you to see it. Then it goes. */
        private static final int STARTS = 11;

        @Override
        public void start() {
            mob.getNavigation().stop();
            mob.startMove();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (mob.tickCount - mob.moved >= STARTS && mob.getNavigation().isDone()) run();
        }

        private void run() {
            Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(mob, 14, 5, from);
            if (to != null) mob.getNavigation().moveTo(to.x, to.y, to.z, 1.9);
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
        }
    }
}
