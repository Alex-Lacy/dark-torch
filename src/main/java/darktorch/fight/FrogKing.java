package darktorch.fight;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Frog King (chesed-fights.md section 2). He's a host until somebody strikes him. Then he takes what they strike him with, and pays for it
 * with a frog, and a frog thrown to him buys it back. Struck enough he splits, and after that every blow makes one frog more.
 */
public class FrogKing extends Fight<FrogKing.Act> {
    public enum Act { HOSTS, SITS, TONGUE, STUCK, FLYCATCH, CROAK, PLUNGE, SULKS, BURSTS, TAKES, HOME, CHANGES, LEAPS, HOPS, GULPS, ENDS }

    private enum Move { TONGUE, CROAK, PLUNGE, LEAPS, HOPS, GULPS }

    public static final int LICK = 19, LOCKS = 10, STICKS = 30, SWELLS = 30, CROAKS = 88, SINKS = 30, SULK = 80, BURST = 30, COMES = 22, TAKE = 40, CHANGE = 40, LEAP = 24, OFF = 9, HOP = 16, GULP = 20, END = 80;
    public static final double REACH = 14, DEEP = 1.5;
    private static final float SMALL = 0.67f;
    /** What a frog on the ground is doing. */
    static final int SITS = 0, HUNTS = 1, FALLS = 2;

    private final List<Prop> frogs = new ArrayList<>();
    private final Map<UUID, Integer> hid = new HashMap<>(), wet = new HashMap<>(), last = new HashMap<>(), greeted = new HashMap<>();
    private final Map<UUID, int[]> sneaks = new HashMap<>();
    private final Vec3[] row = {Vec3.ZERO, Vec3.ZERO, Vec3.ZERO};
    private Move was = Move.CROAK, before = Move.CROAK;
    private Vec3 aim = Vec3.ZERO, from = Vec3.ZERO;
    private @Nullable UUID on;
    private int rest, poolRest, tradeRest, traded = -1000, struckAt = -1000, slot = -1;
    private boolean sulk;

    public FrogKing(EntityType<? extends FrogKing> type, Level level) {
        super(type, level, "frog_king", Act.class, BossEvent.BossBarColor.GREEN);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected String song() {
        return "frog_king";
    }

    @Override
    protected int music() {
        return act() == Act.HOSTS || act() == Act.ENDS ? darktorch.music.MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0x9CD070;
    }

    @Override
    protected double burst() {
        return number("burst", 0.06);
    }

    /** Whether he still has a claim on what he took from somebody. */
    static boolean holds(ServerPlayer p) {
        for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof FrogKing k && !k.isRemoved() && k.isAlive() && k.level() == p.level() && k.act() != Act.HOSTS && k.joined(p)) return true;
        return false;
    }

    // ---- The pool ----

    private static final class Pool {
        static final Arena ALL = digs();
    }

