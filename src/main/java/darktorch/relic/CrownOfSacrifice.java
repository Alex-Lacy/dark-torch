package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * The Crown of whoever was offered (abyss-dimension-design.md 13.5). It opens the last door, for whoever made it and nobody else. What it wakes in
 * other relics is for the last pass over the relics, by AL's rule.
 */
public final class CrownOfSacrifice extends RelicItem {
    public record Offered(UUID who, String name, UUID maker, String by) {
        static final Codec<Offered> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("who").forGetter(Offered::who), Codec.STRING.fieldOf("name").forGetter(Offered::name),
                UUIDUtil.CODEC.fieldOf("maker").forGetter(Offered::maker), Codec.STRING.fieldOf("by").forGetter(Offered::by)).apply(i, Offered::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Offered> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Offered::who, ByteBufCodecs.STRING_UTF8, Offered::name, UUIDUtil.STREAM_CODEC, Offered::maker, ByteBufCodecs.STRING_UTF8, Offered::by, Offered::new);
    }

    public CrownOfSacrifice(Properties properties) {
        super(properties, Grade.ATZILUTH, false);
    }

    /** @param gem the lighter and the darker of the offered's colours */
    public static ItemStack of(Offered o, int light, int dark) {
        ItemStack s = new ItemStack(Relics.CROWN_OF_SACRIFICE.get());
        s.set(Relics.OFFERED.get(), o);
        s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(0xFF000000 | light, 0xFF000000 | dark)));
        return s;
    }

    /** Whether it's theirs to use. One that nobody made, from the creative menu, is anybody's. */
    public static boolean serves(ItemStack s, Player p) {
        Offered o = s.get(Relics.OFFERED.get());
        return o == null || o.maker.equals(p.getUUID());
    }

    @Override
    public Component getName(ItemStack stack) {
        Offered o = stack.get(Relics.OFFERED.get());
        return o == null ? super.getName(stack) : Component.translatable("item.darktorch.crown_of_sacrifice.of", o.name).withColor(grade.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Offered o = stack.get(Relics.OFFERED.get());
        if (o != null) out.accept(Component.translatable("item.darktorch.crown_of_sacrifice.for", o.name, o.by).withStyle(ChatFormatting.GOLD));
    }
}
