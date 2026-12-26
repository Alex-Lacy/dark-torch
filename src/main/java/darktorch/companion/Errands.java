package darktorch.companion;

import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Where the Eleventh goes when it has nothing else on: from one thing to look at to the next, round about where its
 * owner is. Every place is picked in the world and stays put, whichever way its owner turns. When they go off somewhere
 * it comes along after them, off to one side, and then goes back to its own affairs.
 */
final class Errands {
    /** What draws it, besides anything that grows ripe or flowers. */
    private static final Set<Block> CURIOSITIES = Set.of(Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.CHEST, Blocks.BARREL, Blocks.BOOKSHELF, Blocks.JUKEBOX, Blocks.NOTE_BLOCK,
            Blocks.BELL, Blocks.CAMPFIRE, Blocks.LANTERN, Blocks.BEE_NEST, Blocks.BEEHIVE, Blocks.ENCHANTING_TABLE, Blocks.ANVIL, Blocks.BREWING_STAND, Blocks.FLOWER_POT, Blocks.PUMPKIN, Blocks.MELON, Blocks.DECORATED_POT, Blocks.LODESTONE);
    /** How near its owner's face it goes, unless it comes to see them. */
    private static final double ROOM = 4;
    private static final int GIVES_UP = 240, STUCK = 30;

    /** Where to go this tick, what to look at, and how fast. */
    record Way(Vec3 to, Vec3 look, double speed) {}

    private final Eleventh pet;
    private @Nullable Vec3 at, sight, beside;
    private @Nullable Entity watching;
    private int stays, going, turnIn;
    /** The nearest it has been to where it is going, and when it last got nearer. */
    private double nearest;
    private int nearer;
    private double pace = 0.2;
    private boolean behind, seeing, through;

    Errands(Eleventh pet) {
        this.pet = pet;
    }

    /** Off to something new. */
    void drop() {
        at = null;
        watching = null;
        seeing = through = false;
    }

    /** Whether it is on its way after an owner who has gone off. */
    boolean behind() {
        return behind;
    }

    /** Whether walls are no matter to it: after its owner, or out of a place that is shut. */
    boolean through() {
        return behind || through;
    }

    private double range(boolean abyss) {
        double r = switch (pet.mind().keeps) { case "near" -> 9; case "far" -> 30; default -> 18; };
        return abyss ? Math.min(r, 14) : r;
    }

    Way step(ServerLevel level, ServerPlayer p, boolean abyss) {
        double far = Math.sqrt(pet.distanceToSqr(p)), range = range(abyss);
        if (far > range * 1.6) {
            if (!behind) drop();
            behind = true;
        } else if (far < range * 0.6) behind = false;
        if (behind) return along(p, far);
        // Somebody who comes to stand where it is, or is going, has the place to themselves.
        if (at != null && !seeing && at.distanceToSqr(p.getEyePosition()) < 2.2 * 2.2) at = null;
        if (at == null) choose(level, p, range);
        if (at == null) return new Way(pet.position(), p.getEyePosition(), 0.2);
        Vec3 look = watching != null && watching.isAlive() ? watching.getEyePosition() : sight == null ? at : sight;
        if (pet.position().distanceToSqr(at) > 0.8 * 0.8 && stays > 0) {
            double left = pet.position().distanceTo(at);
            if (left < nearest - 0.15) {
                nearest = left;
                nearer = going;
            }
            // Something is in its way, or it doesn't fit in there. It doesn't hang about pushing at it, least of all in somebody's face.
            if (++going > GIVES_UP || going - nearer > (through ? 2 * STUCK : STUCK)) drop();
            Vec3 to = at == null ? pet.position() : at;
            return new Way(to, pet.position().distanceToSqr(to) > 9 ? to : look, pace);
        }
        Vec3 here = at.add(0, Math.sin(pet.tickCount * 0.09) * 0.07, 0);
        if (--stays <= 0) drop();
        return new Way(here, look, pace);
    }

    /** After its owner, by a line of its own beside theirs. */
    private Way along(ServerPlayer p, double far) {
        RandomSource random = pet.getRandom();
        if (beside == null || --turnIn < 0) {
            double a = random.nextDouble() * Mth.TWO_PI, out = 4 + random.nextDouble() * 3;
            beside = new Vec3(Math.cos(a) * out, 2 + random.nextDouble() * 1.5, Math.sin(a) * out);
            turnIn = 80 + random.nextInt(100);
        }
        Vec3 to = p.position().add(beside);
        return new Way(to, to, Mth.clamp(far * 0.03, 0.36, 2));
    }

