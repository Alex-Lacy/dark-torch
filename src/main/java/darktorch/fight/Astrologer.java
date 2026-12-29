package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Astrologer (chokmah-fights.md section 1). He draws figures in a sky he hung himself, and they fall. Once one has fallen its stars hang low
 * for a while, and one of them can be put out for good. He's blind, and only finds that out when he reaches for it. Near the end they come
 * loose; and when he dies, what was in him gets up (see {@link DistantProxy}) and he's left lying there until it takes him too.
 */
public class Astrologer extends Fight<Astrologer.Act> {
    public enum Act { STANDS, WAKES, RESTS, TURNS, DRAWS, LOST, RODS, HANDS, SOUNDS, LOOSENS, PULLS, JOINS, SIGNS, FEELS, FALLS, LIES }

    /** Its figures, and which of his eighteen stars are in each. */
    public enum Figure {
        BELT(0, 3), BEAR(3, 4), CHAMBERS(7, 4), SEVEN(11, 7);

        final int first, many;

        Figure(int first, int many) {
            this.first = first;
            this.many = many;
        }

        int draws() {
            return many * 10 + (this == CHAMBERS ? 10 : 0);
        }
    }

    public static final int STARS = 18, WAKE = 70, GRIND = 30, TURN = 46, HANG = 16, LOSS = 80, ROD = 16, HAND = 20, SOUND = 40, LOOSEN = 60, PULL = 24, JOIN = 46, FEEL = 24, FOLDS = 60, FALL = 90, SONS = 14;
    static final double WIDE = 16.5;

    /** Lit, hanging low, out, being drawn, or lying where it fell. */
    static final int LIT = 0, LOW = 1, OUT = 2, DRAWN = 3, FELL = 4;

    private static final double[][] SKY = {
            {180, 11}, {0, 0}, {0, 11},
            {60, 8.5}, {92, 9}, {116, 9.5}, {138, 9.5},
            {166.4, 12.6}, {233.6, 12.6}, {259, 4.4}, {141, 4.4},
            {285, 6}, {270, 8.4}, {286, 11.2}, {299, 9.6}, {304, 6.8}, {314, 9}, {293, 8.3}};

    private static final EntityDataAccessor<Integer> SEEN = SynchedEntityData.defineId(Astrologer.class, EntityDataSerializers.INT), WAY = SynchedEntityData.defineId(Astrologer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> TAKEN = SynchedEntityData.defineId(Astrologer.class, EntityDataSerializers.FLOAT);

    private record Drop(Zone where, double hearts, int at, String what, boolean feet) {}

    private record Wall(Vec3 from, Vec3 to, Prop shown) {}

    private final Prop[] stars = new Prop[STARS];
    private final boolean[] dead = new boolean[STARS], isLow = new boolean[STARS];
    private final double[] angle = new double[STARS], out = new double[STARS], height = new double[STARS], drift = new double[STARS];
    private final int[] hurt = new int[STARS];
    private final List<Drop> drops = new ArrayList<>();
    private final List<Prop> fallen = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();
    private final Map<UUID, Integer> wears = new HashMap<>(), near = new HashMap<>(), touched = new HashMap<>();
    private final Map<UUID, Prop> brows = new HashMap<>();
    private final Set<Figure> found = new HashSet<>(), known = new HashSet<>();
    private final Prop[] houses = new Prop[12];
    private @Nullable Prop cup, studs;
    private @Nullable DistantProxy heir;
    private Figure figure = Figure.BELT, last = Figure.SEVEN;
    private int lowUntil, wallsUntil, empty, watched, rodRest, handRest, sameTwice, beltSwings = -1, pulled = -1, stuckAt;
    private double sky, turnBy, wide, before = 1, beltAt;
    private boolean sword, shuts, thenSeven, raked, swung, casts;
    private int[] joins = {};
    private Vec3 aim = Vec3.ZERO, struckFrom = Vec3.ZERO;
    private @Nullable UUID on;

    public Astrologer(EntityType<? extends Astrologer> type, Level level) {
        super(type, level, "astrologer", Act.class, BossEvent.BossBarColor.BLUE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SEEN, 0).define(WAY, 0).define(TAKEN, 0f);
    }

    @Override
    protected String song() {
        return "astrologer";
    }

    @Override
    protected int music() {
        return act() == Act.STANDS || act() == Act.LOOSENS || act() == Act.FALLS || act() == Act.LIES ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected boolean barred() {
        return act() != Act.LIES;
    }

    @Override
    protected float shown() {
        return act() == Act.FALLS ? 0 : left();
    }

    @Override
    protected int colour() {
        return 0xBFD4FF;
    }

    @Override
    protected double burst() {
        return number("burst", 0.05);
    }

    /** How many of his stars are out: everybody in the hall sees a block less for each. */
    public int dark() {
        return entityData.get(SEEN);
    }

    /** What he's drawing, for whoever draws him. */
    public Figure draws() {
        return Figure.values()[entityData.get(WAY) & 3];
    }

    /** Whether it's the sort of Belt that swings. */
    public boolean swings() {
        return (entityData.get(WAY) & 4) != 0;
    }

    /** How much of him what came out of him has taken, from 0 to 1. */
    public float taken() {
        return entityData.get(TAKEN);
    }

    public @Nullable DistantProxy heir() {
        return heir;
    }

    public boolean lit() {
        return act() != Act.STANDS;
    }

    // ---- The hall ----

    private static final class Hall {
        static final Arena ALL = hall();
    }

    private static Block of(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name));
    }

    static double dome(double r) {
        return 5 + 11 * Math.sqrt(Math.max(0, 1 - r * r / 289));
    }

