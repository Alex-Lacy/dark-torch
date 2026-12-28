package darktorch.abyss;

import darktorch.ModConfigs;
import darktorch.relic.Relics;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Thaumiel in Keter: now and then a second line of footprints comes along beside yours, made by nothing. It keeps step, takes one more when you stop,
 * and after a while turns aside. It waits for whoever follows, comes back for whoever doesn't, ends at the edge of an island and goes on from the next, and it ends at a chest nobody has
 * opened. Its feet are bare, which yours never are. Whoever makes it is kind, and isn't the Watcher, which walks behind and never beside: so whoever has
 * the Hollow Crown is let alone.
 */
public final class SecondTrail {
    private SecondTrail() {}

    /** A step, how far to the side it keeps, and how many steps it goes along with you before it turns. */
    private static final double STEP = 1.25, ASIDE = 2;
    private static final int BESIDE = 22;
    /** It goes no further ahead than this, starts on the next island when you're this near to where it goes on, and is given up on when you're this far off for so long. */
    private static final double AHEAD = 9, ACROSS = 34, LOST = 110;
    private static final int GIVEN_UP = 2400;
    /** While it's still on the island where it met you, it comes back for you from this far off, so many times. */
    private static final double UNSEEN = 17;
    private static final int BACK = 5;
    /** How far off the chest may be, and how far over a gap it looks for ground. */
    private static final double NEAR = 70, FAR = 230, GAP = 130;

    private static final class Trail {
        /** Where its foot last came down, and where it's going, in the world's own coordinates. */
        Vec3 at, to;
        Vec3 last;
        int steps, lost, wait, back;
        boolean left, over, gap, gone;
        BlockPos chest;
    }

    private static final Map<UUID, Trail> TRAILS = new HashMap<>();

    static void clear() {
        TRAILS.clear();
    }

    /** Called every tick for everyone in Keter. */
    static void tick(ServerLevel level, AbyssMap map, ServerPlayer p) {
        Trail t = TRAILS.get(p.getUUID());
        if (t == null) {
            if ((level.getGameTime() + p.getId()) % 20 != 0 || p.isCreative() || !p.onGround() || Relics.carries(p, Relics.HOLLOW_CROWN.get())) return;
            double hours = ModConfigs.KETER_TRAIL_HOURS.getAsDouble();
            // Only somebody who's walking in ash is ever joined, which is about half of anyone's time here.
            if (hours <= 0 || p.getDeltaMovement().horizontalDistance() < 0.05 && p.getKnownMovement().horizontalDistance() < 0.05 || !ash(level, p.blockPosition())) return;
            if (level.getRandom().nextDouble() * hours * 1800 < 1) start(level, map, p);
            return;
        }
        if (Relics.carries(p, Relics.HOLLOW_CROWN.get()) || (t.lost = p.position().distanceTo(t.at) > LOST ? t.lost + 1 : 0) > GIVEN_UP) {
            TRAILS.remove(p.getUUID());
            return;
        }
        if (t.wait-- > 0) return;
        if (t.steps < BESIDE) beside(level, p, t);
        else onward(level, map, p, t);
    }

    /** Begins one beside someone, if there's somewhere for it to go. */
    public static boolean start(ServerLevel level, AbyssMap map, ServerPlayer p) {
        AbyssMap.Island to = goal(map, p);
        if (to == null) return false;
        Trail t = new Trail();
        t.left = level.getRandom().nextBoolean();
        t.last = p.position();
        t.at = p.position();
        t.to = new Vec3(to.x() + Slabs.realX(AbyssMap.KETER, 0), to.y(), to.z() + Slabs.realZ(AbyssMap.KETER, 0));
        TRAILS.put(p.getUUID(), t);
        return true;
    }

    private static AbyssMap.@Nullable Island goal(AbyssMap map, ServerPlayer p) {
        Vec3 v = Slabs.virtual(p.position());
        var all = map.islands(AbyssMap.KETER, v.x - FAR, v.z - FAR, v.x + FAR, v.z + FAR, v.y - 70, v.y + 30).stream().filter(i -> {
            double d = AbyssMap.hypot(i.x() - v.x, i.z() - v.z);
            return i.kind() == AbyssMap.Kind.ISLET && !i.form().odd() && i.r() > 9 && d > NEAR && d < FAR;
        }).toList();
        return all.isEmpty() ? null : all.get(p.getRandom().nextInt(all.size()));
    }

