package darktorch.companion;

import darktorch.DarkFluids;
import darktorch.companion.Companion.Sealed;
import darktorch.companion.Companion.Vessel;
import darktorch.companion.Companion.Voice;
import darktorch.relic.Grade;
import darktorch.relic.RelicItem;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * The relic itself. It goes in a charm slot, by hand or by using it, and once it is there the Eleventh swirls out of it.
 * The first time, that is also when it hatches. Sneak-use knocks on it, and sneak-use on dark water is the forgetting.
 */
public final class EleventhItem extends RelicItem implements RelicItem.Power {
    /** How long a forgotten relic stays silent before anything knocks in it again: one day. */
    static final int SILENT = 24000;

    public EleventhItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer owner)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        Vessel vessel = stack.get(Companion.VESSEL.get());
        if (vessel == null) {
            if (level.getGameTime() < stack.getOrDefault(Companion.SEALED.get(), Sealed.NEW).silentUntil()) {
                owner.sendSystemMessage(Component.translatable("message.darktorch.eleventh.silent"), true);
                return InteractionResult.FAIL;
            }
            InteractionResult worn = super.use(level, player, hand);
            if (worn.consumesAction()) CompanionEvents.comeOut(owner);
            return worn;
        }
        if (player.isShiftKeyDown()) {
            player.getCooldowns().addCooldown(stack, 10);
            var hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(DarkFluids.DARK_WATER.get()))
                return forgetting(server, owner, stack, vessel);
            knock(server, owner, vessel);
            return InteractionResult.SUCCESS;
        }
        InteractionResult worn = super.use(level, player, hand);
        if (worn.consumesAction()) {
            resting(server, owner, vessel);
            CompanionEvents.comeOut(owner);
        }
        return worn;
    }

    /** Its relic key, while it's worn: a knock on the clay, wherever it has got to. */
    @Override
    public boolean power(ServerPlayer owner, ItemStack stack) {
        Vessel vessel = stack.get(Companion.VESSEL.get());
        if (vessel != null) knock(owner.level(), owner, vessel);
        return vessel != null;
    }

    private static void knock(ServerLevel level, ServerPlayer owner, Vessel vessel) {
        sound(level, owner, Voice.KNOCK, 1f);
        Eleventh body = CompanionEvents.body(vessel.id());
        if (body != null) body.knockedFor();
        else resting(level, owner, vessel);
    }

    /** Says so if it was hurt and isn't ready to come out. */
    private static void resting(ServerLevel level, ServerPlayer owner, Vessel vessel) {
        Mind mind = Minds.of(level.getServer()).get(vessel.id(), Nature.byId(vessel.nature()));
        long rest = mind.restUntil - level.getGameTime();
        if (rest <= 0) return;
        owner.sendSystemMessage(Component.translatable("message.darktorch.eleventh.resting", Math.max(1, rest / 20)), true);
        sound(level, owner, Voice.SLEEPY, mind.nature.pitch);
    }

    @Override
    public void onDestroyed(ItemEntity entity, DamageSource source) {
        super.onDestroyed(entity, source);
        if (entity.level() instanceof ServerLevel level) Knocking.lost(level.getServer(), entity.getItem());
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        ItemStack was = stack.copy();
        boolean gone = super.onEntityItemUpdate(stack, entity);
        if (gone && entity.isRemoved() && entity.level() instanceof ServerLevel level) Knocking.lost(level.getServer(), was);
        return gone;
    }

    /** The first time it's worn, somebody is in there. Who it is gets decided here, on the server, once. */
    static Vessel hatch(ServerPlayer owner, ItemStack stack) {
        UUID id = UUID.randomUUID();
        Minds minds = Minds.of(owner.level().getServer());
        // One that was lost with its relic comes back as somebody else, who can still do what it could.
        Vessel lost = Knocking.returning(owner.level().getServer());
        Nature[] all = Nature.values();
        Nature nature = lost == null ? all[owner.getRandom().nextInt(all.length)]
                : all[(Nature.byId(lost.nature()).ordinal() + 1 + owner.getRandom().nextInt(all.length - 1)) % all.length];
        if (lost != null) minds.reborn(lost.id(), id, nature);
        Mind mind = minds.get(id, nature);
        String loved = stack.getOrDefault(Companion.SEALED.get(), Sealed.NEW).before();
        Identifier favourite = Identifier.tryParse(loved);
        if (favourite != null && !loved.isEmpty()) mind.before = BuiltInRegistries.ITEM.getValue(favourite);
        mind.remember(Mind.Kind.HATCHED, Companion.ITEM.get());
        Vessel vessel = new Vessel(id, nature.ordinal());
        stack.remove(Companion.SEALED.get());
        stack.set(Companion.VESSEL.get(), vessel);
        return vessel;
    }

    /** Three times at the water: it asks, it pleads, and then it shows you the last thing it remembers and is gone. */
    private static InteractionResult forgetting(ServerLevel level, ServerPlayer owner, ItemStack stack, Vessel vessel) {
        Eleventh body = CompanionEvents.body(vessel.id());
        if (body == null) {
            // It leaves when the relic comes off, so here it has to be called to the water first.
            Mind mind = Minds.of(level.getServer()).get(vessel.id(), Nature.byId(vessel.nature()));
            if (mind.restUntil > level.getGameTime()) resting(level, owner, vessel);
            else CompanionEvents.callOut(owner, vessel.id(), owner.position(), false);
            owner.getCooldowns().addCooldown(stack, 60);
            return InteractionResult.SUCCESS;
        }
        owner.getCooldowns().addCooldown(stack, 50);
        if (!body.askedToForget()) return InteractionResult.SUCCESS;
        Mind mind = body.mind();
        String loved = mind.favourite() == Items.AIR ? "" : BuiltInRegistries.ITEM.getKey(mind.favourite()).toString();
        body.fade();
        Minds.of(level.getServer()).forget(vessel.id());
        stack.remove(Companion.VESSEL.get());
        stack.set(Companion.SEALED.get(), new Sealed(level.getGameTime() + SILENT, loved));
        return InteractionResult.SUCCESS;
    }

    private static void sound(ServerLevel level, Player at, Voice v, float pitch) {
        level.playSound(null, at.getX(), at.getEyeY(), at.getZ(), Companion.sound(v), SoundSource.NEUTRAL, 0.8f, pitch);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        // Hold a sealed one and, now and then, something knocks.
        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND || stack.has(Companion.VESSEL.get()) || !(holder instanceof Player player)) return;
        if (level.getGameTime() < stack.getOrDefault(Companion.SEALED.get(), Sealed.NEW).silentUntil()) return;
        if (holder.tickCount % 70 == 0) sound(level, player, Voice.KNOCK, 0.9f + level.getRandom().nextFloat() * 0.2f);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        Vessel vessel = stack.get(Companion.VESSEL.get());
        if (vessel == null) {
            boolean silent = stack.getOrDefault(Companion.SEALED.get(), Sealed.NEW).silentUntil() > 0;
            lines.accept(Component.translatable("item.darktorch.the_eleventh." + (silent ? "silent" : "sealed")).withStyle(ChatFormatting.GRAY));
        } else {
            Nature nature = Nature.byId(vessel.nature());
            lines.accept(Component.translatable(nature.key()).withStyle(s -> s.withColor(nature.colour)));
            lines.accept(Component.translatable("item.darktorch.the_eleventh.beads").withStyle(ChatFormatting.GRAY));
            lines.accept(Component.translatable("item.darktorch.the_eleventh.knock").withStyle(ChatFormatting.GRAY));
        }
    }
}
