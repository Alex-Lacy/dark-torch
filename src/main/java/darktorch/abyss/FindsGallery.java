package darktorch.abyss;

import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** /darktorch abyss gallery: all of a floor's small finds next to each other, each on a small island of its own over the top of its floor, to be looked at without searching for them. */
final class FindsGallery {
    private FindsGallery() {}

    private static final int ACROSS = 8, APART = 44, AT = 3000, R = 16;

    static int show(CommandSourceStack source, String floor, int look) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel abyss = source.getServer().getLevel(Abyss.LEVEL);
        List<Finds.Find> all = Finds.ALL.stream().filter(f -> AbyssMap.floorKey(f.slab()).equals(floor)).toList();
        if (abyss == null || all.isEmpty()) {
            source.sendFailure(Component.literal("No small finds on a floor called " + floor + "."));
            return 0;
        }
        int slab = all.getFirst().slab(), y = Slabs.LAND_MAX_Y + 14, z0 = AT + look * 8 * APART;
        AbyssMap map = AbyssLight.map(abyss);
        for (int n = 0; n < all.size(); n++) {
            int x = AT + n % ACROSS * APART, z = z0 + n / ACROSS * APART;
            // Unturned, and in the look that was asked for.
            long hash = n * 1000L;
            while ((int) (AbyssMap.unit(hash, 61) * 4) != 0 || Kit.look(hash) != look) hash++;
            Finds.Find f = all.get(n);
            AbyssMap.Island i = new AbyssMap.Island(slab, x + 0.5, y, z + 0.5, Math.max(R, f.level() * 1.6), 9, AbyssMap.Kind.FIND, false, hash, f.country() != null ? f.country() : Countries.of(slab)[0], AbyssMap.Form.PLAIN, Finds.ALL.indexOf(f));
            build(abyss, map, i);
        }
        player.teleport(new TeleportTransition(abyss, new Vec3(Slabs.realX(slab, AT) + 0.5, y + 8, Slabs.realZ(slab, z0) + 20), Vec3.ZERO, 180, 20, TeleportTransition.DO_NOTHING));
        for (int n = 0; n < all.size(); n++) {
            int k = n;
            source.sendSuccess(() -> Component.literal(String.format("%s: %d %d %d", all.get(k).name(), Slabs.realX(slab, AT + k % ACROSS * APART), y, Slabs.realZ(slab, z0 + k / ACROSS * APART))), false);
        }
        return all.size();
    }

    /** One island put into a world that's already there. */
    private static void build(ServerLevel level, AbyssMap map, AbyssMap.Island i) {
        int x = (int) Slabs.realX(i.slab(), (long) Math.floor(i.x())), z = (int) Slabs.realZ(i.slab(), (long) Math.floor(i.z())), reach = (int) (i.r() * 1.3) + 14;
        for (int cx = x - reach >> 4; cx <= x + reach >> 4; cx++) for (int cz = z - reach >> 4; cz <= z + reach >> 4; cz++) {
            LevelChunk chunk = level.getChunk(cx, cz);
            new AbyssGenerator.Builder(chunk, map, i.slab(), cx << 4, cz << 4) {
                @Override
                void set(BlockPos pos, BlockState state) {
                    level.setBlock(pos, state, 2 | 16);
                }

                @Override
                void entity(CompoundTag tag) {
                    try (var trouble = new net.minecraft.util.ProblemReporter.ScopedCollector(darktorch.DarkTorchMod.LOGGER)) {
                        EntityType.loadEntityRecursive(net.minecraft.world.level.storage.TagValueInput.create(trouble, level.registryAccess(), tag), level, EntitySpawnReason.CHUNK_GENERATION, e -> {
                            level.addFreshEntity(e);
                            return e;
                        });
                    }
                }
            }.only(i);
        }
    }
}
