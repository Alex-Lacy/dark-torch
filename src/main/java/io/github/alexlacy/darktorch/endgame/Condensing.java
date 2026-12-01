package io.github.alexlacy.darktorch.endgame;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Feeding the Essence Condenser. Each right-click with a stack puts in one ingredient of a condensing
 * recipe: the recipes still possible are those whose ingredients cover everything fed so far, and the
 * first of them (by id) that wants the held item takes its count from the stack. Once one of them has
 * every ingredient in, it condenses.
 */
public final class Condensing {
    private Condensing() {}

    static List<CondensingRecipe> recipes(ServerLevel level) {
        List<RecipeHolder<CondensingRecipe>> all = new ArrayList<>(level.getServer().getRecipeManager().recipeMap().byType(CondensingRecipe.TYPE.get()));
        all.sort(Comparator.comparing(h -> h.id().toString()));
        List<CondensingRecipe> out = new ArrayList<>();
        for (var h : all) out.add(h.value());
        return out;
    }

    /** Which ingredient of the recipe each fed stack fills (-1 if one doesn't fit), or null if the recipe can't take what was fed. */
    static int[] assign(CondensingRecipe r, List<ItemStack> fed) {
        int[] at = new int[fed.size()];
        boolean[] used = new boolean[r.ingredients().size()];
        for (int i = 0; i < fed.size(); i++) {
            at[i] = -1;
            for (int k = 0; k < used.length; k++) {
                var p = r.ingredients().get(k);
                if (!used[k] && p.ingredient().test(fed.get(i)) && fed.get(i).getCount() == p.count()) { used[k] = true; at[i] = k; break; }
            }
            if (at[i] < 0) return null;
        }
        return at;
    }

    static boolean[] filled(CondensingRecipe r, List<ItemStack> fed) {
        boolean[] f = new boolean[r.ingredients().size()];
        int[] at = assign(r, fed);
        if (at != null) for (int k : at) f[k] = true;
        return f;
    }

    public static void feed(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack, Player player) {
        if (!(level.getBlockEntity(pos) instanceof CondenserBlockEntity be)) return;
        List<CondensingRecipe> possible = new ArrayList<>();
        for (CondensingRecipe r : recipes(level)) if (assign(r, be.fed()) != null) possible.add(r);
        CondensingRecipe chosen = null;
        int part = -1;
        for (CondensingRecipe r : possible) {
            boolean[] f = filled(r, be.fed());
            for (int k = 0; k < f.length && part < 0; k++)
                if (!f[k] && r.ingredients().get(k).ingredient().test(stack)) part = k;
            if (part >= 0) { chosen = r; break; }
        }
        if (chosen == null) {
            if (!possible.isEmpty()) player.sendOverlayMessage(status(possible.getFirst(), be.fed()));
            return;
        }
        int need = chosen.ingredients().get(part).count();
        if (stack.getCount() < need && !player.getAbilities().instabuild) {
            player.sendOverlayMessage(Component.translatable("message.darktorch.condenser_needs", need, stack.getHoverName()));
            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.6f, 1.4f);
            return;
        }
        be.add(stack.copyWithCount(need));
        if (!player.getAbilities().instabuild) stack.shrink(need);
        boolean[] f = filled(chosen, be.fed());
        int in = 0;
        for (boolean b : f) if (b) in++;
        double x = pos.getX() + 0.5, y = pos.getY() + 1.1, z = pos.getZ() + 0.5;
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0f, 0.8f + 0.6f * in / f.length);
        level.sendParticles(ParticleTypes.ENCHANT, x, y, z, 40, 0.5, 0.5, 0.5, 1.0);
        if (in < f.length) {
            level.setBlockAndUpdate(pos, state.setValue(CondenserBlock.CHARGE, Math.min(3, Math.max(1, Math.round(3f * in / f.length)))));
            player.sendOverlayMessage(status(chosen, be.fed()));
            return;
        }
        // All in: it condenses with a flash, a chime and a shower of light, and spits the result up.
        be.clear();
        level.setBlockAndUpdate(pos, state.setValue(CondenserBlock.CHARGE, 0));
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 1.2f);
        level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 0.6f);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.3, z, 80, 0.1, 0.1, 0.1, 0.35);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 0.3, z, 60, 0.3, 0.3, 0.3, 0.6);
        ItemEntity out = new ItemEntity(level, x, y + 0.2, z, chosen.result().create());
        out.setDeltaMovement(0, 0.35, 0);
        out.setGlowingTag(true);
        level.addFreshEntity(out);
    }

    /** "World Essence ✔ 64   Grove Essence ✘ 16   ..." for a recipe and what's been fed. */
    static Component status(CondensingRecipe r, List<ItemStack> fed) {
        boolean[] f = filled(r, fed);
        MutableComponent line = Component.empty();
        for (int k = 0; k < f.length; k++) {
            var p = r.ingredients().get(k);
            if (k > 0) line.append("   ");
            var item = p.ingredient().items().findFirst();
            line.append(item.isPresent() ? new ItemStack(item.get()).getHoverName() : Component.literal("?"));
            line.append(Component.literal(f[k] ? " ✔ " : " ✘ ").withStyle(f[k] ? ChatFormatting.GREEN : ChatFormatting.RED));
            line.append(String.valueOf(p.count()));
        }
        return line;
    }
}
