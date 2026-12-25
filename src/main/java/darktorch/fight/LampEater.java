package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.YesodMobs;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Lamp-eater (yesod-fights.md section 6): a moth that comes to one lamp at the new Moon. It hardly touches anybody. It circles the light,
 * and mares come in along its shadow; when it settles there's no light at all. In its second half it's the light itself, and whoever is
 * fighting it shelters under it. It's always here, in the yard, and most of the time there's nothing to see.
 */
public class LampEater extends Fight<LampEater.Act> {
    /** The first two are before it comes. HUNTS is its circling something nearer than the lamp; SHINES is the same, lit. */
    public enum Act { AWAY, RINGS, COMES, SPIRALS, HUNTS, DUSTS, DRINKS, SETTLES, CLAPS, STOOPS, STUNNED, LOST, CHANGES, SHINES, BLINKS }

    public static final double YARD = 12.5, UP = 5;
    /** When each blow lands. */
    public static final int BELL = 400, COME = 60, DUST = 20, DUST_ENDS = 40, DRINK = 24, DRINK_ENDS = 52, CLAP = 16, CLAP_ENDS = 34, STOOP = 20, DIVE = 8, STUN = 60, LOSES = 100, CHANGE = 80, GUTTERS = 40, BLINK = 40, BLINK_ENDS = 120;
    private static final double[] RINGS = {9, 6, 3};
    private static final int TURN = 320;
    /** How long somebody who has been in its dust can be seen by it. */
    public static final int GLITTER = 160;
    private static final DustParticleOptions SCALE = new DustParticleOptions(0xE8E2D0, 1.1f);

    /** A place that its dust is hanging in, all the way up, and until when. */
    private record Scales(Vec3 at, int until) {}

    /** One stroke of the dive: where from and where to. */
    private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
    private final List<Scales> dust = new ArrayList<>();
    private final Deque<Vec3> path = new ArrayDeque<>();
    /** Who glitters, and whose light is out and may be come at anywhere; both until a tick of its own. */
    private final Map<UUID, Integer> glitters = new HashMap<>(), open = new HashMap<>();
    private final List<YesodMobs.Mare> mares = new ArrayList<>();
    private @Nullable Prop wedge, chain;
    private int ring, turned, lastDust = -1000, lastStoop = -1000, shut, jammed, mareCd, sames, side, dives, shineCd;
    private float taken;
    private double angle;
    private boolean knocked, called, out;
    private @Nullable Vec3 goal;

    public LampEater(EntityType<? extends LampEater> type, Level level) {
        super(type, level, "lamp_eater", Act.class, BossEvent.BossBarColor.YELLOW);
        noPhysics = true;
        setNoGravity(true);
    }

    // ---- The yard ----

    /** Made when it's first wanted: this class is loaded before its blocks are. */
    private static final class Yard {
        static final Arena PLACE = place();
    }

    private static Arena place() {
        Arena a = new Arena();
        Block rock = AbyssBlocks.VIOLET_ROCK.get(), paved = AbyssBlocks.POLISHED_VIOLET_ROCK.get(), wall = AbyssBlocks.WHITEWASH.get(), bricks = AbyssBlocks.VIOLET_BRICKS.get();
        for (int x = -13; x <= 13; x++) for (int z = -19; z <= 13; z++) {
            double d = Math.hypot(x, z), hut = Math.max(Math.abs(x) - 3, Math.abs(z + 15) - 3);
            if (d > 13.2 && hut > 0) continue;
            for (int y = 0; y < 12; y++) a.set(x, y, z, Blocks.AIR);
            a.set(x, -1, z, d <= YARD ? (int) d % 3 == 0 ? paved : rock : bricks);
            for (int y = 2; y <= 3; y++) a.set(x, -y, z, rock);
        }
        // A low wall, open to the south and at either side.
        for (int k = 0; k < 96; k++) {
            double t = k / 96.0 * Math.PI * 2;
            int x = (int) Math.round(Math.cos(t) * YARD), z = (int) Math.round(Math.sin(t) * YARD);
            if (Math.abs(x) < 3 || Math.abs(z) < 3) continue;
            a.set(x, 0, z, bricks);
        }
        // The keeper's hut, its door on the yard, and one bed.
        for (int x = -3; x <= 3; x++) for (int z = -18; z <= -12; z++) for (int y = 0; y <= 4; y++) {
            boolean edge = Math.abs(x) == 3 || z == -18 || z == -12;
            if (y == 4 ? true : edge) a.set(x, y, z, y == 4 ? bricks : wall);
        }
        for (int y = 0; y < 2; y++) a.set(0, y, -12, Blocks.AIR);
        for (int x : new int[] {-3, 3}) a.set(x, 1, -15, Blocks.AIR);
        a.set(1, 0, -16, AbyssBlocks.DREAM_COT.get());
        a.set(-2, 0, -17, Blocks.BOOKSHELF);
        a.set(-2, 0, -16, Blocks.BARREL);
        for (int y = 0; y < UP; y++) a.set(0, y, 0, y == 0 ? bricks : AbyssBlocks.POLISHED_VIOLET_ROCK.get());
        a.set(0, (int) UP, 0, AbyssBlocks.VIGIL_LAMP.get());
        return a;
    }

