package darktorch.king;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedStorms;
import java.util.ArrayList;
import java.util.HashMap;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What the King's fight needs from outside him: finding a fight from its Coffer or hall, keeping the hall fair, paying
 * the tenth at the Coffer, and the hall's own bolts, which a rod within 8 blocks grounds.
 */
public final class KingFight {
    private KingFight() {}

    /** The fights going on now, by their Coffer. */
    static final Map<BlockPos, KingOfTithes> FIGHTS = new HashMap<>();

    /** Calls him: after a Paltry offering (offering true) or a broken throne. Does nothing if he is already here. */
    static void summon(ServerLevel level, ThroneHall.Hall hall, BlockPos coffer, ServerPlayer by, boolean offering) {
        if (at(level, coffer) != null) return;
        boolean again = level.getBlockEntity(coffer) instanceof TitheCofferBlock.Coffer c && c.fought;
        KingOfTithes king = King.KING.get().create(level, EntitySpawnReason.TRIGGERED);
        if (king == null) return;
        king.start(level, hall, coffer, offering, again);
        level.addFreshEntity(king);
        FIGHTS.put(coffer.immutable(), king);
        if (level.getBlockEntity(coffer) instanceof TitheCofferBlock.Coffer c) {
            c.fought = true;
            c.setChanged();
        }
    }

    /** The King fighting in the hall of this Coffer, or null. */
    public static KingOfTithes at(ServerLevel level, BlockPos coffer) {
        KingOfTithes k = FIGHTS.get(coffer);
        if (k == null) return null;
        if (k.isRemoved() || k.level() != level) {
            FIGHTS.remove(coffer);
            return null;
        }
        return k;
    }

    /** The fight whose hall this is, or null. */
    static KingOfTithes around(ServerLevel level, Vec3 v) {
        for (KingOfTithes k : List.copyOf(FIGHTS.values()))
            if (!k.isRemoved() && k.level() == level && k.hall() != null && k.hall().inside(v)) return k;
        return null;
    }

    /** In a fight, the throne, dais, Coffer and channels can't be broken or filled. */
    static boolean protects(ServerLevel level, BlockPos pos) {
        KingOfTithes k = around(level, Vec3.atCenterOf(pos));
        return k != null && (k.hall().fixed(pos) || k.hall().channel(pos));
    }

    /** The King's Due sleeps for everyone in a hall while he fights there: its bolts would heal him. */
    static boolean sleepsDue(ServerPlayer p) {
        return around(p.level(), p.position()) != null;
    }

    /** Someone uses the Coffer in a fight: they pay the tenth if they stand there a second unhit. */
    public static void payStart(ServerPlayer p, BlockPos coffer) {
        KingOfTithes k = at(p.level(), coffer);
        if (k != null) k.beginPaying(p);
    }

