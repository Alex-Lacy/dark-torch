package darktorch.client;

import com.mojang.brigadier.Command;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import darktorch.music.MusicDirector;
import darktorch.music.MusicNet;
import com.mojang.brigadier.arguments.StringArgumentType;
import darktorch.endgame.Abaddon;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The Abyss's music on the client (darktorch.music.MusicDirector decides). In the Abyss, Minecraft's music manager is
 * told to hold, so it never starts anything of its own; the director starts our tracks through it (so the Music
 * slider, the frequency setting and the "now playing" note all still work) and fades them with the music volume.
 * {@code /dtmusic} shows what's playing and the next wait; {@code /dtmusic play} plays this floor's music now, and {@code /dtmusic play <name>} any one track.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssMusicClient {
    private AbyssMusicClient() {}

    /** By slab (AbyssMap): null where a slab has no songs of its own. Tiferet's play only in a living Heart's city. */
    private static final String[] FLOORS = {"keter", "chokmah", "binah", "daat", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", null, null, "malkuth"};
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
            darktorch.client.music.Layers.reset();
        }

        @Override
        public boolean layered(String event) {
            var sounds = Minecraft.getInstance().getSoundManager().getSoundEvent(Identifier.parse(event));
            if (sounds == null || sounds.getWeight() <= 0) return false;
            var sound = sounds.getSound(net.minecraft.util.RandomSource.create());
            return sound != null && Minecraft.getInstance().getResourceManager()
                    .getResource(darktorch.client.music.Layers.definitionFor(sound.getPath())).isPresent();
        }

        @Override
        public void step(String step, boolean duck) {
            darktorch.client.music.Layers.step(step);
            darktorch.client.music.Layers.duck(duck);
        }

        @Override
        public void gain(float g) {
            gain = g;
            loudness();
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

    /** How loud the director wants the music, and how much of that a jukebox nearby leaves of it. */
    private static float gain = 1, hush = 1;
    /** Whatever records are playing, and how near one has to be, in blocks, for the floor's own song to make way for it. */
    private static final List<SoundInstance> RECORDS = new ArrayList<>();
    private static final double RECORD_NEAR = 48;

    @SubscribeEvent
    public static void record(PlayStreamingSourceEvent event) {
        if (event.getSound().getSource() == SoundSource.RECORDS && !event.getSound().isRelative()) RECORDS.add(event.getSound());
    }

    private static void loudness() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().updateCategoryVolume(SoundSource.MUSIC, mc.getMusicVolume() * gain * hush);
    }

    /** Fades the floor's song out under a record, and back in after it. A fight's song stays. */
    private static void makeWay(Minecraft mc, boolean fight) {
        RECORDS.removeIf(r -> !mc.getSoundManager().isActive(r));
        boolean near = !fight && RECORDS.stream().anyMatch(r -> mc.player.distanceToSqr(r.getX(), r.getY(), r.getZ()) < RECORD_NEAR * RECORD_NEAR);
        float to = near ? Math.max(0, hush - 0.025f) : Math.min(1, hush + 0.0125f);
        if (to == hush) return;
        hush = to;
        loudness();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        MusicNet.clientTicks++;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            // Left the world: nothing is left playing.
            if (live) {
                DIRECTOR.reset();
                MusicNet.clientBosses.clear();
                chosen = null;
                live = false;
                darktorch.client.abyss.RestSong.left();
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
            if (s >= 0 && s < FLOORS.length && FLOORS[s] != null && (s != darktorch.abyss.AbyssMap.TIFERET || inLivingCity(mc))) floor = s;
        }
        // Dead, or just back from death: no fight's music, whatever the boss still says (it may count the player for a moment).
        if (!mc.player.isAlive()) respawnedAt = MusicNet.clientTicks;
        MusicNet.Boss fight = MusicNet.clientTicks - respawnedAt < AFTER_DEATH ? null : nearer(mc);
        var options = mc.options;
        makeWay(mc, fight != null);
        boolean on = options.getSoundSourceVolume(SoundSource.MASTER) > 0 && options.getSoundSourceVolume(SoundSource.MUSIC) > 0;
        // A graveyard at rest has its own song, and the floor's fades out for it.
        if (darktorch.client.abyss.RestSong.tick(mc, fight != null, on, () -> DIRECTOR.current() == null && !DIRECTOR.fading())) floor = -1;
        float frequency = switch (options.musicFrequency().get()) {
            case FREQUENT -> 0.5f;
            case CONSTANT -> 0.05f;
            default -> 1f;
        };
        DIRECTOR.tick(new MusicDirector.Scene(floor, floor < 0 ? null : FLOORS[floor], fight == null ? null : fight.boss(), fight != null && fight.underWay(),
                fight == null ? 0 : fight.phase(), mc.player.isAlive(), on, frequency));
    }

    /** Tiferet's songs are for its lit cities only; the dark country between them is silent. */
    public static boolean inLivingCity(Minecraft mc) {
        var map = darktorch.abyss.AbyssLight.client();
        if (map == null) return false;
        var p = mc.player.position();
        var h = map.hearts.nearest(p.x, p.y, p.z, 260);
        return h != null && h.alive() && h.city(p.x, p.y, p.z);
    }

        /** For this long after dying or respawning, in ticks, no fight's music starts. */
    private static final int AFTER_DEATH = 100;
    private static long respawnedAt = Long.MIN_VALUE / 2;

    /** A respawn (immediate respawn included, which may never show the player dead on the client). */
    @SubscribeEvent
    public static void respawned(ClientPlayerNetworkEvent.Clone event) {
        respawnedAt = MusicNet.clientTicks;
        MusicNet.clientBosses.clear();
        chosen = null;
    }

    /** Abaddon's music reaches this far, in blocks. */
    private static final double ABADDON_RANGE = 64;
    /** Another boss has to be this much nearer, in blocks, before the music changes to it, so it doesn't swap back and forth. */
    private static final double SWAP_NEARER = 16;
    /** The boss whose music we're following. */
    private static MusicNet.Boss chosen;

    /**
     * The fight to play for: the nearer boss when there are two, keeping to the one already chosen unless another is
     * well nearer. Abaddon counts while it's alive within 64 blocks, with no wait for a first attack (as its hymn always did).
     */
    private static MusicNet.Boss nearer(Minecraft mc) {
        List<MusicNet.Boss> all = new ArrayList<>(MusicNet.fights());
        for (Abaddon a : mc.level.getEntitiesOfClass(Abaddon.class, mc.player.getBoundingBox().inflate(ABADDON_RANGE),
                e -> e.isAlive() && e.distanceToSqr(mc.player) < ABADDON_RANGE * ABADDON_RANGE))
            all.add(new MusicNet.Boss("abaddon", a.getId(), true, 1));
        MusicNet.Boss keep = null, best = null;
        double keepAt = Double.MAX_VALUE, bestAt = Double.MAX_VALUE;
        for (MusicNet.Boss b : all) {
            Entity e = mc.level.getEntity(b.id());
            double at = e == null ? 1e6 : Math.sqrt(e.distanceToSqr(mc.player));
            if (chosen != null && b.id() == chosen.id()) {
                keep = b;
                keepAt = at;
            }
            if (at < bestAt) {
                best = b;
                bestAt = at;
            }
        }
        chosen = keep != null && bestAt > keepAt - SWAP_NEARER ? keep : best;
        return chosen;
    }

    /**
     * In the Abyss, in a fight anywhere, or while one of our tracks plays, the music manager starts nothing of its own:
     * it keeps to our track, or holds.
     */
    @SubscribeEvent
    public static void select(SelectMusicEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mc.level.dimension() != Abyss.LEVEL && ours == null && DIRECTOR.fight() == null) return;
        event.setMusic(ours != null ? ours : HOLD);
    }

    /** Every track, for {@code /dtmusic play <name>}. */
    private static final String[] TRACKS = {"abyss.binah.2", "abyss.binah", "abyss.chesed.2", "abyss.chesed", "abyss.chokmah.2",
            "abyss.chokmah", "abyss.gevurah.2", "abyss.gevurah", "abyss.netzach.3", "abyss.netzach.2", "abyss.netzach", "abyss.tiferet.2", "abyss.tiferet", "abyss.yesod.3", "abyss.yesod.2", "abyss.yesod", "abyss.chokmah.3", "abyss.binah.3", "abyss.chesed.3", "abyss.gevurah.3", "abyss.gevurah.4",
            "abyss.hod", "abyss.hod.2", "abyss.hod.3", "abyss.malkuth", "abyss.malkuth.2", "abyss.malkuth.3", "abyss.pardes", "abyss.pardes.2", "abyss.pardes.3",
            "boss.king_of_the_wood", "boss.hydra", "boss.lilith",
            "boss.disputers.2", "boss.disputers", "boss.grave_warden.2", "boss.grave_warden", "boss.king_of_tithes.2", "boss.king_of_tithes",
            "boss.disputers.end", "abyss.tiferet.lit", "abyss.tiferet.lit.2",
            "rest", "trial.end", "trial.rounds", "trial.accuser", "trial.executioner", "boss.abaddon", "tree"};

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dtmusic")
                .executes(c -> {
                    say(DIRECTOR.describe());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("layer").then(Commands.argument("step", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"hold", "1", "2", "3", "silent", "duck", "unduck"}, b))
                        .executes(c -> {
                            String step = StringArgumentType.getString(c, "step");
                            if (step.equals("duck") || step.equals("unduck")) darktorch.client.music.Layers.duck(step.equals("duck"));
                            else darktorch.client.music.Layers.step(step);
                            var playing = darktorch.client.music.Layers.playing();
                            say(playing == null ? "No growing song is playing; try /dtmusic play trial.rounds first." : "Asked for " + step + "; it comes in on its beat.");
                            return Command.SINGLE_SUCCESS;
                        })))
                .then(Commands.literal("play").executes(c -> {
                    DIRECTOR.playNow();
                    say("Playing this floor's music now (or the fight's).");
                    return Command.SINGLE_SUCCESS;
                }).then(Commands.argument("track", StringArgumentType.greedyString())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(TRACKS, b))
                        .executes(c -> {
                            String name = StringArgumentType.getString(c, "track");
                            String track = "darktorch:music." + name;
                            if (!DIRECTOR.out().has(track)) {
                                say("No track " + name + ". Try: " + String.join(", ", TRACKS));
                                return 0;
                            }
                            DIRECTOR.playTrack(track);
                            say("Playing " + name + ". /dtmusic play with no name goes back to the floor's music.");
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static void say(String text) {
        var p = Minecraft.getInstance().player;
        if (p != null) p.sendSystemMessage(Component.literal(text));
    }
}
