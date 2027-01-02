package darktorch.alchemy;

import darktorch.compat.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.Nullable;

/** What a player's hand does to a pot, or to a cauldron over a fire, and what becomes of things they throw in. */
public final class Pots {
    private Pots() {}

    /** The most arrows one dose does. */
    public static final int ARROWS = 8;

    /** The same right as opening somebody's chest. */
    private static boolean may(ServerPlayer p, BlockPos pos) {
        return p.level().mayInteract(p, pos) && Claims.mayTake(p.level(), pos, p.getUUID());
    }

    private static @Nullable PotBlockEntity at(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PotBlockEntity pot ? pot : null;
    }

    // ---- The hand ----

    /** A cauldron that isn't a pot yet. A sneaking player keeps the game's own way with it. */
    static void onCauldron(PlayerInteractEvent.RightClickBlock event) {
        Player who = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || who.isSecondaryUseActive() || who.isSpectator()) return;
        BlockState state = level.getBlockState(pos);
        boolean mine = state.is(Blocks.WATER_CAULDRON) ? forThePot(stack) : state.is(Blocks.CAULDRON) && stack.is(Items.POTION) && stack.has(Alchemy.BREW);
        if (!mine || Heat.under(level, pos) == Heat.NONE) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (who instanceof ServerPlayer p) use(p, event.getHand(), pos);
    }

    /** Whether a click with this is meant for the pot: anything with a virtue, blood, gunpowder, a finished draught (refused, where a click would drink it), and whatever the game has no use for there itself. */
    private static boolean forThePot(ItemStack stack) {
        if (Ingredients.of(stack) != null || PotBlockEntity.returnable(stack) || stack.is(Alchemy.PHIAL.get()) || stack.is(Items.GUNPOWDER)) return true;
        return !(stack.getItem() instanceof BlockItem) && !stack.isDamageableItem() && !stack.is(Items.GLASS_BOTTLE) && !stack.is(Items.ARROW) && CauldronInteractions.WATER.get(stack) == CauldronInteraction.DEFAULT;
    }

    /** One click, decided here. */
    static void use(ServerPlayer p, InteractionHand hand, BlockPos pos) {
        ServerLevel level = p.level();
        if (!may(p, pos)) return;
        ItemStack stack = p.getItemInHand(hand);
        if (level.getBlockState(pos).is(Blocks.CAULDRON) || PotBlockEntity.returnable(stack) && at(level, pos) != null) {
            if (pour(p, pos, stack)) p.setItemInHand(hand, ItemUtils.createFilledResult(stack, p, new ItemStack(Items.GLASS_BOTTLE), false));
            else blip(level, pos);
            return;
        }
        PotBlockEntity pot = at(level, pos);
        if (pot != null && stack.is(Items.GLASS_BOTTLE)) {
            ItemStack dose = pot.bottle(p);
            if (dose.isEmpty()) clink(level, pos);
            else p.setItemInHand(hand, ItemUtils.createFilledResult(stack, p, dose, false));
        } else if (pot != null && stack.is(Items.ARROW)) {
            int n = Math.min(ARROWS, stack.getCount());
            ItemStack tipped = pot.dip(p, n);
            if (tipped.isEmpty()) {
                clink(level, pos);
                return;
            }
            stack.consume(n, p);
            if (!p.getInventory().add(tipped)) p.drop(tipped, false, net.minecraft.util.Prediction.SERVER_ONLY);
        } else {
            int took = offer(p, pos, stack);
            if (took == 0) blip(level, pos);
            else stack.consume(took, p);
        }
    }

    private static boolean pour(ServerPlayer p, BlockPos pos, ItemStack draught) {
        ServerLevel level = p.level();
        if (!PotBlockEntity.returnable(draught) || Heat.under(level, pos) == Heat.NONE) return false;
        boolean fresh = level.getBlockState(pos).is(Blocks.CAULDRON);
        if (fresh) level.setBlockAndUpdate(pos, Alchemy.POT.get().defaultBlockState());
        PotBlockEntity pot = at(level, pos);
        return pot != null && pot.pour(p, draught, fresh);
    }

    /** Puts some of a stack in, making a pot of a water cauldron if it has to. Returns how many went in. */
    public static int offer(ServerPlayer p, BlockPos pos, ItemStack stack) {
        ServerLevel level = p.level();
        BlockState state = level.getBlockState(pos);
        if (Heat.under(level, pos) == Heat.NONE) return 0;
        if (state.is(Blocks.WATER_CAULDRON)) level.setBlockAndUpdate(pos, Alchemy.POT.get().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, state.getValue(LayeredCauldronBlock.LEVEL)));
        PotBlockEntity pot = at(level, pos);
        if (pot == null) return 0;
        int took = pot.offer(p, stack);
        pot.settle();
        return took;
    }

    /** Nothing goes in: a flat blip, and a little splash. */
    private static void blip(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 1f, 0.5f);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.5f, 0.6f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 6, 0.15, 0, 0.15, 0.05);
    }

    /** Nothing comes out: the bottle clinks. */
    private static void clink(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8f, 1.6f);
    }

    // ---- What's thrown in ----

    /** Only what a player threw counts: what a dropper or a dying creature let fall has nobody's name on it. One measure goes in, and the rest comes back out. */
    static void thrown(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity e) || !(e.level() instanceof ServerLevel level) || (e.tickCount & 1) != 0 || e.isRemoved()) return;
        BlockPos pos = e.blockPosition();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) && !state.is(Alchemy.POT.get()) || e.getY() > pos.getY() + 0.95) return;
        if (!(e.getOwner() instanceof ServerPlayer p) || Heat.under(level, pos) == Heat.NONE || !may(p, pos)) return;
        ItemStack stack = e.getItem().copy();
        int took = offer(p, pos, stack);
        if (took == 0) blip(level, pos);
        stack.shrink(took);
        if (stack.isEmpty()) e.discard();
        else {
            e.setItem(stack);
            e.setPos(pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5);
            fling(e, pos);
        }
    }

    /** Up, and over the side. */
    static void fling(ItemEntity e, BlockPos pos) {
        double a = e.level().getRandom().nextDouble() * Math.PI * 2;
        e.setDeltaMovement(Math.cos(a) * 0.16, 0.25, Math.sin(a) * 0.16);
        e.syncVelocity = true;
        e.setDefaultPickUpDelay();
    }
}
