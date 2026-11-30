package io.github.alexlacy.darktorch.endgame;

import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Feeding the condenser, summoning Abaddon, and what the halos and wings do while worn. */
public final class EndgameEvents {
    private EndgameEvents() {}

    public static final int WORLD_PER_UNIVERSAL = 64, GROVE_PER_UNIVERSAL = 16, TERRA_PER_UNIVERSAL = 16;
    private static final String WING_FLIGHT = "darktorch_wing_flight";

    static void register(IEventBus gameBus) {
        // Low priority: a claim or protection mod that refuses the click gets to cancel it first.
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOW, EndgameEvents::use);
        gameBus.addListener(EndgameEvents::wear);
        gameBus.addListener(BlackoutBlock::impact);
    }

    private static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            // Let the client swing without trying to use the item on the block too.
            BlockState s = event.getLevel().getBlockState(event.getPos());
            if (s.getBlock() instanceof CondenserBlock || (s.is(ModBlocks.CORRUPTED_SINGULARITY.get()) && event.getItemStack().is(ModBlocks.MICRO_SUN.get().asItem()))) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (state.getBlock() instanceof CondenserBlock) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            feed(level, pos, state, stack, player);
        } else if (state.is(ModBlocks.CORRUPTED_SINGULARITY.get()) && stack.is(ModBlocks.MICRO_SUN.get().asItem())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            summon(level, pos, player.getUUID());
        }
    }

    // ---- Essence Condenser ----

    public static void feed(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack, Player player) {
        BooleanProperty slot = null;
        int need = 0;
        if (stack.is(Endgame.WORLD_ESSENCE.get())) { slot = CondenserBlock.WORLD; need = WORLD_PER_UNIVERSAL; }
        else if (stack.is(Endgame.GROVE_ESSENCE.get())) { slot = CondenserBlock.GROVE; need = GROVE_PER_UNIVERSAL; }
        else if (stack.is(Endgame.TERRA_ESSENCE.get())) { slot = CondenserBlock.TERRA; need = TERRA_PER_UNIVERSAL; }
        if (slot == null || state.getValue(slot)) {
            player.sendOverlayMessage(Component.translatable("message.darktorch.condenser",
                    mark(state, CondenserBlock.WORLD), WORLD_PER_UNIVERSAL, mark(state, CondenserBlock.GROVE), GROVE_PER_UNIVERSAL,
                    mark(state, CondenserBlock.TERRA), TERRA_PER_UNIVERSAL));
            return;
        }
        if (stack.getCount() < need && !player.getAbilities().instabuild) {
            player.sendOverlayMessage(Component.translatable("message.darktorch.condenser_needs", need, stack.getHoverName()));
            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.6f, 1.4f);
            return;
        }
        if (!player.getAbilities().instabuild) stack.shrink(need);
        state = state.setValue(slot, true);
        int charges = CondenserBlock.charges(state);
        double x = pos.getX() + 0.5, y = pos.getY() + 1.1, z = pos.getZ() + 0.5;
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0f, 0.8f + charges * 0.2f);
        level.sendParticles(ParticleTypes.ENCHANT, x, y, z, 40, 0.5, 0.5, 0.5, 1.0);
        if (charges < 3) {
            level.setBlockAndUpdate(pos, state);
            return;
        }
        // All three in: it condenses with a flash, a chime and a shower of light, and spits the essence up.
        level.setBlockAndUpdate(pos, state.setValue(CondenserBlock.WORLD, false).setValue(CondenserBlock.GROVE, false).setValue(CondenserBlock.TERRA, false));
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 1.2f);
        level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 0.6f);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.3, z, 80, 0.1, 0.1, 0.1, 0.35);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 0.3, z, 60, 0.3, 0.3, 0.3, 0.6);
        ItemEntity out = new ItemEntity(level, x, y + 0.2, z, new ItemStack(Endgame.UNIVERSAL_ESSENCE.get()));
        out.setDeltaMovement(0, 0.35, 0);
        out.setGlowingTag(true);
        level.addFreshEntity(out);
    }

    private static String mark(BlockState s, BooleanProperty p) {
        return s.getValue(p) ? "✔" : "✘";
    }

    // ---- Abaddon ----

    public static void summon(ServerLevel level, BlockPos pos) {
        summon(level, pos, null);
    }

    public static void summon(ServerLevel level, BlockPos pos, java.util.UUID summoner) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        // A crown of lightning, a shockwave of void and light, and the sky opening, heard world-wide.
        var boltType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"));
        for (int i = 0; i < 5; i++) {
            if (boltType.create(level, EntitySpawnReason.TRIGGERED) instanceof LightningBolt bolt) {
                double a = i * Math.PI * 2 / 4;
                bolt.setPos(i == 4 ? x : x + Math.cos(a) * 4, pos.getY(), i == 4 ? z : z + Math.sin(a) * 4);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 160, 0.2, 0.2, 0.2, 0.7);
        level.sendParticles(ModParticles.VOID_FOG.get(), x, y, z, 160, 1.5, 1.5, 1.5, 0.15);
        level.globalLevelEvent(1038, pos, 0);   // the end portal's opening, heard world-wide
        level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 3.0f, 0.5f);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0f, 0.5f);
        Abaddon boss = Endgame.ABADDON.get().create(level, EntitySpawnReason.TRIGGERED);
        if (boss == null) return;
        boss.setPos(x, pos.getY(), z);
        boss.setSummoner(summoner);
        boss.setSanctum(pos);
        level.addFreshEntity(boss);
    }

    // ---- Worn gear ----

    private static void wear(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && player.tickCount % 10 == 0) {
            Worn.oneOfEach(player);
            io.github.alexlacy.darktorch.armor.DarkArmor.refreshLooks(player);
        }
        boolean curioWings = Worn.inCurios(player, Endgame.DIVINE_WINGS.get());
        glideFromCurios(player, curioWings && !player.getItemBySlot(EquipmentSlot.CHEST).is(Endgame.DIVINE_WINGS.get()));
        if (!(player.level() instanceof ServerLevel level)) return;
        boolean flame = Worn.has(player, Endgame.HALO_OF_FLAME.get(), EquipmentSlot.HEAD), abyss = Worn.has(player, Endgame.ABYSSAL_HALO.get(), EquipmentSlot.HEAD);
        boolean wings = curioWings || player.getItemBySlot(EquipmentSlot.CHEST).is(Endgame.DIVINE_WINGS.get());
        wings(player, wings);
        int t = player.tickCount;
        if (wings && player.getAbilities().flying && t % 3 == 0)
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.1, player.getZ(), 1, 0.25, 0.1, 0.25, 0.0);
        if (t % 10 != 0) return;
        if (t % 20 == 0 && player.getOffhandItem().is(Endgame.EYE_OF_THE_OPHANIM.get())) {
            // The Eye of the Ophanim sees every monster nearby, through walls and darkness.
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24), e -> e instanceof Enemy && e.isAlive()))
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false), player);
        }
        double hx = player.getX(), hy = player.getY() + player.getBbHeight() + 0.35, hz = player.getZ();
        if (flame) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 260, 0, true, false, true));
            for (int i = 0; i < 10; i++) {
                double a = (t / 10 + i) * Math.PI * 2 / 10;
                level.sendParticles(ParticleTypes.FLAME, hx + Math.cos(a) * 0.4, hy, hz + Math.sin(a) * 0.4, 1, 0, 0, 0, 0);
            }
            if (t % 20 == 0) {
                // Monsters that come close catch fire.
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5), e -> e instanceof Enemy)) {
                    if (e.getRemainingFireTicks() <= 0) {
                        e.igniteForSeconds(4);
                        level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + 1, e.getZ(), 10, 0.3, 0.5, 0.3, 0.05);
                    }
                }
            }
        }
        if (abyss) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
            for (int i = 0; i < 6; i++) {
                double a = (t / 10 + i) * Math.PI * 2 / 6;
                level.sendParticles(ModParticles.VOID_MOTE.get(), hx + Math.cos(a) * 0.4, hy, hz + Math.sin(a) * 0.4, 1, 0, 0, 0, 0);
            }
        }
    }

    private static final net.minecraft.resources.Identifier CURIO_GLIDE = net.minecraft.resources.Identifier.fromNamespaceAndPath(io.github.alexlacy.darktorch.DarkTorchMod.MODID, "divine_wings_curio");

    /**
     * Worn in a Curios slot the wings have no chest slot to glide from, so they lend the gliding attribute
     * instead (on both sides, so the client starts the glide as the server does).
     */
    private static void glideFromCurios(Player player, boolean on) {
        var glide = player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.GLIDING_FLIGHT);
        if (glide == null) return;
        boolean has = glide.hasModifier(CURIO_GLIDE);
        if (on && !has) glide.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(CURIO_GLIDE, 1.0,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        else if (!on && has) glide.removeModifier(CURIO_GLIDE);
    }

    /** Divine Wings let you fly; taking them off takes the flight away (unless something else gave it). */
    private static void wings(Player player, boolean wearing) {
        var abilities = player.getAbilities();
        boolean granted = player.getPersistentData().contains(WING_FLIGHT);
        if (wearing && !abilities.mayfly) {
            abilities.mayfly = true;
            player.getPersistentData().putBoolean(WING_FLIGHT, true);
            player.onUpdateAbilities();
            player.level().playSound(null, player, SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.4f, 1.6f);
        } else if (!wearing && granted) {
            player.getPersistentData().remove(WING_FLIGHT);
            if (!player.isCreative() && !player.isSpectator()) {
                abilities.mayfly = false;
                abilities.flying = false;
                player.onUpdateAbilities();
            }
        }
    }
}
