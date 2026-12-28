package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Glutton (chesed-fights.md section 6). It begs. What it swallows burns all the way down its neck, and what's in it is all the health it
 * has: thirty things at most. Fed or refused, the neck comes down where it can be struck.
 */
public class Glutton extends Fight<Glutton.Act> {
    public enum Act { GRAZES, STANDS, PLEA, UPWARD, BITES, NUZZLE, SNATCH, SWALLOW, THRASH, GAPE, FLOP, ROLL, SOBS, ENDS }

    private static final EntityDataAccessor<Float> OUT = SynchedEntityData.defineId(Glutton.class, EntityDataSerializers.FLOAT), UP = SynchedEntityData.defineId(Glutton.class, EntityDataSerializers.FLOAT);
    public static final int MOST = 30, ASKS = 18, PLEADS = 68, LOCKS = 10, NUZZLES = 16, SNATCHES = 16, LASHES = 19, TIPS = 28, ROLLS = 48, LIES = 12, BEGS = 40, END = 130;
    /** What came from somebody who died here, and what came from anything else that did. */
    private static final String KEPT = "darktorch_kept", MEAT = "darktorch_meat";

    /** Everything in it that isn't ash. */
    private final List<ItemStack> held = new ArrayList<>();
    private final Prop[] neck = new Prop[3];
    private @Nullable Prop head, lump;
    private @Nullable UUID on;
    private @Nullable ItemEntity prey;
    private @Nullable BlockPos rod, seen;
    private Vec3 from = Vec3.ZERO, aim = Vec3.ZERO;
    private double spot = 0.25;
    private float onLump, onNeck;
    private int rest, sulks, sulkRest, idle, volleys, volley, rodAt = -1000, sobs = 40;
    private boolean fresh = true, ash, got;
    private Act last = Act.PLEA;

    public Glutton(EntityType<? extends Glutton> type, Level level) {
        super(type, level, "glutton", Act.class, BossEvent.BossBarColor.WHITE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OUT, 4f).define(UP, 2f);
    }

    @Override
    protected String song() {
        return "glutton";
    }

    @Override
    protected int music() {
        return act() == Act.GRAZES || act() == Act.ENDS ? darktorch.music.MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0xE8B070;
    }

    @Override
    protected double burst() {
        return number("burst", 0.045);
    }

    // ---- How big it is ----

    /** Its belly, for how much is in it: 1 is all it can hold. */
    public static double belly(double left) {
        return 0.55 + 0.45 * left;
    }

    /** Where its neck begins, over its feet. */
    public static double chest(double left) {
        return (9 + 57 * belly(left)) / 16;
    }

    /** How far its head has gone to where it's reaching, from 0 to 1. */
    public static double reach(Act act, double t) {
        return switch (act) {
            case PLEA, UPWARD -> ease(t / ASKS) * (1 - ease((t - PLEADS) / 8));
            case BITES -> 1 - ease((t - 6) / 14);
            case NUZZLE -> ease(t / NUZZLES) * (1 - ease((t - NUZZLES - 8) / 10));
            case SNATCH -> ease((t - 12) / 4) * (1 - ease((t - SNATCHES - 4) / 10));
            case SWALLOW -> ease(t / 8);
            case THRASH -> 1 - ease(t / 6);
            default -> 0;
        };
    }

