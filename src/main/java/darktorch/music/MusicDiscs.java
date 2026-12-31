package darktorch.music;

import darktorch.DarkTorchMod;
import darktorch.ModSounds;
import darktorch.abyss.AbyssBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * A disc for every song of the Abyss, found in the chests of the floor that has the song (loot_table/discs). The songs are one-channel copies in
 * sounds/music_disc, because the game only fades those with distance from the jukebox. Pictures: tools/draw_music_discs.py.
 */
public final class MusicDiscs {
    private MusicDiscs() {}

    private static final String[] SONGS = {
            "chokmah", "chokmah_2", "chokmah_3", "binah", "binah_2", "binah_3", "binah_rest", "daat_tree", "chesed", "chesed_2", "chesed_3",
            "gevurah", "gevurah_2", "gevurah_3", "gevurah_4", "tiferet", "tiferet_2", "tiferet_lit", "tiferet_lit_2", "netzach", "netzach_2", "netzach_3",
            "hod", "hod_2", "hod_3", "yesod", "yesod_2", "yesod_3", "malkuth", "malkuth_2", "malkuth_3", "paradise", "paradise_2", "paradise_3"};

    public static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    /** Called once, while the registers are still open. */
    public static void init() {
        for (String song : SONGS) {
            ModSounds.SOUNDS.register("music_disc." + song, () -> SoundEvent.createVariableRangeEvent(DarkTorchMod.id("music_disc." + song)));
            DeferredItem<Item> disc = AbyssBlocks.ITEMS.registerSimpleItem("music_disc_" + song,
                    p -> p.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, DarkTorchMod.id(song))));
            ALL.add(disc);
            AbyssBlocks.addToTab(disc);
        }
    }
}
