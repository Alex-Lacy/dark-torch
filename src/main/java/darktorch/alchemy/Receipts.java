package darktorch.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The great works (alchemy-spec.md section 9): data/(namespace)/alchemy/receipt/*.json. The pot takes a receipt's own thing,
 * one of no virtue, only from a player who carries the page, and only when every step before it is done. The page isn't used up.
 */
public final class Receipts {
    private Receipts() {}

    /** So many measures of a virtue, or so many of a thing. */
    public record Step(Optional<Virtue> virtue, int measures, Optional<Item> item, int count) {
        static final Codec<Step> CODEC = RecordCodecBuilder.create(i -> i.group(Virtue.CODEC.optionalFieldOf("virtue").forGetter(Step::virtue), Codec.intRange(1, 3).optionalFieldOf("measures", 1).forGetter(Step::measures),
                BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(Step::item), Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Step::count)).apply(i, Step::new));
    }

    public record Receipt(Optional<String> fire, List<Step> steps, Item makes, int brightExtra) {
        static final Codec<Receipt> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.optionalFieldOf("fire").forGetter(Receipt::fire), Step.CODEC.listOf().fieldOf("steps").forGetter(Receipt::steps),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("makes").forGetter(Receipt::makes), Codec.intRange(0, 8).optionalFieldOf("bright_extra", 0).forGetter(Receipt::brightExtra)).apply(i, Receipt::new));

        boolean burns(Heat heat) {
            return fire.isEmpty() || fire.get().equalsIgnoreCase(heat.name());
        }

        /** Every step as the pot would hold it, one entry for each measure or thing. */
        private List<Step> each() {
            List<Step> out = new ArrayList<>();
            for (Step s : steps) for (int k = 0; k < (s.virtue.isPresent() ? s.measures : 1); k++) out.add(s);
            return out;
        }

        /** Whether everything in the pot is this receipt's, in order, so far. */
        private boolean follows(List<PotBlockEntity.Measure> in) {
            List<Step> each = each();
            if (in.size() > each.size()) return false;
            for (int k = 0; k < in.size(); k++) {
                Step s = each.get(k);
                if (!in.get(k).virtue().equals(s.virtue) || s.virtue.isEmpty() && !s.item.equals(Optional.of(in.get(k).item()))) return false;
            }
            return true;
        }
    }

    private static volatile Map<Identifier, Receipt> loaded = Map.of();

    public static @Nullable Receipt get(Identifier id) {
        return loaded.get(id);
    }

    static boolean carries(Player p, Identifier id) {
        for (ItemStack s : p.getInventory()) if (s.is(Alchemy.RECEIPT.get()) && id.equals(s.get(Alchemy.RECEIPT_OF))) return true;
        return false;
    }

    private static boolean open(PotBlockEntity pot) {
        return pot.blood().isEmpty() && !pot.gunpowder() && pot.work().isEmpty() && !pot.isReturned();
    }

    /** How many of this the next step of a receipt they carry takes, or 0. */
    static int takes(ServerPlayer who, PotBlockEntity pot, ItemStack stack, Heat heat) {
        if (!open(pot)) return 0;
        List<PotBlockEntity.Measure> in = pot.measures();
        for (var e : loaded.entrySet()) {
            Receipt r = e.getValue();
            List<Step> each = r.each();
            if (!r.burns(heat) || in.size() >= each.size() || !r.follows(in) || !carries(who, e.getKey())) continue;
            Step next = each.get(in.size());
            if (next.virtue.isEmpty() && next.item.isPresent() && stack.is(next.item.get()) && stack.getCount() >= next.count) return next.count;
        }
        return 0;
    }

    /** The receipt whose every step is done, if there is one. */
    static Optional<Identifier> finished(ServerPlayer who, PotBlockEntity pot, Heat heat) {
        List<PotBlockEntity.Measure> in = pot.measures();
        for (var e : loaded.entrySet()) if (e.getValue().burns(heat) && in.size() == e.getValue().each().size() && e.getValue().follows(in) && carries(who, e.getKey())) return Optional.of(e.getKey());
        return Optional.empty();
    }

    static final class Listener extends SimpleJsonResourceReloadListener<Receipt> {
        Listener() {
            super(Receipt.CODEC, FileToIdConverter.json("alchemy/receipt"));
        }

        @Override
        protected void apply(Map<Identifier, Receipt> files, ResourceManager manager, ProfilerFiller profiler) {
            loaded = Map.copyOf(files);
        }
    }
}
