package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Slabs;
import darktorch.abyss.StarLife;
import darktorch.compat.Claims;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Caught Star: three flares, each burning everything near but its holder. Lava gives it back one; a star, all of them. */
public final class CaughtStarItem extends RelicItem {
    public static final int MOST = 3;
    private static final int COOLDOWN = 400;
    /** How far a flare reaches, how hard it burns (as lava does), and how near a star's face you must be to fill it, which is well inside its fire. */
    private static final double REACH = 8, FILL = 8;
    private static final float DAMAGE = 4;

    CaughtStarItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    static int charges(ItemStack stack) {
        return stack.getOrDefault(Relics.CHARGES, 0);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return charges(stack) < MOST;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * charges(stack) / MOST);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFB03A;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int left = charges(stack);
        if (left < MOST) {
            if (aimedAtStar(level, player)) {
                stack.set(Relics.CHARGES, MOST);
                level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1, 1.4f);
                return InteractionResult.SUCCESS;
            }
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.LAVA) && level.getFluidState(hit.getBlockPos()).isSource()
                    && level.mayInteract(player, hit.getBlockPos()) && level.getBlockState(hit.getBlockPos()).getBlock() instanceof BucketPickup lava) {
                if (level.isClientSide()) return InteractionResult.SUCCESS;
                // Dominion guards buckets themselves, and this isn't one.
                if (!Claims.mayTake(level, hit.getBlockPos(), player.getUUID())) return InteractionResult.FAIL;
                if (lava.pickupBlock(player, level, hit.getBlockPos(), level.getBlockState(hit.getBlockPos())).isEmpty()) return InteractionResult.FAIL;
                stack.set(Relics.CHARGES, left + 1);
                level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.PLAYERS, 1, 1.3f);
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        if (left <= 0) {
            level.playSound(player, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4f, 1.8f);
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer p) {
            flare(server, p);
            if (!p.hasInfiniteMaterials()) stack.set(Relics.CHARGES, left - 1);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        return InteractionResult.SUCCESS;
    }

    /** Looking at one of Chokmah's stars from near enough to reach out to it. */
    private static boolean aimedAtStar(Level level, Player player) {
        if (level.dimension() != Abyss.LEVEL) return false;
        AbyssMap map = AbyssLight.map(level);
        int slab = Slabs.slabAt((long) Math.floor(player.getX()), (long) Math.floor(player.getZ()));
        if (map == null || slab != AbyssMap.CHOKMAH) return false;
        Vec3 eye = Slabs.virtual(player.getEyePosition()), look = player.getLookAngle();
        AbyssMap.Star star = map.nearestStar(slab, eye.x, eye.y, eye.z, FILL + StarLife.GIANT);
        if (star == null) return false;
        // Only one that burns has any fire to give.
        StarLife.Now now = StarLife.now(map, star, level.getGameTime());
        if (now.stage().ordinal() > StarLife.Stage.GIANT.ordinal()) return false;
        double r = StarLife.radius(star, now);
        Vec3 to = new Vec3(star.x(), star.y(), star.z()).subtract(eye);
        double along = to.dot(look), off = Math.sqrt(Math.max(0, to.lengthSqr() - along * along));
        return along > 0 && to.length() - r < FILL && off < r + 0.5;
    }

    private static void flare(ServerLevel level, ServerPlayer by) {
        Vec3 at = by.position().add(0, 1, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, by.getBoundingBox().inflate(REACH), e -> e != by && AbyssRules.canHurt(e))) {
            if (e.getBoundingBox().getCenter().distanceTo(at) > REACH || e.fireImmune() || e.isAlliedTo(by)) continue;
            if (e instanceof Player other && !by.canHarmPlayer(other) || !Claims.mayAffect(level, by.blockPosition(), e.blockPosition())) continue;
            e.igniteForSeconds(15);
            e.hurtServer(level, level.damageSources().source(net.minecraft.world.damagesource.DamageTypes.LAVA, by), DAMAGE);
        }
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 30, 1.5, 0.8, 1.5, 0);
        for (int i = 0; i < 90; i++) {
            double t = i * 2.399963, y = 1 - 2 * (i + 0.5) / 90, r = Math.sqrt(1 - y * y);
            level.sendParticles(ParticleTypes.FLAME, at.x + Math.cos(t) * r * 2, at.y + y, at.z + Math.sin(t) * r * 2, 0, Math.cos(t) * r, y * 0.6, Math.sin(t) * r, 0.55);
        }
        RelicNet.burst(by, at, RelicNet.Burst.STAR);
        level.playSound(null, by.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 0.6f);
        level.playSound(null, by.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1, 0.7f);
    }
}
