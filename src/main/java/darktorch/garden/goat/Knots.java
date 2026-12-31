package darktorch.garden.goat;

import darktorch.abyss.YourBook;
import darktorch.abyss.AbyssMap;
import darktorch.compat.Claims;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * Tying a goat to a post, letting it go and calling it back. Only one thing sends a goat away: its own thread, used on it. A knot that's
 * undone is only remembered while the world runs, so whatever goes wrong in between, it's tied again and the goat has stayed.
 */
final class Knots {
    /** Goats an owner may have. */
    static final int FLOCK = 3;
    /** Blocks: how far from the post its owner may go with a goat's thread in hand, with a little over for the edge. */
    private static final int LEASH = Idle.FOLD + 4;
    private final Fold fold;
    private final Views views;
    private final Set<UUID> loose = new HashSet<>();
    /** Ticks: a button still held down from undoing a knot doesn't tie it again. */
    private static final int HELD = 12;
    /** When each knot that's undone came undone. */
    private final java.util.Map<UUID, Long> since = new java.util.HashMap<>();

    Knots(Fold fold, Views views) {
        this.fold = fold;
        this.views = views;
    }

    boolean isLoose(UUID goat) {
        return loose.contains(goat);
    }

    boolean isLooseFor(UUID goat, Entity holder) {
        return loose.contains(goat) && fold.get(goat) instanceof GoatRecord g && g.owner.equals(holder.getUUID());
    }

    // ---- The post ----

    /** The post somebody has, or null. One recorded where there's no post now (made by command) doesn't count. */
    @Nullable GlobalPos post(MinecraftServer server, UUID owner) {
        for (GoatRecord g : fold.of(owner)) {
            if (g.post == null) continue;
            ServerLevel level = server.getLevel(g.post.dimension());
            if (level == null || !level.isLoaded(g.post.pos()) || level.getBlockState(g.post.pos()).getBlock() instanceof GoatPost) return g.post;
        }
        return null;
    }

