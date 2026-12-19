package darktorch.darkness;

import darktorch.ModBlocks;
import darktorch.armor.DarkArmor;
import darktorch.block.Absorption;
import darktorch.block.DarkSource;
import darktorch.block.MicroSunBlock;
import darktorch.core.DarkCube;
import darktorch.endgame.Abaddon;
import darktorch.entity.AbyssalCreeper;
import darktorch.entity.AbyssalSheep;
import darktorch.entity.DarkCreeper;
import darktorch.entity.DarkSheep;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Darkness that moves: dark and abyssal mobs, Abaddon, anything wearing dark armour (armour stands too),
 * players holding a dark item and dropped dark items. On the server it is real darkness, the same as a
 * dark block's: it changes mob spawning, crops and undead burning. The client carries its own copy for
 * what you see (DarkTorchClient).
 */
public final class MovingDarkness {
    private MovingDarkness() {}

    /**
     * How many moving sources may re-flood their darkness per server tick (nearest a player first; the rest
     * keep their old place a tick or two and catch up). Each move re-floods up to ~4,000 cells.
     */
    public static final int MOVES_PER_TICK = 16;

    /** A moving source this tick: where it is, how strong, and whether it's abyssal. */
    public record Source(Entity entity, BlockPos at, int strength, boolean abyssal) {}

    /** The darkness a dark item carries in a hand or on the ground, or null if it isn't one. */
    public static BlockState darkItem(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof DarkSource
                && !(bi.getBlock() instanceof MicroSunBlock) ? bi.getBlock().defaultBlockState() : null;
    }

    /** The darkness an entity carries round itself (held items aside), or null if none. */
    public static Source of(Entity e) {
        int strength;
        boolean abyssal;
        if (e instanceof Abaddon boss) {
            if (boss.isDeadOrDying()) return null;
            abyssal = boss.phase() == Abaddon.ECLIPSE;
            strength = abyssal ? 15 : 12;
        } else if (e instanceof AbyssalSheep || e instanceof AbyssalCreeper) {
            strength = 15;
            abyssal = true;
        } else if (e instanceof DarkSheep || e instanceof DarkCreeper) {
            strength = 14;
            abyssal = false;
        } else if (e instanceof ItemEntity item) {
            BlockState s = darkItem(item.getItem());
            if (s == null) return null;
            strength = Absorption.of(s);
            abyssal = false;
        } else if (e instanceof LivingEntity living) {
            strength = DarkArmor.strength(living);
            abyssal = strength > 0 && DarkArmor.anyAbyssal(living);
        } else {
            return null;
        }
        if (strength <= 0) return null;
        return new Source(e, BlockPos.containing(e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ()), strength, abyssal);
    }

    /** The darkness a player's held dark items carry (held, even an abyssal item only drinks light), or null. */
    public static Source held(Player player) {
        int strength = 0;
        for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
            BlockState s = darkItem(stack);
            if (s != null) strength = Math.max(strength, Absorption.of(s));
        }
        // A corrupted singularity darkens round you from anywhere in your inventory.
        if (strength < DarkCube.MAX_STRENGTH) {
            var corrupted = ModBlocks.CORRUPTED_SINGULARITY.get().asItem();
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(corrupted)) {
                    strength = DarkCube.MAX_STRENGTH;
                    break;
                }
            }
        }
        if (strength <= 0 || DarkArmor.strength(player) >= strength) return null;
        Vec3 eye = player.getEyePosition();
        return new Source(player, BlockPos.containing(eye.x, eye.y - 0.4, eye.z), strength, false);
    }

    /** Carries every moving source in a server level into its darkness field (before the field's tick). */
    public static void serverTick(ServerLevel level, DarknessField field) {
        List<Source> found = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            Source s = e instanceof Player p ? held(p) : null;
            if (s == null) s = of(e);
            if (s != null) found.add(s);
        }
        IntOpenHashSet keep = new IntOpenHashSet();
        if (!found.isEmpty()) {
            List<? extends Player> players = level.players();
            if (found.size() > 1 && !players.isEmpty()) {
                // Nearest a player first, worked out once per source. A source the budget has held back
                // counts as nearer for each tick it has waited, so a busy crowd can't starve the rest.
                double[] key = new double[found.size()];
                Integer[] order = new Integer[found.size()];
                for (int i = 0; i < key.length; i++) {
                    Source s = found.get(i);
                    int waited = field.carryWaited(s.entity().getId());
                    key[i] = nearestPlayer(players, s.entity()) / (1.0 + waited * waited);
                    order[i] = i;
                }
                java.util.Arrays.sort(order, Comparator.comparingDouble(i -> key[i]));
                List<Source> sorted = new ArrayList<>(found.size());
                for (Integer i : order) sorted.add(found.get(i));
                found = sorted;
            }
            field.carryBudget(MOVES_PER_TICK);
            for (Source s : found) {
                keep.add(s.entity().getId());
                field.carry(s.entity().getId(), s.at().getX(), s.at().getY(), s.at().getZ(), s.strength(), s.abyssal());
            }
        }
        field.keepCarried(keep);
    }

    private static double nearestPlayer(List<? extends Player> players, Entity e) {
        double best = Double.MAX_VALUE;
        for (Player p : players) best = Math.min(best, p.distanceToSqr(e));
        return best;
    }
}
