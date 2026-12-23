package darktorch.companion;

import darktorch.companion.Companion.Vessel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Keeps one body per relic, and passes on what each Eleventh sees its owner do and hears said nearby. */
final class CompanionEvents {
    private CompanionEvents() {}

    /** Whether Elevenths may break and place blocks at all. */
    static final BooleanSupplier MAY_WORK = darktorch.ModConfigs.COMPANION_WORKS::getAsBoolean;

    /** Relic id to the body that is out. The first holder of a copied relic has it; the copy does nothing. */
    private static final Map<UUID, Eleventh> BODIES = new HashMap<>();

    static final double HEARS = 16;

    static void register(IEventBus bus) {
        bus.addListener(CompanionEvents::holder);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::broke);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::placed);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::fished);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::killed);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::tossed);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::said);
        bus.addListener(CompanionEvents::dying);
        bus.addListener(EventPriority.LOWEST, CompanionEvents::died);
        bus.addListener(CompanionEvents::back);
        bus.addListener(CompanionEvents::retarget);
        bus.addListener(CompanionEvents::shut);
        bus.addListener(EventPriority.LOWEST, (ItemExpireEvent e) -> {
            if (e.getEntity().getItem().is(Companion.ITEM.get()) && e.getEntity().level() instanceof ServerLevel level) Knocking.lost(level.getServer(), e.getEntity().getItem());
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> List.copyOf(BODIES.values()).stream().filter(b -> b.isOwner(e.getEntity())).forEach(Eleventh::goHome));
        bus.addListener((ServerStoppingEvent e) -> {
            List.copyOf(BODIES.values()).forEach(Eleventh::goHome);
            BODIES.clear();
            FALLEN.clear();
            WAITING.clear();
            PLACES.clear();
        });
    }

    static Eleventh body(UUID vessel) {
        Eleventh b = BODIES.get(vessel);
        if (b != null && b.isRemoved()) {
            BODIES.remove(vessel);
            return null;
        }
        return b;
    }

    static void gone(UUID vessel, Eleventh body) {
        BODIES.remove(vessel, body);
    }

    static Eleventh callOut(ServerPlayer owner, UUID vessel, Vec3 at, boolean hatching) {
        ServerLevel level = owner.level();
        Mind mind = Minds.of(level.getServer()).get(vessel, Nature.KIND);
        Eleventh body = Companion.ELEVENTH.get().create(level, EntitySpawnReason.TRIGGERED);
        if (body == null) return null;
        body.setPos(at);
        body.wake(owner, vessel, mind, hatching);
        BODIES.put(vessel, body);
        level.addFreshEntity(body);
        return body;
    }

    /** Somebody who has just put the relic on with their inventory open, and which way they were facing. */
    private record Waiting(float yaw, float pitch, long until) {}

    private static final Map<UUID, Waiting> WAITING = new HashMap<>();

    /** Worn, it's out. It waits for its owner to look up from the inventory first, so that they see it come. */
    private static void holder(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 2 != 0 || !p.isAlive() || p.isSpectator()) return;
        if (!due(p)) {
            WAITING.remove(p.getUUID());
            return;
        }
        long now = p.level().getGameTime();
        Waiting w = WAITING.computeIfAbsent(p.getUUID(), id -> new Waiting(p.getYRot(), p.getXRot(), now + 120));
        if (now >= w.until || w.yaw != p.getYRot() || w.pitch != p.getXRot()) comeOut(p);
    }

    /** Whether they wear one that isn't out and could be. */
    private static boolean due(ServerPlayer p) {
        ItemStack relic = Companion.worn(p);
        if (relic.isEmpty()) return false;
        long now = p.level().getGameTime();
        Vessel v = relic.get(Companion.VESSEL.get());
        if (v == null) return now >= relic.getOrDefault(Companion.SEALED.get(), Companion.Sealed.NEW).silentUntil();
        return body(v.id()) == null && Minds.of(p.level().getServer()).get(v.id(), Nature.byId(v.nature())).restUntil <= now;
    }

    /** Out of the relic they wear and into the world, if it's ready to. */
    static void comeOut(ServerPlayer p) {
        WAITING.remove(p.getUUID());
        if (!due(p)) return;
        ItemStack relic = Companion.worn(p);
        Vessel v = relic.get(Companion.VESSEL.get());
        // However it came into the world, there is one now.
        darktorch.relic.RelicRegister.of(p.level()).claim(Companion.ITEM.get());
        boolean first = v == null;
        if (first) {
            v = EleventhItem.hatch(p, relic);
            darktorch.relic.WornChange.changed(p, relic);
        }
        callOut(p, v.id(), p.position(), first);
    }

    /** The inventory is shut, so whoever was waiting to be seen can be. */
    private static void shut(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer p && WAITING.containsKey(p.getUUID())) comeOut(p);
    }

    static Eleventh of(net.minecraft.world.entity.Entity player) {
        for (Eleventh b : BODIES.values()) if (!b.isRemoved() && b.isOwner(player) && b.level() == player.level()) return b;
        return null;
    }

    private static final String KEPT = "darktorch_eleventh";

    /** A hatched one doesn't stay behind with the rest of what its owner dropped. It waits, and goes with them. */
    private static void died(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.isCanceled()) return;
        Set<UUID> dropped = new HashSet<>();
        ListTag kept = new ListTag();
        event.getDrops().removeIf(drop -> {
            Vessel v = drop.getItem().get(Companion.VESSEL.get());
            if (v == null) return false;
            Vessel.CODEC.encodeStart(NbtOps.INSTANCE, v).ifSuccess(kept::add);
            return true;
        });
        if (kept.isEmpty()) return;
        for (var drop : event.getDrops()) dropped.add(drop.getUUID());
        if (!dropped.isEmpty()) FALLEN.computeIfAbsent(p.getUUID(), id -> new ArrayList<>()).add(new Fallen(p.level().dimension(), p.position(), dropped, PLACES.getOrDefault(p.getUUID(), Map.of())));
        PLACES.remove(p.getUUID());
        CompoundTag all = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        ListTag before = all.getListOrEmpty(KEPT);
        before.addAll(kept);
        all.put(KEPT, before);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, all);
    }

    /** Where somebody who has an Eleventh last died, and which of the things lying there were theirs. */
    record Fallen(ResourceKey<Level> level, Vec3 at, Set<UUID> things, Map<Integer, ItemStack> places) {}

    private static final Map<UUID, Map<Integer, ItemStack>> PLACES = new HashMap<>();

    /** Where everything was, a moment before it all falls. */
    private static void dying(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || Companion.equipped(p).isEmpty()) return;
        Map<Integer, ItemStack> places = new HashMap<>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (!p.getInventory().getItem(i).isEmpty()) places.put(i, p.getInventory().getItem(i).copy());
        PLACES.put(p.getUUID(), places);
    }

    /** Every place they have fallen and not been back to since. */
    static final Map<UUID, List<Fallen>> FALLEN = new HashMap<>();

    /** The nearest of them in the level somebody is in, else any. */
    static Fallen fallen(ServerPlayer p) {
        return FALLEN.getOrDefault(p.getUUID(), List.of()).stream()
                .min(java.util.Comparator.<Fallen>comparingDouble(f -> f.level() == p.level().dimension() ? f.at().distanceToSqr(p.position()) : Double.MAX_VALUE)).orElse(null);
    }

    static void fetched(ServerPlayer p, Fallen f) {
        List<Fallen> all = FALLEN.get(p.getUUID());
        if (all != null && all.remove(f) && all.isEmpty()) FALLEN.remove(p.getUUID());
    }

    private static void back(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer p)) return;
        CompoundTag all = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        ListTag kept = all.getListOrEmpty(KEPT);
        if (kept.isEmpty()) return;
        all.remove(KEPT);
        for (int i = 0; i < kept.size(); i++) Vessel.CODEC.parse(NbtOps.INSTANCE, kept.get(i)).ifSuccess(v -> {
            ItemStack relic = new ItemStack(Companion.ITEM.get());
            relic.set(Companion.VESSEL.get(), v);
            Mind mind = Minds.of(p.level().getServer()).get(v.id(), Nature.byId(v.nature()));
            p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.came_back", mind.called()).withStyle(ChatFormatting.GOLD));
            if (FALLEN.containsKey(p.getUUID())) p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.remembers", mind.called()).withStyle(ChatFormatting.GOLD));
            if (p.getMainHandItem().isEmpty()) {
                p.setItemInHand(InteractionHand.MAIN_HAND, relic);
                relic.use(p.level(), p, InteractionHand.MAIN_HAND);
            } else if (!p.addItem(relic)) p.drop(relic, false, net.minecraft.util.Prediction.SERVER_ONLY);
        });
    }

    private static void broke(BreakBlockEvent event) {
        if (Work.itself || event.isCanceled()) return;
        Eleventh b = of(event.getPlayer());
        if (b == null) return;
        BlockState s = event.getState();
        Vec3 at = Vec3.atCenterOf(event.getPos());
        if (s.is(BlockTags.LOGS)) b.saw(Skill.CHOP, s.getBlock().asItem(), at);
        else if (Work.ore(s)) b.saw(Skill.DIG, s.getBlock().asItem(), at);
        else if (plain(s)) b.saw(Skill.GATHER, s.getBlock().asItem(), at);
        else if (Work.ripe(s)) b.saw(Skill.HARVEST, s.getBlock().asItem(), at);
        else b.notices("breaking ", s.getBlock().asItem(), at);
    }

    /** Ordinary ground: what it can be asked to dig up. */
    private static boolean plain(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.CLAY);
    }

    private static void fished(ItemFishedEvent event) {
        if (event.isCanceled() || event.getDrops().isEmpty()) return;
        Eleventh b = of(event.getEntity());
        if (b != null) b.saw(Skill.FISH, event.getDrops().getFirst().getItem(), event.getHookEntity().position());
    }

    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.isCanceled() || event.getEntity() == null) return;
        Eleventh b = of(event.getEntity());
        if (b == null || b.placing()) return;
        var what = event.getPlacedBlock().getBlock();
        if (what instanceof TorchBlock) b.saw(Skill.LIGHT, what.asItem(), Vec3.atCenterOf(event.getPos()));
        else b.notices("placing ", what.asItem(), Vec3.atCenterOf(event.getPos()));
    }

    private static void killed(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof Enemy) || event.getSource().getEntity() == null) return;
        Eleventh b = of(event.getSource().getEntity());
        if (b != null) b.saw(Skill.FIGHT, Items.IRON_SWORD, event.getEntity().position());
    }

    private static void tossed(ItemTossEvent event) {
        // Sneaking means it: that is put down, not thrown.
        if (event.isCanceled() || event.getPlayer().isShiftKeyDown() || event.getEntity().getItem().is(Companion.ITEM.get())) return;
        Eleventh b = of(event.getPlayer());
        if (b != null) b.thrown(event.getEntity());
    }

    private static void said(ServerChatEvent event) {
        if (event.isCanceled() || !darktorch.ModConfigs.COMPANION_HEARS.getAsBoolean()) return;
        ServerPlayer who = event.getPlayer();
        List<String> line = Hearing.split(event.getRawText());
        if (line.isEmpty()) return;
        // A moment later, so that its answer comes after the question.
        for (Eleventh b : hearing(who, line)) b.hearSoon(who, line, b.calledIn(line), event.getRawText());
    }

    /** Those who take what somebody says as meant for them. An owner is heard from anywhere when they call it by its name. */
    static List<Eleventh> hearing(ServerPlayer who, List<String> line) {
        List<Eleventh> out = BODIES.values().stream().filter(b -> !b.isRemoved()).toList();
        // Somebody with one of their own out is talking to that one, unless they call another by a name only it has.
        List<Eleventh> theirs = out.stream().filter(b -> b.isOwner(who)).toList();
        List<Eleventh> called = (theirs.stream().anyMatch(b -> b.calledIn(line)) ? theirs : out).stream().filter(b -> b.calledIn(line)).toList();
        return (called.isEmpty() ? theirs.isEmpty() ? out : theirs : called).stream()
                .filter(b -> b.isOwner(who) && called.contains(b) || b.level() == who.level() && b.distanceToSqr(who) <= HEARS * HEARS).toList();
    }

    /** For a few seconds after the burst, nothing it blinded can turn on its owner again. */
    private static void retarget(LivingChangeTargetEvent event) {
        LivingEntity to = event.getNewAboutToBeSetTarget();
        if (to == null || !(event.getEntity() instanceof Mob mob)) return;
        Eleventh b = of(to);
        if (b != null && b.blinds(mob)) event.setNewAboutToBeSetTarget(null);
    }
}
