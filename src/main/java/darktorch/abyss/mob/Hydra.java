package darktorch.abyss.mob;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Bodies;
import darktorch.abyss.Mire;
import darktorch.abyss.Netzach;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * What the Queen could never burn. It's rooted in a {@link Mire} and it can't see; it goes by movement, and by fire. This is
 * the trunk of it, which can't be hurt: it keeps count of the {@link HydraHead heads}, tells them when to strike, and
 * sends the {@link SeveredHead cut ones} home. It's over when every stump is burned black and the copper head, which won't
 * burn, is under a block.
 */
public class Hydra extends Entity {
    /** How near somebody has to be for it to be open. */
    private static final double NEAR = 16;
    /** Between one drawing back and the next, between one glob and the next, and how long somebody who's just been bitten is left alone. */
    private static final int APART = 18, GLOBS = 80, LETS_BE = 34;
    /** How long the heads that can't reach anybody go between one glob and the next, with four of them. More heads, less time. */
    private static final int FAR_GLOBS = 90;
    /** Between one sweep and the next, how far behind the first of two the second one bites, and how often something thrown will do. */
    private static final int SWEEPS = 120, BEAT = 11, FOOLED = 100;
    private static final int BEGINS = 4, SPLITS = 110;

    private enum Mood { ASLEEP, AWAKE, DYING, DEAD }

    private Vec3 way = new Vec3(1, 0, 0);
    private long island;
    private Mood mood = Mood.ASLEEP;
    private int since, wound = -100, spat = -100, swept = -100, fooled = -100, lonely;
    /** The second of two, and who it's for, and when. */
    private @Nullable HydraHead second;
    private @Nullable ServerPlayer whom;
    private int due;
    private boolean bitten;
    /** Bites in a row that they've stepped out of. */
    int dodged;
    /** Where something has just been lit, and until when they look at it. */
    private @Nullable Vec3 lit;
    private int litFor, shrunk = -100;
    private final Set<UUID> thrown = new HashSet<>();
    private boolean attended, hinted;
    private final HydraHead[] heads = new HydraHead[Mire.SOCKETS];
    private final List<SeveredHead> cut = new ArrayList<>();
    private final Set<BlockPos> placed = new HashSet<>();
    private final Map<BlockPos, Integer> wet = new HashMap<>();
    private @Nullable BlockPos fire, stone;
    private int stoneFor, most;
    private final net.minecraft.server.level.ServerBossEvent bar = new net.minecraft.server.level.ServerBossEvent(java.util.UUID.randomUUID(), net.minecraft.network.chat.Component.translatable("entity.darktorch.hydra"), net.minecraft.world.BossEvent.BossBarColor.GREEN, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);

