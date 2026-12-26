package darktorch.fight;

import darktorch.abyss.mob.Blows;
import darktorch.boss.Routines;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Great Boar (netzach-fights.md section 3). It bleeds its victims' flowers. Killed, it lies as petals, and then comes up again out of
 * whatever hasn't been burned, with a twentieth of its health for each patch. In its later lives it drags dead bramble, which carries fire.
 */
public class GreatBoar extends Fight<GreatBoar.Act> {
    public enum Act { WASTES, CIRCLES, PAWS, CHARGES, SKIDS, RETURNS, STUCK, BLOWN, DROPS, RUSHES, GORES, LEANS, ROLLS, BELLY, TENDS, ROOTS, FELLS, SWINGS, LIES, RISES }

    /** Timed to its movements. */
    public static final int PAWS = 30, LOCKS = 14, SKID = 27, DROP = 16, GORE = 16, GORED = 21, LEAN = 18, ROLL = 10, ROOTING = 60, FELL = 24, LIES = 240, RISES = 60, SWING = 14;
    private static final int PATCHES = 20;

    private enum Move { CHARGE, RUSH, GORE, ROLL }

    private final Routines.Memory<Move> memory = new Routines.Memory<>();
    private final List<BoarFlowers> beds = new ArrayList<>(), brambles = new ArrayList<>();
    private int next, side = 1, flank, wounds, away, run, spun;
    private Vec3 line = Vec3.ZERO, from = Vec3.ZERO, spot = Vec3.ZERO;

    public GreatBoar(EntityType<? extends GreatBoar> type, Level level) {
        super(type, level, "great_boar", Act.class, BossEvent.BossBarColor.GREEN);
    }

    @Override
    protected String song() {
        return "great_boar";
    }

    @Override
    protected int music() {
        return act() == Act.LIES || act() == Act.WASTES ? MusicDirector.SILENT : form() == 0 ? 1 : 2;
    }

    @Override
    protected int colour() {
        return 0xE6D9B0;
    }

    /** What it left that's still there. */
    public List<BoarFlowers> beds() {
        beds.removeIf(f -> f.isRemoved() || f.burning());
        return beds;
    }

    @Override
    protected float floor() {
        // While there's anything to come up out of, it only falls down.
        return beds().isEmpty() ? 0 : 0.0015f;
    }

    @Override
    protected double counts(DamageSource source) {
        return switch (act()) {
            case LIES, RISES -> 0;
            case BELLY -> 1.5;
            default -> 1;
        };
    }

    @Override
    protected double burst() {
        return left() < 0.1 ? 1 : super.burst();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean took = super.hurtServer(level, source, amount);
        if (!took || !isAlive()) return took;
        // A patch for each twentieth of itself it has lost in this life.
        while (left() < 1 - (wounds + 1) / (float) PATCHES + 0.0001f && wounds < PATCHES) {
            wounds++;
            plant(level, act() == Act.STUCK);
        }
        if (act() == Act.WASTES) wakes();
        if (left() <= 0.002f && !beds().isEmpty()) falls(level);
        return true;
    }

    /** Called, it doesn't wait to be come upon. */
    @Override
    public void begins(ServerLevel level) {
        if (act() == Act.WASTES) wakes();
    }

    private void wakes() {
        sound(SoundEvents.HOGLIN_ANGRY, 2.2f, 0.6f);
        act(Act.CIRCLES);
        next = 20;
    }

    // ---- Its flowers ----

    private void plant(ServerLevel level, boolean joins) {
        if (beds().size() >= PATCHES) return;
        Vec3 at = null;
        // Held by its tusks, it bleeds where it's already bled.
        if (joins) for (BoarFlowers f : beds) if (f.distanceToSqr(this) < 7 * 7 + getBbWidth()) at = soil(level, f.position(), 2.5, 4);
        if (at == null) at = soil(level, position(), 2.5, 8);
        if (at != null) beds.add(BoarFlowers.lay(level, at, random.nextInt(4) * 90, false));
    }

