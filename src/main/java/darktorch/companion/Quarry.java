package darktorch.companion;

import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Whom the Eleventh means to go for, when it is asked to attack. */
final class Quarry {
    private Quarry() {}

    static final double REACH = 32;
    private static final Set<String> STRIKES = Set.of("attack", "kill", "fight", "hit", "bite", "hunt", "slay"), HIMSELF = Set.of("me", "myself");

    /** Whether a line asks it to go for somebody, rather than to help or protect. */
    static boolean asked(List<String> line) {
        return line.stream().anyMatch(STRIKES::contains);
    }

    /** "Attack me!" */
    static boolean owner(List<String> line) {
        for (int i = 0; i + 1 < line.size(); i++) if (STRIKES.contains(line.get(i)) && HIMSELF.contains(line.get(i + 1))) return true;
        return false;
    }

    static String name(LivingEntity e) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
    }

    /** The nearest creature of a kind that is named in this, or a player, or null. */
    static @Nullable LivingEntity named(ServerLevel level, ServerPlayer p, List<String> line) {
        String said = " " + String.join(" ", line) + " ";
        LivingEntity best = null;
        int length = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH), e -> e != p && e.isAlive() && !(e instanceof Eleventh))) {
            String kind = e instanceof ServerPlayer q ? String.join(" ", Hearing.split(q.getGameProfile().name())) : name(e).replace('_', ' ');
            if (kind.isEmpty() || !said.contains(" " + kind + " ") && !said.contains(" " + kind + "s ") && !(kind.endsWith("man") && said.contains(" " + kind.substring(0, kind.length() - 3) + "men "))) continue;
            // "Zombie villager" isn't "villager".
            if (best == null || kind.length() > length || kind.length() == length && e.distanceToSqr(p) < best.distanceToSqr(p)) best = e;
            length = Math.max(length, kind.length());
        }
        return best;
    }

    /** Whom its owner is looking at. */
    static @Nullable LivingEntity pointedAt(ServerLevel level, ServerPlayer p) {
        LivingEntity best = null;
        double least = 0.97;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH), e -> e != p && e.isAlive() && !(e instanceof Eleventh))) {
            Vec3 way = e.getBoundingBox().getCenter().subtract(p.getEyePosition());
            double at = p.getLookAngle().dot(way.normalize());
            if (at > least && p.hasLineOfSight(e)) {
                least = at;
                best = e;
            }
        }
        return best;
    }

    /** The nearest monster. */
    static @Nullable LivingEntity monster(ServerLevel level, ServerPlayer p) {
        Mob best = null;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(REACH), m -> m instanceof Enemy && m.isAlive()))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        return best;
    }

    /** Whether it may be hurt at all: nobody's pet, nothing with a name, and a player only where players may fight. */
    static boolean fair(LivingEntity e, ServerPlayer owner) {
        if (e instanceof ServerPlayer q) return q != owner && owner.canHarmPlayer(q) && !q.isCreative() && !q.isSpectator();
        return e instanceof Mob && !(e instanceof Eleventh) && !e.hasCustomName() && !(e instanceof OwnableEntity o && o.getOwnerReference() != null);
    }
}
