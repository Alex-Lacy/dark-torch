package darktorch.garden.goat;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.darkness.DarknessField;
import darktorch.endgame.Abaddon;
import darktorch.endgame.WatchingEye;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.jspecify.annotations.Nullable;

/**
 * What counts as something bad happening to somebody, and which mark it leaves (goat concept, section 4). It counts if it kills them, or takes
 * leaves them at three hearts or fewer, or if one cause takes half their hearts before they're whole again. Lightning, the Warden and hunger always
 * count. Creative players are never hurt, so they never carry any.
 */
final class Troubles {
    private Troubles() {}

    /** Three hearts. */
    private static final float LOW = 6;
    /** How long after leaving a floor its curse may still land, in ticks. */
    private static final int SETTLES = 5;

    /** What each cause has taken from somebody since they were last at full health. */
    private static final Map<UUID, Map<Mark, Float>> SCRAPES = new HashMap<>();
    private static final Map<UUID, Float> BEFORE = new HashMap<>();
    /** The floor somebody was on last tick, and one they've just climbed out of. */
    private static final Map<UUID, Integer> ON = new HashMap<>();
    private record Climbed(int from, int to, long until) {}
    private static final Map<UUID, Climbed> CLIMBED = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener((LivingDamageEvent.Pre e) -> {
            if (e.getEntity() instanceof ServerPlayer p) BEFORE.put(p.getUUID(), p.getHealth());
        });
        bus.addListener((LivingDamageEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            Float before = BEFORE.remove(p.getUUID());
            if (before != null) hurt(p, e.getSource(), before, p.getHealth(), p.isDeadOrDying());
        });
        // Beating Abaddon leaves the wheel as surely as losing to him, on everybody who hurt him, and not only the first time.
        bus.addListener((LivingDeathEvent e) -> {
            if (!(e.getEntity() instanceof Abaddon boss) || !(boss.level() instanceof ServerLevel level)) return;
            for (ServerPlayer p : level.getServer().getPlayerList().getPlayers())
                if (boss.woundedBy(p.getUUID())) Kept.waits(p, new Kept.Trouble(Mark.WHEEL, false, p.getHealth(), p.level().getGameTime(), far(p)));
        });
    }

    static void clear() {
        SCRAPES.clear();
        BEFORE.clear();
        ON.clear();
        CLIMBED.clear();
    }

    static void left(UUID who) {
        SCRAPES.remove(who);
        BEFORE.remove(who);
        ON.remove(who);
        CLIMBED.remove(who);
    }

    /** One blow, with the health before it and after. Gives back the mark it left, or null if it didn't count. */
    static @Nullable Mark hurt(ServerPlayer p, DamageSource source, float before, float after, boolean died) {
        Mark mark = of(p, source);
        if (before >= p.getMaxHealth()) SCRAPES.remove(p.getUUID());
        if (mark == null) return null;
        Map<Mark, Float> scrape = SCRAPES.computeIfAbsent(p.getUUID(), k -> new EnumMap<>(Mark.class));
        float all = scrape.merge(mark, Math.max(0, before - after), Float::sum);
        boolean half = all >= p.getMaxHealth() / 2;
        boolean always = mark == Mark.STRUCK || mark == Mark.SCULKED || mark == Mark.HUNGRY;
        // Abaddon only counts when he's done with them, one way or the other.
        if (mark == Mark.WHEEL ? !died : !died && after > LOW && !half && !always) return null;
        // Counted, so the next scrape starts from nothing.
        scrape.remove(mark);
        Kept.waits(p, new Kept.Trouble(mark, died, after, p.level().getGameTime(), far(p)));
        return mark;
    }

    /** More than a long walk from their goats' post, or in another world altogether. With no post yet, home is where they sleep. */
    static boolean far(ServerPlayer p) {
        net.minecraft.core.GlobalPos home = Fold.of(p.level().getServer()).of(p.getUUID()).stream().map(g -> g.post).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        if (home == null) home = Homecoming.bed(p);
        return home.dimension() != p.level().dimension() || net.minecraft.world.phys.Vec3.atBottomCenterOf(home.pos()).distanceToSqr(p.position()) > Homecoming.AWAY * Homecoming.AWAY;
    }

    /** Which mark a kind of harm leaves, the first that fits, or null for none (goat spec, R35). */
    static @Nullable Mark of(ServerPlayer p, DamageSource source) {
        Entity by = source.getEntity(), with = source.getDirectEntity();
        if (by instanceof Abaddon || by instanceof WatchingEye || with instanceof Abaddon || with instanceof WatchingEye) return Mark.WHEEL;
        // What people do to each other is their own affair.
        if (by instanceof Player) return null;
        if (by instanceof Warden) return Mark.SCULKED;
        if (by instanceof Mob && darkened(p)) return Mark.DARK;
        // One of Minecraft's own goats: ours never hurts anybody.
        if (by instanceof Ravager || by instanceof IronGolem || by instanceof HoglinBase || by instanceof net.minecraft.world.entity.animal.goat.Goat) return Mark.THROWN;
        if (source.is(Tags.DamageTypes.IS_POISON) || source.is(Tags.DamageTypes.IS_WITHER)) return Mark.DIZZY;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return Mark.BLASTED;
        if (source.is(DamageTypeTags.IS_LIGHTNING)) return Mark.STRUCK;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return Mark.SHOT;
        if (source.is(DamageTypeTags.IS_FIRE)) return Mark.BURNED;
        if (source.is(DamageTypeTags.IS_DROWNING)) return Mark.DROWNED;
        if (source.is(DamageTypeTags.IS_FREEZING)) return Mark.FROZEN;
        // Not the tag: an ender pearl's in that.
        if (source.is(DamageTypes.FALL) || source.is(DamageTypes.STALAGMITE)) return Mark.FELL;
        if (source.is(DamageTypes.STARVE)) return Mark.HUNGRY;
        if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.STING)) return Mark.PRICKED;
        return by instanceof Spider ? Mark.WEBBED : by instanceof Mob ? Mark.MAULED : null;
    }

    /** In the dark of a dark torch, not counting any they carry themselves. */
    static boolean darkened(ServerPlayer p) {
        BlockPos at = BlockPos.containing(p.getEyePosition());
        return DarknessField.of(p.level()).darknessIgnoring(at.getX(), at.getY(), at.getZ(), p.getId()) > 0;
    }

    // ---- Climbing out of a floor ----

    /** Each tick: a floor's number that falls while the climb's curse is on them was climbed out of. */
    static void climbs(ServerPlayer p) {
        ServerLevel level = p.level();
        UUID id = p.getUUID();
        int now = Floors.at(level, p.position());
        Integer was = ON.put(id, now);
        if (now == Floors.NONE || !p.isAlive()) {
            ON.remove(id);
            CLIMBED.remove(id);
            return;
        }
        if (was != null && now < was) CLIMBED.put(id, new Climbed(was, now, level.getGameTime() + SETTLES));
        Climbed c = CLIMBED.get(id);
        if (c == null) return;
        // The Golden Chain can haul them up through several at once.
        boolean marked = false;
        for (int k = c.from; k > c.to; k--) {
            // Everything from the fall down is Malkuth, and climbing about in it isn't leaving it.
            if (k >= AbyssMap.FALL && c.to >= AbyssMap.FALL) continue;
            Mark mark = floor(k);
            if (mark == null || !(k == AbyssMap.DAAT ? AbyssRules.blankUntil(p) > 0 : AbyssRules.cursed(p, MobEffects.NAUSEA))) continue;
            Kept.waits(p, new Kept.Trouble(mark, false, p.getHealth(), level.getGameTime(), far(p)));
            marked = true;
        }
        if (marked || level.getGameTime() > c.until) CLIMBED.remove(id);
    }

    /** The mark of climbing out of a floor, as {@link AbyssMap} numbers them. Never Keter: there's no climbing out of it. */
    static @Nullable Mark floor(int floor) {
        return switch (floor) {
            case AbyssMap.CHOKMAH -> Mark.CHOKMAH;
            case AbyssMap.BINAH -> Mark.BINAH;
            case AbyssMap.DAAT -> Mark.DAAT;
            case AbyssMap.CHESED -> Mark.CHESED;
            case AbyssMap.GEVURAH -> Mark.GEVURAH;
            case AbyssMap.TIFERET -> Mark.TIFERET;
            case AbyssMap.NETZACH -> Mark.NETZACH;
            case AbyssMap.HOD -> Mark.HOD;
            case AbyssMap.YESOD -> Mark.YESOD;
            default -> floor >= AbyssMap.FALL && floor <= AbyssMap.MALKUTH ? Mark.MALKUTH : null;
        };
    }
}
