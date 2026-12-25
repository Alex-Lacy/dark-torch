package darktorch.abyss.mob;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.CityPlan;
import darktorch.abyss.Hearts.Heart;
import darktorch.abyss.Keepers;
import darktorch.abyss.Netzach;
import darktorch.abyss.Slabs;
import darktorch.abyss.Tiferet;
import darktorch.abyss.Trials;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * "I had rather be a doorkeeper in the house of my God." It keeps a living Heart's country, and looks for whoever has
 * stayed too long. It hunts with a light: from inside the beam it sees every blow coming, so it's from outside that it can
 * be hurt. When it puts the light out it comes back through a door. The design is tiferet-boss-doorkeeper.md.
 */
public class Doorkeeper extends Monster {
    // ---- Starting numbers, for Balance. What's aimed for is a fight of three to five minutes. ----
    public static final double HEALTH = 700, EACH_MORE = 0.5;
    private static final double STAFF = 5, DOOR = 6.5, STEP = 0.21;
    /** Out of ten hearts dealt from inside the beam, how many it takes; and what stone thinks of picks and maces, and of arrows. */
    private static final float IN_THE_BEAM = 1 / 3f, BLUNT = 1.25f, SHOT = 0.75f;
    public static final double BEAM = 20, HALF_ANGLE = Math.toRadians(30);
    /** An eighth of a turn a second, and round to whoever hit it from outside in half a second. */
    private static final float TURN = 2.25f, SNAP = 18;
    public static final int LIT_FOR = 80;
    private static final int STAFF_AGAIN = 36, FLASH_AGAIN = 130, OUT_AGAIN = 600, OUT_AGAIN_WHITE = 400;
    /** How much sooner it puts the light out for each blow from outside the beam. */
    private static final int HURRIES = 40;
    /** How many cuts it takes while it's getting its staff back up before it swings again at whoever is making them. */
    private static final int GREEDY = 3;
    /** Tells clients that the staff has started over, since what it's doing hasn't changed. */
    private static final byte SWINGS_AGAIN = 71;
    /** The staff left down and dragged round, and how long after the first flash the second one comes. */
    public static final int DRAG_LANDS = 14, DRAG_DONE = 52, FLASH_AGAIN_AT = 16;
    private static final double DRAG = 2.5;
    /** Looking for somebody: how near they can stand in plain sight before it knows, wherever its light is, and how far off it hears them walk. */
    private static final double NOTICES = 8, HEARS = 14;
    /** How far a door may be for it to come up behind you through it, and to cross the country by. */
    private static final double NEAR_DOOR = 12, FAR_DOOR = 30;
    private static final int DARK_FOR = 160, STARES = 2400;

    // ---- Timed to the movements ----
    public static final int POINTS = 44, STAFF_LANDS = 20, STAFF_DONE = 56, FLASH_GOES = 24, FLASH_DONE = 44, SHUTS = 30, LATCH = 24, BLOW_LANDS = 24, BLOW_DONE = 50, UNFOLDS = 20, FUMBLES = 60, KEYS = 40, FOLDS = 20, DIES = 60;

    /** What it's doing. The renderer plays each movement from this. */
    public enum Act { SEEK, CALLED, POINT, FIGHT, STAFF, FLASH, SHUT, GONE, LATCHED, BLOW, THROUGH, KEYS, STARE, LEAVE, DRAG, FLASHES }

