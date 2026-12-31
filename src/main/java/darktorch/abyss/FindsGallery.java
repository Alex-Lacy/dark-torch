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

    private static final int AT = 3000, R = 16;

    /** Looks 0 and 1 are the small finds', 2 and 3 the buildings'. */
    static int show(CommandSourceStack source, String floor, int which) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel abyss = source.getServer().getLevel(Abyss.LEVEL);
        boolean works = which >= 2;
        int look = which % 2, across = works ? 4 : 8, apart = works ? 104 : 44;
        List<Finds.Find> all = Finds.ALL.stream().filter(f -> AbyssMap.floorKey(f.slab()).equals(floor) && f.share() > 0 == works).toList();
        if (abyss == null || all.isEmpty()) {
            source.sendFailure(Component.literal("No small finds on a floor called " + floor + "."));
            return 0;
        }
        // The garden and the halls aren't islands, and Malkuth is pitch dark, so what's in them is shown over a floor that has both ground and light.
        int own = all.getFirst().slab(), slab = own == AbyssMap.PARADISE || own == AbyssMap.HOD || own == AbyssMap.MALKUTH ? AbyssMap.TIFERET : own, y = Slabs.LAND_MAX_Y + 14, z0 = AT + look * 8 * 44 + (works ? 1000 : 0) + (own == slab ? 0 : own == AbyssMap.HOD ? 3000 : own == AbyssMap.MALKUTH ? 4000 : 2000);
        AbyssMap map = AbyssLight.map(abyss);
        for (int n = 0; n < all.size(); n++) {
            int x = AT + n % across * apart, z = z0 + n / across * apart;
            // Unturned, and in the look that was asked for.
            long hash = n * 1000L;
            while ((int) (AbyssMap.unit(hash, 61) * 4) != 0 || Kit.look(hash) != look) hash++;
            Finds.Find f = all.get(n);
            AbyssMap.Island i = Spots.alone(new AbyssMap.Island(slab, x + 0.5, y, z + 0.5, Math.max(R, f.level() * (works ? 1.4 : 1.6)), 9, AbyssMap.Kind.FIND, false, hash, f.country() != null || Countries.of(slab).length == 0 ? f.country() : Countries.of(slab)[0], AbyssMap.Form.PLAIN, Finds.ALL.indexOf(f)));
            build(abyss, map, i);
        }
        player.teleport(new TeleportTransition(abyss, new Vec3(Slabs.realX(slab, AT) + 0.5, y + 8, Slabs.realZ(slab, z0) + 20), Vec3.ZERO, 180, 20, TeleportTransition.DO_NOTHING));
        for (int n = 0; n < all.size(); n++) {
            int k = n;
            source.sendSuccess(() -> Component.literal(String.format("%s: %d %d %d %d", all.get(k).name(), Slabs.realX(slab, AT + k % across * apart), y, Slabs.realZ(slab, z0 + k / across * apart), works ? (int) (all.get(k).level() * 1.5) + 8 : 10)), false);
        }
        return all.size();
    }

    /** Forty ruins next to each other, sixteen of them traces, sixteen parts and eight nearly whole, to see whether they look like buildings and whether any two are alike. */
    static int ruins(CommandSourceStack source, int seed) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel abyss = source.getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return 0;
        int slab = AbyssMap.CHESED, y = Slabs.LAND_MAX_Y + 14, z0 = AT + 5000 + seed % 20 * 700;
        AbyssMap map = AbyssLight.map(abyss);
        Countries[] all = Countries.of(slab);
        for (int n = 0; n < (seed < 100 ? 12 : 40); n++) {
            int x = AT + n % 8 * 130, z = z0 + n / 8 * 130;
            AbyssMap.Island i = null;
            for (int t = 0; t < 50 && i == null; t++)
                i = Ruins.show(new AbyssMap.Island(slab, x + 0.5, y, z + 0.5, 44, 14, all[n % all.length] == Countries.CHESED_ICE ? AbyssMap.Kind.ICE : AbyssMap.Kind.LOAM, false, AbyssMap.mix(seed, n, t, 77), all[n % all.length], new AbyssMap.Form[] {AbyssMap.Form.DOME, AbyssMap.Form.SHELF, AbyssMap.Form.PLAIN, AbyssMap.Form.STEPS}[n % 4], -1), Ruins.Size.values()[n % 5 / 2]);
            if (i == null) continue;
            Ruins.Ruin r = Ruins.of(i).getFirst();
            build(abyss, map, i);
            String of = String.format("RUIN %d %s %s %s %d %d %d %d %d", n, r.plan(), r.fall(), r.size(), Slabs.realX(slab, r.x()), r.y(), Slabs.realZ(slab, r.z()), r.turn(), 0);
            source.sendSuccess(() -> Component.literal(of), false);
        }
        player.teleport(new TeleportTransition(abyss, new Vec3(Slabs.realX(slab, AT) + 0.5, y + 30, Slabs.realZ(slab, z0) + 40), Vec3.ZERO, 180, 20, TeleportTransition.DO_NOTHING));
        return 40;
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
