package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.parts.Touch;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A wild crew: a fixed handful of makeshifts in one country's blocks, who build their totem by the same rules as anyone and hold it. Build one
 * within six blocks of theirs and the two shuffle together, lean in and shove. Whichever is standing after ten seconds has won, and if both are,
 * the taller. It costs nothing to lose, and they build again and wait.
 */
public final class Crew {
    public static final List<Crew> ALL = new ArrayList<>();
    public static final int CREWS = 3;
    /** The note on each of its bodies that says whose it is. */
    public static final String KEPT = "crew";

    /** How near another stack must be, and how close the two get. */
    private static final double NEAR = 6, TOUCH = 1.5, SHUFFLES = 0.045;
    public static final int SHOVES = 200;
    private static final int PULSE = 20, READY = 70, AGAIN = 300, GETS_UP = 80;
    /** What a full shove adds to the other's sway for each time over that it is outweighed, and how long shoving takes to get to its worst. */
    public static final double SHOVE = 3.5;
    private static final float WORST = 0.8f;
    private static final float LEAN_IN = 7;

    /** Feet, belly and head of each, bottom first. */
    private static final Block[][][] BODIES = {
            // A farm: hay, planks and a pumpkin.
            {{Blocks.OAK_PLANKS, Blocks.HAY_BLOCK, Blocks.HAY_BLOCK}, {Blocks.HAY_BLOCK, Blocks.HAY_BLOCK, Blocks.PUMPKIN}, {Blocks.WOOL.yellow(), Blocks.WOOL.yellow(), Blocks.HAY_BLOCK}},
            // The badlands: red sand, terracotta and raw gold.
            {{Blocks.RED_SANDSTONE, Blocks.RAW_GOLD_BLOCK, Blocks.TERRACOTTA}, {Blocks.TERRACOTTA, Blocks.RED_SAND, Blocks.RED_SAND}, {Blocks.RED_SAND, Blocks.RED_SAND, Blocks.RED_SAND}, {Blocks.RED_SAND, Blocks.RED_SAND, Blocks.TERRACOTTA}},
            // The snow: iron, snow and wool.
            {{Blocks.IRON_BLOCK, Blocks.IRON_BLOCK, Blocks.WOOL.white()}, {Blocks.SNOW_BLOCK, Blocks.IRON_BLOCK, Blocks.WOOL.lightBlue()}, {Blocks.WOOL.white(), Blocks.IRON_BLOCK, Blocks.WOOL.white()},
                    {Blocks.SNOW_BLOCK, Blocks.SNOW_BLOCK, Blocks.WOOL.lightBlue()}, {Blocks.SNOW_BLOCK, Blocks.WOOL.white(), Blocks.WOOL.white()}, {Blocks.WOOL.white(), Blocks.WOOL.lightBlue(), Blocks.WOOL.white()}}};

    /** Which of the three, from 1. */
    public final int which;
    public final ServerLevel level;
    public final List<Makeshift> members = new ArrayList<>();
    @Nullable Stack stack;
    private long rests;
    private @Nullable Stack against;
    private int t;
    /** Set once another stack has beaten it. */
    public boolean beaten;

    private Crew(int which, ServerLevel level) {
        this.which = which;
        this.level = level;
    }

    /** Whether this is one of a crew's bodies. Those are nobody's, and stay so. Server only: nothing about it is sent. */
    public static boolean member(Makeshift m) {
        return m.notes.get(KEPT) instanceof Crew;
    }

