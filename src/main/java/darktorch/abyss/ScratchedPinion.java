package darktorch.abyss;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Somebody scratched the way they went on the vane of a great feather. It names a direction and how far, and it's of no use once you're there. A
 * map wouldn't do: the islands lie over one another.
 */
public final class ScratchedPinion extends Item {
    private static final String TO = "trail_ends";
    /** How far off a trail may end, and how near is there. */
    private static final int LEAST = 140, MOST = 900, THERE = 30;

    public ScratchedPinion(Properties properties) {
        super(properties);
    }

    /** Where the trail on it ends: the nearest remnant or old place that isn't close by already. In the Abyss's own coordinates, on Keter's floor. */
    static int @Nullable [] end(AbyssMap map, double x, double y, double z) {
        Island best = null;
        double least = Double.MAX_VALUE;
        for (Island i : map.islands(AbyssMap.KETER, x - MOST, z - MOST, x + MOST, z + MOST, y - 500, y + 500)) {
            if (i.kind() != Kind.REMNANT && (i.find() < 0 || Finds.ALL.get(i.find()).level() <= 0)) continue;
            double flat = Math.hypot(i.x() - x, i.z() - z);
            // Falling is easy and climbing isn't, so it had better not be far overhead.
            double far = flat + Math.max(0, i.y() - y) * 3 + Math.max(0, y - i.y()) * 0.4;
            if (flat < LEAST || flat > MOST || far >= least) continue;
            least = far;
            best = i;
        }
        return best == null ? null : new int[] {(int) best.x(), (int) best.y(), (int) best.z()};
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p) || !(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack s = player.getItemInHand(hand);
        if (level.dimension() != Abyss.LEVEL || AbyssRules.slab(p) != AbyssMap.KETER) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.scratched_pinion.elsewhere"));
            return InteractionResult.SUCCESS_SERVER;
        }
        var at = Slabs.virtual(p.position());
        int[] to = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntArray(TO).orElse(null);
        if (to == null || to.length != 3) {
            to = end(AbyssLight.map(level), at.x, at.y, at.z);
            if (to == null) {
                p.sendOverlayMessage(Component.translatable("message.darktorch.scratched_pinion.elsewhere"));
                return InteractionResult.SUCCESS_SERVER;
            }
            CompoundTag tag = new CompoundTag();
            tag.putIntArray(TO, to);
            CustomData.set(DataComponents.CUSTOM_DATA, s, tag);
        }
        double dx = to[0] - at.x, dy = to[1] - at.y, dz = to[2] - at.z, far = Math.hypot(dx, dz);
        if (far < THERE && Math.abs(dy) < THERE) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.scratched_pinion.there"));
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.Items.FEATHER), p.getX(), p.getEyeY() - 0.3, p.getZ(), 14, 0.2, 0.2, 0.2, 0.05);
            server.playSound(null, p, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
            s.shrink(1);
            return InteractionResult.SUCCESS_SERVER;
        }
        String[] ways = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};
        String way = ways[Math.floorMod(Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8)], how = far < 120 ? "near" : far < 400 ? "walk" : "far", up = dy > 24 ? ".up" : dy < -24 ? ".down" : "";
        p.sendOverlayMessage(Component.translatable("message.darktorch.scratched_pinion." + how + up, Component.translatable("direction.darktorch." + way)));
        server.playSound(null, p, SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.7f, 1.4f);
        p.getCooldowns().addCooldown(s, 10);
        return InteractionResult.SUCCESS_SERVER;
    }
}
