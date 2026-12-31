package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * A stepping plate you've tapped with an empty hand is one they may jump on, till you sneak and tap it again: up, down on it with both feet, and a look at whatever that did. One
 * that did something is remembered, gone back to and shown to the others. Any other plate they never touch, so no door's opened that you didn't offer.
 */
final class Plates {
    private Plates() {}

    /** How far off she'd see something change, and ticks: till her feet are down, till she turns her head, and for the whole of it. */
    private static final int SEES = 8, DOWN = 6, TURNS = 12, STAMPS = 28, LOOKS = 40;

    static void register() {
        Jobs.add("plate", 2, (c, level) -> choose(c, level, null));
    }

    static boolean plate(BlockState s) {
        return s.getBlock() instanceof BasePressurePlateBlock;
    }

    static Jobs.@Nullable Plate offered(ServerLevel level, BlockPos p) {
        for (Jobs.Plate x : Jobs.of(level).plates) if (x.at().equals(Jobs.at(level, p))) return x;
        return null;
    }

    private static void sets(ServerLevel level, BlockPos p, Jobs.@Nullable Plate to) {
        Jobs jobs = Jobs.of(level);
        jobs.plates.removeIf(x -> x.at().equals(Jobs.at(level, p)));
        if (to != null) jobs.plates.add(to);
        jobs.setDirty();
    }

    static void tapped(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        if (!plate(p.level().getBlockState(e.getPos())) || !taps(p, e.getPos(), p.isSecondaryUseActive())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    /** Theirs to jump on from now, or sneaking, not any more. False if it isn't in the player's own yard, or is that already. */
    static boolean taps(ServerPlayer p, BlockPos at, boolean back) {
        ServerLevel level = p.level();
        Life.Spot yard = Lives.of(level.getServer()).yard(p.getUUID());
        if (yard == null || !Lives.inYard(yard, level, at) || !darktorch.compat.Claims.mayTake(level, at, p.getUUID())) return false;
        boolean on = !back;
        if (on == (offered(level, at) != null)) return false;
        sets(level, at, on ? new Jobs.Plate(Jobs.at(level, at), 0, Optional.empty()) : null);
        Vec3 v = Vec3.atBottomCenterOf(at);
        level.playSound(null, v.x, v.y, v.z, SoundEvents.STONE_HIT, SoundSource.NEUTRAL, 0.5f, on ? 1.5f : 0.9f);
        level.sendParticles(on ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE, v.x, v.y + 0.2, v.z, 5, 0.25, 0.05, 0.25, 0);
        Gifts.says(p, on ? "plate_on" : "plate_off");
        if (!on) return true;
        // Whoever's nearest comes to try it.
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, new net.minecraft.world.phys.AABB(at).inflate(20, 8, 20), c -> c.awake() && c.freed() && !c.airborne() && p.getUUID().equals(c.owner()) && Jobs.asked(c)).stream()
                .sorted(java.util.Comparator.comparingDouble(c -> c.distanceToSqr(v))).toList()) {
            List<Step> steps = choose(c, level, at);
            if (steps != null && c.starts(Jobs.job(steps), null)) break;
        }
        return true;
    }

    private static @Nullable List<Step> choose(YardChild c, ServerLevel level, @Nullable BlockPos only) {
        BlockPos p = picks(c, level, only);
        return p == null ? null : stamps(c, level, p, only == null);
    }

    static @Nullable BlockPos picks(YardChild c, ServerLevel level) {
        return picks(c, level, null);
    }

