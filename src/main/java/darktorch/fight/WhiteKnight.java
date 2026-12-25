package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.Reefs;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Knight of the White Moon (yesod-fights.md section 3): a joust, counted in falls. He holds a bridge nine lanes wide while the Moon is full.
 * Every lane his horse runs is cracked behind it, and will bear a nag but not him; ride the one on his right, and his bare side can be struck.
 */
public class WhiteKnight extends Fight<WhiteKnight.Act> {
    /** LEFT, ACROSS and RAISED are the rest of a course, once he has shown what he'll do with his lance. */
    public enum Act { SITS, SALUTES, GOES, WAITS, RUNS, LEFT, ACROSS, RAISED, STRUCK, FOUL, FALLS, BOWS, LEAVES }

    public static final int LANES = 9, HALF = 48, SALUTE = 48, LOWERS = 19, HIT = 26, VOID = 100, FALL = 110, BOW = 60, LEAVE = 120;
    /** How far into a course he shows his lance, when they're 32 apart. */
    public static final int BANNER = 32;
    private static final double BAY = 2;
    /** How long the losers' eyes see things as they are: one whole Moon. */
    private static final int SANE = Moon.CYCLE;

    private @Nullable UUID challenger;
    private @Nullable Nag nag;
    private @Nullable Prop spare;
    private final boolean[] cracked = new boolean[LANES + 1];
    /** Which end he runs from: 1 for the far one. */
    private int end = 1;
    private double gone;
    private int lane = 1, course, touches, falls, fouls, ready, footed, away, inARow;
    private boolean across, broken, decided, forgot, down;

