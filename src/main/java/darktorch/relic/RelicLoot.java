package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/**
 * The relic loot model (abyss-relics.md 32.2 and 32.5), PROVISIONAL: AL will review the rates. Every number that decides how
 * often a relic comes out of a chest is in the two tables below, so retuning is an edit here and nowhere else.
 *
 * <p>Each relic chest on a floor rolls once for each grade, with that floor's chance for that grade. A roll that hits picks
 * evenly among the relics of that grade whose first floor is this floor or one above it, leaving out uniques that are
 * already out in the world. If none is left the roll gives nothing. In the loot tables the roll is a pool with one entry
 * carrying the {@code darktorch:relic_roll} function, which names the floor and the grade.
 *
 * <p>Boss signature drops are not here: they stay in their own loot tables (section 33). Stackable consumables (Star Charts,
 * Grey Owl's Pinions, the Balm) are not here either; they keep their own chest weights.
 */
public final class RelicLoot {
    private RelicLoot() {}

    /** The floors the model covers, from the top down. A relic can be found on its first floor and every floor below. */
    public enum Floor { CHOKMAH, BINAH, DAAT, CHESED, GEVURAH }

    /**
     * Chance per chest, by floor (rows, top down) and grade (Assiah, Yetzirah, Briah, Atziluth). From 1 / (target hours x
     * relic chests met an hour), with targets of 2, 6, 13 and 33 hours (section 32.5, after Binah's spacing of 25 December).
     */
    static final double[][] CHANCE = {
            {0.12, 0.040, 0.019, 0.007},   // Chokmah, about 4.1 chests an hour
            {0.10, 0.057, 0.027, 0.010},   // Binah, 2.9 measured after its spacing; Assiah kept at 10% for the Veil and Scarab from mobs and bones
            {0.10, 0.033, 0.015, 0.006},   // Da'at, 5.0
            {0.09, 0.029, 0.013, 0.005},   // Chesed, 5.7
            {0.04, 0.014, 0.006, 0.0025},  // Gevurah, 12.2
    };

    /** A relic that chests may give: its grade, the first floor it can be found on, and whether only one exists at a time. */
    public record Relic(Supplier<? extends Item> item, Grade grade, Floor from, boolean unique) {
        /** Unique if the table says so or the item itself is, so the two can never disagree. */
        public boolean once() {
            return unique || item.get() instanceof RelicItem r && r.unique;
        }
    }

