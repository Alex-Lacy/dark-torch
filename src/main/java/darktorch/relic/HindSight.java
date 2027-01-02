package darktorch.relic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;

/**
 * The Hind Sight (relics/round-2026-12-28-c.md, section 3, as AL set it, and AL of 2 Jan: "this relic should stay as is"): Argus's
 * relic, Yetzirah, head, 1 win in 8. (1) A small round picture at the side of the screen shows what's behind you, 24 blocks
 * (client/relic/HindSightView). (2) Nothing gains anything by striking you from behind. (3) Your shield blocks from every direction.
 * Argus's own flaw: music shuts it. Within 16 blocks of a playing note block, jukebox, bell or goat horn, all three stop.
 */
public final class HindSight {
    private HindSight() {}

    public static final int ONE_IN = 8, MUSIC = 16, SEES = 24;
    /** How long a note keeps it shut after it's played. */
    static final int NOTE_SHUTS = 60;
    private static final List<Note> NOTES = new ArrayList<>();

    private record Note(ServerLevel level, BlockPos at, long until) {}

    public static boolean worn(Player p) {
        return Relics.isWorn(p, Relics.HIND_SIGHT.get());
    }

    /** Whether it sees: worn, and no music near. The client asks the show that says it's shut. */
    public static boolean open(ServerPlayer p) {
        return worn(p) && !music(p.level(), p.position());
    }

    /** A playing note block, jukebox, bell or horn within 16 blocks. */
    public static boolean music(ServerLevel level, Vec3 at) {
        long now = level.getGameTime();
        synchronized (NOTES) {
            NOTES.removeIf(n -> n.until < now);
            for (Note n : NOTES) if (n.level == level && Vec3.atCenterOf(n.at).distanceTo(at) <= MUSIC) return true;
        }
        int cx = (int) Math.floor(at.x) >> 4, cz = (int) Math.floor(at.z) >> 4;
        for (int x = cx - 1; x <= cx + 1; x++)
            for (int z = cz - 1; z <= cz + 1; z++) {
                LevelChunk c = level.getChunkSource().getChunkNow(x, z);
                if (c == null) continue;
                for (BlockEntity be : c.getBlockEntities().values()) {
                    if (Vec3.atCenterOf(be.getBlockPos()).distanceTo(at) > MUSIC) continue;
                    if (be instanceof JukeboxBlockEntity j && j.getSongPlayer().isPlaying()) return true;
                    if (be instanceof BellBlockEntity b && b.shaking) return true;
                }
            }
        for (Player o : level.players())
            if (o.distanceToSqr(at) <= MUSIC * MUSIC && (o.isUsingItem() && o.getUseItem().is(Items.GOAT_HORN) || o.getCooldowns().isOnCooldown(new ItemStack(Items.GOAT_HORN)))) return true;
        return false;
    }

    static void note(NoteBlockEvent.Play event) {
        if (event.getLevel() instanceof ServerLevel level) synchronized (NOTES) {
            NOTES.add(new Note(level, event.getPos().immutable(), level.getGameTime() + NOTE_SHUTS));
        }
    }

    /** Each half second: tell their screen whether music has shut it. */
    static void tick(ServerPlayer p) {
        if (p.tickCount % 10 != 0 || !worn(p)) return;
        if (music(p.level(), p.position())) RelicShow.on(p, RelicShow.Kind.HIND_SHUT, 20);
    }

    /** The shield raised blocks a blow from behind as it would one from in front. */
    static void shield(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !event.getBlocked() || !open(p)) return;
        ItemStack with = p.getItemBlockingWith();
        BlocksAttacks blocks = with == null ? null : with.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null) return;
        float front = blocks.resolveBlockedDamage(event.getDamageSource(), event.getDamageContainer().getNewDamage(), 0);
        if (front > event.getBlockedDamage()) event.setBlockedDamage(front);
    }

    /** Whether a blow at them comes from behind, for whatever would gain by it. */
    public static boolean fromBehind(Player p, Vec3 from) {
        Vec3 to = from.subtract(p.position()).multiply(1, 0, 1);
        return to.lengthSqr() > 1.0E-4 && to.normalize().dot(Vec3.directionFromRotation(0, p.getYHeadRot())) < 0;
    }

    /** For tests: as if a note had just been played there. */
    public static void played(ServerLevel level, BlockPos at) {
        synchronized (NOTES) {
            NOTES.add(new Note(level, at.immutable(), level.getGameTime() + NOTE_SHUTS));
        }
    }

    /** Film helper: it's put on, a zombie stands still behind you, a pig off to one side behind. */
    public static void film(ServerPlayer p) {
        quiet();
        Relics.putOn(p, new net.minecraft.world.item.ItemStack(Relics.HIND_SIGHT.get()));
        ServerLevel level = p.level();
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        var z = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        z.snapTo(p.getX() - look.x * 5, p.getY(), p.getZ() - look.z * 5, p.getYRot(), 0);
        z.setNoAi(true);
        level.addFreshEntity(z);
        var pig = net.minecraft.world.entity.EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        pig.snapTo(p.getX() - look.x * 8 + look.z * 4, p.getY(), p.getZ() - look.z * 8 - look.x * 4, 0, 0);
        level.addFreshEntity(pig);
    }

    /** Film helper: a note block plays beside you. */
    public static void filmNote(ServerPlayer p) {
        BlockPos at = p.blockPosition().offset(2, 0, 0);
        p.level().setBlock(at, net.minecraft.world.level.block.Blocks.NOTE_BLOCK.defaultBlockState(), 3);
        p.level().blockEvent(at, net.minecraft.world.level.block.Blocks.NOTE_BLOCK, 0, 0);
        played(p.level(), at);
    }

    public static void quiet() {
        synchronized (NOTES) {
            NOTES.clear();
        }
    }
}
