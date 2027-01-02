package darktorch.abyss.mob;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Balance's damage pass of 25 December (balance/floor-changes.md, Parts B and E), behind the config floorDamagePass: each number
 * has the one from before kept beside it, and the switch picks. PROVISIONAL: AL has not seen these.
 */
public final class FloorDamage {
    private FloorDamage() {}

    /** Whether the pass is on. Before the config has loaded (registration), the numbers from before. */
    public static boolean on() {
        try {
            return darktorch.ModConfigs.FLOOR_DAMAGE_PASS.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    /** The number before the pass, or after it. */
    public static float pick(float before, float after) {
        return on() ? after : before;
    }

    public static double pick(double before, double after) {
        return on() ? after : before;
    }

    /** An ordinary mob's attack damage and health, before and after (health 0 where unchanged). */
    private record Change(double hit, double hitNow, double health, double healthNow) {}

    private static final Map<Supplier<? extends EntityType<?>>, Change> TABLE = new java.util.LinkedHashMap<>();

    private static void hit(Supplier<? extends EntityType<?>> type, double before, double after) {
        TABLE.put(type, new Change(before, after, 0, 0));
    }

    private static void hit(Supplier<? extends EntityType<?>> type, double before, double after, double healthBefore, double healthAfter) {
        TABLE.put(type, new Change(before, after, healthBefore, healthAfter));
    }

    static {
        hit(ChokmahMobs.ZOMBIE, 3, 6);
        // Twice its zombie (Part X).
        hit(ChokmahMobs.BACKSTABBER, 6, 12);
        hit(BinahMobs.ZOMBIE, 8, 10);
        hit(BinahMobs.DROWNED, 8, 10);
        hit(BinahMobs.SHROUD, 6, 10);
        hit(ChesedMobs.ZOMBIE, 7, 10);
        hit(ChesedMobs.SPIDER, 5, 8);
        hit(GevurahMobs.HUSK, 7, 14);
        hit(GevurahMobs.GREMLIN, 7, 14);
        hit(() -> TiferetMobs.TWINS.get(Twin.Role.DIOSCURUS).get(), 12, 17);
        hit(() -> TiferetMobs.TWINS.get(Twin.Role.SPEAR).get(), 8, 14);
        hit(() -> TiferetMobs.TWINS.get(Twin.Role.HOUND).get(), 6, 10);
        hit(() -> TiferetMobs.TWINS.get(Twin.Role.SHIELD).get(), 5, 10);
        hit(NetzachMobs.HUSK, 8, 14);
        hit(NetzachMobs.WEAVER, 8, 14);
        hit(NetzachMobs.MIMIC, 7, 17);
        hit(NetzachMobs.HOLLOW, 6, 8);
        hit(YesodMobs.SELENITE, 9, 22, 36, 60);
        hit(YesodMobs.CRAB, 6, 17, 30, 40);
        hit(YesodMobs.ENDERMAN, 7, 17);
        hit(YesodMobs.HARE, 6, 10);
        hit(YesodMobs.IVORY_HARE, 7, 12);
        hit(YesodMobs.IVORY_SELENITE, 9, 22, 40, 64);
        hit(YesodMobs.MARE, 4, 10);
        hit(YesodMobs.EEL, 3, 6);
        // Part E, Malkuth (its arrows and the Pitch Creeper's burst are set where they happen).
        hit(darktorch.abyss.kin.MalkuthMobs.LAMP_BEARER, 11, 22);
        hit(darktorch.abyss.kin.MalkuthMobs.TORCH_EATER, 13, 22);
        hit(darktorch.abyss.kin.MalkuthMobs.SHADE_SPIDER, 10, 17, 34, 50);
        hit(darktorch.abyss.kin.MalkuthMobs.DARK_WALKER, 16, 27);
        hit(darktorch.abyss.kin.MalkuthMobs.NIGHT_HAG, 12, 17);
        hit(darktorch.abyss.kin.MalkuthMobs.CINDER_MITE, 3, 6);
        // Its own animals: my numbers, set beside the ones above. Balance has not been over them.
        hit(darktorch.abyss.kin.MalkuthBeasts.JACKAL, 8, 13);
        hit(darktorch.abyss.kin.MalkuthBeasts.ARROW_SNAKE, 14, 22);
        hit(darktorch.abyss.kin.MalkuthBeasts.HAIRY_ONE, 12, 20);
    }

    /** What an archer's arrow is worth at its ordinary speed: two thirds of its floor's hit (Part Y). Chokmah's stay the game's own. */
    private static void shot(AbstractArrow arrow) {
        if (!on() || !(arrow.getOwner() instanceof AbstractSkeleton archer) || ChesedMobs.bolt(arrow)) return;
        EntityType<?> by = archer.getType();
        if (by == BinahMobs.SKELETON.get() || by == ChesedMobs.SKELETON.get() || by == ChesedMobs.STRAY.get() || by == ChesedMobs.UNSEEN.get()) arrow.setBaseDamage(4.3);
        else if (by == GevurahMobs.ARCHER.get()) arrow.setBaseDamage(5.6);
    }

    public static void register(IEventBus bus) {
        bus.addListener(FloorDamage::joined);
    }

    private static Map<EntityType<?>, Change> resolved;

    private static Map<EntityType<?>, Change> table() {
        if (resolved == null) {
            Map<EntityType<?>, Change> m = new HashMap<>();
            TABLE.forEach((k, v) -> m.put(k.get(), v));
            resolved = m;
        }
        return resolved;
    }

    /** For tests and the report: a mob's attack damage as the pass sets it now, or -1 if the pass doesn't touch it. */
    public static double hitFor(EntityType<?> type) {
        Change c = table().get(type);
        return c == null ? -1 : on() ? c.hitNow : c.hit;
    }

    private static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)) return;
        if (event.getEntity() instanceof AbstractArrow arrow) shot(arrow);
        if (!(event.getEntity() instanceof Mob m)) return;
        apply(m);
    }

    /** Sets a mob's numbers from the table, either way the switch is. */
    public static void apply(LivingEntity m) {
        Change c = table().get(m.getType());
        if (c == null) return;
        boolean on = on();
        AttributeInstance hit = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (hit != null) hit.setBaseValue(on ? c.hitNow : c.hit);
        if (c.health > 0) {
            AttributeInstance most = m.getAttribute(Attributes.MAX_HEALTH);
            if (most != null) {
                boolean full = m.getHealth() >= m.getMaxHealth() - 0.01f;
                most.setBaseValue(on ? c.healthNow : c.health);
                if (full || m.getHealth() > m.getMaxHealth()) m.setHealth(m.getMaxHealth());
            }
        }
    }
}
