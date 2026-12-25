package darktorch.relic;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Pareidolia's hoarding boon (abyss-relics.md 27.5): a hoarder's stacks hold half as much again and they gain a row of
 * pack. How far the boon has grown is kept on the player and sent to their own client, so both sides agree how big a
 * stack may be and whether the row is there. The row is nine more places beside the inventory; while the boon is gone,
 * what was in it is put back in the pack.
 *
 * <p>PROVISIONAL, for Balance: half again at full boon, growing with it; the row opens at half the boon; stacks never
 * pass 99, the game's own limit.
 */
public final class Hoard {
    private Hoard() {}

    /** At full boon a stack holds half as much again. */
    public static final double MORE = 0.5;
    /** How far the boon must have grown, in hundredths, for the row of pack to open. */
    public static final int ROW_AT = 50;
    public static final int ROW = 9, MOST = 99;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);

    /** How far a hoarder's boon has grown, in hundredths; 0 for anyone else. */
    public static final Supplier<AttachmentType<Integer>> LEVEL = ATTACHMENTS.register("hoard", () -> AttachmentType.builder(() -> 0)
            .sync((holder, to) -> holder == to, ByteBufCodecs.VAR_INT.cast()).build());
    /** The row of pack. It is the player's, kept with them, and the menu sends it to their screen. */
    public static final Supplier<AttachmentType<Row>> ROW_ITEMS = ATTACHMENTS.register("hoard_row", () -> AttachmentType.builder(Row::new)
            .serialize(ItemStack.OPTIONAL_CODEC.listOf().xmap(Row::of, Row::list).fieldOf("row"), r -> !r.isEmpty()).copyOnDeath().build());

    public static void register(IEventBus modBus, IEventBus gameBus) {
        ATTACHMENTS.register(modBus);
        gameBus.addListener(Hoard::drops);
    }

    /** What is in the row falls with its owner, like the rest of the pack. */
    private static void drops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || p.level().getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)) return;
        Row r = row(p);
        for (int i = 0; i < ROW; i++) {
            ItemStack s = r.removeItemNoUpdate(i);
            if (s.isEmpty()) continue;
            net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(p.level(), p.getX(), p.getY() + 0.5, p.getZ(), s);
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }

    /** The nine places. */
    public static final class Row extends SimpleContainer {
        public Row() {
            super(ROW);
        }

        static Row of(List<ItemStack> items) {
            Row r = new Row();
            for (int i = 0; i < Math.min(ROW, items.size()); i++) r.setItem(i, items.get(i));
            return r;
        }

        List<ItemStack> list() {
            List<ItemStack> out = new ArrayList<>();
            for (int i = 0; i < ROW; i++) out.add(getItem(i));
            return out;
        }

        @Override
        public int getMaxStackSize() {
            return MOST;
        }
    }

    public static int level(Player p) {
        return p.getData(LEVEL);
    }

    public static Row row(Player p) {
        return p.getData(ROW_ITEMS);
    }

    public static boolean rowOpen(Player p) {
        return level(p) >= ROW_AT && !p.getAbilities().instabuild && !p.isSpectator();
    }

    /** How much a stack may hold in this player's pack. */
    public static int most(Player p, ItemStack stack, int usual) {
        int lvl = level(p);
        if (lvl <= 0 || stack.getMaxStackSize() <= 1) return usual;
        return Math.min(MOST, Math.max(usual, (int) Math.floor(stack.getMaxStackSize() * (1 + MORE * lvl / 100.0))));
    }

    /** Sets how far the boon has grown; when the row closes, what was in it goes back in the pack. */
    static void set(Player p, int level) {
        if (level(p) != level) p.setData(LEVEL, level);
        if (!rowOpen(p)) empty(p);
    }

    static void empty(Player p) {
        Row r = row(p);
        if (r.isEmpty()) return;
        for (int i = 0; i < ROW; i++) {
            ItemStack s = r.removeItemNoUpdate(i);
            if (!s.isEmpty()) p.getInventory().placeItemBackInInventory(s, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }

    /** One of the row's places, in the inventory's own menu; there only while the row is open. */
    public static final class Place extends Slot {
        private final Player owner;

        public Place(Player owner, int index, int x, int y) {
            super(new View(owner), index, x, y);
            this.owner = owner;
        }

        @Override
        public boolean isActive() {
            return rowOpen(owner);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return rowOpen(owner);
        }

        @Override
        public boolean mayPickup(Player player) {
            return true;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return most(owner, stack, Math.min(getMaxStackSize(), stack.getMaxStackSize()));
        }
    }

    /**
     * The row as the menu sees it. The menu is made with the player, before what they carry is read from the save, so
     * it asks for the row each time rather than keeping the one there was then.
     */
    private record View(Player owner) implements net.minecraft.world.Container {
        private Row row() { return Hoard.row(owner); }
        @Override public int getContainerSize() { return ROW; }
        @Override public boolean isEmpty() { return row().isEmpty(); }
        @Override public ItemStack getItem(int slot) { return row().getItem(slot); }
        @Override public ItemStack removeItem(int slot, int count) { return row().removeItem(slot, count); }
        @Override public ItemStack removeItemNoUpdate(int slot) { return row().removeItemNoUpdate(slot); }
        @Override public void setItem(int slot, ItemStack stack) { row().setItem(slot, stack); }
        @Override public void setChanged() { row().setChanged(); }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public void clearContent() { row().clearContent(); }
        @Override public int getMaxStackSize() { return MOST; }
    }

    /** Where the row sits in the inventory screen, beside its right edge. */
    public static final int ROW_X = 186, ROW_Y = 3;
}
