package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Battery (relics/round-2026-12-26.md section 9; AL kept it over the Brass Choir on 26 December): nine guns on a pack that
 * fire by themselves at anything that moves above you, more than 4 blocks higher, within 40 and in plain sight, friend or not.
 * Whatever hunts you first, then the nearest. A burst of three shots a second, each 1 heart (half against players); every third
 * burst a flak shell that bursts beside its mark for 2 hearts in 3 blocks and knocks a flier off course, and two shells in 10
 * seconds close its wings. A drum of 60, filling at 2 a second once the sky has been clear for 3 seconds; an empty one fills all
 * the way before it fires again. Shots are real and can be dodged or blocked; where players may not hurt each other they do no
 * harm; they break nothing. Everything within 48 blocks hears it, and no wings while it is worn.
 * Provisional, for AL's review.
 */
public final class Battery extends RelicItem {
    public static final double ABOVE = 4, REACH = 40, HEARD = 48, BURST_WIDE = 3;
    /** Faster than a fifth of a block a second, in blocks a tick: a drifting ghast moves, a hovering one doesn't (Relics, 27 Dec). */
    public static final double MOVING = 1 / 100.0;
    /** While the drum is empty, smoke from the barrels this often. */
    public static final int SMOKES = 4;
    public static final int DRUM = 60, BURST = 3, BETWEEN_BURSTS = 20, BETWEEN_SHOTS = 3, SHELL_EVERY = 3;
    /** The sky clear this long before it reloads; a shot back every this many ticks. */
    public static final int CLEAR = 60, RELOADS = 10;
    public static final float SHOT = 2, SHOT_PLAYER = 1, SHELL = 4, SHELL_PLAYER = 2;
    /** Two shells within this close a flier's wings, for so long; a player's at most once in so long. */
    public static final int TWO_SHELLS = 20 * 10, CLOSES = 80, PLAYER_ONCE = 20 * 30;
    /** Blocks a tick; ticks before a shot is spent. */
    public static final double SPEED = 2.5;
    public static final int FLIES = 26;

    public Battery(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Drum d = drum(stack);
        out.accept(net.minecraft.network.chat.Component.translatable(d.empty ? "item.darktorch.battery.filling" : "item.darktorch.battery.drum", d.shots).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    // ---- The drum, kept on the pack ----

    public record Drum(int shots, boolean empty) {
        public static final Drum FULL = new Drum(DRUM, false);
        static final Codec<Drum> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.intRange(0, DRUM).fieldOf("shots").forGetter(Drum::shots),
                Codec.BOOL.fieldOf("empty").forGetter(Drum::empty)).apply(i, Drum::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Drum> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, Drum::shots, ByteBufCodecs.BOOL, Drum::empty, Drum::new);
    }

    public static Drum drum(ItemStack pack) {
        return pack.getOrDefault(Relics.DRUM.get(), Drum.FULL);
    }

    // ---- What the guns are laid on, told to everyone who can see the wearer ----

    /**
     * {@code target}: the entity id the guns follow, or 0. {@code shot}: the game time of the last shot. {@code gun}: which of the nine fired it, 1 to 9.
     * {@code dry}: the game time the drum ran empty, or 0 while it has shots; the barrels hang level until it is full again.
     */
    public record Laid(int target, long shot, int gun, long dry) {
        public static final Laid NONE = new Laid(0, Long.MIN_VALUE / 2, 0, 0);
        static final StreamCodec<RegistryFriendlyByteBuf, Laid> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, Laid::target, ByteBufCodecs.VAR_LONG, Laid::shot, ByteBufCodecs.VAR_INT, Laid::gun, ByteBufCodecs.VAR_LONG, Laid::dry, Laid::new);
    }

    public static Laid laid(Player p) {
        return p.getExistingData(Relics.LAID).orElse(Laid.NONE);
    }

    private static void lay(ServerPlayer p, Laid to) {
        if (!laid(p).equals(to)) p.setData(Relics.LAID, to);
    }

    // ---- The wearer's state, on the server ----

    private static final class Guns {
        @Nullable UUID target;
        long skySeen = Long.MIN_VALUE / 2, nextBurst, nextShot;
        int bursts, left;
        boolean shell;
    }

    private static final Map<UUID, Guns> GUNS = new HashMap<>();
    /** Where things were last seen and how fast they went, so that what stands still is left alone. */
    private record Seen(Vec3 at, long when, Vec3 going) {}
    private static final Map<UUID, Seen> SEEN = new HashMap<>();
    private static final Map<UUID, Long> SHELLED = new HashMap<>(), PLAYER_CLOSED = new HashMap<>();

