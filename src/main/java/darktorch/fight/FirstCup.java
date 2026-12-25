package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.Finds;
import darktorch.abyss.mob.Blows;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The first cup in any vineyard is owed (netzach-fights.md, the Great Boar). Poured on a row, the rows are safe for good. Drunk there, and
 * within five minutes the Great Boar comes for them. If nobody's by when its time is up, it comes when somebody next is.
 */
public final class FirstCup {
    private FirstCup() {}

    private static final long PAID = Long.MAX_VALUE;
    private static final int SOONEST = 20 * 60, LATEST = 20 * 60 * 5;

    static void register(IEventBus bus) {
        bus.addListener((LivingEntityUseItemEvent.Finish e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !e.getItem().is(AbyssBlocks.WINE.get()) || !Blows.fair(p)) return;
            Island i = vineyard(p.level(), p.position());
            if (i != null) drinks(p, key(i));
        });
        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || !e.getItemStack().is(AbyssBlocks.WINE.get()) || !row(p.level().getBlockState(e.getPos()))) return;
            Island i = vineyard(p.level(), Vec3.atCenterOf(e.getPos()));
            if (i == null || !pours(p, key(i), e.getPos())) return;
            p.setItemInHand(e.getHand(), ItemUtils.createFilledResult(e.getItemStack(), p, new ItemStack(Items.GLASS_BOTTLE)));
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        });
    }

    /** A vine, or what it grows out of. */
    private static boolean row(BlockState s) {
        return s.is(AbyssBlocks.DEAD_VINE.get()) || s.is(AbyssBlocks.BRAMBLE_HEDGE.get()) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.ROOTED_DIRT) || s.is(Blocks.PODZOL);
    }

    static boolean owes(Island i) {
        return i.find() >= 0 && Finds.ALL.get(i.find()).name().equals("netzach_vineyard");
    }

    private static String key(Island i) {
        return "first_cup/" + Long.toHexString(i.hash());
    }

    private static @Nullable Island vineyard(ServerLevel level, Vec3 at) {
        if (level.dimension() != Abyss.LEVEL) return null;
        for (Island i : AbyssLight.map(level).islands(AbyssMap.NETZACH, at.x - 1, at.z - 1, at.x + 1, at.z + 1, at.y - 20, at.y + 20)) if (owes(i) && Math.hypot(i.x() - at.x, i.z() - at.z) <= i.r() + 2) return i;
        return null;
    }

    /** Keeps the cup for themselves. Returns whether it was the first. */
    public static boolean drinks(ServerPlayer p, String vineyard) {
        ServerLevel level = p.level();
        if (Lairs.Ledger.of(level).get(vineyard) != 0) return false;
        Lairs.Ledger.of(level).gone(vineyard, level.getGameTime() + SOONEST + level.getRandom().nextInt(LATEST - SOONEST));
        p.sendOverlayMessage(Component.translatable("message.darktorch.great_boar.drunk"));
        level.playSound(null, p.getX() + 14, p.getY(), p.getZ() + 14, SoundEvents.HOGLIN_AMBIENT, SoundSource.HOSTILE, 2, 0.5f);
        return true;
    }

    /** Gives it to the row. Returns whether it was the first; after that there's nothing owed, or it's too late. */
    public static boolean pours(ServerPlayer p, String vineyard, BlockPos on) {
        ServerLevel level = p.level();
        if (Lairs.Ledger.of(level).get(vineyard) != 0) return false;
        Lairs.Ledger.of(level).gone(vineyard, PAID);
        p.sendOverlayMessage(Component.translatable("message.darktorch.great_boar.poured"));
        level.playSound(null, on, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1, 0.7f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, on.getX() + 0.5, on.getY() + 1, on.getZ() + 0.5, 16, 0.8, 0.5, 0.8, 0);
        return true;
    }

    /** Whether the time a vineyard was given is up. */
    public static boolean up(ServerLevel level, String vineyard, long now) {
        long until = Lairs.Ledger.of(level).get(vineyard);
        return until != 0 && until != PAID && now >= until;
    }

    /** Somebody's near one: if its time is up, the Boar comes, and it's settled either way. */
    static void due(ServerLevel level, Island i) {
        String key = key(i);
        if (!up(level, key, level.getGameTime())) return;
        Vec3 at = Lairs.open(level, i);
        if (at == null) return;
        String boar = "great_boar/" + Long.toHexString(i.hash());
        Lairs.comes(level, boar, FightMobs.GREAT_BOAR, at);
        Fight<?> f = Lairs.here(boar);
        if (f == null) return;
        Lairs.Ledger.of(level).gone(key, PAID);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.distanceToSqr(at) < 48 * 48) f.join(p);
        f.begins(level);
    }
}
