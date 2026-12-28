package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.Unicorn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A unicorn that somebody has struck. It never wanted this: it doesn't get any stronger, but whoever struck it loses Chesed's gifts one by
 * one, and it will stop whenever they do. It charges only the armed. Put the weapon away and it stands; leave it standing and it goes; and
 * from the moment it has looked at you, blue lotus from the hand that struck it makes amends.
 */
public class AtBay extends Fight<AtBay.Act> {
    public enum Act { RINGS, LEVELS, CHARGES, TURNS, HOOVES, SWOOPS, LANDS, KNEELS, LOOKS, WAITS, LOWERS, DARTS, REARS, SINKS, VAULTS, JABS, DIPS, STANDS, LEAVES, EATS }

    public static final int LEVEL = 24, LOCKS = 8, SHOWS = 30, LOWER = 16, REAR = 16, VAULT = 16, JAB = 14, LOOK = 100, TRUCE = 60, STAND = 200;
    private static final double RUN = 20, SHORT = 8, FAST = 1.15;

    private final Map<UUID, Integer> armed = new HashMap<>();
    private final Set<UUID> strikers = new HashSet<>();
    private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
    private double way = 1;
    private int quiet, dipCd, turned, wheels, charges, lostFor;
    private float lost;
    private boolean broken, behind;
    private @Nullable ServerPlayer at;
    private @Nullable Vec3 water;
    private final List<Animal> waiting = new ArrayList<>();

    public AtBay(EntityType<? extends AtBay> type, Level level) {
        super(type, level, "unicorn_at_bay", Act.class, BossEvent.BossBarColor.WHITE);
    }

    /** A unicorn that has just been struck becomes this, where it stands. */
    public static @Nullable AtBay of(ServerLevel level, Unicorn was, ServerPlayer by) {
        AtBay b = Fights.place(level, FightMobs.UNICORN_AT_BAY.get(), was.position(), was.getYRot());
        if (b == null) return null;
        b.setHealth(b.getMaxHealth() * Math.max(0.1f, was.getHealth() / was.getMaxHealth()));
        if (b.left() <= 2 / 3f) b.form(1);
        b.join(by);
        b.strikers.add(by.getUUID());
        b.armed.put(by.getUUID(), 200);
        b.lastStruckBy = by.getUUID();
        was.discard();
        return b;
    }