    private static @Nullable BlockPos picks(YardChild c, ServerLevel level, @Nullable BlockPos only) {
        List<Jobs.Plate> all = new ArrayList<>();
        for (Jobs.Plate x : List.copyOf(Jobs.of(level).plates)) {
            BlockPos p = x.at().pos();
            if (x.at().dimension() != level.dimension() || !level.isLoaded(p) || !Moves.inYard(c, Vec3.atBottomCenterOf(p))) continue;
            if (!plate(level.getBlockState(p))) sets(level, p, null);
            else if ((only == null || p.equals(only)) && Hops.stands(level, Vec3.atBottomCenterOf(p)) && !Moves.taken(level, Vec3.atBottomCenterOf(p), c)) all.add(x);
        }
        // The heavy like stone under them and the light like wood, if there's any to be had.
        int build = c.leaning();
        if (build != 0) {
            List<Jobs.Plate> suits = all.stream().filter(x -> level.getBlockState(x.at().pos()).is(BlockTags.WOODEN_PRESSURE_PLATES) == build > 0).toList();
            if (!suits.isEmpty()) all = suits;
        }
        if (all.isEmpty()) return null;
        int sum = all.stream().mapToInt(Plates::likes).sum(), n = c.getRandom().nextInt(sum);
        Jobs.Plate on = all.getFirst();
        for (Jobs.Plate x : all) if ((n -= likes(x)) < 0) {
            on = x;
            break;
        }
        return on.at().pos();
    }

    /** What did something is worth going back to, and nobody knows yet about one that's new. */
    private static int likes(Jobs.Plate x) {
        return x.state() == 0 ? 4 : x.state() == 2 ? 3 : 1;
    }

