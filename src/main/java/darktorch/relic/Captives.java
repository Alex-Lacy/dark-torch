package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import darktorch.fight.Lilith;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Who's in the Brazen Vessel, and what becomes of them. Everything about it is kept with the world and not in the jar, so a jar that's lost,
 * burnt or shut away can't keep anybody: if nobody has been seen to carry it for two seconds, whoever was in it is let out where it last
 * stood on solid ground.
 */
public final class Captives extends SavedData {
    /** How near death they have to be. */
    public static final float HEARTS_LEFT = 6, SHARE_LEFT = 0.5f;
    /** Ticks: a villager's or a beast's hidden while, how long the jar rests after somebody breaks out, how long till there's a new board, how long nothing hurts them, how long it may lie. */
    public static final int LEAST = 25 * 1200, MOST = 35 * 1200, RESTS = 10 * 1200, NEW_BOARD = 15 * 20, UNHURT = 10 * 20, LIES = 30 * 20, UNSEEN = 40;
    private static final long DAY = 24 * 60 * 60 * 1000L, LEAST_REST = 10 * 60 * 1000L;
    private static final String KEPT = "darktorch_vessel", SAFE = "darktorch_vessel_unhurt";

    /** One of them. */
    static final class Captive {
        final UUID id, by;
        final Optional<UUID> who;
        final String name, byName;
        final CompoundTag body;
        final long breaks;
        final int offering;
        ResourceKey<Level> dimension;
        Vec3 safe;
        Optional<BlockPos> altar;
        int light, dark;

        int seen, lay, wait, done, told;
        @Nullable Entity carrier;
        @Nullable Mines mines;
        @Nullable Wicks wicks;
        @Nullable Entity shown;

        Captive(UUID id, UUID by, String byName, Optional<UUID> who, String name, CompoundTag body, long breaks, int offering, ResourceKey<Level> dimension, Vec3 safe, Optional<BlockPos> altar, List<Integer> gem) {
            this.id = id;
            this.by = by;
            this.byName = byName;
            this.who = who;
            this.name = name;
            this.body = body;
            this.breaks = breaks;
            this.offering = offering;
            this.dimension = dimension;
            this.safe = safe;
            this.altar = altar;
            light = gem.get(0);
            dark = gem.get(1);
        }