    /**
     * Which relics chests give. Briah and Atziluth have none yet: the Soot Jar, the Kept Heart and the Lamp are built and have
     * no home, and are left out until their places are ruled (section 33.1). Their rolls give nothing until then.
     */
    public static final List<Relic> RELICS = List.of(
            new Relic(Relics.EMPEDOCLES_SANDAL, Grade.ASSIAH, Floor.CHOKMAH, false),
            // Keter has no relic chests, so the badge's chest pool starts on Chokmah (relics/build-entries/01-keter.md).
            new Relic(Relics.PILGRIMS_BADGE, Grade.ASSIAH, Floor.CHOKMAH, false),
            new Relic(Relics.CESTUS_OF_ERYX, Grade.ASSIAH, Floor.CHOKMAH, false),
            new Relic(Relics.OWLS_EYE, Grade.YETZIRAH, Floor.CHOKMAH, false),
            new Relic(Relics.ARIADNES_THREAD, Grade.ASSIAH, Floor.CHOKMAH, false),
            new Relic(Relics.CAUGHT_STAR, Grade.YETZIRAH, Floor.CHOKMAH, true),
            new Relic(Relics.MAZZAROTH_ASTROLABE, Grade.YETZIRAH, Floor.CHOKMAH, true),
            // To move to the Greater Ophan when its signature drop is ruled (section 33).
            new Relic(Relics.GRAEAES_EYE, Grade.YETZIRAH, Floor.CHOKMAH, true),
            new Relic(Relics.MOURNERS_VEIL, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.ALBATROSS, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.GOLIATHS_GREAVES, Grade.YETZIRAH, Floor.BINAH, false),
            new Relic(Relics.CUPPED_HAND, Grade.YETZIRAH, Floor.BINAH, true),
            new Relic(Relics.HEART_SCARAB, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.RING_OF_SATURN, Grade.ASSIAH, Floor.BINAH, false),
            // To move to the Weeping Mother once she exists (section 33).
            new Relic(Relics.MOTHERS_TEAR, Grade.YETZIRAH, Floor.BINAH, true),
            new Relic(Relics.THE_LOT, Grade.ASSIAH, Floor.DAAT, false),
            new Relic(Relics.OUROBOROS, Grade.BRIAH, Floor.DAAT, true),
            new Relic(Relics.RING_OF_JUPITER, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.WIDOWS_CRUSE, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.SHOES_OF_PEACE, Grade.YETZIRAH, Floor.CHESED, true),
            new Relic(Relics.OMER, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.RING_OF_MARS, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.TALION, Grade.ASSIAH, Floor.GEVURAH, false),
            // Its own source is trial round three; it's in the pool too until the trial's winnings name it.
            new Relic(Relics.SHIELD_OF_FAITH, Grade.YETZIRAH, Floor.GEVURAH, true),
            // The lower floors' rings, here only until their own floors are built (section 28, the interim deep-ring roll).
            new Relic(Relics.RING_OF_THE_SUN, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.RING_OF_VENUS, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.RING_OF_MERCURY, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.RING_OF_THE_MOON, Grade.ASSIAH, Floor.GEVURAH, false));

    public static double chance(Floor floor, Grade grade) {
        return grade.ordinal() < Grade.ASSIAH.ordinal() ? 0 : CHANCE[floor.ordinal()][grade.ordinal() - Grade.ASSIAH.ordinal()];
    }

    /** The relics a roll of this grade can pick on this floor, before leaving out uniques that are out. */
    public static List<Relic> pool(Floor floor, Grade grade) {
        List<Relic> out = new ArrayList<>();
        for (Relic r : RELICS) if (r.grade == grade && r.from.ordinal() <= floor.ordinal()) out.add(r);
        return out;
    }

    /** One roll: the relic it gives, or empty. */
    static ItemStack roll(Floor floor, Grade grade, net.minecraft.util.RandomSource random, RelicRegister register) {
        if (random.nextDouble() >= chance(floor, grade)) return ItemStack.EMPTY;
        List<Relic> can = new ArrayList<>();
        for (Relic r : pool(floor, grade)) if (!r.once() || register == null || !register.isOut(r.item.get())) can.add(r);
        if (can.isEmpty()) return ItemStack.EMPTY;
        Relic r = can.get(random.nextInt(can.size()));
        if (r.once() && register != null && !register.claim(r.item.get())) return ItemStack.EMPTY;
        return new ItemStack(r.item.get());
    }

    /** The loot function: whatever item the entry names is replaced by the roll's relic, or by nothing. */
    public record Roll(Floor floor, Grade grade) implements LootItemFunction {
        static final MapCodec<Roll> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.xmap(s -> Floor.valueOf(s.toUpperCase(Locale.ROOT)), f -> f.name().toLowerCase(Locale.ROOT)).fieldOf("floor").forGetter(Roll::floor),
                Codec.STRING.xmap(s -> Grade.valueOf(s.toUpperCase(Locale.ROOT)), g -> g.name().toLowerCase(Locale.ROOT)).fieldOf("grade").forGetter(Roll::grade))
                .apply(i, Roll::new));

        @Override
        public MapCodec<Roll> codec() {
            return CODEC;
        }

        @Override
        public ItemStack apply(ItemStack stack, LootContext context) {
            return roll(floor, grade, context.getRandom(), RelicRegister.of(context.getLevel()));
        }
    }
}
