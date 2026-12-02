package io.github.alexlacy.darktorch.endgame;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Abaddon's gifts: a couple of seconds after it breaks apart, a chest holding all its loot appears at the Sanctum in a
 * burst of light, with a soft triumphant chime. The chest sits in the first open space at or above the Sanctum, on top
 * of whatever is in the way. If the loot outgrows one chest it becomes a double chest, and anything left after that
 * (or everything, if there is no room at all) spills out as items.
 */
public final class AbaddonGifts {
    /** How long after the death throes end the chest appears, in ticks. */
    public static final int DELAY_TICKS = 40;
    /** The triumph chime's volume and pitch: soft, and a little bright. */
    public static final float SOUND_VOLUME = 0.6f, SOUND_PITCH = 1.15f;

    private record Pending(ServerLevel level, BlockPos sanctum, List<ItemStack> loot, long at) {}

    private static final List<Pending> PENDING = new ArrayList<>();

    private AbaddonGifts() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener(AbaddonGifts::tick);
        gameBus.addListener(AbaddonGifts::stopping);
    }

    /** Leaves the loot to appear at the Sanctum after {@link #DELAY_TICKS}. */
    public static void schedule(ServerLevel level, BlockPos sanctum, List<ItemStack> loot) {
        PENDING.add(new Pending(level, sanctum.immutable(), loot, level.getGameTime() + DELAY_TICKS));
    }

    private static void tick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        PENDING.removeIf(p -> {
            if (p.level.getGameTime() < p.at) return false;
            deliver(p.level, p.sanctum, p.loot);
            return true;
        });
    }

    /** A server shutting down in the two-second gap still hands the loot over, not loses it. */
    private static void stopping(ServerStoppingEvent event) {
        for (Pending p : PENDING) deliver(p.level, p.sanctum, p.loot);
        PENDING.clear();
    }

    /** Places the chest (or two) and fills it now. Returns where the chest went, or null if the loot spilled instead. */
    public static BlockPos deliver(ServerLevel level, BlockPos sanctum, List<ItemStack> loot) {
        List<ItemStack> left = new ArrayList<>(loot);
        BlockPos at = openSpot(level, sanctum);
        if (at != null) {
            Direction toSecond = null;
            if (left.size() > 27) {
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(at.relative(d)).canBeReplaced()) { toSecond = d; break; }
                }
            }
            BlockPos second = toSecond == null ? null : at.relative(toSecond);
            BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
            if (second != null) {
                // A double chest: both halves face the same way, and a LEFT half's partner is on its facing's clockwise side.
                Direction facing = toSecond.getCounterClockWise();
                level.setBlockAndUpdate(at, chest.setValue(ChestBlock.FACING, facing).setValue(ChestBlock.TYPE, ChestType.LEFT));
                level.setBlockAndUpdate(second, chest.setValue(ChestBlock.FACING, facing).setValue(ChestBlock.TYPE, ChestType.RIGHT));
            } else {
                level.setBlockAndUpdate(at, chest);
            }
            fill(level, at, left);
            if (second != null) fill(level, second, left);
        }
        Vec3 c = Vec3.atCenterOf(at != null ? at : sanctum);
        for (ItemStack stack : left) {
            ItemEntity item = new ItemEntity(level, c.x, c.y + 0.5, c.z, stack);
            item.setExtendedLifetime();
            item.setGlowingTag(true);
            level.addFreshEntity(item);
        }
        // A burst of light and a soft chime as it arrives.
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 0.5, c.z, 80, 0.2, 0.2, 0.2, 0.25);
        level.sendParticles(ParticleTypes.GLOW, c.x, c.y + 0.5, c.z, 30, 0.6, 0.6, 0.6, 0.05);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y + 0.8, c.z, 40, 0.3, 0.3, 0.3, 0.35);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, SOUND_VOLUME, SOUND_PITCH);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, SOUND_VOLUME, 1.4f);
        return at;
    }

    /** The first space at or above the Sanctum that can take a block, so the chest sits on top of whatever is there. */
    static BlockPos openSpot(ServerLevel level, BlockPos sanctum) {
        BlockPos.MutableBlockPos p = sanctum.mutable();
        for (; p.getY() < level.getMaxY(); p.move(Direction.UP)) {
            if (level.getBlockState(p).canBeReplaced()) return p.immutable();
        }
        return null;
    }

    private static void fill(ServerLevel level, BlockPos pos, List<ItemStack> left) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) return;
        for (int slot = 0; slot < chest.getContainerSize() && !left.isEmpty(); slot++) chest.setItem(slot, left.remove(0));
        chest.setChanged();
    }
}
