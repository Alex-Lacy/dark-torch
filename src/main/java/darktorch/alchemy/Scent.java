package darktorch.alchemy;

import darktorch.relic.Wedjat;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Sight with blood in it: every creature of that kind shows through walls, to the drinker only. And Keen Sight: the unseen
 * show within 16 blocks, and what's only pretending to be something else. Both are drawn on one screen (EntityMixin), as the
 * Wedjat's are. An effect can't say whose blood it was, so that's kept beside it, and told to nobody but the drinker.
 */
public final class Scent {
    private Scent() {}

    private static final int[] REACH = {32, 48, 64};
    private static final double KEEN = 16;
    private static final TagKey<EntityType<?>> MIMICS = TagKey.create(Registries.ENTITY_TYPE, darktorch.DarkTorchMod.id("mimics"));

    private static Supplier<AttachmentType<Optional<Identifier>>> of;

    static void attachments(DeferredRegister<AttachmentType<?>> register) {
        of = register.register("scent_of", () -> AttachmentType.<Optional<Identifier>>builder(() -> Optional.empty())
                .serialize(Identifier.CODEC.optionalFieldOf("kind"), Optional::isPresent)
                .sync((holder, to) -> holder == to, net.minecraft.network.codec.ByteBufCodecs.optional(Identifier.STREAM_CODEC).cast()).build());
    }

    public static Optional<Identifier> of(Player p) {
        return p.getExistingData(of).orElse(Optional.empty());
    }

    /** Drunk: whose it is goes with it. A new scent puts out the old one, whichever was stronger. */
    static void drunk(LivingEntityUseItemEvent.Finish event) {
        ItemStack stack = event.getItem();
        Brew brew = stack.get(Alchemy.BREW);
        if (brew == null || brew.blood().isEmpty() || !(event.getEntity() instanceof Player p) || p.level().isClientSide()) return;
        Blood blood = brew.blood().get();
        p.removeEffect(AlchemyEffects.SCENT);
        if (!blood.worksFor(p)) return;
        p.setData(of, Optional.of(blood.kind()));
        for (MobEffectInstance e : stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).customEffects())
            if (e.is(AlchemyEffects.SCENT)) p.addEffect(e);
    }

    static void gone(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().is(AlchemyEffects.SCENT)) forget(event.getEntity());
    }

    static void taken(MobEffectEvent.Remove event) {
        if (event.getEffect().is(AlchemyEffects.SCENT)) forget(event.getEntity());
    }

    private static void forget(LivingEntity who) {
        if (who instanceof Player p && !p.level().isClientSide() && of(p).isPresent()) p.setData(of, Optional.empty());
    }

    /** Whether somebody smells or sees this thing, wherever it's hiding. */
    public static boolean knows(Player me, Entity e) {
        if (e == me || !(e instanceof LivingEntity l) || !l.isAlive()) return false;
        double d = e.distanceToSqr(me);
        MobEffectInstance scent = me.getEffect(AlchemyEffects.SCENT);
        if (scent != null) {
            int reach = REACH[Math.clamp(scent.getAmplifier(), 0, 2)];
            if (d <= reach * reach && of(me).filter(k -> k.equals(Blood.kind(e))).isPresent()) return true;
        }
        MobEffectInstance keen = me.getEffect(AlchemyEffects.KEEN_SIGHT);
        return keen != null && d <= KEEN * KEEN && (e.isInvisible() && !e.isSpectator() || keen.getAmplifier() > 0 && e.typeHolder().is(MIMICS));
    }

    /** Whether the player at this screen sees this thing outlined. */
    public static boolean outlined(Entity e) {
        Player me = Wedjat.viewer == null ? null : Wedjat.viewer.get();
        return me != null && knows(me, e);
    }
}
