package darktorch.abyss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Lightning you can hold: used, it's spent, and one bolt goes where you're looking. */
public class ChashmalShardItem extends Item {
    private static final double REACH = 24;
    private static final float DAMAGE = 10;

    public ChashmalShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(net.minecraft.tags.BlockTags.LIGHTNING_RODS)) return InteractionResult.PASS;
        if (!(context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer p)) return context.getLevel().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        InteractionResult called = ChesedStorms.call(p, context.getClickedPos());
        if (called == InteractionResult.SUCCESS) context.getItemInHand().consume(1, p);
        return called;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, 40);
        if (level instanceof ServerLevel server) {
            Vec3 eye = player.getEyePosition(), far = eye.add(player.getLookAngle().scale(REACH));
            Vec3 end = server.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator(), REACH * REACH);
            if (hit != null) end = hit.getEntity().getBoundingBox().getCenter();
            AbyssNet.bolt(server, eye.add(player.getLookAngle().scale(0.6)).add(0, -0.3, 0), end.y, end);
            server.playSound(null, end.x, end.y, end.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2f, 1.2f);
            if (hit != null && hit.getEntity() instanceof LivingEntity e && e.hurtServer(server, server.damageSources().indirectMagic(player, player), DAMAGE) && e instanceof Player)
                e.addEffect(new MobEffectInstance(ChesedStorms.SHOCKED, 60, 0, false, false, true));
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
