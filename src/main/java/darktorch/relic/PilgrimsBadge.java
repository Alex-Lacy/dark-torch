package darktorch.relic;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.Vec3;

/**
 * The Pilgrim's Badge (relics/build-entries/01-keter.md): the first time you come to any camp wearing it, you are healed
 * 4 hearts and fed. Each camp pays once for ever, kept on the player, so a second badge gives nothing more. The badge itself
 * counts the camps it has seen. Outside the Abyss a village counts as a camp (one built with the world, never a bell placed).
 */
public class PilgrimsBadge extends RelicItem {
    /** Hearts healed, as health; how near a camp's middle counts as in it, across and up or down. */
    static final float HEAL = 8;
    static final double ACROSS = 14, UPDOWN = 10;
    /** How many camps light its lantern a step further: a coal, a small flame, and full. Until the first it's dull. */
    private static final int[] LIT = {5, 15, 30};
    private static final String SEEN = "darktorch_pilgrim_camps";

    public PilgrimsBadge(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    /** How far its lantern has come alight: 0 dull, 1 a coal, 2 a small flame, 3 full. */
    public static int lit(ItemStack stack) {
        int camps = stack.getOrDefault(Relics.CAMPS.get(), 0), step = 0;
        while (step < LIT.length && camps >= LIT[step]) step++;
        return step;
    }

    /** Whether someone wears one with at least a flame in its lantern, which is a light by itself, if hardly one. */
    public static boolean shines(net.minecraft.world.entity.player.Player p) {
        for (ItemStack s : Relics.places(p)) if (s.is(Relics.PILGRIMS_BADGE.get()) && lit(s) >= 2) return true;
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        var line = grade.title();
        for (RelicSlot slot : RelicSlot.values())
            if (slot.takes(stack)) line.append(Component.literal("  ").append(slot.title()).withStyle(ChatFormatting.DARK_GRAY));
        out.accept(line);
        out.accept(Component.translatable(getDescriptionId() + ".does", stack.getOrDefault(Relics.CAMPS.get(), 0)).withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable(getDescriptionId() + ".lore").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    /** Every second, for a wearer: the camp they're in, if it's new to them. */
    static void tick(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.PILGRIMS_BADGE.get())) return;
        Long camp = camp(p);
        if (camp == null) return;
        long[] seen = p.getPersistentData().getLongArray(SEEN).orElse(new long[0]);
        for (long s : seen) if (s == camp) return;
        long[] now = java.util.Arrays.copyOf(seen, seen.length + 1);
        now[seen.length] = camp;
        p.getPersistentData().putLongArray(SEEN, now);
        p.heal(HEAL);
        p.getFoodData().eat(20, 1f);
        Relics.change(p, Relics.PILGRIMS_BADGE.get(), s -> s.set(Relics.CAMPS.get(), s.getOrDefault(Relics.CAMPS.get(), 0) + 1));
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.2f);
    }

    /** Which camp someone stands in, as a number that stays the same for that camp, or null. */
    static Long camp(ServerPlayer p) {
        ServerLevel level = p.level();
        if (level.dimension() == Abyss.LEVEL) {
            int slab = Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
            if (slab < 0) return null;
            Vec3 at = Slabs.virtual(p.position());
            for (AbyssMap.Island i : AbyssLight.map(level).islands(slab, at.x - ACROSS, at.z - ACROSS, at.x + ACROSS, at.z + ACROSS, at.y - UPDOWN, at.y + UPDOWN))
                if (i.kind() == AbyssMap.Kind.CAMP && Math.hypot(i.x() - at.x, i.z() - at.z) < Math.max(ACROSS, i.r()) && Math.abs(i.y() - at.y) < UPDOWN) return i.hash();
            return null;
        }
        BlockPos pos = p.blockPosition();
        if (!level.isLoaded(pos)) return null;
        var start = level.structureManager().getStructureWithPieceAt(pos, StructureTags.VILLAGE);
        // A village from somewhere else than the Overworld can't share a number with an Overworld one.
        return start.isValid() ? (((long) start.getChunkPos().x()) << 32 ^ (start.getChunkPos().z() & 0xFFFFFFFFL)) ^ level.dimension().identifier().hashCode() * 0x9E3779B97F4A7C15L : null;
    }
}
