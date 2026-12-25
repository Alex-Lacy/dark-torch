package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Swallower (binah-fights.md section 4). Whatever strikes his front goes down, and comes up again where it was struck from: the ground gets
 * it, and so does he. A swaddled stone brings it all up at once, as it did before.
 */
public class Swallower extends Fight<Swallower.Act> {
    public enum Act { SLEEPS, WAKES, SITS, HANDS, DEVOURS, HEAVES, GAGS, COUNTS, STANDS, TURNS, SQUATS, INHALES, DOUBLES, DRAUGHT, GIVES }

    public static final int WAKE = 60, HAND = 24, DEVOUR = 40, FIXED = 16, HEAVE = 40, EACH = 12, GAG = 100, COUNT = 100, STAND = 100, TURN = 40, SQUAT = 30, INHALE = 30, DRAWS = 60, DOUBLE = 40, MASONRY = 50, GIVE = 260;
    static final int WIDE = 12, HIGH = 40, BELL = 15;
    private static final double[] ACROSS = {0, 3, 5, 7, 9};

    /** How full he is, from 0 to 4; whether his knuckle's stopped short of the bell; and whether there's a stone in him. */
    private static final EntityDataAccessor<Integer> BELLY = SynchedEntityData.defineId(Swallower.class, EntityDataSerializers.INT);

    /** Where something came from that he has in him, and what it's worth. */
    private static final class Owed {
        Vec3 at;
        int size, order, due;
        double worth;
        @Nullable Prop shown;
        UUID by;
        boolean force = true;
    }

    private static final class Inside {
        int since, lost;
    }

    private final List<Owed> owed = new ArrayList<>(), coming = new ArrayList<>();
    private final Map<UUID, Inside> inside = new HashMap<>();
    private final Map<UUID, Prop> carries = new HashMap<>();
    private final Map<UUID, Double> fed = new HashMap<>(), took = new HashMap<>();
    private final Map<UUID, Integer> blows = new HashMap<>(), eased = new HashMap<>();
    private final List<Prop> stones = new ArrayList<>(), bells = new ArrayList<>(), given = new ArrayList<>();
    private final List<BlockPos> walled = new ArrayList<>();
    private final Map<BlockPos, net.minecraft.world.level.block.state.BlockState> broken = new HashMap<>();
    private @Nullable Prop bell, cup, trough, hand;
    private int heave, heaves, order, hungry, rest, hands, turnRest, bellRest, arrows, stone = -1, mended;
    private double over, behind;
    private boolean held, forceless, silent, laid;
    private Vec3 aim = Vec3.ZERO, lastFed = Vec3.ZERO, handFrom = Vec3.ZERO, handTo = Vec3.ZERO;
    private float yaw;

    public Swallower(EntityType<? extends Swallower> type, Level level) {
        super(type, level, "swallower", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BELLY, 0);
    }

    @Override
    protected String song() {
        return "father_of_hours";
    }

    @Override
    protected int music() {
        return act() == Act.DRAUGHT || act() == Act.GIVES || act() == Act.SLEEPS || act() == Act.STANDS ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0xB8C0CC;
    }

    public int belly() {
        return entityData.get(BELLY) & 7;
    }

    public boolean knuckle() {
        return (entityData.get(BELLY) & 8) != 0;
    }

    private void shows() {
        double all = owed.stream().mapToDouble(o -> o.worth).sum() + coming.stream().mapToDouble(o -> o.worth).sum();
        int size = all <= 0 && stone < 0 && inside.isEmpty() ? 0 : Math.clamp(1 + (int) (all / 60) + (inside.isEmpty() ? 0 : 1), 1, 4);
        entityData.set(BELLY, size | (held && act() == Act.HEAVES && since > HEAVE - 6 ? 8 : 0));
    }

    // ---- The tower ----

    private static final class Tower {
        static final Arena ALL = tower();
    }

    private static Block stone(int h) {
        return h < 50 ? AbyssBlocks.NIGHTSTONE.get() : h < 80 ? brick() : AbyssBlocks.CHISELED_NIGHTSTONE.get();
    }

