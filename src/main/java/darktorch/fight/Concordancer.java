package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Concordancer (chokmah-fights.md section 4). Everything anybody will do is written down already, and he only looks it up. Six books stand
 * over his court, one for each thing people do in a fight, and each time one of those works its book slides out a notch. Three notches out, he
 * can take it down, and then for a while that thing doesn't work. So it can be seen coming, and steered.
 */
public class Concordancer extends Fight<Concordancer.Act> {
    /** The first is nobody there. READS and MIMES are his finding the place; the rest are his moves. */
    public enum Act { ABSENT, ARRIVES, STALKS, READS, MIMES, SHELF, SLIDE, LEANS, PEN, MARGIN, REFUTED, PINNED, ENDS }

    /** What his books are about. */
    public enum Deed { BLADE, SHOT, GUARD, LEAP, MEAL, WING }

    public static final int NOTCHES = 3;
    public static final int ARRIVE = 80, READ = 15, MIME = 30, CITED = 160, IBID = 100, CALLS = 24, SHELF_ENDS = 40, SWEEP = 16, LEAN = 40, DOWN = 9, LEAN_ENDS = 62, THRUST = 16, PEN_ENDS = 30, LINE = 20, LINE_ENDS = 34, STAGGER = 60, END = 70;
    /** The court is so far from its middle to its edge, the shelves run on so far past that, and they stand so high. */
    static final int COURT = 7, FAR = 15, HIGH = 5;
    private static final double AISLE = 5;

    /** The cited one, and one for nothing; so that a screen can tell what he's acting out. */
    private static final EntityDataAccessor<Integer> SAYS = SynchedEntityData.defineId(Concordancer.class, EntityDataSerializers.INT);

    /** Four blocks of a row of shelves. */
    private static final class Case {
        final int x, z;
        boolean stands = true;
        int blows;
        /** Which way it's falling, and when it lands. */
        int way, lands = -1;
        boolean his;
        @Nullable Prop shown;

        Case(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }

    private record Ink(Zone where, int until, Prop shown) {}

    private final List<Case> cases = new ArrayList<>();
    private final Prop[] tomes = new Prop[Deed.values().length];
    private final int[] notches = new int[Deed.values().length];
    private final List<Ink> inks = new ArrayList<>();
    private final Set<UUID> cut = new HashSet<>(), jumped = new HashSet<>();
    private @Nullable Prop word, glow;
    private @Nullable Deed cited;
    private int citedFor, lastNotch, rest, glance, aloftFor;
    private boolean broken, hadBook = true, plainShelf, plainPen;
    private @Nullable Act last;
    private @Nullable Case called;
    private Vec3 goal = Vec3.ZERO, line = new Vec3(0, 0, 1);
    private int leanX, leanZ, leanWay;

    public Concordancer(EntityType<? extends Concordancer> type, Level level) {
        super(type, level, "concordancer", Act.class, BossEvent.BossBarColor.WHITE);
        for (int x = -6; x <= 6; x += 6) for (int z : new int[] {-12, -8, 8, 12}) cases.add(new Case(x, z));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SAYS, -1);
    }

    /** What he has found, as a number, or -1. */
    public int says() {
        return entityData.get(SAYS);
    }

    @Override
    protected double leash() {
        return 34;
    }

    @Override
    protected double burst() {
        return number("burst", 0.05);
    }

    @Override
    protected int colour() {
        return 0xE6DFC6;
    }

    // ---- His court ----

    private static Arena court() {
        // The library's own chests may be standing in it.
        Arena a = new Arena().sparing();
        Block floor = AbyssBlocks.POLISHED_SAGESTONE.get(), brick = AbyssBlocks.SAGESTONE_BRICKS.get(), shelf = AbyssBlocks.SAGE_SHELF.get();
        for (int x = -11; x <= 11; x++) for (int z = -FAR - 1; z <= FAR + 1; z++) {
            boolean lectern = Math.abs(x) <= 1 && z >= -1 && z <= 2;
            // What lies beyond the outer rows is the library's own.
            if (Math.abs(x) > COURT && (Math.abs(z) < COURT || Math.abs(x) > 8)) continue;
            a.set(x, -1, z, Math.floorMod(x + z, 4) == 0 ? brick : floor);
            for (int y = 0; y <= 9; y++) if (!lectern || y > 1) a.set(x, y, z, Blocks.AIR);
        }
        for (int x = -6; x <= 6; x += 6) for (int side = -1; side <= 1; side += 2) for (int z = 8; z <= FAR; z++) for (int y = 0; y < HIGH; y++) a.set(x, y, z * side, shelf);
        // The six stand on an arch at the north side.
        for (int x = -COURT; x <= COURT; x += COURT * 2) for (int y = 0; y < 6; y++) a.set(x, y, -COURT, AbyssBlocks.SAGESTONE_PILLAR.get());
        for (int x = -COURT; x <= COURT; x++) a.set(x, 5, -COURT, brick);
        return a;
    }

