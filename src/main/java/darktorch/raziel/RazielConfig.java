package darktorch.raziel;

import darktorch.claude.ClaudeConfig;
import darktorch.raziel.core.Plea;
import darktorch.raziel.core.Reckoner;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The server owner's settings for the Book of Raziel. Kept on the server and never sent to players. They are a section of config/darktorch-claude.toml. */
public final class RazielConfig {
    private RazielConfig() {}

    private static final ModConfigSpec.Builder BUILDER = ClaudeConfig.BUILDER.comment("The Book of Raziel, and its machine.").push("raziel");

    static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Whether they may use Claude. Without it the Book only searches its own pages.")
            .define("enabled", true);
    static final ModConfigSpec.DoubleValue SHARE = BUILDER
            .comment("The most of dollarsPerMonth they may use, from 0 to 1. The rest is left for the Eleventh.")
            .defineInRange("share", 0.7, 0.0, 1.0);
    static final ModConfigSpec.ConfigValue<String> MODEL = BUILDER
            .comment("The model that answers most questions (about a tenth of a cent each).")
            .define("model", "claude-haiku-5-5");
    static final ModConfigSpec.ConfigValue<String> DEEP_MODEL = BUILDER
            .comment("The larger model, for questions that need several facts worked together (roughly 13 cents each on Opus, 6 on claude-sonnet-5-6).",
                    "Set it to the same as model to never use a larger one.")
            .define("deepModel", "claude-opus-5-6");
    static final ModConfigSpec.DoubleValue PLAYER_SHARE = BUILDER
            .comment("The most of that any one player may use. Doesn't apply to the owner of a single-player world.")
            .defineInRange("playerShare", 0.2, 0.0, 1.0);
    static final ModConfigSpec.IntValue QUESTIONS_A_DAY = BUILDER
            .comment("Questions each player may have answered in a day. It turns at the server's midnight.")
            .defineInRange("questionsPerDay", 30, 0, 1000);
    static final ModConfigSpec.IntValue DEEP_A_DAY = BUILDER
            .comment("How many of those may go to the larger model.")
            .defineInRange("deepQuestionsPerDay", 3, 0, 1000);
    static final ModConfigSpec.IntValue PLEAS_A_DAY = BUILDER
            .comment("Failed pleas for a seal each player may make in a day, all seals together. The larger model judges them (about 2 cents each on Opus).")
            .defineInRange("pleasPerDay", 3, 0, 1000);
    static final ModConfigSpec.EnumValue<Plea.Newcomers> NEWCOMER_OPENS = BUILDER
            .comment("Which seals a player who has never faced the thing can still argue open: SMALL ones only, ANY, or NEVER.")
            .defineEnum("newcomerOpens", Plea.Newcomers.SMALL);
    static final ModConfigSpec.IntValue SECONDS_BETWEEN = BUILDER
            .comment("Seconds a player waits between questions.")
            .defineInRange("secondsBetweenQuestions", 10, 0, 3600);
    static final ModConfigSpec.IntValue KEEP_LOG_DAYS = BUILDER
            .comment("Days to keep the log of questions and answers in darktorch-claude/raziel-log, which operators can read. 0 keeps none.")
            .defineInRange("keepLogDays", 14, 0, 365);
    static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED = BUILDER
            .comment("Names of players he won't answer.")
            .defineListAllowEmpty("blockedPlayers", List.of(), () -> "", o -> o instanceof String);

    /** What the Book does by itself, outside the machine. */
    enum BookAlone { SILENT, FULL }

    static final ModConfigSpec.EnumValue<BookAlone> BOOK_ALONE = BUILDER
            .comment("The Book standing by itself, out of the machine: SILENT only says that it needs an interface, FULL answers as it does in the machine.")
            .defineEnum("bookAlone", BookAlone.SILENT);
    static {
        BUILDER.comment("The machine with no Book in it gives some false answers on purpose. How often, from 0 (never) to 1 (always), by how secret the thing asked about is.").push("machineLies");
    }
    static final ModConfigSpec.DoubleValue LIES_ORDINARY = BUILDER
            .comment("What the wiki, the recipes and the game's own text already say.")
            .defineInRange("ordinary", 0.1, 0.0, 1.0);
    static final ModConfigSpec.DoubleValue LIES_HIDDEN = BUILDER
            .comment("What only the mod's code knows.")
            .defineInRange("hidden", 0.33, 0.0, 1.0);
    static final ModConfigSpec.DoubleValue LIES_HINTED = BUILDER
            .comment("Ways players are meant to find for themselves. When it doesn't lie it gives the first hint.")
            .defineInRange("hinted", 0.5, 0.0, 1.0);
    static final ModConfigSpec.DoubleValue LIES_SEALED = BUILDER
            .comment("What Raziel keeps under a seal or a lock. Below 1, asking the machine again and again will get past any seal in the end.")
            .defineInRange("sealed", 1.0, 0.0, 1.0);
    static {
        BUILDER.pop();
    }

    static Reckoner.Chances lies() {
        return new Reckoner.Chances(LIES_ORDINARY.get(), LIES_HIDDEN.get(), LIES_HINTED.get(), LIES_SEALED.get());
    }

    static {
        BUILDER.pop();
    }

    /** Puts all of the above in the settings file. */
    static void define() {}

    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();
    /** For the player's own screen. */
    public static final ModConfigSpec.BooleanValue PLAIN_TEXT = CLIENT
            .comment("Show Raziel's words at once, instead of in glyphs that turn into words.")
            .define("plainText", false);
    static final ModConfigSpec CLIENT_SPEC = CLIENT.build();
}