    private static Arena hall() {
        Arena a = new Arena();
        Block brick = of("sagestone_bricks"), polished = of("polished_sagestone"), plain = of("sagestone"), starry = of("starry_sagestone"), carved = of("chiseled_sagestone"), ring = of("armillary_ring"), pillar = of("sagestone_pillar");
        for (int x = -19; x <= 19; x++) for (int z = -19; z <= 19; z++) {
            double r = Math.hypot(x, z), g = Math.floorMod((long) Math.toDegrees(Math.atan2(z, x)), 360);
            if (r > 18.4) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            // Twelve houses, like the face of a clock.
            double off = Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 15 - 30 * Math.floor((Math.toDegrees(Math.atan2(z, x)) + 360) % 360 / 30))), edge = r * Math.sin(Math.toRadians(Math.min(off, Math.abs(15 - off))));
            boolean line = Math.abs(r - 4) < 0.5 || Math.abs(r - 13.5) < 0.5 || r > 4 && r < 13.5 && Math.abs(15 - off) * r * Math.PI / 180 < 0.55;
            for (int y = -4; y < 0; y++) a.set(x, y, z, y == -1 ? r > WIDE ? brick : line ? polished : r < 4 ? h < 25 ? starry : plain : h < 4 ? starry : of("scorched_sagestone") : brick);
            boolean chest = x >= -3 && x <= 3 && z >= -10 && z <= -9;
            for (int y = 0; y <= 26; y++) {
                if (chest && y < 3) continue;
                double e = r * r / 289 + (y > 5 ? (y - 5) * (y - 5) / 121.0 : 0);
                if (y <= 5 ? r <= WIDE : e < 1) {
                    a.set(x, y, z, Blocks.AIR);
                    continue;
                }
                if (y > 5 && e > 1.22) {
                    if (r < 14) a.set(x, y, z, Blocks.AIR);
                    continue;
                }
                // Cracked from one side to the other, so there's a real sky behind his.
                boolean crack = y > 7 && Math.abs(x + z * 0.4 + Math.sin(z * 0.9) * 1.3) < 0.9;
                boolean post = y <= 5 && g % 30 < 5;
                a.set(x, y, z, crack ? Blocks.AIR : y > 6 ? h % 11 == 0 ? Blocks.COPPER_BLOCK.waxed().weathered() : Blocks.CUT_COPPER.waxed().weathered() : post ? pillar : y == 6 || y == 0 ? carved : brick);
            }
            if (z > 14 && Math.abs(x) < 2) for (int y = 0; y < 4; y++) a.set(x, y, z, Blocks.AIR);
        }
        // The broken armillary: three arcs of it, up round the wall. They can be climbed.
        double[][] arcs = {{120, 235, 9}, {265, 395, 12}, {20, 85, 0}};
        arcs[2] = new double[] {-20, 95, 15};
        for (int k = 0; k < 3; k++) for (int i = 0; i <= 200; i++) {
            double t = i / 200.0, g = Math.toRadians(arcs[k][0] + (arcs[k][1] - arcs[k][0]) * t), r = 14.4 - (k == 1 ? 2 : k == 2 ? 6 : 4) * t;
            int y = (int) Math.floor(arcs[k][2] * t);
            if (y > dome(r) - 4) break;
            for (double in = 0; in < 2.2; in += 0.7) {
                int x = (int) Math.round(Math.cos(g) * (r - in)), z = (int) Math.round(Math.sin(g) * (r - in));
                if (Math.abs(x) < 3 && z > 10 && y < 5) continue;
                a.set(x, y, z, ring);
            }
        }
        // The great lens, out through the wall behind him.
        for (int i = 0; i <= 14; i++) for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (Math.abs(dx) + Math.abs(dy) < 2 || i == 0) a.set(dx, 5 + i / 2 + dy, -12 - i / 2, i % 6 == 0 ? Blocks.GOLD_BLOCK : Blocks.COPPER_BLOCK.waxed().unaffected());
        a.set(0, 5, -11, of("star_glass"));
        a.set(0, 3, -12, pillar);
        for (int y = 0; y < 4; y++) a.set(0, y, -12, pillar);
        return a;
    }

    @Override
    public Arena arena() {
        return Hall.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 19 && off.y > -4 && off.y < 20;
    }

    private boolean in(Player p) {
        Vec3 off = p.position().subtract(home);
        return off.horizontalDistance() < 18 && off.y > -1.5 && off.y < 17;
    }

    // ---- His sky ----

    private static int figureOf(int star) {
        return star < 3 ? 0 : star < 7 ? 1 : star < 11 ? 2 : 3;
    }

    private int left(Figure f) {
        int n = 0;
        for (int i = f.first; i < f.first + f.many; i++) if (!dead[i]) n++;
        return n;
    }

    public int litStars() {
        return (int) IntStream.range(0, STARS).filter(i -> !dead[i]).count();
    }

    public Prop star(int i) {
        return stars[i];
    }

    /** Where on the floor a star's stud is. */
    private Vec3 stud(int i) {
        double g = Math.toRadians(angle[i] + (form() == 0 ? sky : 0));
        return home.add(Math.cos(g) * out[i], 0, Math.sin(g) * out[i]);
    }

    private static final double UP = 1.9;

    private void hangs(ServerLevel level) {
        if (act() == Act.LIES) return;
        for (int i = 0; i < STARS; i++) {
            if (stars[i] == null) {
                angle[i] = SKY[i][0];
                out[i] = SKY[i][1];
                height[i] = dome(out[i]) - UP;
                drift[i] = (i % 2 == 0 ? 1 : -1) * (0.18 + 0.05 * (i * 7 % 5));
                stars[i] = Prop.put(level, this, "star", stud(i).add(0, height[i], 0), 0, 0.9, 0.9);
            }
            if (form() == 1 && !dead[i] && !isLow[i] && act() != Act.LOOSENS && act() != Act.FALLS) {
                // They go where they like now, all of them slowly and none of them together.
                angle[i] += drift[i] * 6 / Math.max(4, out[i]);
                out[i] = Mth.clamp(out[i] + Math.sin(tickCount * 0.011 + i * 2.1) * 0.03, 1, 13.5);
            }
            double to = isLow[i] ? form() == 0 ? 4 : 0.5 : dome(out[i]) - UP;
            height[i] = Mth.approach((float) height[i], (float) to, isLow[i] ? form() == 0 ? 0.6f : 1.4f : 0.5f);
            Vec3 at = stud(i).add(0, height[i], 0);
            stars[i].setPos(at);
            boolean drawn = drawing(i);
            int state = (dead[i] ? OUT : isLow[i] ? form() == 0 ? LOW : FELL : drawn ? DRAWN : LIT) | (int) Math.round(height[i] * 4) << 3;
            if (!lit()) state = OUT | (int) Math.round(height[i] * 4) << 3;
            if (stars[i].state() != state) stars[i].state(state);
        }
        if (IntStream.range(0, STARS).anyMatch(i -> isLow[i]) && tickCount >= lowUntil) rises();
        entityData.set(SEEN, STARS - litStars());
    }

    private void rises() {
        Arrays.fill(isLow, false);
        pulled = -1;
    }

    /** Whether he's got as far as this one. */
    private boolean drawing(int i) {
        if (act() == Act.DRAWS) return i >= figure.first && i < figure.first + Math.min(figure.many, since / 10 + 1);
        if (act() == Act.JOINS) for (int k = 0; k < joins.length; k++) if (joins[k] == i && since > 10 * k) return true;
        return act() == Act.PULLS && i == pulled;
    }

    private void lines() {
        for (int i = 0; i < STARS; i++) {
            Entity to = null;
            if (act() == Act.DRAWS && !dead[i] && drawing(i)) {
                for (int k = i + 1; k < figure.first + figure.many && to == null; k++) if (!dead[k] && drawing(k)) to = stars[k];
                if (to == null && figure == Figure.CHAMBERS && since > 40 && i == last(figure)) to = stars[first(figure)];
            }
            if (act() == Act.JOINS && since > 10) for (int k = 0; k + 1 < joins.length; k++) if (joins[k] == i && drawing(joins[k + 1])) to = stars[joins[k + 1]];
            if (act() == Act.SIGNS && on != null && level().getPlayerByUUID(on) != null) for (int k : joins) if (k == i) to = brows.get(on);
            if (stars[i].tied() != to) stars[i].ties(to);
        }
    }

    private int first(Figure f) {
        for (int i = f.first; i < f.first + f.many; i++) if (!dead[i]) return i;
        return f.first;
    }

    private int last(Figure f) {
        for (int i = f.first + f.many - 1; i >= f.first; i--) if (!dead[i]) return i;
        return f.first;
    }

    /** One goes out, and it's out for good. The moment it does, the rest go back up. */
    private void puts(ServerLevel level, int i) {
        if (dead[i] || !isLow[i] || litStars() <= 1) return;
        dead[i] = true;
        Vec3 at = stars[i].position();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2, 0.7f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1, 1.4f);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.4, at.z, 16, 0.3, 0.3, 0.3, 0.02);
        rises();
    }

    private int which(Prop what) {
        for (int i = 0; i < STARS; i++) if (stars[i] == what) return i;
        return -1;
    }

    /** A shot that's hit a star is gone; but a trident falls from it, to be picked up again. */
    public static void spent(ServerLevel level, Projectile p) {
        if (p instanceof net.minecraft.world.entity.projectile.arrow.ThrownTrident t && t.pickup == net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.ALLOWED)
            level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, t.getX(), t.getY(), t.getZ(), t.getPickupItemStackOrigin().copy()));
        p.discard();
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        int i = which(what);
        if (i < 0 || dead[i]) return false;
        if (!isLow[i]) {
            // Up there it burns whatever's shot at it.
            if (source.getDirectEntity() instanceof Projectile p) {
                level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY(), p.getZ(), 8, 0.1, 0.1, 0.1, 0.02);
                spent(level, p);
                return true;
            }
            return false;
        }
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p)) return false;
        hurt[i] += Math.max(1, Math.round(damage));
        level.playSound(null, what.blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 2, 0.8f);
        level.sendParticles(ParticleTypes.CRIT, what.getX(), what.getY() + 0.4, what.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
        if (source.getDirectEntity() instanceof Projectile a) spent(level, a);
        if (hurt[i] >= number("star", 20)) puts(level, i);
        return true;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        ItemStack in = by.getItemInHand(InteractionHand.MAIN_HAND);
        int i = which(what);
        if (i >= 0 && isLow[i] && in.is(Items.WATER_BUCKET)) {
            if (!by.hasInfiniteMaterials()) by.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            puts(level, i);
        } else if (what == cup && act() == Act.STANDS) lights(level, by, in);
        return true;
    }

    /** Anything with a real fire in it will do for the cup. */
    private void lights(ServerLevel level, ServerPlayer by, ItemStack in) {
        if (!fire(by, in)) {
            by.sendSystemMessage(Component.translatable("message.darktorch.astrologer.cup"), true);
            return;
        }
        cup.state(1);
        level.playSound(null, cup.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 2, 0.8f);
        join(by);
        begins(level);
    }

    /** Uses up whatever fire they have in their hand, if it's one that would do. */
    static boolean fire(ServerPlayer by, ItemStack in) {
        boolean free = by.hasInfiniteMaterials();
        if (in.is(Items.LAVA_BUCKET)) {
            if (!free) by.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        } else if (in.is(Items.FIRE_CHARGE)) in.consume(1, by);
        else if (in.is(Items.FLINT_AND_STEEL)) in.hurtAndBreak(1, by, InteractionHand.MAIN_HAND);
        else if (in.is(Relics.CAUGHT_STAR.get()) && in.getOrDefault(Relics.CHARGES, 0) > 0) in.set(Relics.CHARGES, in.getOrDefault(Relics.CHARGES, 0) - (free ? 0 : 1));
        else return false;
        return true;
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.STANDS) return;
        if (cup != null) cup.state(1);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && in(p)) join(p);
        act(Act.WAKES);
    }

    // ---- Each tick ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean out = source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!out && (act() == Act.STANDS || act() == Act.WAKES || act() == Act.LOOSENS || act() == Act.FALLS || act() == Act.LIES)) return false;
        // The doorway burns whatever's shot in through it.
        if (!out && source.getEntity() instanceof ServerPlayer p && !in(p)) return false;
        boolean took = super.hurtServer(level, source, amount);
        if (took && source.getEntity() instanceof ServerPlayer p) {
            struckFrom = p.position();
            stuckAt = tickCount;
        }
        return took;
    }

    @Override
    protected float floor() {
        return form() == 0 ? (float) number("loose_at", 0.25) : 0.002f;
    }

    /** There's nothing left of him to hit, and what's come out of him stands where he is. */
    @Override
    public boolean isPickable() {
        return super.isPickable() && act() != Act.LIES;
    }

    @Override
    protected void fight(ServerLevel level) {
        if (act() == Act.LIES) {
            lies(level);
            return;
        }
        setPos(home);
        setDeltaMovement(Vec3.ZERO);
        if (cup == null) cup = Prop.put(level, this, "cup", home.add(4.5, 0, 12), 0, 0.9, 1.3);
        hangs(level);
        lines();
        if (act() == Act.STANDS) {
            turn(180);
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && in(p)) join(p);
        chart(level);
        leans(level);
        comesDown(level);
        walls(level);
        brows(level);
        douses(level);
        if (tickCount % 160 == 0) {
            shuts = before - left() > 0.05;
            before = left();
        }
        if (form() == 0 && (left() <= floor() + 0.002f || gone() >= 3) && (act() == Act.RESTS || act() == Act.TURNS || act() == Act.LOST)) {
            clears(false);
            act(Act.LOOSENS);
            return;
        }
        if (form() == 1 && left() <= 0.003f && act() != Act.FALLS) {
            clears(false);
            act(Act.FALLS);
            return;
        }
        ServerPlayer p = whom(level);
        switch (act()) {
            case STANDS -> {}
            case WAKES -> {
                if (cup != null) face(cup.position(), 6);
                if (since == 30) sound(SoundEvents.FIRECHARGE_USE, 2, 0.6f);
                if (since > 30 && since % 4 == 0) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 3, 0.6f + (since - 30) * 0.02f);
                if (since >= WAKE) rests(20);
            }
            case RESTS -> next(level, p);
            case TURNS -> turns(level);
            case DRAWS -> draw(level);
            case LOST -> {
                if (since == 1) sound(SoundEvents.WARDEN_AMBIENT, 1, 1.6f);
                if (since >= LOSS) rests(20);
            }
            case RODS -> {
                if (since < ROD - 4) face(aim, 12);
                if (since == 1) mark(level, Zone.fan(position(), Zone.yaw(aim.subtract(position())), 4.5, 55), ROD);
                if (since == ROD) {
                    strike(level, Zone.fan(position(), Zone.yaw(aim.subtract(position())), 4.5, 55), number("rod", 3), true, 0.9, 0.3);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.7f);
                }
                if (since >= ROD + 16) rests(24);
            }
            case HANDS -> hands(level);
            case SOUNDS -> {
                if (since % 13 == 5) sound(SoundEvents.NOTE_BLOCK_HAT.value(), 2, 0.6f);
                if (since < SOUND) return;
                casts(Figure.BELT, random.nextInt(180) - 90);
                sword = true;
            }
            case LOOSENS -> loosens(level);
            case PULLS -> pulls(level);
            case JOINS -> joins(level);
            case SIGNS -> signs(level);
            case FEELS -> {
                if (since == 1) {
                    Vec3 to = p == null ? way() : p.position().subtract(position());
                    turn(Zone.yaw(to));
                    mark(level, Zone.fan(position(), getYRot(), 8, 90), FEEL);
                }
                if (since == FEEL) {
                    for (ServerPlayer q : strike(level, Zone.fan(position(), getYRot(), 8, 90).tall(0.5, 0.9), number("feels", 3), false, 0.6, 0.3)) wears(level, q);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5f);
                }
                if (since >= FEEL + 24) rests(40);
            }
            case FALLS -> falls(level);
            case LIES -> {}
        }
    }

    private int gone() {
        return (int) Arrays.stream(Figure.values()).filter(f -> left(f) <= 1).count();
    }

    private void rests(int ticks) {
        watched = tickCount + ticks;
        act(Act.RESTS);
    }

    // ---- The chart: all he knows of anybody ----

    private static int house(Vec3 off) {
        return (int) Math.floor((Math.toDegrees(Math.atan2(off.z, off.x)) + 360) % 360 / 30);
    }

    private boolean charted(ServerPlayer p) {
        Vec3 off = p.position().subtract(home);
        return in(p) && (off.y < 2.2 || wears.containsKey(p.getUUID()));
    }

    private void chart(ServerLevel level) {
        boolean[] lit = new boolean[12];
        boolean any = false;
        for (ServerPlayer p : fighters(level)) if (charted(p)) {
            any = true;
            Vec3 off = p.position().subtract(home);
            if (off.horizontalDistance() > 4) lit[house(off)] = true;
        }
        for (ServerPlayer q : fighters(level)) {
            double d = q.distanceTo(this);
            int n = d < 3.4 ? near.merge(q.getUUID(), 1, Integer::sum) : 0;
            if (d >= 3.4) near.remove(q.getUUID());
            if (n > 0 && eats(q)) near.put(q.getUUID(), 60);
        }
        empty = any ? 0 : empty + 1;
        for (int k = 0; k < 12; k++) {
            if (houses[k] == null) houses[k] = Prop.put(level, this, "house", home.add(0, 0.02, 0), k * 30 + 15, 0.02, 0.02);
            if (houses[k].state() != (lit[k] ? 1 : 0)) houses[k].state(lit[k] ? 1 : 0);
        }
    }

    /** Whoever's in the house with the most in it. */
    private @Nullable ServerPlayer whom(ServerLevel level) {
        List<ServerPlayer> on = fighters(level).stream().filter(this::charted).toList();
        int[] many = new int[12];
        for (ServerPlayer p : on) many[house(p.position().subtract(home))]++;
        return on.stream().max(Comparator.comparingInt(p -> many[house(p.position().subtract(home))])).orElse(null);
    }

    // ---- What he does next ----

    private void next(ServerLevel level, @Nullable ServerPlayer p) {
        if (tickCount < watched) return;
        if (tickCount - stuckAt < 30 && struckFrom.distanceTo(position()) < 5.5 && tickCount > rodRest) {
            rodRest = tickCount + 110;
            aim = struckFrom;
            act(Act.RODS);
            return;
        }
        if (tickCount > handRest) for (ServerPlayer q : fighters(level)) if (near.getOrDefault(q.getUUID(), 0) >= 60 && !wears.containsKey(q.getUUID())) {
            on = q.getUUID();
            handRest = tickCount + 260;
            act(Act.HANDS);
            return;
        }
        if (form() == 1) {
            loose(level, p);
            return;
        }
        if (p == null) {
            if (empty > 60) act(Act.SOUNDS);
            return;
        }
        if (shuts && left(Figure.CHAMBERS) > 1 && !low(Figure.CHAMBERS) && walls.isEmpty()) {
            // He draws them round himself, wherever they hang.
            shuts = false;
            figure = Figure.CHAMBERS;
            thenSeven = p.distanceTo(this) < 5.5 && left(Figure.SEVEN) > 1;
            casts = true;
            wide = 1;
            says();
            act(Act.DRAWS);
            return;
        }
        Vec3 off = p.position().subtract(home);
        double far = off.horizontalDistance();
        Figure best = null;
        double most = 0;
        for (Figure f : Figure.values()) {
            if (left(f) <= 1 || low(f) || f == Figure.CHAMBERS && !walls.isEmpty() || f == last && sameTwice >= 1) continue;
            Double by = turnFor(f, p);
            if (by == null) continue;
            double w = f == Figure.BEAR || f == Figure.CHAMBERS ? far > 8 ? 4 : 1 : far > 8 ? 1.5 : 4;
            if (left(f) < f.many && !found.contains(f)) w += 5;
            w *= 0.4 + random.nextDouble();
            if (w > most) {
                most = w;
                best = f;
            }
        }
        if (best == null) {
            // Nothing will reach. He brings the rest of the sky round.
            figure = last;
            turnBy = random.nextBoolean() ? 80 : -80;
            casts = false;
            act(Act.TURNS);
            return;
        }
        boolean seen = known.contains(best);
        casts(best, turnFor(best, p));
        sword = best == Figure.BELT && seen && random.nextBoolean();
        says();
    }

    private boolean low(Figure f) {
        for (int i = f.first; i < f.first + f.many; i++) if (isLow[i]) return true;
        return false;
    }

    private void casts(Figure f, double by) {
        figure = f;
        sword = false;
        wide = 0;
        thenSeven = false;
        turnBy = by;
        casts = true;
        sameTwice = f == last ? sameTwice + 1 : 0;
        last = f;
        says();
        act(Math.abs(by) < 4 ? Act.DRAWS : Act.TURNS);
    }

    private void says() {
        entityData.set(WAY, figure.ordinal() | (sword ? 4 : 0));
    }

    /** How far round the sky has to go for a lit part of it to hang over the house they're in, or null if that's more than a quarter turn. */
    private @Nullable Double turnFor(Figure f, ServerPlayer p) {
        Vec3 off = p.position().subtract(home);
        double to = wears.containsKey(p.getUUID()) ? Math.toDegrees(Math.atan2(off.z, off.x)) : house(off) * 30 + 15;
        List<Double> at = new ArrayList<>();
        switch (f) {
            case BELT -> {
                if (!dead[0]) at.add(180.0);
                if (!dead[2]) at.add(0.0);
            }
            case BEAR -> {
                for (int i = 3; i < 7; i++) if (!dead[i]) at.add(SKY[i][0]);
            }
            case CHAMBERS -> at.add(200.0);
            case SEVEN -> at.add(290.0);
        }
        Double best = null;
        for (double g : at) {
            double by = Mth.wrapDegrees(to - g - sky);
            if (Math.abs(by) <= 90 && (best == null || Math.abs(by) < Math.abs(best))) best = by;
        }
        return best;
    }

    // ---- Turning the sky ----

    private void turns(ServerLevel level) {
        if (since == 1) {
            raked = false;
            again();
        }
        if (since < GRIND && since % 6 == 1) sound(SoundEvents.GRINDSTONE_USE, 2.5f, 0.4f);
        if (since > GRIND && since <= TURN) {
            sky += turnBy / (TURN - GRIND);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && in(p) && p.getY() > home.y + 3 && !p.onClimbable() && hit(level, p, number("rakes", 2), false)) {
                Blows.push(p, home.subtract(p.position()), 0.7, -0.4);
                if (p.isFallFlying()) p.stopFallFlying();
            }
        }
        if (since == TURN) {
            sound(SoundEvents.ANVIL_LAND, 2, 0.6f);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, home.x, home.y + 13, home.z, 60, 6, 1.5, 6, 0.3);
        }
        if (since < TURN + 4) return;
        if (casts) act(Act.DRAWS);
        else rests(10);
    }

    // ---- Drawing, and what falls ----

    private static final float[] TUNE = {0.9f, 0.9f, 1.07f, 1.35f, 1.35f, 1.2f, 1.07f};

    private void draw(ServerLevel level) {
        int k = (since - 1) / 10, n = figure.draws();
        if (since == 1) again();
        if ((since - 1) % 10 == 0 && k < figure.many) {
            int i = figure.first + k;
            if (dead[i]) {
                sound(SoundEvents.WOOL_BREAK, 1.5f, 0.6f);
                if (found.add(figure)) {
                    act(Act.LOST);
                    return;
                }
            } else {
                sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 3, TUNE[k]);
                sound(SoundEvents.AMETHYST_BLOCK_CHIME, 3, TUNE[k] * 0.7f);
            }
        }
        if (since == n) {
            sound(SoundEvents.BEACON_POWER_SELECT, 3, 1.4f);
            drops();
            for (Drop d : drops) mark(level, d.where, d.at - tickCount);
            if (figure == Figure.CHAMBERS) for (Vec3[] w : sides()) mark(level, Zone.lane(w[0], w[1], 1.4), HANG);
        }
        if (since < n + HANG) return;
        known.add(figure);
        if (figure == Figure.CHAMBERS) raises(level);
        int first = figure.first;
        for (int i = first; i < first + figure.many; i++) if (!dead[i]) {
            isLow[i] = true;
            hurt[i] = 0;
        }
        lowUntil = tickCount + ticks("low", 120);
        if (figure == Figure.BELT && sword) {
            beltSwings = tickCount;
            beltAt = SKY[2][0] + sky;
            swung = random.nextBoolean();
        }
        if (thenSeven) {
            thenSeven = false;
            rises();
            figure = Figure.SEVEN;
            wide = 1;
            says();
            act(Act.DRAWS);
            return;
        }
        rests(figure == Figure.BEAR ? 80 : ticks("rest", 46));
    }

    private void drops() {
        int at = tickCount + HANG;
        switch (figure) {
            case BELT -> {
                for (int i = 0; i < 3; i++) if (!dead[i]) {
                    double g = Math.toRadians(SKY[2][0] + sky);
                    Vec3 way = new Vec3(Math.cos(g), 0, Math.sin(g)), mid = home.add(way.scale((i - 1) * 11));
                    drops.add(new Drop(Zone.lane(mid.subtract(way.scale(5.5)), mid.add(way.scale(5.5)), 3), number("belt", 4), at, "bar", false));
                }
            }
            case BEAR -> {
                boolean led = !dead[3];
                if (led) drops.add(new Drop(Zone.disc(stud(3), 3.5), number("bear", 3.5), at, "fall", false));
                for (int i = 4; i < 7; i++) if (!dead[i]) drops.add(new Drop(Zone.disc(stud(i), 2), number("son", 1.5), at + (led ? (i - 3) * SONS : 0), "fall", false));
            }
            case CHAMBERS -> {}
            case SEVEN -> {
                Vec3 mid = wide > 0 ? home : middle(11, 18, 290, 8.5);
                int lit = left(Figure.SEVEN);
                double hearts = number("seven", 7) - (7 - lit);
                // Seven wedges of it, and one open for each that's out.
                if (lit == 7) drops.add(new Drop(Zone.disc(mid, 5.5), hearts, at, "fall", true));
                else for (int i = 0; i < 7; i++) if (!dead[11 + i]) drops.add(new Drop(Zone.fan(mid, (float) (i * 360 / 7.0 + sky), 5.5, 180 / 7.0), hearts, at, "wedge", true));
            }
        }
    }

    private Vec3 middle(int from, int to, double g, double r) {
        double a = Math.toRadians(g + sky);
        return home.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private void comesDown(ServerLevel level) {
        fallen.removeIf(p -> {
            if (tickCount < p.until) return false;
            p.discard();
            return true;
        });
        Set<Integer> now = new HashSet<>();
        for (Drop d : List.copyOf(drops)) {
            // It's seen to come down.
            if (d.at - tickCount == 7) {
                Vec3 mid = d.where.kind() == Zone.Kind.LANE ? d.where.at().add(d.where.way().scale(d.where.a() / 2)) : d.where.kind() == Zone.Kind.FAN ? d.where.at().add(d.where.way().scale(3)) : d.where.at();
                boolean bar = d.where.kind() == Zone.Kind.LANE;
                Prop p = Prop.put(level, this, bar ? "bar" : "fall", mid.add(0, 11, 0), d.where.yaw(), 0.1, 0.1);
                p.state(bar ? (int) (d.where.a() * 4) | (int) d.where.b() << 8 : (int) (d.where.a() * 8));
                p.fly(mid, 7, 0);
                p.until = tickCount + 15;
                fallen.add(p);
            }
            if (tickCount < d.at) continue;
            drops.remove(d);
            if (now.add(d.at) && !"bar".equals(d.what)) again();
            Vec3 at = d.where.at();
            for (ServerPlayer p : strike(level, d.where.tall(1, 3.2), d.hearts, false, 0.5, 0.25)) if (d.feet) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 5, false, false));
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 1.3f);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2.5f, 0.6f);
        }
        if (beltSwings >= 0) {
            // The rest of the stroke: an eighth of a turn, one way or the other.
            int n = tickCount - beltSwings;
            if (n == 1) again();
            double g = Math.toRadians(beltAt + (swung ? 1 : -1) * 45 * Math.min(1, n / 20.0));
            Vec3 way = new Vec3(Math.cos(g), 0, Math.sin(g));
            for (int i = 0; i < 3; i++) if (!dead[i] || n < 20 && isLow[i]) {
                Vec3 mid = home.add(way.scale((i - 1) * 11));
                strike(level, Zone.lane(mid.subtract(way.scale(5.5)), mid.add(way.scale(5.5)), 1.6).tall(1, 2.4), number("sword", 2), false, 0.5, 0.2);
                for (int k = -5; k <= 5; k++) level.sendParticles(new DustParticleOptions(0xCFE0FF, 2), mid.x + way.x * k, home.y + 0.6, mid.z + way.z * k, 2, 0.2, 0.3, 0.2, 0);
            }
            if (n % 4 == 0) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6f);
            if (n >= 20) beltSwings = -1;
        }
    }

    // ---- Four walls of light ----

    private Vec3[][] sides() {
        Vec3 mid = wide > 0 ? home : middle(7, 11, 200, 8);
        double turn = wide > 0 ? 0 : Math.toRadians(sky + 200);
        Vec3[] c = new Vec3[4];
        for (int k = 0; k < 4; k++) c[k] = mid.add(Math.cos(turn + Math.PI / 4 + k * Math.PI / 2) * 7.78, 0, Math.sin(turn + Math.PI / 4 + k * Math.PI / 2) * 7.78);
        List<Vec3[]> all = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            Vec3 a = c[k], b = c[(k + 1) % 4], way = b.subtract(a).normalize();
            if (dead[7 + k]) a = a.add(way.scale(4));
            if (dead[7 + (k + 1) % 4]) b = b.subtract(way.scale(4));
            all.add(new Vec3[] {a, b});
        }
        return all.toArray(Vec3[][]::new);
    }

    private void raises(ServerLevel level) {
        unwalls();
        for (Vec3[] w : sides()) {
            Prop p = Prop.put(level, this, "wall", w[0].lerp(w[1], 0.5), Zone.yaw(w[1].subtract(w[0])), 0.05, 0.05);
            p.state((int) (w[0].distanceTo(w[1]) * 8));
            walls.add(new Wall(w[0], w[1], p));
        }
        wallsUntil = tickCount + ticks("walls", 120);
        sound(SoundEvents.BEACON_ACTIVATE, 3, 1.2f);
    }

    private void unwalls() {
        for (Wall w : walls) w.shown.discard();
        walls.clear();
    }

    private void walls(ServerLevel level) {
        if (walls.isEmpty()) return;
        if (tickCount >= wallsUntil) {
            unwalls();
            sound(SoundEvents.BEACON_DEACTIVATE, 2, 1.2f);
            return;
        }
        for (Wall w : walls) for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !in(p) || p.getY() > home.y + 8 || !Zone.lane(w.from, w.to, 0.5).tall(1, 9).holds(p)) continue;
            Vec3 way = w.to.subtract(w.from).normalize(), side = new Vec3(-way.z, 0, way.x), off = p.position().subtract(w.from);
            Blows.push(p, side.scale(off.dot(side) < 0 ? -1 : 1), 0.45, 0.15);
            if (tickCount - touched.getOrDefault(p.getUUID(), -20) < 12) continue;
            touched.put(p.getUUID(), tickCount);
            again();
            hit(level, p, number("wall", 1), false);
        }
    }

    // ---- Your star ----

    private void hands(ServerLevel level) {
        if (on != null && level.getPlayerByUUID(on) instanceof ServerPlayer p) {
            if (since < HAND) face(p.position(), 14);
            if (since == HAND && p.distanceTo(this) < 4) wears(level, p);
        }
        near.clear();
        if (since >= HAND + 12) rests(20);
    }

    private void wears(ServerLevel level, ServerPlayer p) {
        wears.put(p.getUUID(), tickCount + ticks("wears", 300));
        if (!brows.containsKey(p.getUUID())) brows.put(p.getUUID(), Prop.put(level, this, "brow", p.getEyePosition().add(0, 0.7, 0), 0, 0.05, 0.05));
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2, 1.3f);
        p.sendSystemMessage(Component.translatable("message.darktorch.astrologer.star"), true);
    }

    private void brows(ServerLevel level) {
        for (UUID u : List.copyOf(wears.keySet())) {
            Prop b = brows.get(u);
            if (!(level.getPlayerByUUID(u) instanceof ServerPlayer p) || !Blows.fair(p) || !in(p) || tickCount > wears.get(u) || p.isInWaterOrRain()) {
                wears.remove(u);
                brows.remove(u);
                if (b != null) {
                    level.playSound(null, b.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.8f, 1.5f);
                    b.discard();
                }
            } else if (b != null) b.setPos(p.getEyePosition().add(0, 0.75, 0));
        }
    }

    /** Whether a thrown bottle is water, and not some other potion. */
    public static boolean water(AbstractThrownPotion t) {
        return t.getItem().getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.WATER);
    }

    /** A bottle of water thrown at a low star puts it out, and so does one on somebody's head. */
    private void douses(ServerLevel level) {
        if (tickCount % 2 == 0 && wears.isEmpty() && IntStream.range(0, STARS).noneMatch(i -> isLow[i])) return;
        for (AbstractThrownPotion t : level.getEntitiesOfClass(AbstractThrownPotion.class, getBoundingBox().inflate(WIDE, 14, WIDE), Astrologer::water)) {
            Vec3 at = t.position().add(t.getDeltaMovement());
            for (int i = 0; i < STARS; i++) if (isLow[i] && !dead[i] && stars[i].position().add(0, 0.4, 0).distanceTo(at) < 1.6) {
                puts(level, i);
                t.discard();
                level.levelEvent(2002, stars[i].blockPosition(), 0x385DC6);
                return;
            }
            for (UUID u : wears.keySet()) if (level.getPlayerByUUID(u) instanceof ServerPlayer p && p.distanceToSqr(t) < 9 && t.tickCount > 1) wears.put(u, 0);
        }
    }

    // ---- The loose stars ----

    private void loosens(ServerLevel level) {
        if (since == 1) sound(SoundEvents.BEACON_DEACTIVATE, 3, 0.5f);
        if (since == 24 || since == 32 || since == 40) sound(SoundEvents.CHAIN_BREAK, 4, 0.5f + since * 0.01f);
        if (since == 40) level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 60, 0.4, 0.4, 0.4, 0.3);
        if (since < LOOSEN) return;
        for (int i = 0; i < STARS; i++) angle[i] += sky;
        sky = 0;
        form(1);
        rests(20);
    }

    private List<Integer> up() {
        return IntStream.range(0, STARS).filter(i -> !dead[i] && !isLow[i]).boxed().toList();
    }

    private void loose(ServerLevel level, @Nullable ServerPlayer p) {
        List<Integer> up = up();
        int lit = litStars();
        if (p == null && empty > 60) {
            // Nobody on the floor. He pulls one down anyway, to hear what it does.
            p = fighters(level).stream().findFirst().orElse(null);
        }
        if (p == null) return;
        boolean wears = this.wears.containsKey(p.getUUID());
        double f = lit > 1 && !up.isEmpty() ? 3 : 0, j = up.size() >= 3 ? 3 : 0, s = wears && up.size() >= 2 ? 6 : 0, k = lit <= 6 || p.distanceTo(this) < 5 ? 3 + (lit <= 3 ? 3 : 0) : 0;
        if (last2 == 1) f *= 0.4;
        if (last2 == 2) j *= 0.4;
        if (last2 == 4) k *= 0.2;
        double pick = random.nextDouble() * (f + j + s + k);
        if (f + j + s + k <= 0) return;
        Vec3 at = p.position();
        if (pick < f) {
            last2 = 1;
            pulled = up.stream().min(Comparator.comparingDouble(i -> stud(i).distanceTo(at))).orElseThrow();
            act(Act.PULLS);
        } else if (pick < f + j) {
            last2 = 2;
            nearest(up, at);
            act(Act.JOINS);
        } else if (pick < f + j + s) {
            last2 = 3;
            on = p.getUUID();
            joins = up.stream().sorted(Comparator.comparingDouble(i -> stud(i).distanceTo(at))).limit(2).mapToInt(i -> i).toArray();
            act(Act.SIGNS);
        } else {
            last2 = 4;
            act(Act.FEELS);
        }
    }

    private int last2, sung;

    /** Three that hang near each other, and near them. */
    private void nearest(List<Integer> up, Vec3 at) {
        int a = up.stream().min(Comparator.comparingDouble(i -> stud(i).distanceTo(at))).orElseThrow();
        List<Integer> two = up.stream().filter(i -> i != a).sorted(Comparator.comparingDouble(i -> stud(i).distanceTo(stud(a)))).limit(2).toList();
        joins = new int[] {two.get(0), a, two.get(1)};
    }

    private void pulls(ServerLevel level) {
        if (pulled < 0 || dead[pulled]) {
            rests(10);
            return;
        }
        if (since == 1) {
            aim = stud(pulled);
            drift[pulled] = 0;
            mark(level, Zone.disc(aim, 2.5), PULL);
            sound(SoundEvents.CROSSBOW_LOADING_END.value(), 2, 0.5f);
            face(aim, 360);
        }
        if (since < PULL - 4) {
            // It's on its way to there, so it stays over it.
            out[pulled] = aim.subtract(home).horizontalDistance();
            angle[pulled] = Math.toDegrees(Math.atan2(aim.z - home.z, aim.x - home.x));
        }
        if (since == PULL - 7) {
            isLow[pulled] = true;
            hurt[pulled] = 0;
            lowUntil = tickCount + ticks("lies", 100);
        }
        if (since == PULL) {
            again();
            strike(level, Zone.disc(aim, 2.5), number("star_falls", 3), false, 0.7, 0.3);
            level.playSound(null, aim.x, aim.y, aim.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 1.3f);
            level.sendParticles(ParticleTypes.END_ROD, aim.x, aim.y + 0.5, aim.z, 40, 0.6, 0.3, 0.6, 0.15);
            drift[pulled] = (pulled % 2 == 0 ? 1 : -1) * 0.22;
        }
        if (since >= PULL + 6) rests(ticks("rest", 46));
    }

    private void joins(ServerLevel level) {
        // The whole of his tune, but for the end of it: there's a note less of it each time.
        int note = (since - 1) / 4;
        if ((since - 1) % 4 == 0 && note < Math.max(1, TUNE.length - sung)) sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 3, TUNE[note]);
        if (since == JOIN - HANG) {
            again();
            sound(SoundEvents.BEACON_POWER_SELECT, 3, 1.1f);
            for (int k = 0; k < 2; k++) drops.add(new Drop(Zone.lane(stud(joins[k]), stud(joins[k + 1]), 2), number("nameless", 4), tickCount + HANG, "bar", false));
            for (Drop d : drops) mark(level, d.where, HANG);
        }
        if (since < JOIN) return;
        sung++;
        // Then they sink, as they did when they were in their places, but one stays up.
        for (int i : joins) if (!dead[i] && up().size() > 1) {
            isLow[i] = true;
            hurt[i] = 0;
        }
        lowUntil = tickCount + ticks("lies", 100);
        rests(ticks("rest", 46));
    }

    private void signs(ServerLevel level) {
        ServerPlayer p = on != null && level.getPlayerByUUID(on) instanceof ServerPlayer q ? q : null;
        if (since <= 20 && (p == null || !wears.containsKey(p.getUUID()))) {
            rests(20);
            return;
        }
        if (since <= 20) {
            aim = ground(level, p.position());
            face(aim, 8);
            if (since % 5 == 0) sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 1 + since * 0.03f);
        }
        if (since == 20) {
            again();
            sound(SoundEvents.BEACON_POWER_SELECT, 3, 1.6f);
            drops.add(new Drop(Zone.disc(aim, 2), number("sign", 4), tickCount + HANG, "fall", false));
            for (int i : joins) drops.add(new Drop(Zone.lane(stud(i), aim, 1.6), number("sign_line", 2), tickCount + HANG, "bar", false));
            for (Drop d : drops) mark(level, d.where, HANG);
        }
        if (since >= 20 + HANG + 4) rests(ticks("rest", 46));
    }

    // ---- The end ----

    /** The studs of his chart, once something's wrong: they lean to whatever's heavy. See {@link DistantProxy}. */
    private void leans(ServerLevel level) {
        if (form() == 0) return;
        if (studs == null) studs = Prop.put(level, this, "studs", home.add(0, 0.02, 0), 0, 0.02, 0.02);
        studs.ties(this);
        double lean = act() == Act.FALLS ? 0.3 + 0.7 * Math.clamp((since - 15) / 45.0, 0, 1) : 0.3 * (1 - left() / Math.max(0.01, number("loose_at", 0.25)));
        int to = 128 + (int) Math.round(100 * Math.max(0, lean));
        if (studs.state() != to) studs.state(to);
    }

    /** He reaches for one, and his arm stops, and so do they. Then something pulls him over backward and he folds the wrong way. */
    private void falls(ServerLevel level) {
        if (since == 1) {
            sound(SoundEvents.BEACON_DEACTIVATE, 3, 0.5f);
            sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3, 0.5f);
        }
        if (since == 26 || since == 34 || since == 41 || since == 47) sound(SoundEvents.BONE_BLOCK_BREAK, 4, 0.5f + since * 0.004f);
        if (since == FOLDS) {
            sound(SoundEvents.ANVIL_LAND, 3, 0.5f);
            sound(SoundEvents.WARDEN_HEARTBEAT, 4, 0.5f);
            Blows.ripple(level, position(), 6, 0.6);
        }
        if (since < FALL) return;
        // Out of his face, which is behind him now.
        Vec3 at = home.add(way().scale(-number("face", 2)));
        heir = DistantProxy.from(level, this, at, getYRot(), stars, dead, cup);
        Arrays.fill(stars, null);
        cup = null;
        clears(false);
        for (int k = 0; k < 12; k++) {
            if (houses[k] != null) houses[k].discard();
            houses[k] = null;
        }
        if (studs != null) studs.discard();
        studs = null;
        brows.values().forEach(Entity::discard);
        brows.clear();
        wears.clear();
        form(2);
        act(Act.LIES);
    }

    /** What's left of him. He keeps the hall as it is, and minds whether anybody's still in it. */
    private void lies(ServerLevel level) {
        if (heir == null || heir.isRemoved()) {
            alone(level);
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && in(p)) join(p);
        entityData.set(SEEN, heir.gloom());
        if (taken() > 0 && taken() < 1) entityData.set(TAKEN, Math.min(1, taken() + 0.08f));
        if (taken() >= 1 && !isInvisible()) {
            setInvisible(true);
            sound(SoundEvents.WARDEN_SONIC_BOOM, 1.4f, 0.5f);
        }
    }

    /** The tide has him. Returns whether he went in this time. */
    boolean slides(Vec3 to, double fast) {
        if (taken() >= 1) return false;
        Vec3 left = to.subtract(position()).multiply(1, 0, 1);
        setPos(position().add(left.length() < fast ? left : left.normalize().scale(fast)));
        if (left.length() > 1.2 || taken() > 0) return false;
        entityData.set(TAKEN, 0.08f);
        return true;
    }

    /** It's over, both halves of it. */
    void over(ServerLevel level) {
        // To the side of the hole, or it would go straight down it.
        BlockPos hole = BlockPos.containing(heir == null ? home : new Vec3(heir.getX(), home.y - 0.5, heir.getZ()));
        Vec3 beside = VoidHoleBlock.beside(level, hole);
        spills(level, "chokmah_observatory", beside.add(0, 0.8, 0), 2);
        // His prize, every time and not one in the world (AL, 28 Dec): the Mazzaroth Astrolabe.
        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, beside.x, beside.y + 0.8, beside.z, new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.MAZZAROTH_ASTROLABE.get()), 0, 0.2, 0));
        // What he's worth comes out where he is.
        setPos(beside);
        heir = null;
        beaten(level);
        discard();
    }

    private void clears(boolean all) {
        drops.clear();
        fallen.forEach(Entity::discard);
        fallen.clear();
        unwalls();
        beltSwings = -1;
        rises();
        if (!all) return;
        if (heir != null) heir.discard();
        heir = null;
        if (studs != null) studs.discard();
        studs = null;
        setInvisible(false);
        entityData.set(TAKEN, 0f);
        brows.values().forEach(Entity::discard);
        brows.clear();
        wears.clear();
        for (int i = 0; i < STARS; i++) {
            if (stars[i] != null) stars[i].discard();
            stars[i] = null;
            dead[i] = false;
        }
        for (int k = 0; k < 12; k++) {
            if (houses[k] != null) houses[k].discard();
            houses[k] = null;
        }
        if (cup != null) cup.discard();
        cup = null;
        found.clear();
        known.clear();
        near.clear();
        sky = 0;
        before = 1;
        shuts = false;
        sung = 0;
        empty = 0;
    }

    @Override
    protected void alone(ServerLevel level) {
        clears(true);
        super.alone(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) clears(true);
        super.remove(reason);
    }

    // ---- For the tests, and the film ----

    @Override
    public void does(String what) {
        if (act() == Act.LIES) return;
        ServerLevel level = (ServerLevel) level();
        ServerPlayer p = fighters(level).stream().findFirst().orElse(null);
        for (Figure f : Figure.values()) if (f.name().equals(what) && p != null) {
            Double by = turnFor(f, p);
            rises();
            unwalls();
            casts(f, by == null ? 0 : by);
            return;
        }
        switch (what) {
            case "SWORD" -> {
                does("BELT");
                sword = true;
                says();
            }
            case "SHUTS" -> {
                rises();
                figure = Figure.CHAMBERS;
                thenSeven = casts = true;
                wide = 1;
                says();
                act(Act.DRAWS);
            }
            case "DRAWS" -> {
                rises();
                figure = Figure.BELT;
                sword = thenSeven = false;
                says();
                act(Act.DRAWS);
            }
            case "LOOSE" -> {
                setHealth(getMaxHealth() * 0.5f);
                form(1);
                rests(20);
            }
            case "WEARS" -> {
                for (ServerPlayer q : fighters(level)) wears(level, q);
            }
            case "PULLS" -> {
                form(1);
                if (p != null) pulled = up().stream().min(Comparator.comparingDouble(i -> stud(i).distanceTo(p.position()))).orElse(0);
                act(Act.PULLS);
            }
            case "JOINS" -> {
                form(1);
                nearest(up(), p == null ? home : p.position());
                act(Act.JOINS);
            }
            case "SIGNS" -> {
                form(1);
                does("WEARS");
                on = p == null ? null : p.getUUID();
                joins = up().stream().limit(2).mapToInt(i -> i).toArray();
                act(Act.SIGNS);
            }
            case "HANDS" -> {
                on = p == null ? null : p.getUUID();
                act(Act.HANDS);
            }
            case "FALLS" -> {
                form(1);
                setHealth(getMaxHealth() * 0.002f);
                act(Act.FALLS);
            }
            default -> super.does(what);
        }
    }

    public Vec3 homeAt() {
        return home;
    }

    public @Nullable Prop cup() {
        return cup;
    }

    /** For the tests: one that's out already, before he's reached for it. */
    public void loses(int i) {
        dead[i] = true;
    }

    /** For the tests: he's reached for them all before. */
    public void reached() {
        found.addAll(List.of(Figure.values()));
    }

    /** With its first star out, how far from everything that falls there's a place for somebody to stand, within the figure itself. */
    public double gap(Figure f) {
        Figure was = figure;
        boolean out = dead[f.first];
        figure = f;
        dead[f.first] = true;
        double best = 0;
        if (f == Figure.CHAMBERS) best = 7.78 * Math.sqrt(2) - sides()[0][0].distanceTo(sides()[0][1]);
        else {
            drops();
            Vec3 mid = f == Figure.SEVEN ? middle(11, 18, 290, 8.5) : stud(f.first);
            for (double x = -5; x <= 5; x += 0.25) for (double z = -5; z <= 5; z += 0.25) {
                Vec3 at = mid.add(x, 0, z);
                if (Math.hypot(x, z) > 5) continue;
                double room = 0;
                while (room < 3) {
                    double give = room + 0.1;
                    if (drops.stream().anyMatch(d -> d.where.holds(at, give))) break;
                    room = give;
                }
                best = Math.max(best, room * 2);
            }
            drops.clear();
        }
        dead[f.first] = out;
        figure = was;
        return best;
    }

    public boolean lowStar(int i) {
        return isLow[i];
    }

    public boolean outStar(int i) {
        return dead[i];
    }

    public boolean known(Player p) {
        return wears.containsKey(p.getUUID());
    }

    public Vec3 under(int i) {
        return stud(i);
    }

    public double skyAt() {
        return sky;
    }
}
