package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Moon;
import darktorch.abyss.Slabs;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.abyss.mob.Malach;
import darktorch.court.Bailiff;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/** The Abyss's harmless creatures, each with one thing it does. Only the {@link MoonDog} bites, and only under a full Moon. */
public final class QuietBeasts {
    private QuietBeasts() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    /** When somebody last killed or caught a pale fish, in game time, or -1. */
    private static final Supplier<AttachmentType<Long>> FISHED = ATTACHMENTS.register("pale_fish_killed", () -> AttachmentType.builder(() -> -1L)
            .serialize(Codec.LONG.fieldOf("at"), t -> t >= 0).copyOnDeath().build());

    /** Chokmah. */
    public static final DeferredHolder<EntityType<?>, EntityType<GreyOwl>> GREY_OWL = type("grey_owl", GreyOwl::new, 0.6f, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<GlimmerBeetle>> GLIMMER_BEETLE = type("glimmer_beetle", GlimmerBeetle::new, 0.5f, 0.35f);
    public static final DeferredHolder<EntityType<?>, EntityType<WheelMite>> WHEEL_MITE = type("wheel_mite", WheelMite::new, 0.5f, 0.6f);
    /** Binah. */
    public static final DeferredHolder<EntityType<?>, EntityType<SinEater>> SIN_EATER = type("sin_eater", SinEater::new, 0.9f, 1.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<BlackDog>> BLACK_DOG = type("black_dog", BlackDog::new, 0.9f, 1.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<PaleFish>> PALE_FISH = type("pale_fish", PaleFish::new, 0.5f, 0.4f);
    /** Chesed, and Tiferet. */
    public static final DeferredHolder<EntityType<?>, EntityType<Deer>> WHITE_HART = type("white_hart", Deer::new, 0.9f, 1.8f), GOLDEN_DEER = type("golden_deer", Deer::new, 0.9f, 1.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<Peacock>> PEACOCK = type("peacock", Peacock::new, 0.6f, 1.3f);
    /** Gevurah. */
    public static final DeferredHolder<EntityType<?>, EntityType<SwordCrow>> SWORD_CROW = type("sword_crow", SwordCrow::new, 0.4f, 0.5f);
    /** Yesod. */
    public static final DeferredHolder<EntityType<?>, EntityType<MillSheep>> MILL_SHEEP = type("mill_sheep", MillSheep::new, 0.9f, 1.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<MoonDog>> MOON_DOG = type("moon_dog", MoonDog::new, 0.7f, 1.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<Enchanter>> ENCHANTER = type("enchanter", Enchanter::new, 0.6f, 2);
    public static final DeferredHolder<EntityType<?>, EntityType<DrownedMoth>> DROWNED_MOTH = type("drowned_moth", DrownedMoth::new, 0.5f, 0.4f);

    static {
        for (var type : List.of(GREY_OWL, GLIMMER_BEETLE, WHEEL_MITE, SIN_EATER, BLACK_DOG, PALE_FISH, WHITE_HART, GOLDEN_DEER, PEACOCK, SWORD_CROW, MILL_SHEEP, MOON_DOG, ENCHANTER, DROWNED_MOTH))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.CREATURE).sized(w, h).eyeHeight(h * 0.85f).clientTrackingRange(8).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener(QuietBeasts::attributes);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(BlackDog::follows);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GREY_OWL.get(), GreyOwl.attributes());
        event.put(GLIMMER_BEETLE.get(), beast(2, 0.12));
        event.put(WHEEL_MITE.get(), beast(8, 0.18));
        event.put(SIN_EATER.get(), beast(30, 0.12));
        event.put(BLACK_DOG.get(), beast(40, 0.3));
        event.put(PALE_FISH.get(), beast(3, 0.1));
        event.put(WHITE_HART.get(), beast(20, 0.2));
        event.put(GOLDEN_DEER.get(), beast(20, 0.2));
        event.put(PEACOCK.get(), beast(6, 0.18));
        event.put(SWORD_CROW.get(), beast(4, 0.2));
        event.put(MILL_SHEEP.get(), beast(10, 0.2));
        event.put(MOON_DOG.get(), Wolf.createAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(ENCHANTER.get(), beast(20, 0.3));
        event.put(DROWNED_MOTH.get(), beast(2, 0.2));
    }

    private static AttributeSupplier beast(double hearts, double speed) {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, hearts).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.STEP_HEIGHT, 1).build();
    }

    // ---- Where they come ----

    /** How often anything may come, how far out each kind is counted, and the ring they appear in. */
    private static final int EVERY = 100;
    private static final double COUNTED = 80, NEAR = 16, FAR = 52;

    public static void tick(ServerLevel level, AbyssMap map, ServerPlayer player, int slab) {
        if (slab == AbyssMap.HOD) {
            ArchiveMobs.tick(level, player);
            return;
        }
        if ((level.getGameTime() + player.getId() * 7L) % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        Vec3 v = Slabs.virtual(player.position());
        RandomSource r = level.getRandom();
        switch (slab) {
            case AbyssMap.CHOKMAH -> {
                herd(level, map, player, slab, v, GREY_OWL.get(), GreyOwl.class, 3, 1, i -> i.kind() == AbyssMap.Kind.STACKS ? 0.8 : 0.25);
                herd(level, map, player, slab, v, GLIMMER_BEETLE.get(), GlimmerBeetle.class, 7, 4, i -> i.kind() == AbyssMap.Kind.STARFIELD ? 0.9 : i.kind() == AbyssMap.Kind.DUST ? 0.3 : 0);
                herd(level, map, player, slab, v, WHEEL_MITE.get(), WheelMite.class, 5, 5, i -> i.kind() == AbyssMap.Kind.WHEEL ? 0.7 : 0);
            }
            case AbyssMap.BINAH -> {
                herd(level, map, player, slab, v, SIN_EATER.get(), SinEater.class, 1, 1, i -> i.kind() == AbyssMap.Kind.GRAVEYARD && !Rests.of(level).rests(level, i) ? 0.6 : 0);
                // The Grim waits in about one graveyard in 25 (relics/build-entries/03-binah.md).
                herd(level, map, player, slab, v, darktorch.abyss.mob.NetzachMobs.GRIM.get(), darktorch.relic.Grim.class, 1, 1, i -> i.kind() == AbyssMap.Kind.GRAVEYARD ? 0.04 : 0);
                fish(level, player, r);
            }
            case AbyssMap.CHESED -> herd(level, map, player, slab, v, WHITE_HART.get(), Deer.class, 5, 4, i -> i.kind() == AbyssMap.Kind.MEADOW ? 0.6 : i.kind() == AbyssMap.Kind.LOAM ? 0.25 : 0);
            case AbyssMap.TIFERET -> {
                herd(level, map, player, slab, v, GOLDEN_DEER.get(), Deer.class, 4, 3, i -> i.kind() == AbyssMap.Kind.GROVE ? 0.8 : 0);
                peacocks(level, player, r);
            }
            case AbyssMap.GEVURAH -> crows(level, player, r);
            case AbyssMap.YESOD -> {
                if (Yesod.ivory(level, player.blockPosition())) return;
                herd(level, map, player, slab, v, MILL_SHEEP.get(), MillSheep.class, 8, 7, i -> i.kind() == AbyssMap.Kind.MILLS ? 0.9 : i.kind() == AbyssMap.Kind.MOONROCK ? 0.2 : 0);
                // They go by the same count as whatever else would have you there.
                if (level.getEntitiesOfClass(Mob.class, round(player), m -> m instanceof Enemy).size() < 5) herd(level, map, player, slab, v, MOON_DOG.get(), MoonDog.class, 3, 3, i -> i.kind() == AbyssMap.Kind.MOONROCK ? 0.35 : 0);
                if (r.nextInt(30) == 0) herd(level, map, player, slab, v, ENCHANTER.get(), Enchanter.class, 1, 1, i -> i.kind() == AbyssMap.Kind.IVORY ? 0 : 0.5);
                moths(level, player, r);
                if (r.nextInt(60) == 0) dog(level, player, r);
            }
            default -> {}
        }
    }

    // A tall column: what walks off an edge lives on below, and must still count, or they pile up under you.
    private static AABB round(ServerPlayer player) {
        return new AABB(player.position(), player.position()).inflate(COUNTED, 256, COUNTED);
    }

    private interface Share {
        /** Of the islands like that one, how many have them. The ones that do always do. */
        double of(AbyssMap.Island i);
    }

    private static <T extends Mob> void herd(ServerLevel level, AbyssMap map, ServerPlayer player, int slab, Vec3 v, EntityType<T> type, Class<? super T> kind, int most, int herd, Share share) {
        @SuppressWarnings("unchecked")
        int left = most - level.getEntitiesOfClass((Class<Mob>) (Class<?>) kind, round(player), m -> m.getType() == type).size();
        if (left <= 0 || left < Math.min(most, herd) && herd > 2) return;
        RandomSource r = level.getRandom();
        double dx = player.getX() - v.x, dz = player.getZ() - v.z;
        int salt = type.toString().hashCode() & 63;
        for (AbyssMap.Island i : map.islands(slab, v.x - FAR, v.z - FAR, v.x + FAR, v.z + FAR, v.y - 40, v.y + 40)) {
            if (AbyssMap.unit(i.hash(), 110 + salt) >= share.of(i)) continue;
            for (int tries = 0; tries < 4; tries++) {
                double a = r.nextDouble() * Math.PI * 2, d = i.r() * 0.7 * Math.sqrt(r.nextDouble());
                BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(i.x() + dx + Math.cos(a) * d, i.y() + 10, i.z() + dz + Math.sin(a) * d), 18);
                if (at == null || player.distanceToSqr(Vec3.atCenterOf(at)) < NEAR * NEAR || player.distanceToSqr(Vec3.atCenterOf(at)) > COUNTED * COUNTED) continue;
                for (int k = 0, n = Math.min(left, herd == 1 ? 1 : Math.max(2, herd - r.nextInt(2))); k < n; k++) {
                    BlockPos one = k == 0 ? at : GevurahBeasts.floor(level, at.offset(r.nextInt(7) - 3, 4, r.nextInt(7) - 3), 9);
                    if (one != null) type.spawn(level, one, EntitySpawnReason.NATURAL);
                }
                return;
            }
        }
    }

    /** How long the water stays empty round somebody who has killed or caught a pale fish. Balance, 29 December: each is a sure membrane, so they mustn't be endless. */
    public static final int FISHED_OUT = 6000;

    /** Has anybody near there killed or caught one lately? */
    public static boolean fishedOut(ServerLevel level, Vec3 there) {
        for (ServerPlayer p : level.players()) {
            long when = p.getExistingData(FISHED.get()).orElse(-1L), since = level.getGameTime() - when;
            if (when >= 0 && since >= 0 && since < FISHED_OUT && round(p).contains(there)) return true;
        }
        return false;
    }

    /** When they last killed or caught one. */
    public static void fished(ServerPlayer player, long when) {
        player.setData(FISHED, when);
    }

    /** Brings a school, if there's room for one. Public for tests. */
    public static void fish(ServerLevel level, ServerPlayer player, RandomSource r) {
        if (fishedOut(level, player.position()) || level.getEntitiesOfClass(PaleFish.class, round(player)).size() > 4) return;
        for (int tries = 0; tries < 12; tries++) {
            BlockPos at = player.blockPosition().offset(r.nextInt(81) - 40, 10 - r.nextInt(40), r.nextInt(81) - 40);
            if (!AbyssRules.ready(level, at) || !PaleFish.wet(level, at) || !PaleFish.wet(level, at.below(2)) || player.distanceToSqr(Vec3.atCenterOf(at)) < 100 || fishedOut(level, Vec3.atCenterOf(at))) continue;
            for (int k = 0, n = 4 + r.nextInt(4); k < n; k++) {
                BlockPos one = at.offset(r.nextInt(5) - 2, -r.nextInt(2), r.nextInt(5) - 2);
                if (PaleFish.wet(level, one)) PALE_FISH.get().spawn(level, one, EntitySpawnReason.NATURAL);
            }
            return;
        }
    }

    /** Out of the dark behind them. AL, 29 December: "move this to somewhere like Ysod". Before that it was Binah's. */
    private static void dog(ServerLevel level, ServerPlayer player, RandomSource r) {
        if (!player.onGround() || BlackDog.has(player) || !level.getEntitiesOfClass(BlackDog.class, round(player)).isEmpty()) return;
        BlockPos at = BlackDog.behind(level, player, r, 18);
        if (at != null) BLACK_DOG.get().spawn(level, at, EntitySpawnReason.NATURAL);
    }

    private static void peacocks(ServerLevel level, ServerPlayer player, RandomSource r) {
        if (level.getEntitiesOfClass(Peacock.class, round(player)).size() > 1) return;
        List<Malach> statues = level.getEntitiesOfClass(Malach.class, new AABB(player.position(), player.position()).inflate(FAR, 16, FAR), m -> m.state() == Malach.State.STONE && m.distanceToSqr(player) > NEAR * NEAR);
        if (statues.isEmpty()) return;
        BlockPos at = GevurahBeasts.floor(level, statues.get(r.nextInt(statues.size())).blockPosition().offset(r.nextInt(17) - 8, 2, r.nextInt(17) - 8), 8);
        if (at != null) PEACOCK.get().spawn(level, at, EntitySpawnReason.NATURAL);
    }

    private static void crows(ServerLevel level, ServerPlayer player, RandomSource r) {
        List<Bailiff> there = level.getEntitiesOfClass(Bailiff.class, new AABB(player.position(), player.position()).inflate(72, 40, 72), LivingEntity::isAlive);
        if (there.isEmpty() || level.getEntitiesOfClass(SwordCrow.class, round(player)).size() > 5) return;
        Bailiff him = there.get(r.nextInt(there.size()));
        for (int k = 0; k < 3; k++) {
            BlockPos at = him.blockPosition().offset(r.nextInt(25) - 12, 9 + r.nextInt(6), r.nextInt(25) - 12);
            if (AbyssRules.ready(level, at) && level.isEmptyBlock(at)) SWORD_CROW.get().spawn(level, at, EntitySpawnReason.NATURAL);
        }
    }

    private static void moths(ServerLevel level, ServerPlayer player, RandomSource r) {
        if (player.getY() > Moon.HIGH_TIDE + 24 || DrownedMoth.light(player).isEmpty() || r.nextInt(3) != 0 || !level.getEntitiesOfClass(DrownedMoth.class, round(player)).isEmpty()) return;
        double a = r.nextDouble() * Math.PI * 2;
        BlockPos at = BlockPos.containing(player.getX() + Math.cos(a) * 18, player.getY() + 5, player.getZ() + Math.sin(a) * 18);
        for (int k = 0, n = 6 + r.nextInt(3); k < n; k++) {
            BlockPos one = at.offset(r.nextInt(5) - 2, r.nextInt(3), r.nextInt(5) - 2);
            if (AbyssRules.ready(level, one) && level.isEmptyBlock(one)) DROWNED_MOTH.get().spawn(level, one, EntitySpawnReason.NATURAL);
        }
    }

    // ---- What they have in common ----

    /** Keeps up with the one of its kind that came before it, which is what makes a line of them. */
    private static void trails(Quiet me, double far) {
        if (me.tickCount % 20 != me.getId() % 20) return;
        Quiet ahead = null;
        for (Quiet q : me.level().getEntitiesOfClass(Quiet.class, me.getBoundingBox().inflate(14), q -> q.getType() == me.getType() && q.getId() < me.getId())) if (ahead == null || q.getId() > ahead.getId()) ahead = q;
        if (ahead != null && ahead.distanceToSqr(me) > far * far) me.getNavigation().moveTo(ahead, 1.15);
    }

    private static void stroll(Quiet me, double speed) {
        me.goals().addGoal(0, new FloatGoal(me));
        me.goals().addGoal(5, new WaterAvoidingRandomStrollGoal(me, speed));
        me.goals().addGoal(6, new LookAtPlayerGoal(me, Player.class, 7));
        me.goals().addGoal(7, new RandomLookAroundGoal(me));
    }

    /** Off, away from a place, and still doing so. */
    static boolean runs(Quiet me, Vec3 from, double speed) {
        if (!me.getNavigation().isDone()) return true;
        Vec3 to = DefaultRandomPos.getPosAway(me, 24, 7, from);
        return to != null && me.getNavigation().moveTo(to.x, to.y, to.z, speed);
    }

    // ---- Chokmah ----

    /** One speck in a field of them, and it moves. It keeps clear of an Ember Seed, which is worth knowing. Give it stargrass and it'll roll you a ball with a star in it. Two that have had leaves breed. */
    public static class GlimmerBeetle extends Quiet {
        public static final int ROLL = 1;
        private static final int ROLLS = 200, AGAIN = 6000;
        private int full;

        public GlimmerBeetle(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
            goals().addGoal(2, new BreedGoal(this, 1.2));
            goals().addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return stack.is(ItemTags.LEAVES);
        }

        @Override
        public @Nullable GlimmerBeetle getBreedOffspring(ServerLevel level, AgeableMob other) {
            return GLIMMER_BEETLE.get().create(level, EntitySpawnReason.BREEDING);
        }

        @Override
        public int dies() {
            return 16;
        }

        @Override
        protected void step(ServerLevel level) {
            if (full > 0) full--;
            if (act() == ROLL) {
                getNavigation().stop();
                // Backwards, as they do.
                Vec3 back = Vec3.directionFromRotation(0, yBodyRot).scale(-0.05);
                if (!level.getBlockState(BlockPos.containing(position().add(back.scale(24)).add(0, -0.5, 0))).isAir()) setDeltaMovement(back.x, getDeltaMovement().y, back.z);
                else turn(Vec3.directionFromRotation(0, getYRot() + 40), 10);
                if (at < ROLLS) return;
                spawnAtLocation(level, new ItemStack(AbyssBlocks.STAR_SPECK.get()));
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.4f);
                act(0);
                return;
            }
            if ((tickCount + getId()) % 10 != 0) return;
            for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-4, -2, -4), blockPosition().offset(4, 1, 4))) {
                if (!level.getBlockState(p).is(AbyssBlocks.EMBER_SEED.get())) continue;
                Vec3 away = position().subtract(Vec3.atCenterOf(p)).multiply(1, 0, 1).normalize().scale(5);
                getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 2.2);
                return;
            }
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(AbyssBlocks.STARGRASS.get().asItem())) return super.mobInteract(player, hand);
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (full > 0 || act() == ROLL || isBaby()) return InteractionResult.PASS;
            held.consume(1, player);
            full = AGAIN;
            act(ROLL);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** A ring a hand across. They go about in a line, and where a wheel has a piece out of it they put one back. */
    public static class WheelMite extends Quiet {
        public static final int TIP = 1, MEND = 2;
        private static final int TIPS = 24, MENDS = 120, AGAIN = 2400;
        private @Nullable BlockPos gap;
        private int rests = 100;

        public WheelMite(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
        }

        @Override
        public int dies() {
            return 24;
        }

        @Override
        protected void step(ServerLevel level) {
            if (rests > 0) rests--;
            switch (act()) {
                case TIP -> {
                    getNavigation().stop();
                    if (at >= TIPS) act(MEND);
                }
                case MEND -> {
                    getNavigation().stop();
                    if (gap == null || !broken(level, gap)) {
                        done();
                        return;
                    }
                    if (at % 12 == 0) {
                        level.sendParticles(ParticleTypes.WAX_ON, gap.getX() + 0.5, gap.getY() + 0.5, gap.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0);
                        playSound(SoundEvents.ANVIL_LAND, 0.08f, 1.9f);
                    }
                    if (at < MENDS) return;
                    if (level.getGameRules().get(GameRules.MOB_GRIEFING) && level.getEntitiesOfClass(Entity.class, new AABB(gap), e -> e != this).isEmpty()) level.setBlock(gap, AbyssBlocks.WHEELWORK.get().defaultBlockState(), Block.UPDATE_ALL);
                    done();
                }
                default -> {
                    if (gap != null) {
                        if (!broken(level, gap)) gap = null;
                        else if (gap.closerToCenterThan(position(), 2.6)) act(TIP);
                        else if (tickCount % 20 == 0 && !getNavigation().moveTo(gap.getX() + 0.5, gap.getY(), gap.getZ() + 0.5, 1.2)) gap = null;
                    } else if (rests == 0 && tickCount % 40 == getId() % 40) {
                        for (BlockPos p : BlockPos.randomInCube(random, 60, blockPosition(), 6)) if (broken(level, p)) {
                            gap = p.immutable();
                            break;
                        }
                    }
                    if (gap == null) trails(this, 1.2);
                }
            }
        }

        private void done() {
            gap = null;
            rests = AGAIN;
            act(0);
        }

        /** For tests. */
        public void sees(BlockPos where) {
            gap = where;
        }

        /** Nothing, where most of what's round it is wheel. */
        static boolean broken(ServerLevel level, BlockPos p) {
            if (!AbyssRules.ready(level, p) || !level.isEmptyBlock(p)) return false;
            int n = 0;
            for (Direction d : Direction.values()) if (level.getBlockState(p.relative(d)).is(AbyssBlocks.WHEELWORK.get())) n++;
            return n >= 4;
        }
    }

    // ---- Binah ----

    /** It'll have your bread, and if there's something wrong with you it'll have that too. You can see it wearing it. */
    public static class SinEater extends Quiet {
        public static final int EAT = 1, TAKE = 2;
        private static final EntityDataAccessor<Boolean> LADEN = SynchedEntityData.defineId(SinEater.class, EntityDataSerializers.BOOLEAN);
        private static final int EATS = 56, TAKES = 48, HURTS = 22;
        private @Nullable ServerPlayer from;
        private int bears;
        /** What it took from somebody, and whether it has ever taken anything, which is what it's paid for. */
        private @Nullable MobEffectInstance ill;
        private boolean paid;

        public SinEater(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(LADEN, false);
        }

        /** Is it carrying something of somebody's? */
        public boolean laden() {
            return entityData.get(LADEN);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
        }

        @Override
        public int dies() {
            return 28;
        }

        private static @Nullable MobEffectInstance wrong(ServerPlayer p) {
            for (MobEffectInstance e : p.getActiveEffects()) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && !AbyssRules.cursed(p, e.getEffect())) return e;
            return null;
        }

        @Override
        protected void step(ServerLevel level) {
            if (bears > 0 && --bears == 0) {
                entityData.set(LADEN, false);
                ill = null;
            }
            if (act() == 0) return;
            getNavigation().stop();
            if (from != null) turn(from.position().subtract(position()), 12);
            if (act() == EAT) {
                if (at % 10 == 5 && at < 40) playSound(SoundEvents.GENERIC_EAT.value(), 0.7f, 0.7f);
                if (at < EATS) return;
                act(from != null && from.isAlive() && from.distanceToSqr(this) < 100 && wrong(from) != null ? TAKE : 0);
                return;
            }
            if (at == HURTS && from != null) {
                MobEffectInstance e = wrong(from);
                if (e != null) {
                    ill = new MobEffectInstance(e);
                    paid = true;
                    from.removeEffect(e.getEffect());
                    level.sendParticles(ParticleTypes.SOUL, from.getX(), from.getY(0.6), from.getZ(), 14, 0.3, 0.5, 0.3, 0.03);
                    level.sendParticles(ParticleTypes.SOUL, getX(), getY(0.9), getZ(), 8, 0.3, 0.2, 0.3, 0.01);
                    playSound(SoundEvents.VILLAGER_HURT, 0.9f, 0.55f);
                    entityData.set(LADEN, true);
                    bears = 3600;
                }
            }
            if (at >= TAKES) act(0);
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.has(net.minecraft.core.component.DataComponents.FOOD)) return super.mobInteract(player, hand);
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (act() != 0) return InteractionResult.PASS;
            held.consume(1, player);
            from = (ServerPlayer) player;
            act(EAT);
            return InteractionResult.SUCCESS_SERVER;
        }

        /** Whoever kills it has what it was carrying, and what it was paid to. Nobody else comes to that graveyard for an hour. */
        @Override
        public void die(DamageSource source) {
            boolean first = !isRemoved() && !dead;
            super.die(source);
            if (!first || !(level() instanceof ServerLevel level)) return;
            if (ill != null && laden() && source.getEntity() instanceof ServerPlayer p) {
                p.addEffect(new MobEffectInstance(ill));
                level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY(0.6), p.getZ(), 14, 0.3, 0.5, 0.3, 0.03);
                level.sendParticles(ParticleTypes.SOUL, getX(), getY(0.9), getZ(), 8, 0.3, 0.2, 0.3, 0.01);
            }
            Rests.of(level).buried(level, position());
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
            super.dropCustomDeathLoot(level, source, killedByPlayer);
            if (paid) spawnAtLocation(level, new ItemStack(AbyssBlocks.OBOL.get(), 1 + random.nextInt(2)));
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.storeNullable("ill", MobEffectInstance.CODEC, ill);
            out.putInt("bears", bears);
            out.putBoolean("paid", paid);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            ill = in.read("ill", MobEffectInstance.CODEC).orElse(null);
            bears = in.getIntOr("bears", 0);
            paid = in.getBooleanOr("paid", false);
            entityData.set(LADEN, ill != null && bears > 0);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.VILLAGER_HURT;
        }

        @Override
        public float getVoicePitch() {
            return 0.55f;
        }
    }

    /** The graveyards that have buried their sin eater, and until when nobody else comes. Saved with the world. */
    static final class Rests extends SavedData {
        private static final int HOUR = 72000;
        private static final Codec<Rests> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Rests::new, r -> Map.copyOf(r.until));
        private static final SavedDataType<Rests> TYPE = new SavedDataType<>(DarkTorchMod.id("sin_eater_graves"), () -> new Rests(Map.of()), CODEC);
        private final Map<String, Long> until;

        private Rests(Map<String, Long> until) {
            this.until = new HashMap<>(until);
        }

        static Rests of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        boolean rests(ServerLevel level, AbyssMap.Island i) {
            return until.getOrDefault(Long.toString(i.hash()), 0L) > level.getGameTime();
        }

        /** The nearest graveyard to where it died has one more in it. */
        void buried(ServerLevel level, Vec3 where) {
            AbyssMap map = AbyssLight.map(level);
            if (map == null || Slabs.slabAt((long) Math.floor(where.x), (long) Math.floor(where.z)) != AbyssMap.BINAH) return;
            Vec3 v = Slabs.virtual(where);
            AbyssMap.Island near = null;
            for (AbyssMap.Island i : map.islands(AbyssMap.BINAH, v.x - 60, v.z - 60, v.x + 60, v.z + 60, v.y - 80, v.y + 80))
                if (i.kind() == AbyssMap.Kind.GRAVEYARD && (near == null || v.distanceToSqr(i.x(), i.y(), i.z()) < v.distanceToSqr(near.x(), near.y(), near.z()))) near = i;
            if (near == null) return;
            until.values().removeIf(t -> t <= level.getGameTime());
            until.put(Long.toString(near.hash()), level.getGameTime() + HOUR);
            setDirty();
        }
    }

    /** Blind and white, in slow schools, and not much minded to be near anybody. You can take one in your hand, or in a bucket of water. */
    public static class PaleFish extends Quiet implements Bucketable {
        public static final int DART = 1, FLOP = 2;
        private Vec3 way = Vec3.ZERO;
        private boolean kept;

        public PaleFish(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        /** Taken alive is as good as killed, or a school could be carried off in buckets and the next one come at once. */
        private static void caught(Player player) {
            if (player instanceof ServerPlayer p) fished(p, p.level().getGameTime());
        }

        /** By the same count as its loot goes by. */
        @Override
        public void die(DamageSource source) {
            boolean before = dead;
            super.die(source);
            if (!before && dead && lastHurtByPlayerMemoryTime > 0 && getLastHurtByPlayer() instanceof ServerPlayer p) fished(p, level().getGameTime());
        }

        static boolean wet(Level level, BlockPos p) {
            return !level.getFluidState(p).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty();
        }

        @Override
        protected void registerGoals() {}

        @Override
        public int dies() {
            return 14;
        }

        @Override
        public boolean isNoGravity() {
            return wet(level(), blockPosition());
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }

        @Override
        public boolean isPushedByFluid(FluidType type) {
            return false;
        }

        @Override
        protected void step(ServerLevel level) {
            if (!wet(level, blockPosition())) {
                if (act() != FLOP) act(FLOP);
                if (onGround() && random.nextInt(12) == 0) {
                    setDeltaMovement((random.nextDouble() - 0.5) * 0.3, 0.3, (random.nextDouble() - 0.5) * 0.3);
                    needsSync = true;
                    playSound(SoundEvents.COD_FLOP, 0.6f, 0.9f);
                }
                if (at % 40 == 39) hurtServer(level, damageSources().dryOut(), 1);
                return;
            }
            if (act() == FLOP || act() == DART && at > 13) act(0);
            if ((tickCount + getId()) % 10 == 0) {
                Entity by = level.getNearestEntity(level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4), e -> !(e instanceof PaleFish) && !e.isSpectator()), net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight(), this, getX(), getY(), getZ());
                if (by != null) {
                    way = position().subtract(by.position()).normalize();
                    if (act() == 0) act(DART);
                } else {
                    // With the others, more or less, and round again when it meets a wall or the top.
                    Vec3 mean = Vec3.ZERO, middle = Vec3.ZERO;
                    int n = 0;
                    for (PaleFish o : level.getEntitiesOfClass(PaleFish.class, getBoundingBox().inflate(7))) {
                        mean = mean.add(o.way);
                        middle = middle.add(o.position());
                        n++;
                    }
                    way = way.add(mean.scale(0.3 / n)).add(middle.scale(1.0 / n).subtract(position()).scale(0.06)).add((random.nextDouble() - 0.5) * 0.7, (random.nextDouble() - 0.5) * 0.2, (random.nextDouble() - 0.5) * 0.7);
                    if (!wet(level, BlockPos.containing(position().add(way.normalize().scale(1.6))))) way = way.scale(-1).add(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5);
                    way = way.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, getYRot()) : way.normalize().multiply(1, 0.5, 1);
                }
            }
            Vec3 go = way.scale(act() == DART ? 0.32 : 0.045);
            if (go.y > 0 && !wet(level, BlockPos.containing(getX(), getY() + 0.7, getZ()))) go = go.multiply(1, -0.3, 1);
            setDeltaMovement(getDeltaMovement().lerp(go, 0.3));
            turn(way, 9);
        }

        @Override
        public void travel(Vec3 input) {
            if (!isNoGravity()) {
                super.travel(input);
                return;
            }
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!player.getItemInHand(hand).isEmpty()) {
                var into = Bucketable.bucketMobPickup(player, hand, this);
                if (into.isPresent() && isRemoved()) caught(player);
                return into.orElseGet(() -> super.mobInteract(player, hand));
            }
            if (level() instanceof ServerLevel level && isAlive()) {
                ItemStack it = new ItemStack(AbyssBlocks.PALE_FISH.get());
                if (!player.addItem(it)) spawnAtLocation(level, it);
                playSound(SoundEvents.BUCKET_FILL_FISH, 0.8f, 0.9f);
                discard();
                caught(player);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        public boolean fromBucket() {
            return kept;
        }

        @Override
        public void setFromBucket(boolean from) {
            kept = from;
        }

        @Override
        @SuppressWarnings("deprecation")
        public void saveToBucketTag(ItemStack bucket) {
            Bucketable.saveDefaultDataToBucketTag(this, bucket);
        }

        @Override
        @SuppressWarnings("deprecation")
        public void loadFromBucketTag(CompoundTag tag) {
            // Whether it hangs in the water is for the water to say.
            tag.remove("NoGravity");
            Bucketable.loadDefaultDataFromBucketTag(this, tag);
        }

        @Override
        public ItemStack getBucketItemStack() {
            return new ItemStack(AbyssBlocks.PALE_FISH_BUCKET.get());
        }

        @Override
        public SoundEvent getPickupSound() {
            return SoundEvents.BUCKET_FILL_FISH;
        }

        /** One that somebody has let out of a bucket is theirs to keep. */
        @Override
        public boolean removeWhenFarAway(double distance) {
            return !kept && super.removeWhenFarAway(distance);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("FromBucket", kept);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            kept = in.getBooleanOr("FromBucket", false);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.COD_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.COD_DEATH;
        }
    }

    // ---- Chesed and Tiferet ----

    /** It knows before you do. The white ones are off half a minute before a storm, and all of them when something hostile is about. */
    public static class Deer extends Quiet {
        public static final int GRAZE = 1, START = 2, BOUND = 3;
        private static final int GRAZES = 72, STARTS = 28, RUNS = 160;
        /** How long before a storm it knows, in ticks. */
        private static final int KNOWS = 600;
        private @Nullable Vec3 from;

        public Deer(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
        }

        @Override
        public int dies() {
            return 26;
        }

        /** Something's coming, from there. The rest of them have it from this one. */
        void alarm(Vec3 from) {
            if (act() == START || act() == BOUND) return;
            this.from = from;
            act(START);
            for (Deer d : level().getEntitiesOfClass(Deer.class, getBoundingBox().inflate(20), d -> d != this)) d.alarm(from);
        }

        @Override
        protected void step(ServerLevel level) {
            switch (act()) {
                case START -> {
                    getNavigation().stop();
                    if (at >= STARTS) act(BOUND);
                }
                case BOUND -> {
                    if (at > RUNS || from != null && !runs(this, from, 2.1) && at > 20) act(0);
                }
                case GRAZE -> {
                    getNavigation().stop();
                    if (at >= GRAZES) act(0);
                }
                default -> {
                    if ((tickCount + getId()) % 10 == 0) {
                        Vec3 danger = danger(level);
                        if (danger != null) {
                            alarm(danger);
                            return;
                        }
                    }
                    if (random.nextInt(240) == 0 && getNavigation().isDone()) act(GRAZE);
                    else trails(this, 7);
                }
            }
        }

        private @Nullable Vec3 danger(ServerLevel level) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16, 6, 16), e -> e != this && e.isAlive()))
                if (e instanceof Enemy && e.distanceToSqr(this) < 200 && (!(e instanceof Malach m) || m.state() == Malach.State.AWAKE)
                        || e instanceof Player p && !p.isSpectator() && !p.isCreative() && p.distanceToSqr(this) < (p.isCrouching() ? 9 : p.isSprinting() ? 100 : 36)) return e.position();
            if (getType() != WHITE_HART.get() || tickCount % 40 >= 10 || level.dimension() != darktorch.abyss.Abyss.LEVEL) return null;
            Vec3 v = Slabs.virtual(position());
            AbyssMap map = AbyssLight.map(level);
            long now = level.getGameTime();
            if (!map.storms(AbyssMap.CHESED, now, v.x, v.y, v.z, 0).isEmpty()) return null;
            var coming = map.storms(AbyssMap.CHESED, now + KNOWS, v.x, v.y, v.z, 0);
            return coming.isEmpty() ? null : position().add(new Vec3(coming.getFirst().x() - v.x, 0, coming.getFirst().z() - v.z).normalize().scale(10));
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            alarm(source.getSourcePosition() == null ? position().add(1, 0, 0) : source.getSourcePosition());
            return super.hurtServer(level, source, amount);
        }
    }

    /** It cries out when a statue near it stirs, and after that it's every bird for itself. */
    public static class Peacock extends Quiet {
        public static final int CRY = 1, FAN = 2, FLEE = 3;
        private static final int CRIES = 40, FANS = 120, FLEES = 120;
        private @Nullable Vec3 from;

        public Peacock(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
        }

        @Override
        public int dies() {
            return 26;
        }

        @Override
        protected void step(ServerLevel level) {
            switch (act()) {
                case CRY -> {
                    getNavigation().stop();
                    if (from != null) turn(from.subtract(position()), 20);
                    if (at == 6 || at == 20) playSound(SoundEvents.PARROT_IMITATE_WITCH, 3, 0.6f);
                    if (at >= CRIES) act(FLEE);
                }
                case FLEE -> {
                    if (at > FLEES || from != null && !runs(this, from, 1.9) && at > 20) act(0);
                }
                case FAN -> {
                    getNavigation().stop();
                    if (at >= FANS || stirring(level)) act(0);
                }
                default -> {
                    if (stirring(level)) return;
                    Player p = level.getNearestPlayer(this, 12);
                    if (p != null && random.nextInt(400) == 0 && getNavigation().isDone()) {
                        turn(p.position().subtract(position()), 360);
                        act(FAN);
                    }
                }
            }
        }

        private boolean stirring(ServerLevel level) {
            if ((tickCount + getId()) % 5 != 0) return false;
            for (Malach m : level.getEntitiesOfClass(Malach.class, getBoundingBox().inflate(28, 10, 28), m -> m.isAlive() && m.state() == Malach.State.STIRRING)) {
                from = m.position();
                act(CRY);
                return true;
            }
            return false;
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            from = source.getSourcePosition();
            if (act() != FLEE) act(FLEE);
            return super.hurtServer(level, source, amount);
        }

        @Override
        public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
            return false;
        }
    }

    // ---- Gevurah ----

    /** Where there's a cloud of these there's a Bailiff under it. */
    public static class SwordCrow extends Winged {
        public static final int HOP = 1, PECK = 2, CAW = 3, LIFT = 4, FLY = 5;
        private static final int[] LASTS = {0, 10, 18, 22, 9};
        private int about;
        private @Nullable Vec3 home;

        public SwordCrow(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public int dies() {
            return 18;
        }

        @Override
        protected void step(ServerLevel level) {
            if (home == null) home = position();
            if ((tickCount + getId()) % 40 == 0) for (Bailiff b : level.getEntitiesOfClass(Bailiff.class, getBoundingBox().inflate(48), LivingEntity::isAlive)) home = b.position();
            switch (act()) {
                case LIFT -> {
                    if (at >= LASTS[LIFT]) {
                        act(FLY);
                        about = 60 + random.nextInt(160);
                    }
                }
                case FLY -> {
                    // Round over him for a while, and down on the nearest hilt.
                    if (--about > 0) {
                        double a = (tickCount + getId() * 40) * 0.045;
                        to(home.add(Math.cos(a) * 8, 9 + getId() % 4 + Math.sin(a * 0.7), Math.sin(a) * 8), 0.45);
                    } else if (perch == null) {
                        perch = somewhere(level, home, 0, 12, 14);
                        if (perch == null) about = 80;
                    } else if (sit(0.45)) act(0);
                }
                case HOP, PECK, CAW -> {
                    if (act() == CAW && at == 7) playSound(cry(), 1.2f, 1.3f);
                    if (at >= LASTS[act()]) act(0);
                }
                default -> {
                    Player p = level.getNearestPlayer(this, 5);
                    if (perch == null || p != null && !p.isSpectator() || random.nextInt(700) == 0) {
                        perch = null;
                        act(LIFT);
                    } else if (random.nextInt(60) == 0) act(1 + random.nextInt(3));
                }
            }
        }

        private static SoundEvent cry() {
            return darktorch.abyss.mob.Voices.RAVEN_CRY.get();
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            if (act() < LIFT) {
                perch = null;
                act(LIFT);
            }
            return super.hurtServer(level, source, amount);
        }

        @Override
        public boolean fireImmune() {
            return true;
        }
    }

    // ---- Yesod ----

    /** From far off, spears and a banner. */
    public static class MillSheep extends Quiet {
        public static final int GRAZE = 1, BOLT = 2;
        private static final int GRAZES = 60, BOLTS = 100;
        private @Nullable Vec3 from;

        public MillSheep(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            stroll(this, 1);
        }

        @Override
        public int dies() {
            return 24;
        }

        @Override
        protected void step(ServerLevel level) {
            switch (act()) {
                case BOLT -> {
                    if (at % 6 == 0) playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.5f, 0.9f);
                    if (at > BOLTS || from != null && !runs(this, from, 1.9) && at > 20) act(0);
                }
                case GRAZE -> {
                    getNavigation().stop();
                    if (at >= GRAZES) act(0);
                }
                default -> {
                    if (random.nextInt(200) == 0 && getNavigation().isDone()) act(GRAZE);
                    else trails(this, 2.6);
                }
            }
        }

        /** The whole army breaks. */
        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            for (MillSheep s : level.getEntitiesOfClass(MillSheep.class, getBoundingBox().inflate(16))) {
                s.from = source.getSourcePosition() == null ? position() : source.getSourcePosition();
                if (s.act() != BOLT) s.act(BOLT);
            }
            return super.hurtServer(level, source, amount);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.SHEEP_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SHEEP_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SHEEP_DEATH;
        }
    }

    /** While you aren't looking it changes one thing for another. Turn round in time and it owes you: two of each, and it can't bear it. */
    public static class Enchanter extends Quiet {
        public static final int SWAP = 1, CAUGHT = 2, PAY = 3;
        private static final int SWAPS = 32, CROSS = 15, CATCHES = 44, PAYS = 48;
        private int waits = 200;
        private @Nullable BlockPos one, two;
        private @Nullable Entity first, second;
        private @Nullable Player whose;

        public Enchanter(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1, 0.002f));
        }

        @Override
        public int dies() {
            return 26;
        }

        private @Nullable Player seenBy(ServerLevel level) {
            for (ServerPlayer p : level.players()) {
                if (p.isSpectator() || p.distanceToSqr(this) > 48 * 48) continue;
                Vec3 to = getEyePosition().subtract(p.getEyePosition());
                if (p.getLookAngle().dot(to.normalize()) > 0.75 && p.hasLineOfSight(this)) return p;
            }
            return null;
        }

        @Override
        protected void step(ServerLevel level) {
            switch (act()) {
                case SWAP -> {
                    getNavigation().stop();
                    Player by = seenBy(level);
                    if (by != null) {
                        whose = by;
                        playSound(SoundEvents.EVOKER_PREPARE_WOLOLO, 1, 1.7f);
                        act(CAUGHT);
                        return;
                    }
                    if (at == CROSS) swap(level);
                    if (at >= SWAPS) {
                        waits = 400 + random.nextInt(800);
                        act(0);
                    }
                }
                case CAUGHT -> {
                    getNavigation().stop();
                    if (whose != null) turn(whose.position().subtract(position()), 30);
                    if (at >= CATCHES) act(PAY);
                }
                case PAY -> {
                    getNavigation().stop();
                    if (at == 22) pay(level);
                    if (at < PAYS) return;
                    level.sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 24, 0.3, 0.7, 0.3, 0.03);
                    discard();
                }
                default -> {
                    if (waits > 0) waits--;
                    else if (seenBy(level) == null && level.getNearestPlayer(this, 40) != null && picks(level)) act(SWAP);
                }
            }
        }

        /** Two beasts if there are two about, or else two blocks that nobody made and that stand open to the air. */
        private boolean picks(ServerLevel level) {
            first = second = null;
            one = two = null;
            List<Mob> about = level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(18), m -> m != this && m.isAlive() && !(m instanceof Enemy) && !m.isPassenger() && !m.isVehicle() && !m.isLeashed() && !m.isPersistenceRequired() && m.onGround());
            if (about.size() > 1 && random.nextInt(3) == 0) {
                first = about.get(random.nextInt(about.size()));
                second = about.get(random.nextInt(about.size()));
                return first != second;
            }
            if (!level.getGameRules().get(GameRules.MOB_GRIEFING)) return false;
            for (BlockPos p : BlockPos.randomInCube(random, 80, blockPosition(), 7)) {
                if (!plain(level, p)) continue;
                if (one == null) one = p.immutable();
                else if (!level.getBlockState(p).is(level.getBlockState(one).getBlock())) {
                    two = p.immutable();
                    return true;
                }
            }
            return false;
        }

        private static final Predicate<BlockState> GROUND = s -> s.is(AbyssBlocks.MOONSTONE.get()) || s.is(AbyssBlocks.SHADOWSTONE.get());

        private static boolean plain(ServerLevel level, BlockPos p) {
            return AbyssRules.ready(level, p) && GROUND.test(level.getBlockState(p)) && level.isEmptyBlock(p.above());
        }

        private void swap(ServerLevel level) {
            if (first != null && second != null && first.isAlive() && second.isAlive()) {
                Vec3 a = first.position(), b = second.position();
                first.teleportTo(b.x, b.y, b.z);
                second.teleportTo(a.x, a.y, a.z);
                for (Vec3 v : List.of(a, b)) level.sendParticles(ParticleTypes.WITCH, v.x, v.y + 0.6, v.z, 10, 0.3, 0.4, 0.3, 0);
            } else if (one != null && two != null && plain(level, one) && plain(level, two)) {
                BlockState a = level.getBlockState(one), b = level.getBlockState(two);
                level.setBlock(one, b, Block.UPDATE_ALL);
                level.setBlock(two, a, Block.UPDATE_ALL);
                for (BlockPos p : List.of(one, two)) level.sendParticles(ParticleTypes.WITCH, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 10, 0.3, 0.1, 0.3, 0);
            }
            playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.5f, 1.5f);
        }

        /** Whatever it had its hands on, twice over. */
        private void pay(ServerLevel level) {
            for (BlockPos p : new BlockPos[] {one, two}) if (p != null && !level.getBlockState(p).isAir()) spawnAtLocation(level, new ItemStack(level.getBlockState(p).getBlock(), 2));
            if (one == null) spawnAtLocation(level, new ItemStack(Items.GOLD_INGOT, 2));
            spawnAtLocation(level, new ItemStack(Items.EMERALD, 2));
            playSound(SoundEvents.VILLAGER_NO, 1, 1.4f);
        }

        /** For tests: does it now, with those two. */
        public void swaps(BlockPos a, BlockPos b) {
            one = a;
            two = b;
            first = second = null;
            act(SWAP);
        }
    }

    /** It wants the light in your hand. Three of them on it and it's out. */
    public static class DrownedMoth extends Winged {
        public static final int LAND = 1, CLING = 2;
        private static final int ENOUGH = 3, OUT = 60;
        private static final double SEES = 24;
        private int lives = 1200;

        public DrownedMoth(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public int dies() {
            return 16;
        }

        /** The light somebody has in a hand, or nothing. */
        static ItemStack light(Player p) {
            for (InteractionHand h : InteractionHand.values()) {
                ItemStack s = p.getItemInHand(h);
                if (s.getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() >= 7 && !p.getCooldowns().isOnCooldown(s)) return s;
            }
            return ItemStack.EMPTY;
        }

        @Override
        protected void step(ServerLevel level) {
            Player p = level.getNearestPlayer(getX(), getY(), getZ(), SEES, e -> e instanceof Player q && q.isAlive() && !q.isSpectator() && !light(q).isEmpty());
            if (p == null) {
                if (act() != 0) act(0);
                if (--lives <= 0) {
                    discard();
                    return;
                }
                double a = tickCount * 0.05 + getId();
                if (tickCount % 20 == 0 || perch == null) perch = position().add(Math.cos(a) * 4, (random.nextDouble() - 0.5) * 2, Math.sin(a) * 4);
                to(perch, 0.12);
                return;
            }
            perch = null;
            boolean left = light(p) == p.getOffhandItem();
            Vec3 hand = p.position().add(Vec3.directionFromRotation(0, p.yBodyRot).scale(0.55)).add(Vec3.directionFromRotation(0, p.yBodyRot + (left ? -90 : 90)).scale(0.38)).add(0, 0.95, 0);
            double b = getId() * 2.4;
            Vec3 spot = hand.add(Math.cos(b) * 0.2, 0.12 * (getId() % 3) - 0.1, Math.sin(b) * 0.2);
            if (act() == 0) {
                double w = tickCount * 0.4 + getId();
                double d = position().distanceTo(spot);
                to(spot.add(Math.cos(w) * Math.min(1.2, d * 0.2), Math.sin(w * 1.3) * Math.min(0.8, d * 0.15), Math.sin(w) * Math.min(1.2, d * 0.2)), 0.26);
                if (d < 0.6) act(LAND);
                return;
            }
            // It goes where the hand goes, unless the hand goes fast.
            if (position().distanceTo(spot) > 1.4) {
                act(0);
                return;
            }
            setDeltaMovement(spot.subtract(position()).scale(0.6));
            needsSync = true;
            turn(hand.subtract(position()), 30);
            if (act() == LAND) {
                if (at >= 10) act(CLING);
                return;
            }
            if (at % 20 != 19) return;
            List<DrownedMoth> on = level.getEntitiesOfClass(DrownedMoth.class, p.getBoundingBox().inflate(1.5), m -> m.act() == CLING && m.at >= OUT);
            if (on.size() < ENOUGH) return;
            out(level, p, hand);
        }

        private static void out(ServerLevel level, Player p, Vec3 hand) {
            ItemStack s = light(p);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, hand.x, hand.y, hand.z, 10, 0.1, 0.1, 0.1, 0.02);
            level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, p.getSoundSource(), 0.8f, 0.8f);
            // The torch is spent. Anything better only needs a while to dry.
            if (s.is(Items.TORCH) || s.is(Items.SOUL_TORCH) || s.is(Items.COPPER_TORCH)) {
                s.consume(1, p);
                ItemStack stick = new ItemStack(Items.STICK);
                if (!p.addItem(stick)) p.spawnAtLocation(level, stick);
            }
            p.getCooldowns().addCooldown(s.isEmpty() ? new ItemStack(Items.TORCH) : s, 200);
            for (DrownedMoth m : level.getEntitiesOfClass(DrownedMoth.class, p.getBoundingBox().inflate(3))) {
                m.lives = 100 + m.random.nextInt(100);
                m.act(0);
            }
        }
    }
}
