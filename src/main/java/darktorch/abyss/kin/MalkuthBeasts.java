package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Kingdom;
import darktorch.abyss.Malkuth;
import darktorch.abyss.PitchBlock;
import darktorch.abyss.Slabs;
import darktorch.abyss.Tiferet;
import darktorch.abyss.mob.FloorDamage;
import darktorch.abyss.mob.GevurahBeasts;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Malkuth's own animals: the ones Isaiah leaves living in Edom once everybody has gone. Each has one thing it does about a light. */
public final class MalkuthBeasts {
    private MalkuthBeasts() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Jackal>> JACKAL = type("jackal", Jackal::new, MobCategory.MONSTER, 0.7f, 1.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<ArrowSnake>> ARROW_SNAKE = type("arrow_snake", ArrowSnake::new, MobCategory.MONSTER, 0.8f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<HairyOne>> HAIRY_ONE = type("hairy_one", HairyOne::new, MobCategory.MONSTER, 0.9f, 2);
    public static final DeferredHolder<EntityType<?>, EntityType<ScreechOwl>> SCREECH_OWL = type("screech_owl", ScreechOwl::new, MobCategory.CREATURE, 0.6f, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<Vulture>> VULTURE = type("vulture", Vulture::new, MobCategory.CREATURE, 0.8f, 1.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<RustOstrich>> RUST_OSTRICH = type("rust_ostrich", RustOstrich::new, MobCategory.CREATURE, 0.9f, 2.4f);

    static {
        for (var type : List.of(JACKAL, ARROW_SNAKE, HAIRY_ONE, SCREECH_OWL, VULTURE, RUST_OSTRICH))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, MobCategory kind, float w, float h) {
        return TYPES.register(id, key -> {
            var of = EntityType.Builder.of(make, kind).sized(w, h).eyeHeight(h * 0.85f).clientTrackingRange(8);
            return (kind == MobCategory.MONSTER ? of.notInPeaceful() : of).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(MalkuthBeasts::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(JACKAL.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(ARROW_SNAKE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ATTACK_DAMAGE, 14).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(HAIRY_ONE.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 56).add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(SCREECH_OWL.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.MOVEMENT_SPEED, 0.2).build());
        event.put(VULTURE.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.2).build());
        event.put(RUST_OSTRICH.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 1.2).build());
    }

    // ---- Where they come ----

    private static final int EVERY = 100;
    private static final double COUNTED = 80, ROOST = 56;

    private static AABB round(LivingEntity e, double far) {
        return new AABB(e.position(), e.position()).inflate(far);
    }

    private static int count(ServerLevel level, LivingEntity round, Class<? extends Mob> kind) {
        return level.getEntitiesOfClass(kind, round(round, COUNTED)).size();
    }

    /** The harmless three. They come in the dark like everything here, but they don't come for you. */
    static void tick(ServerLevel level, ServerPlayer p) {
        if ((level.getGameTime() + p.getId() * 7L) % EVERY != 0) return;
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return;      // Only the Abyss has one.
        RandomSource r = level.getRandom();
        Kingdom land = map.kingdom;
        Vec3 v = Slabs.virtual(p.position());
        double dx = p.getX() - v.x, dz = p.getZ() - v.z;
        // Owls roost over real light: temples, and the rims of the pits. Walk towards the screaming and you come to one.
        if (count(level, p, ScreechOwl.class) < 2) {
            Vec3 roost = null;
            for (Kingdom.Site s : land.sites(v.x - ROOST, v.z - ROOST, v.x + ROOST, v.z + ROOST)) if (s.kind() == Kingdom.Kind.TEMPLE) roost = new Vec3(s.x() + dx, s.y(), s.z() + dz);
            for (Kingdom.Pit pit : land.pits(land.altar(v.x, v.z))) {
                double a = Math.atan2(v.z - pit.z(), v.x - pit.x()), out = pit.half() + 4;
                Vec3 rim = new Vec3(pit.x() + Math.cos(a) * out, 0, pit.z() + Math.sin(a) * out);
                if (rim.subtract(v.x, 0, v.z).horizontalDistance() < ROOST) roost = new Vec3(rim.x + dx, land.top(rim.x, rim.z), rim.z + dz);
            }
            if (roost != null) {
                BlockPos at = dark(level, p, BlockPos.containing(roost), 9, 12, r);
                if (at != null) SCREECH_OWL.get().spawn(level, at.above(3), EntitySpawnReason.NATURAL);
            }
        }
        // Every one with her mate.
        if (r.nextInt(5) == 0 && count(level, p, Vulture.class) == 0) {
            BlockPos at = dark(level, p, p.blockPosition(), 36, 20, r);
            if (at != null) for (int k = 0; k < 2; k++) VULTURE.get().spawn(level, at.offset(k * 2, 5, 0), EntitySpawnReason.NATURAL);
        }
        if (r.nextInt(3) == 0 && land.ground(v.x, v.z).quarter() == Kingdom.Quarter.RUSSET && count(level, p, RustOstrich.class) == 0) {
            // Where they land has to be desert too, not just where you stand.
            BlockPos at = dark(level, p, p.blockPosition(), 40, 22, r);
            if (at != null && !russet(land, at)) at = null;
            if (at != null) for (int k = 0, n = 2 + r.nextInt(2); k < n; k++) {
                BlockPos one = k == 0 ? at : GevurahBeasts.floor(level, at.offset(r.nextInt(7) - 3, 4, r.nextInt(7) - 3), 9);
                if (one != null && russet(land, one)) RUST_OSTRICH.get().spawn(level, one, EntitySpawnReason.NATURAL);
            }
        }
    }

    static boolean russet(Kingdom land, BlockPos at) {
        return land.ground(Slabs.virtualX(at.getX()), Slabs.virtualZ(at.getZ())).quarter() == Kingdom.Quarter.RUSSET;
    }

    /** Unlit ground near a place, and not near the player. */
    private static @Nullable BlockPos dark(ServerLevel level, ServerPlayer p, BlockPos near, int wide, int least, RandomSource r) {
        for (int tries = 0; tries < 8; tries++) {
            BlockPos at = GevurahBeasts.floor(level, near.offset(r.nextInt(wide * 2 + 1) - wide, 12, r.nextInt(wide * 2 + 1) - wide), 28);
            if (at != null && at.distToCenterSqr(p.position()) > least * least && level.getBrightness(LightLayer.BLOCK, at) == 0 && !(level.getBlockState(at.below()).getBlock() instanceof PitchBlock)) return at;
        }
        return null;
    }

    /** A share of what the floor would have sent anyway is its own animals instead: hairy ones by the towns, jackals on open ground, and snakes in the fen and the sand. */
    static final int SHARE = 35;

    /** Puts one lot of them at a place that has been found fit, unless there's a lot of them there already. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room) {
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return false;
        Kingdom land = map.kingdom;
        double x = Slabs.virtualX(at.getX()), z = Slabs.virtualZ(at.getZ());
        boolean town = land.sites(x - 48, z - 48, x + 48, z + 48).stream().anyMatch(s -> s.kind() == Kingdom.Kind.TOWN || s.kind() == Kingdom.Kind.CITY);
        Kingdom.Quarter in = land.ground(x, z).quarter();
        EntityType<? extends Mob> what = town ? HAIRY_ONE.get() : in == Kingdom.Quarter.FEN || in == Kingdom.Quarter.RUSSET ? ARROW_SNAKE.get() : JACKAL.get();
        if (!level.getEntitiesOfClass(Mob.class, new AABB(at).inflate(COUNTED), m -> m.getType() == what).isEmpty()) return false;
        for (int k = 0, n = Math.min(room, town ? 2 : what == JACKAL.get() ? 3 : 1); k < n; k++) {
            BlockPos one = k == 0 ? at : GevurahBeasts.floor(level, at.offset(r.nextInt(7) - 3, 4, r.nextInt(7) - 3), 9);
            if (one != null) what.spawn(level, one, EntitySpawnReason.NATURAL);
        }
        return true;
    }

    static boolean fights(Mob m) {
        return m instanceof Jackal || m instanceof ArrowSnake || m instanceof HairyOne;
    }

    /** Vultures over somebody. Everything else on the plain can read that too. */
    static boolean marked(ServerLevel level, Player p) {
        return !level.getEntitiesOfClass(Vulture.class, round(p, 32), w -> w.over == p).isEmpty();
    }

    static void clear() {
        ROBBED.clear();
    }

    // ---- What they have in common ----

    private static @Nullable Player prey(ServerLevel level, Mob me, double far) {
        Player best = null;
        for (Player p : level.players()) if (AbyssRules.canHurt(p) && p.distanceToSqr(me) < far * far && (best == null || p.distanceToSqr(me) < best.distanceToSqr(me))) best = p;
        return best;
    }

    private static boolean lit(ServerLevel level, LivingEntity e) {
        return Math.max(level.getBrightness(LightLayer.BLOCK, e.blockPosition()), level.getBrightness(LightLayer.BLOCK, BlockPos.containing(e.getEyePosition()))) >= 5;
    }

    private static void go(Mob me, Vec3 to, double speed) {
        if (me.tickCount % 8 == me.getId() % 8 || me.getNavigation().isDone()) me.getNavigation().moveTo(to.x, to.y, to.z, speed);
    }

    private static void away(Mob me, Vec3 from, double speed) {
        if (!me.getNavigation().isDone()) return;
        Vec3 to = DefaultRandomPos.getPosAway((net.minecraft.world.entity.PathfinderMob) me, 18, 7, from);
        if (to != null) me.getNavigation().moveTo(to.x, to.y, to.z, speed);
    }

    /** Whether something is within reach, and not behind it. */
    private static boolean before(Mob me, LivingEntity e, double reach) {
        Vec3 way = e.position().subtract(me.position());
        return Math.abs(way.y) < 2.5 && way.horizontalDistance() < reach + e.getBbWidth() / 2 && (way.horizontalDistance() < 0.8 || way.multiply(1, 0, 1).normalize().dot(Vec3.directionFromRotation(0, me.yBodyRot)) > 0.35);
    }

    private static void sound(Mob me, SoundEvent what, float loud, float high) {
        me.level().playSound(null, me.getX(), me.getEyeY(), me.getZ(), what, me instanceof Monster ? SoundSource.HOSTILE : SoundSource.NEUTRAL, loud, high);
    }

    // ---- Jackals ----

    /** A pack walks round the edge of your light and never comes into it. When the light fails they call, and then they come. */
    public static class Jackal extends Fighter {
        public static final int RUSH = 1, BITE = 2, CALL = 3;
        /** How far off they walk, how long they give you after they call, and when in a bite the teeth meet. */
        private static final double RING = 13;
        private static final int CALLS = 40, BITES = 16, LANDS = 5;
        private int dark, leaves, back;

        public Jackal(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
        }

        @Override
        public int dies() {
            return 20;
        }

        @Override
        protected void step(ServerLevel level) {
            Player p = prey(level, this, 40);
            // They go before something worse comes, and that's the only warning of it.
            if (leaves == 0 && tickCount % 20 == 0 && !level.getEntitiesOfClass(MalkuthMobs.DarkWalker.class, round(this, 26), w -> !w.caught()).isEmpty()) {
                leaves = 1;
                sound(this, SoundEvents.FOX_HURT, 1.2f, 0.7f);
            }
            if (leaves > 0) {
                if (act() != 0) act(0);
                away(this, p == null ? position() : p.position(), 1.7);
                if (++leaves > 160 && (p == null || p.distanceToSqr(this) > 24 * 24)) discard();
                return;
            }
            if (p == null) {
                dark = 0;
                if (act() != 0) act(0);
                if (random.nextInt(120) == 0) away(this, position(), 0.8);
                return;
            }
            boolean lit = lit(level, p);
            dark = lit ? 0 : dark + 1;
            if (back > 0) back--;
            getLookControl().setLookAt(p, 30, 30);
            double d = distanceTo(p);
            switch (act()) {
                case CALL -> {
                    getNavigation().stop();
                    turn(p.position().subtract(position()), 12);
                    if (at == 6) sound(this, SoundEvents.FOX_SCREECH, 2, 0.6f);
                    if (at >= CALLS) act(0);
                }
                case BITE -> {
                    turn(p.position().subtract(position()), 20);
                    if (at == LANDS && before(this, p, 2.1)) doHurtTarget(level, p);
                    if (at >= BITES) {
                        act(0);
                        back = 14;
                    }
                }
                default -> {
                    boolean cornered = hurtTime > 0 && d < 3;
                    if ((!lit && dark > CALLS || cornered) && d < 2.2 && back == 0) {
                        getNavigation().stop();
                        act(BITE);
                        sound(this, SoundEvents.FOX_BITE, 1.2f, 0.7f);
                    } else if (!lit && dark > CALLS && back == 0) {
                        if (act() != RUSH) act(RUSH);
                        go(this, p.position(), 1.55);
                    } else {
                        if (act() == RUSH) act(0);
                        // One of them says it for all of them.
                        if (dark == 1 && d < 30 && level.getEntitiesOfClass(Jackal.class, round(this, 20), j -> j.act() == CALL).isEmpty()) {
                            act(CALL);
                            return;
                        }
                        Vec3 out = position().subtract(p.position());
                        double a = Math.atan2(out.z, out.x) + (getId() % 2 == 0 ? 0.45 : -0.45);
                        go(this, p.position().add(Math.cos(a) * RING, 0, Math.sin(a) * RING), d < RING - 4 ? 1.5 : 1);
                    }
                }
            }
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.FOX_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.FOX_DEATH;
        }

        @Override
        protected @Nullable SoundEvent getAmbientSound() {
            return SoundEvents.FOX_AGGRO;
        }

        @Override
        public float getVoicePitch() {
            return 0.7f;
        }
    }

    // ---- The arrow snake ----

    /** It lies outside your light, drawn, and lets itself go once. After that it's a snake with its mouth stuck open. */
    public static class ArrowSnake extends Fighter {
        public static final int LOOSE = 1, SPENT = 2, CRAWL = 3;
        private static final double FAR = 13;
        /** When it has its mark and won't change it, when it goes, how long it flies, and how long it's no use for anything. */
        private static final int MARKS = 3, GOES = 8, FLIES = 10, SPENDS = 80, CRAWLS = 70;
        private Vec3 way = Vec3.ZERO;
        private int rest;
        private boolean struck;

        public ArrowSnake(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {}

        @Override
        public int dies() {
            return 26;
        }

        @Override
        public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
            return false;
        }

        @Override
        protected void step(ServerLevel level) {
            if (rest > 0) rest--;
            Player p = prey(level, this, 24);
            switch (act()) {
                case LOOSE -> {
                    if (at <= MARKS && p != null) {
                        way = p.getEyePosition().add(0, -0.7, 0).subtract(position()).normalize();
                        turn(way, 60);
                    }
                    if (at == GOES) sound(this, SoundEvents.ARROW_SHOOT, 1.2f, 0.7f);
                    if (at < GOES) return;
                    setNoGravity(true);
                    setDeltaMovement(way.scale(1.35));
                    needsSync = true;
                    if (!struck) for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.35).expandTowards(getDeltaMovement()), e -> e instanceof Player && AbyssRules.canHurt(e))) {
                        struck = true;
                        if (doHurtTarget(level, e)) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100), this);
                        break;
                    }
                    if (struck || at >= GOES + FLIES || at > GOES && (horizontalCollision || onGround() && way.y < -0.15)) spend();
                }
                case SPENT -> {
                    if (at >= SPENDS) act(CRAWL);
                }
                case CRAWL -> {
                    away(this, p == null ? position() : p.position(), 1);
                    if (at >= CRAWLS && level.getBrightness(LightLayer.BLOCK, blockPosition()) == 0 || at >= CRAWLS * 4) {
                        getNavigation().stop();
                        act(0);
                        rest = 30;
                    }
                }
                default -> {
                    if (p == null) return;
                    double d = distanceTo(p);
                    turn(p.position().subtract(position()), 4);
                    if (rest == 0 && d < FAR && getSensing().hasLineOfSight(p)) {
                        struck = false;
                        act(LOOSE);
                        sound(this, SoundEvents.CAT_HISS_BABY.value(), 1.4f, 0.5f);
                    }
                }
            }
        }

        private void spend() {
            setNoGravity(false);
            setDeltaMovement(getDeltaMovement().scale(0.1));
            act(SPENT);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            return super.hurtServer(level, source, act() == SPENT ? amount * 2 : amount);
        }

        /** With its mouth open, there's a drop on the tooth for one arrow. */
        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            if (act() != SPENT || !held.is(Items.ARROW)) return super.mobInteract(player, hand);
            if (!level().isClientSide()) {
                ItemStack tipped = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.STRONG_POISON);
                held.consume(1, player);
                if (!player.getInventory().add(tipped)) player.drop(tipped, false, net.minecraft.util.Prediction.SERVER_ONLY);
                sound(this, SoundEvents.BOTTLE_FILL, 1, 1.4f);
                act(CRAWL);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.CAT_HISS_BABY.value();
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SILVERFISH_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.7f;
        }
    }

    // ---- The hairy ones ----

    /** They dance where nobody sees. One that sees you calls to his fellow, and his fellow comes, unless something shuts him up first. */
    public static class HairyOne extends Fighter {
        public static final int CALL = 1, BUTT = 2, DANCE = 3;
        /** How near they mind you, how many there can be round you, and the ticks of the call and the blow. */
        private static final double SEES = 18;
        private static final int MOST = 4, OPENS = 10, CALLS = 44, HITS = 9, BUTTS = 24;
        /** The calls he has in him. One who came to a call has none, or there'd be no end of them. */
        private int calls = 2, rest;

        public HairyOne(EntityType<? extends Monster> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
        }

        @Override
        public int dies() {
            return 20;
        }

        @Override
        protected void step(ServerLevel level) {
            if (rest > 0) rest--;
            Player p = prey(level, this, getTarget() == null ? SEES : 32);
            if (p != null && getTarget() == null && !getSensing().hasLineOfSight(p) && hurtTime == 0) p = null;
            setTarget(p);
            if (p == null) {
                boolean company = level.getEntitiesOfClass(HairyOne.class, round(this, 9)).size() > 1;
                if (act() == 0 && getNavigation().isDone()) {
                    if (company && random.nextInt(40) == 0) act(DANCE);
                    else if (random.nextInt(140) == 0) away(this, position(), 0.7);
                } else if (act() == DANCE) {
                    setYRot(getYRot() + 3);
                    yBodyRot = getYRot();
                    if (at > 36 * 6) act(0);
                } else if (act() != 0 && at > CALLS) act(0);
                return;
            }
            getLookControl().setLookAt(p, 30, 30);
            double d = distanceTo(p);
            switch (act()) {
                case CALL -> {
                    getNavigation().stop();
                    if (at == OPENS) sound(this, SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 3, 0.55f);
                    if (at < CALLS) return;
                    act(0);
                    rest = 160;
                    calls--;
                    answer(level, p);
                }
                case BUTT -> {
                    if (at < HITS - 3) turn(p.position().subtract(position()), 14);
                    if (at == HITS) {
                        Vec3 on = Vec3.directionFromRotation(0, yBodyRot);
                        setDeltaMovement(on.x * 0.5, getDeltaMovement().y, on.z * 0.5);
                        if (before(this, p, 2.9) && doHurtTarget(level, p)) {
                            p.push(on.x * 1.3, 0.35, on.z * 1.3);
                            p.needsSync = true;
                            sound(this, SoundEvents.GOAT_SCREAMING_RAM_IMPACT, 1.5f, 0.7f);
                        }
                    }
                    if (at >= BUTTS) act(0);
                }
                default -> {
                    if (act() == DANCE) act(0);
                    if (calls > 0 && rest == 0 && d > 5 && count(level, p, HairyOne.class) < MOST) {
                        act(CALL);
                        return;
                    }
                    if (d < 2.4) {
                        getNavigation().stop();
                        act(BUTT);
                    } else go(this, p.position(), 1.15);
                }
            }
        }

        private void answer(ServerLevel level, Player p) {
            for (int k = 0; k < 12; k++) {
                double a = random.nextDouble() * Math.PI * 2;
                BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(getX() + Math.cos(a) * 10, getY() + 5, getZ() + Math.sin(a) * 10), 12);
                if (at == null || at.distToCenterSqr(p.position()) < 64 || level.getBrightness(LightLayer.BLOCK, at) > 3) continue;
                HairyOne he = HAIRY_ONE.get().spawn(level, at, EntitySpawnReason.REINFORCEMENT);
                if (he == null) return;
                he.calls = 0;
                sound(he, SoundEvents.GOAT_SCREAMING_AMBIENT, 2.5f, 0.6f);
                return;
            }
        }

        /** Struck in the middle of it, he shuts both his mouths, and nobody comes. */
        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            boolean hurt = super.hurtServer(level, source, amount);
            if (hurt && act() == CALL) {
                act(0);
                rest = 160;
            } else if (hurt && act() == DANCE) act(0);
            return hurt;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.GOAT_SCREAMING_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.GOAT_SCREAMING_DEATH;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.GOAT_AMBIENT;
        }

        @Override
        public float getVoicePitch() {
            return 0.6f;
        }
    }

    // ---- The screech owl ----

    /** When each player last had a light taken. */
    private static final Map<UUID, Long> ROBBED = new HashMap<>();
    private static final int LEAVES_ALONE = 4800;

    /** Hers. It screams, and then it comes for what's in your hand, and puts it down a long way off in the dark, still burning. */
    public static class ScreechOwl extends Winged {
        public static final int FLY = 1, SNATCH = 2, SCREECH = 3;
        private static final int SCREAMS = 32, SHUTS = 10, SNATCHES = 22, PUTS_DOWN = 240;
        /** A light carries a long way down here. */
        private static final double SEES = 44;
        private @Nullable Player mark;
        private @Nullable BlockPos glow;
        /** Where it goes with what it took: out in front of whoever it was, so that they watch it go. */
        private @Nullable Vec3 off;
        /** Who it can hear and is trying to get a sight of. */
        private @Nullable Player after;
        private int chase, carried;

        public ScreechOwl(EntityType<? extends Animal> type, Level level) {
            super(type, level);
            setGuaranteedDrop(EquipmentSlot.MAINHAND);
        }

        @Override
        public int dies() {
            return 20;
        }

        @Override
        public int getMaxHeadYRot() {
            return 160;
        }

        private boolean laden() {
            return !getMainHandItem().isEmpty();
        }

        /** The hand somebody has a light in, that isn't the only one of its kind. */
        private static @Nullable InteractionHand hand(Player p) {
            for (InteractionHand h : InteractionHand.values()) if (Tiferet.shines(p.getItemInHand(h)) && p.getItemInHand(h).getMaxStackSize() > 1) return h;
            return null;
        }

        private static boolean fair(Player p) {
            Long last = ROBBED.get(p.getUUID());
            long now = p.level().getGameTime();
            return AbyssRules.canHurt(p) && hand(p) != null && (last == null || now - last > LEAVES_ALONE || now < last);
        }

        /** Somewhere it can see whoever it's after from, or at least near them. */
        private @Nullable Vec3 inView(ServerLevel level) {
            if (after == null || !after.isAlive() || after.level() != level || !fair(after) || distanceToSqr(after) > SEES * SEES) {
                after = null;
                return null;
            }
            Vec3 at = inSightOf(level, after, 7, 15, 12);
            return at != null ? at : somewhere(level, after.position(), 7, 15, 12);
        }

        @Override
        protected void step(ServerLevel level) {
            shine(level);
            if (laden()) carried++;
            switch (act()) {
                case SCREECH -> {
                    if (at == 4) sound(this, SoundEvents.FOX_SCREECH, 3, 1.5f);
                    if (mark != null) turn(mark.position().subtract(position()), 20);
                    if (at < SCREAMS) return;
                    act(mark == null ? 0 : FLY);
                    chase = 0;
                }
                case SNATCH -> {
                    if (mark != null && at <= SHUTS) to(mark.getEyePosition().add(mark.getLookAngle().multiply(1, 0, 1).normalize().scale(1.5)).add(0, -0.9, 0), 0.6);
                    if (at == SHUTS && mark != null && fair(mark) && distanceToSqr(mark.getEyePosition().add(0, -0.7, 0)) < 9) take(mark);
                    if (at > SHUTS) setDeltaMovement(getDeltaMovement().add(0, 0.03, 0));
                    if (at < SNATCHES) return;
                    mark = null;
                    perch = null;
                    act(FLY);
                }
                case FLY -> {
                    if (mark != null) {
                        if (!mark.isAlive() || mark.level() != level || !fair(mark) || ++chase > 200 || distanceToSqr(mark) > 60 * 60) mark = null;
                        else if (to(mark.getEyePosition(), 0.55) < 3) act(SNATCH);
                        return;
                    }
                    // It couldn't get to the last one, and there's somebody it still can't see.
                    if (perch == null && !laden()) perch = inView(level);
                    if (perch == null) perch = laden() ? somewhere(level, off == null ? position() : off, 0, 10, 10) : somewhere(level, position(), 8, 22, 14);
                    if (perch != null && level.getBlockState(BlockPos.containing(perch).below()).getBlock() instanceof PitchBlock) perch = null;
                    if (perch == null && laden() && off != null && random.nextInt(20) == 0) off = null;
                    if (perch == null) to(position().add(getLookAngle().x * 3, 0.4, getLookAngle().z * 3), 0.3);
                    boolean there = perch != null && sit(0.5);
                    if (laden() && (there || carried > PUTS_DOWN)) putDown(level);
                    if (there) {
                        after = null;
                        act(0);
                    }
                }
                default -> {
                    if (perch == null) {
                        act(FLY);
                        return;
                    }
                    Player p = null;
                    // Not whoever is nearest: the nearest of those with something it wants.
                    for (Player one : level.players()) if (one.distanceToSqr(this) < SEES * SEES && fair(one) && (p == null || one.distanceToSqr(this) < p.distanceToSqr(this))) p = one;
                    Player watched = p != null ? p : level.getNearestPlayer(this, SEES);
                    if (watched != null) getLookControl().setLookAt(watched, 14, 40);
                    if (at > 60 && p != null && getSensing().hasLineOfSight(p)) {
                        mark = p;
                        act(SCREECH);
                    } else if (at > 60 && p != null && random.nextInt(60) == 0) {
                        // It can hear there's somebody, and goes where it can see them.
                        after = p;
                        perch = inView(level);
                        act(FLY);
                    } else if (random.nextInt(500) == 0) {
                        mark = null;
                        act(SCREECH);
                    } else if (random.nextInt(1600) == 0) {
                        perch = null;
                        act(FLY);
                    }
                }
            }
        }

        private void take(Player p) {
            InteractionHand h = hand(p);
            if (h == null) return;
            setItemSlot(EquipmentSlot.MAINHAND, p.getItemInHand(h).copy());
            p.setItemInHand(h, ItemStack.EMPTY);
            ROBBED.put(p.getUUID(), level().getGameTime());
            carried = 0;
            off = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(26));
            sound(this, SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.5f, 0.6f);
        }

        private void putDown(ServerLevel level) {
            ItemStack what = getMainHandItem();
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            ItemEntity it = spawnAtLocation(level, what);
            if (it != null) it.setUnlimitedLifetime();
            unshine(level);
            PassingLightBlock.put(level, blockPosition(), 600);
        }

        /** What it has is still alight, so you can see where it's going with it. */
        private void shine(ServerLevel level) {
            if (tickCount % 3 != 0) return;
            BlockPos now = laden() ? blockPosition() : null;
            if (java.util.Objects.equals(now, glow)) {
                if (now != null) PassingLightBlock.put(level, now, 10);
                return;
            }
            unshine(level);
            if (now != null && PassingLightBlock.put(level, now, 10)) glow = now;
        }

        private void unshine(ServerLevel level) {
            if (glow != null) PassingLightBlock.clear(level, glow);
            glow = null;
        }

        @Override
        public void remove(RemovalReason reason) {
            if (level() instanceof ServerLevel level) unshine(level);
            super.remove(reason);
        }

        /** Hit it and it drops what it has. */
        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            boolean hurt = super.hurtServer(level, source, amount);
            if (hurt && isAlive()) {
                if (laden()) putDown(level);
                mark = null;
                after = null;
                perch = null;
                act(FLY);
            }
            return hurt;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !laden() && super.removeWhenFarAway(distance);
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
            return 0.6f;
        }
    }

    // ---- Vultures ----

    /** Always two. They go round over whatever is badly hurt, and it might be you. */
    public static class Vulture extends Winged {
        public static final int SOAR = 1, LAND = 2, FEED = 3;
        private static final int LANDS = 30, FEEDS = 102;
        @Nullable LivingEntity over;
        private int about;

        public Vulture(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public int dies() {
            return 20;
        }

        /** Whether somebody looks as if they won't be long. */
        private static boolean failing(LivingEntity e) {
            return e.isAlive() && !(e instanceof Vulture) && e.getHealth() < e.getMaxHealth() * 0.4f && (!(e instanceof Player) || AbyssRules.canHurt(e));
        }

        @Override
        protected void step(ServerLevel level) {
            if ((tickCount + getId()) % 20 == 0) {
                LivingEntity was = over;
                over = null;
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, round(this, 44), Vulture::failing)) if (over == null || e instanceof Player && !(over instanceof Player) || e == was) over = e;
                if (over != null && was == null) {
                    sound(this, SoundEvents.PHANTOM_AMBIENT, 2, 0.6f);
                    perch = null;
                    if (act() != SOAR) act(SOAR);
                }
            }
            switch (act()) {
                case SOAR -> {
                    if (over != null) {
                        // The two of them keep across from each other.
                        double a = level.getGameTime() * 0.05 + (getId() % 2) * Math.PI;
                        to(over.position().add(Math.cos(a) * 8, 10, Math.sin(a) * 8), 0.5);
                        about = 40;
                    } else if (--about > 0) {
                        double a = level.getGameTime() * 0.04 + (getId() % 2) * Math.PI;
                        Vec3 mid = perch == null ? position() : perch;
                        to(mid.add(Math.cos(a) * 9, 12, Math.sin(a) * 9), 0.45);
                    } else {
                        if (perch == null) perch = somewhere(level, position(), 0, 16, 6);
                        if (perch == null) about = 60;
                        else if (sit(0.45)) act(LAND);
                    }
                }
                case LAND -> {
                    if (at >= LANDS) act(random.nextBoolean() ? FEED : 0);
                }
                case FEED -> {
                    if (at % 34 == 12) sound(this, SoundEvents.PARROT_EAT, 0.8f, 0.5f);
                    if (at >= FEEDS) act(0);
                }
                default -> {
                    Player p = level.getNearestPlayer(this, 6);
                    if (perch == null || p != null && !p.isSpectator() || random.nextInt(600) == 0) {
                        act(SOAR);
                        about = 160 + random.nextInt(200);
                    }
                }
            }
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            if (act() != SOAR) {
                act(SOAR);
                about = 200;
            }
            return super.hurtServer(level, source, amount);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.PHANTOM_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.PHANTOM_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.6f;
        }
    }

    // ---- The ostrich ----

    /** It doesn't mind you. It can't abide a light on the ground: it kicks it out, and swallows what's left of it. */
    public static class RustOstrich extends Quiet {
        public static final int KICK = 1, PECK = 2;
        private static final int LANDS = 8, KICKS = 19, SWALLOWS = 24, ANGRY = 200;
        private static final double SEES = 26;
        private @Nullable BlockPos light;
        private int cross;

        public RustOstrich(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8) {
                @Override
                public boolean canUse() {
                    return light == null && cross == 0 && act() == 0 && super.canUse();
                }

                @Override
                public boolean canContinueToUse() {
                    return light == null && cross == 0 && super.canContinueToUse();
                }
            });
        }

        @Override
        public int dies() {
            return 20;
        }

        @Override
        protected void step(ServerLevel level) {
            if (cross > 0) cross--;
            LivingEntity foe = cross > 0 ? getLastHurtByMob() : null;
            if (foe != null && (!foe.isAlive() || !AbyssRules.canHurt(foe) || foe.distanceToSqr(this) > 30 * 30)) foe = null;
            switch (act()) {
                case KICK -> {
                    getNavigation().stop();
                    if (at < LANDS - 2) turn((foe != null ? foe.position() : light != null ? Vec3.atCenterOf(light) : position()).subtract(position()), 25);
                    if (at == LANDS) kick(level, foe);
                    if (at >= KICKS) act(light != null && foe == null ? PECK : 0);
                }
                case PECK -> {
                    if (at == 6 && light != null && level.getBlockState(light).is(AbyssBlocks.SPENT_TORCH.get())) level.removeBlock(light, false);
                    if (at == 16) sound(this, SoundEvents.CAMEL_EAT, 1.2f, 0.7f);
                    if (at < SWALLOWS) return;
                    light = null;
                    act(0);
                }
                default -> {
                    if (foe != null) {
                        light = null;
                        if (distanceTo(foe) < 2.7) act(KICK);
                        else go(this, foe.position(), 1.6);
                        return;
                    }
                    if (tickCount % 20 == getId() % 20) light = Malkuth.nearestSet(level, position(), SEES);
                    if (light == null) return;
                    Vec3 to = Vec3.atBottomCenterOf(light);
                    if (to.subtract(position()).horizontalDistance() < 1.9 && Math.abs(to.y - getY()) < 2.5) act(KICK);
                    else go(this, to, 1.4);
                }
            }
        }

        private void kick(ServerLevel level, @Nullable LivingEntity foe) {
            sound(this, SoundEvents.CAMEL_DASH, 1.4f, 0.7f);
            if (foe != null) {
                if (!before(this, foe, 3) || !foe.hurtServer(level, level.damageSources().mobAttack(this), FloorDamage.pick(12f, 20f))) return;
                Vec3 on = Vec3.directionFromRotation(0, yBodyRot);
                foe.push(on.x * 1.6, 0.35, on.z * 1.6);
                foe.needsSync = true;
                return;
            }
            if (light == null) return;
            var s = level.getBlockState(light);
            if (!Malkuth.setDown(s) || Malkuth.kept(level, light)) return;
            level.sendParticles(ParticleTypes.LAVA, light.getX() + 0.5, light.getY() + 0.6, light.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.1);
            Malkuth.out(level, light, s);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            boolean hurt = super.hurtServer(level, source, amount);
            if (hurt && source.getEntity() instanceof LivingEntity) cross = ANGRY;
            return hurt;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.CAMEL_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.CAMEL_DEATH;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.CAMEL_AMBIENT;
        }

        @Override
        public float getVoicePitch() {
            return 0.7f;
        }
    }
}
