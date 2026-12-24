package darktorch.relic;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The Soot Jar (abyss-relics.md 27.2): Briah, belt, unique. It holds 100 measures of soot, shaped into four things:
 * Wings (60) glide and flap without the flight gauge; a Shell (40) takes harm from the front; a Hand (30) reaches 16
 * blocks to hold a mob still, fetch an item, or work a lever or door; a Cloud (30) is darkness 8 blocks across. Harm to
 * a shape destroys that much soot; unmaking a shape gives back what is left. It refills only near something burning.
 * Water, rain and Brightwater wash every shape away, and their soot with them. While a shape is up you leave a black
 * trail anyone can follow.
 *
 * <p>Stand-in controls until the four-way choice is drawn: tap its key to pick a shape, hold it for 2 seconds to make or
 * unmake the picked shape. Wings flap when you crouch in the air. The shapes are drawn with particles until their art comes.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance: 100, 60/40/30/30, 10 hearts, 16 blocks, 6 and 20 seconds,
 * 8 blocks, 2 a second within 6 blocks, 30 seconds of trail, 2 soot a point of harm.
 */
public final class SootJarItem extends RelicItem implements RelicItem.Power {
    public static final int MOST = 100, FILL_REACH = 6, HAND_REACH = 16, CLOUD = 8, HAND_TICKS = 120, CLOUD_TICKS = 400, TRAIL = 600;

    /** The four shapes and what each takes. */
    public enum Shape {
        WINGS(60), SHELL(40), HAND(30), CLOUD(30);

        public final int cost;

        Shape(int cost) {
            this.cost = cost;
        }

        String key() {
            return "darktorch_soot_" + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    static final String PICK = "darktorch_soot_pick", UNTIL = "_until", FLAP = "darktorch_soot_flap";
    private static final Map<UUID, Deque<Vec3>> TRAILS = new HashMap<>();

    SootJarItem(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    public static int soot(ItemStack jar) {
        return jar.getOrDefault(Relics.SOOT.get(), MOST);
    }

    static int soot(ServerPlayer p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.SOOT_JAR.get())) return soot(s);
        return 0;
    }

    static void setSoot(ServerPlayer p, int soot) {
        Relics.change(p, Relics.SOOT_JAR.get(), s -> s.set(Relics.SOOT.get(), Math.max(0, Math.min(MOST, soot))));
    }

    /** The soot held in a shape now; 0 if it isn't up. */
    public static int held(Player p, Shape s) {
        return p.getPersistentData().getIntOr(s.key(), 0);
    }

    static void hold(Player p, Shape s, int soot) {
        if (soot <= 0) p.getPersistentData().remove(s.key());
        else p.getPersistentData().putInt(s.key(), soot);
        if (p instanceof ServerPlayer sp) showShapes(sp);
    }

    /** The shapes that are up, as bits (1 Wings, 2 Shell, 4 Hand, 8 Cloud), on the worn jar for its look. */
    public static int shapes(Player p) {
        int bits = 0;
        for (Shape s : Shape.values()) if (held(p, s) > 0) bits |= 1 << s.ordinal();
        return bits;
    }

    static void showShapes(ServerPlayer p) {
        int bits = shapes(p);
        for (ItemStack s : Relics.worn(p))
            if (s.is(Relics.SOOT_JAR.get()) && s.getOrDefault(Relics.SOOT_SHAPES.get(), 0) != bits) {
                Relics.change(p, Relics.SOOT_JAR.get(), j -> j.set(Relics.SOOT_SHAPES.get(), bits));
                return;
            }
    }

    // ---- The key ----

    /** A tap picks the next shape. */
    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        int pick = (p.getPersistentData().getIntOr(PICK, 0) + 1) % Shape.values().length;
        p.getPersistentData().putInt(PICK, pick);
        Shape s = Shape.values()[pick];
        p.sendSystemMessage(Component.translatable("message.darktorch.soot.pick", Component.translatable("message.darktorch.soot." + s.name().toLowerCase(java.util.Locale.ROOT)), s.cost, soot(stack)), true);
        return true;
    }

    /** Held, it makes or unmakes the picked shape. */
    @Override
    public boolean hold(ServerPlayer p, ItemStack stack) {
        return toggle(p, Shape.values()[p.getPersistentData().getIntOr(PICK, 0)]);
    }

