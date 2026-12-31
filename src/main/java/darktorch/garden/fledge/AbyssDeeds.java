package darktorch.garden.fledge;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Eden;
import darktorch.abyss.Paradise;
import darktorch.abyss.Slabs;
import darktorch.abyss.kin.MoonDog;
import darktorch.abyss.mob.ChokmahMobs;
import darktorch.abyss.mob.Disputer;
import darktorch.abyss.mob.GreatScales;
import darktorch.abyss.mob.Hydra;
import darktorch.abyss.mob.HydraHead;
import darktorch.abyss.mob.Unicorn;
import darktorch.court.Court;
import darktorch.fight.ChainedDragon;
import darktorch.fight.FightMobs;
import darktorch.fight.WeepingMother;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * What there is to do on each floor of the Abyss that gives a bird its tail (spec 3.4). The floors themselves know nothing of birds. Three of their bosses die
 * as anything does, and {@link Deeds} hears of it. The rest end in their own ways, so somebody who carries an egg is looked in on once a second, and only for
 * what's on the floor they are on.
 */
final class AbyssDeeds {
    private AbyssDeeds() {}

    /** So many children home, and the Weeping Mother's fight is won. */
    static final int CHILDREN = 7;
    /** Which bit of {@link Trip#trees} is which Tree. */
    static final int KNOWLEDGE = 1, LIFE = 2;
    /** The bell at the end of the footprints' race. Nothing else in the mod rings just so. */
    static final float BELL_VOLUME = 2, BELL_PITCH = 1.5f;

    /** Unicorns that somebody has held something out to this tick, while they weren't anybody's. */
    private record Fed(ServerPlayer by, Unicorn unicorn) {}

    private static final List<Fed> FED = new ArrayList<>();
    /** Those bosses that don't die like others and have been hurt, so that whoever helped is credited from however far off. */
    private static final Map<UUID, Entity> HURT = new HashMap<>();
    /** Those whose end has been told already. */
    private static final Set<UUID> ENDED = new HashSet<>();

