package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import org.jspecify.annotations.Nullable;

/**
 * A child with a bucket fills it at any water in the yard, carries it low in both mittens, and tips it on the flowers. Plain dirt by a flower
 * comes up as grass, and grass that's been watered three times puts up a flower of a kind that's growing there. What she grew drops nothing.
 */
final class Watering {
    private Watering() {}

    static final String NAME = "waters";
    static final int THIRD = 3, MOST = 24;
    /** Goes before she spills only half of it on the way, and before she spills none. */
    static final int HALF = 5, NONE = 12;
    private static final int FILLS = 16, POURS = 28, RUNS = 9, PEERS = 48, STANDS = 30;

    static void register() {
        Plays.LOOKS.put(NAME, Acts.REACH);
        Jobs.add(NAME, 4, Watering::choose);
        // She's seen it done, and has nothing to do it with.
        Jobs.add("waters_by_hand", 1, (c, level) -> !c.wears(Part.BUCKET) && Tricks.known(level, c, NAME) ? byHand(c, level) : null);
    }

    /** How practised she is: whoever has learned it by watching begins halfway. */
    static int skill(ServerLevel level, YardChild c) {
        return Math.max(Jobs.of(level).poured.getOrDefault(Tricks.id(c), 0), Tricks.known(level, c, NAME) ? HALF : 0);
    }

    static boolean slops(ServerLevel level, YardChild c) {
        return skill(level, c) < HALF;
    }

    static int loads(ServerLevel level, YardChild c) {
        int n = skill(level, c);
        return n < HALF ? 1 : n < NONE ? 2 : 3;
    }

    /** Where to stand for it, and where it is. */
    private record Water(Vec3 by, Vec3 at) {}

    private static @Nullable Water water(YardChild c, ServerLevel level, Vec3 near) {
        List<Water> all = new ArrayList<>();
        for (Things.Pond p : Plays.things(c, level).ponds()) for (Vec3 v : p.bank()) all.add(new Water(v, p.floor(v)));
        for (BlockPos k : Jobs.round(level, Moves.home(c)).cauldrons()) for (Direction d : Direction.Plane.HORIZONTAL) {
            Vec3 v = Vec3.atBottomCenterOf(k.relative(d));
            if (Hops.stands(level, v)) all.add(new Water(v, Vec3.atCenterOf(k)));
        }
        return Jobs.nearest(near, all, Water::by);
    }

    /** Whether there's any water about for a bucket, besides a pond's. */
    static boolean cauldron(YardChild c, ServerLevel level) {
        return !Jobs.round(level, Moves.home(c)).cauldrons().isEmpty();
    }

    /** How many of the flowers in the yard they grew. */
    private static long hers(YardChild c, ServerLevel level) {
        return Jobs.of(level).grown.stream().filter(g -> g.dimension() == level.dimension() && Moves.inYard(c, Vec3.atCenterOf(g.pos()))).count();
    }

    /** Anything here that likes a drink, by where it is. What there's a picture on now is left as it is. */
    static List<BlockPos> thirsty(YardChild c, ServerLevel level) {
        Jobs jobs = Jobs.of(level);
        Jobs.Round r = Jobs.round(level, Moves.home(c));
        List<BlockPos> all = new ArrayList<>(r.pots());
        all.addAll(r.flowers());
        List<BlockPos> ground = new ArrayList<>(r.dirt());
        if (hers(c, level) < MOST) ground.addAll(r.grass());
        for (BlockPos p : ground) {
            if (Jobs.mayTake(level, c, p) && level.getEntitiesOfClass(Scratch.class, new net.minecraft.world.phys.AABB(p.above())).isEmpty()) all.add(p);
        }
        return all;
    }

