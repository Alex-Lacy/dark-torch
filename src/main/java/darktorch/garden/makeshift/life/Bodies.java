package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Which body each somebody is in just now. The record is the truth and the body only a view of it, so there is never more than one, and one
 * that is missing is made again at home once its owner is near.
 */
public final class Bodies {
    private Bodies() {}

    /** How near its home its owner must be for it to be up and about, in blocks. */
    public static final double NEAR = 48;
    /** Seconds its owner can be without its item, near its home, before the dots come home by themselves. */
    public static final int PATIENCE = 5;
    /** How far its new owner can get, in blocks, before one that goes along with them is in their pack without having run there. */
    public static final double OUTRUN = 32;

    private static final Map<UUID, Makeshift> LIVE = new HashMap<>();
    private static final Map<UUID, Integer> WITHOUT = new HashMap<>();

    public static void clear() {
        LIVE.clear();
        WITHOUT.clear();
    }

    /** Where somebody is, or null if they have no body just now. */
    public static @Nullable Makeshift body(UUID record) {
        Makeshift m = LIVE.get(record);
        return m == null || m.isRemoved() ? null : m;
    }

    public static List<Makeshift> all() {
        return LIVE.values().stream().filter(m -> !m.isRemoved()).toList();
    }

    /** False, and the body is gone, if the somebody in it is somewhere else already. */
    public static boolean stands(Makeshift m) {
        if (m.record == null) return true;
        Makeshift other = body(m.record);
        if (other == m) return true;
        Record r = Records.get((ServerLevel) m.level(), m.record);
        if (other != null || r != null && r.state == Record.POCKETED) {
            m.discard();
            return false;
        }
        LIVE.put(m.record, m);
        return true;
    }

    /** The one body of a somebody: the one it has, or a new one here. */
    public static @Nullable Makeshift make(ServerLevel level, Record r, Vec3 at, float yaw) {
        Makeshift m = body(r.id);
        if (m != null) return m;
        m = MakeshiftGarden.MAKESHIFT.get().create(level, EntitySpawnReason.TRIGGERED);
        if (m == null) return null;
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.yBodyRot = m.yHeadRot = yaw;
        m.record = r.id;
        m.owner = r.owner;
        m.home = at;
        show(m, r);
        if (!r.woken) m.act(LifeActs.STACK);
        LIVE.put(r.id, m);
        if (level.addFreshEntity(m)) return m;
        LIVE.remove(r.id);
        return null;
    }

    /** Makes a body look like its record. */
    public static void show(Makeshift m, Record r) {
        for (int i = 0; i < 3; i++) if (m.block(i) != r.blocks[i]) m.wear(i, r.blocks[i]);
        m.born(r.dots, r.habit);
        m.mark(darktorch.garden.makeshift.Mark.of(r.mark));
        m.learned(r.learned);
        m.star(r.star);
        m.starLast(r.starLast);
        m.sits(r.sits);
        m.owner = r.owner;
        m.setCustomName(r.name == null ? null : Component.literal(r.name));
    }

    // ---- Nobody is lost ----

    /** Once a second. */
    public static void keep(MinecraftServer server) {
        for (Record r : new ArrayList<>(Records.book(server).everybody())) {
            UUID whose = r.owner != null ? r.owner : r.meant;
            if (whose == null || r.home == null) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(whose);
            if (p != null && leftBehind(p, r)) Hands.pocket(r, body(r.id), p);
            else if (p != null && r.owner != null && !r.settled && r.state == Record.POCKETED) neverPutDown(p, r);
            else if (p != null && near(p, r)) keep(p, r);
            else WITHOUT.remove(r.id);
        }
    }

    /** Theirs, never put down yet, and its new owner has gone where it can't run after them. */
    private static boolean leftBehind(ServerPlayer p, Record r) {
        if (r.owner == null || r.settled || !r.woken || r.state != Record.AWAKE || !p.isAlive() || p.isSpectator()) return false;
        Makeshift m = body(r.id);
        return m == null ? !near(p, r) : m.level() != p.level() || m.distanceTo(p) > OUTRUN;
    }

    /** In its new owner's pack, and still on the way to wherever it is to live. It has no home to go back to but theirs, and where it was found may be a floor of the Abyss they never see again. */
    private static void neverPutDown(ServerPlayer p, Record r) {
        // Someone who has just died has nothing on them until they are up again, or has all of it then.
        if (!p.isAlive()) return;
        if (SomebodyItem.carries(p, r)) WITHOUT.remove(r.id);
        else if (WITHOUT.merge(r.id, 1, Integer::sum) > PATIENCE) {
            r.home = bed(p);
            r.settled = true;
            bare(r);
            // Otherwise it is there when they come.
            if (near(p, r)) atHome(p.level(), r);
        }
    }

    /** Where somebody lives: by their bed, or where the world begins if they have none. */
    public static GlobalPos bed(ServerPlayer p) {
        MinecraftServer server = p.level().getServer();
        ServerPlayer.RespawnConfig bed = p.getRespawnConfig();
        if (bed != null && server.getLevel(bed.respawnData().dimension()) != null) return bed.respawnData().globalPos();
        return server.getRespawnData().globalPos();
    }

    public static boolean near(ServerPlayer p, Record r) {
        return r.home != null && p.level().dimension() == r.home.dimension() && Vec3.atCenterOf(r.home.pos()).distanceTo(p.position()) <= NEAR;
    }

    private static void keep(ServerPlayer p, Record r) {
        ServerLevel level = p.level();
        if (r.state == Record.POCKETED) {
            if (SomebodyItem.carries(p, r)) WITHOUT.remove(r.id);
            else if (WITHOUT.merge(r.id, 1, Integer::sum) > PATIENCE) comesHome(level, r);
        } else if (body(r.id) == null) atHome(level, r);
    }

    /** The dots come home without their item, which is only an empty smudge from now on. Its blocks went to its owner when it was picked up. */
    public static void comesHome(ServerLevel level, Record r) {
        bare(r);
        atHome(level, r);
    }

    private static void bare(Record r) {
        WITHOUT.remove(r.id);
        r.serial++;
        r.state = Record.BARE;
        for (int i = 0; i < 3; i++) r.blocks[i] = null;
        r.changed();
    }

    public static @Nullable Makeshift atHome(ServerLevel level, Record r) {
        BlockPos home = r.home.pos();
        if (!level.isPositionEntityTicking(home)) return null;
        // Somebody may have built over it since.
        BlockPos at = home;
        for (BlockPos near : BlockPos.withinManhattan(home, 3)) if (free(level, near)) {
            at = near.immutable();
            break;
        }
        Makeshift m = make(level, r, Vec3.atBottomCenterOf(at), 0);
        // It is made again because its owner has come near, so it hasn't seen them for a while.
        if (m != null) Living.of(m).ownerWasAway = true;
        return m;
    }

    private static boolean free(ServerLevel level, BlockPos p) {
        return open(level, p) && open(level, p.above()) && !open(level, p.below());
    }

    public static boolean open(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    public static GlobalPos here(Makeshift m) {
        return GlobalPos.of(m.level().dimension(), m.blockPosition());
    }
}
