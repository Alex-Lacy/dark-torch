package darktorch.garden.makeshift.play;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The stamps: a blank one, carved for good against the thing that has the want in it, and pressed on a makeshift's brow as often as you like. */
public final class Stamps {
    private Stamps() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    public static final DeferredItem<BlankStamp> BLANK = ITEMS.registerItem("garden_makeshift_blank_stamp", BlankStamp::new);
    public static final Map<Mark, DeferredItem<CarvedStamp>> CARVED = new EnumMap<>(Mark.class);
    static final ResourceKey<Recipe<?>> RECIPE = ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_makeshift_blank_stamp"));

    static {
        for (Mark m : Mark.values()) if (m != Mark.NONE) CARVED.put(m, ITEMS.registerItem("garden_makeshift_" + m.id() + "_stamp", p -> new CarvedStamp(p.stacksTo(1), m)));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (!e.getTabKey().equals(ModBlocks.TAB.key())) return;
            e.accept(BLANK.get());
            CARVED.values().forEach(i -> e.accept(i.get()));
        });
    }

    /** The want a blank stamp takes from this block, if it has one. */
    static @Nullable Mark in(BlockState b) {
        if (b.is(Blocks.PISTON) || b.is(Blocks.STICKY_PISTON)) return Mark.FIST;
        if (b.is(Blocks.NOTE_BLOCK)) return Mark.BELL;
        if (b.is(Blocks.LADDER)) return Mark.LADDER;
        if (b.is(ModBlocks.DARK_TORCH.get()) || b.is(ModBlocks.DARK_WALL_TORCH.get())) return Mark.DARK;
        if (b.is(Blocks.OBSERVER)) return Mark.EYE;
        return null;
    }

    static void mark(Makeshift m, Mark mark) {
        m.mark(mark);
        Record r = Records.of(m);
        r.mark = mark.ordinal();
        if (mark != Mark.NONE) r.marksWorn |= 1L << mark.ordinal();
        r.changed();
    }

    /** A stamp pressed on its brow, or its brow wiped. Only by whoever it belongs to. */
    static InteractionResult press(Makeshift m, Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        Mark mark = held.getItem() instanceof CarvedStamp s ? s.mark : null;
        boolean wipes = held.is(Items.WET_SPONGE) || held.is(Items.POTION) && held.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        if (mark == null && !wipes) return InteractionResult.PASS;
        // Who owns it, only the server knows.
        if (!(p instanceof ServerPlayer)) return InteractionResult.SUCCESS;
        if (!p.getUUID().equals(m.owner)) return InteractionResult.FAIL;
        if (m.block(Makeshift.HEAD) == null || wipes && m.mark() == Mark.NONE) return InteractionResult.CONSUME;
        mark(m, wipes ? Mark.NONE : mark);
        PlayActs.play(m, PlayActs.TAPS_BROW);
        Noise.make(m, wipes ? SoundEvents.SPONGE_ABSORB : SoundEvents.WOOD_PLACE, 0.7f, wipes ? 1.3f : 1.5f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Whoever has a makeshift knows how to make a blank stamp. */
    static void teach(Makeshift m) {
        if (m.tickCount % 40 == 5 && Habits.owner(m) instanceof ServerPlayer p && !p.getRecipeBook().contains(RECIPE)) p.awardRecipesByKey(List.of(RECIPE));
    }

    /** Pressed on a brow, never used up. */
    public static final class CarvedStamp extends Item {
        final Mark mark;

        CarvedStamp(Properties p, Mark mark) {
            super(p);
            this.mark = mark;
        }
    }
}
