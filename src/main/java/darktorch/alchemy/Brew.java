package darktorch.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** What a bottle or an arrow was brewed as: each virtue and its strength, whose blood is in it, how often it has been returned, how well it was drawn and who drew it. */
public record Brew(List<Part> parts, Optional<Blood> blood, int returns, Quality quality, String maker) {
    public static final int MOST_RETURNS = 3;

    public record Part(Virtue virtue, int strength) {
        static final Codec<Part> CODEC = RecordCodecBuilder.create(i -> i.group(Virtue.CODEC.fieldOf("virtue").forGetter(Part::virtue), Codec.intRange(1, 3).fieldOf("strength").forGetter(Part::strength)).apply(i, Part::new));
    }

    /** How well a dose was drawn, and how long it lasts for it. Thin is drawn too soon; cold, off the fire; and scorched, too late. All three are called thin. */
    public enum Quality implements StringRepresentable {
        THIN("thin", 0.5), COLD("cold", 0.5), SCORCHED("scorched", 0.5), RIPE("ripe", 1), BRIGHT("bright", 1.5), FIERCE("fierce", 2), DROSS("dross", 0);

        static final Codec<Quality> CODEC = StringRepresentable.fromEnum(Quality::values);
        private final String id;
        public final double lasts;

        Quality(String id, double lasts) {
            this.id = id;
            this.lasts = lasts;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public static final Codec<Brew> CODEC = RecordCodecBuilder.create(i -> i.group(Part.CODEC.listOf().fieldOf("parts").forGetter(Brew::parts), Blood.CODEC.optionalFieldOf("blood").forGetter(Brew::blood),
            Codec.intRange(0, 9).optionalFieldOf("returns", 0).forGetter(Brew::returns), Quality.CODEC.fieldOf("quality").forGetter(Brew::quality), Codec.STRING.optionalFieldOf("maker", "").forGetter(Brew::maker)).apply(i, Brew::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Brew> STREAM = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    /** The same virtues at the same strengths, with the same blood, returned as often: they can go back in one pot together. */
    public boolean same(Brew other) {
        return parts.equals(other.parts) && blood.equals(other.blood) && returns == other.returns;
    }

    public int strength(Virtue v) {
        for (Part p : parts) if (p.virtue == v) return p.strength;
        return 0;
    }

    /** So many measures of each, strongest first and then in the virtues' own order, so that the order they went in makes no difference. */
    static List<Part> parts(List<Virtue> measures) {
        Map<Virtue, Integer> n = new EnumMap<>(Virtue.class);
        for (Virtue v : measures) n.merge(v, 1, Integer::sum);
        List<Part> out = new ArrayList<>();
        n.forEach((v, k) -> out.add(new Part(v, Math.min(3, k))));
        out.sort(java.util.Comparator.comparingInt(p -> -p.strength));
        return List.copyOf(out);
    }
}
