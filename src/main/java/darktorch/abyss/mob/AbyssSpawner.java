package darktorch.abyss.mob;

import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Countries;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Abyss's own spawning, which starts in Chokmah: on any ground, in any light, with none of the usual checks. Only a
 * camp's lamp and a star's fire keep a place clear.
 */
public final class AbyssSpawner {
    private AbyssSpawner() {}

    /** Hostile creatures kept round each player (fewer in Binah, where each is much harder to kill) and how many of those may be Ophanim, how often one more may come (so clearing the ground buys a rest, but the first few find a new arrival SOON), how far out they're counted, and the ring they appear in. */
    private static final int MOST = 9, MOST_IN_BINAH = 4, MOST_IN_CHESED = 6, MOST_IN_GEVURAH = 6, MOST_IN_TIFERET = 4, MOST_IN_BLACK = 8, MOST_IN_NETZACH = 5, MOST_IN_YESOD = 5, FEW = 3, OPHANIM = 3, EVERY = 100, SOON = 25, COUNTED = 72, NEAR = 22, FAR = 46, NEAR_SMALL = 12, FAR_SMALL = 24;
    /** An island smaller than this has no ground in the usual ring. */
    private static final double SMALL = 20;
    /** No creature appears this near a lamp, and none walks in closer than HELD. */
    public static final double LAMP_CLEAR = 16, HELD = 12;

