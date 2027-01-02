package darktorch.client;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Sodium builds chunks itself, so the Abyss's darkness reaches its chunk builder through hooks written by hand
 * (mixin/client/sodium). If a Sodium version has renamed what they hook, they are left off rather than stopping
 * the game: light then reaches Sodium darkened through the game's own light arrays
 * (LightEngineMixin), and only the shading of each face by the darkness in front of it is lost. The player is told once, ten seconds into their first world.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class SodiumCheck {
    private SodiumCheck() {}

    private static final String PIPELINE = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", SLICE = "net.caffeinemc.mods.sodium.client.world.LevelSlice",
            COLOUR = "net.caffeinemc.mods.sodium.api.util.ColorARGB";
    /** How long in a world before looking: by then Sodium's classes are all loaded. */
    static final int WAIT = 200;

    private static boolean told;
    private static int in;

    /** What the hooks in mixin/client/sodium need from Sodium and it doesn't have: their targets, as the mixins name them. */
    public static List<String> missing() {
        List<String> out = new ArrayList<>();
        has(out, PIPELINE, "renderModel", BlockStateModel.class, BlockState.class, BlockPos.class, BlockPos.class);
        has(out, PIPELINE, "processQuad", (Class<?>) null);
        has(out, PIPELINE, "bufferQuad");
        has(out, COLOUR, "toABGR", int.class);
        has(out, SLICE, "getBrightness", LightLayer.class, BlockPos.class);
        has(out, SLICE, "getRawBrightness", BlockPos.class, int.class);
        return out;
    }

    /** Whether a class has a method of this name taking these (null: any one thing; none given: anything at all). */
    private static void has(List<String> out, String owner, String name, Class<?>... takes) {
        try {
            for (var m : Class.forName(owner, false, SodiumCheck.class.getClassLoader()).getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                if (takes.length == 0) return;
                Class<?>[] p = m.getParameterTypes();
                if (takes.length == 1 && takes[0] == null ? p.length == 1 : java.util.Arrays.equals(p, takes)) return;
            }
        } catch (Throwable t) {
            // The class itself is gone.
        }
        out.add(owner.substring(owner.lastIndexOf('.') + 1) + "." + name);
    }

    /** Looked at before any chunk is built, on the main thread. */
    @SubscribeEvent
    public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (ModList.get().isLoaded("sodium") && !missing().isEmpty()) darktorch.darkness.DarknessField.sodiumFallback = true;
        });
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (told || mc.player == null || mc.level == null || ++in < WAIT) return;
        told = true;
        if (!darktorch.darkness.DarknessField.sodiumFallback) return;
        List<String> missing = missing();
        String version = ModList.get().getModContainerById("sodium").map(c -> c.getModInfo().getVersion().toString()).orElse("?");
        DarkTorchMod.LOGGER.warn("Dark Torch doesn't support Sodium {}: what Dark Torch hooks has changed: {}. The Abyss falls back to a simpler darkness.", version, missing);
        mc.player.sendSystemMessage(Component.translatable("darktorch.sodium.unsupported", version).withStyle(ChatFormatting.GRAY));
    }
}