    public WhiteKnight(EntityType<? extends WhiteKnight> type, Level level) {
        super(type, level, "white_knight", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    // ---- The bridge ----

    private static final Arena BRIDGE = bridge();

    private static Arena bridge() {
        Arena a = new Arena();
        Block firm = AbyssBlocks.VIOLET_ROCK.get(), wall = AbyssBlocks.WHITEWASH.get();
        a.box(-10, 0, -HALF, 9, 9, HALF - 1, Blocks.AIR);
        for (int side : new int[] {-1, 1}) for (int x = -13; x <= 12; x++) for (int k = 0; k < 13; k++) {
            int z = side < 0 ? -HALF - 1 - k : HALF + k;
            double out = Math.hypot(Math.max(0, Math.abs(x + 0.5) - 8), Math.max(0, k - 7));
            if (out > 5.4) continue;
            for (int y = 0; y < 8; y++) a.set(x, y, z, Blocks.AIR);
            for (int y = 1; y <= 5 - (int) (out * 0.9); y++) a.set(x, -y, z, firm);
        }
        for (int z = -HALF; z < HALF; z++) {
            for (int x = -9; x <= 8; x++) a.set(x, -1, z, sound((x + 9) / 2 + 1));
            // Arches of 16, each springing from a pier.
            int from = Math.floorMod(z + HALF, 16), up = (int) Math.round(6 * (1 - Math.sin(Math.PI * (from + 0.5) / 16)));
            for (int x = -10; x <= 9; x++) for (int y = 2; y <= 2 + up; y++) if (y == 2 + up || y == 2 || x == -10 || x == 9) a.set(x, -y, z, wall);
            for (int x : new int[] {-10, 9}) {
                a.set(x, -1, z, wall);
                if (from < 2 || from > 13) a.set(x, 0, z, wall);
                else a.set(x, 0, z, AbyssBlocks.MOON_SALT.get());
            }
        }
        // A banner at each third, and the terms on the first.
        for (int z : new int[] {-HALF, -HALF / 3, HALF / 3 - 1, HALF - 1}) for (int x : new int[] {-10, 9}) {
            for (int y = 1; y < 6; y++) a.set(x, y, z, Blocks.IRON_BARS);
            int in = x < 0 ? 1 : -1;
            for (int y = 3; y < 6; y++) a.set(x + in, y, z, y == 4 ? Blocks.WOOL.white() : Blocks.WOOL.blue());
        }
        return a;
    }

    private static Block sound(int lane) {
        return lane % 2 == 1 ? FightMobs.FIRM_MOONSTONE.get() : AbyssBlocks.POLISHED_VIOLET_ROCK.get();
    }

    @Override
    public Arena arena() {
        return BRIDGE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && BRIDGE.has(p.subtract(BlockPos.containing(home)));
    }

    /** The middle of a lane, 1 to 9 from the west. */
    public double lane(int k) {
        return home.x - 0.5 + BAY * (k - 5);
    }

    private int laneAt(double x) {
        return Math.clamp((int) Math.floor((x - home.x + 0.5) / BAY + 5.5), 1, LANES);
    }

    /** Whoever gets here while the Moon's right, and hasn't been here already this Moon. */
    static @Nullable Vec3 place(ServerLevel level, AbyssMap.Island i) {
        long now = Yesod.time(level);
        if (Moon.phase(now) != Moon.FULL || Lairs.Ledger.of(level).get("white_knight/" + Long.toHexString(i.hash()) + "#moon") > now) return null;
        double z = i.z() + i.r() * 0.7 + HALF + 8;
        // Only where there's room for it.
        if (Reefs.crowded(AbyssLight.map(level), AbyssMap.YESOD, i.x() - darktorch.abyss.Slabs.realX(AbyssMap.YESOD, 0), z - darktorch.abyss.Slabs.realZ(AbyssMap.YESOD, 0), 14, HALF + 8, i.y() - 4, i.y() + 12, i.hash()) > 0) return null;
        return new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(z) + 0.5);
    }

    private boolean moonlit(ServerLevel level) {
        // One that somebody put there themselves doesn't mind the Moon.
        return shouldBeSaved() || level.dimension() != Abyss.LEVEL || Moon.phase(Yesod.time(level)) == Moon.FULL;
    }

    // ---- Where a loser wakes ----

    private static String slept(UUID who) {
        return "white_knight/slept/" + who;
    }

    /** Somebody has lain down there. */
    public static void slept(ServerPlayer p, BlockPos cot) {
        Lairs.Ledger.of(p.level()).gone(slept(p.getUUID()), cot.asLong());
    }

    /** Whether somebody sees what's there, and not what a book would have there. */
    public static boolean sane(Player p) {
        return p.hasEffect(FightMobs.SANE);
    }

    // ---- What it says of itself ----

    @Override
    protected String song() {
        return "white_knight";
    }

    @Override
    protected int music() {
        return act() == Act.FALLS || act() == Act.BOWS || act() == Act.LEAVES ? darktorch.music.MusicDirector.SILENT : course < 3 ? 1 : 2;
    }

    @Override
    protected double leash() {
        return HALF + 40;
    }

    @Override
    protected float shown() {
        return left() * (3 - touches) / 3f;
    }

    public int touches() {
        return touches;
    }

    public int falls() {
        return falls;
    }

    public int fouls() {
        return fouls;
    }

    /** Which lane he's in. */
    public int lane() {
        return lane;
    }

    /** Which course this is, from 1. */
    public int course() {
        return course;
    }

    public boolean isCracked(int lane) {
        return cracked[lane];
    }

    public @Nullable Nag nag() {
        return nag;
    }

    /** The one he's riding against, and nobody else. */
    @Override
    public void join(Player p) {
        if (p.getUUID().equals(challenger)) super.join(p);
    }

    private @Nullable ServerPlayer foe() {
        return challenger != null && level() instanceof ServerLevel l && l.getPlayerByUUID(challenger) instanceof ServerPlayer p && Blows.fair(p) && Math.abs(p.getZ() - home.z) < leash() && Math.abs(p.getX() - home.x) < 40 ? p : null;
    }

    private void tell(@Nullable ServerPlayer p, String what, Object... with) {
        if (p != null) p.sendOverlayMessage(Component.translatable("message.darktorch.white_knight." + what, with));
    }

    // ---- What it takes ----

    private boolean riding() {
        return switch (act()) {
            case RUNS, LEFT, ACROSS, RAISED, STRUCK -> true;
            default -> false;
        };
    }

    @Override
    protected double counts(DamageSource source) {
        // In a course a touch is a touch, and it's no matter how hard. He can be killed out of one.
        if (!(source.getEntity() instanceof ServerPlayer p) || !p.getUUID().equals(challenger) || riding()) return 0;
        return act() == Act.FALLS || act() == Act.BOWS || act() == Act.LEAVES ? 0 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (riding() && !broken && source.getDirectEntity() instanceof Projectile && source.getEntity() instanceof ServerPlayer p && p.getUUID().equals(challenger)) {
            foul(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        // A young man in pasteboard. He never rides against that one again.
        if (source.getEntity() instanceof ServerPlayer p) Lairs.Ledger.of(level).gone("white_knight/killed/" + p.getUUID(), 1);
        if (nag != null) nag.drops();
        rests(level);
    }

    /** Not again until the next full Moon. */
    private void rests(ServerLevel level) {
        if (level.dimension() == Abyss.LEVEL) remember(level, "moon", Yesod.time(level) + Moon.left(Yesod.time(level)) + 1);
    }

    @Override
    protected void alone(ServerLevel level) {
        if (act() != Act.LEAVES && act() != Act.FALLS && act() != Act.BOWS) act(Act.LEAVES);
    }

    // ---- Its things ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        if (what == spare) {
            if (!by.getInventory().hasAnyMatching(s -> s.has(net.minecraft.core.component.DataComponents.KINETIC_WEAPON))) by.getInventory().placeItemBackInInventory(new ItemStack(Items.IRON_SPEAR), net.minecraft.util.Prediction.SERVER_ONLY);
            spare.discard();
            return true;
        }
        if (what != nag) return true;
        if (Lairs.Ledger.of(level).get("white_knight/killed/" + by.getUUID()) != 0) {
            tell(by, "killed");
            return true;
        }
        challenge(level, by);
        return true;
    }

    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        if (!level.getBlockState(p).is(Blocks.WOOL.white()) && !level.getBlockState(p).is(Blocks.WOOL.blue())) return false;
        terms(by);
        return true;
    }