    @Override
    protected float floor() {
        return form() == 0 ? 2 / 3f : form() == 1 ? 1 / 3f : 0;
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.KNEELS || act() == Act.LOOKS || act() == Act.LEAVES || act() == Act.EATS ? 0 : 1;
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        dipCd--;
        if (lostFor > 0 && --lostFor == 0) lost = 0;
        fallDistance = 0;
        hands(level);
        ServerPlayer p = armedFoe(level);
        if (act() != Act.LEAVES && act() != Act.EATS && act() != Act.KNEELS && act() != Act.LOOKS) {
            if (left() <= floor() + 0.002f && form() < 2) {
                hangs(false);
                act(Act.KNEELS);
            } else if (yields(level)) return;
        }
        switch (act()) {
            case RINGS -> rings(level, p);
            case LEVELS, HOOVES -> levels(level);
            case CHARGES, DARTS, SWOOPS -> runs(level);
            case TURNS -> {
                stand();
                if (p != null) face(p.position(), 7);
                if (since >= (turned > 0 ? turned : 30)) on();
            }
            case LANDS -> {
                stand();
                if (p != null && since > 20) face(p.position(), 6);
                if (since >= 40) on();
            }
            case KNEELS -> {
                stand();
                if (since == 1) kneels(level);
                if (since < 30) return;
                form(form() + 1);
                act(form() == 2 ? Act.LOOKS : Act.RINGS);
            }
            case LOOKS -> {
                stand();
                ServerPlayer n = foe(level);
                if (n != null) face(n.position(), 10);
                if (since >= LOOK) act(Act.WAITS);
            }
            case WAITS -> bay(level, p);
            case LOWERS -> {
                stand();
                if (since < LOCKS && at != null) face(at.position(), 12);
                if (since == LOCKS) aims(level, SHORT, LOWER - LOCKS);
                if (since >= LOWER) act(Act.DARTS);
            }
            case REARS -> {
                stand();
                if (since < 8 && at != null) face(at.position(), 24);
                if (since == REAR) {
                    strike(level, Zone.fan(position(), getYRot(), 3.4, 70), number("rear", 3), true, 0.9, 0.3);
                    sound(SoundEvents.HORSE_LAND, 1.8f, 0.6f);
                }
                if (since >= REAR + 14) on();
            }
            case SINKS -> {
                stand();
                if (since == 1 && at != null) mark(level, Zone.disc(over(), 2), VAULT + 14);
                if (since < VAULT) return;
                to = over();
                from = position();
                act(Act.VAULTS);
                leap(0.62);
            }
            case VAULTS -> vaults(level);
            case JABS -> {
                stand();
                if (since == 1) mark(level, Zone.lane(position(), getYRot(), 3.6, 1.4), JAB);
                if (since == JAB) {
                    strike(level, Zone.lane(position(), getYRot(), 3.6, 1.4), number("jab", 2), true, 0.4, 0.15);
                    sound(SoundEvents.TRIDENT_THROW.value(), 1, 1.6f);
                }
                if (since < JAB + 12) return;
                // The horn comes down level, and stays.
                if (at != null && random.nextInt(3) == 0) act(Act.LOWERS);
                else on();
            }
            case DIPS -> dips(level);
            case STANDS -> {
                stand();
                ServerPlayer n = foe(level);
                if (n != null) face(n.position(), 8);
                if (since >= STAND) goes(level);
            }
            case LEAVES -> {
                if (since == 1) hangs(true);
                push(to, 0.2 + Math.min(1, since * 0.04));
                setDeltaMovement(getDeltaMovement().add(0, 0.18, 0));
                turn(Zone.yaw(to), 14);
                hooves(level);
                if (since > 70) {
                    beaten(level);
                    discard();
                }
            }
            case EATS -> {
                stand();
                if (since >= 68) mends(level);
            }
        }
    }

    /** Whatever's next, by how it is now. */
    private void on() {
        turned = 0;
        hangs(false);
        act(form() == 2 ? Act.WAITS : Act.RINGS);
    }

    // ---- What's in your hands ----

    private void hands(ServerLevel level) {
        armed.replaceAll((u, t) -> t - 1);
        for (ServerPlayer p : fighters(level)) if (Unicorn.armed(p)) armed.merge(p.getUUID(), 1, Math::max);
        boolean any = fighters(level).stream().anyMatch(this::armed);
        quiet = any || fighters(level).isEmpty() ? 0 : quiet + 1;
    }

    private boolean armed(Player p) {
        return armed.getOrDefault(p.getUUID(), 0) > 0;
    }

    private @Nullable ServerPlayer armedFoe(ServerLevel level) {
        ServerPlayer best = null;
        for (ServerPlayer p : fighters(level)) {
            if (!armed(p)) continue;
            if (p.getUUID().equals(lastStruckBy)) return p;
            if (best == null || p.distanceToSqr(this) < best.distanceToSqr(this)) best = p;
        }
        return best;
    }

    /** It believes you once. After that it only goes, when it's been left alone for long enough. */
    private boolean yields(ServerLevel level) {
        if (act() == Act.STANDS || act() == Act.CHARGES || act() == Act.SWOOPS || act() == Act.DARTS || act() == Act.VAULTS) return false;
        if (!broken && quiet >= TRUCE) {
            hangs(false);
            act(Act.STANDS);
            level.playSound(null, blockPosition(), SoundEvents.HORSE_BREATHE, SoundSource.NEUTRAL, 1.5f, 0.6f);
            return true;
        }
        if (broken && quiet >= STAND) {
            goes(level);
            return true;
        }
        return false;
    }

