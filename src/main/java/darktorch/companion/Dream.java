package darktorch.companion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import darktorch.companion.script.ScriptError;
import darktorch.companion.script.Vm;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/**
 * The practice ground: a place that is only in the Eleventh's head, where a new skill is tried before it is ever used.
 * It is either laid out by whoever wrote the skill, on level ground, or a copy of what is really round its owner. The
 * abilities and their rules are the real ones; only the blocks, the monsters and the owner's pockets are imagined, so
 * nothing that happens here touches the world, and a minute of it takes a moment.
 */
final class Dream implements Body, BlockGetter {
    /** What it may lay out, and how long a skill may take. */
    private static final int MOST_THINGS = 40, BIGGEST_BOX = 6000, WIDE = 28, LONGEST = 3600, STEPS = Skilled.STEPS;
    private static final double FLIES = 0.34;

    /** Something to be there when it begins, by its place from the owner's feet (y 0 is the space they stand in). */
    private record Thing(String what, String kind, int x, int y, int z, int x2, int y2, int z2, int amount) {}

    /** What has to have happened when it's over. */
    private record Expected(String what, String kind, int least, int most) {}

    /** A practice, as its writer set it. */
    record Scene(List<Thing> things, List<Expected> expected, Map<String, Object> settings) {
        static Scene read(JsonObject o) {
            List<Thing> things = new ArrayList<>();
            for (JsonElement e : o.getAsJsonArray("scene")) {
                JsonObject t = e.getAsJsonObject();
                things.add(new Thing(t.get("what").getAsString(), t.get("kind").getAsString(), t.get("x").getAsInt(), t.get("y").getAsInt(), t.get("z").getAsInt(),
                        t.get("x2").getAsInt(), t.get("y2").getAsInt(), t.get("z2").getAsInt(), t.get("amount").getAsInt()));
            }
            List<Expected> expected = new ArrayList<>();
            for (JsonElement e : o.getAsJsonArray("expect")) {
                JsonObject t = e.getAsJsonObject();
                expected.add(new Expected(t.get("what").getAsString(), t.get("kind").getAsString(), t.get("at_least").getAsInt(), t.get("at_most").getAsInt()));
            }
            if (things.size() > MOST_THINGS) throw new ScriptError("a scene can hold " + MOST_THINGS + " things at most");
            if (expected.stream().noneMatch(e -> e.least > 0)) throw new ScriptError("the test must expect at least one thing to have been done (at_least 1 or more)");
            return new Scene(things, expected, Learned.settings(o.getAsJsonArray("settings")));
        }
    }

    private static final Map<String, Item> MEAT = Map.of("cow", Items.BEEF, "pig", Items.PORKCHOP, "sheep", Items.MUTTON, "chicken", Items.CHICKEN, "rabbit", Items.RABBIT);

    private static final class Foe {
        final int id;
        final String kind;
        Vec3 at;
        double health = 20;
        int rest = 20;
        long struck = -1000;
        /** What it leaves, if it is an animal and means nobody harm. */
        final @Nullable Item meat;

        Foe(int id, String kind, Vec3 at) {
            this.id = id;
            this.kind = kind;
            this.at = at;
            meat = MEAT.get(kind);
            if (meat != null) health = 10;
        }

        boolean archer() {
            return kind.equals("skeleton");
        }
    }

    private final ServerLevel real;
    /** Whether it's a copy of the real place, or level ground at this height. */
    private final boolean here;
    private final int floor;
    private final Map<BlockPos, BlockState> changed = new HashMap<>();
    private final Map<BlockPos, SimpleContainer> chests = new HashMap<>();
    private final Map<BlockPos, Integer> before = new HashMap<>();
    private final List<BlockPos> lamps = new ArrayList<>(), placed = new ArrayList<>(), cuts = new ArrayList<>();
    private final List<Foe> foes = new ArrayList<>();
    private final List<ItemStack> pack = new ArrayList<>();
    /** What lies on the ground, and where. */
    private final Map<Vec3, Item> left = new HashMap<>();
    private final Map<Item, Integer> pockets = new HashMap<>(), lent = new HashMap<>();
    private final Map<String, Integer> tally = new TreeMap<>();
    private final Random random = new Random(11);
    private final Vec3 owner;
    private final boolean dark;
    private final java.util.UUID who;
    private Vec3 me;
    private double health = Eleventh.HEALTH;
    private long time;
    /** When it was last hurt. */
    private long hurt = -1000;