    /** It keeps to one side of you and goes when you go. */
    private static void beside(ServerLevel level, ServerPlayer p, Trail t) {
        Vec3 went = p.position().subtract(t.last).multiply(1, 0, 1);
        if (went.length() < STEP) {
            // When you stop, it takes one more.
            if (went.length() > 0.2 && p.getKnownMovement().horizontalDistance() < 0.01) {
                print(level, p, t.at.add(went.normalize().scale(STEP)), t);
                t.last = p.position();
            }
            return;
        }
        Vec3 way = went.normalize(), side = new Vec3(-way.z, 0, way.x).scale(t.left ? -ASIDE : ASIDE);
        t.last = p.position();
        t.steps++;
        print(level, p, p.position().add(side), t);
        // It turns aside in front of whoever it's with, where they'll see it go.
        if (t.steps == BESIDE) for (int k = 1; k <= 2; k++) {
            Vec3 ahead = p.position().add(way.scale(STEP * (k + 1))).add(side.scale(1 - k * 0.5));
            if (ground(level, BlockPos.containing(ahead)) != null) print(level, p, ahead, t);
        }
    }

    /** Off on its own, as fast as somebody follows. */
    private static void onward(ServerLevel level, AbyssMap map, ServerPlayer p, Trail t) {
        double far = p.position().subtract(t.at).horizontalDistance();
        if (t.chest == null && t.to.subtract(t.at).horizontalDistance() < 60) t.chest = lay(level, t);
        if (t.over) {
            if (far < 3) TRAILS.remove(p.getUUID());
            return;
        }
        if (!t.gone && t.back < BACK && far > UNSEEN) {
            // Nobody came. It catches up, and tries again a little later.
            t.back++;
            t.steps = BESIDE / 2;
            t.last = t.at = p.position();
            return;
        }
        if (far > (t.gap ? ACROSS : AHEAD)) return;
        t.gap = false;
        Vec3 to = t.chest != null ? Vec3.atCenterOf(t.chest) : t.to, way = to.subtract(t.at).multiply(1, 0, 1);
        if (way.length() < 2.2) {
            // Come in under the brink the chest stands on: the last few are up beside it.
            if (Math.abs(to.y - t.at.y) > 2.5) for (int k = 4; k > 0; k--) {
                Vec3 dir = way.length() < 0.1 ? new Vec3(1, 0, 0) : way.normalize();
                t.at = to.subtract(dir.scale(k * STEP));
                print(level, p, t.at.add(dir.scale(0.1)), t);
            }
            t.over = true;
            return;
        }
        // It wanders a little, as anyone does.
        double sway = Math.sin(++t.steps * 0.37) * 0.35;
        Vec3 dir = way.normalize(), next = t.at.add(dir.yRot((float) sway).scale(STEP));
        t.wait = 5;
        if (!print(level, p, next, t)) over(map, t, dir);
    }

    /** At an edge: it goes on from the first ground there is that way, or from wherever it was going. */
    private static void over(AbyssMap map, Trail t, Vec3 dir) {
        t.gap = t.gone = true;
        double rx = Slabs.realX(AbyssMap.KETER, 0), rz = Slabs.realZ(AbyssMap.KETER, 0), all = t.to.subtract(t.at).horizontalDistance();
        for (double d = 3; d < Math.min(GAP, all); d += 1.5) {
            Vec3 v = t.at.add(dir.scale(d)).subtract(rx, 0, rz);
            for (AbyssMap.Island i : map.islands(AbyssMap.KETER, v.x, v.z, v.x, v.z, v.y - 45, v.y + 25)) {
                int[] land = AbyssMap.column(i, v.x, v.z), in = AbyssMap.column(i, v.x + dir.x * 2, v.z + dir.z * 2);
                if (land == null || in == null || Math.abs(land[0] - t.at.y) < 3 && d < 5) continue;
                t.at = new Vec3(v.x + dir.x * 2 + rx, in[0] + 1, v.z + dir.z * 2 + rz);
                return;
            }
        }
        t.at = t.to.subtract(dir.scale(6)).add(0, 1, 0);
    }

