package darktorch.client.fight;

import darktorch.fight.Hinderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Where the Hinderer's eye is, and how far its lids are down. */
final class Arc {
    private Arc() {}

    static void read(Hinderer e, FightState s) {
        Entity who = e.watching();
        float taken = e.taken();
        Vec3 eye = e.position().add(0, 1.6, 0), to = who == null ? eye.add(Vec3.directionFromRotation(0, e.getYRot())) : who.getEyePosition(s.partialTick);
        // It slides from your face to what you're looking at, so you can see it being taken in.
        if (taken > 0) to = to.lerp(e.drawn(), Mth.clamp(taken * 1.2f - 0.2f, 0, 1));
        Vec3 look = to.subtract(eye).normalize().yRot((float) Math.toRadians(s.bodyRot));
        s.more[0] = (float) look.x;
        s.more[1] = (float) look.y;
        s.more[2] = (float) look.z;
        s.more[3] = e.lid() / (float) Hinderer.LIDS;
        s.more[4] = s.ageInTicks;
    }
}