    /** A way through: where the door stands, the way it opens, the real door's lower half if it's a real one, and whether it's in the open air. */
    record Way(Vec3 at, Vec3 out, @Nullable BlockPos door, boolean aloft) {
        /** Where it stands once it has come through. The movement begins two blocks behind. */
        Vec3 stand() {
            return at.add(out.scale(2));
        }
    }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Doorkeeper.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DARKENED = SynchedEntityData.defineId(Doorkeeper.class, EntityDataSerializers.BOOLEAN), WHITE = SynchedEntityData.defineId(Doorkeeper.class, EntityDataSerializers.BOOLEAN),
            BENT = SynchedEntityData.defineId(Doorkeeper.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions MOTH = new DustParticleOptions(0xFFC95C, 0.8f);

    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.darktorch.doorkeeper"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private @Nullable Heart heart;
    private Vec3 post = Vec3.ZERO;
    private final Set<UUID> fighters = new HashSet<>();
    private final Map<UUID, Integer> seen = new HashMap<>();
    private @Nullable ServerPlayer prey;
    private @Nullable LightDoor door;
    private int since, staffCd, flashCd = 60, outCd = 240, fumbling, wait, unseenFor, stuck, wander, cuts;
    private int snapping;
    private float snapTo;
    private boolean aloft, afterKeys, sent, follows, stayed, drags, struckOnce, flashed;
    /** The doors it has come through in this fight. It never uses one twice. */
    private final Set<BlockPos> doors = new HashSet<>();
    private Vec3 strikeAt = Vec3.ZERO;
    /** It has lost them, and where it saw them last. */
    private boolean searching;
    private int hearCd;
    private Vec3 last = Vec3.ZERO;
    /** Blows it didn't see coming, how much longer it's giving ground for, and how long until it will again. */
    private int stung, gives, giveCd;

    // ---- Client only ----
    private int began;
    private Act was = Act.SEEK;

    public Doorkeeper(EntityType<? extends Doorkeeper> type, Level level) {
        super(type, level);
        xpReward = 120;
        setPersistenceRequired();
        bar.setVisible(false);
        // It walks one way and shines another.
        moveControl = new MoveControl(this) {
            @Override
            public void tick() {
                if (operation != Operation.MOVE_TO) return;
                operation = Operation.WAIT;
                Vec3 way = new Vec3(wantedX - getX(), 0, wantedZ - getZ());
                if (way.lengthSqr() < 0.01) return;
                Vec3 step = way.normalize().scale(STEP * speedModifier);
                Vec3 v = getDeltaMovement();
                setDeltaMovement(v.x + (step.x - v.x) * 0.5, wantedY - getY() > maxUpStep() && horizontalCollision && onGround() ? 0.5 : v.y, v.z + (step.z - v.z) * 0.5);
            }
        };
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }

    /** Sent out after somebody, by the bells or because they knocked. */
    public void sent(Heart h, ServerPlayer to, boolean knocked) {
        heart = h;
        sent = true;
        post = to.position();
        if (knocked) {
            fighters.add(to.getUUID());
            prey = to;
            act(Act.CALLED);
        } else {
            act(Act.GONE);
            wait = 1;
        }
    }

    // ---- Whose country it is ----

    /** Wherever it first found itself is the place it keeps. */
    private void settle() {
        if (post != Vec3.ZERO) return;
        post = position();
        if (level() instanceof ServerLevel l) heart = Tiferet.country(l, post);
    }

    private boolean inCountry(Vec3 at) {
        settle();
        if (heart == null) return at.distanceToSqr(post) < 48 * 48;
        Heart h = level() instanceof ServerLevel l ? Tiferet.country(l, at) : null;
        return h != null && h.key() == heart.key();
    }

    private boolean valid(@Nullable Player p) {
        return p != null && p.level() == level() && Blows.fair(p) && inCountry(p.position()) && !(level() instanceof ServerLevel l && Trials.burning(l, p.position()));
    }

    /** Somebody it knows about now, however it came to. */
    public void find(ServerPlayer p) {
        if (!valid(p)) return;
        boolean first = fighters.isEmpty();
        fighters.add(p.getUUID());
        if (prey == null || !valid(prey)) prey = p;
        if (first && (act() == Act.SEEK || act() == Act.STARE)) {
            act(Act.POINT);
            sound(Voices.KEEPER_FOUND.get(), 3f, 0.8f);
        }
    }

    /** It puts its light out at the next chance it gets. */
    public void tire() {
        outCd = 0;
    }

    /** Whoever it's fighting, or null. */
    public @Nullable Player prey() {
        return fighting() ? prey : null;
    }

    /** Whether it has lost them, and is looking. */
    public boolean searching() {
        return searching && act() == Act.FIGHT;
    }

    private boolean fighting() {
        return !fighters.isEmpty() && act() != Act.STARE && act() != Act.LEAVE && act() != Act.SEEK;
    }

    /** Whether it's in the middle of something somebody has to watch. */
    public boolean about() {
        return switch (act()) {
            case STAFF -> since < STAFF_LANDS;
            case FLASH -> since < FLASH_GOES;
            case FLASHES -> since < FLASH_GOES + FLASH_AGAIN_AT;
            case DRAG -> since < DRAG_LANDS;
            case BLOW -> since < BLOW_LANDS;
            case SHUT, LATCHED -> true;
            default -> false;
        };
    }

    // ---- Synced ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
        builder.define(DARKENED, false);
        builder.define(WHITE, false);
        builder.define(BENT, false);
    }

    public Act act() {
        return Act.values()[Math.floorMod(entityData.get(ACT), Act.values().length)];
    }

    /** Its lantern shuttered. */
    public boolean dark() {
        return entityData.get(DARKENED);
    }

    public boolean white() {
        return entityData.get(WHITE);
    }

    /** Under a ceiling too low for it. */
    public boolean bent() {
        return entityData.get(BENT);
    }

