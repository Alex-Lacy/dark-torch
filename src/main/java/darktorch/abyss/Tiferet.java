package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.mob.Malach;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/** The rules of Tiferet: living and dead country, what counts as real light, and what counts as stealing. */
public final class Tiferet {
    private Tiferet() {}

    /** Twenty minutes, in ticks. Leaving doesn't end it. */
    public static final int THIEF_FOR = 24000;
    private static final String THIEF = "darktorch_thief";
    static final ResourceKey<LootTable> RELIQUARY = chest("tiferet_reliquary"), COURT = chest("tiferet_court");

    private static ResourceKey<LootTable> chest(String id) {
        return ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/" + id));
    }

    /** The Heart whose country a real position is in, or null. */
    public static @Nullable Heart country(ServerLevel level, Vec3 at) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.TIFERET) return null;
        Vec3 v = Slabs.virtual(at);
        return AbyssLight.map(level).hearts.nearest(v.x, v.y, v.z, Hearts.COUNTRY);
    }

    /** The real position of a place in a Heart's city. */
    public static Vec3 at(Heart h, double u, double y, double v) {
        return real(h, u, y, v).add(0.5, 0, 0.5);
    }

    static Vec3 real(Heart h, double u, double y, double v) {
        double[] at = h.out(u, v);
        return new Vec3(at[0] + Slabs.realX(AbyssMap.TIFERET, 0), y, at[1] + Slabs.realZ(AbyssMap.TIFERET, 0));
    }

    // ---- Real light ----

    public static int light(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || dark(level, Vec3.atCenterOf(pos))) return 0;
        int bright = level.getBrightness(LightLayer.BLOCK, pos);
        // A camp's own lamps wake nobody.
        return bright > 0 && camp(level, Vec3.atCenterOf(pos)) ? 0 : bright;
    }

    private static boolean camp(ServerLevel level, Vec3 at) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.TIFERET) return false;
        Vec3 v = Slabs.virtual(at);
        for (AbyssMap.Island i : AbyssLight.map(level).islands(AbyssMap.TIFERET, v.x - 1, v.z - 1, v.x + 1, v.z + 1, v.y - 30, v.y + 30))
            if (i.kind() == AbyssMap.Kind.CAMP && Math.hypot(i.x() - v.x, i.z() - v.z) < 24) return true;
        return false;
    }

    /** Whether what somebody is holding is a light. */
    public static boolean shines(ItemStack held) {
        return held.getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() >= 7 || held.is(Items.LAVA_BUCKET) || held.is(Items.CAMPFIRE);
    }

    public static boolean carriesLight(Player p) {
        return shines(p.getMainHandItem()) || shines(p.getOffhandItem()) || p.isOnFire() || p.hasEffect(LIT);
    }

    // ---- Lights out ----

    /** The Doorkeeper's flash: until it wears off you shine, and nothing about you is hidden. */
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.effect.MobEffect, net.minecraft.world.effect.MobEffect> LIT = Netzach.LIT, WINDED = Netzach.WINDED;
    /** How far from its middle a dark patch reaches, and how much of that is edge. */
    public static final double DARK = 32, DARK_EDGE = 8;
    private static final java.util.List<AbyssNet.Dark> DARKS = new java.util.concurrent.CopyOnWriteArrayList<>(), CLIENT_DARKS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** Puts out every lamp round a place, and the Heart's own light with them. Nothing is changed: it's only not lit. */
    public static void lightsOut(ServerLevel level, Vec3 at, int ticks) {
        AbyssNet.Dark d = new AbyssNet.Dark(at.x, at.y, at.z, level.getGameTime() + ticks);
        darkens(false, d);
        AbyssNet.dark(level, d);
    }

    static void darkens(boolean client, AbyssNet.Dark d) {
        var all = client ? CLIENT_DARKS : DARKS;
        if (all.size() > 16) all.remove(0);
        all.add(d);
    }

    public static boolean dark(ServerLevel level, Vec3 at) {
        if (DARKS.isEmpty()) return false;
        DARKS.removeIf(d -> d.until() < level.getGameTime() || d.until() > level.getGameTime() + 1200);
        for (AbyssNet.Dark d : DARKS) if (at.distanceToSqr(d.x(), d.y(), d.z()) < DARK * DARK) return true;
        return false;
    }

    /** The client's side of it: how much of the light is gone from a place, 0 to 1. */
    public static float gone(long time, Vec3 at) {
        CLIENT_DARKS.removeIf(d -> d.until() < time || d.until() > time + 1200);
        double most = 0;
        for (AbyssNet.Dark d : CLIENT_DARKS) most = Math.max(most, Math.clamp((DARK - Math.sqrt(at.distanceToSqr(d.x(), d.y(), d.z()))) / DARK_EDGE, 0, 1));
        return (float) most;
    }

    // ---- Theft ----

    /** The same mark, for whoever raises a hand against its Doorkeeper. */
    public static void stole(ServerLevel level, Player player, Heart h) {
        robbed(level, player, h);
    }

    /** Marks someone a thief in a Heart's country, and wakes whatever saw it. */
    static void robbed(ServerLevel level, Player player, Heart h) {
        if (player.isCreative() || player.isSpectator()) return;
        var all = player.getPersistentData().getCompoundOrEmpty(THIEF);
        String key = Long.toString(h.key());
        boolean known = all.getLongOr(key, 0L) > level.getGameTime();
        all.putLong(key, level.getGameTime() + THIEF_FOR);
        player.getPersistentData().put(THIEF, all);
        if (known) return;
        player.sendOverlayMessage(Component.translatable("message.darktorch.tiferet.thief"));
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4f, 0.5f);
        for (Malach m : level.getEntitiesOfClass(Malach.class, player.getBoundingBox().inflate(32), Malach::living)) m.wake();
    }

    public static boolean isThief(Player player, Heart h) {
        return player.getPersistentData().getCompoundOrEmpty(THIEF).getLongOr(Long.toString(h.key()), 0L) > player.level().getGameTime();
    }

    /** The nearest thief of a statue's own city, near enough for it to care. */
    public static @Nullable Player thief(ServerLevel level, Malach m, double within) {
        Player best = null;
        double least = within * within;
        Heart h = null;
        for (ServerPlayer p : level.players()) {
            double d = p.distanceToSqr(m);
            if (d > least || !AbyssRules.canHurt(p)) continue;
            if (h == null && (h = country(level, m.home())) == null) return null;
            if (!isThief(p, h)) continue;
            least = d;
            best = p;
        }
        return best;
    }

    /** Whoever a statue in a trial should go for. */
    public static @Nullable Player wrestler(ServerLevel level, Malach m) {
        return Trials.wrestler(level, m);
    }

    /** Whether it's a statue's turn to come at someone in its trial. */
    public static boolean turn(ServerLevel level, Malach m) {
        return Trials.turn(level, m);
    }

    /** The middle of the court a statue is wrestling in. */
    public static @Nullable Vec3 middle(ServerLevel level, Malach m) {
        return Trials.middle(level, m);
    }

    static void broken(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        Heart h = country(level, Vec3.atCenterOf(event.getPos()));
        if (h == null) return;
        ResourceKey<LootTable> loot = level.getBlockEntity(event.getPos()) instanceof RandomizableContainerBlockEntity c ? c.getLootTable() : null;
        if (COURT.equals(loot) && !event.getPlayer().isCreative()) {
            event.setCanceled(true);
            return;
        }
        BlockState s = event.getState();
        if (h.alive() && (s.getBlock() instanceof CityBlock && s.getValue(CityBlock.CITY) || RELIQUARY.equals(loot))) robbed(level, event.getPlayer(), h);
    }

    static void opened(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || !(level.getBlockEntity(event.getPos()) instanceof RandomizableContainerBlockEntity c) || c.getLootTable() == null) return;
        Heart h = country(level, Vec3.atCenterOf(event.getPos()));
        if (h == null || !h.alive()) return;
        if (RELIQUARY.equals(c.getLootTable())) robbed(level, event.getEntity(), h);
        else if (COURT.equals(c.getLootTable()) && !event.getEntity().isCreative() && !Trials.won(level, event.getEntity(), h, event.getPos())) {
            event.getEntity().sendOverlayMessage(Component.translatable("message.darktorch.tiferet.court_chest"));
            event.setCanceled(true);
        }
    }

    // ---- Every tick ----

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        Trials.tick(level);
        Keepers.tick(level);
        DisputersHall.tick(level);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || AbyssRules.slab(p) != AbyssMap.TIFERET) continue;
            darktorch.abyss.mob.AbyssSpawner.tick(level, AbyssLight.map(level), p);
            hold(level, p);
            if (level.getGameTime() % 20 == 0) {
                var advancement = level.getServer().getAdvancements().get(DarkTorchMod.id("heart"));
                if (advancement != null) p.getAdvancements().award(advancement, "reached");
            }
        }
    }

    /** A Heart holds up whoever falls through its chamber: the door in the crypt opens forty blocks above the nearest root, and a dead one's floor tears under them. */
    private static void hold(ServerLevel level, ServerPlayer p) {
        if (p.fallDistance < 2) return;
        Heart h = country(level, p.position());
        if (h == null || p.getY() > (h.alive() ? CityBuilder.crypt(h) : DisputersHall.floor(h) + 1) || p.getY() < h.y() - CityBuilder.CHAMBER) return;
        double x = Slabs.virtualX((long) Math.floor(p.getX())), z = Slabs.virtualZ((long) Math.floor(p.getZ()));
        if (Math.hypot(x - h.x(), z - h.z()) < CityBuilder.CHAMBER) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, true, false, false));
    }

    static @Nullable Entity find(ServerLevel level, UUID id) {
        return level.getEntity(id);
    }
}
