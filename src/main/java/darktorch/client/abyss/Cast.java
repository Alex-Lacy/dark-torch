package darktorch.client.abyss;

import darktorch.abyss.kin.BeastMobs;
import darktorch.client.GreatBoarAnimations;
import darktorch.client.GreatBoarModel;

/** Who {@link Actors} draws. */
final class Cast {
    private Cast() {}

    static void all() {
        Actors.add(new Actors.Part<>(BeastMobs.BOAR, "netzach/great_boar", GreatBoarModel::createBodyLayer, GreatBoarAnimations.IDLE, GreatBoarAnimations.MOVE, GreatBoarAnimations.DEATH))
                .acts(GreatBoarAnimations.PAW, GreatBoarAnimations.CHARGE, GreatBoarAnimations.SKID, GreatBoarAnimations.GORE).rises(GreatBoarAnimations.RISE).sized(1, 0.9f, 2.4f);
    }
}
