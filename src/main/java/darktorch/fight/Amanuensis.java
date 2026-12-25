package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Echoes;
import darktorch.abyss.kin.ArchiveMobs;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Amanuensis (hod-fights.md section 1). It doesn't attack: it writes down what happens, and at the full stop it has happened. A blow on the
 * word while it's wet smudges it, and then it hasn't. From half its health it weighs instead: how often whoever it's about has done a thing.
 *
 * <p>Where this entity stands is the nib of its pen. The hand behind that is what's struck, and the clerk at the desk is only furniture with a head.
 */
public class Amanuensis extends Fight<Amanuensis.Act> {
    public enum Act { WAITS, GREETS, HOLDS, WRITES, GUARDS, DIPS, SHAKES, BLOTTED, TURNS, ENDS }

    /** What a line says, and what a weight's drawn as. */
    public enum Line { SHELVING, RUN_ON, SEAL, PRESSING, SUMMONS, ENTRY, SWORD, SHIELD, APPLE, FEATHER, GREETING, LAST }

    /** One line: a picture, then the words, then the pen's away at the well. An echo takes as long as all of it. */
    public static final int PICTURE = 20, STOP = 100, BEAT = 160, RUN_STOP = 200, RUN_BEAT = 260, SHAKE = 16, SHAKE_ENDS = 38, TURN = 80, LONG = 180;
    /** How many rules there are, how far apart, and where the first is. */
    public static final int RULES = 9, APART = 4, FIRST = -16;
    /** From where the words start to where they stop. */
    public static final double LEFT = -8, RIGHT = 8;
    /** How much of it is still wet behind the pen. */
    public static final double WET = 3;
    private static final int HALF = 12, DEEP = 20, WARNS = 30;
    private static final Vec3 DESK = new Vec3(0, 0, -25);

    private static final Set<Amanuensis> HERE = Collections.newSetFromMap(new WeakHashMap<>());

    /** What somebody has done since it was last weighed. */
    private static final class Counted {
        int blows, blocks, eaten, air, still, shut;
        Vec3 was = Vec3.ZERO;

        double of(Line l) {
            return switch (l) {
                case SWORD -> blows / 20.0;
                case SHIELD -> blocks / 2.0;
                case APPLE -> eaten;
                case FEATHER -> air / 100.0;
                default -> 0;
            };
        }

        int number(Line l) {
            return l == Line.SWORD ? blows : l == Line.SHIELD ? blocks : l == Line.APPLE ? eaten : air / 20;
        }

        void weighed(Line l) {
            if (l == Line.SWORD) blows = 0;
            if (l == Line.SHIELD) blocks = 0;
            if (l == Line.APPLE) eaten = 0;
            if (l == Line.FEATHER) air = 0;
        }
    }

    private record Echo(Vec3 at, Vec3 from, UUID by, int when) {}

    private record Pool(Vec3 at, int until) {}

    private final Map<UUID, Counted> counted = new HashMap<>();
    private final List<Echo> echoes = new ArrayList<>();
    private final List<Pool> pools = new ArrayList<>();
    private final List<Prop> loose = new ArrayList<>();
    private final Prop[] ticks = new Prop[2];
    /** Where the next two weights will be drawn: the square's column and row. */
    private final int[][] squares = new int[3][];
    private @Nullable Prop figure, head, hand, left, wet, words, picture, second;
    private @Nullable LivingEntity called;
    private Line line = Line.GREETING;
    private @Nullable Line last, before, next;
    private @Nullable UUID subject, blotter;
    private int beat, lines, rule, blots, turn, shaken, sinceBig, due, clock;
    private boolean blot, guard, noTick, swung;
    private Vec3 spot = Vec3.ZERO, knuckles = Vec3.ZERO, row = Vec3.ZERO, from = Vec3.ZERO;
    private @Nullable DamageSource lastBlow;
    private float aimed = 1;

    public Amanuensis(EntityType<? extends Amanuensis> type, Level level) {
        super(type, level, "amanuensis", Act.class, BossEvent.BossBarColor.WHITE);
        setNoGravity(true);
        if (!level.isClientSide()) HERE.add(this);
    }

