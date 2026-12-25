package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Victor's General (netzach-fights.md section 2). He has never lost twice to the same thing. Whatever did him the most harm in a life is
 * hung up with a piece of his armour, and does nothing to him after; and when the last piece is off him he has to be burned.
 */
public class General extends Fight<General.Act> {
    public enum Act { STANDS, SALUTES, WALKS, CUTS, CUTS_BACK, THRUSTS, THROWS, LEAPS, FALLS, RISES, BARE, BURNS }

    /** What can be the end of him, once each. */
    public enum Manner { BLADE, ARROW, FALL, FIRE, WATER, BEAST, BURST, WEIGHT, THORN, DRAUGHT }

    public static final int CUT = 16, BACK = 14, THRUST = 24, AIMS = 16, THROW = 26, SETS = 20, LEAP = 34, LIES = 80, RISE = 60, BARES = 240, BURN = 60, WALKWAY = 12;
    private static final int[][] HOOKS = {{-6, 3}, {6, 3}, {-6, -3}, {6, -3}}, BRAZIERS = {{-9, 6}, {9, 6}, {-9, -6}, {6, -8}};

    private final Prop[] trophies = new Prop[4];
    private final Map<Manner, Double> tally = new EnumMap<>(Manner.class);
    private final Set<Manner> proof = EnumSet.noneOf(Manner.class);
    private @Nullable Prop javelin, pyre;
    private @Nullable LivingEntity beast;
    private Vec3 aim = Vec3.ZERO, from = Vec3.ZERO;
    private int rest, owed, alight, wet, litFor;
    private double top = Double.NaN;
    private boolean falling, blocked;
    private @Nullable Manner by;

    public General(EntityType<? extends General> type, Level level) {
        super(type, level, "victors_general", Act.class, BossEvent.BossBarColor.YELLOW);
    }