    /** Game times from one world mean nothing in the next one opened. */
    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        GUNS.clear();
        SEEN.clear();
        SHELLED.clear();
        PLAYER_CLOSED.clear();
    }

    /** For tests. */
    public static void forget(ServerPlayer p) {
        GUNS.remove(p.getUUID());
    }

    public static void forgetSeen(Entity e) {
        SEEN.remove(e.getUUID());
        SHELLED.remove(e.getUUID());
        PLAYER_CLOSED.remove(e.getUUID());
    }

    private static @Nullable ItemStack pack(ServerPlayer p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.BATTERY.get())) return s;
        return null;
    }

    /** How fast something goes, sampled at most every 5 ticks. */
    static Vec3 going(Entity e, long now) {
        Seen s = SEEN.get(e.getUUID());
        if (s != null && now - s.when < 5) return s.going;
        Vec3 going = s != null && now - s.when <= 20 ? e.position().subtract(s.at).scale(1.0 / (now - s.when)) : Vec3.ZERO;
        if (SEEN.size() > 4096) SEEN.values().removeIf(o -> now - o.when > 100);
        SEEN.put(e.getUUID(), new Seen(e.position(), now, going));
        return going;
    }

    /** High enough, near enough and in plain sight, with no regard to who it is. */
    static boolean inSight(ServerPlayer p, LivingEntity e) {
        if (!e.isAlive() || e == p || e.isSpectator() || e.getY() - p.getY() <= ABOVE || e.distanceToSqr(p) > REACH * REACH) return false;
        if (e instanceof Player other && other.isCreative()) return false;
        if (e.isPassengerOfSameVehicle(p) || p.hasPassenger(e)) return false;
        return p.hasLineOfSight(e);
    }

    /** What moves above you: whatever hunts you first, then the nearest. */
    public static @Nullable LivingEntity choose(ServerPlayer p) {
        long now = p.level().getGameTime();
        LivingEntity best = null;
        double near = Double.MAX_VALUE;
        boolean hunts = false;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH), e -> e != p && e.getY() - p.getY() > ABOVE)) {
            if (going(e, now).length() <= MOVING || !inSight(p, e)) continue;
            boolean h = e instanceof Mob m && m.getTarget() == p;
            double d = e.distanceToSqr(p);
            if ((h && !hunts) || (h == hunts && d < near)) {
                best = e;
                near = d;
                hunts = h;
            }
        }
        return best;
    }

    /** Every tick for a wearer: no wings; the drum; choose, burst, fire. */
    public static void tick(ServerPlayer p) {
        ItemStack pack = pack(p);
        if (pack == null) {
            if (GUNS.remove(p.getUUID()) != null) lay(p, Laid.NONE);
            return;
        }
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        ServerLevel level = p.level();
        long now = level.getGameTime();
        Guns g = GUNS.computeIfAbsent(p.getUUID(), k -> new Guns());
        if (p.tickCount % 5 == 0) {
            LivingEntity e = choose(p);
            g.target = e == null ? null : e.getUUID();
            if (e != null) g.skySeen = now;
        }
        LivingEntity at = g.target != null && level.getEntity(g.target) instanceof LivingEntity l && inSight(p, l) ? l : null;
        if (at == null) g.target = null;
        Drum d = drum(pack);
        if (now % RELOADS == 0 && !reloaded(d, now - g.skySeen >= CLEAR).equals(d)) {
            d = reloaded(d, now - g.skySeen >= CLEAR);
            pack.set(Relics.DRUM.get(), d);
            // Full again: the barrels snap back up with a ratchet.
            if (!d.empty && d.shots == DRUM) level.playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.8f, 0.7f);
        }
        Laid was = laid(p);
        long dry = !d.empty ? 0 : was.dry != 0 ? was.dry : now;
        lay(p, new Laid(at == null ? 0 : at.getId(), was.shot, was.gun, dry));
        if (d.empty) {
            // Empty: the barrels smoke while it fills, and click dry each time they would have fired.
            g.left = 0;
            if (now % SMOKES == 0) {
                // From the muzzles of the sunk guns, fanned behind the shoulders (the visuals thread, from film): turned with the body.
                double size = p.getBbHeight() / 1.8;
                float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
                Vec3 back = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw)), side = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw));
                Vec3 muzzles = p.position().add(0, 1.35 * size, 0).add(back.scale(1.1 * size));
                for (int i = -1; i <= 1; i++) {
                    Vec3 puff = muzzles.add(side.scale(0.5 * size * i));
                    level.sendParticles(ParticleTypes.SMOKE, puff.x, puff.y, puff.z, 1, 0.06, 0.04, 0.06, 0.01);
                }
            }
            if (at != null && now >= g.nextBurst) {
                g.nextBurst = now + BETWEEN_BURSTS;
                level.playSound(null, p.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7f, 1.4f);
            }
            return;
        }
        if (at == null) {
            g.left = 0;
            return;
        }
        if (g.left == 0 && now >= g.nextBurst) {
            g.bursts++;
            g.shell = g.bursts % SHELL_EVERY == 0;
            g.left = g.shell ? 1 : BURST;
            g.nextBurst = now + BETWEEN_BURSTS;
            g.nextShot = now;
        }
        if (g.left > 0 && now >= g.nextShot) {
            g.left--;
            g.nextShot = now + BETWEEN_SHOTS;
            fire(level, p, pack, at, g.shell, BURST - 1 - g.left, true);
        }
    }

    /** One shot back into the drum, if it takes one: always while an empty drum fills, otherwise only once the sky is clear. */
    public static Drum reloaded(Drum d, boolean clear) {
        if (d.shots >= DRUM || !(d.empty || clear)) return d;
        return new Drum(d.shots + 1, d.empty && d.shots + 1 < DRUM);
    }

    /** For tests: as if something had been seen going so fast. */
    public static void saw(Entity e, Vec3 going) {
        SEEN.put(e.getUUID(), new Seen(e.position(), e.level().getGameTime(), going));
    }

    /** Which gun fires: the one that stands nearest the way to its mark, a heavy one for a shell; {@code nth} spreads a burst over the two nearest light ones. */
    public static int gun(ServerPlayer p, Vec3 way, boolean shell, int nth) {
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        // The pack's guns stand in a row from its right (1) to its left (9), as drawn.
        double side = way.normalize().dot(new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw)));
        double slot = 5 + 4 * side;
        int[] from = shell ? new int[] {2, 5, 8} : new int[] {1, 3, 4, 6, 7, 9};
        int first = 0, second = -1;
        for (int i = 1; i < from.length; i++) if (Math.abs(from[i] - slot) < Math.abs(from[first] - slot)) first = i;
        for (int i = 0; i < from.length; i++) if (i != first && (second < 0 || Math.abs(from[i] - slot) < Math.abs(from[second] - slot))) second = i;
        return shell || nth % 2 == 0 ? from[first] : from[second];
    }

    /** One shot or shell from the pack at its mark, led by how fast the mark goes. Spends one from the drum. */
    public static Round fire(ServerLevel level, ServerPlayer p, ItemStack pack, LivingEntity at, boolean shell, int nth, boolean heard) {
        Drum d = drum(pack);
        int left = Math.max(0, d.shots - 1);
        pack.set(Relics.DRUM.get(), new Drum(left, left == 0));
        Vec3 from = p.position().add(0, p.getBbHeight() * 1.15, 0).add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(-0.35));
        Vec3 to = at.getBoundingBox().getCenter();
        to = to.add(going(at, level.getGameTime()).scale(from.distanceTo(to) / SPEED));
        Vec3 way = to.subtract(from);
        int gun = gun(p, way, shell, nth);
        Round r = new Round(Relics.ROUND.get(), level);
        r.setOwner(p);
        r.setPos(from);
        r.mark = at.getUUID();
        r.getEntityData().set(Round.SHELL, shell);
        r.shoot(way.x, way.y, way.z, (float) SPEED, shell ? 1.5f : 0.8f);
        level.addFreshEntity(r);
        lay(p, new Laid(at.getId(), level.getGameTime(), gun, left == 0 ? level.getGameTime() : 0));
        level.playSound(null, p.blockPosition(), shell ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST : SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, (float) (HEARD / 16), shell ? 0.6f : 1.5f + 0.1f * level.getRandom().nextInt(4));
        if (heard) GevurahRelics.loud(level, p.position());
        return r;
    }

    /** How much a shot or a shell hurts something; none to a player who may not be hurt by this one. */
    public static float harm(ServerPlayer by, LivingEntity e, boolean shell) {
        if (e instanceof Player other) return by.canHarmPlayer(other) ? shell ? SHELL_PLAYER : SHOT_PLAYER : 0;
        return shell ? SHELL : SHOT;
    }

    /** A shell's burst on something: a flier knocked off course, and its wings closed if a shell got it in the last 10 seconds. */
    static void shelled(ServerLevel level, LivingEntity e, Vec3 burst) {
        long now = level.getGameTime();
        Long last = SHELLED.put(e.getUUID(), now);
        if (e.onGround()) return;
        Vec3 off = e.getBoundingBox().getCenter().subtract(burst);
        off = off.lengthSqr() < 1e-4 ? new Vec3(level.getRandom().nextGaussian(), 0, level.getRandom().nextGaussian()) : off;
        e.push(off.normalize().scale(0.7).add(0, -0.25, 0));
        e.needsSync = true;
        if (last == null || now - last > TWO_SHELLS) return;
        if (e instanceof Player && now < PLAYER_CLOSED.getOrDefault(e.getUUID(), Long.MIN_VALUE / 2) + PLAYER_ONCE) return;
        if (Wings.close(e, CLOSES) && e instanceof Player) PLAYER_CLOSED.put(e.getUUID(), now);
        if (SHELLED.size() > 1024) SHELLED.values().removeIf(t -> now - t > TWO_SHELLS);
    }

    /** A shot or a shell: fast, straight, and trailing a tracer. It can be dodged or blocked, and it breaks nothing. */
    public static final class Round extends ThrowableProjectile {
        static final EntityDataAccessor<Boolean> SHELL = SynchedEntityData.defineId(Round.class, EntityDataSerializers.BOOLEAN);
        private static final DustParticleOptions TRACER = new DustParticleOptions(0xFFC867, 0.7f);
        @Nullable UUID mark;

        public Round(EntityType<? extends Round> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(SHELL, false);
        }

        public boolean shell() {
            return entityData.get(SHELL);
        }

        @Override
        protected double getDefaultGravity() {
            return 0;
        }

        @Override
        protected float getAirDrag() {
            return 1;
        }

        @Override
        public void tick() {
            Vec3 was = position();
            super.tick();
            if (level().isClientSide()) {
                Vec3 now = position();
                for (int i = 0; i < 4; i++) {
                    Vec3 c = was.lerp(now, i / 4.0);
                    level().addParticle(shell() ? ParticleTypes.SMOKE : TRACER, c.x, c.y, c.z, 0, 0, 0);
                }
                return;
            }
            if (!isAlive()) return;
            if (tickCount > FLIES) {
                if (shell()) burst();
                else discard();
                return;
            }
            // A shell's fuse: it bursts beside its mark.
            if (shell() && mark != null && level() instanceof ServerLevel level && level.getEntity(mark) instanceof LivingEntity m
                    && m.getBoundingBox().getCenter().distanceToSqr(position()) <= 2.5 * 2.5) burst();
        }

        @Override
        protected boolean canHitEntity(Entity e) {
            return super.canHitEntity(e) && !(e instanceof Round) && e != getOwner();
        }

        @Override
        protected void onHitEntity(EntityHitResult hit) {
            if (!(level() instanceof ServerLevel level)) return;
            if (shell()) {
                burst();
                return;
            }
            if (hit.getEntity() instanceof LivingEntity e) strike(e);
            discard();
        }

        /** A shot's hit: 1 heart, half to a player, none to one who may not be hurt; the half second after a hurt doesn't stop it. */
        public void strike(LivingEntity e) {
            if (!(level() instanceof ServerLevel level) || !(getOwner() instanceof ServerPlayer by)) return;
            float harm = harm(by, e, false);
            if (harm <= 0) return;
            e.setInvulnerableTime(0);
            e.damageCooldownTime = 0;
            e.hurtServer(level, level.damageSources().mobProjectile(this, by), harm);
        }

        @Override
        protected void onHitBlock(BlockHitResult hit) {
            super.onHitBlock(hit);
            if (shell()) burst();
            else discard();
        }

        /** 2 hearts to everything within 3 blocks but the one who fired it (1 to players), and a flier knocked off course. */
        public void burst() {
            if (!(level() instanceof ServerLevel level) || !isAlive()) return;
            Vec3 c = position();
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 8, 0.6, 0.6, 0.6, 0.02);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2f, 1.5f);
            if (getOwner() instanceof ServerPlayer by)
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(BURST_WIDE), e -> e != by && e.isAlive()
                        && e.getBoundingBox().getCenter().distanceToSqr(c) <= BURST_WIDE * BURST_WIDE)) {
                    float harm = harm(by, e, true);
                    if (harm <= 0) continue;
                    e.setInvulnerableTime(0);
                    e.damageCooldownTime = 0;
                    if (e.hurtServer(level, level.damageSources().explosion(this, by), harm)) shelled(level, e, c);
                }
            discard();
        }
    }
}