    private static @Nullable List<Step> choose(YardChild c, ServerLevel level) {
        if (!c.wears(Part.BUCKET)) return null;
        List<BlockPos> all = thirsty(c, level);
        if (all.isEmpty()) return null;
        Water w = water(c, level, c.position());
        if (w == null) {
            // She tips it, and nothing comes out.
            List<Step> asks = Plays.asks(c, level, Part.BUCKET);
            if (asks == null) return null;
            List<Step> steps = new ArrayList<>(List.of(Moves.beside(x -> Vec3.atBottomCenterOf(all.getFirst().above()), 0, 2.4), Steps.doing(Poses.PEER, PEERS, null)));
            steps.addAll(asks);
            return steps;
        }
        // What's been begun comes first, then bare dirt, and the rest as it takes her.
        Jobs jobs = Jobs.of(level);
        java.util.Map<BlockPos, Double> fancy = new java.util.HashMap<>();
        for (BlockPos p : all) fancy.put(p, (jobs.watered.getOrDefault(Jobs.at(level, p), 0) % THIRD != 0 ? 0 : level.getBlockState(p).is(Blocks.DIRT) ? 0.4 : 0.8) + c.getRandom().nextDouble());
        List<BlockPos> order = new ArrayList<>(all.stream().sorted(Comparator.comparingDouble(fancy::get)).toList());
        List<BlockPos> does = new ArrayList<>();
        int loads = loads(level, c);
        while (does.size() < loads && !order.isEmpty()) {
            // One after another, as near as may be: along a row, if she's careful.
            BlockPos last = does.isEmpty() ? null : does.getLast(), next = last == null ? order.getFirst()
                    : order.stream().min(Comparator.comparingDouble(p -> p.distSqr(last) + (c.temperament() == Temperament.CAREFUL && p.getX() != last.getX() && p.getZ() != last.getZ() ? 100 : 0))).orElseThrow();
            order.remove(next);
            does.add(next);
        }
        return waters(c, level, w.by, w.at, does);
    }

