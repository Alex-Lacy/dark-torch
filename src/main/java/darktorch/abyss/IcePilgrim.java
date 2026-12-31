package darktorch.abyss;

import com.mojang.math.Transformation;
import darktorch.compat.Claims;
import darktorch.mixin.BlockDisplayAccessor;
import darktorch.mixin.DisplayAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * The pilgrim in the ice, thawed (AL, 31 December: "it gives you a little something simple but nice and does a little dance/animation and poof,
 * disappears"; breakable-finds/chesed-comments-spec.md). It's a small find made of display pieces, and while it dances it's those that move.
 * One of its parts keeps the time. If the land goes away partway, it's at its end when it comes back, and it never gives twice.
 */
public final class IcePilgrim {
    static final String FIND = "chesed_ice_pilgrim";
    /** On every one of its parts once it has begun, so that no blow counts. */
    private static final String THAWING = "darktorch.thawing";
    /** How long the ice takes to go, when the dance starts, when the gift comes and when it's gone, in ticks. */
    public static final int MELTS = 80, DANCES = 110, GIVES = 196, GONE = 218;
    /** How near warmth must be, how near somebody must be for it to matter, and how near a flame makes it drip, in blocks. */
    private static final int WARM = 2, NEAR = 16, DRIPS = 4;
    /** How often its pieces are moved, in ticks. */
    private static final int STEP = 2;

    private record Piece(Display.BlockDisplay shown, Vec3 middle, Quaternionf turn, Vector3f size, boolean ice, Limb limb) {}

    private enum Limb { LEGS, BODY, HEAD, LEFT, RIGHT }

    /** How it stands at one moment: turned (and how far leant to one side), moved to its own left and up, bowed, its head tipped, and its arms out, in degrees and blocks. */
    record Pose(double turn, double lean, double aside, double up, double bow, double nod, double arms) {}

    private final List<Piece> pieces = new ArrayList<>();
    /** The middle of it where it meets the ground, which way it first faces, and which way it's to face, in radians. */
    private final Vec3 foot;
    private final double faced;
    private double faces;

    private IcePilgrim(Vec3 foot, double faced) {
        this.foot = foot;
        this.faced = faced;
        faces = faced;
    }

    // ---- What starts it ----

    static boolean is(FindPart part) {
        return part.find().equals(FIND);
    }

    static boolean thawing(FindPart part) {
        return part.thaw > 0 || part.entityTags().contains(THAWING);
    }

    /** Somebody holds something to it. True if that was a flame, whether or not it did anything. */
    static boolean touched(ServerLevel level, FindPart part, ServerPlayer p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        boolean torch = held.is(Items.TORCH) || held.is(Items.SOUL_TORCH), flint = held.is(Items.FLINT_AND_STEEL), charge = held.is(Items.FIRE_CHARGE);
        if (!torch && !flint && !charge) return false;
        if (thawing(part) || !FindBreaks.mayBreak(level, p, part) || !starts(level, part)) return true;
        if (flint) held.hurtAndBreak(1, p, hand.asEquipmentSlot());
        if (charge) held.consume(1, p);
        level.playSound(null, part.blockPosition(), charge ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.7f, 1);
        return true;
    }

    /** Called now and then for each of its parts while it's in the ice: it drips by a flame in somebody's hand, and goes by a fire. */
    static void waits(ServerLevel level, FindPart part) {
        AABB all = part.bounds();
        Player by = level.getNearestPlayer(all.getCenter().x, all.getCenter().y, all.getCenter().z, NEAR, false);
        if (by == null) return;
        if (all.inflate(DRIPS).intersects(by.getBoundingBox()) && (flame(by.getMainHandItem()) || flame(by.getOffhandItem()))) {
            AABB b = part.getBoundingBox();
            level.sendParticles(ParticleTypes.DRIPPING_WATER, b.getCenter().x, b.getCenter().y, b.getCenter().z, 2, b.getXsize() / 2, b.getYsize() / 3, b.getZsize() / 2, 0);
        }
        if (part.tickCount % 20 >= 10) return;
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(all.minX, all.minY, all.minZ).offset(-WARM, -WARM, -WARM), BlockPos.containing(all.maxX, all.maxY, all.maxZ).offset(WARM, WARM, WARM))) {
            if (!level.isLoaded(q)) continue;
            BlockState s = level.getBlockState(q);
            if (!s.is(BlockTags.FIRE) && !s.getFluidState().is(FluidTags.LAVA) && !CampfireBlock.isLitCampfire(s)) continue;
            if (!Claims.claimed(level, part.blockPosition()) && !Paradise.kept(level, part.blockPosition())) starts(level, part);
            return;
        }
    }

    private static boolean flame(ItemStack s) {
        return s.is(Items.TORCH) || s.is(Items.SOUL_TORCH) || s.is(Items.LANTERN) || s.is(Items.SOUL_LANTERN) || s.is(Items.FLINT_AND_STEEL) || s.is(Items.FIRE_CHARGE);
    }

    /** Begins it, with this part to keep the time. False if it has begun already, or some of it isn't here. */
    public static boolean starts(ServerLevel level, FindPart part) {
        if (!is(part) || thawing(part)) return false;
        String tag = FindBreaks.tagOf(part.id());
        List<Display.BlockDisplay> shown = level.getEntitiesOfClass(Display.BlockDisplay.class, part.bounds().inflate(0.5), e -> e.entityTags().contains(tag));
        IcePilgrim it = of(shown);
        if (it == null) return false;
        for (FindPart f : level.getEntitiesOfClass(FindPart.class, part.bounds().inflate(0.5), f -> f.entityTags().contains(tag))) f.addTag(THAWING);
        part.dance = it;
        part.thaw = 1;
        return true;
    }

    /** Its pieces, sorted into limbs by where they are on it. Null if its body, head or hands aren't there. */
    private static @Nullable IcePilgrim of(List<Display.BlockDisplay> shown) {
        Display.BlockDisplay body = null;
        List<Vec3> hands = new ArrayList<>();
        for (Display.BlockDisplay d : shown) {
            Transformation t = DisplayAccessor.darktorch$transformation(d.getEntityData());
            if (block(d).is(Blocks.STRIPPED_OAK_WOOD)) hands.add(d.position());
            else if (block(d).is(Blocks.WOOL.gray()) && Math.abs(t.scale().y() - 0.62f) < 0.01f) body = d;
        }
        if (body == null || hands.size() != 2) return null;
        Vec3 to = hands.get(0).add(hands.get(1)).scale(0.5).subtract(body.position());
        // Its feet are 0.69 under the middle of its body.
        IcePilgrim it = new IcePilgrim(body.position().add(0, -0.69, 0), Math.atan2(to.x, to.z));
        for (Display.BlockDisplay d : shown) {
            Transformation t = DisplayAccessor.darktorch$transformation(d.getEntityData());
            BlockState b = block(d);
            boolean ice = b.is(Blocks.ICE) || b.is(Blocks.STAINED_GLASS.lightBlue());
            Vec3 on = d.position().subtract(it.foot).yRot((float) -it.faced);
            Limb limb = on.y < 0.55 ? Limb.LEGS : on.y > 1 ? Limb.HEAD : d == body ? Limb.BODY : on.x > 0 ? Limb.LEFT : Limb.RIGHT;
            it.pieces.add(new Piece(d, d.position(), new Quaternionf(t.leftRotation()), new Vector3f(t.scale()), ice, limb));
        }
        return it;
    }

    private static BlockState block(Display.BlockDisplay d) {
        return ((BlockDisplayAccessor) d).darktorch$block();
    }

    // ---- Each tick of it ----

    static void tick(ServerLevel level, FindPart part) {
        IcePilgrim it = part.dance;
        int t = part.thaw++;
        if (it == null || t >= GONE) {
            ends(level, part);
            return;
        }
        Vec3 c = it.foot.add(0, 0.8, 0);
        if (t < MELTS) {
            if (t % 4 == 0) level.sendParticles(ParticleTypes.DRIPPING_WATER, c.x, c.y, c.z, 6, 0.45, 0.6, 0.45, 0);
            if (t % 10 == 0) level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.6, c.z, 2, 0.3, 0.3, 0.3, 0.01);
            if (t % 16 == 1) level.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.6f, 1.2f + t * 0.006f);
        } else if (t == MELTS) {
            for (Piece p : it.pieces) if (p.ice) p.shown.discard();
            level.playSound(null, c.x, c.y, c.z, SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 1, 0.9f);
            level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y + 0.3, c.z, 24, 0.3, 0.5, 0.3, 0.04);
            Player to = level.getNearestPlayer(c.x, c.y, c.z, NEAR, false);
            if (to != null) it.faces = Math.atan2(to.getX() - c.x, to.getZ() - c.z);
        } else if (t == DANCES + 10 || t == DANCES + 24 || t == DANCES + 42) level.playSound(null, c.x, c.y, c.z, SoundEvents.SNOW_STEP, SoundSource.BLOCKS, 0.8f, 1.1f);
        else if (t == GIVES) it.gives(level, part);
        if (t % STEP == 0) it.shows(t + STEP);
    }

    /** What it does with itself, by the time since it began. Visuals' to shape: nothing but this says how it moves. */
    static Pose pose(double t) {
        // Out of its huddle, and the snow shaken off.
        double wakes = ease((t - MELTS) / 14), shakes = t > MELTS + 10 && t < DANCES ? Math.sin((t - MELTS - 10) * 1.5) * 6 * (1 - ease((t - MELTS - 18) / 12)) : 0, d = t - DANCES;
        // A step to each side, a hop, once round, and a deep bow.
        double aside = 0.32 * bump(d, 0, 20) - 0.32 * bump(d, 14, 34), up = 0.09 * (bump(d, 2, 10) + bump(d, 16, 26)) + 0.34 * bump(d, 34, 46) + 0.12 * bump(d, 48, 66);
        double round = 360 * ease((d - 48) / 20), lean = 9 * bump(d, 0, 18) - 9 * bump(d, 14, 34) + shakes, bow = 62 * (ease((d - 72) / 14) - ease((d - 98) / 10));
        double arms = 55 * (bump(d, 0, 20) + bump(d, 14, 34)) + 80 * bump(d, 32, 48) + 65 * bump(d, 46, 72) + 25 * bump(d, 72, 108);
        return new Pose(round, lean, aside, up, bow, 14 * (1 - wakes) - 14 + 20 * bump(d, 72, 108), arms);
    }

    private static double ease(double t) {
        double x = Mth.clamp(t, 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** Up from nothing and back, between two moments. */
    private static double bump(double t, double from, double to) {
        return t <= from || t >= to ? 0 : Math.pow(Math.sin((t - from) / (to - from) * Math.PI), 1.3);
    }

    private void shows(int t) {
        double melted = ease((double) t / MELTS);
        Pose p = pose(t);
        double turned = Mth.wrapDegrees(Math.toDegrees(faces - faced)) * ease((t - MELTS) / 20.0) + p.turn;
        // In its own frame, facing south: turned about its feet, then its upper half bent at the waist, then each limb at its joint.
        Quaternionf whole = new Quaternionf().rotationY((float) (faced + Math.toRadians(turned))).rotateZ((float) Math.toRadians(p.lean));
        Quaternionf bent = new Quaternionf().rotationX((float) Math.toRadians(p.bow));
        for (Piece it : pieces) {
            if (it.shown.isRemoved()) continue;
            Vec3 middle = it.middle;
            Quaternionf turn = new Quaternionf(it.turn);
            Vector3f size = new Vector3f(it.size);
            if (it.ice) {
                // It goes down as it goes.
                size.mul((float) Math.max(0.001, 1 - melted));
                middle = middle.add(0, -it.size.y / 2 * melted, 0);
            } else {
                Quaternionf home = new Quaternionf().rotationY((float) -faced);
                Vector3f at = home.transform(middle.subtract(foot).toVector3f());
                turn.premul(home);
                if (it.limb != Limb.LEGS) {
                    if (it.limb == Limb.HEAD) about(at, turn, new Vector3f(0, 1, 0), new Quaternionf().rotationX((float) Math.toRadians(p.nod)));
                    else if (it.limb != Limb.BODY) {
                        int side = it.limb == Limb.LEFT ? 1 : -1;
                        about(at, turn, new Vector3f(side * 0.23f, 0.9f, 0.05f), new Quaternionf().rotationZ((float) Math.toRadians(side * p.arms)));
                    }
                    about(at, turn, new Vector3f(0, 0.45f, 0), bent);
                }
                about(at, turn, new Vector3f(), whole);
                Vector3f moved = new Quaternionf().rotationY((float) (faced + Math.toRadians(turned - p.turn))).transform(new Vector3f((float) p.aside, (float) p.up, 0));
                middle = foot.add(at.x + moved.x, at.y + moved.y, at.z + moved.z);
            }
            Vector3f from = turn.transform(new Vector3f(size).mul(-0.5f)).add(middle.subtract(it.shown.position()).toVector3f());
            DisplayAccessor d = (DisplayAccessor) it.shown;
            d.darktorch$over(STEP);
            d.darktorch$after(0);
            d.darktorch$transform(new Transformation(from, turn, size, new Quaternionf()));
        }
    }

    private static void about(Vector3f at, Quaternionf turn, Vector3f joint, Quaternionf by) {
        by.transform(at.sub(joint)).add(joint);
        turn.premul(by);
    }

    // ---- The end of it ----

    private void gives(ServerLevel level, FindPart part) {
        if (part.gave) return;
        part.gave = true;
        gift(level, foot.add(Math.sin(faces) * 0.5, 0.6, Math.cos(faces) * 0.5), new Vec3(Math.sin(faces) * 0.16, 0.2, Math.cos(faces) * 0.16));
    }

    private static void gift(ServerLevel level, Vec3 at, Vec3 toward) {
        for (ItemStack s : FindBreaks.loot(level, FIND + "_thawed", at, null)) {
            ItemEntity item = new ItemEntity(level, at.x, at.y, at.z, s, toward.x, toward.y, toward.z);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 0.8f);
    }

    /** Its gift, if it hasn't given it, and a puff, and it's gone. Also how it ends if its ground goes, or the land did. */
    static void ends(ServerLevel level, FindPart part) {
        Vec3 at = part.bounds().getCenter();
        boolean gave = part.gave;
        if (!FindBreaks.goes(level, part)) return;
        if (!gave) gift(level, at, new Vec3(0, 0.2, 0));
        level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 24, 0.3, 0.5, 0.3, 0.03);
        level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 30, 0.35, 0.6, 0.35, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.2f, 1.1f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 0.8f, 1.2f);
    }
}
