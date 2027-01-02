package darktorch.garden.makeshift.life.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What a player can turn down about makeshifts, in config/darktorch-makeshifts-client.toml, so that it can be set before any world is opened. */
public final class LifeConfig {
    private LifeConfig() {}

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue QUIET = BUILDER
            .comment("Makeshifts make their sounds much more quietly.")
            .define("quietSounds", false);
    public static final ModConfigSpec.BooleanValue NO_POP = BUILDER
            .comment("No puff of soot at the moment a makeshift wakes and pops down to its own size.")
            .define("noPopFlash", false);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
