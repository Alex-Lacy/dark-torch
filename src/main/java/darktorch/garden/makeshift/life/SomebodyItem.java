package darktorch.garden.makeshift.life;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.compat.Claims;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.jspecify.annotations.Nullable;

/**
 * A makeshift folded up: two dots in a smudge of soot. Used on a stack of blocks it gets up in up to three of them, used anywhere else it sits
 * there bare, and used in the air it opens the page. It only says who is in it: the world's records say whether that is still so.
 */
public final class SomebodyItem extends Item {
    /** Ticks the dots shake from side to side in the hand, on blocks they couldn't take, before they can be tried again. Nothing else makes them wait, so whoever holds them sees them shake for as long as they do. */
    public static final int SHAKES = 12;
    /** How far up a pile its top is looked for: further than any hand reaches. */
    private static final int TALLEST = 16;

    /** Who is in it, and which picking up it was. */
    public record Who(UUID id, int serial) {
        static final Codec<Who> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("id").forGetter(Who::id), Codec.INT.fieldOf("serial").forGetter(Who::serial)).apply(i, Who::new));
        static final StreamCodec<ByteBuf, Who> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Who::id, ByteBufCodecs.VAR_INT, Who::serial, Who::new);
    }

    public SomebodyItem(Properties p) {
        super(p);
    }

    public static ItemStack of(Record r) {
        ItemStack s = new ItemStack(Life.ITEM.get());
        s.set(Life.WHO.get(), new Who(r.id, r.serial));
        if (r.name != null) s.set(DataComponents.ITEM_NAME, Component.literal(r.name));
        return s;
    }

    private static boolean holds(ItemStack s, Record r) {
        Who w = s.get(Life.WHO.get());
        return w != null && w.id.equals(r.id) && w.serial == r.serial;
    }

    /** Whether a player has the one item that this somebody is in. */
    public static boolean carries(ServerPlayer p, Record r) {
        if (p.getInventory().contains(s -> holds(s, r)) || holds(p.containerMenu.getCarried(), r)) return true;
        for (var slot : p.inventoryMenu.getCraftSlots().getItems()) if (holds(slot, r)) return true;
        return false;
    }

    /** Its place is in the pack: put in a chest it would only come home. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) PageMessage.open(p);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        if (!(c.getPlayer() instanceof ServerPlayer p) || !(c.getLevel() instanceof ServerLevel level)) return c.getPlayer() == null ? InteractionResult.PASS : InteractionResult.SUCCESS;
        ItemStack s = c.getItemInHand();
        Who w = s.get(Life.WHO.get());
        Record r = w == null ? null : Records.get(level, w.id);
        if (r == null || r.serial != w.serial || r.state != Record.POCKETED || !p.getUUID().equals(r.owner)) return shakes(level, p, s);
        Makeshift m = putDown(level, p, r, c.getClickedPos(), c.getClickedFace());
        if (m == null) return shakes(level, p, s);
        Component called = s.get(DataComponents.CUSTOM_NAME);
        if (called != null) {
            r.name = called.getString();
            m.setCustomName(Component.literal(r.name));
            r.changed();
        }
        // Gone from a creative hand too, since it is somebody and there is only one.
        p.setItemInHand(c.getHand(), ItemStack.EMPTY);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static InteractionResult shakes(ServerLevel level, ServerPlayer p, ItemStack s) {
        p.getCooldowns().addCooldown(s, SHAKES);
        level.playSound(null, p.blockPosition(), SoundEvents.WOOL_HIT, SoundSource.PLAYERS, 0.5f, 0.6f);
        return InteractionResult.FAIL;
    }

    /** The dots go on to a stack, or sit where they are put. Null, and nothing has changed, if they can't. */
    public static @Nullable Makeshift putDown(ServerLevel level, ServerPlayer p, Record r, BlockPos on, Direction face) {
        List<BlockPos> stack = new ArrayList<>();
        BlockPos top = top(level, on);
        // Not one that they would have to climb for.
        if (!top.equals(on) && !p.isWithinBlockInteractionRange(top, 1) || Walled.up(level, top)) return null;
        for (BlockPos at = top; stack.size() < 3 && fits(level, at); at = at.below()) stack.add(at);
        for (BlockPos at : stack) if (!mayTake(level, p, at)) return null;
        BlockPos home = stack.isEmpty() ? on.relative(face) : stack.getLast();
        if (stack.isEmpty() && (!Bodies.open(level, home) || !level.mayInteract(p, home))) return null;
        for (int i = 0; i < 3; i++) r.blocks[i] = null;
        // While an item is used on a block, whatever it changes is held back to be asked about as if it had been placed, and put back if that is refused.
        // These are taken and not placed, and that has been asked. Put back, they would stand full size where it wakes, and there would be two of each.
        boolean held = level.captureBlockSnapshots;
        level.captureBlockSnapshots = false;
        try {
            for (int i = 0; i < stack.size(); i++) {
                BlockState b = level.getBlockState(stack.get(i));
                r.wear(Makeshift.HEAD - i, b);
                level.setBlock(stack.get(i), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        } finally {
            level.captureBlockSnapshots = held;
        }
        r.state = stack.isEmpty() ? Record.BARE : Record.AWAKE;
        r.home = GlobalPos.of(level.dimension(), home);
        r.settled = true;
        r.changed();
        Vec3 at = Vec3.atBottomCenterOf(home);
        Makeshift m = Bodies.make(level, r, at, Living.squarely(at, p.position()));
        if (m != null && stack.size() == 3) Living.scene(m, LifeActs.WAKE, LifeActs.WAKE_TICKS, p, null);
        return m;
    }

    /** The top of the pile that a block is part of, which is what its head is made of, whichever of them it is used on. */
    private static BlockPos top(ServerLevel level, BlockPos on) {
        BlockPos top = on;
        if (fits(level, on)) while (top.getY() - on.getY() < TALLEST && fits(level, top.above())) top = top.above();
        return top;
    }

    private static boolean fits(ServerLevel level, BlockPos at) {
        BlockState b = level.getBlockState(at);
        return Family.fits(b) && Family.fits(new ItemStack(b.getBlock()));
    }

    /** Only what the player could break themselves. */
    private static boolean mayTake(ServerLevel level, ServerPlayer p, BlockPos at) {
        BlockState b = level.getBlockState(at);
        return p.mayBuild() && b.getDestroySpeed(level, at) >= 0 && level.mayInteract(p, at) && Claims.mayTake(level, at, p.getUUID())
                && !CommonHooks.fireBlockBreak(level, p.gameMode(), p, at, b).isCanceled();
    }
}
