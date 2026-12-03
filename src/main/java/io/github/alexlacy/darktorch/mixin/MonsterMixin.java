package io.github.alexlacy.darktorch.mixin;

import io.github.alexlacy.darktorch.ModConfigs;
import io.github.alexlacy.darktorch.darkness.DarknessField;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Darkness ignores the sky light spawn rule. Where any darkness lies, a monster's spawn light check
 * skips the sky light roll and judges the raw brightness by block light alone, so a spot in darkness
 * with no block light left is like vanilla night under a roof, by day too. Block light (after darkness)
 * still counts exactly as vanilla, so real light that outshines the darkness lights the spot back up.
 * Every other spawn rule (ground, room, difficulty, caps) is untouched.
 */
@Mixin(Monster.class)
abstract class MonsterMixin {
    @Inject(method = "isDarkEnoughToSpawn", at = @At("HEAD"), cancellable = true)
    private static void darktorch$darkEnough(ServerLevelAccessor level, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfigs.absorbSkyLight()) return;
        DarknessField field = DarknessField.of(level.getLevel());
        if (field.at(pos) < 1) return;
        cir.setReturnValue(darktorch$check(level, pos, random));
    }

    @Unique
    private static boolean darktorch$check(ServerLevelAccessor level, BlockPos pos, RandomSource random) {
        DimensionType dim = level.dimensionType();
        int block = level.getBrightness(LightLayer.BLOCK, pos);
        int limit = dim.monsterSpawnBlockLightLimit();
        if (limit < 15 && block > limit) return false;
        return block <= dim.monsterSpawnLightTest().sample(random);
    }
}
