package darktorch.companion;

import darktorch.companion.script.ScriptError;
import darktorch.companion.script.Table;
import darktorch.companion.script.Vm;
import darktorch.companion.script.Vm.Ability;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Everything a skill the Eleventh wrote for itself is able to do. There is no other way for one to touch the world. Each
 * ability asks the same leave as the Eleventh's own work does, and answers with what really happened.
 */
final class Abilities implements Vm.Hands {
    static final int MOST_USES = 4000;
    private static final double ARM = 5, TETHER = 128, SHOT = 14, BLOW = 3;

    /** The names, and what each does, in the words its writer is given. */
    static final List<String[]> ALL = List.of(
            d("find_block", "(names, radius) -> {x,y,z,block} of the nearest such block, or nil. names is a block id, a list of ids, or one of the groups \"logs\", \"leaves\", \"ores\", \"ripe_crops\", \"flowers\". Radius up to 32, 8 blocks down and 14 up."),
            d("find_blocks", "(names, radius, most) -> a list of the same, nearest first, up to 64. Better than find_block in a loop, because one that is refused would be found again."),
            d("block_at", "(x,y,z) -> the block's id, such as \"stone\". Empty space is \"air\"."),
            d("is_ripe", "(x,y,z) -> true if that is a fully grown crop."),
            d("ground", "(x,z) -> y of the first free space above the ground there, near the owner's own height, or nil."),
            d("light_at", "(x,y,z) -> light from torches and the like there, 0 to 15. Monsters appear at 0."),
            d("is_night", "() -> true or false."),
            d("me", "() -> {x,y,z,health,max_health}. It mends 1 health every 3 seconds once nothing has hurt it for 5."),
            d("owner", "() -> {x,y,z}, where its owner stands."),
            d("fly_to", "(x,y,z,within) -> true, or false and a reason. Waits until there. within is how near is near enough (default 2). It can go up to " + (int) TETHER + " blocks from its owner."),
            d("mine", "(x,y,z) -> true and what dropped as text, or false and a reason. Within 5 blocks. What drops goes in its pack, and a crop is planted again by itself. Only wild things: logs and leaves of trees that grew, ore with a side open, ripe crops, plants, and natural ground, rock and hillsides with a side open, dug from the open side inwards. Anything that may be somebody's building is refused. For cane, cactus and bamboo leave the lowest block."),
            d("place", "(item,x,y,z) -> true, or false and a reason. Within 5 blocks, into an empty spot with something solid beside or under it, from its pack. wheat_seeds and other seeds need farmland below, torches something solid."),
            d("count", "(item) -> how many are in its pack."),
            d("pack", "() -> a list of {item,count}."),
            d("borrow", "(item, amount) -> how many it got from its owner's pockets, 0 if there are none. Only building blocks, torches, seeds and saplings. Within 5 blocks of the owner. Whatever is left is given back at the end."),
            d("give_owner", "(item, amount) -> how many it gave, or false and a reason. Within 5 blocks of the owner."),
            d("look_in", "(x,y,z) -> {items = a list of {item,count}, free = empty places} for a chest or barrel within 5 blocks, or false and a reason."),
            d("store", "(x,y,z,item,amount) -> how many went in to that chest or barrel, and a reason if not all did, such as \"it is full\"."),
            d("pick_up", "(radius) -> how many things it picked up off the ground, radius up to 4."),
            d("monsters", "(radius) -> a list, nearest first, of {id,kind,x,y,z,distance,health,can_see_me}. Radius up to 24."),
            d("animals", "(radius) -> the same, for animals. They may be shot or hit only when its owner wished for that; never young ones, pets, or any with a name. What they drop lies on the ground: pick_up."),
            d("shoot", "(id) -> true, or false and a reason. A spark at a monster or an animal: range 14, needs a clear line, 2 damage, one each 2 seconds (it waits for it)."),
            d("hit", "(id) -> true, or false and a reason. Range 3, 4 damage, one each 3 seconds (it waits for it)."),
            d("hide_spot", "(radius) -> {x,y,z} of the nearest place no monster can see, radius up to 16, or nil."),
            d("show", "(item) -> shows a picture of the item over its head, to say what it is thinking of."),
            d("wait", "(seconds), up to 30."),
            d("now", "() -> seconds since the skill began."));

