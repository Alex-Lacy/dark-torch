package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.mob.Doorkeeper;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Voices;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * Nobody lives in a lit country but its angels. The Heart counts how long each visitor has stayed, and when it has been
 * too long a bell tolls and the {@link Doorkeeper} comes to look for them.
 */
public final class Keepers {
    private Keepers() {}

    /** What the clocks count to, in seconds outside the walls. A second inside them counts for six: ten minutes there, or an hour out here. */
    private static final int LONG_ENOUGH = 3600, IN_THE_CITY = 6;
    /** From one bell to the next, and how long away it takes to be forgotten. */
    private static final int NEXT_BELL = 24000, FORGOTTEN = 36000;
    /** How long a country is without one after somebody kills it. AL hasn't ruled on this yet; the first design said three days. */
    private static final long AWAY = 24L * 60 * 60 * 1000;

    static final class Clocks extends SavedData {
        private static final Codec<Clocks> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Clocks::new, c -> Map.copyOf(c.times));
        private static final SavedDataType<Clocks> TYPE = new SavedDataType<>(DarkTorchMod.id("tiferet_keepers"), () -> new Clocks(Map.of()), CODEC);
        private final Map<String, Long> times;

        private Clocks(Map<String, Long> times) {
            this.times = new HashMap<>(times);
        }

        static Clocks of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        long get(String key) {
            return times.getOrDefault(key, 0L);
        }

