package darktorch.garden.fledge;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** What a nest box shows: the egg in it, or one hatching. It's a view, like a {@link FledgeBird}: the egg itself is a {@link Bird} in {@link Lofts}, which says here what to show. */
public final class NestBox extends Owned {
    /** What's shown, all at once. */
    record Shown(@Nullable EggLook egg, int turn, long hatchStart, @Nullable UUID eggBird) {
        static final Shown NOTHING = new Shown(null, 0, Bird.NOT_HATCHING, null);
    }

    private Shown shown = Shown.NOTHING;

    public NestBox(BlockPos pos, BlockState state) {
        super(Fledge.NEST_BOX_ENTITY.get(), pos, state);
    }

    void show(Shown now) {
        if (now.equals(shown)) return;
        shown = now;
        changed();
    }

    /** The game time a plain egg was last asked to turn, which it can't, or -1. It isn't saved: it's over in a moment. */
    private long rocked = -1;

    void rock(long now) {
        rocked = now;
        changed();
    }

    public long rockedAt() {
        return rocked;
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.nbt.CompoundTag tag = super.getUpdateTag(registries);
        tag.putLong("rocked", rocked);
        return tag;
    }

    public boolean hasEgg() {
        return shown.egg != null;
    }

    /** All of how the egg looks, or null for no egg. */
    public @Nullable EggLook egg() {
        return shown.egg;
    }

    public @Nullable Down eggFill() {
        return shown.egg == null ? null : shown.egg.fill();
    }

    public int eggFilled() {
        return shown.egg == null ? 0 : shown.egg.filled();
    }

    public int crack() {
        return shown.egg == null ? 0 : shown.egg.crack();
    }

    public boolean capAskew() {
        return shown.egg != null && shown.egg.capAskew();
    }

    public long peepAt() {
        return shown.egg == null ? EggLook.NEVER : shown.egg.peepAt();
    }

    public int eggKept() {
        return shown.egg == null ? 0 : shown.egg.kept();
    }

    public int eggAlso() {
        return shown.egg == null ? 0 : shown.egg.also();
    }

    /** Which {@link Face} is up, 0 to 3. */
    public int turn() {
        return shown.turn;
    }

    /** The game time the egg began to hatch, or -1. */
    public long hatchStart() {
        return shown.hatchStart;
    }

    /** The record the egg is, or the chick that's coming out of it. */
    public @Nullable UUID eggBird() {
        return shown.eggBird;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.storeNullable("egg", EggLook.CODEC, shown.egg);
        out.putInt("turn", shown.turn);
        out.putLong("hatch_start", shown.hatchStart);
        out.storeNullable("egg_bird", UUIDUtil.CODEC, shown.eggBird);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        rocked = in.getLongOr("rocked", -1);
        shown = new Shown(in.read("egg", EggLook.CODEC).orElse(null), in.getIntOr("turn", 0), in.getLongOr("hatch_start", Bird.NOT_HATCHING), in.read("egg_bird", UUIDUtil.CODEC).orElse(null));
    }
}
