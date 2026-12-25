package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GroveSpear;
import darktorch.abyss.mob.RisenPlayer;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Voices;
import darktorch.abyss.mob.WoodKing;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The grove by the lake, as at Nemi: whoever breaks a branch from its tree may fight the King of the Wood for his place, and
 * whoever wins it keeps it until somebody does the same. There's one King for the whole world, and he wears the face and
 * the arms of the last to win. The design is tiferet-boss-king-of-the-wood.md.
 */
public final class Grove {
    private Grove() {}

    /** How far the ring goes, and how far a challenger may wander before the duel's over. */
    public static final double RING = 27, STRAY = 34;
    /** How long somebody may keep off the ground before he loses interest. */
    private static final int NOT_STANDING = 400;
    /** Between one reward and the next, for each person at each grove. */
    private static final long AGAIN = 3L * 24 * 60 * 60 * 1000;
    /**
     * The branch fills the challenger's other hand, so there's no shield and no totem in it. AL hasn't ruled on this yet: with
     * this off the branch goes in the pack and the hand is free.
     */
    static final boolean BRANCH_IN_HAND = true;
    private static final ColorParticleOption LEAF = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFF2B93A);

    // ---- The one King ----

    /** What there is to know of the last winner: who, what they had on and in hand, and the relics they wore. All of it is only a picture. */
    public record Reign(ResolvableProfile who, UUID id, String name, Map<EquipmentSlot, ItemStack> has, List<ItemStack> relics) {
        static final Codec<Reign> CODEC = RecordCodecBuilder.create(i -> i.group(ResolvableProfile.CODEC.fieldOf("who").forGetter(Reign::who), UUIDUtil.CODEC.fieldOf("id").forGetter(Reign::id), Codec.STRING.fieldOf("name").forGetter(Reign::name),
                Codec.unboundedMap(EquipmentSlot.CODEC, ItemStack.CODEC).fieldOf("has").forGetter(Reign::has), ItemStack.CODEC.listOf().fieldOf("relics").forGetter(Reign::relics)).apply(i, Reign::new));
    }

    static final class Throne extends SavedData {
        private static final Codec<Throne> CODEC = RecordCodecBuilder.create(i -> i.group(Reign.CODEC.optionalFieldOf("king").forGetter(t -> Optional.ofNullable(t.king)),
                Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("rewarded").forGetter(t -> Map.copyOf(t.rewarded)),
                Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).fieldOf("news").forGetter(t -> Map.copyOf(t.news)),
                Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("empty", Map.of()).forGetter(t -> Map.copyOf(t.empty))).apply(i, Throne::new));
        private static final SavedDataType<Throne> TYPE = new SavedDataType<>(DarkTorchMod.id("king_of_the_wood"), () -> new Throne(Optional.empty(), Map.of(), Map.of(), Map.of()), CODEC);
        private @Nullable Reign king;
        private final Map<String, Long> rewarded;
        private final Map<String, List<String>> news;

        /** The groves whose King has been beaten, and since when there's been nobody there, or 0 while somebody still is. */
        private final Map<String, Long> empty;

        private Throne(Optional<Reign> king, Map<String, Long> rewarded, Map<String, List<String>> news, Map<String, Long> empty) {
            this.empty = new HashMap<>(empty);
            this.king = king.orElse(null);
            this.rewarded = new HashMap<>(rewarded);
            this.news = new HashMap<>(news);
        }

        static Throne of(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
        }
    }

    public static @Nullable Reign king(ServerLevel level) {
        return Throne.of(level).king;
    }

    // ---- Where ----

    /** A grove: the foot of its tree, and which way the ground lies before it. The lake is behind. */
    public record Place(Vec3 tree, Vec3 out, long key) {
        /** A spot so far in front of the tree and so far to its left. */
        public Vec3 at(double front, double left) {
            return tree.add(out.scale(front)).add(out.z * left, 0, -out.x * left);
        }

        public Vec3 spear() {
            return at(1.6, 2.6);
        }

        public Vec3 middle() {
            return at(6.5, 0);
        }

        boolean holds(Vec3 at) {
            return at.subtract(tree).horizontalDistanceSqr() < RING * RING && Math.abs(at.y - tree.y) < 24;
        }
    }

    /** Off the ground he keeps. */
    public static boolean outside(Place place, Vec3 at) {
        return at.subtract(place.tree).horizontalDistance() > RING - 3;
    }

    public static @Nullable Place at(ServerLevel level, Vec3 at, double within) {
        for (Duel d : duels(level)) if (d.place.holds(at)) return d.place;
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.TIFERET) return null;
        Vec3 v = Slabs.virtual(at);
        AbyssMap map = AbyssLight.map(level);
        if (map == null) return null;
        for (AbyssMap.Island i : map.islands(AbyssMap.TIFERET, v.x - within, v.z - within, v.x + within, v.z + within, v.y - 24, v.y + 24)) {
            if (i.kind() != AbyssMap.Kind.GROVE || Math.hypot(i.x() - v.x, i.z() - v.z) > within) continue;
            Vec3 out = switch ((int) (AbyssMap.unit(i.hash(), 61) * 4)) { case 0 -> new Vec3(0, 0, 1); case 1 -> new Vec3(-1, 0, 0); case 2 -> new Vec3(0, 0, -1); default -> new Vec3(1, 0, 0); };
            return new Place(new Vec3(Math.floor(i.x()) + 0.5 + at.x - v.x, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5 + at.z - v.z), out, i.hash());
        }
        return null;
    }

    // ---- A duel ----

    static final class Duel {
        final Place place;
        final UUID who;
        final WoodKing king;
        final Map<EquipmentSlot, ItemStack> best = new EnumMap<>(EquipmentSlot.class);
        final List<ItemStack> relics = new ArrayList<>();
        int off, age;
        boolean over;

        Duel(Place place, UUID who, WoodKing king) {
            this.place = place;
            this.who = who;
            this.king = king;
        }
    }

    private static final Map<ServerLevel, List<Duel>> DUELS = new WeakHashMap<>();

    private static List<Duel> duels(ServerLevel level) {
        return DUELS.computeIfAbsent(level, l -> new ArrayList<>());
    }

    private static @Nullable Duel duel(ServerLevel level, Entity e) {
        for (Duel d : duels(level)) if (d.who.equals(e.getUUID()) || d.king == e) return d;
        return null;
    }

    /** Whether somebody's fighting him now. */
    public static boolean challenger(Player p) {
        return p.level() instanceof ServerLevel level && duel(level, p) instanceof Duel d && !d.over;
    }

    /** How long a grove stays empty after its King is beaten, counted from when the last person has gone. */
    static final long VACANT = 10L * 60 * 1000;

    /** Whether there's nobody to come out: the last one was beaten, and the next won't be seen arriving. */
    public static boolean vacant(ServerLevel level, Place place) {
        return Throne.of(level).empty.containsKey(Long.toString(place.key()));
    }

    /** The new King comes when there has been nobody there for a while. Anybody coming back too soon puts it off. */
    static void wait(ServerLevel level, java.util.Set<Long> here, long now) {
        Throne t = Throne.of(level);
        if (t.empty.isEmpty()) return;
        boolean changed = t.empty.entrySet().removeIf(e -> e.getValue() > 0 && now - e.getValue() >= VACANT);
        for (Map.Entry<String, Long> e : t.empty.entrySet()) {
            long since = here.contains(Long.parseLong(e.getKey())) ? 0 : e.getValue() == 0 ? now : e.getValue();
            changed |= since != e.setValue(since);
        }
        if (changed) t.setDirty();
    }

    /** For the tests: time goes by at a grove, with somebody there or nobody. */
    public static void passes(ServerLevel level, Place place, boolean somebody, long now) {
        wait(level, somebody ? java.util.Set.of(place.key()) : java.util.Set.of(), now);
    }

    /** Breaks a branch, and he comes out. */
    public static boolean pluck(ServerLevel level, ServerPlayer p, Place place) {
        for (Duel d : List.copyOf(duels(level))) {
            if (d.place.key() != place.key() && !d.who.equals(p.getUUID())) continue;
            // One who has won and is on his way back to the tree turns round for the next.
            if (d.over && !d.king.settling()) {
                duels(level).remove(d);
                d.king.discard();
                continue;
            }
            if (d.over || !d.who.equals(p.getUUID())) say(p, "wait");
            return false;
        }
        if (!AbyssRules.canHurt(p) && !(p.gameMode.getGameModeForPlayer().isSurvival())) return false;
        if (vacant(level, place)) {
            say(p, "vacant");
            return false;
        }
        ItemStack branch = new ItemStack(AbyssBlocks.PLUCKED_BRANCH.get());
        if (BRANCH_IN_HAND) {
            ItemStack was = p.getOffhandItem();
            if (!was.isEmpty()) {
                ItemStack kept = was.copy();
                p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                if (!p.getInventory().add(kept)) {
                    p.setItemInHand(InteractionHand.OFF_HAND, kept);
                    say(p, "hands_full");
                    return false;
                }
            }
            p.setItemInHand(InteractionHand.OFF_HAND, branch);
        }
        level.getEntitiesOfClass(GroveSpear.class, AABB.ofSize(place.tree, 60, 30, 60)).forEach(Entity::discard);
        level.getEntitiesOfClass(WoodKing.class, AABB.ofSize(place.tree, 60, 30, 60), k -> duel(level, k) == null).forEach(Entity::discard);
        WoodKing k = TiferetMobs.WOOD_KING.get().create(level, EntitySpawnReason.TRIGGERED);
        if (k == null) return false;
        Vec3 from = place.at(-1.6, 0.6);
        k.snapTo(from.x, from.y, from.z, yaw(place.out), 0);
        k.comes(place, p, king(level));
        level.addFreshEntity(k);
        duels(level).add(new Duel(place, p.getUUID(), k));
        sound(level, place.at(0, 0).add(0, 3, 0), Voices.KING_BRANCH.get(), 1.5f, 0.9f);
        say(p, "challenge");
        return true;
    }

    /** Somebody has tried the spear. It's the branch they want. */
    public static void touched(ServerPlayer p) {
        Place place = at(p.level(), p.position(), 26);
        if (place == null) return;
        if (challenger(p)) {
            say(p, "spear_his");
            return;
        }
        if (!stir(p.level(), p, place, 30)) return;
        say(p, "spear_fast");
    }

    /** The low leaves nearest to somebody move, and shed a few. False when there are none in reach of the ground. */
    private static boolean stir(ServerLevel level, ServerPlayer p, Place place, int many) {
        BlockPos foot = BlockPos.containing(place.tree()), best = null;
        for (BlockPos q : BlockPos.betweenClosed(foot.offset(-16, 1, -16), foot.offset(16, 4, 16))) {
            BlockState s = level.getBlockState(q);
            if (!(s.getBlock() instanceof GroveLeaves) || s.getValue(GroveLeaves.BARE) || !level.getBlockState(q.below()).isAir()) continue;
            if (best == null || q.distToCenterSqr(p.position()) < best.distToCenterSqr(p.position())) best = q.immutable();
        }
        if (best == null) return false;
        Vec3 at = Vec3.atBottomCenterOf(best);
        leaves(level, at, many, 0.6);
        level.sendParticles(ParticleTypes.WAX_ON, at.x, at.y + 0.3, at.z, many / 3, 0.6, 0.4, 0.6, 0);
        sound(level, at, Voices.KING_STIRS.get(), 1.4f, 0.8f);
        return true;
    }

    public static float yaw(Vec3 way) {
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        List<Duel> all = DUELS.get(level);
        if (all != null) for (Duel d : List.copyOf(all)) if (!step(level, d)) all.remove(d);
        if (level.dimension() != Abyss.LEVEL || level.getGameTime() % 20 != 7) return;
        java.util.Set<Long> here = new java.util.HashSet<>();
        for (ServerPlayer p : level.players()) if (at(level, p.position(), 64) instanceof Place place) here.add(place.key());
        wait(level, here, System.currentTimeMillis());
        for (ServerPlayer p : level.players()) {
            Place place = at(level, p.position(), 48);
            if (place == null || vacant(level, place) || !AbyssRules.ready(level, BlockPos.containing(place.spear())) || duels(level).stream().anyMatch(d -> d.place.key() == place.key())) continue;
            // Now and then the branch nearest to them moves, though there's no wind.
            if (level.getGameTime() % 120 == 7 && place.holds(p.position()) && darktorch.abyss.mob.Blows.fair(p)) stir(level, p, place, 12);
            if (level.getEntitiesOfClass(GroveSpear.class, AABB.ofSize(place.tree, 60, 30, 60)).isEmpty()) GroveSpear.plant(level, place.spear());
        }
    }

    /** False when there's nothing left of it. */
    private static boolean step(ServerLevel level, Duel d) {
        d.age++;
        if (d.king.isRemoved()) return false;
        if (d.age % 4 == 0) shore(level, d);
        if (d.over) return true;
        ServerPlayer p = level.getPlayerByUUID(d.who) instanceof ServerPlayer s ? s : null;
        if (p == null || !p.isAlive()) {
            if (p != null || level.getServer().getPlayerList().getPlayer(d.who) != null) tell(level, level.getServer().getPlayerList().getPlayer(d.who));
            end(d);
            return true;
        }
        if (d.age % 10 == 1) record(d, p);
        d.off = p.onGround() || p.isInWater() ? 0 : d.off + 1;
        boolean kept = !BRANCH_IN_HAND || p.getOffhandItem().is(AbyssBlocks.PLUCKED_BRANCH.get());
        if (!kept || d.off > NOT_STANDING || p.position().subtract(d.place.tree).horizontalDistance() > STRAY || Math.abs(p.getY() - d.place.tree.y) > 40) {
            say(p, "gave_up");
            withers(level, p);
            end(d);
        }
        return true;
    }

    /** Whatever has wandered in is walked back to the shore, and looks at neither of them. */
    private static void shore(ServerLevel level, Duel d) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, AABB.ofSize(d.place.tree, 52, 30, 52), m -> !(m instanceof WoodKing) && m.isAlive())) {
            if (m.getTarget() != null && (m.getTarget() == d.king || m.getTarget().getUUID().equals(d.who))) m.setTarget(null);
            Vec3 out = m.position().subtract(d.place.tree).multiply(1, 0, 1);
            if (out.length() > 17) continue;
            m.getNavigation().stop();
            Vec3 way = out.lengthSqr() < 0.01 ? d.place.out : out.normalize();
            m.setDeltaMovement(way.x * 0.35, m.getDeltaMovement().y, way.z * 0.35);
            m.needsSync = true;
        }
    }

    static void spawns(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) {
        if (event.getSpawnType() == EntitySpawnReason.NATURAL && closed(event.getLevel(), new Vec3(event.getX(), event.getY(), event.getZ()))) event.setSpawnCancelled(true);
    }

    private static void end(Duel d) {
        d.over = true;
        d.king.goes();
    }

    /** The best of what they've had on at any time since they broke the branch, so that nobody leaves a weak King behind on purpose. */
    private static void record(Duel d, ServerPlayer p) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack s = p.getItemBySlot(slot);
            if (s.isEmpty() || slot == EquipmentSlot.OFFHAND || slot != EquipmentSlot.MAINHAND && !slot.isArmor()) continue;
            if (RisenPlayer.worth(slot, s) > RisenPlayer.worth(slot, d.best.getOrDefault(slot, ItemStack.EMPTY)) || !d.best.containsKey(slot) && slot != EquipmentSlot.MAINHAND) d.best.put(slot, picture(s));
        }
        for (ItemStack s : darktorch.relic.Relics.worn(p)) if (!s.isEmpty() && d.relics.size() < 14 && d.relics.stream().noneMatch(r -> r.is(s.getItem()))) d.relics.add(picture(s));
    }

    /** Enough of an item to look and fight right. */
    private static ItemStack picture(ItemStack s) {
        ItemStack out = s.copyWithCount(1);
        out.remove(DataComponents.CONTAINER);
        out.remove(DataComponents.BUNDLE_CONTENTS);
        return out;
    }

    /** The branch turns to gold leaves. */
    private static void withers(ServerLevel level, Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(AbyssBlocks.PLUCKED_BRANCH.get())) {
            p.getInventory().setItem(i, ItemStack.EMPTY);
            leaves(level, p.position().add(0, 1, 0), 14, 0.4);
        }
    }

    public static void leaves(ServerLevel level, Vec3 at, int many, double spread) {
        level.sendParticles(LEAF, at.x, at.y, at.z, many, spread, spread * 0.6, spread, 0.02);
    }

    // ---- How it ends ----

    /** He has been beaten: it's theirs from now. */
    public static void won(ServerLevel level, WoodKing k) {
        Duel d = duel(level, k);
        if (d == null) return;
        d.over = true;
        if (!(level.getPlayerByUUID(d.who) instanceof ServerPlayer p)) return;
        record(d, p);
        Throne t = Throne.of(level);
        t.empty.put(Long.toString(d.place.key()), 0L);
        t.king = new Reign(ResolvableProfile.createResolved(p.getGameProfile()), p.getUUID(), p.getGameProfile().name(), Map.copyOf(d.best), List.copyOf(d.relics));
        t.setDirty();
        ItemStack held = p.getOffhandItem();
        if (held.is(AbyssBlocks.PLUCKED_BRANCH.get())) held.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(true), List.of(), List.of()));
    }

    /** The end of the old one. The new one's reward lies where he knelt, if they haven't had it lately. */
    public static void crowned(ServerLevel level, WoodKing old) {
        Duel d = duel(level, old);
        if (d == null) return;
        if (!(level.getPlayerByUUID(d.who) instanceof ServerPlayer p)) return;
        withers(level, p);
        // The kingship itself: it leaves whoever had it.
        darktorch.relic.CrownOfTheWood.won(level, p);
        Throne t = Throne.of(level);
        String key = p.getStringUUID() + " " + d.place.key();
        long now = System.currentTimeMillis();
        if (now - t.rewarded.getOrDefault(key, 0L) >= AGAIN) {
            t.rewarded.put(key, now);
            t.setDirty();
            for (ItemStack s : Netzach.roll(level, "tiferet_king", old.position())) old.spawnAtLocation(level, s);
        }
        level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("message.darktorch.tiferet.king", p.getDisplayName()).withStyle(net.minecraft.ChatFormatting.GOLD), false);
    }

    /** Whoever's face he wears hears what it did. */
    private static void tell(ServerLevel level, @Nullable ServerPlayer dead) {
        Reign r = king(level);
        if (r == null || dead == null || r.id.equals(dead.getUUID())) return;
        String name = dead.getGameProfile().name();
        ServerPlayer k = level.getServer().getPlayerList().getPlayer(r.id);
        if (k != null) k.sendSystemMessage(news(name));
        else {
            Throne t = Throne.of(level);
            List<String> all = new ArrayList<>(t.news.getOrDefault(r.id.toString(), List.of()));
            if (all.size() < 5) all.add(name);
            t.news.put(r.id.toString(), all);
            t.setDirty();
        }
    }

    private static Component news(String of) {
        return Component.translatable("message.darktorch.tiferet.likeness", of).withStyle(net.minecraft.ChatFormatting.GOLD);
    }

    static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Throne t = Throne.of(p.level());
        List<String> all = t.news.remove(p.getStringUUID());
        if (all == null) return;
        t.setDirty();
        for (String name : all) p.sendSystemMessage(news(name));
    }

    /** At half his health every leaf comes down. */
    public static void falls(ServerLevel level, Place place) {
        sound(level, place.middle().add(0, 4, 0), Voices.KING_LEAVES.get(), 4, 1);
        net.minecraft.util.RandomSource r = level.getRandom();
        BlockPos tree = BlockPos.containing(place.tree);
        for (BlockPos p : BlockPos.betweenClosed(tree.offset(-9, 1, -9), tree.offset(9, 16, 9))) {
            BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof GroveLeaves) || s.getValue(GroveLeaves.BARE)) continue;
            GroveLeaves.strip(level, p.immutable(), s);
            if (r.nextDouble() < 0.3) level.sendParticles(LEAF, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 2, 0.5, 0.3, 0.5, 0.02);
        }
        for (BlockPos p : BlockPos.betweenClosed(tree.offset(-15, -1, -15), tree.offset(15, 2, 15))) {
            double d = Vec3.atBottomCenterOf(p).subtract(place.middle()).horizontalDistance();
            if (d > 13 || r.nextDouble() < 0.12 + d * 0.045) continue;
            BlockState under = level.getBlockState(p.below());
            if (level.getBlockState(p).isAir() && under.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) && !(under.getBlock() instanceof GroveLeaves)) FallenLeaves.lay(level, p.immutable(), r.nextDouble());
        }
    }

    // ---- The ring is closed ----

    static void register(IEventBus bus) {
        bus.addListener(Grove::tick);
        bus.addListener(Grove::login);
        bus.addListener(Grove::breaks);
        bus.addListener(Grove::places);
        bus.addListener(Grove::explodes);
        bus.addListener(Grove::hits);
        bus.addListener(Grove::lands);
        bus.addListener(Grove::swings);
        bus.addListener(Grove::pours);
        bus.addListener(Grove::touches);
        bus.addListener(Grove::spawns);
    }

    private static boolean closed(net.minecraft.world.level.LevelAccessor in, Vec3 at) {
        if (!(in instanceof ServerLevel level)) return false;
        for (Duel d : duels(level)) if (!d.over && d.place.holds(at)) return true;
        return false;
    }

    static void breaks(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer p)) return;
        Vec3 at = Vec3.atCenterOf(event.getPos());
        if (closed(level, at)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getState().getBlock() instanceof GroveLeaves) || !p.gameMode.getGameModeForPlayer().isSurvival()) return;
        Place place = at(level, at, 26);
        if (place == null) return;
        event.setCanceled(true);
        pluck(level, p, place);
    }

    /** A hand on the leaves is enough. */
    static void touches(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer p) || !(level.getBlockState(event.getPos()).getBlock() instanceof GroveLeaves)) return;
        Place place = event.getHand() == InteractionHand.MAIN_HAND ? at(level, Vec3.atCenterOf(event.getPos()), 26) : null;
        if (place == null || !p.gameMode.getGameModeForPlayer().isSurvival() || !pluck(level, p, place)) return;
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS_SERVER);
        event.setCanceled(true);
    }

    static void places(BlockEvent.EntityPlaceEvent event) {
        if (closed(event.getLevel(), Vec3.atCenterOf(event.getPos()))) event.setCanceled(true);
    }

    static void pours(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() instanceof BucketItem && closed(event.getLevel(), event.getEntity().position())) event.setCanceled(true);
    }

    static void explodes(ExplosionEvent.Detonate event) {
        if (closed(event.getLevel(), event.getExplosion().center())) event.getAffectedBlocks().clear();
    }

    /** Nothing an outsider sends in gets to either of them. */
    static void lands(ProjectileImpactEvent event) {
        Projectile shot = event.getProjectile();
        if (!(shot.level() instanceof ServerLevel level) || !closed(level, shot.position())) return;
        Entity by = shot.getOwner();
        if (by != null && duel(level, by) != null) return;
        event.setCanceled(true);
        dull(level, shot.position());
        shot.discard();
    }

    static void hits(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level) || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Duel d = duel(level, p);
        Entity by = event.getSource().getEntity();
        if (d == null || by == null || by == p || by == d.king) return;
        event.setCanceled(true);
        dull(level, p.position());
    }

    public static void dull(ServerLevel level, Vec3 at) {
        sound(level, at, Voices.KING_KNOCK.get(), 0.8f, 0.7f);
    }

    /** How ready their arm was, which he'll want to know. */
    static void swings(AttackEntityEvent event) {
        if (event.getTarget() instanceof WoodKing k && event.getEntity() instanceof ServerPlayer p) k.swung(p, p.getAttackStrengthScale(0.5f));
    }

    static void sound(ServerLevel level, Vec3 at, SoundEvent what, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, what, SoundSource.HOSTILE, volume, pitch);
    }

    private static void say(Player p, String what) {
        p.sendOverlayMessage(Component.translatable("message.darktorch.tiferet." + what));
    }
}
