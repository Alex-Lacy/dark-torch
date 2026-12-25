package darktorch.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import darktorch.client.abyss.HodSight;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** In Hod, only the rooms that can be seen into are drawn. The game's own list of what's in sight is left as it is. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @ModifyExpressionValue(method = "extractSectionDrawGroups", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelRenderer;visibleSections:Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<RenderSection> darktorch$rooms(ObjectArrayList<RenderSection> all) {
        return HodSight.filter(all);
    }
}
