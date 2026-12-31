package darktorch.garden.dim;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * The Watch (the Dark Room spec, section 17.2): a Dim that can see a monster through its own pane points at it, and your Dim raps on the glass, once
 * for each monster. It only tells: nothing is done to the monster, and nobody senses anything through a wall.
 */
final class Watch {
    private Watch() {}

    /** How far they see, in blocks; how often they look; and how many monsters are remembered. */
    static final double SEES = 12;
    static final int LOOK_EVERY = 20, REMEMBERED = 256;
    /** How far towards the glass from the middle of its cell a Dim's eyes are when it looks out. */
    private static final double EYES = 0.45;
    static final int POINTS = 60;

    /** Called every ten ticks for a window that isn't busy with a game. */
    static void think(ServerLevel level, Nook n, Household h) {
        long now = level.getGameTime();
        if (now - n.lookedOut < LOOK_EVERY) return;
        n.lookedOut = now;
        AABB room = new AABB(Vec3.atCenterOf(n.pane(n.cells().getFirst())), Vec3.atCenterOf(n.pane(n.cells().getLast()))).inflate(SEES);
        List<LivingEntity> all = level.getEntitiesOfClass(LivingEntity.class, room, e -> e instanceof Enemy && e.isAlive() && !e.isInvisible() && !h.warned.contains(e.getUUID()));
        for (LivingEntity e : all) {
            boolean seen = false;
            for (Resident r : h.each()) {
                if (r.nook != n || r.body() == null || r.body.is(Dim.ASLEEP) || r.body.is(Dim.OUTLINE) || r.body.hopping() || !sees(level, n, r.at, e)) continue;
                seen = true;
                r.body.lookAt(e.blockPosition());
                r.body.act(Dim.POINT, 0);
                r.awayUntil = Math.max(r.awayUntil, now + POINTS);
            }
            if (!seen) continue;
            h.warned.add(e.getUUID());
            if (h.warned.size() > REMEMBERED) h.warned.remove(h.warned.iterator().next());
            n.quietUntil = Math.max(n.quietUntil, now + POINTS);
            Resident yours = h.yours();
            if (yours != null && yours.nook == n && yours.body() != null) {
                // If it is somebody else who sees it, your Dim raps to have its player look up.
                if (yours.body.act() != Dim.POINT && !yours.body.hopping() && !yours.body.is(Dim.ASLEEP)) {
                    yours.body.lookAtPlayer();
                    yours.body.act(Dim.RAP, Dim.RAP_WARNS);
                }
                Hands.sound(level, n.pane(yours.at), DimSounds.WARN.get(), 0.7f);
            }
            return;
        }
    }

    /** Whether a monster can be seen from a cell: within twelve blocks, through that cell's own pane, with nothing solid between it and the glass. */
    static boolean sees(ServerLevel level, Nook n, BlockPos cell, LivingEntity e) {
        Vec3 out = Vec3.atLowerCornerOf(n.front().getUnitVec3i()), eye = Vec3.atCenterOf(cell).add(out.scale(EYES)), glass = Vec3.atCenterOf(n.pane(cell)).add(out.scale(0.5));
        for (Vec3 at : List.of(e.getEyePosition(), e.getBoundingBox().getCenter())) {
            Vec3 way = at.subtract(eye);
            double ahead = way.dot(out);
            if (ahead <= 1.05 || at.distanceTo(glass) > SEES) continue;
            Vec3 through = eye.add(way.scale(glass.subtract(eye).dot(out) / ahead));
            double aside = n.front().getAxis() == Direction.Axis.Z ? through.x - glass.x : through.z - glass.z;
            if (Math.abs(aside) > 0.5 || Math.abs(through.y - glass.y) > 0.5) continue;
            if (level.clip(new ClipContext(through.add(out.scale(0.01)), at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }
}
