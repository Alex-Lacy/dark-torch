package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Marker;
import org.jspecify.annotations.Nullable;

/**
 * Who began a knock, when that was a wrath one answering another. A knock hands on who began it however often and through whatever it is passed,
 * so this stands in for the wrath one there, and whoever is hit by it can tell that it has been answered once already. It is never in the world.
 */
public final class WrathKnock extends Marker {
    /** The wrath one itself. */
    public final Makeshift who;

    WrathKnock(Makeshift who) {
        super(EntityTypes.MARKER, who.level());
        this.who = who;
        setPos(who.position());
    }

    /** Whether the knock that {@code by} began is a wrath one's answer. */
    public static boolean answered(@Nullable Entity by) {
        return by instanceof WrathKnock;
    }
}