    /** Somewhere near a place where a patch would lie flat, clear of the others. */
    private @Nullable Vec3 soil(ServerLevel level, Vec3 near, double least, double most) {
        for (int k = 0; k < 24; k++) {
            double a = random.nextDouble() * Math.PI * 2, r = least + random.nextDouble() * (most - least);
            Vec3 at = ground(level, near.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            BlockPos p = BlockPos.containing(at.x, at.y - 0.1, at.z);
            if (Math.abs(at.y - near.y) > 3 || level.getBlockState(p).isAir() || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) continue;
            if (beds.stream().noneMatch(f -> f.position().distanceToSqr(at) < 3 * 3)) return at;
        }
        return null;
    }

    /** The patches of the biggest bed there is. */
    public List<BoarFlowers> bed() {
        List<BoarFlowers> best = List.of(), all = new ArrayList<>(beds());
        while (!all.isEmpty()) {
            List<BoarFlowers> bed = new ArrayList<>(List.of(all.removeLast()));
            for (int k = 0; k < bed.size(); k++) {
                BoarFlowers of = bed.get(k);
                for (int j = all.size() - 1; j >= 0; j--) if (all.get(j).position().subtract(of.position()).horizontalDistance() < BoarFlowers.BED) bed.add(all.remove(j));
            }
            if (bed.size() > best.size()) best = bed;
        }
        return best;
    }

    private static Vec3 middle(List<BoarFlowers> bed) {
        Vec3 sum = Vec3.ZERO;
        for (BoarFlowers f : bed) sum = sum.add(f.position());
        return bed.isEmpty() ? sum : sum.scale(1.0 / bed.size());
    }

    private void falls(ServerLevel level) {
        act(Act.LIES);
        sound(SoundEvents.HOGLIN_DEATH, 2.2f, 0.5f);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, getX(), getY(0.4), getZ(), 90, 1.8, 0.9, 1.8, 0.05);
    }

    @Override
    protected void alone(ServerLevel level) {
        // It eats its flowers, and is the better for them.
        clear();
        wounds = 0;
        super.alone(level);
    }