    private static String[] d(String name, String what) {
        return new String[] {name, what};
    }

    static final List<String> NAMES = ALL.stream().map(a -> a[0]).toList();

    private final Body body;
    private final long began;
    private long ready;

    Abilities(Body body) {
        this.body = body;
        began = body.time();
    }

    // ---- reading what it was asked ----

    private static double num(Object[] a, int i, String of) {
        if (i < a.length && a[i] instanceof Double d && Double.isFinite(d) && Math.abs(d) < 3e7) return d;
        throw new ScriptError("expected a number for " + of);
    }

    private static double num(Object[] a, int i, String of, double otherwise) {
        return i >= a.length || a[i] == null ? otherwise : num(a, i, of);
    }

    private static BlockPos pos(Object[] a, int i, String of) {
        return BlockPos.containing(num(a, i, of + "'s x"), num(a, i + 1, of + "'s y"), num(a, i + 2, of + "'s z"));
    }

    private static String word(Object[] a, int i, String of) {
        if (i < a.length && a[i] instanceof String s) return s;
        throw new ScriptError("expected a string for " + of);
    }

    private static Identifier id(String s) {
        Identifier id = Identifier.tryParse(s);
        if (id == null) throw new ScriptError("'" + s + "' isn't an id");
        return id;
    }

    private static Item item(Object[] a, int i, String of) {
        String s = word(a, i, of);
        return BuiltInRegistries.ITEM.getOptional(id(s)).orElseThrow(() -> new ScriptError("there is no item called '" + s + "'"));
    }

    static String name(Identifier id) {
        return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
    }

    static String name(Item i) {
        return name(BuiltInRegistries.ITEM.getKey(i));
    }

    static String name(Block b) {
        return name(BuiltInRegistries.BLOCK.getKey(b));
    }

    private static Predicate<BlockState> blocks(Object o) {
        if (o instanceof Table t) {
            if (t.length() == 0) throw new ScriptError("find_block was given an empty list");
            Predicate<BlockState> any = blocks(t.get(1.0));
            for (int i = 2; i <= t.length(); i++) any = any.or(blocks(t.get((double) i)));
            return any;
        }
        if (!(o instanceof String s)) throw new ScriptError("expected a block id for find_block");
        return switch (s) {
            case "logs" -> x -> x.is(BlockTags.LOGS);
            case "leaves" -> x -> x.is(BlockTags.LEAVES);
            case "ores" -> Work::ore;
            case "ripe_crops" -> Work::ripe;
            case "flowers" -> x -> x.is(BlockTags.FLOWERS);
            default -> {
                Block b = BuiltInRegistries.BLOCK.getOptional(id(s)).orElseThrow(() -> new ScriptError("there is no block called '" + s + "'"));
                yield x -> x.is(b);
            }
        };
    }

    // ---- answering ----

    private static Table at(double x, double y, double z) {
        return new Table().set("x", x).set("y", y).set("z", z);
    }

    private static Object[] of(Object... o) {
        return o;
    }

    private static Ability now(Object... answer) {
        return () -> answer;
    }

    private static Ability no(String why) {
        return now(false, why);
    }

    private static Table list(List<ItemStack> stacks) {
        Table t = new Table();
        for (ItemStack s : stacks) if (!s.isEmpty()) t.set((double) t.length() + 1, new Table().set("item", name(s.getItem())).set("count", (double) s.getCount()));
        return t;
    }

    private boolean far(BlockPos pos) {
        return body.me().distanceToSqr(Vec3.atCenterOf(pos)) > ARM * ARM;
    }

    private static final String TOO_FAR = "too far away: be within 5 blocks", FROM_OWNER = "too far from its owner: be within 5 blocks";

    private int carried(Item item) {
        int n = 0;
        for (ItemStack s : body.pack()) if (s.is(item)) n += s.getCount();
        return n;
    }

    private void spend(Item item, int n) {
        for (ItemStack s : body.pack()) {
            if (!s.is(item)) continue;
            int k = Math.min(n, s.getCount());
            s.shrink(k);
            n -= k;
        }
        body.pack().removeIf(ItemStack::isEmpty);
    }

