package darktorch.garden.yard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/** Asking a child to play, by using a slide or a perch with an empty hand: the nearest who can comes to it. A bell brings every one of them home. Gates are the hoop's: see {@link YardToys}. */
final class Asks {
    private Asks() {}

    private static final int WATCHES = 40;

    static void used(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        ServerLevel level = p.level();
        if (level.getBlockState(e.getPos()).getBlock() instanceof BellBlock) {
            Lives lives = Lives.of(level.getServer());
            for (Life l : lives.ofOwner(p.getUUID())) {
                YardChild c = lives.body(l);
                if (l.where() == Life.Where.GUEST) lives.goesHome(l);
                else if (l.where() == Life.Where.HOME && c != null && c.awake()) c.play(level, YardChild.Play.HOME);
            }
            return;
        }
        if (!e.getItemStack().isEmpty() || p.isSecondaryUseActive() || level.getBlockState(e.getPos()).getMenuProvider(level, e.getPos()) != null || !asked(level, p, e.getPos())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    /** True if that's something to play on and somebody's coming. */
    static boolean asked(ServerLevel level, ServerPlayer by, BlockPos on) {
        Lives lives = Lives.of(level.getServer());
        Life.Spot yard = lives.yard(by.getUUID());
        if (yard == null || !Lives.inYard(yard, level, on)) return false;
        Playthings all = Playthings.round(level, yard.at());
        for (Playthings.Slide s : all.slides()) if (under(s.head(), on) || s.steps().stream().anyMatch(v -> under(v, on))) return comes(level, by, YardChild.Play.SLIDE, s.head());
        for (Playthings.Perch s : all.perches()) if (under(s.top(), on)) return comes(level, by, YardChild.Play.PERCH, s.top());
        return false;
    }

    private static boolean under(@Nullable Vec3 feet, BlockPos block) {
        return feet != null && BlockPos.containing(feet.add(0, -0.1, 0)).equals(block);
    }

    private static boolean comes(ServerLevel level, ServerPlayer by, YardChild.Play what, Vec3 to) {
        List<YardChild> near = level.getEntitiesOfClass(YardChild.class, AABB.ofSize(to, 40, 20, 40), c -> c.awake() && c.isAlive() && !c.airborne() && by.getUUID().equals(c.owner()) && c.playing() != YardChild.Play.GAME).stream()
                .sorted(Comparator.comparingDouble(c -> c.distanceToSqr(to))).toList();
        for (YardChild c : near) if (c.asked(level, what, to, c.temperament() == Temperament.SHY ? WATCHES : 0)) return true;
        return false;
    }
}