    private final ArrayDeque<String> trace = new ArrayDeque<>();
    private @Nullable Vm vm;
    private String error = "";

    /** On level ground, laid out as asked and turned round by quarter turns, somewhere else each time. */
    Dream(ServerLevel real, Scene scene, int turns) {
        this.real = real;
        here = false;
        dark = false;
        who = new java.util.UUID(0, 0);
        floor = 64 + 7 * turns;
        BlockPos o = new BlockPos(1000 + 613 * turns, floor, -400 - 377 * turns);
        owner = Vec3.atBottomCenterOf(o);
        me = owner.add(1, 1.2, 1);
        for (Thing t : scene.things) lay(t, o, turns);
    }

    /** As things really are round its owner, with what's in their pockets. */
    Dream(ServerLevel real, ServerPlayer p, Vec3 me) {
        this.real = real;
        here = true;
        dark = real.isDarkOutside();
        who = p.getUUID();
        floor = 0;
        owner = p.position();
        this.me = me;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (!s.isEmpty()) pockets.merge(s.getItem(), s.getCount(), Integer::sum);
        }
    }

    // ---- laying it out ----

    private static BlockPos turned(int x, int y, int z, int turns) {
        for (int i = 0; i < turns; i++) {
            int was = x;
            x = -z;
            z = was;
        }
        return new BlockPos(x, y, z);
    }

    private static Block block(String id) {
        Identifier key = Identifier.tryParse(id);
        Block b = key == null ? null : BuiltInRegistries.BLOCK.getOptional(key).orElse(null);
        if (b == null) throw new ScriptError("the scene asks for '" + id + "', and there is no such block");
        return b;
    }

    private static Item item(String id) {
        Identifier key = Identifier.tryParse(id);
        Item i = key == null ? null : BuiltInRegistries.ITEM.getOptional(key).orElse(null);
        if (i == null) throw new ScriptError("the scene asks for '" + id + "', and there is no such item");
        return i;
    }

    private void lay(Thing t, BlockPos o, int turns) {
        if (Math.abs(t.x) > WIDE || Math.abs(t.z) > WIDE || t.y < -10 || t.y > 20) throw new ScriptError("the scene reaches too far: keep within " + WIDE + " blocks of the owner");
        BlockPos at = o.offset(turned(t.x, t.y, t.z, turns));
        switch (t.what) {
            case "box" -> {
                if (Math.abs(t.x2) > WIDE || Math.abs(t.z2) > WIDE || t.y2 < -10 || t.y2 > 20) throw new ScriptError("the scene reaches too far: keep within " + WIDE + " blocks of the owner");
                BlockPos to = o.offset(turned(t.x2, t.y2, t.z2, turns));
                if ((long) (Math.abs(to.getX() - at.getX()) + 1) * (Math.abs(to.getY() - at.getY()) + 1) * (Math.abs(to.getZ() - at.getZ()) + 1) > BIGGEST_BOX) throw new ScriptError("a box in the scene is too big");
                Block b = block(t.kind);
                BlockState s = b instanceof CropBlock crop ? crop.getStateForAge(crop.getMaxAge()) : b.defaultBlockState();
                for (BlockPos p : BlockPos.betweenClosed(at, to)) set(p.immutable(), s);
            }
            case "tree" -> {
                String kind = t.kind.replaceAll("_(log|tree|wood)$", "");
                BlockState log = block(kind + "_log").defaultBlockState(), leaf = block(kind + "_leaves").defaultBlockState();
                set(at.below(), Blocks.DIRT.defaultBlockState());
                for (int y = 2; y <= 5; y++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) set(at.offset(dx, y, dz), leaf);
                for (int y = 0; y <= 4; y++) set(at.above(y), log);
            }
            case "chest" -> {
                set(at, Blocks.CHEST.defaultBlockState());
                SimpleContainer c = new SimpleContainer(27);
                chests.put(at, c);
                if (t.amount > 0) {
                    Item i = item(t.kind);
                    for (int left = Math.min(t.amount, 27 * 64), k = 0; left > 0 && k < 27; k++) {
                        int n = Math.min(left, new ItemStack(i).getMaxStackSize());
                        c.setItem(k, new ItemStack(i, n));
                        left -= n;
                    }
                }
                before.put(at, 0);
                for (ItemStack s : c) before.merge(at, s.getCount(), Integer::sum);
            }
            case "monster" -> foes.add(new Foe(foes.size() + 1, t.kind.equals("skeleton") ? "skeleton" : "zombie", Vec3.atBottomCenterOf(at)));
            case "animal" -> foes.add(new Foe(foes.size() + 1, MEAT.containsKey(t.kind) ? t.kind : "cow", Vec3.atBottomCenterOf(at)));
            case "owner_has" -> pockets.merge(item(t.kind), Math.clamp(t.amount, 1, 640), Integer::sum);
            default -> throw new ScriptError("a scene has no '" + t.what + "'");
        }
    }

    private void set(BlockPos p, BlockState s) {
        changed.put(p, s);
        lamps.remove(p);
        if (s.getLightEmission(this, p) > 0) lamps.add(p);
    }

    // ---- living through it ----

    /** Ready to try a script. What's wrong with it at sight is kept for the report. */
    Dream trying(String script, Map<String, Object> settings) {
        Abilities hands = new Abilities(this);
        try {
            vm = new Vm(script, Abilities.NAMES, (what, args) -> {
                Vm.Ability a = hands.begin(what, args);
                return () -> {
                    Object[] out = a.poll();
                    if (out != null) note(what, args, out);
                    return out;
                };
            }, settings, Abilities.MOST_USES);
        } catch (ScriptError e) {
            error = e.getMessage();
        }
        return this;
    }

    private void note(String what, Object[] args, Object[] out) {
        if (what.equals("block_at") || what.equals("now") || what.equals("me") || what.equals("owner") || what.equals("ground")) return;
        trace.add(String.format(java.util.Locale.ROOT, "%.1fs %s(%s) -> %s", time / 20.0, what, words(args), words(out)));
        if (trace.size() > 24) trace.removeFirst();
    }

    private static String words(Object[] all) {
        StringBuilder b = new StringBuilder();
        for (Object o : all) b.append(b.isEmpty() ? "" : ", ").append(Learned.text(o));
        return b.length() > 160 ? b.substring(0, 160) + "..." : b.toString();
    }

    /** Dreams on for about this long. True once it's over. */
    boolean step(long nanos) {
        long until = System.nanoTime() + nanos;
        while (vm != null && error.isEmpty() && vm.state() == Vm.State.GOING) {
            if (time >= LONGEST) error = "stopped: it was still going after " + LONGEST / 20 + " seconds";
            else if (health <= 0) error = "it was knocked out after " + time / 20 + " seconds";
            else {
                vm.run(STEPS);
                time++;
                foes();
                if (time - hurt > Eleventh.MENDS_AFTER && time % Eleventh.MENDS_EVERY == 0) health = Math.min(Eleventh.HEALTH, health + 1);
            }
            if (System.nanoTime() > until) return false;
        }
        if (vm != null && error.isEmpty() && vm.state() == Vm.State.FAILED) error = vm.error();
        return true;
    }

    /** What went wrong, or nothing. Of a real place, only that it broke counts: there may be nothing to do there. */
    String failure(@Nullable Scene scene) {
        if (!error.isEmpty()) return error;
        if (scene == null) return "";
        // What it still carries is handed over when it's done.
        for (ItemStack s : pack) {
            int own = s.getCount() - lent.getOrDefault(s.getItem(), 0);
            if (own > 0) count("gave", Abilities.name(s.getItem()), own);
        }
        pack.clear();
        chests.forEach((at, c) -> {
            int n = 0;
            for (ItemStack s : c) n += s.getCount();
            if (n > before.getOrDefault(at, 0)) count("stored", "any", n - before.getOrDefault(at, 0));
        });
        List<String> wrong = new ArrayList<>();
        for (Expected e : scene.expected) {
            int n = 0;
            String kind = e.what.equals("stored") ? "any" : e.kind.replace("minecraft:", "");
            for (var t : tally.entrySet()) if (kind.isEmpty() || kind.equals("any") ? t.getKey().startsWith(e.what + " ") : t.getKey().equals(e.what + " " + kind)) n += t.getValue();
            if (n < e.least || e.most >= 0 && n > e.most) wrong.add("expected " + e.what + " " + kind + " to be " + (n < e.least ? "at least " + e.least : "at most " + e.most) + ", but it was " + n);
        }
        return String.join("; ", wrong);
    }

    /** What happened, for whoever has to mend it. */
    String report() {
        return "What it did: " + (tally.isEmpty() ? "nothing" : tally) + ". Took " + time / 20 + " seconds. Health at the end: " + Math.round(health) + " of " + (int) Eleventh.HEALTH
                + ". Its owner stood at " + (int) Math.floor(owner.x) + ", " + (int) owner.y + ", " + (int) Math.floor(owner.z) + ". It returned: \"" + (vm == null ? "" : vm.result()) + "\". The last things it did:\n" + String.join("\n", trace);
    }

    private void count(String what, String kind, int n) {
        tally.merge(what + " " + kind, n, Integer::sum);
    }

    private void foes() {
        for (Foe f : foes) {
            if (f.health <= 0 || f.meat != null) continue;
            boolean mine = time - f.struck < 200;
            Vec3 to = mine ? me : owner, eyes = f.at.add(0, 1.6, 0);
            double d = f.at.distanceTo(to), flat = to.subtract(f.at).horizontalDistance();
            boolean seen = clear(eyes, to.add(0, 0.3, 0));
            if (!f.archer() || !seen || d > 12) {
                Vec3 way = to.subtract(f.at).multiply(1, 0, 1);
                if (flat > 0.8) walk(f, way.normalize().scale(0.13));
            }
            if (--f.rest > 0) continue;
            if (f.archer() ? seen && d < 15 && random.nextInt(5) < 2 : d < 1.9) {
                f.rest = f.archer() ? 40 : 20;
                if (mine) {
                    health -= 2;
                    hurt = time;
                }
            } else f.rest = 5;
        }
    }

    private void walk(Foe f, Vec3 by) {
        for (Vec3 way : new Vec3[] {by, new Vec3(by.x, 0, 0), new Vec3(0, 0, by.z)}) {
            Vec3 to = f.at.add(way);
            BlockPos at = BlockPos.containing(to.x, to.y + 0.01, to.z);
            if (way.lengthSqr() < 1e-4) continue;
            if (solid(at) && !solid(at.above()) && !solid(at.above(2))) to = to.add(0, 1, 0);
            else if (solid(at) || solid(at.above())) continue;
            while (!solid(BlockPos.containing(to.x, to.y - 0.5, to.z)) && to.y > owner.y - 20) to = to.add(0, -1, 0);
            f.at = to;
            return;
        }
    }

    private boolean solid(BlockPos p) {
        return !getBlockState(p).getCollisionShape(this, p).isEmpty();
    }

    // ---- the place, as blocks ----

    @Override
    public BlockState getBlockState(BlockPos p) {
        BlockState s = changed.get(p);
        if (s != null) return s;
        if (here) return real.isLoaded(p) ? real.getBlockState(p) : Blocks.AIR.defaultBlockState();
        return (p.getY() >= floor ? Blocks.AIR : p.getY() == floor - 1 ? Blocks.GRASS_BLOCK : p.getY() > floor - 5 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
    }

    @Override public @Nullable BlockEntity getBlockEntity(BlockPos p) { return null; }
    @Override public FluidState getFluidState(BlockPos p) { return getBlockState(p).getFluidState(); }
    @Override public int getHeight() { return real.getHeight(); }
    @Override public int getMinY() { return real.getMinY(); }

    // ---- itself in it ----

    @Override public BlockGetter world() { return this; }
    @Override public boolean loaded(BlockPos p) { return !here || real.isLoaded(p); }
    @Override public Vec3 me() { return me; }
    @Override public double health() { return health; }
    @Override public Vec3 owner() { return owner; }
    @Override public long time() { return time; }
    @Override public boolean night() { return dark; }

    @Override
    public int light(BlockPos p) {
        int most = here && real.isLoaded(p) ? real.getBrightness(LightLayer.BLOCK, p) : 0;
        for (BlockPos l : lamps) most = Math.max(most, getBlockState(l).getLightEmission(this, l) - l.distManhattan(p));
        return most;
    }

    @Override
    public void head(Vec3 to) {
        Vec3 way = to.subtract(me);
        me = way.length() <= FLIES ? to : me.add(way.normalize().scale(FLIES));
    }

    @Override public void halt() {}

    @Override
    public @Nullable String barred(BlockPos p, boolean putting) {
        // Somebody's real chest or land is out of bounds in a dream too, so that a skill learns to expect it.
        return here && real.isLoaded(p) && !(putting ? darktorch.compat.Claims.mayTake(real, p, who) : Work.mayTake(real, p, who)) ? "it isn't allowed to there" : null;
    }

    @Override public boolean own(BlockPos p) { return placed.contains(p); }
    @Override public Collection<BlockPos> begun() { return cuts; }
    @Override public void knock(BlockPos p, double done) {}

    @Override
    public List<ItemStack> take(BlockPos p) {
        BlockState was = getBlockState(p);
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(was, real, p, null));
        set(p, Blocks.AIR.defaultBlockState());
        placed.remove(p);
        count("mined", Abilities.name(was.getBlock()), 1);
        if (was.is(net.minecraft.tags.BlockTags.LOGS)) cuts.add(p);
        if (was.getBlock() instanceof CropBlock crop) {
            Item seed = crop.getStateForAge(0).getBlock().asItem();
            for (ItemStack d : drops) if (d.is(seed) && !d.isEmpty()) {
                d.shrink(1);
                set(p, crop.getStateForAge(0));
                break;
            }
        }
        // Whatever can't stand without it goes too.
        BlockPos over = p.above();
        if (!getBlockState(over).isAir() && !stands(over, getBlockState(over))) set(over, Blocks.AIR.defaultBlockState());
        return drops;
    }

    private boolean stands(BlockPos p, BlockState s) {
        BlockState under = getBlockState(p.below());
        if (s.getBlock() instanceof CropBlock) return under.is(Blocks.FARMLAND);
        if (s.getBlock() instanceof SaplingBlock) return under.is(net.minecraft.tags.BlockTags.SUPPORTS_VEGETATION);
        if (s.getBlock() instanceof TorchBlock) return under.isFaceSturdy(this, p.below(), Direction.UP);
        return true;
    }

    @Override
    public boolean place(BlockPos p, BlockState s) {
        if (!stands(p, s)) return false;
        set(p, s);
        placed.add(p);
        count("placed", Abilities.name(s.getBlock()), 1);
        return true;
    }

    @Override public List<ItemStack> pack() { return pack; }

    @Override
    public void packed(List<ItemStack> more) {
        for (ItemStack s : more) if (!s.isEmpty()) pack.add(s.copy());
    }

    @Override
    public int borrow(Item i, int most) {
        int n = Math.min(most, pockets.getOrDefault(i, 0));
        if (n < 1) return 0;
        pockets.merge(i, -n, Integer::sum);
        lent.merge(i, n, Integer::sum);
        pack.add(new ItemStack(i, n));
        return n;
    }

    @Override
    public int hand(Item i, int most) {
        int n = 0;
        for (ItemStack s : pack) if (s.is(i) && n < most) n += s.split(most - n).getCount();
        pack.removeIf(ItemStack::isEmpty);
        // Giving back what was borrowed is no present.
        int back = Math.min(n, lent.getOrDefault(i, 0));
        lent.merge(i, -back, Integer::sum);
        pockets.merge(i, n, Integer::sum);
        if (n > back) count("gave", Abilities.name(i), n - back);
        return n;
    }

    @Override
    public @Nullable Container chest(BlockPos p) {
        SimpleContainer c = chests.get(p);
        if (c != null || !here) return c;
        Container in = Skilled.container(real, p);
        if (in == null) return null;
        c = new SimpleContainer(in.getContainerSize());
        for (int i = 0; i < in.getContainerSize(); i++) c.setItem(i, in.getItem(i).copy());
        chests.put(p.immutable(), c);
        return c;
    }

    @Override
    public int gather(double reach) {
        int n = 0;
        for (var i = left.entrySet().iterator(); i.hasNext(); ) {
            var lying = i.next();
            if (lying.getKey().distanceTo(me) > reach + 0.5) continue;
            pack.add(new ItemStack(lying.getValue()));
            i.remove();
            n++;
        }
        return n;
    }

    @Override public List<Seen> monsters(double reach) { return seen(reach, false); }

    private List<Seen> seen(double reach, boolean animals) {
        List<Seen> out = new ArrayList<>();
        for (Foe f : foes) if (f.health > 0 && f.meat != null == animals && f.at.distanceTo(me) <= reach) out.add(new Seen(f.id, f.kind, f.at, 1.95, f.health, clear(f.at.add(0, 1.6, 0), me)));
        return out;
    }

    @Override public List<Seen> animals(double reach) { return seen(reach, true); }
    @Override public @Nullable String spared(int id) { return null; }

    @Override
    public boolean clear(Vec3 from, Vec3 to) {
        return clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean alive(int id) {
        return id > 0 && id <= foes.size() && foes.get(id - 1).health > 0;
    }

    @Override
    public void strike(int id, float much, boolean far) {
        Foe f = foes.get(id - 1);
        f.struck = time;
        // Armour takes the edge off.
        f.health = Mth.clamp(f.health - much * 0.95, 0, 20);
        if (f.health > 0) return;
        count("killed", f.kind, 1);
        if (f.meat != null) left.put(f.at, f.meat);
    }

    @Override public void show(Item item) {}
}
