package darktorch.fight;

import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What was in the Astrologer (bosses/chokmah-astrologer-story-and-star.md): the size and shape of a player, and the heaviest thing in the
 * Abyss. It shines, and blades ring off it, and whatever's loose or in the air goes into it. It's fed instead: a lit star that's struck out of
 * its orbit falls into it, its light goes out, and it can be hurt; and when that comes back it sets alight everything it can see. It's the second
 * half of his fight, so his body holds its place, and puts everything back if everybody goes.
 */
public class DistantProxy extends Fight<DistantProxy.Act> {
    public enum Act { STANDS, RISES, WALKS, GATHERS, TIDE, EBB, THROWS, LOBS, HANDS, STAMPS, HUNGERS, LADEN, KNEELS, FOLDS }

    public static final int RISE = 90, LEANS = 60, TIDE = 110, EBB = 40, HOLDS = 12, THROW = 36, LOB = 26, SWEEP = 30, ROUND = 160, STAMP = 30, EATS = 30, FOLD = 40, NOTHING = 60, GONE = 84, GUTTERS = 10, KINDLES = 40;
    private static final double WIDE = 16.5, CHART = 13.5, LEVEL = 1.4, LOW = 0.35;

    private static final EntityDataAccessor<Float> OUT = SynchedEntityData.defineId(DistantProxy.class, EntityDataSerializers.FLOAT), PULL = SynchedEntityData.defineId(DistantProxy.class, EntityDataSerializers.FLOAT), CRACKED = SynchedEntityData.defineId(DistantProxy.class, EntityDataSerializers.FLOAT), SHINE = SynchedEntityData.defineId(DistantProxy.class, EntityDataSerializers.FLOAT);
    private static final String DIED = "darktorch_died_with";

    /** Where one of his stars is now: going round it, on its way into it, in its hand, thrown, or lying where it broke. */
    private enum Way { ROUND, FALLS, HELD, FLIES, LIES, EATEN }

    private static final class Star {
        final Prop shown;
        final double far, up;
        double angle, out, high;
        boolean dark;
        int hurt, until;
        Way way = Way.ROUND;

        Star(Prop shown, int i, boolean dark, Vec3 off) {
            this.shown = shown;
            this.dark = dark;
            far = 5 + 4 * (i * 7 % 18) / 17.0;
            // Over a head, and within a sword's reach.
            up = 2.2 + 1.1 * (i * 5 % 18) / 17.0;
            angle = Math.atan2(off.z, off.x);
            out = off.horizontalDistance();
            high = off.y;
        }
    }

    private @Nullable Astrologer body;
    private final List<Star> stars = new ArrayList<>();
    /** The last of them, which it can't reach either until the end. */
    private @Nullable Star kept, held;
    /** The one that has come down between it and them, fast to it by a thread: it wants only a blow. */
    private @Nullable Star ripe;
    private final Prop[] houses = new Prop[12];
    private @Nullable Prop studs, cup, level, low, wave;
    private final Map<BlockPos, BlockState> sunk = new HashMap<>();
    /** The tiles it has torn out for good, or until it's over, and what's on its way through the air. */
    private final Map<BlockPos, BlockState> torn = new HashMap<>();
    private final List<Prop> rubble = new ArrayList<>();
    /** What it gives back at the end: what somebody dropped by dying, and what there's only one of. */
    private final List<ItemStack> took = new ArrayList<>();
    private final Map<UUID, Integer> touched = new HashMap<>();
    private @Nullable Act last;
    private int watched, restUntil, tideRest, hungerRest, dark, moves, moved, sunkUntil, spin = 1, snaps, flared, running;
    private boolean tided, swallowed, snapped, taught;
    private double blown;
    private Vec3 aim = Vec3.ZERO;

    public DistantProxy(EntityType<? extends DistantProxy> type, Level level) {
        super(type, level, "distant_proxy", Act.class, BossEvent.BossBarColor.WHITE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OUT, 1f).define(PULL, 0f).define(CRACKED, 0f).define(SHINE, 0f);
    }

    /** How far out of him it is, from 0 to 1. */
    public float out() {
        return entityData.get(OUT);
    }

    /** How hard it's pulling just now, from 0 to 1. */
    public float pull() {
        return entityData.get(PULL);
    }

    /** How far its crust has gone, from 0 to 1: more with every star it has had. */
    public float cracked() {
        return entityData.get(CRACKED);
    }

    /** How bright it is, from 0 to 1, and up to 2 while it flares. It's only out while it can't bear what it has had. */
    public float shine() {
        return entityData.get(SHINE);
    }

    /** It climbs out of him, with everybody he was fighting and all of his sky. */
    static DistantProxy from(ServerLevel level, Astrologer body, Vec3 at, float yaw, Prop[] sky, boolean[] dead, @Nullable Prop cup) {
        DistantProxy p = new DistantProxy(FightMobs.DISTANT_PROXY.get(), level);
        p.body = body;
        p.snapTo(at.x, at.y, at.z, yaw, 0);
        p.home(body.homeAt(), yaw);
        p.turn(yaw);
        p.entityData.set(OUT, 0f);
        p.act(Act.RISES);
        for (ServerPlayer q : body.fighters(level)) p.join(q);
        level.addFreshEntity(p);
        for (int i = 0; i < sky.length; i++) p.orbits(sky[i], i, dead[i]);
        p.cup = cup;
        if (cup != null) {
            cup.belongs(p, "cup", 0.9, 1.3);
            cup.state(0);
        }
        return p;
    }

    private void orbits(Prop star, int i, boolean dead) {
        star.belongs(this, "star", 0.9, 0.9);
        star.ties(null);
        stars.add(new Star(star, i, dead, star.position().subtract(position())));
    }

    @Override
    protected String song() {
        return "astrologer";
    }

    @Override
    protected int music() {
        return act() == Act.RISES && since < RISE - 20 || act() == Act.KNEELS || act() == Act.FOLDS ? darktorch.music.MusicDirector.SILENT : 2;
    }

    @Override
    protected int colour() {
        return 0xC8CCD4;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.NETHERITE_BLOCK_HIT;
    }

    @Override
    protected float shown() {
        return act() == Act.RISES ? left() * Math.clamp((since - 40) / (RISE - 45f), 0, 1) : left();
    }

    @Override
    public boolean shouldBeSaved() {
        return body == null && super.shouldBeSaved();
    }

    /** He's the one who notices when everybody has gone. */
    @Override
    protected void alone(ServerLevel level) {
        if (body == null) super.alone(level);
    }

    // ---- What it's worth hitting ----

    private boolean laden() {
        return act() == Act.LADEN;
    }

    @Override
    protected double counts(DamageSource source) {
        return laden() ? 1 : number("skin", 0.1);
    }

