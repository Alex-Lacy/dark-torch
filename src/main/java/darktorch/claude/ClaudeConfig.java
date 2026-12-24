package darktorch.claude;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The server owner's settings for everything that uses Claude, in config/darktorch-claude.toml. Kept on the server and never sent to players. The key isn't here: see {@link Account}. */
public final class ClaudeConfig {
    private ClaudeConfig() {}

    /** Each relic adds a section of its own to this before it is built. */
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder().comment(
            "Dark Torch's Book of Raziel and its machine, and the Eleventh, think with Claude, on the server owner's own Anthropic account.",
            "They do nothing with it, and cost nothing, until there is a key. THE KEY DOESN'T GO IN THIS FILE, which people share with their modpacks.",
            "Put it in darktorch-claude/key.txt, in the server's (or the game's) main folder, where it says how. Then run /darktorch claude reload.");

    static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Everything that uses Claude, on or off. /darktorch claude on and off change this.")
            .define("enabled", true);
    static final ModConfigSpec.DoubleValue DOLLARS = BUILDER
            .comment("The most it may all cost together in a calendar month, in dollars, by the mod's own count at Anthropic's list prices.",
                    "When that is spent it all stops until the next month. For a second lock, set a limit in the Claude Console too.")
            .defineInRange("dollarsPerMonth", 10.0, 0.0, 100000.0);
}
