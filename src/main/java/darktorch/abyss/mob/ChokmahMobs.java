package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Chokmah's hostile creatures: the zombie, skeleton, spider and creeper in the floor's grey, each with one Ophan eye
 * somewhere on its body, and the lesser Ophanim. The eye sees half again as far as an ordinary mob, through walls and
 * through invisibility.
 */
public final class ChokmahMobs {
    private ChokmahMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    /** How much further than its ordinary kind each of them sees. */
    private static final double SIGHT = 1.5;

    public static final DeferredHolder<EntityType<?>, EntityType<GreyZombie>> ZOMBIE = type("grey_zombie", GreyZombie::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<GreySkeleton>> SKELETON = type("grey_skeleton", GreySkeleton::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<GreySpider>> SPIDER = type("grey_spider", GreySpider::new, 1.4f, 0.9f, 0.65f);
    /** Lies buried in Star Dust with only its specks showing, and rises when you come close (abyss-dimension-design.md, Chokmah). */
    public static final DeferredHolder<EntityType<?>, EntityType<Lidless>> LIDLESS = type("lidless", Lidless::new, 1.3f, 1.05f, 0.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<GreyCreeper>> CREEPER = type("grey_creeper", GreyCreeper::new, 0.6f, 1.7f, 1.45f);
    public static final DeferredHolder<EntityType<?>, EntityType<Backstabber>> BACKSTABBER = type("backstabber", Backstabber::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<LesserOphan>> LESSER_OPHAN = TYPES.register("lesser_ophan",
            key -> EntityType.Builder.of(LesserOphan::new, MobCategory.MONSTER).sized(1.1f, 1.1f).eyeHeight(0.55f).fireImmune().clientTrackingRange(8).updateInterval(2).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** Holds whoever falls through it. Its hub is what can be hit. */
    public static final DeferredHolder<EntityType<?>, EntityType<LiftOphan>> LIFT_OPHAN = TYPES.register("lift_ophan",
            key -> EntityType.Builder.of(LiftOphan::new, MobCategory.MONSTER).sized(1.8f, 1.4f).eyeHeight(0.75f).fireImmune().clientTrackingRange(12).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    /** Chokmah's miniboss: a wheel of three burning rings, 2 by 2. */
    public static final DeferredHolder<EntityType<?>, EntityType<GreaterOphan>> GREATER_OPHAN = TYPES.register("greater_ophan",
            key -> EntityType.Builder.of(GreaterOphan::new, MobCategory.MONSTER).sized(2.2f, 2.2f).eyeHeight(1.1f).fireImmune().clientTrackingRange(10).updateInterval(1).notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** What the Ophanim throw. */
    public static final DeferredHolder<EntityType<?>, EntityType<WheelFire>> WHEEL_FIRE = TYPES.register("wheel_fire",
            key -> EntityType.Builder.<WheelFire>of(WheelFire::new, MobCategory.MISC).noLootTable().sized(0.3125f, 0.3125f).clientTrackingRange(4).updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        egg("grey_zombie", ZOMBIE);
        egg("grey_skeleton", SKELETON);
        egg("grey_spider", SPIDER);
        egg("grey_creeper", CREEPER);
        egg("lidless", LIDLESS);
        egg("backstabber", BACKSTABBER);
        egg("lesser_ophan", LESSER_OPHAN);
        egg("lift_ophan", LIFT_OPHAN);
        egg("greater_ophan", GREATER_OPHAN);
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful()
                .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    private static void egg(String id, DeferredHolder<EntityType<?>, ? extends EntityType<?>> type) {
        AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(id + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(ChokmahMobs::attributes);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> LiftOphans.forget());
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Backstabber::spare);
        GreaterOphans.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ZOMBIE.get(), Zombie.createAttributes().add(Attributes.FOLLOW_RANGE, 35 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(LIDLESS.get(), Zombie.createAttributes().add(Attributes.FOLLOW_RANGE, 35 * SIGHT).add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.25).build());
        event.put(SKELETON.get(), AbstractSkeleton.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(SPIDER.get(), Spider.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 20).build());
        event.put(CREEPER.get(), Creeper.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(BACKSTABBER.get(), Backstabber.createAttributes().build());
        event.put(LESSER_OPHAN.get(), LesserOphan.createAttributes().build());
        event.put(LIFT_OPHAN.get(), LiftOphan.createAttributes().build());
        event.put(GREATER_OPHAN.get(), GreaterOphan.createAttributes().build());
    }

    /** What an Ophan's eye picks out: the nearest player in range, whatever stands between and whatever they've drunk. */
    static class EyeGoal extends NearestAttackableTargetGoal<Player> {
        EyeGoal(Mob mob) {
            super(mob, Player.class, false);
        }

        @Override
        protected void findTarget() {
            target = ((ServerLevel) mob.level()).getNearestPlayer(TargetingConditions.forCombat().range(getFollowDistance()).ignoreLineOfSight().ignoreInvisibilityTesting(), mob);
        }
    }

    private static void eye(Mob mob, net.minecraft.world.entity.ai.goal.GoalSelector targets) {
        targets.removeAllGoals(g -> g instanceof NearestAttackableTargetGoal);
        targets.addGoal(2, new EyeGoal(mob));
    }

    /** Now and then one of them has found something to read, and then it wants nothing else. */
    public static class GreyZombie extends Zombie {
        /** Nobody rides in on a chicken. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            return super.finalizeSpawn(level, difficulty, reason, darktorch.abyss.mob.Riders.zombie(level, group));
        }

        private static final EntityDataAccessor<Boolean> READS = SynchedEntityData.defineId(GreyZombie.class, EntityDataSerializers.BOOLEAN);
        /** How many lines there are on scraps. */
        private static final int SCRAPS = 4;
        /** Whether it had a book once, and would take another. */
        private boolean robbed;

        public GreyZombie(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(READS, false);
        }

        public boolean reads() {
            return entityData.get(READS);
        }

        public void reads(boolean on) {
            entityData.set(READS, on);
            if (!on) return;
            robbed = false;
            setTarget(null);
            setAggressive(false);
            getNavigation().stop();
            setPersistenceRequired();
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            eye(this, targetSelector);
        }

        @Override
        protected boolean isImmobile() {
            return super.isImmobile() || reads();
        }

        @Override
        public boolean isBaby() {
            return !reads() && super.isBaby();
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        private static final String TITLE = "Of Making Many Books";

        private static boolean theirs(ItemStack stack) {
            var in = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
            return in != null && in.title().raw().equals(TITLE);
        }

        private static ItemStack theirs() {
            ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
            // The same leaf, over and over.
            var leaf = Filterable.<Component>passThrough(Component.translatable("book.darktorch.reader"));
            book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(TITLE), "?", 3, java.util.Collections.nCopies(6, leaf), true));
            return book;
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack held = player.getItemInHand(hand);
            boolean own = theirs(held), book = !own && held.is(ItemTags.BOOKSHELF_BOOKS) && !(held.getItem() instanceof darktorch.relic.PageItem);
            if (!reads() && !(robbed && (book || own)) || reads() && own) return super.mobInteract(player, hand);
            if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
            boolean had = reads();
            if (book || own) {
                held.consume(1, player);
                if (book) spawnAtLocation(level, scrap(random.nextInt(SCRAPS)));
                reads(true);
                playSound(SoundEvents.BOOK_PAGE_TURN, 1, 0.8f);
            } else {
                reads(false);
                robbed = true;
                setTarget(player);
                playSound(SoundEvents.ZOMBIE_AMBIENT, 1.2f, 0.6f);
            }
            ItemStack taken = theirs();
            if (had && !player.addItem(taken)) spawnAtLocation(level, taken);
            return InteractionResult.SUCCESS_SERVER;
        }

        /** What was between the pages. */
        public static ItemStack scrap(int k) {
            ItemStack scrap = new ItemStack(Items.PAPER);
            scrap.set(DataComponents.ITEM_NAME, Component.translatable("item.darktorch.scrap"));
            scrap.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.darktorch.scrap." + k))));
            return scrap;
        }

        /** Struck, it puts the book down and gets up. */
        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            boolean hurt = super.hurtServer(level, source, amount);
            if (hurt && reads()) {
                reads(false);
                robbed = true;
                spawnAtLocation(level, theirs());
                if (source.getEntity() instanceof LivingEntity e) setTarget(e);
            }
            return hurt;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putBoolean("Reads", reads());
            out.putBoolean("Robbed", robbed);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            entityData.set(READS, in.getBooleanOr("Reads", false));
            robbed = in.getBooleanOr("Robbed", false);
        }
    }

    /**
     * The Lidless. Spawned buried: it lies flat under the dust, so all that
     * shows is a patch of specks that don't twinkle. Nothing moves it and nothing hurts it there. A player within
     * {@link #NEAR} blocks, or a blow, and it climbs out over {@link #RISES} ticks, and from then on it is a grey zombie.
     */
    public static class Lidless extends GreyZombie {
        private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> RISE = net.minecraft.network.syncher.SynchedEntityData.defineId(Lidless.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
        /** How close, in blocks, wakes it. */
        public static final double NEAR = 3;
        /** How long climbing out takes, in ticks. */
        public static final int RISES = 20;
        /** -1 while it's buried, then ticks since it started rising. */
        private int risen = -1;

        public Lidless(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {
            super.defineSynchedData(b);
            b.define(RISE, -1);
        }

        @Override
        protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
            super.addAdditionalSaveData(out);
            out.putInt("darktorch_risen", risen);
        }

        @Override
        protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
            super.readAdditionalSaveData(in);
            risen = in.getIntOr("darktorch_risen", -1);
            entityData.set(RISE, risen);
        }

        public boolean buried() {
            int r = entityData.get(RISE);
            return r < 0;
        }

        /** How far out of the ground it is, from 0 (buried) to 1. */
        public float out(float partial) {
            int r = entityData.get(RISE);
            if (r < 0) return 0;
            return Math.min(1, (r + partial) / RISES);
        }

        public void rise() {
            if (risen >= 0) return;
            risen = 0;
            entityData.set(RISE, 0);
            playSound(net.minecraft.sounds.SoundEvents.ROOTED_DIRT_BREAK, 1, 0.6f);
        }

        @Override
        public boolean isNoAi() {
            return super.isNoAi() || risen < RISES;
        }

        @Override
        public boolean isPushable() {
            return !buried() && super.isPushable();
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide()) return;
            if (risen < 0) {
                setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
                if (tickCount % 5 == 0) {
                    Player p = level().getNearestPlayer(this, NEAR);
                    if (p != null && !p.isSpectator() && !p.isCreative()) rise();
                }
            } else if (risen < RISES) {
                risen++;
                entityData.set(RISE, risen);
                if (level() instanceof ServerLevel s && risen % 4 == 1)
                    s.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, darktorch.abyss.AbyssBlocks.STAR_DUST.get().defaultBlockState()), getX(), getY() + 0.1, getZ(), 12, 0.4, 0.1, 0.4, 0.05);
            }
        }

        @Override
        public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
            if (buried() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                if (source.getEntity() instanceof Player) rise();
                return false;
            }
            return super.hurtServer(level, source, amount);
        }

        @Override
        public boolean isBaby() {
            return false;
        }
    }

    public static class GreySkeleton extends Skeleton {
        public GreySkeleton(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            eye(this, targetSelector);
        }
    }

    public static class GreySpider extends Spider {
        /** Nobody rides one. */
        @Override
        public net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.@org.jspecify.annotations.Nullable SpawnGroupData group) {
            net.minecraft.world.entity.SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, group);
            darktorch.abyss.mob.Riders.spider(this);
            return out;
        }

        public GreySpider(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            eye(this, targetSelector);
        }
    }

    public static class GreyCreeper extends Creeper {
        public GreyCreeper(EntityType<? extends Creeper> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            eye(this, targetSelector);
        }
    }

    /** Whether something is one of this floor's own, which its lamps hold off and its spawner counts. */
    public static boolean ofChokmah(LivingEntity e) {
        return e instanceof GreyZombie || e instanceof GreySkeleton || e instanceof GreySpider || e instanceof GreyCreeper || e instanceof LesserOphan;
    }
}