    @Override
    public Ability begin(String what, Object[] a) {
        return switch (what) {
            case "find_block" -> find(blocks(a.length > 0 ? a[0] : null), num(a, 1, "find_block's radius", 24), 1, true);
            case "find_blocks" -> find(blocks(a.length > 0 ? a[0] : null), num(a, 1, "find_blocks's radius", 24), (int) Math.clamp(num(a, 2, "find_blocks's most", 16), 1, 64), false);
            case "block_at" -> {
                BlockPos p = pos(a, 0, what);
                yield now(body.loaded(p) ? name(body.world().getBlockState(p).getBlock()) : "unknown");
            }
            case "is_ripe" -> {
                BlockPos p = pos(a, 0, what);
                yield now(body.loaded(p) && Work.ripe(body.world().getBlockState(p)));
            }
            case "ground" -> now(ground(num(a, 0, "ground's x"), num(a, 1, "ground's z")));
            case "light_at" -> now((double) body.light(pos(a, 0, what)));
            case "is_night" -> now(body.night());
            case "me" -> {
                Vec3 m = body.me();
                yield now(at(m.x, m.y, m.z).set("health", body.health()).set("max_health", Eleventh.HEALTH));
            }
            case "owner" -> {
                Vec3 o = body.owner();
                yield now(at(o.x, o.y, o.z));
            }
            case "fly_to" -> fly(new Vec3(num(a, 0, "fly_to's x"), num(a, 1, "fly_to's y"), num(a, 2, "fly_to's z")), Math.clamp(num(a, 3, "fly_to's within", 2), 1, 16));
            case "mine" -> mine(pos(a, 0, what));
            case "place" -> place(item(a, 0, "place's item"), pos(a, 1, what));
            case "count" -> now((double) carried(item(a, 0, "count's item")));
            case "pack" -> now(list(body.pack()));
            case "borrow" -> {
                Item i = item(a, 0, "borrow's item");
                if (!lent(i)) yield now(0.0, "it may only borrow building blocks, torches, seeds and saplings");
                if (body.me().distanceTo(body.owner()) > ARM) yield now(0.0, FROM_OWNER);
                yield now((double) body.borrow(i, (int) Math.clamp(num(a, 1, "borrow's amount", 1), 0, 64)));
            }
            case "give_owner" -> {
                Item i = item(a, 0, "give_owner's item");
                if (body.me().distanceTo(body.owner()) > ARM) yield no(FROM_OWNER);
                int n = (int) Math.min(carried(i), num(a, 1, "give_owner's amount", 1e6));
                if (n < 1) yield no("it carries no " + name(i));
                yield after(6, () -> of((double) body.hand(i, n)));
            }
            case "look_in" -> {
                BlockPos p = pos(a, 0, what);
                Object c = chest(p);
                if (c instanceof String why) yield no(why);
                Container in = (Container) c;
                List<ItemStack> all = new ArrayList<>();
                double free = 0;
                for (int i = 0; i < in.getContainerSize(); i++) if (in.getItem(i).isEmpty()) free++;
                else all.add(in.getItem(i));
                Table t = new Table().set("items", list(all)).set("free", free);
                yield after(8, () -> of(t));
            }
            case "store" -> store(pos(a, 0, what), item(a, 3, "store's item"), (int) num(a, 4, "store's amount", 1e6));
            case "pick_up" -> {
                double r = Math.clamp(num(a, 0, "pick_up's radius", 3), 1, 4);
                yield after(6, () -> of((double) body.gather(r)));
            }
            case "monsters" -> now(seen(body.monsters(Math.clamp(num(a, 0, "monsters's radius", 16), 1, 24))));
            case "animals" -> now(seen(body.animals(Math.clamp(num(a, 0, "animals's radius", 16), 1, 24))));
            case "shoot" -> strike((int) num(a, 0, "shoot's id"), SHOT, 2, 40);
            case "hit" -> strike((int) num(a, 0, "hit's id"), BLOW, 4, 60);
            case "hide_spot" -> hide(Math.clamp(num(a, 0, "hide_spot's radius", 12), 2, 16));
            case "show" -> {
                body.show(item(a, 0, "show's item"));
                yield now(true);
            }
            case "wait" -> after((int) (20 * Math.clamp(num(a, 0, "wait's seconds"), 0, 30)), () -> of(true));
            case "now" -> now((body.time() - began) / 20.0);
            default -> throw new IllegalStateException(what);
        };
    }

