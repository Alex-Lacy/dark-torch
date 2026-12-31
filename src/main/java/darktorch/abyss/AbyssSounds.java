package darktorch.abyss;

import darktorch.DarkTorchMod;
import darktorch.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The Abyss's own sounds, made by the sound thread (sound/abyss-sounds/README.md): a background bed for each floor and
 * the boss moments Minecraft has nothing for. Everything else keeps Minecraft's sounds. Loudness is set between them
 * already, so they play at volume 1. Where a file's number means something (a verse's line, a head, a ring) each file
 * is its own event, counted from 1.
 */
public final class AbyssSounds {
    private AbyssSounds() {}

    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_KETER = sound("ambient.keter");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_CHOKMAH = sound("ambient.chokmah");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_BINAH = sound("ambient.binah");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_BINAH_BELL = sound("ambient.binah.bell");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_CHESED = sound("ambient.chesed");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_GEVURAH = sound("ambient.gevurah");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_GEVURAH_HAMMER = sound("ambient.gevurah.hammer");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_TIFERET_DARK = sound("ambient.tiferet.dark");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_TIFERET_STATUE = sound("ambient.tiferet.statue");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_NETZACH = sound("ambient.netzach");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_HOD = sound("ambient.hod");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_YESOD = sound("ambient.yesod");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_MALKUTH = sound("ambient.malkuth");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_AXE_RING = sound("boss.axe_ring");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_HOOD_BREATH = sound("boss.hood_breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_BLADE_LINE = sound("boss.blade_line");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_GAVEL = sound("boss.gavel");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_PARCHMENT = sound("boss.parchment");
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> BOSS_VERSE = numbered("boss.verse", 8);
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_WING_BEAT = sound("boss.wing_beat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_WING_SNAP = sound("boss.wing_snap");
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> BOSS_SERAPH_NOTE = numbered("boss.seraph_note", 3);
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> BOSS_OPHAN_HUM = numbered("boss.ophan_hum", 3);
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_BLINK = sound("boss.blink");
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> BOSS_HYDRA_BREATH = numbered("boss.hydra_breath", 9);
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_HYDRA_RATTLE = sound("boss.hydra_rattle");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_HYDRA_GULP = sound("boss.hydra_gulp");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_WET_SNAP = sound("boss.wet_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_STRETCH = sound("boss.stretch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_TOLL = sound("boss.toll");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_KEYS = sound("boss.keys");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_LANTERN_CHAIN = sound("boss.lantern_chain");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SHUTTER = sound("boss.shutter");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_LATCH = sound("boss.latch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_LAMP_OUT = sound("boss.lamp_out");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_FOOT_SCRAPE = sound("boss.foot_scrape");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SHARP_BREATH = sound("boss.sharp_breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_STEEL_CLEAN = sound("boss.steel_clean");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_STEEL_DULL = sound("boss.steel_dull");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SPEAR_FLIGHT = sound("boss.spear_flight");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_RELIC_NOTE = sound("boss.relic_note");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_BITE = sound("relic.devourer.bite");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_CHEW = sound("relic.devourer.chew");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_GULP = sound("relic.devourer.gulp");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_ALL_LEAVES = sound("boss.all_leaves");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_STAKE_DRIVE = sound("boss.stake_drive");
    public static final DeferredHolder<SoundEvent, SoundEvent> WORLD_HEART_LIT = sound("world.heart_lit");
    public static final DeferredHolder<SoundEvent, SoundEvent> WORLD_FAST_TRAVEL = sound("world.fast_travel");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
        return ModSounds.SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(DarkTorchMod.id(id)));
    }

    private static List<DeferredHolder<SoundEvent, SoundEvent>> numbered(String id, int n) {
        List<DeferredHolder<SoundEvent, SoundEvent>> all = new ArrayList<>();
        for (int i = 1; i <= n; i++) all.add(sound(id + "." + i));
        return List.copyOf(all);
    }

    /** Called early, so that they're there to be registered. */
    public static void init() {}
}
