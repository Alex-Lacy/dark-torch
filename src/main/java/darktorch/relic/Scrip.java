package darktorch.relic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * The Scrip, its lesser form (relics/build-entries/16-first-builds-2026-12-27.md; a first build, for AL's review): while worn, what
 * lies in the top left slot of the main inventory stays there through death, relics included, and the Scrip stays on you. A shulker
 * box or a bundle there isn't kept. For 10 seconds after any hurt the slot is held as it was: whatever is put in it in that while
 * isn't kept, so nothing can be saved by swapping it in as you die.
 */
public final class Scrip {
    private Scrip() {}

    /** The first slot of the main inventory's top row, after the hotbar's nine. */
    public static final int SLOT = 9;
    public static final int HELD = 20 * 10;
    private static final String KEPT = "darktorch_scrip_kept";

    private record Watch(ItemStack settled, long hurt) {}
    private static final Map<UUID, Watch> WATCH = new HashMap<>();

    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        WATCH.clear();
    }

    /** For tests. */
    public static void forget(Player p) {
        WATCH.remove(p.getUUID());
    }

    public static boolean worn(Player p) {
        return Relics.isWorn(p, Relics.SCRIP.get());
    }

    /** Every tick for every player: what's in the slot, once 10 seconds have gone since the last hurt. */
    static void tick(ServerPlayer p) {
        Watch w = WATCH.get(p.getUUID());
        if (!worn(p)) {
            // Taken off, it forgets, but not while the 10 seconds after a hurt are still running: off and on again doesn't cut them short.
            if (w != null && p.level().getGameTime() - w.hurt >= HELD) WATCH.remove(p.getUUID());
            return;
        }
        long hurt = w == null ? Long.MIN_VALUE / 2 : w.hurt;
        if (p.level().getGameTime() - hurt >= HELD) WATCH.put(p.getUUID(), new Watch(p.getInventory().getItem(SLOT).copy(), hurt));
    }

    static void hurtEvent(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && worn(p)) hurt(p);
    }

    public static void hurt(ServerPlayer p) {
        Watch w = WATCH.get(p.getUUID());
        WATCH.put(p.getUUID(), new Watch(w == null ? p.getInventory().getItem(SLOT).copy() : w.settled, p.level().getGameTime()));
    }

    /** What it keeps of a stack: not something that holds other things. */
    static boolean keeps(ItemStack s) {
        if (s.isEmpty() || s.has(DataComponents.BUNDLE_CONTENTS)) return false;
        return !(s.getItem() instanceof BlockItem b && b.getBlock() instanceof ShulkerBoxBlock);
    }

    /** As they die, before anything drops: the slot is taken out and kept with them. */
    static void diedEvent(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) died(p);
    }

    public static void died(ServerPlayer p) {
        if (!worn(p) || p.level().getGameRules().get(GameRules.KEEP_INVENTORY)) return;
        ItemStack now = p.getInventory().getItem(SLOT);
        Watch w = WATCH.get(p.getUUID());
        ItemStack settled = w == null ? now : w.settled;
        if (!keeps(now) || !ItemStack.isSameItemSameComponents(now, settled)) return;
        ItemStack kept = now.split(Math.min(now.getCount(), settled.getCount()));
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        t.store(KEPT, ItemStack.CODEC, p.registryAccess().createSerializationContext(NbtOps.INSTANCE), kept);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, t);
    }

    /** Back again, it's where it was. */
    static void cloned(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer p) back(event.getOriginal(), p);
    }

    public static void back(Player was, ServerPlayer p) {
        CompoundTag t = was.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        var kept = t.read(KEPT, ItemStack.CODEC, p.registryAccess().createSerializationContext(NbtOps.INSTANCE));
        t.remove(KEPT);
        CompoundTag mine = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        mine.remove(KEPT);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, mine);
        if (kept.isEmpty() || kept.get().isEmpty()) return;
        ItemStack s = kept.get();
        if (p.getInventory().getItem(SLOT).isEmpty()) p.getInventory().setItem(SLOT, s);
        else p.getInventory().placeItemBackInInventory(s, net.minecraft.util.Prediction.SERVER_ONLY);
    }
}
