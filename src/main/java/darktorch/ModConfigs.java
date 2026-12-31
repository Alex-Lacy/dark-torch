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

    public static final ModConfigSpec.BooleanValue WOOD_KING_MUSIC = BUILDER
            .comment("The King of the Wood's duel has its own music. His spec leans toward a silent duel; this is AL's open question.")
            .define("woodKingMusic", true);

    public static final ModConfigSpec.BooleanValue YESOD_LOOP_PRICE = BUILDER
            .comment("Falling out of the bottom of Yesod brings you round to its top again. With this on, each time costs what climbing a floor does (a heart and the curse), and gives four seconds of slow falling.")
            .define("yesodLoopPrice", false);
    public static final ModConfigSpec.DoubleValue HOD_SWING_ECHO = BUILDER
            .comment("In Hod every blow lands twice. This is how hard a full swing that hit nothing comes back, as a share of what it would have done. At 0 it's only seen and heard. The panel's pick is to raise it to 0.25 once it has been played.")
            .defineInRange("hodSwingEcho", 0.0, 0.0, 1.0);
    public static final ModConfigSpec.BooleanValue FLOOR_DAMAGE_PASS = BUILDER
            .comment("Balance's damage pass of 25 December (balance/floor-changes.md, Part B): Abyss mobs, the Grave Warden and the Greater Ophan hit harder,",
                    "and the Warden has 600 health. Not yet seen by AL. Off puts back the numbers from before.")
            .define("floorDamagePass", true);
    public static final ModConfigSpec.IntValue EXECUTIONER_HEALTH = BUILDER
            .comment("The Executioner's health (balance/floor-changes.md, Part N3), in line with the other bosses since 26 December. It was 1024 before that, and 1500 in his spec.")
            .defineInRange("executionerHealth", 2000, 100, 10000);
    public static final ModConfigSpec.BooleanValue EXECUTIONER_IN_LINE = BUILDER
            .comment("The Executioner's blows keep the other bosses' rules: light armour takes at most half again, nobody dies of one blow from full health, and he takes",
                    "no more than 8 hearts in any 3 seconds. The block is outside all of it. Off puts back his blows from before.")
            .define("executionerInLine", true);
    public static final ModConfigSpec.IntValue DIVIDER_REST = BUILDER
            .comment("How long the Divider rests after each use, in seconds (balance/floor-changes.md, Part R5; AL asked for 15 to 20). It was 60 before 26 December.")
            .defineInRange("dividerRestSeconds", 20, 1, 3600);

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

    /** From AL's answer of 26 December: the dead there keep getting up, so they have to be slower about it. */
    public static final ModConfigSpec.IntValue BODY_LIES_FIRST = BUILDER
            .comment("Netzach: how long something you killed lies before it gets up, in seconds. The first time.")
            .defineInRange("netzachBodyLiesFirst", 12, 1, 3600);
    public static final ModConfigSpec.IntValue BODY_LIES_SECOND = BUILDER
            .comment("The second time.")
            .defineInRange("netzachBodyLiesSecond", 24, 1, 3600);
    public static final ModConfigSpec.IntValue BODY_LIES_AFTER = BUILDER
            .comment("Every time from the third on.")
            .defineInRange("netzachBodyLiesAfter", 36, 1, 3600);
    public static final ModConfigSpec.IntValue BODY_RISES_MOST = BUILDER
            .comment("How often one body can get up again. Killed after that, it stays dead. 0 is no limit.")
            .defineInRange("netzachBodyRisesMost", 0, 0, 1000);
    public static final ModConfigSpec.DoubleValue KETER_TRAIL_HOURS = BUILDER
            .comment("About how many hours somebody spends in Keter between one second trail of footprints and the next. 0 is never.")
            .defineInRange("keterTrailHours", 3.0, 0.0, 1000.0);
    public static final ModConfigSpec.IntValue BODIES_FOLLOW_MOST = BUILDER
            .comment("How many bodies can be up and after one player at once. It was 8 before 26 December 2026.")
            .defineInRange("netzachBodiesFollowMost", 12, 1, 100);
    public static final ModConfigSpec.IntValue BODIES_NEAR_MOST = BUILDER
            .comment("How many bodies, lying or up, there can be within 48 blocks of each other. One more, and the oldest crumbles. It was 14 before 26 December 2026.")
            .defineInRange("netzachBodiesNearMost", 20, 1, 200);

    public static final ModConfigSpec.BooleanValue HEARSAY = BUILDER
            .comment("In Da'at, now and then, a player sees something they once typed on this server. At most eight lines are kept for each player, with that player's own data.",
                    "They are never logged and never shown to anyone else. Off keeps none and shows none.")
            .define("hearsay", true);
    public static final ModConfigSpec.BooleanValue HEARSAY_WHISPERS = BUILDER
            .comment("Whether lines a player whispered can be among them.")
            .define("hearsayWhispers", true);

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
