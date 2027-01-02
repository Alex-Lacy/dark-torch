package darktorch.client.abyss;

import darktorch.abyss.mob.GevurahFires;
import darktorch.abyss.kin.ArchiveMobs;
import darktorch.abyss.kin.BeastMobs;
import darktorch.abyss.kin.MalkuthBeasts;
import darktorch.abyss.kin.QuietBeasts;
import darktorch.client.GevurahBlazeAnimations;
import darktorch.client.GevurahBlazeModel;
import darktorch.client.FurnaceGhastAnimations;
import darktorch.client.FurnaceGhastModel;
import darktorch.client.GevurahGhastAnimations;
import darktorch.client.GevurahGhastModel;
import darktorch.client.*;

/** Who {@link Actors} draws. */
final class Cast {
    private Cast() {}

    static void all() {
        Actors.add(new Actors.Part<>(BeastMobs.TREE_SERPENT, "daat/tree_serpent", TreeSerpentModel::createBodyLayer, TreeSerpentAnimations.IDLE, TreeSerpentAnimations.IDLE, TreeSerpentAnimations.IDLE))
                .sized(1, 0, 1).looks("none", 0).also(new SerpentCoils());
        Actors.add(new Actors.Part<>(QuietBeasts.GREY_OWL, "chokmah/grey_owl", GreyOwlModel::createBodyLayer, GreyOwlAnimations.PERCH, GreyOwlAnimations.FLY, GreyOwlAnimations.DEATH))
                .acts(GreyOwlAnimations.LIFT, GreyOwlAnimations.FLY).sized(1, 0.3f, 2).looks("head", 1);
        Actors.add(new Actors.Part<>(QuietBeasts.GLIMMER_BEETLE, "chokmah/glimmer_beetle", GlimmerBeetleModel::createBodyLayer, GlimmerBeetleAnimations.IDLE, GlimmerBeetleAnimations.MOVE, GlimmerBeetleAnimations.DEATH))
                .acts(GlimmerBeetleAnimations.ROLL).sized(0.8f, 0.2f, 3);
        Actors.add(new Actors.Part<>(QuietBeasts.WHEEL_MITE, "chokmah/wheel_mite", WheelMiteModel::createBodyLayer, WheelMiteAnimations.STAND, WheelMiteAnimations.ROLL, WheelMiteAnimations.DEATH))
                .acts(WheelMiteAnimations.TIP, WheelMiteAnimations.MEND).sized(0.9f, 0.2f, 2.4f).looks("none", 0);
        Actors.add(new Actors.Part<>(QuietBeasts.SIN_EATER, "binah/sin_eater", SinEaterModel::createBodyLayer, SinEaterAnimations.IDLE, SinEaterAnimations.MOVE, SinEaterAnimations.DEATH))
                .acts(SinEaterAnimations.EAT, SinEaterAnimations.TAKE).sized(1, 0.6f, 2.4f).also((e, partial) -> root -> root.getChild("body").getChild("load").getChild("sins").visible = e.laden());
        Actors.add(new Actors.Part<>(QuietBeasts.BLACK_DOG, "binah/black_dog", BlackDogModel::createBodyLayer, BlackDogAnimations.IDLE, BlackDogAnimations.MOVE, BlackDogAnimations.SIT))
                .acts(BlackDogAnimations.SIT, BlackDogAnimations.LOOK, BlackDogAnimations.LEAVE, BlackDogAnimations.NIP).sized(1, 0.7f, 2);
        Actors.add(new Actors.Part<>(darktorch.abyss.mob.NetzachMobs.GRIM, "binah/grim", GrimModel::createBodyLayer, GrimAnimations.IDLE, GrimAnimations.MOVE, GrimAnimations.SIT))
                .acts(GrimAnimations.SIT, GrimAnimations.LOOK, GrimAnimations.LEAVE, GrimAnimations.GUARD, GrimAnimations.BITE).sized(1, 0.8f, 5.51f).runs(GrimAnimations.TROT, 2.4f)
                .also((e, partial) -> root -> root.getChild("body").getChild("trunk").getChild("neck").getChild("rope").visible = e.roped());
        Actors.add(new Actors.Part<>(darktorch.abyss.mob.NetzachMobs.STONE_CHILD, "binah/stone_child", StoneChildModel::createBodyLayer, StoneChildAnimations.IDLE, StoneChildAnimations.MOVE, StoneChildAnimations.SIT))
                .acts(StoneChildAnimations.HOLD, StoneChildAnimations.SIT, StoneChildAnimations.GIVE, StoneChildAnimations.GLAD).sized(1, 0.35f, 3).runs(StoneChildAnimations.RUN, 2.4f).holds(0.6f, 0.35f).carries(0.55f, 0.3f);
        Actors.add(new Actors.Part<>(QuietBeasts.PALE_FISH, "binah/pale_fish", PaleFishModel::createBodyLayer, PaleFishAnimations.SWIM, PaleFishAnimations.SWIM, PaleFishAnimations.FLOP))
                .acts(PaleFishAnimations.DART, PaleFishAnimations.FLOP).sized(0.8f, 0.2f, 2).looks("none", 0);
        Actors.add(new Actors.Part<>(QuietBeasts.WHITE_HART, "chesed/white_hart", WhiteHartModel::createBodyLayer, WhiteHartAnimations.IDLE, WhiteHartAnimations.MOVE, WhiteHartAnimations.DEATH))
                .acts(WhiteHartAnimations.GRAZE, WhiteHartAnimations.START, WhiteHartAnimations.BOUND).sized(1, 0.6f, 2.2f).far(3);
        Actors.add(new Actors.Part<>(QuietBeasts.GOLDEN_DEER, "tiferet/golden_deer", GoldenDeerModel::createBodyLayer, GoldenDeerAnimations.IDLE, GoldenDeerAnimations.MOVE, GoldenDeerAnimations.DEATH))
                .acts(GoldenDeerAnimations.GRAZE, GoldenDeerAnimations.START, GoldenDeerAnimations.BOUND).sized(1, 0.6f, 2.2f).far(3);
        Actors.add(new Actors.Part<>(QuietBeasts.PEACOCK, "tiferet/peacock", PeacockModel::createBodyLayer, PeacockAnimations.IDLE, PeacockAnimations.MOVE, PeacockAnimations.DEATH))
                .acts(PeacockAnimations.CRY, PeacockAnimations.FAN, PeacockAnimations.FLEE).sized(1, 0.4f, 2.4f);
        Actors.add(new Actors.Part<>(QuietBeasts.SWORD_CROW, "gevurah/sword_crow", SwordCrowModel::createBodyLayer, SwordCrowAnimations.IDLE, SwordCrowAnimations.FLY, SwordCrowAnimations.DEATH))
                .acts(SwordCrowAnimations.HOP, SwordCrowAnimations.PECK, SwordCrowAnimations.CAW, SwordCrowAnimations.TAKE_OFF, SwordCrowAnimations.FLY).sized(1, 0.2f, 2);
        Actors.add(new Actors.Part<>(QuietBeasts.MILL_SHEEP, "yesod/mill_sheep", MillSheepModel::createBodyLayer, MillSheepAnimations.IDLE, MillSheepAnimations.MOVE, MillSheepAnimations.DEATH))
                .acts(MillSheepAnimations.GRAZE, MillSheepAnimations.BOLT).sized(1, 0.6f, 2.2f).far(3);
        Actors.add(new Actors.Part<>(QuietBeasts.MOON_DOG, "yesod/moon_dog", MoonDogModel::createBodyLayer, MoonDogAnimations.IDLE, MoonDogAnimations.MOVE, MoonDogAnimations.DEATH))
                .acts(MoonDogAnimations.RUN, MoonDogAnimations.HOWL, MoonDogAnimations.BITE, MoonDogAnimations.COWER, MoonDogAnimations.SIT).sized(1, 0.5f, 2);
        Actors.add(new Actors.Part<>(QuietBeasts.ENCHANTER, "yesod/enchanter", EnchanterModel::createBodyLayer, EnchanterAnimations.IDLE, EnchanterAnimations.MOVE, EnchanterAnimations.DEATH))
                .acts(EnchanterAnimations.SWAP, EnchanterAnimations.CAUGHT, EnchanterAnimations.PAY).sized(1, 0.4f, 2.2f);
        Actors.add(new Actors.Part<>(QuietBeasts.DROWNED_MOTH, "yesod/drowned_moth", DrownedMothModel::createBodyLayer, DrownedMothAnimations.FLY, DrownedMothAnimations.FLY, DrownedMothAnimations.DEATH))
                .acts(DrownedMothAnimations.LAND, DrownedMothAnimations.CLING).sized(0.7f, 0.1f, 2).looks("none", 0);
        Actors.add(new Actors.Part<>(ArchiveMobs.FILER, "hod/filer", FilerModel::createBodyLayer, FilerAnimations.IDLE, FilerAnimations.RUN, FilerAnimations.DEATH))
                .acts(FilerAnimations.SLEEP, FilerAnimations.WAKE, FilerAnimations.CLING, FilerAnimations.CARRY).sized(1, 0.25f, 3).holds(0.95f, 0.4f);
        Actors.add(new Actors.Part<>(ArchiveMobs.SHELVER, "hod/shelver", ShelverModel::createBodyLayer, ShelverAnimations.IDLE, ShelverAnimations.STRIDE, ShelverAnimations.DEATH))
                .acts(ShelverAnimations.WORK, ShelverAnimations.WALK, ShelverAnimations.HEARD, ShelverAnimations.SLAM, ShelverAnimations.SWAT).sized(1, 1.1f, 1.6f).far(4).looks("head", 0.5f);
        Actors.add(new Actors.Part<>(ArchiveMobs.WRITING_HAND, "hod/writing_hand", WritingHandModel::createBodyLayer, WritingHandAnimations.WRITE, WritingHandAnimations.WRITE, WritingHandAnimations.GO))
                .acts(WritingHandAnimations.COME, WritingHandAnimations.WRITE, WritingHandAnimations.POINT, WritingHandAnimations.GO).sized(1, 0, 1).looks("none", 0);
        Actors.add(new Actors.Part<>(ArchiveMobs.BOOKWORM, "hod/bookworm", BookwormModel::createBodyLayer, BookwormAnimations.IDLE, BookwormAnimations.MOVE, BookwormAnimations.DEATH))
                .acts(BookwormAnimations.EAT, BookwormAnimations.CURL).sized(1, 0.3f, 3);
        Actors.add(new Actors.Part<>(ArchiveMobs.WALL_EAR, "hod/wall_ear", WallEarModel::createBodyLayer, WallEarAnimations.LISTEN, WallEarAnimations.LISTEN, WallEarAnimations.LISTEN))
                .acts(WallEarAnimations.HEARD).sized(1, 0, 1).looks("none", 0);
        Actors.add(new Actors.Part<>(MalkuthBeasts.JACKAL, "malkuth/jackal", JackalModel::createBodyLayer, JackalAnimations.WAIT, JackalAnimations.PACE, JackalAnimations.WAIT))
                .acts(JackalAnimations.RUSH, JackalAnimations.BITE, JackalAnimations.CALL).sized(1, 0.4f, 2.2f).falls();
        Actors.add(new Actors.Part<>(MalkuthBeasts.ARROW_SNAKE, "malkuth/arrow_snake", ArrowSnakeModel::createBodyLayer, ArrowSnakeAnimations.WAIT, ArrowSnakeAnimations.CRAWL, ArrowSnakeAnimations.DIE))
                .acts(ArrowSnakeAnimations.LOOSE, ArrowSnakeAnimations.SPENT, ArrowSnakeAnimations.CRAWL).sized(1, 0.2f, 2).far(3).looks("none", 0);
        Actors.add(new Actors.Part<>(MalkuthBeasts.HAIRY_ONE, "malkuth/hairy_one", HairyOneModel::createBodyLayer, HairyOneAnimations.IDLE, HairyOneAnimations.MOVE, HairyOneAnimations.IDLE))
                .acts(HairyOneAnimations.CALL, HairyOneAnimations.BUTT, HairyOneAnimations.DANCE).sized(1, 0.6f, 2).falls();
        Actors.add(new Actors.Part<>(MalkuthBeasts.SCREECH_OWL, "malkuth/screech_owl", ScreechOwlModel::createBodyLayer, ScreechOwlAnimations.PERCH, ScreechOwlAnimations.FLY, ScreechOwlAnimations.PERCH))
                .acts(ScreechOwlAnimations.FLY, ScreechOwlAnimations.SNATCH, ScreechOwlAnimations.SCREECH).sized(1, 0.3f, 2).looks("head", 1).holds(0.5f, 0.6f).carries(0.62f, 0).falls();
        Actors.add(new Actors.Part<>(MalkuthBeasts.VULTURE, "malkuth/vulture", VultureModel::createBodyLayer, VultureAnimations.PERCH, VultureAnimations.SOAR, VultureAnimations.PERCH))
                .acts(VultureAnimations.SOAR, VultureAnimations.LAND, VultureAnimations.FEED).sized(1, 0.4f, 2).far(3).falls();
        Actors.add(new Actors.Part<>(MalkuthBeasts.RUST_OSTRICH, "malkuth/rust_ostrich", RustOstrichModel::createBodyLayer, RustOstrichAnimations.IDLE, RustOstrichAnimations.RUN, RustOstrichAnimations.IDLE))
                .acts(RustOstrichAnimations.KICK, RustOstrichAnimations.PECK).sized(1, 0.6f, 2).far(3).falls();
        Actors.add(new Actors.Part<>(GevurahFires.BLAZE, "gevurah/gevurah_blaze", GevurahBlazeModel::createBodyLayer, GevurahBlazeAnimations.IDLE, GevurahBlazeAnimations.MOVE, GevurahBlazeAnimations.DEATH))
                .acts(GevurahBlazeAnimations.WIND, GevurahBlazeAnimations.STROKE).sized(1, 0.3f, 2).far(4);
        Actors.add(new Actors.Part<>(GevurahFires.GHAST, "gevurah/gevurah_ghast", GevurahGhastModel::createBodyLayer, GevurahGhastAnimations.IDLE, GevurahGhastAnimations.MOVE, GevurahGhastAnimations.DEATH))
                .acts(GevurahGhastAnimations.SWELL, GevurahGhastAnimations.SPIT).sized(3.3f, 1.5f, 2).far(8).looks("head", 0.3f);
        Actors.add(new Actors.Part<>(GevurahFires.FURNACE, "gevurah/furnace_ghast", FurnaceGhastModel::createBodyLayer, FurnaceGhastAnimations.IDLE, FurnaceGhastAnimations.MOVE, FurnaceGhastAnimations.DEATH))
                .acts(FurnaceGhastAnimations.SHOOT, FurnaceGhastAnimations.DRAW, FurnaceGhastAnimations.DRAWING, FurnaceGhastAnimations.BLAST, FurnaceGhastAnimations.CHOKE, FurnaceGhastAnimations.SNUFF, FurnaceGhastAnimations.FALL, FurnaceGhastAnimations.LAND)
                .sized(5, 2.5f, 2).far(12).looks("head", 0.3f).glows(darktorch.abyss.mob.FurnaceGhast::lit)
                // It points its whole self at whoever it breathes on.
                .also((e, partial) -> {
                    float in = e.act() == 0 || e.act() > 4 ? 0 : e.act() > 2 ? 1 : Math.min(1, (e.tickCount - e.since() + partial) / 10), down = e.getXRot(partial) * in;
                    return root -> root.getChild("body").xRot += down * net.minecraft.util.Mth.DEG_TO_RAD;
                });
    }
}
