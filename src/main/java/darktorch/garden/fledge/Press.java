package darktorch.garden.fledge;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What one press of use asks for, where birds are. It is decided on the screen of whoever pressed, by what's there to be seen; none of this needs a screen, so it can be tested. */
public final class Press {
    /** A bird is looked at from this far (blocks), and the server allows this much more for what moved meanwhile. */
    public static final double REACH = 8;
    static final double SLACK = 2;
    /** It is small: this much round it still counts (blocks). */
    private static final double ROUND_IT = 0.15;
    /** A press this long after the bird has gone by is still for the bird, and opens no door behind it (ticks). */
    public static final int AFTER = 8;

    /** Whether the button has been let up since the last press. However long it's held, it presses once. */
    private boolean held;

    /** True for the first time it's heard of since it was let up. */
    public boolean fresh() {
        boolean fresh = !held;
        held = true;
        return fresh;
    }

    public void up() {
        held = false;
    }

    /** What's under the crosshair within a hand's reach: nothing; a block that a use does nothing to; one that answers a use, as everybody knows, or as they may not; one of the loft's; or somebody. */
    public enum On { NOTHING, PLAIN, USED, ODD, LOFT, SOMEBODY }

    /** The bird under the crosshair: none, one that would answer, a chick that would, or one that's busy. */
    public enum Looks { NONE, FLIER, CHICK, BUSY }

    /** How far along the bird is that comes to their fist: there is none, its wings aren't open yet, they are, or it has only just gone by. */
    public enum Comes { NONE, EARLY, OPEN, LATE }

    /**
     * @param low they crouch
     * @param empty their main hand is
     * @param idle what's in it does nothing to a block
     * @param onFist a flier is on it
     * @param rides a flier is on their back
     * @param called there's a perched flier in front of them, though not under the crosshair
     */
    public record Seen(boolean low, boolean empty, boolean idle, boolean onFist, boolean rides, boolean called, On on, Looks looks, Comes comes) {}

    /** What the press is for: the game itself, and nothing else; that, but the rider is asked for too, or they're told why it isn't; nothing at all; or something of the birds'. */
    public enum Asks {
        GAME(false), GAME_AND_LET_GO(false), GAME_AND_TOLD(false), NOTHING(true), LIFT(true), BIRD(true), LET_GO(true), CALL(true);

        /** The game doesn't get to see it. */
        public final boolean ours;

        Asks(boolean ours) {
            this.ours = ours;
        }
    }

    public static Asks asks(Seen s) {
        boolean open = s.on == On.NOTHING || s.on == On.PLAIN;
        // It can't land on a full hand, and says so.
        if (!s.empty) return s.low && s.rides && (s.on == On.NOTHING || s.on == On.PLAIN && s.idle) ? Asks.GAME_AND_LET_GO : Asks.GAME;
        // A bird with its wings open comes before everything.
        if (s.comes == Comes.OPEN) return Asks.LIFT;
        if (s.low) {
            if (s.looks == Looks.FLIER) return Asks.BIRD;
            if (s.on == On.LOFT) return Asks.GAME;
            if (s.onFist || s.rides && open) return Asks.LET_GO;
            return s.rides && (s.on == On.ODD || s.on == On.SOMEBODY) ? Asks.GAME_AND_TOLD : Asks.GAME;
        }
        if (s.looks == Looks.CHICK) return Asks.BIRD;
        if (s.on == On.LOFT) return Asks.GAME;
        if (s.comes != Comes.NONE) return Asks.LIFT;
        if (s.looks == Looks.FLIER) return Asks.BIRD;
        if (s.onFist) return Asks.CALL;
        // The one they look at can't come, and no other comes for it.
        if (s.looks == Looks.BUSY) return Asks.NOTHING;
        return s.on == On.NOTHING && s.called ? Asks.CALL : Asks.GAME;
    }

    // ---- Blocks ----

    /** The kinds of block that say what a use of them does, and the kinds of item that say what they do to a block. */
    private static final ClassValue<Boolean> ANSWERS = says(BlockBehaviour.class, "useWithoutItem", "useItemOn"), DOES = says(Item.class, "useOn");

    private static ClassValue<Boolean> says(Class<?> base, String... names) {
        return new ClassValue<>() {
            @Override
            protected Boolean computeValue(Class<?> type) {
                for (Class<?> c = type; c != null && c != base; c = c.getSuperclass()) for (var m : c.getDeclaredMethods()) if (List.of(names).contains(m.getName())) return true;
                return false;
            }
        };
    }

    public static boolean idle(Item item) {
        return !DOES.get(item.getClass());
    }

    /** What a block would do if it was used, going by what kind of block it is. */
    public static On on(Level level, BlockPos pos, BlockState state) {
        var block = state.getBlock();
        if (block instanceof LoftBlock) return On.LOFT;
        if (state.getMenuProvider(level, pos) != null || block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock || block instanceof BedBlock
                || block instanceof ButtonBlock || block instanceof LeverBlock) return On.USED;
        return ANSWERS.get(block.getClass()) ? On.ODD : On.PLAIN;
    }

    // ---- Birds ----

    private static @Nullable Vec3 hits(FledgeBird b, Vec3 eye, Vec3 end, double round) {
        var box = b.getBoundingBox().inflate(round);
        return box.contains(eye) ? eye : box.clip(eye, end).orElse(null);
    }

    /** The bird somebody looks at, or null. None is seen through a wall, nor through what is {@code nearer} than it. */
    public static @Nullable FledgeBird looksAt(Player p, Collection<FledgeBird> birds, Predicate<FledgeBird> but, double nearer) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(REACH));
        HitResult wall = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double most = Math.min(nearer, wall.getType() == HitResult.Type.MISS ? REACH : wall.getLocation().distanceTo(eye));
        FledgeBird best = null;
        // First the one it's right on. Only if it's on none does it do to be close to one, or a bird would take the press for its neighbour.
        for (double round : new double[] {0, ROUND_IT}) {
            for (FledgeBird b : birds) {
                if (b.isRemoved() || but.test(b)) continue;
                Vec3 at = hits(b, eye, end, round);
                if (at == null || at.distanceTo(eye) > most) continue;
                most = at.distanceTo(eye);
                best = b;
            }
            if (best != null) break;
        }
        return best;
    }

    /** Whether somebody is near enough to a bird, and has nothing solid between them. */
    static boolean sees(Player p, FledgeBird b, double slack) {
        Vec3 eye = p.getEyePosition();
        if (b.level() != p.level() || b.getBoundingBox().distanceToSqr(eye) > (REACH + slack) * (REACH + slack)) return false;
        // Or one side of it, that shows past a corner.
        Vec3 middle = b.getBoundingBox().getCenter(), to = middle.subtract(eye), side = new Vec3(-to.z, 0, to.x).normalize().scale(b.getBbWidth() * SIDES), up = new Vec3(0, b.getBbHeight() * SIDES, 0);
        for (Vec3 at : new Vec3[] {b.getEyePosition(), middle, b.position().add(0, b.getBbHeight(), 0), middle.add(side), middle.subtract(side), middle.add(side).add(up), middle.subtract(side).add(up)})
            if (p.level().clip(new ClipContext(eye, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) return true;
        return false;
    }

    /** This much of its size to either side of its middle there is still something of it. */
    private static final double SIDES = 0.45;

    /** How far along an approach is that a screen shows so many ticks into. */
    public static Comes comes(int seen, int opens, int closes) {
        return seen < opens ? Comes.EARLY : seen < closes ? Comes.OPEN : seen <= closes + AFTER ? Comes.LATE : Comes.NONE;
    }
}
