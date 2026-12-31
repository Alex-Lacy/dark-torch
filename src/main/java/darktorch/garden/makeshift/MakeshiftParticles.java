package darktorch.garden.makeshift;

import darktorch.DarkTorchMod;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/** What flies off a makeshift. How each looks is in {@code client.Puffs}. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class MakeshiftParticles {
    private MakeshiftParticles() {}

    /** A broken stalk of straw, thrown out and dropping: what hay sneezes. */
    public static final SimpleParticleType STRAW = new SimpleParticleType(false);
    /** A flake of soot going the way it's thrown: what a dark one bursts into, and what is shaken off a wet one. */
    public static final SimpleParticleType SOOT_PUFF = new SimpleParticleType(false);

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(Registries.PARTICLE_TYPE, DarkTorchMod.id("garden_makeshift_straw"), () -> STRAW);
        event.register(Registries.PARTICLE_TYPE, DarkTorchMod.id("garden_makeshift_soot_puff"), () -> SOOT_PUFF);
    }
}
