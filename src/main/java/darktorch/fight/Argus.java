package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * Argus and his herd (chokmah-fights.md section 2). He's eyes all over, so he has no back until somebody's music gives him one: the pitch of a
 * note chooses which side of him it puts to sleep, and each side that sleeps takes something from him. He never turns.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public class Argus extends Fight<Argus.Act> {
    public enum Act { WATCHES, SLEEPS, SIDLES, CROOKS, REGARDS, DRIVES, HUSHES, LEANS, CLAPS, NODS, ENDS }

    public enum Side { BACK, LEFT, FRONT, RIGHT, CROWN }

    public static final int EYES = 20, BLIND = 10, CROOK = 18, SMASH = 30, REGARD = 40, DRIVE = 24, FOLLOWS = 10, CROSS = 30, APART = 16, CLAP = 24, HERD = 6, NOD = 120, END = 110;
    private static final double HEARS = 16, MEADOW = 20;
    /** Each side's eyes in five bits, then where the crook's going in two, then whether there are two balls. */
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Argus.class, EntityDataSerializers.INT);

    /** Everyone's Argus who might be listening. */
    private static final java.util.Set<Argus> ALL = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private final int[] open = {EYES, EYES, EYES, EYES, EYES}, heard = new int[5];
    private final Prop[] beetles = new Prop[HERD], balls = new Prop[HERD];
    private final Map<UUID, Integer> stared = new HashMap<>(), hung = new HashMap<>();
    private final List<Prop> cling = new ArrayList<>(), stares = new ArrayList<>();
    private final Vec3[] froms = new Vec3[2], tos = new Vec3[2];
    private Vec3 aim = Vec3.ZERO;
    private @Nullable BlockPos music, smashes;
    private Side way = Side.FRONT;
    private boolean two, turned;
    private int rest, shut, hush, nods, blows, lately = -100, robbed;

    public Argus(EntityType<? extends Argus> type, Level level) {
        super(type, level, "argus", Act.class, BossEvent.BossBarColor.YELLOW);
        if (!level.isClientSide()) ALL.add(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, EYES * 0x108421);
    }

    /** How many eyes are open on one side of him. */
    public int open(Side side) {
        return entityData.get(STATE) >> 5 * side.ordinal() & 31;
    }

    /** Which side the crook's going down on. */
    public Side aimed() {
        return Side.values()[entityData.get(STATE) >> 25 & 3];
    }

    private void shows() {
        int all = way == Side.CROWN ? 0 : way.ordinal() << 25;
        for (int k = 0; k < 5; k++) all |= open[k] << 5 * k;
        entityData.set(STATE, all);
    }

    public boolean blind(Side side) {
        return open(side) <= BLIND;
    }

    private boolean asleep() {
        for (int k : open) if (k > BLIND) return false;
        return true;
    }

    // ---- The meadow ----

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(name));
    }

    private static final class Meadow {
        static final Arena ALL = meadow();
    }

    private static Arena meadow() {
        Arena a = new Arena();
        Block turf = of("sagestone"), dust = of("scorched_sagestone"), stone = of("sagestone_bricks");
        for (int x = -21; x <= 21; x++) for (int z = -21; z <= 21; z++) {
            double r = Math.hypot(x, z);
            if (r > 21) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            boolean path = r > 14 && r < 16 || r < 2.4;
            a.set(x, -2, z, turf).set(x, -1, z, path ? h < 80 ? dust : turf : h < 9 ? dust : turf);
            for (int y = 0; y <= 11; y++) a.set(x, y, z, Blocks.AIR);
        }
        // The ring: some of them have come down.
        for (int k = 0; k < 14; k++) {
            double way = Math.PI * 2 * k / 14 + 0.2;
            int x = (int) Math.round(Math.cos(way) * 19), z = (int) Math.round(Math.sin(way) * 19), high = k % 5 == 3 ? 2 : 5 + k * 7 % 3;
            for (int y = 0; y < high; y++) {
                a.set(x, y, z, y == high - 1 ? turf : stone);
                if (y < high - 1) a.set(x + (Math.abs(x) > Math.abs(z) ? 0 : 1), y, z + (Math.abs(x) > Math.abs(z) ? 1 : 0), stone);
            }
        }
        return a;
    }

    @Override
    public Arena arena() {
        return Meadow.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        BlockState is = Meadow.ALL.blocks().get(p.subtract(BlockPos.containing(home)));
        return is != null && !is.isAir();
    }

    private Vec3 stall(int k) {
        double way = Math.PI * 2 * k / HERD;
        return home.add(Math.cos(way) * 13, 0, Math.sin(way) * 13);
    }

    private void herd(ServerLevel level) {
        for (int k = 0; k < HERD; k++) {
            float yaw = 60 * k;
            if (beetles[k] == null || beetles[k].isRemoved()) beetles[k] = Prop.put(level, this, "beetle", stall(k), yaw, 1.5, 0.9);
            if ((robbed >> k & 1) == 0 && (balls[k] == null || balls[k].isRemoved())) balls[k] = Prop.put(level, this, "ball", stall(k).add(Vec3.directionFromRotation(0, yaw).scale(1.7)), yaw, 1.5, 1.5);
        }
    }

    // ---- What he hears ----

    @SubscribeEvent
    public static void played(NoteBlockEvent.Play event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (Argus a : List.copyOf(ALL)) if (a.level() == level && !a.isRemoved() && a.isAlive()) a.hears(level, event.getPos(), Side.values()[Mth.clamp(event.getVanillaNoteId() / 5, 0, 4)]);
    }

    /** One note, or a moment of a disc. However fast they come, no more than two eyes a second go. */
    private void hears(ServerLevel level, BlockPos from, Side side) {
        double far = Vec3.atCenterOf(from).distanceTo(position());
        if (far > HEARS || act() == Act.ENDS) return;
        // Only whatever's nearest him counts.
        if (music != null && !music.equals(from) && tickCount - lately < 40 && Vec3.atCenterOf(music).distanceTo(position()) < far && plays(level, music)) return;
        if (!from.equals(music)) blows = 0;
        music = from.immutable();
        lately = tickCount;
        heard[side.ordinal()] = tickCount;
        if (tickCount - shut < 10) return;
        shut = tickCount;
        int k = side.ordinal();
        if (open[k] == 0) return;
        open[k]--;
        if (open[k] == BLIND) {
            sound(SoundEvents.CAMEL_AMBIENT, 2, 0.5f);
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 3, getZ(), 6, 0.8, 0.8, 0.8, 0.01);
        }
        shows();
    }

    private static boolean plays(ServerLevel level, BlockPos at) {
        BlockState is = level.getBlockState(at);
        return is.is(Blocks.NOTE_BLOCK) || is.is(Blocks.JUKEBOX);
    }

    private void discs(ServerLevel level) {
        if (tickCount % 10 != 0) return;
        BlockPos me = blockPosition(), best = null;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            var chunk = level.getChunkSource().getChunkNow((me.getX() >> 4) + x, (me.getZ() >> 4) + z);
            if (chunk == null) continue;
            for (var e : chunk.getBlockEntities().values()) if (e instanceof JukeboxBlockEntity box && box.getSongPlayer().isPlaying() && e.getBlockPos().closerThan(me, HEARS) && (best == null || e.getBlockPos().distSqr(me) < best.distSqr(me))) best = e.getBlockPos();
        }
        if (best != null) hears(level, best, side(Vec3.atCenterOf(best), false));
    }

    private void wakes(ServerLevel level) {
        if (tickCount % 20 != 0 || act() == Act.ENDS || act() == Act.NODS) return;
        boolean was = asleep();
        for (int k = 0; k < 5; k++) if (tickCount - heard[k] > 100 && open[k] < EYES) open[k]++;
        shows();
        if (was && !asleep() && act() == Act.SLEEPS) act(Act.WATCHES);
    }

    private void opensAll() {
        java.util.Arrays.fill(open, EYES);
        shows();
    }

    // ---- Which side of him ----

    /** Which side of him a place is on. {@code over}: whether something high enough is above him, and not beside him. */
    private Side side(Vec3 at, boolean over) {
        if (over && at.y > getY() + 5) return Side.CROWN;
        float off = Mth.wrapDegrees(Zone.yaw(at.subtract(position())) - getYRot());
        return Math.abs(off) <= 45 ? Side.FRONT : Math.abs(off) >= 135 ? Side.BACK : off > 0 ? Side.RIGHT : Side.LEFT;
    }

    private Vec3 out(Side side) {
        return Vec3.directionFromRotation(0, getYRot() + switch (side) { case FRONT, CROWN -> 0; case RIGHT -> 90; case BACK -> 180; case LEFT -> -90; });
    }

    /** Whether somebody's being looked at. One eye of his on a shield is as good as the lot. */
    private boolean sees(ServerPlayer p) {
        return stared.getOrDefault(p.getUUID(), 0) > tickCount || !blind(side(p.position(), true));
    }

    // ---- What he takes ----

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.ENDS) return 0;
        Vec3 from = source.getEntity() instanceof ServerPlayer p ? p.position() : source.getSourcePosition();
        if (from == null || source.getEntity() instanceof ServerPlayer q && stared.getOrDefault(q.getUUID(), 0) > tickCount) return 1;
        return blind(side(from, true)) ? 2 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Act was = act();
        boolean nodding = was == Act.NODS || was == Act.SLEEPS;
        boolean took = super.hurtServer(level, source, amount);
        if (!took || !(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || act() == Act.ENDS) return took;
        if (was == Act.WATCHES || was == Act.SLEEPS) {
            join(p);
            begins(level);
        }
        if (nodding) {
            opensAll();
            sound(SoundEvents.RAVAGER_ROAR, 1.6f, 0.7f);
            rest = 20;
            nods = tickCount + 600;
            act(Act.SIDLES);
            return true;
        }
        Side s = side(p.position(), true);
        int k = s.ordinal();
        // Three of them on the side the music's on, and he gives it up.
        if (hush > 0 && music != null && s == side(Vec3.atCenterOf(music), false)) {
            if (++blows >= 3) {
                hush = 0;
                turned = true;
                blows = 0;
                smashes = null;
                sound(SoundEvents.RAVAGER_STUNNED, 1.4f, 0.8f);
                lull();
            }
        } else if (open[k] <= BLIND) {
            open[k] = Math.min(EYES, open[k] + 3);
            shows();
        }
        return true;
    }

    /** Not again for a while. */
    private void lull() {
        quiet = tickCount + 200;
        if (act() == Act.HUSHES || act() == Act.CROOKS) act(Act.SIDLES);
        rest = 16;
    }

    private int quiet;

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        if (act() != Act.CROOKS) return;
        // And one of them opens on your shield.
        stared.put(p.getUUID(), tickCount + 200);
        Prop eye = Prop.put(level, this, "stare", p.position().add(0, 1.2, 0), p.getYRot(), 0.1, 0.1);
        eye.ties(p);
        eye.until = tickCount + 200;
        stares.add(eye);
        level.playSound(null, p.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.HOSTILE, 1.2f, 1.4f);
    }

    // ---- Each tick ----

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WATCHES && act() != Act.SLEEPS) return;
        sound(SoundEvents.RAVAGER_AMBIENT, 2, 0.6f);
        rest = 24;
        act(Act.SIDLES);
    }

    @Override
    protected int music() {
        return darktorch.music.MusicDirector.SILENT;
    }

    @Override
    protected int colour() {
        return 0xFFCE6C;
    }

    @Override
    protected void alone(ServerLevel level) {
        super.alone(level);
        opensAll();
        hush = 0;
        stared.clear();
        for (Prop p : cling) p.discard();
        cling.clear();
    }

    @Override
    protected void fight(ServerLevel level) {
        herd(level);
        discs(level);
        wakes(level);
        clings(level);
        rest--;
        if (hush > 0) hush--;
        ServerPlayer foe = foe(level);
        switch (act()) {
            case WATCHES -> {
                stand();
                if (asleep()) act(Act.SLEEPS);
            }
            case SLEEPS -> stand();
            case SIDLES -> sidles(level, foe);
            case CROOKS -> crooks(level, foe);
            case LEANS -> {
                stand();
                if (since > 30) rests();
            }
            case REGARDS -> regards(level);
            case DRIVES -> drives(level, foe);
            case HUSHES -> {
                stand();
                if (since < 30) return;
                hush = 240;
                blows = 0;
                turned = false;
                act(Act.SIDLES);
            }
            case CLAPS -> claps(level, foe);
            case NODS -> {
                stand();
                if (since < NOD) return;
                opensAll();
                nods = tickCount + 600;
                rests();
            }
            case ENDS -> ends(level);
        }
    }

    private void rests() {
        rest = ticks("rests", 20);
        act(Act.SIDLES);
    }

    /** Sideways or backward, whichever puts an open side of him to you. */
    private void sidles(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 0 || foe == null) {
            stand();
            return;
        }
        if (asleep() && tickCount > nods) {
            act(Act.NODS);
            return;
        }
        Vec3 to = foe.position();
        double d = to.subtract(position()).horizontalDistance();
        if (music != null && (!plays(level, music) || tickCount - lately > 200)) music = null;
        if (hush > 0 && music != null) {
            Vec3 at = Vec3.atCenterOf(music);
            if (at.subtract(position()).horizontalDistance() < 4) {
                aim = at;
                smashes = music;
                way = side(at, false);
                shows();
                act(Act.CROOKS);
            } else push(at.subtract(position()).multiply(1, 0, 1).normalize(), number("pace", 0.17));
            return;
        }
        int gone = 0;
        for (int k : open) gone += EYES - k;
        if (rest <= 0) {
            var c = new darktorch.boss.Routines.Choice<Act>();
            boolean up = aloft(foe) && to.y > getY() + 3, seen = sees(foe);
            if (gone >= 10 && music != null && tickCount > quiet) c.add(Act.HUSHES, 1 + gone / 10.0);
            if (up && !blind(Side.CROWN)) c.add(Act.CLAPS, 5);
            if (!up && d < 5.4) c.add(Act.CROOKS, 3);
            if (d < 12 && seen) c.add(Act.REGARDS, eats(foe) ? 6 : d < 5 ? 1 : 2);
            if (d > 5 && !blind(Side.LEFT) && !up) c.add(Act.DRIVES, d > 12 ? 4 : 2);
            else if (!seen && !blind(Side.LEFT)) c.add(Act.DRIVES, 1);
            Act next = c.pick(random, Act.SIDLES);
            // With no right hand to speak of, he can only go for what he hears.
            if (next == Act.CROOKS && blind(Side.RIGHT)) next = music == null || tickCount < quiet ? Act.SIDLES : Act.HUSHES;
            if (next != Act.SIDLES) {
                aim = to;
                way = side(to, false);
                smashes = null;
                two = next == Act.DRIVES && random.nextInt(d > 12 ? 2 : 3) == 0;
                shows();
                act(next);
                return;
            }
        }
        Side best = null;
        double most = 0;
        for (Side s : Side.values()) if (s != Side.CROWN && !blind(s)) {
            double near = out(s).dot(to.subtract(position()).multiply(1, 0, 1).normalize()) + open[s.ordinal()] * 0.02;
            if (best == null || near > most) {
                best = s;
                most = near;
            }
        }
        Vec3 goal = best == null ? to : to.subtract(out(best).scale(3.4)), off = goal.subtract(position()).multiply(1, 0, 1);
        if (goal.subtract(home).horizontalDistance() > MEADOW - 3 || off.length() < 0.4 || foe.position().y > getY() + 5 && off.length() < 3) stand();
        else push(off.normalize(), Math.min(off.length(), number("pace", 0.17)));
    }

    // ---- What he does ----

    private Zone crook() {
        return way == Side.FRONT || way == Side.BACK ? Zone.disc(aim, 1.8).tall(1, 3) : Zone.fan(position(), getYRot(), 5.4, 125).tall(1, 3.4);
    }

    private void crooks(ServerLevel level, @Nullable ServerPlayer foe) {
        stand();
        boolean at = smashes != null;
        int when = at ? SMASH : CROOK;
        if (since == 1) {
            // No farther than he can reach.
            Vec3 off = aim.subtract(position()).multiply(1, 0, 1);
            aim = new Vec3(getX(), at ? aim.y - 0.5 : getY(), getZ()).add(off.length() > 5 ? off.normalize().scale(5) : off);
            mark(level, at ? Zone.disc(aim, 2).tall(1, 3) : crook(), when);
            sound(SoundEvents.WOOD_HIT, 1.6f, 0.6f);
        }
        if (since == when) {
            sound(SoundEvents.MACE_SMASH_GROUND, 1.8f, 0.8f);
            if (at) {
                strike(level, Zone.disc(aim, 2).tall(1, 3), number("smash", 3), true, 0.5, 0.3);
                if (plays(level, smashes)) level.destroyBlock(smashes, true, this);
                smashes = null;
                music = null;
                hush = 0;
                quiet = tickCount + 200;
                act(Act.LEANS);
                return;
            }
            Blows.ripple(level, way == Side.FRONT || way == Side.BACK ? aim : position(), 2, 0.3);
            strike(level, crook(), number("crook", 4), true, 0.6, 0.25);
        }
        if (since > when + 14) rests();
    }

    /** Everything he has that's open, on whoever's in front of any of it. */
    private void regards(ServerLevel level) {
        stand();
        if (since == 4) sound(SoundEvents.PHANTOM_FLAP, 2, 0.5f);
        if (since > 8 && since < REGARD && since % 5 == 0) sound(SoundEvents.PHANTOM_FLAP, 1.4f, 0.7f + since * 0.015f);
        if (since == 1) mark(level, Zone.ring(position(), 0.5, 12), REGARD);
        if (since == REGARD) {
            sound(SoundEvents.ELDER_GUARDIAN_CURSE, 1, 1.3f);
            for (ServerPlayer p : level.players()) {
                if (!Blows.fair(p) || p.distanceTo(this) > 12) continue;
                double on = eyes(p);
                if (blind(Side.FRONT) || blind(Side.BACK)) on /= 2;
                if (on < 8) continue;
                level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1, p.getZ(), 16, 0.4, 0.7, 0.4, 0.1);
                hit(level, p, Math.min(5, Math.floor(on / 8)), false);
            }
        }
        if (since > REGARD + 24) rests();
    }

    /** How many are on somebody: those of the side they're on, and of the next one round to them. On a blind side it's none. */
    public int eyes(ServerPlayer p) {
        Side at = side(p.position(), true);
        boolean stare = stared.getOrDefault(p.getUUID(), 0) > tickCount;
        if (blind(at) && !stare) return 0;
        int here = stare ? EYES : open(at), next = 0;
        if (at == Side.CROWN) return here;
        Vec3 way = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        double most = -2;
        for (Side s : Side.values()) if (s != at && s != Side.CROWN && out(s).dot(way) > most) {
            most = out(s).dot(way);
            next = blind(s) ? 0 : open(s);
        }
        return here + next;
    }

    private int nearest(Vec3 to, int not) {
        int best = -1;
        // One that has some way to come, so there's time to go.
        for (int k = 0; k < HERD; k++) if (k != not && balls[k] != null && !balls[k].isRemoved() && !balls[k].flying()) {
            double d = Math.abs(stall(k).distanceTo(to) - 9);
            if (best < 0 || d < Math.abs(stall(best).distanceTo(to) - 9)) best = k;
        }
        return best;
    }

    private void drives(ServerLevel level, @Nullable ServerPlayer foe) {
        int when = two ? CROSS : DRIVE;
        stand();
        if (since == 1) {
            sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 3, 0.5f);
            int one = nearest(aim, -1), other = two ? nearest(aim, one) : -1;
            two = other >= 0;
            which[0] = one;
            which[1] = other;
            for (int k = 0; k < 2; k++) {
                if (which[k] < 0) continue;
                froms[k] = balls[which[k]].position();
                Vec3 off = aim.subtract(froms[k]).multiply(1, 0, 1).normalize();
                tos[k] = new Vec3(aim.x, home.y, aim.z).add(off.scale(7));
                mark(level, Zone.lane(froms[k], Zone.yaw(off), tos[k].distanceTo(froms[k]), 2).tall(1, 2.5), when + k * APART + 4);
            }
            if (one < 0) {
                rests();
                return;
            }
        }
        if (since == 8 && two) sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 3, 0.5f);
        for (int k = 0; k < 2; k++) if (which[k] >= 0) rolls(level, which[k], froms[k], tos[k], since - when - k * APART, two ? number("cross", 3) : number("drive", 4));
        // He comes on behind it, once he's done with the crook.
        if (since > when + FOLLOWS && foe != null && foe.position().subtract(position()).horizontalDistance() > 4) push(foe.position().subtract(position()).multiply(1, 0, 1).normalize(), number("pace", 0.17));
        if (since > when + 26 + (two ? APART : 0)) rests();
    }

    private final int[] which = {-1, -1};

    private void rolls(ServerLevel level, int k, Vec3 from, Vec3 to, int t, double hearts) {
        Prop b = balls[k];
        if (b == null || b.isRemoved() || t < 0) return;
        double all = to.distanceTo(from), run = Math.min(all, t * 0.95);
        if (t == 0) {
            b.state(1);
            sound(SoundEvents.STONE_HIT, 2, 0.5f);
        }
        if (run >= all) {
            if (b.state() == 1) {
                b.state(0);
                // Its beetle rolls it home again.
                b.fly(from, 50, 0);
            }
            return;
        }
        Vec3 now = from.lerp(to, run / all);
        b.setPos(now.x, now.y, now.z);
        if (t % 4 == 0) level.playSound(null, b.blockPosition(), SoundEvents.GRAVEL_STEP, SoundSource.HOSTILE, 1.6f, 0.6f);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(now.add(-0.7, 0.1, -0.7)), BlockPos.containing(now.add(0.7, 1.5, 0.7)))) if (!level.getBlockState(p).isAir() && !keeps(p) && level.getBlockState(p).getDestroySpeed(level, p) >= 0) level.destroyBlock(p, true, this);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().subtract(now).horizontalDistance() < 1.3 && p.getY() < now.y + 1.5) {
            if (hit(level, p, hearts, false)) Blows.push(p, to.subtract(from), 0.9, 0.3);
        }
    }

    /** Two of the herd go up after somebody, and hang on. */
    private void claps(ServerLevel level, @Nullable ServerPlayer foe) {
        stand();
        if (since == 1) {
            sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 3, 0.8f);
            if (foe != null) aim = foe.position().add(0, 0.9, 0);
        }
        if (since == CLAP - 8) for (int k = 0; k < 2; k++) Prop.put(level, this, "leaps", stall(nearest(aim, k)), 0, 0.6, 0.6).fly(aim, 8, 1);
        if (since == CLAP) {
            level.sendParticles(ParticleTypes.CRIT, aim.x, aim.y, aim.z, 20, 0.8, 0.8, 0.8, 0.1);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.getBoundingBox().getCenter().distanceTo(aim) < 2.6) {
                for (int k = 0; k < 2; k++) {
                    Prop c = Prop.put(level, this, "cling", p.position().add(0, 0.4, 0), 180 * k, 1.1, 1.2).state(k);
                    c.ties(p);
                    cling.add(c);
                }
                hung.put(p.getUUID(), tickCount + 200);
            }
        }
        if (since > CLAP + 12) rests();
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.kind().equals("leaps")) what.discard();
    }

    private void clings(ServerLevel level) {
        stares.removeIf(e -> {
            if (e.tied() instanceof ServerPlayer p && e.until > tickCount && stared.containsKey(p.getUUID())) {
                e.setPos(p.getX(), p.getY() + 1.2, p.getZ());
                return false;
            }
            e.discard();
            return true;
        });
        for (var it = cling.iterator(); it.hasNext(); ) {
            Prop c = it.next();
            if (!(c.tied() instanceof ServerPlayer p) || c.isRemoved() || !Blows.fair(p) || p.onGround() || p.isInWater() || hung.getOrDefault(p.getUUID(), 0) < tickCount) {
                c.discard();
                it.remove();
                continue;
            }
            c.setPos(p.getX(), p.getY() + 0.2, p.getZ());
            if (c.state() > 0) continue;
            p.stopFallFlying();
            // Down, but no faster than they can bear.
            p.setDeltaMovement(p.getDeltaMovement().x * 0.8, -0.32, p.getDeltaMovement().z * 0.8);
            p.syncVelocity = true;
            p.fallDistance = 0;
        }
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof ServerPlayer p) || !Blows.fair(p) || damage <= 0) return false;
        switch (what.kind()) {
            case "cling" -> {
                hung.put(p.getUUID(), 0);
                level.playSound(null, p.blockPosition(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 1.4f, 0.8f);
            }
            case "ball" -> {
                if (act() == Act.ENDS || what.state() == 1) return false;
                for (int k = 0; k < HERD; k++) if (balls[k] == what) robbed |= 1 << k;
                level.playSound(null, what.blockPosition(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.HOSTILE, 1.6f, 0.7f);
                level.sendParticles(ParticleTypes.END_ROD, what.getX(), what.getY() + 0.8, what.getZ(), 24, 0.5, 0.5, 0.5, 0.05);
                spills(level, "chokmah_find", what.position().add(0, 0.5, 0), 1);
                what.discard();
                if (act() == Act.WATCHES) {
                    join(p);
                    begins(level);
                }
                // Robbed blind, and that's all they'll get of him.
                if (act() == Act.SLEEPS && robbed == (1 << HERD) - 1) act(Act.ENDS);
            }
            case "beetle" -> {
                level.playSound(null, what.blockPosition(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 1.4f, 0.5f);
                if (act() == Act.WATCHES) {
                    join(p);
                    begins(level);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    // ---- How it ends ----

    @Override
    protected float floor() {
        return 0.001f;
    }

    private void ends(ServerLevel level) {
        stand();
        if (since == 1) for (Prop p : cling) p.discard();
        // They shut one side after another.
        if (since >= 24 && since % 14 == 10) for (int k = 0; k < 5; k++) if (open[k] > 0) {
            open[k] = 0;
            shows();
            sound(SoundEvents.CAMEL_AMBIENT, 1.6f, 0.5f - k * 0.02f);
            break;
        }
        if (since == END - 20) {
            // And open again, one on the back of each of the herd.
            for (Prop b : beetles) if (b != null) {
                b.state(1);
                level.sendParticles(ParticleTypes.WAX_ON, b.getX(), b.getY() + 1, b.getZ(), 12, 0.4, 0.3, 0.4, 0.1);
            }
            sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.6f);
        }
        if (since < END + 40) return;
        if (left() < 0.01f) {
            spills(level, "chokmah_find", position().add(0, 1, 0), 4);
            // The Hind Sight, one win in eight for each who fought (relics/round-2026-12-28-c.md, section 3).
            for (ServerPlayer p : fighters(level))
                if (Chance.wins(p, "hind_sight", darktorch.relic.HindSight.ONE_IN)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, getX(), getY() + 0.6, getZ(), new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.HIND_SIGHT.get()), 0, 0.2, 0));
        }
        beaten(level);
        gone(level);
        discard();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        if (act() != Act.ENDS && left() <= floor() + 0.0005f) {
            opensAll();
            act(Act.ENDS);
        }
        super.customServerAiStep(level);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            ALL.remove(this);
            for (Prop[] of : new Prop[][] {beetles, balls}) for (Prop p : of) if (p != null) p.discard();
            for (Prop p : cling) p.discard();
            for (Prop p : stares) p.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerPlayer p = foe((ServerLevel) level());
        if (p != null) {
            aim = p.position();
            way = side(aim, false);
            smashes = null;
        }
        if (what.startsWith("SHUT_")) {
            int k = Side.valueOf(what.substring(5)).ordinal();
            open[k] = BLIND;
            heard[k] = tickCount + 400;
            shows();
        } else {
            two = what.equals("CROSSES");
            shows();
            super.does(two ? "DRIVES" : what);
        }
    }

    public boolean turnedBack() {
        return turned;
    }

    public @Nullable Prop ball(int k) {
        return balls[k];
    }
}
