package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Spear That Stirred the Sea (abyss-relics.md 27.8): Briah, held, unique. Point it down into empty air and hold, and
 * the drops from its point gather into an island up to 24 blocks away: a rough disc 7 across and 3 deep of salt-stone.
 * The first island of a real day is permanent; any more that day crumble after 2 minutes. It won't form within 8 blocks
 * of other ground, where it would trap something, or where its user may not build.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance: the hold (1.5 s), 24 blocks, 7 by 3, the 8-block gap, one
 * a day, 2 minutes.
 */
public final class SpearItem extends RelicItem {
    public static final int HOLD = 30, REACH = 24, RADIUS = 3, GAP = 8, BRIEF = 2400;
    static final String DAY = "darktorch_spear_day";

    /** The day's lasting island is spent even if its wielder dies: carry the day across. */
    static void cloned(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        long day = event.getOriginal().getPersistentData().getLongOr(DAY, -1L);
        if (day >= 0) event.getEntity().getPersistentData().putLong(DAY, day);
    }

    SpearItem(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.getXRot() < 30) return super.use(level, player, hand);
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int left) {
        if (!(entity instanceof ServerPlayer p) || !(level instanceof ServerLevel server)) return;
        int held = getUseDuration(stack, entity) - left;
        Vec3 at = where(server, p);
        Vec3 tip = p.getEyePosition().add(p.getViewVector(1).scale(1.5));
        if (held % 4 == 0) {
            server.sendParticles(ParticleTypes.DRIPPING_WATER, tip.x, tip.y, tip.z, 2, 0.05, 0.05, 0.05, 0);
            if (at != null) server.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 0.5, at.z, 6, 1.5, 0.2, 1.5, 0);
            server.playSound(null, tip.x, tip.y, tip.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4f, 1.6f + held / 60f);
        }
        if (held < HOLD) return;
        p.stopUsingItem();
        if (at == null || !raise(server, p, BlockPos.containing(at))) {
            server.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.4f);
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.spear_no"), true);
        }
    }

    /** Where the drops gather: along the look, up to 24 blocks, stopping short of anything in the way. */
    static Vec3 where(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double d = hit.getType() == HitResult.Type.MISS ? REACH : hit.getLocation().distanceTo(eye) - 2;
        if (d < 4) return null;
        return eye.add(look.scale(d));
    }

    /** Raises an island with its top at this block. False if it may not stand there. */
    public static boolean raise(ServerLevel level, ServerPlayer p, BlockPos top) {
        if (!clear(level, p, top)) return false;
        long today = System.currentTimeMillis() / 86_400_000L;
        boolean lasting = p.getPersistentData().getLongOr(DAY, -1L) != today;
        BlockState stone = (lasting ? Relics.SALT_STONE : Relics.BRIEF_SALT_STONE).get().defaultBlockState();
        RandomSource r = level.getRandom();
        for (int dy = 0; dy < 3; dy++) {
            double rad = RADIUS + 0.5 - dy * 1.1;
            for (int dx = -RADIUS; dx <= RADIUS; dx++)
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    double d = Math.hypot(dx, dz) + r.nextDouble() * 0.6;
                    if (d > rad) continue;
                    BlockPos q = top.offset(dx, -dy, dz);
                    if (level.getBlockState(q).canBeReplaced()) {
                        level.setBlock(q, stone, 3);
                        if (!lasting) level.scheduleTick(q, stone.getBlock(), BRIEF + r.nextInt(40));
                    }
                }
        }
        if (lasting) p.getPersistentData().putLong(DAY, today);
        level.sendParticles(ParticleTypes.CLOUD, top.getX() + 0.5, top.getY() + 1, top.getZ() + 0.5, 40, 2.5, 0.3, 2.5, 0.02);
        level.sendParticles(ParticleTypes.SPLASH, top.getX() + 0.5, top.getY() + 1, top.getZ() + 0.5, 60, 2.5, 0.3, 2.5, 0.1);
        level.playSound(null, top, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1.2f, 0.7f);
        return true;
    }

    /** Nothing within 8 blocks of where it would be, nobody in the way, and the user may build there. */
    static boolean clear(ServerLevel level, ServerPlayer p, BlockPos top) {
        int out = RADIUS + GAP;
        for (BlockPos q : BlockPos.betweenClosed(top.offset(-out, -2 - GAP, -out), top.offset(out, GAP, out))) {
            BlockState b = level.getBlockState(q);
            if (!b.isAir() && b.getFluidState().isEmpty()) return false;
        }
        if (!level.mayInteract(p, top) || !p.mayBuild()) return false;
        AABB space = new AABB(top).inflate(RADIUS + 0.5, 0, RADIUS + 0.5).expandTowards(0, -3, 0);
        return level.getEntities(null, space).isEmpty();
    }
}
