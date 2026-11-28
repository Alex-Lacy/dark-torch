package io.github.alexlacy.darktorch.client;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModEntities;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Vanilla's sheep and creeper renderers, with the textures swapped for the dark or abyssal ones. */
final class DarkMobRenderers {
    private DarkMobRenderers() {}

    /** minecraft:textures/entity/x/y.png becomes darktorch:textures/entity/{kind}/x/y.png (baby textures follow along). */
    static Identifier swap(Identifier vanilla, String kind) {
        return DarkTorchMod.id(vanilla.getPath().replace("textures/entity/", "textures/entity/" + kind + "/"));
    }

    static final class Sheep extends SheepRenderer {
        private final String kind;

        Sheep(EntityRendererProvider.Context context, String kind) {
            super(context);
            this.kind = kind;
        }

        @Override
        public Identifier getTextureLocation(SheepRenderState state) {
            return swap(super.getTextureLocation(state), kind);
        }
    }

    static final class Creeper extends CreeperRenderer {
        private final String kind;

        Creeper(EntityRendererProvider.Context context, String kind) {
            super(context);
            this.kind = kind;
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState state) {
            return swap(super.getTextureLocation(state), kind);
        }
    }

    static final class Abaddon extends net.minecraft.client.renderer.entity.WitherBossRenderer {
        Abaddon(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.WitherRenderState state) {
            return swap(super.getTextureLocation(state), "abaddon");
        }
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(io.github.alexlacy.darktorch.endgame.Endgame.ABADDON.get(), Abaddon::new);
        event.registerEntityRenderer(ModEntities.DARK_SHEEP.get(), c -> new Sheep(c, "dark"));
        event.registerEntityRenderer(ModEntities.ABYSSAL_SHEEP.get(), c -> new Sheep(c, "abyssal"));
        event.registerEntityRenderer(ModEntities.DARK_CREEPER.get(), c -> new Creeper(c, "dark"));
        event.registerEntityRenderer(ModEntities.ABYSSAL_CREEPER.get(), c -> new Creeper(c, "abyssal"));
    }
}
