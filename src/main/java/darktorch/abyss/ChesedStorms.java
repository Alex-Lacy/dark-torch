package darktorch.abyss;

import darktorch.DarkFluids;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.ChesedMobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * What Chesed's weather does: rain that heals, storms that strike, and the one death it forgives you. Bolts are the
 * Abyss's own, not the game's lightning. Each falls a second after its mark, straight down, and hits everything in its line.
 */
public final class ChesedStorms {
    private ChesedStorms() {}

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);
    /** The lightning's hold on you: wings and elytra lock shut. */
    public static final DeferredHolder<MobEffect, MobEffect> SHOCKED = EFFECTS.register("shocked", () -> new Plain(MobEffectCategory.HARMFUL, 0xBFE6FF));
    /** What Binah's angel lays on you: no jumping, and no wings (the wings are {@link darktorch.warden.Grounding}'s business). */
    public static final DeferredHolder<MobEffect, MobEffect> WEIGHED = EFFECTS.register("weighed", () -> new Plain(MobEffectCategory.HARMFUL, 0xF2EDD9).addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH, DarkTorchMod.id("weighed"), -1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** Shown while Chesed has no second mercy for you yet. */
    public static final DeferredHolder<MobEffect, MobEffect> MERCY_SPENT = EFFECTS.register("mercy_spent", () -> new Plain(MobEffectCategory.NEUTRAL, 0x4C6C9A));

    /** Oil on your wings: they can't lift you till it's gone, or washed off. */
    public static final DeferredHolder<MobEffect, MobEffect> OILED = EFFECTS.register("oiled", ChesedOil.Slick::new);
    /** The sweet air over a lotus pool: slow, and no use to wings. */
    public static final DeferredHolder<MobEffect, MobEffect> HEAVY_AIR = EFFECTS.register("heavy_air", LotusHeartBlock.Heavy::new);

    private static final class Plain extends MobEffect {
        Plain(MobEffectCategory category, int colour) {
            super(category, colour);
        }
    }

    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "ores"));
    /** From mark to bolt; how long a shock holds you; how long until Chesed forgives again. */
    private static final int WARNING = 20, SHOCK = 60, MERCY = 12_000;
    /** How far a rod reaches, and how deep an island a bolt runs through. */
    private static final int ROD = 8, THROUGH = 70;
    private static final String SPENT = "darktorch_mercy_until";

    /** A bolt on its way: where, from what height, and when it lands. */
    private record Strike(double x, double top, double z, long at, boolean storm) {}

    private static final Map<ServerLevel, List<Strike>> COMING = new java.util.WeakHashMap<>();
    private static final Map<UUID, Long> NEXT = new HashMap<>();

    static void clear(ServerLevel level) {
        COMING.remove(level);
        NEXT.clear();
        RESTS.clear();
        CALLERS.clear();
        TETHERED.clear();
        SPARKS.clear();
        darktorch.abyss.mob.Unicorn.clear();
    }

    // ---- Each tick ----

    static void tick(ServerLevel level) {
        skitter(level);
        List<Strike> coming = COMING.get(level);
        if (coming == null || coming.isEmpty()) return;
        long now = level.getGameTime();
        List<Strike> land = new ArrayList<>();
        for (Iterator<Strike> it = coming.iterator(); it.hasNext();) {
            Strike s = it.next();
            if (s.at <= now) {
                land.add(s);
                it.remove();
            } else if (now % 2 == 0) mark(level, s);
        }
        for (Strike s : land) strike(level, s);
    }

    /** One player's weather: what falls on them, what's aimed at them, and what they can hear. */
    static void around(ServerLevel level, AbyssMap map, ServerPlayer p) {
        long now = level.getGameTime();
        double x = Slabs.virtual(p.position()).x, z = Slabs.virtual(p.position()).z;
        if ((now + p.getId()) % 20 == 0) rain(level, map, p);
        if ((now + p.getId()) % 45 == 0) frogs(level, map, p, x, z);
        stands(level, map, p);
        ChesedBeasts.tick(level, map, p);
        if (p.isCreative()) return;
        long next = NEXT.getOrDefault(p.getUUID(), 0L);
        if (now < next) return;
        RandomSource r = level.getRandom();
        for (AbyssMap.Storm s : map.storms(AbyssMap.CHESED, now, x, p.getY(), z, 1)) {
            if (!s.over(x, p.getY(), z)) continue;
            boolean flying = !p.onGround() && (p.getAbilities().flying || p.isFallFlying());
            volley(level, p, s);
            NEXT.put(p.getUUID(), now + (flying ? 60 + r.nextInt(41) : 100 + r.nextInt(61)));
            return;
        }
        // A standing thunderhead throws one bolt at whatever passes under it.
        for (AbyssMap.Island i : AbyssWeather.islands(map, x, p.getY(), z, 1)) {
            if (i.kind() != AbyssMap.Kind.THUNDER) continue;
            int[] c = AbyssMap.column(i, x, z);
            if (c == null || p.getY() > c[1] || p.getY() < c[1] - 48) continue;
            // Not in the calm of a storm's eye.
            if (map.calm(x, p.getY(), z)) break;
            aim(level, p.getX(), c[1] - 0.5, p.getZ(), true);
            NEXT.put(p.getUUID(), now + 80);
            return;
        }
        NEXT.put(p.getUUID(), now + 10);
    }

    /** Three to five bolts: one where you are, the rest along the way you're going and to either side of it, and one for something else out there. */
    private static void volley(ServerLevel level, ServerPlayer p, AbyssMap.Storm s) {
        RandomSource r = level.getRandom();
        Vec3 go = p.getKnownMovement().multiply(1, 0, 1);
        if (go.lengthSqr() < 0.0025) go = Vec3.directionFromRotation(0, r.nextFloat() * 360).scale(0.12);
        Vec3 on = go.normalize(), side = new Vec3(-on.z, 0, on.x);
        double pace = Math.max(0.2, go.length()) * WARNING;
        aim(level, p.getX(), s.y(), p.getZ(), true);
        // A Chashmal's tether brings the whole volley down on whoever's on the end of it.
        boolean held = TETHERED.getOrDefault(p.getUUID(), 0L) > level.getGameTime();
        BlockPos lure = held ? null : near(level, p.blockPosition(), StormlightBlock.LURES, b -> b.is(AbyssBlocks.STORMLIGHT.get()));
        // The King's Favour, at its second strength, halves what is aimed at you.
        int more = 2 + r.nextInt(3);
        if (darktorch.king.KingsDue.favour(p) >= 2) more = (more + 1) / 2 - 1;
        for (int k = 0, n = more; k < n; k++) {
            if (held || lure != null && k == 0) {
                aim(level, held ? p.getX() : lure.getX() + 0.5, s.y(), held ? p.getZ() : lure.getZ() + 0.5, true);
                continue;
            }
            double ahead = pace * (0.8 + k * 0.7), out = (k % 2 == 0 ? 1 : -1) * (k == 0 ? 0.4 : 2.5 + r.nextDouble() * 3);
            aim(level, p.getX() + on.x * ahead + side.x * out, s.y(), p.getZ() + on.z * ahead + side.z * out, true);
        }
        var others = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), m -> m instanceof Enemy && m.isAlive());
        if (!others.isEmpty()) {
            Mob m = others.get(r.nextInt(others.size()));
            aim(level, m.getX(), s.y(), m.getZ(), true);
        }
        level.playSound(null, p.getX() + r.nextInt(21) - 10, p.getY() + 20, p.getZ() + r.nextInt(21) - 10, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.2f, 0.5f + r.nextFloat() * 0.2f);
    }

    /** Marks a column; the bolt lands a second later. */
    public static void aim(ServerLevel level, double x, double top, double z, boolean storm) {
        Strike s = new Strike(x, top, z, level.getGameTime() + WARNING, storm);
        COMING.computeIfAbsent(level, l -> new ArrayList<>()).add(s);
        mark(level, s);
        level.playSound(null, x, landing(level, s) + 1, z, SoundEvents.CREEPER_PRIMED, SoundSource.WEATHER, 0.7f, 1.9f);
    }

    private static void mark(ServerLevel level, Strike s) {
        double y = landing(level, s) + 1.05;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, s.x, y, s.z, 9, 0.6, 0.05, 0.6, 0.02);
        // In the air the mark is the whole line of it.
        for (ServerPlayer p : level.players())
            if (Math.hypot(p.getX() - s.x, p.getZ() - s.z) < 24 && p.getY() > y + 3 && p.getY() < s.top) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, s.x, p.getY() + 1, s.z, 6, 0.05, 3, 0.05, 0);
    }

    /** The height of the block a bolt lands on, or well below everything if there's none. */
    private static int landing(ServerLevel level, Strike s) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(s.x, s.top, s.z);
        if (!AbyssRules.ready(level, pos)) return (int) s.top - 160;
        // A storm that was called comes in under the circle's roof.
        for (BlockPos rod : CALLERS.values()) if (Math.hypot(rod.getX() + 0.5 - s.x, rod.getZ() + 0.5 - s.z) < 5 && s.top > rod.getY() + 4) pos.setY(rod.getY() + 3);
        for (int k = 0; k < 160; k++, pos.move(0, -1, 0)) {
            BlockState b = level.getBlockState(pos);
            if (!b.isAir() && (!b.getCollisionShape(level, pos).isEmpty() || !b.getFluidState().isEmpty())) return pos.getY();
        }
        return pos.getY();
    }

    // ---- Where one lands ----

    private static void strike(ServerLevel level, Strike s) {
        if (!AbyssRules.ready(level, BlockPos.containing(s.x, s.top, s.z))) return;
        int ground = landing(level, s);
        BlockPos on = BlockPos.containing(s.x, ground, s.z);
        // In a circle someone has called a storm to, no rod works.
        Vec3 v = Slabs.virtual(new Vec3(s.x, ground + 1, s.z));
        AbyssMap map = AbyssLight.map(level);
        boolean called = map != null && map.raging(level.getGameTime(), v.x, v.y, v.z);
        BlockPos rod = called ? null : rod(level, on);
        // Nehushtan draws bolts from twice as far as a rod.
        if (rod == null && !called) rod = darktorch.relic.NehushtanBlock.nearest(level, on);
        if (rod != null) {
            BlockState b = level.getBlockState(rod);
            AbyssNet.bolt(level, new Vec3(rod.getX() + 0.5, s.top, rod.getZ() + 0.5), rod.getY() + 1);
            noise(level, Vec3.atCenterOf(rod));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, rod.getX() + 0.5, rod.getY() + 0.9, rod.getZ() + 0.5, 24, 0.2, 0.3, 0.2, 0.3);
            if (b.getBlock() instanceof LightningRodBlock l) l.onLightningStrike(b, level, rod);
            darktorch.relic.ThunderBand.struck(level, rod);
            return;
        }
        AbyssNet.bolt(level, new Vec3(s.x, s.top, s.z), ground + 1);
        // When it's pouring down, not every bolt has its own thunder.
        if (s.storm || !called || level.getRandom().nextInt(3) == 0) noise(level, new Vec3(s.x, ground + 1, s.z));
        level.sendParticles(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.FLASH, 0xFFBFD8FF), s.x, ground + 1.5, s.z, 1, 0, 0, 0, 0);
        boolean water = !level.getFluidState(on).isEmpty(), land = !level.getBlockState(on).isAir() && !water, hit = false;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(s.x - 3, ground - 0.5, s.z - 3, s.x + 3, s.top, s.z + 3), LivingEntity::isAlive)) {
            double d = Math.hypot(e.getX() - s.x, e.getZ() - s.z);
            if (d > 3) continue;
            hit = true;
            jolt(level, e, d <= 1.5 ? 9 : 3);
        }
        if (water) for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(on).inflate(8), LivingEntity::isAlive))
            if (!level.getFluidState(e.blockPosition()).isEmpty()) jolt(level, e, 5);
        if (land) {
            through(level, on);
            if (s.storm) for (int k = 0, n = 1 + level.getRandom().nextInt(3); k < n; k++) SPARKS.computeIfAbsent(level, l -> new ArrayList<>()).add(new Spark(new Vec3(s.x, ground + 1.1, s.z), level.getGameTime() + 100 + level.getRandom().nextInt(80)));
        }
        // The Omer, carried near where it lands, makes manna twice as likely.
        if (s.storm && land && !hit && level.getRandom().nextInt(omer(level, on) ? 30 : 60) == 0) manna(level, on.above());
    }

    /** The charge runs down through wet stone and off the island's underside, and jumps from any ore it meets on the way. */
    private static void through(ServerLevel level, BlockPos on) {
        BlockPos.MutableBlockPos under = on.mutable();
        int deep = 0;
        while (deep < THROUGH && !level.getBlockState(under).isAir()) {
            under.move(0, -1, 0);
            deep++;
        }
        if (deep < THROUGH) {
            Vec3 out = Vec3.atCenterOf(under);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, out.x, out.y, out.z, 20, 1.5, 0.3, 1.5, 0.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(under).inflate(5, 0, 5).expandTowards(0, -5, 0), LivingEntity::isAlive)) {
                AbyssNet.bolt(level, out, e.getY() + e.getBbHeight() * 0.5, e.position());
                jolt(level, e, 5);
            }
        }
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || Math.hypot(p.getX() - on.getX(), p.getZ() - on.getZ()) > 32 || p.getY() > on.getY() + 4 || p.getY() < on.getY() - THROUGH) continue;
            for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-3, -2, -3), p.blockPosition().offset(3, 4, 3)))
                if (level.getBlockState(q).is(ORES) && q.distToCenterSqr(p.getX(), p.getY() + 1, p.getZ()) < 12) {
                    AbyssNet.bolt(level, Vec3.atCenterOf(q), p.getY() + 1, p.position());
                    jolt(level, p, 5);
                    break;
                }
        }
    }

    /** Brings one bolt straight down with no mark, for whatever gives its own warning. */
    static void call(ServerLevel level, double x, double top, double z) {
        strike(level, new Strike(x, top, z, level.getGameTime(), false));
    }

    /** Who a Chashmal has hold of, and until when. */
    private static final Map<UUID, Long> TETHERED = new HashMap<>();

    public static void tether(Player p, int ticks) {
        TETHERED.put(p.getUUID(), p.level().getGameTime() + ticks);
    }

    // ---- What's left where one landed ----

    /** A mote of charge, running about where a bolt landed until it goes out or a frog has it. */
    private static final class Spark {
        private Vec3 at;
        private final long until;

        Spark(Vec3 at, long until) {
            this.at = at;
            this.until = until;
        }
    }

    private static final Map<ServerLevel, List<Spark>> SPARKS = new java.util.WeakHashMap<>();

    private static void skitter(ServerLevel level) {
        List<Spark> all = SPARKS.get(level);
        if (all == null || all.isEmpty() || level.getGameTime() % 2 != 0) return;
        RandomSource r = level.getRandom();
        all.removeIf(s -> s.until < level.getGameTime());
        for (Spark s : all) {
            Vec3 to = s.at.add(r.nextGaussian() * 0.28, 0, r.nextGaussian() * 0.28);
            BlockPos p = BlockPos.containing(to);
            if (!AbyssRules.ready(level, p)) continue;
            // It keeps to the ground, up and down a step, and turns back at a wall or an edge.
            for (int up = 1; up >= -1; up--) if (level.getBlockState(p.above(up)).getCollisionShape(level, p.above(up)).isEmpty() && !level.getBlockState(p.above(up - 1)).getCollisionShape(level, p.above(up - 1)).isEmpty()) {
                s.at = new Vec3(to.x, p.getY() + up + 0.1, to.z);
                break;
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, s.at.x, s.at.y, s.at.z, 2, 0.05, 0.05, 0.05, 0.01);
        }
    }

    /** The nearest spark to a frog, and whether it's near enough to be eaten, in which case it is. */
    public static Vec3 spark(ServerLevel level, Vec3 from, double reach, double mouth) {
        List<Spark> all = SPARKS.getOrDefault(level, List.of());
        Spark best = null;
        for (Spark s : all) if (s.at.distanceTo(from) < reach && (best == null || s.at.distanceToSqr(from) < best.at.distanceToSqr(from))) best = s;
        if (best == null) return null;
        if (best.at.distanceTo(from) < mouth) all.remove(best);
        return best.at;
    }

    public static void spark(ServerLevel level, Vec3 at) {
        SPARKS.computeIfAbsent(level, l -> new ArrayList<>()).add(new Spark(at, level.getGameTime() + 180));
    }

    /** What a bolt does to something: hurts and locks a player's wings, charges one of Chesed's own. */
    public static void jolt(ServerLevel level, LivingEntity e, float damage) {
        if (e instanceof ChesedMobs.Charged c) {
            c.charge();
            return;
        }
        if (!AbyssRules.canHurt(e)) return;
        // The Thunder Band takes the Shock, and the wings stay open.
        if (e instanceof Player && !darktorch.relic.ThunderBand.shields(e)) e.addEffect(new MobEffectInstance(SHOCKED, SHOCK, 0, false, false, true));
        e.hurtServer(level, level.damageSources().lightningBolt(), damage);
    }

    private static void noise(ServerLevel level, Vec3 at) {
        float pitch = 0.8f + level.getRandom().nextFloat() * 0.3f;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.6f, pitch);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.2f, pitch);
    }

    /** The nearest rod to where a bolt would land. */
    public static BlockPos rod(ServerLevel level, BlockPos on) {
        return near(level, on, ROD, b -> b.is(BlockTags.LIGHTNING_RODS));
    }

    /** A bolt from one place to a rod, which takes it and is none the worse. */
    public static void grounds(ServerLevel level, Vec3 from, BlockPos rod) {
        BlockState b = level.getBlockState(rod);
        AbyssNet.bolt(level, from, rod.getY() + 1, Vec3.atCenterOf(rod));
        level.playSound(null, rod, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.8f, 1.6f);
        if (b.getBlock() instanceof LightningRodBlock l) l.onLightningStrike(b, level, rod);
    }

    static BlockPos near(ServerLevel level, BlockPos on, int reach, java.util.function.Predicate<BlockState> is) {
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(on.offset(-reach, -reach, -reach), on.offset(reach, reach, reach))) {
            double d = q.distSqr(on);
            if (d > reach * reach || d >= least || !AbyssRules.ready(level, q) || !is.test(level.getBlockState(q))) continue;
            least = d;
            best = q.immutable();
        }
        return best;
    }

    /** Whether anyone within 24 blocks of where a bolt struck carries the Omer. */
    private static boolean omer(ServerLevel level, BlockPos at) {
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(Vec3.atCenterOf(at)) < 24 * 24 && darktorch.relic.Relics.carries(p, darktorch.relic.Relics.OMER.get())) return true;
        return false;
    }

    private static void manna(ServerLevel level, BlockPos at) {
        BlockState manna = AbyssBlocks.MANNA_BLOCK.get().defaultBlockState();
        if (!level.getBlockState(at).canBeReplaced() || !level.getFluidState(at).isEmpty() || !manna.canSurvive(level, at)) return;
        level.setBlock(at, manna, Block.UPDATE_ALL);
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 1.4f);
    }

    /** A storm creeper's crater: the charge jumps to everything near, and the little cloud over it throws three more bolts. */
    static void exploded(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getExplosion().getDirectSourceEntity() instanceof ChesedMobs.StormCreeper c) || !c.charged()) return;
        Vec3 at = c.position().add(0, 1, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(8), e -> e != c && e.isAlive())) {
            AbyssNet.bolt(level, at, e.getY() + 1, e.position());
            jolt(level, e, 4);
        }
        RandomSource r = level.getRandom();
        for (int k = 0; k < 3; k++)
            COMING.computeIfAbsent(level, l -> new ArrayList<>()).add(new Strike(at.x + r.nextInt(9) - 4, at.y + 10, at.z + r.nextInt(9) - 4, level.getGameTime() + 50 + k * 45, false));
    }

    // ---- Honi's Circle ----

    private static final Map<BlockPos, Long> RESTS = new HashMap<>();
    /** Who's standing in a circle with a storm on it, and where. It's over if they step out. */
    private static final Map<UUID, BlockPos> CALLERS = new HashMap<>();
    /** How long a called storm lasts, and how long before the same circle will call another. */
    private static final int RAGES = 2400, HOUR = 72_000;
    /** The chance each tick, at its height, of a bolt round the circle and of one inside it. */
    private static final double ROUND = 0.2, WITHIN = 0.05;

    /** Someone touches a circle's rod with a shard. Whether it was a circle's rod, and whether anything came of it. */
    static net.minecraft.world.InteractionResult call(ServerPlayer p, BlockPos rod) {
        ServerLevel level = p.level();
        if (level.dimension() != Abyss.LEVEL || AbyssRules.slab(p) != AbyssMap.CHESED) return net.minecraft.world.InteractionResult.PASS;
        AbyssMap map = AbyssLight.map(level);
        Vec3 v = Slabs.virtual(Vec3.atCenterOf(rod));
        boolean circle = AbyssWeather.islands(map, v.x, v.y, v.z, 1).stream().anyMatch(i -> i.kind() == AbyssMap.Kind.SHRINE && Math.hypot(i.x() - v.x, i.z() - v.z) < 2 && Math.abs(i.y() - v.y) < 5);
        if (!circle) return net.minecraft.world.InteractionResult.PASS;
        long now = level.getGameTime();
        if (RESTS.getOrDefault(rod, 0L) > now) {
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chesed.honi_still"), true);
            return net.minecraft.world.InteractionResult.FAIL;
        }
        RESTS.put(rod.immutable(), now + HOUR);
        CALLERS.put(p.getUUID(), rod.immutable());
        rage(level, map, rod, now + RAGES);
        AbyssNet.bolt(level, Vec3.atCenterOf(rod).add(0, 34, 0), rod.getY() + 1);
        noise(level, Vec3.atCenterOf(rod));
        p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chesed.honi"), true);
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    /** The chest that holds a storm, by its loot table under chests/. */
    public static final String STORM_CHEST = "chesed_storm_chest";
    /** How long the storm it looses lasts, in ticks. */
    public static final int STORM_CHEST_RAGES = 600;

    /** Opening a chest that holds a storm looses it on the spot, once: the table is gone after the first look. */
    static void opened(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        if (!(level.getBlockEntity(event.getPos()) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c)) return;
        var table = c.getLootTable();
        if (table == null || !table.identifier().equals(darktorch.DarkTorchMod.id("chests/" + STORM_CHEST))) return;
        loose(level, event.getPos(), STORM_CHEST_RAGES);
    }

    /** A storm over this place for so long, as a circle's or a chest's. */
    public static void loose(ServerLevel level, BlockPos at, int ticks) {
        rage(level, AbyssLight.map(level), at, level.getGameTime() + ticks);
        AbyssNet.bolt(level, Vec3.atCenterOf(at).add(0, 34, 0), at.getY() + 1);
        noise(level, Vec3.atCenterOf(at));
    }

    private static void rage(ServerLevel level, AbyssMap map, BlockPos rod, long until) {
        Vec3 v = Slabs.virtual(Vec3.atCenterOf(rod));
        map.call(v.x, v.y, v.z, until);
        AbyssNet.Call call = new AbyssNet.Call(v.x, v.y, v.z, until);
        for (ServerPlayer q : level.players()) if (q.connection.hasChannel(AbyssNet.Call.TYPE)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q, call);
    }

    /** Stepping out of the circle ends the storm you called to it. */
    private static void stands(ServerLevel level, AbyssMap map, ServerPlayer p) {
        BlockPos rod = CALLERS.get(p.getUUID());
        if (rod == null) return;
        Vec3 v = Slabs.virtual(Vec3.atCenterOf(rod));
        if (!map.raging(level.getGameTime(), v.x, v.y, v.z)) {
            CALLERS.remove(p.getUUID());
            return;
        }
        if (p.isAlive() && Math.hypot(p.getX() - rod.getX() - 0.5, p.getZ() - rod.getZ() - 0.5) < 6.5 && Math.abs(p.getY() - rod.getY()) < 8) {
            pour(level, rod);
            return;
        }
        CALLERS.remove(p.getUUID());
        rage(level, map, rod, level.getGameTime() - 1);
    }

    /**
     * What a called storm throws besides its volleys: bolt after bolt all round the circle, and one inside it every couple of seconds.
     * It builds for the first ten seconds. The ones inside are never aimed at anybody, so there's always somewhere to stand.
     */
    private static void pour(ServerLevel level, BlockPos rod) {
        RandomSource r = level.getRandom();
        double x = rod.getX() + 0.5, z = rod.getZ() + 0.5, top = rod.getY() + 34, swell = Math.clamp((level.getGameTime() - RESTS.getOrDefault(rod, 0L) + HOUR) / 200.0, 0.3, 1);
        if (r.nextDouble() < swell * ROUND) {
            double a = r.nextDouble() * Math.PI * 2, d = 7.5 + 9 * r.nextDouble();
            COMING.computeIfAbsent(level, l -> new ArrayList<>()).add(new Strike(x + Math.cos(a) * d, top, z + Math.sin(a) * d, level.getGameTime() + WARNING, false));
        }
        if (r.nextDouble() < swell * WITHIN) {
            double a = r.nextDouble() * Math.PI * 2, d = 5 * Math.sqrt(r.nextDouble()), sx = x + Math.cos(a) * d, sz = z + Math.sin(a) * d;
            for (ServerPlayer q : level.players()) if (Math.hypot(q.getX() - sx, q.getZ() - sz) < 3.2) return;
            aim(level, sx, top, sz, true);
        }
    }

    // ---- Rain ----

    /** Drizzle heals only creatures, slowly. A downpour heals everyone. Both put out fire and wash off oil. Oil heals as a downpour does, and sticks. */
    private static void rain(ServerLevel level, AbyssMap map, ServerPlayer p) {
        long now = level.getGameTime();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40), LivingEntity::isAlive)) {
            Vec3 v = Slabs.virtual(e.position());
            AbyssWeather.Rain rain = AbyssWeather.on(map, now, v.x, e.getY() + 1, v.z);
            if (rain == AbyssWeather.Rain.NONE) continue;
            if (rain == AbyssWeather.Rain.OIL) {
                if (!darktorch.fight.AtBay.shut(e, false)) e.heal(1);
                ChesedOil.anoint(e, ChesedOil.COLUMN);
                continue;
            }
            e.clearFire();
            ChesedOil.wash(e);
            if (rain == AbyssWeather.Rain.DOWNPOUR) {
                if (!darktorch.fight.AtBay.shut(e, false)) e.heal(1);
            } else if (!(e instanceof Player) && now / 20 % 4 == 0) e.heal(1);
        }
    }

    /** The frogs sing by every pool, and stop half a minute before a storm gets there. */
    private static void frogs(ServerLevel level, AbyssMap map, ServerPlayer p, double x, double z) {
        long now = level.getGameTime();
        if (!map.storms(AbyssMap.CHESED, now, x, p.getY(), z, 6).isEmpty() || !map.storms(AbyssMap.CHESED, now + AbyssWeather.HUSH, x, p.getY(), z, 6).isEmpty()) return;
        RandomSource r = level.getRandom();
        for (AbyssMap.Island i : AbyssWeather.islands(map, x, p.getY(), z, 24)) {
            if (i.kind() == AbyssMap.Kind.ICE || i.kind() == AbyssMap.Kind.SCAR || Math.abs(i.y() - p.getY()) > 20) continue;
            Vec3 at = p.position().add((i.x() - x) * 0.7 + r.nextInt(15) - 7, i.y() - p.getY(), (i.z() - z) * 0.7 + r.nextInt(15) - 7);
            for (int k = 0; k < 2; k++) level.playSound(null, at.x + r.nextInt(9) - 4, at.y, at.z + r.nextInt(9) - 4, SoundEvents.FROG_AMBIENT, SoundSource.AMBIENT, 0.8f, 0.8f + r.nextFloat() * 0.6f);
            return;
        }
    }

    // ---- What's held against you, and what isn't ----

    /** While you're shocked nothing holds you up. */
    static void grounded(ServerPlayer p) {
        if (!p.hasEffect(SHOCKED) || p.isCreative()) return;
        drop(p);
        if (p.tickCount % 3 == 0) p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 2, 0.4, 0.5, 0.4, 0.05);
    }

    /** Shuts whatever is holding someone up. */
    static void drop(Player p) {
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }

    /** The first blow that would kill you in Chesed doesn't. It never answers the void or a command. */
    static void mercy(LivingDamageEvent.Pre event) {
        // The Quality of Mercy carries Chesed's mercy anywhere, on the same ten minutes.
        if (!(event.getEntity() instanceof ServerPlayer p) || Eden.ate(p, Eden.Tree.KNOWLEDGE)) return;
        boolean here = p.level().dimension() == Abyss.LEVEL && AbyssRules.slab(p) == AbyssMap.CHESED;
        if (!here && !darktorch.relic.Relics.isWorn(p, darktorch.relic.Relics.QUALITY_OF_MERCY.get())) return;
        if (event.getNewDamage() < p.getHealth() || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        // The King's smiting for an insult: his floor's mercy doesn't answer it.
        if (darktorch.king.Tithes.smiting(p)) return;
        long now = p.level().getGameTime();
        if (p.getPersistentData().getLongOr(SPENT, 0) > now) return;
        spend(p);
        event.setNewDamage(Math.max(0, p.getHealth() - 1));
        p.fallDistance = 0;
        p.setInvulnerableTime(40);
        ServerLevel level = p.level();
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 0.8, 0.5, 0.12);
        level.sendParticles(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.FLASH, 0xFFBFD8FF), p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.5f, 1.4f);
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2f, 0.7f);
        p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.chesed.mercy"), true);
    }

    /** Uses up someone's mercy, as if it had just saved them. */
    public static void spend(ServerPlayer p) {
        // The King's Favour brings it back in half the time.
        int wait = darktorch.king.KingsDue.favour(p) >= 1 ? MERCY / 2 : MERCY;
        p.getPersistentData().putLong(SPENT, p.level().getGameTime() + wait);
        p.addEffect(new MobEffectInstance(MERCY_SPENT, wait, 0, false, false, true));
    }

    /** Takes Chesed's mercy away from someone for so long, whatever they had left to wait. */
    public static void withdraw(ServerPlayer p, int ticks) {
        long until = p.level().getGameTime() + ticks;
        if (p.getPersistentData().getLongOr(SPENT, 0) >= until) return;
        p.getPersistentData().putLong(SPENT, until);
        p.addEffect(new MobEffectInstance(MERCY_SPENT, ticks, 0, false, false, true));
    }

    /** Gives it back. */
    public static void restore(ServerPlayer p) {
        p.getPersistentData().remove(SPENT);
        p.removeEffect(MERCY_SPENT);
    }

    static void leftChesed(ServerPlayer p) {
        if (p.hasEffect(MERCY_SPENT) && !darktorch.relic.Relics.isWorn(p, darktorch.relic.Relics.QUALITY_OF_MERCY.get())) p.removeEffect(MERCY_SPENT);
    }

    /** Whether water of any kind stands at a spot. */
    static boolean wet(ServerLevel level, BlockPos pos) {
        var f = level.getFluidState(pos);
        return f.is(net.minecraft.tags.FluidTags.WATER) || f.getType() == DarkFluids.DARK_WATER.get();
    }
}