    private void goes(ServerLevel level) {
        ServerPlayer p = foe(level);
        to = p == null ? way() : position().subtract(p.position()).multiply(1, 0, 1).normalize();
        sound(SoundEvents.HORSE_GALLOP, 2, 0.8f);
        act(Act.LEAVES);
    }

    // ---- Running ----

    /** Over the meadow, or over nothing: the air holds it up. */
    private void rings(ServerLevel level, @Nullable ServerPlayer p) {
        boolean high = form() == 1 && since < 100 && wheels % 3 != 2;
        Vec3 o = position().subtract(home).multiply(1, 0, 1);
        double r = Math.clamp(number("ring", 15), 6, 30), a = Math.atan2(o.z, o.x) + way * 0.5;
        Vec3 goal = home.add(Math.cos(a) * r, 0, Math.sin(a) * r), ground = ground(level, position());
        boolean floor = level.getBlockState(BlockPos.containing(ground).below()).isSolid() && getY() - ground.y < 12;
        double wants = high ? (floor ? ground.y : home.y) + 7 : home.y;
        turn(Zone.yaw(goal.subtract(position())), 9);
        push(Vec3.directionFromRotation(0, getYRot()), high ? 0.62 : 0.5);
        if (high || !floor) {
            hangs(true);
            setDeltaMovement(getDeltaMovement().add(0, Math.clamp((wants - getY()) * 0.15, -0.4, 0.4), 0));
        } else if (isNoGravity()) hangs(false);
        // A tree's no trouble to it from up there, and it goes the other way round from down here.
        if (horizontalCollision && since % 6 == 0) way = -way;
        hooves(level);
        if (form() == 1 && dipCd <= 0 && lost >= getMaxHealth() * 0.1f && dip(level)) return;
        if (p == null || since < (form() == 1 ? 80 : ticks("rings", 60))) return;
        at = p;
        wheels++;
        if (high) {
            act(Act.HOOVES);
            return;
        }
        hangs(false);
        // Its quarters are the wrong place to stand.
        if (behind && distanceTo(p) < 4) act(Act.REARS);
        else if (p.isBlocking() && distanceTo(p) < 5) act(Act.SINKS);
        else act(Act.LEVELS);
        behind = false;
    }

    private void hooves(ServerLevel level) {
        if (since % 5 == 0) sound(onGround() ? SoundEvents.HORSE_GALLOP : SoundEvents.AMETHYST_BLOCK_STEP, 1.2f, onGround() ? 0.9f : 1.4f);
        // White rings where its feet were.
        if (!onGround() && since % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 3, 0.35, 0.03, 0.35, 0.005);
    }

