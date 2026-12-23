package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Mazzaroth Astrolabe: turn it, and for a while its needle points across and up or down to the floor's nearest camp. Outside the Abyss it finds the nearest open way in. */
public final class AstrolabeItem extends RelicItem {
    /** How long the needle holds (it can be turned again as it stops) and how far off a camp can be found. */
    private static final int HOLDS = 6000, COOLDOWN = 6000;
    private static final double REACH = 1000;

    AstrolabeItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        BlockPos camp = level.dimension() == Abyss.LEVEL ? camp(level, p) : darktorch.abyss.AbyssGates.of(p.level()).nearest(level, p.position());
        if (camp == null) {
            p.sendSystemMessage(Component.translatable("message.darktorch.relic.astrolabe_still"), true);
            level.playSound(null, p.blockPosition(), SoundEvents.SPYGLASS_STOP_USING, SoundSource.PLAYERS, 1, 0.6f);
            return InteractionResult.FAIL;
        }
        stack.set(Relics.AIM, new Relics.Aim(level.dimension().identifier(), camp, level.getGameTime() + HOLDS));
        p.getCooldowns().addCooldown(stack, COOLDOWN);
        level.playSound(null, p.blockPosition(), SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 0.5f, 1.9f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** The lamp of the nearest camp on this floor, in real coordinates. */
    private static BlockPos camp(Level level, ServerPlayer p) {
        int slab = Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
        if (slab < 0) return null;
        Vec3 at = Slabs.virtual(p.position()), lamp = null;
        // Look close by first: a wide search weighs up a great many islands.
        for (double within = REACH / 4; lamp == null && within <= REACH; within *= 2) lamp = nearest(AbyssLight.map(level), slab, at, within);
        return lamp == null ? null : BlockPos.containing(Slabs.realX(slab, (long) Math.floor(lamp.x)), lamp.y, Slabs.realZ(slab, (long) Math.floor(lamp.z)));
    }

    private static Vec3 nearest(AbyssMap map, int slab, Vec3 at, double within) {
        Vec3 best = null;
        for (AbyssMap.Island i : map.islands(slab, at.x - within, at.z - within, at.x + within, at.z + within, at.y - within, at.y + within)) {
            if (i.kind() != AbyssMap.Kind.CAMP) continue;
            Vec3 lamp = new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1, Math.floor(i.z()) + 0.5);
            if (lamp.distanceTo(at) <= within && (best == null || lamp.distanceToSqr(at) < best.distanceToSqr(at))) best = lamp;
        }
        return best;
    }
}
