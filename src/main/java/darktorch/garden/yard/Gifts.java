package darktorch.garden.yard;

import darktorch.ModBlocks;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Giving a child something to wear, which takes two uses: she tries it on, and then she has it. Whatever she's been given she keeps, and changes at her plinth. */
public final class Gifts {
    private Gifts() {}

    /** Ticks she holds a thing up for, and reaches and feels for. */
    static final int OFFERS = 160, REACHES = 16, FEELS = 30;

    /** What an item is to a child, or null if it's nothing to her. */
    public static @Nullable Part part(ItemStack item) {
        if (item.is(Yard.HOOP)) return Part.HOOP;
        if (item.is(Yard.HORNS)) return Part.HORNS;
        if (item.is(ItemTags.BOATS) || item.is(ItemTags.CHEST_BOATS)) return Part.BOAT;
        if (item.is(Items.BELL)) return Part.BELL;
        if (item.is(Items.BUCKET)) return Part.BUCKET;
        if (item.is(ItemTags.LEAVES)) return Part.LEAF_HAT;
        if (item.is(Items.FLOWER_POT)) return Part.POT;
        if (item.is(ModBlocks.DARK_WOOL.asItem())) return Part.SCARF;
        if (item.is(Items.CARVED_PUMPKIN) || item.is(ItemTags.SKULLS)) return Part.MASK;
        if (item.is(Items.NAUTILUS_SHELL)) return Part.SNAIL;
        return item.is(Items.FEATHER) ? Part.FEATHER : null;
    }

    static InteractionResult says(ServerPlayer to, String what, Object... with) {
        to.sendOverlayMessage(Component.translatable("message.darktorch.garden_yard." + what, with));
        return InteractionResult.CONSUME;
    }

    static Component name(@Nullable Part part) {
        return Component.translatable("garden_yard.darktorch.part." + (part == null ? "none" : part.id()));
    }

    /** The first use of it shows her with it on, and a second of the same while she's still showing it gives it to her. */
    static void offered(ServerLevel level, ServerPlayer from, YardChild c, Life l, Part part, ItemStack item) {
        if (c.previewing() != part) {
            c.previews(part, OFFERS);
            c.startsSoon(List.of(Steps.doing(Acts.REACH, REACHES, from.position())));
            says(from, "again", name(part));
            return;
        }
        item.consume(1, from);
        given(level, c, l, part, 1);
    }

    /** She has it: she feels what's new, and goes to try it. */
    static void given(ServerLevel level, @Nullable YardChild c, Life l, Part part, int times) {
        Lives lives = Lives.of(level.getServer());
        for (int i = 0; i < times; i++) l.given(part);
        lives.setDirty();
        if (l.freed && l.where == Life.Where.HOME) {
            ServerLevel at = level.getServer().getLevel(l.home.dimension());
            if (at != null && at.isLoaded(l.home.pos())) lives.plinth(at, l);
        }
        if (c == null) return;
        c.previews(null, 0);
        c.dress(l);
        c.playSound(SoundEvents.STONE_HIT, 0.7f, 1.3f);
        c.startsSoon(List.of(Steps.doing(Acts.FEEL, FEELS, null), Steps.then(() -> c.tries(level, part))));
    }

    /** The next of what she has for a place, or nothing there, and round again. */
    static void changes(Lives lives, ServerPlayer owner, Life l, Part.Place at) {
        // Where there's nothing to change, it's the next place that has something.
        Part.Place place = at;
        for (int i = 0; i < Part.Place.values().length && l.kept(place).isEmpty(); i++) place = Part.Place.values()[(at.ordinal() + i) % Part.Place.values().length];
        List<Part> has = l.kept(place);
        if (has.isEmpty()) {
            says(owner, "nothing_kept");
            return;
        }
        int next = has.indexOf(l.worn(place)) + 1;
        Part now = next < has.size() ? has.get(next) : null;
        if (now == null) l.on.remove(place);
        else l.on.put(place, now);
        lives.setDirty();
        YardChild c = lives.body(l);
        if (c != null) c.dress(l);
        says(owner, "wears_" + place.name().toLowerCase(java.util.Locale.ROOT), name(now));
    }
}
