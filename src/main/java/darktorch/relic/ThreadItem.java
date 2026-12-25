package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Ariadne's Thread: tied off at a block, it leads back there from anywhere on the same floor. Its key ties it where you stand; held, it pulls you back. */
public final class ThreadItem extends RelicItem implements RelicItem.Power {
    ThreadItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive() || spent(context.getLevel(), context.getItemInHand())) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) tie(p, context.getItemInHand(), context.getClickedPos().relative(context.getClickedFace()));
        return InteractionResult.SUCCESS;
    }

    /** How far it will pull you back, in blocks, how fast, in blocks a tick, and how long it is gone after, in ticks. Relics' starting points. */
    static final double REACH = 300, SPEED = 1.6;
    static final int GONE = 12000;
    private static final String RIDE = "darktorch_thread_ride", RIDE_X = "darktorch_thread_x", RIDE_Y = "darktorch_thread_y", RIDE_Z = "darktorch_thread_z", STUCK = "darktorch_thread_stuck";

    static boolean spent(Level level, ItemStack stack) {
        Long until = stack.get(Relics.SPENT);
        return until != null && until > level.getGameTime();
    }

    @Override
    public InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        if (spent(level, player.getItemInHand(hand))) {
            if (player instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_gone"), true);
            return InteractionResult.FAIL;
        }
        return super.use(level, player, hand);
    }

    /**
     * Held for two seconds once tied (AL, 24 December, "Ride back"): it pulls you back along itself to the knot, fast and
     * through the air, on the same floor and within 300 blocks, with no fall harm on the way. Then it's used up, and comes
     * back to the wrist untied after 10 minutes.
     */
    @Override
    public boolean hold(ServerPlayer player, ItemStack stack) {
        Relics.Aim knot = stack.get(Relics.AIM);
        if (knot == null || spent(player.level(), stack)) return false;
        net.minecraft.world.phys.Vec3 to = net.minecraft.world.phys.Vec3.atBottomCenterOf(knot.pos());
        boolean sameFloor = player.level().dimension() != darktorch.abyss.Abyss.LEVEL
                || darktorch.abyss.Slabs.slabAt(knot.pos().getX(), knot.pos().getZ()) == darktorch.abyss.Slabs.slabAt(player.getBlockX(), player.getBlockZ());
        if (!knot.dimension().equals(player.level().dimension().identifier()) || !sameFloor || to.distanceTo(player.position()) > REACH) {
            player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_too_far"), true);
            return false;
        }
        stack.remove(Relics.AIM);
        stack.set(Relics.SPENT, player.level().getGameTime() + GONE);
        var data = player.getPersistentData();
        data.putInt(RIDE, (int) (REACH / SPEED) + 40);
        data.putDouble(RIDE_X, to.x);
        data.putDouble(RIDE_Y, to.y);
        data.putDouble(RIDE_Z, to.z);
        data.putInt(STUCK, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.LEAD_BREAK, SoundSource.PLAYERS, 1, 0.7f);
        return true;
    }

    /** Every tick, while someone rides the thread back. */
    static void ride(ServerPlayer p) {
        var data = p.getPersistentData();
        int left = data.getIntOr(RIDE, 0);
        if (left <= 0) return;
        net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(data.getDoubleOr(RIDE_X, p.getX()), data.getDoubleOr(RIDE_Y, p.getY()), data.getDoubleOr(RIDE_Z, p.getZ()));
        net.minecraft.world.phys.Vec3 way = to.subtract(p.position());
        double far = way.length();
        // Stopped by a wall for a second, or there.
        int stuck = p.getDeltaMovement().lengthSqr() < 0.01 && left < (int) (REACH / SPEED) + 35 ? data.getIntOr(STUCK, 0) + 1 : 0;
        data.putInt(STUCK, stuck);
        p.resetFallDistance();
        if (far < 1.2 || stuck > 20 || --left <= 0) {
            data.remove(RIDE);
            p.setDeltaMovement(p.getDeltaMovement().scale(0.2));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
            p.level().playSound(null, p.blockPosition(), SoundEvents.LEAD_UNTIED, SoundSource.PLAYERS, 1, 1);
            return;
        }
        data.putInt(RIDE, left);
        p.setDeltaMovement(way.scale(Math.min(SPEED, far * 0.35) / far));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
        if (p.tickCount % 2 == 0)
            p.level().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xD8263A, 0.8f), p.getX(), p.getY() + 0.9, p.getZ(), 2, 0.1, 0.1, 0.1, 0);
    }

    @Override
    public boolean power(ServerPlayer player, ItemStack stack) {
        if (spent(player.level(), stack)) {
            player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_gone"), true);
            return false;
        }
        // One slip of a finger would lose the way back, so a tied thread is only moved on purpose.
        if (stack.has(Relics.AIM) && !player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_holds"), true);
            return false;
        }
        tie(player, stack, player.blockPosition());
        return true;
    }

    private static void tie(ServerPlayer player, ItemStack stack, BlockPos at) {
        Level level = player.level();
        stack.set(Relics.AIM, new Relics.Aim(level.dimension().identifier(), at.immutable(), Long.MAX_VALUE));
        level.playSound(null, at, SoundEvents.LEAD_TIED, SoundSource.PLAYERS, 1, 1);
        player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_tied"), true);
    }
}
