package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Man in the Moon (yesod-fights.md section 2). As much of him is there as there is of the Moon: at the crescent an arm and a lantern, at the
 * half a head and a dog as well, and past it all four quarters. Each has its own moves and its own quarter of his health, and what's put out
 * stays out. Or burn the twelve sticks he carries, and he has nothing left to carry.
 */
public class MoonMan extends Fight<MoonMan.Act> {
    public enum Act { WAITS, COMES, WALKS, GATHERS, HOODS, TIDES, SWINGS, REACHES, WHISTLES, POINTS, CASTS, DROPS, HOOKS, BUTTS, LOOKS, UNSEEN, SITS }

    /** His quarters. */
    public static final int LANTERN = 0, HEAD = 1, FORK = 2, BACK = 3;
    /** When each thing lands. */
    public static final int COME = 90, HOOD = 50, HOOD_ENDS = 66, TIDE = 40, TIDE_ENDS = 56, SWING = 20, REACH = 30, SWUNG = 24, BARK = 16, WHISTLE_ENDS = 32, POINT = 28, CAST = 18, CAST_ENDS = 38, DROP = 40, BARE = 120, DROP_ENDS = 134, HOOK = 20, HOOK_ENDS = 36, BUTT = 16, BUTT_ENDS = 34, GATHER = 24, LOOK = 60, SIT = 160;
    public static final int STICKS = 12, FIRE = 9;
    /** The dial, the moonstone round it, and how far down it is under that. */
    public static final double DIAL = 10.5, ROUND = 18.5;
    private static final int DEEP = 6;
    private static final Vec3 HEARTH = new Vec3(0, 0, -8);

    private static final EntityDataAccessor<Integer> SHOWN = SynchedEntityData.defineId(MoonMan.class, EntityDataSerializers.INT);

    /** A patch of moonstone he has put out, and until when. */
    private record Dark(Vec3 at, int until) {}

    /** What's left of each quarter, as a share of all of him. */
    private final float[] parts = {0.25f, 0.25f, 0.25f, 0.25f};
    private final Prop[] limbs = new Prop[4];
    private final List<Prop> sticks = new ArrayList<>();
    private final List<Dark> darks = new ArrayList<>();
    /** Who has some of his wood, and how much. */
    private final Map<UUID, Integer> wood = new HashMap<>();
    private final Map<UUID, Vec3> seen = new HashMap<>();
    private @Nullable Prop fire, dog, fetches;
    private int aimed = -1, carries = STICKS, burned, fed, phase = -1, told = 6, rest, tide, tideRests, hoodRests, dogRests, near, shed, angry, dogLeft, walked;
    private boolean dogOut, came;
    private @Nullable Act last, before;
    private Vec3 goal = Vec3.ZERO;
    private @Nullable UUID at;

    public MoonMan(EntityType<? extends MoonMan> type, Level level) {
        super(type, level, "moon_man", Act.class, BossEvent.BossBarColor.WHITE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOWN, 0);
    }

    // ---- The dial ----

    private static final class Dial {
        static final Arena PLACE = place();
    }

