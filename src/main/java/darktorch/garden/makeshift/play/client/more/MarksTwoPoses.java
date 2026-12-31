package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.play.more.MarksTwoActs.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import java.util.Map;

/** How the wants and the moves of the marks puff, fan, laurel, moon and root look. */
public final class MarksTwoPoses {
    private MarksTwoPoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.ofEntries(
            // What shows of it is over its walk, and in always.
            Map.entry(STRUTS, (b, t, m) -> {}),
            Map.entry(SHOWS, (b, t, m) -> FanPoses.shows(b, t)),
            Map.entry(WATCHES, FanPoses::watches),
            Map.entry(CHEERS, (b, t, m) -> LaurelMarkPoses.cheer(b, t, light(m))),
            Map.entry(JOINS, (b, t, m) -> LaurelMarkPoses.joins(b, t, light(m))),
            Map.entry(CLAPS, (b, t, m) -> LaurelMarkPoses.claps(b, t)),
            Map.entry(LEAPS, (b, t, m) -> MoonPoses.leaps(b, t)),
            Map.entry(MOONS, (b, t, m) -> MoonPoses.looksUp(b, t)),
            Map.entry(DUCKS, (b, t, m) -> MoonPoses.ducks(b, t)),
            Map.entry(PLANTS, (b, t, m) -> RootPoses.plants(b, t)),
            Map.entry(PLANTED, (b, t, m) -> RootPoses.planted(b, t)),
            Map.entry(TUGGED, RootPoses::tugged),
            Map.entry(OUT, (b, t, m) -> RootPoses.comesOut(b, t, light(m))),
            Map.entry(HOLDS_ON, (b, t, m) -> RootPoses.holdsOn(b, t)),
            Map.entry(TUGS, RootPoses::tugs),
            Map.entry(TIRED, (b, t, m) -> RootPoses.tired(b, t)),
            Map.entry(FALLS, (b, t, m) -> RootPoses.falls(b, t)),
            Map.entry(TAPS, (b, t, m) -> RootPoses.taps(b, t)),
            Map.entry(BLOWS, (b, t, m) -> PuffPoses.blows(b, t)),
            Map.entry(POPS, (b, t, m) -> PuffPoses.pops(b, t, light(m))));

    /** 1 in wool, and a tenth in copper, as the signature moves have it. */
    private static float light(Makeshift m) {
        float weight = 0;
        for (int i = 0; i < 3; i++) weight += m.family(i).weight / 3f;
        return (float) Math.pow(Math.max(1, weight), -1.3);
    }

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        FanPoses.always(b, m, partial);
    }

    /** A signature move. {@code light} is 1 in wool, and a tenth in copper. */
    public static void move(Move move, Body b, float t, Makeshift m, float light) {
        switch (move) {
            case PUFF -> PuffPoses.move(b, t, light);
            case STRUT -> FanPoses.move(b, t, light);
            case POSE -> LaurelMarkPoses.cheer(b, t, light);
            case LEAP -> MoonPoses.move(b, t, light);
            case PLANT -> RootPoses.move(b, t, light);
            default -> {}
        }
    }
}
