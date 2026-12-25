package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssSounds;
import darktorch.abyss.mob.GreaterOphan;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * The Greater Ophan's hum (sound/abyss-sounds/README.md): one looping note for each of its three rings, from when it
 * wakes until that ring falls in its death, so a ring gone is a note gone.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OphanHum {
    private OphanHum() {}

    /** How near a wheel must be to start humming, and ticks between its rings falling as it dies. */
    private static final double NEAR = 48;
    private static final int RING_FALLS = 20, FADE = 30;

    private static final Map<Integer, Hum[]> HUMS = new HashMap<>();

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            HUMS.clear();
            return;
        }
        if (mc.isPaused() || mc.player.tickCount % 10 != 0) return;
        HUMS.values().removeIf(h -> h[0].isStopped() && h[1].isStopped() && h[2].isStopped());
        for (GreaterOphan o : mc.level.getEntitiesOfClass(GreaterOphan.class, new AABB(mc.player.position(), mc.player.position()).inflate(NEAR))) {
            if (HUMS.containsKey(o.getId()) || !awake(o) || o.isDeadOrDying()) continue;
            Hum[] h = new Hum[3];
            for (int i = 0; i < 3; i++) mc.getSoundManager().play(h[i] = new Hum(o, i));
            HUMS.put(o.getId(), h);
        }
    }

    private static boolean awake(GreaterOphan o) {
        return o.show != null && o.show != GreaterOphan.Show.ASLEEP;
    }

    private static final class Hum extends AbstractTickableSoundInstance {
        private final GreaterOphan ophan;
        private final int ring;
        private int fade = 1;

        Hum(GreaterOphan ophan, int ring) {
            super(AbyssSounds.BOSS_OPHAN_HUM.get(ring).get(), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
            this.ophan = ophan;
            this.ring = ring;
            looping = true;
            delay = 0;
            volume = 0.01f;
            x = ophan.getX();
            y = ophan.getY();
            z = ophan.getZ();
        }

        @Override
        public void tick() {
            boolean on = !ophan.isRemoved() && awake(ophan) && ophan.deathTime <= ring * RING_FALLS && (!ophan.isDeadOrDying() || ophan.deathTime > 0);
            fade = Math.clamp(fade + (on ? 1 : -3), 0, FADE);
            // Up to 2.5 so it carries about 40 blocks, the width of its wheel and more.
            volume = Math.max(0.001f, 2.5f * fade / FADE);
            x = ophan.getX();
            y = ophan.getY() + ophan.getBbHeight() / 2;
            z = ophan.getZ();
            if (fade == 0) stop();
        }
    }
}