    @Override
    public Arena arena() {
        return Yard.PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Yard.PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    private Vec3 lamp() {
        return home.add(0, UP + 0.5, 0);
    }

    /** Puts the lamp out, or lights it. */
    private void lamp(ServerLevel level, boolean dark) {
        if (dark == out) return;
        out = dark;
        BlockPos at = BlockPos.containing(lamp());
        level.setBlock(at, dark ? AbyssBlocks.DEAD_STREET_LAMP.get().defaultBlockState() : AbyssBlocks.VIGIL_LAMP.get().defaultBlockState(), 3);
        level.playSound(null, at, dark ? SoundEvents.CANDLE_EXTINGUISH : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 2, 0.6f);
    }

    // ---- The bed ----

    /** Somebody has lain down there. Returns whether that was the bed in a yard of its. */
    public static boolean slept(ServerPlayer p, BlockPos cot) {
        for (LampEater b : p.level().getEntitiesOfClass(LampEater.class, new net.minecraft.world.phys.AABB(cot).inflate(24))) {
            if (b.home == null || !b.keeps(cot)) continue;
            b.sleeps(p.level(), p);
            return true;
        }
        return false;
    }

    /** Which only does anything in the last crescent, or once the Moon's gone. */
    private void sleeps(ServerLevel level, ServerPlayer p) {
        if (act() != Act.AWAY) return;
        int phase = Moon.phase(Yesod.time(level));
        if (phase != Moon.NEW && phase != Moon.NEW - 1) {
            tell(p, "light");
            return;
        }
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
        if (called) return;
        called = true;
        tell(p, phase == Moon.NEW ? "bell" : "crescent");
    }

    private void tell(Player p, String what) {
        if (p instanceof ServerPlayer s) s.sendOverlayMessage(Component.translatable("message.darktorch.lamp_eater." + what));
    }

    // ---- What it says of itself ----

    @Override
    protected int music() {
        return act() == Act.CHANGES || act() == Act.BLINKS ? darktorch.music.MusicDirector.SILENT : form() + 1;
    }

    @Override
    protected double leash() {
        return 30;
    }

    private boolean here() {
        return act() != Act.AWAY && act() != Act.RINGS;
    }

    @Override
    public boolean isPickable() {
        return here() && super.isPickable();
    }

    public int ring() {
        return ring;
    }

    public boolean glittering(Entity e) {
        return glitters.getOrDefault(e.getUUID(), 0) > tickCount;
    }

    /** Whether the lamp, or it, keeps the mares off somewhere. */
    public boolean safe(Vec3 at) {
        double d = at.subtract(home).horizontalDistance();
        if (form() > 0) return act() != Act.BLINKS && at.subtract(position()).horizontalDistance() < number("glow", 10) || !out && d < 2.5;
        return !out && d < YARD && !shaded(at);
    }

    /** Whether somewhere is in its shadow: a quarter of the yard, from under it out to the edge. */
    public boolean shaded(Vec3 at) {
        if (act() != Act.SPIRALS && act() != Act.DUSTS && act() != Act.CLAPS || out) return false;
        Vec3 off = at.subtract(home), mine = position().subtract(home);
        double d = off.horizontalDistance(), r = mine.horizontalDistance();
        if (d < r - 1 || d > YARD + 0.5 || r < 0.5) return false;
        return Math.abs(net.minecraft.util.Mth.degreesDifference(Zone.yaw(off), Zone.yaw(mine))) < 45;
    }

    // ---- What it takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0;
    }