    static List<Step> waters(YardChild c, ServerLevel level, Vec3 by, Vec3 water, List<BlockPos> does) {
        Vec3 first = top(level, does.getFirst());
        List<Step> steps = new ArrayList<>();
        // A shy one goes when the others have gone.
        if (c.temperament() == Temperament.SHY) steps.add(Moves.until(Acts.PEEK, () -> Plays.about(level, first, 4, c).isEmpty(), 240));
        fills(steps, c, level, by, water);
        if (slops(level, c)) {
            // Most of it's down her front before she's halfway, and there's nothing for it but to go back.
            steps.add(Floors.ifCan(by.lerp(first, 0.5), 0, 2.2));
            steps.add(Steps.doing(Acts.WOBBLE, 16, null));
            steps.add(Plays.now(() -> {
                c.full(false);
                drop(level, c.position(), 14);
                c.playSound(SoundEvents.PLAYER_SPLASH, 0.3f, 1.4f);
                learns(level, c);
            }));
            steps.add(Steps.doing(Poses.PEER, PEERS, null));
            fills(steps, c, level, by, water);
        }
        YardChild friend = c.temperament() == Temperament.SILLY && (!Jobs.forgets || c.getRandom().nextBoolean()) ? Plays.friends(c, level, 8).stream().findFirst().orElse(null) : null;
        if (friend != null) {
            steps.add(Moves.beside(x -> friend.position(), 0.8, 1.8));
            steps.add(pours(c, () -> friend.position(), () -> {
                drop(level, friend.position().add(0, 0.8, 0), 24);
                Plays.splash(level, friend.position().add(0, -0.6, 0), 1);
                friend.startsSoon(List.of(Steps.doing(Acts.SHAKE, 16, null), Steps.doing(Acts.LAUGH, 24, c.position())));
                learns(level, c);
            }, true));
            steps.add(Steps.doing(Acts.LAUGH, 24, null));
            return steps;
        }
        for (int i = 0; i < does.size(); i++) {
            BlockPos p = does.get(i);
            if (i > 0) steps.add(Jobs.fancies());
            steps.add(Floors.ifCan(top(level, p), 0.6, 1.8));
            steps.add(pours(c, () -> top(level, p), () -> {
                if (c.position().distanceTo(top(level, p)) < 2.6) waters(level, c, p);
            }, i == does.size() - 1));
        }
        steps.add(Plays.now(() -> Teach.seen(level, c, NAME, c.position(), Acts.REACH)));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    private static Vec3 top(ServerLevel level, BlockPos p) {
        return Vec3.atBottomCenterOf(level.getBlockState(p).isCollisionShapeFullBlock(level, p) ? p.above() : p);
    }

    private static void fills(List<Step> steps, YardChild c, ServerLevel level, Vec3 by, Vec3 water) {
        steps.add(Steps.goTo(by));
        steps.add(Steps.doing(Acts.REACH, FILLS, water));
        steps.add(Plays.now(() -> {
            c.full(true);
            Plays.splash(level, water, 1);
            c.playSound(SoundEvents.BUCKET_FILL, 0.4f, 1.3f);
        }));
        steps.add(Jobs.fancies());
    }

    /** Over it goes, and at the last one it's empty. */
    private static Step pours(YardChild c, java.util.function.Supplier<Vec3> on, Runnable wets, boolean last) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild x, ServerLevel level) {
                // She has been called away and come back to it, or lost it somehow.
                if (!c.full()) return How.DONE;
                if (t == 0) c.does(Poses.POUR);
                c.faces(on.get(), 20);
                if (t == RUNS) {
                    c.playSound(SoundEvents.BUCKET_EMPTY, 0.35f, 1.3f);
                    wets.run();
                }
                // It falls: what splashes only does so where it lands.
                if (t >= RUNS && t < RUNS + 8) {
                    Vec3 v = c.position().lerp(on.get(), 0.6);
                    level.sendParticles(ParticleTypes.FALLING_WATER, v.x, v.y + 0.45, v.z, 3, 0.1, 0.04, 0.1, 0);
                }
                if (++t < POURS) return How.GOING;
                if (last) c.full(false);
                return How.DONE;
            }
        };
    }

    private static void drop(ServerLevel level, Vec3 at, int many) {
        level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.1, at.z, many, 0.16, 0.05, 0.16, 0.05);
    }

    private static void learns(ServerLevel level, YardChild c) {
        if (Tricks.passing(c)) return;
        Jobs jobs = Jobs.of(level);
        jobs.poured.merge(Tricks.id(c), 1, Integer::sum);
        jobs.setDirty();
    }

    /** What comes of it. */
    static void waters(ServerLevel level, YardChild c, BlockPos p) {
        Jobs jobs = Jobs.of(level);
        BlockState s = level.getBlockState(p);
        Vec3 at = top(level, p);
        learns(level, c);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + 0.4, at.z, 3, 0.2, 0.15, 0.2, 0);
        if (s.getBlock() instanceof net.minecraft.world.level.block.FlowerPotBlock pot && pot.getPotted() != Blocks.AIR) {
            stands(level, c, p, pot.getPotted().defaultBlockState());
            return;
        }
        if (!Jobs.mayTake(level, c, p) || !level.getBlockState(p.above()).isAir()) return;
        if (s.is(Blocks.DIRT)) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        else if (s.is(Blocks.GRASS_BLOCK)) {
            int n = jobs.watered.merge(Jobs.at(level, p), 1, Integer::sum);
            if (n % THIRD == 0) {
                jobs.watered.remove(Jobs.at(level, p));
                BlockState kind = kind(c, level, p);
                if (kind != null && hers(c, level) < MOST && kind.canSurvive(level, p.above())) {
                    level.setBlock(p.above(), kind, Block.UPDATE_ALL);
                    jobs.grown.add(Jobs.at(level, p.above()));
                    c.playSound(SoundEvents.GRASS_PLACE, 0.4f, 1.3f);
                }
            }
        } else return;
        jobs.setDirty();
        Jobs.changed();
    }

    /** What's in the pot stands up straight for a moment, taller than it was. */
    private static void stands(ServerLevel level, YardChild c, BlockPos p, BlockState kind) {
        Vec3 at = Vec3.atBottomCenterOf(p).add(0, 0.25, 0);
        Toy t = Toy.put(level, c, Toy.What.FLOWER, at);
        t.is(kind);
        Vec3[] way = new Vec3[STANDS];
        // Up quickly, and slowly back to how it was.
        for (int i = 0; i < STANDS; i++) way[i] = at.add(0, 0.3 * (i < 6 ? i / 6.0 : (STANDS - 1.0 - i) / (STANDS - 7.0)), 0);
        t.goes(way);
        t.lasts(STANDS);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GRASS_PLACE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.3f, 1.5f);
    }

    /** One that's growing here already, and never a wither rose. */
    private static @Nullable BlockState kind(YardChild c, ServerLevel level, BlockPos p) {
        List<BlockState> all = Jobs.round(level, Moves.home(c)).flowers().stream().map(level::getBlockState).filter(s -> Jobs.flower(s) && !s.is(Blocks.WITHER_ROSE)).distinct().toList();
        return all.isEmpty() ? null : all.get(c.getRandom().nextInt(all.size())).getBlock().defaultBlockState();
    }

    /** Wet mittens, and hardly a drop left in them by the time she's there. */
    private static @Nullable List<Step> byHand(YardChild c, ServerLevel level) {
        List<BlockPos> all = Jobs.round(level, Moves.home(c)).flowers();
        Water w = water(c, level, c.position());
        if (all.isEmpty() || w == null) return null;
        Vec3 at = Vec3.atBottomCenterOf(all.get(c.getRandom().nextInt(all.size())));
        return List.of(Steps.goTo(w.by), Steps.doing(Acts.REACH, FILLS, w.at), Plays.now(() -> drop(level, c.position().add(0, 0.4, 0), 6)), Moves.beside(x -> at, 0.6, 1.8), Steps.doing(Acts.SHAKE, 12, at),
                Plays.now(() -> drop(level, at.add(0, 0.3, 0), 3)), Steps.doing(Acts.LOOK, YardChild.LOOKS, at), Steps.doing(Acts.LAUGH, 24, null));
    }

    // ---- After ----

    /** A flower a child grew is for looking at. */
    static void drops(BlockDropsEvent e) {
        Jobs jobs = Jobs.of(e.getLevel());
        GlobalPos p = Jobs.at(e.getLevel(), e.getPos());
        if (!Jobs.flower(e.getState()) || !jobs.grown.remove(p)) return;
        jobs.setDirty();
        e.getDrops().clear();
        e.setDroppedExperience(0);
    }

    static void tick(ServerLevel level, List<YardChild> all) {
        for (YardChild c : all) if (c.full()) {
            // Called away, she lets it go.
            if ((c.playing() != YardChild.Play.GAME || Jobs.called(c)) && !c.airborne()) c.full(false);
            else if (c.tickCount % (slops(level, c) ? 2 : skill(level, c) < NONE ? 4 : 9) == 0) {
                Vec3 v = c.position().add(Vec3.directionFromRotation(0, c.getYRot()).scale(-0.3));
                level.sendParticles(ParticleTypes.FALLING_WATER, v.x, v.y + 0.3, v.z, 1, 0.08, 0.03, 0.08, 0);
            }
        }
        if (level.getGameTime() % 100 != 0) return;
        // Whatever took the place of one of hers isn't hers.
        Jobs jobs = Jobs.of(level);
        if (jobs.grown.removeIf(g -> g.dimension() == level.dimension() && level.isLoaded(g.pos()) && !Jobs.flower(level.getBlockState(g.pos())))) jobs.setDirty();
        if (jobs.watered.keySet().removeIf(g -> g.dimension() == level.dimension() && level.isLoaded(g.pos()) && !level.getBlockState(g.pos()).is(Blocks.GRASS_BLOCK))) jobs.setDirty();
    }
}
