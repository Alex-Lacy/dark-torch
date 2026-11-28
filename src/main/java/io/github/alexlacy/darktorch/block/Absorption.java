package io.github.alexlacy.darktorch.block;

import io.github.alexlacy.darktorch.ModBlocks;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * How much light each dark block state drinks: the light its twin gives in the matching state
 * (a lit dark candle trio drinks what three lit candles give, an unlit one nothing).
 */
public final class Absorption {
    private Absorption() {}

    private static volatile Map<BlockState, Integer> table = Map.of();

    /** Absorption of a state; 0 for anything that isn't a dark block. */
    public static int of(BlockState state) {
        if (!(state.getBlock() instanceof DarkSource ds)) return 0;
        Integer v = table.get(state);
        return v != null ? v : absorption(state, ds);
    }

    private static volatile Set<Block> abyssal = Set.of();

    /** The abyssal tier (every block named abyssal_*) drinks a full 15 whenever its twin would shine, and blacks out its core. */
    public static boolean isAbyssal(BlockState state) {
        return abyssal.contains(state.getBlock());
    }

    /** Core radius of a Darkness Singularity's zone, or 0 for anything else. */
    public static int zoneCore(BlockState state) {
        return state.getBlock() instanceof SingularityBlock sb ? sb.core : 0;
    }

    /** The micro sun, whose zone gives light. */
    public static boolean isSun(BlockState state) {
        return state.getBlock() instanceof SingularityBlock sb && sb.sun;
    }

    /** The corrupted singularity, whose core even a full abyssal armour set can't see through. */
    public static boolean isPiercing(BlockState state) {
        return state.getBlock() instanceof SingularityBlock sb && sb.piercing;
    }

    /** Works the table out once every block is registered. */
    public static void bake() {
        Set<Block> deep = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            if (holder.getId().getPath().startsWith("abyssal_")) deep.add(holder.get());
        }
        abyssal = deep;
        Map<BlockState, Integer> m = new IdentityHashMap<>();
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            Block b = holder.get();
            if (!(b instanceof DarkSource ds)) continue;
            for (BlockState s : b.getStateDefinition().getPossibleStates()) m.put(s, ds.absorption(s, absorption(s, ds)));
        }
        table = m;
    }

    private static int absorption(BlockState state, DarkSource ds) {
        int e = twinEmission(state, ds.twin());
        return abyssal.contains(state.getBlock()) && e > 0 ? 15 : e;
    }

    static int twinEmission(BlockState dark, Block twin) {
        BlockState t = twin.defaultBlockState();
        for (Property<?> p : dark.getProperties()) {
            Property<?> tp = twin.getStateDefinition().getProperty(p.getName());
            if (tp != null) t = copy(dark, p, t, tp);
        }
        return t.getLightEmission();
    }

    private static <A extends Comparable<A>, B extends Comparable<B>> BlockState copy(BlockState from, Property<A> p, BlockState to, Property<B> tp) {
        return tp.getValue(p.getName(from.getValue(p))).map(v -> to.setValue(tp, v)).orElse(to);
    }
}
