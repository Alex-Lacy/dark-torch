package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.block.DarkLanternBlock;
import darktorch.block.DarkSource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Your Dim in a dark lantern (the Dark Room spec, sections 10 and 12). Its household says it is out; the lantern only
 * carries a mark. So it can't be lost: with no marked lantern on its owner it is simply home again. By a fire it sits
 * outside, and hung in a friend's nook it is their guest.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class Lantern {
    private Lantern() {}

    private static final String MARK = "garden_dim_owner";
    private static final int LOOK_EVERY = 10, FIRE_EVERY = 20, HOPS_IN = 16;
    /** It comes out within the first distance of a fire, and goes back in beyond the second, in blocks. */
    private static final int FIRE = 6, FIRE_LEFT = 11;
    /** Where the edge of the light is, from the fire. */
    private static final double EDGE = 4;
    /** A guest goes home once its owner is this far away. */
    private static final double GUEST_LEAVES = 48;
    private static final double FEEDS_FROM = 5;

    // ---- The mark on the lantern ----

    static boolean isLantern(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock() instanceof DarkLanternBlock;
    }

    /** Whether this is the lantern a player's Dim is in. */
    static boolean marked(ItemStack s, UUID owner) {
        return isLantern(s) && owner.toString().equals(s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(MARK, ""));
    }

    static void mark(ItemStack s, @Nullable UUID owner) {
        CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (owner == null) t.remove(MARK);
        else t.putString(MARK, owner.toString());
        if (t.isEmpty()) s.remove(DataComponents.CUSTOM_DATA);
        else s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    /** The marked lantern on a player, in the slots, on the cursor or in the other hand, or null. */
    private static @Nullable ItemStack on(ServerPlayer p) {
        if (marked(p.containerMenu.getCarried(), p.getUUID())) return p.containerMenu.getCarried();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (marked(p.getInventory().getItem(i), p.getUUID())) return p.getInventory().getItem(i);
        return null;
    }

    // ---- In and out at the glass ----

    /** A dark lantern held to your own Dim's pane: it hops in. False if it can't. */
    static boolean enters(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell, ItemStack stack) {
        Household h = Roost.of(level.getServer()).household(p.getUUID());
        Resident r = h.travels();
        if (!isLantern(stack) || !p.getUUID().equals(n.owner) || r == null || r.nook != n || !cell.equals(r.at) || r.body() == null || r.body.is(Dim.OUTLINE) || r.body.hopping() || n.held) return false;
        ItemStack one = stack.split(1), rest = stack.copy();
        mark(one, p.getUUID());
        p.setItemInHand(InteractionHand.MAIN_HAND, one);
        if (!rest.isEmpty() && !p.getInventory().add(rest)) p.drop(rest, false, net.minecraft.util.Prediction.SERVER_ONLY);
        Dim d = r.body;
        Bond.answered(level, h, p.getUUID(), Bond.RIDE);
        out(r, Resident.Out.CARRIED);
        hopsIn(level, d);
        Roost.of(level.getServer()).setDirty();
        send(p, r);
        return true;
    }

    private static void hopsIn(ServerLevel level, Dim d) {
        d.act(Dim.LANTERN, 0);
        Nooks.later(level, HOPS_IN, d::discard);
    }

    /** Takes it out of any nook, its body left to whoever called this. */
    private static void out(Resident r, Resident.Out where) {
        if (r.nook != null) r.nook.guests.remove(r);
        r.out = where;
        r.guestOf = null;
        r.nook = null;
        r.home = r.at = r.lantern = r.fire = null;
        r.body = null;
    }

    /** The marked lantern held to a pane of its owner's own nook: it hops out there, or as near as there is room. False if this isn't that. */
    static boolean leaves(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell, ItemStack stack) {
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(p.getUUID());
        Resident r = h.travels();
        if (r == null || r.out != Resident.Out.CARRIED || !p.getUUID().equals(n.owner) || !marked(stack, p.getUUID()) || !n.live() || n.held) return false;
        BlockPos to = n.open().contains(cell) && !n.kept(cell) && Nooks.isAt(h, n, cell) == null ? cell : Arrivals.free(n, h, cell);
        mark(stack, null);
        comesHome(level, roost, h, r);
        if (to != null) {
            Nooks.moveIn(r, n, to);
            Nooks.show(level, r).act(Dim.LANTERN, 1);
            r.awayUntil = level.getGameTime() + Nooks.CALLED_TICKS;
        }
        Nooks.seat(level, roost, h);
        send(p, null);
        return true;
    }

    /** It is no longer out. Whoever calls this seats it. */
    private static void comesHome(ServerLevel level, Roost roost, Household h, Resident r) {
        Dim d = r.body();
        out(r, Resident.Out.HOME);
        if (d != null) hopsIn(level, d);
        roost.setDirty();
    }

    // ---- A guest ----

    /** A friend's lantern has been hung in a cell with their Dim inside: it steps out as a guest. */
    static void hung(ServerPlayer p, ServerLevel level, Nook n, BlockPos lantern) {
        Roost roost = Roost.of(level.getServer());
        Household host = roost.household(n.owner), h = roost.household(p.getUUID());
        Resident r = h.travels();
        if (r == null || r.out != Resident.Out.CARRIED) return;
        Dim outside = r.body();
        if (outside != null) hopsIn(level, outside);
        // The nook is only looked at again in half a second, but this cell isn't open any more.
        n.open = n.open.stream().filter(c -> !c.equals(lantern)).toList();
        BlockPos cell = Arrivals.free(n, host, lantern);
        send(p, null);
        if (cell == null || !n.live()) {
            // No room for it: it is home before the lantern has stopped swinging.
            comesHome(level, roost, h, r);
            Nooks.seat(level, roost, h);
            return;
        }
        out(r, Resident.Out.GUEST);
        Nooks.moveIn(r, n, cell);
        r.lantern = lantern;
        r.guestOf = h;
        n.guests.add(r);
        // It has been let into the house, so it knows whose house it is.
        h.visitors.put(n.owner, Household.TAPS_TO_KNOW);
        roost.setDirty();
        Company.tell(level, n, host);
        Nooks.opensEyes(level, Nooks.show(level, r), Arrivals.EYES_TICKS);
    }

    /** Its owner takes the lantern out again: their Dim comes with it. */
    static void takenDown(ServerPlayer p, ServerLevel level, BlockPos cell, ItemStack lantern) {
        Roost roost = Roost.of(level.getServer());
        Resident r = roost.household(p.getUUID()).travels();
        if (r == null || r.out != Resident.Out.GUEST || !cell.equals(r.lantern) || r.nook == null || r.nook.level != level.dimension()) return;
        Dim d = r.body();
        out(r, Resident.Out.CARRIED);
        if (d != null) hopsIn(level, d);
        mark(lantern, p.getUUID());
        roost.setDirty();
        send(p, r);
    }

    private static boolean stays(ServerPlayer p, Roost roost, Resident r) {
        Nook n = r.nook;
        if (n == null || !roost.nooks.contains(n) || !n.live() || n.level != p.level().dimension() || n.distance(p.position()) > GUEST_LEAVES) return false;
        return n.open().contains(r.at) && p.level().getBlockState(r.lantern).getBlock() instanceof DarkLanternBlock;
    }

    // ---- While it is out ----

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        if (now % LOOK_EVERY != 0) return;
        for (ServerPlayer p : List.copyOf(event.getServer().getPlayerList().getPlayers())) tick(p, now % FIRE_EVERY == 0);
    }

    static void tick(ServerPlayer p, boolean fires) {
        ServerLevel level = p.level();
        Roost roost = Roost.of(level.getServer());
        Household h = roost.known(p.getUUID());
        Resident r = h == null ? null : h.travels();
        if (r == null) {
            send(p, null);
            return;
        }
        if (r.out == Resident.Out.HOME) {
            // A lantern it was lost with, found again: only a lantern now.
            ItemStack old = on(p);
            if (old != null) mark(old, null);
            send(p, null);
            return;
        }
        if (r.out == Resident.Out.GUEST) {
            if (!stays(p, roost, r)) goesHome(level, roost, h, r);
            return;
        }
        if (on(p) == null) {
            goesHome(level, roost, h, r);
            send(p, null);
            return;
        }
        boolean keter = keter(level, p.blockPosition());
        send(p, keter ? null : r);
        if (fires) sits(p, level, h, r, keter);
    }

    private static void goesHome(ServerLevel level, Roost roost, Household h, Resident r) {
        comesHome(level, roost, h, r);
        Nooks.seat(level, roost, h);
    }

    @SubscribeEvent
    static void leaves(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        SENT.remove(p.getUUID());
        PRESSES.remove(p.getUUID());
        Roost roost = Roost.of(p.level().getServer());
        Household h = roost.known(p.getUUID());
        Resident r = h == null ? null : h.travels();
        if (r == null) return;
        if (r.out == Resident.Out.GUEST) goesHome(p.level(), roost, h, r);
        else if (r.out == Resident.Out.CARRIED && r.body() != null) r.body.discard();
    }

    /** Whether a place is on Keter, where nobody may be. */
    static boolean keter(Level level, BlockPos pos) {
        return level.dimension() == Abyss.LEVEL && Slabs.slabAt(pos.getX(), pos.getZ()) == AbyssMap.KETER;
    }

    // ---- By a fire ----

    /** By a campfire or a camp lamp it sits at the edge of the light; away from one it is in its lantern. */
    private static void sits(ServerPlayer p, ServerLevel level, Household h, Resident r, boolean keter) {
        Dim d = r.body();
        BlockPos fire = r.fire;
        if (d != null) {
            if (d.level() == level && !keter && fire != null && burns(level, fire) && fire.closerToCenterThan(p.position(), FIRE_LEFT)) {
                Company.tell(level, d.position(), h);
                if (level.getRandom().nextInt(8) == 0 && d.now() - d.actTick() > 60) {
                    d.lookAt(fire);
                    d.act(Dim.SIGNATURE, 0);
                }
                return;
            }
            r.body = null;
            r.fire = null;
            hopsIn(level, d);
            return;
        }
        if (keter || (fire = fire(level, p.blockPosition())) == null) return;
        BlockPos spot = edge(level, fire, p);
        if (spot == null) return;
        r.fire = fire;
        r.body = loose(level, spot, toward(spot, p.position()));
        r.dress(r.body);
        r.body.owner(h.owner);
        r.body.set(Dim.LOOSE, true);
        r.body.lookAt(fire);
        Company.tell(level, p.position(), h);
        level.addFreshEntity(r.body);
        r.body.act(Dim.LANTERN, 1);
        Firsts.first(h, r, Firsts.RIDE);
        Growing.refresh(h);
        Roost.of(level.getServer()).setDirty();
    }

    /** A body that is behind no glass. */
    static Dim loose(ServerLevel level, BlockPos at, Direction front) {
        Dim d = new Dim(DimGarden.DIM.get(), level);
        d.front(front);
        d.seat(at);
        d.set(Dim.LOOSE, true);
        return d;
    }

    static Direction toward(BlockPos from, Vec3 to) {
        double x = to.x - from.getX() - 0.5, z = to.z - from.getZ() - 0.5;
        return Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static boolean burns(ServerLevel level, BlockPos at) {
        BlockState s = level.getBlockState(at);
        if (s.getBlock() instanceof CampfireBlock && !(s.getBlock() instanceof DarkSource)) return s.getValue(CampfireBlock.LIT);
        return level.dimension() == Abyss.LEVEL && at.equals(lamp(level, at, 2));
    }

    private static @Nullable BlockPos fire(ServerLevel level, BlockPos near) {
        BlockPos best = level.dimension() == Abyss.LEVEL ? lamp(level, near, FIRE) : null;
        for (BlockPos q : BlockPos.betweenClosed(near.offset(-FIRE, -3, -FIRE), near.offset(FIRE, 3, FIRE)))
            if (level.isLoaded(q) && level.getBlockState(q).getBlock() instanceof CampfireBlock && burns(level, q) && (best == null || q.distSqr(near) < best.distSqr(near))) best = q.immutable();
        return best;
    }

    /** The Abyss's camp lamp near a place, or null. */
    private static @Nullable BlockPos lamp(ServerLevel level, BlockPos near, double within) {
        long vx = Slabs.virtualX(near.getX()), vz = Slabs.virtualZ(near.getZ());
        Vec3 at = AbyssLight.lamp(AbyssLight.map(level), Slabs.slabAt(near.getX(), near.getZ()), vx + 0.5, near.getY() + 0.5, vz + 0.5, within);
        return at == null ? null : near.offset((int) (Math.floor(at.x) - vx), (int) Math.floor(at.y) - near.getY(), (int) (Math.floor(at.z) - vz));
    }

    /** Somewhere to sit at the edge of a fire's light, near its owner but not under their feet. */
    static @Nullable BlockPos edge(ServerLevel level, BlockPos fire, Player p) {
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(fire.offset(-5, -2, -5), fire.offset(5, 2, 5))) {
            double out = Math.sqrt(q.distSqr(fire)), to = Math.sqrt(q.distToCenterSqr(p.position()));
            if (out < 2.5 || to < 1.5 || to > 9 || !stands(level, q)) continue;
            double cost = Math.abs(out - EDGE) * 2 + to;
            if (cost < least) {
                least = cost;
                best = q.immutable();
            }
        }
        return best;
    }

    /** Whether a Dim can sit in a place outside: air, on a floor. */
    static boolean stands(ServerLevel level, BlockPos q) {
        return level.isLoaded(q) && level.getBlockState(q).isAir() && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP);
    }

    // ---- Feeding it there ----

    private static final class Press {
        long began, last = Long.MIN_VALUE / 2;
        boolean fed;
    }

    private static final Map<UUID, Press> PRESSES = new HashMap<>();

    /** The player's own Dim outside, if they are looking at it with one of the Abyss's things in hand. */
    private static @Nullable Dim aimed(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || Sparks.floor(p.getMainHandItem()) < 0) return null;
        Vec3 eye = p.getEyePosition(), far = eye.add(p.getLookAngle().scale(FEEDS_FROM));
        for (Dim d : p.level().getEntitiesOfClass(Dim.class, p.getBoundingBox().inflate(FEEDS_FROM), d -> d.is(Dim.LOOSE) && p.getUUID().equals(d.owner())))
            if (d.getBoundingBox().inflate(0.2).clip(eye, far).isPresent()) return d;
        return null;
    }

    @SubscribeEvent
    static void onItem(PlayerInteractEvent.RightClickItem event) {
        Dim d = aimed(event.getEntity(), event.getHand());
        if (d == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (event.getEntity() instanceof ServerPlayer p) holds(p, d);
    }

    @SubscribeEvent
    static void onBlock(PlayerInteractEvent.RightClickBlock event) {
        Dim d = aimed(event.getEntity(), event.getHand());
        if (d == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (event.getEntity() instanceof ServerPlayer p) holds(p, d);
    }

    /** As at the glass: a click shows it the thing, and holding on feeds one. */
    static void holds(ServerPlayer p, Dim d) {
        Household h = Roost.of(p.level().getServer()).household(p.getUUID());
        Resident r = h.travels();
        if (r == null || r.body() != d) return;
        Press press = PRESSES.computeIfAbsent(p.getUUID(), k -> new Press());
        long now = p.level().getGameTime();
        boolean held = now - press.last <= Hands.HOLD_GAP;
        press.last = now;
        if (!held) {
            press.began = now;
            press.fed = false;
            d.lookAtPlayer();
            d.act(Dim.HEAD_TILT, 0);
        } else if (!press.fed && now - press.began >= Hands.HOLD_TICKS) {
            press.fed = true;
            Hands.eats(p, p.level(), r, p.getMainHandItem());
        }
    }

    // ---- What its owner's client draws in the lantern ----

    /** The carried Dim as kind, stage, belly and sparks, or empty when there is none to be seen. */
    record Carried(List<Integer> dim) implements CustomPacketPayload {
        static final Type<Carried> TYPE = new Type<>(DarkTorchMod.id("garden_dim_carried"));
        static final StreamCodec<RegistryFriendlyByteBuf, Carried> CODEC = StreamCodec.composite(ByteBufCodecs.INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(4)), Carried::dim, Carried::new);

        @Override
        public Type<Carried> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Carried.TYPE, Carried.CODEC, (m, c) -> DimNet.carried = m.dim.size() < 4 ? null : m.dim.stream().mapToInt(i -> i).toArray());
    }

    private static final Map<UUID, int[]> SENT = new HashMap<>();

    static int @Nullable [] sent(UUID player) {
        return SENT.get(player);
    }

    private static void send(ServerPlayer p, @Nullable Resident r) {
        int[] now = r == null ? null : new int[] {r.kind.ordinal(), r.stage(), r.belly, r.sparks};
        if (Arrays.equals(now, SENT.get(p.getUUID()))) return;
        if (now == null) SENT.remove(p.getUUID());
        else SENT.put(p.getUUID(), now);
        if (p.connection.hasChannel(Carried.TYPE)) PacketDistributor.sendToPlayer(p, new Carried(now == null ? List.of() : Arrays.stream(now).boxed().toList()));
    }

    /** A client keeps nothing from the world it was in before; if its Dim is with it, it hears so within half a second. */
    @SubscribeEvent
    static void joins(PlayerEvent.PlayerLoggedInEvent event) {
        SENT.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer p && p.connection.hasChannel(Carried.TYPE)) PacketDistributor.sendToPlayer(p, new Carried(List.of()));
    }

    @SubscribeEvent
    static void onStopped(ServerStoppedEvent event) {
        SENT.clear();
        PRESSES.clear();
    }
}
