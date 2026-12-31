package darktorch.garden.yard;

import darktorch.garden.yard.Raising.Stage;
import darktorch.garden.yard.Raising.Tally;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * Being dressed (The Yard, section 18 D). Once she has done enough of everything, a child chalks the smock she'd wear by her plinth, and it changes as
 * she does. Nothing's settled till her owner taps it. Then she's dressed in front of them, at the next dawn or the next time they come home.
 */
final class Dressing {
    private Dressing() {}

    /** Blocks: how near her owner is for her to stand by the drawing, and how far off they've been to be coming home. */
    static final double STANDS = 16, AWAY = 48;
    /** Ticks: how long she stands by it, and how long she plays before she does again; and how long the dust takes to come off her, and when in that she's dressed. */
    private static final int STAYS = 160, PLAYS = 900, DUST = 70, CHANGES = 45;

    private static final Map<UUID, Scratch> DRAWN = new HashMap<>();
    /** Till when each needn't stand by hers. */
    private static final Map<UUID, Long> PLAYING = new HashMap<>();
    /** Whoever's been far enough off since they were last in their yard. */
    private static final Set<UUID> OUT = new HashSet<>();
    /** Whether it was night when each was last seen at home. */
    static final Map<UUID, Boolean> NIGHT = new HashMap<>();

    static void clear() {
        DRAWN.clear();
        PLAYING.clear();
        OUT.clear();
        NIGHT.clear();
        DUE.clear();
        TRIED.clear();
    }

    static Scratch.Of picture(Tally of) {
        return Scratch.Of.valueOf("SMOCK_" + of.name());
    }

    /** Her drawing, if there's one to be seen. */
    static @Nullable Scratch drawn(Life l) {
        Scratch s = DRAWN.get(l.id);
        return s == null || s.isRemoved() || s.fading() ? null : s;
    }

    /** Twice a second for every player. */
    static void tick(ServerPlayer p) {
        tick(p, !Arrival.day(p.level()));
    }

    static void tick(ServerPlayer p, boolean night) {
        Lives lives = Lives.of(p.level().getServer());
        Life.Spot yard = lives.yard(p.getUUID());
        if (yard == null) return;
        ServerLevel level = p.level();
        if (level.dimension() != yard.dimension() || p.position().distanceTo(yard.at()) > AWAY) {
            OUT.add(p.getUUID());
            NIGHT.remove(p.getUUID());
            return;
        }
        boolean home = lives.inYard(p.getUUID(), level, p.blockPosition());
        if (!home) return;
        boolean dawn = Boolean.TRUE.equals(NIGHT.put(p.getUUID(), night)) && !night;
        boolean back = OUT.remove(p.getUUID());
        for (Life l : lives.ofOwner(p.getUUID())) {
            if (l.where != Life.Where.HOME || l.raised.stage.compareTo(Stage.DRESSED) >= 0) continue;
            if (l.raised.stage == Stage.PLAIN && l.ready()) {
                l.raised.stage = Stage.OFFERED;
                lives.setDirty();
            }
            if (l.raised.stage != Stage.OFFERED) continue;
            if (l.raised.agreed) {
                if (dawn || back) DUE.add(l.id);
                YardChild c = lives.body(l);
                if (DUE.contains(l.id) && c != null && c.awake() && !c.airborne() && Jobs.asked(c) && !FieldDay.in(c)) {
                    DUE.remove(l.id);
                    dresses(level, lives, l, c, p);
                }
            } else offers(level, lives, l, p);
        }
    }

    /** Whose time has come, and who isn't free to be dressed yet. */
    private static final Set<UUID> DUE = new HashSet<>();

    /** How many times each has been called away before she could be. */
    private static final Map<UUID, Integer> TRIED = new HashMap<>();
    private static final int TRIES = 12;