    public float age(float partial) {
        return tickCount - began + partial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!ACT.equals(key)) return;
        refreshDimensions();
        if (was != act()) began = tickCount;
        was = act();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SWINGS_AGAIN) began = tickCount;
        else super.handleEntityEvent(id);
    }

    private void act(Act to) {
        entityData.set(ACT, to.ordinal());
        since = 0;
        getNavigation().stop();
    }

    /** Not here: between one door and the next. */
    public boolean unseen() {
        return act() == Act.GONE || act() == Act.LATCHED || act() == Act.CALLED || act() == Act.KEYS;
    }

    // ---- Its light ----

    /** Where the lantern hangs: forward of it, at its right hand, and high up. */
    public static Vec3 lantern(Vec3 at, float yaw) {
        Vec3 ahead = Vec3.directionFromRotation(0, yaw);
        return at.add(ahead.scale(1.3)).add(-ahead.z * 0.85, 5, ahead.x * 0.85);
    }

    /** Whether the light is out and on somebody. Walls stop it while it's gold. */
    private boolean shinesOn(LivingEntity e) {
        if (dark()) return false;
        Vec3 from = lantern(position(), getYRot()), way = Vec3.directionFromRotation(getXRot(), getYRot());
        for (Vec3 at : new Vec3[] {e.getEyePosition(), e.position().add(0, e.getBbHeight() * 0.4, 0)}) {
            Vec3 to = at.subtract(from);
            // Close to it you're under the light, and it only has to be facing you.
            boolean under = to.horizontalDistance() < 3.2;
            Vec3 a = under ? to.multiply(1, 0, 1).normalize() : to.normalize(), b = under ? way.multiply(1, 0, 1).normalize() : way;
            if (to.length() > BEAM + 1 || a.dot(b) < Math.cos(HALF_ANGLE)) continue;
            if (white() || clear(from, at)) return true;
        }
        return false;
    }

    /** Whether somebody's so near it, in plain sight, that it doesn't need its light. Whoever creeps can come nearer. */
    private boolean beside(LivingEntity e, double near, double creeping) {
        return Math.abs(e.getY() - getY()) < 5 && e.position().subtract(position()).horizontalDistance() < (e.isShiftKeyDown() ? creeping : near) && clear(lantern(position(), getYRot()), e.getEyePosition());
    }

    private boolean clear(Vec3 from, Vec3 to) {
        return level().clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    /** Turns the light. While it's about to strike it stays where it was pointed. */
    private void turn(ServerLevel level, @Nullable Vec3 at) {
        if (snapping > 0) {
            snapping--;
            face(Mth.approachDegrees(getYRot(), snapTo, SNAP));
            return;
        }
        if (at == null) return;
        Vec3 to = at.subtract(lantern(position(), getYRot()));
        Vec3 flat = at.subtract(position());
        face(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-flat.x, flat.z)), TURN));
        setXRot(Mth.approachDegrees(getXRot(), Mth.clamp((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), -70, 60), 3));
    }

    private void face(float yaw) {
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                yBodyRot = yHeadRot = getYRot();
            }
        };
    }

    // ---- What it does ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        settle();
        since++;
        staffCd--;
        flashCd--;
        outCd--;
        if (fumbling > 0) fumbling--;
        gives--;
        giveCd--;
        hearCd--;
        if (tickCount % 50 == 0 && stung > 0) stung--;
        fighters.removeIf(id -> !(level.getPlayerByUUID(id) instanceof ServerPlayer p) || !p.isAlive());
        if (!valid(prey) || tickCount % 10 == 0 && !about() && act() == Act.FIGHT) choose(level);
        entityData.set(DARKENED, switch (act()) {
            case CALLED, GONE, LATCHED, BLOW, KEYS, STAFF, DRAG -> true;
            case SHUT -> since > 22;
            default -> fumbling > 0;
        });
        entityData.set(WHITE, getHealth() < getMaxHealth() / 2 || heart != null && sought(level).stream().anyMatch(p -> Keepers.bells(level, p, heart) > 1));
        if (tickCount % 10 == 0) {
            entityData.set(BENT, !unseen() && !level.noCollision(this, EntityDimensions.scalable(0.8f, 5.6f).makeBoundingBox(position().add(0, 0.2, 0))));
            Blows.grow(this, HEALTH, EACH_MORE, fighters.size());
            gutter(level);
        }
        if (aloft) setDeltaMovement(Vec3.ZERO);
        bar(level);
        switch (act()) {
            case SEEK -> seek(level);
            case CALLED -> called(level);
            case POINT -> {
                turn(level, prey == null ? null : prey.position());
                if (since >= POINTS) act(Act.FIGHT);
            }
            case FIGHT -> fight(level);
            case STAFF -> staff(level);
            case FLASH, FLASHES -> flash(level);
            case DRAG -> drag(level);
            case SHUT -> shut(level);
            case GONE -> gone(level);
            case LATCHED -> latched(level);
            case BLOW -> blow(level);
            case THROUGH -> {
                if (since == 1) sound(Voices.KEEPER_KEYS.get(), 1.4f, 0.8f);
                if (since >= UNFOLDS) {
                    if (afterKeys) fumbling = FUMBLES;
                    afterKeys = false;
                    act(fighters.isEmpty() ? Act.SEEK : Act.FIGHT);
                }
            }
            case KEYS -> keys(level);
            case STARE -> stare(level);
            case LEAVE -> {
                if (since >= FOLDS) discard();
            }
        }
    }

    /** Goes for whoever is nearest of the ones it knows, and changes its mind only between one thing and the next. */
    private void choose(ServerLevel level) {
        prey = fighters.stream().map(level::getPlayerByUUID).filter(p -> valid(p)).map(p -> (ServerPlayer) p).min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(null);
    }

    /** Whoever has stayed too long. */
    private List<ServerPlayer> sought(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        // One that nobody sent, and is just standing here, looks for anybody.
        for (ServerPlayer p : level.players()) if (valid(p) && (!sent || heart == null ? p.distanceToSqr(this) < 32 * 32 : Keepers.bells(level, p, heart) > 0)) out.add(p);
        return out;
    }

    private void seek(ServerLevel level) {
        List<ServerPlayer> all = sought(level);
        if (!fighters.isEmpty()) {
            act(Act.POINT);
            return;
        }
        if (all.isEmpty()) {
            if (since > 600 || !level.hasNearbyAlivePlayer(getX(), getY(), getZ(), 128)) act(Act.LEAVE);
            sweep(level);
            return;
        }
        ServerPlayer near = all.stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).get();
        for (ServerPlayer p : all) {
            boolean on = shinesOn(p);
            int n = Math.max(0, seen.getOrDefault(p.getUUID(), 0) + (on || beside(p, 5, 2) ? 1 : -1));
            seen.put(p.getUUID(), n);
            if (on) moths(level, p);
            // The light has rested on them long enough, or the third bell has told it where they are.
            if (n >= 40 || heart != null && Keepers.bells(level, p, heart) > 2) {
                seen.clear();
                find(p);
                return;
            }
        }
        // It doesn't walk the whole country. Now and then it goes through a door, and comes out of one nearer.
        if (since > 100 && near.distanceTo(this) > 44 || since > 700) {
            prey = null;
            strikeAt = near.position();
            act(Act.GONE);
            wait = 20;
            return;
        }
        sweep(level);
        if (--wander <= 0 || getNavigation().isDone()) {
            wander = 100 + random.nextInt(80);
            double a = random.nextDouble() * Math.PI * 2, d = 4 + random.nextDouble() * 12;
            getNavigation().moveTo(near.getX() + Math.cos(a) * d, near.getY(), near.getZ() + Math.sin(a) * d, 0.6);
        }
    }

    /** The light goes slowly from side to side of the way it's walking. */
    private void sweep(ServerLevel level) {
        Vec3 v = getDeltaMovement().multiply(1, 0, 1);
        if (v.lengthSqr() > 0.002) snapTo = (float) Math.toDegrees(Math.atan2(-v.x, v.z));
        face(Mth.approachDegrees(getYRot(), snapTo + 50 * (float) Math.sin(tickCount * 0.03), TURN));
        setXRot(Mth.approachDegrees(getXRot(), 14, 1));
    }

    /** Gold moths, wherever the light finds somebody. */
    private void moths(ServerLevel level, Player p) {
        for (int k = 0; k < 2; k++) {
            double a = tickCount * 0.35 + k * 3.1;
            level.sendParticles(MOTH, p.getX() + Math.cos(a) * 0.9, p.getY() + 1.1 + Math.sin(a * 1.7) * 0.7, p.getZ() + Math.sin(a) * 0.9, 1, 0.05, 0.05, 0.05, 0);
        }
        if (tickCount % 14 == 0) level.playSound(null, p.blockPosition(), Voices.KEEPER_MOTHS.get(), getSoundSource(), 0.5f, 1.8f);
    }

    /** Street lamps burn low as it passes. */
    private void gutter(ServerLevel level) {
        if (heart == null || unseen()) return;
        for (CityPlan.Lamp l : CityPlan.of(heart).lamps) {
            Vec3 at = Tiferet.at(heart, l.u(), heart.ground(l.tier()) + 5.5, l.v());
            if (at.distanceToSqr(position()) < 16 * 16 && random.nextInt(3) == 0) level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 5, 0.25, 0.25, 0.25, 0.01);
        }
    }

    /** Somebody knocked. The lamps go out towards them one at a time, and it comes in by a door. */
    private void called(ServerLevel level) {
        ServerPlayer p = prey;
        if (p == null || !valid(p)) {
            discard();
            return;
        }
        setPos(p.position());
        if (since == 10) {
            Tiferet.lightsOut(level, p.position(), 100);
            sound(level, p.position(), Voices.KEEPER_LAMPS.get(), 1.5f, 0.7f);
        }
        if (since > 10 && since < 60 && since % 10 == 0) {
            Vec3 at = p.position().add(p.getLookAngle().multiply(1, 0, 1).scale(-14 + since * 0.18));
            sound(level, at, Voices.KEEPER_LAMP.get(), 1.6f, 0.7f + since * 0.004f);
        }
        if (since == 74) come(level, p, false);
    }

    /** Goes to where it saw them last, stops, and looks about; and then somewhere a little nearer to where they really are. It listens, too. */
    private void looks(ServerLevel level, double d) {
        sweep(level);
        // It can't see them, but it can hear them. Whoever keeps still, or creeps, isn't heard.
        if (d < HEARS && hearCd <= 0 && !prey.isShiftKeyDown() && prey.getKnownMovement().horizontalDistance() > 0.08) {
            hearCd = 30;
            last = prey.position();
            snapTo = (float) Math.toDegrees(Math.atan2(-(last.x - getX()), last.z - getZ()));
            sound(Voices.KEEPER_KEYS.get(), 1.2f, 1.1f);
            getNavigation().moveTo(last.x, last.y, last.z, 0.9);
            return;
        }
        if (!getNavigation().isDone()) {
            wander = 40;
            return;
        }
        if (--wander > 0) {
            // Standing still, it turns the light the whole way round.
            snapTo += 2.6f;
            return;
        }
        Vec3 at = last.add((random.nextDouble() - 0.5) * 14, 0, (random.nextDouble() - 0.5) * 14);
        sound(Voices.KEEPER_KEYS.get(), 0.9f, 0.7f);
        if (!getNavigation().moveTo(at.x, at.y, at.z, 0.8)) wander = 20;
    }

    private void fight(ServerLevel level) {
        if (prey == null || !valid(prey)) {
            aloft(false);
            act(fighters.isEmpty() ? Act.SEEK : Act.STARE);
            return;
        }
        Vec3 to = prey.position().subtract(position());
        double d = to.horizontalDistance(), up = to.y;
        boolean sees = white() || clear(lantern(position(), getYRot()), prey.getEyePosition());
        if (searching ? shinesOn(prey) || beside(prey, NOTICES, 3.5) : sees) {
            if (searching) {
                searching = false;
                sound(Voices.KEEPER_FOUND.get(), 2.4f, 1);
                staffCd = Math.max(staffCd, 12);
            }
            unseenFor = 0;
            last = prey.position();
        } else if (++unseenFor == 50 && !aloft) {
            searching = true;
            sound(Voices.KEEPER_SHUTTER.get(), 1.6f, 0.6f);
            getNavigation().moveTo(last.x, last.y, last.z, 0.8);
        }
        if (searching) {
            looks(level, d);
            if (unseenFor <= 260) return;
        } else turn(level, prey.position().add(0, 1, 0));
        if (fumbling > 0) {
            getNavigation().stop();
            return;
        }
        boolean on = shinesOn(prey);
        if (on && tickCount % 4 == 0) moths(level, prey);
        // It has been cut from where it can't see too many times. It backs off until they're in its light again.
        if (stung >= 3 && giveCd <= 0 && !aloft && d < 6) {
            stung = 0;
            gives = 34;
            giveCd = 260;
            flashCd = Math.min(flashCd, 30);
            sound(Voices.KEEPER_CHAIN.get(), 1.6f, 1.2f);
        }
        if (gives > 0) {
            getNavigation().stop();
            Vec3 off = to.multiply(-1, 0, -1).normalize().scale(0.17);
            if (gives < 28 && floor(position().add(off.scale(8)))) setDeltaMovement(off.x, getDeltaMovement().y, off.z);
            return;
        }
        boolean faces = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - getYRot())) < 40;
        // It doesn't swing at a wall because they're behind it.
        if (sees && d < 4.6 && up > -2 && up < 6 && faces && staffCd <= 0) {
            staffCd = STAFF_DONE + STAFF_AGAIN;
            strikeAt = position().add(Vec3.directionFromRotation(0, getYRot()).scale(3));
            sound(Voices.KEEPER_CHAIN.get(), 1.4f, 0.6f);
            follows = false;
            cuts = 0;
            // Somebody who was still beside it after the last one.
            drags = struckOnce && stayed && random.nextInt(5) < 3;
            struckOnce = true;
            act(Act.STAFF);
            return;
        }
        if (outCd <= 0) {
            act(Act.SHUT);
            return;
        }
        if (on && d > 3 && flashCd <= 0) {
            flashCd = FLASH_GOES + FLASH_AGAIN;
            // Somebody who stepped straight back in after the last one.
            act(flashed && random.nextInt(5) < 3 ? Act.FLASHES : Act.FLASH);
            return;
        }
        // Too far, or too long out of sight, or somewhere it can't walk to: there's always a door.
        boolean beyond = aloft ? d > 16 || Math.abs(up) > 14 : Math.abs(up) > 7 || d > 6 && getNavigation().isDone() && tickCount % 10 != 0;
        stuck = beyond ? stuck + 1 : Math.max(0, stuck - 2);
        if (Math.sqrt(to.lengthSqr()) > FAR_DOOR || unseenFor > 260 || stuck > 160) {
            unseenFor = stuck = 0;
            searching = false;
            strikeAt = prey.position();
            act(Act.GONE);
            wait = 16;
            afterKeys = false;
            level.sendParticles(ParticleTypes.POOF, getX(), getY() + 2, getZ(), 30, 0.6, 1.8, 0.6, 0.02);
            return;
        }
        if (!aloft && d > 3.2) {
            if (tickCount % 10 == 0) getNavigation().moveTo(prey, 1);
            return;
        }
        getNavigation().stop();
        // It doesn't stand about. It goes round them, slowly, one way and then the other.
        Vec3 round = new Vec3(-to.z, 0, to.x).normalize().scale(tickCount / 70 % 2 == 0 ? 0.05 : -0.05);
        if (!aloft && floor(position().add(round.scale(20)))) setDeltaMovement(round.x, getDeltaMovement().y, round.z);
    }

    /** The lantern goes down behind it, and the butt of the staff comes over. Whoever only steps back from it is stepped after, and whoever stays to cut it too long is swung at again. The second is got away from sideways. */
    private void staff(ServerLevel level) {
        if (follows && since < 8 && prey != null) {
            Vec3 to = prey.position().subtract(position());
            face(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 14));
            snapTo = getYRot();
        }
        if (follows && !aloft && since >= 8 && since < STAFF_LANDS - 2) {
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
            double step = prey != null && prey.position().subtract(position()).dot(ahead) > 2.5 && floor(position().add(ahead)) ? 0.58 : 0;
            setDeltaMovement(ahead.x * step, getDeltaMovement().y, ahead.z * step);
            strikeAt = position().add(ahead.scale(3));
        } else setDeltaMovement(getDeltaMovement().multiply(0.4, 1, 0.4));
        if (since == STAFF_LANDS) {
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
            sound(Voices.KEEPER_BLOW.get(), 1.8f, 0.6f);
            Blows.ripple(level, strikeAt, 2.6, 0.35);
            strike(level, ahead, 4.7, 1.25, STAFF, 0.7);
        }
        if (since == STAFF_LANDS + 2 && drags && !follows) {
            sound(Voices.KEEPER_CHAIN.get(), 1.8f, 0.5f);
            act(Act.DRAG);
            return;
        }
        if (since >= STAFF_LANDS + 12 && !follows && !aloft && valid(prey)) {
            Vec3 to = prey.position().subtract(position());
            double d = to.horizontalDistance();
            boolean backed = since == STAFF_LANDS + 12 && d > 4 && d < 9 && to.normalize().dot(Vec3.directionFromRotation(0, getYRot())) > 0.3;
            if (Math.abs(to.y) < 3 && (backed || cuts >= GREEDY && d < 6)) {
                follows = true;
                sound(Voices.KEEPER_CHAIN.get(), 1.6f, 0.9f);
                act(Act.STAFF);
                level.broadcastEntityEvent(this, SWINGS_AGAIN);
                return;
            }
        }
        if (since >= STAFF_DONE) {
            stayed = valid(prey) && prey.position().subtract(position()).horizontalDistance() < 4.6;
            follows = false;
            staffCd = STAFF_AGAIN;
            act(Act.FIGHT);
        }
    }

    /** The end of the staff never left the ground. It leans into it and drags it round in front of itself, low. Jump it, or be further off. */
    private void drag(ServerLevel level) {
        setDeltaMovement(getDeltaMovement().multiply(0.4, 1, 0.4));
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        if (since < DRAG_LANDS && since % 3 == 0) {
            Vec3 at = position().add(ahead.yRot(0.9f).scale(3.4));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.1, at.z, 4, 0.25, 0.05, 0.25, 0.08);
        }
        if (since == DRAG_LANDS) {
            sound(Voices.KEEPER_BLOW.get(), 1.5f, 0.9f);
            for (float a = -1.3f; a <= 1.3f; a += 0.2f) {
                Vec3 at = position().add(ahead.yRot(a).scale(3.8));
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.15, at.z, 2, 0.2, 0.02, 0.2, 0.03);
            }
            for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(6), Blows::fair)) {
                Vec3 to = p.position().subtract(position()), flat = to.multiply(1, 0, 1);
                if (to.y > 0.5 || to.y < -1.5 || flat.length() - p.getBbWidth() / 2 > 4.4 || flat.length() > 0.8 && flat.normalize().dot(ahead) < 0.1) continue;
                if (Blows.hit(level, this, p, DRAG)) Blows.push(p, new Vec3(-ahead.z, 0, ahead.x), 0.6, 0.25);
            }
        }
        if (since < DRAG_DONE) return;
        stayed = false;
        staffCd = STAFF_AGAIN;
        act(Act.FIGHT);
    }

    /** Whether there's something to stand on there, so that it doesn't walk off an edge after somebody. */
    private boolean floor(Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        for (int i = 0; i < 3; i++) if (!level().getBlockState(p.below(i)).getCollisionShape(level(), p.below(i)).isEmpty()) return true;
        return false;
    }

    /** Everyone in a lane straight ahead of it. */
    private void strike(ServerLevel level, Vec3 ahead, double reach, double wide, double hearts, double push) {
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(reach + 1), Blows::fair)) {
            Vec3 to = p.position().subtract(position());
            double along = to.dot(ahead), off = Math.abs(to.x * -ahead.z + to.z * ahead.x), r = p.getBbWidth() / 2;
            if (along < -0.6 || along > reach + r || off > wide + r || to.y > 5.5 || to.y < -2) continue;
            if (Blows.hit(level, this, p, hearts)) Blows.push(p, ahead, push, 0.35);
        }
    }

    private void flash(ServerLevel level) {
        setDeltaMovement(getDeltaMovement().multiply(0.4, 1, 0.4));
        boolean twice = act() == Act.FLASHES;
        // Two clicks for one, and three for two.
        if (since == 5 || since == 9 || twice && since == 13) sound(Voices.KEEPER_SHUTTER.get(), 1.8f, 0.8f + since * 0.045f);
        if (twice && since == FLASH_GOES + 8) sound(Voices.KEEPER_SHUTTER.get(), 1.8f, 1.5f);
        if (since == FLASH_GOES || twice && since == FLASH_GOES + FLASH_AGAIN_AT) {
            flashed = !twice && prey != null && !shinesOn(prey);
            sound(Voices.KEEPER_FLASH.get(), 1.6f, 0.9f);
            for (ServerPlayer p : level.players()) {
                if (!Blows.fair(p) || !shinesOn(p)) continue;
                p.addEffect(new MobEffectInstance(Tiferet.LIT, LIT_FOR, 0, false, true, true));
                p.addEffect(new MobEffectInstance(MobEffects.GLOWING, LIT_FOR, 0, false, false, false));
                level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1, p.getZ(), 24, 0.4, 0.7, 0.4, 0.1);
                level.playSound(null, p.blockPosition(), Voices.KEEPER_RING.get(), getSoundSource(), 0.7f, 1.4f);
                for (Malach m : level.getEntitiesOfClass(Malach.class, p.getBoundingBox().inflate(12), m -> !m.living())) m.wake();
            }
        }
        if (since >= FLASH_DONE + (twice ? FLASH_AGAIN_AT : 0)) act(Act.FIGHT);
    }

    /** Lights out. */
    private void shut(ServerLevel level) {
        setDeltaMovement(getDeltaMovement().multiply(0.4, 1, 0.4));
        if (since == 18) sound(Voices.KEEPER_SHUTTER.get(), 2.2f, 0.7f);
        if (since == 22) {
            Tiferet.lightsOut(level, position(), DARK_FOR);
            sound(Voices.KEEPER_LAMPS.get(), 1.8f, 0.6f);
        }
        if (since < SHUTS) return;
        outCd = white() ? OUT_AGAIN_WHITE : OUT_AGAIN;
        strikeAt = Vec3.ZERO;
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 2.5, getZ(), 50, 0.6, 1.8, 0.6, 0.01);
        act(Act.GONE);
        wait = 40 + random.nextInt(40);
    }

    /** Somewhere between doors. {@code strikeAt} is zero if it means to strike when it comes back. */
    private void gone(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (since < wait) return;
        ServerPlayer to = prey;
        if (to == null || !valid(to)) {
            List<ServerPlayer> all = fighters.isEmpty() ? sought(level) : List.of();
            if (all.isEmpty()) {
                if (since > wait + 100) discard();
                return;
            }
            to = all.get(random.nextInt(all.size()));
            strikeAt = to.position();
        }
        boolean strikes = strikeAt == Vec3.ZERO;
        if (strikes) {
            Way way = way(level, to, NEAR_DOOR, true);
            open(level, way, LATCH + BLOW_DONE + 10);
            act(Act.LATCHED);
        } else come(level, to, fighters.isEmpty());
    }

    /** Through a door in front of them, or some way off if they haven't been found, and with no blow. */
    private void come(ServerLevel level, ServerPlayer to, boolean far) {
        Way way = way(level, to, far ? FAR_DOOR : 20, false);
        open(level, way, UNFOLDS + 40);
        act(Act.THROUGH);
    }

    private void open(ServerLevel level, Way way, int lasts) {
        if (way.door() != null) doors.add(way.door());
        door = LightDoor.open(level, way, lasts);
        Vec3 at = way.stand();
        aloft(way.aloft());
        snapTo(at.x, at.y, at.z, door.getYRot(), 0);
        face(door.getYRot());
        snapTo = door.getYRot();
        getNavigation().stop();
    }

    private void aloft(boolean up) {
        aloft = up;
        setNoGravity(up);
    }

    /** The latch has gone. There's a moment before it unfolds, and if it's a real door, a moment to shut it. */
    private void latched(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (door != null && door.door() != null && since > 2 && door.shut()) {
            Keepers.lock(level, door.door(), KEYS);
            sound(level, door.position(), Voices.KEEPER_KEYS.get(), 2f, 0.7f);
            door.last(KEYS + UNFOLDS + 40);
            act(Act.KEYS);
            return;
        }
        if (since < LATCH) return;
        sound(Voices.KEEPER_UNFOLD.get(), 1.5f, 0.6f);
        act(Act.BLOW);
    }

    private void keys(ServerLevel level) {
        if (since % 12 == 6 && door != null) sound(level, door.position(), Voices.KEEPER_KEYS.get(), 1.8f, 0.7f + since * 0.004f);
        if (since < KEYS) return;
        if (door != null) {
            door.swing(true);
            sound(level, door.position(), Voices.KEEPER_LATCH.get(), 1.8f, 0.7f);
        }
        afterKeys = true;
        act(Act.THROUGH);
    }

    private void blow(ServerLevel level) {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        if (!aloft) setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
        if (since == BLOW_LANDS) {
            sound(Voices.KEEPER_DOOR_BLOW.get(), 3f, 0.7f);
            Vec3 at = position().add(ahead.scale(3));
            if (!aloft) Blows.ripple(level, at, 4.5, 0.5);
            strike(level, ahead, 5.6, 1.5, DOOR, 1.1);
        }
        if (since >= BLOW_DONE) {
            fumbling = FUMBLES - (BLOW_DONE - BLOW_LANDS);
            act(Act.FIGHT);
        }
    }

    /** They've left the country. It stands at the last of the light and watches, and mends. */
    private void stare(ServerLevel level) {
        if (prey != null && valid(prey)) {
            act(Act.FIGHT);
            return;
        }
        Player out = null;
        for (UUID id : fighters) if (level.getPlayerByUUID(id) instanceof Player p && (out == null || p.distanceToSqr(this) < out.distanceToSqr(this))) out = p;
        if (out != null) {
            turn(level, out.getEyePosition());
            if (since < 200 && since % 10 == 0 && out.distanceTo(this) > 12) {
                Vec3 step = position().add(out.position().subtract(position()).multiply(1, 0, 1).normalize().scale(4));
                if (inCountry(step)) getNavigation().moveTo(out, 0.8);
                else getNavigation().stop();
            }
        }
        heal(getMaxHealth() / STARES);
        if (since < STARES && out != null) return;
        fighters.clear();
        act(Act.LEAVE);
    }

    /** A bell takes three steps out of it, towards the sound. */
    public void heard(BlockPos bell) {
        if (act() != Act.FIGHT || aloft) return;
        Vec3 to = Vec3.atCenterOf(bell).subtract(position());
        snapTo = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        snapping = 20;
        fumbling = Math.max(fumbling, 0);
        getNavigation().moveTo(getX() + Math.signum(to.x) * 3, getY(), getZ() + Math.signum(to.z) * 3, 0.8);
    }

    // ---- Doors ----

    /** Finds it a door near somebody: a real one if there is one, behind them if it means to strike, and if there's none it draws its own. */
    private Way way(ServerLevel level, Player p, double within, boolean behind) {
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        Way best = null;
        double least = Double.MAX_VALUE;
        int r = (int) within, tall = behind ? 4 : 8;
        for (BlockPos at : BlockPos.betweenClosed(p.blockPosition().offset(-r, -tall, -r), p.blockPosition().offset(r, tall, r))) {
            BlockState s = level.getBlockState(at);
            if (!(s.getBlock() instanceof DoorBlock) || s.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER || doors.contains(at)) continue;
            Vec3 middle = Vec3.atBottomCenterOf(at), to = middle.subtract(p.position());
            double d = to.length();
            if (d > within || d < 3) continue;
            Direction f = s.getValue(DoorBlock.FACING);
            Vec3 out = new Vec3(f.getStepX(), 0, f.getStepZ());
            if (out.dot(to) > 0) out = out.scale(-1);
            Way way = new Way(middle, out, at.immutable(), false);
            if (!stands(level, way.stand())) continue;
            double score = d + (behind ? to.normalize().dot(look) * 8 : Math.abs(d - 12) * 0.5);
            if (score < least) {
                least = score;
                best = way;
            }
        }
        if (best != null) return best;
        // One of its own. Against a wall if there's one near, and if not, standing by itself.
        for (int k = 0; k < 8; k++) {
            float turn = (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * 0.7f;
            Vec3 way = (behind ? look.scale(-1) : look).yRot(turn);
            double far = behind ? 6 : within > 25 ? 22 : 11;
            Vec3 from = p.position().add(0, 1.2, 0);
            BlockHitResult wall = level.clip(new ClipContext(from, from.add(way.scale(far)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            double d = wall.getType() == HitResult.Type.MISS ? far : wall.getLocation().distanceTo(from) - 0.15;
            if (d < 3.4 && k < 7) continue;
            Vec3 at = p.position().add(way.scale(d));
            Vec3 ground = ground(level, at, 4), out = way.scale(-1);
            Way made = new Way(ground == null ? at.add(0, -0.4, 0) : ground, out, null, ground == null);
            if (k == 7 || ground == null || stands(level, made.stand())) return made;
        }
        return new Way(p.position().add(look.scale(-3)), look, null, true);
    }

    /** The ground under or just over a place, or null if there's none near. */
    private static @Nullable Vec3 ground(ServerLevel level, Vec3 at, int down) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, at.y + 1.01, at.z).mutable();
        for (int k = 0; k <= down + 1; k++, p.move(0, -1, 0)) {
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) return k == 0 ? null : new Vec3(at.x, p.getY() + shape.max(Direction.Axis.Y), at.z);
        }
        return null;
    }

    private boolean stands(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at.x, at.y + 0.1, at.z);
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                && (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() || !level.getBlockState(p.below(2)).getCollisionShape(level, p.below(2)).isEmpty());
    }

    // ---- What can be done to it ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (unseen() || act() == Act.LEAVE || !(source.getEntity() instanceof LivingEntity by) || by instanceof Malach) return false;
        if (source.is(DamageTypeTags.IS_FIRE)) return false;
        if (by instanceof Player p && !inCountry(p.position())) {
            // What comes from the dark beyond burns up in the lantern's glow.
            Vec3 at = lantern(position(), getYRot());
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 12, 0.4, 0.4, 0.4, 0.03);
            sound(Voices.KEEPER_TURNS.get(), 0.8f, 1.6f);
            return false;
        }
        boolean lit = by instanceof Player p && p.hasEffect(Tiferet.LIT), sees = lit && !dark() || shinesOn(by);
        if (sees) {
            amount *= IN_THE_BEAM;
            Vec3 at = lantern(position(), getYRot());
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y - 1.5, at.z, 8, 0.3, 0.6, 0.3, 0.2);
            sound(Voices.KEEPER_TURNS.get(), 0.9f, 1.3f);
        } else if (act() == Act.FIGHT || act() == Act.SEEK) {
            Vec3 to = by.position().subtract(position());
            snapTo = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
            snapping = 10;
        }
        // It won't stand there to be cut from behind. Every blow it doesn't see coming brings the dark sooner.
        if (!sees && act() == Act.FIGHT) outCd -= HURRIES;
        if (!sees) {
            stung++;
            // Now it knows where they are.
            if (searching && by == prey) {
                searching = false;
                unseenFor = 0;
            }
        }
        if (act() == Act.STAFF && since > STAFF_LANDS) cuts++;
        ItemStack with = source.getWeaponItem();
        if (source.getDirectEntity() instanceof Projectile) amount *= SHOT;
        else if (with != null && (with.is(Items.MACE) || with.is(ItemTags.PICKAXES))) amount *= BLUNT;
        if (by instanceof ServerPlayer p && Blows.fair(p)) {
            if (heart != null) Tiferet.stole(level, p, heart);
            find(p);
        }
        return super.hurtServer(level, source, Blows.capped(this, amount));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        if (heart != null) Keepers.killed(level, heart);
        bar.removeAllPlayers();
        aloft(false);
        if (door != null) door.last(0);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (!(level() instanceof ServerLevel level)) return;
        if (deathTime == 16) {
            sound(Voices.KEEPER_BREAKS.get(), 2f, 0.8f);
            Vec3 at = lantern(position(), getYRot());
            level.sendParticles(ParticleTypes.WAX_ON, at.x, getY() + 0.5, at.z, 50, 0.7, 0.4, 0.7, 0.2);
        }
        if (deathTime > 30 && deathTime % 2 == 0) level.sendParticles(MOTH, getX(), getY() + (deathTime - 30) * 0.12, getZ(), 6, 0.7, 0.5, 0.7, 0.02);
        if (deathTime < DIES || isRemoved()) return;
        for (ItemStack s : Netzach.roll(level, "tiferet_doorkeeper", position())) spawnAtLocation(level, s);
        level.broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    private void bar(ServerLevel level) {
        boolean shows = !fighters.isEmpty() && act() != Act.CALLED;
        bar.setVisible(shows);
        bar.setProgress(Math.clamp(getHealth() / getMaxHealth(), 0.01f, 1));
        bar.setColor(white() ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.YELLOW);
        for (ServerPlayer p : level.players()) if (fighters.contains(p.getUUID()) && p.distanceToSqr(this) < 96 * 96) bar.addPlayer(p);
        else bar.removePlayer(p);
        // No music of its own yet: the floor's song stops for the fight.
        if (shows && tickCount % 10 == 0) for (ServerPlayer p : bar.getPlayers()) if (p.isAlive()) darktorch.music.MusicNet.fight(p, darktorch.music.MusicNet.QUIET, getId(), true, 1);
    }

    /** Whoever goes out of sight of it stops seeing its bar, even if they went somewhere so far off that nothing here runs any more. */
    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    // ---- Its body ----

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return unseen() ? EntityDimensions.fixed(0.2f, 0.2f) : EntityDimensions.scalable(1.5f, 5.6f).withEyeHeight(5);
    }

    @Override public boolean isInvisible() { return unseen() || super.isInvisible(); }
    @Override public boolean isPickable() { return !unseen() && super.isPickable(); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean canBeAffected(MobEffectInstance effect) { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0; }
    @Override public boolean canBeCollidedWith(@Nullable Entity other) { return false; }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 3, getZ(), sound, getSoundSource(), volume, pitch);
    }

    private void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y + 1, at.z, sound, getSoundSource(), volume, pitch);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!unseen()) playSound(Voices.KEEPER_KEYS.get(), 0.5f, 1.2f + random.nextFloat() * 0.2f);
    }

    @Override protected @Nullable SoundEvent getAmbientSound() { return unseen() || dark() ? null : Voices.KEEPER_HISS.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return Voices.KEEPER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return Voices.KEEPER_DEATH.get(); }
    @Override public float getVoicePitch() { return 0.7f; }
}
