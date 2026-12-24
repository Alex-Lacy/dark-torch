package darktorch.relic;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * The Ring of Polycrates (abyss-relics.md 14.5). About 1 ore block in 4 its wearer mines drops twice, and mobs notice
 * the wearer from half as far again. It binds to its first finder: whenever it is anywhere but their inventory or relic
 * slots, their next kill drops it or their next catch is it, and every other copy of it vanishes.
 *
 * <p>Each time it comes back it is given a new age, kept per finder in this world's data. A copy of an older age
 * vanishes as soon as the game sees it (in an inventory, worn, or lying on the ground). One left in a chest stays until
 * someone takes it out, and then vanishes.
 */
public final class PolycratesRing extends RelicItem {
    public static final float LUCK = 0.25f;
    public static final double SEEN = 1.5;

    PolycratesRing(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    /** Whose it is and which time it came back, or null while it's unbound. */
    record Bond(UUID owner, int age) {
        static final Codec<Bond> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Bond::owner), Codec.INT.fieldOf("age").forGetter(Bond::age)).apply(i, Bond::new));
    }

    // ---- The binding ----

    /** The age each finder's ring is on, in this world. */
    static final class Ages extends SavedData {
        private static final Codec<Ages> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).xmap(Ages::new, a -> a.ages);
        private static final SavedDataType<Ages> TYPE = new SavedDataType<>(DarkTorchMod.id("polycrates"), () -> new Ages(Map.of()), CODEC);
        private final Map<UUID, Integer> ages;

        private Ages(Map<UUID, Integer> ages) {
            this.ages = new HashMap<>(ages);
        }

        static Ages of(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
        }

        synchronized int age(UUID owner) {
            return ages.getOrDefault(owner, 0);
        }

        synchronized boolean isBound(UUID owner) {
            return ages.containsKey(owner);
        }

        synchronized void bound(UUID owner) {
            if (ages.putIfAbsent(owner, 0) == null) setDirty();
        }

        synchronized int next(UUID owner) {
            int n = age(owner) + 1;
            ages.put(owner, n);
            setDirty();
            return n;
        }
    }

    /** Whether this copy has been outlived by a newer one, so it should be gone. */
    public static boolean stale(ServerLevel level, ItemStack stack) {
        Bond bond = stack.get(Relics.BOND.get());
        return bond != null && bond.age() < Ages.of(level).age(bond.owner());
    }

    /** The first to hold it is bound to it. */
    public static void bind(ServerPlayer p, ItemStack stack) {
        if (stack.has(Relics.BOND.get())) return;
        Ages ages = Ages.of(p.level());
        ages.bound(p.getUUID());
        stack.set(Relics.BOND.get(), new Bond(p.getUUID(), ages.age(p.getUUID())));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (!(holder instanceof ServerPlayer p)) return;
        if (stale(level, stack)) {
            stack.setCount(0);
            return;
        }
        bind(p, stack);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && entity.tickCount % 20 == 0 && stale(level, stack)) {
            entity.discard();
            return true;
        }
        // Fallen out of the world it doesn't go back to the pool: it comes back to its finder.
        if (stack.has(Relics.BOND.get()) && entity.getY() < entity.level().getMinY() - 64) {
            entity.discard();
            return true;
        }
        return super.onEntityItemUpdate(stack, entity);
    }

    /** Burned or blown up, a bound ring isn't lost to the world: it is still coming back to its finder. */
    @Override
    public void onDestroyed(ItemEntity entity, DamageSource source) {
        if (!entity.getItem().has(Relics.BOND.get())) super.onDestroyed(entity, source);
    }

    /** Whether the finder has the ring, of its current age, in their inventory or relic slots. */
    static boolean has(ServerPlayer p) {
        int age = Ages.of(p.level()).age(p.getUUID());
        for (ItemStack s : p.getInventory()) if (current(s, p, age)) return true;
        for (ItemStack s : Relics.places(p)) if (current(s, p, age)) return true;
        return false;
    }

    private static boolean current(ItemStack s, ServerPlayer p, int age) {
        if (!s.is(Relics.RING_OF_POLYCRATES.get())) return false;
        Bond bond = s.get(Relics.BOND.get());
        return bond == null || bond.owner().equals(p.getUUID()) && bond.age() >= age;
    }

    /** A new copy for its finder; every older copy is now stale. */
    static ItemStack returned(ServerPlayer p) {
        ItemStack ring = new ItemStack(Relics.RING_OF_POLYCRATES.get());
        ring.set(Relics.BOND.get(), new Bond(p.getUUID(), Ages.of(p.level()).next(p.getUUID())));
        return ring;
    }

    /** Whether this player is bound to a ring that is somewhere else. */
    public static boolean away(ServerPlayer p) {
        return Ages.of(p.level()).isBound(p.getUUID()) && !has(p);
    }

    // ---- Events ----

    /** Worn copies are checked here, since nothing ticks a relic slot. */
    static void tick(ServerPlayer p) {
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) {
            ItemStack s = places.get(i);
            if (!s.is(Relics.RING_OF_POLYCRATES.get())) continue;
            if (stale(p.level(), s)) Relics.put(p, i, ItemStack.EMPTY);
            else if (!s.has(Relics.BOND.get())) {
                ItemStack bound = s.copy();
                bind(p, bound);
                Relics.put(p, i, bound);
            }
        }
    }

    /** A mob its finder kills drops it, on top of its own loot. */
    static void kill(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player || !(event.getSource().getEntity() instanceof ServerPlayer p) || !away(p)) return;
        var e = event.getEntity();
        ItemEntity drop = new ItemEntity(e.level(), e.getX(), e.getY() + 0.5, e.getZ(), returned(p));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }

    /** Or the next thing they fish up is the ring, in place of the catch. */
    static void caught(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!away(p)) {
            if (found(p)) {
                event.setCanceled(true);
                p.getInventory().placeItemBackInInventory(new ItemStack(Relics.RING_OF_POLYCRATES.get()), net.minecraft.util.Prediction.SERVER_ONLY);
                p.level().playSound(null, p.blockPosition(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 1f, 1.2f);
            }
            return;
        }
        event.setCanceled(true);
        p.getInventory().placeItemBackInInventory(returned(p), net.minecraft.util.Prediction.SERVER_ONLY);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 1f, 1.2f);
    }

    /** PROVISIONAL, not yet approved by AL (abyss-relics.md section 28): fished up in Chesed's waters, about 1 catch in 150, while no ring is out. */
    static boolean found(ServerPlayer p) {
        ServerLevel level = p.level();
        if (level.dimension() != darktorch.abyss.Abyss.LEVEL || darktorch.abyss.Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) != darktorch.abyss.AbyssMap.CHESED) return false;
        return p.getRandom().nextInt(150) == 0 && RelicRegister.of(level).claim(Relics.RING_OF_POLYCRATES.get());
    }

    /** About one ore block in four that its wearer mines drops twice. */
    static void mined(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p) || !event.getState().is(Tags.Blocks.ORES) || !Relics.isWorn(p, Relics.RING_OF_POLYCRATES.get())) return;
        if (p.getRandom().nextFloat() >= LUCK) return;
        List<ItemEntity> more = new java.util.ArrayList<>();
        for (ItemEntity d : event.getDrops()) more.add(new ItemEntity(d.level(), d.getX(), d.getY(), d.getZ(), d.getItem().copy()));
        event.getDrops().addAll(more);
    }

    /** Mobs notice its wearer from half as far again. */
    static double seen(net.minecraft.world.entity.LivingEntity e) {
        return Relics.isWorn(e, Relics.RING_OF_POLYCRATES.get()) ? SEEN : 1;
    }
}
