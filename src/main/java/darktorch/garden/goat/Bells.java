package darktorch.garden.goat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * An ordinary bell, used on a goat that has done enough for one. The first time it only rings and says what it would do; the second, soon after, the goat takes it for
 * good. {@link Fold#bells} is what becomes of them, and this is how that's asked for and what's seen of it.
 */
final class Bells {
    private Bells() {}

    /** Ticks in which a second use counts. */
    static final int ASKS = 200;
    /** Ticks into it: when it shrugs its blanket off on to the post, and all of it. And by when the kid has come in any case. */
    private static final int SHRUGS = 24, OFF = 40, LONG = 100, LATEST = 600;
    /** Ticks the kid has to get to the post in, and for each hop. */
    private static final int FETCHES = 90, HOP = 15;

    private record Ask(UUID goat, int until) {}

    private static final Map<UUID, Ask> ASKED = new HashMap<>();

    static void clear() {
        ASKED.clear();
    }

    static void uses(PlayerInteractEvent.EntityInteract e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().is(Items.BELL) || !(e.getTarget() instanceof Kid kid) || !(e.getEntity() instanceof ServerPlayer p) || p.isSecondaryUseActive() || !uses(p, kid)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** False if the bell has nothing to do with this one now, or it has something to lick off first. */
    static boolean uses(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        Fold fold = Fold.of(p.level().getServer());
        if (g == null || !g.owner.equals(p.getUUID()) || !fold.canBell(g) || Lick.body(fold, g.id) != kid || Lick.could(p, kid) || kid.heldBy() != null) return false;
        int now = p.level().getServer().getTickCount();
        Ask a = ASKED.remove(p.getUUID());
        if (a == null || !a.goat.equals(g.id) || now > a.until) {
            ASKED.put(p.getUUID(), new Ask(g.id, now + ASKS));
            kid.face(p);
            kid.play(Kid.Act.TILT);
            rings(kid);
            p.sendOverlayMessage(Component.translatable("garden_goat.bell"));
            return true;
        }
        if (fold.standing(p.getUUID()) >= Fold.STAND) picks(p, g);
        else takes(p, g, null);
        return true;
    }

    /**
     * Three stand in the fold already, so their owner says first which of the four will. The page asks, and whatever's answered goes to {@link #takes}. Until it can,
     * nothing happens: nobody goes from the fold without their owner's say.
     */
    private static void picks(ServerPlayer p, GoatRecord mother) {
        Page.opens(p);
    }

    /**
     * It takes the bell out of its owner's hand, or out of their pack if the page was between.
     *
     * @param stand which of all their elders, with this one, are to stand in the fold, three at most; null for all of them, when there's room
     * @return false, with nothing changed, if it can't
     */
    static boolean takes(ServerPlayer p, GoatRecord mother, @Nullable Set<UUID> stand) {
        ServerLevel level = p.level();
        Fold fold = Fold.of(level.getServer());
        ItemStack bell = bell(p);
        if (bell.isEmpty() || !mother.owner.equals(p.getUUID()) || !fold.canBell(mother) || !(Lick.body(fold, mother.id) instanceof Kid body)) return false;
        List<GoatRecord> elders = fold.elders(p.getUUID());
        if (stand == null ? fold.standing(p.getUUID()) >= Fold.STAND : stand.size() > Fold.STAND || elders.stream().anyMatch(g -> g.family.stands && !g.home() && !stand.contains(g.id))
                || stand.stream().anyMatch(id -> !id.equals(mother.id) && elders.stream().noneMatch(g -> g.id.equals(id)))) return false;
        if (stand != null) {
            for (GoatRecord g : elders) if (!stand.contains(g.id)) fold.stands(g, false);
            for (GoatRecord g : elders) if (stand.contains(g.id)) fold.stands(g, true);
        }
        body.changes(true);
        GoatRecord kid = fold.bells(p, mother, LATEST);
        bell.consume(1, p);
        boolean stays = stand == null || stand.contains(mother.id);
        GoatPost.Knotted post = level.getServer().getLevel(mother.post.dimension()) instanceof ServerLevel l && l.isLoaded(mother.post.pos()) && l.getBlockEntity(mother.post.pos()) instanceof GoatPost.Knotted k ? k : null;
        Moments.begins(new Moments.Moment(body, LONG, () -> {
            body.changes(false);
            if (!stays) fold.stands(mother, false);
            fetches(fold, p, kid, post);
        }).at(0, () -> {
            body.face(p);
            body.play(Kid.Act.TILT);
            rings(body);
        }).at(SHRUGS, () -> {
            body.play(Kid.Act.SHAKE_DRY);
            rings(body);
        }).at(OFF, () -> {
            body.changes(false);
            if (post != null) {
                post.drapes(mother.blanket, level.getGameTime() + LATEST);
                wool(level, post.getBlockPos());
            }
        }).at(SHRUGS + Kid.Act.SHAKE_DRY.ticks + 1, () -> body.play(Kid.Act.PROUD)));
        return true;
    }

    private static ItemStack bell(ServerPlayer p) {
        if (p.getMainHandItem().is(Items.BELL)) return p.getMainHandItem();
        Inventory all = p.getInventory();
        for (int i = 0; i < all.getContainerSize(); i++) if (all.getItem(i).is(Items.BELL)) return all.getItem(i);
        return ItemStack.EMPTY;
    }

    /** The kid comes in as any does, says who it is, and goes and gets the blanket off the post. */
    private static void fetches(Fold fold, ServerPlayer p, GoatRecord g, GoatPost.@Nullable Knotted post) {
        fold.views.now(g.id);
        if (!p.hasDisconnected()) fold.views.enters(g, p);
        if (post == null || post.isRemoved() || !(fold.views.kid(g.id) instanceof Kid kid)) {
            if (post != null) post.drapes(null, 0);
            return;
        }
        kid.bare(true);
        BlockPos to = post.getBlockPos();
        Moments.Moment m = new Moments.Moment(kid, FETCHES + 2, () -> {
            kid.bare(false);
            post.drapes(null, 0);
        });
        for (int t = 0; t < FETCHES; t += HOP) m.at(t, () -> {
            if (kid.busy() || kid.blockPosition().closerThan(to, 2.3)) return;
            List<BlockPos> way = Perches.path(kid, to.below());
            if (way == null || way.size() < 2 || !kid.hop(way.getFirst(), 0)) kid.hopToBest(q -> Math.abs(Math.sqrt(q.above().distSqr(to)) - 1.6), 8, Hop.PLAIN);
        });
        Moments.begins(m.at(FETCHES, () -> {
            kid.setYRot((float) Math.toDegrees(Math.atan2(kid.getX() - to.getX() - 0.5, to.getZ() + 0.5 - kid.getZ())));
            kid.bare(false);
            post.drapes(null, 0);
            wool((ServerLevel) kid.level(), to);
            kid.play(Kid.Act.PROUD);
        }));
    }

    private static void wool(ServerLevel level, BlockPos at) {
        level.playSound(null, at, SoundEvents.WOOL_PLACE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.8f, 1.2f);
    }

    /** Small and bright. */
    private static void rings(Kid kid) {
        kid.level().playSound(null, kid.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), kid.getSoundSource(), 0.5f, 1.9f);
    }
}
