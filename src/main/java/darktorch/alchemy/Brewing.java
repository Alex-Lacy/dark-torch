package darktorch.alchemy;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Turns a brew into something to hold: the game's own potion, splash potion or tipped arrow, with its effects, colour and name. */
public final class Brewing {
    private Brewing() {}

    public enum Form { DRAUGHT, FLASK, ARROW }

    /** A gift lasts 3 minutes, and 8, 20 and 60 once it has been returned. */
    private static final double[] RETURNED = {1, 8 / 3.0, 20 / 3.0, 20};
    /** Mercy is short on purpose, and a return adds less to it. */
    private static final double[] MERCY_RETURNED = {1, 1.5, 2, 3};
    private static final int GIFT = 3 * 60 * 20, DROSS = 5 * 20, DROSS_GREY = 0x77746E;
    /** An arrow carries a hurt for a quarter of its time. */
    private static final double ON_ARROW = 0.25;
    /** The game drops a splash that would last a second or less, so a thin Lightness gets a little more. */
    private static final int LEAST = 30;
    private static final String[] NUMERALS = {"I", "II", "III"};

    public static ItemStack make(Form form, Brew brew, int count) {
        ItemStack out = new ItemStack(switch (form) {
            case DRAUGHT -> Items.POTION;
            case FLASK -> Items.SPLASH_POTION;
            case ARROW -> Items.TIPPED_ARROW;
        }, count);
        boolean dross = brew.quality() == Brew.Quality.DROSS;
        List<MobEffectInstance> effects = new ArrayList<>();
        if (dross) effects.add(new MobEffectInstance(form == Form.DRAUGHT ? MobEffects.NAUSEA : MobEffects.SLOWNESS, form == Form.ARROW ? (int) (DROSS * ON_ARROW) : DROSS));
        else for (Brew.Part p : brew.parts()) {
            if (form == Form.DRAUGHT) gift(effects, p, brew);
            else hurt(effects, p, brew.quality().lasts, form);
        }
        out.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(dross ? DROSS_GREY : colour(brew)), List.copyOf(effects), Optional.empty()));
        // The game would take an arrow for an eighth of what it says. Ours says what it does.
        if (form == Form.ARROW) out.set(DataComponents.POTION_DURATION_SCALE, 1f);
        out.set(Alchemy.BREW, brew);
        out.set(DataComponents.CUSTOM_NAME, name(form, brew).withStyle(s -> s.withItalic(false)));
        List<Component> lore = new ArrayList<>();
        if (brew.blood().isPresent() && brew.parts().size() > 1) lore.add(line(Component.translatable("brew.darktorch.with", list(brew.parts().stream().filter(p -> p.virtue() != Virtue.SIGHT).toList()))));
        if (!dross && brew.returns() > 0) lore.add(line(Component.translatable("brew.darktorch.returned." + Math.min(3, brew.returns()))));
        switch (brew.quality()) {
            case THIN -> lore.add(line(Component.translatable("brew.darktorch.raw")));
            case COLD -> lore.add(line(Component.translatable("brew.darktorch.cold")));
            case SCORCHED -> lore.add(line(Component.translatable("brew.darktorch.scorched")));
            default -> {}
        }
        if (!brew.maker().isEmpty()) lore.add(line(Component.translatable("brew.darktorch.by", brew.maker())));
        out.set(DataComponents.LORE, new ItemLore(lore));
        return out;
    }

    private static Component line(MutableComponent text) {
        return text.withStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY));
    }

    /**
     * Under each effect that isn't the game's own, a line of what it does. And the game leaves the time off anything of a
     * second or less, so what lasts a second exactly gets its time back.
     */
    static void explain(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.has(Alchemy.BREW)) return;
        List<Component> lines = event.getToolTip();
        float scale = stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1f), rate = event.getContext().tickRate();
        for (MobEffectInstance e : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).customEffects()) {
            List<Component> told = new ArrayList<>();
            PotionContents.addPotionTooltip(List.of(e), told::add, scale, rate);
            int at = lines.indexOf(told.getFirst());
            if (at < 0) continue;
            MobEffect effect = e.getEffect().value();
            if (e.getDuration() == 20 && scale == 1) lines.set(at, Component.translatable("potion.withDuration", PotionContents.getPotionDescription(e.getEffect(), e.getAmplifier()), MobEffectUtil.formatDuration(e, scale, rate)).withStyle(effect.getCategory().getTooltipFormatting()));
            if (e.getEffect().unwrapKey().filter(k -> k.identifier().getNamespace().equals(DarkTorchMod.MODID)).isPresent()) lines.add(at + 1, line(Component.translatable(effect.getDescriptionId() + ".does")));
        }
    }

    // ---- What it does ----

    private static void add(List<MobEffectInstance> out, Holder<MobEffect> effect, double ticks, int amp) {
        out.add(new MobEffectInstance(effect, Math.max(1, (int) Math.round(ticks)), amp));
    }

    private static void gift(List<MobEffectInstance> out, Brew.Part p, Brew brew) {
        double more = brew.quality().lasts * RETURNED[Math.clamp(brew.returns(), 0, 3)], ticks = GIFT * more;
        int n = p.strength();
        switch (p.virtue()) {
            case LIGHTNESS -> {
                add(out, MobEffects.SLOW_FALLING, ticks, 0);
                if (n > 1) add(out, MobEffects.JUMP_BOOST, ticks, n - 2);
            }
            case LIGHT -> add(out, AlchemyEffects.SHINING, ticks, n - 1);
            case DARK -> add(out, AlchemyEffects.UNNOTICED, ticks, n - 1);
            case FIRE -> {
                add(out, MobEffects.FIRE_RESISTANCE, ticks, 0);
                if (n > 1) add(out, AlchemyEffects.LIVE_COALS, ticks, n - 2);
            }
            case MERCY -> add(out, MobEffects.REGENERATION, (n == 3 ? 40 : 20) * 20 * brew.quality().lasts * MERCY_RETURNED[Math.clamp(brew.returns(), 0, 3)], n == 1 ? 0 : 1);
            case HARDNESS -> {
                add(out, MobEffects.RESISTANCE, ticks, n == 3 ? 1 : 0);
                if (n > 1) add(out, AlchemyEffects.STEADFAST, ticks, 0);
            }
            case SIGHT -> {
                if (brew.blood().isPresent()) add(out, AlchemyEffects.SCENT, ticks, n - 1);
                else {
                    add(out, MobEffects.NIGHT_VISION, ticks, 0);
                    if (n > 1) add(out, AlchemyEffects.KEEN_SIGHT, ticks, n - 2);
                }
            }
        }
    }

    /** An arrow keeps the time its target really suffers, so that what it says is so. */
    private static void hurt(List<MobEffectInstance> out, Brew.Part p, double more, Form form) {
        int i = p.strength() - 1;
        if (form == Form.ARROW) more *= ON_ARROW;
        switch (p.virtue()) {
            case LIGHTNESS -> add(out, AlchemyEffects.LIFTED, Math.max(form == Form.FLASK ? LEAST : 1, AlchemyEffects.LIFTS[i] * 20 * more), i);
            case LIGHT -> add(out, AlchemyEffects.DAYLIT, AlchemyEffects.LIGHTS[i] * 20 * more, i);
            case DARK -> add(out, AlchemyEffects.BLINDED, AlchemyEffects.DAZES[i] * 20 * more, i);
            case FIRE -> add(out, AlchemyEffects.ALIGHT, AlchemyEffects.BURNS[i] * 20 * more, i);
            case MERCY -> add(out, AlchemyEffects.MERCY, 1, i);
            case HARDNESS -> add(out, AlchemyEffects.STIFF, AlchemyEffects.STIFFENS[i] * 20 * more, i);
            case SIGHT -> add(out, AlchemyEffects.SEEN, AlchemyEffects.SHOWS[i] * 20 * more, i);
        }
    }

    // ---- What it looks like, and is called ----

    /** Its virtues' colours, by how much of each there is. Blood takes over: half and half with Sight's green is only grey. */
    public static int colour(Brew brew) {
        double r = 0, g = 0, b = 0, n = 0;
        for (Brew.Part p : brew.parts()) {
            int c = p.virtue().colour;
            r += (c >> 16 & 255) * p.strength();
            g += (c >> 8 & 255) * p.strength();
            b += (c & 255) * p.strength();
            n += p.strength();
        }
        int mixed = n == 0 ? 0x3F76E4 : (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        return brew.blood().map(x -> PotBlockEntity.blend(mixed, x.substance().colour, 0.75)).orElse(mixed);
    }

    /**
     * Always what it's in, a draught, a flask or an arrow: "Draught of Fire II", or "Draught: Fire II, Dark I" if it's mixed.
     * Only one with blood goes by its scent alone, and the rest of it is told below.
     */
    static MutableComponent name(Form form, Brew brew) {
        String kind = form.name().toLowerCase(java.util.Locale.ROOT);
        if (brew.quality() == Brew.Quality.DROSS) return Component.translatable("brew.darktorch.dross." + kind);
        MutableComponent name = brew.blood().isPresent() ? Component.translatable("brew.darktorch.scent", brew.blood().get().title(), numeral(brew.strength(Virtue.SIGHT)))
                : Component.translatable("brew.darktorch." + kind + (brew.parts().size() == 1 ? "" : ".mixed"), list(brew.parts()));
        return switch (brew.quality()) {
            case THIN, COLD, SCORCHED -> Component.translatable("brew.darktorch.thin", name);
            case BRIGHT, FIERCE -> Component.translatable("brew.darktorch.bright", name);
            default -> name;
        };
    }

    private static Component numeral(int strength) {
        return Component.literal(NUMERALS[Math.clamp(strength, 1, 3) - 1]);
    }

    /** "Lightness II, Hardness I". */
    private static MutableComponent list(List<Brew.Part> parts) {
        MutableComponent out = Component.empty();
        for (Brew.Part p : parts) {
            if (!out.getSiblings().isEmpty()) out.append(", ");
            out.append(Component.translatable("brew.darktorch.part", p.virtue().title(), numeral(p.strength())));
        }
        return out;
    }
}
