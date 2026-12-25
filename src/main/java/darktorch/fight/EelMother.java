package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Eel-mother (yesod-fights.md section 5). What she's after is an egg that the players carry and throw, in a hulk that the tide is leaving a
 * deck at a time. For half of it she wants it back; and then she has it, and wants to be home with it before there's no mist to be home in.
 */
public class EelMother extends Fight<EelMother.Act> {
    public enum Act { WAITS, LURKS, LUNGES, FETCHES, CARRIES, GUARDS, CRAWLS, TAILS, DROPS, CHANGES, RACES, SHOULDERS, SLIDES, RINGS, LAYS }

    /** When each thing lands. */
    public static final int LUNGE = 18, BITES = 22, INNER = 42, LETS = 58, LIFT = 40, TAIL = 16, ROW = 12, DROP = 28, CHANGE = 60, SHOULDER = 200, SLIDE = 24, SLID = 32, LIES = 40, RING = 40, RING_ENDS = 60, LAY = 100, LAID = 200;
    /** Her body: how many lengths of it, and how far apart. */
    public static final int LINKS = 12;
    public static final double GAP = 2.45, REACH = 6;
    private static final int SLICK = 400;

    private static final EntityDataAccessor<Boolean> HOLDS = SynchedEntityData.defineId(EelMother.class, EntityDataSerializers.BOOLEAN);

    private record Slick(Vec3 at, int until, Prop is) {}

    private final Trail trail = new Trail(GAP * LINKS + 4);
    private final Prop[] flesh = new Prop[7];
    private final List<Slick> slicks = new ArrayList<>();
    private final boolean[] shut = new boolean[Hulk.DECKS - 1], used = new boolean[Hulk.DECKS - 1];
    private final Prop[] levers = new Prop[Hulk.DECKS - 1];
    private @Nullable Prop egg, clutch, tail;
    private @Nullable UUID holder;
    private @Nullable Seat held;
    private Vec3 thrown = Vec3.ZERO, from = Vec3.ZERO, goal = Vec3.ZERO;
    private Vec3 heading = new Vec3(0, 0, 1);
    private int lies, solid, solidCd, solidFor, rests, row, tailWas, raceRests, sneaks;
    private boolean rows, tailed;
    private double mist = Double.NaN;

    public EelMother(EntityType<? extends EelMother> type, Level level) {
        super(type, level, "eel_mother", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOLDS, false);
    }

    // ---- The hulk ----

    @Override
    public Arena arena() {
        return Hulk.PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Hulk.PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    private Vec3 off(Vec3 at) {
        return at.subtract(home);
    }

    /** The face of the mist in there. Out in the world that's the tide itself, and anywhere else it does the same by itself. */
    public double mist() {
        return Double.isNaN(mist) ? home.y - 1 : mist;
    }

    /** For the tests: so far over the top deck. */
    public void mist(double over) {
        mist = home.y + over;
    }

    private boolean real(ServerLevel level) {
        return level.dimension() == Abyss.LEVEL && Math.abs(Moon.tide(Yesod.time(level)) - (home.y - 10)) < 24;
    }

    private void drains(ServerLevel level) {
        if (real(level)) mist = Moon.tide(Yesod.time(level));
        else if (act() != Act.WAITS) mist = mist() - Hulk.DROP / number("deck", 960);
    }

    /** Nothing else drowns anybody in there while she's about. */
    public static boolean about(Player p) {
        for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof EelMother e && !e.isRemoved() && e.level() == p.level() && e.home != null && e.act() != Act.WAITS && Hulk.inside(e.off(p.position()), 1)) return true;
        return false;
    }

    /** The first deck down that the mist still covers. */
    private int wet() {
        for (int k = 0; k < Hulk.DECKS - 1; k++) if (home.y + Hulk.floor(k) + 1.5 < mist()) return k;
        return Hulk.DECKS - 1;
    }

    private void bars(ServerLevel level, int deck, boolean to) {
        if (shut[deck] == to) return;
        shut[deck] = to;
        BlockPos at = BlockPos.containing(home);
        for (BlockPos b : Hulk.bars(deck)) level.setBlock(at.offset(b), to ? Hulk.shut() : Hulk.open(b), 2 | 16);
        Vec3 h = home.add(Hulk.hatch(deck));
        level.playSound(null, h.x, h.y, h.z, to ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.COPPER_GRATE_BREAK, SoundSource.BLOCKS, 2.4f, 0.6f);
        if (levers[deck] != null) levers[deck].state(to ? 1 : used[deck] ? 2 : 0);
    }

    private void says(Player p, String what) {
        if (p instanceof ServerPlayer s) s.sendOverlayMessage(Component.translatable("message.darktorch.eel_mother." + what));
    }

    // ---- What it says of itself ----

    @Override
    protected int music() {
        return act() == Act.CHANGES || act() == Act.LAYS ? darktorch.music.MusicDirector.SILENT : form() + 1;
    }

