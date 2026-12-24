package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Mazzaroth Astrolabe: a compass in three dimensions. While it's in either hand its needle points across and up or
 * down to the floor's nearest camp, with nothing to turn or wait for (AL, 24 December). Outside the Abyss, or with no
 * camp in reach, it spins.
 */
public final class AstrolabeItem extends RelicItem {
    /** How far off a camp can be found. */
    private static final double REACH = 1000;

    AstrolabeItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if (!(owner instanceof ServerPlayer p) || (p.getMainHandItem() != stack && p.getOffhandItem() != stack)) return;
        if ((level.getGameTime() + p.getId()) % 20 != 0) return;
        BlockPos camp = level.dimension() == Abyss.LEVEL ? camp(level, p) : null;
        Relics.Aim was = stack.get(Relics.AIM);
        if (camp == null) {
            if (was != null) stack.remove(Relics.AIM);
            if (stack.has(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER)) stack.remove(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
        } else if (was == null || !was.pos().equals(camp) || !was.dimension().equals(level.dimension().identifier())) {
            stack.set(Relics.AIM, new Relics.Aim(level.dimension().identifier(), camp, Long.MAX_VALUE));
            // The same camp as a lodestone target, so the inventory picture can turn like a compass's (minecraft:compass, target lodestone).
            stack.set(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER,
                    new net.minecraft.world.item.component.LodestoneTracker(java.util.Optional.of(net.minecraft.core.GlobalPos.of(level.dimension(), camp)), false));
        }
    }

    /** A new camp to point at is the same astrolabe: it doesn't leave the hand and come back. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack from, ItemStack to, boolean slotChanged) {
        return slotChanged || !from.is(to.getItem());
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
