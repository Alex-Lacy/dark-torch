package darktorch.abyss.mob;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;

/**
 * Minecraft's own setup sometimes sits a baby zombie on a chicken and a skeleton on a spider. Those are plain vanilla
 * animals, and none belongs on our floors, so our zombies and spiders come without them. A zombie's chance of being a
 * baby is left as it was.
 */
public final class Riders {
    private Riders() {}

    /** What to hand a zombie's setup so it never looks for a chicken. */
    public static SpawnGroupData zombie(ServerLevelAccessor level, @Nullable SpawnGroupData group) {
        if (group == null) return new Zombie.ZombieGroupData(Zombie.getSpawnAsBabyOdds(level.getRandom()), false);
        if (group instanceof Zombie.ZombieGroupData z && z.canSpawnJockey) return new Zombie.ZombieGroupData(z.isBaby, false);
        return group;
    }

    /** Takes off the vanilla skeleton a spider's setup may have put on it. */
    public static void spider(Spider spider) {
        for (Entity rider : List.copyOf(spider.getPassengers())) if (rider.getType() == EntityTypes.SKELETON) rider.discard();
    }
}
