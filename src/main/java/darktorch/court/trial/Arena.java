package darktorch.court.trial;

import darktorch.DarkFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * One fight's arena (abyss-gevurah-spec.md 11.2, gevurah-boss-trial.md section 0): round, 44 across, walled and floored in Tribunal Stone, an iron
 * grate 16 blocks over the floor, five gates in the wall, a chopping block in the middle, and perches over three gates. The floor falls by
 * rounds into dark lava lying flush with it; each gate keeps a causeway 3 wide. Built for the fight and wiped after it.
 *
 * <p>Everything here is the arena's own shape, for any level and place: the bosses ask it for the middle, the floor's reach, the roof and the gates.
 */
public final class Arena {
    /** The floor's half-width in rounds 1 to 5. */
    public static final int[] FLOOR = {22, 19, 16, 13, 10};
    public static final int WALL = 24, ROOF = 16, GATES = 5, GATE_HIGH = 4, FALL_WARNING = 60;

    /** Where you stand in the middle: the floor's top. */
    public final BlockPos middle;
    public final ServerLevel level;
    private int floor = FLOOR[0];

    public Arena(ServerLevel level, BlockPos middle) {
        this.level = level;
        this.middle = middle.immutable();
    }

    /** How far out the floor reaches now. */
    public int floor() {
        return floor;
    }

    public int roofY() {
        return middle.getY() + ROOF;
    }

    /** The direction out to gate k, as an angle. Gate 0 faces south. */
    public static double gateAngle(int k) {
        return Math.PI / 2 + k * 2 * Math.PI / GATES;
    }

    /** Where creatures come in at gate k: just inside it, on the floor. */
    public Vec3 gate(int k) {
        double a = gateAngle(k), r = floor - 1.5;
        return Vec3.atBottomCenterOf(middle).add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    /** The perch over gate k (1, 2 and 4 have them), where a blaze waits. */
    public Vec3 perch(int k) {
        double a = gateAngle(k), r = WALL - 2.5;
        return Vec3.atBottomCenterOf(middle).add(Math.cos(a) * r, 6, Math.sin(a) * r);
    }

    static final int[] PERCHES = {1, 2, 4};

    /** Whether a spot is on one of the causeways out to the gates. */
    private static boolean causeway(double dx, double dz) {
        for (int k = 0; k < GATES; k++) {
            double a = gateAngle(k), along = dx * Math.cos(a) + dz * Math.sin(a), across = Math.abs(-dx * Math.sin(a) + dz * Math.cos(a));
            if (along > 0 && across < 1.5) return true;
        }
        return false;
    }

    /** Whether something is inside the arena's walls. */
    public boolean inside(Vec3 at) {
        double dx = at.x - (middle.getX() + 0.5), dz = at.z - (middle.getZ() + 0.5);
        return dx * dx + dz * dz < WALL * WALL && at.y > middle.getY() - 4 && at.y < roofY() + 2;
    }

    public AABB box() {
        return new AABB(middle).inflate(WALL + 2, 0, WALL + 2).expandTowards(0, ROOF + 3, 0).expandTowards(0, -4, 0);
    }

    // ---- Building ----

    private void put(int dx, int dy, int dz, BlockState s) {
        level.setBlock(middle.offset(dx, dy, dz), s, 2);
    }

    /** Builds the whole arena, from nothing. */
    public void build() {
        BlockState stone = TrialBlocks.TRIBUNAL_STONE.get().defaultBlockState(), grate = TrialBlocks.TRIBUNAL_GRATE.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        floor = FLOOR[0];
        for (int dx = -WALL - 1; dx <= WALL + 1; dx++)
            for (int dz = -WALL - 1; dz <= WALL + 1; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d >= WALL + 0.5) continue;
                put(dx, -2, dz, stone);
                put(dx, -1, dz, stone);
                boolean wall = d >= floor;
                for (int dy = 0; dy < ROOF; dy++) put(dx, dy, dz, wall ? stone : air);
                put(dx, ROOF, dz, d < floor + 0.5 ? grate : stone);
            }
        // The gates: 3 wide and 4 high in the wall, shut with grates.
        for (int k = 0; k < GATES; k++) {
            double a = gateAngle(k);
            for (double r = floor; r < WALL + 0.5; r += 0.5)
                for (int side = -1; side <= 1; side++) {
                    int dx = (int) Math.round(Math.cos(a) * r - Math.sin(a) * side), dz = (int) Math.round(Math.sin(a) * r + Math.cos(a) * side);
                    // A grate on the inner face, and the alcove behind it shut by the wall's last block.
                    if (r < WALL - 1) for (int dy = 0; dy < GATE_HIGH; dy++) put(dx, dy, dz, r < floor + 1 ? grate : air);
                }
        }
        for (int k : PERCHES) {
            Vec3 p = perch(k);
            BlockPos at = BlockPos.containing(p.x, p.y - 1, p.z);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setBlock(at.offset(dx, 0, dz), stone, 2);
        }
        put(0, 0, 0, TrialBlocks.CHOPPING_BLOCK.get().defaultBlockState());
    }

