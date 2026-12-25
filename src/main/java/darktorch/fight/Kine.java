package darktorch.fight;

import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the seven. It eats whatever there is, and while its neck's flat along the ground its flank is anybody's; when there's nothing left it
 * comes for whoever's there. What it swallowed is still inside it when it dies, and so is the cow.
 */
public class Kine extends Fight<Kine.Act> {
    public enum Act { COMES, STANDS, FEEDS, LICKS, HUNTS, TONGUE, LICK, CROPS, AGAIN, LEANS, PRESSES, HEAVES, LOWS, LINES, WAITS, GRAZES, LEAVES }

    /** Something to eat: loose on the ground or on its feet, or in a bin. */
    record Food(@Nullable Entity loose, LeanKine.@Nullable Bin bin) {
        Vec3 at() {
            return loose != null ? loose.position() : bin.door;
        }

        boolean there() {
            return loose != null ? loose.isAlive() && !loose.isRemoved() : bin.sheaves > 0;
        }
    }

    public static final int TONGUE = 20, LICK = 26, CROP = 22, AGAIN = 18, LEAN = 24, PRESS = 30, HEAVE = 50, LOW = 40, SHOWN = 50;
    private static final double PACE = 0.225;

    private @Nullable LeanKine lead;
    private int index, chews, struck, alone, ate, chewed, skyline;
    private @Nullable Food food;
    private boolean fed, called, landed, second;
    private @Nullable UUID on;
    private Vec3 aim = Vec3.ZERO, start = Vec3.ZERO, end = Vec3.ZERO;
    private double tips = 1;
    private Act last = Act.HUNTS, lastBut = Act.HUNTS;
    private final List<ItemStack> took = new ArrayList<>();

    public Kine(EntityType<? extends Kine> type, Level level) {
        super(type, level, "lean_kine", Act.class, BossEvent.BossBarColor.YELLOW);
    }

    void of(LeanKine lead, int index) {
        this.lead = lead;
        this.index = index;
    }

    void hurt(float left) {
        setHealth(getMaxHealth() * Math.max(0.05f, left));
    }

    public int index() {
        return index;
    }

    @Override
    protected boolean barred() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected int colour() {
        return 0xE8D8A8;
    }

    // ---- Whose fight it is ----

    @Override
    public void join(Player p) {
        if (lead != null) lead.join(p);
    }

    @Override
    public boolean joined(Player p) {
        return lead != null && lead.joined(p);
    }

    @Override
    public List<ServerPlayer> fighters(ServerLevel level) {
        return lead == null ? List.of() : lead.fighters(level);
    }

    @Override
    protected List<Vec3> posts() {
        return lead == null ? List.of() : lead.posts();
    }

    @Nullable Food food() {
        return food;
    }

    boolean everFed() {
        return fed;
    }

    boolean feeds() {
        return act() == Act.FEEDS || act() == Act.LICKS;
    }

    /** Whether it's on somebody, and not at something to eat. */
    boolean hunts() {
        return isAlive() && switch (act()) {
            case HUNTS, TONGUE, LICK, CROPS, AGAIN, LEANS, PRESSES, HEAVES, LOWS, LINES, WAITS, GRAZES -> food == null;
            default -> false;
        };
    }

    boolean free() {
        return isAlive() && act() == Act.HUNTS && food == null;
    }

    boolean busy() {
        return switch (act()) {
            case TONGUE, LICK, CROPS, AGAIN, LEANS, PRESSES -> true;
            default -> false;
        };
    }

