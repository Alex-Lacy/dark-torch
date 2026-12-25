package darktorch.client.fight;

import darktorch.fight.Obelus;
import net.minecraft.world.phys.Vec3;

/** The Obelus, as far as its picture needs to know: where its feet are. */
final class Dividers {
    private Dividers() {}

    static void read(Obelus e, FightState s) {
        Vec3 l = e.foot(true, s.partialTick), r = e.foot(false, s.partialTick);
        s.more[0] = (float) l.x;
        s.more[1] = (float) l.y;
        s.more[2] = (float) l.z;
        s.more[3] = (float) r.x;
        s.more[4] = (float) r.y;
        s.more[5] = (float) r.z;
    }
}
