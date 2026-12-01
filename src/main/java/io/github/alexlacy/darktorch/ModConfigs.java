package io.github.alexlacy.darktorch;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-side rules, synced to clients so both sides darken the world the same way. */
public final class ModConfigs {
    private ModConfigs() {}

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ABSORB_SKY_LIGHT = BUILDER
            .comment("Dark light sources also drink sunlight and moonlight, so they cast a pool of shadow even at noon.",
                    "Monsters can spawn in that shadow and undead standing in it do not burn.")
            .define("absorbSkyLight", true);
    public static final ModConfigSpec.DoubleValue DROP_CHANCE = BUILDER
            .comment("Chance that a hostile mob killed by a player drops Darkness Matter.")
            .defineInRange("dropChance", 0.01, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue GUARANTEED_DROP_CHANCE = BUILDER
            .comment("Chance for mobs in the darktorch:always_drops_darkness_matter entity tag (Dominion's biome token mobs).")
            .defineInRange("tokenMobDropChance", 1.0, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue DARK_SHEEP_CHANCE = BUILDER
            .comment("Chance that a sheep spawning naturally is a dark sheep instead (four times as likely in dark forests).")
            .defineInRange("darkSheepChance", 0.03, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue ABYSSAL_SHEEP_CHANCE = BUILDER
            .comment("Chance that a sheep spawning naturally is an abyssal sheep instead (four times as likely in dark forests).")
            .defineInRange("abyssalSheepChance", 0.004, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue DARK_CREEPER_CHANCE = BUILDER
            .comment("Chance that a creeper spawning naturally is a dark creeper instead.")
            .defineInRange("darkCreeperSpawnChance", 0.15, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue ABYSSAL_CREEPER_CHANCE = BUILDER
            .comment("Chance that a creeper spawning naturally is an abyssal creeper instead (only below y=0, where it is darkest).")
            .defineInRange("abyssalCreeperSpawnChance", 0.03, 0.0, 1.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** Read on every light lookup, so cached here rather than asked of the config each time. */
    private static volatile boolean absorbSky = true;

    public static boolean absorbSkyLight() {
        return absorbSky;
    }

    static void onConfig(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) absorbSky = ABSORB_SKY_LIGHT.getAsBoolean();
    }
}
