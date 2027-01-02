package darktorch.abyss.mob;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssNet;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Bodies;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.Slabs;
import darktorch.abyss.SnuffedBlock;
import darktorch.abyss.mob.LesserOphan.Kind;
import darktorch.warden.Grounding;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What the lesser Ophan that belongs to each floor from Binah down does: one thing, always with the same warning before it. Every number here
 * is Balance's (balance/floor-changes.md, Part AA).
 */
public final class FloorAngels {
    private FloorAngels() {}

    /** How long each warns before it acts, in ticks. */
    public static final int WEIGH_WARNS = 36, STORM_WARNS = 44, MIRROR_WARNS = 24, FLASH_WARNS = 44, RAISE_WARNS = 50, SWAP_WARNS = 36, TIDE_WARNS = 28, SNUFF_WARNS = 70;
    /** How long you can't jump, and can't fly (longer would be the whole fall between two islands), the eye stays open, you're blind, the pull after the push starts and ends, and the lights stay out. */
    public static final int WEIGHED_FOR = 80, WINGS_FOR = 30, MIRROR_OPEN = 50, BLIND_FOR = 70, TIDE_TURNS = TIDE_WARNS + 18, TIDE_ENDS = TIDE_TURNS + 34, DARK_FOR = 120;
    /** How far each reaches. */
    public static final double WEIGH_REACH = 16, STORM_REACH = 18, FLASH_REACH = 24, RAISE_REACH = 24, TIDE_REACH = 14;
    public static final int SNUFF_REACH = 12;
    public static final float BOLT = 14, MIRROR_MOST = 14;
    private static final double SHOVE = 0.95, SHOVED = 10, TUG = 0.085;
    /** One arrival in so many on a floor is an angel, and never more than so many round a player. */
    private static final int SHARE = 12, MOST = 2;

    /** What the beam, the slam and the health of one come to on a floor, over what they are in Chokmah. */
    private static int[] more(LesserOphan o) {
        int slab = o.level().dimension() == Abyss.LEVEL ? Slabs.slabAt((long) Math.floor(o.getX()), (long) Math.floor(o.getZ())) : AbyssMap.CHOKMAH;
        return switch (slab) {
            case AbyssMap.BINAH, AbyssMap.CHESED -> new int[] {2, 2, 6};
            case AbyssMap.GEVURAH, AbyssMap.NETZACH -> new int[] {6, 5, 12};
            case AbyssMap.TIFERET, AbyssMap.HOD -> new int[] {10, 8, 12};
            case AbyssMap.YESOD, AbyssMap.MALKUTH -> new int[] {17, 14, 22};
            default -> new int[3];
        };
    }

    static float beam(LesserOphan o) {
        return more(o)[0];
    }

    static float slam(LesserOphan o) {
        return more(o)[1];
    }

    static void toughen(LesserOphan o) {
        int most = more(o)[2];
        if (most == 0) return;
        var health = o.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        health.setBaseValue(health.getBaseValue() + most);
        o.setHealth(o.getMaxHealth());
    }

    /** The one that's a floor's own, or null where there isn't one. */
    public static @Nullable Kind own(int slab) {
        return switch (slab) {
            case AbyssMap.BINAH -> Kind.WEIGH;
            case AbyssMap.CHESED -> Kind.STORM;
            case AbyssMap.GEVURAH -> Kind.MIRROR;
            case AbyssMap.TIFERET -> Kind.FLASH;
            case AbyssMap.NETZACH -> Kind.RAISE;
            case AbyssMap.HOD -> Kind.SWAP;
            case AbyssMap.YESOD -> Kind.TIDE;
            case AbyssMap.MALKUTH -> Kind.SNUFF;
            default -> null;
        };
    }

    private static final List<Kind> CHOKMAH = List.of(Kind.GAZE, Kind.EMBER, Kind.GRACE, Kind.SUNFALL, Kind.PULL);