    private static Arena place() {
        Arena a = new Arena();
        Block rock = AbyssBlocks.VIOLET_ROCK.get(), paved = AbyssBlocks.POLISHED_VIOLET_ROCK.get(), white = AbyssBlocks.WHITEWASH.get(), bricks = AbyssBlocks.VIOLET_BRICKS.get();
        int far = 20;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            double d = Math.hypot(x, z), turn = Math.atan2(z, x) / (Math.PI / 4);
            if (d > ROUND + 1) continue;
            for (int y = 0; y < 9; y++) a.set(x, y, z, Blocks.AIR);
            a.set(x, -DEEP - 1, z, rock);
            a.set(x, -DEEP - 2, z, rock);
            if (d <= DIAL) {
                boolean spoke = Math.abs(turn - Math.round(turn)) * Math.PI / 4 * d < 0.6;
                a.set(x, -1, z, d > DIAL - 1.1 ? bricks.defaultBlockState() : d < 2.4 ? paved.defaultBlockState() : spoke ? AbyssBlocks.CRESCENT_VIOLET_ROCK.get().defaultBlockState().setValue(darktorch.abyss.MoonMarkBlock.PHASE, Math.floorMod((int) d, 8)) : (((int) d & 1) == 0 ? white : paved).defaultBlockState());
                for (int y = 2; y <= DEEP; y++) a.set(x, -y, z, rock);
            } else if (d <= ROUND) {
                a.set(x, -1, z, FightMobs.FIRM_MOONSTONE.get());
                for (int y = 2; y <= DEEP; y++) a.set(x, -y, z, Blocks.AIR);
            } else for (int y = 1; y <= DEEP; y++) a.set(x, -y, z, bricks);
        }
        // A way up out of it on each side.
        for (Direction way : Direction.Plane.HORIZONTAL) for (int k = -1; k <= 1; k += 2) {
            int out = 11, x = way.getStepX() * out + (way.getStepX() == 0 ? k * 2 : 0), z = way.getStepZ() * out + (way.getStepZ() == 0 ? k * 2 : 0);
            for (int y = 1; y <= DEEP; y++) {
                a.set(x - way.getStepX(), -y, z - way.getStepZ(), bricks);
                a.set(x, -y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, way));
            }
        }
        a.set(0, -1, (int) HEARTH.z, Blocks.CHISELED_DEEPSLATE);
        return a;
    }

    @Override
    public Arena arena() {
        return Dial.PLACE;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && Dial.PLACE.has(p.subtract(BlockPos.containing(home)));
    }

    /** Whether somewhere is over moonstone, out past the dial. */
    private boolean out(Vec3 p) {
        double d = p.subtract(home).horizontalDistance();
        return d > DIAL + 0.3 && d < ROUND;
    }

    // ---- The Moon ----

    /** How many of his quarters there's Moon enough for. */
    static boolean lights(int phase, int quarter) {
        return switch (phase) {
            case Moon.NEW -> false;
            case Moon.NEW - 1, Moon.NEW + 1 -> quarter == LANTERN;
            case Moon.HALF, 8 - Moon.HALF -> quarter <= HEAD;
            default -> true;
        };
    }

    /** What the Moon's at: the real one, or where there's none, one that goes as fast. */
    private int moon(ServerLevel level) {
        if (level.dimension() == Abyss.LEVEL) return Moon.phase(Yesod.time(level));
        return (told + walked / Moon.PHASE) % 8;
    }

    /** For the tests: it's this now. */
    public void moon(int to) {
        told = to;
        walked = 0;
    }

    public boolean lit(int quarter) {
        return (entityData.get(SHOWN) & 1 << quarter) != 0;
    }

    /** How many of his sticks are on his back. */
    public int sticks() {
        return entityData.get(SHOWN) >> 8 & 15;
    }

    /** Whether the dog's at his heel, and not off somewhere. */
    public boolean dogged() {
        return (entityData.get(SHOWN) & 16) != 0;
    }

    private void shows(ServerLevel level, boolean all) {
        int to = 0;
        if (all) for (int q = 0; q < 4; q++) if (parts[q] > 0 && lights(phase, q)) to |= 1 << q;
        if (!all) to = entityData.get(SHOWN) & 15;
        for (int q = 0; q < 4; q++) if (parts[q] <= 0) to &= ~(1 << q);
        if ((to & 1 << HEAD) != 0 && dogLeft > 0 && !dogOut) to |= 16;
        to |= carries << 8;
        if (to != entityData.get(SHOWN)) entityData.set(SHOWN, to);
    }

    private boolean any() {
        return (entityData.get(SHOWN) & 15) != 0;
    }

    public float part(int quarter) {
        return parts[quarter];
    }

    // ---- What it says of itself ----

    @Override
    protected int music() {
        return act() == Act.LOOKS || act() == Act.COMES ? darktorch.music.MusicDirector.SILENT : Math.clamp(Integer.bitCount(entityData.get(SHOWN) & 15), 1, 3);
    }

    @Override
    protected double leash() {
        return 40;
    }

    private void says(Player p, String what) {
        if (p instanceof ServerPlayer s) s.sendOverlayMessage(Component.translatable("message.darktorch.moon_man." + what));
    }

    /** It's his quarters that are struck, and not whatever's between them. */
    @Override
    public boolean isPickable() {
        return false;
    }

    // ---- What he takes ----

    /** So much of him as isn't the quarter that's being struck. */
    @Override
    protected float floor() {
        float all = 0;
        for (int q = 0; q < 4; q++) if (q != aimed) all += parts[q];
        return all;
    }

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.WAITS || act() == Act.COMES || act() == Act.LOOKS || act() == Act.UNSEEN || act() == Act.SITS) return 0;
        if (aimed < 0 || !lit(aimed) || parts[aimed] <= 0) return 0;
        return aimed == BACK && bare() ? 1.5 : 1;
    }

    private boolean bare() {
        return act() == Act.DROPS && since >= DROP && since < BARE;
    }

    /** One quarter takes a blow. */
    public boolean struck(ServerLevel level, int quarter, DamageSource source, float amount) {
        aimed = quarter;
        damageCooldownTime = 0;
        return hurtServer(level, source, amount);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Something that lands on all of him at once lands on one of them.
        if (aimed < 0) for (int q = 3; q >= 0; q--) if (lit(q) && parts[q] > 0) aimed = q;
        int q = aimed;
        float had = left();
        try {
            boolean took = super.hurtServer(level, source, amount);
            if (q < 0 || !(source.getEntity() instanceof ServerPlayer)) return took;
            float lost = had - left();
            if (lost <= 0) return took;
            angry = tickCount;
            parts[q] -= lost;
            if (q == BACK && carries > 0 && tickCount > shed && !bare()) {
                shed = tickCount + 16;
                for (int k = 0; k < 2 && carries > 0; k++) sheds(level);
            }
            if (parts[q] > 0.0005f) return took;
            parts[q] = 0;
            if (isDeadOrDying()) return took;
            if (parts[0] + parts[1] + parts[2] + parts[3] <= 0) {
                setHealth(0);
                die(source);
                return took;
            }
            Vec3 at = limb(q);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.8, at.z, 50, 0.6, 0.8, 0.6, 0.04);
            sound(SoundEvents.CANDLE_EXTINGUISH, 3, 0.5f);
            if (q == HEAD) dogs(level);
            shows(level, false);
            for (ServerPlayer p : fighters(level)) says(p, "out");
            if (!any()) act(Act.UNSEEN);
            else act(Act.WALKS);
            return took;
        } finally {
            aimed = -1;
        }
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        for (int q = 0; q < 4; q++) if (what == limbs[q]) return struck(level, q, source, damage);
        if (what != dog || dog == null || !(source.getEntity() instanceof ServerPlayer p)) return false;
        join(p);
        dogLeft -= (int) damage;
        level.playSound(null, dog.blockPosition(), SoundEvents.FOX_AGGRO, SoundSource.HOSTILE, 1.4f, 0.8f);
        if (dogLeft <= 0) dogs(level);
        return true;
    }

    /** It has gone back to where it's lit. */
    private void dogs(ServerLevel level) {
        if (dog != null) {
            level.sendParticles(ParticleTypes.POOF, dog.getX(), dog.getY() + 0.5, dog.getZ(), 14, 0.4, 0.3, 0.4, 0.02);
            if (fetches != null && fetches.count == 1) fetches.count = 0;
            dog.discard();
        }
        dog = null;
        fetches = null;
        dogOut = false;
        dogLeft = 0;
        shows(level, false);
    }

    @Override
    protected int dying() {
        return 100;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level) || home == null) return;
        clears(level);
        level.playSound(null, blockPosition(), SoundEvents.FOX_AGGRO, SoundSource.HOSTILE, 2.4f, 0.4f);
    }

    @Override
    protected void gone(ServerLevel level) {
        super.gone(level);
        spills(level, "yesod_find", home.add(0, 0.5, 0), 4);
    }

    // ---- His wood ----

    private Prop lays(ServerLevel level, Vec3 at) {
        Prop s = Prop.put(level, this, "stick", at, random.nextFloat() * 360, 1.1, 0.5);
        s.until = -1;
        sticks.add(s);
        return s;
    }

    /** One falls off his back and rolls a little way. */
    private void sheds(ServerLevel level) {
        carries--;
        double a = random.nextDouble() * Math.PI * 2, d = 2 + random.nextDouble() * 2.5;
        Vec3 to = keep(position().add(Math.cos(a) * d, 0, Math.sin(a) * d));
        lays(level, position().add(0, 3, 0)).fly(to, 10, 0.8);
        shows(level, false);
    }

    /** Somewhere on the dial, or as near as there is. */
    private Vec3 keep(Vec3 at) {
        Vec3 off = at.subtract(home).multiply(1, 0, 1);
        if (off.length() > DIAL - 1.2) off = off.normalize().scale(DIAL - 1.2);
        return home.add(off);
    }

    /** What anybody was carrying is on the ground where they were. */
    private void lets(ServerLevel level, UUID who) {
        Integer had = wood.remove(who);
        Vec3 was = seen.remove(who);
        if (had == null) return;
        for (int k = 0; k < had; k++) lays(level, keep(was == null ? home : was).add(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5));
    }

    public int wood(Player p) {
        return wood.getOrDefault(p.getUUID(), 0);
    }

    public int burned() {
        return burned;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return false;
        // Wood can be had with the button held down; the rest is one press at a time.
        if (what.kind().equals("stick") && sticks.contains(what) && what.state() == 0 && !what.flying()) {
            if (what == fetches) fetches = null;
            sticks.remove(what);
            what.discard();
            takes(level, by);
            return true;
        }
        if (held > 0) return false;
        if (what == fire) {
            if (act() == Act.WAITS) feeds(level, by);
            else if (wood(by) > 0) {
                wood.merge(by.getUUID(), -1, Integer::sum);
                if (wood(by) <= 0) wood.remove(by.getUUID());
                burns(level);
            } else says(by, "fire");
            return true;
        }
        if (what == limbs[BACK] && bare() && carries > 0) {
            carries--;
            shows(level, false);
            takes(level, by);
            return true;
        }
        return false;
    }

    private void takes(ServerLevel level, ServerPlayer by) {
        join(by);
        wood.merge(by.getUUID(), 1, Integer::sum);
        level.playSound(null, by.blockPosition(), SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.PLAYERS, 1, 0.8f);
        by.sendOverlayMessage(Component.translatable("message.darktorch.moon_man.wood", wood(by)));
    }

    private void burns(ServerLevel level) {
        burned++;
        Vec3 at = home.add(HEARTH);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 1, at.z, 30, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.6f, 0.8f);
        for (ServerPlayer p : fighters(level)) p.sendOverlayMessage(Component.translatable("message.darktorch.moon_man.burned", STICKS - burned));
        if (burned >= STICKS) act(Act.SITS);
    }

    /** Nine sticks on the dial's fire, one at a time, while the Moon's between the half and the full. */
    private void feeds(ServerLevel level, ServerPlayer by) {
        ItemStack s = by.getMainHandItem();
        int now = moon(level);
        if (!s.is(Items.STICK)) {
            says(by, "hearth");
            return;
        }
        if (now != 6 && now != 7 && now != Moon.FULL) {
            says(by, "early");
            return;
        }
        if (!by.hasInfiniteMaterials()) s.shrink(1);
        fed++;
        fire.state(fed);
        level.playSound(null, fire.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 2, 1);
        if (fed < FIRE) {
            by.sendOverlayMessage(Component.translatable("message.darktorch.moon_man.fed", FIRE - fed));
            return;
        }
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.position().distanceTo(home) < 24) join(p);
        begins(level);
    }

    // ---- Each tick ----

    private void clears(ServerLevel level) {
        for (Prop p : sticks) p.discard();
        sticks.clear();
        for (int q = 0; q < 4; q++) {
            if (limbs[q] != null) limbs[q].discard();
            limbs[q] = null;
        }
        if (dog != null) dog.discard();
        dog = fetches = null;
        dogOut = false;
        for (Dark d : darks) opens(level, d.at, false);
        darks.clear();
        wood.clear();
        seen.clear();
        tide = 0;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && home != null) {
            clears(level);
            if (fire != null) fire.discard();
        }
        super.remove(reason);
    }

    @Override
    protected void alone(ServerLevel level) {
        clears(level);
        super.alone(level);
        Arrays.fill(parts, 0.25f);
        carries = STICKS;
        burned = fed = 0;
        phase = -1;
        entityData.set(SHOWN, 0);
    }

    @Override
    public void begins(ServerLevel level) {
        phase = moon(level);
        dogLeft = ticks("dog", 80);
        rest = 30;
        dogRests = 100;
        hoodRests = tideRests = 160;
        fed = FIRE;
        act(Act.COMES);
        shows(level, true);
        level.playSound(null, home.x, home.y + 6, home.z, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 3, 0.6f);
    }

    @Override
    protected void fight(ServerLevel level) {
        if (fire == null || fire.isRemoved()) fire = Prop.put(level, this, "fire", home.add(HEARTH), 0, 1.2, 0.9);
        if (fire.state() != Math.min(fed, FIRE)) fire.state(Math.min(fed, FIRE));
        if (act() == Act.WAITS) {
            setPos(home.x, home.y, home.z);
            return;
        }
        walked++;
        stand();
        if (act() != Act.SITS && act() != Act.COMES) turns(level);
        if (isRemoved() || act() == Act.WAITS) return;
        carried(level);
        lying(level);
        darkness(level);
        if (tide > 0) floods(level);
        dog(level);
        tideRests--;
        hoodRests--;
        dogRests--;
        switch (act()) {
            case COMES -> comes(level);
            case WALKS -> walks(level);
            case GATHERS -> gathers(level);
            case HOODS -> hoods(level);
            case TIDES -> tides(level);
            case SWINGS, REACHES -> swings(level);
            case WHISTLES -> whistles(level);
            case POINTS -> points(level);
            case CASTS -> casts(level);
            case DROPS -> drops(level);
            case HOOKS -> hooks(level);
            case BUTTS -> butts(level);
            case LOOKS -> looks(level);
            case UNSEEN -> unseen(level);
            case SITS -> sits(level);
            default -> {}
        }
        if (!isRemoved()) limbs(level);
    }

    /** Which way's his left, and so on. */
    private Vec3 limb(int q) {
        Vec3 f = way(), l = new Vec3(f.z, 0, -f.x);
        return switch (q) {
            case LANTERN -> position().add(l.scale(1.15)).add(f.scale(0.9)).add(0, 1.6, 0);
            case HEAD -> position().add(f.scale(0.9)).add(0, 4.1, 0);
            case FORK -> position().add(l.scale(-1.2)).add(f.scale(0.8)).add(0, 1.6, 0);
            default -> position().add(f.scale(-0.4)).add(0, 0.1, 0);
        };
    }

    private void limbs(ServerLevel level) {
        for (int q = 0; q < 4; q++) {
            boolean there = lit(q) && act() != Act.UNSEEN && act() != Act.SITS;
            if (!there) {
                if (limbs[q] != null) limbs[q].discard();
                limbs[q] = null;
                continue;
            }
            Vec3 at = limb(q);
            if (limbs[q] == null || limbs[q].isRemoved()) limbs[q] = Prop.put(level, this, "limb", at, 0, q == BACK ? 1.7 : 1.2, q == BACK ? 3.9 : q == HEAD ? 1.4 : 2.6);
            limbs[q].setPos(at);
        }
        // What isn't lit leaves a print now and then.
        if (!lit(BACK) && tickCount % 9 == 0 && getDeltaMovement().horizontalDistance() > 0.02) level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 0.05, getZ(), 8, 0.2, 0, 0.2, 0);
    }

    // ---- The turn of the Moon ----

    private void turns(ServerLevel level) {
        int now = moon(level);
        if (now == phase || act() == Act.LOOKS) return;
        phase = now;
        if (now == Moon.NEW) {
            leaves(level);
            return;
        }
        boolean changes = false;
        for (int q = 0; q < 4; q++) changes |= parts[q] > 0 && lights(now, q) != lit(q);
        if (changes) act(Act.LOOKS);
    }

    private void looks(ServerLevel level) {
        if (since == 1) level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3, 0.5f);
        if (since == LOOK / 2) {
            dogLeft = lights(phase, HEAD) && dogLeft <= 0 && !lit(HEAD) ? ticks("dog", 80) : dogLeft;
            if (!lights(phase, HEAD) && dog != null) dogs(level);
            shows(level, true);
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 3, getZ(), 40, 1.2, 2, 1.2, 0.02);
        }
        if (since < LOOK) return;
        rest = 20;
        act(any() ? Act.WALKS : Act.UNSEEN);
    }

    /** There's none of the Moon left, and none of him. */
    private void leaves(ServerLevel level) {
        int gone = 0;
        for (float p : parts) if (p <= 0) gone++;
        for (ServerPlayer p : fighters(level)) {
            says(p, "gone");
            leave(p);
        }
        if (gone >= 2) {
            // His dog has nobody to be with.
            var left = QuietBeasts.MOON_DOG.get().create(level, EntitySpawnReason.TRIGGERED);
            if (left != null) {
                left.snapTo(home.x, home.y, home.z, random.nextFloat() * 360, 0);
                level.addFreshEntity(left);
            }
        }
        alone(level);
    }

    /** Round picking up what's his, with nothing to be seen but the sticks going. */
    private void unseen(ServerLevel level) {
        Prop s = loose();
        if (s == null) {
            Vec3 to = home.add(Math.cos(tickCount * 0.01) * 6, 0, Math.sin(tickCount * 0.01) * 6);
            goes(to, 0.08, 10);
            return;
        }
        if (!goes(s.position(), number("unseen", 0.12), 12) && s.position().subtract(position()).horizontalDistance() > 1) return;
        picks(level, s);
        // And there's a little more of him to come.
        for (int q = 0; q < 4; q++) if (parts[q] > 0 && !lit(q)) {
            float to = (float) Math.min(0.25, parts[q] + number("stick", 20) / pool()), more = to - parts[q];
            parts[q] = to;
            setHealth(Math.min(getMaxHealth(), getHealth() + more * getMaxHealth()));
            break;
        }
    }

    // ---- The wood on the ground ----

    private @Nullable Prop loose() {
        Prop best = null;
        for (Prop s : sticks) if (!s.isRemoved() && !s.flying() && s.count == 0 && (best == null || s.distanceToSqr(this) < best.distanceToSqr(this))) best = s;
        return best;
    }

    private void picks(ServerLevel level, Prop s) {
        sticks.remove(s);
        s.discard();
        carries = Math.min(STICKS, carries + 1);
        shows(level, false);
        level.playSound(null, blockPosition(), SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.HOSTILE, 1.4f, 0.6f);
    }

    /** Whoever's carrying some of it, and where they are. */
    private void carried(ServerLevel level) {
        for (UUID who : List.copyOf(wood.keySet())) {
            if (!(level.getPlayerByUUID(who) instanceof ServerPlayer p) || !Blows.fair(p) || p.position().distanceTo(home) > leash()) {
                lets(level, who);
                continue;
            }
            seen.put(who, p.position());
            if (tickCount % 10 == 0) level.sendParticles(ParticleTypes.CRIMSON_SPORE, p.getX(), p.getY() + 1.4, p.getZ(), 3, 0.3, 0.4, 0.3, 0);
        }
    }

    private void lying(ServerLevel level) {
        sticks.removeIf(Prop::isRemoved);
        for (Prop s : List.copyOf(sticks)) {
            if (s.state() == 0 && s.until > 0 && tickCount >= s.until && !s.flying()) {
                // One that was thrown takes root.
                s.state(1);
                s.until = tickCount + ticks("brake_lasts", 400);
                level.playSound(null, s.blockPosition(), SoundEvents.SWEET_BERRY_BUSH_PLACE, SoundSource.HOSTILE, 1.6f, 0.5f);
            } else if (s.state() == 1 && tickCount >= s.until) {
                s.state(0);
                s.until = -1;
            }
            if (s.state() != 1) continue;
            for (ServerPlayer p : fighters(level)) if (Zone.disc(s.position(), 1.6).holds(p)) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, 2, false, false));
                if ((tickCount + p.getId()) % 20 == 0) Blows.hit(level, damageSources().sweetBerryBush(), p, number("brake", 0.5));
            }
        }
    }

    // ---- The dog ----

    private void dog(ServerLevel level) {
        if (dog == null || dog.flying()) {
            if (dog == null) return;
            Zone z = Zone.disc(dog.position(), 1);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p) && hit(level, p, number("dog_bite", 2), true)) Blows.push(p, p.position().subtract(dog.position()), 0.4, 0.2);
            if (dog.count == 1 && fetches != null) fetches.setPos(dog.position().add(0, 0.5, 0));
            return;
        }
        if (dog.count == 0) {
            // It's there, and it has it, or it hasn't.
            if (fetches != null && !fetches.isRemoved() && sticks.contains(fetches)) {
                dog.count = 1;
                fetches.count = 1;
            } else dog.count = 2;
            again();
            Vec3 to = position().add(way().scale(-1.6));
            dog.setYRot(Zone.yaw(to.subtract(dog.position())));
            dog.fly(new Vec3(to.x, home.y, to.z), Math.max(6, (int) (to.distanceTo(dog.position()) / 0.55)), 0);
            return;
        }
        if (fetches != null && fetches.count == 1) picks(level, fetches);
        dog.discard();
        dog = fetches = null;
        dogOut = false;
        shows(level, false);
    }

    /** After a stick, in a straight line, and it isn't going round anybody. */
    private void whistles(ServerLevel level) {
        if (since == 1) {
            Prop s = null;
            for (Prop k : sticks) if (k.state() == 0 && !k.flying() && (s == null || k.distanceToSqr(this) > s.distanceToSqr(this))) s = k;
            ServerPlayer foe = foe(level);
            goal = s != null ? s.position() : foe != null ? keep(foe.position()) : home;
            fetches = s;
            boolean bold = phase != Moon.HALF && phase != 8 - Moon.HALF;
            Vec3 way = goal.subtract(position()).multiply(1, 0, 1).normalize();
            goal = keep(goal.add(way.scale(s == null ? 3 : 0.6)));
            mark(level, Zone.lane(position(), goal, 1.6), bold ? BARK : BARK + 6);
            level.playSound(null, blockPosition(), SoundEvents.FOX_AGGRO, SoundSource.HOSTILE, 2.4f, 1.3f);
        }
        face(goal, 20);
        if (since == BARK) {
            dogOut = true;
            dog = Prop.put(level, this, "dog", position().add(way().scale(1.2)), Zone.yaw(goal.subtract(position())), 0.9, 1);
            dog.count = 0;
            dog.fly(new Vec3(goal.x, home.y, goal.z), Math.max(5, (int) (goal.distanceTo(position()) / 0.8)), 0);
            shows(level, false);
        }
        if (since >= WHISTLE_ENDS) rests(24);
    }

    // ---- What he does next ----

    private void rests(int ticks) {
        rest = ticks;
        act(Act.WALKS);
    }

    private void comes(ServerLevel level) {
        // Down the smoke, a step at a time.
        double t = Math.min(1, since / (double) COME), up = 16 * (1 - t);
        hangs(true);
        Vec3 at = home.add(HEARTH).add(0, up, 2.4 * t);
        setPos(at);
        turn(0);
        if (since % 4 == 0) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, home.z + HEARTH.z, 2, 0.4, 0.2, 0.4, 0.01);
        if (since < COME) return;
        hangs(false);
        for (ServerPlayer p : fighters(level)) says(p, lit(BACK) ? "whole" : "half");
        rests(20);
    }

    private @Nullable ServerPlayer holder(ServerLevel level) {
        for (ServerPlayer p : fighters(level)) if (wood(p) > 0) return p;
        return null;
    }

    private void walks(ServerLevel level) {
        ServerPlayer has = holder(level), foe = has != null ? has : foe(level);
        if (foe == null) return;
        Vec3 to = keep(foe.position());
        double far = foe.position().subtract(position()).horizontalDistance();
        Prop lies = loose();
        boolean calm = tickCount - angry > 80;
        if (calm && lies != null && has == null) goes(lies.position(), number("walks", 0.11), 9);
        else if (far > 3.4) goes(to, number("walks", 0.11), 9);
        else face(foe.position(), 9);
        near = far < 4 ? near + 1 : Math.max(0, near - 2);
        if (since < rest) return;
        if (calm && lies != null && lies.position().subtract(position()).horizontalDistance() < 1.6) {
            goal = lies.position();
            does(Act.GATHERS);
            return;
        }
        picks(level, foe, has, far);
    }

    private void does(Act a) {
        before = last;
        last = a;
        act(a);
    }

    private boolean may(Act a) {
        return a != last || a != before;
    }

    private void picks(ServerLevel level, ServerPlayer foe, @Nullable ServerPlayer has, double far) {
        at = foe.getUUID();
        List<ServerPlayer> all = fighters(level);
        long outs = all.stream().filter(p -> out(p.position())).count(), close = all.stream().filter(p -> p.position().distanceTo(position()) < 6).count();
        boolean flies = all.stream().anyMatch(p -> p.isFallFlying() || up(p) > 40);
        boolean lamp = lit(LANTERN);
        if (lamp && tideRests <= 0 && (flies || !lit(HEAD) || random.nextInt(5) == 0) && tide <= 0) {
            does(Act.TIDES);
            return;
        }
        if (lamp && hoodRests <= 0 && outs * 2 >= all.size() && outs > 0) {
            for (ServerPlayer p : all) if (out(p.position())) goal = p.position();
            does(Act.HOODS);
            return;
        }
        if (has != null && lit(HEAD) && lamp && carries > 0 && may(Act.POINTS) && random.nextInt(3) > 0) {
            does(Act.POINTS);
            return;
        }
        if (lit(BACK) && (close > 1 || near > 90) && may(Act.DROPS)) {
            near = 0;
            does(Act.DROPS);
            return;
        }
        List<Act> can = new ArrayList<>();
        if (lamp && far < 5.4) can.add(Act.SWINGS);
        if (lamp && far > 4 && far < 9.4) can.add(Act.REACHES);
        if (lit(FORK) && far < 7) can.add(Act.HOOKS);
        if (lamp && far > 5 && carries > 0) can.add(Act.CASTS);
        if (lit(HEAD) && dogLeft > 0 && dog == null && dogRests <= 0) can.add(Act.WHISTLES);
        can.removeIf(a -> !may(a));
        if (can.isEmpty()) return;
        Act a = can.get(random.nextInt(can.size()));
        if (a == Act.WHISTLES) dogRests = ticks("dog_rests", 140);
        does(a);
    }

    private @Nullable ServerPlayer aim(ServerLevel level) {
        return at != null && level.getPlayerByUUID(at) instanceof ServerPlayer p && Blows.fair(p) ? p : foe(level);
    }

    private void gathers(ServerLevel level) {
        face(goal, 20);
        if (since == GATHER) for (Prop s : List.copyOf(sticks)) if (s.position().subtract(goal).horizontalDistance() < 1.6 && s.count == 0 && !s.flying()) {
            picks(level, s);
            break;
        }
        if (since >= GATHER + 18) rests(8);
    }

    // ---- The lantern ----

    private void opens(ServerLevel level, Vec3 at, boolean to) {
        BlockPos o = BlockPos.containing(home);
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            if (x * x + z * z > 12.5) continue;
            BlockPos p = BlockPos.containing(at.x + x, home.y - 0.5, at.z + z);
            var is = Dial.PLACE.blocks().get(p.subtract(o));
            // Firm ground is firm.
            if (is == null || !is.is(FightMobs.FIRM_MOONSTONE.get())) continue;
            level.setBlock(p, to ? Blocks.AIR.defaultBlockState() : is, 3);
        }
    }

    private void darkness(ServerLevel level) {
        for (Dark d : List.copyOf(darks)) if (d.until <= tickCount) {
            darks.remove(d);
            opens(level, d.at, false);
            level.playSound(null, d.at.x, d.at.y, d.at.z, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 2, 0.6f);
            // Nobody's shut in under it.
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.getY() > home.y - 2.2 && p.getY() < home.y - 0.05 && p.position().subtract(d.at).horizontalDistance() < 4.4) p.teleportTo(p.getX(), home.y + 0.05, p.getZ());
        }
    }

    private void hoods(ServerLevel level) {
        face(goal, 12);
        if (since == 1) {
            mark(level, Zone.disc(new Vec3(goal.x, home.y, goal.z), 3.5), HOOD);
            level.playSound(null, goal.x, goal.y, goal.z, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.HOSTILE, 3, 0.5f);
        }
        if (since % 8 == 4 && since < HOOD) {
            level.playSound(null, goal.x, goal.y, goal.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.6f, 0.5f + since * 0.01f);
            level.sendParticles(ParticleTypes.WAX_OFF, goal.x, home.y + 0.2, goal.z, 14, 1.8, 0.1, 1.8, 0);
        }
        if (since == HOOD) {
            opens(level, goal, true);
            darks.add(new Dark(goal, tickCount + ticks("dark", 160)));
            level.playSound(null, goal.x, goal.y, goal.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3, 0.5f);
            hoodRests = ticks("hood_rests", 260);
        }
        if (since >= HOOD_ENDS) rests(20);
    }

    private void tides(ServerLevel level) {
        if (since == 1) level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3, 0.7f);
        if (since == 20) level.playSound(null, blockPosition(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 3, 0.5f);
        if (since == TIDE) {
            tide = ticks("tide", 200);
            tideRests = tide + ticks("tide_rests", 400);
            for (ServerPlayer p : fighters(level)) says(p, "tide");
        }
        if (since < TIDE_ENDS) return;
        // With only that left of him he's nowhere, and then he's behind you.
        ServerPlayer p = aim(level);
        if (p == null || Integer.bitCount(entityData.get(SHOWN) & 15) > 1) {
            rests(16);
            return;
        }
        Vec3 behind = keep(p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()).scale(3.4)));
        setPos(behind.x, home.y, behind.z);
        face(p.position(), 360);
        level.playSound(null, blockPosition(), SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.HOSTILE, 2.4f, 0.7f);
        does(Act.SWINGS);
    }

    public boolean tided() {
        return tide > 0;
    }

    /** The mist's in over the dial, higher than a house. */
    private void floods(ServerLevel level) {
        tide--;
        if (tide % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, home.x, home.y + 3, home.z, 16, 8, 3, 8, 0.01);
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || p.position().subtract(home).horizontalDistance() > ROUND || p.getY() > home.y + 10) continue;
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
            // Wings are no use in it.
            if (p.isFallFlying()) p.stopFallFlying();
            if (p.getAbilities().flying && !p.hasInfiniteMaterials()) p.getAbilities().flying = false;
        }
        if (tide == 0) for (ServerPlayer p : fighters(level)) p.removeEffect(MobEffects.BLINDNESS);
    }

    private void swings(ServerLevel level) {
        boolean far = act() == Act.REACHES;
        int hits = far ? REACH : SWING;
        double out = far ? 9 : 5;
        ServerPlayer p = aim(level);
        if (since == 1) {
            mark(level, Zone.disc(position(), out), hits + 2);
            sound(SoundEvents.CHAIN_PLACE, 2.4f, far ? 0.5f : 0.7f);
        }
        if (since < hits - 6 && p != null) face(p.position(), 8);
        if (since == hits) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4f, 0.5f);
        if (since == hits + 2) {
            for (ServerPlayer q : strike(level, Zone.disc(position(), out), number(far ? "swing_far" : "swing", far ? 3 : 4), true, 0.7, 0.3)) level.playSound(null, q.blockPosition(), SoundEvents.LANTERN_HIT, SoundSource.HOSTILE, 2, 0.6f);
        }
        if (since >= hits + SWUNG) rests(far ? 26 : 20);
    }

    // ---- The rest ----

    private void points(ServerLevel level) {
        ServerPlayer p = holder(level);
        if (p == null) {
            rests(10);
            return;
        }
        at = p.getUUID();
        face(p.position(), 20);
        if (since == 1) level.playSound(null, blockPosition(), SoundEvents.FOX_SNIFF, SoundSource.HOSTILE, 2.4f, 0.8f);
        if (since % 6 == 0) level.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + 2.2, p.getZ(), 6, 0.2, 0.1, 0.2, 0);
        if (since >= POINT) does(Act.CASTS);
    }

    private void casts(ServerLevel level) {
        if (since == 1) {
            ServerPlayer p = aim(level);
            goal = p == null ? position().add(way().scale(8)) : new Vec3(p.getX(), home.y, p.getZ());
            Vec3 way = goal.subtract(position()).multiply(1, 0, 1);
            if (way.length() > 22) goal = position().add(way.normalize().scale(22));
            mark(level, Zone.lane(position(), goal, 1.4), CAST);
            sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2, 0.6f);
        }
        face(goal, 30);
        if (since == CAST) {
            sound(SoundEvents.TRIDENT_THROW.value(), 2.4f, 0.6f);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.lane(position(), goal, 1.4).tall(1, 5).holds(p)) hit(level, p, number("cast", 3), true);
            if (carries > 0) {
                carries--;
                shows(level, false);
                Vec3 at = keep(goal);
                Prop s = lays(level, position().add(way()).add(0, 4, 0));
                s.fly(at, 6, 0.4);
                s.until = tickCount + ticks("roots", 100);
            }
        }
        if (since >= CAST_ENDS) rests(18);
    }

    private void drops(ServerLevel level) {
        Vec3 on = position().add(way().scale(2.6));
        if (since == 1) {
            goal = on;
            mark(level, Zone.disc(goal, 2.5), DROP);
            sound(SoundEvents.BAMBOO_WOOD_STEP, 2.4f, 0.4f);
        }
        if (since == DROP) {
            sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.4f, 0.6f);
            Blows.ripple(level, goal, 3, 6);
            strike(level, Zone.disc(goal, 2.5), number("bundle", 6), true, 0.8, 0.3);
        }
        if (since == DROP + 4) for (ServerPlayer p : fighters(level)) if (p.distanceTo(this) < 10) says(p, "bare");
        if (since >= DROP_ENDS) rests(16);
    }

    private void hooks(ServerLevel level) {
        ServerPlayer p = aim(level);
        if (since == 1) {
            goal = p == null ? position().add(way().scale(6)) : p.position();
            sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 2.4f, 0.5f);
            mark(level, Zone.lane(position(), Zone.yaw(goal.subtract(position())), 7, 2.2), HOOK);
        }
        face(goal, 24);
        if (since == HOOK) {
            sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2.4f, 0.5f);
            boolean any = false;
            for (ServerPlayer q : level.players()) if (Blows.fair(q) && Zone.lane(position(), Zone.yaw(goal.subtract(position())), 7, 2.2).tall(1, 10).holds(q)) {
                hit(level, q, number("hook", 3), true);
                // A shield doesn't stop it catching hold.
                Vec3 to = position().add(way().scale(1.8)).subtract(q.position());
                q.setDeltaMovement(to.x * 0.24, Math.clamp(to.y * 0.2 + 0.28, -0.8, 0.5), to.z * 0.24);
                q.syncVelocity = true;
                any = true;
            }
            if (any) {
                act(Act.BUTTS);
                return;
            }
        }
        if (since >= HOOK_ENDS) rests(18);
    }

    private void butts(ServerLevel level) {
        Vec3 on = position().add(way().scale(1.6));
        if (since == 1) mark(level, Zone.disc(on, 1.8), BUTT);
        if (since == BUTT) {
            sound(SoundEvents.WOOD_HIT, 3, 0.4f);
            strike(level, Zone.disc(on, 1.8), number("butt", 3), true, 0.9, 0.3);
        }
        if (since >= BUTT_ENDS) rests(18);
    }

    /** He's nothing left to carry. */
    private void sits(ServerLevel level) {
        if (since == 1) {
            for (int q = 0; q < 4; q++) if (parts[q] > 0) entityData.set(SHOWN, entityData.get(SHOWN) | 1 << q);
            for (ServerPlayer p : fighters(level)) says(p, "sits");
            if (dog != null) dog.discard();
            dog = null;
            for (Dark d : darks) opens(level, d.at, false);
            darks.clear();
            tide = 0;
        }
        if (since < SIT - 50) return;
        if (since == SIT - 50) hangs(true);
        setPos(getX(), getY() + 0.12, getZ());
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 1, getZ(), 2, 0.6, 0.6, 0.6, 0.02);
        if (since < SIT) return;
        spills(level, "yesod_find", home.add(0, 0.5, 0), 4);
        beaten(level);
        discard();
    }
}
