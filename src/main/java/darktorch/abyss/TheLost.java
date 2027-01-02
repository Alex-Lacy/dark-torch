package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Lost, and the late filling of player graves (abyss-dimension-design.md, "Player graves" and "The Lost").
 *
 * <p>Whatever a player drops on dying in the Abyss is marked as that death's. The death waits until every marked stack has
 * been picked up or has despawned, or for an hour at most: a stack still lying then counts as despawned. Of the despawned
 * stacks a random half go into the player's grave in Binah, and the rest join the Lost. Anything else that despawns in the
 * Abyss joins the Lost too, a world-wide pool that ordinary graves give back from, one stack at a time.
 */
public final class TheLost extends SavedData {
    /** Most stacks the Lost holds; the oldest go first. */
    public static final int MOST = 2000;
    /** The longest a death waits for its stacks, in ticks: an hour. */
    public static final long WAITS = 72_000;
    /** How often waiting deaths are looked at, in ticks. */
    private static final int LOOK = 100;
    /** Of ordinary graves robbed, how many in this many give a stack from the Lost. */
    public static final int ONE_IN = 3, ONE_IN_RICH = 2;
    private static final String MARK = "darktorch_death";

    /** A death waiting on its stacks: its grave (if one was found), when it happened, what is still out, and what has despawned. */
    private record Death(Optional<BlockPos> stone, long at, Map<UUID, ItemStack> out, List<ItemStack> gone) {
        static final Codec<Death> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.optionalFieldOf("stone").forGetter(Death::stone),
                Codec.LONG.fieldOf("at").forGetter(Death::at),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC).fieldOf("out").forGetter(Death::out),
                ItemStack.CODEC.listOf().fieldOf("gone").forGetter(Death::gone)).apply(i, (s, a, o, g) -> new Death(s, a, new HashMap<>(o), new ArrayList<>(g))));
    }

    private static final Codec<TheLost> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.listOf().fieldOf("lost").forGetter(l -> l.lost),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Death.CODEC).fieldOf("deaths").forGetter(l -> l.deaths),
            Codec.unboundedMap(Codec.STRING.xmap(s -> BlockPos.of(Long.parseLong(s)), p -> Long.toString(p.asLong())), ItemStack.CODEC.listOf()).fieldOf("graves").forGetter(l -> l.graves),
            UUIDUtil.STRING_CODEC.listOf().fieldOf("dealt").forGetter(l -> List.copyOf(l.dealt))).apply(i, TheLost::new));
    private static final SavedDataType<TheLost> TYPE = new SavedDataType<>(DarkTorchMod.id("the_lost"), () -> new TheLost(List.of(), Map.of(), Map.of(), List.of()), CODEC);

    private final List<ItemStack> lost;
    private final Map<UUID, Death> deaths;
    private final Map<BlockPos, List<ItemStack>> graves;
    /** Marked stacks already dealt while they lay in unloaded ground: if they turn up, they go. */
    private final Set<UUID> dealt;

    private TheLost(List<ItemStack> lost, Map<UUID, Death> deaths, Map<BlockPos, List<ItemStack>> graves, List<UUID> dealt) {
        this.lost = new ArrayList<>(lost);
        this.deaths = new HashMap<>(deaths);
        this.graves = new HashMap<>();
        graves.forEach((k, v) -> this.graves.put(k, new ArrayList<>(v)));
        this.dealt = new LinkedHashSet<>(dealt);
    }

    public static TheLost of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    public static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, TheLost::drops);
        bus.addListener(EventPriority.LOWEST, TheLost::expired);
        bus.addListener(TheLost::picked);
        bus.addListener(TheLost::left);
        bus.addListener(TheLost::joined);
        bus.addListener(TheLost::tick);
    }

    // ---- The pool ----

    /** How many stacks the Lost holds. */
    public int size() {
        return lost.size();
    }

    void add(ItemStack stack) {
        if (stack.isEmpty()) return;
        lost.add(stack.copy());
        while (lost.size() > MOST) pushedOut(lost.removeFirst());
        setDirty();
    }

    /** Pushed out of a full Lost, a thing is gone: a unique relic goes back to where it's first found. */
    private static void pushedOut(ItemStack stack) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null && stack.getItem() instanceof darktorch.relic.RelicItem r && r.unique) darktorch.relic.RelicRegister.of(server.overworld()).lost(r);
    }

    /**
     * Whether this stack, despawning, is kept for a player's death: their grave or the Lost then holds it, and for a unique relic
     * that copy is the one there is, so it isn't also sent back to be found again (RelicEvents). Only deaths in the Abyss mark stacks.
     */
    public static boolean keepsForDeath(ItemEntity e) {
        UUID death = mark(e);
        if (death == null || e.level().getServer() == null) return false;
        Death d = of(e.level().getServer()).deaths.get(death);
        return d != null && d.out.containsKey(e.getUUID());
    }

    /** For tests: what the Lost holds. */
    public List<ItemStack> lostForTest() {
        return List.copyOf(lost);
    }

    /** One stack out of the Lost, at random, or empty. It is moved out, never copied. */
    public ItemStack take(net.minecraft.util.RandomSource r) {
        if (lost.isEmpty()) return ItemStack.EMPTY;
        setDirty();
        return lost.remove(r.nextInt(lost.size()));
    }

    /** What a player's grave holds, taken out of it. */
    List<ItemStack> dig(BlockPos stone) {
        List<ItemStack> in = graves.remove(stone);
        if (in != null) setDirty();
        return in == null ? List.of() : in;
    }

    /** For tests and the report: what a grave holds now. */
    public List<ItemStack> inGrave(BlockPos stone) {
        return List.copyOf(graves.getOrDefault(stone, List.of()));
    }

    /** For tests: how many deaths are waiting. */
    public int waiting() {
        return deaths.size();
    }

    // ---- Deaths ----

    /** The grave Graves just gave this player, so their drops can be tied to it. Cleared once read. */
    private static final Map<UUID, BlockPos> JUST_BURIED = new HashMap<>();

    static void buried(ServerPlayer p, @Nullable BlockPos stone) {
        if (stone == null) JUST_BURIED.remove(p.getUUID());
        else JUST_BURIED.put(p.getUUID(), stone);
    }

    private static boolean abyss(Entity e) {
        return e.level() instanceof ServerLevel l && l.dimension() == Abyss.LEVEL;
    }

    private static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !abyss(p) || event.isCanceled()) return;
        died(p.level().getServer(), JUST_BURIED.remove(p.getUUID()), event.getDrops());
    }

    /** Marks a death's dropped stacks as its own, tied to its grave if it has one. */
    public static void died(MinecraftServer server, @Nullable BlockPos stone, java.util.Collection<ItemEntity> drops) {
        UUID id = UUID.randomUUID();
        Map<UUID, ItemStack> out = new HashMap<>();
        for (ItemEntity e : drops) {
            e.getPersistentData().putString(MARK, id.toString());
            out.put(e.getUUID(), e.getItem().copy());
        }
        if (out.isEmpty()) return;
        TheLost l = of(server);
        l.deaths.put(id, new Death(Optional.ofNullable(stone), now(server), out, new ArrayList<>()));
        l.setDirty();
    }

    private static @Nullable UUID mark(ItemEntity e) {
        String s = e.getPersistentData().getStringOr(MARK, "");
        try {
            return s.isEmpty() ? null : UUID.fromString(s);
        } catch (IllegalArgumentException x) {
            return null;
        }
    }

    /** Everything that despawns in the Abyss is kept: a death's own stacks for its grave, the rest for the Lost. */
    private static void expired(ItemExpireEvent event) {
        ItemEntity e = event.getEntity();
        if (!abyss(e) || event.getExtraLife() > 0) return;
        expire(e);
    }

    /** A stack despawning: kept for its death's grave if it is marked, otherwise for the Lost. */
    public static void expire(ItemEntity e) {
        if (e.getItem().isEmpty()) return;
        TheLost l = of(e.level().getServer());
        UUID death = mark(e);
        if (death != null) {
            Death d = l.deaths.get(death);
            if (d != null && d.out.remove(e.getUUID()) != null) {
                d.gone.add(e.getItem().copy());
                l.setDirty();
            }
            // A marked stack never joins the Lost by this road, so nothing is counted twice.
            return;
        }
        if (keptElsewhere(e.getItem())) return;
        l.add(e.getItem());
    }

    /** Unique relics and the Eleventh have their own ways back, and must not also be copied into the Lost. */
    private static boolean keptElsewhere(ItemStack stack) {
        return stack.getItem() instanceof darktorch.relic.RelicItem r && r.unique || stack.is(darktorch.companion.Companion.ITEM.get());
    }

    /** Some of a stack picked up: what is still out is what is left. */
    private static void picked(ItemEntityPickupEvent.Post event) {
        ItemEntity e = event.getItemEntity();
        UUID death = mark(e);
        if (death == null || !abyss(e)) return;
        TheLost l = of(e.level().getServer());
        Death d = l.deaths.get(death);
        if (d == null || !d.out.containsKey(e.getUUID())) return;
        if (e.getItem().isEmpty()) d.out.remove(e.getUUID());
        else d.out.put(e.getUUID(), e.getItem().copy());
        l.setDirty();
    }

    /** A marked stack gone for good another way (picked up whole, burned, fallen out of the world) is no longer waited on. */
    private static void left(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity e) || !abyss(e)) return;
        var why = e.getRemovalReason();
        if (why == null || !why.shouldDestroy()) return;
        recovered(e);
    }

    /** A marked stack picked up, burned or lost: its death no longer waits on it. */
    public static void recovered(ItemEntity e) {
        UUID death = mark(e);
        if (death == null) return;
        TheLost l = of(e.level().getServer());
        Death d = l.deaths.get(death);
        if (d != null && d.out.remove(e.getUUID()) != null) l.setDirty();
    }

    /** A stack dealt while its ground was unloaded goes when it turns up, or it would be there twice. */
    private static void joined(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity e) || event.getLevel().isClientSide() || mark(e) == null) return;
        TheLost l = of(e.level().getServer());
        if (l.dealt.remove(e.getUUID())) {
            l.setDirty();
            event.setCanceled(true);
        }
    }

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (now(server) % LOOK != 0) return;
        settle(server, false);
    }

    /** Deals every death whose stacks are all accounted for, or whose hour is up (or all of them, if forced). */
    public static void settle(MinecraftServer server, boolean force) {
        long now = now(server);
        TheLost l = of(server);
        if (l.deaths.isEmpty()) return;
        ServerLevel abyss = server.getLevel(Abyss.LEVEL);
        for (UUID id : List.copyOf(l.deaths.keySet())) {
            Death d = l.deaths.get(id);
            if (!force && !d.out.isEmpty() && now - d.at < WAITS) continue;
            // An hour on: whatever still lies about counts as despawned, whether its ground is loaded or not.
            for (var en : List.copyOf(d.out.entrySet())) {
                Entity e = abyss == null ? null : abyss.getEntity(en.getKey());
                if (e instanceof ItemEntity ie && ie.isAlive()) {
                    d.gone.add(ie.getItem().copy());
                    ie.discard();
                } else {
                    d.gone.add(en.getValue());
                    l.dealt.add(en.getKey());
                    while (l.dealt.size() > 20_000) l.dealt.remove(l.dealt.iterator().next());
                }
                d.out.remove(en.getKey());
            }
            l.deal(abyss, d, server.overworld().getRandom());
            l.deaths.remove(id);
            l.setDirty();
        }
    }

    /** A random half to the grave, the rest to the Lost. With no grave, all of it to the Lost. */
    private void deal(@Nullable ServerLevel abyss, Death d, net.minecraft.util.RandomSource r) {
        List<ItemStack> gone = new ArrayList<>(d.gone);
        if (gone.isEmpty()) return;
        Collections.shuffle(gone, new java.util.Random(r.nextLong()));
        int toGrave = d.stone.isPresent() ? (gone.size() + r.nextInt(2)) / 2 : 0;
        if (toGrave > 0) {
            graves.computeIfAbsent(d.stone.get(), k -> new ArrayList<>()).addAll(gone.subList(0, toGrave));
            if (abyss != null) Graves.refill(abyss, d.stone.get());
        }
        for (ItemStack s : gone.subList(toGrave, gone.size())) add(s);
    }

    /** For tests: forget everything. */
    public static void clear(MinecraftServer server) {
        TheLost l = of(server);
        l.lost.clear();
        l.deaths.clear();
        l.graves.clear();
        l.dealt.clear();
        l.setDirty();
    }

    static Set<UUID> dealtForTest(MinecraftServer server) {
        return new HashSet<>(of(server).dealt);
    }
}
