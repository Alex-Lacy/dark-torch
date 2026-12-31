package darktorch.garden.makeshift.life.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What anybody might have on their screen just now, so that nothing is seen to come out of nowhere. */
final class Views {
    private Views() {}

    /** Farther than this nobody is sent anything in the Abyss, in blocks. */
    private static final double FAR = 160;
    /** The cosine of 100 degrees: no screen shows as much as a quarter turn either way, however wide it is set and however fast they are running. */
    private static final double BEHIND = Math.cos(Math.toRadians(100));

    /** Three blocks on top of each other, from the lowest. */
    static AABB three(BlockPos lowest) {
        return new AABB(lowest).expandTowards(0, 2, 0);
    }

    /** Whether any of a box is before anyone's eyes. What is behind a wall counts as seen: a step to the side would show it. */
    static boolean sees(ServerLevel level, AABB box) {
        for (ServerPlayer p : level.players()) if (sees(p, box)) return true;
        return false;
    }

    static boolean sees(Player p, AABB box) {
        Vec3 eye = p.getEyePosition(), looks = p.getViewVector(1);
        if (box.distanceToSqr(eye) > FAR * FAR) return false;
        if (box.contains(eye)) return true;
        for (int i = 0; i < 8; i++) {
            Vec3 way = new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ).subtract(eye);
            if (way.normalize().dot(looks) > BEHIND) return true;
        }
        return false;
    }
}