    private Ability after(int ticks, java.util.function.Supplier<Object[]> then) {
        long from = body.time();
        return () -> body.time() - from < ticks ? null : then.get();
    }

    private Ability find(Predicate<BlockState> wanted, double radius, int most, boolean one) {
        BlockPos centre = BlockPos.containing(body.me());
        int reach = (int) Math.clamp(radius, 1, Work.REACH);
        int[] next = {0};
        Table out = new Table();
        return () -> {
            for (int n = 0; n < 2500; n++) {
                if (next[0] >= Work.OFFSETS.length || Work.OFFSETS[next[0]].distSqr(BlockPos.ZERO) > reach * reach || out.length() >= most) return of(one ? out.get(1.0) : out);
                BlockPos p = centre.offset(Work.OFFSETS[next[0]++]);
                if (!body.loaded(p)) continue;
                BlockState s = body.world().getBlockState(p);
                if (s.isAir() || !wanted.test(s)) continue;
                out.set((double) out.length() + 1, at(p.getX(), p.getY(), p.getZ()).set("block", name(s.getBlock())));
            }
            return null;
        };
    }

    private Object ground(double x, double z) {
        BlockPos p = BlockPos.containing(x, body.owner().y + 0.01, z);
        if (!body.loaded(p)) return null;
        for (int k = 0; k < 24 && solid(p); k++) p = p.above();
        for (int k = 0; k < 24 && !solid(p.below()); k++) p = p.below();
        return solid(p) || !solid(p.below()) ? null : (double) p.getY();
    }

    private boolean solid(BlockPos p) {
        return !body.world().getBlockState(p).getCollisionShape(body.world(), p).isEmpty();
    }

    private Ability fly(Vec3 to, double within) {
        if (to.distanceTo(body.owner()) > TETHER) return no("that is more than " + (int) TETHER + " blocks from its owner");
        if (!body.lives(BlockPos.containing(to))) return no("too far away");
        long[] since = {body.time()};
        double[] best = {1e9};
        return () -> {
            double d = body.me().distanceTo(to);
            if (d <= within) {
                body.halt();
                return of(true);
            }
            if (d < best[0] - 0.3) {
                best[0] = d;
                since[0] = body.time();
            }
            if (body.time() - since[0] > 120) {
                body.halt();
                return of(false, "it couldn't get nearer than " + String.format(java.util.Locale.ROOT, "%.1f", best[0]) + " blocks");
            }
            body.head(to);
            return null;
        };
    }

    private Ability mine(BlockPos p) {
        if (far(p)) return no(TOO_FAR);
        String why = Work.leaveAlone(body.world(), p, body::own, body.begun());
        if (why == null) why = body.barred(p, false);
        if (why != null) return no(why);
        BlockState was = body.world().getBlockState(p);
        long from = body.time();
        int needs = (int) Math.clamp(8 + was.getDestroySpeed(body.world(), p) * 15, 8, 60);
        return () -> {
            long t = body.time() - from;
            if (!body.world().getBlockState(p).is(was.getBlock())) return of(false, "it's gone");
            if (far(p)) return of(false, TOO_FAR);
            body.knock(p, Math.min(1, t / (double) needs));
            if (t < needs) return null;
            List<ItemStack> got = body.take(p);
            if (got == null) return of(false, "it isn't allowed to here");
            StringBuilder b = new StringBuilder();
            for (ItemStack s : got) if (!s.isEmpty()) b.append(b.isEmpty() ? "" : ", ").append(s.getCount()).append(' ').append(name(s.getItem()));
            body.packed(got);
            return of(true, b.isEmpty() ? "nothing" : b.toString());
        };
    }

    /** What it may put down: ordinary blocks, and nothing that burns, bursts or holds things. */
    private static BlockState block(Item i) {
        if (!(i instanceof BlockItem b) || b.getBlock() instanceof EntityBlock || b.getBlock() == Blocks.TNT) return null;
        return b.getBlock().defaultBlockState();
    }

    private static boolean lent(Item i) {
        BlockState s = block(i);
        return s != null && !Work.ore(s) && new ItemStack(i).getRarity() == net.minecraft.world.item.Rarity.COMMON;
    }