    @Override
    protected double leash() {
        return 64;
    }

    @Override
    public boolean isPickable() {
        return act() != Act.WAITS && super.isPickable();
    }

    /** Whether the egg's in her mouth. */
    public boolean holds() {
        return entityData.get(HOLDS);
    }

    public @Nullable Prop egg() {
        return egg;
    }

    public @Nullable Seat held() {
        return held;
    }

    public boolean shut(int deck) {
        return shut[deck];
    }

    // ---- Her body ----

    @Override
    public void tick() {
        super.tick();
        trail.to(position(), Vec3.directionFromRotation(0, getYRot()).scale(-1));
    }

    public Vec3[] line(Vec3 head, int many, double gap) {
        return trail.line(head, many, gap);
    }

    private void body(ServerLevel level) {
        Vec3[] at = line(position(), flesh.length + 1, 3.6);
        for (int k = 0; k < flesh.length; k++) {
            double wide = k > 4 ? 1.4 : 2.3;
            if (flesh[k] == null || flesh[k].isRemoved()) flesh[k] = Prop.put(level, this, "flesh", at[k + 1], 0, wide, wide);
            flesh[k].setPos(at[k + 1].x, at[k + 1].y + 1.1 - wide / 2, at[k + 1].z);
        }
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        for (Prop f : flesh) if (what == f) {
            damageCooldownTime = 0;
            return hurtServer(level, source, damage);
        }
        return false;
    }

