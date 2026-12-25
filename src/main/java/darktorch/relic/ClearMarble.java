package darktorch.relic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Clear Marble as a relic (relics/build-entries/12-pardes.md): the block is Pardes' own (Paradise.ClearMarbleBlock). What the entry
 * adds is the limit: up to 64 chipped from the Abyss's pavement for each player in a real day.
 */
public final class ClearMarble {
    private ClearMarble() {}

    public static final int A_DAY = 64;
    private static final String DAY = "darktorch_marble_day", CHIPPED = "darktorch_marble_chipped";

    static long today() {
        return System.currentTimeMillis() / 86_400_000L;
    }

    public static int chipped(Player p) {
        CompoundTag t = p.getPersistentData();
        return t.getLongOr(DAY, -1) == today() ? t.getIntOr(CHIPPED, 0) : 0;
    }

    /** Whether one more may come away today, counting it if so. */
    public static boolean chip(Player p) {
        int n = chipped(p);
        if (n >= A_DAY) return false;
        p.getPersistentData().putLong(DAY, today());
        p.getPersistentData().putInt(CHIPPED, n + 1);
        return true;
    }

    static void broke(BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !event.getState().is(darktorch.abyss.AbyssBlocks.CLEAR_MARBLE.get())) return;
        if (p.level().dimension() != darktorch.abyss.Abyss.LEVEL) return;
        if (chip(p)) return;
        event.setCanceled(true);
        p.sendOverlayMessage(Component.translatable("block.darktorch.clear_marble.enough"));
    }
}
