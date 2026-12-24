package darktorch.companion;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Whatever a skill is acting through: the Eleventh itself in the world, or itself as it dreams it. The rules of each
 * ability are in Abilities and hold for both; this is only how each is carried out.
 */
interface Body {
    /** Somebody a skill can see. */
    record Seen(int id, String kind, Vec3 at, double tall, double health, boolean seesMe) {}

    BlockGetter world();
    boolean loaded(BlockPos pos);
    /** Whether it could be there and move. The world stands still a long way from everybody. */
    default boolean lives(BlockPos pos) { return loaded(pos); }
    Vec3 me();
    double health();
    Vec3 owner();
    long time();
    boolean night();
    int light(BlockPos pos);

    /** Moves a tick's worth towards a place. */
    void head(Vec3 to);
    void halt();

    /** Why the owner themselves couldn't change this block, or null. */
    @Nullable String barred(BlockPos pos, boolean putting);
    /** Whether it put this there itself. */
    boolean own(BlockPos pos);
    /** Where it has been cutting into trees. */
    Collection<BlockPos> begun();
    /** A tick of knocking at a block, {@code done} from 0 to 1. */
    void knock(BlockPos pos, double done);
    /** Breaks it and keeps what drops. Null if somebody's rules said no. */
    @Nullable List<ItemStack> take(BlockPos pos);
    boolean place(BlockPos pos, BlockState state);

    /** What it carries. */
    List<ItemStack> pack();
    void packed(List<ItemStack> more);
    int borrow(Item item, int most);
    int hand(Item item, int most);
    @Nullable Container chest(BlockPos pos);
    /** Picks up what lies this near. Returns how many things. */
    int gather(double reach);

    List<Seen> monsters(double reach);
    List<Seen> animals(double reach);
    /** Why this animal isn't for it to hurt, or null. */
    @Nullable String spared(int id);
    /** Clear sight between two places. */
    boolean clear(Vec3 from, Vec3 to);
    boolean alive(int id);
    void strike(int id, float much, boolean far);

    void show(Item item);
}
