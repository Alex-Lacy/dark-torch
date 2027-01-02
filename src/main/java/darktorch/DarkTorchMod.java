package darktorch;

import com.mojang.logging.LogUtils;
import darktorch.block.Absorption;
import darktorch.darkness.DarknessEvents;
import darktorch.loot.DarknessDrops;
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
        darktorch.music.MusicDiscs.init();
        ModSounds.register(modBus);
        BucketRecipe.register(modBus);
        darktorch.endgame.CondensingRecipe.register(modBus);
        darktorch.endgame.CondenserBlockEntity.register(modBus);
        ModEntities.register(modBus);
        darktorch.warden.GraveWardens.register(modBus);
        darktorch.music.MusicNet.register(modBus, NeoForge.EVENT_BUS);
        DarkFluids.register(modBus);
        darktorch.endgame.Endgame.register(modBus, NeoForge.EVENT_BUS);
        darktorch.armor.DarkArmor.register(modBus, NeoForge.EVENT_BUS);
        darktorch.companion.Companion.register(modBus, NeoForge.EVENT_BUS);
        darktorch.entity.MobEvents.register(NeoForge.EVENT_BUS);
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModConfigEvent.Loading.class, ModConfigs::onConfig);
        modBus.addListener(ModConfigEvent.Reloading.class, ModConfigs::onConfig);
        DarknessEvents.register(NeoForge.EVENT_BUS);
        DarknessDrops.register(NeoForge.EVENT_BUS);
        darktorch.darkness.SingularityEvents.register(NeoForge.EVENT_BUS);
        darktorch.endgame.SoilHarvest.register(NeoForge.EVENT_BUS);
        darktorch.abyss.Abyss.register(modBus, NeoForge.EVENT_BUS);
        darktorch.relic.Relics.register(modBus, NeoForge.EVENT_BUS);
        darktorch.king.King.register(modBus, NeoForge.EVENT_BUS);
        darktorch.court.Court.register(modBus, NeoForge.EVENT_BUS);
        darktorch.fight.Fights.register(modBus, NeoForge.EVENT_BUS);
        darktorch.alchemy.Alchemy.register(modBus, NeoForge.EVENT_BUS);
        darktorch.gametest.DarkTorchGameTests.register(modBus);
        darktorch.raziel.Raziel.register(modBus, container);
        darktorch.claude.ClaudeCommand.register(container); // after everything that uses Claude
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