    /** Made when it's first wanted, because the blocks aren't there before that. */
    private static final class Court {
        static final Arena YARD = court();
    }

    @Override
    public Arena arena() {
        return Court.YARD;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (home == null) return false;
        BlockPos o = p.subtract(BlockPos.containing(home));
        return Math.abs(o.getX()) <= 8 && Math.abs(o.getZ()) <= FAR + 1 && o.getY() >= -1 && o.getY() <= 9 && (Math.abs(o.getX()) <= COURT || Math.abs(o.getZ()) >= COURT);
    }

    @Override
    protected List<Vec3> posts() {
        return List.of(new Vec3(home.x, 1.7, home.z));
    }

    private BlockPos lectern() {
        return BlockPos.containing(home).above();
    }

    /** Which aisle somebody's in: its side and its end, or null in the court. */
    private int @Nullable [] aisle(Vec3 at) {
        double x = at.x - home.x, z = at.z - home.z;
        if (Math.abs(z) < 7.2 || Math.abs(z) > FAR + 1.5 || Math.abs(x) > 5.8) return null;
        return new int[] {x < 0 ? -1 : 1, z < 0 ? -1 : 1};
    }

    private Vec3 middle(Case c) {
        return home.add(c.x, 0, c.z + (c.z > 0 ? 1.5 : -1.5));
    }

    private void restore(ServerLevel level) {
        BlockPos o = BlockPos.containing(home);
        for (Case c : cases) {
            c.stands = true;
            c.blows = 0;
            c.lands = -1;
            if (c.shown != null) c.shown.discard();
            c.shown = null;
            Court.YARD.blocks().forEach((at, s) -> {
                if (at.getX() == c.x && in(c, at.getZ()) && at.getY() >= 0 && at.getY() < HIGH) Court.YARD.lays(level, o.offset(at), s);
            });
        }
    }

    private static boolean in(Case c, int z) {
        return c.z > 0 ? z >= c.z && z < c.z + 4 : z <= c.z && z > c.z - 4;
    }

    // ---- For the tests ----

    public int notch(Deed d) {
        return notches[d.ordinal()];
    }

    public void notch(Deed d, int to) {
        notches[d.ordinal()] = to;
        shows();
    }

    public @Nullable Deed cited() {
        return cited;
    }

    public int since() {
        return since;
    }

    public int standing() {
        return (int) cases.stream().filter(c -> c.stands).count();
    }

    @Override
    public void does(String what) {
        if (!(level() instanceof ServerLevel level)) return;
        ServerPlayer p = foe(level);
        if (p == null) return;
        appears(level);
        switch (Act.valueOf(what)) {
            case SHELF, SLIDE -> calls(level, p, what.equals("SLIDE"));
            case LEANS -> {
                leanX = p.getX() < home.x ? -1 : 1;
                leanZ = p.getZ() < home.z ? -1 : 1;
                leans(level);
            }
            case READS -> {
                if (cited == null) reads(level, Deed.BLADE);
            }
            case MIMES -> {}
            default -> super.does(what);
        }
    }

    // ---- What people do ----

