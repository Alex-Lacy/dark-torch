package darktorch.client.abyss;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.Moon;
import darktorch.abyss.MoonBlock;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/** Moonstone and shadowstone: four looks, and which one shows is worked out from the Moon as the chunk is drawn. */
record MoonModel(BlockStateModel[] looks) implements DynamicBlockStateModel {
    private BlockStateModel look(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return looks[state.getBlock() instanceof MoonBlock b ? b.state(state, level, pos).ordinal() : Moon.State.SOLID.ordinal()];
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        look(level, pos, state).collectParts(random, parts);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return look(level, pos, state);
    }

    @Override
    public Material.Baked particleMaterial() {
        return looks[Moon.State.SOLID.ordinal()].particleMaterial();
    }

    @Override
    public int materialFlags() {
        int all = 0;
        for (BlockStateModel m : looks) all |= m.materialFlags();
        return all;
    }

    record Unbaked(BlockStateModel.Unbaked gone, BlockStateModel.Unbaked coming, BlockStateModel.Unbaked solid, BlockStateModel.Unbaked going) implements CustomUnbakedBlockStateModel {
        static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(BlockStateModel.Unbaked.CODEC.fieldOf("gone").forGetter(Unbaked::gone), BlockStateModel.Unbaked.CODEC.fieldOf("coming").forGetter(Unbaked::coming),
                BlockStateModel.Unbaked.CODEC.fieldOf("solid").forGetter(Unbaked::solid), BlockStateModel.Unbaked.CODEC.fieldOf("going").forGetter(Unbaked::going)).apply(i, Unbaked::new));

        @Override
        public MapCodec<Unbaked> codec() {
            return CODEC;
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new MoonModel(new BlockStateModel[] {gone.bake(baker), coming.bake(baker), solid.bake(baker), going.bake(baker)});
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            for (BlockStateModel.Unbaked m : List.of(gone, coming, solid, going)) m.resolveDependencies(resolver);
        }
    }

    static void register(RegisterBlockStateModels event) {
        event.registerModel(DarkTorchMod.id("moon"), Unbaked.CODEC);
    }
}