    /** Makes a shape, or unmakes it and gives back what's left. */
    public static boolean toggle(ServerPlayer p, Shape s) {
        int up = held(p, s);
        if (up > 0) {
            unmake(p, s, true);
            return true;
        }
        int have = soot(p);
        if (have < s.cost) {
            p.sendSystemMessage(Component.translatable("message.darktorch.soot.empty"), true);
            return false;
        }
        if (s == Shape.HAND && !reach(p)) return false;
        setSoot(p, have - s.cost);
        hold(p, s, s.cost);
        long now = p.level().getGameTime();
        if (s == Shape.HAND) p.getPersistentData().putLong(s.key() + UNTIL, now + HAND_TICKS);
        if (s == Shape.CLOUD) p.getPersistentData().putLong(s.key() + UNTIL, now + CLOUD_TICKS);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 0.6f);
        p.level().sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 20, 0.4, 0.5, 0.4, 0.02);
        return true;
    }

    static void unmake(ServerPlayer p, Shape s, boolean giveBack) {
        int left = held(p, s);
        hold(p, s, 0);
        p.getPersistentData().remove(s.key() + UNTIL);
        if (giveBack && left > 0) setSoot(p, soot(p) + left);
    }

    /** The Hand: hold a looked-at mob still, fetch a looked-at item, or work a lever or door. */
    static boolean reach(ServerPlayer p) {
        ServerLevel level = p.level();
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        Entity best = null;
        double bestDot = 0.97;
        for (Entity e : level.getEntities(p, p.getBoundingBox().inflate(HAND_REACH), e -> e instanceof ItemEntity || e instanceof Mob m && !ClarentItem.great(m))) {
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double dot = to.normalize().dot(look);
            if (to.length() <= HAND_REACH && dot > bestDot && p.hasLineOfSight(e)) {
                best = e;
                bestDot = dot;
            }
        }
        if (best instanceof ItemEntity item) {
            item.teleportTo(p.getX(), p.getY() + 0.5, p.getZ());
            item.setNoPickUpDelay();
        } else if (best instanceof Mob m) {
            m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, HAND_TICKS, 9), p);
            m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, HAND_TICKS, 9), p);
            m.setTarget(null);
            line(level, eye, m.position().add(0, m.getBbHeight() / 2, 0));
        } else {
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(HAND_REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
            if (hit.getType() != HitResult.Type.BLOCK) return false;
            BlockPos at = hit.getBlockPos();
            BlockState b = level.getBlockState(at);
            if (!(b.is(BlockTags.DOORS) || b.is(BlockTags.TRAPDOORS) || b.is(BlockTags.FENCE_GATES) || b.getBlock() instanceof net.minecraft.world.level.block.LeverBlock || b.is(BlockTags.BUTTONS))) return false;
            if (!level.mayInteract(p, at)) return false;
            b.useWithoutItem(level, p, hit);
            line(level, eye, hit.getLocation());
        }
        return true;
    }

    static void line(ServerLevel level, Vec3 from, Vec3 to) {
        for (int k = 0; k <= 16; k++) {
            Vec3 v = from.lerp(to, k / 16.0);
            level.sendParticles(ParticleTypes.SQUID_INK, v.x, v.y, v.z, 1, 0.05, 0.05, 0.05, 0);
        }
    }

    // ---- Each tick ----

    static void tick(ServerPlayer p) {
        boolean worn = Relics.isWorn(p, Relics.SOOT_JAR.get());
        boolean any = false;
        for (Shape s : Shape.values()) if (held(p, s) > 0) any = true;
        if (!worn) {
            if (any) for (Shape s : Shape.values()) unmake(p, s, false);
            return;
        }
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (any && washed(p)) {
            for (Shape s : Shape.values()) unmake(p, s, false);
            level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1f, 1.2f);
            level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1, p.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
            return;
        }
        for (Shape s : new Shape[] {Shape.HAND, Shape.CLOUD})
            if (held(p, s) > 0 && p.getPersistentData().getLongOr(s.key() + UNTIL, 0L) <= now) unmake(p, s, true);
        if (held(p, Shape.WINGS) > 0) wings(p, now);
        if (held(p, Shape.CLOUD) > 0) cloud(p);
        if (p.tickCount % 20 == 0 && near(level, p.blockPosition())) {
            int have = soot(p);
            if (have < MOST) setSoot(p, have + 2);
        }
        trail(p, any, now);
        if (p.tickCount % 5 == 0) draw(p);
    }

    static boolean washed(ServerPlayer p) {
        if (p.isInWaterOrRain()) return true;
        var fluid = p.level().getFluidState(p.blockPosition());
        return !fluid.isEmpty() && !fluid.is(FluidTags.LAVA);
    }

    /** Something burning within 6 blocks: fire, a lit campfire, lava, or a burning creature. */
    static boolean near(ServerLevel level, BlockPos at) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-FILL_REACH, -3, -FILL_REACH), at.offset(FILL_REACH, 3, FILL_REACH))) {
            BlockState b = level.getBlockState(q);
            if (b.is(BlockTags.FIRE) || b.getFluidState().is(FluidTags.LAVA)) return true;
            if (b.is(BlockTags.CAMPFIRES) && b.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)) return true;
        }
        return !level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at).inflate(FILL_REACH), LivingEntity::isOnFire).isEmpty();
    }

    /** Wings: a glide when falling, and a flap every 2 seconds when you crouch in the air. */
    static void wings(ServerPlayer p, long now) {
        if (p.onGround() || p.isInWater() || p.getAbilities().flying) return;
        Vec3 v = p.getDeltaMovement(), look = p.getViewVector(1).multiply(1, 0, 1);
        if (look.lengthSqr() > 1e-4) look = look.normalize();
        double y = v.y;
        if (p.isShiftKeyDown() && p.getPersistentData().getLongOr(FLAP, 0L) <= now) {
            y = 0.6;
            p.getPersistentData().putLong(FLAP, now + 40);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.8f, 0.6f);
        } else if (y < -0.12) y = -0.12;
        Vec3 flat = new Vec3(v.x, 0, v.z).scale(0.98).add(look.scale(0.04));
        if (flat.length() > 0.9) flat = flat.normalize().scale(0.9);
        p.setDeltaMovement(flat.x, y, flat.z);
        p.fallDistance = 0;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
    }

    /** The Cloud: mobs inside lose their targets; players inside see only a little way. */
    static void cloud(ServerPlayer p) {
        ServerLevel level = p.level();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(CLOUD), e -> e != p && e.distanceTo(p) <= CLOUD)) {
            if (e instanceof Mob m && m.getTarget() != null) m.setTarget(null);
            if (e instanceof Player && p.tickCount % 20 == 0) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false), p);
        }
        if (p.tickCount % 3 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 25, CLOUD * 0.5, 1.5, CLOUD * 0.5, 0.005);
    }

    /** A black trail left on the ground for 30 seconds while any shape is up. */
    static void trail(ServerPlayer p, boolean any, long now) {
        Deque<Vec3> t = TRAILS.computeIfAbsent(p.getUUID(), u -> new ArrayDeque<>());
        if (any && p.onGround() && p.tickCount % 10 == 0) t.addLast(new Vec3(p.getX(), p.getY() + 0.05, p.getZ()));
        while (t.size() > TRAIL / 10) t.removeFirst();
        if (!any && p.tickCount % 10 == 0 && !t.isEmpty()) t.removeFirst();
        if (p.tickCount % 20 == 0) for (Vec3 v : t) p.level().sendParticles(ParticleTypes.SQUID_INK, v.x, v.y, v.z, 1, 0.15, 0, 0.15, 0);
    }

    static void draw(ServerPlayer p) {
        ServerLevel level = p.level();
        if (held(p, Shape.WINGS) > 0) {
            Vec3 side = p.getViewVector(1).multiply(1, 0, 1).yRot((float) Math.PI / 2).normalize();
            for (int k = 1; k <= 4; k++) for (int sgn = -1; sgn <= 1; sgn += 2)
                level.sendParticles(ParticleTypes.SMOKE, p.getX() + side.x * k * 0.4 * sgn, p.getY() + 1.4 + k * 0.08, p.getZ() + side.z * k * 0.4 * sgn, 1, 0.05, 0.05, 0.05, 0);
        }
        if (held(p, Shape.SHELL) > 0) {
            Vec3 f = p.getViewVector(1).multiply(1, 0, 1).normalize(), side = f.yRot((float) Math.PI / 2);
            for (int a = -1; a <= 1; a++) for (int h = 0; h < 3; h++)
                level.sendParticles(ParticleTypes.SQUID_INK, p.getX() + f.x * 1.2 + side.x * a, p.getY() + 0.3 + h, p.getZ() + f.z * 1.2 + side.z * a, 1, 0.1, 0.1, 0.1, 0);
        }
    }

    // ---- Harm ----

    /** The Shell takes harm from the front, and harm to a shape destroys that much soot. */
    static void hurt(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        float damage = event.getNewDamage();
        int shell = held(p, Shape.SHELL);
        Vec3 from = event.getSource().getSourcePosition();
        if (shell > 0 && from != null) {
            Vec3 to = from.subtract(p.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 1e-4 && to.normalize().dot(p.getViewVector(1).multiply(1, 0, 1).normalize()) > 0.3) {
                float taken = Math.min(damage, shell / 2f);
                event.setNewDamage(damage - taken);
                hold(p, Shape.SHELL, shell - (int) Math.ceil(taken * 2));
                p.level().playSound(null, p.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1f, 0.5f);
                return;
            }
        }
        int wings = held(p, Shape.WINGS);
        if (wings > 0 && !p.onGround()) hold(p, Shape.WINGS, wings - (int) Math.ceil(damage * 2));
    }
}
