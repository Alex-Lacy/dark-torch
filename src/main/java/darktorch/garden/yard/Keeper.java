package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * What the yard keeps on a player rather than on a child.
 * @param near  the first bed they slept by or dark torch they put down, which the first child turns up by
 * @param came  she has
 * @param read  they've turned the slate over
 * @param still they've asked that nobody moves while they aren't looking
 */
public record Keeper(Optional<Life.Spot> near, boolean came, boolean read, boolean still) {
    static final Keeper NEW = new Keeper(Optional.empty(), false, false, false);
    static final Codec<Keeper> CODEC = RecordCodecBuilder.create(i -> i.group(Life.Spot.CODEC.optionalFieldOf("near").forGetter(Keeper::near), Codec.BOOL.fieldOf("came").forGetter(Keeper::came), Codec.BOOL.fieldOf("read").forGetter(Keeper::read),
            Codec.BOOL.fieldOf("still").forGetter(Keeper::still)).apply(i, Keeper::new));
    /** Their own game only needs to know about the slate. */
    static final StreamCodec<RegistryFriendlyByteBuf, Keeper> STREAM = StreamCodec.composite(ByteBufCodecs.BOOL, Keeper::read, ByteBufCodecs.BOOL, Keeper::still, (read, still) -> new Keeper(Optional.empty(), false, read, still));

    static final DeferredHolder<AttachmentType<?>, AttachmentType<Keeper>> KEPT = Carry.ATTACHMENTS.register("garden_yard_keeper",
            () -> AttachmentType.builder(() -> NEW).serialize(CODEC.fieldOf("keeper"), k -> !k.equals(NEW)).copyOnDeath().sync((to, about) -> to == about, STREAM).build());

    static void init() {}

    public static Keeper of(Player p) {
        Keeper k = p.getExistingDataOrNull(KEPT);
        return k == null ? NEW : k;
    }

    void to(Player p) {
        p.setData(KEPT, this);
    }

    Keeper near(Life.Spot at) {
        return new Keeper(Optional.of(at), came, read, still);
    }

    Keeper arrived() {
        return new Keeper(near, true, read, still);
    }

    Keeper sets(boolean still) {
        return new Keeper(near, came, true, still);
    }
}
