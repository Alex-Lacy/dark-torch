package darktorch.garden.makeshift.play.more;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What a server can switch off about makeshifts, in serverconfig/darktorch-makeshifts-server.toml of each world. */
public final class RainConfig {
    private RainConfig() {}

    static final String FILE = "darktorch-makeshifts-server.toml";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue WETS_FARMLAND = BUILDER
            .comment("The small cloud over a makeshift with the Rain mark keeps the farmland under it wet. It does nothing else, and nothing at all in the Abyss.")
            .define("rainWetsFarmland", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** Before it has been read, as it says when nobody has touched it. */
    static boolean wets() {
        return !SPEC.isLoaded() || WETS_FARMLAND.get();
    }
}
