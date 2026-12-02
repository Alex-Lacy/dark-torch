package io.github.alexlacy.darktorch.entity;

import io.github.alexlacy.darktorch.ModConfigs;
import io.github.alexlacy.darktorch.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Natural spawning of the dark mobs (a small share of ordinary sheep and creepers spawn as their dark
 * kin instead, so they turn up wherever those do, including Dominion's own spawn rules) and the fire a
 * dark creeper's blast leaves behind.
 */
public final class MobEvents {
    private MobEvents() {}

    public static void register(IEventBus gameBus) {
        // Low priority: another mod's swap for the same spawn (Dominion's biome token mobs) goes first, and wins.
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOW, MobEvents::finalizeSpawn);
        gameBus.addListener(MobEvents::detonate);
        gameBus.addListener(MobEvents::tick);
    }

    private static final net.minecraft.resources.Identifier VANILLA_SHEEP = net.minecraft.resources.Identifier.withDefaultNamespace("sheep"),
            VANILLA_CREEPER = net.minecraft.resources.Identifier.withDefaultNamespace("creeper");

    private static void finalizeSpawn(FinalizeSpawnEvent event) {
        EntitySpawnReason reason = event.getSpawnType();
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) return;
        // Something else has already swapped this spawn for a mob of its own: one spawn, one mob.
        if (event.isSpawnCancelled()) return;
        Mob mob = event.getEntity();
        // Only the vanilla sheep and creeper themselves: another mod's mob built on the same class (Dominion's
        // token creepers are plain Creepers of their own type) is never swapped away.
        var typeId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        boolean sheep = typeId.equals(VANILLA_SHEEP), creeper = typeId.equals(VANILLA_CREEPER);
        if (!sheep && !creeper) return;
        ServerLevelAccessor level = event.getLevel();
        BlockPos pos = mob.blockPosition();
        var random = mob.getRandom();
        EntityType<? extends Mob> swap = null;
        if (sheep) {
            boolean gloom = level.getBiome(pos).is(Biomes.DARK_FOREST) || level.getBiome(pos).is(Biomes.PALE_GARDEN);
            double k = gloom ? 4 : 1;
            double roll = random.nextDouble();
            if (roll < ModConfigs.ABYSSAL_SHEEP_CHANCE.get() * k) swap = ModEntities.ABYSSAL_SHEEP.get();
            else if (roll < (ModConfigs.ABYSSAL_SHEEP_CHANCE.get() + ModConfigs.DARK_SHEEP_CHANCE.get()) * k) swap = ModEntities.DARK_SHEEP.get();
        } else {
            double roll = random.nextDouble();
            if (pos.getY() < 0 && roll < ModConfigs.ABYSSAL_CREEPER_CHANCE.get()) swap = ModEntities.ABYSSAL_CREEPER.get();
            else if (random.nextDouble() < ModConfigs.DARK_CREEPER_CHANCE.get()) swap = ModEntities.DARK_CREEPER.get();
        }
        if (swap == null) return;
        Mob kin = swap.create(level.getLevel(), reason);
        if (kin == null) return;
        kin.setPos(mob.getX(), mob.getY(), mob.getZ());
        kin.setYRot(mob.getYRot());
        if (mob.isBaby()) kin.setBaby(true);
        event.setSpawnCancelled(true);
        level.addFreshEntity(kin);
    }

    /** Fire to light once the blast has cleared the blocks: (level, position, fire). */
    private record Pending(ServerLevel level, BlockPos pos, Block fire) {}

    private static final int MAX_FIRES = 8;
    private static final List<Pending> PENDING = new ArrayList<>();

    private static void detonate(ExplosionEvent.Detonate event) {
        if (!(event.getExplosion().getDirectSourceEntity() instanceof DarkCreeper creeper)) return;
        ServerLevel level = event.getExplosion().level();
        var random = level.getRandom();
        // About a third of the crater, like a fiery explosion, but never more than a handful of fires: each
        // one is a lasting source of darkness (abyssal fire a blackout core), so a crater shouldn't be a void.
        java.util.List<BlockPos> crater = new ArrayList<>(event.getAffectedBlocks());
        java.util.Collections.shuffle(crater, new java.util.Random(random.nextLong()));
        int fires = Math.min(MAX_FIRES, crater.size() / 3);
        for (int i = 0; i < crater.size() && fires > 0; i++) {
            PENDING.add(new Pending(level, crater.get(i).immutable(), creeper.fire()));
            fires--;
        }
    }

    private static void tick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        for (Pending p : PENDING) {
            BlockState fire = p.fire instanceof io.github.alexlacy.darktorch.block.DarkFireBlock dark ? dark.placement(p.level, p.pos) : p.fire.defaultBlockState();
            if (p.level.getBlockState(p.pos).isAir() && fire.canSurvive(p.level, p.pos)) p.level.setBlockAndUpdate(p.pos, fire);
        }
        PENDING.clear();
    }
}