    private static void terms(ServerPlayer p) {
        for (int k = 1; k <= 4; k++) p.sendSystemMessage(Component.translatable("message.darktorch.white_knight.terms" + k).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    /** Somebody's up on the nag: the first of them has accepted, and after that it's only theirs. */
    public void challenge(ServerLevel level, ServerPlayer p) {
        if (nag == null || challenger != null && !challenger.equals(p.getUUID())) {
            tell(p, "taken");
            return;
        }
        boolean first = challenger == null;
        if (first && act() != Act.SITS) return;
        if (!nag.takes(p)) return;
        challenger = p.getUUID();
        super.join(p);
        footed = away = 0;
        if (!first) return;
        terms(p);
        act(Act.SALUTES);
        sound(SoundEvents.ANVIL_PLACE, 1.6f, 0.5f);
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (nag == null || nag.isRemoved()) {
            nag = new Nag(FightMobs.NAG.get(), level);
            nag.belongs(this, "nag", 1.3, 1.7);
            nag.snapTo(lane(5), home.y, home.z - HALF - 2, 0, 0);
            level.addFreshEntity(nag);
        }
        if (spare == null) spare = Prop.put(level, this, "lance", new Vec3(home.x + 2.4, home.y, home.z - HALF - 2.5), 0, 0.7, 2.6);
        ServerPlayer p = foe();
        bystanders(level);
        if (p != null) keeps(level, p);
        switch (act()) {
            case SITS -> sits(level);
            case SALUTES -> {
                turn(end > 0 || course == 0 ? 180 : 0, 14);
                nags(level, p);
                if (since < SALUTE) return;
                if (course == 0 && fouls == 0) act(Act.GOES);
                else waits();
            }
            case GOES -> {
                nags(level, p);
                double z = home.z + end * HALF, by = Math.clamp(z - getZ(), -0.3, 0.3);
                lane = right();
                setPos(getX() + Math.clamp(lane(lane) - getX(), -0.12, 0.12), home.y, getZ() + by);
                turn(by > 0 ? 0 : 180, 14);
                if (since % 9 == 0) sound(SoundEvents.HORSE_STEP, 1.4f, 0.8f);
                if (Math.abs(z - getZ()) < 0.01) waits();
            }
            case WAITS -> waits(level, p);
            case RUNS, LEFT, ACROSS, RAISED, STRUCK -> runs(level, p);
            case FOUL -> {
                if (since == 12) sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.7f);
                if (since < VOID) return;
                if (fouls >= 3) act(Act.LEAVES);
                // They both go on to the end of it, and it counts for nothing.
                else act(Act.RAISED);
            }
            case FALLS -> falls(level, p);
            case BOWS -> bows(level, p);
            case LEAVES -> leaves(level);
        }
    }

    private void sits(ServerLevel level) {
        turn(180, 10);
        if (!moonlit(level)) {
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.5, getZ(), 80, 1, 1.4, 1, 0);
            discard();
            return;
        }
        if (tickCount % 20 != 0) return;
        for (ServerPlayer q : level.players()) if (Blows.fair(q) && q.distanceTo(nag) < 7) tell(q, "mount");
    }