    static void register(IEventBus bus) {
        bus.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (e.getEntity() instanceof ServerPlayer p && (e.getItem().has(net.minecraft.core.component.DataComponents.FOOD) || e.getItem().has(net.minecraft.core.component.DataComponents.POTION_CONTENTS))) for (Amanuensis a : List.copyOf(HERE)) if (a.joined(p)) a.count(p).eaten++;
        });
        bus.addListener((LivingShieldBlockEvent e) -> {
            if (e.getBlocked() && e.getEntity() instanceof ServerPlayer p) for (Amanuensis a : List.copyOf(HERE)) if (a.joined(p)) a.count(p).blocks++;
        });
    }

    // ---- The end of the hall ----

    private static final class Hall {
        static final Arena PLACE = place();
    }

    private static final Block PAPER = Blocks.WOOL.white(), RULED = Blocks.WOOL.lightGray();

    private static Block sheet(int x, int z, boolean squares) {
        if (squares) return Math.floorMod(x, 6) == 0 && Math.abs(x) < HALF || Math.floorMod(z, 6) == 0 && Math.abs(z) <= 18 ? RULED : PAPER;
        return Math.floorMod(z - FIRST, APART) == 2 ? RULED : PAPER;
    }

    private static Arena place() {
        Arena a = new Arena();
        Block brass = AbyssBlocks.HALL_BRASS.get(), wood = AbyssBlocks.HALLWOOD_PLANKS.get(), post = AbyssBlocks.HALLWOOD_POST.get(), shelf = AbyssBlocks.ARCHIVE_SHELF.get(), worn = AbyssBlocks.ARCHIVE_SHELF_WORN.get();
        for (int x = -24; x <= 24; x++) for (int z = -26; z <= 22; z++) {
            for (int y = 0; y <= 9; y++) a.set(x, y, z, Blocks.AIR);
            if (Math.abs(x) <= HALF && Math.abs(z) <= DEEP) a.set(x, -1, z, sheet(x, z, false));
            else if (Math.abs(x) <= HALF + 1 && Math.abs(z) <= DEEP + 1) a.set(x, -1, z, brass);
        }
        // Cases down both sides, with ways out between them.
        for (int side = -1; side <= 1; side += 2) for (int z = -20; z <= 20; z++) for (int d = 22; d <= 23; d++) {
            int bay = Math.floorMod(z + 20, 10);
            if (bay == 4 || bay == 5) continue;
            for (int y = 0; y <= 8; y++) a.set(side * d, y, z, y == 8 || y == 4 ? wood : bay == 3 || bay == 6 || bay == 0 && Math.abs(z) == 20 ? post : (x(z) + y * 3) % 7 == 0 ? worn : shelf);
        }
        // The wells, down the margin.
        for (int side = -1; side <= 1; side += 2) for (int z = -16; z <= 16; z += 8) {
            int x = side * 15;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) a.set(x + dx, 0, z + dz, dx == 0 && dz == 0 ? FightMobs.STILL_INK.get() : dx == 0 || dz == 0 ? brass : Blocks.AIR);
        }
        // It's part of its desk, and nobody walks through either.
        a.box(-10, 0, -26, 10, 3, -23, Blocks.BARRIER).box(-3, 4, -26, 3, 9, -24, Blocks.BARRIER);
        return a;
    }

    private static int x(int z) {
        return Math.abs(z * 5);
    }

    @Override
    public Arena arena() {
        return Hall.PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Hall.PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    private void lays(ServerLevel level, boolean squares, int from, int to) {
        BlockPos at = BlockPos.containing(home);
        for (int z = from; z <= to; z++) for (int x = -HALF; x <= HALF; x++) {
            Block is = sheet(x, z, squares);
            BlockPos p = at.offset(x, -1, z);
            if (!level.getBlockState(p).is(is)) level.setBlock(p, is.defaultBlockState(), 2);
        }
    }

    // ---- What it says of itself ----

    @Override
    protected String song() {
        return "amanuensis";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case WAITS, GREETS, HOLDS, TURNS, ENDS -> MusicDirector.SILENT;
            default -> form() == 0 ? 1 : left() > 0.25 ? 2 : 3;
        };
    }

    @Override
    protected int colour() {
        return 0x3A4FB4;
    }

    @Override
    protected double leash() {
        return 36;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    private Counted count(Player p) {
        return counted.computeIfAbsent(p.getUUID(), k -> new Counted());
    }

    /** For the tests. */
    public Line line() {
        return line;
    }

    public int beat() {
        return beat;
    }

    public boolean blotted() {
        return blot;
    }

    public @Nullable Prop tick(int nth) {
        return ticks[nth];
    }

    public void writes(Line what) {
        next = what;
    }

    // ---- What it takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0.003f;
    }

    @Override
    protected double counts(DamageSource source) {
        return switch (act()) {
            case WAITS, GREETS, HOLDS, TURNS, ENDS -> 0;
            default -> aimed;
        };
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if ((act() == Act.WAITS || act() == Act.GREETS || act() == Act.HOLDS) && source.getEntity() instanceof ServerPlayer p) {
            join(p);
            begins(level);
            return false;
        }
        float had = left();
        boolean took = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer p && had > left()) {
            count(p).blows++;
            lastBlow = source;
        }
        if (act() == Act.TURNS || act() == Act.ENDS || left() > floor() + 0.0005f) return took;
        clean(level);
        if (form() == 0) act(Act.TURNS);
        else {
            beat = 0;
            rule = Math.min(rule, RULES - 3);
            act(Act.ENDS);
        }
        return took;
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p)) return false;
        if (act() == Act.WAITS || act() == Act.GREETS || act() == Act.HOLDS) {
            join(p);
            begins(level);
            return true;
        }
        if (what == wet) {
            join(p);
            blots(level, p.getUUID(), p.position(), false);
            return true;
        }
        for (Prop t : ticks) if (t != null && t == what) {
            // The hand can't see it, and in eight seconds it lands again.
            join(p);
            Vec3 at = t.position().add(0, 0.2, 0);
            if (echoes.stream().noneMatch(e -> e.at.distanceTo(at) < 0.5 && e.when > tickCount + BEAT - 10)) echoes.add(new Echo(at, p.getBoundingBox().getCenter(), p.getUUID(), tickCount + BEAT));
            level.playSound(null, t.blockPosition(), SoundEvents.WOOL_HIT, SoundSource.HOSTILE, 1.2f, 0.8f);
            return true;
        }
        if (what != hand && what != left && what != head) return false;
        aimed = what == head ? (float) number("head", 0.5) : 1;
        damageCooldownTime = 0;
        try {
            return hurtServer(level, source, damage);
        } finally {
            aimed = 1;
        }
    }

    // ---- The blot ----

    /** Somebody has struck the wet word, or an echo of theirs has. */
    private void blots(ServerLevel level, UUID by, Vec3 stood, boolean echo) {
        if (blot || wet == null) return;
        Vec3 off = stood.subtract(wet.position()).multiply(1, 0, 1);
        ServerPlayer p = level.getPlayerByUUID(by) instanceof ServerPlayer s ? s : null;
        // With its knuckles turned, or its other hand round it, it can be come at only from the open side. An echo it doesn't see.
        if (!echo && knuckles.lengthSqr() > 0 && off.normalize().dot(knuckles) > 0.15) {
            level.playSound(null, wet.blockPosition(), SoundEvents.PACKED_MUD_HIT, SoundSource.HOSTILE, 1.6f, 0.6f);
            if (p != null) p.sendOverlayMessage(Component.translatable("message.darktorch.amanuensis.guarded"));
            return;
        }
        blot = true;
        blotter = by;
        Vec3 at = wet.position();
        wet.discard();
        wet = null;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, 2, 0.6f);
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.2, at.z, 30, 1.1, 0.1, 0.5, 0.05);
        Prop smear = Prop.put(level, this, "smear", at, random.nextFloat() * 40 - 20, 0.1, 0.1);
        smear.until = tickCount + 260;
        loose.add(smear);
        for (Prop w : new Prop[] {words, second, picture}) if (w != null) w.state(w.state() | 256);
        for (Prop k : loose) if (k.kind().equals("case") || k.kind().equals("page")) k.until = tickCount + 6;
        if (act() == Act.ENDS) {
            // It writes it again.
            beat = -30;
            rule = (rule + 1) % RULES;
            return;
        }
        act(Act.BLOTTED);
        figure(2);
    }

    // ---- What's lying about ----

    private void clean(ServerLevel level) {
        for (Prop p : new Prop[] {wet, words, picture, second, ticks[0], ticks[1]}) if (p != null) p.discard();
        wet = words = picture = second = ticks[0] = ticks[1] = null;
        for (Prop p : loose) p.discard();
        loose.clear();
        echoes.clear();
        pools.clear();
        knuckles = Vec3.ZERO;
    }

    private void clears(ServerLevel level) {
        clean(level);
        for (Prop p : new Prop[] {figure, head, hand, left}) if (p != null) p.discard();
        figure = head = hand = left = null;
        if (called != null) called.discard();
        called = null;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level) clears(level);
        HERE.remove(this);
        super.remove(reason);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears(level);
        super.alone(level);
        lays(level, false, -DEEP, DEEP);
        counted.clear();
        beat = lines = rule = blots = sinceBig = 0;
        blot = guard = noTick = false;
        next = last = before = null;
    }

    private void figure(int state) {
        if (figure != null) figure.state(state);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WAITS && act() != Act.GREETS && act() != Act.HOLDS) return;
        clean(level);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Math.abs(p.getX() - home.x) <= HALF && Math.abs(p.getZ() - home.z) <= DEEP) join(p);
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.amanuensis.struck", p.getName()));
        level.playSound(null, home.x, home.y, home.z, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.HOSTILE, 3, 0.5f);
        rule = 1;
        beat = 0;
        lines = 0;
        starts(level);
    }

    @Override
    protected void fight(ServerLevel level) {
        if (figure == null || figure.isRemoved()) figure = Prop.put(level, this, "figure", home.add(DESK), 0, 0.1, 0.1);
        if (head == null || head.isRemoved()) head = Prop.put(level, this, "head", home.add(DESK).add(0, 9.4, 1.4), 0, 4.2, 4.2);
        loose.removeIf(p -> {
            if (p.until > 0 && tickCount >= p.until) p.discard();
            return p.isRemoved();
        });
        stand();
        hangs(true);
        if (act() == Act.WAITS || act() == Act.GREETS || act() == Act.HOLDS) greets(level);
        else {
            watches(level);
            comesBack(level);
            pools(level);
            if (act() == Act.TURNS) turns(level);
            else if (act() == Act.ENDS) ends(level);
            else beats(level);
        }
        if (isRemoved() || isDeadOrDying()) return;
        boolean there = act() != Act.WAITS;
        if (there && (hand == null || hand.isRemoved())) hand = Prop.put(level, this, "hand", position(), 0, 2.3, 1.9);
        if (!there && hand != null) {
            hand.discard();
            hand = null;
        }
        if (hand != null) hand.setPos(position().add(way().scale(-2)).add(0, 0.3, 0));
    }

    /** What everybody has been doing. */
    private void watches(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) {
            Counted c = count(p);
            if (up(p) > 20 || p.isFallFlying()) c.air++;
            c.still = p.position().distanceToSqr(c.was) < 0.0004 && p.onGround() ? c.still + 1 : 0;
            c.was = p.position();
            // A shield kept up is a blow kept off, every two seconds.
            c.shut = p.isBlocking() ? c.shut + 1 : 0;
            if (c.shut > 0 && c.shut % 40 == 0) c.blocks++;
        }
    }

    private void comesBack(ServerLevel level) {
        for (Echo e : List.copyOf(echoes)) {
            if (tickCount == e.when - WARNS) Echoes.show(level, e.from, e.at);
            if (tickCount > e.when - 20 && tickCount % 5 == 0) level.playSound(null, e.at.x, e.at.y, e.at.z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.HOSTILE, 0.6f, 0.7f + (20 - (e.when - tickCount)) * 0.05f);
            if (tickCount < e.when) continue;
            echoes.remove(e);
            level.playSound(null, e.at.x, e.at.y, e.at.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1, 0.6f);
            if (wet != null && Math.abs(wet.getX() - e.at.x) <= WET && Math.abs(wet.getZ() - e.at.z) <= 2) blots(level, e.by, e.from, true);
        }
    }

    private void pools(ServerLevel level) {
        pools.removeIf(k -> tickCount >= k.until);
        if (tickCount % 10 == 0) for (Pool k : pools) for (ServerPlayer p : fighters(level)) if (Math.abs(p.getX() - k.at.x) < 3.2 && Math.abs(p.getZ() - k.at.z) < 3.2 && p.getY() < home.y + 0.6) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        }
    }

    // ---- Before it ----

    private void greets(ServerLevel level) {
        ServerPlayer on = null;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Math.abs(p.getX() - home.x) <= HALF && Math.abs(p.getZ() - home.z) <= DEEP && Math.abs(p.getY() - home.y) < 4) on = p;
        if (act() == Act.WAITS) {
            setPos(home.x, home.y, home.z + z(0));
            if (on == null || since < 20) return;
            setPos(at(LEFT, 0));
            words = text(level, line(Line.GREETING, on), 0);
            line = Line.GREETING;
            act(Act.GREETS);
            return;
        }
        if (act() == Act.GREETS) {
            writes(level, since, 10, 90, 0, words);
            if (since > 96) act(Act.HOLDS);
            return;
        }
        clock = on != null ? 0 : clock + 1;
        // Nobody has struck anything, and nobody's there to.
        if (clock < 200) return;
        clock = 0;
        clean(level);
        act(Act.WAITS);
    }

    // ---- Lines ----

    private static double z(int rule) {
        return FIRST + APART * rule;
    }

    private Vec3 at(double x, int rule) {
        return home.add(x, 0, z(rule));
    }

    private Component line(Line what, @Nullable Player of) {
        String key = "message.darktorch.amanuensis.line." + what.name().toLowerCase(java.util.Locale.ROOT);
        return of == null ? Component.translatable(key) : Component.translatable(key, of.getName());
    }

    /** Words on a rule. How much of them has been written is their state, out of 200, and 256 is that they're smeared. */
    private Prop text(ServerLevel level, Component what, int rule) {
        Prop p = Prop.put(level, this, "words", at(LEFT, rule), 0, 0.1, 0.1);
        p.setCustomName(what);
        return p;
    }

    /** The pen goes from one end of a rule to the other between two moments, and what's behind it is wet. */
    private void writes(ServerLevel level, int now, int from, int to, int rule, @Nullable Prop of) {
        double t = Math.clamp((now - from) / (double) (to - from), 0, 1), x = LEFT + (RIGHT - LEFT) * t;
        setPos(at(x, rule));
        turn(0);
        if (of != null && (of.state() & 256) == 0) of.state((int) (t * 200));
        if (t > 0 && t < 1 && now % 4 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.HOSTILE, 1.2f, 1.2f + random.nextFloat() * 0.2f);
        if (act() == Act.GREETS) return;
        if (t > 0.02 && t < 1) {
            Vec3 on = at(x - Math.min(WET, x - LEFT) / 2, rule);
            if (wet == null || wet.isRemoved()) wet = Prop.put(level, this, "wet", on, 0, WET, 0.4);
            wet.setPos(on);
        } else if (wet != null) {
            wet.discard();
            wet = null;
        }
    }

    private @Nullable ServerPlayer subject(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (p.getUUID().equals(subject)) return p;
        return null;
    }

    private void starts(ServerLevel level) {
        beat = 0;
        blot = false;
        List<ServerPlayer> all = fighters(level);
        if (all.isEmpty()) {
            act(Act.DIPS);
            return;
        }
        ServerPlayer who = all.get(Math.floorMod(turn++, all.size()));
        subject = who.getUUID();
        blots = act() == Act.BLOTTED || wasBlot ? blots : 0;
        guard = noTick;
        noTick = false;
        knuckles = Vec3.ZERO;
        for (Prop p : new Prop[] {words, second, picture}) if (p != null) {
            p.until = tickCount + BEAT * 2;
            loose.add(p);
        }
        words = second = picture = null;
        due = 0;
        swung = false;
        shaken = 0;
        lines++;
        if (form() == 0) numbered(level, who);
        else weighs(level, who);
        before = last;
        last = line;
        act(guard ? Act.GUARDS : Act.WRITES);
        figure(line == Line.ENTRY ? 1 : 0);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 2, 0.8f);
    }

    private boolean wasBlot;

    private boolean may(Line l) {
        return l != last || l != before;
    }

    private void numbered(ServerLevel level, ServerPlayer who) {
        if (next != null) line = next;
        else if (sinceBig > 0 || lines % 4 == 0) {
            line = Line.ENTRY;
        } else line = picks(level, who);
        next = null;
        sinceBig = 0;
        if (line == Line.RUN_ON && rule >= RULES - 1) rule = 0;
        setPos(at(LEFT, rule));
        Component says = line(line, who);
        if (line == Line.ENTRY) {
            // It never lies.
            next = picks(level, who);
            says = Component.translatable("message.darktorch.amanuensis.line.entry", Component.translatable("message.darktorch.amanuensis.entry." + next.name().toLowerCase(java.util.Locale.ROOT)));
        }
        words = text(level, says, rule);
        picture = Prop.put(level, this, "picture", at(LEFT - 1.7, rule), 0, 0.1, 0.1);
        picture.state(line.ordinal());
        spot = new Vec3(who.getX(), home.y, who.getZ());
        ticked(level, line == Line.RUN_ON ? 2 : 1);
        switch (line) {
            case SHELVING -> shelves(level, rule, STOP);
            case RUN_ON -> {
                shelves(level, rule, RUN_STOP);
                shelves(level, rule + 1, RUN_STOP);
            }
            case SEAL -> mark(level, Zone.disc(spot, 2.5), STOP);
            case PRESSING -> {
                Prop p = Prop.put(level, this, "page", home.add(0, 24, 0), 0, 0.1, 0.1);
                p.until = tickCount + STOP + 24;
                p.fly(home.add(0, 3, 0), STOP, 0);
                loose.add(p);
            }
            default -> {}
        }
    }

    private Line picks(ServerLevel level, ServerPlayer who) {
        for (ServerPlayer p : fighters(level)) {
            Counted c = count(p);
            if (up(p) > 80 && may(Line.PRESSING)) return Line.PRESSING;
            if ((c.still > 60 || c.shut > 20) && may(Line.SEAL)) {
                subject = p.getUUID();
                return Line.SEAL;
            }
        }
        boolean near = fighters(level).stream().anyMatch(p -> p.position().distanceTo(position()) < 12);
        double[] likes = {near ? 1 : 2, rule < RULES - 1 ? near ? 0.6 : 1.2 : 0, 1.1, 0.6, called == null || !called.isAlive() ? 0.7 : 0};
        double all = 0;
        for (int k = 0; k < likes.length; k++) all += may(Line.values()[k]) ? likes[k] : 0;
        double at = random.nextDouble() * all;
        for (int k = 0; k < likes.length; k++) if (may(Line.values()[k]) && (at -= likes[k]) < 0) return Line.values()[k];
        return Line.SEAL;
    }

    /** Two small ticks show where the next two lines begin. */
    private void ticked(ServerLevel level, int on) {
        for (int k = 0; k < 2; k++) {
            if (ticks[k] != null) ticks[k].discard();
            ticks[k] = null;
            if (k == 0 && guard && noTick) continue;
            ticks[k] = Prop.put(level, this, "tick", at(LEFT + WET / 2, (rule + on + k) % RULES), 0, WET, 0.3);
            ticks[k].state(k);
        }
    }

    private void shelves(ServerLevel level, int rule, int when) {
        Vec3 mid = at(0, rule);
        mark(level, Zone.lane(mid.add(-22, 0, 0), mid.add(22, 0, 0), 3), when);
        for (int side = -1; side <= 1; side += 2) {
            Prop c = Prop.put(level, this, "case", mid.add(side * 22.5, 0, 0), side < 0 ? -90 : 90, 0.1, 0.1);
            c.until = tickCount + when + 34;
            c.count = tickCount + when;
            loose.add(c);
        }
    }

    // ---- The beat ----

    private int stop() {
        return line == Line.RUN_ON ? RUN_STOP : STOP;
    }

    private int ends() {
        return line == Line.RUN_ON ? RUN_BEAT : BEAT;
    }

    private void beats(ServerLevel level) {
        beat++;
        for (Prop c : loose) if (c.kind().equals("case") && c.state() == 0 && tickCount >= c.count - 9 && !blot) c.state(1);
        if (beat < stop() && !blot) {
            if (guard && beat == PICTURE && form() == 0) {
                ServerPlayer b = blotter == null ? null : level.getPlayerByUUID(blotter) instanceof ServerPlayer s ? s : null;
                if (b != null) knuckles = b.position().subtract(position()).multiply(1, 0, 1).normalize();
            }
            if (form() == 0) {
                if (beat <= PICTURE) setPos(at(LEFT - 1.7 + 1.7 * beat / PICTURE, rule));
                else if (line == Line.RUN_ON && beat > STOP) {
                    if (beat == STOP + 1) second = text(level, Component.translatable("message.darktorch.amanuensis.line.run_on_two"), rule + 1);
                    if (beat <= STOP + PICTURE) setPos(at(RIGHT, rule).lerp(at(LEFT, rule + 1), (beat - STOP) / (double) PICTURE));
                    else writes(level, beat, STOP + PICTURE, RUN_STOP, rule + 1, second);
                } else writes(level, beat, PICTURE, STOP, rule, words);
                stirs(level);
            } else draws(level);
        }
        if (beat == stop() && !blot) {
            if (wet != null) wet.discard();
            wet = null;
            // The stop's put in, and it's dry.
            for (Prop w : new Prop[] {words, second}) if (w != null) w.state(200);
            again();
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.HOSTILE, 3, 0.5f);
            if (form() == 0) happens(level);
            act(Act.DIPS);
            if (line != Line.ENTRY) figure(3);
        }
        if (form() == 1 && beat >= STOP && !blot) falls(level);
        if (beat >= stop() || blot) dips(level);
        if (beat < ends()) return;
        wasBlot = blot;
        blots = blot ? blots + 1 : 0;
        if (blots >= 2) {
            // It has had enough of that, for one line.
            blots = 0;
            noTick = true;
        }
        if (form() == 0) rule = (rule + (line == Line.RUN_ON ? 2 : 1)) % RULES;
        starts(level);
    }

    /** What's named moves a little while it's being named. */
    private void stirs(ServerLevel level) {
        ServerPlayer who = subject(level);
        if (who != null && beat % 5 == 0) level.sendParticles(ParticleTypes.SQUID_INK, who.getX(), who.getY() + 2.3, who.getZ(), 1, 0.05, 0, 0.05, 0);
        if (line == Line.SEAL && beat % 3 == 0) {
            double a = random.nextDouble() * Math.PI * 2;
            level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.CONCRETE.red().defaultBlockState()), spot.x + Math.cos(a) * 2.4, spot.y + 3, spot.z + Math.sin(a) * 2.4, 1, 0, 0, 0, 0);
        }
        if ((line == Line.SHELVING || line == Line.RUN_ON) && beat % 8 == 0) {
            Vec3 on = at((random.nextBoolean() ? 1 : -1) * (20 - random.nextDouble() * 6), line == Line.RUN_ON && random.nextBoolean() ? rule + 1 : rule);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BOOKSHELF.defaultBlockState()), on.x, on.y + 4, on.z, 8, 0.5, 1, 0.8, 0.05);
            level.playSound(null, on.x, on.y, on.z, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.HOSTILE, 2, 0.6f);
        }
        if (line == Line.SEAL && beat == STOP - 9) {
            Prop s = Prop.put(level, this, "seal", spot.add(0, 18, 0), 0, 0.1, 0.1);
            s.until = tickCount + 50;
            s.fly(spot, 9, 0);
            loose.add(s);
        }
        if (line == Line.SUMMONS && beat % 25 == 10) level.playSound(null, home.x + 20, home.y, home.z, SoundEvents.IRON_DOOR_OPEN, SoundSource.HOSTILE, 3, 0.5f);
    }

    private void happens(ServerLevel level) {
        boolean big = false;
        switch (line) {
            case SHELVING, RUN_ON -> {
                boolean two = line == Line.RUN_ON;
                for (int k = 0; k < (two ? 2 : 1); k++) {
                    Vec3 mid = at(0, rule + k);
                    big |= !strike(level, Zone.lane(mid.add(-22, 0, 0), mid.add(22, 0, 0), 3).tall(1, 5), number(two ? "run_on" : "shelving", two ? 6 : 5), false, 0.3, 0.2).isEmpty();
                    for (int x = -20; x <= 20; x += 5) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BOOKSHELF.defaultBlockState()), mid.x + x, mid.y + 0.6, mid.z, 10, 1.6, 0.4, 1, 0.1);
                }
                level.playSound(null, home.x, home.y, home.z + z(rule), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 3, 0.5f);
            }
            case SEAL -> seals(level, spot, 2.5, number("seal", 3));
            case PRESSING -> {
                level.playSound(null, home.x, home.y + 3, home.z, SoundEvents.WOOL_PLACE, SoundSource.HOSTILE, 4, 0.4f);
                for (ServerPlayer p : fighters(level)) if (up(p) >= 20 && p.getY() > home.y + 0.6 && Math.abs(p.getX() - home.x) < 26 && Math.abs(p.getZ() - home.z) < 26) {
                    big |= hit(level, p, number("pressing", 5), false);
                    p.stopFallFlying();
                    p.resetFallDistance();
                    p.teleportTo(p.getX(), ground(level, new Vec3(p.getX(), Math.min(p.getY(), home.y + 3), p.getZ())).y, p.getZ());
                    p.setDeltaMovement(Vec3.ZERO);
                    p.syncVelocity = true;
                }
            }
            case SUMMONS -> {
                if (called != null && called.isAlive()) break;
                var s = ArchiveMobs.SHELVER.get().create(level, EntitySpawnReason.TRIGGERED);
                if (s == null) break;
                double side = position().x > home.x ? -1 : 1;
                s.snapTo(home.x + side * 19, home.y, home.z + 0.5, (float) (90 * side), 0);
                level.addFreshEntity(s);
                ServerPlayer who = subject(level);
                if (who != null) s.setTarget(who);
                called = s;
                level.playSound(null, s.blockPosition(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.HOSTILE, 3, 0.5f);
            }
            default -> {}
        }
        if (big) sinceBig = 1;
    }

    private void seals(ServerLevel level, Vec3 at, double wide, double hard) {
        for (ServerPlayer p : strike(level, Zone.disc(at, wide), hard, false, 0, 0)) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1, false, false));
        level.playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 3, 0.4f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CONCRETE.red().defaultBlockState()), at.x, at.y + 0.2, at.z, 40, wide * 0.4, 0.1, wide * 0.4, 0.15);
    }

    // ---- Between lines ----

    private Vec3 well() {
        double side = getX() > home.x ? 1 : -1;
        return home.add(side * 15, 1.2, Math.clamp(Math.round((getZ() - home.z) / 8) * 8, -16, 16));
    }

    private Vec3 begins(int nth) {
        if (form() == 0) return at(LEFT - 1.7, (rule + (line == Line.RUN_ON ? 2 : 1)) % RULES);
        return square(squares[1]);
    }

    private void dips(ServerLevel level) {
        if (act() == Act.SHAKES) {
            shakes(level);
            return;
        }
        if (act() == Act.DIPS && since == 6 && shaken == 0) {
            ServerPlayer near = null;
            for (ServerPlayer p : fighters(level)) if (p.position().distanceTo(position()) < 5 && random.nextInt(5) < 3) near = p;
            if (near != null) {
                shaken = 1;
                again();
                turn(Zone.yaw(near.position().subtract(position())));
                mark(level, Zone.fan(position(), getYRot(), 5, 45), SHAKE);
                act(Act.SHAKES);
                return;
            }
        }
        int left = ends() - beat;
        if (since == 1) from = well();
        Vec3 to = left > 24 ? from : begins(0);
        Vec3 off = to.subtract(position());
        double pace = left > 24 ? 0.7 : Math.max(0.5, off.length() / Math.max(1, left - 2));
        setPos(off.length() <= pace ? to : position().add(off.normalize().scale(pace)));
        turn(0, 12);
        if (left == 40) level.playSound(null, getX(), getY(), getZ(), SoundEvents.BUCKET_FILL, SoundSource.HOSTILE, 1.4f, 0.7f);
    }

    /** The whole hand rears, and there's ink in front of it. And again the other way, if anybody stayed for it. */
    private void shakes(ServerLevel level) {
        if (since == SHAKE) {
            Zone z = Zone.fan(position(), getYRot(), 5, 45);
            for (ServerPlayer p : strike(level, z, number("shake", 2), true, 0.3, 0.1)) p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
            Vec3 at = position().add(way().scale(2.5));
            level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.5, at.z, 40, 1.4, 0.3, 1.4, 0.1);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SQUID_SQUIRT, SoundSource.HOSTILE, 2, 0.6f);
            boolean stays = false;
            for (ServerPlayer p : fighters(level)) stays |= z.holds(p);
            if (stays && shaken == 1 && ends() - beat > SHAKE + 12) {
                shaken = 2;
                again();
                mark(level, z, SHAKE);
                act(Act.SHAKES);
                return;
            }
        }
        if (since >= SHAKE + 8 || ends() - beat <= 10) act(Act.DIPS);
    }

    // ---- The turn ----

    /** A new side of the sheet comes up under everybody's feet, and the other hand out of its sleeve. */
    private void turns(ServerLevel level) {
        if (since == 1) {
            figure(4);
            level.playSound(null, home.x, home.y, home.z, SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 4, 0.4f);
            from = position();
        }
        setPos(from.lerp(home.add(-6, 1.5, -17), Math.min(1, since / 40.0)));
        if (since >= 10 && since < 10 + DEEP * 2 + 1) {
            int z = since - 10 - DEEP;
            lays(level, true, z, z);
            if (since % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, home.x, home.y + 0.1, home.z + z, 14, 6, 0, 0.3, 0);
        }
        if (since == 30) {
            left = Prop.put(level, this, "left", home.add(7, 4, -21), 0, 4, 2);
            left.state(3);
        }
        if (since == 58 && left != null) left.fly(home.add(6, 0, -14), 16, 2);
        if (since < TURN) return;
        form(1);
        last = before = next = null;
        for (int k = 0; k < 3; k++) squares[k] = fresh();
        starts(level);
    }

    // ---- Weights ----

    private int[] fresh() {
        for (int t = 0; t < 30; t++) {
            int[] s = {random.nextInt(4), random.nextInt(6)};
            boolean had = false;
            for (int[] o : squares) had |= o != null && Math.abs(o[0] - s[0]) + Math.abs(o[1] - s[1]) < 2;
            if (!had) return s;
        }
        return new int[] {random.nextInt(4), random.nextInt(6)};
    }

    private Vec3 square(int[] s) {
        return home.add(-9 + 6 * s[0], 0, -15 + 6 * s[1]);
    }

    private static boolean on(int c, int r) {
        return c >= 0 && c < 4 && r >= 0 && r < 6;
    }

    private void weighs(ServerLevel level, ServerPlayer who) {
        if (lines > 1) {
            squares[0] = squares[1];
            squares[1] = squares[2];
            squares[2] = fresh();
        }
        Counted c = count(who);
        line = next != null ? next : Line.SWORD;
        double most = 0;
        if (next == null) for (Line l : new Line[] {Line.SWORD, Line.SHIELD, Line.APPLE, Line.FEATHER}) if (may(l) && c.of(l) > most) {
            most = c.of(l);
            line = l;
        }
        next = null;
        int number = c.number(line);
        due = Math.clamp((int) Math.floor(c.of(line)), 1, 3);
        c.weighed(line);
        Vec3 at = square(squares[0]);
        // It falls due along the row that has room for it, toward whoever it's about if it can.
        Vec3 to = who.position().subtract(at);
        double best = -1e9;
        for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int room = 1;
            while (room < due && on(squares[0][0] + d[0] * room, squares[0][1] + d[1] * room)) room++;
            double likes = room * 100 + to.x * d[0] + to.z * d[1];
            if (likes > best) {
                best = likes;
                row = new Vec3(d[0], 0, d[1]);
            }
        }
        while (due > 1 && !on(squares[0][0] + (int) row.x * (due - 1), squares[0][1] + (int) row.z * (due - 1))) due--;
        setPos(at.add(-1.5, 0, 1.5));
        picture = Prop.put(level, this, "picture", at, Zone.yaw(row), 0.1, 0.1);
        picture.state(line.ordinal());
        words = Prop.put(level, this, "number", at.add(0, 0, 2.2), 0, 0.1, 0.1);
        words.setCustomName(Component.translatable("message.darktorch.amanuensis.weighed", who.getName(), number));
        for (int k = 0; k < 2; k++) {
            if (ticks[k] != null) ticks[k].discard();
            ticks[k] = k == 0 && noTick ? null : Prop.put(level, this, "tick", square(squares[k + 1]), 0, WET, 0.3);
            if (ticks[k] != null) ticks[k].state(k);
        }
        // The other hand rests on it, and it's open only at the wrist.
        knuckles = to.multiply(1, 0, 1).normalize();
        if (knuckles.lengthSqr() < 0.1) knuckles = new Vec3(0, 0, 1);
        if (left == null || left.isRemoved()) left = Prop.put(level, this, "left", at, 0, 4, 2);
        left.state(1);
        left.setYRot(Zone.yaw(knuckles));
        left.fly(at.add(knuckles.scale(-1.2)), 12, 2);
        mark(level, Zone.lane(at.add(row.scale(-3)), Zone.yaw(row), 6 * due, 6), STOP);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_BREAK, SoundSource.HOSTILE, 3, 0.4f);
    }

    private void draws(ServerLevel level) {
        Vec3 at = square(squares[0]);
        double a = beat * 0.21, r = 1.5 - 0.4 * Math.sin(beat * 0.07);
        // The last stroke goes the way it'll fall due.
        Vec3 pen = beat < STOP - 14 ? at.add(Math.cos(a) * r, 0, Math.sin(a) * r) : at.add(row.scale(-1.5 + 3.5 * (beat - STOP + 14) / 14.0));
        if (beat < 8) pen = position().lerp(pen, 0.3);
        setPos(pen);
        turn(0);
        picture.state(line.ordinal() | Math.min(127, beat * 127 / STOP) << 9);
        words.state(Math.clamp((beat - 60) * 6, 0, 200));
        if (beat % 4 == 0) level.playSound(null, getX(), getY(), getZ(), SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.HOSTILE, 1.2f, 1.1f);
        if (beat == 20) left.state(0);
        if (beat < PICTURE) return;
        if (wet == null || wet.isRemoved()) wet = Prop.put(level, this, "wet", at, 0, WET, 0.4);
        ServerPlayer who = subject(level);
        if (who != null && beat % 5 == 0) level.sendParticles(ParticleTypes.SQUID_INK, who.getX(), who.getY() + 2.3, who.getZ(), 1, 0.05, 0, 0.05, 0);
    }

    private static final int EACH = 16, WIND = 20;

    /** What was weighed comes due, one square after another. */
    private void falls(ServerLevel level) {
        int each = line == Line.FEATHER ? WIND : EACH, t = beat - STOP, k = t / each;
        Vec3 first = square(squares[0]);
        if (line == Line.FEATHER) {
            if (k >= due) return;
            Vec3 at = first.add(row.scale(6 * k));
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y + 1.5, at.z, 6, 2, 1, 2, 0.02);
            level.sendParticles(ParticleTypes.GUST, at.x, at.y + 1, at.z, 1, 2, 0.5, 2, 0);
            if (t % each == 0) level.playSound(null, at.x, at.y, at.z, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 2, 0.6f);
            for (ServerPlayer p : fighters(level)) if (in(p.position(), at) && p.getY() < home.y + 16) {
                double hard = p.onGround() ? 0.24 : 0.5;
                p.setDeltaMovement(p.getDeltaMovement().multiply(0.6, 1, 0.6).add(row.scale(hard)));
                p.syncVelocity = true;
            }
            return;
        }
        if (k >= due) {
            if (line == Line.SWORD && t == due * each) left.state(4);
            return;
        }
        Vec3 at = first.add(row.scale(6 * k));
        if (line == Line.SWORD) {
            if (t % each == 0) {
                left.state(2);
                left.setYRot(Zone.yaw(row));
                left.fly(at.add(row.scale(-1.5)), 10, k == 0 ? 3 : 4);
            }
            if (t % each != 10) return;
            for (ServerPlayer p : fighters(level)) if (in(p.position(), at) && p.getY() < home.y + 2.5 && hit(level, p, number("palm", 6), true)) {
                Vec3 off = new Vec3(row.z, 0, -row.x);
                Blows.push(p, off.scale(p.position().subtract(at).dot(off) < 0 ? -1 : 1), 1.1, 0.4);
            }
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.4f, 0.4f);
            Blows.ripple(level, at, 3, 0.3);
        } else if (line == Line.SHIELD) {
            if (t % each == 0) {
                Prop s = Prop.put(level, this, "seal", at.add(0, 18, 0), 0, 0.1, 0.1);
                s.state(1);
                s.until = tickCount + 50;
                s.fly(at, 10, 0);
                loose.add(s);
            }
            if (t % each != 10) return;
            again();
            for (ServerPlayer p : fighters(level)) if (in(p.position(), at) && p.getY() < home.y + 3 && hit(level, p, k == 2 ? 2 : 3, false)) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1, false, false));
            level.playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 3, 0.4f);
        } else if (t % each == 0) {
            pools.add(new Pool(at, tickCount + ticks("ink", 200)));
            Prop s = Prop.put(level, this, "pool", at, 0, 0.1, 0.1);
            s.until = tickCount + ticks("ink", 200);
            loose.add(s);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.BUCKET_EMPTY, SoundSource.HOSTILE, 3, 0.5f);
            level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.4, at.z, 60, 1.6, 0.3, 1.6, 0.05);
        }
    }

    private static boolean in(Vec3 p, Vec3 square) {
        return Math.abs(p.x - square.x) < 3.2 && Math.abs(p.z - square.z) < 3.2;
    }

    // ---- The last line ----

    private void ends(ServerLevel level) {
        beat++;
        if (since == 1) {
            if (left != null) left.state(4);
            if (called != null) called.discard();
            figure(0);
        }
        if (beat < 0) {
            Vec3 to = at(LEFT, rule);
            setPos(position().lerp(to, 0.2));
            blot = false;
            return;
        }
        if (beat <= 1 || words == null || (words.state() & 256) != 0 && beat < 20) {
            if (words != null) {
                words.until = tickCount + 200;
                loose.add(words);
            }
            blot = false;
            beat = Math.max(beat, 2);
            words = text(level, line(Line.LAST, null), rule);
            line = Line.LAST;
        }
        writes(level, beat, 20, LONG, rule, words);
        if (beat < LONG + 12) return;
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.HOSTILE, 4, 0.4f);
        figure(5);
        if (left != null) left.state(5);
        setHealth(0);
        die(lastBlow != null ? lastBlow : damageSources().generic());
    }

    @Override
    protected int dying() {
        return 108;
    }

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        spills(level, "hod_hall", home.add(0, 0.5, -14), 4);
    }
}
