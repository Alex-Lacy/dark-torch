package darktorch.relic;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.Slabs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Three of Yesod's night relics (relics/build-entries/10-yesod.md): the Moon Mask, Araphel and the Bad Dream. Provisional,
 * for AL's review.
 */
public final class YesodNight {
    private YesodNight() {}

    // ---- The Moon Mask ----

    /** Outside Yesod the mask keeps its own turn of 8 minutes (cool factor). */
    public static final int OWN_TURN = 8 * 60 * 20;
    public enum Face { FULL, GIBBOUS, HALF, CRESCENT, NEW }
    /** Your blows, and how far you are seen from, at each face (the build entry's table; gibbous and crescent invented there). */
    static final float[] BLOWS = {1.5f, 1.25f, 1, 0.75f, 0.5f};
    static final double[] SEEN = {3, 2, 1, 0.5, 0.2};
    private static final String MASK_UNTIL = "darktorch_moon_mask_until", MASK_FACE = "darktorch_moon_mask_face";

    static boolean inYesod(LivingEntity e) {
        return e.level().dimension() == darktorch.abyss.Abyss.LEVEL && Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) == AbyssMap.YESOD;
    }

    /** The eighth of a turn the mask is in, 0 full to 4 new: in Yesod the Moon's own, elsewhere its own 8 minutes. */
    public static int eighth(LivingEntity e) {
        if (inYesod(e)) return Moon.phase(darktorch.abyss.Yesod.time(e.level()));
        return (int) (e.level().getGameTime() % OWN_TURN / (OWN_TURN / 8));
    }

    public static Face face(LivingEntity e) {
        int n = eighth(e);
        return Face.values()[n <= 4 ? n : 8 - n];
    }

    static int turn(LivingEntity e) {
        return inYesod(e) ? Moon.CYCLE : OWN_TURN;
    }

    /** Every second: once on, it stays on for a whole turn; and outside Yesod it sounds at full and at new. */
    static void mask(ServerPlayer p) {
        var data = p.getPersistentData();
        long now = p.level().getGameTime();
        boolean worn = Relics.isWorn(p, Relics.MOON_MASK.get());
        if (worn) {
            if (!data.contains(MASK_UNTIL) || now >= data.getLongOr(MASK_UNTIL, 0)) data.putLong(MASK_UNTIL, now + turn(p));
            Face f = face(p);
            if (f.ordinal() != data.getIntOr(MASK_FACE, -1)) {
                data.putInt(MASK_FACE, f.ordinal());
                if (!inYesod(p) && (f == Face.FULL || f == Face.NEW))
                    p.level().playSound(null, p, f == Face.FULL ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.8f, f == Face.FULL ? 1.2f : 0.6f);
            }
            return;
        }
        if (!data.contains(MASK_UNTIL)) return;
        if (now >= data.getLongOr(MASK_UNTIL, 0)) {
            data.remove(MASK_UNTIL);
            data.remove(MASK_FACE);
            return;
        }
        // Taken off inside its turn: it goes back on.
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.is(Relics.MOON_MASK.get())) continue;
            ItemStack off = Relics.putOn(p, s.copyWithCount(1));
            if (off == null) return;
            s.shrink(1);
            if (!off.isEmpty() && !inv.add(off)) p.spawnAtLocation((ServerLevel) p.level(), off);
            p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("item.darktorch.moon_mask.stays"));
            return;
        }
    }

    public static boolean maskLocked(Player p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(MASK_UNTIL, 0);
    }

    /** Dying with it on: it drops, and the lock ends. */
    static void maskDied(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof Player p) {
            p.getPersistentData().remove(MASK_UNTIL);
            p.getPersistentData().remove(MASK_FACE);
        }
    }

    static void maskBlows(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player p && Relics.isWorn(p, Relics.MOON_MASK.get()))
            event.setAmount(event.getAmount() * BLOWS[face(p).ordinal()]);
    }

    /** How far the mask lets you be seen, as a share of the usual. */
    static double maskSeen(LivingEntity e) {
        return e instanceof Player p && Relics.isWorn(p, Relics.MOON_MASK.get()) ? SEEN[face(p).ordinal()] : 1;
    }

    // ---- Araphel ----

    /** Mobs notice you from a tenth as far. */
    static final double ARAPHEL_SEEN = 0.1;
    /** About once every 4 minutes, something of this floor is suddenly beside you. Checked once a second. */
    static final int BREEDS = 4 * 60;
    private static final String ARAPHEL_FLIGHT = "darktorch_araphel_flight";

    static double araphelSeen(LivingEntity e) {
        return Relics.isWorn(e, Relics.ARAPHEL.get()) ? ARAPHEL_SEEN : 1;
    }

    /** Every tick: creative flight, plain, while it's worn. */
    static void araphel(ServerPlayer p) {
        var abilities = p.getAbilities();
        boolean worn = Relics.isWorn(p, Relics.ARAPHEL.get()), granted = p.getPersistentData().contains(ARAPHEL_FLIGHT);
        if (worn && !abilities.mayfly) {
            abilities.mayfly = true;
            p.getPersistentData().putBoolean(ARAPHEL_FLIGHT, true);
            p.onUpdateAbilities();
        } else if (!worn && granted) {
            p.getPersistentData().remove(ARAPHEL_FLIGHT);
            if (!p.isCreative() && !p.isSpectator() && !p.getPersistentData().contains("darktorch_wing_flight")) {
                abilities.mayfly = false;
                abilities.flying = false;
                p.onUpdateAbilities();
            }
        }
        // Whoever is near sees the dark come over its wearer (client/relic/AraphelLook).
        if (worn && abilities.flying && !p.isSpectator() && p.tickCount % 5 == 0) RelicShow.on(p, RelicShow.Kind.RISEN, 8);
    }

    /** Every second: the dark breeds. */
    static void breeds(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.ARAPHEL.get()) || p.isCreative() || p.isSpectator()) return;
        if (p.getRandom().nextInt(BREEDS) != 0) return;
        breed(p);
    }

    public static boolean breed(ServerPlayer p) {
        ServerLevel level = (ServerLevel) p.level();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return false;
        return darktorch.abyss.mob.AbyssSpawner.beside(level, p, p.getRandom());
    }

    // ---- The Bad Dream ----

    /** Hold your gaze on a mob for 2 seconds, within 24 blocks, and for 20 seconds it takes its own kind for you. */
    public static final int GAZE = 40, DREAM = 20 * 20;
    public static final double REACH = 24;
    private static final String GAZE_ON = "darktorch_bad_dream_on", GAZE_FOR = "darktorch_bad_dream_for", DREAMER = "darktorch_bad_dream_dreamer";
    static final String DREAMING = "darktorch_bad_dream_until";

    /** Every 10 ticks: what you are looking at, and for how long. */
    static void gaze(ServerPlayer p) {
        var data = p.getPersistentData();
        if (!Relics.isWorn(p, Relics.BAD_DREAM.get())) {
            data.remove(GAZE_ON);
            return;
        }
        Mob at = lookedAt(p);
        if (at == null || at.getId() != data.getIntOr(GAZE_ON, -1)) {
            if (at == null) data.remove(GAZE_ON);
            else data.putInt(GAZE_ON, at.getId());
            data.putInt(GAZE_FOR, 0);
            return;
        }
        int held = data.getIntOr(GAZE_FOR, 0) + 10;
        data.putInt(GAZE_FOR, held);
        if (held == GAZE) dream(p, at);
    }

    static Mob lookedAt(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        Mob best = null;
        double bestDot = 0.995;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(REACH), m -> m.isAlive() && m.distanceToSqr(p) < REACH * REACH)) {
            Vec3 to = m.getBoundingBox().getCenter().subtract(eye);
            double dot = to.normalize().dot(look);
            if (dot > bestDot && p.hasLineOfSight(m)) {
                bestDot = dot;
                best = m;
            }
        }
        return best;
    }

    /** It dreams that its own kind are you. One at a time: a new dreamer wakes the last. Not bosses. */
    public static Mob dream(ServerPlayer p, Mob mob) {
        if (ClarentItem.great(mob)) return null;
        long now = mob.level().getGameTime();
        var last = p.level().getEntity(p.getPersistentData().getIntOr(DREAMER, -1));
        if (last instanceof Mob woke && woke != mob) {
            woke.getPersistentData().remove(DREAMING);
            woke.setTarget(null);
        }
        p.getPersistentData().putInt(DREAMER, mob.getId());
        mob.getPersistentData().putLong(DREAMING, now + DREAM);
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_AMBIENT, SoundSource.PLAYERS, 0.6f, 0.5f);
        Mob kin = null;
        double best = REACH * REACH;
        for (Mob m : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(REACH), m -> m != mob && m.getType() == mob.getType() && m.isAlive())) {
            double d = m.distanceToSqr(mob);
            if (d < best) {
                best = d;
                kin = m;
            }
        }
        if (kin != null) mob.setTarget(kin);
        return kin;
    }

    public static boolean dreaming(LivingEntity e) {
        return e.level().getGameTime() < e.getPersistentData().getLongOr(DREAMING, 0);
    }

    /** While it dreams, it won't turn on players; when its target dies, it finds another of its kind. */
    static void staysAsleep(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (dreaming(event.getEntity()) && event.getNewAboutToBeSetTarget() instanceof Player) event.setCanceled(true);
    }
}
