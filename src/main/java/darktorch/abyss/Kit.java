package darktorch.abyss;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssSites.Site;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * For building small things in few words. Everything is as if the island were never turned: x to the east, z to the south, y up, where 0 is
 * the ground's top block. Blocks are written as in a command ("oak_log[axis=x]"), ours before the game's own; "a|a|b" is one of them at
 * random, "air" clears, and a "" among them leaves what's there.
 */
final class Kit {
    final Site s;
    private final Rotation turn;
    /** Which of its two looks this one has: 0 as it was made, 1 with something having happened to it since. */
    final int look;
    private final java.util.Map<BlockPos, BlockState> laid = new java.util.LinkedHashMap<>();
    private final java.util.List<Runnable> after = new java.util.ArrayList<>();
    private final java.util.List<Runnable> figures = new java.util.ArrayList<>();
    /** The true box of each piece that isn't a block, in the floor's coordinates, for what's hit when it's broken ({@link FindPart}). */
    private final java.util.List<net.minecraft.world.phys.AABB> pieces = new java.util.ArrayList<>();
    /** The find this is, if it's one that can be broken: its name and the tag every piece of it carries. */
    private String find, mark;
    private int high;
    /** Whether this only stands beside something else, and so has nothing put away in it. */
    boolean company;
    private static final ConcurrentHashMap<String, BlockState[]> KNOWN = new ConcurrentHashMap<>();
    private static final BlockState[] NOTHING = {};

    Kit(Site s) {
        this.s = s;
        turn = Rotation.values()[s.turn];
        look = look(s.hash);
    }

    /** Which find this is: one in the table of those that break gets its parts, and each piece of it the find's tag. */
    void find(String name) {
        if (FindBreaks.breaks(name)) {
            find = name;
            mark = FindBreaks.tag(s.hash);
        }
    }

    /** Whether anything in it isn't a block. */
    boolean pieced() {
        return !pieces.isEmpty();
    }

