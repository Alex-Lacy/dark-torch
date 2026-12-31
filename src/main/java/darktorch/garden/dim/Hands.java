package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jspecify.annotations.Nullable;

/**
 * Hands through the glass (the Dark Room spec, sections 6 and 7): everything a player does at a pane, with the nook
 * closed. Both click events are heard on both sides, because sneaking with an item skips a block's own use, and a left
 * click in creative breaks at once. The client only decides whether the click is ours; the server does the rest.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class Hands {
    private Hands() {}

    /** Held this long on one pane, a food is fed: 0.8 seconds. */
    static final int HOLD_TICKS = 16;
    /** A held button repeats every four ticks; a gap longer than this is a new press. */
    static final int HOLD_GAP = 8;
    /** A button down for less than this is a click. */
    private static final int CLICK_TICKS = 8;
    /** Clicks this far apart on one pane are a held button's repeats, not taps. */
    private static final int REPEAT_LEAST = 4, REPEAT_MOST = 5;
    /** A held left button starts again as often as every tick, and in creative every six. */
    private static final int KNOCK_GAP = 8;
    /** Two knocks begun within this many ticks of each other choose whose pane it is ({@link Line#chooses}). */
    static final int TWO_KNOCKS = 16;
    /** The colour of a tap's ring. */
    static final int RING_COLOUR = 0xFFF0D8;

    /** What an item in the hand is to a nook. */
    enum Sort { EMPTY, THING, BUCKET, PLANT, FOOD, BOOK, NAME, OTHER }

    static Sort sort(ItemStack s) {
        if (s.isEmpty()) return Sort.EMPTY;
        if (food(s) >= 0) return Sort.FOOD;
        if (s.is(Items.BOOK)) return Sort.BOOK;
        if (s.is(Items.NAME_TAG) && s.has(DataComponents.CUSTOM_NAME)) return Sort.NAME;
        if (s.is(Items.WATER_BUCKET) || s.is(Items.LAVA_BUCKET) || s.is(Items.POWDER_SNOW_BUCKET) || s.is(Items.BUCKET)) return Sort.BUCKET;
        if (s.getItem() instanceof BlockItem b) {
            if (Nook.isCellThing(b.getBlock().defaultBlockState())) return Sort.THING;
            if (((FlowerPotBlock) Blocks.FLOWER_POT).getFullPot(b.getBlock()) != Blocks.AIR) return Sort.PLANT;
        }
        return Sort.OTHER;
    }

    // ---- Food (section 6.1) ----

    private static final Map<Item, Integer> FOODS = new HashMap<>();

    private static void food(int colour, Item... items) {
        for (Item i : items) FOODS.put(i, colour);
    }

    static {
        food(0xFFA028, Items.TORCH, Items.LANTERN, Items.CANDLE);
        food(0x38D8E8, Items.SOUL_TORCH, Items.SOUL_LANTERN);
        food(0xF03828, Items.REDSTONE, Items.REDSTONE_TORCH);
        food(0xFFE040, Items.GLOWSTONE_DUST);
        food(0xFFB820, Items.GLOW_BERRIES);
        food(0x20C8B0, Items.GLOW_INK_SAC, Items.GLOW_LICHEN);
        food(0x60D890, Items.SEA_PICKLE);
        food(0xA868F0, Items.AMETHYST_SHARD);
        food(0x2848D8, Items.LAPIS_LAZULI);
        food(0xFF7818, Items.BLAZE_POWDER);
        food(0x70E8E0, Items.PRISMARINE_CRYSTALS);
    }

    /** The colour a food turns a belly (a floor's light-thing among them), or -1 for anything that isn't one. */
    public static int food(ItemStack s) {
        Integer c = FOODS.get(s.getItem());
        if (c != null) return c;
        var dye = s.get(DataComponents.DYE);
        return dye == null ? Sparks.food(s) : dye.getTextureDiffuseColor() & 0xFFFFFF;
    }

    // ---- Presses ----

    /** One player's button on one pane. */
    private static final class Press {
        BlockPos pane = BlockPos.ZERO;
        Item with = Items.AIR;
        long began, last = Long.MIN_VALUE / 2;
        boolean fed;
        /** When the press before this one began, for two knocks in a row. */
        long before = Long.MIN_VALUE / 2;
        /** Whether it began on an empty cell, with something that a click sets down there. */
        boolean sets;
    }

    /** The last right and left presses, by player. */
    private static final Map<UUID, Press> RIGHT = new HashMap<>(), LEFT = new HashMap<>();

    @SubscribeEvent
    static void onStopped(ServerStoppedEvent event) {
        RIGHT.clear();
        LEFT.clear();
    }

    @SubscribeEvent
    static void onRight(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pane = event.getPos();
        if (!Nooks.allowed(level.dimension()) || event.getEntity().isSpectator()) return;
        BlockPos cell = Nook.behind(level, pane, event.getFace());
        if (cell == null) return;
        Sort sort = sort(event.getItemStack());
        if (sort == Sort.OTHER) return;
        if (event.getHand() == InteractionHand.OFF_HAND) {
            // The other hand does nothing here, but it mustn't set a lamp down on the room's side of the glass either.
            if (sort != Sort.THING && sort != Sort.BUCKET || light(event.getItemStack())) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        Nook.Shape shape = Nook.find(level, cell);
        if (shape == null) return;
        // An ordinary block of light is only for a window that is already dark; before that it is something to build with.
        if (sort == Sort.THING && light(event.getItemStack()) && !Nook.live(level, shape)) return;
        event.setCanceled(true);
        event.setCancellationResult(sort == Sort.FOOD ? InteractionResult.CONSUME : InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer p) click(p, p.level(), shape, cell, event.getHitVec().getLocation(), sort);
    }

    @SubscribeEvent
    static void onLeft(PlayerInteractEvent.LeftClickBlock event) {
        Level level = event.getLevel();
        BlockPos pane = event.getPos();
        if (!Nooks.allowed(level.dimension())) return;
        BlockPos cell = Nook.behind(level, pane, event.getFace());
        if (cell == null) return;
        if (level.isClientSide()) {
            // Whose nook it is only the server knows, so a sneaking break is started here and put right if it says no.
            if (event.getEntity().isShiftKeyDown()) return;
            Nook.Shape shape = Nook.find(level, cell);
            if (shape != null && Nook.live(level, shape)) event.setCanceled(true);
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Nook n = Roost.of(p.level().getServer()).withCell(level.dimension(), cell);
        if (n == null || !n.live()) return;
        if (p.isShiftKeyDown() && Guard.mayBreak(p, n, pane)) return;
        event.setCanceled(true);
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        Press press = LEFT.computeIfAbsent(p.getUUID(), k -> new Press());
        long now = p.level().getGameTime();
        boolean same = press.pane.equals(pane);
        long gap = now - press.last;
        boolean held = same && gap <= KNOCK_GAP;
        // While the button is down it knocks again every tick, or in creative every six: anything slower than that is another knock.
        boolean twice = same && gap > (p.getAbilities().instabuild ? KNOCK_GAP : 2) && now - press.began <= TWO_KNOCKS;
        press.pane = pane;
        press.last = now;
        if (!held || twice) press.began = now;
        if (twice && Line.chooses(p, p.level(), n, Nooks.isAt(Roost.of(p.level().getServer()).household(n.owner), n, cell) != null ? cell : aimed(p, n, pane, cell))) {
            sound(p.level(), pane, DimSounds.KNOCK.get(), 1);
            press.began = Long.MIN_VALUE / 2;
            return;
        }
        if (!held) {
            knock(p, n, aimed(p, n, pane, cell));
        }
    }

    /** The cell a knock on a pane is for, by where the look meets the glass; the event doesn't say. */
    private static BlockPos aimed(ServerPlayer p, Nook n, BlockPos pane, BlockPos cell) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle(), face = Vec3.atCenterOf(pane).add(Vec3.atLowerCornerOf(n.front().getUnitVec3i()).scale(0.5));
        Vec3 in = Vec3.atLowerCornerOf(n.front().getOpposite().getUnitVec3i());
        double ahead = look.dot(in);
        return ahead < 0.05 ? cell : seen(p, n, n.shape(), cell, eye.add(look.scale(face.subtract(eye).dot(in) / ahead)), false);
    }

    /** Does something once a player lets go of the right button, unless holding it on the glass came to something. Whoever can hold as well as tap is only answered then. */
    static void whenLetGo(ServerLevel level, ServerPlayer p, Runnable what) {
        Press press = RIGHT.computeIfAbsent(p.getUUID(), k -> new Press());
        letGo(level, press, press.began, what);
    }

    private static void letGo(ServerLevel level, Press press, long began, Runnable what) {
        Nooks.later(level, 4, () -> {
            if (press.began != began && press.fed) return;
            if (press.began == began && level.getGameTime() - press.last <= HOLD_GAP) letGo(level, press, began, what);
            else if (!press.fed) what.run();
        });
    }

    /** Whether a player may feed, put in, take out and break here: the owner, and those they trust. */
    public static boolean tends(ServerPlayer p, Nook n) {
        return p.getUUID().equals(n.owner) || Roost.of(p.level().getServer()).household(n.owner).trusted.contains(p.getUUID());
    }

    // ---- Right clicks ----

    /** How far behind the glass's face the fronts of the Dims are. */
    private static final double DEEP = 1.3;

    /**
     * What a player who touched the glass means: the Dim (or, to take it out, the thing) they are looking at through it, which from the side isn't behind its own
     * pane, or the pane's own cell if they are looking at nothing.
     */
    static BlockPos seen(ServerPlayer p, @Nullable Nook n, Nook.Shape shape, BlockPos cell, Vec3 hit, boolean pours) {
        Vec3 in = Vec3.atLowerCornerOf(shape.front().getOpposite().getUnitVec3i()), way = hit.subtract(p.getEyePosition());
        double ahead = way.dot(in);
        if (ahead < 0.2) return cell;
        Vec3 at = hit.add(way.scale(DEEP / ahead));
        BlockPos seen = shape.front().getAxis() == Direction.Axis.Z ? new BlockPos(net.minecraft.util.Mth.floor(at.x), cell.getY(), cell.getZ()) : new BlockPos(cell.getX(), cell.getY(), net.minecraft.util.Mth.floor(at.z));
        if (!shape.cells().contains(seen)) return cell;
        boolean thing = !p.level().getBlockState(seen).isAir();
        // A Dim either way comes before a thing, unless what they hold only goes into things. A thing is only meant by a sneaking
        // hand, which takes it out: a plain tap beside a lamp still calls somebody to the pane it touched.
        if (pours) return thing ? seen : cell;
        if (someone(p, n, seen)) return seen;
        return someone(p, n, cell) || !thing || !p.isShiftKeyDown() ? cell : seen;
    }

    private static boolean someone(ServerPlayer p, @Nullable Nook n, BlockPos cell) {
        return n != null && (n.kept(cell) || Nooks.isAt(Roost.of(p.level().getServer()).household(n.owner), n, cell) != null);
    }

    /** {@code touched} is the cell behind the pane that was clicked; things go in there, and anything else is done to what {@link #seen} says. */
    private static void click(ServerPlayer p, ServerLevel level, Nook.Shape shape, BlockPos touched, Vec3 hit, Sort sort) {
        Roost roost = Roost.of(level.getServer());
        Nook n = roost.withCell(level.dimension(), touched);
        BlockPos cell = sort == Sort.THING ? touched : seen(p, n, shape, touched, hit, sort == Sort.BUCKET || sort == Sort.PLANT);
        BlockPos pane = shape.pane(touched);
        // A nook that came to life with nobody by is found the first time somebody touches it.
        if (n == null) Nooks.changed(level, pane, null);
        ItemStack stack = p.getMainHandItem();
        long now = level.getGameTime();
        Press press = RIGHT.computeIfAbsent(p.getUUID(), k -> new Press());
        long gap = now - press.last;
        boolean same = press.pane.equals(pane) && press.with == stack.getItem();
        boolean held = same && gap <= HOLD_GAP;
        press.last = now;
        if (!held) {
            press.pane = pane;
            press.with = stack.getItem();
            press.began = now;
            press.fed = false;
        }
        boolean mine = n == null || tends(p, n);
        if (n != null) Heap.wake(level, n);
        if (sort == Sort.FOOD) {
            // A click with one of the Abyss's things or a light, on a pane with nobody behind it, sets that down there. Held, it is food, as anything else
            // is; and which it is shows only once the button's repeats have stopped.
            if (Sparks.floor(stack) >= 0 || light(stack) || wick(p, level, n, touched, stack)) {
                if (!held) press.sets = level.getBlockState(touched).isAir() && !someone(p, n, touched) && !someone(p, n, cell);
                Item with = stack.getItem();
                if (press.sets) Nooks.later(level, HOLD_GAP + 1, () -> {
                    if (press.last != now || !press.pane.equals(pane) || now - press.began >= CLICK_TICKS || !p.isAlive() || !p.getMainHandItem().is(with)) return;
                    setsDown(p, level, touched, hit, p.getMainHandItem());
                });
            }
            if (n == null) return;
            if (!held) offer(p, level, n, cell);
            else if (!press.fed && now - press.began >= HOLD_TICKS && mine) press.fed = feed(p, level, roost, n, cell, hit, stack);
            return;
        }
        // An empty hand held on a pane is a palm on it, or lights the candle there.
        if (sort == Sort.EMPTY && held && n != null && !p.isShiftKeyDown()) {
            if (press.fed) return;
            if (now - press.began >= HOLD_TICKS) {
                press.fed = Line.kindles(p, level, n, touched) || Bond.palm(p, level, n, cell);
                if (press.fed) return;
            }
        }
        // A held button's repeats do nothing more; two quick taps are still two.
        if (same && gap >= REPEAT_LEAST && gap <= REPEAT_MOST) {
            if (sort == Sort.EMPTY && n != null && n.live()) Tag.doubleTap(p, level, n, cell);
            return;
        }
        BlockState in = level.getBlockState(cell);
        switch (sort) {
            case BOOK -> PageNet.open(p);
            case NAME -> {
                Resident r = n == null ? null : Nooks.isAt(Roost.of(level.getServer()).household(n.owner), n, cell);
                if (!mine || r == null || r.body() == null) {
                    ring(level, shape, cell, hit, 0);
                    break;
                }
                String name = stack.getHoverName().getString();
                if (name.equals(r.name)) break;
                r.name = name;
                Roost.of(level.getServer()).setDirty();
                stack.consume(1, p);
                r.body.lookAtPlayer();
                r.body.act(Dim.PUFF, 0);
                n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 24);
            }
            case EMPTY -> {
                if (p.isShiftKeyDown() && !in.isAir()) {
                    if (mine && Claims.mayTake(level, cell, p.getUUID())) takeOut(p, level, cell, in);
                    else ring(level, shape, touched, hit, 0);
                } else if (n != null && now < n.asking && !Nooks.pageSeen(level, p.getUUID())) {
                    // It is holding a page up to them: any pane opens it.
                    ring(level, shape, touched, hit, 0);
                    n.asking = 0;
                    Resident yours = roost.household(n.owner).yours();
                    if (yours != null && yours.nook == n && yours.body() != null) yours.body.act(Dim.IDLE, 0);
                    PageNet.open(p);
                } else tap(p, level, n, shape, touched, cell, hit);
            }
            case THING -> {
                if (n != null && Lantern.leaves(p, level, n, cell, stack)) break;
                if (n != null && !p.isShiftKeyDown() && Lantern.enters(p, level, n, seen(p, n, shape, touched, hit, false), stack)) break;
                boolean inside = Lantern.marked(stack, p.getUUID());
                boolean free = in.isAir() && (n == null || !n.kept(cell)) && (!light(stack) || Drinking.takes(level, n));
                if (free && mine && Claims.mayTake(level, cell, p.getUUID())) {
                    if (!putIn(p, level, n, shape, cell, hit, stack)) ring(level, shape, cell, hit, 0);
                    else if (inside && n != null && !p.getUUID().equals(n.owner)) Lantern.hung(p, level, n, cell);
                } else ring(level, shape, cell, hit, free || in.isAir() && light(stack) ? 0 : toFree(level, n, shape, cell));
            }
            case BUCKET -> {
                if (!mine || !(in.getBlock() instanceof AbstractCauldronBlock) || !Claims.mayTake(level, cell, p.getUUID()) || !pour(p, level, cell, in, stack)) ring(level, shape, touched, hit, 0);
            }
            case PLANT -> {
                if (!mine || !in.is(Blocks.FLOWER_POT) || !Claims.mayTake(level, cell, p.getUUID())) {
                    ring(level, shape, touched, hit, 0);
                    break;
                }
                level.setBlockAndUpdate(cell, ((FlowerPotBlock) in.getBlock()).getFullPot(((BlockItem) stack.getItem()).getBlock()).defaultBlockState());
                stack.consume(1, p);
                sound(level, cell, SoundEvents.CROP_PLANTED, 1);
                Nooks.changed(level, cell, p.getUUID());
            }
            default -> {}
        }
    }

    /** Whether an item is an ordinary light that the Dims could drink. */
    private static boolean light(ItemStack s) {
        return s.getItem() instanceof BlockItem b && Drinking.ordinary(b.getBlock());
    }

    /** A candle for a Dim that is ready to pass its flame on. */
    private static boolean wick(ServerPlayer p, ServerLevel level, @Nullable Nook n, BlockPos cell, ItemStack s) {
        return s.is(Items.CANDLE) && Line.awaits(p, level, n, cell);
    }

    /** One of the Abyss's things, or an ordinary light to be drunk, goes into an empty cell. If it can't, the pane rings. */
    private static void setsDown(ServerPlayer p, ServerLevel level, BlockPos cell, Vec3 hit, ItemStack stack) {
        Nook.Shape shape = Nook.find(level, cell);
        if (shape == null) return;
        Nook n = Roost.of(level.getServer()).withCell(level.dimension(), cell);
        int floor = Sparks.floor(stack);
        if (n != null && !tends(p, n) || !level.getBlockState(cell).isAir() || someone(p, n, cell) || !Claims.mayTake(level, cell, p.getUUID()) || floor < 0 && !Drinking.takes(level, n) && !wick(p, level, n, cell, stack)) {
            ring(level, shape, cell, hit, 0);
            return;
        }
        if (floor < 0) {
            if (!putIn(p, level, n, shape, cell, hit, stack)) ring(level, shape, cell, hit, 0);
            return;
        }
        level.setBlock(cell, DimGarden.FLOOR_THING.get().defaultBlockState().setValue(FloorThingBlock.FLOOR, floor).setValue(FloorThingBlock.FACING, shape.front()), 3);
        sound(level, cell, DimSounds.PUT.get(), 0.8f);
        stack.consume(1, p);
        Nooks.finishes(level, cell, p.getUUID());
        Nooks.changed(level, cell, p.getUUID());
        // Nobody comes to Keter's or Da'at's, but whoever is here looks at it.
        if (Sparks.draws(floor) == null && n != null && n.live()) Arrivals.heard(level, n, cell);
    }

    /** Shows a ring on a pane, spreading from the point touched and running {@code across} panes to the viewer's right. */
    static void ring(ServerLevel level, Nook.Shape shape, BlockPos cell, Vec3 hit, int across) {
        fx(level, DimNet.Fx.RING, shape, cell, hit, RING_COLOUR, across);
        sound(level, shape.pane(cell), DimSounds.TAP.get(), 1.7f);
    }

    /** Something to draw on a cell's pane, at the point of it that was touched (its middle, if null). */
    static void fx(ServerLevel level, int kind, Nook.Shape shape, BlockPos cell, @Nullable Vec3 hit, int colour, int arg) {
        BlockPos pane = shape.pane(cell);
        float u = 0.5f, v = 0.5f;
        if (hit != null) {
            double x = hit.x - pane.getX(), z = hit.z - pane.getZ();
            u = (float) Math.clamp(switch (shape.front()) {
                case NORTH -> 1 - x;
                case EAST -> 1 - z;
                case WEST -> z;
                default -> x;
            }, 0, 1);
            v = (float) Math.clamp(hit.y - pane.getY(), 0, 1);
        }
        DimNet.show(level, new DimNet.Fx(kind, pane, shape.front().get2DDataValue(), u, v, colour, arg));
    }

    /** How many panes along, to the viewer's right, the nearest cell with room for a thing is; 0 if there is none. */
    private static int toFree(ServerLevel level, @Nullable Nook n, Nook.Shape shape, BlockPos cell) {
        int best = 0;
        for (BlockPos c : shape.cells()) {
            if (!level.getBlockState(c).isAir() || n != null && n.kept(c)) continue;
            int d = shape.across(cell, c);
            if (d != 0 && (best == 0 || Math.abs(d) < Math.abs(best))) best = d;
        }
        return best;
    }

    // ---- Tap, Follow and greetings ----

    private static void tap(ServerPlayer p, ServerLevel level, @Nullable Nook n, Nook.Shape shape, BlockPos touched, BlockPos cell, Vec3 hit) {
        ring(level, shape, touched, hit, 0);
        if (n == null || !n.live() || Run.ring(p, level, n, touched)) return;
        Household h = Roost.of(level.getServer()).household(n.owner);
        // A game has its own answers, and counts them itself.
        if (n.round == null && n.seek == null && n.run == null) Drinking.answered(level, n, cell, 1, p.getUUID());
        // In a game the pane that was touched counts as well as the one seen through it, so a catch is never lost to where you stand.
        BlockPos sought = n.round != null ? n.round.flaring() : n.seek != null ? n.seek.hiding() : null;
        if (Tag.tapped(p, level, n, touched.equals(sought) || n.run != null ? touched : cell, hit)) return;
        if (p.isShiftKeyDown() && greet(p, n, cell, -1)) return;
        follow(level, n, h, cell);
        if (h.met(p.getUUID())) {
            Company.tell(level, n, h);
            // Once the nearest has come to the glass, everyone greets somebody they now know.
            Nooks.later(level, 24, () -> {
                for (Resident r : h.each()) if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !n.held) r.body.act(h.hello(), 0);
            });
        }
        if (!p.getUUID().equals(n.owner)) Roost.of(level.getServer()).setDirty();
    }

    /** The nearest awake Dim that can get there hops to the cell and presses its face to the glass. */
    static void follow(ServerLevel level, Nook n, Household h, BlockPos cell) {
        Nook.Outline o = n.outlineAt(cell);
        if (o != null) {
            if (o.body() != null) o.body.lookAtPlayer();
            return;
        }
        Resident guest = n.guestAt(cell);
        if (guest != null) {
            if (guest.body() == null) return;
            guest.body.lookAtPlayer();
            guest.body.act(Dim.FACE_PRESS, 0);
            n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 20);
            return;
        }
        long now = level.getGameTime();
        Resident there = Nooks.isAt(h, n, cell);
        if (now < n.busyUntil && (there == null || there.body() == null || there.body.hopping())) {
            // One of them moves at a time, so this waits for the hop to land. Of several taps the last is answered.
            boolean waits = n.nextTap != null;
            n.nextTap = cell;
            if (!waits) Nooks.later(level, (int) (n.busyUntil - now), () -> {
                BlockPos to = n.nextTap;
                n.nextTap = null;
                if (to != null && n.live() && !n.held) follow(level, n, h, to);
            });
            return;
        }
        Resident r = Arrivals.wanted(level, n, cell);
        if (r != null && !r.body.hopping()) {
            // Whoever is in that cell lets your Dim have it.
            if (there != null && there != r) {
                makeRoom(level, n, cell, r.at);
                there.awayUntil = now + Nooks.CALLED_TICKS;
            }
        } else r = nearest(h, n, cell);
        if (r == null) return;
        comes(level, n, r, cell);
    }

    static void comes(ServerLevel level, Nook n, Resident r, BlockPos cell) {
        r.awayUntil = level.getGameTime() + Nooks.CALLED_TICKS;
        if (!n.open().contains(cell)) {
            // There's a thing in that cell: the nearest one only looks.
            r.body.lookAt(n.pane(cell));
            r.body.act(Dim.HEAD_TILT, 0);
            return;
        }
        int wait = 0;
        if (!cell.equals(r.at) && !n.reach(r.at).contains(cell)) {
            Nooks.slips(level, r, cell);
            wait = Arrivals.EYES_TICKS;
        } else if (!cell.equals(r.at)) {
            Nooks.hop(n, r, cell);
            wait = r.body.hopLength();
        }
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + wait + 20);
        Nooks.later(level, wait, () -> {
            if (r.body() == null || !cell.equals(r.at) || n.held) return;
            r.body.lookAtPlayer();
            r.body.act(Dim.FACE_PRESS, 0);
        });
    }

    /** The nearest resident that is awake, still, and in the same run of open cells; for a cell with a thing in it, the nearest in the nook. */
    static @Nullable Resident nearest(Household h, Nook n, BlockPos cell) {
        return nearest(h, n, cell, n.open().contains(cell) ? n.reach(cell) : n.cells());
    }

    private static @Nullable Resident nearest(Household h, Nook n, BlockPos cell, List<BlockPos> run) {
        Resident best = null;
        for (Resident r : h.all()) {
            if (r.nook != n || r.body() == null || !run.contains(r.at) || r.body.hopping() || r.body.is(Dim.ASLEEP) || r.body.is(Dim.OUTLINE)) continue;
            if (best == null || r.at.distManhattan(cell) < best.at.distManhattan(cell)) best = r;
        }
        return best;
    }

    /**
     * A greeting on your Dim's own pane (section 7): a knock leans it one toward round, a crouched tap one toward long,
     * once each time its owner comes back to it. False if this isn't that pane or not its owner.
     */
    static boolean greet(ServerPlayer p, Nook n, BlockPos cell, int way) {
        ServerLevel level = p.level();
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(n.owner);
        Resident r = h.yours();
        if (r == null || r.nook != n || !cell.equals(r.at) || r.body() == null || r.body.is(Dim.OUTLINE) || !p.getUUID().equals(n.owner)) return false;
        r.awayUntil = Math.max(r.awayUntil, level.getGameTime() + 40);
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 24);
        r.body.lookAtPlayer();
        if (h.greeting) {
            h.greeting = false;
            r.lean(r.lean + way);
            roost.setDirty();
            r.body.act(way > 0 ? Dim.GROW_ROUND : Dim.GROW_LONG, r.stage());
        } else r.body.act(way > 0 ? Dim.BUMP : Dim.HEAD_TILT, 0);
        return true;
    }

    /** A knock: everyone in the window jumps, and your Dim puffs up if it was its pane. */
    private static void knock(ServerPlayer p, Nook n, BlockPos cell) {
        ServerLevel level = p.level();
        sound(level, n.pane(cell), DimSounds.KNOCK.get(), 0.8f);
        Household h = Roost.of(level.getServer()).household(n.owner);
        Heap.wake(level, n);
        if (n.held) return;
        Drinking.answered(level, n, cell, 1, p.getUUID());
        boolean greeted = greet(p, n, cell, 1);
        List<Resident> all = new ArrayList<>(h.each());
        all.addAll(n.guests);
        for (Resident r : all) {
            if (r.nook != n || r.body() == null || r.body.is(Dim.OUTLINE) || greeted && r == h.yours()) continue;
            r.body.act(r.kind == Kind.SPROUT ? Dim.LEAF : Dim.JUMP, 0);
        }
    }

    // ---- In and out through the glass ----

    private static boolean putIn(ServerPlayer p, ServerLevel level, @Nullable Nook n, Nook.Shape shape, BlockPos cell, Vec3 hit, ItemStack stack) {
        // Only the first lure finishes a window.
        boolean first = n == null && shape.cells().stream().allMatch(c -> Arrivals.lure(level.getBlockState(c)) == null);
        BlockState s = facing(level, ((BlockItem) stack.getItem()).getBlock().defaultBlockState(), shape, cell, hit);
        // One set down beside a Dim that is ready to pass its flame on is for it to light.
        if (s.is(Blocks.CANDLE) && Line.awaits(p, level, n, cell)) s = s.setValue(BlockStateProperties.LIT, false);
        if (!s.canSurvive(level, cell)) return false;
        if (n != null) makeRoom(level, n, cell, null);
        Drinking.forget(level, cell);
        level.setBlock(cell, s, 3);
        BlockItem.updateCustomBlockEntityTag(level, p, cell, stack);
        BlockEntity holder = level.getBlockEntity(cell);
        if (holder != null) {
            holder.applyComponentsFromItemStack(stack);
            holder.setChanged();
        }
        s.getBlock().setPlacedBy(level, cell, s, p, stack);
        if (first) Nooks.finishes(level, cell, p.getUUID());
        if (n != null) {
            Drinking.found(level, n);
            int wanted = s.is(Blocks.NOTE_BLOCK) ? Bond.NOTE_BLOCK : s.is(Blocks.LECTERN) ? Bond.LECTERN : light(stack) && !Line.candle(s) ? Bond.DRINK : Bond.PASS;
            // The candle is only half of an answer: it is one once it has been lit.
            if (wanted != Bond.PASS) Bond.answered(level, Roost.of(level.getServer()).household(n.owner), p.getUUID(), wanted);
        }
        sound(level, cell, s.getSoundType(level, cell, p).getPlaceSound(), 1);
        stack.consume(1, p);
        Nooks.changed(level, cell, p.getUUID());
        return true;
    }

    /** A cell thing as it goes in: turned to the glass, lit, and a lantern hanging if the upper half of the pane was touched. */
    private static BlockState facing(ServerLevel level, BlockState s, Nook.Shape shape, BlockPos cell, Vec3 hit) {
        Direction front = shape.front();
        if (s.hasProperty(BlockStateProperties.HANGING)) s = s.setValue(BlockStateProperties.HANGING, hit.y - cell.getY() >= 0.5);
        if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, front);
        if (s.hasProperty(BlockStateProperties.ROTATION_16)) s = s.setValue(BlockStateProperties.ROTATION_16, RotationSegment.convertToSegment(front.getOpposite().toYRot()));
        if (s.getBlock() instanceof CandleBlock || s.getBlock() instanceof CampfireBlock) s = s.setValue(BlockStateProperties.LIT, true);
        if (s.getBlock() instanceof RedstoneLampBlock) s = s.setValue(BlockStateProperties.LIT, level.hasNeighborSignal(cell));
        return s;
    }

    /** Whoever is in a cell that is wanted hops to the nearest cell nobody is in; or slips past a lamp to one, or to the cell that is being left; or stays put. */
    private static void makeRoom(ServerLevel level, Nook n, BlockPos cell, @Nullable BlockPos left) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        Resident r = Nooks.isAt(h, n, cell);
        if (r == null) return;
        BlockPos best = null;
        for (BlockPos c : n.reach(cell))
            if (!c.equals(cell) && !n.kept(c) && Nooks.isAt(h, n, c) == null && (best == null || c.distManhattan(cell) < best.distManhattan(cell))) best = c;
        if (best != null) {
            Nooks.hop(n, r, best);
            return;
        }
        for (BlockPos c : n.open())
            if (!c.equals(cell) && !n.kept(c) && Nooks.isAt(h, n, c) == null && (best == null || c.distManhattan(cell) < best.distManhattan(cell))) best = c;
        if (best == null) best = left;
        // With nowhere to go it stays until the window is looked at, and says so then (Nooks.leavesFull).
        if (best != null) Nooks.slips(level, r, best);
    }

    private static void takeOut(ServerPlayer p, ServerLevel level, BlockPos cell, BlockState in) {
        Nook window = Roost.of(level.getServer()).withCell(level.dimension(), cell);
        if (window != null && cell.equals(window.kindling)) return;
        ItemStack out;
        BlockState left = Blocks.AIR.defaultBlockState();
        if (in.getBlock() instanceof FlowerPotBlock pot && pot.getPotted() != Blocks.AIR) {
            out = new ItemStack(pot.getPotted());
            left = pot.getEmptyPot().defaultBlockState();
        } else {
            out = Drinking.drunk(level, cell) ? Drinking.back(in) : in.getBlock() instanceof AbstractCauldronBlock ? new ItemStack(Items.CAULDRON)
                    : in.getCloneItemStack(level, cell, in.getBlock() instanceof AbstractSkullBlock);
            Drinking.forget(level, cell);
            if (in.getBlock() instanceof CandleBlock) out.setCount(in.getValue(CandleBlock.CANDLES));
        }
        sound(level, cell, in.getSoundType(level, cell, p).getBreakSound(), 1);
        Lantern.takenDown(p, level, cell, out);
        // A lectern set up before the glass may have a book on it.
        if (level.getBlockEntity(cell) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity l && l.hasBook()) {
            ItemStack book = l.getBook().copy();
            l.clearContent();
            if (!p.getInventory().add(book)) p.drop(book, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        level.setBlock(cell, left, 3);
        if (!out.isEmpty()) {
            if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, out);
            else if (!p.getInventory().add(out)) p.drop(out, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        Nooks.changed(level, cell, p.getUUID());
    }

    /** Fills or empties the cauldron in a cell. False if this bucket changes nothing. */
    private static boolean pour(ServerPlayer p, ServerLevel level, BlockPos cell, BlockState in, ItemStack bucket) {
        BlockState to;
        ItemStack back;
        SoundEvent sound;
        if (bucket.is(Items.BUCKET)) {
            to = Blocks.CAULDRON.defaultBlockState();
            boolean full = in.is(Blocks.LAVA_CAULDRON) || in.getValueOrElse(LayeredCauldronBlock.LEVEL, 0) == LayeredCauldronBlock.MAX_FILL_LEVEL;
            if (!full) return false;
            if (in.is(Blocks.WATER_CAULDRON)) {
                back = new ItemStack(Items.WATER_BUCKET);
                sound = SoundEvents.BUCKET_FILL;
            } else if (in.is(Blocks.LAVA_CAULDRON)) {
                back = new ItemStack(Items.LAVA_BUCKET);
                sound = SoundEvents.BUCKET_FILL_LAVA;
            } else if (in.is(Blocks.POWDER_SNOW_CAULDRON)) {
                back = new ItemStack(Items.POWDER_SNOW_BUCKET);
                sound = SoundEvents.BUCKET_FILL_POWDER_SNOW;
            } else return false;
        } else {
            back = new ItemStack(Items.BUCKET);
            if (bucket.is(Items.WATER_BUCKET)) {
                to = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL);
                sound = SoundEvents.BUCKET_EMPTY;
            } else if (bucket.is(Items.LAVA_BUCKET)) {
                to = Blocks.LAVA_CAULDRON.defaultBlockState();
                sound = SoundEvents.BUCKET_EMPTY_LAVA;
            } else {
                to = Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL);
                sound = SoundEvents.BUCKET_EMPTY_POWDER_SNOW;
            }
            if (in.equals(to)) return false;
        }
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemUtils.createFilledResult(bucket, p, back));
        level.setBlockAndUpdate(cell, to);
        sound(level, cell, sound, 1);
        Nooks.changed(level, cell, p.getUUID());
        return true;
    }

    // ---- Show and feed ----

    /** A food held up to the glass: the nearest Dim looks at it, or whoever is nearest if none can get there. Nothing is used up. */
    private static void offer(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        Resident r = nearest(Roost.of(level.getServer()).household(n.owner), n, cell);
        if (r == null) {
            Arrivals.notices(level, n, cell, true);
            return;
        }
        r.body.lookAtPlayer();
        r.body.act(Dim.HEAD_TILT, 0);
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + HOLD_TICKS + 4);
    }

    private static boolean feed(ServerPlayer p, ServerLevel level, Roost roost, Nook n, BlockPos cell, Vec3 hit, ItemStack stack) {
        Resident r = nearest(roost.household(n.owner), n, cell);
        // With nobody it could come to, whoever is nearest in the window has it.
        if (r == null) r = nearest(roost.household(n.owner), n, cell, n.cells());
        int colour = food(stack);
        if (r == null || colour < 0) return false;
        eats(p, level, r, stack);
        n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + 24);
        fx(level, DimNet.Fx.STREAM, n.shape(), cell, hit, colour, r.body.getId());
        sound(level, n.pane(cell), DimSounds.FEED.get(), 1.2f);
        Drinking.answered(level, n, r.at, Drinking.MOST, p.getUUID());
        return true;
    }

    /** One of what a player holds goes into a Dim. */
    static void eats(ServerPlayer p, ServerLevel level, Resident r, ItemStack stack) {
        r.fedAt = level.getGameTime();
        r.belly(food(stack));
        Sparks.fed(r, stack);
        stack.consume(1, p);
        Roost.of(level.getServer()).setDirty();
        r.body.bright(Nooks.FED);
        r.body.act(Dim.DRINK, 0);
    }

    /** Heard among the friendly creatures' sounds, so that the game's own slider for those turns the garden down too. */
    static void sound(ServerLevel level, BlockPos at, SoundEvent s, float pitch) {
        level.playSound(null, at, s, SoundSource.NEUTRAL, 0.6f, pitch);
    }
}
