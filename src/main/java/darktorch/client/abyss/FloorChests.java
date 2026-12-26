package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.FloorChestBlock;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Draws the floors' chests: the game's own, with a picture for each wood, named for its block. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FloorChests extends ChestRenderer<FloorChestBlock.Entity> {
    private FloorChests(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AbyssBlocks.FLOOR_CHEST_ENTITY.get(), FloorChests::new);
    }

    @Override
    protected SpriteId getCustomSprite(FloorChestBlock.Entity chest, ChestRenderState state) {
        Block block = chest.getBlockState().getBlock();
        // The one in Da'at that isn't there looks like the ones that are.
        String name = block == AbyssBlocks.DOUBT_CHEST.get() ? "plain_chest" : BuiltInRegistries.BLOCK.getKey(block).getPath();
        return Sheets.CHEST_MAPPER.apply(DarkTorchMod.id(name + (state.type == ChestType.SINGLE ? "" : "_" + state.type.getSerializedName())));
    }
}