    private static void offers(ServerLevel level, Lives lives, Life l, ServerPlayer p) {
        YardChild c = lives.body(l);
        if (c == null || !c.awake()) return;
        Scratch s = drawn(l);
        Scratch.Of of = picture(l.raised.most());
        if (s != null && s.of() == of) {
            if (p.position().distanceTo(l.home.at()) <= STANDS && c.free() && level.getGameTime() >= PLAYING.getOrDefault(l.id, 0L)) {
                PLAYING.put(l.id, level.getGameTime() + PLAYS);
                Vec3 at = s.position();
                c.starts(List.of(Moves.beside(x -> at, 0.8, 1.7), Steps.doing(Acts.TEACH, 30, at), Steps.doing(Acts.LOOK, STAYS / 2, p.position()), Steps.doing(Acts.WAVE, 24, p.position()), Steps.doing(Acts.TEACH, 30, at), Steps.doing(Acts.LOOK, STAYS / 2, p.position())), null);
            }
            return;
        }
        if (!c.free()) return;
        Vec3 at = s != null ? s.position() : by(level, l, c);
        if (at == null) return;
        Vec3 way = at.subtract(l.home.at());
        float yaw = Math.round((float) Math.toDegrees(Math.atan2(-way.x, way.z)) / 90) * 90;
        c.starts(List.of(Moves.beside(x -> at, 0.8, 1.7), Plays.now(() -> {
            // What she's done most of may have changed on her way over.
            if (s != null) s.fades();
            DRAWN.put(l.id, Scratch.put(level, c, picture(l.raised.most()), at, yaw, null, null));
        }), Steps.doing(Acts.DRAW, Scratch.DRAWS, at), Steps.doing(Acts.TEACH, 30, at)), null);
    }