    /** The bridge is theirs while they're on it: anyone else is put back at whichever end they're nearer. */
    private void bystanders(ServerLevel level) {
        if (challenger == null || tickCount % 5 != 0 || act() == Act.FALLS || act() == Act.LEAVES) return;
        for (ServerPlayer q : level.players()) {
            if (!Blows.fair(q) || q.getUUID().equals(challenger) || !over(q, 0)) continue;
            q.teleportTo(home.x, home.y, home.z + (q.getZ() < home.z ? -HALF - 4 : HALF + 4));
            q.fallDistance = 0;
            tell(q, "taken");
        }
    }

    private boolean over(Player q, double more) {
        return Math.abs(q.getX() - home.x) < 10 + more && Math.abs(q.getZ() - home.z) < HALF + more && q.getY() > home.y - 2 && q.getY() < home.y + 7;
    }

    /** What they do with themselves when they're not on the nag. */
    private void keeps(ServerLevel level, ServerPlayer p) {
        if (nag.rider() == p) {
            footed = away = 0;
            // Getting down is only a matter of getting down, unless it's in the middle of things.
            if (nag.sat() > 5 && p.getLastClientInput().shift()) {
                nag.throwsOff();
                if (riding() && !broken) foul(level);
            }
            return;
        }
        if (!over(p, 13) || aloft(p) && up(p) > 20) {
            footed = 0;
            if (++away == 40) tell(p, "left");
            if (riding() && !broken && !down && aloft(p) && up(p) > 20) foul(level);
            if (away > ticks("waits", 600) && act() == Act.WAITS) act(Act.LEAVES);
        } else if (act() == Act.WAITS && nag.position().distanceTo(p.position()) < 4) footed++;
    }

    // ---- The nag ----

    private double farEnd() {
        return home.z - end * HALF;
    }

    /** Between courses it takes its rider to where they begin, or goes and stands by them. Returns whether they're both there. */
    private boolean nags(ServerLevel level, @Nullable ServerPlayer p) {
        if (nag == null) return false;
        ServerPlayer on = nag.rider();
        double x = nag.getX(), z = nag.getZ(), toX = x, toZ = z, pace = 0.45;
        if (on != null) {
            toX = Math.clamp(x + nag.asks() * 0.25, lane(1), lane(LANES));
            toZ = farEnd();
        } else if (p != null && over(p, 10) && nag.position().distanceTo(p.position()) > 2.6) {
            toX = Math.clamp(p.getX(), lane(1), lane(LANES));
            toZ = Math.clamp(p.getZ(), home.z - HALF - 4, home.z + HALF + 4);
        }
        double dx = Math.clamp(toX - x, -0.25, 0.25), dz = Math.clamp(toZ - z, -pace, pace);
        boolean still = Math.abs(dx) < 0.01 && Math.abs(dz) < 0.01;
        nag.setPos(x + dx, home.y, z + dz);
        nag.state(still ? Nag.STANDS : Nag.WALKS);
        nag.setYRot(net.minecraft.util.Mth.approachDegrees(nag.getYRot(), Math.abs(dz) > 0.05 ? dz > 0 ? 0 : 180 : on != null ? end > 0 ? 0 : 180 : nag.getYRot(), 14));
        if (!still && tickCount % 7 == 0) level.playSound(null, nag.blockPosition(), SoundEvents.HORSE_STEP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.8f, 1.1f);
        return on != null && Math.abs(nag.getZ() - farEnd()) < 0.05;
    }

