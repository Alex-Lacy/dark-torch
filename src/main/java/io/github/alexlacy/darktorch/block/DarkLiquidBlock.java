package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Dark water and dark lava. Only still (source) blocks drink light, so a pool darkens round it but a
 * flowing stream doesn't keep re-casting its shadow as it moves. Dark lava burns like lava.
 */
public class DarkLiquidBlock extends LiquidBlock implements DarkSource {
    private final Block twin;
    private final int strength;
    private final boolean burns;

    public DarkLiquidBlock(FlowingFluid fluid, Block twin, int strength, boolean burns, Properties properties) {
        super(fluid, properties);
        this.twin = twin;
        this.strength = strength;
        this.burns = burns;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public int absorption(BlockState state, int twinEmission) {
        return state.getValue(LEVEL) == 0 ? strength : 0;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean past) {
        super.entityInside(state, level, pos, entity, effects, past);
        if (burns) {
            effects.apply(InsideBlockEffectType.LAVA_IGNITE);
            if (level instanceof net.minecraft.server.level.ServerLevel sl)
                effects.runAfter(InsideBlockEffectType.LAVA_IGNITE, e -> e.hurtServer(sl, sl.damageSources().lava(), 4.0f));
        }
    }
}
