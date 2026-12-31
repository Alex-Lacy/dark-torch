package darktorch.garden.makeshift.life;

import darktorch.DarkTorchMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** A player has held their empty hand on a makeshift for a second. What comes of it is for the server to say. */
public record SitMessage(int body) implements CustomPacketPayload {
    public static final Type<SitMessage> TYPE = new Type<>(DarkTorchMod.id("garden_makeshift_sit"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SitMessage> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SitMessage::body, SitMessage::new);

    @Override
    public Type<SitMessage> type() {
        return TYPE;
    }
}
