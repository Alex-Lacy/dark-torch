package darktorch.fight;

import darktorch.ModBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Great Beetle (chokmah-fights.md section 3). It has rolled itself an island round an ember, and the ground under everybody runs to
 * whatever's brightest. The ball never moves: a turn pushes whoever stands on it, and takes the cracks along.
 */
public class GreatBeetle extends Fight<GreatBeetle.Act> {
    public enum Act { PUSHES, SCUTTLES, DANCES, TURNS, LONGS, FLARES, SCRAPES, RAKES, LOOKS, TOSSES, MENDS, SLABS, SPLITS, HERDS, SETS, ROLLS, RUNS, REACHES, CHASES, ENDS }

    public static final int DANCE = 50, TURN = 70, LONG = 122, GLOW = 40, JETS = 60, SCRAPE = 20, RAKE = 13, LOOK = 30, TOSS = 16, MEND = 60, SLAB = 24, SPLIT = 60, SET = 32, ROLL = 40, RUN = 64, GOES = 22, REACH = 50, CHASE = 80, END = 90;
    /** How wide the ground on top is, out from the middle, how far out its own middle goes, and how far the ember does. */
    public static final double CROWN = 19, WALKS = 15.5, EMBER = 15;
    /** How far a crack runs either way from its middle. */
    public static final double RIFT = 6.5;
    /** How fast it scuttles. */
    private static final double SCUTTLE = 0.38;
    private static final double RUNS = 0.15;

    /** A crack with fire in it. */
    private static final class Rift {
        Vec3 at;
        float yaw;
        Prop shown;

        Zone zone(double wide) {
            Vec3 way = Vec3.directionFromRotation(0, yaw).scale(RIFT);
            return Zone.lane(at.subtract(way), at.add(way), wide);
        }
    }

    private record Fire(Zone where, int until) {}

    private final List<Rift> rifts = new ArrayList<>();
    private final List<Fire> fires = new ArrayList<>();
    private final List<Prop> clods = new ArrayList<>();
    private final Map<UUID, Integer> burns = new HashMap<>();
    private @Nullable Prop ember;
    private @Nullable Rift mends;
    private Vec3 light = Vec3.ZERO, burst = Vec3.ZERO, aim = Vec3.ZERO, from = Vec3.ZERO, ballFrom = Vec3.ZERO, ballTo = Vec3.ZERO;
    private int burstFor, rest, mendRest, guards, hanging, sameTwice, angle;
    private float mended;
    private boolean fifth, rim, missed;
    private Act last = Act.TOSSES;