    boolean striking(ServerPlayer p) {
        return busy() && p.getUUID().equals(on);
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        if (lead == null || lead.isRemoved() && act() != Act.LEAVES) {
            discard();
            return;
        }
        ServerPlayer p = on == null ? null : (ServerPlayer) level.getPlayerByUUID(on);
        if (p != null && !lead.fighters(level).contains(p)) p = null;
        switch (act()) {
            case COMES -> {
                Vec3 top = lead.home.add(0, 0, -LeanKine.YARD + 3);
                if (getZ() < top.z - 0.3 && since < 300) {
                    walk(top, 0.2, 20);
                    climbs(level);
                    return;
                }
                noPhysics = false;
                hangs(false);
                // They stand along the skyline a while first.
                stand();
                if (skyline++ > 50) act(Act.HUNTS);
            }
            case STANDS -> {
                stand();
                if (since >= LeanKine.LIFTS) act(Act.HUNTS);
            }
            case FEEDS, LICKS -> eats(level);
            case HUNTS -> hunt(level);
            case TONGUE, LICK -> tongue(level, p);
            case CROPS, AGAIN -> crops(level, p);
            case LEANS, PRESSES -> leans(level);
            case HEAVES -> {
                stand();
                if (since >= HEAVE) act(Act.HUNTS);
            }
            case LOWS -> lows(level);
            case LINES, WAITS, GRAZES -> line(level);
            case LEAVES -> {
                walk(lead.home.add(0, 0, -LeanKine.YARD - 14), 0.25, 14);
                climbs(level);
                if (since > 260 || getZ() < lead.home.z - LeanKine.YARD - 12) discard();
            }
        }
    }

    /** Up and down the stair, which it's too big to climb by itself. */
    private void climbs(ServerLevel level) {
        double under = getZ() - (lead.home.z - LeanKine.YARD);
        // Its feet are on the step under its middle, whatever the rest of it's over.
        if (noPhysics != under < 1.5) {
            noPhysics = under < 1.5;
            hangs(noPhysics);
        }
        if (under < 1.5) setPos(getX(), lead.home.y + Math.min(0, Math.floor(under + 0.5)), getZ());
        if (since % 12 == 0) sound(SoundEvents.RAVAGER_STEP, 0.7f, 0.6f);
    }

    private void walks(ServerLevel level, Vec3 to, double pace) {
        Vec3 apart = Vec3.ZERO;
        for (Kine o : lead.kine) if (o != this && o.distanceToSqr(this) < 3.4 * 3.4) apart = apart.add(position().subtract(o.position()).multiply(1, 0, 1).normalize());
        goes(to, pace, 9);
        Vec3 go = getDeltaMovement().add(apart.scale(0.1));
        // It never follows anybody over the edge.
        Vec3 next = position().add(go.x * 6, 0, go.z * 6);
        if (Math.abs(ground(level, next).y - getY()) > 1.6 || !lead.inYard(next, -1) && next.distanceToSqr(lead.home) > position().distanceToSqr(lead.home)) go = new Vec3(0, go.y, 0);
        setDeltaMovement(go);
        if (since % 14 == 0) sound(SoundEvents.RAVAGER_STEP, 0.7f, 0.6f);
    }

    // ---- Eating ----

    private void eats(ServerLevel level) {
        if (food == null || !food.there()) {
            if (chews > 0) {
                // Still chewing what it had out of somebody's arms.
                stand();
                chews--;
                munch(level);
                return;
            }
            done();
            return;
        }
        Vec3 off = position().subtract(food.at()).multiply(1, 0, 1);
        double reach = food.bin != null ? 2.6 : 2.2;
        if (off.length() > reach + 0.4) {
            walks(level, food.at().add((off.lengthSqr() < 0.01 ? way().scale(-1) : off.normalize()).scale(reach)), PACE);
            if (since > 260) done();
            chewed = 0;
            return;
        }
        stand();
        face(food.at(), 14);
        fed = true;
        chewed++;
        munch(level);
        if (food.bin != null) {
            if (food.bin.seal > 0) {
                if (act() != Act.LICKS) act(Act.LICKS);
                if (--food.bin.seal == 0) act(Act.FEEDS);
                return;
            }
            if (chewed % lead.sheafLasts(level) == 0) {
                lead.eaten(level, food.bin);
                ate++;
            }
        } else if (food.loose instanceof ItemEntity e) {
            if (chewed % lead.sheafLasts(level) != 0) return;
            if (lead.good(e.getItem())) {
                ate++;
                ItemStack left = e.getItem().copy();
                left.shrink(1);
                if (left.isEmpty()) e.discard();
                else e.setItem(left);
            } else {
                // Anything else goes down a stack at a time.
                if (took.size() < 27) took.add(e.getItem().copy());
                e.discard();
            }
        } else if (food.loose instanceof Cow c) {
            c.setNoAi(true);
            if (chewed < ticks("cow", 400)) return;
            LeanKine.say(this, SoundEvents.GENERIC_EAT.value(), 2, 0.4f);
            c.discard();
        }
    }

