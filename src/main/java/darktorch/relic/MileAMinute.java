package darktorch.relic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The Mile-a-Minute Seed (relics/build-entries/12-pardes.md, written for Netzach): thrown, a vine erupts where it lands and grows for
 * 20 seconds, up to 24 blocks, toward whatever you are looking at. It climbs, bridges gaps, and wraps any mob it reaches (held 4
 * seconds, not bosses; players 1 second, only where fighting is allowed). Then it dies and leaves dry vine to climb and walk on for
 * 10 minutes. The seed grows back in 5 minutes. The creeping at home (off by default) is not built.
 */
public final class MileAMinute extends RelicItem {
    public MileAMinute(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    public static final int GROWS = 20 * 20, LONGEST = 24, EVERY = GROWS / LONGEST, DRY = 10 * 60 * 20, AGAIN = 5 * 60 * 20;
    public static final int HOLDS = 4 * 20, HOLDS_PLAYERS = 20;
    static final double LOOKS = 64, LANDS = 5;

    @Override
    public InteractionResult use(Level level, Player p, InteractionHand hand) {
        if (!(level instanceof ServerLevel l)) return InteractionResult.SUCCESS;
        if (sow(l, p) == null) return InteractionResult.FAIL;
        p.getCooldowns().addCooldown(p.getItemInHand(hand), AGAIN);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Where it lands: the first block it meets a few blocks ahead, or the ground a few blocks ahead; and where you were looking. */
    public static @Nullable Growth sow(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        var aim = level.clip(new ClipContext(eye, eye.add(look.scale(LOOKS)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 to = aim.getLocation();
        var near = level.clip(new ClipContext(eye, eye.add(look.scale(LANDS)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        BlockPos at = near.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? near.getBlockPos().relative(near.getDirection()) : BlockPos.containing(eye.add(look.multiply(1, 0, 1).normalize().scale(2)).subtract(0, 1.2, 0));
        return start(level, p, at, to);
    }

    public static @Nullable Growth start(ServerLevel level, Player p, BlockPos at, Vec3 to) {
        if (!room(level, p, at)) return null;
        Growth g = new Growth(level, p.getUUID(), to, level.getGameTime() + GROWS);
        g.place(at, p.getDirection().getAxis());
        GROWING.add(g);
        level.playSound(null, at, SoundEvents.CAVE_VINES_PLACE, SoundSource.PLAYERS, 1.4f, 0.6f);
        return g;
    }

    static boolean room(ServerLevel level, Player p, BlockPos at) {
        BlockState s = level.getBlockState(at);
        return (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty()) && level.mayInteract(p, at) && level.isInWorldBounds(at);
    }

    // ---- Growing ----

    public static final class Growth {
        final ServerLevel level;
        final UUID by;
        final Vec3 to;
        final long ends;
        public final List<BlockPos> vine = new ArrayList<>();
        boolean stuck;

        Growth(ServerLevel level, UUID by, Vec3 to, long ends) {
            this.level = level;
            this.by = by;
            this.to = to;
            this.ends = ends;
        }

        /** The stem runs the way the vine is going. */
        void place(BlockPos at, Direction.Axis along) {
            level.setBlock(at, Relics.KUDZU.get().defaultBlockState().setValue(Kudzu.AXIS, along), Block.UPDATE_ALL);
            vine.add(at.immutable());
            // Should the growing be forgotten (a restart), the vine still dies on time.
            level.scheduleTick(at, Relics.KUDZU.get(), GROWS + 20);
            wrap(at);
        }

        /** One block on, toward the mark: straight if it can, up if it's blocked. */
        public boolean grow() {
            if (stuck || vine.size() >= LONGEST) return false;
            BlockPos head = vine.getLast();
            Vec3 d = to.subtract(Vec3.atCenterOf(head));
            if (d.lengthSqr() < 1) {
                stuck = true;
                return false;
            }
            Player p = level.getPlayerByUUID(by);
            List<Direction> ways = new ArrayList<>(List.of(Direction.values()));
            ways.sort(Comparator.comparingDouble(w -> -(w.getStepX() * d.x + w.getStepY() * d.y + w.getStepZ() * d.z)));
            ways.remove(Direction.UP);
            ways.add(1, Direction.UP);
            for (Direction w : ways) {
                if (w.getStepX() * d.x + w.getStepY() * d.y + w.getStepZ() * d.z < 0 && w != Direction.UP) continue;
                BlockPos next = head.relative(w);
                if (vine.contains(next) || p == null || !room(level, p, next)) continue;
                if (vine.size() == 1 && level.getBlockState(head).is(Relics.KUDZU.get())) level.setBlock(head, level.getBlockState(head).setValue(Kudzu.AXIS, w.getAxis()), Block.UPDATE_CLIENTS);
                place(next, w.getAxis());
                return true;
            }
            stuck = true;
            return false;
        }

        /** What it reaches, it holds. */
        void wrap(BlockPos at) {
            Player p = level.getPlayerByUUID(by);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at).inflate(0.6), e -> e.isAlive() && !e.getUUID().equals(by))) {
                if (ClarentItem.great(e) || ClarentItem.huge(e)) continue;
                int t;
                if (e instanceof Player o) {
                    if (!darktorch.abyss.AbyssRules.canHurt(o) || o.isCreative() || o.isSpectator()) continue;
                    t = HOLDS_PLAYERS;
                } else t = HOLDS;
                if (p != null && !level.mayInteract(p, e.blockPosition())) continue;
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, 9, false, false, true));
                e.setDeltaMovement(Vec3.ZERO);
                e.needsSync = true;
            }
        }

        /** Its 20 seconds are up: it dies where it stands, and goes in 10 minutes. */
        public void dies() {
            for (BlockPos b : vine) {
                BlockState s = level.getBlockState(b);
                if (!s.is(Relics.KUDZU.get())) continue;
                level.setBlock(b, s.setValue(Kudzu.DRY, true), Block.UPDATE_CLIENTS);
                // The tick it was given as it grew comes first, and a block holds only one: left in, it would take the dry vine away in a second.
                level.getBlockTicks().clearArea(new net.minecraft.world.level.levelgen.structure.BoundingBox(b));
                level.scheduleTick(b, Relics.KUDZU.get(), DRY);
            }
        }
    }

    static final List<Growth> GROWING = new ArrayList<>();

    static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (GROWING.isEmpty()) return;
        for (Iterator<Growth> it = GROWING.iterator(); it.hasNext(); ) {
            Growth g = it.next();
            long now = g.level.getGameTime();
            if (now >= g.ends) {
                g.dies();
                it.remove();
                continue;
            }
            if ((g.ends - now) % EVERY == 0) g.grow();
        }
    }

    /** For the game's own end, while its world can still be written: every vine dries and is scheduled to go, as at a growth's natural end. */
    public static void clear() {
        for (Growth g : GROWING) g.dies();
        GROWING.clear();
    }

    // ---- The vine ----

    /** Live green, or dry straw: either way you can climb it and stand on it. It burns. */
    public static final class Kudzu extends Block {
        public static final BooleanProperty DRY = BooleanProperty.create("dry");
        public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction.Axis> AXIS = net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
        static final VoxelShape TOP = Block.box(0, 14, 0, 16, 16, 16), LOOK = Block.box(1, 0, 1, 15, 16, 15);

        public Kudzu(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(DRY, false).setValue(AXIS, Direction.Axis.X));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(DRY, AXIS);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return LOOK;
        }

        /** Like scaffolding: you stand on top, and climb up through it from below. */
        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return context.isAbove(Shapes.block(), pos, true) && !context.isDescending() ? TOP : Shapes.empty();
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(DRY)) level.removeBlock(pos, false);
            else {
                level.setBlock(pos, state.setValue(DRY, true), UPDATE_CLIENTS);
                level.scheduleTick(pos, this, MileAMinute.DRY);
            }
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return state.getValue(DRY) ? 100 : 60;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return state.getValue(DRY) ? 60 : 30;
        }
    }
}
