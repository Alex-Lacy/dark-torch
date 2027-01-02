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

    /** The floors the model covers, from the top down. A relic can be found on its first floor and every floor below. Keter keeps to a pace of its own, and what starts there is found nowhere else. */
    public enum Floor { KETER, CHOKMAH, BINAH, DAAT, CHESED, GEVURAH, TIFERET, NETZACH, HOD, YESOD, MALKUTH }

    /**
     * Balance's one table for all ten floors (balance/relics/00-rules-and-chances.md, section 3; floor-changes.md, Part N1): chance =
     * share / (target hours x relic chests an hour), with AL's targets (26 December) of 2, 6, 10 and 24 hours of natural play for
     * Assiah, Yetzirah, Briah and Atziluth, and each floor's relic chests in an hour of natural play (40 minutes exploring, 20
     * fighting and the rest), so a new measurement changes one number here.
     */
    static final double[] HOURS = {2, 6, 10, 24};
    /** Keter's own hours: AL wants few relics there (26 December; floor-changes.md, R2). */
    static final double[] KETER_HOURS = {5, 24, 30, 72};
    /** With chests in a third of the small finds since 26 December (R1). It was {8, 5.5, 4, 8.5, 5.5, 6, 5.5, 10, 9, 1} from Chokmah down before that. */
    static final double[] CHESTS_AN_HOUR = {2, 11, 8, 5, 11, 8, 8.5, 7.5, 11, 10, 2};

    /**
     * Which floor and grade pairs have their relic scenes built. A relic that lies in a scene shares its grade's budget half and
     * half with the chests, so once a floor's scenes for a grade are built that grade's chest chance halves there (section 2a).
     * Kept by floor and grade, because one floor's scenes are built a grade at a time. Built, 25 December: Yetzirah on Da'at,
     * Gevurah and Netzach. Chesed has one of its six Yetzirah places, so it stays unbuilt for now.
     */
    static final boolean[][] SCENES_BUILT = new boolean[Floor.values().length][Grade.values().length];

    static {
        for (Floor f : new Floor[] {Floor.DAAT, Floor.GEVURAH, Floor.NETZACH}) SCENES_BUILT[f.ordinal()][Grade.YETZIRAH.ordinal()] = true;
    }

    /** Binah's Assiah allows for the Veil and Scarab from mobs and bones: about half what its chests would give alone, as before there were more of them (it was 5% at 5.5 an hour). */
    static final double BINAH_ASSIAH = 0.034;

    /** Big chests (a reliquary, a treasury, the Disputers' hall, Yesod's Pit and vaults, Hod's hall and sealed rooms) roll at this many times the chance. */
    static final double BIG = 2;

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
            // The Mazzaroth Astrolabe is in no chest: it is the Astrologer's certain prize (relics/round-2026-12-28-c.md section 6).
            // To move to the Greater Ophan when its signature drop is ruled (section 33).
            new Relic(Relics.GRAEAES_EYE, Grade.YETZIRAH, Floor.CHOKMAH, true),
            new Relic(Relics.MOURNERS_VEIL, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.ALBATROSS, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.GOLIATHS_GREAVES, Grade.YETZIRAH, Floor.BINAH, false),
            new Relic(Relics.CUPPED_HAND, Grade.YETZIRAH, Floor.BINAH, true),
            new Relic(Relics.HEART_SCARAB, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.RING_OF_SATURN, Grade.ASSIAH, Floor.BINAH, false),
            new Relic(Relics.THE_LOT, Grade.ASSIAH, Floor.DAAT, false),
            new Relic(Relics.OUROBOROS, Grade.BRIAH, Floor.DAAT, true),
            new Relic(Relics.BELT_OF_TRUTH, Grade.YETZIRAH, Floor.DAAT, true),
            new Relic(Relics.RING_OF_JUPITER, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.LITTLE_ARK, Grade.YETZIRAH, Floor.CHESED, true),
            new Relic(Relics.CARPS_TAIL, Grade.YETZIRAH, Floor.CHESED, true),
            new Relic(Relics.DEVOURER, Grade.BRIAH, Floor.CHESED, true),
            new Relic(Relics.WIDOWS_CRUSE, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.SHOES_OF_PEACE, Grade.YETZIRAH, Floor.CHESED, true),
            new Relic(Relics.OMER, Grade.ASSIAH, Floor.CHESED, false),
            new Relic(Relics.RING_OF_MARS, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.TALION, Grade.ASSIAH, Floor.GEVURAH, false),
            // Its own source is trial round three; it's in the pool too until the trial's winnings name it.
            new Relic(Relics.SHIELD_OF_FAITH, Grade.YETZIRAH, Floor.GEVURAH, true),
            new Relic(Relics.CANARY, Grade.ASSIAH, Floor.GEVURAH, false),
            new Relic(Relics.ALUKAH, Grade.YETZIRAH, Floor.GEVURAH, true),
            new Relic(Relics.FLETCHERS_PATTERN, Grade.YETZIRAH, Floor.GEVURAH, true),
            new Relic(Relics.WEATHER_EYE, Grade.YETZIRAH, Floor.GEVURAH, true),
            new Relic(Relics.GOLD_LACQUER, Grade.ASSIAH, Floor.TIFERET, false),
            new Relic(Relics.VOTIVE_CANDLE, Grade.ASSIAH, Floor.TIFERET, false),
            // Yesod's: their own places (the skeleton, the dry pit, the crate from Hod, the full-Moon island) aren't built yet.
            new Relic(Relics.MOON_BOOTS, Grade.YETZIRAH, Floor.YESOD, true),
            new Relic(Relics.COAT_OF_MANY_COLOURS, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.MOON_FRAGMENT, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.SILVER_SWARM, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.PECTORAL_OF_RIGHTEOUSNESS, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.TWENTY_PIECES_OF_SILVER, Grade.ASSIAH, Floor.YESOD, false),
            // Their own places (the full-Moon statue, the new-Moon ring in the sky, the camp pillow) aren't built yet.
            new Relic(Relics.MOON_MASK, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.ARAPHEL, Grade.ATZILUTH, Floor.YESOD, true),
            new Relic(Relics.BAD_DREAM, Grade.BRIAH, Floor.YESOD, true),
            new Relic(Relics.SLEEPWALKER, Grade.YETZIRAH, Floor.YESOD, true),
            new Relic(Relics.FOLDING_BOAT, Grade.BRIAH, Floor.YESOD, true),
            // Malkuth's: their own places (the giant's feet, the thorn, the crater, the spring) aren't built yet.
            new Relic(Relics.BARE_FEET, Grade.BRIAH, Floor.MALKUTH, true),
            new Relic(Relics.FIG_LEAF, Grade.YETZIRAH, Floor.MALKUTH, true),
            new Relic(Relics.BACKBLAST, Grade.BRIAH, Floor.MALKUTH, true),
            new Relic(Relics.FOUR_RIVERS, Grade.BRIAH, Floor.MALKUTH, true),
            // Hod's: their own places (Lost Property, the post room, the sorting office, an evidence vault) aren't built yet.
            new Relic(Relics.HELMET_OF_SALVATION, Grade.YETZIRAH, Floor.HOD, true),
            new Relic(Relics.IRON_ROAD, Grade.YETZIRAH, Floor.HOD, true),
            new Relic(Relics.VOID_SLING, Grade.BRIAH, Floor.HOD, true),
            // It takes the Brass Choir's place (AL, 26 December): found from Hod down.
            new Relic(Relics.BATTERY, Grade.BRIAH, Floor.HOD, true),
            // First builds of AL's ideas of 26 December, for his review (relics/build-entries/16-first-builds-2026-12-27.md).
            new Relic(Relics.MUSTARD_SEED, Grade.YETZIRAH, Floor.CHOKMAH, false),
            new Relic(Relics.SCRIP, Grade.YETZIRAH, Floor.CHOKMAH, false),
            new Relic(Relics.OGS_MEASURE, Grade.YETZIRAH, Floor.GEVURAH, false),
            new Relic(Relics.UNSPENT_CHARGE, Grade.YETZIRAH, Floor.GEVURAH, false),
            new Relic(Relics.POISON_CYLINDER, Grade.BRIAH, Floor.HOD, true),
            new Relic(Relics.PASSING_BELL, Grade.BRIAH, Floor.HOD, true),
            new Relic(Relics.HAND_OF_GLORY, Grade.ASSIAH, Floor.HOD, false),
            new Relic(Relics.SIDEARM, Grade.YETZIRAH, Floor.HOD, true),
            new Relic(Relics.BEAK, Grade.YETZIRAH, Floor.HOD, true),
            new Relic(Relics.SECOND_HAND, Grade.BRIAH, Floor.HOD, true),
            // Only until the bronze Mercury is built: then out of the pool, won only by the climb (Balance, rules 2a).
            new Relic(Relics.WINGED_SANDALS, Grade.BRIAH, Floor.HOD, true),
            new Relic(Relics.POISONER, Grade.BRIAH, Floor.HOD, true),
            // Its own place, the reading-room trial, isn't built yet.
            new Relic(Relics.CLERKS_CROWN, Grade.BRIAH, Floor.HOD, true),
            // Its own place, a raven nest in Netzach, 1 nest in 150, isn't built yet.
            new Relic(Relics.OFFENDING_EYE, Grade.ATZILUTH, Floor.NETZACH, true),
            // Its own place, a cathedral crypt in one city in two, isn't built yet.
            new Relic(Relics.JACOBS_LADDER, Grade.YETZIRAH, Floor.TIFERET, true),
            // Its home is the Archangel's stone hand in a dead city's cathedral; until Tiferet settles it's in Tiferet's Briah chests (AL, 31 December).
            new Relic(Relics.MICHAELS_SWORD, Grade.BRIAH, Floor.TIFERET, true),
            // Out of its Keter heap and into the ordinary pool (AL, 26 Dec; balance/floor-changes.md, Part R5).
            new Relic(Relics.DIVIDER, Grade.YETZIRAH, Floor.TIFERET, true),
            // The lower floors' rings, on their own floors now those are built (section 28).
            new Relic(Relics.RING_OF_THE_SUN, Grade.ASSIAH, Floor.TIFERET, false),
            new Relic(Relics.RING_OF_VENUS, Grade.ASSIAH, Floor.NETZACH, false),
            new Relic(Relics.MILE_A_MINUTE_SEED, Grade.YETZIRAH, Floor.NETZACH, true),
            new Relic(Relics.RING_OF_MERCURY, Grade.ASSIAH, Floor.HOD, false),
            new Relic(Relics.RING_OF_THE_MOON, Grade.ASSIAH, Floor.YESOD, false),
            new Relic(Relics.QUEEQUEGS_COFFIN, Grade.BRIAH, Floor.BINAH, false),
            new Relic(Relics.PICKPOCKETS_GLOVES, Grade.YETZIRAH, Floor.HOD, false));

    public static double chance(Floor floor, Grade grade) {
        if (grade.ordinal() < Grade.ASSIAH.ordinal()) return 0;
        int g = grade.ordinal() - Grade.ASSIAH.ordinal();
        if (floor == Floor.BINAH && g == 0) return BINAH_ASSIAH;
        double share = g > 0 && SCENES_BUILT[floor.ordinal()][grade.ordinal()] ? 0.5 : 1;
        // Gevurah's three Briah finds give a third of its Briah pace on foot (balance/relics/33-breakable-small-finds.md).
        if (floor == Floor.GEVURAH && grade == Grade.BRIAH) share = 2.0 / 3;
        return share / ((floor == Floor.KETER ? KETER_HOURS : HOURS)[g] * CHESTS_AN_HOUR[floor.ordinal()]);
    }

    /** The relics a roll of this grade can pick on this floor, before leaving out uniques that are out. */
    public static List<Relic> pool(Floor floor, Grade grade) {
        List<Relic> out = new ArrayList<>();
        // Keter lends its lesser relics from Chokmah, and has its own Briah and Atziluth, once those are built.
        Floor to = floor == Floor.KETER && grade.ordinal() <= Grade.YETZIRAH.ordinal() ? Floor.CHOKMAH : floor;
        for (Relic r : RELICS) if (r.grade == grade && r.from.ordinal() <= to.ordinal() && (r.from != Floor.KETER || floor == Floor.KETER)) out.add(r);
        return out;
    }

    /** One roll: the relic it gives, or empty. */
    static ItemStack roll(Floor floor, Grade grade, boolean big, net.minecraft.util.RandomSource random, RelicRegister register) {
        return random.nextDouble() >= chance(floor, grade) * (big ? BIG : 1) ? ItemStack.EMPTY : one(floor, grade, random, register);
    }

    /** One of a floor's of a grade, or of the grade below while all of those are out, or empty. */
    private static ItemStack sure(Floor floor, Grade grade, net.minecraft.util.RandomSource random, RelicRegister register) {
        ItemStack s = one(floor, grade, random, register);
        return s.isEmpty() && grade.ordinal() > Grade.ASSIAH.ordinal() ? sure(floor, Grade.values()[grade.ordinal() - 1], random, register) : s;
    }

    private static ItemStack one(Floor floor, Grade grade, net.minecraft.util.RandomSource random, RelicRegister register) {
        List<Relic> can = new ArrayList<>();
        for (Relic r : pool(floor, grade)) if (!r.once() || register == null || !register.isOut(r.item.get())) can.add(r);
        if (can.isEmpty()) return ItemStack.EMPTY;
        Relic r = can.get(random.nextInt(can.size()));
        if (r.once() && register != null && !register.claim(r.item.get())) return ItemStack.EMPTY;
        return r.once() && register != null ? register.again(r.item.get()) : new ItemStack(r.item.get());
    }

    /**
     * A Child's Favor's wish: one certain relic of the highest grade this floor can still give, never one the player holds. Only
     * those a chest rolls for, so never one with a chance of its own, such as the Head. Empty if there is none left.
     */
    public static ItemStack wish(Floor floor, net.minecraft.util.RandomSource random, RelicRegister register, java.util.function.Predicate<Item> held) {
        for (int g = Grade.ATZILUTH.ordinal(); g >= Grade.ASSIAH.ordinal(); g--) {
            Grade grade = Grade.values()[g];
            if (chance(floor, grade) <= 0) continue;
            List<Relic> can = new ArrayList<>();
            for (Relic r : pool(floor, grade)) if ((!r.once() || !register.isOut(r.item.get())) && !held.test(r.item.get())) can.add(r);
            while (!can.isEmpty()) {
                Relic r = can.remove(random.nextInt(can.size()));
                if (!r.once()) return new ItemStack(r.item.get());
                if (register.claim(r.item.get())) return register.again(r.item.get());
            }
        }
        return ItemStack.EMPTY;
    }

    /** The loot function: whatever item the entry names is replaced by the roll's relic, or by nothing. */
    public record Roll(Floor floor, Grade grade, boolean big, boolean sure) implements LootItemFunction {
        static final MapCodec<Roll> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.xmap(s -> Floor.valueOf(s.toUpperCase(Locale.ROOT)), f -> f.name().toLowerCase(Locale.ROOT)).fieldOf("floor").forGetter(Roll::floor),
                Codec.STRING.xmap(s -> Grade.valueOf(s.toUpperCase(Locale.ROOT)), g -> g.name().toLowerCase(Locale.ROOT)).fieldOf("grade").forGetter(Roll::grade),
                Codec.BOOL.optionalFieldOf("big", false).forGetter(Roll::big),
                Codec.BOOL.optionalFieldOf("sure", false).forGetter(Roll::sure))
                .apply(i, Roll::new));

        @Override
        public MapCodec<Roll> codec() {
            return CODEC;
        }

        @Override
        public ItemStack apply(ItemStack stack, LootContext context) {
            RelicRegister register = RelicRegister.of(context.getLevel());
            return sure ? RelicLoot.sure(floor, grade, context.getRandom(), register) : roll(floor, grade, big, context.getRandom(), register);
        }
    }
}
