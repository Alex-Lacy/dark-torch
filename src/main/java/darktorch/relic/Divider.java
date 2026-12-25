package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The Divider (relics/build-entries/01-keter.md, with the council's fix). With an empty main hand, lay it on a mob and hold for a
 * second: the mob comes apart into two, each with half the health it had and all of its strength. The second is a fresh one of the
 * same kind with empty hands, which drops only what its kind always drops, less anything in {@code darktorch:divider_never}. Both
 * give half experience, and neither can be divided again. Once a minute. Provisional, for AL's review.
 */
public final class Divider {
    private Divider() {}

    public static final TagKey<Item> NEVER = TagKey.create(Registries.ITEM, DarkTorchMod.id("divider_never"));
    public static final int HOLD = 20, RESTS = 20 * 60, LETS_GO = 8;
    private static final String MARK = "darktorch_divided", TWIN = "darktorch_twin", RESTED = "darktorch_divider_rested";
    private record Laying(UUID on, long since, long last) {}
    private static final Map<UUID, Laying> LAYING = new HashMap<>();

    /** Refused: bosses and anything as big, villagers, pets, players, slimes and magma cubes, copies, Kings, and anything already divided. */
    public static boolean divisible(Mob m) {
        if (ClarentItem.great(m) || ClarentItem.huge(m) || m instanceof AbstractVillager || m instanceof AbstractCubeMob) return false;
        if (m instanceof OwnableEntity o && o.getOwnerReference() != null) return false;
        if (m instanceof darktorch.king.KingOfTithes || m.getPersistentData().contains(MARK)) return false;
        if (m instanceof darktorch.abyss.mob.RisenPlayer || m instanceof Sleepwalker) return false;
        return true;
    }

    /** Held use on a mob with an empty hand: after a second, it divides. */
    static void laid(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || !(event.getTarget() instanceof Mob m)) return;
        if (!p.getMainHandItem().isEmpty() || !Relics.isWorn(p, Relics.DIVIDER.get())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(RESTED, Long.MIN_VALUE / 2) || !divisible(m) || !level.mayInteract(p, m.blockPosition())) return;
        Laying was = LAYING.get(p.getUUID());
        if (was == null || !was.on.equals(m.getUUID()) || now - was.last > LETS_GO) was = new Laying(m.getUUID(), now, now);
        LAYING.put(p.getUUID(), new Laying(was.on, was.since, now));
        if (now - was.since >= HOLD) {
            LAYING.remove(p.getUUID());
            divide(level, m, p);
        } else level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getBbHeight() * (1 - (now - was.since) / (float) HOLD), m.getZ(), 1, 0.05, 0.05, 0.05, 0);
    }

    /** It comes apart: half the health each, the second fresh and empty-handed. Returns the second. */
    public static Mob divide(ServerLevel level, Mob m, ServerPlayer by) {
        @SuppressWarnings("unchecked")
        Mob twin = (Mob) m.getType().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (twin == null) return null;
        float half = Math.max(1, m.getHealth() / 2);
        twin.snapTo(m.getX(), m.getY(), m.getZ(), m.getYRot() + 180, m.getXRot());
        twin.setBaby(m.isBaby());
        level.addFreshEntity(twin);
        twin.setHealth(half);
        m.setHealth(half);
        m.getPersistentData().putBoolean(MARK, true);
        twin.getPersistentData().putBoolean(MARK, true);
        twin.getPersistentData().putBoolean(TWIN, true);
        // The halves step apart.
        var side = m.getLookAngle().cross(new net.minecraft.world.phys.Vec3(0, 1, 0)).normalize().scale(0.25);
        m.push(side.x, 0.1, side.z);
        twin.push(-side.x, 0.1, -side.z);
        if (by != null) {
            by.getPersistentData().putLong(RESTED, level.getGameTime() + RESTS);
            // Its light goes out for the minute it rests.
            var places = Relics.places(by);
            for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.DIVIDER.get())) {
                var glove = places.get(i).copy();
                glove.set(Relics.RESTS_UNTIL.get(), level.getGameTime() + RESTS);
                Relics.put(by, i, glove);
            }
            if (m.getTarget() == null) twin.setTarget(null);
        }
        for (int i = 0; i < 12; i++)
            level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getBbHeight() * i / 12, m.getZ(), 1, 0.02, 0.02, 0.02, 0);
        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 0.6f);
        return twin;
    }

    public static boolean resting(ServerPlayer p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(RESTED, Long.MIN_VALUE / 2);
    }

    public static void rest(ServerPlayer p, boolean on) {
        if (on) p.getPersistentData().putLong(RESTED, p.level().getGameTime() + RESTS);
        else p.getPersistentData().remove(RESTED);
    }

    /** The second carries little: nothing scarce. */
    static void twinDrops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().contains(TWIN)) event.getDrops().removeIf(d -> d.getItem().is(NEVER) || Grade.of(d.getItem()) != null);
    }

    /** Both halves give half experience. */
    static void halfExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().contains(MARK)) event.setDroppedExperience(event.getDroppedExperience() / 2);
    }

    public static boolean divided(Mob m) {
        return m.getPersistentData().contains(MARK);
    }
}