    /** Clears everything: blocks and whatever was left in it. */
    public void wipe() {
        for (Entity e : level.getEntities((Entity) null, box(), e -> !(e instanceof Player))) e.discard();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -WALL - 1; dx <= WALL + 1; dx++)
            for (int dz = -WALL - 1; dz <= WALL + 1; dz++)
                for (int dy = -3; dy <= ROOF + 1; dy++) put(dx, dy, dz, air);
    }

    private BlockState lava() {
        return DarkFluids.DARK_LAVA_BLOCK.get().defaultBlockState();
    }

    /** Rumbling and cracks over the ring that is about to fall. */
    public void rumble(int round, int tick) {
        int from = FLOOR[round - 1], to = FLOOR[round - 2];
        if (tick % 10 == 0) level.playSound(null, middle, SoundEvents.BASALT_BREAK, SoundSource.BLOCKS, 2f, 0.5f);
        if (tick % 20 == 0) level.playSound(null, middle, SoundEvents.RAVAGER_STEP, SoundSource.BLOCKS, 2f, 0.4f);
        for (int n = 0; n < 12; n++) {
            double a = level.getRandom().nextDouble() * Math.PI * 2, r = from + level.getRandom().nextDouble() * (to - from);
            level.sendParticles(ParticleTypes.SMOKE, middle.getX() + 0.5 + Math.cos(a) * r, middle.getY() + 0.1, middle.getZ() + 0.5 + Math.sin(a) * r, 1, 0.1, 0, 0.1, 0.01);
        }
    }

    /** The outer 3 blocks drop into dark lava, flush with the floor. */
    public void fall(int round) {
        int from = FLOOR[round - 1], to = FLOOR[round - 2];
        for (int dx = -to; dx <= to; dx++)
            for (int dz = -to; dz <= to; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d < from || d >= to || causeway(dx, dz)) continue;
                put(dx, -1, dz, lava());
            }
        floor = from;
        level.playSound(null, middle, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.5f, 0.5f);
    }

    /** The floor already as it stands at the start of this round, with no rumbling (for a round begun out of order). */
    public void fallTo(int round) {
        for (int r = 2; r <= round; r++) fall(r);
    }

    /** Round 2's two lava channels across the floor. */
    public void channels() {
        for (int side : new int[] {-7, 7})
            for (int dz = -floor; dz <= floor; dz++) {
                if (side * side + dz * dz >= floor * floor) continue;
                put(side, -1, dz, lava());
            }
        level.playSound(null, middle, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 2f, 0.6f);
    }

    /** The gong and the open door, between rounds. */
    public void between(boolean another) {
        if (another) put(3, 0, 0, TrialBlocks.GONG.get().defaultBlockState().setValue(TrialBlocks.GongBlock.AXIS, Direction.Axis.Z).setValue(TrialBlocks.GongBlock.STANDING, true));
        BlockState door = TrialBlocks.DOOR_OUT.get().defaultBlockState();
        put(-3, 0, 0, door);
        put(-3, 1, 0, door.setValue(TrialBlocks.DoorOutBlock.HALF, DoubleBlockHalf.UPPER));
    }

    public void clearBetween() {
        put(3, 0, 0, Blocks.AIR.defaultBlockState());
        put(-3, 0, 0, Blocks.AIR.defaultBlockState());
        put(-3, 1, 0, Blocks.AIR.defaultBlockState());
    }

    /** Where the challenger comes in: on the south side, facing the middle. */
    public Vec3 entry() {
        return Vec3.atBottomCenterOf(middle).add(0, 0, 12);
    }
}