    /** Thread used on a fence. */
    boolean ties(ServerPlayer p, BlockPos pos, ItemStack thread) {
        ServerLevel level = p.level();
        BlockState was = level.getBlockState(pos);
        if (!(was.getBlock() instanceof FenceBlock) || was.getBlock() instanceof GoatPost || Floors.at(level, Vec3.atCenterOf(pos)) != Floors.NONE || !p.mayBuild() || !level.mayInteract(p, pos) || !Claims.mayTake(level, pos, p.getUUID())
                || post(level.getServer(), p.getUUID()) != null) return false;
        level.setBlock(pos, Block.updateFromNeighbourShapes(Scapegoats.POST.get().withPropertiesOf(was), level, pos), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(pos) instanceof GoatPost.Knotted k)) return false;
        k.of(p.getUUID(), was.getBlock());
        thread.consume(1, p);
        level.playSound(null, pos, SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 1, 1);
        GlobalPos at = GlobalPos.of(level.dimension(), pos.immutable());
        List<GoatRecord> own = fold.of(p.getUUID());
        if (own.isEmpty()) arrives(p, at);
        for (GoatRecord g : own) {
            g.post = at;
            g.waits = null;
            views.tied(g, level);
        }
        fold.setDirty();
        k.reads();
        return true;
    }

    /** A blank kid, come to the post by itself. */
    private void arrives(ServerPlayer p, GlobalPos post) {
        GoatRecord g = Fold.blank(p);
        g.name = fold.named(p.getUUID());
        g.post = post;
        fold.add(g);
        views.enters(g, p);
    }

    /** The post has gone, by its owner's hand or any other way. The thread is theirs again, and the goats go about with them. */
    void undone(ServerLevel level, GoatPost.Knotted post) {
        for (GoatRecord g : post.owner == null ? List.<GoatRecord>of() : fold.of(post.owner)) {
            if (g.post == null || !g.post.equals(GlobalPos.of(level.dimension(), post.getBlockPos()))) continue;
            loose.remove(g.id);
            g.post = null;
            views.untied(g);
        }
        OldGoat.undone(fold, post.owner);
        gives(level.getServer(), post.owner);
        fold.setDirty();
    }

    private void gives(MinecraftServer server, UUID owner) {
        ServerPlayer p = server.getPlayerList().getPlayer(owner);
        ItemStack thread = new ItemStack(Scapegoats.THREAD.get());
        if (p == null) fold.owed.add(owner);
        else if (!p.getInventory().add(thread)) p.drop(thread, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    // ---- The knots ----

    /** Somebody has used the post. The knots have their say before the page does. */
    static void uses(PlayerInteractEvent.RightClickBlock e) {
        BlockState state = e.getLevel().getBlockState(e.getPos());
        if (!(state.getBlock() instanceof GoatPost) || !(e.getLevel().getBlockEntity(e.getPos()) instanceof GoatPost.Knotted k) || e.getHand() != InteractionHand.MAIN_HAND || !e.getEntity().getUUID().equals(k.owner)) return;
        UUID thread = GoatThread.of(e.getItemStack());
        int slot = GoatPost.slot(state, k, e.getHitVec()), knot = slot < 0 ? GoatPost.NONE : k.knot(slot);
        boolean sneaks = e.getEntity().isSecondaryUseActive(), unties = thread == null && sneaks && knot == GoatPost.RED, calls = thread == null && !sneaks && knot == GoatPost.WHITE;
        if (thread == null && !unties && !calls) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Knots knots = Fold.of(p.level().getServer()).views.knots;
        if (thread != null) {
            if (p.level().getServer().overworld().getGameTime() - knots.since.getOrDefault(thread, 0L) >= HELD) knots.reties(p.level().getServer(), thread);
        }
        else {
            if (!(k.at(slot) instanceof GoatRecord g)) return;
            if (unties) knots.unties(p, g);
            else knots.calls(p, g);
        }
        k.reads();
    }

    /** Its own thread, used on it. */
    static void uses(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Kid kid) || !(GoatThread.of(e.getItemStack()) instanceof UUID thread) || !thread.toString().equals(kid.record())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer p) Fold.of(p.level().getServer()).views.knots.sends(p, kid.goat());
    }

    /** True if the knot came undone. */
    boolean unties(ServerPlayer p, GoatRecord g) {
        Kid kid = views.kid(g.id);
        if (!g.owner.equals(p.getUUID()) || !g.home() || g.post == null || g.old || g.fixed() && !g.family.stands || loose.contains(g.id)) return false;
        if (goesTo(p, g) == Floors.NONE) {
            // The knot only pulls tighter, and the goat says no.
            p.level().playSound(null, g.post.pos(), SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 1, 0.7f);
            if (kid != null) {
                kid.face(p);
                kid.play(Kid.Act.SHAKE_HEAD);
                kid.playAmbientSound();
            }
            return false;
        }
        ItemStack thread = new ItemStack(Scapegoats.THREAD.get());
        thread.set(Scapegoats.OF.get(), g.id);
        loose.add(g.id);
        since.put(g.id, p.level().getServer().overworld().getGameTime());
        if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, thread);
        else if (!p.getInventory().add(thread)) {
            loose.remove(g.id);
            return false;
        }
        p.sendOverlayMessage(Component.translatable("garden_goat.let_go"));
        p.level().playSound(null, g.post.pos(), SoundEvents.LEAD_UNTIED, SoundSource.BLOCKS, 1, 1);
        if (kid != null) {
            kid.face(p);
            kid.play(Kid.Act.EAGER);
        }
        return true;
    }

    /** The knot is as it was, and it stays. */
    void reties(MinecraftServer server, UUID goat) {
        if (!loose.remove(goat)) return;
        GoatRecord g = fold.get(goat);
        if (g == null) return;
        takes(server, g);
        if (views.kid(goat) instanceof Kid kid) kid.play(Kid.Act.IDLE);
        if (g.post != null && server.getLevel(g.post.dimension()) instanceof ServerLevel level && level.isLoaded(g.post.pos())) level.playSound(null, g.post.pos(), SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 0.7f, 1.2f);
    }

    /** Its thread out of its owner's hands. */
    private static void takes(MinecraftServer server, GoatRecord g) {
        if (!(server.getPlayerList().getPlayer(g.owner) instanceof ServerPlayer p)) return;
        p.getInventory().clearOrCountMatchingItems(s -> g.id.equals(GoatThread.of(s)), false, -1, p.inventoryMenu.getCraftSlots());
        if (g.id.equals(GoatThread.of(p.containerMenu.getCarried()))) p.containerMenu.setCarried(ItemStack.EMPTY);
        // Put away in something that's still open.
        for (Slot s : p.containerMenu.slots) if (g.id.equals(GoatThread.of(s.getItem()))) s.set(ItemStack.EMPTY);
    }

    /** Something's opened: a goat's thread that was put away in there is gone, for its knot has been tied since. */
    static void opens(PlayerContainerEvent.Open e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Knots knots = Fold.of(p.level().getServer()).views.knots;
        for (Slot s : e.getContainer().slots) if (GoatThread.of(s.getItem()) instanceof UUID id && !knots.isLooseFor(id, p)) s.set(ItemStack.EMPTY);
    }

    private static boolean has(ServerPlayer p, UUID goat) {
        return p.getInventory().hasAnyMatching(s -> goat.equals(GoatThread.of(s))) || goat.equals(GoatThread.of(p.containerMenu.getCarried()));
    }

    /** Off it goes. True if it went. */
    boolean sends(ServerPlayer p, GoatRecord g) {
        int floor = goesTo(p, g);
        if (!g.owner.equals(p.getUUID()) || !loose.contains(g.id) || !g.home() || floor == Floors.NONE) return false;
        loose.remove(g.id);
        takes(p.level().getServer(), g);
        views.goes(g, floor);
        p.level().playSound(null, p.blockPosition(), SoundEvents.LEAD_BREAK, SoundSource.PLAYERS, 0.8f, 1.2f);
        return true;
    }

    void calls(ServerPlayer p, GoatRecord g) {
        if (!g.owner.equals(p.getUUID()) || g.home() || g.old) return;
        fold.call(g);
        views.enters(g, p);
        if (views.kid(g.id) instanceof Kid kid) kid.idle.runs(g.route);
        p.level().playSound(null, p.blockPosition(), SoundEvents.LEAD_TIED, SoundSource.PLAYERS, 1, 0.9f);
    }

    /** The floor one would live on if it were sent: the deepest its owner has stood on, or with the bell on the deepest whose mark it has. Only floors with camps, or none. */
    static int goesTo(ServerPlayer p, GoatRecord g) {
        if (!g.fixed()) return deepest(p);
        return Floors.CAMPED.stream().filter(f -> Flourish.of(f) instanceof Flourish t && g.carried.contains(t.wears)).mapToInt(Integer::intValue).max().orElse(Floors.NONE);
    }

    /** The deepest floor with camps that somebody has stood on, or none. */
    static int deepest(ServerPlayer p) {
        return Floors.CAMPED.stream().filter(f -> YourBook.reached(p, AbyssMap.floorKey(f))).mapToInt(Integer::intValue).max().orElse(Floors.NONE);
    }

    // ---- Now and then ----

    void pass(MinecraftServer server) {
        for (UUID id : List.copyOf(loose)) {
            GoatRecord g = fold.get(id);
            if (g == null || g.post == null || !(server.getPlayerList().getPlayer(g.owner) instanceof ServerPlayer p) || !p.isAlive() || p.level().dimension() != g.post.dimension() || !p.position().closerThan(Vec3.atCenterOf(g.post.pos()), LEASH) || !has(p, id))
                reties(server, id);
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (fold.owed.remove(p.getUUID())) {
                gives(server, p.getUUID());
                fold.setDirty();
            }
            // Those with the bell on have done their growing. They don't count towards the flock, and stay on the floor they were sent to.
            List<GoatRecord> own = fold.young(p.getUUID());
            for (GoatRecord g : own) {
                if (g.grown() && !g.grew) {
                    g.grew = true;
                    fold.setDirty();
                }
                // It goes deeper as its owner does.
                if (!g.home() && views.kid(g.id) == null && deepest(p) > g.floor) {
                    g.floor = deepest(p);
                    fold.setDirty();
                }
            }
            GlobalPos post = own.isEmpty() ? null : post(server, p.getUUID());
            if (post == null || post.dimension() != p.level().dimension() || !p.level().isLoaded(post.pos()) || !(p.level().getBlockState(post.pos()).getBlock() instanceof GoatPost)) continue;
            // The next one comes when the last is grown, or has been away.
            GoatRecord last = own.getLast();
            if (own.size() < FLOCK && (last.grew || last.went) && p.position().closerThan(Vec3.atCenterOf(post.pos()), Idle.FOLD)) arrives(p, post);
            OldGoat.pass(fold, p, post);
            if (!Claims.mayTake(p.level(), post.pos(), p.getUUID())) GoatPost.undo(p.level(), post.pos());
        }
    }
}
