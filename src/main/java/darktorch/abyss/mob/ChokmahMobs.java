package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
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
    public static final DeferredHolder<EntityType<?>, EntityType<GreyCreeper>> CREEPER = type("grey_creeper", GreyCreeper::new, 0.6f, 1.7f, 1.45f);
    public static final DeferredHolder<EntityType<?>, EntityType<LesserOphan>> LESSER_OPHAN = TYPES.register("lesser_ophan",
            key -> EntityType.Builder.of(LesserOphan::new, MobCategory.MONSTER).sized(1.1f, 1.1f).eyeHeight(0.55f).fireImmune().clientTrackingRange(8).updateInterval(2).notInPeaceful()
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
        egg("lesser_ophan", LESSER_OPHAN);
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
        GreaterOphans.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ZOMBIE.get(), Zombie.createAttributes().add(Attributes.FOLLOW_RANGE, 35 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(SKELETON.get(), AbstractSkeleton.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(SPIDER.get(), Spider.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 20).build());
        event.put(CREEPER.get(), Creeper.createAttributes().add(Attributes.FOLLOW_RANGE, 16 * SIGHT).add(Attributes.MAX_HEALTH, 24).build());
        event.put(LESSER_OPHAN.get(), LesserOphan.createAttributes().build());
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

    public static class GreyZombie extends Zombie {
        public GreyZombie(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            eye(this, targetSelector);
        }

        @Override
        protected boolean convertsInWater() {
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
