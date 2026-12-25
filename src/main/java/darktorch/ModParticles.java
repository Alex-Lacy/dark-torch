package darktorch;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    private ModParticles() {}

    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, DarkTorchMod.MODID);

    /** A mote of shadow drifting into a dark block. Its velocity is the offset to where it vanishes. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VOID_MOTE = PARTICLES.register("void_mote", () -> new SimpleParticleType(false));
    /** A wisp of black flame that sinks instead of rising. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DARK_FLAME = PARTICLES.register("dark_flame", () -> new SimpleParticleType(false));

    /**
     * A billow of black fog filling an abyssal core. Real geometry rather than a lighting trick, so the
     * core stays black under any shader pack: black is black however a pack lights it.
     */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VOID_FOG = PARTICLES.register("void_fog", () -> new SimpleParticleType(true));

    /** A flake or a billow of soot: what the Soot Jar makes. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOOT = PARTICLES.register("soot", () -> new SimpleParticleType(true));

    /** A page that has come loose from Hod. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LOOSE_PAGE = PARTICLES.register("loose_page", () -> new SimpleParticleType(false));

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