    @Override
    protected String song() {
        return "victors_general";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case STANDS, FALLS, BARE, BURNS -> darktorch.music.MusicDirector.SILENT;
            default -> 1 + Math.min(form(), 4);
        };
    }

    @Override
    protected int colour() {
        return 0xC8A860;
    }

    // ---- The arch ----

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(name));
    }

    private static final class Field {
        static final Arena ALL = field();
    }

    private static Arena field() {
        Arena a = new Arena();
        Block brick = AbyssBlocks.TRAVERTINE_BRICKS.get(), moss = AbyssBlocks.DRY_MOSS.get(), soil = AbyssBlocks.WITHERED_SOIL.get(), pillar = AbyssBlocks.TRAVERTINE_PILLAR.get(), wall = of("travertine_brick_wall"), stair = of("travertine_brick_stairs"), cut = of("polished_travertine");
        for (int x = -13; x <= 13; x++) for (int z = -17; z <= 14; z++) {
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            boolean road = Math.abs(x) <= 4;
            a.set(x, -2, z, soil).set(x, -1, z, road ? h < 78 ? brick : soil : h < 14 ? soil : moss);
            for (int y = 0; y <= 17; y++) a.set(x, y, z, Blocks.AIR);
        }
        // The arch itself: two piers, a vault between them, and a walk along the top of it.
        for (int x = -7; x <= 9; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y < WALKWAY; y++) {
            boolean pier = Math.abs(x) >= 5 && x <= 7, vault = Math.abs(x) <= 4 && y >= 8 - (Math.abs(x) == 4 ? 2 : Math.abs(x) == 3 ? 1 : 0), out = x > 7 && y == WALKWAY - 1;
            if (!pier && !vault && !out) continue;
            boolean corner = pier && (Math.abs(x) != 6) && Math.abs(z) == 2;
            a.set(x, y, z, y == WALKWAY - 1 || y == 8 && Math.abs(z) == 2 ? cut : corner ? pillar : brick);
        }
        // Its parapet is broken twice.
        for (int x = -7; x <= 7; x++) for (int z = -2; z <= 2; z += 4) if (!(z == 2 && x > -4 && x < 1) && !(z == -2 && x > 1 && x < 6)) a.set(x, WALKWAY, z, wall);
        for (int z = -1; z <= 2; z++) a.set(-7, WALKWAY, z, wall);
        for (int k = 0; k < WALKWAY; k++) for (int x = 8; x <= 9; x++) {
            int z = -14 + k;
            for (int y = 0; y < k; y++) a.set(x, y, z, y > k - 3 || k % 4 == 0 ? brick : Blocks.AIR);
            a.set(x, k, z, stair.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
        }
        for (int x = 8; x <= 9; x++) for (int z = -2; z <= 2; z++) a.set(x, WALKWAY - 1, z, cut);
        // A ditch, with one way up out of it.
        for (int x = -9; x <= 6; x++) for (int z = 7; z <= 11; z++) {
            int deep = x <= 3 ? 3 : 7 - x - 1;
            a.set(x, -4, z, brick);
            for (int y = -3; y <= -1; y++) a.set(x, y, z, y < -deep ? brick : Blocks.WATER);
        }
        for (int[] b : BRAZIERS) a.set(b[0], 0, b[1], Blocks.CAMPFIRE).set(b[0], -1, b[1], cut);
        for (int[] k : HOOKS) a.set(k[0], 4, k[1], wall);
        for (int k = -1; k <= 1; k += 2) for (int z = -11; z <= 12; z += 23) for (int y = 0; y < 3; y++) a.set(k * 11, y, z, wall);
        return a;
    }

    @Override
    public Arena arena() {
        return Field.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return Field.ALL.has(p.subtract(BlockPos.containing(home))) && p.getY() < home.y + WALKWAY + 1 && !level().getBlockState(p).isAir();
    }

    private Vec3 place(double x, double y, double z) {
        return home.add(x, y, z);
    }

    // ---- What does him harm ----

    private @Nullable Manner manner(DamageSource s) {
        if (s.is(DamageTypeTags.IS_PROJECTILE)) return Manner.ARROW;
        if (s.is(DamageTypeTags.IS_EXPLOSION)) return Manner.BURST;
        if (s.is(DamageTypeTags.IS_FIRE)) return Manner.FIRE;
        if (s.is(DamageTypes.FALLING_ANVIL) || s.is(DamageTypes.FALLING_BLOCK) || s.is(DamageTypes.FALLING_STALACTITE)) return Manner.WEIGHT;
        if (s.is(DamageTypes.CACTUS) || s.is(DamageTypes.SWEET_BERRY_BUSH) || s.is(DamageTypes.THORNS)) return Manner.THORN;
        if (s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC) || s.is(DamageTypes.WITHER)) return Manner.DRAUGHT;
        if (s.getEntity() instanceof Player) return Manner.BLADE;
        return s.getEntity() != null ? Manner.BEAST : null;
    }

    private boolean down() {
        return act() == Act.FALLS || act() == Act.RISES || act() == Act.BARE || act() == Act.BURNS;
    }

    @Override
    protected float floor() {
        return form() >= 3 ? 0.002f : (3 - form()) / 4f;
    }

    @Override
    protected double counts(DamageSource source) {
        if (down()) return 0;
        Manner m = manner(source);
        if (m == null) return 0;
        if (!proof.contains(m)) return 1;
        clanks(m);
        // He closes his hand on the blade.
        if (m == Manner.BLADE && source.getEntity() instanceof ServerPlayer p && !p.getMainHandItem().isEmpty() && !p.getCooldowns().isOnCooldown(p.getMainHandItem())) p.getCooldowns().addCooldown(p.getMainHandItem(), 20);
        return 0;
    }

    private void clanks(Manner m) {
        if (tickCount % 4 != 0 && tickCount - litFor < 4) return;
        litFor = tickCount;
        sound(SoundEvents.ANVIL_LAND, 0.7f, 1.7f);
        for (Prop t : trophies) if (t != null && !t.isRemoved() && t.state() >> 4 == m.ordinal() && level() instanceof ServerLevel l) {
            l.playSound(null, t.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.4f, 1.5f);
            l.sendParticles(ParticleTypes.WAX_OFF, t.getX(), t.getY() + 0.5, t.getZ(), 10, 0.4, 0.4, 0.4, 0.1);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.STANDS && source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            join(p);
            begins(level);
        }
        float had = left();
        boolean took = super.hurtServer(level, source, amount);
        Manner m = manner(source);
        if (took && m != null) tally.merge(m, (double) (had - left()), Double::sum);
        if (took && m == Manner.BEAST && source.getEntity() instanceof LivingEntity e) beast = e;
        return took;
    }

    /** The ground's own blows: a fifth of a life each, whatever else he has taken in the last moment. */
    private void harms(ServerLevel level, Manner m) {
        if (down() || act() == Act.STANDS) return;
        if (proof.contains(m)) {
            clanks(m);
            return;
        }
        float had = left(), share = (float) (number("ground", 0.2) / 4);
        setHealth(getMaxHealth() * Math.max(floor(), had - share));
        // These count double when it's asked what killed him.
        tally.merge(m, 2.0 * (had - left()), Double::sum);
        hurtTime = hurtDuration = 10;
        level.broadcastEntityEvent(this, (byte) 2);
        sound(SoundEvents.PLAYER_HURT, 1.6f, 0.6f);
    }

    private void ground(ServerLevel level) {
        if (Double.isNaN(top) || onGround() && !falling) top = getY();
        if (!onGround()) {
            falling = true;
            top = Math.max(top, getY());
        } else if (falling) {
            falling = false;
            if (top - getY() > 7 && act() != Act.LEAPS) {
                harms(level, Manner.FALL);
                sound(SoundEvents.PLAYER_BIG_FALL, 2, 0.6f);
                Blows.ripple(level, position(), 3, 0.5);
            }
            top = getY();
        }
        boolean fire = false;
        for (int[] b : BRAZIERS) fire |= place(b[0], 0, b[1]).distanceTo(position()) < 1.5;
        fire |= isInLava();
        alight = fire ? Math.max(alight, 44) : Math.max(0, alight - 1);
        if (alight > 0) {
            if (tickCount % 3 == 0) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.4, getZ(), 6, 0.4, 0.8, 0.4, 0.01);
            if (alight % 40 == 4) harms(level, Manner.FIRE);
        }
        wet = isInWater() ? wet + 1 : 0;
        if (wet > 0) alight = 0;
        if (wet > 0 && wet % 40 == 0) {
            harms(level, Manner.WATER);
            level.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 2.6, getZ(), 14, 0.3, 0.3, 0.3, 0.05);
        }
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.STANDS) return;
        rest = 30;
        sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.6f);
        act(Act.SALUTES);
    }

    @Override
    protected void alone(ServerLevel level) {
        super.alone(level);
        for (Prop t : trophies) if (t != null) t.discard();
        java.util.Arrays.fill(trophies, null);
        proof.clear();
        tally.clear();
        owed = 0;
        if (pyre != null) pyre.discard();
        pyre = null;
    }

    @Override
    protected void fight(ServerLevel level) {
        ground(level);
        smokes(level);
        rest--;
        if (act() == Act.STANDS) {
            stand();
            // He gives back a bow.
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.distanceTo(this) < 8) {
                face(p.position(), 6);
                if (p.isShiftKeyDown() && tickCount % 100 == 0) sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1, 0.8f);
            }
            return;
        }
        if (!down() && left() <= floor() + 0.0015f && onGround()) {
            falls(level);
            return;
        }
        ServerPlayer foe = foe(level);
        switch (act()) {
            case SALUTES -> {
                stand();
                if (foe != null) face(foe.position(), 10);
                if (since >= 46) act(Act.WALKS);
            }
            case WALKS -> walks(level, foe);
            case CUTS, CUTS_BACK -> cuts(level, foe);
            case THRUSTS -> thrusts(level, foe);
            case THROWS -> throwsOne(level, foe);
            case LEAPS -> leaps(level, foe);
            case FALLS -> {
                stand();
                if (since < LIES) return;
                act(Act.RISES);
            }
            case RISES -> {
                stand();
                if (since < RISE) return;
                tally.clear();
                rest = 24;
                act(Act.SALUTES);
            }
            case BARE -> bare(level);
            case BURNS -> {
                stand();
                if (since % 2 == 0) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.4, getZ(), 12, 0.9, 0.3, 0.9, 0.03);
                if (since == 1) sound(SoundEvents.FIRE_AMBIENT, 3, 0.7f);
                if (since < 50) return;
                spills(level, "netzach_find", position().add(0, 0.5, 0), 2);
                beaten(level);
                for (Prop t : trophies) if (t != null) t.discard();
                gone(level);
                discard();
            }
            default -> {}
        }
    }

    private void smokes(ServerLevel level) {
        // The scorched one's fair warning.
        if (tickCount % 6 == 0) for (Prop t : trophies) if (t != null && t.state() >> 4 == Manner.FIRE.ordinal()) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, t.getX(), t.getY() + 0.8, t.getZ(), 0, 0, 0.05, 0, 1);
    }

    // ---- Losing ----

    /** What did him the most harm this time. */
    private @Nullable Manner most() {
        Manner best = null;
        for (var e : tally.entrySet()) if (!proof.contains(e.getKey()) && (best == null || e.getValue() > tally.get(best))) best = e.getKey();
        return best;
    }

    private void falls(ServerLevel level) {
        by = most();
        sound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 3, 0.5f);
        sound(SoundEvents.PLAYER_DEATH, 1.6f, 0.6f);
        if (by != null) proof.add(by);
        if (form() < 4) {
            int k = form();
            if (trophies[k] != null) trophies[k].discard();
            // Off him, and up on its hook.
            trophies[k] = Prop.put(level, this, "trophy", position().add(0, 1.6, 0), HOOKS[k][1] > 0 ? 0 : 180, 1.1, 1.3).state(k | (by == null ? Manner.BLADE : by).ordinal() << 4);
            trophies[k].fly(place(HOOKS[k][0], 2.9, HOOKS[k][1] + Math.signum(HOOKS[k][1]) * 0.55), 24, 4);
            form(k + 1);
            for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.general.proof", Component.translatable("message.darktorch.general.manner." + (by == null ? Manner.BLADE : by).name().toLowerCase(java.util.Locale.ROOT))));
        }
        if (form() < 4) {
            act(Act.FALLS);
            return;
        }
        if (owed > 0) {
            // He was given one back, and that's one more life.
            owed--;
            setHealth(getMaxHealth() * 0.25f);
            act(Act.FALLS);
            return;
        }
        act(Act.BARE);
    }

    private void bare(ServerLevel level) {
        stand();
        if (pyre == null || pyre.isRemoved()) pyre = Prop.put(level, this, "pyre", position().add(0, -0.1, 0), 0, 2.6, 1.2);
        if (since < BARES) return;
        pyre.discard();
        pyre = null;
        setHealth(getMaxHealth() * 0.125f);
        act(Act.RISES);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        if (what.kind().equals("pyre") && act() == Act.BARE) {
            if (!Reveller.flame(by.getMainHandItem())) return true;
            if (held % 8 == 0) level.playSound(null, what.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.8f, 1);
            if (proof.contains(Manner.FIRE)) {
                by.sendOverlayMessage(Component.translatable("message.darktorch.general.scorched"));
                level.sendParticles(ParticleTypes.SMOKE, what.getX(), what.getY() + 0.6, what.getZ(), 6, 0.6, 0.2, 0.6, 0.01);
                return true;
            }
            level.sendParticles(ParticleTypes.SMALL_FLAME, what.getX(), what.getY() + 0.5, what.getZ(), 4, 0.7, 0.2, 0.7, 0.01);
            // Being asked at all is why he can't get up.
            since = Math.min(since, BARES - 8);
            if (held < BURN) return false;
            what.discard();
            pyre = null;
            act(Act.BURNS);
            return true;
        }
        if (what.kind().equals("trophy") && !what.flying()) {
            if (held < 20) return false;
            Manner m = Manner.values()[what.state() >> 4];
            proof.remove(m);
            for (int k = 0; k < 4; k++) if (trophies[k] == what) trophies[k] = null;
            what.discard();
            owed++;
            if (act() == Act.BARE) {
                // Down off its hook, and he's up.
                owed--;
                if (pyre != null) pyre.discard();
                pyre = null;
                setHealth(getMaxHealth() * 0.25f);
                act(Act.RISES);
            }
            level.playSound(null, by.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 2, 0.7f);
            by.sendOverlayMessage(Component.translatable("message.darktorch.general.taken"));
            return true;
        }
        return false;
    }

    // ---- Getting to them ----

    private void walks(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 0 || foe == null) {
            stand();
            return;
        }
        if (beast != null && (!beast.isAlive() || beast.distanceTo(this) > 12)) beast = null;
        if (beast != null && rest <= 0) {
            // Whoever set it on him can wait.
            if (beast.distanceTo(this) < 3.6) {
                aim = beast.position();
                act(Act.CUTS);
            } else walk(beast.position(), number("pace", 0.2), 14);
            return;
        }
        Vec3 to = foe.position();
        double d = to.subtract(position()).horizontalDistance(), over = to.y - getY();
        boolean high = over > 3.4, above = getY() > home.y + WALKWAY - 2;
        if (rest <= 0) {
            boolean reach = d < 3.6 && Math.abs(over) < 2.6, line = d < 7.2 && Math.abs(over) < 2;
            var c = new darktorch.boss.Routines.Choice<Act>();
            if (reach) c.add(Act.CUTS, 3);
            if (line) c.add(Act.THRUSTS, foe.isBlocking() ? 4 : hazard(level, foe) ? 3 : d > 3.6 ? 2 : 1);
            if (d > 7 || high || aloft(foe) || foe.isBlocking()) c.add(Act.THROWS, d > 7 || high || aloft(foe) ? 3 : 1);
            if (proof.contains(Manner.FALL) && d > 4 && d < 16) c.add(Act.LEAPS, 2.5);
            Act next = c.pick(random, Act.WALKS);
            if (next != Act.WALKS) {
                aim = to;
                blocked = false;
                again();
                act(next);
                return;
            }
        }
        Vec3 goal = to;
        // Up by the stair and down by the stair, as anybody would.
        if (high && !above && foe.getY() > home.y + 6) {
            Vec3 off = position().subtract(home);
            boolean on = Math.abs(off.x - 9) < 1.6 && off.z < -1 && off.z > -16;
            goal = on ? place(9, 0, 0) : off.z > -4 && off.x < 10.5 ? place(11.5, 0, -8) : place(9, 0, -16);
            if (!on && off.x > 7 && off.z < -14.2) goal = place(9, 0, -10);
        }
        if (above && over < -3.4) {
            Vec3 off = position().subtract(home);
            goal = off.x < 8 && off.z > -2.6 ? place(9, 0, 0) : place(9, 0, -17);
        }
        if (d < 2.4 && goal == to) {
            stand();
            face(to, 12);
            return;
        }
        Vec3 way = goal.subtract(position()).multiply(1, 0, 1).normalize();
        // He keeps back from an edge, unless it's one he's being led down.
        if (goal == to && drops(level, position().add(way.scale(1.6)))) {
            stand();
            face(to, 12);
            return;
        }
        walk(goal, number("pace", 0.2), 14);
    }

    private boolean drops(ServerLevel level, Vec3 at) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, getY() + 0.5, at.z).mutable();
        for (int k = 0; k < 3; k++, p.move(0, -1, 0)) if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return false;
        return true;
    }

    /** Whether there's something bad behind somebody. */
    private boolean hazard(ServerLevel level, ServerPlayer p) {
        Vec3 behind = p.position().add(p.position().subtract(position()).multiply(1, 0, 1).normalize().scale(2.4));
        for (int[] b : BRAZIERS) if (place(b[0], 0, b[1]).distanceTo(behind) < 2) return true;
        return drops(level, behind);
    }

    private void rests() {
        rest = ticks("rests", 16);
        act(Act.WALKS);
    }

    // ---- What he does ----

    /** His blows are hot when he has been through the fire. */
    private void bites(java.util.List<ServerPlayer> hit) {
        if (proof.contains(Manner.FIRE)) for (ServerPlayer p : hit) p.igniteForSeconds(2);
    }

    private void cuts(ServerLevel level, @Nullable ServerPlayer foe) {
        stand();
        int at = act() == Act.CUTS ? CUT : BACK;
        if (since < at - 5) face(beast != null ? beast.position() : foe != null ? foe.position() : aim, 14);
        Zone arc = Zone.fan(position(), getYRot(), 3.8, 65).tall(1.5, 3);
        if (since == 1) mark(level, arc, at);
        if (since == at) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.7f);
            bites(strike(level, arc, act() == Act.CUTS ? number("cut", 4) : number("back", 3), true, 0.5, 0.2));
            if (beast != null && beast.distanceTo(this) < 4) {
                beast.hurtServer(level, damageSources().mobAttack(this), 16);
                beast = null;
            }
        }
        if (since < at + 8) return;
        // The sword's still out, and so are they.
        if (act() == Act.CUTS && foe != null && foe.distanceTo(this) < 3.8 && since == at + 8) act(Act.CUTS_BACK);
        else if (since >= at + 14) rests();
    }

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        if (act() == Act.THRUSTS) Blows.push(p, p.position().subtract(position()), 1.1, 0.25);
    }

    private void thrusts(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 5) sound(SoundEvents.ANVIL_PLACE, 1.4f, 0.6f);
        if (since < AIMS && foe != null) face(foe.position(), 14);
        Zone line = Zone.lane(position(), getYRot(), 7, 1.7).tall(1.5, 3);
        if (since == AIMS) {
            aim = way();
            mark(level, line, THRUST - AIMS);
        }
        if (since == THRUST) {
            sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4f, 0.8f);
            bites(strike(level, line, number("thrust", 6), true, 0.8, 0.25));
        }
        // All of him goes with it, wherever that takes him.
        if (since >= THRUST && since < THRUST + 5) push(aim, 0.85);
        else stand();
        if (since >= THRUST + 34) rests();
    }

    private void throwsOne(ServerLevel level, @Nullable ServerPlayer foe) {
        stand();
        if (since < SETS && foe != null) {
            face(foe.position(), 14);
            aim = foe.position();
        }
        if (since == SETS) mark(level, Zone.disc(aim, 1.6), THROW + 6 - SETS);
        if (since == THROW) {
            sound(SoundEvents.TRIDENT_THROW.value(), 2, 0.7f);
            again();
            javelin = Prop.put(level, this, "javelin", getEyePosition().add(way().scale(0.8)), getYRot(), 0.4, 0.4);
            javelin.fly(aim.add(0, 0.8, 0), 6, 0.6);
        }
        if (since < THROW + 16) return;
        // With arrows proved on him, there's always another.
        if (proof.contains(Manner.ARROW) && foe != null && random.nextInt(2) == 0) act(Act.THROWS);
        else rests();
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.kind().equals("trophy")) {
            level.playSound(null, what.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2, 0.6f);
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.getBoundingBox().getCenter().distanceTo(what.position()) < 1.9) {
            if (p.isBlocking()) {
                // It sticks there, and drags.
                disarm(p, 80);
                continue;
            }
            if (hit(level, p, number("javelin", 3), true)) p.stopFallFlying();
        }
        level.playSound(null, what.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.4f, 0.8f);
        what.discard();
    }

    /** He fell once. Now he does it on purpose. */
    private void leaps(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 1) {
            from = position();
            aim = ground(level, foe == null ? position() : foe.position());
            face(aim, 360);
            mark(level, Zone.disc(aim, 2.6), LEAP);
            sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.5f);
        }
        if (since > 8 && since <= LEAP) {
            double t = (since - 8) / (double) (LEAP - 8);
            Vec3 p = from.lerp(aim, t);
            setPos(p.x, p.y + Math.sin(Math.PI * t) * 9, p.z);
        }
        stand();
        if (since == LEAP) {
            bites(strike(level, Zone.disc(aim, 2.6), number("leap", 5), false, 0.7, 0.4));
            Blows.ripple(level, aim, 5, 0.6);
            sound(SoundEvents.MACE_SMASH_GROUND, 2, 0.7f);
        }
        if (since >= LEAP + 20) rests();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            for (Prop t : trophies) if (t != null) t.discard();
            if (pyre != null) pyre.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerPlayer p = foe((ServerLevel) level());
        if (p != null) aim = p.position();
        if (what.startsWith("PIECES_")) {
            int n = Integer.parseInt(what.substring(7));
            form(n);
            setHealth(getMaxHealth() * (4 - Math.min(n, 3)) / 4f);
        } else if (what.startsWith("LOSES_")) {
            // As if that had been the end of him.
            tally.clear();
            tally.put(Manner.valueOf(what.substring(6)), 1.0);
            falls((ServerLevel) level());
        } else super.does(what);
    }

    public boolean proved(Manner m) {
        return proof.contains(m);
    }

    public @Nullable Prop trophy(int k) {
        return trophies[k];
    }

    public @Nullable Prop pyre() {
        return pyre;
    }
}
