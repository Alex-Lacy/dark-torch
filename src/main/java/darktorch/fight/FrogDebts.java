package darktorch.fight;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What the Frog King owes somebody. It's kept with whoever it was taken from and never with him, so the frog in their pack and the thing it
 * stands for are always saved together: nothing can be lost or doubled by a crash, a death or going away.
 */
public final class FrogDebts {
    private FrogDebts() {}

    /** One thing of theirs, and where they had it. */
    public record Debt(ItemStack what, int slot) {
        static final Codec<Debt> CODEC = RecordCodecBuilder.create(i -> i.group(ItemStack.CODEC.fieldOf("what").forGetter(Debt::what), Codec.INT.fieldOf("slot").forGetter(Debt::slot)).apply(i, Debt::new));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final Supplier<AttachmentType<List<Debt>>> OWED = ATTACHMENTS.register("frog_debts", () -> AttachmentType.<List<Debt>>builder(() -> List.of())
            .serialize(Debt.CODEC.listOf().fieldOf("owed"), l -> !l.isEmpty()).copyOnDeath().build());

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    static void listen(IEventBus bus) {
        bus.addListener((ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % 20 != 7) return;
            // He keeps nothing that isn't being fought over.
            for (ServerPlayer p : List.copyOf(e.getServer().getPlayerList().getPlayers())) if (p.isAlive() && !owed(p).isEmpty() && !FrogKing.holds(p)) {
                settle(p);
                p.sendOverlayMessage(Component.translatable("message.darktorch.frog_king.back"));
            }
        });
    }

    public static List<Debt> owed(ServerPlayer p) {
        return p.getData(OWED);
    }

    /** Takes what's in a slot, and leaves a frog there. */
    static ItemStack take(ServerPlayer p, int slot) {
        Inventory all = p.getInventory();
        ItemStack what = all.getItem(slot).copy();
        List<Debt> now = new ArrayList<>(owed(p));
        now.add(new Debt(what, slot));
        p.setData(OWED, List.copyOf(now));
        all.setItem(slot, new ItemStack(FightMobs.POOL_FROG.get()));
        p.inventoryMenu.broadcastChanges();
        return what;
    }

    /** Gives back the last thing he had, where it was if that's free. */
    static ItemStack back(ServerPlayer p) {
        List<Debt> now = new ArrayList<>(owed(p));
        if (now.isEmpty()) return ItemStack.EMPTY;
        Debt d = now.removeLast();
        p.setData(OWED, List.copyOf(now));
        Inventory all = p.getInventory();
        ItemStack what = d.what.copy(), seen = d.what.copy();
        ItemStack there = all.getItem(d.slot);
        if (there.isEmpty() || there.is(FightMobs.POOL_FROG.get())) {
            all.setItem(d.slot, what);
            if (!there.isEmpty() && !all.add(there)) p.drop(there, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        else if (!all.add(what) && !what.isEmpty()) p.drop(what, false, net.minecraft.util.Prediction.SERVER_ONLY);
        p.inventoryMenu.broadcastChanges();
        ((ServerLevel) p.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 10, 0.4, 0.5, 0.4, 0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1, 0.8f);
        return seen;
    }

    /** All of it, and his frogs go home. */
    static void settle(ServerPlayer p) {
        while (!owed(p).isEmpty()) back(p);
        shakes(p);
    }

    /** Every frog out of somebody's pack. Returns how many there were. */
    static int shakes(ServerPlayer p) {
        Inventory all = p.getInventory();
        int n = 0;
        for (int k = 0; k < all.getContainerSize(); k++) if (all.getItem(k).is(FightMobs.POOL_FROG.get())) {
            n += all.getItem(k).getCount();
            all.setItem(k, ItemStack.EMPTY);
        }
        if (n > 0) p.inventoryMenu.broadcastChanges();
        return n;
    }
}
