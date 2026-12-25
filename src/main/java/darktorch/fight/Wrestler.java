package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.Nights;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Wrestler (tiferet-keter-daat-paradise.md section 1). Neither side has any health: he wants to be gone before morning, and whoever lay
 * down in the crypt has hold of him by a seam of gold. It thins while they're out of reach of each other, and if it parts he has got away.
 * The night is as long as three lamps.
 */
public class Wrestler extends Fight<Wrestler.Act> {
    /** The first is nobody there. STEPS is between lamps; BREAKS is walking off while somebody's down; SETS puts whoever's in a doorway out of it. */
    public enum Act { WAITS, LIES, RISES, LOCKED, BREAKS, STEPS, THROWS, HIPS, SHRUGS, STRIDES, TOUCHES, SWEEPS, WRENCHES, PLUCKS, TURNS, GOES, SETS, OPENS, STOOPS, COMES, BLESSES, LEAVES, GONE }

    /** When each move lands, and when it's over. */
    public static final int THROW = 16, THROW_ENDS = 30, SHRUG = 14, SHRUG_ENDS = 30, STRIDE_ENDS = 38, TOUCH = 18, TOUCH_ENDS = 34, WRENCH = 12, WRENCH_ENDS = 18, PLUCK = 14, PLUCK_ENDS = 26;
    public static final int LIE = 60, RISE = 40, STEP = 20, TURN = 20, SET = 24, SET_ENDS = 30, OPEN = 30, STOOP = 40, BLESS = 88, LEAVE = 60;
    /** How far he can be held, and how far a move of his reaches. */
    public static final double HELD = 3, REACH = 3.6;
    /** All of the seam: five seconds out of reach. */
    public static final double SEAM = 100;
    private static final int[] GOINGS = {200, 800, 1500};
    private static final double[] PACES = {0.16, 0.135, 0.11};
    /** The room about the pillow, as so far to the side and so far down it: his doors, and where he stands to go through each. */
    private static final double[][] DOORS = {{0, 10}, {-11, 6}, {11, 6}}, INNER = {{0, 8}, {-9, 6}, {9, 6}};
    /** Where he goes to be further off. */
    private static final double[][] CORNERS = {{0, 7.5}, {-7, 6}, {7, 6}, {0, -7}, {-5, -15}, {5, -15}, {0, -15}, {-4.8, 0}, {4.8, 0}, {-6, -10}, {6, -10}};
    private static final AttributeModifier LIMP = new AttributeModifier(DarkTorchMod.id("wrestlers_touch"), -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    /** Somebody who has hold of him. */
    private static final class Hold {
        double left = SEAM;
        boolean limps;
        int mouthful = -400, shut, grounded;
        @Nullable Prop seam;
    }

    private final Map<UUID, Hold> holds = new LinkedHashMap<>();
    private final Prop[] lamps = new Prop[3];
    private @Nullable Prop pillow;
    private @Nullable UUID on;
    private int night, going, door = -1, checked = -100, pause;
    private boolean step, set;
    private @Nullable Act last, before;
    private @Nullable Vec3 off, way;
    private final List<Integer> used = new ArrayList<>();

    public Wrestler(EntityType<? extends Wrestler> type, Level level) {
        super(type, level, "wrestler", Act.class, BossEvent.BossBarColor.YELLOW);
    }

    static void register(IEventBus bus) {
        // Whoever has hold of him can't be hurt by anybody else in the room.
        bus.addListener((LivingIncomingDamageEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getSource().getEntity() instanceof Player)) return;
            for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Wrestler w && !w.isRemoved() && w.level() == p.level() && w.holds.containsKey(p.getUUID())) e.setCanceled(true);
        });
    }

    // ---- The room ----

    /** A place in the crypt: so far to the side of the pillow, and so far down the room from it. */
    private Vec3 in(double side, double down) {
        double y = Math.toRadians(homeYaw);
        return home.add(Math.cos(y) * side - Math.sin(y) * down, 0, Math.sin(y) * side + Math.cos(y) * down);
    }

    private Vec3 in(double[] at) {
        return in(at[0], at[1]);
    }

    /** Where in the room a place is. */
    private double[] room(Vec3 at) {
        double y = Math.toRadians(homeYaw), x = at.x - home.x, z = at.z - home.z;
        return new double[] {Math.cos(y) * x + Math.sin(y) * z, -Math.sin(y) * x + Math.cos(y) * z};
    }

    @Override
    protected List<Vec3> posts() {
        List<Vec3> out = new ArrayList<>();
        for (int side = -1; side <= 1; side += 2) {
            for (int down : new int[] {-3, 2, 7}) out.add(post(side * 3, down, 0.75));
            for (int down : new int[] {-18, -13, -8, -3, 2}) out.add(post(side * 9, down, 0.75));
            for (double down : new double[] {-5.7, -4.3, -0.7, 0.7}) out.add(post(side * 6.5, down, 1.3));
        }
        return out;
    }

    private Vec3 post(double side, double down, double wide) {
        Vec3 at = in(side, down);
        return new Vec3(at.x, wide, at.z);
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (home == null || act() == Act.WAITS || Math.abs(p.getY() - home.y - 5) > 8) return false;
        double[] at = room(Vec3.atCenterOf(p));
        return Math.abs(at[0]) < 12 && at[1] > -21 && at[1] < 11;
    }

    /** Nobody but whoever holds him works its doors. */
    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        return !holds.containsKey(by.getUUID()) && level.getBlockState(p).getBlock() instanceof DoorBlock;
    }

    @Override
    protected double leash() {
        return 40;
    }

    @Override
    protected float shown() {
        return 1 - (float) night / (3 * lamp());
    }

    @Override
    public boolean isPickable() {
        return act() != Act.WAITS && act() != Act.LIES && act() != Act.GONE && act() != Act.LEAVES && super.isPickable();
    }

    private int lamp() {
        return ticks("lamp", 1800);
    }

    // ---- For the tests ----

    public double seam(Player p) {
        Hold h = holds.get(p.getUUID());
        return h == null ? 0 : h.left;
    }

    public boolean limps(Player p) {
        Hold h = holds.get(p.getUUID());
        return h != null && h.limps;
    }

    public int night() {
        return night;
    }

    public void night(int to) {
        night = to;
        form(Math.min(2, to / lamp()));
    }

    /** Where to stand to stop him at the door he's going to. */
    public @Nullable Vec3 doorway() {
        return door < 0 ? null : in(DOORS[door]).lerp(in(INNER[door]), 0.45);
    }

    // ---- What it takes ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (!(source.getEntity() instanceof ServerPlayer p) || !holds.containsKey(p.getUUID())) return false;
        // He's only china, but nobody has ever broken him for good.
        level.sendParticles(ParticleTypes.WAX_ON, getX(), getY() + 1.4, getZ(), 8, 0.3, 0.5, 0.3, 1);
        sound(SoundEvents.DECORATED_POT_HIT, 1, 1.4f);
        if ((act() == Act.GOES || act() == Act.STOOPS) && tickCount - checked >= 60 && p.position().subtract(position()).dot(way()) < 0) {
            checked = tickCount;
            pause = 10;
        }
        return true;
    }

    // ---- Lying down ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what != pillow || act() != Act.WAITS && act() != Act.LIES || !Blows.fair(by) || holds.containsKey(by.getUUID())) return false;
        String no = Nights.refuses(level, home, by);
        if (no != null) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.wrestler." + no));
            return true;
        }
        if (held < 20) return false;
        lies(level, by);
        return true;
    }

    /** Somebody puts their head on the stone. Whoever does in the next three seconds is in it too. */
    private void lies(ServerLevel level, ServerPlayer p) {
        holds.put(p.getUUID(), new Hold());
        join(p);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, LIE + 10, 0, false, false));
        p.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.lies"));
        level.playSound(null, p.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1, 0.6f);
        if (act() == Act.WAITS) act(Act.LIES);
    }

    @Override
    public void begins(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) holds.computeIfAbsent(p.getUUID(), k -> new Hold());
        if (holds.isEmpty() || act() != Act.WAITS && act() != Act.LIES) return;
        rises(level);
    }

    private void rises(ServerLevel level) {
        Nights.falls(level, home);
        night = going = 0;
        used.clear();
        form(0);
        ServerPlayer p = target(level);
        Vec3 at = in(0, -1.6);
        // Over whoever lay down, on the side the lamps are.
        if (p != null) at = p.position().add(at.subtract(home).normalize().scale(1.6));
        setPos(at.x, home.y, at.z);
        turn(Zone.yaw(p == null ? in(0, 1).subtract(home) : p.position().subtract(at)));
        act(Act.RISES);
        sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.6f);
        for (ServerPlayer q : fighters(level)) q.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.rises"));
    }

    // ---- Each tick ----

    private void tell(ServerLevel level, String what) {
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.wrestler." + what));
    }

    /** Whoever he's working on: the one with the firmest hold. He doesn't change in the middle of a move. */
    private @Nullable ServerPlayer target(ServerLevel level) {
        ServerPlayer best = null;
        double most = -1;
        boolean free = act() == Act.LOCKED || act() == Act.BREAKS || act() == Act.LIES || act() == Act.WAITS;
        for (ServerPlayer p : fighters(level)) {
            Hold h = holds.get(p.getUUID());
            if (h == null) continue;
            if (!free && p.getUUID().equals(on)) return p;
            double much = h.left + (p.getUUID().equals(on) ? 10 : 0);
            if (much <= most) continue;
            most = much;
            best = p;
        }
        on = best == null ? null : best.getUUID();
        return best;
    }

    private boolean wrestling() {
        return act().ordinal() >= Act.LOCKED.ordinal() && act().ordinal() <= Act.STOOPS.ordinal();
    }

    @Override
    protected void fight(ServerLevel level) {
        if (act() == Act.WAITS || act() == Act.LIES) {
            stand();
            setPos(home);
            if (act() == Act.WAITS && !Nights.ready(level, home)) {
                discard();
                return;
            }
            if (pillow == null || pillow.isRemoved()) pillow = Prop.put(level, this, "pillow", home, homeYaw, 1.1, 0.5);
            if (act() == Act.LIES && since >= LIE) rises(level);
            return;
        }
        lit(level);
        if (wrestling()) {
            seams(level);
            if (!wrestling()) return;
            night++;
            clock(level);
            if (!wrestling()) return;
        }
        ServerPlayer p = target(level);
        if (p == null && act() != Act.GONE && act() != Act.LEAVES) {
            loses(level);
            return;
        }
        switch (act()) {
            case RISES -> {
                stand();
                if (p != null) face(p.position(), 9);
                if (since >= RISE) act(Act.LOCKED);
            }
            case LOCKED -> locked(level, p);
            case BREAKS -> breaks(level, p);
            case STEPS -> {
                push(way().scale(-1), since < 12 ? 0.12 : 0);
                if (since >= STEP) act(Act.LOCKED);
            }
            case THROWS, HIPS -> throwsAway(level, p);
            case SHRUGS, STRIDES -> shrugs(level);
            case TOUCHES, SWEEPS -> touches(level);
            case WRENCHES -> wrenches(level, p);
            case PLUCKS -> plucks(level, p);
            case TURNS, GOES, SETS, OPENS, STOOPS -> goes(level);
            case COMES -> {
                if (since > 100 || p.distanceTo(this) < 1.7) act(Act.BLESSES);
                else goes(p.position(), 0.14, 12);
            }
            case BLESSES -> blesses(level, p);
            case LEAVES, GONE -> {
                stand();
                if (act() == Act.LEAVES && since % 2 == 0) level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.3, getZ(), 3, 0.4, 0.8, 0.4, 0.02);
                if (since < (act() == Act.LEAVES ? LEAVE : 24)) return;
                if (act() == Act.LEAVES) beaten(level);
                else away(level);
                discard();
            }
            default -> {}
        }
    }

    /** The night going by. */
    private void clock(ServerLevel level) {
        if (night % lamp() == 0) {
            int out = night / lamp() - 1;
            Vec3 at = in((out - 1) * 3, -18.4).add(0, 3.4, 0);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 3, 0.7f);
            Nights.burns(level, home, out + 1);
            if (night >= 3 * lamp()) {
                wins(level);
                return;
            }
            form(night / lamp());
            step = true;
            tell(level, "lamp_" + form());
        }
        if (step && (act() == Act.LOCKED || act() == Act.BREAKS)) {
            step = false;
            act(Act.STEPS);
        }
        int third = night - 2 * lamp();
        if (going < 3 && third >= GOINGS[going] * lamp() / 1800 && (act() == Act.LOCKED || act() == Act.BREAKS)) {
            going++;
            nextDoor();
            act(Act.TURNS);
            tell(level, "going");
        }
    }

    private void lit(ServerLevel level) {
        for (int k = 0; k < 3; k++) {
            if (lamps[k] == null || lamps[k].isRemoved()) lamps[k] = Prop.put(level, this, "lamp", in((k - 1) * 3, -18.4).add(0, 3, 0), homeYaw, 0.1, 0.1);
            int left = Math.clamp(100 - Math.max(0, night - k * lamp()) * 100L / lamp(), 0, 100);
            if (lamps[k].state() != left) lamps[k].state(left);
        }
    }

    // ---- The hold ----

    private void seams(ServerLevel level) {
        for (UUID id : List.copyOf(holds.keySet())) {
            Hold h = holds.get(id);
            ServerPlayer p = level.getPlayerByUUID(id) instanceof ServerPlayer s && Blows.fair(s) ? s : null;
            if (p != null && p.isPassenger()) p.stopRiding();
            double far = p == null ? 99 : Math.max(p.position().subtract(position()).multiply(1, 0, 1).length(), Math.abs(p.getY() - getY()) - 1);
            // It holds while they're flying through the air, but only for as long as a throw takes.
            if (far <= HELD) h.left = Math.min(SEAM, h.left + 0.5);
            else if (p != null && (p.onGround() || up(p) > 30) && !ahead(p)) h.left--;
            if (p == null || h.left <= 0) {
                parts(level, id, p);
                continue;
            }
            if (h.grounded > tickCount && p.isFallFlying()) p.stopFallFlying();
            h.shut = p.isBlocking() ? h.shut + 1 : 0;
            if (h.seam == null || h.seam.isRemoved()) {
                h.seam = Prop.put(level, this, "seam", p.position(), 0, 0.1, 0.1);
                h.seam.ties(this);
            }
            h.seam.setPos(p.position().add(0, 1, 0));
            int shows = (int) h.left;
            if (h.seam.state() != shows) h.seam.state(shows);
            if (far > HELD && h.left < 70 && (int) h.left % (h.left < 35 ? 6 : 12) == 0) level.playSound(null, p.blockPosition(), SoundEvents.LEAD_TIED, SoundSource.HOSTILE, 1.4f, 0.5f + (float) (1 - h.left / SEAM));
        }
        if (holds.isEmpty()) loses(level);
    }

    private void parts(ServerLevel level, UUID id, @Nullable ServerPlayer p) {
        Hold h = holds.remove(id);
        if (h != null && h.seam != null) h.seam.discard();
        if (p == null) return;
        heals(p);
        level.playSound(null, p.blockPosition(), SoundEvents.LEAD_BREAK, SoundSource.HOSTILE, 2, 0.6f);
        p.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.parted"));
        if (!holds.isEmpty()) leave(p);
    }

    private static void heals(Player p) {
        var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(LIMP.id());
    }

    private void lets(ServerLevel level) {
        for (var e : holds.entrySet()) {
            if (e.getValue().seam != null) e.getValue().seam.discard();
            if (level.getPlayerByUUID(e.getKey()) instanceof Player p) heals(p);
        }
    }

    // ---- Locked ----

    private double angle(Player p) {
        return Mth.degreesDifference(getYRot(), Zone.yaw(p.position().subtract(position())));
    }

    /** Whether there's something behind somebody that a throw would only knock them against. */
    private boolean guarded(ServerLevel level, Player p) {
        Vec3 away = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        for (double d = 0.6; d < 3; d += 0.5) {
            BlockPos at = BlockPos.containing(p.position().add(away.scale(d)).add(0, 1, 0));
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return true;
        }
        return false;
    }

    private void locked(ServerLevel level, ServerPlayer p) {
        Hold h = holds.get(p.getUUID());
        double far = p.position().subtract(position()).multiply(1, 0, 1).length();
        face(p.position(), 4.5f);
        // He edges round until there's a door behind him.
        Vec3 best = null;
        for (double[] d : INNER) if (best == null || in(d).distanceToSqr(position()) < best.distanceToSqr(position())) best = in(d);
        Vec3 to = p.position().add(best.subtract(p.position()).multiply(1, 0, 1).normalize().scale(1.9)).subtract(position()).multiply(1, 0, 1);
        double[] then = room(position().add(to.normalize().scale(0.3)));
        if (to.length() > 0.4 && Math.abs(then[0]) < 9.3 && then[1] < 8.3 && then[1] > -17.5) {
            // Round them, and not through.
            Vec3 out = position().subtract(p.position()).multiply(1, 0, 1).normalize();
            if (to.normalize().dot(out) < -0.3) {
                Vec3 round = new Vec3(-out.z, 0, out.x);
                to = (to.dot(round) < 0 ? round.scale(-1) : round).add(out.scale(far < 1.7 ? 0.5 : 0));
            }
            push(to.normalize(), 0.06);
        } else stand();
        if (tests(level, p, h, far)) return;
        if (far > REACH) {
            if (since > 10) breaksAway(p);
            return;
        }
        if (since < ticks("gap", 50)) return;
        // He'll wait for one mouthful.
        if (eats(p) && tickCount - h.mouthful > 400) {
            h.mouthful = tickCount;
            since = ticks("gap", 50) - 34;
            return;
        }
        begin(level, p, picks(level, p));
    }

    /** What he does about somebody who won't wrestle: behind a shield, or off the ground. */
    private boolean tests(ServerLevel level, ServerPlayer p, Hold h, double far) {
        if (up(p) > 20 && p.position().distanceTo(position()) < 6 && far < 4) {
            begin(level, p, Act.PLUCKS);
            return true;
        }
        if (h.shut >= 40 && far <= REACH && Math.abs(angle(p)) < 70) {
            begin(level, p, Act.WRENCHES);
            return true;
        }
        return false;
    }

    private boolean may(Act a) {
        return a != last || a != before;
    }

    private Act picks(ServerLevel level, ServerPlayer p) {
        boolean behind = Math.abs(angle(p)) > 95, guarded = guarded(level, p), low = p.isShiftKeyDown();
        Act[] all = {Act.THROWS, Act.HIPS, Act.SHRUGS, Act.STRIDES, Act.TOUCHES, Act.SWEEPS};
        double lames = form() > 0 ? 1 : 0;
        double[] likes = {behind ? 0 : guarded ? 0.5 : 4, behind ? 0 : guarded ? 3 : 1, behind ? 5 : 1.2, guarded ? 2.5 : behind ? 1.5 : 0.5, lames * (behind ? 0.3 : low ? 6 : 1.6), lames * (behind ? 3 : low ? 1.5 : 0.8)};
        double sum = 0;
        for (int k = 0; k < all.length; k++) sum += may(all[k]) ? likes[k] : 0;
        double at = random.nextDouble() * sum;
        for (int k = 0; k < all.length; k++) if (may(all[k]) && (at -= likes[k]) < 0) return all[k];
        return Act.SHRUGS;
    }

    private void begin(ServerLevel level, ServerPlayer p, Act what) {
        before = last;
        last = what;
        way = null;
        act(what);
        starts(level, p);
    }

    /** What's marked as a move begins, and heard. */
    private void starts(ServerLevel level, @Nullable ServerPlayer p) {
        switch (act()) {
            case THROWS, HIPS -> {
                mark(level, front(), THROW);
                sound(SoundEvents.VILLAGER_NO, 0.9f, 0.45f);
            }
            case SHRUGS, STRIDES -> {
                mark(level, Zone.disc(position(), HELD + 0.2), SHRUG);
                if (act() == Act.STRIDES) {
                    Vec3 to = corner(p).subtract(position()).multiply(1, 0, 1).normalize();
                    way = to;
                    mark(level, Zone.lane(position(), Zone.yaw(to), 5, 1), SHRUG);
                }
                sound(SoundEvents.PLAYER_BREATH, 1.4f, 0.5f);
            }
            case TOUCHES, SWEEPS -> {
                mark(level, side(), TOUCH);
                sound(SoundEvents.BEACON_AMBIENT, 1.6f, 1.6f);
            }
            case PLUCKS, WRENCHES -> sound(SoundEvents.VILLAGER_NO, 0.9f, 0.6f);
            default -> {}
        }
    }

    // ---- His moves ----

    private Zone front() {
        return Zone.fan(position(), getYRot(), REACH, 45);
    }

    /** The side his left hand is on, and either in front of that or behind it. */
    private Zone side() {
        return act() == Act.TOUCHES ? Zone.fan(position(), getYRot() - 80, REACH, 80) : Zone.fan(position(), getYRot() - 135, REACH, 95);
    }

    /** So many hearts, and never the last of them. */
    private void costs(ServerLevel level, ServerPlayer p, double hearts, boolean shielded) {
        if (p.getHealth() + p.getAbsorptionAmount() > hearts * 3 + 1) hit(level, p, hearts, shielded);
    }

    /** They leave the ground, whatever they're wearing. */
    private static void sends(ServerPlayer p, Vec3 way, double out, double up) {
        Vec3 flat = way.multiply(1, 0, 1).normalize().scale(out);
        p.setDeltaMovement(flat.x, up, flat.z);
        p.syncVelocity = true;
    }

    private List<ServerPlayer> held(ServerLevel level, Zone zone) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : fighters(level)) if (holds.containsKey(p.getUUID()) && zone.holds(p)) out.add(p);
        return out;
    }

    private void throwsAway(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        boolean hip = act() == Act.HIPS;
        if (since == THROW) {
            List<ServerPlayer> all = held(level, front());
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.6f);
            for (ServerPlayer q : all) {
                costs(level, q, hip ? 0.5 : 1, false);
                if (hip) sends(q, new Vec3(-way().z, 0, way().x), 0.55, 0.32);
                else sends(q, q.position().subtract(position()), 1.02, 0.42);
                level.playSound(null, q.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.2f, 0.7f);
            }
            off = all.isEmpty() ? null : position();
        }
        if (since >= THROW_ENDS) after(p);
    }

    /** Back to it, or off while they're down. */
    private void after(@Nullable ServerPlayer p) {
        if (off != null && p != null && p.distanceTo(this) > HELD) breaksAway(p);
        else act(Act.LOCKED);
        off = null;
    }

    private void shrugs(ServerLevel level) {
        if (since < SHRUG || act() == Act.SHRUGS) stand();
        if (since == SHRUG) {
            sound(SoundEvents.ENDER_DRAGON_FLAP, 1.2f, 1.2f);
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.2, getZ(), 30, 0.8, 0.5, 0.8, 0.1);
            for (ServerPlayer q : held(level, Zone.disc(position(), HELD + 0.2))) {
                Vec3 out = q.position().subtract(position());
                if (q.isShiftKeyDown() && q.onGround()) sends(q, out, 0.45, 0);
                else {
                    sends(q, out, 0.66, 0.36);
                    off = position();
                }
            }
        }
        if (act() == Act.STRIDES && since > SHRUG) {
            if (way == null) way = way();
            turn(Zone.yaw(way), 20);
            push(way, since < STRIDE_ENDS - 4 ? 0.22 : 0);
        }
        if (since >= (act() == Act.STRIDES ? STRIDE_ENDS : SHRUG_ENDS)) after(on == null ? null : level.getPlayerByUUID(on) instanceof ServerPlayer s ? s : null);
    }

    private void touches(ServerLevel level) {
        stand();
        if (since == TOUCH) {
            sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.6f);
            for (ServerPlayer q : held(level, side())) {
                Hold h = holds.get(q.getUUID());
                costs(level, q, 0.5, false);
                level.sendParticles(ParticleTypes.WAX_ON, q.getX(), q.getY() + 0.7, q.getZ(), 14, 0.2, 0.2, 0.2, 1);
                if (h.limps) {
                    h.left = Math.max(1, h.left - 20);
                    continue;
                }
                h.limps = true;
                q.getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(LIMP);
                q.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.limp"));
            }
        }
        if (since >= TOUCH_ENDS) act(Act.LOCKED);
    }

    /** Both hands to the rim, and then they're facing the other way. */
    private void wrenches(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (p != null && since < WRENCH) face(p.position(), 6);
        if (since == WRENCH && p != null && front().holds(p) && p.isBlocking()) {
            disarm(p, 100);
            p.connection.teleport(p.getX(), p.getY(), p.getZ(), p.getYRot() + 180, p.getXRot());
            holds.get(p.getUUID()).shut = 0;
        }
        if (since < WRENCH_ENDS) return;
        if (p == null) act(Act.LOCKED);
        else begin(level, p, Act.THROWS);
    }

    private void plucks(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (p != null) face(p.position(), 10);
        if (since == PLUCK) {
            for (ServerPlayer q : fighters(level)) {
                if (!holds.containsKey(q.getUUID()) || q.onGround() || q.position().distanceTo(position().add(0, 1.6, 0)) > 4.6) continue;
                q.stopFallFlying();
                Vec3 at = position().add(way().scale(1.4));
                q.teleportTo(at.x, ground(level, at).y, at.z);
                q.setDeltaMovement(Vec3.ZERO);
                q.syncVelocity = true;
                q.resetFallDistance();
                costs(level, q, 1, false);
                // And they can't fly again yet.
                holds.get(q.getUUID()).grounded = tickCount + 60;
            }
            sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.4f, 0.6f);
        }
        if (since >= PLUCK_ENDS) act(Act.LOCKED);
    }

    // ---- Off ----

    private Vec3 corner(@Nullable Player from) {
        Vec3 best = in(CORNERS[0]);
        double most = -1e9;
        for (double[] c : CORNERS) {
            Vec3 at = in(c);
            double near = at.distanceTo(position()), score = -0.3 * near;
            if (from != null) {
                Vec3 to = at.subtract(position()).multiply(1, 0, 1).normalize(), them = from.position().subtract(position()).multiply(1, 0, 1).normalize();
                score += at.distanceTo(from.position()) - (to.dot(them) > 0.5 ? 8 : 0);
            }
            if (near < 1.5) score -= 6;
            if (score > most) {
                most = score;
                best = at;
            }
        }
        return best;
    }

    private void breaksAway(ServerPlayer p) {
        way = corner(p);
        act(Act.BREAKS);
    }

    private void breaks(ServerLevel level, ServerPlayer p) {
        if (way == null || since % 30 == 0) way = corner(p);
        if (goes(way, 0.11, 9)) way = corner(p);
        Hold h = holds.get(p.getUUID());
        double far = p.position().subtract(position()).multiply(1, 0, 1).length();
        if (tests(level, p, h, far)) return;
        if (far < HELD - 0.4 && p.onGround()) act(Act.LOCKED);
    }

    // ---- The doors ----

    private void nextDoor() {
        List<Integer> left = new ArrayList<>(List.of(0, 1, 2));
        left.removeAll(used);
        door = left.isEmpty() ? random.nextInt(3) : left.get(random.nextInt(left.size()));
        used.add(door);
        set = false;
    }

    private @Nullable BlockPos leaf(ServerLevel level) {
        BlockPos at = BlockPos.containing(in(DOORS[door]));
        return level.getBlockState(at).getBlock() instanceof DoorBlock ? at : null;
    }

    private void leaf(ServerLevel level, boolean open) {
        BlockPos at = leaf(level);
        BlockState s = at == null ? null : level.getBlockState(at);
        if (s != null && s.getValue(DoorBlock.OPEN) != open) ((DoorBlock) s.getBlock()).setOpen(this, level, s, at, open);
    }

    /** Whoever has got between him and the way out. */
    private @Nullable ServerPlayer blocks(ServerLevel level) {
        Vec3 at = doorway(), out = in(DOORS[door]);
        // Somebody following him through is behind him, and doesn't count.
        for (ServerPlayer p : fighters(level)) if (holds.containsKey(p.getUUID()) && p.position().distanceTo(out) < position().distanceTo(out) && Math.abs(p.getY() - at.y) < 2 && p.position().subtract(at).multiply(1, 0, 1).length() < 1.25) return p;
        return null;
    }

    /** Between him and the door he's making for. He's coming to them, so the seam doesn't thin for it. */
    private boolean ahead(Player p) {
        return door >= 0 && (act() == Act.TURNS || act() == Act.GOES) && p.position().distanceTo(in(DOORS[door])) < position().distanceTo(in(DOORS[door]));
    }

    private void turnsBack(ServerLevel level) {
        leaf(level, false);
        tell(level, "back");
        sound(SoundEvents.VILLAGER_NO, 1, 0.4f);
        act(Act.LOCKED);
    }

    private void goes(ServerLevel level) {
        if (door < 0) nextDoor();
        Vec3 inner = in(INNER[door]), out = in(DOORS[door]);
        int nth = Math.clamp(going - 1, 0, 2);
        switch (act()) {
            case TURNS -> {
                stand();
                if (since < TURN) return;
                act(Act.GOES);
                turn(Zone.yaw(inner.subtract(position())));
            }
            case GOES -> {
                if (pause > 0) {
                    pause--;
                    stand();
                    return;
                }
                if (!goes(inner, PACES[nth], 14) && inner.subtract(position()).multiply(1, 0, 1).length() > 0.5) return;
                ServerPlayer p = blocks(level);
                if (p == null) act(Act.OPENS);
                else if (nth == 0 || nth == 1 && set) turnsBack(level);
                else sets(p);
            }
            case SETS -> {
                stand();
                turn(Zone.yaw(out.subtract(position())), 12);
                if (since == SET) for (ServerPlayer q : held(level, front())) {
                    sends(q, position().subtract(out).add(in(0, -8).subtract(position()).normalize().scale(1.5)), 0.62, 0.3);
                    sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2f, 0.6f);
                }
                if (since >= SET_ENDS) act(Act.OPENS);
            }
            case OPENS -> {
                stand();
                turn(Zone.yaw(out.subtract(position())), 12);
                BlockPos at = leaf(level);
                boolean shut = at != null && !level.getBlockState(at).getValue(DoorBlock.OPEN);
                if (stopped(level, nth)) return;
                if (shut && since % 10 == 5) level.playSound(null, at, SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.4f, 0.7f);
                if (since < (shut ? OPEN : 6)) return;
                leaf(level, true);
                act(Act.STOOPS);
            }
            default -> {
                if (since < STOOP - 6 && stopped(level, nth)) return;
                if (pause > 0) {
                    pause--;
                    since--;
                    stand();
                    return;
                }
                if (since > 8) {
                    turn(Zone.yaw(out.subtract(inner)), 12);
                    push(out.subtract(inner).normalize(), 0.1);
                } else stand();
                if (since >= STOOP) loses(level);
            }
        }
    }

    /** Somebody has come back to the doorway in time. */
    private boolean stopped(ServerLevel level, int nth) {
        ServerPlayer p = blocks(level);
        if (p == null || since < 4) return false;
        if (nth < 2) {
            if (nth == 1 && !set) sets(p);
            else turnsBack(level);
        } else sets(p);
        return true;
    }

    private void sets(ServerPlayer p) {
        set = true;
        on = p.getUUID();
        act(Act.SETS);
        sound(SoundEvents.VILLAGER_NO, 0.9f, 0.5f);
    }

    // ---- How it ends ----

    private void loses(ServerLevel level) {
        if (act() == Act.GONE) return;
        for (UUID id : List.copyOf(holds.keySet())) parts(level, id, level.getPlayerByUUID(id) instanceof ServerPlayer s ? s : null);
        tell(level, "lost");
        if (door >= 0) leaf(level, false);
        Nights.over(level, home, false);
        act(Act.GONE);
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.2, getZ(), 40, 0.4, 0.8, 0.4, 0.05);
    }

    private void wins(ServerLevel level) {
        for (Hold h : holds.values()) if (h.seam != null) h.seam.discard();
        if (door >= 0) leaf(level, false);
        // The last lamp fills the room as it goes, and that's the daybreak.
        for (int k = 0; k < 12; k++) level.sendParticles(ParticleTypes.END_ROD, in(0, -8).x, home.y + 3, in(0, -8).z, 20, 6, 2.5, 6, 0.02);
        level.playSound(null, home.x, home.y, home.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3, 0.7f);
        tell(level, "day");
        act(Act.COMES);
    }

    private void blesses(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (p != null) face(p.position(), 8);
        for (ServerPlayer q : fighters(level)) {
            if (!holds.containsKey(q.getUUID())) continue;
            if (since == 24) q.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.name"));
            if (since > 30 && since < 60 && (q.getMainHandItem().is(Items.NAME_TAG) || q.getOffhandItem().is(Items.NAME_TAG))) q.sendOverlayMessage(Component.translatable("message.darktorch.wrestler.wherefore"));
            if (since != 62) continue;
            q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 70, 20));
            q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.translatable("message.darktorch.wrestler.prevailed")));
            q.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.translatable("message.darktorch.wrestler.title")));
            q.heal(q.getMaxHealth());
            heals(q);
            // He touched the hollow of his thigh.
            q.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 24000, 0, false, false, true));
        }
        if (since == 62) {
            sound(SoundEvents.BELL_RESONATE, 2, 1.2f);
            spills(level, "tiferet_house", position().add(way()), 2);
        }
        if (since < BLESS) return;
        Nights.over(level, home, true);
        act(Act.LEAVES);
    }

    @Override
    protected void alone(ServerLevel level) {
        // Nobody's left to hold him.
        if (act() != Act.WAITS && act() != Act.GONE && act() != Act.LEAVES) loses(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level) {
            lets(level);
            if (home != null && act() != Act.WAITS) Nights.over(level, home, false);
            for (Prop p : lamps) if (p != null) p.discard();
            if (pillow != null) pillow.discard();
        }
        super.remove(reason);
    }
}
