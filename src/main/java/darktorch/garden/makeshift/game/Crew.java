package darktorch.garden.makeshift.game;

import darktorch.abyss.AbyssBlocks;
import darktorch.fight.Lilith;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.life.SomebodyItem;
import darktorch.garden.makeshift.parts.Touch;
import darktorch.garden.makeshift.play.Stamps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * the taller. It costs nothing to lose, and they build again and wait. Three are at home in the overworld and three on floors of the Abyss, where
 * {@link Places} says. Nothing of one is kept: it is there while there is somebody for it to be there for, and all of it or none.
 */
public final class Crew {
    public static final List<Crew> ALL = new ArrayList<>();
    public static final int CREWS = 6;
    /** From this one on they are from the Abyss, and each of those holds on to whoever it stands on. */
    public static final int FLOORS = 4;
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

    /** How far apart they stand before they go up, and how many of them side by side, behind the one at the bottom. */
    private static final double APART = 0.95, BEHIND = 1.5;
    private static final int ABREAST = 4;
    /** With nobody within this of one that is at home, it goes in. */
    public static final double AWAY = 96;

    /** Feet, belly and head of each, bottom first. */
    private static Block @Nullable [][][] bodies;

    /** What each of a crew wears, bottom first: feet, belly and head. */
    public static Block[][] bodies(int which) {
        if (bodies == null) bodies = made();
        return bodies[which - 1];
    }

    private static Block[] body(Supplier<? extends Block> feet, Supplier<? extends Block> belly, Supplier<? extends Block> head) {
        return new Block[] {feet.get(), belly.get(), head.get()};
    }

    private static Supplier<Block> wool(Block of) {
        return () -> of;
    }

    /** Not before the blocks are all there. */
    private static Block[][][] made() {
        var red = wool(Blocks.WOOL.red());
        var black = wool(Blocks.WOOL.black());
        var orange = wool(Blocks.WOOL.orange());
        var white = wool(Blocks.WOOL.white());
        var purple = wool(Blocks.WOOL.purple());
        var magenta = wool(Blocks.WOOL.magenta());
        var yellow = wool(Blocks.WOOL.yellow());
        var brown = wool(Blocks.WOOL.brown());
        var green = wool(Blocks.WOOL.green());
        return new Block[][][] {
            // A farm: hay, planks and a pumpkin.
            {{Blocks.OAK_PLANKS, Blocks.HAY_BLOCK, Blocks.HAY_BLOCK}, {Blocks.HAY_BLOCK, Blocks.HAY_BLOCK, Blocks.PUMPKIN}, {Blocks.WOOL.yellow(), Blocks.WOOL.yellow(), Blocks.HAY_BLOCK}},
            // The badlands: red sand, terracotta and raw gold.
            {{Blocks.RED_SANDSTONE, Blocks.RAW_GOLD_BLOCK, Blocks.TERRACOTTA}, {Blocks.TERRACOTTA, Blocks.RED_SAND, Blocks.RED_SAND}, {Blocks.RED_SAND, Blocks.RED_SAND, Blocks.RED_SAND}, {Blocks.RED_SAND, Blocks.RED_SAND, Blocks.TERRACOTTA}},
            // The snow: iron, snow and wool.
            {{Blocks.IRON_BLOCK, Blocks.IRON_BLOCK, Blocks.WOOL.white()}, {Blocks.SNOW_BLOCK, Blocks.IRON_BLOCK, Blocks.WOOL.lightBlue()}, {Blocks.WOOL.white(), Blocks.IRON_BLOCK, Blocks.WOOL.white()},
                    {Blocks.SNOW_BLOCK, Blocks.SNOW_BLOCK, Blocks.WOOL.lightBlue()}, {Blocks.SNOW_BLOCK, Blocks.WOOL.white(), Blocks.WOOL.white()}, {Blocks.WOOL.white(), Blocks.WOOL.lightBlue(), Blocks.WOOL.white()}},
            // Gevurah: wrathstone, and what has gone through the fire.
            {body(AbyssBlocks.WRATHSTONE, AbyssBlocks.POLISHED_WRATHSTONE, AbyssBlocks.CHISELED_WRATHSTONE), body(AbyssBlocks.WRATHSTONE_BRICKS, AbyssBlocks.WRATHSTONE, red),
                    body(AbyssBlocks.CRACKED_WRATHSTONE, AbyssBlocks.CINDERS, red), body(AbyssBlocks.WRATHSTONE, red, black), body(AbyssBlocks.WRATHSTONE_BRICKS, orange, red),
                    body(AbyssBlocks.CRACKED_WRATHSTONE, red, black), body(AbyssBlocks.WRATHSTONE, black, red), body(AbyssBlocks.POLISHED_WRATHSTONE, red, white)},
            // Netzach: a garden gone over.
            {body(AbyssBlocks.TRAVERTINE, AbyssBlocks.WITHERED_SOIL, AbyssBlocks.LAURELWOOD_LOG), body(AbyssBlocks.TRAVERTINE_BRICKS, AbyssBlocks.OVERGROWN_LAURELWOOD, AbyssBlocks.DRY_MOSS),
                    body(AbyssBlocks.LAURELWOOD_LOG, AbyssBlocks.LAURELWOOD_PLANKS, AbyssBlocks.DRY_MOSS), body(AbyssBlocks.LAUREL_LEAVES, AbyssBlocks.DRY_MOSS, purple),
                    body(AbyssBlocks.LAURELWOOD_PLANKS, AbyssBlocks.DRY_MOSS, magenta), body(AbyssBlocks.DRY_MOSS, purple, white), body(AbyssBlocks.DRY_MOSS, white, purple),
                    body(AbyssBlocks.DRY_MOSS, magenta, purple), body(AbyssBlocks.DRY_MOSS, purple, white), body(AbyssBlocks.DRY_MOSS, white, magenta)},
            // Malkuth: kingdomstone, and the ground it stands on.
            {body(AbyssBlocks.KINGDOMSTONE, AbyssBlocks.CHISELED_KINGDOMSTONE, AbyssBlocks.OLIVE_PLANKS), body(AbyssBlocks.RUSSET_SAND, AbyssBlocks.KINGDOMSTONE_BRICKS, yellow),
                    body(AbyssBlocks.BLACK_EARTH, AbyssBlocks.KINGDOMSTONE, brown), body(AbyssBlocks.FEN_MOSS, AbyssBlocks.POLISHED_KINGDOMSTONE, brown),
                    body(AbyssBlocks.CITRINE_TURF, AbyssBlocks.CRACKED_KINGDOMSTONE_BRICKS, green), body(AbyssBlocks.RUSSET_SAND, AbyssBlocks.FEN_MOSS, brown),
                    body(AbyssBlocks.CITRINE_TURF, AbyssBlocks.FEN_MOSS, yellow), body(AbyssBlocks.FEN_MOSS, green, yellow), body(AbyssBlocks.CITRINE_TURF, yellow, brown),
                    body(AbyssBlocks.FEN_MOSS, brown, green), body(AbyssBlocks.CITRINE_TURF, green, yellow), body(AbyssBlocks.FEN_MOSS, yellow, green)}};
    }