    private static Block brick() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id("nightstone_bricks"));
    }

    private static final double FROM = Math.toRadians(70);

    private static int stair(double angle) {
        // Once and a quarter round, from beside the door to the walk under the bell.
        double t = Math.floorMod((long) Math.round((angle - FROM) / (Math.PI * 2) * 3600), 3600L) / 3600.0;
        return (int) Math.floor(t * 15);
    }

    private static Arena tower() {
        Arena a = new Arena();
        for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) {
            double r = Math.hypot(x, z);
            if (r > 14.6) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            for (int y = -10; y < 0; y++) a.set(x, y, z, y == -1 && r < WIDE + 0.5 ? h < 70 ? AbyssBlocks.LEAD_SHEET.get() : brick() : stone(Math.floorMod(h + y * 37, 100)));
            for (int y = 0; y < HIGH; y++) {
                if (r <= WIDE + 0.5) {
                    a.set(x, y, z, Blocks.AIR);
                    continue;
                }
                int q = Math.floorMod(h + y * 53, 100);
                boolean top = y > HIGH - 6 && Math.floorMod(h + (int) (Math.atan2(z, x) * 3) * 7, 9) < y - HIGH + 7;
                a.set(x, y, z, top ? Blocks.AIR : y % 9 == 8 ? AbyssBlocks.LEAD_SHEET.get() : q < 82 ? brick() : AbyssBlocks.NIGHTSTONE.get());
            }
            // The door, in the south.
            if (z > 10 && Math.abs(x) < 2) for (int y = 0; y < 5; y++) if (y < 4 || x == 0) a.set(x, y, z, Blocks.AIR);
            // The stair up the wall.
            if (r > 10.2 && r <= WIDE + 0.5) {
                int y = stair(Math.atan2(z, x));
                if (y > 0 || Math.floorMod((int) Math.toDegrees(Math.atan2(z, x)), 360) < 100) for (int k = Math.max(0, y - 1); k <= y - 1; k++) a.set(x, k, z, AbyssBlocks.EBONWOOD_PLANKS.get());
            }
        }
        // The walk out to the bell.
        for (int x = 2; x <= 12; x++) for (int z = -5; z <= -4; z++) a.set(x, BELL - 2, z, AbyssBlocks.EBONWOOD_PLANKS.get());
        for (int z = -5; z <= 6; z++) for (int x = 10; x <= 12; x++) if (Math.hypot(x, z) <= WIDE + 0.5 && Math.hypot(x, z) > 10.2) a.set(x, BELL - 2, z, AbyssBlocks.EBONWOOD_PLANKS.get());
        // Six empty frames, and light by them.
        for (int k = 0; k < 6; k++) {
            double g = Math.toRadians(k * 60 + 30);
            int x = (int) Math.round(Math.cos(g) * 11.6), z = (int) Math.round(Math.sin(g) * 11.6);
            a.set(x, 22, z, AbyssBlocks.STRIPPED_EBONWOOD_LOG.get());
            a.set((int) Math.round(Math.cos(g) * 10.6), 22, (int) Math.round(Math.sin(g) * 10.6), AbyssBlocks.STRIPPED_EBONWOOD_LOG.get());
            for (int y = 6; y < 30; y += 12) a.set((int) Math.round(Math.cos(g + 0.5) * 12.6), y, (int) Math.round(Math.sin(g + 0.5) * 12.6), Blocks.OCHRE_FROGLIGHT);
        }
        for (int y = BELL + 2; y < HIGH - 4; y++) a.set(0, y, -4, Blocks.IRON_CHAIN);
        // Rubble to get behind.
        int[][] heaps = {{-6, 3}, {6, 4}, {-3, 8}, {7, -2}, {-8, -2}};
        for (int[] p : heaps) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 0; y < 2; y++) if (Math.abs(x) + Math.abs(z) + y < 3 && (Math.floorMod(x * 7 + z * 13 + p[0], 5) > 0 || y == 0)) a.set(p[0] + x, y, p[1] + z, stone(Math.floorMod(x * 31 + z * 57 + y * 19, 100)));
        // And under it all, the inside of him.
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = -9; y <= -3; y++) {
            boolean wall = Math.hypot(x, z) > 4.4 || y == -9 || y == -3;
            a.set(x, y, z, wall ? (Math.floorMod(x * 31 + z * 17 + y * 11, 5) < 2 ? Blocks.DYED_TERRACOTTA.gray() : Blocks.MUD) : Blocks.AIR);
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Tower.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 15.5 && off.y > -11 && off.y < HIGH + 1;
    }

    @Override
    protected boolean lets(BlockPos p) {
        return Vec3.atCenterOf(p).subtract(home).horizontalDistance() < WIDE && p.getY() >= Math.floor(home.y);
    }

    private Vec3 seat() {
        return home.add(0, 0, form() == 0 ? -8.2 : -2.5);
    }

    /** Down by his chest, where it opens. */
    private Vec3 mouth() {
        return position().add(way().scale(4)).add(0, form() == 0 ? 3.4 : 4.4, 0);
    }

    private boolean in(ServerPlayer p) {
        Vec3 off = p.position().subtract(home);
        return off.horizontalDistance() < 14.5 && off.y > -1.5 && off.y < HIGH;
    }

    // ---- What goes into him ----

    static void register(IEventBus bus) {
        // Whoever leaves while they're in there is found at the door, and has paid what they'd have paid.
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level)) return;
            for (Swallower s : level.getEntitiesOfClass(Swallower.class, p.getBoundingBox().inflate(30))) {
                s.puts(p);
                Inside in = s.inside.remove(p.getUUID());
                if (in == null) continue;
                Vec3 door = s.home.add(0, 0, 13);
                p.teleportTo(door.x, door.y, door.z);
                p.setHealth(Math.max(1, p.getHealth() - 2 * (4 - in.lost)));
            }
        });
    }

    private boolean front(Vec3 from) {
        if (form() == 0 || act() == Act.SQUATS && since >= SQUAT) return true;
        return Math.abs(Mth.wrapDegrees(Zone.yaw(from.subtract(position())) - getYRot())) < 105;
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.6f : form() == 1 ? 0.25f : act() == Act.GIVES ? 0 : 0.002f;
    }

    private boolean open() {
        return act() == Act.GAGS || act() == Act.COUNTS;
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.GAGS ? number("gagging", 1.5) : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || inside.containsKey(p.getUUID())) return false;
        if (act() == Act.SLEEPS || act() == Act.WAKES || act() == Act.STANDS || act() == Act.DOUBLES || act() == Act.DRAUGHT || act() == Act.GIVES) return false;
        join(p);
        Vec3 from = p.position();
        if (!front(from) || open()) {
            float had = left();
            boolean hit = super.hurtServer(level, source, amount);
            if (!open()) behind += had - left();
            return hit;
        }
        boolean flown = source.getDirectEntity() instanceof Projectile;
        if (!flown) {
            if (tickCount - blows.getOrDefault(p.getUUID(), -20) < 9) return false;
            blows.put(p.getUUID(), tickCount);
        }
        swallows(level, p, from, amount);
        if (source.getDirectEntity() instanceof AbstractArrow a && !(a instanceof ThrownTrident)) {
            if (a.pickup == AbstractArrow.Pickup.ALLOWED) arrows++;
            a.discard();
        }
        return true;
    }

    private void swallows(ServerLevel level, ServerPlayer p, Vec3 from, double worth) {
        hungry = 0;
        lastFed = from;
        fed.merge(p.getUUID(), worth, Double::sum);
        sound(SoundEvents.GENERIC_DRINK.value(), 2.5f, 0.4f);
        sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.2f, 0.6f);
        Vec3 at = p.onGround() || p.getY() - home.y > 3 ? from : new Vec3(from.x, ground(level, from).y, from.z);
        Owed near = owed.stream().filter(o -> o.at.distanceTo(at) < 2.2).min(Comparator.comparingDouble(o -> o.at.distanceTo(at))).orElse(null);
        if (near == null && owed.size() >= 6) near = owed.stream().min(Comparator.comparingDouble(o -> o.at.distanceTo(at))).orElseThrow();
        if (near == null) {
            near = new Owed();
            near.at = at;
            near.shown = Prop.put(level, this, "mark", at.add(0, 0.03, 0), 0, 0.1, 0.05);
            near.due = tickCount + ticks("again", 60);
            owed.add(near);
        }
        near.size = Math.min(4, near.size + 1);
        near.order = ++order;
        near.worth += worth;
        near.by = p.getUUID();
        near.shown.state(near.size);
        level.sendParticles(new DustParticleOptions(0xD8E0EA, 1.4f), at.x, at.y + 0.2, at.z, 14, near.size * 0.4, 0.05, near.size * 0.4, 0);
    }

    /** What he pays, when it comes up. No heave costs him more than a tenth; the rest waits. */
    private double pays(double worth, double room) {
        double pay = Math.min(worth, room);
        over += worth - pay;
        float least = getMaxHealth() * floor();
        setHealth(Math.max(least, getHealth() - (float) (pay * getMaxHealth() / pool())));
        hurtTime = 10;
        level().broadcastEntityEvent(this, (byte) 2);
        return pay;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p)) return false;
        if (what == bell) {
            strikes(level, p);
            return true;
        }
        if (bells.contains(what)) return rings(level, p, what);
        return what == cup || what == trough ? used(level, what, p, 0) : false;
    }

    /** His own cracked bell. Asleep, it wakes him. On his feet, it makes him heave. */
    private void strikes(ServerLevel level, ServerPlayer p) {
        bell.state(bell.state() + 1 & 7);
        level.playSound(null, bell.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 2, 0.45f);
        if (act() == Act.SLEEPS) {
            join(p);
            begins(level);
        } else if (form() == 1 && act() == Act.SITS && tickCount > bellRest) {
            bellRest = tickCount + ticks("bell_rest", 160);
            heaves(level);
            since = HEAVE - 12;
        }
    }

    // ---- Stones, and the cup ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        if (what == bell) strikes(level, by);
        else if (bells.contains(what)) rings(level, by, what);
        else if (what.kind().equals("stone") && joined(by) && !carries.containsKey(by.getUUID()) && !carries.containsValue(what)) lifts(by, what);
        else if (what == cup && act() == Act.DRAUGHT && !carries.containsKey(by.getUUID()) && !carries.containsValue(cup)) lifts(by, cup);
        else if (what == trough && carries.get(by.getUUID()) == cup && cup != null && cup.state() == 0) {
            cup.state(1);
            level.playSound(null, what.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.5f, 0.6f);
        }
        return true;
    }

    private void lifts(ServerPlayer p, Prop what) {
        carries.put(p.getUUID(), what);
        level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.5f, 0.6f);
        p.sendSystemMessage(Component.translatable("message.darktorch.swallower." + (what == cup ? "cup" : "stone")), true);
        what.count = tickCount + 12;
    }

    private void puts(ServerPlayer p) {
        Prop c = carries.remove(p.getUUID());
        if (c != null) c.setPos(ground(p.level(), p.position()));
    }

    /** What anybody's carrying goes over their head, till they swing, and then it goes where they're looking. */
    private void carried(ServerLevel level) {
        for (var e : List.copyOf(carries.entrySet())) {
            Prop c = e.getValue();
            if (!(level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p) || !Blows.fair(p) || !in(p) || c.isRemoved()) {
                carries.remove(e.getKey());
                if (!c.isRemoved()) c.setPos(ground(level, c.position()));
                continue;
            }
            c.setPos(p.position().add(0, 2.1, 0));
            // Picking it up is a swing of the arm too.
            if (tickCount < c.count || !p.isSwinging()) continue;
            carries.remove(e.getKey());
            Vec3 way = p.getLookAngle(), to = null;
            for (double d = 1; d < 18 && to == null; d += 0.5) {
                Vec3 q = p.getEyePosition().add(way.scale(d));
                if (getBoundingBox().inflate(1.2).contains(q) || q.distanceTo(mouth()) < 2.6) to = mouth();
            }
            boolean in = to != null && front(p.position());
            if (to == null || !in) to = ground(level, p.position().add(way.multiply(1, 0, 1).normalize().scale(Math.min(9, WIDE - 1 - Math.min(WIDE - 2, p.position().subtract(home).horizontalDistance())))));
            c.until = in ? 1 : 0;
            c.fly(to, 12, 2);
            level.playSound(null, p.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 1.5f, 0.5f);
        }
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (given.contains(what)) return;
        if (what.until == 0) return;
        what.until = 0;
        if (what == cup) {
            if (act() != Act.DRAUGHT || cup.state() == 0) {
                cup.setPos(home.add(3, 0, 10));
                return;
            }
            cup.discard();
            sound(SoundEvents.GENERIC_DRINK.value(), 4, 0.4f);
            act(Act.GIVES);
            return;
        }
        stones.remove(what);
        what.discard();
        sound(SoundEvents.GENERIC_DRINK.value(), 3, 0.3f);
        stone = ++order;
        hungry = 0;
        if (act() == Act.DEVOURS && since > FIXED) {
            // Down it goes instead of whoever was under it.
            act(Act.SITS);
            heaves(level);
            since = HEAVE - 10;
        } else if (form() == 2) gags(level);
    }

    // ---- Inside him ----

    private void devoured(ServerLevel level, ServerPlayer p) {
        puts(p);
        inside.put(p.getUUID(), new Inside());
        Vec3 at = home.add(random.nextDouble() * 2 - 1, -8, random.nextDouble() * 2 - 1);
        if (p.isFallFlying()) p.stopFallFlying();
        p.stopRiding();
        p.teleportTo(at.x, at.y, at.z);
        level.playSound(null, at.x, at.y + 2, at.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2, 0.6f);
        p.sendSystemMessage(Component.translatable("message.darktorch.swallower.inside"), true);
        sound(SoundEvents.GENERIC_DRINK.value(), 4, 0.3f);
    }

    private void digests(ServerLevel level) {
        for (var e : List.copyOf(inside.entrySet())) {
            Inside in = e.getValue();
            if (!(level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p) || !p.isAlive()) {
                inside.remove(e.getKey());
                continue;
            }
            if (p.getY() > home.y - 2 || p.position().subtract(home).horizontalDistance() > 6) {
                inside.remove(e.getKey());
                continue;
            }
            in.since++;
            Prop near = bells.stream().min(Comparator.comparingDouble(b -> b.distanceToSqr(p))).orElse(null);
            if (near != null && in.since % 30 == 1) {
                near.state(near.state() + 1 & 7);
                level.playSound(null, near.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.5f, 0.6f);
                level.sendParticles(ParticleTypes.END_ROD, home.x, home.y - 3.4, home.z, 6, 0.3, 0.1, 0.3, 0.01);
            }
            if (in.since % 80 == 0) {
                again();
                in.lost++;
                if (p.getHealth() > 2.5) hit(level, p, 1, false);
                level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2, 0.6f);
            }
            if (in.lost >= 4 || p.getHealth() <= 2.5 && in.since > 80) spits(level, p, 0);
        }
    }

    /** Rung from inside, it brings everything up, and them first. */
    private boolean rings(ServerLevel level, ServerPlayer p, Prop what) {
        if (!inside.containsKey(p.getUUID())) return false;
        what.state(what.state() + 1 & 7);
        level.playSound(null, what.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3, 0.9f);
        spits(level, p, number("spat", 3));
        if (form() < 2 && act() != Act.HEAVES && act() != Act.STANDS && act() != Act.DOUBLES) {
            heaves(level);
            since = HEAVE - 4;
        }
        forceless = true;
        return true;
    }

    private void spits(ServerLevel level, ServerPlayer p, double hearts) {
        inside.remove(p.getUUID());
        Vec3 at = ground(level, position().add(way().scale(6.5)));
        p.teleportTo(at.x, at.y, at.z);
        again();
        if (hearts > 0) hit(level, p, Math.min(hearts, Math.max(0, p.getHealth() / 2 - 0.5)), false);
        Blows.push(p, way(), 0.6, 0.3);
        eased.put(p.getUUID(), tickCount + 100);
        sound(SoundEvents.PLAYER_BURP, 4, 0.4f);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.SLEEPS) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && in(p)) join(p);
        heave = ticks("heave_every", 400);
        act(Act.WAKES);
    }

    private void things(ServerLevel level) {
        Vec3 at = home.add(0, BELL, -3.5);
        if (bell == null) bell = Prop.put(level, this, "bell", at, 0, 1.6, 1.8);
        if (trough == null) trough = Prop.put(level, this, "trough", home.add(5, 0, 10), 0, 1.4, 0.9);
        if (cup == null) cup = Prop.put(level, this, "cup", home.add(3, 0, 10.4), 0, 0.6, 0.6);
        if (bells.isEmpty()) for (int k = 0; k < 5; k++) bells.add(Prop.put(level, this, "small", home.add(Math.cos(k * 1.2566) * 2.8, -5.6, Math.sin(k * 1.2566) * 2.8), 0, 0.9, 1.1));
        if (!laid) {
            laid = true;
            Vec3[] in = {home.add(-6, 2, 3), home.add(6, 2, 4), home.add(-3, 2, 8)};
            for (Vec3 v : in) stones.add(Prop.put(level, this, "stone", v, random.nextInt(360), 0.9, 0.7));
        }
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        things(level);
        if (act() != Act.STANDS) setPos(seat());
        turn(form() == 0 ? 0 : yaw);
        shows();
        if (act() == Act.SLEEPS) return;
        carried(level);
        digests(level);
        lands2(level);
        rest--;
        hungry++;
        heave--;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && in(p) && p.distanceTo(this) < 5) join(p);
        if (hand != null && tickCount >= hand.until) unwalls(level);
        if (mended > 0 && tickCount >= mended) {
            broken.forEach((q, b) -> level.setBlock(q, b, 3));
            broken.clear();
            mended = 0;
        }
        boolean still = act() == Act.SITS || act() == Act.TURNS || act() == Act.HANDS || act() == Act.SQUATS;
        if (still && left() <= floor() + 0.002f) {
            empties(level);
            act(form() == 0 ? Act.STANDS : form() == 1 ? Act.DOUBLES : Act.DRAUGHT);
            return;
        }
        ServerPlayer p = foe(level);
        if (p != null && inside.containsKey(p.getUUID())) p = null;
        switch (act()) {
            case SLEEPS -> {}
            case WAKES -> {
                if (since == 10) sound(SoundEvents.WARDEN_SNIFF, 4, 0.5f);
                if (since == 34) sound(SoundEvents.GRAVEL_BREAK, 4, 0.4f);
                if (since >= WAKE) rests();
            }
            case SITS -> sits(level, p);
            case HANDS -> hands(level, p);
            case DEVOURS -> devours(level, p);
            case HEAVES -> heaving(level);
            case GAGS -> {
                if (since % 24 == 6) sound(SoundEvents.PLAYER_BURP, 3, 0.35f);
                if (since >= GAG) rests();
            }
            case COUNTS -> {
                if (since == 1) for (UUID u : List.copyOf(inside.keySet())) if (level.getPlayerByUUID(u) instanceof ServerPlayer q) spits(level, q, 0);
                if (since % 16 == 10 && since < 90) level.playSound(null, getX(), getY() + 6, getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 1.5f, 0.5f + since * 0.003f);
                if (since >= COUNT) rests();
            }
            case STANDS -> {
                Vec3 to = home.add(0, 0, -2.5), from = home.add(0, 0, -8.2);
                setPos(from.lerp(to, Mth.clamp((since - 30) / 50.0, 0, 1)));
                if (since == 30 || since == 52 || since == 74) {
                    sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.4f);
                    Blows.ripple(level, position().add(0, 0.1, 3), 6, 0.5);
                }
                if (since > 30) for (ServerPlayer q : level.players()) if (Blows.fair(q) && in(q) && q.position().subtract(position()).horizontalDistance() < 4.6 && q.getY() < home.y + 10) Blows.push(q, q.position().subtract(position()), 0.6, 0.2);
                if (since < STAND) return;
                form(1);
                yaw = 0;
                heave = 200;
                rests();
            }
            case TURNS -> {
                float to = Zone.yaw(aim.subtract(position()));
                yaw = Mth.approachDegrees(yaw, to, 90f / TURN);
                if (since % 13 == 4) sound(SoundEvents.GRINDSTONE_USE, 2, 0.4f);
                if (since < TURN && Math.abs(Mth.wrapDegrees(to - yaw)) > 1) return;
                turnRest = tickCount + 80;
                rests();
            }
            case SQUATS -> squats(level);
            case INHALES -> inhales(level);
            case DOUBLES -> {
                if (since == 4) sound(SoundEvents.PLAYER_BURP, 4, 0.3f);
                if (since < DOUBLE) return;
                form(2);
                rests();
            }
            case DRAUGHT -> {
                if (since == 1) {
                    for (UUID u : List.copyOf(inside.keySet())) if (level.getPlayerByUUID(u) instanceof ServerPlayer q) spits(level, q, 0);
                    for (ServerPlayer q : fighters(level)) q.sendSystemMessage(Component.translatable("message.darktorch.swallower.draught"), true);
                }
                if (since % 70 == 20) sound(SoundEvents.WARDEN_AMBIENT, 2, 0.5f);
            }
            case GIVES -> gives(level);
        }
    }

    private void rests() {
        rest = ticks("rest", 26);
        act(Act.SITS);
    }

    private void empties(ServerLevel level) {
        for (List<Owed> all : List.of(owed, coming)) {
            for (Owed o : all) if (o.shown != null) o.shown.discard();
            all.clear();
        }
        stone = -1;
        over = 0;
    }

    // ---- What he does at table ----

    private void sits(ServerLevel level, @Nullable ServerPlayer p) {
        // With nothing in him there's nothing to bring up.
        if (heave <= 0 && owed.isEmpty() && stone < 0 && inside.isEmpty() && over <= 0) heave = 60;
        if (form() < 2 && heave <= 0) {
            heaves(level);
            return;
        }
        if (rest > 0 || p == null) return;
        if (form() > 0) {
            if (behind >= number("sits_at", 0.05)) {
                behind = 0;
                act(Act.SQUATS);
                return;
            }
            Vec3 to = owed.isEmpty() ? p.position() : lastFed;
            if (tickCount >= turnRest && Math.abs(Mth.wrapDegrees(Zone.yaw(to.subtract(position())) - yaw)) > 50) {
                aim = to;
                act(Act.TURNS);
                return;
            }
        }
        double far = p.position().subtract(position()).horizontalDistance();
        boolean high = p.getY() > home.y + 3;
        double h = hand != null ? 0 : far > 5 && far < 13 ? 4 : 2, d = high ? 0 : 1 + (hands > 0 ? 2.5 : 0) + (owed.stream().anyMatch(o -> o.size == 4) ? 1.5 : 0), i = form() == 0 ? 0 : far > 11 || high ? 4 : hungry > 200 ? 3 : 1;
        if (hungry > 200) h *= 1.5;
        double pick = random.nextDouble() * (h + d + i);
        act(pick < h ? Act.HANDS : pick < h + d || i == 0 ? high ? Act.HANDS : Act.DEVOURS : Act.INHALES);
    }

    private void hands(ServerLevel level, @Nullable ServerPlayer p) {
        if (since == 1) {
            unwalls(level);
            Vec3 at = p == null ? home.add(0, 0, 4) : p.position(), away = at.subtract(position()).multiply(1, 0, 1).normalize(), side = new Vec3(-away.z, 0, away.x), mid = at.add(away.scale(2.4));
            // Behind them, but never in the wall.
            if (mid.subtract(home).horizontalDistance() > 10) mid = home.add(mid.subtract(home).multiply(1, 0, 1).normalize().scale(10));
            double y = ground(level, at).y;
            handFrom = new Vec3(mid.x, y, mid.z).subtract(side.scale(4.5));
            handTo = new Vec3(mid.x, y, mid.z).add(side.scale(4.5));
            mark(level, Zone.lane(handFrom, handTo, 1.8), HAND);
            hand = Prop.put(level, this, "hand", handFrom.lerp(handTo, 0.5), Zone.yaw(side), 0.1, 0.1);
            hand.until = tickCount + HAND + ticks("hand_stays", 100);
        }
        if (since == HAND) {
            strike(level, Zone.lane(handFrom, handTo, 1.8), number("hand", 3), true, 0.5, 0.2);
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.6f);
            if (hand != null) hand.state(1);
            for (int k = 0; k <= 18; k++) for (int y = 0; y < 2; y++) {
                BlockPos q = BlockPos.containing(handFrom.lerp(handTo, k / 18.0).add(0, y + 0.1, 0));
                if (walled.contains(q) || !level.getBlockState(q).isAir()) continue;
                level.setBlock(q, Blocks.BARRIER.defaultBlockState(), 2);
                walled.add(q);
            }
            for (ServerPlayer q : level.players()) if (Zone.lane(handFrom, handTo, 1.4).holds(q)) Blows.push(q, position().subtract(q.position()), 0.7, 0.3);
            hands = 2;
        }
        if (since >= HAND + 14) rests();
    }

    private void unwalls(ServerLevel level) {
        for (BlockPos q : walled) if (level.getBlockState(q).is(Blocks.BARRIER)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        walled.clear();
        if (hand != null) hand.discard();
        hand = null;
    }

    /** Whether his own hand is between his mouth and there. */
    private boolean stops(Vec3 at) {
        if (walled.isEmpty() || at.y > home.y + 2.2) return false;
        Vec3 m = position();
        return crosses(m, at, handFrom, handTo);
    }

    private static boolean crosses(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        return side(a, b, c) * side(a, b, d) < 0 && side(c, d, a) * side(c, d, b) < 0;
    }

    private static double side(Vec3 a, Vec3 b, Vec3 p) {
        return (b.x - a.x) * (p.z - a.z) - (b.z - a.z) * (p.x - a.x);
    }

    private void devours(ServerLevel level, @Nullable ServerPlayer p) {
        double wide = form() == 2 ? 3.5 : 2.5;
        if (since == 1) {
            sound(SoundEvents.WARDEN_ROAR, 3, 0.6f);
            ServerPlayer most = null;
            for (ServerPlayer q : fighters(level)) if (!inside.containsKey(q.getUUID()) && q.getY() < home.y + 3 && (most == null || fed.getOrDefault(q.getUUID(), 0.0) > fed.getOrDefault(most.getUUID(), 0.0))) most = q;
            if (most == null) {
                rests();
                return;
            }
            saves = most.getUUID();
        }
        if (since <= FIXED && saves != null && level.getPlayerByUUID(saves) instanceof ServerPlayer q) {
            aim = ground(level, q.position());
            Vec3 off = aim.subtract(position()).multiply(1, 0, 1);
            if (off.length() > 13) aim = position().add(off.normalize().scale(13)).multiply(1, 0, 1).add(0, aim.y, 0);
            if (form() > 0) yaw = Mth.approachDegrees(yaw, Zone.yaw(off), 5);
        }
        if (since == FIXED) mark(level, Zone.disc(aim, wide), DEVOUR - FIXED);
        if (since == DEVOUR) {
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.5f);
            sound(SoundEvents.RAVAGER_ROAR, 2, 0.5f);
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && joined(q) && !inside.containsKey(q.getUUID()) && Zone.disc(aim, wide).holds(q)) devoured(level, q);
            hands = Math.max(0, hands - 1);
        }
        if (since >= DEVOUR + 26) rests();
    }

    private @Nullable UUID saves;

    public Vec3 jaw() {
        return aim;
    }

    // ---- The heave ----

    private void heaves(ServerLevel level) {
        heave = ticks("heave_every", 400);
        heaves++;
        held = random.nextInt(3) == 0;
        forceless = false;
        silent = heaves % 6 == 0;
        coming.clear();
        took.clear();
        if (silent) {
            act(Act.COUNTS);
            return;
        }
        coming.addAll(owed);
        owed.clear();
        // Last in, first out.
        coming.sort(Comparator.comparingInt((Owed o) -> -o.order));
        for (Owed o : coming) if (stone >= 0 && o.order < stone) o.force = false;
        room = pool() * number("heave_most", 0.1);
        big = form() == 1 && heaves % 3 == 0 ? coming.stream().filter(o -> o.force).max(Comparator.comparingInt(o -> o.size)).orElse(null) : null;
        fed.clear();
        act(Act.HEAVES);
    }

    private double room;
    private @Nullable Owed big;

    private void heaving(ServerLevel level) {
        int wait = HEAVE + (held ? 40 : 0);
        if (since == 14 || since == 24) sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3, 0.5f);
        if (since < wait) return;
        if (since == wait) {
            bell.state(bell.state() + 1 & 7);
            level.playSound(null, bell.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 3, 0.4f);
            sound(SoundEvents.WARDEN_ROAR, 2, 0.8f);
            double was = over;
            over = 0;
            room -= pays(was, room);
            for (UUID u : List.copyOf(inside.keySet())) if (level.getPlayerByUUID(u) instanceof ServerPlayer q) spits(level, q, number("spat", 3));
        }
        int n = since - wait;
        if (stone >= 0) {
            // It comes up first, as it did before.
            if (n == 6) {
                sound(SoundEvents.PLAYER_BURP, 4, 0.3f);
                Prop s = Prop.put(level, this, "stone", mouth(), 0, 0.9, 0.7);
                s.until = 0;
                s.fly(ground(level, position().add(way().scale(7))), 10, 2);
                s.count = -1;
                given.add(s);
                while (!coming.isEmpty()) {
                    Owed o = coming.removeFirst();
                    if (o.force) {
                        o.due = 0;
                        owed.add(o);
                        continue;
                    }
                    room -= pays(o.worth, room);
                    o.shown.discard();
                }
            }
            if (n >= 24) gags(level);
            return;
        }
        if (n % EACH == EACH - 2 && !coming.isEmpty()) {
            Owed o = coming.removeFirst();
            double hearts = 1 + o.size;
            if (o == big) {
                // Not only what went in. Some of the wall as well.
                mark(level, Zone.disc(o.at, 2.5), MASONRY);
                Prop m = Prop.put(level, this, "masonry", mouth(), 0, 0.1, 0.1);
                m.fly(o.at, MASONRY, 14);
                falling.add(new Falls(o, tickCount + MASONRY));
                o.shown.discard();
                room -= pays(o.worth, room);
            } else comes(level, o, hearts, !forceless && o.force);
        }
        if (coming.isEmpty() && n > EACH + 6) rests();
    }

    private record Falls(Owed what, int at) {}

    private final List<Falls> falling = new ArrayList<>();

    private void comes(ServerLevel level, Owed o, double hearts, boolean force) {
        sound(SoundEvents.PLAYER_BURP, 3, 0.4f + 0.05f * o.size);
        Zone z = Zone.disc(o.at, ACROSS[o.size] / 2).tall(1.5, 3);
        boolean walled = stops(o.at);
        level.sendParticles(ParticleTypes.EXPLOSION, o.at.x, o.at.y + 0.6, o.at.z, o.size, o.size * 0.4, 0.2, o.size * 0.4, 0);
        level.sendParticles(new DustParticleOptions(0x9AA6B8, 2), o.at.x, o.at.y + 0.5, o.at.z, 24 * o.size, o.size * 0.6, 0.5, o.size * 0.6, 0);
        level.playSound(null, o.at.x, o.at.y, o.at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4f, 1.2f - 0.12f * o.size);
        if (force && !walled) for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !joined(p) || inside.containsKey(p.getUUID()) || !z.holds(p) || eased.getOrDefault(p.getUUID(), 0) > tickCount) continue;
            double left = number("heave_harm", 8) - took.getOrDefault(p.getUUID(), 0.0);
            if (left <= 0) continue;
            again();
            double h = Math.min(left, hearts);
            if (hit(level, p, h, false)) took.merge(p.getUUID(), h, Double::sum);
        }
        if (o.at.y > home.y + 1) breaks(level, o.at);
        room -= pays(o.worth, room);
        if (o.shown != null) o.shown.discard();
    }

    /** A step of his stair goes, for a while. */
    private void breaks(ServerLevel level, Vec3 at) {
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(at.add(-1.5, -1.6, -1.5)), BlockPos.containing(at.add(1.5, 0, 1.5)))) {
            var b = level.getBlockState(q);
            if (!b.is(AbyssBlocks.EBONWOOD_PLANKS.get())) continue;
            broken.putIfAbsent(q.immutable(), b);
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!broken.isEmpty()) mended = tickCount + 400;
    }

    private void gags(ServerLevel level) {
        stone = -1;
        heave = Math.max(heave, 260);
        sound(SoundEvents.PLAYER_BURP, 4, 0.25f);
        act(Act.GAGS);
    }

    /** What's in the air, and, when he can't keep anything down, what's on its way up. */
    private void lands2(ServerLevel level) {
        for (Falls f : List.copyOf(falling)) {
            if (tickCount < f.at) continue;
            falling.remove(f);
            Vec3 at = f.what.at;
            for (Prop p : level.getEntitiesOfClass(Prop.class, new net.minecraft.world.phys.AABB(at, at).inflate(3), p -> p.kind().equals("masonry"))) p.discard();
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, brick().defaultBlockState()), at.x, at.y + 0.5, at.z, 90, 1.6, 0.6, 1.6, 0.2);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2, 0.6f);
            again();
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && !inside.containsKey(p.getUUID()) && Zone.disc(at, 2.5).holds(p)) hit(level, p, number("masonry", 7), false);
        }
        if (form() < 2 || act() == Act.GAGS || act() == Act.DRAUGHT || act() == Act.GIVES) return;
        if (tickCount % 100 == 0) {
            took.clear();
            room = pool() * number("heave_most", 0.1);
            double was = over;
            over = 0;
            room -= pays(was, room);
        }
        for (Owed o : List.copyOf(owed)) {
            if (tickCount < o.due) continue;
            owed.remove(o);
            comes(level, o, 1 + o.size, o.force);
        }
    }

    // ---- On his feet ----

    private void squats(ServerLevel level) {
        Vec3 behindHim = position().subtract(way().scale(3.4)).multiply(1, 0, 1).add(0, home.y, 0);
        if (since == 1) {
            mark(level, Zone.disc(behindHim, 3.2), SQUAT);
            sound(SoundEvents.WARDEN_SNIFF, 3, 0.4f);
        }
        if (since == SQUAT) {
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.4f);
            Blows.ripple(level, behindHim, 6, 0.5);
            strike(level, Zone.disc(behindHim, 3.2), number("sat_on", 5), false, 1, 0.3);
        }
        if (since >= SQUAT + ticks("sat", 120)) rests();
    }

    private void inhales(ServerLevel level) {
        Vec3 m = position().add(way().scale(3.4)).add(0, 1.4, 0);
        Zone z = Zone.fan(position(), getYRot(), 17, 34).tall(2, 26);
        if (since == 1) {
            mark(level, Zone.fan(position(), getYRot(), 16, 34), INHALE + 10);
            sound(SoundEvents.BREEZE_INHALE, 4, 0.4f);
        }
        if (since % 2 == 0) for (int k = 0; k < 4; k++) {
            Vec3 at = position().add(Vec3.directionFromRotation(0, getYRot() + random.nextInt(60) - 30).scale(6 + random.nextDouble() * 9)).add(0, 0.3 + random.nextDouble() * 3, 0), to = m.subtract(at).scale(0.06);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, to.x, to.y, to.z, 1);
        }
        if (since < INHALE) return;
        if (since >= INHALE + DRAWS + 16) {
            rests();
            return;
        }
        if (since >= INHALE + DRAWS) return;
        if (since % 20 == 0) sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.3f);
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !joined(p) || inside.containsKey(p.getUUID()) || !z.holds(p)) continue;
            Vec3 d = m.subtract(p.position().add(0, 0.9, 0));
            if (d.length() < 1.9) {
                devoured(level, p);
                continue;
            }
            // Anything as high as they are will keep it off them.
            if (level.clip(new ClipContext(p.position().add(0, 0.9, 0), m, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) continue;
            Vec3 pull = d.normalize().scale(p.onGround() ? 0.105 : 0.16);
            p.push(pull.x, aloft(p) ? pull.y : 0, pull.z);
            p.syncVelocity = true;
        }
    }

    // ---- The draught ----

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand at) {
        if (at == InteractionHand.MAIN_HAND && act() == Act.DRAUGHT && p instanceof ServerPlayer s && cup != null && carries.get(s.getUUID()) == cup && cup.state() == 1) {
            carries.remove(s.getUUID());
            cup.until = 1;
            cup.fly(mouth(), 8, 1);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(p, at);
    }

    /** One a time, and true. They go up to where they belong. */
    private void gives(ServerLevel level) {
        BlockPos o = BlockPos.containing(home);
        for (int k = 0; k < 6; k++) {
            double g = Math.toRadians(k * 60 + 30);
            Vec3 frame = home.add(Math.cos(g) * 10.6, 20.4, Math.sin(g) * 10.6);
            if (since == 30 + k * 28) {
                sound(SoundEvents.PLAYER_BURP, 3, 0.3f + k * 0.06f);
                Prop b = Prop.put(level, this, "small", k == 5 && bell != null ? bell.position() : mouth(), 0, 0.9, 1.1);
                if (k == 5 && bell != null) {
                    bell.discard();
                }
                b.fly(frame, 26, 3);
                given.add(b);
                if (k == 0 && arrows > 0) {
                    Vec3 at = position().add(way().scale(5));
                    for (int left = arrows; left > 0; left -= 64) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, at.x, at.y + 1, at.z, new ItemStack(Items.ARROW, Math.min(64, left))));
                    arrows = 0;
                }
            }
            if (since == 56 + k * 28) level.playSound(null, frame.x, frame.y, frame.z, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4, 0.7f + k * 0.12f);
        }
        if (since == GIVE - 20) for (int k = 0; k < 6; k++) {
            double g = Math.toRadians(k * 60 + 30);
            BlockPos q = o.offset((int) Math.round(Math.cos(g) * 10.6), 21, (int) Math.round(Math.sin(g) * 10.6));
            level.setBlock(q, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING).setValue(BellBlock.FACING, Direction.NORTH), 2);
            level.playSound(null, q, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4, 0.7f + k * 0.12f);
        }
        if (since == GIVE - 20) given.forEach(Entity::discard);
        if (since < GIVE) return;
        spills(level, "binah_mausoleum", position().add(way().scale(4)).add(0, 0.5, 0), 2);
        kill(level);
    }

    // ---- When everybody has gone ----

    private void clears() {
        if (!(level() instanceof ServerLevel level)) return;
        for (UUID u : List.copyOf(inside.keySet())) if (level.getPlayerByUUID(u) instanceof ServerPlayer q) spits(level, q, 0);
        inside.clear();
        empties(level);
        unwalls(level);
        broken.forEach((q, b) -> level.setBlock(q, b, 3));
        broken.clear();
        for (List<Prop> all : List.of(stones, bells, given)) {
            all.forEach(Entity::discard);
            all.clear();
        }
        laid = false;
        carries.clear();
        falling.clear();
        for (Prop p : new Prop[] {bell, cup, trough}) if (p != null) p.discard();
        bell = cup = trough = null;
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        heaves = hands = 0;
        behind = 0;
        yaw = 0;
        super.alone(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) clears();
        super.remove(reason);
    }

    // ---- For the tests, and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        switch (what) {
            case "HEAVES" -> heaves(level);
            case "FED" -> {
                for (ServerPlayer p : fighters(level)) for (int k = 0; k < 9; k++) swallows(level, p, p.position().add(k / 4 * 5 - 2, 0, 0), 20);
            }
            case "STOOPS" -> {
                setHealth(getMaxHealth() * 0.6f);
                form(1);
                rests();
            }
            case "WRETCHED" -> {
                setHealth(getMaxHealth() * 0.25f);
                form(2);
                rests();
            }
            case "DRAUGHT" -> {
                form(2);
                setHealth(getMaxHealth() * 0.002f);
                empties(level);
                act(Act.DRAUGHT);
            }
            default -> {
                if (List.of("TURNS", "SQUATS", "INHALES").contains(what) && form() == 0) form(1);
                super.does(what);
            }
        }
    }

    public Vec3 homeAt() {
        return home;
    }

    public int marks() {
        return owed.size();
    }

    public int widest() {
        return owed.stream().mapToInt(o -> o.size).max().orElse(0);
    }

    public boolean holds(Player p) {
        return inside.containsKey(p.getUUID());
    }

    public List<Prop> stones() {
        return stones;
    }

    public List<Prop> bells() {
        return bells;
    }

    public @Nullable Prop bell() {
        return bell;
    }

    public @Nullable Prop cup() {
        return cup;
    }

    public @Nullable Prop trough() {
        return trough;
    }
}