    /** The kinds there are on a floor: three that are everywhere and its own. Chokmah, where they come from, has its five. */
    public static List<Kind> kinds(int slab) {
        Kind own = own(slab);
        return own == null ? CHOKMAH : List.of(Kind.GAZE, Kind.EMBER, Kind.GRACE, own);
    }

    static Kind pick(Level level, BlockPos at, RandomSource r) {
        List<Kind> all = level.dimension() == Abyss.LEVEL ? kinds(Slabs.slabAt(at.getX(), at.getZ())) : CHOKMAH;
        return all.get(r.nextInt(all.size()));
    }

    /** Now and then an angel comes instead of whatever else would have. The place is the ground under it. */
    public static boolean come(ServerLevel level, BlockPos ground, RandomSource r) {
        return own(Slabs.slabAt(ground.getX(), ground.getZ())) != null && r.nextInt(SHARE) == 0 && comes(level, ground);
    }

    /** One comes here if there's room for it to fly and there aren't enough of them already. */
    public static boolean comes(ServerLevel level, BlockPos ground) {
        Vec3 c = Vec3.atBottomCenterOf(ground);
        // Room to go round somebody, and to rise and fall: a corridor won't do.
        if (!level.noCollision(new AABB(c, c).inflate(3.5, 0, 3.5).expandTowards(0, 4.5, 0).move(0, 1.1, 0))) return false;
        if (level.getEntitiesOfClass(LesserOphan.class, new AABB(c, c).inflate(72)).size() >= MOST) return false;
        return ChokmahMobs.LESSER_OPHAN.get().spawn(level, ground.above(2), EntitySpawnReason.NATURAL) != null;
    }

    // ---- Whether there's anything for it to do ----

    static boolean ready(ServerLevel level, LesserOphan o, LivingEntity target) {
        return switch (o.kind()) {
            case RAISE -> !dead(level, o).isEmpty();
            case SWAP -> fits(level, o, target);
            case SNUFF -> !lights(level, o.blockPosition()).isEmpty() || darktorch.abyss.Malkuth.carriesLight(target);
            default -> true;
        };
    }

    static void step(ServerLevel level, LesserOphan o, LivingEntity target, int act) {
        o.move(Vec3.ZERO, 0.3);
        switch (o.kind()) {
            case WEIGH -> weigh(level, o, act);
            case STORM -> storm(level, o, act);
            case MIRROR -> mirror(level, o, target, act);
            case FLASH -> flash(level, o, act);
            case RAISE -> raise(level, o, act);
            case SWAP -> swap(level, o, target, act);
            case TIDE -> tide(level, o, act);
            case SNUFF -> snuff(level, o, act);
            default -> o.stop(60);
        }
    }