    // ---- Between courses ----

    private void waits() {
        act(Act.WAITS);
        ready = 0;
    }

    private void waits(ServerLevel level, @Nullable ServerPlayer p) {
        turn(end > 0 ? 180 : 0, 12);
        lane = right();
        double by = Math.clamp(lane(lane) - getX(), -0.12, 0.12);
        setPos(getX() + by, home.y, home.z + end * HALF);
        boolean there = nags(level, p);
        if (Math.abs(by) > 0.01) return;
        if (!moonlit(level) || lane == 0 || course >= ticks("courses", 9)) {
            tell(p, "drawn");
            act(Act.LEAVES);
            return;
        }
        if (p == null) return;
        if (there) {
            // He'll wait while they eat, or look about them, but not all night.
            ready++;
            Vec3 look = p.getViewVector(1);
            boolean faces = look.z * end > 0.5;
            if (ready == 20 && !faces) tell(p, "turn");
            if (ready > 20 && faces && !p.isUsingItem() || ready > ticks("ready", 200)) course(level);
        } else {
            ready = 0;
            if (footed == 60) tell(p, "mount");
            // Somebody who stands on a bridge that's being ridden over is ridden over.
            if (footed > ticks("ready", 200)) course(level);
        }
    }

    /** The outermost lane on his right that will still bear him, or 0. */
    private int right() {
        for (int k = 0; k < LANES; k++) {
            int at = end > 0 ? LANES - k : 1 + k;
            // From the far end he's riding north, and his right is the east.
            if (!cracked[at]) return at;
        }
        return 0;
    }

