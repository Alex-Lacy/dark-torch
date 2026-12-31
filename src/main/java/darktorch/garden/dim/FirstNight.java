package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.block.DarkSource;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The first-night meeting (the Dark Room spec, section 13): at the edge of a torch's or a campfire's light a Dim leans
 * in, waves, and once ever for each player coughs up two Darkness Matter. After that, until they have a Dim of their
 * own, it shows them where one could live whenever they hold a dark light or Dusk Glass.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class FirstNight {
    /** Whether it gives anything. The only thing a Dim ever produces, and so the owner's to decide. */
    static final boolean GIFT = true;
    /** Enough for a dark torch and eight Dusk Glass. */
    static final int GIVES = 2;

    private static final int LOOK_EVERY = 20;
    /** How far a light is looked for, how far away it may be before the Dim gives up, and how near a hole it shows. */
    private static final int LIGHT = 8, GONE = 28, HOLE = 8;
    /** Eyes, then all of it and a wave, then the cough, in ticks from the first. */
    static final int STEPS_IN = 60, COUGHS = 120, DROPS = 130;
    private static final int PATS_EVERY = 60, WAITS = 100;

    private final Dim dim;
    private final long began;
    private boolean stepped, coughed, given;
    private long held, patted;
    private @Nullable BlockPos hole;

    private FirstNight(Dim dim, boolean given) {
        this.dim = dim;
        // One that comes again has nothing more to give.
        this.given = stepped = coughed = given;
        began = dim.level().getGameTime();
        held = began;
    }

    Dim dim() { return dim; }

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        // The tests' players stand about at night too; the ones for this call it themselves.
        if (event.getServer().getTickCount() % LOOK_EVERY != 0 || event.getServer() instanceof GameTestServer) return;
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) tick(p, p.level().isDarkOutside());
    }

    static void tick(ServerPlayer p, boolean night) {
        ServerLevel level = p.level();
        Roost roost = Roost.of(level.getServer());
        FirstNight m = roost.meetings.get(p.getUUID());
        Household h = roost.known(p.getUUID());
        if (m != null) {
            if (!m.goesOn(p, level, h, night)) roost.meetings.remove(p.getUUID());
            return;
        }
        if (h != null && (h.size() > 0 || !roost.nooksOf(p.getUUID()).isEmpty()) || p.isSpectator() || !p.isAlive() || level.dimension() != Level.OVERWORLD) return;
        if (h != null && h.gifted) {
            BlockPos hole = holds(p) ? hole(level, p.blockPosition()) : null;
            BlockPos at = hole == null ? null : beside(level, hole);
            if (at != null) comes(p, level, roost, at, true);
        } else if (night) {
            BlockPos at = edge(level, p);
            if (at != null) comes(p, level, roost, at, false);
        }
    }

    private static void comes(ServerPlayer p, ServerLevel level, Roost roost, BlockPos at, boolean known) {
        Dim d = Lantern.loose(level, at, Lantern.toward(at, p.position()));
        d.kind(Kind.STUB);
        d.eyesOnly(true);
        d.lookAtPlayer();
        level.addFreshEntity(d);
        if (known) Nooks.later(level, Arrivals.EYES_TICKS, () -> d.eyesOnly(false));
        roost.meetings.put(p.getUUID(), new FirstNight(d, known));
    }

    /** What it does next. False once it has gone. */
    private boolean goesOn(ServerPlayer p, ServerLevel level, @Nullable Household h, boolean night) {
        if (dim.isRemoved() || dim.level() != level || !p.isAlive()) {
            dim.discard();
            return false;
        }
        long now = level.getGameTime(), age = now - began;
        // Somebody of their own has come, and this one was only showing the way.
        if (h != null && (h.size() > 0 || !Roost.of(level.getServer()).nooksOf(p.getUUID()).isEmpty())) {
            dim.discard();
            return false;
        }
        if (dim.distanceTo(p) > GONE) return leaves(level);
        if (!stepped) {
            if (age < STEPS_IN) return true;
            stepped = true;
            dim.eyesOnly(false);
            dim.lookAtPlayer();
            // A step further into the light.
            BlockPos to = dim.to();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos q = dim.to().relative(d);
                if (Lantern.stands(level, q) && q.distToCenterSqr(p.position()) > 4 && level.getBrightness(LightLayer.BLOCK, q) > level.getBrightness(LightLayer.BLOCK, to)) to = q;
            }
            if (!to.equals(dim.to())) dim.hop(to, 9);
            Nooks.later(level, 12, () -> dim.act(Dim.WAVE, 0));
            return true;
        }
        if (!given) {
            if (!coughed) {
                if (age < COUGHS) return true;
                coughed = true;
                dim.act(Dim.COUGH, 0);
                return true;
            }
            given = true;
            held = now;
            gives(p, level);
            return true;
        }
        if (!holds(p)) {
            hole = null;
            // By day, or left alone with it a while, it goes back to the dark.
            return now - held < (night && age < 2400 ? 2400 : WAITS) || leaves(level);
        }
        held = now;
        if (hole == null || !isHole(level, hole)) {
            hole = hole(level, p.blockPosition());
            // Something has been put where it was sitting.
            if (hole == null) return level.getBlockState(dim.to()).isAir() || leaves(level);
            Direction out = open(level, hole);
            if (out != null) dim.front(out);
            dim.hop(hole, 20);
            patted = now;
            return true;
        }
        if (now - patted >= PATS_EVERY || dim.act() != Dim.PAT_FLOOR && !dim.hopping()) {
            patted = now;
            dim.lookAtPlayer();
            dim.act(Dim.PAT_FLOOR, 0);
        }
        return true;
    }

    /** Written down before the things fall, so nothing can make it happen twice. */
    private void gives(ServerPlayer p, ServerLevel level) {
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(p.getUUID());
        if (h.gifted) return;
        h.gifted = true;
        roost.setDirty();
        if (!GIFT) return;
        Vec3 at = dim.position().add(0, 0.4, 0), way = p.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.18);
        ItemEntity e = new ItemEntity(level, at.x, at.y, at.z, new ItemStack(ModBlocks.DARKNESS_MATTER.get(), GIVES), way.x, 0.2, way.z);
        // Theirs, whoever else is by the fire.
        e.setTarget(p.getUUID());
        e.setUnlimitedLifetime();
        level.addFreshEntity(e);
    }

    private boolean leaves(ServerLevel level) {
        dim.lookAtPlayer();
        dim.act(Dim.WAVE, 0);
        Nooks.later(level, 24, dim::discard);
        return false;
    }

    @SubscribeEvent
    static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level) ends(level, event.getEntity().getUUID());
    }

    static void ends(ServerLevel level, UUID player) {
        FirstNight m = Roost.of(level.getServer()).meetings.remove(player);
        if (m != null) m.dim.discard();
    }

    // ---- Places ----

    static boolean holds(ServerPlayer p) {
        for (ItemStack s : List.of(p.getMainHandItem(), p.getOffhandItem()))
            if (s.is(DimGarden.DUSK_GLASS_ITEM.get()) || s.getItem() instanceof BlockItem b && b.getBlock() instanceof DarkSource) return true;
        return false;
    }

    private static boolean lights(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.CAMPFIRE) && s.getValue(CampfireBlock.LIT);
    }

    /** Somewhere before the player where the light of a torch or a campfire near them is nearly gone, or null. */
    static @Nullable BlockPos edge(ServerLevel level, ServerPlayer p) {
        BlockPos me = p.blockPosition();
        boolean lit = false;
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-LIGHT, -3, -LIGHT), me.offset(LIGHT, 4, LIGHT))) {
            if (!level.isLoaded(q) || !lights(level.getBlockState(q))) continue;
            lit = true;
            break;
        }
        if (!lit) return null;
        Vec3 look = p.getLookAngle();
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-12, -3, -12), me.offset(12, 3, 12))) {
            double far = Math.sqrt(q.distToCenterSqr(p.position()));
            if (far < 4 || far > 12) continue;
            int light = level.isLoaded(q) ? level.getBrightness(LightLayer.BLOCK, q) : 0;
            if (light < 3 || light > 9 || !Lantern.stands(level, q)) continue;
            Vec3 to = Vec3.atBottomCenterOf(q).subtract(p.position()).normalize();
            double cost = Math.abs(light - 6) + far * 0.3 - 6 * (to.x * look.x + to.z * look.z);
            if (cost < least) {
                least = cost;
                best = q.immutable();
            }
        }
        return best;
    }

    /** The nearest low hole in a wall: a cell with everything but its glass. */
    static @Nullable BlockPos hole(ServerLevel level, BlockPos near) {
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(near.offset(-HOLE, -2, -HOLE), near.offset(HOLE, 3, HOLE)))
            if (level.isLoaded(q) && isHole(level, q) && (best == null || q.distSqr(near) < best.distSqr(near))) best = q.immutable();
        return best;
    }

    private static boolean isHole(ServerLevel level, BlockPos q) {
        return level.getBlockState(q).isAir() && Nook.wall(level.getBlockState(q.below())) && Nook.wall(level.getBlockState(q.above())) && open(level, q) != null;
    }

    /** The one side of a hole that isn't a wall, with a wall behind; null if there isn't exactly one such side with the rest shut (or more of the same hole). */
    private static @Nullable Direction open(ServerLevel level, BlockPos q) {
        Direction out = null;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = level.getBlockState(q.relative(d));
            if (Nook.wall(s) || !Nook.wall(level.getBlockState(q.relative(d.getOpposite())))) continue;
            if (deep(level, q, d) == 0) continue;
            if (out != null) return null;
            out = d;
        }
        return out;
    }

    /** How many blocks out from a hole the room begins on one side, 1 or 2; 0 if that side is only more of the same hole. */
    private static int deep(ServerLevel level, BlockPos q, Direction d) {
        for (int i = 1; i <= 2; i++) {
            BlockPos at = q.relative(d, i);
            if (Nook.wall(level.getBlockState(at))) return 0;
            if (!Nook.wall(level.getBlockState(at.above())) || !Nook.wall(level.getBlockState(at.below()))) return i;
        }
        return 0;
    }

    /** The floor before a hole, or the hole itself. */
    private static BlockPos beside(ServerLevel level, BlockPos hole) {
        Direction out = open(level, hole);
        if (out == null) return hole;
        BlockPos before = hole.relative(out, deep(level, hole, out));
        for (int down = 0; down <= 2; down++) if (Lantern.stands(level, before.below(down))) return before.below(down);
        return hole;
    }
}