    /** It never goes by a blow: it has to have the last star. */
    @Override
    protected float floor() {
        return 0.002f;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (act() == Act.RISES || act() == Act.KNEELS || act() == Act.FOLDS) return false;
        if (source.getDirectEntity() instanceof Projectile a) {
            swallows(level, a);
            return false;
        }
        ServerPlayer by = source.getEntity() instanceof ServerPlayer p ? p : null;
        boolean struck = by != null && source.getDirectEntity() == by;
        ItemStack with = struck ? by.getMainHandItem() : ItemStack.EMPTY;
        if (!with.isEmpty() && by.getCooldowns().isOnCooldown(with)) return false;
        float had = getHealth();
        boolean took = super.hurtServer(level, source, amount);
        blown += (had - getHealth()) / getMaxHealth();
        if (struck && !laden()) {
            // It rings off, and hangs there as heavy as what it hit.
            if (!with.isEmpty()) by.getCooldowns().addCooldown(with, ticks("jams", 30));
            sound(SoundEvents.ANVIL_LAND, 0.7f, 0.5f);
            Vec3 at = by.getEyePosition().lerp(getBoundingBox().getCenter(), 0.7);
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 14, 0.15, 0.15, 0.15, 0.35);
            Blows.push(by, by.position().subtract(position()), 0.45, 0.1);
        }
        return took;
    }

    // ---- The stars ----

    public int lit() {
        return (int) stars.stream().filter(s -> !s.dark && s.way != Way.EATEN).count();
    }

    public int darkStars() {
        return (int) stars.stream().filter(s -> s.dark && s.way != Way.EATEN).count();
    }

    /** One that can be struck into it, for the tests and the film. */
    public @Nullable Prop near() {
        return stars.stream().filter(s -> s != kept && !s.dark && s.way == Way.ROUND).min(Comparator.comparingDouble(s -> s.high)).map(s -> s.shown).orElse(null);
    }

    public @Nullable Prop kept() {
        return kept == null ? null : kept.shown;
    }

    /** Whether it can be fed: one at a time, and not till it has had a rest. */
    public boolean hungry() {
        return switch (act()) {
            case RISES, LADEN, FOLDS, KNEELS -> false;
            default -> tickCount >= restUntil && stars.stream().noneMatch(s -> s.way == Way.FALLS);
        };
    }

    private void sky(ServerLevel level) {
        if (stars.isEmpty()) for (int i = 0; i < Astrologer.STARS; i++) {
            double g = i * Math.PI / 9;
            orbits(Prop.put(level, this, "star", home.add(Math.cos(g) * 9, 8, Math.sin(g) * 9), 0, 0.9, 0.9), i, false);
        }
        if (kept == null) {
            kept = stars.stream().filter(s -> !s.dark).min(Comparator.comparingDouble(s -> s.shown.position().subtract(home).horizontalDistance())).orElse(stars.getFirst());
            kept.dark = false;
        }
        boolean out = tickCount < restUntil || laden();
        ripens(level);
        for (Star s : stars) {
            if (s.way == Way.EATEN) continue;
            switch (s.way) {
                case ROUND -> {
                    boolean end = act() == Act.KNEELS || act() == Act.FOLDS;
                    double far = s == kept ? 0.4 : s.far + (out ? 4 : 0), up = s == kept ? 8.5 : s.up + (out ? 6 : 0) + 0.25 * Math.sin(tickCount * 0.05 + s.far * 3);
                    double soon = act() == Act.RISES ? Math.max(0, since - 30) * 0.003 : 0.18;
                    ServerPlayer by = s == ripe && !end ? nearest(level) : null;
                    if (by != null) {
                        // It comes round to their side, down to where a sword is, and strains there.
                        Vec3 off = by.position().subtract(position());
                        far = Mth.clamp(off.horizontalDistance() - 2, 2.2, 5);
                        up = 0.75 + 0.06 * Math.sin(tickCount * 1.3);
                        s.angle += Mth.clamp(Math.IEEEremainder(Math.atan2(off.z, off.x) - s.angle, Math.PI * 2), -0.05, 0.05);
                    } else if (!end) s.angle += number("orbit", 0.11) / Math.max(4, s.out);
                    s.out += Mth.clamp(far - s.out, -soon, soon);
                    s.high += Mth.clamp(up - s.high, -soon, soon);
                    Vec3 at = position().multiply(1, 0, 1).add(Math.cos(s.angle) * s.out, home.y + s.high, Math.sin(s.angle) * s.out), off = at.subtract(home).multiply(1, 0, 1);
                    // They keep inside the wall.
                    if (off.length() > 15) at = home.add(off.normalize().scale(15)).add(0, s.high, 0);
                    s.shown.setPos(at);
                }
                case FALLS -> {
                    Vec3 to = position().add(0, 1, 0).subtract(s.shown.position());
                    double left = Math.max(1, s.until - tickCount);
                    s.shown.setPos(s.shown.position().add(to.scale(1 / left)));
                    level.sendParticles(ParticleTypes.END_ROD, s.shown.getX(), s.shown.getY() + 0.4, s.shown.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
                    if (left <= 1) eaten(level, s);
                }
                case LIES -> {
                    if (tickCount >= s.until) back(level, s);
                }
                default -> {}
            }
            int state = (s.dark ? 2 : s.way == Way.FALLS || s == kept && s.way == Way.HELD ? 3 : 0) | Math.max(0, (int) Math.round((s.shown.getY() - home.y) * 4)) << 3;
            if (s.shown.state() != state) s.shown.state(state);
        }
    }

    /** One at a time, whenever it can be fed: whichever of the lit ones is nearest them. */
    private void ripens(ServerLevel level) {
        if (ripe != null && (ripe.dark || ripe.way != Way.ROUND || !hungry())) {
            if (ripe.way != Way.FALLS) ripe.shown.ties(null);
            ripe = null;
        }
        if (ripe != null || !taught || !hungry() || act() == Act.HUNGERS) return;
        ServerPlayer p = nearest(level);
        if (p == null) return;
        ripe = stars.stream().filter(s -> !s.dark && s != kept && s.way == Way.ROUND).min(Comparator.comparingDouble(s -> s.shown.distanceToSqr(p))).orElse(null);
        if (ripe == null) return;
        ripe.shown.ties(this);
        level.playSound(null, ripe.shown.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 3, 0.8f);
    }

    private void round(Star s) {
        Vec3 off = s.shown.position().subtract(position());
        s.angle = Math.atan2(off.z, off.x);
        s.out = off.horizontalDistance();
        s.high = s.shown.getY() - home.y;
        s.hurt = 0;
        s.way = Way.ROUND;
    }

    /** One that broke takes light again, if it broke on nothing but stone. */
    private void back(ServerLevel level, Star s) {
        round(s);
        if (s.dark) return;
        level.playSound(null, s.shown.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 3, 1.3f);
        level.sendParticles(ParticleTypes.END_ROD, s.shown.getX(), s.shown.getY() + 0.4, s.shown.getZ(), 16, 0.2, 0.2, 0.2, 0.06);
    }

    private void breaks(ServerLevel level, Star s, Vec3 at, boolean hit) {
        s.way = Way.LIES;
        s.dark = hit;
        s.until = tickCount + ticks("rekindles", 80);
        s.shown.setPos(at.x, Math.max(home.y + 0.05, Math.min(at.y, home.y + 1)), at.z);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.5f, 0.6f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.4f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState()), at.x, at.y + 0.3, at.z, 30, 0.4, 0.3, 0.4, 0.15);
    }

    private void falls(ServerLevel level, Star s) {
        s.way = Way.FALLS;
        s.until = tickCount + 20;
        s.shown.ties(this);
        level.playSound(null, s.shown.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 3, 0.6f);
        level.playSound(null, s.shown.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3, 0.6f);
    }

    private void eaten(ServerLevel level, Star s) {
        s.way = Way.EATEN;
        taught = true;
        entityData.set(CRACKED, Math.min(1, cracked() + 1 / 7f));
        s.shown.discard();
        sound(SoundEvents.WARDEN_SONIC_BOOM, 1.4f, 0.5f);
        sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3, 0.5f);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 18, 0.2, 0.4, 0.2, 0.12);
        if (act() == Act.KNEELS) {
            act(Act.FOLDS);
            return;
        }
        drops(level);
        setHealth(Math.max(getMaxHealth() * floor(), getHealth() - getMaxHealth() * (float) number("fed", 0.1)));
        Blows.ripple(level, position(), 5, 0.4);
        act(Act.LADEN);
    }

    /** Whatever it was in the middle of. */
    private void drops(ServerLevel level) {
        if (held != null) round(held);
        held = null;
        for (Prop p : new Prop[] {this.level, low, wave}) if (p != null) p.discard();
        this.level = low = wave = null;
        entityData.set(PULL, 0f);
    }

    private @Nullable Star of(Prop what) {
        return stars.stream().filter(s -> s.shown == what).findFirst().orElse(null);
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        Star s = of(what);
        if (s == null || !(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p)) return false;
        boolean end = act() == Act.KNEELS && s == kept;
        if (s.way == Way.FALLS || s.way == Way.EATEN || s.dark || s == kept && !end || !end && !hungry()) {
            if (s.dark) level.sendParticles(ParticleTypes.SMOKE, what.getX(), what.getY() + 0.4, what.getZ(), 6, 0.15, 0.15, 0.15, 0.01);
            level.playSound(null, what.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.7f, 0.5f);
            return true;
        }
        // A trident that hits a star is kept for whoever threw it, as one that hits the body is.
        if (source.getDirectEntity() instanceof Projectile a) swallows(level, a);
        s.hurt += Math.max(1, Math.round(damage));
        level.playSound(null, what.blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 2, 0.8f);
        level.sendParticles(ParticleTypes.CRIT, what.getX(), what.getY() + 0.4, what.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
        if (end || s.hurt >= number("star", 20)) falls(level, s);
        return true;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        ItemStack in = by.getItemInHand(InteractionHand.MAIN_HAND);
        Star s = of(what);
        if (s != null && in.is(Items.WATER_BUCKET) && !s.dark && s != kept && s.way == Way.ROUND) {
            if (!by.hasInfiniteMaterials()) by.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            douses(level, s);
        } else if (what == cup && cup.state() == 0 && Astrologer.fire(by, in)) {
            cup.state(1);
            level.playSound(null, cup.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 2, 0.8f);
        }
        return true;
    }

    private void douses(ServerLevel level, Star s) {
        s.dark = true;
        level.playSound(null, s.shown.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2, 0.7f);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, s.shown.getX(), s.shown.getY() + 0.4, s.shown.getZ(), 12, 0.2, 0.2, 0.2, 0.02);
    }

    // ---- What it feels: light ----

    private static int house(Vec3 off) {
        return (int) Math.floor((Math.toDegrees(Math.atan2(off.z, off.x)) + 360) % 360 / 30);
    }

    private boolean in(Entity e) {
        Vec3 off = e.position().subtract(home);
        return off.horizontalDistance() < 18 && off.y > -3 && off.y < 17;
    }

    private static double held(ItemStack s) {
        return s.is(Items.LAVA_BUCKET) ? 15 : s.getItem() instanceof BlockItem b ? b.getBlock().defaultBlockState().getLightEmission() : 0;
    }

    private static double light(ServerPlayer p) {
        double held = Math.max(held(p.getMainHandItem()), held(p.getOffhandItem()));
        return (held >= 5 ? held : 0) + (p.isOnFire() ? 12 : 0);
    }

    private record Light(Vec3 at, double bright, int house) {}

    /** Whatever shines brightest on the chart, and which house it's in. The stars that go round it don't count: it has those already. */
    private @Nullable Light brightest(ServerLevel level) {
        List<Light> all = new ArrayList<>();
        for (ServerPlayer p : fighters(level)) if (in(p) && light(p) > 0) all.add(new Light(p.position(), light(p), house(p.position().subtract(home))));
        if (cup != null && cup.state() > 0) all.add(new Light(cup.position(), 13, house(cup.position().subtract(home))));
        double[] sum = new double[12];
        for (Light l : all) sum[l.house] += l.bright;
        for (int k = 0; k < 12; k++) {
            if (houses[k] == null) houses[k] = Prop.put(level, this, "house", home.add(0, 0.02, 0), k * 30 + 15, 0.02, 0.02);
            if (houses[k].state() != (sum[k] > 0 ? 1 : 0)) houses[k].state(sum[k] > 0 ? 1 : 0);
        }
        return all.stream().max(Comparator.comparingDouble(l -> sum[l.house] * 100 + l.bright)).orElse(null);
    }

    private @Nullable ServerPlayer nearest(ServerLevel level) {
        return fighters(level).stream().filter(this::in).min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(null);
    }

    /** Something solid between it and a place: one of the broken arcs, or the lip of the ground it has sunk. */
    private boolean covered(Vec3 at) {
        return level().clip(new ClipContext(position().add(0, 0.9, 0), at.add(0, 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        if (body != null && body.isRemoved()) {
            discard();
            return;
        }
        if (Math.abs(getY() - home.y) > 3 || position().subtract(home).horizontalDistance() > WIDE) teleportTo(home.x, home.y, home.z);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && in(p)) join(p);
        if (studs == null) studs = Prop.put(level, this, "studs", home.add(0, 0.02, 0), 0, 0.02, 0.02);
        studs.ties(this);
        leans();
        sky(level);
        Light light = brightest(level);
        dark = light == null ? dark + 1 : 0;
        arrives();
        if (!sunk.isEmpty() && tickCount >= sunkUntil) mends(level);
        bends(level);
        douses(level);
        pulls(level);
        shines(level);
        if (left() <= floor() + 0.001f && act() != Act.KNEELS && act() != Act.FOLDS && act() != Act.RISES) {
            drops(level);
            act(Act.KNEELS);
            return;
        }
        switch (act()) {
            case STANDS -> next(level, light);
            case RISES -> rises(level);
            case WALKS -> walks(level, light);
            case GATHERS -> {
                boolean there = walk(home, pace(), 6);
                steps(level);
                if (there || since > 240) act(Act.TIDE);
            }
            case TIDE -> tide(level);
            case EBB -> ebb(level);
            case THROWS -> throwing(level, false);
            case LOBS -> throwing(level, true);
            case HANDS -> hands(level);
            case STAMPS -> stamps(level);
            case HUNGERS -> hungers(level);
            case LADEN -> {
                stand();
                if (since % 20 == 1) sound(SoundEvents.WARDEN_HEARTBEAT, 2, 0.5f);
                // Its light's coming back, and there's time to get behind something.
                if (since == ticks("laden", 120) - KINDLES) sound(SoundEvents.BEACON_ACTIVATE, 4, 1.4f);
                if (since < ticks("laden", 120)) return;
                flares(level);
                restUntil = tickCount + ticks("rests", 200);
                rests(16);
            }
            case KNEELS -> kneels(level);
            case FOLDS -> folds(level);
        }
    }

    private double pace() {
        return number("pace", 0.08);
    }

    private void rests(int ticks) {
        watched = tickCount + ticks;
        act(Act.STANDS);
    }

    /** Which way everything loose in the hall leans, and how much: 128 is upright. */
    private void leans() {
        double lean = switch (act()) {
            case RISES -> 1 - since / (double) RISE * 0.8;
            case TIDE -> since < TIDE ? Math.min(1, since / (double) LEANS) : 0.2;
            case EBB -> since < EBB ? -since / (double) EBB : 0;
            case LADEN -> 0.5;
            case FOLDS -> since < NOTHING ? 0.4 + 0.6 * Math.min(1, since / (double) FOLD) : 0;
            default -> 0.2;
        };
        entityData.set(PULL, act() == Act.TIDE && since < TIDE ? since < LEANS ? 0.3f * since / LEANS : 1f : act() == Act.FOLDS && since < NOTHING ? 1f : 0.1f);
        int to = 128 + (int) Math.round(lean * 100);
        if (studs.state() != to) studs.state(to);
    }

    private void steps(ServerLevel level) {
        if (since % 16 != 8) return;
        sound(SoundEvents.DEEPSLATE_TILES_BREAK, 2, 0.5f);
        sound(SoundEvents.ANVIL_LAND, 0.25f, 0.5f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getX(), getY() + 0.05, getZ(), 12, 0.3, 0, 0.3, 0.1);
        Blows.ripple(level, position(), 2.5, 0.2);
    }

    // ---- What it does next ----

    private void next(ServerLevel level, @Nullable Light light) {
        stand();
        if (tickCount < watched) return;
        ServerPlayer p = nearest(level);
        if (p == null) return;
        // The first one comes too near by itself, and everybody sees what that does to it.
        if (!taught) {
            taught = true;
            Star s = stars.stream().filter(q -> q != kept && !q.dark && q.way == Way.ROUND).min(Comparator.comparingDouble(q -> q.high)).orElse(null);
            if (s != null) {
                falls(level, s);
                s.until = tickCount + 40;
                watched = s.until + 5;
                return;
            }
        }
        if (swallowed) {
            goes(Act.EBB);
            return;
        }
        boolean wants = !tided ? moves >= 2 : tickCount > tideRest && (blown >= 0.1 || loose(level).size() >= 3 || moves >= 7);
        if (wants) {
            goes(Act.GATHERS);
            return;
        }
        if (dark > ticks("dark", 80) && tickCount > hungerRest && lit() > 3) {
            goes(Act.HUNGERS);
            return;
        }
        Vec3 off = position().subtract(home);
        int own = off.horizontalDistance() > 3 ? house(off) : -1;
        boolean ammunition = stars.stream().anyMatch(s -> s.dark && s.way == Way.ROUND);
        long spread = fighters(level).stream().filter(this::in).map(q -> house(q.position().subtract(home))).distinct().count();
        Act best = Act.HANDS;
        double most = 0;
        for (Act a : new Act[] {Act.WALKS, Act.STAMPS, Act.THROWS, Act.LOBS, Act.HANDS}) {
            double far = p.distanceTo(this);
            double w = switch (a) {
                case WALKS -> light != null && light.house != own ? 5 : 0;
                case STAMPS -> own >= 0 && sunk.isEmpty() && (light != null && light.house == own || house(p.position().subtract(home)) == own) ? 6 : 0;
                case THROWS -> !ammunition ? 0 : far > 6 ? 4 : 1.5;
                case LOBS -> !ammunition ? 0 : far > 5 ? 3 : 0;
                default -> moved >= 2 ? 9 : 1.5 + spread;
            };
            if (lit() <= 2 && (a == Act.THROWS || a == Act.LOBS)) w *= 3;
            if (a == last) w *= running >= 2 ? 0 : 0.4;
            w *= 0.4 + random.nextDouble();
            if (w > most) {
                most = w;
                best = a;
            }
        }
        // Never the same a third time: with nothing else to do, it pulls.
        if (most == 0) best = Act.GATHERS;
        goes(best);
        if (best == Act.WALKS) {
            double g = Math.toRadians(light.house * 30 + 15);
            aim = home.add(Math.cos(g) * 8.5, 0, Math.sin(g) * 8.5);
        }
    }

    private void goes(Act to) {
        running = to == last ? running + 1 : 1;
        last = to;
        if (to != Act.EBB) moves++;
        if (to == Act.HANDS) moved = 0;
        act(to);
    }

    private void rises(ServerLevel level) {
        stand();
        entityData.set(OUT, Math.clamp(since / (RISE - 25f), 0, 1));
        if (since == 1 || since == 14) sound(SoundEvents.DEEPSLATE_TILES_BREAK, 3, 0.5f);
        if (since == 30) sound(SoundEvents.ANVIL_LAND, 2, 0.5f);
        if (since == RISE - 25) {
            sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
            sound(SoundEvents.WARDEN_HEARTBEAT, 4, 0.5f);
            Blows.ripple(level, position(), 9, 0.5);
        }
        if (since < RISE) return;
        flares(level);
        rests(10);
    }

    // ---- Its light ----

    private void shines(ServerLevel level) {
        double to = switch (act()) {
            case RISES -> out();
            case LADEN -> Math.max(1 - since / (double) GUTTERS, 1 - (ticks("laden", 120) - since) / (double) KINDLES);
            case KNEELS -> 0.25;
            case FOLDS -> 0;
            default -> 1;
        };
        float now = shine() + (float) Mth.clamp(Math.clamp(to, 0, 1) - shine(), -0.1, 0.1);
        if (now != shine()) entityData.set(SHINE, now);
        int every = ticks("flare_every", 0);
        if (every > 0 && shine() == 1 && act() != Act.RISES && tickCount - flared >= every) flares(level);
    }

    /** Whatever it can see in the hall is set alight. The arcs throw shadows, and whoever's in one isn't. */
    private void flares(ServerLevel level) {
        flared = tickCount;
        // Brighter than it ever is otherwise, for half a second.
        entityData.set(SHINE, 2f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(home.add(0, 7, 0), 36, 20, 36), this::in)) {
            if (e == this || e == body || e instanceof Fight<?> || e instanceof Player p && !Blows.fair(p) || covered(e.position())) continue;
            e.igniteForSeconds((float) number("flare", 5));
        }
        sound(SoundEvents.FIRECHARGE_USE, 4, 0.5f);
        sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4, 1.6f);
        Blows.ripple(level, position(), 14, 0.3);
        for (int k = 0; k < 60; k++) {
            double g = k * Math.PI / 30;
            level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 0, Math.cos(g), 0.02, Math.sin(g), 0.9);
        }
    }

    // ---- What goes into it ----

    /** Whatever lies about goes to it, all the time, and it's gone. */
    private void pulls(ServerLevel level) {
        if (act() == Act.RISES || act() == Act.KNEELS || act() == Act.FOLDS) return;
        boolean tide = act() == Act.TIDE && since < TIDE;
        double fast = tide ? since < LEANS ? 0.08 : 0.24 : number("pull", 0.06);
        for (ItemEntity i : loose(level)) {
            draws(i, fast);
            if (i.position().subtract(position()).horizontalDistance() < (tide ? 1.5 : 0.9)) swallows(level, i);
        }
    }

    private void swallows(ServerLevel level, ItemEntity i) {
        if (i.isRemoved()) return;
        ItemStack s = i.getItem();
        if (i.getPersistentData().getBooleanOr(DIED, false) || s.getItem() instanceof darktorch.relic.RelicItem r && r.unique) took.add(s.copy());
        i.discard();
        swallowed = true;
        sound(SoundEvents.ITEM_PICKUP, 0.8f, 0.4f);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 3, 0.1, 0.2, 0.1, 0.03);
    }

    /** Nothing that's shot at it, or past it, comes out the other side. Only a trident's kept for whoever threw it. */
    private void swallows(ServerLevel level, Projectile a) {
        if (a.isRemoved()) return;
        if (a instanceof ThrownTrident t && t.pickup == AbstractArrow.Pickup.ALLOWED) took.add(t.getPickupItemStackOrigin().copy());
        a.discard();
        sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.2f, 0.5f);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 3, 0.1, 0.2, 0.1, 0.03);
    }

    /** What somebody has by them when they die isn't lost to it. */
    static void register(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % 20 == 0) darktorch.relic.RelicMemory.putsDown(e.getServer());
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof DistantProxy d && !d.isRemoved() && d.level() == p.level() && d.home != null && d.in(p)) for (ItemEntity i : e.getDrops()) i.getPersistentData().putBoolean(DIED, true);
        });
    }

    /** One tile of the chart, and a piece of the dome. The one leaves a hole a block deep. */
    private void tears(ServerLevel level) {
        BlockPos o = BlockPos.containing(home);
        for (int k = 0; k < 12; k++) {
            double g = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 10;
            BlockPos p = o.offset((int) Math.round(Math.cos(g) * r), -1, (int) Math.round(Math.sin(g) * r));
            BlockState s = level.getBlockState(p);
            if (torn.size() >= ticks("torn_most", 40) || !tile(level, p, s) || !level.getEntitiesOfClass(LivingEntity.class, new AABB(p.above()).inflate(0.3, 0, 0.3)).isEmpty()) continue;
            torn.put(p, s);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.playSound(null, p, SoundEvents.DEEPSLATE_TILES_BREAK, SoundSource.HOSTILE, 2, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 8, 0.4, 0.1, 0.4, 0.1);
            comes(level, Vec3.atBottomCenterOf(p), 1.2);
            break;
        }
        double g = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 9;
        comes(level, home.add(Math.cos(g) * r, Astrologer.dome(r) - 2, Math.sin(g) * r), 0);
    }

    /** Only the chart itself, and nothing that something else is standing on. */
    private static boolean tile(ServerLevel level, BlockPos p, BlockState s) {
        return !s.isAir() && s.isCollisionShapeFullBlock(level, p) && level.getBlockState(p.above()).isAir() && level.getBlockState(p.below()).isCollisionShapeFullBlock(level, p.below());
    }

    private void comes(ServerLevel level, Vec3 from, double arc) {
        Prop p = Prop.put(level, this, "rubble", from, random.nextInt(360), 0.05, 0.05).state(random.nextInt(3));
        p.fly(position().add(0, 0.7, 0), 16, arc);
        rubble.add(p);
    }

    private void arrives() {
        rubble.removeIf(p -> {
            if (!p.isRemoved() && p.flying()) return false;
            // What the ebb threw out comes down by the wall, and isn't swallowed.
            if (p.position().subtract(position()).horizontalDistance() < 2) swallowed = true;
            p.discard();
            return true;
        });
    }

    private void walks(ServerLevel level, @Nullable Light light) {
        steps(level);
        boolean there = walk(aim, pace(), 6);
        if (!there && since < 240) return;
        stand();
        if (light != null && light.house == house(position().subtract(home)) && sunk.isEmpty()) {
            moved = 0;
            goes(Act.STAMPS);
            return;
        }
        moved++;
        rests(12);
    }

    // ---- The tide, and the ebb ----

    /** What lies about on the chart. */
    private List<ItemEntity> loose(ServerLevel level) {
        return level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(home.add(0, 6, 0), 36, 16, 36), this::in);
    }

    private void tide(ServerLevel level) {
        stand();
        if (since == 1) {
            tided = true;
            blown = 0;
            moves = 0;
            tideRest = tickCount + ticks("tides", 500);
            sound(SoundEvents.WARDEN_AMBIENT, 2, 0.5f);
        }
        if (since < LEANS) {
            if (since % 12 == 0) sound(SoundEvents.DEEPSLATE_PLACE, 2, 0.5f + since * 0.004f);
            return;
        }
        if (since == LEANS) {
            mark(level, Zone.disc(position(), 3), TIDE - LEANS);
            sound(SoundEvents.BEACON_ACTIVATE, 4, 0.5f);
        }
        if (since < TIDE) {
            if (since % 8 == 0) sound(SoundEvents.WARDEN_HEARTBEAT, 3, 0.6f);
            if (since % 5 == 0 && since < TIDE - 16) tears(level);
            if (body != null && body.slides(position(), 0.2)) swallowed = true;
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && in(p)) {
                Entity e = p.getRootVehicle();
                double far = e.position().subtract(position()).horizontalDistance();
                if (far > number("tide_reach", 14) || far < 0.8 || covered(e.position())) continue;
                double fast = number("tide", 0.16) * (aloft(e) ? 2 : 1);
                Vec3 way = position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(Math.min(fast, far));
                if (p.isFallFlying()) p.stopFallFlying();
                e.setDeltaMovement(way.x, e.onGround() ? Math.min(0, e.getDeltaMovement().y) : p.getKnownMovement().y, way.z);
                e.syncVelocity = true;
            }
            for (int k = 0; k < 8; k++) {
                double g = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 11;
                level.sendParticles(ParticleTypes.WHITE_ASH, home.x + Math.cos(g) * r, home.y + 0.3 + random.nextDouble() * 2, home.z + Math.sin(g) * r, 0, -Math.cos(g), 0, -Math.sin(g), 0.8);
            }
            return;
        }
        if (since == TIDE) {
            strike(level, Zone.disc(position(), 3), number("crush", 6), false, 0.5, 0.2);
            sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
            sound(SoundEvents.GENERIC_EXPLODE.value(), 2, 0.6f);
            Blows.ripple(level, position(), 6, 0.6);
        }
        if (since >= TIDE + 20) rests(swallowed ? 10 : 30);
    }

    private void draws(ItemEntity i, double fast) {
        Vec3 way = position().subtract(i.position()).multiply(1, 0, 1);
        if (way.length() < 0.3 || covered(i.position())) return;
        way = way.normalize().scale(fast);
        i.setDeltaMovement(way.x, i.getDeltaMovement().y, way.z);
        i.syncVelocity = true;
    }

    private void ebb(ServerLevel level) {
        stand();
        if (since == 1) sound(SoundEvents.WARDEN_SONIC_CHARGE, 2, 0.6f);
        if (since < EBB) return;
        if (since == EBB) {
            swallowed = false;
            // Only what it tore up. It keeps what was theirs.
            for (int k = 0; k < 14; k++) {
                double g = (k + random.nextDouble()) * Math.PI / 7;
                Prop p = Prop.put(level, this, "rubble", position().add(0, 0.7, 0), random.nextInt(360), 0.05, 0.05).state(random.nextInt(3));
                p.fly(home.add(Math.cos(g) * 15, 0, Math.sin(g) * 15), 24, 2);
                rubble.add(p);
            }
            sound(SoundEvents.WARDEN_SONIC_BOOM, 2, 0.6f);
            Blows.ripple(level, position(), 16, 0.9);
            // It runs along the floor, no higher than they can jump.
            wave = Prop.put(level, this, "wave", position(), 0, 0.05, 0.05);
        }
        double far = 3 + (since - EBB) * 0.5;
        if (far < 17) for (ServerPlayer p : level.players()) {
            double d = p.position().subtract(position()).horizontalDistance();
            if (!Blows.fair(p) || !in(p) || Math.abs(d - far) > 0.5 || p.getY() > home.y + 0.6 || covered(p.position())) continue;
            if (hit(level, p, number("ebb", 3), false)) Blows.push(p, p.position().subtract(position()), 0.9, 0.35);
        }
        if (far >= 17 && wave != null) wave.discard();
        if (since >= EBB + 30) rests(24);
    }

    /** What it kept for somebody, back out. */
    private void spits(ServerLevel level, double fast) {
        for (ItemStack s : took) {
            double g = random.nextDouble() * Math.PI * 2;
            ItemEntity i = new ItemEntity(level, getX() + Math.cos(g) * 1.2, getY() + 1, getZ() + Math.sin(g) * 1.2, s, Math.cos(g) * fast, 0.3, Math.sin(g) * fast);
            i.setPickUpDelay(10);
            i.setExtendedLifetime();
            level.addFreshEntity(i);
        }
        took.clear();
    }

    /** Whatever's in the air near it goes its way, and in. One that meets a star first has struck the star. */
    private void bends(ServerLevel level) {
        for (Projectile a : level.getEntitiesOfClass(Projectile.class, getBoundingBox().inflate(9, 7, 9))) {
            Vec3 to = getBoundingBox().getCenter().subtract(a.position());
            if (to.length() < 1.6 && act() != Act.RISES && act() != Act.FOLDS) {
                swallows(level, a);
                continue;
            }
            if (a.onGround() || a.getDeltaMovement().lengthSqr() < 0.01 || a instanceof AbstractThrownPotion || to.length() < 1) continue;
            boolean pearl = a instanceof ThrownEnderpearl;
            a.setDeltaMovement(a.getDeltaMovement().scale(pearl ? 0.8 : 1).add(to.normalize().scale(pearl ? 0.3 : 0.5 / Math.max(2, to.length()))));
            a.syncVelocity = true;
        }
    }

    private void douses(ServerLevel level) {
        if (act() == Act.FOLDS) return;
        for (AbstractThrownPotion t : level.getEntitiesOfClass(AbstractThrownPotion.class, AABB.ofSize(home.add(0, 7, 0), 34, 16, 34), Astrologer::water)) {
            Vec3 at = t.position().add(t.getDeltaMovement());
            for (Star s : stars) if (!s.dark && s != kept && s.way == Way.ROUND && s.shown.position().add(0, 0.4, 0).distanceTo(at) < 1.4) {
                douses(level, s);
                t.discard();
                level.levelEvent(2002, s.shown.blockPosition(), 0x385DC6);
                return;
            }
        }
    }

    // ---- What it throws ----

    private void throwing(ServerLevel level, boolean lob) {
        stand();
        int go = lob ? LOB : THROW;
        if (since == 1) {
            held = stars.stream().filter(s -> s.dark && s.way == Way.ROUND).min(Comparator.comparingDouble(s -> s.shown.distanceToSqr(this))).orElse(null);
            if (held == null || nearest(level) == null) {
                held = null;
                rests(5);
                return;
            }
            held.way = Way.HELD;
            sound(SoundEvents.TRIDENT_RETURN, 2, 0.5f);
        }
        if (held == null) {
            if (since > go + 60) rests(10);
            else if (since >= go + 24) rests(ticks("rest", 26));
            return;
        }
        if (held.way == Way.HELD) {
            ServerPlayer p = nearest(level);
            if (since <= HOLDS && p != null) face(p.position(), 20);
            Vec3 hand = position().add(way().yRot((float) Math.toRadians(-90)).scale(lob ? 0.5 : 0.35)).add(0, lob ? 0.5 : 2.3, 0);
            held.shown.setPos(held.shown.position().lerp(hand, Math.min(1, since / (double) HOLDS)));
            if (since == HOLDS && !lob) {
                // From here on it goes where it's going, wherever they are.
                Vec3 to = p == null ? way() : p.position().subtract(position()).multiply(1, 0, 1).normalize();
                aim = position().add(to.scale(runs(to)));
                turn(Zone.yaw(to));
                mark(level, Zone.lane(position(), aim, 1.6), THROW - HOLDS);
                sound(SoundEvents.CROSSBOW_LOADING_END.value(), 3, 0.5f);
            }
            if (since < go) return;
            again();
            held.way = Way.FLIES;
            sound(SoundEvents.TRIDENT_THROW.value(), 3, 0.5f);
            if (lob) {
                aim = p == null ? home : new Vec3(p.getX(), home.y, p.getZ());
                Vec3 off = aim.subtract(home);
                if (off.horizontalDistance() > 14.5) aim = home.add(off.normalize().scale(14.5));
                mark(level, Zone.disc(aim, 2), 32);
                held.shown.fly(aim, 32, 6);
            } else held.shown.setPos(position().add(0, 0.8, 0));
            return;
        }
        if (held.way != Way.FLIES) return;
        Star s = held;
        if (lob) {
            if (s.shown.flying()) return;
            held = null;
            breaks(level, s, aim, !strike(level, Zone.disc(aim, 2), number("lob", 4), false, 0.5, 0.3).isEmpty());
            return;
        }
        Vec3 from = s.shown.position(), way = aim.subtract(position()).multiply(1, 0, 1).normalize();
        for (int k = 0; k < 3; k++) {
            Vec3 at = from.add(way.scale(0.45 * (k + 1)));
            s.shown.setPos(at);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.getBoundingBox().inflate(0.45).intersects(s.shown.getBoundingBox())) {
                hit(level, p, number("throw", 5), false);
                Blows.push(p, way, 1, 0.3);
                held = null;
                breaks(level, s, at, true);
                return;
            }
            if (at.subtract(position()).horizontalDistance() >= runs(way) - 0.5) {
                held = null;
                breaks(level, s, at, false);
                return;
            }
        }
        level.sendParticles(ParticleTypes.WHITE_ASH, from.x, from.y + 0.4, from.z, 6, 0.2, 0.2, 0.2, 0);
    }

    /** How far something thrown flat goes before it meets stone. */
    private double runs(Vec3 way) {
        return line(way, 1.2, 34);
    }

    private double line(Vec3 way, double up, double most) {
        Vec3 from = new Vec3(getX(), home.y + up, getZ());
        HitResult to = level().clip(new ClipContext(from, from.add(way.scale(most)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return to.getType() == HitResult.Type.MISS ? most : to.getLocation().distanceTo(from);
    }

    // ---- Its hands, that go round the twelve houses ----

    private void hands(ServerLevel level) {
        stand();
        int round = ticks("round", ROUND);
        if (since == 1) {
            spin = random.nextBoolean() ? 1 : -1;
            snaps = snapped || random.nextBoolean() ? SWEEP + round / 2 : 9999;
            snapped = false;
            sound(SoundEvents.BEACON_POWER_SELECT, 3, 0.5f);
            this.level = Prop.put(level, this, "line", position(), 0, 0.05, 0.05).side(1);
            low = Prop.put(level, this, "line", position(), 0, 0.05, 0.05).side(-1);
        }
        if (this.level == null || low == null) {
            rests(10);
            return;
        }
        int into = since - snaps;
        if (into == -20) {
            sound(SoundEvents.DEEPSLATE_TILES_BREAK, 4, 0.5f);
            sound(SoundEvents.DEEPSLATE_TILES_BREAK, 4, 0.7f);
        }
        if (into >= -20 && into < 0) for (int k = 0; k < 6; k++) {
            double r = random.nextDouble() * 2.5, g = random.nextDouble() * Math.PI * 2;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState()), getX() + Math.cos(g) * r, home.y + 0.1, getZ() + Math.sin(g) * r, 2, 0.05, 0.1, 0.05, 0.1);
        }
        if (since > SWEEP) {
            if (into == 0) {
                turn(getYRot() + 90 * spin);
                spin = -spin;
                sound(SoundEvents.ANVIL_LAND, 3, 0.7f);
                Blows.ripple(level, position(), 5, 0.4);
            } else if (into < 0 || into > 6) turn(getYRot() + 360f / round * spin);
        }
        if (since % 20 == 0) sound(SoundEvents.GRINDSTONE_USE, 1.6f, 0.4f);
        // For an instant after it snaps round, neither of them can touch anybody.
        boolean bites = since > SWEEP && (into < 0 || into > 6);
        for (Prop l : new Prop[] {this.level, low}) {
            boolean down = l == low;
            float yaw = getYRot() + (down ? -90 : 90);
            Vec3 way = Vec3.directionFromRotation(0, yaw);
            double run = line(way, down ? LOW : LEVEL, 30);
            l.setPos(position());
            l.state((int) (run * 8) | (bites ? 1024 : 0));
            if (!bites) continue;
            for (ServerPlayer p : level.players()) {
                if (!Blows.fair(p) || !in(p) || !Zone.lane(position(), yaw, run, 0.3).tall(9, 9).holds(p)) continue;
                double foot = p.getY() - home.y;
                if (down ? foot > LOW + 0.1 : foot > LEVEL || foot + p.getBbHeight() < LEVEL) continue;
                if (tickCount - touched.getOrDefault(p.getUUID(), -99) < 15) continue;
                touched.put(p.getUUID(), tickCount);
                again();
                hit(level, p, number("line", 3), false);
            }
        }
        if (since < SWEEP + round) return;
        drops(level);
        rests(ticks("rest", 26));
    }

    // ---- The stamp ----

    private void stamps(ServerLevel level) {
        stand();
        int own = house(position().subtract(home));
        float yaw = own * 30 + 15 - 90;
        Zone all = Zone.fan(home, yaw, WIDE, 45);
        if (since == 1) {
            mark(level, all, STAMP);
            sound(SoundEvents.PISTON_EXTEND, 3, 0.5f);
        }
        if (since == STAMP) {
            for (ServerPlayer p : strike(level, all.tall(1.5, 0.5), number("stamp", 3), false, 0.1, 0.1)) p.stopRiding();
            sinks(level, own);
            if (cup != null && cup.state() > 0 && all.holds(cup.position(), 0)) {
                cup.state(0);
                level.playSound(null, cup.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.5f, 0.8f);
            }
            sound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.5f);
            sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
            Blows.ripple(level, position(), 12, 0.8);
        }
        if (since >= STAMP + 22) rests(ticks("rest", 26));
    }

    /** Its house and those beside it go down a step, for as long as that. */
    private void sinks(ServerLevel level, int own) {
        double mid = own * 30 + 15;
        BlockPos o = BlockPos.containing(home);
        for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) {
            double r = Math.hypot(x, z);
            if (r < 4.5 || r > WIDE - 1 || Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - mid)) > 45) continue;
            BlockPos p = o.offset(x, -1, z);
            BlockState s = level.getBlockState(p);
            if (!tile(level, p, s)) continue;
            sunk.put(p, s);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            if (random.nextInt(4) == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 6, 0.4, 0.1, 0.4, 0.1);
        }
        sunkUntil = tickCount + ticks("sunk", 80);
    }

    private void mends(ServerLevel level) {
        if (sunk.isEmpty()) return;
        lifts(level, sunk);
        level.playSound(null, BlockPos.containing(home), SoundEvents.PISTON_CONTRACT, SoundSource.HOSTILE, 3, 0.5f);
    }

    private void lifts(ServerLevel level, Map<BlockPos, BlockState> down) {
        if (down.isEmpty()) return;
        // Whoever's down there comes up with it.
        for (Entity e : level.getEntitiesOfClass(Entity.class, AABB.ofSize(home, 36, 4, 36), e -> !(e instanceof Prop) && e.getY() < home.y - 0.01 && down.containsKey(e.blockPosition())))
            if (e instanceof ServerPlayer p) p.teleportTo(p.getX(), home.y, p.getZ());
            else e.setPos(e.getX(), home.y, e.getZ());
        down.forEach((p, s) -> level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        down.clear();
    }

    // ---- With no light on the chart ----

    private void hungers(ServerLevel level) {
        stand();
        if (since == 1) sound(SoundEvents.WARDEN_AMBIENT, 2, 0.7f);
        if (since == EATS) {
            held = stars.stream().filter(s -> !s.dark && s != kept && s.way == Way.ROUND).min(Comparator.comparingDouble(s -> s.shown.distanceToSqr(this))).orElse(null);
            if (held != null) held.way = Way.HELD;
        }
        if (held != null && since > EATS) {
            held.shown.setPos(held.shown.position().lerp(position().add(way().scale(0.4)).add(0, 1.9, 0), 0.2));
            if (since == EATS + 24) {
                // It has the light out of it, and lets go of the glass.
                douses(level, held);
                round(held);
                held = null;
                sound(SoundEvents.GENERIC_DRINK.value(), 3, 0.4f);
            }
        }
        if (since < EATS + 34) return;
        hungerRest = tickCount + ticks("hungers", 260);
        rests(16);
    }

    // ---- The end ----

    private void kneels(ServerLevel level) {
        stand();
        if (since == 1) {
            sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
            Blows.ripple(level, position(), 6, 0.6);
            mends(level);
        }
        if (kept == null || kept.way == Way.FALLS) return;
        ServerPlayer p = nearest(level);
        if (since == 1) {
            aim = p == null ? way() : p.position().subtract(position()).multiply(1, 0, 1).normalize();
            if (aim.lengthSqr() < 0.5) aim = way();
            kept.way = Way.HELD;
            kept.shown.ties(this);
        }
        if (since > 20) {
            Vec3 to = position().add(aim.scale(1.8)).add(0, 1.1 + 0.08 * Math.sin(tickCount * 0.1), 0), left = to.subtract(kept.shown.position());
            kept.shown.setPos(kept.shown.position().add(left.length() < 0.16 ? left : left.normalize().scale(0.16)));
        }
        if (since % 40 == 10) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 3, 0.5f);
        if (since >= ticks("waits", 400)) falls(level, kept);
    }

    private void folds(ServerLevel level) {
        stand();
        entityData.set(OUT, Math.max(0, 1 - since / (float) FOLD));
        if (since < FOLD && since % 7 == 1) {
            sound(SoundEvents.DEEPSLATE_TILES_BREAK, 4, 0.5f + since * 0.015f);
            sound(SoundEvents.BONE_BLOCK_BREAK, 3, 0.5f);
        }
        if (since == FOLD) {
            // Nothing at all: no sound, and as dark as it gets.
            for (ServerPlayer p : level.players()) if (in(p)) p.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, null));
            setInvisible(true);
        }
        if (since == NOTHING) {
            sound(SoundEvents.WARDEN_SONIC_BOOM, 3, 0.5f);
            sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4, 0.5f);
            Blows.ripple(level, position(), 16, 1.2);
            BlockPos at = BlockPos.containing(getX(), home.y - 0.5, getZ());
            lifts(level, torn);
            if (body != null) {
                if (number("hole", 1) > 0) VoidHoleBlock.opens(level, at);
                else level.setBlock(at, FightMobs.WEIGHTS_END.get().defaultBlockState(), 3);
            }
            spits(level, 0.2);
        }
        if (since > NOTHING && since < NOTHING + 22) {
            double far = (since - NOTHING) * 0.75;
            for (int k = 0; k < 36; k++) {
                double g = k * Math.PI / 18;
                level.sendParticles(new DustParticleOptions(0xB8BCC4, 2.4f), getX() + Math.cos(g) * far, home.y + 0.3, getZ() + Math.sin(g) * far, 1, 0.15, 0.2, 0.15, 0);
            }
        }
        // What it didn't have goes back up, and stays.
        if (since > NOTHING) for (Star s : stars) if (!s.dark && s.way == Way.ROUND) {
            s.high = Math.min(Astrologer.dome(s.out) - 1.9, s.high + 0.5);
            s.shown.setPos(s.shown.getX(), home.y + s.high, s.shown.getZ());
        }
        if (since < GONE) return;
        for (Star s : stars) if (!s.dark && s.way == Way.ROUND) {
            Vec3 off = s.shown.position().subtract(home);
            BlockPos q = BlockPos.containing(s.shown.getX(), home.y + Astrologer.dome(off.horizontalDistance()) - 1.9, s.shown.getZ());
            if (body != null && level.getBlockState(q).isAir()) level.setBlock(q, Blocks.SEA_LANTERN.defaultBlockState(), 2);
        }
        for (ServerPlayer p : fighters(level)) darktorch.music.MusicNet.over(p, getId());
        if (body != null) body.over(level);
        discard();
    }

    /** How dark the hall is with it in it: as many blocks less to see by. */
    int gloom() {
        if (act() == Act.FOLDS && since < NOTHING) return Astrologer.STARS;
        // The hall goes dim with it.
        return Math.min(Astrologer.STARS, Astrologer.STARS - lit() + (act() == Act.LADEN ? (int) Math.round((1 - shine()) * number("gutters", 8)) : 0));
    }

    /** Its ground unloaded, or the server stopping: anything put down now would go with it, so what it holds is kept with the world instead. */
    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        if (!reason.shouldDestroy() && level() instanceof ServerLevel level && !took.isEmpty()) {
            darktorch.relic.RelicMemory.of(level.getServer()).keep(level.dimension(), position().add(0, 1, 0), took);
            took.clear();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level) {
            mends(level);
            lifts(level, torn);
            rubble.forEach(Entity::discard);
            spits(level, 0.1);
            for (Star s : stars) s.shown.discard();
            Arrays.stream(houses).filter(h -> h != null).forEach(Entity::discard);
            for (Prop p : new Prop[] {studs, cup, this.level, low}) if (p != null) p.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests, and the film ----

    /** As if it had swallowed this for somebody. */
    public void swallowed(ItemStack s) {
        took.add(s.copy());
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        switch (what) {
            case "FEED" -> {
                restUntil = 0;
                Star s = act() == Act.KNEELS ? kept : of(near());
                if (s != null) falls(level, s);
            }
            case "KNEELS" -> {
                drops(level);
                setHealth(getMaxHealth() * floor());
            }
            case "DARK" -> {
                int n = 0;
                for (Star s : stars) if (s != kept && n++ < 9) s.dark = true;
            }
            case "FLARE" -> flares(level);
            case "LURCH" -> {
                does("HANDS");
                snapped = true;
            }
            default -> {
                drops(level);
                super.does(what);
            }
        }
    }

    public Vec3 middle() {
        return home;
    }
}
