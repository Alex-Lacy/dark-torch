package darktorch.garden.makeshift.game;

import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Keeps the stacks and the crews going, and the places they are at home, after everyone in the world has had their tick, and forgets them with the world. */
public final class Games {
    private Games() {}

    public static void register(IEventBus bus) {
        bus.addListener((LevelTickEvent.Post e) -> {
            if (!(e.getLevel() instanceof ServerLevel level)) return;
            // On a test server nobody comes out by themselves: they would turn up in the middle of somebody else's test.
            if (level.getGameTime() % 20 == 3 && !(level.getServer() instanceof GameTestServer)) {
                Places.tick(level);
                Points.tick(level);
            }
            if (!Crew.ALL.isEmpty()) Crew.tick(level);
            if (!Stack.ALL.isEmpty()) Stack.tick(level);
        });
        bus.addListener((ServerStoppedEvent e) -> {
            Stack.ALL.clear();
            Crew.ALL.clear();
            Points.clear();
        });
    }
}