        static final Codec<Captive> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("id").forGetter(c -> c.id), UUIDUtil.CODEC.fieldOf("by").forGetter(c -> c.by), Codec.STRING.fieldOf("by_name").forGetter(c -> c.byName),
                UUIDUtil.CODEC.optionalFieldOf("who").forGetter(c -> c.who), Codec.STRING.fieldOf("name").forGetter(c -> c.name), CompoundTag.CODEC.fieldOf("body").forGetter(c -> c.body), Codec.LONG.fieldOf("breaks").forGetter(c -> c.breaks),
                Codec.INT.fieldOf("offering").forGetter(c -> c.offering), ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(c -> c.dimension), Vec3.CODEC.fieldOf("safe").forGetter(c -> c.safe),
                BlockPos.CODEC.optionalFieldOf("altar").forGetter(c -> c.altar), Codec.INT.listOf(2, 2).fieldOf("gem").forGetter(c -> List.of(c.light, c.dark))).apply(i, Captive::new));

        Lilith.Offering what() {
            return Lilith.Offering.values()[offering];
        }
    }

    /** Somebody who wasn't there when it ended: where they come out, or that they were offered. */
    private record Owed(ResourceKey<Level> dimension, Vec3 at, boolean offered) {
        static final Codec<Owed> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Owed::dimension), Vec3.CODEC.fieldOf("at").forGetter(Owed::at), Codec.BOOL.fieldOf("offered").forGetter(Owed::offered)).apply(i, Owed::new));
    }

    private static final Codec<Captives> CODEC = RecordCodecBuilder.create(i -> i.group(Captive.CODEC.listOf().fieldOf("held").forGetter(c -> List.copyOf(c.held.values())),
            Codec.STRING.listOf().fieldOf("tried").forGetter(c -> List.copyOf(c.tried)), Codec.STRING.listOf().fieldOf("offered").forGetter(c -> List.copyOf(c.offered)), Codec.STRING.listOf().fieldOf("called").forGetter(c -> List.copyOf(c.called)),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("cold").forGetter(c -> Map.copyOf(c.cold)), Codec.unboundedMap(Codec.STRING, Owed.CODEC).fieldOf("owed").forGetter(c -> Map.copyOf(c.owed)), Codec.INT.fieldOf("times").forGetter(c -> c.times)).apply(i, Captives::new));
    private static final SavedDataType<Captives> TYPE = new SavedDataType<>(DarkTorchMod.id("captives"), () -> new Captives(List.of(), List.of(), List.of(), List.of(), Map.of(), Map.of(), 0), CODEC);

    private final Map<UUID, Captive> held = new HashMap<>();
    /** Every captor and player there has been, the players who've been offered, and the captors who've called her before. */
    private final Set<String> tried, offered, called;
    /** Until when each altar is cold, by the clock on the wall. "all" is every one of them. */
    private final Map<String, Long> cold;
    private final Map<String, Owed> owed;
    private int times;
    /** Jars that somebody has just broken out of. */
    private final Set<UUID> broken = new HashSet<>();

    private Captives(List<Captive> held, List<String> tried, List<String> offered, List<String> called, Map<String, Long> cold, Map<String, Owed> owed, int times) {
        for (Captive c : held) this.held.put(c.id, c);
        this.tried = new HashSet<>(tried);
        this.offered = new HashSet<>(offered);
        this.called = new HashSet<>(called);
        this.cold = new HashMap<>(cold);
        this.owed = new HashMap<>(owed);
        this.times = times;
    }

    /** How many times the jar's been found. */
    public int times() {
        return times;
    }

    void found() {
        times++;
        setDirty();
    }

    public static Captives of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    static void register(IEventBus bus) {
        bus.addListener(SealedJar::tick);
        bus.addListener((ServerTickEvent.Post e) -> of(e.getServer()).tick(e.getServer()));
        bus.addListener((LivingDeathEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) for (Captive c : List.copyOf(of(p.level().getServer()).held.values())) if (c.carrier == p && c.altar.isEmpty()) of(p.level().getServer()).frees(p.level().getServer(), c, false);
        });
        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) of(p.level().getServer()).back(p);
        });
        bus.addListener((LivingIncomingDamageEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().getLongOr(SAFE, 0) > p.level().getGameTime() && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setCanceled(true);
        });
        // Whoever was offered bears it for good, wherever their name is written.
        bus.addListener((PlayerEvent.NameFormat e) -> {
            if (e.getEntity() instanceof ServerPlayer p && isOffered(p)) e.setDisplayname(e.getDisplayname().copy().append(Component.literal(" \u25C7").withColor(0xB08CFF)));
        });
        bus.addListener((PlayerEvent.TabListNameFormat e) -> {
            if (e.getEntity() instanceof ServerPlayer p && isOffered(p)) e.setDisplayName((e.getDisplayName() == null ? p.getName() : e.getDisplayName()).copy().append(Component.literal(" \u25C7").withColor(0xB08CFF)));
        });
    }

    // ---- Asking ----

    public static boolean isOffered(ServerPlayer p) {
        return p.level().getServer() != null && of(p.level().getServer()).offered.contains(p.getUUID().toString());
    }

    public static boolean isHeld(ServerPlayer p) {
        return p.level().getServer() != null && of(p.level().getServer()).holding(p.getUUID()) != null;
    }

    private @Nullable Captive holding(UUID who) {
        for (Captive c : held.values()) if (c.who.isPresent() && c.who.get().equals(who)) return c;
        return null;
    }

    static Lilith.@Nullable Offering kind(LivingEntity e) {
        if (e instanceof Player) return Lilith.Offering.PLAYER;
        if (e instanceof AbstractVillager) return Lilith.Offering.VILLAGER;
        if (e instanceof Goat || EntityType.getKey(e.getType()).getPath().contains("ram")) return Lilith.Offering.RAM;
        return e instanceof Sheep ? Lilith.Offering.SHEEP : null;
    }

    private static String pair(Player by, Player who) {
        return by.getUUID() + "/" + who.getUUID();
    }

    /** Why it won't take them, as the end of a message's name; empty if there's nothing to say; null if it will. */
    public static @Nullable String refuses(ServerPlayer by, ItemStack vessel, LivingEntity to) {
        Lilith.Offering kind = kind(to);
        if (kind == null || !to.isAlive()) return "";
        if (BrazenVessel.full(vessel)) return "is_full";
        if (vessel.getOrDefault(Relics.SPENT.get(), 0L) > by.level().getGameTime()) return "rests";
        if (to.distanceTo(by) > 4) return "";
        Captives all = of(by.level().getServer());
        if (to instanceof ServerPlayer p) {
            if (!Blows.fair(p) || !by.canHarmPlayer(p)) return "";
            if (all.offered.contains(p.getUUID().toString())) return "was_offered";
            if (all.tried.contains(pair(by, p))) return "had_them";
            return p.getHealth() > HEARTS_LEFT ? "too_strong" : null;
        }
        if (!(to instanceof Mob m) || m instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerReference() != null && !o.getOwnerReference().matches(by)) return "";
        return m.getHealth() > m.getMaxHealth() * SHARE_LEFT ? "too_strong_beast" : null;
    }

    // ---- In ----

    public static void takes(ServerPlayer by, ItemStack vessel, LivingEntity to) {
        ServerLevel level = by.level();
        Captives all = of(level.getServer());
        CompoundTag body = new CompoundTag();
        String name = to instanceof Player p ? p.getGameProfile().name() : to.getName().getString();
        if (to instanceof Mob m) {
            var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            m.dropLeash();
            m.saveWithoutId(out);
            body = out.buildResult();
            body.putString("id", EntityType.getKey(m.getType()).toString());
            for (String gone : new String[] {"Motion", "leash", "Passengers", "Fire", "HurtTime"}) body.remove(gone);
        }
        int colour = 0x808080 | to.getUUID().hashCode() & 0x7F7F7F;
        Captive c = new Captive(UUID.randomUUID(), by.getUUID(), by.getGameProfile().name(), to instanceof Player ? Optional.of(to.getUUID()) : Optional.empty(), name, body,
                level.getGameTime() + LEAST + by.getRandom().nextInt(MOST - LEAST), kind(to).ordinal(), level.dimension(), by.position(), Optional.empty(), List.of(colour, colour >> 1 & 0x7F7F7F));
        c.carrier = by;
        c.seen = level.getServer().getTickCount();
        all.held.put(c.id, c);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.getX(), to.getY(0.5), to.getZ(), 60, 0.3, 0.6, 0.3, 0.2);
        level.playSound(null, to.blockPosition(), SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 1.4f, 0.5f);
        level.playSound(null, to.blockPosition(), SoundEvents.COPPER_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.4f, 0.6f);
        if (to instanceof ServerPlayer p) {
            all.tried.add(pair(by, p));
            enters(p);
            p.sendSystemMessage(Component.translatable("message.darktorch.vessel.in", by.getDisplayName()));
        } else to.discard();
        vessel.set(Relics.HOLDS.get(), new BrazenVessel.Holds(c.id, name));
        all.setDirty();
    }

    private static void enters(ServerPlayer p) {
        if (!p.getPersistentData().contains(KEPT)) p.getPersistentData().putString(KEPT, p.gameMode.getGameModeForPlayer().getName());
        p.stopRiding();
        p.ejectPassengers();
        p.closeContainer();
        p.stopUsingItem();
        p.setGameMode(GameType.SPECTATOR);
    }

    /** The jar has been seen, in somebody's things or lying somewhere. */
    static void carried(ServerLevel level, ItemStack vessel, Entity by) {
        BrazenVessel.Holds h = vessel.get(Relics.HOLDS.get());
        if (h == null) return;
        Captives all = of(level.getServer());
        Captive c = all.held.get(h.id());
        if (c == null || c.altar.isPresent()) {
            // They've gone, or it's a copy.
            vessel.remove(Relics.HOLDS.get());
            if (all.broken.remove(h.id())) vessel.set(Relics.SPENT.get(), level.getGameTime() + RESTS);
            return;
        }
        int now = level.getServer().getTickCount();
        c.lay = by instanceof ItemEntity ? c.lay + 1 : 0;
        if (c.carrier != by) c.carrier = by;
        c.seen = now;
        BlockPos under = BlockPos.containing(by.getX(), by.getY() - 0.2, by.getZ());
        if (by.onGround() && !level.getBlockState(under).getCollisionShape(level, under).isEmpty()) {
            c.dimension = level.dimension();
            c.safe = by.position();
            all.setDirty();
        }
    }

    // ---- While they're in it ----

    private void tick(MinecraftServer server) {
        int now = server.getTickCount();
        for (Captive c : List.copyOf(held.values())) {
            // After the world has been shut, whoever carried it gets the same two seconds.
            if (c.seen == 0) c.seen = now;
            ServerPlayer who = c.who.map(server.getPlayerList()::getPlayer).orElse(null);
            if (c.altar.isPresent()) {
                ServerLevel level = server.getLevel(c.dimension);
                // The world was shut in the middle of it, so there's no telling who'd have won.
                if (level == null || Lilith.in(level) == null) ends(server, c, Lilith.End.FLED, null);
                else if (who != null) sees(server, who, c, level, Vec3.atBottomCenterOf(c.altar.get()).add(0, 2.9, 0), -1);
            } else if (now - c.seen > UNSEEN || c.lay > LIES || c.carrier instanceof ServerPlayer p && (p.hasDisconnected() || !p.isAlive())) frees(server, c, false);
            else if (c.who.isEmpty()) {
                if (c.carrier != null && c.carrier.level().getGameTime() >= c.breaks) breaks(server, c);
                else if (c.carrier != null && now % 200 == 0) c.carrier.level().playSound(null, c.carrier.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 0.5f, 0.5f);
            } else if (who != null && c.carrier != null) sees(server, who, c, (ServerLevel) c.carrier.level(), c.carrier.position().add(0, 1, 0), c.carrier.getId());
        }
    }

    private void sees(MinecraftServer server, ServerPlayer p, Captive c, ServerLevel level, Vec3 at, int carrier) {
        if (p.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) enters(p);
        if (p.getCamera() != p) p.setCamera(p);
        if (p.level() != level || p.position().distanceToSqr(at) > 64) p.teleportTo(level, at.x, at.y, at.z, Set.of(), p.getYRot(), p.getXRot(), true);
        int seat = carrier < 0 ? VesselNet.SET : VesselNet.CARRIED;
        if (c.told != seat || server.getTickCount() % 10 == 0) RelicNet.send(p, new VesselNet.Seat(seat, carrier, at));
        c.told = seat;
        if (c.wait > 0) c.wait--;
        else if (carrier >= 0 && c.mines == null) {
            c.mines = new Mines();
            shows(p, c);
        } else if (carrier < 0 && c.wicks == null && c.done < 4) {
            c.wicks = new Wicks(p.getRandom());
            shows(p, c);
        }
        if (server.getTickCount() % 100 == 0) shows(p, c);
    }

    private static void shows(ServerPlayer p, Captive c) {
        boolean set = c.altar.isPresent();
        byte[] cells = set ? c.wicks == null ? new byte[0] : c.wicks.shown() : c.mines == null ? new byte[0] : c.mines.shown();
        RelicNet.send(p, new VesselNet.Board(set ? VesselNet.SET : VesselNet.CARRIED, cells, c.wait, c.done));
    }

    /** They've touched a place on their board. */
    public static void touched(ServerPlayer p, int cell) {
        MinecraftServer server = p.level().getServer();
        Captives all = of(server);
        Captive c = all.holding(p.getUUID());
        if (c == null || c.wait > 0) return;
        if (c.altar.isPresent()) {
            if (c.wicks == null) return;
            if (c.wicks.touch(cell)) {
                c.wicks = null;
                c.wait = 60;
                if (Lilith.in(server.getLevel(c.dimension)) instanceof Lilith l && l.board()) c.done++;
                else c.done = 4;
                p.sendOverlayMessage(Component.translatable("message.darktorch.vessel.board_" + (c.done >= 4 ? "last" : "done")));
            }
            shows(p, c);
            return;
        }
        if (c.mines == null) return;
        switch (c.mines.dig(cell, p.getRandom())) {
            case MINE -> {
                shows(p, c);
                c.mines = null;
                c.wait = NEW_BOARD;
                if (c.carrier != null) c.carrier.level().playSound(null, c.carrier.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 1, 0.5f);
            }
            case SOLVED -> all.breaks(server, c);
            case OPENED -> shows(p, c);
            default -> {}
        }
    }

    static void coloured(ServerPlayer p, int light, int dark) {
        Captives all = of(p.level().getServer());
        if (!(all.holding(p.getUUID()) instanceof Captive c)) return;
        c.light = light;
        c.dark = dark;
        all.setDirty();
    }

    // ---- Out ----

    /** By their own doing: beside whoever carries it, quite well. */
    private void breaks(MinecraftServer server, Captive c) {
        broken.add(c.id);
        if (c.carrier != null && c.carrier.isAlive()) {
            c.dimension = c.carrier.level().dimension();
            c.safe = beside(c.carrier);
            ((ServerLevel) c.carrier.level()).playSound(null, c.carrier.blockPosition(), SoundEvents.COPPER_BREAK, SoundSource.PLAYERS, 1.6f, 0.6f);
        }
        frees(server, c, true);
    }

    private static Vec3 beside(Entity e) {
        for (int k = 0; k < 8; k++) {
            Vec3 at = e.position().add(Vec3.directionFromRotation(0, e.getYRot() + 90 + k * 45).scale(1.2));
            if (e.level().noCollision(e, e.getBoundingBox().move(at.subtract(e.position())))) return at;
        }
        return e.position();
    }

    private void frees(MinecraftServer server, Captive c, boolean unhurt) {
        if (held.remove(c.id) == null) return;
        setDirty();
        ServerLevel level = server.getLevel(c.dimension);
        if (level == null) level = server.overworld();
        if (c.who.isPresent()) {
            ServerPlayer p = server.getPlayerList().getPlayer(c.who.get());
            if (p == null) owed.put(c.who.get().toString(), new Owed(level.dimension(), c.safe, false));
            else out(p, level, c.safe);
        } else {
            level.getChunkAt(BlockPos.containing(c.safe));
            var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.Identifier.parse(c.body.getStringOr("id", "minecraft:sheep"))).orElse(null);
            if (type != null && type.create(level, EntitySpawnReason.MOB_SUMMONED) instanceof Mob m) {
                m.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), c.body));
                m.snapTo(c.safe.x, c.safe.y, c.safe.z, m.getYRot(), 0);
                m.setDeltaMovement(Vec3.ZERO);
                level.addFreshEntity(m);
            }
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, c.safe.x, c.safe.y + 1, c.safe.z, 60, 0.3, 0.6, 0.3, 0.2);
        level.playSound(null, BlockPos.containing(c.safe), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.4f, 0.6f);
    }

    private static void out(ServerPlayer p, ServerLevel level, Vec3 at) {
        String was = p.getPersistentData().getStringOr(KEPT, "survival");
        p.getPersistentData().remove(KEPT);
        p.setCamera(p);
        p.teleportTo(level, at.x, at.y, at.z, Set.of(), p.getYRot(), p.getXRot(), true);
        p.setGameMode(GameType.byName(was, GameType.SURVIVAL));
        p.setHealth(p.getMaxHealth());
        p.clearFire();
        p.resetFallDistance();
        p.setDeltaMovement(Vec3.ZERO);
        p.getPersistentData().putLong(SAFE, level.getGameTime() + UNHURT);
        RelicNet.send(p, new VesselNet.Seat(VesselNet.OUT, -1, at));
    }

    /** They've come back to the world, and may have been let out or offered while they were away. */
    private void back(ServerPlayer p) {
        Owed o = owed.remove(p.getUUID().toString());
        if (o != null) {
            setDirty();
            ServerLevel level = p.level().getServer().getLevel(o.dimension);
            if (level == null) level = p.level().getServer().overworld();
            out(p, level, o.at);
            if (o.offered) consumes(p);
        } else if (p.getPersistentData().contains(KEPT) && holding(p.getUUID()) == null) out(p, p.level(), p.position());
    }

    // ---- The altar ----

    /** The altar one of these stones belongs to, and which way she'd look from its throne, if it has one. */
    private record Altar(BlockPos middle, Direction faces) {}

    private static @Nullable Altar altar(Level level, BlockPos at) {
        var stone = AbyssBlocks.OFFERING_STONE.get();
        while (level.getBlockState(at.above()).is(stone)) at = at.above();
        for (Direction along : new Direction[] {Direction.EAST, Direction.SOUTH}) {
            BlockPos m = at;
            while (level.getBlockState(m.relative(along.getOpposite())).is(stone)) m = m.relative(along.getOpposite());
            m = m.relative(along);
            if (!level.getBlockState(m).is(stone) || !level.getBlockState(m.relative(along)).is(stone)) continue;
            for (Direction to : new Direction[] {along.getClockWise(), along.getCounterClockWise()})
                if (level.getBlockState(m.relative(to, 14).below()).is(AbyssBlocks.CLEAN_MARBLE.get())) return new Altar(m, to.getOpposite());
        }
        return null;
    }

    private static String key(BlockPos p) {
        return p.getX() + " " + p.getY() + " " + p.getZ();
    }

    /** Sets a full jar in an altar. Returns why not, as the end of a message's name, or null if it's done. */
    /** How long every other altar rests after a fight: six times its length for a person given up, ten minutes at least; ten minutes after a sheep, ram or villager, however long that took, so one left on an altar can't shut every altar for hours. */
    public static long othersRest(Lilith.Offering what, long fought) {
        return what == Lilith.Offering.PLAYER ? Math.max(LEAST_REST, fought * 6) : LEAST_REST;
    }

    public static @Nullable String sets(ServerPlayer by, ItemStack vessel, BlockPos at) {
        ServerLevel level = by.level();
        Captives all = of(level.getServer());
        BrazenVessel.Holds h = vessel.get(Relics.HOLDS.get());
        Captive c = h == null ? null : all.held.get(h.id());
        if (c == null || c.altar.isPresent()) return "altar_empty";
        Altar a = altar(level, at);
        if (a == null) return "altar_silent";
        long now = System.currentTimeMillis();
        if (all.cold.getOrDefault(key(a.middle), 0L) > now) return "altar_cold";
        if (all.cold.getOrDefault("all", 0L) > now) return "altar_rests";
        // Her seat is three over the floor, and so is the top of the steps.
        Vec3 seat = Vec3.atBottomCenterOf(a.middle.relative(a.faces.getOpposite(), 14)).add(Vec3.atLowerCornerOf(a.faces.getUnitVec3i()).scale(-0.5));
        long started = now;
        Lilith l = Lilith.called(level, seat, a.faces.toYRot(), 3, by, c.what(), all.called.contains(by.getUUID().toString()), new Lilith.Ends() {
            @Override
            public void of(ServerLevel in, Lilith her, Lilith.End how, @Nullable ServerPlayer caller) {
                long over = System.currentTimeMillis();
                all.cold.put(key(a.middle), over + DAY);
                all.cold.put("all", over + othersRest(c.what(), over - started));
                all.ends(in.getServer(), c, how, caller);
            }

            @Override
            public ItemStack crown() {
                return c.who.isEmpty() ? new ItemStack(Relics.RAMS_CROWN.get()) : CrownOfSacrifice.of(new CrownOfSacrifice.Offered(c.who.get(), c.name, by.getUUID(), by.getGameProfile().name()), c.light, c.dark);
            }
        });
        if (l == null) return "altar_silent";
        all.called.add(by.getUUID().toString());
        c.altar = Optional.of(a.middle);
        c.dimension = level.dimension();
        c.safe = Vec3.atBottomCenterOf(a.middle).add(Vec3.atLowerCornerOf(a.faces.getUnitVec3i()).scale(3)).add(0, -1, 0);
        c.carrier = null;
        c.mines = null;
        c.wait = 0;
        vessel.shrink(1);
        level.playSound(null, a.middle, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.4f, 0.5f);
        level.playSound(null, a.middle, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 2, 0.5f);
        level.getServer().getPlayerList().getPlayers().stream().filter(p -> c.who.filter(p.getUUID()::equals).isPresent()).forEach(p -> p.sendSystemMessage(Component.translatable("message.darktorch.vessel.set")));
        all.setDirty();
        return null;
    }

    /** She's beaten, or she isn't. */
    private void ends(MinecraftServer server, Captive c, Lilith.End how, @Nullable ServerPlayer caller) {
        if (!held.containsKey(c.id)) return;
        setDirty();
        ServerLevel level = server.getLevel(c.dimension);
        if (how == Lilith.End.WON) {
            held.remove(c.id);
            RelicRegister.of(server.overworld()).lost(Relics.BRAZEN_VESSEL.get());
            if (c.who.isEmpty()) return;
            offered.add(c.who.get().toString());
            ServerPlayer p = server.getPlayerList().getPlayer(c.who.get());
            if (p == null) owed.put(c.who.get().toString(), new Owed(c.dimension, c.safe, true));
            else {
                out(p, level, c.safe);
                consumes(p);
            }
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.darktorch.vessel.offered", c.name, c.byName).withColor(0xB08CFF), false);
            return;
        }
        frees(server, c, true);
        // The one who was to be offered leaves with the jar. One that held a beast goes back to where it's found.
        if (c.who.isPresent() && level != null) {
            ItemEntity jar = new ItemEntity(level, c.safe.x, c.safe.y + 0.5, c.safe.z, RelicRegister.of(level).again(Relics.BRAZEN_VESSEL.get()));
            jar.setUnlimitedLifetime();
            jar.setTarget(c.who.get());
            level.addFreshEntity(jar);
        } else RelicRegister.of(server.overworld()).lost(Relics.BRAZEN_VESSEL.get());
    }

    /** Everything they carried goes with them. Relics that there's only one of go back to where they're found. */
    private static void consumes(ServerPlayer p) {
        RelicRegister register = RelicRegister.of(p.level());
        List<ItemStack> all = new ArrayList<>(Relics.worn(p));
        for (ItemStack s : p.getInventory()) all.add(s);
        all.add(p.containerMenu.getCarried());
        for (ItemStack s : all) lost(register, s);
        for (ItemStack s : List.copyOf(Relics.worn(p))) s.setCount(0);
        Relics.clear(p);
        p.getInventory().clearContent();
        p.containerMenu.setCarried(ItemStack.EMPTY);
        p.setExperienceLevels(0);
        p.setExperiencePoints(0);
        p.getPersistentData().remove(SAFE);
        p.refreshDisplayName();
        p.refreshTabListName();
        // Nothing answers for them.
        p.hurtServer(p.level(), p.damageSources().genericKill(), Float.MAX_VALUE);
    }

    private static void lost(RelicRegister register, ItemStack s) {
        if (s.isEmpty()) return;
        if (s.getItem() instanceof RelicItem r && r.unique) register.lost(r);
        var in = s.get(DataComponents.CONTAINER);
        if (in != null) in.nonEmptyItemCopyStream().forEach(q -> lost(register, q));
        var bundle = s.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) bundle.itemCopies().forEach(q -> lost(register, q));
    }

    // ---- For the tests ----

    /** Ticks till whatever's in there breaks out. */
    public static long left(MinecraftServer server, ItemStack vessel) {
        Captive c = of(server).held.get(vessel.get(Relics.HOLDS.get()).id());
        return c.breaks - server.overworld().getGameTime();
    }

    public static @Nullable Mines board(ServerPlayer p) {
        Captive c = of(p.level().getServer()).holding(p.getUUID());
        return c == null ? null : c.mines;
    }

    public static void warms(MinecraftServer server) {
        of(server).cold.clear();
    }
}
