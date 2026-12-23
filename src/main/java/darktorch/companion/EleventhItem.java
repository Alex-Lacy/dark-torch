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
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The relic itself. Sealed, something inside knocks; three uses crack it open. Hatched, use calls the Eleventh out
 * or in, sneak-use knocks on it (it knocks back and comes), and sneak-use on dark water is the forgetting.
 */
public final class EleventhItem extends RelicItem implements RelicItem.Power {
    /** How long a forgotten relic stays silent before anything knocks in it again: one day. */
    static final int SILENT = 24000;

    public EleventhItem(Properties properties) {
        super(properties, Grade.YETZIRAH, false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer owner)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        Vessel vessel = stack.get(Companion.VESSEL.get());
        if (vessel == null) return crack(server, owner, stack, hand);
        if (player.isShiftKeyDown()) {
            player.getCooldowns().addCooldown(stack, 10);
            var hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(DarkFluids.DARK_WATER.get()))
                return forgetting(server, owner, stack, vessel);
            knock(server, owner, vessel);
            return InteractionResult.SUCCESS;
        }
        InteractionResult worn = super.use(level, player, hand);
        if (worn.consumesAction()) resting(server, owner, vessel);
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

    private InteractionResult crack(ServerLevel level, ServerPlayer owner, ItemStack stack, InteractionHand hand) {
        Sealed sealed = stack.getOrDefault(Companion.SEALED.get(), Sealed.NEW);
        if (level.getGameTime() < sealed.silentUntil()) {
            owner.sendSystemMessage(Component.translatable("message.darktorch.eleventh.silent"), true);
            return InteractionResult.FAIL;
        }
        int cracks = sealed.cracks() + 1;
        Vec3 at = owner.getEyePosition().add(owner.getLookAngle().scale(0.8)).add(0, -0.3, 0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, 6 * cracks, 0.12, 0.1, 0.12, 0.02);
        if (cracks < 3) {
            sound(level, owner, Voice.CRACK, 0.9f + 0.1f * cracks);
            sound(level, owner, cracks == 1 ? Voice.KNOCK : Voice.CURIOUS, 1f);
            if (cracks == 2) level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 4, 0.05, 0.05, 0.05, 0.02);
            stack.set(Companion.SEALED.get(), new Sealed(cracks, sealed.silentUntil(), sealed.before()));
            owner.getCooldowns().addCooldown(stack, 24);
            return InteractionResult.SUCCESS;
        }
        // It hatches. The id is made here, on the server, once.
        Nature nature = Nature.byId(level.getRandom().nextInt(Nature.values().length));
        UUID id = UUID.randomUUID();
        Mind mind = Minds.of(level.getServer()).get(id, nature);
        Identifier before = Identifier.tryParse(sealed.before());
        if (before != null && !sealed.before().isEmpty()) mind.before = BuiltInRegistries.ITEM.getValue(before);
        mind.remember(Mind.Kind.HATCHED, Companion.ITEM.get());
        stack.remove(Companion.SEALED.get());
        stack.set(Companion.VESSEL.get(), new Vessel(id, nature.ordinal()));
        owner.getCooldowns().addCooldown(stack, 60);
        sound(level, owner, Voice.HATCH, 1f);
        Vec3 out = at.add(owner.getLookAngle().multiply(1, 0, 1).normalize().scale(1.2));
        level.sendParticles(new DustParticleOptions(nature.colour, 0.8f), out.x, out.y, out.z, 30, 0.3, 0.3, 0.3, 0.05);
        level.sendParticles(ParticleTypes.END_ROD, out.x, out.y, out.z, 24, 0.05, 0.05, 0.05, 0.1);
        CompanionEvents.callOut(owner, id, at.add(owner.getLookAngle().multiply(1, 0, 1).normalize().scale(0.9)), true);
        // On it goes, so that reaching for an axe doesn't put it away. If it can't, holding it does until it's worn.
        InteractionResult worn = super.use(level, owner, hand);
        if (!worn.consumesAction()) return InteractionResult.SUCCESS;
        owner.sendSystemMessage(Component.translatable("message.darktorch.eleventh.worn"), true);
        return worn;
    }

    /** Three times at the water: it asks, it pleads, and then it shows you the last thing it remembers and is gone. */
    private static InteractionResult forgetting(ServerLevel level, ServerPlayer owner, ItemStack stack, Vessel vessel) {
        Eleventh body = CompanionEvents.body(vessel.id());
        if (body == null) {
            owner.sendSystemMessage(Component.translatable("message.darktorch.eleventh.must_be_out"), true);
            return InteractionResult.FAIL;
        }
        owner.getCooldowns().addCooldown(stack, 50);
        if (!body.askedToForget()) return InteractionResult.SUCCESS;
        Mind mind = body.mind();
        String loved = mind.favourite() == Items.AIR ? "" : BuiltInRegistries.ITEM.getKey(mind.favourite()).toString();
        body.fade();
        Minds.of(level.getServer()).forget(vessel.id());
        stack.remove(Companion.VESSEL.get());
        stack.set(Companion.SEALED.get(), new Sealed(0, level.getGameTime() + SILENT, loved));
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
            lines.accept(Component.translatable("item.darktorch.the_eleventh.knock").withStyle(ChatFormatting.GRAY));
        }
    }
}
