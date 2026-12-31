package darktorch.garden.fledge;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What a server's owner can choose about the loft, in config/darktorch-garden-fledge.toml. */
final class FledgeConfig {
    private FledgeConfig() {}

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static final ModConfigSpec.BooleanValue KETER_STAYS = BUILDER
            .comment("What a loft bird does when it's let go in Keter, where nothing lives. false: it flies through and is gone, and never lands there.",
                    "true: it won't leave you, and stays on your fist for as long as you are there with that hand empty. Either way it takes Keter's colour and learns what Keter teaches.",
                    "/darktorch garden_fledge keter passes and stays change this.")
            .define("keterBirdStaysOnFist", false);

    static final ModConfigSpec SPEC = BUILDER.build();

    static boolean keterStays() {
        return SPEC.isLoaded() && KETER_STAYS.get();
    }
}
