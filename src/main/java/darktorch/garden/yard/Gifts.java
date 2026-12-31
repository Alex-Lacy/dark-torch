package darktorch.garden.yard;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
    static final int OFFERS = 160, REACHES = 16, FEELS = 30, MIMES = 32;

    /** What of the Abyss is a part to her. */
    private static final Map<String, Part> ABYSS = Map.ofEntries(Map.entry("pale_ash", Part.ASH_CAP), Map.entry("splintered_crownwood", Part.BROKEN_TOY), Map.entry("star_twig", Part.STAR_WREATH), Map.entry("star_speck", Part.GLIMMER_BEETLE),
            Map.entry("nightstone", Part.SKIPPING_STONE), Map.entry("pale_fish", Part.RAVEN), Map.entry("stripped_ebonwood_log", Part.GREY_APPLE), Map.entry("veilbark", Part.SMALL_SERPENT), Map.entry("rain_reeds", Part.RAIN_HAT), Map.entry("blue_lotus", Part.FROG),
            Map.entry("cinders", Part.TONGS), Map.entry("gilt_marble", Part.GILT_CIRCLET), Map.entry("gilded_tiles", Part.HAND_MIRROR), Map.entry("dead_vine", Part.SKIPPING_VINE), Map.entry("dead_rose", Part.BEE), Map.entry("shelfmark", Part.PAPER_HAT),
            Map.entry("hallwood_bark", Part.PAPER_BIRD), Map.entry("violet_rock", Part.SHELL_HAT), Map.entry("moon_salt", Part.MOON_BALL), Map.entry("lamp_fungus", Part.MINERS_CANDLE), Map.entry("black_earth", Part.CLOD));
    /** And its wood, which is no part but leans her that way. */
    private static final Map<String, Integer> WOODS = Map.of("crownwood", 1, "starwood", 1, "ebonwood", -1, "mercywood", 1, "emberwood", -1, "heartwood", 1, "laurelwood", 1, "hallwood", 1, "tidewood", -1, "olive", -1);

    private static String abyss(ItemStack item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item.getItem());
        return id.getNamespace().equals(DarkTorchMod.MODID) ? id.getPath() : "";
    }

    /** What an item is to a child, or null if it's no part of hers. */
    public static @Nullable Part part(ItemStack item) {
        if (item.isEmpty()) return null;
        if (item.is(Yard.HOOP)) return Part.HOOP;
        if (item.is(Yard.HORNS)) return Part.HORNS;
        if (item.is(ItemTags.BOATS) || item.is(ItemTags.CHEST_BOATS)) return Part.BOAT;
        if (item.is(Items.BELL)) return Part.BELL;
        if (item.is(Items.BUCKET)) return Part.BUCKET;
        if (item.is(ItemTags.LEAVES) || item.is(ItemTags.SAPLINGS)) return Part.LEAF_HAT;
        if (item.is(Items.FLOWER_POT)) return Part.POT;
        if (item.is(ModBlocks.DARK_WOOL.asItem())) return Part.SCARF;
        if (item.is(Items.CARVED_PUMPKIN) || item.is(ItemTags.SKULLS)) return Part.MASK;
        if (item.is(Items.NAUTILUS_SHELL)) return Part.SNAIL;
        return item.is(Items.FEATHER) ? Part.FEATHER : ABYSS.get(abyss(item));
    }

    /** Which way a log or planks from one of the floors leans her, or 0 if it's nothing to her. */
    static int offering(ItemStack item) {
        String id = abyss(item);
        if (id.isEmpty() || ABYSS.containsKey(id)) return 0;
        boolean wood = item.is(ItemTags.LOGS) || item.is(ItemTags.PLANKS) || id.startsWith("stripped_") && id.endsWith("_log");
        if (wood) for (Map.Entry<String, Integer> w : WOODS.entrySet()) if (id.contains(w.getKey())) return w.getValue();
        return 0;
    }

    /** The trick a part is for, as it's called in her record, or null if there's none yet. */
    static @Nullable String trick(Part part) {
        if (part == Part.HOOP) return Tricks.HOOP;
        if (part == Part.HORNS) return "butt";
        for (Activities.Entry e : Activities.ALL) if (e.suits() == part) for (Map.Entry<String, Activities.Activity> p : Plays.ALL.entrySet()) if (p.getValue() == e.what()) return p.getKey();
        return null;
    }

    static InteractionResult says(ServerPlayer to, String what, Object... with) {
        to.sendOverlayMessage(Component.translatable("message.darktorch.garden_yard." + what, with));
        return InteractionResult.CONSUME;
    }

    static Component name(@Nullable Part part) {
        return Component.translatable("garden_yard.darktorch.part." + (part == null ? "none" : part.id()));
    }

    /** The first use of it shows her with it on, what it's for and what it costs her, and a second of the same while she's still showing it gives it to her. */
    static void offered(ServerLevel level, ServerPlayer from, YardChild c, Life l, Part part, ItemStack item) {
        if (c.previewing() != part) {
            c.previews(part, OFFERS);
            c.startsSoon(List.of(Steps.doing(Acts.REACH, REACHES, from.position()), Steps.doing(part.shows(), MIMES, from.position()), Steps.doing(part.cost.act, MIMES, from.position())));
            says(from, "again", name(part), Component.translatable("garden_yard.darktorch.cost." + part.cost.id()));
            return;
        }
        item.consume(1, from);
        given(level, c, l, part, 1);
    }

    /** The same for a floor's wood. */
    static void offered(ServerLevel level, ServerPlayer from, YardChild c, Life l, int leans, ItemStack item) {
        if (c.previewLeans() != leans) {
            c.previews(leans, OFFERS);
            c.startsSoon(List.of(Steps.doing(Acts.REACH, REACHES, from.position()), Steps.doing(Acts.FEEL, FEELS, from.position())));
            says(from, leans > 0 ? "again_lighter" : "again_heavier");
            return;
        }
        item.consume(1, from);
        l.offered(leans);
        after(level, c, l);
        c.startsSoon(List.of(Steps.doing(Acts.FEEL, FEELS, null)));
    }

    /** She has it from now on. The first of anything teaches her what it's for. */
    static void given(ServerLevel level, @Nullable YardChild c, Life l, Part part, int times) {
        for (int i = 0; i < times; i++) l.given(part);
        String trick = trick(part);
        if (trick != null) l.tricks.add(trick);
        after(level, c, l);
        if (c != null) c.startsSoon(List.of(Steps.doing(Acts.FEEL, FEELS, null), Steps.then(() -> c.tries(level, part))));
    }

    /** The notch is cut, and she bends. */
    private static void after(ServerLevel level, @Nullable YardChild c, Life l) {
        Lives lives = Lives.of(level.getServer());
        lives.setDirty();
        if (l.freed && l.where == Life.Where.HOME) {
            ServerLevel at = level.getServer().getLevel(l.home.dimension());
            if (at != null && at.isLoaded(l.home.pos())) {
                lives.plinth(at, l);
                at.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Yard.PLINTH.get().defaultBlockState()), l.home.at().x + 0.4 * l.faces.getStepX(), l.home.at().y + 0.3, l.home.at().z + 0.4 * l.faces.getStepZ(), 5, 0.1, 0.05, 0.1, 0.01);
            }
        }
        if (c == null) return;
        c.previews(null, 0);
        c.dress(l);
        c.playSound(SoundEvents.STONE_HIT, 0.7f, 1.3f);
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
