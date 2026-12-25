package darktorch.court;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Gevurah's court (gevurah-boss-trial.md section 0): its own damage type, judgment, which fire resistance does not stop,
 * and how its figures are read. Every "hearts" figure in the court's specs means hearts lost by a player in full
 * enchanted netherite (Protection IV on every piece), so the raw damage is worked back from that.
 */
public final class Judgment {
    private Judgment() {}

    public static final ResourceKey<DamageType> TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("judgment"));

    public static DamageSource by(ServerLevel level, @Nullable Entity direct, @Nullable Entity cause) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(TYPE), direct, cause);
    }

    /** Full netherite: armour 20, toughness 12; Protection IV on four pieces. */
    private static final float ARMOUR = 20, TOUGHNESS = 12, PROTECTION = 16;

    /** What a hit of this raw damage takes from a player in full enchanted netherite, by the game's own rules. */
    public static float through(float raw) {
        float f = 2 + TOUGHNESS / 4;
        float armour = Math.clamp(ARMOUR - raw / f, ARMOUR * 0.2f, 20f);
        return raw * (1 - armour / 25) * (1 - Math.min(PROTECTION, 20f) / 25);
    }

    /** The raw damage that takes this many hearts from a player in full enchanted netherite. */
    public static float raw(double hearts) {
        float want = (float) (hearts * 2), lo = 0, hi = 1000;
        for (int i = 0; i < 40; i++) {
            float mid = (lo + hi) / 2;
            if (through(mid) < want) lo = mid;
            else hi = mid;
        }
        return hi;
    }
}