    static void placed(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && protects(level, event.getPos())) event.setCanceled(true);
    }

    // ---- The hall's bolts ----

    /** A bolt marked on the floor, landing at a tick. */
    record Bolt(Vec3 at, long when, float damage, int shock, KingOfTithes from, int row) {}

    static final int ROD = 8;

    /** The nearest lightning rod within 8 blocks of a spot, or null. */
    static BlockPos rod(ServerLevel level, Vec3 at) {
        BlockPos on = BlockPos.containing(at), best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(on.offset(-ROD, -3, -ROD), on.offset(ROD, 6, ROD))) {
            double d = q.distSqr(on);
            if (d > ROD * ROD || d >= least || !level.getBlockState(q).is(BlockTags.LIGHTNING_RODS)) continue;
            least = d;
            best = q.immutable();
        }
        return best;
    }

    /**
     * Lands a bolt: grounded by a rod within reach, or striking the floor and everything within 2.5 blocks (full harm
     * within 1.5), and through water to everyone standing in it. The King himself takes none. Returns true if grounded.
     */
    static boolean land(ServerLevel level, Bolt b) {
        Vec3 at = b.at();
        BlockPos rod = rod(level, at);
        double top = at.y + 14;
        if (rod != null) {
            AbyssNet.bolt(level, new Vec3(rod.getX() + 0.5, top, rod.getZ() + 0.5), rod.getY() + 1, new Vec3(rod.getX() + 0.5, rod.getY() + 1, rod.getZ() + 0.5));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, rod.getX() + 0.5, rod.getY() + 0.9, rod.getZ() + 0.5, 24, 0.2, 0.3, 0.2, 0.3);
            level.playSound(null, rod, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.4f, 1.1f);
            return true;
        }
        AbyssNet.bolt(level, new Vec3(at.x, top, at.z), at.y, at);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.8f, 0.8f + level.getRandom().nextFloat() * 0.3f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 30, 0.8, 0.1, 0.8, 0.2);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.5, 4, 2.5), LivingEntity::isAlive)) {
            if (e instanceof KingOfTithes) continue;
            double d = Math.hypot(e.getX() - at.x, e.getZ() - at.z);
            if (d > 2.5) continue;
            shock(level, e, d <= 1.5 ? b.damage() : b.damage() * 0.3f, b.shock());
        }
        BlockPos under = BlockPos.containing(at.x, at.y - 0.4, at.z);
        if (wet(level, under) || wet(level, under.above())) conduct(level, b.from() != null ? b.from().hall() : null, b.damage() * 0.5f, 30);
        return false;
    }

    /** Harms and shocks one creature; Chesed's charged mobs are charged instead. */
    static void shock(ServerLevel level, LivingEntity e, float damage, int shock) {
        if (e instanceof darktorch.abyss.mob.ChesedMobs.Charged c) {
            c.charge();
            return;
        }
        if (e instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator())) return;
        if (shock > 0 && e instanceof net.minecraft.world.entity.player.Player && !darktorch.relic.ThunderBand.shields(e))
            e.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, shock, 0, false, false, true));
        e.setInvulnerableTime(0);
        e.hurtServer(level, level.damageSources().lightningBolt(), damage);
    }

    /** All the water in a hall is live: everyone standing in it is struck. */
    static void conduct(ServerLevel level, ThroneHall.Hall hall, float damage, int shock) {
        if (hall == null) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, hall.space(), LivingEntity::isAlive)) {
            if (e instanceof KingOfTithes || !inWater(level, e)) continue;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + 0.3, e.getZ(), 10, 0.3, 0.1, 0.3, 0.2);
            shock(level, e, damage, shock);
        }
    }

    static boolean inWater(ServerLevel level, LivingEntity e) {
        return wet(level, e.blockPosition()) || wet(level, e.blockPosition().below()) && e.onGround() && e.getY() - e.getBlockY() < 0.05;
    }

    static boolean wet(ServerLevel level, BlockPos pos) {
        return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);
    }

    /** A rod the Sweep crosses melts. */
    static void melt(ServerLevel level, BlockPos rod) {
        BlockState b = level.getBlockState(rod);
        if (!b.is(BlockTags.LIGHTNING_RODS)) return;
        level.removeBlock(rod, false);
        level.sendParticles(ParticleTypes.LAVA, rod.getX() + 0.5, rod.getY() + 0.5, rod.getZ() + 0.5, 6, 0.2, 0.3, 0.2, 0);
        level.sendParticles(ParticleTypes.SMOKE, rod.getX() + 0.5, rod.getY() + 0.5, rod.getZ() + 0.5, 12, 0.2, 0.4, 0.2, 0.02);
        level.playSound(null, rod, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1f, 0.8f);
    }

    // ---- Hearts taken for an unpaid tenth ----

    static final net.minecraft.resources.Identifier TENTH = darktorch.DarkTorchMod.id("king_tenth");

    /**
     * Takes or gives back hearts of maximum health. The change is never saved with the player, so it comes back by
     * itself on death, on leaving the game and after a crash, and at the fight's end it is taken off.
     */
    static void hearts(ServerPlayer p, int taken) {
        var health = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (health == null) return;
        health.removeModifier(TENTH);
        if (taken > 0) health.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(TENTH, -2.0 * taken, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    static void say(List<ServerPlayer> to, String key) {
        for (ServerPlayer p : to) p.sendOverlayMessage(Component.translatable(key));
    }

    static List<ServerPlayer> players(ServerLevel level, List<UUID> ids) {
        List<ServerPlayer> out = new ArrayList<>();
        for (UUID id : ids) if (level.getServer().getPlayerList().getPlayer(id) instanceof ServerPlayer p) out.add(p);
        return out;
    }
}
