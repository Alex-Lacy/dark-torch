package darktorch.garden.fledge;

import darktorch.endgame.Endgame;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/** What happens to somebody on a trip, and what they do: it goes into the {@link Trip} of the egg they carry. */
final class Deeds {
    private Deeds() {}

    /** Bosses that have been hurt, and by whom, so that whoever helped is credited from however far off. */
    private static final Map<UUID, Set<UUID>> HURT = new HashMap<>();

    static void listen(IEventBus bus) {
        AbyssDeeds.listen(bus);
        bus.addListener(EventPriority.LOWEST, Deeds::hurt);
        bus.addListener(EventPriority.LOWEST, Deeds::died);
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p) moved(p);
        });
        // Both false: the night was slept through.
        bus.addListener((PlayerWakeUpEvent e) -> {
            if (e.wakeImmediately() || e.updateLevel()) return;
            did(e.getEntity(), Tail.CRESCENT);
            if (e.getEntity() instanceof ServerPlayer p) Lofts.of(p.level().getServer()).slept(p);
        });
        bus.addListener(EventPriority.LOWEST, (ItemFishedEvent e) -> {
            if (e.getEntity() != null && e.getDrops().stream().anyMatch(s -> s.is(ItemTags.FISHES))) did(e.getEntity(), Tail.FISH);
        });
        bus.addListener(EventPriority.LOWEST, (BlockDropsEvent e) -> {
            if (e.getBreaker() instanceof Player p && e.getState().getBlock() instanceof CropBlock crop && crop.isMaxAge(e.getState())) did(p, Tail.WHEAT);
        });
        bus.addListener((TradeWithVillagerEvent e) -> did(e.getEntity(), Tail.BOB));
    }

    static void forget() {
        HURT.clear();
        AbyssDeeds.forget();
    }

    /** Changes the trip somebody is on, if they are on one. */
    private static void trip(Player player, Consumer<Trip> with) {
        if (!(player instanceof ServerPlayer p) || p.level().getServer() == null) return;
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        if (loft == null || !loft.trip.committed || loft.carried(Stage.EGG) == null) return;
        with.accept(loft.trip);
        lofts.setDirty();
        lofts.sling(p);
    }

    static void did(Player player, Tail deed) {
        if (deed == Tail.CRESCENT && player instanceof ServerPlayer p) {
            Loft loft = Lofts.of(p.level().getServer()).get(p.getUUID());
            if (loft == null || !loft.away(p.level(), p.position())) return;
        }
        trip(player, t -> t.did(deed));
    }

    // ---- Bosses ----

    static @Nullable Tail boss(EntityType<?> type) {
        return type == EntityTypes.ELDER_GUARDIAN ? Tail.SPINED_FAN : type == EntityTypes.WITHER ? Tail.BLACK_PLUMES : type == EntityTypes.ENDER_DRAGON ? Tail.STREAMER
                : type == Endgame.ABADDON.get() ? Tail.BURNT_PINION : AbyssDeeds.boss(type);
    }

    /** Credits whoever hurt it, wherever they are, and whoever stands near it. */
    static void fell(Entity boss, Tail tail) {
        Set<UUID> helped = HURT.remove(boss.getUUID());
        if (boss.level().getServer() == null) return;
        for (ServerPlayer p : boss.level().getServer().getPlayerList().getPlayers())
            if (helped != null && helped.contains(p.getUUID()) || p.level() == boss.level() && p.distanceTo(boss) <= Numbers.BOSS_CREDIT_BLOCKS) did(p, tail);
    }

    // ---- Harm ----

    private static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof ServerPlayer by && event.getInflictedDamage() > 0) {
            Entity boss = boss(event.getEntity().getType()) != null ? event.getEntity() : AbyssDeeds.hurt(event.getEntity());
            if (boss != null) HURT.computeIfAbsent(boss.getUUID(), k -> new HashSet<>()).add(by.getUUID());
        }
        // Climbing through a veil sets the health outright and never comes here.
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getHealthDamage() <= 0) return;
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        if (loft == null) return;
        long now = Lofts.now(p.level().getServer());
        loft.duckUntil = now + Numbers.DUCK_TICKS;
        trip(p, t -> {
            if (t.hit(lasting(event.getSource()), now)) Sounds.peep(p);
        });
        lofts.sling(p);
    }

    /** The kind of harm this is, if it's one that goes on hurting: all of it is one hit until it stops for a while. */
    static @Nullable String lasting(DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE) && source.getDirectEntity() == null) return "fire";
        if (source.is(DamageTypeTags.IS_DROWNING)) return "drowning";
        if (source.is(DamageTypeTags.IS_FREEZING)) return "freezing";
        if (source.is(DamageTypes.STARVE)) return "hunger";
        if (source.is(DamageTypes.WITHER)) return "wither";
        // Stuck in a block.
        if (source.is(DamageTypes.IN_WALL)) return "wall";
        return source.is(NeoForgeMod.POISON_DAMAGE) ? "poison" : null;
    }

    private static void died(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getEntity() instanceof ServerPlayer p) trip(p, t -> t.died = true);
        Tail tail = boss(event.getEntity().getType());
        if (tail != null) fell(event.getEntity(), tail);
    }

    // ---- Going ----

    static void moved(ServerPlayer p) {
        Loft loft = Lofts.of(p.level().getServer()).get(p.getUUID());
        if (loft == null) return;
        boolean riding = p.isPassenger(), wet = p.isInWater();
        loft.airborne = riding || wet || p.onGround() ? 0 : loft.airborne + 1;
        Vec3 at = p.position(), last = loft.lastLevel == p.level().dimension() ? loft.last : null;
        loft.last = at;
        loft.lastLevel = p.level().dimension();
        if (last == null || !loft.trip.committed || p.isSpectator()) return;
        Trip.Way way = way(riding, wet, p.isFallFlying() || p.getAbilities().flying, loft.airborne);
        go(loft.trip, way, at.subtract(last));
    }

    static Trip.Way way(boolean riding, boolean wet, boolean flying, int airborne) {
        return riding || wet ? Trip.Way.CARRIED : flying || airborne > Numbers.AIRBORNE_TICKS ? Trip.Way.AIR : Trip.Way.FOOT;
    }

    /** One tick's movement. Only the sideways part counts, and none of it if they were teleported. */
    static void go(Trip trip, Trip.Way way, Vec3 by) {
        if (by.length() <= Numbers.TELEPORT_BLOCKS) trip.gone[way.ordinal()] += by.horizontalDistance();
    }
}