    private Ability place(Item i, BlockPos p) {
        if (carried(i) < 1) return no("it carries no " + name(i));
        BlockState s = block(i);
        if (s == null) return no(name(i) + " can't be put down by it");
        if (far(p)) return no(TOO_FAR);
        if (!body.loaded(p)) return no("too far away");
        BlockState there = body.world().getBlockState(p);
        if (!there.canBeReplaced()) return no("that spot is taken by " + name(there.getBlock()));
        boolean held = false;
        for (Direction d : Direction.values()) held |= solid(p.relative(d));
        if (!held) return no("there is nothing beside or under that spot to hold it");
        String why = body.barred(p, true);
        if (why != null) return no(why);
        return after(6, () -> {
            if (carried(i) < 1) return of(false, "it carries no " + name(i));
            if (!body.place(p, s)) return of(false, name(i) + " can't stay there, or it isn't allowed to");
            spend(i, 1);
            return of(true);
        });
    }

    private Object chest(BlockPos p) {
        if (far(p)) return TOO_FAR;
        String why = body.barred(p, false);
        if (why != null) return why;
        Container c = body.chest(p);
        return c == null ? "there is no chest or barrel it may open there" : c;
    }

    private Ability store(BlockPos p, Item i, int most) {
        Object c = chest(p);
        if (c instanceof String why) return now(0.0, why);
        if (carried(i) < 1) return now(0.0, "it carries no " + name(i));
        return after(10, () -> {
            Container in = (Container) c;
            int want = Math.min(most, carried(i)), left = want;
            for (ItemStack s : List.copyOf(body.pack())) {
                if (!s.is(i) || left < 1) continue;
                ItemStack part = s.split(Math.min(left, s.getCount()));
                left -= part.getCount();
                ItemStack over = net.minecraft.world.level.block.entity.HopperBlockEntity.addItem(null, in, part, null);
                left += over.getCount();
                if (over.isEmpty()) continue;
                body.packed(List.of(over));
                break;
            }
            body.pack().removeIf(ItemStack::isEmpty);
            in.setChanged();
            return left > 0 ? of((double) want - left, "it is full") : of((double) want);
        });
    }

    private Table seen(List<Body.Seen> all) {
        Vec3 me = body.me();
        Table t = new Table();
        all.stream().sorted(Comparator.comparingDouble(s -> s.at().distanceToSqr(me))).limit(32).forEach(s -> t.set((double) t.length() + 1, at(s.at().x, s.at().y, s.at().z)
                .set("id", (double) s.id()).set("kind", s.kind()).set("distance", s.at().distanceTo(me)).set("health", s.health()).set("can_see_me", s.seesMe())));
        return t;
    }

    private Ability strike(int id, double reach, float much, int rest) {
        return () -> {
            if (!body.alive(id)) return of(false, "it is gone");
            if (body.time() < ready) return null;
            Body.Seen s = body.monsters(32).stream().filter(m -> m.id() == id).findFirst().orElse(null);
            if (s == null) {
                s = body.animals(32).stream().filter(m -> m.id() == id).findFirst().orElse(null);
                if (s == null) return of(false, "that isn't near it");
                String why = body.spared(id);
                if (why != null) return of(false, why);
            }
            Vec3 me = body.me(), at = s.at().add(0, s.tall() / 2, 0);
            double d = Math.min(me.distanceTo(at), me.distanceTo(s.at()));
            if (d > reach) return of(false, "out of reach: " + Math.round(d) + " blocks away");
            if (!body.clear(me, at)) return of(false, "there is no clear line to it");
            ready = body.time() + rest;
            body.strike(id, much, reach > BLOW);
            return of(true);
        };
    }

    private Ability hide(double radius) {
        List<Body.Seen> all = body.monsters(24);
        BlockPos me = BlockPos.containing(body.me());
        int[] next = {0};
        return () -> {
            for (int n = 0; n < 150; n++) {
                if (next[0] >= Work.OFFSETS.length || Work.OFFSETS[next[0]].distSqr(BlockPos.ZERO) > radius * radius) return of((Object) null);
                BlockPos p = me.offset(Work.OFFSETS[next[0]++]);
                if (!body.loaded(p) || !body.world().getBlockState(p).isAir()) continue;
                Vec3 c = Vec3.atCenterOf(p);
                if (all.stream().noneMatch(m -> body.clear(m.at().add(0, m.tall() * 0.85, 0), c))) return of(at(c.x, c.y, c.z));
            }
            return null;
        };
    }
}
