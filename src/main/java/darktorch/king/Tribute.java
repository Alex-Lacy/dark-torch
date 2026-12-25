package darktorch.king;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The King's tribute (abyss-chesed-spec.md 10.4, [C9]): everything ever offered, in one pool for the whole world. An
 * offered unique relic sits here as held until it drops. Beating him drops a third of the stacks in it, rounded up.
 */
public final class Tribute extends SavedData {
    private static final Codec<Tribute> CODEC = ItemStack.CODEC.listOf().fieldOf("stacks").codec().xmap(Tribute::new, t -> List.copyOf(t.stacks));
    private static final SavedDataType<Tribute> TYPE = new SavedDataType<>(DarkTorchMod.id("king_tribute"), () -> new Tribute(List.of()), CODEC);

    private final List<ItemStack> stacks;

    private Tribute(List<ItemStack> stacks) {
        this.stacks = new ArrayList<>(stacks);
    }

    public static Tribute of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public int size() {
        return stacks.size();
    }

    void add(List<ItemStack> more) {
        for (ItemStack s : more) if (!s.isEmpty()) stacks.add(s.copy());
        setDirty();
    }

    /** Takes a share of the stacks, chosen at random, rounded up: a third on a kill, a tenth when he is spared. */
    List<ItemStack> take(double share, RandomSource random) {
        int n = (int) Math.ceil(stacks.size() * share - 1e-9);
        List<ItemStack> out = new ArrayList<>();
        for (int k = 0; k < n && !stacks.isEmpty(); k++) out.add(stacks.remove(random.nextInt(stacks.size())));
        if (!out.isEmpty()) setDirty();
        return out;
    }
}
