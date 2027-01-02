package darktorch.fight;

import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Felt Dark (binah-fights.md section 2). It's what was in the coffin. In lamplight it's smoke, which can't touch anybody and can't be
 * touched, so whoever wants to hit it has to cover their own lamp first. Later it has the grave lamps inside it.
 */
public class FeltDark extends Fight<FeltDark.Act> {
    public enum Act { RESTS, STANDS, EDGE, NEARS, SNUFFS, WALLS, FOLDS, WEIGHT, TAKES, COMES, THROWS, GATHERS, STAGGERS }

    public static final int STAND = 44, SNUFF = 24, FIXED = 10, WALL = 18, FOLD = 34, WEIGHT = 30, TAKE = 80, THROW = 24, FLIES = 8, GATHER = 60, STAGGER = 60, LAMPS = 8, DYING = 60;
    public static final double REACH = 4, INSIDE = 9.4;
    /** A lamp in its niche: cold, burning, or the one that stays. */
    static final int COLD = 0, BURNS = 1;
    /** What's on the floor round somebody with a lamp. */
    static final int NONE = 0, BARE = 1, HOODED = 2, OUT = 3, CARRIES = 4, WARMS = 5;

    private static final EntityDataAccessor<Boolean> SMOKE = SynchedEntityData.defineId(FeltDark.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> INSIDE_IT = SynchedEntityData.defineId(FeltDark.class, EntityDataSerializers.INT);

    /** Somebody's lamp. */
    private static final class Lamp {
        boolean hood, holds, bare, dead, flame;
        int lights, burned, snuffed, asked = -100;
        @Nullable Prop shown;
    }

    private final Map<UUID, Lamp> lamps = new HashMap<>();
    private final Prop[] niches = new Prop[LAMPS];
    private final List<Prop> flames = new ArrayList<>();
    private Act next = Act.WALLS, last = Act.COMES;
    private Vec3 aim = Vec3.ZERO, line = Vec3.ZERO, from = Vec3.ZERO;
    private @Nullable UUID on;
    private int rest, sooner, niche = -1, gatherRest, staggerRest, threw;
    private boolean done;
    private double angle;

    public FeltDark(EntityType<? extends FeltDark> type, Level level) {
        super(type, level, "felt_dark", Act.class, BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SMOKE, false).define(INSIDE_IT, 0);
    }

    @Override
    protected String song() {
        return "felt_dark";
    }

    @Override
    protected int music() {
        return act() == Act.RESTS || act() == Act.TAKES ? MusicDirector.SILENT : 1 + form();
    }

    @Override
    protected int colour() {
        return 0x9CC8F0;
    }

    @Override
    protected double burst() {
        return number("burst", 0.08);
    }

    @Override
    protected double leash() {
        return number("leash", 14);
    }

    /** Whether somebody's light goes right through it. */
    public boolean smoke() {
        return entityData.get(SMOKE);
    }

    /** How many flames it has in its chest. */
    public int inside() {
        return entityData.get(INSIDE_IT);
    }

    private void inside(int to) {
        entityData.set(INSIDE_IT, Math.clamp(to, 0, LAMPS));
    }

    // ---- The chamber ----

    private static final class Chamber {
        static final Arena ALL = chamber();
    }

    private static Block of(String name) {
        return BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(name));
    }

    /** Where a lamp stands, from the middle of the floor. */
    static BlockPos nicheAt(int k) {
        double a = Math.toRadians(k * 45 + 22.5);
        return new BlockPos((int) Math.round(9 * Math.cos(a)), 2, (int) Math.round(9 * Math.sin(a)));
    }

    private static boolean coffin(int x, int y, int z) {
        return Math.abs(x) <= 1 && (z == 1 || z == 2) && y >= 0 && y <= 1;
    }

