package darktorch.abyss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Coming into Hod: the cloud over it lets whoever falls through it down slowly, because the floors under it are close and there's no seeing them. */
final class Hod {
    private Hod() {}

    private static final int LASTS = 30, EVERY = 5;
    /** It lets go this far down, so that a great hall is still a drop. */
    private static final int ENDS = HodMap.TOP - HodMap.BAND * HodMap.STOREY;

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % EVERY != 0) return;
        for (ServerPlayer p : level.players())
            if (AbyssRules.slab(p) == AbyssMap.HOD && p.getY() > ENDS && !p.onGround() && !p.getAbilities().flying && !p.isSpectator()) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, LASTS, 0, true, false));
    }
}
