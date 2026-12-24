package darktorch.companion;

/** The pictures it can think, in the order they stand on the bubble texture. ITEM shows the item sent with it. */
public enum Bubble {
    NONE, HEART, BANG, WHAT, NO, SLEEP, TEAR, NOTE, ANGER, BARRED, ONE, TWO, THREE, ITEM, ITEM_WHAT, ITEM_NO;

    private static final Bubble[] ALL = values();

    public static Bubble byId(int id) {
        return id < 0 || id >= ALL.length ? NONE : ALL[id];
    }

    public boolean showsItem() {
        return this == ITEM || this == ITEM_WHAT || this == ITEM_NO;
    }
}
