package darktorch.garden.goat;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The two switches on the goats' page. They're each player's own, and nothing's sent to the server. */
public final class GoatSettings {
    private GoatSettings() {}

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue QUIET = BUILDER.comment("The goats make no sound.").define("quietGoats", false);
    public static final ModConfigSpec.BooleanValue NAMELESS = BUILDER.comment("Other people's goats don't show their names.").define("hideOtherGoatNames", false);
    static final ModConfigSpec SPEC = BUILDER.build();
}