    public GreatBeetle(EntityType<? extends GreatBeetle> type, Level level) {
        super(type, level, "great_beetle", Act.class, BossEvent.BossBarColor.BLUE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected String song() {
        return "great_beetle";
    }

    @Override
    protected int music() {
        return act() == Act.PUSHES || act() == Act.SPLITS || act() == Act.ENDS ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0xFF9A40;
    }

    @Override
    protected double burst() {
        return number("burst", 0.05);
    }

    // ---- The ball ----

    private static final class Ball {
        static final Arena ALL = ball();
    }

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name));
    }

    private static Arena ball() {
        Arena a = new Arena();
        Block crust = of("scorched_sagestone"), dust = of("star_dust"), starry = of("starry_sagestone");
        // The top of it's as wide as the crown, and it's sunk in its cradle well past that.
        double round = 27, deep = 20.2, out = 29.5;
        for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++) {
            double r = Math.hypot(x, z);
            if (r > out) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            // The ramp up out of the cradle, to the south.
            boolean ramp = Math.abs(x) < 2.5 && z > 17;
            int climb = ramp ? (int) Math.round(-(z - 17) * 0.8) : -99;
            for (int y = -14; y <= 8; y++) {
                boolean ball = r * r + (y + deep) * (y + deep) < round * round && y < 0;
                if (ball) a.set(x, y, z, h % 23 == y + 14 ? starry : h % 7 == 0 && y == -1 ? of("sagestone") : crust);
                else if (y <= climb - 1 && y >= -14) a.set(x, y, z, of("sagestone_bricks"));
                // The cradle's a bowl, not a slab.
                else if (y < -8) {
                    if (r < out - Math.max(0, -10 - y) * 2.5) a.set(x, y, z, y == -9 && h < 30 ? dust : of("sagestone"));
                }
                // It wedged where it dug itself in, so there's a lip.
                else if (r > out - 1.4 && y < -7 + h % 3) a.set(x, y, z, of("sagestone"));
                else a.set(x, y, z, Blocks.AIR);
            }
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Ball.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 29 && off.y > -14 && off.y < 7;
    }

    /** A little sun's the one thing that can be put down here, since it goes by it, and whoever did can have it back. */
    @Override
    protected boolean lets(BlockPos p) {
        return level().getBlockState(p).is(ModBlocks.MICRO_SUN.get());
    }

    @Override
    protected boolean gives(BlockPos p) {
        return lets(p);
    }

    private boolean on(Entity p) {
        Vec3 off = p.position().subtract(home);
        return off.horizontalDistance() < CROWN + 0.5 && off.y > -1.6 && off.y < 1.4;
    }

    private boolean near(Entity p) {
        Vec3 off = p.position().subtract(home);
        return off.horizontalDistance() < 31 && off.y > -12 && off.y < 16;
    }

    private Vec3 keepsIn(Vec3 at, double within) {
        Vec3 off = at.subtract(home).multiply(1, 0, 1);
        return home.add(off.length() > within ? off.normalize().scale(within) : off);
    }

    private void goes(Vec3 to) {
        Vec3 at = keepsIn(to, WALKS);
        setPos(at.x, home.y, at.z);
    }

    // ---- Light ----

    /** Where the brightest light is: a rocket's burst, a little sun, or else the nearest star. */
    private Vec3 brightest(ServerLevel level) {
        if (burstFor > 0) return burst;
        BlockPos o = BlockPos.containing(home);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, -20), o.offset(20, 4, 20))) if (level.getBlockState(q).is(ModBlocks.MICRO_SUN.get())) return Vec3.atCenterOf(q);
        AbyssMap map = AbyssLight.map(level);
        // The map of stars goes by the shared coordinates.
        Vec3 here = Slabs.virtual(home);
        AbyssMap.Star s = map == null ? null : map.nearestStar(AbyssMap.CHOKMAH, here.x, here.y, here.z, 300);
        return s == null ? home.add(Math.cos(angle) * 40, 20, Math.sin(angle) * 40) : home.add(new Vec3(s.x(), s.y(), s.z()).subtract(here));
    }

    private void looks(ServerLevel level) {
        if (burstFor > 0) burstFor--;
        if (tickCount % 2 != 0) return;
        for (FireworkRocketEntity f : level.getEntitiesOfClass(FireworkRocketEntity.class, new AABB(home, home).inflate(48))) {
            burst = f.position();
            burstFor = 120;
        }
    }

    private Vec3 towards() {
        Vec3 way = light.subtract(home).multiply(1, 0, 1);
        return way.length() < 0.5 ? way() : way.normalize();
    }

    // ---- Rifts ----

    private void opens(ServerLevel level, Vec3 at, float yaw) {
        Rift r = new Rift();
        r.at = keepsIn(at, 11);
        r.yaw = yaw;
        r.shown = Prop.put(level, this, "rift", r.at.add(0, 0.02, 0), yaw, 0.05, 0.05);
        rifts.add(r);
        level.playSound(null, r.at.x, r.at.y, r.at.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 3, 0.4f);
        level.playSound(null, r.at.x, r.at.y, r.at.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2, 0.5f);
        level.sendParticles(ParticleTypes.LAVA, r.at.x, r.at.y + 0.3, r.at.z, 14, 1.5, 0.1, 1.5, 0);
    }

    private void burns(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !on(p)) continue;
            boolean in = rifts.stream().anyMatch(r -> r.zone(1.6).holds(p));
            if (in) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 2, false, false));
            if (!in && fires.stream().noneMatch(f -> f.where.holds(p)) || tickCount < burns.getOrDefault(p.getUUID(), 0)) continue;
            burns.put(p.getUUID(), tickCount + 20);
            again();
            join(p);
            hit(level, p, number("rift", 1), false);
        }
        fires.removeIf(f -> tickCount > f.until);
        if (tickCount % 3 == 0) for (Fire f : fires) for (int k = 0; k < 5; k++) {
            Vec3 at = f.where.at().add(f.where.way().scale(random.nextDouble() * f.where.a())).add(random.nextDouble() * 2 - 1, 0.1, random.nextDouble() * 2 - 1);
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0.01);
        }
    }

    // ---- The ground ----

    /** Everything on the crown goes that way, cracks and all. */
    private void runs(ServerLevel level, Vec3 way) {
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && on(p) && p.onGround()) {
            Vec3 push = way.scale(number("runs", 0.068));
            p.push(push.x, 0, push.z);
            p.syncVelocity = true;
        }
        Vec3 by = way.scale(RUNS);
        for (Rift r : rifts) {
            r.at = r.at.add(by);
            // One that goes under at this edge comes up at the other, since it goes right round.
            if (r.at.subtract(home).horizontalDistance() > 14) r.at = home.subtract(way.scale(12.5)).add(r.at.subtract(home).subtract(way.scale(r.at.subtract(home).dot(way))).scale(0.6));
            r.shown.setPos(r.at.add(0, 0.02, 0));
        }
        for (Prop c : clods) {
            Vec3 at = c.position().add(by);
            if (at.subtract(home).horizontalDistance() > 17) at = home.subtract(way.scale(15.5)).add(new Vec3(-way.z, 0, way.x).scale(random.nextDouble() * 18 - 9)).add(0, 0.01, 0);
            c.setPos(at.x, home.y, at.z);
        }
        if (since % 8 == 0) sound(SoundEvents.GRINDSTONE_USE, 3, 0.3f);
        for (int k = 0; k < 6; k++) {
            Vec3 at = home.add(random.nextDouble() * 30 - 15, 0.1, random.nextDouble() * 30 - 15);
            if (at.subtract(home).horizontalDistance() < 17) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of("scorched_sagestone").defaultBlockState()), at.x, at.y, at.z, 0, way.x, 0.1, way.z, 2);
        }
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.PUSHES) return;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && near(p)) join(p);
        rest = 30;
        act(Act.LOOKS);
    }

    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        if (act() == Act.PUSHES && Blows.fair(by)) {
            join(by);
            begins(level);
        }
        return false;
    }

    /** Its crust counts as much as it does. */
    @Override
    protected void hitsGround(ServerLevel level, ServerPlayer by, BlockPos p) {
        touched(level, by, p);
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : act() == Act.ENDS ? 0 : 0.002f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (act() == Act.SPLITS || act() == Act.ENDS) return false;
        if (act() == Act.PUSHES && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            join(p);
            begins(level);
        }
        float had = left();
        boolean took = super.hurtServer(level, source, amount);
        if (took && act() == Act.MENDS) mended += (had - left()) * (float) pool();
        return took;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (what != ember || !(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p)) return false;
        level.playSound(null, what.blockPosition(), SoundEvents.ANVIL_HIT, SoundSource.HOSTILE, 1, 1.6f);
        // It only goes if nobody's minding it.
        if (tickCount < guards || distanceTo(what) < 5.2 && act() != Act.LOOKS && act() != Act.REACHES || act() == Act.ROLLS || act() == Act.RUNS || act() == Act.CHASES || act() == Act.SPLITS || act() == Act.ENDS) return true;
        Vec3 way = what.position().subtract(p.position()).multiply(1, 0, 1).normalize();
        ballFrom = what.position();
        ballTo = keepsIn(ballFrom.add(way.scale(10)), EMBER);
        guards = tickCount + CHASE + ticks("guards", 240);
        act(Act.CHASES);
        return true;
    }

    /** Along on its own feet: it turns the way it's going first. */
    private void scuttles(Vec3 off) {
        float yaw = Zone.yaw(off), left = Math.abs(Mth.wrapDegrees(yaw - getYRot()));
        turn(yaw, 11);
        double pace = SCUTTLE * Mth.clamp(1.4 - left / 50, 0, 1) * Math.min(1, since / 6.0);
        goes(position().add(off.normalize().scale(Math.min(off.length(), pace))));
    }

    /** Round to that way where it stands. Whether it's there. */
    private boolean squares(Vec3 way) {
        turn(Zone.yaw(way), 11);
        return Math.abs(Mth.wrapDegrees(Zone.yaw(way) - getYRot())) < 4;
    }

    private void ball(Vec3 at) {
        if (ember != null) ember.setPos(at.x, home.y, at.z);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        setPos(position().x, home.y, position().z);
        if (clods.isEmpty()) for (int k = 0; k < 28; k++) {
            double g = k * 2.4, r = 2 + k * 0.52;
            clods.add(Prop.put(level, this, "clod", home.add(Math.cos(g) * r, 0, Math.sin(g) * r), k * 47, 0.05, 0.05).state(k % 3));
        }
        if (act() == Act.PUSHES) return;
        looks(level);
        burns(level);
        rest--;
        mendRest--;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && on(p)) join(p);
        boolean still = act() == Act.LOOKS || act() == Act.MENDS || act() == Act.FLARES || act() == Act.HERDS || act() == Act.REACHES;
        if (form() == 0 && still && (rifts.size() >= 5 || left() <= 0.502f)) {
            fifth = rifts.size() >= 5 && left() > 0.502f;
            act(Act.SPLITS);
            return;
        }
        if (form() == 1 && still && left() <= 0.003f) {
            fires.clear();
            act(Act.ENDS);
            return;
        }
        ServerPlayer p = foe(level);
        ServerPlayer high = fighters(level).stream().filter(q -> near(q) && q.getY() > home.y + 3 && q.position().subtract(home).horizontalDistance() < 20).findFirst().orElse(null);
        hanging = high == null ? 0 : hanging + 1;
        switch (act()) {
            case PUSHES -> {}
            case LOOKS, HERDS -> next(level, p, high);
            case SCUTTLES -> {
                if (since % 10 == 1) light = brightest(level);
                // To the side the light's on, so that the ground comes to it. Then it squares up to it.
                Vec3 off = home.add(towards().scale(12)).subtract(position()).multiply(1, 0, 1);
                boolean there = off.length() < 1 || since > 90;
                if (since % 6 == 1) sound(SoundEvents.SILVERFISH_STEP, 3, 0.5f);
                if (!there) scuttles(off);
                else if (squares(towards())) act(Act.DANCES);
            }
            case DANCES -> {
                if (since == 1) light = brightest(level);
                if (since < DANCE - 10 && since % 10 == 0) light = brightest(level);
                turn(Zone.yaw(towards()), 6);
                if (since % 10 == 1) sound(SoundEvents.SILVERFISH_STEP, 3, 0.5f);
                if (since >= DANCE) act(aloftLong ? Act.LONGS : Act.TURNS);
            }
            case TURNS, LONGS -> {
                turn(Zone.yaw(towards()), 20);
                runs(level, towards());
                if (since < (act() == Act.LONGS ? LONG : TURN)) return;
                aloftLong = !aloftLong && random.nextInt(3) == 0;
                act(Act.FLARES);
            }
            case FLARES -> flares(level);
            case SCRAPES -> scrapes(level, p);
            case RAKES -> rakes(level);
            case TOSSES -> {
                if (since == 1) {
                    again();
                    if (p != null) face(p.position(), 60);
                    aim = position().add(way().scale(3.6));
                    mark(level, Zone.disc(aim, 2.6), TOSS);
                }
                if (since == TOSS) {
                    for (ServerPlayer q : level.players()) if (Blows.fair(q) && Zone.disc(aim, 2.6).tall(1, 3).holds(q) && hit(level, q, number("toss", 3), true)) Blows.push(q, home.subtract(q.position()), 1.1, 0.55);
                    sound(SoundEvents.RAVAGER_ATTACK, 2, 0.6f);
                }
                if (since >= 30) rests(36);
            }
            case MENDS -> mends(level);
            case SLABS -> {
                if (since == 1) {
                    again();
                    aim = high == null ? home.add(0, 6, 0) : high.position();
                    face(aim, 360);
                    Prop s = Prop.put(level, this, "slab", position().add(way().scale(4)), getYRot(), 0.1, 0.1);
                    s.until = tickCount + SLAB + 4;
                    s.fly(aim, SLAB, 2);
                    sound(SoundEvents.DEEPSLATE_BREAK, 3, 0.5f);
                }
                if (since == SLAB) for (ServerPlayer q : level.players()) if (Blows.fair(q) && q.position().distanceTo(aim) < 3.2 && hit(level, q, number("slab", 3), false)) {
                    q.setDeltaMovement(q.getDeltaMovement().x * 0.3, -1.1, q.getDeltaMovement().z * 0.3);
                    q.syncVelocity = true;
                    if (q.isFallFlying()) q.stopFallFlying();
                }
                if (since >= SLAB + 8) rests(30);
            }
            case SPLITS -> splits(level);
            case SETS -> sets(level, p);
            case ROLLS -> rolls(level);
            case RUNS -> runsFor(level);
            case REACHES -> {
                if (since >= REACH) rests(16);
            }
            case CHASES -> {
                ball(ballFrom.lerp(ballTo, 1 - Math.pow(1 - Math.min(1, since / 30.0), 2)));
                if (ember != null) {
                    Vec3 way = ember.position().subtract(position()).multiply(1, 0, 1);
                    face(ember.position(), 9);
                    if (way.length() > 4.2) goes(position().add(way.normalize().scale(0.16)));
                }
                if (since % 9 == 0) sound(SoundEvents.SILVERFISH_HURT, 2, 0.4f);
                if (since >= CHASE) rests(10);
            }
            case ENDS -> ends(level);
        }
    }

    private boolean aloftLong;

    private void rests(int ticks) {
        rest = ticks;
        act(form() == 0 ? Act.LOOKS : Act.HERDS);
    }

    private void does(Act to) {
        sameTwice = to == last ? sameTwice + 1 : 0;
        last = to;
        again();
        act(to);
    }

    private void next(ServerLevel level, @Nullable ServerPlayer p, @Nullable ServerPlayer high) {
        if (form() == 1 && ember != null) {
            // Round and round it, one foot on it.
            Vec3 off = position().subtract(ember.position()).multiply(1, 0, 1);
            double g = Math.atan2(off.z, off.x) + 0.018;
            Vec3 to = ember.position().add(Math.cos(g) * 4.4, 0, Math.sin(g) * 4.4);
            goes(position().lerp(to, 0.25));
            turn(Zone.yaw(new Vec3(-Math.sin(g), 0, Math.cos(g))), 8);
        } else if (p != null && since > 6) face(p.position(), 5);
        if (rest > 0 || p == null) return;
        if (hanging > 30 && high != null) {
            does(Act.SLABS);
            return;
        }
        double d = p.distanceTo(this);
        boolean on = on(p);
        if (form() == 0) {
            boolean tends = rifts.size() >= 2;
            double rake = on ? 4 : 0, toss = on && d < 5.5 ? 3 : 0, turn = (d > 6 ? 4 : 1.5) + (burstFor > 0 ? 6 : 0), mend = !rifts.isEmpty() && mendRest <= 0 ? (missed ? 4 : 0) + (tends ? 5 : 0) : 0;
            if (last == Act.SCRAPES && sameTwice > 0) rake = 0;
            if (last == Act.SCUTTLES) turn *= 0.1;
            if (last == Act.TOSSES) toss *= 0.3;
            double pick = random.nextDouble() * (rake + toss + turn + mend);
            missed = false;
            if (pick < rake) does(Act.SCRAPES);
            else if (pick < rake + toss) does(Act.TOSSES);
            else if (pick < rake + toss + turn) {
                angle = random.nextInt(628);
                does(Act.SCUTTLES);
            } else {
                mends = rifts.stream().min(Comparator.comparingDouble(r -> r.at.distanceTo(position()))).orElseThrow();
                does(Act.MENDS);
            }
            return;
        }
        boolean guarding = tickCount < guards;
        double rake = on && ember != null && p.distanceTo(ember) < 8 ? 3 : 1, toss = on && d < 5.5 ? 3 : 0, roll = 3, run = (guarding ? 1 : 2.5) + (burstFor > 0 ? 6 : 0);
        if (last == Act.SETS) roll *= 0.4;
        if (last == Act.RUNS) run *= 0.1;
        if (last == Act.SCRAPES) rake *= 0.4;
        double pick = random.nextDouble() * (rake + toss + roll + run);
        if (pick < rake) does(Act.SCRAPES);
        else if (pick < rake + toss) does(Act.TOSSES);
        else if (pick < rake + toss + roll) {
            rim = random.nextInt(3) == 0;
            does(Act.SETS);
        } else {
            angle = random.nextInt(628);
            does(Act.RUNS);
        }
    }

    // ---- The roller ----

    private void flares(ServerLevel level) {
        if (since == 1) {
            again();
            for (Rift r : rifts) {
                r.shown.state(1);
                mark(level, r.zone(4), GLOW);
            }
            if (!rifts.isEmpty()) sound(SoundEvents.FIRE_AMBIENT, 4, 0.5f);
        }
        if (rifts.isEmpty()) {
            if (since > 10) rests(30);
            return;
        }
        if (since == GLOW) for (Rift r : rifts) {
            r.shown.state(2);
            level.playSound(null, r.at.x, r.at.y, r.at.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3, 0.6f);
        }
        if (since > GLOW && since <= GLOW + JETS) for (Rift r : rifts) {
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && r.zone(4).tall(1, 5).holds(p) && hit(level, p, number("jet", 3), false)) Blows.push(p, p.position().subtract(r.at), 0.6, 1);
            if (since % 2 == 0) for (int k = 0; k < 5; k++) {
                Vec3 at = r.at.add(Vec3.directionFromRotation(0, r.yaw).scale(random.nextDouble() * 10 - 5));
                level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.2, at.z, 0, 0, 0.5 + random.nextDouble() * 0.3, 0, 1);
            }
        }
        if (since < GLOW + JETS) return;
        for (Rift r : rifts) r.shown.state(0);
        rests(30);
    }

    private void scrapes(ServerLevel level, @Nullable ServerPlayer p) {
        if (since <= 8 && p != null) face(p.position(), 23);
        if (since == 8) {
            from = position();
            aim = keepsIn(from.add(way().scale(14)), WALKS);
            if (aim.distanceTo(from) < 7) {
                // It's got its back to the edge of it, so it goes across.
                aim = home.add(home.subtract(from).multiply(1, 0, 1).normalize().scale(7));
                turn(Zone.yaw(aim.subtract(from)));
            }
            mark(level, Zone.lane(from, aim, 3.4), SCRAPE - 8);
        }
        if (since % 7 == 3) sound(SoundEvents.GRAVEL_BREAK, 3, 0.5f);
        if (since >= SCRAPE) {
            again();
            act(Act.RAKES);
        }
    }

    private void rakes(ServerLevel level) {
        double t = Math.min(1, since / (double) RAKE);
        goes(from.lerp(aim, t));
        if (since == 1) sound(SoundEvents.RAVAGER_ROAR, 2, 1.2f);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(position().add(way().scale(1.5)), 2.6).tall(1, 2.6).holds(p) && Zone.lane(from, aim.add(way().scale(2.5)), 3.4).tall(1, 2.6).holds(p) && hit(level, p, number("rake", 4), true)) Blows.push(p, p.position().subtract(position()), 0.9, 0.35);
        if (since < RAKE) return;
        missed = !hitAnyone();
        if (missed && form() == 0) opens(level, from.lerp(aim, 0.5), Zone.yaw(aim.subtract(from)));
        // It stops and looks at what it has done.
        rests(missed ? LOOK + 14 : 36);
    }

    private void mends(ServerLevel level) {
        if (mends == null || !rifts.contains(mends)) {
            rests(10);
            return;
        }
        if (since == 1) mended = 0;
        Vec3 way = mends.at.subtract(position()).multiply(1, 0, 1);
        face(mends.at, 12);
        if (way.length() > 3.6 && since < 40) {
            goes(position().add(way.normalize().scale(0.3)));
            // It hasn't started till it's there.
            if (since > 2 && way.length() > 4) since = 2;
        }
        if (since % 8 == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of("star_dust").defaultBlockState()), mends.at.x, mends.at.y + 0.3, mends.at.z, 20, 1.5, 0.2, 1.5, 0.05);
        if (since % 14 == 0) sound(SoundEvents.SAND_PLACE, 3, 0.6f);
        if (mended >= number("stops", 40) * Math.max(1, fighters(level).size())) {
            mendRest = ticks("mend_rest", 400);
            sound(SoundEvents.SPIDER_HURT, 3, 0.4f);
            does(Act.SCRAPES);
            return;
        }
        if (since < MEND) return;
        mends.shown.discard();
        rifts.remove(mends);
        mendRest = 100;
        rests(20);
    }

    // ---- The split ----

    private void splits(ServerLevel level) {
        if (since == 1) {
            sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.4f);
            from = position();
            for (Rift r : rifts) r.shown.state(2);
        }
        goes(from.lerp(keepsIn(from, 13), Math.min(1, since / 20.0)));
        face(home, 8);
        if (since % 8 == 0) sound(SoundEvents.DEEPSLATE_BREAK, 4, 0.3f + since * 0.004f);
        Blows.ripple(level, home.add(0, 0.1, 0), since % 20 * 0.6, 0.3);
        if (since == 30) {
            for (Rift r : rifts) r.shown.discard();
            rifts.clear();
            Prop.put(level, this, "seam", home.add(0, 0.03, 0), 40, 0.05, 0.05);
            ember = Prop.put(level, this, "ember", home, 0, 3, 3);
            level.playSound(null, home.x, home.y, home.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 4, 0.4f);
            level.sendParticles(ParticleTypes.LAVA, home.x, home.y + 0.5, home.z, 60, 2, 0.4, 2, 0);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(home) < 3) Blows.push(p, p.position().subtract(home), 1, 0.5);
            if (fifth) setHealth(Math.max(getMaxHealth() * 0.01f, getHealth() - getMaxHealth() * 0.2f));
        }
        if (since < SPLIT) return;
        form(1);
        rests(20);
    }

    public @Nullable Prop ember() {
        return ember;
    }

    // ---- The ember ----

    private void sets(ServerLevel level, @Nullable ServerPlayer p) {
        if (ember == null) return;
        if (since == 1) {
            Vec3 at = ember.position(), to = p == null ? home.subtract(at) : p.position().subtract(at);
            Vec3 way = to.multiply(1, 0, 1).normalize();
            if (rim) {
                Vec3 off = at.subtract(home).multiply(1, 0, 1);
                double g = off.length() < 0.5 ? 0 : Math.atan2(off.z, off.x);
                side = p != null && Mth.wrapDegrees(Math.toDegrees(Math.atan2(p.getZ() - home.z, p.getX() - home.x) - g)) < 0 ? -1 : 1;
                ballFrom = home.add(Math.cos(g) * 14, 0, Math.sin(g) * 14);
                around = g;
                for (int k = 0; k < 6; k++) mark(level, Zone.lane(rim(k / 6.0), rim((k + 1) / 6.0), 3), SET);
            } else {
                ballFrom = at;
                // Right across, to the far edge.
                double far = 0;
                while (far < 32 && at.add(way.scale(far + 0.5)).subtract(home).horizontalDistance() < EMBER) far += 0.5;
                ballTo = at.add(way.scale(Math.max(4, far)));
                ballTo = keepsIn(ballTo, EMBER);
                mark(level, Zone.lane(ballFrom, ballTo, 3), SET);
            }
            from = position();
            sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 4, 0.5f);
        }
        Vec3 way = (rim ? rim(0.15).subtract(ballFrom) : ballTo.subtract(ballFrom)).multiply(1, 0, 1).normalize();
        if (rim) ball(ember.position().lerp(ballFrom, 0.2));
        goes(round(from, ember.position().subtract(way.scale(4)), Mth.clamp((since - 1) / 20.0, 0, 1)));
        // Its hind feet are on it, so it goes backwards.
        turn(Zone.yaw(way.scale(-1)), 11);
        if (since >= SET) {
            again();
            act(Act.ROLLS);
        }
    }

    /** From one side of the ember to another, round it and not through it. */
    private Vec3 round(Vec3 a, Vec3 b, double t) {
        t = t * t * (3 - 2 * t);
        Vec3 o = ember.position(), p = a.subtract(o), q = b.subtract(o);
        double g = Math.atan2(p.z, p.x), by = Mth.wrapDegrees(Math.toDegrees(Math.atan2(q.z, q.x) - g)) * Mth.DEG_TO_RAD, far = Mth.lerp(t, p.horizontalDistance(), q.horizontalDistance());
        return o.add(Math.cos(g + by * t) * far, 0, Math.sin(g + by * t) * far);
    }

    private double around;
    private int side = 1;

    private Vec3 rim(double t) {
        double g = around + side * t * Math.PI * 2 / 3;
        return home.add(Math.cos(g) * 14, 0, Math.sin(g) * 14);
    }

    private void rolls(ServerLevel level) {
        double t = Math.min(1, since / (double) ROLL);
        Vec3 was = ember.position(), at = rim ? rim(t) : ballFrom.lerp(ballTo, t);
        ball(at);
        Vec3 way = at.subtract(was).multiply(1, 0, 1);
        if (way.length() > 0.01) {
            goes(at.subtract(way.normalize().scale(4)));
            turn(Zone.yaw(way.scale(-1)), 20);
        }
        if (since % 4 == 0) {
            fires.add(new Fire(Zone.lane(was, at.add(way), 2.4), tickCount + ticks("fire", 80)));
            sound(SoundEvents.MINECART_RIDING, 2, 0.5f);
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(at, 1.9).tall(1, 3).holds(p) && hit(level, p, number("roll", 4), false)) Blows.push(p, p.position().subtract(at), 0.8, 0.4);
        if (since >= ROLL) rests(34);
    }

    private void runsFor(ServerLevel level) {
        if (since <= RUN) {
            if (since < RUN - 14 && since % 10 == 1) light = brightest(level);
            if (since == 1) from = position();
            goes(round(from, ember.position().subtract(towards().scale(3.6)), Mth.clamp((since - 1) / (double) (RUN - DANCE + 10), 0, 1)));
            if (since % 10 == 1) sound(SoundEvents.SILVERFISH_STEP, 3, 0.7f);
            turn(Zone.yaw(towards()), 9);
            if (since == RUN - 14) {
                ballFrom = ember.position();
                ballTo = home.add(towards().scale(EMBER));
                if (ballTo.distanceTo(ballFrom) < 3) ballFrom = keepsIn(home, 1);
                mark(level, Zone.lane(ballFrom, ballTo, 5), 14);
            }
            if (since == RUN) again();
            return;
        }
        double t = Math.min(1, (since - RUN) / (double) GOES);
        Vec3 at = ballFrom.lerp(ballTo, t), way = ballTo.subtract(ballFrom).multiply(1, 0, 1).normalize();
        ball(at);
        goes(at.subtract(way.scale(3.6)));
        turn(Zone.yaw(way), 30);
        if (since % 5 == 0) sound(SoundEvents.RAVAGER_STEP, 3, 0.5f);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(at, 2.7).tall(1, 3).holds(p) && Zone.lane(ballFrom, ballTo.add(way.scale(2)), 5).tall(1, 3).holds(p) && hit(level, p, number("run", 6), false)) Blows.push(p, p.position().subtract(at), 1, 0.4);
        if (t >= 1) act(Act.REACHES);
    }

    // ---- The end ----

    private void ends(ServerLevel level) {
        if (since == 1) {
            light = brightest(level);
            from = position();
            sound(SoundEvents.SPIDER_DEATH, 3, 0.4f);
        }
        Vec3 way = towards();
        if (since > 20 && since <= 62) {
            // It goes for the nearest one there is, with all it's got, and it isn't near.
            double t = (since - 20) / 42.0;
            Vec3 at = from.add(way.scale(26 * t)).add(0, 14 * Math.sin(Math.min(1, t * 1.15) * Math.PI) - (t > 0.6 ? (t - 0.6) * 50 : 0), 0);
            setPos(at);
            if (ember != null && since < 44) ember.setPos(at.add(way.scale(3)).add(0, -1, 0));
            if (since == 44 && ember != null) {
                sound(SoundEvents.SPIDER_AMBIENT, 3, 0.3f);
                ember.fly(home, 18, 5);
            }
            if (since % 4 == 0) sound(SoundEvents.PHANTOM_FLAP, 3, 0.5f);
        }
        turn(Zone.yaw(way), 14);
        if (since == 63) {
            level.playSound(null, home.x, home.y, home.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2, 0.6f);
            setInvisible(true);
            setPos(home.add(0, -6, 0));
        }
        if (since < END) {
            if (since > 62) setPos(home.add(0, -6, 0));
            return;
        }
        // The ember's still hot, and there's a cup it would fit.
        ItemStack hot = new ItemStack(Items.FIRE_CHARGE);
        hot.set(DataComponents.CUSTOM_NAME, Component.translatable("item.darktorch.beetles_ember").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GOLD)));
        hot.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, home.x, home.y + 1, home.z, hot));
        spills(level, "chokmah_wheel", home.add(0, 0.5, 0), 2);
        kill(level);
    }

    private void clears() {
        for (Rift r : rifts) r.shown.discard();
        rifts.clear();
        clods.forEach(Entity::discard);
        clods.clear();
        fires.clear();
        if (ember != null) ember.discard();
        ember = null;
        if (level() instanceof ServerLevel level && home != null) for (Prop p : level.getEntitiesOfClass(Prop.class, new AABB(home, home).inflate(4), p -> p.kind().equals("seam") && p.owner() == this)) p.discard();
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        setPos(home);
        missed = aloftLong = false;
        burstFor = mendRest = guards = 0;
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
            case "RIFT" -> opens(level, home.add(3, 0, 3), 30);
            case "FIVE" -> {
                for (int k = 0; k < 5; k++) opens(level, home.add(Math.cos(k * 1.25) * 6, 0, Math.sin(k * 1.25) * 6), k * 70);
                rests(30);
            }
            case "SPLIT" -> {
                fifth = false;
                setHealth(getMaxHealth() * 0.5f);
                act(Act.SPLITS);
            }
            case "SETS", "RIM" -> {
                rim = what.equals("RIM");
                act(Act.SETS);
            }
            case "MENDS" -> {
                if (rifts.isEmpty()) does("RIFT");
                mends = rifts.getFirst();
                act(Act.MENDS);
            }
            case "ENDS" -> {
                setHealth(getMaxHealth() * 0.002f);
                act(Act.ENDS);
            }
            default -> {
                again();
                super.does(what);
            }
        }
    }

    public Vec3 homeAt() {
        return home;
    }

    public int rifts() {
        return rifts.size();
    }

    /** Which way the ground's running. */
    public Vec3 runsTo() {
        return towards();
    }

    /** Has it look for the brightest light now. */
    public void looksUp() {
        light = brightest((ServerLevel) level());
    }

    public void sees(Vec3 at) {
        burst = at;
        burstFor = 400;
    }
}