    /** A hand may pat one of a crew, or play with it, but not change its blocks or its name. Marking and lifting are for an owner, and it has none. */
    public static final Touch HANDS = new Touch() {
        @Override
        public InteractionResult use(Makeshift m, Player p, InteractionHand hand, int place) {
            ItemStack held = p.getItemInHand(hand);
            return member(m) && (Family.fits(held) || held.is(Items.NAME_TAG)) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
    };

    public static List<StackRules.Built> built(int which) {
        List<StackRules.Built> all = new ArrayList<>();
        for (Block[] b : BODIES[which - 1]) all.add(new StackRules.Built(family(b[0]), family(b[1]), family(b[2])));
        return all;
    }

    private static Family family(Block b) {
        return Family.of(b.defaultBlockState());
    }

    /** Puts one in the world. Null if it couldn't be made. */
    public static @Nullable Makeshift put(ServerLevel level, Vec3 at, float yaw, Block feet, Block belly, Block head) {
        Makeshift m = MakeshiftGarden.MAKESHIFT.get().create(level, EntitySpawnReason.COMMAND);
        if (m == null) return null;
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.yBodyRot = m.yHeadRot = yaw;
        m.wear(Makeshift.FEET, feet.defaultBlockState());
        m.wear(Makeshift.BELLY, belly.defaultBlockState());
        m.wear(Makeshift.HEAD, head.defaultBlockState());
        m.born(level.getRandom().nextInt(Makeshift.SHAPES), level.getRandom().nextInt(Makeshift.HABITS));
        return level.addFreshEntity(m) ? m : null;
    }

    /** Calls a crew to a place. They turn up in a half ring and start building. */
    public static Crew call(ServerLevel level, int which, Vec3 at, float yaw) {
        Crew c = new Crew(which, level);
        Block[][] all = BODIES[which - 1];
        for (int i = 0; i < all.length; i++) {
            Vec3 off = i == 0 ? Vec3.ZERO : Vec3.directionFromRotation(0, yaw + 180 + (i - all.length / 2f) * 45).scale(1.9);
            Makeshift m = put(level, at.add(off), yaw, all[i][0], all[i][1], all[i][2]);
            if (m == null) continue;
            m.stays = true;
            m.home = at;
            m.notes.put(KEPT, c);
            m.mark(Mark.LADDER);
            c.members.add(m);
        }
        ALL.add(c);
        return c;
    }

    /** The stack this one is to climb, if there's one to climb. */
    @Nullable Stack turn(Makeshift m) {
        return stack == null || stack.over() || m == members.getFirst() ? null : stack;
    }

    /** They go up in order. */
    boolean next(Makeshift m) {
        return stack != null && members.indexOf(m) == stack.size();
    }

    public boolean stands() {
        return stack != null && !stack.over() && stack.size() == members.size() && stack.settled();
    }

    boolean shoving() {
        return against != null;
    }

    private void tick() {
        members.removeIf(Makeshift::isRemoved);
        if (members.isEmpty()) return;
        long now = level.getGameTime();
        if (stack != null && stack.over()) {
            stack = null;
            rests = now + GETS_UP;
        }
        if (against != null) {
            shove(now);
            return;
        }
        if (stack == null) {
            if (now < rests || members.stream().anyMatch(Stack::fallen)) return;
            Makeshift bottom = members.getFirst();
            if (!bottom.onGround()) return;
            stack = new Stack(bottom);
            stack.crew = this;
            for (Makeshift m : members) {
                m.notes.remove(Stack.NEXT);
                m.stays = true;
            }
            return;
        }
        if (!stands() || now < rests || now % 10 != 0) return;
        for (Stack s : Stack.ALL) {
            if (s.level != level || s.crew != null || s.over() || s.size() < 2 || !s.coming.isEmpty() || !s.settled() || s.held < READY) continue;
            if (s.members.getFirst().distanceTo(stack.members.getFirst()) > NEAR) continue;
            against = s;
            t = 0;
            level.playSound(null, stack.members.getFirst().blockPosition(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.NEUTRAL, 1.5f, 0.7f);
            return;
        }
    }

    /** What one does to the other's sway at its worst. */
    public static double shoved(int by, int weighs) {
        return SHOVE * by / Math.max(1, weighs);
    }

    private void shove(long now) {
        Stack s = stack, o = against;
        boolean we = s != null && !s.over(), they = !o.over();
        if (!we || !they || t >= SHOVES) {
            finish(now, we, they);
            return;
        }
        Makeshift a = s.members.getFirst(), b = o.members.getFirst();
        Vec3 way = b.position().subtract(a.position()).multiply(1, 0, 1);
        face(a, way);
        face(b, way.scale(-1));
        double far = way.length();
        Vec3 in = far > TOUCH && t < READY * 1.5 ? way.normalize().scale(SHUFFLES) : Vec3.ZERO;
        s.walks = in;
        o.walks = in.scale(-1);
        o.held = Math.max(o.held, READY);
        float worse = Math.min(1, t / (SHOVES * WORST));
        s.shoved = worse * shoved(StackRules.weight(o.built()), StackRules.weight(s.built()));
        o.shoved = worse * shoved(StackRules.weight(s.built()), StackRules.weight(o.built()));
        // In together, and off each other, over and over.
        float pulse = Mth.sin(Mth.PI * (t % PULSE) / PULSE);
        s.shoves = o.shoves = LEAN_IN * pulse * pulse;
        if (t % PULSE == PULSE / 2) {
            Stack.sound(s.members.getLast(), Stack.SoundKind.HITS, 0.8f);
            Stack.sound(o.members.getLast(), Stack.SoundKind.HITS, 1);
            Vec3 mid = s.members.getLast().position().lerp(o.members.getLast().position(), 0.5);
            level.sendParticles(ParticleTypes.POOF, mid.x, mid.y + 0.6, mid.z, 3, 0.2, 0.2, 0.2, 0.02);
        }
        t++;
    }

    private static void face(Makeshift m, Vec3 way) {
        if (way.lengthSqr() < 0.01) return;
        m.setYRot(Mth.approachDegrees(m.getYRot(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), 8));
    }

    private void finish(long now, boolean we, boolean they) {
        Stack s = stack, o = against;
        against = null;
        rests = now + AGAIN;
        for (Stack each : new Stack[] {s, o}) if (each != null) {
            each.shoved = 0;
            each.shoves = 0;
            each.walks = Vec3.ZERO;
        }
        boolean won;
        if (we && they) {
            int ours = s.size(), theirs = o.size();
            won = theirs > ours || theirs == ours && StackRules.weight(o.built()) > StackRules.weight(s.built());
        } else won = they;
        if (won) {
            beaten(o);
            if (we) s.topple();
        }
        for (Makeshift m : won ? o.members : members) if (!Stack.fallen(m) && Stack.of(m) != null) m.act(GameActs.CHEER);
    }

    private void beaten(Stack by) {
        beaten = true;
        Set<UUID> who = new HashSet<>();
        for (Makeshift m : by.members) if (m.owner != null) who.add(m.owner);
        if (who.isEmpty()) {
            Player p = level.getNearestPlayer(by.members.getFirst(), 16);
            if (p != null) who.add(p.getUUID());
        }
        for (UUID id : who) {
            Records.Finds f = Records.finds(level, id);
            f.crews |= 1 << which - 1;
            f.changed();
        }
        level.playSound(null, by.members.getFirst().blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1.5f, 1.2f);
    }

    public static void tick(ServerLevel level) {
        for (Crew c : List.copyOf(ALL)) if (c.level == level) {
            c.tick();
            if (c.members.isEmpty()) ALL.remove(c);
        }
    }
}