    /** One print, or false where there's no ground for one. */
    private static boolean print(ServerLevel level, ServerPlayer p, Vec3 at, Trail t) {
        BlockPos on = ground(level, BlockPos.containing(at));
        if (on == null) return false;
        // Beside you it keeps your heading, and alone it has its own.
        Vec3 from = t.steps <= BESIDE ? at.subtract(p.getKnownMovement()) : t.at;
        t.at = new Vec3(at.x, on.getY() + 1, at.z);
        BlockState s = level.getBlockState(on);
        BlockPos in = on;
        if (!(s.getBlock() instanceof PaleAshBlock)) {
            // On bare stone it leaves a little ash behind it.
            if (!s.isFaceSturdy(level, on, Direction.UP) || !level.getBlockState(on.above()).isAir()) return true;
            in = on.above();
            s = AbyssBlocks.PALE_ASH.get().defaultBlockState().setValue(PaleAshBlock.LAYERS, 1);
        }
        level.setBlock(in, PaleAshBlock.printed(s, PaleAshBlock.Print.BARE, at.x - from.x, at.z - from.z), Block.UPDATE_CLIENTS);
        level.playSound(null, in, SoundEvents.POWDER_SNOW_STEP, SoundSource.AMBIENT, 0.25f, 0.8f);
        return true;
    }

    /** The top of the ground near a place, if there's any that somebody could step to. */
    static @Nullable BlockPos ground(ServerLevel level, BlockPos near) {
        if (!level.isLoaded(near)) return null;
        for (int y = 4; y >= -7; y--) {
            BlockPos b = near.above(y);
            BlockState s = level.getBlockState(b);
            if (!s.isAir() && (s.getBlock() instanceof PaleAshBlock || s.isFaceSturdy(level, b, Direction.UP)) && clear(level, b.above()) && clear(level, b.above(2))) return b;
        }
        return null;
    }

    private static boolean clear(ServerLevel level, BlockPos b) {
        return level.getBlockState(b).getCollisionShape(level, b).isEmpty();
    }

    private static boolean ash(ServerLevel level, BlockPos feet) {
        return level.getBlockState(feet).getBlock() instanceof PaleAshBlock || level.getBlockState(feet.below()).getBlock() instanceof PaleAshBlock;
    }

    /** Sets the chest down where it's going, as soon as that's there to set it on. */
    private static @Nullable BlockPos lay(ServerLevel level, Trail t) {
        BlockPos mid = BlockPos.containing(t.to);
        if (!level.isLoaded(mid)) return null;
        for (int k = 0; k < 80; k++) {
            double a = k * 2.4, r = Math.sqrt(k) * 0.8;
            BlockPos on = ground(level, mid.offset((int) Math.round(Math.cos(a) * r), 3, (int) Math.round(Math.sin(a) * r)));
            if (on == null) continue;
            BlockState s = level.getBlockState(on);
            BlockPos at = s.getBlock() instanceof PaleAshBlock && s.getValue(PaleAshBlock.LAYERS) < 8 ? on : on.above();
            if (!level.getBlockState(at).isAir() && at != on) continue;
            Vec3 from = t.at.subtract(Vec3.atCenterOf(at));
            level.setBlock(at, AbyssBlocks.chest(AbyssMap.KETER).setValue(ChestBlock.FACING, Direction.getApproximateNearest(from.x, 0, from.z)), Block.UPDATE_ALL);
            if (level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity c)
                c.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, darktorch.DarkTorchMod.id("chests/keter_trail")), level.getRandom().nextLong());
            return at;
        }
        return null;
    }

    /** For looking at it: begins one, or takes you to its last print and lets it turn aside. */
    static int look(ServerLevel level, ServerPlayer p) {
        Trail t = TRAILS.get(p.getUUID());
        if (t == null) return start(level, AbyssLight.map(level), p) ? 1 : 0;
        t.steps = Math.max(t.steps, BESIDE);
        p.teleportTo(t.at.x, t.at.y + 0.5, t.at.z);
        p.sendSystemMessage(net.minecraft.network.chat.Component.literal((t.over ? "Ended. " : "") + (t.chest == null ? "%.0f to go".formatted(t.to.subtract(t.at).horizontalDistance()) : "%.0f from the chest at %s".formatted(Vec3.atCenterOf(t.chest).distanceTo(t.at), t.chest.toShortString()))));
        return 2;
    }
}
