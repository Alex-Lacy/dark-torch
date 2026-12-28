package darktorch.relic;

/** What relics keep in memory belongs to the world that is running: when the server stops, all of it is forgotten, so none of it reaches the next world opened. */
public final class WorldState {
    private WorldState() {}

    public static void forget() {
        RedDeath.forgetWorld();
        FollowedSteps.forgetWorld();
        Sleepwalker.forgetWorld();
        Ouroboros.forgetWorld();
        SecondHand.forgetWorld();
        HodRelics.forgetWorld();
        Wings.forgetWorld();
        CrownOfTheWood.forgetWorld();
        GoldenChain.forgetWorld();
        VotiveCandle.forgetWorld();
        KeptHeartBlock.forgetWorld();
        Grim.forgetWorld();
        SootJarItem.forgetWorld();
        ClarentItem.forgetWorld();
        Divider.forgetWorld();
        PareidoliaItem.forgetWorld();
        Wedjat.forgetWorld();
        YesodRelics.forgetWorld();
        NehushtanBlock.forgetWorld();
        ClerksCrown.forgetAll();
        HodArms.forgetAll();
        TiferetRelics.closeAll();
        GauntletItem.DUELS.clear();
        MileAMinute.GROWING.clear();
    }
}
