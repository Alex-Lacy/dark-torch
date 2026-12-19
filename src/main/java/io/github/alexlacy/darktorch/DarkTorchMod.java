package io.github.alexlacy.darktorch;

import com.mojang.logging.LogUtils;
import io.github.alexlacy.darktorch.block.Absorption;
import io.github.alexlacy.darktorch.darkness.DarknessEvents;
import io.github.alexlacy.darktorch.loot.DarknessDrops;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Dark Torch: a dark twin of every light source, which drinks as much light as its twin gives out.
 * Works on its own; with Dominion installed, biome token mobs always drop Darkness Matter.
 */
@Mod(DarkTorchMod.MODID)
public class DarkTorchMod {
    public static final String MODID = "darktorch";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DarkTorchMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SYNCED, ModConfigs.SPEC);
        ModBlocks.register(modBus);
        ModParticles.register(modBus);
        ModSounds.register(modBus);
        BucketRecipe.register(modBus);
        io.github.alexlacy.darktorch.endgame.CondensingRecipe.register(modBus);
        io.github.alexlacy.darktorch.endgame.CondenserBlockEntity.register(modBus);
        ModEntities.register(modBus);
        DarkFluids.register(modBus);
        io.github.alexlacy.darktorch.endgame.Endgame.register(modBus, NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.armor.DarkArmor.register(modBus, NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.entity.MobEvents.register(NeoForge.EVENT_BUS);
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModConfigEvent.Loading.class, ModConfigs::onConfig);
        modBus.addListener(ModConfigEvent.Reloading.class, ModConfigs::onConfig);
        DarknessEvents.register(NeoForge.EVENT_BUS);
        DarknessDrops.register(NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.darkness.SingularityEvents.register(NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.endgame.SoilHarvest.register(NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.abyss.Abyss.register(modBus, NeoForge.EVENT_BUS);
        io.github.alexlacy.darktorch.gametest.DarkTorchGameTests.register(modBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Absorption.bake();
            DarkFluids.interactions();
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