    /** Adds the find's tag to whatever tags a piece has. */
    private void mark(CompoundTag t) {
        if (mark == null) return;
        java.util.List<String> tags = new java.util.ArrayList<>(t.read("Tags", com.mojang.serialization.Codec.STRING.listOf()).orElse(java.util.List.of()));
        tags.add(mark);
        t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), tags);
    }

    /** A piece's box from its eight corners, as it's turned. */
    private void piece(Vec3 at, Vector3f back, Quaternionf q, double sx, double sy, double sz) {
        double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE}, hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int c = 0; c < 8; c++) {
            Vector3f v = q.transform(new Vector3f((float) ((c & 1) * sx), (float) ((c >> 1 & 1) * sy), (float) ((c >> 2 & 1) * sz))).add(back);
            float[] f = {v.x, v.y, v.z};
            for (int k = 0; k < 3; k++) {
                lo[k] = Math.min(lo[k], f[k]);
                hi[k] = Math.max(hi[k], f[k]);
            }
        }
        pieces.add(new net.minecraft.world.phys.AABB(at.x + lo[0], at.y + lo[1], at.z + lo[2], at.x + hi[0], at.y + hi[1], at.z + hi[2]));
    }

    static BlockState[] states(String of) {
        BlockState[] known = KNOWN.get(of);
        if (known != null) return known;
        String[] words = of.split("\\|", -1);
        BlockState[] all = new BlockState[words.length];
        for (int k = 0; k < all.length; k++) all[k] = words[k].isEmpty() ? null : read(words[k]);
        KNOWN.put(of, all);
        return all;
    }

    private static BlockState read(String of) {
        String id = of.indexOf('[') < 0 ? of : of.substring(0, of.indexOf('['));
        boolean ours = id.indexOf(':') < 0 && BuiltInRegistries.BLOCK.containsKey(Identifier.fromNamespaceAndPath(DarkTorchMod.MODID, id));
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, ours ? DarkTorchMod.MODID + ":" + of : of, false).blockState();
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException("No block " + of, e);
        }
    }

    static int look(long hash) {
        return AbyssMap.unit(AbyssMap.mix(hash, 3, 0, 400), 0) < 0.5 ? 0 : 1;
    }

    /** One number in 0..1 for the whole find. */
    double roll(int n) {
        return s.roll(n, 0, 400);
    }

    private BlockState pick(String of, int x, int y, int z) {
        BlockState[] all = states(of);
        BlockState b = all.length == 1 ? all[0] : all[(int) (s.roll(x * 31 + y, z, 401) * all.length)];
        return b == null ? null : b.rotate(turn);
    }

    Kit set(int x, int y, int z, String of) {
        BlockState b = pick(of, x, y, z);
        if (b == null) return this;
        BlockPos at = new BlockPos(x, y, z);
        laid.remove(at);
        laid.put(at, b);
        if (!b.isAir()) high = Math.max(high, y);
        // A keepsake's own real blocks are part of it, and go with it.
        if (find != null && Keepsakes.takes(find, b)) {
            Vec3 mid = at(x, y, z);
            pieces.add(new net.minecraft.world.phys.AABB(mid.x - 0.5, mid.y, mid.z - 0.5, mid.x + 0.5, mid.y + 1, mid.z + 0.5));
        }
        return this;
    }

    /** A block as it is, already chosen. */
    void lay(BlockPos at, BlockState b) {
        laid.remove(at);
        laid.put(at, b.rotate(turn));
        if (!b.isAir()) high = Math.max(high, at.getY());
    }

    /** Whether anything but air has been laid there. */
    boolean laidAt(int x, int y, int z) {
        BlockState b = laid(x, y, z);
        return b != null && !b.isAir();
    }

    /** What's been laid at a place so far, or null. */
    private BlockState laid(int x, int y, int z) {
        return laid.get(new BlockPos(x, y, z));
    }

    /**
     * Puts it all in the world. In its second look, what stands tall has lost its top along a ragged line and has it lying about, and what is
     * small has been found by somebody or by the weeds. {@code whole} is for what would make no sense broken.
     */
    void done(boolean whole, String weeds, String light) {
        boolean worn = look == 1 && !whole && high > 4;
        double cut = high * (0.5 + 0.2 * roll(4));
        double[] lean = {roll(5) - 0.5, roll(6) - 0.5};
        java.util.List<BlockPos> joined = new java.util.ArrayList<>();
        for (var e : laid.entrySet()) {
            BlockPos p = e.getKey();
            BlockState b = e.getValue();
            if (worn && gone(p.getX(), p.getY(), p.getZ(), cut, lean)) {
                // A little of it is on the ground below.
                int x = p.getX() + (int) (lean[0] * 8), z = p.getZ() + (int) (lean[1] * 8), g = ground(x, z) + 1;
                if (b.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && s.roll(p.getX() * 31 + p.getY(), p.getZ(), 405) < 0.08 && g > -50 && laid(x, g, z) == null) s.set(x, g, z, b);
                continue;
            }
            s.set(p.getX(), p.getY(), p.getZ(), b);
            if (b.getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock || b.getBlock() instanceof net.minecraft.world.level.block.WallBlock) joined.add(p);
        }
        for (BlockPos p : joined) s.b.join(s.wx(p.getX(), p.getZ()), s.y + p.getY(), s.wz(p.getX(), p.getZ()));
        after.forEach(Runnable::run);
        if (!worn) {
            if (find != null) FindBreaks.dress(this, find, s.hash);
            figures.forEach(Runnable::run);
            if (find != null && !s.b.doubting) FindBreaks.parts(s.b, find, s.hash, pieces, false);
            // In Da'at nothing is there to break, but for one: your own headstone, its stone and its candle (spec section 4).
            else if (find != null && find.equals(FindBreaks.HEADSTONE)) {
                Vec3 a = at(-1.5, 1, -1.5), c = at(0.5, 2.5, -0.4);
                FindBreaks.parts(s.b, find, s.hash, java.util.List.of(new net.minecraft.world.phys.AABB(a, c)), true);
            }
        }
        if (look == 1 && !worn && weeds != null) {
            if (roll(7) < 0.5) {
                after.clear();
                strew(6.5, 0.4, weeds);
                after.forEach(Runnable::run);
            } else for (int k = 0; k < 7; k++) {
                // Somebody leaves lights here.
                double a = k * 0.9 + roll(8) * 6, r = 3.2 + 1.8 * roll(10 + k);
                int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r), g = ground(x, z) + 1;
                if (g > -50 && laid(x, g, z) == null && s.b.get(s.wx(x, z), s.y + g, s.wz(x, z)).isAir()) s.set(x, g, z, states(light)[0]);
            }
        }
    }

    /** Puts it in the world just as it is, for what's too big to have a second look. */
    void placed() {
        done(true, null, null);
    }

    private boolean gone(double x, double y, double z, double cut, double[] lean) {
        return y > 2 && y > cut + (x * lean[0] + z * lean[1]) * 1.4 + (AbyssMap.noise(s.hash + 406, x / 2.3, z / 2.3) - 0.5) * 4;
    }

    /** Everything between two corners, whichever of them is the further east or south. If the second is lower than the first there's nothing in it. */
    Kit box(int x0, int y0, int z0, int x1, int y1, int z1, String of) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = y0; y <= y1; y++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, of);
        return this;
    }

    Kit col(int x, int z, int y0, int y1, String of) {
        return box(x, y0, z, x, y1, z, of);
    }

    /** Round a middle, from one distance out to another. */
    Kit ring(double cx, double cz, double in, double out, int y, String of) {
        int r = (int) Math.ceil(out);
        for (int x = (int) Math.floor(cx) - r; x <= cx + r; x++) for (int z = (int) Math.floor(cz) - r; z <= cz + r; z++) {
            double d = AbyssMap.hypot(x - cx, z - cz);
            if (d >= in && d <= out) set(x, y, z, of);
        }
        return this;
    }

    Kit disc(double cx, double cz, double r, int y, String of) {
        return ring(cx, cz, 0, r, y, of);
    }

    /** A disc with a ragged edge. */
    Kit patch(double cx, double cz, double r, int y, String of) {
        int out = (int) Math.ceil(r * 1.4);
        for (int x = (int) cx - out; x <= cx + out; x++) for (int z = (int) cz - out; z <= cz + out; z++)
            if (AbyssMap.hypot(x - cx, z - cz) < r * (0.65 + 0.7 * AbyssMap.noise(s.hash + 402, x / 2.6, z / 2.6))) set(x, y, z, of);
        return this;
    }

    /** A solid ellipsoid. */
    Kit ball(double cx, double cy, double cz, double rx, double ry, double rz, String of) {
        for (int x = (int) Math.floor(cx - rx); x <= cx + rx; x++) for (int y = (int) Math.floor(cy - ry); y <= cy + ry; y++) for (int z = (int) Math.floor(cz - rz); z <= cz + rz; z++) {
            double u = (x - cx) / rx, v = (y - cy) / ry, w = (z - cz) / rz;
            if (u * u + v * v + w * w <= 1) set(x, y, z, of);
        }
        return this;
    }

    /** A bar from one place to another, as thick as it's told. */
    Kit bar(double x0, double y0, double z0, double x1, double y1, double z1, double r, String of) {
        double len = Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0)));
        for (double t = 0; t <= len; t += 0.5) {
            double k = len == 0 ? 0 : t / len, x = x0 + (x1 - x0) * k, y = y0 + (y1 - y0) * k, z = z0 + (z1 - z0) * k;
            if (r < 0.8) set((int) Math.round(x), (int) Math.round(y), (int) Math.round(z), of);
            else ball(x, y, z, r, r, r, of);
        }
        return this;
    }

    /** The ground's height at a place, or -99 past the edge. */
    int ground(int x, int z) {
        if (s.i.slab() == AbyssMap.HOD) return Math.max(Math.abs(x), Math.abs(z)) <= 7 ? 0 : -99;
        if (s.i.slab() == AbyssMap.MALKUTH && s.b != null) return s.b.map.kingdom.top(s.wx(x, z) + 0.5, s.wz(x, z) + 0.5) - s.y;
        if (s.i.slab() == AbyssMap.PARADISE && s.b != null) return s.b.map.garden.top(s.wx(x, z) + 0.5, s.wz(x, z) + 0.5) - s.y;
        int[] c = AbyssMap.column(s.i, s.wx(x, z) + 0.5, s.wz(x, z) + 0.5);
        return c == null ? -99 : c[0] - s.y;
    }

    /** Scatters things over the ground within a distance, a share of the way to everywhere, once the rest is there. */
    Kit strew(double r, double share, String of) {
        states(of);
        after.add(() -> {
            int out = (int) r;
            for (int x = -out; x <= out; x++) for (int z = -out; z <= out; z++) {
                if (AbyssMap.hypot(x, z) > r || s.roll(x, z, 403 + of.length()) >= share) continue;
                int y = ground(x, z) + 1;
                BlockState b = pick(of, x, y, z);
                if (b != null && y > -50 && laid(x, y, z) == null && s.b.get(s.wx(x, z), s.y + y, s.wz(x, z)).isAir()) s.set(x, y, z, b);
            }
        });
        return this;
    }

    long hash() {
        return s.hash;
    }

    /** A chest with a table of its own. */
    Kit chest(int x, int y, int z, Direction facing, String table) {
        if (company) return this;
        set(x, y, z, "air");
        lid(x, y, z);
        after.add(() -> s.chest(x, y, z, facing, table));
        return this;
    }

    /**
     * A chest set down on open ground, facing the middle, wherever there turns out to be room: a few steps off if it can be, since a chest is as big as
     * most finds and stands in front of them, and close by if not.
     */
    void tuck(String table) {
        for (int t = 0; t < 120; t++) {
            double a = roll(500 + t) * Math.PI * 2, r = t < 60 ? 4.4 + t * 0.025 : 2.4 + (t - 60) * 0.06;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            BlockState under = laid(x, 0, z);
            if (ground(x, z) != 0 || laid(x, 1, z) != null || laid(x, 2, z) != null || under != null && !under.isSolid()) continue;
            chest(x, 1, z, Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.WEST : Direction.EAST : z > 0 ? Direction.NORTH : Direction.SOUTH, table);
            return;
        }
    }

    /** One of Gevurah's, which are opened with blood. */
    Kit bloodChest(int x, int y, int z, Direction facing, String table) {
        set(x, y, z, "air");
        after.add(() -> s.b.put(s.wx(x, z), s.y + y, s.wz(x, z), AbyssSites.block("blood_chest").setValue(BloodChestBlock.FACING, s.face(facing)), "darktorch:blood_chest", t -> {
            t.putString("LootTable", "darktorch:chests/" + table);
            t.putLong("LootTableSeed", s.hash + x * 31 + z);
        }));
        return this;
    }

    /** A chest or a barrel with the floor's small finds in it. */
    Kit chest(int x, int y, int z, Direction facing) {
        if (company) return this;
        set(x, y, z, "air");
        lid(x, y, z);
        after.add(() -> s.chest(x, y, z, facing, AbyssMap.floorKey(s.i.slab()) + "_find"));
        return this;
    }

    /** Room for a chest's lid, if it's the land that's in the way of it. */
    private void lid(int x, int y, int z) {
        if (laid(x, y + 1, z) == null) after.add(() -> { if (laid(x, y + 1, z) == null) s.set(x, y + 1, z, Blocks.AIR.defaultBlockState()); });
    }

    Kit barrel(int x, int y, int z) {
        if (company) return this;
        after.add(() -> s.b.put(s.wx(x, z), s.y + y, s.wz(x, z), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel",
                t -> t.putString("LootTable", "darktorch:chests/" + AbyssMap.floorKey(s.i.slab()) + "_find")));
        return this;
    }

    /** A sign, or a hanging one, with up to four lines on it from the language file: find.darktorch.<key>.1 and so on. */
    Kit sign(int x, int y, int z, String block, String key, int lines) {
        BlockState b = pick(block, x, y, z);
        after.add(() -> s.b.put(s.wx(x, z), s.y + y, s.wz(x, z), b, b.getBlock() instanceof net.minecraft.world.level.block.CeilingHangingSignBlock || b.getBlock() instanceof net.minecraft.world.level.block.WallHangingSignBlock ? "minecraft:hanging_sign" : "minecraft:sign", t -> {
            CompoundTag front = new CompoundTag();
            ListTag all = new ListTag();
            for (int k = 0; k < 4; k++) {
                if (k >= lines) all.add(StringTag.valueOf(""));
                else {
                    CompoundTag line = new CompoundTag();
                    line.putString("translate", "find.darktorch." + key + "." + (k + 1));
                    all.add(line);
                }
            }
            front.put("messages", all);
            t.put("front_text", front);
            t.putBoolean("is_waxed", true);
        }));
        return this;
    }

    private Vec3 at(double x, double y, double z) {
        // Turned about the middle of the middle block, in the floor's coordinates.
        double[] p = switch (s.turn) { case 0 -> new double[] {x, z}; case 1 -> new double[] {-z, x}; case 2 -> new double[] {-x, -z}; default -> new double[] {z, -x}; };
        return new Vec3(s.x + p[0] + 0.5, s.y + y, s.z + p[1] + 0.5);
    }

    /** A thing lying or standing about: which way it faces, how far it's tipped over, and how big. The middle of block (0, 1, 0) is at (0, 1.5, 0). */
    Kit show(double x, double y, double z, String item, double yaw, double pitch, double roll, double size) {
        String id = item.indexOf(':') < 0 && BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath(DarkTorchMod.MODID, item)) ? DarkTorchMod.MODID + ":" + item : item;
        if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(id))) throw new IllegalArgumentException("No item " + id);
        Item what = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
        Vec3 p = at(x, y, z);
        pieces.add(new net.minecraft.world.phys.AABB(p, p).inflate(size / 2));
        figures.add(() -> s.b.figure("minecraft:item_display", p, t -> {
            t.store("item", ItemStack.CODEC, new ItemStack(what));
            t.putString("item_display", "fixed");
            t.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(new Vector3f(),
                    new Quaternionf().rotationYXZ((float) Math.toRadians(-yaw - 90 * s.turn), (float) Math.toRadians(pitch), (float) Math.toRadians(roll)), new Vector3f((float) size), new Quaternionf()));
            mark(t);
        }));
        return this;
    }

    /** A relic seen in a find, bright, and only while nobody has one ({@link FindBreaks#glows}). */
    Kit glow(double x, double y, double z, String item, double size) {
        Item what = BuiltInRegistries.ITEM.getValue(Identifier.parse(item));
        Vec3 p = at(x, y, z);
        figures.add(() -> s.b.figure("minecraft:item_display", p, t -> {
            t.store("item", ItemStack.CODEC, new ItemStack(what));
            t.putString("item_display", "fixed");
            t.store("brightness", net.minecraft.util.Brightness.CODEC, net.minecraft.util.Brightness.FULL_BRIGHT);
            t.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(new Vector3f(), new Quaternionf(), new Vector3f((float) size), new Quaternionf()));
            t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), java.util.List.of(FindBreaks.GLOW + item));
            mark(t);
        }));
        return this;
    }

    /** Something run aground here, one time in so many, that is a relic if nobody has it yet (see {@link RelicSites}). */
    Kit ark(double x, double y, double z, float yaw, int oneIn) {
        Vec3 p = at(x, y, z);
        if (roll(77) * oneIn < 1) figures.add(() -> s.b.figure("darktorch:little_ark", p, t -> {
            t.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(yaw + 90 * s.turn, 0));
            t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), java.util.List.of(RelicSites.AGROUND));
        }));
        return this;
    }

    /** A block that isn't in the grid: tipped, turned, stretched. Its middle is at the place given. */
    Kit loose(double x, double y, double z, String block, double yaw, double pitch, double roll, double sx, double sy, double sz) {
        return turned(x, y, z, block, new Quaternionf().rotationYXZ((float) Math.toRadians(-yaw), (float) Math.toRadians(pitch), (float) Math.toRadians(roll)), sx, sy, sz);
    }

    /** The same, turned any way at all. */
    Kit turned(double x, double y, double z, String block, Quaternionf turned, double sx, double sy, double sz) {
        BlockState b = states(block)[0];
        Quaternionf q = new Quaternionf().rotationY((float) Math.toRadians(-90 * s.turn)).mul(turned);
        Vector3f back = q.transform(new Vector3f((float) sx, (float) sy, (float) sz).mul(-0.5f));
        piece(at(x, y, z), back, q, sx, sy, sz);
        figures.add(() -> s.b.figure("minecraft:block_display", at(x, y, z), t -> {
            t.store("block_state", BlockState.CODEC, b);
            t.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(back, q, new Vector3f((float) sx, (float) sy, (float) sz), new Quaternionf()));
            mark(t);
        }));
        return this;
    }

    /** The same, and as bright as if it were its own light. */
    Kit lit(double x, double y, double z, String block, Quaternionf turned, double sx, double sy, double sz) {
        return lit(x, y, z, block, turned, sx, sy, sz, "");
    }

    /** And with a name to find it by, if it's to be moved: it glides to wherever it's put. */
    Kit lit(double x, double y, double z, String block, Quaternionf turned, double sx, double sy, double sz, String name) {
        BlockState b = states(block)[0];
        Quaternionf q = new Quaternionf().rotationY((float) Math.toRadians(-90 * s.turn)).mul(turned);
        Vector3f back = q.transform(new Vector3f((float) sx, (float) sy, (float) sz).mul(-0.5f));
        piece(at(x, y, z), back, q, sx, sy, sz);
        figures.add(() -> s.b.figure("minecraft:block_display", at(x, y, z), t -> {
            t.store("block_state", BlockState.CODEC, b);
            t.store("brightness", net.minecraft.util.Brightness.CODEC, net.minecraft.util.Brightness.FULL_BRIGHT);
            if (!name.isEmpty()) {
                t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), java.util.List.of(name));
                t.putInt("teleport_duration", 6);
            }
            t.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(back, q, new Vector3f((float) sx, (float) sy, (float) sz), new Quaternionf()));
            mark(t);
        }));
        return this;
    }

    /** An armour stand with things on it, which nobody can take: head, chest, legs, feet, hand. "" for none. */
    Kit stand(double x, double y, double z, double yaw, boolean arms, String... worn) {
        if (s.b != null && s.b.doubting) return this;
        String[] slots = {"head", "chest", "legs", "feet", "mainhand", "offhand"};
        Vec3 feet = at(x, y, z);
        pieces.add(new net.minecraft.world.phys.AABB(feet.x - 0.25, feet.y, feet.z - 0.25, feet.x + 0.25, feet.y + 1.975, feet.z + 0.25));
        figures.add(() -> s.b.figure("minecraft:armor_stand", at(x, y, z), t -> {
            // Only the find's part takes a blow: a punch would take its armour off.
            t.putBoolean("Invulnerable", true);
            mark(t);
            t.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(Mth.wrapDegrees((float) yaw + 90 * s.turn), 0));
            t.putBoolean("ShowArms", arms);
            t.putBoolean("NoBasePlate", true);
            t.putInt("DisabledSlots", 0x3F3F3F);
            CompoundTag on = new CompoundTag();
            for (int k = 0; k < worn.length; k++) if (!worn[k].isEmpty()) on.store(slots[k], ItemStack.CODEC, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(worn[k]))));
            t.put("equipment", on);
        }));
        return this;
    }

    /** Two stones like those around, one on the other, and somebody inside them ({@link Immured}). In Da'at only these are really there. */
    Kit walled() {
        after.add(() -> {
            boolean doubting = s.b.doubting;
            s.b.doubting = false;
            BlockState stone = around();
            for (int y = 1; y <= 2; y++) s.set(0, y, 0, stone);
            s.b.figure("darktorch:immured", at(0, 1, 0), t -> {
                t.store("stone", BlockState.CODEC, stone);
                t.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(90 * s.turn, 0));
            });
            s.b.doubting = doubting;
        });
        return this;
    }

    /** The stone the land here is made of, a little way down, or else what its floor is mostly made of. */
    private BlockState around() {
        int slab = s.i.slab();
        if (slab != AbyssMap.HOD && slab != AbyssMap.DAAT) for (int y = -2; y > -14; y--) {
            BlockState b = s.b.get(s.x, s.y + y, s.z);
            if (b.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) && !b.is(net.minecraft.tags.BlockTags.ICE) && !b.is(Blocks.MAGMA_BLOCK) && !b.hasBlockEntity() && b.getBlock().defaultDestroyTime() > 0
                    && b.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && !BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath().endsWith("_ore")) return b;
        }
        return states(switch (slab) {
            case AbyssMap.BINAH -> "nightstone";
            // What Da'at's false stone has the look of.
            case AbyssMap.DAAT -> "minecraft:stone";
            case AbyssMap.CHESED -> "mercystone";
            case AbyssMap.GEVURAH -> "wrathstone";
            case AbyssMap.TIFERET -> "gilt_marble";
            case AbyssMap.NETZACH -> "minecraft:mossy_cobblestone";
            case AbyssMap.HOD -> "hall_flagstone";
            case AbyssMap.YESOD -> "moonstone";
            default -> "kingdomstone";
        })[0];
    }

    /** Somebody who lives here. */
    Kit mob(int x, int y, int z, String type) {
        if (s.b != null && s.b.doubting) return this;
        figures.add(() -> s.b.mob(s.wx(x, z), s.y + y, s.wz(x, z), type));
        return this;
    }

    // ---- What every floor has, in its own dress ----

    /** Where somebody stopped for a night: a dead fire, somewhere to sit, and what they left. */
    Kit rest(String log, String cloth) {
        set(0, 1, 0, "campfire[lit=false]");
        set(-3, 1, 0, log + "[axis=z]").set(-3, 1, 1, log + "[axis=z]").set(0, 1, 3, log + "[axis=x]").set(1, 1, 3, log + "[axis=x]");
        set(3, 1, -1, cloth).set(3, 1, 0, cloth);
        if (roll(1) < 0.4) barrel(3, 1, 2);
        return show(-2.2, 1.05, 2, "bowl", 40, 90, 0, 0.5).show(1.4, 1.05, 1.2, "bone", 110, 90, 0, 0.5);
    }

    /** A great round pillar that came down: its foot still stands, and the rest lies in a line from it in the pieces it broke into, with its head at the end. */
    Kit fallen(String drum, String cap) {
        box(-10, 0, -3, -4, 0, 3, cap).box(-9, 1, -2, -5, 1, 2, cap);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (AbyssMap.hypot(x, z) > 2.4) continue;
            // It broke on a slant, higher on the side away from the way it fell.
            col(x - 7, z, 2, 6 - x + (Math.floorMod(x * 7 + z * 5, 3) == 0 ? 1 : 0), drum + "[axis=y]");
        }
        int[][] pieces = {{-3, 1, 0}, {3, 6, 1}, {8, 9, 0}};
        for (int[] p : pieces) for (int x = p[0]; x <= p[1]; x++) for (int y = 1; y <= 5; y++) for (int z = -2; z <= 2; z++) {
            if (AbyssMap.hypot(y - 3, z) > 2.4 || (x == p[0] || x == p[1]) && Math.floorMod(y * 3 + z * 5 + x, 4) == 0) continue;
            set(x, y, z + p[2], drum + "[axis=x]");
        }
        // Its head: a round step, and the square slab that carried the roof, sunk on one corner.
        for (int y = 0; y <= 6; y++) for (int z = -3; z <= 3; z++) if (AbyssMap.hypot(y - 3, z) <= 3.3) set(10, y, z, cap);
        box(11, 0, -3, 11, 6, 3, cap);
        return loose(2.2, 1.3, 3.4, drum + "[axis=y]", 35, 0, 14, 1.2, 0.8, 1).loose(-3.6, 1.25, -3.2, drum + "[axis=y]", -20, 10, 0, 1, 0.7, 1.2).loose(8, 1.2, -2.8, drum + "[axis=x]", 50, 0, 0, 0.9, 0.6, 0.9);
    }
}