    /** Bare ground next to her plinth, in front of it if there's room. */
    private static @Nullable Vec3 by(ServerLevel level, Life l, YardChild c) {
        Vec3 best = null, front = l.home.at().add(1.5 * l.faces.getStepX(), 0, 1.5 * l.faces.getStepZ());
        BlockPos home = l.home.pos();
        for (BlockPos p : BlockPos.betweenClosed(home.offset(-3, -1, -3), home.offset(3, 1, 3))) {
            Vec3 v = Vec3.atBottomCenterOf(p);
            if (v.subtract(l.home.at()).horizontalDistance() < 1.2 || !level.getBlockState(p).isAir() || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) || best != null && best.distanceTo(front) <= v.distanceTo(front)) continue;
            if (level.getEntities(c, new net.minecraft.world.phys.AABB(p), e -> e instanceof Scratch || e instanceof Prop).isEmpty() && Moves.near(level, c, v, 0.8, 1.7) != null) best = v;
        }
        return best;
    }

    /** With an empty hand, on the ground it's drawn on. */
    static void taps(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || !(e.getEntity() instanceof ServerPlayer p) || p.isSecondaryUseActive() || p.isSpectator()) return;
        if (!tapped(p, e.getPos())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
    }

    static boolean tapped(ServerPlayer p, BlockPos on) {
        Lives lives = Lives.of(p.level().getServer());
        for (Life l : lives.ofOwner(p.getUUID())) {
            Scratch s = drawn(l);
            if (s == null || s.level() != p.level() || !s.blockPosition().below().equals(on) || l.raised.stage != Stage.OFFERED || l.raised.agreed) continue;
            l.raised.agreed = true;
            l.raised.calling = java.util.Arrays.stream(Tally.values()).filter(t -> picture(t) == s.of()).findFirst().orElse(l.raised.most());
            lives.setDirty();
            s.fades();
            YardChild c = lives.body(l);
            if (c != null) c.startsSoon(List.of(Steps.doing(Acts.CHEER, 32, p.position()), Steps.doing(Acts.GLAD, YardChild.GLADDENS, p.position())));
            return true;
        }
        return false;
    }

    /** To somewhere round it, and out of her owner's way. */
    private static Step round(Vec3 plinth, ServerPlayer p) {
        return (x, level) -> {
            Vec3 owner = p.position().subtract(plinth).multiply(1, 0, 1).normalize(), from = x.position().subtract(plinth);
            List<Vec3> all = new ArrayList<>();
            for (int turn = 0; turn < 360; turn += 30) {
                Vec3 way = Vec3.directionFromRotation(0, turn);
                Vec3 at = way.dot(owner) > 0.45 ? null : Hops.nearest(level, plinth.add(way.scale(2.3)), 1, v -> v.subtract(plinth).horizontalDistance() > 1.3 && !Moves.taken(level, v, x));
                if (at != null) all.add(at);
            }
            all.sort(java.util.Comparator.comparingDouble(v -> v.distanceToSqr(plinth.add(from))));
            for (Vec3 at : all) if (x.goes(level, at)) break;
            return Step.How.DONE;
        };
    }

    /** Up on her plinth with the others round her, till the dust's off, and down again in what she'll wear for good. */
    private static void dresses(ServerLevel level, Lives lives, Life l, YardChild c, ServerPlayer p) {
        Vec3 plinth = l.home.at();
        boolean[] done = {false}, off = {false};
        Runnable is = () -> {
            if (done[0]) return;
            done[0] = true;
            dressed(lives, l);
        };
        List<YardChild> others = Plays.about(level, plinth, 2 * Lives.YARD, c).stream().filter(o -> l.owner.equals(o.owner()) && o.awake() && !Jobs.called(o)).limit(6).toList();
        Set<YardChild> come = new HashSet<>();
        // Whoever's in the middle of something comes when she's done.
        Runnable calls = () -> {
            // And whoever couldn't get there tries again.
            come.removeIf(o -> o.free());
            for (YardChild o : others) if (!done[0] && !o.isRemoved() && Jobs.asked(o) && come.add(o)) o.startsSoon(List.of(round(plinth, p), Moves.until(Acts.LOOK, () -> done[0] || off[0], 400), (x, in) -> {
                if (done[0]) x.next(List.of(Steps.doing(Acts.CLAP, 40, plinth), Steps.doing(Acts.CHEER, 32, plinth)));
                return Step.How.DONE;
            }));
        };
        calls.run();
        List<Step> steps = new ArrayList<>();
        Vec3 home = c.home() == null ? plinth : c.home();
        steps.add(Steps.goTo(home));
        // A moment for them all to get there.
        steps.add(Moves.until(Acts.STILL, () -> {
            calls.run();
            c.faces(p.position(), 12);
            return others.stream().allMatch(o -> o.isRemoved() || come.contains(o) && o.position().distanceTo(plinth) < 3.6);
        }, 160));
        steps.add(new Step() {
            private int t;

            @Override
            public How tick(YardChild x, ServerLevel in) {
                x.faces(p.position(), 12);
                if (t == 0) x.does(Acts.SHAKE);
                calls.run();
                if (t % 5 == 0) {
                    in.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Yard.PLINTH.get().defaultBlockState()), x.getX(), x.getY() + 0.7, x.getZ(), 7, 0.25, 0.25, 0.25, 0);
                    x.playSound(SoundEvents.GRINDSTONE_USE, 0.12f, 1.6f);
                }
                if (t == CHANGES) {
                    x.puff(in);
                    is.run();
                    x.does(Acts.GLAD);
                }
                return ++t < DUST ? How.GOING : How.DONE;
            }

            @Override
            public boolean waits() {
                return true;
            }
        });
        steps.add(Moves.beside(x -> plinth, 1, 2.4));
        steps.add(Steps.doing(Acts.CHEER, 32, p.position()));
        // Called away before the dust's off, she's back to it when she can be. It's only skipped if that keeps happening.
        if (!c.starts(steps, () -> {
            if (done[0]) return;
            off[0] = true;
            if (TRIED.merge(l.id, 1, Integer::sum) < TRIES) DUE.add(l.id);
            else is.run();
        })) DUE.add(l.id);
    }

    static void dressed(Lives lives, Life l) {
        Raising r = l.raised;
        if (r.calling == null) r.calling = r.most();
        TRIED.remove(l.id);
        r.stage = Stage.DRESSED;
        r.agreed = false;
        lives.look(l);
    }
}
