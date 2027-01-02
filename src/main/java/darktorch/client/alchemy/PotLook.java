package darktorch.client.alchemy;

import darktorch.DarkTorchMod;
import darktorch.alchemy.Alchemy;
import darktorch.alchemy.Heat;
import darktorch.alchemy.PotBlockEntity;
import darktorch.alchemy.Virtue;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** The colour of what's in a pot, what comes off it, and the faint bubbling of any cauldron of water over a fire. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class PotLook {
    private PotLook() {}

    @SubscribeEvent
    static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Alchemy.STEAM.get(), s -> new PotSteam.Provider(null, s));
        for (Virtue v : Virtue.values()) event.registerSpriteSet(Alchemy.steam(v), s -> new PotSteam.Provider(v, s));
    }

    @SubscribeEvent
    static void tints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return 0xFF3F76E4;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                int water = BiomeColors.getAverageWaterColor(level, pos) & 0xFFFFFF;
                return 0xFF000000 | (level.getBlockEntity(pos) instanceof PotBlockEntity pot ? pot.colour(water) : water);
            }
        }), Alchemy.POT.get());
    }

    // ---- The first nudge ----

    /** How far round the player cauldrons are looked for, and how many places are tried each tick. */
    private static final int NEAR = 12, TRIES = 160;
    /** Cauldrons of water over a fire that have been seen near. */
    private static final Set<BlockPos> HOT = new HashSet<>();

    private static boolean hot(ClientLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER_CAULDRON) && Heat.under(level, pos) != Heat.NONE;
    }

    @SubscribeEvent
    static void leaves(ClientPlayerNetworkEvent.LoggingOut event) {
        HOT.clear();
    }

    /** Any cauldron of water with a fire under it bubbles and steams a little, so that whoever sets one there sees at once that it's cooking. */
    @SubscribeEvent
    static void nudge(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.isPaused()) return;
        RandomSource r = level.getRandom();
        BlockPos me = mc.player.blockPosition();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int i = 0; i < TRIES; i++) {
            q.set(me.getX() + r.nextInt(NEAR * 2 + 1) - NEAR, me.getY() + r.nextInt(13) - 6, me.getZ() + r.nextInt(NEAR * 2 + 1) - NEAR);
            if (hot(level, q)) HOT.add(q.immutable());
        }
        // Whatever they're looking at is looked at first: the one they've only just put down.
        if (mc.hitResult instanceof BlockHitResult hit) for (BlockPos p : new BlockPos[] {hit.getBlockPos(), hit.getBlockPos().above()}) if (hot(level, p)) HOT.add(p.immutable());
        HOT.removeIf(p -> !p.closerThan(me, NEAR * 2) || !hot(level, p));
        for (BlockPos p : HOT) {
            double top = p.getY() + PotBlockEntity.surface(level.getBlockState(p));
            if (r.nextInt(7) == 0) level.addParticle(ParticleTypes.BUBBLE_POP, p.getX() + 0.22 + r.nextDouble() * 0.56, top + 0.03, p.getZ() + 0.22 + r.nextDouble() * 0.56, 0, 0.01, 0);
            if (r.nextInt(16) == 0) level.addParticle(Alchemy.STEAM.get(), p.getX() + 0.25 + r.nextDouble() * 0.5, top + 0.05, p.getZ() + 0.25 + r.nextDouble() * 0.5, 0, 0, 0);
            if (r.nextInt(50) == 0) level.playLocalSound(p, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.35f, 0.6f + r.nextFloat() * 0.4f, false);
        }
    }
}
