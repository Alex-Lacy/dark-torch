package darktorch.client;

import com.mojang.brigadier.Command;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import darktorch.music.MusicDirector;
import darktorch.music.MusicNet;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The Abyss's music on the client (darktorch.music.MusicDirector decides). In the Abyss, Minecraft's music manager is
 * told to hold, so it never starts anything of its own; the director starts our tracks through it (so the Music
 * slider, the frequency setting and the "now playing" note all still work) and fades them with the music volume.
 * {@code /dtmusic} shows what's playing and the next wait; {@code /dtmusic play} plays this floor's music now.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssMusicClient {
    private AbyssMusicClient() {}

    private static final String[] FLOORS = {"keter", "chokmah", "binah", "daat", "chesed", "gevurah"};
    /** Delays so long the music manager never starts anything by itself in the Abyss. */
    private static final int NEVER = 1_000_000_000;
    private static final Music HOLD = music("darktorch:music.hold");

    /** Our track, while it plays. */
    private static Music ours;
    private static int heardSeen = -1;
    private static boolean live;

    private static Music music(String event) {
        return new Music(Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(event))), NEVER, NEVER, false);
    }

    private static final MusicDirector DIRECTOR = new MusicDirector(new MusicDirector.Out() {
        @Override
        public void play(String event) {
            ours = music(event);
            Minecraft.getInstance().getMusicManager().startPlaying(ours);
        }

        @Override
        public void stop() {
            Minecraft.getInstance().getMusicManager().stopPlaying();
            ours = null;
        }

        @Override
        public void gain(float g) {
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().updateCategoryVolume(SoundSource.MUSIC, mc.getMusicVolume() * g);
        }

        @Override
        public boolean has(String event) {
            var sounds = Minecraft.getInstance().getSoundManager().getSoundEvent(Identifier.parse(event));
            return sounds != null && sounds.getWeight() > 0;
        }

        @Override
        public boolean playing() {
            return ours != null && Minecraft.getInstance().getMusicManager().isPlayingMusic(ours);
        }

        @Override
        public boolean anyPlaying() {
            return Minecraft.getInstance().getMusicManager().getCurrentMusicTranslationKey() != null;
        }

        @Override
        public void log(String message) {
            DarkTorchMod.LOGGER.info("[music] {}", message);
        }
    }, new Random(), floor -> {
        if (Minecraft.getInstance().getConnection() != null) ClientPacketDistributor.sendToServer(new MusicNet.Hear(floor));
    });

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        MusicNet.clientTicks++;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            // Left the world: nothing is left playing.
            if (live) {
                DIRECTOR.reset();
                MusicNet.clientBoss = null;
                live = false;
            }
            return;
        }
        live = true;
        if (MusicNet.clientHeard != heardSeen) {
            heardSeen = MusicNet.clientHeard;
            DIRECTOR.heard(MusicNet.heardFloors());
        }
        int floor = -1;
        if (mc.level.dimension() == Abyss.LEVEL) {
            int s = Slabs.slabAt((long) Math.floor(mc.player.getX()), (long) Math.floor(mc.player.getZ()));
            if (s >= 0 && s < FLOORS.length) floor = s;
        }
        MusicNet.Boss fight = MusicNet.fight();
        var options = mc.options;
        boolean on = options.getSoundSourceVolume(SoundSource.MASTER) > 0 && options.getSoundSourceVolume(SoundSource.MUSIC) > 0;
        float frequency = switch (options.musicFrequency().get()) {
            case FREQUENT -> 0.5f;
            case CONSTANT -> 0.05f;
            default -> 1f;
        };
        DIRECTOR.tick(new MusicDirector.Scene(floor, floor < 0 ? null : FLOORS[floor], fight == null ? null : fight.boss(), fight != null && fight.underWay(),
                fight == null ? 0 : fight.phase(), mc.player.isAlive(), on, frequency));
    }

    /** In the Abyss the music manager starts nothing of its own: it keeps to our track, or holds. */
    @SubscribeEvent
    public static void select(SelectMusicEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Abyss.LEVEL) return;
        event.setMusic(ours != null ? ours : HOLD);
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dtmusic")
                .executes(c -> {
                    say(DIRECTOR.describe());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("play").executes(c -> {
                    DIRECTOR.playNow();
                    say("Playing this floor's music now (or the fight's).");
                    return Command.SINGLE_SUCCESS;
                })));
    }

    private static void say(String text) {
        var p = Minecraft.getInstance().player;
        if (p != null) p.sendSystemMessage(Component.literal(text));
    }
}
