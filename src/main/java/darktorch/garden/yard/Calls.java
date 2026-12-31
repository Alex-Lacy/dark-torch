package darktorch.garden.yard;

import darktorch.abyss.kin.GreyOwl;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * Asking a child over to anything there is to play on, by using it with an empty hand (The Yard, section 7): the nearest who can comes, in her own
 * manner. Slides and perches are asked for in {@link Asks}. And what children pick up from anybody who isn't one: how you jump into the pond, and how an owl comes down.
 */
final class Calls {
    private Calls() {}

    /** Blocks you have to come down for it to be worth copying, and how near an owl has to be. */
    static final double HIGH = 3, OWL = 12;
    private static final int OWLS = 200;

    /** What you've used, while whoever's coming works out how to: the nearest to that will do, not the nearest to her. */
    static @Nullable Vec3 wanted;
    private static final Map<UUID, Double> UP = new HashMap<>();
    /** The last note block each has tuned, and when. */
    private record Tuned(net.minecraft.core.GlobalPos at, long when) {}

    private static final Map<UUID, Tuned> TUNED = new HashMap<>();
    /** Ticks you've left it alone for, before anybody comes to play it. */
    private static final int LEFT = 40;

    static void clear() {
        UP.clear();
        TUNED.clear();
        wanted = null;
    }

    static void used(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || !(e.getEntity() instanceof ServerPlayer p) || p.isSecondaryUseActive() || p.isSpectator()) return;
        ServerLevel level = p.level();
        if (level.getBlockState(e.getPos()).getMenuProvider(level, e.getPos()) != null) return;
        // It's tuned as it always is, and once you've done with it somebody comes to play what you've made.
        if (level.getBlockState(e.getPos()).is(Blocks.NOTE_BLOCK)) {
            TUNED.put(p.getUUID(), new Tuned(Jobs.at(level, e.getPos()), level.getGameTime()));
            return;
        }
        // Water's looked straight through, so it's asked for again with that in mind.
        BlockPos at = p.pick(p.blockInteractionRange(), 1, true) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).is(Blocks.WATER) ? hit.getBlockPos() : e.getPos();
        if (!asked(level, p, at)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    static void tuned(ServerLevel level) {
        for (Map.Entry<UUID, Tuned> e : List.copyOf(TUNED.entrySet())) {
            Tuned t = e.getValue();
            if (t.at.dimension() != level.dimension() || level.getGameTime() - t.when < LEFT) continue;
            TUNED.remove(e.getKey());
            if (level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p && !p.isSpectator()) asked(level, p, t.at.pos());
        }
    }

    /** True if that's something to play on and somebody's coming. */
    static boolean asked(ServerLevel level, ServerPlayer by, BlockPos on) {
        Lives lives = Lives.of(level.getServer());
        Life.Spot yard = lives.yard(by.getUUID());
        if (yard == null || !Lives.inYard(yard, level, on)) return false;
        List<YardChild> all = level.getEntitiesOfClass(YardChild.class, new AABB(on).inflate(20, 10, 20), c -> c.awake() && c.isAlive() && by.getUUID().equals(c.owner()) && Jobs.asked(c));
        return asked(level, all, Things.look(level, yard.at()), on);
    }

    static boolean asked(ServerLevel level, List<YardChild> all, Things t, BlockPos on) {
        String what = what(level, t, on);
        if (what == null) return false;
        Vec3 at = Vec3.atBottomCenterOf(on);
        // One in the middle of a hop comes when she's down, if there's nobody else.
        for (YardChild c : all.stream().sorted(Comparator.comparing(YardChild::airborne).thenComparingDouble(c -> c.distanceToSqr(at))).toList()) {
            wanted = at;
            List<Step> steps;
            try {
                steps = Plays.ALL.get(what).choose(c, level);
            } finally {
                wanted = null;
            }
            if (steps == null) continue;
            List<Step> comes = new ArrayList<>(Joins.asked(c, level, at));
            comes.addAll(steps);
            c.startsAsked(comes);
            return true;
        }
        return false;
    }

    /** What a plain child does with that, by its name in {@link Plays#ALL}; null if it isn't anything. */
    static @Nullable String what(ServerLevel level, Things t, BlockPos on) {
        if (level.getBlockState(on).is(Blocks.NOTE_BLOCK)) return Tunes.sounds(level, on) ? "tune" : null;
        if (Gate.at(level, on) != null) return "gate";
        if (t.ponds().stream().anyMatch(p -> p.water().contains(on))) return "pond";
        if (t.climbs().stream().anyMatch(k -> k.way().stream().anyMatch(v -> Math.abs(v.x - on.getX() - 0.5) < 0.6 && Math.abs(v.z - on.getZ() - 0.5) < 0.6) && on.getY() >= Math.floor(k.foot().y) && on.getY() < k.top().y + 0.1) && (level.getBlockState(on).is(Blocks.LADDER) || level.getBlockState(on).is(Blocks.SCAFFOLDING))) return "climb";
        if (t.flowers().stream().anyMatch(f -> f.one().closerThan(on, 2.9)) && level.getBlockState(on).is(net.minecraft.tags.BlockTags.FLOWERS)) return "flowers";
        if (t.hides().stream().anyMatch(h -> h.foot().equals(on) || h.foot().above().equals(on))) return "hide";
        if (Things.sand(level.getBlockState(on)) && t.sands().stream().anyMatch(s -> s.middle().distanceToSqr(Vec3.atBottomCenterOf(on.above())) < 9)) return "sand";
        return null;
    }

    // ---- From you ----

    /** Once a tick, for every player. */
    static void falls(ServerPlayer p) {
        if (p.isInWater()) {
            Double from = UP.remove(p.getUUID());
            if (from != null && from - p.getY() >= HIGH && !p.getAbilities().flying && !p.isSpectator()) jumped(p.level(), p.position());
        } else if (p.onGround() || p.getAbilities().flying) UP.remove(p.getUUID());
        else UP.merge(p.getUUID(), p.getY(), Math::max);
    }

    /** Whoever saw you laughs; the third time, they'll have a go. */
    static void jumped(ServerLevel level, Vec3 at) {
        Teach.seen(level, null, CampGames.HIGH_JUMP, at.add(0, 0.5, 0), Acts.GLAD);
    }

    // ---- From an owl ----

    static void owls(ServerLevel level, List<YardChild> all) {
        if (level.getGameTime() % OWLS != 0) return;
        for (GreyOwl o : level.getEntitiesOfClass(GreyOwl.class, all.stream().map(c -> c.getBoundingBox().inflate(OWL)).reduce(AABB::minmax).orElseThrow(), o -> o.isAlive() && !o.onGround() && !o.isPassenger())) Teach.seen(level, null, CampGames.SWOOP, o.position(), Acts.FEEL);
    }
}
