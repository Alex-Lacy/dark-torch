package darktorch.garden.yard;

import java.util.Locale;

/** How a child joins in. She has one for life, and nothing she's given changes it. */
public enum Temperament {
    /** Goes first. */
    BOLD,
    /** Watches first, and peeks round things. */
    SHY,
    /** Lines everything up. */
    CAREFUL,
    /** Falls over on purpose. */
    SILLY,
    /** Fetches, and pats whoever fell. */
    KIND;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
