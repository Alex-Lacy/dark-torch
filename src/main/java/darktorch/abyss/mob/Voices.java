package darktorch.abyss.mob;

import darktorch.ModSounds;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What the lower floors' creatures sound like. They borrow the game's own recordings, but the subtitles name them. Written up in tools/abyss_assets.py. */
public final class Voices {
    private Voices() {}

    public static final DeferredHolder<SoundEvent, SoundEvent>
            BRAMBLE_HUSK_AMBIENT = voice("bramble_husk.ambient"),
            BRAMBLE_HUSK_HURT = voice("bramble_husk.hurt"),
            BRAMBLE_HUSK_DEATH = voice("bramble_husk.death"),
            HOLLOW_AMBIENT = voice("hollow.ambient"),
            HOLLOW_HURT = voice("hollow.hurt"),
            HOLLOW_DEATH = voice("hollow.death"),
            BLOSSOM_SKULL_AMBIENT = voice("blossom_skull.ambient"),
            BLOSSOM_SKULL_HURT = voice("blossom_skull.hurt"),
            BLOSSOM_SKULL_DEATH = voice("blossom_skull.death"),
            CANOPY_WEAVER_AMBIENT = voice("canopy_weaver.ambient"),
            CANOPY_WEAVER_HURT = voice("canopy_weaver.hurt"),
            CANOPY_WEAVER_DEATH = voice("canopy_weaver.death"),
            FIERY_SERPENT_AMBIENT = voice("fiery_serpent.ambient"),
            FIERY_SERPENT_HURT = voice("fiery_serpent.hurt"),
            FIERY_SERPENT_DEATH = voice("fiery_serpent.death"),
            FIERY_SERPENT_STRIKE = voice("fiery_serpent.strike"),
            HEDGE_MIMIC_WAKE = voice("hedge_mimic.wake"),
            HEDGE_MIMIC_STRIKE = voice("hedge_mimic.strike"),
            HEDGE_MIMIC_AMBIENT = voice("hedge_mimic.ambient"),
            HEDGE_MIMIC_DEATH = voice("hedge_mimic.death"),
            RAVEN_CRY = voice("raven.cry"),
            RAVEN_HURT = voice("raven.hurt"),
            RAVEN_DEATH = voice("raven.death"),
            HERMIT_CRAB_HURT = voice("hermit_crab.hurt"),
            HERMIT_CRAB_DEATH = voice("hermit_crab.death"),
            MOON_HARE_AMBIENT = voice("moon_hare.ambient"),
            MOON_HARE_HURT = voice("moon_hare.hurt"),
            MOON_HARE_DEATH = voice("moon_hare.death"),
            MOON_HARE_STRIKE = voice("moon_hare.strike"),
            TIDE_EEL_LEAP = voice("tide_eel.leap"),
            TIDE_EEL_STRIKE = voice("tide_eel.strike"),
            TIDE_EEL_HURT = voice("tide_eel.hurt"),
            TIDE_EEL_DEATH = voice("tide_eel.death"),
            MARE_AMBIENT = voice("mare.ambient"),
            MARE_STRIKE = voice("mare.strike"),
            MARE_HURT = voice("mare.hurt"),
            MARE_DEATH = voice("mare.death"),
            PALE_ENDERMAN_AMBIENT = voice("pale_enderman.ambient"),
            PALE_ENDERMAN_SCREAM = voice("pale_enderman.scream"),
            PALE_ENDERMAN_HURT = voice("pale_enderman.hurt"),
            PALE_ENDERMAN_DEATH = voice("pale_enderman.death"),
            LEVIATHAN_NEAR = voice("leviathan.near"),
            LEVIATHAN_STRIKE = voice("leviathan.strike"),
            HEART_BEATS = voice("heart.beats"),
            KEEPER_BELL = voice("doorkeeper.bell"),
            KEEPER_KEYS = voice("doorkeeper.keys"),
            KEEPER_HISS = voice("doorkeeper.hiss"),
            KEEPER_FOUND = voice("doorkeeper.found"),
            KEEPER_MOTHS = voice("doorkeeper.moths"),
            KEEPER_CHAIN = voice("doorkeeper.chain"),
            KEEPER_BLOW = voice("doorkeeper.blow"),
            KEEPER_SHUTTER = voice("doorkeeper.shutter"),
            KEEPER_FLASH = voice("doorkeeper.flash"),
            KEEPER_RING = voice("doorkeeper.ring"),
            KEEPER_LAMP = voice("doorkeeper.lamp"),
            KEEPER_LAMPS = voice("doorkeeper.lamps"),
            KEEPER_LATCH = voice("doorkeeper.latch"),
            KEEPER_HINGE = voice("doorkeeper.hinge"),
            KEEPER_UNFOLD = voice("doorkeeper.unfold"),
            KEEPER_DOOR_BLOW = voice("doorkeeper.door_blow"),
            KEEPER_TURNS = voice("doorkeeper.turns"),
            KEEPER_BREAKS = voice("doorkeeper.breaks"),
            KEEPER_HURT = voice("doorkeeper.hurt"),
            KEEPER_DEATH = voice("doorkeeper.death"),
            KING_BRANCH = voice("wood_king.branch"),
            KING_SPEAR = voice("wood_king.spear"),
            KING_SPEAR_LANDS = voice("wood_king.spear_lands"),
            KING_DRAWS = voice("wood_king.draws"),
            KING_FOOT = voice("wood_king.foot"),
            KING_LUNGE = voice("wood_king.lunge"),
            KING_RING = voice("wood_king.ring"),
            KING_BREATH = voice("wood_king.breath"),
            KING_CUT = voice("wood_king.cut"),
            KING_GUARDS = voice("wood_king.guards"),
            KING_BROKEN = voice("wood_king.broken"),
            KING_THROWS = voice("wood_king.throws"),
            KING_WREATH = voice("wood_king.wreath"),
            KING_LEAVES = voice("wood_king.leaves"),
            KING_KNOCK = voice("wood_king.knock"),
            KING_YIELDS = voice("wood_king.yields"),
            KING_HURT = voice("wood_king.hurt");

    private static DeferredHolder<SoundEvent, SoundEvent> voice(String id) {
        return ModSounds.SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("darktorch_abyss", id)));
    }

    /** Called early, so that they're there to be registered. */
    public static void init() {}
}