    private void choose(ServerLevel level, ServerPlayer p, double range) {
        RandomSource random = pet.getRandom();
        going = nearer = 0;
        nearest = 1e9;
        pace = 0.14 + random.nextDouble() * 0.16;
        stays = 40 + random.nextInt(pet.nature() == Nature.DREAMY ? 260 : 130);
        int fond = pet.mind().friendship(p.getUUID(), p.getUUID());
        if (random.nextInt(fond >= 70 ? 6 : fond >= 40 ? 12 : 24) == 0) {
            // It comes to see how you are, and the fonder it is the longer it stays.
            Vec3 off = pet.position().subtract(p.position()).multiply(1, 0, 1);
            Vec3 to = p.position().add((off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize()).scale(2.8)).add(0, 1.3, 0);
            if (free(level, to)) {
                at = to;
                watching = p;
                seeing = true;
                pace = 0.28;
                stays = fond >= 70 ? 120 : 50;
                return;
            }
        }
        if (random.nextInt(5) == 0 && animal(level, p, range)) return;
        if (random.nextInt(5) < 3 && thing(level, p, range)) return;
        // Shut in with its owner, it finds its way out through some chink or other.
        for (int k = 0; k < 40; k++) {
            through = k >= 24;
            double a = random.nextDouble() * Mth.TWO_PI, out = ROOM + 1 + random.nextDouble() * (range - ROOM - 1);
            Vec3 to = height(level, p.getX() + Math.cos(a) * out, p.getY(), p.getZ() + Math.sin(a) * out);
            if (!(through ? free(level, to) : clearWay(level, to)) || inTheWay(p, to)) continue;
            at = to;
            sight = to.add(Math.cos(a) * 6, -0.6, Math.sin(a) * 6);
            return;
        }
        // It settles for wherever there is room.
        through = false;
        at = pet.position();
        sight = at.add(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5);
        if (inTheWay(p, at)) at = at.add(pet.position().subtract(p.getEyePosition()).multiply(1, 0, 1).normalize().scale(1.5));
        stays = 30;
    }

    /** A little above whatever ground there is, or now and then well up, to look about. */
    private Vec3 height(ServerLevel level, double x, double y, double z) {
        RandomSource random = pet.getRandom();
        double up = random.nextInt(7) == 0 ? 5 + random.nextInt(5) : 0.4 + random.nextDouble() * 1.8;
        BlockPos b = BlockPos.containing(x, y + 4, z);
        for (int k = 0; k < 14; k++) {
            BlockPos under = b.below(k + 1);
            if (level.isLoaded(under) && level.getBlockState(b.below(k)).getCollisionShape(level, b.below(k)).isEmpty() && !level.getBlockState(under).getCollisionShape(level, under).isEmpty()) return new Vec3(x, under.getY() + 1 + up, z);
        }
        // Nothing under it: over a drop it keeps about level with its owner.
        return new Vec3(x, y + 0.5 + random.nextDouble() * 2, z);
    }

    private boolean animal(ServerLevel level, ServerPlayer p, double range) {
        List<Animal> all = level.getEntitiesOfClass(Animal.class, p.getBoundingBox().inflate(range), LivingEntity::isAlive);
        if (all.isEmpty()) return false;
        Animal a = all.get(pet.getRandom().nextInt(all.size()));
        return looksAt(level, p, a.getEyePosition(), a);
    }

    private boolean thing(ServerLevel level, ServerPlayer p, double range) {
        RandomSource random = pet.getRandom();
        for (int k = 0; k < 160; k++) {
            int r = (int) range;
            BlockPos b = p.blockPosition().offset(random.nextInt(2 * r + 1) - r, random.nextInt(8) - 3, random.nextInt(2 * r + 1) - r);
            if (!level.isLoaded(b)) continue;
            BlockState s = level.getBlockState(b);
            if (!CURIOSITIES.contains(s.getBlock()) && !darktorch.abyss.FloorChestBlock.is(s) && !s.is(BlockTags.FLOWERS) && !(s.getBlock() instanceof CropBlock) && !(Work.ore(s) && Work.open(level, b))) continue;
            if (looksAt(level, p, Vec3.atCenterOf(b), null)) return true;
        }
        return false;
    }

    /** Up close to something, from the side it comes from. */
    private boolean looksAt(ServerLevel level, ServerPlayer p, Vec3 what, @Nullable Entity who) {
        Vec3 off = pet.position().subtract(what).multiply(1, 0, 1);
        Vec3 to = what.add((off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize()).scale(1.4)).add(0, 0.1, 0);
        if (!clearWay(level, to) || inTheWay(p, to)) return false;
        at = to;
        sight = what;
        watching = who;
        return true;
    }

    /** Whether that's in somebody's face: close to it, or close to what they are looking at from near by. */
    private static boolean inTheWay(ServerPlayer p, Vec3 to) {
        Vec3 way = to.add(0, 0.3, 0).subtract(p.getEyePosition());
        double far = way.length();
        return far < ROOM || far < 8 && p.getLookAngle().dot(way) / far > 0.9;
    }

    /** Whether there is room for all of it there, in a part of the world where things move. Beyond that it would stop dead. */
    private boolean free(ServerLevel level, Vec3 to) {
        BlockPos b = BlockPos.containing(to);
        return level.isLoaded(b) && level.isPositionEntityTicking(b) && level.getFluidState(b).isEmpty() && level.noCollision(pet, pet.getBoundingBox().move(to.subtract(pet.position())));
    }

    private boolean clearWay(ServerLevel level, Vec3 to) {
        return free(level, to) && level.clip(new ClipContext(pet.getEyePosition(), to.add(0, 0.3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, pet)).getType() == HitResult.Type.MISS;
    }
}
