package darktorch.alchemy;

import darktorch.compat.Claims;
import java.util.function.Supplier;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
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
        boolean water = state.is(Blocks.WATER_CAULDRON);
        if (!water && !(state.is(Blocks.CAULDRON) && stack.is(Items.POTION) && stack.has(Alchemy.BREW)) || Heat.under(level, pos) == Heat.NONE) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (water && !forThePot(stack)) {
            // The game's own use for it on a cauldron of water, if it has one just now. If not, the click ends here all the same: nothing is placed, eaten or poured.
            ItemStack used = stack.copy();
            InteractionResult done = CauldronInteractions.WATER.get(stack).interact(state, level, pos, who, event.getHand(), stack);
            if (done.consumesAction()) {
                event.setCancellationResult(done);
                if (who instanceof ServerPlayer p) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(p, pos, used);
                return;
            }
        }
        if (who instanceof ServerPlayer p) use(p, event.getHand(), pos);
    }

    /** Whether the pot has the say before the game does: anything with a virtue, blood, gunpowder and a finished draught, which it refuses where a click would drink it. */
    private static boolean forThePot(ItemStack stack) {
        return Ingredients.of(stack) != null || PotBlockEntity.returnable(stack) || stack.is(Alchemy.PHIAL.get()) || stack.is(Items.GUNPOWDER);
    }

    /** One click, decided here. */
    static void use(ServerPlayer p, InteractionHand hand, BlockPos pos) {
        ServerLevel level = p.level();
        ItemStack stack = p.getItemInHand(hand);
        if (!may(p, pos)) {
            refuse(level, pos, stack);
            return;
        }
        if (level.getBlockState(pos).is(Blocks.CAULDRON) || PotBlockEntity.returnable(stack) && at(level, pos) != null) {
            if (pour(p, pos, stack)) p.setItemInHand(hand, ItemUtils.createFilledResult(stack, p, new ItemStack(Items.GLASS_BOTTLE), false));
            else refuse(level, pos, stack);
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
                if (pot.takesArrows()) clink(level, pos);
                else refuse(level, pos, stack);
                return;
            }
            stack.consume(n, p);
            if (!p.getInventory().add(tipped)) p.drop(tipped, false, net.minecraft.util.Prediction.SERVER_ONLY);
        } else {
            int took = offer(p, pos, stack);
            if (took == 0) refuse(level, pos, stack);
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

    /** Nothing goes in, and it tells why: a flat blip and a little splash; a lower note and water over the rim when it's full; or a sigh and a puff of steam when it's too late. */
    private static void refuse(ServerLevel level, BlockPos pos, ItemStack stack) {
        PotBlockEntity pot = at(level, pos);
        double x = pos.getX() + 0.5, y = pos.getY() + 1, z = pos.getZ() + 0.5;
        switch (pot == null ? PotBlockEntity.Refusal.USELESS : pot.refusal(stack)) {
            case USELESS -> {
                play(level, pos, PotSounds.POP, 1f, 0.5f);
                play(level, pos, PotSounds.SPITS, 0.5f, 0.6f);
                level.sendParticles(ParticleTypes.SPLASH, x, y, z, 6, 0.15, 0, 0.15, 0.05);
            }
            case FULL -> {
                play(level, pos, PotSounds.FULL, 0.7f, 0.5f);
                level.sendParticles(ParticleTypes.SPLASH, x, y + 0.03, z, 20, 0.3, 0, 0.3, 0.1);
            }
            case PAST -> {
                play(level, pos, PotSounds.PAST, 1f, 0.7f);
                level.sendParticles(Alchemy.STEAM.get(), x, y + 0.05, z, 8, 0.18, 0.03, 0.18, 0);
            }
        }
    }

    private static void play(ServerLevel level, BlockPos pos, Supplier<SoundEvent> sound, float volume, float pitch) {
        level.playSound(null, pos, sound.get(), SoundSource.BLOCKS, volume, pitch);
    }

    /** Nothing comes out yet: the glass clinks, and a wisp goes up. */
    private static void clink(ServerLevel level, BlockPos pos) {
        play(level, pos, PotSounds.UNREADY, 0.8f, 1.6f);
        level.sendParticles(Alchemy.STEAM.get(), pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 2, 0.15, 0.03, 0.15, 0);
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
        if (took == 0) refuse(level, pos, stack);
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
