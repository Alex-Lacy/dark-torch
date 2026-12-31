package darktorch.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import darktorch.client.relic.Crayons;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A downloaded skin can't be read back once it's on the graphics card, so its pixels are kept as they come in, for whoever has to draw it in crayon. */
@Mixin(SkinTextureDownloader.class)
abstract class SkinTextureDownloaderMixin {
    @Inject(method = "registerTextureInManager", at = @At("HEAD"))
    private void darktorch$keep(ClientAsset.Texture texture, NativeImage skin, CallbackInfoReturnable<CompletableFuture<ClientAsset.Texture>> cir) {
        Crayons.keep(texture.texturePath(), skin);
    }
}