    @Override
    protected double counts(DamageSource source) {
        if (!here() || act() == Act.CHANGES || act() == Act.COMES) return 0;
        if (act() == Act.SETTLES || act() == Act.STUNNED) return 1.5;
        return form() == 0 && act() == Act.SPIRALS && source.getDirectEntity() instanceof Projectile ? 1 / 3.0 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        double had = left() * pool();
        boolean took = super.hurtServer(level, source, amount);
        double lost = had - left() * pool();
        if (!took || lost <= 0 || !(source.getEntity() instanceof ServerPlayer p)) return took;
        taken += lost;
        if (act() == Act.BLINKS && since > BLINK && taken >= number("wakes", 40)) {
            act(Act.SHINES);
            return took;
        }
        if (source.getDirectEntity() != p || act() != Act.SPIRALS && act() != Act.SHINES && act() != Act.HUNTS) return took;
        // Two from the same side, and it turns on that side.
        Vec3 way = way(), to = p.position().subtract(position());
        int s = way.x * to.z - way.z * to.x > 0 ? 1 : -1;
        sames = s == side ? sames + 1 : 1;
        side = s;
        if (sames >= 2) {
            sames = 0;
            from = p.position();
            act(Act.CLAPS);
        }
        return took;
    }

    @Override
    protected int dying() {
        return 100;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level) || home == null) return;
        lamp(level, true);
        clears();
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 160, 2.4, 1.6, 2.4, 0.06);
    }

    @Override
    protected void gone(ServerLevel level) {
        // It has been five seconds, and there's a light again.
        lamp(level, false);
        spills(level, "yesod_find", home.add(0, 0.4, 2), 4);
    }

    private void clears() {
        for (YesodMobs.Mare m : mares) if (!m.isRemoved()) {
            if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + 1, m.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
            m.discard();
        }
        mares.clear();
        glitters.clear();
        open.clear();
        dust.clear();
        if (wedge != null) wedge.discard();
        wedge = null;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && home != null) {
            clears();
            if (chain != null) chain.discard();
            if (out && level.isLoaded(BlockPos.containing(lamp()))) lamp(level, false);
        }
        super.remove(reason);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        lamp(level, false);
        super.alone(level);
        called = false;
        ring = shut = jammed = 0;
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (chain == null || chain.isRemoved()) chain = Prop.put(level, this, "chain", home.add(0.75, 0, 0), 0, 0.5, 4.6);
        if (chain.state() != (shut > 0 ? 1 : jammed > 0 ? 2 : 0)) chain.state(shut > 0 ? 1 : jammed > 0 ? 2 : 0);
        if (act() == Act.AWAY) {
            waits(level);
            return;
        }
        if (jammed > 0) jammed--;
        if (shut > 0 && --shut == 0) jammed = ticks("jams", 400);
        lights(level);
        dusts(level);
        nightmares(level);
        shadow(level);
        if (form() == 0 && left() <= floor() + 0.001f && act() != Act.CHANGES) act(Act.CHANGES);
        switch (act()) {
            case RINGS -> rings(level);
            case COMES -> comes();
            case SPIRALS -> spirals(level);
            case HUNTS, SHINES -> hunts(level);
            case DUSTS -> dusting(level);
            case DRINKS -> drinks(level);
            case SETTLES -> settles(level);
            case CLAPS -> claps(level);
            case STOOPS -> stoops(level);
            case STUNNED -> {
                if (since >= STUN) resumes();
            }
            case LOST -> lost();
            case CHANGES -> changes(level);
            case BLINKS -> blinks(level);
            default -> {}
        }
        if (here()) {
            path.addLast(position());
            if (path.size() > TURN / 4) path.removeFirst();
            if (since % 14 == 0 && act() != Act.STUNNED && act() != Act.SETTLES && !(act() == Act.STOOPS && since < STOOP)) sound(SoundEvents.PHANTOM_FLAP, 1.2f, 0.5f);
        }
    }

    private void waits(ServerLevel level) {
        setPos(home.x, home.y, home.z);
        if (!called) return;
        long now = Yesod.time(level);
        if (level.dimension() == Abyss.LEVEL && Moon.phase(now) != Moon.NEW && !(Moon.phase(now) == Moon.NEW - 1 && Moon.left(now) <= BELL)) {
            // Slept through, but the Moon went on without it.
            if (Moon.phase(now) != Moon.NEW - 1) called = false;
            return;
        }
        act(Act.RINGS);
    }

    /** Whoever doesn't want to be here has twenty seconds to go. */
    private void rings(ServerLevel level) {
        if (since % 16 == 1) level.playSound(null, home.x, home.y + 2, home.z - 11, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.4f, 1.5f);
        if (since < BELL) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(home) < 20) join(p);
        begins(level);
    }

    @Override
    public void begins(ServerLevel level) {
        called = false;
        ring = 0;
        angle = random.nextDouble() * Math.PI * 2;
        act(Act.COMES);
        sound(SoundEvents.PHANTOM_AMBIENT, 2, 0.4f);
    }

    private Vec3 round(Vec3 of, double out) {
        return new Vec3(of.x + Math.cos(angle) * out, home.y, of.z + Math.sin(angle) * out);
    }

    /** Goes to a place at so many blocks a tick, facing the way it goes. */
    private boolean flies(Vec3 at, double pace, float turns) {
        Vec3 left = at.subtract(position());
        if (left.horizontalDistance() > 0.05) turn(Zone.yaw(left), turns);
        if (left.length() <= pace) {
            setPos(at);
            return true;
        }
        setPos(position().add(left.normalize().scale(pace)));
        return false;
    }

    private void comes() {
        Vec3 at = round(home, RINGS[0]);
        double t = Math.min(1, since / (double) COME);
        setPos(at.add(Math.cos(angle) * 16 * (1 - t), 14 * (1 - t) * (1 - t), Math.sin(angle) * 16 * (1 - t)));
        turn(Zone.yaw(new Vec3(-Math.cos(angle), 0, -Math.sin(angle))));
        if (since >= COME) spiral(0);
    }

    private void spiral(int at) {
        ring = Math.clamp(at, 0, 2);
        turned = 0;
        taken = 0;
        knocked = false;
        act(Act.SPIRALS);
    }

    /** Back to what it was doing. What it has lost this turn still counts toward knocking it out of its ring. */
    private void resumes() {
        if (form() > 0) taken = 0;
        act(form() > 0 ? Act.SHINES : Act.SPIRALS);
    }

    // ---- Round the lamp ----

    private void spirals(ServerLevel level) {
        angle += Math.PI * 2 / ticks("turn", TURN);
        Vec3 at = round(home, RINGS[ring]);
        if (position().distanceTo(at) > 1.2) flies(at, 0.42, 14);
        else {
            setPos(at);
            turn(Zone.yaw(new Vec3(-Math.sin(angle), 0, Math.cos(angle))), 20);
        }
        turned++;
        if (shut > 0) {
            act(Act.LOST);
            return;
        }
        if (taken >= number("knocks", 200) && !knocked && ring > 0) {
            // Knocked out of it, once for each ring.
            sound(SoundEvents.PHANTOM_HURT, 2, 0.5f);
            ring--;
            turned = 0;
            taken = 0;
            knocked = true;
        }
        if (since > 40 && picks(level)) return;
        if (turned < ticks("turn", TURN)) return;
        turned = 0;
        taken = 0;
        knocked = false;
        if (ring == 2) act(Act.SETTLES);
        else ring++;
    }

    /** Whether something other than the lamp has its mind. */
    private boolean picks(ServerLevel level) {
        ServerPlayer light = null;
        for (ServerPlayer p : fighters(level)) if (lantern(p) && tickCount - lastStoop > ticks("stoop_rests", 200) && (light == null || p.distanceToSqr(this) < light.distanceToSqr(this))) light = p;
        if (light != null) {
            lastStoop = tickCount;
            goal = light.position();
            from = position();
            act(Act.STOOPS);
            return true;
        }
        LivingEntity near = nearest(level);
        if (near != null && (form() > 0 || near.distanceToSqr(this) < lamp().distanceToSqr(position())) && act() != Act.HUNTS && act() != Act.SHINES) {
            act(Act.HUNTS);
            return true;
        }
        boolean dull = glitters.values().stream().noneMatch(t -> t > tickCount - ticks("dull", 200));
        if (dull && tickCount - lastDust > ticks("dust_rests", 260)) {
            lastDust = tickCount;
            act(Act.DUSTS);
            return true;
        }
        return false;
    }

    /** Whatever glitters, and is nearest to it. */
    private @Nullable LivingEntity nearest(ServerLevel level) {
        LivingEntity best = null;
        List<LivingEntity> all = new ArrayList<>(fighters(level));
        all.addAll(mares);
        for (LivingEntity e : all) if (e.isAlive() && glittering(e) && (best == null || e.distanceToSqr(this) < best.distanceToSqr(this))) best = e;
        return best;
    }

    private void hunts(ServerLevel level) {
        if (shut > 0 && form() == 0) {
            act(Act.LOST);
            return;
        }
        LivingEntity at = nearest(level);
        if (form() > 0) {
            if (since > ticks("shines", 300) && ++shineCd > 0) {
                shineCd = 0;
                taken = 0;
                act(Act.BLINKS);
                return;
            }
            if (since > 50 && since % 10 == 0 && picks(level)) return;
        }
        if (at == null) {
            if (form() == 0) {
                angle = Math.atan2(getZ() - home.z, getX() - home.x);
                act(Act.SPIRALS);
                return;
            }
            // From one end of the yard to the other, and whoever's under it goes too.
            if (goal == null || flies(goal, number("drifts", 0.13), 6)) {
                double a = random.nextDouble() * Math.PI * 2, r = 3 + random.nextDouble() * 6;
                goal = new Vec3(home.x + Math.cos(a) * r, home.y, home.z + Math.sin(a) * r);
            }
            return;
        }
        angle += 0.045;
        if (flies(round(at.position().multiply(1, 0, 1), 3.6), 0.3, 14) || since > 40) {
            if (since < 30) return;
            goal = at.position();
            act(Act.DRINKS);
        }
    }

    // ---- Its dust ----

    private void dusting(ServerLevel level) {
        if (since == 1) sound(SoundEvents.SAND_BREAK, 2.4f, 0.6f);
        if (since == 8) sound(SoundEvents.SAND_FALL, 2.4f, 0.5f);
        if (since == DUST) {
            List<Vec3> all = new ArrayList<>(path);
            for (int k = 0; k < all.size(); k += 8) dust.add(new Scales(all.get(k), tickCount + ticks("dust", 160)));
            sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.5f);
        }
        if (since >= DUST_ENDS) resumes();
    }

    private void dusts(ServerLevel level) {
        dust.removeIf(d -> d.until < tickCount);
        for (Scales d : dust) {
            if ((tickCount + d.hashCode()) % 5 == 0) level.sendParticles(SCALE, d.at.x, home.y + 2.5, d.at.z, 4, 0.7, 2, 0.7, 0);
            Zone z = Zone.disc(d.at, 1.5).tall(1, 14);
            for (ServerPlayer p : fighters(level)) if (z.holds(p)) glitter(p);
            for (YesodMobs.Mare m : mares) if (z.holds(m)) glitter(m);
        }
        for (var e : glitters.entrySet()) if (e.getValue() > tickCount && tickCount % 4 == 0 && level.getEntity(e.getKey()) instanceof LivingEntity l) level.sendParticles(ParticleTypes.WAX_OFF, l.getX(), l.getY(0.6), l.getZ(), 2, 0.4, 0.5, 0.4, 0);
    }

    private void glitter(LivingEntity e) {
        if (!glittering(e) && e instanceof Player p) {
            tell(p, "glitters");
            level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.4f, 1.6f);
        }
        glitters.put(e.getUUID(), tickCount + GLITTER);
        e.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLITTER, 0, false, false));
    }

    /** Lit, and in either hand. One it has put out is out for a while. */
    public static boolean lantern(Player p) {
        for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()})
            if (s.getItem() instanceof BlockItem b && (b.getBlock() instanceof LanternBlock || b.getBlock() == AbyssBlocks.DEW_LANTERN.get()) && !p.getCooldowns().isOnCooldown(s)) return true;
        return false;
    }

    private void douses(ServerPlayer p) {
        for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) if (s.getItem() instanceof BlockItem) p.getCooldowns().addCooldown(s, ticks("doused", 200));
        dims(p);
    }

    /** Their light's gone, and for a little while a lamp is no help. */
    private void dims(LivingEntity e) {
        glitters.remove(e.getUUID());
        e.removeEffect(MobEffects.GLOWING);
        if (!(e instanceof ServerPlayer p)) return;
        open.put(p.getUUID(), tickCount + ticks("open", 120));
        tell(p, "drunk");
    }

    private void drinks(ServerLevel level) {
        Zone z = Zone.disc(goal, 1.6);
        if (since == 1) {
            mark(level, z, DRINK);
            sound(SoundEvents.BREEZE_INHALE, 1.6f, 0.6f);
        }
        if (since < DRINK) flies(goal.subtract(goal.subtract(position()).multiply(1, 0, 1).normalize().scale(2.6)), 0.12, 16);
        face(goal, 20);
        if (since == DRINK) {
            sound(SoundEvents.GENERIC_DRINK.value(), 2.4f, 0.5f);
            boolean any = false;
            for (ServerPlayer p : fighters(level)) if (z.holds(p) && (glittering(p) || lantern(p))) {
                if (lantern(p)) douses(p);
                else dims(p);
                any = true;
            }
            for (YesodMobs.Mare m : List.copyOf(mares)) if (z.holds(m) && glittering(m)) {
                // It doesn't mind what it was.
                level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1.2, m.getZ(), 24, 0.4, 0.8, 0.4, 0.03);
                dims(m);
                m.kill(level);
                mares.remove(m);
                any = true;
            }
            if (any) level.sendParticles(ParticleTypes.WAX_OFF, goal.x, goal.y + 1, goal.z, 30, 0.6, 0.8, 0.6, 0.1);
        }
        if (since >= DRINK_ENDS) resumes();
    }

    // ---- On the lamp ----

    private void settles(ServerLevel level) {
        Vec3 on = home.add(0, UP - 1.6, 0);
        if (since < 16) {
            flies(on, 0.4, 14);
            return;
        }
        setPos(on);
        if (since == 16) {
            taken = 0;
            lamp(level, true);
            for (ServerPlayer p : fighters(level)) tell(p, "dark");
        }
        if (since < ticks("settles", 120) && taken < number("throws", 80)) return;
        lamp(level, false);
        if (taken >= number("throws", 80)) sound(SoundEvents.PHANTOM_HURT, 2.4f, 0.4f);
        angle = Math.atan2(getZ() - home.z, getX() - home.x);
        spiral(0);
    }

    private void lost() {
        // Low and into things, and up again when there's something to see.
        if (since % 25 == 1) {
            double a = random.nextDouble() * Math.PI * 2;
            goal = new Vec3(home.x + Math.cos(a) * 7, home.y - 1.2, home.z + Math.sin(a) * 7);
        }
        if (goal != null) flies(goal, 0.24, 30);
        if (shut > 0 || since < 10) return;
        angle = Math.atan2(getZ() - home.z, getX() - home.x);
        spiral(0);
    }

    // ---- Its blows ----

    private void claps(ServerLevel level) {
        if (since == 1) {
            sound(SoundEvents.ELYTRA_FLYING, 0.6f, 1.8f);
            mark(level, Zone.fan(position(), Zone.yaw(from.subtract(position())), 6, 75), CLAP);
        }
        if (since < CLAP) face(from, 24);
        if (since == CLAP) {
            sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 2, 0.6f);
            Zone z = Zone.fan(position(), Zone.yaw(from.subtract(position())), 6, 75).tall(2, 9);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) {
                hit(level, p, number("clap", 1), true);
                Blows.push(p, p.position().subtract(position()), 1.5, 0.35);
            }
        }
        if (since >= CLAP_ENDS) resumes();
    }

    private void stoops(ServerLevel level) {
        if (since == 1) sound(SoundEvents.PHANTOM_SWOOP, 1.6f, 0.5f);
        if (since < 8) {
            // It has until its wings are shut to change its mind.
            for (ServerPlayer p : fighters(level)) if (lantern(p) && p.position().distanceTo(goal) < 6) goal = p.position();
            face(goal, 30);
        }
        if (since < STOOP) {
            setPos(getX(), Math.min(home.y + 5, getY() + 0.35), getZ());
            if (since == 8) {
                from = position();
                to = new Vec3(goal.x, home.y - 1.5, goal.z);
                mark(level, Zone.lane(new Vec3(from.x, home.y, from.z), new Vec3(to.x, home.y, to.z), 3), STOOP + DIVE - 8);
            }
            if (since == STOOP - 1) from = position();
            return;
        }
        double t = Math.min(1, (since - STOOP) / (double) DIVE);
        setPos(from.lerp(to, t * t));
        if (since == STOOP + DIVE) {
            Zone z = Zone.disc(new Vec3(to.x, home.y, to.z), 2.4);
            boolean any = false;
            for (ServerPlayer p : fighters(level)) if (z.holds(p) && lantern(p)) {
                hit(level, p, number("stoop", 2), true);
                douses(p);
                any = true;
            }
            sound(any ? SoundEvents.CANDLE_EXTINGUISH : SoundEvents.WOOL_FALL, 2.4f, 0.5f);
            // Nothing there: the light went after it had shut its eyes.
            if (!any) {
                act(Act.STUNNED);
                Blows.ripple(level, new Vec3(to.x, home.y, to.z), 3, 6);
            }
        }
        if (act() == Act.STOOPS && since >= STOOP + DIVE + 14) resumes();
    }

    // ---- When it's the light ----

    private void changes(ServerLevel level) {
        if (since == 1) {
            if (wedge != null) wedge.discard();
            wedge = null;
            shut = 0;
        }
        if (since < 20) flies(home.add(0, UP - 1.6, 0), 0.6, 20);
        else setPos(home.add(0, UP - 1.6, 0));
        if (since == GUTTERS) lamp(level, true);
        if (since < CHANGE) return;
        form(1);
        lamp(level, false);
        goal = null;
        sound(SoundEvents.BEACON_ACTIVATE, 2.4f, 1.4f);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 3, getZ(), 60, 2, 1, 2, 0.05);
        for (ServerPlayer p : fighters(level)) tell(p, "lit");
        act(Act.SHINES);
    }

    private void blinks(ServerLevel level) {
        if (since == 6 || since == 24) sound(SoundEvents.BEACON_AMBIENT, 2.4f, 1.6f);
        if (since == BLINK) {
            taken = 0;
            sound(SoundEvents.BEACON_DEACTIVATE, 2.4f, 1.2f);
        }
        if (since >= BLINK_ENDS) act(Act.SHINES);
    }

    /** Whether it's giving any light. */
    private boolean shining() {
        return form() > 0 && !(act() == Act.BLINKS && since >= BLINK);
    }

    private void lights(ServerLevel level) {
        if (shining() && tickCount % 3 == 0) level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.6, getZ(), 2, 2.2, 0.7, 2.2, 0.01);
        glitters.values().removeIf(t -> t < tickCount - 400);
        open.values().removeIf(t -> t < tickCount);
    }

    // ---- Its shadow, and what's in it ----

    private void shadow(ServerLevel level) {
        boolean casts = form() == 0 && !out && (act() == Act.SPIRALS || act() == Act.DUSTS || act() == Act.CLAPS);
        if (!casts) {
            if (wedge != null) wedge.discard();
            wedge = null;
            return;
        }
        if (wedge == null || wedge.isRemoved()) wedge = Prop.put(level, this, "wedge", home, 0, 1, 0.2);
        Vec3 off = position().subtract(home);
        wedge.setYRot(Zone.yaw(off));
        int r = (int) Math.round(off.horizontalDistance() * 10);
        if (Math.abs(wedge.state() - r) > 1) wedge.state(r);
    }

    private void nightmares(ServerLevel level) {
        mares.removeIf(m -> m.isRemoved() || !m.isAlive());
        if (!here() || act() == Act.COMES || act() == Act.CHANGES) return;
        List<ServerPlayer> all = fighters(level);
        if (--mareCd <= 0 && mares.size() < Math.min(ticks("mares", 4), 1 + all.size()) && !all.isEmpty()) {
            mareCd = ticks("mare_every", 160);
            mare(level, all.get(random.nextInt(all.size())));
        }
        for (YesodMobs.Mare m : mares) {
            LivingEntity at = m.getTarget();
            boolean free = at != null && open.getOrDefault(at.getUUID(), 0) > tickCount;
            if (free || !safe(m.position())) {
                if (at == null || !at.isAlive()) m.setTarget(all.isEmpty() ? null : all.get(random.nextInt(all.size())));
                continue;
            }
            // The light puts it out again.
            Vec3 light = form() > 0 && m.position().subtract(position()).horizontalDistance() < number("glow", 10) ? position() : home, away = m.position().subtract(light).multiply(1, 0, 1);
            away = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
            m.setTarget(null);
            m.getNavigation().stop();
            m.setDeltaMovement(away.x * 0.34, Math.min(0.05, m.getDeltaMovement().y), away.z * 0.34);
            if (tickCount % 4 == 0) level.sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + 1.4, m.getZ(), 4, 0.3, 0.6, 0.3, 0.02);
        }
    }

    /** Hooves, just outside. */
    private void mare(ServerLevel level, ServerPlayer p) {
        YesodMobs.Mare m = YesodMobs.MARE.get().create(level, EntitySpawnReason.TRIGGERED);
        if (m == null) return;
        Vec3 off = (form() == 0 ? position() : p.position()).subtract(home).multiply(1, 0, 1);
        off = off.lengthSqr() < 0.1 ? new Vec3(0, 0, 1) : off.normalize().scale(form() == 0 ? 11.6 : -11.6);
        m.snapTo(home.x + off.x, home.y, home.z + off.z, Zone.yaw(off.scale(-1)), 0);
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        m.setTarget(p);
        mares.add(m);
        level.playSound(null, m.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 1.6f, 0.5f);
    }

    public List<YesodMobs.Mare> mares() {
        return List.copyOf(mares);
    }

    // ---- The shutters ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (what != chain || !Blows.fair(by)) return true;
        if (!here() || form() > 0 || act() == Act.CHANGES) tell(by, "shutters");
        else if (shut > 0 || jammed > 0) {
            tell(by, "jammed");
            level.playSound(null, chain.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1.4f, 0.6f);
        } else {
            join(by);
            shut = ticks("shut", LOSES);
            level.playSound(null, chain.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 2, 0.6f);
        }
        return true;
    }

    public boolean shut() {
        return shut > 0;
    }

    static void register(IEventBus bus) {
        // Nothing heals in its shadow.
        bus.addListener((LivingHealEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof LampEater b && !b.isRemoved() && b.home != null && b.level() == p.level() && b.joined(p) && b.shaded(p.position())) e.setCanceled(true);
        });
    }

    @Override
    public void does(String what) {
        if (level() instanceof ServerLevel level && !here()) begins(level);
        if (what.equals("STOOPS") || what.equals("DRINKS")) {
            ServerPlayer p = foe((ServerLevel) level());
            goal = p == null ? home.add(4, 0, 0) : p.position();
            from = position();
        }
        if (what.equals("CLAPS")) from = position().add(way().yRot((float) Math.PI / 2).scale(3));
        if (what.equals("SHINES") || what.equals("BLINKS")) form(1);
        super.does(what);
    }
}
