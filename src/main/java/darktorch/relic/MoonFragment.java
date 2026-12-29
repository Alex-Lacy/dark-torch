package darktorch.relic;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Moon, a fragment (relics/round-2026-12-28-b.md, AL's ruling of 28 Dec; figures from balance/relics/28). Worn, and always
 * on: its wearer is the centre of gravity. Everything within 12 blocks, creatures, pets, other players, items and shots, falls
 * toward them, at 4.5 blocks a second at their side and fading evenly to nothing at 12, and stops 1.5 blocks off. Fliers in it
 * keep a quarter of their own steering. Shots that would miss by up to 2 blocks bend in and hit. It does no harm by itself, and
 * what it pulls takes no fall harm. Spared: bosses and minibosses, and their shots; pets told to sit, anything on a lead, riding or
 * ridden; and anything on land the wearer may not build on.
 */
public final class MoonFragment {
    private MoonFragment() {}

    public static final double REACH = 12, STRONGEST = 4.5 / 20, STOPS = 1.5, MISSES = 2, STEERS = 0.25;

    static boolean wears(Player p) {
        return Relics.isWorn(p, Relics.MOON_FRAGMENT.get());
    }

    /** Blocks a tick, toward the wearer, at this distance. */
    public static double pull(double d) {
        return d <= STOPS || d >= REACH ? 0 : STRONGEST * (1 - d / REACH);
    }

    public static boolean spared(Entity e) {
        if (e instanceof LivingEntity l && (ClarentItem.great(l) || l instanceof darktorch.fight.Fight<?>)) return true;
        if (e instanceof net.minecraft.world.entity.decoration.ArmorStand) return true;
        if (e instanceof TamableAnimal t && t.isOrderedToSit()) return true;
        // A Grey Owl told to stay, stays, as a sitting pet does.
        if (e instanceof darktorch.abyss.kin.GreyOwl o && o.stays()) return true;
        if (e instanceof Leashable l && l.isLeashed()) return true;
        return e.isPassenger() || e.isVehicle() || e.isSpectator() || e instanceof Player q && q.getAbilities().instabuild;
    }

    /** A boss's shots fly straight, or its fight couldn't be won by dodging. */
    static boolean bossShot(Projectile shot) {
        return shot.getOwner() instanceof LivingEntity o && (ClarentItem.great(o) || o instanceof darktorch.fight.Fight<?>);
    }

    static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) if (!p.isSpectator() && wears(p)) draws(p.level(), p);
    }

    /** One tick of the pull round one wearer. Returns how many things it moved. */
    public static int draws(ServerLevel level, ServerPlayer p) {
        Vec3 at = p.position().add(0, p.getBbHeight() / 2, 0);
        List<Entity> near = level.getEntities(p, new AABB(at, at).inflate(REACH), e -> e.isAlive() && (e instanceof LivingEntity || e instanceof ItemEntity || e instanceof Projectile));
        int n = 0;
        for (Entity e : near) {
            if (e instanceof Projectile shot) {
                if (shot.position().distanceTo(at) < REACH && bends(p, at, shot)) n++;
                continue;
            }
            if (spared(e) || !level.mayInteract(p, e.blockPosition())) continue;
            Vec3 to = at.subtract(e.position().add(0, e.getBbHeight() / 2, 0));
            double d = to.length(), s = pull(d);
            if (s <= 0) continue;
            // Falling toward you, never up out of a pit to you.
            Vec3 way = new Vec3(to.x, Math.min(0, to.y), to.z);
            if (way.lengthSqr() < 1e-6) continue;
            Vec3 step = way.normalize().scale(s);
            boolean flies = e instanceof Mob m && !m.onGround() && (m.isNoGravity() || m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation);
            if (flies) e.setDeltaMovement(e.getDeltaMovement().scale(STEERS));
            if (e instanceof ServerPlayer q) {
                // A player moves themselves, on their own screen: the pull is added to their speed there, as much as their friction takes off again.
                double keeps = q.onGround() ? 0.6 * 0.91 : 0.91;
                Vec3 add = step.scale(1 - keeps);
                q.setDeltaMovement(q.getDeltaMovement().add(add));
                RelicNet.send(q, new Pull(add));
            } else e.move(MoverType.SELF, step);
            e.resetFallDistance();
            n++;
        }
        if (p.tickCount % 4 == 0) dust(level, p, at);
        if (p.tickCount % 60 == 0) level.playSound(null, p.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.35f, 0.5f);
        return n;
    }

    /** A shot coming in that would miss by 2 blocks or less is bent onto the wearer. */
    static boolean bends(ServerPlayer p, Vec3 at, Projectile shot) {
        if (bossShot(shot) || shot.onGround()) return false;
        Vec3 v = shot.getDeltaMovement();
        double speed = v.length();
        if (speed < 0.05) return false;
        Vec3 to = at.subtract(shot.position()), dir = v.scale(1 / speed);
        double along = to.dot(dir);
        if (along <= 0) return false;
        double miss = to.subtract(dir.scale(along)).length();
        if (miss > MISSES + p.getBbWidth() / 2 || miss < 0.3) return false;
        shot.setDeltaMovement(to.normalize().scale(speed));
        shot.needsSync = true;
        return true;
    }

    /** To a pulled player's own game: add this to your speed. */
    public record Pull(Vec3 by) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<Pull> TYPE = new Type<>(darktorch.DarkTorchMod.id("moon_pull"));
        static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Pull> CODEC = net.minecraft.network.codec.StreamCodec.composite(Vec3.STREAM_CODEC, Pull::by, Pull::new);

        @Override
        public Type<Pull> type() {
            return TYPE;
        }
    }

    static void payloads(net.neoforged.neoforge.network.registration.PayloadRegistrar net) {
        net.playToClient(Pull.TYPE, Pull.CODEC, (m, c) -> c.player().addDeltaMovement(m.by()));
    }

    /** Dust drawn in from the edge, faster near the middle. */
    static void dust(ServerLevel level, ServerPlayer p, Vec3 at) {
        var r = p.getRandom();
        for (int k = 0; k < 9; k++) {
            double a = r.nextDouble() * Math.PI * 2, up = (r.nextDouble() - 0.5) * 6, d = 4 + r.nextDouble() * (REACH - 4);
            Vec3 from = at.add(Math.cos(a) * d, up, Math.sin(a) * d);
            Vec3 in = at.subtract(from).normalize().scale(0.15 + pull(d) * 2);
            // A count of 0 makes the offsets the speed.
            level.sendParticles(ParticleTypes.WHITE_SMOKE, from.x, from.y, from.z, 0, in.x, in.y, in.z, 1);
        }
    }
}
