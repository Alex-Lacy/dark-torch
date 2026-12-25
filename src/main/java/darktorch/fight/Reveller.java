package darktorch.fight;

import darktorch.abyss.mob.Blows;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One of the masked dead at the Lord of the Vintage's feast. Struck down, it lies for twelve seconds and gets up again, unless it's burned where it lies. */
public class Reveller extends Fight<Reveller.Act> {
    public enum Act { DANCES, HUNTS, SWINGS, CARRIES, RINGS, LIES, RISES }

    public static final int SWING = 14, RISE = 20;

    private @Nullable Vintner lord;
    int index;
    private int burned, burnedAt, rest;
    /** Where it's going with its jug, or where it stands in the ring. */
    Vec3 goes = Vec3.ZERO;

    public Reveller(EntityType<? extends Reveller> type, Level level) {
        super(type, level, "reveller", Act.class, BossEvent.BossBarColor.PURPLE);
        xpReward = 3;
    }

    void of(Vintner lord, int index) {
        this.lord = lord;
        this.index = index;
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
    public void join(Player p) {
        if (lord != null) lord.join(p);
    }

    @Override
    public boolean joined(Player p) {
        return lord != null && lord.joined(p);
    }

    @Override
    public List<ServerPlayer> fighters(ServerLevel level) {
        return lord == null ? List.of() : lord.fighters(level);
    }

    public boolean down() {
        return act() == Act.LIES;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 at) {
        return acts != null && down() ? new AABB(at.x - 0.8, at.y, at.z - 0.8, at.x + 0.8, at.y + 0.5, at.z + 0.8) : super.makeBoundingBox(at);
    }

    @Override
    protected float floor() {
        return 0.02f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (lord == null || source.getEntity() instanceof ServerPlayer p && !lord.fights(p)) return false;
        if (lord.is(Vintner.Act.FEASTS) && source.getEntity() instanceof ServerPlayer p) {
            lord.join(p);
            lord.begins(level);
        }
        if (down()) {
            // Fire will do for it, however it's lit.
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) burns(level, 20);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** A flame held to it for three seconds. */
    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !down() || !flame(p.getItemInHand(hand))) return super.mobInteract(p, hand);
        if (level() instanceof ServerLevel level) burns(level, 4);
        return InteractionResult.SUCCESS;
    }

    static boolean flame(ItemStack held) {
        return held.is(Items.FLINT_AND_STEEL) || held.is(Items.FIRE_CHARGE) || held.is(Items.TORCH) || held.is(Items.SOUL_TORCH) || held.is(Items.LANTERN) || held.is(Items.LAVA_BUCKET);
    }

    private void burns(ServerLevel level, int by) {
        if (tickCount - burnedAt > 14) burned = 0;
        burnedAt = tickCount;
        burned += by;
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.4, getZ(), 5, 0.5, 0.1, 0.5, 0.01);
        if (burned % 20 < by) sound(SoundEvents.FIRE_AMBIENT, 1, 1);
        if (burned < 60) return;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.4, getZ(), 20, 0.5, 0.2, 0.5, 0.02);
        if (lord != null) lord.burned(this);
        discard();
    }

    @Override
    protected void fight(ServerLevel level) {
        if (lord == null || lord.isRemoved()) {
            discard();
            return;
        }
        rest--;
        if (!down() && act() != Act.RISES && left() <= 0.021f) {
            act(Act.LIES);
            burned = 0;
            sound(SoundEvents.SKELETON_DEATH, 1, 0.6f);
            lord.fell(this);
            refreshDimensions();
        }
        switch (act()) {
            case DANCES -> {
                double a = (lord.tickCount * 0.02 + index * Math.PI * 2 / Math.max(1, lord.guests())) % (Math.PI * 2);
                Vec3 to = lord.home().add(Math.cos(a) * 6.5, 0, 3 + Math.sin(a) * 6.5);
                walk(to, 0.16, 20);
            }
            case HUNTS -> {
                ServerPlayer p = prey(level);
                if (p == null) {
                    stand();
                    return;
                }
                if (distanceTo(p) > 1.9) walk(p.position(), number("pace", 0.17), 14);
                else if (rest <= 0 && lord.mayStrike(p)) act(Act.SWINGS);
                else {
                    stand();
                    face(p.position(), 12);
                }
            }
            case SWINGS -> {
                stand();
                if (since == SWING) {
                    strike(level, Zone.fan(position(), getYRot(), 2.4, 60), number("swing", 2), true, 0.4, 0.1);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 0.7f);
                }
                if (since < SWING + 12) return;
                rest = 24 + random.nextInt(20);
                act(Act.HUNTS);
            }
            case CARRIES -> {
                Vec3 to = lord.wants(this);
                walk(to, number("carries", 0.15), 14);
                if (position().subtract(to).horizontalDistance() < 1.6) {
                    lord.poured(level, this);
                    act(Act.HUNTS);
                }
            }
            case RINGS -> {
                walk(goes, 0.24, 30);
                if (since > 140) act(Act.HUNTS);
            }
            case LIES -> {
                stand();
                if (since >= ticks("lies", 240) && !lord.is(Vintner.Act.LIES)) rises();
            }
            case RISES -> {
                stand();
                setHealth(getMaxHealth() * Math.min(1, 0.03f + since / (float) RISE));
                if (since >= RISE) act(Act.HUNTS);
            }
        }
    }

    void rises() {
        if (!down()) return;
        setHealth(getMaxHealth() * 0.03f);
        act(Act.RISES);
        refreshDimensions();
        sound(SoundEvents.SKELETON_AMBIENT, 1.2f, 0.6f);
    }

    /** Whoever put it down last, if they're here. */
    private @Nullable ServerPlayer prey(ServerLevel level) {
        ServerPlayer p = foe(level);
        return p != null && Blows.fair(p) ? p : null;
    }

    @Override
    public void push(net.minecraft.world.entity.Entity other) {
        // They jostle, so they don't stand in one another.
        if (!(other instanceof Reveller) || down()) return;
        Vec3 off = position().subtract(other.position()).multiply(1, 0, 1);
        if (off.lengthSqr() > 0.001) setPos(position().add(off.normalize().scale(0.03)));
    }

    @Override
    public boolean isPushable() {
        return acts != null && !down();
    }
}