    /** Which of them, from 1. */
    public final int which;
    public final ServerLevel level;
    public final List<Makeshift> members = new ArrayList<>();
    /** Where it is called to, and which way it faces. */
    public final Vec3 at;
    public final float yaw;
    /** Whether this is where it is at home. Otherwise somebody called it here, and it goes when they do. */
    boolean placed;
    public @Nullable UUID whose;
    @Nullable Stack stack;
    private long rests;
    private @Nullable Stack against;
    private int t;
    /** Set once another stack has beaten it. */
    public boolean beaten;

    private Crew(int which, ServerLevel level, Vec3 at, float yaw) {
        this.which = which;
        this.level = level;
        this.at = at;
        this.yaw = yaw;
    }

    /** Whether this is one of a crew's bodies. Those are nobody's, and stay so. Server only: nothing about it is sent. */
    public static boolean member(Makeshift m) {
        return m.notes.get(KEPT) instanceof Crew;
    }

    /** Whether a player has beaten this one, from 1. */
    public static boolean beaten(ServerPlayer p, int which) {
        return (Records.finds(p.level(), p.getUUID()).crews >> which - 1 & 1) != 0;
    }

    /** A hand may pat one of a crew, or play with it, but not change its blocks, its mark or its name, nor put it away. It shakes its head, and whatever that was stays in the hand. */
    public static final Touch HANDS = new Touch() {
        @Override
        public InteractionResult use(Makeshift m, Player p, InteractionHand hand, int place) {
            if (!member(m) || !changes(p.getItemInHand(hand))) return InteractionResult.PASS;
            if (m.act() < Acts.DOWNSTAIRS || m.act() == GameActs.STACKED || m.act() == GameActs.GRIPS) m.act(GameActs.REFUSES);
            return InteractionResult.CONSUME;
        }
    };

    private static boolean changes(ItemStack held) {
        return Family.fits(held) || held.is(Items.NAME_TAG) || held.is(Items.WET_SPONGE) || held.is(Items.POTION) || held.getItem() instanceof Stamps.CarvedStamp || held.getItem() instanceof SomebodyItem;
    }

