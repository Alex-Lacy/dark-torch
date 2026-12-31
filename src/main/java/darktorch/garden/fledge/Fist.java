package darktorch.garden.fledge;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Somebody's fist, held up for a bird, for everyone who can see them to draw.
 *
 * @param up it's held up
 * @param bird the marks of the bird on it, or null for none
 * @param body the entity that bird is in the world, which isn't drawn while it's on the fist
 * @param since the game time its feet touch, which can be a few ticks from now
 * @param lands how well it flew here, which is how it lands; clean for one that didn't fly
 * @param beat it was caught on the beat
 */
public record Fist(boolean up, @Nullable Marks bird, boolean stray, boolean chick, int body, long since, Grade lands, boolean beat) {
    public Fist(boolean up, @Nullable Marks bird, boolean stray, boolean chick, int body, long since) {
        this(up, bird, stray, chick, body, since, Grade.CLEAN, false);
    }

    public static final Fist DOWN = new Fist(false, null, false, false, 0, 0);
    public static final Fist RAISED = new Fist(true, null, false, false, 0, 0);

    /** Where a bird's feet go on it, as its owner sees it: across to the main arm's side, down, and forward (blocks). */
    private static final double ACROSS = 0.5, BELOW = 0.5, AHEAD = 1.5;

    static final StreamCodec<ByteBuf, Fist> STREAM = StreamCodec.of((buf, f) -> {
        buf.writeByte((f.up ? 1 : 0) | (f.bird == null ? 0 : 2) | (f.stray ? 4 : 0) | (f.chick ? 8 : 0) | f.lands.ordinal() << 4 | (f.beat ? 64 : 0));
        if (f.bird == null) return;
        buf.writeLong(f.bird.packed());
        ByteBufCodecs.VAR_INT.encode(buf, f.body);
        buf.writeLong(f.since);
    }, buf -> {
        int n = buf.readByte();
        boolean bird = (n & 2) != 0;
        return new Fist((n & 1) != 0, bird ? Marks.unpacked(buf.readLong()) : null, (n & 4) != 0, (n & 8) != 0, bird ? ByteBufCodecs.VAR_INT.decode(buf) : 0, bird ? buf.readLong() : 0, Named.at(Grade.values(), n >> 4 & 3), (n & 64) != 0);
    });

    /** Where somebody's fist is, held up. */
    static Vec3 of(Player p) {
        return of(p, p.getXRot());
    }

    /** Where a flier's feet are in the basket on somebody's back: up, behind them, and to their left (blocks). */
    private static final double BASKET_UP = 1.15, BASKET_BEHIND = 0.5, BASKET_LEFT = 0.32;

    static Vec3 basket(Player p) {
        Vec3 ahead = Vec3.directionFromRotation(0, p.yBodyRot);
        return p.position().add(0, p.isCrouching() ? BASKET_UP - 0.2 : BASKET_UP, 0).add(ahead.scale(-BASKET_BEHIND)).add(new Vec3(ahead.z, 0, -ahead.x).scale(BASKET_LEFT));
    }

    /** The same, if they looked up or down by this much. */
    static Vec3 of(Player p, float pitch) {
        Vec3 look = Vec3.directionFromRotation(pitch, p.getYRot());
        double yaw = Math.toRadians(p.getYRot());
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw)).scale(p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1);
        Vec3 up = right.cross(look).scale(p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1);
        return p.getEyePosition().add(look.scale(AHEAD)).add(right.scale(ACROSS)).subtract(up.scale(BELOW));
    }
}
