package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Blows;
import darktorch.DarkFluids;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Watcher, in the Court of Keter (bosses/keter-watcher.md). Whoever sits in the empty throne with a finished crown on gets up to find it
 * walking in their own footprints. It never moves while it's seen, so it's never seen moving: there are only its prints, coming down in theirs.
 * They draw its way for it with their feet, past the shards whose light holds it still and through the pools that show it.
 */
public final class Watcher extends Fight<Watcher.Act> {
    /** WAITS until somebody sits, and SHOWS how it walks to whoever does. REACHES is its hands, TAKES its hold on a crown, and HAULS its bringing back whoever ran. */
    public enum Act { WAITS, SHOWS, FOLLOWS, CAUGHT, REACHES, TAKES, CHANGES, HAULS }

    /** Half as wide as the Court is, where its throne stands, and how deep it's hollow under the ash. */
    public static final int WIDE = 23, THRONE_Z = -18, HOLLOW = 8;
    /** Where the prints begin, the foot of the throne, and where they stop, in the pool before it. */
    private static final double COMES_Z = 20.5, FOOT_Z = -11, STANDS_Z = -7;
    private static final int[][] POOLS = {{0, -7}, {-9, 3}, {9, 3}, {0, 13}}, SHARDS = {{-12, -6}, {11, -9}, {-17, 4}, {15, 2}, {-9, 13}, {7, 15}, {0, 2}};
    public static final double POOL = 2.6;
    /** How long it shows itself for, how long before its hands come down, and how long a change and a hauling back take. */
    public static final int SHOWS = 160, REACH = 26, CHANGE = 40, HAUL = 24;
    /** How long it's to be seen with its hand on a crown. */
    public static final int HOLDS = 45;
    private static final double STEP = 0.8;
    /** Taking the last of somebody's hearts. Nothing they wear or carry stops it. */
    public static final ResourceKey<DamageType> TAKEN = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("watcher"));
    /** What starts it: any crown that's finished. */
    private static final TagKey<Item> CROWNS = TagKey.create(Registries.ITEM, DarkTorchMod.id("calls_the_watcher"));
    private static final Identifier LESS = DarkTorchMod.id("watcher");
    private static @Nullable Arena court;

    /** One footprint of whoever it follows, so far along the way they've gone. */
    private static final class Step {
        final Vec3 at;
        double along;
        @Nullable Prop print;
        boolean trodden;

        Step(Vec3 at, double along) {
            this.at = at;
            this.along = along;
        }
    }

    private @Nullable UUID sitter;
    private final List<Step> way = new ArrayList<>();
    private final List<Prop> shards = new ArrayList<>();
    /** How far along it has come, how fast they're going, and which foot is next. */
    private double walked, pace;
    private boolean left;
    private int touches, held, spared, reachCd, shown;
    /** How long since anything showed it: the longer that is, the nearer it comes. */
    private int hungry;
    /** What it had left when it was last shown, so that no one showing takes too much of it. */
    private float had = 1;
    /** What has shown it lately, shards by their number and pools after them. None shows it again until two others have. */
    /** A pool has shown it, and none will again until a shard has. */
    private boolean pooled;
    private final List<Integer> tired = new ArrayList<>();
    private int struckIn = -1;
    private @Nullable Prop image, hands;
    /** Where it has hold of somebody, to bring them back. */
    private @Nullable Seat haul;
    private @Nullable Vec3 reaches;
    private boolean through;
    /** Ash that has fallen in, and when it fills again; and what's to fall. */
    private final Map<BlockPos, Integer> holes = new HashMap<>();
    private final Map<BlockPos, BlockState> was = new HashMap<>();
    private final Map<BlockPos, Integer> falls = new HashMap<>();
    private final Set<BlockPos> casts = new HashSet<>();

    public Watcher(EntityType<? extends Watcher> type, Level level) {
        super(type, level, "watcher", Act.class, BossEvent.BossBarColor.WHITE);
        setNoGravity(true);
        noPhysics = true;
    }

    // ---- The Court ----

    private static BlockState of(String name) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(name)).defaultBlockState();
    }

    private static boolean pool(int x, int z) {
        for (int[] p : POOLS) if (Mth.square(x - p[0]) + Mth.square(z - p[1]) <= POOL * POOL) return true;
        return false;
    }

    @Override
    public Arena arena() {
        if (court == null) court = lay(new Arena());
        return court;
    }

    /** The pools have a floor of glass and the dark under that, so that there's room in them for somebody upside down. */
    private static Arena lay(Arena a) {
        BlockState ash = of("packed_ash"), paved = of("polished_crownstone"), stone = of("crownstone"), brick = of("crownstone_bricks"), halo = of("halo_stone"), script = of("inscribed_halo_stone"), glass = of("ashglass"), air = Blocks.AIR.defaultBlockState(), water = DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState();
        for (int x = -WIDE - 1; x <= WIDE + 1; x++) for (int z = -WIDE - 1; z <= WIDE + 1; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r > WIDE + 1) continue;
            for (int y = 0; y < 14; y++) a.set(x, y, z, air);
            boolean rim = r > WIDE - 1, dais = Math.abs(x) <= 6 && z <= THRONE_Z + 6;
            a.set(x, -1, z, pool(x, z) ? water : rim || dais ? stone : r > WIDE - 2.2 || r > 12.6 && r < 13.4 ? paved : ash);
            for (int y = -HOLLOW; y < -1; y++) a.set(x, y, z, rim || dais ? stone : y == -2 && pool(x, z) ? glass : air);
            a.set(x, -HOLLOW - 1, z, stone);
            // Old thrones round it, facing out.
            if (rim && r <= WIDE && z < 14 && !dais && Math.floorMod((int) Math.round(Math.atan2(z, x) * 20 / Math.PI), 5) == 0) a.set(x, 0, z, brick).set(x, 1, z, halo);
        }
        throne(a);
        // Each hangs with its face to the middle of the Court.
        for (int[] s : SHARDS) for (int y = 0; y < RingingShardBlock.HIGH; y++) a.set(s[0], y, s[1], FightMobs.RINGING_SHARD.get().defaultBlockState().setValue(RingingShardBlock.ROOT, y == 0)
                .setValue(RingingShardBlock.FACING, Math.abs(s[0]) > Math.abs(s[1]) ? s[0] > 0 ? Direction.WEST : Direction.EAST : s[1] > 0 ? Direction.NORTH : Direction.SOUTH));
        return a;
    }

    /** The Empty Throne as it stands elsewhere in Keter (KeterRemnants.throne), swept, because somebody sits in this one. */
    private static void throne(Arena a) {
        BlockState brick = of("crownstone_bricks"), polished = of("polished_crownstone"), halo = of("halo_stone"), script = of("inscribed_halo_stone"), pillar = of("crownstone_pillar"), slab = of("crownstone_slab"), pale = of("halo_stone_slab");
        int o = THRONE_Z;
        for (int j = 0; j < 3; j++) {
            int side = 6 - j;
            for (int z = -4; z < side; z++) {
                for (int x = 1 - side; x < side; x++) a.set(x, j, o + z, j == 2 ? polished : brick);
                a.set(-side, j, o + z, stairs("crownstone_brick_stairs", Direction.EAST)).set(side, j, o + z, stairs("crownstone_brick_stairs", Direction.WEST));
            }
            for (int x = 1 - side; x < side; x++) a.set(x, j, o + side, Math.abs(x) == 1 ? slab : stairs("crownstone_brick_stairs", Direction.NORTH));
            a.set(-side, j, o + side, slab).set(side, j, o + side, slab);
        }
        for (int x = -3; x <= 3; x++) for (int z = 1; z <= 3; z++) if (Math.floorMod(x * 5 + z * 3, 4) == 0) a.set(x, 2, o + z, script);
        for (int x = -1; x <= 1; x++) a.set(x, 3, o - 1, polished).set(x, 3, o, polished).set(x, 3, o + 1, stairs("crownstone_brick_stairs", Direction.NORTH).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP));
        for (int side = -1; side <= 1; side += 2) {
            for (int z = -1; z <= 1; z++) a.set(side * 2, 3, o + z, brick).set(side * 2, 4, o + z, brick).set(side * 2, 5, o + z, pale);
            a.set(side * 2, 3, o + 2, pillar).set(side * 2, 4, o + 2, pillar).set(side * 2, 5, o + 2, halo);
            for (int y = 3; y < 8; y++) a.set(side * 3, y, o - 2, pillar);
            a.set(side * 3, 8, o - 2, of("chiseled_crownstone")).set(side * 3, 9, o - 2, stairs("halo_stone_stairs", side < 0 ? Direction.EAST : Direction.WEST));
        }
        for (int x = -2; x <= 2; x++) {
            for (int y = 3; y < 10; y++) a.set(x, y, o - 3, brick).set(x, y, o - 2, y > 4 && y < 9 && Math.abs(x) < 2 ? script : brick);
            for (int y = 3; y < 7; y++) a.set(x, y, o - 4, brick);
            a.set(x, 7, o - 4, stairs("crownstone_brick_stairs", Direction.SOUTH)).set(x, 10, o - 3, halo).set(x, 10, o - 2, halo);
        }
        // A crown along the top of it, and the middle point's down.
        for (int side = -1; side <= 1; side += 2) a.set(side * 2, 11, o - 2, halo).set(side * 2, 12, o - 2, halo).set(side * 2, 13, o - 2, pale).set(side, 11, o - 2, pale);
        a.set(0, 11, o - 2, halo);
    }

    private static BlockState stairs(String name, Direction way) {
        return of(name).setValue(StairBlock.FACING, way);
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && p.getY() >= home.y - HOLLOW - 2 && p.getY() < home.y + 14 && Math.hypot(p.getX() + 0.5 - home.x, p.getZ() + 0.5 - home.z) < WIDE + 1.5;
    }

    private Vec3 seat() {
        return home.add(0, 3.5, THRONE_Z);
    }

    /** Anybody can sit in it. */
    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        if (Math.abs(off.x) > 2.6 || off.z < THRONE_Z - 2.6 || off.z > THRONE_Z + 1.6 || off.y < 1.5 || off.y > 7.5 || by.isSecondaryUseActive() || !Blows.fair(by)) return false;
        if (act() != Act.WAITS) {
            if (act() != Act.SHOWS) says(by, "come");
            return false;
        }
        // In a moment: put there now, they'd be somewhere else when their other hand's click is heard, and be told off for it.
        sitting = by.getUUID();
        return true;
    }

    private @Nullable UUID sitting;

    /** Somebody sits down in it, if nobody's there and nothing has begun. */
    public boolean sits(ServerLevel level, ServerPlayer by) {
        if (act() != Act.WAITS || !Blows.fair(by)) return false;
        if (!level.getEntitiesOfClass(Seat.class, new net.minecraft.world.phys.AABB(seat(), seat()).inflate(1), s -> s.rider() != null).isEmpty()) return true;
        // Whoever sat here last comes to nothing.
        for (SeatedCast c : level.getEntitiesOfClass(SeatedCast.class, new net.minecraft.world.phys.AABB(seat(), seat()).inflate(2))) c.puffs(level);
        Seat s = Seat.take(level, this, by, seat(), "throne");
        // Looking out over the Court.
        if (s != null) by.forceSetRotation(0, false, 14, false);
        return true;
    }

    static boolean crowned(Player p) {
        return p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(CROWNS) || Relics.worn(p).stream().anyMatch(s -> s.is(CROWNS));
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        if (shards.isEmpty()) for (int[] s : SHARDS) shards.add(Prop.put(level, this, "shard", home.add(s[0], 0, s[1]), 0, 1.5, 5.4));
        fills(level);
        if (tickCount % 5 == 0) rims(level, false);
        for (int k = 0; k < shards.size(); k++) {
            Prop s = shards.get(k);
            // A shard has a little light in it while it's by, and a good deal once it's where a blow would show it.
            double off = s.position().subtract(position()).horizontalDistance();
            if (whole(s) && free > 0 && act() == Act.FOLLOWS && held <= 0 && off < number("light", 5) - 0.6) {
                // The first few ring for them, as one did when it came.
                free--;
                rings(level, s);
            } else if (whole(s)) {
                s.state(act() == Act.WAITS || act() == Act.SHOWS || off > number("hums", 8) ? 0 : off > number("light", 5) - 0.4 ? 3 : 4);
                // It trembles, to be struck.
                if (s.state() == 4 && act() == Act.FOLLOWS && tickCount % 14 == 0) level.playSound(null, s.getX(), s.getY() + 2, s.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 0.6f, 1.4f);
            }
            else if (s.state() == 1) {
                if (--s.until <= 0) s.state(2).until = s.count;
            } else if (--s.until <= 0 && !tired.contains(k)) s.state(0);
        }
        if (act() == Act.WAITS) {
            waits(level);
            return;
        }
        if (act() == Act.SHOWS) {
            shows(level);
            return;
        }
        ServerPlayer p = sitter(level);
        if (p == null) return;
        if (!p.isAlive() || floor(level, p.position()) != floor(level, home)) {
            alone(level);
            return;
        }
        if (act() != Act.TAKES && act() != Act.HAULS && flees(p)) hauls(level, p);
        for (ServerPlayer q : fighters(level)) grounds(level, q);
        if (act() == Act.WAITS || isRemoved()) return;
        if (held > 0) held--;
        if (act() == Act.FOLLOWS) hungry++;
        if (spared > 0) spared--;
        if (reachCd > 0) reachCd--;
        if (act() != Act.HAULS) grows(level, p);
        if (act() == Act.FOLLOWS || act() == Act.REACHES) for (ServerPlayer q : fighters(level)) misses(level, q);
        switch (act()) {
            case FOLLOWS -> follows(level, p);
            case CAUGHT -> {
                boolean enough = left() <= floor() + 0.001f;
                if (since < shown && !(enough && since > 10)) break;
                for (Prop s : shards) if (s.state() == 1) s.until = Math.min(s.until, 6);
                // Whoever struck it is standing beside it. They get a good start.
                spared = 80;
                afresh(level, p);
                if (left() <= least() + 0.001f) changes(level);
                else act(Act.FOLLOWS);
            }
            case REACHES -> reaches(level, p);
            case TAKES -> {
                if (doomed) {
                    if (since == 1) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 90, 0, false, false));
                    if (since >= HOLDS) kills(level, p);
                    break;
                }
                if (since < HOLDS) break;
                afresh(level, p);
                spared = 60;
                dust(level, position().add(0, 1.6, 0), 40, 0.5);
                act(Act.FOLLOWS);
            }
            case CHANGES -> {
                if (since >= CHANGE) act(Act.FOLLOWS);
            }
            case HAULS -> hauling(level, p);
            default -> {}
        }
        shines(level);
        reflects(level);
        nears(level, p);
    }

    private void rings(ServerLevel level, Prop shard) {
        shard.state(1).until = ticks("lit", 80);
        shard.count = ticks("wasted", 100);
        RingingShardBlock.rung(level, shard.blockPosition());
    }

    /** Whether a shard has a ring in it. */
    private static boolean whole(Prop s) {
        return s.state() == 0 || s.state() > 2;
    }

    private @Nullable ServerPlayer sitter(ServerLevel level) {
        ServerPlayer p = sitter == null ? null : level.getServer().getPlayerList().getPlayer(sitter);
        if (p != null && p.level() == level) return p;
        alone(level);
        return null;
    }

    private void waits(ServerLevel level) {
        if (sitting != null) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(sitting);
            sitting = null;
            if (p != null && p.level() == level && p.position().distanceTo(seat()) < 8) sits(level, p);
        }
        if (tickCount % 5 != 0) return;
        for (Seat s : level.getEntitiesOfClass(Seat.class, new net.minecraft.world.phys.AABB(seat(), seat()).inflate(1), s -> s.owner() == this)) {
            ServerPlayer p = s.rider();
            if (p == null) continue;
            if (rises(p, s)) return;
            if (!crowned(p)) continue;
            sitter = p.getUUID();
            for (ServerPlayer q : level.players()) if (q.position().distanceTo(home) < WIDE + 6) join(q);
            act(Act.SHOWS);
            return;
        }
    }

    private boolean rises(ServerPlayer p, Seat s) {
        var keys = p.getLastClientInput();
        // Nobody keeps the throne by sitting still: once it's stood there a while, they're let down.
        boolean over = went > SHOWS + ticks("sitting", 120);
        if (s.sat() < 10 || !over && !keys.jump() && !keys.shift() && !keys.forward()) return false;
        s.drops();
        p.teleportTo(home.x, home.y + 3, home.z + THRONE_Z + 2.6);
        return true;
    }

    private int showing, went;
    private boolean shownOnce, learned;
    /** How many shards will still ring without being struck. */
    private int free;
    /** Whether anybody has rung one themselves. Until they have, it stands a while in reach of each it comes to. */
    private boolean rang;
    private int stands;

    /** It comes up to the throne, is shown by one shard on its way, and stands in the last pool until they get up. */
    private void shows(ServerLevel level) {
        if (since == 1) sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.5f);
        ServerPlayer p = sitter(level);
        if (p == null) return;
        // The shard in the middle rings for nobody, once, and there it is.
        if (showing > 0) {
            if (--showing == 0) dust(level, position().add(0, 1.6, 0), 30, 0.5);
        } else if (!shownOnce && walked > COMES_Z - SHARDS[6][1] + 1) {
            shards.getLast().state(1).until = showing = 70;
            shards.getLast().count = 60;
            shownOnce = true;
            RingingShardBlock.rung(level, shards.getLast().blockPosition());
        }
        if (since > 12 && showing == 0) went++;
        double all = COMES_Z - STANDS_Z, far = Math.min(all, all * went / (SHOWS - 20.0));
        while (walked + STEP < far) {
            walked += STEP;
            Vec3 at = first(walked);
            put(level, at, 180, 2, ticks("stays", 160) + SHOWS);
            setPos(at);
            step(level, at);
        }
        reflects(level);
        // They may get up as soon as they like. It has its own time.
        if (p.getVehicle() instanceof Seat s && since > 20) rises(p, s);
        if (walked + STEP >= all && !(p.getVehicle() instanceof Seat)) begins(level);
    }

    /** Straight up the middle, round the shard that stands there and through the pools. */
    private Vec3 first(double along) {
        double z = COMES_Z - along;
        return home.add(3.2 * Math.exp(-Mth.square((z - SHARDS[6][1]) / 5)), 0, z);
    }

    @Override
    public void begins(ServerLevel level) {
        List<ServerPlayer> all = fighters(level);
        if (sitter == null && !all.isEmpty()) sitter = all.getFirst().getUUID();
        ServerPlayer p = sitter(level);
        if (p == null) return;
        join(p);
        if (act() == Act.WAITS) setPos(first(COMES_Z - FOOT_Z));
        touches = 0;
        free = ticks("free", 1);
        reachCd = 100;
        hungry = showing = 0;
        spared = 120;
        afresh(level, p);
        act(Act.FOLLOWS);
    }

    // ---- Their way, and its ----

    private double head() {
        return way.isEmpty() ? walked : way.getLast().along;
    }

    /** How far behind them it means to be, in blocks: less as it's hurt, and less as time goes by. */
    private double behind() {
        return Math.max(0, Mth.lerp(Mth.clamp((left() - 0.2) / 0.8, 0, 1), number("near", 17), number("far", 25)) - impatient());
    }

    /** On its feet it never comes right up to somebody who's only standing there. */
    private double least(double gap) {
        return form() == 0 ? Math.max(4, gap) : Math.max(0, gap);
    }

    /** How much nearer it comes for having gone so long unseen. */
    private double impatient() {
        return Math.max(0, hungry - ticks("patient", 220)) * number("nearer", 0.02);
    }

    /** Where somebody's feet are. It climbs whatever they have, and goes down into the pools no further than the ash. */
    private Vec3 trodden(ServerPlayer p) {
        return new Vec3(p.getX(), Math.max(home.y, p.getY()), p.getZ());
    }

    /** Whether they're within its reach from there, and it's tall. */
    private static boolean within(ServerPlayer p, Vec3 from, double reach) {
        return p.position().subtract(from).horizontalDistance() < reach && p.getY() > from.y - 1.6 && p.getY() < from.y + 3;
    }

    /** From where it stands straight to where they are. */
    private void afresh(ServerLevel level, ServerPlayer p) {
        for (Step s : way) if (s.print != null && !s.trodden) s.print.discard();
        way.clear();
        walked = 0;
        pace = 0;
        Vec3 from = position(), to = trodden(p);
        double all = from.distanceTo(to);
        way.add(new Step(from, 0));
        for (double d = STEP; d < all; d += STEP) way.add(new Step(from.lerp(to, d / all), d));
        // It lets them get well away before it comes, if they do.
        held = ticks("rest", 200);
    }

    private void grows(ServerLevel level, ServerPlayer p) {
        Vec3 at = trodden(p), last = way.isEmpty() ? position() : way.getLast().at;
        double d = at.distanceTo(last), was = head();
        boolean down = p.onGround() || p.isInWater();
        if (down && d >= STEP) {
            if (d > 6) {
                // They flew, or were thrown: it goes straight to where they've come down.
                for (Step s : way) if (s.print != null && !s.trodden) s.print.discard();
                way.clear();
                Vec3 from = position();
                double all = from.distanceTo(at), begins = Math.max(0, all - 8);
                walked = 0;
                for (double k = begins; k < all; k += STEP) way.add(new Step(from.lerp(at, all < 0.1 ? 0 : k / all), k - begins));
                was = head();
            } else {
                Step s = new Step(at, head() + d);
                for (int k = 0; k < way.size(); k++) {
                    Step o = way.get(k);
                    // Where it hasn't been yet, and not only the last few they took.
                    if (o.along < walked + 2.5 || s.along - o.along < 5 || o.at.distanceToSqr(at) > 0.95 * 0.95) continue;
                    crosses(level, k);
                    s.along = o.along + d;
                    was = s.along;
                    break;
                }
                left = !left;
                float yaw = Zone.yaw(at.subtract(last));
                if (!in(at)) s.print = put(level, at.add(Vec3.directionFromRotation(0, yaw + (left ? -90 : 90)).scale(0.16)), yaw, left ? 0 : 1, 100000);
                way.add(s);
            }
        }
        pace = Mth.lerp(0.12, pace, Math.min(0.5, Math.max(0, head() - was)));
    }

    /** They've crossed the way they went, and it'll take the newer one: the loop between is gone. */
    private void crosses(ServerLevel level, int k) {
        for (int n = way.size() - 1; n > k; n--) {
            Prop p = way.remove(n).print;
            if (p == null) continue;
            p.state(8);
            p.until = 16;
        }
        Vec3 at = way.get(k).at;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.2f, 0.6f);
    }

    private Vec3 along(double at) {
        Step was = null;
        for (Step s : way) {
            if (s.along >= at) return was == null ? s.at : was.at.lerp(s.at, (at - was.along) / Math.max(0.01, s.along - was.along));
            was = s;
        }
        return was == null ? position() : was.at;
    }

    /** Whether there's a shard here that would show it at a blow. */
    private boolean ready() {
        for (Prop s : shards) if (s.state() == 4) return true;
        return false;
    }

    private void follows(ServerLevel level, ServerPlayer p) {
        if (left() <= least() + 0.001f) {
            changes(level);
            return;
        }
        double gap = head() - walked, means = least(behind());
        if (!rang && free <= 0 && ready()) {
            if (++stands < ticks("stands", 120)) return;
        } else stands = 0;
        if (held > 0 && gap < number("lead", 14)) return;
        held = 0;
        double by = gap > means ? Math.max(pace * 1.25, 0.3) : pace > 0.04 ? pace * 0.8 : gap > least(6 - impatient()) ? 0.2 : 0;
        // It doesn't stand about where it can be seen, and once it's on its hands it doesn't wait for anybody.
        if (by == 0 && (in(position()) || in(along(walked + 0.6)))) by = 0.16;
        if (by == 0 && form() > 0) by = number("creeps", 0.07);
        moves(level, by, true);
        if (spared <= 0 && within(p, position(), 1.1)) {
            takes(level, p, 1);
            return;
        }
        if (form() > 0 && reachCd <= 0 && gap > 18) {
            reaches = along(walked + 9);
            hands = Prop.put(level, this, "hands", reaches, Zone.yaw(reaches.subtract(position())), Prop.NOTHING, Prop.NOTHING);
            level.playSound(null, reaches.x, reaches.y, reaches.z, SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4f, 0.5f);
            act(Act.REACHES);
        }
    }

    /** Who it follows, and how near it is to them, out of a hundred. */
    private static final EntityDataAccessor<Integer> WHOM = SynchedEntityData.defineId(Watcher.class, EntityDataSerializers.INT), NEAR = SynchedEntityData.defineId(Watcher.class, EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WHOM, 0).define(NEAR, 0);
    }

    public float near(Player p) {
        return entityData.get(WHOM) == p.getId() ? entityData.get(NEAR) / 100f : 0;
    }

    /** It's nearly on them. The light goes at the edges of what they see, and its breath is behind them. */
    private void nears(ServerLevel level, ServerPlayer p) {
        double gap = head() - walked, near = act() == Act.TAKES ? 1 : act() != Act.FOLLOWS || held > 0 ? 0 : Mth.clamp((10 - gap) / 7, 0, 1);
        entityData.set(WHOM, p.getId());
        entityData.set(NEAR, (int) (near * 100));
        if (near > 0.3 && act() == Act.FOLLOWS && tickCount % 24 == 0) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.SCULK_CATALYST_BLOOM, net.minecraft.sounds.SoundSource.HOSTILE, 1.2f, 0.5f);
    }

    /** So much further along, treading in every step of theirs that it comes to. */
    private void moves(ServerLevel level, double by, boolean crumbles) {
        walked = Math.min(head(), walked + by);
        Vec3 to = along(walked);
        if (to.distanceToSqr(position()) > 1.0E-4) turn(Zone.yaw(to.subtract(position())));
        setPos(to);
        for (Iterator<Step> all = way.iterator(); all.hasNext(); ) {
            Step s = all.next();
            if (s.along > walked) break;
            if (!s.trodden) {
                s.trodden = true;
                if (s.print != null) {
                    s.print.state(form() == 0 ? s.print.state() + 2 : s.print.state() + 4);
                    s.print.until = ticks("stays", 160);
                }
                step(level, s.at);
                if (crumbles && form() > 0) crumbles(s.at);
            }
            if (walked - s.along > 3) all.remove();
        }
    }

    /** Its hands come down first, a long way on, and then the rest of it's there. */
    private void reaches(ServerLevel level, ServerPlayer p) {
        if (since < REACH) return;
        if (since == REACH && reaches != null) {
            moves(level, 9, true);
            level.playSound(null, reaches.x, reaches.y, reaches.z, SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 0.5f);
            dust(level, reaches, 24, 1);
            if (within(p, reaches, 2)) {
                takes(level, p, 1);
                return;
            }
        }
        if (since < REACH + 16) return;
        lets();
        reachCd = ticks("reach_rest", 170) + random.nextInt(80);
        act(Act.FOLLOWS);
    }

    private void lets() {
        if (hands != null) hands.discard();
        hands = null;
        reaches = null;
    }

    /** A few plain words, where there's nothing else that would say it. */
    private static void says(ServerPlayer p, String what) {
        p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.watcher." + what));
    }

    /** It has a hand on the crown, and that costs so many touches. */
    private void takes(ServerLevel level, ServerPlayer p, int many) {
        lets();
        act(Act.TAKES);
        touches += many;
        hungry = 0;
        Vec3 at = p.position(), out = at.subtract(position()).multiply(1, 0, 1);
        casts(level, at);
        lessens(p, many);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.4f);
        dust(level, at.add(0, 1, 0), 40, 0.5);
        // For as long as it takes it's there to be seen, and struck.
        had = left();
        Vec3 off = out.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : out.normalize();
        setPos(at.x - off.x * 1.5, Math.max(home.y, at.y), at.z - off.z * 1.5);
        turn(Zone.yaw(off));
        if (!doomed) Blows.push(p, off, 0.6, 0.2);
        spared = HOLDS + 60;
    }

    /** Whether it has the last of their hearts. */
    private boolean doomed;

    /** They stay gone until it's killed, or they are, or they've left the floor (see {@link #register}). */
    private void lessens(ServerPlayer p, int many) {
        var most = p.getAttribute(Attributes.MAX_HEALTH);
        if (most == null) return;
        AttributeModifier was = most.getModifier(LESS);
        most.addOrReplacePermanentModifier(new AttributeModifier(LESS, (was == null ? 0 : was.amount()) - 2 * number("takes", 2) * many, AttributeModifier.Operation.ADD_VALUE));
        // The game leaves everybody half a heart, whatever is taken off.
        doomed = p.getMaxHealth() <= 1;
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    /** They have back all that it took. */
    private static void mended(Player p) {
        var most = p.getAttribute(Attributes.MAX_HEALTH);
        if (most != null) most.removeModifier(LESS);
    }

    /** How they stood, in ash. */
    private void casts(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at.x, home.y, at.z);
        BlockState cast = AbyssBlocks.ASH_CAST.get().defaultBlockState();
        if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir() || level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) return;
        for (ServerPlayer q : level.players()) if (q.getBoundingBox().inflate(0.1).intersects(new net.minecraft.world.phys.AABB(p)) && q.getUUID().equals(sitter)) q.teleportTo(q.getX() + (random.nextBoolean() ? 1.1 : -1.1), q.getY(), q.getZ());
        level.setBlock(p, cast, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        level.setBlock(p.above(), cast.setValue(darktorch.abyss.AshCastBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        casts.add(p);
    }

    private void kills(ServerLevel level, ServerPlayer p) {
        p.hurtServer(level, damageSources().source(TAKEN, this), Float.MAX_VALUE);
        if (p.isAlive()) {
            // Something of theirs died for them. That's as good as dying.
            mended(p);
            p.teleportTo(home.x, home.y + 0.1, home.z + COMES_Z);
            p.fallDistance = 0;
        }
        for (ServerPlayer q : fighters(level)) leave(q);
        // It goes back to where it waits, and they may sit again when they like.
        alone(level);
    }

    // ---- Whoever runs ----

    /** Which floor of the Abyss a place is on. Anywhere else is all one. */
    private static int floor(Level level, Vec3 at) {
        return level.dimension() == Abyss.LEVEL ? Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) : -1;
    }

    /** Whether they've gone over the edge of the Court, or up out of it. */
    private boolean flees(ServerPlayer p) {
        double out = Math.hypot(p.getX() - home.x, p.getZ() - home.z);
        return out > WIDE + 3 || out > WIDE && p.getY() < home.y - 2.6 || p.getY() > home.y + 15;
    }

    /** It's beside them at once, wherever they've got to, and brings them back. */
    private void hauls(ServerLevel level, ServerPlayer p) {
        lets();
        Vec3 out = p.position().subtract(home).multiply(1, 0, 1), back = safe(level, home.add(out.lengthSqr() < 0.01 ? Vec3.ZERO : out.normalize().scale(Math.min(out.length(), WIDE - 5))));
        act(Act.HAULS);
        // If they've got somewhere that's hardly there yet, it can't go to them, and only has them back.
        if (level.isPositionEntityTicking(p.blockPosition())) {
            haul = Seat.take(level, this, p, p.position().add(0, -0.6, 0), "hauled");
            // The game would tell them how to get off.
            p.sendOverlayMessage(net.minecraft.network.chat.Component.empty());
            if (haul != null) haul.fly(back.add(0, -0.6, 0), HAUL, 3);
            holds(p.position(), back);
        }
        dust(level, position().add(0, 1.6, 0), 60, 0.6);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 2, 0.4f);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.HOSTILE, 2, 0.4f);
        hauled = back;
    }

    private Vec3 hauled = Vec3.ZERO;

    /** Between them and where it's taking them, with its hand on the crown. */
    private void holds(Vec3 them, Vec3 back) {
        Vec3 in = back.subtract(them).multiply(1, 0, 1);
        in = in.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : in.normalize();
        setPos(them.add(in.scale(1.5)));
        turn(Zone.yaw(in.scale(-1)));
    }

    private void hauling(ServerLevel level, ServerPlayer p) {
        if (haul != null && !haul.isRemoved() && haul.flying() && since < HAUL * 2) {
            holds(p.position(), hauled);
            dust(level, p.position(), 6, 0.3);
            return;
        }
        if (haul != null) haul.drops();
        haul = null;
        p.teleportTo(hauled.x, hauled.y, hauled.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        // From between them and the edge, so that they're thrown back in.
        Vec3 out = hauled.subtract(home).multiply(1, 0, 1);
        if (out.lengthSqr() > 0.01) setPos(hauled.add(out.normalize().scale(1.5)));
        takes(level, p, ticks("fled", 2));
    }

    /** A blow at it where it can't be seen goes through it, and they're told as much. */
    private void misses(ServerLevel level, ServerPlayer q) {
        if (!q.isSwinging()) swings.remove(q.getUUID());
        else if (swings.add(q.getUUID()) && tickCount - rungAt >= 10 && spared < 30) goesThrough(level, q);
    }

    /** Whoever's arm is in the middle of a blow, so that each is counted once. */
    private final Set<UUID> swings = new HashSet<>();

    private void goesThrough(ServerLevel level, ServerPlayer q) {
        Vec3 to = position().add(0, 1.6, 0).subtract(q.getEyePosition());
        if (to.length() > 4 || to.normalize().dot(q.getLookAngle().multiply(1, 0.4, 1).normalize()) < 0.6) return;
        dust(level, position().add(0, 1.4, 0), 12, 0.3);
        level.playSound(null, getX(), getY() + 1.4, getZ(), SoundEvents.SAND_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 0.6f);
        says(q, "none");
    }

    private int rungAt = -100;

    static void register(IEventBus bus) {
        // What it took comes back to whoever leaves its floor.
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 7) return;
            var most = p.getAttribute(Attributes.MAX_HEALTH);
            if (most == null || !most.hasModifier(LESS)) return;
            boolean there = p.level().dimension() == Abyss.LEVEL ? floor(p.level(), p.position()) == AbyssMap.KETER : Arena.ABOUT.stream().anyMatch(f -> f instanceof Watcher && !f.isRemoved() && f.level() == p.level());
            if (!there) mended(p);
        });
        // The great shards ring too, anywhere on the floor, as if under ash.
        bus.addListener((PlayerInteractEvent.LeftClickBlock e) -> {
            if (e.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !(e.getEntity() instanceof ServerPlayer p) || p.level().dimension() != Abyss.LEVEL || floor(p.level(), p.position()) != AbyssMap.KETER) return;
            BlockState s = p.level().getBlockState(e.getPos());
            if (s.is(AbyssBlocks.HALO_STONE.get()) || s.is(AbyssBlocks.INSCRIBED_HALO_STONE.get())) p.level().playSound(null, e.getPos(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 2, 0.6f);
        });
    }

    // ---- What shows it ----

    /** A hand on a shard rings it as well as a blow does, whatever's in the hand. */
    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        return what.kind().equals("shard") && held == 0 && rung(level, what, by);
    }

    /** Somebody has rung a shard, by hand or with an arrow. They ring whether or not it's here. */
    private boolean rung(ServerLevel level, Prop what, ServerPlayer p) {
        if (!Blows.fair(p)) return false;
        if (!whole(what)) {
            level.playSound(null, what.getX(), what.getY() + 1, what.getZ(), SoundEvents.STONE_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 0.6f);
            return false;
        }
        if (act() != Act.WAITS && act() != Act.SHOWS) {
            join(p);
            free = 0;
            rang = true;
        }
        rungAt = tickCount;
        rings(level, what);
        return true;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (what.kind().equals("shard")) return source.getEntity() instanceof ServerPlayer p && rung(level, what, p);
        if (what != image || image == null) return false;
        through = true;
        boolean took = hurtServer(level, source, damage);
        through = false;
        if (took && struckIn < 0) {
            struckIn = pool(position());
            hungry = 0;
        }
        // It has given all it will here.
        if (took && left() <= floor() + 0.001f) {
            pooled = true;
            struckIn = -1;
            dust(level, position(), 40, 0.7);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.6f);
        }
        return took;
    }

    /** It has been shown by one thing, and that won't do it again until two others have. */
    private void tires(int what) {
        tired.remove((Integer) what);
        tired.add(what);
        while (tired.size() > 2) tired.removeFirst();
    }

    /** Whether it's anywhere a shard's light falls. */
    private void shines(ServerLevel level) {
        if (act() != Act.FOLLOWS && act() != Act.REACHES) return;
        for (Prop s : shards) {
            if (s.state() != 1 || s.position().subtract(position()).horizontalDistance() > number("light", 5)) continue;
            lets();
            shown = s.until;
            s.count = ticks("rung", 160);
            // The first time, long enough to turn round and see what's been done.
            if (!learned) shown = s.until = shown + ticks("first_lit", 70);
            learned = true;
            tires(shards.indexOf(s));
            pooled = false;
            dust(level, position().add(0, 1.6, 0), 50, 0.6);
            hungry = 0;
            had = left();
            act(Act.CAUGHT);
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.7f);
            return;
        }
    }

    private boolean in(Vec3 at) {
        return pool(at) >= 0;
    }

    private int pool(Vec3 at) {
        if (at.y > home.y + 1) return -1;
        for (int k = 0; k < POOLS.length; k++) if (Math.hypot(at.x - home.x - POOLS[k][0], at.z - home.z - POOLS[k][1]) < POOL) return k;
        return -1;
    }

    private void reflects(ServerLevel level) {
        int in = pool(position());
        if (struckIn >= 0 && in != struckIn) {
            pooled = true;
            struckIn = -1;
        }
        if (in >= 0 && image == null) had = left();
        boolean shows = in >= 0 && act() != Act.CAUGHT && act() != Act.CHANGES && act() != Act.HAULS && (!pooled || struckIn == in);
        if (!shows) {
            if (image != null) image.discard();
            image = null;
            return;
        }
        if (image == null) image = Prop.put(level, this, "image", position().add(0, -0.3, 0), getYRot(), 4.4, 0.5);
        image.setPos(position().add(0, -0.3, 0));
        image.setYRot(getYRot());
        image.state(form() == 1 ? 1 : 0);
    }

    /** It has no name until it has been seen. */
    @Override
    protected boolean bars() {
        return act() != Act.SHOWS || shownOnce;
    }

    /** Whether it's there to be seen, and struck. */
    public boolean seen() {
        return showing > 0 || act() == Act.CAUGHT || act() == Act.TAKES || act() == Act.CHANGES || act() == Act.HAULS || deathTime > 0;
    }

    @Override
    public boolean isPickable() {
        return (act() == Act.CAUGHT || act() == Act.TAKES || showing > 0) && super.isPickable();
    }

    /** It's thin and tall, and a blow that looks as if it should land does. */
    @Override
    public float getPickRadius() {
        return 0.9f;
    }

    @Override
    protected double counts(DamageSource source) {
        // It's over in a moment, so a blow on what a pool shows is worth two.
        return through ? 2 : act() == Act.CAUGHT || act() == Act.TAKES || showing > 0 ? 1 : 0;
    }

    @Override
    protected double burst() {
        return number("burst", 0.1);
    }

    @Override
    protected float floor() {
        return Math.max(least(), had - (float) (act() == Act.TAKES ? number("touched", 0.04) : number("each", 0.1)));
    }

    /** Where this form of it ends. */
    private float least() {
        return form() == 0 ? 0.65f : 0;
    }

    // ---- Its other form ----

    private void changes(ServerLevel level) {
        lets();
        form(1);
        reachCd = 60;
        act(Act.CHANGES);
    }

    /** Whether a cast is one of somebody still here, with nothing in it. */
    public static boolean empty(Level level, BlockPos foot) {
        for (Fight<?> f : Arena.ABOUT) if (f instanceof Watcher w && w.level() == level && w.casts.contains(foot)) return true;
        return false;
    }

    /** A cast of somebody comes to nothing at a blow, and there's nothing in it. */
    @Override
    protected void hitsGround(ServerLevel level, ServerPlayer by, BlockPos p) {
        BlockPos foot = casts.contains(p) ? p : casts.contains(p.below()) ? p.below() : null;
        if (foot == null) return;
        casts.remove(foot);
        puffs(level, foot);
    }

    private void puffs(ServerLevel level, BlockPos p) {
        for (int k = 1; k >= 0; k--) if (level.getBlockState(p.above(k)).is(AbyssBlocks.ASH_CAST.get())) {
            level.setBlock(p.above(k), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            dust(level, Vec3.atBottomCenterOf(p.above(k)), 12, 0.3);
        }
    }

    // ---- The ash ----

    private void crumbles(Vec3 at) {
        if (at.y > home.y + 0.1 || holes.size() + falls.size() > 380) return;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            BlockPos p = BlockPos.containing(at.x + x, home.y - 1, at.z + z);
            if (Math.hypot(p.getX() + 0.5 - at.x, p.getZ() + 0.5 - at.z) < 1.05 && level().getBlockState(p).is(AbyssBlocks.PACKED_ASH.get()) && !near(p)) falls.putIfAbsent(p, tickCount + ticks("gives_way", 60));
        }
    }

    /** What stays: round a shard and a pool, under a cast, and up the middle where it came in and will go back. */
    private boolean near(BlockPos p) {
        for (int[] s : SHARDS) if (Math.hypot(p.getX() + 0.5 - home.x - s[0], p.getZ() + 0.5 - home.z - s[1]) < 3) return true;
        for (int[] s : POOLS) if (Math.hypot(p.getX() + 0.5 - home.x - s[0], p.getZ() + 0.5 - home.z - s[1]) < POOL + 1.5) return true;
        if (Math.abs(p.getX() + 0.5 - home.x) < 1.6) return true;
        return casts.contains(p.above());
    }

    private void fills(ServerLevel level) {
        for (var all = falls.entrySet().iterator(); all.hasNext(); ) {
            var e = all.next();
            if (e.getValue() > tickCount) {
                if (e.getValue() - tickCount <= 30 && (e.getValue() - tickCount) % 6 == 0) dust(level, Vec3.atCenterOf(e.getKey()).add(0, 0.6, 0), 3, 0.3);
                continue;
            }
            all.remove();
            BlockPos p = e.getKey();
            if (holes.containsKey(p)) continue;
            was.put(p, level.getBlockState(p));
            holes.put(p, tickCount + ticks("fills", 600));
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, was.get(p)), p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0);
            if (random.nextInt(4) == 0) level.playSound(null, p, SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1, 0.6f);
        }
        for (var all = holes.entrySet().iterator(); all.hasNext(); ) {
            var e = all.next();
            if (e.getValue() > tickCount) continue;
            level.setBlock(e.getKey(), was.remove(e.getKey()), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            all.remove();
        }
    }

    /** The pools have a rim, and nobody in the Court should be held up by it. */
    private void rims(ServerLevel level, boolean over) {
        for (ServerPlayer p : level.players()) {
            var step = p.getAttribute(Attributes.STEP_HEIGHT);
            if (step == null) continue;
            boolean here = !over && Math.hypot(p.getX() - home.x, p.getZ() - home.z) < WIDE && Math.abs(p.getY() - home.y) < 6;
            if (here && !step.hasModifier(LESS)) step.addTransientModifier(new AttributeModifier(LESS, 0.5, AttributeModifier.Operation.ADD_VALUE));
            else if (!here && step.hasModifier(LESS)) step.removeModifier(LESS);
        }
    }

    /** Nobody flies here, and whoever goes through the ash is given back by it, at a price. */
    private void grounds(ServerLevel level, ServerPlayer p) {
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.isPassenger() && !(p.getVehicle() instanceof Seat)) p.stopRiding();
        if (p.getAbilities().flying && !p.isCreative()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        if (p.getY() > home.y - 2.6 || Math.hypot(p.getX() - home.x, p.getZ() - home.z) > WIDE) return;
        Vec3 back = safe(level, p.position());
        p.teleportTo(back.x, back.y, back.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        if (!p.getUUID().equals(sitter)) hit(level, p, number("fallen", 2), false);
        else if (act() != Act.TAKES) takes(level, p, 1);
    }

    /** The nearest ground there still is to a place, with room to stand on it. */
    private Vec3 safe(ServerLevel level, Vec3 near) {
        Vec3 best = home.add(0, 0, FOOT_Z);
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            BlockPos p = BlockPos.containing(near.x + x, home.y - 1, near.z + z);
            Vec3 at = Vec3.atBottomCenterOf(p.above());
            if (Math.hypot(at.x - home.x, at.z - home.z) > WIDE - 2 || falls.containsKey(p) || level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getBlockState(p.above()).isAir() || !level.getBlockState(p.above(2)).isAir()) continue;
            if (at.subtract(near).horizontalDistanceSqr() < best.subtract(near).horizontalDistanceSqr()) best = at;
        }
        return best;
    }

    // ---- Small things ----

    /** @param what 0 and 1 are theirs, left and right; two more is its foot, and four more its hand; 8 is one that's going */
    private Prop put(ServerLevel level, Vec3 at, float yaw, int what, int stays) {
        Prop p = Prop.put(level, this, "print", at, yaw, Prop.NOTHING, Prop.NOTHING).state(what);
        p.until = stays;
        prints.add(p);
        return p;
    }

    private final List<Prop> prints = new ArrayList<>();

    private void step(ServerLevel level, Vec3 at) {
        dust(level, at, 2, 0.15);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SAND_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.7f, 0.6f);
        prints.removeIf(p -> p.isRemoved());
    }

    private void dust(ServerLevel level, Vec3 at, int many, double wide) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, AbyssBlocks.PACKED_ASH.get().defaultBlockState()), at.x, at.y + 0.15, at.z, many, wide, 0.1, wide, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        setInvisible(!seen());
        for (Prop p : prints) if (p.until < 100000 && --p.until <= 0) p.discard();
    }

    /** Everything as it was, and what it took given back. */
    private void clears(ServerLevel level) {
        lets();
        falls.clear();
        was.forEach((p, s) -> level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        was.clear();
        holes.clear();
        for (BlockPos p : casts) puffs(level, p);
        casts.clear();
        prints.forEach(Prop::discard);
        prints.clear();
        way.clear();
        if (image != null) image.discard();
        image = null;
        if (haul != null) haul.drops();
        haul = null;
    }

    @Override
    protected void alone(ServerLevel level) {
        clears(level);
        sitter = sitting = null;
        entityData.set(NEAR, 0);
        walked = touches = held = spared = hungry = showing = went = 0;
        shownOnce = learned = rang = pooled = doomed = false;
        stands = 0;
        struckIn = -1;
        had = 1;
        tired.clear();
        super.alone(level);
    }

    @Override
    protected void gone(ServerLevel level) {
        ServerPlayer p = sitter(level);
        Vec3 at = p == null ? position() : p.position();
        level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.4, at.z, new ItemStack(AbyssBlocks.OBOL.get(), ticks("obols", 6))));
        // Nothing yet but what's put in its table.
        spills(level, "watcher", at.add(0, 0.4, 0), 1);
        if (p != null) {
            SeatedCast.put(level, seat().add(0, 0.5, 0), p);
            // So that they look round and see who's there.
            level.sendParticles(ParticleTypes.END_ROD, seat().x, seat().y + 1, seat().z, 40, 0.5, 0.8, 0.5, 0.03);
            level.playSound(null, seat().x, seat().y + 1, seat().z, SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.HOSTILE, 4, 0.4f);
        }
        dust(level, position().add(0, 1.6, 0), 120, 0.8);
        clears(level);
    }

    /** What it took goes back to everybody who's here. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) for (ServerPlayer p : level.players()) if (home != null && p.position().distanceTo(home) < WIDE + 24) mended(p);
    }

    @Override
    protected int dying() {
        return 80;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && home != null) {
            clears(level);
            rims(level, true);
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    public int touches() {
        return touches;
    }

    /** How many blocks behind them it is. */
    public double gap() {
        return head() - walked;
    }

    public List<Prop> shards() {
        return shards;
    }

    public @Nullable Prop image() {
        return image;
    }

    public int holes() {
        return holes.size();
    }

    @Override
    public void does(String what) {
        if (!(level() instanceof ServerLevel level)) return;
        switch (what) {
            case "CRAWLS" -> form(1);
            case "SHOWS" -> {
                alone(level);
                act(Act.WAITS);
                walked = 0;
                level.players().stream().filter(p -> Blows.fair(p) && crowned(p) && p.position().distanceTo(home) < WIDE).findFirst().ifPresent(p -> sits(level, p));
            }
            case "TAKES" -> {
                ServerPlayer p = sitter(level);
                if (p != null) takes(level, p, 1);
            }
            case "REACHES" -> reachCd = 0;
            case "TAUGHT" -> {
                free = 0;
                rang = true;
            }
            case "CAUGHT" -> {
                shown = 60;
                had = left();
                act(Act.CAUGHT);
            }
            default -> super.does(what);
        }
    }
}
