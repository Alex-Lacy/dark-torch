package darktorch.garden.yard;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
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

/** Asking a child to play, by using a slide or a perch with an empty hand: the nearest who can comes to it. A bell brings every one of them home, whatever they're doing. Gates are the hoop's: see {@link YardToys}. */
final class Asks {
    private Asks() {}

    static void used(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        ServerLevel level = p.level();
        if (!e.getItemStack().isEmpty() || p.isSecondaryUseActive() || level.getBlockState(e.getPos()).getMenuProvider(level, e.getPos()) != null || !asked(level, p, e.getPos())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    /** A bell's rung, by a hand, an arrow or a wire. Children ring them too, and that's only a game. */
    static void rung(VanillaGameEvent e) {
        if (!e.getVanillaEvent().is(GameEvent.BLOCK_CHANGE) || !(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos at = BlockPos.containing(e.getEventPosition());
        if (!(level.getBlockState(at).getBlock() instanceof BellBlock) || RINGS.equals(at)) return;
        Lives lives = Lives.of(level.getServer());
        Entity by = e.getCause() instanceof Projectile p && p.getOwner() != null ? p.getOwner() : e.getCause();
        if (by instanceof ServerPlayer p) comeHome(lives, p.getUUID());
        // Nobody's hand is on a wire: it's for whoever's yard it's in.
        else if (by == null) lives.all().stream().map(l -> l.owner).distinct().filter(o -> lives.inYard(o, level, at)).toList().forEach(o -> comeHome(lives, o));
    }

    /** The bell a child is ringing now. */
    static BlockPos RINGS = BlockPos.ZERO.below(9999);

    static void comeHome(Lives lives, UUID owner) {
        for (Life l : lives.ofOwner(owner)) {
            YardChild c = lives.body(l);
            if (l.where() == Life.Where.GUEST) lives.goesHome(l);
            else if (l.where() == Life.Where.HOME && c != null && c.awake() && !FieldDay.in(c)) c.comesHome();
        }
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
        for (YardChild c : near) if (c.asked(level, what, to)) {
            // A kind one won't come without somebody.
            if (c.temperament() == Temperament.KIND) near.stream().filter(o -> o != c && o.free()).findFirst().ifPresent(o -> o.starts(List.of(Moves.beside(x -> c.position(), 0.8, 2), Steps.doing(Acts.WAVE, 24, to), Moves.beside(x -> to, 0.8, 4), Steps.doing(Acts.CLAP, 40, to)), null));
            return true;
        }
        return false;
    }
}
