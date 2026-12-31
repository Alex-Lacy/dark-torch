package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Crown of the Wood (relics/build-entries/07-tiferet.md): the kingship itself. Whoever beat the King of the Wood last wears it.
 * The first enemy to hurt you is your challenger for 20 seconds; while it lives everything else does you 60% less harm (40% for
 * players). Then 60 seconds before the next. Everyone on your floor sees roughly where you are, and a horn sounds at every
 * handover. Whoever kills you is king: a player takes it, a mob wears it and must be hunted, and anything else drops it. Beating
 * the King in any grove takes it from wherever it is: every older copy is stale and vanishes when the game next sees it.
 */
public final class CrownOfTheWood extends RelicItem {
    CrownOfTheWood(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    public static final int CHALLENGE = 20 * 20, NEXT = 60 * 20;
    public static final float SPARES = 0.4f, SPARES_PLAYERS = 0.6f;
    /** How near the pointer is exact; beyond it, it points at the nearest 32 blocks. */
    static final double EXACT = 64;
    private static final ColorParticleOption LEAF = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFF2B93A);

    // ---- The one kingship ----

    static final class Reign extends SavedData {
        private static final Codec<Reign> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("age").forGetter(r -> r.age),
                UUIDUtil.CODEC.optionalFieldOf("king").forGetter(r -> Optional.ofNullable(r.king))).apply(i, (a, k) -> new Reign(a, k.orElse(null))));
        private static final SavedDataType<Reign> TYPE = new SavedDataType<>(DarkTorchMod.id("crown_of_the_wood"), () -> new Reign(0, null), CODEC);
        int age;
        @Nullable UUID king;

        private Reign(int age, @Nullable UUID king) {
            this.age = age;
            this.king = king;
        }

        static Reign of(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
        }
    }

    public static boolean stale(ServerLevel level, ItemStack s) {
        return s.is(Relics.CROWN_OF_THE_WOOD.get()) && s.getOrDefault(Relics.REIGN.get(), 0) < Reign.of(level).age;
    }

    /** They beat the King of the Wood: it leaves whoever had it and is theirs. */
    public static void won(ServerLevel level, ServerPlayer p) {
        Reign r = Reign.of(level);
        r.age++;
        r.setDirty();
        RelicRegister.of(level).claim(Relics.CROWN_OF_THE_WOOD.get());
        ItemStack crown = RelicRegister.of(level).again(Relics.CROWN_OF_THE_WOOD.get());
        crown.set(Relics.REIGN.get(), r.age);
        if (!p.getInventory().add(crown)) p.spawnAtLocation(level, crown);
    }

    /** Wearing the crown of this reign. */
    public static boolean king(ServerPlayer p) {
        for (ItemStack s : Relics.places(p)) if (s.is(Relics.CROWN_OF_THE_WOOD.get()) && !stale(p.level(), s)) return true;
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (stale(level, stack)) stack.setCount(0);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && entity.tickCount % 20 == 0 && stale(level, stack)) {
            entity.discard();
            return true;
        }
        return super.onEntityItemUpdate(stack, entity);
    }

    // ---- The challenger ----

    record Challenge(@Nullable UUID who, long until, long next) {}

    private static final Map<UUID, Challenge> CHALLENGES = new HashMap<>();

    public static @Nullable UUID challenger(Player p) {
        Challenge c = CHALLENGES.get(p.getUUID());
        return c == null || c.who == null || p.level().getGameTime() >= c.until ? null : c.who;
    }

    static void hurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !king(p)) return;
        long now = p.level().getGameTime();
        Entity by = event.getSource().getEntity();
        Challenge c = CHALLENGES.get(p.getUUID());
        UUID who = challenger(p);
        if (who == null) {
            if (by instanceof LivingEntity && by != p && (c == null || now >= c.next)) CHALLENGES.put(p.getUUID(), new Challenge(by.getUUID(), now + CHALLENGE, now + CHALLENGE + NEXT));
            return;
        }
        if (by != null && by.getUUID().equals(who)) return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setAmount(event.getAmount() * (by instanceof Player ? SPARES_PLAYERS : SPARES));
    }

    /** Every 10 ticks: the leaf over the challenger; the challenge ends with it. And the horn, when the kingship has changed hands. */
    static void tick(ServerPlayer p) {
        ServerLevel level = p.level();
        Challenge c = CHALLENGES.get(p.getUUID());
        if (c != null && c.who != null && level.getGameTime() < c.until) {
            Entity e = level.getEntity(c.who);
            if (e == null || !e.isAlive()) CHALLENGES.put(p.getUUID(), new Challenge(null, 0, level.getGameTime() + NEXT));
            else level.sendParticles(LEAF, e.getX(), e.getY() + e.getBbHeight() + 0.5, e.getZ(), 1, 0.05, 0.05, 0.05, 0);
        }
        // Stale copies worn: gone.
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) if (stale(level, places.get(i))) Relics.put(p, i, ItemStack.EMPTY);
        if (!king(p)) return;
        Reign r = Reign.of(level);
        if (!p.getUUID().equals(r.king)) {
            r.king = p.getUUID();
            r.setDirty();
            for (ServerPlayer o : floor(p)) {
                level.playSound(null, o.getX(), o.getY(), o.getZ(), SoundEvents.RAID_HORN, SoundSource.PLAYERS, 3, 0.8f);
                o.sendSystemMessage(Component.translatable("message.darktorch.crown_of_the_wood.king", p.getDisplayName()).withStyle(net.minecraft.ChatFormatting.GOLD));
            }
        }
        if (p.tickCount % 20 != 0) return;
        for (ServerPlayer o : floor(p)) {
            if (o == p) continue;
            Vec3 at = p.position();
            if (o.distanceTo(p) > EXACT) at = new Vec3(Math.round(at.x / 32) * 32, at.y, Math.round(at.z / 32) * 32);
            RelicNet.send(o, new RelicNet.Burst(at, RelicNet.Burst.KING));
        }
    }

    /** Everyone on the same floor: in the Abyss the same slab, elsewhere the same world. */
    static List<ServerPlayer> floor(ServerPlayer p) {
        ServerLevel level = p.level();
        if (level.dimension() != darktorch.abyss.Abyss.LEVEL) return level.players();
        int slab = darktorch.abyss.Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
        return level.players().stream().filter(o -> darktorch.abyss.Slabs.slabAt((long) Math.floor(o.getX()), (long) Math.floor(o.getZ())) == slab).toList();
    }

    // ---- How it passes ----

    static void dies(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer p) || !king(p)) return;
        ServerLevel level = p.level();
        ItemStack crown = Relics.takeOff(p, Relics.CROWN_OF_THE_WOOD.get());
        if (crown.isEmpty()) return;
        CHALLENGES.remove(p.getUUID());
        pass(level, p, crown, event.getSource());
    }

    public static void pass(ServerLevel level, ServerPlayer from, ItemStack crown, DamageSource source) {
        Entity by = source.getEntity();
        if (by instanceof OwnableEntity o && o.getOwner() instanceof ServerPlayer owner) by = owner;
        if (by instanceof ServerPlayer killer && killer != from && darktorch.abyss.AbyssRules.canHurt(from)) {
            if (!killer.getInventory().add(crown)) killer.spawnAtLocation(level, crown);
            return;
        }
        if (by instanceof Mob m && m.isAlive() && !(by instanceof Player)) {
            ItemStack had = m.getItemBySlot(EquipmentSlot.HEAD);
            if (!had.isEmpty()) m.spawnAtLocation(level, had);
            m.setItemSlot(EquipmentSlot.HEAD, crown);
            m.setDropChance(EquipmentSlot.HEAD, 2);
            m.setPersistenceRequired();
            m.setCustomName(from.getDisplayName());
            m.setCustomNameVisible(true);
            Reign r = Reign.of(level);
            r.king = null;
            r.setDirty();
            for (ServerPlayer o : floor(from)) o.sendSystemMessage(Component.translatable("message.darktorch.crown_of_the_wood.taken", from.getDisplayName()).withStyle(net.minecraft.ChatFormatting.GOLD));
            return;
        }
        from.spawnAtLocation(level, crown);
    }

    /** A mob come back into the world with a crown of an older reign: it isn't wearing it any more. */
    static void joins(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof Mob m && stale(level, m.getItemBySlot(EquipmentSlot.HEAD)))
            m.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        CHALLENGES.clear();
    }
}