    public static void register(IEventBus bus) {
        bus.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (e.getEntity() instanceof ServerPlayer p && e.getItem().has(DataComponents.FOOD)) for (Concordancer c : near(p)) c.did(p, Deed.MEAL);
        });
        bus.addListener((LivingEvent.LivingJumpEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            for (Concordancer c : near(p)) if (c.cited == Deed.LEAP) {
                p.setDeltaMovement(p.getDeltaMovement().multiply(1, 0, 1).add(0, -0.4, 0));
                p.syncVelocity = true;
                c.breaks(p);
            }
        });
        bus.addListener((PlayerInteractEvent.LeftClickBlock e) -> {
            if (e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && e.getEntity() instanceof ServerPlayer p) for (Concordancer c : near(p)) c.knocks(p, e.getPos());
        });
    }

    private static List<Concordancer> near(ServerPlayer p) {
        List<Concordancer> out = new ArrayList<>();
        for (Fight<?> f : Arena.ABOUT) if (f instanceof Concordancer c && !c.isRemoved() && c.level() == p.level() && c.joined(p) && c.act() != Act.ABSENT) out.add(c);
        return out;
    }

    /** Somebody means to use something, whether or not it will let them. */
    public static void tries(ServerPlayer p, ItemStack with) {
        if (Arena.ABOUT.isEmpty()) return;
        for (Concordancer c : near(p)) if (c.cited != null && of(with, c.cited)) c.breaks(p);
    }

    /** Whether a thing is what somebody would do that with. */
    private static boolean of(ItemStack s, Deed d) {
        if (s.isEmpty()) return false;
        return switch (d) {
            case BLADE -> s.has(DataComponents.WEAPON) && !s.has(DataComponents.BLOCKS_ATTACKS);
            case SHOT -> s.getItem() instanceof ProjectileWeaponItem;
            case GUARD -> s.has(DataComponents.BLOCKS_ATTACKS);
            case MEAL -> s.has(DataComponents.FOOD);
            default -> false;
        };
    }

    /** It worked, and its book comes out a notch. No more than one book in a second. */
    private void did(ServerPlayer p, Deed d) {
        if (!joined(p) || cited == d || act() == Act.ABSENT || act() == Act.ARRIVES || act() == Act.ENDS || tickCount - lastNotch < 20 || notches[d.ordinal()] >= NOTCHES) return;
        lastNotch = tickCount;
        notches[d.ordinal()]++;
        glance = 10;
        shows();
        Vec3 at = shelf(d.ordinal());
        level().playSound(null, at.x, at.y, at.z, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.HOSTILE, 2.4f, 0.5f + 0.15f * notches[d.ordinal()]);
    }

    /** They did it all the same, and it has come to nothing. */
    private void breaks(ServerPlayer p) {
        if (cited == null || act() == Act.READS || act() == Act.MIMES || !(level() instanceof ServerLevel level) || !Blows.fair(p)) return;
        level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 1.4f, 0.6f);
        if (!cut.add(p.getUUID())) return;
        level.sendParticles(ParticleTypes.WHITE_ASH, p.getX(), p.getY() + 1, p.getZ(), 40, 0.4, 0.7, 0.4, 0);
        p.damageCooldownTime = 0;
        Blows.hit(level, damageSources().source(CRUSH, this), p, number("cut", 2));
        for (ServerPlayer q : fighters(level)) q.sendOverlayMessage(Component.translatable("message.darktorch.concordancer.ibid"));
        // The first of them has made it so for everybody a while longer.
        if (!broken) citedFor += IBID;
        broken = true;
        greys(level);
    }

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.ABSENT || act() == Act.ARRIVES ? 0 : act() == Act.PINNED || act() == Act.REFUTED ? 1.25 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (act() == Act.ABSENT && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!(source.getEntity() instanceof ServerPlayer p)) return super.hurtServer(level, source, amount);
        Deed d = source.getDirectEntity() == p ? Deed.BLADE : source.getDirectEntity() instanceof Projectile ? Deed.SHOT : null;
        if (d != null && d == cited && act() != Act.READS && act() != Act.MIMES) {
            join(p);
            breaks(p);
            return false;
        }
        boolean took = super.hurtServer(level, source, amount);
        if (took && d != null) did(p, d);
        return took;
    }

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        did(p, Deed.GUARD);
    }

    /** A blow that comes from somewhere other than him. */
    private void blow(ServerLevel level, ServerPlayer p, Vec3 from, double hearts) {
        if (p.isBlocking() && Vec3.directionFromRotation(0, p.getYRot()).dot(from.subtract(p.position()).multiply(1, 0, 1).normalize()) > 0) {
            level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1, 1);
            blocked(level, p);
        } else hit(level, p, hearts, false);
    }

    /** Three blows at the foot of a shelf, and it goes over, away from whoever gave them. */
    private void knocks(ServerPlayer p, BlockPos at) {
        BlockPos o = at.subtract(BlockPos.containing(home));
        if (o.getY() < 0 || o.getY() > 1 || !(level() instanceof ServerLevel level) || act() == Act.ENDS) return;
        for (Case c : cases) if (c.stands && c.x == o.getX() && in(c, o.getZ())) {
            level.playSound(null, at, SoundEvents.CHISELED_BOOKSHELF_HIT, SoundSource.PLAYERS, 1.6f, 0.6f + 0.2f * c.blows);
            level.sendParticles(ParticleTypes.WHITE_ASH, at.getX() + 0.5, at.getY() + 3, at.getZ() + 0.5, 20, 0.4, 1.4, 0.8, 0);
            if (++c.blows >= 3) topples(level, c, p.getX() < home.x + c.x ? 1 : -1, false);
        }
    }

    private void topples(ServerLevel level, Case c, int way, boolean his) {
        if (!c.stands) return;
        c.stands = false;
        c.way = way;
        c.his = his;
        c.lands = tickCount + DOWN;
        BlockPos o = BlockPos.containing(home);
        for (int k = 0; k < 4; k++) for (int y = 0; y < HIGH; y++) Court.YARD.lays(level, o.offset(c.x, y, c.z > 0 ? c.z + k : c.z - k), Blocks.AIR.defaultBlockState());
        c.shown = Prop.put(level, this, "fallen", middle(c), way > 0 ? -90 : 90, 0.1, 0.1);
        level.playSound(null, home.x + c.x, home.y + 2, middle(c).z, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 2, 0.5f);
    }

    private void falling(ServerLevel level) {
        for (Case c : cases) if (c.lands == tickCount) {
            Vec3 m = middle(c);
            level.playSound(null, m.x, m.y, m.z, SoundEvents.CHISELED_BOOKSHELF_BREAK, SoundSource.HOSTILE, 3, 0.5f);
            level.playSound(null, m.x, m.y, m.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7f, 0.5f);
            level.sendParticles(ParticleTypes.POOF, m.x + c.way * 2.5, m.y + 0.3, m.z, 40, 1.4, 0.2, 1.2, 0.03);
            Zone z = Zone.lane(m.add(c.way * 0.4, 0, 0), new Vec3(m.x + c.way * 5.4, m.y, m.z), 4);
            if (c.his) for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) hit(level, p, number("fall", 6), false);
            if (!c.his && z.holds(this) && act() != Act.READS && act() != Act.MIMES && act() != Act.ENDS) {
                inks(true);
                act(Act.PINNED);
            }
        }
    }

    // ---- The six books ----

    private Vec3 shelf(int k) {
        return home.add(k * 1.9 - 4.75, 6, -COURT + 0.05);
    }

    private void shows() {
        for (int k = 0; k < tomes.length; k++) if (tomes[k] != null) tomes[k].state(k | notches[k] << 3 | (cited != null && cited.ordinal() == k ? 1 << 6 : 0));
    }

    private void books(ServerLevel level) {
        for (int k = 0; k < tomes.length; k++) if (tomes[k] == null || tomes[k].isRemoved()) {
            tomes[k] = Prop.put(level, this, "tome", shelf(k), 0, 0.1, 0.1);
            shows();
        }
    }

    /** The furthest out, if any is out far enough. He never takes a meal from anybody who needs it. */
    private @Nullable Deed ripe(ServerLevel level) {
        Deed best = null;
        for (Deed d : Deed.values()) {
            if (notch(d) < NOTCHES || d == Deed.MEAL && fighters(level).stream().anyMatch(p -> p.getHealth() <= 8)) continue;
            if (best == null) best = d;
        }
        return best;
    }

    private void reads(ServerLevel level, Deed d) {
        cited = d;
        broken = false;
        cut.clear();
        citedFor = CITED;
        entityData.set(SAYS, d.ordinal());
        shows();
        act(Act.READS);
        sound(SoundEvents.BOOK_PAGE_TURN, 2.4f, 0.8f);
    }

    /** What's cited goes grey on everybody's bar. */
    private void greys(ServerLevel level) {
        if (cited == null) return;
        for (ServerPlayer p : fighters(level)) {
            Set<net.minecraft.resources.Identifier> had = new HashSet<>();
            for (int k = 0; k <= 9; k++) {
                ItemStack s = k == 9 ? p.getOffhandItem() : p.getInventory().getItem(k);
                if (!of(s, cited) || !had.add(p.getCooldowns().getCooldownGroup(s))) continue;
                if (since % 20 == 1 || !p.getCooldowns().isOnCooldown(s)) p.getCooldowns().addCooldown(s, Math.max(1, citedFor));
            }
        }
    }

    private void cites(ServerLevel level) {
        if (cited == null || act() == Act.READS || act() == Act.MIMES) return;
        if (word == null || word.isRemoved()) word = Prop.put(level, this, "word", position(), 0, 0.1, 0.1).state(cited.ordinal());
        word.setPos(position().add(0, 4.1, 0));
        if (citedFor % 10 == 0) greys(level);
        if (cited == Deed.WING) for (ServerPlayer p : fighters(level)) if (p.isFallFlying() || p.getAbilities().flying || up(p) > 24 && aloft(p)) {
            // Folded, and they sink unhurt.
            if (p.isFallFlying()) p.stopFallFlying();
            if (p.getAbilities().flying && !p.isCreative()) {
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
            breaks(p);
        }
        if (--citedFor > 0) return;
        boolean held = !broken;
        for (int k = 0; k < notches.length; k++) notches[k] = k == cited.ordinal() ? 0 : notches[k] / 2;
        cited = null;
        entityData.set(SAYS, -1);
        if (word != null) word.discard();
        word = null;
        shows();
        if (!held) return;
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.concordancer.refuted"));
        act(Act.REFUTED);
        sound(SoundEvents.ENCHANTMENT_TABLE_USE, 2, 0.5f);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.ABSENT) return;
        BlockPos at = lectern();
        if (!level.getBlockState(at).is(Blocks.LECTERN)) {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) level.setBlock(at.offset(x, -1, z), AbyssBlocks.CHISELED_SAGESTONE.get().defaultBlockState(), 2);
            level.setBlock(at, Blocks.LECTERN.defaultBlockState(), 2);
        }
        arrives(level);
    }

    private void arrives(ServerLevel level) {
        appears(level);
        act(Act.ARRIVES);
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.concordancer.reads"));
        sound(SoundEvents.BOOK_PAGE_TURN, 3, 0.5f);
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1.5, getZ(), 120, 0.6, 1.4, 0.6, 0);
    }

    private void appears(ServerLevel level) {
        if (!isInvisible()) return;
        setInvisible(false);
        Vec3 at = home.add(0, 0, -3);
        teleportTo(at.x, at.y, at.z);
        turn(0);
        books(level);
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && act() != Act.ABSENT;
    }

    @Override
    protected boolean bars() {
        return act() != Act.ABSENT;
    }

    /** A book somebody here has written, just put on his lectern. He has read all the others. */
    private void waits(ServerLevel level) {
        setInvisible(true);
        setPos(home);
        stand();
        if (tickCount % 5 != 0) return;
        ItemStack book = level.getBlockEntity(lectern()) instanceof LecternBlockEntity l ? l.getBook() : ItemStack.EMPTY;
        boolean had = hadBook;
        hadBook = !book.isEmpty();
        if (had || !hadBook) return;
        List<ServerPlayer> near = level.players().stream().filter(p -> Blows.fair(p) && p.distanceToSqr(home) < 14 * 14).toList();
        if (near.isEmpty()) return;
        var written = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        var draft = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        boolean theirs = written != null && near.stream().anyMatch(p -> p.getGameProfile().name().equals(written.author())) || draft != null && draft.pages().stream().anyMatch(s -> !s.raw().isBlank());
        if (!theirs) {
            for (ServerPlayer p : near) p.sendOverlayMessage(Component.translatable("message.darktorch.concordancer." + (draft != null ? "blank" : "read")));
            return;
        }
        near.forEach(this::join);
        arrives(level);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears();
        restore(level);
        for (int k = 0; k < notches.length; k++) notches[k] = 0;
        for (int k = 0; k < tomes.length; k++) if (tomes[k] != null) {
            tomes[k].discard();
            tomes[k] = null;
        }
        plainShelf = plainPen = false;
        hadBook = true;
        super.alone(level);
    }

    private void clears() {
        cited = null;
        entityData.set(SAYS, -1);
        if (word != null) word.discard();
        if (glow != null) glow.discard();
        word = glow = null;
        inks(true);
    }

    private void inks(boolean all) {
        for (Ink i : List.copyOf(inks)) if (all || i.until < tickCount) {
            i.shown.discard();
            inks.remove(i);
        }
    }

    @Override
    protected void fight(ServerLevel level) {
        if (act() == Act.ABSENT) {
            waits(level);
            return;
        }
        books(level);
        falling(level);
        inks(false);
        for (Ink i : inks) for (ServerPlayer p : level.players()) if (Blows.fair(p) && i.where.holds(p)) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 15, 2, false, false));
        if (act() != Act.ARRIVES && act() != Act.ENDS) {
            cites(level);
            if (tickCount % 5 == 0) {
                ServerPlayer up = fighters(level).stream().filter(p -> aloft(p) && up(p) >= 40).findFirst().orElse(null);
                aloftFor = up == null ? 0 : aloftFor + 5;
                if (up != null && (aloftFor == 5 || aloftFor % 40 == 0)) did(up, Deed.WING);
            }
        }
        ServerPlayer p = foe(level);
        if (rest > 0) rest--;
        switch (act()) {
            case ARRIVES -> {
                stand();
                if (since % 16 == 0) sound(SoundEvents.BOOK_PAGE_TURN, 2, 0.6f + since * 0.004f);
                if (since < ARRIVE) return;
                sound(SoundEvents.BOOK_PUT, 3, 0.5f);
                rest = 30;
                act(Act.STALKS);
            }
            case STALKS -> stalks(level, p);
            case READS -> {
                stand();
                if (p != null) face(p.position(), 8);
                if (since >= READ) act(Act.MIMES);
            }
            case MIMES -> {
                stand();
                if (p != null) face(p.position(), 8);
                if (since < MIME) return;
                for (ServerPlayer q : fighters(level)) {
                    q.sendOverlayMessage(Component.translatable("message.darktorch.concordancer.cites_" + cited.name().toLowerCase(java.util.Locale.ROOT)));
                    if (q.isUsingItem() && of(q.getUseItem(), cited)) q.stopUsingItem();
                }
                sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2.4f, 0.6f + cited.ordinal() * 0.2f);
                rest = 10;
                act(Act.STALKS);
                greys(level);
            }
            case SHELF -> shelves(level);
            case SLIDE -> slides(level);
            case LEANS -> leaning(level);
            case PEN -> pen(level, p);
            case MARGIN -> margin(level, p);
            case REFUTED, PINNED -> {
                stand();
                if (since % 12 == 0) sound(SoundEvents.BOOK_PAGE_TURN, 1.4f, 1.2f);
                if (since >= STAGGER) act(Act.STALKS);
            }
            case ENDS -> stand();
            default -> {}
        }
    }

    // ---- Keeping off, and coming on ----

    private Vec3 within(Vec3 at) {
        return new Vec3(home.x + Math.clamp(at.x - home.x, -6.2, 6.2), home.y, home.z + Math.clamp(at.z - home.z, -6, 6));
    }

    private void stalks(ServerLevel level, @Nullable ServerPlayer p) {
        if (p == null) {
            stand();
            return;
        }
        double d = p.position().subtract(position()).horizontalDistance();
        boolean near = cited == Deed.BLADE && !broken;
        double wants = near ? 2.6 : cited == Deed.SHOT || cited == Deed.MEAL ? 11 : 8;
        if (glance > 0) {
            // He looks up whenever something moves up there.
            glance--;
            stand();
            turn(180, 30);
        } else {
            Vec3 off = position().subtract(p.position()).multiply(1, 0, 1);
            off = off.length() < 0.3 ? new Vec3(0, 0, -1) : off.normalize();
            Vec3 to = within(p.position().add(off.yRot(near ? 0 : 0.35f).scale(wants)));
            if (to.distanceTo(position()) > 0.8) goes(to, number("pace", 0.16), 14);
            else stand();
            face(p.position(), 14);
        }
        if (rest > 0) return;
        if (cited == null && ripe(level) instanceof Deed found) {
            reads(level, found);
            return;
        }
        picks(level, p, d);
    }

    private void picks(ServerLevel level, ServerPlayer p, double d) {
        List<Act> can = new ArrayList<>();
        int[] in = aisle(p.position());
        int weights = 0;
        boolean fall = in != null && cases.stream().anyMatch(c -> c.stands && beside(c, in[0], in[1]));
        int[] w = new int[Act.values().length];
        w[Act.SHELF.ordinal()] = cited == Deed.GUARD ? 10 : 4;
        w[Act.SLIDE.ordinal()] = !plainShelf ? 0 : cited == Deed.LEAP ? 10 : 3;
        w[Act.LEANS.ordinal()] = fall ? cited == Deed.WING ? 12 : 6 : 0;
        w[Act.PEN.ordinal()] = d < 4 ? cited == Deed.BLADE ? 10 : 6 : 0;
        w[Act.MARGIN.ordinal()] = d < 6 && plainPen ? 3 : 0;
        // He never strikes at anybody eating.
        if (eats(p) || cited == Deed.MEAL && random.nextInt(3) > 0) {
            rest = 20;
            return;
        }
        for (Act a : Act.values()) {
            if (a == last) w[a.ordinal()] = (w[a.ordinal()] + 1) / 2;
            weights += w[a.ordinal()];
        }
        int roll = random.nextInt(weights);
        for (Act a : Act.values()) if ((roll -= w[a.ordinal()]) < 0) {
            last = a;
            break;
        }
        rest = ticks("rests", 26) + random.nextInt(16);
        switch (last) {
            case SHELF, SLIDE -> calls(level, p, last == Act.SLIDE);
            case LEANS -> {
                leanX = in[0];
                leanZ = in[1];
                leans(level);
            }
            default -> act(last);
        }
    }

    // ---- What he calls down ----

    private void calls(ServerLevel level, ServerPlayer p, boolean low) {
        // Whichever stands nearest them, but not on top of them.
        called = cases.stream().filter(c -> middle(c).distanceTo(p.position()) > 3).min(Comparator.comparingDouble(c -> middle(c).distanceTo(p.position()) + (c.stands ? 0 : 20))).orElse(cases.getFirst());
        goal = p.position();
        jumped.clear();
        plainShelf = true;
        act(low ? Act.SLIDE : Act.SHELF);
        glow = Prop.put(level, this, "glow", middle(called), 0, 0.1, 0.1).state(low ? 1 : 0);
        sound(SoundEvents.NOTE_BLOCK_BIT.value(), 2, low ? 0.6f : 1.2f);
    }

    private Vec3 from() {
        return middle(called);
    }

    private boolean calling(ServerLevel level, double wide, int ticks) {
        stand();
        face(from(), 16);
        ServerPlayer p = foe(level);
        if (since < CALLS - 9 && p != null) goal = p.position();
        if (since == CALLS - 9) {
            Vec3 d = goal.subtract(from()).multiply(1, 0, 1);
            line = d.length() < 0.5 ? new Vec3(0, 0, called.z > 0 ? -1 : 1) : d.normalize();
            mark(level, Zone.lane(from(), Zone.yaw(line), 16, wide), 9 + ticks);
        }
        if (since == CALLS && glow != null) {
            glow.discard();
            glow = null;
        }
        return since >= CALLS;
    }

    private void shelves(ServerLevel level) {
        if (calling(level, 2.2, 4)) {
            int t = since - CALLS;
            if (t == 0) {
                level.playSound(null, from().x, from().y + 2, from().z, SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 3, 0.5f);
                level.playSound(null, from().x, from().y + 2, from().z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2, 0.6f);
                for (int k = 0; k < 7; k++) {
                    Vec3 at = from().add(line.yRot((float) Math.PI / 2).scale(random.nextDouble() * 1.8 - 0.9)).add(0, 1 + random.nextDouble() * 1.6, 0);
                    Prop b = Prop.put(level, this, "leaf", at, Zone.yaw(line), 0.1, 0.1);
                    b.state(k);
                    b.fly(at.add(line.scale(16)).add(0, -0.4, 0), 10 + k % 3, 0.2);
                }
            }
            Zone z = Zone.lane(from().add(line.scale(t * 1.8)), Zone.yaw(line), 2.6, 2.2);
            if (t < 9) for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) blow(level, p, from(), number("shelf", 3));
        }
        if (since >= SHELF_ENDS) act(Act.STALKS);
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.kind().equals("leaf")) what.discard();
    }

    /** Along the floor, five wide. Whoever's in the air as it goes by has leapt it. */
    private void slides(ServerLevel level) {
        if (calling(level, AISLE, SWEEP)) {
            int t = since - CALLS;
            if (t == 0) level.playSound(null, from().x, from().y, from().z, SoundEvents.SAND_FALL, SoundSource.HOSTILE, 3, 0.5f);
            if (t % 2 == 0 && t < SWEEP) for (int k = 0; k < 5; k++) {
                Vec3 at = from().add(line.scale(t)).add(line.yRot((float) Math.PI / 2).scale(k - 2)).add(0, 0.05, 0);
                Prop b = Prop.put(level, this, "leaf", at, Zone.yaw(line) + k * 40, 0.1, 0.1);
                b.state(8 | k);
                b.fly(at.add(line.scale(3)), 6, 0);
            }
            Zone z = Zone.lane(from().add(line.scale(t - 0.6)), Zone.yaw(line), 1.6, AISLE).tall(0.5, 3);
            if (t < SWEEP) for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) {
                if (p.getY() > home.y + 0.45) {
                    if (jumped.add(p.getUUID())) did(p, Deed.LEAP);
                } else if (!jumped.contains(p.getUUID())) blow(level, p, from(), number("slide", 2));
            }
        }
        if (since >= CALLS + SWEEP + 8) act(Act.STALKS);
    }

    // ---- A shelf over on somebody ----

    /** Whether it's in a row on one side or the other of an aisle. */
    private static boolean beside(Case c, int side, int end) {
        return (c.x == 0 || c.x == side * 6) && c.z > 0 == end > 0;
    }

    private void leans(ServerLevel level) {
        List<Case> can = cases.stream().filter(c -> c.stands && beside(c, leanX, leanZ)).toList();
        if (can.isEmpty()) {
            act(Act.STALKS);
            return;
        }
        int row = can.stream().min(Comparator.comparingDouble(c -> Math.abs(home.x + c.x - getX()))).orElseThrow().x;
        leanWay = row == 0 ? leanX : -leanX;
        // At the end of the row, on the side away from where it's going.
        goal = home.add(row - leanWay * 0.2, 0, leanZ * 6.6);
        called = can.stream().filter(c -> c.x == row).min(Comparator.comparingInt(c -> Math.abs(c.z))).orElseThrow();
        act(Act.LEANS);
        since = -60;
    }

    /** He goes there first, and what's counted is from when he has his shoulder to it. */
    private void leaning(ServerLevel level) {
        if (since < 0) {
            if (since == -1 || goes(goal, number("pace", 0.16) * 1.8, 20)) act(Act.LEANS);
            return;
        }
        stand();
        turn(leanWay > 0 ? -90 : 90, 20);
        List<Case> row = cases.stream().filter(c -> c.x == called.x && c.z > 0 == called.z > 0 && (c.stands || c.his && c.lands >= tickCount)).sorted(Comparator.comparingInt(c -> Math.abs(c.z))).toList();
        if (since == 1) {
            for (Case c : row) mark(level, Zone.lane(middle(c).add(leanWay * 0.4, 0, 0), new Vec3(middle(c).x + leanWay * 5.4, home.y, middle(c).z), 4), LEAN + (Math.abs(c.z) > 9 ? 8 : 0));
            again();
        }
        if (since % 9 == 1 && since < LEAN) sound(SoundEvents.WOODEN_DOOR_OPEN, 2.4f, 0.5f);
        for (Case c : row) if (since == LEAN - DOWN + (Math.abs(c.z) > 9 ? 8 : 0)) topples(level, c, leanWay, true);
        if (since >= LEAN_ENDS) act(Act.STALKS);
    }

    // ---- The pen ----

    private void pen(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        plainPen = true;
        if (since < THRUST - 6 && p != null) face(p.position(), 16);
        Zone z = Zone.lane(position(), getYRot(), 3.6, 1.3);
        if (since == THRUST - 6) mark(level, z, 6);
        if (since == 1) sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6f, 1.6f);
        if (since == THRUST) {
            sound(SoundEvents.PLAYER_ATTACK_STRONG, 2, 0.7f);
            strike(level, z, number("pen", 3), true, 0.5, 0.2);
        }
        if (since >= PEN_ENDS) act(Act.STALKS);
    }

    private void margin(ServerLevel level, @Nullable ServerPlayer p) {
        stand();
        if (since < LINE - 8 && p != null) face(p.position(), 16);
        if (since == LINE) {
            // Across their way, and not along it.
            Vec3 at = position().add(way().scale(3)), side = way().yRot((float) Math.PI / 2);
            Vec3 a = at.add(side.scale(-2.5));
            inks.add(new Ink(Zone.lane(a, at.add(side.scale(2.5)), 1.2).tall(0.5, 0.8), tickCount + ticks("ink", 80), Prop.put(level, this, "ink", at, Zone.yaw(side), 0.1, 0.1)));
            sound(SoundEvents.INK_SAC_USE, 2.4f, 0.6f);
        }
        if (since >= LINE_ENDS) act(Act.STALKS);
    }

    // ---- The last page ----

    @Override
    protected int dying() {
        return END;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        clears();
        act(Act.ENDS);
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.concordancer.blank_page"));
        sound(SoundEvents.CANDLE_EXTINGUISH, 3, 0.5f);
    }

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        spills(level, "chokmah_stacks", position().add(0, 0.6, 0), 2);
        // The Reading-Glass, one win in four for each who fought (round c section 4; balance/relics/29).
        for (ServerPlayer p : fighters(level))
            if (Chance.wins(p, "reading_glass", GLASS_ONE_IN)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, getX(), getY() + 0.6, getZ(), new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.READING_GLASS.get()), 0, 0.2, 0));
    }

    public static final int GLASS_ONE_IN = 4;

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && reason == RemovalReason.KILLED && home != null) restore(level);
        super.remove(reason);
    }

}