    public static List<StackRules.Built> built(int which) {
        List<StackRules.Built> all = new ArrayList<>();
        for (Block[] b : bodies(which)) all.add(new StackRules.Built(family(b[0]), family(b[1]), family(b[2])));
        return all;
    }

    /** Who of them holds on to the one below, bottom first. */
    public static boolean[] holds(int which) {
        boolean[] all = new boolean[bodies(which).length];
        for (int i = 1; i < all.length; i++) all[i] = which >= FLOORS;
        return all;
    }

    /** Whether one of these holds on to the other, standing next to each other. */
    boolean holds(Makeshift a, Makeshift b) {
        return which >= FLOORS && Math.abs(members.indexOf(a) - members.indexOf(b)) == 1;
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

    /** Calls a crew to a place. They turn up in rows, behind the one the rest will stand on, and start building. */
    public static Crew call(ServerLevel level, int which, Vec3 at, float yaw) {
        Crew c = new Crew(which, level, at, yaw);
        c.fill();
        ALL.add(c);
        return c;
    }

    private void fill() {
        Block[][] all = bodies(which);
        for (int i = 0; i < all.length; i++) {
            Makeshift m = put(level, stands(i, all.length), yaw, all[i][0], all[i][1], all[i][2]);
            if (m == null) continue;
            m.stays = true;
            m.home = at;
            m.notes.put(KEPT, this);
            m.mark(Mark.LADDER);
            members.add(m);
        }
    }

    /** Where each of them waits its turn. On ground that isn't level each stands on what there is, or, where there isn't any, with the first. */
    private Vec3 stands(int i, int of) {
        if (i == 0) return at;
        int row = (i - 1) / ABREAST, abreast = Math.min(ABREAST, of - 1 - row * ABREAST);
        Vec3 back = Vec3.directionFromRotation(0, yaw + 180), side = Vec3.directionFromRotation(0, yaw + 90);
        Vec3 to = at.add(back.scale(BEHIND + row * APART)).add(side.scale(((i - 1) % ABREAST - (abreast - 1) / 2.0) * APART));
        for (int up : new int[] {0, 1, -1, -2}) {
            BlockPos p = BlockPos.containing(to).above(up);
            if (Places.open(level, p) && Places.open(level, p.above()) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) return new Vec3(to.x, up == 0 ? at.y : p.getY(), to.z);
        }
        return at;
    }

    /** All of it goes, and leaves nothing behind. */
    public void dismiss() {
        away();
        ALL.remove(this);
    }

    private void away() {
        if (against != null) {
            still(against);
            against = null;
        }
        if (stack != null) stack.gone();
        stack = null;
        for (Makeshift m : members) {
            Record r = m.record == null ? null : Records.get(level, m.record);
            if (r != null) Records.forget(level.getServer(), r);
            m.discard();
        }
        members.clear();
    }

    /** Whether there is anybody for it to be here for. A player who has died, left or gone to another world isn't here. */
    private boolean wanted() {
        if (placed) return level.players().stream().anyMatch(p -> here(p) && p.position().distanceTo(at) <= AWAY) && !(which == Places.MALKUTH && Lilith.in(level) != null);
        return whose == null || level.players().stream().anyMatch(p -> whose.equals(p.getUUID()) && here(p));
    }

    private static boolean here(Player p) {
        return p.isAlive() && !p.isRemoved();
    }

    /** The stack this one is to climb, if it's its turn, or nearly. The rest wait where they are. */
    @Nullable Stack turn(Makeshift m) {
        if (stack == null || stack.over()) return null;
        int at = members.indexOf(m);
        return at > 0 && (at == stack.size() || at == stack.size() + 1 && stack.climber != null) ? stack : null;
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
        if (!wanted() || members.stream().allMatch(Makeshift::isRemoved)) {
            dismiss();
            return;
        }
        if (members.stream().anyMatch(Makeshift::isRemoved)) {
            // One short, it is no crew. They all go, and all of them come again.
            away();
            if (level.isPositionEntityTicking(BlockPos.containing(at))) fill();
            rests = 0;
            return;
        }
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
        // By what each really weighs, whoever holds on to whom.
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

    private static void still(Stack s) {
        s.shoved = 0;
        s.shoves = 0;
        s.walks = Vec3.ZERO;
    }

    private void finish(long now, boolean we, boolean they) {
        Stack s = stack, o = against;
        against = null;
        rests = now + AGAIN;
        for (Stack each : new Stack[] {s, o}) if (each != null) still(each);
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
        for (Crew c : List.copyOf(ALL)) if (c.level == level) c.tick();
    }
}