    private static Block of(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name));
    }

    static Vec3 pad(int k) {
        double a = Math.toRadians(k * 72 + 90);
        return new Vec3(Math.cos(a) * 7, 0, Math.sin(a) * 7);
    }

    private static Arena digs() {
        Arena a = new Arena();
        Block moss = AbyssBlocks.DEW_MOSS.get(), loam = of("dark_loam");
        for (int x = -17; x <= 17; x++) for (int z = -17; z <= 17; z++) {
            double r = Math.hypot(x, z) + 0.7 * Math.sin(Math.atan2(z, x) * 5) * (Math.hypot(x, z) > 8 ? 1 : 0);
            if (r > 16.4) continue;
            int h = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 100);
            boolean pad = false;
            for (int k = 0; k < 5; k++) pad |= pad(k).subtract(x, 0, z).length() < 1.8;
            for (int y = -4; y <= -1; y++) {
                boolean water = r < 10 && y > -4 && !(r > 8.8 && y < -2);
                a.set(x, y, z, !water || pad && y == -1 ? (y == -1 ? moss : loam) : darktorch.DarkFluids.DARK_WATER_BLOCK.get());
            }
            for (int y = 0; y <= 8; y++) a.set(x, y, z, Blocks.AIR);
            if (r < 9.6 && !pad && r > 5 && h < 14) a.set(x, 0, z, AbyssBlocks.BLUE_LOTUS.get());
            if (r > 11 && h < 12) a.set(x, 0, z, AbyssBlocks.DEW_MOSS_CARPET.get());
        }
        a.set(0, -3, 0, AbyssBlocks.LOTUS_HEART.get());
        return a;
    }

    @Override
    public Arena arena() {
        return Pool.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        return off.horizontalDistance() < 16.5 && off.y > -5 && off.y < 6;
    }

    private Vec3 within(Vec3 at, double out) {
        Vec3 off = at.subtract(home).multiply(1, 0, 1);
        return home.add(off.length() > out ? off.normalize().scale(out) : off);
    }

    /** In the pool he sits low, and on the bank he sits on it. */
    private double low(Vec3 at) {
        double r = at.subtract(home).horizontalDistance();
        return home.y - (form() == 0 ? DEEP : 1) * Math.clamp((11 - r) / 3, 0, 1);
    }

    private void sits(Vec3 at) {
        setPos(at.x, low(at), at.z);
    }

    // ---- Before anybody strikes him ----

    @Override
    public void begins(ServerLevel level) {
        starts();
    }

    private void starts() {
        if (act() != Act.HOSTS) return;
        rest = 30;
        act(Act.SITS);
        sound(SoundEvents.FROG_LONG_JUMP, 3, 0.3f);
    }

    private void hosts(ServerLevel level) {
        if (tickCount % 90 == 0) sound(SoundEvents.FROG_AMBIENT, 2.4f, 0.4f);
        for (ServerPlayer p : level.players()) {
            Vec3 off = p.position().subtract(home);
            if (!Blows.fair(p) || off.horizontalDistance() > 10 || off.y > 14 || off.y < -5) continue;
            if (p.isFallFlying() || p.getAbilities().flying) {
                join(p);
                starts();
                return;
            }
            int n = p.isInWater() ? wet.merge(p.getUUID(), 1, Integer::sum) : 0;
            if (n == 0) wet.remove(p.getUUID());
            if (n < 20) continue;
            wet.remove(p.getUUID());
            Vec3 to = within(home.add(off.normalize().scale(20)), 12.5);
            p.teleportTo(to.x, home.y + 0.1, to.z);
            p.resetFallDistance();
            sound(SoundEvents.FROG_TONGUE, 2, 0.5f);
            if (tickCount < greeted.getOrDefault(p.getUUID(), 0)) continue;
            greeted.put(p.getUUID(), tickCount + 1200);
            coin(p);
            p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.host"));
        }
        if (tickCount % 10 == 0) for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, new AABB(home, home).inflate(10, 4, 10), Entity::isInWater)) {
            Vec3 way = i.position().subtract(home).multiply(1, 0, 1).normalize();
            i.setPos(home.add(way.scale(12)).add(0, 0.3, 0));
            i.setDeltaMovement(way.scale(0.1));
        }
    }

    @Override
    protected void alone(ServerLevel level) {
        super.alone(level);
        big(1);
        sits(home);
        for (Prop f : frogs) f.discard();
        frogs.clear();
        hid.clear();
        sulk = false;
        rest = 0;
    }

    private void big(double to) {
        var is = getAttribute(Attributes.SCALE);
        if (is != null) is.setBaseValue(to);
        refreshDimensions();
    }

    // ---- Frogs ----

    private static void coin(ServerPlayer p) {
        ItemStack one = new ItemStack(FightMobs.POOL_FROG.get());
        if (!p.getInventory().add(one)) p.drop(one, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    private Prop frog(ServerLevel level, Vec3 at, int state) {
        Prop f = Prop.put(level, this, "frog", at, random.nextInt(360), 0.8, 0.7).state(state);
        f.until = tickCount + (state == HUNTS ? 400 : 300);
        frogs.add(f);
        return f;
    }

    private void frogs(ServerLevel level) {
        for (Iterator<Prop> i = frogs.iterator(); i.hasNext(); ) {
            Prop f = i.next();
            if (f.isRemoved() || !f.flying() && tickCount > f.until) {
                f.discard();
                i.remove();
                continue;
            }
            if (f.state() != HUNTS || f.flying()) continue;
            ServerPlayer near = null;
            for (ServerPlayer p : fighters(level)) if (near == null || p.distanceToSqr(f) < near.distanceToSqr(f)) near = p;
            if (near == null) continue;
            if (near.distanceTo(f) < 1.3) {
                if (hid.putIfAbsent(near.getUUID(), tickCount) != null) continue;
                level.playSound(null, near.blockPosition(), SoundEvents.FROG_STEP, SoundSource.HOSTILE, 1.4f, 1.5f);
                near.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.hid"));
                f.discard();
                i.remove();
                continue;
            }
            if (--f.count > 0) continue;
            f.count = 9 + random.nextInt(6);
            Vec3 way = near.position().subtract(f.position()).multiply(1, 0, 1);
            Vec3 to = f.position().add(way.normalize().scale(Math.min(2.3, way.length())));
            f.setYRot(Zone.yaw(way));
            f.fly(new Vec3(to.x, home.y, to.z), 9, 0.9);
            level.playSound(null, f.blockPosition(), SoundEvents.FROG_STEP, SoundSource.HOSTILE, 0.6f, 1.2f);
        }
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what.state() != FALLS) return;
        what.state(SITS);
        level.sendParticles(ParticleTypes.SPLASH, what.getX(), what.getY() + 0.1, what.getZ(), 8, 0.3, 0.1, 0.3, 0);
        level.playSound(null, what.blockPosition(), SoundEvents.FROG_STEP, SoundSource.HOSTILE, 0.8f, 0.9f);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        // Somebody who only came to watch has nothing to buy.
        if (!what.kind().equals("frog") || what.state() == FALLS || !Blows.fair(by) || !joined(by)) return false;
        frogs.remove(what);
        what.discard();
        coin(by);
        level.playSound(null, by.blockPosition(), SoundEvents.FROG_AMBIENT, SoundSource.PLAYERS, 1, 1.5f);
        return true;
    }

    static void register(IEventBus bus) {
        FrogDebts.listen(bus);
        bus.addListener((PlayerInteractEvent.RightClickItem e) -> {
            if (e.getEntity() instanceof ServerPlayer p && jumps(p)) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.FAIL);
                p.inventoryMenu.sendAllDataToRemote();
            }
        });
        bus.addListener((AttackEntityEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && jumps(p)) e.setCanceled(true);
        });
    }

    /** Whatever somebody uses next comes up a frog. Nothing's lost but the one go. */
    private static boolean jumps(ServerPlayer p) {
        for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof FrogKing k && !k.isRemoved() && k.level() == p.level() && k.hid.remove(p.getUUID()) != null) {
            ServerLevel level = (ServerLevel) p.level();
            Prop out = k.frog(level, p.getEyePosition().add(p.getLookAngle().scale(0.6)).add(0, -0.4, 0), FALLS);
            Vec3 to = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
            out.fly(new Vec3(to.x, k.home.y, to.z), 10, 0.8);
            level.playSound(null, p.blockPosition(), SoundEvents.FROG_HURT, SoundSource.PLAYERS, 1, 1.4f);
            p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.jumps"));
            return true;
        }
        return false;
    }

    /** Down and up three times in two seconds shakes them all out. */
    private void sneaks(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || p.position().distanceTo(home) > leash()) continue;
            int[] n = sneaks.computeIfAbsent(p.getUUID(), u -> new int[3]);
            boolean down = p.isShiftKeyDown();
            if (down && n[0] == 0) {
                if (tickCount - n[2] > 40) n[1] = 0;
                if (n[1]++ == 0) n[2] = tickCount;
                if (n[1] >= 3) {
                    n[1] = 0;
                    shaken(level, p);
                }
            }
            n[0] = down ? 1 : 0;
        }
    }

    private void shaken(ServerLevel level, ServerPlayer p) {
        int had = FrogDebts.shakes(p);
        if (hid.remove(p.getUUID()) != null) had++;
        if (had == 0) return;
        for (int k = 0; k < Math.min(had, 6); k++) {
            double g = random.nextDouble() * Math.PI * 2;
            Prop f = frog(level, p.position().add(0, 1, 0), FALLS);
            f.fly(new Vec3(p.getX() + Math.cos(g) * 1.8, home.y, p.getZ() + Math.sin(g) * 1.8), 10, 0.8);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.FROG_DEATH, SoundSource.PLAYERS, 1, 1.3f);
        // His present, thrown on the ground.
        if (act() == Act.HOSTS) {
            join(p);
            starts();
        }
    }

    // ---- Trading ----

    private void trades() {
        if (tickCount - traded < ticks("sulks", 400) && form() == 0) sulk = true;
        traded = tickCount;
        poolRest = ticks("pool_rest", 120);
    }

    /** A frog thrown to him. */
    private void buys(ServerLevel level) {
        if (tradeRest > 0 || act() != Act.SITS && act() != Act.STUCK && act() != Act.CROAK) return;
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(0.9), i -> i.getItem().is(FightMobs.POOL_FROG.get()) && i.getAge() > 2)) {
            if (!(i.getOwner() instanceof ServerPlayer p) || !joined(p)) continue;
            if (FrogDebts.owed(p).isEmpty()) {
                // He has nothing of theirs, and sets it down again.
                Vec3 way = p.position().subtract(position()).multiply(1, 0, 1).normalize();
                i.setPos(position().add(way.scale(getBbWidth() / 2 + 1.4)).add(0, 2, 0));
                i.setDeltaMovement(way.x * 0.3, 0.25, way.z * 0.3);
                tradeRest = 20;
                return;
            }
            i.getItem().shrink(1);
            if (i.getItem().isEmpty()) i.discard();
            ItemStack back = FrogDebts.back(p);
            p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.bought", back.getHoverName()));
            face(p.position(), 360);
            trades();
            tradeRest = ticks("trade_rest", 100);
            sound(SoundEvents.FROG_EAT, 2.4f, 0.5f);
            act(Act.TAKES);
            return;
        }
    }

    /** What he'd take from somebody: a shield that's up, or whatever they last struck him with, or what's in their hand. */
    private int wants(ServerPlayer p) {
        if (FrogDebts.owed(p).size() >= 2) return -1;
        var all = p.getInventory();
        if (p.isBlocking()) return p.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND ? net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND : all.getSelectedSlot();
        int k = last.getOrDefault(p.getUUID(), all.getSelectedSlot());
        if (!takes(all.getItem(k))) k = all.getSelectedSlot();
        return takes(all.getItem(k)) ? k : -1;
    }

    private static boolean takes(ItemStack s) {
        return !s.isEmpty() && !s.is(FightMobs.POOL_FROG.get());
    }

    // ---- What he takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0.003f;
    }

    private boolean under() {
        return act() == Act.SULKS || act() == Act.BURSTS && since < COMES || act() == Act.PLUNGE && since > 16;
    }

    public boolean gone() {
        return act() == Act.BURSTS && since < COMES;
    }

    @Override
    protected double counts(DamageSource source) {
        if (under() || act() == Act.CHANGES || act() == Act.ENDS) return 0;
        // His throat's as big as he is, and there's nothing between it and a blow.
        return act() == Act.CROAK && since > 18 ? 1.5 : 1;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof ServerPlayer p && Blows.fair(p)) {
            if (act() == Act.HOSTS) {
                join(p);
                starts();
            }
            int k = p.getInventory().getSelectedSlot();
            if (takes(p.getInventory().getItem(k))) last.put(p.getUUID(), k);
            struckAt = tickCount;
        }
        boolean took = super.hurtServer(level, source, amount);
        if (took && form() == 1 && act() != Act.ENDS) {
            long hunting = frogs.stream().filter(f -> f.state() == HUNTS).count();
            if (hunting < 4L * Math.max(1, fighters(level).size())) {
                double g = random.nextDouble() * Math.PI * 2;
                Prop f = frog(level, position().add(0, getBbHeight() * 0.7, 0), HUNTS);
                f.fly(new Vec3(getX() + Math.cos(g) * 5, home.y, getZ() + Math.sin(g) * 5), 14, 2);
                sound(SoundEvents.SLIME_SQUISH, 1.4f, 0.8f);
            }
        }
        return took;
    }

    @Override
    public boolean isPickable() {
        return !gone() && super.isPickable();
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        frogs(level);
        sneaks(level);
        if (act() == Act.HOSTS) {
            sits(home);
            hosts(level);
            return;
        }
        // The pool heals him as it does anybody, but not for a while after a trade.
        if (--poolRest > 0) removeEffect(MobEffects.REGENERATION);
        rest--;
        tradeRest--;
        buys(level);
        boolean sits = act() == Act.SITS || act() == Act.STUCK || act() == Act.TAKES || act() == Act.CROAK;
        if (sits && form() == 0 && left() <= 0.502f) act(Act.CHANGES);
        if (form() == 1 && left() <= 0.0045f && act() != Act.ENDS && act() != Act.LEAPS && act() != Act.HOPS && !under()) act(Act.ENDS);
        ServerPlayer foe = foe(level);
        switch (act()) {
            case SITS -> watches(level, foe);
            case TONGUE -> tongue(level);
            case STUCK -> {
                if (since >= STICKS) sit(20);
            }
            case FLYCATCH -> catches(level);
            case CROAK -> croaks(level);
            case PLUNGE -> {
                if (since == 4) sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.5f);
                if (since >= SINKS) act(Act.BURSTS);
            }
            case SULKS -> {
                sulk = false;
                if (since >= SULK) act(Act.BURSTS);
            }
            case BURSTS -> bursts(level, foe);
            case TAKES -> {
                if (since >= TAKE) sit(14);
            }
            case HOME -> leap(level, false);
            case CHANGES -> changes(level);
            case LEAPS -> leap(level, true);
            case HOPS -> hops(level);
            case GULPS -> gulps(level);
            case ENDS -> ends(level);
            default -> {}
        }
    }

    private void sit(int after) {
        rest = after;
        act(Act.SITS);
    }

    private void watches(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 0) return;
        if (sulk) {
            act(Act.SULKS);
            return;
        }
        if (foe == null) return;
        // Struck behind, he comes round in one hop.
        Vec3 to = foe.position().subtract(position()).multiply(1, 0, 1).normalize();
        face(foe.position(), to.dot(way()) < -0.2 ? 24 : 6);
        if (form() == 0 && position().subtract(home).horizontalDistance() > 1) {
            aim = home;
            act(Act.HOME);
            return;
        }
        if (rest > 0) return;
        for (ServerPlayer p : fighters(level)) if (aloft(p) && up(p) > 16 && p.distanceTo(this) < 20) {
            on = p.getUUID();
            act(Act.FLYCATCH);
            return;
        }
        ServerPlayer wants = null;
        int best = -1;
        for (ServerPlayer p : fighters(level)) {
            int k = wants(p), much = (p.isBlocking() ? 3 : 0) + (eats(p) && p.distanceTo(this) < 8 ? 3 : 0) + (p.getUUID().equals(lastStruckBy) ? 2 : 0);
            if (k >= 0 && p.distanceTo(this) < REACH && much > best) {
                best = much;
                wants = p;
            }
        }
        double d = foe.distanceTo(this);
        boolean poor = fighters(level).stream().noneMatch(p -> p.getInventory().contains(s -> s.is(FightMobs.POOL_FROG.get())));
        boolean owes = fighters(level).stream().anyMatch(p -> FrogDebts.owed(p).size() >= 2);
        var c = new darktorch.boss.Routines.Choice<Move>();
        if (wants != null) c.add(Move.TONGUE, 2 + (tickCount - struckAt < 60 ? 2 : 0) + Math.max(0, best));
        c.add(Move.CROAK, poor ? 2.4 : 0.8);
        if (form() == 0) c.add(Move.PLUNGE, d > 14 ? 5 : 1);
        else c.add(Move.LEAPS, d > 5 ? 2.4 : 0.8).add(Move.HOPS, d > 6 ? 2 : 0.6).add(Move.GULPS, d < 7 ? owes ? 4 : 2 : 0);
        if (was == before) c.scale(was, 0);
        else c.scale(was, 0.4);
        Move next = c.pick(random, Move.CROAK);
        before = was;
        was = next;
        switch (next) {
            case TONGUE -> {
                on = wants == null ? foe.getUUID() : wants.getUUID();
                act(Act.TONGUE);
            }
            case CROAK -> act(Act.CROAK);
            case PLUNGE -> act(Act.PLUNGE);
            case LEAPS -> {
                aims(foe);
                act(Act.LEAPS);
            }
            case HOPS -> act(Act.HOPS);
            case GULPS -> act(Act.GULPS);
        }
    }

    private void aims(ServerPlayer foe) {
        Vec3 way = foe.position().subtract(position()).multiply(1, 0, 1);
        aim = within(position().add(way.length() > 10 ? way.normalize().scale(10) : way), 14);
    }

    private @Nullable ServerPlayer his(ServerLevel level) {
        return on != null && level.getPlayerByUUID(on) instanceof ServerPlayer p && Blows.fair(p) ? p : null;
    }

    // ---- His tongue ----

    private void tongue(ServerLevel level) {
        ServerPlayer p = his(level);
        if (since == 1) {
            slot = p == null ? -1 : wants(p);
            sound(SoundEvents.FROG_AMBIENT, 2, 0.6f);
            if (slot >= 0) p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.eyes", p.getInventory().getItem(slot).getHoverName()));
        }
        if (since < LOCKS && p != null) face(p.position(), 24);
        if (since == LOCKS) mark(level, Zone.lane(position(), getYRot(), REACH + 1, 1.6), LICK - LOCKS);
        if (since == LICK) {
            sound(SoundEvents.FROG_TONGUE, 3, 0.5f);
            Zone lane = Zone.lane(position(), getYRot(), REACH + 1, 1.6).tall(3, 6);
            ServerPlayer first = null;
            for (ServerPlayer q : fighters(level)) if (lane.holds(q) && (first == null || q.distanceToSqr(this) < first.distanceToSqr(this))) first = q;
            if (first == null) {
                act(Act.STUCK);
                return;
            }
            int k = wants(first);
            hit(level, first, number("tongue", 1), false);
            if (k >= 0 && first.isAlive()) {
                first.stopUsingItem();
                ItemStack had = FrogDebts.take(first, k);
                first.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.takes", had.getHoverName()));
                level.playSound(null, first.blockPosition(), SoundEvents.FROG_EAT, SoundSource.HOSTILE, 1.6f, 0.8f);
                trades();
            }
        }
        if (since >= LICK + 22) sit(ticks("rests", 30));
    }

    private void catches(ServerLevel level) {
        ServerPlayer p = his(level);
        if (since < LOCKS && p != null) face(p.position(), 30);
        if (since == LICK) {
            sound(SoundEvents.FROG_TONGUE, 3, 0.4f);
            if (p != null && aloft(p) && p.distanceTo(this) < 21) {
                hit(level, p, number("catch", 2), false);
                p.stopFallFlying();
                Vec3 to = home.subtract(p.position());
                Blows.push(p, to, Math.min(1.2, to.horizontalDistance() * 0.08), 0);
                p.setDeltaMovement(p.getDeltaMovement().x, -1.4, p.getDeltaMovement().z);
                p.resetFallDistance();
                p.syncVelocity = true;
            }
        }
        if (since >= 48) sit(ticks("rests", 30));
    }

    // ---- The rest of what he does ----

    private void croaks(ServerLevel level) {
        if (since == 8) sound(SoundEvents.FROG_AMBIENT, 3, 0.3f);
        if (since == SWELLS || since == SWELLS + 14 || since == SWELLS + 28) {
            sound(SoundEvents.FROG_LONG_JUMP, 4, 0.25f);
            Blows.ripple(level, position().add(0, 1, 0), 9, 0.3);
        }
        if (since >= SWELLS && since % 6 == 0 && since < SWELLS + 44) {
            List<ServerPlayer> all = fighters(level);
            Vec3 near = all.isEmpty() ? home : all.get(random.nextInt(all.size())).position();
            double g = random.nextDouble() * Math.PI * 2, r = 1 + random.nextDouble() * 4;
            Vec3 to = within(near.add(Math.cos(g) * r, 0, Math.sin(g) * r), 15);
            mark(level, Zone.disc(to, 0.6), 20);
            frog(level, to.add(0, 16, 0), FALLS).fly(to, 20, 0);
        }
        if (since >= CROAKS) sit(ticks("rests", 30));
    }

    private void bursts(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 1) {
            aim = foe == null ? home : within(foe.position(), 15);
            mark(level, Zone.disc(aim, 2.7), BURST);
            sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 2, 0.5f);
        }
        if (since < BURST && since % 4 == 0) level.sendParticles(ParticleTypes.SPLASH, aim.x, aim.y + 0.1, aim.z, 20, 1.4, 0.1, 1.4, 0);
        if (since == COMES) sits(aim);
        if (since == BURST) {
            strike(level, Zone.disc(aim, 2.7), number("plunge", 5), false, 0.6, 0.7);
            Blows.ripple(level, aim, 7, 0.8);
            sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3, 0.4f);
            sound(SoundEvents.FROG_LONG_JUMP, 2, 0.4f);
        }
        if (since >= BURST + 24) sit(ticks("rests", 30));
    }

    /** Up and down again somewhere else, over so many ticks. */
    private void arcs(Vec3 to, int left, int down, double high) {
        double t = Math.clamp((since - left) / (double) (down - left), 0, 1);
        Vec3 at = from.lerp(to, t);
        setPos(at.x, (1 - t) * low(from) + t * low(to) + Math.sin(Math.PI * t) * high, at.z);
    }

    private void leap(ServerLevel level, boolean hurts) {
        if (since == 1) {
            from = position();
            face(aim, 360);
            if (hurts) mark(level, Zone.disc(aim, 3), LEAP);
        }
        if (since == OFF) sound(SoundEvents.FROG_LONG_JUMP, 3, 0.4f);
        if (since > OFF && since <= LEAP) arcs(aim, OFF, LEAP, 6);
        if (since == LEAP) {
            sits(aim);
            sound(SoundEvents.SLIME_SQUISH, 3, 0.4f);
            Blows.ripple(level, aim, 6, 0.6);
            if (hurts) strike(level, Zone.disc(aim, 3), number("leap", 5), false, 0.7, 0.4);
        }
        if (since >= LEAP + 20) sit(ticks("rests", 30));
    }

    /** Three at once, all in a row, and he goes along them. */
    private void hops(ServerLevel level) {
        if (since == 1) {
            ServerPlayer foe = foe(level);
            from = position();
            Vec3 way = foe == null ? way() : foe.position().subtract(from).multiply(1, 0, 1).normalize();
            double run = foe == null ? 10 : Math.clamp(foe.position().subtract(from).horizontalDistance() + 2, 7.5, 12);
            turn(Zone.yaw(way), 360);
            for (int k = 0; k < 3; k++) {
                row[k] = within(from.add(way.scale(run * (k + 1) / 3)), 15);
                mark(level, Zone.disc(row[k], 2), HOP * (k + 1));
            }
        }
        int k = (since - 1) / HOP, t = (since - 1) % HOP + 1;
        if (k < 3) {
            Vec3 a = k == 0 ? from : row[k - 1];
            double p = t / (double) HOP;
            Vec3 at = a.lerp(row[k], p);
            setPos(at.x, (1 - p) * low(a) + p * low(row[k]) + Math.sin(Math.PI * p) * 2.4, at.z);
            if (t == HOP) {
                again();
                strike(level, Zone.disc(row[k], 2), number("hop", 2.5), false, 0.4, 0.3);
                sound(SoundEvents.SLIME_SQUISH, 2, 0.6f);
            }
        }
        if (since >= HOP * 3 + 18) sit(ticks("rests", 30));
    }

    private void gulps(ServerLevel level) {
        ServerPlayer foe = foe(level);
        if (since < LOCKS && foe != null) face(foe.position(), 24);
        Zone mouth = Zone.fan(position(), getYRot(), 6.6, 38);
        if (since == 1) sound(SoundEvents.FROG_AMBIENT, 2.4f, 0.4f);
        if (since == LOCKS) mark(level, mouth, GULP - LOCKS);
        if (since == GULP) {
            sound(SoundEvents.FROG_EAT, 3, 0.4f);
            for (ServerPlayer p : strike(level, mouth.tall(2, 4), number("gulp", 3), false, 0, 0)) Blows.push(p, way(), 1.5, 0.5);
        }
        if (since >= GULP + 24) sit(ticks("rests", 30));
    }

    /** It splits him down the back, and what climbs out is smaller. */
    private void changes(ServerLevel level) {
        if (since == 1) sound(SoundEvents.FROG_HURT, 3, 0.4f);
        if (since != 26) {
            if (since < CHANGE) return;
            ServerPlayer foe = foe(level);
            aim = foe == null ? home.add(12, 0, 0) : within(foe.position(), 14);
            if (aim.distanceTo(position()) > 13) aim = position().add(aim.subtract(position()).normalize().scale(13));
            act(Act.LEAPS);
            return;
        }
        form(1);
        big(SMALL);
        sulk = false;
        sound(SoundEvents.SLIME_SQUISH, 4, 0.4f);
        level.sendParticles(ParticleTypes.SPLASH, getX(), home.y, getZ(), 160, 4, 0.4, 4, 0.2);
        for (int k = 0; k < 8; k++) {
            double g = k * Math.PI / 4;
            frog(level, position().add(0, 3, 0), FALLS).fly(home.add(Math.cos(g) * 12, 0, Math.sin(g) * 12), 16, 3);
        }
    }

    /** One frog into hundreds, and each with something of somebody's hops up and sets it down. */
    private void ends(ServerLevel level) {
        if (since == 1) sound(SoundEvents.FROG_DEATH, 4, 0.3f);
        if (since > 16 && since % 3 == 0) {
            double g = random.nextDouble() * Math.PI * 2;
            Prop f = frog(level, position().add(0, 2.4, 0), FALLS);
            f.fly(within(position().add(Math.cos(g) * 9, 0, Math.sin(g) * 9), 15), 14, 2.5);
        }
        if (since > 24 && since % 12 == 0) for (ServerPlayer p : level.players()) if (joined(p) && p.isAlive() && !FrogDebts.owed(p).isEmpty()) {
            ItemStack back = FrogDebts.back(p);
            p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.bows", back.getHoverName()));
        }
        if (since < END) return;
        for (ServerPlayer p : level.players()) if (joined(p) && p.isAlive()) FrogDebts.settle(p);
        beaten(level);
        spills(level, "chesed_find", home.add(0, 0.5, 12), 2);
        level.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 200, 2, 1, 2, 0.3);
        for (Prop f : frogs) f.discard();
        discard();
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerPlayer p = foe((ServerLevel) level());
        if (p != null) on = p.getUUID();
        if (what.equals("LEAPS") && p != null) aims(p);
        if (what.equals("SMALL")) {
            form(1);
            big(SMALL);
            sit(100);
        } else super.does(what);
    }

    /** Somebody has gone away from the fight. */
    public void leaves(ServerPlayer p) {
        leave(p);
        act(Act.HOSTS);
    }

    public int hunting() {
        return (int) frogs.stream().filter(f -> f.state() == HUNTS).count();
    }

    public boolean hidOn(ServerPlayer p) {
        return hid.containsKey(p.getUUID());
    }
}
