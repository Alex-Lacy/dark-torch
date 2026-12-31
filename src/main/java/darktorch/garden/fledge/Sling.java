package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

/**
 * What a player has on their back, for everyone who can see them to draw: an egg, and a flier. The birds themselves are in {@link Lofts}.
 *
 * @param egg null for none; its parts can be asked for one by one below
 * @param flier the riding flier's marks, or null for none
 * @param flierStray it's the stray, which is its own grey whatever its marks say
 * @param flierDuck it has its head down
 * @param flierLean it leans out: let go here, it would learn something
 * @param flierComing it's still on its way there, and to be seen in the world
 * @param flierShrug the game time it last shook its head at a hand that wasn't empty, or -1
 */
public record Sling(@Nullable EggLook egg, @Nullable Marks flier, boolean flierStray, boolean flierDuck, boolean flierLean, boolean flierComing, long flierShrug) {
    public static final Sling EMPTY = new Sling(null, null, false, false, false, false, -1);

    static final MapCodec<Sling> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            EggLook.CODEC.optionalFieldOf("egg").forGetter(s -> Optional.ofNullable(s.egg)),
            Marks.CODEC.codec().optionalFieldOf("flier").forGetter(s -> Optional.ofNullable(s.flier)),
            Codec.BOOL.optionalFieldOf("flier_stray", false).forGetter(Sling::flierStray))
            .apply(i, (egg, flier, stray) -> new Sling(egg.orElse(null), flier.orElse(null), stray, false, false, false, -1)));

    static final StreamCodec<ByteBuf, Sling> STREAM = StreamCodec.composite(ByteBufCodecs.optional(EggLook.STREAM), s -> Optional.ofNullable(s.egg),
            ByteBufCodecs.optional(ByteBufCodecs.VAR_LONG.map(Marks::unpacked, Marks::packed)), s -> Optional.ofNullable(s.flier),
            ByteBufCodecs.BOOL, Sling::flierStray, ByteBufCodecs.BOOL, Sling::flierDuck, ByteBufCodecs.BOOL, Sling::flierLean,
            ByteBufCodecs.BOOL, Sling::flierComing, ByteBufCodecs.VAR_LONG, Sling::flierShrug,
            (egg, flier, stray, duck, lean, coming, shrug) -> new Sling(egg.orElse(null), flier.orElse(null), stray, duck, lean, coming, shrug));

    boolean empty() {
        return egg == null && flier == null;
    }

    public boolean hasEgg() {
        return egg != null;
    }

    public @Nullable Down eggFill() {
        return egg == null ? null : egg.fill();
    }

    public @Nullable Down eggWas() {
        return egg == null ? null : egg.was();
    }

    public int eggFilled() {
        return egg == null ? 0 : egg.filled();
    }

    public int crack() {
        return egg == null ? 0 : egg.crack();
    }

    public boolean capAskew() {
        return egg != null && egg.capAskew();
    }

    public long peepAt() {
        return egg == null ? EggLook.NEVER : egg.peepAt();
    }

    public int eggKept() {
        return egg == null ? 0 : egg.kept();
    }

    public int eggAlso() {
        return egg == null ? 0 : egg.also();
    }

    /** Whether the egg's trip has begun between these two: the first colour is on its shell. */
    public static boolean begins(@Nullable Sling was, Sling now) {
        return was != null && was.egg != null && was.egg.fill() == null && now.egg != null && now.egg.fill() != null;
    }

    static Sling of(Loft loft, boolean duck, boolean lean, boolean coming) {
        Bird egg = loft.carried(Stage.EGG), flier = loft.onFist ? null : loft.carried(Stage.FLIER);
        return new Sling(egg == null ? null : loft.trip.look(egg), flier == null ? null : flier.marks, flier != null && flier.stray, flier != null && duck, flier != null && lean, flier != null && coming, flier == null ? -1 : loft.shrugAt);
    }
}