        void put(String key, long time) {
            if (time == 0) times.remove(key);
            else times.put(key, time);
            setDirty();
        }
    }

    private static final Map<ServerLevel, Map<Long, UUID>> OUT = new WeakHashMap<>();
    /** Doors it has been shut out by, for as long as it takes to find the key. */
    private static final Map<BlockPos, Long> LOCKED = new HashMap<>();

    /** Doors are locked by place, and the next world opened has the same places. */
    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        LOCKED.clear();
    }

    private static String key(String what, Player p, Heart h) {
        return what + " " + p.getStringUUID() + " " + h.key();
    }

    /** How many bells have tolled for somebody in a country: 0 to 3. */
    public static int bells(ServerLevel level, Player p, Heart h) {
        long first = Clocks.of(level).get(key("bell", p, h));
        return first == 0 ? 0 : (int) Math.min(3, 1 + (level.getGameTime() - first) / NEXT_BELL);
    }

    /** The Doorkeeper of a country, if it's out. */
    public static @Nullable Doorkeeper keeper(ServerLevel level, Heart h) {
        UUID id = OUT.computeIfAbsent(level, l -> new HashMap<>()).get(h.key());
        return id != null && level.getEntity(id) instanceof Doorkeeper k && k.isAlive() ? k : null;
    }

    public static boolean away(ServerLevel level, Heart h) {
        return Clocks.of(level).get("away " + h.key()) > System.currentTimeMillis();
    }

    /** Dead, and the country has nobody at its door for a day. The clocks go on without it. */
    public static void killed(ServerLevel level, Heart h) {
        Clocks.of(level).put("away " + h.key(), System.currentTimeMillis() + AWAY);
    }

    /** Whether one of a living city's own angels may go for somebody now. While the Doorkeeper fights them only the nearest two do, and neither starts while it's about to strike. */
    public static boolean turn(ServerLevel level, darktorch.abyss.mob.Malach m, net.minecraft.world.entity.LivingEntity target) {
        Heart h = Tiferet.country(level, m.home());
        Doorkeeper k = h == null ? null : keeper(level, h);
        if (k == null || k.prey() != target) return true;
        if (k.about()) return false;
        int nearer = 0;
        double d = m.home().distanceToSqr(target.position());
        for (var other : level.getEntitiesOfClass(darktorch.abyss.mob.Malach.class, target.getBoundingBox().inflate(48), o -> o != m && o.getTarget() == target)) if (other.home().distanceToSqr(target.position()) < d && ++nearer == 2) return false;
        return true;
    }

    // ---- The clocks ----

    static void tick(ServerLevel level) {
        TOLLS.removeIf(t -> {
            if (t.at > level.getGameTime()) return false;
            if (level.getPlayerByUUID(t.who) instanceof Player p) level.playSound(null, p.blockPosition(), Voices.KEEPER_BELL.get(), SoundSource.HOSTILE, 5f, 1);
            return true;
        });
        if (level.getGameTime() % 20 != 0) return;
        LOCKED.values().removeIf(until -> until < level.getGameTime());
        Clocks clocks = Clocks.of(level);
        Map<Heart, List<ServerPlayer>> stayed = new HashMap<>();
        for (ServerPlayer p : level.players()) {
            if (!AbyssRules.canHurt(p)) continue;
            Heart h = Tiferet.country(level, p.position());
            if (h == null || !h.alive()) continue;
            count(level, clocks, p, h);
            if (bells(level, p, h) > 0) stayed.computeIfAbsent(h, k -> new ArrayList<>()).add(p);
        }
        stayed.forEach((h, who) -> {
            if (away(level, h) || keeper(level, h) != null || Nights.on(level, h)) return;
            send(level, h, who.get(level.getRandom().nextInt(who.size())), false);
        });
    }

    private static void count(ServerLevel level, Clocks clocks, ServerPlayer p, Heart h) {
        long now = level.getGameTime(), seen = clocks.get(key("seen", p, h));
        String stay = key("stay", p, h), bell = key("bell", p, h);
        if (now - seen > FORGOTTEN) {
            clocks.put(stay, 0);
            clocks.put(bell, 0);
        }
        clocks.put(key("seen", p, h), now);
        int before = bells(level, p, h);
        if (before == 0) {
            Vec3 v = Slabs.virtual(p.position());
            long n = clocks.get(stay) + (h.city(v.x, v.y, v.z) ? IN_THE_CITY : 1);
            clocks.put(stay, n);
            if (n < LONG_ENOUGH) return;
            clocks.put(bell, now);
            toll(level, p, 1);
        } else if (bells(level, p, h) != (int) Math.min(3, 1 + (now - 20 - clocks.get(bell)) / NEXT_BELL)) toll(level, p, before);
    }

    private record Toll(UUID who, long at) {}

    private static final List<Toll> TOLLS = new ArrayList<>();

    private static void toll(ServerLevel level, ServerPlayer p, int bells) {
        for (int k = 0; k < bells; k++) TOLLS.add(new Toll(p.getUUID(), level.getGameTime() + k * 34));
        p.sendOverlayMessage(Component.translatable("message.darktorch.tiferet.bell_" + bells));
    }

    /** Dying lets you off: whoever comes back has only just arrived. */
    static void died(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level)) return;
        Heart h = Tiferet.country(level, p.position());
        if (h != null) forget(level, p, h);
    }

    static void forget(ServerLevel level, Player p, Heart h) {
        for (String what : List.of("stay", "bell", "seen")) Clocks.of(level).put(key(what, p, h), 0);
    }

    /** For trying it: puts somebody's clock at a bell. */
    static boolean overstay(ServerLevel level, ServerPlayer p, int bells) {
        Heart h = Tiferet.country(level, p.position());
        if (h == null || !h.alive()) return false;
        Clocks clocks = Clocks.of(level);
        clocks.put("away " + h.key(), 0);
        clocks.put(key("seen", p, h), level.getGameTime());
        clocks.put(key("bell", p, h), bells == 0 ? 0 : Math.max(1, level.getGameTime() - (bells - 1L) * NEXT_BELL));
        clocks.put(key("stay", p, h), 0);
        if (bells > 0) toll(level, p, bells);
        return true;
    }

    // ---- Coming out ----

    private static @Nullable Doorkeeper send(ServerLevel level, Heart h, ServerPlayer to, boolean knocked) {
        Doorkeeper k = TiferetMobs.DOORKEEPER.get().create(level, EntitySpawnReason.TRIGGERED);
        if (k == null) return null;
        k.snapTo(to.getX(), to.getY(), to.getZ(), to.getYRot() + 180, 0);
        k.sent(h, to, knocked);
        if (!level.addFreshEntity(k)) return null;
        OUT.computeIfAbsent(level, l -> new HashMap<>()).put(h.key(), k.getUUID());
        return k;
    }

    /** "Knock, and it shall be opened." It's the Doorkeeper who opens. Said in the chat, so that what the door itself says can be read above the hotbar at the same time. */
    static void knocked(ServerLevel level, Heart h, Player player) {
        if (!(player instanceof ServerPlayer p) || !AbyssRules.canHurt(p)) return;
        if (away(level, h)) {
            p.sendSystemMessage(Component.translatable("message.darktorch.tiferet.nobody"));
            return;
        }
        Doorkeeper k = keeper(level, h);
        if (k != null) k.find(p);
        else send(level, h, p, true);
        p.sendSystemMessage(Component.translatable("message.darktorch.tiferet.knocked"));
    }

    /** The key it carries opens one door, once. */
    static boolean turnKey(Player p) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = p.getItemInHand(hand);
            if (!held.is(AbyssBlocks.CRYPT_KEY.get())) continue;
            held.consume(1, p);
            return true;
        }
        return false;
    }

    // ---- The doors it uses ----

    public static void lock(ServerLevel level, BlockPos door, int ticks) {
        LOCKED.put(door.immutable(), level.getGameTime() + ticks);
    }

    static void used(PlayerInteractEvent.RightClickBlock event) {
        if (LOCKED.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (BlockPos at : new BlockPos[] {event.getPos(), event.getPos().below()}) if (LOCKED.getOrDefault(at, 0L) > level.getGameTime()) event.setCanceled(true);
    }

    /** Somebody shining can glide, and that's all. */
    static void rocket(PlayerInteractEvent.RightClickItem event) {
        Player p = event.getEntity();
        if ((p.hasEffect(Tiferet.LIT) || p.hasEffect(Tiferet.WINDED)) && p.isFallFlying() && event.getItemStack().is(net.minecraft.world.item.Items.FIREWORK_ROCKET)) event.setCanceled(true);
    }
}
