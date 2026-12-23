package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The shape of one giant's sword, or of the piece of it that's left. It's drawn whole and smooth on each player's screen
 * (GreatSwordRenderer), and stands in the world as unseen half-block corners (GreatSwordBlock), both worked out from this.
 *
 * @param point where its point is, from the low corner of the block that holds it
 * @param dir   the way its hilt lies from there
 * @param face  the way its flat looks
 * @param blade how long the blade is, @param wide half how wide, at its usual
 * @param from  how far from the point it begins, @param to and ends; anything short of the whole is a ragged break
 * @param skin  0 clean steel, 1 bloodied, 2 long left to rust
 */
public record GreatSword(Style style, Vec3 point, Vec3 dir, Vec3 face, double blade, double wide, double from, double to, int skin, boolean brass) {
    public enum Style { LONG, BROAD, FLAME, FALCHION, SAW, NEEDLE, LEAF }

    static final int STEEL = 0, GUARD = 1, GRIP = 2;

    public static final Codec<GreatSword> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, Style.values().length - 1).fieldOf("style").forGetter(s -> s.style.ordinal()), Vec3.CODEC.fieldOf("point").forGetter(GreatSword::point), Vec3.CODEC.fieldOf("dir").forGetter(GreatSword::dir), Vec3.CODEC.fieldOf("face").forGetter(GreatSword::face),
            Codec.DOUBLE.fieldOf("blade").forGetter(GreatSword::blade), Codec.DOUBLE.fieldOf("wide").forGetter(GreatSword::wide), Codec.DOUBLE.fieldOf("from").forGetter(GreatSword::from), Codec.DOUBLE.fieldOf("to").forGetter(GreatSword::to),
            Codec.intRange(0, 2).fieldOf("skin").forGetter(GreatSword::skin), Codec.BOOL.fieldOf("brass").forGetter(GreatSword::brass)
    ).apply(i, (style, point, dir, face, blade, wide, from, to, skin, brass) -> new GreatSword(Style.values()[style], point, dir, face, blade, wide, from, to, skin, brass)));

    /** The way its edges lie: this side of the blade is the left one, and the other the right. */
    public Vec3 side() {
        return dir.cross(face).normalize();
    }

    /** How far the blade reaches to one side, so far up from its point. */
    public double edge(double t, boolean right) {
        double k = t / blade, w = wide * switch (style) {
            case LONG -> 0.76 + 0.24 * k;
            case BROAD -> k > 0.94 ? 0.8 : 1.2;
            case FLAME -> 0.92 + (right ? -0.24 : 0.24) * Math.sin(t * 2.2 / Math.sqrt(wide));
            case FALCHION -> right ? 1.5 - 0.85 * k : 0.62;
            case SAW -> right ? 0.72 + 0.5 * (t / (wide * 1.5) - Math.floor(t / (wide * 1.5))) : 0.85;
            case NEEDLE -> 0.3 + 0.2 * k;
            case LEAF -> 0.68 + 0.55 * Math.sin(Math.PI * Math.min(1, k * 1.15));
        };
        return Math.min(w, t * (style == Style.NEEDLE ? 0.16 : 0.5));
    }

    /** Whether its edges bend, so that it has to be drawn in short lengths. */
    public boolean wavy() {
        return style == Style.FLAME || style == Style.SAW || style == Style.LEAF;
    }

    /** Half how thick it is down the middle. */
    public double thick() {
        return 0.03 + wide * 0.13;
    }

    public double guard() {
        return 0.12 + wide * 0.36;
    }

    public double span() {
        return 0.2 + wide * 1.95;
    }

    public double grip() {
        return 0.5 + wide * 2.3;
    }

    public double hand() {
        return 0.05 + wide * 0.2;
    }

    public double knob() {
        return 0.08 + wide * 0.32;
    }

    public double whole() {
        return blade + guard() + grip() + knob() * 2;
    }

    public Vec3 at(double t) {
        return point.add(dir.scale(t));
    }

    public AABB bounds() {
        return new AABB(at(from), at(Math.min(to, whole()))).inflate(span() + 0.6);
    }

    /** The unseen corners it fills, by block from the one that holds it: the low eight bits are BladeBlock's mask, and the rest says what of. */
    Long2IntOpenHashMap cells() {
        AABB b = bounds();
        return cells((int) Math.floor(b.minX), (int) Math.floor(b.minZ), (int) Math.floor(b.maxX), (int) Math.floor(b.maxZ));
    }

    /** The same, but only within these columns. */
    Long2IntOpenHashMap cells(int x0, int z0, int x1, int z1) {
        Long2IntOpenHashMap out = new Long2IntOpenHashMap();
        AABB b = bounds();
        Vec3 side = side();
        double end = Math.min(to, whole()), guard = guard(), grip = grip(), hand = Math.max(0.27, hand()), knob = knob(), flat = Math.max(0.34, thick());
        for (int x = Math.max(x0, (int) Math.floor(b.minX)); x <= Math.min(x1, (int) Math.floor(b.maxX)); x++)
            for (int z = Math.max(z0, (int) Math.floor(b.minZ)); z <= Math.min(z1, (int) Math.floor(b.maxZ)); z++)
                for (int y = (int) Math.floor(b.minY); y <= (int) Math.floor(b.maxY); y++) {
                    int mask = 0, part = STEEL;
                    for (int k = 0; k < 8; k++) {
                        double dx = x + 0.25 + (k & 1) * 0.5 - point.x, dy = y + 0.25 + (k >> 1 & 1) * 0.5 - point.y, dz = z + 0.25 + (k >> 2) * 0.5 - point.z;
                        double t = dx * dir.x + dy * dir.y + dz * dir.z, across = dx * side.x + dy * side.y + dz * side.z, deep = Math.abs(dx * face.x + dy * face.y + dz * face.z);
                        if (t < from || t > end) continue;
                        int of;
                        if (t < blade) {
                            if (deep > flat || Math.abs(across) > Math.max(0.26, edge(t, across > 0))) continue;
                            of = STEEL;
                        } else if (t < blade + Math.max(guard, 0.5)) {
                            if (Math.abs(across) > span() || deep > Math.max(0.34, guard * 0.5)) continue;
                            of = GUARD;
                        } else {
                            double w = t < blade + guard + grip ? hand : Math.max(0.27, knob);
                            if (Math.abs(across) > w || deep > w) continue;
                            of = GRIP;
                        }
                        mask |= 1 << k;
                        part = Math.max(part, of);
                    }
                    if (mask != 0) out.put(BlockPos.asLong(x, y, z), mask | part << 8);
                }
        return out;
    }
}
