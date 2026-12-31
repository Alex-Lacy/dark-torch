package darktorch.garden.makeshift.game;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/** Where in the world each crew is, and who has found it. */
public final class Places {
    private Places() {}

    /** Null while it isn't anywhere. */
    public static @Nullable GlobalPos crew(MinecraftServer server, int crew) {
        return null;
    }

    /** Whether this player may be shown the way to it. */
    public static boolean found(ServerPlayer p, int crew) {
        return false;
    }
}
