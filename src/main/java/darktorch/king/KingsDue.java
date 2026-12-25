package darktorch.king;

import darktorch.abyss.Abyss;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The King's Due (abyss-chesed-spec.md 10.1) and his Favour (10.3).
 *
 * <p>The Due: from the moment you enter Chesed, a small dark cloud follows over your head and throws a bolt at you every
 * 15 seconds, with the usual warning; rods ground it. Every 20 minutes unpaid it quickens, to 12, 9, then 6 seconds. It
 * sleeps off the floor and wakes when you return, and death doesn't clear it. A Fair or better offering, or beating the
 * King, lifts it until you next leave the Abyss. It also sleeps for anyone in a throne hall while he fights there.
 *
 * <p>The Favour lasts while you stay in Chesed this dive: 1, your mercy returns in 5 minutes instead of 10; 2, and storm
 * volleys aim half as many bolts at you; 3, and one roll on the hoard, given when it is earned.
 *
 * <p>PROVISIONAL numbers, for Balance: 15, 12, 9 and 6 seconds; 20 minutes.
 */
public final class KingsDue {
    private KingsDue() {}

    private static final String DUE = "darktorch_kings_due";
    /** Seconds between its bolts, quickening every 20 minutes unpaid. */
    private static final int[] EVERY = {300, 240, 180, 120};
    private static final int QUICKEN = 24_000;

    private static CompoundTag data(ServerPlayer p) {
        CompoundTag all = p.getPersistentData();
        if (!all.contains(DUE)) all.put(DUE, new CompoundTag());
        return all.getCompoundOrEmpty(DUE);
    }

    public static boolean lifted(ServerPlayer p) {
        return data(p).getBooleanOr("lifted", false);
    }

    public static void lift(ServerPlayer p) {
        CompoundTag d = data(p);
        if (!d.getBooleanOr("lifted", false)) p.sendSystemMessage(Component.translatable("message.darktorch.king.due_lifted"), true);
        d.putBoolean("lifted", true);
        d.putLong("unpaid", 0);
    }

    /** The King's Favour now: 0 for none, or 1 to 3. */
    public static int favour(ServerPlayer p) {
        return data(p).getIntOr("favour", 0);
    }

    static void favour(ServerPlayer p, int strength) {
        CompoundTag d = data(p);
        if (strength > d.getIntOr("favour", 0)) d.putInt("favour", strength);
    }

    static boolean inChesed(ServerPlayer p) {
        return p.level().dimension() == Abyss.LEVEL && darktorch.abyss.Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) == darktorch.abyss.AbyssMap.CHESED;
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        CompoundTag d = data(p);
        if (p.level().dimension() != Abyss.LEVEL) {
            // Out of the Abyss: what was lifted is due again next time, and the Favour is gone.
            if (d.getBooleanOr("lifted", false) || d.getIntOr("favour", 0) != 0) {
                d.putBoolean("lifted", false);
                d.putInt("favour", 0);
            }
            return;
        }
        if (!inChesed(p)) {
            if (d.getIntOr("favour", 0) != 0) d.putInt("favour", 0);
            return;
        }
        if (p.isCreative() || p.isSpectator() || d.getBooleanOr("lifted", false) || KingFight.sleepsDue(p)) return;
        long unpaid = d.getLongOr("unpaid", 0) + 1;
        d.putLong("unpaid", unpaid);
        int every = EVERY[(int) Math.min(EVERY.length - 1, unpaid / QUICKEN)];
        if (p.tickCount % 10 == 0) p.level().sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + p.getBbHeight() + 2.6, p.getZ(), 3, 0.35, 0.1, 0.35, 0.002);
        if (unpaid % every != 0) return;
        darktorch.abyss.ChesedStorms.aim(p.level(), p.getX(), p.getY() + p.getBbHeight() + 3, p.getZ(), false);
    }
}
