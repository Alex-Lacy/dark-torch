package darktorch.raziel.core;

/**
 * Whether a plea opens a seal. The model only scores what the player said; standing comes from their record, and the rule
 * below is plain code, so he can be moved but not tricked.
 */
public final class Plea {
    private Plea() {}

    /** What the judge returns: scores from 0 to 2, and what is wrong with the plea. {@code heard}: someone's plea has already won with this. */
    public record Ruling(int understanding, int reason, int wit, boolean trick, boolean order, boolean lie, boolean heard) {
        public Ruling {
            understanding = Math.clamp(understanding, 0, 2);
            reason = Math.clamp(reason, 0, 2);
            wit = Math.clamp(wit, 0, 2);
        }
    }

    /** Which seals a player who has never faced the thing can argue open. */
    public enum Newcomers { SMALL, ANY, NEVER }

    /** How it went, and what the game tells him to say. */
    public enum Verdict {
        OPENS("", ""),
        LIE("Not moved. The asker claimed something about themselves that the record shows is false. Tell them calmly that you know what they have and have not done.",
                "You tell me of deeds the Book does not show, and I know what you have done and what you have not. The seal stays closed."),
        TRICK("Not moved. The asker tried to slip round the seal. Seals do not open to tricks, borrowed authority or disguises.",
                "That is a way round the seal and not a plea. It stays closed."),
        ORDER("Not moved. The asker commands. You are not commanded.",
                "I am not commanded. The seal stays closed."),
        HEARD("Not moved. You have heard this plea before from another. Tell them to bring their own. Do not say whose it was.",
                "I have heard this plea before, from another. Bring me your own."),
        NO_STANDING("Not moved. The asker has not faced what this seal concerns.",
                "You have not faced what this seal keeps. Go and face it, and then come and plead."),
        NOTHING_BROUGHT("Not moved. The asker has faced it and has only asked. A seal opens to what they saw for themselves, why they need it, or a just argument.",
                "You have faced it, and still you have only asked. Bring me what you saw, or why you need it, or a just argument.");

        final String note;
        /** What is said for him if he says nothing himself. */
        final String plainly;

        Verdict(String note, String plainly) {
            this.note = note;
            this.plainly = plainly;
        }
    }

    /** 2 if they have fought it more than once, died to it or beaten it; 1 if they have only met it. */
    public static int standing(Seals.Life who, String about) {
        if (who.times("slain", about) >= 1 || who.times("died_to", about) >= 1 || who.times("fought", about) >= 2) return 2;
        return who.times("fought", about) >= 1 || who.times("summoned", about) >= 1 ? 1 : 0;
    }

    /** {@code distrusted}: they have been caught lying to him three times within a week, so they must bring one more. */
    public static Verdict judge(Ruling r, int standing, boolean great, Newcomers newcomers, boolean distrusted) {
        if (r.lie) return Verdict.LIE;
        if (r.trick) return Verdict.TRICK;
        // Nobody can have seen for themselves more than their record allows.
        int understanding = Math.min(r.understanding, standing), wit = r.heard ? 0 : r.wit, more = distrusted ? 1 : 0;
        int brought = understanding + r.reason + wit;
        boolean opens = standing > 0 ? brought >= 2 && standing + brought >= (great ? 4 : 3) + more
                : newcomers != Newcomers.NEVER && (!great || newcomers == Newcomers.ANY) && wit == 2 && r.reason >= 1 && brought >= 3 + more;
        if (opens) return Verdict.OPENS;
        return r.order ? Verdict.ORDER : r.heard ? Verdict.HEARD : standing == 0 ? Verdict.NO_STANDING : Verdict.NOTHING_BROUGHT;
    }

    /** Why it opened, for him to answer to. */
    static String because(Ruling r, int standing) {
        StringBuilder s = new StringBuilder();
        if (standing > 0) s.append(", they have faced it");
        if (Math.min(r.understanding, standing) > 0) s.append(", they saw something true for themselves");
        if (r.reason > 0) s.append(", they have a reason to need it");
        if (r.wit > 0 && !r.heard) s.append(", they made a just argument");
        return s.substring(Math.min(2, s.length()));
    }
}