    static void listen(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, (PlayLevelSoundEvent.AtPosition e) -> {
            if (e.getLevel() instanceof ServerLevel level && e.getSound() != null && e.getSound().value() == SoundEvents.BELL_RESONATE && e.getSource() == SoundSource.AMBIENT
                    && e.getOriginalVolume() == BELL_VOLUME && e.getOriginalPitch() == BELL_PITCH) raced(level, e.getPosition());
        });
        bus.addListener(EventPriority.LOWEST, (PlayerInteractEvent.EntityInteract e) -> {
            if (e.getEntity() instanceof ServerPlayer p && e.getTarget() instanceof Unicorn u && !u.tame() && e.getItemStack().is(AbyssBlocks.BLUE_LOTUS.get().asItem())) FED.add(new Fed(p, u));
        });
        bus.addListener(EventPriority.LOWEST, (AnimalTameEvent e) -> {
            if (e.getAnimal() instanceof MoonDog && e.getTamer() instanceof ServerPlayer p) Deeds.did(p, Tail.YESOD_HORNS);
        });
        bus.addListener(EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && Paradise.here(p.level()) && e.getPlacedBlock().getBlock() instanceof SaplingBlock) Deeds.did(p, Tail.PARADISE_SPRIG);
        });
    }

    static void forget() {
        FED.clear();
        HURT.clear();
        ENDED.clear();
    }

    // ---- As it happens ----

    /** The race's bell rings where its winner stands, and only for a win. */
    private static void raced(ServerLevel level, Vec3 at) {
        for (ServerPlayer p : List.copyOf(level.players())) if (p.position().equals(at) && Places.down(level, at, 0) == Down.KETER) Deeds.did(p, Tail.KETER_PLUME);
    }

    /** Each tick, after everybody has had their go: a unicorn that was nobody's when it was offered a lotus, and lets somebody up now. */
    static void tick() {
        if (FED.isEmpty()) return;
        for (Fed f : FED) if (f.unicorn.tame() && f.by.getUUID().equals(f.unicorn.rider)) Deeds.did(f.by, Tail.CHESED_LOTUS);
        FED.clear();
    }

    /** Bosses that die the way anything does. */
    static @Nullable Tail boss(EntityType<?> type) {
        return type == ChokmahMobs.GREATER_OPHAN.get() ? Tail.CHOKMAH_STAR : type == Court.EXECUTIONER.get() ? Tail.GEVURAH_BLADE : type == FightMobs.AMANUENSIS.get() ? Tail.HOD_ZIGZAG : null;
    }

    // ---- Once a second ----

    /** Bosses that somebody has hurt, wherever that somebody is by now. */
    static void second() {
        HURT.values().removeIf(Entity::isRemoved);
        for (Entity e : List.copyOf(HURT.values())) if (over(e)) ends(e);
    }

    /** For an owner whose egg is on its trip: what is going on round them, on this floor. */
    static void look(ServerPlayer p, Loft loft, Down floor) {
        ServerLevel level = p.level();
        switch (floor) {
            case BINAH -> near(p, WeepingMother.class).forEach(m -> children(p, loft.trip, m));
            case DAAT -> trees(p, loft.trip);
            case TIFERET -> {
                for (GreatScales s : GreatScales.all(level)) if (s.distanceTo(p) <= Numbers.BOSS_CREDIT_BLOCKS && over(s)) ends(s);
            }
            case NETZACH -> near(p, Hydra.class).stream().filter(AbyssDeeds::over).forEach(AbyssDeeds::ends);
            case MALKUTH -> near(p, ChainedDragon.class).stream().filter(AbyssDeeds::over).forEach(AbyssDeeds::ends);
            default -> {}
        }
    }

    private static <T extends Entity> List<T> near(ServerPlayer p, Class<T> what) {
        return p.level().getEntitiesOfClass(what, p.getBoundingBox().inflate(Numbers.BOSS_CREDIT_BLOCKS), e -> e.distanceTo(p) <= Numbers.BOSS_CREDIT_BLOCKS);
    }

    /** Whether one of those that don't die has come to its end, which each of them takes some seconds over. */
    static boolean over(Entity e) {
        return switch (e) {
            case GreatScales s -> s.mood() == GreatScales.Mood.END;
            case Disputer d -> d.act() == Disputer.Act.DEATH;
            // Only as it dies are all of them burned shut: before that the green one is left a stump.
            case Hydra h -> !h.heads().isEmpty() && h.heads().stream().anyMatch(HydraHead::green) && h.heads().stream().allMatch(x -> x.act() == HydraHead.Act.BURNED);
            case ChainedDragon d -> d.act() == ChainedDragon.Act.BOUND;
            default -> false;
        };
    }

    private static void ends(Entity e) {
        if (!ENDED.add(e.getUUID())) return;
        HURT.remove(e.getUUID());
        Deeds.fell(e, e instanceof Hydra ? Tail.NETZACH_STEM : e instanceof ChainedDragon ? Tail.MALKUTH_LINKS : Tail.TIFERET_TWIN);
    }

    /** The boss that a blow at this counts against, if it's one that ends in its own way, or null. A head is its Hydra's. */
    static @Nullable Entity hurt(Entity what) {
        Entity boss = switch (what) {
            case HydraHead h -> h.level().getEntitiesOfClass(Hydra.class, h.getBoundingBox().inflate(HYDRA_WIDE)).stream().min(Comparator.comparingDouble(h::distanceToSqr)).orElse(null);
            case Disputer d -> d;
            case ChainedDragon d -> d;
            default -> null;
        };
        if (boss != null) HURT.put(boss.getUUID(), boss);
        return boss;
    }

    private static final double HYDRA_WIDE = 16;

    // ---- The Weeping Mother ----

    /** Whoever has lifted a child of hers, once there are seven home and at least one has come home since they got there. */
    static void children(ServerPlayer p, Trip trip, WeepingMother m) {
        int home = m.homes(), before = trip.homes.computeIfAbsent(m.getUUID(), k -> home);
        if (home < CHILDREN || home <= before || !m.joined(p)) return;
        trip.homes.put(m.getUUID(), home);
        Deeds.did(p, Tail.BINAH_VEIL);
    }

    // ---- The two Trees ----

    /** The Trees never stand in one grove, so whoever has stood under both on one trip has been between them. */
    private static void trees(ServerPlayer p, Trip trip) {
        AbyssMap map = AbyssLight.map(p.level());
        if (map == null) return;
        BlockPos middle = grove(map, p.position());
        if (middle != null) stood(p, trip, tree(p.level(), middle));
    }

    /** The middle of the grove whose clearing this is in, if there's a true Tree in it, or null. */
    static @Nullable BlockPos grove(AbyssMap map, Vec3 at) {
        Vec3 v = Slabs.virtual(at);
        AbyssMap.Island i = Eden.clearing(map, v);
        return i == null ? null : BlockPos.containing(at.x + i.x() - v.x, i.y(), at.z + i.z() - v.z);
    }

    /** They stand under this one. */
    static void stood(ServerPlayer p, Trip trip, int tree) {
        int both = KNOWLEDGE | LIFE, now = trip.trees | tree;
        if (now == trip.trees) return;
        trip.trees = now;
        if (now == both) Deeds.did(p, Tail.DAAT_FORK);
    }

    /** Which Tree has its trunk here, at the middle of its grove, or 0 for neither. */
    static int tree(ServerLevel level, BlockPos middle) {
        for (BlockPos at : BlockPos.betweenClosed(middle.offset(-3, 0, -3), middle.offset(3, 6, 3))) {
            BlockState s = level.getBlockState(at);
            if (s.is(AbyssBlocks.LIFE_WOOD.get())) return LIFE;
            if (s.is(AbyssBlocks.KNOWLEDGE_WOOD.get()) || s.is(AbyssBlocks.KNOWLEDGE_DARK_WOOD.get())) return KNOWLEDGE;
        }
        return 0;
    }
}
