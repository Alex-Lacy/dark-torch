package darktorch.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

/**
 * The Brazen Vessel (abyss-dimension-design.md 13, relics/build-entries/10-yesod.md): a brass jar that holds one living person or beast. Used on
 * a player at 3 hearts or less, or on a villager, ram, sheep or goat at half health or less, it takes them. Set in the altar at the bottom, it
 * calls Lilith. Who is in it, and what becomes of them, is {@link Captives}.
 */
public final class BrazenVessel extends RelicItem {
    /** Who's in it, as far as the jar itself knows. */
    public record Holds(UUID id, String name) {
        static final Codec<Holds> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("id").forGetter(Holds::id), Codec.STRING.fieldOf("name").forGetter(Holds::name)).apply(i, Holds::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Holds> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Holds::id, ByteBufCodecs.STRING_UTF8, Holds::name, Holds::new);
    }

    public BrazenVessel(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    public static boolean full(ItemStack s) {
        return s.has(Relics.HOLDS.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Holds h = stack.get(Relics.HOLDS.get());
        if (h != null) out.accept(Component.translatable("item.darktorch.brazen_vessel.holds", h.name).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        String no = Captives.refuses(p, stack, target);
        if (no != null) {
            if (!no.isEmpty()) p.sendOverlayMessage(Component.translatable("item.darktorch.brazen_vessel." + no, target.getDisplayName()));
            return InteractionResult.FAIL;
        }
        // In creative what's in the hand is only a copy.
        Captives.takes(p, p.getItemInHand(hand), target);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(darktorch.abyss.AbyssBlocks.OFFERING_STONE.get())) return InteractionResult.PASS;
        if (!(context.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        String no = full(context.getItemInHand()) ? Captives.sets(p, context.getItemInHand(), context.getClickedPos()) : "altar_empty";
        if (no != null) p.sendOverlayMessage(Component.translatable("item.darktorch.brazen_vessel." + no));
        return no == null ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
    }

    /** Whoever's in it shouldn't be put on a shelf. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        super.inventoryTick(stack, level, holder, slot);
        Captives.carried(level, stack, holder);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level) Captives.carried(level, stack, entity);
        return super.onEntityItemUpdate(stack, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }
}
