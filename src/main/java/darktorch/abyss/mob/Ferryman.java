package darktorch.abyss.mob;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Daat;
import darktorch.abyss.Slabs;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/** He stands in his boat at the end of a pier and says nothing. Two obols, one for each eye, and he takes you across, either way (AL, 24 December). */
public class Ferryman extends Mob {
    public enum State { WAIT, FARE, CAST_OFF, ROW }

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Ferryman.class, EntityDataSerializers.INT);
    public static final int FARE = 2, SEATS = 4;
    /** How long he holds the fare up, waits for others to board, and rows, in ticks. */
    private static final int TAKES = 50;
    /** Casting off, he first backs straight out until the boat has room to turn, then brings it about. */
    public static final int BACKS = 60, CASTS = 125;
    public static final int ROWS = 200;

    private Vec3 pier = Vec3.ZERO;
    private float heading;
    private int time;
    /** For the client: when its state last changed, and how long it's been rowing. */
    public int since = 0;
    private State shown = State.WAIT;

    public Ferryman(EntityType<? extends Ferryman> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
        noPhysics = true;
    }

    public void moor(Vec3 at, float yaw) {
        pier = at;
        heading = yaw;
        turn(yaw + 180);
    }

    private void turn(float yaw) {
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, 0);
    }

    public State state() {
        return State.values()[entityData.get(STATE)];
    }

    private void state(State s) {
        entityData.set(STATE, s.ordinal());
        time = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (state() != shown) {
                shown = state();
                since = 0;
            } else since++;
            return;
        }
        if (pier == Vec3.ZERO) {
            adrift((ServerLevel) level());
            return;
        }
        time++;
        // He waits facing whoever comes down the pier, and brings the boat about as he casts off.
        float about = switch (state()) {
            case WAIT, FARE -> 180;
            case CAST_OFF -> 180 * (0.5f + 0.5f * (float) Math.cos(Math.PI * Math.clamp((time - BACKS) / (CASTS - BACKS - 5f), 0, 1)));
            case ROW -> 0;
        };
        turn(heading + about);
        Vec3 ahead = Vec3.directionFromRotation(0, heading);
        switch (state()) {
            case WAIT -> {
                if (position().distanceToSqr(pier) > 0.01) setPos(pier);
            }
            case FARE -> {
                if (time >= TAKES) state(State.CAST_OFF);
            }
            case CAST_OFF -> {
                setPos(position().add(ahead.scale(0.1 * Math.min(1, time / 25.0))));
                if (time % 45 == 5) playSound(SoundEvents.BOAT_PADDLE_WATER, 1, 0.6f + random.nextFloat() * 0.2f);
                if (getPassengers().isEmpty()) state(State.WAIT);
                else if (time >= CASTS) {
                    state(State.ROW);
                    playSound(SoundEvents.BOAT_PADDLE_WATER, 1, 0.7f);
                    Daat.Landing to = Daat.across((ServerLevel) level(), pier);
                    if (to != null) Daat.ready((ServerLevel) level(), to);
                }
            }
            case ROW -> {
                setPos(position().add(ahead.scale(Math.min(0.16, 0.1 + time * 0.0015))));
                if (time % 45 == 20) playSound(SoundEvents.BOAT_PADDLE_WATER, 1, 0.6f + random.nextFloat() * 0.2f);
                if (time >= ROWS) land((ServerLevel) level());
            }
        }
    }

    /** Loaded back out of a save, he has lost his place. Whoever was aboard is set on the pier, and a new boat comes. */
    private void adrift(ServerLevel level) {
        List<Entity> aboard = List.copyOf(getPassengers());
        ejectPassengers();
        Daat.Landing here = level.dimension() == darktorch.abyss.Abyss.LEVEL ? Daat.here(level, position()) : null;
        if (here != null) for (Entity e : aboard) Daat.putDown(level, e, here);
        discard();
    }

    /** Everyone aboard is on the other side, and he's back at his pier. */
    private void land(ServerLevel level) {
        Daat.Landing to = Daat.across(level, pier);
        List<Entity> aboard = List.copyOf(getPassengers());
        state(State.WAIT);
        ejectPassengers();
        setPos(pier);
        for (Entity e : aboard) {
            if (to == null) Daat.putDown(level, e, Daat.here(level, pier));
            else Daat.putDown(level, e, to);
            // Carried up out of Da'at: its blank follows you, as it does up the trunk.
            if (to != null && to.slab() == AbyssMap.BINAH && e instanceof net.minecraft.server.level.ServerPlayer p && !p.isCreative() && !p.isSpectator()) darktorch.abyss.AbyssRules.blank(p);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (player.isPassenger() || state() == State.ROW || getPassengers().size() >= SEATS) return InteractionResult.CONSUME;
        boolean free = player.hasInfiniteMaterials() || level().dimension() != darktorch.abyss.Abyss.LEVEL || !isFerry(Slabs.slabAt((long) Math.floor(getX()), (long) Math.floor(getZ())));
        if (!free) {
            ItemStack held = player.getMainHandItem();
            // He takes a pair of left halves of a crown as one obol.
            boolean halves = held.is(darktorch.relic.Relics.HALF_A_CROWN.get()) && held.getCount() >= 2 * FARE;
            if (!halves && (!held.is(AbyssBlocks.OBOL.get()) || held.getCount() < FARE)) {
                if (player instanceof net.minecraft.server.level.ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.ferryman.fare"), true);
                playSound(SoundEvents.CHAIN_PLACE, 0.6f, 0.6f);
                return InteractionResult.CONSUME;
            }
        }
        if (!player.startRiding(this)) return InteractionResult.CONSUME;
        if (!free) {
            player.getMainHandItem().shrink(player.getMainHandItem().is(darktorch.relic.Relics.HALF_A_CROWN.get()) ? 2 * FARE : FARE);
            playSound(SoundEvents.CHAIN_BREAK, 0.8f, 1.6f);
        }
        if (state() == State.WAIT) state(free ? State.CAST_OFF : State.FARE);
        return InteractionResult.SUCCESS;
    }

    /** Where his piers are: both ways across charge the fare. */
    private static boolean isFerry(int slab) {
        return slab == AbyssMap.BINAH || slab == AbyssMap.DAAT;
    }

    /** Once he's rowing, nobody gets out. Only the server decides: a client told to let go must, or it stays behind. */
    static void mounts(EntityMountEvent event) {
        if (event.isDismounting() && !event.getLevel().isClientSide() && event.getEntityBeingMounted() instanceof Ferryman f && !f.isRemoved() && f.state() == State.ROW && event.getEntityMounting().isAlive() && !event.getEntityMounting().isRemoved()) event.setCanceled(true);
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < SEATS;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        int seat = Math.max(0, getPassengers().indexOf(passenger));
        return new Vec3(seat % 2 == 0 ? 0.35 : -0.35, 0.15, 1.1 - (seat / 2) * 1.1).yRot(-getYRot() * (float) Math.PI / 180);
    }

    /** The boat's heading when its passengers were last placed. */
    private float headed = Float.NaN;

    /** He stands behind you as he rows, so when the boat comes about you turn with it and go on facing him. */
    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        super.positionRider(passenger, move);
        if (passenger != getFirstPassenger()) return;
        float by = Float.isNaN(headed) ? 0 : net.minecraft.util.Mth.wrapDegrees(getYRot() - headed);
        headed = getYRot();
        if (by != 0) for (Entity e : getPassengers()) {
            e.setYRot(e.getYRot() + by);
            e.setYHeadRot(e.getYHeadRot() + by);
        }
    }

    @Override
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, damage);
        return false;
    }

    /** You walk up against the boat, not through it and off the end of the pier. */
    @Override
    public boolean canBeCollidedWith(Entity other) {
        return state() != State.ROW && !hasPassenger(other);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity e) {}

    @Override
    public boolean canBeLeashed() {
        return false;
    }
}
