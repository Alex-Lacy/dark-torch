package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.HeavyWater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/**
 * Binah's hostile creatures: the zombie, the skeleton and the drowned, waterlogged and wound in burial cloth, and the
 * phantom that's nothing but the cloth. The first three are heavy: slow, hard to push, hard to kill and hard-hitting,
 * and they walk the floor of the water as easily as the shore.
 */
public final class BinahMobs {
    private BinahMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    /** How long a Shroud's cloth stays over your head. */
    private static final int BLIND = 60;

    public static final DeferredHolder<EntityType<?>, EntityType<ShroudedZombie>> ZOMBIE = type("shrouded_zombie", ShroudedZombie::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<ShroudedZombie>> DROWNED = type("shrouded_drowned", ShroudedZombie::new, 0.6f, 1.95f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<ShroudedSkeleton>> SKELETON = type("shrouded_skeleton", ShroudedSkeleton::new, 0.6f, 1.99f, 1.74f);
    /** The waterlogged skeleton, near water, with vanilla's poison arrows (abyss-dimension-design.md, Binah's exact list). */
    public static final DeferredHolder<EntityType<?>, EntityType<ShroudedBogged>> BOGGED = type("shrouded_bogged", ShroudedBogged::new, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<Shroud>> SHROUD = type("shroud", Shroud::new, 0.9f, 0.5f, 0.175f);

    /** Not one of the dead, but he works here. */
    public static final DeferredHolder<EntityType<?>, EntityType<Ferryman>> FERRYMAN = TYPES.register("ferryman", key -> EntityType.Builder.of(Ferryman::new, MobCategory.MISC).sized(3.6f, 3.6f).eyeHeight(2.9f)
            .clientTrackingRange(10).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    static {
        for (var type : java.util.List.of(ZOMBIE, DROWNED, SKELETON, BOGGED, SHROUD))
            AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, float w, float h, float eye) {
        return TYPES.register(id, key -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).eyeHeight(eye).clientTrackingRange(8).notInPeaceful()
                .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(BinahMobs::attributes);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Ferryman::mounts);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ZOMBIE.get(), heavy(Zombie.createAttributes()).add(Attributes.ATTACK_DAMAGE, 8).build());
        event.put(DROWNED.get(), heavy(Zombie.createAttributes()).add(Attributes.ATTACK_DAMAGE, 8).build());
        event.put(SKELETON.get(), heavy(AbstractSkeleton.createAttributes()).build());
        event.put(BOGGED.get(), heavy(net.minecraft.world.entity.monster.skeleton.Bogged.createAttributes()).build());
        event.put(FERRYMAN.get(), Mob.createMobAttributes().build());
        event.put(SHROUD.get(), Mob.createMobAttributes().add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MAX_HEALTH, 24).build());
    }

    private static AttributeSupplier.Builder heavy(AttributeSupplier.Builder b) {
        return b.add(Attributes.MAX_HEALTH, 50).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.17).add(Attributes.KNOCKBACK_RESISTANCE, 0.75);
    }

    /** Puts one of them (or a couple) at a spot on the ground. Whether anything came. */
    static boolean spawn(ServerLevel level, BlockPos at, RandomSource r, int room) {
        int k = r.nextInt(100);
        if (k < 22) return SHROUD.get().spawn(level, at.above(14), EntitySpawnReason.NATURAL) != null;
        boolean shore = false;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, -5, -6), at.offset(6, 0, 6))) if (AbyssRules.ready(level, p) && level.getFluidState(p).getFluidType() == HeavyWater.TYPE.get()) shore = true;
        // Near water, half the skeletons are the Bogged.
        if (k < 48) return (shore && k < 35 ? BOGGED : SKELETON).get().spawn(level, at, EntitySpawnReason.NATURAL) != null;
        EntityType<ShroudedZombie> type = (shore ? DROWNED : ZOMBIE).get();
        for (int i = 0, n = Math.min(room, 1 + r.nextInt(2)); i < n; i++) type.spawn(level, at, EntitySpawnReason.NATURAL);
        return true;
    }

    public static class ShroudedZombie extends Zombie {
        public ShroudedZombie(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }

        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, net.minecraft.world.DifficultyInstance difficulty) {
            if (getType() == DROWNED.get() && random.nextFloat() < 0.3f) setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
        }
    }

    public static class ShroudedBogged extends net.minecraft.world.entity.monster.skeleton.Bogged {
        public ShroudedBogged(EntityType<? extends net.minecraft.world.entity.monster.skeleton.Bogged> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }
    }

    public static class ShroudedSkeleton extends Skeleton {
        public ShroudedSkeleton(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }

        @Override
        protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
            AbstractArrow arrow = super.getArrow(projectile, power, weapon);
            if (arrow instanceof Arrow a) a.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
            return arrow;
        }
    }

    /** A phantom that's only the burial cloth. Its touch drapes over your head and takes your sight, whatever you wear to see by. */
    public static class Shroud extends Phantom {
        public Shroud(EntityType<? extends Phantom> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean doHurtTarget(ServerLevel level, Entity target) {
            boolean hit = super.doHurtTarget(level, target);
            if (hit && target instanceof LivingEntity e) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND, 0, false, false, true));
            return hit;
        }
    }
}