    private static List<Player> seen(ServerLevel level, LesserOphan o, double reach) {
        Vec3 c = o.middle();
        return level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(reach), p -> AbyssRules.canHurt(p) && p.getBoundingBox().getCenter().distanceTo(c) <= reach && o.hasLineOfSight(p));
    }

    /** A ring of light, flat on the ground or facing somebody. */
    private static void ring(ServerLevel level, LesserOphan o, Vec3 at, Vec3 facing, double radius, int n, double drift, int ticks) {
        Vec3 side = Math.abs(facing.y) > 0.95 ? new Vec3(1, 0, 0) : facing.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(facing).normalize();
        double turn = o.tickCount * 0.05;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + turn;
            Vec3 p = at.add(side.scale(Math.cos(a) * radius)).add(up.scale(Math.sin(a) * radius));
            o.light(level, p.x, p.y, p.z, 0, drift, ticks);
        }
    }

    private static final Vec3 UP = new Vec3(0, 1, 0);

    // ---- Binah ----

    /** White columns close round everybody it can see, and then they can't jump or fly. Getting out of its sight before they meet is enough. */
    private static void weigh(ServerLevel level, LesserOphan o, int act) {
        List<Player> on = seen(level, o, WEIGH_REACH);
        for (Player p : on) {
            double r = 0.5 + 1.8 * Math.max(0, WEIGH_WARNS - act) / WEIGH_WARNS;
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6 + act * 0.05;
                for (int k = 0; k < 3; k++) o.light(level, p.getX() + Math.cos(a) * r, p.getY() + 2.8 - k * 0.9, p.getZ() + Math.sin(a) * r, 0, -0.7, 5);
            }
            if (act % 3 == 0) ring(level, o, p.position().add(0, 0.1, 0), UP, r, 16, 0, 4);
        }
        if (act % 12 == 0 && act < WEIGH_WARNS) o.playSound(SoundEvents.BELL_BLOCK, 0.9f, 0.5f);
        if (act < WEIGH_WARNS) return;
        for (Player p : on) {
            p.addEffect(new MobEffectInstance(ChesedStorms.WEIGHED, WEIGHED_FOR, 0, false, false, true));
            if (p instanceof ServerPlayer sp) Grounding.shut(sp, WINGS_FOR);
            level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, o.getSoundSource(), 0.5f, 0.5f);
            ring(level, o, p.position().add(0, 0.1, 0), UP, 0.9, 30, 0, 14);
        }
        o.stop(110);
    }

    // ---- Chesed ----

    /** Whoever stands highest near it, creature or not. Other angels don't count. */
    static @Nullable LivingEntity highest(ServerLevel level, LesserOphan o) {
        Vec3 c = o.middle();
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(STORM_REACH), e -> !(e instanceof LesserOphan) && !(e instanceof GreaterOphan) && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && AbyssRules.canHurt(e))
                .stream().max(Comparator.comparingDouble((LivingEntity e) -> e.getY()).thenComparingDouble(e -> e instanceof Player ? 1 : 0)).orElse(null);
    }

    /** A thread of pale light stands on whoever is highest, and moves if somebody else is. Whoever has it at the end is struck. */
    private static void storm(ServerLevel level, LesserOphan o, int act) {
        LivingEntity on = highest(level, o);
        if (on == null) {
            o.stop(40);
            return;
        }
        if (act < STORM_WARNS) {
            double top = on.getY() + on.getBbHeight();
            for (int k = 0; k < 12; k++) o.light(level, on.getX(), top + 0.4 + k * 0.6, on.getZ(), 0.02, 0, 2);
            ring(level, o, on.position().add(0, 0.1, 0), UP, 1.4 - 0.8 * act / STORM_WARNS, 12, 0, 3);
            if (act % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, on.getX(), top + 0.2, on.getZ(), 2, 0.25, 0.2, 0.25, 0.05);
            if (act % 11 == 0) level.playSound(null, on.blockPosition(), SoundEvents.COPPER_BULB_TURN_ON, o.getSoundSource(), 1f, 0.9f + act * 0.02f);
            return;
        }
        Vec3 from = on.position().add(0, 26, 0);
        BlockPos rod = ChesedStorms.rod(level, on.blockPosition());
        if (rod != null) ChesedStorms.grounds(level, from, rod);
        else {
            AbyssNet.bolt(level, from, on.getY(), on.position());
            ChesedStorms.jolt(level, on, BOLT);
            level.playSound(null, on.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, o.getSoundSource(), 1.4f, 0.9f);
        }
        o.stop(90);
    }

    // ---- Gevurah ----

    /** Whether what's dealt to it goes back where it came from just now. */
    public static boolean open(LesserOphan o, int act) {
        return o.kind() == Kind.MIRROR && act >= MIRROR_WARNS;
    }

    /** A red ring opens toward you. As long as it's whole, a blow is turned back on whoever struck it. */
    private static void mirror(ServerLevel level, LesserOphan o, LivingEntity target, int act) {
        Vec3 c = o.middle(), to = target.getEyePosition().subtract(c).normalize(), at = c.add(to.scale(0.9));
        if (act < MIRROR_WARNS) {
            ring(level, o, at, to, 0.2 + 0.9 * act / MIRROR_WARNS, 10, 0, 3);
            return;
        }
        if (act == MIRROR_WARNS) o.playSound(SoundEvents.BEACON_ACTIVATE, 1.2f, 0.6f);
        ring(level, o, at, to, 1.15, 26, 0, 2);
        ring(level, o, at, to, 0.55, 10, 0, 2);
        if (act < MIRROR_WARNS + MIRROR_OPEN) return;
        o.playSound(SoundEvents.BEACON_DEACTIVATE, 1.2f, 0.9f);
        o.stop(80);
    }

    /** Turns a blow back. */
    static void back(ServerLevel level, LesserOphan o, LivingEntity by, float amount) {
        Vec3 c = o.middle(), to = by.getBoundingBox().getCenter().subtract(c);
        for (double d = 0; d < 1; d += 0.5 / Math.max(1, to.length())) o.light(level, c.x + to.x * d, c.y + to.y * d, c.z + to.z * d, 0.03, 0, 7);
        o.playSound(SoundEvents.SHIELD_BLOCK.value(), 1.2f, 0.6f);
        by.hurtServer(level, level.damageSources().indirectMagic(o, o), Math.min(amount, MIRROR_MOST));
    }

    // ---- Tiferet ----

    /** Brightens for two seconds and goes off. Somebody looking toward it is blinded, and nobody else. */
    private static void flash(ServerLevel level, LesserOphan o, int act) {
        Vec3 c = o.middle();
        if (act < FLASH_WARNS) {
            double in = 1 - (double) act / FLASH_WARNS;
            for (Vec3 f : new Vec3[] {UP, new Vec3(1, 0, 0), new Vec3(0, 0, 1)}) ring(level, o, c, f, 0.8 + 2.2 * in, 14, 0, 3);
            level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 1 + act / 12, 0.3, 0.3, 0.3, 0.02);
            if (act % Math.max(3, 12 - act / 5) == 0) o.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.3f, 0.7f + act * 0.025f);
            return;
        }
        level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 1f, 0.97f, 0.82f), c.x, c.y, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 60, 0.2, 0.2, 0.2, 0.35);
        o.playSound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.6f, 1.3f);
        for (Player p : seen(level, o, FLASH_REACH)) if (looks(p, c)) p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_FOR, 0, false, false, true));
        o.stop(100);
    }

    /** Whether something is anywhere on somebody's screen. */
    static boolean looks(Player p, Vec3 at) {
        return at.subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()) > 0.5;
    }

    // ---- Netzach ----

    private static List<Mob> dead(ServerLevel level, LesserOphan o) {
        return level.getEntitiesOfClass(Mob.class, o.getBoundingBox().inflate(RAISE_REACH), m -> m.distanceTo(o) <= RAISE_REACH && Bodies.sleeps(level, m));
    }

    /** Rose light gathers on everything lying dead round it, and then it all gets up together. */
    private static void raise(ServerLevel level, LesserOphan o, int act) {
        List<Mob> dead = dead(level, o);
        for (Mob m : dead) {
            for (int k = 0; k < 2 + act / 12; k++) o.light(level, m.getX(), m.getY() + 0.4, m.getZ(), 0.35, 0.9, 10);
            if (act % 4 == 0) ring(level, o, m.position().add(0, 0.1, 0), UP, 1.1, 10, 0, 5);
        }
        if (act % 10 == 0) o.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.7f, 0.6f + act * 0.012f);
        if (act < RAISE_WARNS) return;
        for (Mob m : dead) Bodies.wake(level, m);
        o.playSound(SoundEvents.BELL_RESONATE, 1.4f, 0.7f);
        o.stop(200);
    }

    // ---- Hod ----

    /** Whether each could stand where the other is, with a floor not far under it. */
    private static boolean fits(ServerLevel level, LesserOphan o, LivingEntity t) {
        if (t.isPassenger() || t.isVehicle() || t.distanceTo(o) < 3) return false;
        AABB there = t.getBoundingBox().move(o.position().subtract(t.position())).deflate(0.01);
        return level.noCollision(t, there) && level.noCollision(o, o.getBoundingBox().move(t.position().subtract(o.position())).deflate(0.01)) && !level.noCollision(t, there.expandTowards(0, -7, 0));
    }

    /** A spiral of brass light winds round it and round you, with a thread between, and then each is where the other was. */
    private static void swap(ServerLevel level, LesserOphan o, LivingEntity t, int act) {
        if (!o.hasLineOfSight(t) || t.distanceTo(o) > 24) {
            o.stop(40);
            return;
        }
        for (LivingEntity e : new LivingEntity[] {o, t}) {
            double h = e == o ? 1.4 : 2.1;
            for (int i = 0; i < 5; i++) {
                double a = act * 0.45 + i * 0.25, y = ((act * 0.06 + i * 0.04) % 1) * h;
                o.light(level, e.getX() + Math.cos(a) * 1.05, e.getY() + y, e.getZ() + Math.sin(a) * 1.05, 0, 0, 8);
                o.light(level, e.getX() - Math.cos(a) * 1.05, e.getY() + y, e.getZ() - Math.sin(a) * 1.05, 0, 0, 8);
            }
        }
        Vec3 from = o.middle(), to = t.getBoundingBox().getCenter().subtract(from);
        if (act % 2 == 0) for (int n = 0; n < 12; n++) o.light(level, from.x + to.x * n / 12, from.y + to.y * n / 12, from.z + to.z * n / 12, 0, 0, 2);
        if (act % 8 == 0) o.playSound(SoundEvents.COPPER_GRATE_STEP, 1.5f, 0.6f + act * 0.03f);
        if (act < SWAP_WARNS) return;
        if (fits(level, o, t)) {
            Vec3 a = o.position(), b = t.position();
            o.teleportTo(b.x, b.y, b.z);
            t.teleportTo(a.x, a.y, a.z);
            t.resetFallDistance();
            o.setDeltaMovement(Vec3.ZERO);
            for (Vec3 p : new Vec3[] {a, b}) {
                for (int i = 0; i < 30; i++) o.light(level, p.x, p.y + 0.9, p.z, 0.5, 0.6, 12);
                level.playSound(null, BlockPos.containing(p), SoundEvents.PLAYER_TELEPORT, o.getSoundSource(), 1f, 0.8f);
            }
        }
        o.stop(110);
    }

    // ---- Yesod ----

    /** Goes out like a tide, and comes back in like one. */
    private static void tide(ServerLevel level, LesserOphan o, int act) {
        Vec3 c = o.middle();
        if (act < TIDE_WARNS) {
            ring(level, o, c, UP, 0.7 + (act % 14) * 0.16, 18, 0, 4);
            if (act % 14 == 0) o.playSound(SoundEvents.CONDUIT_AMBIENT_SHORT, 2f, 0.7f + act * 0.01f);
            return;
        }
        boolean out = act < TIDE_TURNS;
        // The ring shows which way it's going: out as far as it reaches, then in again.
        double r = out ? TIDE_REACH * (act - TIDE_WARNS + 1) / (TIDE_TURNS - TIDE_WARNS) : TIDE_REACH * (1 - (act - TIDE_TURNS) % 17 / 17.0);
        ring(level, o, c, UP, Math.max(0.6, r), 16 + (int) (r * 3), 0, 4);
        if (act == TIDE_WARNS) {
            o.playSound(SoundEvents.WARDEN_SONIC_BOOM, 0.7f, 1.6f);
            for (Player p : seen(level, o, TIDE_REACH)) {
                Vec3 away = p.position().subtract(c).multiply(1, 0, 1);
                away = away.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, p.getYRot() + 180) : away.normalize();
                // Only as far as there's ground to come down on.
                double far = 0;
                while (far < SHOVED && land(level, p, away.scale(far + 2))) far += 2;
                if (far == 0) continue;
                p.push(away.x * SHOVE * far / SHOVED, 0.32, away.z * SHOVE * far / SHOVED);
                p.syncVelocity = true;
            }
        }
        if (out) return;
        if (act == TIDE_TURNS) o.playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1f, 0.6f);
        // Further than it pushes. Nobody is drawn off an edge, and whoever has gone over one is drawn back.
        for (Player p : seen(level, o, TIDE_REACH * 2)) {
            Vec3 to = c.subtract(p.getBoundingBox().getCenter());
            if (to.length() < 2.5 || land(level, p, Vec3.ZERO) && !land(level, p, to.multiply(1, 0, 1).normalize().scale(1.5))) continue;
            Vec3 tug = to.normalize().scale(TUG);
            p.push(tug.x, tug.y * 0.8 + (p.onGround() ? 0.04 : 0.02), tug.z);
            p.syncVelocity = true;
            for (int n = 0; n < 5; n++) {
                double k = (act * 0.05 + n / 5.0) % 1;
                o.light(level, c.x - to.x * (1 - k), c.y - to.y * (1 - k), c.z - to.z * (1 - k), 0.05, 0, 5);
            }
        }
        if (act < TIDE_ENDS) return;
        o.stop(100);
    }

    /** Whether there's ground under where somebody would be, near enough to come down on. */
    private static boolean land(ServerLevel level, Player p, Vec3 moved) {
        Vec3 at = p.position().add(moved).add(0, 0.6, 0);
        return level.clip(new net.minecraft.world.level.ClipContext(at, at.add(0, -5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    // ---- Malkuth ----

    /** Every light round a place that somebody could have set down, the nearest first. */
    static List<BlockPos> lights(ServerLevel level, BlockPos mid) {
        List<BlockPos> all = new java.util.ArrayList<>();
        for (BlockPos at : BlockPos.betweenClosed(mid.offset(-SNUFF_REACH, -SNUFF_REACH, -SNUFF_REACH), mid.offset(SNUFF_REACH, SNUFF_REACH, SNUFF_REACH)))
            if (at.distSqr(mid) <= SNUFF_REACH * SNUFF_REACH && SnuffedBlock.takes(level, at)) all.add(at.immutable());
        all.sort(Comparator.comparingDouble(mid::distSqr));
        return all;
    }

    /** Smoke leans out of every flame near it for a long time, and then they're all out at once. They come back by themselves. */
    private static void snuff(ServerLevel level, LesserOphan o, int act) {
        Vec3 c = o.middle();
        if (act == 0) o.lights = lights(level, o.blockPosition());
        double in = Math.min(1, (double) act / SNUFF_WARNS);
        for (int i = 0; i < 3; i++) {
            double a = act * 0.3 + i * Math.PI * 2 / 3, r = 2.2 - 1.3 * in;
            level.sendParticles(ParticleTypes.FLAME, c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            o.light(level, c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r, 0.05, 0.3, 8);
        }
        if (act < SNUFF_WARNS) {
            if (act % 3 == 0) {
                int shown = 0;
                for (BlockPos at : o.lights) {
                    if (shown++ >= 24) break;
                    Vec3 from = Vec3.atCenterOf(at).add(0, 0.3, 0), to = c.subtract(from).normalize();
                    // With no count, the three that follow are the way it goes.
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, from.x, from.y, from.z, 0, to.x, to.y, to.z, 0.05 + 0.12 * in);
                }
                for (Player p : seen(level, o, SNUFF_REACH)) if (darktorch.abyss.Malkuth.carriesLight(p)) level.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 1.2, p.getZ(), 3, 0.3, 0.2, 0.3, 0.02);
            }
            if (act % 14 == 0) o.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f + (float) in * 0.5f, 0.5f + (float) in * 0.4f);
            return;
        }
        int until = DARK_FOR;
        for (BlockPos at : lights(level, o.blockPosition())) SnuffedBlock.snuff(level, at, until);
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(SNUFF_REACH), AbyssRules::canHurt)) darktorch.abyss.Malkuth.dim(p, until);
        o.playSound(SoundEvents.CANDLE_EXTINGUISH, 3f, 0.5f);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 40, 1.2, 0.6, 1.2, 0.04);
        o.lights = List.of();
        o.stop(DARK_FOR + 160);
    }
}