    private static double ease(double x) {
        x = Math.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    public float out() {
        return entityData.get(OUT);
    }

    public float up() {
        return entityData.get(UP);
    }

    private int things() {
        return Math.round(left() * MOST);
    }

    private void holds(int things) {
        setHealth(getMaxHealth() * things / MOST);
        form(things > 20 ? 2 : things > 10 ? 1 : 0);
        fresh = false;
    }

    /** How long a mouthful takes to go down. */
    public static int swallows(int form) {
        return 40 + 20 * form;
    }

    public static int flops(int form) {
        return 20 + 8 * form;
    }

    private static int lies(int form) {
        return 30 + 10 * form;
    }

    // ---- What it eats ----

    private boolean food(ItemEntity i) {
        if (!i.isAlive() || i.getItem().isEmpty()) return false;
        var tag = i.getPersistentData();
        // Never what somebody had on them when they died, nor what belongs to somebody who only came to watch.
        if (tag.getBooleanOr(KEPT, false) || i.getOwner() instanceof Player p && act() != Act.GRAZES && !joined(p)) return false;
        return tag.getBooleanOr(MEAT, false) || i.getItem().has(DataComponents.FOOD);
    }

    private @Nullable ItemEntity food(ServerLevel level, double within) {
        ItemEntity best = null;
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(within, 4, within), this::food)) if (i.onGround() && (best == null || i.distanceToSqr(this) < best.distanceToSqr(this))) best = i;
        return best;
    }

    /** Bread's ash by the time it's down. Anything else is still what it was. */
    private void keep(ItemStack s) {
        if (s.isEmpty() || s.has(DataComponents.FOOD) && !s.is(AbyssBlocks.MANNA.get())) return;
        held.add(s.copy());
    }

    private void eats(ServerLevel level, ItemEntity i) {
        keep(i.getItem());
        level.sendParticles(ParticleTypes.POOF, i.getX(), i.getY() + 0.2, i.getZ(), 4, 0.1, 0.1, 0.1, 0.01);
        i.discard();
    }

    /** Everything it held, on the ground, once. */
    private void spill(ServerLevel level) {
        for (ItemStack s : held) {
            ItemEntity i = new ItemEntity(level, getX(), getY() + 1, getZ(), s);
            i.getPersistentData().putBoolean(KEPT, true);
            level.addFreshEntity(i);
        }
        held.clear();
    }

    private void swallow() {
        ash = false;
        onLump = 0;
        act(Act.SWALLOW);
        bends(4.8, 2.4);
        sound(SoundEvents.GENERIC_EAT.value(), 2.4f, 0.4f);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what != head || act() != Act.PLEA && act() != Act.UPWARD || since < LOCKS || !joined(by)) return false;
        ItemStack hand = by.getMainHandItem();
        if (!hand.has(DataComponents.FOOD)) return false;
        keep(hand.copyWithCount(1));
        hand.consume(1, by);
        swallow();
        return true;
    }

    // ---- Its neck ----

    private void bends(double out, double up) {
        entityData.set(OUT, (float) out);
        entityData.set(UP, (float) up);
    }

    /** Where its head is over its feet: how far out before it, and how far up. */
    private Vec3 tip() {
        double base = chest(left()), t = since;
        double out = 1.8, up = base + 4;
        switch (act()) {
            case GAPE -> {
                out = 0.4;
                up = base + 4.6;
            }
            case FLOP -> {
                int f = flops(form());
                double down = ease((t - f + 4) / 4) * (1 - ease((t - f - lies(form())) / LIES));
                out += (base + 4.6 - out) * down;
                up += (1 - up) * down;
            }
            case ROLL -> {
                double down = ease((t - TIPS) / 5) * (1 - ease((t - ROLLS) / 10));
                out += (1.5 - out) * down;
                up += (1.5 - up) * down;
            }
            case SOBS -> {
                double down = ease(t / 8) * (1 - ease((t - sobs + 6) / 6));
                out += (3.6 - out) * down;
                up += (base + 1 - up) * down;
            }
            default -> {
                double w = reach(act(), t);
                out += (out() - out) * w;
                up += (up() - up) * w;
            }
        }
        return new Vec3(out, up, 0);
    }

    private Vec3 at(double out, double up) {
        return position().add(way().scale(out)).add(0, up, 0);
    }

    private void neck(ServerLevel level) {
        if (head == null || head.isRemoved()) {
            head = Prop.put(level, this, "head", position(), 0, 1.7, 1.5);
            for (int k = 0; k < 3; k++) neck[k] = Prop.put(level, this, "neck", position(), 0, 1.2, 1.4);
        }
        Vec3 tip = tip();
        boolean flat = act() == Act.FLOP || act() == Act.ROLL;
        double base = flat ? Math.min(chest(left()), 0.6 + tip.y * 0.7) : chest(left()) + 0.4, root = act() == Act.FLOP ? Math.max(0.3, tip.x - 4.6) : 0.3;
        head.setPos(at(tip.x, tip.y - 0.75));
        for (int k = 0; k < 3; k++) {
            double f = (k + 0.6) / 3.3;
            neck[k].setPos(at(root + (tip.x - root) * f, base + (tip.y - base) * f - 0.7));
        }
        if (act() != Act.SWALLOW) {
            if (lump != null) lump.discard();
            lump = null;
            return;
        }
        if (lump == null) lump = Prop.put(level, this, "lump", position(), 0, 1.8, 1.8);
        double f = 1 - Math.clamp((since - 4.0) / (swallows(form()) - 6), 0, 1);
        Vec3 there = at(root + (tip.x - root) * f, base + (tip.y - base) * f);
        lump.setPos(there.add(0, -0.9, 0));
        if (!ash && since % 3 == 0) level.sendParticles(ParticleTypes.FLAME, there.x, there.y, there.z, 3, 0.4, 0.4, 0.4, 0.01);
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (act() == Act.GRAZES || act() == Act.ENDS) return hurtServer(level, source, damage);
        boolean mouth = what == head && (act() == Act.PLEA && since >= LOCKS || act() == Act.UPWARD && since >= LOCKS);
        spot = what == lump ? 1.5 : 1;
        float had = left();
        boolean took = hurtServer(level, source, damage);
        spot = 0.25;
        float lost = (float) ((had - left()) * pool());
        onNeck += lost;
        if (what == lump && !ash && (onLump += lost) >= number("ash", 45)) {
            ash = true;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, what.getX(), what.getY() + 0.9, what.getZ(), 30, 0.5, 0.5, 0.5, 0.02);
            sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.6f);
        }
        if (mouth && took) refused(level);
        return took;
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.SOBS && sobs == 40 || act() == Act.ENDS ? 0 : spot;
    }

    @Override
    protected float floor() {
        return form() > 0 ? form() / 3f : 0.003f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof ServerPlayer p && Blows.fair(p) && act() == Act.GRAZES) {
            join(p);
            starts();
        }
        // Struck on the belly it takes offence.
        if (spot < 1 && source.getEntity() instanceof ServerPlayer && sulks == 0 && sulkRest <= 0) {
            sulks = 2;
            sulkRest = ticks("sulk_rest", 200);
        }
        return super.hurtServer(level, source, amount);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        starts();
    }

    private void starts() {
        if (act() != Act.GRAZES) return;
        rest = 20;
        act(Act.STANDS);
        sound(SoundEvents.CAMEL_HURT, 2.4f, 0.5f);
    }

    @Override
    protected void fight(ServerLevel level) {
        if (fresh) {
            double r = random.nextDouble();
            holds(r < 0.6 ? 10 : r < 0.9 ? 20 : 30);
        }
        // Off the edge of its island it's soon back.
        if (home != null && getY() < home.y - 14) {
            teleportTo(home.x, home.y + 0.2, home.z);
            if (act() != Act.GRAZES) sit(20);
        }
        neck(level);
        if (act() == Act.GRAZES) {
            grazes(level);
            return;
        }
        rest--;
        sulkRest--;
        rods(level);
        boolean quiet = act() == Act.STANDS || act() == Act.GAPE || act() == Act.PLEA || act() == Act.UPWARD || act() == Act.FLOP && since > flops(form()) + lies(form()) || act() == Act.SWALLOW && ash;
        if (quiet && form() > 0 && left() <= form() / 3f + 0.002f) sob(40);
        if (left() <= 0.0045f && act() != Act.ENDS && act() != Act.ROLL && !(act() == Act.FLOP && since < flops(form()))) act(Act.ENDS);
        ServerPlayer foe = foe(level);
        switch (act()) {
            case STANDS -> stands(level, foe);
            case PLEA, UPWARD -> asks(level);
            case BITES -> bites(level);
            case NUZZLE -> nuzzles(level);
            case SNATCH -> snatches(level);
            case SWALLOW -> {
                stand();
                if (since < swallows(form())) return;
                if (!ash) mend(pool() / MOST);
                sound(SoundEvents.CAMEL_EAT, 2.4f, 0.4f);
                act(Act.THRASH);
            }
            case THRASH -> thrashes(level);
            case GAPE -> gapes(level);
            case FLOP -> flops(level);
            case ROLL -> rolls(level);
            case SOBS -> {
                stand();
                if (since % 12 == 1) sound(SoundEvents.CAMEL_AMBIENT, 2, 0.5f);
                if (since < sobs) return;
                if (sobs == 40) {
                    form(form() - 1);
                    level.sendParticles(ParticleTypes.POOF, getX(), getY() + 2, getZ(), 40, 1.4, 1, 1.4, 0.05);
                    sit(10);
                } else act(Act.FLOP);
            }
            case ENDS -> ends(level);
            default -> {}
        }
    }

    private void sob(int ticks) {
        sobs = ticks;
        act(Act.SOBS);
    }

    private void sit(int after) {
        rest = after;
        act(Act.STANDS);
    }

    /** Before anybody strikes it, it goes about eating what's lying in the rain. */
    private void grazes(ServerLevel level) {
        stand();
        ItemEntity i = food(level, 24);
        if (i == null) {
            if (++idle > ticks("idles", 2400)) {
                spill(level);
                gone(level);
                discard();
            } else if (since % 120 == 60) sound(SoundEvents.CAMEL_AMBIENT, 1.6f, 0.5f);
            return;
        }
        idle = 0;
        if (i.position().subtract(position()).horizontalDistance() > 3.2) {
            walk(i.position(), number("pace", 0.13), 6);
            return;
        }
        if (since % 40 != 0) return;
        eats(level, i);
        if (things() < MOST) mend(pool() / MOST);
        sound(SoundEvents.GENERIC_EAT.value(), 2, 0.4f);
    }

    /** It goes home hungry with whatever's in it, and stays about. */
    @Override
    protected void alone(ServerLevel level) {
        act(Act.GRAZES);
        sulks = 0;
        volleys = 0;
        idle = 0;
    }

    private void stands(ServerLevel level, @Nullable ServerPlayer foe) {
        stand();
        if (since == 0 || foe == null) return;
        double d = foe.position().subtract(position()).horizontalDistance();
        BlockPos near = seen;
        if (near != null && form() < 2) {
            // Bolts that go to a rod leave nothing to eat.
            Vec3 off = position().subtract(Vec3.atBottomCenterOf(near)).multiply(1, 0, 1);
            if (off.length() < 8 && off.length() > 0.1 && since < 60) {
                steps(level, off.normalize(), number("pace", 0.13));
                face(foe.position(), 8);
                return;
            }
        }
        face(foe.position(), 8);
        if (rest > 0) return;
        if (rod != null) {
            act(Act.SNATCH);
            return;
        }
        ItemEntity i = food(level, 16);
        if (i != null) {
            double far = i.position().subtract(position()).horizontalDistance();
            if (far < 9.5) {
                prey = i;
                act(Act.SNATCH);
                return;
            }
            if (form() < 2 && steps(level, i.position().subtract(position()).multiply(1, 0, 1).normalize(), number("pace", 0.13))) return;
        }
        on = foe.getUUID();
        if (sulks > 0) {
            sulks--;
            presses(foe, d);
            return;
        }
        if (aloft(foe) && up(foe) > 14 && foe.getY() > getY() + 4 && d < 9) {
            act(last = Act.UPWARD);
            return;
        }
        if (foe.isBlocking() && d < 7 && last != Act.NUZZLE) {
            act(last = Act.NUZZLE);
            return;
        }
        if (d > 8) {
            if (form() == 2 || form() == 1 && random.nextInt(60) == 0) {
                aim = foe.position();
                act(Act.ROLL);
            } else steps(level, foe.position().subtract(position()).multiply(1, 0, 1).normalize(), number("pace", 0.13));
            return;
        }
        // Twice running it has asked nicely.
        if (last == Act.PLEA && form() > 0 && random.nextInt(3) == 0) {
            last = Act.ROLL;
            presses(foe, d);
            return;
        }
        act(last = Act.PLEA);
    }

    private void presses(ServerPlayer foe, double d) {
        aim = foe.position();
        act(form() > 0 && (d > 8 || random.nextInt(3) == 0) ? Act.ROLL : Act.FLOP);
    }

    /** One step, if there's ground there. */
    private boolean steps(ServerLevel level, Vec3 way, double pace) {
        if (!stands(level, position().add(way.scale(2)))) return false;
        turn(Zone.yaw(way), 8);
        push(way, pace);
        return true;
    }

    private boolean stands(ServerLevel level, Vec3 at) {
        Vec3 on = ground(level, new Vec3(at.x, getY(), at.z));
        BlockPos p = BlockPos.containing(on.x, on.y - 0.1, on.z);
        return Math.abs(on.y - getY()) < 2.6 && !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    /** As far as it can go that way before the ground gives out. */
    private Vec3 along(ServerLevel level, Vec3 way, double most) {
        Vec3 at = position();
        for (double k = 1; k <= most; k++) {
            Vec3 next = position().add(way.scale(k));
            if (!stands(level, next.add(way.scale(1.2)))) break;
            at = ground(level, new Vec3(next.x, getY(), next.z));
        }
        return at;
    }

    // ---- Asking ----

    private @Nullable ServerPlayer his(ServerLevel level) {
        return on != null && level.getPlayerByUUID(on) instanceof ServerPlayer p && Blows.fair(p) ? p : null;
    }

    private void asks(ServerLevel level) {
        stand();
        ServerPlayer p = his(level);
        boolean high = act() == Act.UPWARD;
        if (since <= LOCKS && p != null) {
            face(p.position(), 20);
            Vec3 off = p.position().subtract(position());
            double d = off.horizontalDistance();
            if (high) bends(Math.clamp(d - 1, 1.5, 8), Math.clamp(off.y - 0.6, chest(left()) + 3, 12));
            else bends(Math.clamp(d - 1.7, 2.8, 8), Math.clamp(off.y + 1.4, 0.9, 5));
        }
        if (since == 1 || since == 30 || since == 52) {
            // The first two notes of it, and never the third.
            sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2, 0.75f);
            sound(SoundEvents.CAMEL_AMBIENT, 1.6f, 0.7f);
        }
        if (since == 8 || since == 37 || since == 59) sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2, 0.84f);
        // Something thrown to it will do as well.
        if (since > ASKS && head != null) for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, head.getBoundingBox().inflate(0.7, 1.6, 0.7), this::food)) {
            eats(level, i);
            swallow();
            return;
        }
        if (since >= PLEADS) refused(level);
    }

    private void refused(ServerLevel level) {
        if (act() == Act.UPWARD) {
            act(Act.BITES);
            return;
        }
        Vec3 there = at(out(), 0);
        aim = new Vec3(there.x, getY(), there.z).add(way());
        if (since >= PLEADS) sob(18);
        else act(Act.FLOP);
        sulks = Math.max(sulks, 1);
    }

    private void bites(ServerLevel level) {
        stand();
        if (since == 5) {
            sound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.5f);
            Vec3 mouth = at(out(), up());
            for (ServerPlayer p : fighters(level)) if (p.getBoundingBox().getCenter().distanceTo(mouth) < 3.2 && hit(level, p, number("bite", 3), false)) {
                p.stopFallFlying();
                p.setDeltaMovement(0, -0.8, 0);
                p.resetFallDistance();
                p.syncVelocity = true;
            }
        }
        if (since >= 24) sit(ticks("rests", 24));
    }

    /** Round under a shield, and it's moved aside. */
    private void nuzzles(ServerLevel level) {
        stand();
        ServerPlayer p = his(level);
        if (since == 1) sound(SoundEvents.CAMEL_STEP, 2, 0.6f);
        if (since <= LOCKS && p != null) {
            face(p.position(), 20);
            bends(Math.clamp(p.position().subtract(position()).horizontalDistance() - 1, 2.6, 7), 0.8);
        }
        if (since == LOCKS) mark(level, Zone.disc(at(out() + 0.8, 0), 1.5), NUZZLES - LOCKS);
        if (since == NUZZLES) {
            for (ServerPlayer q : fighters(level)) if (Zone.disc(at(out() + 0.8, 0), 1.5).holds(q)) {
                disarm(q, 40);
                hit(level, q, number("nuzzle", 2), false);
            }
        }
        if (since >= NUZZLES + 20) sit(ticks("rests", 24));
    }

    // ---- Eating ----

    private void snatches(ServerLevel level) {
        stand();
        Vec3 there = rod != null ? Vec3.atCenterOf(rod) : prey != null && prey.isAlive() ? prey.position() : null;
        if (since == 1) {
            if (there == null) {
                rod = null;
                sit(6);
                return;
            }
            face(there, 360);
            aim = there;
            double d = there.subtract(position()).horizontalDistance();
            bends(Math.max(1.8, d - 0.6), Math.max(0.4, there.y - getY() + 0.3));
            mark(level, Zone.lane(position(), getYRot(), d + 0.6, 1.7), SNATCHES);
            sound(SoundEvents.CAMEL_HURT, 1.6f, 0.7f);
        }
        if (since == SNATCHES) {
            double d = aim.subtract(position()).horizontalDistance();
            strike(level, Zone.lane(position(), getYRot(), d + 0.6, 1.7), number("snatch", 3), true, 0.5, 0.2);
            sound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.5f);
            got = false;
            if (rod != null) {
                var b = level.getBlockState(rod);
                if (b.is(BlockTags.LIGHTNING_RODS)) {
                    keep(new ItemStack(b.getBlock()));
                    level.removeBlock(rod, false);
                    volleys = 3;
                    volley = 60;
                }
                rod = seen = null;
            } else if (prey != null && food(prey) && prey.position().distanceTo(aim) < 2) {
                eats(level, prey);
                got = true;
            }
            prey = null;
        }
        if (since < SNATCHES + 3) return;
        if (got) swallow();
        else if (since >= SNATCHES + 14) sit(ticks("rests", 24));
    }

    /** Whether there's a rod near, and what it does about it. The second one somebody shows it in half a minute, it eats. */
    private void rods(ServerLevel level) {
        if (volleys > 0 && --volley <= 0) {
            volley = 60;
            volleys--;
            Vec3 up = position().add(0, 40, 0);
            AbyssNet.bolt(level, up, getY() + 3, position().add(0, 3, 0));
            level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2, 1.2f);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.5, getZ(), 40, 1.6, 1.6, 1.6, 0.3);
            setHealth(Math.max(getMaxHealth() * floor(), getHealth() - (float) (number("bolt", 60) / pool() * getMaxHealth())));
        }
        if (tickCount % 20 != 3) return;
        BlockPos near = null;
        for (BlockPos q : BlockPos.betweenClosed(blockPosition().offset(-8, -2, -8), blockPosition().offset(8, 7, 8))) if (level.getBlockState(q).is(BlockTags.LIGHTNING_RODS) && (near == null || q.distSqr(blockPosition()) < near.distSqr(blockPosition()))) near = q.immutable();
        if (near != null && seen == null && volleys == 0) {
            if (tickCount - rodAt < 600) {
                rod = near;
                rodAt = -1000;
            } else rodAt = tickCount;
        }
        seen = near;
    }

    private void thrashes(ServerLevel level) {
        stand();
        ServerPlayer foe = foe(level);
        if (since < LOCKS && foe != null) face(foe.position(), 12);
        Zone round = Zone.fan(position(), getYRot(), 6.5, 90);
        if (since == LOCKS) mark(level, round, LASHES - LOCKS);
        if (since == 3) sound(SoundEvents.GHAST_WARN, 1.6f, 0.5f);
        if (since == LASHES) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.4f);
            // Right in against the belly it goes over your head.
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && round.holds(p) && p.position().subtract(position()).horizontalDistance() > 3 && hit(level, p, number("thrash", 3), true)) Blows.push(p, p.position().subtract(position()), 0.9, 0.3);
        }
        if (since < LASHES + 17) return;
        onNeck = 0;
        if (ash) sit(ticks("rests", 24));
        else act(Act.GAPE);
        ash = false;
    }

    private void gapes(ServerLevel level) {
        stand();
        Vec3 mouth = at(0.4, chest(left()) + 5);
        if (since % 20 == 4) level.sendParticles(ParticleTypes.FALLING_WATER, mouth.x, mouth.y + 2, mouth.z, 24, 0.3, 1.5, 0.3, 0);
        if (since % 40 == 0 && since > 0) {
            // A roof over it and there's nothing to drink.
            boolean open = true;
            BlockPos.MutableBlockPos p = BlockPos.containing(mouth).mutable();
            for (int k = 0; k < 12 && open; k++, p.move(0, 1, 0)) open = level.getBlockState(p).getCollisionShape(level, p).isEmpty();
            if (open) {
                mend(pool() / MOST);
                sound(SoundEvents.GENERIC_DRINK.value(), 2, 0.5f);
                level.sendParticles(ParticleTypes.HEART, mouth.x, mouth.y, mouth.z, 3, 0.4, 0.3, 0.4, 0);
            }
        }
        if (onNeck >= number("shuts", 40)) {
            sound(SoundEvents.CAMEL_HURT, 2.4f, 0.6f);
            sit(10);
        } else if (since >= 82) sit(ticks("rests", 24));
    }

    // ---- Coming down on people ----

    private void flops(ServerLevel level) {
        int size = form(), down = flops(size);
        double wide = 2 + size;
        stand();
        if (since == 1) {
            face(aim, 360);
            Vec3 way = way();
            double d = Math.max(0, aim.subtract(position()).horizontalDistance() - 2.2);
            from = position();
            Vec3 to = along(level, way, Math.min(d, 7));
            aim = to.add(way.scale(2.2));
            mark(level, Zone.disc(aim, wide), down);
            sound(SoundEvents.CAMEL_HURT, 2, 0.4f);
        }
        if (since > down - 8 && since <= down) {
            double t = (since - down + 8) / 8.0;
            Vec3 to = aim.subtract(way().scale(2.2)), at = from.lerp(to, t);
            setPos(at.x, at.y + Math.sin(Math.PI * t) * 1.2, at.z);
        }
        if (since == down) {
            strike(level, Zone.disc(aim, wide), number("flop", 4) + 1.5 * size, false, 0.6, 0.4);
            Blows.ripple(level, aim, wide + 2, 0.6);
            sound(SoundEvents.SLIME_SQUISH, 3, 0.3f);
        }
        if (since >= down + lies(size) + LIES) sit(ticks("rests", 24));
    }

    /** Over on its side, and along a line. */
    private void rolls(ServerLevel level) {
        stand();
        if (since == 1) {
            Vec3 way = aim.subtract(position()).multiply(1, 0, 1).normalize();
            from = position();
            aim = along(level, way, 10);
            // It goes over sideways.
            turn(Zone.yaw(way) + 90, 360);
            mark(level, Zone.lane(from, aim.add(way.scale(1.5)), 4.4), TIPS);
            sound(SoundEvents.CAMEL_HURT, 2, 0.35f);
        }
        if (since > TIPS && since <= ROLLS) {
            double t = (since - TIPS) / (double) (ROLLS - TIPS);
            Vec3 at = from.lerp(aim, t);
            setPos(at.x, ground(level, at).y, at.z);
            strike(level, Zone.disc(position(), 2.5), number("roll", 5), false, 0.9, 0.5);
            if (since % 5 == 0) sound(SoundEvents.SLIME_BLOCK_FALL, 2.4f, 0.4f);
        }
        if (since >= ROLLS + 22) sit(ticks("rests", 24));
    }

    // ---- The end of it ----

    private void ends(ServerLevel level) {
        stand();
        if (since == 1) {
            bends(5, 1.6);
            sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2, 0.75f);
        }
        if (since == 9) sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2, 0.84f);
        if (since == BEGS) sound(SoundEvents.CAMEL_DEATH, 3, 0.4f);
        if (since == BEGS + 26) {
            spill(level);
            spills(level, "chesed_find", position().add(0, 1, 0), 2);
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.6, getZ(), 300, 1.8, 1, 1.8, 0.1);
            sound(SoundEvents.SLIME_SQUISH, 3, 0.3f);
            // It's hot underneath, and the ground remembers.
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double r = Math.hypot(x, z);
                if (r < 2.6 || r > 4.2) continue;
                BlockPos p = BlockPos.containing(ground(level, position().add(x, 0, z)).add(0, -0.1, 0));
                if (level.getBlockState(p).is(AbyssBlocks.DEW_MOSS.get())) level.setBlockAndUpdate(p, AbyssBlocks.SCORCHED_SAGESTONE.get().defaultBlockState());
            }
        }
        if (since < END) return;
        beaten(level);
        Lairs.Ledger.of(level).gone(AWAY, System.currentTimeMillis() + (long) (number("days_away", 1) * 24 * 60 * 60 * 1000));
        gone(level);
        discard();
    }

    // ---- What brings it ----

    private static final String AWAY = "glutton_away_until";
    private static final Set<Long> CAME = new HashSet<>();

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, (LivingDropsEvent e) -> {
            if (e.getEntity().level().dimension() != Abyss.LEVEL) return;
            for (ItemEntity i : e.getDrops()) i.getPersistentData().putBoolean(e.getEntity() instanceof Player ? KEPT : MEAT, true);
        });
        bus.addListener((LevelTickEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel level && level.dimension() == Abyss.LEVEL && level.getGameTime() % 40 == 17 && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) for (ServerPlayer p : List.copyOf(level.players())) comes(level, p);
        });
    }

    /** Food left lying in a storm for half a minute, and there it is. */
    private static void comes(ServerLevel level, ServerPlayer p) {
        if (!Blows.fair(p) || Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) != AbyssMap.CHESED || Lairs.Ledger.of(level).get(AWAY) > System.currentTimeMillis()) return;
        List<ItemEntity> lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(p.position(), p.position()).inflate(40, 16, 40), i -> i.onGround() && i.getAge() >= 600 && !i.getPersistentData().getBooleanOr(KEPT, false) && (i.getItem().has(DataComponents.FOOD) || i.getPersistentData().getBooleanOr(MEAT, false)));
        if (lying.isEmpty()) return;
        for (Fight<?> f : Arena.ABOUT) if (f instanceof Glutton g && !g.isRemoved() && g.level() == level && g.distanceTo(p) < 200) return;
        for (ItemEntity i : lying) {
            Vec3 at = Slabs.virtual(i.position());
            for (AbyssMap.Storm s : AbyssLight.map(level).storms(AbyssMap.CHESED, level.getGameTime(), at.x, i.getY(), at.z, 1)) if (s.over(at.x, i.getY(), at.z) && !CAME.contains(s.hash())) {
                for (int k = 0; k < 12; k++) {
                    double g = level.getRandom().nextDouble() * Math.PI * 2, r = 9 + level.getRandom().nextInt(5);
                    Vec3 to = ground(level, i.position().add(Math.cos(g) * r, 0, Math.sin(g) * r));
                    BlockPos on = BlockPos.containing(to.x, to.y - 0.1, to.z);
                    if (Math.abs(to.y - i.getY()) > 3 || level.getBlockState(on).getCollisionShape(level, on).isEmpty() || !level.noCollision(new AABB(to.add(-1.8, 1, -1.8), to.add(1.8, 5, 1.8)))) continue;
                    if (CAME.size() > 200) CAME.clear();
                    CAME.add(s.hash());
                    Glutton it = Fights.place(level, FightMobs.GLUTTON.get(), to, Zone.yaw(i.position().subtract(to)));
                    if (it != null) it.gone(level);
                    return;
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.store("Held", ItemStack.CODEC.listOf(), List.copyOf(held));
        out.putBoolean("Fresh", fresh);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        held.clear();
        held.addAll(in.read("Held", ItemStack.CODEC.listOf()).orElse(List.of()));
        fresh = in.getBooleanOr("Fresh", true);
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerPlayer p = foe((ServerLevel) level());
        if (p != null) {
            on = p.getUUID();
            aim = p.position();
        }
        switch (what) {
            case "LEAN" -> holds(10);
            case "FED" -> holds(20);
            case "GORGED" -> holds(30);
            case "SWALLOW" -> swallow();
            case "SNATCH" -> {
                prey = food((ServerLevel) level(), 12);
                act(Act.SNATCH);
            }
            default -> super.does(what);
        }
    }

    public @Nullable Prop head() {
        return head;
    }

    public @Nullable Prop lump() {
        return lump;
    }

    public List<ItemStack> held() {
        return held;
    }

    /** Has it have this in it. */
    public void has(ItemStack what) {
        keep(what);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        CAME.clear();
    }
}