    private static Arena chamber() {
        Arena a = new Arena();
        Block brick = of("nightstone_bricks"), cracked = of("cracked_nightstone_bricks");
        for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
            double r = Math.hypot(x, z);
            boolean way = Math.abs(x) <= 1 && z < 0;
            Block of = Math.floorMod(x * 734287 + z * 912271 + x * z * 31, 7) == 0 ? cracked : brick;
            if (r < 9.6) a.set(x, -1, z, of);
            if (r < 9.2) a.set(x, 6, z, of);
            for (int y = 0; y <= 5; y++) {
                if (r <= 8.5) {
                    // The chest behind the coffin is left as it is.
                    if (!coffin(x, y, z) && !(x == 0 && z == 3 && y == 0)) a.set(x, y, z, Blocks.AIR);
                } else if (way && y <= 2) {
                    if (r < 10.6) a.set(x, y, z, Blocks.AIR);
                } else if (r < (y < 5 ? 10.6 : 9.6)) a.set(x, y, z, of);
            }
        }
        for (int k = 0; k < LAMPS; k++) {
            BlockPos p = nicheAt(k);
            a.set(p.getX(), p.getY(), p.getZ(), Blocks.AIR);
        }
        coffin(a);
        return a;
    }

    private static void coffin(Arena a) {
        a.box(-1, 0, 1, 1, 0, 2, of("polished_nightstone")).box(-1, 1, 1, 1, 1, 2, of("nightstone_slab"));
    }

    private static final Arena LID = new Arena();

    private void shuts(ServerLevel level) {
        if (LID.blocks().isEmpty()) coffin(LID);
        LID.now(level, BlockPos.containing(home));
    }

    @Override
    public Arena arena() {
        return Chamber.ALL;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        // Its coffin is there to be broken into.
        if (act() == Act.RESTS && coffin((int) Math.round(off.x), (int) Math.round(off.y), (int) Math.round(off.z))) return false;
        return off.horizontalDistance() < 11 && off.y > -1.6 && off.y < 6.6;
    }

    public boolean holds(Entity e) {
        if (home == null) return false;
        Vec3 off = e.position().subtract(home);
        return off.horizontalDistance() < INSIDE && off.y > -1 && off.y < 6;
    }

    /** On a screen its place is wherever it lay when it was first seen, so it's told by where its lamps are. Near enough does. */
    public boolean about(Vec3 eye) {
        Vec3 off = eye.subtract(position());
        return act() != Act.RESTS && off.horizontalDistance() < 16 && Math.abs(off.y) < 7;
    }

    @Override
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        Vec3 off = Vec3.atBottomCenterOf(p).subtract(home);
        int x = (int) Math.round(off.x), y = (int) Math.round(off.y), z = (int) Math.round(off.z);
        boolean chest = x == 0 && y == 0 && z == 3;
        if (act() == Act.RESTS && Blows.fair(by) && (chest || coffin(x, y, z))) {
            wakes(level);
            return true;
        }
        return chest && Blows.fair(by);
    }

    // ---- It wakes ----

    @Override
    public void begins(ServerLevel level) {
        if (act() == Act.RESTS) wakes(level);
    }

    private void wakes(ServerLevel level) {
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && holds(p)) join(p);
        act(Act.STANDS);
        for (int x = -1; x <= 1; x++) for (int z = 1; z <= 2; z++) level.destroyBlock(BlockPos.containing(home).offset(x, 1, z), false);
        sound(SoundEvents.DEEPSLATE_BREAK, 2, 0.4f);
        sound(SoundEvents.WARDEN_EMERGE, 1.2f, 0.6f);
    }

    @Override
    protected void alone(ServerLevel level) {
        super.alone(level);
        for (Prop f : flames) f.discard();
        flames.clear();
        for (Lamp l : lamps.values()) if (l.shown != null) l.shown.discard();
        lamps.clear();
        for (Prop n : niches) if (n != null) n.state(COLD);
        inside(0);
        entityData.set(SMOKE, false);
        shuts(level);
    }

    // ---- Lamps ----

    static boolean lamp(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() >= 7;
    }

    static void register(IEventBus bus) {
        bus.addListener((PlayerInteractEvent.RightClickItem e) -> {
            if (hoods(e.getEntity(), e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            if (hoods(e.getEntity(), e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
    }

    /** Using a lamp in there covers it, or bares it. Returns whether that's what it did. */
    private static boolean hoods(Player p, ItemStack held) {
        if (!lamp(held) || p.isSpectator()) return false;
        for (FeltDark f : p.level().getEntitiesOfClass(FeltDark.class, p.getBoundingBox().inflate(16, 8, 16))) {
            if (p.level().isClientSide() ? !f.about(p.position()) : f.act() == Act.RESTS || !f.holds(p)) continue;
            if (p instanceof ServerPlayer s) f.hoods(s);
            return true;
        }
        return false;
    }

    private void hoods(ServerPlayer p) {
        Lamp l = lamps.computeIfAbsent(p.getUUID(), u -> new Lamp());
        // Holding the button down asks again every few ticks, and that isn't another go.
        boolean again = tickCount - l.asked < 7;
        l.asked = tickCount;
        if (again) return;
        l.hood = !l.hood;
        if (!l.hood) l.lights = Math.max(l.lights, tickCount + 20);
        level().playSound(null, p.blockPosition(), l.hood ? SoundEvents.ARMOR_EQUIP_LEATHER.value() : SoundEvents.LANTERN_PLACE, SoundSource.PLAYERS, 1, l.hood ? 0.7f : 1.2f);
        p.sendOverlayMessage(Component.translatable("message.darktorch.felt_dark." + (l.dead ? "dead" : l.hood ? "hood" : "bare")));
    }

    private void lamps(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !holds(p)) continue;
            Lamp l = lamps.computeIfAbsent(p.getUUID(), u -> new Lamp());
            boolean holds = lamp(p.getMainHandItem()) || lamp(p.getOffhandItem());
            // One taken out takes as long to brighten as one that's bared.
            if (holds && !l.holds && act() != Act.STANDS) l.lights = Math.max(l.lights, tickCount + 20);
            l.holds = holds;
            boolean was = l.bare;
            l.bare = holds && !l.hood && !l.dead && tickCount >= l.lights;
            if (l.bare && !was) level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.4f, 1.6f);
            l.burned = l.bare ? l.burned + 1 : 0;
            if (l.shown == null || l.shown.isRemoved()) l.shown = Prop.put(level, this, "glow", p.position(), 0, 0.02, 0.02);
            l.shown.setPos(p.getX(), home.y, p.getZ());
            l.shown.state(l.flame ? CARRIES : !holds ? NONE : l.hood ? HOODED : l.bare ? BARE : l.dead || l.lights - tickCount > 20 ? OUT : WARMS);
        }
        // Whoever has gone leaves what they had.
        for (Iterator<Map.Entry<UUID, Lamp>> i = lamps.entrySet().iterator(); i.hasNext(); ) {
            var e = i.next();
            if (level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p && Blows.fair(p) && holds(p)) continue;
            if (e.getValue().flame) inside(inside() + 1);
            if (e.getValue().shown != null) e.getValue().shown.discard();
            i.remove();
        }
        entityData.set(SMOKE, act() != Act.RESTS && lit(level, position()));
    }

    /** Whether a bare lamp, or a flame it threw, shines on a place. */
    private boolean lit(ServerLevel level, Vec3 at) {
        for (var e : lamps.entrySet()) if (e.getValue().bare && level.getPlayerByUUID(e.getKey()) instanceof Player p && p.position().subtract(at).horizontalDistance() < REACH + 0.5) return true;
        for (Prop f : flames) if (!f.flying() && f.position().subtract(at).horizontalDistance() < REACH) return true;
        return false;
    }

    /** Whose lamp has burned longest. */
    private @Nullable ServerPlayer brightest(ServerLevel level) {
        ServerPlayer best = null;
        int most = 0;
        for (ServerPlayer p : fighters(level)) {
            Lamp l = lamps.get(p.getUUID());
            if (l == null || !l.bare || l.burned <= most) continue;
            most = l.burned;
            best = p;
        }
        return best;
    }

    private int burning() {
        int n = 0;
        for (Prop p : niches) if (p != null && p.state() == BURNS) n++;
        return n;
    }

    private void lights(ServerLevel level, int k, boolean on) {
        Prop n = niches[k];
        if (n == null || n.state() == (on ? BURNS : COLD)) return;
        n.state(on ? BURNS : COLD);
        level.playSound(null, n.blockPosition(), on ? SoundEvents.FIRECHARGE_USE : SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 1.4f, on ? 1.5f : 0.6f);
        level.sendParticles(on ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE, n.getX(), n.getY() + 0.5, n.getZ(), 8, 0.1, 0.15, 0.1, 0.01);
    }

    // ---- What it takes ----

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0;
    }

    /** All of it can be hit while four of its lamps are home. */
    private boolean whole() {
        return act() == Act.STAGGERS || burning() >= 4;
    }

    @Override
    protected double counts(DamageSource source) {
        if (act() == Act.RESTS || act() == Act.STANDS || act() == Act.TAKES) return 0;
        // What's sent in from the passage goes into the dark, and that's the last of it.
        if (source.getEntity() instanceof Player p && !holds(p)) return 0;
        if (smoke() || form() > 0 && !whole() && !solid(source)) {
            sooner += 40;
            if (level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.6), getZ(), 14, 0.6, 0.8, 0.6, 0.02);
                sound(SoundEvents.WOOL_BREAK, 1, 0.5f);
            }
            return 0;
        }
        if (act() == Act.GATHERS) {
            gatherRest = ticks("gather_rest", 160);
            rest = 20;
            act(Act.COMES);
        }
        return 1;
    }

    /** With the flames in it, only its head and its arms are there to hit. */
    private boolean solid(DamageSource source) {
        Entity by = source.getDirectEntity();
        if (by == null) return false;
        Vec3 from = by instanceof Player p ? p.getEyePosition() : by.position().subtract(by.getDeltaMovement()), way = by instanceof Player p ? p.getLookAngle() : by.getDeltaMovement().normalize();
        Vec3 to = position().subtract(from).multiply(1, 0, 1), flat = way.multiply(1, 0, 1);
        double t = flat.lengthSqr() < 1e-4 ? 0 : to.dot(flat) / flat.lengthSqr();
        Vec3 at = from.add(way.scale(t)).subtract(position());
        return at.y > 2.9 || at.horizontalDistance() > 0.75;
    }

    @Override
    public boolean isPickable() {
        return act() != Act.RESTS && super.isPickable();
    }

    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        // Half of it comes through.
        p.damageCooldownTime = 0;
        Blows.hit(level, damageSources().magic(), p, (act() == Act.FOLDS && since > WALL + 8 ? number("fold", 2) : number("wall", 3)) / 2);
    }

    // ---- Each tick ----

    private Vec3 within(Vec3 at) {
        Vec3 off = at.subtract(home).multiply(1, 0, 1);
        return home.add(off.length() > 7 ? off.normalize().scale(7) : off);
    }

    private void slide(Vec3 to) {
        Vec3 at = within(to);
        setPos(at.x, home.y, at.z);
    }

    /** Goes over the ground at a place. Returns whether it's that near. */
    private boolean nears(Vec3 to, double near, double pace) {
        Vec3 off = to.subtract(position()).multiply(1, 0, 1);
        face(to, 14);
        if (off.length() <= near) return true;
        slide(position().add(off.normalize().scale(Math.min(pace, off.length() - near + 0.01))));
        return false;
    }

    private void presses(int after) {
        rest = after;
        act(Act.COMES);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        for (int k = 0; k < LAMPS; k++) if (niches[k] == null || niches[k].isRemoved()) {
            BlockPos n = nicheAt(k);
            niches[k] = Prop.put(level, this, "niche", home.add(n.getX(), n.getY(), n.getZ()), k * 45 + 112.5f, 1.1, 1);
        }
        if (act() == Act.RESTS) {
            setPos(home.x, home.y, home.z);
            if (tickCount % 5 == 0 && level.getBlockState(BlockPos.containing(home).offset(0, 1, 1)).isAir()) for (ServerPlayer p : level.players()) if (Blows.fair(p) && holds(p)) {
                wakes(level);
                break;
            }
            return;
        }
        lamps(level);
        rest--;
        gatherRest--;
        staggerRest--;
        threw--;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && !joined(p) && holds(p)) join(p);
        for (Iterator<Prop> i = flames.iterator(); i.hasNext(); ) {
            Prop f = i.next();
            if (f.flying() || tickCount < f.until) continue;
            // Nobody took it, so it has it back.
            i.remove();
            f.discard();
            inside(inside() + 1);
        }
        if (form() == 0 && left() <= 0.502f && act() != Act.TAKES && act() != Act.STANDS) act(Act.TAKES);
        ServerPlayer foe = foe(level), bright = brightest(level);
        switch (act()) {
            case STANDS -> {
                if (since > 0 && since % 5 == 0 && since / 5 <= LAMPS) lights(level, since / 5 - 1, true);
                if (since >= STAND) presses(20);
            }
            case EDGE -> edge(level, bright);
            case NEARS -> {
                ServerPlayer p = on == null ? null : (ServerPlayer) level.getPlayerByUUID(on);
                Vec3 to = niche >= 0 ? niches[niche].position() : p == null ? null : p.position();
                if (to == null || niche < 0 && (!lamps.containsKey(on) || !lamps.get(on).bare)) presses(10);
                else if (nears(to, niche >= 0 ? 2.6 : 2, 0.32) || since > 50) act(Act.SNUFFS);
            }
            case SNUFFS -> snuffs(level);
            case WALLS, FOLDS -> wall(level, foe);
            case WEIGHT -> weight(level, foe);
            case TAKES -> takes(level);
            case COMES -> comes(level, foe, bright);
            case THROWS -> throwing(level, foe);
            case GATHERS -> gathers(level);
            case STAGGERS -> {
                if (since >= STAGGER) presses(10);
            }
            default -> {}
        }
    }

    /** Round and round, a step outside somebody's light. It's solid there. */
    private void edge(ServerLevel level, @Nullable ServerPlayer bright) {
        if (bright == null) {
            presses(8);
            return;
        }
        if (since == 1) {
            Vec3 off = position().subtract(bright.position());
            angle = Math.atan2(off.z, off.x);
        }
        angle += number("circles", 0.17) / 5.6;
        nears(within(bright.position().add(Math.cos(angle) * 5.6, 0, Math.sin(angle) * 5.6)), 0.05, 0.24);
        face(bright.position(), 30);
        if (since % 24 == 0) sound(SoundEvents.WOOL_STEP, 1.4f, 0.4f);
        if (form() > 0) {
            if (since > 50 && threw <= 0 && inside() > 0 && flames.size() < 3) act(Act.THROWS);
            return;
        }
        int burned = lamps.get(bright.getUUID()).burned;
        if (burned + sooner < ticks("burns", 120)) return;
        sooner = 0;
        on = bright.getUUID();
        niche = -1;
        if (burning() > 4 && random.nextFloat() < number("robs", 0.25)) {
            int k = random.nextInt(LAMPS);
            if (niches[k].state() == BURNS) niche = k;
        }
        act(Act.NEARS);
    }

    private void snuffs(ServerLevel level) {
        ServerPlayer p = on == null ? null : (ServerPlayer) level.getPlayerByUUID(on);
        Vec3 to = niche >= 0 ? niches[niche].position() : p == null ? position().add(way()) : p.position();
        if (since < FIXED) face(to, 20);
        if (since == 2) {
            sound(SoundEvents.WARDEN_SNIFF, 2, 0.6f);
            done = false;
        }
        if (since == SNUFF) {
            Lamp l = p == null ? null : lamps.get(p.getUUID());
            if (niche >= 0) {
                lights(level, niche, false);
                done = true;
            } else if (l != null && l.bare && p.distanceTo(this) < 4.2) {
                l.lights = tickCount + ticks("out", 120);
                if (++l.snuffed >= 2) l.dead = true;
                l.bare = false;
                done = true;
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1, 0.6f);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 12, 0.3, 0.3, 0.3, 0.01);
                p.sendOverlayMessage(Component.translatable("message.darktorch.felt_dark." + (l.dead ? "dead" : "out")));
            }
        }
        // Bent over nothing, it's a moment getting up.
        if (since >= (done ? 38 : SNUFF + 30)) {
            if (since < SNUFF + 30) presses(12);
            else presses(18);
        }
    }

    private void wall(ServerLevel level, @Nullable ServerPlayer foe) {
        boolean folds = act() == Act.FOLDS;
        if (since < FIXED && foe != null) face(foe.position(), 20);
        if (since == 2) sound(SoundEvents.WOOL_PLACE, 2.4f, 0.3f);
        if (since == FIXED) {
            line = way();
            from = position();
            mark(level, Zone.lane(from, getYRot(), 6.4, 4.4), WALL - FIXED);
        }
        if (since >= WALL && since <= WALL + 6) {
            slide(from.add(line.scale(5 * (since - WALL + 1) / 7.0)));
            if (since == WALL) sound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.6f, 0.5f);
            double run = position().subtract(from).horizontalDistance() + 1.4;
            if (!smoke()) for (ServerPlayer p : strike(level, Zone.lane(from, Zone.yaw(line), run, 4.4), number("wall", 3), true, 0, 0)) Blows.push(p, line, 1, 0.3);
        }
        if (folds && since == WALL + 8) mark(level, Zone.disc(position().add(line.scale(2.6)), 2.8), FOLD - WALL - 8);
        if (folds && since == FOLD) {
            again();
            sound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.4f, 0.8f);
            if (!smoke()) strike(level, Zone.disc(position().add(line.scale(2.6)), 2.8), number("fold", 2), true, 0.2, 0.1);
        }
        if (since >= (folds ? FOLD + 18 : WALL + 24)) presses(ticks("rests", 20));
    }

    private void weight(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 1) {
            aim = within(foe == null ? position().add(way().scale(3)) : foe.position());
            from = position();
            mark(level, Zone.disc(aim, 2), WEIGHT);
            sound(SoundEvents.DEEPSLATE_STEP, 2.4f, 0.3f);
            sound(SoundEvents.WARDEN_AGITATED, 1.4f, 0.5f);
        }
        face(aim, 12);
        if (since > WEIGHT - 8 && since <= WEIGHT) slide(from.lerp(aim, (since - WEIGHT + 8) / 8.0));
        if (since == WEIGHT) {
            Blows.ripple(level, aim, 4, 0.5);
            sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6f, 0.5f);
            if (!smoke()) strike(level, Zone.disc(aim, 2), number("weight", 6), false, 0.5, 0.3);
        }
        if (since >= WEIGHT + 24) presses(ticks("rests", 20));
    }

    /** The grave lamps go out one after another, and then everybody's, and then they're all burning again, in it. */
    private void takes(ServerLevel level) {
        nears(home.add(0, 0, -1.5), 0.1, 0.12);
        if (since == 1) for (Lamp l : lamps.values()) {
            l.dead = true;
            l.bare = false;
        }
        if (since > 0 && since % 7 == 0 && since / 7 <= LAMPS) lights(level, since / 7 - 1, false);
        if (since == 60) sound(SoundEvents.WARDEN_SNIFF, 3, 0.4f);
        if (since < TAKE) return;
        for (Lamp l : lamps.values()) {
            l.dead = false;
            l.snuffed = 0;
            l.lights = tickCount + 40;
        }
        form(1);
        inside(LAMPS);
        sound(SoundEvents.FIRECHARGE_USE, 3, 0.4f);
        sound(SoundEvents.WARDEN_ROAR, 1.6f, 0.6f);
        staggerRest = 0;
        gatherRest = 100;
        presses(24);
    }

    private void comes(ServerLevel level, @Nullable ServerPlayer foe, @Nullable ServerPlayer bright) {
        if (foe == null) return;
        if (bright != null && (form() == 0 || !whole())) {
            act(Act.EDGE);
            return;
        }
        if (since == 1) picks(level, foe);
        boolean near = nears(foe.position(), next == Act.WEIGHT ? 5 : next == Act.THROWS ? 7 : 3.6, number("comes", 0.17));
        if (rest > 0 || !near && since < 70) return;
        last = next;
        act(next);
    }

    private void picks(ServerLevel level, ServerPlayer foe) {
        if (form() > 0 && burning() > 0 && gatherRest <= 0) {
            next = Act.GATHERS;
            return;
        }
        // Behind the coffin, or a shield, the weight is likelier.
        Vec3 off = foe.position().subtract(home).subtract(0, 0, 1.5);
        boolean covered = foe.isBlocking() || off.horizontalDistance() < 2.8;
        var choice = new darktorch.boss.Routines.Choice<Act>();
        choice.add(Act.WALLS, covered ? 0.8 : 1.6).add(Act.FOLDS, covered ? 0.6 : 1.2).add(Act.WEIGHT, covered ? 2.4 : 1);
        boolean robbed = lamps.values().stream().anyMatch(l -> l.flame) || burning() > 0;
        if (form() > 0 && threw <= 0 && inside() > 0 && flames.size() < 3) choice.add(Act.THROWS, robbed ? 4 : 2.4);
        choice.scale(last, 0);
        next = choice.pick(random, last == Act.WALLS ? Act.WEIGHT : Act.WALLS);
    }

    // ---- The stolen flames ----

    private void throwing(ServerLevel level, @Nullable ServerPlayer foe) {
        if (since == 1) {
            ServerPlayer to = foe;
            for (ServerPlayer p : fighters(level)) if (lamps.containsKey(p.getUUID()) && lamps.get(p.getUUID()).flame) to = p;
            aim = to == null ? home : within(to.position());
            mark(level, Zone.disc(aim, 1.6), THROW + FLIES);
            sound(SoundEvents.FIRECHARGE_USE, 1.4f, 0.8f);
        }
        face(aim, 20);
        if (since == THROW && inside() > 0) {
            inside(inside() - 1);
            Prop f = Prop.put(level, this, "flame", position().add(way().scale(1.2)).add(0, 2.6, 0), 0, 0.9, 0.9);
            f.fly(aim, FLIES, 0.6);
            flames.add(f);
            sound(SoundEvents.BLAZE_SHOOT, 1.4f, 0.7f);
        }
        if (since >= THROW + 20) {
            threw = ticks("throws", 100);
            presses(ticks("rests", 20));
        }
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        what.until = tickCount + ticks("flame_burns", 160);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && Zone.disc(what.position(), 1.6).holds(p)) {
            again();
            hit(level, p, number("flame", 2), true);
        }
        level.playSound(null, what.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.2f, 1);
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        Lamp l = lamps.get(by.getUUID());
        if (l == null || !Blows.fair(by)) return false;
        if (what.kind().equals("flame") && !what.flying()) {
            if (!l.holds || l.bare || l.flame) {
                if (held == 0) by.sendOverlayMessage(Component.translatable("message.darktorch.felt_dark." + (l.flame ? "full" : "cover")));
                return false;
            }
            flames.remove(what);
            what.discard();
            l.flame = true;
            l.hood = true;
            level.playSound(null, by.blockPosition(), SoundEvents.LANTERN_PLACE, SoundSource.PLAYERS, 1, 1.4f);
            by.sendOverlayMessage(Component.translatable("message.darktorch.felt_dark.carry"));
            return true;
        }
        if (!what.kind().equals("niche") || !l.flame || what.state() != COLD || form() == 0) return false;
        if (held < 20) {
            if (held % 8 == 0) level.playSound(null, what.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.7f, 1);
            return false;
        }
        l.flame = false;
        for (int k = 0; k < LAMPS; k++) if (niches[k] == what) lights(level, k, true);
        if (gatherRest < 60) gatherRest = 60;
        if (burning() >= 4 && staggerRest <= 0) {
            staggerRest = ticks("stagger_rest", 400);
            sound(SoundEvents.WARDEN_HURT, 2, 0.5f);
            act(Act.STAGGERS);
        }
        return true;
    }

    /** It has one back out of the wall, unless somebody hits it. */
    private void gathers(ServerLevel level) {
        if (since == 1) {
            niche = -1;
            for (int k = 0; k < LAMPS; k++) if (niches[k].state() == BURNS && (niche < 0 || distanceTo(niches[k]) < distanceTo(niches[niche]))) niche = k;
            if (niche < 0) {
                presses(10);
                return;
            }
            sound(SoundEvents.WARDEN_SNIFF, 2, 0.5f);
        }
        if (niche < 0) return;
        Vec3 lamp = niches[niche].position().add(0, 0.4, 0);
        face(lamp, 12);
        if (since % 3 == 0) {
            Vec3 at = lamp.lerp(position().add(0, 2.4, 0), (since % 30) / 30.0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0);
        }
        if (since < GATHER) return;
        lights(level, niche, false);
        inside(inside() + 1);
        gatherRest = ticks("gather_rest", 160);
        presses(20);
    }

    // ---- The end ----

    /** Nobody sees it go: all at once every lamp is there to be counted. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        entityData.set(SMOKE, false);
        if (!(level() instanceof ServerLevel level)) return;
        for (int k = 0; k < LAMPS; k++) lights(level, k, true);
        for (Prop f : flames) f.discard();
        for (Lamp l : lamps.values()) if (l.shown != null) l.shown.discard();
        sound(SoundEvents.CONDUIT_ACTIVATE, 2, 0.8f);
    }

    @Override
    protected int dying() {
        return DYING;
    }

    /** One of them stays. */
    @Override
    protected void gone(ServerLevel level) {
        level.setBlock(BlockPos.containing(home).offset(nicheAt(1)), of("marah_lamp").defaultBlockState(), 3);
        spills(level, "binah_barrow", home.add(0, 1.2, -1), 1);
        // The Wick, about 1 win in 3 (relics/round-2026-12-29-a.md 5).
        for (net.minecraft.server.level.ServerPlayer f : fighters(level))
            if (Chance.wins(f, "the_wick", 3)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, home.x, home.y + 1.2, home.z - 1, new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.THE_WICK.get())));
    }

    // ---- For the tests and the film ----

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (what.equals("NEARS") && foe(level) != null) {
            on = foe(level).getUUID();
            niche = -1;
        }
        if (what.equals("LATER")) {
            form(1);
            inside(LAMPS);
            for (int k = 0; k < LAMPS; k++) lights(level, k, false);
            presses(100);
        } else super.does(what);
    }

    public int homes() {
        return burning();
    }

    /** One of its lamps, for a test to use. */
    public Prop lamp(int k) {
        return niches[k];
    }

    public @Nullable Prop flame() {
        return flames.isEmpty() ? null : flames.getFirst();
    }

    public boolean uses(ServerPlayer p, Prop what, int held) {
        return used((ServerLevel) level(), what, p, held);
    }

    public void asks(ServerPlayer p) {
        hoods(p);
    }

    /** Whether somebody's lamp is burning and bare. */
    public boolean bare(Player p) {
        return lamps.containsKey(p.getUUID()) && lamps.get(p.getUUID()).bare;
    }
}