    public Hydra(EntityType<? extends Hydra> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Which island it's in, and which way the way in is. */
    public void planted(long island, Vec3 way) {
        this.island = island;
        this.way = way;
        setYRot((float) Math.toDegrees(Math.atan2(way.z, way.x)));
    }

    // ---- What the others ask ----

    public boolean awake() {
        return mood == Mood.AWAKE || mood == Mood.DYING;
    }

    boolean attended() {
        return attended;
    }

    public Vec3 socket(int k) {
        return Mire.socket(way, k);
    }

    public List<HydraHead> heads() {
        List<HydraHead> out = new ArrayList<>();
        for (HydraHead h : heads) if (h != null && !h.isRemoved()) out.add(h);
        return out;
    }

    public List<SeveredHead> cut() {
        cut.removeIf(Entity::isRemoved);
        return cut;
    }

    List<ServerPlayer> players() {
        return level() instanceof ServerLevel level ? level.players().stream().filter(p -> Blows.fair(p) && p.position().subtract(position()).horizontalDistance() < NEAR && Math.abs(p.getY() - getY()) < 9).toList() : List.of();
    }

    @Nullable ServerPlayer nearest(Vec3 to) {
        return players().stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(to))).orElse(null);
    }

    boolean winding(HydraHead but) {
        for (HydraHead h : heads()) if (h != but && h.winding()) return true;
        return false;
    }

    @Nullable Vec3 startled() {
        return since < litFor ? lit : null;
    }

    /** Whether it's down to its last two. */
    boolean few() {
        return heads().stream().filter(x -> x.act().headed()).count() < 3;
    }

    /** Whether it's the only one there is. */
    boolean last(HydraHead h) {
        return heads().stream().noneMatch(x -> x != h && x.act().headed());
    }

    public boolean placed(BlockPos pos) {
        return placed.contains(pos);
    }

    public void place(BlockPos pos) {
        placed.add(pos.immutable());
    }

    /** The nearest socket with nothing in it that nobody else is on their way to, or -1. */
    int empty(Vec3 to) {
        int best = -1;
        for (int k = 0; k < heads.length; k++) if (isEmpty(k, null) && (best < 0 || position().add(socket(k)).distanceToSqr(to) < position().add(socket(best)).distanceToSqr(to))) best = k;
        return best;
    }

    boolean isEmpty(int k, @Nullable SeveredHead but) {
        return (heads[k] == null || heads[k].isRemoved()) && cut().stream().noneMatch(c -> c != but && c.socket == k);
    }

    // ---- Every tick ----

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level) step(level);
        else looks();
    }

    private void step(ServerLevel level) {
        since++;
        if (heads().isEmpty() && mood != Mood.DEAD) plant(level);
        List<ServerPlayer> in = players();
        if (since % 100 == 0) {
            lonely = level.players().stream().anyMatch(p -> p.distanceToSqr(this) < 64 * 64) ? 0 : lonely + 1;
            if (lonely > 1) {
                discard();
                return;
            }
        }
        switch (mood) {
            case ASLEEP -> {
                if (since % 90 == 30) level.playSound(null, blockPosition(), Voices.HYDRA_SLEEPS.get(), SoundSource.HOSTILE, 0.8f, 0.6f + random.nextFloat() * 0.2f);
                if (in.stream().anyMatch(p -> p.position().subtract(position()).horizontalDistance() < Mire.WIDE - 0.4 && p.getY() < getY() + 0.6)) wakes(level);
            }
            case AWAKE -> fights(level, in);
            case DYING -> dies(level);
            case DEAD -> {}
        }
        if (since % 5 == 0) bar(level);
    }

    private HydraHead head(ServerLevel level, int socket, boolean green, HydraHead.Act as) {
        HydraHead h = new HydraHead(NetzachMobs.HYDRA_HEAD.get(), level);
        h.roots(this, socket, green, as);
        level.addFreshEntity(h);
        return heads[socket] = h;
    }

    /** Four to begin with. One of them has been here longer than the rest. */
    private void plant(ServerLevel level) {
        int old = (int) Math.floorMod(island >> 7, (long) BEGINS);
        int[] at = {0, 2, 5, 7};
        for (int k = 0; k < BEGINS; k++) head(level, at[k], k == old, HydraHead.Act.SHUT);
    }

    private void wakes(ServerLevel level) {
        mood(Mood.AWAKE);
        since = 0;
        attended = true;
        for (HydraHead h : heads()) {
            h.act(HydraHead.Act.IDLE);
            h.cooldown = 40 + random.nextInt(50);
        }
    }

    private void fights(ServerLevel level, List<ServerPlayer> in) {
        boolean was = attended;
        attended = !in.isEmpty();
        // With nobody there every pod shuts, and nothing grows.
        if (attended != was) for (HydraHead h : heads()) {
            if (!attended && h.act().headed()) h.act(HydraHead.Act.SHUT);
            else if (attended && h.act() == HydraHead.Act.SHUT) h.act(HydraHead.Act.IDLE);
        }
        // One wet breath each, at its own pitch. You can hear how many are left.
        int n = 0;
        for (HydraHead h : heads()) if (h.act().headed() && h.act() != HydraHead.Act.SHUT && (since + n++ * 13) % 74 == 6) h.sound(darktorch.abyss.AbyssSounds.BOSS_HYDRA_BREATH.get(Math.floorMod(heads().indexOf(h), 9)).get(), 1.1f, 1);
        placed.removeIf(p -> since % 40 == 0 && level.getBlockState(p).isAir());
        stone(level);
        if (since % 20 == 1) {
            BlockPos before = fire;
            fire = fire(level);
            if (fire != null && before == null && attended) {
                lit = Vec3.atBottomCenterOf(fire);
                litFor = since + 24;
                level.playSound(null, blockPosition(), Voices.HYDRA_RATTLE.get(), SoundSource.HOSTILE, 2, 1);
            }
        }
        if (attended) {
            eat(level);
            orders(level, in);
        }
        if (won()) {
            mood(Mood.DYING);
            since = 0;
        }
    }

    private void orders(ServerLevel level, List<ServerPlayer> in) {
        for (SeveredHead c : cut()) if (c.act() == SeveredHead.Act.PINNED && placed(c.blockPosition()) && heads().stream().noneMatch(h -> h.act() == HydraHead.Act.GNAW)) {
            HydraHead h = reach(c.position(), HydraHead.REACH + 0.6, true);
            if (h != null) h.gnaws(c.blockPosition());
        }
        long up = heads().stream().filter(h -> h.act().headed()).count();
        // A beat behind the first, from the other side.
        if (second != null && since >= due) {
            if (whom != null && whom.isAlive() && second.free() && second.reaches(whom.position())) second.bites(whom, 0.6);
            second = null;
        }
        if (startled() != null || since - shrunk < HydraHead.SHRINKS || fooled(level)) return;
        // The more of them there are, the less time there is between them.
        if (since - wound < Math.max(9, APART - Math.max(0, up - BEGINS) * 2) || since < 30) return;
        if (since - spat >= GLOBS) {
            Vec3 at = null;
            ServerPlayer who = null;
            for (ServerPlayer p : in) if (burning(p)) who = p;
            if (who == null) for (ServerPlayer p : in) if (carries(p)) who = p;
            // Somebody holding still to burn something gets a neck across the shins as often as a glob.
            if (who != null && burning(who) && random.nextBoolean() && sweep(who)) return;
            if (who != null) at = who.position();
            else if (fire != null) at = Vec3.atBottomCenterOf(fire);
            if (at != null) {
                Vec3 to = at;
                HydraHead h = heads().stream().filter(x -> x.free() && !x.green()).max(Comparator.comparingDouble(x -> Math.min(x.position().distanceTo(to), 9) + random.nextDouble() * 2)).orElse(null);
                if (h != null) {
                    h.spits(who, at);
                    wound = spat = since;
                    return;
                }
            }
        }
        List<HydraHead> free = new ArrayList<>(heads().stream().filter(HydraHead::free).toList());
        List<ServerPlayer> order = new ArrayList<>(in);
        java.util.Collections.shuffle(order, new java.util.Random(random.nextLong()));
        order.sort(Comparator.comparing(p -> !burning(p)));
        for (ServerPlayer p : order) if (level.getGameTime() - HURT.getOrDefault(p.getUUID(), -1000L) > LETS_BE) {
            // Whichever is most behind them, as a rule. For somebody burning a stump, whichever is nearest to that.
            boolean burns = burning(p);
            HydraHead h = free.stream().filter(x -> x.reaches(p.position())).min(Comparator.comparingDouble(x -> burns ? x.distanceToSqr(p) : seen(p, x) + random.nextDouble() * 0.9)).orElse(null);
            if (h == null) continue;
            if (bitten && random.nextInt(up < BEGINS ? 3 : 5) == 0 && sweep(p)) return;
            // The ones on the far side don't wait their turn. They spit over the rest.
            if (since - spat < FAR_GLOBS * BEGINS / Math.max(BEGINS, up) || random.nextBoolean() || !far(free, p)) {
                h.bites(p);
                // With five or more, another comes in from the other side.
                if (bitten && up > BEGINS && random.nextInt(5) < 2) {
                    second = free.stream().filter(x -> x != h && x.reaches(p.position())).max(Comparator.comparingDouble(x -> x.distanceToSqr(h))).orElse(null);
                    whom = p;
                    due = since + BEAT;
                }
                bitten = true;
            }
            // The old one's slow about it, and the rest don't wait for it.
            wound = h.green() ? since - APART / 2 : since;
            return;
        }
        if (since - spat >= FAR_GLOBS * BEGINS / Math.max(BEGINS, up) && !in.isEmpty()) far(free, in.get(random.nextInt(in.size())));
    }

    private static double seen(ServerPlayer p, HydraHead h) {
        return h.position().subtract(p.position()).multiply(1, 0, 1).normalize().dot(Vec3.directionFromRotation(0, p.getYRot()));
    }

    /** The nearest that's free lays its neck down and takes it round. */
    private boolean sweep(ServerPlayer p) {
        if (since - swept < SWEEPS) return false;
        HydraHead h = heads().stream().filter(x -> x.free() && x.reaches(p.position())).min(Comparator.comparingDouble(x -> x.distanceToSqr(p))).orElse(null);
        if (h == null) return false;
        h.sweeps(p);
        wound = swept = since;
        return true;
    }

    /** It goes by movement. Something thrown down near it is as good as somebody. */
    private boolean fooled(ServerLevel level) {
        if (since % 2 != 0) return false;
        if (since % 200 == 0) thrown.clear();
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(11, 4, 11), e -> e.tickCount < 30 && e.onGround() && e.getOwner() instanceof Player)) {
            if (!thrown.add(e.getUUID()) || since - fooled < FOOLED) continue;
            HydraHead h = heads().stream().filter(x -> x.free() && x.reaches(e.position())).min(Comparator.comparingDouble(x -> x.distanceToSqr(e))).orElse(null);
            if (h == null) continue;
            h.bites(e.position());
            wound = fooled = since;
            return true;
        }
        return false;
    }

    /** One that can't get its jaws to somebody spits at them. False when they all can. */
    private boolean far(List<HydraHead> free, ServerPlayer p) {
        HydraHead h = free.stream().filter(x -> !x.green() && !x.reaches(p.position())).findFirst().orElse(null);
        if (h == null) return false;
        h.spits(p, p.position());
        wound = spat = since;
        return true;
    }

    private @Nullable HydraHead reach(Vec3 at, double far, boolean gnaw) {
        return heads().stream().filter(h -> h.act() == HydraHead.Act.IDLE && (!gnaw || h.gnaws()) && h.position().subtract(at).horizontalDistance() < far).min(Comparator.comparingDouble(h -> h.distanceToSqr(at))).orElse(null);
    }

    /** The dead that somebody brought in with them. Not what's left of a player. */
    private void eat(ServerLevel level) {
        if (since % 5 != 0) return;
        for (Mob m : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(11, 4, 11), Bodies::fair)) {
            HydraHead h = reach(m.position(), HydraHead.REACH, false);
            if (h == null) continue;
            h.eats(level, m);
            heads().forEach(x -> x.mended(level));
            return;
        }
    }

    // ---- Flame ----

    private static boolean carries(Player p) {
        return p.getMainHandItem().is(TORCHES) || p.getOffhandItem().is(TORCHES);
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> TORCHES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, darktorch.DarkTorchMod.id("lit_torches"));

    private @Nullable BlockPos fire(ServerLevel level) {
        BlockPos best = null, o = blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-16, -1, -16), o.offset(16, 6, 16))) {
            BlockState s = level.getBlockState(p);
            if ((s.getBlock() instanceof BaseFireBlock || CampfireBlock.isLitCampfire(s)) && (best == null || p.distSqr(o) < best.distSqr(o))) best = p.immutable();
        }
        return best;
    }

    /** A block that's been hit by it twice comes apart. */
    void spatOn(ServerLevel level, BlockPos pos) {
        if (!placed(pos) || wet.merge(pos.immutable(), 1, Integer::sum) < 2) return;
        wet.remove(pos);
        level.destroyBlock(pos, false, this);
    }

    // ---- Cut, and planted again ----

    void cut(ServerLevel level, HydraHead h, Vec3 from, Vec3 out) {
        SeveredHead c = new SeveredHead(NetzachMobs.SEVERED_HEAD.get(), level);
        c.falls(this, h, from, out);
        level.addFreshEntity(c);
        cut.add(c);
        // It's one animal, and all of it felt that.
        shrunk = since;
        for (HydraHead x : heads()) if (x != h && x.act() == HydraHead.Act.IDLE) x.act(HydraHead.Act.RECOILS);
    }

    /** The first time the copper one comes off, something in the trunk works loose and shows what a stone will do to it. Once. */
    void landed(ServerLevel level, SeveredHead c) {
        if (!c.green() || hinted) return;
        hinted = true;
        BlockPos at = c.blockPosition();
        if (!level.getBlockState(at).canBeReplaced()) return;
        c.setPos(at.getX() + 0.5, c.getY(), at.getZ() + 0.5);
        drop(level, Vec3.atBottomCenterOf(at.above(5)), Vec3.ZERO);
        level.playSound(null, at, Voices.HYDRA_STONE.get(), SoundSource.HOSTILE, 1.6f, 0.7f);
        stone = at;
        stoneFor = 0;
    }

    private static FallingBlockEntity drop(ServerLevel level, Vec3 from, Vec3 by) {
        FallingBlockEntity f = FallingBlockEntity.fall(level, BlockPos.containing(from), AbyssBlocks.TRAVERTINE.get().defaultBlockState());
        f.setPos(from);
        f.disableDrop();
        f.setDeltaMovement(by);
        return f;
    }

    private void stone(ServerLevel level) {
        if (stone == null) return;
        if (!level.getBlockState(stone).is(AbyssBlocks.TRAVERTINE.get())) {
            if (++stoneFor > 60) stone = null;
            return;
        }
        if (++stoneFor < 52) return;
        // And rolls off.
        level.removeBlock(stone, false);
        level.sendParticles(HydraHead.mud(), stone.getX() + 0.5, stone.getY() + 0.4, stone.getZ() + 0.5, 40, 0.5, 0.3, 0.5, 0.1);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.TRAVERTINE.get().defaultBlockState()), stone.getX() + 0.5, stone.getY() + 0.5, stone.getZ() + 0.5, 60, 0.4, 0.4, 0.4, 0.1);
        level.playSound(null, stone, Voices.HYDRA_STONE.get(), SoundSource.HOSTILE, 1.6f, 1.1f);
        stone = null;
    }

    /** One of them has got home. */
    void planted(ServerLevel level, SeveredHead c) {
        cut.remove(c);
        level.sendParticles(HydraHead.mud(), c.getX(), c.getY() + 0.2, c.getZ(), 40, 0.5, 0.2, 0.5, 0.1);
        HydraHead h = heads[c.socket];
        if (h == null || h.isRemoved()) h = head(level, c.socket, c.green(), HydraHead.Act.IDLE);
        h.grows();
    }

    private boolean won() {
        for (HydraHead h : heads()) if (h.green() ? h.act() != HydraHead.Act.STUMP : h.act() != HydraHead.Act.BURNED) return false;
        return cut().stream().allMatch(SeveredHead::finished) && cut().stream().anyMatch(SeveredHead::green);
    }

    // ---- The end of it ----

    private void dies(ServerLevel level) {
        if (since == 1) {
            // Every note it had, at once.
            for (HydraHead h : heads()) level.playSound(null, h.blockPosition(), Voices.HYDRA_BREATHES.get(), SoundSource.HOSTILE, 1.8f, h.pitch());
            level.playSound(null, blockPosition(), Voices.HYDRA_DIES.get(), SoundSource.HOSTILE, 2.5f, 0.6f);
            heads().forEach(h -> h.act(h.act() == HydraHead.Act.STUMP ? HydraHead.Act.BURNED : h.act()));
        }
        // It comes apart from the top.
        if (since > 24 && since % 10 == 0) {
            if (since % 30 == 0) Mire.gone(level, position(), 3 - since / 30);
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, AbyssBlocks.HYDRA_FLESH.get().defaultBlockState()), getX(), getY() + 2 - since * 0.015, getZ(), 40, 1.8, 0.4, 1.8, 0.08);
            level.playSound(null, blockPosition(), Voices.HYDRA_SPLITS.get(), SoundSource.HOSTILE, 2, 0.6f + since * 0.003f);
        }
        if (since < SPLITS) return;
        Mire.gone(level, position(), 0);
        Vec3 mouth = position().add(way.scale(1.6)).add(0, 1, 0);
        for (ItemStack s : Netzach.roll(level, "netzach_hydra", mouth)) {
            ItemEntity e = new ItemEntity(level, mouth.x, mouth.y, mouth.z, s, way.x * 0.12 + (random.nextDouble() - 0.5) * 0.08, 0.2, way.z * 0.12 + (random.nextDouble() - 0.5) * 0.08);
            level.addFreshEntity(e);
        }
        net.minecraft.world.entity.ExperienceOrb.award(level, mouth, 200);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mouth.x, mouth.y, mouth.z, 40, 0.8, 1, 0.8, 0);
        // What they buried is still alive down there, for whoever digs it up.
        for (SeveredHead c : cut()) {
            if (c.green()) level.setBlock(c.blockPosition().below(), AbyssBlocks.HYDRAS_HEAD.get().defaultBlockState(), Block.UPDATE_ALL);
            c.discard();
        }
        if (island != 0) Mire.beaten(level, island);
        mood = Mood.DEAD;
        discard();
    }

    /** How many of its places aren't burned shut yet, out of the most there have been. */
    private void bar(ServerLevel level) {
        bar.setVisible(mood == Mood.AWAKE && attended);
        int left = (int) heads().stream().filter(h -> h.act() != HydraHead.Act.BURNED).count();
        most = Math.max(most, left);
        bar.setProgress(most == 0 ? 1 : left / (float) most);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 40 * 40) bar.addPlayer(p);
        else bar.removePlayer(p);
        // Its music (darktorch.music) grows and shrinks with its living heads: 1-2, 3-4, 5-6, 7 or more.
        if (since % 10 == 0 && mood == Mood.AWAKE && attended) {
            int up = (int) heads().stream().filter(h -> h.act().headed()).count();
            // No song until the first head is cut (boss-music-steps.md, the panel's pick), and held while one grows back.
            if (heads().stream().anyMatch(h -> !h.act().headed())) firstCut = true;
            boolean growing = heads().stream().anyMatch(h -> h.act() == HydraHead.Act.STUMP || h.act() == HydraHead.Act.GROW);
            String song = firstCut ? "hydra" : darktorch.music.MusicNet.QUIET;
            int step = growing ? darktorch.music.MusicDirector.HOLD : musicStep(up);
            for (ServerPlayer p : bar.getPlayers()) if (p.isAlive()) darktorch.music.MusicNet.fight(p, song, getId(), true, step);
        }
    }

    /** Whether a head has been cut yet this fight, which starts its music. */
    private boolean firstCut;

    /** The song's step for this many living heads. */
    public static int musicStep(int heads) {
        return Math.clamp((heads + 1) / 2, 1, 4);
    }

    /** Whoever goes out of sight of it stops seeing its bar, even if they went somewhere so far off that nothing here runs any more. */
    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        if (!level().isClientSide()) {
            heads().forEach(Entity::discard);
            cut().forEach(Entity::discard);
            if (stone != null && level().getBlockState(stone).is(AbyssBlocks.TRAVERTINE.get())) level().removeBlock(stone, false);
        }
        super.remove(reason);
    }

    // ---- Holding a flame to something ----

    /** How long it takes, how long it keeps what it's had, and how long somebody who's been hurt has to wait. */
    public static final int BURNS = 60, KEEPS = 40;
    private static final int SHAKEN = 12;
    private static final Map<UUID, Long> HOLDING = new HashMap<>(), HURT = new HashMap<>();

    /** How far something has been burned. */
    static final class Burn {
        private int had;
        private long last = -1000;

        void held(long now) {
            last = now;
        }

        boolean lit(ServerLevel level) {
            return level.getGameTime() - last <= 5;
        }

        /** Whether it's being burned now. */
        boolean tick(ServerLevel level) {
            if (lit(level)) {
                had++;
                return true;
            }
            if (level.getGameTime() - last > KEEPS && had > 0) had = Math.max(0, had - 2);
            return false;
        }

        float done() {
            return Math.min(1, had / (float) BURNS);
        }

        boolean over() {
            return had >= BURNS;
        }

        void clear() {
            had = 0;
            last = -1000;
        }
    }

    private static boolean burning(Player p) {
        return p.level().getGameTime() - HOLDING.getOrDefault(p.getUUID(), -1000L) <= 6;
    }

    public static void register(IEventBus bus) {
        bus.addListener(Hydra::used);
        bus.addListener(Hydra::usedBlock);
        bus.addListener(Hydra::usedItem);
        bus.addListener(Hydra::sore);
        bus.addListener(Hydra::spawns);
        // Game times from one world mean nothing in the next one opened.
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            HOLDING.clear();
            HURT.clear();
        });
    }

    /** The game asks again every four ticks for as long as use is held. */
    private static void used(PlayerInteractEvent.EntityInteract event) {
        Entity e = event.getTarget() instanceof HydraPod pod && pod.head() != null ? pod.head() : event.getTarget();
        ItemStack with = event.getItemStack();
        boolean flame = with.is(Bodies.FLAMES);
        Hydra of = e instanceof HydraHead h ? h.of : e instanceof SeveredHead c ? c.of : null;
        if (!(e instanceof HydraHead) && !(e instanceof SeveredHead)) return;
        boolean stump = e instanceof HydraHead h && h.act() == HydraHead.Act.STUMP, fallen = e instanceof SeveredHead c && c.act() != SeveredHead.Act.ASH;
        if (flame && (stump || fallen)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getLevel() instanceof ServerLevel level && of != null) flame(level, event.getEntity(), e, with, event);
            return;
        }
        if (fallen && with.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().isCollisionShapeFullBlock(event.getLevel(), e.blockPosition())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getLevel() instanceof ServerLevel level && of != null && level.getBlockState(e.blockPosition()).canBeReplaced()) {
                BlockPos at = e.blockPosition();
                BlockState s = item.getBlock().defaultBlockState();
                level.setBlock(at, s, Block.UPDATE_ALL);
                of.place(at);
                level.playSound(null, at, s.getSoundType(level, at, event.getEntity()).getPlaceSound(), SoundSource.BLOCKS, 1, 0.8f);
                if (!event.getEntity().hasInfiniteMaterials()) with.shrink(1);
            }
        }
    }

    private static void flame(ServerLevel level, Player p, Entity e, ItemStack with, PlayerInteractEvent.EntityInteract event) {
        long now = level.getGameTime();
        HOLDING.put(p.getUUID(), now);
        Vec3 at = e.position().add(0, e instanceof HydraHead ? 1.1 : 0.4, 0);
        boolean green = e instanceof HydraHead h ? h.green() : ((SeveredHead) e).green();
        if (green) {
            // It won't take. The flame chokes, and goes the colour of old copper.
            level.sendParticles(ParticleTypes.COPPER_FIRE_FLAME, at.x, at.y, at.z, 4, 0.2, 0.2, 0.2, 0.01);
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 0.2, at.z, 5, 0.2, 0.2, 0.2, 0.01);
            if (now % 16 < 4) level.playSound(null, e.blockPosition(), Voices.HYDRA_GUTTERS.get(), SoundSource.PLAYERS, 1.1f, 0.7f);
            if (e instanceof SeveredHead) p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.netzach.hydra_copper"));
            return;
        }
        if (now - HURT.getOrDefault(p.getUUID(), -1000L) < SHAKEN || p.hasEffect(Netzach.SAPPED)) {
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 4, 0.15, 0.15, 0.15, 0.01);
            if (now % 16 < 4) level.playSound(null, e.blockPosition(), Voices.HYDRA_SHAKEN.get(), SoundSource.PLAYERS, 1.1f, 0.9f);
            return;
        }
        Burn burn = e instanceof HydraHead h ? h.burn : ((SeveredHead) e).burn;
        burn.held(now);
        double done = burn.done();
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.5 - done * 0.8, at.z, 3 + (int) (done * 8), 0.3, 0.1, 0.3, 0.01);
        level.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 0.6, at.z, 2 + (int) (done * 4), 0.25, 0.15, 0.25, 0.01);
        if (now % 12 < 4) level.playSound(null, e.blockPosition(), Voices.HYDRA_BURNS.get(), SoundSource.PLAYERS, 1, 1.2f - (float) done * 0.6f);
        if (burn.had < BURNS - 4 || p.hasInfiniteMaterials()) return;
        if (with.isDamageableItem()) with.hurtAndBreak(1, p, event.getHand());
        else if (with.is(Items.FIRE_CHARGE)) with.shrink(1);
    }

    /** For a moment after, the thing in your hand won't light the ground or stand itself up in it. */
    private static boolean still(Player p, ItemStack with) {
        return with.is(Bodies.FLAMES) && p.level().getGameTime() - HOLDING.getOrDefault(p.getUUID(), -1000L) <= 10;
    }

    private static void usedBlock(PlayerInteractEvent.RightClickBlock event) {
        if (still(event.getEntity(), event.getItemStack())) event.setCanceled(true);
    }

    private static void usedItem(PlayerInteractEvent.RightClickItem event) {
        if (still(event.getEntity(), event.getItemStack())) event.setCanceled(true);
    }

    /** A scratch from something else in the garden doesn't spoil a burn. */
    private static void sore(LivingDamageEvent.Post event) {
        LivingEntity e = event.getEntity();
        if (e instanceof ServerPlayer p && event.getInflictedDamage() >= 2) HURT.put(p.getUUID(), p.level().getGameTime());
    }

    /** Nothing else gets up in there while it's awake. */
    private static void spawns(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != net.minecraft.world.entity.EntitySpawnReason.NATURAL) return;
        Vec3 at = new Vec3(event.getX(), event.getY(), event.getZ());
        for (Hydra h : event.getLevel().getLevel().getEntitiesOfClass(Hydra.class, Bodies.round(at, 18))) if (h.awake()) event.setSpawnCancelled(true);
    }

    // ---- What it looks like ----

    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DATA_MOOD = SynchedEntityData.defineId(Hydra.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    /** On the client: how long it's been dying, how far open the bud is, and how black each shoulder has gone. */
    public int dying;
    public float open, openWas;
    public final float[] black = new float[Mire.SOCKETS];

    private void mood(Mood to) {
        mood = to;
        entityData.set(DATA_MOOD, to.ordinal());
    }

    private void looks() {
        int now = entityData.get(DATA_MOOD);
        openWas = open;
        open += ((now == Mood.AWAKE.ordinal() ? 1 : 0) - open) * 0.06f;
        dying = now == Mood.DYING.ordinal() ? dying + 1 : 0;
        if (tickCount % 5 != 0) return;
        java.util.Arrays.fill(black, 0);
        for (HydraHead h : level().getEntitiesOfClass(HydraHead.class, getBoundingBox().inflate(5))) {
            double a = Math.atan2(h.getZ() - getZ(), h.getX() - getX()) - Math.toRadians(getYRot());
            int k = (int) Math.floorMod(Math.round(a / (Math.PI * 2) * Mire.SOCKETS - 0.5), (long) Mire.SOCKETS);
            black[k] = Math.max(black[k], h.charred());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_MOOD, Mood.ASLEEP.ordinal());
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