    // ---- What she takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0;
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.WAITS || act() == Act.CHANGES || act() == Act.LAYS ? 0 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean took = super.hurtServer(level, source, amount);
        if (!(source.getEntity() instanceof ServerPlayer) || act() == Act.CHANGES || act() == Act.LAYS || isDeadOrDying()) return took;
        lets();
        boolean has = holds() || act() == Act.FETCHES;
        if (has && amount >= number("solid", 8) && tickCount >= solidCd) {
            solid = tickCount > solidFor ? 1 : solid + 1;
            solidCd = tickCount + 8;
            solidFor = tickCount + 120;
            if (solid >= 3) drops(level);
        }
        return took;
    }

    /** Whoever she had hold of. */
    private void lets() {
        if (held == null) return;
        ServerPlayer p = held.drops();
        held = null;
        // Not left in a wall, whatever she'd dragged them through.
        if (p != null && home != null && !p.level().noCollision(p, p.getBoundingBox())) {
            Vec3 o = off(p.position());
            Vec3 in = home.add(Hulk.within(Hulk.deck(o), new Vec3(o.x, Hulk.floor(Hulk.deck(o)), o.z), 1));
            p.teleportTo(in.x, in.y, in.z);
        }
    }

    private void drops(ServerLevel level) {
        solid = 0;
        rests = 0;
        if (holds()) loose(level, position().add(0, 0.6, 0), new Vec3(random.nextBoolean() ? 0.24 : -0.24, 0.3, -0.1));
        act(Act.DROPS);
        sound(SoundEvents.ELDER_GUARDIAN_HURT, 2.4f, 0.7f);
        for (ServerPlayer p : fighters(level)) says(p, "dropped");
    }

    @Override
    protected int dying() {
        return 90;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level) || home == null) return;
        lets();
        entityData.set(HOLDS, false);
        clears(level);
        sound(SoundEvents.ELDER_GUARDIAN_DEATH, 3, 0.6f);
        // It goes down to the others by itself.
        Prop last = Prop.put(level, this, "egg", egg == null ? position() : egg.position(), 0, 0.9, 0.9);
        last.fly(home.add(Hulk.CLUTCH).add(0, 0, -1.4), 80, 0);
        if (egg != null) egg.discard();
        egg = null;
    }

    @Override
    protected void gone(ServerLevel level) {
        Vec3 at = Hulk.inside(off(position()), 0) ? position() : home.add(Hulk.CLUTCH).add(0, 0, -4);
        spills(level, "yesod_find", at.add(0, 0.5, 0), 4);
        super.gone(level);
    }

    /** What she's left about, and what's shut. */
    private void clears(ServerLevel level) {
        for (Slick s : slicks) s.is.discard();
        slicks.clear();
        if (tail != null) tail.discard();
        tail = null;
        for (int k = 0; k < shut.length; k++) if (level.isLoaded(BlockPos.containing(home.add(Hulk.hatch(k))))) {
            used[k] = false;
            bars(level, k, false);
            if (levers[k] != null) levers[k].state(0);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && home != null) {
            lets();
            clears(level);
            for (Prop p : flesh) if (p != null) p.discard();
            for (Prop p : levers) if (p != null) p.discard();
            for (Prop p : new Prop[] {egg, clutch}) if (p != null) p.discard();
        }
        super.remove(reason);
    }

    @Override
    protected void alone(ServerLevel level) {
        lets();
        clears(level);
        entityData.set(HOLDS, false);
        holder = null;
        if (egg != null) egg.discard();
        egg = null;
        mist = Double.NaN;
        super.alone(level);
    }

    // ---- The egg ----

    /** Nobody has it, and it's going that way. */
    private void loose(ServerLevel level, Vec3 at, Vec3 way) {
        holder = null;
        entityData.set(HOLDS, false);
        if (egg == null || egg.isRemoved()) egg = Prop.put(level, this, "egg", at, 0, 0.9, 0.9);
        egg.setPos(at);
        egg.state(0);
        thrown = way;
        lies = 0;
    }

    private @Nullable ServerPlayer holder(ServerLevel level) {
        return holder != null && level.getPlayerByUUID(holder) instanceof ServerPlayer p ? p : null;
    }

    public boolean carries(Player p) {
        return p.getUUID().equals(holder);
    }

    private void takes(ServerLevel level) {
        holder = null;
        entityData.set(HOLDS, true);
        if (egg != null) egg.state(2);
        level.playSound(null, blockPosition(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 1.4f, 0.5f);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (held > 0 || !Blows.fair(by)) return false;
        for (int k = 0; k < levers.length; k++) if (what == levers[k]) {
            if (act() == Act.WAITS || form() == 0) says(by, "hatch");
            else if (used[k]) says(by, "jammed");
            else if (Math.abs(off(position()).z - Hulk.hatch(k).z) < 2.4 && Math.abs(off(position()).y - Hulk.floor(k)) < 3.5) says(by, "blocked");
            else {
                used[k] = true;
                bars(level, k, true);
                join(by);
            }
            return true;
        }
        if (what != egg || holds() || holder != null) return true;
        if (act() == Act.WAITS) {
            String not = level.dimension() != Abyss.LEVEL ? null : !real(level) || mist() < home.y + number("least", -9) ? "dry" : mist() > home.y + 4.5 ? "high" : Moon.tide(Yesod.time(level) + 40) > Moon.tide(Yesod.time(level)) ? "rising" : null;
            if (not != null) {
                says(by, not);
                return true;
            }
            join(by);
            begins(level);
        }
        join(by);
        holder = by.getUUID();
        sneaks = 12;
        by.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 0, false, false));
        egg.state(1);
        says(by, "carry");
        level.playSound(null, by.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 1, 0.7f);
        return true;
    }

    private void egg(ServerLevel level) {
        if (egg == null || egg.isRemoved()) {
            boolean waits = act() == Act.WAITS;
            egg = Prop.put(level, this, "egg", home.add(0, waits ? 0.7 : 0.1, 4), 0, 0.9, 0.9).state(waits ? 3 : 0);
        }
        if (act() == Act.WAITS) return;
        if (holds()) {
            egg.setPos(position().add(0, 0.4, 0));
            return;
        }
        if (holder != null) {
            ServerPlayer p = holder(level);
            if (p == null || !Blows.fair(p) || !Hulk.inside(off(p.position()), 7)) {
                loose(level, p != null && Hulk.inside(off(p.position()), -0.4) ? p.position().add(0, 0.6, 0) : egg.position(), Vec3.ZERO);
                return;
            }
            egg.setPos(p.getX(), p.getY() + p.getBbHeight() + 0.12, p.getZ());
            if (tickCount % 10 == 0) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 0, false, false));
            if (sneaks > 0) {
                if (!p.isShiftKeyDown()) sneaks--;
            } else if (p.isShiftKeyDown() && held == null) {
                loose(level, p.getEyePosition().add(p.getLookAngle().scale(0.6)).add(0, -0.4, 0), p.getLookAngle().scale(number("throw", 0.62)).add(0, 0.16, 0));
                level.playSound(null, p.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 1, 0.6f);
            }
            return;
        }
        rolls(level);
    }

    /** By itself: it falls, it stops at walls, and after a little it rolls down the ship. */
    private void rolls(ServerLevel level) {
        lies++;
        Vec3 at = egg.position();
        double y = thrown.y - 0.045;
        boolean down = !clear(level, at.add(0, Math.min(-0.06, y), 0));
        double x = thrown.x, z = thrown.z;
        if (down && y < 0) {
            y = y < -0.25 ? -y * 0.25 : 0;
            Vec3 off = off(at);
            int deck = Hulk.deck(off);
            x *= 0.86;
            z *= 0.86;
            if (lies > 40) {
                double end = deck == Hulk.DECKS - 1 ? Hulk.CLUTCH.z - 2 : Hulk.hatch(deck).z;
                z += Math.clamp((end - off.z) * 0.05, -0.006, 0.006);
                x += Math.clamp(-off.x * 0.05, -0.004, 0.004);
            }
        }
        if (!clear(level, at.add(x, 0.02, 0))) x *= -0.4;
        if (!clear(level, at.add(x, 0.02, z))) z *= -0.4;
        thrown = new Vec3(x, y, z);
        Vec3 to = at.add(thrown);
        if (clear(level, to)) egg.setPos(to);
        else if (clear(level, at.add(x, 0, z))) egg.setPos(at.add(x, 0, z));
        // Out past the bow, or anywhere it shouldn't be.
        if (Hulk.inside(off(egg.position()), 6) && !(off(egg.position()).z < -6)) return;
        egg.setPos(home.add(0, 0.1, 4));
        thrown = Vec3.ZERO;
        lies = 0;
        for (ServerPlayer p : fighters(level)) says(p, "back");
    }

    private boolean clear(ServerLevel level, Vec3 at) {
        return level.noCollision(egg, new AABB(at.x - 0.42, at.y, at.z - 0.42, at.x + 0.42, at.y + 0.85, at.z + 0.42));
    }

    /** Where it is on its deck, whoever has it. */
    private Vec3 eggAt(ServerLevel level) {
        ServerPlayer p = holder(level);
        return p != null ? p.position() : egg.position();
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        drains(level);
        things(level);
        egg(level);
        if (act() == Act.WAITS) {
            setPos(home.add(Hulk.CLUTCH).add(0, 0.2, -3));
            return;
        }
        if (act() != Act.LAYS && mist() < home.y + Hulk.floor(Hulk.DECKS - 1) + 0.4) {
            // She seals herself in with the rest, and that's that until there's another tide.
            for (ServerPlayer p : fighters(level)) {
                says(p, "sealed");
                leave(p);
            }
            sound(SoundEvents.SLIME_BLOCK_PLACE, 3, 0.4f);
            alone(level);
            return;
        }
        slicks(level);
        if (form() == 0 && left() <= floor() + 0.001f && act() != Act.CHANGES) {
            lets();
            act(Act.CHANGES);
        }
        if (tickCount % 5 == 0 && act() != Act.LAYS) level.sendParticles(ParticleTypes.CLOUD, getX(), Math.min(getY() + 1, mist()), getZ(), 1, 0.8, 0.1, 0.8, 0.01);
        switch (act()) {
            case LURKS -> lurks(level);
            case LUNGES -> lunges(level);
            case FETCHES -> fetches(level);
            case CARRIES -> carries(level);
            case GUARDS -> guards(level);
            case CRAWLS -> crawls(level);
            case TAILS -> tails(level);
            case DROPS -> {
                if (since >= DROP) act(form() == 0 ? Act.LURKS : Act.RACES);
            }
            case CHANGES -> changes(level);
            case RACES -> races(level);
            case SHOULDERS -> shoulders(level);
            case SLIDES -> slides(level);
            case RINGS -> rings(level);
            case LAYS -> lays(level);
            default -> {}
        }
        if (!isRemoved() && act() != Act.WAITS) body(level);
        if (held != null && held.isRemoved()) held = null;
    }

    private void things(ServerLevel level) {
        if (clutch == null || clutch.isRemoved()) clutch = Prop.put(level, this, "clutch", home.add(Hulk.CLUTCH), 0, 0.1, 0.1);
        for (int k = 0; k < levers.length; k++) if (levers[k] == null || levers[k].isRemoved()) levers[k] = Prop.put(level, this, "lever", home.add(Hulk.hatch(k)).add(2.4, 0, -1.4), 0, 0.7, 1.4);
    }

    @Override
    public void begins(ServerLevel level) {
        mist = Double.isNaN(mist) ? home.y - 0.5 : mist;
        if (egg != null) egg.state(0);
        act(Act.LURKS);
        rests = 30;
        level.playSound(null, home.x, home.y - 4, home.z + 10, SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 3, 0.5f);
    }

    // ---- Getting about in there ----

    /** So far over the floor of a deck is the middle of her. */
    private static final double BELLY = 0.25;

    /** Goes somewhere by way of the hatches. Returns whether she's there, or stops short at a grating. */
    private boolean swims(Vec3 to, double pace) {
        Vec3 off = off(position()), want = off(to);
        int in = Hulk.deck(off), on = Hulk.deck(want);
        Vec3 next = to;
        if (in < on) {
            Vec3 h = Hulk.hatch(in).add(0, BELLY, 0);
            if (off.subtract(h).horizontalDistance() > 0.5) next = home.add(h);
            else if (shut[in]) {
                if (act() != Act.SHOULDERS) {
                    from = position();
                    act(Act.SHOULDERS);
                }
                return false;
            } else next = home.add(h.x, Hulk.floor(on > in ? in + 1 : in) + BELLY, h.z);
        } else if (in > on) {
            Vec3 h = Hulk.hatch(in - 1);
            Vec3 under = new Vec3(h.x, Hulk.floor(in) + BELLY, h.z);
            next = home.add(off.subtract(under).horizontalDistance() > 0.5 ? under : h.add(0, BELLY, 0));
            // One that's shut is no way up, and she isn't going to want to: she breaks it.
            if (shut[in - 1] && level() instanceof ServerLevel l) bars(l, in - 1, false);
        }
        return heads(next, pace) && in == on;
    }

    /** Straight there. */
    private boolean heads(Vec3 to, double pace) {
        Vec3 left = to.subtract(position());
        if (left.length() > 0.02) heading = left.normalize();
        if (left.horizontalDistance() > 0.05) turn(Zone.yaw(left), 24);
        if (left.length() <= pace) {
            setPos(to);
            return true;
        }
        setPos(position().add(heading.scale(pace)));
        return false;
    }

    /** Where she waits: in the mist, as near under the egg as there is. */
    private Vec3 under(ServerLevel level) {
        int k = Math.max(wet(), Hulk.deck(off(eggAt(level))));
        Vec3 e = off(eggAt(level));
        double sway = Math.sin(tickCount * 0.05) * 3;
        Vec3 at = Hulk.within(k, new Vec3(e.x * 0.6 + sway, Hulk.floor(k) + BELLY, e.z + Math.cos(tickCount * 0.05) * 2), 1.6);
        return home.add(at);
    }

    private double over(ServerLevel level) {
        return eggAt(level).y - mist();
    }

    // ---- While they have it ----

    private void lurks(ServerLevel level) {
        Vec3 to = under(level);
        swims(to, Math.max(number("swims", 0.32), to.distanceTo(position()) / 30));
        if (act() != Act.LURKS || since < Math.max(16, rests)) return;
        ServerPlayer has = holder(level);
        // Not while it's in the air, or going too fast to judge.
        if (has == null && thrown.horizontalDistance() > 0.08) return;
        double over = over(level);
        ServerPlayer on = grated(level);
        boolean tails = on != null && !tailed && random.nextInt(3) == 0;
        if (tails) {
            tails(on);
            return;
        }
        tailed = false;
        if (over < 0.2 && has == null) act(Act.GUARDS);
        else if (over < REACH) lunges();
        else act(Act.CRAWLS);
    }

    /** Back into the mist, and a breath before the next. */
    private void lurks() {
        rests = ticks("rests", 34);
        act(Act.LURKS);
    }

    private void lunges() {
        ServerLevel level = (ServerLevel) level();
        Vec3 e = eggAt(level), off = off(e);
        int k = Hulk.deck(off);
        // Out of the hatch at the end of its deck, unless she's on that deck already.
        from = Hulk.deck(off(position())) == k ? position() : home.add(Hulk.hatch(k)).add(0, BELLY, 0);
        goal = home.add(Hulk.within(k, new Vec3(off.x, Hulk.floor(k) + BELLY, off.z), 1.1));
        act(Act.LUNGES);
        mark(level, Zone.lane(new Vec3(from.x, home.y + Hulk.floor(k), from.z), new Vec3(goal.x, home.y + Hulk.floor(k), goal.z), 2.6), LUNGE);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 2.4f, 0.7f);
    }

    private void lunges(ServerLevel level) {
        if (since < LUNGE) {
            // What's under the floor comes up to it.
            Vec3 left = from.subtract(position());
            if (left.length() > 0.1) setPos(position().add(left.scale(1.0 / (LUNGE - since))));
            face(goal, 40);
            level.sendParticles(ParticleTypes.CLOUD, from.x, from.y + 0.6, from.z, 4, 0.8, 0.3, 0.8, 0.05);
            return;
        }
        if (since <= BITES) {
            setPos(from.lerp(goal, (since - LUNGE + 1) / (double) (BITES - LUNGE + 1)));
            turn(Zone.yaw(goal.subtract(from)));
        }
        if (since == BITES) {
            sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.4f, 0.5f);
            Zone z = Zone.lane(from, goal, 2.6).tall(1, 2.6);
            Zone jaws = Zone.disc(goal, 1.9).tall(1, 2.6);
            ServerPlayer has = holder(level), first = null;
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && (z.holds(p) || jaws.holds(p))) {
                hit(level, p, number("lunge", 4), true);
                if (jaws.holds(p) && (p == has || first == null)) first = p;
            }
            // A shield's no help against being swallowed.
            if (first != null && first.isAlive()) {
                if (first == has) loose(level, first.position().add(0, 0.8, 0), new Vec3(0, 0.2, 0));
                held = Seat.take(level, this, first, goal, "jaws");
                if (held != null) says(first, "held");
            }
        }
        if (held != null) {
            Vec3 back = from.subtract(goal).multiply(1, 0, 1);
            back = back.length() < 0.1 ? new Vec3(0, 0, 1) : back.normalize();
            double drag = Math.clamp((since - INNER) / 14.0, 0, 1) * Math.min(4, from.subtract(goal).horizontalDistance());
            setPos(goal.add(back.scale(drag)));
            held.setPos(getX() - back.x * 1.1, home.y + Hulk.floor(Hulk.deck(off(goal))) + 0.3, getZ() - back.z * 1.1);
            if (since == INNER) {
                again();
                sound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 1.4f);
                if (held.rider() != null) hit(level, held.rider(), number("inner", 3), false);
            }
        }
        if (since < (held == null && since > BITES + 14 ? 0 : LETS)) return;
        lets();
        if (holder == null && !holds() && egg.position().distanceTo(position()) < 5) act(Act.FETCHES);
        else if (form() > 0) {
            raceRests = 30;
            act(Act.RACES);
        } else lurks();
    }

    /** The first tick she has it by. */
    private int lifted;

    private void fetches(ServerLevel level) {
        if (holder != null) {
            if (form() > 0) act(Act.RACES);
            else lurks();
            return;
        }
        if (since == 1) lifted = -1;
        Vec3 e = egg.position();
        if (lifted < 0) {
            if (!swims(new Vec3(e.x, home.y + Hulk.floor(Hulk.deck(off(e))) + BELLY, e.z), 0.22) && since < 160) return;
            if (act() != Act.FETCHES) return;
            lifted = since;
            sound(SoundEvents.SLIME_SQUISH, 1.6f, 0.5f);
        }
        egg.setPos(position().add(heading.x * 0.6, 0.3, heading.z * 0.6));
        thrown = Vec3.ZERO;
        if (since < lifted + LIFT) return;
        takes(level);
        act(form() > 0 ? Act.RACES : Act.CARRIES);
    }

    private void carries(ServerLevel level) {
        if (!holds()) {
            lurks();
            return;
        }
        int k = Math.max(wet(), Hulk.deck(off(position())));
        Vec3 at = home.add(0, Hulk.floor(k) + BELLY, Hulk.RUN * k + 4.5);
        if (!swims(at, number("carries", 0.14))) return;
        loose(level, position().add(0, 0, 0), Vec3.ZERO);
        act(Act.GUARDS);
    }

    private void guards(ServerLevel level) {
        Vec3 e = egg.position();
        if (holder != null) {
            if (since > 10) lunges();
            return;
        }
        if (over(level) > 0.6) {
            // Left dry.
            lurks();
            return;
        }
        double a = tickCount * 0.02;
        Vec3 off = off(e);
        int k = Hulk.deck(off);
        swims(home.add(Hulk.within(k, new Vec3(off.x + Math.cos(a) * 2.6, Hulk.floor(k) + BELLY, off.z + Math.sin(a) * 2.6), 1.4)), 0.16);
        ServerPlayer on = since > 60 && since % 40 == 0 && !tailed ? grated(level) : null;
        if (on != null) tails(on);
        else if (since % 40 == 20) tailed = false;
    }

    private void crawls(ServerLevel level) {
        Vec3 e = eggAt(level);
        int k = Hulk.deck(off(e));
        slides(level, position());
        swims(new Vec3(e.x, home.y + Hulk.floor(k) + BELLY, e.z), number("crawls", 0.1));
        if (since % 30 == 1) sound(SoundEvents.SLIME_BLOCK_STEP, 1.6f, 0.5f);
        if (Hulk.deck(off(position())) == k && e.subtract(position()).horizontalDistance() < 7) lunges();
        else if (over(level) < REACH - 1 || since > 600) lurks();
    }

    // ---- Up through the gratings ----

    /** Somebody who's standing on one with room under it, over her. */
    private @Nullable ServerPlayer grated(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (grate(p) >= 0) return p;
        return null;
    }

    /** Which it is, or -1. */
    private int grate(ServerPlayer p) {
        Vec3 off = off(p.position());
        int k = Hulk.deck(off);
        if (k == Hulk.DECKS - 1 || Math.abs(off.y - Hulk.floor(k)) > 0.6 || home.y + Hulk.floor(k) < mist() - 1) return -1;
        for (int n = 0; n < 3; n++) {
            Vec3 d = off.subtract(Hulk.grate(k, n));
            if (Math.max(Math.abs(d.x), Math.abs(d.z)) < 2) return n;
        }
        return -1;
    }

    private void tails(ServerPlayer on) {
        row = Hulk.deck(off(on.position()));
        tailWas = grate(on);
        rows = random.nextInt(3) == 0;
        tailed = true;
        act(Act.TAILS);
    }

    private void tails(ServerLevel level) {
        int many = rows ? 3 : 1;
        for (int n = 0; n < many; n++) {
            int which = rows ? off(position()).x < 0 ? n : 2 - n : tailWas, start = 1 + n * ROW;
            Vec3 at = home.add(Hulk.grate(row, which));
            if (since == start) {
                mark(level, Zone.disc(at, 1.6), TAIL);
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 20, 0.7, 0.1, 0.7, 0.04);
            }
            if (since != start + TAIL) continue;
            if (tail != null) tail.discard();
            tail = Prop.put(level, this, "tail", at, getYRot(), 1.2, 3);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.HOSTILE, 1.6f, 0.7f);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(at, 1.6).holds(p) && hit(level, p, number(rows ? "row" : "tail", rows ? 2 : 3), true)) Blows.push(p, p.position().subtract(at), 0.4, 0.5);
        }
        if (since < 1 + many * ROW + TAIL + 14) return;
        if (tail != null) tail.discard();
        tail = null;
        if (form() > 0) act(Act.RACES);
        else lurks();
    }

    // ---- What she leaves on the boards ----

    private void slides(ServerLevel level, Vec3 at) {
        if (off(at).z < 0 || at.y < mist()) return;
        int k = Hulk.deck(off(at));
        Vec3 on = new Vec3(at.x, home.y + Hulk.floor(k), at.z);
        // Not where there's no floor.
        if (on.subtract(home.add(Hulk.hatch(k))).horizontalDistance() < 2) return;
        for (Slick s : slicks) if (s.at.distanceToSqr(on) < 1.7 * 1.7) return;
        slicks.add(new Slick(on, tickCount + ticks("slick", SLICK), Prop.put(level, this, "slick", on, getYRot(), 0.1, 0.1)));
    }

    public boolean slick(Vec3 at) {
        for (Slick s : slicks) if (Math.abs(at.y - s.at.y) < 0.6 && at.subtract(s.at).horizontalDistance() < 1.3) return true;
        return false;
    }

    private void slicks(ServerLevel level) {
        slicks.removeIf(s -> {
            if (s.until > tickCount) return false;
            s.is.discard();
            return true;
        });
        if (slicks.isEmpty()) return;
        for (ServerPlayer p : fighters(level)) {
            var keys = p.getLastClientInput();
            if (!p.onGround() || keys.forward() || keys.backward() || keys.left() || keys.right() || !slick(p.position())) continue;
            p.setDeltaMovement(p.getDeltaMovement().x, p.getDeltaMovement().y, 0.09);
            p.syncVelocity = true;
        }
    }

    // ---- When she has it ----

    private void changes(ServerLevel level) {
        if (since == 1) sound(SoundEvents.ELDER_GUARDIAN_CURSE, 2, 0.5f);
        if (since < CHANGE - 16) {
            Vec3 e = eggAt(level);
            double left = Math.max(1, CHANGE - 16 - since);
            Vec3 at = new Vec3(e.x, home.y + Hulk.floor(Hulk.deck(off(e))) + BELLY, e.z);
            swims(at, Math.max(0.3, at.distanceTo(position()) * 1.8 / left));
        }
        if (since == CHANGE - 16) {
            // It's let go of, and nobody's the worse for it.
            ServerPlayer p = holder(level);
            if (p != null) Blows.push(p, p.position().subtract(position()), 0.5, 0.2);
            if (holder != null) loose(level, eggAt(level).add(0, 0.6, 0), Vec3.ZERO);
            Vec3 e = egg.position();
            setPos(e.x, home.y + Hulk.floor(Hulk.deck(off(e))) + BELLY, e.z);
            takes(level);
        }
        if (since < CHANGE) return;
        form(1);
        raceRests = 40;
        for (ServerPlayer p : fighters(level)) says(p, "races");
        act(Act.RACES);
    }

    private void races(ServerLevel level) {
        raceRests--;
        if (!holds()) {
            // It's the egg first, whatever else.
            Vec3 e = eggAt(level);
            int k = Hulk.deck(off(e));
            swims(new Vec3(e.x, home.y + Hulk.floor(k) + BELLY, e.z), number("returns", 0.18));
            if (act() != Act.RACES || Hulk.deck(off(position())) != k) return;
            if (holder == null && egg.position().distanceTo(position()) < 3) act(Act.FETCHES);
            else if (since > 24 && e.subtract(position()).horizontalDistance() < 7) lunges();
            return;
        }
        slides(level, position());
        if (raceRests <= 0 && attacks(level)) return;
        if (since % 40 == 1) sound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 1.4f, 0.6f);
        if (swims(home.add(Hulk.CLUTCH).add(0, BELLY, -2), number("races", 0.075))) act(Act.LAYS);
    }

    private boolean attacks(ServerLevel level) {
        Vec3 off = off(position());
        int k = Hulk.deck(off);
        for (ServerPlayer p : fighters(level)) {
            Vec3 at = off(p.position());
            if (Hulk.deck(at) != k) continue;
            Vec3 h = Hulk.hatch(k);
            // In the way of where she's going, by the hatch or on the way to it.
            if (k < Hulk.DECKS - 1 && !shut[k] && at.subtract(h).horizontalDistance() < 2.6 && off.subtract(h).horizontalDistance() < 7) {
                goal = home.add(h);
                from = position();
                act(Act.RINGS);
                mark(level, Zone.disc(goal, 2.7).tall(5, 3), RING);
                return true;
            }
            if (at.z > off.z + 2 && at.z - off.z < 10) {
                from = position();
                Vec3 way = at.subtract(off).multiply(1, 0, 1).normalize();
                goal = home.add(Hulk.within(k, off.add(way.scale(9)), 1.3));
                act(Act.SLIDES);
                mark(level, Zone.lane(new Vec3(from.x, home.y + Hulk.floor(k), from.z), new Vec3(goal.x, home.y + Hulk.floor(k), goal.z), 2.8), SLIDE);
                return true;
            }
        }
        ServerPlayer on = tailed || random.nextInt(4) > 0 ? null : grated(level);
        if (on != null) {
            tails(on);
            return true;
        }
        tailed = false;
        raceRests = 20;
        return false;
    }

    private void shoulders(ServerLevel level) {
        int k = Hulk.deck(off(position()));
        if (k == Hulk.DECKS - 1 || !shut[k]) {
            act(Act.RACES);
            return;
        }
        // Wound up against it, and her weight on it every second or so.
        double push = Math.sin(since * 0.16);
        double a = since * 0.05;
        Vec3 h = home.add(Hulk.hatch(k)).add(Math.cos(a) * 1.1, BELLY + 0.35 + 0.3 * push, Math.sin(a) * 1.1);
        setPos(position().lerp(h, 0.2));
        turn(Zone.yaw(new Vec3(-Math.sin(a), 0, Math.cos(a))), 20);
        if (since % 40 == 20) {
            level.playSound(null, blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 1.6f, 0.4f);
            level.sendParticles(ParticleTypes.WAX_OFF, h.x, h.y, h.z, 12, 1.2, 0.2, 1.2, 0.1);
        }
        if (since < ticks("shoulders", SHOULDER)) return;
        bars(level, k, false);
        raceRests = 30;
        act(Act.RACES);
    }

    private void slides(ServerLevel level) {
        Vec3 way = goal.subtract(from).normalize();
        if (since == 1) sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2.4f, 0.4f);
        if (since < SLIDE) {
            setPos(from.subtract(way.scale(1.6 * since / SLIDE)));
            turn(Zone.yaw(way), 30);
            return;
        }
        if (since <= SLID) {
            setPos(from.subtract(way.scale(1.6)).lerp(goal, (since - SLIDE + 1) / (double) (SLID - SLIDE + 1)));
            slides(level, position());
            Zone z = Zone.lane(from, goal, 2.8).tall(1, 2.4);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p) && off(p.position()).z < off(position()).z + 2 && hit(level, p, number("slide", 5), true)) Blows.push(p, new Vec3(0, 0, 1), 1, 0.3);
        }
        if (since == SLIDE) sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2.4f, 0.6f);
        if (since < SLID + LIES) return;
        raceRests = ticks("race_rests", 60);
        act(Act.RACES);
    }

    /** Round a hatch, and in. */
    private void rings(ServerLevel level) {
        double t = Math.min(1, since / (double) RING), r = Math.max(1.5, 4 - 2.5 * t * t), a = Math.atan2(from.z - goal.z, from.x - goal.x) + since * 0.3 * (since < RING ? 1 : 0.2);
        Vec3 at = goal.add(Math.cos(a) * r, BELLY, Math.sin(a) * r);
        setPos(position().lerp(at, Math.min(1, since / 8.0)));
        turn(Zone.yaw(new Vec3(-Math.sin(a), 0, Math.cos(a))), 60);
        if (since % 10 == 1 && since < RING) sound(SoundEvents.SLIME_SQUISH, 1.6f, 0.5f + since * 0.01f);
        if (since == RING) {
            sound(SoundEvents.RAVAGER_ATTACK, 2.4f, 0.6f);
            Zone z = Zone.disc(goal, 2.7).tall(5, 3);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) hit(level, p, number("ring", 5), true);
        }
        if (since < RING_ENDS) return;
        raceRests = ticks("race_rests", 60);
        act(Act.RACES);
    }

    /** Home. There's nothing more to be done about it, and nothing that needs doing. */
    private void lays(ServerLevel level) {
        Vec3 c = home.add(Hulk.CLUTCH);
        if (since == 1) {
            for (ServerPlayer p : fighters(level)) says(p, "home");
            clears(level);
        }
        if (since == 20) {
            loose(level, c.add(0, 0.2, -1.4), Vec3.ZERO);
            sound(SoundEvents.TURTLE_LAY_EGG, 2, 0.6f);
        }
        double a = Math.min(LAY, since) * 0.075 - Math.PI / 2;
        setPos(position().lerp(new Vec3(c.x + Math.cos(a) * 2.5, c.y + BELLY, c.z - 1 + Math.sin(a) * 2.1), 0.2));
        turn(Zone.yaw(new Vec3(-Math.sin(a), 0, Math.cos(a))), 30);
        if (since > LAY && since % 6 == 0) level.sendParticles(ParticleTypes.ITEM_SLIME, c.x, c.y + 1, c.z - 1, 14, 2, 0.8, 2, 0);
        if (since == LAY) {
            spills(level, "yesod_find", c.add(0, 0.6, -6), 4);
            beaten(level);
        }
        if (since >= LAID) discard();
    }
}