    /** The help a zombie of ours calls on Hard has to have something to stand on. The game only sees to that for its own, and ours would come out of the air. */
    public static void helped(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.SpawnPlacementCheck event) {
        if (event.getSpawnType() != net.minecraft.world.entity.EntitySpawnReason.REINFORCEMENT || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntityType()).getNamespace().equals(darktorch.DarkTorchMod.MODID)) return;
        BlockPos under = event.getPos().below();
        if (!event.getLevel().getBlockState(under).isFaceSturdy(event.getLevel(), under, net.minecraft.core.Direction.UP)) event.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
    }

    public static void tick(ServerLevel level, AbyssMap map, ServerPlayer player) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().get(GameRules.SPAWN_MONSTERS) || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        LiftOphans.tick(level, map, player);
        if ((level.getGameTime() + player.getId()) % SOON != 0) return;
        Vec3 at = player.position();
        var near = level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(COUNTED), m -> m instanceof Enemy && !(m instanceof Malach) && !(m instanceof YesodMobs.Crab) && !(m instanceof net.minecraft.world.entity.monster.Shulker) && darktorch.abyss.Bodies.of(m) == null);
        int slab = Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
        // Hod's and Malkuth's come in their own ways (ArchiveMobs, MalkuthMobs).
        if (slab == AbyssMap.HOD || slab >= AbyssMap.FALL) return;
        boolean binah = slab == AbyssMap.BINAH;
        // Nothing comes into a living Heart's light, and the most of all comes round a dead one.
        darktorch.abyss.Hearts.Heart heart = slab == AbyssMap.TIFERET ? darktorch.abyss.Tiferet.country(level, at) : null;
        if (heart != null && heart.alive()) return;
        int most = slab == AbyssMap.TIFERET ? heart == null ? MOST_IN_TIFERET : MOST_IN_BLACK : binah ? MOST_IN_BINAH : slab == AbyssMap.CHESED ? MOST_IN_CHESED : slab == AbyssMap.GEVURAH ? MOST_IN_GEVURAH : slab == AbyssMap.NETZACH ? MOST_IN_NETZACH : slab == AbyssMap.YESOD ? MOST_IN_YESOD : MOST, room = most - near.size();
        if (room <= 0 || room <= most - FEW && (level.getGameTime() + player.getId()) % EVERY != 0) return;
        boolean wheels = near.stream().filter(m -> m instanceof LesserOphan).count() < OPHANIM;
        RandomSource r = level.getRandom();
        if (wheels && slab == AbyssMap.CHOKMAH && at.y < Slabs.LAND_MAX_Y - Slabs.floorDepth(slab) / 3.0) wheels(level, map, at, r);
        boolean small = closeBy(map, slab, at);
        for (int tries = 0; tries < 8; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = small ? NEAR_SMALL + r.nextDouble() * (FAR_SMALL - NEAR_SMALL) : NEAR + r.nextDouble() * (FAR - NEAR);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(at.x + Math.cos(a) * d, at.y + 14, at.z + Math.sin(a) * d);
            if (!AbyssRules.ready(level, pos)) continue;
            int floor = pos.getY() - 34;
            while (pos.getY() > floor && !(open(level, pos) && open(level, pos.above()) && !open(level, pos.below()))) pos.move(0, -1, 0);
            if (pos.getY() <= floor || !clear(map, pos)) continue;
            if (FloorAngels.come(level, pos.immutable(), r)) return;
            if (binah) {
                if (BinahMobs.spawn(level, pos.immutable(), r, room, country(map, slab, pos))) return;
                continue;
            }
            if (slab == AbyssMap.TIFERET) {
                darktorch.abyss.Hearts.Heart there = darktorch.abyss.Tiferet.country(level, Vec3.atCenterOf(pos));
                if ((there == null || !there.alive()) && TiferetMobs.spawn(level, pos.immutable(), r, room)) return;
                continue;
            }
            if (slab == AbyssMap.GEVURAH) {
                double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
                if (map.thermals(slab, x, pos.getY(), z, 2).stream().anyMatch(t -> t.lifts(x, pos.getY(), z))) continue;
                AbyssMap.Kind on = map.islands(slab, x, z, x, z, pos.getY() - 8, pos.getY() + 8).stream().filter(i -> AbyssMap.column(i, x, z) != null).map(AbyssMap.Island::kind).findFirst().orElse(AbyssMap.Kind.SCORCHED);
                if (GevurahMobs.spawn(level, pos.immutable(), r, room, on)) return;
                continue;
            }
            if (slab == AbyssMap.NETZACH) {
                double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
                AbyssMap.Kind on = map.islands(slab, x, z, x, z, pos.getY() - 8, pos.getY() + 8).stream().filter(i -> AbyssMap.column(i, x, z) != null).map(AbyssMap.Island::kind).findFirst().orElse(AbyssMap.Kind.GARDEN);
                if (on == AbyssMap.Kind.MIRE) continue;
                // Nothing gets up inside her hedge, and nothing starts there either.
                if (darktorch.abyss.Netzach.bower(level, Vec3.atCenterOf(pos)) == null && NetzachMobs.spawn(level, pos.immutable(), r, room, on, country(map, slab, pos))) return;
                continue;
            }
            if (slab == AbyssMap.YESOD) {
                if (YesodMobs.spawn(level, pos.immutable(), r, room)) return;
                continue;
            }
            if (slab == AbyssMap.CHESED) {
                double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
                AbyssMap.Kind on = map.islands(slab, x, z, x, z, pos.getY() - 8, pos.getY() + 8).stream().filter(i -> AbyssMap.column(i, x, z) != null).map(AbyssMap.Island::kind).findFirst().orElse(AbyssMap.Kind.LOAM);
                boolean storm = map.storms(slab, level.getGameTime(), x, pos.getY(), z, 1).stream().anyMatch(s -> s.over(x, pos.getY(), z));
                if (ChesedMobs.spawn(level, pos.immutable(), r, room, storm, on == AbyssMap.Kind.ICE, on == AbyssMap.Kind.SCAR)) return;
                continue;
            }
            EntityType<? extends Mob> type = pick(r, country(map, slab, pos));
            if (type == ChokmahMobs.LESSER_OPHAN.get() && !wheels) type = ChokmahMobs.ZOMBIE.get();
            // One zombie in five on Star Dust is the Lidless instead, alone and buried (an assumption: the design gives no share).
            if (type == ChokmahMobs.ZOMBIE.get() && r.nextInt(5) == 0 && level.getBlockState(pos.below()).is(darktorch.abyss.AbyssBlocks.STAR_DUST.get())) type = ChokmahMobs.LIDLESS.get();
            // Rare, and never two about the same place.
            if (r.nextInt(BACKSTABBERS) == 0 && Backstabber.alone(level, pos)) type = ChokmahMobs.BACKSTABBER.get();
            int n = type == ChokmahMobs.ZOMBIE.get() ? Math.min(room, 1 + r.nextInt(3)) : 1;
            for (int i = 0; i < n; i++) {
                BlockPos p = pos.immutable();
                if (type == ChokmahMobs.LESSER_OPHAN.get()) p = p.above(2);
                type.spawn(level, p, EntitySpawnReason.NATURAL);
            }
            return;
        }
    }

    /** One in this many of Chokmah's is a Backstabber, where there isn't one already. */
    private static final int BACKSTABBERS = 50;

    /** Lower down there are more that pull, in two hundred, over and above the rest; and twice that where the wheels are. */
    private static final int WHEELS_LOW = 7;

    /** Lower in Chokmah, more Pull Ophanim. */
    private static void wheels(ServerLevel level, AbyssMap map, Vec3 at, RandomSource r) {
        if (r.nextInt(200) >= WHEELS_LOW * (country(map, AbyssMap.CHOKMAH, BlockPos.containing(at)) == Countries.CHOKMAH_WHEELYARD ? 2 : 1)) return;
        double a = r.nextDouble() * Math.PI * 2, d = NEAR + r.nextDouble() * (FAR - NEAR);
        Vec3 to = at.add(Math.cos(a) * d, r.nextInt(17) - 12, Math.sin(a) * d);
        if (!LiftOphans.open(level, map, to) || !clear(map, BlockPos.containing(to))) return;
        LesserOphan o = ChokmahMobs.LESSER_OPHAN.get().spawn(level, BlockPos.containing(to), EntitySpawnReason.NATURAL);
        if (o != null) o.setKind(LesserOphan.Kind.PULL);
    }

    /**
     * Araphel's price, "the dark breeds": one creature of the floor you are on, right beside you, never a boss and never in a
     * wall. Outside the Abyss it is one of the overworld's own. Returns whether anything came.
     */
    public static boolean beside(ServerLevel level, ServerPlayer player, RandomSource r) {
        // Not near the Wick (relics/round-2026-12-29-a.md 5).
        if (darktorch.relic.Wick.near(level, player.blockPosition())) return false;
        // Nothing lives in Keter, and nothing fights in Da'at.
        if (level.dimension() == darktorch.abyss.Abyss.LEVEL) {
            int here = Slabs.slabAt((long) Math.floor(player.getX()), (long) Math.floor(player.getZ()));
            if (here == AbyssMap.KETER || here == AbyssMap.DAAT) return false;
        }
        for (int tries = 0; tries < 12; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = 2 + r.nextDouble() * 2;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(player.getX() + Math.cos(a) * d, player.getY() + 3, player.getZ() + Math.sin(a) * d);
            int floor = pos.getY() - 8;
            while (pos.getY() > floor && !(open(level, pos) && open(level, pos.above()) && !open(level, pos.below()))) pos.move(0, -1, 0);
            if (pos.getY() <= floor) continue;
            BlockPos at = pos.immutable();
            if (level.dimension() != darktorch.abyss.Abyss.LEVEL) {
                int k = r.nextInt(4);
                EntityType<? extends Mob> type = k == 0 ? net.minecraft.world.entity.EntityTypes.ZOMBIE : k == 1 ? net.minecraft.world.entity.EntityTypes.SKELETON : k == 2 ? net.minecraft.world.entity.EntityTypes.SPIDER : net.minecraft.world.entity.EntityTypes.CREEPER;
                return type.spawn(level, at, EntitySpawnReason.MOB_SUMMONED) != null;
            }
            if (one(level, Slabs.slabAt(at.getX(), at.getZ()), at, r)) return true;
        }
        return false;
    }

    /** One creature of this floor at this spot, for the dark halo. Returns whether anything came. */
    public static boolean one(ServerLevel level, int slab, BlockPos at, RandomSource r) {
        double x = Slabs.virtualX(at.getX()), z = Slabs.virtualZ(at.getZ());
        java.util.function.Function<AbyssMap.Kind, AbyssMap.Kind> on = fallback -> AbyssLight.map(level).islands(slab, x, z, x, z, at.getY() - 8, at.getY() + 8).stream().filter(i -> AbyssMap.column(i, x, z) != null).map(AbyssMap.Island::kind).findFirst().orElse(fallback);
        return switch (slab) {
            case AbyssMap.BINAH -> BinahMobs.spawn(level, at, r, 1, null);
            case AbyssMap.TIFERET -> TiferetMobs.spawn(level, at, r, 1);
            case AbyssMap.GEVURAH -> GevurahMobs.spawn(level, at, r, 1, on.apply(AbyssMap.Kind.SCORCHED));
            case AbyssMap.NETZACH -> NetzachMobs.spawn(level, at, r, 1, on.apply(AbyssMap.Kind.GARDEN), null);
            case AbyssMap.YESOD -> YesodMobs.spawn(level, at, r, 1);
            case AbyssMap.CHESED -> ChesedMobs.spawn(level, at, r, 1, false, on.apply(AbyssMap.Kind.LOAM) == AbyssMap.Kind.ICE, false);
            case AbyssMap.HOD -> darktorch.abyss.kin.ArchiveMobs.one(level, at, r);
            case AbyssMap.MALKUTH -> darktorch.abyss.kin.MalkuthMobs.one(level, at, r);
            case AbyssMap.KETER, AbyssMap.DAAT -> false;
            // The Fall has no creatures of its own: Chokmah's dead stand in.
            default -> {
                EntityType<? extends Mob> type = pick(r, null);
                if (type == ChokmahMobs.LESSER_OPHAN.get()) type = ChokmahMobs.ZOMBIE.get();
                yield type.spawn(level, at, EntitySpawnReason.MOB_SUMMONED) != null;
            }
        };
    }

    /** Half the small islands get their creatures close by. The other half are somewhere to rest. */
    private static boolean closeBy(AbyssMap map, int slab, Vec3 at) {
        double x = Slabs.virtualX((long) Math.floor(at.x)), z = Slabs.virtualZ((long) Math.floor(at.z));
        for (AbyssMap.Island i : map.islands(slab, x, z, x, z, at.y - 10, at.y + 10)) if (AbyssMap.column(i, x, z) != null && Math.abs(i.y() - at.y) < 10) return i.r() < SMALL && (i.hash() & 1) == 0;
        return false;
    }

    static boolean open(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        return s.getCollisionShape(level, pos).isEmpty() && s.getFluidState().isEmpty();
    }

    /** The country a place is in. */
    static Countries country(AbyssMap map, int slab, BlockPos at) {
        return Countries.at(map, slab, Slabs.virtualX(at.getX()), at.getY(), Slabs.virtualZ(at.getZ()));
    }

    /** One of Chokmah's. The Wheelyard has more of the wheels, and the Burning more of what burns. */
    private static EntityType<? extends Mob> pick(RandomSource r, @org.jetbrains.annotations.Nullable Countries in) {
        int k = r.nextInt(100);
        if (r.nextInt(100) < 30) {
            if (in == Countries.CHOKMAH_WHEELYARD) return ChokmahMobs.LESSER_OPHAN.get();
            if (in == Countries.CHOKMAH_BURNING) return (k < 50 ? ChokmahMobs.CREEPER : ChokmahMobs.SKELETON).get();
        }
        return k < 32 ? ChokmahMobs.ZOMBIE.get() : k < 56 ? ChokmahMobs.SKELETON.get() : k < 72 ? ChokmahMobs.SPIDER.get() : k < 82 ? ChokmahMobs.CREEPER.get() : ChokmahMobs.LESSER_OPHAN.get();
    }

    static boolean clear(AbyssMap map, BlockPos pos) {
        double x = Slabs.virtualX(pos.getX()), z = Slabs.virtualZ(pos.getZ());
        int slab = Slabs.slabAt(pos.getX(), pos.getZ());
        return lamp(map, slab, x, pos.getY(), z, LAMP_CLEAR) == null && (slab != AbyssMap.CHOKMAH || !darktorch.abyss.StarLife.burns(map, x, pos.getY(), z, 4));
    }

    /** The camp lamp within a distance of a virtual position, or null. */
    public static Vec3 lamp(AbyssMap map, int slab, double x, double y, double z, double within) {
        return AbyssLight.lamp(map, slab, x, y, z, within);
    }

    /** Creatures stop at the edge of a camp's light and wait. */
    public static void hold(ServerLevel level, AbyssMap map, Mob mob) {
        double vx = Slabs.virtualX((long) Math.floor(mob.getX())), vz = Slabs.virtualZ((long) Math.floor(mob.getZ()));
        Vec3 lamp = lamp(map, Slabs.slabAt((long) Math.floor(mob.getX()), (long) Math.floor(mob.getZ())), vx, mob.getY(), vz, HELD);
        if (lamp == null) return;
        Vec3 out = new Vec3(vx - lamp.x, 0, vz - lamp.z);
        double d = Math.max(0.1, out.length());
        mob.getNavigation().stop();
        mob.setDeltaMovement(out.x / d * 0.25, mob.getDeltaMovement().y, out.z / d * 0.25);
        mob.needsSync = true;
    }
}