    /** Level, with its neck out, and one glassy note. */
    private void levels(ServerLevel level) {
        boolean high = act() == Act.HOOVES;
        int whole = high ? SHOWS : LEVEL;
        if (high) {
            setDeltaMovement(Vec3.ZERO);
            hangs(true);
        } else stand();
        if (since == 1) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3, high ? 1.3f : 0.9f);
        if (since <= LOCKS && at != null) face(at.position(), 26);
        if (since == LOCKS) {
            if (high && at != null) {
                // Down on to them, and on along the ground.
                Vec3 on = ground(level, at.position()), w = on.subtract(position()).multiply(1, 0, 1).normalize();
                from = on.subtract(w.scale(7));
                to = on.add(w.scale(9));
                mark(level, Zone.lane(from, to, 2.6), whole - LOCKS + 8);
            } else aims(level, RUN, whole - LOCKS);
        }
        if (high && since > LOCKS) for (int k = 0; k < 2; k++) {
            Vec3 q = position().lerp(from, random.nextDouble());
            level.sendParticles(ParticleTypes.CLOUD, q.x, q.y, q.z, 1, 0.2, 0, 0.2, 0);
        }
        if (since < whole) return;
        act(high ? Act.SWOOPS : Act.CHARGES);
        sound(SoundEvents.HORSE_ANGRY, 1.8f, 0.7f);
    }

    private void aims(ServerLevel level, double run, int ticks) {
        from = position();
        to = from.add(way().scale(run));
        mark(level, Zone.lane(from, to, 2.4), ticks);
    }

    private void runs(ServerLevel level) {
        Vec3 goal = act() == Act.SWOOPS && since <= 8 ? from : to;
        Vec3 left = goal.subtract(position());
        boolean dart = act() == Act.DARTS;
        if (act() == Act.SWOOPS && since <= 8) {
            hangs(true);
            setDeltaMovement(left.scale(1.0 / (9 - since)));
        } else {
            if (isNoGravity()) hangs(false);
            Vec3 w = to.subtract(from).multiply(1, 0, 1).normalize();
            turn(Zone.yaw(w), 360);
            push(w, FAST);
        }
        hooves(level);
        cleans(level);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && joined(p) && p.distanceToSqr(getX(), p.getY(), getZ()) < 1.9 * 1.9 && Math.abs(p.getY() - getY()) < 3 && hit(level, p, dart ? number("short", 4) : number("charge", 6), true)) {
            Blows.push(p, to.subtract(from), dart ? 0.7 : 1, 0.45);
            // What cures poison takes the good with the bad.
            List<MobEffectInstance> good = p.getActiveEffects().stream().filter(x -> x.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL).toList();
            for (int k = 0; k < (dart ? Math.min(1, good.size()) : good.size()); k++) p.removeEffect(good.get(k).getEffect());
            level.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + 1, p.getZ(), 14, 0.3, 0.4, 0.3, 0.3);
            sound(SoundEvents.GOAT_RAM_IMPACT, 1.6f, 0.8f);
        }
        boolean past = to.subtract(position()).multiply(1, 0, 1).dot(to.subtract(from)) <= 0;
        boolean tree = horizontalCollision && since > 2 && (act() != Act.SWOOPS || since > 9);
        if (!past && !tree && since < 40) return;
        if (tree) sound(SoundEvents.HORSE_LAND, 1.6f, 0.5f);
        turned = dart ? 20 : 30;
        act(act() == Act.SWOOPS ? Act.LANDS : Act.TURNS);
    }

    /** Water it goes through is clean, and for a while so is whoever stands in it. */
    private void cleans(ServerLevel level) {
        for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-1, -1, -1), blockPosition().offset(1, 1, 1))) if (level.getFluidState(p).is(FluidTags.WATER)) CLEAN.put(p.immutable(), level.getGameTime() + 600);
        clean(level);
    }

    private static final Map<BlockPos, Long> CLEAN = new HashMap<>();

    private static void clean(ServerLevel level) {
        if (level.getGameTime() % 5 != 0 || CLEAN.isEmpty()) return;
        CLEAN.values().removeIf(t -> t < level.getGameTime());
        for (ServerPlayer p : level.players()) if (p.isInWater() && clean(level, p.blockPosition())) for (var e : List.copyOf(p.getActiveEffects())) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) p.removeEffect(e.getEffect());
    }

    /** Whether water has lately had the horn in it, and so carries no lightning. */
    public static boolean clean(Level level, BlockPos at) {
        return CLEAN.getOrDefault(at, 0L) > level.getGameTime();
    }

    // ---- To the water ----

    private boolean dip(ServerLevel level) {
        water = null;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(home).offset(-24, -4, -24), BlockPos.containing(home).offset(24, 3, 24))) if (level.getFluidState(p).is(FluidTags.WATER) && level.isEmptyBlock(p.above()) && (water == null || p.distToCenterSqr(position()) < water.distanceToSqr(position()))) water = Vec3.atCenterOf(p);
        if (water == null) return false;
        dipCd = ticks("dip_rest", 700);
        lost = 0;
        hangs(false);
        waiting.clear();
        act(Act.DIPS);
        return true;
    }

    private int drinks;

    private void dips(ServerLevel level) {
        if (since == 1) drinks = 0;
        Vec3 off = position().subtract(water).multiply(1, 0, 1);
        if (off.length() > 2.6 && since < 120 && drinks == 0) {
            walk(water, 0.42, 14);
            hooves(level);
            return;
        }
        stand();
        face(water, 20);
        if (drinks++ == 0) for (Animal a : level.getEntitiesOfClass(Animal.class, getBoundingBox().inflate(20))) {
            waiting.add(a);
            a.getNavigation().moveTo(water.x, water.y, water.z, 1.2);
        }
        if (drinks < 40) {
            level.sendParticles(ParticleTypes.END_ROD, water.x, water.y + 0.6, water.z, 1, 0.4, 0.1, 0.4, 0.01);
            return;
        }
        mend(pool() * number("dip", 0.08));
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(water).offset(-4, -2, -4), BlockPos.containing(water).offset(4, 1, 4))) if (level.getFluidState(p).is(FluidTags.WATER)) CLEAN.put(p.immutable(), level.getGameTime() + 1200);
        sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 1.2f);
        on();
    }

    // ---- At bay ----

    /** Its back to a tree, or the pool, and going nowhere. */
    private void bay(ServerLevel level, @Nullable ServerPlayer p) {
        if (since == 1 && charges++ % 4 == 0) {
            Vec3 tree = tree(level);
            from = tree != null ? tree : home;
        }
        Vec3 off = from.subtract(position()).multiply(1, 0, 1);
        if (off.length() > 3.4 && since < 60 && (p == null || distanceTo(p) > 5)) walk(from, 0.4, 14);
        else {
            stand();
            if (p != null) face(p.position(), 14);
        }
        if (p == null || since < ticks("bay", 26)) return;
        at = p;
        double d = distanceTo(p);
        if (behind && d < 4.5) act(Act.REARS);
        else if (p.isBlocking() && d < 5) act(Act.SINKS);
        else if (d < 4) act(random.nextInt(3) == 0 ? Act.LOWERS : Act.JABS);
        else if (d < 9) act(Act.LOWERS);
        else if (since > 80) act(Act.LEVELS);
        behind = false;
    }

    private @Nullable Vec3 tree(ServerLevel level) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-16, 0, -16), blockPosition().offset(16, 2, 16))) if (level.getBlockState(p).is(BlockTags.LOGS) && (best == null || p.distSqr(blockPosition()) < best.distSqr(blockPosition()))) best = p.immutable();
        return best == null ? null : Vec3.atBottomCenterOf(best);
    }

    private Vec3 over() {
        return at == null ? position().add(way().scale(5)) : at.position().add(at.position().subtract(position()).multiply(1, 0, 1).normalize().scale(2.4));
    }

    private void vaults(ServerLevel level) {
        if (since < 14) push(to.subtract(from).multiply(1, 0, 1).normalize(), to.subtract(from).horizontalDistance() / 14);
        else stand();
        if (since == 15) {
            // Over them, and back with both heels.
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && joined(p) && p.position().subtract(position()).horizontalDistance() < 3.6 && Math.abs(p.getY() - getY()) < 2.5) {
                Vec3 kick = p.position().subtract(position());
                boolean turned = p.isBlocking() && p.getLookAngle().multiply(1, 0, 1).normalize().dot(kick.multiply(1, 0, 1).normalize()) < 0;
                if (hit(level, p, number("vault", 3), turned)) Blows.push(p, kick, 0.9, 0.3);
            }
            sound(SoundEvents.HORSE_LAND, 1.8f, 0.7f);
        }
        if (since >= 34) on();
    }

    // ---- What it costs ----

    private static final String LOTUS = "darktorch_lotus_shut", RAIN = "darktorch_rain_shut";
    private static final int HOUR = 72_000;

    private void kneels(ServerLevel level) {
        sound(SoundEvents.HORSE_HURT, 2, 0.6f);
        for (UUID u : strikers) if (level.getPlayerByUUID(u) instanceof ServerPlayer p) {
            boolean first = form() == 0;
            p.getPersistentData().putLong(first ? LOTUS : RAIN, level.getGameTime() + HOUR);
            p.sendOverlayMessage(Component.translatable(first ? "message.darktorch.unicorn.lotus" : "message.darktorch.unicorn.rain"));
            // One of the meadow's sounds stops.
            level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1, 0.6f);
        }
    }

    /** Whether a gift of Chesed's is kept from somebody, for having struck one. */
    public static boolean shut(LivingEntity e, boolean lotus) {
        return e instanceof ServerPlayer p && p.getPersistentData().getLongOr(lotus ? LOTUS : RAIN, 0) > p.level().getGameTime();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(AbyssBlocks.BLUE_LOTUS.get().asItem())) return super.mobInteract(player, hand);
        if (!(level() instanceof ServerLevel)) return InteractionResult.SUCCESS;
        if (form() < 2 || Unicorn.armed(player) || !strikers.contains(player.getUUID()) || act() == Act.EATS || act() == Act.LEAVES) return InteractionResult.FAIL;
        held.consume(1, player);
        sound(SoundEvents.HORSE_EAT, 1, 0.8f);
        hangs(false);
        turn(Zone.yaw(player.position().subtract(position())));
        act(Act.EATS);
        lastStruckBy = player.getUUID();
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Everything's given back, and it's a unicorn again, with a scar. */
    private void mends(ServerLevel level) {
        for (UUID u : strikers) if (level.getPlayerByUUID(u) instanceof ServerPlayer p && u.equals(lastStruckBy)) {
            p.getPersistentData().remove(LOTUS);
            p.getPersistentData().remove(RAIN);
            darktorch.abyss.ChesedStorms.restore(p);
            p.sendOverlayMessage(Component.translatable("message.darktorch.unicorn.amends"));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 12, 0.5, 0.7, 0.5, 0);
        }
        sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.8f);
        beaten(level);
        Unicorn.scarred(level, this, left(), strikers);
        discard();
    }

    @Override
    protected void alone(ServerLevel level) {
        // Nobody's left to be afraid of.
        Unicorn.scarred(level, this, left(), Set.of());
        discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) return false;
        if (!(source.getEntity() instanceof ServerPlayer p)) return super.hurtServer(level, source, amount);
        if (act() == Act.LEAVES || act() == Act.EATS) return false;
        if (strikers.add(p.getUUID())) darktorch.abyss.ChesedStorms.withdraw(p, HOUR);
        armed.put(p.getUUID(), 200);
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        behind |= to.dot(way()) < -0.3;
        float had = getHealth();
        boolean took = super.hurtServer(level, source, amount);
        lost += Math.max(0, had - getHealth());
        if (lostFor == 0) lostFor = 100;
        if (act() == Act.STANDS) {
            broken = true;
            at = p;
            act(Act.LEVELS);
        } else if (act() == Act.DIPS && took) {
            for (Animal a : waiting) if (a.isAlive()) {
                Vec3 off = a.position().subtract(position()).multiply(1, 0, 1).normalize().scale(12).add(a.position());
                a.getNavigation().moveTo(off.x, off.y, off.z, 1.8);
            }
            on();
        }
        return took;
    }

    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel level) Unicorn.slain(level, this, strikers);
        super.die(source);
        sound(SoundEvents.GLASS_BREAK, 1.6f, 0.5f);
    }

    @Override
    protected int dying() {
        return Unicorn.DIES;
    }

    @Override
    public boolean causeFallDamage(double distance, float by, DamageSource source) {
        return false;
    }

    // ---- For the tests ----

    public boolean broken() {
        return broken;
    }

    @Override
    public void does(String what) {
        at = foe((ServerLevel) level());
        super.does(what);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        CLEAN.clear();
    }
}