    private void course(ServerLevel level) {
        course++;
        gone = 0;
        broken = decided = down = false;
        footed = 0;
        act(Act.RUNS);
        sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1).value(), 2, 1.1f);
    }

    // ---- A course ----

    private void runs(ServerLevel level, @Nullable ServerPlayer p) {
        double pace = number("pace", 0.45);
        gone += pace;
        double z = home.z + end * (HALF - gone);
        // Going at somebody, he gets over to them before the lances meet.
        setPos(getX() + Math.clamp(lane(lane) - getX(), -0.3, 0.3), home.y, z);
        turn(end > 0 ? 180 : 0, 30);
        if (since % 5 == 1) sound(SoundEvents.HORSE_GALLOP, 1.6f, 0.9f);
        rideOn(level, p);
        if (act() == Act.STRUCK && since >= HIT) act(Act.RAISED);
        if (!broken) {
            cracks(level, z);
            if (act() == Act.RUNS && gone >= BANNER) shows(p);
            if (p != null && !decided) meets(level, p);
        }
        if (gone < HALF * 2) return;
        if (!broken) cracked[lane] = true;
        end = -end;
        // The first touch puts it out of his head, once.
        if (touches == 1 && !forgot) {
            forgot = true;
            waits();
        } else act(Act.SALUTES);
    }

    private void rideOn(ServerLevel level, @Nullable ServerPlayer p) {
        double z = home.z - end * (HALF - gone);
        ServerPlayer on = nag.rider();
        double x = Math.clamp(nag.getX() + nag.asks() * number("aside", 0.25), lane(1), lane(LANES));
        if (on == null && !down) {
            // There's nobody up, so it stays by whoever ought to be.
            nag.state(Nag.STANDS);
            return;
        }
        nag.setPos(x, home.y, z);
        nag.setYRot(end > 0 ? 0 : 180);
        nag.state(Nag.RUNS);
        if (tickCount % 5 == 3) level.playSound(null, nag.blockPosition(), SoundEvents.HORSE_GALLOP, net.minecraft.sounds.SoundSource.NEUTRAL, 1, 1.15f);
    }

    /** At his first banner the whole lance goes to where it'll be, and stays there. */
    private void shows(@Nullable ServerPlayer p) {
        boolean weak = p != null && (falls >= 2 || p.getHealth() < 8 || nag.rider() != p);
        if (weak) {
            int want = laneAt(p.getX()), best = lane;
            for (int k = 1; k <= LANES; k++) if (!cracked[k] && (cracked[best] || Math.abs(k - want) < Math.abs(best - want))) best = k;
            // What he has cracked already of the lane he began in stays so; the rest is the one he ends in.
            lane = best;
            act(Act.RAISED);
        } else if (!across && touches > 0 && (inARow > 1 || random.nextInt(2) == 0)) {
            across = true;
            act(Act.ACROSS);
        } else act(Act.LEFT);
        sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 2, 0.8f);
    }

    /** How far they are to his left. Less than nothing is his right. */
    private double off(double x) {
        return (x - getX()) * -end;
    }

    private void meets(ServerLevel level, ServerPlayer p) {
        boolean up = nag.rider() == p;
        double along = up ? HALF * 2 - 2 * gone : (getZ() - p.getZ()) * end, off = off(p.getX());
        if (act() == Act.RUNS || along > 5) return;
        boolean raised = act() == Act.RAISED;
        if (along < 2.4) {
            boolean hits = switch (act()) {
                case LEFT -> off > -0.9 && off < 3;
                case ACROSS -> off < 0.9 && off > -3;
                default -> Math.abs(off) < 1.1;
            };
            if (hits && along > -1.5) {
                decided = true;
                thrown(level, p, raised);
                return;
            }
        }
        boolean strikes = p.isSwinging() || p.isUsingItem() && p.getUseItem().has(net.minecraft.core.component.DataComponents.KINETIC_WEAPON);
        if (up && strikes && act() != Act.ACROSS && along < 4.5 && (off < -0.9 && off > -3.4 || raised && off > 0.9 && off < 3.4)) {
            decided = true;
            touch(level, p);
        } else if (along < -4.5) {
            decided = true;
            inARow = 0;
        }
    }

    private void touch(ServerLevel level, ServerPlayer p) {
        touches++;
        inARow++;
        act(Act.STRUCK);
        sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6f, 1.4f);
        sound(SoundEvents.ANVIL_LAND, 1, 1.7f);
        level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, Items.STICK), getX(), getY() + 2.4, getZ(), 30, 0.4, 0.4, 0.4, 0.15);
        tell(p, "touch", touches);
        if (touches < 3) return;
        act(Act.FALLS);
    }

    private void thrown(ServerLevel level, ServerPlayer p, boolean raised) {
        falls++;
        inARow = 0;
        down = true;
        if (nag.rider() == p) nag.throwsOff();
        double most = Math.max(0, p.getHealth() / 2 - 2), hearts = Math.min(most, raised ? number("raised", 1) : number("lance", 3));
        boolean yields = p.getHealth() <= 4.01f || falls >= 3;
        if (hearts > 0) {
            again();
            hit(level, p, hearts, false);
        }
        Blows.push(p, new Vec3(0, 0, -end), 0.5, 0.35);
        sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.4f, 1.2f);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_BIG_FALL, net.minecraft.sounds.SoundSource.PLAYERS, 1.4f, 0.7f);
        tell(p, "fall", Math.min(3, falls));
        if (yields) act(Act.BOWS);
    }

    private void cracks(ServerLevel level, double z) {
        int k = laneAt(getX());
        for (int d = 0; d < 2; d++) row(level, k, (int) Math.floor(z) + end * (2 + d), FightMobs.CRACKED_MOONSTONE.get());
        if (since % 7 == 0) level.playSound(null, blockPosition(), SoundEvents.CALCITE_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1.6f, 0.6f);
    }

    private void row(ServerLevel level, int k, int z, Block what) {
        BlockPos o = BlockPos.containing(home);
        if (z - o.getZ() < -HALF || z - o.getZ() >= HALF) return;
        for (int x = 0; x < 2; x++) level.setBlock(new BlockPos(o.getX() - 9 + 2 * (k - 1) + x, o.getY() - 1, z), what.defaultBlockState(), 2);
    }

    private void foul(ServerLevel level) {
        fouls++;
        broken = true;
        // The course is void, and so is what it did to the bridge.
        for (int k = 1; k <= LANES; k++) if (!cracked[k]) for (int z = -HALF; z < HALF; z++) row(level, k, (int) Math.floor(home.z) + z, sound(k));
        course--;
        sound(SoundEvents.HORSE_ANGRY, 2, 0.9f);
        tell(foe(), "foul", fouls);
        act(Act.FOUL);
    }

    // ---- How it ends ----

    private void falls(ServerLevel level, @Nullable ServerPlayer p) {
        if (since == 1 && nag.rider() != null) nag.state(Nag.STANDS);
        if (since < 14) setPos(getX(), home.y, getZ() - end * 0.3 * (1 - since / 14.0));
        if (since == 13) {
            sound(SoundEvents.ANVIL_LAND, 2, 0.7f);
            sound(SoundEvents.IRON_GOLEM_DAMAGE, 1.4f, 1.4f);
        }
        if (since == 60) tell(p, "won");
        if (since < FALL) return;
        spills(level, "yesod_find", position().add(0, 0.6, 0), 3);
        beaten(level);
        goes(level);
    }

    private void bows(ServerLevel level, @Nullable ServerPlayer p) {
        if (p != null) face(p.position(), 14);
        if (since == 20) tell(p, "lost");
        if (since < BOW) return;
        if (p != null) wakes(level, p);
        rests(level);
        goes(level);
    }

    /** Home, or as near as there is to one down here, and in their right mind. */
    private void wakes(ServerLevel level, ServerPlayer p) {
        long cot = level.dimension() == Abyss.LEVEL ? Lairs.Ledger.of(level).get(slept(p.getUUID())) : 0;
        Vec3 to = cot == 0 ? new Vec3(home.x, home.y, home.z - HALF - 5) : Vec3.atBottomCenterOf(BlockPos.of(cot)).add(0, 0.6, 0);
        leave(p);
        p.teleportTo(to.x, to.y, to.z);
        p.fallDistance = 0;
        p.addEffect(new MobEffectInstance(FightMobs.SANE, SANE, 0, false, false, true));
        level.playSound(null, BlockPos.containing(to), SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.8f);
        tell(p, "wakes");
    }

    private void leaves(ServerLevel level) {
        if (since == 1 && nag.rider() != null) nag.throwsOff();
        if (since < 40) return;
        // Off the end he's nearer, and into the light.
        int to = getZ() < home.z ? -1 : 1;
        turn(to > 0 ? 0 : 180, 14);
        setPos(getX(), home.y, getZ() + to * 0.12);
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.5, getZ(), 20, 0.8, 1.2, 0.8, 0);
        if (since < LEAVE && Math.abs(getZ() - home.z) < HALF + 5) return;
        rests(level);
        goes(level);
    }

    private void goes(ServerLevel level) {
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.5, getZ(), 120, 1.2, 1.4, 1.2, 0);
        gone(level);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            if (nag != null) {
                nag.throwsOff();
                nag.discard();
            }
            if (spare != null) spare.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    /** So that the next course is one he's ready for, with so many touches and falls behind it. */
    public void counts(int touches, int falls) {
        this.touches = touches;
        this.falls = falls;
        forgot = touches > 0;
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (challenger == null) for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.distanceTo(this) < 120 && nag != null) {
            challenger = p.getUUID();
            super.join(p);
        }
        ServerPlayer p = foe();
        if (what.startsWith("COURSE")) {
            // From the first banner on, on whichever lane they're to be.
            for (int k = 1; k <= LANES; k++) cracked[k] = false;
            if (p != null) nag.takes(p);
            lane = right();
            setPos(lane(lane), home.y, home.z + end * HALF);
            course(level);
            return;
        }
        super.does(what);
    }

    /** For the tests: puts the nag, and whoever's on it, in a lane. */
    public void steers(int lane) {
        nag.setPos(lane(lane), nag.getY(), nag.getZ());
    }
}
