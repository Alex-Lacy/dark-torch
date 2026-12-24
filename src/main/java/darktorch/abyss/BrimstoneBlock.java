package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Hot crust: nothing for the first two seconds, then it burns for as long as you stay. */
public class BrimstoneBlock extends Block {
    private static final int GRACE = 40, EVERY = 20;
    private static final String SINCE = "darktorch_brimstone_since", LAST = "darktorch_brimstone_last";

    public BrimstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel s && entity instanceof LivingEntity e && !(e instanceof Enemy)) stand(s, e);
        super.stepOn(level, pos, state, entity);
    }

    /** One tick of standing on it. A hop doesn't start the count again; half a second off it does. */
    public static void stand(ServerLevel level, LivingEntity e) {
        CompoundTag data = e.getPersistentData();
        long now = level.getGameTime();
        if (now - data.getLongOr(LAST, -100) > 10) data.putLong(SINCE, now);
        data.putLong(LAST, now);
        long stood = now - data.getLongOr(SINCE, now);
        if (stood >= GRACE && (stood - GRACE) % EVERY == 0) e.hurtServer(level, level.damageSources().hotFloor(), 1);
    }
}
