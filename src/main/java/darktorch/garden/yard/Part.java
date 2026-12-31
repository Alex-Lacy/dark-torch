package darktorch.garden.yard;

import java.util.Locale;

/** What a child can wear or hold, where it goes, and which way it leans her (The Yard, section 5): heavy is under nothing and light is over it. */
public enum Part {
    HORNS(Place.HEAD, -1), BUCKET(Place.HEAD, -1), LEAF_HAT(Place.HEAD, 1), POT(Place.HEAD, 0), SCARF(Place.HEAD, 0), MASK(Place.HEAD, -1),
    HOOP(Place.HANDS, 0), BOAT(Place.HANDS, -1), BELL(Place.HANDS, 0), FEATHER(Place.HANDS, 1),
    SNAIL(Place.RIDER, 1);

    public enum Place {HEAD, HANDS, RIDER}

    /** It grows for its first three gifts, and what she does with it gets better up to the twelfth. */
    public static final int LARGEST = 3, MOST = 12;

    public final Place place;
    public final int leans;

    Part(Place place, int leans) {
        this.place = place;
        this.leans = leans;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