    private void clear() {
        beds.forEach(BoarFlowers::discard);
        beds.clear();
        brambles.forEach(BoarFlowers::discard);
        brambles.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) clear();
        super.remove(reason);
    }

    // ---- What it does ----

    @Override
    protected void fight(ServerLevel level) {
        next--;
        ServerPlayer p = foe(level);
        Act a = act();
        if (a == Act.WASTES) {
            wastes(level);
            return;
        }
        if (a == Act.LIES) {
            stand();
            if (since < LIES) return;
            List<BoarFlowers> bed = bed();
            if (bed.isEmpty()) {
                kill(level);
                return;
            }
            Vec3 up = middle(bed);
            teleportTo(up.x, ground(level, up).y, up.z);
            setHealth(getMaxHealth() * Math.min(1, beds.size() / (float) PATCHES));
            wounds = PATCHES - beds.size();
            for (BoarFlowers f : beds) {
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, f.getX(), f.getY() + 0.5, f.getZ(), 14, 1, 0.3, 1, 0.05);
                f.discard();
            }
            beds.clear();
            form(1);
            act(Act.RISES);
            sound(SoundEvents.HOGLIN_CONVERTED_TO_ZOMBIFIED, 2, 0.5f);
            return;
        }
        if (p == null) {
            stand();
            return;
        }
        Vec3 to = p.position().subtract(position());
        double d = to.horizontalDistance();
        boolean flanked = d < 5 && to.normalize().dot(way()) < 0.35 && Math.abs(to.y) < 4;
        flank = flanked ? flank + 1 : Math.max(0, flank - 2);
        away = fighters(level).stream().allMatch(Fight::aloft) ? away + 1 : 0;
        switch (a) {
            case CIRCLES -> circles(level, p, d);
            case TENDS -> tends(level, p, d);
            case PAWS, DROPS -> {
                int fixes = a == Act.PAWS ? LOCKS : 4, goes = a == Act.PAWS ? PAWS : DROP;
                double far = number(a == Act.PAWS ? "charge_run" : "rush_run", a == Act.PAWS ? 40 : 10);
                stand();
                if (since < fixes) face(p.position(), 20);
                if (a == Act.PAWS && since % 9 == 3) {
                    sound(SoundEvents.RAVAGER_STEP, 1.8f, 0.5f);
                    kicks(level, 10);
                }
                if (since == 2) sound(a == Act.PAWS ? SoundEvents.HOGLIN_ANGRY : SoundEvents.HOGLIN_AMBIENT, 2, a == Act.PAWS ? 1.2f : 0.5f);
                if (since == fixes) {
                    line = way();
                    from = position();
                    mark(level, Zone.lane(from, getYRot(), far, number("wide", 5)), goes - fixes);
                }
                if (since >= goes) {
                    run = (int) (far / 0.7);
                    spun = 0;
                    act(a == Act.PAWS ? Act.CHARGES : Act.RUSHES);
                    if (a == Act.PAWS) sound(SoundEvents.HOGLIN_ATTACK, 2.4f, 0.6f);
                }
            }
            case CHARGES, RUSHES, RETURNS -> charges(level, a);
            case SKIDS -> {
                push(line, 0.35 * Math.max(0, 1 - since / 16.0) * (edge(level, line, 3) ? 0 : 1));
                if (since > 12 && since < SKID - 6) face(p.position(), 25);
                if (since == SKID - 6) {
                    line = way();
                    from = position();
                    mark(level, Zone.lane(from, getYRot(), 24, number("wide", 5)), 6);
                }
                if (since >= SKID) {
                    run = 34;
                    act(Act.RETURNS);
                }
            }
            case STUCK -> {
                stand();
                if (since % 20 == 10) kicks(level, 6);
                if (since >= ticks("stuck", 80)) act(Act.SWINGS);
            }
            case BLOWN -> {
                stand();
                if (since % 16 == 1) sound(SoundEvents.HOGLIN_AMBIENT, 1.4f, 0.45f);
                if (since >= ticks("blown", 60)) rests(12);
            }
            case GORES -> {
                stand();
                if (since < 5) face(p.position(), 25);
                if (since == 5) mark(level, gore(), GORE - 5);
                if (since == GORE) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8f, 0.5f);
                    boolean hit = !strike(level, gore(), number("gore", 4), true, 0.5, 0.95).isEmpty();
                    memory.landed(hit);
                }
                if (since >= GORED + 6) rests(18);
            }
            case LEANS -> {
                stand();
                if (since == 1) {
                    Vec3 right = new Vec3(-way().z, 0, way().x);
                    side = to.dot(right) > 0 ? 1 : -1;
                    entityData.set(SIDE, side);
                    line = right.scale(side);
                    mark(level, roll(), LEAN);
                    sound(SoundEvents.HOGLIN_AMBIENT, 1.8f, 0.7f);
                }
                if (since >= LEAN) act(Act.ROLLS);
            }
            case ROLLS -> {
                push(line, 0.3);
                if (since == 2) {
                    memory.landed(!strike(level, roll(), number("roll", 5), false, 0.6, 0.3).isEmpty());
                    sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6f, 0.7f);
                    Blows.ripple(level, position(), 5, 0.5);
                }
                if (since >= ROLL) act(Act.BELLY);
            }
            case BELLY -> {
                stand();
                if (since >= ticks("belly", 40)) rests(16);
            }
            case ROOTS -> roots(level, p, d);
            case FELLS -> fells(level, p);
            case SWINGS -> {
                stand();
                if (since >= SWING) rests(14);
            }
            case RISES -> {
                stand();
                if (since >= RISES) rests(10);
            }
            default -> rests(10);
        }
    }

    /** Which side it rolls to, for its picture. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SIDE = net.minecraft.network.syncher.SynchedEntityData.defineId(GreatBoar.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SIDE, 1);
    }

    public int side() {
        return entityData.get(SIDE);
    }

    private void rests(int ticks) {
        next = ticks;
        act(Act.CIRCLES);
    }

    /** Its head goes down to its left, so what's to its left is under the sweep's beginning, and safe. */
    private Zone gore() {
        return Zone.fan(position(), getYRot() + 45, number("gore_reach", 6.5), 75);
    }

    private Zone roll() {
        return Zone.lane(position().subtract(line.scale(1)).add(0, 0, 0), Zone.yaw(line), 7, number("wide", 5) + 2);
    }

    private void kicks(ServerLevel level, int n) {
        BlockState under = level.getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()));
        if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), getX(), getY() + 0.2, getZ(), n, 1.2, 0.1, 1.2, 0.15);
    }

    /** Before anybody troubles it: along the rows with its nose down, watching. */
    private void wastes(ServerLevel level) {
        ServerPlayer near = null;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && (near == null || p.distanceToSqr(this) < near.distanceToSqr(this))) near = p;
        if (near != null && near.distanceToSqr(this) < 8 * 8 && Math.abs(near.getY() - getY()) < 5) {
            join(near);
            wakes();
            return;
        }
        if (since % 160 < 60 && home != null) {
            Vec3 to = home.add(Math.cos(tickCount / 160 * 2.4) * 7, 0, Math.sin(tickCount / 160 * 2.4) * 7);
            if (!edge(level, to.subtract(position()).multiply(1, 0, 1).normalize(), 3)) walk(to, 0.09, 5);
        } else if (since % 40 == 0) kicks(level, 4);
    }

    private void circles(ServerLevel level, ServerPlayer p, double d) {
        // It goes round them, a little way off, and looks at them all the while.
        Vec3 off = position().subtract(p.position()).multiply(1, 0, 1).normalize(), round = new Vec3(-off.z, 0, off.x).scale(side);
        double keeps = number("keeps", 11);
        Vec3 go = round.add(off.scale(d < keeps - 2 ? 0.8 : d > keeps + 3 ? -1.2 : 0)).normalize();
        if (edge(level, go, 3)) {
            side = -side;
            go = go.scale(-1);
            if (edge(level, go, 3)) go = Vec3.ZERO;
        }
        if (next > -10 && d > 4) push(go, number("trot", 0.26));
        else stand();
        if (d > 4) {
            if (go.lengthSqr() > 0) turn(Zone.yaw(go), 14);
        } else face(p.position(), 8);
        if (away > ticks("felling_after", 200)) {
            act(Act.FELLS);
            return;
        }
        if (next > 0) return;
        // Somebody at a bed with a flame: too late, if they began in an opening.
        for (BoarFlowers f : beds()) if (f.charred() > 0) {
            begin(Move.CHARGE);
            return;
        }
        if (form() == 0 && bed().size() >= 4 && random.nextInt(3) > 0) {
            act(Act.TENDS);
            return;
        }
        boolean ahead = p.position().subtract(position()).normalize().dot(way()) > 0.4;
        var choice = new Routines.Choice<Move>().add(Move.CHARGE, number("charge", 4) * (d > 8 ? 1 : 0.3)).add(Move.RUSH, d < 10 ? number("rush", 3) : 0)
                .add(Move.GORE, d < 6.5 ? number("gore_weight", 4) * (ahead ? 1.5 : 0.6) : 0).add(Move.ROLL, flank > 60 ? 12 : 0);
        memory.weigh(choice, name, Move.CHARGE);
        begin(choice.pick(random, Move.CHARGE));
    }

    private void begin(Move m) {
        memory.used(m, true);
        flank = 0;
        act(switch (m) {
            case CHARGE -> Act.PAWS;
            case RUSH -> Act.DROPS;
            case GORE -> Act.GORES;
            case ROLL -> Act.LEANS;
        });
    }

    @Override
    public void does(String what) {
        for (Move m : Move.values()) if (m.name().equals(what)) {
            begin(m);
            return;
        }
        super.does(what);
    }

    /** Whether there's no ground so far on. It never charges off its island. */
    private boolean edge(ServerLevel level, Vec3 way, double on) {
        Vec3 at = position().add(way.scale(on));
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, at.y + 1, at.z).mutable();
        for (int k = 0; k < 6; k++, p.move(0, -1, 0)) if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return false;
        return true;
    }

    private void charges(ServerLevel level, Act a) {
        push(line, number("pace", 0.7));
        turn(Zone.yaw(line), 40);
        if (since % 4 == 0) {
            sound(SoundEvents.RAVAGER_STEP, 1.6f, 0.7f);
            kicks(level, 8);
        }
        Vec3 nose = position().add(line.scale(2.6));
        double hearts = a == Act.CHARGES ? number("charge_hearts", 6) : a == Act.RUSHES ? number("rush_hearts", 4) : number("return_hearts", 2);
        for (ServerPlayer p : strike(level, Zone.disc(position().add(line.scale(1)), number("wide", 5) / 2), hearts, a != Act.CHARGES, 0, 0)) {
            // Thrown to whichever side of it they were on, shield and all.
            Vec3 aside = new Vec3(-line.z, 0, line.x);
            if (p.position().subtract(position()).dot(aside) < 0) aside = aside.scale(-1);
            Blows.push(p, aside.add(line.scale(0.6)), 1.1, 0.5);
            sound(SoundEvents.MACE_SMASH_AIR, 1.4f, 0.7f);
        }
        if (form() > 0 && since % 6 == 3 && brambles.size() < 60) brambles.add(BoarFlowers.lay(level, ground(level, position().subtract(line.scale(1.5))), Zone.yaw(line), true));
        if (ploughs(level, nose)) {
            Blows.ripple(level, nose, 5, 0.6);
            sound(SoundEvents.ANVIL_LAND, 1.4f, 0.5f);
            act(Act.STUCK);
            return;
        }
        boolean over = edge(level, line, 4);
        if (since < run && !over) return;
        memory.landed(hitAnyone());
        if (hitAnyone()) act(Act.SWINGS);
        else if (a == Act.CHARGES && !over) act(Act.SKIDS);
        else act(a == Act.RUSHES ? Act.SWINGS : Act.BLOWN);
    }

    /** Goes through whatever's in front of it, except stone. Returns whether it met any. */
    private boolean ploughs(ServerLevel level, Vec3 nose) {
        Vec3 aside = new Vec3(-line.z, 0, line.x);
        int stone = 0;
        for (int y = 1; y <= 3; y++) for (double s = -1.6; s <= 1.6; s += 0.8) {
            Vec3 at = nose.add(aside.scale(s));
            BlockPos p = BlockPos.containing(at.x, getY() + y + 0.3, at.z);
            BlockState b = level.getBlockState(p);
            if (b.getCollisionShape(level, p).isEmpty()) {
                if (!b.isAir() && b.getFluidState().isEmpty()) level.destroyBlock(p, false, this);
                continue;
            }
            if (b.getDestroySpeed(level, p) < 0 || b.is(BlockTags.MINEABLE_WITH_PICKAXE)) stone++;
            else level.destroyBlock(p, false, this);
        }
        // One stray stone in the grass won't do it.
        return stone >= 3;
    }

    private void tends(ServerLevel level, ServerPlayer p, double d) {
        List<BoarFlowers> bed = bed();
        if (bed.size() < 3) {
            rests(8);
            return;
        }
        Vec3 at = middle(bed);
        if (position().subtract(at).horizontalDistance() > 2.5 && since < 160) {
            walk(at, number("trot", 0.26), 15);
            return;
        }
        stand();
        act(Act.ROOTS);
        sound(SoundEvents.SNIFFER_DIGGING, 2, 0.6f);
    }

    private final List<Vec3> clods = new ArrayList<>();

    /** Ploughs its biggest bed, and flings bits of it about. It makes no more of them: only moves them. */
    private void roots(ServerLevel level, ServerPlayer p, double d) {
        stand();
        if (since % 6 == 0) kicks(level, 14);
        // Somebody in its face is better sport.
        if (since > 12 && d < 7 && p.position().subtract(position()).normalize().dot(way()) > 0.6 && !aloft(p)) {
            begin(d < 5 ? Move.GORE : Move.CHARGE);
            return;
        }
        if (since % 10 == 5 && since < ROOTING) {
            List<BoarFlowers> bed = bed();
            if (bed.isEmpty()) return;
            bed.sort(Comparator.comparingDouble(f -> f.distanceToSqr(this)));
            BoarFlowers f = bed.getFirst();
            Vec3 to = soil(level, position(), 8, 14);
            if (to == null) return;
            Vec3 was = f.position();
            for (int k = 1; k < 12; k++) {
                Vec3 at = was.lerp(to, k / 12.0).add(0, Math.sin(k / 12.0 * Math.PI) * 5, 0);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(BlockPos.containing(was.x, was.y - 0.2, was.z))), at.x, at.y, at.z, 3, 0.2, 0.2, 0.2, 0);
            }
            f.teleportTo(to.x, to.y, to.z);
            clods.add(to);
            mark(level, Zone.disc(to, 2), 12);
            sound(SoundEvents.ROOTED_DIRT_BREAK, 1.8f, 0.6f);
        }
        if (since % 10 == 7 && since > 10 && !clods.isEmpty()) {
            again();
            strike(level, Zone.disc(clods.removeFirst(), 2), number("clod", 2), true, 0.3, 0.2);
        }
        if (since >= ROOTING + 12) {
            clods.clear();
            rests(20);
        }
    }

    /** Nobody will come down to it. It breaks up the ground under them and throws that. */
    private void fells(ServerLevel level, ServerPlayer p) {
        stand();
        if (since == 1) {
            spot = p.position();
            face(spot, 180);
            Vec3 under = new Vec3(spot.x, getY(), spot.z);
            mark(level, Zone.disc(ground(level, under), 3.5), FELL);
            sound(SoundEvents.RAVAGER_ROAR, 2, 0.7f);
        }
        if (since < FELL) {
            if (since % 5 == 0) level.sendParticles(ParticleTypes.CLOUD, spot.x, spot.y - 2, spot.z, 8, 1.6, 1, 1.6, 0.02);
            return;
        }
        if (since == FELL) {
            sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState()), spot.x, spot.y, spot.z, 80, 1.8, 3, 1.8, 0.3);
            for (ServerPlayer q : strike(level, Zone.disc(new Vec3(spot.x, getY(), spot.z), 3.5).tall(1, number("felling_high", 20)), number("rubble", 3), true, 0.2, -0.6)) {
                q.stopFallFlying();
                q.getCooldowns().addCooldown(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FIREWORK_ROCKET), 60);
                q.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 60));
            }
        }
        if (since >= FELL + 14) {
            away = 80;
            rests(20);
        }
    }

    @Override
    protected int dying() {
        return 60;
    }

    @Override
    protected void gone(ServerLevel level) {
        spills(level, "netzach_find", position().add(0, 0.6, 0), 2);
        // Green comes up round it, as wherever a body is ended.
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.4, getZ(), 60, 2.4, 0.4, 2.4, 0);
        for (int k = 0; k < 30; k++) {
            Vec3 at = ground(level, position().add(random.nextGaussian() * 2.5, 0, random.nextGaussian() * 2.5));
            BlockPos p = BlockPos.containing(at.x, at.y + 0.1, at.z);
            BlockState grass = net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState();
            if (level.isEmptyBlock(p) && grass.canSurvive(level, p)) level.setBlock(p, grass, Block.UPDATE_ALL);
        }
    }
}
