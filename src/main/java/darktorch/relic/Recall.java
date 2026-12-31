package darktorch.relic;

import darktorch.abyss.Eden;
import darktorch.abyss.RelicSites;
import darktorch.companion.Companion;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Takes a one-of-a-kind relic from wherever it is and puts it back among what can be found. AL, 31 December: "admin should have a command for unique relics that
 * strips them from wherever they are and puts them back into the loot pool".
 *
 * <p>It may be in a chest nobody has loaded, or on somebody who isn't here. So each recall is counted, and every copy made after one carries the count. A copy that
 * carries another is an old one, and it goes as soon as anybody has it, opens what it's in or comes near it. A relic that was never recalled carries nothing.
 */
public final class Recall {
    private Recall() {}

    static void register(IEventBus bus) {
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, Recall::joins);
        bus.addListener(Recall::opens);
    }

    /** Does it, and returns whether there is such a thing: only relics there's one of can be recalled. */
    public static boolean recall(MinecraftServer server, Item item) {
        if (!(item instanceof RelicItem r) || !r.unique) return false;
        RelicRegister register = RelicRegister.of(server.overworld());
        if (item == Relics.LAMP.get()) LampRoom.takeUp(server);
        if (item == Companion.ITEM.get()) Companion.recalled(server);
        register.recalled(item);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            sweep(p);
            Eden.stripped(p);
        }
        for (ServerLevel level : server.getAllLevels()) for (Entity e : level.getAllEntities()) if (!(e instanceof Player) && strip(register, e)) e.discard();
        return true;
    }

    /** Whether it's an old copy, which whoever asks then takes away. */
    private static boolean stale(RelicRegister register, ItemStack s) {
        if (!register.stale(s)) return false;
        Companion.stripped(ServerLifecycleHooks.getCurrentServer(), s);
        return true;
    }

    /** The same for what a creature or a frame holds, which can't be a new one. */
    private static boolean old(RelicRegister register, ItemStack s) {
        if (!register.old(s)) return false;
        Companion.stripped(ServerLifecycleHooks.getCurrentServer(), s);
        return true;
    }

    /** Takes every old copy off someone, whatever it's in or on. */
    static void sweep(ServerPlayer p) {
        RelicRegister register = RelicRegister.of(p.level());
        if (!register.anyRecalled()) return;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (stale(register, p.getInventory().getItem(i))) p.getInventory().setItem(i, ItemStack.EMPTY);
        for (int i = 0; i < p.getEnderChestInventory().getContainerSize(); i++) if (stale(register, p.getEnderChestInventory().getItem(i))) p.getEnderChestInventory().setItem(i, ItemStack.EMPTY);
        if (stale(register, p.containerMenu.getCarried())) p.containerMenu.setCarried(ItemStack.EMPTY);
        if (Relics.ours()) {
            List<ItemStack> places = Relics.places(p);
            for (int i = 0; i < places.size(); i++) if (stale(register, places.get(i))) Relics.put(p, i, ItemStack.EMPTY);
        } else for (ItemStack s : List.copyOf(Relics.worn(p))) if (stale(register, s)) s.setCount(0);
    }

    /** Takes an old copy off something that isn't a player. True if there's nothing left of it. */
    private static boolean strip(RelicRegister register, Entity e) {
        if (e instanceof ItemEntity it) return stale(register, it.getItem());
        if (e instanceof ItemFrame frame) {
            // What's laid out to be found isn't anybody's copy.
            if (!RelicSites.laidOut(frame) && old(register, frame.getItem())) frame.setItem(ItemStack.EMPTY, true);
        } else if (e instanceof LivingEntity l && !(e instanceof Player) && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("minecraft"))
            for (EquipmentSlot slot : EquipmentSlot.values()) if (old(register, l.getItemBySlot(slot))) l.setItemSlot(slot, ItemStack.EMPTY);
        return false;
    }

    private static void joins(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity() instanceof Player) return;
        RelicRegister register = RelicRegister.of(level);
        if (register.anyRecalled() && strip(register, event.getEntity())) event.setCanceled(true);
    }

    private static void opens(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        RelicRegister register = RelicRegister.of(p.level());
        if (register.anyRecalled()) for (Slot s : event.getContainer().slots) if (stale(register, s.getItem())) s.set(ItemStack.EMPTY);
    }
}