    static List<Step> stamps(YardChild c, ServerLevel level, BlockPos p, boolean fancies) {
        Vec3 on = Vec3.atBottomCenterOf(p);
        List<Step> steps = new ArrayList<>(List.of(Moves.beside(x -> on, 0.9, 2)));
        if (fancies) steps.add(Jobs.fancies());
        Stamp stamp = new Stamp(p);
        steps.add(Steps.doing(Acts.AIM, 14, on));
        steps.add((x, l) -> {
            // How things are before she's on it. Then straight onto it, from wherever this was.
            stamp.was = around(l, p);
            stamp.up = !down(l.getBlockState(p));
            Vec3[] way = Moves.arc(x.position(), on, 0.7, 10);
            if (!Moves.clear(l, way)) return Step.How.REFUSED;
            x.next(List.of(Moves.flies(way, Acts.HOP, 0)));
            return Step.How.DONE;
        });
        steps.add(stamp);
        steps.add(Moves.beside(x -> on, 0.9, 2));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, on));
        return steps;
    }

    /** Up, down, and a look round. */
    private static final class Stamp implements Step {
        private final BlockPos on;
        private int t;
        private @Nullable Map<BlockPos, BlockState> was;
        private boolean up = true;
        private @Nullable BlockPos what;
        private boolean pressed;

        Stamp(BlockPos on) {
            this.on = on;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            Jobs.Plate known = offered(level, on);
            // Taken back while she was on her way.
            if (t == 0 && (known == null || !plate(level.getBlockState(on)))) return How.DONE;
            if (t == 0) {
                BlockPos then = known.what().orElse(null);
                c.does(then != null && side(c, Vec3.atCenterOf(then)) > 0 ? Poses.STAMP_RIGHT : Poses.STAMP_LEFT);
                if (was == null) was = around(level, on);
            }
            t++;
            if (t == DOWN) pressed = presses(c, level, on);
            if (t > DOWN && what == null && pressed && t % 2 == 0) what = changed(level, was);
            if (t < TURNS) return How.GOING;
            if (what != null) {
                Vec3 there = Vec3.atCenterOf(what);
                // Her head's going that way already if she knew where it would be, and all of her if she didn't.
                boolean knew = known != null && known.what().isPresent();
                if (!knew) c.faces(there, 14);
                if (!knew && c.act() != Acts.LOOK) c.does(Acts.LOOK);
                if (t < STAMPS + LOOKS) return How.GOING;
                boolean first = known != null && known.state() != 2;
                if (known != null) sets(level, on, new Jobs.Plate(known.at(), 2, Optional.of(what)));
                c.next(List.of(Steps.doing(Acts.CLAP, 20, there)));
                if (first) shows(c, level, there);
                return How.DONE;
            }
            if (t == TURNS) c.does(Acts.LOOK);
            if (t < STAMPS + LOOKS) return How.GOING;
            // Down already, it says nothing about what it does.
            if (known != null && pressed && up) sets(level, on, new Jobs.Plate(known.at(), 1, Optional.empty()));
            c.next(List.of(Steps.doing(Acts.SHAKE, 16, null)));
            return How.DONE;
        }

        /** The others are to come and see, and she does it again for them. */
        private void shows(YardChild c, ServerLevel level, Vec3 there) {
            List<YardChild> come = Plays.friends(c, level, 12).stream().filter(YardChild::freed).limit(2).toList();
            if (come.isEmpty()) return;
            Vec3 by = Vec3.atBottomCenterOf(on);
            for (YardChild o : come) {
                o.starts(List.of(Steps.doing(Acts.LOOK, 6, by), Moves.beside(x -> by, 1.2, 3), Steps.doing(Acts.IDLE, STAMPS + 60, by), Steps.doing(Acts.LOOK, YardChild.LOOKS, there), Steps.doing(Acts.CLAP, 20, by)), null);
                c.met(o);
            }
            c.next(List.of(Steps.doing(Acts.CLAP, 20, there), Steps.doing(Acts.TEACH, 40, come.getFirst().position()), new Stamp(on)));
        }
    }

    /** More than nothing if it's on her right. */
    private static double side(YardChild c, Vec3 at) {
        Vec3 way = Vec3.directionFromRotation(0, c.getYRot()), to = at.subtract(c.position());
        return way.x * to.z - way.z * to.x;
    }

    private static boolean down(BlockState s) {
        return s.hasProperty(BlockStateProperties.POWERED) && s.getValue(BlockStateProperties.POWERED) || s.hasProperty(BlockStateProperties.POWER) && s.getValue(BlockStateProperties.POWER) > 0;
    }

    /** Down it goes, as it would for anybody, and comes up by itself. */
    static boolean presses(YardChild c, ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (!plate(s) || offered(level, p) == null) return false;
        BlockState down = s.hasProperty(BlockStateProperties.POWERED) ? s.setValue(BlockStateProperties.POWERED, true) : s.hasProperty(BlockStateProperties.POWER) ? s.setValue(BlockStateProperties.POWER, 1) : s;
        if (down == s) return down(s);
        level.setBlock(p, down, Block.UPDATE_CLIENTS);
        level.updateNeighborsAt(p, s.getBlock());
        level.updateNeighborsAt(p.below(), s.getBlock());
        level.playSound(null, p, s.is(BlockTags.WOODEN_PRESSURE_PLATES) ? SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON : SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS);
        level.gameEvent(c, GameEvent.BLOCK_ACTIVATE, p);
        level.scheduleTick(p, s.getBlock(), 20);
        return true;
    }

    private static final List<BooleanProperty> TELLS = List.of(BlockStateProperties.LIT, BlockStateProperties.OPEN, BlockStateProperties.EXTENDED, BlockStateProperties.TRIGGERED, BlockStateProperties.POWERED);

    /** Whatever about there could go on or off, but the plates and wires themselves. */
    private static Map<BlockPos, BlockState> around(ServerLevel level, BlockPos p) {
        Map<BlockPos, BlockState> all = new HashMap<>();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-SEES, -SEES, -SEES), p.offset(SEES, SEES, SEES))) {
            BlockState s = level.getBlockState(q);
            if (s.isAir() || plate(s) || s.getBlock() instanceof net.minecraft.world.level.block.DiodeBlock || s.getBlock() instanceof net.minecraft.world.level.block.RedstoneTorchBlock || s.getBlock() instanceof net.minecraft.world.level.block.ObserverBlock) continue;
            if (TELLS.stream().anyMatch(s::hasProperty)) all.put(q.immutable(), s);
        }
        return all;
    }

    /** The nearest thing that's different, or null. */
    private static @Nullable BlockPos changed(ServerLevel level, Map<BlockPos, BlockState> was) {
        for (Map.Entry<BlockPos, BlockState> e : was.entrySet()) {
            BlockState is = level.getBlockState(e.getKey());
            if (!is.is(e.getValue().getBlock())) continue;
            for (BooleanProperty b : TELLS) if (is.hasProperty(b) && is.getValue(b) != e.getValue().getValue(b)) return e.getKey();
        }
        return null;
    }
}
