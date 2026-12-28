package darktorch.relic;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Reading-Glass (relics/round-2026-12-28-c.md section 4, form D), the Concordancer's. Worn on the face, it counts what its
 * wearer kills, kind by kind, and they deal 1% more to a kind for every 10 of it killed, to 20% at 200. Players are not a kind.
 * The count is the glass's and goes where it goes. Its price: through it, nothing beyond 24 blocks is outlined or named.
 */
public final class ReadingGlass extends RelicItem {
    public static final int EVERY = 10, MOST = 20, BLURS = 24;

    /** Kills, by the kind's id. */
    public record Count(Map<String, Integer> kills) {
        static final Codec<Count> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(m -> new Count(Map.copyOf(m)), Count::kills);
        static final StreamCodec<RegistryFriendlyByteBuf, Count> STREAM = ByteBufCodecs.<io.netty.buffer.ByteBuf, String, Integer, Map<String, Integer>>map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)
                .<RegistryFriendlyByteBuf>cast().map(m -> new Count(Map.copyOf(m)), c -> new HashMap<>(c.kills));

        int of(String kind) {
            return kills.getOrDefault(kind, 0);
        }
    }

    ReadingGlass(Properties properties) {
        super(properties, Grade.YETZIRAH, false);
    }

    static String kind(Entity e) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
    }

    public static int kills(ItemStack glass, Entity of) {
        Count c = glass.get(Relics.COUNTED.get());
        return c == null ? 0 : c.of(kind(of));
    }

    /** How much more a glass gives against this kind, as a fraction. */
    public static double more(ItemStack glass, Entity against) {
        if (against instanceof Player) return 0;
        return Math.min(MOST, kills(glass, against) / EVERY) / 100.0;
    }

    static ItemStack glass(Player p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.READING_GLASS.get())) return s;
        return ItemStack.EMPTY;
    }

    public static void counts(ItemStack glass, Entity killed) {
        Count c = glass.getOrDefault(Relics.COUNTED.get(), new Count(Map.of()));
        Map<String, Integer> m = new HashMap<>(c.kills);
        m.merge(kind(killed), 1, Integer::sum);
        glass.set(Relics.COUNTED.get(), new Count(Map.copyOf(m)));
    }

    static void killed(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead instanceof Player || dead.level().isClientSide() || !(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        ItemStack g = glass(p);
        if (!g.isEmpty()) counts(g, dead);
    }

    static void hurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getEntity() instanceof Player) return;
        ItemStack g = glass(p);
        if (g.isEmpty()) return;
        double more = more(g, event.getEntity());
        if (more > 0) event.setAmount((float) (event.getAmount() * (1 + more)));
    }

    /** On a client, through the glass: too far to make out, so not outlined and not named. */
    public static boolean blurred(Entity e) {
        Player me = Wedjat.viewer == null ? null : Wedjat.viewer.get();
        return me != null && e != me && e.distanceToSqr(me) > BLURS * BLURS && Relics.isWorn(me, Relics.READING_GLASS.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Count c = stack.get(Relics.COUNTED.get());
        if (c == null || c.kills.isEmpty()) {
            out.accept(Component.translatable("item.darktorch.reading_glass.none").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        var most = c.kills.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).toList();
        int shown = 0;
        for (var en : most) {
            if (shown++ == 8) {
                out.accept(Component.translatable("item.darktorch.reading_glass.more", most.size() - 8).withStyle(ChatFormatting.DARK_GRAY));
                break;
            }
            Identifier id = Identifier.tryParse(en.getKey());
            Component name = id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? BuiltInRegistries.ENTITY_TYPE.getValue(id).getDescription() : Component.literal(en.getKey());
            out.accept(Component.translatable("item.darktorch.reading_glass.count", name, en.getValue(), Math.min(MOST, en.getValue() / EVERY)).withStyle(ChatFormatting.GRAY));
        }
    }
}
