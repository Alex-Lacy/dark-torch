package darktorch;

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

    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_MIN_DELAY = BUILDER
            .comment("Dark sheep spawn dark creepers and abyssal sheep abyssal creepers, like small spawners.",
                    "Shortest wait between one sheep's spawn tries, in ticks (20 ticks = 1 second).")
            .defineInRange("sheepSpawnerMinDelay", 400, 1, 72000);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_MAX_DELAY = BUILDER
            .comment("Longest wait between one sheep's spawn tries, in ticks.")
            .defineInRange("sheepSpawnerMaxDelay", 700, 1, 72000);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_PLAYER_RANGE = BUILDER
            .comment("A sheep only tries to spawn a creeper with a player (not a spectator) this many blocks away or closer.")
            .defineInRange("sheepSpawnerPlayerRange", 16, 0, 128);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_MAX_NEARBY = BUILDER
            .comment("A sheep stops spawning while this many creepers of its kind are within 8 blocks of it. 0 turns sheep spawning off.")
            .defineInRange("sheepSpawnerMaxNearby", 4, 0, 64);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_MAX_OFFSPRING = BUILDER
            .comment("A sheep stops spawning while this many of the creepers it spawned are still alive and loaded, wherever they wandered.")
            .defineInRange("sheepSpawnerMaxOffspring", 4, 0, 64);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_AREA_CAP = BUILDER
            .comment("A sheep stops spawning while this many sheep-spawned creepers of its kind are within sheepSpawnerAreaRadius blocks of it.")
            .defineInRange("sheepSpawnerAreaCap", 8, 0, 256);
    public static final ModConfigSpec.IntValue SHEEP_SPAWNER_AREA_RADIUS = BUILDER
            .comment("Radius, in blocks, for sheepSpawnerAreaCap.")
            .defineInRange("sheepSpawnerAreaRadius", 32, 1, 128);

    public static final ModConfigSpec.BooleanValue COMPANION_WORKS = BUILDER
            .comment("The Eleventh may break and place blocks (trees, exposed ore, ripe crops, torches), only where its owner could.")
            .define("eleventhWorks", true);
    public static final ModConfigSpec.BooleanValue COMPANION_HEARS = BUILDER
            .comment("The Eleventh listens to chat within 16 blocks of it. Nothing it hears is kept, and nothing is sent anywhere",
                    "unless eleventhThinksWithClaude is on.")
            .define("eleventhHearsChat", true);
    public static final ModConfigSpec.BooleanValue COMPANION_SPEAKS = BUILDER
            .comment("The Eleventh may, at most once in ten minutes, say the name of a block or item in chat to players near it.")
            .define("eleventhSpeaks", true);

    public static final ModConfigSpec.BooleanValue COMPANION_CLAUDE = BUILDER
            .comment("Lets the Eleventh think with Claude: decide for itself what to do, which of its skills to use, and write itself new ones.",
                    "Costs money: it needs an Anthropic API key, in the file eleventh/key.txt in the game's folder or the server's ANTHROPIC_API_KEY",
                    "environment variable, and goes by its own simple rules without one. What it sees round it (blocks, animals, what its owner carries",
                    "and does) and its owner's own chat near it are then sent to Anthropic, without names or places. Other players' words never are.")
            .define("eleventhThinksWithClaude", false);
    public static final ModConfigSpec.DoubleValue COMPANION_CLAUDE_DOLLARS = BUILDER
            .comment("The most all Elevenths may cost in a calendar month, in dollars, by the mod's own count at Anthropic's list prices.")
            .defineInRange("eleventhDollarsPerMonth", 10.0, 0.0, 10000.0);
    public static final ModConfigSpec.ConfigValue<String> COMPANION_CLAUDE_MODEL = BUILDER
            .comment("The quick model that decides what it does next.")
            .define("eleventhThinkingModel", "claude-haiku-5-5");
    public static final ModConfigSpec.ConfigValue<String> COMPANION_CLAUDE_WRITER = BUILDER
            .comment("The larger model that writes it a new skill when the quick one has failed at it twice. It gets one go, of at most about 5 cents with this one.")
            .define("eleventhLargerModel", "claude-sonnet-5-6");
    public static final ModConfigSpec.IntValue COMPANION_CLAUDE_HOURLY = BUILDER
            .comment("The most times one player's Eleventh may stop and think with Claude in an hour. Each has a count of its own.")
            .defineInRange("eleventhThoughtsPerHour", 120, 0, 10000);
    public static final ModConfigSpec.IntValue COMPANION_CLAUDE_SKILLS = BUILDER
            .comment("How many new skills one Eleventh may try to work out in a Minecraft day.")
            .defineInRange("eleventhNewSkillsPerDay", 3, 0, 100);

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
