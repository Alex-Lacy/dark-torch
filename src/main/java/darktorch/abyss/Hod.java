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
    /** It lets go this far down, or at the first landing. */
    private static final int ENDS = HodMap.TOP - HodMap.BAND * HodMap.STOREY;

    /** Those who have come in through the cloud and not yet had anything under their feet. */
    private static final java.util.Set<java.util.UUID> FALLING = new java.util.HashSet<>();

    /** Where somebody going down into Hod comes out, in the coordinates all floors share: over a great hall, while the cloud hides that they've been moved. Null if they aren't, or shouldn't be. */
    static double @org.jspecify.annotations.Nullable [] landing(ServerLevel level, net.minecraft.world.entity.Entity e, int to) {
        AbyssMap map = AbyssLight.map(level);
        int from = Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ()));
        if (to != AbyssMap.HOD || from >= to || map == null || e instanceof net.minecraft.world.entity.LivingEntity l && l.onClimbable()) return null;
        var v = Slabs.virtual(e.position());
        return map.hod.landing(v.x, v.z);
    }

    static void falling(net.minecraft.world.entity.Entity e) {
        if (e instanceof ServerPlayer) FALLING.add(e.getUUID());
        e.getIndirectPassengers().forEach(Hod::falling);
    }

    /** Whoever comes down a chute lands on what came down it before them. */
    static void lands(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        var e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || HodMap.storey(e.getBlockY()) != HodMap.STOREYS - 1 || Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) != AbyssMap.HOD) return;
        AbyssMap map = AbyssLight.map(level);
        if (map == null || map.hod.chuteAt(Slabs.virtualX(e.getBlockX()), Slabs.virtualZ(e.getBlockZ())) == null) return;
        if (event.getDistance() > 6) level.playSound(null, e.blockPosition(), net.minecraft.sounds.SoundEvents.CHISELED_BOOKSHELF_INSERT, net.minecraft.sounds.SoundSource.BLOCKS, 1.5f, 0.6f);
        event.setDistance(0);
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % EVERY != 0) return;
        if (FALLING.isEmpty()) return;
        FALLING.removeIf(id -> !(level.getPlayerByUUID(id) instanceof ServerPlayer p) || p.onGround() || AbyssRules.slab(p) != AbyssMap.HOD || p.getY() <= ENDS);
        for (ServerPlayer p : level.players())
            if (FALLING.contains(p.getUUID()) && !p.getAbilities().flying && !p.isSpectator()) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, LASTS, 0, true, false));
    }
}