    private void munch(ServerLevel level) {
        if (since % 9 != 0) return;
        sound(SoundEvents.GENERIC_EAT.value(), 0.8f, 0.5f + random.nextFloat() * 0.1f);
        Vec3 mouth = position().add(way().scale(2.6));
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.Items.WHEAT), mouth.x, mouth.y + 0.4, mouth.z, 4, 0.2, 0.1, 0.2, 0.05);
    }

    private void done() {
        if (food != null && food.bin != null && food.bin.at == this) food.bin.at = null;
        food = null;
        struck = chewed = 0;
        act(Act.HUNTS);
    }

    private boolean finds(ServerLevel level) {
        if (called) return false;
        Food f = lead.food(level, this);
        if (f == null) return false;
        food = f;
        if (f.bin != null) f.bin.at = this;
        chewed = 0;
        act(Act.FEEDS);
        return true;
    }

    // ---- Hunting ----

    private void hunt(ServerLevel level) {
        if (since % 10 == 1 && finds(level)) return;
        ServerPlayer p = lead.quarry(level, this);
        if (p == null) {
            // Nothing to do but chew on nothing.
            stand();
            return;
        }
        on = p.getUUID();
        alone = lead.hunting() == 1 ? alone + 1 : 0;
        if ((alone > 300 || left() < 0.5f && !second) && lead.calls(this) != null) {
            second |= left() < 0.5f;
            alone = 0;
            act(Act.LOWS);
            return;
        }
        double d = p.position().subtract(position()).horizontalDistance();
        boolean high = p.getY() - getY() > 3;
        // Each comes at them from a side of its own.
        double a = index * Math.PI * 2 / 7;
        Vec3 side = lead.hunting() > 1 ? new Vec3(Math.cos(a), 0, Math.sin(a)).scale(3) : Vec3.ZERO;
        if (d > 3.4) walks(level, p.position().add(side), PACE);
        else {
            stand();
            face(p.position(), 4);
        }
        if (since < 14 || p.getY() - getY() > 11 || d > (high ? 10 : 7) || !lead.may(this, p)) return;
        aim = p.position();
        landed = false;
        double off = way().dot(p.position().subtract(position()).multiply(1, 0, 1).normalize());
        if (high) picks(Act.LICK);
        else if (d > 5 || p.isBlocking() || eats(p)) picks(Act.TONGUE);
        else if (off < 0.55 && off > -0.75) {
            tips = Math.signum(sideways(p.position()));
            Kine o = lead.across(this, p);
            if (o != null) {
                o.on = on;
                o.landed = true;
                o.tips = Math.signum(o.sideways(p.position()));
                o.act(Act.PRESSES);
                act(Act.PRESSES);
            } else picks(Act.LEANS);
        } else if (off >= 0.55) picks(Act.CROPS);
        else act(Act.HUNTS);
    }

    /** Never the same thing three times running. */
    private void picks(Act to) {
        if (to == last && to == lastBut && to != Act.LICK) to = to == Act.TONGUE ? Act.CROPS : Act.TONGUE;
        lastBut = last;
        last = to;
        act(to);
    }

    /** More than 0 on its left. */
    private double sideways(Vec3 p) {
        Vec3 w = way(), to = p.subtract(position());
        return w.z * to.x - w.x * to.z;
    }

    private void tongue(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        boolean high = act() == Act.LICK;
        int when = high ? LICK : TONGUE;
        if (since < when) face(aim, 14);
        if (since == 1) {
            if (p != null) aim = p.position();
            // Where it'll land is settled as the jaw slides.
            mark(level, (high ? Zone.disc(aim, 1.7) : Zone.lane(position().add(way()), aim.add(aim.subtract(position()).normalize().scale(1.2)), 1.6)), when);
            sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.2f, 0.5f);
        }
        if (since == when) {
            Zone z = high ? Zone.disc(aim, 1.7) : Zone.lane(position().add(Vec3.directionFromRotation(0, Zone.yaw(aim.subtract(position())))), aim.add(aim.subtract(position()).normalize().scale(1.2)), 1.6);
            sound(SoundEvents.FROG_TONGUE, 2, 0.4f);
            // Round a shield, and not much of a blow.
            for (ServerPlayer q : strike(level, z, number("tongue", 2), false, 0, 0)) {
                q.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400, 1));
                int n = lead.takes(q, 10000);
                if (n == 0) continue;
                ate += n;
                chews = Math.min(600, n * lead.sheafLasts(level));
                fed = true;
            }
        }
        if (since < when + 16) return;
        if (chews > 0) act(Act.FEEDS);
        else act(Act.HUNTS);
    }

    private void crops(ServerLevel level, @Nullable ServerPlayer p) {
        boolean again = act() == Act.AGAIN;
        int when = again ? AGAIN : CROP;
        if (since < 5 && p != null) face(p.position(), again ? 6 : 14);
        if (again && since < 8) push(way(), 0.15);
        else stand();
        if (since == 5) mark(level, Zone.fan(position().add(again ? way().scale(0.45) : Vec3.ZERO), getYRot(), 5, 45), when - 5);
        if (since == when) {
            strike(level, Zone.fan(position(), getYRot(), 5, 45), again ? number("crop_again", 2) : number("crop", 3), true, 0.5, 0.15);
            sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.4f, 0.5f);
        }
        if (since < when + 14) return;
        // Only for somebody who stayed where they were.
        if (!again && food == null && p != null && Zone.fan(position(), getYRot(), 5.5, 45).holds(p)) act(Act.AGAIN);
        else if (food != null) act(Act.FEEDS);
        else act(Act.HUNTS);
    }

    private Zone strip() {
        Vec3 w = way(), left = new Vec3(w.z, 0, -w.x);
        return Zone.lane(position().add(left.scale(tips * 2.3)).subtract(w.scale(3)), getYRot(), 6, 3);
    }

    private void leans(ServerLevel level) {
        stand();
        boolean both = act() == Act.PRESSES;
        int when = both ? PRESS : LEAN;
        if (since == 1) {
            mark(level, strip(), when);
            sound(SoundEvents.SKELETON_STEP, 2, 0.4f);
        }
        if (since < when) return;
        // The second only takes away the other way out.
        if (!landed) strike(level, strip(), both ? number("press", 6) : number("lean", 5), false, 0, 0);
        sound(SoundEvents.RAVAGER_STUNNED, 1.4f, 0.6f);
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.4, getZ(), 16, 1.6, 0.2, 1.6, 0.02);
        act(Act.HEAVES);
    }

    /** One long note, and whichever is nearest leaves its food. */
    private void lows(ServerLevel level) {
        stand();
        if (since == 1) LeanKine.say(this, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(3).value(), 3, 0.5f);
        if (since < LOW) return;
        Kine o = lead.calls(this);
        if (o != null) {
            o.called = true;
            o.done();
        }
        act(Act.HUNTS);
    }

    // ---- The line ----

    void lifts() {
        if (food != null && food.bin != null && food.bin.at == this) food.bin.at = null;
        food = null;
        called = false;
        chews = 0;
        if (act() != Act.COMES) act(Act.STANDS);
    }

    void lines(Vec3 from, Vec3 to) {
        start = from;
        end = to;
        act(Act.LINES);
    }

    public boolean inLine() {
        return act() == Act.LINES || act() == Act.WAITS || act() == Act.GRAZES;
    }

    boolean lined() {
        return act() == Act.WAITS;
    }

    void breaksLine() {
        act(Act.HUNTS);
    }

    void graze(ServerLevel level) {
        if (since > SHOWN) return;
        since = SHOWN;
        mark(level, Zone.lane(start, end, LeanKine.LANE), SHOWN);
    }

    private void line(ServerLevel level) {
        if (act() == Act.LINES) {
            goes(start, 0.45, 14);
            // A bitten edge is further in than it was.
            boolean edge = start.subtract(position()).horizontalDistance() < 5 && Math.abs(ground(level, position().add(start.subtract(position()).normalize().scale(1.5))).y - getY()) > 1.6;
            if (start.subtract(position()).horizontalDistance() < 0.6 || edge || since > 230) act(Act.WAITS);
            return;
        }
        if (act() == Act.WAITS) {
            stand();
            face(end, 20);
            if (since >= SHOWN * 2) act(Act.GRAZES);
            else if (since < SHOWN && since > SHOWN - 2) since = SHOWN - 2;
            return;
        }
        ItemEntity bait = null;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(4, 2, 4), e -> lead.good(e.getItem()))) if (e.position().subtract(position()).dot(end.subtract(start)) > 0 && Math.abs(e.getX() - start.x) < LeanKine.LANE / 2.0) bait = e;
        if (bait != null) {
            food = new Food(bait, null);
            chewed = 0;
            act(Act.FEEDS);
            return;
        }
        goes(end, 0.25, 12);
        if (since % 8 == 0) sound(SoundEvents.GRINDSTONE_USE, 0.8f, 0.5f);
        double way = Math.signum(end.z - start.z), z = getZ();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && joined(p) && Math.abs(p.getX() - start.x) < LeanKine.LANE / 2.0 && (p.getZ() - z) * way > -1.2 && (p.getZ() - z) * way < 2.8 && p.getY() - getY() < 3 && !lead.sheltered(p) && hit(level, p, number("line", 6), false)) Blows.push(p, new Vec3(0, 0, way), 0.5, 0.3);
        Vec3 ahead = position().add(0, 0, way * 1.6);
        boolean edge = since > 30 && Math.abs(ground(level, ahead).y - getY()) > 1.6;
        if (Math.abs(end.z - z) > 0.8 && !edge && since < 320) return;
        lead.bites(level, end);
        act(Act.HUNTS);
    }

    void leaves() {
        act(Act.LEAVES);
    }

    // ---- What it takes ----

    @Override
    protected double counts(DamageSource source) {
        return switch (act()) {
            // Only its brow is over the top of the stair.
            case COMES, LEAVES -> skyline > 0 ? 1 : 0.25;
            case FEEDS, LICKS -> chewed > 0 || chews > 0 ? 1.5 : 1;
            case HEAVES -> 1.5;
            default -> 1;
        };
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean took = super.hurtServer(level, source, amount);
        if (lead == null || !(source.getEntity() instanceof ServerPlayer p) || !isAlive()) return took;
        lead.lastStruckBy = p.getUUID();
        if (act() == Act.LOWS && way().dot(p.position().subtract(position()).multiply(1, 0, 1).normalize()) > 0) {
            sound(SoundEvents.RAVAGER_HURT, 1.4f, 0.5f);
            act(Act.HUNTS);
        } else if (feeds()) {
            if (aloft(p) && source.getDirectEntity() != p) {
                lead.windUp();
                if (food != null && food.bin != null && food.bin.at == this) food.bin.at = null;
                food = null;
                act(Act.LOWS);
            } else if (++struck >= 5 && distanceTo(p) < 5.5) {
                struck = 0;
                on = p.getUUID();
                act(Act.CROPS);
            }
        }
        return took;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level && lead != null) {
            lead.died(this);
            sound(SoundEvents.RAVAGER_DEATH, 1.6f, 0.5f);
        }
    }

    @Override
    protected int dying() {
        return 50;
    }

    /** It falls open, and everything's in there as it went down. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < dying() || !(level() instanceof ServerLevel level) || isRemoved()) return;
        for (ItemStack s : took) spawnAtLocation(level, s);
        if (lead != null && ate > 0) spawnAtLocation(level, LeanKine.sheafOf(lead, Math.min(10, ate)));
        LeanKine.cow(level, position(), false);
        net.minecraft.world.entity.ExperienceOrb.award(level, position(), ticks("experience_each", 40));
        gone(level);
        remove(RemovalReason.KILLED);
    }

    // ---- On a screen, and for the tests ----

    @Override
    public void act(Act to) {
        if (to != Act.FEEDS && to != Act.LICKS && to != Act.CROPS && food != null && food.bin == null) food = null;
        super.act(to);
        if (level() instanceof ServerLevel) form(tips > 0 ? 1 : 0);
        if (to == Act.LOWS || to == Act.STANDS) called = false;
    }

    public boolean feeding() {
        return feeds() && chewed > 0;
    }

    public int bin() {
        return food != null && food.bin != null ? food.bin.index : -1;
    }

}
